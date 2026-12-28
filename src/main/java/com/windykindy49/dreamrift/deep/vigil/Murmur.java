package com.windykindy49.dreamrift.deep.vigil;

import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Sleeper;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import com.windykindy49.dreamrift.plane.Nights;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.world.PersistentState;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

/**
 * A word in the ear of the one who sleeps, by a tin on a thread: what the world is to dream of. Once in seven days he hears it: then the weather is such, the moon stands so for a night, or it is a night of falling
 * stars or of whales on the plane. He answers with a murmur; the rest of the answer is in the sky.
 */
public final class Murmur {
    /** What one can say. */
    public static final int CLEAR = 0, RAIN = 1, THUNDER = 2, FULL_MOON = 3, NEW_MOON = 4, STARS = 5, WHALES = 6, ALL = 7;
    /** After how many ticks he hears the same voice again; and for how long the weather holds. */
    public static int RESTS = 168000, WEATHER = 24000;
    private static State state;
    /** On the game of a player, as the server told: which moon stands, or -1, and till when, by the time of the world. */
    public static int shownPhase = -1;
    public static long shownUntil;

    private Murmur() {
    }

    private static final class State extends PersistentState {
        int phase = -1, night;
        long phaseUntil, nightUntil;

        static State read(NbtCompound n) {
            State s = new State();
            s.phase = n.contains("phase") ? n.getInt("phase") : -1;
            s.phaseUntil = n.getLong("phase_until");
            s.night = n.getInt("night");
            s.nightUntil = n.getLong("night_until");
            return s;
        }

        @Override
        public NbtCompound writeNbt(NbtCompound n) {
            n.putInt("phase", this.phase);
            n.putLong("phase_until", this.phaseUntil);
            n.putInt("night", this.night);
            n.putLong("night_until", this.nightUntil);
            return n;
        }
    }

    public static void init() {
        ServerWorldEvents.LOAD.register((server, world) -> {
            if (world.getRegistryKey() == World.OVERWORLD) {
                state = world.getPersistentStateManager().getOrCreate(State::read, State::new, "dreamrift_murmur");
            }
        });
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STOPPED.register(server -> state = null);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (state != null && state.phase >= 0) {
                DeepNet.moon(handler.player, state.phase, state.phaseUntil);
            }
        });
    }

    /** Whether he hears this one now: he has to know the voice, and to have rested from it. */
    public static boolean hears(ServerPlayerEntity player) {
        Diver diver = Diver.peek(player);
        long now = player.getServer().getOverworld().getTime();
        return diver != null && diver.gift(Sleeper.LAYER) && (diver.murmured < 0L || now - diver.murmured >= RESTS || now < diver.murmured);
    }

    /** The tin is held to the mouth: a breath is all there is, or he listens. */
    public static void lifts(ServerPlayerEntity player) {
        if (hears(player)) {
            DeepNet.tin(player);
            player.getWorld().playSound(null, player.getBlockPos(), DeepSounds.SLEEPER_IN, SoundCategory.PLAYERS, 0.35F, 1.3F);
        } else {
            breathes(player);
        }
    }

    private static void breathes(ServerPlayerEntity player) {
        player.getWorld().playSound(null, player.getBlockPos(), DeepSounds.SLEEPER_OUT, SoundCategory.PLAYERS, 0.4F, 1.3F);
        player.sendMessage(Text.translatable("message.dreamrift.deep.tin.breath"), true);
    }

    /** It is said. False if it was not heard. */
    public static boolean says(ServerPlayerEntity player, int what) {
        if (what < 0 || what >= ALL || state == null || !hears(player)) {
            return false;
        }
        MinecraftServer server = player.getServer();
        ServerWorld world = server.getOverworld();
        if (what <= THUNDER && !world.getGameRules().getBoolean(GameRules.DO_WEATHER_CYCLE)) {
            // (where the weather stands still, as whoever keeps the world has wanted it, it would rain for ever)
            breathes(player);
            return false;
        }
        long day = world.getTimeOfDay(), dawn = (day / 24000L + 1L) * 24000L;
        switch (what) {
            case CLEAR -> world.setWeather(WEATHER, 0, false, false);
            case RAIN -> world.setWeather(0, WEATHER, true, false);
            case THUNDER -> world.setWeather(0, WEATHER, true, true);
            case FULL_MOON, NEW_MOON -> {
                state.phase = what == FULL_MOON ? 0 : 4;
                state.phaseUntil = dawn;
                server.getPlayerManager().getPlayerList().forEach(p -> DeepNet.moon(p, state.phase, state.phaseUntil));
            }
            default -> {
                state.night = what == STARS ? Nights.STARFALL : Nights.MIGRATION;
                state.nightUntil = dawn;
            }
        }
        state.markDirty();
        Diver diver = Diver.of(player);
        diver.murmured = world.getTime();
        diver.save();
        player.getWorld().playSound(null, player.getBlockPos(), DeepSounds.TIN_SPEAK, SoundCategory.PLAYERS, 0.8F, 1.0F);
        player.getWorld().playSound(null, player.getBlockPos(), DeepSounds.TIN_ANSWER, SoundCategory.PLAYERS, 0.9F, 1.0F);
        DeepDeeds.give(player, "murmur");
        return true;
    }

    /** Which moon stands at that time by his grace, or -1. Asked in both games: where there is a server it is known from there, elsewhere it has been told. */
    public static int phase(long day) {
        if (state != null) {
            return state.phase >= 0 && day < state.phaseUntil && day >= state.phaseUntil - 24000L ? state.phase : -1;
        }
        return shownPhase >= 0 && day < shownUntil && day >= shownUntil - 24000L ? shownPhase : -1;
    }

    /** What kind of night it is on the plane besides, because he was asked for it: the flags of {@link Nights}. */
    public static int night(MinecraftServer server) {
        long day = server.getOverworld().getTimeOfDay();
        return state != null && state.night != 0 && day < state.nightUntil && day >= state.nightUntil - 24000L ? state.night : 0;
    }
}
