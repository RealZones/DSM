package com.endsight.market;

import com.google.gson.JsonParser;

final class TradePriceChecks {
    private static int checks;
    private static void check(boolean pass, String why) {
        checks++;
        if (!pass) throw new AssertionError(why);
    }
    static void run() {
        var craft = new TradePrices.Sum();
        craft.item(1, JsonParser.parseString("{\"value\":0,\"full_craft\":45560000000}").getAsJsonObject(), 1);
        var c = craft.snapshot();
        check(c.take().value() == 45_560_000_000d && c.complete(), "missing market price uses full craft cost");
        check(c.estimated() && c.craft(), "craft fallback remains explicitly estimated");
        var market = new TradePrices.Sum();
        market.item(0, JsonParser.parseString("{\"value\":100,\"full_craft\":200,\"count\":99}").getAsJsonObject(), 3);
        check(market.snapshot().give().value() == 300 && !market.snapshot().estimated(), "market price wins and captured stack count is used once");
        market.item(1, JsonParser.parseString("{\"value\":0,\"full_craft\":0}").getAsJsonObject(), 1);
        check(!market.snapshot().complete() && market.snapshot().take().unpriced() == 1, "unpriced item cannot produce a complete profit");
        var missing = new TradePrices.Sum();
        missing.item(1, null, 2);
        check(!missing.snapshot().complete() && missing.snapshot().unpriced() == 2, "failed or truncated quote is unpriced");
        var sentinel = new TradePrices.Sum();
        sentinel.item(1, JsonParser.parseString("{\"value\":0,\"full_craft\":1000000000000000000}").getAsJsonObject(), 1);
        check(!sentinel.snapshot().complete(), "unavailable craft sentinel cannot become a trade value");
        var gems = new TradePrices.Sum();
        gems.gems(0, 400, 1_200_000);
        gems.coins(1, 100_000_000);
        check(gems.snapshot().give().value() == 480_000_000 && gems.snapshot().gems() && gems.snapshot().estimated(), "gems use carrot-derived rate and remain estimates");
        gems.gems(1, 400, 0);
        check(!gems.snapshot().complete(), "missing gem rate withholds profit");
        check(TradePrices.currency("§aGems: 2,500", "gem") == 2500, "offered gems parsed");
        check(TradePrices.currency("1.2k Gems", "gem") == 1200, "compact gem amount parsed");
        check(TradePrices.currency("§aGems", "gem") == 0, "gem control is not an offer");
        check(TradePrices.currency("Coins: 1,000,000", "coin") == 1_000_000, "coin offer parsed");
        check(TradePrices.currency("Gems: -100", "gem") == 0, "invalid currency amount rejected");
        System.out.println("Trade price checks: " + checks + " passed");
    }
}
