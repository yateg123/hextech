package com.hextech.player;

import com.hextech.config.HexConfig;
import com.hextech.core.HexRegistry;
import com.hextech.hex.Hex;
import com.hextech.hex.HexChoice;
import com.hextech.hex.HexEffectRegistry;
import com.hextech.hex.HexInstance;
import com.hextech.hex.HexRoller;
import com.hextech.network.HexNetwork;
import com.hextech.network.packet.HexToastPacket;
import com.hextech.network.packet.OpenSelectionPacket;
import com.hextech.network.packet.SyncPlayerHexPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 触发、打开、选择、关闭。
 *
 * <p>一次打开可连续选完所有待选名额；关闭时按“会话”结算无敌。</p>
 */
public final class HexSelectionManager {

    private static final Map<UUID, List<ResourceLocation>> CANDIDATES = new ConcurrentHashMap<>();

    public static PlayerHexData getData(ServerPlayer player) {
        return player.getCapability(HexCapability.PLAYER_HEX)
                .orElseThrow(() -> new IllegalStateException("PlayerHexData capability missing"));
    }

    public static void tryTrigger(ServerPlayer player) {
        PlayerHexData data = getData(player);
        if (data.pendingSelections() >= HexConfig.PENDING_LIMIT.get()) {
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal("待选海克斯已满，按 H 选择"),
                    true
            );
            return;
        }
        data.addPendingSelection();
        HexReminder.notifyAvailable(player);
        sync(player, data);
    }

    /** 强制清空“正在选择”状态和冷却，用于卡死兜底。 */
    public static void reset(ServerPlayer player) {
        PlayerHexData data = getData(player);
        data.setInSelection(false);
        data.setSelectionCooldownUntil(0);
        player.setInvulnerable(false);
        sync(player, data);
    }

    public static void open(ServerPlayer player) {
        PlayerHexData data = getData(player);
        if (data.pendingSelections() <= 0 || data.inSelection()) {
            return;
        }

        data.setInSelection(true);

        List<ResourceLocation> cached = CANDIDATES.get(player.getUUID());
        if (cached != null && !cached.isEmpty()) {
            sendCached(player, cached);
        } else {
            sendRound(player, data);
        }
    }

    private static void sendCached(ServerPlayer player, List<ResourceLocation> ids) {
        List<HexChoice> choices = new ArrayList<>();
        for (ResourceLocation id : ids) {
            HexRegistry.getPlayerHex(id).ifPresent(hex ->
                    choices.add(new HexChoice(hex.id(), hex.name(), hex.description(), hex.tier())));
        }
        if (choices.isEmpty()) {
            CANDIDATES.remove(player.getUUID());
            sendRound(player, getData(player));
            return;
        }
        HexNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new OpenSelectionPacket(choices)
        );
    }

    private static void sendRound(ServerPlayer player, PlayerHexData data) {
        List<Hex> rolled = HexRoller.roll(player, data, 3, player.getRandom());
        if (rolled.isEmpty()) {
            finish(player, data, false);
            return;
        }

        List<ResourceLocation> ids = new ArrayList<>();
        List<HexChoice> choices = new ArrayList<>();
        for (Hex hex : rolled) {
            ids.add(hex.id());
            choices.add(new HexChoice(hex.id(), hex.name(), hex.description(), hex.tier()));
        }
        CANDIDATES.put(player.getUUID(), ids);

        HexNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new OpenSelectionPacket(choices)
        );
    }

    public static void select(ServerPlayer player, ResourceLocation hexId) {
        PlayerHexData data = getData(player);
        List<ResourceLocation> candidates = CANDIDATES.get(player.getUUID());
        if (candidates == null || !candidates.contains(hexId) || !data.inSelection()) {
            return;
        }

        Optional<Hex> hexOpt = HexRegistry.getPlayerHex(hexId);
        if (hexOpt.isEmpty()) {
            return;
        }
        Hex hex = hexOpt.get();
        if (hex.maxStacks() > 0 && data.stacksOf(hexId) >= hex.maxStacks()) {
            return;
        }

        data.put(hexId, data.stacksOf(hexId) + 1);
        data.setPendingSelections(data.pendingSelections() - 1);

        HexEffectRegistry.get(hex.effectId()).ifPresent(effect ->
                effect.onApply(player, new HexInstance(hexId, data.stacksOf(hexId))));

        HexNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new HexToastPacket(
                        hex.name().getString() + " · " + firstLine(hex.description().getString()),
                        hex.tier().color())
        );

        if (data.pendingSelections() > 0) {
            sendRound(player, data);
        } else {
            finish(player, data, true);
        }
        sync(player, data);
    }

    private static String firstLine(String text) {
        int idx = text.indexOf('\n');
        return idx < 0 ? text : text.substring(0, idx);
    }

    /** 取消当前会话（未选择任何一项）。 */
    public static void cancel(ServerPlayer player) {
        PlayerHexData data = getData(player);
        if (!data.inSelection()) {
            return;
        }
        finish(player, data, false);
        sync(player, data);
    }

    private static void finish(ServerPlayer player, PlayerHexData data, boolean selected) {
        if (selected) {
            CANDIDATES.remove(player.getUUID());
        }
        data.setInSelection(false);
        player.setInvulnerable(false);
        data.setInvulnerableUntil(0);
        data.setSelectionCooldownUntil(0);
    }

    /** 清空玩家的所有海克斯（测试用）。 */
    public static void clear(ServerPlayer player) {
        PlayerHexData data = getData(player);
        for (var entry : new ArrayList<>(data.hexes().entrySet())) {
            HexRegistry.getPlayerHex(entry.getKey()).ifPresent(hex ->
                    HexEffectRegistry.get(hex.effectId()).ifPresent(effect ->
                            effect.onRemove(player, new HexInstance(hex.id(), entry.getValue()))));
        }
        data.hexes().clear();
        data.setEssence(0);
        data.setPendingSelections(0);
        data.setInSelection(false);
        data.setInvulnerableUntil(0);
        data.setSelectionCooldownUntil(0);
        player.setInvulnerable(false);
        removeAllHextechModifiers(player);
        sync(player, data);
    }

    /**
     * 兜底：移除玩家身上所有名字以 hextech: 开头的属性修改器。
     */
    private static void removeAllHextechModifiers(ServerPlayer player) {
        var attributes = new net.minecraft.world.entity.ai.attributes.Attribute[]{
                net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH,
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,
                net.minecraft.world.entity.ai.attributes.Attributes.ARMOR,
                net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED,
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED,
                net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH
        };
        for (var attribute : attributes) {
            var instance = player.getAttribute(attribute);
            if (instance == null) {
                continue;
            }
            for (var modifier : new ArrayList<>(instance.getModifiers())) {
                if (modifier.getName().startsWith("hextech:")) {
                    instance.removeModifier(modifier.getId());
                }
            }
        }
        player.setHealth(Math.min(player.getHealth(), player.getMaxHealth()));
    }

    public static void sync(ServerPlayer player, PlayerHexData data) {
        HexNetwork.CHANNEL.send(
                PacketDistributor.PLAYER.with(() -> player),
                new SyncPlayerHexPacket(
                        data.save(),
                        player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE),
                        player.getMaxHealth(),
                        player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR),
                        player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED),
                        player.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED))
        );
    }

    private HexSelectionManager() {
    }
}
