package com.windykindy49.dreamrift.quiet.entity;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.quiet.Payday;
import com.windykindy49.dreamrift.quiet.QuietThings;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.LookAtCustomerGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.StopFollowingCustomerGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.MerchantEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.TradeOfferList;
import net.minecraft.world.World;

/**
 * The Night Watchman. He goes his rounds with a lantern and a clapper, and in the morning after a watch that has been stood to its end he is there with his cart, by the chair: he takes hours, and what he
 * has for them one gets from nobody else. By noon he has gone on.
 */
public class WatchmanEntity extends MerchantEntity {
    /** For how long he stays, in ticks. */
    public static int STAYS = 4800;
    private static final TrackedData<Boolean> CLAPS = DataTracker.registerData(WatchmanEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private final Map<UUID, TradeOfferList> books = new HashMap<>();
    private BlockPos chair;
    private int left = STAYS, claps, stuck;
    private boolean leaves;
    private Vec3d away;
    /** On the side of whoever looks: his cart comes after him by itself. Where it stands, which way it looks, and how far its wheels have turned. */
    public Vec3d cart, cartBefore;
    public float cartYaw, cartYawBefore, wheels, wheelsBefore, clap, clapBefore;

    public WatchmanEntity(EntityType<? extends WatchmanEntity> type, World world) {
        super(type, world);
        this.setPersistent();
        this.setStepHeight(1.0F);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(CLAPS, false);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new StopFollowingCustomerGoal(this));
        this.goalSelector.add(2, new LookAtCustomerGoal(this));
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 9.0F));
    }

    /** It is by this chair that somebody has watched. */
    public void comes(BlockPos chair) {
        this.chair = chair.toImmutable();
    }

    /** Whether he is striking his clapper. */
    public boolean claps() {
        return this.dataTracker.get(CLAPS);
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        ServerWorld world = (ServerWorld)this.getWorld();
        if (this.claps > 0) {
            if (this.claps % 9 == 0) {
                world.playSound(null, this.getX(), this.getBodyY(0.5), this.getZ(), QuietThings.CLAPPER, SoundCategory.NEUTRAL, 1.1F, 0.97F + world.random.nextFloat() * 0.06F);
            }
            if (--this.claps == 0) {
                this.dataTracker.set(CLAPS, false);
            }
        }
        if (this.age == 12 || this.age % 1100 == 700 && !this.hasCustomer() && !this.leaves) {
            this.claps = 36;
            this.dataTracker.set(CLAPS, true);
        }
        if (this.hasCustomer()) {
            this.getNavigation().stop();
            return;
        }
        long tod = world.getTimeOfDay() % 24000L;
        if (!this.leaves && (--this.left <= 0 || tod > 6000L && tod < 12000L && this.age > 1200)) {
            this.leaves = true;
            this.left = 700;
            this.claps = 18;
            this.dataTracker.set(CLAPS, true);
        }
        if (this.leaves) {
            this.goesOn(world);
        } else if (this.chair != null && this.age % 10 == 0) {
            // up to the chair, but not on to anybody's toes
            if (this.squaredDistanceTo(Vec3d.ofBottomCenter(this.chair)) > 9.0) {
                if (this.getNavigation().isIdle() && !this.getNavigation().startMovingTo(this.chair.getX() + 0.5, this.chair.getY(), this.chair.getZ() + 0.5, 1.0) && ++this.stuck > 5) {
                    this.chair = this.getBlockPos();
                }
            } else {
                this.getNavigation().stop();
            }
        }
    }

    private void goesOn(ServerWorld world) {
        if (this.away == null || this.getNavigation().isIdle()) {
            double a = world.random.nextDouble() * Math.PI * 2.0;
            this.away = this.getPos().add(Math.cos(a) * 24.0, 0.0, Math.sin(a) * 24.0);
            this.getNavigation().startMovingTo(this.away.x, this.away.y, this.away.z, 1.0);
        }
        PlayerEntity near = world.getClosestPlayer(this, 48.0);
        // (nobody ever sees where he goes: only that he is not there any more)
        boolean seen = near != null && near.canSee(this) && near.getRotationVec(1.0F).dotProduct(this.getPos().subtract(near.getPos()).normalize()) > 0.35;
        if (--this.left <= 0 || !seen && this.left < 600) {
            world.spawnParticles(QuietThings.MIST, this.getX(), this.getBodyY(0.4), this.getZ(), 12, 0.4, 0.6, 0.4, 0.01);
            this.discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient()) {
            return;
        }
        this.cartBefore = this.cart;
        this.cartYawBefore = this.cartYaw;
        this.wheelsBefore = this.wheels;
        this.clapBefore = this.clap;
        this.clap = MathHelper.stepTowards(this.clap, this.claps() ? 1.0F : 0.0F, 0.2F);
        Vec3d here = this.getPos();
        if (this.cart == null || this.cart.squaredDistanceTo(here) > 36.0) {
            float yaw = this.bodyYaw * 0.017453292F;
            this.cart = this.cartBefore = here.add(MathHelper.sin(yaw) * FAR, 0.0, -MathHelper.cos(yaw) * FAR);
            this.cartYaw = this.cartYawBefore = this.bodyYaw;
        }
        // it is drawn by its shafts: it goes where he has gone, and swings after him
        Vec3d off = here.subtract(this.cart).multiply(1.0, 0.0, 1.0);
        double far = off.length();
        if (far > 0.05) {
            this.cartYaw = this.cartYaw + MathHelper.clamp(MathHelper.wrapDegrees((float)(MathHelper.atan2(off.z, off.x) * 57.2957795) - 90.0F - this.cartYaw), -9.0F, 9.0F);
            if (far > FAR || far < FAR - 0.35) {
                Vec3d to = here.subtract(off.multiply((far > FAR ? FAR : FAR - 0.35) / far));
                double moved = Math.hypot(to.x - this.cart.x, to.z - this.cart.z) * (far > FAR ? 1.0 : -1.0);
                this.wheels += (float)(moved / 0.44);
                this.cart = new Vec3d(to.x, this.cart.y, to.z);
                if (Math.abs(moved) > 0.03 && this.age % 13 == 0) {
                    this.getWorld().playSound(this.cart.x, this.cart.y, this.cart.z, QuietThings.CART, SoundCategory.NEUTRAL, 0.5F, 0.92F + this.random.nextFloat() * 0.16F, false);
                }
            }
        }
        double floor = this.floor(this.cart.x, here.y, this.cart.z);
        this.cart = new Vec3d(this.cart.x, this.cart.y + MathHelper.clamp(floor - this.cart.y, -0.25, 0.25), this.cart.z);
    }

    /** How far behind him the axle of his cart is. */
    public static final double FAR = 1.75;

    private double floor(double x, double from, double z) {
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int k = 1; k >= -2; k--) {
            p.set(MathHelper.floor(x), MathHelper.floor(from + 0.01) + k, MathHelper.floor(z));
            net.minecraft.util.shape.VoxelShape s = this.getWorld().getBlockState(p).getCollisionShape(this.getWorld(), p);
            if (!s.isEmpty()) {
                return p.getY() + s.getMax(net.minecraft.util.math.Direction.Axis.Y);
            }
        }
        return from;
    }

    // ------------------------------------------------------------------------------------------------ trade

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND || !this.isAlive() || this.hasCustomer() || this.leaves) {
            return super.interactMob(player, hand);
        }
        if (player instanceof ServerPlayerEntity p) {
            Dreamer d = DreamerState.of(p);
            this.offers = this.books.computeIfAbsent(p.getUuid(), id -> Payday.offers(d, this.random));
            Payday.greets(p, this);
            this.setCustomer(p);
            this.sendOffers(p, this.getDisplayName(), 1);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    protected void fillRecipes() {
    }

    @Override
    protected void afterUsing(TradeOffer offer) {
        com.windykindy49.dreamrift.quiet.QuietLearn.by(this.getCustomer(), "watchman");
        this.getWorld().playSound(null, this.getX(), this.getBodyY(0.6), this.getZ(), QuietThings.COINS, SoundCategory.NEUTRAL, 0.8F, 0.95F + this.random.nextFloat() * 0.1F);
    }

    @Override
    public boolean isLeveledMerchant() {
        return false;
    }

    @Override
    protected Text getDefaultName() {
        return this.getType().getName();
    }

    /** He has seen worse nights than anybody could give him. */
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(DamageTypes.GENERIC_KILL) || source.isOf(DamageTypes.OUT_OF_WORLD)) {
            return super.damage(source, amount);
        }
        if (!this.getWorld().isClient() && source.getAttacker() != null) {
            this.playSound(QuietThings.MAN_NO, 1.0F, 1.0F);
            this.left = Math.min(this.left, 200);
        }
        return false;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (this.chair != null) {
            nbt.put("Chair", NbtHelper.fromBlockPos(this.chair));
        }
        nbt.putInt("Left", this.left);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.contains("Chair")) {
            this.chair = NbtHelper.toBlockPos(nbt.getCompound("Chair"));
        }
        this.left = nbt.contains("Left") ? nbt.getInt("Left") : STAYS;
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    @Override
    public PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
        return null;
    }

    @Override
    public SoundEvent getYesSound() {
        return QuietThings.MAN_YES;
    }

    @Override
    protected SoundEvent getTradingSound(boolean sold) {
        return sold ? QuietThings.MAN_YES : QuietThings.MAN_NO;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.hasCustomer() ? QuietThings.MAN_SAYS : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return QuietThings.MAN_NO;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.INTENTIONALLY_EMPTY;
    }
}
