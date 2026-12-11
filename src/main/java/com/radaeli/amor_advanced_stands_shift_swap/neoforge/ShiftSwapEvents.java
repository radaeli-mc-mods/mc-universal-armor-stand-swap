package com.radaeli.amor_advanced_stands_shift_swap.neoforge;

import com.radaeli.amor_advanced_stands_shift_swap.neoforge.integration.IntegrationRegistry;
import com.radaeli.amor_advanced_stands_shift_swap.neoforge.integration.StandIntegration;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Shift + right-click on a stand swaps the player's equipment with it. Both sides cancel the click, so the client
 * swings and sends it and the stand's own click never runs; only the server moves items.
 */
@EventBusSubscriber(modid = AmorAdvancedStandsShiftSwapMod.MOD_ID)
public final class ShiftSwapEvents {
    private ShiftSwapEvents() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (!SwapRules.wantsSwap(player, event.getHand())) {
            return;
        }
        BlockState state = event.getLevel().getBlockState(event.getPos());
        for (StandIntegration integration : IntegrationRegistry.installed()) {
            if (integration.handlesBlock(state)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                if (player instanceof ServerPlayer serverPlayer) {
                    integration.swapBlock(serverPlayer, event.getPos());
                }
                return;
            }
        }
    }

    /** The armor stand's click goes through {@code interactAt}, which this event runs before. */
    @SubscribeEvent
    public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        Player player = event.getEntity();
        if (!SwapRules.wantsSwap(player, event.getHand())) {
            return;
        }
        Entity target = event.getTarget();
        for (StandIntegration integration : IntegrationRegistry.installed()) {
            if (integration.handlesEntity(player, target)) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                if (player instanceof ServerPlayer serverPlayer) {
                    integration.swapEntity(serverPlayer, target);
                }
                return;
            }
        }
    }
}
