package com.windykindy49.dreamrift.bed.other;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;
import static com.windykindy49.dreamrift.bed.other.DevOther.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.entity.PaperEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.room.Shelves;
import com.windykindy49.dreamrift.bed.room.Story;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** b16: the three open books. The wolf who rides in a slot and sees nobody from the side; the five who hide and the paw; what is only drawn, the wax, the rubber and the sun. */
public final class DevBed16 {
    private static Folded f;
    private static Flaps q;
    private static Outlines o;
    private static int before, had;
    private static int paw = -1;

    private DevBed16() {
    }

    /** One of the pages of an open book on the shelf, or null. */
    static BlockPos page(int which) {
        int[] b = Shelves.BOOKS[which - 1];
        for (BlockPos at : BlockPos.iterate(at(8, b[0], b[1]), at(13, b[0] + 6, b[2]))) {
            if (rooms().getBlockState(at).isOf(BedBlocks.OPEN_PAGE) && rooms().getBlockState(at).get(Mats.BOOK) == which && rooms().getBlockState(at.up()).isAir()) {
                return at.toImmutable();
            }
        }
        return null;
    }

    private static double sq(double a) {
        return a * a;
    }

    /** How high one comes who jumps from something with that much spring. */
    private static double leap(float spring) {
        double y = 0.0, v = 0.42 * spring;
        while (v > 0.0) {
            y += v;
            v = (v - 0.08) * 0.98;
        }
        return y;
    }

    private static void opens(int which) {
        after(5, () -> {
            BlockPos at = page(which);
            if (at == null) {
                good("book " + which + " lies open", false);
                return;
            }
            Vec3d l = com.windykindy49.dreamrift.bed.Rooms.local(Vec3d.ofBottomCenter(at));
            put(p, l.x, l.y + 1.0, l.z, -90.0F, 40.0F);
            bareHand();
            went = System.nanoTime();
            good("a hand on the page of book " + which + " and one is in it", click(at, Direction.UP).isAccepted() && Elsewhere.goes(p));
        });
        comes();
    }

    private static int printed(int x0, int y0, int x1, int y1) {
        int n = 0;
        for (BlockPos at : BlockPos.iterate(f.pos(x0, y0, Story.Z0), f.pos(x1, y1, Story.Z1))) {
            n += rooms().getBlockState(at).isOf(BedBlocks.PRINT) ? 1 : 0;
        }
        return n;
    }

    /** He comes by where one stands, looking so. */
    private static void waitsFor(PaperEntity wolf, float yaw) {
        int[] s = Story.SLOTS[wolf.number];
        double x = (s[0] + s[1]) * 0.5;
        there(x, 0.0, s[2] + 0.5, yaw, 0.0F);
        // (he starts some way off, and comes)
        wolf.setPosition(f.at(Math.max(s[0] + 4.0, x - 11.0), 0.0, s[2] + 0.5));
        wolf.setYaw(-90.0F);
    }

    public static void script() {
        into(8);
        after(30, () -> {
            quiet();
            d().memory.remove("bed_books");
            d().memory.remove("bed_read_sleep");
            d().memory.remove("bed_parcel");
            p.getInventory().clear();
        });
        // ================================================================ the book that folds
        opens(1);
        after(20, () -> {
            f = tale() instanceof Folded x ? x : null;
            if (f == null) {
                good("one is in the book that folds", false);
                return;
            }
            before = printed(Story.LEAF + 1, 0, Story.LEAF * 2 - 1, 12);
            good("one is in a book, and further on the pages lie flat yet", tale().which == 1 && f.riders().size() == Story.SLOTS.length && before < 40);
            there(Story.LEAF - 3.0, 0.0, Story.MID + 0.5, -90.0F, 0.0F);
        });
        after(60, () -> {
            if (f == null) {
                return;
            }
            int now = printed(Story.LEAF + 1, 0, Story.LEAF * 2 - 1, 12);
            note("the second leaf had " + before + " printed places standing, now " + now);
            good("as one comes to a page, what is on it stands up", now > before + 150);
            PaperEntity wolf = f.riders().stream().filter(r -> r.kind() == PaperEntity.Kind.WOLF && r.number != 2).findFirst().orElse(null);
            good("a wolf rides in a slot", wolf != null);
            if (wolf != null) {
                waitsFor(wolf, 0.0F);
                before = wolf.number;
            }
        });
        after(50, () -> {
            if (f == null) {
                return;
            }
            good("he goes by whoever turns their side to him", f.taken(p) == 0 && Math.abs(local(p).z - Story.SLOTS[before][2] - 0.5) < 0.6);
            waitsFor(f.riders().get(before), 90.0F);
        });
        till("he has taken one", () -> f == null || f.taken(p) > 0);
        after(2, () -> {
            if (f == null) {
                return;
            }
            Vec3d l = local(p);
            note("taken back to " + l);
            good("he takes whoever faces him, and one is some pages back, unhurt", f.taken(p) == 1 && p.getHealth() == 20.0F && l.x < Story.SLOTS[before][1]);
            good("over the gap there is nothing", rooms().getBlockState(f.pos((Story.GAP0 + Story.GAP1) / 2, -1, Story.MID)).isAir());
            there(Story.TAB[0] + 2.0, 0.0, Story.TAB[1] + 0.5, 90.0F, 0.0F);
            touch(f.tab(0));
        });
        after(80, () -> {
            if (f == null) {
                return;
            }
            boolean whole = true;
            for (int x = Story.GAP0; x <= Story.GAP1; x++) {
                whole &= rooms().getBlockState(f.pos(x, -1, Story.MID)).isOf(BedBlocks.PRINT);
            }
            good("a tab is pulled, and a bridge unfolds over it", whole);
            there(100.0, 0.0, Story.MID, -90.0F, 0.0F);
        });
        after(60, () -> {
            if (f == null) {
                return;
            }
            int walls = 0, open = 0;
            for (int w : Story.WAVES) {
                for (int z = Story.Z0 + 2; z < Story.Z1 - 1; z++) {
                    boolean stands = rooms().getBlockState(f.pos(w, 1, z)).isOf(BedBlocks.PRINT);
                    walls += stands ? 1 : 0;
                    open += stands ? 0 : 1;
                }
            }
            note("the waves: " + walls + " places shut, " + open + " open");
            good("through each of the waves there is a way", walls > 40 && open >= Story.WAVES.length * 5);
            there(Story.LAST[0] - 2.0, 1.0, Story.LAST[1] + 0.5, -90.0F, 0.0F);
            touch(f.tab(1));
            good("the last tab is the end of it", f.ended());
        });
        till("one looks up from the page", () -> Elsewhere.at(p) == null);
        after(10, () -> {
            note("pages " + count(BedItems.PAGE) + ", bookmarks " + count(BedItems.BOOKMARK) + ", stickers waiting " + waits(BedItems.STICKER));
            good("one is on the shelf again, with three pages, a bookmark, and a sticker to come", inRoom(p) && count(BedItems.PAGE) == 3 && count(BedItems.BOOKMARK) == 1 && Stickers.has(d(), Stickers.BOOK) && waits(BedItems.STICKER) == 1 && deed(p, "read_1")
                && knows("bed_books") && knows("bed_book_1") && knows("bed_pages"));
        });
        // ================================================================ the book with flaps
        opens(2);
        after(20, () -> {
            q = tale() instanceof Flaps x ? x : null;
            if (q == null) {
                good("one is in the book with flaps", false);
                return;
            }
            int friends = 0, paws = 0;
            for (int i = 0; i < q.behind().length; i++) {
                friends += q.behind()[i] >= 1 && q.behind()[i] <= 5 ? 1 : 0;
                paws += q.behind()[i] == 9 ? 1 : 0;
                if (q.behind()[i] == 9 && i < 5) {
                    paw = i;
                }
            }
            java.util.Set<BlockPos> ways = ways(q);
            int can = 0;
            for (int i = 0; i < q.behind().length; i++) {
                can += q.flap(i) != null && near(ways, q.flap(i)) ? 1 : 0;
            }
            note(friends + " hide, " + paws + " paws, one gets to " + can + " flaps");
            good("five hide behind the flaps, and one gets to all of them", friends == 5 && paws == Flaps.STRANGERS && can == q.behind().length - 1 && paw >= 0);
            touch(q.door());
            good("the door is shut yet", q.door().state() == 0);
        });
        for (int k = 1; k <= 2; k++) {
            int who = k;
            after(8, () -> {
                if (q != null) {
                    for (int i = 0; i < q.behind().length; i++) {
                        if (q.behind()[i] == who) {
                            touch(q.flap(i));
                            break;
                        }
                    }
                }
            });
        }
        after(8, () -> {
            if (q == null) {
                return;
            }
            had = q.found();
            touch(q.flap(paw));
            Vec3d by = p.getVelocity();
            int hide = 0;
            for (int b : q.behind()) {
                hide += b >= 1 && b <= 5 ? 1 : 0;
            }
            note("two found: " + had + ", after the paw " + q.found() + ", " + hide + " hide, thrown " + by);
            good("behind a flap where it scratches is a paw: it throws one off, and one of those found hides again", had == 2 && q.found() == 1 && hide == 4 && by.x < -0.8);
        });
        for (int k = 0; k < 6; k++) {
            after(8, () -> {
                if (q != null) {
                    for (int i = 0; i < q.behind().length; i++) {
                        if (q.behind()[i] >= 1 && q.behind()[i] <= 5 && q.flap(i).state() == 0) {
                            touch(q.flap(i));
                            break;
                        }
                    }
                }
            });
        }
        after(10, () -> {
            if (q == null) {
                return;
            }
            good("all five are found, and the door opens", q.found() == Flaps.FRIENDS && q.door().state() == 1);
            there(Story.FRONT + 2.0, 0.0, Story.MID + 0.5, -90.0F, 0.0F);
        });
        till("the end of the second book", () -> Elsewhere.at(p) == null);
        after(10, () -> good("whoever goes in by it has read that one too", Stickers.has(d(), Stickers.BOOK + 1) && deed(p, "read_2") && count(BedItems.PAGE) == 6 && count(BedItems.BOOKMARK) == 2));
        // ================================================================ the book to colour in
        opens(3);
        after(20, () -> {
            o = tale() instanceof Outlines x ? x : null;
            if (o == null) {
                good("one is in the book to colour in", false);
                return;
            }
            bareHand();
            touch(o.wax());
            good("the wax lies at its beginning", count(BedItems.BOOK_WAX) == 1);
            Map<String, Story.Thing> things = o.story.things;
            note("to be coloured: " + things.keySet());
            Story.Thing bridge = things.get("bridge");
            int[] s = bridge.spots.get(bridge.spots.size() / 2);
            BlockPos at = o.pos(s[0], s[1], s[2]);
            good("a bridge that is only drawn bears nobody", rooms().getBlockState(at).isOf(BedBlocks.OUTLINE) && rooms().getBlockState(at).getCollisionShape(rooms(), at).isEmpty());
            good("the wax takes to it", Elsewhere.colours(p, at));
        });
        till("the bridge is coloured", () -> o == null || o.real("bridge"));
        after(3, () -> {
            if (o == null) {
                return;
            }
            List<String> bad = new ArrayList<>();
            for (int[] s : o.story.things.get("bridge").spots) {
                if (!rooms().getBlockState(o.pos(s[0], s[1], s[2])).isOf(BedBlocks.PRINT)) {
                    bad.add(s[0] + " " + s[1] + " " + s[2]);
                }
            }
            good("and then it bears one", bad.isEmpty());
            // one can get everywhere there, if all of it but the wolf is coloured: the way to the sun is found below
            Outlines.WAITS = Math.min(Outlines.WAITS, 200);
        });
        till("the rubber has rubbed it out", () -> o == null || !o.real("bridge"));
        after(3, () -> {
            if (o == null) {
                return;
            }
            good("a rubber comes and rubs it out again", !o.real("bridge"));
            for (String n : o.story.things.keySet()) {
                if (!n.equals("wolf") && !n.equals("sun")) {
                    int[] s = o.story.things.get(n).spots.get(0);
                    Elsewhere.colours(p, o.pos(s[0], s[1], s[2]));
                }
            }
        });
        after(70, () -> {
            if (o == null) {
                return;
            }
            java.util.Set<BlockPos> ways = ways(o);
            // ---- up by the clouds: on to the first from the page, from each to the next in one jump
            int[][] c = Story.CLOUDS;
            StringBuilder how = new StringBuilder();
            boolean up = ways.stream().anyMatch(q -> q.equals(o.pos(c[0][0], c[0][1] + 1, c[0][2])));
            double high = leap(BedBlocks.CLOUD.getJumpVelocityMultiplier());
            for (int i = 1; i < c.length; i++) {
                double gap = Math.hypot(c[i][0] - c[i - 1][0], c[i][2] - c[i - 1][2]) - 2.0 * 4.2;
                int rise = c[i][1] - c[i - 1][1];
                how.append(String.format(java.util.Locale.ROOT, " up %d over %.1f;", rise, gap));
                // (not one over the other, or one would knock one's head on it; and there is time to get across)
                up &= rise <= high - 0.8 && gap > -0.8 && gap < 2.5;
            }
            int[] last = c[c.length - 1];
            double least = 99.0;
            for (int[] s : o.story.things.get("sun").spots) {
                least = Math.min(least, Math.sqrt(sq(s[0] - last[0] - 3.0) + sq(s[1] + 0.5 - last[1] - 2.62) + sq(s[2] - last[2])));
            }
            note("a cloud throws one " + String.format(java.util.Locale.ROOT, "%.2f", high) + " high;" + how + " from the last the sun is " + String.format(java.util.Locale.ROOT, "%.1f", least) + " off; things done: " + o.story.things.keySet().stream().filter(o::real).toList());
            good("with the rest coloured one gets up by the clouds to where the sun can be reached", up && least < 6.5);
            int[] w = o.story.things.get("wolf").spots.get(0);
            Elsewhere.colours(p, o.pos(w[0], w[1], w[2]));
        });
        till("the wolf is coloured", () -> o == null || o.wolf() != null);
        after(3, () -> {
            if (o == null) {
                return;
            }
            good("a wolf who is coloured steps off the page", o.wolf() != null);
            int[] s = o.story.things.get("sun").spots.get(0);
            good("the sun as well", Elsewhere.colours(p, o.pos(s[0], s[1], s[2])));
        });
        till("the end of the third book", () -> Elsewhere.at(p) == null);
        after(10, () -> {
            Outlines.WAITS = 500;
            good("with the sun it is at its end; all three are read", Stickers.has(d(), Stickers.BOOK + 2) && deed(p, "read_3") && deed(p, "read_all") && count(BedItems.PAGE) == 9 && count(BedItems.BOOK_WAX) == 0);
        });
        opens(1);
        after(20, () -> {
            f = tale() instanceof Folded x ? x : null;
            if (f != null) {
                touch(f.tab(1));
            }
        });
        till("the first once more", () -> Elsewhere.at(p) == null);
        after(10, () -> good("a second time in a sleep nothing comes loose", count(BedItems.PAGE) == 9 && count(BedItems.BOOKMARK) == 3));
        DevBedDoor.after(1, () -> {
        });
    }
}
