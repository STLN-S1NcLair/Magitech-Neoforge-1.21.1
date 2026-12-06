package net.stln.magitech.core.api.vfx;

import net.stln.magitech.feature.element.Element;

import java.awt.Color;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * ポータル表面の外観を保持する不変設定です。
 * Immutable settings for the appearance of a portal surface.
 *
 * <p>色を個別に指定するか、Elementのprimary/secondary色を使用できます。
 * Colors can be set individually or taken from an Element's primary and secondary colors.</p>
 *
 * <pre>{@code
 * PortalSurfaceSettings settings = PortalSurfaceSettings.builder()
 *         .element(Element.MAGIC)
 *         .parallaxStrength(1.0F)
 *         .build();
 * PortalSurfaceRenderer.render(poseStack, buffers, camera, center, right, up,
 *         width, height, settings);
 * }</pre>
 */
public final class PortalSurfaceSettings {
    private static final float DEFAULT_PIXEL_SIZE = 1.0F / 16.0F;

    private final Color primaryColor;
    private final Color secondaryColor;
    private final Color edgeNoiseDarkColor;
    private final Color edgeNoiseDeeperColor;
    private final List<Color> cloudPalette;
    private final List<Color> edgeGradientPalette;
    private final float cloudScale;
    private final float cloudPixelSize;
    private final float cloudContrast;
    private final float cloudSaturation;
    private final float cloudLightnessReduction;
    private final float flowSpeed;
    private final float marbleStrength;
    private final float marbleScale;
    private final float starSize;
    private final float starDensity;
    private final float starFlowSpeed;
    private final float distortionStrength;
    private final float vortexStrength;
    private final float viewAngleDistortion;
    private final float parallaxStrength;
    private final float opacity;
    private final float glowWidth;
    private final float glowStrength;
    private final float edgeTintWidth;
    private final float edgeTintStrength;
    private final float pixelSize;
    private final float pixelBrightness;
    private final float edgeFlowSpeed;
    private final float edgeFlameScale;
    private final float edgeFlameStrength;
    private final float edgeNoiseGammaDistancePixels;
    private final float edgeNoiseGammaStrength;
    private final float edgeNoiseBlackThreshold;
    private final float edgeNoiseThirdColorThreshold;
    private final float edgeNoisePrimaryThreshold;
    private final float edgeNoiseColorTransitionWidth;
    private final float maxRenderDistance;
    private final float surfaceOffset;
    private final boolean distanceCulling;
    private final boolean doubleSided;

    private PortalSurfaceSettings(Builder builder) {
        this.primaryColor = builder.primaryColor;
        this.secondaryColor = builder.secondaryColor;
        this.edgeNoiseDarkColor = PortalSurfaceColorPalette.darkenOklch(builder.secondaryColor, 0.09);
        this.edgeNoiseDeeperColor = builder.edgeNoiseThirdColor != null
                ? builder.edgeNoiseThirdColor
                : PortalSurfaceColorPalette.darkenOklch(builder.secondaryColor, 0.24);
        this.cloudPalette = List.copyOf(Arrays.asList(
                PortalSurfaceColorPalette.create(
                        builder.primaryColor,
                        builder.secondaryColor,
                        builder.cloudSaturation,
                        builder.cloudLightnessReduction
                )
        ));
        this.edgeGradientPalette = List.copyOf(Arrays.asList(
                PortalSurfaceColorPalette.createEdgeGradient(builder.primaryColor, builder.secondaryColor)
        ));
        this.cloudScale = builder.cloudScale;
        this.cloudPixelSize = builder.cloudPixelSize;
        this.cloudContrast = builder.cloudContrast;
        this.cloudSaturation = builder.cloudSaturation;
        this.cloudLightnessReduction = builder.cloudLightnessReduction;
        this.flowSpeed = builder.flowSpeed;
        this.marbleStrength = builder.marbleStrength;
        this.marbleScale = builder.marbleScale;
        this.starSize = builder.starSize;
        this.starDensity = builder.starDensity;
        this.starFlowSpeed = builder.starFlowSpeed;
        this.distortionStrength = builder.distortionStrength;
        this.vortexStrength = builder.vortexStrength;
        this.viewAngleDistortion = builder.viewAngleDistortion;
        this.parallaxStrength = builder.parallaxStrength;
        this.opacity = builder.opacity;
        this.glowWidth = builder.glowWidth;
        this.glowStrength = builder.glowStrength;
        this.edgeTintWidth = builder.edgeTintWidth;
        this.edgeTintStrength = builder.edgeTintStrength;
        this.pixelSize = builder.pixelSize;
        this.pixelBrightness = builder.pixelBrightness;
        this.edgeFlowSpeed = builder.edgeFlowSpeed;
        this.edgeFlameScale = builder.edgeFlameScale;
        this.edgeFlameStrength = builder.edgeFlameStrength;
        this.edgeNoiseGammaDistancePixels = builder.edgeNoiseGammaDistancePixels;
        this.edgeNoiseGammaStrength = builder.edgeNoiseGammaStrength;
        this.edgeNoiseBlackThreshold = builder.edgeNoiseBlackThreshold;
        this.edgeNoiseThirdColorThreshold = builder.edgeNoiseThirdColorThreshold;
        this.edgeNoisePrimaryThreshold = builder.edgeNoisePrimaryThreshold;
        this.edgeNoiseColorTransitionWidth = builder.edgeNoiseColorTransitionWidth;
        this.maxRenderDistance = builder.maxRenderDistance;
        this.surfaceOffset = builder.surfaceOffset;
        this.distanceCulling = builder.distanceCulling;
        this.doubleSided = builder.doubleSided;
    }

    /**
     * 既定値を使うBuilderを作成します。
     * Creates a builder with the default values.
     */
    public static Builder builder() {
        return new Builder();
    }

    public Color getPrimaryColor() {
        return primaryColor;
    }

    public Color getSecondaryColor() {
        return secondaryColor;
    }

    Color getEdgeNoiseDarkColor() {
        return edgeNoiseDarkColor;
    }

    Color getEdgeNoiseDeeperColor() {
        return edgeNoiseDeeperColor;
    }

    /**
     * シェーダー用の不変な雲色パレットを返します。
     * Returns the immutable cloud-color palette used by the shader.
     */
    List<Color> getCloudPalette() {
        return cloudPalette;
    }

    /**
     * 縁とドットに使うOKLCH色勾配を返します。
     * Returns the OKLCH color gradient used by the border and dots.
     */
    List<Color> getEdgeGradientPalette() {
        return edgeGradientPalette;
    }

    public float getCloudScale() {
        return cloudScale;
    }

    public float getCloudPixelSize() {
        return cloudPixelSize;
    }

    public float getCloudContrast() {
        return cloudContrast;
    }

    /**
     * 雲パレットへ適用する最大のOKLCH明度低下量を返します。
     * Returns the maximum OKLCH lightness reduction applied to the cloud palette.
     */
    public float getCloudLightnessReduction() {
        return cloudLightnessReduction;
    }

    /**
     * 暗い雲レイヤーへ適用する彩度を返します。
     * Returns the saturation applied to the dark cloud layer.
     */
    public float getCloudSaturation() {
        return cloudSaturation;
    }

    public float getFlowSpeed() {
        return flowSpeed;
    }

    /**
     * 雲ノイズのマーブル状座標ワープの強さを返します。
     * Returns the strength of marble-like coordinate warping applied to the cloud noise.
     */
    public float getMarbleStrength() {
        return marbleStrength;
    }

    /**
     * マーブル模様の空間周波数倍率を返します。大きい値ほど模様が細かくなります。
     * Returns the spatial-frequency multiplier for marble patterns; larger values produce finer patterns.
     */
    public float getMarbleScale() {
        return marbleScale;
    }

    /**
     * 星粒の一辺をワールド単位で返します。
     * Returns the star-dot side length in world units.
     */
    public float getStarSize() {
        return starSize;
    }

    /**
     * 星粒セルに点を配置する割合を返します。
     * Returns the proportion of star cells that contain a dot.
     */
    public float getStarDensity() {
        return starDensity;
    }

    /**
     * 雲の流速に対する星粒の移流速度倍率を返します。
     * Returns the star drift multiplier relative to cloud flow speed.
     */
    public float getStarFlowSpeed() {
        return starFlowSpeed;
    }

    public float getDistortionStrength() {
        return distortionStrength;
    }

    /**
     * 雲の流れへ加える渦の強さを返します。
     * Returns the strength of vortices added to the cloud flow.
     */
    public float getVortexStrength() {
        return vortexStrength;
    }

    /**
     * ポータルローカルなカメラ座標差に比例する雲ノイズ変位の強度を返します。
     * Returns the cloud-noise displacement strength that scales linearly with portal-local camera-coordinate differences.
     */
    public float getViewAngleDistortion() {
        return viewAngleDistortion;
    }

    public float getParallaxStrength() {
        return parallaxStrength;
    }

    public float getOpacity() {
        return opacity;
    }

    public float getGlowWidth() {
        return glowWidth;
    }

    public float getGlowStrength() {
        return glowStrength;
    }

    /**
     * 縁から内側へ広がるピクセル状グローの幅を返します。
     * Returns the width of the pixelated glow extending inward from the border.
     */
    public float getEdgeTintWidth() {
        return edgeTintWidth;
    }

    /**
     * ピクセル状グローの加算強度を返します。
     * Returns the additive strength of the pixelated glow.
     */
    public float getEdgeTintStrength() {
        return edgeTintStrength;
    }

    public float getPixelSize() {
        return pixelSize;
    }

    /**
     * 縁ノイズのピクセル表示に使う加算強度を返します。
     * Returns the additive intensity used for the pixelated edge noise.
     */
    public float getPixelBrightness() {
        return pixelBrightness;
    }

    /**
     * 縁の炎状ノイズの時間方向の流速を返します。
     * Returns the time-based flow speed of the edge-flame noise.
     */
    public float getEdgeFlowSpeed() {
        return edgeFlowSpeed;
    }

    /**
     * 縁の炎状ノイズの空間周波数倍率を返します。
     * Returns the spatial-frequency multiplier of the edge-flame noise.
     */
    public float getEdgeFlameScale() {
        return edgeFlameScale;
    }

    /**
     * 縁の炎状ノイズの歪み強度を返します。
     * Returns the distortion strength of the edge-flame noise.
     */
    public float getEdgeFlameStrength() {
        return edgeFlameStrength;
    }

    /**
     * 縁ノイズのガンマ補正が目標指数へ達する距離をピクセル単位で返します。
     * Returns the pixel distance at which edge-noise gamma correction reaches its target exponent.
     */
    public float getEdgeNoiseGammaDistancePixels() {
        return edgeNoiseGammaDistancePixels;
    }

    /**
     * 境界から目標距離までに加えるガンマ指数を返します。
     * Returns the gamma-exponent increase applied from the border to the target distance.
     */
    public float getEdgeNoiseGammaStrength() {
        return edgeNoiseGammaStrength;
    }

    public float getEdgeNoiseBlackThreshold() {
        return edgeNoiseBlackThreshold;
    }

    public float getEdgeNoiseThirdColorThreshold() {
        return edgeNoiseThirdColorThreshold;
    }

    public float getEdgeNoisePrimaryThreshold() {
        return edgeNoisePrimaryThreshold;
    }

    /**
     * 縁ノイズの色閾値をまたぐグラデーション幅を返します。
     * Returns the blend width used across edge-noise color thresholds.
     */
    public float getEdgeNoiseColorTransitionWidth() {
        return edgeNoiseColorTransitionWidth;
    }

    public float getMaxRenderDistance() {
        return maxRenderDistance;
    }

    public float getSurfaceOffset() {
        return surfaceOffset;
    }

    public boolean isDistanceCulling() {
        return distanceCulling;
    }

    public boolean isDoubleSided() {
        return doubleSided;
    }

    /**
     * ポータル表面のBuilderです。
     * Builder for portal-surface settings.
     */
    public static final class Builder {
        private Color primaryColor = Element.MANA.getPrimary();
        private Color secondaryColor = Element.MANA.getSecondary();
        private Color edgeNoiseThirdColor;
        private float cloudScale = 0.64F;
        private float cloudPixelSize = DEFAULT_PIXEL_SIZE;
        private float cloudContrast = 0.85F;
        private float cloudSaturation = 0.45F;
        private float cloudLightnessReduction = 0.24F;
        private float flowSpeed = 0.3F;
        private float marbleStrength = 0.05F;
        private float marbleScale = 0.10F;
        private float starSize = 0.012F;
        private float starDensity = 0.035F;
        private float starFlowSpeed = 0.2F;
        private float distortionStrength = 0.55F;
        private float vortexStrength = 2.50F;
        private float viewAngleDistortion = 1.0F;
        private float parallaxStrength = 1.0F;
        private float opacity = 0.92F;
        private float glowWidth = 0.09F;
        private float glowStrength = 0.48F;
        private float edgeTintWidth = 0.36F;
        private float edgeTintStrength = 0.55F;
        private float pixelSize = DEFAULT_PIXEL_SIZE;
        private float pixelBrightness = 0.5F;
        private float edgeFlowSpeed = 0.3F;
        private float edgeFlameScale = 96.0F;
        private float edgeFlameStrength = 1.0F;
        private float edgeNoiseGammaDistancePixels = 4.0F;
        private float edgeNoiseGammaStrength = 1.0F;
        private float edgeNoiseBlackThreshold = 0.30F;
        private float edgeNoiseThirdColorThreshold = 0.35F;
        private float edgeNoisePrimaryThreshold = 0.45F;
        private float edgeNoiseColorTransitionWidth = 0.04F;
        private float maxRenderDistance = 128.0F;
        private float surfaceOffset = 0.0025F;
        private boolean distanceCulling = true;
        private boolean doubleSided = true;

        private Builder() {
        }

        /**
         * Elementのprimary/secondary色を雲模様と縁のOKLCH色勾配へ設定します。
         * Sets the Element's primary/secondary colors for the clouds and OKLCH edge gradient.
         */
        public Builder element(Element element) {
            Objects.requireNonNull(element, "element");
            this.primaryColor = element.getPrimary();
            this.secondaryColor = element.getSecondary();
            return this;
        }

        /**
         * primary色とsecondary色を個別に設定します。
         * Sets the primary and secondary colors individually.
         */
        public Builder colors(Color primary, Color secondary) {
            this.primaryColor = Objects.requireNonNull(primary, "primary");
            this.secondaryColor = Objects.requireNonNull(secondary, "secondary");
            return this;
        }

        /**
         * 縁ノイズの第3色を設定します。未設定時はSecondaryを暗くした色を使用します。
         * Sets the third edge-noise color. When unset, a darkened Secondary color is used.
         */
        public Builder edgeNoiseThirdColor(Color color) {
            this.edgeNoiseThirdColor = Objects.requireNonNull(color, "color");
            return this;
        }

        /**
         * 雲模様と縁のOKLCH色勾配の終点に使うprimary色を設定します。
         * Sets the primary color used by clouds and as the endpoint of the OKLCH edge gradient.
         */
        public Builder primaryColor(Color primaryColor) {
            this.primaryColor = Objects.requireNonNull(primaryColor, "primaryColor");
            return this;
        }

        /**
         * 雲模様と縁のOKLCH色勾配の始点に使うsecondary色を設定します。
         * Sets the secondary color used by clouds and as the start of the OKLCH edge gradient.
         */
        public Builder secondaryColor(Color secondaryColor) {
            this.secondaryColor = Objects.requireNonNull(secondaryColor, "secondaryColor");
            return this;
        }

        /**
         * 雲模様の基準スケールを設定します。
         * Sets the base scale of the cloud pattern.
         */
        public Builder cloudScale(float cloudScale) {
            this.cloudScale = requirePositive(cloudScale, "cloudScale");
            return this;
        }

        /**
         * 各仮想雲レイヤー上で雲模様を量子化するピクセル幅をワールド単位で設定します。
         * Sets the world-space width of cloud-pixel cells on each virtual cloud layer.
         */
        public Builder cloudPixelSize(float cloudPixelSize) {
            this.cloudPixelSize = requirePositive(cloudPixelSize, "cloudPixelSize");
            return this;
        }

        /**
         * 雲模様の明暗差と境界の鋭さを0から1の範囲で設定します。
         * Sets cloud contrast and edge sharpness in the range from 0 to 1.
         */
        public Builder cloudContrast(float cloudContrast) {
            this.cloudContrast = requireUnit(cloudContrast, "cloudContrast");
            return this;
        }

        /**
         * 暗い雲レイヤーの彩度を0から1の範囲で設定します。
         * Sets dark cloud-layer saturation in the range from 0 to 1.
         */
        public Builder cloudSaturation(float cloudSaturation) {
            this.cloudSaturation = requireUnit(cloudSaturation, "cloudSaturation");
            return this;
        }

        /**
         * 雲パレットの明るい段階ほど下げるOKLCH明度の最大量を0から0.30の範囲で設定します。
         * Sets the maximum OKLCH lightness reduction for brighter cloud-palette steps, from 0 to 0.30.
         */
        public Builder cloudLightnessReduction(float cloudLightnessReduction) {
            this.cloudLightnessReduction = requireRange(cloudLightnessReduction, 0.0F, 0.30F, "cloudLightnessReduction");
            return this;
        }

        /**
         * 雲模様の時間方向の流速を設定します。
         * Sets the time-based flow speed of the cloud pattern.
         */
        public Builder flowSpeed(float flowSpeed) {
            this.flowSpeed = requireNonNegative(flowSpeed, "flowSpeed");
            return this;
        }

        /**
         * 雲ノイズへ加えるマーブル状座標ワープの強さを設定します。
         * Sets the strength of marble-like coordinate warping applied to the cloud noise.
         */
        public Builder marbleStrength(float marbleStrength) {
            this.marbleStrength = requireUnit(marbleStrength, "marbleStrength");
            return this;
        }

        /**
         * マーブル模様の空間周波数倍率を設定します。大きい値ほど細かく、小さい値ほど渦が大きくなります。
         * Sets the spatial-frequency multiplier for marble patterns; larger values make finer swirls, while smaller values make larger swirls.
         */
        public Builder marbleScale(float marbleScale) {
            this.marbleScale = requirePositive(marbleScale, "marbleScale");
            return this;
        }

        /**
         * 星粒の一辺をワールド単位で設定します。
         * Sets the star-dot side length in world units.
         */
        public Builder starSize(float starSize) {
            this.starSize = requirePositive(starSize, "starSize");
            return this;
        }

        /**
         * 星粒セルに点を配置する割合を0から1の範囲で設定します。
         * Sets the proportion of star cells containing a dot, from 0 to 1.
         */
        public Builder starDensity(float starDensity) {
            this.starDensity = requireUnit(starDensity, "starDensity");
            return this;
        }

        /**
         * 雲の流速に対する星粒の移流速度倍率を設定します。
         * Sets the star drift multiplier relative to cloud flow speed.
         */
        public Builder starFlowSpeed(float starFlowSpeed) {
            this.starFlowSpeed = requireNonNegative(starFlowSpeed, "starFlowSpeed");
            return this;
        }

        /**
         * ノイズ座標の歪み量を設定します。
         * Sets the amount of noise-coordinate warping.
         */
        public Builder distortionStrength(float distortionStrength) {
            this.distortionStrength = requireNonNegative(distortionStrength, "distortionStrength");
            return this;
        }

        /**
         * ノイズの座標歪みに加える渦の強さを設定します。
         * Sets the vortex strength added to noise-coordinate warping.
         */
        public Builder vortexStrength(float vortexStrength) {
            this.vortexStrength = requireNonNegative(vortexStrength, "vortexStrength");
            return this;
        }

        /**
         * ピクセル化後の雲ノイズ参照変位を、カメラ座標差に比例する強さで設定します。
         * Sets the strength of post-pixelization cloud-noise lookup displacement, linear with camera-coordinate differences.
         */
        public Builder viewAngleDistortion(float viewAngleDistortion) {
            this.viewAngleDistortion = requireNonNegative(viewAngleDistortion, "viewAngleDistortion");
            return this;
        }

        /**
         * 仮想奥行きによる最大視差の強さを設定します。
         * Sets the strength of parallax from virtual depth.
         */
        public Builder parallaxStrength(float parallaxStrength) {
            this.parallaxStrength = requireNonNegative(parallaxStrength, "parallaxStrength");
            return this;
        }

        /**
         * 不透明な黒いベース上に重ねる雲・星レイヤーの強さを0から1の範囲で設定します。
         * Sets the cloud and star layer strength over the opaque black base, from 0 to 1.
         */
        public Builder opacity(float opacity) {
            this.opacity = requireUnit(opacity, "opacity");
            return this;
        }

        /**
         * 縁の外側へ広がるグロー幅をワールド単位で設定します。
         * Sets the outward glow width in world units.
         */
        public Builder glowWidth(float glowWidth) {
            this.glowWidth = requireNonNegative(glowWidth, "glowWidth");
            return this;
        }

        /**
         * 縁の外側へ広がるグローの強さを設定します。
         * Sets the strength of the outward border glow.
         */
        public Builder glowStrength(float glowStrength) {
            this.glowStrength = requireNonNegative(glowStrength, "glowStrength");
            return this;
        }

        /**
         * 縁から内側へ広がるピクセル状グローの幅をワールド単位で設定します。
         * Sets the world-space width of the pixelated glow extending inward from the border.
         */
        public Builder edgeTintWidth(float edgeTintWidth) {
            this.edgeTintWidth = requireNonNegative(edgeTintWidth, "edgeTintWidth");
            return this;
        }

        /**
         * ピクセル状グローの加算強度を設定します。
         * Sets the additive strength of the pixelated glow.
         */
        public Builder edgeTintStrength(float edgeTintStrength) {
            this.edgeTintStrength = requireNonNegative(edgeTintStrength, "edgeTintStrength");
            return this;
        }

        /**
         * ピクセル状の欠けの一辺をワールド単位で設定します。
         * Sets the side length of pixel-like gaps in world units.
         */
        public Builder pixelSize(float pixelSize) {
            this.pixelSize = requirePositive(pixelSize, "pixelSize");
            return this;
        }

        /**
         * 縁ノイズのピクセル表示に適用する加算強度を設定します。
         * Sets the additive intensity applied to the pixelated edge noise.
         */
        public Builder pixelBrightness(float pixelBrightness) {
            this.pixelBrightness = requireNonNegative(pixelBrightness, "pixelBrightness");
            return this;
        }

        /**
         * 縁の炎状ノイズが流れる速さを設定します。
         * Sets the flow speed of the edge-flame noise.
         */
        public Builder edgeFlowSpeed(float edgeFlowSpeed) {
            this.edgeFlowSpeed = requireNonNegative(edgeFlowSpeed, "edgeFlowSpeed");
            return this;
        }

        /**
         * 縁の炎状ノイズの空間周波数倍率を設定します。大きい値ほど模様が細かくなります。
         * Sets the spatial-frequency multiplier of the edge-flame noise; larger values produce finer patterns.
         */
        public Builder edgeFlameScale(float edgeFlameScale) {
            this.edgeFlameScale = requirePositive(edgeFlameScale, "edgeFlameScale");
            return this;
        }

        /**
         * 縁の炎状ノイズの歪み強度を0から1の範囲で設定します。
         * Sets the edge-flame noise distortion strength in the range from 0 to 1.
         */
        public Builder edgeFlameStrength(float edgeFlameStrength) {
            this.edgeFlameStrength = requireUnit(edgeFlameStrength, "edgeFlameStrength");
            return this;
        }

        /**
         * 縁ノイズのガンマ補正が目標指数へ達する距離をピクセル単位で設定します。
         * Sets the pixel distance at which edge-noise gamma correction reaches its target exponent.
         */
        public Builder edgeNoiseGammaDistancePixels(float edgeNoiseGammaDistancePixels) {
            this.edgeNoiseGammaDistancePixels = requirePositive(edgeNoiseGammaDistancePixels, "edgeNoiseGammaDistancePixels");
            return this;
        }

        /**
         * 境界から目標距離までに加えるガンマ指数を0以上で設定します。
         * Sets the non-negative gamma-exponent increase applied from the border to the target distance.
         */
        public Builder edgeNoiseGammaStrength(float edgeNoiseGammaStrength) {
            this.edgeNoiseGammaStrength = requireNonNegative(edgeNoiseGammaStrength, "edgeNoiseGammaStrength");
            return this;
        }

        /**
         * 距離補正後の縁ノイズを黒とPrimaryに分ける閾値を設定します。黒閾値はPrimary閾値より小さくしてください。
         * Sets the thresholds that classify distance-adjusted edge noise as black or Primary; the black threshold must be lower than the Primary threshold.
         */
        public Builder edgeNoiseThresholds(float blackCutoff, float primaryCutoff) {
            float checkedBlackCutoff = requireUnit(blackCutoff, "blackCutoff");
            float checkedPrimaryCutoff = requireUnit(primaryCutoff, "primaryCutoff");
            if (checkedBlackCutoff >= checkedPrimaryCutoff) {
                throw new IllegalArgumentException("blackCutoff must be lower than primaryCutoff");
            }
            this.edgeNoiseBlackThreshold = checkedBlackCutoff;
            this.edgeNoisePrimaryThreshold = checkedPrimaryCutoff;
            return this;
        }

        /**
         * 第3色の暗いSecondaryが終わり、通常の暗いSecondaryへ切り替わる密度閾値を設定します。
         * Sets the density threshold where the deeper Secondary color ends and the regular dark Secondary begins.
         */
        public Builder edgeNoiseThirdColorThreshold(float threshold) {
            this.edgeNoiseThirdColorThreshold = requireUnit(threshold, "threshold");
            return this;
        }

        /**
         * 縁ノイズの色閾値をまたぐグラデーション幅を0から1の範囲で設定します。
         * Sets the blend width across edge-noise color thresholds, from 0 to 1.
         */
        public Builder edgeNoiseColorTransitionWidth(float width) {
            this.edgeNoiseColorTransitionWidth = requireUnit(width, "width");
            return this;
        }

        /**
         * 距離カリングの最大距離をワールド単位で設定します。
         * Sets the maximum distance for culling in world units.
         */
        public Builder maxRenderDistance(float maxRenderDistance) {
            this.maxRenderDistance = requirePositive(maxRenderDistance, "maxRenderDistance");
            return this;
        }

        /**
         * 距離カリングの有効・無効を設定します。
         * Enables or disables distance culling.
         */
        public Builder distanceCulling(boolean distanceCulling) {
            this.distanceCulling = distanceCulling;
            return this;
        }

        /**
         * 面を両側から描画するか設定します。
         * Sets whether the surface is rendered from both sides.
         */
        public Builder doubleSided(boolean doubleSided) {
            this.doubleSided = doubleSided;
            return this;
        }

        /**
         * 面を法線方向へずらす量をワールド単位で設定します。
         * Sets the normal-direction surface offset in world units.
         */
        public Builder surfaceOffset(float surfaceOffset) {
            this.surfaceOffset = requireFinite(surfaceOffset, "surfaceOffset");
            return this;
        }

        /**
         * 検証済みの不変設定を作成します。
         * Creates validated immutable settings.
         */
        public PortalSurfaceSettings build() {
            if (edgeNoiseThirdColorThreshold <= edgeNoiseBlackThreshold
                    || edgeNoiseThirdColorThreshold >= edgeNoisePrimaryThreshold) {
                throw new IllegalArgumentException(
                        "edgeNoiseThirdColorThreshold must be between the black and primary thresholds"
                );
            }
            return new PortalSurfaceSettings(this);
        }

        private static float requirePositive(float value, String name) {
            if (!Float.isFinite(value) || value <= 0.0F) {
                throw new IllegalArgumentException(name + " must be finite and positive");
            }
            return value;
        }

        private static float requireNonNegative(float value, String name) {
            if (!Float.isFinite(value) || value < 0.0F) {
                throw new IllegalArgumentException(name + " must be finite and non-negative");
            }
            return value;
        }

        private static float requireUnit(float value, String name) {
            if (!Float.isFinite(value) || value < 0.0F || value > 1.0F) {
                throw new IllegalArgumentException(name + " must be between 0 and 1");
            }
            return value;
        }

        private static float requireRange(float value, float minimum, float maximum, String name) {
            if (!Float.isFinite(value) || value < minimum || value > maximum) {
                throw new IllegalArgumentException(name + " must be between " + minimum + " and " + maximum);
            }
            return value;
        }

        private static float requireFinite(float value, String name) {
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException(name + " must be finite");
            }
            return value;
        }
    }
}
