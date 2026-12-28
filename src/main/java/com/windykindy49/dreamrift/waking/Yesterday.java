package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.DreamerState;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The third of them: yesterday. The house is as it was then, and through it goes the one who was there: oneself, doing over what one did. The doors
 * do not open to anybody else, for yesterday it was not I who opened them. When the figure goes out by the door the way is open for a while: one goes
 * after it and is awake. But whoever is seen by it has never been there yesterday, and the morning begins anew.
 */
public final class Yesterday extends Scene {
    /** How far it sees, and how wide: the cosine of half its sight. */
    static double SIGHT = 14.0;
    static final double WIDE = Math.cos(Math.toRadians(52.0));
    /** For how long one must be before its eyes until it has seen one, at arm's length in plain sight, in ticks; from this much on it stops and turns its head. */
    static float SEEN = 26.0F;
    private static final float WARY = 10.0F;
    /** How long it stands before it begins; how long nobody can be seen after the morning has begun; how long the door stands open after it. */
    static int STANDS = 46, GRACE = 90, OPEN = 180;
    /** The longest piece of a day it goes through, in pictures of the log, and the shortest worth it. */
    static final int LONGEST = 460, SHORTEST = 60;
    /** How fast it walks where it goes by itself. */
    static final double PACE = 0.2;
    /** Nearer than this to where one has got up it does not begin. */
    static final double CLEAR = 2.0;

    private Track track;
    private Passage door;
    /** The tick of the track at which it stands in the door. */
    private int through;
    /** The tick at which it is first seen: see {@link #start}. */
    private int from;
    private WakingDoubleEntity he;
    private int at, waits, marvels, marvelled, caughtFor, passedAt, innerAt, begunAt, rounds;
    private float glance;
    private boolean passed, done, told, knowsPets, shut;
    private Vec3d turnsTo;
    /** Whether what it does is what was really done. For checks and for the book. */
    boolean remembered;

    @Override
    void bake(Morning m) {
        Random r = m.random;
        DayLog log = m.day;
        int[] piece = log == null || !log.bed.equals(m.shot.bed) ? null : log.piece(m.home, LONGEST, SHORTEST);
        if (piece != null) {
            if (log.undo(m.shot, piece[0]) > 0) {
                m.home = Home.read(m.shot);
            }
            this.remembered = this.ends(m, log.track(piece), r);
        }
        if (!this.remembered) {
            this.ends(m, made(m.home, log, r), r);
        }
        // if somebody has left a way out open for the night, yesterday it was shut
        for (BlockPos at : this.doors(m)) {
            BlockState st = m.home.at(at);
            if (st.contains(net.minecraft.state.property.Properties.OPEN) && st.get(net.minecraft.state.property.Properties.OPEN)) {
                m.shot.put(at, st.with(net.minecraft.state.property.Properties.OPEN, false));
            }
        }
    }

    /** There has to be a way out of this home that anybody could go by. */
    @Override
    boolean shows() {
        return this.track != null;
    }

    /** Every block of every door that leads outside, as they stand at home. */
    private List<BlockPos> doors(Morning m) {
        List<BlockPos> out = new ArrayList<>();
        for (Home.Door d : m.home.doors) {
            if (d.outer()) {
                out.add(d.at());
                out.add(d.at().up());
            }
        }
        if (this.door != null && !out.contains(this.door.at())) {
            out.add(this.door.at());
            out.add(this.door.at().up());
        }
        return out;
    }

    /** Nor does anybody else open them: what a neighbour has opened falls to again, till it is his turn. */
    private void shut(Morning m, ServerWorld world) {
        for (BlockPos at : this.doors(m)) {
            boolean his = this.at >= this.through - 12 && (at.equals(this.door.at()) || at.equals(this.door.at().up()));
            BlockPos there = m.shot.dreamt(at);
            if (!his && Way.leaf(world.getBlockState(there)) && Doings.isOpen(world, there)) {
                Doings.leaf(world, there, false);
            }
        }
    }

    /** From where these doings end it goes to the way out, and out. False if there is no way from there. */
    private boolean ends(Morning m, Track t, Random r) {
        Home h = m.home;
        BlockPos from = t == null || t.ticks() == 0 ? null : Way.near(h, t.last(), 2);
        Passage p = from == null ? null : Passage.find(h, from, r);
        if (p == null) {
            return false;
        }
        List<BlockPos> to = Way.find(h, from, p.inner(), true, 6000);
        if (to.isEmpty()) {
            return false;
        }
        walks(h, t, to, PACE);
        Vec3d mid = Vec3d.ofBottomCenter(p.at()).add(0.0, 1.0, 0.0);
        t.stay(9, mid);
        if (p.leaf()) {
            t.act(t.ticks() - 3, new Track.Act(Track.Kind.LEAF, p.at(), h.at(p.at()).with(net.minecraft.state.property.Properties.OPEN, true), net.minecraft.item.ItemStack.EMPTY));
        }
        List<BlockPos> out = Way.find(h, p.outer(), q -> q.getManhattanDistance(p.outer()) >= 9, q -> !h.room(q) && p.depth(Vec3d.ofBottomCenter(q)) > 0.0, false, 3000);
        List<BlockPos> rest = new ArrayList<>(List.of(p.inner(), p.at(), p.outer()));
        if (out.size() > 1) {
            rest.addAll(out.subList(1, out.size()));
        } else if (h.stands(p.outer().offset(p.out()))) {
            rest.add(p.outer().offset(p.out()));
        }
        int start = t.ticks();
        t.go(h, rest, PACE);
        this.through = start;
        for (int i = start; i < t.ticks(); i++) {
            if (p.depth(t.pos.get(i)) > 0.2) {
                this.through = i;
                break;
            }
        }
        this.track = t;
        this.door = p;
        return true;
    }

    /** Goes there, and opens the doors within that are on the way, each once. */
    private static void walks(Home h, Track t, List<BlockPos> way, double pace) {
        java.util.Set<BlockPos> opened = new java.util.HashSet<>();
        t.acts.values().forEach(l -> l.stream().filter(a -> a.kind() == Track.Kind.LEAF).forEach(a -> opened.add(a.at())));
        int begun = t.ticks();
        t.go(h, way, pace);
        for (int i = begun; i < t.ticks(); i++) {
            BlockPos q = BlockPos.ofFloored(t.pos.get(Math.min(t.ticks() - 1, i + 7)));
            if (Way.leaf(h.at(q)) && opened.add(q)) {
                t.act(i, new Track.Act(Track.Kind.LEAF, q, h.at(q).with(net.minecraft.state.property.Properties.OPEN, true), net.minecraft.item.ItemStack.EMPTY));
            }
        }
    }

    /** Where the log says nothing, it does what one does: goes to the chests one goes to, stands by the furnace, looks out of a window. */
    private static Track made(Home h, DayLog log, Random r) {
        List<BlockPos> floor = h.housed() ? h.floor : h.open;
        BlockPos bed = Way.bedside(h, 3);
        if (bed == null) {
            bed = floor.isEmpty() ? null : floor.get(0);
        }
        if (bed == null) {
            return null;
        }
        Map<BlockPos, Integer> far = Way.reach(h, bed, q -> !h.housed() || h.room(q) || Way.leaf(h.at(q)), true, h.housed() ? 40 : 9);
        BlockPos start = bed;
        for (BlockPos p : far.keySet()) {
            if (h.stands(p) && Math.min(16, far.get(p)) + r.nextInt(3) > Math.min(16, far.get(start))) {
                start = p;
            }
        }
        List<BlockPos> goals = new ArrayList<>();
        if (log != null) {
            goals.addAll(log.chests());
        }
        List<BlockPos> any = new ArrayList<>(h.furniture);
        any.addAll(h.windows.keySet());
        java.util.Collections.shuffle(any, r);
        // (whatever else there is to do, it looks into a chest, and that before long)
        any.stream().filter(p -> h.at(p).getBlock() instanceof ChestBlock || h.at(p).getBlock() instanceof BarrelBlock).findFirst().ifPresent(p -> {
            any.remove(p);
            any.add(Math.min(any.size(), r.nextInt(3)), p);
        });
        for (BlockPos p : any) {
            BlockState st = h.at(p);
            if (!goals.contains(p) && (st.getBlock() instanceof ChestBlock || st.getBlock() instanceof BarrelBlock || st.getBlock() instanceof AbstractFurnaceBlock || st.getBlock() instanceof CraftingTableBlock || st.isOf(Blocks.BOOKSHELF) || h.windows.containsKey(p))) {
                goals.add(p);
            }
        }
        Track t = new Track();
        t.add(Way.stand(h, start), r.nextFloat() * 360.0F, 4.0F, 0);
        t.stay(20, null);
        BlockPos here = start;
        int stops = 0;
        java.util.Set<net.minecraft.block.Block> had = new java.util.HashSet<>();
        for (BlockPos goal : goals) {
            BlockState st = h.at(goal);
            if (stops >= 5 || t.ticks() > 900) {
                break;
            }
            if (!had.add(h.windows.containsKey(goal) ? Blocks.GLASS : st.getBlock())) {
                continue;
            }
            List<BlockPos> way = Way.find(h, here, q -> h.stands(q) && Math.abs(q.getX() - goal.getX()) + Math.abs(q.getZ() - goal.getZ()) == 1 && Math.abs(q.getY() - goal.getY()) <= 1, q -> !h.housed() || h.room(q) || Way.leaf(h.at(q)), true, 4000);
            if (way.isEmpty()) {
                continue;
            }
            stops++;
            walks(h, t, way, PACE * 0.9);
            t.stay(10, Vec3d.ofCenter(goal));
            if (st.getBlock() instanceof ChestBlock || st.getBlock() instanceof BarrelBlock) {
                t.act(t.ticks() - 1, Track.Kind.OPEN, goal);
                t.stay(34 + r.nextInt(20), Vec3d.ofCenter(goal));
                t.act(t.ticks() - 1, Track.Kind.SHUT, goal);
            } else {
                t.act(t.ticks() - 1, Track.Kind.TOUCH, goal);
                t.stay(30 + r.nextInt(30), Vec3d.ofCenter(goal));
            }
            t.stay(8, null);
            here = way.get(way.size() - 1);
        }
        for (int k = 0; k < 4 && stops == 0; k++) {
            // nothing to do there at all: it goes to and fro
            List<BlockPos> spots = far.keySet().stream().filter(h::stands).toList();
            BlockPos to = spots.isEmpty() ? here : spots.get(r.nextInt(spots.size()));
            List<BlockPos> way = Way.find(h, here, to, true, 4000);
            if (way.size() > 1) {
                walks(h, t, way, PACE * 0.9);
                t.stay(24 + r.nextInt(20), Vec3d.ofCenter(h.bed));
                here = to;
            }
        }
        return t;
    }

    @Override
    NbtCompound told(Morning m) {
        NbtCompound n = new NbtCompound();
        if (this.door != null && !this.passed) {
            n.put("held", new NbtLongArray(this.doors(m).stream().map(at -> m.shot.dreamt(at).asLong()).toList()));
        }
        return n;
    }

    /** Whether this door is held shut by yesterday. */
    @Override
    boolean holds(Morning m, BlockPos at) {
        return !this.passed && NbtLongs.has(this.told(m).getLongArray("held"), at.asLong());
    }

    @Override
    void begin(Morning m, ServerPlayerEntity p) {
        if (this.track == null) {
            // there is no way out of this home that anybody could go by: nothing to be seen here but that nobody is
            return;
        }
        if (this.he != null) {
            this.he.discard();
        }
        this.at = -STANDS;
        this.waits = this.marvels = this.caughtFor = this.passedAt = 0;
        this.innerAt = -1000;
        this.marvelled = 0;
        this.begunAt = m.ticks;
        this.glance = 0.0F;
        this.passed = this.done = this.told = this.shut = false;
        this.turnsTo = null;
        this.rounds++;
        this.knowsPets = WakingData.has(DreamerState.of(p), "deeds", "pet") || p.getAdvancementTracker() != null && tamed(p);
        ServerWorld world = p.getServerWorld();
        this.he = WakingDoubleEntity.of(p, world, new WakingDoubleEntity.Mind() {
            @Override
            public void tick(WakingDoubleEntity self, ServerWorld w) {
            }

            @Override
            public boolean strikes(WakingDoubleEntity self, DamageSource source, float amount) {
                // it feels nothing; but whoever strikes it is seen
                Yesterday.this.glance = SEEN;
                return false;
            }
        });
        this.from = this.start(p.getPos().add(-m.shot.shift, 0.0, 0.0));
        this.place(m, this.from);
        for (int i = 0; i <= this.from; i++) {
            for (Track.Act a : this.track.acts.getOrDefault(i, List.of())) {
                this.done(m, world, a);
            }
        }
        world.spawnEntity(this.he);
        WakingNet.scene(p, this.told(m));
    }

    /**
     * The first moment of its day at which it does not stand in one's way. Most days begin where one gets up, and there one stands now: it would be upon one
     * before one has looked about, and the morning would begin anew for ever. If it never goes far from there, it begins where it is furthest.
     */
    private int start(Vec3d one) {
        int best = 0;
        double most = -1.0;
        for (int i = 0; i <= this.through - 80 && most < CLEAR * CLEAR; i++) {
            double far = this.track.pos.get(i).squaredDistanceTo(one);
            if (far > most) {
                most = far;
                best = i;
            }
        }
        return best;
    }

    /** What it did before it is first seen is done: it holds what it held by then, and what it opened, built and broke is so. Nobody has heard it. */
    private void done(Morning m, ServerWorld world, Track.Act a) {
        BlockPos at = a.at().add(m.shot.shift, 0, 0);
        BlockState st = world.getBlockState(at);
        switch (a.kind()) {
            case HOLD, HOLD_OTHER -> Doings.act(world, m.shot.shift, a, this.he);
            case LEAF -> {
                if (st.contains(net.minecraft.state.property.Properties.OPEN) && a.state().contains(net.minecraft.state.property.Properties.OPEN)) {
                    world.setBlockState(at, st.with(net.minecraft.state.property.Properties.OPEN, a.state().get(net.minecraft.state.property.Properties.OPEN)), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.REDRAW_ON_MAIN_THREAD);
                }
            }
            case PLACE -> {
                if (st.isReplaceable() && !a.state().isAir()) {
                    world.setBlockState(at, a.state());
                }
            }
            case BREAK -> {
                if (!st.isAir() && !st.hasBlockEntity()) {
                    world.setBlockState(at, Blocks.AIR.getDefaultState());
                }
            }
            default -> {
            }
        }
    }

    static boolean tamed(ServerPlayerEntity p) {
        var a = p.getServer().getAdvancementLoader().get(new net.minecraft.util.Identifier("husbandry/tame_an_animal"));
        return a != null && p.getAdvancementTracker().getProgress(a).isDone();
    }

    private Vec3d place(Morning m, int tick) {
        Vec3d pos = this.track.pos.get(tick).add(m.shot.shift, 0.0, 0.0);
        this.he.at(pos, this.track.yaw(tick), this.track.pitch(tick));
        int how = this.track.how.get(tick);
        this.he.crouch((how & Track.SNEAKS) != 0);
        this.he.setSprinting((how & Track.RUNS) != 0);
        return pos;
    }

    @Override
    void tick(Morning m, ServerPlayerEntity p) {
        if (this.track == null || this.done) {
            return;
        }
        if (this.he == null || this.he.isRemoved()) {
            if (this.passed) {
                this.follow(m, p);
            }
            return;
        }
        boolean open = m.open(p) >= 0;
        if (!open) {
            // it begins its day before one's eyes, and not while they are on their way there
            this.begunAt = m.ticks;
        }
        ServerWorld world = p.getServerWorld();
        if (!this.passed && m.ticks % 3 == 0) {
            this.shut(m, world);
        } else if (this.passed && !this.shut && this.door.leaf()) {
            // and what it has opened stands open till it falls to by itself, though a neighbour should shut it behind him
            Doings.leaf(world, m.shot.dreamt(this.door.at()), true);
        }
        if (this.caughtFor > 0) {
            // it looks one in the face; and then it is morning
            this.he.face(p.getEyePos(), 24.0F);
            if (--this.caughtFor == 0) {
                m.again(p);
                this.caughtFor = -1;
            }
            return;
        }
        if (this.caughtFor < 0) {
            return;
        }
        this.watch(m, p, world);
        if (this.glance >= SEEN) {
            this.caughtFor = 16;
            world.playSound(null, this.he.getX(), this.he.getEyeY(), this.he.getZ(), WakingThings.SEEN, SoundCategory.PLAYERS, 1.0F, 1.0F);
            return;
        }
        if (this.glance > WARY) {
            // half a second late, as always, it turns its head
            this.he.face(p.getEyePos(), 7.0F);
            if (!this.told) {
                this.told = true;
                world.playSound(null, this.he.getX(), this.he.getEyeY(), this.he.getZ(), WakingThings.WARY, SoundCategory.PLAYERS, 0.9F, 1.0F);
            }
            this.waits = Math.max(this.waits, 8);
        } else if (this.glance <= 0.0F) {
            this.told = false;
        }
        if (this.waits > 0) {
            this.waits--;
            if (this.turnsTo != null && this.glance <= WARY) {
                this.he.face(this.turnsTo, 16.0F);
            }
            return;
        }
        this.turnsTo = null;
        if (this.marvels > 0) {
            this.marvel(world);
            return;
        }
        if (this.at < 0) {
            if (open && ++this.at == 0) {
                this.at = this.from;
            }
            return;
        }
        if (this.at >= this.track.ticks()) {
            // gone round the corner, and there is nobody there
            this.he.apart();
            return;
        }
        int now = this.at++;
        Vec3d before = this.he.getPos(), pos = this.place(m, now);
        int how = this.track.how.get(now);
        if ((how & Track.SWINGS) != 0 && !this.he.handSwinging) {
            this.he.swing();
        }
        if ((how & Track.USES) != 0 != this.he.isUsingItem()) {
            if (this.he.isUsingItem()) {
                this.he.clearActiveItem();
            } else if (!this.he.getMainHandStack().isEmpty() && this.he.getMainHandStack().getMaxUseTime() > 0) {
                this.he.setCurrentHand(net.minecraft.util.Hand.MAIN_HAND);
            }
        }
        if (now > this.from) {
            for (Track.Act a : this.track.acts.getOrDefault(now, List.of())) {
                Doings.act(world, m.shot.shift, a, this.he);
            }
        }
        // its steps are heard, and by them one knows where it is
        this.stride += pos.subtract(before).horizontalLength();
        if (this.stride > 1.75) {
            this.stride = 0.0;
            if ((how & (Track.SNEAKS | Track.AIR)) == 0) {
                this.he.step(pos, 0.42F);
            }
        }
        if (now == this.through) {
            this.passed = true;
            this.passedAt = m.ticks;
            WakingNet.scene(p, this.told(m));
        }
        if (now % 10 == 0 && this.marvelled < 2 && !this.passed && now < this.through - 30) {
            for (TameableEntity pet : world.getEntitiesByClass(TameableEntity.class, this.he.getBoundingBox().expand(2.6, 1.0, 2.6), LivingEntity::isAlive)) {
                this.marvelled = this.marvelled == 0 ? 1 : 2;
                this.marvels = this.knowsPets ? 34 : 86;
                this.pet = pet;
                break;
            }
        }
        this.follow(m, p);
    }

    private double stride;
    private TameableEntity pet;

    /** By the cat: it strokes it, if that is what one does; if one has never done it, it stands there and does not know what a cat is for. */
    private void marvel(ServerWorld world) {
        this.marvels--;
        if (this.pet == null || !this.pet.isAlive()) {
            this.marvels = 0;
            return;
        }
        Vec3d at = this.pet.getPos().add(0.0, this.pet.getHeight() * 0.6, 0.0);
        if (this.knowsPets) {
            this.he.face(at, 15.0F);
            if (this.marvels == 16) {
                this.he.swing();
                Doings.answer(world, Track.Kind.PET, this.pet);
            }
            return;
        }
        // from one side, and from the other
        double lean = Math.sin(this.marvels * 0.15) * 0.8;
        Vec3d to = at.subtract(this.he.getEyePos()), side = new Vec3d(-to.z, 0.0, to.x).normalize();
        this.he.face(at.add(side.multiply(lean)), 6.0F);
        if (this.marvels == 40) {
            this.pet.getLookControl().lookAt(this.he, 30.0F, 30.0F);
            world.playSound(null, this.pet.getX(), this.pet.getY(), this.pet.getZ(), this.pet instanceof net.minecraft.entity.passive.CatEntity ? net.minecraft.sound.SoundEvents.ENTITY_CAT_STRAY_AMBIENT : net.minecraft.sound.SoundEvents.ENTITY_WOLF_WHINE, SoundCategory.NEUTRAL, 0.7F, 1.0F);
        }
    }

    /** What it has seen and heard of one by now. */
    private void watch(Morning m, ServerPlayerEntity p, ServerWorld world) {
        Vec3d eye = this.he.getEyePos(), to = p.getEyePos().subtract(eye);
        double far = to.length();
        boolean free = m.ticks - this.begunAt < GRACE || p.isSpectator() || this.passed;
        if (far < 0.95 && !free) {
            // nobody else was in its way yesterday
            this.glance = SEEN;
            return;
        }
        boolean sees = !free && far < SIGHT && this.he.getRotationVec(1.0F).dotProduct(to.multiply(1.0 / far)) > WIDE && (clear(world, eye, p.getEyePos(), p) || clear(world, eye, p.getPos().add(0.0, 0.7, 0.0), p));
        if (sees) {
            float by = (float)(1.55 - far / SIGHT);
            by *= p.isSneaking() ? 0.5F : 1.0F;
            by *= m.still > 4 ? 0.7F : p.isSprinting() ? 1.6F : 1.0F;
            this.glance = Math.min(SEEN, this.glance + by);
        } else {
            this.glance = Math.max(0.0F, this.glance - 0.45F);
        }
        // whoever runs close by is heard
        if (!free && this.waits == 0 && far < 6.0 && p.isSprinting() && !p.isSneaking() && p.isOnGround() && m.still == 0 && m.ticks % 5 == 0) {
            this.turnsTo = p.getEyePos();
            this.waits = 30;
        }
    }

    static boolean clear(ServerWorld world, Vec3d from, Vec3d to, ServerPlayerEntity p) {
        return Noticing.far(world, from, to, false) >= from.distanceTo(to) - 0.01;
    }

    /** Whether one has gone out after it; and, if the door has stood open long enough, it falls to. */
    private void follow(Morning m, ServerPlayerEntity p) {
        Vec3d here = p.getPos().add(-m.shot.shift, 0.0, 0.0);
        double depth = this.door.depth(here), aside = this.door.aside(here), up = here.y - this.door.at().getY();
        boolean by = aside < 1.3 && up > -1.2 && up < 1.8;
        if (by && depth < 0.0 && depth > -3.0) {
            this.innerAt = m.ticks;
        }
        if (this.passed && by && depth > 0.35 && depth < 3.0 && m.ticks - this.innerAt < 60) {
            this.done = true;
            m.later(6, m::seenThrough);
            return;
        }
        if (this.passed && !this.shut && m.ticks >= this.passedAt + OPEN) {
            this.shut = true;
            if (this.door.leaf()) {
                Doings.leaf(p.getServerWorld(), m.shot.dreamt(this.door.at()), false);
            }
            m.later(30, q -> {
                if (!this.done) {
                    m.again(q);
                }
            });
        }
    }

    /** For checks. */
    WakingDoubleEntity he() {
        return this.he;
    }

    Track track() {
        return this.track;
    }

    Passage door() {
        return this.door;
    }

    boolean passed() {
        return this.passed;
    }

    /** For checks: at which moment of its day it is first seen. */
    int from() {
        return this.from;
    }

    int rounds() {
        return this.rounds;
    }

    float glance() {
        return this.glance;
    }

    /** For checks: it goes on from there, and nothing keeps it. */
    void skip(int to) {
        this.at = MathHelper.clamp(to, 0, this.track.ticks() - 1);
        this.marvels = this.waits = 0;
        this.marvelled = 2;
    }

    int through() {
        return this.through;
    }

    @Override
    void end(Morning m) {
        if (this.he != null) {
            this.he.discard();
        }
    }
}
