package com.hextech.client;

import com.hextech.HexTech;
import com.hextech.core.HexRegistry;
import com.hextech.config.HexClientConfig;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = HexTech.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class HexStatusOverlay {
    private record Owned(String text, int color) {}
    private static final List<Owned> owned = new ArrayList<>();
    private static final String[] LABELS = {"最大生命", "攻击", "护甲", "移速", "攻速"};
    private static final StatPulse[] stats = new StatPulse[LABELS.length];

    static {
        for (int i = 0; i < stats.length; i++) stats[i] = new StatPulse();
    }

    @SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("hextech_status", HexStatusOverlay::render);
    }

    static void clear() {
        owned.clear();
        for (StatPulse stat : stats) stat.reset();
    }

    static void update(Map<ResourceLocation, Integer> levels, double health, double attack,
                       double armor, double speed, double attackSpeed) {
        long now = Util.getMillis();
        stats[0].accept(health, now);
        stats[1].accept(attack, now);
        stats[2].accept(armor, now);
        stats[3].accept(speed, now);
        stats[4].accept(attackSpeed, now);
        owned.clear();
        levels.forEach((id, stacks) -> HexRegistry.getPlayerHex(id).ifPresent(hex -> {
            var name = hex.name().getString() + (stacks > 1 ? " ×" + stacks : "");
            owned.add(new Owned(name, hex.tier().color()));
        }));
    }

    static void toggle() {
        boolean visible = !HexClientConfig.SHOW_LEFT_HUD.get();
        HexClientConfig.SHOW_LEFT_HUD.set(visible);
        HexClientConfig.SPEC.save();
        // 主动关闭面板期间的属性变化不在重新打开时回放。
        for (StatPulse stat : stats) stat.skip();
    }

    private static void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !mc.player.isAlive() || mc.player.isSpectator()
                || mc.screen != null || mc.options.hideGui || mc.options.renderDebug
                || !HexClientConfig.SHOW_LEFT_HUD.get() || stats[0].value().isEmpty()) return;

        Font font = gui.getFont();
        long now = Util.getMillis();
        int valueX = font.width(LABELS[0]) + 6;
        int widest = valueX + 64;
        for (StatPulse stat : stats) {
            stat.display(now);
            int w = font.width(stat.value());
            if (!stat.change().isEmpty()) w += 4 + font.width(stat.change());
            widest = Math.max(widest, valueX + w);
        }
        int bottom = 66 + (owned.isEmpty() ? 0 : 19 + 11 * owned.size());
        int top = Math.max(9, Math.min(40, height - bottom - 43));
        float scale = Math.min(1f, Math.min((width * .4f - 9) / widest, (height - top - 43f) / bottom));
        if (scale <= 0) return;

        g.pose().pushPose();
        g.pose().translate(8, top, 0);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, "属性", 0, 0, 0xFFD700, true);
        for (int i = 0; i < stats.length; i++) {
            g.drawString(font, LABELS[i], 0, 12 + i * 11, 0xFFFFFF, true);
        }
        // 数字只描字形，不给面板或文字行填充底色。
        float edge = Math.max(.5f, (float)(1 / (mc.getWindow().getGuiScale() * scale)));
        for (int i = 0; i < stats.length; i++) {
            StatPulse stat = stats[i];
            int y = 12 + i * 11;
            number(g, font, stat.value(), valueX, y, StatPulse.NORMAL, edge);
            if (!stat.change().isEmpty()) {
                number(g, font, stat.change(), valueX + font.width(stat.value()) + 4,
                        y, stat.changeColor(), edge);
            }
        }
        g.flush();
        if (!owned.isEmpty()) {
            g.drawString(font, "已选海克斯", 0, 73, 0xFFD700, true);
            for (int i = 0; i < owned.size(); i++) {
                Owned item = owned.get(i);
                g.drawString(font, item.text(), 0, 85 + i * 11, item.color(), true);
            }
        }
        g.pose().popPose();
    }

    private static void number(GuiGraphics g, Font font, String text, int x, int y, int color, float edge) {
        var pose = g.pose().last().pose();
        var buffers = g.bufferSource();
        for (int i = 0; i < 4; i++) {
            float dx = i == 0 ? -edge : i == 1 ? edge : 0;
            float dy = i == 2 ? -edge : i == 3 ? edge : 0;
            font.drawInBatch(text, x + dx, y + dy, 0xD8FFFFFF, false, pose, buffers,
                    Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        }
        font.drawInBatch(text, x, y, color, false, pose, buffers, Font.DisplayMode.NORMAL,
                0, LightTexture.FULL_BRIGHT);
    }

    private HexStatusOverlay() {}
}
