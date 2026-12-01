package com.endsight.market;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** Passive estimate beside the reward menu. Nothing here changes a slot or buys a chest. */
public final class DungeonChestProfit {
    private record Reward(ItemStack stack,int amount,String name,boolean zero) { }
    private static AbstractContainerScreen<?> screen;
    private static List<Reward> rewards=List.of();
    private static List<ItemStack> read=List.of();
    private static List<Object> stamps=List.of();
    private static Long fee;
    private static boolean hasRewards;
    private static long nextRead;
    private static boolean enabled=true;
    private static List<Component> shown=List.of();
    private static String lootText="",costText="",profitText="",profitLabel="",missingText="",zeroText="";
    private static int unknown,ignored,panelWidth=160;
    private static final java.util.Map<String,java.lang.reflect.Method> THEME=new java.util.HashMap<>();
    private static int background=0xEF101218,foreground=0xFFE9E7E1,muted=0xFFA0A3AD,lineColour=0xFF34363D,profitColour=0xFF6FCE8B;
    private static final NumberFormat NUMBERS=NumberFormat.getIntegerInstance(Locale.US);
    private static final Path PREFERENCES=FabricLoader.getInstance().getConfigDir().resolve("dragsim-market/chests.properties");
    private DungeonChestProfit() { }
    static void enabled(boolean value) {
        enabled=value;if(!value){screen=null;shown=List.of();}
        Properties preferences=new Properties();preferences.setProperty("enabled",Boolean.toString(value));
        try {Files.createDirectories(PREFERENCES.getParent());try(var out=Files.newOutputStream(PREFERENCES)){preferences.store(out,"Chest profit display");}}
        catch(java.io.IOException e){org.slf4j.LoggerFactory.getLogger("dragsim_market").warn("Could not save chest display preference ({})",e.getClass().getSimpleName());}
    }
    static void init() {
        try {
            Class<?> theme=Class.forName("com.endsight.ui.Theme");
            for(String key:List.of("bg","text","muted","line","pos","neg"))THEME.put(key,theme.getMethod(key));
        } catch(ReflectiveOperationException | LinkageError ignored) {THEME.clear();}
        if(Files.isRegularFile(PREFERENCES))try(var in=Files.newInputStream(PREFERENCES)){
            Properties preferences=new Properties();preferences.load(in);enabled=Boolean.parseBoolean(preferences.getProperty("enabled","true"));
        }catch(java.io.IOException ignored){ }
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if(!enabled || !MarketApi.ready() || !Market.onDragsim(mc) || !(mc.screen instanceof AbstractContainerScreen<?> current) || !ChestPrices.menu(current.getTitle().getString())) {
                screen=null;rewards=List.of();read=List.of();stamps=List.of();shown=List.of();return;
            }
            long now=System.currentTimeMillis();
            if(current==screen && now<nextRead)return;
            if(current!=screen){screen=current;read=List.of();fee=null;rewards=List.of();}
            nextRead=now+250;
            List<ItemStack> stacks=new ArrayList<>();
            for(var slot:current.getMenu().slots)if(!(slot.container instanceof Inventory))stacks.add(slot.getItem());
            boolean same=stacks.size()==read.size();
            for(int i=0;same&&i<stacks.size();i++) {
                ItemStack stack=stacks.get(i);
                same=stack==read.get(i) && stamps.get(i*3)==stack.get(DataComponents.LORE)
                        && stamps.get(i*3+1)==stack.get(DataComponents.CUSTOM_DATA) && stamps.get(i*3+2)==stack.get(DataComponents.CUSTOM_NAME);
            }
            if(!same)read(stacks);
            price();
        });
        // The label mixin keeps the native tooltip above this panel. This listener only
        // releases references when the screen closes, including a disconnect.
        ScreenEvents.AFTER_INIT.register((mc,current,w,h)->ScreenEvents.remove(current).register(s->{if(s==screen){screen=null;read=List.of();rewards=List.of();shown=List.of();}}));
    }
    private static void read(List<ItemStack> stacks) {
        read=List.copyOf(stacks);fee=null;hasRewards=false;
        List<Object> changed=new ArrayList<>();
        for(ItemStack stack:stacks){changed.add(stack.get(DataComponents.LORE));changed.add(stack.get(DataComponents.CUSTOM_DATA));changed.add(stack.get(DataComponents.CUSTOM_NAME));}
        stamps=changed;
        List<Reward> found=new ArrayList<>();
        for(ItemStack stack:stacks) {
            if(stack.isEmpty())continue;
            var data=stack.get(DataComponents.LORE);
            List<String> lore=data==null?List.of():data.lines().stream().map(Component::getString).toList();
            String name=ChestPrices.plain(stack.getHoverName().getString());
            Long price=ChestPrices.fee(name,lore);if(price!=null)fee=price;
            int amount=ChestPrices.amount(lore);
            // The reward icons explicitly invite purchasing the chest. Inventory items,
            // navigation and decorative stacks cannot enter the loot value.
            if(amount>0 && lore.stream().map(ChestPrices::plain).anyMatch(l->l.contains("purchase")&&l.contains("chest")||l.equals("these rewards!"))) {
                hasRewards=true;
                if(name.endsWith(" Essence"))continue;
                found.add(new Reward(stack,amount,name,ChestPrices.zero(name)));
            }
        }
        rewards=List.copyOf(found);
    }
    private static void price() {
        double total=0;int missing=0,zero=0;
        for(Reward reward:rewards) {
            if(reward.zero){zero++;continue;}
            Double value=ChestPrices.median(MarketTooltip.quote(reward.stack),reward.amount);
            if(value==null)missing++;else total+=value;
        }
        List<Component> lines=new ArrayList<>();
        lines.add(Component.literal("Chest profit").withColor(0xE9E7E1));
        lines.add(Component.literal("DSM medians · estimate").withColor(0xA0A3AD));
        lines.add(Component.literal("Loot   "+NUMBERS.format(total)+(missing>0?" + ?":"")).withColor(0xE9E7E1));
        lines.add(Component.literal("Chest  "+(fee==null?"—":NUMBERS.format(fee))).withColor(0xA0A3AD));
        boolean complete=fee!=null && missing==0 && hasRewards;
        double profit=total-(fee==null?0:fee);
        lines.add(Component.literal(complete?(profit>=0?"Profit +":"Loss −")+NUMBERS.format(Math.abs(profit)):"Profit unavailable").withColor(complete?(profit>=0?0x6FCE8B:0xEC7A70):0xA0A3AD));
        if(missing>0)lines.add(Component.literal(missing+" drop"+(missing==1?"":"s")+" without a median").withColor(0xA0A3AD));
        if(zero>0)lines.add(Component.literal(zero+" consumable"+(zero==1?"":"s")+" valued at 0").withColor(0xA0A3AD));
        shown=List.copyOf(lines);
        lootText=NUMBERS.format(total)+(missing>0?" + ?":"");costText=fee==null?"—":NUMBERS.format(fee);
        profitLabel=complete?(profit>=0?"Profit":"Loss"):"Profit";
        profitText=complete?(profit>=0?"+":"−")+NUMBERS.format(Math.abs(profit)):"—";
        boolean positive=profit>=0;unknown=missing;ignored=zero;
        missingText=missing>0?missing+" drop"+(missing==1?"":"s")+" without a median":"";
        zeroText=zero>0?zero+" consumable"+(zero==1?"":"s")+" valued at 0":"";
        var font=Minecraft.getInstance().font;
        panelWidth=Math.max(160,Math.max(font.width(lootText),font.width(profitText))+font.width("Chest")+32);
        panelWidth=Math.max(panelWidth,Math.max(font.width(missingText),font.width(zeroText))+16);
        background=(colour("bg",background)&0xFFFFFF)|0xF0000000;
        foreground=colour("text",foreground);muted=colour("muted",muted);lineColour=colour("line",lineColour);
        profitColour=complete?colour(positive?"pos":"neg",positive?0xFF6FCE8B:0xFFEC7A70):muted;
    }
    private static int colour(String key,int fallback) {
        try {var method=THEME.get(key);return method==null?fallback:(Integer)method.invoke(null);}catch(ReflectiveOperationException ignored){return fallback;}
    }
    public static void drawLabels(AbstractContainerScreen<?> current,GuiGraphicsExtractor g,int left,int top) {
        if(current!=screen || shown.isEmpty())return;
        var font=Minecraft.getInstance().font;
        int width=panelWidth,h=91+(unknown>0?12:0)+(ignored>0?12:0),x=-width-8,y=0;
        // Keep the panel in the empty margin rather than crowding the native slots.
        if(left+x<4){x=0;y=-h-6;if(top+y<4)return;}
        g.fill(x,y+3,x+width,y+h-3,background);
        g.fill(x+1,y+1,x+width-1,y+3,background);g.fill(x+1,y+h-3,x+width-1,y+h-1,background);
        g.fill(x+3,y,x+width-3,y+1,background);g.fill(x+3,y+h-1,x+width-3,y+h,background);
        g.text(font,"Chest profit",x+8,y+8,foreground,false);
        g.text(font,"DSM medians · estimate",x+8,y+22,muted,false);
        g.fill(x+8,y+35,x+width-8,y+36,lineColour);
        row(g,font,"Loot",lootText,x,y+43,width,foreground);
        row(g,font,"Chest",costText,x,y+55,width,foreground);
        g.fill(x+8,y+69,x+width-8,y+70,lineColour);
        row(g,font,profitLabel,profitText,x,y+77,width,profitColour);
        int noteY=y+91;
        if(unknown>0){g.text(font,missingText,x+8,noteY,muted,false);noteY+=12;}
        if(ignored>0)g.text(font,zeroText,x+8,noteY,muted,false);
    }
    private static void row(GuiGraphicsExtractor g,net.minecraft.client.gui.Font font,String label,String value,int x,int y,int width,int colour) {
        g.text(font,label,x+8,y,muted,false);g.text(font,value,x+width-8-font.width(value),y,colour,false);
    }
}
