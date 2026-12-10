package net.stln.magitech.content.block.block_entity.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.phys.Vec3;
import net.stln.magitech.Magitech;
import net.stln.magitech.content.block.block_entity.ManaLampPillarBlockEntity;
import net.stln.magitech.effect.visual.AdditiveRectangleRenderer;
import net.stln.magitech.effect.visual.RenderTypeTokenInit;
import net.stln.magitech.feature.element.Element;
import team.lodestar.lodestone.systems.rendering.rendeertype.RenderTypeToken;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

public class ManaLampPillarBlockEntityRenderer implements BlockEntityRenderer<ManaLampPillarBlockEntity> {
    private static final int TEXTURE_SIZE = 16;
    private static final float DISTORTION_INTENSITY = 30.0F;
    private static final float DISTORTION_MARGIN = 1.0F / DISTORTION_INTENSITY + 1.0F / TEXTURE_SIZE;
    private static final float PLANE_SIZE = 1.0F + DISTORTION_MARGIN * 2.0F;
    private static final float FACE_OFFSET = 0.501F;
    private static final float LAYER_ALPHA = 0.25F;
    private static final ResourceLocation TEXTURE = Magitech.id("textures/vfx/mana_lamp_pillar.png");
    private static final List<Layer> LAYERS = List.of(
            new Layer(Element.MANA.getPrimary(), createLayerTexture(5000.0F, 0.5F)),
            new Layer(Element.MANA.getSecondary(), createLayerTexture(5000.0F, 0.8F)),
            new Layer(Element.MANA.getPrimary().darker(), createLayerTexture(5000.0F, 1.2F)),
            new Layer(Element.MANA.getSecondary().darker(), createLayerTexture(5000.0F, 1.5F))
    );

    public ManaLampPillarBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(
            ManaLampPillarBlockEntity entity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay
    ) {
        List<AdditiveRectangleRenderer.LocalWorldPlane> planes = createSidePlanes(
                entity.getBlockPos(),
                entity.getBlockState().getValue(RotatedPillarBlock.AXIS)
        );
        for (Layer layer : LAYERS) {
            AdditiveRectangleRenderer.renderLocalWorldPlanesDoubleSidedTileGradientBatch(
                    poseStack,
                    bufferSource,
                    planes,
                    layer.texture(),
                    layer.color(),
                    layer.color(),
                    LAYER_ALPHA,
                    RenderTypeTokenInit.FIELD_EFFECT_DISTORTED,
                    TEXTURE_SIZE
            );
        }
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

    private static List<AdditiveRectangleRenderer.LocalWorldPlane> createSidePlanes(
            BlockPos blockPos,
            Direction.Axis axis
    ) {
        Vec3 blockCenter = blockPos.getCenter();
        List<AdditiveRectangleRenderer.LocalWorldPlane> planes = new ArrayList<>(4);
        for (Direction facing : sideFaces(axis)) {
            Vec3 localCenter = new Vec3(
                    0.5D + facing.getStepX() * FACE_OFFSET,
                    0.5D + facing.getStepY() * FACE_OFFSET,
                    0.5D + facing.getStepZ() * FACE_OFFSET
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
                    PLANE_SIZE,
                    PLANE_SIZE,
                    0,
                    1
            ));
        }
        return planes;
    }

    private static List<Direction> sideFaces(Direction.Axis axis) {
        return switch (axis) {
            case X -> List.of(Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH);
            case Y -> List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST);
            case Z -> List.of(Direction.UP, Direction.DOWN, Direction.EAST, Direction.WEST);
        };
    }

    private static Vec3[] getPlaneAxes(Direction facing) {
        return switch (facing) {
            case DOWN -> new Vec3[]{new Vec3(1.0D, 0.0D, 0.0D), new Vec3(0.0D, 0.0D, 1.0D)};
            case UP -> new Vec3[]{new Vec3(1.0D, 0.0D, 0.0D), new Vec3(0.0D, 0.0D, -1.0D)};
            case NORTH -> new Vec3[]{new Vec3(-1.0D, 0.0D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D)};
            case SOUTH -> new Vec3[]{new Vec3(1.0D, 0.0D, 0.0D), new Vec3(0.0D, 1.0D, 0.0D)};
            case EAST -> new Vec3[]{new Vec3(0.0D, 0.0D, -1.0D), new Vec3(0.0D, 1.0D, 0.0D)};
            case WEST -> new Vec3[]{new Vec3(0.0D, 0.0D, 1.0D), new Vec3(0.0D, 1.0D, 0.0D)};
        };
    }

    private record Layer(Color color, RenderTypeToken texture) {
    }
}
