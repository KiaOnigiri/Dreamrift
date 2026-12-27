package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.draw.CrayonItem;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.Bogeyman;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Below;
import com.windykindy49.dreamrift.bed.room.Room;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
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
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The Bogey. He is exactly as large as the child is afraid. When it is much afraid he stands higher than the bed and nothing is to be seen of him but his
 * eyes and his teeth; when it is less so he is as high as a cupboard, and claps the lights out with his hands, and can be climbed by his fur and drawn on; and when it is
 * hardly afraid any more he is no larger than anybody else, and hurt, and runs away under the bed. To strike him is of no use at all.
 *
 * <p>What there is to be done about him, and when, is in {@link Bogeyman}.
 */
public class BogeyEntity extends PathAwareEntity implements Shone, HookEntity.Climbed {
    /** How he is: as high as the room; as high as a cupboard; as high as anybody; and what is left of him then. */
    public static final int VAST = 0, LARGE = 1, SMALL = 2, LUMP = 3;
    /** What he does: nothing in particular, claps, hides his eyes, shakes himself, laughs, sulks. */
    public static final int STANDS = 0, CLAPS = 1, SHRINKS = 2, SHAKES = 3, LAUGHS = 4, SULKS = 5;
    private static final TrackedData<Byte> STAGE = DataTracker.registerData(BogeyEntity.class, TrackedDataHandlerRegistry.BYTE), DOES = DataTracker.registerData(BogeyEntity.class, TrackedDataHandlerRegistry.BYTE), DRAWN = DataTracker.registerData(BogeyEntity.class, TrackedDataHandlerRegistry.BYTE);
    private static final TrackedData<Float> BIG = DataTracker.registerData(BogeyEntity.class, TrackedDataHandlerRegistry.FLOAT);
    /** How large a texel of him is in each stage, in sixteenths of a block; and how high he is at the size of one. */
    public static final float[] SIZES = {3.5F, 1.2F, 1.0F, 1.0F};
    public static final float HIGH = 17.4F, WIDE = 4.3F;
    /** How long the arms are in the air before he claps, in ticks; how long he keeps his hands before his eyes when he is shone at. */
    public static int CLAP = 44, BLINDED = 80;
    /** From how near one can draw on his face, in blocks. */
    public static double DRAWS = 5.5;
    /** Those that there are, in each world, so that whoever moves, or listens, need not look about for them. */
    private static final Map<World, List<BogeyEntity>> ABOUT = Collections.synchronizedMap(new WeakHashMap<>());
    private int does, step, next = 60, hide, tired, beam, laughs;
    private Vec3d last = Vec3d.ZERO;
    /** For the client: how far he is into what he does, and what he did before. */
    public float into, intoWas;
    public int doing;
    /** For the client: how large he looks, in the measure of his large form; how far he has gone, in steps; how he turns to whoever is nearest; how he leans when he stands. */
    public float seen = SIZES[VAST], seenWas = seen, gone, goneWas, looks, looksWas, down, downWas, leans, leansWas;

    public BogeyEntity(EntityType<? extends BogeyEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
        this.experiencePoints = 0;
        this.setStepHeight(1.05F);
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 200.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.30).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 80.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STAGE, (byte)VAST);
        this.dataTracker.startTracking(DOES, (byte)STANDS);
        this.dataTracker.startTracking(DRAWN, (byte)0);
        this.dataTracker.startTracking(BIG, SIZES[VAST]);
    }

    public int stage() {
        return this.dataTracker.get(STAGE);
    }

    public int does() {
        return this.dataTracker.get(DOES);
    }

    /** What has been drawn on him, one bit each: a moustache, glasses, flowers. */
    public int drawn() {
        return this.dataTracker.get(DRAWN);
    }

    public float big() {
        return this.dataTracker.get(BIG);
    }

    private void does(int what, int long_) {
        this.dataTracker.set(DOES, (byte)what);
        this.does = long_;
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (BIG.equals(data) || STAGE.equals(data)) {
            this.calculateDimensions();
        }
        if (DOES.equals(data)) {
            this.into = this.intoWas = 0.0F;
        }
    }

    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        return switch (this.stage()) {
            case VAST -> EntityDimensions.fixed(6.0F, 12.0F);
            case LARGE -> EntityDimensions.fixed(WIDE * 2.1F * this.big() / SIZES[LARGE], HIGH * this.big() / SIZES[LARGE]);
            case SMALL -> EntityDimensions.fixed(1.0F, 1.7F);
            default -> EntityDimensions.fixed(0.9F, 0.9F);
        };
    }

    private Bogeyman man() {
        NightRun run = Rooms.run(this);
        return run == null ? null : run.bogeyman;
    }

    // ------------------------------------------------------------------ how large
    /** The child is more afraid, or less: he grows, or there is less of him. */
    public void becomes(int stage) {
        int was = this.stage();
        if (was == stage) {
            return;
        }
        this.dataTracker.set(STAGE, (byte)stage);
        this.does(STANDS, 0);
        this.next = 70;
        this.tired = 0;
        if (stage < was) {
            this.playSound(BedSounds.BOGEY_GROWS, 5.0F, 1.0F);
            this.dataTracker.set(DRAWN, (byte)0);
        } else {
            this.playSound(BedSounds.BOGEY_SHRINKS, 5.0F, 1.0F);
        }
        if (this.getWorld() instanceof ServerWorld sw) {
            sw.spawnParticles(ParticleTypes.SQUID_INK, this.getX(), this.getY() + 2.0, this.getZ(), 40, 2.0, 2.0, 2.0, 0.05);
        }
        if (stage == SMALL) {
            this.noClip = false;
            this.setNoGravity(false);
            this.hide = this.farthest();
        } else if (stage < SMALL) {
            this.noClip = true;
            this.setNoGravity(true);
        }
        this.calculateDimensions();
    }

    /** Does this and nothing else, with this drawn on him, for whoever stages a picture. */
    public void poses(int does, int drawn) {
        this.does(does, Integer.MAX_VALUE);
        this.dataTracker.set(DRAWN, (byte)drawn);
    }

    /** At once as large as this, for whoever stages a picture, and the tests. */
    public void at(int stage) {
        this.becomes(stage);
        this.dataTracker.set(BIG, SIZES[stage]);
    }

    @Override
    public void tick() {
        Vec3d before = this.getPos();
        super.tick();
        this.last = this.getPos().subtract(before);
        List<BogeyEntity> about = ABOUT.computeIfAbsent(this.getWorld(), w -> Collections.synchronizedList(new ArrayList<>()));
        if (!this.isRemoved() && !about.contains(this)) {
            about.add(this);
        }
        if (this.getWorld().isClient()) {
            if (this.doing != this.does()) {
                this.doing = this.does();
                this.into = 0.0F;
            }
            this.intoWas = this.into;
            this.into += 1.0F;
            this.shows(before);
            return;
        }
        float to = SIZES[this.stage()], is = this.big();
        if (Math.abs(to - is) > 0.004F) {
            this.dataTracker.set(BIG, is + MathHelper.clamp(to - is, -0.045F, 0.03F));
        }
        if (this.beam > 0) {
            this.beam--;
        }
        if (this.does > 0 && --this.does == 0) {
            this.did();
        }
        if (this.stage() == LARGE && this.getWorld() instanceof ServerWorld sw) {
            for (ServerPlayerEntity p : sw.getPlayers()) {
                if (!p.isOnGround() && climbed(p) == this) {
                    p.fallDistance = 0.0F;
                    ((com.windykindy49.dreamrift.mixin.bed.FloatingAccessor)p.networkHandler).dreamrift$floats(0);
                }
            }
        }
    }

    /** What of him goes on between two words of the server. */
    private void shows(Vec3d before) {
        int s = this.stage();
        float to = s >= SMALL ? 0.11F : this.big();
        if (this.age < 3) {
            this.seen = to;
        }
        this.seenWas = this.seen;
        this.seen += (to - this.seen) * (to < this.seen ? 0.13F : 0.09F);
        double went = Math.hypot(this.getX() - before.x, this.getZ() - before.z);
        this.goneWas = this.gone;
        this.gone += (float)(went / (s == VAST ? 11.0 : s == LARGE ? 3.6 : 0.62));
        this.leansWas = this.leans;
        this.leans += ((went < 0.004 ? 1.0F : 0.0F) - this.leans) * 0.05F;
        PlayerEntity near = this.getWorld().getClosestPlayer(this, s == VAST ? 220.0 : 60.0);
        float yaw = 0.0F, pitch = 0.0F;
        if (near != null) {
            Vec3d way = near.getEyePos().subtract(this.face());
            yaw = MathHelper.clamp(MathHelper.wrapDegrees((float)(MathHelper.atan2(way.z, way.x) * 57.2957763671875) - 90.0F - this.bodyYaw), -60.0F, 60.0F);
            pitch = MathHelper.clamp((float)(-MathHelper.atan2(way.y, way.horizontalLength()) * 57.2957763671875), -25.0F, 60.0F);
        }
        this.looksWas = this.looks;
        this.downWas = this.down;
        this.looks += (yaw - this.looks) * 0.10F;
        this.down += (pitch - this.down) * 0.10F;
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        List<BogeyEntity> about = ABOUT.get(this.getWorld());
        if (about != null) {
            about.remove(this);
        }
    }

    // ------------------------------------------------------------------ his fur
    /** How far his fur is from the middle of him at this height over his feet, in blocks. */
    private double round(double high) {
        double k = this.big() / SIZES[LARGE], t = high / (HIGH * k);
        return t < 0.0 || t > 1.06 ? 0.0 : (t < 0.5 ? WIDE : WIDE * Math.sqrt(Math.max(0.03, 1.0 - MathHelper.square((t - 0.42) / 0.66)))) * k;
    }

    /** The one of them that is in this world, or null. */
    public static BogeyEntity here(World world) {
        List<BogeyEntity> about = ABOUT.get(world);
        if (about != null) {
            synchronized (about) {
                about.removeIf(Entity::isRemoved);
                return about.isEmpty() ? null : about.get(0);
            }
        }
        return null;
    }

    /** The one of them this player hangs on by the fur just now, or null. */
    public static BogeyEntity climbed(PlayerEntity p) {
        List<BogeyEntity> about = ABOUT.get(p.getWorld());
        if (about == null || about.isEmpty() || p.isSpectator() || p.getAbilities().flying) {
            return null;
        }
        synchronized (about) {
            for (BogeyEntity b : about) {
                if (b.stage() != LARGE) {
                    continue;
                }
                double r = b.round(p.getY() - b.getY() + 0.5), far = Math.hypot(p.getX() - b.getX(), p.getZ() - b.getZ());
                if (!b.isRemoved() && r > 0.0 && far < r + 0.75) {
                    return b;
                }
            }
        }
        return null;
    }

    /**
     * Moves one who hangs on him: up while they go on, down while they go back, round him sideways; and with him wherever he goes. Whoever looks away from him
     * and jumps lets go. False for one who stands before him and does not mean to climb.
     */
    public boolean carries(PlayerEntity p, Vec3d input, boolean jumps) {
        Vec3d off = p.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0);
        double far = off.length(), high = p.getY() - this.getY() + 0.5, most = HIGH * this.big() / SIZES[LARGE];
        Vec3d out = far < 0.01 ? new Vec3d(1.0, 0.0, 0.0) : off.multiply(1.0 / far), look = Vec3d.fromPolar(0.0F, p.getYaw());
        double away = look.dotProduct(out);
        if (p.isOnGround() && (away > -0.2 || input.z <= 0.0 && !jumps)) {
            return false;
        }
        if (jumps && away > 0.25) {
            Vec3d leap = look.multiply(0.55).add(0.0, 0.42, 0.0);
            p.setVelocity(leap);
            p.move(net.minecraft.entity.MovementType.SELF, leap);
            return true;
        }
        double up = input.z > 0.0 || jumps ? 0.17 : input.z < 0.0 ? -0.17 : 0.0;
        if (high > most * 0.99) {
            up = Math.min(up, 0.0);
        }
        // he hangs where the fur ends, neither inside nor in the air
        double in = MathHelper.clamp(this.round(high + up) + 0.12 - far, -0.22, 0.22);
        // (to the left of somebody who looks at the middle of him is to the right of him)
        Vec3d side = new Vec3d(-out.z, 0.0, out.x).multiply(MathHelper.clamp(-input.x, -1.0, 1.0) * 0.13 * (away > 0.0 ? 1.0 : -1.0));
        Vec3d go = this.moved().add(out.multiply(in)).add(side).add(0.0, up, 0.0);
        p.setVelocity(go);
        p.move(net.minecraft.entity.MovementType.SELF, go);
        p.setVelocity(side.x, 0.0, side.z);
        p.onLanding();
        return true;
    }

    /** How far he has moved in this tick: whoever hangs on him goes with him. */
    public Vec3d moved() {
        return this.last;
    }

    /** Where his face is: between the eyes and the teeth. */
    public Vec3d face() {
        double k = this.big() / 16.0;
        if (this.stage() >= SMALL) {
            return this.getPos().add(0.0, this.getHeight() * 0.6, 0.0).add(Vec3d.fromPolar(0.0F, this.bodyYaw).multiply(0.5));
        }
        return this.getPos().add(0.0, 134.0 * k, 0.0).add(Vec3d.fromPolar(0.0F, this.bodyYaw).multiply(56.0 * k));
    }

    // ------------------------------------------------------------------ what he does
    /** The light of a torch in his eyes. */
    @Override
    public void shoneOn(LivingEntity by) {
        this.beam = 6;
        if (by instanceof ServerPlayerEntity sp) {
            BedLearn.learn(sp, "bed_bogey");
        }
        if (this.stage() == LARGE && this.does() != SHRINKS && this.does() != LAUGHS) {
            this.does(SHRINKS, BLINDED);
            this.playSound(BedSounds.BOGEY_GROWLS, 3.0F, 1.25F);
        }
    }

    private void turn(Vec3d to, float most) {
        double dx = to.x - this.getX(), dz = to.z - this.getZ();
        if (dx * dx + dz * dz > 1.0E-3) {
            float yaw = (float)(MathHelper.atan2(dz, dx) * 57.2957763671875) - 90.0F;
            this.setYaw(this.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(yaw - this.getYaw()), -most, most));
            this.bodyYaw = this.headYaw = this.getYaw();
        }
    }

    /** Goes a step at a time: with each of them the floor shakes. True when he is there. */
    private boolean strides(Vec3d to, double long_, int each) {
        Vec3d way = to.subtract(this.getPos()).multiply(1.0, 0.0, 1.0);
        double far = way.length();
        if (far < long_ * 0.6) {
            this.setVelocity(Vec3d.ZERO);
            this.step = 0;
            return true;
        }
        this.turn(to, 2.6F);
        int t = this.step++ % each;
        // (one foot is in the air for two thirds of the time)
        double part = t < each * 2 / 3 ? Math.sin((t + 0.5) / (each * 2 / 3.0) * Math.PI) * Math.PI / 2.0 / (each * 2 / 3.0) : 0.0;
        this.setVelocity(way.multiply(Math.min(long_, far) * part / far));
        if (t == each * 2 / 3) {
            this.treads();
        }
        return false;
    }

    private void treads() {
        boolean vast = this.stage() == VAST;
        this.playSound(BedSounds.BOGEY_STEP, vast ? 9.0F : 4.0F, vast ? 0.72F : 1.0F);
        ServerWorld world = (ServerWorld)this.getWorld();
        world.spawnParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(), this.getY() + 0.1, this.getZ(), vast ? 30 : 10, vast ? 5.0 : 2.0, 0.1, vast ? 5.0 : 2.0, 0.01);
        Bogeyman man = this.man();
        if (man != null) {
            man.shakes(this, vast);
        }
    }

    @Override
    protected void mobTick() {
        super.mobTick();
        NightRun run = Rooms.run(this);
        Bogeyman man = this.man();
        if (run == null || man == null) {
            return;
        }
        switch (this.stage()) {
            case VAST -> {
                // he comes from the wardrobe, and bends over the bed
                Vec3d by = run.at(86.0, 0.0, 176.0);
                if (this.strides(by, 11.0, 74)) {
                    this.turn(run.at(24.0, 0.0, 214.0), 1.5F);
                }
            }
            case LARGE -> this.goesAbout(run, man);
            case SMALL -> this.runsAway(run);
            default -> {
                this.setVelocity(0.0, this.isOnGround() ? 0.0 : this.getVelocity().y - 0.04, 0.0);
                PlayerEntity near = this.getWorld().getClosestPlayer(this, 10.0);
                if (near != null) {
                    this.turn(near.getPos(), 8.0F);
                }
            }
        }
    }

    private void goesAbout(NightRun run, Bogeyman man) {
        if (this.does() != STANDS) {
            this.setVelocity(Vec3d.ZERO);
            return;
        }
        int lamp = man.nearest(this.getPos());
        if (this.next > 0) {
            this.next--;
        }
        if (lamp >= 0) {
            Vec3d by = man.before(lamp);
            if (this.strides(by, 3.6, 26)) {
                this.turn(man.lamp(lamp), 5.0F);
                if (this.next <= 0) {
                    this.does(CLAPS, CLAP);
                    this.playSound(BedSounds.BOGEY_GROWLS, 3.0F, 1.0F);
                }
            }
        } else {
            // it is as dark as he wants it: he stands by the bed and grows
            this.strides(run.at(66.0, 0.0, 190.0), 3.6, 26);
        }
        // whoever is before his feet he brushes aside
        if (this.age % 50 == 0) {
            for (PlayerEntity p : run.players()) {
                Vec3d off = p.getPos().subtract(this.getPos());
                if (!p.isCreative() && !p.isSpectator() && climbed(p) == null && p.isOnGround() && off.horizontalLength() < WIDE + 3.0 && off.y < 3.0 && p.damage(this.getDamageSources().mobAttack(this), 3.0F)) {
                    Vec3d away = off.multiply(1.0, 0.0, 1.0).normalize();
                    p.setVelocity(away.x * 0.9, 0.4, away.z * 0.9);
                    p.velocityModified = true;
                }
            }
        }
        // and now and then he shakes himself, as a dog does
        int each = 240 - 20 * Math.min(6, man.step());
        if (this.age % each == each / 2 && run.players().stream().anyMatch(p -> climbed(p) == this)) {
            this.does(SHAKES, 34);
            this.playSound(BedSounds.BOGEY_SHAKES, 3.0F, 1.0F);
        }
    }

    /** He has come to the end of what he did. */
    private void did() {
        int what = this.does();
        this.does(STANDS, 0);
        this.next = 90;
        NightRun run = Rooms.run(this);
        Bogeyman man = this.man();
        if (run == null || man == null) {
            return;
        }
        this.next -= 8 * Math.min(6, man.step());
        if (what == CLAPS && this.stage() == LARGE) {
            int lamp = man.nearest(this.getPos());
            this.playSound(BedSounds.BOGEY_CLAPS, 6.0F, 1.0F);
            if (lamp >= 0) {
                man.set(lamp, false, null);
            }
        } else if (what == SHAKES) {
            for (PlayerEntity p : run.players()) {
                if (climbed(p) == this && !p.isSneaking()) {
                    Vec3d away = p.getPos().subtract(this.getPos()).multiply(1.0, 0.0, 1.0);
                    away = away.lengthSquared() < 0.01 ? new Vec3d(1.0, 0.0, 0.0) : away.normalize();
                    p.setVelocity(away.x * 1.0, 0.45, away.z * 1.0);
                    p.velocityModified = true;
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 60, 0, false, false, false));
                }
            }
        }
    }

    // ------------------------------------------------------------------ small, and hurt
    /** Looks for a place to hide from where he is now. */
    public void hides() {
        this.hide = this.farthest();
        this.step = 0;
    }

    /** The place to hide that is the farthest from whoever is nearest. */
    private int farthest() {
        NightRun run = Rooms.run(this);
        PlayerEntity p = this.getWorld().getClosestPlayer(this, 80.0);
        int best = 0;
        double far = -1.0;
        for (int i = 0; run != null && i < Below.HIDES.length; i++) {
            if (i == this.hide) {
                continue;
            }
            Vec3d h = run.at(Below.HIDES[i][0] + 0.5, 0.0, Below.HIDES[i][1] + 0.5);
            if (h.squaredDistanceTo(this.getPos()) < 14.0 * 14.0) {
                // (that is no running away)
                continue;
            }
            double q = (p == null ? 100.0 : p.squaredDistanceTo(h)) * (0.6 + this.random.nextDouble() * 0.8);
            if (q > far) {
                far = q;
                best = i;
            }
        }
        return best;
    }

    private void runsAway(NightRun run) {
        Vec3d here = Rooms.local(this.getPos());
        PlayerEntity near = this.getWorld().getClosestPlayer(this, 24.0);
        // somebody makes a face at him
        PlayerEntity funny = null;
        for (PlayerEntity p : run.players()) {
            if (faces(p) && p.squaredDistanceTo(this) < 5.5 * 5.5 && Foe.sees(p, this)) {
                funny = p;
            }
        }
        if (funny != null) {
            this.getNavigation().stop();
            this.setVelocity(0.0, this.getVelocity().y, 0.0);
            this.turn(funny.getPos(), 14.0F);
            if (this.does() != LAUGHS) {
                this.does(LAUGHS, 12);
                this.playSound(BedSounds.GIGGLE, 1.2F, 0.62F + 0.06F * Math.min(4, this.laughs / 12));
            }
            this.laughs++;
            if (this.laughs >= Bogeyman.LAUGHS + 4 * run.bogeyman.step()) {
                run.bogeyman.laughed(this, (ServerPlayerEntity)funny);
            }
            return;
        }
        if (this.does() == LAUGHS) {
            return;
        }
        if (this.tired > 0) {
            // he has run enough, and sits down with his back to one
            this.tired--;
            this.getNavigation().stop();
            if (this.does() != SULKS) {
                this.dataTracker.set(DOES, (byte)SULKS);
            }
            if (near != null) {
                this.turn(this.getPos().multiply(2.0).subtract(near.getPos()), 10.0F);
            }
            if (this.tired == 0) {
                this.does(STANDS, 0);
                this.hide = this.farthest();
            }
            return;
        }
        int[] h = Below.HIDES[this.hide];
        Vec3d to = run.at(h[0] + 0.5, 0.0, h[1] + 0.5);
        if (here.squaredDistanceTo(h[0] + 0.5, 0.0, h[1] + 0.5) > 6.0) {
            if (this.age % 10 == 0 || this.getNavigation().isIdle()) {
                if (!this.getNavigation().startMovingTo(to.x, to.y, to.z, near != null && near.squaredDistanceTo(this) < 200.0 ? 1.25 + 0.03 * Math.min(6, run.bogeyman.step()) : 0.9)) {
                    // (there is something before him that somebody has built: he goes through it, as he did before there was anything)
                    Vec3d on = to.subtract(this.getPos()).multiply(1.0, 0.0, 1.0).normalize().multiply(0.25);
                    this.setPosition(this.getPos().add(on));
                }
            }
        } else if (near != null && near.squaredDistanceTo(this) < 30.0) {
            if (++this.step >= 3) {
                this.step = 0;
                this.tired = 170 - 15 * Math.min(6, run.bogeyman.step());
                this.playSound(BedSounds.BOGEY_SULKS, 1.2F, 1.0F);
            } else {
                this.hide = this.farthest();
                this.playSound(BedSounds.BOGEY_SULKS, 0.9F, 1.2F);
            }
        }
    }

    /** Whether this one makes a face: crouching, and with the torch under the chin. */
    public static boolean faces(PlayerEntity p) {
        return p.isSneaking() && Toys.Torch.shines(p);
    }

    // ------------------------------------------------------------------ what one does to him
    @Override
    public ActionResult interactAt(PlayerEntity player, Vec3d at, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        if (this.stage() == LUMP) {
            if (!this.getWorld().isClient() && hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp && this.man() != null) {
                this.man().asks(sp);
            }
            return ActionResult.success(this.getWorld().isClient());
        }
        if (this.stage() != LARGE || !(stack.getItem() instanceof CrayonItem)) {
            return ActionResult.PASS;
        }
        if (this.getWorld().isClient() || !(player instanceof ServerPlayerEntity sp)) {
            return ActionResult.SUCCESS;
        }
        if (this.does() == LAUGHS) {
            return ActionResult.CONSUME;
        }
        if (player.getEyePos().distanceTo(this.face()) > DRAWS) {
            sp.sendMessage(Text.translatable("message.dreamrift.bed.bogey_far"), true);
            return ActionResult.CONSUME;
        }
        for (int i = 0; i < 3; i++) {
            if ((this.drawn() & 1 << i) == 0) {
                this.dataTracker.set(DRAWN, (byte)(this.drawn() | 1 << i));
                stack.damage(8, player, e -> e.sendToolBreakStatus(hand));
                this.playSound(BedSounds.CRAYON, 2.0F, 0.8F);
                this.does(LAUGHS, 50);
                this.playSound(BedSounds.BOGEY_LAUGHS, 4.0F, 0.9F + i * 0.1F);
                Vec3d f = this.face();
                ((ServerWorld)this.getWorld()).spawnParticles(new DustParticleEffect(Vec3d.unpackRgb(0xF4F0E4).toVector3f(), 1.6F), f.x, f.y, f.z, 24, 1.4, 1.0, 1.4, 0.0);
                BedLearn.learn(sp, "bed_bogey");
                if (this.man() != null) {
                    this.man().drew(i);
                }
                break;
            }
        }
        return ActionResult.CONSUME;
    }

    /** He is as large as somebody is afraid of him: a blow makes that worse, and nothing else. */
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL)) {
            return super.damage(source, amount);
        }
        if (!this.getWorld().isClient() && source.getAttacker() instanceof PlayerEntity && this.timeUntilRegen <= 10) {
            this.timeUntilRegen = 20;
            this.playSound(this.stage() >= SMALL ? BedSounds.BOGEY_SULKS : BedSounds.BOGEY_GROWLS, this.stage() >= SMALL ? 1.2F : 4.0F, 0.85F);
            if (this.man() != null && this.stage() != LUMP) {
                this.man().struck(this.stage() == SMALL);
            }
        }
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(Entity entity) {
    }

    @Override
    public boolean isInsideWall() {
        return false;
    }

    @Override
    public boolean isClimbing() {
        return false;
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, net.minecraft.block.BlockState state, net.minecraft.util.math.BlockPos landedPosition) {
        this.fallDistance = 0.0F;
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    public boolean isFireImmune() {
        return true;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.stage() == LARGE ? BedSounds.BOGEY_IDLE : this.stage() == VAST ? BedSounds.BOGEY_BREATH : BedSounds.BOGEY_SMALL;
    }

    @Override
    protected float getSoundVolume() {
        return this.stage() == VAST ? 8.0F : this.stage() == LARGE ? 3.0F : 0.8F;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return this.stage() == VAST ? 110 : 130;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.HOSTILE;
    }
}
