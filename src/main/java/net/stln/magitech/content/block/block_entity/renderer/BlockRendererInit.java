package net.stln.magitech.content.block.block_entity.renderer;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.stln.magitech.Magitech;
import net.stln.magitech.content.block.BlockInit;

@EventBusSubscriber(modid = Magitech.MOD_ID, value = Dist.CLIENT)
public class BlockRendererInit {

    @SubscribeEvent
    public static void registerBlockEntityRenderer(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(BlockInit.TOOL_HANGER_ENTITY.get(), ToolHangerBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockInit.INFUSER_ENTITY.get(), InfuserBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockInit.PEDESTAL_PYLON_ENTITY.get(), PedestalPylonBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockInit.ZARDIUS_CRUCIBLE_ENTITY.get(), ZardiusCrucibleBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockInit.MANA_VESSEL_ENTITY.get(), ManaVesselBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockInit.INFUSION_ALTAR_ENTITY.get(), InfusionAltarBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockInit.ENHANCED_MANA_VESSEL_ENTITY.get(), EnhancedManaVesselBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockInit.ENTANGLER_ENTITY.get(), EntanglerBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockInit.CRUSHER_ENTITY.get(), CrusherBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockInit.COMPRESSOR_ENTITY.get(), CompressorBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockInit.ENVIROMETER_ENTITY.get(), EnvirometerBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockInit.MANA_LAMP_PILLAR_ENTITY.get(), ManaLampPillarBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(BlockInit.RIFT_SPAWNER_ENTITY.get(), RiftSpawnerBlockEntityRenderer::new);
    }

}
