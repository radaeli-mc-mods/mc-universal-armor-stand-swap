package com.radaeli.universalarmorstandsswap.forge;

import com.mojang.authlib.GameProfile;
import com.radaeli.universalarmorstandsswap.StandPlatform;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.ModList;

/** Forge's side of {@link StandPlatform}. */
public final class ForgePlatform implements StandPlatform {
    public static final ForgePlatform INSTANCE = new ForgePlatform();

    private ForgePlatform() {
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
