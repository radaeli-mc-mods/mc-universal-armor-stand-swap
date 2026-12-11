package com.radaeli.universalarmorstandsswap.gametest;

import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.radaeli.universalarmorstandsswap.gametest.TestSupport.check;
import static com.radaeli.universalarmorstandsswap.gametest.TestSupport.player;
import static com.radaeli.universalarmorstandsswap.gametest.TestSupport.sorted;

/**
 * Reading and filling the curios of the players and stands under test, through the Curios API only. The test player has
 * the slot types {@code curio} (eight of them), {@code ring} and {@code necklace}; the stand has what Curious Armor Stands
 * gives it, the {@code curio} slot type.
 */
final class CuriosSupport {
    static final String CURIO = "curio";
    static final int STAND_CURIOS = 8;
    private static final ResourceLocation MORE_SLOTS =
            ResourceLocation.fromNamespaceAndPath("universal_armor_stands_swap_gametest", "more_curio_slots");

    private CuriosSupport() {
    }

    static ICurioStacksHandler type(LivingEntity entity, String identifier) {
        return CuriosApi.getCuriosInventory(entity)
                .orElseThrow(() -> new GameTestAssertException(entity.getName().getString() + " has no curios inventory"))
                .getStacksHandler(identifier)
                .orElseThrow(() -> new GameTestAssertException(entity.getName().getString() + " has no " + identifier + " slot type"));
    }

    /** What a player has equipped in the slot type. */
    static IDynamicStackHandler stacks(LivingEntity entity, String identifier) {
        return type(entity, identifier).getStacks();
    }

    /** What the stand shows: Curious Armor Stands keeps it in the cosmetic stacks of the slot type. */
    static IDynamicStackHandler standStacks(ArmorStand stand, String identifier) {
        return type(stand, identifier).getCosmeticStacks();
    }

    /**
     * A test player with {@value #STAND_CURIOS} generic curio slots and nothing in any of them. A modpack gives players
     * their curio slots with data and attributes; here the same is done with a permanent modifier on the slot type.
     */
    static ServerPlayer curioPlayer(GameTestHelper helper, String name) {
        ServerPlayer player = player(helper, name);
        ICurioStacksHandler curio = type(player, CURIO);
        if (curio.getPermanentModifiers().stream().noneMatch(m -> m.id().equals(MORE_SLOTS))) {
            curio.addPermanentModifier(new AttributeModifier(MORE_SLOTS, STAND_CURIOS - 1, AttributeModifier.Operation.ADD_VALUE));
            curio.update();
        }
        for (String identifier : new String[]{CURIO, "ring", "necklace"}) {
            CuriosApi.getCuriosInventory(player).flatMap(inventory -> inventory.getStacksHandler(identifier))
                    .ifPresent(handler -> clear(handler.getStacks()));
        }
        check(curio.getSlots() == STAND_CURIOS, "the test player has " + curio.getSlots() + " curio slots");
        return player;
    }

    /**
     * Gives the stand all its curio slots the way Curious Armor Stands does, with a plain click on it, so that tests can
     * fill every slot first.
     */
    static void openStandSlots(ServerPlayer player, ArmorStand stand) {
        TestSupport.click(player, stand, false);
        check(type(stand, CURIO).getSlots() == STAND_CURIOS, "the stand has " + type(stand, CURIO).getSlots() + " curio slots");
    }

    /** The items on the stand, whatever the slot: Curious Armor Stands may use any of them. */
    static List<Item> standItems(ArmorStand stand) {
        List<Item> items = new ArrayList<>();
        CuriosApi.getCuriosInventory(stand).ifPresent(inventory -> inventory.getCurios().values().forEach(handler -> {
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack stack = handler.getCosmeticStacks().getStackInSlot(i);
                if (!stack.isEmpty()) {
                    items.add(stack.getItem());
                }
            }
        }));
        return items;
    }

    static void assertStandHolds(ArmorStand stand, Item... expected) {
        check(sorted(standItems(stand)).equals(sorted(Arrays.asList(expected))),
                "the stand holds " + standItems(stand) + ", expected " + Arrays.toString(expected));
    }

    static void clear(IDynamicStackHandler stacks) {
        for (int i = 0; i < stacks.getSlots(); i++) {
            stacks.setStackInSlot(i, ItemStack.EMPTY);
        }
    }

    /** Slot {@code i} holds {@code i + 1} of {@code item}, so that every slot can be told apart. */
    static void fill(IDynamicStackHandler stacks, Item item) {
        for (int i = 0; i < stacks.getSlots(); i++) {
            stacks.setStackInSlot(i, new ItemStack(item, i + 1));
        }
    }

    static void assertFilled(String what, IDynamicStackHandler stacks, Item item) {
        for (int i = 0; i < stacks.getSlots(); i++) {
            assertSlot(what, stacks, i, item, i + 1);
        }
    }

    static void assertSlot(String what, IDynamicStackHandler stacks, int index, Item item, int count) {
        ItemStack found = stacks.getStackInSlot(index);
        check(found.is(item) && found.getCount() == count,
                what + " slot " + index + " holds " + found + ", expected " + count + " " + item);
    }

    static void assertEmpty(String what, IDynamicStackHandler stacks, int index) {
        check(stacks.getStackInSlot(index).isEmpty(), what + " slot " + index + " holds " + stacks.getStackInSlot(index) + ", expected nothing");
    }
}
