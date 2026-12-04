package com.hextech.hex;

import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 效果实现的注册表。代码注册，JSON 只引用 ID。
 */
public final class HexEffectRegistry {

    private static final Map<ResourceLocation, HexEffect> EFFECTS = new HashMap<>();

    public static void register(ResourceLocation id, HexEffect effect) {
        EFFECTS.put(id, effect);
    }

    public static Optional<HexEffect> get(ResourceLocation id) {
        return Optional.ofNullable(EFFECTS.get(id));
    }

    public static void clear() {
        EFFECTS.clear();
    }

    private HexEffectRegistry() {
    }
}
