package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.item.BedItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Dust. By day a grey ball of fluff under the wardrobe; in the dark it has eyes, and hops, and where two of them meet there is one of
 * twice the size. Broken it falls apart into smaller ones; water makes an end of it.
 */
public class DustEntity extends Foe implements ShotEntity.Washed {
    private static final TrackedData<Byte> MASS = DataTracker.registerData(DustEntity.class, TrackedDataHandlerRegistry.BYTE);
    /** How many can roll into one. */
    public static int HEAVIEST = 6;
    /** How much life there is in each of them, in half hearts. */
    public static float LIFE = 8.0F;
    /** How far off others are company for it, in blocks. */
    private static final double FLOCK = 7.0;
    private DustEntity mate;
    private boolean wet;
    private int hop, joins = 60;
    private float lost;
    /** For the client: how it is squashed and stretched by its hops. */
    public float squash, squashWas;
    private boolean aground;

    public DustEntity(EntityType<? extends DustEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 8.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 2.0).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(MASS, (byte)1);
    }

    public int mass() {
        return this.dataTracker.get(MASS);
    }

    public void weigh(int mass) {
        this.dataTracker.set(MASS, (byte)Math.max(1, Math.min(HEAVIEST, mass)));
        this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(LIFE * this.mass());
        this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(1.5 + this.mass() * 0.75);
        this.setHealth(this.getMaxHealth());
    }

    @Override
    protected float own() {
        return 0.85F + (float)Math.cbrt(this.mass() - 1) * 0.62F;
    }

    @Override
    public float dread() {
        return 0.35F + this.mass() * 0.15F;
    }

    @Override
    public void tick() {
        super.tick();
        this.squashWas = this.squash;
        if (this.isOnGround() && !this.aground) {
            this.squash = -0.35F;
        } else if (!this.isOnGround() && this.aground) {
            this.squash = 0.45F;
        }
        this.aground = this.isOnGround();
        this.squash *= 0.72F;
        if (!this.getWorld().isClient() && !this.thing()) {
            if (this.hop > 0) {
                this.hop--;
            }
            if (--this.joins <= 0) {
                this.joins = 8 + this.random.nextInt(6);
                this.join();
            }
        }
    }

    /** Of those that are up near by the nearest is its company; and those that touch become one. */
    private void join() {
        this.mate = null;
        for (DustEntity other : this.getWorld().getEntitiesByClass(DustEntity.class, this.getBoundingBox().expand(FLOCK), e -> e != this && e.isAlive() && !e.thing())) {
            if (this.mate == null || other.squaredDistanceTo(this) < this.mate.squaredDistanceTo(this)) {
                this.mate = other;
            }
            if (this.mass() + other.mass() <= HEAVIEST && this.mass() >= other.mass() && other.getBoundingBox().intersects(this.getBoundingBox().expand(0.9))) {
                float hurt = this.getMaxHealth() - this.getHealth() + other.getMaxHealth() - other.getHealth();
                this.weigh(this.mass() + other.mass());
                this.setHealth(Math.max(1.0F, this.getMaxHealth() - hurt));
                this.joins = 100;
                other.discard();
                this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.DUST_MERGE, SoundCategory.HOSTILE, 0.7F, 1.3F - this.mass() * 0.1F);
                this.fluff(12);
                return;
            }
        }
    }

    public void fluff(int n) {
        if (this.getWorld() instanceof ServerWorld sw) {
            sw.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, com.windykindy49.dreamrift.bed.block.BedBlocks.DUST.getDefaultState()), this.getX(), this.getY() + this.getHeight() * 0.5, this.getZ(), n, this.getWidth() * 0.3,
                this.getHeight() * 0.3, this.getWidth() * 0.3, 0.05);
        }
    }

    @Override
    protected void go(Vec3d to, boolean hunts) {
        if (this.hop > 0 || !this.isOnGround()) {
            return;
        }
        Vec3d way = to.subtract(this.getPos()).multiply(1.0, 0.0, 1.0);
        double far = way.length();
        if (far < 0.3) {
            return;
        }
        way = way.multiply(1.0 / far);
        if (!hunts && this.mate != null && this.mate.isAlive() && this.mate.squaredDistanceTo(this) > 0.8) {
            // on its way it keeps to the others
            Vec3d by = this.mate.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0).normalize();
            Vec3d both = way.add(by.multiply(0.7));
            way = both.lengthSquared() < 0.05 ? way : both.normalize();
        }
        // (they do not all hop alike, nor quite straight)
        way = way.rotateY((this.random.nextFloat() - 0.5F) * (hunts ? 0.3F : 0.7F));
        double pace = (hunts ? 0.40 : 0.36) * Math.min(1.0, far / 2.0 + 0.4);
        this.face(this.getPos().add(way), 180.0F);
        this.setVelocity(way.x * pace, 0.30 + (this.horizontalCollision ? 0.14 : 0.0), way.z * pace);
        this.velocityDirty = true;
        this.hop = 9 + this.random.nextInt(7) + this.mass();
        this.playSound(BedSounds.DUST_HOP, 0.35F, 1.35F - this.mass() * 0.09F + this.random.nextFloat() * 0.15F);
    }

    @Override
    protected void bite(LivingEntity target) {
        if (target.damage(this.getDamageSources().mobAttack(this), this.blow())) {
            Vec3d push = target.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0).normalize();
            target.addVelocity(push.x * 0.25, 0.12, push.z * 0.25);
        }
        this.setVelocity(this.getVelocity().add(0.0, 0.25, 0.0));
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        float before = this.getHealth();
        boolean hurt = super.damage(source, amount);
        if (hurt && this.isAlive() && !this.getWorld().isClient() && this.mass() > 1) {
            this.lost += before - this.getHealth();
            // a piece comes off it, and lies dazed for a moment: that is the time to break it too
            while (this.lost >= LIFE && this.mass() > 1) {
                this.lost -= LIFE;
                float left = this.getHealth();
                this.weigh(this.mass() - 1);
                this.setHealth(Math.min(left, this.getMaxHealth()));
                if (!this.wet) {
                    this.piece();
                }
            }
        }
        if (hurt) {
            this.fluff(8);
        }
        return hurt;
    }

    private void piece() {
        DustEntity d = new DustEntity(BedEntities.DUST, this.getWorld());
        d.wakes = this.wakes;
        d.weigh(1);
        d.hop = 25;
        d.joins = 120;
        double a = this.random.nextDouble() * Math.PI * 2.0;
        d.refreshPositionAndAngles(this.getX(), this.getY() + 0.4, this.getZ(), this.random.nextFloat() * 360.0F, 0.0F);
        d.setVelocity(Math.cos(a) * 0.3, 0.35, Math.sin(a) * 0.3);
        this.getWorld().spawnEntity(d);
        if (this.run() != null) {
            this.run().foes.add(d);
        }
    }

    /** Water: it is mud, and then it is nothing. What water takes off it does not hop away. */
    @Override
    public void wash(Entity by) {
        this.timeUntilRegen = 0;
        this.wet = true;
        this.damage(by instanceof LivingEntity l ? this.getDamageSources().mobProjectile(this, l) : this.getDamageSources().generic(), 5.0F);
        this.wet = false;
    }

    @Override
    protected void dropLoot(DamageSource source, boolean causedByPlayer) {
        for (int i = 0; i < this.mass(); i++) {
            if (this.random.nextInt(3) == 0) {
                this.dropStack(new ItemStack(BedItems.COTTON));
            } else if (this.random.nextInt(6) == 0) {
                this.dropStack(new ItemStack(this.random.nextBoolean() ? BedItems.THREAD : BedItems.BEAD));
            }
        }
        this.fluff(24);
    }

    @Override
    protected void updatePostDeath() {
        // it is not there any more
        if (!this.getWorld().isClient()) {
            this.discard();
        }
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, net.minecraft.block.BlockState state, net.minecraft.util.math.BlockPos landedPosition) {
        this.fallDistance = 0.0F;
    }

    /** What sniffs about in the dark; by day it is dust, and dust says nothing. */
    @Override
    protected SoundEvent getAmbientSound() {
        return this.thing() ? null : BedSounds.DUST_IDLE;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 160;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return BedSounds.DUST_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return BedSounds.DUST_GONE;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("mass", this.mass());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("mass")) {
            this.weigh(nbt.getInt("mass"));
        }
    }
}
