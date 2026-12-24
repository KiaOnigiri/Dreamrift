package com.windykindy49.dreamrift.entity;

import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;

/**
 * The guard of the Black Crypt. It stands before the sealed door and lets no one near it. It cannot be killed: beaten down, it kneels
 * for a while and rises whole. The key to the door is not on it. The key is in its dream: the guard has to be put to sleep, and its
 * dream entered with the spindle.
 */
public class CryptGuardEntity extends HostileEntity {
    private static final TrackedData<Boolean> KNEELING = DataTracker.registerData(CryptGuardEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private BlockPos post;
    private float postYaw;
    private int kneel;
    private boolean mortal;

    public CryptGuardEntity(EntityType<? extends CryptGuardEntity> type, World world) {
        super(type, world);
        this.experiencePoints = 0;
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 100.0).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 9.0)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0).add(EntityAttributes.GENERIC_ARMOR, 16.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(KNEELING, false);
    }

    /** Whatever is done to it, a breath of life stays in it; only the world itself can take that. */
    @Override
    public void setHealth(float health) {
        super.setHealth(this.mortal ? health : Math.max(health, 1.0F));
    }

    public boolean isKneeling() {
        return this.dataTracker.get(KNEELING);
    }

    public void setPost(BlockPos post, float yaw) {
        this.post = post.toImmutable();
        this.postYaw = yaw;
    }

    @Override
    public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason reason, EntityData data, NbtCompound nbt) {
        this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
        this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0F);
        if (this.post == null) {
            this.setPost(this.getBlockPos(), this.getYaw());
        }
        return super.initialize(world, difficulty, reason, data, nbt);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, true) {
            @Override
            public boolean canStart() {
                return !CryptGuardEntity.this.isKneeling() && super.canStart();
            }

            @Override
            public boolean shouldContinue() {
                return !CryptGuardEntity.this.isKneeling() && super.shouldContinue();
            }
        });
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (this.post == null) {
            this.setPost(this.getBlockPos(), this.getYaw());
        }
        if (this.getMainHandStack().isEmpty()) {
            this.equipStack(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            this.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.0F);
        }
        if (this.hasStatusEffect(ModEffects.SLEEP)) {
            this.setTarget(null);
            return;
        }
        if (this.kneel > 0) {
            this.setTarget(null);
            this.getNavigation().stop();
            if (this.age % 10 == 0) {
                this.heal(this.getMaxHealth() / 20.0F);
            }
            if (--this.kneel == 0) {
                this.dataTracker.set(KNEELING, false);
                this.setHealth(this.getMaxHealth());
                this.playSound(ModSounds.GUARD_ALERT, 1.0F, 0.85F);
            }
            return;
        }
        Vec3d home = Vec3d.ofBottomCenter(this.post);
        LivingEntity target = this.getTarget();
        if (target != null && (!target.isAlive() || target.squaredDistanceTo(home) > 14.0 * 14.0 || target instanceof PlayerEntity p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(null);
            target = null;
        }
        if (target == null && this.age % 10 == 0) {
            // whoever comes to the door
            PlayerEntity near = this.getWorld().getClosestPlayer(home.x, home.y, home.z, 5.0, e -> e instanceof PlayerEntity p && !p.isCreative() && !p.isSpectator());
            if (near != null && this.canSee(near)) {
                this.setTarget(near);
                this.playSound(ModSounds.GUARD_ALERT, 1.2F, 1.0F);
            }
        }
        if (target == null) {
            if (this.squaredDistanceTo(home) > 1.5) {
                if (this.getNavigation().isIdle()) {
                    this.getNavigation().startMovingTo(home.x, home.y, home.z, 0.9);
                }
            } else {
                this.getNavigation().stop();
                this.setYaw(this.postYaw);
                this.bodyYaw = this.postYaw;
                if (this.age % 40 == 0 && this.getHealth() < this.getMaxHealth()) {
                    this.heal(4.0F);
                }
            }
        }
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (this.getWorld().isClient() && this.hasStatusEffect(ModEffects.SLEEP) && this.age % 30 == 0) {
            this.getWorld().addParticle(ModParticles.ZZZ, this.getX(), this.getY() + this.getHeight() + 0.2, this.getZ(), 0.01, 0.03, 0.0);
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(DamageTypes.GENERIC_KILL) || source.isOf(DamageTypes.OUT_OF_WORLD) || this.getWorld().isClient()) {
            this.mortal = true;
            return super.damage(source, amount);
        }
        if (this.isKneeling()) {
            return false;
        }
        boolean hurt = super.damage(source, amount);
        if (this.getHealth() <= 1.5F) {
            // it is not killed: it goes down on one knee, and gets up again
            this.kneel = 240;
            this.dataTracker.set(KNEELING, true);
            this.setTarget(null);
            this.playSound(ModSounds.GUARD_DEATH, 1.2F, 1.0F);
            ((ServerWorld)this.getWorld()).spawnParticles(ModParticles.NIGHTMARE_DUST, this.getX(), this.getBodyY(0.5), this.getZ(), 20, 0.3, 0.6, 0.3, 0.02);
        } else if (hurt && source.getAttacker() instanceof LivingEntity by && !(by instanceof PlayerEntity p && (p.isCreative() || p.isSpectator()))) {
            this.setTarget(by);
        }
        return hurt;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.post != null) {
            nbt.put("Post", NbtHelper.fromBlockPos(this.post));
            nbt.putFloat("PostYaw", this.postYaw);
        }
        nbt.putInt("Kneel", this.kneel);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Post")) {
            this.post = NbtHelper.toBlockPos(nbt.getCompound("Post"));
            this.postYaw = nbt.getFloat("PostYaw");
        }
        this.kneel = nbt.getInt("Kneel");
        this.dataTracker.set(KNEELING, this.kneel > 0);
    }

    /** On Peaceful the game takes its monsters away. This one stands in a place of the mod that is built upon it, and stays: its blow does no harm there, as the game has it. */
    @Override
    protected boolean isDisallowedInPeaceful() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isKneeling() ? null : ModSounds.GUARD_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.GUARD_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.GUARD_DEATH;
    }

    @Override
    protected void playStepSound(net.minecraft.util.math.BlockPos pos, net.minecraft.block.BlockState state) {
        this.playSound(ModSounds.GUARD_STEP, 0.35F, 0.95F + this.random.nextFloat() * 0.1F);
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 260;
    }

    @Override
    public boolean tryAttack(net.minecraft.entity.Entity target) {
        this.playSound(ModSounds.GUARD_SWING, 0.9F, 0.95F + this.random.nextFloat() * 0.1F);
        return super.tryAttack(target);
    }
}
