package net.stln.magitech.content.block;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.util.DeferredSoundType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.stln.magitech.Magitech;
import net.stln.magitech.content.block.block_entity.*;
import net.stln.magitech.content.item.ItemInit;
import net.stln.magitech.content.item.debug.PaletteTestBlockItem;
import net.stln.magitech.content.item.tooltip_item.*;
import net.stln.magitech.content.sound.SoundInit;
import net.stln.magitech.worldgen.tree.TreeGrowerInit;
import team.lodestar.lodestone.systems.block.LodestoneLogBlock;

import java.util.function.Supplier;

public class BlockInit {

    public static final SoundType CRYSTAL_SOUND = new DeferredSoundType(
            1.0F,
            1.0F,
            SoundInit.CRYSTAL_BREAK,
            SoundInit.CRYSTAL_STEP,
            SoundInit.CRYSTAL_PLACE,
            SoundInit.CRYSTAL_HIT,
            SoundInit.CRYSTAL_FALL
    );

    public static final SoundType ALCHECRYSITE_SOUND = new DeferredSoundType(
            0.5F,
            1.0F,
            SoundInit.ALCHECRYSITE_BREAK,
            SoundInit.ALCHECRYSITE_STEP,
            SoundInit.ALCHECRYSITE_PLACE,
            SoundInit.ALCHECRYSITE_HIT,
            SoundInit.ALCHECRYSITE_FALL
    );

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Magitech.MOD_ID);

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Magitech.MOD_ID);

    // 工学

    public static final DeferredBlock<EnginneringWorkbenchBlock> ENGINEERING_WORKBENCH = BLOCKS.registerBlock("engineering_workbench",
            EnginneringWorkbenchBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                    .strength(2F, 5.0F));

    public static final DeferredItem<BlockItem> ENGINEERING_WORKBENCH_ITEM = ItemInit.ITEMS.register("engineering_workbench", key -> new TooltipTextBlockItem(ENGINEERING_WORKBENCH.get(), new Item.Properties()));

    public static final DeferredBlock<AssemblyWorkbenchBlock> ASSEMBLY_WORKBENCH = BLOCKS.registerBlock("assembly_workbench",
            AssemblyWorkbenchBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                    .strength(2F, 5.0F));

    public static final DeferredItem<BlockItem> ASSEMBLY_WORKBENCH_ITEM = ItemInit.ITEMS.register("assembly_workbench", key -> new TooltipTextBlockItem(ASSEMBLY_WORKBENCH.get(), new Item.Properties()));

    public static final DeferredBlock<RepairingWorkbenchBlock> REPAIRING_WORKBENCH = BLOCKS.registerBlock("repairing_workbench",
            RepairingWorkbenchBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                    .strength(2F, 5.0F));

    public static final DeferredItem<BlockItem> REPAIRING_WORKBENCH_ITEM = ItemInit.ITEMS.register("repairing_workbench", key -> new TooltipTextBlockItem(REPAIRING_WORKBENCH.get(), new Item.Properties()));

    public static final DeferredBlock<UpgradeWorkbenchBlock> UPGRADE_WORKBENCH = BLOCKS.registerBlock("upgrade_workbench",
            UpgradeWorkbenchBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                    .strength(2F, 5.0F));

    public static final DeferredItem<BlockItem> UPGRADE_WORKBENCH_ITEM = ItemInit.ITEMS.register("upgrade_workbench", key -> new TooltipTextBlockItem(UPGRADE_WORKBENCH.get(), new Item.Properties()));

    public static final DeferredBlock<ToolHangerBlock> TOOL_HANGER = BLOCKS.registerBlock("tool_hanger",
            ToolHangerBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                    .strength(2F, 5.0F));
    public static final DeferredItem<BlockItem> TOOL_HANGER_ITEM = ItemInit.ITEMS.register("tool_hanger", key -> new TooltipTextBlockItem(TOOL_HANGER.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<ToolHangerBlockEntity>> TOOL_HANGER_ENTITY =
            BLOCK_ENITIES.register("tool_hanger", () -> BlockEntityType.Builder.of(
                    ToolHangerBlockEntity::new, BlockInit.TOOL_HANGER.get()).build(null));

    // 錬金術

    // 動作機械

    public static final DeferredBlock<InfusionAltarBlock> INFUSION_ALTAR = BLOCKS.registerBlock("infusion_altar",
            properties -> new InfusionAltarBlock(properties, 50000, 2000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_PLANKS).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> INFUSION_ALTAR_ITEM = ItemInit.ITEMS.register("infusion_altar", key -> new HintTooltipTextManaContainerBlockItem(INFUSION_ALTAR.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<InfusionAltarBlockEntity>> INFUSION_ALTAR_ENTITY =
            BLOCK_ENITIES.register("infusion_altar", () -> BlockEntityType.Builder.of(
                    InfusionAltarBlockEntity::new, BlockInit.INFUSION_ALTAR.get()).build(null));

    public static final DeferredBlock<InfuserBlock> INFUSER = BLOCKS.registerBlock("infuser",
            properties -> new InfuserBlock(properties, 1000000, 5000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK));
    public static final DeferredItem<BlockItem> INFUSER_ITEM = ItemInit.ITEMS.register("infuser", key -> new HintTooltipTextManaContainerBlockItem(INFUSER.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<InfuserBlockEntity>> INFUSER_ENTITY =
            BLOCK_ENITIES.register("infuser", () -> BlockEntityType.Builder.of(
                    InfuserBlockEntity::new, BlockInit.INFUSER.get()).build(null));

    public static final DeferredBlock<ZardiusCrucibleBlock> ZARDIUS_CRUCIBLE = BLOCKS.registerBlock("zardius_crucible",
            properties -> new ZardiusCrucibleBlock(properties, 500000, 5000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ZARDIUS_CRUCIBLE_ITEM = ItemInit.ITEMS.register("zardius_crucible", key -> new HintTooltipTextManaContainerBlockItem(ZARDIUS_CRUCIBLE.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<ZardiusCrucibleBlockEntity>> ZARDIUS_CRUCIBLE_ENTITY =
            BLOCK_ENITIES.register("zardius_crucible", () -> BlockEntityType.Builder.of(
                    ZardiusCrucibleBlockEntity::new, BlockInit.ZARDIUS_CRUCIBLE.get()).build(null));

    public static final DeferredBlock<ManaCollectorBlock> MANA_COLLECTOR = BLOCKS.registerBlock("mana_collector",
            properties -> new ManaCollectorBlock(properties, 50000, 5000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> MANA_COLLECTOR_ITEM = ItemInit.ITEMS.register("mana_collector", key -> new HintTooltipTextManaContainerBlockItem(MANA_COLLECTOR.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<ManaCollectorBlockEntity>> MANA_COLLECTOR_ENTITY =
            BLOCK_ENITIES.register("mana_collector", () -> BlockEntityType.Builder.of(
                    ManaCollectorBlockEntity::new, BlockInit.MANA_COLLECTOR.get()).build(null));

    public static final DeferredBlock<EntanglerBlock> ENTANGLER = BLOCKS.registerBlock("entangler",
            EntanglerBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> ENTANGLER_ITEM = ItemInit.ITEMS.register("entangler", key -> new HintTooltipTextBlockItem(ENTANGLER.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<EntanglerBlockEntity>> ENTANGLER_ENTITY =
            BLOCK_ENITIES.register("entangler", () -> BlockEntityType.Builder.of(
                    EntanglerBlockEntity::new, BlockInit.ENTANGLER.get()).build(null));

    public static final DeferredBlock<DetanglerBlock> DETANGLER = BLOCKS.registerBlock("detangler",
            DetanglerBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> DETANGLER_ITEM = ItemInit.ITEMS.register("detangler", key -> new HintTooltipTextBlockItem(DETANGLER.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<DetanglerBlockEntity>> DETANGLER_ENTITY =
            BLOCK_ENITIES.register("detangler", () -> BlockEntityType.Builder.of(
                    DetanglerBlockEntity::new, BlockInit.DETANGLER.get()).build(null));

    public static final DeferredBlock<ItemCollectorBlock> ITEM_COLLECTOR = BLOCKS.registerBlock("item_collector",
            properties -> new ItemCollectorBlock(properties, 50000, 5000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> ITEM_COLLECTOR_ITEM = ItemInit.ITEMS.register("item_collector", key -> new HintTooltipTextManaContainerBlockItem(ITEM_COLLECTOR.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<ItemCollectorBlockEntity>> ITEM_COLLECTOR_ENTITY =
            BLOCK_ENITIES.register("item_collector", () -> BlockEntityType.Builder.of(
                    ItemCollectorBlockEntity::new, BlockInit.ITEM_COLLECTOR.get()).build(null));

    public static final DeferredBlock<CrusherBlock> CRUSHER = BLOCKS.registerBlock("crusher",
            properties -> new CrusherBlock(properties, 500000, 5000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> CRUSHER_ITEM = ItemInit.ITEMS.register("crusher", key -> new HintTooltipTextManaContainerBlockItem(CRUSHER.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<CrusherBlockEntity>> CRUSHER_ENTITY =
            BLOCK_ENITIES.register("crusher", () -> BlockEntityType.Builder.of(
                    CrusherBlockEntity::new, BlockInit.CRUSHER.get()).build(null));

    public static final DeferredBlock<CompressorBlock> COMPRESSOR = BLOCKS.registerBlock("compressor",
            properties -> new CompressorBlock(properties, 500000, 5000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> COMPRESSOR_ITEM = ItemInit.ITEMS.register("compressor", key -> new HintTooltipTextManaContainerBlockItem(COMPRESSOR.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<CompressorBlockEntity>> COMPRESSOR_ENTITY =
            BLOCK_ENITIES.register("compressor", () -> BlockEntityType.Builder.of(
                    CompressorBlockEntity::new, BlockInit.COMPRESSOR.get()).build(null));

    public static final DeferredBlock<ChillerBlock> CHILLER = BLOCKS.registerBlock("chiller",
            properties -> new ChillerBlock(properties, 500000, 5000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> CHILLER_ITEM = ItemInit.ITEMS.register("chiller", key -> new HintTooltipTextManaContainerBlockItem(CHILLER.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<ChillerBlockEntity>> CHILLER_ENTITY =
            BLOCK_ENITIES.register("chiller", () -> BlockEntityType.Builder.of(
                    ChillerBlockEntity::new, BlockInit.CHILLER.get()).build(null));

    public static final DeferredBlock<HeatBurnerBlock> HEAT_BURNER = BLOCKS.registerBlock("heat_burner",
            properties -> new HeatBurnerBlock(properties, 500000, 5000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> HEAT_BURNER_ITEM = ItemInit.ITEMS.register("heat_burner", key -> new HintTooltipTextManaContainerBlockItem(HEAT_BURNER.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<HeatBurnerBlockEntity>> HEAT_BURNER_ENTITY =
            BLOCK_ENITIES.register("heat_burner", () -> BlockEntityType.Builder.of(
                    HeatBurnerBlockEntity::new, BlockInit.HEAT_BURNER.get()).build(null));

    public static final DeferredBlock<ShockBlasterBlock> SHOCK_BLASTER = BLOCKS.registerBlock("shock_blaster",
            properties -> new ShockBlasterBlock(properties, 500000, 5000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).noOcclusion().requiresCorrectToolForDrops());
    public static final DeferredItem<BlockItem> SHOCK_BLASTER_ITEM = ItemInit.ITEMS.register("shock_blaster", key -> new HintTooltipTextManaContainerBlockItem(SHOCK_BLASTER.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<ShockBlasterBlockEntity>> SHOCK_BLASTER_ENTITY =
            BLOCK_ENITIES.register("shock_blaster", () -> BlockEntityType.Builder.of(
                    ShockBlasterBlockEntity::new, BlockInit.SHOCK_BLASTER.get()).build(null));

    public static final DeferredBlock<EnvirometerBlock> ENVIROMETER = BLOCKS.registerBlock("envirometer",
            EnvirometerBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).noOcclusion());
    public static final DeferredItem<BlockItem> ENVIROMETER_ITEM = ItemInit.ITEMS.register("envirometer",
            key -> new HintTooltipTextBlockItem(ENVIROMETER.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<EnvirometerBlockEntity>> ENVIROMETER_ENTITY =
            BLOCK_ENITIES.register("envirometer", () -> BlockEntityType.Builder.of(
                    EnvirometerBlockEntity::new, BlockInit.ENVIROMETER.get()).build(null));

    public static final DeferredBlock<ThermalManaFurnaceBlock> THERMAL_MANA_FURNACE = BLOCKS.registerBlock("thermal_mana_furnace",
            properties -> new ThermalManaFurnaceBlock(properties, 1000000, 5000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).noOcclusion().requiresCorrectToolForDrops().lightLevel((blockState) -> blockState.getValue(ThermalManaFurnaceBlock.LIT) ? 7 : 0));
    public static final DeferredItem<BlockItem> THERMAL_MANA_FURNACE_ITEM = ItemInit.ITEMS.register("thermal_mana_furnace", key -> new HintTooltipTextManaContainerBlockItem(THERMAL_MANA_FURNACE.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<ThermalManaFurnaceBlockEntity>> THERMAL_MANA_FURNACE_ENTITY =
            BLOCK_ENITIES.register("thermal_mana_furnace", () -> BlockEntityType.Builder.of(
                    ThermalManaFurnaceBlockEntity::new, BlockInit.THERMAL_MANA_FURNACE.get()).build(null));

    // マナ輸送

    public static final DeferredBlock<ManaNodeBlock> MANA_NODE = BLOCKS.registerBlock("mana_node",
            properties -> new ManaNodeBlock(properties, 3),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(CRYSTAL_SOUND).lightLevel((blockState) -> 5));
    public static final DeferredItem<BlockItem> MANA_NODE_ITEM = ItemInit.ITEMS.register("mana_node", key -> new HintTooltipTextManaWirelessConnectorBlockItem(MANA_NODE.get(), new Item.Properties()));


    public static final DeferredBlock<ManaRelayBlock> MANA_RELAY = BLOCKS.registerBlock("mana_relay",
            properties -> new ManaRelayBlock(properties, 4),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(CRYSTAL_SOUND).lightLevel((blockState) -> 5));
    public static final DeferredItem<BlockItem> MANA_RELAY_ITEM = ItemInit.ITEMS.register("mana_relay", key -> new HintTooltipTextManaWirelessConnectorBlockItem(MANA_RELAY.get(), new Item.Properties()));

    public static final DeferredBlock<ManaVesselBlock> MANA_VESSEL = BLOCKS.registerBlock("mana_vessel",
            properties -> new ManaVesselBlock(properties, 200000, 2000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.CHERRY_PLANKS).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> MANA_VESSEL_ITEM = ItemInit.ITEMS.register("mana_vessel", key -> new HintTooltipTextManaContainerBlockItem(MANA_VESSEL.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<ManaVesselBlockEntity>> MANA_VESSEL_ENTITY =
            BLOCK_ENITIES.register("mana_vessel", () -> BlockEntityType.Builder.of(
                    ManaVesselBlockEntity::new, BlockInit.MANA_VESSEL.get()).build(null));

    public static final DeferredBlock<ManaStranderBlock> MANA_STRANDER = BLOCKS.registerBlock("mana_strander",
            properties -> new ManaStranderBlock(properties, 150000, 5000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> MANA_STRANDER_ITEM = ItemInit.ITEMS.register("mana_strander", key -> new HintTooltipTextManaContainerBlockItem(MANA_STRANDER.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<ManaStranderBlockEntity>> MANA_STRANDER_ENTITY =
            BLOCK_ENITIES.register("mana_strander", () -> BlockEntityType.Builder.of(
                    ManaStranderBlockEntity::new, BlockInit.MANA_STRANDER.get()).build(null));

    public static final DeferredBlock<ManaReceiverBlock> MANA_RECEIVER = BLOCKS.registerBlock("mana_receiver",
            properties -> new ManaReceiverBlock(properties, 1000000, 5000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> MANA_RECEIVER_ITEM = ItemInit.ITEMS.register("mana_receiver", key -> new HintTooltipTextManaContainerBlockItem(MANA_RECEIVER.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<ManaReceiverBlockEntity>> MANA_RECEIVER_ENTITY =
            BLOCK_ENITIES.register("mana_receiver", () -> BlockEntityType.Builder.of(
                    ManaReceiverBlockEntity::new, BlockInit.MANA_RECEIVER.get()).build(null));

    public static final DeferredBlock<ManaJunctionBlock> MANA_JUNCTION = BLOCKS.registerBlock("mana_junction",
            ManaJunctionBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(SoundType.NETHERITE_BLOCK).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> MANA_JUNCTION_ITEM = ItemInit.ITEMS.register("mana_junction", key -> new HintTooltipTextBlockItem(MANA_JUNCTION.get(), new Item.Properties()));

    public static final DeferredBlock<ManaNodeBlock> ENHANCED_MANA_NODE = BLOCKS.registerBlock("enhanced_mana_node",
            properties -> new ManaNodeBlock(properties, 4),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(CRYSTAL_SOUND).lightLevel((blockState) -> 5));
    public static final DeferredItem<BlockItem> ENHANCED_MANA_NODE_ITEM = ItemInit.ITEMS.register("enhanced_mana_node", key -> new HintTooltipTextManaWirelessConnectorBlockItem(ENHANCED_MANA_NODE.get(), new Item.Properties()));


    public static final DeferredBlock<ManaRelayBlock> ENHANCED_MANA_RELAY = BLOCKS.registerBlock("enhanced_mana_relay",
            properties -> new ManaRelayBlock(properties, 5),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(CRYSTAL_SOUND).lightLevel((blockState) -> 5));
    public static final DeferredItem<BlockItem> ENHANCED_MANA_RELAY_ITEM = ItemInit.ITEMS.register("enhanced_mana_relay", key -> new HintTooltipTextManaWirelessConnectorBlockItem(ENHANCED_MANA_RELAY.get(), new Item.Properties()));

    public static final DeferredBlock<EnhancedManaVesselBlock> ENHANCED_MANA_VESSEL = BLOCKS.registerBlock("enhanced_mana_vessel",
            properties -> new EnhancedManaVesselBlock(properties, 5000000, 5000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).sound(SoundType.NETHERITE_BLOCK).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> ENHANCED_MANA_VESSEL_ITEM = ItemInit.ITEMS.register("enhanced_mana_vessel", key -> new HintTooltipTextManaContainerBlockItem(ENHANCED_MANA_VESSEL.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<EnhancedManaVesselBlockEntity>> ENHANCED_MANA_VESSEL_ENTITY =
            BLOCK_ENITIES.register("enhanced_mana_vessel", () -> BlockEntityType.Builder.of(
                    EnhancedManaVesselBlockEntity::new, BlockInit.ENHANCED_MANA_VESSEL.get()).build(null));

    public static final DeferredBlock<ManaPumpBlock> MANA_PUMP = BLOCKS.registerBlock("mana_pump",
            properties -> new ManaPumpBlock(properties, 1000000, 5000),
            BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).sound(SoundType.NETHERITE_BLOCK).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> MANA_PUMP_ITEM = ItemInit.ITEMS.register("mana_pump", key -> new HintTooltipTextManaContainerBlockItem(MANA_PUMP.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<ManaPumpBlockEntity>> MANA_PUMP_ENTITY =
            BLOCK_ENITIES.register("mana_pump", () -> BlockEntityType.Builder.of(
                    ManaPumpBlockEntity::new, BlockInit.MANA_PUMP.get()).build(null));

    public static final DeferredBlock<CreativeManaSourceBlock> CREATIVE_MANA_SOURCE = BLOCKS.registerBlock("creative_mana_source",
            CreativeManaSourceBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.COMMAND_BLOCK).sound(SoundType.NETHERITE_BLOCK).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> CREATIVE_MANA_SOURCE_ITEM = ItemInit.ITEMS.register("creative_mana_source", key -> new HintTooltipTextManaContainerBlockItem(CREATIVE_MANA_SOURCE.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<CreativeManaSourceBlockEntity>> CREATIVE_MANA_SOURCE_ENTITY =
            BLOCK_ENITIES.register("creative_mana_source", () -> BlockEntityType.Builder.of(
                    CreativeManaSourceBlockEntity::new, BlockInit.CREATIVE_MANA_SOURCE.get()).build(null));

    public static final DeferredBlock<CreativeManaSinkBlock> CREATIVE_MANA_SINK = BLOCKS.registerBlock("creative_mana_sink",
            CreativeManaSinkBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.COMMAND_BLOCK).sound(SoundType.NETHERITE_BLOCK).lightLevel((blockState) -> 5).noOcclusion());
    public static final DeferredItem<BlockItem> CREATIVE_MANA_SINK_ITEM = ItemInit.ITEMS.register("creative_mana_sink", key -> new HintTooltipTextManaContainerBlockItem(CREATIVE_MANA_SINK.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<CreativeManaSinkBlockEntity>> CREATIVE_MANA_SINK_ENTITY =
            BLOCK_ENITIES.register("creative_mana_sink", () -> BlockEntityType.Builder.of(
                    CreativeManaSinkBlockEntity::new, BlockInit.CREATIVE_MANA_SINK.get()).build(null));

    // Palette test / パレットテスト
    public static final DeferredBlock<PaletteTestBlock> PALETTE_TEST = BLOCKS.registerBlock("palette_test",
            PaletteTestBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(0.4F).noLootTable());
    public static final DeferredItem<BlockItem> PALETTE_TEST_ITEM = ItemInit.ITEMS.register("palette_test", key -> new PaletteTestBlockItem(PALETTE_TEST.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<PaletteTestBlockEntity>> PALETTE_TEST_ENTITY =
            BLOCK_ENITIES.register("palette_test", () -> BlockEntityType.Builder.of(PaletteTestBlockEntity::new, PALETTE_TEST.get()).build(null));

    // 台座

    public static final DeferredBlock<PedestalPylonBlock> PEDESTAL_PYLON = BLOCKS.registerBlock("pedestal_pylon",
            PedestalPylonBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).sound(SoundType.CHERRY_WOOD));
    public static final DeferredItem<BlockItem> PEDESTAL_PYLON_ITEM = ItemInit.ITEMS.register("pedestal_pylon", key -> new HintTooltipTextBlockItem(PEDESTAL_PYLON.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<PedestalPylonBlockEntity>> PEDESTAL_PYLON_ENTITY =
            BLOCK_ENITIES.register("pedestal_pylon", () -> BlockEntityType.Builder.of(
                    PedestalPylonBlockEntity::new, BlockInit.PEDESTAL_PYLON.get()).build(null));

    // トラップデバイス

    public static final DeferredBlock<RiftSpawnerBlock> RIFT_SPAWNER = BLOCKS.registerBlock("rift_spawner",
            RiftSpawnerBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.SPAWNER).sound(SoundType.NETHERITE_BLOCK)
                    .lightLevel(state -> 8).noOcclusion());
    public static final DeferredItem<BlockItem> RIFT_SPAWNER_ITEM = ItemInit.ITEMS.register("rift_spawner",
            key -> new BlockItem(RIFT_SPAWNER.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<RiftSpawnerBlockEntity>> RIFT_SPAWNER_ENTITY =
            BLOCK_ENITIES.register("rift_spawner", () -> BlockEntityType.Builder.of(
                    RiftSpawnerBlockEntity::new, RIFT_SPAWNER.get()).build(null));

    public static final DeferredBlock<TrapHatchBlock> TRAP_HATCH = BLOCKS.registerBlock("trap_hatch",
            TrapHatchBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_TRAPDOOR).sound(SoundType.NETHERITE_BLOCK));
    public static final DeferredItem<BlockItem> TRAP_HATCH_ITEM = ItemInit.ITEMS.register("trap_hatch", key -> new HintTooltipTextBlockItem(TRAP_HATCH.get(), new Item.Properties()));

    // Normal Blocks

    public static final DeferredBlock<DropExperienceBlock> FLUORITE_ORE = BLOCKS.registerBlock("fluorite_ore",
            (properties) -> new DropExperienceBlock(UniformInt.of(1, 4),
                    BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops()
                            .strength(3.0F, 3.0F)
            ));
    public static final DeferredItem<BlockItem> FLUORITE_ORE_ITEM = ItemInit.ITEMS.register("fluorite_ore", key -> new TooltipTextBlockItem(FLUORITE_ORE.get(), new Item.Properties()));
    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_FLUORITE_ORE = BLOCKS.registerBlock("deepslate_fluorite_ore",
            (properties) -> new DropExperienceBlock(UniformInt.of(1, 4),
                    BlockBehaviour.Properties.ofFullCopy(FLUORITE_ORE.get())
                            .mapColor(MapColor.DEEPSLATE)
                            .strength(4.5F, 3.0F)
                            .sound(SoundType.DEEPSLATE)
            ));
    public static final DeferredItem<BlockItem> DEEPSLATE_FLUORITE_ORE_ITEM = ItemInit.ITEMS.register("deepslate_fluorite_ore", key -> new TooltipTextBlockItem(DEEPSLATE_FLUORITE_ORE.get(), new Item.Properties()));
    public static final DeferredBlock<DropExperienceBlock> TOURMALINE_ORE = BLOCKS.registerBlock("tourmaline_ore",
            (properties) -> new DropExperienceBlock(UniformInt.of(1, 4),
                    BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops()
                            .strength(3.0F, 3.0F)
            ));
    public static final DeferredItem<BlockItem> TOURMALINE_ORE_ITEM = ItemInit.ITEMS.register("tourmaline_ore", key -> new TooltipTextBlockItem(TOURMALINE_ORE.get(), new Item.Properties()));
    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_TOURMALINE_ORE = BLOCKS.registerBlock("deepslate_tourmaline_ore",
            (properties) -> new DropExperienceBlock(UniformInt.of(1, 4),
                    BlockBehaviour.Properties.ofFullCopy(TOURMALINE_ORE.get())
                            .mapColor(MapColor.DEEPSLATE)
                            .strength(4.5F, 3.0F)
                            .sound(SoundType.DEEPSLATE)));
    public static final DeferredItem<BlockItem> DEEPSLATE_TOURMALINE_ORE_ITEM = ItemInit.ITEMS.register("deepslate_tourmaline_ore", key -> new TooltipTextBlockItem(DEEPSLATE_TOURMALINE_ORE.get(), new Item.Properties()));
    public static final DeferredBlock<DropExperienceBlock> ZINC_ORE = BLOCKS.registerBlock("zinc_ore",
            (properties) -> new DropExperienceBlock(UniformInt.of(1, 4),
                    BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops()
                            .strength(3.0F, 3.0F)
            ));
    public static final DeferredItem<BlockItem> ZINC_ORE_ITEM = ItemInit.ITEMS.register("zinc_ore", key -> new TooltipTextBlockItem(ZINC_ORE.get(), new Item.Properties()));
    public static final DeferredBlock<DropExperienceBlock> DEEPSLATE_ZINC_ORE = BLOCKS.registerBlock("deepslate_zinc_ore",
            (properties) -> new DropExperienceBlock(UniformInt.of(1, 4),
                    BlockBehaviour.Properties.ofFullCopy(ZINC_ORE.get())
                            .mapColor(MapColor.DEEPSLATE)
                            .strength(4.5F, 3.0F)
                            .sound(SoundType.DEEPSLATE)));
    public static final DeferredItem<BlockItem> DEEPSLATE_ZINC_ORE_ITEM = ItemInit.ITEMS.register("deepslate_zinc_ore", key -> new TooltipTextBlockItem(DEEPSLATE_ZINC_ORE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> RAW_ZINC_BLOCK = BLOCKS.registerBlock("raw_zinc_block",
            (properties) -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.RAW_COPPER_BLOCK).mapColor(MapColor.TERRACOTTA_GREEN)
            ));
    public static final DeferredItem<BlockItem> RAW_ZINC_BLOCK_ITEM = ItemInit.ITEMS.register("raw_zinc_block", key -> new TooltipTextBlockItem(RAW_ZINC_BLOCK.get(), new Item.Properties()));
    public static final DeferredBlock<Block> ZINC_BLOCK = BLOCKS.registerBlock("zinc_block",
            (properties) -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GREEN)
            ));
    public static final DeferredItem<BlockItem> ZINC_BLOCK_ITEM = ItemInit.ITEMS.register("zinc_block", key -> new TooltipTextBlockItem(ZINC_BLOCK.get(), new Item.Properties()));
    public static final DeferredBlock<Block> FLUXIUM_BLOCK = BLOCKS.registerBlock("fluxium_block",
            (properties) -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_CYAN)
            ));
    public static final DeferredItem<BlockItem> FLUXIUM_BLOCK_ITEM = ItemInit.ITEMS.register("fluxium_block", key -> new TooltipTextBlockItem(FLUXIUM_BLOCK.get(), new Item.Properties()));
    public static final DeferredBlock<Block> FLUXIUM_ENCLOSURE = BLOCKS.registerBlock("fluxium_enclosure",
            (properties) -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(FLUXIUM_BLOCK.get()).sound(SoundType.NETHERITE_BLOCK)
            ));
    public static final DeferredItem<BlockItem> FLUXIUM_ENCLOSURE_ITEM = ItemInit.ITEMS.register("fluxium_enclosure", key -> new TooltipTextBlockItem(FLUXIUM_ENCLOSURE.get(), new Item.Properties()));
    public static final DeferredBlock<FluoriteCrystalClusterBlock> FLUORITE_CRYSTAL_CLUSTER = BLOCKS.registerBlock("fluorite_crystal_cluster",
            (properties) -> new FluoriteCrystalClusterBlock(UniformInt.of(0, 2), properties),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .lightLevel(p_187431_ -> 8)
                    .sound(CRYSTAL_SOUND)
                    .forceSolidOn()
                    .noOcclusion()
                    .strength(0.5F, 2.0F)
                    .requiresCorrectToolForDrops()
                    .pushReaction(PushReaction.DESTROY));
    public static final DeferredItem<BlockItem> FLUORITE_CRYSTAL_CLUSTER_ITEM = ItemInit.ITEMS.register("fluorite_crystal_cluster", key -> new TooltipTextBlockItem(FLUORITE_CRYSTAL_CLUSTER.get(), new Item.Properties()));
    public static final DeferredBlock<RedstoneCrystalClusterBlock> REDSTONE_CRYSTAL_CLUSTER = BLOCKS.registerBlock("redstone_crystal_cluster",
            (properties) -> new RedstoneCrystalClusterBlock(UniformInt.of(1, 3), properties),
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .lightLevel(p_187431_ -> 5)
                    .sound(CRYSTAL_SOUND)
                    .forceSolidOn()
                    .noOcclusion()
                    .strength(0.5F, 2.0F)
                    .requiresCorrectToolForDrops()
                    .pushReaction(PushReaction.DESTROY));
    public static final DeferredItem<BlockItem> REDSTONE_CRYSTAL_CLUSTER_ITEM = ItemInit.ITEMS.register("redstone_crystal_cluster", key -> new TooltipTextBlockItem(REDSTONE_CRYSTAL_CLUSTER.get(), new Item.Properties()));
    public static final DeferredBlock<CrystalClusterBlock> SULFUR_CRYSTAL_CLUSTER = BLOCKS.registerBlock("sulfur_crystal_cluster",
            (properties) -> new CrystalClusterBlock(UniformInt.of(0, 1), properties),
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW)
                    .sound(SoundType.TUFF)
                    .forceSolidOn()
                    .noOcclusion()
                    .strength(0.5F, 2.0F)
                    .requiresCorrectToolForDrops()
                    .pushReaction(PushReaction.DESTROY));
    public static final DeferredItem<BlockItem> SULFUR_CRYSTAL_CLUSTER_ITEM = ItemInit.ITEMS.register("sulfur_crystal_cluster", key -> new TooltipTextBlockItem(SULFUR_CRYSTAL_CLUSTER.get(), new Item.Properties()));
    public static final DeferredBlock<Block> SULFUR_BLOCK = BLOCKS.registerBlock("sulfur_block",
            (properties) -> new Block(
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW)
                            .sound(SoundType.TUFF)
                            .requiresCorrectToolForDrops()
                            .strength(1.5F, 2.0F)
            ));
    public static final DeferredItem<BlockItem> SULFUR_BLOCK_ITEM = ItemInit.ITEMS.register("sulfur_block", key -> new TooltipTextBlockItem(SULFUR_BLOCK.get(), new Item.Properties()));
    public static final DeferredBlock<Block> ALCHECRYSITE = BLOCKS.registerBlock("alchecrysite",
            (properties) -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).sound(ALCHECRYSITE_SOUND)
            ));
    public static final DeferredItem<BlockItem> ALCHECRYSITE_ITEM = ItemInit.ITEMS.register("alchecrysite", key -> new TooltipTextBlockItem(ALCHECRYSITE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> ALCHECRYSITE_STAIRS = BLOCKS.registerBlock("alchecrysite_stairs",
            (properties) -> new StairBlock(
                    ALCHECRYSITE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICK_STAIRS).sound(ALCHECRYSITE_SOUND)
            ));
    public static final DeferredItem<BlockItem> ALCHECRYSITE_STAIRS_ITEM = ItemInit.ITEMS.register("alchecrysite_stairs", key -> new TooltipTextBlockItem(ALCHECRYSITE_STAIRS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> ALCHECRYSITE_SLAB = BLOCKS.registerBlock("alchecrysite_slab",
            (properties) -> new SlabBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICK_SLAB).sound(ALCHECRYSITE_SOUND)
            ));
    public static final DeferredItem<BlockItem> ALCHECRYSITE_SLAB_ITEM = ItemInit.ITEMS.register("alchecrysite_slab", key -> new TooltipTextBlockItem(ALCHECRYSITE_SLAB.get(), new Item.Properties()));
    public static final DeferredBlock<Block> ALCHECRYSITE_WALL = BLOCKS.registerBlock("alchecrysite_wall",
            (properties) -> new WallBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICK_WALL).sound(ALCHECRYSITE_SOUND)
            ));
    public static final DeferredItem<BlockItem> ALCHECRYSITE_WALL_ITEM = ItemInit.ITEMS.register("alchecrysite_wall", key -> new TooltipTextBlockItem(ALCHECRYSITE_WALL.get(), new Item.Properties()));
    public static final DeferredBlock<Block> POLISHED_ALCHECRYSITE = BLOCKS.registerBlock("polished_alchecrysite",
            (properties) -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.POLISHED_DEEPSLATE).sound(ALCHECRYSITE_SOUND)
            ));
    public static final DeferredItem<BlockItem> POLISHED_ALCHECRYSITE_ITEM = ItemInit.ITEMS.register("polished_alchecrysite", key -> new TooltipTextBlockItem(POLISHED_ALCHECRYSITE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> POLISHED_ALCHECRYSITE_STAIRS = BLOCKS.registerBlock("polished_alchecrysite_stairs",
            (properties) -> new StairBlock(
                    POLISHED_ALCHECRYSITE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICK_STAIRS).sound(ALCHECRYSITE_SOUND)
            ));
    public static final DeferredItem<BlockItem> POLISHED_ALCHECRYSITE_STAIRS_ITEM = ItemInit.ITEMS.register("polished_alchecrysite_stairs", key -> new TooltipTextBlockItem(POLISHED_ALCHECRYSITE_STAIRS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> POLISHED_ALCHECRYSITE_SLAB = BLOCKS.registerBlock("polished_alchecrysite_slab",
            (properties) -> new SlabBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICK_SLAB).sound(ALCHECRYSITE_SOUND)
            ));
    public static final DeferredItem<BlockItem> POLISHED_ALCHECRYSITE_SLAB_ITEM = ItemInit.ITEMS.register("polished_alchecrysite_slab", key -> new TooltipTextBlockItem(POLISHED_ALCHECRYSITE_SLAB.get(), new Item.Properties()));
    public static final DeferredBlock<Block> POLISHED_ALCHECRYSITE_WALL = BLOCKS.registerBlock("polished_alchecrysite_wall",
            (properties) -> new WallBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICK_WALL).sound(ALCHECRYSITE_SOUND)
            ));
    public static final DeferredItem<BlockItem> POLISHED_ALCHECRYSITE_WALL_ITEM = ItemInit.ITEMS.register("polished_alchecrysite_wall", key -> new TooltipTextBlockItem(POLISHED_ALCHECRYSITE_WALL.get(), new Item.Properties()));
    public static final DeferredBlock<Block> ALCHECRYSITE_BRICKS = BLOCKS.registerBlock("alchecrysite_bricks",
            (properties) -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICKS).sound(ALCHECRYSITE_SOUND)
            ));
    public static final DeferredItem<BlockItem> ALCHECRYSITE_BRICKS_ITEM = ItemInit.ITEMS.register("alchecrysite_bricks", key -> new TooltipTextBlockItem(ALCHECRYSITE_BRICKS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> ALCHECRYSITE_BRICK_STAIRS = BLOCKS.registerBlock("alchecrysite_brick_stairs",
            (properties) -> new StairBlock(
                    ALCHECRYSITE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICK_STAIRS).sound(ALCHECRYSITE_SOUND)
            ));
    public static final DeferredItem<BlockItem> ALCHECRYSITE_BRICK_STAIRS_ITEM = ItemInit.ITEMS.register("alchecrysite_brick_stairs", key -> new TooltipTextBlockItem(ALCHECRYSITE_BRICK_STAIRS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> ALCHECRYSITE_BRICK_SLAB = BLOCKS.registerBlock("alchecrysite_brick_slab",
            (properties) -> new SlabBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICK_SLAB).sound(ALCHECRYSITE_SOUND)
            ));
    public static final DeferredItem<BlockItem> ALCHECRYSITE_BRICK_SLAB_ITEM = ItemInit.ITEMS.register("alchecrysite_brick_slab", key -> new TooltipTextBlockItem(ALCHECRYSITE_BRICK_SLAB.get(), new Item.Properties()));
    public static final DeferredBlock<Block> ALCHECRYSITE_BRICK_WALL = BLOCKS.registerBlock("alchecrysite_brick_wall",
            (properties) -> new WallBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_BRICK_WALL).sound(ALCHECRYSITE_SOUND)
            ));
    public static final DeferredItem<BlockItem> ALCHECRYSITE_BRICK_WALL_ITEM = ItemInit.ITEMS.register("alchecrysite_brick_wall", key -> new TooltipTextBlockItem(ALCHECRYSITE_BRICK_WALL.get(), new Item.Properties()));
    public static final DeferredBlock<Block> ALCHECRYSITE_TILES = BLOCKS.registerBlock("alchecrysite_tiles",
            (properties) -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_TILES).sound(ALCHECRYSITE_SOUND)
            ));
    public static final DeferredItem<BlockItem> ALCHECRYSITE_TILES_ITEM = ItemInit.ITEMS.register("alchecrysite_tiles", key -> new TooltipTextBlockItem(ALCHECRYSITE_TILES.get(), new Item.Properties()));


    public static final DeferredBlock<Block> VESPERITE = BLOCKS.registerBlock("vesperite",
            (properties) -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(BlockInit.ALCHECRYSITE.get())
            ));
    public static final DeferredItem<BlockItem> VESPERITE_ITEM = ItemInit.ITEMS.register("vesperite", key -> new TooltipTextBlockItem(VESPERITE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> VESPERITE_STAIRS = BLOCKS.registerBlock("vesperite_stairs",
            (properties) -> new StairBlock(
                    VESPERITE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(BlockInit.ALCHECRYSITE_STAIRS.get())
            ));
    public static final DeferredItem<BlockItem> VESPERITE_STAIRS_ITEM = ItemInit.ITEMS.register("vesperite_stairs", key -> new TooltipTextBlockItem(VESPERITE_STAIRS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> VESPERITE_SLAB = BLOCKS.registerBlock("vesperite_slab",
            (properties) -> new SlabBlock(
                    BlockBehaviour.Properties.ofFullCopy(BlockInit.ALCHECRYSITE_SLAB.get())
            ));
    public static final DeferredItem<BlockItem> VESPERITE_SLAB_ITEM = ItemInit.ITEMS.register("vesperite_slab", key -> new TooltipTextBlockItem(VESPERITE_SLAB.get(), new Item.Properties()));
    public static final DeferredBlock<Block> VESPERITE_WALL = BLOCKS.registerBlock("vesperite_wall",
            (properties) -> new WallBlock(
                    BlockBehaviour.Properties.ofFullCopy(BlockInit.ALCHECRYSITE_WALL.get())
            ));
    public static final DeferredItem<BlockItem> VESPERITE_WALL_ITEM = ItemInit.ITEMS.register("vesperite_wall", key -> new TooltipTextBlockItem(VESPERITE_WALL.get(), new Item.Properties()));
    public static final DeferredBlock<Block> POLISHED_VESPERITE = BLOCKS.registerBlock("polished_vesperite",
            (properties) -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(BlockInit.POLISHED_ALCHECRYSITE.get())
            ));
    public static final DeferredItem<BlockItem> POLISHED_VESPERITE_ITEM = ItemInit.ITEMS.register("polished_vesperite", key -> new TooltipTextBlockItem(POLISHED_VESPERITE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> POLISHED_VESPERITE_STAIRS = BLOCKS.registerBlock("polished_vesperite_stairs",
            (properties) -> new StairBlock(
                    POLISHED_VESPERITE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(BlockInit.POLISHED_ALCHECRYSITE_STAIRS.get())
            ));
    public static final DeferredItem<BlockItem> POLISHED_VESPERITE_STAIRS_ITEM = ItemInit.ITEMS.register("polished_vesperite_stairs", key -> new TooltipTextBlockItem(POLISHED_VESPERITE_STAIRS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> POLISHED_VESPERITE_SLAB = BLOCKS.registerBlock("polished_vesperite_slab",
            (properties) -> new SlabBlock(
                    BlockBehaviour.Properties.ofFullCopy(BlockInit.POLISHED_ALCHECRYSITE_SLAB.get())
            ));
    public static final DeferredItem<BlockItem> POLISHED_VESPERITE_SLAB_ITEM = ItemInit.ITEMS.register("polished_vesperite_slab", key -> new TooltipTextBlockItem(POLISHED_VESPERITE_SLAB.get(), new Item.Properties()));
    public static final DeferredBlock<Block> POLISHED_VESPERITE_WALL = BLOCKS.registerBlock("polished_vesperite_wall",
            (properties) -> new WallBlock(
                    BlockBehaviour.Properties.ofFullCopy(BlockInit.POLISHED_ALCHECRYSITE_WALL.get())
            ));
    public static final DeferredItem<BlockItem> POLISHED_VESPERITE_WALL_ITEM = ItemInit.ITEMS.register("polished_vesperite_wall", key -> new TooltipTextBlockItem(POLISHED_VESPERITE_WALL.get(), new Item.Properties()));
    public static final DeferredBlock<Block> VESPERITE_BRICKS = BLOCKS.registerBlock("vesperite_bricks",
            (properties) -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(BlockInit.ALCHECRYSITE_BRICKS.get())
            ));
    public static final DeferredItem<BlockItem> VESPERITE_BRICKS_ITEM = ItemInit.ITEMS.register("vesperite_bricks", key -> new TooltipTextBlockItem(VESPERITE_BRICKS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> VESPERITE_BRICK_STAIRS = BLOCKS.registerBlock("vesperite_brick_stairs",
            (properties) -> new StairBlock(
                    VESPERITE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(BlockInit.ALCHECRYSITE_BRICK_STAIRS.get())
            ));
    public static final DeferredItem<BlockItem> VESPERITE_BRICK_STAIRS_ITEM = ItemInit.ITEMS.register("vesperite_brick_stairs", key -> new TooltipTextBlockItem(VESPERITE_BRICK_STAIRS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> VESPERITE_BRICK_SLAB = BLOCKS.registerBlock("vesperite_brick_slab",
            (properties) -> new SlabBlock(
                    BlockBehaviour.Properties.ofFullCopy(BlockInit.ALCHECRYSITE_BRICK_SLAB.get())
            ));
    public static final DeferredItem<BlockItem> VESPERITE_BRICK_SLAB_ITEM = ItemInit.ITEMS.register("vesperite_brick_slab", key -> new TooltipTextBlockItem(VESPERITE_BRICK_SLAB.get(), new Item.Properties()));
    public static final DeferredBlock<Block> VESPERITE_BRICK_WALL = BLOCKS.registerBlock("vesperite_brick_wall",
            (properties) -> new WallBlock(
                    BlockBehaviour.Properties.ofFullCopy(BlockInit.ALCHECRYSITE_BRICK_WALL.get())
            ));
    public static final DeferredItem<BlockItem> VESPERITE_BRICK_WALL_ITEM = ItemInit.ITEMS.register("vesperite_brick_wall", key -> new TooltipTextBlockItem(VESPERITE_BRICK_WALL.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CUT_VESPERITE = BLOCKS.registerBlock("cut_vesperite",
            (properties) -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(BlockInit.ALCHECRYSITE.get())
            ));
    public static final DeferredItem<BlockItem> CUT_VESPERITE_ITEM = ItemInit.ITEMS.register("cut_vesperite", key -> new TooltipTextBlockItem(CUT_VESPERITE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CUT_VESPERITE_STAIRS = BLOCKS.registerBlock("cut_vesperite_stairs",
            (properties) -> new StairBlock(
                    CUT_VESPERITE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(BlockInit.ALCHECRYSITE_STAIRS.get())
            ));
    public static final DeferredItem<BlockItem> CUT_VESPERITE_STAIRS_ITEM = ItemInit.ITEMS.register("cut_vesperite_stairs", key -> new TooltipTextBlockItem(CUT_VESPERITE_STAIRS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CUT_VESPERITE_SLAB = BLOCKS.registerBlock("cut_vesperite_slab",
            (properties) -> new SlabBlock(
                    BlockBehaviour.Properties.ofFullCopy(BlockInit.ALCHECRYSITE_SLAB.get())
            ));
    public static final DeferredItem<BlockItem> CUT_VESPERITE_SLAB_ITEM = ItemInit.ITEMS.register("cut_vesperite_slab", key -> new TooltipTextBlockItem(CUT_VESPERITE_SLAB.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CUT_VESPERITE_WALL = BLOCKS.registerBlock("cut_vesperite_wall",
            (properties) -> new WallBlock(
                    BlockBehaviour.Properties.ofFullCopy(BlockInit.ALCHECRYSITE_WALL.get())
            ));
    public static final DeferredItem<BlockItem> CUT_VESPERITE_WALL_ITEM = ItemInit.ITEMS.register("cut_vesperite_wall", key -> new TooltipTextBlockItem(CUT_VESPERITE_WALL.get(), new Item.Properties()));


    public static final DeferredBlock<Block> FLUORITE_BLOCK = BLOCKS.registerBlock("fluorite_block",
            (properties) -> new Block(
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                            .sound(CRYSTAL_SOUND)
                            .requiresCorrectToolForDrops()
                            .strength(1.5F, 2.0F)
            ));
    public static final DeferredItem<BlockItem> FLUORITE_BLOCK_ITEM = ItemInit.ITEMS.register("fluorite_block", key -> new TooltipTextBlockItem(FLUORITE_BLOCK.get(), new Item.Properties()));
    public static final DeferredBlock<Block> FLUORITE_BRICKS = BLOCKS.registerBlock("fluorite_bricks",
            (properties) -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(BlockInit.FLUORITE_BLOCK.get())
            ));
    public static final DeferredItem<BlockItem> FLUORITE_BRICKS_ITEM = ItemInit.ITEMS.register("fluorite_bricks", key -> new TooltipTextBlockItem(FLUORITE_BRICKS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> FLUORITE_BRICK_STAIRS = BLOCKS.register("fluorite_brick_stairs", key -> new StairBlock(
            FLUORITE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICK_STAIRS).sound(CRYSTAL_SOUND)
    ));
    public static final DeferredItem<BlockItem> FLUORITE_BRICK_STAIRS_ITEM = ItemInit.ITEMS.register("fluorite_brick_stairs", key -> new TooltipTextBlockItem(FLUORITE_BRICK_STAIRS.get(), new Item.Properties()));
    public static final BlockSetType FLUORITE_BRICK_SET_TYPE = BlockSetType.register(new BlockSetType("magitech:fluorite_brick"));
    public static final DeferredBlock<Block> FLUORITE_BRICK_SLAB = BLOCKS.register("fluorite_brick_slab", key -> new SlabBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICK_STAIRS).sound(CRYSTAL_SOUND)
    ));
    public static final DeferredItem<BlockItem> FLUORITE_BRICK_SLAB_ITEM = ItemInit.ITEMS.register("fluorite_brick_slab", key -> new TooltipTextBlockItem(FLUORITE_BRICK_SLAB.get(), new Item.Properties()));
    public static final DeferredBlock<Block> FLUORITE_BRICK_WALL = BLOCKS.register("fluorite_brick_wall", key -> new WallBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICK_WALL).sound(CRYSTAL_SOUND)
    ));
    public static final DeferredItem<BlockItem> FLUORITE_BRICK_WALL_ITEM = ItemInit.ITEMS.register("fluorite_brick_wall", key -> new TooltipTextBlockItem(FLUORITE_BRICK_WALL.get(), new Item.Properties()));
    public static final DeferredBlock<Block> TOURMALINE_BLOCK = BLOCKS.registerBlock("tourmaline_block",
            (properties) -> new Block(
                    BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK)
                            .sound(CRYSTAL_SOUND)
                            .requiresCorrectToolForDrops()
                            .strength(1.5F, 2.0F)
            ));
    public static final DeferredItem<BlockItem> TOURMALINE_BLOCK_ITEM = ItemInit.ITEMS.register("tourmaline_block", key -> new TooltipTextBlockItem(TOURMALINE_BLOCK.get(), new Item.Properties()));
    public static final DeferredBlock<Block> TOURMALINE_BRICKS = BLOCKS.registerBlock("tourmaline_bricks",
            (properties) -> new Block(
                    BlockBehaviour.Properties.ofFullCopy(BlockInit.TOURMALINE_BLOCK.get())
            ));
    public static final DeferredItem<BlockItem> TOURMALINE_BRICKS_ITEM = ItemInit.ITEMS.register("tourmaline_bricks", key -> new TooltipTextBlockItem(TOURMALINE_BRICKS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> TOURMALINE_BRICK_STAIRS = BLOCKS.register("tourmaline_brick_stairs", key -> new StairBlock(
            TOURMALINE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICK_STAIRS).sound(CRYSTAL_SOUND)
    ));
    public static final DeferredItem<BlockItem> TOURMALINE_BRICK_STAIRS_ITEM = ItemInit.ITEMS.register("tourmaline_brick_stairs", key -> new TooltipTextBlockItem(TOURMALINE_BRICK_STAIRS.get(), new Item.Properties()));
    public static final BlockSetType TOURMALINE_BRICK_SET_TYPE = BlockSetType.register(new BlockSetType("magitech:tourmaline_brick"));
    public static final DeferredBlock<Block> TOURMALINE_BRICK_SLAB = BLOCKS.register("tourmaline_brick_slab", key -> new SlabBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICK_STAIRS).sound(CRYSTAL_SOUND)
    ));
    public static final DeferredItem<BlockItem> TOURMALINE_BRICK_SLAB_ITEM = ItemInit.ITEMS.register("tourmaline_brick_slab", key -> new TooltipTextBlockItem(TOURMALINE_BRICK_SLAB.get(), new Item.Properties()));
    public static final DeferredBlock<Block> TOURMALINE_BRICK_WALL = BLOCKS.register("tourmaline_brick_wall", key -> new WallBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICK_WALL).sound(CRYSTAL_SOUND)
    ));
    public static final DeferredItem<BlockItem> TOURMALINE_BRICK_WALL_ITEM = ItemInit.ITEMS.register("tourmaline_brick_wall", key -> new TooltipTextBlockItem(TOURMALINE_BRICK_WALL.get(), new Item.Properties()));
    public static final DeferredBlock<Block> MANA_INSULATING_GLASS = BLOCKS.register("mana_insulating_glass", key -> new TransparentBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).sound(CRYSTAL_SOUND)
    ));
    public static final DeferredItem<BlockItem> MANA_INSULATING_GLASS_ITEM = ItemInit.ITEMS.register("mana_insulating_glass", key -> new TooltipTextBlockItem(MANA_INSULATING_GLASS.get(), new Item.Properties()));
    public static final BlockSetType CELIFERN_SET_TYPE = BlockSetType.register(new BlockSetType("magitech:celifern"));
    public static final WoodType CELIFERN_WOOD_TYPE = WoodType.register(new WoodType("magitech:celifern", CELIFERN_SET_TYPE));
    public static final DeferredBlock<Block> CELIFERN_FENCE_GATE = BLOCKS.register("celifern_fence_gate", key -> new FenceGateBlock(
            CELIFERN_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE)
    ));
    public static final DeferredItem<BlockItem> CELIFERN_FENCE_GATE_ITEM = ItemInit.ITEMS.register("celifern_fence_gate", key -> new TooltipTextBlockItem(CELIFERN_FENCE_GATE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CELIFERN_SIGN = BLOCKS.register("celifern_sign", key -> new StandingSignBlock(
            CELIFERN_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SIGN)
    ));
    public static final DeferredBlock<Block> CELIFERN_WALL_SIGN = BLOCKS.register("celifern_wall_sign", key -> new WallSignBlock(
            CELIFERN_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_SIGN)
    ));
    public static final DeferredItem<BlockItem> CELIFERN_SIGN_ITEM = ItemInit.ITEMS.register("celifern_sign", key -> new TooltipTextSignItem(new Item.Properties(), CELIFERN_SIGN.get(), CELIFERN_WALL_SIGN.get()));
    public static final DeferredBlock<Block> CELIFERN_HANGING_SIGN = BLOCKS.register("celifern_hanging_sign", key -> new CeilingHangingSignBlock(
            CELIFERN_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_HANGING_SIGN)
    ));
    public static final DeferredBlock<Block> CELIFERN_WALL_HANGING_SIGN = BLOCKS.register("celifern_wall_hanging_sign", key -> new WallHangingSignBlock(
            CELIFERN_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_HANGING_SIGN)
    ));
    public static final DeferredItem<BlockItem> CELIFERN_HANGING_SIGN_ITEM = ItemInit.ITEMS.register("celifern_hanging_sign", key -> new TooltipTextSignItem(new Item.Properties(), CELIFERN_HANGING_SIGN.get(), CELIFERN_WALL_HANGING_SIGN.get()));
    public static final DeferredBlock<Block> STRIPPED_CELIFERN_LOG = BLOCKS.register("stripped_celifern_log", key -> new RotatedPillarBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG)
                    .mapColor(MapColor.COLOR_GREEN)
    ));
    public static final DeferredItem<BlockItem> STRIPPED_CELIFERN_LOG_ITEM = ItemInit.ITEMS.register("stripped_celifern_log", key -> new TooltipTextBlockItem(STRIPPED_CELIFERN_LOG.get(), new Item.Properties()));
    public static final DeferredBlock<LodestoneLogBlock> CELIFERN_LOG = BLOCKS.register("celifern_log", key -> new LodestoneLogBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                    .mapColor(p_152624_ -> p_152624_.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y ? MapColor.COLOR_GREEN : MapColor.TERRACOTTA_GREEN), STRIPPED_CELIFERN_LOG
    ));
    public static final DeferredItem<BlockItem> CELIFERN_LOG_ITEM = ItemInit.ITEMS.register("celifern_log", key -> new TooltipTextBlockItem(CELIFERN_LOG.get(), new Item.Properties()));
    public static final DeferredBlock<RotatedPillarBlock> CELIFERN_WOOD = BLOCKS.register("celifern_wood", key -> new RotatedPillarBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)
                    .mapColor(MapColor.TERRACOTTA_GREEN)
    ));
    public static final DeferredItem<BlockItem> CELIFERN_WOOD_ITEM = ItemInit.ITEMS.register("celifern_wood", key -> new TooltipTextBlockItem(CELIFERN_WOOD.get(), new Item.Properties()));
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_CELIFERN_WOOD = BLOCKS.register("stripped_celifern_wood", key -> new RotatedPillarBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD)
                    .mapColor(MapColor.COLOR_GREEN)
    ));
    public static final DeferredItem<BlockItem> STRIPPED_CELIFERN_WOOD_ITEM = ItemInit.ITEMS.register("stripped_celifern_wood", key -> new TooltipTextBlockItem(STRIPPED_CELIFERN_WOOD.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CELIFERN_PLANKS = BLOCKS.register("celifern_planks", key -> new Block(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
    ));
    public static final DeferredItem<BlockItem> CELIFERN_PLANKS_ITEM = ItemInit.ITEMS.register("celifern_planks", key -> new TooltipTextBlockItem(CELIFERN_PLANKS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CELIFERN_STAIRS = BLOCKS.register("celifern_stairs", key -> new StairBlock(
            CELIFERN_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)
    ));
    public static final DeferredItem<BlockItem> CELIFERN_STAIRS_ITEM = ItemInit.ITEMS.register("celifern_stairs", key -> new TooltipTextBlockItem(CELIFERN_STAIRS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CELIFERN_SLAB = BLOCKS.register("celifern_slab", key -> new SlabBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)
    ));
    public static final DeferredItem<BlockItem> CELIFERN_SLAB_ITEM = ItemInit.ITEMS.register("celifern_slab", key -> new TooltipTextBlockItem(CELIFERN_SLAB.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CELIFERN_DOOR = BLOCKS.register("celifern_door", key -> new DoorBlock(
            CELIFERN_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR)
    ));
    public static final DeferredItem<BlockItem> CELIFERN_DOOR_ITEM = ItemInit.ITEMS.register("celifern_door", key -> new TooltipTextBlockItem(CELIFERN_DOOR.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CELIFERN_TRAPDOOR = BLOCKS.register("celifern_trapdoor", key -> new TrapDoorBlock(
            CELIFERN_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_TRAPDOOR)
    ));
    public static final DeferredItem<BlockItem> CELIFERN_TRAPDOOR_ITEM = ItemInit.ITEMS.register("celifern_trapdoor", key -> new TooltipTextBlockItem(CELIFERN_TRAPDOOR.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CELIFERN_FENCE = BLOCKS.register("celifern_fence", key -> new FenceBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE)
    ));
    public static final DeferredItem<BlockItem> CELIFERN_FENCE_ITEM = ItemInit.ITEMS.register("celifern_fence", key -> new TooltipTextBlockItem(CELIFERN_FENCE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CELIFERN_PRESSURE_PLATE = BLOCKS.register("celifern_pressure_plate", key -> new PressurePlateBlock(
            CELIFERN_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PRESSURE_PLATE)
    ));
    public static final DeferredItem<BlockItem> CELIFERN_PRESSURE_PLATE_ITEM = ItemInit.ITEMS.register("celifern_pressure_plate", key -> new TooltipTextBlockItem(CELIFERN_PRESSURE_PLATE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CELIFERN_BUTTON = BLOCKS.register("celifern_button", key -> new ButtonBlock(
            CELIFERN_SET_TYPE, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_BUTTON)
    ));
    public static final DeferredItem<BlockItem> CELIFERN_BUTTON_ITEM = ItemInit.ITEMS.register("celifern_button", key -> new TooltipTextBlockItem(CELIFERN_BUTTON.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CELIFERN_LEAVES = BLOCKS.register("celifern_leaves", key -> new LeavesBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.AZALEA_LEAVES)
    ));
    public static final DeferredItem<BlockItem> CELIFERN_LEAVES_ITEM = ItemInit.ITEMS.register("celifern_leaves", key -> new TooltipTextBlockItem(CELIFERN_LEAVES.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CELIFERN_SAPLING = BLOCKS.register("celifern_sapling", key -> new SaplingBlock(
            TreeGrowerInit.CELIFERN,
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)
    ));
    public static final DeferredItem<BlockItem> CELIFERN_SAPLING_ITEM = ItemInit.ITEMS.register("celifern_sapling", key -> new TooltipTextBlockItem(CELIFERN_SAPLING.get(), new Item.Properties()));
    public static final BlockSetType CHARCOAL_BIRCH_SET_TYPE = BlockSetType.register(new BlockSetType("magitech:charcoal_birch"));
    public static final WoodType CHARCOAL_BIRCH_WOOD_TYPE = WoodType.register(new WoodType("magitech:charcoal_birch", CHARCOAL_BIRCH_SET_TYPE));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_FENCE_GATE = BLOCKS.register("charcoal_birch_fence_gate", key -> new FenceGateBlock(
            CHARCOAL_BIRCH_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE)
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_FENCE_GATE_ITEM = ItemInit.ITEMS.register("charcoal_birch_fence_gate", key -> new TooltipTextBlockItem(CHARCOAL_BIRCH_FENCE_GATE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_SIGN = BLOCKS.register("charcoal_birch_sign", key -> new StandingSignBlock(
            CHARCOAL_BIRCH_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SIGN)
    ));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_WALL_SIGN = BLOCKS.register("charcoal_birch_wall_sign", key -> new WallSignBlock(
            CHARCOAL_BIRCH_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_SIGN)
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_SIGN_ITEM = ItemInit.ITEMS.register("charcoal_birch_sign", key -> new TooltipTextSignItem(new Item.Properties(), CHARCOAL_BIRCH_SIGN.get(), CHARCOAL_BIRCH_WALL_SIGN.get()));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_HANGING_SIGN = BLOCKS.register("charcoal_birch_hanging_sign", key -> new CeilingHangingSignBlock(
            CHARCOAL_BIRCH_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_HANGING_SIGN)
    ));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_WALL_HANGING_SIGN = BLOCKS.register("charcoal_birch_wall_hanging_sign", key -> new WallHangingSignBlock(
            CHARCOAL_BIRCH_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_HANGING_SIGN)
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_HANGING_SIGN_ITEM = ItemInit.ITEMS.register("charcoal_birch_hanging_sign", key -> new TooltipTextSignItem(new Item.Properties(), CHARCOAL_BIRCH_HANGING_SIGN.get(), CHARCOAL_BIRCH_WALL_HANGING_SIGN.get()));
    public static final DeferredBlock<Block> STRIPPED_CHARCOAL_BIRCH_LOG = BLOCKS.register("stripped_charcoal_birch_log", key -> new RotatedPillarBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG)
                    .mapColor(MapColor.COLOR_GREEN)
    ));
    public static final DeferredItem<BlockItem> STRIPPED_CHARCOAL_BIRCH_LOG_ITEM = ItemInit.ITEMS.register("stripped_charcoal_birch_log", key -> new TooltipTextBlockItem(STRIPPED_CHARCOAL_BIRCH_LOG.get(), new Item.Properties()));
    public static final DeferredBlock<LodestoneLogBlock> CHARCOAL_BIRCH_LOG = BLOCKS.register("charcoal_birch_log", key -> new LodestoneLogBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
                    .mapColor(p_152624_ -> p_152624_.getValue(LodestoneLogBlock.AXIS) == Direction.Axis.Y ? MapColor.COLOR_GREEN : MapColor.TERRACOTTA_GREEN), STRIPPED_CHARCOAL_BIRCH_LOG
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_LOG_ITEM = ItemInit.ITEMS.register("charcoal_birch_log", key -> new TooltipTextBlockItem(CHARCOAL_BIRCH_LOG.get(), new Item.Properties()));
    public static final DeferredBlock<RotatedPillarBlock> CHARCOAL_BIRCH_WOOD = BLOCKS.register("charcoal_birch_wood", key -> new RotatedPillarBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD)
                    .mapColor(MapColor.TERRACOTTA_GREEN)
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_WOOD_ITEM = ItemInit.ITEMS.register("charcoal_birch_wood", key -> new TooltipTextBlockItem(CHARCOAL_BIRCH_WOOD.get(), new Item.Properties()));
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_CHARCOAL_BIRCH_WOOD = BLOCKS.register("stripped_charcoal_birch_wood", key -> new RotatedPillarBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD)
                    .mapColor(MapColor.COLOR_GREEN)
    ));
    public static final DeferredItem<BlockItem> STRIPPED_CHARCOAL_BIRCH_WOOD_ITEM = ItemInit.ITEMS.register("stripped_charcoal_birch_wood", key -> new TooltipTextBlockItem(STRIPPED_CHARCOAL_BIRCH_WOOD.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_PLANKS = BLOCKS.register("charcoal_birch_planks", key -> new Block(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS)
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_PLANKS_ITEM = ItemInit.ITEMS.register("charcoal_birch_planks", key -> new TooltipTextBlockItem(CHARCOAL_BIRCH_PLANKS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_STAIRS = BLOCKS.register("charcoal_birch_stairs", key -> new StairBlock(
            CHARCOAL_BIRCH_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_STAIRS_ITEM = ItemInit.ITEMS.register("charcoal_birch_stairs", key -> new TooltipTextBlockItem(CHARCOAL_BIRCH_STAIRS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_SLAB = BLOCKS.register("charcoal_birch_slab", key -> new SlabBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_SLAB_ITEM = ItemInit.ITEMS.register("charcoal_birch_slab", key -> new TooltipTextBlockItem(CHARCOAL_BIRCH_SLAB.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_DOOR = BLOCKS.register("charcoal_birch_door", key -> new DoorBlock(
            CHARCOAL_BIRCH_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR)
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_DOOR_ITEM = ItemInit.ITEMS.register("charcoal_birch_door", key -> new TooltipTextBlockItem(CHARCOAL_BIRCH_DOOR.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_TRAPDOOR = BLOCKS.register("charcoal_birch_trapdoor", key -> new TrapDoorBlock(
            CHARCOAL_BIRCH_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_TRAPDOOR)
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_TRAPDOOR_ITEM = ItemInit.ITEMS.register("charcoal_birch_trapdoor", key -> new TooltipTextBlockItem(CHARCOAL_BIRCH_TRAPDOOR.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_FENCE = BLOCKS.register("charcoal_birch_fence", key -> new FenceBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE)
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_FENCE_ITEM = ItemInit.ITEMS.register("charcoal_birch_fence", key -> new TooltipTextBlockItem(CHARCOAL_BIRCH_FENCE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_PRESSURE_PLATE = BLOCKS.register("charcoal_birch_pressure_plate", key -> new PressurePlateBlock(
            CHARCOAL_BIRCH_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PRESSURE_PLATE)
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_PRESSURE_PLATE_ITEM = ItemInit.ITEMS.register("charcoal_birch_pressure_plate", key -> new TooltipTextBlockItem(CHARCOAL_BIRCH_PRESSURE_PLATE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_BUTTON = BLOCKS.register("charcoal_birch_button", key -> new ButtonBlock(
            CHARCOAL_BIRCH_SET_TYPE, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_BUTTON)
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_BUTTON_ITEM = ItemInit.ITEMS.register("charcoal_birch_button", key -> new TooltipTextBlockItem(CHARCOAL_BIRCH_BUTTON.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_LEAVES = BLOCKS.register("charcoal_birch_leaves", key -> new LeavesBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.AZALEA_LEAVES)
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_LEAVES_ITEM = ItemInit.ITEMS.register("charcoal_birch_leaves", key -> new TooltipTextBlockItem(CHARCOAL_BIRCH_LEAVES.get(), new Item.Properties()));
    public static final DeferredBlock<Block> CHARCOAL_BIRCH_SAPLING = BLOCKS.register("charcoal_birch_sapling", key -> new SaplingBlock(
            TreeGrowerInit.CHARCOAL_BIRCH,
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)
    ));
    public static final DeferredItem<BlockItem> CHARCOAL_BIRCH_SAPLING_ITEM = ItemInit.ITEMS.register("charcoal_birch_sapling", key -> new TooltipTextBlockItem(CHARCOAL_BIRCH_SAPLING.get(), new Item.Properties()));
    public static final DeferredBlock<Block> SCORCHED_GRASS_SOIL = BLOCKS.register("scorched_grass_soil", key -> new ScorchedGrassSoilBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.GRASS_BLOCK).sound(SoundType.ROOTED_DIRT).mapColor(MapColor.COLOR_LIGHT_GRAY)
    ));


    public static final BlockSetType MYSTWOOD_SET_TYPE = BlockSetType.register(new BlockSetType("magitech:mystwood"));
    public static final WoodType MYSTWOOD_WOOD_TYPE = WoodType.register(new WoodType("magitech:mystwood", MYSTWOOD_SET_TYPE));
    public static final DeferredBlock<Block> MYSTWOOD_FENCE_GATE = BLOCKS.register("mystwood_fence_gate", key -> new FenceGateBlock(
            MYSTWOOD_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE).sound(SoundType.CHERRY_WOOD)
    ));
    public static final DeferredItem<BlockItem> MYSTWOOD_FENCE_GATE_ITEM = ItemInit.ITEMS.register("mystwood_fence_gate", key -> new TooltipTextBlockItem(MYSTWOOD_FENCE_GATE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> MYSTWOOD_SIGN = BLOCKS.register("mystwood_sign", key -> new StandingSignBlock(
            MYSTWOOD_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SIGN).sound(SoundType.CHERRY_WOOD)
    ));
    public static final DeferredBlock<Block> MYSTWOOD_WALL_SIGN = BLOCKS.register("mystwood_wall_sign", key -> new WallSignBlock(
            MYSTWOOD_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_SIGN).sound(SoundType.CHERRY_WOOD)
    ));
    public static final DeferredItem<BlockItem> MYSTWOOD_SIGN_ITEM = ItemInit.ITEMS.register("mystwood_sign", key -> new TooltipTextSignItem(new Item.Properties(), MYSTWOOD_SIGN.get(), MYSTWOOD_WALL_SIGN.get()));
    public static final DeferredBlock<Block> MYSTWOOD_HANGING_SIGN = BLOCKS.register("mystwood_hanging_sign", key -> new CeilingHangingSignBlock(
            MYSTWOOD_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_HANGING_SIGN).sound(SoundType.CHERRY_WOOD)
    ));
    public static final DeferredBlock<Block> MYSTWOOD_WALL_HANGING_SIGN = BLOCKS.register("mystwood_wall_hanging_sign", key -> new WallHangingSignBlock(
            MYSTWOOD_WOOD_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WALL_HANGING_SIGN).sound(SoundType.CHERRY_WOOD)
    ));
    public static final DeferredItem<BlockItem> MYSTWOOD_HANGING_SIGN_ITEM = ItemInit.ITEMS.register("mystwood_hanging_sign", key -> new TooltipTextSignItem(new Item.Properties(), MYSTWOOD_HANGING_SIGN.get(), MYSTWOOD_WALL_HANGING_SIGN.get()));
    public static final DeferredBlock<Block> STRIPPED_MYSTWOOD_LOG = BLOCKS.register("stripped_mystwood_log", key -> new RotatedPillarBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG)
                    .mapColor(MapColor.COLOR_GREEN)
    ));
    public static final DeferredItem<BlockItem> STRIPPED_MYSTWOOD_LOG_ITEM = ItemInit.ITEMS.register("stripped_mystwood_log", key -> new TooltipTextBlockItem(STRIPPED_MYSTWOOD_LOG.get(), new Item.Properties()));
    public static final DeferredBlock<RotatedPillarBlock> CONDUCTIVE_STRIPPED_MYSTWOOD_LOG = BLOCKS.register("conductive_stripped_mystwood_log", key -> new RotatedPillarBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_LOG)
                    .mapColor(MapColor.COLOR_GREEN)
    ));
    public static final DeferredItem<BlockItem> CONDUCTIVE_STRIPPED_MYSTWOOD_LOG_ITEM = ItemInit.ITEMS.register("conductive_stripped_mystwood_log", key -> new TooltipTextBlockItem(CONDUCTIVE_STRIPPED_MYSTWOOD_LOG.get(), new Item.Properties()));
    public static final DeferredBlock<LodestoneLogBlock> MYSTWOOD_LOG = BLOCKS.register("mystwood_log", key -> new LodestoneLogBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG).sound(SoundType.CHERRY_WOOD)
                    .mapColor(p_152624_ -> p_152624_.getValue(LodestoneLogBlock.AXIS) == Direction.Axis.Y ? MapColor.COLOR_GREEN : MapColor.TERRACOTTA_GREEN)
    ));
    public static final DeferredItem<BlockItem> MYSTWOOD_LOG_ITEM = ItemInit.ITEMS.register("mystwood_log", key -> new TooltipTextBlockItem(MYSTWOOD_LOG.get(), new Item.Properties()));
    public static final DeferredBlock<RotatedPillarBlock> MYSTWOOD_WOOD = BLOCKS.register("mystwood_wood", key -> new RotatedPillarBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_WOOD).sound(SoundType.CHERRY_WOOD)
                    .mapColor(MapColor.TERRACOTTA_GREEN)
    ));
    public static final DeferredItem<BlockItem> MYSTWOOD_WOOD_ITEM = ItemInit.ITEMS.register("mystwood_wood", key -> new TooltipTextBlockItem(MYSTWOOD_WOOD.get(), new Item.Properties()));
    public static final DeferredBlock<RotatedPillarBlock> STRIPPED_MYSTWOOD_WOOD = BLOCKS.register("stripped_mystwood_wood", key -> new RotatedPillarBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.STRIPPED_OAK_WOOD)
                    .mapColor(MapColor.COLOR_GREEN)
    ));
    public static final DeferredItem<BlockItem> STRIPPED_MYSTWOOD_WOOD_ITEM = ItemInit.ITEMS.register("stripped_mystwood_wood", key -> new TooltipTextBlockItem(STRIPPED_MYSTWOOD_WOOD.get(), new Item.Properties()));
    public static final DeferredBlock<Block> MYSTWOOD_PLANKS = BLOCKS.register("mystwood_planks", key -> new Block(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).sound(SoundType.CHERRY_WOOD)
    ));
    public static final DeferredItem<BlockItem> MYSTWOOD_PLANKS_ITEM = ItemInit.ITEMS.register("mystwood_planks", key -> new TooltipTextBlockItem(MYSTWOOD_PLANKS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> MYSTWOOD_ENCLOSURE = BLOCKS.register("mystwood_enclosure", key -> new Block(
            BlockBehaviour.Properties.ofFullCopy(MYSTWOOD_PLANKS.get())
    ));
    public static final DeferredItem<BlockItem> MYSTWOOD_ENCLOSURE_ITEM = ItemInit.ITEMS.register("mystwood_enclosure", key -> new TooltipTextBlockItem(MYSTWOOD_ENCLOSURE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> MYSTWOOD_STAIRS = BLOCKS.register("mystwood_stairs", key -> new StairBlock(
            MYSTWOOD_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS).sound(SoundType.CHERRY_WOOD)
    ));
    public static final DeferredItem<BlockItem> MYSTWOOD_STAIRS_ITEM = ItemInit.ITEMS.register("mystwood_stairs", key -> new TooltipTextBlockItem(MYSTWOOD_STAIRS.get(), new Item.Properties()));
    public static final DeferredBlock<Block> MYSTWOOD_SLAB = BLOCKS.register("mystwood_slab", key -> new SlabBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB).sound(SoundType.CHERRY_WOOD)
    ));
    public static final DeferredItem<BlockItem> MYSTWOOD_SLAB_ITEM = ItemInit.ITEMS.register("mystwood_slab", key -> new TooltipTextBlockItem(MYSTWOOD_SLAB.get(), new Item.Properties()));
    public static final DeferredBlock<Block> MYSTWOOD_DOOR = BLOCKS.register("mystwood_door", key -> new DoorBlock(
            MYSTWOOD_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR).sound(SoundType.CHERRY_WOOD)
    ));
    public static final DeferredItem<BlockItem> MYSTWOOD_DOOR_ITEM = ItemInit.ITEMS.register("mystwood_door", key -> new TooltipTextBlockItem(MYSTWOOD_DOOR.get(), new Item.Properties()));
    public static final DeferredBlock<Block> MYSTWOOD_TRAPDOOR = BLOCKS.register("mystwood_trapdoor", key -> new TrapDoorBlock(
            MYSTWOOD_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_TRAPDOOR).sound(SoundType.CHERRY_WOOD)
    ));
    public static final DeferredItem<BlockItem> MYSTWOOD_TRAPDOOR_ITEM = ItemInit.ITEMS.register("mystwood_trapdoor", key -> new TooltipTextBlockItem(MYSTWOOD_TRAPDOOR.get(), new Item.Properties()));
    public static final DeferredBlock<Block> MYSTWOOD_FENCE = BLOCKS.register("mystwood_fence", key -> new FenceBlock(
            BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE).sound(SoundType.CHERRY_WOOD)
    ));
    public static final DeferredItem<BlockItem> MYSTWOOD_FENCE_ITEM = ItemInit.ITEMS.register("mystwood_fence", key -> new TooltipTextBlockItem(MYSTWOOD_FENCE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> MYSTWOOD_PRESSURE_PLATE = BLOCKS.register("mystwood_pressure_plate", key -> new PressurePlateBlock(
            MYSTWOOD_SET_TYPE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PRESSURE_PLATE).sound(SoundType.CHERRY_WOOD)
    ));
    public static final DeferredItem<BlockItem> MYSTWOOD_PRESSURE_PLATE_ITEM = ItemInit.ITEMS.register("mystwood_pressure_plate", key -> new TooltipTextBlockItem(MYSTWOOD_PRESSURE_PLATE.get(), new Item.Properties()));
    public static final DeferredBlock<Block> MYSTWOOD_BUTTON = BLOCKS.register("mystwood_button", key -> new ButtonBlock(
            MYSTWOOD_SET_TYPE, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_BUTTON).sound(SoundType.CHERRY_WOOD)
    ));
    public static final DeferredItem<BlockItem> MYSTWOOD_BUTTON_ITEM = ItemInit.ITEMS.register("mystwood_button", key -> new TooltipTextBlockItem(MYSTWOOD_BUTTON.get(), new Item.Properties()));

    public static final DeferredItem<BlockItem> SCORCHED_GRASS_SOIL_ITEM = ItemInit.ITEMS.register("scorched_grass_soil", key -> new TooltipTextBlockItem(SCORCHED_GRASS_SOIL.get(), new Item.Properties()));
    public static final DeferredBlock<Block> SCORCHED_SOIL = BLOCKS.register("scorched_soil", key -> new Block(
            BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT).sound(SoundType.ROOTED_DIRT).mapColor(MapColor.COLOR_BROWN)
    ));
    public static final DeferredItem<BlockItem> SCORCHED_SOIL_ITEM = ItemInit.ITEMS.register("scorched_soil", key -> new TooltipTextBlockItem(SCORCHED_SOIL.get(), new Item.Properties()));
    public static final DeferredBlock<Block> MANA_BERRY_BUSH = BLOCKS.register(
            "mana_berry_bush",
            () -> new ManaBerryBushBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH)
                            .lightLevel(p_187431_ -> 5)
            )
    );
    public static final DeferredBlock<Block> QUARTZ_PLANT_BUSH = BLOCKS.register(
            "quartz_plant_bush",
            () -> new QuartzPlantBushBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH)
                            .lightLevel(p_187431_ -> 5)
            )
    );
    public static final DeferredBlock<Block> MISTALIA_PETALS = BLOCKS.register(
            "mistalia_petals",
            () -> new MistaliaPetalsBlock(
                    BlockBehaviour.Properties.ofFullCopy(Blocks.PINK_PETALS)
            )
    );
    public static final DeferredItem<BlockItem> MISTALIA_PETALS_ITEM = ItemInit.ITEMS.register("mistalia_petals", key -> new TooltipTextBlockItem(MISTALIA_PETALS.get(), new Item.Properties()));


    public static final DeferredBlock<Block> LUMINOUS_SHARD = BLOCKS.register(
            "luminous_shard",
            () -> new LuminousShardBlock(
                    BlockBehaviour.Properties.of().replaceable().noCollission().noLootTable().noTerrainParticles().pushReaction(PushReaction.DESTROY).lightLevel((blockState) -> 15)
            )
    );

    public static final DeferredBlock<ManaLanternBlock> MANA_LANTERN = BLOCKS.registerBlock("mana_lantern",
            ManaLanternBlock::new,
            BlockBehaviour.Properties.ofFullCopy(Blocks.LANTERN));
    public static final DeferredItem<BlockItem> MANA_LANTERN_ITEM = ItemInit.ITEMS.register("mana_lantern", key -> new TooltipTextBlockItem(MANA_LANTERN.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<ManaLanternBlockEntity>> MANA_LANTERN_ENTITY =
            BLOCK_ENITIES.register("mana_lantern", () -> BlockEntityType.Builder.of(
                    ManaLanternBlockEntity::new, MANA_LANTERN.get()).build(null));

    public static final DeferredBlock<ManaLampPillarBlock> MANA_LAMP_PILLAR = BLOCKS.registerBlock("mana_lamp_pillar",
            (properties) -> new ManaLampPillarBlock(
                    BlockBehaviour.Properties.ofFullCopy(FLUXIUM_ENCLOSURE.get())
                            .lightLevel(state -> 15)
            ));
    public static final DeferredItem<BlockItem> MANA_LAMP_PILLAR_ITEM = ItemInit.ITEMS.register("mana_lamp_pillar", key -> new TooltipTextBlockItem(MANA_LAMP_PILLAR.get(), new Item.Properties()));
    public static final Supplier<BlockEntityType<ManaLampPillarBlockEntity>> MANA_LAMP_PILLAR_ENTITY =
            BLOCK_ENITIES.register("mana_lamp_pillar", () -> BlockEntityType.Builder.of(
                    ManaLampPillarBlockEntity::new, MANA_LAMP_PILLAR.get()).build(null));

    public static final DeferredBlock<ManaLampPillarBaseBlock> MANA_LAMP_PILLAR_BASE = BLOCKS.registerBlock("mana_lamp_pillar_base",
            (properties) -> new ManaLampPillarBaseBlock(
                    BlockBehaviour.Properties.ofFullCopy(FLUXIUM_ENCLOSURE.get())
                            .lightLevel(state -> 5)
            ));
    public static final DeferredItem<BlockItem> MANA_LAMP_PILLAR_BASE_ITEM = ItemInit.ITEMS.register("mana_lamp_pillar_base", key -> new TooltipTextBlockItem(MANA_LAMP_PILLAR_BASE.get(), new Item.Properties()));

    public static void registerBlocks(IEventBus eventBus) {
        Magitech.LOGGER.info("Registering Blocks for" + Magitech.MOD_ID);
        BLOCKS.register(eventBus);
        BLOCK_ENITIES.register(eventBus);
    }


}
