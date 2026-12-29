package net.stln.magitech.datagen;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.ModelBuilder.FaceRotation;
import net.neoforged.neoforge.client.model.generators.ModelProvider;
import net.neoforged.neoforge.client.model.generators.loaders.CompositeModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.stln.magitech.Magitech;
import net.stln.magitech.content.block.BlockInit;
import net.stln.magitech.content.block.BlockStatePropertyInit;
import net.stln.magitech.content.block.ThermalManaFurnaceBlock;
import net.stln.magitech.content.block.TrapHatchBlock;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, Magitech.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        sideBottomTopBlockWithItem(BlockInit.ENGINEERING_WORKBENCH.get());
        sideBottomTopBlockWithItem(BlockInit.ASSEMBLY_WORKBENCH.get());
        sideBottomTopBlockWithItem(BlockInit.REPAIRING_WORKBENCH.get());
        sideBottomTopBlockWithItem(BlockInit.UPGRADE_WORKBENCH.get());
        horizontalHandModeledBlockWithItem(BlockInit.TOOL_HANGER.get());
        handModeledBlockWithItem(BlockInit.INFUSER.get());
        horizontalHandModeledBlockWithItem(BlockInit.ZARDIUS_CRUCIBLE.get());
        handModeledBlockWithItem(BlockInit.PEDESTAL_PYLON.get());
        directionalHandModeledBlockWithItem(BlockInit.MANA_NODE.get());
        directionalHandModeledBlockWithItem(BlockInit.MANA_RELAY.get());
        axisHandModeledBlockWithInventoryModelItem(BlockInit.MANA_VESSEL.get());
        directionalPoweredHandModeledBlockWithItem(BlockInit.MANA_STRANDER.get());
        directionalPoweredHandModeledBlockWithItem(BlockInit.MANA_RECEIVER.get());
        directionalPoweredHandModeledBlockWithItem(BlockInit.SHOCK_BLASTER.get());
        directionalPoweredHandModeledBlockWithItem(BlockInit.MANA_COLLECTOR.get());
        directionalPoweredHandModeledBlockWithItem(BlockInit.ENTANGLER.get());
        directionalPoweredHandModeledBlockWithItem(BlockInit.DETANGLER.get());
        directionalPoweredHandModeledBlockWithItem(BlockInit.ITEM_COLLECTOR.get());
        handModeledBlockWithInventoryModelItem(BlockInit.CRUSHER.get());
        handModeledBlockWithInventoryModelItem(BlockInit.COMPRESSOR.get());
        handModeledBlockWithItem(BlockInit.MANA_JUNCTION.get());
        handModeledBlockWithItem(BlockInit.INFUSION_ALTAR.get());
        directionalHandModeledBlockWithItem(BlockInit.ENVIROMETER.get());
        directionalHandModeledBlockWithItem(BlockInit.ENHANCED_MANA_NODE.get());
        directionalHandModeledBlockWithItem(BlockInit.ENHANCED_MANA_RELAY.get());
        axisHandModeledBlockWithInventoryModelItem(BlockInit.ENHANCED_MANA_VESSEL.get());
        directionalPoweredHandModeledBlockWithItem(BlockInit.MANA_PUMP.get());
        axisBlockWithItem(BlockInit.CREATIVE_MANA_SOURCE.get(), "creative_mana_source", "creative_connector");
        axisBlockWithItem(BlockInit.CREATIVE_MANA_SINK.get(), "creative_mana_sink", "creative_connector");
        simpleBlockWithItem(BlockInit.PALETTE_TEST.get(), models().cubeAll("palette_test", ResourceLocation.withDefaultNamespace("block/stone")));
        blockWithItem(BlockInit.FLUORITE_ORE.get());
        blockWithItem(BlockInit.DEEPSLATE_FLUORITE_ORE.get());
        blockWithItem(BlockInit.TOURMALINE_ORE.get());
        blockWithItem(BlockInit.DEEPSLATE_TOURMALINE_ORE.get());
        blockWithItem(BlockInit.ZINC_ORE.get());
        blockWithItem(BlockInit.DEEPSLATE_ZINC_ORE.get());
        blockWithItem(BlockInit.RAW_ZINC_BLOCK.get());
        blockWithItem(BlockInit.ZINC_BLOCK.get());
        blockWithItem(BlockInit.FLUXIUM_BLOCK.get());
        simpleBlockWithItem(BlockInit.FLUXIUM_ENCLOSURE.get(), models().cubeAll("fluxium_enclosure", Magitech.id("block/machine/fluxium/fluxium_enclosure")));
        blockWithItem(BlockInit.SULFUR_BLOCK.get());
        blockWithItem(BlockInit.ALCHECRYSITE.get());
        stairsBlockWithItem(BlockInit.ALCHECRYSITE_STAIRS.get(), BlockInit.ALCHECRYSITE.get());
        slabBlockWithItem(BlockInit.ALCHECRYSITE_SLAB.get(), BlockInit.ALCHECRYSITE.get());
        wallBlockWithItem(BlockInit.ALCHECRYSITE_WALL.get(), BlockInit.ALCHECRYSITE.get());
        blockWithItem(BlockInit.POLISHED_ALCHECRYSITE.get());
        stairsBlockWithItem(BlockInit.POLISHED_ALCHECRYSITE_STAIRS.get(), BlockInit.POLISHED_ALCHECRYSITE.get());
        slabBlockWithItem(BlockInit.POLISHED_ALCHECRYSITE_SLAB.get(), BlockInit.POLISHED_ALCHECRYSITE.get());
        wallBlockWithItem(BlockInit.POLISHED_ALCHECRYSITE_WALL.get(), BlockInit.POLISHED_ALCHECRYSITE.get());
        blockWithItem(BlockInit.ALCHECRYSITE_BRICKS.get());
        stairsBlockWithItem(BlockInit.ALCHECRYSITE_BRICK_STAIRS.get(), BlockInit.ALCHECRYSITE_BRICKS.get());
        slabBlockWithItem(BlockInit.ALCHECRYSITE_BRICK_SLAB.get(), BlockInit.ALCHECRYSITE_BRICKS.get());
        wallBlockWithItem(BlockInit.ALCHECRYSITE_BRICK_WALL.get(), BlockInit.ALCHECRYSITE_BRICKS.get());
        blockWithItem(BlockInit.ALCHECRYSITE_TILES.get());
        blockWithItem(BlockInit.VESPERITE.get());
        stairsBlockWithItem(BlockInit.VESPERITE_STAIRS.get(), BlockInit.VESPERITE.get());
        slabBlockWithItem(BlockInit.VESPERITE_SLAB.get(), BlockInit.VESPERITE.get());
        wallBlockWithItem(BlockInit.VESPERITE_WALL.get(), BlockInit.VESPERITE.get());
        blockWithItem(BlockInit.POLISHED_VESPERITE.get());
        stairsBlockWithItem(BlockInit.POLISHED_VESPERITE_STAIRS.get(), BlockInit.POLISHED_VESPERITE.get());
        slabBlockWithItem(BlockInit.POLISHED_VESPERITE_SLAB.get(), BlockInit.POLISHED_VESPERITE.get());
        wallBlockWithItem(BlockInit.POLISHED_VESPERITE_WALL.get(), BlockInit.POLISHED_VESPERITE.get());
        blockWithItem(BlockInit.VESPERITE_BRICKS.get());
        stairsBlockWithItem(BlockInit.VESPERITE_BRICK_STAIRS.get(), BlockInit.VESPERITE_BRICKS.get());
        slabBlockWithItem(BlockInit.VESPERITE_BRICK_SLAB.get(), BlockInit.VESPERITE_BRICKS.get());
        wallBlockWithItem(BlockInit.VESPERITE_BRICK_WALL.get(), BlockInit.VESPERITE_BRICKS.get());
        blockWithItem(BlockInit.CUT_VESPERITE.get());
        stairsBlockWithItem(BlockInit.CUT_VESPERITE_STAIRS.get(), BlockInit.CUT_VESPERITE.get());
        slabBlockWithItem(BlockInit.CUT_VESPERITE_SLAB.get(), BlockInit.CUT_VESPERITE.get());
        wallBlockWithItem(BlockInit.CUT_VESPERITE_WALL.get(), BlockInit.CUT_VESPERITE.get());
        blockWithItem(BlockInit.FLUORITE_BLOCK.get());
        blockWithItem(BlockInit.FLUORITE_BRICKS.get());
         stairsBlockWithItem(BlockInit.FLUORITE_BRICK_STAIRS.get(), BlockInit.FLUORITE_BRICKS.get());
         slabBlockWithItem(BlockInit.FLUORITE_BRICK_SLAB.get(), BlockInit.FLUORITE_BRICKS.get());
         wallBlockWithItem(BlockInit.FLUORITE_BRICK_WALL.get(), BlockInit.FLUORITE_BRICKS.get());
         blockWithItem(BlockInit.TOURMALINE_BLOCK.get());
         blockWithItem(BlockInit.TOURMALINE_BRICKS.get());
         stairsBlockWithItem(BlockInit.TOURMALINE_BRICK_STAIRS.get(), BlockInit.TOURMALINE_BRICKS.get());
         slabBlockWithItem(BlockInit.TOURMALINE_BRICK_SLAB.get(), BlockInit.TOURMALINE_BRICKS.get());
         wallBlockWithItem(BlockInit.TOURMALINE_BRICK_WALL.get(), BlockInit.TOURMALINE_BRICKS.get());
         glassBlockWithItem(BlockInit.MANA_INSULATING_GLASS.get());
        logBlockWithItem(BlockInit.CELIFERN_LOG.get());
        woodBlockWithItem(BlockInit.CELIFERN_WOOD.get());
        logBlockWithItem(BlockInit.STRIPPED_CELIFERN_LOG.get());
        woodBlockWithItem(BlockInit.STRIPPED_CELIFERN_WOOD.get());
        blockWithItem(BlockInit.CELIFERN_PLANKS.get());
        stairsBlockWithItem(BlockInit.CELIFERN_STAIRS.get(), BlockInit.CELIFERN_PLANKS.get());
        slabBlockWithItem(BlockInit.CELIFERN_SLAB.get(), BlockInit.CELIFERN_PLANKS.get());
        fenceBlockWithItem(BlockInit.CELIFERN_FENCE.get(), BlockInit.CELIFERN_PLANKS.get());
        fenceGateBlockWithItem(BlockInit.CELIFERN_FENCE_GATE.get(), BlockInit.CELIFERN_PLANKS.get());
        doorBlock(BlockInit.CELIFERN_DOOR.get());
        trapdoorBlockWithItem(BlockInit.CELIFERN_TRAPDOOR.get(), true);
        pressurePlateBlockWithItem(BlockInit.CELIFERN_PRESSURE_PLATE.get(), BlockInit.CELIFERN_PLANKS.get());
        buttonBlockWithItem(BlockInit.CELIFERN_BUTTON.get(), BlockInit.CELIFERN_PLANKS.get());
        leavesBlockWithItem(BlockInit.CELIFERN_LEAVES.get());
        saplingBlock(BlockInit.CELIFERN_SAPLING.get());
        signBlock(BlockInit.CELIFERN_SIGN.get(), BlockInit.CELIFERN_WALL_SIGN.get(), BlockInit.CELIFERN_PLANKS.get());
        hangingSignBlock(BlockInit.CELIFERN_HANGING_SIGN.get(), BlockInit.CELIFERN_WALL_HANGING_SIGN.get(), BlockInit.STRIPPED_CELIFERN_LOG.get());
        logBlockWithItem(BlockInit.CHARCOAL_BIRCH_LOG.get());
        woodBlockWithItem(BlockInit.CHARCOAL_BIRCH_WOOD.get());
        logBlockWithItem(BlockInit.STRIPPED_CHARCOAL_BIRCH_LOG.get());
        woodBlockWithItem(BlockInit.STRIPPED_CHARCOAL_BIRCH_WOOD.get());
        blockWithItem(BlockInit.CHARCOAL_BIRCH_PLANKS.get());
        stairsBlockWithItem(BlockInit.CHARCOAL_BIRCH_STAIRS.get(), BlockInit.CHARCOAL_BIRCH_PLANKS.get());
        slabBlockWithItem(BlockInit.CHARCOAL_BIRCH_SLAB.get(), BlockInit.CHARCOAL_BIRCH_PLANKS.get());
        fenceBlockWithItem(BlockInit.CHARCOAL_BIRCH_FENCE.get(), BlockInit.CHARCOAL_BIRCH_PLANKS.get());
        fenceGateBlockWithItem(BlockInit.CHARCOAL_BIRCH_FENCE_GATE.get(), BlockInit.CHARCOAL_BIRCH_PLANKS.get());
        doorBlock(BlockInit.CHARCOAL_BIRCH_DOOR.get());
        trapdoorBlockWithItem(BlockInit.CHARCOAL_BIRCH_TRAPDOOR.get(), true);
        pressurePlateBlockWithItem(BlockInit.CHARCOAL_BIRCH_PRESSURE_PLATE.get(), BlockInit.CHARCOAL_BIRCH_PLANKS.get());
        buttonBlockWithItem(BlockInit.CHARCOAL_BIRCH_BUTTON.get(), BlockInit.CHARCOAL_BIRCH_PLANKS.get());
        leavesBlockWithItem(BlockInit.CHARCOAL_BIRCH_LEAVES.get());
        saplingBlock(BlockInit.CHARCOAL_BIRCH_SAPLING.get());
        signBlock(BlockInit.CHARCOAL_BIRCH_SIGN.get(), BlockInit.CHARCOAL_BIRCH_WALL_SIGN.get(), BlockInit.CHARCOAL_BIRCH_PLANKS.get());
        hangingSignBlock(BlockInit.CHARCOAL_BIRCH_HANGING_SIGN.get(), BlockInit.CHARCOAL_BIRCH_WALL_HANGING_SIGN.get(), BlockInit.STRIPPED_CHARCOAL_BIRCH_LOG.get());
         logBlockWithItem(BlockInit.MYSTWOOD_LOG.get());
         woodBlockWithItem(BlockInit.MYSTWOOD_WOOD.get());
         logBlockWithItem(BlockInit.STRIPPED_MYSTWOOD_LOG.get());
         conductiveLogBlockWithItem(BlockInit.CONDUCTIVE_STRIPPED_MYSTWOOD_LOG.get());
         woodBlockWithItem(BlockInit.STRIPPED_MYSTWOOD_WOOD.get());
         blockWithItem(BlockInit.MYSTWOOD_PLANKS.get());
         simpleBlockWithItem(BlockInit.MYSTWOOD_ENCLOSURE.get(), models().cubeAll("mystwood_enclosure", Magitech.id("block/machine/mystwood/mystwood_enclosure")));
         stairsBlockWithItem(BlockInit.MYSTWOOD_STAIRS.get(), BlockInit.MYSTWOOD_PLANKS.get());
        slabBlockWithItem(BlockInit.MYSTWOOD_SLAB.get(), BlockInit.MYSTWOOD_PLANKS.get());
        fenceBlockWithItem(BlockInit.MYSTWOOD_FENCE.get(), BlockInit.MYSTWOOD_PLANKS.get());
        fenceGateBlockWithItem(BlockInit.MYSTWOOD_FENCE_GATE.get(), BlockInit.MYSTWOOD_PLANKS.get());
        doorBlock(BlockInit.MYSTWOOD_DOOR.get());
        trapdoorBlockWithItem(BlockInit.MYSTWOOD_TRAPDOOR.get(), true);
        pressurePlateBlockWithItem(BlockInit.MYSTWOOD_PRESSURE_PLATE.get(), BlockInit.MYSTWOOD_PLANKS.get());
        buttonBlockWithItem(BlockInit.MYSTWOOD_BUTTON.get(), BlockInit.MYSTWOOD_PLANKS.get());
        signBlock(BlockInit.MYSTWOOD_SIGN.get(), BlockInit.MYSTWOOD_WALL_SIGN.get(), BlockInit.MYSTWOOD_PLANKS.get());
        hangingSignBlock(BlockInit.MYSTWOOD_HANGING_SIGN.get(), BlockInit.MYSTWOOD_WALL_HANGING_SIGN.get(), BlockInit.STRIPPED_MYSTWOOD_LOG.get());
        grassBlockWithItem(BlockInit.SCORCHED_GRASS_SOIL.get(), BlockInit.SCORCHED_SOIL.get());
        blockWithItem(BlockInit.SCORCHED_SOIL.get());
        manaBerryBushBlock(BlockInit.MANA_BERRY_BUSH.get());
        manaBerryBushBlock(BlockInit.QUARTZ_PLANT_BUSH.get());
        crystalClusterBlock(BlockInit.FLUORITE_CRYSTAL_CLUSTER.get());
        crystalClusterBlock(BlockInit.REDSTONE_CRYSTAL_CLUSTER.get());
        crystalClusterBlock(BlockInit.SULFUR_CRYSTAL_CLUSTER.get());
        luminousShardBlock(BlockInit.LUMINOUS_SHARD.get());
        manaLanternBlock(BlockInit.MANA_LANTERN.get());
        axisHandModeledBlockWithItem(BlockInit.MANA_LAMP_PILLAR.get());
        directionalHandModeledBlockWithItem(BlockInit.MANA_LAMP_PILLAR_BASE.get());
        mistaliaPetalsBlock(BlockInit.MISTALIA_PETALS.get());
        riftSpawnerBlock(BlockInit.RIFT_SPAWNER.get());
        trapHatchBlock(BlockInit.TRAP_HATCH.get());
        fieldEffectMachineBlock(BlockInit.CHILLER.get());
        fieldEffectMachineBlock(BlockInit.HEAT_BURNER.get());
        thermalManaFurnaceBlock(BlockInit.THERMAL_MANA_FURNACE.get());
    }

    private String getName(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    private void blockItem(Block block) {
        simpleBlockItem(block, new ModelFile.UncheckedModelFile(blockTexture(block)));
    }

    private void handModeledBlockWithItem(Block block) {
        simpleBlock(block, new ModelFile.ExistingModelFile(blockTexture(block), this.models().existingFileHelper));
        simpleBlockItem(block, new ModelFile.UncheckedModelFile(blockTexture(block)));
    }

    private void handModeledBlockWithInventoryModelItem(Block block) {
        simpleBlock(block, new ModelFile.ExistingModelFile(blockTexture(block), this.models().existingFileHelper));
        simpleBlockItem(block, new ModelFile.UncheckedModelFile(blockTexture(block).withSuffix("_inventory")));
    }

    private void sideBottomTopBlockWithItem(Block block) {
        simpleBlockWithItem(block, models().cubeBottomTop(getName(block), blockTexture(block).withSuffix("_side"), blockTexture(block).withSuffix("_bottom"), blockTexture(block).withSuffix("_top")));
        blockItem(block);
    }

    private void grassBlockWithItem(Block block, Block soil) {
        simpleBlockWithItem(block, models().cubeBottomTop(getName(block), blockTexture(block).withSuffix("_side"), blockTexture(soil), blockTexture(block).withSuffix("_top")));
        blockItem(block);
    }

    private void directionalHandModeledBlockWithItem(Block block) {
        directionalBlock(block, this.models().getExistingFile(blockTexture(block)));
        blockItem(block);
    }

    private void directionalPoweredHandModeledBlockWithItem(Block block) {
        ModelFile.ExistingModelFile defaultModel = this.models().getExistingFile(blockTexture(block));
        ModelFile.ExistingModelFile poweredModel = this.models().getExistingFile(blockTexture(block).withSuffix("_powered"));
        getVariantBuilder(block).forAllStates(state -> {
            Direction direction = state.getValue(BlockStateProperties.FACING);
            boolean powered = state.getValue(BlockStateProperties.POWERED);
            ModelFile model = powered ? poweredModel : defaultModel;
            int rotationX = direction == Direction.DOWN ? 180 : direction == Direction.UP ? 0 : 90;
            int rotationY = switch (direction) {
                case NORTH -> 0;
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> 0;
            };
            return ConfiguredModel.builder()
                    .modelFile(model)
                    .rotationX(rotationX)
                    .rotationY(rotationY)
                    .build();
        });
        blockItem(block);
    }

    private void horizontalActiveHandModeledBlockWithItem(Block block) {
        ModelFile.ExistingModelFile defaultModel = this.models().getExistingFile(blockTexture(block));
        ModelFile.ExistingModelFile activeModel = this.models().getExistingFile(blockTexture(block).withSuffix("_active"));
        getVariantBuilder(block).forAllStates(state -> {
            Direction direction = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            boolean active = state.getValue(BlockStatePropertyInit.ACTIVE);
            ModelFile model = active ? activeModel : defaultModel;
            int rotationY = switch (direction) {
                case NORTH -> 0;
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> 0;
            };
            return ConfiguredModel.builder()
                    .modelFile(model)
                    .rotationY(rotationY)
                    .build();
        });
        blockItem(block);
    }

    private void activeHandModeledBlockWithItem(Block block) {
        ModelFile.ExistingModelFile defaultModel = this.models().getExistingFile(blockTexture(block));
        ModelFile.ExistingModelFile activeModel = this.models().getExistingFile(blockTexture(block).withSuffix("_active"));
        getVariantBuilder(block).forAllStates(state -> {
            boolean active = state.getValue(BlockStatePropertyInit.ACTIVE);
            ModelFile model = active ? activeModel : defaultModel;
            return ConfiguredModel.builder()
                    .modelFile(model)
                    .build();
        });
        blockItem(block);
    }

    private void axisHandModeledBlockWithItem(Block block) {
        ModelFile.ExistingModelFile existingModelFile = this.models().getExistingFile(blockTexture(block));
        axisBlock(block, existingModelFile);
        blockItem(block);
    }

    private void axisHandModeledBlockWithInventoryModelItem(Block block) {
        ModelFile.ExistingModelFile existingModelFile = this.models().getExistingFile(blockTexture(block));
        axisBlock(block, existingModelFile);
        simpleBlockItem(block, new ModelFile.UncheckedModelFile(blockTexture(block).withSuffix("_inventory")));
    }

    private void axisBlockWithItem(Block block, String side, String top) {
        axisBlock(block, models().cubeColumn(getName(block), Magitech.id(side).withPrefix(ModelProvider.BLOCK_FOLDER + "/"), Magitech.id(top).withPrefix(ModelProvider.BLOCK_FOLDER + "/")));
        blockItem(block);
    }

    public void axisBlock(Block block, ModelFile model) {
        getVariantBuilder(block)
                .partialState().with(RotatedPillarBlock.AXIS, Direction.Axis.Y)
                .modelForState().modelFile(model).addModel()
                .partialState().with(RotatedPillarBlock.AXIS, Direction.Axis.Z)
                .modelForState().modelFile(model).rotationX(90).addModel()
                .partialState().with(RotatedPillarBlock.AXIS, Direction.Axis.X)
                .modelForState().modelFile(model).rotationX(90).rotationY(90).addModel();
    }


    private void horizontalHandModeledBlockWithItem(Block block) {
        horizontalBlock(block, this.models().getExistingFile(blockTexture(block)));
        blockItem(block);
    }

    private void logBlockWithItem(Block block) {
        logBlock((RotatedPillarBlock) block);
        blockItem(block);
    }

    private void conductiveLogBlockWithItem(RotatedPillarBlock block) {
        String name = getName(block);
        ResourceLocation sideTexture = blockTexture(block);
        ResourceLocation endTexture = sideTexture.withSuffix("_top");
        ResourceLocation sideGlowmap = sideTexture.withSuffix("_glowmap");
        ResourceLocation endGlowmap = endTexture.withSuffix("_glowmap");

        BlockModelBuilder base = models().withExistingParent(name + "_base", ResourceLocation.withDefaultNamespace("block/cube_column"))
                .texture("side", sideTexture)
                .texture("end", endTexture)
                .texture("particle", sideTexture);
        BlockModelBuilder horizontalBase = models().withExistingParent(name + "_horizontal_base", ResourceLocation.withDefaultNamespace("block/cube_column_horizontal"))
                .texture("side", sideTexture)
                .texture("end", endTexture)
                .texture("particle", sideTexture);

        BlockModelBuilder verticalGlowmap = glowmapCube(name + "_glowmap", sideGlowmap, endGlowmap, sideTexture, false);
        BlockModelBuilder horizontalGlowmap = glowmapCube(name + "_horizontal_glowmap", sideGlowmap, endGlowmap, sideTexture, true);

        BlockModelBuilder verticalModel = models().getBuilder(name)
                .parent(models().getExistingFile(ResourceLocation.withDefaultNamespace("block/block")))
                .texture("particle", sideTexture);
        verticalModel.customLoader(CompositeModelBuilder::begin)
                .child("base", base)
                .child("glowmap", verticalGlowmap);

        BlockModelBuilder horizontalModel = models().getBuilder(name + "_horizontal")
                .parent(models().getExistingFile(ResourceLocation.withDefaultNamespace("block/block")))
                .texture("particle", sideTexture);
        horizontalModel.customLoader(CompositeModelBuilder::begin)
                .child("base", horizontalBase)
                .child("glowmap", horizontalGlowmap);

        axisBlock(block, verticalModel, horizontalModel);
        blockItem(block);
    }

    private BlockModelBuilder glowmapCube(String modelName, ResourceLocation sideGlowmap, ResourceLocation endGlowmap,
                                          ResourceLocation particleTexture, boolean horizontal) {
        BlockModelBuilder model = models().getBuilder(modelName)
                .texture("side", sideGlowmap)
                .texture("end", endGlowmap)
                .texture("particle", particleTexture)
                .renderType("cutout");
        BlockModelBuilder.ElementBuilder element = model.element().from(0, 0, 0).to(16, 16, 16);
        emissiveFace(element, Direction.DOWN, "#end", false);
        emissiveFace(element, Direction.UP, "#end", horizontal);
        emissiveFace(element, Direction.NORTH, "#side", false);
        emissiveFace(element, Direction.EAST, "#side", false);
        emissiveFace(element, Direction.SOUTH, "#side", false);
        emissiveFace(element, Direction.WEST, "#side", false);
        element.end();
        return model;
    }

    private void emissiveFace(BlockModelBuilder.ElementBuilder element, Direction direction, String texture, boolean upsideDown) {
        BlockModelBuilder.ElementBuilder.FaceBuilder face = element.face(direction)
                .texture(texture)
                .cullface(direction)
                .emissivity(15, 15);
        if (upsideDown) {
            face.rotation(FaceRotation.UPSIDE_DOWN);
        }
        face.end();
    }

    private void woodBlockWithItem(Block block) {
        ResourceLocation resourceLocation = blockTexture(block).withPath(path -> path.replace("_wood", "_log"));
        axisBlock((RotatedPillarBlock) block, resourceLocation, resourceLocation);
        blockItem(block);
    }

    private void stairsBlockWithItem(Block block, Block fullTextureBlock) {
        stairsBlock((StairBlock) block, blockTexture(fullTextureBlock));
        blockItem(block);
    }

    private void slabBlockWithItem(Block block, Block fullTextureBlock) {
        slabBlock((SlabBlock) block, blockTexture(fullTextureBlock), blockTexture(fullTextureBlock));
        blockItem(block);
    }

    private void fenceBlockWithItem(Block block, Block fullTextureBlock) {
        fenceBlock((FenceBlock) block, blockTexture(fullTextureBlock));
        simpleBlockItem(block, models().fenceInventory(getName(block) + "_inventory", blockTexture(fullTextureBlock)));
    }

    private void wallBlockWithItem(Block block, Block fullTextureBlock) {
        wallBlock((WallBlock) block, blockTexture(fullTextureBlock));
        simpleBlockItem(block, models().wallInventory(getName(block) + "_inventory", blockTexture(fullTextureBlock)));
    }

    private void fenceGateBlockWithItem(Block block, Block fullTextureBlock) {
        fenceGateBlock((FenceGateBlock) block, blockTexture(fullTextureBlock));
        blockItem(block);
    }

    private void doorBlock(Block block) {
        doorBlockWithRenderType((DoorBlock) block, blockTexture(block).withSuffix("_bottom"), blockTexture(block).withSuffix("_top"), "cutout");
    }

    private void trapdoorBlockWithItem(Block block, boolean orientable) {
        trapdoorBlockWithRenderType((TrapDoorBlock) block, blockTexture(block), orientable, "cutout");
        simpleBlockItem(block, new ModelFile.UncheckedModelFile(blockTexture(block).withSuffix("_bottom")));
    }

    private void pressurePlateBlockWithItem(Block block, Block fullTextureBlock) {
        pressurePlateBlock((PressurePlateBlock) block, blockTexture(fullTextureBlock));
        blockItem(block);
    }

    private void buttonBlockWithItem(Block block, Block fullTextureBlock) {
        buttonBlock((ButtonBlock) block, blockTexture(fullTextureBlock));
        simpleBlockItem(block, models().buttonInventory(getName(block) + "_inventory", blockTexture(fullTextureBlock)));
    }

    private void leavesBlockWithItem(Block block) {
        simpleBlockWithItem(block,
                models().singleTexture(getName(block), ResourceLocation.withDefaultNamespace("block/leaves"),
                        "all", blockTexture(block)));
        blockItem(block);
    }

    private void saplingBlock(Block block) {
        simpleBlock(block,
                models().cross(getName(block), blockTexture(block)).renderType("cutout"));
    }

    private void manaBerryBushBlock(Block block) {
        ModelFile stage0 = models().cross(getName(block) + "_stage0", blockTexture(block).withSuffix("_stage0")).renderType("cutout");
        ModelFile stage1 = models().cross(getName(block) + "_stage1", blockTexture(block).withSuffix("_stage1")).renderType("cutout");
        ModelFile stage2 = models().cross(getName(block) + "_stage2", blockTexture(block).withSuffix("_stage2")).renderType("cutout");
        ModelFile stage3 = models().cross(getName(block) + "_stage3", blockTexture(block).withSuffix("_stage3")).renderType("cutout");

        getVariantBuilder(block)
                .partialState().with(SweetBerryBushBlock.AGE, 0)
                .modelForState().modelFile(stage0).addModel()
                .partialState().with(SweetBerryBushBlock.AGE, 1)
                .modelForState().modelFile(stage1).addModel()
                .partialState().with(SweetBerryBushBlock.AGE, 2)
                .modelForState().modelFile(stage2).addModel()
                .partialState().with(SweetBerryBushBlock.AGE, 3)
                .modelForState().modelFile(stage3).addModel();
    }

    private void crystalClusterBlock(Block block) {
        ModelFile[] stages = new ModelFile[3];
        for (int index = 0; index < stages.length; index++) {
            stages[index] = this.models().getExistingFile(blockTexture(block).withSuffix("_" + index));
        }
        getVariantBuilder(block).forAllStatesExcept(state -> {
            Direction direction = state.getValue(BlockStateProperties.FACING);
            int rotationX = direction == Direction.DOWN ? 180 : direction == Direction.UP ? 0 : 90;
            int rotationY = switch (direction) {
                case NORTH -> 0;
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> 0;
            };
            ConfiguredModel[] models = new ConfiguredModel[stages.length];
            for (int index = 0; index < stages.length; index++) {
                models[index] = ConfiguredModel.builder().modelFile(stages[index]).rotationX(rotationX).rotationY(rotationY).build()[0];
            }
            return models;
        }, BlockStateProperties.WATERLOGGED);
        simpleBlockItem(block, new ModelFile.UncheckedModelFile(blockTexture(block).withSuffix("_0")));
    }

    private void luminousShardBlock(Block block) {
        simpleBlock(block, this.models().getExistingFile(blockTexture(block)));
    }

    private void manaLanternBlock(Block block) {
        ModelFile normal = models().getExistingFile(blockTexture(block));
        ModelFile hanging = models().getExistingFile(blockTexture(block).withSuffix("_hanging"));
        getVariantBuilder(block).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(LanternBlock.HANGING) ? hanging : normal)
                .build(), LanternBlock.WATERLOGGED);
        simpleBlockItem(block, normal);
    }

    private void mistaliaPetalsBlock(Block block) {
        for (int amount = 1; amount <= 4; amount++) {
            ModelFile model = this.models().getExistingFile(blockTexture(block).withSuffix("_" + amount));
            Integer[] amounts = new Integer[5 - amount];
            for (int index = amount; index <= 4; index++) {
                amounts[index - amount] = index;
            }
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                int rotationY = switch (direction) {
                    case NORTH -> 0;
                    case EAST -> 90;
                    case SOUTH -> 180;
                    case WEST -> 270;
                    default -> 0;
                };
                getMultipartBuilder(block).part().modelFile(model).rotationY(rotationY).addModel()
                        .condition(PinkPetalsBlock.FACING, direction)
                        .condition(PinkPetalsBlock.AMOUNT, amounts)
                        .end();
            }
        }
    }

    private void riftSpawnerBlock(Block block) {
        ModelFile item = models().getExistingFile(Magitech.id("block/rift_spawner"));
        ModelFile lower = models().getExistingFile(Magitech.id("block/rift_spawner_botom"));
        ModelFile upper = models().getExistingFile(Magitech.id("block/rift_spawner_top"));
        getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? lower : upper)
                .build());
        simpleBlockItem(block, item);
    }

    private void trapHatchBlock(Block block) {
        ModelFile closed = this.models().getExistingFile(blockTexture(block));
        ModelFile opened = this.models().getExistingFile(blockTexture(block).withSuffix("_open"));
        getVariantBuilder(block).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(TrapHatchBlock.OPENED) ? opened : closed)
                .build(), BlockStateProperties.WATERLOGGED);
        simpleBlockItem(block, new ModelFile.UncheckedModelFile(blockTexture(block)));
    }

    private void fieldEffectMachineBlock(Block block) {
        ModelFile lower = this.models().getExistingFile(blockTexture(block).withSuffix("_bottom"));
        ModelFile upper = this.models().getExistingFile(blockTexture(block).withSuffix("_top"));
        ModelFile lowerLit = this.models().getExistingFile(blockTexture(block).withSuffix("_bottom_lit"));
        ModelFile upperLit = this.models().getExistingFile(blockTexture(block).withSuffix("_top_lit"));
        getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF).name().equals("LOWER")
                        ? (state.getValue(BlockStateProperties.LIT) ? lowerLit : lower)
                        : (state.getValue(BlockStateProperties.LIT) ? upperLit : upper))
                .rotationY(Math.floorMod((int) state.getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot() + 180, 360))
                .build());
        blockItem(block);
    }

    private void thermalManaFurnaceBlock(Block block) {
        ModelFile lower = this.models().getExistingFile(blockTexture(block).withSuffix("_bottom"));
        ModelFile middle = this.models().getExistingFile(blockTexture(block).withSuffix("_middle"));
        ModelFile upper = this.models().getExistingFile(blockTexture(block).withSuffix("_top"));
        ModelFile lowerLit = this.models().getExistingFile(blockTexture(block).withSuffix("_bottom_lit"));
        ModelFile middleLit = this.models().getExistingFile(blockTexture(block).withSuffix("_middle_lit"));
        ModelFile upperLit = this.models().getExistingFile(blockTexture(block).withSuffix("_top_lit"));
        getVariantBuilder(block).forAllStates(state -> {
            ThermalManaFurnaceBlock.Part part = state.getValue(ThermalManaFurnaceBlock.PART);
            boolean lit = state.getValue(ThermalManaFurnaceBlock.LIT);
            ModelFile model = switch (part) {
                case LOWER -> lit ? lowerLit : lower;
                case MIDDLE -> lit ? middleLit : middle;
                case UPPER -> lit ? upperLit : upper;
            };
            return ConfiguredModel.builder()
                    .modelFile(model)
                    .rotationY(Math.floorMod((int) state.getValue(ThermalManaFurnaceBlock.FACING).toYRot() + 180, 360))
                    .build();
        });
        blockItem(block);
    }

    private void signBlock(Block sign, Block wallSign, Block fullTextureBlock) {
        signBlock((StandingSignBlock) sign, (WallSignBlock) wallSign, blockTexture(fullTextureBlock));
    }

    private void hangingSignBlock(Block sign, Block wallSign, Block fullTextureBlock) {
        hangingSignBlock((CeilingHangingSignBlock) sign, (WallHangingSignBlock) wallSign, blockTexture(fullTextureBlock));
    }

    private void blockWithItem(Block block) {
        simpleBlockWithItem(block, cubeAll(block));
    }

    private void glassBlockWithItem(Block block) {
        ModelFile.ExistingModelFile glassParent = this.models().getExistingFile(ResourceLocation.withDefaultNamespace("block/glass"));
        simpleBlockWithItem(block, models().getBuilder(getName(block))
                .parent(glassParent)
                .texture("all", blockTexture(block))
                .renderType("translucent"));
    }
}
