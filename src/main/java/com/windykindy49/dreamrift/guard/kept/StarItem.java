package com.windykindy49.dreamrift.guard.kept;

import com.windykindy49.dreamrift.core.Stars;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** What is left of a star that has fallen, small enough for a pocket. Held up and let go it is back among the others: one star more for the constellations of whoever has let it go. */
final class StarItem extends Item {
    StarItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world instanceof ServerWorld w && user instanceof ServerPlayerEntity p) {
            Stars.earn(p, "fallen");
            w.playSound(null, p.getX(), p.getEyeY(), p.getZ(), KeptThings.GIVEN, SoundCategory.PLAYERS, 1.0F, 1.0F);
            for (int i = 0; i < 26; i++) {
                // it goes up, and is a line of light for a moment
                w.spawnParticles(KeptThings.SPARK, p.getX(), p.getEyeY() + 0.4 + i * 0.55, p.getZ(), 1, 0.02 + i * 0.004, 0.0, 0.02 + i * 0.004, 0.0);
            }
            p.incrementStat(Stats.USED.getOrCreateStat(this));
            if (!p.getAbilities().creativeMode) {
                stack.decrement(1);
            }
        }
        return TypedActionResult.success(stack, world.isClient());
    }
}
