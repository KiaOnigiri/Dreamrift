package com.windykindy49.dreamrift;

import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;

/** Lets the checks of the chapter of deep sleep, which live beside its code, into the frame of the self-test. */
public final class DevDeepDoor {
    private DevDeepDoor() {
    }

    public static void after(int ticks, Runnable run) {
        DevSelfTest.after(ticks, run);
    }

    /** Goes on as soon as this is so; if it is not after so many ticks, that is a check that has failed. */
    public static void until(String what, int most, BooleanSupplier ready) {
        DevSelfTest.until(what, most, ready);
    }

    /** Waits till all that is within so many chunks of the sleeper is there and moves, however long this machine takes to lay it. */
    public static void there(int chunks) {
        // (a player that nobody plays sends no steps, and the world does not wake about them where they have been put: it is told)
        after(1, () -> player().getServerWorld().getChunkManager().updatePosition(player()));
        until("what is about one there has been laid", 6000, () -> {
            // (meanwhile nothing is forgotten: a server that lays ground more slowly than it ticks would have the sleeper drowned before it is there)
            com.windykindy49.dreamrift.deep.Diver diver = com.windykindy49.dreamrift.deep.Diver.of(player());
            diver.memory = Math.max(diver.memory, diver.most());
            net.minecraft.util.math.BlockPos at = player().getBlockPos();
            for (int x = -chunks; x <= chunks; x++) {
                for (int z = -chunks; z <= chunks; z++) {
                    if (!player().getServerWorld().shouldTickEntity(at.add(x * 16, 0, z * 16))) {
                        return false;
                    }
                }
            }
            return true;
        });
    }

    /** One tick of a body, which nobody plays: it uses what it uses, and what is cooling down cools; and if it may, it goes where it is pushed. */
    public static void lives(ServerPlayerEntity who, boolean goes) {
        net.minecraft.util.math.Vec3d at = who.getPos();
        float yaw = who.getYaw(), pitch = who.getPitch();
        who.age++;
        who.playerTick();
        if (!goes) {
            who.updatePositionAndAngles(at.x, at.y, at.z, yaw, pitch);
        }
    }

    public static void check(String name, BooleanSupplier ok) {
        DevSelfTest.check(name, ok);
    }

    public static ServerPlayerEntity player() {
        return DevSelfTest.p;
    }

    /** The player of the checks has left the game, and comes in again. */
    public static ServerPlayerEntity again(MinecraftServer server) {
        DevSelfTest.p = DevSelfTest.fake(server, "Dreamer");
        return DevSelfTest.p;
    }

    public static ServerPlayerEntity fake(MinecraftServer server, String name) {
        return DevSelfTest.fake(server, name);
    }

    /** All that has stood in the chat of a player of the checks, and all that has stood over their hotbar, by the names of the words; and how often each. */
    private static final java.util.Map<String, Integer> CHAT = new java.util.TreeMap<>(), BAR = new java.util.TreeMap<>();

    /** What the game has put into the chat (or over the hotbar) of a player of the checks since this was last asked. */
    public static java.util.List<String> told(ServerPlayerEntity player) {
        java.util.List<String> all = new java.util.ArrayList<>();
        sent(player, all, new java.util.ArrayList<>());
        return all;
    }

    /** What they have been given to hear and to see since this was last asked: the names of sounds and of what rises or falls about. */
    public static java.util.List<String> heard(ServerPlayerEntity player) {
        java.util.List<String> all = new java.util.ArrayList<>();
        sent(player, new java.util.ArrayList<>(), all);
        return all;
    }

    /** Nobody sits behind a player of the checks, so of the mod's own words to a client nothing is sent to them; of these they are told from now on all the same (as "packet dreamrift:<name>"). */
    public static void listens(ServerPlayerEntity player, String... what) {
        try {
            Object addon = net.fabricmc.fabric.impl.networking.server.ServerNetworkingImpl.getAddon(player.networkHandler);
            java.lang.reflect.Field ways = net.fabricmc.fabric.impl.networking.AbstractChanneledNetworkAddon.class.getDeclaredField("sendableChannels");
            ways.setAccessible(true);
            for (String one : what) {
                @SuppressWarnings("unchecked")
                java.util.Set<net.minecraft.util.Identifier> all = (java.util.Set<net.minecraft.util.Identifier>)ways.get(addon);
                all.add(Dreamrift.id(one));
            }
        } catch (ReflectiveOperationException e) {
            note("cannot listen: " + e);
        }
    }

    /** What lies in somebody's pockets, for the log. */
    public static String pockets(ServerPlayerEntity player) {
        StringBuilder all = new StringBuilder();
        for (int i = 0; i < player.getInventory().size(); i++) {
            net.minecraft.item.ItemStack s = player.getInventory().getStack(i);
            if (!s.isEmpty()) {
                all.append(i).append(": ").append(s.getCount()).append(' ').append(net.minecraft.registry.Registries.ITEM.getId(s.getItem()).getPath()).append("; ");
            }
        }
        return all.toString();
    }

    /** The last sounds somebody was sent, each with the place it came from. */
    public static final java.util.List<String> LAST = new java.util.ArrayList<>();

    /** Both at once; for each of the two asks for all there is. */
    public static void sent(ServerPlayerEntity player, java.util.List<String> said, java.util.List<String> heard) {
        try {
            Object wire = part(player.networkHandler, net.minecraft.server.network.ServerPlayNetworkHandler.class, net.minecraft.network.ClientConnection.class);
            Object pipe = part(wire, net.minecraft.network.ClientConnection.class, io.netty.channel.Channel.class);
            for (Object o; (o = ((io.netty.channel.embedded.EmbeddedChannel)pipe).readOutbound()) != null; ) {
                if (o instanceof net.minecraft.network.packet.s2c.play.GameMessageS2CPacket m) {
                    said.add((m.overlay() ? "over the hotbar: " : "") + m.content().getString());
                    String key = m.content().getContent() instanceof net.minecraft.text.TranslatableTextContent t ? t.getKey() : m.content().getString();
                    if ("chat.type.advancement.task".equals(key) || "chat.type.advancement.goal".equals(key) || "chat.type.advancement.challenge".equals(key)) {
                        key += " " + m.content().getString();
                    }
                    (m.overlay() ? BAR : CHAT).merge(key, 1, Integer::sum);
                } else if (o instanceof net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket m) {
                    heard.add(m.getSound().value().getId().toString());
                    LAST.add(m.getSound().value().getId().getPath() + String.format(java.util.Locale.ROOT, " at %.1f %.1f %.1f", m.getX(), m.getY(), m.getZ()));
                    while (LAST.size() > 60) {
                        LAST.remove(0);
                    }
                } else if (o instanceof net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket m) {
                    heard.add("packet " + m.getChannel());
                } else if (o instanceof net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket m) {
                    heard.add("status " + m.getStatus());
                } else if (o instanceof net.minecraft.network.packet.s2c.play.ParticleS2CPacket m) {
                    heard.add("particles " + m.getParameters().asString());
                }
            }
        } catch (ReflectiveOperationException e) {
            said.add(e.toString());
        }
    }

    /** The chapter says nothing of its own accord: what has stood in the chat in all these sittings somebody has said, and over the hotbar stood only what cannot be done. */
    private static void silent() {
        told(player());
        note("in the chat: " + CHAT);
        note("over the hotbar: " + BAR);
        check("of the deep nothing has stood in the chat but what somebody said", () -> CHAT.keySet().stream().noneMatch(k -> k.contains("dreamrift.deep")));
        CHAT.clear();
        BAR.clear();
    }

    private static Object part(Object of, Class<?> in, Class<?> what) throws ReflectiveOperationException {
        for (java.lang.reflect.Field f : in.getDeclaredFields()) {
            if (what.isAssignableFrom(f.getType()) || f.getType() == what) {
                f.setAccessible(true);
                return f.get(of);
            }
        }
        throw new NoSuchFieldException(what.getName());
    }

    /** What is in a player's pockets and on them lives for so many ticks: nobody at a keyboard does it for the player of the checks. */
    public static void pockets(ServerPlayerEntity player, int ticks) {
        for (int i = 0; i < ticks; i++) {
            player.getInventory().updateItems();
        }
    }

    public static ServerWorld overworld() {
        return DevSelfTest.ow;
    }

    public static int ground() {
        return DevSelfTest.Y;
    }

    public static void night() {
        DevSelfTest.night();
    }

    public static void note(String words) {
        Dreamrift.LOG.info("SELFTEST note: " + words);
    }

    /** Whether only the sittings of this chapter are asked for, without those of the mod itself. */
    static boolean only() {
        return "deep".equals(System.getProperty("dreamrift.selftest"));
    }

    private static boolean quiet;
    private static net.minecraft.nbt.NbtList pockets;
    private static java.util.Map<Long, com.windykindy49.dreamrift.core.Visits.Place> lived;

    static void script(MinecraftServer server, Set<String> skip) {
        boolean any = java.util.stream.Stream.of("d1", "d2", "d3", "d4", "d6", "d7", "d8", "d9", "d10", "d11").anyMatch(s -> !skip.contains(s));
        if (any) {
            // no nightmare comes of itself into what is watched here
            after(1, () -> {
                quiet = com.windykindy49.dreamrift.core.Nightmares.quiet;
                com.windykindy49.dreamrift.core.Nightmares.quiet = true;
            });
        }
        if (any && !only()) {
            // among the sittings of the mod itself these leave everything of the player's as they found it
            after(5, () -> {
                awake();
                pockets = player().getInventory().writeNbt(new net.minecraft.nbt.NbtList());
                lived = new java.util.HashMap<>(com.windykindy49.dreamrift.core.DreamerState.of(player()).places);
            });
        }
        if (!skip.contains("d1")) {
            com.windykindy49.dreamrift.deep.DevDeep1.script(server);
        }
        if (!skip.contains("d2")) {
            com.windykindy49.dreamrift.deep.DevDeep2.script(server);
        }
        if (!skip.contains("d6")) {
            com.windykindy49.dreamrift.deep.DevDeep6.script(server);
        }
        if (!skip.contains("d7")) {
            com.windykindy49.dreamrift.deep.DevDeep7.script(server);
        }
        if (!skip.contains("d8")) {
            com.windykindy49.dreamrift.deep.wakeful.DevDeep8.script(server);
        }
        if (!skip.contains("d9")) {
            com.windykindy49.dreamrift.deep.DevDeep9.script(server);
        }
        if (!skip.contains("d10")) {
            com.windykindy49.dreamrift.deep.DevDeep10.script(server);
        }
        if (!skip.contains("d11")) {
            com.windykindy49.dreamrift.deep.wakeful.DevDeep11.script(server);
        }
        if (!skip.contains("d3")) {
            com.windykindy49.dreamrift.deep.DevDeep3.script(server);
        }
        if (!skip.contains("d4")) {
            com.windykindy49.dreamrift.deep.DevDeep4.script(server);
        }
        if (only() && !skip.contains("d5")) {
            com.windykindy49.dreamrift.deep.DevDeep5.script(server);
        }
        if (only() && !skip.contains("d12")) {
            com.windykindy49.dreamrift.deep.DevDeep12.script(server);
        }
        if (any) {
            after(1, () -> {
                silent();
                com.windykindy49.dreamrift.core.Nightmares.quiet = quiet;
                // what was kept awake for these is let go of: else all of it would be fetched at once whenever this world is opened again
                free(com.windykindy49.dreamrift.deep.Deep.world(server));
            });
        }
        if (any && !only()) {
            after(5, () -> {
                awake();
                player().clearStatusEffects();
                player().getInventory().clear();
                player().getInventory().readNbt(pockets);
                var places = com.windykindy49.dreamrift.core.DreamerState.of(player()).places;
                places.clear();
                places.putAll(lived);
            });
        }
    }

    private static void free(ServerWorld world) {
        for (long c : world.getForcedChunks().toLongArray()) {
            world.setChunkForced(net.minecraft.util.math.ChunkPos.getPackedX(c), net.minecraft.util.math.ChunkPos.getPackedZ(c), false);
        }
    }

    private static void awake() {
        if (com.windykindy49.dreamrift.core.SleepManager.isAsleep(player())) {
            com.windykindy49.dreamrift.core.SleepManager.wake(player(), com.windykindy49.dreamrift.core.SleepManager.Wake.WOKEN, 0.0F, null);
        }
    }

    /** A player, a piece of ground kept awake, and to work. */
    static void quick(MinecraftServer server) {
        ServerWorld ow = DevSelfTest.ow = server.getOverworld();
        ow.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
        ow.getGameRules().get(GameRules.DO_WEATHER_CYCLE).set(false, server);
        com.windykindy49.dreamrift.plane.Nights.forced = 0;
        com.windykindy49.dreamrift.plane.Fair.forced = 0;
        com.windykindy49.dreamrift.plane.Ruins.paused = true;
        com.windykindy49.dreamrift.core.Invasion.paused = true;
        com.windykindy49.dreamrift.plane.Bottles.quiet = true;
        com.windykindy49.dreamrift.core.Inner.forced = 0;
        for (int cz = -4; cz <= 3; cz++) {
            for (int cx = -4; cx <= 3; cx++) {
                ow.setChunkForced(cx, cz, true);
                com.windykindy49.dreamrift.plane.Plane.world(server).setChunkForced(cx, cz, true);
            }
        }
        for (int cz = -1; cz <= 1; cz++) {
            for (int cx = -1; cx <= 1; cx++) {
                ow.getChunk(cx, cz);
            }
        }
        DevSelfTest.Y = ow.getTopY(Heightmap.Type.WORLD_SURFACE, 0, 0);
        DevSelfTest.home = new BlockPos(0, DevSelfTest.Y, 0);
        note("the seed of this world is " + ow.getSeed());
        after(1, () -> {
            try {
                org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
                DevSelfTest.check("mixin audit", true);
            } catch (Throwable e) {
                Dreamrift.LOG.error("audit", e);
                DevSelfTest.check("mixin audit", false);
            }
            DevSelfTest.p = fake(server, "Dreamer");
            DevSelfTest.p.teleport(ow, 0.5, DevSelfTest.Y, 0.5, 0.0F, 0.0F);
        });
        script(server, Set.of(System.getProperty("dreamrift.selftest.skip", "").split(",")));
        com.windykindy49.dreamrift.guard.night.DevNightGuards.script(server, Set.of(System.getProperty("dreamrift.selftest.skip", "").split(",")));
        com.windykindy49.dreamrift.guard.shade.DevShadeGuards.script(server, Set.of(System.getProperty("dreamrift.selftest.skip", "").split(",")));
        com.windykindy49.dreamrift.guard.kept.DevKeptThings.script(server, Set.of(System.getProperty("dreamrift.selftest.skip", "").split(",")));
        com.windykindy49.dreamrift.quiet.DevQuietGuards.script(server, Set.of(System.getProperty("dreamrift.selftest.skip", "").split(",")));
        // (everything tried everywhere by a meddler, only where it is asked for: -Ddreamrift.trial=cbto)
        if (System.getProperty("dreamrift.trial") != null) {
            DevSelfTest5x.script(server);
        }
        after(5, () -> {
            server.getWorlds().forEach(DevDeepDoor::free);
            DevSelfTest.finish();
        });
    }
}
