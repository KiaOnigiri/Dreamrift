package com.windykindy49.dreamrift.deep.entity;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Memory;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * The one who goes by. It is as long as a street, and nobody has ever seen it but in pieces: an eye, a side that does not end, a fin overhead, a tail. It wants nothing. But it takes notice of light and of
 * whatever moves, and what it takes notice of remembers a quarter less afterwards. One puts the light out and keeps still, and it is gone by.
 */
public class PassingEntity extends Entity {
    /** How long it is, in blocks; how fast it goes, in hundredths of a block a tick; how far from one its side goes by. */
    public static final double LONG = 46.0;
    public static int GOES = 52;
    public static double ASIDE = 3.4, COMES_FROM = 78.0;
    /** How much memory is gone with whom it has noticed, in hundredths; for how many ticks in all one must have shone or moved for that. */
    public static int TAKES = 25, SEES_AFTER = 14;
    private static final TrackedData<Integer> LOOKS = DataTracker.registerData(PassingEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private double way;
    private UUID whom;
    private final Map<UUID, Integer> shown = new HashMap<>();
    private final Map<UUID, Vec3d> stood = new HashMap<>();
    private boolean gave;
    private int steps;
    private double toX, toY, toZ;
    /** For the picture: how far its eye has turned to whom it looks at, and for how many ticks it has. */
    public float heeds, prevHeeds;
    public int noticed;

    public PassingEntity(EntityType<? extends PassingEntity> type, World world) {
        super(type, world);
        this.setNoGravity(true);
        this.noClip = true;
        this.ignoreCameraFrustum = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(LOOKS, -1);
    }

    /** Whom it has noticed, by number, or -1. */
    public int looks() {
        return this.dataTracker.get(LOOKS);
    }

    public Vec3d ahead() {
        return Vec3d.fromPolar(0.0F, this.getYaw());
    }

    /** How far its nose has yet to go to be abreast of this spot; less than nothing when that has gone by. */
    public double nose(Vec3d of) {
        return of.subtract(this.getPos()).dotProduct(this.ahead());
    }

    /** It begins far off, so that it will go by this one, on one side of them. */
    public static PassingEntity send(ServerWorld world, ServerPlayerEntity by) {
        PassingEntity e = DeepThings.PASSING.create(world);
        float yaw = world.getRandom().nextFloat() * 360.0F;
        Vec3d on = Vec3d.fromPolar(0.0F, yaw), side = new Vec3d(-on.z, 0.0, on.x).multiply(world.getRandom().nextBoolean() ? 1.0 : -1.0);
        // no farther off than where whatever lives there still moves
        double from = Math.min(COMES_FROM, Math.max(24.0, world.getServer().getPlayerManager().getSimulationDistance() * 16.0 - 6.0));
        Vec3d at = by.getEyePos().subtract(on.multiply(from)).add(side.multiply(ASIDE + HALF)).add(0.0, -UNDER, 0.0);
        e.refreshPositionAndAngles(at.x, Math.max(com.windykindy49.dreamrift.deep.Stillness.FLOOR + SKIMS, at.y), at.z, yaw, 0.0F);
        e.whom = by.getUuid();
        world.spawnEntity(e);
        return e;
    }

    /** Half of how broad it is; how far under one's eyes its belly is, and how little above the ground at the least. */
    public static final double HALF = 3.2, UNDER = 2.4, SKIMS = 0.1;

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient()) {
            if (this.steps > 0) {
                this.setPosition(this.getX() + (this.toX - this.getX()) / this.steps, this.getY() + (this.toY - this.getY()) / this.steps, this.getZ() + (this.toZ - this.getZ()) / this.steps);
                this.steps--;
            }
            this.prevHeeds = this.heeds;
            this.heeds += ((this.looks() >= 0 ? 1.0F : 0.0F) - this.heeds) * 0.08F;
            this.noticed = this.looks() >= 0 ? this.noticed + 1 : 0;
            return;
        }
        ServerWorld world = (ServerWorld)this.getWorld();
        Vec3d on = this.ahead();
        double fast = GOES / 100.0 * (this.looks() >= 0 && this.age % 2 == 0 ? 0.7 : 1.0);
        ServerPlayerEntity whom = world.getServer().getPlayerManager().getPlayer(this.whom);
        this.way += fast;
        Vec3d aside = Vec3d.ZERO;
        if (whom != null && whom.getWorld() == world) {
            // it comes to pass by where they are now, not where they were
            double left = this.nose(whom.getPos());
            if (left > 9.0) {
                Vec3d off = whom.getEyePos().subtract(this.getPos()), cross = off.subtract(on.multiply(off.dotProduct(on)));
                double flat = Math.sqrt(cross.x * cross.x + cross.z * cross.z), want = ASIDE + HALF;
                if (flat > 0.01) {
                    aside = new Vec3d(cross.x / flat, 0.0, cross.z / flat).multiply(MathHelper.clamp((flat - want) * 0.03, -0.10, 0.10)).add(0.0, MathHelper.clamp((cross.y - UNDER) * 0.02, -0.04, 0.04), 0.0);
                }
            }
        }
        double y = Math.max(com.windykindy49.dreamrift.deep.Stillness.FLOOR + SKIMS, this.getY() + aside.y);
        this.setPosition(this.getX() + on.x * fast + aside.x, y, this.getZ() + on.z * fast + aside.z);
        for (ServerPlayerEntity p : world.getPlayers()) {
            this.notice(world, p);
        }
        if (!this.gave && whom != null && whom.getWorld() == world && this.nose(whom.getPos()) < -LONG - 2.0) {
            this.gave = true;
            this.gone(world, whom);
        }
        if (this.way > COMES_FROM * 2.0 + LONG + 20.0 || !Deep.is(world)) {
            this.discard();
        }
    }

    /** What gives light in one's hand. */
    public static boolean shines(ItemStack s) {
        Item i = s.getItem();
        return i instanceof BlockItem b && Block.getBlockFromItem(b).getDefaultState().getLuminance() > 5 || i == Items.LAVA_BUCKET || i == Items.GLOW_INK_SAC || i == DeepThings.LURE;
    }

    /** Whether one shows: a light in the hand, the lantern or the sounder of the bell, or that one moves. */
    private boolean shows(ServerPlayerEntity p) {
        Vec3d was = this.stood.put(p.getUuid(), p.getPos());
        if (p.getVehicle() instanceof BellEntity bell) {
            return bell.lit() || bell.listens();
        }
        return shines(p.getMainHandStack()) || shines(p.getOffHandStack()) || was != null && was.squaredDistanceTo(p.getPos()) > 0.0016;
    }

    /** It has noticed this one. */
    public void sees(PlayerEntity p) {
        this.dataTracker.set(LOOKS, p.getId());
    }

    private void notice(ServerWorld world, ServerPlayerEntity p) {
        if (p.isSpectator() || p.isCreative() || Deep.layer(p.getY()) != com.windykindy49.dreamrift.deep.Stillness.LAYER) {
            return;
        }
        double left = this.nose(p.getPos());
        Vec3d off = p.getPos().subtract(this.getPos());
        boolean shows = this.shows(p);
        if (left > 12.0 || left < -LONG * 0.5 || off.subtract(this.ahead().multiply(left)).lengthSquared() > 14.0 * 14.0 || this.looks() == p.getId() || !shows || !(p.getVehicle() instanceof BellEntity) && Memory.sheltered(p)) {
            return;
        }
        int n = this.shown.merge(p.getUuid(), 1, Integer::sum);
        if (n == SEES_AFTER) {
            this.sees(p);
            Memory.take(p, TAKES);
            Diver.log(p, "deep_silence");
        }
    }

    /** It has gone by. Whoever kept still finds something that has come off its side. */
    private void gone(ServerWorld world, ServerPlayerEntity p) {
        Diver.log(p, "deep_silence");
        if (this.shown.getOrDefault(p.getUuid(), 0) >= SEES_AFTER) {
            return;
        }
        DeepDeeds.give(p, "passed");
        Vec3d at = p.getEyePos().add(this.ahead().multiply(3.0));
        ItemEntity pearl = new ItemEntity(world, at.x, at.y, at.z, new ItemStack(DeepThings.PEARL, 1 + world.getRandom().nextInt(2)));
        pearl.setVelocity(0.0, 0.0, 0.0);
        world.spawnEntity(pearl);
    }

    @Override
    public void updateTrackedPositionAndAngles(double x, double y, double z, float yaw, float pitch, int steps, boolean interpolate) {
        this.toX = x;
        this.toY = y;
        this.toZ = z;
        this.steps = 3;
        this.setYaw(yaw);
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 160.0 * 160.0;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean canHit() {
        return false;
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

    /** For the checks: how long this one has shown themselves. */
    public int shown(PlayerEntity p) {
        return this.shown.getOrDefault(p.getUuid(), 0);
    }
}
