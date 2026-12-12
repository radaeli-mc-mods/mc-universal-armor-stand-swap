package com.radaeli.universalarmorstandsswap.fabric;

import com.radaeli.universalarmorstandsswap.Integrations;
import com.radaeli.universalarmorstandsswap.SwapKeys;
import com.radaeli.universalarmorstandsswap.network.SwapKeysPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Fabric mod entry point. */
public final class UniversalArmorStandsSwapFabric implements ModInitializer {
    public static final String MOD_ID = "universal_armor_stands_swap";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        Integrations.install(FabricPlatform.INSTANCE, java.util.List.of());
        ShiftSwapCallbacks.register();
        PayloadTypeRegistry.serverboundPlay().register(SwapKeysPayload.TYPE, SwapKeysPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(SwapKeysPayload.TYPE, (payload, context) ->
                SwapKeys.report(context.player().getUUID(), payload.equipment(), payload.curios()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> SwapKeys.forget(handler.getPlayer().getUUID()));
        LOGGER.info("{} initialized on Fabric", MOD_ID);
    }
}
