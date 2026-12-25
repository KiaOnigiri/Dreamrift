package com.windykindy49.dreamrift.waking;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.ChestType;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.world.chunk.Chunk;

/**
 * The fifth of them: nobody. The rooster breaks off, and there is nothing there: bare canvas to the end of sight, and nobody on it. Only where one looks the threads are drawn, and
 * a moment later there stands what stood there at home; and where one no longer looks they are drawn out again. What of the house one has looked at long enough stays. So one looks
 * the house through, wall by wall, and at the end of it the bed: whoever has looked at that to the end is awake.
 *
 * But one is not to blink. Now and then somebody is heard behind one's back, and comes nearer. Whoever goes on looking at what they were looking at keeps all of it at once. Whoever
 * turns round finds one's own face there, and has to shut one's eyes; and when they open, much of what was there is gone.
 */
public final class Nobody extends Scene implements HomeShot.Ground {
    /** For how long one must look at a spot of the house for it to stay, in ticks, with the middle of one's eye; with the corner of it, twice as long. */
    static int KEEP = 30;
    /** What part of the house must have stayed before the bed can be looked at. */
    static float ENOUGH = 0.68F;
    /** How far one sees anything into being, in blocks. */
    static final double REACH = 28.0;
    /** How wide: with the corner of the eye, with the middle of it, and while somebody is behind one's back; in degrees off the line of sight. */
    static final double WIDE = 42.0, CLEAR = 19.0, NARROW = 21.0;
    /** How far one may look aside while a noise lasts, in degrees; how long it lasts, and how long one has at its beginning to look where one will, in ticks. */
    static final double ASIDE = 46.0;
    static final int LONG = 66, HEED = 12;
    /** So much of the house has to be looked at, the nearest to the bed first; no farther from it than this. */
    private static final int MOST = 340, ABOUT = 9;
    /** So many looks are cast in a tick; so many blocks change in one. */
    private static final int RAYS = 28, CHANGES = 90;
    private static final int LOOKS_AT_BED = 52;
    /** What a tick of looking counts for with the corner of the eye. */
    private static final float CORNER = 0.45F;

    /** For so long nothing is drawn, wherever one looks: one's eyes are only just open, the last of the dream hangs before them yet, and what there is behind it is nothing. */
    static int OPENS = 72;

    enum Noise { STEPS, DOOR, LID, BEAST, LAST }

    /** One spot that is being looked at, or was a moment ago. */
    private static final class Spot {
        final BlockPos at;
        final BlockState st;
        final boolean full;
        /** What it counts for when it stays; nought if it is not of the house. */
        final int worth;
        /** 0 there is nothing, 1 the threads are drawn, 2 there it is. */
        int is;
        /** When one's eye last came upon it; when it was last in sight; since when it is in sight; when it changed; how long it takes to come, and how long it stays when nobody looks. */
        int met = -1000, seen = -1000, since, changed = -1000, comes, goes, near = -1000;
        float held;
        boolean kept;

        Spot(BlockPos at, BlockState st, boolean full, int worth, java.util.Random r) {
            this.at = at;
            this.st = st;
            this.full = full;
            this.worth = worth;
            this.comes = (full ? 5 : 3) + r.nextInt(7);
            this.goes = 26 + r.nextInt(34);
        }
    }

    /** One who looks: from where, which way, and how wide. */
    private record Eye(ServerPlayerEntity who, Vec3d from, Vec3d way, double wide, double clear) {
    }

    private HomeShot shot;
    private Home home;
    private BlockState headIs, footIs;
    private BlockPos foot;
    private final Long2ObjectOpenHashMap<Spot> spots = new Long2ObjectOpenHashMap<>();
    /** What was looked up at home already: the same few hundred spots are asked for in every tick. */
    private final Long2ObjectOpenHashMap<BlockState> known = new Long2ObjectOpenHashMap<>();
    private final Set<Long> house = new HashSet<>();
    private final ArrayList<Spot> kept = new ArrayList<>();
    /** What hangs or stands by which block. */
    private final Map<Long, List<UUID>> by = new HashMap<>();
    private final Map<UUID, NbtCompound> things = new HashMap<>();
    private int all, got, rung, drawn, gone, quiet = 170, heard, blinks, held, lookedAtBed, over;
    private Vec3d drawnAt = Vec3d.ZERO, goneAt = Vec3d.ZERO;
    private Noise noise;
    private int since;
    private Vec3d anchor;
    private boolean shut, last;
    private WakingDoubleEntity he;

    // ------------------------------------------------------------------------------------------------ the canvas

    private static final Map<BlockState, BlockState> BARE = new ConcurrentHashMap<>();

    /** Whether there is canvas in the place of this block when nobody looks: whatever fills its spot, or nearly, and can be stood upon. Of the rest there is nothing. */
    static boolean full(BlockState st) {
        return bare(st).isOf(WakingThings.BLANK);
    }

    private static BlockState bare(BlockState st) {
        return BARE.computeIfAbsent(st, k -> {
            if (k.isAir()) {
                return Blocks.AIR.getDefaultState();
            }
            if (!k.getFluidState().isEmpty()) {
                return k.getFluidState().isStill() ? WakingThings.BLANK.getDefaultState() : Blocks.AIR.getDefaultState();
            }
            VoxelShape s = k.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN);
            if (s.isEmpty()) {
                return Blocks.AIR.getDefaultState();
            }
            Box b = s.getBoundingBox();
            // (a path is a hair lower than the meadow about it, and is ground all the same; a chest is not)
            return b.minX <= 0.001 && b.minZ <= 0.001 && b.maxX >= 0.999 && b.maxZ >= 0.999 && b.minY <= 0.001 && b.maxY >= 0.84 && s.getBoundingBoxes().size() == 1
                ? WakingThings.BLANK.getDefaultState() : Blocks.AIR.getDefaultState();
        });
    }

    @Override
    public void lay(HomeShot of, Chunk chunk, ChunkPos home) {
        of.otherwise(chunk, home, Nobody::bare);
    }

    @Override
    void bake(Morning m) {
        this.shot = m.shot;
        this.home = m.home;
        BlockPos bed = this.shot.bed;
        this.foot = bed.offset(this.home.bedFacing.getOpposite());
        this.headIs = this.shot.was(bed);
        this.footIs = this.shot.was(this.foot);
        BlockState blank = WakingThings.BLANK_BED.getDefaultState().with(WakingBlankBlock.Bed.FACING, this.home.bedFacing);
        this.shot.put(bed, blank.with(WakingBlankBlock.Bed.PART, BedPart.HEAD));
        this.shot.put(this.foot, blank.with(WakingBlankBlock.Bed.PART, BedPart.FOOT));
        this.house();
        this.shot.ground = this;
    }

    /** What has to be looked at: the walls, the floor, the ceiling and all that stands there, the nearest to the bed first. Where there is no house, the ground about the bed. */
    private void house() {
        BlockPos bed = this.shot.bed;
        Set<BlockPos> of = new HashSet<>();
        if (this.home.housed()) {
            for (BlockPos p : this.home.rooms) {
                if (p.isWithinDistance(bed, ABOUT)) {
                    of.add(p);
                    for (Direction d : Direction.values()) {
                        of.add(p.offset(d));
                    }
                }
            }
        } else {
            for (BlockPos p : BlockPos.iterate(bed.add(-6, -3, -6), bed.add(6, 4, 6))) {
                if (!this.home.at(p).isAir() && this.shows(p)) {
                    of.add(p.toImmutable());
                }
            }
        }
        of.removeIf(p -> this.home.at(p).isAir() || p.equals(bed) || p.equals(this.foot));
        of.stream().sorted(Comparator.comparingDouble(p -> p.getSquaredDistance(bed))).limit(MOST).forEach(p -> {
            this.house.add(p.asLong());
            this.all += worth(this.home.at(p));
        });
    }

    private static int worth(BlockState st) {
        return full(st) ? 1 : 2;
    }

    /** Whether anything of this block is to be seen from anywhere. */
    private boolean shows(BlockPos p) {
        for (Direction d : Direction.values()) {
            if (!full(this.at(p.offset(d)))) {
                return true;
            }
        }
        return false;
    }

    @Override
    Vec3d wakes(Morning m) {
        BlockPos by = Way.near(this.home, Vec3d.ofCenter(this.shot.bed).add(0.0, 0.6, 0.0), 3);
        return by == null ? Vec3d.ofBottomCenter(this.shot.bed).add(0.0, 0.5625, 0.0) : Way.stand(this.home, by);
    }

    /** One is to see at once that there is nothing: one looks to where there is no wall for the longest way. */
    @Override
    float looks(Morning m, float yaw) {
        Vec3d eye = this.wakes(m).add(0.0, 1.62, 0.0);
        double most = 0.0;
        for (int k = 0; k < 24; k++) {
            Vec3d way = Vec3d.fromPolar(0.0F, k * 15.0F - 180.0F);
            double far = 0.0;
            while (far < 12.0 && !full(this.home.at(BlockPos.ofFloored(eye.add(way.multiply(far)))))) {
                far += 0.25;
            }
            if (far > most) {
                most = far;
                yaw = k * 15.0F - 180.0F;
            }
        }
        return yaw;
    }

    /** Nobody lives here. What hangs on a wall comes with the wall. */
    @Override
    boolean brings(Morning m, UUID id, NbtCompound one) {
        BlockPos at = null;
        if (one.contains("TileX")) {
            at = new BlockPos(one.getInt("TileX"), one.getInt("TileY"), one.getInt("TileZ"));
        } else if (one.getString("id").equals("minecraft:armor_stand")) {
            at = BlockPos.ofFloored(Home.pos(one)).down();
        }
        if (at != null) {
            BlockPos on = at;
            if (one.contains("TileX")) {
                // the wall behind it: whichever solid block is next to it
                byte side = one.contains("Facing") ? one.getByte("Facing") : one.getByte("facing");
                Direction out = one.getString("id").equals("minecraft:painting") ? Direction.fromHorizontal(side) : Direction.byId(side);
                on = at.offset(out.getOpposite());
            }
            this.by.computeIfAbsent(on.asLong(), k -> new ArrayList<>()).add(id);
            this.things.put(id, one);
        }
        return false;
    }

    /** Somewhere a rooster begins, and there is no rooster. */
    @Override
    void crows(Morning m, ServerPlayerEntity p) {
        Vec3d at = p.getPos().add(9.0, 2.0, -8.0);
        p.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket(net.minecraft.registry.entry.RegistryEntry.of(WakingThings.ROOSTER_CUT), SoundCategory.NEUTRAL, at.x, at.y, at.z, 1.0F, Morning.LOWER,
            p.getRandom().nextLong()));
    }

    @Override
    NbtCompound told(Morning m) {
        NbtCompound n = new NbtCompound();
        n.putBoolean("white", true);
        return n;
    }

    // ------------------------------------------------------------------------------------------------ looking

    @Override
    void tick(Morning m, ServerPlayerEntity p) {
        if (this.over > 0) {
            if (--this.over == 0) {
                m.seenThrough(p);
            }
            return;
        }
        ServerWorld w = p.getServerWorld();
        boolean stands = Lucid.active(p), dark = this.shut || m.open(p) < OPENS;
        if (!dark) {
            this.listen(m, p, w, stands);
        }
        List<Eye> eyes = new ArrayList<>();
        boolean loud = this.noise != null && m.ticks - this.since > HEED;
        for (ServerPlayerEntity one : m.all(p.getServer())) {
            if (!one.isSpectator()) {
                eyes.add(new Eye(one, one.getEyePos().add(-m.shot.shift, 0.0, 0.0), one.getRotationVec(1.0F), Math.cos(Math.toRadians(loud ? NARROW : WIDE)), Math.cos(Math.toRadians(CLEAR))));
            }
        }
        for (Eye e : eyes) {
            this.touch(m, e);
            if (!dark) {
                this.look(m, e, loud ? NARROW : WIDE);
            }
        }
        this.settle(m, w, eyes, loud, stands);
        this.told(m, p, w);
        if (!dark) {
            this.bed(m, p, w, eyes);
        }
    }

    /** What is there at home; after the morning has been settled that does not change any more. */
    private BlockState at(BlockPos p) {
        long key = p.asLong();
        BlockState st = this.known.get(key);
        if (st == null) {
            st = this.shot.getBlockState(p);
            this.known.put(key, st);
        }
        return st;
    }

    private Spot spot(Morning m, BlockPos at) {
        long key = at.asLong();
        Spot s = this.spots.get(key);
        if (s == null) {
            BlockState st = this.at(at);
            if (st.isAir() || st.isOf(WakingThings.BLANK_BED)) {
                return null;
            }
            BlockPos p = at.toImmutable();
            s = new Spot(p, st, full(st), this.house.contains(key) ? worth(st) : 0, m.random);
            s.since = m.ticks;
            this.spots.put(key, s);
        }
        return s;
    }

    /** What is close enough to be touched is there, whichever way one looks: one does not fall through a stair because one looks at the sky. */
    private void touch(Morning m, Eye e) {
        BlockPos at = BlockPos.ofFloored(e.from.x, e.who.getY() + 0.1, e.from.z);
        for (BlockPos q : BlockPos.iterate(at.add(-2, -2, -2), at.add(2, 2, 2))) {
            if (Vec3d.ofCenter(q).squaredDistanceTo(e.from.x, e.who.getY() + 0.9, e.from.z) < 5.6) {
                Spot s = this.spot(m, q);
                if (s != null) {
                    s.near = m.ticks;
                }
            }
        }
    }

    private void look(Morning m, Eye e, double wide) {
        this.cast(m, e.from, e.way);
        Vec3d side = e.way.crossProduct(Math.abs(e.way.y) > 0.95 ? new Vec3d(1.0, 0.0, 0.0) : new Vec3d(0.0, 1.0, 0.0)).normalize(), up = side.crossProduct(e.way);
        for (int i = 0; i < RAYS; i++) {
            // the more of them the nearer to the middle
            double off = Math.toRadians(wide) * Math.pow(m.random.nextDouble(), 0.72), round = m.random.nextDouble() * Math.PI * 2.0, s = Math.sin(off);
            this.cast(m, e.from, e.way.multiply(Math.cos(off)).add(side.multiply(s * Math.cos(round))).add(up.multiply(s * Math.sin(round))));
        }
    }

    /** One look goes on till something stops it; whatever it comes upon has been met. */
    private void cast(Morning m, Vec3d from, Vec3d way) {
        Vec3d to = from.add(way.multiply(REACH));
        BlockView.raycast(from, to, this, (scene, pos) -> {
            BlockState st = scene.at(pos);
            if (st.isAir()) {
                return null;
            }
            boolean full = full(st);
            if (!full) {
                BlockHitResult hit = st.getOutlineShape(scene.shot, pos).raycast(from, to, pos);
                if (hit == null) {
                    return null;
                }
            }
            scene.met(m, pos, from.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64.0);
            return full && (st.isOpaque() || st.getBlock() instanceof LeavesBlock) ? Boolean.TRUE : null;
        }, scene -> null);
    }

    private void met(Morning m, BlockPos at, boolean far) {
        Spot s = this.spot(m, at);
        if (s == null) {
            return;
        }
        s.met = m.ticks;
        // and the small things on it and beside it, which a look so easily goes past, with what they stand on; of what is far off all that shows beside it, or one would look at it for ever
        for (BlockPos q : BlockPos.iterate(at.add(-1, -1, -1), at.add(1, 1, 1))) {
            BlockState st = this.at(q);
            if (st.isAir()) {
                continue;
            }
            boolean small = !full(st);
            if (small || far && this.shows(q)) {
                Spot by = this.spot(m, q);
                if (by != null) {
                    by.met = m.ticks;
                }
            }
            if (small && full(this.at(q.down()))) {
                Spot under = this.spot(m, q.down());
                if (under != null) {
                    under.met = m.ticks;
                }
            }
        }
    }

    /** What is looked at comes, what is no longer looked at goes, and what has been looked at long enough stays. */
    private void settle(Morning m, ServerWorld w, List<Eye> eyes, boolean loud, boolean stands) {
        int now = m.ticks, left = CHANGES;
        this.drawn = this.gone = 0;
        // (over a list of them: whoever draws one half of a door finds the other)
        for (Spot s : this.spots.values().toArray(new Spot[0])) {
            if (s.kept) {
                if (s.is != 2 && left > 0) {
                    this.set(m, w, s, 2);
                    left--;
                }
                continue;
            }
            float by = 0.0F;
            for (Eye e : eyes) {
                double x = s.at.getX() + 0.5 - e.from.x, y = s.at.getY() + 0.5 - e.from.y, z = s.at.getZ() + 0.5 - e.from.z, far = Math.sqrt(x * x + y * y + z * z);
                if (now - s.met < 50 + far * 4.0 && far <= REACH + 1.0 && !this.shut) {
                    double c = (x * e.way.x + y * e.way.y + z * e.way.z) / Math.max(0.01, far);
                    by = Math.max(by, c > e.clear ? 1.0F : c > e.wide ? CORNER : 0.0F);
                }
            }
            boolean near = now - s.near <= 1;
            if (by > 0.0F || near) {
                if (s.is == 0 && now - s.seen > 4) {
                    s.since = now;
                }
                s.seen = now;
                s.held += by * (stands ? 2.0F : loud ? 1.4F : 1.0F);
                int is = near || now - s.since >= s.comes ? 2 : s.full ? 1 : 0;
                if (s.is < is && left > 0) {
                    this.set(m, w, s, is);
                    left--;
                }
                if (s.held >= KEEP && s.is == 2 && s.worth > 0) {
                    this.keep(m, w, s, eyes);
                }
            } else if (!stands && now - s.seen > (loud ? 6 : s.goes) && (s.is == 0 || now - s.changed > 8) && left > 0) {
                if (s.is > 0) {
                    this.set(m, w, s, s.is == 2 && s.full ? 1 : 0);
                    left--;
                }
                if (s.is == 0) {
                    this.spots.remove(s.at.asLong());
                }
            }
        }
    }

    private void keep(Morning m, ServerWorld w, Spot s, List<Eye> eyes) {
        s.kept = true;
        this.got += s.worth;
        this.kept.add(s);
        if (!eyes.isEmpty() && m.random.nextInt(6) == 0) {
            Vec3d at = Vec3d.ofCenter(m.shot.dreamt(s.at)), to = eyes.get(0).who.getEyePos().subtract(at).normalize().multiply(0.75);
            w.spawnParticles(WakingThings.STITCH_PARTICLE, at.x + to.x, at.y + to.y, at.z + to.z, 1, 0.12, 0.12, 0.12, 0.0);
        }
    }

    /** Puts there what is to be there: nothing, the threads, or the thing itself with whatever is kept in it. */
    private void set(Morning m, ServerWorld w, Spot s, int is) {
        this.set(m, w, s.at, is == 2 ? s.st : !s.full ? Blocks.AIR.getDefaultState() : WakingThings.BLANK.getDefaultState().with(WakingBlankBlock.DRAWN, is == 1));
        if (is == 2 != (s.is == 2)) {
            for (UUID id : this.by.getOrDefault(s.at.asLong(), List.of())) {
                Entity there = m.folk.containsKey(id) ? w.getEntity(m.folk.get(id)) : null;
                if (is == 2 && there == null) {
                    m.come(w, id, this.things.get(id));
                } else if (is != 2 && there != null) {
                    there.discard();
                    m.folk.remove(id);
                }
            }
        }
        Vec3d at = Vec3d.ofCenter(m.shot.dreamt(s.at));
        if (is > s.is) {
            this.drawnAt = this.drawn++ == 0 ? at : this.drawnAt.lerp(at, 1.0 / this.drawn);
        } else {
            this.goneAt = this.gone++ == 0 ? at : this.goneAt.lerp(at, 1.0 / this.gone);
        }
        s.is = is;
        s.changed = m.ticks;
        // of two halves neither comes alone
        BlockPos half = other(s.at, s.st);
        if (half != null) {
            Spot o = is == 2 ? this.spot(m, half) : this.spots.get(half.asLong());
            if (o != null && o.is != is && !o.kept) {
                o.seen = s.seen;
                o.met = Math.max(o.met, s.met);
                this.set(m, w, o, is);
            }
        }
    }

    private void set(Morning m, ServerWorld w, BlockPos home, BlockState st) {
        BlockPos p = m.shot.dreamt(home);
        if (w.getBlockState(p).hasBlockEntity()) {
            // what was in it is let go of with it, and does not fall out on the floor
            w.removeBlockEntity(p);
        }
        w.setBlockState(p, st, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
        BlockEntity be = st.hasBlockEntity() ? w.getBlockEntity(p) : null;
        NbtCompound n = be == null ? null : m.shot.kept(home);
        if (n != null) {
            be.readNbt(n);
            be.markDirty();
        }
    }

    private static BlockPos other(BlockPos at, BlockState st) {
        if (st.contains(Properties.DOUBLE_BLOCK_HALF)) {
            return st.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? at.up() : at.down();
        }
        if (st.getBlock() instanceof BedBlock) {
            return at.offset(st.get(BedBlock.PART) == BedPart.FOOT ? st.get(BedBlock.FACING) : st.get(BedBlock.FACING).getOpposite());
        }
        if (st.getBlock() instanceof ChestBlock && st.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE) {
            return at.offset(ChestBlock.getFacing(st));
        }
        return null;
    }

    /** How it is heard: the thread that goes through the canvas where one looks, and out of it again behind one. For each eighth part of the house a note. */
    private void told(Morning m, ServerPlayerEntity p, ServerWorld w) {
        if (this.drawn >= 3 && m.ticks % 3 == 0) {
            w.playSound(null, this.drawnAt.x, this.drawnAt.y, this.drawnAt.z, WakingThings.SEW, SoundCategory.BLOCKS, Math.min(0.55F, 0.16F + this.drawn * 0.02F), 0.92F + m.random.nextFloat() * 0.16F);
        }
        if (this.gone >= 3 && m.ticks % 4 == 1) {
            w.playSound(null, this.goneAt.x, this.goneAt.y, this.goneAt.z, WakingThings.UNSEW, SoundCategory.BLOCKS, Math.min(0.6F, 0.18F + this.gone * 0.02F), 0.92F + m.random.nextFloat() * 0.16F);
        }
        int n = (int)Math.min(8.0F, 8.0F * this.got / Math.max(1.0F, ENOUGH * this.all));
        if (n > this.rung) {
            this.rung = n;
            List<Box> on = new ArrayList<>();
            for (int i = this.kept.size() - 1; i >= 0 && on.size() < 5; i -= 3) {
                on.add(new Box(m.shot.dreamt(this.kept.get(i).at)));
            }
            WakingNet.stitch(p, WakingNet.OF_EIGHT + n, on, new int[0], null);
        }
    }

    // ------------------------------------------------------------------------------------------------ the bed

    /** Whether the house has been looked through, and only the bed is left. */
    boolean ready() {
        return this.got >= ENOUGH * this.all;
    }

    private void bed(Morning m, ServerPlayerEntity p, ServerWorld w, List<Eye> eyes) {
        BlockPos bed = this.shot.bed;
        Vec3d mid = Vec3d.ofCenter(bed).add(Vec3d.ofCenter(this.foot)).multiply(0.5);
        boolean looks = false;
        if (this.ready()) {
            for (Eye e : eyes) {
                Vec3d to = mid.subtract(e.from);
                double far = to.length();
                looks |= far < 16.0 && e.way.dotProduct(to) / far > Math.cos(Math.toRadians(MathHelper.clamp(34.0 / far, 9.0, 26.0))) && this.clear(e.from, mid);
            }
            if (m.ticks % 14 == 0) {
                Vec3d at = mid.add(m.shot.shift, 0.1, 0.0);
                w.spawnParticles(WakingThings.STITCH_PARTICLE, at.x, at.y, at.z, 3, 0.55, 0.1, 0.55, 0.0);
            }
        }
        int was = this.lookedAtBed;
        this.lookedAtBed = looks ? was + 1 : Math.max(0, was - 1);
        if (this.lookedAtBed == 5 && was < 5 && !this.last && this.noise == null) {
            // now he is there, and near
            this.last = true;
            this.begins(m, p, Noise.LAST);
        }
        if (this.lookedAtBed >= 24 != was >= 24) {
            this.set(m, w, this.foot, this.lookedAtBed >= 24 ? this.footIs : this.shot.getBlockState(this.foot));
            w.playSound(null, m.shot.dreamt(this.foot), this.lookedAtBed >= 24 ? WakingThings.SEW : WakingThings.UNSEW, SoundCategory.BLOCKS, 0.8F, 0.8F);
        }
        if (this.lookedAtBed >= LOOKS_AT_BED) {
            this.set(m, w, bed, this.headIs);
            w.playSound(null, m.shot.dreamt(bed), WakingThings.SEW, SoundCategory.BLOCKS, 0.9F, 0.75F);
            w.spawnParticles(WakingThings.STITCH_PARTICLE, mid.x + m.shot.shift, mid.y + 0.2, mid.z, 12, 0.6, 0.15, 0.6, 0.0);
            this.noise = null;
            this.over = 12;
        }
    }

    /** Whether nothing that hides anything is between. */
    private boolean clear(Vec3d from, Vec3d to) {
        return Boolean.TRUE.equals(BlockView.raycast(from, to, this, (scene, pos) -> {
            BlockState st = scene.at(pos);
            return !st.isAir() && full(st) && st.isOpaque() ? Boolean.FALSE : null;
        }, scene -> Boolean.TRUE));
    }

    // ------------------------------------------------------------------------------------------------ somebody behind one's back

    private void listen(Morning m, ServerPlayerEntity p, ServerWorld w, boolean stands) {
        if (this.noise == null) {
            // not before one has seen how it goes here; and never while one holds the dream still
            if (!stands && this.got > this.all / 14 && --this.quiet <= 0) {
                List<Noise> any = new ArrayList<>(List.of(Noise.STEPS, Noise.DOOR, Noise.LID));
                if (this.voice() != null) {
                    any.add(Noise.BEAST);
                }
                this.begins(m, p, this.heard == 0 ? Noise.STEPS : any.get(m.random.nextInt(any.size())));
            }
            return;
        }
        if (stands) {
            this.since++;
            return;
        }
        int t = m.ticks - this.since;
        if (t == HEED) {
            this.anchor = p.getRotationVec(1.0F);
        }
        if (t > HEED && p.getRotationVec(1.0F).dotProduct(this.anchor) < Math.cos(Math.toRadians(ASIDE))) {
            this.blinked(m, p, w);
            return;
        }
        Vec3d back = Vec3d.fromPolar(0.0F, p.getYaw() + 180.0F);
        this.sound(m, p, w, t, back);
        if (t >= LONG) {
            // one has not blinked: all that one was looking at stays
            this.noise = null;
            this.held++;
            this.quiet = (int)MathHelper.lerp(Math.min(1.0F, this.got / Math.max(1.0F, ENOUGH * this.all)), 230.0F, 130.0F) + m.random.nextInt(70);
            for (Spot s : this.spots.values()) {
                if (!s.kept && s.worth > 0 && s.is == 2 && m.ticks - s.seen <= 2) {
                    s.held = KEEP;
                }
            }
        }
    }

    void begins(Morning m, ServerPlayerEntity p, Noise what) {
        this.noise = what;
        this.since = m.ticks;
        this.heard++;
        this.anchor = p.getRotationVec(1.0F);
    }

    /** The voice of the beast one keeps, or of whoever lives next door; null if nobody does. */
    private SoundEvent voice() {
        String[][] who = {{"cat", "ocelot"}, {"wolf"}, {"parrot"}, {"villager"}, {"cow", "mooshroom"}, {"sheep"}, {"chicken"}, {"pig"}, {"horse"}};
        SoundEvent[] says = {SoundEvents.ENTITY_CAT_AMBIENT, SoundEvents.ENTITY_WOLF_WHINE, SoundEvents.ENTITY_PARROT_AMBIENT, SoundEvents.ENTITY_VILLAGER_AMBIENT, SoundEvents.ENTITY_COW_AMBIENT, SoundEvents.ENTITY_SHEEP_AMBIENT,
            SoundEvents.ENTITY_CHICKEN_AMBIENT, SoundEvents.ENTITY_PIG_AMBIENT, SoundEvents.ENTITY_HORSE_AMBIENT};
        for (int i = 0; i < who.length; i++) {
            if (!this.home.folk(who[i]).isEmpty()) {
                return says[i];
            }
        }
        return null;
    }

    private void sound(Morning m, ServerPlayerEntity p, ServerWorld w, int t, Vec3d back) {
        double near = MathHelper.lerp(MathHelper.clamp(t / 46.0, 0.0, 1.0), 7.0, 1.4);
        Vec3d at = p.getPos().add(back.multiply(near)), ear = p.getEyePos().add(back.multiply(0.7));
        int from = this.noise == Noise.DOOR ? 14 : this.noise == Noise.LAST ? 0 : this.noise == Noise.STEPS ? 0 : 99, pace = this.noise == Noise.LAST ? 6 : 10;
        if (t >= from && (t - from) % pace == 0 && t <= 46) {
            BlockSoundGroup g = this.home.floorState().getSoundGroup();
            w.playSound(null, at.x, at.y, at.z, g.getStepSound(), SoundCategory.PLAYERS, g.getVolume() * 0.62F, g.getPitch() * 0.96F);
        }
        switch (this.noise) {
            case DOOR -> {
                if (t == 0 || t == 60) {
                    Vec3d door = p.getPos().add(back.multiply(7.5));
                    w.playSound(null, door.x, door.y + 1.0, door.z, t == 0 ? SoundEvents.BLOCK_WOODEN_DOOR_OPEN : SoundEvents.BLOCK_WOODEN_DOOR_CLOSE, SoundCategory.BLOCKS, 0.9F, 0.94F);
                }
            }
            case LID -> {
                Vec3d chest = p.getPos().add(back.multiply(4.0));
                if (t == 0 || t == 42) {
                    w.playSound(null, chest.x, chest.y + 0.5, chest.z, t == 0 ? SoundEvents.BLOCK_CHEST_OPEN : SoundEvents.BLOCK_CHEST_CLOSE, SoundCategory.BLOCKS, 0.6F, 0.94F);
                } else if (t == 12 || t == 20 || t == 31) {
                    w.playSound(null, chest.x, chest.y + 0.5, chest.z, SoundEvents.ITEM_ARMOR_EQUIP_LEATHER, SoundCategory.PLAYERS, 0.5F, 0.9F + m.random.nextFloat() * 0.2F);
                }
            }
            case BEAST -> {
                if (t == 0 || t == 34) {
                    Vec3d beast = p.getPos().add(back.multiply(t == 0 ? 4.5 : 2.0));
                    w.playSound(null, beast.x, beast.y + 0.4, beast.z, this.voice(), SoundCategory.NEUTRAL, 0.9F, 0.94F);
                }
            }
            default -> {
            }
        }
        if (t == 48) {
            w.playSound(null, ear.x, ear.y, ear.z, WakingThings.BEHIND, SoundCategory.PLAYERS, 0.9F, 1.0F);
        }
        if (this.noise == Noise.LAST && t == 40) {
            // a hand is laid on one's shoulder
            w.playSound(null, ear.x, ear.y - 0.2, ear.z, WakingThings.TOUCH, SoundCategory.PLAYERS, 1.0F, 1.0F);
            p.addVelocity(-back.x * 0.13, 0.0, -back.z * 0.13);
            p.velocityModified = true;
        }
    }

    /** One has turned round. There one stands oneself; one has to shut one's eyes; and then much is gone that was there. */
    private void blinked(Morning m, ServerPlayerEntity p, ServerWorld w) {
        this.noise = null;
        this.blinks++;
        this.shut = true;
        this.quiet = 210 + m.random.nextInt(70);
        this.last = false;
        Vec3d eye = p.getEyePos(), way = Vec3d.fromPolar(0.0F, p.getYaw());
        double far = 0.0;
        // before one's eyes, or, if there is a wall, as near to there as he has room to stand
        for (int k = 0; k < 9 && far < 1.6; k++) {
            Vec3d d = Vec3d.fromPolar(0.0F, p.getYaw() + (k % 2 == 0 ? 1 : -1) * (k + 1) / 2 * 9.0F);
            double free = Math.min(2.5, Noticing.far(w, eye, eye.add(d.multiply(4.0)), false) - 0.45);
            if (free > far) {
                far = free;
                way = d;
            }
        }
        if (far > 1.05) {
            Vec3d at = p.getPos().add(way.multiply(far));
            this.he = WakingDoubleEntity.of(p, w, (self, world) -> {
            });
            this.he.at(at, Way.yaw(at, p.getPos()), 0.0F);
            this.he.face(eye, 180.0F);
            w.spawnEntity(this.he);
        }
        w.playSound(null, eye.x + way.x * 2.0, eye.y, eye.z + way.z * 2.0, WakingThings.SEEN, SoundCategory.PLAYERS, 1.0F, 1.0F);
        m.later(10, q -> WakingNet.blink(q, 8));
        m.later(15, q -> {
            if (this.he != null) {
                this.he.discard();
                this.he = null;
            }
            this.lose(m, q);
            this.shut = false;
        });
    }

    /** What was not to stay is gone at once, and of what was a third: that which came last. */
    private void lose(Morning m, ServerPlayerEntity p) {
        ServerWorld w = p.getServerWorld();
        int less = this.got - this.got / 3;
        for (int i = this.kept.size() - 1; i >= 0 && this.got > less; i--) {
            Spot s = this.kept.remove(i);
            s.kept = false;
            this.got -= s.worth;
        }
        for (Iterator<Spot> it = this.spots.values().iterator(); it.hasNext();) {
            Spot s = it.next();
            if (!s.kept && m.ticks - s.near > 1) {
                if (s.is != 0) {
                    this.set(m, w, s.at, bare(s.st));
                    for (UUID id : this.by.getOrDefault(s.at.asLong(), List.of())) {
                        Entity there = m.folk.containsKey(id) ? w.getEntity(m.folk.remove(id)) : null;
                        if (there != null) {
                            there.discard();
                        }
                    }
                }
                it.remove();
            } else if (!s.kept) {
                s.held = 0.0F;
            }
        }
        this.rung = (int)Math.min(8.0F, 8.0F * this.got / Math.max(1.0F, ENOUGH * this.all));
        if (this.lookedAtBed >= 24) {
            this.set(m, w, this.foot, this.shot.getBlockState(this.foot));
        }
        this.lookedAtBed = 0;
    }

    @Override
    void end(Morning m) {
        if (this.he != null) {
            this.he.discard();
        }
    }

    // ------------------------------------------------------------------------------------------------ for checks

    int all() {
        return this.all;
    }

    int got() {
        return this.got;
    }

    int blinks() {
        return this.blinks;
    }

    int held() {
        return this.held;
    }

    Noise noise() {
        return this.noise;
    }

    /** What is to be heard next, and in how many ticks. */
    void hush(int ticks) {
        this.quiet = ticks;
    }

    WakingDoubleEntity he() {
        return this.he;
    }

    Set<Long> wanted() {
        return this.house;
    }

    BlockPos foot() {
        return this.foot;
    }

    boolean bare(Morning m, ServerWorld w, BlockPos home) {
        BlockState st = w.getBlockState(m.shot.dreamt(home));
        return st.isAir() || st.isOf(WakingThings.BLANK) || st.isOf(WakingThings.BLANK_BED);
    }
}
