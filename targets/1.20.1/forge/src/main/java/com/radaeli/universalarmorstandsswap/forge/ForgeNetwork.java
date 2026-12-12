package com.radaeli.universalarmorstandsswap.forge;

import com.radaeli.universalarmorstandsswap.SwapKeys;
import com.radaeli.universalarmorstandsswap.network.SwapKeysPayload;
import net.minecraft.network.Connection;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

/** The one packet this mod sends: which swap keys the client holds. Optional, so a client without the mod can join. */
public final class ForgeNetwork {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder.named(SwapKeysPayload.ID)
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(NetworkRegistry.acceptMissingOr(PROTOCOL))
            .serverAcceptedVersions(NetworkRegistry.acceptMissingOr(PROTOCOL))
            .simpleChannel();

    private ForgeNetwork() {
    }

    public static void register() {
        CHANNEL.registerMessage(0, SwapKeysPayload.class, SwapKeysPayload::write, SwapKeysPayload::read,
                (payload, context) -> {
                    var sender = context.get().getSender();
                    if (sender != null) {
                        context.get().enqueueWork(() -> SwapKeys.report(sender.getUUID(), payload.equipment(), payload.curios()));
                    }
                    context.get().setPacketHandled(true);
                }, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    /** Whether the server we are connected to has this channel. */
    public static boolean canSend(Connection connection) {
        return CHANNEL.isRemotePresent(connection);
    }

    public static void send(SwapKeysPayload payload) {
        CHANNEL.sendToServer(payload);
    }
}
