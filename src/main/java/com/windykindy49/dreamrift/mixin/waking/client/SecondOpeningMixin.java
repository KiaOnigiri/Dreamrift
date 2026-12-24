package com.windykindy49.dreamrift.mixin.waking.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.windykindy49.dreamrift.waking.client.Reading;
import net.minecraft.client.gui.screen.ingame.BookScreen;
import net.minecraft.text.StringVisitable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** And in a book, the second time one opens it. */
@Mixin(BookScreen.class)
public abstract class SecondOpeningMixin {
    @Shadow
    private BookScreen.Contents contents;
    @Shadow
    private int pageIndex;
    private boolean dreamrift$told;

    @Inject(method = "init", at = @At("HEAD"))
    private void dreamrift$opened(CallbackInfo ci) {
        if (!this.dreamrift$told && this.contents.getPageCount() > 0) {
            this.dreamrift$told = true;
            Reading.opened(this.contents.getPageCount() + this.contents.getPage(0).getString());
        }
    }

    @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screen/ingame/BookScreen$Contents;getPage(I)Lnet/minecraft/text/StringVisitable;"))
    private StringVisitable dreamrift$otherwise(StringVisitable page) {
        return Reading.page(page, this.pageIndex);
    }
}
