package net.stln.magitech.content.block.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.stln.magitech.Magitech;
import net.stln.magitech.content.block.BlockInit;
import net.stln.magitech.content.block.RiftSpawnerBlock;
import net.stln.magitech.content.block.spawn_table.SpawnTable;
import net.stln.magitech.content.block.spawn_table.SpawnTableRegistry;
import net.stln.magitech.content.network.RiftSpawnerPortalEventPayload;
import net.stln.magitech.effect.visual.preset.AreaVFX;
import net.stln.magitech.effect.visual.preset.PointVFX;
import net.stln.magitech.effect.visual.preset.PresetHelper;
import net.stln.magitech.effect.visual.spawner.SquareParticles;
import net.stln.magitech.feature.element.Element;
import net.stln.magitech.helper.VectorHelper;
import team.lodestar.lodestone.systems.particle.ParticleEffectSpawner;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class RiftSpawnerBlockEntity extends BlockEntity {
    private static final long ACTIVATION_RADIUS_SQUARED = 16L * 16L;
    private static final long LEAVE_RADIUS_SQUARED = 64L * 64L;
    private static final long LEAVE_GRACE_TICKS = 600L;
    private static final long COOLDOWN_TICKS = 36_000L;
    private static final long BLOCKED_SPAWN_RETRY_TICKS = 20L;
    private static final long SPAWN_PORTAL_OPEN_TICKS = 40L;
    private static final long SPAWN_PORTAL_SPAWN_DELAY_TICKS = 10L;
    private static final long SPAWN_PORTAL_CLOSE_DELAY_TICKS = 50L;
    private static final long SPAWN_PORTAL_CLOSE_TICKS = 40L;
    private static final int SPAWN_POSITION_ATTEMPTS = 16;
    private static final double SPAWN_RADIUS = 2.0D;
    private static final int SPAWN_SQUARE_PARTICLE_COUNT = 16;
    private static final float SPAWN_SQUARE_PARTICLE_SCALE = 4.0F;
    private static final double SPAWN_SQUARE_PARTICLE_SPREAD_RADIUS = 0.75D;
    private static final double SPAWN_SQUARE_PARTICLE_UPWARD_SCALE = 1.5D;
    private static final long NO_PORTAL_CLOSE_TICK = Long.MIN_VALUE;
    private static final int ACTIVATION_VFX_EVENT = 1;
    private static final int ACTIVATION_SPIRAL_TICKS = 20;
    private static final int ACTIVE_PARTICLE_FADE_TICKS = 30;
    private static final int DISTORTION_FADE_TICKS = 40;
    private static final int REWARD_SEQUENCE_TICKS = 40;
    private static final int REWARD_CONVERGENCE_PARTICLES_PER_TICK = 2;
    private static final String ENTITY_REWARD_VFX = "magitech:rift_spawner_reward_vfx";
    private static final String ENTITY_REWARD_ORBIT_ACTIVE = "magitech:rift_spawner_reward_orbit_active";
    private static final String ENTITY_REWARD_ORBIT_CENTER_X = "magitech:rift_spawner_reward_orbit_center_x";
    private static final String ENTITY_REWARD_ORBIT_CENTER_Z = "magitech:rift_spawner_reward_orbit_center_z";
    private static final String ENTITY_REWARD_ORBIT_START_ANGLE = "magitech:rift_spawner_reward_orbit_start_angle";
    private static final String ENTITY_REWARD_ORBIT_DIRECTION = "magitech:rift_spawner_reward_orbit_direction";
    private static final String ENTITY_REWARD_ORBIT_RADIUS = "magitech:rift_spawner_reward_orbit_radius";
    private static final String ENTITY_REWARD_ORBIT_TICK = "magitech:rift_spawner_reward_orbit_tick";
    private static final String REWARD_SEQUENCE_STARTED_AT = "reward_sequence_started_at";
    public static final int PORTAL_GROW_TICKS = 100;
    private static final int ACTIVATION_SPIRAL_COUNT = 3;
    private static final double ACTIVATION_SPIRAL_RADIUS = 0.6D;
    private static final double ACTIVATION_SPIRAL_REVOLUTIONS = 0.5D;
    private static final float ACTIVATION_SPIRAL_SPEED = 0.04F;
    private static final double[] CORNER_CUBE_CENTERS = {3.0D / 16.0D, 13.0D / 16.0D};
    private static final String ENTITY_SPAWNER_POS = "magitech:rift_spawner_pos";
    private static final String ENTITY_SESSION_ID = "magitech:rift_spawner_session";
    private static final String ENTITY_DIMENSION = "magitech:rift_spawner_dimension";
    private ResourceLocation spawnTableId = Magitech.id("default");
    private ResourceLocation lootTableId = Magitech.id("rift_spawner/default");
    private final LinkedHashSet<UUID> participants = new LinkedHashSet<>();
    private final Set<UUID> spawnedMobIds = new HashSet<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private final Deque<SpawnBatch> spawnQueue = new ArrayDeque<>();
    private final Map<UUID, PortalSpawnTask> portalSpawnTasks = new LinkedHashMap<>();
    private final Map<UUID, ClientPortalPatch> clientPortalPatches = new LinkedHashMap<>();
    private final Set<UUID> receivedSpawnVfxIds = new HashSet<>();
    private final List<ItemStack> pendingRewardStacks = new ArrayList<>();
    private UUID sessionId;
    private boolean clientActive;
    private boolean clientActiveStateInitialized;
    private boolean activationVfxEventReceived;
    private long activationVfxStartTick = Long.MIN_VALUE;
    private int activationSpiralTicksRemaining;
    private int currentWaveIndex;
    private long lastParticipantPresenceTick;
    private long nextSpawnTick;
    private long sessionStartedAt;
    private long portalCloseStartedAt = Long.MIN_VALUE;
    private long rewardSequenceStartedAt = Long.MIN_VALUE;
    private float portalCloseStartProgress;
    private float distortionCloseStartAlpha;
    private boolean loggedInvalidConfiguration;
    private transient SpawnTable activeTable;

    public RiftSpawnerBlockEntity(BlockPos pos, BlockState state) {
        super(BlockInit.RIFT_SPAWNER_ENTITY.get(), pos, state);
    }

    public static void serverTicker(Level level, BlockPos pos, BlockState state, RiftSpawnerBlockEntity blockEntity) {
        if (level instanceof ServerLevel serverLevel
                && state.getValue(RiftSpawnerBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER) {
            blockEntity.serverTick(serverLevel, pos);
        }
    }

    public static void clientTicker(Level level, BlockPos pos, BlockState state, RiftSpawnerBlockEntity blockEntity) {
        if (level.isClientSide
                && state.getValue(RiftSpawnerBlock.HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER) {
            blockEntity.clientTick(level, pos);
        }
    }

    public void clientTick(Level level, BlockPos pos) {
        long gameTime = level.getGameTime();
        clientPortalPatches.entrySet().removeIf(entry -> {
            ClientPortalPatch patch = entry.getValue();
            boolean expired = patch.closeStartTick() != NO_PORTAL_CLOSE_TICK
                    && gameTime >= patch.closeStartTick() + SPAWN_PORTAL_CLOSE_TICKS;
            if (expired) {
                receivedSpawnVfxIds.remove(entry.getKey());
            }
            return expired;
        });
        if (clientActive) {
            spawnActiveParticles(level, pos, getActiveParticleFadeProgress());
        }
        long rewardElapsedTicks = gameTime - rewardSequenceStartedAt;
        if (rewardSequenceStartedAt != Long.MIN_VALUE
                && rewardElapsedTicks >= 0L
                && rewardElapsedTicks < REWARD_SEQUENCE_TICKS) {
            Vec3 convergencePoint = new Vec3(pos.getX() + 0.5D, pos.getY() + 3.0D, pos.getZ() + 0.5D);
            for (int i = 0; i < REWARD_CONVERGENCE_PARTICLES_PER_TICK; i++) {
                Vec3 particlePosition = convergencePoint.add(VectorHelper.random(level.getRandom()).scale(2.0D));
                Vec3 initialMotion = convergencePoint.subtract(particlePosition).normalize().scale(0.2D);
                ParticleEffectSpawner spawner = SquareParticles.squareParticle(level, particlePosition, Element.HOLLOW);
                PresetHelper.modify(spawner, builder -> builder.setMotion(initialMotion));
                spawner.spawnParticles();
            }
        }
        if (activationSpiralTicksRemaining > 0) {
            int chargeTick = ACTIVATION_SPIRAL_TICKS - activationSpiralTicksRemaining + 1;
            spawnActivationSpiralParticles(level, pos, chargeTick);
            activationSpiralTicksRemaining--;
        }
    }

    private void spawnActiveParticles(Level level, BlockPos pos, float opacity) {
        Vec3 upward = new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 topCenter = new Vec3(pos.getX() + 0.5D, pos.getY() + 1.625D, pos.getZ() + 0.5D);
        PointVFX.spray(level, topCenter, Element.HOLLOW, (particleLevel, particlePos, element) -> {
            ParticleEffectSpawner spawner = applyOpacity(
                    SquareParticles.squareParticle(particleLevel, particlePos, element), opacity);
            PresetHelper.shrink(spawner);
            PresetHelper.bigger(spawner);
            PresetHelper.friction(spawner, 0.9F);
            return spawner;
        }, upward, 1, 0.1F, 0.0F);
        if ((level.getGameTime() & 1L) != 0L) {
            return;
        }
        for (double xOffset : CORNER_CUBE_CENTERS) {
            for (double zOffset : CORNER_CUBE_CENTERS) {
                Vec3 cornerCubeCenter = new Vec3(
                        pos.getX() + xOffset,
                        pos.getY() + 1.4375D,
                        pos.getZ() + zOffset
                );
                PointVFX.spray(level, cornerCubeCenter, Element.MANA,
                        (particleLevel, particlePos, element) -> applyOpacity(
                                SquareParticles.squareShrinkParticle(particleLevel, particlePos, element), opacity),
                        upward, 1, 0.05F, 0.0F);
            }
        }
    }

    private void spawnMobArrivalVfx(Level level, Vec3 origin) {
        Vec3 upward = new Vec3(0.0D, SPAWN_SQUARE_PARTICLE_UPWARD_SCALE, 0.0D);
        AreaVFX.areaLight(level, Element.HOLLOW, origin, 1.0F, 2.0F, 40);
        RandomSource random = level.getRandom();
        for (int index = 0; index < SPAWN_SQUARE_PARTICLE_COUNT; index++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double radius = Math.sqrt(random.nextDouble()) * SPAWN_SQUARE_PARTICLE_SPREAD_RADIUS;
            Vec3 particleOrigin = origin.add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius);
            PointVFX.spray(level, particleOrigin, Element.HOLLOW,
                    (particleLevel, particlePos, element) -> PresetHelper.bigger(
                            SquareParticles.squareParticle(particleLevel, particlePos, element), SPAWN_SQUARE_PARTICLE_SCALE),
                    upward, 1, 0.1F, 0.05F);
        }
    }

    private void sendPortalEvent(ServerLevel level, PortalSpawnTask task, RiftSpawnerPortalEventPayload.Kind kind,
                                 long eventTick, float closeScale) {
        PacketDistributor.sendToPlayersTrackingChunk(
                level,
                new ChunkPos(worldPosition),
                new RiftSpawnerPortalEventPayload(
                        worldPosition,
                        task.id,
                        kind,
                        task.worldX,
                        task.worldZ,
                        task.openedAt,
                        eventTick,
                        closeScale
                )
        );
    }

    private void syncPortalState(ServerLevel level) {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    private static ParticleEffectSpawner applyOpacity(ParticleEffectSpawner spawner, float opacity) {
        return PresetHelper.modify(spawner,
                builder -> builder.modifyTransparencyData(data -> data.multiplyValue(opacity)));
    }

    private void spawnActivationSpiralParticles(Level level, BlockPos pos, int chargeTick) {
        double progress = (chargeTick - 1.0D) / (ACTIVATION_SPIRAL_TICKS - 1.0D);
        double heightFromBottom = progress * 1.5D;
        Vec3 center = Vec3.atCenterOf(pos);

        for (int spiral = 0; spiral < ACTIVATION_SPIRAL_COUNT; spiral++) {
            double angle = progress * Math.PI * 2.0D * ACTIVATION_SPIRAL_REVOLUTIONS
                    + spiral * Math.PI * 2.0D / ACTIVATION_SPIRAL_COUNT;
            Vec3 particlePos = center.add(
                    Math.cos(angle) * ACTIVATION_SPIRAL_RADIUS,
                    heightFromBottom - 0.5D,
                    Math.sin(angle) * ACTIVATION_SPIRAL_RADIUS
            );
            PointVFX.spray(level, particlePos, Element.HOLLOW,
                    (particleLevel, position, element) -> PresetHelper.modifyBloomTransparency(
                            PresetHelper.longer(SquareParticles.squareParticle(particleLevel, position, element), 2.0F),
                            0.5F
                    ),
                    new Vec3(0.0D, 1.0D, 0.0D), 1, ACTIVATION_SPIRAL_SPEED, 0.0F);
        }
    }

    public void serverTick(ServerLevel level, BlockPos pos) {
        long gameTime = level.getGameTime();
        pruneCooldowns(gameTime);
        cleanupExpiredPortalTasks(level, gameTime);

        if (tickPendingRewardSequence(level, gameTime)) {
            return;
        }

        if (sessionId == null) {
            if (!spawnedMobIds.isEmpty()) {
                abortEncounter(level);
            }
            cancelPendingPortalSpawns(level, gameTime);
            startIfEligible(level, pos, gameTime);
            return;
        }

        SpawnTable resolvedTable = resolveSpawnTable(level, spawnTableId);
        if (resolvedTable == null || currentWaveIndex >= resolvedTable.waves().size()
                || !isLootTableAvailable(level, lootTableId)
                || (activeTable == null || !activeTable.equals(resolvedTable)) && !validateSpawnTable(level, resolvedTable)) {
            logInvalidConfiguration("Active encounter lost a valid spawn or loot table; resetting it.");
            abortEncounter(level);
            return;
        }
        activeTable = resolvedTable;

        addNewParticipants(level, pos, gameTime, activeTable);
        if (hasParticipantInLeaveRange(level, pos)) {
            lastParticipantPresenceTick = gameTime;
        } else if (gameTime - lastParticipantPresenceTick >= LEAVE_GRACE_TICKS) {
            abortEncounter(level);
            return;
        }

        processPendingPortalSpawns(level, gameTime);
        processSpawnQueue(level, gameTime);
        if (spawnQueue.isEmpty() && !hasPendingPortalSpawn() && spawnedMobIds.isEmpty()) {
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
        sessionStartedAt = gameTime;
        portalCloseStartedAt = Long.MIN_VALUE;
        portalCloseStartProgress = 0.0F;
        distortionCloseStartAlpha = 0.0F;
        syncClientActive(true);
        level.playSound(null, pos, SoundEvents.TRIAL_SPAWNER_DETECT_PLAYER, SoundSource.BLOCKS, 1.0F, 1.0F);
        lastParticipantPresenceTick = gameTime;
        nextSpawnTick = gameTime;
        activeTable = table;
        enqueueCurrentWave(level, table.waves().getFirst(), participants.size());
        setChanged();
        level.blockEvent(pos, getBlockState().getBlock(), ACTIVATION_VFX_EVENT, 0);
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
        if (spawnQueue.isEmpty() || gameTime < nextSpawnTick
                || gameTime < sessionStartedAt + PORTAL_GROW_TICKS) {
            return;
        }

        while (!spawnQueue.isEmpty()) {
            SpawnBatch batch = spawnQueue.peek();
            if (batch.mode == SpawnTable.SpawnMode.BURST) {
                while (batch.remaining > 0) {
                    if (!scheduleSpawn(level, batch, gameTime)) {
                        nextSpawnTick = gameTime + BLOCKED_SPAWN_RETRY_TICKS;
                        setChanged();
                        return;
                    }
                    batch.remaining--;
                }
                spawnQueue.remove();
                continue;
            }

            if (!scheduleSpawn(level, batch, gameTime)) {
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

    private boolean scheduleSpawn(ServerLevel level, SpawnBatch batch, long gameTime) {
        Mob mob = createMob(level, batch.entityType);
        if (mob == null) {
            logInvalidConfiguration("A spawn table entry did not create a Mob entity.");
            return false;
        }

        RandomSource random = level.getRandom();
        float yaw = random.nextFloat() * 360.0F;
        SpawnPosition spawnPosition = findRandomSpawnPosition(level, mob, yaw);
        mob.discard();
        if (spawnPosition == null) {
            return false;
        }

        PortalSpawnTask task = new PortalSpawnTask(
                UUID.randomUUID(), batch.entityType, spawnPosition.x(), spawnPosition.z(), yaw, gameTime,
                batch.mode, batch.intervalTicks
        );
        portalSpawnTasks.put(task.id, task);
        sendPortalEvent(level, task, RiftSpawnerPortalEventPayload.Kind.OPEN, gameTime, 1.0F);
        syncPortalState(level);
        return true;
    }

    private Mob createMob(ServerLevel level, EntityType<?> entityType) {
        Entity entity = entityType.create(level);
        if (!(entity instanceof Mob mob)) {
            if (entity != null) {
                entity.discard();
            }
            return null;
        }
        return mob;
    }

    private SpawnPosition findRandomSpawnPosition(ServerLevel level, Mob mob, float yaw) {
        RandomSource random = level.getRandom();
        double y = worldPosition.getY();
        for (int attempt = 0; attempt < SPAWN_POSITION_ATTEMPTS; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double radius = Math.sqrt(random.nextDouble()) * SPAWN_RADIUS;
            double x = worldPosition.getX() + 0.5D + Math.cos(angle) * radius;
            double z = worldPosition.getZ() + 0.5D + Math.sin(angle) * radius;
            BlockPos candidate = BlockPos.containing(x, y, z);
            if (!level.hasChunkAt(candidate)) {
                continue;
            }
            mob.moveTo(x, y, z, yaw, 0.0F);
            if (level.noCollision(mob)) {
                return new SpawnPosition(x, y, z);
            }
        }
        return null;
    }

    private void processPendingPortalSpawns(ServerLevel level, long gameTime) {
        for (PortalSpawnTask task : List.copyOf(portalSpawnTasks.values())) {
            if (task.spawned || task.closeStartTick != NO_PORTAL_CLOSE_TICK
                    || gameTime < task.openedAt + SPAWN_PORTAL_OPEN_TICKS + SPAWN_PORTAL_SPAWN_DELAY_TICKS) {
                continue;
            }
            if (spawnMobAtPortal(level, task, gameTime)) {
                task.spawned = true;
                task.closeStartTick = gameTime + SPAWN_PORTAL_CLOSE_DELAY_TICKS;
                task.closeStartScale = 1.0F;
                sendPortalEvent(level, task, RiftSpawnerPortalEventPayload.Kind.SPAWN, gameTime, 1.0F);
                syncPortalState(level);
            } else {
                closePortalTask(level, task, gameTime, portalOpeningScale(gameTime - task.openedAt));
                spawnQueue.addFirst(new SpawnBatch(task.entityType, 1L, task.mode, task.intervalTicks));
                nextSpawnTick = Math.max(nextSpawnTick, gameTime + BLOCKED_SPAWN_RETRY_TICKS);
                setChanged();
            }
        }
    }

    private boolean spawnMobAtPortal(ServerLevel level, PortalSpawnTask task, long gameTime) {
        Mob mob = createMob(level, task.entityType);
        if (mob == null) {
            logInvalidConfiguration("A spawn table entry did not create a Mob entity.");
            return false;
        }

        double y = worldPosition.getY();
        BlockPos spawnPos = BlockPos.containing(task.worldX, y, task.worldZ);
        if (!level.hasChunkAt(spawnPos)) {
            mob.discard();
            return false;
        }
        mob.moveTo(task.worldX, y, task.worldZ, task.yaw, 0.0F);
        if (!level.noCollision(mob)) {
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
        level.playSound(null, spawnPos, SoundEvents.TRIAL_SPAWNER_SPAWN_MOB, SoundSource.BLOCKS, 1.0F, 1.0F);
        spawnedMobIds.add(mob.getUUID());
        setChanged();
        return true;
    }

    private void closePortalTask(ServerLevel level, PortalSpawnTask task, long closeStartTick, float closeScale) {
        task.closeStartTick = closeStartTick;
        task.closeStartScale = clampProgress(closeScale);
        sendPortalEvent(level, task, RiftSpawnerPortalEventPayload.Kind.CANCEL, closeStartTick, task.closeStartScale);
        syncPortalState(level);
    }

    private void cancelPendingPortalSpawns(ServerLevel level, long gameTime) {
        boolean changed = false;
        for (PortalSpawnTask task : portalSpawnTasks.values()) {
            if (!task.spawned && task.closeStartTick == NO_PORTAL_CLOSE_TICK) {
                closePortalTask(level, task, gameTime, portalOpeningScale(gameTime - task.openedAt));
                changed = true;
            }
        }
        if (changed) {
            setChanged();
        }
    }

    private void cleanupExpiredPortalTasks(ServerLevel level, long gameTime) {
        if (portalSpawnTasks.entrySet().removeIf(entry -> {
            PortalSpawnTask task = entry.getValue();
            return task.closeStartTick != NO_PORTAL_CLOSE_TICK
                    && gameTime >= task.closeStartTick + SPAWN_PORTAL_CLOSE_TICKS;
        })) {
            syncPortalState(level);
        }
    }

    private boolean hasPendingPortalSpawn() {
        return portalSpawnTasks.values().stream()
                .anyMatch(task -> !task.spawned && task.closeStartTick == NO_PORTAL_CLOSE_TICK);
    }

    private static float portalOpeningScale(double elapsedTicks) {
        float progress = clampProgress((float) (elapsedTicks / SPAWN_PORTAL_OPEN_TICKS));
        return easeOutCubic(progress);
    }

    private static float clampProgress(float progress) {
        return Math.max(0.0F, Math.min(1.0F, progress));
    }

    private static float easeOutCubic(float progress) {
        float inverse = 1.0F - clampProgress(progress);
        return 1.0F - inverse * inverse * inverse;
    }

    private void completeWave(ServerLevel level, long gameTime) {
        if (activeTable == null || currentWaveIndex >= activeTable.waves().size()) {
            abortEncounter(level);
            return;
        }

        if (currentWaveIndex + 1 < activeTable.waves().size()) {
            currentWaveIndex++;
            enqueueCurrentWave(level, activeTable.waves().get(currentWaveIndex), participants.size());
            nextSpawnTick = gameTime;
            setChanged();
            return;
        }

        awardLoot(level, gameTime);
        long cooldownExpiry = gameTime + COOLDOWN_TICKS;
        for (UUID participant : participants) {
            cooldowns.put(participant, cooldownExpiry);
        }
        clearEncounterData();
        setChanged();
    }

    private void awardLoot(ServerLevel level, long gameTime) {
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

        pendingRewardStacks.clear();
        for (ItemStack stack : drops) {
            if (!stack.isEmpty()) {
                pendingRewardStacks.add(stack.copy());
            }
        }
        if (!pendingRewardStacks.isEmpty()) {
            rewardSequenceStartedAt = gameTime;
            syncRewardSequence(level);
        }
    }

    private boolean tickPendingRewardSequence(ServerLevel level, long gameTime) {
        if (pendingRewardStacks.isEmpty()) {
            return false;
        }
        if (rewardSequenceStartedAt == Long.MIN_VALUE
                || gameTime - rewardSequenceStartedAt >= REWARD_SEQUENCE_TICKS) {
            spawnPendingRewards(level);
            if (pendingRewardStacks.isEmpty()) {
                rewardSequenceStartedAt = Long.MIN_VALUE;
                syncRewardSequence(level);
            } else {
                rewardSequenceStartedAt = gameTime - REWARD_SEQUENCE_TICKS;
                setChanged();
            }
        }
        return true;
    }

    private void spawnPendingRewards(ServerLevel level) {
        double x = worldPosition.getX() + 0.5D;
        double y = worldPosition.getY() + 3.0D;
        double z = worldPosition.getZ() + 0.5D;
        List<ItemStack> failedSpawns = new ArrayList<>();
        for (ItemStack stack : pendingRewardStacks) {
            if (stack.isEmpty()) {
                continue;
            }
            ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack.copy());
            itemEntity.setPickUpDelay(10);
            CompoundTag itemData = itemEntity.getPersistentData();
            itemData.putBoolean(ENTITY_REWARD_VFX, true);
            itemData.putBoolean(ENTITY_REWARD_ORBIT_ACTIVE, true);
            itemData.putDouble(ENTITY_REWARD_ORBIT_CENTER_X, x);
            itemData.putDouble(ENTITY_REWARD_ORBIT_CENTER_Z, z);
            itemData.putDouble(ENTITY_REWARD_ORBIT_START_ANGLE, randomAngle(level));
            itemData.putInt(ENTITY_REWARD_ORBIT_DIRECTION, level.getRandom().nextBoolean() ? 1 : -1);
            itemData.putDouble(ENTITY_REWARD_ORBIT_RADIUS, 1.5D + level.getRandom().nextDouble() * 0.5D);
            itemData.putInt(ENTITY_REWARD_ORBIT_TICK, 0);
            itemEntity.setNoGravity(true);
            itemEntity.setDeltaMovement(Vec3.ZERO);
            if (!level.addFreshEntity(itemEntity)) {
                failedSpawns.add(stack);
            }
        }
        pendingRewardStacks.clear();
        pendingRewardStacks.addAll(failedSpawns);
    }

    private double randomAngle(ServerLevel level) {
        return level.getRandom().nextDouble() * Math.PI * 2.0D;
    }

    private void syncRewardSequence(ServerLevel level) {
        setChanged();
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    private void abortEncounter(ServerLevel level) {
        cancelPendingPortalSpawns(level, level.getGameTime());
        removeSpawnedMobs(level);
        clearEncounterData();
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
        boolean wasActive = sessionId != null;
        participants.clear();
        spawnedMobIds.clear();
        spawnQueue.clear();
        activeTable = null;
        sessionId = null;
        if (wasActive) {
            syncClientActive(false);
        }
        currentWaveIndex = 0;
        lastParticipantPresenceTick = 0L;
        nextSpawnTick = 0L;
        sessionStartedAt = 0L;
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

    public void handlePortalEvent(RiftSpawnerPortalEventPayload payload) {
        if (level == null || !level.isClientSide) {
            return;
        }

        ClientPortalPatch current = clientPortalPatches.get(payload.patchId());
        long openedAt = current != null ? current.openedAt() : payload.openedAt();
        switch (payload.kind()) {
            case OPEN -> clientPortalPatches.putIfAbsent(payload.patchId(), new ClientPortalPatch(
                    payload.patchId(), payload.worldX(), payload.worldZ(), openedAt,
                    NO_PORTAL_CLOSE_TICK, 1.0F
            ));
            case SPAWN -> {
                clientPortalPatches.put(payload.patchId(), new ClientPortalPatch(
                        payload.patchId(), payload.worldX(), payload.worldZ(), openedAt,
                        payload.eventTick() + SPAWN_PORTAL_CLOSE_DELAY_TICKS, 1.0F
                ));
                if (receivedSpawnVfxIds.add(payload.patchId())) {
                    spawnMobArrivalVfx(level, new Vec3(payload.worldX(), worldPosition.getY() + 0.001D, payload.worldZ()));
                }
            }
            case CANCEL -> clientPortalPatches.put(payload.patchId(), new ClientPortalPatch(
                    payload.patchId(), payload.worldX(), payload.worldZ(), openedAt,
                    payload.eventTick(), payload.closeScale()
            ));
        }
    }

    public List<ClientPortalPatch> getClientPortalPatches() {
        return List.copyOf(clientPortalPatches.values());
    }

    public static float getPortalPatchScale(ClientPortalPatch patch, double gameTick) {
        float openingProgress = clampProgress((float) ((gameTick - patch.openedAt()) / SPAWN_PORTAL_OPEN_TICKS));
        float openingScale = easeOutCubic(openingProgress);
        if (patch.closeStartTick() == NO_PORTAL_CLOSE_TICK || gameTick < patch.closeStartTick()) {
            return openingScale;
        }
        float closingProgress = clampProgress((float) ((gameTick - patch.closeStartTick()) / SPAWN_PORTAL_CLOSE_TICKS));
        return patch.closeStartScale() * (1.0F - easeOutCubic(closingProgress));
    }

    @Override
    public boolean triggerEvent(int id, int type) {
        if (id == ACTIVATION_VFX_EVENT) {
            if (level != null && level.isClientSide) {
                activationSpiralTicksRemaining = ACTIVATION_SPIRAL_TICKS;
                activationVfxEventReceived = true;
                activationVfxStartTick = level.getGameTime();
            }
            return true;
        }
        return super.triggerEvent(id, type);
    }

    public boolean isActiveForRendering() {
        return level != null && level.isClientSide ? clientActive : sessionId != null;
    }

    public boolean shouldRenderMainPortal(float tickOffset) {
        return clientActive || portalCloseStartedAt != Long.MIN_VALUE && getPortalGrowthProgress(tickOffset) > 0.0F;
    }

    public float getPortalGrowthProgress(float tickOffset) {
        if (clientActive) {
            return getTimedActivationProgress(tickOffset, PORTAL_GROW_TICKS);
        }
        if (portalCloseStartedAt == Long.MIN_VALUE || level == null) {
            return 0.0F;
        }
        double elapsedTicks = level.getGameTime() - portalCloseStartedAt + tickOffset;
        float closeProgress = (float) Math.max(0.0D, Math.min(1.0D, elapsedTicks / PORTAL_GROW_TICKS));
        return portalCloseStartProgress * (1.0F - closeProgress);
    }

    public float getDistortionFadeProgress(float tickOffset) {
        if (clientActive) {
            return getTimedActivationProgress(tickOffset, DISTORTION_FADE_TICKS);
        }
        if (portalCloseStartedAt == Long.MIN_VALUE || level == null) {
            return 0.0F;
        }
        double elapsedTicks = level.getGameTime() - portalCloseStartedAt + tickOffset;
        float closeProgress = (float) Math.max(0.0D, Math.min(1.0D, elapsedTicks / DISTORTION_FADE_TICKS));
        return distortionCloseStartAlpha * (1.0F - closeProgress);
    }

    private float getActiveParticleFadeProgress() {
        return getTimedActivationProgress(0.0F, ACTIVE_PARTICLE_FADE_TICKS);
    }

    private float getTimedActivationProgress(float tickOffset, int durationTicks) {
        if (!clientActive) {
            return 0.0F;
        }
        if (!activationVfxEventReceived || activationVfxStartTick == Long.MIN_VALUE || level == null) {
            return 1.0F;
        }
        double elapsedTicks = level.getGameTime() - activationVfxStartTick + tickOffset;
        return (float) Math.max(0.0D, Math.min(1.0D, elapsedTicks / durationTicks));
    }

    private void updateClientActive(boolean active) {
        if (!clientActiveStateInitialized) {
            clientActive = active;
            clientActiveStateInitialized = true;
            if (active && !activationVfxEventReceived) {
                activationVfxStartTick = Long.MIN_VALUE;
            } else if (!active) {
                activationVfxEventReceived = false;
                activationVfxStartTick = Long.MIN_VALUE;
            }
            return;
        }
        if (clientActive == active) {
            return;
        }

        clientActive = active;
        if (active) {
            activationVfxEventReceived = true;
            activationVfxStartTick = level != null ? level.getGameTime() : Long.MIN_VALUE;
        } else {
            activationVfxEventReceived = false;
            activationVfxStartTick = Long.MIN_VALUE;
        }
    }

    private void syncClientActive(boolean active) {
        if (clientActive == active) {
            return;
        }
        clientActive = active;
        if (level != null && !level.isClientSide) {
            if (level instanceof ServerLevel serverLevel) {
                portalCloseStartedAt = active ? Long.MIN_VALUE : serverLevel.getGameTime();
                if (active) {
                    portalCloseStartProgress = 0.0F;
                    distortionCloseStartAlpha = 0.0F;
                } else {
                    portalCloseStartProgress = (float) Math.max(0.0D, Math.min(1.0D,
                            (serverLevel.getGameTime() - sessionStartedAt) / (double) PORTAL_GROW_TICKS));
                    distortionCloseStartAlpha = (float) Math.max(0.0D, Math.min(1.0D,
                            (serverLevel.getGameTime() - sessionStartedAt) / (double) DISTORTION_FADE_TICKS));
                }
            }
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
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
        pendingRewardStacks.clear();
        rewardSequenceStartedAt = Long.MIN_VALUE;
        abortEncounter(level);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("spawn_table", spawnTableId.toString());
        tag.putString("loot_table", lootTableId.toString());
        tag.putInt("current_wave", currentWaveIndex);
        tag.putLong("last_presence_tick", lastParticipantPresenceTick);
        tag.putLong("next_spawn_tick", nextSpawnTick);
        tag.putLong("session_started_at", sessionStartedAt);
        tag.putLong("portal_close_started_at", portalCloseStartedAt);
        tag.putLong(REWARD_SEQUENCE_STARTED_AT, rewardSequenceStartedAt);
        tag.putFloat("portal_close_start_progress", portalCloseStartProgress);
        tag.putFloat("distortion_close_start_alpha", distortionCloseStartAlpha);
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

        ListTag portalList = new ListTag();
        for (PortalSpawnTask task : portalSpawnTasks.values()) {
            CompoundTag portalTag = new CompoundTag();
            portalTag.putUUID("id", task.id);
            portalTag.putString("entity", BuiltInRegistries.ENTITY_TYPE.getKey(task.entityType).toString());
            portalTag.putDouble("world_x", task.worldX);
            portalTag.putDouble("world_z", task.worldZ);
            portalTag.putFloat("yaw", task.yaw);
            portalTag.putLong("opened_at", task.openedAt);
            portalTag.putBoolean("spawned", task.spawned);
            portalTag.putLong("close_start_tick", task.closeStartTick);
            portalTag.putFloat("close_start_scale", task.closeStartScale);
            portalTag.putString("mode", task.mode.getSerializedName());
            portalTag.putInt("interval_ticks", task.intervalTicks);
            portalList.add(portalTag);
        }
        tag.put("portal_patches", portalList);

        ListTag cooldownList = new ListTag();
        cooldowns.forEach((playerId, expiry) -> {
            CompoundTag cooldownTag = new CompoundTag();
            cooldownTag.putUUID("player", playerId);
            cooldownTag.putLong("expiry", expiry);
            cooldownList.add(cooldownTag);
        });
        tag.put("cooldowns", cooldownList);

        ListTag rewardList = new ListTag();
        for (ItemStack stack : pendingRewardStacks) {
            if (!stack.isEmpty()) {
                rewardList.add(stack.saveOptional(registries));
            }
        }
        tag.put("pending_reward_stacks", rewardList);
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
        sessionStartedAt = tag.getLong("session_started_at");
        portalCloseStartedAt = tag.contains("portal_close_started_at")
                ? tag.getLong("portal_close_started_at") : Long.MIN_VALUE;
        rewardSequenceStartedAt = tag.contains(REWARD_SEQUENCE_STARTED_AT)
                ? tag.getLong(REWARD_SEQUENCE_STARTED_AT) : Long.MIN_VALUE;
        portalCloseStartProgress = tag.getFloat("portal_close_start_progress");
        distortionCloseStartAlpha = tag.getFloat("distortion_close_start_alpha");
        sessionId = tag.getBoolean("has_session") && tag.hasUUID("session_id") ? tag.getUUID("session_id") : null;
        clientActive = sessionId != null;
        clientActiveStateInitialized = false;
        activationVfxEventReceived = false;
        activationVfxStartTick = Long.MIN_VALUE;
        participants.clear();
        spawnedMobIds.clear();
        spawnQueue.clear();
        portalSpawnTasks.clear();
        cooldowns.clear();
        pendingRewardStacks.clear();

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

        ListTag portalList = tag.getList("portal_patches", CompoundTag.TAG_COMPOUND);
        for (int index = 0; index < portalList.size(); index++) {
            CompoundTag portalTag = portalList.getCompound(index);
            ResourceLocation entityId = ResourceLocation.tryParse(portalTag.getString("entity"));
            if (entityId == null || !portalTag.hasUUID("id")) {
                continue;
            }
            EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.getOptional(entityId).orElse(null);
            if (entityType == null) {
                continue;
            }
            SpawnTable.SpawnMode mode = portalTag.getString("mode").equals(SpawnTable.SpawnMode.BURST.getSerializedName())
                    ? SpawnTable.SpawnMode.BURST : SpawnTable.SpawnMode.INTERVAL;
            PortalSpawnTask task = new PortalSpawnTask(
                    portalTag.getUUID("id"), entityType, portalTag.getDouble("world_x"), portalTag.getDouble("world_z"),
                    portalTag.getFloat("yaw"), portalTag.getLong("opened_at"), mode,
                    Math.max(1, portalTag.getInt("interval_ticks"))
            );
            task.spawned = portalTag.getBoolean("spawned");
            task.closeStartTick = portalTag.contains("close_start_tick")
                    ? portalTag.getLong("close_start_tick") : NO_PORTAL_CLOSE_TICK;
            task.closeStartScale = clampProgress(portalTag.getFloat("close_start_scale"));
            portalSpawnTasks.put(task.id, task);
        }

        ListTag cooldownList = tag.getList("cooldowns", CompoundTag.TAG_COMPOUND);
        for (int index = 0; index < cooldownList.size(); index++) {
            CompoundTag cooldownTag = cooldownList.getCompound(index);
            if (cooldownTag.hasUUID("player")) {
                cooldowns.put(cooldownTag.getUUID("player"), cooldownTag.getLong("expiry"));
            }
        }

        ListTag rewardList = tag.getList("pending_reward_stacks", CompoundTag.TAG_COMPOUND);
        for (int index = 0; index < rewardList.size(); index++) {
            ItemStack stack = ItemStack.parseOptional(registries, rewardList.getCompound(index));
            if (!stack.isEmpty()) {
                pendingRewardStacks.add(stack);
            }
        }
        if (pendingRewardStacks.isEmpty()) {
            rewardSequenceStartedAt = Long.MIN_VALUE;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("rift_spawner_active", sessionId != null);
        tag.putLong(REWARD_SEQUENCE_STARTED_AT, rewardSequenceStartedAt);
        tag.putLong("portal_close_started_at", portalCloseStartedAt);
        tag.putFloat("portal_close_start_progress", portalCloseStartProgress);
        tag.putFloat("distortion_close_start_alpha", distortionCloseStartAlpha);
        ListTag portalList = new ListTag();
        for (PortalSpawnTask task : portalSpawnTasks.values()) {
            CompoundTag portalTag = new CompoundTag();
            portalTag.putUUID("id", task.id);
            portalTag.putDouble("world_x", task.worldX);
            portalTag.putDouble("world_z", task.worldZ);
            portalTag.putLong("opened_at", task.openedAt);
            portalTag.putLong("close_start_tick", task.closeStartTick);
            portalTag.putFloat("close_start_scale", task.closeStartScale);
            portalList.add(portalTag);
        }
        tag.put("portal_patches", portalList);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        updateClientActive(tag.getBoolean("rift_spawner_active"));
        rewardSequenceStartedAt = tag.contains(REWARD_SEQUENCE_STARTED_AT)
                ? tag.getLong(REWARD_SEQUENCE_STARTED_AT) : Long.MIN_VALUE;
        readPortalCloseStart(tag);
        readClientPortalPatches(tag);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        CompoundTag tag = packet.getTag();
        updateClientActive(tag.getBoolean("rift_spawner_active"));
        rewardSequenceStartedAt = tag.contains(REWARD_SEQUENCE_STARTED_AT)
                ? tag.getLong(REWARD_SEQUENCE_STARTED_AT) : Long.MIN_VALUE;
        readPortalCloseStart(tag);
        readClientPortalPatches(tag);
    }

    private void readPortalCloseStart(CompoundTag tag) {
        portalCloseStartedAt = tag.contains("portal_close_started_at")
                ? tag.getLong("portal_close_started_at") : Long.MIN_VALUE;
        portalCloseStartProgress = tag.getFloat("portal_close_start_progress");
        distortionCloseStartAlpha = tag.getFloat("distortion_close_start_alpha");
    }

    private void readClientPortalPatches(CompoundTag tag) {
        clientPortalPatches.clear();
        ListTag portalList = tag.getList("portal_patches", CompoundTag.TAG_COMPOUND);
        for (int index = 0; index < portalList.size(); index++) {
            CompoundTag portalTag = portalList.getCompound(index);
            if (!portalTag.hasUUID("id")) {
                continue;
            }
            UUID id = portalTag.getUUID("id");
            ClientPortalPatch patch = new ClientPortalPatch(
                    id,
                    portalTag.getDouble("world_x"),
                    portalTag.getDouble("world_z"),
                    portalTag.getLong("opened_at"),
                    portalTag.getLong("close_start_tick"),
                    portalTag.getFloat("close_start_scale")
            );
            clientPortalPatches.put(id, patch);
        }
        receivedSpawnVfxIds.retainAll(clientPortalPatches.keySet());
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    public record ClientPortalPatch(UUID id, double worldX, double worldZ, long openedAt,
                                    long closeStartTick, float closeStartScale) {
    }

    private record SpawnPosition(double x, double y, double z) {
    }

    private static final class PortalSpawnTask {
        private final UUID id;
        private final EntityType<?> entityType;
        private final double worldX;
        private final double worldZ;
        private final float yaw;
        private final long openedAt;
        private final SpawnTable.SpawnMode mode;
        private final int intervalTicks;
        private boolean spawned;
        private long closeStartTick = NO_PORTAL_CLOSE_TICK;
        private float closeStartScale = 1.0F;

        private PortalSpawnTask(UUID id, EntityType<?> entityType, double worldX, double worldZ, float yaw,
                                long openedAt, SpawnTable.SpawnMode mode, int intervalTicks) {
            this.id = id;
            this.entityType = entityType;
            this.worldX = worldX;
            this.worldZ = worldZ;
            this.yaw = yaw;
            this.openedAt = openedAt;
            this.mode = mode;
            this.intervalTicks = intervalTicks;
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
