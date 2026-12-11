package com.radaeli.universalarmorstandsswap;

import com.radaeli.universalarmorstandsswap.integration.IntegrationRegistry;
import com.radaeli.universalarmorstandsswap.integration.advancedstands.AdvancedStandsIntegration;
import com.radaeli.universalarmorstandsswap.integration.vanilla.VanillaArmorStandIntegration;

import java.util.List;

/** What Minecraft 1.21.1 offers, on any loader. Each loader entry point calls {@link #install} once. */
public final class Integrations {
    private Integrations() {
    }

    public static void install(StandPlatform platform) {
        IntegrationRegistry.initialize(platform, new VanillaArmorStandIntegration(), List.of(
                // Only called when Advanced Stands is loaded, so its integration is never touched otherwise.
                new IntegrationRegistry.Optional(AdvancedStandsIntegration.MOD_ID,
                        () -> new AdvancedStandsIntegration(platform))));
    }
}
