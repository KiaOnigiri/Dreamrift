package com.windykindy49.dreamrift.guard;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Places;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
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
    /** How many may stand in one place, how many of one player's in all; how wide a place is, and how near somebody has to be for a guard to be awake. */
    public static int MOST_HERE = 12, MOST_OF_ONE = 24;
    public static double HERE = 48.0, NEAR = 64.0;
    /** The blocks that stand guard. Whatever is on the roll as a block and is found to be none of these any more is struck off. */
    public static final TagKey<Block> GUARDS = TagKey.of(RegistryKeys.BLOCK, Dreamrift.id("guards"));

    /** One that stands somewhere. {@code till} is the time of the world after which it is off duty by itself, or 0; {@code called} the day on which it was called home, or -1. */
    private static final class Post {
        private final String world, name;
        private final BlockPos pos;
        private final UUID owner;
        private final long till;
        private long called = -1L;

        private Post(String world, BlockPos pos, UUID owner, String name, long till) {
            this.world = world;
            this.pos = pos.toImmutable();
            this.owner = owner;
            this.name = name;
            this.till = till;
        }
    }

    private final Map<String, Map<Long, Post>> posts = new HashMap<>();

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
                list.add(c);
            }
        }
        n.put("posts", list);
        return n;
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 100 == 41) {
                of(server).bring(server);
            }
        });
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
        Muster m = of(world.getServer());
        Map<Long, Post> there = m.posts.computeIfAbsent(name(world), k -> new HashMap<>());
        Post was = there.get(pos.asLong());
        if (was == null || !was.owner.equals(owner) || !was.name.equals(name) || was.till != till) {
            there.put(pos.asLong(), new Post(name(world), pos, owner, name, till));
            m.markDirty();
        }
    }

    /** It is gone from here, however that has come about. */
    public static void leave(ServerWorld world, BlockPos pos) {
        Muster m = of(world.getServer());
        Map<Long, Post> there = m.posts.get(name(world));
        if (there != null && there.remove(pos.asLong()) != null) {
            m.markDirty();
        }
    }

    /** Strikes off whoever has gone without a word: the time of one is up, or where it stood something else is now. */
    private void look(MinecraftServer server) {
        long now = server.getOverworld().getTime();
        for (Map<Long, Post> there : this.posts.values()) {
            for (Iterator<Post> i = there.values().iterator(); i.hasNext();) {
                Post p = i.next();
                ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(p.world)));
                if (world == null || p.till > 0L ? world == null || now > p.till : world.isChunkLoaded(p.pos) && !world.getBlockState(p.pos).isIn(GUARDS)) {
                    i.remove();
                    this.markDirty();
                }
            }
        }
    }

    /** How many stand within a place about this spot; and how many of this player's there are in all, but for those they have set up in a dream, which are gone with it. */
    public static int here(ServerWorld world, BlockPos pos) {
        int n = 0;
        for (Post p : of(world.getServer()).posts.getOrDefault(name(world), Map.of()).values()) {
            n += p.pos.isWithinDistance(pos, HERE) && !p.pos.equals(pos) ? 1 : 0;
        }
        return n;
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
        ServerWorld world = player.getServerWorld();
        if (player.getAbilities().creativeMode) {
            return true;
        }
        of(world.getServer()).look(world.getServer());
        String no = here(world, pos) >= MOST_HERE ? "full_here" : of(world.getServer(), player.getUuid()) >= MOST_OF_ONE ? "full" : null;
        if (no != null) {
            player.sendMessage(Text.translatable("message.dreamrift.guard." + no, no.equals("full") ? MOST_OF_ONE : MOST_HERE), true);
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
     * dream, and is awake as long as the dream is dreamt.
     */
    public static boolean attended(ServerWorld world, Vec3d at, UUID owner) {
        if (owner == null) {
            return true;
        }
        for (ServerPlayerEntity p : world.getServer().getPlayerManager().getPlayerList()) {
            boolean near = p.getServerWorld() == world && p.isAlive() && !p.isSpectator() && p.squaredDistanceTo(at) < NEAR * NEAR;
            if (!near && SleepManager.isAsleep(p)) {
                SleepingBodyEntity body = SleepManager.body(p.getUuid());
                near = body != null && body.getWorld() == world && body.squaredDistanceTo(at) < NEAR * NEAR;
            }
            if (near && (p.getUuid().equals(owner) || friend(p, owner))) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------ what the book tells, and what one can ask of it

    private static long day(MinecraftServer server) {
        return (server.getOverworld().getTimeOfDay() + 1000L) / 24000L;
    }

    /** All of this player's, the nearest first: what it is, where, whether it is awake, and, of one that is far off, a word to call it by. */
    public static Text roll(ServerPlayerEntity player) {
        MinecraftServer server = player.getServer();
        Muster m = of(server);
        m.look(server);
        List<Post> mine = new ArrayList<>();
        m.posts.values().forEach(there -> there.values().stream().filter(p -> p.owner.equals(player.getUuid())).forEach(mine::add));
        ServerWorld here = SleepManager.isAsleep(player) && SleepManager.body(player.getUuid()) != null ? (ServerWorld)SleepManager.body(player.getUuid()).getWorld() : player.getServerWorld();
        Vec3d at = SleepManager.isAsleep(player) && SleepManager.body(player.getUuid()) != null ? SleepManager.body(player.getUuid()).getPos() : player.getPos();
        mine.sort(Comparator.comparingDouble(p -> p.world.equals(name(here)) ? p.pos.getSquaredDistance(at) : Double.MAX_VALUE));
        MutableText out = Text.translatable("sonnik.dreamrift.guard_muster.note", mine.size(), MOST_OF_ONE);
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
            boolean up = world != null && world.isChunkLoaded(p.pos) && attended(world, p.pos.toCenterPos(), p.owner);
            Text how = Text.translatable("sonnik.dreamrift.guard_muster." + (p.called >= 0L ? "comes" : up ? "awake" : "dozes"));
            out.append("\n\n").append(Text.translatable("sonnik.dreamrift.guard_muster.line", Text.translatable(p.name), where, how));
            if (p.till == 0L && !up) {
                out.append(" ").append(Text.translatable("sonnik.dreamrift.guard_muster." + (p.called >= 0L ? "stay" : "call"), "!guard/" + p.world + "/" + p.pos.asLong()));
            }
        }
        return out;
    }

    public static boolean any(MinecraftServer server, UUID owner) {
        return of(server).posts.values().stream().anyMatch(there -> there.values().stream().anyMatch(p -> p.owner.equals(owner)));
    }

    /** The reader of the book has called one of theirs home, or has thought better of it: "world/position". */
    public static void ask(ServerPlayerEntity player, String which) {
        int cut = which.lastIndexOf('/');
        if (cut < 0) {
            return;
        }
        Muster m = of(player.getServer());
        try {
            Post p = m.posts.getOrDefault(which.substring(0, cut), Map.of()).get(Long.parseLong(which.substring(cut + 1)));
            if (p != null && p.owner.equals(player.getUuid()) && p.till == 0L) {
                p.called = p.called >= 0L ? -1L : day(player.getServer());
                m.markDirty();
                Net.note(player, "guard_muster", roll(player));
            }
        } catch (NumberFormatException e) {
            Dreamrift.LOG.debug("no guard is called {}", which);
        }
    }

    /** Those that have been called come in the first light of the next day, and lie by whoever has called them. */
    private void bring(MinecraftServer server) {
        long tod = server.getOverworld().getTimeOfDay() % 24000L, day = day(server);
        if (tod > 12000L) {
            return;
        }
        List<Post> due = new ArrayList<>();
        this.posts.values().forEach(there -> there.values().stream().filter(p -> p.called >= 0L && p.called < day).forEach(due::add));
        for (Post p : due) {
            ServerPlayerEntity owner = server.getPlayerManager().getPlayer(p.owner);
            if (owner == null || !owner.isAlive() || owner.isSpectator() || SleepManager.isAsleep(owner) || owner.getServerWorld().getRegistryKey().getValue().getNamespace().equals(Dreamrift.ID)) {
                continue;
            }
            ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(p.world)));
            BlockState state = world == null ? Blocks.AIR.getDefaultState() : world.getChunk(p.pos).getBlockState(p.pos);
            if (state.isIn(GUARDS)) {
                List<ItemStack> as = Block.getDroppedStacks(state, world, p.pos, world.getBlockEntity(p.pos));
                world.setBlockState(p.pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL | Block.SKIP_DROPS);
                ServerWorld home = owner.getServerWorld();
                for (ItemStack stack : as) {
                    ItemEntity lies = new ItemEntity(home, owner.getX(), owner.getY() + 0.3, owner.getZ(), stack, 0.0, 0.05, 0.0);
                    lies.setOwner(owner.getUuid());
                    lies.setNeverDespawn();
                    home.spawnEntity(lies);
                }
                home.spawnParticles(ModParticles.DREAM_DUST, owner.getX(), owner.getY() + 0.4, owner.getZ(), 16, 0.3, 0.2, 0.3, 0.02);
                home.playSound(null, owner.getBlockPos(), ModSounds.GUARD_HOME, SoundCategory.BLOCKS, 0.7F, 1.0F);
            }
            this.posts.getOrDefault(p.world, new HashMap<>()).remove(p.pos.asLong());
            this.markDirty();
        }
    }
}
