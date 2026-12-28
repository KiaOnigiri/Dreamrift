package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.SpawnReason;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;

/**
 * Time. A minute in a dream is a minute in the waking world. While everybody on the server is dreaming the night runs to its last hour
 * and stays there: dawn waits for the sleepers, and the first to wake by their own will brings the morning. The longer a night is held,
 * the more of the Sleepless come for the bodies.
 */
public final class TimeRules {
    public static final long NIGHTFALL = 12542L;
    /** The last hour before dawn; here a held night stops. */
    public static final long PREDAWN = 22500L;
    /** And here it is day. */
    public static final long DAYBREAK = 23460L;
    public static int SLEEPLESS_EVERY = 2400;
    public static int SLEEPLESS_MOST = 6;
    private static final Map<UUID, Integer> HELD = new HashMap<>();

    /** Whether the night was held back for this sleeper during the sleep they are in: a long night. */
    public static boolean wasLong(UUID sleeper) {
        return HELD.getOrDefault(sleeper, 0) > 0;
    }
    private static boolean holding;

    private TimeRules() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(TimeRules::tick);
    }

    /** True when there is somebody on the server and every one of them is in a dream. */
    public static boolean everybodyDreams(MinecraftServer server) {
        List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
        if (players.isEmpty()) {
            return false;
        }
        for (ServerPlayerEntity p : players) {
            if (!SleepManager.isAsleep(p)) {
                return false;
            }
        }
        return true;
    }

    public static boolean holding() {
        return holding;
    }

    private static void tick(MinecraftServer server) {
        ServerWorld overworld = server.getOverworld();
        boolean nailed = BorrowedNight.tick(server);
        long tod = overworld.getTimeOfDay() % 24000L;
        boolean all = everybodyDreams(server);
        holding = !nailed && all && tod >= PREDAWN && overworld.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE);
        if (holding) {
            overworld.setTimeOfDay(overworld.getTimeOfDay() - tod + PREDAWN);
            if (server.getTicks() % 20 == 0) {
                BorrowedNight.sync(overworld, false);
            }
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (!SleepManager.isDreaming(player)) {
                HELD.remove(player.getUuid());
                continue;
            }
            SleepingBodyEntity body = SleepManager.body(player.getUuid());
            int near = 0;
            boolean stranger = false;
            if (body != null) {
                near = body.getWorld().getEntitiesByClass(SleeplessEntity.class, body.getBoundingBox().expand(28.0), e -> e.isAlive()).size();
                stranger = !body.getWorld().getEntitiesByClass(ServerPlayerEntity.class, body.getBoundingBox().expand(8.0), p -> !p.isSpectator()).isEmpty();
            }
            if (holding) {
                int held = HELD.merge(player.getUuid(), 1, Integer::sum);
                if (held == 1) {
                    Sonnik.learn(player, "long_night");
                }
                // (on Peaceful the Sleepless do not come, as no monster of the waking world does)
                if (held % SLEEPLESS_EVERY == 0 && body != null && near < SLEEPLESS_MOST && body.getWorld().getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL) {
                    summon(body);
                }
            }
            if (server.getTicks() % 10 == 0) {
                Dreamer d = DreamerState.of(player);
                Net.moon(player, (int)tod, holding, near, stranger, (int)(overworld.getTime() - d.sleepStart));
            }
        }
    }

    /** The held night notices who holds it: one of the Sleepless walks out of the dark towards the body. */
    public static SleeplessEntity summon(SleepingBodyEntity body) {
        if (com.windykindy49.dreamrift.hotel.own.Own.is(body.getWorld())) {
            return null;                                                     // round a number of somebody's own there is nothing they could come out of
        }
        if (com.windykindy49.dreamrift.quiet.Quiet.shunned(body.getServer(), body.getOwner())) {
            return null;
        }
        SleeplessEntity s = summon((ServerWorld)body.getWorld(), body.getPos(), 12);
        if (s != null) {
            s.setQuarry(body.getBlockPos());
        }
        return s;
    }

    /** One of the Sleepless comes out of the dark some twenty blocks from here. */
    static SleeplessEntity summon(ServerWorld world, net.minecraft.util.math.Vec3d to, int often) {
        for (int tries = 0; tries < often; tries++) {
            double a = world.random.nextDouble() * Math.PI * 2.0;
            double dist = 18.0 + world.random.nextDouble() * 8.0;
            BlockPos column = BlockPos.ofFloored(to.x + Math.cos(a) * dist, to.y, to.z + Math.sin(a) * dist);
            BlockPos at = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, column);
            if (Math.abs(at.getY() - to.y) > 12.0 || !world.getFluidState(at).isEmpty()) {
                continue;
            }
            SleeplessEntity sleepless = ModEntities.SLEEPLESS.create(world);
            if (sleepless == null) {
                return null;
            }
            sleepless.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, world.random.nextFloat() * 360.0F, 0.0F);
            sleepless.initialize(world, world.getLocalDifficulty(at), SpawnReason.EVENT, null, null);
            sleepless.setPersistent();
            world.spawnEntity(sleepless);
            return sleepless;
        }
        return null;
    }

    /** Called when a dreamer has woken. Whoever wakes by their own will while all were dreaming brings the morning. */
    public static void onWake(MinecraftServer server, ServerPlayerEntity player, SleepManager.Wake reason, boolean everybodyDreamt) {
        HELD.remove(player.getUuid());
        ServerWorld overworld = server.getOverworld();
        long tod = overworld.getTimeOfDay() % 24000L;
        if (reason.own && everybodyDreamt && tod >= NIGHTFALL && !BorrowedNight.nailed(server) && overworld.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE)) {
            overworld.setTimeOfDay(overworld.getTimeOfDay() - tod + 24000L);
            if (overworld.getGameRules().getBoolean(GameRules.DO_WEATHER_CYCLE) && overworld.isRaining()) {
                overworld.setWeather(0, 0, false, false);
            }
        }
    }
}
