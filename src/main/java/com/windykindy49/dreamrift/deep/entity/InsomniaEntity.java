package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.vigil.Rig;
import com.windykindy49.dreamrift.deep.vigil.Vigil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Insomnia. She sits on a lid of the one who sleeps and holds it by its edge, and with every beat of her wings it goes up a little; and on the wings a hundred eyes are open. One does not strike her dead:
 * one puts her eyes to sleep, one after another. What she does and when is told by {@link Vigil}; here is what can be seen of it from outside.
 */
public class InsomniaEntity extends HostileEntity {
    private static final TrackedData<Integer> STATE = DataTracker.registerData(InsomniaEntity.class, TrackedDataHandlerRegistry.INTEGER), WAS = DataTracker.registerData(InsomniaEntity.class, TrackedDataHandlerRegistry.INTEGER),
        SINCE = DataTracker.registerData(InsomniaEntity.class, TrackedDataHandlerRegistry.INTEGER), LOOK = DataTracker.registerData(InsomniaEntity.class, TrackedDataHandlerRegistry.INTEGER), WING = DataTracker.registerData(InsomniaEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Long> LOW = DataTracker.registerData(InsomniaEntity.class, TrackedDataHandlerRegistry.LONG), HIGH = DataTracker.registerData(InsomniaEntity.class, TrackedDataHandlerRegistry.LONG);
    private static final TrackedData<Float> OPEN = DataTracker.registerData(InsomniaEntity.class, TrackedDataHandlerRegistry.FLOAT), CALMS = DataTracker.registerData(InsomniaEntity.class, TrackedDataHandlerRegistry.FLOAT);
    private static final TrackedData<Vector3f> MARK = DataTracker.registerData(InsomniaEntity.class, TrackedDataHandlerRegistry.VECTOR3F);
    private static final TrackedData<Quaternionf> TURN = DataTracker.registerData(InsomniaEntity.class, TrackedDataHandlerRegistry.QUATERNIONF);
    /** Half of how high she is: her middle is so far over where she is told to be. */
    public static final double HALF = 1.6;
    // for the picture
    public final float[] shut = new float[Rig.EYES_ALL], prevShut = new float[Rig.EYES_ALL];
    public Quaternionf turn = new Quaternionf(), prevTurn = new Quaternionf();
    public float stares, prevStares, flinches, prevFlinches, own = 0.55F, prevOwn = 0.55F;
    private int steps;
    private double toX, toY, toZ;
    private boolean fresh = true;

    public InsomniaEntity(EntityType<? extends InsomniaEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
        this.setPersistent();
        this.ignoreCameraFrustum = true;
        this.experiencePoints = 0;
    }

    public static DefaultAttributeContainer.Builder attributes() {
        return HostileEntity.createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 100.0).add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0).add(EntityAttributes.GENERIC_FOLLOW_RANGE, 64.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.startTracking(STATE, Rig.SITS);
        this.dataTracker.startTracking(WAS, Rig.SITS);
        this.dataTracker.startTracking(SINCE, 0);
        this.dataTracker.startTracking(LOOK, -1);
        this.dataTracker.startTracking(WING, 0);
        this.dataTracker.startTracking(LOW, 0L);
        this.dataTracker.startTracking(HIGH, 0L);
        this.dataTracker.startTracking(OPEN, 0.0F);
        this.dataTracker.startTracking(CALMS, 0.0F);
        this.dataTracker.startTracking(MARK, new Vector3f());
        this.dataTracker.startTracking(TURN, new Quaternionf());
    }

    // ---- what is known of her on both sides
    public int state() {
        return this.dataTracker.get(STATE);
    }

    public int was() {
        return this.dataTracker.get(WAS);
    }

    private static int clock(World world) {
        return (int)(world.getTime() & 0x3FFFFFFFL);
    }

    /** For how long she has been at it, in ticks. */
    public int since() {
        return Math.max(0, clock(this.getWorld()) - this.dataTracker.get(SINCE));
    }

    public void does(int state) {
        if (state != this.state()) {
            this.dataTracker.set(WAS, this.state());
            this.dataTracker.set(STATE, state);
        }
        this.dataTracker.set(SINCE, clock(this.getWorld()));
    }

    public boolean shut(int eye) {
        return ((eye < 64 ? this.dataTracker.get(LOW) >>> eye : this.dataTracker.get(HIGH) >>> eye - 64) & 1L) != 0L;
    }

    public void shut(long low, long high) {
        this.dataTracker.set(LOW, low);
        this.dataTracker.set(HIGH, high);
    }

    public long low() {
        return this.dataTracker.get(LOW);
    }

    public long high() {
        return this.dataTracker.get(HIGH);
    }

    /** How many of the hundred are open yet. */
    public int awake() {
        return Rig.EYES_ALL - Long.bitCount(this.dataTracker.get(LOW)) - Long.bitCount(this.dataTracker.get(HIGH));
    }

    /** How far the lid is open that she holds, 0 to 1. */
    public float open() {
        return this.dataTracker.get(OPEN);
    }

    public void open(float open) {
        if (Math.abs(open - this.open()) > 0.001F) {
            this.dataTracker.set(OPEN, open);
        }
    }

    /** At the end: how near she is to shutting her own two eyes, 0 to 1. */
    public float calms() {
        return this.dataTracker.get(CALMS);
    }

    public void calms(float c) {
        this.dataTracker.set(CALMS, c);
    }

    public void looks(Entity at) {
        this.dataTracker.set(LOOK, at == null ? -1 : at.getId());
    }

    public Entity looks() {
        int id = this.dataTracker.get(LOOK);
        return id < 0 ? null : this.getWorld().getEntityById(id);
    }

    public int wing() {
        return this.dataTracker.get(WING);
    }

    public void wing(int wing) {
        this.dataTracker.set(WING, wing);
    }

    /** Where the gaze of a wing falls: told from her, so that no number of it is too great. */
    public Vec3d mark() {
        Vector3f m = this.dataTracker.get(MARK);
        return this.getPos().add(m.x, m.y, m.z);
    }

    public void mark(Vec3d at) {
        this.dataTracker.set(MARK, new Vector3f((float)(at.x - this.getX()), (float)(at.y - this.getY()), (float)(at.z - this.getZ())));
    }

    public Quaternionf turned() {
        return this.dataTracker.get(TURN);
    }

    public Vec3d middle() {
        return this.getPos().add(0.0, HALF, 0.0);
    }

    /** Puts her there: her middle, which way her front looks and which way her back. */
    public void stand(Vec3d middle, Quaternionf turn) {
        this.dataTracker.set(TURN, new Quaternionf(turn));
        this.setPosition(middle.x, middle.y - HALF, middle.z);
        Vector3f f = new Vector3f(0.0F, 0.0F, -1.0F).rotate(turn);
        this.setYaw((float)(MathHelper.atan2(f.z, f.x) * 180.0 / Math.PI) - 90.0F);
        this.bodyYaw = this.headYaw = this.getYaw();
    }

    // ---- as time goes
    @Override
    public void tick() {
        super.tick();
        this.setVelocity(Vec3d.ZERO);
        if (this.getWorld().isClient()) {
            if (this.steps > 0) {
                this.setPosition(this.getX() + (this.toX - this.getX()) / this.steps, this.getY() + (this.toY - this.getY()) / this.steps, this.getZ() + (this.toZ - this.getZ()) / this.steps);
                this.steps--;
            }
            this.show();
        } else if (!Deep.is(this.getWorld())) {
            this.discard();
        } else {
            Vigil.idle((ServerWorld)this.getWorld(), this);
        }
    }

    private void show() {
        if (this.fresh) {
            this.turn = new Quaternionf(this.turned());
        }
        this.prevTurn = new Quaternionf(this.turn);
        this.turn.slerp(this.turned(), 0.42F);
        for (int i = 0; i < Rig.EYES_ALL; i++) {
            this.prevShut[i] = this.fresh ? this.shut(i) ? 1.0F : 0.0F : this.shut[i];
            float to = this.shut(i) || this.state() == Rig.FOLDS ? 1.0F : 0.0F;
            this.shut[i] = this.fresh ? to : MathHelper.clamp(this.shut[i] + MathHelper.clamp(to - this.shut[i], -0.09F, 0.16F), 0.0F, 1.0F);
        }
        this.fresh = false;
        this.prevStares = this.stares;
        this.prevFlinches = this.flinches;
        this.prevOwn = this.own;
        int s = this.state();
        this.stares += ((s == Rig.STARTLED || s == Rig.GAZE && this.since() < Rig.STRIKES + 4 || s == Rig.LAST && this.calms() < 0.05F ? 1.0F : 0.0F) - this.stares) * 0.18F;
        this.flinches = Math.max(0.0F, this.flinches - 0.09F);
        float lids = s == Rig.LAST ? this.calms() * 0.95F : s == Rig.FOLDS || s == Rig.DREAMS ? 1.0F : this.age % 173 < 5 ? 0.95F : 0.0F;
        this.own += (lids - this.own) * 0.22F;
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
        this.toX = x;
        this.toY = y;
        this.toZ = z;
        this.steps = this.squaredDistanceTo(x, y, z) > 24.0 * 24.0 ? 1 : 3;
        this.setYaw(yaw);
        this.bodyYaw = this.headYaw = yaw;
    }

    @Override
    public void tickMovement() {
    }

    @Override
    public void travel(Vec3d input) {
    }

    // ---- what one does to her
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (this.getWorld().isClient() || this.isRemoved() || amount <= 0.0F) {
            return false;
        }
        if (source.isOf(DamageTypes.OUT_OF_WORLD) || source.isOf(DamageTypes.GENERIC_KILL)) {
            this.discard();
            return true;
        }
        if (!(source.getAttacker() instanceof ServerPlayerEntity by) || this.timeUntilRegen > 10 || this.state() == Rig.FOLDS || this.state() == Rig.STARTLED) {
            return false;
        }
        this.timeUntilRegen = 20;
        this.hurtTime = this.maxHurtTime = 10;
        this.getWorld().sendEntityStatus(this, (byte)63);
        this.playSound(DeepSounds.INSOMNIA_HURT, 1.4F, 0.94F + this.random.nextFloat() * 0.12F);
        Vigil.struck((ServerWorld)this.getWorld(), this, by, amount);
        return true;
    }

    @Override
    public void handleStatus(byte status) {
        if (status == 63) {
            this.flinches = 1.0F;
            this.hurtTime = this.maxHurtTime = 10;
        } else {
            super.handleStatus(status);
        }
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushAway(Entity entity) {
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    @Override
    public boolean canBreatheInWater() {
        return true;
    }

    @Override
    public boolean canHaveStatusEffect(net.minecraft.entity.effect.StatusEffectInstance effect) {
        return false;
    }

    @Override
    public boolean canTarget(LivingEntity target) {
        return target instanceof PlayerEntity;
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    @Override
    public boolean canUsePortals() {
        return false;
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 200.0 * 200.0;
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return DeepSounds.INSOMNIA_HURT;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.HOSTILE;
    }
}
