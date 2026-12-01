package com.endsight.market;

import com.google.gson.JsonParser;

public final class DealPreferenceChecks {
    private static int checks;
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
        checks++;
    }
    public static void main(String[] args) {
        var reply=JsonParser.parseString("""
                {"flipper":{"enabled":true,"in_game":true,"display":["cost","roi"]}}
                """).getAsJsonObject();
        var prefs=new DealPreferences(reply);
        check(prefs.alerts(1_000_000), "saved server filtering replaces the legacy 50m client floor");
        check(prefs.shows("roi") && !prefs.shows("profit"), "site display preferences reach the mod");
        reply.getAsJsonObject("flipper").addProperty("in_game",false);
        check(!new DealPreferences(reply).alerts(100_000_000), "deal alerts can be disabled independently");
        reply.getAsJsonObject("flipper").addProperty("in_game",true);
        reply.getAsJsonObject("flipper").addProperty("enabled",false);
        check(!new DealPreferences(reply).alerts(100_000_000), "disabled flipper suppresses deal alerts");
        var legacy=new DealPreferences(JsonParser.parseString("{}").getAsJsonObject());
        check(!legacy.alerts(49_999_999) && legacy.alerts(50_000_000), "older server keeps the previous threshold");
        System.out.println("Deal preference checks: "+checks+" passed");
    }
}
