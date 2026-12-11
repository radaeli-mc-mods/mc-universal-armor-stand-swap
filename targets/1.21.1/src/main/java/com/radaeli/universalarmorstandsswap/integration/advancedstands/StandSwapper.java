package com.radaeli.universalarmorstandsswap.integration.advancedstands;

import com.mojang.authlib.GameProfile;
import com.radaeli.universalarmorstandsswap.StandPlatform;
import com.radaeli.universalarmorstandsswap.SwapRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Swaps a player's equipment with a stand.
 *
 * <p>The stands expose no inventory API, only their right-click behaviour. So every interaction with the stand goes
 * through a private proxy (the loader's fake player): we put one item in its hand, click the stand the way a player would
 * ({@link BlockState#useWithoutItem}) and collect whatever ends up in the proxy's inventory. Nothing that leaves the
 * proxy is ever discarded: it all goes back to the real player.
 */
public final class StandSwapper {
    /** The proxy's fixed id; the game tests look it up to check that it never keeps an item. */
    public static final UUID PROXY_ID = UUID.fromString("6c0b8f5e-3a2d-4e7b-9a51-5d3f0c6a2b17");
    public static final String PROXY_NAME = "[StandSwap]";
    private static final GameProfile PROXY_PROFILE =
            new GameProfile(PROXY_ID, PROXY_NAME);
    /** Rounds of emptying clicks; a stand gives back at most one item per spot and click. */
    private static final int MAX_EMPTYING_ROUNDS = 8;
    /** Heights, above the armor stand's base, of its boots, leggings, chestplate and helmet. */
    private static final double[] ARMOR_HEIGHTS = {0.05, 0.5, 0.95, 1.5};

    private final StandPlatform platform;

    public StandSwapper(StandPlatform platform) {
        this.platform = platform;
    }

    /**
     * Swaps the player's equipment with the stand at {@code clickedPos}.
     *
     * @return {@code true} when at least one item changed hands.
     */
    public boolean swap(ServerPlayer player, BlockPos clickedPos) {
        ServerLevel level = player.serverLevel();
        BlockState clicked = level.getBlockState(clickedPos);
        StandKind kind = StandKind.of(clicked);
        if (kind == null) {
            return false;
        }
        BlockPos pos = StandKind.basePos(clicked, clickedPos);
        ServerPlayer proxy = platform.fakePlayer(level, PROXY_PROFILE);
        proxy.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        proxy.getInventory().clearContent();
        List<BlockHitResult> emptyingHits = emptyingHits(kind, level.getBlockState(pos), pos);
        BlockHitResult hit = emptyingHits.get(0);

        List<ItemStack> incoming = new ArrayList<>();
        boolean changed = false;
        try {
            // 1. Empty the stand: click every spot an item can come out of, until a round brings nothing.
            for (int round = 0; round < MAX_EMPTYING_ROUNDS; round++) {
                boolean received = false;
                for (BlockHitResult spot : emptyingHits) {
                    click(level, proxy, spot, ItemStack.EMPTY);
                    List<ItemStack> stacks = drain(proxy);
                    received |= !stacks.isEmpty();
                    incoming.addAll(stacks);
                }
                if (!received) {
                    break;
                }
            }
            changed = !incoming.isEmpty();

            // 2. Hand the player's equipment to the stand, one item at a time.
            for (EquipmentSlot slot : kind == StandKind.ARMOR ? SwapRules.ARMOR_SLOTS : SwapRules.HAND_SLOTS) {
                ItemStack outgoing = player.getItemBySlot(slot);
                if (outgoing.isEmpty()) {
                    continue;
                }
                click(level, proxy, hit, outgoing.copy());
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
            SwapRules.give(player, stack);
        }
        if (changed) {
            SwapRules.finishSwap(player);
        }
        return changed;
    }

    private static InteractionResult click(ServerLevel level, Player proxy, BlockHitResult hit, ItemStack held) {
        proxy.setItemInHand(InteractionHand.MAIN_HAND, held);
        return level.getBlockState(hit.getBlockPos()).useWithoutItem(level, proxy, hit);
    }

    /**
     * Where to click to get items out. The armor stand gives back the piece at the height you click (older versions
     * gave everything on any click), so it is clicked on its front at boots, leggings, chestplate and helmet height.
     * The first spot is also used to put items in, which works at any height.
     */
    private static List<BlockHitResult> emptyingHits(StandKind kind, BlockState state, BlockPos pos) {
        if (kind != StandKind.ARMOR) {
            return List.of(new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        }
        Direction front = StandKind.front(state);
        List<BlockHitResult> hits = new ArrayList<>();
        for (double height : ARMOR_HEIGHTS) {
            BlockPos half = height < 1 ? pos : pos.above();
            Vec3 location = Vec3.atBottomCenterOf(pos)
                    .add(front.getStepX() * 0.5, height, front.getStepZ() * 0.5);
            hits.add(new BlockHitResult(location, front, half, false));
        }
        return hits;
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
}
