package com.radaeli.universalarmorstandsswap.integration;

import com.radaeli.universalarmorstandsswap.SwapAction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/**
 * One kind of stand the player can swap equipment with. A stand is either a block or an entity, so an integration
 * overrides only the pair of methods it needs.
 *
 * <p>{@code handles*} runs on both sides (the client must also consume the click); {@code swap*} runs on the server
 * and returns whether anything changed hands. Every integration that handles a click runs for it (the vanilla stand and
 * the curios on it, for instance), and the sound and inventory sync happen once afterwards, not once per integration.
 */
public interface StandIntegration {
    /** A stable id, used in logs and tests. */
    String id();

    /** Which key makes a click swap with this integration. */
    default SwapAction action() {
        return SwapAction.EQUIPMENT;
    }

    default boolean handlesBlock(BlockState state) {
        return false;
    }

    default boolean swapBlock(ServerPlayer player, BlockPos pos) {
        return false;
    }

    default boolean handlesEntity(Player player, Entity entity) {
        return false;
    }

    default boolean swapEntity(ServerPlayer player, Entity entity) {
        return false;
    }
}
