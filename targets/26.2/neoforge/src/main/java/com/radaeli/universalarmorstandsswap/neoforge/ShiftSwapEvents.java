package com.radaeli.universalarmorstandsswap.neoforge;

import com.radaeli.universalarmorstandsswap.ShiftSwapHandler;
import com.radaeli.universalarmorstandsswap.SwapKeys;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Shift + right-click on a stand swaps the player's equipment with it. Both sides cancel the click, so the client
 * swings and sends it and the stand's own click never runs; only the server moves items. A click that an earlier
 * handler already cancelled (a claim mod, for instance) never reaches these methods.
 */
@EventBusSubscriber(modid = UniversalArmorStandsSwapNeoForge.MOD_ID)
public final class ShiftSwapEvents {
    private ShiftSwapEvents() {
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        SwapKeys.forget(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (ShiftSwapHandler.onUseBlock(event.getEntity(), event.getHand(), event.getLevel(), event.getPos())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    /** 26.2 merged "interact" and "interact at": this one event carries the hit location the armor stand needs. */
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (ShiftSwapHandler.onUseEntity(event.getEntity(), event.getHand(), event.getTarget())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }
}
