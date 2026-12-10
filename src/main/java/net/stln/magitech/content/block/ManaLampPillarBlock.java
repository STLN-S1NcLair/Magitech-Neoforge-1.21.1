package net.stln.magitech.content.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.stln.magitech.content.block.block_entity.ManaLampPillarBlockEntity;

public class ManaLampPillarBlock extends RotatedPillarBlock implements EntityBlock {
    public static final MapCodec<RotatedPillarBlock> CODEC = simpleCodec(ManaLampPillarBlock::new);

    public ManaLampPillarBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<RotatedPillarBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ManaLampPillarBlockEntity(pos, state);
    }
}
