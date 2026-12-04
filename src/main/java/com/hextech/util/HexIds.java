package com.hextech.util;

import com.hextech.HexTech;
import net.minecraft.resources.ResourceLocation;

/**
 * 统一构造本 mod 的 ResourceLocation。
 */
public final class HexIds {

    public static ResourceLocation id(String path) {
        return new ResourceLocation(HexTech.MODID, path);
    }

    public static ResourceLocation parse(String raw) {
        return new ResourceLocation(raw);
    }

    private HexIds() {
    }
}
