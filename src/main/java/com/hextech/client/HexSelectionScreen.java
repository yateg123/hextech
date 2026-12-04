package com.hextech.client;

import com.hextech.hex.HexChoice;
import com.hextech.network.HexNetwork;
import com.hextech.network.packet.SelectHexPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * 三选一界面：三张品质配色卡片。
 */
public class HexSelectionScreen extends Screen {

    private static final int CARD_W = 200;
    private static final int CARD_H = 170;
    private static final int GAP = 20;

    private final List<HexChoice> choices;

    public HexSelectionScreen(List<HexChoice> choices) {
        super(Component.translatable("screen.hextech.selection"));
        this.choices = choices;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        int totalW = choices.size() * CARD_W + (choices.size() - 1) * GAP;
        int startX = (this.width - totalW) / 2;
        int y = this.height / 2 - CARD_H / 2;

        graphics.drawCenteredString(this.font, this.title, this.width / 2, y - 34, 0xFFFFFF);
        graphics.drawCenteredString(this.font,
                Component.translatable("screen.hextech.selection.hint"),
                this.width / 2, y - 20, 0xAAAAAA);

        for (int i = 0; i < choices.size(); i++) {
            int x = startX + i * (CARD_W + GAP);
            boolean hover = mouseX >= x && mouseX <= x + CARD_W && mouseY >= y && mouseY <= y + CARD_H;
            drawCard(graphics, choices.get(i), x, y, hover);
        }
    }

    private void drawCard(GuiGraphics graphics, HexChoice choice, int x, int y, boolean hover) {
        int tierColor = choice.tier().color();

        graphics.fill(x, y, x + CARD_W, y + CARD_H, choice.tier().bgColor());
        graphics.fill(x, y, x + CARD_W, y + 30, (tierColor & 0x00FFFFFF) | 0x70000000);
        graphics.renderOutline(x, y, CARD_W, CARD_H, tierColor);
        if (hover) {
            graphics.renderOutline(x - 2, y - 2, CARD_W + 4, CARD_H + 4, 0xFFFFFFFF);
        }

        graphics.drawCenteredString(this.font, choice.name(), x + CARD_W / 2, y + 9, 0xFFFFFF);
        graphics.drawCenteredString(this.font, choice.tier().displayName(), x + CARD_W / 2, y + 34, tierColor);
        graphics.fill(x + 14, y + 48, x + CARD_W - 14, y + 49, 0x50FFFFFF);
        graphics.drawWordWrap(this.font, choice.description(), x + 14, y + 58, CARD_W - 28, 0xFFD8D8D8);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int totalW = choices.size() * CARD_W + (choices.size() - 1) * GAP;
        int startX = (this.width - totalW) / 2;
        int y = this.height / 2 - CARD_H / 2;

        for (int i = 0; i < choices.size(); i++) {
            int x = startX + i * (CARD_W + GAP);
            if (mouseX >= x && mouseX <= x + CARD_W && mouseY >= y && mouseY <= y + CARD_H) {
                HexNetwork.CHANNEL.sendToServer(new SelectHexPacket(choices.get(i).id()));
                this.onClose();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
