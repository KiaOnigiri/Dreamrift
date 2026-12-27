package com.windykindy49.dreamrift.deep;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

/** Domes: a half ball of glass with air in it, nine blocks across, set down on the bottom. Up to three of one's own, and passages from one to another. */
public final class Domes {
    /** How many domes one diver may have standing, and how far apart two may be for a passage to reach. */
    public static int MOST = 3, PASSAGE_REACHES = 28;
    public static final int R = 5;

    public static final class Dome {
        public final UUID owner;
        public final BlockPos at;
        /** The middles of the domes a passage leads to from here. */
        public final List<BlockPos> ways = new ArrayList<>();

        Dome(UUID owner, BlockPos at) {
            this.owner = owner;
            this.at = at;
        }

        NbtCompound write() {
            NbtCompound n = new NbtCompound();
            n.putUuid("owner", this.owner);
            n.putLong("at", this.at.asLong());
            n.putLongArray("ways", this.ways.stream().mapToLong(BlockPos::asLong).toArray());
            return n;
        }

        static Dome read(NbtCompound n) {
            Dome d = new Dome(n.getUuid("owner"), BlockPos.fromLong(n.getLong("at")));
            for (long w : n.getLongArray("ways")) {
                d.ways.add(BlockPos.fromLong(w));
            }
            return d;
        }

        /** 0 outside, 1 the shell, 2 the room. The middle is the block over the floor. */
        int part(BlockPos p) {
            int dx = p.getX() - this.at.getX(), dy = p.getY() - this.at.getY(), dz = p.getZ() - this.at.getZ();
            if (dy < -1) {
                return 0;
            }
            double r = Math.sqrt(dx * dx + Math.max(0, dy) * Math.max(0, dy) * 1.15 + dz * dz);
            return dy == -1 ? r < R + 0.2 ? 1 : 0 : r < R - 0.55 ? 2 : r < R + 0.45 ? 1 : 0;
        }
    }

    private record Step(ServerWorld world, int when, List<BlockPos> spots, List<BlockState> states, BlockPos sound, boolean last) {
    }

    private static final Deque<Step> STEPS = new ArrayDeque<>();

    private Domes() {
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Domes::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> finish());
    }

    private static void tick(MinecraftServer server) {
        while (!STEPS.isEmpty() && STEPS.peek().when <= server.getTicks()) {
            lay(STEPS.poll());
        }
    }

    /** Whatever is still unfolding is laid at once. */
    public static void finish() {
        while (!STEPS.isEmpty()) {
            lay(STEPS.poll());
        }
    }

    private static void lay(Step s) {
        for (int i = 0; i < s.spots.size(); i++) {
            s.world.setBlockState(s.spots.get(i), s.states.get(i), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
        s.world.playSound(null, s.sound, s.last ? DeepSounds.DOME_UP : DeepSounds.CHAIN_RUN, SoundCategory.BLOCKS, s.last ? 1.2F : 0.5F, 1.0F);
    }

    public static Dome at(net.minecraft.world.World world, BlockPos pos) {
        Ocean ocean = Deep.is(world) ? Ocean.at(pos.getX()) : null;
        if (ocean != null) {
            for (Dome d : ocean.domes) {
                if (d.part(pos) > 0) {
                    return d;
                }
            }
        }
        return null;
    }

    /** Whether a player may build and break here: in the room of a dome of their own. */
    public static boolean mine(PlayerEntity player, BlockPos pos) {
        Dome d = at(player.getWorld(), pos);
        return d != null && d.owner.equals(player.getUuid()) && d.part(pos) == 2 && !player.getWorld().getBlockState(pos).isOf(DeepThings.DOME_HEART);
    }

    /** Under a dome or in a passage between two. */
    public static boolean inside(PlayerEntity player) {
        BlockPos eye = BlockPos.ofFloored(player.getEyePos());
        Dome d = at(player.getWorld(), eye);
        if (d != null && d.part(eye) == 2) {
            return !Deep.wet(player.getWorld(), eye);
        }
        Ocean ocean = Ocean.at(player.getX());
        if (ocean == null || Deep.wet(player.getWorld(), eye)) {
            return false;
        }
        for (Dome a : ocean.domes) {
            for (BlockPos b : a.ways) {
                if (off(a.at, b, eye) < 2.6) {
                    return true;
                }
            }
        }
        return false;
    }

    private static double off(BlockPos a, BlockPos b, BlockPos p) {
        double vx = b.getX() - a.getX(), vz = b.getZ() - a.getZ(), l = vx * vx + vz * vz;
        double t = l < 0.5 ? 0.0 : Math.max(0.0, Math.min(1.0, ((p.getX() - a.getX()) * vx + (p.getZ() - a.getZ()) * vz) / l));
        double x = a.getX() + vx * t - p.getX(), z = a.getZ() + vz * t - p.getZ(), y = a.getY() + (b.getY() - a.getY()) * t - p.getY() + 1.0;
        return Math.sqrt(x * x + z * z) + (Math.abs(y) > 3.0 ? 9.0 : 0.0);
    }

    private static boolean gives(ServerWorld world, BlockPos p) {
        BlockState s = world.getBlockState(p);
        return s.isAir() || s.isReplaceable() || s.isIn(DeepThings.GATHER) || s.isOf(DeepThings.GLOW);
    }

    /** Sets a dome down with the middle of its room here, its door towards the one who sets it. Null if done; otherwise why not. */
    public static String raise(ServerPlayerEntity player, BlockPos at) {
        ServerWorld world = player.getServerWorld();
        Ocean ocean = Ocean.at(at.getX());
        if (!Deep.is(world) || ocean == null || at.getY() >= Deep.SURFACE - R - 2) {
            return "message.dreamrift.deep.dome.where";
        }
        int own = 0;
        for (Dome d : ocean.domes) {
            own += d.owner.equals(player.getUuid()) ? 1 : 0;
            if (Math.abs(d.at.getX() - at.getX()) < 2 * R + 1 && Math.abs(d.at.getZ() - at.getZ()) < 2 * R + 1 && Math.abs(d.at.getY() - at.getY()) < R + 3) {
                return "message.dreamrift.deep.dome.near";
            }
        }
        if (own >= MOST) {
            return "message.dreamrift.deep.dome.many";
        }
        Dome dome = new Dome(player.getUuid(), at);
        int firm = 0, under = 0;
        for (BlockPos p : BlockPos.iterate(at.add(-R, -1, -R), at.add(R, R, R))) {
            int part = dome.part(p);
            if (part == 0) {
                continue;
            }
            if (p.getY() == at.getY() - 1) {
                under++;
                firm += world.getBlockState(p).isSideSolidFullSquare(world, p, Direction.UP) ? 1 : 0;
            } else if (!gives(world, p) || Ocean.at(p.getX()) != ocean) {
                return "message.dreamrift.deep.dome.room";
            }
        }
        // (in the last two layers there is air enough, or nobody forgets anything; and nobody sets a house down on a face)
        if (firm < under * 0.6 || Deep.layer(at.getY()) >= White.LAYER || Math.hypot(at.getX() - ocean.x(), at.getZ() - ocean.z()) < DeepField.SHAFT[MathHelper.clamp(Deep.layer(at.getY()), 0, DeepField.SHAFT.length - 1)] + R + 2) {
            return "message.dreamrift.deep.dome.where";
        }
        ocean.domes.add(dome);
        Ocean.dirty();
        Direction door = Direction.getFacing(player.getX() - at.getX() - 0.5, 0.0, player.getZ() - at.getZ() - 0.5);
        int now = world.getServer().getTicks();
        for (int y = -1; y <= R; y++) {
            List<BlockPos> spots = new ArrayList<>();
            List<BlockState> states = new ArrayList<>();
            for (int x = -R; x <= R; x++) {
                for (int z = -R; z <= R; z++) {
                    BlockPos p = at.add(x, y, z);
                    int part = dome.part(p);
                    if (part > 0) {
                        spots.add(p);
                        states.add(what(dome, p, part, door));
                    }
                }
            }
            STEPS.add(new Step(world, now + (y + 1) * 5, spots, states, at, y == R));
        }
        DeepDeeds.give(player, "dome");
        Diver.log(player, "deep_dome");
        return null;
    }

    private static BlockState what(Dome d, BlockPos p, int part, Direction door) {
        int dx = p.getX() - d.at.getX(), dy = p.getY() - d.at.getY(), dz = p.getZ() - d.at.getZ();
        if (dy == -1) {
            double r = Math.sqrt(dx * dx + dz * dz);
            return (r > R - 0.8 ? DeepThings.BRASS_PLATING : r > 1.6 && r < 2.7 ? DeepThings.PEARL_TILE : DeepThings.SHELLSTONE_BRICKS).getDefaultState();
        }
        if (part == 2) {
            return dx == 0 && dz == 0 && dy == 3 ? DeepThings.DOME_HEART.getDefaultState() : Blocks.CAVE_AIR.getDefaultState();
        }
        boolean before = dx * door.getOffsetX() + dz * door.getOffsetZ() > 2 && (door.getAxis() == Direction.Axis.X ? dz : dx) == 0;
        if (before && dy < 2) {
            return DeepThings.FILM.getDefaultState();
        }
        // a ring of brass about the foot of it, four ribs that meet under the crown, and glass between them
        return (dy == 0 || dx == 0 || dz == 0 ? DeepThings.BRASS_PLATING : DeepThings.GLASS).getDefaultState();
    }

    /** The one who owns a dome crouches and touches its heart: if the room is empty, it folds up into their hands. */
    public static boolean touch(ServerPlayerEntity player, BlockPos heart) {
        ServerWorld world = player.getServerWorld();
        Dome d = at(world, heart);
        Ocean ocean = Ocean.at(heart.getX());
        if (d == null || ocean == null) {
            return false;
        }
        if (!d.owner.equals(player.getUuid())) {
            player.sendMessage(Text.translatable("message.dreamrift.deep.dome.not_yours"), true);
            return true;
        }
        if (!player.isSneaking()) {
            world.playSound(null, heart, DeepThings.DOME_HEART.getDefaultState().getSoundGroup().getHitSound(), SoundCategory.BLOCKS, 0.6F, 1.2F);
            return true;
        }
        for (BlockPos p : BlockPos.iterate(d.at.add(-R, 0, -R), d.at.add(R, R, R))) {
            if (d.part(p) == 2 && !world.getBlockState(p).isAir() && !world.getBlockState(p).isOf(DeepThings.DOME_HEART)) {
                player.sendMessage(Text.translatable("message.dreamrift.deep.dome.empty"), true);
                return true;
            }
        }
        for (BlockPos to : new ArrayList<>(d.ways)) {
            cutWay(world, ocean, d.at, to);
        }
        for (BlockPos p : BlockPos.iterate(d.at.add(-R, 0, -R), d.at.add(R, R, R))) {
            if (d.part(p) > 0) {
                world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
        for (BlockPos p : BlockPos.iterate(d.at.add(-R, -1, -R), d.at.add(R, -1, R))) {
            if (d.part(p) > 0) {
                world.setBlockState(p, DeepBuild.soil(Deep.layer(p.getY())).getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
        ocean.domes.remove(d);
        Ocean.dirty();
        player.getInventory().offerOrDrop(new ItemStack(DeepThings.DOME));
        world.playSound(null, d.at, DeepSounds.DOME_DOWN, SoundCategory.BLOCKS, 1.2F, 1.0F);
        return true;
    }

    // ---- passages
    /** From the dome one looks out of to the nearest other in front of one. Null if done; otherwise why not. */
    public static String lead(ServerPlayerEntity player, BlockPos on) {
        ServerWorld world = player.getServerWorld();
        Ocean ocean = Ocean.at(on.getX());
        Dome from = at(world, on);
        if (from == null || ocean == null) {
            return "message.dreamrift.deep.passage.where";
        }
        Dome best = null;
        double nearest = Double.MAX_VALUE;
        net.minecraft.util.math.Vec3d look = player.getRotationVec(1.0F);
        for (Dome d : ocean.domes) {
            double vx = d.at.getX() - from.at.getX(), vz = d.at.getZ() - from.at.getZ(), l = Math.sqrt(vx * vx + vz * vz);
            if (d != from && l <= PASSAGE_REACHES && Math.abs(d.at.getY() - from.at.getY()) <= l / 3.0 && (vx * look.x + vz * look.z) / l > 0.6 && l < nearest) {
                nearest = l;
                best = d;
            }
        }
        if (best == null) {
            return "message.dreamrift.deep.passage.none";
        }
        if (from.ways.contains(best.at)) {
            return build(world, from, best, true);                            // mended, if something has been at it
        }
        String no = build(world, from, best, false);
        if (no == null) {
            from.ways.add(best.at);
            best.ways.add(from.at);
            Ocean.dirty();
        }
        return no;
    }

    /** Lays the passage from one to the other, or what is missing of it. */
    private static String build(ServerWorld world, Dome a, Dome b, boolean mend) {
        List<BlockPos> spots = new ArrayList<>();
        List<BlockState> states = new ArrayList<>();
        BlockPos lo = new BlockPos(Math.min(a.at.getX(), b.at.getX()) - 3, Math.min(a.at.getY(), b.at.getY()) - 2, Math.min(a.at.getZ(), b.at.getZ()) - 3);
        BlockPos hi = new BlockPos(Math.max(a.at.getX(), b.at.getX()) + 3, Math.max(a.at.getY(), b.at.getY()) + 4, Math.max(a.at.getZ(), b.at.getZ()) + 3);
        double vx = b.at.getX() - a.at.getX(), vz = b.at.getZ() - a.at.getZ(), l = vx * vx + vz * vz;
        for (BlockPos q : BlockPos.iterate(lo, hi)) {
            double t = ((q.getX() - a.at.getX()) * vx + (q.getZ() - a.at.getZ()) * vz) / l;
            if (t < 0.0 || t > 1.0) {
                continue;
            }
            double x = a.at.getX() + vx * t - q.getX(), z = a.at.getZ() + vz * t - q.getZ(), r = Math.sqrt(x * x + z * z);
            int y = q.getY() - (int)Math.round(a.at.getY() + (b.at.getY() - a.at.getY()) * t);
            boolean room = r < 1.05 && y >= 0 && y <= 2, shell = !room && r < 2.1 && y >= -1 && y <= 3 && !(y == 3 && r > 1.05);
            int in = Math.max(a.part(q), b.part(q));
            if (in == 2 || !room && (!shell || in == 1)) {
                continue;
            }
            BlockPos p = q.toImmutable();
            BlockState there = world.getBlockState(p);
            boolean own = there.isOf(DeepThings.GLASS) || there.isOf(DeepThings.COPPER_PLATING) || there.isOf(DeepThings.BRASS_PLATING);
            if (!gives(world, p) && y >= 0 && in == 0 && !own && !there.isOf(DeepThings.SILT) && !there.isOf(DeepThings.PALE_SILT) && !there.isOf(DeepThings.SOD)) {
                return "message.dreamrift.deep.passage.blocked";
            }
            spots.add(p);
            states.add((room ? Blocks.CAVE_AIR : y == -1 ? DeepThings.BRASS_PLATING : (int)Math.round(t * Math.sqrt(l)) % 4 == 0 ? DeepThings.COPPER_PLATING : DeepThings.GLASS).getDefaultState());
        }
        int laid = 0;
        for (int i = 0; i < spots.size(); i++) {
            if (world.getBlockState(spots.get(i)) != states.get(i)) {
                world.setBlockState(spots.get(i), states.get(i), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                laid++;
            }
        }
        if (mend && laid == 0) {
            return "message.dreamrift.deep.passage.whole";
        }
        world.playSound(null, a.at, DeepSounds.PASSAGE, SoundCategory.BLOCKS, 1.0F, 1.0F);
        return null;
    }

    private static void cutWay(ServerWorld world, Ocean ocean, BlockPos a, BlockPos b) {
        Dome da = null, db = null;
        for (Dome d : ocean.domes) {
            da = d.at.equals(a) ? d : da;
            db = d.at.equals(b) ? d : db;
        }
        if (da == null || db == null) {
            return;
        }
        for (BlockPos q : BlockPos.iterate(Math.min(a.getX(), b.getX()) - 3, Math.min(a.getY(), b.getY()) - 1, Math.min(a.getZ(), b.getZ()) - 3, Math.max(a.getX(), b.getX()) + 3, Math.max(a.getY(), b.getY()) + 4,
            Math.max(a.getZ(), b.getZ()) + 3)) {
            BlockState s = world.getBlockState(q);
            if (off(a, b, q) < 2.2 && (s.isOf(DeepThings.GLASS) || s.isOf(DeepThings.COPPER_PLATING) || s.isOf(DeepThings.BRASS_PLATING) || s.isOf(Blocks.CAVE_AIR))) {
                if (da.part(q) == 0 && db.part(q) == 0) {
                    world.setBlockState(q, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                } else if (da.part(q) == 1 || db.part(q) == 1) {
                    // the wall is whole again, as it was before anything was led through it
                    world.setBlockState(q, what(da.part(q) == 1 ? da : db, q, 1, Direction.UP), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                }
            }
        }
        da.ways.remove(b);
        db.ways.remove(a);
        Ocean.dirty();
    }

    /** Something with scissors has got at the glass of a passage: a pane is gone, and the water is in it about there until it is mended. */
    public static boolean snip(ServerWorld world, BlockPos pos) {
        Ocean ocean = Ocean.at(pos.getX());
        if (ocean == null || !world.getBlockState(pos).isOf(DeepThings.GLASS) || at(world, pos) != null) {
            return false;
        }
        world.setBlockState(pos, Blocks.AIR.getDefaultState());
        for (BlockPos p : BlockPos.iterate(pos.add(-2, -2, -2), pos.add(2, 2, 2))) {
            if (world.getBlockState(p).isOf(Blocks.CAVE_AIR) && at(world, p) == null) {
                world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS);
            }
        }
        world.playSound(null, pos, DeepSounds.TAILOR_SNIP, SoundCategory.BLOCKS, 1.0F, 0.8F);
        return true;
    }

    /** The glass of a passage near here, for those who look for something to cut. */
    public static BlockPos glassNear(ServerWorld world, BlockPos at, int reach) {
        Ocean ocean = Ocean.at(at.getX());
        if (ocean != null) {
            for (Dome a : ocean.domes) {
                for (BlockPos b : a.ways) {
                    BlockPos mid = new BlockPos((a.at.getX() + b.getX()) / 2, (a.at.getY() + b.getY()) / 2 + 3, (a.at.getZ() + b.getZ()) / 2);
                    if (mid.isWithinDistance(at, reach)) {
                        for (BlockPos p : BlockPos.iterate(mid.add(-3, -2, -3), mid.add(3, 0, 3))) {
                            if (world.getBlockState(p).isOf(DeepThings.GLASS) && at(world, p) == null) {
                                return p.toImmutable();
                            }
                        }
                    }
                }
            }
        }
        return null;
    }
}
