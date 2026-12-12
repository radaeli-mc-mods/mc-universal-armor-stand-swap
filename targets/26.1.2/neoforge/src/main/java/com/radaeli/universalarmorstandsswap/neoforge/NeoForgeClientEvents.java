package com.radaeli.universalarmorstandsswap.neoforge;

import com.radaeli.universalarmorstandsswap.client.SwapKeyMappings;
import com.radaeli.universalarmorstandsswap.client.SwapKeyReporter;
import com.radaeli.universalarmorstandsswap.network.SwapKeysPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Client side only: the swap keys, and the report of which of them are held. */
@EventBusSubscriber(modid = UniversalArmorStandsSwapNeoForge.MOD_ID, value = Dist.CLIENT)
public final class NeoForgeClientEvents {
    private NeoForgeClientEvents() {
    }

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        SwapKeyMappings.mappings(false).forEach(event::register);
    }

    /** At the start of the tick, before the clicks of that tick are handled. */
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Pre event) {
        SwapKeyReporter.tick(Minecraft.getInstance(), NeoForgeClientEvents::send);
    }

    private static void send(SwapKeysPayload payload) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection != null && connection.hasChannel(SwapKeysPayload.TYPE)) {
            ClientPacketDistributor.sendToServer(payload);
        }
    }
}
