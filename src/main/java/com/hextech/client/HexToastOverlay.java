package com.hextech.client;

import com.hextech.HexTech;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 属性变化提示：经验条上方，出现后淡出。
 */
@Mod.EventBusSubscriber(modid = HexTech.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class HexToastOverlay {

    @SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("hextech_toast", HexToastOverlay::render);
    }

    private static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        float alpha = HexClient.toastAlpha();
        if (alpha < 4f / 255f || Minecraft.getInstance().screen instanceof HexSelectionScreen) {
            return;
        }
        String text = HexClient.toastText();
        if (text == null || text.isEmpty()) {
            return;
        }
        int a = ((int) (alpha * 255f)) << 24;
        int color = a | (HexClient.toastColor() & 0x00FFFFFF);
        int y = height - 62;
        graphics.drawCenteredString(gui.getFont(), text, width / 2, y, color);
    }

    private HexToastOverlay() {
    }
}
