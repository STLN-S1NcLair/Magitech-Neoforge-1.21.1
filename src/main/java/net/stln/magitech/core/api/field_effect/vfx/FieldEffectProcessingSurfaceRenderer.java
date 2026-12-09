package net.stln.magitech.core.api.field_effect.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.stln.magitech.Magitech;
import net.stln.magitech.MagitechRegistries;
import net.stln.magitech.core.api.field_effect.FieldEffectType;
import net.stln.magitech.effect.visual.FieldEffectIconRenderer;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(value = Dist.CLIENT, modid = Magitech.MOD_ID)
public final class FieldEffectProcessingSurfaceRenderer {
    private static final long EFFECT_TIMEOUT_TICKS = 12L;
    private static final long FADE_DURATION_TICKS = 6L;
    private static final double MAX_RENDER_DISTANCE = 64.0D;
    private static final double CUBE_EXPANSION = 0.05D;
    private static final double ICON_RENDERER_INSET_FROM_BLOCK_FACE = 0.20D;
    private static final double ICON_FACE_OFFSET_COMPENSATION = CUBE_EXPANSION + ICON_RENDERER_INSET_FROM_BLOCK_FACE;
    private static final float ICON_SIZE = 0.62F;

    private static final Map<BlockPos, ActiveSurfaceEffect> ACTIVE_EFFECTS = new HashMap<>();

    private static Level activeLevel;

    private FieldEffectProcessingSurfaceRenderer() {
    }

    public static void refresh(Level level, BlockPos pos, ResourceLocation fieldEffectId) {
        if (level == null || !level.isClientSide || pos == null || fieldEffectId == null) {
            return;
        }
        resetForLevel(level);
        ACTIVE_EFFECTS.put(pos.immutable(), new ActiveSurfaceEffect(fieldEffectId, level.getGameTime()));
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        Level level = minecraft.level;
        if (level == null) {
            ACTIVE_EFFECTS.clear();
            activeLevel = null;
            return;
        }
        resetForLevel(level);
        if (ACTIVE_EFFECTS.isEmpty()) {
            return;
        }

        Camera camera = minecraft.gameRenderer.getMainCamera();
        Vec3 cameraPosition = camera.getPosition();
        long gameTime = level.getGameTime();
        float partialTick = event.getPartialTick().getRealtimeDeltaTicks();
        double maxDistanceSqr = MAX_RENDER_DISTANCE * MAX_RENDER_DISTANCE;
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource bufferSource = minecraft.renderBuffers().bufferSource();

        Iterator<Map.Entry<BlockPos, ActiveSurfaceEffect>> iterator = ACTIVE_EFFECTS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<BlockPos, ActiveSurfaceEffect> entry = iterator.next();
            BlockPos pos = entry.getKey();
            ActiveSurfaceEffect effect = entry.getValue();
            long ageTicks = Math.max(0L, gameTime - effect.lastRefreshTick());
            if (ageTicks >= EFFECT_TIMEOUT_TICKS || !level.hasChunkAt(pos)) {
                iterator.remove();
                continue;
            }

            Vec3 blockCenter = Vec3.atCenterOf(pos);
            if (blockCenter.distanceToSqr(cameraPosition) > maxDistanceSqr) {
                continue;
            }

            BlockState state = level.getBlockState(pos);
            if (state.isAir()) {
                iterator.remove();
                continue;
            }

            FieldEffectType fieldEffect = MagitechRegistries.FIELD_EFFECT_TYPE.get(effect.fieldEffectId());
            if (fieldEffect == null || fieldEffect.getIconTexture() == null) {
                continue;
            }

            float age = ageTicks + partialTick;
            float fadeAlpha = age <= EFFECT_TIMEOUT_TICKS - FADE_DURATION_TICKS
                    ? 1.0F
                    : Mth.clamp((EFFECT_TIMEOUT_TICKS - age) / FADE_DURATION_TICKS, 0.0F, 1.0F);
            if (fadeAlpha <= 0.0F) {
                iterator.remove();
                continue;
            }

            renderVisibleFaceIcons(
                    poseStack,
                    bufferSource,
                    cameraPosition,
                    level,
                    pos,
                    fieldEffect,
                    fadeAlpha
            );
        }
    }

    private static void renderVisibleFaceIcons(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Vec3 cameraPosition,
            Level level,
            BlockPos pos,
            FieldEffectType fieldEffect,
            float alpha
    ) {
        Vec3 blockCenter = Vec3.atCenterOf(pos);
        Vec3 blockOriginRelativeToCamera = new Vec3(pos.getX(), pos.getY(), pos.getZ()).subtract(cameraPosition);

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = pos.relative(direction);
            if (level.hasChunkAt(neighborPos)
                    && level.getBlockState(neighborPos).isSolidRender(level, neighborPos)) {
                continue;
            }

            Vec3 outwardOffset = new Vec3(
                    direction.getStepX() * ICON_FACE_OFFSET_COMPENSATION,
                    direction.getStepY() * ICON_FACE_OFFSET_COMPENSATION,
                    direction.getStepZ() * ICON_FACE_OFFSET_COMPENSATION
            );
            Vec3 localOrigin = blockOriginRelativeToCamera.add(outwardOffset);
            poseStack.pushPose();
            try {
                poseStack.translate(localOrigin.x, localOrigin.y, localOrigin.z);
                FieldEffectIconRenderer.renderWorld(
                        poseStack,
                        bufferSource,
                        blockCenter.add(outwardOffset),
                        direction,
                        fieldEffect,
                        ICON_SIZE,
                        alpha
                );
            } finally {
                poseStack.popPose();
            }
        }
    }

    private static void resetForLevel(Level level) {
        if (activeLevel != level) {
            ACTIVE_EFFECTS.clear();
            activeLevel = level;
        }
    }

    private record ActiveSurfaceEffect(ResourceLocation fieldEffectId, long lastRefreshTick) {
    }
}
