package net.stln.magitech.core.api.vfx.camera;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.stln.magitech.content.network.CameraShakePayload;

/**
 * 距離減衰するクライアントカメラ振動を要求します。
 * Requests distance-attenuated client camera shake effects.
 */
public final class CameraShakeApi {
    private static final float EXPLOSION_STRENGTH_DEGREES = 3.0F;
    private static final float EXPLOSION_TRANSLATION_BLOCKS = 0.30F;
    private static final float EXPLOSION_RADIUS_MULTIPLIER = 12.0F;
    private static final int EXPLOSION_DURATION_TICKS = 25;

    private CameraShakeApi() {
    }

    /**
     * 爆発半径から既定の回転・移動・影響範囲・継続時間でカメラ振動を要求します。
     * Requests a camera shake using default rotation, translation, reach, and duration derived from an explosion radius.
     *
     * @param level 爆発が発生したワールド / world where the explosion occurred
     * @param origin 爆発の起点 / explosion origin
     * @param explosionRadius 爆発半径 / explosion radius
     */
    public static void shakeExplosion(Level level, Vec3 origin, float explosionRadius) {
        if (!Float.isFinite(explosionRadius) || explosionRadius <= 0.0F) {
            return;
        }
        shake(
                level,
                origin,
                EXPLOSION_STRENGTH_DEGREES,
                EXPLOSION_TRANSLATION_BLOCKS,
                explosionRadius * EXPLOSION_RADIUS_MULTIPLIER,
                EXPLOSION_DURATION_TICKS
        );
    }

    /**
     * 起点からの距離で減衰する回転振動を要求します。
     * Requests rotational shake attenuated by distance from an origin.
     *
     * @param level 効果を再生するワールド / world where the effect is played
     * @param origin 振動の起点 / shake origin
     * @param maxAngleDegrees 起点での各軸の最大角度（度） / maximum per-axis angle at the origin, in degrees
     * @param radius 影響半径（ブロック） / effect radius in blocks
     * @param durationTicks 継続時間（tick） / duration in ticks
     */
    public static void shake(
            Level level,
            Vec3 origin,
            float maxAngleDegrees,
            float radius,
            int durationTicks
    ) {
        shake(level, origin, maxAngleDegrees, 0.0F, radius, durationTicks);
    }

    /**
     * 起点からの距離で減衰する回転・平行移動のカメラ振動を要求します。
     * Requests rotational and translational camera shake attenuated by distance from an origin.
     *
     * @param level 効果を再生するワールド / world where the effect is played
     * @param origin 振動の起点 / shake origin
     * @param maxAngleDegrees 起点での各軸の最大角度（度） / maximum per-axis angle at the origin, in degrees
     * @param maxTranslationBlocks 起点での最大画面平行移動量（ブロック） / maximum screen-plane translation at the origin, in blocks
     * @param radius 影響半径（ブロック） / effect radius in blocks
     * @param durationTicks 継続時間（tick） / duration in ticks
     */
    public static void shake(
            Level level,
            Vec3 origin,
            float maxAngleDegrees,
            float maxTranslationBlocks,
            float radius,
            int durationTicks
    ) {
        if (level == null || origin == null
                || !Double.isFinite(origin.x) || !Double.isFinite(origin.y) || !Double.isFinite(origin.z)
                || !Float.isFinite(maxAngleDegrees) || maxAngleDegrees <= 0.0F
                || !Float.isFinite(maxTranslationBlocks) || maxTranslationBlocks < 0.0F
                || !Float.isFinite(radius) || radius <= 0.0F
                || durationTicks <= 0) {
            return;
        }

        if (level.isClientSide) {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                CameraShakeClientHandler.start(
                        level,
                        origin,
                        maxAngleDegrees,
                        maxTranslationBlocks,
                        radius,
                        durationTicks
                );
            }
            return;
        }

        if (level instanceof ServerLevel serverLevel) {
            CameraShakePayload payload = new CameraShakePayload(
                    origin.x,
                    origin.y,
                    origin.z,
                    maxAngleDegrees,
                    maxTranslationBlocks,
                    radius,
                    durationTicks
            );
            PacketDistributor.sendToPlayersNear(
                    serverLevel,
                    null,
                    origin.x,
                    origin.y,
                    origin.z,
                    radius,
                    payload
            );
        }
    }
}
