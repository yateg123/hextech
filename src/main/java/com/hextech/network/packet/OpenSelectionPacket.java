package com.hextech.network.packet;

import com.hextech.client.HexClient;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * S→C：打开三选一界面。
 */
public record OpenSelectionPacket(List<ResourceLocation> candidates, long deadline) {

    public static void encode(OpenSelectionPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.candidates().size());
        for (ResourceLocation id : msg.candidates()) {
            buf.writeResourceLocation(id);
        }
        buf.writeLong(msg.deadline());
    }

    public static OpenSelectionPacket decode(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<ResourceLocation> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(buf.readResourceLocation());
        }
        return new OpenSelectionPacket(list, buf.readLong());
    }

    public static void handle(OpenSelectionPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> HexClient.openSelectionScreen(msg.candidates(), msg.deadline())));
        context.setPacketHandled(true);
    }
}
