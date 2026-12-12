package com.radaeli.universalarmorstandsswap;

import com.radaeli.universalarmorstandsswap.integration.IntegrationRegistry;
import com.radaeli.universalarmorstandsswap.integration.advancedstands.AdvancedStandsIntegration;
import com.radaeli.universalarmorstandsswap.integration.vanilla.VanillaArmorStandIntegration;

import java.util.ArrayList;
import java.util.List;

/**
 * What Minecraft 1.21.1 offers, on any loader. Each loader entry point calls {@link #install} once, adding the optional
 * integrations only that loader can have (Curios exists on NeoForge only).
 */
public final class Integrations {
    private Integrations() {
    }

    public static void install(StandPlatform platform, List<IntegrationRegistry.Optional> loaderSpecific) {
        List<IntegrationRegistry.Optional> optional = new ArrayList<>();
        // Only called when Advanced Stands is loaded, so its integration is never touched otherwise.
        optional.add(new IntegrationRegistry.Optional(AdvancedStandsIntegration.MOD_ID,
                () -> new AdvancedStandsIntegration(platform)));
        optional.addAll(loaderSpecific);
        IntegrationRegistry.initialize(platform, new VanillaArmorStandIntegration(), optional);
    }
}
