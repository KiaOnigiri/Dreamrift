package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Compat;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Passage;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.quiet.entity.LightEntity;
import com.windykindy49.dreamrift.quiet.entity.SeatEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import com.windykindy49.dreamrift.waking.Stash;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * One watch by the bed of one who sleeps. It begins when somebody on a chair beside them nods off: the land about them is looked over and cut out while the head sinks, and then the
 * one on the chair is on it, on the same chair, by the same bed. Up to four may watch together, each on a chair of their own. The night goes by the clock, from ten till six, and
 * every hour somebody else comes for the sleeper. There is one way only to lose: they open their eyes.
 *
 * Whoever is struck down here, or falls off the rim, starts up on their chair, and nods off again a little later if they stay on it. What anybody has on them here is a picture of
 * what they really have; the rest is put by and given back to the last thing, whichever way this ends.
 */
public final class Duty {
    /** How many may watch over one sleeper together. */
    public static int MOST = 4;
    /** How long the head sinks, in ticks; and how long it takes one who has been torn out of it to nod off once more. */
    public static int NODS = 70, AGAIN = 200;
    /** For how long they sleep on when nobody watches any more, in ticks. */
    public static int ALONE = 600;
    /** How long one has, in ticks, till the clock begins to strike ten: by a cradle, and by anybody else; how long an hour is, and the quiet after it. */
    public static int EVENING_CRADLE = 1200, EVENING = 1800, HOUR = 1200, LULL = 600;
    /** How much moonlight one has to begin with. */
    public static int LIGHT = 12;
    /** How many more come for each who watches besides the first, as a part of the whole. */
    public static double COMPANY = 0.25;
    /** What part of a night one has to have been there for it to be called one's own. */
    public static double STOOD = 0.5;
    /** So many of them at a time and no more. */
    public static int CROWD = 40;
    /** Whether whoever has slept till morning asks for five minutes more (0: they do not); for how long they wait for an answer, and how long it is quiet then before it goes on, in ticks. */
    public static int FIVE = 1, ASKS = 300, QUIETER = 400;
    /** By how much sharper their ears are in those minutes, and by how much more each time they ask again. */
    public static double SHARPER = 0.5, AND_SHARPER = 0.15;

    static final int LOOKS = 0, CUTS = 1, LAYS = 2, READY = 3, RUNS = 4, ENDS = 5, OVER = 6;
    /** Between two strokes of the clock, in ticks. */
    static final int STROKE = 26;
    static final String HOST = "quiet:watch";

    private static final Map<UUID, Duty> ALL = new LinkedHashMap<>();
    /** For checks: whatever a helper does is waited for; and a watch that nobody keeps goes on all the same, and nobody comes of themselves. */
    static boolean waits, probes;
    /** For checks: how much of the server's time a tick of all this takes, in millionths of a second. */
    static long spent, longest, counted;
    /** (for whoever measures it: the longest of each kind of step, in millionths of a second) */
    static final Map<String, Long> STEPS = new java.util.TreeMap<>();

    static long took(String what, long since) {
        long now = System.nanoTime();
        STEPS.merge(what, (now - since) / 1000L, Math::max);
        return now;
    }


    /** One who watches. */
    static final class Watcher {
        static final int NODDING = 0, IN = 1, OUT = 2, GONE = 3;
        final UUID id;
        final BlockPos chair;
        final float yaw;
        int state = NODDING, nod, rest, tend, tends, hands, asked = -1000;
        /** Whether they have been on their feet since they came; and whether it has been reckoned what they have earned. */
        boolean up, settled;
        /** For how many ticks they have been there; for how many of this hour; and how many hours they have been paid for. */
        int stood, now, paid;

        Watcher(UUID id, BlockPos chair, float yaw) {
            this.id = id;
            this.chair = chair;
            this.yaw = yaw;
        }
    }

    /** Where some of them come up over the rim, or out of the dark. */
    record Gate(int spot, Vec3d at) {
    }

    final Ward ward;
    final Island island;
    final ServerWorld world;
    final List<Watcher> watchers = new ArrayList<>();
    /** Everybody who has ever sat down to this watch, as they were when they last did: how much of it they have stood is not forgotten when they get up. */
    private final Map<UUID, Watcher> been = new java.util.HashMap<>();
    final Map<UUID, MobEntity> foes = new LinkedHashMap<>();
    private final Map<Field.Gait, Field> fields = new EnumMap<>(Field.Gait.class);
    private byte[] ground;
    private int[] goals;
    private Hearing hearing;
    private CompletableFuture<Void> work;
    int phase = LOOKS;
    /** The night itself has been stood to its end: that nobody can take away any more. */
    boolean won;
    /** Which time it is that whoever sleeps has five minutes more; 0 as long as it is still the night itself. */
    int more;
    /** How many ticks there are left to say yes to it; and at which tick those five minutes begin. */
    private int asks, from5;
    private List<Hours.Band> bands = List.of();
    /** How often they have had five minutes more by now, from one end to the other; how often they had one eye open already, and whether they have now; and who has sat here at any time. */
    private int held, eyes;
    private boolean opens;
    private final java.util.Set<String> kept = new java.util.LinkedHashSet<>();
    private final java.util.Set<UUID> watched = new java.util.HashSet<>();
    /** For how many ticks each of them has been there since they had five minutes more for the last time. */
    private final Map<UUID, Integer> lately = new java.util.HashMap<>();
    /** What each of them has got together in those minutes, and has in truth only when they are over and nobody has woken. */
    private final Map<UUID, List<ItemStack>> heaped = new java.util.HashMap<>();
    /** How long it has been going on, in ticks; and how long nobody has been there. */
    int ticks;
    private int alone, ending;
    boolean well;
    List<Gate> gates = new ArrayList<>();
    private int gatesFor = -1;
    /** The beat all drops fall to: when the last one was, and when the next is. */
    int beat, beatLast;

    /** He who comes at the end of a whole night. */
    com.windykindy49.dreamrift.quiet.entity.CockerelEntity cock;

    /** Whoever sits on the one who sleeps, and when they last did. */
    private MobEntity sitter;
    private int sat;

    /** How many hours this night has; and at which tick the first of them begins. */
    final int hours, ten;
    /** What each of those who have been here had in their pockets when they were torn out of it, or got up: that and nothing else they have when they come again. */
    private final Map<UUID, NbtList> pockets = new java.util.HashMap<>();
    /** What could be set down here when it was last said. */
    private byte said = -1;
    private final long begun = Util.getMeasuringTimeMs();

    private Duty(Ward ward, Island island, ServerWorld world) {
        this.ward = ward;
        this.island = island;
        this.world = world;
        this.hours = Hours.count(ward.night());
        this.ten = (ward.cradle() ? EVENING_CRADLE : EVENING) + (Hours.STROKES[0] - 1) * STROKE;
        ward.duty = this;
    }

    // ------------------------------------------------------------------------------------------------ which

    static List<Duty> all() {
        return new ArrayList<>(ALL.values());
    }

    /** The watch somebody keeps, or is about to; null if none. */
    static Duty of(UUID player) {
        for (Duty d : ALL.values()) {
            if (d.watcher(player) != null) {
                return d;
            }
        }
        return null;
    }

    /** Whether a watch over this one, or this thing, goes on, or is about to. */
    static boolean kept(UUID ward) {
        Duty d = ALL.get(ward);
        return d != null && d.phase < ENDS;
    }

    /** Whether somebody watches over this one just now. */
    static boolean over(UUID who) {
        Duty d = ALL.get(who);
        return d != null && d.phase == RUNS && !d.inside().isEmpty();
    }

    /** Whom somebody by this chair watches over already, of those who have only themselves to watch over; null if nobody does. */
    static Ward own(ServerWorld world, BlockPos chair) {
        for (Duty d : ALL.values()) {
            if (d.ward.endless() && d.phase < ENDS && d.ward.from == world.getRegistryKey() && d.ward.home.getSquaredDistance(chair) <= (Ward.BY + 1.2) * (Ward.BY + 1.2) + 1.0) {
                return d.ward;
            }
        }
        return null;
    }

    /** Whether somebody watches over this one, or is about to. */
    public static boolean sleeps(Entity e) {
        return ALL.containsKey(e.getUuid());
    }

    /** The watch that is kept at this place of the quiet world. */
    public static Duty at(net.minecraft.world.World world, double x) {
        if (QuietWorld.is(world) && !world.isClient()) {
            int place = QuietWorld.placeAt(x);
            for (Duty d : ALL.values()) {
                if (d.island.place == place) {
                    return d;
                }
            }
        }
        return null;
    }

    public static Duty of(Entity e) {
        return at(e.getWorld(), e.getX());
    }

    Watcher watcher(UUID id) {
        for (Watcher w : this.watchers) {
            if (w.id.equals(id) && w.state != Watcher.GONE) {
                return w;
            }
        }
        return null;
    }

    private ServerPlayerEntity player(Watcher w) {
        return this.world.getServer().getPlayerManager().getPlayer(w.id);
    }

    /** Whoever keeps this watch: those who are there, and those who have been struck down a moment ago and nod on their chairs till they are back. */
    List<ServerPlayerEntity> keepers() {
        List<ServerPlayerEntity> out = new ArrayList<>();
        for (Watcher w : this.watchers) {
            ServerPlayerEntity p = w.state == Watcher.GONE ? null : this.player(w);
            if (p != null) {
                out.add(p);
            }
        }
        return out;
    }

    /** Whoever watches at this moment. */
    public List<ServerPlayerEntity> inside() {
        List<ServerPlayerEntity> out = new ArrayList<>();
        for (Watcher w : this.watchers) {
            ServerPlayerEntity p = w.state == Watcher.IN ? this.player(w) : null;
            if (p != null && p.getWorld() == this.world) {
                out.add(p);
            }
        }
        return out;
    }

    private Field back;

    /** The ways out, to where they come up: for whoever has got hold of something and wants to be gone with it. */
    Field back() {
        if (this.back == null) {
            this.back = new Field(this.ground, this.outs(), Field.Gait.FOOT);
        }
        return this.back;
    }

    private int[] outs() {
        Field foot = this.field(Field.Gait.FOOT);
        return this.gates.isEmpty() ? new int[]{Math.max(0, foot.last())} : this.gates.stream().mapToInt(Gate::spot).toArray();
    }

    Field field(Field.Gait gait) {
        return this.fields.computeIfAbsent(gait, g -> new Field(this.ground, this.goals, g));
    }

    boolean running() {
        return this.phase == RUNS;
    }

    ServerWorld from() {
        return this.world.getServer().getWorld(this.ward.from);
    }

    /** For checks: a watch over this one that nobody keeps. */
    static Duty probe(ServerWorld from, Ward ward) {
        ServerWorld into = QuietWorld.world(from.getServer());
        Duty d = new Duty(ward, new Island(from, ward.home, QuietWorld.place(), p -> false, p -> true), into);
        ALL.put(ward.id, d);
        return d;
    }

    // ------------------------------------------------------------------------------------------------ on the chair

    static boolean night(ServerWorld world) {
        long tod = world.getTimeOfDay() % 24000L;
        return world.getDimension().bedWorks() && world.getDimension().hasSkyLight() && tod >= 12600L && tod < 23200L;
    }

    /** Whether it is time to be in bed there. */
    public static boolean dark(ServerWorld world) {
        return night(world);
    }

    /** Whether whoever stands guard can be set down and taken up at that place of the quiet world just now. */
    public static boolean sets(ServerWorld world, double x) {
        Duty d = at(world, x);
        return d != null && d.time() != Firm.NOTHING;
    }

    /** Somebody sits on the chair of a watch. Asked every tick for as long as they do. */
    public static void seated(ServerPlayerEntity player, SeatEntity seat) {
        if (Quiet.ON == 0 || seat.spent || player.isSpectator() || !player.isAlive() || SleepManager.isAsleep(player) || !(player.getWorld() instanceof ServerWorld world) || QuietWorld.is(world)) {
            return;
        }
        Duty duty = of(player.getUuid());
        Watcher w = duty == null ? null : duty.watcher(player.getUuid());
        if (w != null && !w.chair.equals(seat.chair())) {
            duty.stands(player, w);
            w = null;
        }
        if (w == null) {
            ServerWorld into = QuietWorld.world(player.getServer());
            // (whoever has never slept by a headboard does not nod off here either, not even beside a friend)
            if (seat.age % 10 != 5 || into == null || !night(world) || SleepManager.rank(player) == Dreamer.RANK_NONE) {
                return;
            }
            Ward ward = Ward.by(world, seat.chair(), player);
            if (ward == null) {
                return;
            }
            duty = ALL.get(ward.id);
            if (duty != null && duty.ward.endless() != ward.endless()) {
                // (others still sit where this one watched over themselves; they have lain down since, in another bed, and have only one night)
                return;
            }
            if (duty == null) {
                if (Tonight.had(world, ward.id)) {
                    // whoever has been watched over once tonight, for better or worse, has had their night
                    seat.spent = true;
                    ward.enough(world, player);
                    return;
                }
                // whoever has set the chair there says whom one may watch over from it
                if (!Quiet.open(player.getServer(), seat.owner(), ward.stage()) && !Quiet.open(player.getServer(), player.getUuid(), ward.stage())) {
                    seat.spent = true;
                    ward.declines(world, player);
                    return;
                }
                boolean alone = player.getServer().isSingleplayer();
                Island island = new Island(world, ward.home, QuietWorld.place(), p -> Compat.guarded(world, p, player), p -> alone || machine(world, p) && !Compat.guarded(world, p, player));
                duty = new Duty(ward, island, into);
                ALL.put(ward.id, duty);
                ward.begins(world);
            }
            if (duty.phase >= ENDS || duty.watchers.stream().filter(o -> o.state != Watcher.GONE).count() >= MOST) {
                return;
            }
            w = new Watcher(player.getUuid(), seat.chair(), seat.getYaw());
            Watcher was = duty.been.put(w.id, w);
            if (was != null) {
                // (whoever has got up, or was woken, and comes back to it goes on from there)
                w.stood = was.stood;
                w.now = was.now;
                w.paid = was.paid;
            }
            duty.watchers.removeIf(o -> o.id.equals(player.getUuid()));
            duty.watchers.add(w);
        }
        duty.nods(player, w, seat);
    }

    /** What only works, and is no store of anybody's: that may come along with what is in it. */
    private static boolean machine(ServerWorld world, BlockPos p) {
        net.minecraft.block.Block b = world.getBlockState(p).getBlock();
        return b instanceof net.minecraft.block.DispenserBlock || b instanceof net.minecraft.block.HopperBlock || b instanceof net.minecraft.block.AbstractFurnaceBlock || b instanceof net.minecraft.block.CampfireBlock;
    }

    private void nods(ServerPlayerEntity player, Watcher w, SeatEntity seat) {
        if (w.state == Watcher.OUT) {
            if (--w.rest > 0) {
                return;
            }
            w.state = Watcher.NODDING;
            w.nod = 0;
        }
        if (w.state != Watcher.NODDING) {
            return;
        }
        if (w.nod == 0) {
            Passage.DROWSY.send(player, null, NODS);
            player.getServerWorld().playSound(null, player.getBlockPos(), QuietThings.NODS_OFF, SoundCategory.PLAYERS, 0.6F, 0.95F + player.getRandom().nextFloat() * 0.1F);
        }
        w.nod++;
        if (w.nod < NODS) {
            return;
        }
        if (this.phase == READY || this.phase == RUNS) {
            this.enter(player, w, seat);
        } else if (w.nod == NODS) {
            // (the lids stay shut till it is there)
            Passage.DROWSY.send(player, null, -1);
        } else if (w.nod > NODS + 280 && Util.getMeasuringTimeMs() - this.begun > 25000L) {
            // (it is made beside the game, by the clock on the wall and not by the game's own: where the game is in a hurry one waits all the same)
            Passage.DROWSY.send(player, null, 0);
            w.state = Watcher.GONE;
            seat.spent = true;
        }
    }

    /** Somebody has got up from the chair before they had nodded off. */
    public static void stands(ServerPlayerEntity player) {
        Duty duty = of(player.getUuid());
        Watcher w = duty == null ? null : duty.watcher(player.getUuid());
        if (w != null && w.state != Watcher.IN) {
            duty.stands(player, w);
        }
    }

    private void stands(ServerPlayerEntity player, Watcher w) {
        if (w.state == Watcher.NODDING && w.nod > 0) {
            Passage.DROWSY.send(player, null, 0);
        }
        w.state = Watcher.GONE;
    }

    // ------------------------------------------------------------------------------------------------ in, and out again

    private void enter(ServerPlayerEntity player, Watcher w, SeatEntity seat) {
        // whatever is half done with the hands is put back into the pockets first
        player.closeHandledScreen();
        Vec3d on = Vec3d.ofBottomCenter(w.chair).add(0.0, 0.5, 0.0);
        w.state = Watcher.IN;
        w.tend = w.tends = 0;
        w.up = false;
        float yaw = player.getYaw(), pitch = player.getPitch();
        NbtCompound stash = Stash.take(player);
        if (!SleepManager.nod(player, on, w.yaw, HOST)) {
            w.state = Watcher.GONE;
            Passage.DROWSY.send(player, null, 0);
            return;
        }
        Quiet.data(DreamerState.of(player)).put("stash", stash);
        DreamerState.of(player.getServer()).markDirty();
        NbtList had = this.pockets.get(player.getUuid());
        if (had == null) {
            Pockets.fill(player);
        } else {
            Pockets.back(player, had);
        }
        BlockPos chair = this.island.dreamt(w.chair);
        Vec3d to = SeatEntity.place(chair);
        Passage.ASLEEP.send(player, null, 0);
        SleepManager.move(player, this.world, to.x, to.y, to.z, yaw, pitch);
        player.fallDistance = 0.0F;
        player.setVelocity(Vec3d.ZERO);
        player.setHealth(player.getMaxHealth());
        player.getHungerManager().setFoodLevel(20);
        player.extinguish();
        SeatEntity here = SeatEntity.at(this.world, chair, w.yaw);
        here.spent = true;
        player.startRiding(here, true);
        if (this.phase == READY) {
            this.phase = RUNS;
            this.ticks = 0;
            Tonight.has(this.from(), this.ward.id);
        }
        this.alone = 0;
        this.kept.add(player.getGameProfile().getName());
        this.watched.add(player.getUuid());
        QuietNet.clock(player, this);
        if (!this.gates.isEmpty() && (this.gatesFor > this.hour() || this.ticks - this.start(this.hour()) < (HOUR + LULL) / 2)) {
            // (whoever comes in the middle of an hour, or back into it, is to see as well where the dark is)
            QuietNet.gates(player, this);
        }
        this.world.playSound(null, BlockPos.ofFloored(to), com.windykindy49.dreamrift.registry.ModSounds.FALL_ASLEEP, SoundCategory.PLAYERS, 0.5F, 1.0F);
        Quiet.first(player, this);
    }

    /** Somebody leaves the island, as we have it: they wake on their chair, and nod off again if {@code again}. */
    private void out(Watcher w, SleepManager.Wake reason, boolean again) {
        ServerPlayerEntity p = this.player(w);
        if (p == null || !SleepManager.isAsleep(p)) {
            w.state = Watcher.GONE;
            return;
        }
        // (off the chair they sit on there while they still count as being there: whoever gets up from one at any other time gives up the watch, see stands)
        p.stopRiding();
        w.state = again ? Watcher.OUT : Watcher.GONE;
        w.rest = AGAIN;
        SleepManager.wake(p, reason, 0.0F, null);
        SeatEntity.back(p, w.chair, w.yaw, !again);
    }

    /** Somebody has been struck down here, or has fallen off: they start up on their chair. */
    void torn(ServerPlayerEntity player) {
        Watcher w = this.watcher(player.getUuid());
        if (w != null && w.state == Watcher.IN) {
            this.out(w, SleepManager.Wake.WOKEN, this.phase == RUNS);
        } else {
            Quiet.away(player);
        }
    }

    /** Somebody wants to get up. If nobody else is there they are told once what comes of it. */
    void rises(ServerPlayerEntity player) {
        Watcher w = this.watcher(player.getUuid());
        if (w == null || w.state != Watcher.IN || this.phase != RUNS) {
            return;
        }
        if (this.inside().size() == 1 && this.ticks - w.asked > 80) {
            w.asked = this.ticks;
            player.sendMessage(Text.translatable("message.dreamrift.quiet.leaves"), true);
            return;
        }
        this.earns(w, player);
        this.out(w, SleepManager.Wake.RISEN, false);
    }

    /** Somebody wakes, by whatever it is, when the night is over already, and before they have been sent home: what they have earned they have. */
    static void earned(ServerPlayerEntity player) {
        Duty duty = of(player.getUuid());
        Watcher w = duty == null ? null : duty.watcher(player.getUuid());
        if (w != null && w.state == Watcher.IN) {
            duty.earns(w, player);
        }
    }

    /** Once the night has been stood: what it has brought them; and what has been heaped up since, if nobody could wake of it just now. */
    private void earns(Watcher w, ServerPlayerEntity player) {
        if (!this.won) {
            return;
        }
        if (!w.settled) {
            this.settles(w, player);
        }
        List<ItemStack> own = player != null && (this.phase == RUNS ? this.between() : this.well) ? this.heaped.remove(w.id) : null;
        if (own != null) {
            own.forEach(s -> Quiet.owes(player, s));
        }
    }

    /** Whoever is about to wake has this in their pockets here, and not a thing more or less when they come again. */
    static void pockets(ServerPlayerEntity player) {
        Duty duty = of(player);
        if (duty != null && duty.phase != OVER) {
            duty.pockets.put(player.getUuid(), player.getInventory().writeNbt(new NbtList()));
        }
    }

    /** The first thing in every waking: whoever was here gets back all that is theirs. */
    static void woken(ServerPlayerEntity player) {
        Duty duty = of(player.getUuid());
        Watcher w = duty == null ? null : duty.watcher(player.getUuid());
        if (w != null && w.state == Watcher.IN) {
            // (by a blow to the body, by a bell, or because they leave the game: they do not come back by themselves)
            w.state = Watcher.GONE;
        }
    }

    // ------------------------------------------------------------------------------------------------ as time goes by

    static void tick(MinecraftServer server) {
        if (ALL.isEmpty()) {
            return;
        }
        long t = System.nanoTime();
        for (Duty d : all()) {
            long began = System.nanoTime();
            int was = d.phase;
            try {
                d.tick();
                took(was + (d.phase == was ? "" : ">" + d.phase), began);
            } catch (RuntimeException e) {
                // whatever goes wrong in a dream, whoever is in it wakes with all that is theirs
                Dreamrift.LOG.error("A watch came apart by itself", e);
                try {
                    d.over();
                } catch (RuntimeException more) {
                    Dreamrift.LOG.error("And could not be put away", more);
                    ALL.remove(d.ward.id);
                }
            }
        }
        t = (System.nanoTime() - t) / 1000L;
        spent += t;
        longest = Math.max(longest, t);
        counted++;
    }

    private void tick() {
        ServerWorld from = this.from();
        this.watchers.removeIf(w -> w.state == Watcher.GONE);
        if (from == null || Quiet.ON == 0 || this.phase < RUNS && this.watchers.isEmpty() && !probes) {
            this.over();
            return;
        }
        if (this.phase < READY && this.world.getServer().getTicks() % 20 == 0) {
            // (whoever has been sung to sleep for this is not to wake before it is all there: on a slow server that takes its time)
            this.holds(from);
        }
        switch (this.phase) {
            case LOOKS -> {
                if (this.island.look(from)) {
                    this.ward.prepare(this.island, from);
                    this.work = CompletableFuture.runAsync(this.island::cut, Util.getMainWorkerExecutor());
                    this.phase = CUTS;
                }
            }
            case CUTS -> {
                if (waits || this.work.isDone()) {
                    this.work.join();
                    this.work = null;
                    this.island.lay(this.world);
                    this.phase = LAYS;
                }
            }
            case LAYS -> {
                this.world.resetIdleTimeout();
                if (this.island.lies(this.world)) {
                    this.ready();
                }
            }
            case READY -> {
                this.world.resetIdleTimeout();
                this.fields.values().forEach(f -> f.tick(waits));
                if (this.world.getServer().getTicks() % 20 == 0) {
                    this.holds(from);
                }
            }
            case RUNS -> this.live(from);
            case ENDS -> this.fades(from);
            default -> {
            }
        }
    }

    private void ready() {
        long t = System.nanoTime();
        this.ground = this.island.ground;
        this.goals = this.beside();
        t = took("ready: ways", t);
        this.field(Field.Gait.FOOT);
        this.hearing = new Hearing(this, this.island.here);
        this.hearing.begin(this.world);
        t = took("ready: ears", t);
        this.ward.enter(this.world);
        t = took("ready: whoever sleeps", t);
        this.island.furnish(this.world);
        t = took("ready: what hangs", t);
        this.phase = READY;
        this.fields.values().forEach(f -> f.tick(waits));
        this.holds(this.from());
        took("ready: the rest", t);
    }

    /** Sees to it that they are left to sleep in the waking world. False if they have been woken there. */
    private boolean holds(ServerWorld from) {
        if (!this.ward.still(from)) {
            return false;
        }
        this.ward.keep(from);
        return true;
    }

    private void live(ServerWorld from) {
        if (this.ward.up()) {
            this.hides(from);
            return;
        }
        this.ticks++;
        this.world.resetIdleTimeout();
        this.fields.values().forEach(f -> f.tick(waits));
        if (this.back != null) {
            this.back.tick(waits);
        }
        this.foes.values().removeIf(e -> e.isRemoved() || !e.isAlive());
        for (Watcher w : this.watchers) {
            ServerPlayerEntity p = w.state == Watcher.IN ? this.player(w) : null;
            if (p == null) {
                continue;
            }
            w.stood++;
            w.now++;
            if (this.more > 0) {
                this.lately.merge(w.id, 1, Integer::sum);
            }
            w.up |= !p.hasVehicle();
            if (p.getY() < this.island.here.getY() - Island.DOWN - 6) {
                this.out(w, SleepManager.Wake.WOKEN, true);
                continue;
            }
            w.hands = Math.max(0, w.hands - 1);
            if (w.tend > 0) {
                w.tend--;
                w.tends++;
                this.ward.tended(p, w.tends);
            } else {
                w.tends = 0;
            }
            if (this.ticks % 100 == 0) {
                p.getHungerManager().setFoodLevel(20);
                QuietNet.clock(p, this);
            }
            if (this.ticks % 40 == 0) {
                SleepManager.nodding(p);
            }
        }
        if (this.ticks % 20 == 0 && !this.holds(from)) {
            // (whoever gets up by themselves in the middle of the minutes they have asked for has not slept through them)
            this.end(this.ward.slept() && (!this.won || this.between()));
            return;
        }
        if (this.ticks % 20 == 0 && this.ticks > this.ten) {
            this.soothes(Stripes.soothes(this));
        }
        this.least = Math.min(this.least, this.ward.left());
        if (this.opens ? this.ward.left() > 0.30F : this.ward.left() < 0.16F) {
            // (all but awake, and off again)
            this.opens = !this.opens;
            this.eyes += this.opens ? 1 : 0;
        }
        if (this.ticks < this.bell() - 21 && this.ticks % 5 == 0 && this.seated()) {
            // everybody has sat down again: they are ready, and it is ten
            this.ticks = this.bell() - 21;
            this.said = -1;
        }
        if (this.ticks > this.ten && this.ticks < this.start(this.hours) + 1 && (this.ticks - this.ten) % (HOUR + LULL) == 0) {
            this.pays();
        }
        byte may = this.time();
        if (may != this.said) {
            this.said = may;
            this.inside().forEach(p -> QuietNet.clock(p, this));
        }
        long t = System.nanoTime();
        if (!probes) {
            this.clock();
        } else {
            this.beats(0, HOUR / 2);
        }
        t = took("4: the clock", t);
        this.ward.tick();
        took("4: whoever sleeps", t);
        this.alone = this.inside().isEmpty() && !probes ? this.alone + 1 : 0;
        if (this.alone > ALONE || this.watchers.isEmpty() && !probes && this.alone > 100 || this.ward.left() <= 0.0F) {
            this.end(false);
        } else if (this.won) {
            this.goesOn();
        } else if (this.ticks >= this.start(this.hours) && !probes) {
            if (!this.ward.crows()) {
                this.dawns();
            } else if (this.cock == null) {
                Daybreak.comes(this);
            } else if (this.cock.isRemoved()) {
                // (somebody has sent him away)
                this.end(true);
            }
        }
    }

    /** Whoever was watched over has got up. Till they lie down again it does not get any later, nobody comes, and there is nothing to be done but to be quieter than they hear. */
    private void hides(ServerWorld from) {
        this.world.resetIdleTimeout();
        this.hid++;
        for (Watcher w : this.watchers) {
            ServerPlayerEntity p = w.state == Watcher.IN ? this.player(w) : null;
            if (p == null) {
                continue;
            }
            w.tend = w.tends = w.hands = 0;
            if (p.getY() < this.island.here.getY() - Island.DOWN - 6) {
                this.out(w, SleepManager.Wake.WOKEN, true);
                continue;
            }
            if (this.hid % 40 == 0) {
                SleepManager.nodding(p);
            }
        }
        if (this.hid % 20 == 0 && !this.holds(from)) {
            this.end(this.ward.slept());
            return;
        }
        this.least = 0.0F;
        this.ward.tick();
        if (this.inside().isEmpty() && !probes) {
            // (he has found them all)
            this.end(false);
        } else if (!this.ward.up()) {
            this.tells();
        }
    }

    /** All who have come are gone at one stroke, as when somebody claps their hands; and the clock stands. */
    void hushes() {
        this.clears();
        // (what has been heaped up in the minutes they have asked for is gone with their sleep)
        this.heaped.clear();
        this.tells();
    }

    private void clears() {
        for (MobEntity e : new ArrayList<>(this.foes.values())) {
            QuietThings.melt(this.world, e);
            e.discard();
        }
        this.foes.clear();
    }

    /** Everybody who is here hears how late it is, and what can be set down now. */
    private void tells() {
        this.said = this.time();
        this.inside().forEach(p -> QuietNet.clock(p, this));
    }

    private int hid;

    /** How light their sleep has been at its lightest. */
    private float least = 1.0F;

    /** An hour is over: whoever has watched through it is paid for it, though they may have fallen off the rim just now. */
    private void pays() {
        for (Watcher w : this.watchers) {
            ServerPlayerEntity p = w.state == Watcher.GONE ? null : this.player(w);
            if (p != null && w.now >= (HOUR + LULL) * Payday.PAID) {
                w.paid++;
                Quiet.owes(p, new ItemStack(QuietGear.HOUR));
                QuietLearn.hour(p);
            }
        }
        this.been.values().forEach(w -> w.now = 0);
    }

    /** The sun is up. Whoever has slept so well does not want to hear of it. */
    public void dawns() {
        if (this.phase == RUNS && this.ward.endless()) {
            // (there is no end to it: it has struck six, and then it strikes seven)
            if (this.won) {
                this.heap();
            } else {
                this.won = true;
                this.goesOnFor();
            }
            return;
        }
        if (this.phase != RUNS || this.won) {
            return;
        }
        if (FIVE == 0 || !this.ward.dozes() || this.inside().isEmpty()) {
            this.end(true);
            return;
        }
        this.won = true;
        this.ask();
    }

    // ------------------------------------------------------------------------------------------------ five minutes more

    /** Whether they have been asked for just now, and not yet answered. */
    boolean asksNow() {
        return this.phase == RUNS && this.asks > 0;
    }

    /** Whether nobody comes just now, between six and the next five minutes: whoever goes then, or gets up, takes along what has been heaped up. */
    private boolean between() {
        return this.asks > 0 || this.ticks < this.from5;
    }

    /** By how much sharper the ears of whoever sleeps are just now. */
    float sharper() {
        return this.more == 0 ? 1.0F : (float)(1.0 + SHARPER + AND_SHARPER * (this.more - 1));
    }

    /** They mumble it into the pillow. Whoever sits down on their chair has said yes; whoever waits has said no. */
    private void ask() {
        this.asks = ASKS;
        this.said = -1;
        this.ward.shown.stir();
        this.ward.mumbles(this.more);
        for (Watcher w : this.watchers) {
            ServerPlayerEntity p = w.state == Watcher.IN ? this.player(w) : null;
            if (p != null) {
                w.up = !p.hasVehicle();
                QuietNet.clock(p, this);
                QuietLearn.five(p);
            }
        }
    }

    /** What goes on when it is six, and it is not over: five minutes to six, and again five minutes to six. */
    private void goesOn() {
        for (Watcher w : this.watchers) {
            if (w.state == Watcher.IN && !w.settled) {
                // (what they have earned with the night itself they have, whatever comes now)
                this.settles(w, this.player(w));
                return;
            }
        }
        if (this.asks > 0) {
            boolean yes = false;
            for (Watcher w : this.watchers) {
                ServerPlayerEntity p = w.state == Watcher.IN ? this.player(w) : null;
                yes |= p != null && w.up && p.getVehicle() instanceof SeatEntity;
                if (this.asks % 24 == 0 && w.state == Watcher.IN) {
                    Vec3d at = SeatEntity.place(this.island.dreamt(w.chair));
                    this.world.spawnParticles(QuietThings.MOON, at.x, at.y + 0.3, at.z, 3, 0.22, 0.12, 0.22, 0.008);
                }
            }
            if (yes) {
                this.goesOnFor();
            } else if (--this.asks == 0) {
                this.end(true);
            }
            return;
        }
        int into = this.ticks - this.from5;
        if (into == -Math.min(120, QUIETER - 1)) {
            this.gatesFor = -1;
            this.choose(this.hours + this.more);
        }
        if (into < 0) {
            return;
        }
        if (into == 0 && this.ward.endless()) {
            this.strike(0, 1, 1);
        }
        if (this.ward.endless() && this.more % this.hours == 0) {
            // (and every eighth hour somebody else does so, from the roof)
            if (this.cock == null) {
                Daybreak.comes(this);
            } else if (this.cock.isRemoved()) {
                this.heap();
            }
            return;
        }
        if (into >= HOUR) {
            this.heap();
            return;
        }
        this.beats(this.hours, into);
        this.mist(into);
        this.sends(this.bands, into);
    }

    /** The clock goes back to five minutes to six, and they pull the blanket over their head. */
    private void goesOnFor() {
        this.asks = 0;
        this.more++;
        this.lately.clear();
        this.from5 = this.ticks + QUIETER;
        this.said = -1;
        this.bands = Hours.more(this.more, this.world.random);
        if (this.cock != null) {
            // (he has done what he came for, and it grows dark again behind him)
            QuietThings.melt(this.world, this.cock);
            this.cock.discard();
            this.cock = null;
        }
        this.ward.dozesOff(this.more);
        for (ServerPlayerEntity p : this.inside()) {
            if (!this.ward.endless()) {
                this.fromSky(p, QuietThings.TICKS_BACK, 1.0F, 1.0F);
            }
            QuietNet.clock(p, this);
        }
    }

    /** How many full hours they have slept while somebody watched. */
    int lasted() {
        return !this.won || this.ward.slept() ? MathHelper.clamp(this.hour(), 0, this.hours) : this.ward.endless() ? this.hours + this.held : this.hours;
    }

    /** Those who have been there for most of these five minutes, though they may have been struck down a moment ago: whoever only looks in when they are all but over has had no hand in it. */
    List<ServerPlayerEntity> stayed() {
        List<ServerPlayerEntity> out = new ArrayList<>();
        double most = (this.ticks - this.from5 + QUIETER) * Payday.PAID;
        for (Watcher w : this.watchers) {
            ServerPlayerEntity p = w.state == Watcher.GONE ? null : this.player(w);
            if (p != null && this.lately.getOrDefault(w.id, 0) >= most) {
                out.add(p);
            }
        }
        return out;
    }

    /** Another five minutes are over, and nobody has woken: the heap by the bed grows. */
    private void heap() {
        this.held = this.more;
        if (this.ward.endless()) {
            for (ServerPlayerEntity p : this.stayed()) {
                Quiet.owes(p, new ItemStack(QuietGear.HOUR, 1 + this.more / 4));
                QuietLearn.alone(p, this.hours + this.more);
            }
            this.goesOnFor();
            return;
        }
        List<ItemStack> all = Payday.more(this.more, this.ward);
        Vec3d at = this.head();
        for (ServerPlayerEntity p : this.stayed()) {
            List<ItemStack> own = this.heaped.computeIfAbsent(p.getUuid(), id -> new ArrayList<>());
            all.forEach(s -> own.add(s.copy()));
            QuietLearn.held(p, this.more);
        }
        this.world.spawnParticles(new net.minecraft.particle.ItemStackParticleEffect(net.minecraft.particle.ParticleTypes.ITEM, new ItemStack(QuietGear.HOUR)), at.x, at.y + 0.5, at.z, 6 + this.more * 3, 0.25, 0.1, 0.25, 0.12);
        this.world.playSound(null, at.x, at.y, at.z, QuietThings.COINS, SoundCategory.PLAYERS, 1.0F, 0.85F + 0.05F * Math.min(6, this.more));
        this.clears();
        this.ask();
    }

    // ------------------------------------------------------------------------------------------------ by the clock

    /** At which tick the hour begins that is so many after ten. */
    int start(int hour) {
        return this.ten + hour * (HOUR + LULL);
    }

    /** At which tick the clock begins to strike ten: from then on nothing on the island gives way any more. */
    int bell() {
        return this.ten - (Hours.STROKES[0] - 1) * STROKE;
    }

    /** What can be set down here at this moment, and taken up: see {@link Firm}. */
    byte time() {
        if (this.ward.up()) {
            return Firm.NOTHING;
        }
        if (this.phase == RUNS && this.more > 0) {
            return this.asks == 0 && this.ticks < this.from5 ? Firm.GUARDS : Firm.NOTHING;
        }
        if (this.phase != RUNS || this.cock != null) {
            return Firm.NOTHING;
        }
        if (this.ticks < this.bell()) {
            return Firm.ALL;
        }
        int hour = this.hour();
        return hour >= 0 && hour < this.hours && this.ticks - this.start(hour) >= HOUR ? Firm.GUARDS : Firm.NOTHING;
    }

    /** Whether everybody who is here has got up once and sat down again. */
    private boolean seated() {
        boolean any = false;
        for (Watcher w : this.watchers) {
            ServerPlayerEntity p = w.state == Watcher.IN ? this.player(w) : null;
            if (p != null) {
                if (!w.up || !(p.getVehicle() instanceof SeatEntity)) {
                    return false;
                }
                any = true;
            }
        }
        return any;
    }

    /** What the clock says, in minutes after ten in the evening; less than nothing before that. */
    float minutes() {
        if (this.more > 0 && this.ward.endless()) {
            return 60.0F * (this.hours + this.more - 1) + 60.0F * MathHelper.clamp((this.ticks - this.from5 + QUIETER) / (float)(HOUR + QUIETER), 0.0F, 1.0F);
        }
        if (this.phase == RUNS && this.more > 0 && this.asks == 0) {
            return 60.0F * this.hours - 5.0F + 5.0F * MathHelper.clamp((this.ticks - this.from5) / (float)HOUR, 0.0F, 1.0F);
        }
        if (this.phase > RUNS) {
            return this.well ? 60.0F * this.hours : this.minutesAt(this.ticks);
        }
        return this.minutesAt(this.ticks);
    }

    private float minutesAt(int t) {
        return Math.min(60.0F * this.hours, 60.0F * (t - this.ten) / (HOUR + LULL));
    }

    /** How much later it gets in a tick. */
    float pace() {
        return this.phase != RUNS || this.ward.up() ? 0.0F : this.more == 0 ? 60.0F / (HOUR + LULL) : this.ward.endless() ? 60.0F / (HOUR + QUIETER) : this.asks == 0 && this.ticks >= this.from5 ? 5.0F / HOUR : 0.0F;
    }

    /** Whether so many minutes past some hour have just gone. */
    boolean strikes(int minute) {
        if (this.ticks <= this.ten) {
            return false;
        }
        int a = MathHelper.floor(this.minutesAt(this.ticks - 1)), b = MathHelper.floor(this.minutesAt(this.ticks));
        return a != b && b % 60 == minute;
    }

    /** Which hour it is, from 0 for ten in the evening; -1 before that. */
    int hour() {
        return this.ticks < this.ten ? -1 : Math.min(this.hours, (this.ticks - this.ten) / (HOUR + LULL));
    }

    private void clock() {
        int next = this.ticks <= this.ten ? 0 : (this.ticks - this.ten + HOUR + LULL - 1) / (HOUR + LULL);
        if (next <= this.hours) {
            int left = this.start(next) - this.ticks, n = Hours.STROKES[next];
            if (left % STROKE == 0 && left / STROKE < n) {
                this.strike(next, n - left / STROKE, n);
            }
            if (next < this.hours && left == Math.max(120, (n - 1) * STROKE + 20) && this.gatesFor != next) {
                this.choose(next);
            }
        }
        int hour = this.hour();
        if (hour < 0 || hour >= this.hours || this.won) {
            return;
        }
        if (this.gatesFor < hour) {
            this.choose(hour);
        }
        int into = this.ticks - this.start(hour);
        this.beats(hour, into);
        this.mist(into);
        this.sends(Hours.of(this.ward.night(), hour), into);
    }

    /** Those of an hour whose time it is set out. */
    private void sends(List<Hours.Band> hour, int into) {
        int watchers = Math.max(1, this.watchers.size());
        double more = 1.0 + COMPANY * (watchers - 1);
        int b = 0;
        for (Hours.Band band : hour) {
            b++;
            int since = into - band.first();
            if (since < 0 || band.every() == 0 && since != 0 || band.every() > 0 && (since % band.every() != 0 || since / band.every() >= band.times())) {
                continue;
            }
            int time = band.every() == 0 ? 0 : since / band.every();
            int many = (int)Math.floor(band.group() * more + this.world.random.nextDouble());
            for (int n = 0; n < Math.max(1, many); n++) {
                Gate gate = this.gates.isEmpty() ? null : this.gates.get((band.scattered() ? this.world.random.nextInt(this.gates.size()) : (time + b) % this.gates.size()));
                this.send(band.who(), gate, n);
            }
        }
    }

    /** All that drips falls to one beat, and the beat grows quicker through the hour. */
    private void beats(int hour, int into) {
        if (this.beat <= this.ticks) {
            float u = MathHelper.clamp(into / (float)HOUR, 0.0F, 1.0F);
            this.beatLast = this.beat;
            this.beat = this.ticks + Math.round(MathHelper.lerp(u, 34.0F, 17.0F));
        }
    }

    private void strike(int hour, int stroke, int of) {
        for (ServerPlayerEntity p : this.inside()) {
            this.fromSky(p, QuietThings.STROKE, 1.0F, 1.0F);
            QuietNet.stroke(p, stroke, of);
        }
        this.ward.shown.stroke();
    }

    /** Something is heard from where the clock hangs. */
    void fromSky(ServerPlayerEntity p, SoundEvent sound, float volume, float pitch) {
        Vec3d at = p.getEyePos().add(QuietNet.SKY.multiply(14.0));
        p.networkHandler.sendPacket(new PlaySoundS2CPacket(RegistryEntry.of(sound), SoundCategory.AMBIENT, at.x, at.y, at.z, volume, pitch, p.getRandom().nextLong()));
    }

    // ------------------------------------------------------------------------------------------------ where they come from

    /** Settles by which gates they come at this hour: far from the bed, apart from one another, and nowhere from where there is no way. */
    private void choose(int hour) {
        long began = System.nanoTime();
        this.chooses(hour);
        took("4: the gates", began);
    }

    private void chooses(int hour) {
        this.gatesFor = hour;
        this.gates = new ArrayList<>();
        Field field = this.field(Field.Gait.FOOT);
        if (!field.ready()) {
            return;
        }
        int want = Hours.gates(this.ward.night(), hour, this.watchers.size());
        List<Gate> all = new ArrayList<>();
        for (int out = 0; all.size() < want * 4 && out < Field.OUT.length; out++) {
            // (where they could come up has been found out together with the ways; here only some of all those places are looked at)
            all.clear();
            int[] rim = field.rim(out);
            for (int n = 0; rim.length > 0 && n < 260; n++) {
                int at = rim[this.world.random.nextInt(rim.length)];
                Vec3d p = Vec3d.ofBottomCenter(this.island.at(at));
                if (this.world.getClosestPlayer(p.x, p.y, p.z, 9.0, false) == null) {
                    all.add(new Gate(at, p));
                }
            }
        }
        for (double apart = 26.0; this.gates.size() < want && apart > 0.5; apart *= 0.6) {
            for (Gate g : all) {
                double from = apart;
                if (this.gates.size() < want && this.gates.stream().allMatch(o -> o.at.squaredDistanceTo(g.at) > from * from)) {
                    this.gates.add(g);
                }
            }
        }
        if (this.gates.isEmpty()) {
            // (where one can stand nowhere they come up beside those who are in their way)
            int best = field.last();
            if (best >= 0) {
                this.gates.add(new Gate(best, Vec3d.ofBottomCenter(this.island.at(best))));
            }
        }
        if (this.back != null) {
            this.back.aims(this.outs());
        }
        for (ServerPlayerEntity p : this.inside()) {
            QuietNet.gates(p, this);
        }
    }

    /** Before they come it grows dark there; the game of whoever watches shows that. Here is only what is heard. */
    private void mist(int into) {
        if (into < HOUR * 3 / 4 && this.ticks % 50 == 7 && !this.gates.isEmpty()) {
            Gate g = this.gates.get(this.world.random.nextInt(this.gates.size()));
            this.world.playSound(null, g.at.x, g.at.y + 0.5, g.at.z, QuietThings.GATE, SoundCategory.HOSTILE, 0.7F, 0.9F + this.world.random.nextFloat() * 0.2F);
        }
    }

    /** One of them sets out. */
    MobEntity send(Hours.Who who, Gate gate, int n) {
        if (this.foes.size() >= CROWD || gate == null) {
            return null;
        }
        EntityType<? extends MobEntity> type = switch (who) {
            case SLEEPLESS -> QuietThings.SLEEPLESS;
            case MOSQUITO -> QuietThings.MOSQUITO;
            case DROP -> QuietThings.DROP;
            case CREAK -> QuietThings.CREAK;
            case DRAUGHT -> QuietThings.DRAUGHT;
            case SHADOW -> QuietThings.SHADOW;
            case THOUGHT -> QuietThings.THOUGHT;
            case ALARM -> QuietThings.ALARM;
            case CAT -> QuietThings.CAT;
            case CHILL -> QuietThings.CHILL;
            case MOTH -> QuietThings.MOTH;
            case SNAIL -> QuietThings.SNAIL;
            case THIEF -> QuietMore.THIEF;
            case MAGPIE -> QuietMore.MAGPIE;
        };
        MobEntity e = type.create(this.world);
        if (e == null) {
            return null;
        }
        Vec3d at = gate.at.add((this.world.random.nextDouble() - 0.5) * 0.6, 0.0, (this.world.random.nextDouble() - 0.5) * 0.6);
        if (who == Hours.Who.MOSQUITO || who == Hours.Who.MOTH || who == Hours.Who.MAGPIE) {
            at = at.add(0.0, 2.0 + this.world.random.nextDouble() * 3.0, 0.0);
        }
        Vec3d bed = this.ward.head();
        float yaw = (float)(MathHelper.atan2(bed.z - at.z, bed.x - at.x) * 57.2957795) - 90.0F;
        e.refreshPositionAndAngles(at.x, at.y, at.z, yaw, 0.0F);
        e.initialize(this.world, this.world.getLocalDifficulty(e.getBlockPos()), SpawnReason.EVENT, null, null);
        e.setPersistent();
        if (!this.world.spawnEntity(e)) {
            return null;
        }
        this.foes.put(e.getUuid(), e);
        return e;
    }

    /** One of them has got to where there is no way from: they are swallowed by the dark, and come out of it elsewhere. */
    void astray(MobEntity who) {
        if (this.gates.isEmpty()) {
            this.gatesFor = -1;
            this.choose(Math.max(0, Math.min(this.hours - 1, this.hour())));
        }
        if (this.gates.isEmpty()) {
            who.discard();
            return;
        }
        Gate g = this.gates.get(this.world.random.nextInt(this.gates.size()));
        who.setVelocity(Vec3d.ZERO);
        who.refreshPositionAfterTeleport(g.at.x, g.at.y, g.at.z);
    }

    /** One of the places by which they come at this hour, out there where the dark is; null if there is none. */
    public Vec3d gate() {
        if (this.gates.isEmpty()) {
            this.gatesFor = -1;
            this.choose(Math.max(0, Math.min(this.hours - 1, this.hour())));
        }
        return this.gates.isEmpty() ? null : this.gates.get(this.world.random.nextInt(this.gates.size())).at;
    }

    /** One of them has been driven off: what is left of them is a little moonlight. */
    public void fell(MobEntity who) {
        this.foes.remove(who.getUuid());
        if (this.phase == RUNS && who instanceof NightComer c) {
            LightEntity.scatter(this.world, who.getPos().add(0.0, who.getHeight() * 0.5, 0.0), c.light());
        }
    }

    // ------------------------------------------------------------------------------------------------ what goes on about the bed

    public void heard(float loud, Vec3d at, Entity who) {
        if (this.phase == RUNS) {
            this.ward.hears(loud, at);
        }
    }

    /** Whether it is a child they have come to: by a cradle none of them strikes back, for that is where everybody learns it. */
    public boolean gentle() {
        return this.ward.cradle();
    }

    /** Where the head of the one who sleeps is. */
    public Vec3d head() {
        return this.ward.head();
    }

    /** What one of those who have come here is after; null if there is nothing (any more). */
    public static Vec3d wanted(Entity who) {
        Duty d = of(who);
        return d == null || d.phase != RUNS ? null : d.head();
    }

    /** One of those who come is by the bed, and does harm there. */
    public void beset(float harm) {
        if (this.phase == RUNS) {
            this.ward.beset(harm);
        }
    }

    public void stirs() {
        this.ward.shown.stir();
    }

    /** How long yet till all that drips comes down, and how long it is from one time to the next. */
    public int toBeat() {
        return this.beat - this.ticks;
    }

    public int beatLasts() {
        return Math.max(12, this.beat - this.beatLast);
    }

    /** Somebody holds out both hands to the bed. */
    public void tends(ServerPlayerEntity player) {
        Watcher w = this.watcher(player.getUuid());
        if (w != null && this.phase == RUNS) {
            w.tend = 7;
        }
    }

    /** Somebody sees to one of the plants that are watched over there; with a handful of bone meal that is done at once. */
    static void plants(ServerPlayerEntity player, BlockPos at) {
        Duty d = of(player.getUuid());
        if (d == null || d.phase != RUNS || !(d.ward instanceof Patch patch)) {
            return;
        }
        if (player.getMainHandStack().isOf(net.minecraft.item.Items.BONE_MEAL)) {
            if (patch.feeds(at) && !player.getAbilities().creativeMode) {
                player.getMainHandStack().decrement(1);
            }
            return;
        }
        d.tends(player);
    }

    /** Somebody has both hands full with something else than the bed. */
    public void hands(ServerPlayerEntity player) {
        Watcher w = this.watcher(player.getUuid());
        if (w != null) {
            w.hands = 7;
        }
    }

    // ------------------------------------------------------------------------------------------------ what those who come ask of it

    /** One more of them has come about by itself; false if there are too many already. */
    public boolean joins(MobEntity who) {
        if (this.phase != RUNS || this.foes.size() >= CROWD + 8) {
            return false;
        }
        this.foes.put(who.getUuid(), who);
        return true;
    }

    /** One of them is no more, and nothing is left of it. */
    public void gone(MobEntity who) {
        this.foes.remove(who.getUuid());
    }

    /** A spot beside the bed to walk to, away from where this one is, and of such ground as it likes; null if there is none. */
    public Vec3d besideBed(MobEntity who, java.util.function.Predicate<BlockState> ground) {
        Field field = this.field(Field.Gait.FOOT);
        List<Vec3d> all = new ArrayList<>();
        for (int goal : this.goals) {
            if (field.ready() && field.far(goal) == 0 && (field.ground(goal) & Field.PASS) != 0 && field.held(goal)) {
                BlockPos at = this.island.at(goal);
                BlockState in = this.world.getBlockState(at), on = in.isAir() ? this.world.getBlockState(at.down()) : in;
                Vec3d p = Vec3d.ofBottomCenter(at);
                if (ground.test(on) && p.squaredDistanceTo(who.getPos()) > 1.2) {
                    all.add(p);
                }
            }
        }
        return all.isEmpty() ? null : all.get(this.world.random.nextInt(all.size()));
    }

    /** Somewhere on the island, not too far from the bed, where one can stand; null if there is no such place. */
    public Vec3d somewhere(double most) {
        Field field = this.field(Field.Gait.FOOT);
        for (int n = 0; field.ready() && n < 40; n++) {
            int i = (int)Math.round((this.world.random.nextDouble() * 2.0 - 1.0) * most), k = (int)Math.round((this.world.random.nextDouble() * 2.0 - 1.0) * most);
            for (int j = 6; j > -6; j--) {
                int at = this.island.index(this.island.here.add(i, j, k));
                if (at >= 0 && field.far(at) != Field.NO && (field.ground(at) & Field.PASS) != 0 && field.held(at)) {
                    return Vec3d.ofBottomCenter(this.island.at(at));
                }
            }
        }
        return null;
    }

    /** Something wet has burst there; true if there is nothing left of it. */
    public boolean splashed(Vec3d at) {
        return this.phase == RUNS && this.ward.splashed(at);
    }

    /** Where there is something to eat for this one; null if there is nothing. */
    public Vec3d piece(MobEntity who) {
        return this.phase == RUNS ? this.ward.piece(who) : null;
    }

    /** A thief has reached into it: what he has got hold of; nothing if there is nothing to be had. */
    public ItemStack scoops() {
        return this.phase == RUNS ? this.ward.scooped() : ItemStack.EMPTY;
    }

    /** With what they come for it, and with what they go; and whether what they go off with is sand. */
    public net.minecraft.item.Item tool(boolean full) {
        return this.ward.tool(full);
    }

    public boolean sandy() {
        return this.ward.kind() == WardEntity.SACK;
    }

    /** It takes a mouthful; false if there is nothing to be had there any more. */
    public boolean bites(Vec3d at) {
        return this.phase == RUNS && this.ward.bitten(at);
    }

    /** What they come for is not where it was, or not all of it: the ways to it are reckoned anew. */
    void aims() {
        this.goals = this.beside();
        this.fields.values().forEach(f -> f.aims(this.goals));
    }

    /** Beside whatever it is they have come for, where there is room for them; where every place there is taken, up to two blocks away from it; and only where there is none either, into whatever stands there. */
    private int[] beside() {
        int[] all = this.ward.goals(this.island);
        for (int at : all) {
            if (this.room(at)) {
                return all;
            }
        }
        java.util.Set<Integer> out = new java.util.LinkedHashSet<>();
        for (int at : all) {
            for (int q = 0; q < 8; q++) {
                for (int up = -1; up <= 1; up++) {
                    int by = at + Field.DI[q] + Field.DK[q] * Island.N + up * Field.LAYER;
                    if (this.room(by)) {
                        out.add(by);
                    }
                }
            }
        }
        return out.isEmpty() ? all : out.stream().mapToInt(Integer::intValue).toArray();
    }

    private boolean room(int at) {
        return at >= Field.LAYER && at < Island.CELLS && (this.ground[at] & Field.PASS) != 0 && ((this.ground[at] & (Field.SELF | Field.WET | Field.CLIMB)) != 0 || (this.ground[at - Field.LAYER] & Field.TOP) != 0);
    }

    /** Something does whoever sleeps good. */
    public void soothes(float much) {
        if (this.phase == RUNS && !this.pressed()) {
            this.ward.soothed(much);
        }
    }

    /** What has done them good last, by its kind, and when. */
    private final java.util.Map<String, Integer> soothed = new java.util.HashMap<>();

    /** The same of something that does so once in so many ticks: two of a kind by one bed do whoever lies in it no more good than one. */
    public void soothes(String kind, int every, float much) {
        Integer last = this.soothed.get(kind);
        if (last == null || last > this.ticks || this.ticks - last >= every) {
            this.soothed.put(kind, this.ticks);
            this.soothes(much);
        }
    }

    /** Whether some other shadow sits on whoever sleeps already. */
    public boolean weighed(MobEntity who) {
        return this.sitter != null && this.sitter != who && this.sitter.isAlive() && !this.sitter.isRemoved() && this.ticks - this.sat < 5;
    }

    public void weighs(MobEntity who) {
        this.sitter = who;
        this.sat = this.ticks;
    }

    /** Whether something lies so heavily on whoever sleeps that nothing one does for them is of any use. */
    boolean pressed() {
        return this.sitter != null && this.sitter.isAlive() && !this.sitter.isRemoved() && this.ticks - this.sat < 5;
    }

    /** Where the breast is of whoever sleeps, and which way they lie. */
    public Vec3d chest() {
        return this.ward.chest();
    }

    public float along() {
        return this.ward.shown == null ? 0.0F : this.ward.shown.facing().asRotation();
    }

    /** The blanket is pulled off a little farther. */
    public void bares() {
        if (this.phase == RUNS) {
            this.ward.bare(1);
        }
    }

    /** A door that is shut rattles in its frame, and cloth that hangs there flaps. */
    public void rattles(BlockPos near) {
        for (BlockPos p : BlockPos.iterate(near.add(-1, -1, -1), near.add(1, 2, 1))) {
            BlockState s = this.world.getBlockState(p);
            if (s.getBlock() instanceof net.minecraft.block.DoorBlock || s.isIn(Field.DRAPES)) {
                this.world.playSound(null, p, s.isIn(Field.DRAPES) ? com.windykindy49.dreamrift.hotel.HotelSounds.CURTAIN : QuietThings.RATTLES, SoundCategory.BLOCKS, 0.7F, 0.9F + this.world.random.nextFloat() * 0.2F);
                return;
            }
        }
    }

    /** Whether this one has both hands full. */
    public static boolean busy(ServerPlayerEntity player) {
        Duty d = of(player.getUuid());
        Watcher w = d == null ? null : d.watcher(player.getUuid());
        return w != null && (w.tend > 0 || w.hands > 0);
    }

    /** Something has been built or broken. */
    static void changed(ServerWorld world, BlockPos at, BlockState now) {
        Duty d = at(world, at.getX());
        if (d != null && d.ground != null) {
            int k = d.island.index(at);
            byte is = Field.of(now);
            if (k >= 0 && d.ground[k] != is) {
                d.ground[k] = is;
                if (at.isWithinDistance(d.island.here, 4.5) && d.ward.shown != null) {
                    d.aims();
                } else {
                    d.fields.values().forEach(Field::stale);
                }
                if (d.back != null) {
                    d.back.stale();
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ how it ends

    /** They have slept till morning, or they have been woken. */
    void end(boolean well) {
        if (this.phase != RUNS) {
            return;
        }
        this.phase = ENDS;
        this.well = well;
        this.won |= well;
        this.ending = 0;
        if (!this.ward.up()) {
            this.ward.shown.mood(well ? WardEntity.RESTED : WardEntity.WAKES);
        }
        this.clears();
        if (this.cock != null && !well) {
            this.cock.discard();
        }
        for (ServerPlayerEntity p : this.inside()) {
            QuietNet.clock(p, this);
            this.fromSky(p, well ? QuietThings.MORNING : QuietThings.WAKES, 1.0F, 1.0F);
        }
    }

    private void fades(ServerWorld from) {
        this.world.resetIdleTimeout();
        if (++this.ending < (this.well ? 110 : 64)) {
            return;
        }
        // (one after another, a tick apart, and paid a tick before: to bring somebody home is the dearest thing there is in all this)
        for (Watcher w : this.watchers) {
            if (w.state == Watcher.IN) {
                if (w.settled) {
                    this.home(w);
                } else {
                    this.settles(w, this.player(w));
                }
                return;
            }
        }
        this.over();
    }

    /** Where the last of those sits who have stood this watch to its good end; null if nobody has. */
    private BlockPos stoodBy;
    /** Whoever has been here the longest of those who were there at the end of it: what comes out of such a night is somebody's, though several have had a part of it each and nobody the whole. */
    UUID stayer;
    private int stayerStood;
    /** Who has had this night to their name already: it is one night, however often they sit down to it yet. */
    private final java.util.Set<UUID> remembered = new java.util.HashSet<>();

    /** What one of them has earned is put by for them, and what they have done is remembered. */
    private void settles(Watcher w, ServerPlayerEntity by) {
        long t = System.nanoTime();
        w.settled = true;
        if (by != null && w.stood > this.stayerStood) {
            this.stayerStood = w.stood;
            this.stayer = w.id;
        }
        // (whoever has only looked in towards the end has not stood it)
        if (this.won && by != null && w.stood >= this.ticks * STOOD && this.remembered.add(w.id)) {
            Quiet.stood(by, this.ward, this.least >= Payday.CALM);
            if (this.least >= Payday.CALM && w.paid > 0) {
                // not once have they opened an eye: that is paid double
                Quiet.owes(by, new ItemStack(QuietGear.HOUR, w.paid));
            }
            this.stoodBy = w.chair;
        }
        took("over: what they have earned", t);
    }

    /** One of them is sent home, with what is theirs, and what they have earned. */
    private void home(Watcher w) {
        this.earns(w, this.player(w));
        long t = System.nanoTime();
        this.out(w, this.well ? SleepManager.Wake.SELF : SleepManager.Wake.WOKEN, false);
        took("over: whoever watched", t);
    }

    /** Everybody is sent home, and nothing is left of it. */
    void over() {
        if (this.phase == OVER) {
            return;
        }
        boolean ran = this.phase >= RUNS;
        this.phase = OVER;
        for (Watcher w : new ArrayList<>(this.watchers)) {
            if (w.state == Watcher.IN) {
                this.home(w);
            } else if (w.state != Watcher.GONE) {
                ServerPlayerEntity p = this.player(w);
                if (p != null) {
                    // (whoever has been struck down towards the very end, and is not back yet, has stood it all the same)
                    this.earns(w, p);
                    if (w.state == Watcher.NODDING) {
                        Passage.DROWSY.send(p, null, 0);
                    }
                    if (p.getVehicle() instanceof SeatEntity s) {
                        s.spent = true;
                    }
                }
                w.state = Watcher.GONE;
            }
        }
        this.watchers.clear();
        long t = System.nanoTime();
        if (this.hearing != null) {
            this.hearing.end();
        }
        ServerWorld from = this.from();
        this.island.stop(from);
        if (from != null && ran) {
            this.ward.leave(from, this.won);
        } else if (from != null) {
            this.ward.leave(from, true);
        }
        List<Entity> left = new ArrayList<>();
        for (Entity e : this.world.iterateEntities()) {
            if (QuietWorld.placeAt(e.getX()) == this.island.place) {
                left.add(e);
            }
        }
        for (Entity e : left) {
            if (e instanceof ServerPlayerEntity p) {
                // (whoever is here and is nobody's: somebody has sent them)
                if (SleepManager.isAsleep(p)) {
                    SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
                }
            } else {
                e.discard();
            }
        }
        if (ran && this.won && from != null) {
            Stripes.served(from, this.ward.home, this.watched);
        }
        if (ran && !this.kept.isEmpty()) {
            Logbook.writes(this.world.getServer(), this.ward.kind(), this.ward.name, this.kept, this.lasted(), this.eyes, this.won, this.ward.endless() ? 0 : this.held);
        }
        this.island.lift(this.world);
        com.windykindy49.dreamrift.guard.Muster.over(this.island.place);
        ALL.remove(this.ward.id);
        t = took("over: all that was there", t);
        if (this.stoodBy != null && from != null) {
            Payday.comes(from, this.stoodBy);
            took("over: the watchman", t);
        }
    }

    /** Whether they have been here for most of it. */
    boolean stood(ServerPlayerEntity player) {
        Watcher w = this.watcher(player.getUuid());
        return w != null && w.stood >= this.ticks * STOOD;
    }

    /** The server goes down, or the chapter is switched off. */
    static void stop() {
        for (Duty d : all()) {
            try {
                // (a night that has been stood to its end has been stood, though the game goes down before everybody is home)
                d.well = d.phase == ENDS ? d.well : d.won && d.between();
                d.over();
            } catch (RuntimeException e) {
                Dreamrift.LOG.error("A watch could not be put away", e);
            }
        }
        ALL.clear();
    }
}
