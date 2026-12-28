package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.core.SleepManager;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;

/** A company that has checked in together, for one night: who they are, the rooms that stand for them, and what goes on between those. */
public final class Stay {
    /** The floor of the hotel, and how much of the world one company has to itself. */
    public static final int FLOOR = 128, STRIP = 2048, LANE = 256, LANES = 8;
    /** Ticks a curtain takes to close over the eyes before anything moves behind it. */
    static final int CLOSING = 5;
    /** The longest a guest waits behind a curtain, or at a door, for a room that is not up yet, in ticks. After that it is finished at once, and the server waits for its ground. */
    static final int WAITS = 140;
    private static final List<Stay> ALL = new ArrayList<>();

    public final ServerWorld world;
    public final int id, slot;
    public final long seed;
    /** When it began and how long it may last, by the time of the waking world. */
    public final long began, lasts;
    public final Map<UUID, Lodger> lodgers = new LinkedHashMap<>();
    /** The lobby (0) and the landings, by number: each stands once for the whole company. */
    final Map<Integer, Room> anchors = new TreeMap<>();
    final List<Lane> lanes = new ArrayList<>();
    /** Those of the company who have been evicted tonight, and can be called back. */
    final java.util.Set<UUID> evicted = new java.util.LinkedHashSet<>();
    /** How many chains have been laid. */
    int laid;
    private boolean warned, met;
    /** What has been slept away of the night, in ticks; what has been added to it counts against that. */
    private int lost;
    /** How many bottles of night have been let out here, and how many times the desk has been paid for a later morning. */
    private int poured, later;
    /** For how long it has been waiting for its first guest. */
    int idle;
    /** Till when nothing in the hotel moves: somebody of the company has come to themselves in the middle of the dream. */
    long lucidUntil;
    public int ticks;

    private Stay(ServerWorld world, int slot, long seed) {
        this.world = world;
        this.id = HotelState.of(world.getServer()).nextStay();
        this.slot = slot;
        this.seed = seed;
        ServerWorld over = world.getServer().getOverworld();
        this.began = over.getTime();
        long tod = over.getTimeOfDay() % 24000L;
        // it is over with the night it began in. Somebody else who wakes early may bring the morning before that: the thirteenth hour knows nothing of it
        this.lasts = tod >= 12000L && tod < Hotel.DAWN - 200 ? com.windykindy49.dreamrift.core.BorrowedNight.lasts(world.getServer(), tod, Hotel.DAWN) : Hotel.DAY_STAY;
    }

    // ------------------------------------------------------------------------------------------------ all of them

    public static Collection<Stay> all() {
        return ALL;
    }

    /** The stay this player is in now, or null. */
    public static Stay of(UUID who) {
        for (Stay s : ALL) {
            if (s.lodgers.containsKey(who)) {
                return s;
            }
        }
        return null;
    }

    public static Lodger lodger(net.minecraft.entity.Entity e) {
        Stay s = e == null ? null : of(e.getUuid());
        return s == null ? null : s.lodgers.get(e.getUuid());
    }

    public static Stay byId(int id) {
        for (Stay s : ALL) {
            if (s.id == id) {
                return s;
            }
        }
        return null;
    }

    static Stay open(ServerWorld world, long seed) {
        HotelState state = HotelState.of(world.getServer());
        int slot = 0;
        while (taken(slot) || state.touches(new int[]{slot * STRIP, 0, -30000, slot * STRIP + STRIP - 1, 255, 30000})) {
            slot++;
        }
        Stay s = new Stay(world, slot, seed);
        ALL.add(s);
        return s;
    }

    private static boolean taken(int slot) {
        for (Stay s : ALL) {
            if (s.slot == slot) {
                return true;
            }
        }
        return false;
    }

    static void tickAll() {
        for (Stay s : new ArrayList<>(ALL)) {
            s.tick();
        }
    }

    static void forget() {
        ALL.clear();
    }

    // ------------------------------------------------------------------------------------------------ where things lie

    /** The middle of a strip a chain is laid along. */
    int x(int lane) {
        return this.slot * STRIP + LANE / 2 + lane * LANE;
    }

    /** The lobby or a landing: it is put up when it is first wanted. */
    public Room anchor(int number) {
        Room r = this.anchors.get(number);
        if (r == null) {
            RoomPlan plan = number == 0 ? RoomPlans.plan("lobby") : Further.landing(number);
            if (plan == null) {
                plan = RoomPlans.plan("lobby");
            }
            int i = number / 10;
            BlockPos at = new BlockPos(this.x(i % LANES) - plan.sx / 2, FLOOR - 1 - JsonY.of(plan), -192 - i / LANES * 192);
            Decor decor = plan.decor.isEmpty() ? RoomPlans.decorFor(Math.max(1, number), new java.util.Random(this.seed + number), null) : RoomPlans.decorOf(plan);
            r = new Room(this, null, -1, number, plan, decor, false, at, this.seed + number * 31L);
            this.anchors.put(number, r);
            r.build(false);
        }
        return r;
    }

    /** Some anchors reach below their floor; the plan says how far. */
    private static final class JsonY {
        static int of(RoomPlan plan) {
            return net.minecraft.util.JsonHelper.getInt(plan.args, "below", 0);
        }
    }

    Decor passageDecor(int number) {
        Decor d = RoomPlans.decor("passage");
        return d != null ? d : RoomPlans.decorFor(Math.max(1, number), new java.util.Random(this.seed), null);
    }

    /** The chain that starts with this number: the one that is there, if its beginning still stands, or a new one. */
    Lane lane(int from, boolean fresh) {
        if (!fresh) {
            for (Lane l : this.lanes) {
                if (l.from == from && l.standing == 0 && !l.over) {
                    return l;
                }
            }
        }
        int index = 0;
        HotelState state = HotelState.of(this.world.getServer());
        while (index < LANES - 1 && (this.laneTaken(index) || state.touches(this.strip(index)))) {
            index++;
        }
        for (Works.Job j : Works.touching(this.strip(index))) {
            Works.finish(this.world, j);
            state.cleared(j.box);
        }
        Lane l = new Lane(this, index, from);
        this.lanes.add(l);
        return l;
    }

    private int[] strip(int index) {
        return new int[]{this.x(index) - LANE / 2, 0, 0, this.x(index) + LANE / 2 - 1, 255, 30000};
    }

    private boolean laneTaken(int index) {
        for (Lane l : this.lanes) {
            if (l.index == index && !l.over) {
                return true;
            }
        }
        return false;
    }

    /** What stands on the door that leads on from this room. */
    public String says(Room r) {
        if (r.lane != null && r.number % 10 == 0) {
            return "*";
        }
        int next = FloorPlan.after(r.number);
        return r.lane == null && !Further.leads(this, next) ? "" : Integer.toString(next);
    }

    /** The rooms somebody went through on the last nights. */
    java.util.Set<String> lately(HotelGuest g) {
        java.util.Set<String> out = new java.util.HashSet<>();
        for (NbtElement e : g.raw().getList("lately", NbtElement.STRING_TYPE)) {
            out.add(e.asString());
        }
        return out;
    }

    private void remember(HotelGuest g, String plan) {
        NbtList list = g.raw().getList("lately", NbtElement.STRING_TYPE);
        for (int i = 0; i < list.size(); i++) {
            if (list.getString(i).equals(plan)) {
                list.remove(i--);
            }
        }
        list.add(NbtString.of(plan));
        while (list.size() > Hotel.REMEMBERS) {
            list.remove(0);
        }
        g.raw().put("lately", list);
    }

    // ------------------------------------------------------------------------------------------------ guests

    /** Takes a guest in at the lobby or at a landing. Returns where they stand and which way they look. */
    Lodger admit(ServerPlayerEntity player, int landing) {
        Lodger l = new Lodger(this, player.getUuid());
        l.number = landing;
        this.lodgers.put(player.getUuid(), l);
        Room at = this.anchor(landing);
        at.build(true);
        l.room = null;
        return l;
    }

    private HomeLook home;

    /** What the home of the first of the company looks like. */
    HomeLook home() {
        if (this.home == null) {
            for (Lodger l : this.lodgers.values()) {
                if (l.player() != null) {
                    this.home = HomeLook.of(com.windykindy49.dreamrift.core.DreamerState.of(l.player()));
                    break;
                }
            }
        }
        return this.home;
    }

    /** The places of the waking world that have been rooms tonight. */
    public final java.util.Set<Long> places = new java.util.HashSet<>();

    public boolean lucid() {
        return this.world.getServer().getOverworld().getTime() < this.lucidUntil;
    }

    /** Whoever is of the company and not in this room is no concern of it. */
    public Lodger nearest(Vec3d at, double within) {
        Lodger best = null;
        double d = within * within;
        for (Lodger l : this.lodgers.values()) {
            ServerPlayerEntity p = l.player();
            if (p != null && !p.isSpectator() && p.squaredDistanceTo(at) < d) {
                d = p.squaredDistanceTo(at);
                best = l;
            }
        }
        return best;
    }

    /** The highest landing that has been put up for the company. */
    int highest() {
        int n = 0;
        for (Map.Entry<Integer, Room> e : this.anchors.entrySet()) {
            if (e.getValue().visited) {
                n = Math.max(n, e.getKey());
            }
        }
        return n;
    }

    /** Ticks till dawn. */
    public long left() {
        return this.lasts - (this.world.getServer().getOverworld().getTime() - this.began) - this.lost;
    }

    /** Takes so many ticks off what is left of the night. Dawn itself comes when it does. */
    public void lose(int ticks) {
        this.lost += ticks;
    }

    private void gain(int ticks) {
        this.lost -= ticks;
        // (the clock will strike again when there is a minute left)
        this.warned &= this.left() <= Hotel.CLOCK_WARNS;
    }

    /** A bottle of some other night is let out here. No night takes more than a few. */
    public boolean pour(int ticks) {
        if (this.poured >= Hotel.POURS) {
            return false;
        }
        this.poured++;
        this.gain(ticks);
        return true;
    }

    /** What the desk asks for a later morning now, or 0 when it has none left to sell. */
    public int laterPrice() {
        return this.later >= Hotel.LATER_MOST ? 0 : HotelScreens.LATER_PRICE * (this.later + 1);
    }

    /** The company has paid: its morning comes later. */
    void later() {
        this.later++;
        this.gain(Hotel.LATER);
    }

    /** Whether the night stands still for this company: the moon is held in the waking world, or the master of the house is being fought, or has been and his guests have not had yet what they are to have. */
    private boolean stands() {
        Room hall = this.anchors.get(100);
        return com.windykindy49.dreamrift.core.BorrowedNight.nailed(this.world.getServer())
            || hall != null && hall.kind instanceof com.windykindy49.dreamrift.hotel.room.Ballroom b && b.fight() != null && (b.fight().on() || b.owes());
    }

    // ------------------------------------------------------------------------------------------------ the tick

    private void tick() {
        this.ticks++;
        this.lodgers.values().removeIf(l -> {
            ServerPlayerEntity p = l.player();
            boolean gone = p == null || !Hotel.is(p.getWorld()) || !SleepManager.isAsleep(p);
            if (gone) {
                this.remembered(l);
            }
            return gone;
        });
        if (this.lodgers.isEmpty()) {
            // (a lobby made ready for somebody who is falling asleep, or stands before the lone door, waits for them a little)
            if (this.met || ++this.idle > 300) {
                this.end();
            }
            return;
        }
        this.met = true;
        if (this.stands()) {
            this.lost--;
        }
        if (this.ticks % 10 == 0) {
            if (this.left() <= 0) {
                for (Lodger l : new ArrayList<>(this.lodgers.values())) {
                    // (the silver card buys a guest one minute more)
                    if (l.guest().card() < 2 || this.left() <= -Hotel.LATE_CHECKOUT) {
                        SleepManager.wake(l.player(), SleepManager.Wake.TIMEOUT, 0.0F, null);
                    }
                }
                return;
            }
            if (!this.warned && this.left() <= Hotel.CLOCK_WARNS) {
                this.warned = true;
                for (Lodger l : this.lodgers.values()) {
                    ServerPlayerEntity p = l.player();
                    p.playSound(HotelSounds.CLOCK_STRIKES, SoundCategory.AMBIENT, 0.8F, 1.0F);
                }
            }
        }
        for (Lodger l : new ArrayList<>(this.lodgers.values())) {
            ServerPlayerEntity p = l.player();
            if (p == null) {
                continue;
            }
            l.step = p.getPos().subtract(l.was);
            l.still = l.step.horizontalLengthSquared() < 1.0E-5 && Math.abs(l.step.y) < 0.01 ? l.still + 1 : 0;
            l.was = p.getPos();
            l.calm++;
            l.looks(p);
            if (l.put >= 0) {
                this.lighten(l, p);
            }
            if (l.crossing != null) {
                this.cross(l, p);
            } else {
                this.locate(l, p);
                if (l.heldBy != null && (l.heldBy.isRemoved() || l.heldBy.getWorld() != p.getWorld() || l.heldBy.squaredDistanceTo(p) > 144.0)) {
                    // (whoever held them is gone, or they are; nobody is held by one who is not there)
                    l.heldBy = null;
                    HotelNet.struggle(p, -1);
                }
            }
            Tremble.tick(l, p);
            l.trace.note(p, l.room);
            l.trace.follow(l.room, p);
            com.windykindy49.dreamrift.hotel.room.Echoes.tick(l, p);
        }
        boolean lucid = this.lucid();
        for (Room r : this.standing()) {
            if (!r.ready || r.closed) {
                continue;
            }
            r.stands();
            r.kind.stands();
            for (Unseen.Watch w : r.watches) {
                w.tick();
            }
            boolean anybody = !r.here().isEmpty();
            if (anybody) {
                r.age++;
            }
            if (!lucid && (anybody || r.exit != null && r.exit.open)) {
                r.kind.tick();
                if (anybody && r.lane != null) {
                    r.twists.forEach(t -> t.tick());
                    com.windykindy49.dreamrift.hotel.room.Staff.tick(r);
                    com.windykindy49.dreamrift.hotel.room.Scares.tick(r);
                    com.windykindy49.dreamrift.hotel.room.Yesterday.tick(r);
                    com.windykindy49.dreamrift.hotel.room.Fears.tick(r);
                    RoomService.tick(r);
                }
            }
            this.doors(r);
            this.behind(r);
        }
        for (Lane l : new ArrayList<>(this.lanes)) {
            l.trim();
            if (l.over) {
                this.lanes.remove(l);
            }
        }
        if (this.ticks % 100 == 0) {
            for (Room r : this.standing()) {
                if (!r.closed) {
                    Works.hold(this.world, r.box());
                }
            }
        }
    }

    public List<Room> standing() {
        List<Room> out = new ArrayList<>(this.anchors.values());
        for (Lane l : this.lanes) {
            out.addAll(l.all());
        }
        return out;
    }

    public Room roomAt(Vec3d at) {
        for (Room r : this.standing()) {
            if (!r.closed && r.contains(at)) {
                return r;
            }
        }
        return null;
    }

    private final Map<UUID, Integer> astray = new HashMap<>();

    private void locate(Lodger l, ServerPlayerEntity p) {
        Room r = l.room != null && !l.room.closed && (l.room.contains(p.getPos()) || l.room.service != null && l.room.service.contains(p.getPos())) ? l.room : this.roomAt(p.getPos());
        if (r == null) {
            // outside of everything: nobody is lost in this hotel for long
            if (this.astray.merge(l.id, 1, Integer::sum) > 10 || p.getY() < FLOOR - 60) {
                this.astray.remove(l.id);
                Room back = l.room != null && !l.room.closed ? l.room : this.anchor(FloorPlan.landingBefore(Math.max(1, l.number)));
                HotelNet.wipe(p, HotelNet.DARK, false);
                Folds.to(p, Vec3d.ofBottomCenter(back.entrance()), 0.0F);
                Tremble.fright(l, 20.0F);
            }
            return;
        }
        this.astray.remove(l.id);
        if (r != l.room) {
            Room before = l.room;
            l.room = r;
            if (before != null) {
                before.kind.left(l);
                before.twists.forEach(t -> t.left(l));
            }
            this.entered(l, p, r);
        }
        // through the curtain, and out from behind another one just like it
        Room.Place curtain = r.spot("curtain_out");
        if (curtain != null && p.getZ() >= curtain.pos().getZ() + 0.4 && Math.abs(p.getX() - curtain.pos().getX() - 0.5) < 1.2 && Math.abs(p.getY() - curtain.pos().getY()) < 2.5) {
            Room to = r.lane != null ? this.anchor(r.number) : this.lane(FloorPlan.after(r.number), false).rooms.get(0);
            this.pass(l, curtain, to);
        }
    }

    /** Sends a guest from one curtain to the other: where they were before the one, they are now before the other. */
    void pass(Lodger l, Room.Place from, Room to) {
        Room.Place in = to.spot("curtain_in");
        Lodger.Crossing c = new Lodger.Crossing();
        c.to = to;
        c.by = Vec3d.of(in.pos().subtract(from.pos()));
        l.crossing = c;
        HotelNet.wipe(l.player(), HotelNet.CURTAIN, true);
        l.player().playSound(HotelSounds.CURTAIN, SoundCategory.PLAYERS, 0.8F, 1.0F);
    }

    /** Takes a guest somewhere else altogether, behind closed eyes. */
    public void carry(Lodger l, Room to, Vec3d at, float yaw, int how, Runnable then) {
        this.carry(l, to, at, yaw, how, CLOSING, then);
    }

    /** The same, with the eyes closed for longer before anything is seen again. */
    public void carry(Lodger l, Room to, Vec3d at, float yaw, int how, int ticks, Runnable then) {
        Lodger.Crossing c = new Lodger.Crossing();
        c.in = Math.max(CLOSING, ticks);
        if (!to.ready) {
            to.build(false);
        }
        c.to = to;
        c.by = at;
        c.set = true;
        c.yaw = yaw;
        c.then = then;
        l.crossing = c;
        HotelNet.wipe(l.player(), how, true);
    }

    /** Takes a guest back to an earlier number: a chain of its own begins there. Whoever goes with them comes to the same one. */
    public void back(Lodger l, int number, int how, Runnable then) {
        Lane lane = this.lane(number, false);
        Room first = lane.rooms.get(0);
        Room.Place in = first.spot("curtain_in");
        this.carry(l, first, Vec3d.ofBottomCenter(in.pos()).add(0.0, 0.0, 1.0), 0.0F, how, () -> {
            l.number = FloorPlan.before(number);
            l.room = null;
            if (then != null) {
                then.run();
            }
        });
    }

    private void cross(Lodger l, ServerPlayerEntity p) {
        Lodger.Crossing c = l.crossing;
        if (--c.in > 0) {
            return;
        }
        if (c.to != null && !c.to.ready) {
            // (with the eyes covered a guest can wait a moment, and the server need not: ground that is on its way would hold up everybody on it)
            if (c.in > -WAITS) {
                c.from = c.from == null ? p.getPos() : c.from;
                return;
            }
            c.to.build(true);
        }
        if (c.set) {
            Folds.to(p, c.by, c.yaw);
        } else if (c.from != null) {
            // (wherever they have strayed to in the meantime)
            Folds.to(p, c.from.add(c.by), p.getYaw());
        } else {
            Folds.by(p, c.by.x, c.by.y, c.by.z);
        }
        l.crossing = null;
        l.was = p.getPos();
        l.put = 0;
        if (c.then != null) {
            c.then.run();
        }
        com.windykindy49.dreamrift.hotel.entity.BellhopEntity.along(l);
        HotelNet.wipe(p, HotelNet.CURTAIN, false);
        this.locate(l, p);
    }

    /**
     * A game that is told of a place a moment after its lamps were lit is told of the lamps and not yet of their light, and reckons with the darkness from then on.
     * So whoever has been put down somewhere is told of the light once more, when it has spread.
     */
    private void lighten(Lodger l, ServerPlayerEntity p) {
        int t = ++l.put;
        if (t != 8 && t != 30 && t != 80) {
            return;
        }
        if (t == 80) {
            l.put = -1;
        }
        java.util.Set<ChunkPos> all = new java.util.LinkedHashSet<>();
        for (Room r : l.room == null ? List.<Room>of() : l.room.lane == null ? List.of(l.room) : l.room.lane.all()) {
            int[] b = r.box();
            for (int cx = b[0] >> 4; cx <= b[3] >> 4; cx++) {
                for (int cz = b[2] >> 4; cz <= b[5] >> 4; cz++) {
                    all.add(new ChunkPos(cx, cz));
                }
            }
        }
        for (ChunkPos c : all) {
            if (c.getChebyshevDistance(p.getChunkPos()) <= 6) {
                p.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.LightUpdateS2CPacket(c, this.world.getChunkManager().getLightingProvider(), null, null));
            }
        }
    }

    private void entered(Lodger l, ServerPlayerEntity p, Room r) {
        boolean first = !r.visited;
        r.visited = true;
        if (r.lane != null) {
            Room next = r.lane.after(r);
            if (r.number > l.number) {
                l.number = r.number;
                HotelGuest g = l.guest();
                this.remember(g, r.plan.name());
                HotelState.Line line = HotelState.of(this.world.getServer()).line(l.id);
                line.name = p.getGameProfile().getName();
                com.windykindy49.dreamrift.hotel.wing.GuestBook.walked(g, line, r.number);
                Hotel.reached(p, r.number);
            }
            // the landing at the end is put up while there is still a floor to go
            if (r.number % 10 >= (r.number / 10 == 9 ? 6 : 8) || next == null) {
                Room landing = this.anchor(FloorPlan.landingAfter(r.number));
                Works.hold(this.world, landing.box());
            }
        } else {
            l.number = Math.max(l.number, r.number);
            if (r.number > 0) {
                this.landed(l, p, r);
                RoomService.late(l, r);
            }
            if (Further.leads(this, FloorPlan.after(r.number))) {
                this.lane(FloorPlan.after(r.number), false);
            }
        }
        String air = r.plan.air();
        HotelNet.place(p, air.equals("dread") && Hotel.gentle() ? "corridor" : air);
        if (r.lane != null) {
            com.windykindy49.dreamrift.hotel.room.Quiet.sky(r, l);
            com.windykindy49.dreamrift.hotel.room.Staff.ahead(r);
        }
        r.kind.entered(l, first);
        r.twists.forEach(t -> t.entered(l, first));
    }

    private void landed(Lodger l, ServerPlayerEntity p, Room landing) {
        HotelGuest g = l.guest();
        boolean news = g.landing() < landing.number;
        g.reach(landing.number);
        Found.landed(p.getInventory());
        if (landing.number % 20 == 0 && landing.number < 100) {
            GuestCards.earned(p, g, landing.number / 20);
        }
        Hotel.landed(p, landing.number, news);
        com.windykindy49.dreamrift.hotel.wing.Wing.landed(l, landing);
    }

    // ------------------------------------------------------------------------------------------------ doors

    /** The door this guest has come by, if this is it and there is nothing behind it any more. */
    RoomDoor passed(Lodger l, BlockPos pos) {
        Room before = l.room == null || l.room.lane == null ? null : l.room.lane.room(l.room.order - 1);
        RoomDoor d = before == null || !before.closed ? null : before.exit;
        return d != null && d.hangs() && (d.pos.equals(pos) || d.pos.up().equals(pos)) ? d : null;
    }

    /** Somebody has laid a hand on a door. */
    void touch(Lodger l, RoomDoor d) {
        Room r = d.room;
        ServerPlayerEntity p = l.player();
        if (r.closed && l.room != null && l.room.service != null && l.room.service.at(d.pos) && l.room.service.touched(l)) {
            return;
        }
        if (d.open) {
            if (this.clear(d)) {
                d.close();
            }
            return;
        }
        if (d.asked != null) {
            return;
        }
        if (r.closed) {
            if (com.windykindy49.dreamrift.hotel.room.Fears.back(l)) {
                return;
            }
            // nothing is behind it any more: the number has been made up
            d.rattle();
            return;
        }
        if (d.role == RoomDoor.Role.SHUT || d.number.isEmpty() && d.role == RoomDoor.Role.ON) {
            if (!r.kind.opens(l, d)) {
                return;
            }
            d.rattle();
            return;
        }
        for (com.windykindy49.dreamrift.hotel.wing.Twist t : r.twists) {
            if (!t.opens(l, d)) {
                return;
            }
        }
        if (d.locked) {
            ItemStack key = key(p.getInventory(), d.number);
            if (key == null) {
                d.rattle();
                p.sendMessage(Text.translatable("message.dreamrift.hotel.locked"), true);
                return;
            }
            key.decrement(1);
            d.locked = false;
            d.sound(HotelSounds.KEY_TURNS, 1.0F, 1.0F);
        }
        if (!com.windykindy49.dreamrift.hotel.room.Fears.opens(l, d) || !r.kind.opens(l, d)) {
            return;
        }
        if (this.leadsNowhere(d)) {
            // the handle is held down, and the door gives way as soon as there is something behind it
            d.asked = l;
            d.askedFor = 0;
            return;
        }
        this.open(l, d);
    }

    /** Whether the room behind a door is not up yet. */
    private boolean leadsNowhere(RoomDoor d) {
        Room next = d.role == RoomDoor.Role.ON && d.room.lane != null ? d.room.lane.after(d.room) : null;
        return next != null && !next.ready;
    }

    private void open(Lodger l, RoomDoor d) {
        d.hush = com.windykindy49.dreamrift.hotel.waking.Livery.whole(l.player());
        d.open();
        if (d.role != RoomDoor.Role.ON) {
            d.room.kind.opened(l, d);
        }
    }

    static ItemStack key(PlayerInventory inv, String number) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(HotelItems.KEY) && s.hasNbt() && s.getNbt().getString("Number").equals(number)) {
                return s;
            }
        }
        return null;
    }

    /** Whether nobody stands in the doorway. */
    private boolean clear(RoomDoor d) {
        Box way = new Box(d.pos).stretch(0.0, 1.0, 0.0).expand(0.35, 0.0, 0.75);
        for (Lodger l : this.lodgers.values()) {
            ServerPlayerEntity p = l.player();
            if (p != null && p.getBoundingBox().intersects(way)) {
                return false;
            }
        }
        return true;
    }

    private void doors(Room r) {
        for (RoomDoor d : r.doors) {
            if (d.asked != null) {
                if (this.leadsNowhere(d)) {
                    if (++d.askedFor < WAITS) {
                        continue;
                    }
                    r.lane.next(r);
                }
                Lodger by = d.asked;
                d.asked = null;
                this.open(by, d);
            }
            if (!d.open) {
                continue;
            }
            d.openFor++;
            boolean passed = r.lane != null && d == r.exit;
            if (passed) {
                for (Lodger l : this.lodgers.values()) {
                    passed &= l.room == null || l.room.lane != r.lane || l.room.order > r.order;
                }
            }
            if ((d.openFor > Hotel.DOOR_WAITS || passed && d.openFor > 30) && this.clear(d)) {
                d.close();
            }
        }
    }

    /** What is behind a closed door is heard through it, by whoever stands near. */
    private void behind(Room r) {
        if (r.lane == null || r.exit == null || r.exit.open || (this.ticks + r.order * 7) % 50 != 0) {
            return;
        }
        Room next = r.order + 1 < r.lane.rooms.size() ? r.lane.rooms.get(r.order + 1) : null;
        if (next == null || next.plan.behind.isEmpty() || next.visited) {
            return;
        }
        Vec3d at = r.exit.middle().add(0.0, 0.0, 1.2);
        for (Lodger l : r.here()) {
            if (l.player().squaredDistanceTo(at) < 36.0) {
                net.minecraft.sound.SoundEvent s = net.minecraft.registry.Registries.SOUND_EVENT.get(com.windykindy49.dreamrift.Dreamrift.id(next.plan.behind));
                if (s != null) {
                    this.world.playSound(null, at.x, at.y, at.z, s, SoundCategory.AMBIENT, 0.45F, 0.98F + this.world.random.nextFloat() * 0.04F);
                }
                return;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the end

    /** What a guest has gone through tonight goes into their record. */
    private void remembered(Lodger l) {
        com.windykindy49.dreamrift.core.Dreamer d = com.windykindy49.dreamrift.core.DreamerState.peek(this.world.getServer(), l.id);
        if (d != null && HotelGuest.written(d)) {
            l.trace.keep(HotelGuest.of(d));
            com.windykindy49.dreamrift.core.DreamerState.of(this.world.getServer()).markDirty();
        }
    }

    void leave(UUID who) {
        Lodger l = this.lodgers.get(who);
        if (l != null) {
            this.remembered(l);
        }
        this.lodgers.remove(who);
        if (this.lodgers.isEmpty()) {
            this.end();
        }
    }

    private void end() {
        ALL.remove(this);
        for (Room r : this.anchors.values()) {
            r.raze(true);
        }
        this.anchors.clear();
        for (Lane l : this.lanes) {
            l.raze();
        }
        this.lanes.clear();
    }
}
