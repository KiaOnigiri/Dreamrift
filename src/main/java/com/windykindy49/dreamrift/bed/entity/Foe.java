package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.Fort;
import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.NightRun;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

/**
 * What lies about a child's room and is nothing by day: a ball of dust, a pair of socks, a soldier with a broken spring. When the light
 * goes out it gets up. In the light it is a thing again, and does not move; the more afraid the child is, the larger it grows.
 *
 * <p>All of them want the same: to get to the bed. Whoever stands in their way is bitten, but they do not go far after anybody.
 */
public abstract class Foe extends PathAwareEntity implements Mats.Small {
    private static final TrackedData<Boolean> THING = DataTracker.registerData(Foe.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> FUNNY = DataTracker.registerData(Foe.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Float> SIZE = DataTracker.registerData(Foe.class, TrackedDataHandlerRegistry.FLOAT);
    /** How much larger they are when the child is at its most afraid. */
    public static float FEAR_GROWS = 0.6F;
    /** How long one stays a thing after the light of a torch has left it, in ticks. */
    public static int BEAM_HOLDS = 25;
    /** How long a smile drawn near one keeps it small and silly, in ticks. */
    public static int SMILE_HOLDS = 100;
    /** How far they see whoever stands in their way, in blocks. */
    public static double SIGHT = 11.0;
    /** When in the dark this one gets up, in ticks from its beginning. */
    public int wakes;
    private int beam, smile, bitten, seen;
    private PlayerEntity after;
    /** For the client: how far it has turned into what it is in the dark, 0 to 1. */
    public float up, upWas;
    /** For a picture of it: when it was drawn last, in milliseconds. */
    private long drawn;

    protected Foe(EntityType<? extends Foe> type, World world) {
        super(type, world);
        this.experiencePoints = 0;
        this.setStepHeight(1.05F);
        this.setPathfindingPenalty(net.minecraft.entity.ai.pathing.PathNodeType.WATER, 4.0F);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(THING, true);
        this.dataTracker.startTracking(FUNNY, false);
        this.dataTracker.startTracking(SIZE, 1.0F);
    }

    /** Whether it is only a thing just now. */
    public boolean thing() {
        return this.dataTracker.get(THING);
    }

    public boolean funny() {
        return this.dataTracker.get(FUNNY);
    }

    public float size() {
        return this.dataTracker.get(SIZE);
    }

    /** How large it is made by itself, before fear and laughter come to it. */
    protected float own() {
        return 1.0F;
    }

    /** How much larger it is when the child is at its most afraid. */
    protected float grows() {
        return FEAR_GROWS;
    }

    public NightRun run() {
        return Rooms.run(this);
    }

    /** The light of a torch has fallen on it. */
    public void shoneOn(LivingEntity by) {
        if (this.beam <= 0 && by instanceof ServerPlayerEntity sp) {
            BedLearn.met(sp, this);
        }
        this.beam = BEAM_HOLDS;
    }

    public boolean shone() {
        return this.beam > 0;
    }

    /** Light goes over it for so long: that of a car in the street. */
    public void shoneFor(int ticks) {
        this.beam = Math.max(this.beam, ticks);
    }

    /** A smile has been drawn near it: it cannot be taken seriously. */
    public void smiledAt() {
        this.smile = SMILE_HOLDS;
    }

    /** For good: whatever the night does, this one does not get up again. */
    protected boolean done() {
        return false;
    }

    /** Whether it does not mind the light of a lamp just now. The beam of a torch it always minds. */
    protected boolean careless() {
        return false;
    }

    private boolean mayBeUp() {
        if (this.done() || this.beam > 0) {
            return false;
        }
        NightRun run = this.run();
        if (run != null) {
            return run.dark() && run.ticks() >= this.wakes && (this.careless() || !run.lit(this.getPos()));
        }
        // outside the room, where only one who conjures it can bring it, it goes by the light there is
        return this.getWorld().getLightLevel(LightType.BLOCK, this.getBlockPos()) < NightRun.LIGHT && !(this.getWorld().isDay() && this.getWorld().isSkyVisible(this.getBlockPos()));
    }

    /**
     * For a picture of it, as in the book, where nothing ticks: it is up, as in the dark, and stirs a little; and as long as something
     * shines on it, it is the thing it is by light.
     */
    public void pictured(boolean lit) {
        long now = net.minecraft.util.Util.getMeasuringTimeMs();
        float to = lit ? 0.0F : 1.0F;
        this.up = this.drawn == 0L ? to : MathHelper.clamp(this.up + MathHelper.clamp(to - this.up, -1.0F, 1.0F) * Math.min(1.0F, (now - this.drawn) / 130.0F), 0.0F, 1.0F);
        this.upWas = this.up;
        this.drawn = now;
        this.age = (int)(now / 50L % 72000L);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.upWas = this.up;
            this.up = MathHelper.clamp(this.up + (this.thing() ? -0.12F : 0.07F), 0.0F, 1.0F);
            return;
        }
        if (this.beam > 0) {
            this.beam--;
        }
        if (this.smile > 0) {
            this.smile--;
        }
        if (this.bitten > 0) {
            this.bitten--;
        }
        if (this.age % 4 == 0 || this.beam == BEAM_HOLDS - 1) {
            boolean thing = !this.mayBeUp();
            if (thing != this.thing()) {
                this.dataTracker.set(THING, thing);
                if (thing) {
                    this.getNavigation().stop();
                    this.setTarget(null);
                    this.setVelocity(this.getVelocity().multiply(0.2, 1.0, 0.2));
                } else {
                    this.gotUp();
                }
            }
            boolean funny = this.smile > 0;
            if (funny != this.funny()) {
                this.dataTracker.set(FUNNY, funny);
            }
            NightRun run = this.run();
            float want = this.own() * (thing ? 1.0F : 1.0F + (run == null ? 0.0F : run.fear() / 100.0F * this.grows())) * (funny ? 0.6F : 1.0F) * (this.beam > 0 ? 0.72F : 1.0F);
            if (Math.abs(want - this.size()) > 0.02F) {
                this.dataTracker.set(SIZE, this.size() + (want - this.size()) * 0.4F);
            }
            if (thing && run != null && (this.age + this.getId() * 4) % 24 == 0) {
                this.turnsUnseen(run);
            }
        }
    }

    /** A thing does not stir. But whoever looks away, and then looks again, finds it turned towards them. */
    protected void turnsUnseen(NightRun run) {
        if (this.done() || this.beam > 0) {
            return;
        }
        PlayerEntity near = null;
        for (PlayerEntity p : run.players()) {
            double q = p.squaredDistanceTo(this);
            if (p.isSpectator() || q > 60.0 * 60.0) {
                continue;
            }
            if (sees(p, this)) {
                return;
            }
            if (near == null || q < near.squaredDistanceTo(this)) {
                near = p;
            }
        }
        if (near != null) {
            this.face(near.getPos(), 180.0F);
            this.headYaw = this.bodyYaw;
        }
    }

    /** Whether something is, or may be, on the screen of this one: it lies the way they look. */
    static boolean sees(PlayerEntity who, Entity what) {
        Vec3d to = what.getBoundingBox().getCenter().subtract(who.getEyePos());
        return to.lengthSquared() < 1.0 || to.normalize().dotProduct(who.getRotationVec(1.0F)) > 0.3;
    }

    protected void gotUp() {
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (SIZE.equals(data)) {
            this.calculateDimensions();
        }
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        return super.getDimensions(pose).scaled(this.size());
    }

    // ------------------------------------------------------------------ what it does when it is up
    @Override
    protected void mobTick() {
        super.mobTick();
        if (this.thing()) {
            this.forwardSpeed = 0.0F;
            this.sidewaysSpeed = 0.0F;
            return;
        }
        if (this.seen > 0 && --this.seen == 0) {
            this.after = null;
        }
        if (this.age % 10 == 0) {
            LivingEntity before = this.getTarget();
            if (before instanceof PlayerEntity p) {
                this.after = p;
                this.seen = 500;
            }
            this.setTarget(this.look());
            if (this.getTarget() instanceof ServerPlayerEntity sp && before != sp) {
                BedLearn.met(sp, this);
            }
        }
        LivingEntity target = this.getTarget();
        if (target != null && target.isAlive() && !this.hidden(target)) {
            double reach = this.getWidth() * 0.5 + target.getWidth() * 0.5 + this.reach();
            this.getLookControl().lookAt(target, 30.0F, 30.0F);
            if (this.squaredDistanceTo(target) < reach * reach + 0.5 && Math.abs(target.getY() - this.getY()) < 2.5 * this.size()) {
                this.beside(target);
                if (this.bitten <= 0 && this.ready(target)) {
                    this.bitten = this.pause();
                    this.bite(target);
                }
            } else {
                this.go(target.getPos(), true);
            }
            return;
        }
        // whom it was after has slipped under a blanket: it tugs at that
        Vec3d fort = Fort.tugs(this, this.after);
        if (fort != null) {
            if (fort.squaredDistanceTo(this.getPos()) > 0.01) {
                this.go(fort, true);
            }
            return;
        }
        this.march();
    }

    /** Whoever it goes for: the nearest it can see, and rather one that stands guard than one that hides. */
    private LivingEntity look() {
        LivingEntity best = null;
        double near = SIGHT * SIGHT * this.size();
        for (LivingEntity e : this.getWorld().getEntitiesByClass(LivingEntity.class, this.getBoundingBox().expand(SIGHT, 5.0, SIGHT), e -> e.isAlive() && (e instanceof PlayerEntity p && !p.isCreative() && !p.isSpectator() || e instanceof Guard))) {
            double q = e.squaredDistanceTo(this) * (e instanceof Guard g ? g.draws() : 1.0);
            if (q < near && !this.hidden(e) && this.canSee(e)) {
                near = q;
                best = e;
            }
        }
        return best;
    }

    /** Whoever sits under a blanket with a light is not there, as far as it knows. */
    protected boolean hidden(LivingEntity who) {
        return who instanceof PlayerEntity p && Fort.hides(p);
    }

    /** Goes on to the bed, by the way there is. */
    protected void march() {
        NightRun run = this.run();
        if (run == null) {
            return;
        }
        Vec3d next = run.field.next(this);
        if (next != null) {
            this.go(next, false);
        }
    }

    /** Something that somebody has built stands in its way, and there is no way round: it takes a piece off it. True if it did. */
    public boolean pull(Vec3d to) {
        if (!(this.getWorld() instanceof net.minecraft.server.world.ServerWorld world)) {
            return false;
        }
        Vec3d way = to.subtract(this.getPos()).multiply(1.0, 0.0, 1.0);
        way = way.lengthSquared() < 1.0E-4 ? Vec3d.fromPolar(0.0F, this.getYaw()) : way.normalize();
        // (from the top: what stands on another is not to hang in the air)
        for (double d = 0.4; d < 2.4; d += 0.5) {
            for (int up = 2; up >= 0; up--) {
                net.minecraft.util.math.BlockPos p = net.minecraft.util.math.BlockPos.ofFloored(this.getX() + way.x * (this.getWidth() * 0.5 + d), this.getY() + up + 0.1, this.getZ() + way.z * (this.getWidth() * 0.5 + d));
                net.minecraft.block.BlockState s = world.getBlockState(p);
                if (s.getHardness(world, p) >= 0.0F && !s.getCollisionShape(world, p).isEmpty()) {
                    this.playSound(com.windykindy49.dreamrift.bed.BedSounds.BRICK_OFF, 0.8F, 0.7F);
                    return world.breakBlock(p, !com.windykindy49.dreamrift.bed.LittleHouse.of(world, p), this);
                }
            }
        }
        return false;
    }

    /** Moves towards a place in its own manner. {@code hunts}: it is after somebody, not on its way. */
    protected abstract void go(Vec3d to, boolean hunts);

    protected abstract void bite(LivingEntity target);

    /** What it does all the while that somebody is within its reach. */
    protected void beside(LivingEntity target) {
    }

    /** Whether it can strike whoever is within its reach just now. */
    protected boolean ready(LivingEntity target) {
        return true;
    }

    protected double reach() {
        return 0.6;
    }

    /** How long it waits between bites, in ticks. */
    protected int pause() {
        return 24;
    }

    /** How much it frightens the child when it is by the bed, for each second. */
    public float dread() {
        return 0.5F * this.size();
    }

    protected float blow() {
        return (float)this.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE);
    }

    /** Turned about the way it moves, all at once. */
    protected void face(Vec3d to, float most) {
        double dx = to.x - this.getX(), dz = to.z - this.getZ();
        if (dx * dx + dz * dz > 1.0E-4) {
            float yaw = (float)(MathHelper.atan2(dz, dx) * 57.2957763671875) - 90.0F;
            this.setYaw(this.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(yaw - this.getYaw()), -most, most));
            this.bodyYaw = this.getYaw();
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        boolean hurt = super.damage(source, amount);
        if (hurt && source.getAttacker() instanceof ServerPlayerEntity sp) {
            BedLearn.met(sp, this);
        }
        return hurt;
    }

    @Override
    public void onDeath(DamageSource source) {
        super.onDeath(source);
        if (source.getAttacker() instanceof ServerPlayerEntity sp) {
            BedLearn.beaten(sp, this);
        }
    }

    @Override
    public boolean isPushable() {
        return !this.thing() && super.isPushable();
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean canImmediatelyDespawn(double distance) {
        return false;
    }

    /** They belong to the night and are laid anew with it. */
    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected boolean shouldDropLoot() {
        return true;
    }

    @Override
    public boolean canBeLeashedBy(PlayerEntity player) {
        return false;
    }

    @Override
    public int getMaxLookPitchChange() {
        return 90;
    }

    @Override
    public boolean isTeammate(Entity other) {
        return other instanceof Foe || super.isTeammate(other);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("wakes", this.wakes);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.wakes = nbt.getInt("wakes");
    }

    /** Whoever stands in their way for somebody: a bear, a tin soldier, a friend of paper. */
    public interface Guard {
        /** How near it seems to them: less than one, and they go for it rather than for a person. */
        default double draws() {
            return 0.5;
        }
    }
}
