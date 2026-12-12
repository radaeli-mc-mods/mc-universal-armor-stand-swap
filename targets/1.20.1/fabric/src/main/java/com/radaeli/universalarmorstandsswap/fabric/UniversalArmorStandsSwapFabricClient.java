package com.radaeli.universalarmorstandsswap.fabric;

import com.radaeli.universalarmorstandsswap.client.SwapKeyMappings;
import com.radaeli.universalarmorstandsswap.client.SwapKeyReporter;
import com.radaeli.universalarmorstandsswap.network.SwapKeysPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import io.netty.buffer.Unpooled;

/** Client side only: the swap keys, and the report of which of them are held. */
public final class UniversalArmorStandsSwapFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SwapKeyMappings.mappings(true).forEach(KeyBindingHelper::registerKeyBinding);
        ClientTickEvents.START_CLIENT_TICK.register(minecraft -> SwapKeyReporter.tick(minecraft, payload -> {
            if (ClientPlayNetworking.canSend(SwapKeysPayload.ID)) {
                FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
                payload.write(buffer);
                ClientPlayNetworking.send(SwapKeysPayload.ID, buffer);
            }
        }));
    }
}
