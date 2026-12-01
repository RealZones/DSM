package com.endsight.market;

import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** A linked client reports only its own observed run, with the profile resolved at entry. */
final class DungeonRunTracker {
    private static final DungeonResult results=new DungeonResult();
    private static CompletableFuture<String> profile;
    private static UUID account;
    private static long started;
    private DungeonRunTracker() { }
    static void accept(String raw) {
        Minecraft mc=Minecraft.getInstance();
        if(!Market.tooltipOn() || !MarketApi.ready() || mc.player==null) {results.clear();profile=null;return;}
        UUID current=mc.getUser().getProfileId();
        if(!current.equals(account)) {results.clear();profile=null;account=current;}
        long now=System.currentTimeMillis();
        for(String rawLine:raw.split("\\R")) {
            String line=rawLine.replaceAll("§.","").strip();
            if((line.matches("Generating Floor (I|II)\\.\\.\\.") || line.startsWith("You are playing as ")) && now-started>10_000) {
                started=now;profile=MarketApi.activeProfile(mc.getUser().getName());
            }
            var run=results.accept(rawLine,now);
            if(run==null || profile==null || now-started>2*3600_000) continue;
            var runAccount=account;
            profile.whenComplete((pid,error) -> mc.execute(() -> {
                if(error!=null || !runAccount.equals(mc.getUser().getProfileId()) || !MarketApi.ready()) return;
                JsonObject body=new JsonObject();body.addProperty("id",run.id());body.addProperty("profile_id",pid);
                body.addProperty("floor",run.floor());body.addProperty("seconds",run.seconds());body.addProperty("score",run.score());body.addProperty("observed_at",run.at());
                MarketApi.send("/api/dungeon-run",body);
            }));
        }
    }
}
