package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.item.BedItems;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** The plush bear. He sits where he is put and nothing gets past him: whatever comes near goes for him, and he bears it. He is mended with cotton. */
public class BearEntity extends PathAwareEntity implements Friendly, Foe.Guard {
    /** How near a thing has to come for him to box its ears, in blocks, and how hard he does it. */
    public static double REACH = 2.6;
    public static float BLOW = 4.0F;
    /** How much of him one tuft of cotton makes good, in half hearts. */
    public static float COTTON = 16.0F;
    private UUID owner;
    private int rest;
    /** For the client: the swing of his paw. */
    public float swing, swingWas;

    public BearEntity(EntityType<? extends BearEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 90.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0);
    }

    public void of(PlayerEntity owner, ItemStack stack) {
        this.owner = owner.getUuid();
        this.setPersistent();
        if (stack.hasNbt() && stack.getNbt().contains("whole")) {
            this.setHealth(Math.max(1.0F, stack.getNbt().getFloat("whole")));
        }
    }

    @Override
    public boolean friendOf(Entity who) {
        return who instanceof PlayerEntity || who instanceof SoldierEntity;
    }

    @Override
    public double draws() {
        return 0.12;
    }

    @Override
    public void tick() {
        super.tick();
        this.swingWas = this.swing;
        this.swing = Math.max(0.0F, this.swing - 0.12F);
        this.setVelocity(this.getVelocity().multiply(0.0, 1.0, 0.0));
        if (this.getWorld().isClient() || --this.rest > 0) {
            return;
        }
        LivingEntity near = null;
        for (LivingEntity e : this.getWorld().getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(REACH, 1.0, REACH), e -> e.isAlive() && (e instanceof Foe f && !f.thing() || e instanceof HostileEntity))) {
            if (near == null || e.squaredDistanceTo(this) < near.squaredDistanceTo(this)) {
                near = e;
            }
        }
        if (near == null) {
            this.rest = 5;
            return;
        }
        this.rest = 22;
        this.setYaw((float)(MathHelper.atan2(near.getZ() - this.getZ(), near.getX() - this.getX()) * 57.2957763671875) - 90.0F);
        this.bodyYaw = this.headYaw = this.getYaw();
        this.getWorld().sendEntityStatus(this, (byte)62);
        this.playSound(BedSounds.BEAR, 0.7F, 0.9F + this.random.nextFloat() * 0.2F);
        if (near.damage(this.getDamageSources().mobAttack(this), BLOW)) {
            Vec3d push = near.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0).normalize();
            near.addVelocity(push.x * 0.75, 0.3, push.z * 0.75);
        }
    }

    @Override
    public void handleStatus(byte status) {
        if (status == 62) {
            this.swing = 1.0F;
        } else {
            super.handleStatus(status);
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        if (held.isOf(BedItems.COTTON) && this.getHealth() < this.getMaxHealth()) {
            if (!this.getWorld().isClient()) {
                held.decrement(player.getAbilities().creativeMode ? 0 : 1);
                this.heal(COTTON);
                this.playSound(BedSounds.MEND, 0.8F, 1.0F);
                ((ServerWorld)this.getWorld()).spawnParticles(net.minecraft.particle.ParticleTypes.HEART, this.getX(), this.getBodyY(0.9), this.getZ(), 3, 0.5, 0.3, 0.5, 0.0);
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        if (hand == Hand.MAIN_HAND && player.isSneaking()) {
            if (!this.getWorld().isClient()) {
                ItemStack s = new ItemStack(BedItems.BEAR);
                if (this.getHealth() < this.getMaxHealth()) {
                    s.getOrCreateNbt().putFloat("whole", this.getHealth());
                }
                BedThings.give(player, s);
                this.discard();
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        if (hand == Hand.MAIN_HAND && held.isEmpty()) {
            if (!this.getWorld().isClient()) {
                // a bear may be pressed to one's breast
                this.playSound(BedSounds.BEAR, 0.6F, 1.25F);
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        return super.interactMob(player, hand);
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return !(source.getAttacker() instanceof PlayerEntity) && super.damage(source, amount);
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!this.getWorld().isClient()) {
            this.dropStack(new ItemStack(BedItems.BROKEN_BEAR));
            this.discard();
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return BedSounds.BEAR;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return BedSounds.CLOTH;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean canBeLeashedBy(PlayerEntity player) {
        return false;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.owner != null) {
            nbt.putUuid("of", this.owner);
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.owner = nbt.containsUuid("of") ? nbt.getUuid("of") : null;
    }
}
