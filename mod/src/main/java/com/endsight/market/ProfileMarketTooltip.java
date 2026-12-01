package com.endsight.market;

import com.google.gson.JsonObject;
import net.minecraft.network.chat.Component;
import java.lang.reflect.Method;
import java.util.*;

/** The profile browser uses the very same answer and Shift expansion as a live stack. */
public final class ProfileMarketTooltip {
    private ProfileMarketTooltip() { }
    private record Ref(List<Component> lore,JsonObject raw,String key) { }
    private static final Map<Object,Ref> refs=new IdentityHashMap<>();
    private static Object ownerSource;
    private static Object lastItem,lastSource;
    private static List<Component> lastPrices=List.of(),lastLines=List.of();
    @SuppressWarnings("unchecked")
    public static List<Component> get(Object source,Object item) {
        try {
            if(ownerSource!=source) {refs.clear();ownerSource=source;}
            if(refs.size()>512) refs.clear();
            Ref ref=refs.get(item);
            if(ref==null) {
                Class<?> type=item.getClass();
                JsonObject raw=ItemPayload.normalize((JsonObject)type.getMethod("raw").invoke(item),(int)type.getMethod("count").invoke(item));
                if(raw==null) return null;
                Method name=source.getClass().getMethod("nameLine",type),lore=source.getClass().getMethod("lore",type);
                List<Component> base=new ArrayList<>();base.add((Component)name.invoke(source,item));
                base.addAll((List<Component>)lore.invoke(source,item));
                ref=new Ref(List.copyOf(base),raw,raw.toString());refs.put(item,ref);
            }
            List<Component> prices=MarketTooltip.priceLines(ref.key(),ref.raw());
            if(item==lastItem && source==lastSource && prices.equals(lastPrices)) return lastLines;
            List<Component> lines=new ArrayList<>(ref.lore());lines.add(Component.empty());lines.addAll(prices);
            lines.add(Component.literal("Click to inspect").withColor(0x999999));
            lastItem=item;lastSource=source;lastPrices=prices;lastLines=List.copyOf(lines);
            return lastLines;
        } catch(ReflectiveOperationException | LinkageError error) { return null; }
    }
}
