package com.radaeli.universalarmorstandsswap.fabric.gametest;

import com.radaeli.universalarmorstandsswap.gametest.ScenarioSuite;
import com.radaeli.universalarmorstandsswap.gametest.VanillaScenarios;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;

import java.util.Arrays;
import java.util.List;

/**
 * Development-only {@code fabric-gametest} entry point. Never shipped in the mod JAR.
 *
 * <p>Fabric finds tests through the {@link GameTest} annotation, so each scenario of the vanilla suite has one method
 * here that runs it. The constructor fails when the two lists differ, so a new scenario cannot be left out by mistake.
 */
public final class FabricGameTests {
    private static final String ENVIRONMENT = "minecraft:default";
    private static final String STRUCTURE = ScenarioSuite.MOD_ID + ":empty";
    private static final int MAX_TICKS = ScenarioSuite.MAX_TICKS;

    public FabricGameTests() {
        ScenarioSuite.install(FabricGameTestPlatform.INSTANCE);
        List<String> wrapped = Arrays.stream(FabricGameTests.class.getDeclaredMethods())
                .filter(method -> method.isAnnotationPresent(GameTest.class)).map(java.lang.reflect.Method::getName).sorted().toList();
        List<String> scenarios = ScenarioSuite.scenarioNames(VanillaScenarios.class);
        if (!wrapped.equals(scenarios)) {
            throw new IllegalStateException("FabricGameTests runs " + wrapped + " but the scenarios are " + scenarios);
        }
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void adventureModePlayersKeepVanillaBehaviour(GameTestHelper helper) {
        VanillaScenarios.adventureModePlayersKeepVanillaBehaviour(helper);
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void armorMovesFromStandToBarePlayer(GameTestHelper helper) {
        VanillaScenarios.armorMovesFromStandToBarePlayer(helper);
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void armorMovesIntoEmptyStand(GameTestHelper helper) {
        VanillaScenarios.armorMovesIntoEmptyStand(helper);
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void curseOfBindingStaysOnThePlayer(GameTestHelper helper) {
        VanillaScenarios.curseOfBindingStaysOnThePlayer(helper);
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void fullInventoryStillSwapsWithoutDrops(GameTestHelper helper) {
        VanillaScenarios.fullInventoryStillSwapsWithoutDrops(helper);
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void fullSetSwapsWithFullSet(GameTestHelper helper) {
        VanillaScenarios.fullSetSwapsWithFullSet(helper);
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void handsStayWithoutArms(GameTestHelper helper) {
        VanillaScenarios.handsStayWithoutArms(helper);
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void handsSwapWhenTheStandShowsArms(GameTestHelper helper) {
        VanillaScenarios.handsSwapWhenTheStandShowsArms(helper);
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void itemsTheStandWouldNotWearStay(GameTestHelper helper) {
        VanillaScenarios.itemsTheStandWouldNotWearStay(helper);
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void lockedSlotsAreNotTouched(GameTestHelper helper) {
        VanillaScenarios.lockedSlotsAreNotTouched(helper);
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void markerStandsAreIgnored(GameTestHelper helper) {
        VanillaScenarios.markerStandsAreIgnored(helper);
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void onlyLoadedIntegrationsAreInstalled(GameTestHelper helper) {
        VanillaScenarios.onlyLoadedIntegrationsAreInstalled(helper);
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void plainClickKeepsVanillaBehaviour(GameTestHelper helper) {
        VanillaScenarios.plainClickKeepsVanillaBehaviour(helper);
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void sneakingWithoutTheKeyHeldDoesNotSwap(GameTestHelper helper) {
        VanillaScenarios.sneakingWithoutTheKeyHeldDoesNotSwap(helper);
    }

    @GameTest(environment = ENVIRONMENT, structure = STRUCTURE, maxTicks = MAX_TICKS)
    public void theEquipmentKeyAloneSwapsWithoutSneaking(GameTestHelper helper) {
        VanillaScenarios.theEquipmentKeyAloneSwapsWithoutSneaking(helper);
    }
}
