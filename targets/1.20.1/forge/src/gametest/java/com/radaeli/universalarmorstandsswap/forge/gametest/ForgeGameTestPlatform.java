package com.radaeli.universalarmorstandsswap.forge.gametest;

import com.mojang.authlib.GameProfile;
import com.radaeli.universalarmorstandsswap.gametest.GameTestPlatform;
import com.radaeli.universalarmorstandsswap.forge.ForgePlatform;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import org.jetbrains.annotations.Nullable;

/** The game test side of Forge: the mod's own platform plus the entity-click hook. */
final class ForgeGameTestPlatform implements GameTestPlatform {
    static final ForgeGameTestPlatform INSTANCE = new ForgeGameTestPlatform();

    private ForgeGameTestPlatform() {
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ForgePlatform.INSTANCE.isModLoaded(modId);
    }

    @Override
    public ServerPlayer fakePlayer(ServerLevel level, GameProfile profile) {
        return ForgePlatform.INSTANCE.fakePlayer(level, profile);
    }

    /** {@code PlayerInteractEvent.EntityInteractSpecific}, fired the way the server does it. */
    @Nullable
    @Override
    public InteractionResult interactEntityAt(ServerPlayer player, Entity target, Vec3 hitLocation, InteractionHand hand) {
        return ForgeHooks.onInteractEntityAt(player, target, hitLocation, hand);
    }
}
