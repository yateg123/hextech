package com.hextech.client;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

/**
 * 客户端入口：打开界面、缓存服务端同步的数据。
 */
public final class HexClient {

    private static CompoundTag localData = new CompoundTag();

    public static void openSelectionScreen(List<ResourceLocation> candidates, long deadline) {
        Minecraft.getInstance().setScreen(new HexSelectionScreen(candidates, deadline));
    }

    public static void updateLocalData(CompoundTag tag) {
        localData = tag;
    }

    public static CompoundTag localData() {
        return localData;
    }

    private HexClient() {
    }
}
