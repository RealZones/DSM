package com.endsight.market;

import java.util.UUID;
import java.util.regex.Pattern;

/** Only the complete server result block supplies a time and grade. */
final class DungeonResult {
    private static final Pattern FLOOR=Pattern.compile("^THE CATACOMBS [—–-] Floor (I|II)$");
    private static final Pattern CLEARED=Pattern.compile("^Dungeon Cleared! \\((\\d{1,3})m (\\d{2})s\\)$");
    private static final Pattern SCORE=Pattern.compile("^Team Score: (\\d{3}) [—–-] (S\\+|S|A|B|C|D)$");
    record Run(String id,String floor,int seconds,int score,long at) { }
    private String floor,id;
    private int seconds;
    private long opened;
    void clear() {floor=null;id=null;seconds=0;opened=0;}
    Run accept(String raw,long now) {
        String line=raw.replaceAll("§.","").strip();
        if(line.startsWith("Generating ") || line.startsWith("You are playing as ") || line.startsWith("Warping to ") || line.startsWith("Sending you to ")) clear();
        var header=FLOOR.matcher(line);
        if(header.matches()) {
            floor=header.group(1).equals("I")?"F1":"F2";id=UUID.randomUUID().toString();seconds=0;opened=now;return null;
        }
        if(floor==null) return null;
        if(now<opened || now-opened>10_000) {clear();return null;}
        var duration=CLEARED.matcher(line);
        if(duration.matches()) {
            int minutes=Integer.parseInt(duration.group(1)),remainder=Integer.parseInt(duration.group(2));
            seconds=remainder<60 ? minutes*60+remainder : 0;
            return null;
        }
        var score=SCORE.matcher(line);
        if(!score.matches()) return null;
        int value=Integer.parseInt(score.group(1));
        Run result=score.group(2).equals("S+") && value>=300 && seconds>0 && seconds<=7200
                ? new Run(id,floor,seconds,value,now/1000) : null;
        clear();return result;
    }
}
