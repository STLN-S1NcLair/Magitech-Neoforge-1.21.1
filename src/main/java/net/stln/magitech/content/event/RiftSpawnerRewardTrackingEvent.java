package net.stln.magitech.content.event;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.stln.magitech.Magitech;
import net.stln.magitech.content.network.RiftSpawnerRewardVFXPayload;

@EventBusSubscriber(modid = Magitech.MOD_ID)
public final class RiftSpawnerRewardTrackingEvent {
    private static final String ENTITY_REWARD_VFX = "magitech:rift_spawner_reward_vfx";
    private static final String ENTITY_REWARD_ORBIT_ACTIVE = "magitech:rift_spawner_reward_orbit_active";
    private static final String ENTITY_REWARD_ORBIT_CENTER_X = "magitech:rift_spawner_reward_orbit_center_x";
    private static final String ENTITY_REWARD_ORBIT_CENTER_Z = "magitech:rift_spawner_reward_orbit_center_z";
    private static final String ENTITY_REWARD_ORBIT_START_ANGLE = "magitech:rift_spawner_reward_orbit_start_angle";
    private static final String ENTITY_REWARD_ORBIT_DIRECTION = "magitech:rift_spawner_reward_orbit_direction";
    private static final String ENTITY_REWARD_ORBIT_RADIUS = "magitech:rift_spawner_reward_orbit_radius";
    private static final String ENTITY_REWARD_ORBIT_TICK = "magitech:rift_spawner_reward_orbit_tick";
    private static final int ORBIT_EXPANSION_TICKS = 24;
    private static final int ORBIT_REVOLUTION_TICKS = 150;
    private static final double ORBIT_GRAVITY = 0.002D / 9.0D;
    private static final double ORBIT_MAX_FALL_SPEED = 0.07D / 3.0D;
    private static final double ORBIT_RADIAL_CORRECTION = 0.35D / 3.0D;
    private static final double ORBIT_MAX_RADIAL_CORRECTION_SPEED = 0.15D / 3.0D;
    private static final double ORBIT_MAX_EXPANSION_SPEED = 0.35D / 3.0D;
    private static final double ORBIT_HORIZONTAL_RESPONSE = 0.5D;

    private RiftSpawnerRewardTrackingEvent() {
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || !(event.getTarget() instanceof ItemEntity itemEntity)
                || !itemEntity.getPersistentData().getBoolean(ENTITY_REWARD_VFX)) {
            return;
        }
        PacketDistributor.sendToPlayer(player, new RiftSpawnerRewardVFXPayload(itemEntity.getId()));
    }

    @SubscribeEvent
    public static void onRewardItemTick(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof ItemEntity itemEntity) || itemEntity.level().isClientSide) {
            return;
        }
        CompoundTag data = itemEntity.getPersistentData();
        if (!data.getBoolean(ENTITY_REWARD_ORBIT_ACTIVE)) {
            return;
        }
        if (itemEntity.onGround()) {
            itemEntity.setNoGravity(false);
            data.putBoolean(ENTITY_REWARD_ORBIT_ACTIVE, false);
            return;
        }

        itemEntity.setNoGravity(true);
        int orbitTick = data.getInt(ENTITY_REWARD_ORBIT_TICK) + 1;
        double expansionProgress = Math.min(1.0D, orbitTick / (double) ORBIT_EXPANSION_TICKS);
        double inverseProgress = 1.0D - expansionProgress;
        double expansionScale = 1.0D - inverseProgress * inverseProgress * inverseProgress;
        double radius = data.getDouble(ENTITY_REWARD_ORBIT_RADIUS) * expansionScale;
        double previousProgress = Math.min(1.0D, (orbitTick - 1.0D) / ORBIT_EXPANSION_TICKS);
        double previousInverse = 1.0D - previousProgress;
        double previousRadius = data.getDouble(ENTITY_REWARD_ORBIT_RADIUS)
                * (1.0D - previousInverse * previousInverse * previousInverse);
        double expansionSpeed = radius - previousRadius;

        double offsetX = itemEntity.getX() - data.getDouble(ENTITY_REWARD_ORBIT_CENTER_X);
        double offsetZ = itemEntity.getZ() - data.getDouble(ENTITY_REWARD_ORBIT_CENTER_Z);
        double currentRadius = Math.sqrt(offsetX * offsetX + offsetZ * offsetZ);
        double angle = currentRadius > 1.0E-4D
                ? Math.atan2(offsetZ, offsetX)
                : data.getDouble(ENTITY_REWARD_ORBIT_START_ANGLE);
        double radialX = Math.cos(angle);
        double radialZ = Math.sin(angle);
        double direction = data.getInt(ENTITY_REWARD_ORBIT_DIRECTION);
        double tangentX = -radialZ * direction;
        double tangentZ = radialX * direction;
        double radialCorrection = clamp(
                (radius - currentRadius) * ORBIT_RADIAL_CORRECTION,
                -ORBIT_MAX_RADIAL_CORRECTION_SPEED,
                ORBIT_MAX_RADIAL_CORRECTION_SPEED
        );
        double radialSpeed = clamp(
                expansionSpeed + radialCorrection,
                -ORBIT_MAX_RADIAL_CORRECTION_SPEED,
                ORBIT_MAX_EXPANSION_SPEED
        );
        double angularSpeed = Math.PI * 2.0D / ORBIT_REVOLUTION_TICKS;
        double tangentSpeed = radius * angularSpeed;
        double desiredX = radialX * radialSpeed + tangentX * tangentSpeed;
        double desiredZ = radialZ * radialSpeed + tangentZ * tangentSpeed;
        Vec3 currentMovement = itemEntity.getDeltaMovement();
        double verticalSpeed = Math.max(-ORBIT_MAX_FALL_SPEED, currentMovement.y - ORBIT_GRAVITY);
        double horizontalX = currentMovement.x + (desiredX - currentMovement.x) * ORBIT_HORIZONTAL_RESPONSE;
        double horizontalZ = currentMovement.z + (desiredZ - currentMovement.z) * ORBIT_HORIZONTAL_RESPONSE;
        itemEntity.setDeltaMovement(horizontalX, verticalSpeed, horizontalZ);
        itemEntity.hasImpulse = true;
        data.putInt(ENTITY_REWARD_ORBIT_TICK, orbitTick);
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
