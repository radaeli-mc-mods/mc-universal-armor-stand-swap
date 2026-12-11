package com.radaeli.amor_advanced_stands_shift_swap.neoforge;

import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** NeoForge mod entry point. */
@Mod(AmorAdvancedStandsShiftSwapMod.MOD_ID)
public final class AmorAdvancedStandsShiftSwapMod {
    public static final String MOD_ID = "amor_advanced_stands_shift_swap";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public AmorAdvancedStandsShiftSwapMod() {
        LOGGER.info("{} initialized on NeoForge", MOD_ID);
    }
}
