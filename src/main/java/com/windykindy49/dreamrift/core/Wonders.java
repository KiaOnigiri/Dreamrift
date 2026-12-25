package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/**
 * The wonders of a dream: what makes it a dream and not a place. A quiet dream of one's own has now and then one great and calm thing about it, far off or under it,
 * that does nothing to anybody (a whale as large as a hill, one's own face asleep on the horizon), and a few small ones: a door that stands without a wall, a way through
 * the air for whoever does not look down, rain that falls upwards.
 *
 * <p>Each has one untruth in it and keeps to it. Nothing says aloud what it is; the book tells of it once it has been met. Which a dream has is drawn when it is built,
 * those the dreamer has not met before going first, and told to everyone who is in that dream. Much of it is only seen, and is then the business of the client;
 * what one can walk on, go through or take is built and kept here.
 */
public final class Wonders {
    public enum Wonder {
        // the great and calm ones: a dream has one of them at most
        WHALE(true), MOON(true), SLEEPER(true), HAND(true), DOOR(true), WALK(true), SHIP(true), TREE(true), OVER(true), TIDE(true),
        // the small ones that are built, or that something comes of
        DOOR_PAIR(false), STAIR_HOME(false), SMALL_HOUSE(false), GREAT_TABLE(false), AIR_WALK(false), WATER_BALL(false), LIGHT_COLUMN(false), BED_FIELD(false), PARLOUR(false),
        SWING(false), MUSIC_FAR(false), RED_THREAD(false), BACK_TURNED(false), PET_SPEAKS(false), CROWD(false), STAR_FELL(false), SNOW_TREE(false),
        // the small ones that are only seen and heard
        FISH_AIR(false), RAIN_UP(false), WORDS(false), PETALS(false), RIPPLE(false), FEATHERS(false), LANTERNS(false), PAPER_BIRDS(false), WAVE_SELF(false), LATE_SHADOW(false),
        DAWN_TWICE(false), MOTH_SHAPE(false), BREATH(false);

        public final boolean giant;
        public final String id;

        Wonder(boolean giant) {
            this.giant = giant;
            this.id = this.name().toLowerCase(Locale.ROOT);
        }

        public Text title() {
            return Text.translatable("wonder.dreamrift." + this.id);
        }
    }

    /** One of them, in one dream: where its middle is, the seed it is drawn by, and whatever else it needs to know. */
    public static final class Active {
        public final Wonder wonder;
        public final BlockPos at;
        public final long seed;
        public final NbtCompound data;
        final Set<UUID> met = new HashSet<>();

        public Active(Wonder wonder, BlockPos at, long seed, NbtCompound data) {
            this.wonder = wonder;
            this.at = at;
            this.seed = seed;
            this.data = data;
        }

        NbtCompound write() {
            NbtCompound out = new NbtCompound();
            out.putString("id", this.wonder.id);
            out.putLong("at", this.at.asLong());
            out.putLong("seed", this.seed);
            out.put("data", this.data);
            return out;
        }

        public static Active read(NbtCompound nbt) {
            for (Wonder w : Wonder.values()) {
                if (w.id.equals(nbt.getString("id"))) {
                    return new Active(w, BlockPos.fromLong(nbt.getLong("at")), nbt.getLong("seed"), nbt.getCompound("data"));
                }
            }
            return null;
        }
    }

    public static final Identifier LIST = Dreamrift.id("wonders"), SEEN = Dreamrift.id("wonder_seen");
    /** How many small ones a dream has at most, how often (in a hundred) a great one, how many dreams the first meeting with one gives. */
    public static int SMALL_MOST = 3;
    public static int GREAT_CHANCE = 65;
    public static int FIRST_GIFT = 3;
    /** Whether dreams have wonders at all: the keeper of a server may say no. */
    public static boolean on = true;
    /** For the tests and the walk: these and no others, for the next dream that is built. */
    public static List<Wonder> forced;

    private static final Map<UUID, List<Active>> LIVE = new HashMap<>();
    /** Whose dream's wonders each player has been told of. */
    private static final Map<UUID, UUID> TOLD = new HashMap<>();

    private Wonders() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Wonders::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            LIVE.clear();
            TOLD.clear();
        });
        // a pet that has come along says something, once, when it is touched
        net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (!world.isClient() && hand == net.minecraft.util.Hand.MAIN_HAND && player instanceof ServerPlayerEntity sp && DreamWorld.isDreamWorld(world) && entity.getCommandTags().contains(DreamLife.PET)) {
                for (Active a : around(sp)) {
                    if (a.wonder == Wonder.PET_SPEAKS && !a.data.getBoolean("said")) {
                        a.data.putBoolean("said", true);
                        sp.sendMessage(Text.translatable("chat.type.text", entity.getDisplayName(), WonderWorks.petWords(sp, DreamerState.of(sp))), false);
                        world.playSound(null, entity.getBlockPos(), ModSounds.WONDER_PET, SoundCategory.NEUTRAL, 0.8F, 1.0F);
                        met(sp, a);
                        return net.minecraft.util.ActionResult.SUCCESS;
                    }
                }
            }
            return net.minecraft.util.ActionResult.PASS;
        });
        ServerPlayNetworking.registerGlobalReceiver(SEEN, (server, player, handler, buf, sender) -> {
            String id = buf.readString(32);
            server.execute(() -> {
                for (Active a : around(player)) {
                    if (a.wonder.id.equals(id)) {
                        met(player, a);
                        return;
                    }
                }
            });
        });
    }

    /** The wonders of the dream this player is in just now. */
    public static List<Active> around(ServerPlayerEntity player) {
        UUID whose = TOLD.get(player.getUuid());
        List<Active> list = whose == null ? null : LIVE.get(whose);
        return list == null ? List.of() : list;
    }

    /** The wonders of the dream of this dreamer, as they were laid. */
    public static List<Active> of(UUID host) {
        return LIVE.getOrDefault(host, List.of());
    }

    // ------------------------------------------------------------------------------------------------ which a dream has

    /** Draws the wonders of a dream that is being built and puts down what of them is built. Returns the angle about the middle that is free after them. */
    static double lay(DreamWorld.Plan plan, ServerPlayerEntity player, Dreamer d, BlockPos o, List<BlockPos> centre, double free) {
        LIVE.remove(player.getUuid());
        // (whoever has been told of the wonders of the dream before is told anew)
        TOLD.values().removeIf(player.getUuid()::equals);
        d.memory.remove("wonders_now");
        if (!on || !d.nightmare.isEmpty()) {
            return free;
        }
        NbtCompound known = d.memory.getCompound("wonders");
        int dreams = known.getInt("dreams");
        known.putInt("dreams", dreams + 1);
        d.memory.put("wonders", known);
        Random random = new Random(plan.random.nextLong());
        List<Active> list = new ArrayList<>();
        List<Wonder> want = new ArrayList<>();
        int small = SMALL_MOST;
        if (forced != null) {
            want.addAll(forced);
            small = forced.size();
            forced = null;
        } else {
            // the very first dream has the whale: whoever sees it knows where they are
            if (dreams == 0 || random.nextInt(100) < GREAT_CHANCE) {
                want.add(dreams == 0 ? Wonder.WHALE : drawn(true, known, random));
            }
            List<Wonder> order = new ArrayList<>();
            for (Wonder w : Wonder.values()) {
                if (!w.giant) {
                    order.add(w);
                }
            }
            java.util.Collections.shuffle(order, random);
            order.sort(java.util.Comparator.comparingInt(w -> known.getInt(w.id)));
            want.addAll(order);
            small = dreams == 0 ? 1 : Math.max(1, SMALL_MOST - random.nextInt(2));
        }
        double[] angle = {free};
        WonderWorks.walked = PlayerDreams.reach(plan.world, centre, o);
        try {
            for (Wonder w : want) {
                if (!w.giant && small <= 0) {
                    break;
                }
                Active a = WonderWorks.build(w, plan, player, d, o, centre, angle, random);
                if (a != null) {
                    a.data.putLong("t0", plan.world.getTime());
                    list.add(a);
                    small -= w.giant ? 0 : 1;
                }
            }
        } finally {
            WonderWorks.walked = null;
        }
        if (!list.isEmpty()) {
            LIVE.put(player.getUuid(), list);
            NbtList now = new NbtList();
            list.forEach(a -> now.add(a.write()));
            d.memory.put("wonders_now", now);
        }
        return angle[0];
    }

    /** One of the kind that has been met the least. */
    private static Wonder drawn(boolean giant, NbtCompound known, Random random) {
        List<Wonder> of = new ArrayList<>();
        int least = Integer.MAX_VALUE;
        for (Wonder w : Wonder.values()) {
            if (w.giant == giant) {
                int n = known.getInt(w.id);
                if (n < least) {
                    least = n;
                    of.clear();
                }
                if (n == least) {
                    of.add(w);
                }
            }
        }
        return of.get(random.nextInt(of.size()));
    }

    // ------------------------------------------------------------------------------------------------ while it is dreamt

    private static void tick(MinecraftServer server) {
        ServerWorld dreams = DreamWorld.world(server);
        if (dreams == null) {
            return;
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            UUID whose = null;
            if (player.getWorld() == dreams && SleepManager.isDreaming(player)) {
                Dreamer d = DreamerState.of(player);
                UUID host = d.guestOf != null ? d.guestOf : d.hostType.isEmpty() ? player.getUuid() : null;
                if (host != null && Nightmares.of(host) == null) {
                    if (host.equals(player.getUuid()) && !LIVE.containsKey(host) && d.memory.contains("wonders_now")) {
                        // the server has been started anew in the middle of a sleep
                        List<Active> list = new ArrayList<>();
                        for (net.minecraft.nbt.NbtElement e : d.memory.getList("wonders_now", net.minecraft.nbt.NbtElement.COMPOUND_TYPE)) {
                            Active a = Active.read((NbtCompound)e);
                            if (a != null) {
                                list.add(a);
                            }
                        }
                        LIVE.put(host, list);
                    }
                    whose = LIVE.containsKey(host) ? host : null;
                }
            }
            if (!java.util.Objects.equals(TOLD.get(player.getUuid()), whose)) {
                if (whose == null) {
                    TOLD.remove(player.getUuid());
                    tell(player, List.of());
                } else {
                    TOLD.put(player.getUuid(), whose);
                    tell(player, LIVE.get(whose));
                }
            }
            if (whose != null) {
                for (Active a : LIVE.get(whose)) {
                    WonderWorks.tick(dreams, player, whose, a, server.getTicks());
                }
            }
        }
        if (server.getTicks() % 100 == 0) {
            TOLD.keySet().removeIf(id -> server.getPlayerManager().getPlayer(id) == null);
            LIVE.keySet().removeIf(id -> {
                Dreamer d = DreamerState.peek(server, id);
                return d == null || !d.asleep && !TOLD.containsValue(id);
            });
        }
    }

    static void tell(ServerPlayerEntity player, List<Active> list) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(list.size());
        for (Active a : list) {
            buf.writeNbt(a.write());
        }
        if (player.networkHandler != null && ServerPlayNetworking.canSend(player, LIST)) {
            ServerPlayNetworking.send(player, LIST, buf);
        }
    }

    /** Something about one of them has changed: everyone who is in that dream is told anew. */
    static void changed(MinecraftServer server, UUID host) {
        List<Active> list = LIVE.get(host);
        if (list == null) {
            return;
        }
        Dreamer d = DreamerState.peek(server, host);
        if (d != null) {
            NbtList now = new NbtList();
            list.forEach(a -> now.add(a.write()));
            d.memory.put("wonders_now", now);
        }
        for (Map.Entry<UUID, UUID> e : TOLD.entrySet()) {
            ServerPlayerEntity player = e.getValue().equals(host) ? server.getPlayerManager().getPlayer(e.getKey()) : null;
            if (player != null) {
                tell(player, list);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ having met one

    /** Someone has seen what it is that is odd here, or done it. */
    public static void met(ServerPlayerEntity player, Active a) {
        if (!a.met.add(player.getUuid())) {
            return;
        }
        Dreamer d = DreamerState.of(player);
        NbtCompound known = d.memory.getCompound("wonders");
        int before = known.getInt(a.wonder.id);
        known.putInt(a.wonder.id, before + 1);
        d.memory.put("wonders", known);
        Sonnik.learn(player, "wonders");
        if (before == 0) {
            d.bump("wonders_met", 1);
            player.playSound(ModSounds.WONDER_MET, SoundCategory.PLAYERS, 0.7F, 1.0F);
            ItemStack gift = new ItemStack(ModItems.DREAM, FIRST_GIFT);
            if (!player.getInventory().insertStack(gift)) {
                player.dropItem(gift, false);
            }
            Deeds.wonders(player, count(d));
        }
    }

    /** How high the mist stands under a dream that has a tide, so many ticks after it was built. */
    public static double tide(long time) {
        return WonderWorks.tide(time);
    }

    /** How many kinds this dreamer has met. */
    public static int count(Dreamer d) {
        NbtCompound known = d.memory.getCompound("wonders");
        int n = 0;
        for (Wonder w : Wonder.values()) {
            n += known.getInt(w.id) > 0 ? 1 : 0;
        }
        return n;
    }

    /** What the book says of them to its reader: how many, and which. */
    static Text note(Dreamer d) {
        NbtCompound known = d.memory.getCompound("wonders");
        MutableText names = Text.empty();
        int n = 0;
        for (Wonder w : Wonder.values()) {
            if (known.getInt(w.id) > 0) {
                names.append(n++ == 0 ? Text.empty() : Text.literal(", ")).append(w.title());
            }
        }
        return Text.translatable("sonnik.dreamrift.wonders.note", n, Wonder.values().length, names);
    }
}
