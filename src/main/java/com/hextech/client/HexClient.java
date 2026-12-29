package com.hextech.client;

import com.hextech.hex.HexChoice;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;

import com.hextech.player.HexCapability;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 客户端入口：打开界面、缓存服务端同步的数据、Toast 提示。
 */
public final class HexClient {

    private static CompoundTag localData = new CompoundTag();

    private static final Map<ResourceLocation, Integer> levels = new LinkedHashMap<>();

    private static String toastText = "";
    private static int toastColor = 0xFFFFFF;
    private static long toastUntil = 0L;

    public static void openSelectionScreen(UUID round, List<HexChoice> choices) {
        Minecraft.getInstance().setScreen(new HexSelectionScreen(round, choices));
    }

    public static void updateLocalData(CompoundTag tag, double attack, double health,
                                       double armor, double speed, double attackSpeed) {
        localData = tag;
        levels.clear();
        for (var entry : tag.getList("hexes", Tag.TAG_COMPOUND)) {
            var item = (CompoundTag) entry;
            var id = ResourceLocation.tryParse(item.getString("id"));
            if (id != null) levels.put(id, item.getInt("stacks"));
        }
        var player = Minecraft.getInstance().player;
        if (player != null) player.getCapability(HexCapability.PLAYER_HEX).ifPresent(data -> data.load(tag));
        HexStatusOverlay.update(levels, health, attack, armor, speed, attackSpeed);
    }

    public static void disconnect() {
        localData = new CompoundTag();
        levels.clear();
        toastText = "";
        toastUntil = 0;
        HexStatusOverlay.clear();
    }

    public static CompoundTag localData() {
        return localData;
    }

    static int stacks(ResourceLocation id) {
        return levels.getOrDefault(id, 0);
    }

    public static void showToast(String text, int color) {
        toastText = text;
        toastColor = color;
        toastUntil = net.minecraft.Util.getMillis() + 3500L;
    }

    public static String toastText() {
        return toastText;
    }

    public static int toastColor() {
        return toastColor;
    }

    public static float toastAlpha() {
        long remaining = toastUntil - net.minecraft.Util.getMillis();
        if (remaining <= 0L) {
            return 0f;
        }
        return Math.min(1f, remaining / 800f);
    }

    private HexClient() {
    }
}
