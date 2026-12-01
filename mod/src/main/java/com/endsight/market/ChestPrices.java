package com.endsight.market;

import com.google.gson.JsonObject;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** Reward menu wording is authoritative for quantity and the entire purchase fee. */
final class ChestPrices {
    private static final Set<String> ZERO = Set.of("spirit leap","spirit leaps","leap","leaps","superboom tnt","superboom",
            "revive stone","revival stone","rev stone","trap defusal kit","trap defusal","mana draught","soul ration");
    private static final Pattern AMOUNT = Pattern.compile("^Amount: ([0-9,]+)$");
    private static final Pattern COINS = Pattern.compile("^([0-9,]+) Coins?$",Pattern.CASE_INSENSITIVE);
    private ChestPrices() { }
    static String plain(String text) {return text.replaceAll("§.","").replaceAll("[\\uE000-\\uF8FF]","").strip();}
    static boolean menu(String title) {return Set.of("Wood","Gold","Diamond","Emerald","Obsidian","Bedrock").contains(plain(title));}
    static boolean zero(String name) {return ZERO.contains(plain(name).toLowerCase(Locale.ROOT));}
    static int amount(List<String> lore) {
        for(String raw:lore) {var m=AMOUNT.matcher(plain(raw));if(m.matches())try {int n=Integer.parseInt(m.group(1).replace(",",""));return n>0&&n<=1_000_000?n:0;}catch(NumberFormatException ignored){}}
        return 0;
    }
    static Long fee(String name,List<String> lore) {
        if(!plain(name).equals("Open Reward Chest"))return null;
        boolean cost=false;
        for(String raw:lore) {
            String line=plain(raw);
            if(line.equals("Cost" )||line.equals("Cost:")){cost=true;continue;}
            if(!cost || line.isEmpty())continue;
            if(line.equalsIgnoreCase("Free"))return 0L;
            var m=COINS.matcher(line);
            if(m.matches())try{return Long.parseLong(m.group(1).replace(",",""));}catch(NumberFormatException ignored){}
            return null;
        }
        return null;
    }
    /** Matches the tooltip's Med, including its variant adjustment; craft alone is never a median. */
    static Double median(JsonObject quote,int amount) {
        if(quote==null || amount<=0)return null;
        double unit=number(quote,"median");
        if(!(unit>0) || !quote.has("median_key") || quote.get("median_key").isJsonNull())return null;
        if(quote.has("bz_buy") && unit==number(quote,"bz_price"))return null;
        String key=quote.get("median_key").getAsString().replace("&comb","");
        if(!quote.has("item_key") || !key.equals(quote.get("item_key").getAsString())) {
            double adjusted=number(quote,"value");
            if(adjusted>0)unit=adjusted;
        }
        double value=unit*amount;
        return Double.isFinite(value)&&value>=0?value:null;
    }
    private static double number(JsonObject quote,String key) {
        try{return quote.has(key)&&!quote.get(key).isJsonNull()?quote.get(key).getAsDouble():0;}catch(RuntimeException ignored){return 0;}
    }
}
