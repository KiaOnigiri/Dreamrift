package com.windykindy49.dreamrift.plane;

import java.util.Random;

/**
 * What lies between the maw and the nest, but for the dreams the Eater left there half eaten: the lip one comes in over, the pieces of other people's ways that lead from one dream to the
 * next, a cloakroom somebody has lost their way out of, the tongue that leads onto the round floor, and what has fallen out of its mouth and hangs about.
 *
 * <p>Told as the nest itself is told in {@link NestBowl}: along, across and up, states as commands write them, as if the way ran east; it knows nothing of the game.
 */
public final class NestWay {
    /** Takes a block of the way. What stands on a column that is told here falls with it. */
    public interface Put {
        void put(int along, int across, int up, String state);

        /** A column of the way: ground, and so much under it. */
        void column(int along, int across, String ground, String under, int deep);
    }

    private static final String WATTLE = "dreamrift:nest_wattle", FLEECE = "dreamrift:matted_dream", STONE = "dreamrift:dreamstone", GNAWED = "dreamrift:gnawed_dreamstone";

    private NestWay() {
    }

    private static String fang(String way, int left) {
        return "dreamrift:nest_fang[facing=" + way + ",thick=" + (left <= 0 ? "tip" : left == 1 ? "middle" : left == 2 ? "base" : "root") + "]";
    }

    private static String twigs(String way) {
        return "dreamrift:nest_twigs[facing=" + way + "]";
    }

    /** A tooth that stands, or hangs. */
    private static void tooth(Put out, int a, int c, int u, int tall, boolean up) {
        for (int k = 0; k < tall; k++) {
            out.put(a, c, up ? u + k : u - k, fang(up ? "up" : "down", tall - 1 - k));
        }
    }

    // ------------------------------------------------------------------------------------------------ where one comes in

    /** The lip of the maw, seen from inside: one stands on its tongue, with the teeth one has come in between behind one's back. */
    public static void start(long seed, Put out) {
        for (int a = -2; a <= 2; a++) {
            for (int c = -2; c <= 2; c++) {
                boolean corner = Math.abs(a) == 2 && Math.abs(c) == 2;
                if (corner && a > 0) {
                    continue;
                }
                out.column(a, c, Math.abs(c) <= 1 && a < 2 ? FLEECE : a == 2 && c != 0 && c != -1 ? GNAWED : WATTLE, a == 2 ? STONE : WATTLE, 2);
            }
        }
        // the gum, and what stands in it and hangs from it
        for (int s = -1; s <= 1; s += 2) {
            for (int u = 1; u <= 4; u++) {
                out.put(-2, 2 * s, u, WATTLE);
            }
            tooth(out, -1, 2 * s, 1, 3, true);
            tooth(out, 0, 2 * s, 1, 2, true);
            out.put(1, 2 * s, 1, fang("up", 0));
            out.put(-2, 2 * s, 6, twigs("up"));
            tooth(out, -2, s, 4, 1, false);
        }
        for (int c = -2; c <= 2; c++) {
            out.put(-2, c, 5, Math.abs(c) == 1 ? "dreamrift:sleep_log[axis=z]" : WATTLE);
        }
        tooth(out, -2, 0, 4, 2, false);
        out.put(-2, 1, 6, twigs("up"));
    }

    // ------------------------------------------------------------------------------------------------ from one dream to the next

    /** How many kinds of ways there are. */
    public static final int KINDS = 5;

    /** A piece of somebody's way, two wide, from one spot along to another; one step of it may be missing. */
    public static void path(long seed, int kind, int from, int to, int gap, Put out) {
        Random r = new Random(seed * 131L + from * 17L + kind);
        for (int a = from; a < to; a++) {
            if (a == gap) {
                continue;
            }
            boolean end = a == from || a == to - 1 || a == gap - 1 || a == gap + 1;
            switch (Math.floorMod(kind, KINDS)) {
                case 0 -> {
                    // a path across a field
                    for (int c = -1; c <= 0; c++) {
                        out.column(a, c, r.nextInt(4) == 0 ? "minecraft:coarse_dirt" : "minecraft:dirt_path", "minecraft:dirt", 1 + r.nextInt(2));
                    }
                    for (int c : new int[]{-2, 1}) {
                        if (!end && r.nextInt(5) > 0) {
                            out.column(a, c, "minecraft:grass_block", "minecraft:dirt", 1 + r.nextInt(2));
                            int k = r.nextInt(6);
                            out.put(a, c, 1, k == 0 ? "minecraft:cornflower" : k == 1 ? "minecraft:azure_bluet" : k <= 3 ? "minecraft:oak_fence[east=true,west=true]" : "minecraft:grass");
                        }
                    }
                }
                case 1 -> {
                    // a railway: the rails go on where the ground has gone
                    for (int c = -1; c <= 0; c++) {
                        out.column(a, c, Math.floorMod(a, 2) == 0 ? "minecraft:stripped_spruce_log[axis=z]" : "minecraft:gravel", "minecraft:andesite", 1 + r.nextInt(2));
                    }
                    out.put(a, 0, 1, "minecraft:rail[shape=east_west]");
                    if (a == from + 1) {
                        out.column(a, 1, "minecraft:gravel", "minecraft:andesite", 1);
                        out.put(a, 1, 1, "minecraft:dark_oak_fence");
                        out.put(a, 1, 2, "minecraft:dark_oak_fence");
                        out.put(a, 1, 3, "minecraft:lantern");
                    } else if (!end && r.nextInt(3) > 0) {
                        out.column(a, 1, "minecraft:gravel", "minecraft:andesite", 1);
                    }
                }
                case 2 -> {
                    // a footbridge
                    for (int c = -1; c <= 0; c++) {
                        out.column(a, c, r.nextInt(7) == 0 ? "minecraft:stripped_dark_oak_log[axis=z]" : "minecraft:spruce_planks", "minecraft:spruce_planks", 1);
                    }
                    for (int c : new int[]{-2, 1}) {
                        if (Math.floorMod(a - from, 3) != 1 || r.nextInt(5) > 0) {
                            out.column(a, c, "minecraft:spruce_slab[type=top]", "minecraft:spruce_planks", 1);
                            out.put(a, c, 1, "minecraft:spruce_fence[" + (a > from && a - 1 != gap ? "west=true," : "") + (a < to - 1 && a + 1 != gap ? "east=true" : "east=false") + "]");
                            if (Math.floorMod(a - from, 3) == 1) {
                                out.put(a, c, 2, c < 0 ? "minecraft:lantern" : "minecraft:spruce_slab[type=bottom]");
                            }
                        }
                    }
                }
                case 3 -> {
                    // a passage of somebody's house: the runner is still on its floor, and some of the wall beside it
                    for (int c = -1; c <= 0; c++) {
                        out.column(a, c, "minecraft:dark_oak_planks", "minecraft:oak_planks", 1);
                        out.put(a, c, 1, "minecraft:cyan_carpet");
                    }
                    int high = a == gap - 1 || a == to - 1 ? 1 : a == gap + 1 ? 2 : 3 + (a == from ? -1 : 0);
                    out.column(a, -2, "minecraft:dark_oak_planks", "minecraft:oak_planks", 1);
                    for (int u = 1; u <= high; u++) {
                        out.put(a, -2, u, u == 1 ? "minecraft:stripped_dark_oak_log[axis=x]" : "minecraft:light_blue_terracotta");
                    }
                    if (high == 3 && Math.floorMod(a, 2) == 0) {
                        out.put(a, -1, 2, "minecraft:purple_wall_banner[facing=south]");
                    }
                    if (a == gap + 2) {
                        out.column(a, 1, "minecraft:dark_oak_planks", "minecraft:oak_planks", 1);
                        out.put(a, 1, 1, "minecraft:potted_fern");
                    }
                }
                default -> {
                    // the way up to somebody's gate, over stones
                    for (int c = -1; c <= 0; c++) {
                        out.column(a, c, r.nextInt(5) == 0 ? "minecraft:cracked_stone_bricks" : r.nextInt(4) == 0 ? "minecraft:mossy_stone_bricks" : "minecraft:stone_bricks", "minecraft:cobblestone", 1 + r.nextInt(2));
                    }
                    for (int c : new int[]{-2, 1}) {
                        int k = Math.floorMod(a - from, 4);
                        if (k == 1) {
                            out.column(a, c, "minecraft:stone_bricks", "minecraft:cobblestone", 2);
                            out.put(a, c, 1, "minecraft:stone_brick_wall");
                            out.put(a, c, 2, "dreamrift:night_candle[lit=true]");
                        } else if (!end && r.nextInt(3) > 0) {
                            out.column(a, c, "minecraft:moss_block", "minecraft:dirt", 1);
                            out.put(a, c, 1, r.nextInt(3) == 0 ? "minecraft:fern" : r.nextInt(3) == 0 ? "minecraft:lily_of_the_valley" : "minecraft:moss_carpet");
                        }
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the cloakroom

    /** How far the hall reaches from its middle, and where in it the barrel stands and the pale rift hangs. */
    public static final int HALL_R = 5;

    /**
     * Where one leaves what is not to be taken in to it. Somebody's cloakroom: a counter with a bell, pegs with cloaks on them, a runner to the door. The withies of the nest have grown in
     * at the edges of it. Nothing falls here.
     */
    public static void hall(long seed, Put out) {
        Random r = new Random(seed * 77L + 3L);
        for (int a = -HALL_R; a <= HALL_R; a++) {
            for (int c = -HALL_R; c <= HALL_R; c++) {
                int q = a * a + c * c;
                if (q > HALL_R * HALL_R + 2) {
                    continue;
                }
                boolean rim = q > 17 && Math.abs(c) > 1;
                out.put(a, c, 0, rim ? WATTLE : Math.floorMod(a + c, 2) == 0 ? "minecraft:dark_oak_planks" : "minecraft:spruce_planks");
                out.put(a, c, -1, rim || r.nextInt(3) == 0 ? WATTLE : "minecraft:dark_oak_planks");
                if (q < 16 && r.nextInt(4) > 0) {
                    out.put(a, c, -2, WATTLE);
                    if (r.nextInt(5) == 0) {
                        tooth(out, a, c, -3, 1 + r.nextInt(3), false);
                    }
                }
                if (Math.abs(c) <= 1 && a > -HALL_R && a < HALL_R) {
                    out.put(a, c, 1, "minecraft:red_carpet");
                }
            }
        }
        // the counter: what is handed in goes into the barrel
        for (int a = -2; a <= 2; a++) {
            if (a != 0) {
                out.put(a, 3, 1, Math.abs(a) == 2 ? "minecraft:stripped_dark_oak_log" : "minecraft:dark_oak_planks");
            }
        }
        out.put(0, 3, 1, "minecraft:barrel[facing=up]");
        out.put(-1, 3, 2, "minecraft:bell[attachment=floor,facing=south]");
        out.put(2, 3, 2, "dreamrift:night_candle[lit=true]");
        out.put(1, 3, 2, "minecraft:potted_azure_bluet");
        // behind it a wall with pegs, and cloaks on two of them that nobody has come back for
        for (int a = -3; a <= 3; a++) {
            int high = a == 3 ? 2 : a == -3 ? 3 : a == 2 ? 4 : 5;
            out.put(a, 5, 0, "minecraft:dark_oak_planks");
            for (int u = 1; u <= high; u++) {
                out.put(a, 5, u, u == 1 ? "minecraft:stripped_dark_oak_log[axis=x]" : u == 5 ? "minecraft:dark_oak_slab[type=bottom]" : Math.floorMod(a, 2) == 0 ? "minecraft:light_blue_terracotta" : "minecraft:cyan_terracotta");
            }
        }
        out.put(-2, 4, 3, "minecraft:tripwire_hook[facing=north]");
        out.put(-1, 4, 3, "minecraft:purple_wall_banner[facing=north]");
        out.put(0, 4, 3, "minecraft:light_blue_wall_banner[facing=north]");
        out.put(1, 4, 3, "minecraft:tripwire_hook[facing=north]");
        out.put(2, 4, 3, "minecraft:tripwire_hook[facing=north]");
        out.put(-1, 4, 1, "minecraft:dark_oak_stairs[facing=south,half=bottom]");
        // what is left of its ceiling: a beam from the wall to a post, and a lamp that hangs from it over the runner
        out.put(1, 4, 5, "minecraft:stripped_dark_oak_log[axis=z]");
        for (int c = 3; c >= -3; c--) {
            out.put(1, c, 5, "minecraft:stripped_dark_oak_log[axis=z]");
        }
        for (int a = 0; a >= -2; a--) {
            out.put(a, 3, 6, "minecraft:dark_oak_slab[type=bottom]");
            out.put(a, 4, 6, "minecraft:dark_oak_slab[type=bottom]");
        }
        out.put(1, 0, 4, "minecraft:chain");
        out.put(1, 0, 3, "minecraft:lantern[hanging=true]");
        // on the other side the way out hangs in what was a door
        for (int s = -1; s <= 1; s += 2) {
            for (int u = 1; u <= 3; u++) {
                out.put(2 * s, -4, u, "minecraft:stripped_dark_oak_log");
            }
            out.put(2 * s, -4, 4, "minecraft:stripped_dark_oak_log");
            out.put(s, -4, 5, "minecraft:dark_oak_stairs[facing=" + (s < 0 ? "east" : "west") + ",half=bottom]");
            out.put(2 * s, -4, 5, "minecraft:dark_oak_slab[type=bottom]");
        }
        for (int a = -1; a <= 1; a++) {
            out.put(a, -4, 4, "minecraft:stripped_dark_oak_log[axis=x]");
            out.put(a, -3, 1, "minecraft:light_blue_carpet");
        }
        out.put(0, -4, 5, "minecraft:dark_oak_planks");
        out.put(3, -3, 1, "minecraft:dark_oak_stairs[facing=south,half=bottom]");
        out.put(-3, -3, 1, "minecraft:dark_oak_fence");
        out.put(-3, -3, 2, "minecraft:dark_oak_fence");
        out.put(-3, -3, 3, "minecraft:lantern");
        out.put(-3, 3, 1, "minecraft:potted_fern");
        // and before the way to the nest two teeth, and what is woven grows up them
        for (int s = -1; s <= 1; s += 2) {
            tooth(out, HALL_R - 1, 3 * s, 1, 5, true);
            out.put(HALL_R - 2, 3 * s, 1, WATTLE);
            out.put(HALL_R - 2, 3 * s, 2, twigs("up"));
            out.put(HALL_R - 1, 2 * s, 1, twigs(s < 0 ? "south" : "north"));
            tooth(out, -HALL_R + 1, 3 * s, 1, 2, true);
        }
    }

    /** The tongue between the cloakroom and the round floor, one column of it. */
    public static void tongue(long seed, int a, Put out) {
        for (int c = -1; c <= 1; c++) {
            out.put(a, c, 0, c == 0 ? FLEECE : WATTLE);
            out.put(a, c, -1, WATTLE);
        }
        for (int s = -1; s <= 1; s += 2) {
            out.put(a, 2 * s, 0, Math.floorMod(a, 2) == 0 ? fang(s < 0 ? "north" : "south", 0) : twigs(s < 0 ? "north" : "south"));
        }
    }

    // ------------------------------------------------------------------------------------------------ what hangs about

    /** How many pieces there are of what has fallen out of its mouth. */
    public static final int LOST = 10;

    /** One of the pieces, with its middle at the nought of what takes it. */
    public static void lost(long seed, int which, Put out) {
        Random r = new Random(seed * 53L + which * 1009L);
        switch (Math.floorMod(which, LOST)) {
            case 0 -> {
                // a flight of stairs that leads up to nothing
                for (int k = 0; k < 6; k++) {
                    for (int c = -1; c <= 1; c++) {
                        out.put(k - 3, c, k, "minecraft:dark_oak_stairs[facing=east,half=bottom]");
                        if (k > 0) {
                            out.put(k - 3, c, k - 1, c == 0 || k < 4 ? "minecraft:dark_oak_planks" : "minecraft:dark_oak_stairs[facing=west,half=top]");
                        }
                    }
                    out.put(k - 3, -1, k + 1, "minecraft:dark_oak_fence");
                }
                out.put(2, -1, 7, "minecraft:lantern");
            }
            case 1 -> {
                // somebody's washing
                for (int s = -1; s <= 1; s += 2) {
                    out.put(3 * s, 0, -1, "minecraft:grass_block");
                    for (int u = 0; u <= 3; u++) {
                        out.put(3 * s, 0, u, "minecraft:birch_fence");
                    }
                }
                String[] cloth = {"white", "light_blue", "white", "pink", "white"};
                for (int a = -2; a <= 2; a++) {
                    out.put(a, 0, 3, "minecraft:chain[axis=x]");
                    out.put(a, 0, -1, r.nextInt(3) == 0 ? "minecraft:coarse_dirt" : "minecraft:grass_block");
                    if (a != 1) {
                        out.put(a, 0, 2, "minecraft:" + cloth[a + 2] + "_wall_banner[facing=north]");
                    }
                }
                out.put(1, 0, 0, "minecraft:barrel[facing=up]");
                out.put(-2, 0, 0, "minecraft:poppy");
                out.put(0, 0, -2, "minecraft:dirt");
                out.put(-1, 0, -2, "minecraft:dirt");
            }
            case 2 -> {
                // a piano, and the stool it was played from
                for (int a = -1; a <= 1; a++) {
                    out.put(a, 0, 0, "minecraft:polished_blackstone");
                    out.put(a, 0, 1, "minecraft:polished_blackstone_stairs[facing=south,half=bottom]");
                    out.put(a, -1, 0, "minecraft:quartz_slab[type=top]");
                }
                out.put(-1, 0, 2, "minecraft:candle[candles=3,lit=true]");
                out.put(1, 0, 2, "minecraft:potted_blue_orchid");
                out.put(0, -3, 0, "minecraft:dark_oak_stairs[facing=north,half=bottom]");
                for (int a = -2; a <= 2; a++) {
                    for (int c = -3; c <= 1; c++) {
                        if (Math.abs(a) + Math.abs(c + 1) <= 3) {
                            out.put(a, c, -1, r.nextInt(4) == 0 ? "minecraft:stripped_oak_log[axis=x]" : "minecraft:oak_planks");
                        }
                    }
                }
            }
            case 3 -> {
                // a chimney that still smokes, with some of its roof
                for (int a = -2; a <= 2; a++) {
                    for (int k = 0; k <= 3; k++) {
                        if (r.nextInt(6) > 0 || Math.abs(a) < 2) {
                            out.put(a, -k, -k, "minecraft:deepslate_tile_stairs[facing=south,half=bottom]");
                            out.put(a, 1 + k, -k, "minecraft:deepslate_tile_stairs[facing=north,half=bottom]");
                            if (k > 0 && Math.abs(a) < 2) {
                                out.put(a, -k, -k - 1, "minecraft:dark_oak_planks");
                            }
                        }
                    }
                }
                for (int u = -1; u <= 2; u++) {
                    for (int c = 0; c <= 1; c++) {
                        out.put(0, c, u, "minecraft:bricks");
                    }
                }
                out.put(0, 0, 3, "minecraft:campfire[lit=true]");
                out.put(0, 1, 3, "minecraft:brick_slab[type=bottom]");
                out.put(-1, -2, -1, "minecraft:oak_trapdoor[facing=north,half=bottom,open=true]");
            }
            case 4 -> {
                // a garden gate with its bit of fence
                for (int a = -3; a <= 3; a++) {
                    out.put(a, 0, -1, "minecraft:grass_block");
                    out.put(a, 1, -1, a == 0 ? "minecraft:dirt_path" : r.nextInt(3) > 0 ? "minecraft:grass_block" : "minecraft:rooted_dirt");
                    out.put(a, -1, -1, a == 0 ? "minecraft:dirt_path" : "minecraft:grass_block");
                    if (Math.abs(a) < 3) {
                        out.put(a, 0, -2, "minecraft:dirt");
                    }
                    if (Math.abs(a) < 2) {
                        out.put(a, 0, -3, r.nextBoolean() ? "minecraft:hanging_roots" : "minecraft:rooted_dirt");
                    }
                    if (a != 0) {
                        out.put(a, 0, 0, "minecraft:oak_fence[" + (a > -3 ? "west=true," : "") + (a < 3 ? "east=true" : "east=false") + "]");
                    }
                }
                out.put(0, 0, 0, "minecraft:oak_fence_gate[facing=south,open=true]");
                out.put(1, 0, 1, "minecraft:lantern");
                out.put(-2, 1, 0, "minecraft:sunflower[half=lower]");
                out.put(-2, 1, 1, "minecraft:sunflower[half=upper]");
                out.put(2, 1, 0, "minecraft:rose_bush[half=lower]");
                out.put(2, 1, 1, "minecraft:rose_bush[half=upper]");
                out.put(3, -1, 0, "minecraft:cornflower");
                out.put(-1, -1, 0, "minecraft:grass");
            }
            case 5 -> {
                // a clock out of somebody's hall, on its side
                for (int a = -3; a <= 2; a++) {
                    out.put(a, 0, 0, a == 2 ? "minecraft:stripped_dark_oak_log[axis=x]" : a == 1 ? "dreamrift:moon_glass" : "minecraft:dark_oak_planks");
                    if (a < 2) {
                        out.put(a, 1, 0, "minecraft:dark_oak_trapdoor[facing=south,half=bottom,open=true]");
                    }
                }
                out.put(3, 0, 0, "minecraft:dark_oak_stairs[facing=west,half=bottom]");
                out.put(-1, 0, 1, "minecraft:chain[axis=x]");
                out.put(-2, 0, 1, "minecraft:bell[attachment=floor,facing=east]");
            }
            case 6 -> {
                // an arch of a bridge
                for (int a = -4; a <= 4; a++) {
                    int u = 2 - a * a / 6;
                    for (int c = -1; c <= 1; c++) {
                        if (Math.abs(a) == 4 && r.nextBoolean()) {
                            continue;
                        }
                        out.put(a, c, u, r.nextInt(4) == 0 ? "minecraft:mossy_cobblestone" : "minecraft:stone_bricks");
                        if (Math.abs(a) >= 2) {
                            out.put(a, c, u - 1, "minecraft:cobblestone");
                        }
                    }
                    for (int c : new int[]{-1, 1}) {
                        if (Math.abs(a) < 4) {
                            out.put(a, c, u + 1, "minecraft:stone_brick_wall");
                        }
                    }
                }
                out.put(0, -1, 4, "minecraft:lantern");
            }
            case 7 -> {
                // a swing without its garden
                for (int s = -1; s <= 1; s += 2) {
                    for (int u = -1; u <= 3; u++) {
                        out.put(2 * s, 0, u, "minecraft:stripped_birch_log");
                    }
                    out.put(2 * s, 0, -2, "minecraft:grass_block");
                    out.put(2 * s, 1, -2, "minecraft:grass_block");
                    out.put(2 * s, 1, -1, s < 0 ? "minecraft:dandelion" : "minecraft:grass");
                }
                for (int a = -2; a <= 2; a++) {
                    out.put(a, 0, 4, "minecraft:stripped_birch_log[axis=x]");
                    if (Math.abs(a) < 2) {
                        out.put(a, 0, -2, r.nextInt(3) == 0 ? "minecraft:coarse_dirt" : "minecraft:grass_block");
                    }
                }
                for (int u = 1; u <= 3; u++) {
                    out.put(0, 0, u, "minecraft:chain");
                }
                out.put(0, 0, 0, "minecraft:birch_slab[type=bottom]");
            }
            case 8 -> {
                // the corner of a room, papered
                for (int a = -2; a <= 1; a++) {
                    for (int c = -1; c <= 2; c++) {
                        if (a + 2 + (2 - c) < 6) {
                            out.put(a, c, -1, "minecraft:birch_planks");
                        }
                    }
                }
                for (int k = -2; k <= 1; k++) {
                    int high = k == 1 ? 1 : k == 0 ? 2 : 3;
                    for (int u = 0; u <= high; u++) {
                        boolean pane = k == -1 && (u == 1 || u == 2);
                        out.put(k, 2, u, pane ? "minecraft:light_blue_stained_glass_pane[east=true,west=true]" : u == 0 ? "minecraft:stripped_birch_log[axis=x]" : "minecraft:pink_terracotta");
                        if (k > -2) {
                            out.put(-2, 2 - (k + 2), u, u == 0 ? "minecraft:stripped_birch_log[axis=z]" : "minecraft:pink_terracotta");
                        }
                    }
                }
                out.put(-1, 1, 0, "dreamrift:music_box");
                out.put(0, 1, 0, "minecraft:light_blue_bed[facing=east,part=foot]");
                out.put(1, 1, 0, "minecraft:light_blue_bed[facing=east,part=head]");
                out.put(-1, 0, 0, "minecraft:yellow_carpet");
                out.put(0, 0, 0, "minecraft:yellow_carpet");
            }
            default -> {
                // a crown of a tree with a nest box, bitten through below
                for (int a = -3; a <= 3; a++) {
                    for (int c = -3; c <= 3; c++) {
                        for (int u = -1; u <= 3; u++) {
                            double q = a * a / 8.0 + c * c / 8.0 + (u - 0.8) * (u - 0.8) / 3.6;
                            if (q + (r.nextDouble() - 0.5) * 0.3 < 1.0 && !(a == 0 && c == 0 && u < 2)) {
                                out.put(a, c, u, "dreamrift:sleep_leaves[persistent=true]");
                            }
                        }
                    }
                }
                for (int u = -3; u < 2; u++) {
                    out.put(0, 0, u, "dreamrift:sleep_log");
                }
                out.put(2, 0, -2, "minecraft:lantern[hanging=true]");
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ inside it

    /** What lies about in the small dream inside the Eater, a room of five by four by five with its corner at one, one, one: along x, across z, up from the floor at one. */
    public static final int INSIDES = 4;

    public static void inside(int which, Put out) {
        switch (Math.floorMod(which, INSIDES)) {
            case 0 -> {
                out.put(1, 1, 1, "minecraft:light_blue_bed[facing=east,part=foot]");
                out.put(2, 1, 1, "minecraft:light_blue_bed[facing=east,part=head]");
                out.put(1, 5, 1, "dreamrift:music_box");
                out.put(3, 3, 4, "minecraft:lantern[hanging=true]");
                out.put(3, 3, 1, "minecraft:light_blue_carpet");
                out.put(2, 3, 1, "minecraft:light_blue_carpet");
            }
            case 1 -> {
                out.put(5, 5, 1, "minecraft:bookshelf");
                out.put(5, 5, 2, "minecraft:candle[candles=2,lit=true]");
                out.put(4, 5, 1, "minecraft:dark_oak_stairs[facing=west,half=bottom]");
                out.put(1, 1, 1, "minecraft:potted_blue_orchid");
                out.put(3, 3, 4, "minecraft:lantern[hanging=true]");
                out.put(3, 3, 1, "minecraft:purple_carpet");
                out.put(3, 2, 1, "minecraft:purple_carpet");
            }
            case 2 -> {
                out.put(1, 5, 1, "minecraft:spruce_planks");
                out.put(1, 5, 2, "minecraft:candle_cake[lit=true]");
                out.put(2, 5, 1, "minecraft:dark_oak_stairs[facing=east,half=bottom]");
                out.put(5, 1, 1, "dreamrift:alarm_clock");
                out.put(3, 3, 4, "minecraft:lantern[hanging=true]");
                out.put(3, 3, 1, "minecraft:white_carpet");
            }
            default -> {
                out.put(5, 1, 1, "minecraft:potted_azure_bluet");
                out.put(5, 5, 1, "dreamrift:night_candle[lit=true]");
                out.put(1, 1, 1, "minecraft:moss_carpet");
                out.put(1, 2, 1, "minecraft:moss_carpet");
                out.put(2, 1, 1, "minecraft:moss_carpet");
                out.put(3, 3, 4, "minecraft:chain");
                out.put(3, 3, 3, "minecraft:lantern[hanging=true]");
            }
        }
    }
}
