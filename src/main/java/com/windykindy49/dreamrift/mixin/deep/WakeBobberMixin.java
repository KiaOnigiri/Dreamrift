package com.windykindy49.dreamrift.mixin.deep;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.windykindy49.dreamrift.deep.wakeful.Lines;
import java.util.List;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A woken rod: how long one waits for a bite, how lucky one is, and what it is that has bitten. */
@Mixin(FishingBobberEntity.class)
public abstract class WakeBobberMixin {
    @Shadow
    private int waitCountdown;

    @Inject(method = "tickFishingLogic(Lnet/minecraft/util/math/BlockPos;)V", at = @At("HEAD"))
    private void dreamrift$bites(BlockPos pos, CallbackInfo ci) {
        if (this.waitCountdown > 2) {
            this.waitCountdown -= Lines.bites((FishingBobberEntity)(Object)this);
        }
    }

    @ModifyArg(method = "use(Lnet/minecraft/item/ItemStack;)I", at = @At(value = "INVOKE", target = "Lnet/minecraft/loot/context/LootContextParameterSet$Builder;luck(F)Lnet/minecraft/loot/context/LootContextParameterSet$Builder;"))
    private float dreamrift$luck(float luck) {
        return luck + Lines.luck((FishingBobberEntity)(Object)this);
    }

    @ModifyExpressionValue(method = "use(Lnet/minecraft/item/ItemStack;)I", at = @At(value = "INVOKE", target = "Lnet/minecraft/loot/LootTable;generateLoot(Lnet/minecraft/loot/context/LootContextParameterSet;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"))
    private it.unimi.dsi.fastutil.objects.ObjectArrayList<ItemStack> dreamrift$caught(it.unimi.dsi.fastutil.objects.ObjectArrayList<ItemStack> all, ItemStack rod) {
        List<ItemStack> now = Lines.caught((FishingBobberEntity)(Object)this, rod, all);
        return now == all ? all : new it.unimi.dsi.fastutil.objects.ObjectArrayList<>(now);
    }
}
