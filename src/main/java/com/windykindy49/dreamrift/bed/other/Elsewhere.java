package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.bed.Bed;
import com.windykindy49.dreamrift.bed.BedNet;
import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.BedState;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Theme;
import com.windykindy49.dreamrift.bed.room.Wardrobe;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Vec3d;

/**
 * Where else one gets to from one's own room: by the back of the wardrobe into the room of another child, or into that of a friend who sleeps just now; and by an open page into a book. One's own
 * night stands still meanwhile, if nobody has stayed in it; and all of it is reached on foot and by nothing else.
 */
public final class Elsewhere {
    public static final int ROOM = 1, BOOK = 2;
    /** What comes over one's sight on the way: coats, or a leaf of paper. */
    public static final int COATS = 1, PAGE = 2;
    private static final int TAKES = 12;
    private static final Map<Long, Away> PLACES = new HashMap<>();
    /** Whoever is on the way: where to, how long yet, since when. */
    private static final Map<UUID, Going> GOING = new HashMap<>();

    private static final class Going {
        Away to;
        int friend = -1, left = TAKES, since = now(), what;
    }

    private Elsewhere() {
    }

    private static long key(int plot, int strip) {
        return (long)strip << 32 | plot;
    }

    private static int now() {
        return (int)(net.minecraft.util.Util.getMeasuringTimeMs() / 50L);
    }

    /** The place this one is in, or null when it is none of these. */
    public static Away at(Entity who) {
        return Rooms.is(who.getWorld()) && !who.getWorld().isClient() ? PLACES.get(key(Rooms.plotAt(who.getX()), Rooms.strip(who.getZ()))) : null;
    }

    public static Away at(int plot, int strip) {
        return PLACES.get(key(plot, strip));
    }

    /** The visit somebody or something is part of, or null. */
    public static Visit visit(Entity who) {
        return at(who) instanceof Visit v ? v : null;
    }

    public static Tale tale(Entity who) {
        return at(who) instanceof Tale t ? t : null;
    }

    /** The server goes down: whoever is in one of them is about to be woken, and it is as if they had gone home first. */
    public static void stop() {
        for (Away a : PLACES.values()) {
            List<ServerPlayerEntity> in = a.players();
            if (!in.isEmpty()) {
                a.sweeps(in.get(0));
            }
            in.forEach(p -> returns(p, a));
            a.close();
        }
        PLACES.clear();
        GOING.clear();
    }

    public static void tick(MinecraftServer server) {
        for (Iterator<Map.Entry<UUID, Going>> it = GOING.entrySet().iterator(); it.hasNext();) {
            Map.Entry<UUID, Going> e = it.next();
            Going g = e.getValue();
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(e.getKey());
            if (player == null || !SleepManager.isDreaming(player) || !Rooms.is(player.getWorld())) {
                it.remove();
                if (player != null) {
                    BedNet.outOf(player);
                }
                continue;
            }
            // (while one was on the way the night there may have come to its end)
            boolean gone = g.to != null && g.to.gone(), ready = !gone && (g.to != null ? g.to.ready() : Rooms.ready(Rooms.world(server), g.friend));
            if (--g.left <= 0 && ready) {
                it.remove();
                if (g.to != null) {
                    arrive(player, g.to, g.what);
                } else {
                    comes(player, g.friend);
                }
            } else if (gone || now() - g.since > 900) {
                // (it has come to nothing: one is where one was)
                it.remove();
                BedNet.crawl(player, BedNet.BACK, g.what);
            }
        }
        // (one who is bitten to death in one of them wakes in the middle of its tick, and what lies by their room goes with them)
        for (Away a : new ArrayList<>(PLACES.values())) {
            if (PLACES.get(key(a.plot, a.strip)) != a) {
                continue;
            }
            Map.Entry<UUID, Dreamer> host = Rooms.owner(server, a.plot);
            boolean old = host == null || host.getValue().sleepStart != a.sleep;
            if (a.players().isEmpty() && GOING.values().stream().noneMatch(g -> g.to == a) && (old || a.gone())) {
                a.close();
                PLACES.remove(key(a.plot, a.strip));
            } else {
                a.tick();
            }
        }
    }

    // ------------------------------------------------------------------ the way out
    /** Whether this one is on the way already. */
    public static boolean goes(ServerPlayerEntity player) {
        return GOING.containsKey(player.getUuid());
    }

    private static Going go(ServerPlayerEntity player, int what) {
        Going g = new Going();
        g.what = what;
        GOING.put(player.getUuid(), g);
        BedNet.crawl(player, BedNet.IN, what);
        player.getServerWorld().playSound(null, player.getBlockPos(), what == PAGE ? BedSounds.PAGE_TURNS : BedSounds.CLOTH, SoundCategory.PLAYERS, 0.9F, 0.9F);
        return g;
    }

    private static void from(ServerPlayerEntity player) {
        Vec3d p = Rooms.local(player.getPos());
        NbtCompound from = new NbtCompound();
        from.putInt("plot", Rooms.plotAt(player.getX()));
        from.putDouble("x", p.x);
        from.putDouble("y", p.y);
        from.putDouble("z", p.z);
        from.putFloat("yaw", player.getYaw());
        DreamerState.of(player).memory.put("bed_from", from);
    }

    /** Whether something waits behind the back of this dreamer's wardrobe tonight: all seven nights have been lived through, and it has not been watched through yet. */
    public static boolean waits(MinecraftServer server, int plot) {
        Map.Entry<UUID, Dreamer> host = Rooms.owner(server, plot);
        return host != null && Bed.story(host.getValue()) >= NightRun.TOLD && !(record(server, plot).getBoolean("done") && record(server, plot).getLong("sleep") == host.getValue().sleepStart);
    }

    private static NbtCompound record(MinecraftServer server, int plot) {
        NbtCompound room = BedState.of(server).room(plot);
        if (!room.contains("visit")) {
            room.put("visit", new NbtCompound());
        }
        return room.getCompound("visit");
    }

    /** Whose room it is tonight: what it is about and what it is afraid of. It stays so till the dreamer wakes. */
    public static NbtCompound tonight(MinecraftServer server, int plot) {
        NbtCompound r = record(server, plot);
        Map.Entry<UUID, Dreamer> host = Rooms.owner(server, plot);
        long sleep = host == null ? 0L : host.getValue().sleepStart;
        if (r.getLong("sleep") != sleep || !r.contains("seed")) {
            int was = r.contains("theme") ? r.getInt("theme") : -1, feared = r.contains("dread") ? r.getInt("dread") : -1, n = r.getInt("count") + 1;
            java.util.Random dice = new java.util.Random(sleep * 31L + plot * 104729L + n);
            // those whose sticker one has not got come first, and never the same thing twice running
            List<int[]> all = new ArrayList<>(), left = new ArrayList<>();
            for (Theme t : Theme.values()) {
                for (Dread d : Dread.values()) {
                    if (t.ordinal() != was && d.ordinal() != feared) {
                        all.add(new int[]{t.ordinal(), d.ordinal()});
                        if (host != null && !Stickers.has(host.getValue(), Stickers.of(t, d))) {
                            left.add(new int[]{t.ordinal(), d.ordinal()});
                        }
                    }
                }
            }
            if (left.isEmpty() && host != null) {
                // (only what was there the last time is left: then it is that, but another room)
                for (Theme t : Theme.values()) {
                    for (Dread d : Dread.values()) {
                        if (!Stickers.has(host.getValue(), Stickers.of(t, d))) {
                            left.add(new int[]{t.ordinal(), d.ordinal()});
                        }
                    }
                }
            }
            int[] one = left.isEmpty() ? all.get(dice.nextInt(all.size())) : left.get(dice.nextInt(left.size()));
            r.putLong("sleep", sleep);
            r.putInt("theme", one[0]);
            r.putInt("dread", one[1]);
            r.putLong("seed", dice.nextInt(1 << 20));
            r.putInt("count", n);
            r.putBoolean("done", false);
            BedState.of(server).markDirty();
        }
        return r;
    }

    /** The room behind the wardrobe of this one's room, as it is tonight; null when it has been watched through. */
    public static Visit visit(MinecraftServer server, int plot) {
        if (!waits(server, plot)) {
            return null;
        }
        NbtCompound r = tonight(server, plot);
        long sleep = r.getLong("sleep");
        Away had = PLACES.get(key(plot, ROOM));
        if (had instanceof Visit v && v.sleep == sleep && !v.gone()) {
            return v;
        }
        if (had != null) {
            had.close();
        }
        Visit v = new Visit(server, plot, sleep, Theme.of(r.getInt("theme")), Dread.of(r.getInt("dread")), r.getLong("seed"));
        PLACES.put(key(plot, ROOM), v);
        return v;
    }

    /** It has been watched through, or it has cried: tonight nobody opens there any more. */
    static void done(MinecraftServer server, int plot) {
        record(server, plot).putBoolean("done", true);
        BedState.of(server).markDirty();
    }

    /** Somebody comes near the back of the wardrobe: what is behind it is made ready, so that nobody has to wait for it. */
    public static void nears(MinecraftServer server, int plot) {
        Visit v = visit(server, plot);
        if (v != null) {
            v.ready();
        }
    }

    /** Through the back of the wardrobe into the room of another child. */
    public static boolean goes(ServerPlayerEntity player, int plot) {
        Visit v = goes(player) ? null : visit(player.getServer(), plot);
        if (v == null || v.players().size() >= Rooms.MOST) {
            return false;
        }
        from(player);
        go(player, COATS).to = v;
        return true;
    }

    /** Into a book that lies open. */
    public static boolean reads(ServerPlayerEntity player, int which) {
        NightRun run = Rooms.run(player);
        if (run == null || goes(player)) {
            return false;
        }
        Away had = PLACES.get(key(run.plot, BOOK));
        long sleep = run.record().getLong("sleep");
        if (had instanceof Tale t && t.sleep == sleep && t.which == which && !t.gone()) {
            if (t.players().size() >= Rooms.MOST) {
                return false;
            }
        } else {
            if (had != null && !had.players().isEmpty()) {
                // (somebody is in another one just now, and there is one lamp to read by)
                return false;
            }
            if (had != null) {
                had.close();
            }
            had = Tale.of(player.getServer(), run.plot, sleep, which);
            PLACES.put(key(run.plot, BOOK), had);
        }
        from(player);
        go(player, PAGE).to = had;
        return true;
    }

    /** The wax goes over something in the colouring book. */
    public static boolean colours(ServerPlayerEntity player, net.minecraft.util.math.BlockPos at) {
        return at(player) instanceof Outlines o && o.colours(at, player);
    }

    /** What was only lent where one was stays there; and what somebody there has lost can be found there again. */
    private static void returns(ServerPlayerEntity player, Away there) {
        player.getInventory().remove(com.windykindy49.dreamrift.bed.item.Toys5::lent, -1, player.playerScreenHandler.getCraftingInput());
        if (com.windykindy49.dreamrift.bed.item.Toys5.lent(player.currentScreenHandler.getCursorStack())) {
            player.currentScreenHandler.setCursorStack(net.minecraft.item.ItemStack.EMPTY);
        }
        if (there instanceof Visit v) {
            v.missed();
        }
    }

    private static void arrive(ServerPlayerEntity player, Away to, int what) {
        PLACES.put(key(to.plot, to.strip), to);
        player.stopRiding();
        double[] in = to.entry();
        Vec3d p = to.at(in[0], in[1], in[2]);
        SleepManager.move(player, Rooms.world(player.getServer()), p.x, p.y, p.z, (float)in[3], 0.0F);
        player.setVelocity(Vec3d.ZERO);
        player.fallDistance = 0.0F;
        to.join(player);
        BedNet.crawl(player, BedNet.THERE, what);
    }

    // ------------------------------------------------------------------ to a friend, and home again
    /** Where one stands when one has come through the back of a wardrobe. */
    public static final double[] AT_BACK = {Wardrobe.X1 - 3.0, Wardrobe.FLOOR, 88.5, 90.0};

    /** By the back of the wardrobe to a friend who is in their room just now; or, from there, home. */
    public static boolean goesTo(ServerPlayerEntity player, int plot) {
        NightRun run = Rooms.run(plot);
        boolean home = DreamerState.of(player).home() == plot;
        if (goes(player) || !home && (run == null || run.players().isEmpty() || run.players().size() >= Rooms.MOST)) {
            return false;
        }
        go(player, COATS).friend = plot;
        return true;
    }

    private static void comes(ServerPlayerEntity player, int plot) {
        NightRun run = Rooms.run(plot), was = Rooms.run(player);
        Dreamer d = DreamerState.of(player);
        boolean home = d.home() == plot;
        if (!home && (run == null || run.players().isEmpty())) {
            // (the friend has woken meanwhile: one is where one was)
            BedNet.crawl(player, BedNet.BACK, COATS);
            return;
        }
        if (home && Rooms.lit(player.getServer(), d, plot) == null) {
            // (somebody who stayed in one's own room has seen that night through, or it has cried: there is not another in the same sleep)
            Rooms.leave(player);
            return;
        }
        if (was != null) {
            was.part(player);
        }
        if (home || (run.opened() & com.windykindy49.dreamrift.bed.room.Opened.WOOD) != 0) {
            Rooms.settle(player, plot, AT_BACK[0], AT_BACK[1], AT_BACK[2], (float)AT_BACK[3], 0.0F);
        } else {
            // the friend's wardrobe is shut yet: one comes out where everybody does
            Rooms.settle(player, plot, com.windykindy49.dreamrift.bed.room.Room.ENTRY[0], com.windykindy49.dreamrift.bed.room.Room.ENTRY[1], com.windykindy49.dreamrift.bed.room.Room.ENTRY[2], -146.0F, -6.0F);
        }
        BedNet.crawl(player, BedNet.BACK, COATS);
    }

    /** One has gone into the dark behind somebody else's coats, or off the last page: one is in one's own room again, where one left it. */
    public static void back(ServerPlayerEntity player) {
        Rooms.through(player, () -> {
            if (at(player) != null && player.isAlive() && SleepManager.isDreaming(player)) {
                home(player);
            }
        });
    }

    /** Where in the room on that plot this one will stand again, and which way they will look: where they went out of it, or, if nobody knows that, by the back of the wardrobe. */
    static double[] stood(ServerPlayerEntity player, int plot) {
        NbtCompound from = DreamerState.of(player).memory.getCompound("bed_from");
        return from.contains("x") && from.getInt("plot") == plot ? new double[]{from.getDouble("x"), from.getDouble("y"), from.getDouble("z"), from.getFloat("yaw") + 180.0F} : AT_BACK;
    }

    static void home(ServerPlayerEntity player) {
        Away a = at(player);
        if (a == null) {
            return;
        }
        if (a.players().size() <= 1) {
            a.sweeps(player);
        }
        returns(player, a);
        double[] to = stood(player, a.plot);
        Rooms.settle(player, a.plot, to[0], to[1], to[2], (float)to[3], 0.0F);
        BedNet.crawl(player, BedNet.BACK, a.strip == ROOM ? COATS : PAGE);
    }

    /** One is being taken out of the room altogether. */
    public static void parts(ServerPlayerEntity player) {
        GOING.remove(player.getUuid());
        Away a = at(player);
        if (a != null && a.players().size() <= 1) {
            a.sweeps(player);
        }
        if (a != null) {
            returns(player, a);
        }
    }

    /** Before one wakes: whoever is on the way is on it no longer; and with the one whose room it is all those go who are in the places by it. */
    public static void beforeWake(ServerPlayerEntity player, Dreamer d) {
        parts(player);
        if (d.guestOf == null) {
            for (int strip : new int[]{ROOM, BOOK}) {
                Away a = PLACES.get(key(d.home(), strip));
                if (a != null) {
                    List<ServerPlayerEntity> others = a.players();
                    others.remove(player);
                    if (!others.isEmpty()) {
                        a.sweeps(others.get(0));
                    }
                    // (they go while it is there yet: what was lent to them stays behind)
                    others.forEach(Rooms::leave);
                    // (another sleep has another room behind that door, and the pages lie flat again)
                    PLACES.remove(key(d.home(), strip));
                    a.close();
                }
            }
        }
    }
}
