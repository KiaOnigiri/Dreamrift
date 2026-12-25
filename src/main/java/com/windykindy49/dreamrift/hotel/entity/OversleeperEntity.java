package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.FloorPlan;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.Stash;
import com.windykindy49.dreamrift.hotel.Things;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.block.HotelLamp;
import com.windykindy49.dreamrift.hotel.room.Staff;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * A guest who has slept for so long that he has grown into his armchair, or into his bed. He does no harm as long as he sleeps. A light and a noise wake him; then he gets up and goes to the light,
 * to put it out, and whoever holds it. By a lamp that burns quietly he falls asleep again. He is the only one in the house who can be fought.
 */
public class OversleeperEntity extends HotelStaff {
    /** Asleep; turning over; getting up; on his way; reaching out; falling asleep where he stands. */
    public static final int SLEEPS = 0, STIRS = 1, RISES = 2, WALKS = 3, TOUCHES = 4, NODS = 5;
    /** What he has grown into: an armchair, a bed that floats head down, a bed, the ground. */
    public static final int CHAIR = 0, AFLOAT = 1, BED = 2, GROUND = 3;
    /** How much is to be heard and seen of somebody for him to turn over, and to wake. */
    public static float TURNS = 42.0F, WAKES = 100.0F;
    /** So many touches put a guest to sleep, and for so many ticks they are remembered. */
    public static int TOUCH = 3, REMEMBERS = 900;
    private static final TrackedData<Integer> STATE = DataTracker.registerData(OversleeperEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> PLACE = DataTracker.registerData(OversleeperEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** Which of the guests of long ago he is: the colour of what he sleeps in. */
    private static final TrackedData<Integer> LOOK = DataTracker.registerData(OversleeperEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private float noise;
    private int since, quiet, rest;
    private boolean sound, lesson;
    private BlockPos light;
    /** For the eyes: ticks in the present state; when it breathed out a Z last. */
    public int stateAge, lastZ;
    private int stateSeen;

    public OversleeperEntity(EntityType<? extends OversleeperEntity> type, World world) {
        super(type, world);
        this.setStepHeight(1.0F);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, SLEEPS);
        this.dataTracker.startTracking(PLACE, GROUND);
        this.dataTracker.startTracking(LOOK, 0);
    }

    @Override
    protected void initGoals() {
    }

    public int state() {
        return this.dataTracker.get(STATE);
    }

    private void state(int s) {
        this.dataTracker.set(STATE, s);
        this.since = 0;
    }

    public int place() {
        return this.dataTracker.get(PLACE);
    }

    public int look() {
        return this.dataTracker.get(LOOK);
    }

    /** Puts him where he has been sleeping. sound: nothing wakes him. lesson: his touch costs a fright and nothing else. */
    public OversleeperEntity asleep(int place, Direction front, boolean sound, boolean lesson) {
        this.dataTracker.set(PLACE, place);
        this.dataTracker.set(LOOK, this.random.nextInt(4));
        this.sound = sound;
        this.lesson = lesson;
        float yaw = front.asRotation();
        this.setYaw(yaw);
        this.setBodyYaw(yaw);
        this.setHeadYaw(yaw);
        this.setNoGravity(place != GROUND);
        this.noClip = place != GROUND;
        return this;
    }

    public boolean isAsleep() {
        return this.state() <= STIRS;
    }

    /** The one creature of the house that is not under its protection. */
    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return this.sound && this.onDuty() || source.isOf(net.minecraft.entity.damage.DamageTypes.DROWN) || source.isOf(net.minecraft.entity.damage.DamageTypes.IN_WALL);
    }

    // ------------------------------------------------------------------------------------------------ what he does

    /** Whoever sleeps as they do floats in what they lie in. */
    @Override
    protected boolean shouldSwimInFluids() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            if (this.state() != this.stateSeen) {
                this.stateSeen = this.state();
                this.stateAge = 0;
            } else {
                this.stateAge++;
            }
            return;
        }
        if (this.isDead() || this.frozen()) {
            return;
        }
        this.since++;
        this.rest = Math.max(0, this.rest - 1);
        switch (this.state()) {
            case SLEEPS, STIRS -> this.sleep();
            case RISES -> {
                if (this.since == 1) {
                    this.playSound(HotelSounds.OVERSLEEPER_WAKES, 1.2F, 1.0F);
                }
                if (this.since == 14) {
                    this.getUp();
                }
                if (this.since > 30) {
                    this.state(WALKS);
                }
            }
            case WALKS -> this.walk();
            case TOUCHES -> this.touch();
            default -> {
                if (this.since > 34) {
                    this.noise = 0.0F;
                    this.state(SLEEPS);
                }
            }
        }
    }

    private void sleep() {
        if (this.since % 74 == 20 && this.state() == SLEEPS) {
            this.playSound(HotelSounds.OVERSLEEPER_SNORES, this.sound ? 0.35F : 0.7F, 0.92F + this.random.nextFloat() * 0.16F);
        }
        if (this.sound) {
            return;
        }
        this.noise = Math.max(0.0F, this.noise + this.disturbed() - 0.45F);
        if (this.noise >= WAKES) {
            this.state(RISES);
            Lodger l = this.guest(20.0);
            if (l != null) {
                Tremble.fright(l, 14.0F);
                Staff.met(l.player(), "oversleeper");
            }
        } else if (this.state() == SLEEPS && this.noise >= TURNS) {
            this.state(STIRS);
            this.playSound(HotelSounds.OVERSLEEPER_MUTTERS, 0.8F, 1.0F);
        } else if (this.state() == STIRS && this.noise < TURNS * 0.4F) {
            this.state(SLEEPS);
        }
    }

    /** What reaches him in this tick of whoever is about: steps, leaps, and a light in somebody's hand. */
    private float disturbed() {
        com.windykindy49.dreamrift.hotel.Stay s = this.stay();
        if (s == null) {
            // in the waking world he hears whoever runs by
            net.minecraft.entity.player.PlayerEntity p = this.getWorld().getClosestPlayer(this, 7.0);
            return p == null || p.isSneaking() || p.isCreative() || p.isSpectator() ? 0.0F : (p.isSprinting() ? 4.0F : 0.0F) + (shines(p.getMainHandStack()) || shines(p.getOffHandStack()) ? 3.0F : 0.0F);
        }
        float by = 0.0F;
        for (Lodger l : s.lodgers.values()) {
            ServerPlayerEntity p = l.player();
            if (p == null || p.isCreative() || p.isSpectator() || l.crossing() || l.hidden) {
                continue;
            }
            double d = Math.sqrt(p.squaredDistanceTo(this));
            if (d > 12.0) {
                continue;
            }
            float near = d < 3.5 ? 1.0F : d < 7.0 ? 0.6F : 0.3F;
            boolean soft = p.isSneaking() || Things.Worn.quiet(p);
            if (l.step.horizontalLength() > 0.02 && p.isOnGround() && !soft) {
                by += (p.isSprinting() ? 4.6F : 1.05F) * near;
            }
            if (l.step.y > 0.3 && !Things.Worn.quiet(p)) {
                by += 14.0F * near;
            }
            if (d < 8.0 && (shines(p.getMainHandStack()) || shines(p.getOffHandStack())) && this.canSee(p)) {
                by += 2.6F * near;
            }
        }
        return by;
    }

    /** Whether something in the hand gives light. */
    public static boolean shines(ItemStack s) {
        return s.isOf(HotelItems.LIGHTER) || s.getItem() instanceof BlockItem b && b.getBlock().getDefaultState().getLuminance() > 7;
    }

    /** A lamp has been lit, something has been struck, a bell has rung: all who sleep near hear it. */
    public static void disturb(World world, Vec3d at, float by) {
        for (OversleeperEntity e : world.getEntitiesByClass(OversleeperEntity.class, Box.of(at, 18.0, 12.0, 18.0), x -> x.isAsleep() && !x.sound)) {
            double d = Math.sqrt(e.squaredDistanceTo(at));
            if (d < 9.0) {
                e.noise += by * (float)(1.0 - d / 12.0);
            }
        }
    }

    /** Out of the chair, out of the bed; from under the water he lets himself fall. */
    private void getUp() {
        int was = this.place();
        this.dataTracker.set(PLACE, GROUND);
        this.setNoGravity(false);
        this.noClip = false;
        Vec3d f = Vec3d.fromPolar(0.0F, this.getYaw());
        BlockPos seat = BlockPos.ofFloored(this.getX(), this.getY() + 0.1, this.getZ());
        net.minecraft.block.BlockState chair = this.getWorld().getBlockState(seat);
        if (was == CHAIR && chair.isOf(com.windykindy49.dreamrift.hotel.HotelBlocks.ARMCHAIR)) {
            // the chair comes with him: he has its back on his own from now on, and its legs are left in splinters
            this.getWorld().syncWorldEvent(net.minecraft.world.WorldEvents.BLOCK_BROKEN, seat, net.minecraft.block.Block.getRawIdFromState(chair));
            this.getWorld().setBlockState(seat, net.minecraft.block.Blocks.AIR.getDefaultState(), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
        }
        if (was == CHAIR) {
            Vec3d to = this.getPos().add(f);
            this.refreshPositionAndAngles(to.x, Math.floor(this.getY() + 0.1), to.z, this.getYaw(), 0.0F);
        } else if (was == BED) {
            // out at the side where there is room for him
            Direction side = Direction.fromRotation(this.getYaw()).rotateYClockwise();
            Vec3d to = this.getPos().add(side.getOffsetX() * 1.1, 0.0, side.getOffsetZ() * 1.1);
            if (!this.getWorld().isSpaceEmpty(this, this.getBoundingBox().offset(side.getOffsetX() * 1.1, Math.floor(this.getY() + 0.1) - this.getY(), side.getOffsetZ() * 1.1))) {
                side = side.getOpposite();
                to = this.getPos().add(side.getOffsetX() * 1.1, 0.0, side.getOffsetZ() * 1.1);
            }
            this.refreshPositionAndAngles(to.x, Math.floor(this.getY() + 0.1), to.z, side.asRotation(), 0.0F);
        } else if (was == AFLOAT) {
            this.refreshPositionAndAngles(this.getX(), this.getY() - 1.9, this.getZ(), this.getYaw(), 0.0F);
            ((ServerWorld)this.getWorld()).spawnParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 1.8, this.getZ(), 40, 0.5, 0.2, 0.5, 0.1);
            this.playSound(SoundEvents.ENTITY_PLAYER_SPLASH, 0.7F, 0.8F);
        }
    }

    /** What he goes to: a light in somebody's hand, else the nearest lamp that burns, else whoever woke him. */
    private Vec3d goal(Lodger l) {
        ServerPlayerEntity p = l == null ? null : l.player();
        if (p != null && (shines(p.getMainHandStack()) || shines(p.getOffHandStack()))) {
            this.light = null;
            return p.getPos();
        }
        if (this.age % 10 == 0 || this.light != null && !burns(this.getWorld().getBlockState(this.light))) {
            this.light = this.lamp();
        }
        if (this.light != null && (p == null || p.squaredDistanceTo(this) > 6.0 || l.still > 30)) {
            return Vec3d.ofBottomCenter(this.light);
        }
        return p == null ? null : p.getPos();
    }

    private static boolean burns(BlockState st) {
        return st.getBlock() instanceof HotelLamp && st.contains(HotelLamp.LIT) && st.get(HotelLamp.LIT);
    }

    /** The nearest lamp that burns within reach of the floor. */
    private BlockPos lamp() {
        BlockPos best = null;
        double d = 1.0E9;
        for (BlockPos p : BlockPos.iterate(this.getBlockPos().add(-8, 0, -8), this.getBlockPos().add(8, 2, 8))) {
            if (burns(this.getWorld().getBlockState(p))) {
                double q = p.getSquaredDistance(this.getPos());
                if (q < d) {
                    d = q;
                    best = p.toImmutable();
                }
            }
        }
        return best;
    }

    private void walk() {
        Lodger l = this.guest(18.0);
        if (l != null && (l.hidden || l.room == null || !l.room.contains(this.getPos()) || l.player().isCreative())) {
            l = null;
        }
        if (this.age % 19 == 0) {
            this.playSound(HotelSounds.OVERSLEEPER_STEPS, 0.7F, 0.95F + this.random.nextFloat() * 0.1F);
        }
        if (this.age % 90 == 0) {
            this.playSound(HotelSounds.OVERSLEEPER_MUTTERS, 0.6F, 0.95F);
        }
        this.quiet = this.disturbed() > 0.6F ? 0 : this.quiet + 1;
        Vec3d to = this.goal(l);
        if (to == null) {
            if (this.since > 200) {
                this.nod();
            }
            return;
        }
        this.face(to, 10.0F);
        if (l != null && this.rest == 0 && l.player().squaredDistanceTo(this) < 3.0 && l.heldBy == null) {
            this.getNavigation().stop();
            this.state(TOUCHES);
            return;
        }
        if (this.light != null && this.squaredDistanceTo(Vec3d.ofBottomCenter(this.light)) < 6.0) {
            // it is warm by the lamp, and quiet
            this.getNavigation().stop();
            if (this.quiet > 60) {
                this.nod();
            }
            return;
        }
        if (this.getNavigation().isIdle() || this.age % 8 == 0) {
            this.getNavigation().startMovingTo(to.x, to.y, to.z, 1.0);
        }
    }

    private void nod() {
        this.getNavigation().stop();
        this.playSound(HotelSounds.OVERSLEEPER_YAWNS, 0.9F, 1.0F);
        this.quiet = 0;
        this.state(NODS);
    }

    /** A hand on the shoulder, heavy with sleep. */
    private void touch() {
        Lodger l = this.guest(3.2);
        if (l != null) {
            this.face(l.player().getPos(), 14.0F);
        }
        if (this.since == 9 && l != null && l.player().squaredDistanceTo(this) < 4.4 && !l.crossing()) {
            this.playSound(HotelSounds.OVERSLEEPER_TOUCHES, 1.0F, 1.0F);
            this.touched(l);
        }
        if (this.since > 20) {
            this.rest = 34;
            this.state(WALKS);
        }
    }

    private void touched(Lodger l) {
        ServerPlayerEntity p = l.player();
        if (l.stay.ticks - l.touchedAt > REMEMBERS) {
            l.touches = 0;
        }
        l.touchedAt = l.stay.ticks;
        l.touches++;
        Tremble.fright(l, 10.0F);
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60 + 30 * l.touches, l.touches - 1, true, false, false));
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.BLINDNESS, 24 + 16 * l.touches, 0, true, false, false));
        if (l.touches < TOUCH) {
            return;
        }
        l.touches = 0;
        this.nod();
        if (this.lesson) {
            return;
        }
        // one wakes in an earlier room, and it is later than it was
        l.stay.back(l, FloorPlan.back(l.number, Hotel.OVERSLEPT_BACK), HotelNet.DARK, () -> l.stay.lose(Hotel.OVERSLEPT));
    }

    // ------------------------------------------------------------------------------------------------ a fight

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hit = super.damage(source, amount);
        if (hit && !this.getWorld().isClient() && !this.isDead() && this.isAsleep()) {
            this.state(RISES);
        }
        return hit;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return HotelSounds.OVERSLEEPER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return HotelSounds.OVERSLEEPER_DIES;
    }

    @Override
    public void onDeath(DamageSource source) {
        Room r = this.room();
        super.onDeath(source);
        if (r != null && source.getAttacker() instanceof ServerPlayerEntity p) {
            for (ItemStack s : Stash.roll(r, "oversleeper")) {
                this.dropStack(s);
            }
            Hotel.grant(p, "put_to_rest");
        }
    }

    @Override
    protected boolean shouldDropLoot() {
        return !this.onDuty();
    }

    @Override
    public boolean isPushable() {
        return !this.isAsleep() && super.isPushable();
    }

    @Override
    public boolean canBreatheInWater() {
        return true;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound n) {
        super.writeCustomDataToNbt(n);
        n.putInt("Place", this.place());
        n.putInt("Look", this.look());
        n.putBoolean("Sound", this.sound);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound n) {
        super.readCustomDataFromNbt(n);
        this.dataTracker.set(PLACE, n.contains("Place") ? n.getInt("Place") : GROUND);
        this.dataTracker.set(LOOK, n.getInt("Look"));
        this.sound = n.getBoolean("Sound");
    }

    @Override
    public Box getVisibilityBoundingBox() {
        return super.getVisibilityBoundingBox().expand(1.0);
    }

    /** What a lamp is that has just been lit, to all who sleep about it. */
    public static void lit(World world, BlockPos pos, BlockState st) {
        if (!world.isClient() && burns(st)) {
            disturb(world, pos.toCenterPos(), 46.0F);
        }
    }

    /** For checks. */
    public float noise() {
        return this.noise;
    }

    /** A block of any kind that is lit in the hand counts as a light: whether this one would. */
    public static boolean shines(Block b) {
        return b.getDefaultState().getLuminance() > 7;
    }
}
