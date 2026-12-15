package net.stln.magitech.content.block.block_entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.stln.magitech.Magitech;
import net.stln.magitech.content.block.RiftSpawnerBlock;
import net.stln.magitech.content.block.block_entity.RiftSpawnerBlockEntity;
import net.stln.magitech.effect.visual.AdditiveRectangleRenderer;
import net.stln.magitech.effect.visual.RenderTypeTokenInit;
import net.stln.magitech.feature.element.Element;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class RiftSpawnerBlockEntityRenderer implements BlockEntityRenderer<RiftSpawnerBlockEntity> {
    private static final int TEXTURE_WIDTH = 16;
    private static final int TEXTURE_HEIGHT = 32;
    private static final int FIELD_TEXTURE_SIZE = 64;
    private static final float DISTORTION_INTENSITY = 30.0F;
    private static final float DISTORTION_MARGIN = 1.0F / DISTORTION_INTENSITY + 1.0F / TEXTURE_WIDTH;
    private static final float FIELD_DISTORTION_MARGIN = 0.375F / DISTORTION_INTENSITY + 1.0F / FIELD_TEXTURE_SIZE;
    private static final float FIELD_SIZE = 8.0F;
    private static final double FIELD_RENDER_MARGIN = 0.01D;
    private static final float LAYER_ALPHA = 0.25F;
    private static final float U_MIN = 0.0F;
    private static final float U_MAX = 1.0F;
    private static final float UPPER_V_MIN = 0.0F;
    private static final float UPPER_V_MAX = 24.0F / TEXTURE_HEIGHT;
    private static final float LOWER_V_MIN = UPPER_V_MAX;
    private static final float LOWER_V_MAX = 1.0F;
    private static final ResourceLocation TEXTURE = Magitech.id("textures/vfx/rift_spawner.png");
    private static final ResourceLocation FIELD_TEXTURE = Magitech.id("textures/vfx/rift_spawner_field.png");
    private static final List<Layer> LAYERS = List.of(
            new Layer(Element.HOLLOW.getPrimary(), createLayerTexture(5000.0F, 0.25F)),
            new Layer(Element.HOLLOW.getSecondary(), createLayerTexture(5000.0F, 0.4F)),
            new Layer(Element.HOLLOW.getPrimary().darker(), createLayerTexture(5000.0F, 0.6F)),
            new Layer(Element.HOLLOW.getSecondary().darker(), createLayerTexture(5000.0F, 0.75F))
    );
    private static final List<Layer> FIELD_LAYERS = List.of(
            new Layer(Element.HOLLOW.getPrimary(), createFieldLayerTexture(5000.0F, 0.125F)),
            new Layer(Element.HOLLOW.getSecondary(), createFieldLayerTexture(5000.0F, 0.2F)),
            new Layer(Element.HOLLOW.getPrimary().darker(), createFieldLayerTexture(5000.0F, 0.3F)),
            new Layer(Element.HOLLOW.getSecondary().darker(), createFieldLayerTexture(5000.0F, 0.375F))
    );

    public RiftSpawnerBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            RiftSpawnerBlockEntity entity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        if (entity.getBlockState().getValue(RiftSpawnerBlock.HALF) != DoubleBlockHalf.LOWER) {
            return;
        }
        float layerAlpha = LAYER_ALPHA * entity.getDistortionFadeProgress(partialTick);
        if (layerAlpha <= 0.0F) {
            return;
        }

        BlockPos blockPos = entity.getBlockPos();
        List<AdditiveRectangleRenderer.LocalWorldPlane> upperPlanes = createSidePlanes(
                blockPos,
                1.25D,
                0.4385D,
                1.0F,
                24.0F / 16.0F
        );
        List<AdditiveRectangleRenderer.LocalWorldPlane> lowerPlanes = createSidePlanes(
                blockPos,
                0.25D,
                0.5635D,
                1.0F,
                8.0F / 16.0F
        );
        List<AdditiveRectangleRenderer.LocalWorldPlane> fieldPlanes = createFieldPlanes(blockPos);

        for (Layer layer : LAYERS) {
            AdditiveRectangleRenderer.renderLocalWorldPlanesDoubleSidedTextureRegionGradientBatch(
                    poseStack,
                    bufferSource,
                    upperPlanes,
                    layer.texture(),
                    layer.color(),
                    layer.color(),
                    layerAlpha,
                    RenderTypeTokenInit.FIELD_EFFECT_DISTORTED,
                    TEXTURE_WIDTH,
                    TEXTURE_HEIGHT,
                    U_MIN,
                    UPPER_V_MIN,
                    U_MAX,
                    UPPER_V_MAX
            );
            AdditiveRectangleRenderer.renderLocalWorldPlanesDoubleSidedTextureRegionGradientBatch(
                    poseStack,
                    bufferSource,
                    lowerPlanes,
                    layer.texture(),
                    layer.color(),
                    layer.color(),
                    layerAlpha,
                    RenderTypeTokenInit.FIELD_EFFECT_DISTORTED,
                    TEXTURE_WIDTH,
                    TEXTURE_HEIGHT,
                    U_MIN,
                    LOWER_V_MIN,
                    U_MAX,
                    LOWER_V_MAX
            );
        }

        for (Layer layer : FIELD_LAYERS) {
            AdditiveRectangleRenderer.renderLocalWorldPlanesDoubleSidedTextureRegionGradientBatch(
                    poseStack,
                    bufferSource,
                    fieldPlanes,
                    layer.texture(),
                    layer.color(),
                    layer.color(),
                    layerAlpha,
                    RenderTypeTokenInit.FIELD_EFFECT_DISTORTED,
                    FIELD_TEXTURE_SIZE,
                    FIELD_TEXTURE_SIZE,
                    0.0F,
                    0.0F,
                    1.0F,
                    1.0F
            );
        }
    }

    @Override
    public AABB getRenderBoundingBox(RiftSpawnerBlockEntity entity) {
        BlockPos pos = entity.getBlockPos();
        double fieldRadius = FIELD_SIZE * 0.5D + FIELD_RENDER_MARGIN;
        return new AABB(
                pos.getX() + 0.5D - fieldRadius,
                pos.getY(),
                pos.getZ() + 0.5D - fieldRadius,
                pos.getX() + 0.5D + fieldRadius,
                pos.getY() + 2.0D,
                pos.getZ() + 0.5D + fieldRadius
        );
    }

    private static RenderTypeToken createLayerTexture(float timeOffset, float amplitudeScale) {
        return RenderTypeTokenInit.createWorldDistortedToken(
                TEXTURE,
                1,
                timeOffset,
                DISTORTION_MARGIN,
                amplitudeScale
        );
    }

    private static RenderTypeToken createFieldLayerTexture(float timeOffset, float amplitudeScale) {
        return RenderTypeTokenInit.createWorldDistortedToken(
                FIELD_TEXTURE,
                1,
                timeOffset,
                FIELD_DISTORTION_MARGIN,
                amplitudeScale
        );
    }

    private static List<AdditiveRectangleRenderer.LocalWorldPlane> createFieldPlanes(BlockPos blockPos) {
        Vec3 localCenter = new Vec3(0.5D, 0.002D, 0.5D);
        Vec3 worldCenter = new Vec3(blockPos.getX() + 0.5D, blockPos.getY() + 0.002D, blockPos.getZ() + 0.5D);
        Vec3 right = new Vec3(1.0D, 0.0D, 0.0D);
        Vec3 up = new Vec3(0.0D, 0.0D, -1.0D);
        return List.of(new AdditiveRectangleRenderer.LocalWorldPlane(
                localCenter,
                right,
                up,
                worldCenter,
                right,
                up,
                FIELD_SIZE,
                FIELD_SIZE,
                0,
                1
        ));
    }

    private static List<AdditiveRectangleRenderer.LocalWorldPlane> createSidePlanes(
            BlockPos blockPos,
            double centerY,
            double sideOffset,
            float width,
            float height
    ) {
        Vec3 blockCenter = blockPos.getCenter();
        List<AdditiveRectangleRenderer.LocalWorldPlane> planes = new ArrayList<>(4);
        for (Direction facing : SIDE_FACES) {
            Vec3 localCenter = new Vec3(
                    0.5D + facing.getStepX() * sideOffset,
                    centerY,
                    0.5D + facing.getStepZ() * sideOffset
            );
            Vec3[] axes = getPlaneAxes(facing);
            Vec3 worldCenter = blockCenter.add(localCenter.subtract(new Vec3(0.5D, 0.5D, 0.5D)));
            planes.add(new AdditiveRectangleRenderer.LocalWorldPlane(
                    localCenter,
                    axes[0],
                    axes[1],
                    worldCenter,
                    axes[0],
                    axes[1],
                    width,
                    height,
                    0,
                    1
            ));
        }
        return planes;
    }

    private static Vec3[] getPlaneAxes(Direction facing) {
        return switch (facing) {
            case NORTH -> new Vec3[]{new Vec3(-1.0D, 0.0D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D)};
            case SOUTH -> new Vec3[]{new Vec3(1.0D, 0.0D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D)};
            case EAST -> new Vec3[]{new Vec3(0.0D, 0.0D, -1.0D), new Vec3(0.0D, 1.0D, 0.0D)};
            case WEST -> new Vec3[]{new Vec3(0.0D, 0.0D, 1.0D), new Vec3(0.0D, 1.0D, 0.0D)};
            default -> throw new IllegalArgumentException("Rift Spawner VFX only renders on horizontal faces");
        };
    }

    private static final List<Direction> SIDE_FACES = List.of(
            Direction.NORTH,
            Direction.SOUTH,
            Direction.EAST,
            Direction.WEST
    );

    private record Layer(Color color, RenderTypeToken texture) {
    }
}
