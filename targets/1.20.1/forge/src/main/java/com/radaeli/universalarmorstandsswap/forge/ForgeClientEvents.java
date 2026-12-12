package com.radaeli.universalarmorstandsswap.forge;

import com.radaeli.universalarmorstandsswap.client.SwapKeyMappings;
import com.radaeli.universalarmorstandsswap.client.SwapKeyReporter;
import com.radaeli.universalarmorstandsswap.network.SwapKeysPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client side only: the swap keys, and the report of which of them are held. */
public final class ForgeClientEvents {
    private ForgeClientEvents() {
    }

    @Mod.EventBusSubscriber(modid = UniversalArmorStandsSwapForge.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBus {
        private ModBus() {
        }

        @SubscribeEvent
        public static void registerKeys(RegisterKeyMappingsEvent event) {
            SwapKeyMappings.mappings(false).forEach(event::register);
        }
    }

    @Mod.EventBusSubscriber(modid = UniversalArmorStandsSwapForge.MOD_ID, value = Dist.CLIENT)
    public static final class GameBus {
        private GameBus() {
        }

        /** At the start of the tick, before the clicks of that tick are handled. */
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.START) {
                SwapKeyReporter.tick(Minecraft.getInstance(), GameBus::send);
            }
        }

        private static void send(SwapKeysPayload payload) {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            if (connection != null && ForgeNetwork.canSend(connection.getConnection())) {
                ForgeNetwork.send(payload);
            }
        }
    }
}
