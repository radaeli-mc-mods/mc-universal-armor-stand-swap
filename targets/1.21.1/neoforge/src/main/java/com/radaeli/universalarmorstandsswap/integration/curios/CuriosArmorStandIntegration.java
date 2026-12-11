package com.radaeli.universalarmorstandsswap.integration.curios;

import com.radaeli.universalarmorstandsswap.SwapAction;
import com.radaeli.universalarmorstandsswap.SwapRules;
import com.radaeli.universalarmorstandsswap.integration.StandIntegration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The curios Curious Armor Stands gives the vanilla armor stand, swapped with the player's in the same click as the armor.
 * Everything goes through the public Curios API.
 *
 * <p>The stand has one generic slot type ({@code curio}, eight slots) that takes a curio of any kind, while a player has a
 * slot type per kind (head, ring, necklace, ...). So the swap is not slot type against slot type: the stand gives up every
 * curio it holds, then takes the player's curios of every slot type, and what came from the stand goes to a free slot of
 * the player that accepts it, or to the inventory when there is none (the inventory first, then the ground, as for any
 * item that does not fit). Curious Armor Stands keeps what it shows in the slot's <em>cosmetic</em> stacks, which are
 * therefore the stand's side; the player's side is their real curio stacks, as armor taken from a stand is worn for real.
 *
 * <p>A curio stays where it is when it refuses to leave ({@code canUnequip}, or Curse of Binding outside creative) and is
 * not put where it refuses to go ({@code canEquip}). A stand with all its slots taken leaves the rest with the player.
 */
public final class CuriosArmorStandIntegration implements StandIntegration {
    public static final String ID = "curios";
    public static final String CURIOS_ID = "curios";
    public static final String CURIOUS_ARMOR_STANDS_ID = "curious_armor_stands";

    /**
     * Curious Armor Stands gives the stand its extra curio slots the first time it is clicked, with this permanent
     * modifier on the slot type. A shift-click never reaches that click, so the same modifier is applied here: the id is
     * the same, so it is added only once whoever gets there first.
     */
    private static final ResourceLocation EXTRA_SLOTS_ID =
            ResourceLocation.fromNamespaceAndPath(CURIOUS_ARMOR_STANDS_ID, "slots");
    private static final String GENERIC_SLOT = "curio";
    private static final double EXTRA_SLOTS = 7.0;

    @Override
    public String id() {
        return ID;
    }

    /** Curios have a key of their own, so they can be swapped apart from the armor. */
    @Override
    public SwapAction action() {
        return SwapAction.CURIOS;
    }

    /** The same stands the vanilla integration takes: no markers, and nothing in adventure mode. */
    @Override
    public boolean handlesEntity(Player player, Entity entity) {
        return entity instanceof ArmorStand stand && !stand.isMarker() && player.mayBuild();
    }

    @Override
    public boolean swapEntity(ServerPlayer player, Entity entity) {
        ArmorStand stand = (ArmorStand) entity;
        Optional<ICuriosItemHandler> standInventory = CuriosApi.getCuriosInventory(stand);
        Optional<ICuriosItemHandler> playerInventory = CuriosApi.getCuriosInventory(player);
        if (standInventory.isEmpty() || playerInventory.isEmpty()) {
            return false;
        }
        ensureExtraSlots(standInventory.get().getCurios().get(GENERIC_SLOT));
        List<Slot> standSlots = slots(stand, standInventory.get(), true);
        List<Slot> playerSlots = slots(player, playerInventory.get(), false);

        // 1. Everything the stand holds comes off, except what refuses to leave.
        List<ItemStack> fromStand = new ArrayList<>();
        for (Slot slot : standSlots) {
            ItemStack stack = slot.get();
            if (!stack.isEmpty() && canLeave(player, stack, slot.context())) {
                slot.set(ItemStack.EMPTY);
                fromStand.add(stack);
            }
        }

        // 2. The player's curios, of any slot type, go into the free slots of the stand.
        boolean changed = !fromStand.isEmpty();
        for (Slot slot : playerSlots) {
            ItemStack stack = slot.get();
            if (stack.isEmpty() || !canLeave(player, stack, slot.context())) {
                continue;
            }
            Slot target = freeSlotOnStand(stand, standSlots, stack);
            if (target != null) {
                target.set(stack);
                slot.set(ItemStack.EMPTY);
                changed = true;
            }
        }

        // 3. What came off the stand goes to the player: a free slot that takes it, otherwise the inventory.
        for (ItemStack stack : fromStand) {
            Slot target = freeSlotOnPlayer(player, playerSlots, stack);
            if (target != null) {
                target.set(stack);
            } else {
                SwapRules.give(player, stack);
            }
        }
        return changed;
    }

    private static void ensureExtraSlots(ICurioStacksHandler handler) {
        if (handler == null || handler.getPermanentModifiers().stream().anyMatch(m -> m.id().equals(EXTRA_SLOTS_ID))) {
            return;
        }
        handler.addPermanentModifier(new AttributeModifier(EXTRA_SLOTS_ID, EXTRA_SLOTS, AttributeModifier.Operation.ADD_VALUE));
        handler.update();
    }

    /** One slot of a curios inventory: of the real stacks for a player, of the cosmetic ones for the stand. */
    private record Slot(String identifier, LivingEntity entity, IDynamicStackHandler stacks, int index, boolean cosmetic,
                        boolean visible) {
        ItemStack get() {
            return stacks.getStackInSlot(index);
        }

        void set(ItemStack stack) {
            stacks.setStackInSlot(index, stack);
        }

        SlotContext context() {
            return new SlotContext(identifier, entity, index, cosmetic, visible);
        }
    }

    private static List<Slot> slots(LivingEntity entity, ICuriosItemHandler inventory, boolean cosmetic) {
        List<Slot> slots = new ArrayList<>();
        for (Map.Entry<String, ICurioStacksHandler> type : inventory.getCurios().entrySet()) {
            ICurioStacksHandler handler = type.getValue();
            IDynamicStackHandler stacks = cosmetic ? handler.getCosmeticStacks() : handler.getStacks();
            for (int index = 0; index < handler.getSlots(); index++) {
                slots.add(new Slot(type.getKey(), entity, stacks, index, cosmetic, handler.isVisible()));
            }
        }
        return slots;
    }

    /**
     * The stand takes any curio, like Curious Armor Stands does on a plain click: a stack that fits some slot type of
     * Curios, in a free slot, whose own {@code canEquip} agrees.
     */
    private static Slot freeSlotOnStand(ArmorStand stand, List<Slot> slots, ItemStack stack) {
        if (CuriosApi.getItemStackSlots(stack, stand.level()).isEmpty()) {
            return null;
        }
        for (Slot slot : slots) {
            if (slot.get().isEmpty() && canEquip(stack, slot.context())) {
                return slot;
            }
        }
        return null;
    }

    /** A free slot of a slot type the stack is valid for, the generic {@code curio} slot first. */
    private static Slot freeSlotOnPlayer(ServerPlayer player, List<Slot> slots, ItemStack stack) {
        Set<String> valid = CuriosApi.getItemStackSlots(stack, player.level()).keySet();
        Slot found = null;
        for (Slot slot : slots) {
            if (!valid.contains(slot.identifier()) || !slot.get().isEmpty() || !canEquip(stack, slot.context())
                    || !CuriosApi.isStackValid(slot.context(), stack)) {
                continue;
            }
            if (slot.identifier().equals(GENERIC_SLOT)) {
                return slot;
            }
            if (found == null) {
                found = slot;
            }
        }
        return found;
    }

    /** What the curio's own {@code canUnequip} says, and Curse of Binding as in the vanilla armor slots. */
    private static boolean canLeave(Player player, ItemStack stack, SlotContext slot) {
        return !SwapRules.isBound(player, stack) && CuriosApi.getCurio(stack).map(curio -> curio.canUnequip(slot)).orElse(true);
    }

    private static boolean canEquip(ItemStack stack, SlotContext slot) {
        return CuriosApi.getCurio(stack).map(curio -> curio.canEquip(slot)).orElse(true);
    }
}
