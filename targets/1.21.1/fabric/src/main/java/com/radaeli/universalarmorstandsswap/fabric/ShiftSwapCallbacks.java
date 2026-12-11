package com.radaeli.universalarmorstandsswap.fabric;

import com.radaeli.universalarmorstandsswap.ShiftSwapHandler;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;

/**
 * Shift + right-click on a stand swaps the player's equipment with it. Both sides return {@code SUCCESS}, so the
 * client swings and sends the click and the stand's own click never runs; only the server moves items.
 *
 * <p>The callbacks run in a phase after the default one, so a click that a claim mod already refused (anything but
 * {@code PASS}) never reaches us.
 */
public final class ShiftSwapCallbacks {
    private static final ResourceLocation LATE =
            ResourceLocation.fromNamespaceAndPath(UniversalArmorStandsSwapFabric.MOD_ID, "swap");

    private ShiftSwapCallbacks() {
    }

    public static void register() {
        UseBlockCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, LATE);
        UseBlockCallback.EVENT.register(LATE, (player, level, hand, hit) ->
                ShiftSwapHandler.onUseBlock(player, hand, level, hit.getBlockPos())
                        ? InteractionResult.SUCCESS : InteractionResult.PASS);

        // The armor stand's click goes through "interact at", the only one that carries a hit result.
        UseEntityCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, LATE);
        UseEntityCallback.EVENT.register(LATE, (player, level, hand, entity, hit) ->
                hit != null && ShiftSwapHandler.onUseEntity(player, hand, entity)
                        ? InteractionResult.SUCCESS : InteractionResult.PASS);
    }
}
