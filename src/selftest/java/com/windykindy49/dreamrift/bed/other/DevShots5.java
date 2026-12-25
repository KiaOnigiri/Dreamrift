package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.GadgetEntity;
import com.windykindy49.dreamrift.bed.entity.PaperEntity;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Story;
import com.windykindy49.dreamrift.bed.room.Theme;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;

/** For the pictures of other children's rooms and of the books: sets going what is to be seen there. Gives what is to be waited for, or null. */
public final class DevShots5 {
    private DevShots5() {
    }

    public static BooleanSupplier run(String[] w, ServerPlayerEntity p) {
        int plot = SleepManager.plotOf(DreamerState.of(p));
        switch (w[0]) {
            case "visit" -> {
                NbtCompound r = Elsewhere.tonight(p.getServer(), plot);
                r.putInt("theme", Theme.valueOf(w[1]).ordinal());
                r.putInt("dread", Dread.valueOf(w[2]).ordinal());
                r.putLong("seed", Long.parseLong(w[3]));
                r.putBoolean("done", false);
                Away was = Elsewhere.at(plot, Elsewhere.ROOM);
                if (was != null) {
                    // (another one than that of the picture before)
                    was.ends();
                    if (Elsewhere.at(p) == was) {
                        Elsewhere.home(p);
                    }
                }
                Dreamrift.LOG.info("GALLERY goes: " + Elsewhere.goes(p, plot));
                return () -> Elsewhere.visit(p) != null && !Elsewhere.goes(p);
            }
            case "read" -> {
                Away was = Elsewhere.at(p);
                if (was != null) {
                    was.ends();
                    Elsewhere.home(p);
                }
                Dreamrift.LOG.info("GALLERY reads: " + Elsewhere.reads(p, Integer.parseInt(w[1])));
                return () -> Elsewhere.tale(p) != null && !Elsewhere.goes(p);
            }
            default -> {
                return does(w, p);
            }
        }
    }

    private static BooleanSupplier does(String[] w, ServerPlayerEntity p) {
        Away a = Elsewhere.at(p);
        Visit v = a instanceof Visit x ? x : null;
        switch (w[1]) {
            // away stand <PHASE> <ticks> <fear>
            case "stand" -> a.stand(NightRun.Phase.valueOf(w[2]), Integer.parseInt(w[3]), Float.parseFloat(w[4]));
            case "home" -> Elsewhere.home(p);
            // away drops <tiles>
            case "drops" -> ((Heights)v.fright).drops(Integer.parseInt(w[2]));
            case "heron" -> {
                Heights h = (Heights)v.fright;
                return () -> h.stands()[2] == 2;
            }
            // away deep <blocks>
            case "deep" -> ((Waters)v.fright).fills(Integer.parseInt(w[2]));
            case "pike" -> {
                Waters s = (Waters)v.fright;
                return () -> s.stands()[2] >= 0;
            }
            // away step <n>: how near he stands who comes with the storm
            case "step" -> ((Storms)v.fright).steps(Integer.parseInt(w[2]));
            // away struck <n>: one of the loud things
            case "struck" -> v.fright.used(((Storms)v.fright).loud().get(Integer.parseInt(w[2])), p);
            // away wind <n> (4: the box)
            case "wind" -> {
                Hush h = (Hush)v.fright;
                int n = Integer.parseInt(w[2]);
                h.used(n < h.things().size() ? h.things().get(n) : h.box(), p);
            }
            case "hush" -> {
                Hush h = (Hush)v.fright;
                int s = Integer.parseInt(w[2]);
                return () -> h.standing()[0] == s;
            }
            case "helped" -> {
                p.setStackInHand(net.minecraft.util.Hand.MAIN_HAND, new net.minecraft.item.ItemStack(com.windykindy49.dreamrift.bed.item.BedItems.ERRANDS[v.theme.ordinal()]));
                v.meets(p, p.getMainHandStack());
            }
            case "things" -> {
                StringBuilder b = new StringBuilder();
                for (net.minecraft.entity.Entity e : a.world().getOtherEntities(null, a.box(), e -> e instanceof GadgetEntity || e instanceof PaperEntity || e instanceof com.windykindy49.dreamrift.bed.entity.DreadEntity
                    || e instanceof com.windykindy49.dreamrift.bed.entity.FloatEntity)) {
                    net.minecraft.util.math.Vec3d l = Rooms.local(e.getPos());
                    b.append(e instanceof GadgetEntity g ? g.kind().name() : e instanceof PaperEntity f ? f.kind().name() + f.number : e.getType().getUntranslatedName()).append(String.format(java.util.Locale.ROOT, " %.1f %.1f %.1f; ", l.x, l.y, l.z));
                }
                Dreamrift.LOG.info("GALLERY things " + b);
            }
            // away face <blocks off> <blocks up> [turn]: before whoever has come in the dark, seen from the middle of the room (or so many degrees round)
            case "face" -> {
                com.windykindy49.dreamrift.bed.entity.DreadEntity e = a.world().getEntitiesByClass(com.windykindy49.dreamrift.bed.entity.DreadEntity.class, a.box(), x -> true).get(0);
                net.minecraft.util.math.Vec3d at = switch (v.dread) {
                    case HEIGHT -> e.getPos().add(e.aim().x, e.aim().y, e.aim().z);
                    case WATER -> e.getPos();
                    case STORM -> e.getPos().add(0.0, 13.0, 0.0);
                    case SILENCE -> e.getPos().add(0.0, 4.0, 0.0);
                };
                net.minecraft.util.math.Vec3d to = a.at(80.0, 0.0, 184.0).subtract(at).multiply(1.0, 0.0, 1.0);
                to = (to.length() < 4.0 ? new net.minecraft.util.math.Vec3d(0.8, 0.0, -0.6) : to.normalize()).rotateY(w.length > 4 ? Float.parseFloat(w[4]) * 0.017453292F : 0.0F);
                com.windykindy49.dreamrift.DevBedDoor.looks(p, at.add(to.multiply(Double.parseDouble(w[2]))).add(0.0, Double.parseDouble(w[3]), 0.0), at);
            }
            // away tab <0|1>, away flap <n>|all, away colour <name>|all
            case "tab" -> ((Folded)a).touched(((Folded)a).tab(Integer.parseInt(w[2])), p);
            case "flap" -> {
                Flaps f = (Flaps)a;
                for (int i = 0; i < f.behind().length; i++) {
                    if (f.flap(i) != null && (w[2].equals("all") ? f.behind()[i] >= 1 && f.behind()[i] <= 5 : w[2].equals("paw") ? f.behind()[i] == 9 : Integer.parseInt(w[2]) == i)) {
                        f.touched(f.flap(i), p);
                        if (w[2].equals("paw")) {
                            break;
                        }
                    }
                }
            }
            case "colour" -> {
                Outlines o = (Outlines)a;
                List<String> names = w[2].equals("all") ? o.story.things.keySet().stream().filter(n -> !n.equals("sun") && !n.equals("wolf")).toList() : List.of(w[2]);
                for (String n : names) {
                    Story.Thing t = o.story.things.get(n);
                    o.colours(o.pos(t.spots.get(0)[0], t.spots.get(0)[1], t.spots.get(0)[2]), p);
                }
                return () -> names.stream().allMatch(o::real);
            }
            default -> throw new IllegalArgumentException(w[1]);
        }
        return null;
    }
}
