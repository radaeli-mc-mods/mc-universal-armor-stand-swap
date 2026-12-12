package com.radaeli.universalarmorstandsswap.forge;

import com.radaeli.universalarmorstandsswap.ShiftSwapHandler;
import com.radaeli.universalarmorstandsswap.SwapKeys;
import com.radaeli.universalarmorstandsswap.integration.curios.CuriosArmorStandIntegration;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Shift + right-click on a stand swaps the player's equipment with it. Both sides cancel the click, so the client
 * swings and sends it and the stand's own click never runs; only the server moves items. A click that an earlier
 * handler already cancelled (a claim mod, for instance) never reaches these methods.
 *
 * <p>Curious Armor Stands handles any right-click on an armor stand, sneaking or not, so ours has to run first at the
 * same priority. Forge constructs mods in parallel, so the load order of {@code mods.toml} does not order listeners:
 * instead ours are registered at common setup, after every mod has registered its own, and then Curious Armor Stands'
 * are registered again, behind them. Listeners of other mods keep running before ours.
 */
public final class ShiftSwapEvents {
    private static final String CURIOUS_ARMOR_STANDS_EVENTS = "curiousarmorstands.CuriousArmorStands$Events";
    private static final Logger LOGGER = LoggerFactory.getLogger(UniversalArmorStandsSwapForge.MOD_ID);

    private ShiftSwapEvents() {
    }

    static void register() {
        Class<?> curiousEvents = null;
        if (ModList.get().isLoaded(CuriosArmorStandIntegration.CURIOUS_ARMOR_STANDS_ID)) {
            try {
                curiousEvents = Class.forName(CURIOUS_ARMOR_STANDS_EVENTS);
                MinecraftForge.EVENT_BUS.unregister(curiousEvents);
            } catch (ClassNotFoundException e) {
                LOGGER.warn("Curious Armor Stands changed: its shift-click may run before the swap", e);
            }
        }
        MinecraftForge.EVENT_BUS.register(ShiftSwapEvents.class);
        if (curiousEvents != null) {
            MinecraftForge.EVENT_BUS.register(curiousEvents);
        }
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

    /** The armor stand's click goes through {@code interactAt}, which this event runs before. */
    @SubscribeEvent
    public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (ShiftSwapHandler.onUseEntity(event.getEntity(), event.getHand(), event.getTarget())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }
}
