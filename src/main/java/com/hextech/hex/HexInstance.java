package com.hextech.hex;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

/**
 * 玩家或怪物持有的海克斯实例（含层数）。
 */
public final class HexInstance {

    private final ResourceLocation hexId;
    private int stacks;

    public HexInstance(ResourceLocation hexId, int stacks) {
        this.hexId = hexId;
        this.stacks = Math.max(1, stacks);
    }

    public ResourceLocation hexId() {
        return hexId;
    }

    public int stacks() {
        return stacks;
    }

    public void setStacks(int stacks) {
        this.stacks = Math.max(1, stacks);
    }

    public void addStacks(int delta) {
        this.stacks = Math.max(1, this.stacks + delta);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", hexId.toString());
        tag.putInt("stacks", stacks);
        return tag;
    }

    public static HexInstance load(CompoundTag tag) {
        return new HexInstance(
                new ResourceLocation(tag.getString("id")),
                Math.max(1, tag.getInt("stacks"))
        );
    }

    @Override
    public String toString() {
        return hexId + " x" + stacks;
    }
}
