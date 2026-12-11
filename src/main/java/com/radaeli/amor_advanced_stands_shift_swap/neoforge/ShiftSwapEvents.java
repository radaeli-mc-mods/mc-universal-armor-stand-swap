package com.radaeli.amor_advanced_stands_shift_swap.neoforge;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Shift + right-click on an Advanced Stands stand swaps the player's equipment with it. */
@EventBusSubscriber(modid = AmorAdvancedStandsShiftSwapMod.MOD_ID)
public final class ShiftSwapEvents {
    private ShiftSwapEvents() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (!wantsSwap(player, event.getHand()) || StandKind.of(event.getLevel().getBlockState(event.getPos())) == null) {
            return;
        }
        // Both sides cancel, so the client swings and sends the click; only the server moves items.
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (player instanceof ServerPlayer serverPlayer) {
            StandSwapper.swap(serverPlayer, event.getPos());
        }
    }

    /**
     * Sneaking with the main hand. A block in hand is left alone, so sneak-placing blocks against a stand still works.
     */
    static boolean wantsSwap(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !player.isSecondaryUseActive() || player.isSpectator()) {
            return false;
        }
        ItemStack held = player.getMainHandItem();
        return held.isEmpty() || !(held.getItem() instanceof BlockItem);
    }
}
