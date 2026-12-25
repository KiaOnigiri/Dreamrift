package com.windykindy49.dreamrift.deep.vigil;

import com.windykindy49.dreamrift.deep.net.DeepNet;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.world.GameRules;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

/** What the waking world has of it. If the lid was opened altogether, the next dawn does not know what it wants: it begins, goes back, and begins again. If she folded her wings, a warm wind goes through all the world, once. */
public final class Dawns {
    /** How often the dawn goes back; from when to when it does, in the time of a day. */
    public static int FALSE = 2;
    private static final long FROM = 23250L, TO = 21900L, BACK = 7L;
    /** For how long the wind blows, in ticks. */
    public static final int BLOWS = 560;
    private static State state;

    private Dawns() {
    }

    private static final class State extends PersistentState {
        int left;
        long until;
        boolean back;

        static State read(NbtCompound n) {
            State s = new State();
            s.left = n.getInt("left");
            s.until = n.getLong("until");
            s.back = n.getBoolean("back");
            return s;
        }

        @Override
        public NbtCompound writeNbt(NbtCompound n) {
            n.putInt("left", this.left);
            n.putLong("until", this.until);
            n.putBoolean("back", this.back);
            return n;
        }
    }

    static void init() {
        ServerWorldEvents.LOAD.register((server, world) -> {
            if (world.getRegistryKey() == World.OVERWORLD) {
                state = world.getPersistentStateManager().getOrCreate(State::read, State::new, "dreamrift_dawns");
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> tick(server.getOverworld()));
    }

    /** From now on, for a day: the dawns are not to be relied upon. */
    public static void falter(MinecraftServer server) {
        if (state != null) {
            state.left = FALSE;
            state.back = false;
            state.until = server.getOverworld().getTime() + 48000L;
            state.markDirty();
        }
    }

    public static int left() {
        return state == null ? 0 : state.left;
    }

    /** Lets the time of a world go on by one tick more than it does of itself: back, if it is to go back. */
    public static void tick(ServerWorld world) {
        if (state == null || state.left <= 0 || !world.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE)) {
            return;
        }
        if (world.getTime() > state.until) {
            state.left = 0;
            state.back = false;
            state.markDirty();
            return;
        }
        long day = world.getTimeOfDay() % 24000L;
        if (!state.back && day >= FROM && day < FROM + 400L) {
            state.back = true;
            state.markDirty();
        } else if (state.back) {
            if (day <= TO || day > FROM + 400L) {
                // (slept away, or gone back far enough)
                state.back = false;
                state.left--;
                state.markDirty();
            } else {
                world.setTimeOfDay(world.getTimeOfDay() - 1L - BACK);
                // (the game tells the time once a second; the sun would go back by leaps)
                world.getServer().getPlayerManager().sendToDimension(new WorldTimeUpdateS2CPacket(world.getTime(), world.getTimeOfDay(), true), world.getRegistryKey());
            }
        }
    }

    /** She has folded her wings, and he has sighed. Whoever is awake feels it, wherever they are; and nobody is owed a night's sleep for a while. */
    public static void blows(MinecraftServer server) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            DeepNet.warm(p, BLOWS);
            p.resetStat(Stats.CUSTOM.getOrCreateStat(Stats.TIME_SINCE_REST));
        }
    }
}
