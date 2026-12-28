package com.windykindy49.dreamrift.guard;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.Places;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.hotel.Master;
import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.plane.Nest;
import com.windykindy49.dreamrift.quiet.Firm;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import com.windykindy49.dreamrift.waking.WakingData;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.PersistentState;

/**
 * The roll of everything that stands guard: who has set it, and where. There may be only so many of them in one place, whoever has set them, and only so many of one player's in all. One of
 * them stirs only while there is somebody near it to guard; the others doze where they stand and cost nobody anything. The dream book tells its reader where each of theirs is, and one that
 * has been left far away can be called from there: by the next morning it has come.
 */
public final class Muster extends PersistentState {
    /**
     * How many may stand in one place, how many of one player's in all to begin with, how many more for each of the great ones they have got the better of, and never more than so many; how wide a
     * place is, and how near somebody has to be for a guard to be awake.
     */
    public static int MOST_HERE = 12, AT_FIRST = 4, FOR_EACH = 2, MOST_OF_ONE = 24;
    public static double HERE = 48.0, NEAR = 64.0;
    /** From how many watches on in the Quiet Hour there are two places more. */
    private static final int[] SERVED = {10, 30, 100};

    /** Whom a dreamer has got the better of. Each of them has made room for two guards more, and all the guards of that dreamer can do something from then on that they could not before. */
    public enum Won {
        /** They see farther. */
        TERROR,
        /** What has been done to one of them by night has mended by itself by morning. */
        EATER,
        /** They stay awake while their dreamer is half as far off again. */
        MANAGER,
        /** Taken up and set down again, one has all it had: its winding, its water, its stripes. */
        BOGEY,
        /** One that is called home is there at once. */
        DOUBLE,
        /** One of them, whichever one chooses, never dozes. */
        INSOMNIA,
        /** There is room for four more of them in one place. */
        COCKEREL;

        public boolean by(Dreamer d) {
            return d != null && switch (this) {
                case TERROR -> d.count(MidnightItems.WINS) > 0;
                case EATER -> d.count(Nest.WINS) > 0;
                case MANAGER -> Master.beaten(d);
                case BOGEY -> !d.memory.getString("bogey").isEmpty();
                case DOUBLE -> WakingData.passed(d);
                case INSOMNIA -> d.count("wins.deep_insomnia") > 0;
                case COCKEREL -> d.count("wins.first_cockerel") > 0;
            };
        }
    }

    /** Whether whoever has set a guard has got the better of this one: they need not be here for it. */
    public static boolean won(MinecraftServer server, UUID owner, Won what) {
        return owner != null && what.by(DreamerState.peek(server, owner));
    }

    /** How much farther than others the guards of this player see: a quarter, once the Night Terror has been beaten. */
    public static double sight(MinecraftServer server, UUID owner) {
        return won(server, owner, Won.TERROR) ? 1.25 : 1.0;
    }

    /** The same of one that stands here, and has learnt something: see {@link com.windykindy49.dreamrift.quiet.Stripes}. */
    public static double sight(ServerWorld world, BlockPos pos, UUID owner) {
        return sight(world.getServer(), owner) * com.windykindy49.dreamrift.quiet.Stripes.better(world, pos);
    }

    /** How many guards this player may have in all by now. */
    public static int places(Dreamer d) {
        int n = AT_FIRST;
        for (Won w : Won.values()) {
            n += w.by(d) ? FOR_EACH : 0;
        }
        for (int served : SERVED) {
            n += d != null && d.count("quiet_watches") >= served ? FOR_EACH : 0;
        }
        return Math.min(MOST_OF_ONE, n);
    }
    /** The blocks that stand guard. Whatever is on the roll as a block and is found to be none of these any more is struck off. */
    public static final TagKey<Block> GUARDS = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("guards"));

    /** One that stands somewhere. {@code till} is the time of the world after which it is off duty by itself, or 0; {@code called} the day on which it was called home, or -1. */
    private static final class Post {
        private final String world, name;
        private final BlockPos pos;
        private final UUID owner;
        private final long till;
        private long called = -1L;
        /** Called by one whose guards are there at once: it waits for no morning, but for the ground it stands on, which may be far from everybody. */
        private boolean now;
        /** The one of its owner's that never dozes. */
        private boolean sleepless;

        private Post(String world, BlockPos pos, UUID owner, String name, long till) {
            this.world = world;
            this.pos = pos.toImmutable();
            this.owner = owner;
            this.name = name;
            this.till = till;
        }
    }

    private final Map<String, Map<Long, Post>> posts = new HashMap<>();
    /**
     * Those that somebody has set down on the island of a watch. There is as much room for them there as awake, but they are counted by themselves, are written down nowhere, and are gone with the night: nobody has a place
     * the fewer for them at home. What stands there from the first, because it stands by that house, is counted there and not here.
     */
    private static final Map<Long, Post> NIGHT = new HashMap<>();
    /** Whether one is on its way that is to be there at once. */
    private static boolean hurried;

    private Muster() {
    }

    public static Muster of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(Muster::read, Muster::new, "dreamrift_guards");
    }

    private static Muster read(NbtCompound n) {
        Muster m = new Muster();
        for (NbtElement e : n.getList("posts", NbtElement.COMPOUND_TYPE)) {
            NbtCompound c = (NbtCompound)e;
            Post p = new Post(c.getString("world"), BlockPos.fromLong(c.getLong("pos")), c.getUuid("owner"), c.getString("name"), c.getLong("till"));
            p.called = c.contains("called") ? c.getLong("called") : -1L;
            p.sleepless = c.getBoolean("sleepless");
            m.posts.computeIfAbsent(p.world, k -> new HashMap<>()).put(p.pos.asLong(), p);
        }
        return m;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound n) {
        NbtList list = new NbtList();
        for (Map<Long, Post> there : this.posts.values()) {
            for (Post p : there.values()) {
                NbtCompound c = new NbtCompound();
                c.putString("world", p.world);
                c.putLong("pos", p.pos.asLong());
                c.putUuid("owner", p.owner);
                c.putString("name", p.name);
                c.putLong("till", p.till);
                if (p.called >= 0L) {
                    c.putLong("called", p.called);
                }
                if (p.sleepless) {
                    c.putBoolean("sleepless", true);
                }
                list.add(c);
            }
        }
        n.put("posts", list);
        return n;
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 100 == 41 || hurried && server.getTicks() % 5 == 1) {
                of(server).bring(server);
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> NIGHT.clear());
    }

    /** Who is on the roll in this world, by where they stand. */
    private static Map<Long, Post> in(ServerWorld world) {
        return QuietWorld.is(world) ? NIGHT : of(world.getServer()).posts.getOrDefault(name(world), Map.of());
    }

    /** A watch is over, and with it all that stood there, and whatever was told. */
    public static void over(int place) {
        NIGHT.values().removeIf(p -> QuietWorld.placeAt(p.pos.getX()) == place);
        com.windykindy49.dreamrift.guard.shade.Tales.over(place);
        Foes.over(place);
    }

    private static String name(ServerWorld world) {
        return world.getRegistryKey().getValue().toString();
    }

    // ------------------------------------------------------------------------------------------------ who stands where

    /** A guard stands here from now on: a block, by the name it has in the game ("block.dreamrift.stone_owl"), for good. Said again of one that is on the roll already it changes nothing. */
    public static void enter(ServerWorld world, BlockPos pos, UUID owner, String name) {
        enter(world, pos, owner, name, 0L);
    }

    /** The same of one that is off duty by itself after such and such a time of the overworld. */
    public static void enter(ServerWorld world, BlockPos pos, UUID owner, String name, long till) {
        if (owner == null) {
            return;                                                          // one that is only dreamt of is nobody's
        }
        if (QuietWorld.is(world)) {
            if (!Firm.first(world, pos)) {
                NIGHT.put(pos.asLong(), new Post(name(world), pos, owner, name, till));
            }
            return;
        }
        Muster m = of(world.getServer());
        Map<Long, Post> there = m.posts.computeIfAbsent(name(world), k -> new HashMap<>());
        Post was = there.get(pos.asLong());
        if (was == null || !was.owner.equals(owner) || !was.name.equals(name) || was.till != till) {
            there.put(pos.asLong(), new Post(name(world), pos, owner, name, till));
            m.markDirty();
            if (was == null || !was.owner.equals(owner) || !was.name.equals(name)) {
                com.windykindy49.dreamrift.quiet.Stripes.enters(world, pos, owner, name);
            }
        }
    }

    /** It is gone from here, however that has come about. */
    public static void leave(ServerWorld world, BlockPos pos) {
        if (QuietWorld.is(world)) {
            NIGHT.remove(pos.asLong());
            return;
        }
        Muster m = of(world.getServer());
        Map<Long, Post> there = m.posts.get(name(world));
        if (there != null && there.remove(pos.asLong()) != null) {
            m.markDirty();
        }
        // (one may have been struck off long ago, because nobody was near it: what it has learnt it has learnt all the same)
        com.windykindy49.dreamrift.quiet.Stripes.leaves(world, pos);
    }

    /** One that stands somewhere, for whoever asks: where, whose it is, and by what name. */
    public record Stand(BlockPos pos, UUID owner, String name) {
    }

    /** All that stand so near a spot. */
    public static List<Stand> about(ServerWorld world, BlockPos pos, double reach) {
        List<Stand> out = new ArrayList<>();
        for (Post p : of(world.getServer()).posts.getOrDefault(name(world), Map.of()).values()) {
            if (p.pos.isWithinDistance(pos, reach)) {
                out.add(new Stand(p.pos, p.owner, p.name));
            }
        }
        return out;
    }

    /** What is on the roll with this very place, by the name it has in the game; null if nothing is. Each has a place of its own there: one that walks about has to look for one that is free. */
    public static String who(ServerWorld world, BlockPos pos) {
        Post p = in(world).get(pos.asLong());
        return p == null ? null : p.name;
    }

    /** The same, and whose it is; on an island only of those that have been set down there. */
    public static Stand stand(ServerWorld world, BlockPos pos) {
        Post p = in(world).get(pos.asLong());
        return p == null ? null : new Stand(p.pos, p.owner, p.name);
    }

    /** Whether the one that stands here is the one of its master's that never dozes, neither by day nor where there is nobody. */
    public static boolean sleepless(ServerWorld world, BlockPos pos) {
        Post p = in(world).get(pos.asLong());
        return p != null && p.sleepless;
    }

    /** Strikes off whoever has gone without a word: the time of one is up, or where it stood something else is now. */
    private void look(MinecraftServer server) {
        long now = server.getOverworld().getTime();
        for (Map<Long, Post> there : this.posts.values()) {
            for (Iterator<Post> i = there.values().iterator(); i.hasNext();) {
                Post p = i.next();
                ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(p.world)));
                if (world == null || p.till > 0L ? world == null || now > p.till : Ground.lies(world, p.pos) && !world.getBlockState(p.pos).isIn(GUARDS)) {
                    i.remove();
                    this.markDirty();
                }
            }
        }
        ServerWorld night = QuietWorld.world(server);
        NIGHT.values().removeIf(p -> night == null || !Ground.lies(night, p.pos) || (p.till > 0L ? now > p.till : !night.getBlockState(p.pos).isIn(GUARDS)));
    }

    /** How many stand within a place about this spot; and how many of this player's there are in all, but for those they have set up in a dream, which are gone with it. */
    public static int here(ServerWorld world, BlockPos pos) {
        int n = 0;
        for (Post p : in(world).values()) {
            n += p.pos.isWithinDistance(pos, HERE) && !p.pos.equals(pos) ? 1 : 0;
        }
        return n;
    }

    /** How many of this player's count where somebody would set one more: all they have, or, on an island, those they have set down there. */
    private static int count(ServerWorld world, BlockPos pos, UUID owner) {
        return !QuietWorld.is(world) ? of(world.getServer(), owner)
            : (int)NIGHT.values().stream().filter(p -> p.owner.equals(owner) && QuietWorld.placeAt(p.pos.getX()) == QuietWorld.placeAt(pos.getX())).count();
    }

    public static int of(MinecraftServer server, UUID owner) {
        int n = 0;
        for (Map.Entry<String, Map<Long, Post>> there : of(server).posts.entrySet()) {
            if (there.getKey().equals(DreamWorld.world(server) == null ? "" : name(DreamWorld.world(server)))) {
                continue;
            }
            for (Post p : there.getValue().values()) {
                n += p.owner.equals(owner) ? 1 : 0;
            }
        }
        return n;
    }

    /** Whether one more may be set here by this player; if not, they are told in a word. Whoever builds in creative mode is not counted. */
    public static boolean room(ServerPlayerEntity player, BlockPos pos) {
        return room(player, pos, true);
    }

    /** The same of one that is not {@code built}: there is room for it also where nothing can be built just now. (On the island of a watch there is a time for everything that stands guard, whatever it is.) */
    public static boolean room(ServerPlayerEntity player, BlockPos pos, boolean built) {
        ServerWorld world = player.getServerWorld();
        if (player.getAbilities().creativeMode) {
            return true;
        }
        String stands = built || QuietWorld.is(world) ? Still.why(world, pos, world.getBlockState(pos), true) : null;
        if (stands != null) {
            if (!stands.isEmpty()) {
                player.sendMessage(Text.translatable(stands), true);
            }
            return false;
        }
        of(world.getServer()).look(world.getServer());
        Dreamer d = DreamerState.of(player);
        int close = MOST_HERE + (Won.COCKEREL.by(d) ? 4 : 0), all = places(d);
        String no = here(world, pos) >= close ? "full_here" : count(world, pos, player.getUuid()) >= all ? "full" : null;
        if (no != null) {
            player.sendMessage(Text.translatable("message.dreamrift.guard." + no, no.equals("full") ? all : close), true);
        }
        return no == null;
    }

    // ------------------------------------------------------------------------------------------------ whether there is anybody to guard

    /** Whether somebody is a friend of the one who has set a guard: of their team, or with the key of their dream in a pocket. */
    private static boolean friend(ServerPlayerEntity p, UUID owner) {
        ServerPlayerEntity host = p.getServer().getPlayerManager().getPlayer(owner);
        return host != null ? p.isTeammate(host) || PlayerDreams.friend(p, host) : PlayerDreams.hasKey(p, owner);
    }

    /**
     * Whether the guard has somebody to guard: its owner or a friend of theirs is near, awake or asleep. Where there is nobody it dozes. One that is only dreamt of ({@code owner} is null) minds the
     * dream, and is awake as long as the dream is dreamt; and on the island of a watch there is always somebody, for that is what it is there for.
     */
    public static boolean attended(ServerWorld world, Vec3d at, UUID owner) {
        if (owner == null || QuietWorld.is(world)) {
            return true;
        }
        Post one = of(world.getServer()).posts.getOrDefault(name(world), Map.of()).get(BlockPos.ofFloored(at).asLong());
        if (one != null && one.sleepless) {
            return true;
        }
        double far = NEAR * (won(world.getServer(), owner, Won.MANAGER) ? 1.5 : 1.0);
        for (ServerPlayerEntity p : world.getServer().getPlayerManager().getPlayerList()) {
            boolean near = p.getServerWorld() == world && p.isAlive() && !p.isSpectator() && p.squaredDistanceTo(at) < far * far;
            if (!near && SleepManager.isAsleep(p)) {
                SleepingBodyEntity body = SleepManager.body(p.getUuid());
                near = body != null && body.getWorld() == world && body.squaredDistanceTo(at) < far * far;
            }
            if (near && (p.getUuid().equals(owner) || friend(p, owner))) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------ what the book tells, and what one can ask of it

    private static long day(MinecraftServer server) {
        return com.windykindy49.dreamrift.guard.night.Grounds.morning(server.getOverworld());
    }

    /** All of this player's, the nearest first: what it is, where, whether it is awake, and, of one that is far off, a word to call it by. Whoever keeps a watch reads there of those they have set down on the island. */
    public static Text roll(ServerPlayerEntity player) {
        MinecraftServer server = player.getServer();
        Muster m = of(server);
        m.look(server);
        List<Post> mine = new ArrayList<>();
        boolean night = QuietWorld.is(player.getServerWorld()), away = !night && SleepManager.isAsleep(player) && SleepManager.body(player.getUuid()) != null;
        (night ? List.of(NIGHT) : m.posts.values()).forEach(there -> there.values().stream().filter(p -> p.owner.equals(player.getUuid())).forEach(mine::add));
        ServerWorld here = away ? (ServerWorld)SleepManager.body(player.getUuid()).getWorld() : player.getServerWorld();
        Vec3d at = away ? SleepManager.body(player.getUuid()).getPos() : player.getPos();
        mine.sort(Comparator.comparingDouble(p -> p.world.equals(name(here)) ? p.pos.getSquaredDistance(at) : Double.MAX_VALUE));
        MutableText out = Text.translatable("sonnik.dreamrift.guard_muster.note", mine.size(), places(DreamerState.of(player)));
        boolean picks = !night && Won.INSOMNIA.by(DreamerState.of(player));
        for (Post p : mine) {
            double dx = p.pos.getX() + 0.5 - at.x, dz = p.pos.getZ() + 0.5 - at.z;
            int far = (int)Math.round(Math.sqrt(dx * dx + dz * dz) / 10.0) * 10;
            boolean same = p.world.equals(name(here));
            Text where = !same ? Text.translatable("sonnik.dreamrift.guard_muster." + switch (p.world) {
                case "minecraft:overworld" -> "overworld";
                case "minecraft:the_nether" -> "nether";
                case "minecraft:the_end" -> "end";
                default -> "elsewhere";
            }) : far < 10 ? Text.translatable("sonnik.dreamrift.guard_muster.here")
                : Text.translatable("sonnik.dreamrift.guard_muster.far", far, Text.translatable("compass.dreamrift." + Places.compass(dx, dz)));
            ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(p.world)));
            boolean up = world != null && Ground.lies(world, p.pos) && attended(world, p.pos.toCenterPos(), p.owner);
            Text how = Text.translatable("sonnik.dreamrift.guard_muster." + (p.called >= 0L ? "comes" : up ? "awake" : "dozes"));
            out.append("\n\n").append(Text.translatable("sonnik.dreamrift.guard_muster.line", Text.translatable(p.name), where, how));
            int stripes = world == null ? 0 : com.windykindy49.dreamrift.quiet.Stripes.count(world, p.pos);
            if (stripes > 0) {
                out.append(", ").append(Text.translatable("sonnik.dreamrift.guard_muster.stripes", stripes));
            }
            if (p.till == 0L && !up) {
                out.append(" ").append(Text.translatable("sonnik.dreamrift.guard_muster." + (p.called >= 0L ? "stay" : "call"), "!guard/" + p.world + "/" + p.pos.asLong()));
            }
            if (picks && p.till == 0L) {
                out.append(" ").append(p.sleepless ? Text.translatable("sonnik.dreamrift.guard_muster.sleepless") : Text.translatable("sonnik.dreamrift.guard_muster.wake", "!guard/wake/" + p.world + "/" + p.pos.asLong()));
            }
        }
        return out;
    }

    public static boolean any(MinecraftServer server, UUID owner) {
        return of(server).posts.values().stream().anyMatch(there -> there.values().stream().anyMatch(p -> p.owner.equals(owner)));
    }

    /** The reader of the book has called one of theirs home, or has thought better of it: "world/position"; or has chosen the one that is never to doze: "wake/world/position". */
    public static void ask(ServerPlayerEntity player, String said) {
        boolean wake = said.startsWith("wake/");
        String which = wake ? said.substring(5) : said;
        int cut = which.lastIndexOf('/');
        if (cut < 0) {
            return;
        }
        Muster m = of(player.getServer());
        try {
            Post p = m.posts.getOrDefault(which.substring(0, cut), Map.of()).get(Long.parseLong(which.substring(cut + 1)));
            if (p != null && p.owner.equals(player.getUuid()) && p.till == 0L) {
                if (wake) {
                    if (Won.INSOMNIA.by(DreamerState.of(player))) {
                        m.posts.values().forEach(there -> there.values().stream().filter(q -> q.owner.equals(p.owner)).forEach(q -> q.sleepless = q == p));
                    }
                } else {
                    p.called = p.called >= 0L ? -1L : day(player.getServer());
                    p.now = p.called >= 0L && Won.DOUBLE.by(DreamerState.of(player));
                    if (p.now) {
                        m.bring(player.getServer());
                    }
                }
                m.markDirty();
                Net.note(player, "guard_muster", roll(player));
            }
        } catch (NumberFormatException e) {
            Dreamrift.LOG.debug("no guard is called {}", which);
        }
    }

    /** Those that have been called come in the first light of the next day, and lie by whoever has called them; and some of them at once. */
    private void bring(MinecraftServer server) {
        long day = day(server);
        // (a clock that has been set back is another day as well, and where the sun stands still nobody waits for its light)
        boolean light = server.getOverworld().getTimeOfDay() % 24000L <= 12000L || !server.getGameRules().getBoolean(net.minecraft.world.GameRules.DO_DAYLIGHT_CYCLE);
        List<Post> due = new ArrayList<>();
        this.posts.values().forEach(there -> there.values().stream().filter(p -> p.called >= 0L && (p.now || light && p.called != day)).forEach(due::add));
        hurried = false;
        for (Post p : due) {
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(p.owner);
            if (owner == null || !this.home(server, p, owner)) {
                hurried |= p.now && owner != null;
                continue;
            }
            this.posts.getOrDefault(p.world, new HashMap<>()).remove(p.pos.asLong());
            this.markDirty();
            if (p.now) {
                Net.note(owner, "guard_muster", roll(owner));                // (whoever has called it has the book open yet)
            }
        }
    }

    /** One of them comes: it is gone from where it stood, and lies at the feet of whoever has called it, if they are awake and in a world one can wake in. */
    private boolean home(MinecraftServer server, Post p, ServerPlayerEntity owner) {
        if (!owner.isAlive() || owner.isSpectator() || SleepManager.isAsleep(owner) || owner.getServerWorld().getRegistryKey().getValue().getNamespace().equals(Dreamrift.ID)) {
            return false;
        }
        ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(p.world))), home = owner.getServerWorld();
        if (world != null && !Ground.comes(world, p.pos, 0)) {
            return false;                                                    // (nobody stands still till the ground it is on has been read)
        }
        BlockState state = world == null ? Blocks.AIR.getDefaultState() : world.getBlockState(p.pos);
        if (state.isIn(GUARDS)) {
            List<ItemStack> as = Block.getDroppedStacks(state, world, p.pos, world.getBlockEntity(p.pos), owner, ItemStack.EMPTY);
            world.setBlockState(p.pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL | Block.SKIP_DROPS);
            for (ItemStack stack : as) {
                ItemEntity lies = new ItemEntity(home, owner.getX(), owner.getY() + 0.3, owner.getZ(), stack, 0.0, 0.05, 0.0);
                lies.setOwner(owner.getUuid());
                lies.setNeverDespawn();
                home.spawnEntity(lies);
            }
            home.spawnParticles(ModParticles.DREAM_DUST, owner.getX(), owner.getY() + 0.4, owner.getZ(), 16, 0.3, 0.2, 0.3, 0.02);
            home.playSound(null, owner.getBlockPos(), ModSounds.GUARD_HOME, SoundCategory.BLOCKS, 0.7F, 1.0F);
        }
        return true;
    }
}
