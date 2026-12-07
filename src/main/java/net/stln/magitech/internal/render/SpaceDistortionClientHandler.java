package net.stln.magitech.internal.render;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.stln.magitech.Magitech;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * クライアント上の空間歪みを保持し、ワールド描画へ合成します。
 * Stores client-side space distortions and composites them into world rendering.
 */
@EventBusSubscriber(modid = Magitech.MOD_ID, value = Dist.CLIENT)
public final class SpaceDistortionClientHandler {
    private static final List<PlaneRequest> FRAME_PLANES = new ArrayList<>();
    private static final List<ActiveWave> ACTIVE_WAVES = new ArrayList<>();
    private static Level activeLevel;

    private SpaceDistortionClientHandler() {
    }

    public static void submitPlane(
            Vec3 center,
            Vec3 right,
            Vec3 up,
            float width,
            float height,
            float maxDisplacementBlocks
    ) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        ensureLevel(level);

        Vec3 normalizedRight = normalize(right);
        Vec3 orthogonalUp = up.subtract(normalizedRight.scale(up.dot(normalizedRight)));
        if (normalizedRight.lengthSqr() < 1.0E-8D || orthogonalUp.lengthSqr() < 1.0E-8D) {
            return;
        }
        FRAME_PLANES.add(new PlaneRequest(
                center,
                normalizedRight,
                orthogonalUp.normalize(),
                width,
                height,
                maxDisplacementBlocks
        ));
    }

    public static void startWave(
            Level level,
            Vec3 origin,
            float maxRadius,
            float shellThickness,
            float maxDisplacementBlocks,
            int durationTicks
    ) {
        if (level == null || origin == null
                || !Double.isFinite(origin.x) || !Double.isFinite(origin.y) || !Double.isFinite(origin.z)
                || !Float.isFinite(maxRadius) || maxRadius <= 0.0F
                || !Float.isFinite(shellThickness) || shellThickness <= 0.0F
                || !Float.isFinite(maxDisplacementBlocks) || maxDisplacementBlocks <= 0.0F
                || durationTicks <= 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.level != level) {
            return;
        }
        ensureLevel(level);
        ACTIVE_WAVES.add(new ActiveWave(
                origin,
                maxRadius,
                shellThickness,
                maxDisplacementBlocks,
                durationTicks,
                level.getGameTime()
        ));
    }

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) {
        SceneDistortionRenderer.registerShaders(event);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            clearEffects();
            return;
        }
        ensureLevel(level);
        long currentGameTime = level.getGameTime();
        Iterator<ActiveWave> iterator = ACTIVE_WAVES.iterator();
        while (iterator.hasNext()) {
            ActiveWave wave = iterator.next();
            if (currentGameTime - wave.startTick >= wave.durationTicks) {
                iterator.remove();
            }
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            FRAME_PLANES.clear();
            return;
        }
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null) {
            clearEffects();
            return;
        }
        ensureLevel(level);

        Camera camera = minecraft.gameRenderer.getMainCamera();
        float partialTick = Math.max(0.0F, Math.min(1.0F,
                event.getPartialTick().getGameTimeDeltaPartialTick(false)));
        double renderTime = level.getGameTime() + partialTick;
        SceneDistortionRenderer.render(camera, renderTime, FRAME_PLANES, ACTIVE_WAVES);
        FRAME_PLANES.clear();
    }

    @SubscribeEvent
    public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clearEffects();
    }

    private static void ensureLevel(Level level) {
        if (activeLevel != level) {
            FRAME_PLANES.clear();
            ACTIVE_WAVES.clear();
            activeLevel = level;
        }
    }

    private static void clearEffects() {
        FRAME_PLANES.clear();
        ACTIVE_WAVES.clear();
        activeLevel = null;
    }

    private static Vec3 normalize(Vec3 vector) {
        if (vector == null || vector.lengthSqr() < 1.0E-8D) {
            return Vec3.ZERO;
        }
        return vector.normalize();
    }

    public record PlaneRequest(
            Vec3 center,
            Vec3 right,
            Vec3 up,
            float width,
            float height,
            float maxDisplacementBlocks
    ) {
    }

    public record ActiveWave(
            Vec3 origin,
            float maxRadius,
            float shellThickness,
            float maxDisplacementBlocks,
            int durationTicks,
            long startTick
    ) {
    }
}
