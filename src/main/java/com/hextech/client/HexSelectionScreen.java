package com.hextech.client;

import com.hextech.hex.HexChoice;
import com.hextech.network.HexNetwork;
import com.hextech.network.packet.CancelSelectionPacket;
import com.hextech.network.packet.SelectHexPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class HexSelectionScreen extends Screen {
    private final UUID round;
    private final List<HexChoice> choices;
    private final List<SelectionCard> cards = new ArrayList<>();
    private CardLayout layout;
    private CompoundTag snapshot;
    private boolean sent;

    public HexSelectionScreen(UUID round, List<HexChoice> choices) {
        super(Component.translatable("screen.hextech.selection"));
        this.round = round;
        this.choices = List.copyOf(choices);
    }

    @Override
    protected void init() {
        cards.clear();
        layout = CardLayout.fit(width, height, choices.size());
        for (int i = 0; i < choices.size(); i++) {
            HexChoice choice = choices.get(i);
            cards.add(addRenderableWidget(new SelectionCard(font, layout, i, choice, () -> select(choice))));
        }
        refresh();
    }

    private void refresh() {
        snapshot = HexClient.localData();
        for (int i = 0; i < cards.size(); i++) {
            cards.get(i).refresh(HexClient.stacks(choices.get(i).id()));
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (snapshot != HexClient.localData()) refresh();
        renderBackground(graphics);
        int y = layout.top();
        graphics.drawCenteredString(font, title, width / 2, y - 34, 0xFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("screen.hextech.selection.hint"),
                width / 2, y - 20, 0xAAAAAA);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void select(HexChoice choice) {
        if (sent) return;
        sent = true;
        HexNetwork.CHANNEL.sendToServer(new SelectHexPacket(round, choice.id()));
        onClose();
    }

    @Override
    public void removed() {
        if (!sent && minecraft != null && minecraft.getConnection() != null) {
            sent = true;
            HexNetwork.CHANNEL.sendToServer(new CancelSelectionPacket(round));
        }
        super.removed();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
