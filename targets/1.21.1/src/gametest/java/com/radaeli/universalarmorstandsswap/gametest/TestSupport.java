package com.radaeli.universalarmorstandsswap.gametest;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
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
        for (ItemStack stack : player.getInventory().items) {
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
        player.moveTo(Vec3.atCenterOf(helper.absolutePos(STAND).north(2)));
        return player;
    }

    static ServerPlayer fake(GameTestHelper helper, String name) {
        ServerLevel level = helper.getLevel();
        return platform().fakePlayer(level, new GameProfile(UUID.nameUUIDFromBytes(("shift_swap_test_" + name).getBytes()), "t_" + name));
    }

    static void check(boolean condition, String message) {
        if (!condition) {
            throw new GameTestAssertException(message);
        }
    }
}
