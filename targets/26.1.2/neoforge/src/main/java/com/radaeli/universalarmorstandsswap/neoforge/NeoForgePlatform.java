package com.radaeli.universalarmorstandsswap.neoforge;

import com.mojang.authlib.GameProfile;
import com.radaeli.universalarmorstandsswap.StandPlatform;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** NeoForge's answers to what the shared code asks of the loader. */
public final class NeoForgePlatform implements StandPlatform {
    public static final NeoForgePlatform INSTANCE = new NeoForgePlatform();

    private NeoForgePlatform() {
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public ServerPlayer fakePlayer(ServerLevel level, GameProfile profile) {
        return FakePlayerFactory.get(level, profile);
    }
}
