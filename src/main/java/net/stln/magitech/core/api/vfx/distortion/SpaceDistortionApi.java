package net.stln.magitech.core.api.vfx.distortion;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.stln.magitech.content.network.SpaceDistortionPayload;
import net.stln.magitech.internal.render.SpaceDistortionClientHandler;

/**
 * 背景シーンにワールド空間の屈折効果を要求します。
 * Requests world-space refraction effects on the background scene.
 */
public final class SpaceDistortionApi {
    private static final float EXPLOSION_RADIUS_MULTIPLIER = 2.0F;
    private static final float EXPLOSION_STRENGTH_FACTOR = 0.20F;
    private static final float EXPLOSION_THICKNESS_FACTOR = 0.05F;
    private static final int EXPLOSION_DURATION_TICKS = 25;
    private static final float EXPLOSION_SYNC_DISTANCE = 64.0F;

    private SpaceDistortionApi() {
    }

    /**
     * 現在のワールド描画フレームへ矩形面のノイズ屈折を追加します。描画のたびに、AFTER_BLOCK_ENTITIESより前に呼び出してください。
     * Submits noisy refraction for a rectangular plane to the current world-render frame. Call it every frame before AFTER_BLOCK_ENTITIES.
     *
     * @param center 面の中心ワールド座標 / world-space plane center
     * @param right 面内の右方向軸 / in-plane right axis
     * @param up 面内の上方向軸 / in-plane up axis
     * @param width 面の幅（ブロック） / plane width in blocks
     * @param height 面の高さ（ブロック） / plane height in blocks
     * @param maxDisplacementBlocks 背景のワールド位置をカメラ平面上でずらす最大距離 / maximum camera-plane displacement of background world positions
     */
    @OnlyIn(Dist.CLIENT)
    public static void submitPlane(
            Vec3 center,
            Vec3 right,
            Vec3 up,
            float width,
            float height,
            float maxDisplacementBlocks
    ) {
        if (FMLEnvironment.dist != Dist.CLIENT
                || !isValidVector(center)
                || !isValidVector(right)
                || !isValidVector(up)
                || !Float.isFinite(width) || width <= 0.0F
                || !Float.isFinite(height) || height <= 0.0F
                || !Float.isFinite(maxDisplacementBlocks) || maxDisplacementBlocks <= 0.0F) {
            return;
        }
        SpaceDistortionClientHandler.submitPlane(center, right, up, width, height, maxDisplacementBlocks);
    }

    /**
     * 指定したワールド空間の球状波面を開始します。サーバーからは最大半径内のプレイヤーへ同期します。
     * Starts a spherical wavefront in world space. Server calls synchronize it to players within its maximum radius.
     *
     * @param level 効果を開始するワールド / world where the effect starts
     * @param origin 波面の中心 / wavefront center
     * @param maxRadius 波面の最大半径（ブロック） / maximum wave radius in blocks
     * @param shellThickness 波面の厚さ（ブロック） / wavefront thickness in blocks
     * @param maxDisplacementBlocks 背景のワールド位置をカメラ平面上でずらす最大距離 / maximum camera-plane displacement of background world positions
     * @param durationTicks 継続時間（tick） / duration in ticks
     */
    public static void wave(
            Level level,
            Vec3 origin,
            float maxRadius,
            float shellThickness,
            float maxDisplacementBlocks,
            int durationTicks
    ) {
        wave(level, origin, maxRadius, shellThickness, maxDisplacementBlocks, durationTicks, maxRadius, false);
    }

    private static void wave(
            Level level,
            Vec3 origin,
            float maxRadius,
            float shellThickness,
            float maxDisplacementBlocks,
            int durationTicks,
            float syncDistance,
            boolean easeOutMotion
    ) {
        if (level == null || !isValidVector(origin)
                || !Float.isFinite(maxRadius) || maxRadius <= 0.0F
                || !Float.isFinite(shellThickness) || shellThickness <= 0.0F
                || !Float.isFinite(maxDisplacementBlocks) || maxDisplacementBlocks <= 0.0F
                || !Float.isFinite(syncDistance) || syncDistance <= 0.0F
                || durationTicks <= 0) {
            return;
        }

        if (level.isClientSide) {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                SpaceDistortionClientHandler.startWave(
                        level,
                        origin,
                        maxRadius,
                        shellThickness,
                        maxDisplacementBlocks,
                        durationTicks,
                        easeOutMotion
                );
            }
            return;
        }

        if (level instanceof ServerLevel serverLevel) {
            SpaceDistortionPayload payload = new SpaceDistortionPayload(
                    origin.x,
                    origin.y,
                    origin.z,
                    maxRadius,
                    shellThickness,
                    maxDisplacementBlocks,
                    durationTicks,
                    easeOutMotion
            );
            PacketDistributor.sendToPlayersNear(
                    serverLevel,
                    null,
                    origin.x,
                    origin.y,
                    origin.z,
                    syncDistance,
                    payload
            );
        }
    }

    /**
     * 爆発半径から既定の球状屈折波面を開始し、サーバーからは爆心の64ブロック以内へ同期します。
     * Starts a default spherical refraction wavefront derived from an explosion radius and synchronizes it within 64 blocks on the server.
     *
     * @param level 爆発が発生したワールド / world where the explosion occurred
     * @param origin 爆発の起点 / explosion origin
     * @param explosionRadius 爆発半径 / explosion radius
     */
    public static void explosion(Level level, Vec3 origin, float explosionRadius) {
        if (!Float.isFinite(explosionRadius) || explosionRadius <= 0.0F) {
            return;
        }
        float maxRadius = explosionRadius * EXPLOSION_RADIUS_MULTIPLIER;
        wave(
                level,
                origin,
                maxRadius,
                maxRadius * EXPLOSION_THICKNESS_FACTOR,
                explosionRadius * EXPLOSION_STRENGTH_FACTOR,
                EXPLOSION_DURATION_TICKS,
                EXPLOSION_SYNC_DISTANCE,
                true
        );
    }

    private static boolean isValidVector(Vec3 vector) {
        return vector != null
                && Double.isFinite(vector.x)
                && Double.isFinite(vector.y)
                && Double.isFinite(vector.z);
    }
}
