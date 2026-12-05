package com.hextech.player;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 玩家侧持久化数据。
 */
public class PlayerHexData {

    private final Map<ResourceLocation, Integer> hexes = new LinkedHashMap<>();
    private int essence;
    private int pendingSelections;
    private long lastTriggerTick;
    private boolean inSelection;
    private long selectionCooldownUntil;
    private long invulnerableUntil;
    private BlockPos deathPos;

    public Map<ResourceLocation, Integer> hexes() {
        return hexes;
    }

    public Collection<ResourceLocation> hexIds() {
        return hexes.keySet();
    }

    public int stacksOf(ResourceLocation id) {
        return hexes.getOrDefault(id, 0);
    }

    public boolean has(ResourceLocation id) {
        return hexes.containsKey(id);
    }

    public void put(ResourceLocation id, int stacks) {
        hexes.put(id, stacks);
    }

    public void remove(ResourceLocation id) {
        hexes.remove(id);
    }

    public int essence() {
        return essence;
    }

    /** 已选海克斯的总强度点数，用于怪物强度缩放。 */
    public int totalPowerCost() {
        int total = 0;
        for (var entry : hexes.entrySet()) {
            var hex = com.hextech.core.HexRegistry.getPlayerHex(entry.getKey()).orElse(null);
            if (hex != null) {
                total += hex.powerCost() * entry.getValue();
            }
        }
        return total;
    }

    public void setEssence(int essence) {
        this.essence = Math.max(0, essence);
    }

    public void addEssence(int delta) {
        this.essence = Math.max(0, this.essence + delta);
    }

    public int pendingSelections() {
        return pendingSelections;
    }

    public void setPendingSelections(int value) {
        this.pendingSelections = Math.max(0, value);
    }

    public void addPendingSelection() {
        this.pendingSelections++;
    }

    public long lastTriggerTick() {
        return lastTriggerTick;
    }

    public void setLastTriggerTick(long tick) {
        this.lastTriggerTick = tick;
    }

    public boolean inSelection() {
        return inSelection;
    }

    public void setInSelection(boolean value) {
        this.inSelection = value;
    }

    public long selectionCooldownUntil() {
        return selectionCooldownUntil;
    }

    public void setSelectionCooldownUntil(long value) {
        this.selectionCooldownUntil = value;
    }

    public long invulnerableUntil() {
        return invulnerableUntil;
    }

    public void setInvulnerableUntil(long value) {
        this.invulnerableUntil = value;
    }

    public BlockPos deathPos() {
        return deathPos;
    }

    public void setDeathPos(BlockPos pos) {
        this.deathPos = pos;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();

        ListTag list = new ListTag();
        for (Map.Entry<ResourceLocation, Integer> entry : hexes.entrySet()) {
            CompoundTag hexTag = new CompoundTag();
            hexTag.putString("id", entry.getKey().toString());
            hexTag.putInt("stacks", entry.getValue());
            list.add(hexTag);
        }
        tag.put("hexes", list);

        tag.putInt("essence", essence);
        tag.putInt("pendingSelections", pendingSelections);
        tag.putLong("lastTriggerTick", lastTriggerTick);
        tag.putBoolean("inSelection", inSelection);
        tag.putLong("selectionCooldownUntil", selectionCooldownUntil);
        tag.putLong("invulnerableUntil", invulnerableUntil);
        if (deathPos != null) {
            tag.putLong("deathPos", deathPos.asLong());
        }
        return tag;
    }

    public void load(CompoundTag tag) {
        hexes.clear();
        ListTag list = tag.getList("hexes", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag hexTag = list.getCompound(i);
            hexes.put(
                    new ResourceLocation(hexTag.getString("id")),
                    Math.max(1, hexTag.getInt("stacks"))
            );
        }

        essence = tag.getInt("essence");
        pendingSelections = tag.getInt("pendingSelections");
        lastTriggerTick = tag.getLong("lastTriggerTick");
        inSelection = tag.getBoolean("inSelection");
        selectionCooldownUntil = tag.getLong("selectionCooldownUntil");
        invulnerableUntil = tag.getLong("invulnerableUntil");
        deathPos = tag.contains("deathPos") ? BlockPos.of(tag.getLong("deathPos")) : null;
    }

    public void copyFrom(PlayerHexData other) {
        this.hexes.clear();
        this.hexes.putAll(other.hexes);
        this.essence = other.essence;
        this.pendingSelections = other.pendingSelections;
        this.lastTriggerTick = other.lastTriggerTick;
        this.inSelection = false;
        this.selectionCooldownUntil = other.selectionCooldownUntil;
        this.invulnerableUntil = 0;
        this.deathPos = other.deathPos;
    }
}
