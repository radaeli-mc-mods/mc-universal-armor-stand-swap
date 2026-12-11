package com.radaeli.amor_advanced_stands_shift_swap.neoforge.integration;

import com.radaeli.amor_advanced_stands_shift_swap.neoforge.integration.advancedstands.AdvancedStandsIntegration;
import com.radaeli.amor_advanced_stands_shift_swap.neoforge.integration.vanilla.VanillaArmorStandIntegration;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * The integrations active in this game. The vanilla armor stand is always there; each optional mod's integration is
 * only created when that mod is loaded, and its classes are only touched after that check.
 */
public final class IntegrationRegistry {
    private IntegrationRegistry() {
    }

    /** Built on first use, after every mod has been discovered. */
    public static List<StandIntegration> installed() {
        return Holder.INSTALLED;
    }

    private static final class Holder {
        private static final List<StandIntegration> INSTALLED = build();
    }

    private static List<StandIntegration> build() {
        List<StandIntegration> integrations = new ArrayList<>();
        integrations.add(new VanillaArmorStandIntegration());
        addIfLoaded(integrations, AdvancedStandsIntegration.MOD_ID, () -> AdvancedStandsIntegration::new);
        return List.copyOf(integrations);
    }

    /** The double supplier keeps the integration class unloaded unless the mod is present. */
    private static void addIfLoaded(List<StandIntegration> integrations, String modId,
                                    Supplier<Supplier<StandIntegration>> factory) {
        if (ModList.get().isLoaded(modId)) {
            integrations.add(factory.get().get());
        }
    }
}
