package com.radaeli.universalarmorstandsswap;

import com.radaeli.universalarmorstandsswap.integration.IntegrationRegistry;
import com.radaeli.universalarmorstandsswap.integration.vanilla.VanillaArmorStandIntegration;

import java.util.List;

/**
 * What Minecraft 26.x offers, on any loader: the vanilla armor stand. Advanced Stands and Curios do not exist for these
 * versions, so there is nothing optional to install.
 */
public final class Integrations {
    private Integrations() {
    }

    public static void install(StandPlatform platform, List<IntegrationRegistry.Optional> loaderSpecific) {
        IntegrationRegistry.initialize(platform, new VanillaArmorStandIntegration(), List.copyOf(loaderSpecific));
    }
}
