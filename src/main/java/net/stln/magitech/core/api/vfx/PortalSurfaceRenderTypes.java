package net.stln.magitech.core.api.vfx;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.stln.magitech.Magitech;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypes;
import team.lodestar.lodestone.systems.rendering.StateShards;
import team.lodestar.lodestone.systems.rendering.LodestoneRenderType;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;
import team.lodestar.lodestone.systems.rendering.shader.ShaderHolder;

import java.awt.Color;
import java.util.List;
import java.util.UUID;

/**
 * ポータル表面専用のシェーダーと描画形式を管理します。
 * Owns the shader and render types dedicated to portal surfaces.
 */
@OnlyIn(Dist.CLIENT)
public final class PortalSurfaceRenderTypes {
    private static final ShaderHolder PORTAL_SURFACE_SHADER = new ShaderHolder(
            Magitech.id("portal_surface"),
            DefaultVertexFormat.POSITION_TEX_COLOR
    );
    private static final RenderTypeToken PORTAL_TEXTURE = new RenderTypeToken(
            new UUID(0x4D41474954454348L, 0x5052544C00000001L),
            PortalSurfaceShapeTexture.TEXTURE_ID
    );
    private static final RenderTypeToken PORTAL_GLOW_TEXTURE = new RenderTypeToken(
            new UUID(0x4D41474954454348L, 0x5052544C00000002L),
            PortalSurfaceShapeTexture.TEXTURE_ID
    );
    private static final RenderTypeToken PORTAL_DEEP_CLOUD_TEXTURE = new RenderTypeToken(
            new UUID(0x4D41474954454348L, 0x5052544C00000003L),
            PortalSurfaceShapeTexture.TEXTURE_ID
    );
    private static final RenderStateShard.MultiTextureStateShard PORTAL_SHAPE_TEXTURE_STATE =
            RenderStateShard.MultiTextureStateShard.builder()
                    .add(PortalSurfaceShapeTexture.TEXTURE_ID, true, false)
                    .add(PortalSurfaceRectangleMaskTexture.TEXTURE_ID, false, false)
                    .build();
    private static final RenderStateShard.MultiTextureStateShard PORTAL_SHAPE_ATLAS_TEXTURE_STATE =
            RenderStateShard.MultiTextureStateShard.builder()
                    .add(PortalSurfaceShapeTexture.ATLAS_TEXTURE_ID, true, false)
                    .add(PortalSurfaceRectangleMaskTexture.ATLAS_TEXTURE_ID, false, false)
                    .build();

    private static final RenderStateShard.TransparencyStateShard PORTAL_ADDITIVE_TRANSPARENCY =
            new RenderStateShard.TransparencyStateShard("magitech_portal_additive_transparency", () -> {
                RenderSystem.enableBlend();
                RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            }, () -> {
                RenderSystem.disableBlend();
                RenderSystem.defaultBlendFunc();
            });

    private static final LodestoneRenderType PORTAL_SURFACE = createRenderType(
            "magitech_portal_surface",
            PORTAL_TEXTURE,
            StateShards.NO_TRANSPARENCY,
            0
    );
    private static final LodestoneRenderType PORTAL_GLOW = createRenderType(
            "magitech_portal_glow",
            PORTAL_GLOW_TEXTURE,
            PORTAL_ADDITIVE_TRANSPARENCY,
            1
    );
    private static final LodestoneRenderType PORTAL_DEEP_CLOUD = createRenderType(
            "magitech_portal_deep_cloud",
            PORTAL_DEEP_CLOUD_TEXTURE,
            StateShards.ADDITIVE_TRANSPARENCY,
            2
    );
    private static PortalDrawTypes currentDrawTypes;

    private PortalSurfaceRenderTypes() {
    }

    /**
     * ポータル専用シェーダーを登録します。
     * Registers the portal-specific shader.
     */
    public static void registerShaders(RegisterShadersEvent event) {
        PortalSurfaceShapeTexture.register();
        PortalSurfaceRectangleMaskTexture.register();
        PORTAL_SURFACE_SHADER.register(event);
    }

    /**
     * 内部模様を描く半透明描画形式を返します。
     * Returns the translucent render type for the interior pattern.
     */
    public static RenderType getSurfaceRenderType() {
        return currentDrawTypes == null ? PORTAL_SURFACE : currentDrawTypes.surface();
    }

    /**
     * 縁のグローと炎状ピクセルマスクを描く加算描画形式を返します。
     * Returns the additive render type for the edge glow and flame-like pixel mask.
     */
    public static RenderType getGlowRenderType() {
        return currentDrawTypes == null ? PORTAL_GLOW : currentDrawTypes.glow();
    }

    /**
     * 深度のある暗雲を加算合成する描画形式を返します。
     * Returns the additive render type for the deep cloud layer.
     */
    public static RenderType getDeepCloudRenderType() {
        return currentDrawTypes == null ? PORTAL_DEEP_CLOUD : currentDrawTypes.deepCloud();
    }

    /**
     * ポータルシェーダーの登録完了状態を返します。
     * Returns whether the portal shader has been registered and loaded.
     */
    public static boolean isReady() {
        return PORTAL_SURFACE_SHADER.getShaderInstance() != null;
    }

    /**
     * 次にフラッシュするポータル面の全Uniform値を設定します。
     * Sets all uniform values for the next portal surface to be flushed.
     */
    public static void setDrawUniforms(
            PortalSurfaceSettings settings,
            float width,
            float height,
            float cameraLocalX,
            float cameraLocalY,
            float cameraLocalZ,
            PortalSurfaceShapeTexture.Mapping shapeTextureMapping
    ) {
        setDrawUniforms(settings, width, height, cameraLocalX, cameraLocalY, cameraLocalZ,
                shapeTextureMapping,
                gridPhase(shapeTextureMapping.originX(), settings.getPixelSize()),
                gridPhase(shapeTextureMapping.originY(), settings.getPixelSize()));
    }

    static void setDrawUniforms(
            PortalSurfaceSettings settings,
            float width,
            float height,
            float cameraLocalX,
            float cameraLocalY,
            float cameraLocalZ,
            PortalSurfaceShapeTexture.Mapping shapeTextureMapping,
            float worldGridPhaseX,
            float worldGridPhaseY
    ) {
        setDrawUniforms(
                settings,
                width,
                height,
                cameraLocalX,
                cameraLocalY,
                cameraLocalZ,
                shapeTextureMapping,
                null,
                worldGridPhaseX,
                worldGridPhaseY,
                0.0F
        );
    }

    static void setDrawUniforms(
            PortalSurfaceSettings settings,
            float width,
            float height,
            float cameraLocalX,
            float cameraLocalY,
            float cameraLocalZ,
            PortalSurfaceShapeTexture.Mapping shapeTextureMapping,
            PortalSurfaceRectangleMaskTexture.Mapping rectangleMaskMapping,
            float worldGridPhaseX,
            float worldGridPhaseY
    ) {
        setDrawUniforms(
                settings,
                width,
                height,
                cameraLocalX,
                cameraLocalY,
                cameraLocalZ,
                shapeTextureMapping,
                rectangleMaskMapping,
                worldGridPhaseX,
                worldGridPhaseY,
                0.0F
        );
    }

    static void setDrawUniforms(
            PortalSurfaceSettings settings,
            float width,
            float height,
            float cameraLocalX,
            float cameraLocalY,
            float cameraLocalZ,
            PortalSurfaceShapeTexture.Mapping shapeTextureMapping,
            PortalSurfaceRectangleMaskTexture.Mapping rectangleMaskMapping,
            float worldGridPhaseX,
            float worldGridPhaseY,
            float portalNoiseSeed
    ) {
        setDrawUniforms(
                settings,
                width,
                height,
                cameraLocalX,
                cameraLocalY,
                cameraLocalZ,
                shapeTextureMapping,
                rectangleMaskMapping,
                worldGridPhaseX,
                worldGridPhaseY,
                portalNoiseSeed,
                1.0F
        );
    }

    static void setDrawUniforms(
            PortalSurfaceSettings settings,
            float width,
            float height,
            float cameraLocalX,
            float cameraLocalY,
            float cameraLocalZ,
            PortalSurfaceShapeTexture.Mapping shapeTextureMapping,
            PortalSurfaceRectangleMaskTexture.Mapping rectangleMaskMapping,
            float worldGridPhaseX,
            float worldGridPhaseY,
            float portalNoiseSeed,
            float shapeInterpolation
    ) {
        setDrawUniforms(settings, width, height, cameraLocalX, cameraLocalY, cameraLocalZ,
                shapeTextureMapping, rectangleMaskMapping, worldGridPhaseX, worldGridPhaseY,
                portalNoiseSeed, shapeInterpolation, false, -1);
    }

    static void setDrawUniforms(
            PortalSurfaceSettings settings,
            float width,
            float height,
            float cameraLocalX,
            float cameraLocalY,
            float cameraLocalZ,
            PortalSurfaceShapeTexture.Mapping shapeTextureMapping,
            PortalSurfaceRectangleMaskTexture.Mapping rectangleMaskMapping,
            float worldGridPhaseX,
            float worldGridPhaseY,
            float portalNoiseSeed,
            float shapeInterpolation,
            boolean useAtlas,
            int atlasSlot
    ) {
        DrawUniforms uniforms = new DrawUniforms(
                settings.getPrimaryColor(),
                settings.getEdgeNoiseDarkColor(),
                settings.getEdgeNoiseDeeperColor(),
                settings.getCloudPalette(),
                settings.getEdgeGradientPalette(),
                width,
                height,
                worldGridPhaseX,
                worldGridPhaseY,
                cameraLocalX,
                cameraLocalY,
                cameraLocalZ,
                settings.getCloudScale(),
                settings.getCloudPixelSize(),
                settings.getCloudContrast(),
                settings.getFlowSpeed(),
                settings.getMarbleStrength(),
                settings.getMarbleScale(),
                settings.getStarSize(),
                settings.getStarDensity(),
                settings.getStarFlowSpeed(),
                settings.getDistortionStrength(),
                settings.getVortexStrength(),
                settings.getViewAngleDistortion(),
                settings.getParallaxStrength(),
                settings.getOpacity(),
                settings.getGlowWidth(),
                settings.getGlowStrength(),
                settings.getEdgeTintWidth(),
                settings.getEdgeTintStrength(),
                settings.getPixelSize(),
                settings.getPixelBrightness(),
                settings.getEdgeFlowSpeed(),
                settings.getEdgeFlameScale(),
                settings.getEdgeFlameStrength(),
                settings.getEdgeNoiseGammaDistancePixels(),
                settings.getEdgeNoiseGammaStrength(),
                settings.getEdgeNoiseBlackThreshold(),
                settings.getEdgeNoiseThirdColorThreshold(),
                settings.getEdgeNoisePrimaryThreshold(),
                settings.getEdgeNoiseColorTransitionWidth(),
                shapeInterpolation,
                shapeTextureMapping,
                rectangleMaskMapping,
                portalNoiseSeed
        );
        currentDrawTypes = new PortalDrawTypes(uniforms, useAtlas, atlasSlot);
    }

    static float gridPhase(double coordinate, float pixelSize) {
        double phase = coordinate - Math.floor(coordinate / pixelSize) * pixelSize;
        if (phase < 0.0D) {
            phase += pixelSize;
        }
        float result = (float) phase;
        return result >= pixelSize ? 0.0F : result;
    }

    /**
     * 描画後にUniform状態を既定値へ戻します。
     * Restores the default uniform state after rendering.
     */
    public static void resetDrawUniforms() {
        currentDrawTypes = null;
    }

    private static LodestoneRenderType createRenderType(
            String name,
            RenderTypeToken token,
            RenderStateShard.TransparencyStateShard transparency,
            int pass
    ) {
        return createRenderType(name, token, transparency, pass, PORTAL_SHAPE_TEXTURE_STATE, null);
    }

    private static LodestoneRenderType createRenderType(
            String name,
            RenderTypeToken token,
            RenderStateShard.TransparencyStateShard transparency,
            int pass,
            RenderStateShard.EmptyTextureStateShard textureState,
            DrawUniforms uniforms
    ) {
        RenderStateShard.ShaderStateShard shaderState = createPortalShaderState(uniforms);
        LodestoneRenderTypes.LodestoneCompositeStateBuilder stateBuilder = LodestoneRenderTypes.builder(
                token,
                transparency,
                shaderState,
                RenderStateShard.LEQUAL_DEPTH_TEST,
                LodestoneRenderTypes.NO_CULL,
                LodestoneRenderTypes.NO_LIGHTMAP,
                pass == 0
                        ? LodestoneRenderTypes.COLOR_DEPTH_WRITE
                        : LodestoneRenderTypes.COLOR_WRITE
        );
        stateBuilder.setTextureState(textureState);
        return createUniformRenderType(name, stateBuilder, true, uniforms);
    }

    private static RenderStateShard.ShaderStateShard createPortalShaderState(DrawUniforms uniforms) {
        return new RenderStateShard.ShaderStateShard(() -> {
            ShaderInstance shader = PORTAL_SURFACE_SHADER.getShaderInstance();
            if (shader != null && uniforms != null) {
                uniforms.apply(shader);
            }
            return shader;
        });
    }

    private static LodestoneRenderType createUniformRenderType(
            String name,
            LodestoneRenderTypes.LodestoneCompositeStateBuilder stateBuilder,
            boolean applyUniforms,
            DrawUniforms uniforms
    ) {
        return new UniformRenderType(
                name,
                DefaultVertexFormat.POSITION_TEX_COLOR,
                VertexFormat.Mode.QUADS,
                stateBuilder.createCompositeState(),
                applyUniforms,
                uniforms
        );
    }

    private static final class PortalDrawTypes {
        private final DrawUniforms uniforms;
        private final boolean useAtlas;
        private final int atlasSlot;
        private LodestoneRenderType surface;
        private LodestoneRenderType glow;
        private LodestoneRenderType deepCloud;

        private PortalDrawTypes(DrawUniforms uniforms, boolean useAtlas, int atlasSlot) {
            this.uniforms = uniforms;
            this.useAtlas = useAtlas;
            this.atlasSlot = atlasSlot;
        }

        private RenderStateShard.EmptyTextureStateShard textureState() {
            return useAtlas ? PORTAL_SHAPE_ATLAS_TEXTURE_STATE : PORTAL_SHAPE_TEXTURE_STATE;
        }

        private RenderTypeToken token(RenderTypeToken defaultToken, int pass) {
            if (!useAtlas) {
                return defaultToken;
            }
            long slot = Integer.toUnsignedLong(atlasSlot);
            return new RenderTypeToken(
                    new UUID(0x41544C4153504F52L ^ slot, 0x54414C0000000000L + pass),
                    PortalSurfaceShapeTexture.ATLAS_TEXTURE_ID
            );
        }

        private String suffix() {
            return useAtlas ? "_atlas_" + atlasSlot : "_draw";
        }

        private LodestoneRenderType surface() {
            if (surface == null) {
                surface = createRenderType("magitech_portal_surface" + suffix(), token(PORTAL_TEXTURE, 0),
                        StateShards.NO_TRANSPARENCY, 0, textureState(), uniforms);
            }
            return surface;
        }

        private LodestoneRenderType glow() {
            if (glow == null) {
                glow = createRenderType("magitech_portal_glow" + suffix(), token(PORTAL_GLOW_TEXTURE, 1),
                        PORTAL_ADDITIVE_TRANSPARENCY, 1, textureState(), uniforms);
            }
            return glow;
        }

        private LodestoneRenderType deepCloud() {
            if (deepCloud == null) {
                deepCloud = createRenderType("magitech_portal_deep_cloud" + suffix(), token(PORTAL_DEEP_CLOUD_TEXTURE, 2),
                        StateShards.ADDITIVE_TRANSPARENCY, 2, textureState(), uniforms);
            }
            return deepCloud;
        }

    }

    private static final class UniformRenderType extends LodestoneRenderType {
        private final boolean applyUniforms;
        private final DrawUniforms uniforms;

        private UniformRenderType(
                String name,
                VertexFormat format,
                VertexFormat.Mode mode,
                RenderType.CompositeState state,
                boolean applyUniforms,
                DrawUniforms uniforms
        ) {
            super(name, format, mode, 256, false, true, state, null);
            this.applyUniforms = applyUniforms;
            this.uniforms = uniforms;
        }

        @Override
        public void draw(MeshData meshData) {
            setupRenderState();
            try {
                ShaderInstance shader = RenderSystem.getShader();
                if (applyUniforms && shader != null && uniforms != null) {
                    uniforms.apply(shader);
                }
                BufferUploader.drawWithShader(meshData);
            } finally {
                clearRenderState();
            }
        }
    }

    private record DrawUniforms(
            Color primary,
            Color edgeNoiseDark,
            Color edgeNoiseDeeper,
            List<Color> cloudPalette,
            List<Color> edgeGradientPalette,
            float width,
            float height,
            float worldGridPhaseX,
            float worldGridPhaseY,
            float cameraX,
            float cameraY,
            float cameraZ,
            float cloudScale,
            float cloudPixelSize,
            float cloudContrast,
            float flowSpeed,
            float marbleStrength,
            float marbleScale,
            float starSize,
            float starDensity,
            float starFlowSpeed,
            float distortionStrength,
            float vortexStrength,
            float viewAngleDistortion,
            float parallaxStrength,
            float opacity,
            float glowWidth,
            float glowStrength,
            float edgeTintWidth,
            float edgeTintStrength,
            float pixelSize,
            float pixelBrightness,
            float edgeFlowSpeed,
            float edgeFlameScale,
            float edgeFlameStrength,
            float edgeNoiseGammaDistancePixels,
            float edgeNoiseGammaStrength,
            float edgeNoiseBlackThreshold,
            float edgeNoiseThirdColorThreshold,
            float edgeNoisePrimaryThreshold,
            float edgeNoiseColorTransitionWidth,
            float shapeInterpolation,
            PortalSurfaceShapeTexture.Mapping shapeTextureMapping,
            PortalSurfaceRectangleMaskTexture.Mapping rectangleMaskMapping,
            float portalNoiseSeed
    ) {
        private void apply(ShaderInstance shader) {
            setColor(shader, "PrimaryColor", primary);
            setColor(shader, "EdgeNoiseDarkColor", edgeNoiseDark);
            setColor(shader, "EdgeNoiseDeeperColor", edgeNoiseDeeper);
            for (int index = 0; index < cloudPalette.size(); index++) {
                setColor(shader, "CloudColor" + index, cloudPalette.get(index));
            }
            for (int index = 0; index < edgeGradientPalette.size(); index++) {
                setColor(shader, "EdgeGradientColor" + index, edgeGradientPalette.get(index));
            }
            shader.safeGetUniform("PortalSize").set(width, height);
            shader.safeGetUniform("PortalNoiseSeed").set(portalNoiseSeed);
            shader.safeGetUniform("WorldGridPhase").set(worldGridPhaseX, worldGridPhaseY);
            shader.safeGetUniform("ShapeOriginOffset").set(
                    shapeTextureMapping.originX(), shapeTextureMapping.originY());
            shader.safeGetUniform("ShapeUvTransform").set(
                    shapeTextureMapping.scaleX(), shapeTextureMapping.scaleY(),
                    shapeTextureMapping.biasX(), shapeTextureMapping.biasY());
            shader.safeGetUniform("ShapeDistanceRange").set(shapeTextureMapping.distanceRange());
            shader.safeGetUniform("ShapeInterpolation").set(shapeInterpolation);
            if (rectangleMaskMapping == null) {
                shader.safeGetUniform("RectangleMaskCount").set(-1);
                shader.safeGetUniform("RectangleMaskDataOffset").set(0);
                shader.safeGetUniform("RectangleMaskBounds").set(0.0F, 0.0F, 0.0F, 0.0F);
            } else {
                shader.safeGetUniform("RectangleMaskCount").set(rectangleMaskMapping.rectangleCount());
                shader.safeGetUniform("RectangleMaskDataOffset").set(rectangleMaskMapping.dataOffsetRow());
                shader.safeGetUniform("RectangleMaskBounds").set(
                        rectangleMaskMapping.minX(),
                        rectangleMaskMapping.minY(),
                        rectangleMaskMapping.maxX(),
                        rectangleMaskMapping.maxY()
                );
            }
            shader.safeGetUniform("CameraLocal").set(cameraX, cameraY, cameraZ);
            shader.safeGetUniform("CloudScale").set(cloudScale);
            shader.safeGetUniform("CloudPixelSize").set(cloudPixelSize);
            shader.safeGetUniform("CloudContrast").set(cloudContrast);
            shader.safeGetUniform("FlowSpeed").set(flowSpeed);
            shader.safeGetUniform("MarbleStrength").set(marbleStrength);
            shader.safeGetUniform("MarbleScale").set(marbleScale);
            shader.safeGetUniform("StarSize").set(starSize);
            shader.safeGetUniform("StarDensity").set(starDensity);
            shader.safeGetUniform("StarFlowSpeed").set(starFlowSpeed);
            shader.safeGetUniform("DistortionStrength").set(distortionStrength);
            shader.safeGetUniform("VortexStrength").set(vortexStrength);
            shader.safeGetUniform("ViewAngleDistortion").set(viewAngleDistortion);
            shader.safeGetUniform("ParallaxStrength").set(parallaxStrength);
            shader.safeGetUniform("Opacity").set(opacity);
            shader.safeGetUniform("GlowWidth").set(glowWidth);
            shader.safeGetUniform("GlowStrength").set(glowStrength);
            shader.safeGetUniform("EdgeTintWidth").set(edgeTintWidth);
            shader.safeGetUniform("EdgeTintStrength").set(edgeTintStrength);
            shader.safeGetUniform("PixelSize").set(pixelSize);
            shader.safeGetUniform("PixelBrightness").set(pixelBrightness);
            shader.safeGetUniform("EdgeFlowSpeed").set(edgeFlowSpeed);
            shader.safeGetUniform("EdgeFlameScale").set(edgeFlameScale);
            shader.safeGetUniform("EdgeFlameStrength").set(edgeFlameStrength);
            shader.safeGetUniform("EdgeNoiseGammaDistancePixels").set(edgeNoiseGammaDistancePixels);
            shader.safeGetUniform("EdgeNoiseGammaStrength").set(edgeNoiseGammaStrength);
            shader.safeGetUniform("EdgeNoiseBlackThreshold").set(edgeNoiseBlackThreshold);
            shader.safeGetUniform("EdgeNoiseThirdColorThreshold").set(edgeNoiseThirdColorThreshold);
            shader.safeGetUniform("EdgeNoisePrimaryThreshold").set(edgeNoisePrimaryThreshold);
            shader.safeGetUniform("EdgeNoiseColorTransitionWidth").set(edgeNoiseColorTransitionWidth);
        }

        private static void setColor(ShaderInstance shader, String name, Color color) {
            shader.safeGetUniform(name).set(
                    color.getRed() / 255.0F,
                    color.getGreen() / 255.0F,
                    color.getBlue() / 255.0F
            );
        }
    }
}
