package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Theme;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import net.minecraft.server.network.ServerPlayerEntity;

/** The rooms of other children and the open books for the tours with real games: into one of them, into its dark, out of it with the morning. Never shipped. */
public final class DevOtherTour {
    private DevOtherTour() {
    }

    /** One who has all seven nights behind them: before that the door does not open. */
    public static void knows(ServerPlayerEntity p) {
        Dreamer d = DreamerState.of(p);
        d.memory.putInt("bed_story", NightRun.TOLD);
        d.counters.put("bed_nights", NightRun.TOLD);
    }

    public static void visits(ServerPlayerEntity p, int n) {
        Theme t = Theme.values()[n % Theme.values().length];
        Dread d = Dread.values()[n % Dread.values().length];
        Dreamrift.LOG.info("AFAR TOUR " + p.getEntityName() + " goes to " + t + " with " + d);
        DevShots5.run(new String[]{"visit", t.name(), d.name(), String.valueOf(7932 + n)}, p);
    }

    public static void reads(ServerPlayerEntity p, int which) {
        DevShots5.run(new String[]{"read", String.valueOf(which)}, p);
    }

    public static boolean there(ServerPlayerEntity p) {
        Away a = Elsewhere.at(p);
        return a != null && !a.gone() && a.whole() && !Elsewhere.goes(p);
    }

    public static void stands(ServerPlayerEntity p, NightRun.Phase phase, int ticks, float fear) {
        Away a = Elsewhere.at(p);
        if (a == null) {
            Dreamrift.LOG.info("AFAR TOUR " + p.getEntityName() + " is not elsewhere");
            return;
        }
        a.stand(phase, ticks, fear);
    }
}
