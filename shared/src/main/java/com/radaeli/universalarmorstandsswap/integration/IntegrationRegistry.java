package com.radaeli.universalarmorstandsswap.integration;

import com.radaeli.universalarmorstandsswap.StandPlatform;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * The integrations active in this game. The vanilla armor stand is always there; each optional mod's integration is
 * only created when that mod is loaded, and its classes are only touched after that check.
 *
 * <p>The loader calls {@link #initialize} once at startup; the list itself is built on first use, after every mod has
 * been discovered.
 */
public final class IntegrationRegistry {
    /** An integration that exists only while every mod in {@code modIds} is loaded. */
    public record Optional(List<String> modIds, Supplier<StandIntegration> factory) {
        public Optional {
            modIds = List.copyOf(modIds);
        }

        public Optional(String modId, Supplier<StandIntegration> factory) {
            this(List.of(modId), factory);
        }
    }

    private static volatile Holder holder;

    private IntegrationRegistry() {
    }

    /** Declares what this target offers. A second call replaces the first (used by tests). */
    public static void initialize(StandPlatform platform, StandIntegration always, List<Optional> optional) {
        holder = new Holder(platform, always, List.copyOf(optional));
    }

    /** The active integrations, in click-matching order: vanilla first. */
    public static List<StandIntegration> installed() {
        Holder current = holder;
        if (current == null) {
            throw new IllegalStateException("IntegrationRegistry.initialize was not called");
        }
        return current.installed();
    }

    private static final class Holder {
        private final StandPlatform platform;
        private final StandIntegration always;
        private final List<Optional> optional;
        private volatile List<StandIntegration> installed;

        private Holder(StandPlatform platform, StandIntegration always, List<Optional> optional) {
            this.platform = platform;
            this.always = always;
            this.optional = optional;
        }

        private List<StandIntegration> installed() {
            List<StandIntegration> list = installed;
            if (list == null) {
                synchronized (this) {
                    list = installed;
                    if (list == null) {
                        List<StandIntegration> built = new ArrayList<>();
                        built.add(always);
                        for (Optional entry : optional) {
                            if (entry.modIds().stream().allMatch(platform::isModLoaded)) {
                                built.add(entry.factory().get());
                            }
                        }
                        installed = list = List.copyOf(built);
                    }
                }
            }
            return list;
        }
    }
}
