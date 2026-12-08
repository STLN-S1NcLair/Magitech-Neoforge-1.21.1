package net.stln.magitech.internal.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.stln.magitech.Magitech;
import net.stln.magitech.internal.render.SpaceDistortionClientHandler.ActiveWave;
import net.stln.magitech.internal.render.SpaceDistortionClientHandler.PlaneRequest;
import net.stln.magitech.core.api.vfx.shader.ClientShaderProgram;
import net.stln.magitech.core.api.vfx.shader.ShaderUniformSet;
import net.stln.magitech.internal.render.shader.LodestoneClientShaderProgram;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;

import java.nio.ByteBuffer;
import java.util.List;

/**
 * 背景色と歪みベクトルを別々に描画し、背景を一度だけ再サンプルします。
 * Renders scene color and distortion vectors separately, then resamples the scene once.
 */
@OnlyIn(Dist.CLIENT)
public final class SceneDistortionRenderer {
    private static final ResourceLocation FIELD_SHADER_ID = Magitech.id("space_distortion_field");
    private static final ResourceLocation COMPOSITE_SHADER_ID = Magitech.id("space_distortion_composite");

    private static final ClientShaderProgram FIELD_SHADER = new LodestoneClientShaderProgram(
            FIELD_SHADER_ID,
            DefaultVertexFormat.POSITION_TEX
    );
    private static final ClientShaderProgram COMPOSITE_SHADER = new LodestoneClientShaderProgram(
            COMPOSITE_SHADER_ID,
            DefaultVertexFormat.POSITION_TEX
    );

    private static final RenderStateShard.OutputStateShard KEEP_CURRENT_TARGET =
            new RenderStateShard.OutputStateShard("space_distortion_current_target", () -> {
            }, () -> {
            });
    private static TextureTarget sceneCopy;
    private static TextureTarget displacementField;
    private static RenderTarget activeSceneTarget;
    private static TextureTarget activeSceneCopy;
    private static TextureTarget activeDisplacementField;

    private static final RenderStateShard.EmptyTextureStateShard DEPTH_TEXTURE =
            new RenderStateShard.EmptyTextureStateShard(
                    () -> bindTexture(0, activeSceneTarget == null ? 0 : activeSceneTarget.getDepthTextureId()),
                    () -> bindTexture(0, 0)
            );
    private static final RenderStateShard.EmptyTextureStateShard COMPOSITE_TEXTURES =
            new RenderStateShard.EmptyTextureStateShard(
                    () -> {
                        bindTexture(0, activeSceneCopy == null ? 0 : activeSceneCopy.getColorTextureId());
                        bindTexture(1, activeDisplacementField == null ? 0 : activeDisplacementField.getColorTextureId());
                    },
                    () -> {
                        bindTexture(0, 0);
                        bindTexture(1, 0);
                    }
            );

    private static final RenderType FIELD_RENDER_TYPE = createRenderType(
            "magitech_space_distortion_field",
            FIELD_SHADER,
            DEPTH_TEXTURE,
            RenderStateShard.ADDITIVE_TRANSPARENCY
    );
    private static final RenderType COMPOSITE_RENDER_TYPE = createRenderType(
            "magitech_space_distortion_composite",
            COMPOSITE_SHADER,
            COMPOSITE_TEXTURES,
            RenderStateShard.NO_TRANSPARENCY
    );

    private SceneDistortionRenderer() {
    }

    public static void registerShaders(RegisterShadersEvent event) {
        FIELD_SHADER.register(event);
        COMPOSITE_SHADER.register(event);
    }

    public static void render(
            Camera camera,
            double renderTime,
            float partialTick,
            List<PlaneRequest> planes,
            List<ActiveWave> waves
    ) {
        if (planes.isEmpty() && waves.isEmpty()) {
            return;
        }
        if (FIELD_SHADER.shader().isEmpty() || COMPOSITE_SHADER.shader().isEmpty()) {
            return;
        }

        RenderTarget mainTarget = Minecraft.getInstance().getMainRenderTarget();
        if (mainTarget.getDepthTextureId() < 0 || mainTarget.viewWidth <= 0 || mainTarget.viewHeight <= 0) {
            return;
        }
        ensureTargets(mainTarget.viewWidth, mainTarget.viewHeight);
        activeSceneTarget = mainTarget;
        activeSceneCopy = sceneCopy;
        activeDisplacementField = displacementField;

        try {
            copySceneColor(mainTarget, sceneCopy);
            displacementField.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
            displacementField.clear(false);
            displacementField.bindWrite(true);

            Vec3 viewRight = cameraRight(camera);
            Vec3 viewUp = cameraUp(camera);
            Vec3 viewForward = cameraForward(camera);
            Vec3 cameraPosition = camera.getPosition();

            for (PlaneRequest plane : planes) {
                Vec3 centerView = toViewPosition(plane.center(), cameraPosition, viewRight, viewUp, viewForward);
                Vec3 rightView = toViewDirection(plane.right(), viewRight, viewUp, viewForward);
                Vec3 upView = toViewDirection(plane.up(), viewRight, viewUp, viewForward);
                Vec3 normalView = rightView.cross(upView).normalize();
                ShaderUniformSet uniforms = ShaderUniformSet.builder()
                        .intValue("EffectType", 0)
                        .vector("PlaneCenter", (float) centerView.x, (float) centerView.y, (float) centerView.z)
                        .vector("PlaneRight", (float) rightView.x, (float) rightView.y, (float) rightView.z)
                        .vector("PlaneUp", (float) upView.x, (float) upView.y, (float) upView.z)
                        .vector("PlaneNormal", (float) normalView.x, (float) normalView.y, (float) normalView.z)
                        .vector("PlaneHalfSize", plane.width() * 0.5F, plane.height() * 0.5F)
                        .floatValue("MaxDisplacement", plane.maxDisplacementBlocks())
                        .floatValue("WaveRadius", 0.0F)
                        .floatValue("WaveMaxRadius", 0.0F)
                        .floatValue("WaveThickness", 0.0F)
                        .vector("WaveOrigin", 0.0F, 0.0F, 0.0F)
                        .floatValue("WaveFade", 0.0F)
                        .floatValue("Time", (float) (renderTime / 20.0D))
                        .build();
                drawFieldPass(uniforms);
            }

            for (ActiveWave wave : waves) {
                double elapsed = wave.interpolatedAge(partialTick);
                if (elapsed < 0.0D || elapsed > wave.durationTicks()) {
                    continue;
                }
                float lifetimeProgress = (float) (elapsed / wave.durationTicks());
                float motionProgress = wave.easeOutMotion()
                        ? easeOutCubic(lifetimeProgress)
                        : lifetimeProgress;
                float fade = wave.easeOutMotion()
                        ? 1.0F - motionProgress
                        : waveFade(lifetimeProgress);
                if (fade <= 0.0F) {
                    continue;
                }
                Vec3 originView = toViewPosition(wave.origin(), cameraPosition, viewRight, viewUp, viewForward);
                ShaderUniformSet uniforms = ShaderUniformSet.builder()
                        .intValue("EffectType", 1)
                        .vector("PlaneCenter", 0.0F, 0.0F, 0.0F)
                        .vector("PlaneRight", 1.0F, 0.0F, 0.0F)
                        .vector("PlaneUp", 0.0F, 1.0F, 0.0F)
                        .vector("PlaneNormal", 0.0F, 0.0F, 1.0F)
                        .vector("PlaneHalfSize", 0.0F, 0.0F)
                        .floatValue("MaxDisplacement", wave.maxDisplacementBlocks())
                        .floatValue("WaveRadius", wave.maxRadius() * motionProgress)
                        .floatValue("WaveMaxRadius", wave.maxRadius())
                        .floatValue("WaveThickness", wave.shellThickness())
                        .vector("WaveOrigin", (float) originView.x, (float) originView.y, (float) originView.z)
                        .floatValue("WaveFade", fade)
                        .floatValue("Time", motionProgress)
                        .build();
                drawFieldPass(uniforms);
            }

            displacementField.unbindWrite();
            mainTarget.bindWrite(true);
            drawCompositePass();
        } finally {
            mainTarget.bindWrite(true);
            activeSceneTarget = null;
            activeSceneCopy = null;
            activeDisplacementField = null;
            RenderSystem.disableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
        }
    }

    private static void ensureTargets(int width, int height) {
        boolean created = sceneCopy == null || displacementField == null;
        if (sceneCopy == null) {
            sceneCopy = new TextureTarget(width, height, false, false);
        } else if (sceneCopy.viewWidth != width || sceneCopy.viewHeight != height) {
            sceneCopy.resize(width, height, false);
        }
        if (displacementField == null) {
            displacementField = new TextureTarget(width, height, false, false);
            created = true;
        } else if (displacementField.viewWidth != width || displacementField.viewHeight != height) {
            displacementField.resize(width, height, false);
            created = true;
        }

        sceneCopy.setFilterMode(GL11.GL_LINEAR);
        displacementField.setFilterMode(GL11.GL_LINEAR);
        if (created) {
            allocateFloatField(displacementField, width, height);
        }
    }

    private static void allocateFloatField(TextureTarget target, int width, int height) {
        RenderSystem.activeTexture(GL13.GL_TEXTURE0);
        GlStateManager._bindTexture(target.getColorTextureId());
        GL11.glTexImage2D(
                GL11.GL_TEXTURE_2D,
                0,
                GL30.GL_RGBA16F,
                width,
                height,
                0,
                GL11.GL_RGBA,
                GL11.GL_FLOAT,
                (ByteBuffer) null
        );
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12_CLAMP_TO_EDGE);
        GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12_CLAMP_TO_EDGE);
        GlStateManager._bindTexture(0);
        target.setClearColor(0.0F, 0.0F, 0.0F, 0.0F);
    }

    private static void copySceneColor(RenderTarget source, TextureTarget destination) {
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, source.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, destination.frameBufferId);
        GlStateManager._glBlitFrameBuffer(
                0,
                0,
                source.viewWidth,
                source.viewHeight,
                0,
                0,
                destination.viewWidth,
                destination.viewHeight,
                GL11.GL_COLOR_BUFFER_BIT,
                GL11.GL_NEAREST
        );
        source.bindWrite(true);
    }

    private static void drawFieldPass(ShaderUniformSet uniforms) {
        FIELD_SHADER.resetUniforms();
        FIELD_SHADER.applyUniforms(uniforms);
        FIELD_RENDER_TYPE.setupRenderState();
        try {
            drawFullscreenQuad();
        } finally {
            FIELD_RENDER_TYPE.clearRenderState();
        }
    }

    private static void drawCompositePass() {
        COMPOSITE_SHADER.resetUniforms();
        COMPOSITE_SHADER.applyUniforms(ShaderUniformSet.builder().build());
        COMPOSITE_RENDER_TYPE.setupRenderState();
        try {
            drawFullscreenQuad();
        } finally {
            COMPOSITE_RENDER_TYPE.clearRenderState();
        }
    }

    private static void drawFullscreenQuad() {
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.addVertex(-1.0F, -1.0F, 0.0F).setUv(0.0F, 0.0F);
        builder.addVertex(1.0F, -1.0F, 0.0F).setUv(1.0F, 0.0F);
        builder.addVertex(1.0F, 1.0F, 0.0F).setUv(1.0F, 1.0F);
        builder.addVertex(-1.0F, 1.0F, 0.0F).setUv(0.0F, 1.0F);
        BufferUploader.drawWithShader(builder.buildOrThrow());
    }

    private static RenderType createRenderType(
            String name,
            ClientShaderProgram shader,
            RenderStateShard.EmptyTextureStateShard textureState,
            RenderStateShard.TransparencyStateShard transparency
    ) {
        RenderType.CompositeState state = RenderType.CompositeState.builder()
                .setShaderState(new RenderStateShard.ShaderStateShard(() -> shader.shader().orElse(null)))
                .setTextureState(textureState)
                .setTransparencyState(transparency)
                .setDepthTestState(RenderStateShard.NO_DEPTH_TEST)
                .setCullState(RenderStateShard.NO_CULL)
                .setLightmapState(RenderStateShard.NO_LIGHTMAP)
                .setOverlayState(RenderStateShard.NO_OVERLAY)
                .setLayeringState(RenderStateShard.NO_LAYERING)
                .setOutputState(KEEP_CURRENT_TARGET)
                .setWriteMaskState(RenderStateShard.COLOR_WRITE)
                .createCompositeState(false);
        return RenderType.create(name, DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS, 256, false, false, state);
    }

    private static Vec3 cameraRight(Camera camera) {
        return vector(camera.getLeftVector()).scale(-1.0D);
    }

    private static Vec3 cameraUp(Camera camera) {
        return vector(camera.getUpVector());
    }

    private static Vec3 cameraForward(Camera camera) {
        return vector(camera.getLookVector());
    }

    private static Vec3 vector(org.joml.Vector3f vector) {
        return new Vec3(vector.x, vector.y, vector.z);
    }

    private static Vec3 toViewPosition(
            Vec3 worldPosition,
            Vec3 cameraPosition,
            Vec3 right,
            Vec3 up,
            Vec3 forward
    ) {
        Vec3 relative = worldPosition.subtract(cameraPosition);
        return new Vec3(relative.dot(right), relative.dot(up), -relative.dot(forward));
    }

    private static Vec3 toViewDirection(Vec3 worldDirection, Vec3 right, Vec3 up, Vec3 forward) {
        return new Vec3(worldDirection.dot(right), worldDirection.dot(up), -worldDirection.dot(forward)).normalize();
    }

    private static float waveFade(float progress) {
        float t = Math.max(0.0F, Math.min(1.0F, progress));
        return 1.0F - t * t * (3.0F - 2.0F * t);
    }

    private static float easeOutCubic(float progress) {
        float t = Math.max(0.0F, Math.min(1.0F, progress));
        float inverse = 1.0F - t;
        return 1.0F - inverse * inverse * inverse;
    }

    private static void bindTexture(int slot, int textureId) {
        RenderSystem.setShaderTexture(slot, textureId);
    }

    private static final int GL12_CLAMP_TO_EDGE = 33071;
}
