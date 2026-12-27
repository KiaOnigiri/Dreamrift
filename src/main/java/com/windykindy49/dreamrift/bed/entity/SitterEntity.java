package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.NightRun;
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
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Whoever sits on the chair. By light it is what was taken off in the evening: a gown over the back of the chair, a jumper, trousers, a hat on top. In the
 * dark it gets up, sixteen blocks high and more, and goes to the bed over everything there is on the floor. It is made of seven things on a few hangers, and of
 * each one that has been taken away in time it is the poorer: without the trousers it creeps, without the jumper it has no arms, without the hat it does not
 * see. When there is nothing left on the hangers there is nobody.
 */
public class SitterEntity extends Foe {
    /** What he is made of, from the top down. */
    public enum Wear {
        HAT, SCARF, ROBE, JUMPER, SHIRT, BELT, TROUSERS;

        public final int bit = 1 << this.ordinal();
        public final String id = this.name().toLowerCase(java.util.Locale.ROOT);
    }

    public static final int ALL = (1 << Wear.values().length) - 1;
    private static final TrackedData<Integer> HAS = DataTracker.registerData(SitterEntity.class, TrackedDataHandlerRegistry.INTEGER), HOLDS = DataTracker.registerData(SitterEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** 0 sits on the chair; 1 is up; 2 has been struck by light and lies on the floor in a heap. */
    private static final TrackedData<Byte> HOW = DataTracker.registerData(SitterEntity.class, TrackedDataHandlerRegistry.BYTE);
    /** Where he sits, in the measure of the room; where he sets his feet when he gets up; and the way he takes from there. */
    public static final double[] SEAT = {110.0, 23.0, 47.0};
    private static final double[][] WAY = {{110.0, 30.0}, {91.0, 33.0}, {88.0, 60.0}, {76.0, 104.0}, {60.0, 138.0}, {57.5, 176.0}, {57.5, 214.0}};
    /** How far he goes in a tick, and how much of that without his trousers; from how far he takes hold of one, in blocks; how long he holds them, in ticks. */
    public static double PACE = 0.17, CREEPS = 0.4, REACH = 5.5;
    public static int HOLD = 17;
    /** How long one pulls at one of his things before it comes off, in ticks. */
    public static int PULLS = 22;
    private int step, rises, holding, tugged, tugs, walked;
    private LivingEntity held;
    /** For the client: how far he has stood up from where he sat or lay. */
    public float stands, standsWas;

    public SitterEntity(EntityType<? extends SitterEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 110.0).add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.2).add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0).add(EntityAttributes.GENERIC_ARMOR, 4.0)
            .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(HAS, ALL);
        this.dataTracker.startTracking(HOLDS, 0);
        this.dataTracker.startTracking(HOW, (byte)0);
    }

    public boolean has(Wear w) {
        return (this.dataTracker.get(HAS) & w.bit) != 0;
    }

    public int worn() {
        return this.dataTracker.get(HAS);
    }

    public void wear(int bits) {
        this.dataTracker.set(HAS, bits & ALL);
    }

    public int how() {
        return this.dataTracker.get(HOW);
    }

    private void how(int how) {
        this.dataTracker.set(HOW, (byte)how);
        this.calculateDimensions();
    }

    public int held() {
        return this.dataTracker.get(HOLDS);
    }

    @Override
    public void onTrackedDataSet(TrackedData<?> data) {
        super.onTrackedDataSet(data);
        if (HOW.equals(data)) {
            this.calculateDimensions();
        }
    }

    /** As he sits he is a heap as wide as the seat; as he lies, one as flat as clothes are. */
    @Override
    public EntityDimensions getDimensions(EntityPose pose) {
        EntityDimensions d = super.getDimensions(pose);
        return switch (this.how()) {
            case 0 -> EntityDimensions.changing(5.0F, 11.0F);
            case 2 -> EntityDimensions.changing(6.5F, 2.4F);
            default -> this.has(Wear.TROUSERS) ? d : EntityDimensions.changing(d.width, d.height * 0.55F);
        };
    }

    @Override
    protected float grows() {
        return 0.25F;
    }

    @Override
    public float dread() {
        return 2.6F * this.size() * Integer.bitCount(this.worn()) / 7.0F;
    }

    @Override
    protected boolean done() {
        return this.worn() == 0;
    }

    // ------------------------------------------------------------------ up, and down again
    @Override
    protected void gotUp() {
        NightRun run = this.run();
        if (this.how() == 0 && run != null) {
            // whatever of his is not in a basket by now has come back to him
            this.wear(run.chair.back(this));
            if (this.worn() == 0) {
                return;
            }
        }
        this.rises = this.how() == 0 ? 56 : 40;
        this.how(1);
        this.playSound(BedSounds.SITTER_UP, 3.0F, 1.0F);
    }

    /** Sits, is up, or lies in a heap, for whoever stages a picture. */
    public void poses(int how) {
        this.rises = 0;
        this.how(how);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.standsWas = this.stands;
            this.stands = MathHelper.clamp(this.stands + (this.how() == 1 && !this.thing() ? 0.022F : -0.09F), 0.0F, 1.0F);
            return;
        }
        if (this.tugged > 0) {
            this.tugged--;
        } else {
            this.tugs = 0;
        }
        if (this.how() == 1 && this.thing() && !this.isDead()) {
            // in the light he is nobody, and what he was made of falls down
            this.lets(false);
            this.how(2);
            this.setVelocity(Vec3d.ZERO);
            this.playSound(BedSounds.SITTER_FALLS, 2.4F, 1.0F);
        }
        if (this.how() == 2) {
            this.setVelocity(0.0, 0.0, 0.0);
        }
        if (this.held != null) {
            this.keepsHold();
        }
    }

    @Override
    protected void mobTick() {
        if (!this.thing() && this.rises > 0) {
            // he gets off the chair, or up from the floor, and that takes him a while
            this.rises--;
            NightRun run = this.run();
            if (run != null && Rooms.local(this.getPos()).y > 0.05) {
                Vec3d to = run.at(WAY[0][0], 0.0, WAY[0][1]);
                this.setVelocity(to.subtract(this.getPos()).multiply(1.0 / Math.max(1.0, this.rises - 14)));
                if (this.rises <= 14) {
                    this.refreshPositionAndAngles(this.getX(), to.y, this.getZ(), this.getYaw(), 0.0F);
                }
            } else {
                this.setVelocity(Vec3d.ZERO);
            }
            this.setTarget(null);
            return;
        }
        if (this.held != null) {
            this.setVelocity(Vec3d.ZERO);
            return;
        }
        super.mobTick();
    }

    /** Without his hat he sees nobody; and nobody who sits where he cannot reach down to is worth his while. */
    @Override
    protected boolean hidden(LivingEntity who) {
        return super.hidden(who) || !this.has(Wear.HAT) || who.getY() > this.getY() + 13.0;
    }

    @Override
    protected boolean ready(LivingEntity target) {
        return this.has(Wear.JUMPER) && this.held == null;
    }

    @Override
    protected double reach() {
        return REACH;
    }

    @Override
    protected int pause() {
        return 70;
    }

    // ------------------------------------------------------------------ whom he picks up
    @Override
    protected void bite(LivingEntity target) {
        this.held = target;
        this.holding = HOLD;
        this.dataTracker.set(HOLDS, target.getId());
        this.setVelocity(Vec3d.ZERO);
        this.playSound(BedSounds.SITTER_GRABS, 2.0F, 1.0F);
        if (target instanceof ServerPlayerEntity sp) {
            BedLearn.met(sp, this);
        }
    }

    /** He lifts them up to where his face is, looks, and throws them away. It is over in less than a second. */
    private void keepsHold() {
        LivingEntity who = this.held;
        if (this.thing() || !who.isAlive() || who.isRemoved() || who.squaredDistanceTo(this) > 900.0) {
            this.lets(false);
            return;
        }
        Vec3d ahead = Vec3d.fromPolar(0.0F, this.getYaw());
        Vec3d at = this.getPos().add(ahead.multiply(3.2 * this.size())).add(0.0, 9.5 * this.size(), 0.0);
        who.setVelocity(at.subtract(who.getPos()).multiply(0.32));
        who.velocityModified = true;
        who.fallDistance = 0.0F;
        if (--this.holding <= 0) {
            who.damage(this.getDamageSources().mobAttack(this), this.blow());
            // away from the bed, and he lets them down no harder than one falls in a dream
            Vec3d away = Rooms.local(this.getPos()).x < 80.0 ? new Vec3d(1.0, 0.0, -0.5) : ahead;
            away = away.normalize();
            who.setVelocity(away.x * 0.95, 0.25, away.z * 0.95);
            who.velocityModified = true;
            who.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 34, 0, false, false, false));
            this.lets(true);
        }
    }

    private void lets(boolean threw) {
        if (this.held != null && threw) {
            this.playSound(BedSounds.SITTER_THROWS, 1.6F, 1.0F);
        }
        this.held = null;
        this.dataTracker.set(HOLDS, 0);
    }

    // ------------------------------------------------------------------ how he walks
    private void strides(Vec3d to, double pace) {
        Vec3d way = to.subtract(this.getPos()).multiply(1.0, 0.0, 1.0);
        double far = way.length();
        this.face(to, 5.0F);
        if (!this.has(Wear.TROUSERS)) {
            pace *= CREEPS;
        }
        if (far < 0.4) {
            this.setVelocity(Vec3d.ZERO);
            return;
        }
        // (he goes where he looks: so he turns in a bow, as those do who are that tall)
        float off = Math.abs(MathHelper.wrapDegrees((float)(MathHelper.atan2(way.z, way.x) * 57.2957763671875) - 90.0F - this.getYaw()));
        Vec3d ahead = Vec3d.fromPolar(0.0F, this.getYaw()).multiply(pace * Math.max(0.15, 1.0 - off / 70.0));
        this.setVelocity(ahead.x, 0.0, ahead.z);
        this.walked++;
        if (this.walked % (this.has(Wear.TROUSERS) ? 19 : 26) == 0) {
            this.playSound(this.has(Wear.TROUSERS) ? BedSounds.SITTER_STEP : BedSounds.SITTER_DRAGS, 2.6F, 0.94F + this.random.nextFloat() * 0.12F);
            ((ServerWorld)this.getWorld()).spawnParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.1, this.getZ(), 5, 1.2, 0.05, 1.2, 0.01);
        }
        // whatever somebody has set up where he puts his foot does not stand there any more; but he does not stoop for a blanket
        if (this.walked % 19 == 10) {
            NightRun run = this.run();
            if (run != null) {
                net.minecraft.util.math.BlockPos f = this.getBlockPos();
                for (net.minecraft.util.math.BlockPos p : net.minecraft.util.math.BlockPos.iterate(f.add(-1, 0, -1), f.add(1, 1, 1))) {
                    net.minecraft.block.BlockState s = this.getWorld().getBlockState(p);
                    if (s.getHardness(this.getWorld(), p) >= 0.0F && !s.isAir() && !s.isOf(com.windykindy49.dreamrift.bed.block.Fort.CLOTH) && !s.isOf(com.windykindy49.dreamrift.bed.block.Fort.HUB)) {
                        this.getWorld().breakBlock(p.toImmutable(), !com.windykindy49.dreamrift.bed.LittleHouse.of(this.getWorld(), p), this);
                    }
                }
            }
        }
    }

    @Override
    protected void go(Vec3d to, boolean hunts) {
        this.strides(to, hunts ? PACE * 1.25 : PACE);
    }

    @Override
    protected void march() {
        NightRun run = this.run();
        if (run == null) {
            return;
        }
        if (!this.has(Wear.HAT) && this.age % 160 < 70) {
            // he feels his way: it takes him longer
            this.setVelocity(Vec3d.ZERO);
            return;
        }
        Vec3d here = Rooms.local(this.getPos());
        while (this.step < WAY.length - 1 && MathHelper.square(here.x - WAY[this.step][0]) + MathHelper.square(here.z - WAY[this.step][1]) < 9.0) {
            this.step++;
        }
        this.strides(run.at(WAY[this.step][0], 0.0, WAY[this.step][1]), PACE);
        if (this.step == WAY.length - 1 && here.z > 208.0) {
            // by the pillow he stands, and bends over it
            this.setVelocity(Vec3d.ZERO);
            this.face(run.at(20.0, 0.0, 214.0), 6.0F);
        }
    }

    @Override
    protected void turnsUnseen(NightRun run) {
        // (a gown does not turn on its hook; and he has all night)
    }

    // ------------------------------------------------------------------ taking him apart
    /** Whether he can be taken apart just now: as he sits by light, and when he has been felled by it. */
    public boolean loose() {
        return this.thing() && this.worn() != 0;
    }

    @Override
    public ActionResult interactAt(PlayerEntity player, Vec3d at, Hand hand) {
        if (hand == Hand.OFF_HAND || !this.loose()) {
            return ActionResult.PASS;
        }
        if (!this.getWorld().isClient() && player instanceof ServerPlayerEntity sp) {
            this.tugged = 9;
            this.tugs += 4;
            if (this.age % 2 == 0) {
                this.playSound(BedSounds.CLOTH, 0.5F, 1.2F + this.random.nextFloat() * 0.2F);
            }
            if (this.tugs >= PULLS) {
                this.tugs = 0;
                this.comesOff(sp, this.grasped(at));
            }
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    /** What of his the hand is on: by how high it is as he sits; as he lies, whatever is uppermost. */
    private Wear grasped(Vec3d at) {
        Wear[] by;
        if (this.how() != 0) {
            by = Wear.values();
        } else {
            double y = at.y;
            by = y > 8.6 ? new Wear[]{Wear.HAT, Wear.SCARF, Wear.ROBE, Wear.JUMPER, Wear.SHIRT, Wear.BELT, Wear.TROUSERS} : y > 7.0 ? new Wear[]{Wear.SCARF, Wear.HAT, Wear.ROBE, Wear.JUMPER, Wear.SHIRT, Wear.BELT, Wear.TROUSERS}
                : y > 2.6 ? new Wear[]{Wear.ROBE, Wear.JUMPER, Wear.SHIRT, Wear.SCARF, Wear.BELT, Wear.HAT, Wear.TROUSERS} : y > 1.6 ? new Wear[]{Wear.BELT, Wear.TROUSERS, Wear.SHIRT, Wear.JUMPER, Wear.ROBE, Wear.SCARF, Wear.HAT}
                : new Wear[]{Wear.TROUSERS, Wear.BELT, Wear.SHIRT, Wear.JUMPER, Wear.ROBE, Wear.SCARF, Wear.HAT};
        }
        for (Wear w : by) {
            if (this.has(w)) {
                return w;
            }
        }
        return null;
    }

    /** One of his things comes away in one's hands. In the dark it comes apart at the seams besides, and does not go back to him tonight. */
    public void comesOff(ServerPlayerEntity by, Wear what) {
        if (what == null) {
            return;
        }
        NightRun run = this.run();
        boolean dark = run != null && run.dark() && this.how() != 0;
        this.wear(this.worn() & ~what.bit);
        ServerWorld world = (ServerWorld)this.getWorld();
        world.spawnParticles(new ItemStackParticleEffect(ParticleTypes.ITEM, new ItemStack(BedItems.WEAR[what.ordinal()])), by.getX(), by.getBodyY(0.8), by.getZ(), 10, 0.4, 0.3, 0.4, 0.04);
        this.playSound(dark ? BedSounds.SITTER_TORN : BedSounds.BUNDLE, 1.2F, 1.0F);
        BedLearn.learn(by, "bed_sitter");
        if (dark) {
            BedThings.give(by, new ItemStack(BedItems.SCRAP, 2));
        } else {
            BedThings.give(by, new ItemStack(BedItems.WEAR[what.ordinal()]));
        }
        if (run != null) {
            run.chair.took(what, dark);
            // there is always something in the pockets
            if (run.chair.pocket(what)) {
                BedThings.give(by, new ItemStack(BedItems.BUTTON, 2 + this.random.nextInt(3)));
                BedThings.give(by, this.random.nextInt(3) == 0 ? new ItemStack(BedItems.COIN) : new ItemStack(this.random.nextBoolean() ? BedItems.MARBLE : BedItems.THREAD, 2));
            }
        }
        if (this.worn() == 0) {
            this.nobody(by);
        }
    }

    /** There is nothing left on the hangers. */
    private void nobody(ServerPlayerEntity by) {
        BedLearn.grant(by, "undressed");
        if (this.how() != 0) {
            NightRun run = this.run();
            this.playSound(BedSounds.SITTER_FALLS, 2.4F, 1.25F);
            if (run != null) {
                run.foes.down(this);
                run.frighten(-15.0F);
            }
            this.discard();
        }
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.thing() && !source.isOf(net.minecraft.entity.damage.DamageTypes.GENERIC_KILL)) {
            // one may beat a heap of clothes for as long as one likes
            if (!this.getWorld().isClient() && source.getAttacker() instanceof PlayerEntity) {
                this.playSound(BedSounds.CLOTH, 0.8F, 0.9F);
            }
            return false;
        }
        boolean hurt = super.damage(source, this.has(Wear.ROBE) ? amount * 0.6F : amount);
        if (hurt && this.held != null && this.random.nextInt(3) == 0) {
            this.lets(false);
        }
        return hurt;
    }

    @Override
    protected void updatePostDeath() {
        if (++this.deathTime >= 30 && !this.getWorld().isClient()) {
            this.discard();
        }
    }

    @Override
    protected void dropLoot(DamageSource source, boolean causedByPlayer) {
        this.dropStack(new ItemStack(BedItems.SCRAP, 4 + this.random.nextInt(4)));
        this.dropStack(new ItemStack(BedItems.BUTTON, 6 + this.random.nextInt(4)));
        this.dropStack(new ItemStack(BedItems.HOOK, 1));
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isInsideWall() {
        return false;
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, net.minecraft.block.BlockState state, net.minecraft.util.math.BlockPos landedPosition) {
        this.fallDistance = 0.0F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.thing() ? null : BedSounds.SITTER_IDLE;
    }

    @Override
    protected float getSoundVolume() {
        return 2.2F;
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 150;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return BedSounds.SITTER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return BedSounds.SITTER_FALLS;
    }
}
