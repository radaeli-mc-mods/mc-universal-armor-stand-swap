package com.radaeli.universalarmorstandsswap.fabric;

import com.radaeli.universalarmorstandsswap.Integrations;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Fabric mod entry point. */
public final class UniversalArmorStandsSwapFabric implements ModInitializer {
    public static final String MOD_ID = "universal_armor_stands_swap";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        Integrations.install(FabricPlatform.INSTANCE);
        ShiftSwapCallbacks.register();
        LOGGER.info("{} initialized on Fabric", MOD_ID);
    }
}
