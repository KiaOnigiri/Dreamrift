package com.windykindy49.dreamrift.hotel;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Where somebody has been. The last quarter of a minute is kept step by step, with how they stood and what was in their hand: whoever walks ten seconds behind them walks by it. And the whole
 * night is kept room by room, as a road of dots, until the next one is over: the floor of yesterday is made out of that.
 */
public final class Trace {
    /** How many steps are kept, one a tick; and how far behind its owner an echo walks. */
    public static final int KEPT = 280, DELAY = 200;
    public static final int SNEAKS = 1, RUNS = 2, STRIKES = 4, SITS = 8, LIES = 16, AIR = 32, USES = 64, LEAPT = 128;

    /** How somebody was in one tick. */
    public static final class Step {
        public double x, y, z;
        public float yaw, pitch;
        public int how;
        public ItemStack hand = ItemStack.EMPTY;
        /** The room it was in, or null. */
        public Room room;

        public Vec3d pos() {
            return new Vec3d(this.x, this.y, this.z);
        }

        public boolean is(int what) {
            return (this.how & what) != 0;
        }

        Step copy() {
            Step s = new Step();
            s.x = this.x;
            s.y = this.y;
            s.z = this.z;
            s.yaw = this.yaw;
            s.pitch = this.pitch;
            s.how = this.how;
            s.hand = this.hand;
            s.room = this.room;
            return s;
        }

        /** Takes down how this player is now. */
        public void of(PlayerEntity p, Step before) {
            this.x = p.getX();
            this.y = p.getY();
            this.z = p.getZ();
            this.yaw = p.getYaw();
            this.pitch = p.getPitch();
            boolean lies = com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity.feet(p) != null;
            // (a swing is in its first tick only once)
            this.how = (p.isSneaking() ? SNEAKS : 0) | (p.isSprinting() ? RUNS : 0) | (p.handSwinging && p.handSwingTicks <= 0 ? STRIKES : 0) | (p.hasVehicle() ? SITS : 0) | (lies ? LIES : 0)
                | (p.isOnGround() || p.hasVehicle() ? 0 : AIR) | (p.isUsingItem() ? USES : 0);
            if (before != null && MathHelper.square(before.x - this.x) + MathHelper.square(before.z - this.z) + MathHelper.square(before.y - this.y) > 9.0) {
                this.how |= LEAPT;
            }
            ItemStack held = p.getMainHandStack();
            this.hand = before != null && ItemStack.areEqual(before.hand, held) ? before.hand : held.copy();
        }
    }

    private final Step[] ring = new Step[KEPT];
    /** How many ticks have been taken down in all. */
    private int ticks;

    public Trace() {
        for (int i = 0; i < KEPT; i++) {
            this.ring[i] = new Step();
        }
    }

    /** Takes down one more tick. */
    public void note(PlayerEntity p, Room room) {
        Step before = this.ticks == 0 ? null : this.ring[(this.ticks - 1) % KEPT];
        Step now = this.ring[this.ticks % KEPT];
        now.of(p, before);
        now.room = room;
        this.ticks++;
    }

    /** How they were so many ticks ago, 0 for now; null if that is not known. What is given goes on being written over: it is to be read at once. */
    public Step ago(int ticks) {
        return ticks < 0 || ticks >= KEPT - 1 || ticks >= this.ticks ? null : this.ring[(this.ticks - 1 - ticks) % KEPT];
    }

    /** The last so many ticks, the oldest first, to be kept. */
    public List<Step> last(int ticks) {
        List<Step> out = new ArrayList<>();
        for (int i = Math.min(ticks, Math.min(this.ticks, KEPT - 1)) - 1; i >= 0; i--) {
            out.add(this.ago(i).copy());
        }
        return out;
    }

    public void forget() {
        this.ticks = 0;
    }

    // ------------------------------------------------------------------------------------------------ a whole night

    /** One room somebody went through, and the road they took through it. */
    public static final class Visit {
        /** So many dots at most to a room: when there are more, every other one is forgotten, and from then on they lie twice as far apart. */
        private static final int MOST = 240;
        public final String plan, decor;
        public final int number;
        public final boolean flip;
        public final long seed;
        /** What they have looked into, as cells of the room. */
        public final List<BlockPos> opened = new ArrayList<>();
        private final List<Long> dots = new ArrayList<>();
        private int every = 4, wait;

        Visit(String plan, String decor, int number, boolean flip, long seed) {
            this.plan = plan;
            this.decor = decor;
            this.number = number;
            this.flip = flip;
            this.seed = seed;
        }

        /** How many ticks lie between two dots. */
        public int every() {
            return this.every;
        }

        public int length() {
            return this.dots.size();
        }

        void dot(Room r, PlayerEntity p) {
            if (this.wait-- > 0) {
                return;
            }
            this.wait = this.every - 1;
            this.dots.add(pack(p.getX() - r.at.getX(), p.getY() - r.at.getY(), p.getZ() - r.at.getZ(), p.getYaw(), p.isSneaking() ? 1 : 0));
            if (this.dots.size() >= MOST) {
                for (int i = 0; i < this.dots.size(); i++) {
                    this.dots.remove(i);
                }
                this.every *= 2;
            }
        }

        /** Sixteenths of a block from the corner of the room, 256 parts of a whole turn. */
        private static long pack(double x, double y, double z, float yaw, int how) {
            long a = MathHelper.clamp((int)Math.round(x * 16.0) + 64, 0, 8191), b = MathHelper.clamp((int)Math.round(y * 16.0) + 64, 0, 8191), c = MathHelper.clamp((int)Math.round(z * 16.0) + 64, 0, 8191);
            return a | b << 13 | c << 26 | (long)(MathHelper.floor(yaw * 256.0F / 360.0F) & 255) << 39 | (long)(how & 15) << 47;
        }

        /** Where they were at this dot, from the corner of the room. */
        public Vec3d at(int i) {
            long d = this.dots.get(MathHelper.clamp(i, 0, this.dots.size() - 1));
            return new Vec3d(((d & 8191L) - 64L) / 16.0, ((d >> 13 & 8191L) - 64L) / 16.0, ((d >> 26 & 8191L) - 64L) / 16.0);
        }

        public float yaw(int i) {
            return (this.dots.get(MathHelper.clamp(i, 0, this.dots.size() - 1)) >> 39 & 255L) * 360.0F / 256.0F;
        }

        public boolean sneaks(int i) {
            return (this.dots.get(MathHelper.clamp(i, 0, this.dots.size() - 1)) >> 47 & 1L) != 0L;
        }

        NbtCompound write() {
            NbtCompound n = new NbtCompound();
            n.putString("plan", this.plan);
            n.putString("decor", this.decor);
            n.putInt("number", this.number);
            n.putBoolean("flip", this.flip);
            n.putLong("seed", this.seed);
            n.putInt("every", this.every);
            n.putLongArray("dots", this.dots.stream().mapToLong(Long::longValue).toArray());
            n.putLongArray("opened", this.opened.stream().mapToLong(BlockPos::asLong).toArray());
            return n;
        }

        static Visit read(NbtCompound n) {
            Visit v = new Visit(n.getString("plan"), n.getString("decor"), n.getInt("number"), n.getBoolean("flip"), n.getLong("seed"));
            v.every = Math.max(1, n.getInt("every"));
            for (long d : n.getLongArray("dots")) {
                v.dots.add(d);
            }
            for (long d : n.getLongArray("opened")) {
                v.opened.add(BlockPos.fromLong(d));
            }
            return v;
        }

        /** A road nobody has walked, for a night of which only the rooms are known: points one dot apart, from the corner of the room. */
        public void road(List<Vec3d> way, int every) {
            this.every = every;
            this.dots.clear();
            for (int i = 0; i < way.size(); i++) {
                Vec3d a = way.get(i), b = way.get(Math.min(way.size() - 1, i + 1)), c = i == way.size() - 1 && i > 0 ? way.get(i - 1) : null;
                double dx = c == null ? b.x - a.x : a.x - c.x, dz = c == null ? b.z - a.z : a.z - c.z;
                this.dots.add(pack(a.x, a.y, a.z, (float)(MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F, 0));
            }
        }
    }

    /** The rooms of the night that goes on. */
    private final List<Visit> night = new ArrayList<>();
    private Room in;

    /** Goes along with somebody through the rooms, for the record of the night. */
    void follow(Room r, PlayerEntity p) {
        if (r == null || r.lane == null || r.order < 1 || r.plan.kind.equals("passage")) {
            this.in = null;
            return;
        }
        if (this.in != r) {
            this.in = r;
            Visit v = this.of(r);
            if (v == null) {
                this.night.add(new Visit(r.plan.id.getPath(), r.decor == null ? "" : r.decor.id, r.number, r.flip, r.seed));
            }
        }
        this.of(r).dot(r, p);
    }

    private Visit of(Room r) {
        for (int i = this.night.size() - 1; i >= 0; i--) {
            Visit v = this.night.get(i);
            if (v.number == r.number && v.seed == r.seed) {
                return v;
            }
        }
        return null;
    }

    /** They have looked into something. */
    void opened(Room r, BlockPos pos) {
        Visit v = r == null ? null : this.of(r);
        if (v != null) {
            v.opened.add(pos.subtract(r.at));
        }
    }

    /** The night is over: it takes the place of the one before it, if there was anything in it. */
    void keep(HotelGuest g) {
        if (this.night.size() < 3) {
            return;
        }
        NbtList list = new NbtList();
        for (Visit v : this.night.subList(Math.max(0, this.night.size() - 24), this.night.size())) {
            if (v.length() > 1) {
                list.add(v.write());
            }
        }
        g.raw().put("lastNight", list);
    }

    /** The rooms of the last night, in the order they were gone through. Empty if nothing is known of it. */
    public static List<Visit> last(HotelGuest g) {
        List<Visit> out = new ArrayList<>();
        for (NbtElement e : g.raw().getList("lastNight", NbtElement.COMPOUND_TYPE)) {
            Visit v = Visit.read((NbtCompound)e);
            if (v.length() > 1) {
                out.add(v);
            }
        }
        return out;
    }

    /** The kinds of rooms that can be gone through again as they were: those with nothing in them that is over when it has been found out. */
    static final Set<String> AGAIN = Set.of("plain", "many_doors", "phone", "piano");
}
