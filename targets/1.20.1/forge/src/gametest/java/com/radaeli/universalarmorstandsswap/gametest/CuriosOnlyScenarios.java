package com.radaeli.universalarmorstandsswap.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import top.theillusivec4.curios.api.CuriosApi;

import static com.radaeli.universalarmorstandsswap.gametest.CuriosSupport.*;
import static com.radaeli.universalarmorstandsswap.gametest.TestSupport.*;

/**
 * Curios without Curious Armor Stands: the stand has no curio slots at all, so there is nothing to swap. The armor still
 * swaps, and the player's curios are left alone.
 */
public final class CuriosOnlyScenarios {
    public static void withoutCuriousArmorStandsNoCurioMoves(GameTestHelper helper) {
        ServerPlayer player = curioPlayer(helper, "o_none");
        ArmorStand stand = stand(helper);
        stacks(player, CURIO).setStackInSlot(0, new ItemStack(Items.DIAMOND));
        stacks(player, "ring").setStackInSlot(0, new ItemStack(Items.GOLD_INGOT));
        wear(player, Items.IRON_HELMET, Items.AIR, Items.AIR, Items.AIR);

        shiftClick(player, stand);

        check(CuriosApi.getCuriosInventory(stand).resolve().isEmpty(), "the stand has curio slots without Curious Armor Stands");
        assertSlot("player", stacks(player, CURIO), 0, Items.DIAMOND, 1);
        assertSlot("player ring", stacks(player, "ring"), 0, Items.GOLD_INGOT, 1);
        assertWearing(player, Items.AIR, Items.AIR, Items.AIR, Items.AIR);
        check(stand.getItemBySlot(EquipmentSlot.HEAD).is(Items.IRON_HELMET), "the armor did not swap");
        helper.succeed();
    }
}
