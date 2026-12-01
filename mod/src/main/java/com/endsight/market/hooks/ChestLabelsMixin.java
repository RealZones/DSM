package com.endsight.market.hooks;

import com.endsight.market.DungeonChestProfit;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
abstract class ChestLabelsMixin {
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Inject(method="extractLabels",at=@At("TAIL"))
    private void dsm$chest(GuiGraphicsExtractor g,int mouseX,int mouseY,CallbackInfo info) {
        DungeonChestProfit.drawLabels((AbstractContainerScreen<?>)(Object)this,g,leftPos,topPos);
    }
}
