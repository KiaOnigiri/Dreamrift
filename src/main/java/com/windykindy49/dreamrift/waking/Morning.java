package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.block.SleepBlocks;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.Onirite;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Trials;
import com.windykindy49.dreamrift.forge.ForgeEffects;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import com.windykindy49.dreamrift.registry.ModTags;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.WorldBorderInitializeS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;

/**
 * One false morning. It begins when a dreamer falls asleep in the bed that has the coin under its pillow: the home is looked over and laid out
 * anew in a world of its own while they dream. When they would wake by their own will they come to there and not here, and nobody says so. Their
 * body goes on sleeping in the waking world, with all that is theirs put by. A blow to the body, a bell, leaving the game: any of these wakes one in
 * earnest at once, as it always does.
 *
 * How it ends: one sees through it, and it comes apart at the seams; or one lies down again and gives it up; or the day goes out by itself; or one
 * dies in it. In each case the true waking follows, and it is the same waking it would have been.
 */
public final class Morning {
    static final int LOOKING = 0, READY = 1, RISEN = 2, OVER = 3, SETTLING = 4;
    /** How far about the bed the home is laid out anew, in chunks, if the server shows as far. */
    public static int RADIUS = 10;
    /** How long a false morning lasts if nobody sees through it, in ticks. */
    public static int LASTS = 9600;
    /** How many false mornings one night can have. */
    public static int PER_NIGHT = 2;
    /** One time in so many the second follows straight on the first that was seen through. */
    public static int SECOND_ONE_IN = 2;
    /** How long the light takes to go out of a morning that was not seen through, in ticks. */
    static final int DUSK = 240;
    /** So many chunks about the bed are laid out before the dreamer comes. */
    static final int LAID_READY = 4;
    /** So many chunks are looked at in a tick at the least, and more of them only until so many billionths of a second are gone. */
    private static final int LOOKS = 4;
    private static final long MOMENT = 2500000L;

    private static final Map<UUID, Morning> ALL = new LinkedHashMap<>();
    /** For checks: which kind of morning comes next, whatever has been seen through; and the number all choices are made by. */
    static int forcedKind;
    static long forcedSeed;
    /** And what is wrong with a plain morning, by name. */
    static List<String> forcedOdd = List.of();

    public final UUID owner;
    final HomeShot shot;
    /** The name of the dreamer, for a dream to get wrong. */
    final String name;
    final int kind, tonight;
    final java.util.Random random;
    /** What the dreamer has noticed on other mornings, and how many of those they have seen through. */
    final List<String> seenBefore;
    final int stage;
    /** What they did about the house of late. */
    final DayLog day;
    Scene scene;
    Home home;
    /** How long it took to settle what it is like, in thousandths of a second; and on whose time: not on that of the server's ticks. */
    private long took;
    String by = "";
    private java.util.concurrent.CompletableFuture<Void> work;
    /** For checks: the game waits for that work, and does not look in again a tick later; and the home is looked over in as many ticks on a slow machine as on a quick one. */
    static boolean waits;
    /** For checks: how much of the server's time a whole tick of this chapter took, all together and at the most, in millionths of a second, over so many ticks; coming to the last morning, and
     * going out of one. */
    static long spent, longest, counted, came, left;
    /** By what clock: a check asks how long the server has worked, and not how long it has waited for its turn on a crowded machine. */
    static java.util.function.LongSupplier clock = System::nanoTime;
    /** The ticks that took more than four thousandths of a second, if a check has asked for them. */
    static List<String> slow;
    static String longestAt = "";
    /** The world it is laid out in. */
    ServerWorld into;
    int state = LOOKING, ticks;
    /** Whether its ground has been asked for. */
    private boolean laid;
    /** The time of day this morning begins at. */
    long began;
    private SleepManager.Wake reason = SleepManager.Wake.SELF;
    /** The second morning of the night, made ready while the first goes on. */
    private Morning next;
    /** The friends who have come into it. */
    final List<Guest> guests = new ArrayList<>();
    final List<Odd> odd = new ArrayList<>();
    /** What is changed in those who live by the house before they come into the dream, by who they are in the waking world. */
    private final Map<UUID, List<java.util.function.Consumer<NbtCompound>>> changed = new java.util.HashMap<>();
    /** Who each of them is in the dream. */
    final Map<UUID, UUID> folk = new java.util.HashMap<>();
    Vec3d stood = Vec3d.ZERO;
    /** For how long the dreamer has not taken a step. */
    int still;
    /** Whether the game of the dreamer knows everybody something is wrong with. */
    boolean told;
    /** How near to the house somebody stands in the field ({@link Straw}); and whether the dreamer has been there with them. */
    int straw;
    boolean strawMet;
    /** The check one has learnt in this morning: one a morning. */
    String learnt;
    /** When this morning began the last time: some of them begin anew within themselves, and it is early again. */
    private int since;
    /** What is to be done a moment from now. */
    private final List<Later> later = new ArrayList<>();

    private record Later(int at, java.util.function.Consumer<ServerPlayerEntity> act) {
    }

    private Morning(UUID owner, String name, HomeShot shot, int kind, int tonight, long seed, Dreamer d) {
        this.owner = owner;
        this.name = name;
        this.shot = shot;
        this.kind = kind;
        this.tonight = tonight;
        this.random = new java.util.Random(seed);
        this.seenBefore = WakingData.words(d, "oddities");
        this.stage = WakingData.stage(d);
        this.day = DayLog.peek(owner, d);
        this.straw = Straw.near(d);
    }

    /** For checks: a morning that nobody will ever come to, to try things on. */
    static Morning probe(ServerPlayerEntity player, HomeShot shot, long seed) {
        Morning m = new Morning(player.getUuid(), player.getGameProfile().getName(), shot, 1, 1, seed, DreamerState.of(player));
        m.home = Home.read(shot);
        return m;
    }

    /** For checks: a morning of this kind, laid out for a home as it would be for whoever sleeps there. */
    static Morning laid(ServerPlayerEntity player, HomeShot shot, int kind, long seed) {
        Morning m = new Morning(player.getUuid(), player.getGameProfile().getName(), shot, kind, 1, seed, DreamerState.of(player));
        m.into = WakingWorld.world(player.getServer());
        m.bake();
        return m;
    }

    /** The morning this player is in, or will be in; null if none is meant for them. */
    public static Morning of(UUID player) {
        return ALL.get(player);
    }

    /** The morning this player stands in at this moment, their own or a friend's. */
    static Morning in(ServerPlayerEntity player) {
        if (!WakingWorld.is(player.getWorld())) {
            return null;
        }
        Morning own = ALL.get(player.getUuid());
        if (own != null && own.state == RISEN) {
            return own;
        }
        for (Morning m : ALL.values()) {
            if (m.state == RISEN && m.guest(player.getUuid()) != null) {
                return m;
            }
        }
        return null;
    }

    Guest guest(UUID id) {
        for (Guest g : this.guests) {
            if (g.id.equals(id)) {
                return g;
            }
        }
        return null;
    }

    static List<Morning> all() {
        return new ArrayList<>(ALL.values());
    }

    // ------------------------------------------------------------------------------------------------ before it

    /** A home a false morning can be made of: under the common sky, where beds are for sleeping. */
    static boolean fits(ServerWorld world) {
        return world != null && world.getDimension().bedWorks() && world.getDimension().hasSkyLight() && !world.getDimension().hasCeiling()
            && world.getDimension().effects().equals(net.minecraft.world.dimension.DimensionTypes.OVERWORLD_ID);
    }

    /** Somebody has fallen asleep. If the coin is under this pillow, their home begins to be laid out for the morning. */
    public static void onSleep(ServerPlayerEntity player, Dreamer d) {
        MinecraftServer server = player.getServer();
        drop(server, player.getUuid());
        DayLog.keep(player);
        Hindrance.onSleep(player, d);
        BlockPos bed = BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ);
        if (!Waking.open(d) || !d.viaBed || WakingData.coin(d) != WakingData.UNDER || !bed.equals(WakingData.coinBed(d)) || !d.bodyWorld.equals(WakingData.coinWorld(d))) {
            return;
        }
        ServerWorld from = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld))), into = WakingWorld.world(server);
        // when all of them have been seen through, a plain one comes as long as the coin lies there: something is always wrong that was not wrong before
        int kind = forcedKind > 0 ? forcedKind : WakingData.stage(d) < Waking.MORNINGS ? WakingData.stage(d) + 1 : 1;
        if (into == null || !fits(from)) {
            return;
        }
        int radius = Math.min(RADIUS, Math.max(2, server.getPlayerManager().getViewDistance()));
        HomeShot shot = new HomeShot(player.getUuid(), from, into, bed, radius, place(into, bed, radius), at -> Waking.mayLookInto(server, d, bed, at));
        ALL.put(player.getUuid(), new Morning(player.getUuid(), player.getGameProfile().getName(), shot, kind, 1, forcedSeed != 0L ? forcedSeed : player.getUuid().getMostSignificantBits() ^ d.sleepStart * 31L, d));
    }

    /** Where in the world of false mornings there is room for this home: on its own spot, or, if something is left there of another, aside from it. */
    private static int place(ServerWorld into, BlockPos bed, int radius) {
        for (int k = 0; k < 64; k++) {
            int shift = (k % 2 == 0 ? k / 2 : -(k + 1) / 2) * WakingWorld.APART;
            ChunkPos middle = new ChunkPos(bed.add(shift, 0, 0));
            boolean free = WakingWorld.clear(into, middle, radius);
            for (Morning m : ALL.values()) {
                for (Morning one = m; one != null; one = one.next) {
                    ChunkPos other = new ChunkPos(one.shot.dreamt(one.shot.bed));
                    free &= Math.abs(other.x - middle.x) > radius + one.shot.radius + 12 || Math.abs(other.z - middle.z) > radius + one.shot.radius + 12;
                }
            }
            if (free) {
                return shift;
            }
        }
        return 64 * WakingWorld.APART;
    }

    private ServerWorld from(MinecraftServer server) {
        return server.getWorld(this.shot.from);
    }

    /**
     * The home has been looked over. What this morning is like is settled aside from the game's own thread: that reads nothing but what was looked at and what the
     * dreamer did by day, and may take as long as it does. Nobody on the server waits for it.
     */
    private void settle(MinecraftServer server) {
        this.into = WakingWorld.world(server);
        this.state = SETTLING;
        this.work = java.util.concurrent.CompletableFuture.runAsync(this::bake, net.minecraft.util.Util.getMainWorkerExecutor());
    }

    private void bake() {
        long t = System.nanoTime();
        this.home = Home.read(this.shot);
        this.scene = switch (this.kind) {
            case 2 -> new DayOff();
            case 3 -> new Yesterday();
            case 4 -> new InsideOut();
            case 5 -> new Nobody();
            case 6 -> new OtherEyes();
            case 7 -> new Table();
            default -> new PlainMorning();
        };
        this.scene.bake(this);
        if (!this.scene.shows()) {
            // (a cellar with a ladder out of it: nobody can go his rounds there.) Then three small things are wrong, as in the first of them, and whoever has seen them is one morning on all the same
            this.changed.clear();
            this.shot.bare();
            this.home = Home.read(this.shot);
            this.scene = new PlainMorning();
            this.scene.bake(this);
        }
        Straw.stands(this);
        this.took = (System.nanoTime() - t) / 1000000L;
        this.by = Thread.currentThread().getName();
    }

    /** If it is settled, the ground of it is laid; and when it lies there, one may come to it. */
    private void settled(MinecraftServer server) {
        ServerWorld into = WakingWorld.world(server);
        if (!this.laid) {
            if (!waits && !this.work.isDone()) {
                return;
            }
            this.work.join();
            this.shot.lay(into, LAID_READY);
            this.laid = true;
            Dreamrift.LOG.debug("A false morning of kind {} was settled in {} ms by {}", this.kind, this.took, this.by);
        }
        if (this.lies(into)) {
            this.state = READY;
        }
    }

    /** Whether the land about the house is there already, and whoever is set down on it goes about. Till then one wakes in earnest: nobody waits for a dream, nor is anybody of it lost on the way. */
    private boolean lies(ServerWorld into) {
        ChunkPos middle = new ChunkPos(this.shot.dreamt(this.shot.bed));
        for (int z = middle.z - 2; z <= middle.z + 2; z++) {
            for (int x = middle.x - 2; x <= middle.x + 2; x++) {
                if (waits) {
                    into.getChunk(x, z);
                }
                if (!into.shouldTickEntity(new BlockPos((x << 4) + 8, 0, (z << 4) + 8))) {
                    return false;
                }
            }
        }
        return true;
    }

    static void tick(MinecraftServer server) {
        if (!TRUE.isEmpty()) {
            TRUE.entrySet().removeIf(e -> {
                ServerPlayerEntity p = server.getPlayerManager().getPlayer(e.getKey());
                if (p != null && server.getTicks() >= e.getValue() && !SleepManager.isAsleep(p)) {
                    crow(p, p.getPos().add(9.0, 2.0, -8.0), 1.0F);
                }
                return p == null || server.getTicks() >= e.getValue();
            });
        }
        for (Morning m : all()) {
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(m.owner);
            if (player == null || !SleepManager.isAsleep(player)) {
                drop(server, m.owner);
                continue;
            }
            try {
                if (m.state == LOOKING && (waits ? m.shot.look(m.from(server), 24, 0L) : m.shot.look(m.from(server), LOOKS, MOMENT))) {
                    m.settle(server);
                } else if (m.state == SETTLING) {
                    m.settled(server);
                } else if (m.state == RISEN) {
                    m.live(server, player);
                }
            } catch (RuntimeException e) {
                // whatever goes wrong in a dream, the dreamer wakes from it with all that is theirs
                Dreamrift.LOG.error("A false morning came apart by itself", e);
                if (m.state == RISEN) {
                    m.leave(player);
                } else {
                    drop(server, m.owner);
                }
            }
        }
    }

    /** A chunk of the waking world is being put away. */
    static void leaves(ServerWorld world, net.minecraft.world.chunk.WorldChunk chunk) {
        for (Morning m : ALL.values()) {
            if ((m.state == READY || m.state == SETTLING) && m.shot.from == world.getRegistryKey()) {
                m.shot.leaves(chunk);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ into it

    /** Called where a dreamer is about to wake. True if they have come to somewhere else instead. */
    public static boolean instead(ServerPlayerEntity player, Dreamer d, SleepManager.Wake reason) {
        Morning m = ALL.get(player.getUuid());
        if (m == null || m.state != READY || !reason.own || !Waking.open(d) || WakingWorld.is(player.getWorld())
            || d.terror != null || Trials.running(d) || d.guestOf != null || !player.isAlive() || player.isSpectator()) {
            return false;
        }
        // (whoever has been a guest of the hotel has left it with this, wherever they come to)
        com.windykindy49.dreamrift.hotel.Hotel.left(player, d, reason);
        m.reason = reason;
        m.rise(player, d, true);
        return true;
    }

    /** What a dreamer has on them when they wake: copies of what lies by the bed, and of what comes with them out of the dream. */
    private static void pockets(ServerPlayerEntity player, Dreamer d, NbtCompound stash) {
        List<ItemStack> crossing = new ArrayList<>();
        net.minecraft.entity.player.PlayerInventory dreamt = new net.minecraft.entity.player.PlayerInventory(player);
        dreamt.readNbt(stash.getList("inventory", NbtElement.COMPOUND_TYPE).copy());
        for (int i = 0; i < dreamt.size(); i++) {
            ItemStack stack = dreamt.getStack(i).copy();
            if (!stack.isEmpty() && !stack.isOf(ModItems.DREAM) && (stack.isIn(ModTags.CROSSES_LAYERS) || stack.isIn(ModTags.PASSES_TO_WAKING) || ForgeEffects.found(stack) || Onirite.carries(player, stack))) {
                if (stack.getItem() instanceof DreamVialItem) {
                    DreamVialItem.endSleep(stack, false, false);
                }
                crossing.add(stack);
            }
        }
        player.getInventory().clear();
        player.getInventory().readNbt(d.realInventory.copy());
        for (ItemStack stack : crossing) {
            if (!player.getInventory().insertStack(stack)) {
                player.dropItem(stack, false);
            }
        }
    }

    private void rise(ServerPlayerEntity player, Dreamer d, boolean first) {
        long t = System.nanoTime();
        MinecraftServer server = player.getServer();
        ServerWorld into = WakingWorld.world(server);
        this.shot.freshen(this.from(server), into);
        NbtCompound data = WakingData.of(d);
        // whatever is half done with the hands is put back into the pockets first, or it would go along
        player.closeHandledScreen();
        if (first) {
            data.put("stash", Stash.take(player));
            // a bad dream one wakes from is a bad dream left, whatever one wakes into
            String nightmare = d.nightmare;
            Nightmares.end(player, d);
            d.nightmare = nightmare;
        }
        Beast.back(player);
        BlockPos bed = this.shot.dreamt(this.shot.bed);
        into.getChunk(bed.getX() >> 4, bed.getZ() >> 4);
        BlockState lies = into.getBlockState(bed);
        Vec3d at = Vec3d.ofBottomCenter(bed).add(0.0, 0.5625, 0.0);
        Vec3d own = this.scene.wakes(this);
        if (own != null) {
            at = own.add(this.shot.shift, 0.0, 0.0);
        } else if (lies.getBlock() instanceof BedBlock) {
            at = BedBlock.findWakeUpPosition(EntityType.PLAYER, into, bed, lies.get(BedBlock.FACING), d.bodyYaw).orElse(at);
        }
        this.state = RISEN;
        WakingBook.been(d, this.kind);
        this.ticks = 0;
        this.opened = -1;
        this.crowed = false;
        this.since = 0;
        this.began = 24000L * (server.getOverworld().getTimeOfDay() / 24000L + 1L);
        WakingWorld.time = this.began;
        into.setRainGradient(0.0F);
        into.setThunderGradient(0.0F);
        into.getWorldBorder().setCenter(0.0, 0.0);
        into.getWorldBorder().setSize(5.9999968E7);
        // (as one wakes in earnest, so one wakes here: there is nothing to tell the one from the other by)
        boolean lay = lies.getBlock() instanceof BedBlock;
        com.windykindy49.dreamrift.core.Passage.AWAKE.send(player, lay ? com.windykindy49.dreamrift.core.Passage.pillow(bed) : null, 0);
        SleepManager.move(player, into, at.x, at.y, at.z, this.scene.looks(this, lay ? com.windykindy49.dreamrift.core.Passage.look(lies) : d.bodyYaw), 0.0F);
        player.fallDistance = 0.0F;
        player.setVelocity(Vec3d.ZERO);
        player.velocityModified = true;
        if (this.scene.pockets()) {
            pockets(player, d, data.getCompound("stash"));
        } else {
            player.getInventory().clear();
        }
        player.setHealth(Math.max(1.0F, Math.min(d.realHealth, player.getMaxHealth())));
        player.getHungerManager().setFoodLevel(d.realFood);
        player.getHungerManager().setSaturationLevel(d.realSaturation);
        player.extinguish();
        this.time(player);
        player.networkHandler.sendPacket(new WorldBorderInitializeS2CPacket(into.getWorldBorder()));
        this.folk.clear();
        this.shot.folk().forEach((id, n) -> {
            if (this.scene.brings(this, id, n)) {
                this.come(into, id, n);
            }
        });
        for (Odd o : this.odd) {
            for (UUID id : o.home) {
                if (this.folk.containsKey(id)) {
                    o.whom.add(this.folk.get(id));
                }
            }
        }
        Net.nightmare(player, false);
        Net.dreamState(player, false, false, this.reason, false);
        this.scene.begin(this, player);
        for (Odd o : this.odd) {
            o.what.begin(this, o, player);
        }
        this.told = WakingNet.morning(player, this);
        Checks.tell(player);
        // under this pillow too there is a coin
        Coin.put(into, bed, player.getUuid(), true);
        SleepBlocks.WindChimes.heard(into, player.getBlockPos());
        into.playSound(null, player.getBlockPos(), ModSounds.WAKE_UP, SoundCategory.PLAYERS, 0.9F, 1.0F);
        came = (System.nanoTime() - t) / 1000L;
        if (System.getProperty("dreamrift.selftest") != null) {
            Dreamrift.LOG.info("SELFTEST note: a false morning of kind " + this.kind + " at " + player.getPos() + ", settled in " + this.took + " ms by " + this.by + ", come to in " + came / 1000L + " ms, wrong in it "
                + this.odd.stream().map(o -> o.what.id).toList());
        }
    }

    /** A friend comes into it: with everything that is theirs put by, as for the one whose morning it is, and copies of it in their hands. */
    void receive(ServerPlayerEntity guest, Vec3d at) {
        Dreamer d = DreamerState.of(guest);
        guest.closeHandledScreen();
        NbtCompound data = WakingData.of(d);
        data.put("stash", Stash.take(guest));
        String nightmare = d.nightmare;
        Nightmares.end(guest, d);
        d.nightmare = nightmare;
        com.windykindy49.dreamrift.core.Passage.AWAKE.send(guest, null, 0);
        SleepManager.move(guest, this.into, at.x, at.y, at.z, guest.getYaw(), 0.0F);
        guest.fallDistance = 0.0F;
        guest.setVelocity(Vec3d.ZERO);
        guest.velocityModified = true;
        pockets(guest, d, data.getCompound("stash"));
        guest.setHealth(Math.max(1.0F, Math.min(d.realHealth, guest.getMaxHealth())));
        guest.getHungerManager().setFoodLevel(d.realFood);
        guest.getHungerManager().setSaturationLevel(d.realSaturation);
        guest.extinguish();
        this.time(guest);
        guest.networkHandler.sendPacket(new WorldBorderInitializeS2CPacket(this.into.getWorldBorder()));
        Net.nightmare(guest, false);
        Net.dreamState(guest, false, false, SleepManager.Wake.SELF, false);
        WakingNet.morning(guest, this);
        Checks.tell(guest);
        this.into.playSound(null, guest.getBlockPos(), ModSounds.WAKE_UP, SoundCategory.PLAYERS, 0.9F, 1.0F);
    }

    /** One of those who live by the house comes into the dream as they were. */
    void come(ServerWorld into, UUID id, NbtCompound n) {
        NbtCompound here = this.shot.here(n);
        this.changed.getOrDefault(id, List.of()).forEach(change -> change.accept(here));
        Entity e = EntityType.getEntityFromNbt(here, into).orElse(null);
        if (e != null) {
            e.addCommandTag(FOLK);
            dressed(e, into);
            this.scene.comes(this, e);
            if (into.spawnEntity(e)) {
                this.folk.put(id, e.getUuid());
            }
        }
    }

    /**
     * A neighbour goes about in what he wears at home. He comes without his mind, and so without his place of work in it: left to itself the game would take his trade
     * from him before one has got out of bed, or find him another by the nearest barrel, and that would be a thing wrong which nobody has counted.
     */
    private static void dressed(Entity e, ServerWorld into) {
        if (!(e instanceof net.minecraft.entity.passive.VillagerEntity one)) {
            return;
        }
        net.minecraft.village.VillagerData as = one.getVillagerData();
        if (as.getProfession() == net.minecraft.village.VillagerProfession.NONE) {
            // the mind of a simpleton looks for no work; to look at he is who he was
            one.setVillagerData(as.withProfession(net.minecraft.village.VillagerProfession.NITWIT));
            one.reinitializeBrain(into);
            one.setVillagerData(as);
        } else if (one.getExperience() == 0) {
            // whoever has traded once stays what he is
            one.setExperience(1);
        }
    }

    /** Something is different about those this oddity is about, from the moment they come. */
    void change(Odd odd, java.util.function.Consumer<NbtCompound> change) {
        for (UUID id : odd.home) {
            this.changed.computeIfAbsent(id, k -> new ArrayList<>()).add(change);
        }
    }

    void change(UUID home, java.util.function.Consumer<NbtCompound> change) {
        this.changed.computeIfAbsent(home, k -> new ArrayList<>()).add(change);
    }

    /** The first of those it is about, if they are there. */
    Entity who(Odd odd, ServerPlayerEntity p) {
        return odd.whom.isEmpty() ? null : p.getServerWorld().getEntity(odd.whom.get(0));
    }

    /** The dreamer has seen what is wrong here. Nothing is said: a stitch shows on it, and a thread sounds, higher for each. */
    void notice(Odd odd, ServerPlayerEntity player) {
        if (odd.seen || this.state != RISEN) {
            return;
        }
        odd.seen = true;
        int n = 0;
        for (Odd o : this.odd) {
            n += o.seen ? 1 : 0;
        }
        WakingData.add(DreamerState.of(player), "oddities", odd.what.id);
        // what one of them has seen is seen for all who are there
        ServerPlayerEntity own = Waking.player(player.getServer(), this.owner);
        for (ServerPlayerEntity one : this.all(player.getServer())) {
            WakingNet.stitch(one, this, odd, n);
        }
        this.scene.noticed(this, odd, own == null ? player : own);
    }

    /** Whoever is in it: the one whose morning it is first, and then the friends. */
    List<ServerPlayerEntity> all(MinecraftServer server) {
        List<ServerPlayerEntity> out = new ArrayList<>();
        ServerPlayerEntity own = Waking.player(server, this.owner);
        if (own != null) {
            out.add(own);
        }
        for (Guest g : this.guests) {
            ServerPlayerEntity one = Waking.player(server, g.id);
            if (one != null && WakingWorld.is(one.getWorld())) {
                out.add(one);
            }
        }
        return out;
    }

    static final String FOLK = "dreamrift.waking_folk";

    // ------------------------------------------------------------------------------------------------ what is done in it by all of them

    /** How long after one's eyes have begun to open the rooster is heard, in ticks; and by how much lower than it should be. */
    static final int CROWS = 12;
    static final float LOWER = 0.944F;
    /** When the morning came before the dreamer's eyes: from that on the server counts, and not from when it sent them there, for one game is there at once and another after five seconds. -1: not yet. */
    private int opened = -1;
    private boolean crowed;

    /** The game of this one says that a morning has come before their eyes: the false one, or the true. */
    static void opens(ServerPlayerEntity player) {
        Guard.opens(player);
        Morning own = ALL.get(player.getUuid());
        if (own != null && own.state == RISEN) {
            own.opened = own.opened < 0 ? own.ticks : own.opened;
        } else if (TRUE.containsKey(player.getUuid())) {
            TRUE.put(player.getUuid(), player.getServer().getTicks() + CROWS);
        }
    }

    /** For how many ticks the dreamer has had the morning before their eyes by now; -1: not yet. Whoever's game says nothing of it has had it from the first. */
    int open(ServerPlayerEntity player) {
        if (this.opened < 0 && (this.ticks > UNSAID || !WakingNet.tells(player))) {
            this.opened = this.ticks > UNSAID ? this.ticks : 0;
        }
        return this.opened < 0 ? -1 : this.ticks - this.opened;
    }

    /** For so long the word of it is waited for. */
    static final int UNSAID = 300;

    /** Something is to be done so many ticks from now, if the morning is still there. */
    void later(int ticks, java.util.function.Consumer<ServerPlayerEntity> act) {
        this.later.add(new Later(this.ticks + ticks, act));
    }

    /** The rooster: half a tone lower than the one that crows in earnest. */
    void crow(ServerPlayerEntity p) {
        Vec3d from = null;
        for (Home.Soul s : this.home.folk("chicken")) {
            Entity e = this.folk.containsKey(s.id()) ? p.getServerWorld().getEntity(this.folk.get(s.id())) : null;
            from = e != null && from == null ? e.getPos() : from;
        }
        crow(p, from != null ? from : Vec3d.ofCenter(this.shot.dreamt(this.shot.bed)).add(9.0, 3.0, -8.0), LOWER);
    }

    static void crow(ServerPlayerEntity p, Vec3d from, float pitch) {
        // it is heard wherever it is, as from the next yard
        Vec3d to = from.subtract(p.getPos());
        Vec3d at = to.length() > 14.0 ? p.getPos().add(to.normalize().multiply(14.0)) : from;
        p.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket(net.minecraft.registry.entry.RegistryEntry.of(WakingThings.ROOSTER), SoundCategory.NEUTRAL, at.x, at.y, at.z, 1.0F, pitch, p.getRandom().nextLong()));
    }

    /**
     * Everything begins anew, though one has not woken: one's eyes close for a moment, and one stands by the bed again, and it is early, and what was
     * broken is whole. The scene is asked to begin from the beginning.
     */
    void again(ServerPlayerEntity player) {
        WakingNet.blink(player, 4);
        this.later(5, p -> {
            this.since = this.ticks;
            this.whole(p.getServerWorld());
            BlockPos bed = this.shot.dreamt(this.shot.bed);
            BlockState lies = p.getServerWorld().getBlockState(bed);
            Vec3d at = Vec3d.ofBottomCenter(bed).add(0.0, 0.5625, 0.0);
            float yaw = DreamerState.of(p).bodyYaw;
            if (lies.getBlock() instanceof BedBlock) {
                at = BedBlock.findWakeUpPosition(EntityType.PLAYER, p.getServerWorld(), bed, lies.get(BedBlock.FACING), yaw).orElse(at);
            }
            p.closeHandledScreen();
            SleepManager.move(p, p.getServerWorld(), at.x, at.y, at.z, yaw, 0.0F);
            p.fallDistance = 0.0F;
            p.setVelocity(Vec3d.ZERO);
            p.velocityModified = true;
            this.time(p);
            this.scene.begin(this, p);
            this.later(CROWS, this::crow);
        });
    }

    /** Puts the house back as the dream laid it out: every block about the rooms that is not what it was. */
    void whole(ServerWorld world) {
        BlockPos lo = this.home.low.add(-6, -3, -6), hi = this.home.high.add(6, 5, 6);
        BlockPos.Mutable q = new BlockPos.Mutable();
        for (BlockPos p : BlockPos.iterate(lo, hi)) {
            BlockState want = this.shot.getBlockState(p), is = world.getBlockState(q.set(p.getX() + this.shot.shift, p.getY(), p.getZ()));
            if (want != is && !HomeShot.ore(want)) {
                world.setBlockState(q, want, net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE | net.minecraft.block.Block.SKIP_DROPS);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ while it lasts

    /** What time it is in this morning: the day goes at its own pace, and when it goes out it goes fast. */
    long timeNow() {
        int dusk = this.ticks - (LASTS - DUSK);
        long t = this.began + this.ticks - this.since;
        return dusk <= 0 ? t : t + (long)((13800.0 - (LASTS - DUSK)) * MathHelper.clamp(dusk / (double)DUSK, 0.0, 1.0));
    }

    void time(ServerPlayerEntity player) {
        player.networkHandler.sendPacket(new WorldTimeUpdateS2CPacket(player.getWorld().getTime(), this.timeNow(), player.getServer().getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE)));
    }

    private void live(MinecraftServer server, ServerPlayerEntity player) {
        if (!WakingWorld.is(player.getWorld())) {
            return;
        }
        this.ticks++;
        WakingWorld.time = this.timeNow();
        if (!this.told && this.ticks % 6 == 3) {
            // whoever has only just come is not found at once; and what is wrong with them is shown by the game of the dreamer, which has to know who they are
            this.told = WakingNet.morning(player, this) || this.ticks > 200;
        }
        if (this.ticks == SECOND_AT) {
            this.second(server, player);
        }
        if (this.next != null && this.next.state == SETTLING) {
            try {
                this.next.settled(server);
            } catch (RuntimeException e) {
                // then there is no second one tonight, and the first goes on
                Dreamrift.LOG.error("A second false morning could not be laid out", e);
                this.next = null;
            }
        }
        for (Later l : new ArrayList<>(this.later)) {
            if (l.at <= this.ticks) {
                this.later.remove(l);
                l.act.accept(player);
                if (this.state != RISEN) {
                    return;
                }
            }
        }
        if (this.ticks % 20 == 0 || this.ticks > LASTS - DUSK && this.ticks % 2 == 0) {
            this.time(player);
        }
        if (player.getY() < player.getWorld().getBottomY() - 8) {
            this.leave(player);
            return;
        }
        if (!this.crowed && this.open(player) >= CROWS) {
            this.crowed = true;
            this.scene.crows(this, player);
        }
        this.rim(player);
        this.still = player.getPos().subtract(this.stood).multiply(1.0, 0.0, 1.0).lengthSquared() < 4.0E-4 ? this.still + 1 : 0;
        this.stood = player.getPos();
        for (Odd o : this.odd) {
            o.what.tick(this, o, player);
        }
        Noticing.tick(this, player, this.still, null);
        Guest.tick(this, server);
        this.scene.tick(this, player);
        if (this.state == RISEN && this.ticks >= LASTS) {
            this.leave(player);
        }
    }

    /** The dream has a rim: beyond what was laid out there is nothing to stand on, and one is turned back before that. */
    void rim(ServerPlayerEntity player) {
        double far = (this.shot.radius - 1) * 16.0, dx = player.getX() - this.shot.shift - this.shot.bed.getX(), dz = player.getZ() - this.shot.bed.getZ();
        if (Math.max(Math.abs(dx), Math.abs(dz)) > far) {
            player.teleport(player.getServerWorld(), player.getX() - Math.signum(dx) * (Math.abs(dx) > far ? 1.5 : 0.0), player.getY(), player.getZ() - Math.signum(dz) * (Math.abs(dz) > far ? 1.5 : 0.0), player.getYaw(), player.getPitch());
        }
    }

    // ------------------------------------------------------------------------------------------------ out of it

    /** The dreamer has seen through it. */
    void seenThrough(ServerPlayerEntity player) {
        if (this.state != RISEN) {
            return;
        }
        Dreamer d = DreamerState.of(player);
        Waking.seenThrough(player, d, this);
        this.all(player.getServer()).forEach(WakingNet::seams);
        Morning then = this.next;
        if (then != null && then.state == READY && then.kind == WakingData.stage(d) + 1) {
            // behind the seams there is another morning, and it is not the true one either
            this.next = null;
            then.reason = this.reason;
            ALL.put(this.owner, then);
            then.rise(player, d, false);
            this.down(player.getServer());
            return;
        }
        this.leave(player);
    }

    /** So long after one has come to it is settled whether another false morning follows on this one; then it is laid out meanwhile. */
    private static final int SECOND_AT = 90;

    private void second(MinecraftServer server, ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        if (this.tonight >= PER_NIGHT || this.kind != WakingData.stage(d) + 1 || this.kind >= Waking.MORNINGS || SECOND_ONE_IN < 1 || this.random.nextInt(SECOND_ONE_IN) != 0) {
            return;
        }
        this.next = new Morning(this.owner, this.name, this.shot.again(place(WakingWorld.world(server), this.shot.bed, this.shot.radius)), this.kind + 1, this.tonight + 1, this.random.nextLong(), d);
        this.next.settle(server);
    }

    /** One comes to for true, wherever one's body is. */
    void leave(ServerPlayerEntity player) {
        if (this.state == OVER) {
            return;
        }
        if (!player.getUuid().equals(this.owner)) {
            Guest.leaves(this, player);
            return;
        }
        SleepManager.Wake why = this.reason;
        this.state = OVER;
        SleepManager.wake(player, why, 0.0F, null);
    }

    /** The first thing in every true waking: what was put by is given back, and the false morning, if there was one, is taken down. */
    public static void onFinish(ServerPlayerEntity player, Dreamer d) {
        Lucid.over(player);
        Guard.ends(player, d);
        Beast.back(player);
        Table.back(player);
        NbtCompound data = WakingData.peek(d);
        if (data.contains("stash", NbtElement.COMPOUND_TYPE)) {
            player.closeHandledScreen();
            Stash.give(player, data.getCompound("stash"));
            data.remove("stash");
            WakingNet.over(player);
        }
        drop(player.getServer(), player.getUuid());
    }

    /** The last thing in every true waking. */
    public static void onWake(ServerPlayerEntity player, Dreamer d, SleepManager.Wake reason) {
        Coin.onWake(player, d);
        Hindrance.onWake(player, d);
        Errand.found(player, d);
        Straw.comes(player, d);
        WakingBook.woke(player, d);
        Checks.tell(player);
        // the true rooster, for whoever has something to tell it from
        long time = player.getServerWorld().getTimeOfDay() % 24000L;
        if (reason.own && Waking.open(d) && WakingData.coin(d) == WakingData.UNDER && (time < 3000L || time > 23200L)) {
            TRUE.put(player.getUuid(), player.getServer().getTicks() + (WakingNet.tells(player) ? UNSAID : CROWS));
        }
    }

    /** Who is to hear the rooster crow in earnest, and when. */
    private static final Map<UUID, Integer> TRUE = new java.util.HashMap<>();


    /** Takes down whatever is made ready or stands for this player. */
    static void drop(MinecraftServer server, UUID owner) {
        Morning m = ALL.remove(owner);
        while (m != null) {
            m.down(server);
            m = m.next;
        }
    }

    private void down(MinecraftServer server) {
        Guest.over(this, server);
        ServerWorld from = this.from(server), into = WakingWorld.world(server);
        if (from != null) {
            this.shot.stop(from);
        }
        if (into == null || this.state == LOOKING || this.state == SETTLING && !this.laid) {
            this.state = OVER;
            return;
        }
        if (this.scene != null) {
            this.scene.end(this);
        }
        this.state = OVER;
        double wide = (this.shot.radius + 2) * 16.0;
        BlockPos bed = this.shot.dreamt(this.shot.bed);
        List<Entity> left = new ArrayList<>();
        for (Entity e : into.iterateEntities()) {
            if (!(e instanceof ServerPlayerEntity) && Math.abs(e.getX() - bed.getX()) < wide && Math.abs(e.getZ() - bed.getZ()) < wide) {
                left.add(e);
            }
        }
        left.forEach(Entity::discard);
        this.shot.lift(into, LAID_READY);
    }

    static void stop() {
        Beast.forget();
        Guard.forget();
        ALL.clear();
        TRUE.clear();
        HomeShot.forget();
    }

    /** Everything within so far of the dreamer. */
    static Box about(ServerPlayerEntity player, double reach) {
        return player.getBoundingBox().expand(reach);
    }
}
