package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Toys;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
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

/**
 * A tin soldier who is whole. He goes where his commander goes, or holds the place he is told to, and shoots peppercorns at whatever the
 * commander's torch points out, and otherwise at the nearest. In the room he is half a head taller than a dreamer; in the waking world he
 * comes up to one's knee.
 */
public class SoldierEntity extends PathAwareEntity implements Friendly, Foe.Guard {
    private static final TrackedData<Optional<UUID>> OWNER = DataTracker.registerData(SoldierEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<Boolean> HOLDS = DataTracker.registerData(SoldierEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> SMALL = DataTracker.registerData(SoldierEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** How many follow one commander, in the room and in the waking world. */
    public static int SQUAD = 6, SQUAD_AWAKE = 3;
    /** How far they shoot, in blocks, and how often, in ticks. */
    public static double RANGE = 14.0;
    public static int RELOADS = 34;
    private int load;
    /** He is not a toy out of somebody's pocket: he stands by one in a nightmare, and is gone with it. */
    private boolean lent;
    /** For the client: the kick of the rifle. */
    public float kick, kickWas;

    public SoldierEntity(EntityType<? extends SoldierEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.05F);
        this.load = 20;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32).add(EntityAttributes.GENERIC_ARMOR, 6.0).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(OWNER, Optional.empty());
        this.dataTracker.startTracking(HOLDS, false);
        this.dataTracker.startTracking(SMALL, false);
    }

    public void of(PlayerEntity owner) {
        this.dataTracker.set(OWNER, Optional.of(owner.getUuid()));
        this.setPersistent();
    }

    public void lend() {
        this.lent = true;
    }

    public boolean lent() {
        return this.lent;
    }

    @Override
    public boolean shouldSave() {
        return !this.lent && super.shouldSave();
    }

    public UUID ownerId() {
        return this.dataTracker.get(OWNER).orElse(null);
    }

    public PlayerEntity owner() {
        UUID id = this.ownerId();
        return id == null ? null : this.getWorld().getPlayerByUuid(id);
    }

    public boolean holds() {
        return this.dataTracker.get(HOLDS);
    }

    public void hold(boolean holds) {
        this.dataTracker.set(HOLDS, holds);
    }

    public boolean small() {
        return this.dataTracker.get(SMALL);
    }

    /** Whether one more may stand under this one's command here. */
    public static boolean room(PlayerEntity owner) {
        int n = owner.getWorld().getEntitiesByClass(SoldierEntity.class, owner.getBoundingBox().expand(64.0), e -> e.isAlive() && !e.lent && owner.getUuid().equals(e.ownerId())).size();
        return n < most(owner.getWorld());
    }

    /** How many of them one player may lead: in the room, and in the waking world. */
    public static int most(World world) {
        return Rooms.is(world) ? SQUAD : SQUAD_AWAKE;
    }

    @Override
    public boolean friendOf(Entity who) {
        return who != null && who.getUuid().equals(this.ownerId()) || who instanceof SoldierEntity || who instanceof PlayerEntity && Rooms.is(this.getWorld());
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        return super.getDimensions(pose).scaled(this.small() ? 0.24F : 1.0F);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (SMALL.equals(data)) {
            this.calculateDimensions();
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.kickWas = this.kick;
        this.kick *= 0.7F;
        if (!this.getWorld().isClient()) {
            boolean small = !Rooms.is(this.getWorld());
            if (small != this.small()) {
                this.dataTracker.set(SMALL, small);
                this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(small ? 10.0 : 30.0);
                this.setHealth(Math.min(this.getHealth(), this.getMaxHealth()));
                this.setStepHeight(small ? 1.0F : 1.05F);
            }
        }
    }

    @Override
    public void handleStatus(byte status) {
        if (status == Signs.SHOT) {
            this.kick = 1.0F;
        } else {
            super.handleStatus(status);
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        if (this.load > 0) {
            this.load--;
        }
        PlayerEntity owner = this.owner();
        if (this.age % 8 == 0) {
            this.setTarget(this.pick(owner));
        }
        LivingEntity at = this.getTarget();
        double range = this.small() ? RANGE * 0.7 : RANGE;
        if (at != null && at.isAlive() && this.squaredDistanceTo(at) < range * range) {
            this.getLookControl().lookAt(at, 40.0F, 40.0F);
            float yaw = (float)(MathHelper.atan2(at.getZ() - this.getZ(), at.getX() - this.getX()) * 57.2957763671875) - 90.0F;
            this.setYaw(MathHelper.stepUnwrappedAngleTowards(this.getYaw(), yaw, 20.0F));
            this.bodyYaw = this.getYaw();
            if (this.load <= 0 && this.canSee(at) && Math.abs(MathHelper.wrapDegrees(yaw - this.getYaw())) < 12.0F) {
                this.shoot(at);
            }
            if (!this.holds() && owner != null && this.squaredDistanceTo(owner) < 100.0) {
                this.getNavigation().stop();
                return;
            }
        }
        if (this.holds() || owner == null) {
            this.getNavigation().stop();
            return;
        }
        // they walk behind him, each in his own place, and do not tread on his heels
        double far = this.squaredDistanceTo(owner), near = this.small() ? 3.0 : 4.5;
        if (far > 40.0 * 40.0 && owner.isOnGround()) {
            this.refreshPositionAndAngles(owner.getX(), owner.getY(), owner.getZ(), owner.getYaw(), 0.0F);
        } else if (far > near * near) {
            if (this.age % 10 == 0) {
                int place = Math.floorMod(this.getId(), 5) - 2;
                Vec3d side = Vec3d.fromPolar(0.0F, owner.getYaw() + 90.0F).multiply(place * (this.small() ? 0.6 : 1.5)), back = Vec3d.fromPolar(0.0F, owner.getYaw()).multiply(-near * 0.6);
                Vec3d to = owner.getPos().add(side).add(back);
                if (!this.getNavigation().startMovingTo(to.x, to.y, to.z, far > 200.0 ? 1.45 : 1.1)) {
                    this.getNavigation().startMovingTo(owner, 1.2);
                }
            }
        } else {
            this.getNavigation().stop();
        }
        if (this.age % 9 == 0 && this.getVelocity().horizontalLengthSquared() > 0.002) {
            this.playSound(BedSounds.SOLDIER_STEP, this.small() ? 0.12F : 0.3F, this.small() ? 1.5F : 0.95F + this.random.nextFloat() * 0.1F);
        }
    }

    /** What to shoot at: what the commander's torch lies on; what goes for the commander; the nearest. */
    private LivingEntity pick(PlayerEntity owner) {
        LivingEntity best = null;
        double near = Double.MAX_VALUE;
        double range = this.small() ? RANGE * 0.7 : RANGE;
        boolean torch = owner != null && Toys.Torch.shines(owner);
        for (LivingEntity e : this.getWorld().getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(range), e -> e instanceof Foe f ? f.isAlive() && !(f instanceof BranchEntity) && (!f.thing() || f.shone()) : Friendly.foe(e))) {
            double q = e.squaredDistanceTo(this);
            if (torch && Toys.Torch.falls(owner, e.getBoundingBox().getCenter())) {
                q *= 0.05;
            } else if (owner != null && e instanceof MobEntity m && m.getTarget() == owner) {
                q *= 0.4;
            }
            if (q < near && this.canSee(e)) {
                near = q;
                best = e;
            }
        }
        return best;
    }

    private void shoot(LivingEntity at) {
        this.load = RELOADS + this.random.nextInt(8);
        ShotEntity shot = ShotEntity.of((ServerWorld)this.getWorld(), this, ShotEntity.PEPPER);
        Vec3d from = this.getPos().add(0.0, this.getHeight() * 0.68, 0.0).add(Vec3d.fromPolar(0.0F, this.getYaw()).multiply(this.getWidth() * 0.9));
        shot.setPosition(from);
        Vec3d to = at.getBoundingBox().getCenter().subtract(from).normalize();
        shot.setVelocity(to.x, to.y, to.z, 1.9F, 1.6F);
        this.getWorld().spawnEntity(shot);
        this.getWorld().sendEntityStatus(this, Signs.SHOT);
        com.windykindy49.dreamrift.bed.night.Child.loud(this, 0.35F);
        this.playSound(BedSounds.SOLDIER_SHOT, this.small() ? 0.25F : 0.6F, (this.small() ? 1.5F : 1.0F) + this.random.nextFloat() * 0.1F);
        if (this.small() && at instanceof MobEntity m && m.getTarget() instanceof PlayerEntity && this.random.nextInt(3) == 0) {
            // a creature turns to look what bit it
            m.setTarget(this);
        }
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand == Hand.OFF_HAND || !player.getUuid().equals(this.ownerId())) {
            return ActionResult.PASS;
        }
        if (!this.getWorld().isClient()) {
            if (player.isSneaking() && !this.lent) {
                BedThings.give(player, new ItemStack(BedItems.SOLDIER));
                this.discard();
            } else {
                this.hold(!this.holds());
                this.playSound(BedSounds.CAPTAIN, 0.5F, this.holds() ? 0.9F : 1.2F);
                player.sendMessage(net.minecraft.text.Text.translatable(this.holds() ? "message.dreamrift.bed.soldier_holds" : "message.dreamrift.bed.soldier_follows"), true);
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return !(source.getAttacker() instanceof PlayerEntity p && p.getUuid().equals(this.ownerId())) && super.damage(source, amount);
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (!this.getWorld().isClient()) {
            // a tin soldier does not die: his spring slips, and he is put right again
            if (this.lent) {
                com.windykindy49.dreamrift.bed.Badges.fell(this);
            } else {
                this.dropStack(new ItemStack(BedItems.BROKEN_SOLDIER));
            }
            this.discard();
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return BedSounds.SOLDIER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return BedSounds.SOLDIER_DOWN;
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
        if (this.ownerId() != null) {
            nbt.putUuid("of", this.ownerId());
        }
        nbt.putBoolean("holds", this.holds());
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(OWNER, nbt.containsUuid("of") ? Optional.of(nbt.getUuid("of")) : Optional.empty());
        this.hold(nbt.getBoolean("holds"));
    }
}
