package com.endsight.market;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.regex.Pattern;

/** Keep missing prices and craft-cost estimates separate from quoted market value. */
final class TradePrices {
    private TradePrices() {}
    private static final String AMOUNT = "([\\d,]+(?:\\.\\d+)?)\\s*([kmb]?)";

    record Side(double value, int unpriced, boolean estimated, boolean craft, boolean gems) {}
    record Totals(Side give, Side take) {
        boolean complete() { return give.unpriced == 0 && take.unpriced == 0; }
        boolean estimated() { return give.estimated || take.estimated; }
        boolean craft() { return give.craft || take.craft; }
        boolean gems() { return give.gems || take.gems; }
        int unpriced() { return give.unpriced + take.unpriced; }
    }

    static final class Sum {
        private final double[] value = new double[2];
        private final int[] unpriced = new int[2];
        private final boolean[] estimated = new boolean[2], craft = new boolean[2], gems = new boolean[2];

        void coins(int side, double amount) {
            if (positive(amount)) value[side] += amount;
        }

        void item(int side, JsonObject quote, int count) {
            double price = number(quote, "value");
            if (positive(price)) {
                value[side] += price * count;
            } else if (positive(price = number(quote, "full_craft")) && price < 1e17) {
                value[side] += price * count;
                estimated[side] = craft[side] = true;
            } else {
                unpriced[side] += count;
            }
        }

        void gems(int side, double amount, double rate) {
            if (amount <= 0) return;
            if (positive(rate)) {
                value[side] += amount * rate;
                estimated[side] = gems[side] = true;
            } else {
                unpriced[side]++;
            }
        }

        Totals snapshot() { return new Totals(side(0), side(1)); }
        private Side side(int side) { return new Side(value[side], unpriced[side], estimated[side], craft[side], gems[side]); }
    }

    static double number(JsonObject object, String key) {
        if (object == null) return 0;
        JsonElement value = object.get(key);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) return 0;
        double number = value.getAsDouble();
        return positive(number) ? number : 0;
    }

    static double currency(String name, String currency) {
        String text = name.replaceAll("§.", "").trim();
        var prefix = Pattern.compile(currency + "s?\\s*:\\s*" + AMOUNT, Pattern.CASE_INSENSITIVE).matcher(text);
        var suffix = Pattern.compile(AMOUNT + "\\s*" + currency + "s?", Pattern.CASE_INSENSITIVE).matcher(text);
        var match = prefix.matches() ? prefix : suffix.matches() ? suffix : null;
        if (match == null) return 0;
        try {
            double value = Double.parseDouble(match.group(1).replace(",", ""));
            value *= switch (match.group(2).toLowerCase(java.util.Locale.ROOT)) {
                case "k" -> 1e3;
                case "m" -> 1e6;
                case "b" -> 1e9;
                default -> 1;
            };
            return positive(value) ? value : 0;
        } catch (NumberFormatException ignored) { return 0; }
    }

    private static boolean positive(double value) { return Double.isFinite(value) && value > 0; }
}
