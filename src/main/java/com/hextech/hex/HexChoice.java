package com.hextech.hex;

import com.hextech.core.HexTier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * 发给客户端用于展示的海克斯信息。
 */
public record HexChoice(
        ResourceLocation id,
        Component name,
        Component description,
        HexTier tier
) {
}
