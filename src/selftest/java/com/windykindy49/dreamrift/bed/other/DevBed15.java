package com.windykindy49.dreamrift.bed.other;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;
import static com.windykindy49.dreamrift.bed.other.DevOther.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.entity.GadgetEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Theme;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;

/** b15: a storm and silence. Thunder of one's own between the flash and the thunder; and somebody without a mouth, who gets into a box. */
public final class DevBed15 {
    private static Visit v;
    private static Storms s;
    private static Hush h;
    private static float fear;
    private static int own, step;
    private static double was;

    private DevBed15() {
    }

    public static void script() {
        visiting(Theme.SPACE, Dread.STORM, 13L);
        after(10, () -> {
            v = visit();
            s = v == null ? null : (Storms)v.fright;
            if (s == null) {
                good("one is in a room where storms are feared", false);
                return;
            }
            hold(ItemStack.EMPTY);
            touch(s.loud().get(0));
            good("in the evening one may try what is loud", s.standing()[1] == 0 && v.fear() == 0.0F);
            v.stand(NightRun.Phase.DARK, 0, 20.0F);
        });
        till("the first flash", () -> s == null || s.standing()[2] <= 2);
        after(1, () -> {
            fear = v.fear();
            note("from the flash to the thunder it is " + s.standing()[3] + " ticks");
        });
        till("the first thunder", () -> s == null || s.standing()[2] > s.standing()[3]);
        after(2, () -> {
            good("after each flash it thunders, and whoever comes with it stands a step nearer", s != null && s.standing()[0] == 1 && v.fear() > fear + 7.0F);
            // a noise when nobody has asked for one
            fear = v.fear();
            touch(s.loud().get(0));
            good("a noise at the wrong time only frightens it", v.fear() > fear + 3.0F && s.standing()[1] == 0);
        });
        till("the second flash", () -> s == null || s.standing()[2] <= 2);
        after(6, () -> {
            fear = v.fear();
            touch(s.loud().get(0));
            good("whoever is louder after the flash and before the thunder has made it their own", s.standing()[1] == 1 && v.fear() < fear);
        });
        till("the time of the second thunder", () -> s == null || s.standing()[2] > s.standing()[3]);
        after(2, () -> good("then he goes a step back", s != null && s.standing()[0] == 0));
        till("the third flash", () -> s == null || s.standing()[2] <= 2);
        after(6, () -> {
            touch(s.loud().get(0));
            good("the same thing twice running he does not believe", s.standing()[1] == 1);
            v.stand(NightRun.Phase.DARK, v.ticks(), 20.0F);
        });
        for (int i = 1; i <= 6; i++) {
            int k = i;
            till("a flash", () -> s == null || v.phase() != NightRun.Phase.DARK || s.standing()[2] <= 2);
            after(6, () -> {
                if (s != null && v.phase() == NightRun.Phase.DARK) {
                    v.stand(NightRun.Phase.DARK, v.ticks(), 20.0F);
                    touch(s.loud().get(k % 3));
                }
            });
            after(4, () -> {
            });
        }
        till("seven times", () -> s == null || v.phase() == NightRun.Phase.DAWN);
        after(2, () -> good("seven thunders of one's own, and he has nothing left to do there", s != null && s.standing()[1] >= Storms.NEED && v.phase() == NightRun.Phase.DAWN));
        till("the morning after the storm", () -> Elsewhere.at(p) == null);
        after(10, () -> good("the storm has been got the better of", knows("bed_dread_storm") && waits(BedItems.GLOW_STAR) == 32));
        // ================================================================ silence
        visiting(Theme.DINOS, Dread.SILENCE, 13L);
        after(10, () -> {
            v = visit();
            h = v == null ? null : (Hush)v.fright;
            if (h == null) {
                good("one is in a room where silence is feared", false);
                return;
            }
            java.util.Set<net.minecraft.util.math.BlockPos> ways = ways(v);
            long close = h.things().stream().filter(g -> Visit.fromBed(local(g).x, local(g).z) < Hush.HEARD).count();
            note(close + " of " + h.things().size() + " within hearing of the bed, the box " + Visit.fromBed(local(h.box()).x, local(h.box()).z) + " from it");
            good("four things that sing, some of them by the bed, and a box a long way off", h.things().size() == 4 && close >= 2 && h.things().stream().allMatch(g -> near(ways, g)) && near(ways, h.box()) && Visit.fromBed(local(h.box()).x, local(h.box()).z) > 30.0);
            v.stand(NightRun.Phase.DARK, 0, 20.0F);
        });
        till("she is by the bed", () -> h == null || h.standing()[0] == 2);
        after(1, () -> fear = v == null ? 0.0F : v.fear());
        after(100, () -> {
            if (h == null) {
                return;
            }
            note("in silence the fear has gone from " + fear + " to " + v.fear());
            good("while nothing sounds the child is more and more afraid, and most of all when she lies on its bed", v.fear() > fear + 6.0F);
            hold(ItemStack.EMPTY);
            touch(h.things().get(0));
            good("whatever sings is wound by hand", h.things().get(0).state() == 1);
            v.stand(NightRun.Phase.DARK, v.ticks(), 30.0F);
            fear = v.fear();
        });
        after(45, () -> good("while it does, the child is calmer", h != null && (v.fear() < fear || h.standing()[0] == 1)));
        till("she lies on it", () -> h == null || h.standing()[0] == 1);
        after(2, () -> good("she goes to what sounds, and lies down on it", h != null && h.things().stream().anyMatch(g -> g.state() == 2)));
        till("she has got up again", () -> h == null || h.standing()[0] != 1);
        after(2, () -> {
            if (h == null) {
                return;
            }
            good("then it is still", h.things().stream().allMatch(g -> g.state() == 0));
            touch(h.box());
            Vec3d a = h.herself().getPos();
            was = a.distanceTo(h.box().getPos());
            v.stand(NightRun.Phase.DARK, v.ticks(), 20.0F);
        });
        after(60, () -> good("the box she goes to as well", h != null && h.herself().getPos().distanceTo(h.box().getPos()) < was - 5.0));
        till("she is in the box", () -> h == null || h.standing()[0] == 3 || h.standing()[0] == 2 && h.standing()[1] == 0);
        after(1, () -> {
            if (h == null) {
                return;
            }
            note("she " + h.standing()[0] + ", the box " + h.standing()[1]);
            good("and climbs into it", h.standing()[0] == 3 && h.standing()[1] == 2);
            touch(h.box());
            good("one shuts the lid on her", h.standing()[0] == 4 && h.standing()[1] == 3);
        });
        after(3, () -> good("and it is morning", h != null && v.phase() == NightRun.Phase.DAWN));
        till("the morning after silence", () -> Elsewhere.at(p) == null);
        after(10, () -> good("silence has been got the better of", knows("bed_dread_silence") && waits(BedItems.PLOUGH) == 1));
        DevBedDoor.after(1, () -> {
        });
    }
}
