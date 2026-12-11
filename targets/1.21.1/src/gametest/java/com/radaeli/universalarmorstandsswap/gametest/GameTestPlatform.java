package com.radaeli.universalarmorstandsswap.gametest;

import com.radaeli.universalarmorstandsswap.StandPlatform;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** What the scenarios need from the loader beyond what the mod itself uses. */
public interface GameTestPlatform extends StandPlatform {
    /**
     * Fires the loader's entity-click hook the way the server does on an "interact at" packet. Returns what the
     * handlers decided, or {@code null} when none took the click (the entity's own {@code interactAt} runs then).
     */
    @Nullable
    InteractionResult interactEntityAt(ServerPlayer player, Entity target, Vec3 hitLocation, InteractionHand hand);
}
