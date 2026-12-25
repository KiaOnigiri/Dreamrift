package com.windykindy49.dreamrift.mixin.deep;

import com.windykindy49.dreamrift.deep.wakeful.Works;
import net.minecraft.block.Block;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.intprovider.IntProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** There is more in a vein for a pick that has known many of them. */
@Mixin(Block.class)
public abstract class WakeOreMixin {
    @Shadow
    protected abstract void dropExperience(ServerWorld world, BlockPos pos, int size);

    @Inject(method = "dropExperienceWhenMined(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/math/intprovider/IntProvider;)V", at = @At("TAIL"))
    private void dreamrift$vein(ServerWorld world, BlockPos pos, ItemStack tool, IntProvider experience, CallbackInfo ci) {
        if (EnchantmentHelper.getLevel(Enchantments.SILK_TOUCH, tool) == 0) {
            int more = Works.vein(tool, experience.get(world.random));
            if (more > 0) {
                this.dropExperience(world, pos, more);
            }
        }
    }
}
