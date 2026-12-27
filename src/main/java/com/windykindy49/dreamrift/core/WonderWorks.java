package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.core.Wonders.Active;
import com.windykindy49.dreamrift.core.Wonders.Wonder;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import com.windykindy49.dreamrift.world.Build;
import com.windykindy49.dreamrift.world.Build.Sketch;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CandleBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.SnowBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.TropicalFishEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** What of the wonders of a dream is built, and the rules of those that something comes of. */
final class WonderWorks {
    /** What stands in a room and may be wondered at in the ordinary way of things. */
    private static final Block[] DOORS = {Blocks.OAK_DOOR, Blocks.SPRUCE_DOOR, Blocks.DARK_OAK_DOOR, Blocks.CHERRY_DOOR, Blocks.ACACIA_DOOR, Blocks.WARPED_DOOR};
    private static final Block[] BEDS = {Blocks.WHITE_BED, Blocks.LIGHT_BLUE_BED, Blocks.PINK_BED, Blocks.YELLOW_BED, Blocks.LIME_BED, Blocks.PURPLE_BED, Blocks.RED_BED, Blocks.CYAN_BED};
    /** How far down one may look, in degrees, and still be carried by the air. */
    static final float LOOKS_DOWN = 42.0F;

    private static final Map<UUID, Integer> PASSED = new HashMap<>();
    private static final Map<UUID, List<BlockPos>> AIR = new HashMap<>();
    private static final Map<UUID, Integer> WAITS = new HashMap<>();

    private WonderWorks() {
    }

    // ------------------------------------------------------------------------------------------------ building

    /** Puts one down, or finds a place for one that is only seen; null if this dream has no room for it. */
    static Active build(Wonder w, DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, BlockPos o, List<BlockPos> centre, double[] angle, Random random) {
        NbtCompound data = new NbtCompound();
        BlockPos at = o;
        switch (w) {
            case DOOR_PAIR -> {
                BlockPos a = near(plan, centre, o, 2.6, 7.0, random);
                BlockPos b = far(plan, o, 15.0, random);
                if (a == null) {
                    return null;
                }
                if (b == null) {
                    List<BlockPos> spots = islet(plan, o, centre, angle, 26, 3, Blocks.MOSS_BLOCK.getDefaultState(), true, random);
                    b = spots.get(0);
                }
                Block door = DOORS[random.nextInt(DOORS.length)];
                Direction fa = facing(o, a), fb = facing(o, b);
                door(plan, a, door, fa);
                door(plan, b, door, fb);
                at = a;
                data.putLong("b", b.asLong());
                data.putInt("fa", fa.getHorizontal());
                data.putInt("fb", fb.getHorizontal());
            }
            case STAIR_HOME -> {
                List<BlockPos> spots = islet(plan, o, centre, angle, 27, 4, Blocks.MOSS_BLOCK.getDefaultState(), true, random);
                BlockPos foot = middle(spots);
                at = stair(plan, foot, random);
                data.putLong("home", o.asLong());
            }
            case SMALL_HOUSE -> {
                List<BlockPos> spots = islet(plan, o, centre, angle, 24, 5, Blocks.MOSS_BLOCK.getDefaultState(), true, random);
                at = middle(spots);
                // a low table one bends over, and cushions about it
                Sketch s = new Sketch();
                for (int dz = -1; dz <= 1; dz++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        s.set(dx, 0, dz, Build.slab(Blocks.DARK_OAK_SLAB, false));
                    }
                }
                s.set(0, 0, 3, Blocks.PURPLE_CARPET).set(3, 0, 0, Blocks.MAGENTA_CARPET).set(-3, 0, 0, Blocks.BLUE_CARPET).set(0, 0, -3, Blocks.PURPLE_CARPET);
                s.set(3, 0, 3, Blocks.LANTERN).set(-3, 0, -3, Blocks.POTTED_ALLIUM);
                put(plan, at, s);
            }
            case GREAT_TABLE -> at = greatTable(plan, o, centre, angle, random);
            case AIR_WALK -> {
                BlockPos from = brink(plan, o, random);
                if (from == null) {
                    return null;
                }
                double a = Math.atan2(from.getZ() - o.getZ(), from.getX() - o.getX());
                BlockPos to = null;
                for (int k = 0; k < 9 && to == null; k++) {
                    double turn = a + (k + 1) / 2 * 0.28 * (k % 2 == 0 ? 1 : -1);
                    BlockPos t = from.add((int)Math.round(Math.cos(turn) * 17.0), 0, (int)Math.round(Math.sin(turn) * 17.0));
                    if (clear(plan, t, 5) && Math.hypot(t.getX() - o.getX(), t.getZ() - o.getZ()) < DreamWorld.EDGE - 6) {
                        to = t;
                    }
                }
                if (to == null) {
                    return null;
                }
                List<BlockPos> spots = new ArrayList<>();
                ground(plan, to, 3, Blocks.MOSS_BLOCK.getDefaultState(), spots);
                plan.set(to.down(), ModBlocks.DREAM_LODE.getDefaultState());
                plan.set(to.add(1, -1, 1), ModBlocks.DREAM_LODE.getDefaultState());
                plan.set(to.add(-1, 0, 1), Blocks.CANDLE.getDefaultState().with(CandleBlock.CANDLES, 3).with(CandleBlock.LIT, true));
                for (int k = 0; k < 3; k++) {
                    DreamWorld.mote(plan, Vec3d.ofBottomCenter(to).add(random.nextDouble() * 2.0 - 1.0, 1.0 + random.nextDouble(), random.nextDouble() * 2.0 - 1.0));
                }
                at = from;
                data.putLong("b", to.asLong());
            }
            case WATER_BALL -> {
                // it hangs over ground, so low that one can walk into it
                BlockPos under = null;
                for (int k = 0; k < 40 && under == null; k++) {
                    BlockPos p = near(plan, plan.spots, o, 9.0, 40.0, random);
                    if (p == null) {
                        break;
                    }
                    boolean room = true;
                    for (BlockPos q : BlockPos.iterate(p.add(-4, 1, -4), p.add(4, 8, 4))) {
                        room &= plan.world.getBlockState(q).isAir();
                    }
                    under = room ? p : null;
                }
                if (under == null) {
                    under = middle(islet(plan, o, centre, angle, 26, 5, Blocks.MOSS_BLOCK.getDefaultState(), true, random));
                }
                at = under.up(4);
                for (BlockPos p : BlockPos.iterate(at.add(-4, -4, -4), at.add(4, 4, 4))) {
                    if (p.getSquaredDistance(at) <= 11.5 && plan.world.getBlockState(p).isAir()) {
                        plan.set(p.toImmutable(), ModBlocks.WONDER_WATER.getDefaultState());
                    }
                }
                plan.box(at.add(-4, -4, -4), at.add(4, 4, 4));
                for (int k = 0; k < 5; k++) {
                    TropicalFishEntity fish = EntityType.TROPICAL_FISH.create(plan.world);
                    NbtCompound nbt = new NbtCompound();
                    fish.writeCustomDataToNbt(nbt);
                    nbt.putInt("Variant", random.nextInt(2) | random.nextInt(6) << 8 | random.nextInt(16) << 16 | random.nextInt(16) << 24);
                    fish.readCustomDataFromNbt(nbt);
                    fish.refreshPositionAndAngles(at.getX() + 0.5 + random.nextDouble() * 2.0 - 1.0, at.getY() + 0.5, at.getZ() + 0.5 + random.nextDouble() * 2.0 - 1.0, random.nextFloat() * 360.0F, 0.0F);
                    fish.setPersistent();
                    plan.world.spawnEntity(fish);
                }
            }
            case LIGHT_COLUMN -> {
                BlockPos foot = near(plan, plan.spots, o, 7.0, 34.0, random);
                if (foot == null) {
                    return null;
                }
                at = foot;
                int up = 17;
                for (BlockPos p : BlockPos.iterate(foot, foot.up(up + 5))) {
                    if (!plan.world.getBlockState(p).isAir()) {
                        return null;
                    }
                }
                Sketch s = new Sketch();
                for (int dz = -4; dz <= 4; dz++) {
                    for (int dx = -4; dx <= 4; dx++) {
                        if (Build.round(dx, dz, 3.6) && !Build.round(dx, dz, 1.2)) {
                            s.set(dx, up, dz, Build.rim(dx, dz, 3.6) && (dx + dz & 1) == 0 ? null : ModBlocks.CLOUD_WOOL.getDefaultState());
                        }
                    }
                }
                s.set(3, up + 1, 0, ModBlocks.SLEEP_GRASS).set(-2, up + 1, -2, Blocks.WHITE_CANDLE.getDefaultState().with(CandleBlock.LIT, true));
                put(plan, foot, s);
                plan.box(foot.add(-4, up, -4), foot.add(4, up + 1, 4));
                for (int k = 0; k < 4; k++) {
                    double turn = k * Math.PI / 2.0 + 0.7;
                    DreamWorld.mote(plan, Vec3d.ofBottomCenter(foot.up(up + 1)).add(Math.cos(turn) * 2.6, 0.9, Math.sin(turn) * 2.6));
                }
                data.putInt("up", up);
            }
            case BED_FIELD -> {
                List<BlockPos> spots = islet(plan, o, centre, angle, 31, 7, Blocks.GRASS_BLOCK.getDefaultState(), true, random);
                at = middle(spots);
                List<BlockPos> heads = new ArrayList<>();
                for (int row = -1; row <= 1; row++) {
                    for (int n = -1; n <= 1; n++) {
                        BlockPos head = at.add(n * 4, 0, row * 4 - (row == 0 ? 0 : row));
                        BlockPos foot = head.offset(Direction.SOUTH);
                        if (plan.world.getBlockState(head.down()).isSolidBlock(plan.world, head.down()) && plan.world.getBlockState(foot.down()).isSolidBlock(plan.world, foot.down())) {
                            BlockState bed = BEDS[random.nextInt(BEDS.length)].getDefaultState().with(BedBlock.FACING, Direction.NORTH);
                            plan.set(head, bed.with(BedBlock.PART, BedPart.HEAD));
                            plan.set(foot, bed.with(BedBlock.PART, BedPart.FOOT));
                            heads.add(head);
                        }
                    }
                }
                if (heads.isEmpty()) {
                    return null;
                }
                for (int k = 0; k < 5; k++) {
                    BlockPos p = at.add(k % 2 == 0 ? 2 : -2, 0, k * 2 - 4);
                    if (plan.world.getBlockState(p).isAir() && plan.world.getBlockState(p.down()).isSolidBlock(plan.world, p.down())) {
                        plan.set(p, Blocks.LANTERN.getDefaultState());
                    }
                }
                data.putLong("asleep", heads.get(random.nextInt(heads.size())).asLong());
            }
            case PARLOUR -> at = parlour(plan, o, centre, angle, random);
            case SWING -> {
                List<BlockPos> spots = islet(plan, o, centre, angle, 25, 4, Blocks.MOSS_BLOCK.getDefaultState(), true, random);
                at = middle(spots);
                com.windykindy49.dreamrift.entity.SwingEntity swing = com.windykindy49.dreamrift.registry.ModEntities.WONDER_SWING.create(plan.world);
                swing.hang(at, (float)Math.toDegrees(Math.atan2(at.getZ() - o.getZ(), at.getX() - o.getX())) - 90.0F);
                plan.world.spawnEntity(swing);
            }
            case MUSIC_FAR -> {
                List<BlockPos> spots = islet(plan, o, centre, angle, 37, 3, Blocks.MOSS_BLOCK.getDefaultState(), true, random);
                at = middle(spots);
                plan.set(at, Blocks.STRIPPED_CHERRY_LOG.getDefaultState());
                plan.set(at.up(), ModBlocks.MUSIC_BOX.getDefaultState());
                at = at.up();
            }
            case RED_THREAD -> {
                List<BlockPos> way = thread(plan, o, centre, random);
                if (way == null) {
                    return null;
                }
                data.putLongArray("way", way.stream().mapToLong(BlockPos::asLong).toArray());
                at = way.get(way.size() - 1);
            }
            case BACK_TURNED -> {
                BlockPos sits = brink(plan, o, random);
                if (sits == null) {
                    return null;
                }
                at = sits;
                data.putFloat("yaw", (float)Math.toDegrees(Math.atan2(sits.getZ() - o.getZ(), sits.getX() - o.getX())) - 90.0F);
            }
            case PET_SPEAKS -> {
                // (only where a pet has come along)
                if (plan.world.getEntitiesByClass(TameableEntity.class, new Box(o).expand(12.0), t -> t.getCommandTags().contains(DreamLife.PET)).isEmpty()) {
                    return null;
                }
            }
            case CROWD -> {
                BlockPos spot = near(plan, plan.spots, o, 9.0, 40.0, random);
                if (spot == null) {
                    return null;
                }
                at = spot;
                // they stand about it wherever one can stand, all with their faces to it
                List<Long> who = new ArrayList<>();
                List<BlockPos> about = new ArrayList<>(plan.spots);
                Collections.shuffle(about, random);
                for (BlockPos p : about) {
                    double q = p.getSquaredDistance(spot);
                    if (q >= 6.0 && q <= 81.0 && who.size() < 14 && Math.abs(p.getY() - spot.getY()) < 4 && stands(plan, p) && p.getSquaredDistance(o) > 5.0) {
                        boolean apart = true;
                        for (long w1 : who) {
                            apart &= BlockPos.fromLong(w1).getSquaredDistance(p) >= 2.0;
                        }
                        if (apart) {
                            who.add(p.asLong());
                        }
                    }
                }
                if (who.size() < 5) {
                    return null;
                }
                plan.set(spot.down(), ModBlocks.DREAM_LODE.getDefaultState());
                data.putLongArray("who", who);
            }
            case STAR_FELL -> {
                at = near(plan, plan.spots, o, 5.0, 26.0, random);
                if (at == null) {
                    return null;
                }
                data.putInt("falls", 900 + random.nextInt(1800));
            }
            case SNOW_TREE -> {
                List<BlockPos> spots = islet(plan, o, centre, angle, 25, 4, Blocks.SNOW_BLOCK.getDefaultState(), true, random);
                at = middle(spots);
                Sketch s = new Sketch();
                s.post(0, 0, 0, 6, Blocks.BIRCH_LOG.getDefaultState());
                BlockState leaf = Blocks.SPRUCE_LEAVES.getDefaultState().with(Properties.PERSISTENT, true);
                for (int y = 3; y <= 7; y++) {
                    double wide = y == 3 || y == 6 ? 2.0 : y == 7 ? 1.1 : 2.7;
                    for (int dz = -3; dz <= 3; dz++) {
                        for (int dx = -3; dx <= 3; dx++) {
                            if (Math.hypot(dx, dz) <= wide && (dx != 0 || dz != 0 || y > 5) && (Math.hypot(dx, dz) < wide - 0.6 || random.nextInt(4) > 0)) {
                                s.set(dx, y, dz, leaf);
                            }
                        }
                    }
                }
                // snow on every leaf that has the sky over it
                for (int dz = -3; dz <= 3; dz++) {
                    for (int dx = -3; dx <= 3; dx++) {
                        for (int y = 8; y >= 3; y--) {
                            if (s.has(dx, y, dz)) {
                                s.set(dx, y + 1, dz, Blocks.SNOW.getDefaultState().with(SnowBlock.LAYERS, 1 + random.nextInt(2)));
                                break;
                            }
                        }
                    }
                }
                put(plan, at, s);
                for (BlockPos p : spots) {
                    if (plan.world.getBlockState(p).isAir() && random.nextInt(3) > 0) {
                        plan.set(p, Blocks.SNOW.getDefaultState().with(SnowBlock.LAYERS, 1 + random.nextInt(2)));
                    }
                }
            }
            case FISH_AIR -> {
                BlockPos spot = near(plan, plan.spots, o, 6.0, 40.0, random);
                at = spot == null ? o : spot;
            }
            case MOTH_SHAPE, WORDS -> {
                // what they form is to be read against the sky: they are out over the mist, before the edge of some ground
                BlockPos from = brink(plan, o, random);
                double a = from == null ? angle[0] + 0.3 : Math.atan2(from.getZ() - o.getZ(), from.getX() - o.getX());
                BlockPos foot = from == null ? o : from;
                at = null;
                for (int k = 0; k < 9 && at == null; k++) {
                    double turn = a + (k + 1) / 2 * 0.3 * (k % 2 == 0 ? 1 : -1);
                    BlockPos p = foot.add((int)Math.round(Math.cos(turn) * 9.0), -1, (int)Math.round(Math.sin(turn) * 9.0));
                    if (clear(plan, p.up(3), 5)) {
                        at = p;
                    }
                }
                if (at == null) {
                    at = o.add((int)Math.round(Math.cos(a) * 12.0), 9, (int)Math.round(Math.sin(a) * 12.0));
                }
            }
            case WAVE_SELF -> {
                // (its shore is only seen, not built: it lies where nothing that is built stands)
                for (int k = 0; k < 40; k++) {
                    double a = angle[0] + 0.4 + k * 0.42, out = 47.0 + k / 15 * 9.0;
                    at = o.add((int)Math.round(Math.cos(a) * out), 1, (int)Math.round(Math.sin(a) * out));
                    if (clear(plan, at, 7)) {
                        break;
                    }
                }
            }
            default -> {
            }
        }
        return new Active(w, at.toImmutable(), random.nextLong(), data);
    }

    // ---- ground to build on

    /** An islet of its own out in the ring about the room, joined to it by a path. The spots one can stand on, the middle one first. */
    private static List<BlockPos> islet(DreamWorld.Plan plan, BlockPos o, List<BlockPos> centre, double[] angle, int far, int r, BlockState top, boolean joined, Random random) {
        BlockPos at = null;
        for (int k = 0; k < 14 && at == null; k++) {
            double a = angle[0] + k * 0.42;
            BlockPos p = o.add((int)Math.round(Math.cos(a) * far), random.nextInt(5) - 2, (int)Math.round(Math.sin(a) * far));
            if (clear(plan, p, r + 2)) {
                at = p;
                angle[0] = a + 0.75;
            }
        }
        if (at == null) {
            // (the ring is taken: farther out, wherever nothing is yet)
            at = DreamWorld.berth(plan, o, angle[0], far, 0, r + 1, 5, 7, joined);
            angle[0] = Math.atan2(at.getZ() - o.getZ(), at.getX() - o.getX()) + 0.75;
        }
        List<BlockPos> spots = new ArrayList<>();
        ground(plan, at, r, top, spots);
        if (joined) {
            DreamWorld.bridgeTo(plan, centre, spots);
        }
        plan.spots.addAll(spots);
        return spots;
    }

    /** A round of ground with the roots of an island under it; {@code at} is where one stands in its middle. */
    private static void ground(DreamWorld.Plan plan, BlockPos at, int r, BlockState top, List<BlockPos> spots) {
        plan.begin();
        spots.add(at);
        int low = 0;
        for (int dz = -r; dz <= r; dz++) {
            for (int dx = -r; dx <= r; dx++) {
                double far = Math.sqrt(dx * dx + dz * dz);
                if (far > r + 0.4) {
                    continue;
                }
                int deep = 1 + (int)Math.round((r - far) * 0.8);
                for (int k = 1; k <= deep + 1; k++) {
                    plan.set(at.add(dx, -k, dz), k == 1 ? top : k == deep + 1 && far > r - 1.6 ? ModBlocks.CLOUD_WOOL.getDefaultState() : ModBlocks.DREAMSTONE.getDefaultState());
                }
                low = Math.max(low, deep + 1);
                if ((dx != 0 || dz != 0) && far <= r - 0.6) {
                    spots.add(at.add(dx, 0, dz));
                }
            }
        }
        plan.box(at.add(-r, -low, -r), at.add(r, 12, r));
    }

    private static BlockPos middle(List<BlockPos> spots) {
        return spots.get(0);
    }

    /** Whether nothing stands within this reach of a spot, up or down. */
    private static boolean clear(DreamWorld.Plan plan, BlockPos at, int r) {
        for (BlockPos p : BlockPos.iterate(at.add(-r, -5, -r), at.add(r, 7, r))) {
            if (!plan.world.getBlockState(p).isAir()) {
                return false;
            }
        }
        return true;
    }

    /** Where one can get to on foot in the dream that is being laid out: what has to be come up to is not put anywhere else. */
    static java.util.Set<BlockPos> walked;

    private static boolean stands(DreamWorld.Plan plan, BlockPos p) {
        return plan.world.getBlockState(p).isAir() && plan.world.getBlockState(p.up()).isAir() && plan.world.getBlockState(p.down()).isSolidBlock(plan.world, p.down())
            && !(plan.world.getBlockState(p.down()).getBlock() instanceof BedBlock) && (walked == null || walked.contains(p));
    }

    private static BlockPos near(DreamWorld.Plan plan, List<BlockPos> of, BlockPos o, double least, double most, Random random) {
        List<BlockPos> fit = new ArrayList<>();
        for (BlockPos p : of) {
            double q = p.getSquaredDistance(o);
            if (q >= least * least && q <= most * most && stands(plan, p)) {
                fit.add(p);
            }
        }
        return fit.isEmpty() ? null : fit.get(random.nextInt(fit.size()));
    }

    private static BlockPos far(DreamWorld.Plan plan, BlockPos o, double least, Random random) {
        return near(plan, plan.spots, o, least, 60.0, random);
    }

    /** A spot at the very edge of some ground, with nothing before it, away from the middle of the dream. */
    private static BlockPos brink(DreamWorld.Plan plan, BlockPos o, Random random) {
        List<BlockPos> order = new ArrayList<>(plan.spots);
        Collections.shuffle(order, random);
        for (BlockPos p : order) {
            double dx = p.getX() - o.getX(), dz = p.getZ() - o.getZ(), l = Math.hypot(dx, dz);
            if (l < 3.0 || l > 34.0 || !stands(plan, p)) {
                continue;
            }
            // (nothing before it from the feet up, and a step further out nothing under it either; and it is not in a house)
            boolean open = plan.world.getBlockState(p.up(2)).isAir() && plan.world.getBlockState(p.up(3)).isAir();
            for (int k = 1; k <= 7 && open; k++) {
                BlockPos q = p.add((int)Math.round(dx / l * k), 0, (int)Math.round(dz / l * k));
                for (int y = k == 1 ? 0 : -4; y <= 4 && open; y++) {
                    open = plan.world.getBlockState(q.up(y)).isAir();
                }
            }
            if (open) {
                return p;
            }
        }
        return null;
    }

    private static Direction facing(BlockPos o, BlockPos p) {
        return Direction.getFacing(p.getX() - o.getX() + 0.01, 0.0, p.getZ() - o.getZ());
    }

    private static void put(DreamWorld.Plan plan, BlockPos at, Sketch s) {
        s.each((p, state) -> plan.set(at.add(p), state));
    }

    private static void door(DreamWorld.Plan plan, BlockPos at, Block door, Direction facing) {
        BlockState s = door.getDefaultState().with(DoorBlock.FACING, facing);
        plan.set(at, s.with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        plan.set(at.up(), s.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    /** A stair that winds up about a post into a small cloud with a hole in it. Returns the middle of the hole. */
    private static BlockPos stair(DreamWorld.Plan plan, BlockPos foot, Random random) {
        Sketch s = new Sketch();
        int high = 15;
        int[][] round = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}};
        s.post(0, 0, 0, high, Blocks.CHERRY_FENCE.getDefaultState());
        for (int k = 0; k < high * 2 - 1; k++) {
            int[] p = round[k % 8];
            s.set(p[0], k / 2, p[1], Build.slab(Blocks.CHERRY_SLAB, k % 2 == 1));
        }
        int[] last = round[(high * 2 - 2) % 8];
        for (int dz = -4; dz <= 4; dz++) {
            for (int dx = -4; dx <= 4; dx++) {
                boolean well = Math.abs(dx) <= 1 && Math.abs(dz) <= 1;
                if (Build.round(dx, dz, 3.4) && !well) {
                    s.set(dx, high - 1, dz, ModBlocks.CLOUD_WOOL.getDefaultState());
                }
            }
        }
        // the hole lies away from where the stair comes up
        int hx = last[0] == 0 ? 3 : -last[0] * 3, hz = -last[1] * 3;
        for (int dz = -1; dz <= 1; dz++) {
            for (int dx = -1; dx <= 1; dx++) {
                s.add(hx + dx, high - 1, hz + dz, ModBlocks.CLOUD_WOOL.getDefaultState());
                if (Math.abs(dx) + Math.abs(dz) == 2) {
                    s.set(hx + dx, high, hz + dz, Blocks.CHERRY_FENCE.getDefaultState());
                }
            }
        }
        s.clear(hx, high - 1, hz);
        s.set(hx + 1, high + 1, hz + 1, Blocks.LANTERN);
        put(plan, foot, s);
        plan.box(foot.add(-6, 0, -6), foot.add(6, high + 3, 6));
        return foot.add(hx, high - 1, hz);
    }

    /** A table and a chair for someone eight times as large, with what was left on it: a candle, a cup that steams, a book lying open. */
    private static BlockPos greatTable(DreamWorld.Plan plan, BlockPos o, List<BlockPos> centre, double[] angle, Random random) {
        List<BlockPos> spots = islet(plan, o, centre, angle, 34, 9, Blocks.GRASS_BLOCK.getDefaultState(), true, random);
        BlockPos at = middle(spots);
        Sketch s = new Sketch();
        BlockState leg = Blocks.STRIPPED_SPRUCE_LOG.getDefaultState(), top = Blocks.SPRUCE_PLANKS.getDefaultState();
        int high = 9;
        for (int[] c : new int[][]{{-5, -4}, {4, -4}, {-5, 3}, {4, 3}}) {
            for (int y = 0; y < high; y++) {
                s.set(c[0], y, c[1], leg).set(c[0] + 1, y, c[1], leg).set(c[0], y, c[1] + 1, leg).set(c[0] + 1, y, c[1] + 1, leg);
            }
        }
        for (int dz = -5; dz <= 5; dz++) {
            for (int dx = -6; dx <= 6; dx++) {
                boolean rim = Math.abs(dz) == 5 || Math.abs(dx) == 6;
                s.set(dx, high, dz, rim ? Build.slab(Blocks.SPRUCE_SLAB, true) : top);
                if (Math.abs(dz) == 4 && Math.abs(dx) < 4 || Math.abs(dx) == 5 && Math.abs(dz) < 3) {
                    s.set(dx, high - 1, dz, Build.slab(Blocks.SPRUCE_SLAB, true));
                }
            }
        }
        // the way up: the rungs of a ladder on one leg
        for (int y = 0; y <= high; y++) {
            s.set(-6, y, 3, Blocks.LADDER.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.WEST));
        }
        s.clear(-6, high, 3);
        s.set(-6, high, 3, Blocks.LADDER.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.WEST));
        // the candle, burnt down aslant, and its flame
        for (int y = 1; y <= 4; y++) {
            for (int dz = 0; dz < 2; dz++) {
                for (int dx = 0; dx < 2; dx++) {
                    if (y < 4 || dx == 1) {
                        s.set(3 + dx, high + y, -3 + dz, y == 4 && dz == 1 ? Build.slab(Blocks.SMOOTH_QUARTZ_SLAB, false) : Blocks.CALCITE.getDefaultState());
                    }
                }
            }
        }
        s.set(3, high + 4, -3, Blocks.BLACKSTONE_WALL).set(3, high + 5, -3, Blocks.OCHRE_FROGLIGHT).set(3, high + 6, -3, ModBlocks.DREAM_FLAME);
        s.set(5, high + 1, -3, Build.slab(Blocks.SMOOTH_QUARTZ_SLAB, false)).set(3, high + 1, -4, Build.slab(Blocks.SMOOTH_QUARTZ_SLAB, false)).set(5, high + 1, -2, Blocks.WHITE_CARPET);
        // the cup, four wide, with a handle, on its saucer; it is still warm
        for (int dz = -2; dz <= 3; dz++) {
            for (int dx = -2; dx <= 3; dx++) {
                boolean corner = (dx == -2 || dx == 3) && (dz == -2 || dz == 3), wall = dx == -1 || dx == 2 || dz == -1 || dz == 2, in = dx >= -1 && dx <= 2 && dz >= -1 && dz <= 2, post = (dx == -1 || dx == 2) && (dz == -1 || dz == 2);
                if (!corner && !in) {
                    s.set(-3 + dx, high + 1, -2 + dz, Build.slab(Blocks.SMOOTH_QUARTZ_SLAB, false));
                } else if (in && !post) {
                    s.set(-3 + dx, high + 1, -2 + dz, wall ? Blocks.WHITE_CONCRETE : Blocks.BROWN_CONCRETE_POWDER);
                    if (wall) {
                        s.set(-3 + dx, high + 2, -2 + dz, Blocks.WHITE_CONCRETE).set(-3 + dx, high + 3, -2 + dz, Blocks.LIGHT_BLUE_CONCRETE);
                    }
                } else if (in) {
                    s.set(-3 + dx, high + 1, -2 + dz, Build.slab(Blocks.SMOOTH_QUARTZ_SLAB, false));
                }
            }
        }
        for (int dz = 0; dz <= 1; dz++) {
            s.set(-3, high + 2, -2 + dz, Blocks.BROWN_CONCRETE_POWDER).set(-2, high + 2, -2 + dz, Blocks.BROWN_CONCRETE_POWDER);
        }
        s.set(-5, high + 3, -2, Blocks.WHITE_CONCRETE).set(-6, high + 3, -2, Blocks.QUARTZ_STAIRS.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.EAST)).set(-6, high + 2, -2, Blocks.WHITE_CONCRETE);
        // the book
        for (int dz = 0; dz < 4; dz++) {
            for (int dx = -1; dx <= 3; dx++) {
                s.set(1 + dx, high + 1, 1 + dz, Build.slab(dx == 1 ? Blocks.CUT_SANDSTONE_SLAB : Blocks.SMOOTH_QUARTZ_SLAB, false));
            }
        }
        // the chair, half pushed away
        for (int[] c : new int[][]{{-2, 7}, {2, 7}, {-2, 10}, {2, 10}}) {
            s.post(c[0], 0, c[1], 5, leg);
        }
        for (int dz = 7; dz <= 10; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                s.set(dx, 5, dz, top);
            }
        }
        for (int y = 6; y <= 12; y++) {
            for (int dx = -2; dx <= 2; dx++) {
                if (Math.abs(dx) == 2 || y == 8 || y == 11 || y == 12) {
                    s.set(dx, y, 10, y == 12 && Math.abs(dx) == 2 ? null : Math.abs(dx) == 2 ? leg : top);
                }
            }
        }
        put(plan, at, s);
        plan.box(at.add(-8, 0, -8), at.add(8, high + 8, 11));
        for (int k = 0; k < 5; k++) {
            DreamWorld.mote(plan, Vec3d.ofBottomCenter(at.up(high + 1)).add(random.nextDouble() * 6.0 - 2.0, 1.2 + random.nextDouble(), random.nextDouble() * 6.0 - 3.0));
        }
        return at.up(high + 1);
    }

    /** A lived-in room with no walls to it. */
    private static BlockPos parlour(DreamWorld.Plan plan, BlockPos o, List<BlockPos> centre, double[] angle, Random random) {
        List<BlockPos> spots = islet(plan, o, centre, angle, 29, 6, Blocks.SPRUCE_PLANKS.getDefaultState(), true, random);
        BlockPos at = middle(spots);
        Sketch s = new Sketch();
        for (int dz = -2; dz <= 2; dz++) {
            for (int dx = -2; dx <= 2; dx++) {
                s.set(dx, 0, dz, Math.abs(dx) == 2 || Math.abs(dz) == 2 ? Blocks.RED_CARPET : Blocks.ORANGE_CARPET);
            }
        }
        s.set(-1, 0, 1, Build.stair(Blocks.MANGROVE_STAIRS, Direction.WEST, false)).set(1, 0, 2, Build.stair(Blocks.MANGROVE_STAIRS, Direction.SOUTH, false));
        s.set(0, 0, 0, Blocks.SPRUCE_FENCE).set(0, 1, 0, Blocks.SPRUCE_PRESSURE_PLATE);
        for (int x = -2; x <= 2; x++) {
            s.set(x, 0, -4, x == 0 ? Blocks.CAMPFIRE.getDefaultState() : Blocks.BRICKS.getDefaultState());
            s.set(x, 1, -4, x == 0 ? null : Blocks.BRICKS.getDefaultState());
            s.set(x, 2, -4, Build.slab(Blocks.BRICK_SLAB, false));
        }
        s.set(0, 0, -5, Blocks.BRICKS).set(0, 1, -5, Blocks.BRICKS);
        s.set(-2, 3, -4, Blocks.CANDLE.getDefaultState().with(CandleBlock.CANDLES, 2).with(CandleBlock.LIT, true)).set(1, 3, -4, Blocks.POTTED_CORNFLOWER);
        s.set(4, 0, -1, Blocks.BOOKSHELF).set(4, 1, -1, Blocks.BOOKSHELF).set(4, 0, 0, Blocks.BOOKSHELF).set(4, 1, 0, Blocks.CHISELED_BOOKSHELF.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.WEST))
            .set(4, 0, 1, Blocks.BOOKSHELF).set(4, 2, 0, Blocks.LANTERN);
        // a lamp that hangs from nothing
        s.set(0, 4, 0, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
        for (int y = 5; y < 9; y++) {
            s.set(0, y, 0, Blocks.CHAIN);
        }
        s.set(-4, 0, -1, Blocks.POTTED_FERN);
        put(plan, at, s);
        plan.box(at.add(-6, 0, -6), at.add(6, 12, 6));
        net.minecraft.entity.passive.CatEntity cat = EntityType.CAT.create(plan.world);
        cat.refreshPositionAndAngles(at.getX() + 1.5, at.getY() + 0.1, at.getZ() - 0.5, 200.0F, 0.0F);
        cat.setAiDisabled(true);
        cat.setInSleepingPose(true);
        cat.setPersistent();
        plan.world.spawnEntity(cat);
        return at;
    }

    /** The way a thread lies: from the bed over the ground and the paths to a spot far off, a point every block. */
    private static List<BlockPos> thread(DreamWorld.Plan plan, BlockPos o, List<BlockPos> centre, Random random) {
        BlockPos start = null;
        for (BlockPos p : centre) {
            if (start == null || p.getSquaredDistance(o) < start.getSquaredDistance(o)) {
                start = p;
            }
        }
        Set<BlockPos> walk = PlayerDreams.reach(plan.world, List.of(start), o);
        BlockPos end = null;
        List<BlockPos> ends = new ArrayList<>();
        for (BlockPos p : plan.spots) {
            if (walk.contains(p) && p.getSquaredDistance(o) > 18.0 * 18.0) {
                ends.add(p);
            }
        }
        if (ends.isEmpty()) {
            return null;
        }
        end = ends.get(random.nextInt(ends.size()));
        Map<BlockPos, BlockPos> from = new HashMap<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start);
        from.put(start, start);
        while (!queue.isEmpty() && !from.containsKey(end)) {
            BlockPos p = queue.poll();
            for (Direction dir : Direction.Type.HORIZONTAL) {
                for (int y = 1; y >= -3; y--) {
                    BlockPos n = p.offset(dir).up(y);
                    if (walk.contains(n) && !from.containsKey(n)) {
                        from.put(n, p);
                        queue.add(n);
                        break;
                    }
                }
            }
        }
        if (!from.containsKey(end)) {
            return null;
        }
        List<BlockPos> way = new ArrayList<>();
        for (BlockPos p = end; !p.equals(start) && way.size() < 200; p = from.get(p)) {
            way.add(p);
        }
        way.add(start);
        Collections.reverse(way);
        return way.size() < 12 ? null : way;
    }

    // ------------------------------------------------------------------------------------------------ the rules

    /** Once a tick for everyone who is in the dream. */
    static void tick(ServerWorld world, ServerPlayerEntity player, UUID host, Active a, int ticks) {
        if (player.isSpectator()) {
            return;
        }
        UUID id = player.getUuid();
        switch (a.wonder) {
            case DOOR_PAIR -> {
                int wait = PASSED.getOrDefault(id, 0);
                BlockPos b = BlockPos.fromLong(a.data.getLong("b"));
                boolean inA = in(player, a.at), inB = in(player, b);
                if (wait > 0) {
                    if (!inA && !inB || --wait == 0) {
                        PASSED.remove(id);
                    } else {
                        PASSED.put(id, wait);
                    }
                    return;
                }
                if (inA && open(world, a.at) || inB && open(world, b)) {
                    BlockPos from = inA ? a.at : b, to = inA ? b : a.at;
                    Direction ff = Direction.fromHorizontal(a.data.getInt(inA ? "fa" : "fb")), ft = Direction.fromHorizontal(a.data.getInt(inA ? "fb" : "fa"));
                    PASSED.put(id, 30);
                    swing(world, from, false);
                    swing(world, to, true);
                    float turn = ft.asRotation() - ff.asRotation();
                    // one comes out on the other side of the other door, going the way one went
                    Vec3d go = Vec3d.of(ft.getVector()).multiply(goes(player, ff) ? 0.75 : -0.75);
                    world.playSound(null, from, ModSounds.WONDER_DOOR, SoundCategory.PLAYERS, 0.8F, 1.0F);
                    player.teleport(world, to.getX() + 0.5 + go.x, to.getY(), to.getZ() + 0.5 + go.z, player.getYaw() + turn, player.getPitch());
                    world.playSound(null, to, ModSounds.WONDER_DOOR, SoundCategory.PLAYERS, 0.8F, 1.1F);
                    Wonders.met(player, a);
                }
            }
            case STAIR_HOME -> {
                double dx = player.getX() - a.at.getX() - 0.5, dz = player.getZ() - a.at.getZ() - 0.5;
                if (player.getY() < a.at.getY() - 0.4 && player.getY() > a.at.getY() - 5.0 && dx * dx + dz * dz < 2.0) {
                    BlockPos home = BlockPos.fromLong(a.data.getLong("home"));
                    int up = 2;
                    while (up < 6 && world.getBlockState(home.up(up + 2)).isAir()) {
                        up++;
                    }
                    player.teleport(world, home.getX() + 0.5, home.getY() + up, home.getZ() + 0.5, player.getYaw(), player.getPitch());
                    player.setVelocity(Vec3d.ZERO);
                    player.fallDistance = 0.0F;
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 60, 0, false, false, false));
                    world.spawnParticles(ModParticles.DREAM_DUST, home.getX() + 0.5, home.getY() + up + 1.0, home.getZ() + 0.5, 30, 0.7, 0.4, 0.7, 0.02);
                    world.playSound(null, home, ModSounds.WONDER_DOOR, SoundCategory.PLAYERS, 0.9F, 0.8F);
                    Wonders.met(player, a);
                }
            }
            case AIR_WALK -> airWalk(world, player, a);
            case BACK_TURNED -> {
                if (a.data.getBoolean("gone") || ticks % 5 != 0) {
                    return;
                }
                double q = player.squaredDistanceTo(Vec3d.ofBottomCenter(a.at));
                if (q < 100.0 && player.isSprinting() || q < 1.0) {
                    // whoever runs up to it finds nobody there
                    leave(world, host, a, false);
                } else if (q < 3.2 * 3.2) {
                    int waits = WAITS.merge(id, 1, Integer::sum);
                    if (waits > 24) {
                        WAITS.remove(id);
                        Wonders.met(player, a);
                        leave(world, host, a, true);
                    }
                } else {
                    WAITS.remove(id);
                }
            }
            case RED_THREAD -> {
                if (!a.data.getBoolean("gone") && player.squaredDistanceTo(Vec3d.ofBottomCenter(a.at)) < 2.6) {
                    a.data.putBoolean("gone", true);
                    Block.dropStack(world, a.at, new ItemStack(com.windykindy49.dreamrift.registry.ModItems.DREAM_THREAD, 2));
                    Block.dropStack(world, a.at, new ItemStack(com.windykindy49.dreamrift.registry.ModItems.DREAM, 6));
                    world.playSound(null, a.at, ModSounds.WONDER_THREAD, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    world.spawnParticles(ModParticles.DREAM_DUST, a.at.getX() + 0.5, a.at.getY() + 0.6, a.at.getZ() + 0.5, 24, 0.3, 0.3, 0.3, 0.03);
                    Wonders.met(player, a);
                    Wonders.changed(world.getServer(), host);
                }
            }
            case STAR_FELL -> {
                if (id.equals(host)) {
                    int falls = a.data.getInt("falls");
                    if (falls > 0) {
                        a.data.putInt("falls", falls - 1);
                        if (falls == 60) {
                            a.data.putBoolean("now", true);
                            Wonders.changed(world.getServer(), host);
                        }
                        if (falls == 1) {
                            world.playSound(null, a.at, ModSounds.STAR_LANDS, SoundCategory.AMBIENT, 1.6F, 1.0F);
                            world.spawnParticles(ModParticles.DREAM_DUST, a.at.getX() + 0.5, a.at.getY() + 0.3, a.at.getZ() + 0.5, 60, 0.6, 0.3, 0.6, 0.08);
                            if (!world.getBlockState(a.at.down()).isAir()) {
                                world.setBlockState(a.at.down(), ModBlocks.DREAM_LODE.getDefaultState());
                            }
                            for (int k = 0; k < 4; k++) {
                                com.windykindy49.dreamrift.entity.DreamMoteEntity mote = com.windykindy49.dreamrift.registry.ModEntities.DREAM_MOTE.create(world);
                                mote.refreshPositionAndAngles(a.at.getX() + world.random.nextDouble() * 2.0 - 0.5, a.at.getY() + 0.8 + world.random.nextDouble(), a.at.getZ() + world.random.nextDouble() * 2.0 - 0.5, 0.0F, 0.0F);
                                world.spawnEntity(mote);
                            }
                        }
                    }
                }
                if (a.data.getInt("falls") <= 0 && player.squaredDistanceTo(Vec3d.ofBottomCenter(a.at)) < 9.0) {
                    Wonders.met(player, a);
                }
            }
            case SMALL_HOUSE, MUSIC_FAR, WATER_BALL, GREAT_TABLE, PARLOUR, SNOW_TREE -> {
                double near = a.wonder == Wonder.SMALL_HOUSE ? 3.0 : a.wonder == Wonder.GREAT_TABLE ? 5.0 : a.wonder == Wonder.WATER_BALL ? 3.4 : 2.8;
                if (ticks % 5 == 0 && player.squaredDistanceTo(Vec3d.ofBottomCenter(a.at)) < near * near) {
                    Wonders.met(player, a);
                }
            }
            case LIGHT_COLUMN -> {
                double dx = player.getX() - a.at.getX() - 0.5, dz = player.getZ() - a.at.getZ() - 0.5;
                int up = a.data.getInt("up");
                if (dx * dx + dz * dz < 1.7 * 1.7 && player.getY() > a.at.getY() - 1.0 && player.getY() < a.at.getY() + up + 2.4) {
                    // the light bears one up; crouching, one sinks in it as softly
                    player.fallDistance = 0.0F;
                    boolean down = player.isSneaking();
                    player.removeStatusEffect(down ? StatusEffects.LEVITATION : StatusEffects.SLOW_FALLING);
                    player.addStatusEffect(new StatusEffectInstance(down ? StatusEffects.SLOW_FALLING : StatusEffects.LEVITATION, 6, down ? 0 : player.getY() > a.at.getY() + up + 1.2 ? 0 : 3, false, false, false));
                    if (player.getY() > a.at.getY() + 2.0) {
                        Wonders.met(player, a);
                    }
                }
            }
            case TIDE -> {
                // while the mist stands high it bears whoever falls into it back to its face
                double level = tide(world.getTime() - a.data.getLong("t0"));
                double deep = level - player.getY();
                if (level > DreamWorld.BASE_Y - 9 && deep > 0.6 && deep < 26.0 && !player.getAbilities().flying && !player.hasVehicle()) {
                    player.fallDistance = 0.0F;
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.LEVITATION, 5, deep > 5.0 ? 7 : 2, false, false, false));
                    Wonders.met(player, a);
                }
            }
            default -> {
            }
        }
    }

    /** How long the tide of the mist takes to come and to go again. */
    static final int TIDE = 3600;

    /** How high the mist stands under a dream that has a tide: for most of the time where it always lies, then up to the very feet of the islands and down again. */
    static double tide(long time) {
        double u = Math.floorMod(time, TIDE) / (double)TIDE;
        double rise = u < 0.2 ? 0.0 : u < 0.5 ? (u - 0.2) / 0.3 : u < 0.72 ? 1.0 : 1.0 - (u - 0.72) / 0.28;
        rise = rise * rise * (3.0 - 2.0 * rise);
        double low = DreamWorld.FALL_BELOW + 6.0;
        return low + (DreamWorld.BASE_Y - 3.1 - low) * rise;
    }

    private static boolean in(ServerPlayerEntity player, BlockPos door) {
        return player.getBlockX() == door.getX() && player.getBlockZ() == door.getZ() && Math.abs(player.getY() - door.getY()) < 1.2;
    }

    private static boolean open(ServerWorld world, BlockPos door) {
        BlockState s = world.getBlockState(door);
        return s.getBlock() instanceof DoorBlock && s.get(DoorBlock.OPEN);
    }

    private static void swing(ServerWorld world, BlockPos at, boolean open) {
        for (BlockPos p : new BlockPos[]{at, at.up()}) {
            BlockState s = world.getBlockState(p);
            if (s.getBlock() instanceof DoorBlock) {
                world.setBlockState(p, s.with(DoorBlock.OPEN, open), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }

    /** Whether the player goes through a door the way it faces. */
    private static boolean goes(ServerPlayerEntity player, Direction facing) {
        Vec3d look = player.getRotationVector();
        return look.x * facing.getOffsetX() + look.z * facing.getOffsetZ() > 0.0;
    }

    private static void leave(ServerWorld world, UUID host, Active a, boolean kindly) {
        a.data.putBoolean("gone", true);
        world.spawnParticles(ModParticles.DREAM_DUST, a.at.getX() + 0.5, a.at.getY() + 0.7, a.at.getZ() + 0.5, 20, 0.25, 0.4, 0.25, 0.02);
        if (kindly) {
            Block.dropStack(world, a.at, new ItemStack(com.windykindy49.dreamrift.registry.ModItems.DREAM, 5));
            world.playSound(null, a.at, ModSounds.WONDER_THREAD, SoundCategory.AMBIENT, 0.8F, 0.8F);
        }
        Wonders.changed(world.getServer(), host);
    }

    /**
     * The air carries whoever goes out over the edge here, for as long as they do not look down. What carries them is laid under their feet as they go and taken up behind
     * them; one who looks down falls a little way and stands at the edge again.
     */
    private static void airWalk(ServerWorld world, ServerPlayerEntity player, Active a) {
        UUID id = player.getUuid();
        BlockPos b = BlockPos.fromLong(a.data.getLong("b"));
        Vec3d from = Vec3d.ofBottomCenter(a.at), way = Vec3d.ofBottomCenter(b).subtract(from);
        double len = way.horizontalLength(), ux = way.x / len, uz = way.z / len;
        double rx = player.getX() - from.x, rz = player.getZ() - from.z, along = rx * ux + rz * uz, aside = Math.abs(rx * uz - rz * ux), up = player.getY() - a.at.getY();
        List<BlockPos> laid = AIR.computeIfAbsent(id, k -> new ArrayList<>());
        boolean here = along > -1.5 && along < len + 0.5 && aside < 3.0 && up > -0.6 && up < 2.5;
        boolean carried = here && player.getPitch() < LOOKS_DOWN;
        laid.removeIf(p -> {
            boolean keep = carried && p.getSquaredDistance(player.getX(), p.getY() + 0.5, player.getZ()) < 9.0;
            if (!keep && world.getBlockState(p).isOf(Blocks.BARRIER)) {
                world.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
            return !keep;
        });
        if (carried) {
            BlockPos under = new BlockPos(player.getBlockX(), a.at.getY() - 1, player.getBlockZ());
            for (BlockPos p : BlockPos.iterate(under.add(-2, 0, -2), under.add(2, 0, 2))) {
                if (world.getBlockState(p).isAir()) {
                    world.setBlockState(p, Blocks.BARRIER.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    laid.add(p.toImmutable());
                }
            }
            if (along > 3.0 && player.isOnGround() && player.age % 5 == 0) {
                world.spawnParticles(ModParticles.DREAM_DUST, player.getX(), a.at.getY() + 0.05, player.getZ(), 3, 0.15, 0.0, 0.15, 0.0);
            }
            if (along > len * 0.6) {
                Wonders.met(player, a);
            }
        } else if (along > 0.5 && along < len && aside < 5.0 && up < -5.0 && up > -14.0) {
            player.teleport(world, from.x, from.y, from.z, player.getYaw(), 0.0F);
            player.fallDistance = 0.0F;
            player.playSound(ModSounds.WONDER_DOOR, SoundCategory.PLAYERS, 0.7F, 0.6F);
        }
    }

    /** What a pet has to say, once in a dream, when it is stroked. Null if it says nothing. */
    static Text petWords(ServerPlayerEntity player, Dreamer d) {
        int n = 1 + player.getRandom().nextInt(8);
        return Text.translatable("wonder.dreamrift.pet." + n);
    }
}
