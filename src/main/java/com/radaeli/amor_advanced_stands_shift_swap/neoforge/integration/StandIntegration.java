package com.radaeli.amor_advanced_stands_shift_swap.neoforge.integration;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One kind of stand the player can swap equipment with. A stand is either a block or an entity, so an integration
 * overrides only the pair of methods it needs.
 *
 * <p>{@code handles*} runs on both sides (the client must also consume the click); {@code swap*} runs on the server.
 */
public interface StandIntegration {
    /** A stable id, used in logs and tests. */
    String id();

    default boolean handlesBlock(BlockState state) {
        return false;
    }

    default void swapBlock(ServerPlayer player, BlockPos pos) {
    }

    default boolean handlesEntity(Player player, Entity entity) {
        return false;
    }

    default void swapEntity(ServerPlayer player, Entity entity) {
    }
}
