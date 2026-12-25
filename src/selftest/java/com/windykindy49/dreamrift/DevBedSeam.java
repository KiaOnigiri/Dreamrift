package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.bed.Bed;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.UnderlightEntity;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.SleepManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** The passages of the chapter «Under the bed», filmed by {@link DevSeam}: in under the bed, out by the crack, the morning, and the child that cries (-Ddreamrift.seam.bed=1). Never shipped. */
final class DevBedSeam {
    private DevBedSeam() {
    }

    static void scenes() {
        DevSeam.add("a_home", 60, false, DevSeam::home);
        DevSeam.add("b_sleep", 260, false, DevSeam::sleep);
        // (so long that the room is laid out by then, as it is for whoever walks up to the light)
        DevSeam.add("c_before", 300, false, DevBedSeam::before);
        DevSeam.add("d_in", 130, true, v -> crawl(v));
        // (-Ddreamrift.seam.bed=2: from here at once to the morning; =3: only in and out)
        String what = System.getProperty("dreamrift.seam.bed");
        if (!"2".equals(what)) {
            there();
        }
        if ("3".equals(what)) {
            return;
        }
        if (!"2".equals(what)) {
            DevSeam.add("g_in", 230, false, v -> crawl(v));
        }
        DevSeam.add("h_dawn", 170, true, v -> at(v, NightRun.Phase.DAWN, NightRun.DAWN - 8, 0.0F));
        DevSeam.add("i_sleep", 260, false, DevSeam::sleep);
        DevSeam.add("j_in", 230, false, v -> crawl(v));
        DevSeam.add("k_cry", 150, true, v -> at(v, NightRun.Phase.CRY, NightRun.CRYING - 8, 100.0F));
        DevSeam.add("l_sleep", 260, false, DevSeam::sleep);
        DevSeam.add("m_before", 70, false, DevBedSeam::before);
        // struck awake with the edge of the blanket half over one's eyes
        DevSeam.add("n_struck", 80, true, v -> {
            crawl(v);
            in = 8;
            then = () -> SleepManager.wake(v, SleepManager.Wake.DAMAGE, 1.0F, v.getDamageSources().generic());
        });
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (in > 0 && --in == 0) {
                then.run();
            }
        });
    }

    private static void there() {
        // (toys that lie about, by the way: how each of them lies)
        DevSeam.add("e_finds", 60, true, v -> {
            DevBedScenes.run("finds", new String[]{"scene", "finds", "164", "0", "200"}, v, DevBedShots.MADE);
            Vec3d at = Rooms.at(Rooms.plotAt(v.getX()), 173.0, 4.4, 201.4);
            v.networkHandler.requestTeleport(at.x, at.y, at.z, 0.0F, 36.0F);
            v.setNoGravity(true);
        });
        DevSeam.add("f_out", 60, true, v -> {
            v.setNoGravity(false);
            Rooms.leave(v);
        });
    }

    private static int in;
    private static Runnable then;

    /** To the foot of the bed of the dream, looking at it: there is light under it. */
    private static void before(ServerPlayerEntity v) {
        Dreamer d = DreamerState.of(v);
        if (d.count("nightmares_solved") == 0) {
            d.bump("nightmares_solved", 1);
        }
        if (!d.nightmare.isEmpty()) {
            Nightmares.shutOut(v, d);
            d.nightmare = "";
        }
        BlockPos o = DreamWorld.origin(SleepManager.plotOf(d));
        // (the bed stands with its head to the north: one stands beside its foot)
        v.networkHandler.requestTeleport(o.getX() + 2.3, o.getY(), o.getZ() + 1.0, 90.0F, 28.0F);
        Rooms.keep(v.getServer(), SleepManager.plotOf(d), 1200);
        Dreamrift.LOG.info("SEAM bed: open " + Bed.open(d) + ", asleep " + SleepManager.isDreaming(v));
    }

    private static void crawl(ServerPlayerEntity v) {
        Dreamer d = DreamerState.of(v);
        if (!DreamWorld.isDreamWorld(v.getWorld()) || v.getServerWorld().getEntitiesByClass(UnderlightEntity.class, v.getBoundingBox().expand(12.0), e -> true).isEmpty()) {
            before(v);
        }
        Dreamrift.LOG.info("SEAM bed: creeps under it " + Rooms.crawl(v, SleepManager.plotOf(d)));
    }

    private static void at(ServerPlayerEntity v, NightRun.Phase phase, int ticks, float fear) {
        NightRun run = Rooms.run(v);
        Dreamrift.LOG.info("SEAM bed: in the room " + (run != null) + " at " + (run == null ? Vec3d.ZERO : Rooms.local(v.getPos())));
        if (run != null) {
            run.set(phase, ticks, fear);
        }
    }
}
