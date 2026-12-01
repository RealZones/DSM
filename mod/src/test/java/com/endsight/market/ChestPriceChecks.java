package com.endsight.market;
import com.google.gson.JsonParser;
import java.util.List;
final class ChestPriceChecks {
    private static int checks;
    static void run() {
        for(String name:List.of("Spirit Leap","Superboom TNT","Revive Stone","Trap Defusal Kit","Mana Draught","Soul Ration"))yes(ChestPrices.zero(name),name);
        yes(!ChestPrices.zero("Superboom Catalyst") && !ChestPrices.zero("Withered Orb"),"exact zero list");
        yes(ChestPrices.fee("Open Reward Chest",List.of("Cost","15,000,000 Coins","Click to open!"))==15000000L,"recorded fee");
        yes(ChestPrices.fee("Open Reward Chest",List.of("Cost","FREE"))==0,"free");
        yes(ChestPrices.fee("Go Back",List.of("Cost","15,000,000 Coins"))==null,"navigation");
        yes(ChestPrices.fee("Open Reward Chest",List.of("15,000,000 Coins"))==null,"cost label required");
        yes(ChestPrices.amount(List.of("§7Amount: §e64"))==64,"quantity");
        yes(ChestPrices.amount(List.of("Amount: 0"))==0,"invalid quantity");
        var q=JsonParser.parseString("{\"median\":100,\"median_key\":\"orb\",\"item_key\":\"orb\",\"value\":125}").getAsJsonObject();
        yes(ChestPrices.median(q,3)==300,"quantity once");
        q.addProperty("median_key","orb&comb");yes(ChestPrices.median(q,3)==300,"combined exact median");
        q.addProperty("item_key","orb&stars=5");yes(ChestPrices.median(q,3)==375,"adjusted Med");
        q.remove("median_key");yes(ChestPrices.median(q,3)==null,"craft not median");
        q.addProperty("median_key","orb");q.addProperty("bz_buy",99);q.addProperty("bz_price",100);
        yes(ChestPrices.median(q,3)==null,"Bazaar not median");yes(ChestPrices.median(null,3)==null,"unavailable");
        System.out.println(checks+" chest price checks passed");
    }
    private static void yes(boolean value,String message){checks++;if(!value)throw new AssertionError(message);}
}
