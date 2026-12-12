package com.radaeli.universalarmorstandsswap.neoforge;

import com.radaeli.universalarmorstandsswap.Integrations;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/** NeoForge mod entry point. */
@Mod(UniversalArmorStandsSwapNeoForge.MOD_ID)
public final class UniversalArmorStandsSwapNeoForge {
    public static final String MOD_ID = "universal_armor_stands_swap";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public UniversalArmorStandsSwapNeoForge() {
        // No Curios integration on this version: Curios and Curious Armor Stands do not exist for it.
        Integrations.install(NeoForgePlatform.INSTANCE, List.of());
        LOGGER.info("{} initialized on NeoForge", MOD_ID);
    }
}
