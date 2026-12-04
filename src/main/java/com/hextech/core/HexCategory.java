package com.hextech.core;

/**
 * 海克斯类别。
 */
public enum HexCategory {
    STAT,
    ECONOMY,
    COMBAT,
    EXPLORATION,
    SUMMON,
    RULE,
    SPECIAL;

    public static HexCategory byId(String id) {
        if (id == null) {
            return STAT;
        }
        for (HexCategory category : values()) {
            if (category.name().equalsIgnoreCase(id)) {
                return category;
            }
        }
        return STAT;
    }
}
