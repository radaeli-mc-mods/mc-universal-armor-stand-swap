package com.radaeli.universalarmorstandsswap.neoforge.gametest;

import com.radaeli.universalarmorstandsswap.gametest.CuriosOnlyScenarios;
import com.radaeli.universalarmorstandsswap.gametest.CuriosScenarios;
import com.radaeli.universalarmorstandsswap.gametest.ScenarioSuite;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Development-only entry point that registers the GameTests. Never shipped in the mod JAR. */
@Mod(ScenarioSuite.MOD_ID)
public final class NeoForgeGameTestMod {
    public NeoForgeGameTestMod(IEventBus modBus) {
        modBus.addListener(NeoForgeGameTestMod::registerTests);
        if (isLoaded("curios")) {
            CuriosTestItems.register(modBus);
        }
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        event.register(NeoForgeGameTestMod.class);
    }

    /**
     * The vanilla suite always; the Advanced Stands suite only when that mod is in the game, and the Curios suites by
     * which of Curios and Curious Armor Stands are (testProfile).
     */
    @GameTestGenerator
    public static Collection<TestFunction> scenarios() {
        List<Class<?>> scenarios = new ArrayList<>();
        if (isLoaded("curios")) {
            scenarios.add(isLoaded("curious_armor_stands") ? CuriosScenarios.class : CuriosOnlyScenarios.class);
        }
        return ScenarioSuite.create(NeoForgeGameTestPlatform.INSTANCE, scenarios);
    }

    private static boolean isLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }
}
