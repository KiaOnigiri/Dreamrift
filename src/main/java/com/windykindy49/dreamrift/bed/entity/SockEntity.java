package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * All the socks that ever lost their other one, drawn over each other into a long striped snake. It winds itself round one's feet and takes
 * what is on them. It is not wicked, it only cannot find the one it belongs to: given a sock of its own pattern it rolls up with it and sleeps.
 */
public class SockEntity extends Foe {
    private static final TrackedData<Byte> PATTERN = DataTracker.registerData(SockEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Boolean> PAIRED = DataTracker.registerData(SockEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** The way it has come, by which its body lies: newest first. Kept on both sides, each for itself. */
    public static final int TRAIL = 60;
    public final Vec3d[] trail = new Vec3d[TRAIL];
    private ItemStack taken = ItemStack.EMPTY;
    private double wind;

    public SockEntity(EntityType<? extends SockEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 44.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.6).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(PATTERN, (byte)0);
        this.dataTracker.startTracking(PAIRED, false);
    }

    public int pattern() {
        return Math.floorMod(this.dataTracker.get(PATTERN), Toys.Sock.PATTERNS);
    }

    public void pattern(int p) {
        this.dataTracker.set(PATTERN, (byte)p);
    }

    /** It has found its other one, and is a pair of socks for good. */
    public boolean paired() {
        return this.dataTracker.get(PAIRED);
    }

    @Override
    protected boolean done() {
        return this.paired();
    }

    @Override
    public float dread() {
        return 0.9F;
    }

    @Override
    public void pictured(boolean lit) {
        super.pictured(lit);
        // it lies in a ring, so that all of it has room on the page, and the ring stirs a little as it breathes
        Vec3d at = this.getPos();
        double way = Math.PI / 2.0 + 0.35, round = 1.02 + 0.05 * Math.sin(this.age * 0.05);
        for (int i = 0; i < TRAIL; i++) {
            this.trail[i] = at;
            at = at.add(Math.cos(way) * 0.15, 0.0, Math.sin(way) * 0.15);
            way -= 0.15 / (round + 0.07 * Math.sin(i * 0.5 - this.age * 0.08));
        }
    }

    @Override
    public void tick() {
        super.tick();
        Vec3d at = this.getPos();
        if (this.trail[0] == null) {
            Vec3d back = Vec3d.fromPolar(0.0F, this.getYaw()).multiply(-0.16);
            for (int i = 0; i < TRAIL; i++) {
                this.trail[i] = at.add(back.multiply(i));
            }
        } else if (at.squaredDistanceTo(this.trail[0]) > 0.0225) {
            int n = Math.min(6, (int)(at.distanceTo(this.trail[0]) / 0.15));
            Vec3d from = this.trail[0];
            System.arraycopy(this.trail, 0, this.trail, n, TRAIL - n);
            for (int i = 0; i < n; i++) {
                this.trail[i] = at.lerp(from, i / (double)n);
            }
        }
    }

    @Override
    protected void go(Vec3d to, boolean hunts) {
        // from side to side, as such things go
        this.wind += 0.24;
        Vec3d way = to.subtract(this.getPos()).multiply(1.0, 0.0, 1.0);
        double far = way.length();
        if (far < 0.4) {
            return;
        }
        way = way.multiply(1.0 / far).rotateY((float)(Math.sin(this.wind) * Math.min(0.9, far * 0.25)));
        this.face(this.getPos().add(way), hunts ? 16.0F : 9.0F);
        double pace = hunts ? 0.30 : 0.23;
        Vec3d ahead = Vec3d.fromPolar(0.0F, this.getYaw()).multiply(pace);
        this.setVelocity(ahead.x, this.horizontalCollision && this.isOnGround() ? 0.42 : this.getVelocity().y, ahead.z);
        if (this.age % 13 == 0) {
            this.playSound(BedSounds.SOCK_SLIDE, 0.4F, 0.9F + this.random.nextFloat() * 0.2F);
        }
    }

    @Override
    protected void bite(LivingEntity target) {
        if (!target.damage(this.getDamageSources().mobAttack(this), this.blow())) {
            return;
        }
        this.playSound(BedSounds.SOCK_BITE, 0.8F, 1.0F);
        ItemStack worn = target.getEquippedStack(EquipmentSlot.FEET);
        if (this.taken.isEmpty() && !worn.isEmpty() && target instanceof PlayerEntity) {
            // it has them off one's feet, and gives them back when it is over
            this.taken = worn.copy();
            target.equipStack(EquipmentSlot.FEET, ItemStack.EMPTY);
        } else {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 2, false, false, true));
        }
    }

    @Override
    protected int pause() {
        return 32;
    }

    private void giveBack(PlayerEntity to) {
        if (!this.taken.isEmpty()) {
            ItemStack t = this.taken;
            this.taken = ItemStack.EMPTY;
            if (to != null && to.getEquippedStack(EquipmentSlot.FEET).isEmpty()) {
                to.equipStack(EquipmentSlot.FEET, t);
            } else {
                this.dropStack(t);
            }
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        if (held.isOf(BedItems.SOCK) && !this.paired()) {
            if (Toys.Sock.pattern(held) != this.pattern()) {
                if (!this.getWorld().isClient()) {
                    // not that one: it sniffs at it and is sad
                    this.playSound(BedSounds.SOCK_NO, 0.5F, 0.7F);
                }
                return ActionResult.success(this.getWorld().isClient());
            }
            if (!this.getWorld().isClient()) {
                held.decrement(1);
                this.dataTracker.set(PAIRED, true);
                this.giveBack(player);
                this.playSound(BedSounds.SOCK_SLEEP, 1.0F, 1.0F);
                ((net.minecraft.server.world.ServerWorld)this.getWorld()).spawnParticles(net.minecraft.particle.ParticleTypes.HEART, this.getX(), this.getY() + 1.2, this.getZ(), 5, 0.6, 0.4, 0.6, 0.0);
                this.dropStack(new ItemStack(BedItems.THREAD, 3));
                this.dropStack(new ItemStack(BedItems.COTTON, 2));
                if (player instanceof ServerPlayerEntity sp) {
                    BedLearn.paired(sp, this);
                }
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        return super.interactMob(player, hand);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return !this.paired() && super.damage(source, amount);
    }

    @Override
    protected void dropLoot(DamageSource source, boolean causedByPlayer) {
        this.giveBack(source.getAttacker() instanceof PlayerEntity p ? p : null);
        this.dropStack(new ItemStack(BedItems.THREAD, 2 + this.random.nextInt(3)));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.thing() || this.done() ? null : BedSounds.SOCK_IDLE;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 130;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return BedSounds.SOCK_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return BedSounds.SOCK_GONE;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.HOSTILE;
    }

    @Override
    public net.minecraft.util.math.Box getVisibilityBoundingBox() {
        return this.getBoundingBox().expand(9.0);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("pattern", this.pattern());
        nbt.putBoolean("paired", this.paired());
        nbt.put("taken", this.taken.writeNbt(new NbtCompound()));
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.pattern(nbt.getInt("pattern"));
        this.dataTracker.set(PAIRED, nbt.getBoolean("paired"));
        this.taken = ItemStack.fromNbt(nbt.getCompound("taken"));
    }
}
