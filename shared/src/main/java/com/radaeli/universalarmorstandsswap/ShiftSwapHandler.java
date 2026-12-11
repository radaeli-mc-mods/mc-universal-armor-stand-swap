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
        BlockState state = level.getBlockState(pos);
        boolean handled = false;
        boolean changed = false;
        for (StandIntegration integration : IntegrationRegistry.installed()) {
            if (SwapRules.wantsSwap(player, hand, integration.action()) && integration.handlesBlock(state)) {
                handled = true;
                if (player instanceof ServerPlayer serverPlayer) {
                    changed |= integration.swapBlock(serverPlayer, pos);
                }
            }
        }
        return finish(player, handled, changed);
    }

    /**
     * @return {@code true} when a stand integration took the click on this entity. Every integration whose key is held
     *         and that handles it runs, so one click can swap the armor stand's equipment and its curios together.
     */
    public static boolean onUseEntity(Player player, InteractionHand hand, Entity target) {
        boolean handled = false;
        boolean changed = false;
        for (StandIntegration integration : IntegrationRegistry.installed()) {
            if (SwapRules.wantsSwap(player, hand, integration.action()) && integration.handlesEntity(player, target)) {
                handled = true;
                if (player instanceof ServerPlayer serverPlayer) {
                    changed |= integration.swapEntity(serverPlayer, target);
                }
            }
        }
        return finish(player, handled, changed);
    }

    private static boolean finish(Player player, boolean handled, boolean changed) {
        if (changed && player instanceof ServerPlayer serverPlayer) {
            SwapRules.finishSwap(serverPlayer);
        }
        return handled;
    }
}
