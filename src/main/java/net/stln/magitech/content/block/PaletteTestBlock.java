package net.stln.magitech.content.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.stln.magitech.content.block.block_entity.PaletteTestBlockEntity;
import net.stln.magitech.content.block.debug.PaletteTestTextures;
import org.jetbrains.annotations.Nullable;

public class PaletteTestBlock extends BaseEntityBlock {
    private static final MapCodec<PaletteTestBlock> CODEC = simpleCodec(PaletteTestBlock::new);

    public PaletteTestBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PaletteTestBlockEntity(pos, state);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof PaletteTestBlockEntity entity) {
            // Capture the current selection once, without altering older blocks.
            // 設置時の選択を一度だけ記録し、既存ブロックには影響させない。
            entity.setTexture(PaletteTestTextures.forPlacement(placer instanceof Player player ? player : null));
        }
    }
}
