package com.windykindy49.dreamrift.deep.item;

import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.entity.HarpoonEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** What one brings up from the fourth and the fifth layer, and uses on both sides of sleep. */
public final class DeepTools {
    private DeepTools() {
    }

    /** A harpoon on a line: what is light comes to one's hand, and one's hand goes to what is heavy, or to a wall. Used again while it is out, it lets go. */
    public static class Harpoon extends Item {
        public Harpoon(Settings settings) {
            super(settings);
        }

        @Override
        public UseAction getUseAction(ItemStack stack) {
            return UseAction.NONE;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!world.isClient()) {
                HarpoonEntity out = HarpoonEntity.of(user);
                if (out != null) {
                    out.letGo();
                } else {
                    Vec3d look = user.getRotationVec(1.0F);
                    HarpoonEntity h = DeepThings.HARPOON.create(world);
                    h.by(user);
                    h.fling(user, user.getEyePos().add(look.multiply(0.5)).add(0.0, -0.12, 0.0), look);
                    world.spawnEntity(h);
                    world.playSound(null, user.getBlockPos(), DeepSounds.HARPOON_THROW, SoundCategory.PLAYERS, 1.0F, 0.96F + world.getRandom().nextFloat() * 0.08F);
                    stack.damage(1, user, p -> p.sendToolBreakStatus(hand));
                    user.getItemCooldownManager().set(this, 10);
                }
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        @Override
        public int getEnchantability() {
            return 1;
        }
    }
}
