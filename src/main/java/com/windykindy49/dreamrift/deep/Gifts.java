package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import com.windykindy49.dreamrift.plane.Plane;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The gifts of the deep, one for each layer gone through, and they hold in every dream: one sees twice as far in water and in the dark (that is done on the
 * diver's own screen); once in a sleep one can call to mind the way, and a trail runs to the way out; one falls slowly; one is pushed half as far; and whoever
 * goes softly is not heard.
 */
public final class Gifts {
    /** How long the trail to the way out is there, in ticks, and how fast one falls at most with the gift of the whales, in hundredths of a block a tick. */
    public static int WAY_LASTS = 1200, FALLS_AT = 32;
    /** How far a blow pushes one in a dream with the gift of the Forest, and from how far off what hunts in dreams notices one who sneaks, with the gift of the Silence; in hundredths of what it is without. */
    public static int PUSHED = 50, HEARD = 20;

    private record Trail(List<Vec3d> path, long until) {
    }

    private static final Map<UUID, Trail> TRAILS = new HashMap<>();

    private Gifts() {
    }

    static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> TRAILS.clear());
        ServerTickEvents.END_SERVER_TICK.register(Gifts::tick);
    }

    /** Whether this one sleeps, and has the gift of this layer. */
    private static boolean has(LivingEntity who, int layer) {
        if (!(who instanceof ServerPlayerEntity player) || player.getServer() == null || !SleepManager.isAsleep(player)) {
            return false;
        }
        Diver diver = Diver.peek(player);
        return diver != null && diver.gift(layer);
    }

    /** What is left of a push. */
    public static double pushed(LivingEntity who) {
        return has(who, Anchorage.LAYER) ? PUSHED / 100.0 : 1.0;
    }

    /** Whether one goes so softly that what hunts in dreams does not hear it. */
    public static boolean unheard(LivingEntity who) {
        return who.isSneaking() && has(who, Stillness.LAYER);
    }

    /** Where one leaves the dream one is in: null if it has no way out that is a place. */
    public static Vec3d out(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        if (Deep.is(player.getWorld())) {
            Ocean ocean = Ocean.at(player.getX());
            if (ocean == null) {
                return null;
            }
            // back to the bell if it is down here somewhere, else to the chain it goes by and up along that
            var bells = player.getServerWorld().getEntitiesByClass(com.windykindy49.dreamrift.deep.entity.BellEntity.class, player.getBoundingBox().expand(240.0), b -> !b.isRemoved());
            return bells.isEmpty() ? new Vec3d(ocean.x() + 3.5, Math.min(Deep.SURFACE, player.getY() + 30.0), ocean.z() + 0.5) : bells.get(0).getPos().add(0.0, 2.0, 0.0);
        }
        if (Plane.is(player.getWorld())) {
            BlockPos rift = Plane.ownRift(player.getUuid());
            return rift == null ? null : Vec3d.ofCenter(rift);
        }
        if (DreamWorld.isDreamWorld(player.getWorld())) {
            return Vec3d.ofCenter(DreamWorld.origin(SleepManager.plotOf(d)).up());
        }
        return null;
    }

    /** One calls the way to mind. */
    public static boolean way(ServerPlayerEntity player) {
        Diver diver = Diver.peek(player);
        if (diver == null || !diver.gift(1) || !SleepManager.isAsleep(player)) {
            return false;
        }
        if (diver.wayUsed) {
            player.sendMessage(Text.translatable("message.dreamrift.deep.way.used"), true);
            return false;
        }
        Vec3d to = out(player);
        if (to == null) {
            player.sendMessage(Text.translatable("message.dreamrift.deep.way.none"), true);
            return false;
        }
        diver.wayUsed = true;
        TRAILS.put(player.getUuid(), new Trail(path(player, to), player.getServer().getTicks() + (long)WAY_LASTS));
        player.playSound(DeepSounds.WAY, SoundCategory.PLAYERS, 0.9F, 1.0F);
        DeepNet.state(player, diver);
        return true;
    }

    /** The way there: a soft bow through the air that keeps over the ground. */
    static List<Vec3d> path(ServerPlayerEntity player, Vec3d to) {
        Vec3d from = player.getPos().add(0.0, 1.0, 0.0);
        double far = from.distanceTo(to);
        List<Vec3d> all = new ArrayList<>();
        int n = (int)MathHelper.clamp(far / 1.2, 2.0, 400.0);
        ServerWorld w = player.getServerWorld();
        double y = from.y;
        for (int i = 0; i <= n; i++) {
            double t = (double)i / n, bow = Math.sin(t * Math.PI) * Math.min(8.0, far * 0.08);
            Vec3d side = new Vec3d(-(to.z - from.z), 0.0, to.x - from.x).normalize().multiply(bow * Math.sin(t * 6.0 + from.x) * 0.6);
            Vec3d p = from.lerp(to, t).add(side);
            BlockPos b = BlockPos.ofFloored(p);
            if (Ground.lies(w, b.getX() >> 4, b.getZ() >> 4)) {
                for (int up = 0; up < 6 && !w.getBlockState(b).getCollisionShape(w, b).isEmpty(); up++) {
                    b = b.up();
                }
            }
            y = MathHelper.lerp(0.5, y, Math.max(p.y, b.getY() + 0.4));
            all.add(new Vec3d(p.x, y, p.z));
        }
        return all;
    }

    private static void tick(MinecraftServer server) {
        if (server.getTicks() % 5 == 0 && !TRAILS.isEmpty()) {
            for (var it = TRAILS.entrySet().iterator(); it.hasNext();) {
                var e = it.next();
                ServerPlayerEntity player = server.getPlayerManager().getPlayer(e.getKey());
                Trail trail = e.getValue();
                if (player == null || !SleepManager.isAsleep(player) || server.getTicks() > trail.until || trail.path.get(trail.path.size() - 1).squaredDistanceTo(player.getPos()) < 9.0) {
                    it.remove();
                    continue;
                }
                // it runs on ahead of one, a stretch at a time, from the nearest of it to where one is
                int near = 0;
                double best = Double.MAX_VALUE;
                for (int i = 0; i < trail.path.size(); i++) {
                    double q = trail.path.get(i).squaredDistanceTo(player.getPos());
                    if (q < best) {
                        best = q;
                        near = i;
                    }
                }
                int run = server.getTicks() / 5 % 14;
                for (int i = near + run % 3; i < Math.min(trail.path.size(), near + 34); i += 3) {
                    Vec3d p = trail.path.get(i);
                    player.getServerWorld().spawnParticles(player, DeepThings.TRAIL, true, p.x, p.y, p.z, 1, 0.08, 0.08, 0.08, 0.0);
                }
            }
        }
        // what the whales gave: in a dream one comes down like something let fall into water
        if (server.getTicks() % 10 == 0) {
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                if (Deep.is(player.getWorld()) || !SleepManager.isDreaming(player)) {
                    continue;
                }
                Diver diver = Diver.peek(player);
                if (diver != null && diver.gift(2) && !player.isOnGround() && player.fallDistance > 2.5F && !player.isSneaking() && !player.hasStatusEffect(StatusEffects.SLOW_FALLING)) {
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOW_FALLING, 30, 0, true, false, false));
                    if (player.getVelocity().y < -FALLS_AT / 100.0) {
                        player.setVelocity(player.getVelocity().x, -FALLS_AT / 100.0, player.getVelocity().z);
                        player.velocityModified = true;
                    }
                }
            }
        }
    }
}
