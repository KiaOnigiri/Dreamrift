package com.windykindy49.dreamrift.waking;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/** A mask of oneself. Thrown, it leaves one's own likeness standing where it falls ({@link SecondFace}). */
public class WakingFaceItem extends Item {
    public WakingFaceItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack mask = user.getStackInHand(hand);
        if (user instanceof ServerPlayerEntity p) {
            WakingFaceEntity thrown = new WakingFaceEntity(world, p);
            thrown.setItem(mask.copyWithCount(1));
            thrown.setVelocity(p, p.getPitch(), p.getYaw(), 0.0F, 1.1F, 0.4F);
            world.spawnEntity(thrown);
            SecondFace.thrown(p, thrown, thrown.getStack());
            world.playSound(null, p.getX(), p.getY(), p.getZ(), WakingThings.FACE_THROWN, SoundCategory.PLAYERS, 0.7F, 1.0F);
            p.getItemCooldownManager().set(this, SecondFace.REST);
            // it comes back of itself: there is only the one
            mask.decrement(1);
        }
        return TypedActionResult.success(mask, world.isClient());
    }
}
