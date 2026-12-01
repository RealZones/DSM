package com.endsight.market;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashSet;
import java.util.Set;

/** Saved site preferences accompany the server-filtered deal feed. */
final class DealPreferences {
    private final boolean current;
    private final boolean inGame;
    private final Set<String> display;

    DealPreferences(JsonObject reply) {
        JsonElement value = reply.get("flipper");
        current = value != null && value.isJsonObject();
        JsonObject settings = current ? value.getAsJsonObject() : new JsonObject();
        inGame = !current || (settings.get("enabled").getAsBoolean() && settings.get("in_game").getAsBoolean());
        display = new HashSet<>();
        if (current) {
            for (JsonElement field : settings.getAsJsonArray("display")) display.add(field.getAsString());
        } else {
            display.addAll(Set.of("cost", "profit", "volume"));
        }
    }

    boolean alerts(double profit) { return inGame && (current || profit >= 50_000_000); }
    boolean shows(String field) { return display.contains(field); }
}
