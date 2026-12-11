package com.radaeli.universalarmorstandsswap.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * Turns the scenario classes into game tests, the same way for every loader: each public static
 * {@code (GameTestHelper)} method becomes one test. The loader's entry point only has to hand the result to its own
 * registry (a {@code @GameTestGenerator} method).
 *
 * <p>The Advanced Stands scenarios are only added when that mod is loaded, which is what the test profiles do; the
 * loader adds its own (Curios) the same way.
 */
public final class ScenarioSuite {
    /** The mod id of the development-only test mod, also the namespace of the empty 3x3x3 structure. */
    public static final String MOD_ID = "universal_armor_stands_swap_gametest";
    private static final String STRUCTURE = MOD_ID + ":empty";
    private static final String BATCH = "defaultBatch";
    private static final int MAX_TICKS = 100;

    private ScenarioSuite() {
    }

    public static Collection<TestFunction> create(GameTestPlatform platform) {
        return create(platform, List.of());
    }

    /** {@code loaderScenarios} are the scenario classes only this loader can run (the Curios ones, on NeoForge). */
    public static Collection<TestFunction> create(GameTestPlatform platform, List<Class<?>> loaderScenarios) {
        TestSupport.install(platform);
        List<Class<?>> scenarios = new ArrayList<>();
        scenarios.add(VanillaScenarios.class);
        if (platform.isModLoaded("advancedstands")) {
            scenarios.add(AdvancedStandsScenarios.class);
        }
        scenarios.addAll(loaderScenarios);
        List<TestFunction> tests = new ArrayList<>();
        for (Class<?> scenario : scenarios) {
            Arrays.stream(scenario.getDeclaredMethods())
                    .filter(ScenarioSuite::isScenario)
                    .sorted(Comparator.comparing(Method::getName))
                    .forEach(method -> tests.add(new TestFunction(BATCH,
                            scenario.getSimpleName().toLowerCase() + "." + method.getName().toLowerCase(),
                            STRUCTURE, MAX_TICKS, 0L, true, run(method))));
        }
        return tests;
    }

    private static boolean isScenario(Method method) {
        return Modifier.isPublic(method.getModifiers()) && Modifier.isStatic(method.getModifiers())
                && method.getReturnType() == void.class
                && Arrays.equals(method.getParameterTypes(), new Class<?>[]{GameTestHelper.class});
    }

    /** Runs the scenario and rethrows what it threw as it is, so the game test reports the real failure. */
    private static Consumer<GameTestHelper> run(Method method) {
        return helper -> {
            try {
                method.invoke(null, helper);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                if (cause instanceof RuntimeException runtime) {
                    throw runtime;
                }
                if (cause instanceof Error error) {
                    throw error;
                }
                throw new IllegalStateException(cause);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        };
    }
}
