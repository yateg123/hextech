package com.hextech.client;

import com.hextech.hex.HexChoice;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;

import java.util.List;

/**
 * 客户端入口：打开界面、缓存服务端同步的数据、Toast 提示。
 */
public final class HexClient {

    private static CompoundTag localData = new CompoundTag();

    private static double attack;
    private static double health;
    private static double armor;
    private static double speed;
    private static double attackSpeed;

    private static String toastText = "";
    private static int toastColor = 0xFFFFFF;
    private static long toastUntil = 0L;

    public static void openSelectionScreen(List<HexChoice> choices) {
        Minecraft.getInstance().setScreen(new HexSelectionScreen(choices));
    }

    public static void updateLocalData(CompoundTag tag, double attack, double health,
                                       double armor, double speed, double attackSpeed) {
        localData = tag;
        HexClient.attack = attack;
        HexClient.health = health;
        HexClient.armor = armor;
        HexClient.speed = speed;
        HexClient.attackSpeed = attackSpeed;
    }

    public static CompoundTag localData() {
        return localData;
    }

    public static double attack() {
        return attack;
    }

    public static double health() {
        return health;
    }

    public static double armor() {
        return armor;
    }

    public static double speed() {
        return speed;
    }

    public static double attackSpeed() {
        return attackSpeed;
    }

    public static void showToast(String text, int color) {
        toastText = text;
        toastColor = color;
        toastUntil = System.currentTimeMillis() + 3500L;
    }

    public static String toastText() {
        return toastText;
    }

    public static int toastColor() {
        return toastColor;
    }

    public static float toastAlpha() {
        long remaining = toastUntil - System.currentTimeMillis();
        if (remaining <= 0L) {
            return 0f;
        }
        return Math.min(1f, remaining / 800f);
    }

    private HexClient() {
    }
}
