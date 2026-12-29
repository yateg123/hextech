package com.hextech.client;

import com.hextech.HexTech;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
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
    private static boolean hudKeyHeld;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        var mc = Minecraft.getInstance();
        boolean inGame = mc.player != null && mc.player.isAlive() && mc.screen == null && mc.getConnection() != null;
        var toggle = HexKeybinds.TOGGLE_LEFT_HUD;
        if (!toggle.isDown()) hudKeyHeld = false;
        while (toggle.consumeClick()) {
            if (inGame && !hudKeyHeld) {
                HexStatusOverlay.toggle();
                hudKeyHeld = true;
            }
        }
        while (HexKeybinds.OPEN.consumeClick()) {
            if (inGame) {
                HexNetwork.CHANNEL.sendToServer(new OpenRequestPacket());
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerReplaced(ClientPlayerNetworkEvent.Clone event) {
        // 等重生或跨维度后的第一份同步建立新基准，避免把换实体显示为增减益。
        HexStatusOverlay.clear();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        hudKeyHeld = false;
        HexClient.disconnect();
    }

    private HexClientEvents() {
    }
}
