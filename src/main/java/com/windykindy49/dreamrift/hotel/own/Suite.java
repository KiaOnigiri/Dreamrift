package com.windykindy49.dreamrift.hotel.own;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * A number of somebody's own: whose it is, how large, which keys fit it, on which doors its plate hangs, and who is inside. Where it lies in its world
 * follows from its place in the list and from nothing else, so its number can be changed without a block of it being moved.
 */
public final class Suite {
    /** So far apart they lie, in blocks: nobody in the one sees or stirs anything of the other. */
    public static final int CELL = 1024, FLOOR = 16;
    /** By size: how wide a number is, how deep and how high, inside of its walls. */
    public static final int[] WIDE = {9, 17, 33}, DEEP = {9, 17, 33}, HIGH = {5, 7, 12};
    /** What the sizes are called in the texts. */
    public static final String[] SIZE = {"room", "suite", "penthouse"};

    /** A key that has been cut for somebody else. */
    public static final class Second {
        /** What the key and the lock have in common. */
        public final int serial;
        /** Who has used it last, "" for nobody yet. */
        public String who = "";
        UUID whose;

        Second(int serial) {
            this.serial = serial;
        }
    }

    /** A door with the plate of the number on it. */
    public static final class Hung {
        public final String world;
        public final BlockPos pos;
        /** On which side of the closed door the plate hangs. */
        public final Direction side;
        /** The dawn after which the plate has settled, counted from the first day of the world; and the latest moment it does, by the age of the world. */
        final long dawn, by;
        public boolean settled;
        /** Where on the common plane this door stands too, or null. */
        BlockPos plane;
        /** When a place for it was looked for there last, by the ticks of the server. */
        int sought = -1000;
        /** What the door looks like, as it was last seen. */
        BlockState look;

        Hung(String world, BlockPos pos, Direction side, long dawn, long by) {
            this.world = world;
            this.pos = pos.toImmutable();
            this.side = side;
            this.dawn = dawn;
            this.by = by;
        }

        NbtCompound write() {
            NbtCompound n = new NbtCompound();
            n.putString("world", this.world);
            n.putLong("pos", this.pos.asLong());
            n.putInt("side", this.side.getHorizontal());
            n.putLong("dawn", this.dawn);
            n.putLong("by", this.by);
            n.putBoolean("settled", this.settled);
            if (this.plane != null) {
                n.putLong("plane", this.plane.asLong());
            }
            if (this.look != null) {
                n.put("look", NbtHelper.fromBlockState(this.look));
            }
            return n;
        }

        static Hung read(NbtCompound n) {
            Hung h = new Hung(n.getString("world"), BlockPos.fromLong(n.getLong("pos")), Direction.fromHorizontal(n.getInt("side")), n.getLong("dawn"), n.getLong("by"));
            h.settled = n.getBoolean("settled");
            h.plane = n.contains("plane") ? BlockPos.fromLong(n.getLong("plane")) : null;
            BlockState look = n.contains("look") ? NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), n.getCompound("look")) : null;
            h.look = look != null && look.getBlock() instanceof DoorBlock ? look : null;
            return h;
        }

        /** For a door that is only dreamt of. */
        Hung asSettled(BlockState look) {
            this.settled = true;
            this.look = look;
            return this;
        }

        public boolean is(String world, BlockPos pos) {
            return this.pos.equals(pos) && this.world.equals(world);
        }
    }

    /** Somebody inside: by which door they came, and so by which they go. */
    public static final class Visit {
        public final UUID who;
        /** The world and the lower half of the door they came by, and which way they walked through it. */
        public final String world;
        public final BlockPos door;
        public final Direction in;
        /** Whether they came in their sleep: then they leave their pockets at the threshold, as anyone does who wakes. */
        public final boolean dream;
        /** The door of the waking world this is, or is the likeness of. */
        final Hung hung;

        Visit(UUID who, String world, BlockPos door, Direction in, boolean dream, Hung hung) {
            this.who = who;
            this.world = world;
            this.door = door.toImmutable();
            this.in = in;
            this.dream = dream;
            this.hung = hung;
        }
    }

    public final int slot;
    public final UUID owner;
    public String ownerName;
    public int number;
    /** What has been paid for, and what stands there; -1 for nothing yet. */
    public int size, laid = -1;
    /** The serial of the key that turns; a new key puts the old one out of use. */
    int key;
    public final List<Second> seconds = new ArrayList<>();
    public final List<Hung> doors = new ArrayList<>();
    /** Who is inside awake, and who in their sleep. One may be both: the body lies in the bed, and its owner comes by in a dream. */
    final Map<UUID, Visit> awake = new HashMap<>(), dreaming = new HashMap<>();
    /** What somebody had in their pockets who left in their sleep: it does not go into a dream, and waits by the threshold. */
    final Map<UUID, NbtList> left = new HashMap<>();
    /** The last night its owner has left by another of their doors than the one they came by. */
    long served = -1L;
    /** The papers and woods it is dressed in, and what hangs outside of its windows tonight. */
    public String decor = "";
    int sky;
    long skyNight = -1L;
    /** The last nights at the end of which the clock has struck here, and somebody has knocked. */
    long warned = -1L, knocked = -1L;

    Suite(int slot, UUID owner, String ownerName) {
        this.slot = slot;
        this.owner = owner;
        this.ownerName = ownerName;
    }

    // ------------------------------------------------------------------------------------------------ where it lies

    /** The lower half of the door on the inside. The room lies to the south of it and grows away from it, to both sides and upwards. */
    public BlockPos door() {
        return new BlockPos(this.slot % 100 * CELL + CELL / 2, FLOOR, this.slot / 100 * CELL + CELL / 2);
    }

    /** The slot that has this point, or -1. */
    public static int slotAt(double x, double z) {
        int i = Math.floorDiv((int)Math.floor(x), CELL), j = Math.floorDiv((int)Math.floor(z), CELL);
        return i < 0 || i >= 100 || j < 0 ? -1 : i + j * 100;
    }

    /** The box of its walls, floor and ceiling at this size: what one can take down and paper anew. Lowest corner, highest corner. */
    int[] walls(int size) {
        BlockPos d = this.door();
        int half = WIDE[size] / 2 + 1;
        return new int[]{d.getX() - half, FLOOR - 1, d.getZ(), d.getX() + half, FLOOR + HIGH[size], d.getZ() + DEEP[size] + 1};
    }

    /** The box round that, of what cannot be taken down. */
    int[] shell(int size) {
        int[] b = this.walls(size);
        return new int[]{b[0] - 1, b[1] - 1, b[2] - 1, b[3] + 1, b[4] + 1, b[5] + 1};
    }

    /** The room itself, as far as somebody can be in it. */
    Box space(int size) {
        int[] b = this.walls(size);
        return new Box(b[0], b[1], b[2], b[3] + 1.0, b[4] + 1.0, b[5] + 1.0);
    }

    /** One step inside, facing the room; on the carpet, if there is one. */
    public Vec3d entry(net.minecraft.world.BlockView room) {
        BlockPos at = this.door().south();
        return Vec3d.ofBottomCenter(at).add(0.0, com.windykindy49.dreamrift.core.Ground.over(room, at), 0.0);
    }

    public boolean contains(Vec3d at) {
        return this.space(Math.max(0, this.laid)).expand(0.3).contains(at);
    }

    // ------------------------------------------------------------------------------------------------ keys and doors

    /** Whether a key with this serial turns here. */
    public boolean fits(int serial) {
        if (serial == this.key) {
            return true;
        }
        for (Second s : this.seconds) {
            if (s.serial == serial) {
                return true;
            }
        }
        return false;
    }

    Second second(int serial) {
        for (Second s : this.seconds) {
            if (s.serial == serial) {
                return s;
            }
        }
        return null;
    }

    public Hung hung(String world, BlockPos pos) {
        for (Hung h : this.doors) {
            if (h.is(world, pos)) {
                return h;
            }
        }
        return null;
    }

    /** Everybody inside, awake or in their sleep. */
    public Collection<Visit> visits() {
        List<Visit> all = new ArrayList<>(this.awake.values());
        all.addAll(this.dreaming.values());
        return all;
    }

    // ------------------------------------------------------------------------------------------------ kept

    NbtCompound write() {
        NbtCompound n = new NbtCompound();
        n.putInt("slot", this.slot);
        n.putUuid("owner", this.owner);
        n.putString("name", this.ownerName);
        n.putInt("number", this.number);
        n.putInt("size", this.size);
        n.putInt("laid", this.laid);
        n.putInt("key", this.key);
        n.putString("decor", this.decor);
        n.putInt("sky", this.sky);
        n.putLong("skyNight", this.skyNight);
        n.putLong("served", this.served);
        NbtList keys = new NbtList();
        for (Second s : this.seconds) {
            NbtCompound c = new NbtCompound();
            c.putInt("serial", s.serial);
            c.putString("who", s.who);
            if (s.whose != null) {
                c.putUuid("whose", s.whose);
            }
            keys.add(c);
        }
        n.put("seconds", keys);
        NbtList hung = new NbtList();
        this.doors.forEach(h -> hung.add(h.write()));
        n.put("doors", hung);
        NbtList in = new NbtList();
        for (Visit v : this.visits()) {
            NbtCompound c = new NbtCompound();
            c.putUuid("who", v.who);
            c.putString("world", v.world);
            c.putLong("door", v.door.asLong());
            c.putInt("in", v.in.getHorizontal());
            c.putBoolean("dream", v.dream);
            c.putInt("hung", this.doors.indexOf(v.hung));
            in.add(c);
        }
        n.put("visits", in);
        NbtList kept = new NbtList();
        this.left.forEach((who, items) -> {
            NbtCompound c = new NbtCompound();
            c.putUuid("who", who);
            c.put("items", items.copy());
            kept.add(c);
        });
        n.put("left", kept);
        return n;
    }

    static Suite read(NbtCompound n) {
        Suite s = new Suite(n.getInt("slot"), n.getUuid("owner"), n.getString("name"));
        s.number = n.getInt("number");
        s.size = Math.max(0, Math.min(2, n.getInt("size")));
        s.laid = Math.min(2, n.getInt("laid"));
        s.key = n.getInt("key");
        s.decor = n.getString("decor");
        s.sky = n.getInt("sky");
        s.skyNight = n.getLong("skyNight");
        s.served = n.getLong("served");
        for (NbtElement e : n.getList("seconds", NbtElement.COMPOUND_TYPE)) {
            Second k = new Second(((NbtCompound)e).getInt("serial"));
            k.who = ((NbtCompound)e).getString("who");
            k.whose = ((NbtCompound)e).containsUuid("whose") ? ((NbtCompound)e).getUuid("whose") : null;
            s.seconds.add(k);
        }
        for (NbtElement e : n.getList("doors", NbtElement.COMPOUND_TYPE)) {
            s.doors.add(Hung.read((NbtCompound)e));
        }
        for (NbtElement e : n.getList("visits", NbtElement.COMPOUND_TYPE)) {
            NbtCompound c = (NbtCompound)e;
            int h = c.getInt("hung");
            Visit v = new Visit(c.getUuid("who"), c.getString("world"), BlockPos.fromLong(c.getLong("door")), Direction.fromHorizontal(c.getInt("in")), c.getBoolean("dream"),
                h >= 0 && h < s.doors.size() ? s.doors.get(h) : null);
            (v.dream ? s.dreaming : s.awake).put(v.who, v);
        }
        for (NbtElement e : n.getList("left", NbtElement.COMPOUND_TYPE)) {
            NbtCompound c = (NbtCompound)e;
            s.left.put(c.getUuid("who"), c.getList("items", NbtElement.COMPOUND_TYPE));
        }
        return s;
    }
}
