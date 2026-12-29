package com.hextech.player;

import com.hextech.config.HexConfig;
import com.hextech.core.HexRegistry;
import com.hextech.hex.*;
import com.hextech.network.HexNetwork;
import com.hextech.network.packet.HexToastPacket;
import com.hextech.network.packet.OpenSelectionPacket;
import com.hextech.network.packet.SyncPlayerHexPacket;
import com.hextech.progress.HexEssence;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.network.PacketDistributor;

import java.util.List;
import java.util.UUID;

public final class HexSelectionManager {
    public static PlayerHexData getData(ServerPlayer player) {
        return player.getCapability(HexCapability.PLAYER_HEX)
                .orElseThrow(() -> new IllegalStateException("PlayerHexData capability missing"));
    }

    public static boolean tryTrigger(ServerPlayer player) {
        PlayerHexData data = getData(player);
        if (!data.grant(HexConfig.PENDING_LIMIT.get())) {
            HexReminder.notifyFull(player, data.remainingLevels() == 0);
            return false;
        }
        HexReminder.notifyAvailable(player);
        sync(player, data);
        return true;
    }

    /** 向旧档兼容。保留超过配置上限的有效次数，只剔除根本无卡可选的部分。 */
    private static void normalize(ServerPlayer player, PlayerHexData data) {
        int remaining = data.remainingLevels();
        if (data.pendingSelections() > remaining) {
            data.setPendingSelections(remaining);
            player.displayClientMessage(Component.literal(remaining == 0
                    ? "所有海克斯均已满层" : "待选次数已按剩余可选层数调整为 " + remaining), false);
        }
        if (data.pendingSelections() == 0) {
            data.setCandidates(List.of());
            data.closeRound();
        }
    }

    public static void restore(ServerPlayer player) {
        PlayerHexData data = getData(player);
        data.closeRound();
        normalize(player, data);
        HexEssence.redeem(player, data);
        refreshEffects(player, data);
        sync(player, data);
    }

    public static void reset(ServerPlayer player) {
        restore(player);
    }

    public static void open(ServerPlayer player) {
        PlayerHexData data = getData(player);
        if (!player.isAlive() || data.inSelection() || data.pendingSelections() == 0) return;
        normalize(player, data);
        if (data.pendingSelections() > 0) sendRound(player, data);
        else sync(player, data);
    }

    private static void sendRound(ServerPlayer player, PlayerHexData data) {
        List<Hex> cards = data.candidates().stream()
                .flatMap(id -> HexRegistry.getPlayerHex(id).stream())
                .filter(data::canChoose).toList();
        if (cards.isEmpty()) {
            cards = HexRoller.roll(player, data, 3, player.getRandom());
        }
        data.setCandidates(cards.stream().map(Hex::id).toList());
        if (cards.isEmpty()) {
            data.closeRound();
            normalize(player, data);
            sync(player, data);
            return;
        }
        List<HexChoice> choices = cards.stream()
                .map(h -> new HexChoice(h.id(), h.name(), h.description(), h.tier())).toList();
        HexNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new OpenSelectionPacket(data.beginRound(), choices));
    }

    public static void select(ServerPlayer player, UUID round, ResourceLocation id) {
        PlayerHexData data = getData(player);
        // 迟到的确认或取消都不能干扰下一轮，即使两轮有同一张牌。
        if (!data.currentRound(round)) return;
        data.closeRound();
        Hex hex = HexRegistry.getPlayerHex(id).orElse(null);
        if (!player.isAlive() || data.pendingSelections() <= 0 || !data.candidates().contains(id)
                || hex == null || !data.canChoose(hex)) {
            normalize(player, data);
            sync(player, data);
            return;
        }

        data.setCandidates(List.of());
        data.put(id, data.stacksOf(id) + 1);
        data.setPendingSelections(data.pendingSelections() - 1);
        HexInstance instance = new HexInstance(id, data.stacksOf(id));
        boolean active = !hex.isConditional() || hex.condition().test(player);
        HexEffectRegistry.get(hex.effectId()).ifPresent(effect -> {
            effect.onApply(player, instance);
            if (hex.isConditional()) effect.onConditionChanged(player, instance, active);
        });
        String text = hex.name().getString() + " · " + hex.description().getString().lines().findFirst().orElse("");
        if (!active) text += "（未激活）";
        HexNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new HexToastPacket(text, hex.tier().color()));

        normalize(player, data);
        HexEssence.redeem(player, data);
        if (data.pendingSelections() > 0) sendRound(player, data);
        sync(player, data);
    }

    public static void cancel(ServerPlayer player, UUID round) {
        PlayerHexData data = getData(player);
        if (data.currentRound(round)) {
            data.closeRound();
            sync(player, data);
        }
    }

    public static void clear(ServerPlayer player) {
        PlayerHexData data = getData(player);
        data.hexes().forEach((id, count) -> HexRegistry.getPlayerHex(id).ifPresent(hex ->
                HexEffectRegistry.get(hex.effectId()).ifPresent(effect ->
                        effect.onRemove(player, new HexInstance(id, count)))));
        data.hexes().clear();
        data.setEssence(0);
        data.setPendingSelections(0);
        data.setCandidates(List.of());
        data.closeRound();
        // 兼容旧版可能残留的永久属性。
        for (var attribute : List.of(Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.ARMOR,
                Attributes.MOVEMENT_SPEED, Attributes.ATTACK_SPEED, Attributes.JUMP_STRENGTH)) {
            var attr = player.getAttribute(attribute);
            if (attr == null) continue;
            for (var modifier : attr.getModifiers()) {
                if (modifier.getName().startsWith("hextech:")) attr.removeModifier(modifier.getId());
            }
        }
        player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
        sync(player, data);
    }

    public static void refreshEffects(ServerPlayer player, PlayerHexData data) {
        data.hexes().forEach((id, count) -> HexRegistry.getPlayerHex(id).ifPresent(hex ->
                HexEffectRegistry.get(hex.effectId()).ifPresent(effect -> {
                    var instance = new HexInstance(id, count);
                    if (hex.isConditional()) {
                        effect.onConditionChanged(player, instance, hex.condition().test(player));
                    }
                    effect.onTick(player, instance);
                })));
        if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
    }

    public static void syncIfChanged(ServerPlayer player, PlayerHexData data) {
        PlayerStats stats = PlayerStats.read(player);
        if (!stats.equals(data.lastSent)) sendSnapshot(player, data, stats);
    }

    public static void sync(ServerPlayer player, PlayerHexData data) {
        sendSnapshot(player, data, PlayerStats.read(player));
    }

    private static void sendSnapshot(ServerPlayer player, PlayerHexData data, PlayerStats stats) {
        data.lastSent = stats;
        HexNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new SyncPlayerHexPacket(data.snapshot(), stats.attack(), stats.health(), stats.armor(),
                        stats.speed(), stats.attackSpeed()));
    }

    private HexSelectionManager() {}
}
