package com.hextech.condition;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 条件类型与反序列化入口。
 */
public enum ConditionType {
    ITEM_HELD,
    ITEM_EQUIPPED,
    DIMENSION,
    TIME,
    HEALTH_BELOW,
    HEALTH_ABOVE,
    BIOME,
    WEATHER,
    LEVEL_RANGE,
    STATUS,
    ALL,
    ANY,
    NOT;

    public static Condition fromJson(JsonObject json) {
        String raw = json.has("type") ? json.get("type").getAsString() : "all";
        ConditionType type = byId(raw);
        return switch (type) {
            case ITEM_HELD -> new ItemHeldCondition(readTag(json), readSlot(json));
            case ITEM_EQUIPPED -> new ItemEquippedCondition(readTag(json), readSlot(json));
            case ALL -> new AllCondition(readConditions(json));
            case ANY -> new AnyCondition(readConditions(json));
            case NOT -> new NotCondition(fromJson(json.getAsJsonObject("condition")));
            case HEALTH_BELOW -> new HealthCondition(json.get("value").getAsFloat(), false);
            case HEALTH_ABOVE -> new HealthCondition(json.get("value").getAsFloat(), true);
            default -> new AlwaysCondition();
        };
    }

    public static ConditionType byId(String id) {
        if (id == null) {
            return ALL;
        }
        String normalized = id.toUpperCase(java.util.Locale.ROOT).replace('-', '_').replace(' ', '_');
        for (ConditionType type : values()) {
            if (type.name().equals(normalized)) {
                return type;
            }
        }
        return ALL;
    }

    private static String readTag(JsonObject json) {
        return json.has("tag") ? json.get("tag").getAsString() : "";
    }

    private static String readSlot(JsonObject json) {
        return json.has("slot") ? json.get("slot").getAsString() : "mainhand";
    }

    private static List<Condition> readConditions(JsonObject json) {
        List<Condition> list = new ArrayList<>();
        if (json.has("conditions")) {
            for (var element : json.getAsJsonArray("conditions")) {
                list.add(fromJson(element.getAsJsonObject()));
            }
        }
        return list;
    }

    // ---- 具体实现 ----

    record AlwaysCondition() implements Condition {
        @Override
        public ConditionType type() {
            return ALL;
        }

        @Override
        public boolean test(ServerPlayer player) {
            return true;
        }

        @Override
        public JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("type", "all");
            return json;
        }
    }

    record ItemHeldCondition(String tag, String slot) implements Condition {
        @Override
        public ConditionType type() {
            return ITEM_HELD;
        }

        @Override
        public boolean test(ServerPlayer player) {
            ItemStack stack = "offhand".equalsIgnoreCase(slot)
                    ? player.getOffhandItem()
                    : player.getMainHandItem();
            return matches(stack, tag);
        }

        @Override
        public JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("type", "item_held");
            json.addProperty("slot", slot);
            json.addProperty("tag", tag);
            return json;
        }
    }

    record ItemEquippedCondition(String tag, String slot) implements Condition {
        @Override
        public ConditionType type() {
            return ITEM_EQUIPPED;
        }

        @Override
        public boolean test(ServerPlayer player) {
            for (ItemStack stack : player.getArmorSlots()) {
                if (matches(stack, tag)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("type", "item_equipped");
            json.addProperty("slot", slot);
            json.addProperty("tag", tag);
            return json;
        }
    }

    record HealthCondition(float value, boolean above) implements Condition {
        @Override
        public ConditionType type() {
            return above ? HEALTH_ABOVE : HEALTH_BELOW;
        }

        @Override
        public boolean test(ServerPlayer player) {
            float health = player.getHealth();
            return above ? health >= value : health <= value;
        }

        @Override
        public JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("type", above ? "health_above" : "health_below");
            json.addProperty("value", value);
            return json;
        }
    }

    record AllCondition(List<Condition> conditions) implements Condition {
        @Override
        public ConditionType type() {
            return ALL;
        }

        @Override
        public boolean test(ServerPlayer player) {
            for (Condition condition : conditions) {
                if (!condition.test(player)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("type", "all");
            return json;
        }
    }

    record AnyCondition(List<Condition> conditions) implements Condition {
        @Override
        public ConditionType type() {
            return ANY;
        }

        @Override
        public boolean test(ServerPlayer player) {
            for (Condition condition : conditions) {
                if (condition.test(player)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("type", "any");
            return json;
        }
    }

    record NotCondition(Condition inner) implements Condition {
        @Override
        public ConditionType type() {
            return NOT;
        }

        @Override
        public boolean test(ServerPlayer player) {
            return !inner.test(player);
        }

        @Override
        public JsonObject toJson() {
            JsonObject json = new JsonObject();
            json.addProperty("type", "not");
            return json;
        }
    }

    static boolean matches(ItemStack stack, String tag) {
        if (stack.isEmpty()) {
            return false;
        }
        if (tag == null || tag.isBlank()) {
            return false;
        }
        String normalized = tag.startsWith("#") ? tag.substring(1) : tag;
        TagKey<Item> key = TagKey.create(
                net.minecraft.core.registries.Registries.ITEM,
                new ResourceLocation(normalized)
        );
        return stack.is(key) || (key.equals(com.hextech.compat.HexTags.BLADE) && stack.is(ItemTags.SWORDS));
    }
}
