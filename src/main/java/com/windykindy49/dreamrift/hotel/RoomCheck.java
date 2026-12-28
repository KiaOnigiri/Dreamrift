package com.windykindy49.dreamrift.hotel;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.EmptyBlockView;

import com.windykindy49.dreamrift.hotel.wing.Twists;

/**
 * Whether what the files say of a room holds together. It is asked once, when the data packs are read, so that whoever writes rooms finds out from the log what is wrong
 * with theirs, and not from behind a door. What cannot stand at all is left out; the rest is only told.
 */
final class RoomCheck {
    /** Rooms in which one simply walks from one door to the other; all the others have ways of their own. */
    private static final Set<String> WALKED = Set.of("plain", "cozy");
    /** The spots a room of a kind, or of a name, cannot do without: whoever runs it goes by them as soon as it is laid. */
    private static final Map<String, List<String>> NEEDS = Map.ofEntries(Map.entry("asleep", List.of("sleeper")), Map.entry("own", List.of("home", "home_to")), Map.entry("long", List.of("gate", "gate_end")), Map.entry("stairs", List.of("turn")),
        Map.entry("falling", List.of("pit", "chandelier")), Map.entry("two_doors", List.of("door2", "curtain_back")), Map.entry("wrong_lift", List.of("lift_front", "lift_back")), Map.entry("void", List.of("void_from", "void_to")),
        Map.entry("dollhouse", List.of("model")), Map.entry("mirror", List.of("other", "other_door", "key", "glass")), Map.entry("twelve", List.of("thirteen")), Map.entry("twelve_last", List.of("thirteen")),
        Map.entry("painting", List.of("inside", "canvas", "back")), Map.entry("door_tree", List.of("bud", "can")), Map.entry("giant", List.of("giant")), Map.entry("knocking", List.of("neighbour")), Map.entry("landing", List.of("curtain_in")),
        Map.entry("passage_in", List.of("curtain_in")));
    /** What a room can say of itself besides, by what it has to be: a number, a list, yes or no, a word. */
    private static final List<String> NUMBERS = List.of("below", "level", "shift", "period", "rise", "side", "down", "up"), LISTS = List.of("span", "walks", "staff", "twists"), EITHER = List.of("beyond", "misplaced", "fear", "again"),
        WORDS = List.of("part", "air", "sky", "lamps", "flip", "of");
    private static final Set<String> MOODS = Set.of("uneasy", "scary", "cozy"), STAFF = Set.of("bellhop", "cart", "paperer", "matron", "neighbour", "oversleeper", "echo");

    private final RoomPlan plan;
    private final Consumer<String> tell;

    private RoomCheck(RoomPlan plan, Consumer<String> tell) {
        this.plan = plan;
        this.tell = t -> tell.accept(plan.id + ": " + t);
    }

    /** Looks a room over in everything it can be dressed in. {@code asked}: which parts the floors ask for, by number. Returns whether it can stand. */
    static boolean stands(RoomPlan plan, List<Decor> worn, Map<Integer, Set<String>> asked, Consumer<String> tell) {
        RoomCheck c = new RoomCheck(plan, tell);
        boolean stands = c.says(asked);
        if (worn.isEmpty()) {
            c.tell.accept(plan.decor.isEmpty() ? "there is no decor for its numbers" : "there is no decor \"" + plan.decor + "\"");
            return false;
        }
        c.blocks(worn);
        stands &= c.spots();
        if (plan.to > 0 && !c.doors(worn.get(0))) {
            return false;
        }
        if (plan.to > 0 && FloorPlan.plays(plan, "key") && !Further.hides(plan, worn.get(0))) {
            c.tell.accept("it plays the part \"key\", but there is nothing in it that can be searched, so its door is never locked");
        }
        if (stands && plan.to > 0 && WALKED.contains(plan.kind)) {
            c.walk(worn.get(0));
        }
        return stands;
    }

    /** What its file says in words. */
    private boolean says(Map<Integer, Set<String>> asked) {
        RoomPlan p = this.plan;
        if (!RoomKinds.has(p.kind)) {
            this.tell.accept("nobody runs a room of the kind \"" + p.kind + "\"; there are " + String.join(", ", RoomKinds.names()));
            return false;
        }
        // (whatever is not of the right kind is found out here, and not by whoever is in the room already)
        NUMBERS.forEach(k -> JsonHelper.getInt(p.args, k, 0));
        LISTS.forEach(k -> JsonHelper.getArray(p.args, k, null));
        EITHER.forEach(k -> JsonHelper.getBoolean(p.args, k, false));
        WORDS.forEach(k -> JsonHelper.getString(p.args, k, ""));
        if (!MOODS.contains(p.mood) && p.to > 0) {
            this.tell.accept("the mood \"" + p.mood + "\" is not known; there are uneasy, scary and cozy");
        }
        if (!p.behind.isEmpty()) {
            Identifier sound = Identifier.tryParse(p.behind.indexOf(':') < 0 ? "dreamrift:" + p.behind : p.behind);
            if (sound == null || !Registries.SOUND_EVENT.containsId(sound)) {
                this.tell.accept("there is no sound \"" + p.behind + "\" to be heard through its door");
            }
        }
        for (String[] list : new String[][]{{"staff", String.join(", ", STAFF)}, {"twists", String.join(", ", Twists.names())}}) {
            JsonArray names = JsonHelper.getArray(p.args, list[0], new JsonArray());
            for (JsonElement e : names) {
                // (two of the staff may come at once: one+other)
                if (!List.of(list[1].split(", ")).containsAll(List.of(e.getAsString().split(list[0].equals("staff") ? "\\+" : ",")))) {
                    this.tell.accept("\"" + list[0] + "\" has \"" + e.getAsString() + "\", which is not known; there are " + list[1]);
                }
            }
        }
        if (p.to == 0 && p.from == 0) {
            return true;
        }
        if (p.from < 1 || p.to < p.from) {
            this.tell.accept("its numbers are " + p.from + " to " + p.to + "; they begin with 1, and the first is not greater than the last");
            return false;
        }
        String part = JsonHelper.getString(p.args, "part", "plain");
        boolean comes = false;
        for (Map.Entry<Integer, Set<String>> e : asked.entrySet()) {
            boolean here = e.getKey() > Further.HOUSE ? Further.suits(p) : p.suits(e.getKey());
            for (String one : part.split(",")) {
                comes |= here && (e.getValue().contains(one.trim()) || e.getValue().contains("=" + p.name()));
            }
        }
        if (!comes) {
            this.tell.accept("no floor asks for the part \"" + part + "\" behind the numbers " + p.from + " to " + p.to + ", so nobody will ever come to it");
        }
        return true;
    }

    private void blocks(Collection<Decor> worn) {
        Set<String> told = new HashSet<>();
        for (Decor d : worn) {
            for (int i = 1; i < this.plan.palette.length; i++) {
                String spec = this.plan.palette[i];
                if (d.state(spec) == null && told.add(d.dress(spec))) {
                    this.tell.accept("there is no block \"" + d.dress(spec).replace(Decor.LOOSE, "") + "\"" + (spec.indexOf('{') < 0 ? "" : " (\"" + spec.replace(Decor.LOOSE, "") + "\" in the decor \"" + d.id + "\")"));
                }
            }
        }
    }

    /** Whether every spot is there that the room cannot do without, and what is said of it can be made out. */
    private boolean spots() {
        boolean all = true;
        for (String what : new String[]{this.plan.kind, this.plan.name()}) {
            for (String need : NEEDS.getOrDefault(what, List.of())) {
                if (this.plan.spot(need) == null) {
                    this.tell.accept("a room of the kind \"" + what + "\" needs the spot \"" + need + "\"");
                    all = false;
                }
            }
        }
        if (this.plan.kind.equals("one_lamp") && JsonHelper.getArray(this.plan.args, "span", new JsonArray()).size() != 4) {
            this.tell.accept("a room of the kind \"one_lamp\" needs \"span\": four numbers, from where to where its floor is laid out board by board");
            all = false;
        }
        for (RoomPlan.Spot s : this.plan.spots) {
            if (s.id().equals("cat") && !s.arg().isEmpty() && !s.arg().matches("-?\\d+(\\.\\d+)?")) {
                this.tell.accept("what is said of the spot \"cat\" besides is how high over the floor it lies, a number, and not \"" + s.arg() + "\"");
                all = false;
            }
            if (s.x() < 0 || s.y() < 0 || s.z() < 0 || s.x() >= this.plan.sx || s.y() >= this.plan.sy || s.z() >= this.plan.sz) {
                this.tell.accept("the spot \"" + s.id() + "\" at " + s.x() + " " + s.y() + " " + s.z() + " is outside the room, which is " + this.plan.sx + " x " + this.plan.sy + " x " + this.plan.sz);
            }
        }
        return all;
    }

    /** The way in is a gap in the near wall. The door that leads on is hung by the hotel in the far one, whatever stands there. */
    private boolean doors(Decor d) {
        boolean both = true;
        for (boolean in : new boolean[]{true, false}) {
            String name = in ? "in" : "out", wall = in ? "near wall, where z is 0" : "far wall, where z is " + (this.plan.sz - 1);
            RoomPlan.Spot s = in ? this.plan.in : this.plan.out;
            if (s == null) {
                this.tell.accept("it has no spot \"" + name + "\": the lower half of the " + (in ? "way in" : "door that leads on") + ", in the " + wall);
                both = false;
                continue;
            }
            if (s.z() != (in ? 0 : this.plan.sz - 1)) {
                this.tell.accept("\"" + name + "\" is at " + s.x() + " " + s.y() + " " + s.z() + "; it has to be in the " + wall);
                both = false;
                continue;
            }
            for (int y = s.y(); y < s.y() + 2; y++) {
                BlockState st = this.state(d, s.x(), y, s.z());
                if (y >= this.plan.sy) {
                    this.tell.accept("there is no room for the door at \"" + name + "\": it is two blocks high, and the room ends below " + s.x() + " " + y + " " + s.z());
                } else if (st != null && !this.shape(st).isEmpty()) {
                    this.tell.accept("\"" + name + "\" needs a gap one block wide and two high; there is " + Registries.BLOCK.getId(st.getBlock()) + " at " + s.x() + " " + y + " " + s.z());
                }
            }
        }
        return both;
    }

    // ------------------------------------------------------------------------------------------------ on foot

    /** Where the hotel hangs the door that leads on: what the room has there is taken out for it. */
    private boolean leads(int x, int y, int z) {
        RoomPlan.Spot out = this.plan.out;
        return out != null && x == out.x() && z == out.z() && (y == out.y() || y == out.y() + 1);
    }

    private BlockState state(Decor d, int x, int y, int z) {
        if (x < 0 || y < 0 || z < 0 || x >= this.plan.sx || y >= this.plan.sy || z >= this.plan.sz || this.leads(x, y, z)) {
            return null;
        }
        short c = this.plan.cells[x + this.plan.sx * (z + this.plan.sz * y)];
        BlockState st = c == 0 ? null : d.state(this.plan.palette[c]);
        return st == null || st.isAir() ? null : st;
    }

    private final Map<BlockState, VoxelShape> shapes = new HashMap<>();

    private VoxelShape shape(BlockState st) {
        return this.shapes.computeIfAbsent(st, k -> k.getBlock() instanceof DoorBlock || k.getBlock() instanceof FenceGateBlock ? net.minecraft.util.shape.VoxelShapes.empty() : k.getCollisionShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN));
    }

    /** How high what is in this cell stands in it: 0 for nothing. */
    private double top(Decor d, int x, int y, int z) {
        BlockState st = this.state(d, x, y, z);
        VoxelShape s = st == null ? null : this.shape(st);
        return s == null || s.isEmpty() ? 0.0 : s.getMax(Direction.Axis.Y);
    }

    private boolean free(Decor d, int x, int y, int z) {
        return y >= this.plan.sy || this.top(d, x, y, z) <= 0.6;
    }

    private boolean wet(Decor d, int x, int y, int z) {
        BlockState st = this.state(d, x, y, z);
        return st != null && !st.getFluidState().isEmpty();
    }

    /** What one climbs or swims in, and stands on as if it were a floor. */
    private boolean bears(Decor d, int x, int y, int z) {
        BlockState st = this.state(d, x, y, z);
        return st != null && (st.isIn(BlockTags.CLIMBABLE) || !st.getFluidState().isEmpty());
    }

    private boolean stood(Decor d, int x, int y, int z) {
        return this.free(d, x, y, z) && this.free(d, x, y + 1, z) && (this.top(d, x, y, z) > 0.0 || this.top(d, x, y - 1, z) > 0.6 || this.bears(d, x, y, z) || this.bears(d, x, y - 1, z));
    }

    /** Goes through the room as somebody would who can do no more than walk, swim, climb a ladder and jump up one block. */
    private void walk(Decor d) {
        RoomPlan p = this.plan;
        Set<BlockPos> been = new HashSet<>();
        Deque<BlockPos> next = new ArrayDeque<>();
        BlockPos from = new BlockPos(p.in.x(), p.in.y(), 0), to = new BlockPos(p.out.x(), p.out.y(), p.sz - 1);
        been.add(from);
        next.add(from);
        boolean there = false;
        while (!next.isEmpty()) {
            BlockPos at = next.poll();
            there |= at.equals(to);
            int x = at.getX(), y = at.getY(), z = at.getZ();
            if (!at.equals(from) && !at.equals(to) && (x == 0 || x == p.sx - 1 || z == 0 || z == p.sz - 1)) {
                this.tell.accept("one can walk out of it through its wall at " + x + " " + y + " " + z);
                return;
            }
            List<BlockPos> to0 = new ArrayList<>();
            if (this.bears(d, x, y, z) && this.free(d, x, y + 2, z)) {
                to0.add(at.up());
            }
            // water that stands over one's head is jumped into, and out of water one lets oneself fall
            for (int up = 1; up <= 3 && this.free(d, x, y + up + 1, z); up++) {
                if (this.wet(d, x, y + up, z)) {
                    to0.add(at.up(up));
                    break;
                }
            }
            for (int down = 1; y >= down && this.free(d, x, y - down, z); down++) {
                if (this.stood(d, x, y - down, z)) {
                    to0.add(at.down(down));
                    break;
                }
            }
            for (Direction side : Direction.Type.HORIZONTAL) {
                int nx = x + side.getOffsetX(), nz = z + side.getOffsetZ();
                if (nx < 0 || nz < 0 || nx >= p.sx || nz >= p.sz) {
                    continue;
                }
                if (this.stood(d, nx, y + 1, nz) && this.free(d, x, y + 2, z)) {
                    to0.add(new BlockPos(nx, y + 1, nz));
                }
                for (int down = 0; this.free(d, nx, y - down, nz) && this.free(d, nx, y - down + 1, nz); down++) {
                    if (y - down < 0) {
                        this.tell.accept("one falls out of it through its floor at " + nx + " 0 " + nz);
                        return;
                    }
                    if (this.stood(d, nx, y - down, nz) || nx == to.getX() && nz == to.getZ() && y - down == to.getY()) {
                        to0.add(new BlockPos(nx, y - down, nz));
                        break;
                    }
                }
            }
            for (BlockPos n : to0) {
                if (been.add(n)) {
                    next.add(n);
                }
            }
        }
        if (!there) {
            this.tell.accept("there is no way on foot from \"in\" to \"out\"");
        }
    }
}
