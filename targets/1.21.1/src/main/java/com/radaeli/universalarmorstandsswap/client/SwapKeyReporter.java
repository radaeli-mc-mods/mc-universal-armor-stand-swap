package com.radaeli.universalarmorstandsswap.client;

import com.radaeli.universalarmorstandsswap.SwapAction;
import com.radaeli.universalarmorstandsswap.network.SwapKeysPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

import java.util.function.Consumer;

/**
 * Tells the server which swap keys are held, every time that changes (and once on joining a world). Each loader calls
 * {@link #tick} at the start of the client tick, before the clicks of that tick are handled, with its own way of sending.
 */
public final class SwapKeyReporter {
    private static LocalPlayer lastPlayer;
    private static boolean lastEquipment;
    private static boolean lastCurios;

    private SwapKeyReporter() {
    }

    public static void tick(Minecraft minecraft, Consumer<SwapKeysPayload> sender) {
        LocalPlayer player = minecraft.player;
        if (player == null) {
            lastPlayer = null;
            return;
        }
        boolean equipment = SwapKeyMappings.isHeld(SwapAction.EQUIPMENT);
        boolean curios = SwapKeyMappings.isHeld(SwapAction.CURIOS);
        if (player != lastPlayer || equipment != lastEquipment || curios != lastCurios) {
            lastPlayer = player;
            lastEquipment = equipment;
            lastCurios = curios;
            sender.accept(new SwapKeysPayload(equipment, curios));
        }
    }
}
