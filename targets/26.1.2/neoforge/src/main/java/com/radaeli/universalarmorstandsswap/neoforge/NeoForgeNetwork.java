package com.radaeli.universalarmorstandsswap.neoforge;

import com.radaeli.universalarmorstandsswap.SwapKeys;
import com.radaeli.universalarmorstandsswap.network.SwapKeysPayload;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The one packet this mod sends: which swap keys the client holds. Optional, so a client without the mod can join. */
@EventBusSubscriber(modid = UniversalArmorStandsSwapNeoForge.MOD_ID)
public final class NeoForgeNetwork {
    private NeoForgeNetwork() {
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToServer(SwapKeysPayload.TYPE, SwapKeysPayload.CODEC,
                (payload, context) -> SwapKeys.report(context.player().getUUID(), payload.equipment(), payload.curios()));
    }
}
