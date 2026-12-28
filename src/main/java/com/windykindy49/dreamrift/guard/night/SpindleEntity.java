package com.windykindy49.dreamrift.guard.night;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Deeds;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.UninvitedEntity;
import com.windykindy49.dreamrift.guard.Comer;
import com.windykindy49.dreamrift.guard.Dreamt;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Mind;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.Through;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.Tameable;
import net.minecraft.entity.boss.WitherEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.entity.mob.WaterCreatureEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/**
 * What the spindle does. It winds itself up, throws its needle, the thread goes round somebody and is drawn tight; for a while they are held, and then the thread is wound in again. The thread always pulls against the
 * way one is going: whoever comes nearer has the needle in the ground behind them and comes no nearer, and whoever runs away, or a beast that strays from the herd, has the thread before them like a leash. What has
 * been let out one way is not given back. It holds one at a time, whatever it is wound with.
 */
public class SpindleEntity extends BlockEntity implements Dreamt {
    /** How far it throws, in blocks. */
    public static double REACH = 12.0;
    /** For how long it holds one, in ticks: by a thread of dreams, and by a thread of the moon. */
    public static int HOLDS = 100, MOON_HOLDS = 160;
    /** For how long it winds the thread in after that, in ticks. */
    public static int REELS = 60;
    /** How many throws it can carry, and how many come of a ball of dream thread, and of a notch of a spool of moon thread. */
    public static int CAPACITY = 32, PER_THREAD = 8, PER_NOTCH = 4;
    /** Nobody who is held is let nearer to it than this, in blocks. */
    public static double KEEPS_OFF = 3.5;
    /** Whoever has been let go is not caught again for so many ticks, by any of them. */
    public static int LETS_BE = 20;
    /** The Uninvited tears the thread in so many ticks, and with it goes so much of his nerve (all of it is 100). */
    public static int TORN_IN = 20, FRAYS = 35;

    public static final int DREAM = 0, MOON = 1;
    public static final int RESTS = 0, WINDS = 1, THROWS = 2, HELD = 3, REELING = 4;
    public static final int MONSTERS = 0, BEASTS = 1, STRANGERS = 2, ANYBODY = 3;
    /** How long it takes to wind itself up, and how far the needle flies in a tick, in blocks. */
    static final int WIND = 14;
    static final double FLIES = 2.6;
    /** By how much whoever is caught is drawn back at once, and by how much in a tick, in blocks. */
    private static final double TUG = 1.2, PULL = 0.24;
    private static final int TAUT = 1;
    /** Who is held just now or about to be, and by which: no two throw at one. */
    private static final Map<LivingEntity, SpindleEntity> CAUGHT = Collections.synchronizedMap(new WeakHashMap<>());
    /** And who has just been let go, and till what time of the world they are left alone. */
    private static final Map<LivingEntity, Long> LET_BE = Collections.synchronizedMap(new WeakHashMap<>());

    private UUID owner;
    private int mode;
    /** What is wound on it, from the core outwards: the kind and how many throws, by turns. */
    private final List<int[]> thread = new ArrayList<>();
    // ---- of this moment
    private int state, since, flies, kind, jerked;
    private boolean leash, still;
    /** The day on which something went off beside it: till the next one it leans, and does nothing. Or -1. */
    private long hurt = -1L;
    private double farther = 1.0;
    private double bound;
    private LivingEntity target;
    private Vec3d stake = Vec3d.ZERO;
    /** Whom whoever looks at it sees it at. */
    private int seenTarget = -1;
    public SpindleMotion motion;

    public SpindleEntity(BlockPos pos, BlockState state) {
        super(NightGuards.SPINDLE_ENTITY, pos, state);
    }

    // ---- what is kept
    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);
        if (nbt.containsUuid("Owner")) {
            this.owner = nbt.getUuid("Owner");
        }
        this.mode = MathHelper.clamp(nbt.getInt("Minds"), 0, 3);
        this.thread.clear();
        int[] t = nbt.getIntArray("Thread");
        for (int i = 0; i + 1 < t.length; i += 2) {
            if (t[i + 1] > 0) {
                this.thread.add(new int[]{t[i] == MOON ? MOON : DREAM, t[i + 1]});
            }
        }
        this.hurt = nbt.contains("Hurt") ? nbt.getLong("Hurt") : -1L;
        if (nbt.contains("State")) {
            int was = this.state;
            this.state = nbt.getInt("State");
            this.since = nbt.getInt("Since");
            this.flies = nbt.getInt("Flies");
            this.kind = nbt.getInt("Kind");
            this.leash = nbt.getBoolean("Leash");
            this.still = nbt.getBoolean("Still");
            this.seenTarget = nbt.contains("Target") ? nbt.getInt("Target") : -1;
            this.stake = new Vec3d(nbt.getDouble("StakeX"), nbt.getDouble("StakeY"), nbt.getDouble("StakeZ"));
            if (this.motion != null && was != this.state) {
                this.motion.turns(was, this.state);
            }
        }
    }

    @Override
    protected void writeNbt(NbtCompound nbt) {
        super.writeNbt(nbt);
        if (this.owner != null) {
            nbt.putUuid("Owner", this.owner);
        }
        this.writeWhatStays(nbt);
    }

    /** What goes with it when it is carried away. */
    private NbtCompound writeWhatStays(NbtCompound nbt) {
        if (this.hurt >= 0L) {
            nbt.putLong("Hurt", this.hurt);
        }
        if (this.mode != 0) {
            nbt.putInt("Minds", this.mode);
        }
        if (!this.thread.isEmpty()) {
            nbt.putIntArray("Thread", this.thread.stream().flatMapToInt(java.util.Arrays::stream).toArray());
        }
        return nbt;
    }

    /** What has been taken up has its thread with it, if it is the spindle of one whose guards keep what they have. Else what is on it comes off: as many balls of dream thread as are whole, and the rest is a tangle. */
    List<ItemStack> takenUp(List<ItemStack> all) {
        if (Grounds.keeps(this.world, this.owner)) {
            for (ItemStack s : all) {
                if (s.isOf(NightGuards.SPINDLE_ITEM)) {
                    BlockItem.setBlockEntityNbt(s, NightGuards.SPINDLE_ENTITY, this.writeWhatStays(new NbtCompound()));
                }
            }
            return all;
        }
        int balls = this.thread.stream().filter(t -> t[0] == DREAM).mapToInt(t -> t[1]).sum() / Math.max(1, PER_THREAD);
        if (balls <= 0 || all.isEmpty()) {
            return all;
        }
        List<ItemStack> with = new ArrayList<>(all);
        with.add(new ItemStack(ModItems.DREAM_THREAD, balls));
        return with;
    }

    /** Something has gone off beside it. It stands that, if it is the spindle of one whose guards mend by themselves; but it is good for nothing till the morning. */
    boolean harmed() {
        if (!(this.world instanceof ServerWorld w) || !Muster.won(w.getServer(), this.owner, Muster.Won.EATER)) {
            return false;
        }
        this.hurt = Grounds.morning(w);
        this.still = true;
        this.loose();
        this.go(RESTS);
        this.markDirty();
        return true;
    }

    public boolean hurt() {
        return this.hurt >= 0L;
    }

    /** How far it throws just now. */
    double reach() {
        return REACH * this.farther;
    }

    @Override
    public NbtCompound toInitialChunkDataNbt() {
        NbtCompound n = new NbtCompound();
        this.writeWhatStays(n);
        n.putInt("State", this.state);
        n.putInt("Since", this.since);
        n.putInt("Flies", this.flies);
        n.putInt("Kind", this.kind);
        n.putBoolean("Leash", this.leash);
        n.putBoolean("Still", this.still);
        if (this.target != null) {
            n.putInt("Target", this.target.getId());
        }
        n.putDouble("StakeX", this.stake.x);
        n.putDouble("StakeY", this.stake.y);
        n.putDouble("StakeZ", this.stake.z);
        return n;
    }

    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    private void tell() {
        if (this.world instanceof ServerWorld w) {
            w.getChunkManager().markForUpdate(this.pos);
        }
    }

    @Override
    public void markRemoved() {
        super.markRemoved();
        if (this.world != null && !this.world.isClient()) {
            this.loose();
        }
    }

    // ---- what it is told
    void belongs(PlayerEntity p) {
        this.owner = p.getUuid();
        this.markDirty();
        this.stands();
    }

    private void stands() {
        Grounds.stands(this.world, this.pos, this.owner, NightGuards.SPINDLE);
    }

    UUID owner() {
        return this.owner;
    }

    /** Whether it is only dreamt of. */
    boolean dreamt() {
        return this.world != null && Grounds.dreamt(this.world, this.owner);
    }

    public int mode() {
        return this.mode;
    }

    void turnBead(int by) {
        this.mode = Math.floorMod(this.mode + by, 4);
        if (this.state == WINDS) {
            this.loose();
            this.go(RESTS);
        }
        this.markDirty();
        this.tell();
    }

    // ---- the thread
    /** What is wound on it, from the core outwards. */
    public List<int[]> thread() {
        return this.thread;
    }

    /** For how many throws there is thread. */
    public int left() {
        int n = 0;
        for (int[] t : this.thread) {
            n += t[1];
        }
        return n;
    }

    /** Winds on as many pieces of this kind as there is room for, of so many; says how many. */
    int wind(int kind, int each, int pieces) {
        int n = Math.min(pieces, (CAPACITY - this.left()) / Math.max(1, each));
        if (n <= 0) {
            return 0;
        }
        if (!this.thread.isEmpty() && this.thread.get(this.thread.size() - 1)[0] == kind) {
            this.thread.get(this.thread.size() - 1)[1] += n * each;
        } else {
            this.thread.add(new int[]{kind, n * each});
        }
        this.markDirty();
        this.tell();
        return n;
    }

    /** Takes a throw's worth off the outside; gives what kind it was, or -1. */
    private int unwind() {
        if (this.thread.isEmpty()) {
            return -1;
        }
        if (this.dreamt()) {
            return this.thread.get(this.thread.size() - 1)[0];
        }
        int[] last = this.thread.get(this.thread.size() - 1);
        if (--last[1] <= 0) {
            this.thread.remove(this.thread.size() - 1);
        }
        this.markDirty();
        return last[0];
    }

    /** What a comparator reads: how much thread there is, and more than that while somebody is held. */
    int signal() {
        return this.hurt() ? 0 : this.state == HELD ? 15 : (int)Math.ceil(Math.min(1.0, this.left() / (double)Math.max(1, CAPACITY)) * 14.0);
    }

    // ---- whom it throws at
    /** Where the thread comes from. */
    static Vec3d eye(BlockPos pos) {
        return new Vec3d(pos.getX() + 0.5, pos.getY() + 0.97, pos.getZ() + 0.5);
    }

    /** Whether there is nothing between it and somebody. (It looks from a hair over its own head, or it would see nothing but itself.) */
    private boolean sees(ServerWorld world, LivingEntity e) {
        return Through.shown(e) && Through.clear(world, eye(this.pos).add(0.0, 0.08, 0.0), MoonflowerEntity.middle(e), e);
    }

    /** Whether a thread is round somebody, or on its way to them. */
    public static boolean caught(LivingEntity e) {
        return CAUGHT.containsKey(e);
    }

    /** Too great to be held: they are only made to miss a step. */
    static boolean great(LivingEntity e) {
        return e instanceof EnderDragonEntity || e instanceof WitherEntity || e instanceof WardenEntity || e.getMaxHealth() > 150.0F || e.getWidth() >= 1.9F || e.getWidth() * e.getWidth() * e.getHeight() > 8.0F;
    }

    private static boolean owned(LivingEntity e) {
        return e instanceof Tameable t && t.getOwnerUuid() != null || e instanceof MobEntity m && m.isLeashed() || e.getClass().getName().startsWith("com.windykindy49.dreamrift.guard.");
    }

    /** Whether somebody is among those it has been told to mind. */
    boolean minds(LivingEntity e) {
        if (!e.isAlive() || e.isSpectator() || e.hasVehicle() || e instanceof ArmorStandEntity || Slumber.sleeps(e) || owned(e)) {
            return false;
        }
        if (e instanceof UninvitedEntity u) {
            // he is minded in the dream he has come into, and by whatever is dreamt of there
            return this.dreamt() && u.getMode() == UninvitedEntity.WALKER && u.getState() != UninvitedEntity.FLEEING;
        }
        boolean stranger = e instanceof PlayerEntity && this.world instanceof ServerWorld w && Grounds.war(w) && Foes.stranger(e, this.owner);
        return switch (this.mode) {
            case MONSTERS -> Foes.monster(e);
            case BEASTS -> (e instanceof AnimalEntity || e instanceof WaterCreatureEntity) && !Foes.monster(e);
            case STRANGERS -> stranger;
            // (those who belong to dreams are not nobody's: they are left alone)
            default -> stranger || e instanceof MobEntity && (Foes.monster(e) || !Registries.ENTITY_TYPE.getId(e.getType()).getNamespace().equals(Dreamrift.ID));
        };
    }

    /** How fast somebody goes away from here, in blocks a tick; below nothing, they are coming. */
    private double leaves(LivingEntity e) {
        Vec3d off = this.off(e), went = new Vec3d(e.getX() - e.prevX, 0.0, e.getZ() - e.prevZ);
        if (e instanceof PlayerEntity && went.lengthSquared() < 1.0E-6) {
            went = e.getVelocity().multiply(1.0, 0.0, 1.0);
        }
        return went.dotProduct(off.normalize());
    }

    private Vec3d off(LivingEntity e) {
        Vec3d v = new Vec3d(e.getX() - this.pos.getX() - 0.5, 0.0, e.getZ() - this.pos.getZ() - 0.5);
        return v.lengthSquared() < 1.0E-4 ? new Vec3d(0.01, 0.0, 0.0) : v;
    }

    /** A herd is left alone as long as it stays about the spindle: only whoever strays is worth the thread. */
    private boolean strays(LivingEntity e) {
        double far = this.off(e).length();
        return far > this.reach() * 0.85 || far > this.reach() * 0.55 && this.leaves(e) > 0.02;
    }

    private boolean fits(ServerWorld world, LivingEntity e) {
        SpindleEntity by = CAUGHT.get(e);
        Long until = LET_BE.get(e);
        return (by == null || by == this || by.isRemoved()) && (until == null || until <= world.getTime()) && Mind.lets(e, Mind.Way.HELD) && this.minds(e) && (!(e instanceof AnimalEntity || e instanceof WaterCreatureEntity) || this.strays(e))
            && this.sees(world, e);
    }

    // ---- the tick
    static void tick(World world, BlockPos pos, BlockState state, SpindleEntity e) {
        if (world instanceof ServerWorld w) {
            e.tick(w);
        }
    }

    private void go(int state) {
        this.state = state;
        this.since = 0;
        this.tell();
        if (this.world != null) {
            this.world.updateComparators(this.pos, this.getCachedState().getBlock());
        }
    }

    private void loose() {
        if (this.target != null) {
            if (CAUGHT.remove(this.target, this) && this.state == HELD) {
                LET_BE.put(this.target, this.target.getWorld().getTime() + LETS_BE);
                this.target.removeStatusEffect(NightGuards.TIED);
                if (this.target instanceof Comer c && c.mind().way() == Mind.Way.HELD) {
                    c.mind().release();
                }
            }
            this.target = null;
        }
    }

    private void tick(ServerWorld world) {
        // while something great is about it lets go of whomever it holds, and stands still
        boolean hushed = Foes.hushed(world, Vec3d.ofCenter(this.pos));
        long now = world.getTime() + Grounds.turn(this.pos);
        this.since++;
        if (now % 20L == 0L) {
            this.farther = Grounds.sight(world, this.pos, this.owner);
            if (this.hurt() && Grounds.morning(world) != this.hurt) {
                this.hurt = -1L;
                this.markDirty();
                this.go(RESTS);
            }
        }
        if (now % 200L == 0L) {
            this.stands();
        }
        if (now % 4L == 0L || hushed && !this.still) {
            boolean quiet = hushed || this.hurt() || Grounds.alone(world, this.pos, this.owner) || world.isReceivingRedstonePower(this.pos) || Grounds.nightmare(world, this.pos);
            if (quiet != this.still) {
                this.still = quiet;
                if (quiet && (this.state == WINDS || this.state == THROWS || this.state == HELD)) {
                    boolean out = this.state != WINDS;
                    this.loose();
                    this.go(out ? REELING : RESTS);
                }
                this.tell();
            }
        }
        switch (this.state) {
            case RESTS -> {
                if (this.thread.isEmpty() && this.dreamt()) {
                    // one that is dreamt of never runs out
                    this.thread.add(new int[]{DREAM, CAPACITY});
                    this.tell();
                }
                if (!this.still && !this.thread.isEmpty() && now % 8L == 0L) {
                    LivingEntity e = Foes.first(world, eye(this.pos), this.reach(), x -> this.fits(world, x));
                    if (e != null) {
                        this.target = e;
                        CAUGHT.put(e, this);
                        this.go(WINDS);
                        world.playSound(null, this.pos, NightGuards.SPINDLE_WINDS, SoundCategory.BLOCKS, 0.9F, 0.96F + world.random.nextFloat() * 0.08F);
                    }
                }
            }
            case WINDS -> {
                if (!this.inReach(1.0)) {
                    this.loose();
                    this.go(RESTS);
                } else if (this.since >= WIND) {
                    this.kind = Math.max(0, this.unwind());
                    this.flies = Math.max(2, (int)Math.ceil(eye(this.pos).distanceTo(MoonflowerEntity.middle(this.target)) / FLIES));
                    this.go(THROWS);
                    world.playSound(null, this.pos, NightGuards.SPINDLE_THROWS, SoundCategory.BLOCKS, 1.0F, 0.95F + world.random.nextFloat() * 0.1F);
                    Through.goes(world, this.target, eye(this.pos), MoonflowerEntity.middle(this.target));
                }
            }
            case THROWS -> {
                if (this.since >= this.flies) {
                    this.arrives(world);
                }
            }
            case HELD -> this.hold(world);
            default -> {
                if (this.since >= REELS) {
                    this.go(RESTS);
                }
            }
        }
    }

    private boolean inReach(double times) {
        return this.target != null && this.target.isAlive() && this.target.getWorld() == this.world && !this.target.hasVehicle() && !Slumber.sleeps(this.target) && this.off(this.target).length() <= this.reach() * times + 1.5;
    }

    private void reel(ServerWorld world) {
        this.loose();
        this.go(REELING);
        world.playSound(null, this.pos, NightGuards.SPINDLE_REELS, SoundCategory.BLOCKS, 0.8F, 1.0F);
    }

    /** The needle is there. */
    private void arrives(ServerWorld world) {
        if (!this.inReach(1.0) || !this.sees(world, this.target)) {
            this.reel(world);
            return;
        }
        LivingEntity e = this.target;
        Vec3d off = this.off(e), out = off.normalize();
        if (great(e)) {
            // the thread slides off, but a step has been missed
            e.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 14, 3, true, false, false));
            e.setVelocity(e.getVelocity().multiply(0.2, 1.0, 0.2));
            e.velocityModified = true;
            world.playSound(null, e.getBlockPos(), NightGuards.SPINDLE_TAUT, SoundCategory.BLOCKS, 1.0F, 0.7F);
            this.reel(world);
            return;
        }
        if (e instanceof Comer c && !c.mind().hold(this.holds())) {
            // (it has slipped out of the noose: it was off the ground by then)
            world.playSound(null, e.getBlockPos(), NightGuards.SPINDLE_TAUT, SoundCategory.BLOCKS, 0.7F, 1.4F);
            this.reel(world);
            return;
        }
        double far = off.length();
        this.leash = e instanceof AnimalEntity || e instanceof WaterCreatureEntity || Foes.pressing(e) < 2 && this.leaves(e) > 0.09;
        this.bound = this.leash ? Math.max(KEEPS_OFF, far - 0.4) : Math.max(KEEPS_OFF, Math.min(this.reach(), far + TUG));
        this.stake = this.leash ? MoonflowerEntity.middle(e) : this.ground(world, e, out);
        this.jerked = 0;
        if (e instanceof UninvitedEntity u) {
            u.hold(TORN_IN);
        }
        this.go(HELD);
        this.tie(e);
        world.playSound(null, e.getBlockPos(), NightGuards.SPINDLE_CATCHES, SoundCategory.BLOCKS, 1.0F, 0.95F + world.random.nextFloat() * 0.1F);
        ServerPlayerEntity p = this.owner == null ? null : world.getServer().getPlayerManager().getPlayer(this.owner);
        if (p != null) {
            Sonnik.learn(p, "guard_spindle");
            Deeds.grant(p, "spindle_held");
        }
    }

    /** For how long it holds somebody with the thread that is out now, in ticks. */
    private int holds() {
        return this.kind == MOON ? MOON_HOLDS : HOLDS;
    }

    /** (What is round a creature of the game's own is only a thread, and it struggles; one that comes for something stands still for it, as long as that is in its nature: see {@link Mind}.) */
    private void tie(LivingEntity e) {
        e.addStatusEffect(new StatusEffectInstance(NightGuards.TIED, 14, 0, true, false, true));
    }

    /** One that has stood many a night in the quiet hour has thread enough for two: whoever is by the one it holds is wound in with them. */
    private void both(ServerWorld world, LivingEntity e) {
        LivingEntity other = Foes.first(world, MoonflowerEntity.middle(e), 3.0, x -> x != e && !great(x) && !(x instanceof PlayerEntity) && this.fits(world, x));
        if (other == null) {
            return;
        }
        this.tie(other);
        Vec3d a = MoonflowerEntity.middle(e), b = MoonflowerEntity.middle(other);
        for (int n = 0; n < 5; n++) {
            Vec3d at = a.lerp(b, (n + 0.5) / 5.0);
            world.spawnParticles(NightGuards.MOTE, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    /** Where the needle goes into the ground, a little way behind somebody. */
    private Vec3d ground(ServerWorld world, LivingEntity e, Vec3d out) {
        Vec3d mid = MoonflowerEntity.middle(e), behind = mid.add(out.multiply(1.2 + e.getWidth()));
        BlockHitResult wall = world.raycast(new RaycastContext(mid, behind, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, e));
        if (wall.getType() == HitResult.Type.BLOCK) {
            // (whoever stands in a wall, where that is possible, has the needle in the wall)
            return wall.getPos();
        }
        BlockHitResult floor = world.raycast(new RaycastContext(behind, behind.add(0.0, -5.0, 0.0), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, e));
        return floor.getType() == HitResult.Type.BLOCK ? floor.getPos() : e.getPos().add(out.multiply(1.2 + e.getWidth()));
    }

    private void hold(ServerWorld world) {
        LivingEntity e = this.target;
        if (e instanceof UninvitedEntity u && this.since >= TORN_IN && u.isAlive()) {
            // he has torn it; but he had not reckoned with it, and is less sure of himself now
            world.playSound(null, u.getBlockPos(), NightGuards.SPINDLE_TAUT, SoundCategory.BLOCKS, 1.2F, 1.5F);
            world.spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, u.getX(), u.getBodyY(0.55), u.getZ(), 14, 0.3, 0.2, 0.3, 0.04);
            u.frayed(FRAYS);
            this.reel(world);
            return;
        }
        if (!this.inReach(this.leash ? 1.2 : 1.8) || this.since >= this.holds() || e instanceof Comer c && c.mind().left() <= 0) {
            this.reel(world);
            return;
        }
        if (this.since % 5 == 0) {
            if (e instanceof PlayerEntity && !this.minds(e)) {
                // they have made friends, or here nobody may fight any more
                this.reel(world);
                return;
            }
            this.tie(e);
            if (com.windykindy49.dreamrift.quiet.Stripes.knows(world, this.pos)) {
                this.both(world, e);
            }
            if (this.since % 20 == 0 && com.windykindy49.dreamrift.quiet.Stripes.grimly(world, this.pos) && (!(e instanceof Comer c) || c.feels(Comer.Blow.IRON)) && !(e instanceof PlayerEntity) && !(e instanceof AnimalEntity)) {
                // (it is drawn so tight that it cuts)
                e.damage(NightGuards.bySeed(world), 1.0F);
            }
        }
        Vec3d off = this.off(e), out = off.normalize();
        double far = off.length(), over;
        if (this.leash) {
            // what has been let in is not given back; and it is drawn in a little all the while
            this.bound = Math.max(KEEPS_OFF, Math.min(this.bound, far) - 0.015);
            over = far - this.bound;
            out = out.multiply(-1.0);
        } else {
            this.bound = Math.min(this.reach(), Math.max(this.bound, far));
            over = this.bound - far;
            if (this.since % 4 == 0 && (e.getPos().distanceTo(this.stake) > 3.4 + e.getWidth() || this.off(e).length() > new Vec3d(this.stake.x - this.pos.getX() - 0.5, 0.0, this.stake.z - this.pos.getZ() - 0.5).length() + 0.4)) {
                this.stake = this.ground(world, e, out);
                this.tell();
            }
        }
        if (over <= 0.03) {
            return;
        }
        Vec3d v = e.getVelocity();
        double against = v.x * out.x + v.z * out.z, by = Math.min(PULL, over);
        if (e instanceof PlayerEntity) {
            // one's own legs are one's own business: a pull, and not a hand
            if (over > 0.12) {
                double k = Math.min(0.42, 0.10 + over * 0.45) - against;
                if (k > 0.0) {
                    e.setVelocity(v.x + out.x * k, v.y, v.z + out.z * k);
                    e.velocityModified = true;
                }
            }
        } else {
            if (against < 0.0) {
                e.setVelocity(v.x - out.x * against, v.y, v.z - out.z * against);
            }
            e.move(MovementType.SELF, out.multiply(by));
        }
        if (over > 0.06 && this.since - this.jerked >= 9) {
            this.jerked = this.since;
            world.addSyncedBlockEvent(this.pos, this.getCachedState().getBlock(), TAUT, (int)Math.min(15.0, over * 40.0));
            world.playSound(null, e.getBlockPos(), NightGuards.SPINDLE_TAUT, SoundCategory.BLOCKS, 0.5F, 0.92F + world.random.nextFloat() * 0.16F);
        }
    }

    // ---- for those who look, and for checks
    public int state() {
        return this.state;
    }

    public int since() {
        return this.since;
    }

    public int flies() {
        return this.flies;
    }

    public int kind() {
        return this.kind;
    }

    public boolean leash() {
        return this.leash;
    }

    /** Whether it has been told to keep still. */
    public boolean still() {
        return this.still;
    }

    public Vec3d stake() {
        return this.stake;
    }

    /** How near, or, on a leash, how far, whoever is held may be. */
    double bound() {
        return this.bound;
    }

    LivingEntity target() {
        return this.target;
    }

    /** Whom it is at, as whoever looks at it sees it. */
    public Entity at(World world) {
        return this.seenTarget < 0 ? null : world.getEntityById(this.seenTarget);
    }

    @Override
    public boolean onSyncedBlockEvent(int type, int data) {
        if (type == TAUT && this.world != null && this.world.isClient() && this.motion != null) {
            this.motion.jerk(0.35F + data / 15.0F * 0.65F);
        }
        return type == TAUT;
    }

    static void seen(World world, BlockPos pos, BlockState state, SpindleEntity e) {
        e.since++;
        if (e.motion == null) {
            e.motion = new SpindleMotion(SpindleMotion.turn(state.get(Spindle.FACING).getOffsetX(), state.get(Spindle.FACING).getOffsetZ()));
        }
        e.motion.tick(world, pos, e);
    }

    /** The one that holds somebody, if any does. */
    static SpindleEntity holder(LivingEntity e) {
        SpindleEntity by = CAUGHT.get(e);
        return by == null || by.state != HELD ? null : by;
    }
}
