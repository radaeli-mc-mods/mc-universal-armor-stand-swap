package com.radaeli.universalarmorstandsswap.fabric.gametest;

import com.mojang.authlib.GameProfile;
import com.radaeli.universalarmorstandsswap.fabric.FabricPlatform;
import com.radaeli.universalarmorstandsswap.gametest.GameTestPlatform;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** The game test side of Fabric: the mod's own platform plus the entity-click callback. */
final class FabricGameTestPlatform implements GameTestPlatform {
    static final FabricGameTestPlatform INSTANCE = new FabricGameTestPlatform();

    private FabricGameTestPlatform() {
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricPlatform.INSTANCE.isModLoaded(modId);
    }

    @Override
    public ServerPlayer fakePlayer(ServerLevel level, GameProfile profile) {
        return FabricPlatform.INSTANCE.fakePlayer(level, profile);
    }

    /** {@code UseEntityCallback}, fired the way the server does it for an "interact at" packet. */
    @Nullable
    @Override
    public InteractionResult interactEntityAt(ServerPlayer player, Entity target, Vec3 hitLocation, InteractionHand hand) {
        InteractionResult result = UseEntityCallback.EVENT.invoker().interact(player, player.serverLevel(), hand, target,
                new EntityHitResult(target, hitLocation.add(target.position())));
        return result == InteractionResult.PASS ? null : result;
    }
}
