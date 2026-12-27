package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Stay;
import com.windykindy49.dreamrift.hotel.Tremble;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** A bill of the master's, thrown so that it cuts. It flies straight on, turning about itself, and slowly enough to step out of its way; whoever strikes at it tears it up. */
public class BillEntity extends Entity {
    /** What it does, in halves of a heart, and for how long it flies, in ticks. */
    public static float CUTS = 3.0F;
    public static int FLIES = 58;

    public BillEntity(EntityType<? extends BillEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
    }

    @Override
    protected void initDataTracker() {
    }

    public BillEntity thrown(Vec3d by) {
        this.setVelocity(by);
        this.velocityDirty = true;
        this.setYaw((float)(net.minecraft.util.math.MathHelper.atan2(by.z, by.x) * 180.0 / Math.PI) - 90.0F);
        return this;
    }

    @Override
    public void tick() {
        super.tick();
        this.setPosition(this.getPos().add(this.getVelocity()));
        if (this.getWorld().isClient()) {
            return;
        }
        if (this.age > FLIES || !this.getWorld().getBlockState(this.getBlockPos()).getCollisionShape(this.getWorld(), this.getBlockPos()).isEmpty() && this.age > 3) {
            this.torn();
            return;
        }
        for (PlayerEntity p : this.getWorld().getPlayers()) {
            if (p instanceof ServerPlayerEntity s && !p.isCreative() && !p.isSpectator() && p.getBoundingBox().expand(0.18).contains(this.getPos())) {
                Lodger l = Stay.lodger(p);
                if (l != null && !l.crossing()) {
                    p.damage(p.getDamageSources().mobAttack(null), Hotel.gentle() ? CUTS / 2.0F : CUTS);
                    Tremble.fright(l, 4.0F);
                    this.getWorld().playSound(null, s.getX(), s.getY(), s.getZ(), HotelSounds.BILL_CUTS, SoundCategory.HOSTILE, 0.9F, 1.0F);
                    this.discard();
                    return;
                }
            }
        }
    }

    private void torn() {
        if (this.getWorld() instanceof ServerWorld w) {
            w.spawnParticles(new net.minecraft.particle.ItemStackParticleEffect(net.minecraft.particle.ParticleTypes.ITEM, new net.minecraft.item.ItemStack(net.minecraft.item.Items.PAPER)), this.getX(), this.getY(), this.getZ(), 5, 0.1, 0.1, 0.1, 0.04);
        }
        this.discard();
    }

    @Override
    public boolean canHit() {
        return true;
    }

    @Override
    public float getTargetingMargin() {
        return 0.35F;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient() && !this.isRemoved() && source.getAttacker() instanceof PlayerEntity) {
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), HotelSounds.PAPER_TEARS, SoundCategory.PLAYERS, 0.7F, 1.5F);
            this.torn();
            return true;
        }
        return false;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound n) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound n) {
    }

    @Override
    public boolean isOnFire() {
        return false;
    }

    /** Whoever leads them all. */
    public static void clear(World world, net.minecraft.util.math.Box in) {
        for (Entity e : world.getEntitiesByClass(BillEntity.class, in, e -> true)) {
            e.discard();
        }
    }
}
