package com.hextech.client;

import com.hextech.HexTech;
import com.hextech.core.HexRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 左侧面板：玩家当前属性 + 已选海克斯，透明背景纯文字。
 */
@Mod.EventBusSubscriber(modid = HexTech.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class HexStatusOverlay {

    @SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("hextech_status", HexStatusOverlay::render);
    }

    private static void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        int x = 8;
        int y = 40;

        graphics.drawString(gui.getFont(), "属性", x, y, 0xFFD700, true);
        y += 12;
        y = stat(graphics, gui, "生命", player.getAttributeValue(Attributes.MAX_HEALTH), x, y, 0xFF6A6A);
        y = stat(graphics, gui, "攻击", player.getAttributeValue(Attributes.ATTACK_DAMAGE), x, y, 0xFFAA55);
        y = stat(graphics, gui, "护甲", player.getAttributeValue(Attributes.ARMOR), x, y, 0xAAAAAA);
        y = stat(graphics, gui, "移速", player.getAttributeValue(Attributes.MOVEMENT_SPEED), x, y, 0x55AAFF);
        y = stat(graphics, gui, "攻速", player.getAttributeValue(Attributes.ATTACK_SPEED), x, y, 0x55FFAA);

        CompoundTag data = HexClient.localData();
        ListTag list = data.getList("hexes", Tag.TAG_COMPOUND);
        if (list.isEmpty()) {
            return;
        }

        y += 6;
        graphics.drawString(gui.getFont(), "已选海克斯", x, y, 0xFFD700, true);
        y += 12;
        for (int i = 0; i < list.size() && i < 10; i++) {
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

    private static int stat(GuiGraphics graphics, ForgeGui gui, String label, double value, int x, int y, int color) {
        graphics.drawString(gui.getFont(), label + " " + String.format("%.1f", value), x, y, color, true);
        return y + 11;
    }

    private HexStatusOverlay() {
    }
}
