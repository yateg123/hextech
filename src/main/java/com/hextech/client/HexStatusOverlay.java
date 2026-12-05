package com.hextech.client;

import com.hextech.HexTech;
import com.hextech.core.HexRegistry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 左侧角色面板：透明背景，文字列出已选海克斯。
 */
@Mod.EventBusSubscriber(modid = HexTech.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class HexStatusOverlay {

    @SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("hextech_status", HexStatusOverlay::render);
    }

    private static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        CompoundTag data = HexClient.localData();
        ListTag list = data.getList("hexes", Tag.TAG_COMPOUND);
        if (list.isEmpty()) {
            return;
        }

        int x = 8;
        int y = 40;
        graphics.drawString(gui.getFont(), "已选海克斯", x, y, 0xFFD700, true);
        y += 12;

        for (int i = 0; i < list.size() && i < 12; i++) {
            CompoundTag entry = list.getCompound(i);
            ResourceLocation id = new ResourceLocation(entry.getString("id"));
            int stacks = Math.max(1, entry.getInt("stacks"));
            var hex = HexRegistry.getPlayerHex(id).orElse(null);
            if (hex == null) {
                continue;
            }
            String line = hex.name().getString() + (stacks > 1 ? " x" + stacks : "");
            graphics.drawString(gui.getFont(), line, x, y, hex.tier().color(), true);
            y += 11;
        }
    }

    private HexStatusOverlay() {
    }
}
