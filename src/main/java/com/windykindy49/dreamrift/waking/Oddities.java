package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Ground;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CakeBlock;
import net.minecraft.block.CarpetBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.ChiseledBookshelfBlock;
import net.minecraft.block.CropBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.SnowBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.ChestType;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.decoration.painting.PaintingVariant;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.FishEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtLongArray;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Property;
import net.minecraft.text.Text;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * All that can be wrong with a home one dreams of. Three of these are in a plain false morning, a different three each time, out of those this home
 * has what it takes for. None is said to be there: a door that was not there stands in the wall, and that is all.
 */
public final class Oddities {
    static final Map<String, Oddity> ALL = new LinkedHashMap<>();

    private interface Making {
        Odd make(Odd odd, Morning m, Home h, Random r);
    }

    private Oddities() {
    }

    /** One that is wholly in how the home is made. */
    private static Oddity made(String id, double reach, Making making) {
        return add(new Oddity(id, Oddity.How.LOOK, reach) {
            @Override
            Odd make(Morning m, Home h, Random r) {
                return making.make(new Odd(this), m, h, r);
            }
        });
    }

    /** One the dreamer's own game shows, and may notice being seen by itself. */
    private static Oddity shown(String id, Oddity.How how, double reach, Making making) {
        return add(new Oddity(id, how, reach) {
            @Override
            Odd make(Morning m, Home h, Random r) {
                return making.make(new Odd(this), m, h, r);
            }
        });
    }

    private static Oddity add(Oddity o) {
        if (ALL.put(o.id, o) != null) {
            throw new IllegalStateException("two oddities are called " + o.id);
        }
        return o;
    }

    // ------------------------------------------------------------------------------------------------ choosing

    /**
     * Makes so many of them in this morning: of those this home can have, first the ones its dreamer has not seen yet, no two of one sort where that
     * can be helped, and never more than one that is found by ear or by one's own hands.
     */
    static List<Odd> choose(Morning m, Home h, List<String> seen, int stage, int many) {
        List<Oddity> order = new ArrayList<>(ALL.values());
        order.removeIf(o -> o.from > stage);
        Collections.shuffle(order, m.random);
        order.sort(Comparator.comparingInt(o -> seen.contains(o.id) ? 1 : 0));
        List<Odd> out = new ArrayList<>();
        int own = 0, sky = 0;
        for (int round = 0; round < 2 && out.size() < many; round++) {
            for (Oddity o : order) {
                if (out.size() >= many) {
                    break;
                }
                boolean has = false;
                for (Odd x : out) {
                    has |= x.what == o || round == 0 && clash(x.what, o);
                }
                if (has || o.how == Oddity.How.OWN && own > round || o.how == Oddity.How.SKY && sky > round) {
                    continue;
                }
                Odd odd = o.make(m, h, m.random);
                if (odd != null) {
                    out.add(odd);
                    own += o.how == Oddity.How.OWN ? 1 : 0;
                    sky += o.how == Oddity.How.SKY ? 1 : 0;
                }
            }
        }
        return out;
    }

    /** One more that needs nothing of the home and can be wrong at any moment: for when one that was chosen has nobody to be about. */
    static Odd other(Morning m) {
        List<String> any = new ArrayList<>(List.of("sun_west", "moon_day", "steps_extra", "hand_left"));
        for (Odd o : m.odd) {
            any.remove(o.what.id);
        }
        return any.isEmpty() ? null : ALL.get(pick(any, m.random)).make(m, m.home, m.random);
    }

    /** What would be the same wrong twice over: two things done to the windows, two to the doors, two to the beasts. */
    private static final List<Set<String>> SORTS = List.of(Set.of("door_extra", "door_wood", "door_hinge", "door_late"), Set.of("window_blind", "window_colour", "window_night", "window_deep", "fish_air", "face_window"),
        Set.of("bed_other", "bed_second", "bed_outside"), Set.of("torch_over", "flame_blue", "smoke_down", "flames_lean", "furnace_lit"), Set.of("steps_extra", "steps_early", "steps_other"),
        Set.of("sun_west", "moon_day", "sky_seam", "shadow_sun"), Set.of("painting_other", "painting_down", "frame_turned", "clock_back", "frames_clocks"), Set.of("sign_name", "sign_shift"),
        Set.of("pet_backwards", "cat_shadow", "voice_other", "coat_other", "all_stare", "pet_name", "rooster_low", "beast_roof", "beast_big", "beast_small", "twin"), Set.of("tree_near", "leaves_up", "roof_snow", "leaves_other", "tree_indoors"), Set.of("house_far", "tree_near", "bed_outside"),
        Set.of("webs_years", "walls_mossy", "grass_indoors", "tree_indoors", "table_over"), Set.of("item_hangs", "drop_hangs"), Set.of("carpet_shift", "footprints", "path_shift"), Set.of("hand_left", "steps_early"));

    private static boolean clash(Oddity a, Oddity b) {
        for (Set<String> sort : SORTS) {
            if (sort.contains(a.id) && sort.contains(b.id)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------ help for making them

    private static <T> T pick(List<T> of, Random r) {
        return of.isEmpty() ? null : of.get(r.nextInt(of.size()));
    }

    private static BlockState as(String name, BlockState was) {
        return as(Registries.BLOCK.get(new Identifier(name)), was);
    }

    /** Another block in the same pose. */
    @SuppressWarnings({"rawtypes", "unchecked"})
    static BlockState as(Block block, BlockState was) {
        BlockState st = block.getDefaultState();
        for (Property p : was.getProperties()) {
            if (st.contains(p)) {
                st = (BlockState)st.with(p, was.get(p));
            }
        }
        return st;
    }

    private static String name(BlockState st) {
        return Registries.BLOCK.getId(st.getBlock()).toString();
    }

    /** All that hangs together with this block and is of its kind, going from one to the next. */
    private static List<BlockPos> together(BlockPos from, Predicate<BlockPos> same, boolean level, int most) {
        List<BlockPos> out = new ArrayList<>(List.of(from));
        Set<BlockPos> had = new HashSet<>(out);
        for (int i = 0; i < out.size() && out.size() < most; i++) {
            for (Direction d : Direction.values()) {
                BlockPos q = out.get(i).offset(d);
                if (!(level && d.getAxis().isVertical()) && had.add(q) && same.test(q)) {
                    out.add(q);
                }
            }
        }
        return out;
    }

    private static List<BlockPos> window(Home h, Random r) {
        BlockPos one = pick(new ArrayList<>(h.windows.keySet()), r);
        if (one == null) {
            return List.of();
        }
        Direction out = h.windows.get(one);
        return together(one, q -> h.windows.get(q) == out, false, 9);
    }

    private static NbtLongArray places(List<BlockPos> of) {
        return new NbtLongArray(of.stream().mapToLong(BlockPos::asLong).toArray());
    }

    private static List<BlockPos> nearest(List<BlockPos> of, BlockPos to, int most) {
        List<BlockPos> out = new ArrayList<>(of);
        out.sort(Comparator.comparingDouble(p -> p.getSquaredDistance(to)));
        return out.size() > most ? out.subList(0, most) : out;
    }

    private static boolean door(BlockState st) {
        return st.isIn(BlockTags.WOODEN_DOORS) && st.getBlock() instanceof DoorBlock;
    }

    private static final String[] WOODS = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry"};

    private static String otherWood(String than, Random r) {
        String w;
        do {
            w = WOODS[r.nextInt(WOODS.length)];
        } while (than.contains(":" + w + "_"));
        return w;
    }

    /** A spot of bare wall at the height of the eyes, away from doors and from what hangs there. */
    private static Home.Wall bare(Home h, Random r, boolean low) {
        List<Home.Wall> fit = new ArrayList<>();
        for (Home.Wall w : h.walls) {
            BlockPos before = w.at().offset(w.in());
            boolean ok = !h.at(w.at()).hasBlockEntity() && !h.at(w.at().up()).hasBlockEntity() && h.clear(before) && h.at(before.up()).isAir() && !h.shot.altered(w.at());
            for (Home.Door d : h.doors) {
                ok &= d.at().getManhattanDistance(w.at()) > 2;
            }
            for (Home.Soul s : h.folk("painting", "item_frame", "glow_item_frame")) {
                ok &= s.pos().distanceTo(Vec3d.ofCenter(before.up())) > 1.8;
            }
            for (Home.Soul s : h.folk("armor_stand")) {
                // (behind a suit of armour nobody would find it)
                ok &= s.pos().distanceTo(Vec3d.ofBottomCenter(before)) > 1.6;
            }
            if (low) {
                // a door wants wall on both sides of it, and floor before it: not the top of a bookshelf
                Direction side = w.in().rotateYClockwise();
                ok &= h.solid(w.at().offset(side)) && h.solid(w.at().offset(side.getOpposite())) && h.solid(w.at().up().offset(side)) && h.solid(w.at().up().offset(side.getOpposite())) && h.solid(w.at().up(2))
                    && h.solid(w.at().down()) && before.getSquaredDistance(h.bed) > 2.5 && h.afoot().contains(before);
            }
            if (ok) {
                fit.add(w);
            }
        }
        return pick(fit, r);
    }

    /** A name with two letters that stand side by side in each other's place. */
    static String swapped(String name, Random r) {
        List<Integer> fit = new ArrayList<>();
        for (int i = 0; i + 1 < name.length(); i++) {
            if (Character.toLowerCase(name.charAt(i)) != Character.toLowerCase(name.charAt(i + 1)) && Character.isLetterOrDigit(name.charAt(i)) && Character.isLetterOrDigit(name.charAt(i + 1))) {
                fit.add(i);
            }
        }
        if (fit.isEmpty()) {
            return new StringBuilder(name).reverse().toString();
        }
        // not the first two, if there is a choice: one does not read one's own name to the end
        if (fit.size() > 1) {
            fit.remove(Integer.valueOf(0));
        }
        int i = fit.get(r.nextInt(fit.size()));
        char a = name.charAt(i), b = name.charAt(i + 1);
        if (Character.isUpperCase(a) != Character.isUpperCase(b)) {
            // the big letter stays where the big letter was
            char x = Character.isUpperCase(a) ? Character.toUpperCase(b) : Character.toLowerCase(b), y = Character.isUpperCase(b) ? Character.toUpperCase(a) : Character.toLowerCase(a);
            return name.substring(0, i) + x + y + name.substring(i + 2);
        }
        return name.substring(0, i) + b + a + name.substring(i + 2);
    }

    private static NbtCompound sign(String... lines) {
        NbtCompound n = new NbtCompound();
        n.putString("id", "minecraft:sign");
        for (String side : new String[]{"front_text", "back_text"}) {
            NbtCompound t = new NbtCompound();
            NbtList l = new NbtList();
            for (int i = 0; i < 4; i++) {
                l.add(NbtString.of(Text.Serializer.toJson(Text.literal(i < lines.length && side.startsWith("f") ? lines[i] : ""))));
            }
            t.put("messages", l);
            t.putString("color", "black");
            t.putBoolean("has_glowing_text", false);
            n.put(side, t);
        }
        n.putBoolean("is_waxed", true);
        return n;
    }

    /** Something flat and full to put a thing on, in a room: a workbench, a barrel, a table; else a spot of floor. */
    private static BlockPos table(Home h, Random r) {
        List<BlockPos> fit = new ArrayList<>();
        for (BlockPos p : h.furniture) {
            BlockState st = h.at(p);
            if (h.room(p.up()) && h.at(p.up()).isAir() && p.getY() == h.bed.getY() && st.isSideSolidFullSquare(h.shot, p, Direction.UP) && !(st.getBlock() instanceof ChestBlock)) {
                fit.add(p.up());
            }
        }
        BlockPos on = pick(fit, r);
        return on != null ? on : h.corner(r);
    }

    static final String[] BEASTS = {"cow", "sheep", "pig", "chicken", "cat", "wolf", "horse", "donkey", "goat", "rabbit", "fox", "mooshroom", "llama", "camel", "sniffer"};

    // ------------------------------------------------------------------------------------------------ all of them

    static {
        // ---------------------------------------------------------------- the house itself
        made("door_extra", 12, (odd, m, h, r) -> {
            Home.Wall w = bare(h, r, true);
            if (w == null) {
                return null;
            }
            String wood = "oak";
            for (Home.Door d : h.doors) {
                String n = name(h.at(d.at()));
                if (door(h.at(d.at()))) {
                    wood = n.substring(n.indexOf(':') + 1, n.length() - 5);
                }
            }
            BlockState door = as("minecraft:" + wood + "_door", Blocks.OAK_DOOR.getDefaultState()).with(DoorBlock.FACING, w.in().getOpposite()).with(DoorBlock.HINGE, r.nextBoolean() ? DoorHinge.LEFT : DoorHinge.RIGHT);
            h.shot.put(w.at(), door.with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
            h.shot.put(w.at().up(), door.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
            return odd.at(w.at(), w.at().up());
        });
        made("window_blind", 16, (odd, m, h, r) -> {
            List<BlockPos> w = window(h, r);
            if (w.isEmpty()) {
                return null;
            }
            BlockState wall = null;
            for (BlockPos p : w) {
                for (Direction d : Direction.values()) {
                    if (d.getAxis() != h.windows.get(p).getAxis() && h.solid(p.offset(d)) && !h.at(p.offset(d)).hasBlockEntity()) {
                        wall = h.at(p.offset(d));
                    }
                }
            }
            for (BlockPos p : w) {
                h.shot.put(p, wall != null ? wall : h.wallState());
                odd.at(p);
            }
            return odd;
        });
        made("window_colour", 16, (odd, m, h, r) -> {
            List<BlockPos> w = window(h, r);
            if (w.isEmpty()) {
                return null;
            }
            String colour = new String[]{"red", "purple", "black", "lime"}[r.nextInt(4)];
            for (BlockPos p : w) {
                BlockState st = h.at(p);
                if (name(st).contains(colour)) {
                    return null;
                }
                h.shot.put(p, as("minecraft:" + colour + "_stained_glass" + (st.getBlock() instanceof PaneBlock ? "_pane" : ""), st));
                odd.at(p);
            }
            return odd;
        });
        shown("window_night", Oddity.How.LOOK, 16, (odd, m, h, r) -> {
            List<BlockPos> w = window(h, r);
            if (w.isEmpty()) {
                return null;
            }
            odd.told.put("at", places(w));
            odd.told.putInt("out", h.windows.get(w.get(0)).getId());
            w.forEach(odd::at);
            return odd;
        });
        made("chest_mirror", 10, (odd, m, h, r) -> {
            List<BlockPos> fit = h.inside(st -> st.getBlock() instanceof ChestBlock);
            fit.removeIf(p -> h.shot.thingAt(p) == null || h.shot.altered(p));
            // one with something in it, if there is one
            List<BlockPos> full = new ArrayList<>(fit);
            full.removeIf(p -> h.shot.thingAt(p).getList("Items", NbtElement.COMPOUND_TYPE).isEmpty());
            BlockPos at = pick(full.isEmpty() ? fit : full, r);
            if (at == null) {
                return null;
            }
            BlockState st = h.at(at);
            List<BlockPos> halves = new ArrayList<>(List.of(at));
            if (st.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE) {
                halves.add(at.offset(ChestBlock.getFacing(st)));
            }
            for (BlockPos p : halves) {
                BlockState half = h.at(p);
                if (!(half.getBlock() instanceof ChestBlock)) {
                    return null;
                }
                NbtCompound was = h.shot.thingAt(p), n = was == null ? null : was.copy();
                if (n != null) {
                    NbtList items = new NbtList();
                    for (NbtElement e : n.getList("Items", NbtElement.COMPOUND_TYPE)) {
                        NbtCompound item = ((NbtCompound)e).copy();
                        int slot = item.getByte("Slot") & 255;
                        item.putByte("Slot", (byte)(slot / 9 * 9 + 8 - slot % 9));
                        items.add(item);
                    }
                    n.put("Items", items);
                }
                ChestType type = half.get(ChestBlock.CHEST_TYPE);
                h.shot.put(p, half.with(ChestBlock.FACING, half.get(ChestBlock.FACING).getOpposite()).with(ChestBlock.CHEST_TYPE, type == ChestType.LEFT ? ChestType.RIGHT : type == ChestType.RIGHT ? ChestType.LEFT : ChestType.SINGLE), n);
                odd.at(p);
            }
            return odd;
        });
        made("bed_other", 10, (odd, m, h, r) -> {
            BlockState st = h.at(h.bed);
            String n = name(st);
            if (!(st.getBlock() instanceof BedBlock) || !n.startsWith("minecraft:")) {
                return null;
            }
            DyeColor was = ((BedBlock)st.getBlock()).getColor();
            // of the same darkness and another colour, so that it takes a moment to see
            DyeColor[] pair = switch (was) {
                case WHITE, LIGHT_GRAY -> new DyeColor[]{DyeColor.PINK, DyeColor.YELLOW};
                case YELLOW, ORANGE -> new DyeColor[]{DyeColor.LIME, DyeColor.PINK};
                case RED, BROWN -> new DyeColor[]{DyeColor.GREEN, DyeColor.BLUE};
                case PINK, MAGENTA -> new DyeColor[]{DyeColor.LIGHT_BLUE, DyeColor.YELLOW};
                case BLUE, PURPLE -> new DyeColor[]{DyeColor.GREEN, DyeColor.RED};
                case LIGHT_BLUE, CYAN -> new DyeColor[]{DyeColor.PINK, DyeColor.LIME};
                case GREEN, LIME -> new DyeColor[]{DyeColor.PURPLE, DyeColor.ORANGE};
                default -> new DyeColor[]{DyeColor.BROWN, DyeColor.WHITE};
            };
            BlockPos foot = h.bed.offset(h.bedFacing.getOpposite());
            String to = "minecraft:" + pair[r.nextInt(2)].getName() + "_bed";
            h.shot.put(h.bed, as(to, st));
            h.shot.put(foot, as(to, h.at(foot)));
            return odd.at(h.bed, foot);
        });
        made("bed_second", 10, (odd, m, h, r) -> {
            BlockState st = h.at(h.bed);
            BlockPos foot = h.bed.offset(h.bedFacing.getOpposite());
            if (!(st.getBlock() instanceof BedBlock)) {
                return null;
            }
            for (int far = 1; far <= 3; far++) {
                for (Direction side : new Direction[]{h.bedFacing.rotateYClockwise(), h.bedFacing.rotateYCounterclockwise()}) {
                    BlockPos a = h.bed.offset(side, far), b = foot.offset(side, far);
                    if (h.stands(a) && h.stands(b) && h.at(a).isAir() && h.at(b).isAir() && h.room(a) && h.room(b) && (far > 1 || !narrow(h, a, b, side))) {
                        h.shot.put(a, st);
                        h.shot.put(b, h.at(foot));
                        return odd.at(a, b);
                    }
                }
            }
            return null;
        });
        made("bed_outside", 40, (odd, m, h, r) -> {
            BlockState st = h.at(h.bed);
            if (!(st.getBlock() instanceof BedBlock)) {
                return null;
            }
            for (int tries = 0; tries < 24; tries++) {
                BlockPos a = h.ground(r, 6, 14);
                if (a == null) {
                    return null;
                }
                Direction d = Direction.Type.HORIZONTAL.random(net.minecraft.util.math.random.Random.create(r.nextLong()));
                BlockPos b = a.offset(d.getOpposite());
                if (h.open.contains(b) && h.at(a).isReplaceable() && h.at(b).isReplaceable()) {
                    h.shot.put(a, st.with(BedBlock.FACING, d).with(BedBlock.PART, BedPart.HEAD).with(BedBlock.OCCUPIED, false));
                    h.shot.put(b, st.with(BedBlock.FACING, d).with(BedBlock.PART, BedPart.FOOT).with(BedBlock.OCCUPIED, false));
                    return odd.at(a, b);
                }
            }
            return null;
        });
        made("torch_over", 12, (odd, m, h, r) -> {
            List<BlockPos> fit = h.inside(st -> st.getBlock() instanceof WallTorchBlock);
            Collections.shuffle(fit, r);
            for (BlockPos t : fit) {
                BlockState st = h.at(t);
                Direction f = st.get(WallTorchBlock.FACING);
                BlockPos p = t;
                int far = 0;
                while (far < 12 && h.room(p.offset(f)) && !h.solid(p.offset(f))) {
                    p = p.offset(f);
                    far++;
                }
                if (far >= 2 && h.at(p).isAir() && h.at(p.offset(f)).isSideSolidFullSquare(h.shot, p.offset(f), f.getOpposite())) {
                    h.shot.put(t, Blocks.AIR.getDefaultState());
                    h.shot.put(p, st.with(WallTorchBlock.FACING, f.getOpposite()));
                    return odd.at(p).at(t);
                }
            }
            return null;
        });
        made("flame_blue", 14, (odd, m, h, r) -> {
            List<BlockPos> fit = h.inside(st -> st.isOf(Blocks.TORCH) || st.isOf(Blocks.WALL_TORCH) || st.isOf(Blocks.LANTERN) || st.isOf(Blocks.CAMPFIRE));
            for (BlockPos p : fit) {
                BlockState st = h.at(p);
                h.shot.put(p, as(st.isOf(Blocks.TORCH) ? Blocks.SOUL_TORCH : st.isOf(Blocks.WALL_TORCH) ? Blocks.SOUL_WALL_TORCH : st.isOf(Blocks.LANTERN) ? Blocks.SOUL_LANTERN : Blocks.SOUL_CAMPFIRE, st));
                odd.at(p);
            }
            return fit.isEmpty() ? null : odd;
        });
        made("furnace_lit", 12, (odd, m, h, r) -> {
            List<BlockPos> fit = h.inside(st -> st.getBlock() instanceof AbstractFurnaceBlock && !st.get(AbstractFurnaceBlock.LIT));
            BlockPos p = pick(fit, r);
            if (p == null) {
                return null;
            }
            NbtCompound n = h.shot.thingAt(p);
            if (n != null) {
                // it burns, and there is nothing in it
                n = n.copy();
                n.remove("Items");
                n.putShort("BurnTime", (short)0);
            }
            h.shot.put(p, h.at(p).with(AbstractFurnaceBlock.LIT, true), n);
            return odd.at(p);
        });
        made("pot_other", 10, (odd, m, h, r) -> {
            List<BlockPos> fit = h.inside(st -> st.isIn(BlockTags.FLOWER_POTS));
            BlockPos p = pick(fit, r);
            if (p == null) {
                return null;
            }
            Block[] kinds = {Blocks.POTTED_POPPY, Blocks.POTTED_BLUE_ORCHID, Blocks.POTTED_ALLIUM, Blocks.POTTED_RED_TULIP, Blocks.POTTED_OXEYE_DAISY, Blocks.POTTED_CORNFLOWER, Blocks.POTTED_WITHER_ROSE, Blocks.POTTED_DEAD_BUSH, Blocks.POTTED_WARPED_FUNGUS};
            Block to;
            do {
                to = kinds[r.nextInt(kinds.length)];
            } while (h.at(p).isOf(to));
            h.shot.put(p, to.getDefaultState());
            return odd.at(p);
        });
        made("carpet_shift", 12, (odd, m, h, r) -> {
            List<BlockPos> fit = h.inside(st -> st.getBlock() instanceof CarpetBlock);
            Collections.shuffle(fit, r);
            Set<BlockPos> had = new HashSet<>();
            for (BlockPos p : fit) {
                if (!had.add(p)) {
                    continue;
                }
                BlockState st = h.at(p);
                List<BlockPos> rug = together(p, q -> h.at(q) == st, true, 64);
                had.addAll(rug);
                List<Direction> ways = new ArrayList<>(List.of(Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST));
                Collections.shuffle(ways, r);
                for (Direction d : ways) {
                    boolean ok = true;
                    for (BlockPos q : rug) {
                        BlockPos to = q.offset(d);
                        ok &= rug.contains(to) || h.room(to) && h.at(to).isAir() && h.solid(to.down());
                    }
                    if (ok) {
                        for (BlockPos q : rug) {
                            if (!rug.contains(q.offset(d.getOpposite()))) {
                                h.shot.put(q, Blocks.AIR.getDefaultState());
                            }
                            h.shot.put(q.offset(d), st);
                            odd.at(q.offset(d));
                        }
                        return odd;
                    }
                }
            }
            return null;
        });
        made("stair_turned", 12, (odd, m, h, r) -> {
            List<BlockPos> fit = h.inside(st -> st.getBlock() instanceof StairsBlock && st.get(StairsBlock.HALF) == BlockHalf.BOTTOM);
            // one in a flight of stairs, if there is a flight
            List<BlockPos> flight = new ArrayList<>(fit);
            flight.removeIf(p -> {
                Direction f = h.at(p).get(StairsBlock.FACING);
                return !(h.at(p.offset(f).up()).getBlock() instanceof StairsBlock) && !(h.at(p.offset(f.getOpposite()).down()).getBlock() instanceof StairsBlock);
            });
            BlockPos p = pick(flight.isEmpty() ? fit : flight, r);
            if (p == null) {
                return null;
            }
            h.shot.put(p, h.at(p).with(StairsBlock.FACING, h.at(p).get(StairsBlock.FACING).getOpposite()));
            return odd.at(p);
        });
        made("ladder_gap", 12, (odd, m, h, r) -> {
            List<BlockPos> fit = h.inside(st -> st.getBlock() instanceof LadderBlock);
            fit.removeIf(p -> !(h.at(p.up()).getBlock() instanceof LadderBlock) || !(h.at(p.down()).getBlock() instanceof LadderBlock));
            BlockPos p = pick(fit, r);
            if (p == null) {
                return null;
            }
            h.shot.put(p, Blocks.AIR.getDefaultState());
            return odd.at(p);
        });
        made("shelf_bare", 12, (odd, m, h, r) -> {
            List<BlockPos> fit = h.inside(st -> st.isOf(Blocks.BOOKSHELF));
            Collections.shuffle(fit, r);
            for (BlockPos p : fit) {
                for (Direction d : Direction.Type.HORIZONTAL) {
                    if (h.room(p.offset(d))) {
                        h.shot.put(p, Blocks.CHISELED_BOOKSHELF.getDefaultState().with(HorizontalFacingBlock.FACING, d));
                        return odd.at(p);
                    }
                }
            }
            return null;
        });
        made("door_wood", 14, (odd, m, h, r) -> {
            List<Home.Door> fit = new ArrayList<>(h.doors);
            fit.removeIf(d -> !door(h.at(d.at())) || !door(h.at(d.at().up())));
            Home.Door d = pick(fit, r);
            if (d == null) {
                return null;
            }
            String to = "minecraft:" + otherWood(name(h.at(d.at())), r) + "_door";
            h.shot.put(d.at(), as(to, h.at(d.at())));
            h.shot.put(d.at().up(), as(to, h.at(d.at().up())));
            return odd.at(d.at(), d.at().up());
        });
        made("door_hinge", 10, (odd, m, h, r) -> {
            List<Home.Door> fit = new ArrayList<>(h.doors);
            fit.removeIf(d -> !(h.at(d.at()).getBlock() instanceof DoorBlock) || !(h.at(d.at().up()).getBlock() instanceof DoorBlock) || h.shot.altered(d.at()));
            Home.Door d = pick(fit, r);
            if (d == null) {
                return null;
            }
            for (BlockPos p : new BlockPos[]{d.at(), d.at().up()}) {
                h.shot.put(p, h.at(p).with(DoorBlock.HINGE, h.at(p).get(DoorBlock.HINGE) == DoorHinge.LEFT ? DoorHinge.RIGHT : DoorHinge.LEFT));
            }
            return odd.at(d.at(), d.at().up());
        });
        made("grass_indoors", 12, (odd, m, h, r) -> {
            BlockPos p = h.corner(r);
            if (p == null) {
                return null;
            }
            List<BlockPos> patch = new ArrayList<>(List.of(p));
            for (Direction d : Direction.Type.HORIZONTAL) {
                BlockPos q = p.offset(d);
                if (h.room(q) && h.at(q).isAir() && h.solid(q.down()) && !h.at(q.down()).hasBlockEntity() && r.nextInt(4) != 0) {
                    patch.add(q);
                }
            }
            Block[] up = {Blocks.POPPY, Blocks.OXEYE_DAISY, Blocks.DANDELION, Blocks.CORNFLOWER};
            for (BlockPos q : patch) {
                h.shot.put(q.down(), Blocks.GRASS_BLOCK.getDefaultState());
                h.shot.put(q, (q == p ? up[r.nextInt(up.length)] : r.nextInt(3) == 0 ? Blocks.AIR : Blocks.GRASS).getDefaultState());
                odd.at(q.down(), q);
            }
            return odd;
        });
        made("sign_name", 9, (odd, m, h, r) -> {
            Home.Wall w = bare(h, r, false);
            if (w == null || m.name.isEmpty()) {
                return null;
            }
            String wood = "oak";
            for (Home.Door d : h.doors) {
                String n = name(h.at(d.at()));
                if (door(h.at(d.at()))) {
                    wood = n.substring(n.indexOf(':') + 1, n.length() - 5);
                }
            }
            BlockPos p = w.at().offset(w.in()).up();
            h.shot.put(p, as("minecraft:" + wood + "_wall_sign", Blocks.OAK_WALL_SIGN.getDefaultState()).with(WallSignBlock.FACING, w.in()), sign("", swapped(m.name, r)));
            return odd.at(p);
        });
        made("cake_bitten", 10, (odd, m, h, r) -> {
            BlockPos p = table(h, r);
            if (p == null) {
                return null;
            }
            h.shot.put(p, Blocks.CAKE.getDefaultState().with(CakeBlock.BITES, 1 + r.nextInt(3)));
            return odd.at(p);
        });
        made("webs_years", 12, (odd, m, h, r) -> {
            List<BlockPos> fit = new ArrayList<>();
            for (BlockPos p : h.rooms) {
                // in the upper corners, out of the way of whoever walks there
                if (!h.at(p).isAir() || !h.solid(p.up()) || h.feet.contains(p) || h.feet.contains(p.down()) || !h.room(p.down())) {
                    continue;
                }
                int sides = 0;
                Direction last = null;
                for (Direction d : Direction.Type.HORIZONTAL) {
                    if (h.solid(p.offset(d))) {
                        sides += last == null || last.getAxis() != d.getAxis() ? 1 : 0;
                        last = d;
                    }
                }
                if (sides >= 2) {
                    fit.add(p);
                }
            }
            Collections.shuffle(fit, r);
            for (BlockPos p : fit.subList(0, Math.min(5, fit.size()))) {
                h.shot.put(p, Blocks.COBWEB.getDefaultState());
                odd.at(p);
            }
            return fit.size() < 2 ? null : odd;
        });
        made("walls_mossy", 12, (odd, m, h, r) -> {
            Set<BlockPos> had = new LinkedHashSet<>();
            for (Home.Wall w : h.walls) {
                for (int up = 0; up < 3; up++) {
                    BlockPos p = w.at().up(up);
                    BlockState st = h.at(p);
                    if ((st.isOf(Blocks.COBBLESTONE) || st.isOf(Blocks.STONE_BRICKS)) && r.nextInt(5) != 0 && had.add(p)) {
                        h.shot.put(p, (st.isOf(Blocks.COBBLESTONE) ? Blocks.MOSSY_COBBLESTONE : Blocks.MOSSY_STONE_BRICKS).getDefaultState());
                        odd.at(p);
                    }
                }
            }
            return had.size() < 6 ? null : odd;
        });

        // ---------------------------------------------------------------- the yard
        made("well_up", 32, (odd, m, h, r) -> {
            List<BlockPos> fit = nearest(h.water, h.bed, 200);
            Set<BlockPos> had = new HashSet<>();
            for (BlockPos p : fit) {
                if (!had.add(p)) {
                    continue;
                }
                List<BlockPos> pool = together(p, q -> h.at(q).isOf(Blocks.WATER) && h.at(q).getFluidState().isStill(), true, 40);
                had.addAll(pool);
                boolean clear = true;
                BlockPos mid = pool.get(pool.size() / 2);
                for (int up = 1; up <= 4; up++) {
                    clear &= h.at(mid.up(up)).isAir();
                }
                if (pool.size() <= 30 && clear) {
                    for (int up = 1; up <= 3; up++) {
                        h.shot.put(mid.up(up), Blocks.WATER.getDefaultState().with(FluidBlock.LEVEL, 8));
                    }
                    odd.told.put("at", places(List.of(mid)));
                    odd.airy = true;
                    return odd.at(mid.up(), mid.up(3));
                }
            }
            return null;
        });
        made("crops_swapped", 24, (odd, m, h, r) -> {
            int n = 0;
            for (BlockPos p : h.crops) {
                if (h.at(p).getBlock() instanceof CropBlock crop && crop.getMaxAge() >= 3) {
                    int age = crop.getAge(h.at(p));
                    h.shot.put(p, crop.withAge(crop.getMaxAge() - age));
                    odd.at(p);
                    n++;
                }
            }
            return n < 4 ? null : odd;
        });
        made("tree_near", 40, (odd, m, h, r) -> {
            BlockPos top = pick(nearest(h.trunks, h.bed, 24), r);
            if (top == null) {
                return null;
            }
            BlockPos low = top;
            while (h.at(low.down()).isIn(BlockTags.LOGS)) {
                low = low.down();
            }
            BlockPos root = low;
            List<BlockPos> tree = together(top, q -> (h.at(q).isIn(BlockTags.LOGS) || h.at(q).getBlock() instanceof LeavesBlock) && Math.abs(q.getX() - top.getX()) <= 4 && Math.abs(q.getZ() - top.getZ()) <= 4 && q.getY() >= root.getY(), false, 320);
            for (int tries = 0; tries < 30; tries++) {
                BlockPos to = h.ground(r, 6, 12);
                if (to == null) {
                    return null;
                }
                BlockPos by = to.subtract(root);
                boolean ok = to.getSquaredDistance(root) > 36.0;
                for (BlockPos q : tree) {
                    ok &= !h.at(q).isIn(BlockTags.LOGS) || h.at(q.add(by)).isReplaceable();
                }
                if (!ok) {
                    continue;
                }
                for (BlockPos q : tree) {
                    BlockPos at = q.add(by);
                    if (h.at(at).isReplaceable() && !h.room(at)) {
                        h.shot.put(at, h.at(q));
                    }
                }
                return odd.at(new Box(to).union(new Box(to.up(top.getY() - root.getY() + 2))).expand(2.0, 0.0, 2.0));
            }
            return null;
        });
        made("gate_gone", 24, (odd, m, h, r) -> {
            BlockPos p = pick(nearest(h.gates, h.bed, 6), r);
            if (p == null) {
                return null;
            }
            BlockState fence = Blocks.OAK_FENCE.getDefaultState();
            for (BlockPos f : nearest(h.fences, p, 1)) {
                fence = h.at(f).getBlock() instanceof FenceBlock ? h.at(f).getBlock().getDefaultState() : fence;
            }
            Direction.Axis across = h.at(p).get(FenceGateBlock.FACING).rotateYClockwise().getAxis();
            for (Direction d : Direction.Type.HORIZONTAL) {
                BlockState by = h.at(p.offset(d));
                if (d.getAxis() == across || by.isIn(BlockTags.FENCES)) {
                    fence = fence.with(net.minecraft.block.ConnectingBlock.FACING_PROPERTIES.get(d), by.isIn(BlockTags.FENCES) || by.isIn(BlockTags.FENCE_GATES) || h.solid(p.offset(d)));
                }
            }
            h.shot.put(p, fence);
            return odd.at(p);
        });
        made("roof_snow", 48, (odd, m, h, r) -> {
            var air = h.shot.air(h.bed);
            if (air == null || air.value().getTemperature() < 0.3F || !h.housed()) {
                return null;
            }
            BlockPos lo = h.low.add(-16, 0, -16), hi = h.high.add(16, 0, 16);
            Vec3d mid = h.middle();
            int n = 0;
            for (int z = lo.getZ(); z <= hi.getZ(); z++) {
                for (int x = lo.getX(); x <= hi.getX(); x++) {
                    // over the leaves too, where there are leaves
                    int top = h.top(x, z);
                    while (h.at(new BlockPos(x, top, z)).getBlock() instanceof LeavesBlock || h.at(new BlockPos(x, top + 1, z)).getBlock() instanceof LeavesBlock) {
                        top++;
                    }
                    BlockPos p = new BlockPos(x, top, z);
                    double far = Math.max(Math.abs(x + 0.5 - mid.x) - (h.high.getX() - h.low.getX()) / 2.0, Math.abs(z + 0.5 - mid.z) - (h.high.getZ() - h.low.getZ()) / 2.0);
                    if (far > 14 || far > 11 && r.nextInt(3) != 0 || Math.abs(top - h.bed.getY()) > 24 || !h.at(p).isReplaceable() || !h.at(p).getFluidState().isEmpty()) {
                        continue;
                    }
                    if (Block.isFaceFullSquare(h.at(p.down()).getCollisionShape(h.shot, p.down()), Direction.UP) || h.at(p.down()).getBlock() instanceof LeavesBlock) {
                        h.shot.put(p, Blocks.SNOW.getDefaultState().with(SnowBlock.LAYERS, 1 + (r.nextInt(4) == 0 ? 1 : 0)));
                        if (h.at(p.down()).contains(net.minecraft.state.property.Properties.SNOWY)) {
                            h.shot.put(p.down(), h.at(p.down()).with(net.minecraft.state.property.Properties.SNOWY, true));
                        }
                        n++;
                    }
                }
            }
            odd.told.putBoolean("exact", true);
            return n < 20 ? null : odd.at(new Box(lo.add(-2, -24, -2)).union(new Box(hi.add(2, 28, 2))));
        });
        made("house_far", 160, (odd, m, h, r) -> {
            if (!h.housed()) {
                return null;
            }
            BlockPos lo = h.low.add(-3, -1, -3), hi = h.high.add(3, 0, 3);
            int roof = hi.getY();
            for (int z = lo.getZ(); z <= hi.getZ(); z++) {
                for (int x = lo.getX(); x <= hi.getX(); x++) {
                    roof = Math.max(roof, h.top(x, z));
                }
            }
            // of the house what stands over the ground: cellars are not seen from afar
            int base = h.bed.getY() - 1, wide = hi.getX() - lo.getX() + 1, deep = hi.getZ() - lo.getZ() + 1;
            for (BlockPos p : h.open) {
                if (p.getX() >= lo.getX() - 2 && p.getX() <= hi.getX() + 2 && p.getZ() >= lo.getZ() - 2 && p.getZ() <= hi.getZ() + 2) {
                    base = Math.min(base, p.getY() - 1);
                }
            }
            roof = Math.min(roof, base + 30);
            if (wide > 40 || deep > 40) {
                return null;
            }
            double turn = r.nextDouble() * Math.PI * 2.0;
            double far = Math.min(h.shot.radius * 16 - Math.max(wide, deep) / 2 - 10, 74 + r.nextInt(16));
            if (far < 44) {
                return null;
            }
            for (int k = 0; k < 24; k++) {
                double a = turn + k * Math.PI / 12.0;
                int cx = (int)Math.floor(h.middle().x + Math.cos(a) * far), cz = (int)Math.floor(h.middle().z + Math.sin(a) * far);
                int least = Integer.MAX_VALUE, most = Integer.MIN_VALUE;
                boolean ok = true;
                for (int z = -deep / 2; z <= deep / 2 && ok; z += 2) {
                    for (int x = -wide / 2; x <= wide / 2 && ok; x += 2) {
                        BlockPos q = new BlockPos(cx + x, 0, cz + z);
                        int top = h.shot.seen(q) ? h.top(q.getX(), q.getZ()) : -1000;
                        least = Math.min(least, top);
                        most = Math.max(most, top);
                        ok = top > -1000 && h.at(q.withY(top - 1)).getFluidState().isEmpty();
                    }
                }
                if (!ok || most - least > 9 || Math.abs(most - base) > 26) {
                    continue;
                }
                int to = most, mx = cx - wide / 2 - lo.getX(), mz = cz - deep / 2 - lo.getZ();
                for (int z = lo.getZ(); z <= hi.getZ(); z++) {
                    for (int x = lo.getX(); x <= hi.getX(); x++) {
                        boolean built = h.top(x, z) > base + 2;
                        int ground = h.top(x + mx, z + mz);
                        for (int y = base + 1; y <= roof; y++) {
                            BlockPos src = new BlockPos(x, y, z), dst = new BlockPos(x + mx, y - base - 1 + to, z + mz);
                            BlockState st = h.at(src);
                            if (built || !st.isAir()) {
                                if (st != h.at(dst)) {
                                    h.shot.put(dst, st.getFluidState().isEmpty() ? st : Blocks.AIR.getDefaultState());
                                }
                            }
                        }
                        // it stands on the ground wherever the ground falls away under it
                        for (int y = to - 1; built && y >= ground - 1 && y >= to - 12; y--) {
                            BlockPos dst = new BlockPos(x + mx, y, z + mz);
                            BlockState under = h.at(new BlockPos(x, base, z));
                            h.shot.put(dst, y == to - 1 && h.solid(new BlockPos(x, base, z)) ? under : Blocks.DIRT.getDefaultState());
                        }
                    }
                }
                Home.Door out = h.doors.stream().filter(Home.Door::outer).findFirst().orElse(null);
                BlockPos stand = out == null ? new BlockPos(cx, to, cz) : out.at().offset(out.out()).add(mx, to - base - 1, mz);
                odd.told.putLong("stand", stand.asLong());
                return odd.at(new Box(lo.getX() + mx, to, lo.getZ() + mz, hi.getX() + mx + 1, to + roof - base, hi.getZ() + mz + 1));
            }
            return null;
        });

        // ---------------------------------------------------------------- those who live there, and what hangs and stands
        shown("pet_backwards", Oddity.How.LOOK, 24, (odd, m, h, r) -> about(odd, pick(h.folk(BEASTS), r)));
        shown("cat_shadow", Oddity.How.LOOK, 20, (odd, m, h, r) -> {
            List<Home.Soul> cats = h.folk("cat", "ocelot", "fox", "rabbit", "parrot");
            return about(odd, pick(cats.isEmpty() ? h.folk("chicken", "wolf", "pig") : cats, r));
        });
        add(new Oddity("voice_other", Oddity.How.LOOK, 20) {
            @Override
            Odd make(Morning m, Home h, Random r) {
                Odd odd = about(new Odd(this), pick(h.folk("cow", "sheep", "pig", "chicken", "cat", "wolf", "goat", "horse"), r));
                if (odd != null) {
                    m.change(odd, n -> n.putBoolean("Silent", true));
                }
                return odd;
            }

            @Override
            void tick(Morning m, Odd odd, ServerPlayerEntity p) {
                if (m.ticks % 20 == 0 && m.random.nextInt(8) == 0 && m.who(odd, p) instanceof LivingEntity beast) {
                    EntityType<?> t = beast.getType();
                    SoundEvent says = t == EntityType.COW ? SoundEvents.ENTITY_CHICKEN_AMBIENT : t == EntityType.CHICKEN ? SoundEvents.ENTITY_COW_AMBIENT : t == EntityType.SHEEP ? SoundEvents.ENTITY_PIG_AMBIENT
                        : t == EntityType.PIG ? SoundEvents.ENTITY_SHEEP_AMBIENT : t == EntityType.CAT ? SoundEvents.ENTITY_WOLF_AMBIENT : t == EntityType.WOLF ? SoundEvents.ENTITY_CAT_AMBIENT : t == EntityType.HORSE ? SoundEvents.ENTITY_SHEEP_AMBIENT : SoundEvents.ENTITY_HORSE_AMBIENT;
                    beast.getWorld().playSound(null, beast.getX(), beast.getEyeY(), beast.getZ(), says, SoundCategory.NEUTRAL, 1.0F, 1.0F);
                }
            }
        });
        made("coat_other", 24, (odd, m, h, r) -> {
            Home.Soul s = pick(h.folk("sheep", "cat", "rabbit", "horse", "parrot", "cow", "axolotl", "llama", "fox", "mooshroom"), r);
            if (about(odd, s) == null) {
                return null;
            }
            m.change(odd, n -> {
                switch (n.getString("id").substring(10)) {
                    case "sheep" -> n.putByte("Color", (byte)(n.getByte("Color") == DyeColor.LIGHT_BLUE.getId() ? DyeColor.PINK.getId() : DyeColor.LIGHT_BLUE.getId()));
                    case "cat" -> n.putString("variant", n.getString("variant").equals("minecraft:siamese") ? "minecraft:red" : "minecraft:siamese");
                    case "rabbit" -> n.putInt("RabbitType", (n.getInt("RabbitType") + 3) % 6);
                    case "horse" -> n.putInt("Variant", ((n.getInt("Variant") & 255) + 4) % 7);
                    case "parrot" -> n.putInt("Variant", (n.getInt("Variant") + 2) % 5);
                    case "axolotl" -> n.putInt("Variant", (n.getInt("Variant") + 2) % 5);
                    case "llama" -> n.putInt("Variant", (n.getInt("Variant") + 2) % 4);
                    case "fox" -> n.putString("Type", n.getString("Type").equals("snow") ? "red" : "snow");
                    case "mooshroom" -> n.putString("Type", n.getString("Type").equals("brown") ? "red" : "brown");
                    default -> n.putString("id", "minecraft:mooshroom");
                }
            });
            return odd;
        });
        add(new Oddity("all_stare", Oddity.How.LOOK, 32) {
            @Override
            Odd make(Morning m, Home h, Random r) {
                Odd odd = new Odd(this);
                for (Home.Soul s : h.folk) {
                    if (h.near(s) && s.is(BEASTS) || h.near(s) && s.is("villager", "wandering_trader", "iron_golem", "parrot")) {
                        about(odd, s);
                    }
                }
                if (odd.home.size() < 3) {
                    return null;
                }
                m.change(odd, n -> n.putBoolean("NoAI", true));
                return odd;
            }

            @Override
            void tick(Morning m, Odd odd, ServerPlayerEntity p) {
                for (UUID id : odd.whom) {
                    if (p.getServerWorld().getEntity(id) instanceof MobEntity mob) {
                        Vec3d to = p.getEyePos().subtract(mob.getEyePos());
                        float yaw = (float)(MathHelper.atan2(to.z, to.x) * 180.0 / Math.PI) - 90.0F, pitch = (float)(-(MathHelper.atan2(to.y, to.horizontalLength()) * 180.0 / Math.PI));
                        mob.setHeadYaw(mob.getHeadYaw() + MathHelper.clamp(MathHelper.wrapDegrees(yaw - mob.getHeadYaw()), -6.0F, 6.0F));
                        mob.setPitch(pitch);
                        mob.setBodyYaw(mob.bodyYaw + MathHelper.clamp(MathHelper.wrapDegrees(yaw - mob.bodyYaw), -3.0F, 3.0F));
                        mob.setYaw(mob.bodyYaw);
                    }
                }
            }
        });
        made("pet_name", 16, (odd, m, h, r) -> {
            List<Home.Soul> fit = new ArrayList<>(h.folk);
            fit.removeIf(s -> !h.near(s) || !s.n().contains("CustomName") || Text.Serializer.fromJson(s.n().getString("CustomName")) == null || Text.Serializer.fromJson(s.n().getString("CustomName")).getString().length() < 2);
            Home.Soul s = pick(fit, r);
            if (about(odd, s) == null) {
                return null;
            }
            String wrong = swapped(Text.Serializer.fromJson(s.n().getString("CustomName")).getString(), r);
            m.change(odd, n -> {
                n.putString("CustomName", Text.Serializer.toJson(Text.literal(wrong)));
                n.putBoolean("CustomNameVisible", true);
            });
            return odd;
        });
        made("frame_turned", 10, (odd, m, h, r) -> {
            List<Home.Soul> fit = h.folk("item_frame", "glow_item_frame");
            fit.removeIf(s -> !s.n().contains("Item") || s.pos().distanceTo(Vec3d.ofCenter(h.bed)) > 24.0);
            if (about(odd, pick(fit, r)) == null) {
                return null;
            }
            m.change(odd, n -> n.putByte("ItemRotation", (byte)((n.getByte("ItemRotation") + 4) % 8)));
            return odd;
        });
        shown("clock_back", Oddity.How.LOOK, 10, (odd, m, h, r) -> {
            List<Home.Soul> fit = h.folk("item_frame", "glow_item_frame");
            fit.removeIf(s -> !s.n().getCompound("Item").getString("id").equals("minecraft:clock"));
            return about(odd, pick(fit, r));
        });
        made("painting_other", 14, (odd, m, h, r) -> {
            List<Home.Soul> fit = h.folk("painting");
            Collections.shuffle(fit, r);
            for (Home.Soul s : fit) {
                PaintingVariant was = Registries.PAINTING_VARIANT.get(new Identifier(s.n().getString("variant")));
                List<Identifier> like = new ArrayList<>();
                for (PaintingVariant v : Registries.PAINTING_VARIANT) {
                    if (v != was && v.getWidth() == was.getWidth() && v.getHeight() == was.getHeight() && Registries.PAINTING_VARIANT.getId(v).getNamespace().equals("minecraft")) {
                        like.add(Registries.PAINTING_VARIANT.getId(v));
                    }
                }
                if (!like.isEmpty()) {
                    String to = pick(like, r).toString();
                    about(odd, s);
                    m.change(odd, n -> n.putString("variant", to));
                    return odd;
                }
            }
            return null;
        });
        shown("painting_down", Oddity.How.LOOK, 14, (odd, m, h, r) -> about(odd, pick(h.folk("painting"), r)));
        add(new Oddity("stand_watches", Oddity.How.LOOK, 14) {
            @Override
            Odd make(Morning m, Home h, Random r) {
                return about(new Odd(this), pick(h.folk("armor_stand"), r));
            }

            @Override
            void tick(Morning m, Odd odd, ServerPlayerEntity p) {
                // it turns when nobody looks
                if (m.ticks % 10 == 0 && m.who(odd, p) instanceof ArmorStandEntity stand && !Noticing.inSight(p, stand.getBoundingBox())) {
                    Vec3d to = p.getPos().subtract(stand.getPos());
                    stand.setYaw((float)(MathHelper.atan2(to.z, to.x) * 180.0 / Math.PI) - 90.0F);
                }
            }
        });
        add(new Oddity("fish_air", Oddity.How.LOOK, 20) {
            @Override
            Odd make(Morning m, Home h, Random r) {
                List<BlockPos> w = window(h, r);
                // (where whoever keeps the server lets no animals be, there is no fish either)
                if (w.isEmpty() || m.into != null && !m.into.getServer().shouldSpawnAnimals()) {
                    return null;
                }
                Direction out = h.windows.get(w.get(0));
                Odd odd = new Odd(this);
                odd.told.putLong("by", w.get(0).offset(out, 2).asLong());
                odd.told.putInt("along", out.rotateYClockwise().getId());
                return h.solid(w.get(0).offset(out, 2)) ? null : odd;
            }

            @Override
            void begin(Morning m, Odd odd, ServerPlayerEntity p) {
                FishEntity fish = m.random.nextBoolean() ? EntityType.COD.create(p.getServerWorld()) : EntityType.SALMON.create(p.getServerWorld());
                fish.setNoGravity(true);
                fish.setAiDisabled(true);
                fish.setInvulnerable(true);
                fish.setSilent(true);
                // (the game lets a fish go as soon as nobody is within sixty-four blocks of it: this one waits)
                fish.setPersistent();
                this.swim(m, odd, fish);
                p.getServerWorld().spawnEntity(fish);
                odd.whom.add(fish.getUuid());
            }

            private void swim(Morning m, Odd odd, Entity fish) {
                BlockPos by = m.shot.dreamt(BlockPos.fromLong(odd.told.getLong("by")));
                Direction along = Direction.byId(odd.told.getInt("along"));
                // to and fro before the window, never in a hurry
                double t = m.ticks * 0.012, x = Math.sin(t) * 4.5, up = Math.sin(m.ticks * 0.05) * 0.18;
                Vec3d at = Vec3d.ofCenter(by).add(along.getOffsetX() * x, up, along.getOffsetZ() * x);
                Direction to = Math.cos(t) >= 0.0 ? along : along.getOpposite();
                fish.refreshPositionAndAngles(at.x, at.y, at.z, to.asRotation() + (float)Math.sin(m.ticks * 0.3) * 8.0F, 0.0F);
                fish.setHeadYaw(fish.getYaw());
                fish.setAir(300);
            }

            @Override
            void tick(Morning m, Odd odd, ServerPlayerEntity p) {
                if (m.who(odd, p) instanceof LivingEntity fish) {
                    this.swim(m, odd, fish);
                    fish.setBodyYaw(fish.getYaw());
                    fish.setHealth(fish.getMaxHealth());
                }
            }
        });
        add(new Oddity("item_hangs", Oddity.How.LOOK, 12) {
            @Override
            Odd make(Morning m, Home h, Random r) {
                BlockPos p = h.nook(r);
                if (p == null || !h.room(p.up(2))) {
                    return null;
                }
                Odd odd = new Odd(this);
                // something of one's own, out of one's own chest
                List<NbtCompound> own = new ArrayList<>();
                h.shot.things(20).forEach((at, n) -> n.getList("Items", NbtElement.COMPOUND_TYPE).forEach(e -> own.add((NbtCompound)e)));
                NbtCompound one = pick(own, r);
                ItemStack stack = one == null ? new ItemStack(Items.BREAD) : ItemStack.fromNbt(one).copyWithCount(1);
                odd.told.put("item", (stack.isEmpty() ? new ItemStack(Items.BREAD) : stack).writeNbt(new NbtCompound()));
                odd.told.putLong("by", p.asLong());
                return odd;
            }

            @Override
            void begin(Morning m, Odd odd, ServerPlayerEntity p) {
                BlockPos by = m.shot.dreamt(BlockPos.fromLong(odd.told.getLong("by")));
                ItemEntity item = new ItemEntity(p.getServerWorld(), by.getX() + 0.5, by.getY() + 1.35, by.getZ() + 0.5, ItemStack.fromNbt(odd.told.getCompound("item")), 0.0, 0.0, 0.0);
                item.setNoGravity(true);
                item.setPickupDelayInfinite();
                item.setNeverDespawn();
                p.getServerWorld().spawnEntity(item);
                odd.whom.add(item.getUuid());
            }
        });

        // ---------------------------------------------------------------- light, sound, sky, and oneself: the dreamer's own game does these
        shown("shadow_sun", Oddity.How.LOOK, 28, (odd, m, h, r) -> {
            List<BlockPos> near = nearest(h.fences, h.bed, 140);
            near.removeIf(p -> !(h.at(p).getBlock() instanceof FenceBlock));
            if (near.size() < 3) {
                near = nearest(h.trunks, h.bed, 8);
            }
            if (near.isEmpty()) {
                return null;
            }
            odd.told.put("at", places(near));
            for (BlockPos p : near) {
                // the sun is in the east in the morning, and that is where they point
                odd.at(new Box(p.getX() + 1.0, p.getY() - 2.0, p.getZ(), p.getX() + 5.0, p.getY() + 0.3, p.getZ() + 1.0));
            }
            return odd;
        });
        shown("smoke_down", Oddity.How.LOOK, 14, (odd, m, h, r) -> {
            List<BlockPos> fit = h.inside(st -> st.isOf(Blocks.TORCH) || st.isOf(Blocks.WALL_TORCH) || st.isIn(BlockTags.CAMPFIRES));
            fit.addAll(h.fires);
            return flames(odd, fit);
        });
        shown("flames_lean", Oddity.How.LOOK, 14, (odd, m, h, r) -> flames(odd, h.inside(st -> st.isOf(Blocks.TORCH) || st.isOf(Blocks.WALL_TORCH))));
        shown("leaves_up", Oddity.How.LOOK, 32, (odd, m, h, r) -> {
            List<BlockPos> near = nearest(h.trunks, h.bed, 8);
            if (near.isEmpty()) {
                return null;
            }
            odd.told.put("at", places(near));
            for (BlockPos p : near) {
                odd.at(new Box(p).expand(3.0, 0.0, 3.0).stretch(0.0, 4.0, 0.0).stretch(0.0, -8.0, 0.0));
            }
            odd.airy = true;
            return odd;
        });
        shown("rain_alone", Oddity.How.LOOK, 24, (odd, m, h, r) -> {
            Home.Door out = h.doors.stream().filter(Home.Door::outer).findFirst().orElse(null);
            BlockPos at = out == null ? h.ground(r, 3, 9) : out.at().offset(out.out(), 3);
            if (at == null || h.covered(at)) {
                return null;
            }
            at = at.withY(h.top(at.getX(), at.getZ()));
            odd.told.put("at", places(List.of(at)));
            odd.airy = true;
            return odd.at(new Box(at).expand(1.5, 0.0, 1.5).stretch(0.0, 7.0, 0.0));
        });
        shown("sun_west", Oddity.How.SKY, 0, (odd, m, h, r) -> odd);
        shown("moon_day", Oddity.How.SKY, 0, (odd, m, h, r) -> {
            // in the west, over against the morning sun
            odd.told.putFloat("yaw", 90.0F + (r.nextFloat() - 0.5F) * 130.0F);
            odd.told.putFloat("pitch", 34.0F + r.nextFloat() * 16.0F);
            return odd;
        });
        shown("sky_seam", Oddity.How.SKY, 0, (odd, m, h, r) -> {
            odd.told.putFloat("yaw", r.nextFloat() * 360.0F);
            odd.told.putFloat("pitch", 40.0F + r.nextFloat() * 14.0F);
            return odd;
        }).from(1);
        shown("steps_extra", Oddity.How.OWN, 0, (odd, m, h, r) -> odd);
        shown("steps_early", Oddity.How.OWN, 0, (odd, m, h, r) -> odd);
        shown("steps_other", Oddity.How.OWN, 0, (odd, m, h, r) -> odd);
        shown("hand_left", Oddity.How.OWN, 0, (odd, m, h, r) -> odd);
        shown("door_late", Oddity.How.OWN, 0, (odd, m, h, r) -> h.doors.isEmpty() ? null : odd);
        shown("sign_shift", Oddity.How.OWN, 0, (odd, m, h, r) -> {
            List<BlockPos> fit = new ArrayList<>(h.signs);
            fit.removeIf(p -> h.shot.thingAt(p) == null || p.getSquaredDistance(h.bed) > 24 * 24);
            BlockPos p = pick(nearest(fit, h.bed, 4), r);
            if (p == null) {
                return null;
            }
            odd.told.put("at", places(List.of(p)));
            return odd.at(p);
        });
        add(new Oddity("rooster_low", Oddity.How.LOOK, 40) {
            @Override
            Odd make(Morning m, Home h, Random r) {
                return about(new Odd(this), pick(h.folk("chicken"), r));
            }

            /** It crows, and hens do not; and it crows half a tone lower than a cock would. */
            @Override
            void tick(Morning m, Odd odd, ServerPlayerEntity p) {
                if (m.ticks % 170 == 90 && m.who(odd, p) instanceof LivingEntity hen) {
                    hen.getWorld().playSound(null, hen.getX(), hen.getEyeY(), hen.getZ(), WakingThings.ROOSTER, SoundCategory.NEUTRAL, 1.1F, Morning.LOWER);
                }
            }
        });

        // ---------------------------------------------------------------- and some more, of all sorts
        made("table_over", 14, (odd, m, h, r) -> {
            List<BlockPos> fit = new ArrayList<>();
            for (BlockPos p : h.rooms) {
                // under the ceiling, three spots in a row, with room for whoever walks beneath
                if (h.solid(p.up()) && h.at(p).isAir() && !h.feet.contains(p) && !h.feet.contains(p.down())) {
                    fit.add(p);
                }
            }
            Collections.shuffle(fit, r);
            for (BlockPos p : fit) {
                for (Direction d : new Direction[]{Direction.EAST, Direction.SOUTH}) {
                    BlockPos a = p.offset(d), b = p.offset(d.getOpposite());
                    // (whoever walks on a rug is taller by it, and would knock their head)
                    if (fit.contains(a) && fit.contains(b) && h.at(p.down()).isAir() && !h.flat(p.down(2))) {
                        String wood = wood(h);
                        h.shot.put(p, as("minecraft:" + wood + "_fence", Blocks.OAK_FENCE.getDefaultState()));
                        h.shot.put(p.down(), as("minecraft:" + wood + "_trapdoor", Blocks.OAK_TRAPDOOR.getDefaultState()).with(net.minecraft.block.TrapdoorBlock.HALF, BlockHalf.TOP).with(net.minecraft.block.TrapdoorBlock.OPEN, false));
                        BlockState chair = as("minecraft:" + wood + "_stairs", Blocks.OAK_STAIRS.getDefaultState()).with(StairsBlock.HALF, BlockHalf.TOP);
                        h.shot.put(a, chair.with(StairsBlock.FACING, d));
                        h.shot.put(b, chair.with(StairsBlock.FACING, d.getOpposite()));
                        return odd.at(p, p.down()).at(a).at(b);
                    }
                }
            }
            return null;
        });
        made("tree_indoors", 16, (odd, m, h, r) -> {
            for (int tries = 0; tries < 12; tries++) {
                BlockPos p = h.corner(r);
                if (p == null) {
                    return null;
                }
                int high = 0;
                while (high < 5 && h.room(p.up(high)) && h.at(p.up(high)).isAir()) {
                    high++;
                }
                if (high < 3) {
                    continue;
                }
                // of the kind that grows by the house
                BlockState log = Blocks.OAK_LOG.getDefaultState(), leaves = Blocks.OAK_LEAVES.getDefaultState();
                for (BlockPos t : nearest(h.trunks, h.bed, 1)) {
                    log = h.at(t);
                    for (BlockPos q : BlockPos.iterate(t.add(-2, -1, -2), t.add(2, 2, 2))) {
                        leaves = h.at(q).getBlock() instanceof LeavesBlock ? h.at(q).getBlock().getDefaultState() : leaves;
                    }
                }
                leaves = leaves.with(LeavesBlock.PERSISTENT, true).with(LeavesBlock.DISTANCE, 1);
                for (int up = 0; up < high; up++) {
                    h.shot.put(p.up(up), up < high - 1 ? log : leaves);
                }
                for (BlockPos q : BlockPos.iterate(p.add(-1, high - 2, -1), p.add(1, high - 1, 1))) {
                    boolean corner = q.getX() != p.getX() && q.getZ() != p.getZ();
                    if (h.room(q) && h.at(q).isAir() && !(corner && r.nextInt(3) == 0)) {
                        h.shot.put(q, leaves);
                    }
                }
                h.shot.put(p.down(), Blocks.GRASS_BLOCK.getDefaultState());
                return odd.at(new Box(p.add(-1, high - 2, -1)).union(new Box(p.add(1, high - 1, 1)))).at(p, p.up(high - 1));
            }
            return null;
        });
        made("leaves_other", 48, (odd, m, h, r) -> {
            BlockPos top = pick(nearest(h.trunks, h.bed, 5), r);
            if (top == null) {
                return null;
            }
            List<BlockPos> crown = together(top, q -> h.at(q).getBlock() instanceof LeavesBlock && Math.abs(q.getX() - top.getX()) <= 4 && Math.abs(q.getZ() - top.getZ()) <= 4, false, 220);
            Block[] kinds = {Blocks.CHERRY_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES};
            Block to = kinds[r.nextInt(kinds.length)];
            int n = 0;
            for (BlockPos q : crown) {
                if (h.at(q).getBlock() instanceof LeavesBlock && !h.at(q).isOf(to)) {
                    h.shot.put(q, as(to, h.at(q)));
                    n++;
                }
            }
            return n < 8 ? null : odd.at(new Box(top).expand(2.5, 0.0, 2.5).stretch(0.0, 3.0, 0.0).stretch(0.0, -3.0, 0.0));
        });
        made("path_shift", 24, (odd, m, h, r) -> {
            Set<BlockPos> path = new LinkedHashSet<>();
            for (BlockPos p : h.open) {
                if (h.at(p.down()).isOf(Blocks.DIRT_PATH) && p.getSquaredDistance(h.bed) < 32 * 32) {
                    path.add(p.down());
                }
            }
            if (path.size() < 4) {
                return null;
            }
            for (Direction d : Direction.values()) {
                if (d.getAxis().isVertical()) {
                    continue;
                }
                // three steps aside it leads to the wall
                boolean ok = true;
                for (BlockPos p : path) {
                    BlockPos q = p.offset(d, 3);
                    ok &= path.contains(q) || h.at(q).isIn(BlockTags.DIRT) && h.at(q.up()).isReplaceable();
                }
                if (ok) {
                    for (BlockPos p : path) {
                        if (!path.contains(p.offset(d.getOpposite(), 3))) {
                            h.shot.put(p, Blocks.GRASS_BLOCK.getDefaultState());
                        }
                        h.shot.put(p.offset(d, 3), Blocks.DIRT_PATH.getDefaultState());
                        h.shot.put(p.offset(d, 3).up(), Blocks.AIR.getDefaultState());
                        odd.at(p.offset(d, 3));
                    }
                    return odd;
                }
            }
            return null;
        });
        made("frames_clocks", 10, (odd, m, h, r) -> {
            List<Home.Soul> fit = h.folk("item_frame", "glow_item_frame");
            fit.removeIf(s -> s.pos().distanceTo(Vec3d.ofCenter(h.bed)) > 24.0 || s.n().getCompound("Item").getString("id").equals("minecraft:clock"));
            fit.forEach(s -> about(odd, s));
            if (odd.home.isEmpty()) {
                return null;
            }
            m.change(odd, n -> n.put("Item", new ItemStack(Items.CLOCK).writeNbt(new NbtCompound())));
            return odd;
        });
        made("beast_roof", 48, (odd, m, h, r) -> {
            Home.Soul s = pick(h.folk("cow", "sheep", "pig", "goat", "horse", "mooshroom", "llama", "donkey"), r);
            if (s == null || !h.housed()) {
                return null;
            }
            BlockPos best = null;
            for (BlockPos p : h.rooms) {
                BlockPos on = p.withY(h.top(p.getX(), p.getZ()));
                if (on.getY() - p.getY() <= 14 && h.free(on) && (best == null || on.getY() > best.getY())) {
                    best = on;
                }
            }
            if (best == null) {
                return null;
            }
            about(odd, s);
            double y = Way.feet(h, best);
            BlockPos at = best;
            float yaw = r.nextFloat() * 360.0F;
            m.change(odd, n -> {
                NbtList pos = new NbtList();
                pos.add(net.minecraft.nbt.NbtDouble.of(at.getX() + 0.5));
                pos.add(net.minecraft.nbt.NbtDouble.of(y));
                pos.add(net.minecraft.nbt.NbtDouble.of(at.getZ() + 0.5));
                n.put("Pos", pos);
                NbtList turned = new NbtList();
                turned.add(net.minecraft.nbt.NbtFloat.of(yaw));
                turned.add(net.minecraft.nbt.NbtFloat.of(0.0F));
                n.put("Rotation", turned);
                n.putBoolean("NoAI", true);
            });
            return odd;
        });
        shown("beast_big", Oddity.How.LOOK, 48, (odd, m, h, r) -> about(odd, pick(h.folk("chicken", "cat", "rabbit", "pig", "sheep", "cow", "wolf"), r)));
        shown("beast_small", Oddity.How.LOOK, 14, (odd, m, h, r) -> about(odd, pick(h.folk("cow", "horse", "sheep", "pig", "villager", "goat", "donkey"), r)));
        shown("window_deep", Oddity.How.LOOK, 16, (odd, m, h, r) -> {
            List<BlockPos> w = window(h, r);
            if (w.isEmpty()) {
                return null;
            }
            odd.told.put("at", places(w));
            odd.told.putInt("out", h.windows.get(w.get(0)).getId());
            w.forEach(odd::at);
            return odd;
        });
        shown("footprints", Oddity.How.LOOK, 14, (odd, m, h, r) -> {
            BlockPos from = Way.bedside(h, 2);
            // from the bed to a wall, and there they end; not to one that is next to the bed, or shut off from it
            List<BlockPos> way = List.of();
            for (int k = 0; from != null && k < 6 && way.size() < 4; k++) {
                Home.Wall w = bare(h, r, false);
                way = w == null ? List.of() : Way.find(h, from, w.at().offset(w.in()), true, 3000);
            }
            if (way.size() < 4) {
                return null;
            }
            List<Vec3d> steps = Way.walk(h, way, 0.62);
            NbtList prints = new NbtList();
            for (int i = 0; i < steps.size() && i < 60; i++) {
                Vec3d at = steps.get(i), next = steps.get(Math.min(steps.size() - 1, i + 1)), last = steps.get(Math.max(0, i - 1));
                NbtCompound one = new NbtCompound();
                one.putDouble("x", at.x);
                one.putDouble("y", at.y);
                one.putDouble("z", at.z);
                one.putFloat("yaw", next.squaredDistanceTo(at) > 1.0E-4 ? Way.yaw(at, next) : Way.yaw(last, at));
                prints.add(one);
                odd.at(new Box(at.x - 0.3, at.y - 0.06, at.z - 0.3, at.x + 0.3, at.y + 0.1, at.z + 0.3));
            }
            odd.told.put("prints", prints);
            return odd;
        });
        shown("drop_hangs", Oddity.How.LOOK, 9, (odd, m, h, r) -> {
            BlockPos p = h.nook(r);
            if (p == null || !h.room(p.up()) || !h.at(p.up()).isAir()) {
                return null;
            }
            odd.told.put("at", places(List.of(p.up())));
            odd.airy = true;
            return odd.at(new Box(p.getX() + 0.2, p.getY() + 1.15, p.getZ() + 0.2, p.getX() + 0.8, p.getY() + 1.85, p.getZ() + 0.8));
        });
        add(new Oddity("twin", Oddity.How.LOOK, 24) {
            @Override
            Odd make(Morning m, Home h, Random r) {
                Home.Soul s = pick(h.folk("cat", "wolf", "villager", "chicken", "sheep", "cow", "pig", "rabbit", "fox"), r);
                return about(new Odd(this), s);
            }

            /** One's fellow: the same coat, the same name, and he does what the other does in the same moment, two steps aside. */
            @Override
            void begin(Morning m, Odd odd, ServerPlayerEntity p) {
                if (!(m.who(odd, p) instanceof MobEntity one)) {
                    return;
                }
                NbtCompound n = new NbtCompound();
                one.saveSelfNbt(n);
                for (String key : new String[]{"UUID", "Brain", "Leash"}) {
                    n.remove(key);
                }
                n.putBoolean("NoAI", true);
                n.putBoolean("Silent", true);
                Entity other = EntityType.getEntityFromNbt(n, p.getServerWorld()).orElse(null);
                if (other != null) {
                    other.addCommandTag(Morning.FOLK);
                    other.refreshPositionAndAngles(one.getX() + 1.3, one.getY(), one.getZ() + 0.4, one.getYaw(), 0.0F);
                    p.getServerWorld().spawnEntity(other);
                    odd.whom.add(other.getUuid());
                }
            }

            @Override
            void tick(Morning m, Odd odd, ServerPlayerEntity p) {
                if (odd.whom.size() == 1 && m.ticks % 10 == 4 && m.ticks <= 200 && m.who(odd, p) != null) {
                    // the one was not there yet when this morning began: now he is, and so is his fellow, and whoever dreams it has to be told of him
                    this.begin(m, odd, p);
                    m.told = false;
                }
                if (odd.whom.size() == 2 && p.getServerWorld().getEntity(odd.whom.get(0)) instanceof MobEntity one && p.getServerWorld().getEntity(odd.whom.get(1)) instanceof MobEntity other) {
                    double x = one.getX() + 1.3, z = one.getZ() + 0.4;
                    BlockPos at = BlockPos.ofFloored(x, one.getY() + 0.1, z);
                    // it goes through nothing: where there is no room for it beside the other it stands on the other side
                    if (!Ground.open(p.getWorld(), at)) {
                        x = one.getX() - 1.3;
                        z = one.getZ() - 0.4;
                    }
                    other.setPosition(x, one.getY(), z);
                    other.setYaw(one.getYaw());
                    other.setBodyYaw(one.bodyYaw);
                    other.setHeadYaw(one.getHeadYaw());
                    other.setPitch(one.getPitch());
                    other.setOnGround(one.isOnGround());
                    if (one instanceof net.minecraft.entity.passive.TameableEntity a && other instanceof net.minecraft.entity.passive.TameableEntity b) {
                        b.setInSittingPose(a.isInSittingPose());
                    }
                }
            }
        });
        add(new Oddity("face_window", Oddity.How.LOOK, 16) {
            @Override
            Odd make(Morning m, Home h, Random r) {
                List<BlockPos> fit = new ArrayList<>(h.windows.keySet());
                Collections.shuffle(fit, r);
                for (BlockPos w : fit) {
                    Direction out = h.windows.get(w);
                    for (int down = 0; down <= 2; down++) {
                        BlockPos p = w.offset(out).down(down);
                        // his eyes are where the pane is
                        if (h.stands(p) && Math.abs(Way.feet(h, p) + 1.62 - w.getY() - 0.5) < 0.95) {
                            Odd odd = new Odd(this);
                            odd.told.putLong("by", p.asLong());
                            odd.told.putInt("out", out.getId());
                            return odd;
                        }
                    }
                }
                return null;
            }

            @Override
            void begin(Morning m, Odd odd, ServerPlayerEntity p) {
                Direction out = Direction.byId(odd.told.getInt("out"));
                BlockPos by = BlockPos.fromLong(odd.told.getLong("by"));
                WakingDoubleEntity he = WakingDoubleEntity.of(p, p.getServerWorld(), (self, w) -> { });
                Vec3d at = Way.stand(m.home, by).add(m.shot.shift - out.getOffsetX() * 0.12, 0.0, -out.getOffsetZ() * 0.12);
                he.setCustomNameVisible(false);
                he.at(at, out.getOpposite().asRotation(), 0.0F);
                p.getServerWorld().spawnEntity(he);
                odd.whom.add(he.getUuid());
            }

            @Override
            void tick(Morning m, Odd odd, ServerPlayerEntity p) {
                if (!(m.who(odd, p) instanceof WakingDoubleEntity he)) {
                    return;
                }
                if (m.ticks % 2 == 0) {
                    he.face(p.getEyePos(), 3.0F);
                }
                // whoever goes out to him finds nobody there
                boolean out = !m.home.covered(m.shot.home(p.getBlockPos()));
                if ((out && he.squaredDistanceTo(p) < 100.0 || he.squaredDistanceTo(p) < 5.0) && !Noticing.inSight(p, he.getBoundingBox()) || odd.seen && odd.gaze++ > 90.0F && !Noticing.inSight(p, he.getBoundingBox())) {
                    he.discard();
                    if (!odd.seen) {
                        // and he is not at the window again; something else is wrong instead
                        odd.whom.clear();
                        Odd other = other(m);
                        if (other != null) {
                            m.odd.set(m.odd.indexOf(odd), other);
                            m.told = WakingNet.morning(p, m);
                        }
                    }
                }
            }
        }.from(1));
    }

    /** What wood the house is of: after its floor, its walls or its door. */
    static String wood(Home h) {
        for (BlockState st : new BlockState[]{h.floorState(), h.wallState()}) {
            String n = name(st);
            if (n.startsWith("minecraft:") && (n.endsWith("_planks") || st.isIn(BlockTags.WOODEN_SLABS))) {
                return n.substring(10, n.lastIndexOf('_'));
            }
        }
        for (Home.Door d : h.doors) {
            String n = name(h.at(d.at()));
            if (door(h.at(d.at())) && n.startsWith("minecraft:")) {
                return n.substring(10, n.length() - 5);
            }
        }
        return "oak";
    }

    /** It is about this one; null if there is no such one. */
    static Odd about(Odd odd, Home.Soul s) {
        if (s == null) {
            return null;
        }
        odd.home.add(s.id());
        return odd;
    }

    private static Odd flames(Odd odd, List<BlockPos> fit) {
        if (fit.isEmpty()) {
            return null;
        }
        odd.told.put("at", places(fit.size() > 40 ? fit.subList(0, 40) : fit));
        for (BlockPos p : fit) {
            odd.at(new Box(p).stretch(0.0, 0.6, 0.0));
        }
        return odd;
    }

    /** Whether a bed put here would leave no way past it. */
    private static boolean narrow(Home h, BlockPos a, BlockPos b, Direction side) {
        return !h.room(a.offset(side)) && !h.room(b.offset(side));
    }
}
