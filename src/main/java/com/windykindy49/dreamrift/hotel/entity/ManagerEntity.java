package com.windykindy49.dreamrift.hotel.entity;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.room.Fight;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The manager, Mr Thirteen: a grandfather clock in a tailcoat. He has a dial for a face and its hands for a moustache, white gloves, and behind a glass door in his chest a pendulum, which is all of
 * him that can be hurt. What he does is led by the {@link Fight}, tick by tick, so that it can be done over again; here he only stands where he is put, and holds himself as he is told.
 */
public class ManagerEntity extends PathAwareEntity {
    /**
     * A clock among clocks; waking up and bowing; standing; a step, on the beat; a sweep with his longest hand; a hop, and down on the floor; bills out of his sleeve; ringing for the staff; the watch
     * in his glove, and all hands backwards; his door open and he on one knee; getting up again; counting in the middle of the floor; stopped.
     */
    public static final int CLOCK = 0, BOWS = 1, STANDS = 2, STEPS = 3, SWEEPS = 4, STAMPS = 5, BILLS = 6, RINGS = 7, WINDS = 8, OPEN = 9, RISES = 10, COUNTS = 11, STOPS = 12, FALLS = 13;
    /** How many ticks one beat lasts: he goes by it, and so does the music. */
    public static final int BEAT = 10;
    private static final TrackedData<Integer> ACT = DataTracker.registerData(ManagerEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** At which of its ticks the act was taken up (when time is put back it is not at its first), and how often one has been: the eyes start anew each time. */
    private static final TrackedData<Integer> FROM = DataTracker.registerData(ManagerEntity.class, TrackedDataHandlerRegistry.INTEGER), TURN = DataTracker.registerData(ManagerEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** What the hands of his dial stand at in the last hour, from 13 down; -1 before it. */
    private static final TrackedData<Integer> COUNT = DataTracker.registerData(ManagerEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> STAGE = DataTracker.registerData(ManagerEntity.class, TrackedDataHandlerRegistry.INTEGER);
    /** What is seen of him in the glass when the hall is mirrored; and whether it is his doing or his watch's that the hands run backwards now. */
    private static final TrackedData<Boolean> GLASS = DataTracker.registerData(ManagerEntity.class, TrackedDataHandlerRegistry.BOOLEAN), BACK = DataTracker.registerData(ManagerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    /** How often the case has been knocked at in time: 0, 1 or 2, and every knock anew. */
    private static final TrackedData<Integer> KNOCKED = DataTracker.registerData(ManagerEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> GUARDS = DataTracker.registerData(ManagerEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private final ServerBossBar bar = new ServerBossBar(Text.translatable("entity.dreamrift.hotel_manager"), BossBar.Color.YELLOW, BossBar.Style.NOTCHED_6);
    public Fight fight;
    private int act, since;
    /** For the eyes: ticks in this act; ticks since the last knock; how far his hands have run. */
    public int actAge, knockAge = 100;
    private int turnSeen = -1, knockSeen;
    public float hands, handsBefore, swing, swingBefore, pace, paceBefore, guard, guardBefore;
    /** With which foot he steps now. */
    public boolean foot;

    public ManagerEntity(EntityType<? extends ManagerEntity> type, World world) {
        super(type, world);
        this.setPersistent();
        this.experiencePoints = 0;
        this.setNoGravity(true);
        this.noClip = true;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return MobEntity.createMobAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 240.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(ACT, CLOCK);
        this.dataTracker.startTracking(FROM, 0);
        this.dataTracker.startTracking(TURN, 0);
        this.dataTracker.startTracking(COUNT, -1);
        this.dataTracker.startTracking(STAGE, 0);
        this.dataTracker.startTracking(GLASS, false);
        this.dataTracker.startTracking(BACK, false);
        this.dataTracker.startTracking(GUARDS, false);
        this.dataTracker.startTracking(KNOCKED, 0);
    }

    @Override
    protected void initGoals() {
    }

    // ------------------------------------------------------------------------------------------------ for whoever leads him

    public int act() {
        return this.getWorld().isClient() ? this.dataTracker.get(ACT) : this.act;
    }

    /** What he is seen to do. */
    public int seen() {
        return this.dataTracker.get(ACT);
    }

    /** Ticks in the present act. */
    public int since() {
        return this.getWorld().isClient() ? this.actAge : this.since;
    }

    /** Takes up an act, at one of its ticks. */
    public void act(int act, int from) {
        this.act = act;
        this.since = from;
        this.dataTracker.set(ACT, act);
        this.dataTracker.set(FROM, from);
        this.dataTracker.set(TURN, this.dataTracker.get(TURN) + 1);
    }

    /** One tick of the act has gone by. */
    public void on() {
        this.since++;
    }

    public void put(Vec3d at, float yaw) {
        this.setPosition(at);
        this.setYaw(yaw);
        this.setBodyYaw(yaw);
        this.setHeadYaw(yaw);
    }

    public int count() {
        return this.dataTracker.get(COUNT);
    }

    public void count(int n) {
        this.dataTracker.set(COUNT, n);
    }

    public int stage() {
        return this.dataTracker.get(STAGE);
    }

    public void stage(int n) {
        this.dataTracker.set(STAGE, n);
    }

    public boolean glass() {
        return this.dataTracker.get(GLASS);
    }

    public void glass(boolean on) {
        this.dataTracker.set(GLASS, on);
    }

    /** Whether what he does now he does for the second time. */
    public boolean back() {
        return this.dataTracker.get(BACK);
    }

    public void back(boolean on) {
        if (this.back() != on) {
            this.dataTracker.set(BACK, on);
        }
    }

    /** The case is knocked at: the so many-th time in time, from 1 on. */
    public void knocked(int n) {
        this.dataTracker.set(KNOCKED, (this.dataTracker.get(KNOCKED) / 4 + 1) * 4 + n);
    }

    public int knocks() {
        return this.dataTracker.get(KNOCKED) % 4;
    }

    /** Whether a hand of his lies on the door of the case. */
    public void guards(boolean on) {
        if (this.dataTracker.get(GUARDS) != on) {
            this.dataTracker.set(GUARDS, on);
        }
    }

    public boolean guards() {
        return this.dataTracker.get(GUARDS);
    }

    public boolean open() {
        return this.act() == OPEN;
    }

    /** Whether somebody stands before him and not behind him. */
    public boolean before(Vec3d at) {
        Vec3d d = at.subtract(this.getPos()).multiply(1.0, 0.0, 1.0);
        return d.lengthSquared() < 1.0E-4 || d.normalize().dotProduct(Vec3d.fromPolar(0.0F, this.getYaw())) > -0.15;
    }

    public ServerBossBar bar() {
        return this.bar;
    }

    // ------------------------------------------------------------------------------------------------ the tick

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.eyes();
            return;
        }
        this.setVelocity(Vec3d.ZERO);
        if (this.fight == null && this.age > 40 && Hotel.is(this.getWorld())) {
            // (led by nobody he is a clock, and there are enough of those)
            this.discard();
        }
    }

    private void eyes() {
        int turn = this.dataTracker.get(TURN);
        if (turn != this.turnSeen) {
            this.turnSeen = turn;
            this.actAge = this.dataTracker.get(FROM);
            this.foot ^= this.dataTracker.get(ACT) == STEPS;
        } else {
            this.actAge++;
        }
        int k = this.dataTracker.get(KNOCKED);
        this.knockAge++;
        if (k != this.knockSeen) {
            this.knockSeen = k;
            this.knockAge = 0;
        }
        this.guardBefore = this.guard;
        this.guard += ((this.guards() ? 1.0F : 0.0F) - this.guard) * 0.35F;
        this.handsBefore = this.hands;
        this.swingBefore = this.swing;
        this.paceBefore = this.pace;
        int act = this.act();
        // the hands of the dial go as time goes with him: on, not at all, or back, the faster the nearer it is
        float to = act == STOPS || act == CLOCK ? 0.0F : act == WINDS ? -0.05F - Math.min(1.0F, this.actAge / 24.0F) * 0.55F : this.back() ? 0.16F : 0.03F;
        this.pace += (to - this.pace) * 0.25F;
        this.hands += (this.glass() ? -1.0F : 1.0F) * this.pace;
        // and the pendulum with the beat
        this.swing += act == STOPS ? 0.0F : act == OPEN ? 0.25F : 1.0F;
    }

    // ------------------------------------------------------------------------------------------------ hands laid on him

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld().isClient() || this.isRemoved()) {
            return false;
        }
        if (source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return super.damage(source, amount);
        }
        if (this.fight != null && source.getAttacker() instanceof ServerPlayerEntity p) {
            this.fight.struck(this, p, source, amount);
        }
        // (the case feels nothing; what the pendulum feels is taken from him by whoever leads him)
        return false;
    }

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand == Hand.MAIN_HAND && player instanceof ServerPlayerEntity p && this.fight != null) {
            this.fight.asked(p);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public void onStartedTrackingBy(ServerPlayerEntity player) {
        super.onStartedTrackingBy(player);
        if (this.fight != null && this.fight.shows(player)) {
            this.bar.addPlayer(player);
        }
    }

    @Override
    public void onStoppedTrackingBy(ServerPlayerEntity player) {
        super.onStoppedTrackingBy(player);
        this.bar.removePlayer(player);
    }

    @Override
    public void remove(RemovalReason reason) {
        this.bar.clearPlayers();
        super.remove(reason);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(Entity entity) {
    }

    @Override
    public boolean cannotDespawn() {
        return true;
    }

    @Override
    public boolean canImmediatelyDespawn(double distance) {
        return false;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean canBeLeashedBy(PlayerEntity player) {
        return false;
    }

    @Override
    public boolean shouldSave() {
        return !Hotel.is(this.getWorld()) && super.shouldSave();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return null;
    }

    @Override
    protected void playStepSound(BlockPos pos, net.minecraft.block.BlockState state) {
    }

    @Override
    public Box getVisibilityBoundingBox() {
        return super.getVisibilityBoundingBox().expand(5.0, 2.0, 5.0);
    }

    @Override
    public int getMaxLookPitchChange() {
        return 90;
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound n) {
        super.readCustomDataFromNbt(n);
        if (n.contains("Act")) {
            this.act(n.getInt("Act"), n.getInt("Since"));
        }
        this.count(n.contains("Count") ? n.getInt("Count") : -1);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound n) {
        super.writeCustomDataToNbt(n);
        n.putInt("Act", this.act);
        n.putInt("Since", this.since);
        n.putInt("Count", this.count());
    }

    /** From 0 to 1 over so many ticks, softly. For the eyes. */
    public static float ease(float t, float over) {
        float k = MathHelper.clamp(t / over, 0.0F, 1.0F);
        return k * k * (3.0F - 2.0F * k);
    }
}
