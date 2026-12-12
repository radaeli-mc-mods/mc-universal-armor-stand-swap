package com.radaeli.universalarmorstandsswap;

import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Which swap keys a player is holding. The keys are the client's: the client tells the server whenever they change, and
 * the server uses the last report when the click arrives. A player the server never heard from (a client without this
 * mod) swaps when sneaking, as the default keys would say. On the client the keys are read directly.
 */
public final class SwapKeys {
    /** What the client's key bindings say right now. Installed by the client entry point, never on a dedicated server. */
    public interface ClientKeys {
        boolean isHeld(SwapAction action);
    }

    private static final Map<UUID, Integer> REPORTED = new ConcurrentHashMap<>();
    private static volatile ClientKeys clientKeys;

    private SwapKeys() {
    }

    public static void installClient(ClientKeys keys) {
        clientKeys = keys;
    }

    /** The server's note of what a player's client reported. */
    public static void report(UUID player, boolean equipment, boolean curios) {
        REPORTED.put(player, (equipment ? SwapAction.EQUIPMENT.bit() : 0) | (curios ? SwapAction.CURIOS.bit() : 0));
    }

    public static void forget(UUID player) {
        REPORTED.remove(player);
    }

    public static boolean isHeld(Player player, SwapAction action) {
        if (player.level().isClientSide()) {
            ClientKeys keys = clientKeys;
            return keys != null ? keys.isHeld(action) : player.isSecondaryUseActive();
        }
        Integer reported = REPORTED.get(player.getUUID());
        return reported != null ? (reported & action.bit()) != 0 : player.isSecondaryUseActive();
    }
}
