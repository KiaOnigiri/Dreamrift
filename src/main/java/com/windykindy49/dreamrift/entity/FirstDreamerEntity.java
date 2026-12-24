package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.plane.FirstDream;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * The First Dreamer, on his island where the streams begin: an old man sitting under a tree, waiting for the way back. He cannot be
 * hurt and cannot be moved. Spoken to, he answers.
 */
public class FirstDreamerEntity extends Entity {
    public FirstDreamerEntity(EntityType<?> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.setInvulnerable(true);
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity sp) {
            FirstDream.touch(sp, this);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }

    /** He breathes as sleepers do. */
    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient() && this.age % 130 == 60) {
            this.playSound(com.windykindy49.dreamrift.registry.ModSounds.FIRST_BREATH, 0.5F, 1.0F);
        }
    }
}
