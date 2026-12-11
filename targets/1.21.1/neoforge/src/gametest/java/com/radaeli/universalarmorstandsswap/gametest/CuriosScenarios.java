package com.radaeli.universalarmorstandsswap.gametest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

import static com.radaeli.universalarmorstandsswap.gametest.CuriosSupport.*;
import static com.radaeli.universalarmorstandsswap.gametest.TestSupport.*;

/**
 * The curios of a vanilla armor stand (Curious Armor Stands: the generic {@code curio} slot type, eight slots, on the
 * cosmetic side). The test player has {@code curio}, {@code ring} and {@code necklace} slots: ring items are valid in
 * {@code ring} only, necklace items in {@code necklace} only, and the generic test curios (diamond, emerald, the charms)
 * in any slot, as with Curios' own {@code curio} tag.
 */
public final class CuriosScenarios {
    private static final String STANDS = "universal_armor_stands_swap_gametest";

    /** A ring and a necklace have no slot of their own on the stand, and still go there. */
    public static void curiosOfEverySlotTypeGoToTheStand(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_all_types");
        ArmorStand stand = stand(helper);
        stacks(player, "ring").setStackInSlot(0, new ItemStack(Items.GOLD_INGOT));
        stacks(player, "necklace").setStackInSlot(0, new ItemStack(Items.AMETHYST_SHARD));
        stacks(player, CURIO).setStackInSlot(0, new ItemStack(Items.DIAMOND));

        check(shiftClick(player, stand) == InteractionResult.SUCCESS, "the shift click was not handled");

        assertStandHolds(stand, Items.GOLD_INGOT, Items.AMETHYST_SHARD, Items.DIAMOND);
        assertEmpty("player ring", stacks(player, "ring"), 0);
        assertEmpty("player necklace", stacks(player, "necklace"), 0);
        assertEmpty("player", stacks(player, CURIO), 0);
        helper.succeed();
    }

    /** What the stand holds goes back to the slot type it belongs to. */
    public static void curiosOnTheStandReturnToTheirOwnSlotTypes(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_back");
        ArmorStand stand = stand(helper);
        openStandSlots(player, stand);
        standStacks(stand, CURIO).setStackInSlot(0, new ItemStack(Items.GOLD_INGOT));
        standStacks(stand, CURIO).setStackInSlot(1, new ItemStack(Items.AMETHYST_SHARD));
        standStacks(stand, CURIO).setStackInSlot(2, new ItemStack(Items.DIAMOND));

        shiftClick(player, stand);

        assertSlot("player ring", stacks(player, "ring"), 0, Items.GOLD_INGOT, 1);
        assertSlot("player necklace", stacks(player, "necklace"), 0, Items.AMETHYST_SHARD, 1);
        assertSlot("player", stacks(player, CURIO), 0, Items.DIAMOND, 1);
        assertStandHolds(stand);
        assertInventoryEmpty(player);
        helper.succeed();
    }

    public static void aFullStandSwapsWithAPlayerWearingSomeCurios(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_full");
        ArmorStand stand = stand(helper);
        openStandSlots(player, stand);
        fill(standStacks(stand, CURIO), Items.EMERALD);
        stacks(player, "ring").setStackInSlot(0, new ItemStack(Items.GOLD_INGOT));
        stacks(player, CURIO).setStackInSlot(0, new ItemStack(Items.DIAMOND));

        shiftClick(player, stand);

        assertStandHolds(stand, Items.GOLD_INGOT, Items.DIAMOND);
        assertFilled("player", stacks(player, CURIO), Items.EMERALD);
        assertEmpty("player ring", stacks(player, "ring"), 0);
        assertInventoryEmpty(player);
        helper.succeed();
    }

    /** The extra slots are given the first time the stand is clicked, and a shift-click must not skip that. */
    public static void aFreshStandGetsAllItsSlotsOnTheFirstShiftClick(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_fresh");
        ArmorStand stand = stand(helper);
        check(type(stand, CURIO).getSlots() < STAND_CURIOS, "the stand already had every slot before any click");
        fill(stacks(player, CURIO), Items.DIAMOND);

        shiftClick(player, stand);

        check(type(stand, CURIO).getSlots() == STAND_CURIOS, "the stand has " + type(stand, CURIO).getSlots() + " slots");
        assertFilled("stand", standStacks(stand, CURIO), Items.DIAMOND);
        for (int i = 0; i < STAND_CURIOS; i++) {
            assertEmpty("player", stacks(player, CURIO), i);
        }
        helper.succeed();
    }

    /** Eight slots on the stand, ten curios on the player: two stay with the player. */
    public static void aStandWithAllItsSlotsTakenLeavesTheRestWithThePlayer(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_capacity");
        ArmorStand stand = stand(helper);
        fill(stacks(player, CURIO), Items.DIAMOND);
        stacks(player, "ring").setStackInSlot(0, new ItemStack(Items.GOLD_INGOT));
        stacks(player, "necklace").setStackInSlot(0, new ItemStack(Items.AMETHYST_SHARD));

        shiftClick(player, stand);

        int onStand = standItems(stand).size();
        check(onStand == STAND_CURIOS, onStand + " curios on the stand, expected " + STAND_CURIOS);
        int left = 0;
        for (String type : new String[]{CURIO, "ring", "necklace"}) {
            for (int i = 0; i < stacks(player, type).getSlots(); i++) {
                left += stacks(player, type).getStackInSlot(i).isEmpty() ? 0 : 1;
            }
        }
        check(left == 2, left + " curios left on the player, expected 2");
        helper.succeed();
    }

    /** A curio that fits no free slot of the player is not lost: it goes to the inventory. */
    public static void aCurioWithNoFreeSlotGoesToTheInventory(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_noslot");
        ArmorStand stand = stand(helper);
        openStandSlots(player, stand);
        Item locked = item("locked_charm");
        stacks(player, "ring").setStackInSlot(0, new ItemStack(locked)); // cannot come off, so the ring slot stays taken
        standStacks(stand, CURIO).setStackInSlot(0, new ItemStack(Items.GOLD_INGOT)); // a ring: its only slot is taken

        shiftClick(player, stand);

        assertSlot("player ring", stacks(player, "ring"), 0, locked, 1);
        assertInventoryHolds(player, Items.GOLD_INGOT);
        assertStandHolds(stand);
        helper.succeed();
    }

    public static void aCurioThatCannotBeUnequippedStaysOnThePlayer(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_locked");
        ArmorStand stand = stand(helper);
        Item locked = item("locked_charm");
        stacks(player, CURIO).setStackInSlot(0, new ItemStack(locked));
        stacks(player, CURIO).setStackInSlot(1, new ItemStack(Items.DIAMOND));

        shiftClick(player, stand);

        assertSlot("player", stacks(player, CURIO), 0, locked, 1);
        assertEmpty("player", stacks(player, CURIO), 1);
        assertStandHolds(stand, Items.DIAMOND);
        helper.succeed();
    }

    public static void aCurioThatCannotBeUnequippedStaysOnTheStand(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_standlocked");
        ArmorStand stand = stand(helper);
        openStandSlots(player, stand);
        Item locked = item("locked_charm");
        standStacks(stand, CURIO).setStackInSlot(0, new ItemStack(locked));
        standStacks(stand, CURIO).setStackInSlot(1, new ItemStack(Items.EMERALD));
        stacks(player, CURIO).setStackInSlot(0, new ItemStack(Items.DIAMOND));

        shiftClick(player, stand);

        assertSlot("stand", standStacks(stand, CURIO), 0, locked, 1);
        assertStandHolds(stand, locked, Items.DIAMOND);
        assertSlot("player", stacks(player, CURIO), 0, Items.EMERALD, 1);
        helper.succeed();
    }

    /** A curio that refuses {@code canEquip} stays on the player, and comes to the inventory from the stand. */
    public static void aCurioThatCannotBeEquippedIsNeverPutOn(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_picky");
        ArmorStand stand = stand(helper);
        openStandSlots(player, stand);
        Item picky = item("picky_charm");
        standStacks(stand, CURIO).setStackInSlot(0, new ItemStack(picky)); // cannot go on the player
        stacks(player, CURIO).setStackInSlot(2, new ItemStack(picky)); // cannot go on the stand
        stacks(player, CURIO).setStackInSlot(1, new ItemStack(Items.DIAMOND));

        shiftClick(player, stand);

        assertSlot("player", stacks(player, CURIO), 2, picky, 1);
        assertStandHolds(stand, Items.DIAMOND);
        assertInventoryHolds(player, picky);
        assertEmpty("player", stacks(player, CURIO), 0);
        helper.succeed();
    }

    public static void curseOfBindingKeepsTheCurioOnThePlayer(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_binding");
        ArmorStand stand = stand(helper);
        openStandSlots(player, stand);
        ItemStack cursed = new ItemStack(Items.IRON_HELMET);
        cursed.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.BINDING_CURSE), 1);
        stacks(player, CURIO).setStackInSlot(0, cursed);
        stacks(player, CURIO).setStackInSlot(1, new ItemStack(Items.DIAMOND));
        standStacks(stand, CURIO).setStackInSlot(0, new ItemStack(Items.EMERALD));

        shiftClick(player, stand);

        check(stacks(player, CURIO).getStackInSlot(0) == cursed, "the cursed curio left the player");
        assertStandHolds(stand, Items.DIAMOND);
        assertSlot("player", stacks(player, CURIO), 1, Items.EMERALD, 1);
        helper.succeed();
    }

    /** Doing it twice puts everything back where it started. */
    public static void swappingTwiceRestoresEverything(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_twice");
        ArmorStand stand = stand(helper);
        openStandSlots(player, stand);
        stacks(player, "ring").setStackInSlot(0, new ItemStack(Items.GOLD_INGOT));
        stacks(player, "necklace").setStackInSlot(0, new ItemStack(Items.AMETHYST_SHARD));
        standStacks(stand, CURIO).setStackInSlot(5, new ItemStack(Items.EMERALD));

        shiftClick(player, stand);
        assertStandHolds(stand, Items.GOLD_INGOT, Items.AMETHYST_SHARD);
        shiftClick(player, stand);

        assertSlot("player ring", stacks(player, "ring"), 0, Items.GOLD_INGOT, 1);
        assertSlot("player necklace", stacks(player, "necklace"), 0, Items.AMETHYST_SHARD, 1);
        assertStandHolds(stand, Items.EMERALD);
        assertInventoryEmpty(player);
        helper.succeed();
    }

    public static void armorHandsAndCuriosSwapInOneClick(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_combined");
        ArmorStand stand = stand(helper);
        openStandSlots(player, stand);
        stand.setShowArms(true);
        stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
        stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
        standStacks(stand, CURIO).setStackInSlot(4, new ItemStack(Items.EMERALD));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
        stacks(player, "ring").setStackInSlot(0, new ItemStack(Items.GOLD_INGOT));

        check(shiftClick(player, stand) == InteractionResult.SUCCESS, "the shift click was not handled");

        assertWearing(player, Items.DIAMOND_HELMET, Items.AIR, Items.AIR, Items.AIR);
        check(stand.getItemBySlot(EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE), "the chestplate did not reach the stand");
        check(player.getMainHandItem().is(Items.IRON_AXE), "the main hand was not swapped");
        check(stand.getItemBySlot(EquipmentSlot.MAINHAND).is(Items.DIAMOND_SWORD), "the sword did not reach the stand");
        assertSlot("player", stacks(player, CURIO), 0, Items.EMERALD, 1);
        assertStandHolds(stand, Items.GOLD_INGOT);
        helper.succeed();
    }

    /** The curios key alone swaps the curios and leaves the armor, and no sneaking is needed. */
    public static void theCuriosKeyAloneSwapsOnlyTheCurios(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_key_curios");
        ArmorStand stand = stand(helper);
        openStandSlots(player, stand);
        stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        standStacks(stand, CURIO).setStackInSlot(0, new ItemStack(Items.EMERALD));
        stacks(player, "ring").setStackInSlot(0, new ItemStack(Items.GOLD_INGOT));
        holding(player, false, true);

        check(click(player, stand, false) == InteractionResult.SUCCESS, "the click with the curios key held was not handled");

        assertWearing(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        check(stand.getItemBySlot(EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET), "the armor was swapped with only the curios key held");
        assertSlot("player", stacks(player, CURIO), 0, Items.EMERALD, 1);
        assertStandHolds(stand, Items.GOLD_INGOT);
        helper.succeed();
    }

    /** The equipment key alone swaps the armor and leaves every curio where it is. */
    public static void theEquipmentKeyAloneLeavesTheCurios(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_key_equipment");
        ArmorStand stand = stand(helper);
        openStandSlots(player, stand);
        stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        standStacks(stand, CURIO).setStackInSlot(0, new ItemStack(Items.EMERALD));
        stacks(player, "ring").setStackInSlot(0, new ItemStack(Items.GOLD_INGOT));
        holding(player, true, false);

        check(click(player, stand, false) == InteractionResult.SUCCESS, "the click with the equipment key held was not handled");

        assertWearing(player, Items.DIAMOND_HELMET, Items.AIR, Items.AIR, Items.AIR);
        assertSlot("stand", standStacks(stand, CURIO), 0, Items.EMERALD, 1);
        assertSlot("player ring", stacks(player, "ring"), 0, Items.GOLD_INGOT, 1);
        helper.succeed();
    }

    /** Both keys held (the default, both on shift) swap both in one click. */
    public static void bothKeysSwapBothInOneClick(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_key_both");
        ArmorStand stand = stand(helper);
        openStandSlots(player, stand);
        stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
        standStacks(stand, CURIO).setStackInSlot(0, new ItemStack(Items.EMERALD));
        stacks(player, "ring").setStackInSlot(0, new ItemStack(Items.GOLD_INGOT));
        holding(player, true, true);

        click(player, stand, false);

        assertWearing(player, Items.DIAMOND_HELMET, Items.AIR, Items.AIR, Items.AIR);
        assertSlot("player", stacks(player, CURIO), 0, Items.EMERALD, 1);
        assertStandHolds(stand, Items.GOLD_INGOT);
        helper.succeed();
    }

    /** Without sneaking the click stays Curious Armor Stands': a held curio goes into the stand. */
    public static void aPlainClickStillEquipsTheHeldCurio(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_plain");
        ArmorStand stand = stand(helper);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND));

        click(player, stand, false);

        check(standStacks(stand, CURIO).getStackInSlot(0).is(Items.DIAMOND), "the held curio did not go into the stand");
        check(player.getMainHandItem().isEmpty(), "the held curio was not used up");
        helper.succeed();
    }

    /** Curious Armor Stands would equip the held curio on any right-click; a shift-click must not reach it. */
    public static void aShiftClickIsNotAlsoHandledByCuriousArmorStands(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "c_stolen");
        ArmorStand stand = stand(helper);
        openStandSlots(player, stand);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND));

        shiftClick(player, stand);

        check(player.getMainHandItem().is(Items.DIAMOND) && player.getMainHandItem().getCount() == 1,
                "the held curio was taken: Curious Armor Stands handled the shift-click as well");
        assertStandHolds(stand);
        helper.succeed();
    }

    private static Item item(String path) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(STANDS, path));
    }
}
