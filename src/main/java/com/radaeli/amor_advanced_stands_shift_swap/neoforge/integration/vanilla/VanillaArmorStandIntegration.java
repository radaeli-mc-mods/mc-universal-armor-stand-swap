package com.radaeli.amor_advanced_stands_shift_swap.neoforge.integration.vanilla;

import com.radaeli.amor_advanced_stands_shift_swap.neoforge.SwapRules;
import com.radaeli.amor_advanced_stands_shift_swap.neoforge.integration.StandIntegration;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * The vanilla armor stand. Its equipment is read and written directly, slot by slot: armor always, hands only when the
 * stand shows its arms. A slot is left exactly as it is when the swap would break one of the stand's rules.
 */
public final class VanillaArmorStandIntegration implements StandIntegration {
    public static final String ID = "minecraft";

    /** Bit offsets of the stand's {@code DisabledSlots} locks, added to the slot's filter flag. */
    private static final int LOCK_ALL = 0;
    private static final int LOCK_TAKE = 8;
    private static final int LOCK_PLACE = 16;

    @Override
    public String id() {
        return ID;
    }

    /** Marker stands have no hitbox for players; adventure-mode players keep the plain vanilla click. */
    @Override
    public boolean handlesEntity(Player player, Entity entity) {
        return entity instanceof ArmorStand stand && !stand.isMarker() && player.mayBuild();
    }

    @Override
    public void swapEntity(ServerPlayer player, Entity entity) {
        ArmorStand stand = (ArmorStand) entity;
        boolean changed = false;
        for (EquipmentSlot slot : SwapRules.ARMOR_SLOTS) {
            changed |= swapSlot(player, stand, slot);
        }
        if (stand.isShowArms()) {
            for (EquipmentSlot slot : SwapRules.HAND_SLOTS) {
                changed |= swapSlot(player, stand, slot);
            }
        }
        if (changed) {
            SwapRules.finishSwap(player);
        }
    }

    private static boolean swapSlot(ServerPlayer player, ArmorStand stand, EquipmentSlot slot) {
        ItemStack fromPlayer = player.getItemBySlot(slot);
        ItemStack fromStand = stand.getItemBySlot(slot);
        if (fromPlayer.isEmpty() && fromStand.isEmpty()) {
            return false;
        }
        if (!locksAllow(stand, slot, fromStand)) {
            return false;
        }
        if (slot.isArmor()) {
            // Only what the stand itself would wear in that slot goes in; cursed armor stays where it is.
            if (!fromPlayer.isEmpty() && stand.getEquipmentSlotForItem(fromPlayer) != slot) {
                return false;
            }
            if (SwapRules.isBound(player, fromPlayer) || SwapRules.isBound(player, fromStand)) {
                return false;
            }
        }
        stand.setItemSlot(slot, fromPlayer);
        player.setItemSlot(slot, fromStand);
        return true;
    }

    /** The same locks the vanilla click obeys: slot disabled, taking out disabled, or putting in disabled. */
    private static boolean locksAllow(ArmorStand stand, EquipmentSlot slot, ItemStack fromStand) {
        int locks = stand.disabledSlots;
        int flag = slot.getFilterFlag();
        if (isLocked(locks, flag + LOCK_ALL)) {
            return false;
        }
        return fromStand.isEmpty() ? !isLocked(locks, flag + LOCK_PLACE) : !isLocked(locks, flag + LOCK_TAKE);
    }

    private static boolean isLocked(int locks, int bit) {
        return (locks & 1 << bit) != 0;
    }
}
