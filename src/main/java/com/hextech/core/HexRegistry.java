package com.hextech.core;

import com.hextech.hex.Hex;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 海克斯索引。玩家池和怪物池完全隔离。
 */
public final class HexRegistry {

    private static final Map<ResourceLocation, Hex> PLAYER_HEXES = new LinkedHashMap<>();
    private static final Map<ResourceLocation, Hex> MONSTER_HEXES = new LinkedHashMap<>();

    public static void clear() {
        PLAYER_HEXES.clear();
        MONSTER_HEXES.clear();
    }

    public static void register(Hex hex) {
        if (hex.monsterOnly()) {
            MONSTER_HEXES.put(hex.id(), hex);
        } else {
            PLAYER_HEXES.put(hex.id(), hex);
        }
    }

    public static Optional<Hex> get(ResourceLocation id) {
        Hex hex = PLAYER_HEXES.get(id);
        if (hex == null) {
            hex = MONSTER_HEXES.get(id);
        }
        return Optional.ofNullable(hex);
    }

    public static Optional<Hex> getPlayerHex(ResourceLocation id) {
        return Optional.ofNullable(PLAYER_HEXES.get(id));
    }

    public static Collection<Hex> playerHexes() {
        return Collections.unmodifiableCollection(PLAYER_HEXES.values());
    }

    public static Collection<Hex> monsterHexes() {
        return Collections.unmodifiableCollection(MONSTER_HEXES.values());
    }

    public static boolean isMonsterHex(ResourceLocation id) {
        return MONSTER_HEXES.containsKey(id);
    }

    public static int size() {
        return PLAYER_HEXES.size() + MONSTER_HEXES.size();
    }

    private HexRegistry() {
    }
}
