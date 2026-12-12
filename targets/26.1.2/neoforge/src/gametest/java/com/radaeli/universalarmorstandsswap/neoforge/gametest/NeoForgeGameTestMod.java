package com.radaeli.universalarmorstandsswap.neoforge.gametest;

import com.radaeli.universalarmorstandsswap.gametest.ScenarioSuite;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.Map;
import java.util.function.Consumer;

/** Development-only entry point that registers the GameTests. Never shipped in the mod JAR. */
@Mod(ScenarioSuite.MOD_ID)
public final class NeoForgeGameTestMod {
    private static Map<Identifier, Consumer<GameTestHelper>> tests = Map.of();

    public NeoForgeGameTestMod(IEventBus modBus) {
        modBus.addListener(NeoForgeGameTestMod::registerFunctions);
        modBus.addListener(NeoForgeGameTestMod::registerTests);
    }

    /** The scenarios as test functions, which the test instances below run. */
    private static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, helper -> {
            tests = ScenarioSuite.create(NeoForgeGameTestPlatform.INSTANCE);
            tests.forEach(helper::register);
        });
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(
                Identifier.fromNamespaceAndPath(ScenarioSuite.MOD_ID, "default"), new TestEnvironmentDefinition.AllOf());
        tests.keySet().forEach(id -> event.registerTest(id, new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, id),
                new TestData<>(environment, ScenarioSuite.STRUCTURE, ScenarioSuite.MAX_TICKS, 0, true))));
    }
}
