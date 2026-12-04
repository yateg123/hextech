package com.hextech.network.packet;

import com.hextech.player.HexSelectionManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * C→S：玩家关闭了选择界面但没有选择任何一项。
 */
public record CancelSelectionPacket() {

    public static void encode(CancelSelectionPacket msg, FriendlyByteBuf buf) {
    }

    public static CancelSelectionPacket decode(FriendlyByteBuf buf) {
        return new CancelSelectionPacket();
    }

    public static void handle(CancelSelectionPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        ServerPlayer player = context.getSender();
        if (player != null) {
            context.enqueueWork(() -> HexSelectionManager.cancel(player));
        }
        context.setPacketHandled(true);
    }
}
