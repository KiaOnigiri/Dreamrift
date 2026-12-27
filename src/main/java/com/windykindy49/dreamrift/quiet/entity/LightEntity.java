package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.quiet.QuietThings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** A drop of moonlight: what is left of somebody dark who has been driven off. It falls softly, lies there and shines, and goes to whoever comes near. */
public class LightEntity extends Entity {
    /** From how far off it goes to somebody. */
    public static double DRAWN = 4.0;
    private PlayerEntity to;

    public LightEntity(EntityType<? extends LightEntity> type, World world) {
        super(type, world);
    }

    /** So many of them, from one spot. */
    public static void scatter(ServerWorld world, Vec3d at, int many) {
        for (int n = 0; n < many; n++) {
            LightEntity e = new LightEntity(QuietThings.LIGHT, world);
            e.refreshPositionAndAngles(at.x, at.y, at.z, world.random.nextFloat() * 360.0F, 0.0F);
            e.setVelocity((world.random.nextDouble() - 0.5) * 0.24, 0.16 + world.random.nextDouble() * 0.14, (world.random.nextDouble() - 0.5) * 0.24);
            world.spawnEntity(e);
        }
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    public void tick() {
        super.tick();
        Vec3d v = this.getVelocity();
        if (this.age % 10 == 3 || this.to != null && (!this.to.isAlive() || this.to.isSpectator() || this.to.squaredDistanceTo(this) > DRAWN * DRAWN * 2.0)) {
            this.to = this.age < 12 ? null : this.getWorld().getClosestPlayer(this, DRAWN);
        }
        if (this.to != null) {
            Vec3d way = this.to.getPos().add(0.0, this.to.getStandingEyeHeight() * 0.5, 0.0).subtract(this.getPos());
            double far = way.length();
            v = v.multiply(0.88).add(way.multiply(1.0 / Math.max(0.2, far)).multiply(0.05 + 0.09 * Math.max(0.0, 1.0 - far / DRAWN)));
            if (!this.getWorld().isClient() && far < 0.9 && this.to instanceof ServerPlayerEntity p) {
                this.taken(p);
                return;
            }
        } else {
            v = new Vec3d(v.x * 0.94, Math.max(-0.14, v.y - 0.02), v.z * 0.94);
        }
        this.setVelocity(v);
        this.noClip = this.to != null;
        this.move(MovementType.SELF, this.getVelocity());
        if (this.isOnGround()) {
            this.setVelocity(this.getVelocity().multiply(0.7, -0.35, 0.7));
        }
        if (this.getY() < this.getWorld().getBottomY() - 8) {
            this.discard();
        }
    }

    private void taken(ServerPlayerEntity p) {
        ItemStack one = new ItemStack(QuietThings.MOONLIGHT);
        if (!p.getInventory().insertStack(one)) {
            this.to = null;
            return;
        }
        this.getWorld().playSound(null, p.getX(), p.getBodyY(0.5), p.getZ(), QuietThings.LIGHT_TAKEN, SoundCategory.PLAYERS, 0.35F, 0.9F + this.random.nextFloat() * 0.35F);
        this.discard();
    }

    @Override
    protected MoveEffect getMoveEffect() {
        return MoveEffect.NONE;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
