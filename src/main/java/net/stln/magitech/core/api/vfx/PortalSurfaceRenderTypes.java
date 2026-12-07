package net.stln.magitech.core.api.vfx;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.stln.magitech.core.api.vfx.shader.ClientShaderProgram;
import net.stln.magitech.core.api.vfx.shader.ShaderRenderTypeFactory;
import net.stln.magitech.core.api.vfx.shader.ShaderRenderTypeRequest;
import net.stln.magitech.core.api.vfx.shader.ShaderUniformSet;
import net.stln.magitech.internal.render.shader.LodestoneClientShaderProgram;

import java.awt.Color;
import java.util.List;

/**
 * ポータル表面専用のシェーダーと描画形式を管理します。
 * Owns the shader and render types dedicated to portal surfaces.
 */
@OnlyIn(Dist.CLIENT)
public final class PortalSurfaceRenderTypes {
    private static final ClientShaderProgram PORTAL_SURFACE_SHADER = new LodestoneClientShaderProgram(
            ResourceLocation.fromNamespaceAndPath("magitech", "portal_surface"),
            DefaultVertexFormat.POSITION_TEX_COLOR
    );

    private static final RenderStateShard.TransparencyStateShard PORTAL_ADDITIVE_TRANSPARENCY =
            new RenderStateShard.TransparencyStateShard("magitech_portal_additive_transparency", () -> {
                RenderSystem.enableBlend();
                RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            }, () -> {
                RenderSystem.disableBlend();
                RenderSystem.defaultBlendFunc();
            });
    private static final RenderStateShard.TransparencyStateShard PORTAL_ALPHA_ADDITIVE_TRANSPARENCY =
            new RenderStateShard.TransparencyStateShard("magitech_portal_alpha_additive_transparency", () -> {
                RenderSystem.enableBlend();
                RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            }, () -> {
                RenderSystem.disableBlend();
                RenderSystem.defaultBlendFunc();
            });

    private static final RenderType PORTAL_SURFACE = createRenderType(
            "magitech_portal_surface",
            RenderStateShard.NO_TRANSPARENCY,
            0,
            false,
            null
    );
    private static final RenderType PORTAL_GLOW = createRenderType(
            "magitech_portal_glow",
            PORTAL_ADDITIVE_TRANSPARENCY,
            1,
            false,
            null
    );
    private static final RenderType PORTAL_DEEP_CLOUD = createRenderType(
            "magitech_portal_deep_cloud",
            PORTAL_ALPHA_ADDITIVE_TRANSPARENCY,
            2,
            false,
            null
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
        return PORTAL_SURFACE_SHADER.shader().isPresent();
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

    private static RenderType createRenderType(
            String name,
            RenderStateShard.TransparencyStateShard transparency,
            int pass,
            boolean useAtlas,
            DrawUniforms uniforms
    ) {
        ShaderUniformSet shaderUniforms = uniforms == null
                ? textureUniforms(useAtlas)
                : uniforms.toShaderUniforms(useAtlas);
        ShaderRenderTypeRequest request = ShaderRenderTypeRequest.builder(name, PORTAL_SURFACE_SHADER)
                .mode(VertexFormat.Mode.QUADS)
                .uniforms(shaderUniforms)
                .transparency(transparency)
                .depthTest(RenderStateShard.LEQUAL_DEPTH_TEST)
                .cull(RenderStateShard.NO_CULL)
                .lightmap(RenderStateShard.NO_LIGHTMAP)
                .writeMask(pass == 0 ? RenderStateShard.COLOR_DEPTH_WRITE : RenderStateShard.COLOR_WRITE)
                .build();
        return ShaderRenderTypeFactory.instance().getOrCreate(request);
    }

    private static ShaderUniformSet textureUniforms(boolean useAtlas) {
        ResourceLocation shapeTexture = useAtlas
                ? PortalSurfaceShapeTexture.ATLAS_TEXTURE_ID
                : PortalSurfaceShapeTexture.TEXTURE_ID;
        ResourceLocation maskTexture = useAtlas
                ? PortalSurfaceRectangleMaskTexture.ATLAS_TEXTURE_ID
                : PortalSurfaceRectangleMaskTexture.TEXTURE_ID;
        return ShaderUniformSet.builder()
                .texture(shapeTexture, true, false)
                .texture(maskTexture, false, false)
                .build();
    }

    private static final class PortalDrawTypes {
        private final DrawUniforms uniforms;
        private final boolean useAtlas;
        private final int atlasSlot;
        private RenderType surface;
        private RenderType glow;
        private RenderType deepCloud;

        private PortalDrawTypes(DrawUniforms uniforms, boolean useAtlas, int atlasSlot) {
            this.uniforms = uniforms;
            this.useAtlas = useAtlas;
            this.atlasSlot = atlasSlot;
        }

        private String suffix() {
            return useAtlas ? "_atlas_" + atlasSlot : "_draw";
        }

        private RenderType surface() {
            if (surface == null) {
                surface = createRenderType("magitech_portal_surface" + suffix(),
                        RenderStateShard.NO_TRANSPARENCY, 0, useAtlas, uniforms);
            }
            return surface;
        }

        private RenderType glow() {
            if (glow == null) {
                glow = createRenderType("magitech_portal_glow" + suffix(),
                        PORTAL_ADDITIVE_TRANSPARENCY, 1, useAtlas, uniforms);
            }
            return glow;
        }

        private RenderType deepCloud() {
            if (deepCloud == null) {
                deepCloud = createRenderType("magitech_portal_deep_cloud" + suffix(),
                        PORTAL_ALPHA_ADDITIVE_TRANSPARENCY, 2, useAtlas, uniforms);
            }
            return deepCloud;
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
        private ShaderUniformSet toShaderUniforms(boolean useAtlas) {
            ShaderUniformSet.Builder result = ShaderUniformSet.builder()
                    .texture(useAtlas ? PortalSurfaceShapeTexture.ATLAS_TEXTURE_ID : PortalSurfaceShapeTexture.TEXTURE_ID,
                            true, false)
                    .texture(useAtlas ? PortalSurfaceRectangleMaskTexture.ATLAS_TEXTURE_ID
                                    : PortalSurfaceRectangleMaskTexture.TEXTURE_ID,
                            false, false);
            addColorUniform(result, "PrimaryColor", primary);
            addColorUniform(result, "EdgeNoiseDarkColor", edgeNoiseDark);
            addColorUniform(result, "EdgeNoiseDeeperColor", edgeNoiseDeeper);
            for (int index = 0; index < cloudPalette.size(); index++) {
                addColorUniform(result, "CloudColor" + index, cloudPalette.get(index));
            }
            for (int index = 0; index < edgeGradientPalette.size(); index++) {
                addColorUniform(result, "EdgeGradientColor" + index, edgeGradientPalette.get(index));
            }
            result.vector("PortalSize", width, height)
                    .floatValue("PortalNoiseSeed", portalNoiseSeed)
                    .vector("WorldGridPhase", worldGridPhaseX, worldGridPhaseY)
                    .vector("ShapeOriginOffset", shapeTextureMapping.originX(), shapeTextureMapping.originY())
                    .vector("ShapeUvTransform", shapeTextureMapping.scaleX(), shapeTextureMapping.scaleY(),
                            shapeTextureMapping.biasX(), shapeTextureMapping.biasY())
                    .floatValue("ShapeDistanceRange", shapeTextureMapping.distanceRange())
                    .floatValue("ShapeInterpolation", shapeInterpolation);
            if (rectangleMaskMapping == null) {
                result.intValue("RectangleMaskCount", -1)
                        .intValue("RectangleMaskDataOffset", 0)
                        .vector("RectangleMaskBounds", 0.0F, 0.0F, 0.0F, 0.0F);
            } else {
                result.intValue("RectangleMaskCount", rectangleMaskMapping.rectangleCount())
                        .intValue("RectangleMaskDataOffset", rectangleMaskMapping.dataOffsetRow())
                        .vector("RectangleMaskBounds", rectangleMaskMapping.minX(), rectangleMaskMapping.minY(),
                                rectangleMaskMapping.maxX(), rectangleMaskMapping.maxY());
            }
            return result.vector("CameraLocal", cameraX, cameraY, cameraZ)
                    .floatValue("CloudScale", cloudScale)
                    .floatValue("CloudPixelSize", cloudPixelSize)
                    .floatValue("CloudContrast", cloudContrast)
                    .floatValue("FlowSpeed", flowSpeed)
                    .floatValue("MarbleStrength", marbleStrength)
                    .floatValue("MarbleScale", marbleScale)
                    .floatValue("StarSize", starSize)
                    .floatValue("StarDensity", starDensity)
                    .floatValue("StarFlowSpeed", starFlowSpeed)
                    .floatValue("DistortionStrength", distortionStrength)
                    .floatValue("VortexStrength", vortexStrength)
                    .floatValue("ViewAngleDistortion", viewAngleDistortion)
                    .floatValue("ParallaxStrength", parallaxStrength)
                    .floatValue("Opacity", opacity)
                    .floatValue("GlowWidth", glowWidth)
                    .floatValue("GlowStrength", glowStrength)
                    .floatValue("EdgeTintWidth", edgeTintWidth)
                    .floatValue("EdgeTintStrength", edgeTintStrength)
                    .floatValue("PixelSize", pixelSize)
                    .floatValue("PixelBrightness", pixelBrightness)
                    .floatValue("EdgeFlowSpeed", edgeFlowSpeed)
                    .floatValue("EdgeFlameScale", edgeFlameScale)
                    .floatValue("EdgeFlameStrength", edgeFlameStrength)
                    .floatValue("EdgeNoiseGammaDistancePixels", edgeNoiseGammaDistancePixels)
                    .floatValue("EdgeNoiseGammaStrength", edgeNoiseGammaStrength)
                    .floatValue("EdgeNoiseBlackThreshold", edgeNoiseBlackThreshold)
                    .floatValue("EdgeNoiseThirdColorThreshold", edgeNoiseThirdColorThreshold)
                    .floatValue("EdgeNoisePrimaryThreshold", edgeNoisePrimaryThreshold)
                    .floatValue("EdgeNoiseColorTransitionWidth", edgeNoiseColorTransitionWidth)
                    .build();
        }

        private static void addColorUniform(ShaderUniformSet.Builder result, String name, Color color) {
            result.vector(name,
                    color.getRed() / 255.0F,
                    color.getGreen() / 255.0F,
                    color.getBlue() / 255.0F);
        }
    }
}
