package com.radaeli.universalarmorstandsswap.neoforge.gametest;

import com.mojang.authlib.GameProfile;
import com.radaeli.universalarmorstandsswap.gametest.GameTestPlatform;
import com.radaeli.universalarmorstandsswap.neoforge.NeoForgePlatform;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.CommonHooks;
import org.jetbrains.annotations.Nullable;

/** The game test side of NeoForge: the mod's own platform plus the entity-click hook. */
final class NeoForgeGameTestPlatform implements GameTestPlatform {
    static final NeoForgeGameTestPlatform INSTANCE = new NeoForgeGameTestPlatform();

    private NeoForgeGameTestPlatform() {
    }

    @Override
    public boolean isModLoaded(String modId) {
        return NeoForgePlatform.INSTANCE.isModLoaded(modId);
    }

    @Override
    public ServerPlayer fakePlayer(ServerLevel level, GameProfile profile) {
        return NeoForgePlatform.INSTANCE.fakePlayer(level, profile);
    }

    /** {@code PlayerInteractEvent.EntityInteractSpecific}, fired the way the server does it. */
    @Nullable
    @Override
    public InteractionResult interactEntityAt(ServerPlayer player, Entity target, Vec3 hitLocation, InteractionHand hand) {
        return CommonHooks.onInteractEntityAt(player, target, hitLocation, hand);
    }
}
