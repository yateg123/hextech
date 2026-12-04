package com.hextech.network.packet;

import com.hextech.player.HexSelectionManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * C→S：玩家按 H 请求打开选择。
 */
public record OpenRequestPacket() {

    public static void encode(OpenRequestPacket msg, FriendlyByteBuf buf) {
    }

    public static OpenRequestPacket decode(FriendlyByteBuf buf) {
        return new OpenRequestPacket();
    }

    public static void handle(OpenRequestPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        ServerPlayer player = context.getSender();
        if (player != null) {
            context.enqueueWork(() -> HexSelectionManager.open(player));
        }
        context.setPacketHandled(true);
    }
}
