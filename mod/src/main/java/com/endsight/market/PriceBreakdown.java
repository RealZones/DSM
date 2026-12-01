package com.endsight.market;

import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

/** Expand only the included upgrades supplied with the same market quote. */
final class PriceBreakdown {
    private PriceBreakdown() {}
    private static final Component HINT = Component.literal("Hold Shift for breakdown").withColor(0x777777);

    static List<Component> append(List<Component> market, List<Component> breakdown, boolean expanded) {
        if (breakdown.isEmpty()) return market;
        List<Component> out = new ArrayList<>(market);
        if (expanded) {
            out.add(Component.empty());
            out.addAll(breakdown);
        } else out.add(HINT);
        return List.copyOf(out);
    }
}
