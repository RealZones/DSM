package com.endsight.market;

import java.util.regex.Pattern;

final class TradeReceipt {
    // Stacks are printed as "+3x Item"; currencies and single items use "+ Item".
    private static final Pattern SIDE = Pattern.compile("^§[ac]\\s+([+\\-])\\s*(\\S.*)$");

    record Line(boolean received, String text) {}

    static Line parse(String text) {
        var match = SIDE.matcher(text);
        return match.matches() ? new Line(match.group(1).equals("+"), match.group(2)) : null;
    }
}
