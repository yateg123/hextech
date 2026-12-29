package com.hextech.client;

import com.hextech.HexTech;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * HUD 提醒层：显示“可用海克斯：N”。
 */
@Mod.EventBusSubscriber(modid = HexTech.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class HexReminderOverlay {

    @SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("hextech_reminder", HexReminderOverlay::render);
    }

    private static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        var data = HexClient.localData();
        int pending = data.getInt("pendingSelections");
        if (pending <= 0) {
            return;
        }
        String text = "海克斯可用：" + pending + "  [" + HexKeybinds.OPEN.getTranslatedKeyMessage().getString() + "]";
        int x = width - 8 - gui.getFont().width(text);
        graphics.drawString(gui.getFont(), text, x, 8, 0xFFD700, true);
    }

    private HexReminderOverlay() {
    }
}
