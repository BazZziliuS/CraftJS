package org.cloudea.craftjs.network;

import org.cloudea.craftjs.menu.CraftJSWorkbenchMenu;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record SyncShapedModePacket(boolean shapedMode) implements CustomPacketPayload {
    public static final Type<SyncShapedModePacket> TYPE = new Type<>(ModPackets.id("sync_shaped_mode"));

    public static final StreamCodec<ByteBuf, SyncShapedModePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SyncShapedModePacket::shapedMode,
            SyncShapedModePacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncShapedModePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer serverPlayer) {
                if (serverPlayer.containerMenu instanceof CraftJSWorkbenchMenu menu) {
                    menu.setShapedMode(packet.shapedMode());
                }
            }
        });
    }
}
