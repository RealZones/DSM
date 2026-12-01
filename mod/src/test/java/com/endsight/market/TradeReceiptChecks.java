package com.endsight.market;

final class TradeReceiptChecks {
    private static int checks;

    private static void check(boolean pass, String why) {
        checks++;
        if (!pass) throw new AssertionError(why);
    }

    static void run() {
        var bought = TradeReceipt.parse("§a  +3x §6Skeletal Dye");
        check(bought != null && bought.received() && bought.text().equals("3x §6Skeletal Dye"), "bought stack retains quantity and colour");
        var sold = TradeReceipt.parse("§c  -3x §6Dye of the Pure Black");
        check(sold != null && !sold.received() && sold.text().equals("3x §6Dye of the Pure Black"), "sold stack retains quantity and colour");
        var coins = TradeReceipt.parse("§c  - §6Coins: 7,500,000,000");
        check(coins != null && !coins.received() && coins.text().equals("§6Coins: 7,500,000,000"), "currency receipt remains unchanged");
        var single = TradeReceipt.parse("§a  + §dEclipse Dye");
        check(single != null && single.received() && single.text().equals("§dEclipse Dye"), "single item receipt remains unchanged");
        var spaced = TradeReceipt.parse("§a  + 64x §aHaunted Candy");
        check(spaced != null && spaced.text().equals("64x §aHaunted Candy"), "spaced stacks retain quantity");
        check(TradeReceipt.parse("§a  + ") == null, "empty receipt line is ignored");
        check(TradeReceipt.parse("§aTrader: +3x §6Skeletal Dye") == null, "player chat is not a receipt line");
        check(TradeReceipt.parse("  +3x Skeletal Dye") == null, "uncoloured messages cannot become receipts");
        System.out.println("Trade receipt checks: " + checks + " passed");
    }
}
