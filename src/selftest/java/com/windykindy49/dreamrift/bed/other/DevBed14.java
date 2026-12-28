package com.windykindy49.dreamrift.bed.other;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;
import static com.windykindy49.dreamrift.bed.other.DevOther.*;

import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.entity.FloatEntity;
import com.windykindy49.dreamrift.bed.entity.GadgetEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Nursery;
import com.windykindy49.dreamrift.bed.room.Theme;
import com.windykindy49.dreamrift.core.SleepManager;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** b14: height and water. The floor that goes and the heron under it, seven pillows; the water that rises and the pike in it, three plugs. */
public final class DevBed14 {
    private static Visit v;
    private static Heights h;
    private static Waters w;
    private static int[] edge;
    private static float fear;
    private static List<GadgetEntity> plugs = List.of();

    private DevBed14() {
    }

    private static int tides() {
        int n = 0;
        for (int y = 0; y < Waters.DEEP; y++) {
            for (int x = 0; x <= Nursery.X1; x += 2) {
                for (int z = Nursery.Z0; z <= Nursery.Z1; z += 2) {
                    n += rooms().getBlockState(v.pos(x, y, z)).isOf(BedBlocks.TIDE) ? 1 : 0;
                }
            }
        }
        return n;
    }

    /** A book lies open by that room as well. */
    @SuppressWarnings("unchecked")
    private static void leftOpen() {
        try {
            java.lang.reflect.Field f = Elsewhere.class.getDeclaredField("PLACES");
            f.setAccessible(true);
            ((Map<Long, Away>)f.get(null)).put((long)Elsewhere.BOOK << 32 | d().home(), Tale.of(server, d().home(), d().sleepStart, 1));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void script() {
        visiting(Theme.CASTLE, Dread.HEIGHT, 13L);
        after(10, () -> {
            v = visit();
            h = v == null ? null : (Heights)v.fright;
            if (h == null) {
                good("one is in a room where height is feared", false);
                return;
            }
            List<GadgetEntity> pillows = gadgets(GadgetEntity.Kind.PILLOW);
            Set<BlockPos> ways = ways(v);
            good("eleven pillows lie about, and one gets to every one", pillows.size() == Heights.PILLOWS && pillows.stream().allMatch(g -> near(ways, g)));
            good("in the evening there is a floor", holes(v) == 0);
            v.stand(NightRun.Phase.DARK, 0, 5.0F);
            h.drops(100000);
        });
        after(10, () -> {
            if (h == null) {
                return;
            }
            int[] s = h.stands();
            Set<BlockPos> ways = ways(v);
            long left = gadgets(GadgetEntity.Kind.PILLOW).stream().filter(g -> near(ways, g)).count();
            note(s[0] + " tiles are gone, " + holes(v) + " blocks of the floor; one gets to " + left + " pillows still");
            good("in the dark most of the floor goes, and narrow ways stay: to the bed, to whoever lives there, to every pillow", s[0] > 120 && left == Heights.PILLOWS && near(ways, v.host())
                && ways.stream().anyMatch(q -> q.getSquaredDistance(v.pos(62, 0, 157)) < 30.0) && ways.stream().anyMatch(q -> q.getSquaredDistance(v.pos(56, 0, 205)) < 40.0));
            int[] hole = h.hole(80, 184);
            there(hole[0], -12.0, hole[1], 0.0F, 0.0F);
            fear = v.fear();
            p.setHealth(20.0F);
        });
        after(3, () -> {
            if (h == null) {
                return;
            }
            Vec3d l = local(p);
            note("whoever has fallen is at " + l + ", fear " + fear + " -> " + v.fear());
            good("whoever falls through the floor comes out from under the ceiling, unhurt, and the child is more afraid", l.y > 55.0 && p.getHealth() == 20.0F && v.fear() > fear + 8.0F);
            // ---- she
            edge = h.edge(80, 184);
            note("a tile with a hole beside it: " + java.util.Arrays.toString(edge));
            there(edge[0], 0.0, edge[1], edge[2], 62.0F);
        });
        till("the heron looks about", () -> h == null || h.stands()[2] == 2);
        till("she has seen who looks down", () -> h == null || h.gone(edge[0], edge[1]));
        after(2, () -> good("the heron takes the tile from under whoever looks down", h != null && h.gone(edge[0], edge[1])));
        // ---- the pillows
        after(5, () -> {
            if (h == null) {
                return;
            }
            edge = h.edge(80, 184);
            there(edge[0], 0.0, edge[1], edge[2], 40.0F);
            hold(ItemStack.EMPTY);
            GadgetEntity one = gadgets(GadgetEntity.Kind.PILLOW).get(0);
            touch(one);
            good("a pillow is picked up", one.isRemoved() && count(BedItems.PILLOW) == 1);
            v.stand(NightRun.Phase.DARK, v.ticks(), 60.0F);
        });
        for (int i = 0; i < 7; i++) {
            after(8, () -> {
                if (h != null && v.phase() == NightRun.Phase.DARK) {
                    there(edge[0], 0.0, edge[1], edge[2], 40.0F);
                    hold(new ItemStack(BedItems.PILLOW));
                    use();
                }
            });
        }
        till("seven pillows have come to lie", () -> h == null || h.stands()[1] >= 7 || v.phase() != NightRun.Phase.DARK);
        after(5, () -> {
            if (h == null) {
                return;
            }
            note("pillows below " + h.stands()[1] + ", fear " + v.fear() + ", " + v.phase());
            good("with seven pillows down there it is no height any more, and it is morning at once", h.stands()[1] >= Heights.NEED && v.phase() == NightRun.Phase.DAWN);
        });
        after(90, () -> good("the floor is there again, all of it", h != null && holes(v) == 0));
        till("the morning after height", () -> Elsewhere.at(p) == null);
        after(10, () -> good("height has been got the better of", knows("bed_dread_height") && Stickers.has(d(), Stickers.of(Theme.CASTLE, Dread.HEIGHT))));
        // ================================================================ water
        visiting(Theme.PIRATES, Dread.WATER, 13L);
        after(10, () -> {
            v = visit();
            w = v == null ? null : (Waters)v.fright;
            if (w == null) {
                good("one is in a room where water is feared", false);
                return;
            }
            Set<BlockPos> ways = ways(v);
            plugs = gadgets(GadgetEntity.Kind.PLUG);
            StringBuilder where = new StringBuilder();
            for (net.minecraft.entity.Entity e : rooms().getOtherEntities(null, v.box(), e -> e instanceof FloatEntity || e instanceof GadgetEntity)) {
                Vec3d l = local(e);
                where.append(e instanceof GadgetEntity g ? g.kind().name() : "FLOAT").append(String.format(java.util.Locale.ROOT, " %.1f %.1f %.1f%s; ", l.x, l.y, l.z, near(ways, e) ? "" : " (nobody gets there)"));
            }
            note("there is " + where);
            good("three plugs, a tap, and two things that float; one gets to all of them", plugs.size() == 3 && plugs.stream().allMatch(g -> near(ways, g)) && gadgets(GadgetEntity.Kind.TAP).size() == 1
                && rooms().getEntitiesByClass(FloatEntity.class, v.box(), e -> near(ways, e)).size() == 2);
            hold(ItemStack.EMPTY);
            touch(plugs.get(0));
            good("dry they sit fast", plugs.get(0).state() == 0);
            v.stand(NightRun.Phase.DARK, 0, 5.0F);
        });
        till("a hand's breadth of water", () -> w == null || w.stands()[0] >= 1);
        after(1, () -> {
            if (w == null) {
                return;
            }
            int n = tides();
            note("water in " + n + " of the places looked at, " + w.stands()[3] + " in all");
            good("the water rises, over all of the floor", n > 1200);
        });
        for (int i = 0; i < Waters.TUGS; i++) {
            after(8, () -> {
                if (w != null) {
                    there(local(plugs.get(0)).x + 1.5, 0.0, local(plugs.get(0)).z, 90.0F, 40.0F);
                    touch(plugs.get(0));
                }
            });
        }
        after(5, () -> good("under water a plug comes out when it has been pulled five times", w != null && plugs.get(0).state() == 2 && w.stands()[1] == 1));
        till("the water is two deep", () -> w == null || w.stands()[0] >= 2);
        after(5, () -> {
            if (w == null) {
                return;
            }
            good("somebody has come to live in it", w.stands()[2] >= 0);
            // one who swims
            p.setHealth(20.0F);
            fear = v.fear();
            there(80.5, 0.6, 184.5, 0.0F, 0.0F);
            LIVE.add(p);
        });
        till("the pike has bitten", () -> w == null || p.getHealth() < 20.0F);
        after(2, () -> {
            if (w == null) {
                return;
            }
            note("health " + p.getHealth() + ", thrown " + p.getVelocity() + ", fear " + fear + " -> " + v.fear());
            good("whoever swims for long is bitten by the pike and thrown out of the water", p.getHealth() < 20.0F && p.getHealth() > 14.0F && p.getVelocity().y > 0.2);
            p.setHealth(20.0F);
            FloatEntity f = rooms().getEntitiesByClass(FloatEntity.class, v.box(), e -> true).get(0);
            Vec3d at = local(f);
            there(at.x, at.y + 0.5, at.z, 0.0F, 0.0F);
            hold(ItemStack.EMPTY);
            touch(f);
            good("what floats one gets into", p.getVehicle() == f);
        });
        after(260, () -> {
            if (w == null) {
                return;
            }
            good("and there he leaves one alone", p.getHealth() == 20.0F && p.hasVehicle());
            LIVE.clear();
            p.stopRiding();
            v.stand(NightRun.Phase.DARK, v.ticks(), 40.0F);
        });
        for (int i = 0; i < Waters.TUGS * 2; i++) {
            int k = i;
            after(8, () -> {
                if (w != null && v.phase() == NightRun.Phase.DARK) {
                    GadgetEntity g = plugs.get(1 + k / Waters.TUGS);
                    there(local(g).x + 1.5, 0.0, local(g).z, 90.0F, 40.0F);
                    touch(g);
                }
            });
        }
        till("the water has run out", () -> w == null || v.phase() == NightRun.Phase.DAWN);
        after(5, () -> good("with the third plug all of it runs out, and it is morning", w != null && w.stands()[1] == 3 && v.phase() == NightRun.Phase.DAWN));
        after(120, () -> good("nothing of it is left", w != null && tides() == 0));
        till("the morning after water", () -> Elsewhere.at(p) == null);
        after(10, () -> good("water has been got the better of", knows("bed_dread_water") && Stickers.has(d(), Stickers.of(Theme.PIRATES, Dread.WATER)) && waits(BedItems.SHIP) == 1));
        // ---- one whom he bites to death, and who has left off in the middle of a book tonight
        visiting(Theme.PIRATES, Dread.WATER, 13L);
        after(10, () -> {
            v = visit();
            w = v == null ? null : (Waters)v.fright;
            if (w == null) {
                good("one is there once more", false);
                return;
            }
            leftOpen();
            v.stand(NightRun.Phase.DARK, 0, 5.0F);
            w.fills(3);
        });
        till("he has come again", () -> w == null || w.stands()[2] >= 0);
        after(5, () -> {
            if (w != null) {
                p.setHealth(1.0F);
                there(80.5, 0.6, 184.5, 0.0F, 0.0F);
                LIVE.add(p);
            }
        });
        till("it was too much", () -> w == null || !SleepManager.isAsleep(p));
        after(1, () -> {
            LIVE.clear();
            note("awake at " + p.getPos() + ", thrown " + p.getVelocity());
            good("whoever is bitten to death there wakes, and is not thrown out of their bed", !SleepManager.isAsleep(p) && p.isAlive() && p.getVelocity().y < 0.5 && Elsewhere.at(d().home(), Elsewhere.ROOM) == null);
        });
    }
}
