package com.radaeli.universalarmorstandsswap.forge.gametest;

import com.radaeli.universalarmorstandsswap.gametest.CuriosOnlyScenarios;
import com.radaeli.universalarmorstandsswap.gametest.CuriosScenarios;
import com.radaeli.universalarmorstandsswap.gametest.ScenarioSuite;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraftforge.event.RegisterGameTestsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Development-only entry point that registers the GameTests. Never shipped in the mod JAR. */
@Mod(ScenarioSuite.MOD_ID)
public final class ForgeGameTestMod {
    public ForgeGameTestMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(ForgeGameTestMod::registerTests);
        if (isLoaded("curios")) {
            CuriosTestItems.register(modBus);
        }
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        event.register(ForgeGameTestMod.class);
    }

    /**
     * The vanilla suite always; the Advanced Stands one only when that mod is in the game, and the Curios suites by which
     * of Curios and Curious Armor Stands are (testProfile).
     */
    @GameTestGenerator
    public static Collection<TestFunction> scenarios() {
        List<Class<?>> scenarios = new ArrayList<>();
        if (isLoaded("curios")) {
            scenarios.add(isLoaded("curious_armor_stands") ? CuriosScenarios.class : CuriosOnlyScenarios.class);
        }
        return ScenarioSuite.create(ForgeGameTestPlatform.INSTANCE, scenarios);
    }

    private static boolean isLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }
}
