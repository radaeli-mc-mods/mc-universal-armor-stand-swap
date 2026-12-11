package com.radaeli.amor_advanced_stands_shift_swap.neoforge;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Swaps a player's equipment with a stand.
 *
 * <p>The stands expose no inventory API, only their right-click behaviour. So every interaction with the stand goes
 * through a private proxy {@link FakePlayer}: we put one item in its hand, click the stand the way a player would
 * ({@link BlockState#useWithoutItem}) and collect whatever ends up in the proxy's inventory. Nothing that leaves the
 * proxy is ever discarded: it all goes back to the real player.
 */
public final class StandSwapper {
    private static final GameProfile PROXY_PROFILE =
            new GameProfile(UUID.fromString("6c0b8f5e-3a2d-4e7b-9a51-5d3f0c6a2b17"), "[AmorShiftSwap]");
    /** The stands give back at most one item per click (the armor stand gives everything at once). */
    private static final int MAX_EMPTYING_CLICKS = 16;

    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final EquipmentSlot[] HAND_SLOTS = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};

    private StandSwapper() {
    }

    /**
     * Swaps the player's equipment with the stand at {@code clickedPos}.
     *
     * @return {@code true} when at least one item changed hands.
     */
    public static boolean swap(ServerPlayer player, BlockPos clickedPos) {
        ServerLevel level = player.serverLevel();
        BlockState clicked = level.getBlockState(clickedPos);
        StandKind kind = StandKind.of(clicked);
        if (kind == null) {
            return false;
        }
        BlockPos pos = StandKind.basePos(clicked, clickedPos);
        FakePlayer proxy = FakePlayerFactory.get(level, PROXY_PROFILE);
        proxy.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        proxy.getInventory().clearContent();
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);

        List<ItemStack> incoming = new ArrayList<>();
        boolean changed = false;
        try {
            // 1. Empty the stand.
            for (int i = 0; i < MAX_EMPTYING_CLICKS; i++) {
                InteractionResult result = click(level, pos, proxy, hit, ItemStack.EMPTY);
                List<ItemStack> received = drain(proxy);
                incoming.addAll(received);
                if (!result.consumesAction() || received.isEmpty()) {
                    break;
                }
            }
            changed = !incoming.isEmpty();

            // 2. Hand the player's equipment to the stand, one item at a time.
            for (EquipmentSlot slot : kind == StandKind.ARMOR ? ARMOR_SLOTS : HAND_SLOTS) {
                ItemStack outgoing = player.getItemBySlot(slot);
                if (outgoing.isEmpty()) {
                    continue;
                }
                click(level, pos, proxy, hit, outgoing.copy());
                List<ItemStack> leftover = drain(proxy);
                if (leftover.size() == 1 && ItemStack.matches(leftover.get(0), outgoing)) {
                    continue; // Rejected: it stays where it is.
                }
                player.setItemSlot(slot, ItemStack.EMPTY);
                incoming.addAll(leftover);
                changed = true;
            }
        } finally {
            // Whatever happened, the proxy keeps nothing.
            incoming.addAll(drain(proxy));
        }

        // 3. Give everything that came out of the stand to the player.
        for (ItemStack stack : incoming) {
            give(player, stack);
        }
        if (changed) {
            player.inventoryMenu.broadcastChanges();
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARMOR_EQUIP_GENERIC.value(),
                    SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return changed;
    }

    private static InteractionResult click(ServerLevel level, BlockPos pos, Player proxy, BlockHitResult hit, ItemStack held) {
        proxy.setItemInHand(InteractionHand.MAIN_HAND, held);
        return level.getBlockState(pos).useWithoutItem(level, proxy, hit);
    }

    /** Removes and returns every stack in the proxy's inventory (hands, armor and storage). */
    private static List<ItemStack> drain(Player proxy) {
        List<ItemStack> stacks = new ArrayList<>();
        Inventory inventory = proxy.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.removeItemNoUpdate(i);
            if (!stack.isEmpty()) {
                stacks.add(stack);
            }
        }
        return stacks;
    }

    /** Equips the stack in its natural slot when that slot is free, otherwise stores it, otherwise drops it. */
    private static void give(ServerPlayer player, ItemStack stack) {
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
}
