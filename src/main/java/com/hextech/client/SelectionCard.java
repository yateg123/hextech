package com.hextech.client;

import com.hextech.core.HexTier;
import com.hextech.hex.HexChoice;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/** 直接使用当前资源包中的原版物品模型。 */
final class SelectionCard extends AbstractButton {
    private record Paint(int name, int edge, int top, int base, int story, int band) {}

    private static final Paint SILVER = new Paint(0xC9E6FF, 0xFF89AACB, 0xFF233044, 0xFF141A29, 0xB9CADE, 0xFF233044);
    private static final Paint GOLD = new Paint(0xFFDA60, 0xFFDEA44C, 0xFF402E20, 0xFF231B1B, 0xDBC498, 0xFF412F22);
    private static final Paint PRISM = new Paint(0xF0B3FF, 0xFFC589EC, 0xFF342240, 0xFF1E172D, 0xCFB5DF, 0xFF402B53);
    private final Font font;
    private final HexChoice choice;
    private final Paint paint;
    private final Runnable choose;
    private final ItemStack icon;
    private final Component tier;
    private CardText text;
    private List<Component> quote;

    SelectionCard(Font font, CardLayout layout, int index, HexChoice choice, Runnable choose) {
        super(layout.x(index), layout.top(), layout.width(), layout.height(), choice.name());
        this.font = font;
        this.choice = choice;
        this.choose = choose;
        this.icon = new ItemStack(switch (choice.id().getPath()) {
            case "swift" -> Items.FEATHER;
            case "glass_cannon" -> Items.END_CRYSTAL;
            case "greed" -> Items.EMERALD;
            case "sharp" -> Items.IRON_SWORD;
            case "tough" -> Items.IRON_CHESTPLATE;
            case "fast" -> Items.SUGAR;
            case "vampire" -> Items.GOLDEN_APPLE;
            case "diamond_blade" -> Items.DIAMOND_SWORD;
            case "two_jump" -> Items.RABBIT_FOOT;
            case "berserk" -> Items.BLAZE_POWDER;
            default -> Items.ENCHANTED_BOOK;
        });
        this.tier = Component.literal(choice.tier().displayName());
        this.paint = switch (choice.tier()) {
            case SILVER -> SILVER;
            case GOLD -> GOLD;
            case PRISMA -> PRISM;
        };
    }

    void refresh(int stacks) {
        text = CardText.of(choice, stacks);
        String line = text.story();
        int comma = line.indexOf('，');
        if (comma > 0 && font.width(line) * scale() > width - 14) {
            quote = List.of(Component.literal(line.substring(0, comma + 1)),
                    Component.literal(line.substring(comma + 1)));
        } else {
            quote = List.of(Component.literal(line));
        }
        setMessage(tier.copy().append(" ").append(choice.name()).append("，").append(text.first())
                .append("，").append(text.second()).append("，").append(text.level()));
    }

    @Override
    public void onPress() {
        choose.run();
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput out) {
        defaultButtonNarrationText(out);
    }

    private float scale() {
        return Math.max(1f, height / 188f);
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float tick) {
        boolean selected = isHoveredOrFocused();
        int x = getX(), y = getY(), cx = x + width / 2;
        int pixel = Math.max(1, height / 165);
        int band = y + Math.round(height * .88f);
        int edge = selected ? 0xFFFFF7D9 : paint.edge();
        int low = !selected && choice.tier() == HexTier.PRISMA ? 0xFF8DCEF2 : edge;
        frame(g, x, y, width, height, pixel, 0xFF0B0912, 0xFF0B0912);
        frame(g, x + pixel, y + pixel, width - pixel * 2, height - pixel * 2, pixel, edge, low);
        int pad = pixel * 2;
        frame(g, x + pad, y + pad, width - pad * 2, height - pad * 2, pixel,
                selected ? paint.band() : paint.top(), paint.base());
        g.fill(x + pad + 1, band, x + width - pad - 1, y + height - pad - 1, paint.band());
        g.fill(x + pad, band, x + width - pad, band + 1, 0x68000000 | (paint.name() & 0xFFFFFF));
        if (selected) g.fill(x + pad, y + pad, x + width - pad, y + height - pad, 0x12FFFFFF);

        float size = scale();
        int header = y + Math.round(height * .069f);
        int line = width / 4, inset = width / 7;
        int accent = 0x56000000 | paint.name();
        g.fill(cx - line, header, cx - inset, header + 1, accent);
        g.fill(cx + inset, header, cx + line, header + 1, accent);
        centered(g, font, tier, cx, header, width / 3, size, paint.name());
        int side = Math.round(height * .22f);
        drawIcon(g, cx - side / 2, y + Math.round(height * .124f) - (selected ? 2 : 0), side);
        centered(g, font, choice.name(), cx, y + Math.round(height * .415f), width - 12, size * 1.65f, paint.name());
        boolean single = text.second().getString().isEmpty();
        centered(g, font, text.first(), cx, y + Math.round(height * (single ? .58f : .54f)),
                width - 12, size * 1.08f, 0xFAF7F2);
        if (!single) centered(g, font, text.second(), cx, y + Math.round(height * .625f), width - 12, size, 0xFAF7F2);
        int rule = y + Math.round(height * .704f);
        g.fill(x + inset, rule, x + width - inset, rule + 1, 0x50000000 | (paint.name() & 0xFFFFFF));
        int step = Math.round(size * 11);
        int start = y + Math.round(height * .79f) - (quote.size() - 1) * step / 2;
        for (int i = 0; i < quote.size(); i++) {
            centered(g, font, quote.get(i), cx, start + step * i, width - 12, size, paint.story());
        }
        centered(g, font, text.level(), cx, band + (y + height - band) / 2, width - 10, size, paint.name());
    }

    /** 两级切角，所有尺寸都用同一套 GUI 逻辑坐标。 */
    private static void frame(GuiGraphics g, int x, int y, int w, int h, int p, int top, int bottom) {
        g.fill(x + p * 2, y, x + w - p * 2, y + p, top);
        g.fill(x + p, y + p, x + w - p, y + p * 2, top);
        g.fillGradient(x, y + p * 2, x + w, y + h - p * 2, top, bottom);
        g.fill(x + p, y + h - p * 2, x + w - p, y + h - p, bottom);
        g.fill(x + p * 2, y + h - p, x + w - p * 2, y + h, bottom);
    }

    private void drawIcon(GuiGraphics g, int x, int y, int size) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(size / 16f, size / 16f, 1f);
        g.renderItem(icon, 0, 0);
        g.pose().popPose();
    }

    /** 以实际字体宽度限制每行，适配 Unicode 字体、资源包及 GUI 缩放。 */
    static void centered(GuiGraphics g, Font font, Component line, int cx, int cy, int limit, float scale, int color) {
        int length = font.width(line);
        if (length == 0 || limit <= 0) return;
        float fit = Math.min(scale, (float) limit / (length + 1));
        g.pose().pushPose();
        g.pose().translate(Math.round(cx - length * fit / 2), Math.round(cy - font.lineHeight * fit / 2), 0);
        g.pose().scale(fit, fit, 1f);
        g.drawString(font, line, 0, 0, color, true);
        g.pose().popPose();
    }
}
