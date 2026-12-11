// Modified in the LandsMC community refactor (2026-12-11). See LICENSE and NOTICE.
package com.minecraft.lands.core.util.list;

import com.minecraft.lands.core.Lands;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.util.HashMap;
import java.util.Map;

public class JsonUtil {

    public static JsonObject jsonTree(Object src) {
        return Lands.GSON.toJsonTree(src).getAsJsonObject();
    }

    public static String elementToString(JsonElement element) {
        if (element.isJsonPrimitive()) {
            JsonPrimitive primitive = element.getAsJsonPrimitive();
            if (primitive.isString()) {
                return primitive.getAsString();
            }
        }
        return Lands.GSON.toJson(element);
    }

    public static <T> T mapToObject(Map<String, String> map, Class<T> tClass) {
        JsonObject object = new JsonObject();

        map.forEach((key, value) -> {
            try {
                object.add(key, Lands.PARSER.parse(value));
            } catch (Exception e) {
                object.addProperty(key, value);
            }
        });

        return Lands.GSON.fromJson(object, tClass);
    }

    public static Map<String, String> objectToMap(Object src) {
        Map<String, String> map = new HashMap<>();

        try {
            JsonObject object = (JsonObject) Lands.GSON.toJsonTree(src);
            object.entrySet().forEach(entry -> map.put(entry.getKey(), Lands.GSON.toJson(entry.getValue())));
        } catch (Exception ignored) {
        }

        return map;
    }
}
