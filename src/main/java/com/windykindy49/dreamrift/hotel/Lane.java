package com.windykindy49.dreamrift.hotel;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

/** A chain of rooms from one landing to the next, laid one behind another as the guests go and taken up behind them. */
public final class Lane {
    public final Stay stay;
    public final int index;
    /** The number of its first door. */
    public final int from;
    final FloorPlan floor;
    final List<Room> rooms = new ArrayList<>();
    /** The order of the first room that still stands. */
    int standing;
    boolean over;

    Lane(Stay stay, int index, int from) {
        this.stay = stay;
        this.index = index;
        this.from = from;
        Set<String> met = null, lately = new HashSet<>();
        FloorPlan.Past past = new FloorPlan.Past();
        boolean first = true;
        for (Lodger l : stay.lodgers.values()) {
            ServerPlayerEntity p = l.player();
            if (p == null) {
                continue;
            }
            HotelGuest g = l.guest();
            if (met == null) {
                met = new HashSet<>(g.allMet());
            } else {
                met.retainAll(g.allMet());
            }
            lately.addAll(stay.lately(g));
            if (past.night.isEmpty()) {
                past.night.addAll(Trace.last(g));
            }
            List<String> fears = com.windykindy49.dreamrift.hotel.room.Fears.known(p);
            if (first) {
                past.fears.addAll(fears);
            } else {
                past.fears.retainAll(fears);
            }
            first = false;
        }
        this.floor = FloorPlan.draw(from, met == null ? Set.of() : met, lately, stay.seed ^ from * 7919L ^ stay.laid++ * 104729L, past);
        RoomPlan curtain = RoomPlans.plan("passage_in");
        BlockPos at = new BlockPos(stay.x(index) - curtain.sx / 2, Stay.FLOOR - 1, 0);
        Room begin = new Room(stay, this, 0, FloorPlan.landingBefore(from), curtain, stay.passageDecor(from), false, at, stay.seed);
        this.rooms.add(begin);
        begin.build(false);
        this.after(begin);
    }

    /** Who of the staff is to come behind this number, "" for nobody. */
    public String expects(int number) {
        FloorPlan.Choice c = this.floor.choices.get(number);
        return c == null ? "" : c.plan.kind.equals("lesson_matron") || c.plan.kind.equals("ward") || c.plan.kind.equals("lights_out") ? "matron" : c.visitor;
    }

    Room last() {
        return this.rooms.get(this.rooms.size() - 1);
    }

    /** The room behind this one's door, finished at once if need be: the server waits for it. */
    public Room next(Room r) {
        Room n = this.after(r);
        if (n != null && !n.ready) {
            n.build(true);
        }
        return n;
    }

    /** The room at this place in the chain; null if it has not been laid yet. */
    public Room room(int order) {
        return order >= 0 && order < this.rooms.size() ? this.rooms.get(order) : null;
    }

    /** The room behind this one's door; it is laid if it is not there yet, and may still be being put up. Null if this is the end of the chain. */
    public Room after(Room r) {
        if (r.order + 1 < this.rooms.size()) {
            return this.rooms.get(r.order + 1);
        }
        if (r.plan.kind.equals("passage") && r.order > 0) {
            return null;
        }
        BlockPos door = r.pos(r.plan.out.x(), r.plan.out.y(), r.plan.out.z());
        RoomPlan plan;
        Decor decor;
        int number;
        boolean flip = false;
        long seed;
        boolean key = false;
        String visitor = "";
        FloorPlan.Choice choice = null;
        if (r.order > 0 && FloorPlan.last(r.number)) {
            plan = RoomPlans.plan("passage_out");
            number = FloorPlan.landingAfter(r.number);
            decor = this.stay.passageDecor(number);
            seed = this.stay.seed;
        } else {
            number = r.order == 0 ? this.from : FloorPlan.after(r.number);
            FloorPlan.Choice c = this.floor.choices.get(number);
            if (c == null) {
                return null;
            }
            plan = c.plan;
            decor = c.decor;
            seed = c.seed;
            key = c.key;
            visitor = c.visitor;
            choice = c;
            // laid the way round that brings the chain back towards the middle of its strip
            if (plan.mirror && plan.out != null) {
                int across = plan.out.x() - plan.in.x();
                int off = door.getX() - this.stay.x(this.index);
                boolean chance = across == 0 || net.minecraft.util.JsonHelper.getString(plan.args, "flip", "").equals("random") && Math.abs(off) < 40;
                flip = chance ? (seed & 1L) == 0L : off * across > 0;
            }
            if (c.past != null && Math.abs(door.getX() - this.stay.x(this.index)) < 60) {
                flip = c.past.flip;
            }
        }
        int inX = flip ? plan.sx - 1 - plan.in.x() : plan.in.x();
        BlockPos at = new BlockPos(door.getX() - inX, door.getY() - plan.in.y(), r.at.getZ() + r.plan.sz);
        Room next = new Room(this.stay, this, r.order + 1, number, plan, decor, flip, at, seed);
        next.wantsKey = key;
        if (number > 90 && number < 100) {
            next.home = this.stay.home();
        }
        if (choice != null) {
            next.past = choice.past;
            next.fear = choice.fear;
            if (r.exit != null && !choice.fear.isEmpty()) {
                r.exit.fear = choice.fear;
                r.exit.show();
            }
        }
        next.visitor = visitor;
        next.twist(this.floor.choices.get(number));
        this.rooms.add(next);
        next.build(false);
        return next;
    }

    /** Has the door of this room lead into that one, whatever stood behind it until now: for whoever writes rooms and wants to see theirs. False if nobody can be led there from here. */
    boolean instead(Room r, RoomPlan plan, long seed) {
        if (this.over || r.lane != this || r.closed || r.order > 0 && r.number % 10 == 0 || r.plan.out == null || plan.in == null || r.exit != null && r.exit.open) {
            return false;
        }
        for (Lodger l : this.stay.lodgers.values()) {
            if (l.room != null && l.room.lane == this && l.room.order > r.order || l.crossing != null) {
                return false;
            }
        }
        while (this.rooms.size() > r.order + 1) {
            this.rooms.remove(this.rooms.size() - 1).raze(true);
        }
        FloorPlan.Choice c = new FloorPlan.Choice(r.order == 0 ? this.from : FloorPlan.after(r.number), plan);
        c.decor = plan.decor.isEmpty() ? Further.decor(plan, new java.util.Random(seed), null) : RoomPlans.decorOf(plan);
        c.seed = seed;
        c.key = FloorPlan.plays(plan, "key") && !FloorPlan.plays(plan, "plain");
        this.floor.choices.put(c.number, c);
        this.after(r);
        return true;
    }

    /** Takes up what lies behind the last of those who are in it, unless somebody may still come by its beginning. */
    void trim() {
        int last = this.rooms.size();
        boolean anybody = false;
        for (Lodger l : this.stay.lodgers.values()) {
            if (l.room != null && l.room.lane == this) {
                last = Math.min(last, l.room.order);
                anybody = true;
            } else if (l.crossing != null && l.crossing.to != null && l.crossing.to.lane == this || l.room != null && l.room.lane == null && l.room.number == FloorPlan.landingBefore(this.from) && l.number < this.from) {
                last = 0;
                anybody = true;
            }
        }
        if (!anybody) {
            this.raze();
            return;
        }
        while (this.standing < last) {
            Room r = this.rooms.get(this.standing);
            if (r.exit != null && r.exit.open) {
                return;
            }
            if (r.order > 0) {
                Works.add(new Works.Clear(this.rooms.get(r.order - 1).wall()));
            }
            r.raze(false);
            this.standing++;
        }
    }

    /** All of it goes. */
    void raze() {
        if (this.over) {
            return;
        }
        this.over = true;
        for (Room r : this.rooms) {
            if (r.order >= this.standing) {
                r.raze(true);
            }
        }
        if (this.standing > 0) {
            Works.add(new Works.Clear(this.rooms.get(this.standing - 1).wall()));
        }
    }

    List<Room> all() {
        return this.rooms.subList(Math.min(this.standing, this.rooms.size()), this.rooms.size());
    }
}
