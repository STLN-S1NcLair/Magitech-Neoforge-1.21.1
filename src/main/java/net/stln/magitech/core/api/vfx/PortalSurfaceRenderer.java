package net.stln.magitech.core.api.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.Objects;

/**
 * 任意のワールド空間平面に疑似奥行き付きポータル表面を描画します。
 * Renders a portal surface with pseudo-depth on any world-space plane.
 *
 * <p>呼び出し側は不透明面の深度書き込みが後続の粒子に反映されるよう、粒子描画より前のワールド描画ステージで、カメラ相対のPoseStackとBufferSourceを渡します。
 * Call this from a world-render stage before particles so the opaque surface depth write can occlude later particles, using the camera-relative pose stack and buffer source.</p>
 *
 * <pre>{@code
 * PortalSurfaceSettings settings = PortalSurfaceSettings.builder()
 *         .element(Element.MAGIC)
 *         .cloudScale(0.64F)
 *         .cloudPixelSize(0.0625F)
 *         .cloudContrast(0.85F)
 *         .cloudSaturation(0.45F)
 *         .marbleScale(1.0F)
 *         .marbleStrength(0.50F)
 *         .vortexStrength(1.25F)
 *         .viewAngleDistortion(1.0F)
 *         .starSize(0.012F)
 *         .starDensity(0.035F)
 *         .starFlowSpeed(0.2F)
 *         .parallaxStrength(1.0F)
 *         .build();
 * PortalSurfaceRenderer.render(poseStack, buffers, camera, center, right, up,
 *         2.0F, 4.0F, settings);
 * }</pre>
 */
@OnlyIn(Dist.CLIENT)
public final class PortalSurfaceRenderer {
    private static final double AXIS_EPSILON_SQUARED = 1.0E-10D;

    private PortalSurfaceRenderer() {
    }

    /**
     * 指定面へポータルを描画し、距離外または片面の裏側なら何も描画しません。後続の粒子を深度遮蔽するには、粒子描画より前のステージから呼び出してください。
     * Renders the portal on the supplied plane and skips it when culled or viewed from the back of a one-sided surface. Call from a stage before particles to depth-occlude particles drawn afterward.
     *
     * @param poseStack カメラ相対のワールド描画PoseStack / camera-relative world-render pose stack
     * @param buffers この描画に使うバッファソース / buffer source used for this render
     * @param camera 現在のワールドカメラ / active world camera
     * @param center 面の中心ワールド座標 / world-space center of the plane
     * @param right 面内の右方向軸 / in-plane right axis
     * @param up 面内の上方向軸 / in-plane up axis
     * @param width 面の幅 / plane width
     * @param height 面の高さ / plane height
     * @param settings 不透明度・色・模様などの設定 / opacity, colors, pattern, and other settings
     * @return 実際に描画した場合はtrue / true when the surface was rendered
     */
    public static boolean render(
            PoseStack poseStack,
            MultiBufferSource.BufferSource buffers,
            Camera camera,
            Vec3 center,
            Vec3 right,
            Vec3 up,
            float width,
            float height,
            PortalSurfaceSettings settings
    ) {
        Objects.requireNonNull(poseStack, "poseStack");
        Objects.requireNonNull(buffers, "buffers");
        Objects.requireNonNull(camera, "camera");
        Objects.requireNonNull(center, "center");
        Objects.requireNonNull(right, "right");
        Objects.requireNonNull(up, "up");
        Objects.requireNonNull(settings, "settings");
        if (!Float.isFinite(width) || width <= 0.0F || !Float.isFinite(height) || height <= 0.0F) {
            throw new IllegalArgumentException("Portal width and height must be finite and positive");
        }
        PortalSurfaceShape shape = PortalSurfaceShape.builder()
                .rectangle(0.0F, 0.0F, width, height)
                .build();
        return render(poseStack, buffers, camera, center, right, up, shape, settings);
    }

    /**
     * 複数の長方形の和集合で定義された面へポータルを描画します。
     * Renders a portal on the union of multiple rectangles.
     *
     * @param poseStack カメラ相対のワールド描画PoseStack / camera-relative world-render pose stack
     * @param buffers この描画に使うバッファソース / buffer source used for this render
     * @param camera 現在のワールドカメラ / active world camera
     * @param center 形状Builderで指定した座標の原点 / origin for the coordinates supplied to the shape builder
     * @param right 面内の右方向軸 / in-plane right axis
     * @param up 面内の上方向軸 / in-plane up axis
     * @param shape 描画する長方形の和集合 / union of rectangles to render
     * @param settings 不透明度・色・模様などの設定 / opacity, colors, pattern, and other settings
     * @return 実際に描画した場合はtrue / true when the surface was rendered
     */
    public static boolean render(
            PoseStack poseStack,
            MultiBufferSource.BufferSource buffers,
            Camera camera,
            Vec3 center,
            Vec3 right,
            Vec3 up,
            PortalSurfaceShape shape,
            PortalSurfaceSettings settings
    ) {
        return renderInternal(
                poseStack, buffers, camera, center, right, up,
                shape, shape, shape, 1.0F, false, settings, -1, 1
        );
    }

    /**
     * 隣接tickの距離場を補間しながら、指定時点の矩形形状へポータルを描画します。
     * Renders a portal using an interpolated distance field from adjacent ticks and a rectangle mask at the requested time.
     *
     * @param poseStack カメラ相対のワールド描画PoseStack / camera-relative world-render pose stack
     * @param buffers この描画に使うバッファソース / buffer source used for this render
     * @param camera 現在のワールドカメラ / active world camera
     * @param center 形状Builderで指定した座標の原点 / origin for the coordinates supplied to the shape builder
     * @param right 面内の右方向軸 / in-plane right axis
     * @param up 面内の上方向軸 / in-plane up axis
     * @param previousTickShape 直前tickの形状 / shape at the previous tick
     * @param currentTickShape 現tickの形状 / shape at the current tick
     * @param interpolatedShape partialTick時点の矩形形状 / rectangle shape at the partial-tick time
     * @param partialTick 隣接tick間の補間率 / interpolation factor between adjacent ticks
     * @param settings 不透明度・色・模様などの設定 / opacity, colors, pattern, and other settings
     * @return 実際に描画した場合はtrue / true when the surface was rendered
     */
    public static boolean renderInterpolated(
            PoseStack poseStack,
            MultiBufferSource.BufferSource buffers,
            Camera camera,
            Vec3 center,
            Vec3 right,
            Vec3 up,
            PortalSurfaceShape previousTickShape,
            PortalSurfaceShape currentTickShape,
            PortalSurfaceShape interpolatedShape,
            float partialTick,
            PortalSurfaceSettings settings
    ) {
        Objects.requireNonNull(previousTickShape, "previousTickShape");
        Objects.requireNonNull(currentTickShape, "currentTickShape");
        Objects.requireNonNull(interpolatedShape, "interpolatedShape");
        if (!Float.isFinite(partialTick) || partialTick < 0.0F || partialTick > 1.0F) {
            throw new IllegalArgumentException("partialTick must be between 0 and 1");
        }
        return renderInternal(
                poseStack, buffers, camera, center, right, up,
                interpolatedShape, previousTickShape, currentTickShape, partialTick, true, settings, -1, 1
        );
    }

    public static boolean renderInterpolatedAtlas(
            PoseStack poseStack,
            MultiBufferSource.BufferSource buffers,
            Camera camera,
            Vec3 center,
            Vec3 right,
            Vec3 up,
            PortalSurfaceShape previousTickShape,
            PortalSurfaceShape currentTickShape,
            PortalSurfaceShape interpolatedShape,
            float partialTick,
            PortalSurfaceSettings settings,
            int atlasSlot,
            int atlasSlotCount
    ) {
        Objects.requireNonNull(previousTickShape, "previousTickShape");
        Objects.requireNonNull(currentTickShape, "currentTickShape");
        Objects.requireNonNull(interpolatedShape, "interpolatedShape");
        if (!Float.isFinite(partialTick) || partialTick < 0.0F || partialTick > 1.0F) {
            throw new IllegalArgumentException("partialTick must be between 0 and 1");
        }
        if (atlasSlot < 0 || atlasSlotCount <= atlasSlot) {
            throw new IllegalArgumentException("Atlas slot must be within the active slot count");
        }
        return renderInternal(
                poseStack, buffers, camera, center, right, up,
                interpolatedShape, previousTickShape, currentTickShape, partialTick, true,
                settings, atlasSlot, atlasSlotCount
        );
    }

    private static boolean renderInternal(
            PoseStack poseStack,
            MultiBufferSource.BufferSource buffers,
            Camera camera,
            Vec3 center,
            Vec3 right,
            Vec3 up,
            PortalSurfaceShape shape,
            PortalSurfaceShape previousTickShape,
            PortalSurfaceShape currentTickShape,
            float shapeInterpolation,
            boolean interpolateDistanceField,
            PortalSurfaceSettings settings,
            int atlasSlot,
            int atlasSlotCount
    ) {
        Objects.requireNonNull(poseStack, "poseStack");
        Objects.requireNonNull(buffers, "buffers");
        Objects.requireNonNull(camera, "camera");
        Objects.requireNonNull(center, "center");
        Objects.requireNonNull(right, "right");
        Objects.requireNonNull(up, "up");
        Objects.requireNonNull(shape, "shape");
        Objects.requireNonNull(settings, "settings");
        requireFiniteVector(center, "center");
        requireFiniteVector(right, "right");
        requireFiniteVector(up, "up");
        if (!PortalSurfaceRenderTypes.isReady()) {
            return false;
        }

        Vec3 normalizedRight = normalizeAxis(right, "right");
        Vec3 projectedUp = up.subtract(normalizedRight.scale(up.dot(normalizedRight)));
        Vec3 normalizedUp = normalizeAxis(projectedUp, "up");
        Vec3 normal = normalizedRight.cross(normalizedUp).normalize();
        float width = shape.width();
        float height = shape.height();
        Vec3 cameraOffsetFromOrigin = camera.getPosition().subtract(center);
        if (settings.isDistanceCulling()) {
            double cameraPlaneX = cameraOffsetFromOrigin.dot(normalizedRight);
            double cameraPlaneY = cameraOffsetFromOrigin.dot(normalizedUp);
            double cameraPlaneZ = cameraOffsetFromOrigin.dot(normal);
            double nearestRectangleDistanceSquared = Double.POSITIVE_INFINITY;
            for (PortalSurfaceShape.Rectangle rectangle : shape.rectangles()) {
                double dx = Math.max(Math.abs(cameraPlaneX - rectangle.centerX()) - rectangle.width() * 0.5D, 0.0D);
                double dy = Math.max(Math.abs(cameraPlaneY - rectangle.centerY()) - rectangle.height() * 0.5D, 0.0D);
                double distanceSquared = dx * dx + dy * dy + cameraPlaneZ * cameraPlaneZ;
                nearestRectangleDistanceSquared = Math.min(nearestRectangleDistanceSquared, distanceSquared);
            }
            double maxDistance = settings.getMaxRenderDistance();
            if (nearestRectangleDistanceSquared > maxDistance * maxDistance) {
                return false;
            }
        }
        Vec3 shapeCenter = center
                .add(normalizedRight.scale(shape.centerX()))
                .add(normalizedUp.scale(shape.centerY()));
        Vec3 cameraPosition = camera.getPosition();

        Vec3 surfaceCenter = shapeCenter.add(normal.scale(settings.getSurfaceOffset()));
        float worldGridPhaseX = PortalSurfaceRenderTypes.gridPhase(
                surfaceCenter.dot(normalizedRight), settings.getPixelSize()
        );
        float worldGridPhaseY = PortalSurfaceRenderTypes.gridPhase(
                surfaceCenter.dot(normalizedUp), settings.getPixelSize()
        );
        Vec3 cameraRelativeToSurface = cameraPosition.subtract(surfaceCenter);
        double cameraLocalX = cameraRelativeToSurface.dot(normalizedRight);
        double cameraLocalY = cameraRelativeToSurface.dot(normalizedUp);
        double cameraLocalZ = cameraRelativeToSurface.dot(normal);
        if (!settings.isDoubleSided() && cameraLocalZ <= 0.0D) {
            return false;
        }

        float margin = settings.getGlowWidth();
        float shapeTexturePixelSize = settings.getPixelSize();
        boolean useAtlas = atlasSlot >= 0;
        PortalSurfaceShapeTexture.Mapping shapeTextureMapping = useAtlas
                ? PortalSurfaceShapeTexture.prepareAtlas(
                        atlasSlot, atlasSlotCount, previousTickShape, currentTickShape,
                        margin, shapeTexturePixelSize)
                : interpolateDistanceField
                        ? PortalSurfaceShapeTexture.prepare(
                                previousTickShape, currentTickShape, margin, shapeTexturePixelSize)
                        : PortalSurfaceShapeTexture.prepare(shape, margin, shapeTexturePixelSize);
        PortalSurfaceRectangleMaskTexture.Mapping rectangleMaskMapping = useAtlas
                ? PortalSurfaceRectangleMaskTexture.prepareAtlas(shape, atlasSlot)
                : PortalSurfaceRectangleMaskTexture.prepare(shape);
        PortalSurfaceRenderTypes.setDrawUniforms(
                settings,
                width,
                height,
                (float) cameraLocalX,
                (float) cameraLocalY,
                (float) cameraLocalZ,
                shapeTextureMapping,
                rectangleMaskMapping,
                worldGridPhaseX,
                worldGridPhaseY,
                noiseSeedFromOrigin(center),
                shapeInterpolation,
                useAtlas,
                atlasSlot
        );
        try {
            renderPass(
                    poseStack,
                    buffers,
                    cameraPosition,
                    surfaceCenter,
                    normalizedRight,
                    normalizedUp,
                    width,
                    height,
                    margin,
                    0,
                    PortalSurfaceRenderTypes.getSurfaceRenderType()
            );
            renderPass(
                    poseStack,
                    buffers,
                    cameraPosition,
                    surfaceCenter,
                    normalizedRight,
                    normalizedUp,
                    width,
                    height,
                    margin,
                    2,
                    PortalSurfaceRenderTypes.getDeepCloudRenderType()
            );
            renderPass(
                    poseStack,
                    buffers,
                    cameraPosition,
                    surfaceCenter,
                    normalizedRight,
                    normalizedUp,
                    width,
                    height,
                    margin,
                    1,
                    PortalSurfaceRenderTypes.getGlowRenderType()
            );
        } finally {
            PortalSurfaceRenderTypes.resetDrawUniforms();
        }
        return true;
    }

    private static void renderPass(
            PoseStack poseStack,
            MultiBufferSource.BufferSource buffers,
            Vec3 cameraPosition,
            Vec3 center,
            Vec3 right,
            Vec3 up,
            float width,
            float height,
            float margin,
            int passMode,
            RenderType renderType
    ) {
        float left = -width * 0.5F - margin;
        float rightEdge = width * 0.5F + margin;
        float bottom = -height * 0.5F - margin;
        float top = height * 0.5F + margin;
        VertexConsumer consumer = buffers.getBuffer(renderType);
        addVertex(consumer, poseStack, cameraPosition, center, right, up, left, bottom, width, height, passMode);
        addVertex(consumer, poseStack, cameraPosition, center, right, up, rightEdge, bottom, width, height, passMode);
        addVertex(consumer, poseStack, cameraPosition, center, right, up, rightEdge, top, width, height, passMode);
        addVertex(consumer, poseStack, cameraPosition, center, right, up, left, top, width, height, passMode);
        buffers.endBatch(renderType);
    }

    private static void addVertex(
            VertexConsumer consumer,
            PoseStack poseStack,
            Vec3 cameraPosition,
            Vec3 center,
            Vec3 right,
            Vec3 up,
            float localX,
            float localY,
            float width,
            float height,
            int passMode
    ) {
        Vec3 worldPosition = center.add(right.scale(localX)).add(up.scale(localY));
        float u = localX / width + 0.5F;
        float v = localY / height + 0.5F;
        VertexConsumer vertex = consumer.addVertex(
                        poseStack.last().pose(),
                        (float) (worldPosition.x - cameraPosition.x),
                        (float) (worldPosition.y - cameraPosition.y),
                        (float) (worldPosition.z - cameraPosition.z)
                );
        vertex.setColor(passMode * 85, 255, 255, 255);
        vertex.setUv(u, v);
    }

    private static Vec3 normalizeAxis(Vec3 axis, String name) {
        if (axis.lengthSqr() <= AXIS_EPSILON_SQUARED) {
            throw new IllegalArgumentException(name + " axis must not be zero");
        }
        return axis.normalize();
    }

    private static void requireFiniteVector(Vec3 vector, String name) {
        if (!Double.isFinite(vector.x) || !Double.isFinite(vector.y) || !Double.isFinite(vector.z)) {
            throw new IllegalArgumentException(name + " must contain finite coordinates");
        }
    }

    private static float noiseSeedFromOrigin(Vec3 origin) {
        long hash = mix64(Double.doubleToLongBits(origin.x) ^ 0x9E3779B97F4A7C15L);
        hash = mix64(hash ^ Double.doubleToLongBits(origin.y));
        hash = mix64(hash ^ Double.doubleToLongBits(origin.z));
        return (float) ((hash >>> 40) * (1024.0D / 16777216.0D));
    }

    private static long mix64(long value) {
        value = (value ^ (value >>> 30)) * 0xBF58476D1CE4E5B9L;
        value = (value ^ (value >>> 27)) * 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }
}
