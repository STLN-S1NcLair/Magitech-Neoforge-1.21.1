package net.stln.magitech.core.api.vfx.camera;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.stln.magitech.Magitech;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * クライアント上の振動を保持し、カメラの回転と移動へ適用します。
 * Stores client-side shakes and applies them to camera rotation and translation.
 */
@EventBusSubscriber(modid = Magitech.MOD_ID, value = Dist.CLIENT)
public final class CameraShakeClientHandler {
    private static final double ANGULAR_FREQUENCY_PER_TICK = 3.2D;
    private static final List<ActiveShake> ACTIVE_SHAKES = new ArrayList<>();
    private static Level activeLevel;
    private static long lastUpdatedGameTime = Long.MIN_VALUE;

    private CameraShakeClientHandler() {
    }

    public static void start(
            Level level,
            Vec3 origin,
            float maxAngleDegrees,
            float maxTranslationBlocks,
            float radius,
            int durationTicks
    ) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.level != level) {
            return;
        }
        if (activeLevel != level) {
            ACTIVE_SHAKES.clear();
            activeLevel = level;
            lastUpdatedGameTime = Long.MIN_VALUE;
        }
        ACTIVE_SHAKES.add(new ActiveShake(
                origin,
                maxAngleDegrees,
                maxTranslationBlocks,
                radius,
                durationTicks,
                level.getGameTime()
        ));
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            clear();
            return;
        }
        if (activeLevel != level) {
            ACTIVE_SHAKES.clear();
            activeLevel = level;
            lastUpdatedGameTime = Long.MIN_VALUE;
        }

        long currentGameTime = level.getGameTime();
        if (currentGameTime == lastUpdatedGameTime) {
            return;
        }
        lastUpdatedGameTime = currentGameTime;

        Iterator<ActiveShake> iterator = ACTIVE_SHAKES.iterator();
        while (iterator.hasNext()) {
            ActiveShake shake = iterator.next();
            long elapsedTicks = currentGameTime - shake.startTick;
            if (elapsedTicks > shake.durationTicks) {
                iterator.remove();
                continue;
            }

            shake.previousOffset = shake.currentOffset;
            shake.currentOffset = sampleAt(shake, elapsedTicks);
        }
    }

    public static ShakeOffset sample(Camera camera, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null || camera.getEntity() == null) {
            clear();
            return ShakeOffset.ZERO;
        }
        if (activeLevel != level) {
            ACTIVE_SHAKES.clear();
            activeLevel = level;
            lastUpdatedGameTime = Long.MIN_VALUE;
        }

        Vec3 cameraPosition = camera.getPosition();
        double yawOffset = 0.0D;
        double pitchOffset = 0.0D;
        double rollOffset = 0.0D;
        double translationX = 0.0D;
        double translationY = 0.0D;
        Iterator<ActiveShake> iterator = ACTIVE_SHAKES.iterator();
        while (iterator.hasNext()) {
            ActiveShake shake = iterator.next();
            double normalizedDistance = cameraPosition.distanceTo(shake.origin) / shake.radius;
            if (normalizedDistance >= 1.0D) {
                continue;
            }
            double remainingDistance = 1.0D - normalizedDistance;
            double distanceFactor = remainingDistance * remainingDistance;

            double interpolation = easeOutCubic(partialTick);
            ShakeOffset offset = interpolate(shake.previousOffset, shake.currentOffset, interpolation);
            yawOffset += offset.yaw() * distanceFactor;
            pitchOffset += offset.pitch() * distanceFactor;
            rollOffset += offset.roll() * distanceFactor;
            translationX += offset.translationX() * distanceFactor;
            translationY += offset.translationY() * distanceFactor;
        }

        return new ShakeOffset(yawOffset, pitchOffset, rollOffset, translationX, translationY);
    }

    private static ShakeOffset sampleAt(ActiveShake shake, double elapsedTicks) {
        if (elapsedTicks < 0.0D || elapsedTicks >= shake.durationTicks) {
            return ShakeOffset.ZERO;
        }

        double timeFactor = envelope(elapsedTicks, shake.durationTicks);
        double attackFactor = easeOutCubic(Math.min(1.0D, elapsedTicks));
        double amplitude = shake.maxAngleDegrees * timeFactor * attackFactor;
        double phase = elapsedTicks * ANGULAR_FREQUENCY_PER_TICK;
        double yawOffset = Math.sin(phase) * amplitude;
        double pitchOffset = Math.sin(phase * 1.13D + 1.1D) * amplitude;
        double rollOffset = Math.sin(phase * 0.83D + 2.4D) * amplitude * 0.5D;

        double translationX = 0.0D;
        double translationY = 0.0D;
        if (shake.maxTranslationBlocks > 0.0F) {
            double translationAmplitude = timeFactor * attackFactor;
            double localX = Math.sin(phase * 0.91D);
            double localY = Math.sin(phase * 1.19D);
            double vectorLength = Math.sqrt(localX * localX + localY * localY);
            if (vectorLength > 1.0D) {
                localX /= vectorLength;
                localY /= vectorLength;
            }
            translationX = localX * shake.maxTranslationBlocks * translationAmplitude;
            translationY = localY * shake.maxTranslationBlocks * translationAmplitude;
        }

        return new ShakeOffset(yawOffset, pitchOffset, rollOffset, translationX, translationY);
    }

    private static ShakeOffset interpolate(ShakeOffset previous, ShakeOffset current, double delta) {
        return new ShakeOffset(
                lerp(previous.yaw(), current.yaw(), delta),
                lerp(previous.pitch(), current.pitch(), delta),
                lerp(previous.roll(), current.roll(), delta),
                lerp(previous.translationX(), current.translationX(), delta),
                lerp(previous.translationY(), current.translationY(), delta)
        );
    }

    private static double lerp(double start, double end, double delta) {
        return start + (end - start) * delta;
    }

    private static double clamp(double value) {
        return Math.max(0.0D, Math.min(1.0D, value));
    }

    private static double easeOutCubic(double value) {
        double clamped = clamp(value);
        double inverse = 1.0D - clamped;
        return 1.0D - inverse * inverse * inverse;
    }

    private static double envelope(double elapsedTicks, int durationTicks) {
        double normalizedTime = elapsedTicks / durationTicks;
        return 1.0D - easeOutCubic(normalizedTime);
    }

    @SubscribeEvent
    public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }

    private static void clear() {
        ACTIVE_SHAKES.clear();
        activeLevel = null;
        lastUpdatedGameTime = Long.MIN_VALUE;
    }

    private static final class ActiveShake {
        private final Vec3 origin;
        private final float maxAngleDegrees;
        private final float maxTranslationBlocks;
        private final float radius;
        private final int durationTicks;
        private final long startTick;
        private ShakeOffset previousOffset = ShakeOffset.ZERO;
        private ShakeOffset currentOffset = ShakeOffset.ZERO;
        private ActiveShake(
                Vec3 origin,
                float maxAngleDegrees,
                float maxTranslationBlocks,
                float radius,
                int durationTicks,
                long startTick
        ) {
            this.origin = origin;
            this.maxAngleDegrees = maxAngleDegrees;
            this.maxTranslationBlocks = maxTranslationBlocks;
            this.radius = radius;
            this.durationTicks = durationTicks;
            this.startTick = startTick;
        }
    }

    /**
     * 1フレーム分の回転角と画面軸移動量を保持します。
     * Stores per-frame rotation angles and screen-axis translation.
     */
    public record ShakeOffset(
            double yaw,
            double pitch,
            double roll,
            double translationX,
            double translationY
    ) {
        private static final ShakeOffset ZERO = new ShakeOffset(0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
    }
}
