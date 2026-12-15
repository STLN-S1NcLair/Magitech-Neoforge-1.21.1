package net.stln.magitech.datagen;

import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import net.stln.magitech.content.block.BlockInit;
import net.stln.magitech.content.block.ChillerBlock;
import net.stln.magitech.content.block.HeatBurnerBlock;
import net.stln.magitech.content.block.RiftSpawnerBlock;
import net.stln.magitech.content.block.ThermalManaFurnaceBlock;
import net.stln.magitech.content.item.ItemInit;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class ModBlockLootProvider extends BlockLootSubProvider {
    protected ModBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(BlockInit.ENGINEERING_WORKBENCH.get());
        dropSelf(BlockInit.ASSEMBLY_WORKBENCH.get());
        dropSelf(BlockInit.REPAIRING_WORKBENCH.get());
        dropSelf(BlockInit.UPGRADE_WORKBENCH.get());
        dropSelf(BlockInit.TOOL_HANGER.get());
        dropSelf(BlockInit.ZARDIUS_CRUCIBLE.get());
        dropSelf(BlockInit.PEDESTAL_PYLON.get());
        dropSelf(BlockInit.INFUSER.get());
        dropSelf(BlockInit.ENVIROMETER.get());
        dropSelf(BlockInit.MANA_NODE.get());
        dropSelf(BlockInit.MANA_RELAY.get());
        dropSelf(BlockInit.MANA_VESSEL.get());
        dropSelf(BlockInit.MANA_STRANDER.get());
        dropSelf(BlockInit.MANA_RECEIVER.get());
        dropSelf(BlockInit.SHOCK_BLASTER.get());
        dropSelf(BlockInit.MANA_COLLECTOR.get());
        dropSelf(BlockInit.ENTANGLER.get());
        dropSelf(BlockInit.DETANGLER.get());
        dropSelf(BlockInit.ITEM_COLLECTOR.get());
        dropSelf(BlockInit.CRUSHER.get());
        dropSelf(BlockInit.COMPRESSOR.get());
        dropSelf(BlockInit.MANA_JUNCTION.get());
        dropSelf(BlockInit.INFUSION_ALTAR.get());
        dropSelf(BlockInit.ENHANCED_MANA_NODE.get());
        dropSelf(BlockInit.ENHANCED_MANA_RELAY.get());
        dropSelf(BlockInit.ENHANCED_MANA_VESSEL.get());
        dropSelf(BlockInit.MANA_PUMP.get());
        add(BlockInit.CHILLER.get(), block -> LootTable.lootTable().withPool(
                LootPool.lootPool()
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(ChillerBlock.HALF, DoubleBlockHalf.LOWER)))
                        .add(LootItem.lootTableItem(block.asItem()))
        ));
        add(BlockInit.HEAT_BURNER.get(), block -> LootTable.lootTable().withPool(
                LootPool.lootPool()
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(HeatBurnerBlock.HALF, DoubleBlockHalf.LOWER)))
                        .add(LootItem.lootTableItem(block.asItem()))
        ));
        add(BlockInit.THERMAL_MANA_FURNACE.get(), block -> LootTable.lootTable().withPool(
                LootPool.lootPool()
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(ThermalManaFurnaceBlock.PART, ThermalManaFurnaceBlock.Part.LOWER)))
                        .add(LootItem.lootTableItem(block.asItem()))
        ));
//        dropSelf(BlockInit.CREATIVE_MANA_SOURCE.get());
//        dropSelf(BlockInit.CREATIVE_MANA_SINK.get());
        add(BlockInit.RIFT_SPAWNER.get(), block -> LootTable.lootTable().withPool(
                LootPool.lootPool()
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(RiftSpawnerBlock.HALF, DoubleBlockHalf.LOWER)))
                        .add(LootItem.lootTableItem(block.asItem()))
        ));
        dropSelf(BlockInit.TRAP_HATCH.get());
        add(BlockInit.FLUORITE_ORE.get(),
                block -> createOreDrop(BlockInit.FLUORITE_ORE.get(), ItemInit.FLUORITE.get()));
        add(BlockInit.DEEPSLATE_FLUORITE_ORE.get(),
                block -> createOreDrop(BlockInit.DEEPSLATE_FLUORITE_ORE.get(), ItemInit.FLUORITE.get()));
        add(BlockInit.TOURMALINE_ORE.get(),
                block -> createOreDrop(BlockInit.TOURMALINE_ORE.get(), ItemInit.TOURMALINE.get()));
        add(BlockInit.DEEPSLATE_TOURMALINE_ORE.get(),
                block -> createOreDrop(BlockInit.DEEPSLATE_TOURMALINE_ORE.get(), ItemInit.TOURMALINE.get()));
        add(BlockInit.ZINC_ORE.get(),
                block -> createOreDrop(BlockInit.ZINC_ORE.get(), ItemInit.RAW_ZINC.get()));
        add(BlockInit.DEEPSLATE_ZINC_ORE.get(),
                block -> createOreDrop(BlockInit.DEEPSLATE_ZINC_ORE.get(), ItemInit.RAW_ZINC.get()));
         dropSelf(BlockInit.RAW_ZINC_BLOCK.get());
         dropSelf(BlockInit.ZINC_BLOCK.get());
         dropSelf(BlockInit.FLUXIUM_BLOCK.get());
         dropSelf(BlockInit.FLUXIUM_ENCLOSURE.get());
        add(BlockInit.FLUORITE_CRYSTAL_CLUSTER.get(),
                block -> createMultipleOreDrops(BlockInit.FLUORITE_CRYSTAL_CLUSTER.get(), ItemInit.FLUORITE.get(), 1, 2));
        add(BlockInit.REDSTONE_CRYSTAL_CLUSTER.get(),
                block -> createMultipleOreDrops(BlockInit.REDSTONE_CRYSTAL_CLUSTER.get(), ItemInit.REDSTONE_CRYSTAL.get(), 1, 2));
        add(BlockInit.SULFUR_CRYSTAL_CLUSTER.get(),
                block -> createMultipleOreDrops(BlockInit.SULFUR_CRYSTAL_CLUSTER.get(), ItemInit.SULFUR.get(), 1, 2));
        dropSelf(BlockInit.SULFUR_BLOCK.get());
        dropSelf(BlockInit.ALCHECRYSITE.get());
        dropSelf(BlockInit.ALCHECRYSITE_STAIRS.get());
        add(BlockInit.ALCHECRYSITE_SLAB.get(),
                block -> createSlabItemTable(BlockInit.ALCHECRYSITE_SLAB.get()));
        dropSelf(BlockInit.ALCHECRYSITE_WALL.get());
        dropSelf(BlockInit.POLISHED_ALCHECRYSITE.get());
        dropSelf(BlockInit.POLISHED_ALCHECRYSITE_STAIRS.get());
        add(BlockInit.POLISHED_ALCHECRYSITE_SLAB.get(),
                block -> createSlabItemTable(BlockInit.POLISHED_ALCHECRYSITE_SLAB.get()));
        dropSelf(BlockInit.POLISHED_ALCHECRYSITE_WALL.get());
        dropSelf(BlockInit.ALCHECRYSITE_BRICKS.get());
        dropSelf(BlockInit.ALCHECRYSITE_BRICK_STAIRS.get());
        add(BlockInit.ALCHECRYSITE_BRICK_SLAB.get(),
                block -> createSlabItemTable(BlockInit.ALCHECRYSITE_BRICK_SLAB.get()));
        dropSelf(BlockInit.ALCHECRYSITE_BRICK_WALL.get());
        dropSelf(BlockInit.ALCHECRYSITE_TILES.get());
        dropSelf(BlockInit.VESPERITE.get());
        dropSelf(BlockInit.VESPERITE_STAIRS.get());
        add(BlockInit.VESPERITE_SLAB.get(),
                block -> createSlabItemTable(BlockInit.VESPERITE_SLAB.get()));
        dropSelf(BlockInit.VESPERITE_WALL.get());
        dropSelf(BlockInit.POLISHED_VESPERITE.get());
        dropSelf(BlockInit.POLISHED_VESPERITE_STAIRS.get());
        add(BlockInit.POLISHED_VESPERITE_SLAB.get(),
                block -> createSlabItemTable(BlockInit.POLISHED_VESPERITE_SLAB.get()));
        dropSelf(BlockInit.POLISHED_VESPERITE_WALL.get());
        dropSelf(BlockInit.VESPERITE_BRICKS.get());
        dropSelf(BlockInit.VESPERITE_BRICK_STAIRS.get());
        add(BlockInit.VESPERITE_BRICK_SLAB.get(),
                block -> createSlabItemTable(BlockInit.VESPERITE_BRICK_SLAB.get()));
        dropSelf(BlockInit.VESPERITE_BRICK_WALL.get());
        dropSelf(BlockInit.CUT_VESPERITE.get());
        dropSelf(BlockInit.CUT_VESPERITE_STAIRS.get());
        add(BlockInit.CUT_VESPERITE_SLAB.get(),
                block -> createSlabItemTable(BlockInit.CUT_VESPERITE_SLAB.get()));
        dropSelf(BlockInit.CUT_VESPERITE_WALL.get());
        dropSelf(BlockInit.FLUORITE_BLOCK.get());
        dropSelf(BlockInit.FLUORITE_BRICKS.get());
        dropSelf(BlockInit.FLUORITE_BRICK_STAIRS.get());
         add(BlockInit.FLUORITE_BRICK_SLAB.get(),
                 block -> createSlabItemTable(BlockInit.FLUORITE_BRICK_SLAB.get()));
         dropSelf(BlockInit.FLUORITE_BRICK_WALL.get());
         dropSelf(BlockInit.TOURMALINE_BLOCK.get());
         dropSelf(BlockInit.TOURMALINE_BRICKS.get());
         dropSelf(BlockInit.TOURMALINE_BRICK_STAIRS.get());
         add(BlockInit.TOURMALINE_BRICK_SLAB.get(),
                 block -> createSlabItemTable(BlockInit.TOURMALINE_BRICK_SLAB.get()));
         dropSelf(BlockInit.TOURMALINE_BRICK_WALL.get());
         dropSelf(BlockInit.MANA_INSULATING_GLASS.get());
        dropSelf(BlockInit.CELIFERN_LOG.get());
        dropSelf(BlockInit.CELIFERN_WOOD.get());
        dropSelf(BlockInit.STRIPPED_CELIFERN_LOG.get());
        dropSelf(BlockInit.STRIPPED_CELIFERN_WOOD.get());
        dropSelf(BlockInit.CELIFERN_PLANKS.get());
        dropSelf(BlockInit.CELIFERN_STAIRS.get());
        add(BlockInit.CELIFERN_SLAB.get(),
                block -> createSlabItemTable(BlockInit.CELIFERN_SLAB.get()));
        dropSelf(BlockInit.CELIFERN_FENCE.get());
        dropSelf(BlockInit.CELIFERN_FENCE_GATE.get());
        add(BlockInit.CELIFERN_DOOR.get(),
                block -> createDoorTable(BlockInit.CELIFERN_DOOR.get()));
        dropSelf(BlockInit.CELIFERN_TRAPDOOR.get());
        dropSelf(BlockInit.CELIFERN_PRESSURE_PLATE.get());
        dropSelf(BlockInit.CELIFERN_BUTTON.get());
        add(BlockInit.CELIFERN_LEAVES.get(),
                block -> this.createLeavesDrops(block, BlockInit.CELIFERN_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(BlockInit.CELIFERN_SAPLING.get());
        dropSelf(BlockInit.CELIFERN_SIGN.get());
        dropSelf(BlockInit.CELIFERN_WALL_SIGN.get());
        dropSelf(BlockInit.CELIFERN_HANGING_SIGN.get());
        dropSelf(BlockInit.CELIFERN_WALL_HANGING_SIGN.get());
        dropSelf(BlockInit.CHARCOAL_BIRCH_LOG.get());
        dropSelf(BlockInit.CHARCOAL_BIRCH_WOOD.get());
        dropSelf(BlockInit.STRIPPED_CHARCOAL_BIRCH_LOG.get());
        dropSelf(BlockInit.STRIPPED_CHARCOAL_BIRCH_WOOD.get());
        dropSelf(BlockInit.CHARCOAL_BIRCH_PLANKS.get());
        dropSelf(BlockInit.CHARCOAL_BIRCH_STAIRS.get());
        add(BlockInit.CHARCOAL_BIRCH_SLAB.get(),
                block -> createSlabItemTable(BlockInit.CHARCOAL_BIRCH_SLAB.get()));
        dropSelf(BlockInit.CHARCOAL_BIRCH_FENCE.get());
        dropSelf(BlockInit.CHARCOAL_BIRCH_FENCE_GATE.get());
        add(BlockInit.CHARCOAL_BIRCH_DOOR.get(),
                block -> createDoorTable(BlockInit.CHARCOAL_BIRCH_DOOR.get()));
        dropSelf(BlockInit.CHARCOAL_BIRCH_TRAPDOOR.get());
        dropSelf(BlockInit.CHARCOAL_BIRCH_PRESSURE_PLATE.get());
        dropSelf(BlockInit.CHARCOAL_BIRCH_BUTTON.get());
        add(BlockInit.CHARCOAL_BIRCH_LEAVES.get(),
                block -> this.createLeavesDrops(block, BlockInit.CHARCOAL_BIRCH_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
        dropSelf(BlockInit.CHARCOAL_BIRCH_SAPLING.get());
        dropSelf(BlockInit.CHARCOAL_BIRCH_SIGN.get());
        dropSelf(BlockInit.CHARCOAL_BIRCH_WALL_SIGN.get());
        dropSelf(BlockInit.CHARCOAL_BIRCH_HANGING_SIGN.get());
        dropSelf(BlockInit.CHARCOAL_BIRCH_WALL_HANGING_SIGN.get());
        dropSelf(BlockInit.MYSTWOOD_LOG.get());
        dropSelf(BlockInit.MYSTWOOD_WOOD.get());
         dropSelf(BlockInit.STRIPPED_MYSTWOOD_LOG.get());
         dropSelf(BlockInit.CONDUCTIVE_STRIPPED_MYSTWOOD_LOG.get());
         dropSelf(BlockInit.STRIPPED_MYSTWOOD_WOOD.get());
         dropSelf(BlockInit.MYSTWOOD_PLANKS.get());
         dropSelf(BlockInit.MYSTWOOD_ENCLOSURE.get());
         dropSelf(BlockInit.MYSTWOOD_STAIRS.get());
        add(BlockInit.MYSTWOOD_SLAB.get(),
                block -> createSlabItemTable(BlockInit.MYSTWOOD_SLAB.get()));
        dropSelf(BlockInit.MYSTWOOD_FENCE.get());
        dropSelf(BlockInit.MYSTWOOD_FENCE_GATE.get());
        add(BlockInit.MYSTWOOD_DOOR.get(),
                block -> createDoorTable(BlockInit.MYSTWOOD_DOOR.get()));
        dropSelf(BlockInit.MYSTWOOD_TRAPDOOR.get());
        dropSelf(BlockInit.MYSTWOOD_PRESSURE_PLATE.get());
        dropSelf(BlockInit.MYSTWOOD_BUTTON.get());
        dropSelf(BlockInit.MYSTWOOD_SIGN.get());
        dropSelf(BlockInit.MYSTWOOD_WALL_SIGN.get());
        dropSelf(BlockInit.MYSTWOOD_HANGING_SIGN.get());
        dropSelf(BlockInit.MYSTWOOD_WALL_HANGING_SIGN.get());
        add(BlockInit.SCORCHED_GRASS_SOIL.get(),
                block -> createSingleItemTableWithSilkTouch(block, BlockInit.SCORCHED_SOIL));
        dropSelf(BlockInit.SCORCHED_SOIL.get());
        dropSelf(BlockInit.MANA_LANTERN.get());
        dropSelf(BlockInit.MANA_LAMP_PILLAR.get());
        dropSelf(BlockInit.MANA_LAMP_PILLAR_BASE.get());
        add(BlockInit.MISTALIA_PETALS.get(),
                block -> createPetalsDrops(BlockInit.MISTALIA_PETALS.get()));
        add(BlockInit.MANA_BERRY_BUSH.get(), block -> createBushDrops(BlockInit.MANA_BERRY_BUSH.get(), ItemInit.MANA_BERRIES.get()));
        add(BlockInit.QUARTZ_PLANT_BUSH.get(), block -> createBushDrops(BlockInit.QUARTZ_PLANT_BUSH.get(), ItemInit.QUARTZ_PLANT.get()));

    }

    protected LootTable.Builder createMultipleOreDrops(Block pBlock, Item item, float minDrops, float maxDrops) {
        HolderLookup.RegistryLookup<Enchantment> registrylookup = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return this.createSilkTouchDispatchTable(pBlock,
                this.applyExplosionDecay(pBlock, LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(minDrops, maxDrops)))
                        .apply(ApplyBonusCount.addOreBonusCount(registrylookup.getOrThrow(Enchantments.FORTUNE)))));
    }

    protected LootTable.Builder createBushDrops(Block block, Item item) {
        HolderLookup.RegistryLookup<Enchantment> registrylookup = this.registries.lookupOrThrow(Registries.ENCHANTMENT);
        return this.applyExplosionDecay(
                block, LootTable.lootTable().withPool(LootPool.lootPool().when(
                                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SweetBerryBushBlock.AGE, 3))
                                ).add(LootItem.lootTableItem(item))
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(2.0F, 3.0F)))
                                .apply(ApplyBonusCount.addUniformBonusCount(registrylookup.getOrThrow(Enchantments.FORTUNE)))
                ).withPool(LootPool.lootPool().when(
                                        LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(SweetBerryBushBlock.AGE, 2))
                                ).add(LootItem.lootTableItem(item))
                                .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))
                                .apply(ApplyBonusCount.addUniformBonusCount(registrylookup.getOrThrow(Enchantments.FORTUNE)))
                )
        );
    }

    @Override
    protected @NotNull Iterable<Block> getKnownBlocks() {
        return BlockInit.BLOCKS.getEntries().stream().map(Holder::value)::iterator;
    }
}
