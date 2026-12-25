package com.windykindy49.dreamrift.bed.draw;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.entity.Friendly;
import com.windykindy49.dreamrift.bed.entity.ShotEntity;
import com.windykindy49.dreamrift.bed.night.NightRun;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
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
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Whoever was drawn on a leaf, cut out along the outline and stood on their feet: as flat as paper and just as they were drawn. What they
 * are like goes by the wax there is most of. Red ones go for whatever goes for one; yellow ones shine; blue ones fetch; pink ones are good
 * to have near. Water washes them off; the leaf stays, and the next night they stand up again.
 */
public class FriendEntity extends PathAwareEntity implements Friendly, Foe.Guard, ShotEntity.Washed {
    public enum Temper {
        FIGHTS, SHINES, FETCHES, COMFORTS, PLAYS;

        static Temper of(byte[] leaf) {
            return switch (Leaf.most(leaf)) {
                case 5 -> FIGHTS;
                case 1 -> SHINES;
                case 3 -> FETCHES;
                case 7 -> COMFORTS;
                default -> PLAYS;
            };
        }
    }

    private static final TrackedData<ItemStack> LEAF = DataTracker.registerData(FriendEntity.class, TrackedDataHandlerRegistry.ITEM_STACK);
    /** How hard a red friend strikes, in half hearts. */
    public static float BLOW = 5.0F;
    /** How far a blue friend goes to fetch something, in blocks. */
    public static double FETCHES = 26.0;
    private UUID owner;
    private int rest;
    private BlockPos shines;
    /** For the client: how far they have stood up from the leaf. */
    public float up, upWas;

    public FriendEntity(EntityType<? extends FriendEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.05F);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 26.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(LEAF, ItemStack.EMPTY);
    }

    void rise(PlayerEntity owner, ItemStack leaf) {
        this.owner = owner.getUuid();
        this.dataTracker.set(LEAF, leaf.copyWithCount(1));
        this.setPersistent();
    }

    public ItemStack leaf() {
        return this.dataTracker.get(LEAF);
    }

    public Temper temper() {
        return Temper.of(Leaf.of(this.leaf()));
    }

    /** The friend this one has standing, or null: one at a time. */
    public static FriendEntity of(PlayerEntity owner) {
        for (FriendEntity f : owner.getWorld().getEntitiesByClass(FriendEntity.class, owner.getBoundingBox().expand(96.0), f -> f.isAlive() && owner.getUuid().equals(f.owner))) {
            return f;
        }
        return null;
    }

    public PlayerEntity owner() {
        return this.owner == null ? null : this.getWorld().getPlayerByUuid(this.owner);
    }

    @Override
    public boolean friendOf(Entity who) {
        return who instanceof PlayerEntity || who instanceof Friendly;
    }

    @Override
    public double draws() {
        return this.temper() == Temper.PLAYS ? 0.3 : 0.8;
    }

    @Override
    public void tick() {
        super.tick();
        this.upWas = this.up;
        this.up += (1.0F - this.up) * 0.09F;
        if (!this.getWorld().isClient() && (this.isTouchingWater() || !Rooms.is(this.getWorld()) && this.getWorld().hasRain(this.getBlockPos().up()))) {
            this.wash(null);
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        PlayerEntity owner = this.owner();
        Temper temper = this.temper();
        if (this.rest > 0) {
            this.rest--;
        }
        if (temper == Temper.SHINES && this.age % 4 == 0) {
            this.shine();
        }
        if (temper == Temper.COMFORTS && this.age % 60 == 0) {
            for (PlayerEntity p : this.getWorld().getPlayers()) {
                if (p.squaredDistanceTo(this) < 64.0 && p.getHealth() < p.getMaxHealth()) {
                    p.heal(1.0F);
                }
            }
            NightRun run = Rooms.run(this);
            if (run != null && com.windykindy49.dreamrift.bed.night.Child.fromBed(Rooms.local(this.getPos())) < 14.0) {
                run.frighten(-1.5F);
            }
        }
        if (temper == Temper.FETCHES && this.rest == 0) {
            if (this.fetch(owner)) {
                return;
            }
        }
        if (temper == Temper.FIGHTS || temper == Temper.PLAYS) {
            LivingEntity foe = this.nearest(temper == Temper.FIGHTS ? 11.0 : 7.0);
            if (foe != null && (owner == null || foe.squaredDistanceTo(owner) < 300.0)) {
                this.getLookControl().lookAt(foe, 30.0F, 30.0F);
                double reach = this.getWidth() * 0.5 + foe.getWidth() * 0.5 + 0.9;
                if (this.squaredDistanceTo(foe) > reach * reach) {
                    if (this.age % 5 == 0) {
                        this.getNavigation().startMovingTo(foe, 1.35);
                    }
                } else if (this.rest == 0) {
                    this.rest = temper == Temper.FIGHTS ? 18 : 30;
                    this.swingHand(Hand.MAIN_HAND);
                    if (foe.damage(this.getDamageSources().mobAttack(this), temper == Temper.FIGHTS ? BLOW : 1.0F)) {
                        Vec3d push = foe.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0).normalize();
                        foe.addVelocity(push.x * 0.35, 0.2, push.z * 0.35);
                    }
                }
                return;
            }
        }
        this.follow(owner);
    }

    private void follow(PlayerEntity owner) {
        if (owner == null) {
            this.getNavigation().stop();
            return;
        }
        double far = this.squaredDistanceTo(owner);
        if (far > 45.0 * 45.0 && owner.isOnGround()) {
            this.refreshPositionAndAngles(owner.getX(), owner.getY(), owner.getZ(), this.getYaw(), 0.0F);
        } else if (far > 12.0) {
            if (this.age % 10 == 0) {
                this.getNavigation().startMovingTo(owner, far > 120.0 ? 1.5 : 1.0);
            }
        } else {
            this.getNavigation().stop();
            this.getLookControl().lookAt(owner, 20.0F, 20.0F);
            if (this.age % 140 == 0 && this.isOnGround()) {
                // for joy
                this.setVelocity(this.getVelocity().add(0.0, 0.32, 0.0));
            }
        }
    }

    private LivingEntity nearest(double far) {
        LivingEntity best = null;
        for (LivingEntity e : this.getWorld().getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(far), e -> Friendly.foe(e) && e.canHit())) {
            if ((best == null || e.squaredDistanceTo(this) < best.squaredDistanceTo(this)) && this.canSee(e)) {
                best = e;
            }
        }
        return best;
    }

    /** Goes to what lies about and brings it to the one it follows. */
    private boolean fetch(PlayerEntity owner) {
        if (owner == null) {
            return false;
        }
        ItemStack has = this.getMainHandStack();
        if (!has.isEmpty()) {
            if (this.squaredDistanceTo(owner) < 6.0) {
                this.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                BedThings.give(owner, has);
                if (owner instanceof net.minecraft.server.network.ServerPlayerEntity sp) {
                    com.windykindy49.dreamrift.bed.night.BedLearn.found(sp, has);
                }
                this.playSound(BedSounds.PICK, 0.7F, 1.2F);
                this.rest = 20;
            } else if (this.age % 8 == 0) {
                this.getNavigation().startMovingTo(owner, 1.4);
            }
            return true;
        }
        Entity best = null;
        for (Entity e : this.getWorld().getOtherEntities(this, owner.getBoundingBox().expand(FETCHES, 6.0, FETCHES), e -> e instanceof FoundEntity f && f.lost() || e instanceof ItemEntity i && i.isOnGround() && !i.cannotPickup() && e.squaredDistanceTo(owner) > 9.0)) {
            if (best == null || e.squaredDistanceTo(this) < best.squaredDistanceTo(this)) {
                best = e;
            }
        }
        if (best == null) {
            this.rest = 40;
            return false;
        }
        if (this.squaredDistanceTo(best) < 3.5) {
            this.setStackInHand(Hand.MAIN_HAND, best instanceof FoundEntity f ? f.stack().copy() : ((ItemEntity)best).getStack().copy());
            best.discard();
            this.playSound(BedSounds.PICK, 0.6F, 1.0F);
        } else if (this.age % 8 == 0 && !this.getNavigation().startMovingTo(best, 1.4)) {
            this.rest = 60;
            return false;
        }
        return true;
    }

    /** A yellow one carries light about with it. */
    private void shine() {
        World world = this.getWorld();
        BlockPos at = BlockPos.ofFloored(this.getX(), this.getY() + 1.0, this.getZ());
        if (at.equals(this.shines)) {
            return;
        }
        this.dim();
        BlockState s = world.getBlockState(at);
        if (s.isAir()) {
            world.setBlockState(at, Blocks.LIGHT.getDefaultState().with(LightBlock.LEVEL_15, 12), 2);
            this.shines = at;
        }
    }

    private void dim() {
        if (this.shines != null) {
            if (this.getWorld().getBlockState(this.shines).isOf(Blocks.LIGHT)) {
                this.getWorld().setBlockState(this.shines, Blocks.AIR.getDefaultState(), 2);
            }
            this.shines = null;
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.getWorld().isClient()) {
            this.dim();
        }
        super.remove(reason);
    }

    /** Washed off. What is left is the leaf, wet, and nobody on it till tomorrow. */
    @Override
    public void wash(Entity by) {
        if (this.isRemoved() || this.getWorld().isClient()) {
            return;
        }
        ItemStack s = this.leaf().copy();
        s.getOrCreateNbt().putLong("washed", DrawingItem.hour(this.getWorld(), Rooms.run(this)));
        this.dropStack(s);
        if (!this.getMainHandStack().isEmpty()) {
            this.dropStack(this.getMainHandStack());
        }
        this.playSound(BedSounds.FRIEND_WET, 0.9F, 1.0F);
        ((ServerWorld)this.getWorld()).spawnParticles(net.minecraft.particle.ParticleTypes.SPLASH, this.getX(), this.getBodyY(0.5), this.getZ(), 20, 0.4, 0.6, 0.4, 0.1);
        this.discard();
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand == Hand.MAIN_HAND && player.isSneaking() && player.getUuid().equals(this.owner)) {
            if (!this.getWorld().isClient()) {
                // folded up again
                BedThings.give(player, this.leaf().copy());
                if (!this.getMainHandStack().isEmpty()) {
                    this.dropStack(this.getMainHandStack());
                }
                this.playSound(BedSounds.PAPER, 0.8F, 1.0F);
                this.discard();
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        if (hand == Hand.MAIN_HAND && player.getStackInHand(hand).isEmpty()) {
            if (!this.getWorld().isClient() && this.isOnGround()) {
                this.setVelocity(0.0, 0.35, 0.0);
                this.playSound(BedSounds.GIGGLE, 0.6F, 1.0F);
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
        this.wash(null);
    }

    @Override
    public void addVelocity(double x, double y, double z) {
        // they weigh nothing
        super.addVelocity(x * 1.4, y * 1.2, z * 1.4);
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
        this.fallDistance = 0.0F;
        if (!onGround && heightDifference < 0.0) {
            this.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 5, 0, false, false, false));
        }
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(BedSounds.FRIEND_STEP, 0.5F, 0.95F + this.random.nextFloat() * 0.15F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return BedSounds.FRIEND_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return BedSounds.FRIEND_GONE;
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
        nbt.put("leaf", this.leaf().writeNbt(new NbtCompound()));
        if (this.owner != null) {
            nbt.putUuid("of", this.owner);
        }
        if (this.shines != null) {
            nbt.putLong("shines", this.shines.asLong());
        }
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(LEAF, ItemStack.fromNbt(nbt.getCompound("leaf")));
        this.owner = nbt.containsUuid("of") ? nbt.getUuid("of") : null;
        this.shines = nbt.contains("shines") ? BlockPos.fromLong(nbt.getLong("shines")) : null;
    }
}
