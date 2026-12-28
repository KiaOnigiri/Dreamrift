package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Fear;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.RoomPlan;
import com.windykindy49.dreamrift.hotel.Stash;
import com.windykindy49.dreamrift.hotel.Trace;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.Unseen;
import com.windykindy49.dreamrift.hotel.block.HotelLamp;
import com.windykindy49.dreamrift.hotel.entity.EchoEntity;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The house has read the guests' Book of fears. Above the sixtieth number a rule out of it may hold behind a door: only one all of them have worked out in a nightmare of their own, and never
 * without a black plate on the door with its sign. What helps against it is what helped then.
 */
public final class Fears {
    private static final Map<Room, Rule> RULES = new WeakHashMap<>();

    private Fears() {
    }

    /** The fears this guest has worked out. */
    public static List<String> known(ServerPlayerEntity p) {
        Dreamer d = DreamerState.of(p);
        List<String> out = new ArrayList<>();
        for (Fear f : Fear.values()) {
            if (Fear.solved(d, f) || Sonnik.knows(d, "fear_" + f.id)) {
                out.add(f.id);
            }
        }
        return out;
    }

    /** Whether a rule can hold in this room: it has to be a room like any other, and some rules leave no time to look for a key. */
    public static boolean fits(RoomPlan plan, String fear, boolean key) {
        if (!plan.kind.equals("plain") || !net.minecraft.util.JsonHelper.getBoolean(plan.args, "fear", true)) {
            return false;
        }
        return switch (fear) {
            case "darkness" -> !key && !net.minecraft.util.JsonHelper.getString(plan.args, "lamps", "").equals("trail");
            case "falling", "doors", "lateness" -> !key;
            default -> true;
        };
    }

    public static void settle(Room r) {
        Rule rule = r.fear.isEmpty() ? null : switch (r.fear) {
            case "chase" -> new Chase(r);
            case "darkness" -> new Darkness(r);
            case "doors" -> new Doors(r);
            case "falling" -> new Falling(r);
            case "silence" -> new Silence(r);
            case "lateness" -> new Lateness(r);
            case "double" -> new Double(r);
            case "mire" -> new Mire(r);
            case "familiar" -> new Familiar(r);
            default -> null;
        };
        if (rule != null) {
            RULES.put(r, rule);
            rule.built();
        }
    }

    /** The room is over. (What is kept of it here holds on to the room itself, and would be kept for ever.) */
    public static void forget(Room r) {
        RULES.remove(r);
    }

    /** Called every tick while somebody is in the room. */
    public static void tick(Room r) {
        Rule rule = r.fear.isEmpty() ? null : RULES.get(r);
        if (rule == null || rule.done) {
            return;
        }
        if (rule.age == 0) {
            // it begins when somebody is well inside
            if (rule.here().stream().noneMatch(l -> l.player().getZ() > r.at.getZ() + 2.2)) {
                return;
            }
            rule.begins();
            r.here().forEach(l -> Hotel.learn(l.player(), "hotel_fears"));
        }
        rule.age++;
        rule.tick();
    }

    /** Whether the way on gives way to this guest, as far as the rule goes. */
    public static boolean opens(Lodger l, RoomDoor door) {
        Rule rule = RULES.get(door.room);
        return rule == null || rule.done || door != door.room.exit || rule.opens(l, door);
    }

    /** Somebody lays a hand on the door they came by, which leads nowhere any more. */
    public static boolean back(Lodger l) {
        Rule rule = l.room == null ? null : RULES.get(l.room);
        return rule != null && !rule.done && rule.back(l);
    }

    public static boolean used(Lodger l, Room r, BlockPos pos, BlockState st) {
        Rule rule = RULES.get(r);
        return rule != null && !rule.done && rule.used(l, pos, st);
    }

    /** A hand is laid on somebody. */
    public static boolean touched(ServerPlayerEntity p, Entity e) {
        Lodger l = com.windykindy49.dreamrift.hotel.Stay.lodger(p);
        Rule rule = l == null || l.room == null ? null : RULES.get(l.room);
        return rule != null && !rule.done && rule.touched(l, e);
    }

    /** For checks. */
    public static boolean over(Room r) {
        Rule rule = RULES.get(r);
        return rule == null || rule.done;
    }

    // ------------------------------------------------------------------------------------------------ what all of them have in common

    private abstract static class Rule {
        final Room room;
        boolean done;
        int age;

        Rule(Room room) {
            this.room = room;
        }

        void built() {
        }

        void begins() {
        }

        abstract void tick();

        boolean opens(Lodger l, RoomDoor door) {
            return true;
        }

        boolean back(Lodger l) {
            return false;
        }

        boolean used(Lodger l, BlockPos pos, BlockState st) {
            return false;
        }

        boolean touched(Lodger l, Entity e) {
            return false;
        }

        List<Lodger> here() {
            List<Lodger> all = this.room.here();
            all.removeIf(l -> l.crossing() || l.player().isSpectator() || l.player().isCreative());
            return all;
        }

        /** What it asks has been done. */
        void over() {
            this.done = true;
            for (Lodger l : this.room.here()) {
                l.player().playSound(HotelSounds.RIGHT, SoundCategory.AMBIENT, 0.9F, 1.0F);
                Hotel.grant(l.player(), "own_fear");
            }
            if (this.room.exit != null) {
                this.room.exit.glow = true;
                this.room.exit.show();
            }
        }

        /** Back to the door by which one came in, with one's eyes shut. */
        void again(Lodger l) {
            l.stay.carry(l, this.room, Vec3d.ofBottomCenter(this.room.entrance()), 0.0F, HotelNet.DARK, null);
        }

        /** Out of here, as if by the way on. */
        void on(Lodger l) {
            Room next = this.room.lane.after(this.room);
            if (next != null) {
                l.stay.carry(l, next, Vec3d.ofBottomCenter(next.entrance()), 0.0F, HotelNet.DARK, null);
            }
        }
    }

    /** It quickens when one runs; while it is looked at it stands, and looked at for long enough it is gone. */
    private static final class Chase extends Rule {
        private EchoEntity shade;
        private Vec3d at;
        private int looked, rests = 50;

        Chase(Room r) {
            super(r);
        }

        @Override
        void tick() {
            List<Lodger> here = this.here();
            if (here.isEmpty() || this.rests-- > 0) {
                return;
            }
            if (this.at == null) {
                this.at = Vec3d.ofBottomCenter(this.room.entrance());
                this.room.sound(this.at, ModSounds.NIGHTMARE_LUNGE, SoundCategory.HOSTILE, 0.9F, 0.7F);
            }
            Lodger to = here.get(0);
            for (Lodger l : here) {
                to = l.player().squaredDistanceTo(this.at) < to.player().squaredDistanceTo(this.at) ? l : to;
            }
            ServerPlayerEntity p = to.player();
            Box body = new Box(this.at, this.at).expand(0.3, 0.0, 0.3).stretch(0.0, 1.8, 0.0);
            boolean seen = false;
            for (Lodger l : here) {
                Vec3d d = body.getCenter().subtract(l.player().getEyePos());
                seen |= d.lengthSquared() < 900.0 && d.normalize().dotProduct(Vec3d.fromPolar(l.player().getPitch(), l.player().getYaw())) > 0.72;
            }
            Vec3d d = p.getPos().subtract(this.at);
            if (seen) {
                if (++this.looked % 20 == 1) {
                    this.room.sound(this.at, ModSounds.NIGHTMARE_FADE, SoundCategory.HOSTILE, 0.8F, 0.6F + this.looked / 100.0F);
                }
                if (this.looked >= 70) {
                    this.shade.fade();
                    this.over();
                    return;
                }
            } else if (d.length() > 0.2) {
                double pace = p.isSprinting() ? 0.34 : to.step.horizontalLengthSquared() > 0.002 ? 0.15 : 0.07;
                this.at = this.at.add(d.normalize().multiply(Math.min(pace, d.length())));
                if (this.age % (p.isSprinting() ? 4 : 8) == 0) {
                    this.room.sound(this.at, HotelSounds.ECHO_STEPS, SoundCategory.HOSTILE, 0.9F, 0.7F);
                }
            }
            if (this.shade == null || this.shade.isRemoved()) {
                this.shade = this.room.spawn(HotelEntities.ECHO, this.at, 0.0F).as(to.id, EchoEntity.SHADE);
            }
            Echoes.face(this.room, this.shade);
            this.shade.go(this.at, (float)(MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F, 0.0F, 0);
            if (d.horizontalLengthSquared() < 1.0 && Math.abs(d.y) < 1.8) {
                this.shade.strike();
                this.shade.fade();
                this.shade = null;
                this.at = null;
                this.rests = 70;
                this.looked = 0;
                Tremble.fright(to, 22.0F);
                this.again(to);
            }
        }
    }

    /** Every lamp one turns away from goes out, and the door is to be found only by the light of one that burns. */
    private static final class Darkness extends Rule {
        private final Map<BlockPos, Integer> unseen = new HashMap<>();
        private int none;

        Darkness(Room r) {
            super(r);
        }

        private boolean burns(BlockPos p) {
            BlockState st = this.room.world().getBlockState(p);
            return st.getBlock() instanceof HotelLamp && HotelLamp.lit(st, false) != st;
        }

        @Override
        void tick() {
            List<Lodger> here = this.here();
            if (here.isEmpty()) {
                return;
            }
            int burn = 0;
            boolean went = false;
            for (BlockPos p : this.room.lamps) {
                if (!this.burns(p)) {
                    continue;
                }
                burn++;
                boolean seen = here.stream().anyMatch(l -> Unseen.sees(l.player(), new Box(p)));
                int n = seen ? 0 : this.unseen.getOrDefault(p, 0) + 1;
                this.unseen.put(p, n);
                if (n > 10 && !went) {
                    went = true;
                    burn--;
                    this.room.light(p, false);
                    this.room.sound(p.toCenterPos(), HotelSounds.LAMP_BLINKS, SoundCategory.HOSTILE, 0.7F, 0.8F);
                }
            }
            this.none = burn > 0 ? 0 : this.none + 1;
            if (this.none > 60) {
                // the one by the door one came in by thinks better of it
                this.none = 0;
                BlockPos door = this.room.entrance(), best = null;
                for (BlockPos p : this.room.lamps) {
                    best = best == null || p.getSquaredDistance(door) < best.getSquaredDistance(door) ? p : best;
                }
                if (best != null) {
                    this.unseen.put(best, -80);
                    this.room.light(best, true);
                    this.room.sound(best.toCenterPos(), HotelSounds.LAMP_CLICK, SoundCategory.BLOCKS, 0.8F, 1.0F);
                }
            }
        }

        @Override
        boolean opens(Lodger l, RoomDoor door) {
            if (this.room.lamps.stream().anyMatch(this::burns)) {
                this.over();
                return true;
            }
            door.rattle();
            Tremble.fright(l, 6.0F);
            return false;
        }
    }

    /** The way on leads back into the same room. The way out is the door one came by. */
    private static final class Doors extends Rule {
        Doors(Room r) {
            super(r);
        }

        @Override
        void tick() {
            for (Lodger l : this.here()) {
                if (this.age > 30 && l.player().getZ() < this.room.at.getZ() + 0.72 && l.step.z < -0.01) {
                    this.back(l);
                }
            }
        }

        @Override
        boolean opens(Lodger l, RoomDoor door) {
            door.sound(HotelSounds.DOOR_OPENS, 0.8F, 0.9F);
            Tremble.fright(l, 5.0F);
            this.again(l);
            return false;
        }

        @Override
        boolean back(Lodger l) {
            for (Lodger o : this.room.here()) {
                o.player().playSound(HotelSounds.DOOR_OPENS, SoundCategory.BLOCKS, 0.8F, 1.0F);
                this.on(o);
            }
            this.over();
            return true;
        }
    }

    /** The boards give way underfoot, and the door does not open: what is under the floor is the next room. */
    private static final class Falling extends Rule {
        private static final int HOLDS = 26;
        private final Map<BlockPos, Integer> cracks = new HashMap<>();

        Falling(Room r) {
            super(r);
        }

        @Override
        void begins() {
            this.room.sound(this.room.space().getCenter(), HotelSounds.CREAK, SoundCategory.HOSTILE, 1.2F, 0.6F);
        }

        @Override
        void tick() {
            ServerWorld w = this.room.world();
            for (Lodger l : this.here()) {
                ServerPlayerEntity p = l.player();
                if (p.getY() < this.room.at.getY() - 0.5) {
                    p.fallDistance = 0.0F;
                    p.playSound(HotelSounds.WHISPER, SoundCategory.AMBIENT, 0.7F, 0.7F);
                    this.on(l);
                    this.over();
                    return;
                }
                if (p.isOnGround()) {
                    BlockPos under = BlockPos.ofFloored(p.getX(), p.getY() - 0.2, p.getZ());
                    under = w.getBlockState(under).getCollisionShape(w, under).isEmpty() || under.getY() > this.room.at.getY() ? new BlockPos(under.getX(), this.room.entrance().getY() - 1, under.getZ()) : under;
                    if (under.getZ() > this.room.at.getZ() && !w.getBlockState(under).isAir()) {
                        this.cracks.putIfAbsent(under, 0);
                    }
                }
            }
            for (Map.Entry<BlockPos, Integer> e : new ArrayList<>(this.cracks.entrySet())) {
                BlockPos b = e.getKey();
                int t = e.getValue() + 1;
                if (t < HOLDS) {
                    this.cracks.put(b, t);
                    if (t % 3 == 0) {
                        w.setBlockBreakingInfo(-7000 - Math.floorMod(b.hashCode(), 100000), b, t * 9 / HOLDS);
                    }
                    if (t == 6) {
                        this.room.sound(b.toCenterPos(), HotelSounds.CREAK, SoundCategory.BLOCKS, 0.6F, 1.3F);
                    }
                    continue;
                }
                this.cracks.remove(b);
                w.setBlockBreakingInfo(-7000 - Math.floorMod(b.hashCode(), 100000), b, -1);
                BlockState st = w.getBlockState(b), over = w.getBlockState(b.up());
                w.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, st), b.getX() + 0.5, b.getY() + 0.8, b.getZ() + 0.5, 18, 0.4, 0.2, 0.4, 0.05);
                this.room.sound(b.toCenterPos(), SoundEvents.BLOCK_WOOD_BREAK, SoundCategory.BLOCKS, 0.8F, 0.7F);
                if (!over.isAir() && over.getCollisionShape(w, b.up()).getMax(Direction.Axis.Y) < 0.2) {
                    this.room.set(b.up(), net.minecraft.block.Blocks.AIR.getDefaultState());
                }
                this.room.set(b, net.minecraft.block.Blocks.AIR.getDefaultState());
            }
        }

        @Override
        boolean opens(Lodger l, RoomDoor door) {
            door.rattle();
            return false;
        }
    }

    /** Whatever makes a noise calls it. A bell stands by the door: a noise made on purpose drives it away. */
    private static final class Silence extends Rule {
        private double heard;
        private int step;
        private BlockPos bell;

        Silence(Room r) {
            super(r);
        }

        @Override
        void built() {
            if (this.room.exit == null) {
                return;
            }
            // (on the floor beside the door, or as near to it as there is a place; where a corridor is all carpet and skirting, it stands in their stead)
            BlockPos door = this.room.exit.pos, best = null;
            double least = 0.0;
            for (BlockPos p : BlockPos.iterate(door.add(-3, 0, -3), door.add(3, 0, -1))) {
                BlockState st = this.room.world().getBlockState(p);
                if (this.room.within(p) && !this.room.world().getBlockState(p.down()).isAir() && p.getX() != door.getX()
                    && (st.isAir() || st.getBlock() instanceof net.minecraft.block.CarpetBlock || Stash.thing(st) instanceof com.windykindy49.dreamrift.hotel.block.Furniture.Trim)) {
                    double far = p.getSquaredDistance(door) + (st.isAir() ? 0.0 : 100.0);
                    if (best == null || far < least) {
                        best = p.toImmutable();
                        least = far;
                    }
                }
            }
            if (best != null) {
                this.bell = best;
                this.room.set(best, HotelBlocks.BELL.getDefaultState());
            }
        }

        @Override
        void tick() {
            for (Lodger l : this.here()) {
                ServerPlayerEntity p = l.player();
                double pace = l.step.horizontalLength();
                Trace.Step now = l.trace.ago(0);
                this.heard += p.isSprinting() ? pace * 9.0 : !p.isSneaking() && pace > 0.02 ? pace * 2.3 : 0.0;
                if (l.step.y > 0.3 && !com.windykindy49.dreamrift.hotel.Things.Worn.quiet(p)) {
                    this.heard += 10.0;
                }
                if (now != null && now.is(Trace.STRIKES)) {
                    this.heard += 14.0;
                }
            }
            this.heard = Math.max(0.0, this.heard - 0.30);
            int to = this.heard > 90.0 ? 3 : this.heard > 60.0 ? 2 : this.heard > 30.0 ? 1 : 0;
            if (to > this.step && to < 3) {
                // it has pricked up its ears, and comes nearer
                Vec3d mid = this.room.space().getCenter();
                this.room.sound(mid.add(0.0, 0.0, to == 1 ? -7.0 : -3.0), ModSounds.NIGHTMARE_FADE, SoundCategory.HOSTILE, to == 1 ? 0.8F : 1.2F, 0.7F);
                this.here().forEach(l -> Tremble.fright(l, to == 1 ? 5.0F : 9.0F));
                for (BlockPos p : this.room.lamps.subList(0, Math.min(2 * to, this.room.lamps.size()))) {
                    this.room.light(p, false);
                }
            } else if (to == 0 && this.step > 0) {
                for (BlockPos p : this.room.lamps.subList(0, Math.min(4, this.room.lamps.size()))) {
                    this.room.light(p, true);
                }
            }
            this.step = to;
            if (to == 3) {
                this.heard = 0.0;
                this.step = 0;
                this.room.sound(this.room.space().getCenter(), ModSounds.NIGHTMARE_LUNGE, SoundCategory.HOSTILE, 1.5F, 0.8F);
                for (Lodger l : this.here()) {
                    Tremble.fright(l, 24.0F);
                    this.again(l);
                }
            }
        }

        @Override
        boolean used(Lodger l, BlockPos pos, BlockState st) {
            if (pos.equals(this.bell)) {
                this.room.sound(pos.toCenterPos(), HotelSounds.BELL, SoundCategory.BLOCKS, 1.6F, 0.9F);
                this.room.light(true);
                this.over();
                return true;
            }
            return false;
        }
    }

    /** A clock strikes, and as long as anybody hurries it begins again. The door waits for the last stroke. */
    private static final class Lateness extends Rule {
        private static final int STROKES = 9, EVERY = 21;
        private int strokes, wait = 30;

        Lateness(Room r) {
            super(r);
        }

        @Override
        void tick() {
            boolean moves = false;
            for (Lodger l : this.here()) {
                moves |= l.step.horizontalLengthSquared() > 9.0E-4 && l.still == 0;
            }
            if (moves) {
                if (this.strokes > 0) {
                    this.room.sound(this.room.space().getCenter(), HotelSounds.CLOCK_WOUND, SoundCategory.HOSTILE, 0.6F, 0.8F);
                }
                this.strokes = 0;
                this.wait = EVERY + 6;
            } else if (--this.wait <= 0) {
                this.wait = EVERY;
                this.strokes++;
                this.room.sound(this.room.exit.middle(), HotelSounds.CLOCK_STRIKES, SoundCategory.HOSTILE, 1.0F, 0.8F + this.strokes * 0.02F);
                if (this.strokes >= STROKES) {
                    this.over();
                }
            }
        }

        @Override
        boolean opens(Lodger l, RoomDoor door) {
            door.rattle();
            return false;
        }
    }

    /** Somebody stands before the door with one's own weapon, and every blow of one's own lands on oneself. Put it away, and so does he. */
    private static final class Double extends Rule {
        private EchoEntity one;
        private Vec3d at;
        private int unarmed;

        Double(Room r) {
            super(r);
        }

        @Override
        void begins() {
            this.at = Vec3d.ofBottomCenter(this.room.exit.pos).add(0.0, 0.0, -1.3);
            this.room.sound(this.at, ModSounds.NIGHTMARE_FADE, SoundCategory.HOSTILE, 1.0F, 0.6F);
        }

        @Override
        void tick() {
            List<Lodger> here = this.here();
            if (here.isEmpty()) {
                return;
            }
            Lodger to = here.get(0);
            for (Lodger l : here) {
                to = l.player().squaredDistanceTo(this.at) < to.player().squaredDistanceTo(this.at) ? l : to;
            }
            ServerPlayerEntity p = to.player();
            if (this.one == null || this.one.isRemoved()) {
                this.one = this.room.spawn(HotelEntities.ECHO, this.at, 180.0F).as(to.id, EchoEntity.SHADE);
            }
            Vec3d d = p.getPos().subtract(this.at);
            Echoes.face(this.room, this.one);
            this.one.go(this.at, (float)(MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F, 0.0F, 0);
            this.one.hold(p.getMainHandStack());
            for (Lodger l : here) {
                Trace.Step now = l.trace.ago(0);
                if (now != null && now.is(Trace.STRIKES) && l.player().squaredDistanceTo(this.at) < 100.0) {
                    this.unarmed = 0;
                    this.one.strike();
                    Echoes.strike(l, l.player(), this.at, l.player().getMainHandStack(), false);
                }
            }
            boolean armed = here.stream().anyMatch(l -> Echoes.weight(l.player().getMainHandStack()) > 1.5F);
            this.unarmed = armed || p.squaredDistanceTo(this.at) > 64.0 ? 0 : this.unarmed + 1;
            if (this.unarmed == 20) {
                this.room.sound(this.at, ModSounds.NIGHTMARE_FADE, SoundCategory.HOSTILE, 0.7F, 1.0F);
            }
            if (this.unarmed > 46) {
                this.one.fade();
                this.over();
            }
        }

        @Override
        boolean opens(Lodger l, RoomDoor door) {
            door.rattle();
            return false;
        }
    }

    /** The carpet holds on to whoever pulls, and lets go of whoever does not. */
    private static final class Mire extends Rule {
        private final Map<UUID, double[]> held = new HashMap<>();

        Mire(Room r) {
            super(r);
        }

        @Override
        void tick() {
            for (Lodger l : this.here()) {
                ServerPlayerEntity p = l.player();
                double[] h = this.held.computeIfAbsent(l.id, k -> new double[2]);      // how fast it holds, and for how long yet it lets one go
                if (h[1] > 0.0) {
                    h[1]--;
                    continue;
                }
                double pace = l.step.horizontalLength();
                h[0] = pace > 0.012 ? Math.min(100.0, h[0] + 1.6 + pace * 9.0) : Math.max(0.0, h[0] - (l.still > 8 ? 4.0 : 0.0));
                int how = (int)(h[0] / 18.0);
                if (how > 0) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 6, Math.min(5, how - 1), true, false, false));
                    if (pace > 0.004 && p.age % 14 == 0) {
                        this.room.sound(p.getPos(), SoundEvents.BLOCK_MUD_STEP, SoundCategory.AMBIENT, 1.0F, 0.6F);
                        p.getServerWorld().spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.MUD.getDefaultState()), p.getX(), p.getY() + 0.1, p.getZ(), 8, 0.3, 0.05, 0.3, 0.02);
                    }
                }
                if (l.still > 30 && this.age > 40) {
                    h[0] = 0.0;
                    h[1] = 74.0;
                    p.playSound(ModSounds.NIGHTMARE_FADE, SoundCategory.AMBIENT, 0.6F, 1.4F);
                    p.getServerWorld().spawnParticles(ModParticles.DREAM_DUST, p.getX(), p.getY() + 0.2, p.getZ(), 6, 0.3, 0.1, 0.3, 0.01);
                }
            }
        }

        @Override
        boolean opens(Lodger l, RoomDoor door) {
            this.over();
            return true;
        }
    }

    /** Three Porters stand there and bow. One of them has no shadow, and is nobody. */
    private static final class Familiar extends Rule {
        private final List<PorterEntity> all = new ArrayList<>();

        Familiar(Room r) {
            super(r);
        }

        @Override
        void built() {
            List<BlockPos> can = new ArrayList<>();
            ServerWorld w = this.room.world();
            BlockPos in = this.room.entrance();
            for (int x = 1; x < this.room.plan.sx - 1; x++) {
                for (int z = 3; z < this.room.plan.sz - 1; z++) {
                    BlockPos p = new BlockPos(this.room.at.getX() + x, in.getY(), this.room.at.getZ() + z);
                    boolean free = !w.getBlockState(p.down()).getCollisionShape(w, p.down()).isEmpty();
                    for (int y = 0; y < 3; y++) {
                        free &= w.getBlockState(p.up(y)).getCollisionShape(w, p.up(y)).isEmpty() || y == 0 && w.getBlockState(p).getCollisionShape(w, p).getMax(Direction.Axis.Y) < 0.2;
                    }
                    if (free && (this.room.exit == null || p.getSquaredDistance(this.room.exit.pos) > 4.0)) {
                        can.add(p);
                    }
                }
            }
            Collections.shuffle(can, this.room.random);
            for (BlockPos p : can) {
                if (this.all.size() < 3 && this.all.stream().noneMatch(e -> e.squaredDistanceTo(Vec3d.ofBottomCenter(p)) < 7.0)) {
                    PorterEntity e = this.room.spawn(HotelEntities.PORTER, Vec3d.ofBottomCenter(p), 180.0F);
                    e.bare(this.all.isEmpty());
                    this.all.add(e);
                }
            }
        }

        @Override
        void tick() {
            this.all.removeIf(Entity::isRemoved);
            if (this.all.stream().noneMatch(PorterEntity::bare)) {
                this.over();
            }
        }

        @Override
        boolean touched(Lodger l, Entity e) {
            if (!(e instanceof PorterEntity one) || !this.all.contains(one)) {
                return false;
            }
            if (one.bare()) {
                for (PorterEntity p : this.all) {
                    this.room.world().spawnParticles(ParticleTypes.POOF, p.getX(), p.getBodyY(0.5), p.getZ(), 16, 0.3, 0.7, 0.3, 0.01);
                    p.discard();
                }
                this.over();
            } else {
                one.mood(PorterEntity.WARNS, 50);
                one.playSound(HotelSounds.PORTER_ANGRY, 0.8F, 1.0F);
                Tremble.fright(l, 9.0F);
            }
            return true;
        }

        @Override
        boolean opens(Lodger l, RoomDoor door) {
            door.rattle();
            return false;
        }
    }
}
