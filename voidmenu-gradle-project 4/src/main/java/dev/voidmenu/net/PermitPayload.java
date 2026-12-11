package dev.voidmenu.net;

import dev.voidmenu.VoidMenuClient;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Sent by a server on channel "voidmenu:permit" (one byte: 1 = allow ESP, 0 = revoke).
 * Servers that never send it keep ESP switched off.
 */
public record PermitPayload(boolean allowed) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PermitPayload> TYPE =
            new CustomPacketPayload.Type<>(VoidMenuClient.id("permit"));

    public static final StreamCodec<ByteBuf, PermitPayload> CODEC =
            ByteBufCodecs.BOOL.map(PermitPayload::new, PermitPayload::allowed);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
