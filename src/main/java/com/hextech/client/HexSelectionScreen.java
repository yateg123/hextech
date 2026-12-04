package com.hextech.client;

import com.hextech.hex.HexChoice;
import com.hextech.network.HexNetwork;
import com.hextech.network.packet.CancelSelectionPacket;
import com.hextech.network.packet.SelectHexPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * 三选一界面：三张品质配色卡片，宽度自适应屏幕。
 */
public class HexSelectionScreen extends Screen {

    private static final int MIN_CARD_W = 120;
    private static final int MAX_CARD_W = 200;
    private static final int CARD_H = 170;
    private static final int GAP = 16;

    private final List<HexChoice> choices;
    private int cardW = MAX_CARD_W;
    private int cardH = CARD_H;
    private boolean selected;

    public HexSelectionScreen(List<HexChoice> choices) {
        super(Component.translatable("screen.hextech.selection"));
        this.choices = choices;
    }

    @Override
    protected void init() {
        int count = Math.max(1, choices.size());
        int available = this.width - 60;
        cardW = Math.max(MIN_CARD_W, Math.min(MAX_CARD_W, (available - GAP * (count - 1)) / count));
        cardH = CARD_H;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        int totalW = choices.size() * cardW + (choices.size() - 1) * GAP;
        int startX = (this.width - totalW) / 2;
        int y = this.height / 2 - cardH / 2;

        graphics.drawCenteredString(this.font, this.title, this.width / 2, y - 34, 0xFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.translatable("screen.hextech.selection.hint"),
                this.width / 2, y - 20, 0xAAAAAA);

        for (int i = 0; i < choices.size(); i++) {
            int x = startX + i * (cardW + GAP);
            boolean hover = mouseX >= x && mouseX <= x + cardW && mouseY >= y && mouseY <= y + cardH;
            drawCard(graphics, choices.get(i), x, y, hover);
        }
    }

    private void drawCard(GuiGraphics graphics, HexChoice choice, int x, int y, boolean hover) {
        int tierColor = choice.tier().color();

        graphics.fill(x, y, x + cardW, y + cardH, choice.tier().bgColor());
        graphics.fill(x, y, x + cardW, y + 30, (tierColor & 0x00FFFFFF) | 0x70000000);
        graphics.renderOutline(x, y, cardW, cardH, tierColor);
        if (hover) {
            graphics.renderOutline(x - 2, y - 2, cardW + 4, cardH + 4, 0xFFFFFFFF);
        }

        graphics.drawCenteredString(this.font, choice.name(), x + cardW / 2, y + 9, 0xFFFFFF);
        graphics.drawCenteredString(this.font, choice.tier().displayName(), x + cardW / 2, y + 34, tierColor);
        graphics.fill(x + 12, y + 48, x + cardW - 12, y + 49, 0x50FFFFFF);
        graphics.drawWordWrap(this.font, choice.description(), x + 12, y + 58, cardW - 24, 0xFFD8D8D8);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int totalW = choices.size() * cardW + (choices.size() - 1) * GAP;
        int startX = (this.width - totalW) / 2;
        int y = this.height / 2 - cardH / 2;

        for (int i = 0; i < choices.size(); i++) {
            int x = startX + i * (cardW + GAP);
            if (mouseX >= x && mouseX <= x + cardW && mouseY >= y && mouseY <= y + cardH) {
                selected = true;
                HexNetwork.CHANNEL.sendToServer(new SelectHexPacket(choices.get(i).id()));
                this.onClose();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        if (!selected) {
            HexNetwork.CHANNEL.sendToServer(new CancelSelectionPacket());
        }
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
