package com.hextech.client;

import com.hextech.network.HexNetwork;
import com.hextech.network.packet.SelectHexPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * 三选一界面。
 *
 * <p>Phase 1 用按钮实现，后续可替换为卡片式渲染。</p>
 */
public class HexSelectionScreen extends Screen {

    private final List<ResourceLocation> candidates;
    private final long deadline;

    public HexSelectionScreen(List<ResourceLocation> candidates, long deadline) {
        super(Component.translatable("screen.hextech.selection"));
        this.candidates = candidates;
        this.deadline = deadline;
    }

    @Override
    protected void init() {
        int count = candidates.size();
        int buttonWidth = 180;
        int totalWidth = count * buttonWidth + (count - 1) * 10;
        int startX = (this.width - totalWidth) / 2;
        int y = this.height / 2 - 10;

        for (int i = 0; i < count; i++) {
            ResourceLocation id = candidates.get(i);
            int x = startX + i * (buttonWidth + 10);
            this.addRenderableWidget(Button.builder(
                    Component.literal(id.getPath()),
                    button -> select(id)
            ).bounds(x, y, buttonWidth, 24).build());
        }
    }

    private void select(ResourceLocation id) {
        HexNetwork.CHANNEL.sendToServer(new SelectHexPacket(id));
        this.onClose();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 40, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
