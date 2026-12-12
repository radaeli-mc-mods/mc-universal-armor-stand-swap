package com.radaeli.universalarmorstandsswap.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * Sent by the client whenever the swap keys it holds change, so the server knows which swaps a click asks for. Optional
 * on the wire: a client without this mod simply never sends it, and the server falls back to sneaking.
 */
public record SwapKeysPayload(boolean equipment, boolean curios) {
    public static final ResourceLocation ID = new ResourceLocation("universal_armor_stands_swap", "swap_keys");

    public void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(equipment);
        buffer.writeBoolean(curios);
    }

    public static SwapKeysPayload read(FriendlyByteBuf buffer) {
        return new SwapKeysPayload(buffer.readBoolean(), buffer.readBoolean());
    }
}
