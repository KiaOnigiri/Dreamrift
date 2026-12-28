package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Memory;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.Post;
import com.windykindy49.dreamrift.deep.White;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * One of those whom nobody remembers: white all over, like something the snow has made. As long as anybody looks at them they stand. When nobody does they turn their heads, and come nearer, a step at a
 * time: they mean no harm, they would only like to be looked at. Whoever lets one stand right behind them for a while forgets something, and the white face has their features for a time.
 */
public class StatueEntity extends Entity {
    /** From how far they come, how far a step takes them, how near they stand, and how long they stand there unseen before they take something; how much that is, in hundredths of all one remembers. */
    public static int COMES_FROM = 26, WAITS = 60, TAKES = 10;
    public static final double STEP = 1.05, NEAR = 1.9;
    /** How long one takes to come to themselves with a letter in their hands, in ticks. */
    public static final int WAKES = 90;
    private static final TrackedData<Integer> WHO = DataTracker.registerData(StatueEntity.class, TrackedDataHandlerRegistry.INTEGER), WOKEN = DataTracker.registerData(StatueEntity.class, TrackedDataHandlerRegistry.INTEGER),
        FACE = DataTracker.registerData(StatueEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private double homeX, homeZ;
    private float homeYaw;
    private int behind, rest, face;
    // on the game of whoever looks
    public int noes;
    private int steps;
    private double toX, toY, toZ;

    public StatueEntity(EntityType<? extends StatueEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(WHO, 0);
        this.dataTracker.startTracking(WOKEN, 0);
        this.dataTracker.startTracking(FACE, -1);
    }

    public int who() {
        return this.dataTracker.get(WHO);
    }

    /** How far they have come to themselves, 0 to 1; between two ticks. */
    public float woken(float delta) {
        int w = this.dataTracker.get(WOKEN);
        return w <= 0 ? 0.0F : MathHelper.clamp((w + delta) / WAKES, 0.0F, 1.0F);
    }

    /** Whose features they have just now: that one's number, or -1. */
    public int face() {
        return this.dataTracker.get(FACE);
    }

    public void stand(int who, Ocean ocean, double dx, double dz, float yaw) {
        this.dataTracker.set(WHO, who);
        this.homeX = ocean.x() + dx;
        this.homeZ = ocean.z() + dz;
        this.homeYaw = yaw;
        double y = this.level(ocean, this.homeX, this.homeZ);
        // (somebody may have dug the letters away from there: they stand where the plain was)
        this.refreshPositionAndAngles(this.homeX, Double.isNaN(y) ? White.TOP + 1.0 : y, this.homeZ, yaw, 0.0F);
    }

    /** How high one stands there. */
    private double level(Ocean ocean, double x, double z) {
        World w = this.getWorld();
        net.minecraft.util.math.BlockPos.Mutable p = new net.minecraft.util.math.BlockPos.Mutable(MathHelper.floor(x), White.TOP + 7, MathHelper.floor(z));
        while (p.getY() > White.TOP - 2) {
            double top = w.getBlockState(p).getCollisionShape(w, p).getMax(net.minecraft.util.math.Direction.Axis.Y);
            if (top > 0.0) {
                return p.getY() + top;
            }
            p.move(0, -1, 0);
        }
        return Double.NaN;
    }

    // ---- with a letter
    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        if (Post.who(held) < 0 || this.woken(0.0F) > 0.0F) {
            return ActionResult.PASS;
        }
        if (player instanceof ServerPlayerEntity sp) {
            Post.give(sp, this, held);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    /** It is not theirs. */
    public void no() {
        this.getWorld().sendEntityStatus(this, (byte)62);
        this.playSound(DeepSounds.STATUE_NO, 0.9F, 1.0F);
    }

    /** It is theirs: colour comes back into them, and they get into the train. */
    public void remembers() {
        this.dataTracker.set(WOKEN, 1);
        this.playSound(DeepSounds.STATUE_WAKES, 1.2F, 1.0F);
    }

    @Override
    public void handleStatus(byte status) {
        if (status == 62) {
            this.noes = 26;
        } else {
            super.handleStatus(status);
        }
    }

    // ---- when nobody looks
    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            this.noes = Math.max(0, this.noes - 1);
            if (this.steps > 0) {
                this.setPosition(this.getX() + (this.toX - this.getX()) / this.steps, this.getY() + (this.toY - this.getY()) / this.steps, this.getZ() + (this.toZ - this.getZ()) / this.steps);
                this.steps--;
            }
            if (this.woken(0.0F) > 0.6F && this.random.nextInt(2) == 0) {
                this.getWorld().addParticle(DeepThings.SCRAP_MOTE, this.getParticleX(0.7), this.getRandomBodyY(), this.getParticleZ(0.7), 0.0, 0.08, 0.0);
            }
            return;
        }
        ServerWorld world = (ServerWorld)this.getWorld();
        int w = this.dataTracker.get(WOKEN);
        if (w > 0) {
            this.dataTracker.set(WOKEN, w + 1);
            if (w > WAKES + 10) {
                world.spawnParticles(DeepThings.SCRAP_MOTE, this.getX(), this.getY() + 0.9, this.getZ(), 40, 0.35, 0.8, 0.35, 0.05);
                this.discard();
            }
            return;
        }
        if (this.face > 0 && --this.face == 0) {
            this.dataTracker.set(FACE, -1);
        }
        if (this.rest > 0) {
            this.rest--;
        }
        if (this.age % 5 != 0) {
            return;
        }
        Ocean ocean = Ocean.at(this.getX());
        if (ocean == null || !Deep.is(world) || ocean.gone) {
            this.discard();
            return;
        }
        ServerPlayerEntity near = null;
        boolean seen = false;
        for (ServerPlayerEntity p : world.getPlayers()) {
            if (p.isSpectator() || Math.abs(p.getY() - this.getY()) > 24.0) {
                continue;
            }
            seen |= this.seenBy(p);
            if (p.squaredDistanceTo(this) < COMES_FROM * COMES_FROM && !p.isCreative() && !p.hasVehicle() && (near == null || p.squaredDistanceTo(this) < near.squaredDistanceTo(this))) {
                near = p;
            }
        }
        if (seen || this.who() == Post.SELF) {
            this.behind = 0;
            return;                                                          // (one's own likeness only stands there and waits)
        }
        if (near == null || this.rest > 0) {
            this.goHome(ocean);
            return;
        }
        double d = Math.hypot(near.getX() - this.getX(), near.getZ() - this.getZ());
        this.look(near.getX() - this.getX(), near.getZ() - this.getZ());
        if (d < NEAR + 0.35) {
            if ((this.behind += 5) >= WAITS) {
                this.behind = 0;
                this.rest = 900;
                this.face = 1200;
                this.dataTracker.set(FACE, near.getId());
                Memory.take(near, TAKES);
                near.playSound(DeepSounds.STATUE_TAKES, SoundCategory.NEUTRAL, 0.9F, 1.0F);
            }
        } else if (this.age % 15 == 0 && this.random.nextInt(3) != 0) {
            // to a place behind them, not into their eyes
            Vec3d back = near.getPos().subtract(Vec3d.fromPolar(0.0F, near.getYaw()).multiply(NEAR));
            this.step(ocean, back.x - this.getX(), back.z - this.getZ());
        }
    }

    /** One step that way; if something stands in it, a little to one side of it or to the other. */
    private void step(Ocean ocean, double dx, double dz) {
        double far = Math.hypot(dx, dz), go = Math.min(STEP, far);
        if (far < 0.05) {
            return;
        }
        for (double aside : ASIDE) {
            double a = MathHelper.atan2(dz, dx) + (this.getId() % 2 == 0 ? aside : -aside), x = this.getX() + Math.cos(a) * go, z = this.getZ() + Math.sin(a) * go, y = this.level(ocean, x, z);
            if (Double.isNaN(y) || Math.abs(y - this.getY()) > 1.3 || !this.getWorld().getOtherEntities(this, this.getDimensions(this.getPose()).getBoxAt(x, y, z).contract(0.05), e -> e instanceof StatueEntity || e instanceof TrainEntity).isEmpty()) {
                continue;
            }
            this.setPosition(x, y, z);
            this.getWorld().playSound(null, this.getBlockPos(), DeepSounds.STATUE_STEP, SoundCategory.NEUTRAL, 0.35F, 0.9F + this.random.nextFloat() * 0.2F);
            return;
        }
    }

    private static final double[] ASIDE = {0.0, 0.6, -0.6, 1.2, -1.2, 1.7, -1.7};

    private void goHome(Ocean ocean) {
        if (this.age % 15 == 0) {
            if (Math.hypot(this.homeX - this.getX(), this.homeZ - this.getZ()) > 0.6) {
                this.look(this.homeX - this.getX(), this.homeZ - this.getZ());
                this.step(ocean, this.homeX - this.getX(), this.homeZ - this.getZ());
            } else {
                this.setYaw(this.homeYaw);
            }
        }
    }

    private void look(double dx, double dz) {
        this.setYaw((float)(MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F);
    }

    /** Whether this one has them before their eyes. */
    private boolean seenBy(PlayerEntity p) {
        Vec3d to = this.getPos().add(0.0, 1.1, 0.0).subtract(p.getEyePos());
        double far = to.length();
        return far < 72.0 && (far < 0.8 || p.getRotationVec(1.0F).dotProduct(to.multiply(1.0 / far)) > 0.42) && p.canSee(this);
    }

    // ---- what a thing is that is no creature
    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient() && source.getAttacker() instanceof PlayerEntity) {
            this.playSound(DeepSounds.STATUE_STEP, 0.8F, 0.7F);
        }
        return false;
    }

    @Override
    public boolean canHit() {
        return !this.isRemoved();
    }

    @Override
    public boolean isCollidable() {
        return !this.isRemoved() && this.woken(0.0F) <= 0.0F;
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
        this.toX = x;
        this.toY = y;
        this.toZ = z;
        this.steps = 2;
        this.setRotation(yaw, pitch);
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }

    @Override
    public boolean isPushedByFluids() {
        return false;
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }
}
