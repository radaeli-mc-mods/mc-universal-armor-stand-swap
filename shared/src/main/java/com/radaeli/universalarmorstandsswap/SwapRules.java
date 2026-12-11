package com.radaeli.universalarmorstandsswap;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Rules shared by every stand integration: when a click asks for a swap, and where items end up. */
public final class SwapRules {
    public static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    public static final EquipmentSlot[] HAND_SLOTS = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};

    private SwapRules() {
    }

    /**
     * The main hand clicking while the player holds the key of {@code action} (sneak, unless they rebound it). A block in
     * hand is left alone, so placing blocks against a stand still works.
     */
    public static boolean wantsSwap(Player player, InteractionHand hand, SwapAction action) {
        if (hand != InteractionHand.MAIN_HAND || player.isSpectator() || !SwapKeys.isHeld(player, action)) {
            return false;
        }
        ItemStack held = player.getMainHandItem();
        return held.isEmpty() || !(held.getItem() instanceof BlockItem);
    }

    /** Armor with Curse of Binding: outside creative it never leaves the wearer, and is never put on one. */
    public static boolean isBound(Player player, ItemStack stack) {
        return !player.isCreative() && EnchantmentHelper.has(stack, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
    }

    /** Equips the stack in its natural slot when that slot is free, otherwise stores it, otherwise drops it. */
    public static void give(ServerPlayer player, ItemStack stack) {
        EquipmentSlot slot = player.getEquipmentSlotForItem(stack);
        if (slot.isArmor() && player.getItemBySlot(slot).isEmpty()) {
            player.setItemSlot(slot, stack);
            return;
        }
        if (slot == EquipmentSlot.MAINHAND && player.getMainHandItem().isEmpty()) {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            return;
        }
        if (!player.getInventory().add(stack) || !stack.isEmpty()) {
            player.drop(stack, false);
        }
    }

    /** Syncs the player's inventory and plays the equip sound once per swap. */
    public static void finishSwap(ServerPlayer player) {
        player.inventoryMenu.broadcastChanges();
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_GENERIC.value(),
                SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
