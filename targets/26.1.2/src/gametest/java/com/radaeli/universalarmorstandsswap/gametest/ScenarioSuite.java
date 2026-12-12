package com.radaeli.universalarmorstandsswap.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Turns the scenario classes into game tests, the same way for every loader: each public static
 * {@code (GameTestHelper)} method becomes one test function. From 1.21.5 a test is an instance in a registry that runs a
 * function from another registry, so this class only builds the functions; the loader entry point registers them.
 */
public final class ScenarioSuite {
    /** The mod id of the development-only test mod, also the namespace of the empty 3x3x3 structure. */
    public static final String MOD_ID = "universal_armor_stands_swap_gametest";
    public static final Identifier STRUCTURE = Identifier.fromNamespaceAndPath(MOD_ID, "empty");
    public static final int MAX_TICKS = 100;

    private ScenarioSuite() {
    }

    /** What the scenarios need from the loader. Must be called before any of them runs. */
    public static void install(GameTestPlatform platform) {
        TestSupport.install(platform);
    }

    /** The vanilla scenarios, as test functions by id. */
    public static Map<Identifier, Consumer<GameTestHelper>> create(GameTestPlatform platform) {
        install(platform);
        Map<Identifier, Consumer<GameTestHelper>> tests = new LinkedHashMap<>();
        for (Class<?> scenario : List.<Class<?>>of(VanillaScenarios.class)) {
            for (Method method : scenarioMethods(scenario)) {
                tests.put(Identifier.fromNamespaceAndPath(MOD_ID,
                        scenario.getSimpleName().toLowerCase() + "." + method.getName().toLowerCase()), run(method));
            }
        }
        return tests;
    }

    /** The names of the scenarios of a class, in the order the tests are registered. */
    public static List<String> scenarioNames(Class<?> scenario) {
        List<String> names = new ArrayList<>();
        for (Method method : scenarioMethods(scenario)) {
            names.add(method.getName());
        }
        return names;
    }

    private static List<Method> scenarioMethods(Class<?> scenario) {
        return Arrays.stream(scenario.getDeclaredMethods())
                .filter(ScenarioSuite::isScenario)
                .sorted(Comparator.comparing(Method::getName))
                .toList();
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
