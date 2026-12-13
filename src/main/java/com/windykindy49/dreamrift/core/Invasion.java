package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.entity.WanderingNightmareEntity;
import com.windykindy49.dreamrift.item.DreamEssenceItem;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.plane.PlaneLife;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;

/**
 * The invasion of nightmares. Every nightmare that is driven off and not solved, and every villager or pet left to dream badly, is
 * counted for the whole server. When enough have gathered, a Great Nightmare is abroad on the plane and walks from rift to rift.
 * While it lives there are fewer dreams in every dream. It is fought together; whoever struck it has a share when it falls, and the
 * count begins again from nothing. A server may turn invasions off.
 *
 * The Great Nightmare is kept here and not by the ground it stands on: it stands on the plane only while a walker is near enough
 * to see it, and is as strong when it is seen again as it was when it was last left.
 */
public final class Invasion {
    /** What the count has to come to for one to be abroad; a dreamer's own nightmare left unsolved weighs as much as so many bad dreams of villagers and pets. */
    public static final int AT = 12, OWN = 3;
    /** After one has fallen nothing is counted for so long: three days of the waking world. */
    public static final long RESPITE = 72000L;
    public static final float HEALTH = 300.0F;
    /** What every fighter has of it: dreams, trophies, and one time in four an essence of a rare dream. */
    public static final int DREAMS = 32, TROPHIES = 2, ESSENCE_ONE_IN = 4;
    /** Of every five motes of dreams, how many are missing while it is abroad. */
    public static final int FEWER_OF_FIVE = 2;
    /** Its pack: how often another nightmare comes out of its shadow while it hunts (in ticks), and how many at most. */
    public static final int CALLS_EVERY = 300, PACK = 2;
    /** How long it stands with no walker near before it is not there to be seen. */
    public static final int FADES_AFTER = 200;
    /** How near a walker has to be for it to stand on the plane, and how far from a walker it sets out. */
    public static final double SEEN_FROM = 96.0, SETS_OUT_NEAR = 52.0, SETS_OUT_FAR = 70.0;
    /** Whether invasions happen at all: the server says (config, /dreamrift invasion). */
    public static boolean enabled = true;
    /** For the tests: nothing is counted and nothing begins. */
    public static boolean paused;
    private static WanderingNightmareEntity great;

    private Invasion() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Invasion::tick);
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> great = null);
    }

    private static NbtCompound state(MinecraftServer server) {
        return DreamerState.of(server).invasion;
    }

    private static void dirty(MinecraftServer server) {
        DreamerState.of(server).markDirty();
    }

    /** How many nightmares stand unsolved on this server. */
    public static int unsolved(MinecraftServer server) {
        return state(server).getInt("unsolved");
    }

    /** Whether a Great Nightmare is abroad. */
    public static boolean abroad(MinecraftServer server) {
        return server != null && state(server).getBoolean("abroad");
    }

    public static float health(MinecraftServer server) {
        return state(server).getFloat("health");
    }

    /** The Great Nightmare as it stands on the plane now, or null if no one is near enough for it to stand there. */
    public static WanderingNightmareEntity great() {
        return great == null || great.isRemoved() || !great.isAlive() ? null : great;
    }

    /** One more nightmare driven off and not solved, one more sleeper left to dream badly. */
    public static void grow(MinecraftServer server, int by) {
        if (server == null || paused || !enabled || abroad(server) || resting(server)) {
            return;
        }
        state(server).putInt("unsolved", unsolved(server) + by);
        dirty(server);
    }

    /** Whether one has fallen so lately that nothing is counted yet. */
    public static boolean resting(MinecraftServer server) {
        return server.getOverworld().getTime() < state(server).getLong("rest");
    }

    /** A nightmare solved, a sleeper healed: one fewer. */
    public static void shrink(MinecraftServer server, int by) {
        if (server == null || paused || abroad(server)) {
            return;
        }
        state(server).putInt("unsolved", Math.max(0, unsolved(server) - by));
        dirty(server);
    }

    private static List<ServerPlayerEntity> walkers(MinecraftServer server) {
        List<ServerPlayerEntity> out = new ArrayList<>();
        ServerWorld plane = Plane.world(server);
        if (plane != null) {
            for (ServerPlayerEntity p : plane.getPlayers()) {
                if (SleepManager.isAsleep(p) && !p.isSpectator()) {
                    out.add(p);
                }
            }
        }
        return out;
    }

    private static void tick(MinecraftServer server) {
        if (paused || server.getTicks() % 40 != 11) {
            return;
        }
        NbtCompound s = state(server);
        if (!s.getBoolean("abroad")) {
            if (enabled && s.getInt("unsolved") >= AT) {
                begin(server);
            }
            return;
        }
        WanderingNightmareEntity here = great();
        if (here != null) {
            s.putDouble("x", here.getX());
            s.putDouble("z", here.getZ());
            s.putFloat("health", here.getHealth());
            s.putBoolean("placed", true);
            dirty(server);
            return;
        }
        ServerWorld plane = Plane.world(server);
        List<ServerPlayerEntity> walkers = walkers(server);
        if (plane == null || walkers.isEmpty()) {
            return;
        }
        // it is where the sleepers are: if no walker is anywhere near where it was last, it has gone on to where one is
        double x = s.getDouble("x"), z = s.getDouble("z");
        ServerPlayerEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (ServerPlayerEntity p : walkers) {
            double far = (p.getX() - x) * (p.getX() - x) + (p.getZ() - z) * (p.getZ() - z);
            if (far < best) {
                best = far;
                nearest = p;
            }
        }
        if (!s.getBoolean("placed") || best > 320.0 * 320.0) {
            // it comes up in the lower reaches, if anyone walks there; and where the walkers are, if no one does
            List<ServerPlayerEntity> low = new ArrayList<>();
            for (ServerPlayerEntity p : walkers) {
                if (PlaneField.zone(p.getX(), p.getZ()) == 0) {
                    low.add(p);
                }
            }
            List<ServerPlayerEntity> from = low.isEmpty() ? walkers : low;
            ServerPlayerEntity by = from.get(plane.random.nextInt(from.size()));
            BlockPos at = PlaneLife.onStream(plane, by.getX(), by.getZ(), SETS_OUT_NEAR, SETS_OUT_FAR, by.getRandom());
            // (it comes up where it can be come at: not on a stream that lies adrift, unless the walker stands on one too)
            if (at == null || PlaneField.adrift(at.getX(), at.getZ()) && !PlaneField.adrift(by.getBlockX(), by.getBlockZ())) {
                return;
            }
            s.putDouble("x", at.getX() + 0.5);
            s.putDouble("z", at.getZ() + 0.5);
            s.putBoolean("placed", true);
            dirty(server);
            x = at.getX() + 0.5;
            z = at.getZ() + 0.5;
            nearest = by;
            best = (by.getX() - x) * (by.getX() - x) + (by.getZ() - z) * (by.getZ() - z);
        }
        if (best <= SEEN_FROM * SEEN_FROM && plane.isChunkLoaded((int)Math.floor(x) >> 4, (int)Math.floor(z) >> 4)) {
            BlockPos at = PlaneField.nearestWay((int)Math.floor(x), (int)Math.floor(z), 24);
            if (at == null) {
                // the stream it stood on is not there: it sets out anew next time
                s.putBoolean("placed", false);
                return;
            }
            WanderingNightmareEntity beast = ModEntities.WANDERING_NIGHTMARE.create(plane);
            beast.refreshPositionAndAngles(at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5, plane.random.nextFloat() * 360.0F, 0.0F);
            beast.enlarge(s.getFloat("health"));
            plane.spawnEntity(beast);
            great = beast;
            plane.playSound(null, beast.getBlockPos(), ModSounds.GREAT_ROAR, SoundCategory.HOSTILE, 3.0F, 0.8F);
            for (ServerPlayerEntity p : walkers) {
                if (p.squaredDistanceTo(beast) < 128.0 * 128.0) {
                    p.sendMessage(Text.translatable("message.dreamrift.invasion.near").formatted(Formatting.DARK_RED), true);
                }
            }
        }
    }

    private static void begin(MinecraftServer server) {
        NbtCompound s = state(server);
        s.putBoolean("abroad", true);
        s.putFloat("health", HEALTH);
        s.putBoolean("placed", false);
        s.put("fighters", new NbtList());
        dirty(server);
        Dreamrift.LOG.info("Dreamrift: an invasion of nightmares has begun ({} unsolved)", s.getInt("unsolved"));
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            if (SleepManager.isAwakened(p)) {
                p.sendMessage(Text.translatable("message.dreamrift.invasion.begins").formatted(Formatting.DARK_RED), false);
                p.playSound(ModSounds.INVASION_BEGINS, SoundCategory.AMBIENT, 0.9F, 1.0F);
                Sonnik.learn(p, "invasion");
            }
        }
    }

    /** Brings one on at once, whatever the count: for an operator, and for the tests. */
    public static boolean force(MinecraftServer server) {
        if (abroad(server)) {
            return false;
        }
        begin(server);
        return true;
    }

    /** Ends one without a fight: no one has a share. */
    public static void call_off(MinecraftServer server) {
        WanderingNightmareEntity here = great();
        if (here != null) {
            here.discard();
        }
        great = null;
        NbtCompound s = state(server);
        s.putBoolean("abroad", false);
        s.putInt("unsolved", 0);
        s.put("fighters", new NbtList());
        dirty(server);
    }

    /** A dreamer lies down while it is abroad: they are told why their dream is poorer. */
    public static void onSleep(ServerPlayerEntity player) {
        NbtCompound s = state(player.getServer());
        NbtList owed = s.getList("owed", NbtElement.STRING_TYPE);
        if (owed.removeIf(e -> e.asString().equals(player.getUuid().toString()))) {
            // a share kept for one who was not dreaming when it fell
            s.put("owed", owed);
            dirty(player.getServer());
            share(player);
        }
        if (abroad(player.getServer())) {
            player.sendMessage(Text.translatable("message.dreamrift.invasion.abroad").formatted(Formatting.DARK_RED), false);
            Sonnik.learn(player, "invasion");
        }
    }

    /** Whether a mote of dreams that would have hung in a dream is missing from it: of every five, the second and the fourth are, while it is abroad. */
    public static boolean takes(MinecraftServer server, int index) {
        return abroad(server) && index % 5 % 2 == 1 && FEWER_OF_FIVE == 2;
    }

    /** This one has struck it: they have a share when it falls. */
    public static void fought(ServerPlayerEntity player) {
        NbtCompound s = state(player.getServer());
        NbtList fighters = s.getList("fighters", NbtElement.STRING_TYPE);
        String id = player.getUuid().toString();
        for (NbtElement e : fighters) {
            if (e.asString().equals(id)) {
                return;
            }
        }
        fighters.add(NbtString.of(id));
        s.put("fighters", fighters);
        dirty(player.getServer());
    }

    /** No one is near: it is taken off the plane and kept as it is. */
    public static void fade(WanderingNightmareEntity beast) {
        if (beast.getServer() == null) {
            return;
        }
        NbtCompound s = state(beast.getServer());
        s.putDouble("x", beast.getX());
        s.putDouble("z", beast.getZ());
        s.putFloat("health", beast.getHealth());
        dirty(beast.getServer());
        if (great == beast) {
            great = null;
        }
    }

    /** It has gone off the streams and under the plane: it is taken off, and sets out anew, as strong as it was. */
    public static void lost(WanderingNightmareEntity beast) {
        fade(beast);
        if (beast.getServer() != null) {
            state(beast.getServer()).putBoolean("placed", false);
        }
    }

    private static void give(ServerPlayerEntity player, ItemStack stack) {
        if (!player.getInventory().insertStack(stack)) {
            ItemEntity dropped = player.dropItem(stack, false);
            if (dropped != null) {
                dropped.setPickupDelay(0);
                dropped.setNeverDespawn();
            }
        }
    }

    /** The share of one who fought it: into their hands, which are the hands of a dreamer just now. */
    private static void share(ServerPlayerEntity p) {
        Dreamer d = DreamerState.of(p);
        give(p, new ItemStack(ModItems.DREAM, DREAMS));
        give(p, new ItemStack(ModItems.NIGHTMARE_TROPHY, TROPHIES));
        boolean essence = p.getRandom().nextInt(ESSENCE_ONE_IN) == 0;
        if (essence) {
            List<EntityType<?>> rare = new ArrayList<>();
            Registries.ENTITY_TYPE.getEntryList(TagKey.of(RegistryKeys.ENTITY_TYPE, Dreamrift.id("rare_dreams"))).ifPresent(list -> list.forEach(entry -> rare.add(entry.value())));
            give(p, DreamEssenceItem.of(rare.isEmpty() ? EntityType.ENDERMAN : rare.get(p.getRandom().nextInt(rare.size()))));
        }
        d.bump("great_nightmares", 1);
        p.sendMessage(Text.translatable(essence ? "message.dreamrift.invasion.share_essence" : "message.dreamrift.invasion.share", DREAMS, TROPHIES).formatted(Formatting.GOLD), false);
        if (d.known.add("starred.boss.great")) {
            Stars.earn(p, "great");
        }
        Sonnik.learn(p, "invasion");
    }

    /**
     * It has fallen. Everyone who struck it has their share: at once if they are dreaming, and if they have woken or gone, the next time
     * they fall asleep, for dreams are not handed out in the waking world. The count begins again.
     */
    public static void slain(ServerWorld world, WanderingNightmareEntity beast) {
        MinecraftServer server = world.getServer();
        NbtCompound s = state(server);
        List<String> shared = new ArrayList<>();
        NbtList owed = s.getList("owed", NbtElement.STRING_TYPE);
        for (NbtElement e : s.getList("fighters", NbtElement.STRING_TYPE)) {
            ServerPlayerEntity p = server.getPlayerManager().getPlayer(UUID.fromString(e.asString()));
            if (p != null) {
                shared.add(p.getGameProfile().getName());
            }
            if (p != null && SleepManager.isAsleep(p)) {
                share(p);
            } else {
                owed.add(NbtString.of(e.asString()));
            }
        }
        s.put("owed", owed);
        s.putBoolean("abroad", false);
        s.putInt("unsolved", 0);
        s.put("fighters", new NbtList());
        s.putInt("beaten", s.getInt("beaten") + 1);
        s.putLong("rest", server.getOverworld().getTime() + RESPITE);
        dirty(server);
        if (great == beast) {
            great = null;
        }
        world.playSound(null, beast.getBlockPos(), ModSounds.INVASION_ENDS, SoundCategory.HOSTILE, 3.0F, 1.0F);
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            if (SleepManager.isAwakened(p)) {
                p.sendMessage(Text.translatable("message.dreamrift.invasion.ends", String.join(", ", shared)).formatted(Formatting.LIGHT_PURPLE), false);
            }
        }
        Dreamrift.LOG.info("Dreamrift: the Great Nightmare has fallen to {}", shared);
    }
}
