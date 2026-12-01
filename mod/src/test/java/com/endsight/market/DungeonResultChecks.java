package com.endsight.market;

final class DungeonResultChecks {
    private static void check(boolean pass,String why) {if(!pass)throw new AssertionError(why);}
    static void run() {
        var parser=new DungeonResult();
        check(parser.accept("§f        §6§lTHE CATACOMBS §7— §eFloor II",1000)==null,"server result header");
        check(parser.accept("§f        §aDungeon Cleared! §7(01m 32s)",1001)==null,"server elapsed line");
        var result=parser.accept("§f        §7Team Score: §e306 §7— §6§lS+",1002);
        check(result!=null && result.floor().equals("F2") && result.seconds()==92 && result.score()==306,"actual result block gives correct floor and seconds");
        check(parser.accept("Team Score: 306 — S+",1003)==null,"duplicate score never makes another run");
        for(String bad:java.util.List.of("Team Score: 299 — S+","Team Score: 300 — S","Other: Team Score: 306 — S+")) {
            parser.accept("THE CATACOMBS — Floor I",2000);parser.accept("Dungeon Cleared! (01m 20s)",2001);
            check(parser.accept(bad,2002)==null,"unqualified or player-chat score rejected");parser.clear();
        }
        parser.accept("THE CATACOMBS — Floor I",3000);
        check(parser.accept("Team Score: 306 — S+",3001)==null,"grade without a time is unknown");
        parser.accept("THE CATACOMBS — Floor I",4000);parser.accept("Dungeon Cleared! (01m 32s)",4001);
        check(parser.accept("Team Score: 306 — S+",15001)==null,"unrelated delayed lines cannot combine");
        parser.accept("THE CATACOMBS — Floor I",16000);parser.accept("Dungeon Cleared! (01m 99s)",16001);
        check(parser.accept("Team Score: 306 — S+",16002)==null,"malformed seconds rejected");
        parser.accept("THE CATACOMBS — Floor I",17000);parser.accept("Dungeon Cleared! (01m 32s)",17001);parser.accept("Generating Floor II...",17002);
        check(parser.accept("Team Score: 306 — S+",17003)==null,"new run discards preceding result");
        System.out.println("Dungeon result checks passed");
    }
}
