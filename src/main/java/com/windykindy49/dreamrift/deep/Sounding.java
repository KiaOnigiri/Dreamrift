package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.deep.entity.AnglerEntity;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.entity.BundleEntity;
import com.windykindy49.dreamrift.deep.entity.PassingEntity;
import com.windykindy49.dreamrift.deep.entity.SparkEntity;
import com.windykindy49.dreamrift.deep.entity.Thrown;
import com.windykindy49.dreamrift.net.Net;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** One calls, and hears what answers: for whoever has called, the living stand out through whatever lies between, those near by first and those farther off after them. */
public final class Sounding {
    /** How far the sounder one holds in one's hand reaches, in blocks, how long one sees by it, and how long it rests after a call, in ticks. */
    public static int HAND = 24, LASTS = 60, RESTS = 100;
    /** So fast the call goes out, in blocks a tick; and so often one is told again, in ticks. */
    private static final double GOES = 2.4;
    private static final int AGAIN = 4, SHOWN = 40;
    public static final int LIVING = 0x9CE0D8, FOE = 0xE07A64, FRIEND = 0xF2E6C0, THING = 0xE8C56A;
    private static final List<Call> CALLS = new ArrayList<>();

    private record Call(UUID who, Vec3d at, double reach, int from, int lasts, boolean things) {
    }

    private Sounding() {
    }

    static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> CALLS.clear());
        ServerTickEvents.END_SERVER_TICK.register(Sounding::tick);
    }

    public static void call(ServerPlayerEntity who, Vec3d at, double reach, int lasts, boolean things) {
        CALLS.removeIf(c -> c.who.equals(who.getUuid()));
        CALLS.add(new Call(who.getUuid(), at, reach, who.getServer().getTicks(), lasts, things));
    }

    /** What answers a call from here within so far, for this one. */
    public static List<Entity> answers(ServerPlayerEntity who, Vec3d at, double reach, boolean things) {
        return who.getWorld().getOtherEntities(who, new net.minecraft.util.math.Box(at, at).expand(reach), e -> !e.isSpectator() && !e.isInvisibleTo(who) && e.getRootVehicle() != who.getRootVehicle()
            && (e instanceof LivingEntity l && l.isAlive() && !(e instanceof ArmorStandEntity) || e instanceof PassingEntity || things && (e instanceof BundleEntity || e instanceof SparkEntity s && !s.bait() || e instanceof net.minecraft.entity.ItemEntity))
            && e.getBoundingBox().getCenter().distanceTo(at) - e.getWidth() / 2.0 <= reach);
    }

    public static int colour(Entity e) {
        return e instanceof PlayerEntity || e instanceof BellEntity ? FRIEND : e instanceof Monster || e instanceof AnglerEntity || e instanceof com.windykindy49.dreamrift.deep.entity.AnchormanEntity || e instanceof PassingEntity ? FOE
            : e instanceof LivingEntity ? LIVING : THING;
    }

    private static void tick(MinecraftServer server) {
        for (Iterator<Call> i = CALLS.iterator(); i.hasNext(); ) {
            Call c = i.next();
            ServerPlayerEntity who = server.getPlayerManager().getPlayer(c.who);
            int t = server.getTicks() - c.from;
            // (each telling holds for two seconds with whoever is told, so the last is that much before the end)
            if (who == null || t > Math.max(1, c.lasts - SHOWN)) {
                i.remove();
                continue;
            }
            if (t % AGAIN != 0) {
                continue;
            }
            List<Integer> ids = new ArrayList<>(), colours = new ArrayList<>();
            for (Entity e : answers(who, c.at, Math.min(c.reach, 3.0 + t * GOES), c.things)) {
                ids.add(e.getId());
                colours.add(colour(e));
            }
            if (!ids.isEmpty() && who.networkHandler != null) {
                Net.outline(who, ids, colours);
            }
        }
    }
}
