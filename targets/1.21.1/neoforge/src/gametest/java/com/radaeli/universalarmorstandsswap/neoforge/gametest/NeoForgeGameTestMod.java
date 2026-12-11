package com.radaeli.universalarmorstandsswap.neoforge.gametest;

import com.radaeli.universalarmorstandsswap.gametest.ScenarioSuite;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

import java.util.Collection;

/** Development-only entry point that registers the GameTests. Never shipped in the mod JAR. */
@Mod(ScenarioSuite.MOD_ID)
public final class NeoForgeGameTestMod {
    public NeoForgeGameTestMod(IEventBus modBus) {
        modBus.addListener(NeoForgeGameTestMod::registerTests);
    }

    private static void registerTests(RegisterGameTestsEvent event) {
        event.register(NeoForgeGameTestMod.class);
    }

    /** The vanilla suite always; the Advanced Stands suite only when that mod is in the game (testProfile=all). */
    @GameTestGenerator
    public static Collection<TestFunction> scenarios() {
        return ScenarioSuite.create(NeoForgeGameTestPlatform.INSTANCE);
    }
}
