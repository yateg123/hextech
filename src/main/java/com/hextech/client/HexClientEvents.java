package com.hextech.client;

import com.hextech.HexTech;
import com.hextech.network.HexNetwork;
import com.hextech.network.packet.OpenRequestPacket;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 客户端按键处理。
 */
@Mod.EventBusSubscriber(modid = HexTech.MODID, value = Dist.CLIENT)
public final class HexClientEvents {

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        while (HexKeybinds.OPEN.consumeClick()) {
            HexNetwork.CHANNEL.sendToServer(new OpenRequestPacket());
        }
    }

    private HexClientEvents() {
    }
}
