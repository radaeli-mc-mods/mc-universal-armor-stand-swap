package com.radaeli.universalarmorstandsswap.gametest;

import com.radaeli.universalarmorstandsswap.integration.IntegrationRegistry;
import com.radaeli.universalarmorstandsswap.integration.StandIntegration;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

import static com.radaeli.universalarmorstandsswap.gametest.TestSupport.*;

/**
 * The vanilla armor stand, clicked through the same path the server uses for an "interact at" packet: the loader's
 * entity-click hook first, then {@code ArmorStand#interactAt} if nobody took the click.
 */
public final class VanillaScenarios {
    public static void fullSetSwapsWithFullSet(GameTestHelper helper) {
        ArmorStand stand = stand(helper);
        dress(stand, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
        ServerPlayer player = player(helper, "v_full");
        wear(player, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);

        check(shiftClick(player, stand) == InteractionResult.SUCCESS, "the shift click was not handled");

        assertWearing(player, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
        assertStandWears(stand, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
        assertInventoryEmpty(player);
        helper.succeed();
    }

    public static void armorMovesIntoEmptyStand(GameTestHelper helper) {
        ArmorStand stand = stand(helper);
        ServerPlayer player = player(helper, "v_toEmpty");
        wear(player, Items.IRON_HELMET, Items.AIR, Items.IRON_LEGGINGS, Items.AIR);

        shiftClick(player, stand);

        assertWearing(player, Items.AIR, Items.AIR, Items.AIR, Items.AIR);
        assertStandWears(stand, Items.IRON_HELMET, Items.AIR, Items.IRON_LEGGINGS, Items.AIR);
        helper.succeed();
    }

    public static void armorMovesFromStandToBarePlayer(GameTestHelper helper) {
        ArmorStand stand = stand(helper);
        dress(stand, Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS);
        ServerPlayer player = player(helper, "v_fromStand");

        shiftClick(player, stand);

        assertWearing(player, Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS);
        assertStandWears(stand, Items.AIR, Items.AIR, Items.AIR, Items.AIR);
        assertInventoryEmpty(player);
        helper.succeed();
    }

    public static void handsSwapWhenTheStandShowsArms(GameTestHelper helper) {
        ArmorStand stand = stand(helper);
        stand.setShowArms(true);
        stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
        ServerPlayer player = player(helper, "v_arms");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));

        shiftClick(player, stand);

        check(player.getMainHandItem().is(Items.IRON_AXE), "main hand holds " + player.getMainHandItem());
        check(player.getOffhandItem().isEmpty(), "off hand holds " + player.getOffhandItem());
        check(stand.getItemBySlot(EquipmentSlot.MAINHAND).is(Items.DIAMOND_SWORD), "the stand did not take the sword");
        check(stand.getItemBySlot(EquipmentSlot.OFFHAND).is(Items.SHIELD), "the stand did not take the shield");
        helper.succeed();
    }

    public static void handsStayWithoutArms(GameTestHelper helper) {
        ArmorStand stand = stand(helper);
        dress(stand, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        ServerPlayer player = player(helper, "v_noArms");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SWORD));
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));

        check(shiftClick(player, stand) == InteractionResult.SUCCESS, "the shift click was not handled");

        assertWearing(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        check(player.getMainHandItem().is(Items.DIAMOND_SWORD), "the sword left the player's hand");
        check(player.getOffhandItem().is(Items.SHIELD), "the shield left the player's hand");
        check(stand.getItemBySlot(EquipmentSlot.MAINHAND).isEmpty(), "an armless stand took a hand item");
        helper.succeed();
    }

    public static void lockedSlotsAreNotTouched(GameTestHelper helper) {
        ArmorStand stand = stand(helper);
        dress(stand, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.AIR);
        // Head fully disabled, chestplate cannot be taken out, empty feet cannot receive anything.
        stand.disabledSlots = 1 << EquipmentSlot.HEAD.getFilterBit(0)
                | 1 << (EquipmentSlot.CHEST.getFilterBit(0) + 8)
                | 1 << (EquipmentSlot.FEET.getFilterBit(0) + 16);
        ServerPlayer player = player(helper, "v_locked");
        wear(player, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);

        shiftClick(player, stand);

        assertWearing(player, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.IRON_BOOTS);
        assertStandWears(stand, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.IRON_LEGGINGS, Items.AIR);
        helper.succeed();
    }

    public static void curseOfBindingStaysOnThePlayer(GameTestHelper helper) {
        ArmorStand stand = stand(helper);
        dress(stand, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.AIR, Items.AIR);
        ServerPlayer player = player(helper, "v_binding");
        ItemStack cursed = new ItemStack(Items.IRON_HELMET);
        cursed.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.BINDING_CURSE), 1);
        player.setItemSlot(EquipmentSlot.HEAD, cursed);
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));

        shiftClick(player, stand);

        check(player.getItemBySlot(EquipmentSlot.HEAD) == cursed, "the cursed helmet left the player");
        check(player.getItemBySlot(EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE), "the rest of the set was not swapped");
        assertStandWears(stand, Items.DIAMOND_HELMET, Items.IRON_CHESTPLATE, Items.AIR, Items.AIR);
        helper.succeed();
    }

    public static void itemsTheStandWouldNotWearStay(GameTestHelper helper) {
        ArmorStand stand = stand(helper);
        dress(stand, Items.DIAMOND_HELMET, Items.AIR, Items.AIR, Items.AIR);
        ServerPlayer player = player(helper, "v_misfit");
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.STICK)); // possible with /item replace
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));

        shiftClick(player, stand);

        assertWearing(player, Items.STICK, Items.AIR, Items.AIR, Items.AIR);
        assertStandWears(stand, Items.DIAMOND_HELMET, Items.AIR, Items.AIR, Items.IRON_BOOTS);
        helper.succeed();
    }

    public static void fullInventoryStillSwapsWithoutDrops(GameTestHelper helper) {
        ArmorStand stand = stand(helper);
        dress(stand, Items.DIAMOND_HELMET, Items.AIR, Items.AIR, Items.AIR);
        ServerPlayer player = player(helper, "v_fullInv");
        wear(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getNonEquipmentItems().size(); i++) {
            inventory.getNonEquipmentItems().set(i, new ItemStack(Items.COBBLESTONE, 64));
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK, 64));

        shiftClick(player, stand);

        assertWearing(player, Items.DIAMOND_HELMET, Items.AIR, Items.AIR, Items.AIR);
        assertStandWears(stand, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        List<ItemEntity> drops = helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(player.blockPosition()).inflate(4));
        check(drops.isEmpty(), "items were dropped: " + drops);
        helper.succeed();
    }

    public static void plainClickKeepsVanillaBehaviour(GameTestHelper helper) {
        ArmorStand stand = stand(helper);
        dress(stand, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.AIR, Items.AIR);
        ServerPlayer player = player(helper, "v_plain");
        wear(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);

        click(player, stand, false);

        // Vanilla: an empty hand takes the clicked piece; nothing else moves.
        check(player.getMainHandItem().is(Items.DIAMOND_CHESTPLATE), "vanilla did not hand over the chestplate");
        assertWearing(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        assertStandWears(stand, Items.DIAMOND_HELMET, Items.AIR, Items.AIR, Items.AIR);
        helper.succeed();
    }

    public static void markerStandsAreIgnored(GameTestHelper helper) {
        ArmorStand stand = stand(helper);
        TagValueOutput saved = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, helper.getLevel().registryAccess());
        stand.saveWithoutId(saved);
        CompoundTag tag = saved.buildResult();
        tag.putBoolean("Marker", true);
        stand.load(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), tag));
        dress(stand, Items.DIAMOND_HELMET, Items.AIR, Items.AIR, Items.AIR);
        ServerPlayer player = player(helper, "v_marker");
        wear(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);

        check(shiftClick(player, stand) == InteractionResult.PASS, "a marker stand consumed the click");

        assertWearing(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        assertStandWears(stand, Items.DIAMOND_HELMET, Items.AIR, Items.AIR, Items.AIR);
        helper.succeed();
    }

    public static void adventureModePlayersKeepVanillaBehaviour(GameTestHelper helper) {
        ArmorStand stand = stand(helper);
        dress(stand, Items.DIAMOND_HELMET, Items.AIR, Items.AIR, Items.AIR);
        ServerPlayer player = player(helper, "v_adventure");
        wear(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        player.setGameMode(GameType.ADVENTURE);
        try {
            shiftClick(player, stand);
        } finally {
            player.setGameMode(GameType.SURVIVAL);
        }

        assertWearing(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        check(stand.getItemBySlot(EquipmentSlot.HEAD).isEmpty() == player.getMainHandItem().is(Items.DIAMOND_HELMET),
                "the click did something other than the vanilla one");
        helper.succeed();
    }

    /** The keys are the client's: with only the equipment key held, a plain click (no sneaking) swaps the armor. */
    public static void theEquipmentKeyAloneSwapsWithoutSneaking(GameTestHelper helper) {
        ArmorStand stand = stand(helper);
        dress(stand, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
        ServerPlayer player = player(helper, "v_key_on");
        wear(player, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
        holding(player, true, false);

        check(click(player, stand, false) == InteractionResult.SUCCESS, "the click with the key held was not handled");

        assertWearing(player, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS);
        assertStandWears(stand, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
        helper.succeed();
    }

    /** Once the client reports its keys, sneaking means nothing: a player who rebound the key and does not hold it. */
    public static void sneakingWithoutTheKeyHeldDoesNotSwap(GameTestHelper helper) {
        ArmorStand stand = stand(helper);
        dress(stand, Items.DIAMOND_HELMET, Items.AIR, Items.AIR, Items.AIR);
        ServerPlayer player = player(helper, "v_key_off");
        wear(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        holding(player, false, false);

        click(player, stand, true);

        assertWearing(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);
        assertStandWears(stand, Items.DIAMOND_HELMET, Items.AIR, Items.AIR, Items.AIR);
        helper.succeed();
    }

    public static void onlyLoadedIntegrationsAreInstalled(GameTestHelper helper) {
        List<String> ids = IntegrationRegistry.installed().stream().map(StandIntegration::id).toList();
        List<String> expected = new java.util.ArrayList<>(List.of("minecraft"));
        if (platform().isModLoaded("advancedstands")) {
            expected.add("advancedstands");
        }
        if (platform().isModLoaded("curios") && platform().isModLoaded("curious_armor_stands")) {
            expected.add("curios");
        }
        check(ids.equals(expected), "installed integrations " + ids + ", expected " + expected);
        // Only the Curios integration has a key of its own: the others swap with the equipment key.
        for (StandIntegration integration : IntegrationRegistry.installed()) {
            check((integration.action() == com.radaeli.universalarmorstandsswap.SwapAction.CURIOS) == integration.id().equals("curios"),
                    integration.id() + " uses the " + integration.action() + " key");
        }
        helper.succeed();
    }

    // ---------------------------------------------------------------- helpers

    private static void dress(ArmorStand stand, Item head, Item chest, Item legs, Item feet) {
        stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(head));
        stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(chest));
        stand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(legs));
        stand.setItemSlot(EquipmentSlot.FEET, new ItemStack(feet));
    }

    private static void assertStandWears(ArmorStand stand, Item head, Item chest, Item legs, Item feet) {
        Item[] expected = {head, chest, legs, feet};
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < slots.length; i++) {
            ItemStack worn = stand.getItemBySlot(slots[i]);
            check(worn.is(expected[i]), "stand " + slots[i] + " holds " + worn + ", expected " + expected[i]);
        }
    }
}
