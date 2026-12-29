package net.stln.magitech.content.block.debug;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.stln.magitech.Magitech;
import net.stln.magitech.content.block.BlockInit;

@EventBusSubscriber(modid = Magitech.MOD_ID)
public final class PaletteTestInteraction {
    private PaletteTestInteraction() {}

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getEntity().isShiftKeyDown()
                || !event.getLevel().getBlockState(event.getPos()).is(BlockInit.PALETTE_TEST.get())) return;
        // Consume the interaction so a held block cannot be placed by the same click.
        // 同じクリックでブロックを設置しないよう、操作をここで消費する。
        if (!event.getLevel().isClientSide && event.getHand() == InteractionHand.MAIN_HAND) {
            PaletteTestTextures.cycle(event.getEntity());
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        event.setCanceled(true);
    }
}
