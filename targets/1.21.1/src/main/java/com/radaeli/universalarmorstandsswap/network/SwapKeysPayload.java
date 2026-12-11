package com.radaeli.universalarmorstandsswap.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Sent by the client whenever the swap keys it holds change, so the server knows which swaps a click asks for. Optional
 * on the wire: a client without this mod simply never sends it, and the server falls back to sneaking.
 */
public record SwapKeysPayload(boolean equipment, boolean curios) implements CustomPacketPayload {
    public static final Type<SwapKeysPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("universal_armor_stands_swap", "swap_keys"));
    public static final StreamCodec<ByteBuf, SwapKeysPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SwapKeysPayload::equipment,
            ByteBufCodecs.BOOL, SwapKeysPayload::curios,
            SwapKeysPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
