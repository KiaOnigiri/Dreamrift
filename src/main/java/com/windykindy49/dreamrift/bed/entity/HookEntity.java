package com.windykindy49.dreamrift.bed.entity;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.mixin.bed.FloatingAccessor;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * The bent pin on its thread, once it has been thrown. Where it catches it holds, and the reel draws whoever has thrown it there: up a wall and over its
 * edge, across a gap, to a ceiling, under which one hangs. What is smaller than the one who throws comes to them instead.
 */
public class HookEntity extends Entity {
    private static final TrackedData<Integer> OWNER = DataTracker.registerData(HookEntity.class, TrackedDataHandlerRegistry.INTEGER), IN = DataTracker.registerData(HookEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Byte> HOLDS = DataTracker.registerData(HookEntity.class, TrackedDataHandlerRegistry.BYTE);
    /** How long the thread is, in blocks; how fast the pin flies, in blocks a tick; how fast one is drawn along at the most. */
    public static double REACH = 24.0, FLIES = 2.2, DRAWS = 0.95;
    private static final Map<PlayerEntity, HookEntity> THROWN = Collections.synchronizedMap(new WeakHashMap<>());
    private Vec3d from;
    private Vec3d in = Vec3d.ZERO;
    private int near;
    private boolean over;

    /** Whoever can be climbed on: the pin holds in their fur, and they do not come to the one who has thrown it. */
    public interface Climbed {
    }

    public HookEntity(EntityType<? extends HookEntity> type, World world) {
        super(type, world);
        this.noClip = true;
        this.setNoGravity(true);
        this.ignoreCameraFrustum = true;
    }

    public HookEntity(ServerWorld world, PlayerEntity owner) {
        this(BedEntities.HOOK, world);
        this.dataTracker.set(OWNER, owner.getId());
        Vec3d at = YoyoEntity.hand(owner);
        this.from = at;
        this.setPosition(at);
        Vec3d v = owner.getRotationVec(1.0F).multiply(FLIES);
        this.setVelocity(v);
        this.setRotation(owner.getYaw(), owner.getPitch());
        THROWN.put(owner, this);
    }

    /** The one this one has out just now, or null. */
    public static HookEntity of(PlayerEntity who) {
        HookEntity h = THROWN.get(who);
        return h == null || h.isRemoved() || h.getWorld() != who.getWorld() ? null : h;
    }

    public LivingEntity owner() {
        return this.getWorld().getEntityById(this.dataTracker.get(OWNER)) instanceof LivingEntity l ? l : null;
    }

    /** Which side of a block it holds in, or null while it flies or holds in somebody. */
    public Direction side() {
        int k = this.dataTracker.get(HOLDS);
        return k <= 0 || k > 6 ? null : Direction.byId(k - 1);
    }

    public boolean holds() {
        return this.dataTracker.get(HOLDS) != 0;
    }

    /** Whom it has caught, or null. */
    public Entity caught() {
        return this.dataTracker.get(IN) == 0 ? null : this.getWorld().getEntityById(this.dataTracker.get(IN));
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(OWNER, 0);
        this.dataTracker.startTracking(IN, 0);
        this.dataTracker.startTracking(HOLDS, (byte)0);
    }

    private static boolean reel(LivingEntity who) {
        return who.getMainHandStack().isOf(BedItems.GRAPPLE) || who.getOffHandStack().isOf(BedItems.GRAPPLE);
    }

    /** It is let go of: the thread runs back. */
    public void back() {
        if (!this.getWorld().isClient() && !this.isRemoved()) {
            this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.REEL, SoundCategory.PLAYERS, 0.5F, 1.4F);
            this.discard();
        }
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity owner = this.owner();
        boolean server = !this.getWorld().isClient();
        if (owner instanceof PlayerEntity p) {
            THROWN.put(p, this);
        }
        if (server && (owner == null || !owner.isAlive() || owner.isRemoved() || !reel(owner) || owner.isSneaking() && this.age > 4)) {
            this.back();
            return;
        }
        if (owner == null) {
            return;
        }
        if (!this.holds()) {
            this.flies(owner, server);
            return;
        }
        Entity caught = this.caught();
        if (this.dataTracker.get(IN) != 0) {
            if (caught == null || !caught.isAlive()) {
                if (server) {
                    this.back();
                }
                return;
            }
            if (server && this.age % 2 == 0 || this.in == Vec3d.ZERO) {
                this.in = this.in == Vec3d.ZERO ? this.getPos().subtract(caught.getPos()) : this.in;
            }
            this.setPosition(caught.getPos().add(this.in));
            if (!(caught instanceof Climbed)) {
                this.fetches(caught, owner, server);
                return;
            }
        } else if (server && this.age % 5 == 0) {
            BlockPos on = BlockPos.ofFloored(this.getPos().subtract(Vec3d.of(this.side().getVector()).multiply(0.1)));
            if (this.getWorld().getBlockState(on).getCollisionShape(this.getWorld(), on).isEmpty()) {
                this.back();
                return;
            }
        }
        this.draws(owner, server);
    }

    private void flies(LivingEntity owner, boolean server) {
        Vec3d a = this.getPos(), b = a.add(this.getVelocity());
        BlockHitResult wall = this.getWorld().raycast(new RaycastContext(a, b, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this));
        if (wall.getType() != HitResult.Type.MISS) {
            b = wall.getPos();
        }
        if (server) {
            Entity hit = null;
            double near = Double.MAX_VALUE;
            for (Entity e : this.getWorld().getOtherEntities(this, new Box(a, b).expand(0.6), e -> e != owner && e.isAlive() && e.canHit() && (e instanceof LivingEntity || e instanceof FoundEntity) && !e.isConnectedThroughVehicle(owner))) {
                var at = e.getBoundingBox().expand(0.35).raycast(a, b);
                double q = e.getBoundingBox().expand(0.35).contains(a) ? 0.0 : at.isPresent() ? at.get().squaredDistanceTo(a) : Double.MAX_VALUE;
                if (q < near) {
                    near = q;
                    hit = e;
                }
            }
            if (hit != null) {
                this.setPosition(a.add(b.subtract(a).normalize().multiply(Math.sqrt(near))));
                this.in = this.getPos().subtract(hit.getPos());
                this.dataTracker.set(IN, hit.getId());
                this.dataTracker.set(HOLDS, (byte)7);
                this.catches(owner);
                return;
            }
            if (wall.getType() != HitResult.Type.MISS) {
                this.setPosition(b);
                this.setVelocity(Vec3d.ZERO);
                this.dataTracker.set(HOLDS, (byte)(wall.getSide().getId() + 1));
                BlockState s = this.getWorld().getBlockState(wall.getBlockPos());
                ((ServerWorld)this.getWorld()).spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, s), b.x, b.y, b.z, 6, 0.05, 0.05, 0.05, 0.05);
                this.catches(owner);
                return;
            }
            if (this.from != null && b.squaredDistanceTo(this.from) > REACH * REACH) {
                this.back();
                return;
            }
        }
        this.setPosition(b);
    }

    private void catches(LivingEntity owner) {
        this.getWorld().playSound(null, this.getX(), this.getY(), this.getZ(), BedSounds.HOOK_HOLDS, SoundCategory.PLAYERS, 0.9F, 1.0F);
        this.getWorld().playSound(null, owner.getX(), owner.getY(), owner.getZ(), BedSounds.REEL, SoundCategory.PLAYERS, 0.7F, 1.0F);
        for (net.minecraft.util.Hand hand : net.minecraft.util.Hand.values()) {
            ItemStack s = owner.getStackInHand(hand);
            if (s.isOf(BedItems.GRAPPLE)) {
                s.damage(1, owner, e -> e.sendEquipmentBreakStatus(hand == net.minecraft.util.Hand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND));
                break;
            }
        }
    }

    /** What is not too large is drawn to the hand; what only lies there is in it. */
    private void fetches(Entity what, LivingEntity owner, boolean server) {
        if (!server) {
            return;
        }
        Vec3d to = owner.getPos().add(0.0, 0.6, 0.0).subtract(what.getPos());
        double far = to.length();
        if (far < 2.2 || this.age > 80 || what.getWidth() > 2.4F) {
            if (what instanceof FoundEntity f && owner instanceof PlayerEntity p && far < 4.0) {
                f.interact(p, net.minecraft.util.Hand.MAIN_HAND);
            }
            this.back();
            return;
        }
        Vec3d v = to.multiply(Math.min(0.7, 0.25 + far * 0.05) / far);
        if (what instanceof FoundEntity) {
            what.setPosition(what.getPos().add(v));
        } else {
            what.setVelocity(what.getVelocity().multiply(0.6).add(v.multiply(0.4)).add(0.0, 0.05, 0.0));
            what.fallDistance = 0.0F;
        }
        what.velocityModified = true;
        this.setPosition(what.getPos().add(this.in));
    }

    /** How high the edge is over which one who hangs here could climb and stand there: at the most three blocks above where it holds. NaN if there is none. */
    private double ledge() {
        Direction side = this.side();
        if (side == null || side.getAxis().isVertical()) {
            return Double.NaN;
        }
        BlockPos on = BlockPos.ofFloored(this.getPos().subtract(Vec3d.of(side.getVector()).multiply(0.1)));
        for (int up = 1; up <= 3; up++) {
            BlockPos p = on.up(up);
            if (this.getWorld().getBlockState(p).getCollisionShape(this.getWorld(), p).isEmpty() && this.getWorld().getBlockState(p.up()).getCollisionShape(this.getWorld(), p.up()).isEmpty()) {
                net.minecraft.util.shape.VoxelShape top = this.getWorld().getBlockState(p.down()).getCollisionShape(this.getWorld(), p.down());
                return top.isEmpty() ? p.getY() : p.getY() - 1 + top.getMax(Direction.Axis.Y);
            }
        }
        return Double.NaN;
    }

    /** Where the breast of one who hangs on it is drawn to: before the wall it holds in, or under the ceiling; and so high over a floor that their feet come down on it. */
    private Vec3d there(LivingEntity owner) {
        Direction side = this.side();
        return side == null ? this.getPos() : side == Direction.UP ? this.getPos().add(0.0, owner.getHeight() * 0.8 + 0.2, 0.0) : this.getPos().add(Vec3d.of(side.getVector()).multiply(owner.getWidth() * 0.5 + 0.05));
    }

    private Vec3d way(LivingEntity owner) {
        return this.there(owner).subtract(owner.getPos().add(0.0, owner.getHeight() * 0.8, 0.0));
    }

    /** How fast whoever hangs on it goes in the next tick. */
    public Vec3d pulls(LivingEntity who) {
        Direction side = this.side();
        Vec3d way = this.way(who), v = who.getVelocity();
        double far = way.length(), top = this.ledge();
        if (!Double.isNaN(top) && (this.over || far < 1.3)) {
            // up the last bit of the wall, and over the edge of it
            this.over = true;
            Vec3d in = Vec3d.of(side.getVector()).multiply(-1.0);
            double lacks = top + 0.05 - who.getY(), beyond = who.getPos().subtract(this.getPos()).dotProduct(in);
            // (and no farther than that: the wall may be a thin one)
            return lacks > 0.0 ? in.multiply(0.05).add(0.0, Math.min(0.42, lacks + 0.12), 0.0) : who.isOnGround() || beyond > 0.35 ? new Vec3d(0.0, Math.min(0.0, v.y), 0.0) : in.multiply(0.2).add(0.0, 0.03, 0.0);
        }
        if (far > 1.0) {
            return v.multiply(0.80).add(way.multiply(DRAWS * 0.20 * Math.min(1.0, 0.45 + far / 6.0) / far)).add(0.0, 0.07, 0.0);
        }
        return way.multiply(0.25).add(0.0, 0.078, 0.0);
    }

    private void draws(LivingEntity owner, boolean server) {
        Direction side = this.side();
        double far = this.way(owner).length();
        if (server) {
            owner.fallDistance = 0.0F;
            if (owner instanceof ServerPlayerEntity sp) {
                // (whoever hangs on a thread does not fly, whatever the server thinks of it)
                ((FloatingAccessor)sp.networkHandler).dreamrift$floats(0);
            }
            if (far > REACH + 10.0) {
                this.back();
                return;
            }
            if (this.age % 7 == 0 && far > 1.6) {
                this.getWorld().playSound(null, owner.getX(), owner.getY(), owner.getZ(), BedSounds.REEL, SoundCategory.PLAYERS, 0.35F, 1.1F);
            }
            // when they stand over the edge, or where it lies, it has done what it was thrown for; under a ceiling, and on a wall that goes on, one hangs as long as one likes
            double top = this.ledge();
            this.near = far < 1.3 || this.near > 0 && !Double.isNaN(top) ? this.near + 1 : 0;
            boolean up = !Double.isNaN(top) && owner.isOnGround() && owner.getY() > top - 0.1 && owner.getY() < top + 1.2 && owner.getPos().subtract(this.getPos()).horizontalLength() < 3.0;
            if (up || this.near > 60 && !Double.isNaN(top) || this.near > 7 && side == Direction.UP || owner.isOnGround() && far < 1.3 && this.near > 2) {
                this.back();
            }
            return;
        }
        if (!(owner instanceof PlayerEntity p) || !p.isMainPlayer() || p.hasVehicle() || p.getAbilities().flying) {
            return;
        }
        p.fallDistance = 0.0F;
        p.setVelocity(this.pulls(p));
    }

    @Override
    public boolean shouldSave() {
        return false;
    }

    @Override
    public boolean shouldRender(double distance) {
        return distance < 128.0 * 128.0;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }
}
