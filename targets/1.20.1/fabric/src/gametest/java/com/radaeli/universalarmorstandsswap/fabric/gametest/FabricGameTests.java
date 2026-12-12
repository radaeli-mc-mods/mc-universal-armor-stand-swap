package com.radaeli.universalarmorstandsswap.fabric.gametest;

import com.radaeli.universalarmorstandsswap.gametest.ScenarioSuite;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;

import java.util.Collection;

/** Development-only {@code fabric-gametest} entry point. Never shipped in the mod JAR. */
public final class FabricGameTests {
    /** The vanilla suite always; the Advanced Stands suite only when that mod is in the game (testProfile=all). */
    @GameTestGenerator
    public static Collection<TestFunction> scenarios() {
        return ScenarioSuite.create(FabricGameTestPlatform.INSTANCE);
    }
}
