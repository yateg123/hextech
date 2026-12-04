package com.hextech.compat;

import com.hextech.HexTech;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;

/**
 * 标签与兼容辅助。
 */
public final class HexTags {

    public static final TagKey<Item> BLADE =
            TagKey.create(Registries.ITEM, new ResourceLocation(HexTech.MODID, "blade"));

    public static final TagKey<Item> AUGMENTABLE =
            TagKey.create(Registries.ITEM, new ResourceLocation(HexTech.MODID, "augmentable"));

    /**
     * 怪物带海克斯的基础概率。Phase 1 用简单规则，后续接刷怪笼/精英判定。
     */
    public static double spawnChance(Mob mob) {
        return 0.08;
    }

    private HexTags() {
    }
}
