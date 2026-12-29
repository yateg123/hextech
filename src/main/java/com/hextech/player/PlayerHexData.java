package com.hextech.player;

import com.hextech.core.HexRegistry;
import com.hextech.hex.Hex;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** 候选随存档保存。窗口、轮次令牌和上次发送的属性仅在本次连接有效。 */
public class PlayerHexData {
    private final Map<ResourceLocation, Integer> hexes = new LinkedHashMap<>();
    private List<ResourceLocation> candidates = List.of();
    private int essence;
    private int pendingSelections;
    private int onlineTicks;
    private boolean firstReward = true;
    private long legacyLastTick;
    private BlockPos deathPos;

    private UUID round;
    PlayerStats lastSent;

    public Map<ResourceLocation, Integer> hexes() { return hexes; }
    public int stacksOf(ResourceLocation id) { return hexes.getOrDefault(id, 0); }
    public boolean has(ResourceLocation id) { return hexes.containsKey(id); }
    public void put(ResourceLocation id, int stacks) { hexes.put(id, stacks); }
    public int essence() { return essence; }
    public void setEssence(int value) { essence = Math.max(0, value); }
    public void addEssence(int delta) {
        setEssence((int) Math.min(Integer.MAX_VALUE, (long) essence + delta));
    }
    public int pendingSelections() { return pendingSelections; }
    public void setPendingSelections(int value) { pendingSelections = Math.max(0, value); }
    public BlockPos deathPos() { return deathPos; }
    public void setDeathPos(BlockPos pos) { deathPos = pos; }

    public int totalPowerCost() {
        int total = 0;
        for (var entry : hexes.entrySet()) {
            Hex hex = HexRegistry.getPlayerHex(entry.getKey()).orElse(null);
            if (hex != null) total += hex.powerCost() * entry.getValue();
        }
        return total;
    }

    public boolean canChoose(Hex hex) {
        return hex.infiniteStacks() || stacksOf(hex.id()) < hex.maxStacks();
    }

    public int remainingLevels() {
        int levels = 0;
        for (Hex hex : HexRegistry.playerHexes()) {
            if (hex.infiniteStacks()) return Integer.MAX_VALUE;
            levels += Math.max(0, hex.maxStacks() - stacksOf(hex.id()));
        }
        return levels;
    }

    public boolean canGrant(int limit) {
        return pendingSelections < limit && pendingSelections < remainingLevels();
    }

    public boolean grant(int limit) {
        if (!canGrant(limit)) return false;
        pendingSelections++;
        return true;
    }

    public List<ResourceLocation> candidates() { return candidates; }
    public void setCandidates(List<ResourceLocation> ids) { candidates = List.copyOf(ids); }
    public boolean inSelection() { return round != null; }
    public UUID beginRound() { return round = UUID.randomUUID(); }
    public boolean currentRound(UUID token) { return round != null && round.equals(token); }
    public void closeRound() { round = null; }

    /** 旧档的世界时间只在升级时折算一次。之后按本人的在线刻数累计。 */
    public boolean advanceTimer(long worldTick, int first, int interval) {
        if (legacyLastTick > 0) {
            firstReward = false;
            onlineTicks = (int) Math.min(interval, Math.max(0L, worldTick - legacyLastTick));
            legacyLastTick = 0;
        }
        int target = firstReward ? first : interval;
        if (onlineTicks < target) onlineTicks++;
        return onlineTicks >= target;
    }

    public void timerGranted() {
        firstReward = false;
        onlineTicks = 0;
    }

    public CompoundTag snapshot() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        hexes.forEach((id, stacks) -> {
            CompoundTag item = new CompoundTag();
            item.putString("id", id.toString());
            item.putInt("stacks", stacks);
            list.add(item);
        });
        tag.put("hexes", list);
        tag.putInt("essence", essence);
        tag.putInt("pendingSelections", pendingSelections);
        return tag;
    }

    public CompoundTag save() {
        CompoundTag tag = snapshot();
        tag.putInt("onlineTicks", onlineTicks);
        tag.putBoolean("firstReward", firstReward);
        if (legacyLastTick > 0) tag.putLong("lastTriggerTick", legacyLastTick);
        if (deathPos != null) tag.putLong("deathPos", deathPos.asLong());
        ListTag choices = new ListTag();
        for (ResourceLocation id : candidates) {
            CompoundTag item = new CompoundTag();
            item.putString("id", id.toString());
            choices.add(item);
        }
        tag.put("candidates", choices);
        return tag;
    }

    public void load(CompoundTag tag) {
        closeRound();
        lastSent = null;
        hexes.clear();
        ListTag list = tag.getList("hexes", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag item = list.getCompound(i);
            ResourceLocation id = ResourceLocation.tryParse(item.getString("id"));
            if (id == null) continue;
            Hex hex = HexRegistry.getPlayerHex(id).orElse(null);
            int n = Math.max(1, item.getInt("stacks"));
            hexes.put(id, hex != null && !hex.infiniteStacks() ? Math.min(n, hex.maxStacks()) : n);
        }
        setEssence(tag.getInt("essence"));
        setPendingSelections(tag.getInt("pendingSelections"));
        onlineTicks = Math.max(0, tag.getInt("onlineTicks"));
        firstReward = !tag.contains("firstReward") || tag.getBoolean("firstReward");
        legacyLastTick = tag.getLong("lastTriggerTick");
        deathPos = tag.contains("deathPos") ? BlockPos.of(tag.getLong("deathPos")) : null;
        List<ResourceLocation> saved = new ArrayList<>(3);
        ListTag choices = tag.getList("candidates", Tag.TAG_COMPOUND);
        for (int i = 0; pendingSelections > 0 && i < Math.min(choices.size(), 3); i++) {
            ResourceLocation id = ResourceLocation.tryParse(choices.getCompound(i).getString("id"));
            if (id != null && !saved.contains(id)) saved.add(id);
        }
        setCandidates(saved);
    }

    public void copyFrom(PlayerHexData old) {
        load(old.save());
    }
}
