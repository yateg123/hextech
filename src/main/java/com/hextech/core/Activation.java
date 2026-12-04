package com.hextech.core;

/**
 * 海克斯的激活方式。
 */
public enum Activation {
    /** 常驻生效。 */
    ALWAYS,
    /** 满足 condition 时才生效。 */
    CONDITIONAL;

    public static Activation byId(String id) {
        if (id == null) {
            return ALWAYS;
        }
        for (Activation activation : values()) {
            if (activation.name().equalsIgnoreCase(id)) {
                return activation;
            }
        }
        return ALWAYS;
    }
}
