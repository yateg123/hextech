package com.hextech.network.packet;

import com.hextech.client.HexClient;
import com.hextech.core.HexTier;
import com.hextech.hex.HexChoice;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * S→C：打开三选一界面。
 */
public record OpenSelectionPacket(UUID round, List<HexChoice> choices) {

    public static void encode(OpenSelectionPacket msg, FriendlyByteBuf buf) {
        buf.writeUUID(msg.round());
        buf.writeVarInt(msg.choices().size());
        for (HexChoice choice : msg.choices()) {
            buf.writeResourceLocation(choice.id());
            buf.writeUtf(choice.name().getString());
            buf.writeUtf(choice.description().getString());
            buf.writeUtf(choice.tier().name());
        }
    }

    public static OpenSelectionPacket decode(FriendlyByteBuf buf) {
        UUID round = buf.readUUID();
        int size = buf.readVarInt();
        if (size < 1 || size > 3) throw new IllegalArgumentException("Invalid card count");
        List<HexChoice> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            ResourceLocation id = buf.readResourceLocation();
            Component name = Component.literal(buf.readUtf());
            Component description = Component.literal(buf.readUtf());
            HexTier tier = HexTier.byId(buf.readUtf());
            list.add(new HexChoice(id, name, description, tier));
        }
        return new OpenSelectionPacket(round, list);
    }

    public static void handle(OpenSelectionPacket msg, Supplier<NetworkEvent.Context> ctx) {
        NetworkEvent.Context context = ctx.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> HexClient.openSelectionScreen(msg.round(), msg.choices())));
        context.setPacketHandled(true);
    }
}
