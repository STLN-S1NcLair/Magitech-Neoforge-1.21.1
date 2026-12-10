package net.stln.magitech.content.block.block_entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.stln.magitech.content.block.BlockInit;

public class ManaLampPillarBlockEntity extends BlockEntity {
    public ManaLampPillarBlockEntity(BlockPos pos, BlockState state) {
        super(BlockInit.MANA_LAMP_PILLAR_ENTITY.get(), pos, state);
    }
}
