package com.radaeli.universalarmorstandsswap.neoforge;

import com.radaeli.universalarmorstandsswap.Integrations;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** NeoForge mod entry point. */
@Mod(UniversalArmorStandsSwapNeoForge.MOD_ID)
public final class UniversalArmorStandsSwapNeoForge {
    public static final String MOD_ID = "universal_armor_stands_swap";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public UniversalArmorStandsSwapNeoForge() {
        Integrations.install(NeoForgePlatform.INSTANCE);
        LOGGER.info("{} initialized on NeoForge", MOD_ID);
    }
}
