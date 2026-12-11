package com.radaeli.universalarmorstandsswap.integration.advancedstands;

import com.radaeli.universalarmorstandsswap.StandPlatform;
import com.radaeli.universalarmorstandsswap.integration.StandIntegration;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

/** Advanced Stands blocks, recognised by registry id and driven only through their right-click behaviour. */
public final class AdvancedStandsIntegration implements StandIntegration {
    public static final String MOD_ID = StandKind.STANDS_NAMESPACE;

    private final StandSwapper swapper;

    public AdvancedStandsIntegration(StandPlatform platform) {
        this.swapper = new StandSwapper(platform);
    }

    @Override
    public String id() {
        return MOD_ID;
    }

    @Override
    public boolean handlesBlock(BlockState state) {
        return StandKind.of(state) != null;
    }

    @Override
    public boolean swapBlock(ServerPlayer player, BlockPos pos) {
        return swapper.swap(player, pos);
    }
}
