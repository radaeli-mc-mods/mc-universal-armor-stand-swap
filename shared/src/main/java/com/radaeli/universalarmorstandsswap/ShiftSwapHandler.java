package com.radaeli.universalarmorstandsswap;

import com.radaeli.universalarmorstandsswap.integration.IntegrationRegistry;
import com.radaeli.universalarmorstandsswap.integration.StandIntegration;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The loader-independent half of the click hooks. A loader module calls these from its own interaction event and,
 * when one returns {@code true}, cancels the click with {@code SUCCESS}: the client then swings and sends the click,
 * the stand's own handling never runs, and only the server moves items.
 */
public final class ShiftSwapHandler {
    private ShiftSwapHandler() {
    }

    /** @return {@code true} when a stand integration took the click on this block. */
    public static boolean onUseBlock(Player player, InteractionHand hand, Level level, BlockPos pos) {
        if (!SwapRules.wantsSwap(player, hand)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        for (StandIntegration integration : IntegrationRegistry.installed()) {
            if (integration.handlesBlock(state)) {
                if (player instanceof ServerPlayer serverPlayer) {
                    integration.swapBlock(serverPlayer, pos);
                }
                return true;
            }
        }
        return false;
    }

    /** @return {@code true} when a stand integration took the click on this entity. */
    public static boolean onUseEntity(Player player, InteractionHand hand, Entity target) {
        if (!SwapRules.wantsSwap(player, hand)) {
            return false;
        }
        for (StandIntegration integration : IntegrationRegistry.installed()) {
            if (integration.handlesEntity(player, target)) {
                if (player instanceof ServerPlayer serverPlayer) {
                    integration.swapEntity(serverPlayer, target);
                }
                return true;
            }
        }
        return false;
    }
}
