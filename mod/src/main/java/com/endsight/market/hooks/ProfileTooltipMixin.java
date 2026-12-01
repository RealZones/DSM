package com.endsight.market.hooks;

import com.endsight.market.MarketTooltip;
import com.endsight.market.ProfileMarketTooltip;
import com.google.gson.JsonObject;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;

@Pseudo
@Mixin(targets="com.endsight.profile.ProfileTooltipCache",remap=false)
abstract class ProfileTooltipMixin {
    @Inject(method="get",at=@At("HEAD"),cancellable=true)
    private void dsm$sharedPrices(@Coerce Object source,@Coerce Object item,JsonObject estimate,boolean catalog,int muted,int dim,CallbackInfoReturnable<List<Component>> info) {
        if(catalog || !MarketTooltip.active()) return;
        List<Component> lines=ProfileMarketTooltip.get(source,item);
        if(lines!=null) info.setReturnValue(lines);
    }
}
