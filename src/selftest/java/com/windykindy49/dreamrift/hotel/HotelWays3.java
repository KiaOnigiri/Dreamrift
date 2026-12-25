package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.hotel.entity.EchoEntity;
import com.windykindy49.dreamrift.hotel.entity.MatronEntity;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import com.windykindy49.dreamrift.hotel.room.Fears;
import com.windykindy49.dreamrift.hotel.room.Luggage;
import com.windykindy49.dreamrift.hotel.room.Night;
import com.windykindy49.dreamrift.hotel.room.Yesterday;
import com.windykindy49.dreamrift.hotel.room.Yours;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** How the bot gets through what is above the sixtieth number: rooms with a rule of their own, rooms with a rule out of its own Book of fears, and past those who go about there in its own skin. */
final class HotelWays3 {
    /** Where each of the echoes was when it was looked at last. */
    private static final Map<EchoEntity, Vec3d> SEEN = new WeakHashMap<>();
    private static final Map<HotelBot, int[]> STANDS = new WeakHashMap<>();

    private HotelWays3() {
    }

    static boolean solve(HotelBot b, Room r) {
        switch (r.plan.kind) {
            case "one_lamp" -> oneLamp(b, r);
            case "lights_out" -> lightsOut(b, r);
            case "cases" -> cases(b, r);
            case "nested" -> nested(b, r);
            case "two_times" -> twoTimes(b, r);
            case "cords" -> cords(b, r);
            case "selves" -> selves(b, r);
            case "watchers", "echo_hall" -> b.door(r, r.exit);
            default -> {
                boolean fear = !r.fear.isEmpty() && !Fears.over(r), odd = Yours.odd(r) != null;
                if (!fear && !odd) {
                    return false;
                }
                if (odd) {
                    odd(b, r);
                }
                if (fear) {
                    fear(b, r);
                } else {
                    b.key(r);
                    b.door(r, r.exit);
                }
            }
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------ those who go about

    /** Stands still when somebody in one's own skin comes one's way: through whoever stands they go. */
    static boolean minds(HotelBot b) {
        Room r = b.room();
        if (r == null || r.lane == null || b.lodger().crossing()) {
            return false;
        }
        int[] s = STANDS.computeIfAbsent(b, k -> new int[2]);       // for how long it has stood because of one, and for how long yet it takes no notice
        boolean comes = false;
        for (EchoEntity e : b.p.getServerWorld().getEntitiesByClass(EchoEntity.class, r.space().expand(2.0), e -> e.isAlive() && !e.going() && (e.style() == EchoEntity.ECHO || e.style() == EchoEntity.PAST))) {
            Vec3d was = SEEN.put(e, e.getPos());
            if (was != null && e.squaredDistanceTo(b.p) < 36.0 && was.distanceTo(b.p.getPos()) - e.getPos().distanceTo(b.p.getPos()) > 0.06) {
                comes = true;
            }
        }
        if (s[1] > 0) {
            s[1]--;
            return false;
        }
        if (!comes) {
            s[0] = 0;
            return false;
        }
        if (++s[0] > 60) {
            s[0] = 0;
            s[1] = 40;
            return false;
        }
        return true;
    }

    // ------------------------------------------------------------------------------------------------ the floor after lights out

    /** From lamp to lamp along the way they show; two of them lead nowhere. */
    private static void oneLamp(HotelBot b, Room r) {
        Night.OneLamp kind = (Night.OneLamp)r.kind;
        List<Room.Place> lamps = r.spots("lamp");
        for (int i = 1; i < 6; i++) {
            final int n = i;
            BlockPos lamp = lamps.get(i).pos();
            b.then("to where the lamp " + n + " is in reach", 300, () -> {
                Vec3d best = nearest(b, lamp, 0);
                if (best == null) {
                    b.trouble.add("there is nowhere to stand on the way to the lamp " + n);
                    return true;
                }
                return b.step(best) != 0;
            });
            b.now("lights the lamp " + n, () -> {
                double d = b.p.getEyePos().distanceTo(lamp.toCenterPos());
                if (d > 4.9) {
                    b.trouble.add("the lamp " + n + " is out of reach: " + d);
                }
                b.use(lamp);
                if (!kind.burns(n)) {
                    b.trouble.add("the lamp " + n + " does not come on");
                }
            });
            b.rest(5);
            b.then("over to the lamp " + n, 120, () -> {
                Vec3d under = nearest(b, lamp, 2);
                return under != null && b.step(under) != 0;
            });
        }
        b.door(r, r.exit);
    }

    /** The cell there is a way to that lies nearest below a place. far: at most this far from it, 0 for any. */
    private static Vec3d nearest(HotelBot b, BlockPos to, int far) {
        ServerWorld w = b.p.getServerWorld();
        List<Vec3d> all = new ArrayList<>();
        int y = b.room().entrance().getY(), k = far == 0 ? 9 : far;
        for (int dx = -k; dx <= k; dx++) {
            for (int dz = -k; dz <= k; dz++) {
                BlockPos c = new BlockPos(to.getX() + dx, y, to.getZ() + dz);
                double h = HotelBot.stand(w, c);
                if (!Double.isNaN(h)) {
                    all.add(new Vec3d(c.getX() + 0.5, h, c.getZ() + 0.5));
                }
            }
        }
        all.sort(Comparator.comparingDouble(v -> v.squaredDistanceTo(to.toCenterPos())));
        for (int i = 0; i < Math.min(14, all.size()); i++) {
            if (HotelBot.path(w, b.p.getPos(), all.get(i)) != null) {
                return all.get(i);
            }
        }
        return null;
    }

    /** Past the one who is on watch: from bed to bed behind her back, and into the nearest when she comes. Whoever she finds up and gets hold of is put to bed for good. */
    private static void lightsOut(HotelBot b, Room r) {
        MatronEntity she = ((Night.LightsOut)r.kind).matron();
        Vec3d out = Vec3d.ofBottomCenter(r.exit.pos.offset(r.exit.facing.getOpposite()));
        List<BlockPos> beds = new ArrayList<>();
        for (BlockPos p : BlockPos.iterate(r.at, r.at.add(r.plan.sx - 1, r.plan.sy - 1, r.plan.sz - 1))) {
            if (r.world().getBlockState(p).isOf(HotelBlocks.BED)) {
                beds.add(p.toImmutable());
            }
        }
        int[] lay = {0};
        Vec3d[] beside = new Vec3d[1];
        BlockPos[] bed = new BlockPos[1];
        b.then("past the Matron on watch", 9000, () -> {
            if (b.lodger() == null) {
                b.trouble.add("the Matron has put them to bed");
                return true;
            }
            if (she == null || !she.isAlive()) {
                b.trouble.add("nobody is on watch in " + r);
                return true;
            }
            double d = Math.sqrt(she.squaredDistanceTo(b.p));
            Vec3d to = b.p.getPos().subtract(she.getPos()).multiply(1.0, 0.0, 1.0).normalize();
            boolean looks = to.dotProduct(Vec3d.fromPolar(0.0F, she.getYaw())) > -0.1, comes = she.state() == MatronEntity.FINDS || looks && d < 14.0 || d < 5.0;
            if (b.lodger().lies()) {
                lay[0]++;
                if (she.state() == MatronEntity.WALKS && lay[0] > 24 && (!looks && d > 5.0 || d > 15.0)) {
                    b.p.stopRiding();
                    b.gather();
                    bed[0] = null;
                }
                return false;
            }
            lay[0] = 0;
            double left = b.p.getPos().distanceTo(out);
            if (left < 1.0) {
                return true;
            }
            if (left < 7.0 && !comes || left < 2.0) {
                bed[0] = null;
                b.step(out);
                return false;
            }
            // the next bed on the way; or, when she comes, whichever is nearest
            if (bed[0] == null || comes && b.ticks() % 10 == 0) {
                double best = 1.0E9;
                for (BlockPos q : beds) {
                    double far = q.toCenterPos().distanceTo(b.p.getPos()), k = comes ? far : q.getZ() < b.p.getZ() + 1.5 ? 1.0E9 : far;
                    if (k < best) {
                        Vec3d v = HotelBot.beside(r.world(), b.p.getPos(), q);
                        if (v != null && v.squaredDistanceTo(q.toCenterPos()) < 9.0) {
                            best = k;
                            bed[0] = q;
                            beside[0] = v;
                        }
                    }
                }
            }
            if (bed[0] == null) {
                b.step(out);
            } else if (b.step(beside[0]) != 0) {
                b.use(bed[0]);
            }
            return false;
        });
        b.door(r, r.exit);
    }

    // ------------------------------------------------------------------------------------------------ the left luggage

    /** Into the suitcase whose label has the number of the next door, through the coats, and out of the room behind them. */
    private static void cases(HotelBot b, Room r) {
        Luggage.Cases kind = (Luggage.Cases)r.kind;
        int[] which = {-1};
        b.now("reads the labels", () -> {
            List<Room.Place> all = r.spots("label");
            for (int i = 0; i < all.size(); i++) {
                if (r.world().getBlockEntity(all.get(i).pos()) instanceof com.windykindy49.dreamrift.hotel.block.Fittings.Numbered e && e.number.equals(r.exit.number)) {
                    which[0] = i;
                }
            }
            if (which[0] < 0) {
                b.trouble.add("no label has the number " + r.exit.number);
                which[0] = 2;
            }
        });
        b.go("to the suitcase", 600, () -> r.spots("case").get(which[0]).floor().add(0.0, 0.0, -1.0));
        int[] before = {0};
        b.now("counts", () -> before[0] = kind.times());
        b.then("in among the coats, and on", 80, () -> {
            Vec3d in = r.spots("inside").get(which[0]).floor();
            b.moveTo(b.p.getPos().add(0.0, 0.0, 0.1), 0.0F, 0.0F);
            return kind.times() > before[0] && b.p.getZ() > in.z + 1.0 && b.p.getZ() < in.z + 3.0;
        });
        b.door(r, r.exit);
    }

    /** Into the suitcase, and into the suitcase in there. */
    private static void nested(HotelBot b, Room r) {
        for (int i = 0; i < 2; i++) {
            final int n = i;
            Vec3d[] from = new Vec3d[1];
            b.then("to the suitcase " + n, 600, () -> {
                Room.Place c = r.spots("open_case").get(n);
                Vec3d v = HotelBot.beside(b.p.getServerWorld(), b.p.getPos(), c.pos());
                if (v == null) {
                    b.trouble.add("there is no way to the suitcase " + n);
                    return true;
                }
                return b.step(v) != 0;
            });
            b.now("into it", () -> {
                from[0] = b.p.getPos();
                b.use(r.spots("open_case").get(n).pos());
            });
            b.then("is in it", 120, () -> b.lodger().crossing == null && b.p.getPos().distanceTo(from[0]) > 5.0);
        }
        b.door(r, r.exit);
    }

    // ------------------------------------------------------------------------------------------------ yesterday

    /** To and fro between the evening before and today, by whichever clock is nearest the way on, till there is a way to the door. */
    private static void twoTimes(HotelBot b, Room r) {
        Yesterday.TwoTimes kind = (Yesterday.TwoTimes)r.kind;
        Vec3d out = Vec3d.ofBottomCenter(r.exit.pos.offset(r.exit.facing.getOpposite()));
        Set<Integer> set = new HashSet<>();
        BlockPos[] clock = new BlockPos[1];
        int[] times = {0};
        b.then("by the clocks to where the door is", 3000, () -> {
            ServerWorld w = b.p.getServerWorld();
            if (clock[0] == null) {
                if (HotelBot.path(w, b.p.getPos(), out) != null) {
                    return true;
                }
                // (two clocks that hang on the same wall in the two times are one and the same)
                for (BlockPos p : BlockPos.iterate(r.at, r.at.add(r.plan.sx - 1, 4, r.plan.sz - 1))) {
                    if (w.getBlockState(p).isOf(HotelBlocks.CLOCK) && !set.contains(p.getZ()) && (clock[0] == null || p.getZ() > clock[0].getZ()) && HotelBot.beside(w, b.p.getPos(), p) != null) {
                        clock[0] = p.toImmutable();
                    }
                }
                if (clock[0] == null) {
                    b.trouble.add("neither a way on nor a clock that has not been set, " + (kind.before(b.p.getPos()) ? "yesterday" : "today") + " at " + b.p.getPos().subtract(Vec3d.of(r.at)));
                    return true;
                }
            }
            Vec3d v = HotelBot.beside(w, b.p.getPos(), clock[0]);
            if (v == null || b.step(v) != 0) {
                times[0] = kind.times();
                b.use(clock[0]);
                if (kind.times() == times[0]) {
                    b.trouble.add("the clock at " + clock[0].subtract(r.at) + " cannot be set");
                }
                set.add(clock[0].getZ());
                clock[0] = null;
            }
            return false;
        });
        b.door(r, r.exit);
    }

    /** Pulls one cord, goes to the other, and pulls that when the one behind it pulls the first. */
    private static void cords(HotelBot b, Room r) {
        Yesterday.Cords kind = (Yesterday.Cords)r.kind;
        List<Room.Place> cords = r.spots("cord");
        int[] at = {0};
        b.go("to a cord", 400, () -> HotelBot.beside(b.p.getServerWorld(), b.p.getPos(), cords.get(0).pos()));
        b.now("pulls it", () -> {
            b.use(cords.get(0).pos());
            at[0] = r.stay.ticks;
        });
        b.rest(3);
        b.go("to the other", 180, () -> HotelBot.beside(b.p.getServerWorld(), b.p.getPos(), cords.get(1).pos()));
        b.then("pulls it when the other bell rings", Trace.DELAY + 40, () -> {
            if (r.stay.ticks - at[0] >= Trace.DELAY) {
                b.use(cords.get(1).pos());
                return true;
            }
            return false;
        });
        b.rest(20);
        b.now("looks", () -> {
            if (!kind.isOpen()) {
                b.trouble.add("the door with the two bells has not opened for one and their echo");
            }
        });
        b.door(r, r.exit);
    }

    // ------------------------------------------------------------------------------------------------ one's own

    private static void odd(HotelBot b, Room r) {
        b.then("to the thing that is not where it belongs", 1500, () -> {
            BlockPos odd = Yours.odd(r);
            if (odd == null) {
                return true;
            }
            Vec3d v = reach(b, odd);
            if (v == null) {
                b.trouble.add("there is no way to what does not belong here: " + r.world().getBlockState(odd) + " at " + odd.subtract(r.at));
                return true;
            }
            if (b.step(v) != 0) {
                b.use(odd);
                if (Yours.odd(r) != null) {
                    b.trouble.add("a hand on what does not belong here does nothing");
                    return true;
                }
            }
            return false;
        });
    }

    /** Somewhere to stand from where a hand reaches this. */
    static Vec3d reach(HotelBot b, BlockPos to) {
        ServerWorld w = b.p.getServerWorld();
        List<Vec3d> all = new ArrayList<>();
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                for (int dy = -5; dy <= 1; dy++) {
                    BlockPos c = to.add(dx, dy, dz);
                    double h = HotelBot.stand(w, c);
                    if (!Double.isNaN(h) && new Vec3d(c.getX() + 0.5, h + 1.62, c.getZ() + 0.5).distanceTo(to.toCenterPos()) < 4.6) {
                        all.add(new Vec3d(c.getX() + 0.5, h, c.getZ() + 0.5));
                    }
                }
            }
        }
        all.sort(Comparator.comparingDouble(v -> v.squaredDistanceTo(b.p.getPos())));
        for (Vec3d v : all) {
            if (HotelBot.path(w, b.p.getPos(), v) != null) {
                return v;
            }
        }
        return null;
    }

    /** To the one among oneself who has no shadow. */
    private static void selves(HotelBot b, Room r) {
        Yours.Selves kind = (Yours.Selves)r.kind;
        b.then("to the one without a shadow", 900, () -> {
            if (kind.open()) {
                return true;
            }
            EchoEntity e = kind.odd();
            if (e == null) {
                return false;
            }
            Vec3d v = HotelBot.beside(b.p.getServerWorld(), b.p.getPos(), e.getBlockPos());
            if (v == null) {
                b.trouble.add("there is no way to the one without a shadow");
                return true;
            }
            if (b.step(v) != 0) {
                b.touch(e);
            }
            return false;
        });
        b.door(r, r.exit);
    }

    // ------------------------------------------------------------------------------------------------ out of one's own Book of fears

    /** Lays down what helps against the rule that holds in this room, and then the way out of it. */
    private static void fear(HotelBot b, Room r) {
        Vec3d out = Vec3d.ofBottomCenter(r.exit.pos.offset(r.exit.facing.getOpposite()));
        Vec3d in = Vec3d.ofBottomCenter(r.entrance());
        switch (r.fear) {
            case "chase" -> {
                b.then("goes in", 200, () -> b.p.getZ() > r.at.getZ() + 3.4 || b.step(out) != 0);
                b.then("looks it in the eye till it is gone", 900, () -> {
                    EchoEntity e = shade(b, r);
                    if (e != null) {
                        b.look(e.getEyePos());
                    }
                    return Fears.over(r);
                });
            }
            case "darkness" -> b.then("keeps a lamp in sight and goes to the door", 1500, () -> {
                if (r.exit.open || b.room() != r) {
                    return true;
                }
                BlockPos lamp = r.lamps.stream().filter(p -> burns(r, p)).min(Comparator.comparingDouble(p -> p.getSquaredDistance(r.exit.pos))).orElse(null);
                int k = b.step(out);
                if (lamp != null) {
                    b.look(lamp.toCenterPos());
                    if (k != 0 && b.ticks() % 6 == 0) {
                        b.useAsLooking(r.exit.pos.up());
                    }
                }
                return false;
            });
            case "doors" -> {
                b.then("goes in", 200, () -> b.p.getZ() > r.at.getZ() + 3.4 || b.step(out) != 0);
                b.rest(36);
                b.go("back to the door it came by", 200, () -> in);
                b.then("and out by it", 60, () -> {
                    if (b.room() != r || b.lodger().crossing != null) {
                        return true;
                    }
                    Vec3d to = new Vec3d(in.x, b.p.getY(), Math.max(r.at.getZ() + 0.62, b.p.getZ() - 0.12));
                    b.moveTo(to, 180.0F, 0.0F);
                    return false;
                });
            }
            case "falling" -> {
                b.then("goes in", 200, () -> b.p.getZ() > r.at.getZ() + 3.4 || b.step(out) != 0);
                b.then("stands on a board till it gives way, and falls", 300, () -> {
                    if (b.room() != r || b.lodger().crossing != null) {
                        return true;
                    }
                    Vec3d q = b.p.getPos();
                    if (HotelBot.free(r.world(), q.x, q.y - 0.3, q.z)) {
                        b.p.refreshPositionAndAngles(q.x, q.y - 0.3, q.z, b.p.getYaw(), 0.0F);
                        b.p.setOnGround(false);
                    }
                    return false;
                });
            }
            case "silence" -> {
                BlockPos[] bell = new BlockPos[1];
                b.now("goes softly", () -> {
                    b.p.setSneaking(true);
                    b.speed = HotelBot.TIPTOE;
                    for (BlockPos p : BlockPos.iterate(r.exit.pos.add(-3, -1, -4), r.exit.pos.add(3, 2, 0))) {
                        if (r.world().getBlockState(p).isOf(HotelBlocks.BELL)) {
                            bell[0] = p.toImmutable();
                        }
                    }
                    if (bell[0] == null) {
                        b.trouble.add("there is no bell by the door");
                    }
                });
                b.go("to the bell", 1500, () -> bell[0] == null ? out : HotelBot.beside(b.p.getServerWorld(), b.p.getPos(), bell[0]));
                b.now("rings it", () -> b.use(bell[0]));
                b.now("goes on as usual", () -> {
                    b.p.setSneaking(false);
                    b.speed = HotelBot.WALK;
                });
            }
            case "lateness" -> {
                b.then("goes in", 200, () -> b.p.getZ() > r.at.getZ() + 3.0 || b.step(out) != 0);
                b.then("does not hurry", 400, () -> Fears.over(r));
            }
            case "double" -> {
                b.now("puts everything away", () -> {
                    int slot = 0;
                    while (slot < 8 && !b.p.getInventory().getStack(slot).isEmpty()) {
                        slot++;
                    }
                    b.p.getInventory().selectedSlot = slot;
                });
                b.then("goes up to them with empty hands", 700, () -> {
                    if (b.p.getPos().distanceTo(out) > 5.0) {
                        b.step(out);
                    }
                    return Fears.over(r);
                });
            }
            case "mire" -> {
                b.then("goes in", 200, () -> b.p.getZ() > r.at.getZ() + 3.4 || b.step(out) != 0);
                b.rest(50);
            }
            case "familiar" -> b.then("to the Porter without a shadow", 1200, () -> {
                if (Fears.over(r)) {
                    return true;
                }
                for (PorterEntity p : r.world().getEntitiesByClass(PorterEntity.class, r.space(), PorterEntity::bare)) {
                    Vec3d v = HotelBot.beside(r.world(), b.p.getPos(), p.getBlockPos());
                    if (v == null) {
                        b.trouble.add("there is no way to the Porter without a shadow");
                        return true;
                    }
                    if (b.step(v) != 0) {
                        b.touch(p);
                    }
                }
                return false;
            });
            default -> b.trouble.add("no way is known round the fear " + r.fear);
        }
        b.now("has kept to the rule of " + r.fear, () -> {
            if (b.room() == r && b.lodger().crossing == null && !Fears.over(r) && !r.fear.equals("mire") && !r.fear.equals("darkness")) {
                b.trouble.add("what helps against " + r.fear + " has not helped in " + r.plan.id.getPath());
            }
        });
        b.key(r);
        b.door(r, r.exit);
    }

    static EchoEntity shade(HotelBot b, Room r) {
        return r.world().getEntitiesByClass(EchoEntity.class, r.space().expand(2.0), e -> e.isAlive() && !e.going() && e.style() == EchoEntity.SHADE).stream().findFirst().orElse(null);
    }

    static boolean burns(Room r, BlockPos p) {
        BlockState st = r.world().getBlockState(p);
        return st.getBlock() instanceof com.windykindy49.dreamrift.hotel.block.HotelLamp && com.windykindy49.dreamrift.hotel.block.HotelLamp.lit(st, false) != st;
    }
}
