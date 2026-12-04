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
