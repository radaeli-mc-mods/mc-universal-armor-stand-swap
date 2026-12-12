package com.radaeli.universalarmorstandsswap.gametest;

import com.mojang.authlib.GameProfile;
import com.radaeli.universalarmorstandsswap.SwapKeys;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Players and assertions shared by every test class. */
final class TestSupport {
    /** Chest height, where a plain empty-hand click takes the chestplate. */
    static final Vec3 CHEST_HIT = new Vec3(0, 1.1, 0);

    /** Where the stand under test goes, inside the 3x3x3 empty template. */
    static final BlockPos STAND = new BlockPos(1, 1, 1);

    private static GameTestPlatform platform;

    private TestSupport() {
    }

    /** Called once by the loader's game test entry point, before any scenario runs. */
    static void install(GameTestPlatform installed) {
        platform = installed;
    }

    static GameTestPlatform platform() {
        if (platform == null) {
            throw new IllegalStateException("TestSupport.install was not called");
        }
        return platform;
    }

    static void assertWearing(ServerPlayer player, Item head, Item chest, Item legs, Item feet) {
        Item[] expected = {head, chest, legs, feet};
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int i = 0; i < slots.length; i++) {
            ItemStack worn = player.getItemBySlot(slots[i]);
            check(worn.is(expected[i]), slots[i] + " holds " + worn + ", expected " + expected[i]);
        }
    }

    static void assertInventoryEmpty(ServerPlayer player) {
        assertInventoryHolds(player);
    }

    static void assertInventoryHolds(ServerPlayer player, Item... expected) {
        List<Item> found = new ArrayList<>();
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (!stack.isEmpty()) {
                found.add(stack.getItem());
            }
        }
        check(sorted(found).equals(sorted(Arrays.asList(expected))), "inventory holds " + found + ", expected " + Arrays.toString(expected));
    }

    static List<String> sorted(List<Item> items) {
        return items.stream().map(i -> BuiltInRegistries.ITEM.getKey(i).toString()).sorted(Comparator.naturalOrder()).toList();
    }

    static void wear(ServerPlayer player, Item head, Item chest, Item legs, Item feet) {
        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(head));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(chest));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(legs));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(feet));
    }

    /** A survival test player standing two blocks in front of the stand. */
    static ServerPlayer player(GameTestHelper helper, String name) {
        ServerPlayer player = fake(helper, name);
        player.getInventory().clearContent();
        player.snapTo(Vec3.atCenterOf(helper.absolutePos(STAND).north(2)));
        return player;
    }

    /** A fake player the server has heard nothing from about the keys, so sneaking decides, as with the default keys. */
    static ServerPlayer fake(GameTestHelper helper, String name) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = platform().fakePlayer(level, new GameProfile(UUID.nameUUIDFromBytes(("shift_swap_test_" + name).getBytes()), "t_" + name));
        SwapKeys.forget(player.getUUID());
        return player;
    }

    /** What the client of this player reports: which swap keys it holds. A click then needs no sneaking. */
    static void holding(ServerPlayer player, boolean equipmentKey, boolean curiosKey) {
        SwapKeys.report(player.getUUID(), equipmentKey, curiosKey);
    }

    static void check(boolean condition, String message) {
        if (!condition) {
            throw new GameTestAssertException(Component.literal(message), 0);
        }
    }

    /** A floating stand in the middle of the template, facing the player. */
    static ArmorStand stand(GameTestHelper helper) {
        ArmorStand stand = helper.spawn(TargetTestSupport.armorStand(), STAND);
        stand.setNoGravity(true);
        return stand;
    }

    static InteractionResult shiftClick(ServerPlayer player, ArmorStand stand) {
        return click(player, stand, true);
    }

    /** Mirrors the server's handling of an "interact at" packet: the loader's hook first, then the stand's own click. */
    static InteractionResult click(ServerPlayer player, ArmorStand stand, boolean sneaking) {
        player.setShiftKeyDown(sneaking);
        try {
            InteractionResult hooked = platform().interactEntityAt(player, stand, CHEST_HIT, InteractionHand.MAIN_HAND);
            return hooked != null ? hooked : stand.interact(player, InteractionHand.MAIN_HAND, CHEST_HIT);
        } finally {
            player.setShiftKeyDown(false);
        }
    }
}
