package com.radaeli.universalarmorstandsswap.neoforge;

import com.radaeli.universalarmorstandsswap.Integrations;
import com.radaeli.universalarmorstandsswap.integration.IntegrationRegistry;
import com.radaeli.universalarmorstandsswap.integration.curios.CuriosArmorStandIntegration;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import java.util.List;
import org.slf4j.LoggerFactory;

/** NeoForge mod entry point. */
@Mod(UniversalArmorStandsSwapNeoForge.MOD_ID)
public final class UniversalArmorStandsSwapNeoForge {
    public static final String MOD_ID = "universal_armor_stands_swap";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public UniversalArmorStandsSwapNeoForge() {
        Integrations.install(NeoForgePlatform.INSTANCE, List.of(
                // Only called when Curios and Curious Armor Stands are both loaded: the class is never touched otherwise.
                new IntegrationRegistry.Optional(
                        List.of(CuriosArmorStandIntegration.CURIOS_ID, CuriosArmorStandIntegration.CURIOUS_ARMOR_STANDS_ID),
                        CuriosArmorStandIntegration::new)));
        LOGGER.info("{} initialized on NeoForge", MOD_ID);
    }
}
