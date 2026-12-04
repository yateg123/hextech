package com.hextech.core;

/**
 * 海克斯品质。
 */
public enum HexTier {
    SILVER("silver", 10, 1),
    GOLD("gold", 20, 3),
    PRISMA("prisma", 35, 9);

    private final String id;
    private final int powerBudget;
    private final int essence;

    HexTier(String id, int powerBudget, int essence) {
        this.id = id;
        this.powerBudget = powerBudget;
        this.essence = essence;
    }

    public String id() {
        return id;
    }

    public int powerBudget() {
        return powerBudget;
    }

    public int essence() {
        return essence;
    }

    /** 主色（标题、边框）。 */
    public int color() {
        return switch (this) {
            case SILVER -> 0xFFB8C4D0;
            case GOLD -> 0xFFE8B84B;
            case PRISMA -> 0xFFC47EDB;
        };
    }

    /** 卡片背景色（半透明）。 */
    public int bgColor() {
        return switch (this) {
            case SILVER -> 0xE02A3038;
            case GOLD -> 0xE03A2E10;
            case PRISMA -> 0xE0301840;
        };
    }

    public String displayName() {
        return switch (this) {
            case SILVER -> "白银";
            case GOLD -> "黄金";
            case PRISMA -> "棱彩";
        };
    }

    public static HexTier byId(String id) {
        if (id == null) {
            return SILVER;
        }
        for (HexTier tier : values()) {
            if (tier.id.equalsIgnoreCase(id) || tier.name().equalsIgnoreCase(id)) {
                return tier;
            }
        }
        return SILVER;
    }
}
