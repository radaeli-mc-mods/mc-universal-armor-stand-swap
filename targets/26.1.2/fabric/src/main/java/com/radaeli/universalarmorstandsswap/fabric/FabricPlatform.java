package com.radaeli.universalarmorstandsswap.fabric;

import com.mojang.authlib.GameProfile;
import com.radaeli.universalarmorstandsswap.StandPlatform;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/** Fabric's answers to what the shared code asks of the loader. */
public final class FabricPlatform implements StandPlatform {
    public static final FabricPlatform INSTANCE = new FabricPlatform();

    private FabricPlatform() {
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public ServerPlayer fakePlayer(ServerLevel level, GameProfile profile) {
        return FakePlayer.get(level, profile);
    }
}
