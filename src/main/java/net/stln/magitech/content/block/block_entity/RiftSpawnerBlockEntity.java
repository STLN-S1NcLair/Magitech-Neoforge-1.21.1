package net.stln.magitech.content.block.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.stln.magitech.Magitech;
import net.stln.magitech.content.block.BlockInit;
import net.stln.magitech.content.block.RiftSpawnerBlock;
import net.stln.magitech.content.block.spawn_table.SpawnTable;
import net.stln.magitech.content.block.spawn_table.SpawnTableRegistry;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;

public class RiftSpawnerBlockEntity extends BlockEntity {
    private static final long ACTIVATION_RADIUS_SQUARED = 16L * 16L;
    private static final long LEAVE_RADIUS_SQUARED = 64L * 64L;
    private static final long LEAVE_GRACE_TICKS = 600L;
    private static final long COOLDOWN_TICKS = 36_000L;
    private static final long BLOCKED_SPAWN_RETRY_TICKS = 20L;
    private static final String ENTITY_SPAWNER_POS = "magitech:rift_spawner_pos";
    private static final String ENTITY_SESSION_ID = "magitech:rift_spawner_session";
    private static final String ENTITY_DIMENSION = "magitech:rift_spawner_dimension";
    private static final Direction[] SPAWN_DIRECTIONS = {
            Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, Direction.UP, Direction.DOWN
    };

    private ResourceLocation spawnTableId = Magitech.id("default");
    private ResourceLocation lootTableId = Magitech.id("rift_spawner/default");
    private final LinkedHashSet<UUID> participants = new LinkedHashSet<>();
    private final Set<UUID> spawnedMobIds = new HashSet<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private final Queue<SpawnBatch> spawnQueue = new ArrayDeque<>();
    private UUID sessionId;
    private int currentWaveIndex;
    private long lastParticipantPresenceTick;
    private long nextSpawnTick;
    private boolean loggedInvalidConfiguration;
    private transient SpawnTable activeTable;

    public RiftSpawnerBlockEntity(BlockPos pos, BlockState state) {
        super(BlockInit.RIFT_SPAWNER_ENTITY.get(), pos, state);
    }

    public static void serverTicker(Level level, BlockPos pos, BlockState state, RiftSpawnerBlockEntity blockEntity) {
        if (level instanceof ServerLevel serverLevel) {
            blockEntity.serverTick(serverLevel, pos, state);
        }
    }

    public void serverTick(ServerLevel level, BlockPos pos, BlockState state) {
        long gameTime = level.getGameTime();
        pruneCooldowns(gameTime);

        if (!state.getValue(RiftSpawnerBlock.ACTIVE)) {
            if (sessionId != null || !spawnedMobIds.isEmpty()) {
                abortEncounter(level, false);
            }
            startIfEligible(level, pos, gameTime);
            return;
        }

        SpawnTable resolvedTable = resolveSpawnTable(level, spawnTableId);
        if (sessionId == null || resolvedTable == null || currentWaveIndex >= resolvedTable.waves().size()
                || !isLootTableAvailable(level, lootTableId)
                || (activeTable == null || !activeTable.equals(resolvedTable)) && !validateSpawnTable(level, resolvedTable)) {
            logInvalidConfiguration("Active encounter lost a valid spawn or loot table; resetting it.");
            abortEncounter(level, true);
            return;
        }
        activeTable = resolvedTable;

        addNewParticipants(level, pos, gameTime, activeTable);
        if (hasParticipantInLeaveRange(level, pos)) {
            lastParticipantPresenceTick = gameTime;
        } else if (gameTime - lastParticipantPresenceTick >= LEAVE_GRACE_TICKS) {
            abortEncounter(level, true);
            return;
        }

        processSpawnQueue(level, gameTime);
        if (spawnQueue.isEmpty() && spawnedMobIds.isEmpty()) {
            completeWave(level, gameTime);
        }
    }

    private void startIfEligible(ServerLevel level, BlockPos pos, long gameTime) {
        List<ServerPlayer> nearbyPlayers = eligiblePlayers(level, pos, ACTIVATION_RADIUS_SQUARED, null);
        if (nearbyPlayers.isEmpty()) {
            return;
        }

        SpawnTable table = resolveSpawnTable(level, spawnTableId);
        if (table == null || !validateSpawnTable(level, table) || !isLootTableAvailable(level, lootTableId)) {
            logInvalidConfiguration("Cannot start: the configured spawn table or loot table is missing or invalid.");
            return;
        }

        participants.clear();
        spawnedMobIds.clear();
        spawnQueue.clear();
        participants.addAll(nearbyPlayers.stream().map(ServerPlayer::getUUID).toList());
        currentWaveIndex = 0;
        sessionId = UUID.randomUUID();
        lastParticipantPresenceTick = gameTime;
        nextSpawnTick = gameTime;
        activeTable = table;
        enqueueCurrentWave(level, table.waves().getFirst(), participants.size());
        setActive(level, true);
        setChanged();
    }

    private void addNewParticipants(ServerLevel level, BlockPos pos, long gameTime, SpawnTable table) {
        List<ServerPlayer> newPlayers = eligiblePlayers(level, pos, ACTIVATION_RADIUS_SQUARED, participants);
        if (newPlayers.isEmpty()) {
            return;
        }

        SpawnTable.Wave currentWave = table.waves().get(currentWaveIndex);
        for (ServerPlayer player : newPlayers) {
            participants.add(player.getUUID());
            for (SpawnTable.SpawnEntry entry : currentWave.entries()) {
                long count = rollSpawnCount(entry, 1, level.getRandom());
                if (count > 0) {
                    spawnQueue.add(new SpawnBatch(entry.entity(), count, entry.mode(), entry.intervalTicks()));
                }
            }
        }
        lastParticipantPresenceTick = gameTime;
        setChanged();
    }

    private List<ServerPlayer> eligiblePlayers(ServerLevel level, BlockPos pos, long radiusSquared, Set<UUID> alreadyRegistered) {
        List<ServerPlayer> result = new ArrayList<>();
        long gameTime = level.getGameTime();
        for (ServerPlayer player : level.players()) {
            UUID playerId = player.getUUID();
            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }
            if (alreadyRegistered != null && alreadyRegistered.contains(playerId)) {
                continue;
            }
            if (isCoolingDown(playerId, gameTime)) {
                continue;
            }
            if (player.distanceToSqr(pos.getCenter()) <= radiusSquared) {
                result.add(player);
            }
        }
        return result;
    }

    private boolean hasParticipantInLeaveRange(ServerLevel level, BlockPos pos) {
        for (ServerPlayer player : level.players()) {
            if (participants.contains(player.getUUID())
                    && player.isAlive()
                    && !player.isSpectator()
                    && player.distanceToSqr(pos.getCenter()) <= LEAVE_RADIUS_SQUARED) {
                return true;
            }
        }
        return false;
    }

    private void enqueueCurrentWave(ServerLevel level, SpawnTable.Wave wave, int participantCount) {
        for (SpawnTable.SpawnEntry entry : wave.entries()) {
            long count = rollSpawnCount(entry, participantCount, level.getRandom());
            if (count > 0) {
                spawnQueue.add(new SpawnBatch(entry.entity(), count, entry.mode(), entry.intervalTicks()));
            }
        }
    }

    private long rollSpawnCount(SpawnTable.SpawnEntry entry, int participantCount, RandomSource random) {
        long count = 0L;
        int range = entry.maxCountPerPlayer() - entry.countPerPlayer() + 1;
        for (int index = 0; index < participantCount; index++) {
            count += entry.countPerPlayer() + random.nextInt(range);
        }
        return count;
    }

    private void processSpawnQueue(ServerLevel level, long gameTime) {
        if (spawnQueue.isEmpty() || gameTime < nextSpawnTick) {
            return;
        }

        while (!spawnQueue.isEmpty()) {
            SpawnBatch batch = spawnQueue.peek();
            if (batch.mode == SpawnTable.SpawnMode.BURST) {
                while (batch.remaining > 0) {
                    if (!spawnOne(level, batch.entityType)) {
                        nextSpawnTick = gameTime + BLOCKED_SPAWN_RETRY_TICKS;
                        setChanged();
                        return;
                    }
                    batch.remaining--;
                }
                spawnQueue.remove();
                continue;
            }

            if (!spawnOne(level, batch.entityType)) {
                nextSpawnTick = gameTime + BLOCKED_SPAWN_RETRY_TICKS;
                setChanged();
                return;
            }
            batch.remaining--;
            if (batch.remaining <= 0) {
                spawnQueue.remove();
            }
            nextSpawnTick = gameTime + batch.intervalTicks;
            setChanged();
            return;
        }
    }

    private boolean spawnOne(ServerLevel level, net.minecraft.world.entity.EntityType<?> entityType) {
        Entity entity = entityType.create(level);
        if (!(entity instanceof Mob mob)) {
            if (entity != null) {
                entity.discard();
            }
            logInvalidConfiguration("A spawn table entry did not create a Mob entity.");
            return false;
        }

        RandomSource random = level.getRandom();
        float yaw = random.nextFloat() * 360.0F;
        BlockPos spawnPos = findAdjacentSpawnPosition(level, mob, yaw);
        if (spawnPos == null) {
            mob.discard();
            return false;
        }

        mob.setPersistenceRequired();
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spawnPos), MobSpawnType.SPAWNER, null);
        mob.getPersistentData().putLong(ENTITY_SPAWNER_POS, worldPosition.asLong());
        mob.getPersistentData().putUUID(ENTITY_SESSION_ID, sessionId);
        mob.getPersistentData().putString(ENTITY_DIMENSION, level.dimension().location().toString());
        if (!level.addFreshEntity(mob)) {
            mob.discard();
            return false;
        }
        spawnedMobIds.add(mob.getUUID());
        setChanged();
        return true;
    }

    private BlockPos findAdjacentSpawnPosition(ServerLevel level, Mob mob, float yaw) {
        for (Direction direction : SPAWN_DIRECTIONS) {
            BlockPos candidate = worldPosition.relative(direction);
            if (!level.hasChunkAt(candidate)) {
                continue;
            }
            mob.moveTo(candidate.getX() + 0.5, candidate.getY(), candidate.getZ() + 0.5, yaw, 0.0F);
            if (level.noCollision(mob)) {
                return candidate;
            }
        }
        return null;
    }

    private void completeWave(ServerLevel level, long gameTime) {
        if (activeTable == null || currentWaveIndex >= activeTable.waves().size()) {
            abortEncounter(level, true);
            return;
        }

        if (currentWaveIndex + 1 < activeTable.waves().size()) {
            currentWaveIndex++;
            enqueueCurrentWave(level, activeTable.waves().get(currentWaveIndex), participants.size());
            nextSpawnTick = gameTime;
            setChanged();
            return;
        }

        awardLoot(level);
        long cooldownExpiry = gameTime + COOLDOWN_TICKS;
        for (UUID participant : participants) {
            cooldowns.put(participant, cooldownExpiry);
        }
        clearEncounterData();
        setActive(level, false);
        setChanged();
    }

    private void awardLoot(ServerLevel level) {
        LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, lootTableId));
        if (lootTable == LootTable.EMPTY) {
            logInvalidConfiguration("Cannot award loot because the configured loot table is missing.");
            return;
        }

        LootParams lootParams = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, worldPosition.getCenter())
                .create(LootContextParamSets.CHEST);
        List<ItemStack> drops = new ArrayList<>();
        for (int index = 0; index < participants.size(); index++) {
            drops.addAll(lootTable.getRandomItems(lootParams));
        }

        for (ItemStack stack : drops) {
            if (!stack.isEmpty()) {
                ItemEntity itemEntity = new ItemEntity(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, stack);
                itemEntity.setPickUpDelay(10);
                level.addFreshEntity(itemEntity);
            }
        }
    }

    private void abortEncounter(ServerLevel level, boolean updateBlockState) {
        removeSpawnedMobs(level);
        clearEncounterData();
        if (updateBlockState) {
            setActive(level, false);
        }
        setChanged();
    }

    private void removeSpawnedMobs(ServerLevel level) {
        for (UUID mobId : spawnedMobIds) {
            Entity entity = level.getEntity(mobId);
            if (entity instanceof Mob mob && isOwnedByCurrentSession(mob)) {
                mob.discard();
            }
        }
    }

    private boolean isOwnedByCurrentSession(Mob mob) {
        CompoundTag data = mob.getPersistentData();
        return sessionId != null && data.hasUUID(ENTITY_SESSION_ID) && sessionId.equals(data.getUUID(ENTITY_SESSION_ID));
    }

    private void clearEncounterData() {
        participants.clear();
        spawnedMobIds.clear();
        spawnQueue.clear();
        activeTable = null;
        sessionId = null;
        currentWaveIndex = 0;
        lastParticipantPresenceTick = 0L;
        nextSpawnTick = 0L;
    }

    private void setActive(ServerLevel level, boolean active) {
        BlockState state = level.getBlockState(worldPosition);
        if (state.getBlock() == BlockInit.RIFT_SPAWNER.get() && state.getValue(RiftSpawnerBlock.ACTIVE) != active) {
            level.setBlock(worldPosition, state.setValue(RiftSpawnerBlock.ACTIVE, active), 3);
        }
    }

    private boolean isCoolingDown(UUID playerId, long gameTime) {
        Long expiry = cooldowns.get(playerId);
        return expiry != null && expiry > gameTime;
    }

    private void pruneCooldowns(long gameTime) {
        if (cooldowns.values().removeIf(expiry -> expiry <= gameTime)) {
            setChanged();
        }
    }

    private SpawnTable resolveSpawnTable(ServerLevel level, ResourceLocation tableId) {
        return level.registryAccess().registry(SpawnTableRegistry.KEY)
                .map(registry -> registry.get(tableId))
                .orElse(null);
    }

    private boolean validateSpawnTable(ServerLevel level, SpawnTable table) {
        if (table.waves().isEmpty()) {
            return false;
        }
        for (SpawnTable.Wave wave : table.waves()) {
            if (wave.entries().isEmpty()) {
                return false;
            }
            for (SpawnTable.SpawnEntry entry : wave.entries()) {
                Entity testEntity = entry.entity().create(level);
                if (!(testEntity instanceof Mob)) {
                    if (testEntity != null) {
                        testEntity.discard();
                    }
                    return false;
                }
                testEntity.discard();
            }
        }
        return true;
    }

    private boolean isLootTableAvailable(ServerLevel level, ResourceLocation tableId) {
        return level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, tableId)) != LootTable.EMPTY;
    }

    private void logInvalidConfiguration(String message) {
        if (!loggedInvalidConfiguration) {
            Magitech.LOGGER.warn("Rift Spawner at {}: {} (spawn table: {}, loot table: {})", worldPosition, message, spawnTableId, lootTableId);
            loggedInvalidConfiguration = true;
        }
    }

    public boolean isCurrentSession(UUID candidate) {
        return sessionId != null && sessionId.equals(candidate);
    }

    public boolean isTrackingMob(UUID entityId) {
        return spawnedMobIds.contains(entityId);
    }

    public void onTrackedMobDeath(UUID entityId, UUID entitySessionId) {
        if (isCurrentSession(entitySessionId) && spawnedMobIds.remove(entityId)) {
            setChanged();
        }
    }

    public void abortForBlockRemoval(ServerLevel level) {
        abortEncounter(level, false);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("spawn_table", spawnTableId.toString());
        tag.putString("loot_table", lootTableId.toString());
        tag.putInt("current_wave", currentWaveIndex);
        tag.putLong("last_presence_tick", lastParticipantPresenceTick);
        tag.putLong("next_spawn_tick", nextSpawnTick);
        tag.putBoolean("has_session", sessionId != null);
        if (sessionId != null) {
            tag.putUUID("session_id", sessionId);
        }

        ListTag participantList = new ListTag();
        for (UUID participant : participants) {
            participantList.add(StringTag.valueOf(participant.toString()));
        }
        tag.put("participants", participantList);

        ListTag mobList = new ListTag();
        for (UUID mobId : spawnedMobIds) {
            mobList.add(StringTag.valueOf(mobId.toString()));
        }
        tag.put("spawned_mobs", mobList);

        ListTag queueList = new ListTag();
        for (SpawnBatch batch : spawnQueue) {
            CompoundTag batchTag = new CompoundTag();
            batchTag.putString("entity", BuiltInRegistries.ENTITY_TYPE.getKey(batch.entityType).toString());
            batchTag.putLong("remaining", batch.remaining);
            batchTag.putString("mode", batch.mode.getSerializedName());
            batchTag.putInt("interval_ticks", batch.intervalTicks);
            queueList.add(batchTag);
        }
        tag.put("spawn_queue", queueList);

        ListTag cooldownList = new ListTag();
        cooldowns.forEach((playerId, expiry) -> {
            CompoundTag cooldownTag = new CompoundTag();
            cooldownTag.putUUID("player", playerId);
            cooldownTag.putLong("expiry", expiry);
            cooldownList.add(cooldownTag);
        });
        tag.put("cooldowns", cooldownList);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ResourceLocation parsedSpawnTable = ResourceLocation.tryParse(tag.getString("spawn_table"));
        ResourceLocation parsedLootTable = ResourceLocation.tryParse(tag.getString("loot_table"));
        if (parsedSpawnTable != null) {
            spawnTableId = parsedSpawnTable;
        }
        if (parsedLootTable != null) {
            lootTableId = parsedLootTable;
        }

        currentWaveIndex = Math.max(0, tag.getInt("current_wave"));
        lastParticipantPresenceTick = tag.getLong("last_presence_tick");
        nextSpawnTick = tag.getLong("next_spawn_tick");
        sessionId = tag.getBoolean("has_session") && tag.hasUUID("session_id") ? tag.getUUID("session_id") : null;
        participants.clear();
        spawnedMobIds.clear();
        spawnQueue.clear();
        cooldowns.clear();

        ListTag participantList = tag.getList("participants", CompoundTag.TAG_STRING);
        for (int index = 0; index < participantList.size(); index++) {
            try {
                participants.add(UUID.fromString(participantList.getString(index)));
            } catch (IllegalArgumentException ignored) {
            }
        }

        ListTag mobList = tag.getList("spawned_mobs", CompoundTag.TAG_STRING);
        for (int index = 0; index < mobList.size(); index++) {
            try {
                spawnedMobIds.add(UUID.fromString(mobList.getString(index)));
            } catch (IllegalArgumentException ignored) {
            }
        }

        ListTag queueList = tag.getList("spawn_queue", CompoundTag.TAG_COMPOUND);
        for (int index = 0; index < queueList.size(); index++) {
            CompoundTag batchTag = queueList.getCompound(index);
            ResourceLocation entityId = ResourceLocation.tryParse(batchTag.getString("entity"));
            if (entityId == null) {
                continue;
            }
            net.minecraft.world.entity.EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(entityId).orElse(null);
            SpawnTable.SpawnMode mode = batchTag.getString("mode").equals(SpawnTable.SpawnMode.BURST.getSerializedName())
                    ? SpawnTable.SpawnMode.BURST : SpawnTable.SpawnMode.INTERVAL;
            long remaining = batchTag.getLong("remaining");
            if (entityType != null && remaining > 0) {
                spawnQueue.add(new SpawnBatch(entityType, remaining, mode, Math.max(1, batchTag.getInt("interval_ticks"))));
            }
        }

        ListTag cooldownList = tag.getList("cooldowns", CompoundTag.TAG_COMPOUND);
        for (int index = 0; index < cooldownList.size(); index++) {
            CompoundTag cooldownTag = cooldownList.getCompound(index);
            if (cooldownTag.hasUUID("player")) {
                cooldowns.put(cooldownTag.getUUID("player"), cooldownTag.getLong("expiry"));
            }
        }
    }

    private static final class SpawnBatch {
        private final net.minecraft.world.entity.EntityType<?> entityType;
        private long remaining;
        private final SpawnTable.SpawnMode mode;
        private final int intervalTicks;

        private SpawnBatch(net.minecraft.world.entity.EntityType<?> entityType, long remaining, SpawnTable.SpawnMode mode, int intervalTicks) {
            this.entityType = entityType;
            this.remaining = remaining;
            this.mode = mode;
            this.intervalTicks = intervalTicks;
        }
    }
}
