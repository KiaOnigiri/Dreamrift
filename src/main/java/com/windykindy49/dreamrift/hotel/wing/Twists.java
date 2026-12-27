package com.windykindy49.dreamrift.hotel.wing;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

import com.google.gson.JsonElement;
import net.minecraft.block.BlockState;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.FloorPlan;
import com.windykindy49.dreamrift.hotel.Further;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Plans;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.RoomPlan;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.block.Connects;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import com.windykindy49.dreamrift.hotel.entity.DancerEntity;
import com.windykindy49.dreamrift.registry.ModParticles;

/**
 * What a room beyond the hundredth number can have besides its own: a waltz one may move to and may not move without, somebody who walks behind one, a clock that
 * strikes one out, lamps that are afraid of steps, a floor that hardly holds one, a door that does not count. Beyond the two hundredth number there are two untrue
 * things in every room. Which of them get on with which, and with which rooms, stands here: whatever is put together, there is a way through.
 */
public final class Twists {
    private static final Map<String, Supplier<Twist>> ALL = new LinkedHashMap<>();
    static {
        ALL.put("waltz", Waltz::new);
        ALL.put("steps", Steps::new);
        ALL.put("clock", Clock::new);
        ALL.put("dark", Dark::new);
        ALL.put("feather", Feather::new);
        ALL.put("liar", Liar::new);
        // (this one is no more than a lock: the room itself hides the key)
        ALL.put("locked", null);
    }
    /** What a room of each kind can bear. A kind that is not here bears nothing, unless its plan says so itself ("twists"). */
    private static final Map<String, Set<String>> BEAR = new HashMap<>();
    static {
        bear("plain", "waltz steps clock dark feather liar locked");
        bear("many_doors", "waltz steps clock dark");
        bear("phone", "waltz dark clock feather");
        bear("piano", "dark feather clock liar");
        bear("two_doors", "waltz dark clock feather locked");
        bear("dollhouse", "waltz dark clock feather");
        bear("wrong_lift", "waltz dark clock feather");
        bear("behind", "feather clock");
        bear("long", "steps dark");
        bear("void", "steps");
        bear("stairs", "dark clock");
        bear("falling", "liar");
        bear("breathing", "dark");
        bear("mirror", "clock");
        bear("downpour", "dark");
        bear("flip", "dark");
        bear("painting", "waltz dark clock");
        bear("door_tree", "waltz feather");
        bear("giant", "dark");
        bear("own", "dark waltz");
        bear("asleep", "dark");
        bear("party", "dark");
        bear("ward", "liar");
        bear("sleepers", "dark liar");
        bear("knocking", "dark liar");
        bear("lights_out", "liar");
        bear("cases", "dark");
        bear("nested", "dark");
        bear("watchers", "liar");
        bear("two_times", "dark");
        bear("cords", "dark");
        bear("echo_hall", "dark");
        bear("selves", "waltz");
    }
    /** Which two do not go together: the clock counts with the lamps the dark would put out; a waltz cannot be hurried, nor danced where one floats; and whoever looks for a key looks round. */
    private static final Set<Set<String>> NEVER = Set.of(Set.of("clock", "dark"), Set.of("clock", "waltz"), Set.of("waltz", "feather"), Set.of("steps", "locked"));

    private Twists() {
    }

    private static void bear(String kind, String what) {
        BEAR.put(kind, new LinkedHashSet<>(List.of(what.split(" "))));
    }

    public static Collection<String> names() {
        return ALL.keySet();
    }

    /** What the rooms of this plan can bear, by its kind or by its own word. */
    public static Set<String> bears(RoomPlan plan) {
        if (plan.args.has("twists")) {
            Set<String> out = new LinkedHashSet<>();
            for (JsonElement e : plan.args.getAsJsonArray("twists")) {
                out.add(e.getAsString());
            }
            return out;
        }
        // (a piece of somewhere else, cut out of the world as it is, is hard enough to get through)
        return plan.args.has("of") ? Set.of() : BEAR.getOrDefault(plan.kind, Set.of());
    }

    /** What a plan says of itself, or who comes, that does not go with this one: lamps that burn by a will of their own; something that has to be looked for all over the room; one's own steps, which are heard behind one anyway. */
    private static boolean against(RoomPlan plan, String visitor, String t) {
        return switch (t) {
            case "dark" -> plan.args.has("lamps");
            case "clock" -> plan.args.has("lamps") || Further.searched(plan);
            case "liar" -> Further.searched(plan);
            case "steps" -> Further.searched(plan) || List.of(visitor.split("\\+")).contains("echo");
            default -> false;
        };
    }

    /** Whether the way leads straight on here: whoever has something at their back must not have to turn round. */
    private static boolean straight(RoomPlan plan) {
        return !plan.kind.equals("plain") || plan.args.has("part") && plan.args.get("part").getAsString().equals("plain") && plan.sz >= 16;
    }

    /** Whether there is water in it: one does not stand still in water. */
    private static boolean wet(RoomPlan plan) {
        return plan.air().equals("flood") || plan.id.getPath().contains("pool") || plan.id.getPath().contains("pond");
    }

    public static boolean together(String a, String b) {
        return !a.equals(b) && !NEVER.contains(Set.of(a, b));
    }

    /** Whether this one goes with a room as it is tonight. */
    static boolean fits(RoomPlan plan, boolean key, String visitor, boolean hides, String t) {
        if (!ALL.containsKey(t) || !bears(plan).contains(t) || against(plan, visitor, t)) {
            return false;
        }
        // (the cart is seen by the lamps, the matron by whoever lies still, and none of them waits for a waltz)
        boolean alone = visitor.isEmpty() || !t.equals("waltz") && !t.equals("clock") && !(t.equals("dark") && List.of(visitor.split("\\+")).contains("cart"));
        return alone && switch (t) {
            case "locked" -> !key && hides;
            case "steps" -> !key && straight(plan);
            case "waltz", "feather", "liar" -> !wet(plan);
            default -> true;
        };
    }

    /** Draws so many of them for a room: {@code key} when its door is locked anyway, {@code visitor} when one of the staff is to come, {@code hides} when there is a drawer in it. */
    public static List<String> choose(RoomPlan plan, boolean key, String visitor, boolean hides, int many, Random random) {
        List<String> can = new ArrayList<>(bears(plan)), out = new ArrayList<>();
        can.removeIf(t -> !fits(plan, key, visitor, hides, t));
        while (out.size() < many && !can.isEmpty()) {
            String t = can.remove(random.nextInt(can.size()));
            if (out.stream().allMatch(o -> together(o, t)) && !(t.equals("steps") && out.contains("locked"))) {
                out.add(t);
            }
        }
        return out;
    }

    /** Gives a room that is about to be laid what has been drawn for it. */
    public static void put(Room room, List<String> names) {
        for (String n : names) {
            Supplier<Twist> s = ALL.get(n);
            if (s != null) {
                Twist t = s.get();
                t.room = room;
                room.twists.add(t);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ what they have in common

    /** One of them is behind this guest: it has a line in the booklet now, and a chapter in the book. */
    private static void met(Lodger l, String what) {
        if (l.guest().meet("wing_" + what)) {
            Hotel.learn(l.player(), "wing_" + what);
        }
        Hotel.grant(l.player(), "wing_twist");
        if (l.room != null && ALL.keySet().stream().allMatch(t -> t.equals("locked") || l.guest().met("wing_" + t))) {
            Hotel.grant(l.player(), "wing_twists");
        }
    }

    private static boolean minds(Lodger l) {
        ServerPlayerEntity p = l.player();
        return !l.crossing() && !p.isCreative() && !p.isSpectator() && p.isAlive();
    }

    /** Back to where they came in, with the lights out. */
    private static void again(Room r, Lodger l, float fright) {
        Tremble.fright(l, fright);
        l.player().playSound(HotelSounds.WRONG, SoundCategory.HOSTILE, 0.9F, 1.0F);
        l.stay.carry(l, r, Vec3d.ofBottomCenter(r.entrance()), 0.0F, HotelNet.DARK, null);
    }

    // ------------------------------------------------------------------------------------------------ a waltz

    /** A couple that has strayed out of the ballroom, and their music with them. Nobody moves when it is still; and it never stops without running down first. */
    static final class Waltz extends Twist {
        private static final int[] LONG = {150, 104, 72};
        private static final int SILENCE = 40, MORE = 30, GRACE = 9;
        private DancerEntity couple;
        private boolean plays;
        private int left = 1, silent;
        private Lodger after;

        @Override
        public String id() {
            return "waltz";
        }

        @Override
        public void built() {
            RoomPlan p = this.room.plan;
            Vec3d c = new Vec3d(this.room.at.getX() + p.sx / 2.0, this.room.entrance().getY(), this.room.at.getZ() + p.sz / 2.0);
            this.couple = this.room.spawn(HotelEntities.DANCER, c, 0.0F);
            if (this.couple != null) {
                this.couple.dance(c, Math.max(1.0, p.sx / 2.0 - 2.6), Math.max(1.0, p.sz / 2.0 - 3.0), 0.5, 0.03, this.room.random.nextInt(12));
                this.couple.music(false);
            }
        }

        private void music(boolean on) {
            this.plays = on;
            this.silent = 0;
            this.after = null;
            if (this.couple != null) {
                this.couple.music(on);
            }
            Vec3d at = this.room.space().getCenter();
            if (on) {
                int k = this.room.random.nextInt(3);
                this.left = LONG[k];
                this.room.sound(at, k == 0 ? HotelSounds.WALTZ_LONG : k == 1 ? HotelSounds.WALTZ_SHORT : HotelSounds.WALTZ_FALSE, SoundCategory.RECORDS, 1.8F, 1.0F);
            } else {
                this.left = SILENCE + this.room.random.nextInt(MORE);
                this.room.sound(at, HotelSounds.DANCERS_TURN, SoundCategory.HOSTILE, 0.8F, 1.0F);
            }
        }

        public boolean plays() {
            return this.plays;
        }

        @Override
        public void tick() {
            if (--this.left <= 0) {
                this.music(!this.plays);
            }
            if (this.plays) {
                return;
            }
            this.silent++;
            if (this.after == null) {
                for (Lodger l : this.room.here()) {
                    if (this.silent > GRACE && minds(l) && (l.step.horizontalLength() > 0.05 || l.step.y > 0.15)) {
                        this.after = l;
                        this.left = Math.max(this.left, 70);
                        Tremble.fright(l, 14.0F);
                        if (this.couple != null) {
                            this.couple.looksAt(l.player());
                            this.couple.playSound(HotelSounds.DANCERS_TURN, 1.2F, 0.8F);
                        }
                        return;
                    }
                }
                return;
            }
            Lodger l = this.after;
            if (l.player() == null || l.room != this.room || !minds(l) || this.couple == null) {
                this.after = null;
                return;
            }
            this.couple.glide(l.player().getPos(), 0.34);
            if (this.couple.squaredDistanceTo(l.player()) < 1.6) {
                this.after = null;
                this.couple.music(false);
                if (l.player().getHealth() > 5.0F) {
                    l.player().damage(l.player().getDamageSources().magic(), 4.0F);
                }
                again(this.room, l, 18.0F);
            }
        }

        @Override
        public void left(Lodger l) {
            if (this.past(l)) {
                met(l, this.id());
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ somebody behind

    /** Steps that begin when one walks and stop when one stops, a beat late. Nothing comes of them, unless one looks round. */
    static final class Steps extends Twist {
        /** So many ticks behind, and so near at the least. */
        private static final int LATE = 26, BEAT = 9;
        private static final class Trail {
            final Deque<Vec3d> way = new ArrayDeque<>();
            double walked;
            int beat, since;
        }

        private final Map<UUID, Trail> trails = new HashMap<>();

        @Override
        public String id() {
            return "steps";
        }

        @Override
        public void entered(Lodger l, boolean first) {
            this.trails.put(l.id, new Trail());
        }

        @Override
        public void tick() {
            for (Lodger l : this.room.here()) {
                if (!minds(l)) {
                    this.trails.remove(l.id);
                    continue;
                }
                ServerPlayerEntity p = l.player();
                Trail t = this.trails.computeIfAbsent(l.id, k -> new Trail());
                double by = l.step.horizontalLength();
                if (by > 0.02) {
                    t.walked += by;
                    t.way.addLast(p.getPos());
                    t.since = 0;
                } else {
                    t.since++;
                }
                while (t.way.size() > LATE) {
                    t.way.removeFirst();
                }
                // (whoever has only just come in is alone yet)
                if (t.walked < 3.0 || t.way.isEmpty()) {
                    continue;
                }
                Vec3d at = t.way.getFirst(), to = at.subtract(p.getPos());
                if (by > 0.02 || t.since == BEAT / 2 + 2) {
                    if (++t.beat % BEAT == 0 || t.since > 0) {
                        this.room.sound(at, WingThings.STEP_BEHIND, SoundCategory.HOSTILE, 0.9F, 1.0F);
                    }
                }
                if (to.horizontalLengthSquared() > 0.6 && Math.abs(MathHelper.wrapDegrees((float)Math.toDegrees(Math.atan2(-to.x, to.z)) - p.getYaw())) < 48.0F) {
                    // there is nobody. That is the worst of it
                    this.trails.put(l.id, new Trail());
                    this.room.sound(at, WingThings.TURNED, SoundCategory.HOSTILE, 1.1F, 1.0F);
                    again(this.room, l, 26.0F);
                }
            }
        }

        @Override
        public void left(Lodger l) {
            this.trails.remove(l.id);
            if (this.past(l)) {
                met(l, this.id());
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ a clock

    /** The room is let till the clock has struck thirteen. With every stroke a lamp goes out, from the way in to the way on. */
    static final class Clock extends Twist {
        private final List<BlockPos> lamps = new ArrayList<>();
        private int every, t = -1, struck;

        @Override
        public String id() {
            return "clock";
        }

        /** How long one has here, in ticks: a walk through the room four times over, and more where there is something to be found out. */
        static int time(Room r) {
            RoomPlan p = r.plan;
            int walk = (int)((p.sz + (p.in == null || p.out == null ? 0 : Math.abs(p.out.x() - p.in.x()))) / 0.2158 * 4.0), more = switch (p.kind) {
                case "plain" -> 160;
                case "two_doors", "many_doors", "phone", "piano" -> 400;
                case "mirror", "painting" -> 1300;
                default -> 900;
            };
            return walk + more + (r.wantsKey ? 300 + 70 * r.stashes.size() : 0);
        }

        @Override
        public void built() {
            this.lamps.addAll(this.room.lamps);
            this.lamps.sort(Comparator.comparingInt(BlockPos::getZ));
            this.every = Math.max(30, time(this.room) / 13);
        }

        public int struck() {
            return this.struck;
        }

        @Override
        public void tick() {
            this.t++;
            Vec3d at = this.room.exit == null ? this.room.space().getCenter() : this.room.exit.middle();
            if (this.struck >= 13) {
                return;
            }
            if (this.t % 20 == 10) {
                this.room.sound(at, HotelSounds.CLOCK_TICKS, SoundCategory.BLOCKS, 0.5F + this.struck * 0.05F, 1.0F);
            }
            if (this.t == 0 || this.t % this.every != 0) {
                return;
            }
            this.struck++;
            this.room.sound(at, HotelSounds.CLOCK_STRIKES, SoundCategory.BLOCKS, 0.9F, 0.86F + this.struck * 0.02F);
            int out = this.struck * this.lamps.size() / 13;
            for (int i = 0; i < out; i++) {
                this.room.light(this.lamps.get(i), false);
            }
            if (this.struck == 13) {
                for (Lodger l : this.room.here()) {
                    if (minds(l)) {
                        Tremble.fright(l, 20.0F);
                        l.player().playSound(WingThings.VACATED, SoundCategory.HOSTILE, 1.0F, 1.0F);
                        l.stay.back(l, FloorPlan.back(this.room.number, 1), HotelNet.DARK, null);
                    }
                }
            }
        }

        @Override
        public void left(Lodger l) {
            if (this.past(l)) {
                met(l, this.id());
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ lamps that are afraid

    /** The lamps burn as long as everybody stands. At the first step they go out. */
    static final class Dark extends Twist {
        private boolean lit = true;
        private int still, since;

        @Override
        public String id() {
            return "dark";
        }

        @Override
        public void tick() {
            boolean moves = false;
            List<Lodger> here = this.room.here();
            for (Lodger l : here) {
                moves |= l.step.horizontalLength() > 0.03 && !l.crossing();
            }
            this.still = moves ? 0 : this.still + 1;
            this.since++;
            if (this.lit ? moves && this.since > 6 : this.still > 14) {
                this.lit = !this.lit;
                this.since = 0;
                this.room.light(this.lit);
                this.room.sound(this.room.space().getCenter(), this.lit ? HotelSounds.LAMP_CLICK : HotelSounds.LAMP_BLINKS, SoundCategory.AMBIENT, 0.9F, this.lit ? 1.0F : 0.85F);
            }
            if (!this.lit && this.room.age % 40 == 0) {
                for (Lodger l : here) {
                    if (minds(l) && l.player().getWorld().getLightLevel(net.minecraft.world.LightType.BLOCK, l.player().getBlockPos()) < 5) {
                        Tremble.fright(l, 2.0F);
                    }
                }
            }
        }

        @Override
        public void left(Lodger l) {
            if (this.past(l)) {
                met(l, this.id());
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ hardly any weight

    /** One weighs next to nothing here: a step is a leap, and one comes down again when it suits the room. */
    static final class Feather extends Twist {
        @Override
        public String id() {
            return "feather";
        }

        @Override
        public void tick() {
            if (this.room.age % 5 == 0) {
                RoomPlan p = this.room.plan;
                Random r = this.room.random;
                this.room.world().spawnParticles(ModParticles.DREAM_DUST, this.room.at.getX() + 1.0 + r.nextDouble() * (p.sx - 2), this.room.at.getY() + 1.2 + r.nextDouble() * 2.0, this.room.at.getZ() + 1.0 + r.nextDouble() * (p.sz - 2), 1, 0.2, 0.4, 0.2, 0.0);
            }
            if (this.room.age % 10 == 0) {
                for (Lodger l : this.room.here()) {
                    if (!l.player().isSpectator()) {
                        l.player().addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 30, 0, true, false, false));
                        l.player().addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 30, 3, true, false, false));
                    }
                }
            }
        }

        @Override
        public void left(Lodger l) {
            if (l.player() != null) {
                for (StatusEffect e : new StatusEffect[]{StatusEffects.SLOW_FALLING, StatusEffects.JUMP_BOOST}) {
                    StatusEffectInstance i = l.player().getStatusEffect(e);
                    // (what somebody has drunk themselves stays with them)
                    if (i != null && i.isAmbient() && !i.shouldShowIcon() && i.getDuration() <= 30) {
                        l.player().removeStatusEffect(e);
                    }
                }
            }
            if (this.past(l)) {
                met(l, this.id());
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ a door that does not count

    /** There is one door more than there should be, and its number does not follow. */
    static final class Liar extends Twist {
        private RoomDoor door;

        @Override
        public String id() {
            return "liar";
        }

        public RoomDoor door() {
            return this.door;
        }

        /** A number that is not the next one, though it looks as if it might be. */
        static String number(int next, Random random) {
            String n = Integer.toString(next);
            List<Integer> can = new ArrayList<>(List.of(next + 1, next + 10, next - 1, next + 100, next - 10));
            for (int i = 1; i < n.length(); i++) {
                // two of its digits change places
                can.add(Integer.parseInt(n.substring(0, i - 1) + n.charAt(i) + n.charAt(i - 1) + n.substring(i + 1)));
            }
            can.removeIf(k -> k == next || k < 1 || k % 100 == 13);
            return Integer.toString(can.get(random.nextInt(can.size())));
        }

        @Override
        public void built() {
            if (this.room.exit == null) {
                return;
            }
            Room.Place at = place(this.room);
            if (at == null) {
                Dreamrift.LOG.debug("There is no wall for a door too many in {}", this.room);
                return;
            }
            // what runs along the foot of the wall and under the ceiling gives way to it
            for (BlockPos front : new BlockPos[]{at.pos().offset(at.facing()), at.pos().up().offset(at.facing())}) {
                if (this.room.world().getBlockState(front).getBlock() instanceof Furniture.Trim) {
                    this.room.world().setBlockState(front, net.minecraft.block.Blocks.AIR.getDefaultState(), Plans.QUIETLY);
                }
            }
            for (Direction d : Direction.Type.HORIZONTAL) {
                BlockPos n = at.pos().offset(at.facing()).offset(d);
                BlockState st = this.room.world().getBlockState(n);
                if (st.getBlock() instanceof Connects) {
                    this.room.world().setBlockState(n, Plans.joined(this.room.world(), n), Plans.QUIETLY);
                }
            }
            this.door = this.room.door(at.pos(), at.facing().getOpposite(), RoomDoor.Role.LIAR, number(Integer.parseInt(this.room.exit.number.matches("\\d+") ? this.room.exit.number : Integer.toString(FloorPlan.after(this.room.number))), this.room.random));
        }

        /** A piece of bare wall a door would go into, with floor before it that can be reached; nearest to the door that leads on. The place looks into the room. */
        static Room.Place place(Room r) {
            BlockPos in = r.entrance(), exit = r.exit.pos;
            // the floor, as far as one gets on foot
            Set<BlockPos> floor = new HashSet<>();
            Deque<BlockPos> todo = new ArrayDeque<>();
            todo.add(in);
            floor.add(in);
            while (!todo.isEmpty() && floor.size() < 2500) {
                BlockPos p = todo.poll();
                for (Direction d : Direction.Type.HORIZONTAL) {
                    BlockPos n = p.offset(d);
                    if (r.within(n) && !floor.contains(n) && free(r, n) && r.world().getBlockState(n.down()).isSideSolidFullSquare(r.world(), n.down(), Direction.UP)) {
                        floor.add(n);
                        todo.add(n);
                    }
                }
            }
            Room.Place best = null;
            double near = 1.0E9;
            for (BlockPos f : floor) {
                for (Direction d : Direction.Type.HORIZONTAL) {
                    BlockPos w = f.offset(d);
                    if (!wall(r, w) || !wall(r, w.offset(d.rotateYClockwise())) || !wall(r, w.offset(d.rotateYCounterclockwise())) || beside(r, w)) {
                        continue;
                    }
                    double k = w.getSquaredDistance(exit) + r.random.nextDouble() * 6.0;
                    if (k < near) {
                        near = k;
                        best = new Room.Place(w.toImmutable(), d.getOpposite(), "");
                    }
                }
            }
            return best;
        }

        private static boolean free(Room r, BlockPos p) {
            for (BlockPos q : new BlockPos[]{p, p.up()}) {
                BlockState st = r.world().getBlockState(q);
                if (!(st.getBlock() instanceof Furniture.Trim) && !st.getCollisionShape(r.world(), q).isEmpty() && st.getCollisionShape(r.world(), q).getMax(Direction.Axis.Y) > 0.2) {
                    return false;
                }
            }
            return true;
        }

        private static boolean wall(Room r, BlockPos w) {
            for (BlockPos q : new BlockPos[]{w, w.up()}) {
                BlockState st = r.world().getBlockState(q);
                if (st.isAir() || !st.isFullCube(r.world(), q) || !st.isOpaque() || st.hasBlockEntity()) {
                    return false;
                }
            }
            return true;
        }

        private static boolean beside(Room r, BlockPos w) {
            for (RoomDoor d : r.doors) {
                if (Math.abs(d.pos.getX() - w.getX()) + Math.abs(d.pos.getZ() - w.getZ()) < 2) {
                    return true;
                }
            }
            for (BlockPos q : BlockPos.iterate(w.add(-1, 0, -1), w.add(1, 1, 1))) {
                if (r.world().getBlockState(q).getBlock() instanceof HotelDoorBlock) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean opens(Lodger l, RoomDoor d) {
            if (d != this.door) {
                return true;
            }
            d.sound(HotelSounds.DOOR_OPENS, 0.9F, 0.8F);
            Tremble.fright(l, 16.0F);
            l.player().playSound(HotelSounds.WRONG, SoundCategory.AMBIENT, 0.8F, 1.0F);
            met(l, this.id());
            l.stay.back(l, FloorPlan.back(this.room.number, Hotel.LIAR_BACK), HotelNet.DARK, null);
            return false;
        }

        @Override
        public void left(Lodger l) {
            if (this.door != null && this.past(l)) {
                met(l, this.id());
            }
        }
    }
}
