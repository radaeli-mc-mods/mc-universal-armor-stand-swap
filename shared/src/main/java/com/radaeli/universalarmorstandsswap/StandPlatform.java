package com.radaeli.universalarmorstandsswap;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * What the shared code needs from the mod loader. Each loader module provides one implementation, so nothing outside
 * it ever imports a NeoForge, Forge or Fabric class.
 */
public interface StandPlatform {
    /** Whether a mod with this id is loaded in the current game. */
    boolean isModLoaded(String modId);

    /** The loader's fake player for {@code profile}: a real {@link ServerPlayer} that no client controls. */
    ServerPlayer fakePlayer(ServerLevel level, GameProfile profile);
}
