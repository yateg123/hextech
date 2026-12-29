package com.hextech.network.packet;

import com.hextech.player.HexSelectionManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

/**
 * C→S：玩家选择了某个海克斯。
 */
public record SelectHexPacket(UUID round, ResourceLocation hexId) {

    public static void encode(SelectHexPacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.round());
        buf.writeResourceLocation(msg.hexId());
    }

    public static SelectHexPacket decode(FriendlyByteBuf buf) {
        return new SelectHexPacket(buf.readUUID(), buf.readResourceLocation());
    }

    public static void handle(SelectHexPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        ServerPlayer player = context.getSender();
        if (player == null) {
            context.setPacketHandled(true);
            return;
        }
        context.enqueueWork(() -> HexSelectionManager.select(player, msg.round(), msg.hexId()));
        context.setPacketHandled(true);
    }
}
