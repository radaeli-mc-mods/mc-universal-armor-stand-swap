package com.radaeli.amor_advanced_stands_shift_swap.gametest;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** Development-only entry point that registers the GameTests. Never shipped in the mod JAR. */
@Mod(ShiftSwapGameTestMod.MOD_ID)
public final class ShiftSwapGameTestMod {
    public static final String MOD_ID = "amor_advanced_stands_shift_swap_gametest";

    public ShiftSwapGameTestMod(IEventBus modBus) {
        modBus.addListener((RegisterGameTestsEvent event) -> event.register(ShiftSwapTests.class));
    }
}
