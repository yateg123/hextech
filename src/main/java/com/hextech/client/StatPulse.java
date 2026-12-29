package com.hextech.client;

import java.math.BigDecimal;

/** 一个属性的显示状态。使用千分位整数运算，避免舍入后出现 +0 或加和不一致。 */
public final class StatPulse {
    public static final long DURATION_MS = 1500;
    public static final int POSITIVE = 0xFF00812A;
    public static final int NEGATIVE = 0xFFCC1C1C;
    public static final int NORMAL = 0xFF000000;

    private long base;
    private long target;
    private long end;
    private String value = "";
    private String change = "";

    public void reset() {
        value = change = "";
        end = 0;
    }

    public void skip() {
        if (!change.isEmpty()) settle();
    }

    public void accept(double actual, long now) {
        if (!Double.isFinite(actual)) return;
        if (end > 0 && now >= end) settle();
        long next = Math.round(actual * 1000);
        if (value.isEmpty()) {
            target = next;
            settle();
        } else if (next != target) {
            target = next;
            long diff = target - base;
            change = diff == 0 ? "" : (diff > 0 ? "+" : "") + format(diff);
            // 连续选卡时，保留玩家上次看到的基准值，累加实际净变化。
            end = 0;
        }
    }

    /** 只有面板实际可见才开始计时，不让选卡界面消耗提示时间。 */
    public void display(long now) {
        if (change.isEmpty()) return;
        if (end == 0) end = now + DURATION_MS;
        else if (now >= end) settle();
    }

    private void settle() {
        base = target;
        value = format(base);
        change = "";
        end = 0;
    }

    private static String format(long n) {
        return BigDecimal.valueOf(n, 3).stripTrailingZeros().toPlainString();
    }

    public String value() { return value; }
    public String change() { return change; }
    public int changeColor() { return target > base ? POSITIVE : target < base ? NEGATIVE : NORMAL; }
}
