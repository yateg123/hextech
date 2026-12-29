package com.hextech.mob;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * 怪物携带的海克斯。
 */
public class MobHexData {

    private final List<ResourceLocation> hexes = new ArrayList<>();
    private int budgetSpent;
    private boolean allocated;

    public List<ResourceLocation> hexes() {
        return hexes;
    }

    public boolean isHexed() {
        return !hexes.isEmpty();
    }

    public boolean allocated() {
        return allocated;
    }

    public void setAllocated(boolean allocated) {
        this.allocated = allocated;
    }

    public int budgetSpent() {
        return budgetSpent;
    }

    public void setBudgetSpent(int budgetSpent) {
        this.budgetSpent = budgetSpent;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (ResourceLocation id : hexes) {
            CompoundTag entry = new CompoundTag();
            entry.putString("id", id.toString());
            list.add(entry);
        }
        tag.put("hexes", list);
        tag.putInt("budgetSpent", budgetSpent);
        tag.putBoolean("allocated", allocated);
        return tag;
    }

    public void load(CompoundTag tag) {
        hexes.clear();
        ListTag list = tag.getList("hexes", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(list.getCompound(i).getString("id"));
            if (id != null && !hexes.contains(id)) hexes.add(id);
        }
        budgetSpent = tag.getInt("budgetSpent");
        allocated = tag.getBoolean("allocated");
    }
}
