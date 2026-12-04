package com.hextech.condition;

import com.google.gson.JsonObject;
import net.minecraft.server.level.ServerPlayer;

/**
 * 海克斯的激活条件。
 */
public interface Condition {

    ConditionType type();

    boolean test(ServerPlayer player);

    JsonObject toJson();
}
