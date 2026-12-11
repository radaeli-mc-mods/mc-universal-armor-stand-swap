package com.radaeli.amor_advanced_stands_shift_swap.neoforge.integration.advancedstands;

import com.radaeli.amor_advanced_stands_shift_swap.neoforge.integration.StandIntegration;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/** Advanced Stands blocks, recognised by registry id and driven only through their right-click behaviour. */
public final class AdvancedStandsIntegration implements StandIntegration {
    public static final String MOD_ID = StandKind.STANDS_NAMESPACE;

    @Override
    public String id() {
        return MOD_ID;
    }

    @Override
    public boolean handlesBlock(BlockState state) {
        return StandKind.of(state) != null;
    }

    @Override
    public void swapBlock(ServerPlayer player, BlockPos pos) {
        StandSwapper.swap(player, pos);
    }
}
