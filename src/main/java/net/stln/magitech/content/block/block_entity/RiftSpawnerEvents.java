package net.stln.magitech.content.block.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.stln.magitech.Magitech;

import java.util.UUID;

@EventBusSubscriber(modid = Magitech.MOD_ID)
public final class RiftSpawnerEvents {
    private static final String ENTITY_SPAWNER_POS = "magitech:rift_spawner_pos";
    private static final String ENTITY_SESSION_ID = "magitech:rift_spawner_session";
    private static final String ENTITY_DIMENSION = "magitech:rift_spawner_dimension";

    private RiftSpawnerEvents() {
    }

    @SubscribeEvent
    public static void onMobDeath(LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)) {
            return;
        }

        var data = mob.getPersistentData();
        if (!isOwnedSpawnerMob(data) || !data.getString(ENTITY_DIMENSION).equals(level.dimension().location().toString())) {
            return;
        }

        BlockPos spawnerPos = BlockPos.of(data.getLong(ENTITY_SPAWNER_POS));
        if (level.hasChunkAt(spawnerPos) && level.getBlockEntity(spawnerPos) instanceof RiftSpawnerBlockEntity blockEntity) {
            UUID sessionId = data.getUUID(ENTITY_SESSION_ID);
            blockEntity.onTrackedMobDeath(mob.getUUID(), sessionId);
        }
    }

    @SubscribeEvent
    public static void onOwnedMobTick(EntityTickEvent.Pre event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)) {
            return;
        }

        var data = mob.getPersistentData();
        if (!isOwnedSpawnerMob(data)) {
            return;
        }
        if (!data.getString(ENTITY_DIMENSION).equals(level.dimension().location().toString())) {
            mob.discard();
            return;
        }

        BlockPos spawnerPos = BlockPos.of(data.getLong(ENTITY_SPAWNER_POS));
        if (!level.hasChunkAt(spawnerPos)) {
            return;
        }
        if (!(level.getBlockEntity(spawnerPos) instanceof RiftSpawnerBlockEntity blockEntity)
                || !blockEntity.isCurrentSession(data.getUUID(ENTITY_SESSION_ID))
                || !blockEntity.isTrackingMob(mob.getUUID())) {
            mob.discard();
        }
    }

    private static boolean isOwnedSpawnerMob(net.minecraft.nbt.CompoundTag data) {
        return data.contains(ENTITY_SPAWNER_POS) && data.hasUUID(ENTITY_SESSION_ID) && data.contains(ENTITY_DIMENSION);
    }
}
