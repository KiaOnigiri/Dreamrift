package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkIn;
import static com.windykindy49.dreamrift.hotel.HotelTests.d;
import static com.windykindy49.dreamrift.hotel.HotelTests.guest;
import static com.windykindy49.dreamrift.hotel.HotelTests.hold;
import static com.windykindy49.dreamrift.hotel.HotelTests.put;
import static com.windykindy49.dreamrift.hotel.HotelTests.record;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import com.windykindy49.dreamrift.hotel.entity.CartEntity;
import com.windykindy49.dreamrift.hotel.entity.HotelCatEntity;
import com.windykindy49.dreamrift.hotel.entity.PapererEntity;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import com.windykindy49.dreamrift.hotel.room.Anchors;
import com.windykindy49.dreamrift.hotel.room.Scares;
import com.windykindy49.dreamrift.hotel.room.Staff;
import com.windykindy49.dreamrift.hotel.room.Untrue;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The staff: how each is announced, what each wants, what it costs to get it wrong, and that whoever keeps the rule comes to no harm. */
final class HotelTest4 {
    private static HotelBot greta;
    private static Room room;
    private static int chance, cats, at;
    private static BlockPos torn;
    private static PapererEntity paper;
    private static float shook;

    private HotelTest4() {
    }

    private static <T extends Entity> T find(EntityType<T> type) {
        List<? extends T> all = HotelTests.hotel().getEntitiesByType(type, e -> e.isAlive() && (room == null || room.space().expand(3.0).contains(e.getPos())));
        return all.isEmpty() ? null : all.get(0);
    }

    private static boolean in(Room r, EntityType<?> type) {
        return !HotelTests.hotel().getEntitiesByType(type, e -> e.isAlive() && r.space().expand(3.0).contains(e.getPos())).isEmpty();
    }

    private static int now() {
        return HotelTests.server.getTicks();
    }

    /** Puts her into a room of this plan, whole and calm, with nothing in the pockets but these. */
    private static void enter(String plan, ItemStack... things) {
        DevSelfTest.night();
        greta.p.closeHandledScreen();
        greta.p.getInventory().clear();
        greta.p.setHealth(20.0F);
        for (ItemStack s : things) {
            greta.p.getInventory().insertStack(s);
        }
        room = put(greta, plan);
    }

    private static void inside(String what, Runnable then) {
        until(what, 60, () -> greta.room() == room);
        after(2, then);
    }

    static void script() {
        after(2, () -> {
            greta = guest("Greta", true);
            chance = Scares.CHANCE;
            Scares.CHANCE = 0;
        });
        checkIn(() -> greta, "Greta");

        // ---- the bellhop, the first time: he only shows how it is
        after(2, () -> enter("bedroom_small", new ItemStack(Items.EMERALD, 5)));
        inside("a room to meet the bellhop in", () -> {
            Staff.send(room, "bellhop", true);
            at = now();
        });
        until("he is heard before he is seen, and comes", 120, () -> find(HotelEntities.BELLHOP) != null);
        after(1, () -> check("not sooner than two seconds after his steps", now() - at >= 42));
        until("he comes up and holds out a hand", 400, () -> find(HotelEntities.BELLHOP) != null && find(HotelEntities.BELLHOP).state() == BellhopEntity.ASKS);
        after(1, () -> {
            at = now();
            check("and there is a chapter about him now, and a line in the rules", Sonnik.knows(d(greta), "hotel_bellhop") && record(greta).met("bellhop"));
            greta.touch(find(HotelEntities.BELLHOP));
            check("with empty pockets he is not to be had", find(HotelEntities.BELLHOP).state() == BellhopEntity.ASKS);
        });
        until("he waits, and then he snatches", 300, () -> find(HotelEntities.BELLHOP) != null && find(HotelEntities.BELLHOP).state() == BellhopEntity.RUNS);
        after(1, () -> {
            check("he has waited seven seconds", Math.abs(now() - at - BellhopEntity.PATIENCE) < 25);
            check("the emeralds are his, for all to see", greta.count(Items.EMERALD) == 0 && find(HotelEntities.BELLHOP).holds().isOf(Items.EMERALD));
        });
        until("the first time he gives them back by himself", 200, () -> {
            greta.gather();
            return greta.count(Items.EMERALD) == 5;
        });

        // ---- the bellhop in earnest: caught
        after(2, () -> enter("bedroom_small", new ItemStack(Items.EMERALD, 5)));
        inside("again a room", () -> Staff.send(room, "bellhop", false));
        until("he asks", 600, () -> find(HotelEntities.BELLHOP) != null && find(HotelEntities.BELLHOP).state() == BellhopEntity.ASKS);
        until("and runs with what is not his", 300, () -> find(HotelEntities.BELLHOP) != null && find(HotelEntities.BELLHOP).state() == BellhopEntity.RUNS);
        after(3, () -> {
            check("that is a fright", greta.lodger().tremble > 5.0F);
            greta.p.attack(find(HotelEntities.BELLHOP));
        });
        until("struck, he gives it back, and two or three tips on top", 60, () -> {
            greta.p.refreshPositionAndAngles(nearest().x, nearest().y, nearest().z, 0.0F, 0.0F);
            greta.gather();
            return greta.count(Items.EMERALD) == 5 && greta.count(HotelItems.TIP) >= 2 && greta.count(HotelItems.TIP) <= 3;
        });

        // ---- not caught
        after(2, () -> enter("bedroom_small", new ItemStack(Items.EMERALD, 5)));
        inside("and once more", () -> Staff.send(room, "bellhop", false));
        until("he takes it and runs", 900, () -> find(HotelEntities.BELLHOP) != null && find(HotelEntities.BELLHOP).state() == BellhopEntity.RUNS);
        until("nobody runs after him, and he is gone", BellhopEntity.RUN + 100, () -> find(HotelEntities.BELLHOP) == null);
        after(1, () -> {
            check("the emeralds are in lost and found", greta.count(Items.EMERALD) == 0 && record(greta).lost().stream().anyMatch(s -> s.isOf(Items.EMERALD) && s.getCount() == 5));
        });

        // ---- tipped
        after(2, () -> enter("corridor", new ItemStack(Items.EMERALD, 5), Found.mark(new ItemStack(HotelItems.TIP, 4), greta.lodger().stay)));
        inside("a corridor with a bellhop in it", () -> Staff.send(room, "bellhop", false));
        until("he holds out a hand", 900, () -> find(HotelEntities.BELLHOP) != null && find(HotelEntities.BELLHOP).state() == BellhopEntity.ASKS);
        after(1, () -> {
            greta.touch(find(HotelEntities.BELLHOP));
            int s = find(HotelEntities.BELLHOP).state();
            check("one tip, and he is at one's service", s == BellhopEntity.CARRIES && Found.tips(greta.p.getInventory()) + record(greta).tips() >= 3 && Sonnik.knows(d(greta), "hotel_tips"));
        });
        until("there is a drawer worth a look, and he stands by it; or there is none", 400, () -> find(HotelEntities.BELLHOP) != null
            && (find(HotelEntities.BELLHOP).state() == BellhopEntity.POINTS || room.stashes.values().stream().allMatch(s -> s.opened || s.items.isEmpty())));
        after(2, () -> {
            greta.touch(find(HotelEntities.BELLHOP));
            check("his upper suitcase opens", greta.p.currentScreenHandler instanceof GenericContainerScreenHandler g && g.getRows() == 1);
            if (greta.p.currentScreenHandler instanceof GenericContainerScreenHandler g) {
                for (int i = 0; i < greta.p.getInventory().size(); i++) {
                    if (greta.p.getInventory().getStack(i).isOf(Items.EMERALD)) {
                        g.getInventory().setStack(0, greta.p.getInventory().removeStack(i));
                    }
                }
            }
            greta.p.closeHandledScreen();
            // to the landing, with him behind
            Anchors.ride(greta.p, 0, true);
            Room there = greta.lodger().stay.anchor(0);
            greta.lodger().stay.carry(greta.lodger(), there, there.spot("arrive").floor(), 0.0F, HotelNet.DARK, () -> greta.lodger().number = 0);
        });
        until("in the lobby one goes to the desk at once", 200, () -> {
            if (greta.room() != null && greta.room().lane == null && greta.lodger().crossing == null && !(greta.p.currentScreenHandler instanceof HotelScreens.Desk)) {
                HotelScreens.openDesk(greta.p, 0);
            }
            return greta.p.currentScreenHandler instanceof HotelScreens.Desk;
        });
        until("in the lobby he sets it down in the cloakroom", 700, () -> record(greta).store().stream().anyMatch(s -> s.isOf(Items.EMERALD)));
        after(2, () -> {
            check("it is there in the book that lies open", greta.p.currentScreenHandler instanceof HotelScreens.Desk k && k.slots.subList(0, 9).stream().anyMatch(s -> s.getStack().isOf(Items.EMERALD)));
            greta.p.closeHandledScreen();
            check("and still there when that is shut", record(greta).store().stream().anyMatch(s -> s.isOf(Items.EMERALD) && s.getCount() == 5));
        });

        // ---- the cart, the first time
        after(2, () -> enter("corridor"));
        inside("a corridor for the cart", () -> {
            greta.lodger().number = 9;
            Vec3d mid = middle();
            Folds.to(greta.p, mid, 0.0F);
            greta.moveTo(mid, 0.0F, 0.0F);
            Staff.send(room, "cart", true);
            at = now();
        });
        until("the lamps blink one after another", 60, () -> room.lamps.stream().anyMatch(b -> !lit(b)));
        until("wheels squeak, and then it is there", 140, () -> find(HotelEntities.CART) != null);
        after(1, () -> {
            check("not sooner than four seconds after the first lamp", now() - at >= Staff.CART_WARNS);
            check("there is a chapter about it", Sonnik.knows(d(greta), "hotel_cart"));
            shook = greta.lodger().tremble;
        });
        until("it throws whoever stands in its way against the wall, the first time", 80, () -> greta.lodger().tremble > shook + 10.0F);
        until("and is gone by the door on", 200, () -> find(HotelEntities.CART) == null);
        after(1, () -> check("nobody has been taken along", greta.lodger().number == 9 && greta.lodger().heldBy == null));

        // ---- the cart in earnest, and one stands against the wall
        after(2, () -> enter("corridor"));
        inside("a corridor again", () -> {
            greta.lodger().number = 9;
            greta.moveTo(wall(), 0.0F, 0.0F);
            shook = greta.lodger().tremble;
            Staff.send(room, "cart", false);
        });
        until("it comes", 200, () -> find(HotelEntities.CART) != null);
        until("and goes by", 200, () -> find(HotelEntities.CART) == null);
        after(1, () -> check("whoever stands against the wall is let alone", greta.lodger().number == 9 && greta.lodger().tremble <= shook + 0.5F && greta.room() == room));

        // ---- a sign on the way on
        after(2, () -> enter("corridor", new ItemStack(HotelItems.SIGN)));
        inside("a corridor with a sign on its door", () -> {
            greta.lodger().number = 9;
            greta.go("to the door", 900, () -> Vec3d.ofBottomCenter(room.exit.pos.offset(room.exit.facing.getOpposite())));
            greta.now("hangs the sign", () -> {
                hold(greta, new ItemStack(HotelItems.SIGN));
                greta.use(room.exit.pos.up());
            });
        });
        HotelTests.done(() -> greta, "the sign is hung", 1000);
        after(2, () -> {
            check("the red side is outward, and the door knows it", room.exit.sign.equals("quiet") && find(HotelEntities.SIGN) != null && !find(HotelEntities.SIGN).tidy());
            greta.moveTo(middle(), 0.0F, 0.0F);
            greta.moveTo(Vec3d.ofBottomCenter(room.exit.pos.offset(room.exit.facing.getOpposite())), 0.0F, 0.0F);
            Staff.send(room, "cart", false);
        });
        until("the cart comes, and stops before it", 400, () -> find(HotelEntities.CART) != null && find(HotelEntities.CART).turned());
        until("and rolls back where it came from", 300, () -> find(HotelEntities.CART) == null);
        after(1, () -> check("without having touched anybody", greta.lodger().number == 9 && greta.lodger().heldBy == null && greta.room() == room));

        // ---- in the middle of the carpet
        after(2, () -> enter("corridor"));
        inside("a corridor for the last time", () -> {
            greta.lodger().number = 9;
            greta.moveTo(middle(), 0.0F, 0.0F);
            Staff.send(room, "cart", false);
        });
        until("it takes one along", 300, () -> greta.lodger().heldBy instanceof CartEntity);
        until("five numbers back", 300, () -> greta.lodger().heldBy == null && greta.room() != null && greta.room() != room && greta.lodger().crossing == null);
        after(2, () -> {
            check("one stands behind a curtain, before number four", greta.room().order == 0 && greta.room().lane.from == 4 && greta.lodger().number == 3);
            greta.door(greta.room(), null);
        });
        HotelTests.done(() -> greta, "and goes on from there", 300);
        after(1, () -> check("to number four", greta.lodger().number == 4 && greta.room().number == 4));

        // ---- the Paperer
        after(2, () -> enter("bedroom_small"));
        inside("a room with paper on its walls", () -> {
            Staff.send(room, "paperer", true);
            at = now();
        });
        until("the pattern stirs", 100, () -> (paper = find(HotelEntities.PAPERER)) != null);
        after(1, () -> {
            check("heard two seconds before", now() - at >= 40 && Sonnik.knows(d(greta), "hotel_paperer"));
            stand(paper, 0.9);
        });
        until("he leans out", 200, () -> {
            stand(paper, 0.9);
            return paper.state() == PapererEntity.REACHES;
        });
        until("and takes hold", 60, () -> greta.lodger().heldBy == paper);
        after(1, () -> check("the hands are seen", greta.word("hotel_struggle") != null && greta.word("hotel_struggle").readByte() >= 0));
        until("the first time he lets go by himself", 100, () -> greta.lodger().heldBy == null);
        after(1, () -> check("and has hurt nobody", greta.p.getHealth() == 20.0F && greta.word("hotel_struggle").readByte() == -1));

        after(2, () -> enter("bedroom_small"));
        inside("in earnest", () -> {
            paper = Staff.paperer(room, false);
            check("there is a wall for him", paper != null);
        });
        until("he comes after one along the walls", 400, () -> {
            stand(paper, 0.9);
            return greta.lodger().heldBy == paper;
        });
        until("nine pulls, and one is free", 400, () -> greta.lodger().heldBy == null);
        after(1, () -> {
            check("he sulks", paper.state() == PapererEntity.SULKS);
            greta.moveTo(middle(), 0.0F, 0.0F);
        });
        after(200, () -> check("in the middle of the room he cannot get at anybody", greta.lodger().heldBy == null && paper.state() == PapererEntity.SLIDES));
        after(1, () -> {
            // one who has been taken away while he held somebody
            PapererEntity gone = HotelEntities.PAPERER.create(HotelTests.hotel());
            gone.setPosition(greta.p.getPos());
            greta.lodger().heldBy = gone;
            gone.discard();
        });
        after(3, () -> check("nobody is held by one who is no longer there", greta.lodger().heldBy == null && greta.word("hotel_struggle").readByte() == -1));
        after(1, () -> {
            // all the paper round the door torn: he does not come there
            List<Vec3d> before = paper.reachable();
            int n = 0;
            for (BlockPos b : BlockPos.iterate(room.at, room.at.add(room.plan.sx - 1, room.plan.sy - 1, room.plan.sz - 1))) {
                if (HotelTests.hotel().getBlockState(b).getBlock() instanceof Fittings.Wallpaper && Math.abs(b.getX() - room.exit.pos.getX()) <= 1 && b.getZ() >= room.exit.pos.getZ() - 1) {
                    Hotel.tear(HotelTests.hotel(), b.toImmutable());
                    n++;
                }
            }
            Vec3d door = Vec3d.ofBottomCenter(room.exit.pos);
            double near = paper.reachable().stream().mapToDouble(v -> v.distanceTo(door)).min().orElse(99.0);
            check("over torn paper he does not go", n > 0 && paper.reachable().size() < before.size() && near > 1.3);
        });
        after(1, () -> {
            BlockPos b = null;
            for (BlockPos q : BlockPos.iterate(room.at, room.at.add(room.plan.sx - 1, 2, room.plan.sz - 1))) {
                if (HotelTests.hotel().getBlockState(q).getBlock() instanceof Fittings.Wallpaper && !HotelTests.hotel().getBlockState(q).get(Fittings.Wallpaper.TORN)) {
                    b = q.toImmutable();
                    break;
                }
            }
            BlockPos strip = b;
            for (int i = 0; i < 3; i++) {
                greta.then("strikes the wall", 12, () -> {
                    greta.strike(strip);
                    return true;
                });
                greta.rest(7);
            }
            torn = strip;
        });
        HotelTests.done(() -> greta, "three blows", 80);
        after(1, () -> check("tear a strip off a wall", HotelTests.hotel().getBlockState(torn).get(Fittings.Wallpaper.TORN)));

        // ---- the cat
        after(2, () -> enter("tea_room"));
        inside("a room with a cat in it", () -> {
        });
        // (what has been put into a room is there when the game has read the entities of its chunks, and that is done beside the server)
        until("which lies there", 60, () -> find(HotelEntities.CAT) != null);
        after(1, () -> {
            HotelCatEntity cat = find(HotelEntities.CAT);
            check("it sleeps, and the book has a chapter about such rooms", cat != null && cat.state() == HotelCatEntity.SLEEPS && Sonnik.knows(d(greta), "hotel_cozy"));
            greta.lodger().tremble = 40.0F;
            greta.touch(cat);
            check("stroked, it takes fifteen of the tremble, and is in the book", Math.abs(greta.lodger().tremble - 25.0F) < 1.0F && Sonnik.knows(d(greta), "hotel_cat"));
        });
        after(30, () -> check("where nothing lies to one it sleeps on", find(HotelEntities.CAT) != null && find(HotelEntities.CAT).state() == HotelCatEntity.SLEEPS));
        after(2, () -> {
            cats = Untrue.CAT;
            Untrue.CAT = 100;
            enter("two_doors");
        });
        inside("a room with two doors and a cat before them", () -> {
            HotelCatEntity cat = find(HotelEntities.CAT);
            check("it sits and looks at whoever comes in", cat != null && cat.state() == HotelCatEntity.SITS);
            greta.touch(cat);
        });
        until("stroked, it gets up and goes", 40, () -> find(HotelEntities.CAT).state() == HotelCatEntity.WALKS);
        until("and sits down again", 400, () -> find(HotelEntities.CAT).state() == HotelCatEntity.SITS);
        after(1, () -> {
            RoomDoor liar = ((Untrue.TwoDoors)room.kind).liar();
            Vec3d cat = find(HotelEntities.CAT).getPos();
            check("by the door that does not lie", cat.distanceTo(Vec3d.ofBottomCenter(room.exit.pos)) < 2.3 && cat.distanceTo(Vec3d.ofBottomCenter(room.exit.pos)) + 1.0 < cat.distanceTo(Vec3d.ofBottomCenter(liar.pos)));
            Untrue.CAT = cats;
            Staff.send(room, "cart", false);
            check("when somebody is on the way it hisses", find(HotelEntities.CAT).state() == HotelCatEntity.HISSES);
        });
        until("and is not there any more", 60, () -> find(HotelEntities.CAT) == null);

        // ---- the Porter and the lift
        after(2, () -> {
            enter("nook");
            record(greta).reach(20);
        });
        inside("to a landing", () -> {
            Room there = greta.lodger().stay.anchor(20);
            greta.lodger().stay.carry(greta.lodger(), there, there.spot("arrive").floor(), 0.0F, HotelNet.DARK, () -> greta.lodger().number = 20);
            room = there;
        });
        until("one stands on the landing", 200, () -> greta.room() == room && greta.lodger().crossing == null);
        after(4, () -> {
            greta.p.getInventory().clear();
            greta.p.getInventory().insertStack(Found.mark(new ItemStack(HotelItems.TIP, 2), greta.lodger().stay));
            Anchors.ride(greta.p, 10, true);
        });
        until("the lift goes where one says", 200, () -> greta.room() != null && greta.room().number == 10 && greta.room().lane == null && greta.lodger().crossing == null);
        after(4, () -> Anchors.ride(greta.p, 20, false));
        until("without a tip it goes somewhere else than here", 200, () -> greta.room() != null && greta.room().lane == null && greta.room().number != 10 && greta.lodger().crossing == null);
        after(4, () -> {
            int from = greta.room().number;
            check("to a place one may be taken to", from == 0 || from == 20);
            if (from == 0) {
                Anchors.ride(greta.p, 20, true);
            }
        });
        // (whoever belongs to a room that was only just put up is there some ticks after its walls)
        until("up again, and the Porter stands here too", 300, () -> greta.room() != null && greta.room().number == 20 && greta.lodger().crossing == null && in(greta.room(), HotelEntities.PORTER));
        after(4, () -> {
            room = greta.room();
            PorterEntity porter = find(HotelEntities.PORTER);
            Anchors.Desk desk = (Anchors.Desk)room.kind;
            desk.rung(greta.lodger());
            desk.rung(greta.lodger());
            check("two rings are borne", porter.mood() == PorterEntity.WARNS);
            desk.rung(greta.lodger());
            check("the third is not", porter.mood() == PorterEntity.AFFRONTED);
        });
        until("the lift takes the impatient five numbers down", 300, () -> greta.room() != null && greta.room().lane != null && greta.lodger().crossing == null);
        after(2, () -> {
            check("behind a curtain, before number fifteen", greta.room().order == 0 && greta.room().lane.from == 15);
            greta.door(greta.room(), null);
        });
        HotelTests.done(() -> greta, "and that is where one goes on", 300);
        after(1, () -> check("from the twentieth to the fifteenth", greta.lodger().number == 15 && greta.room().number == 15));
        HotelTests.checkOut(() -> greta);
        after(1, () -> {
            Scares.CHANCE = chance;
            greta.leaveGame();
            room = null;
        });
        until("the house is taken down after them", 2000, () -> HotelState.of(HotelTests.server).dirty.isEmpty());
        HotelTest1.gone("and nothing is left of it", 0);
        after(1, () -> Dreamrift.LOG.info("SELFTEST note: the staff has been met"));
    }

    private static boolean lit(BlockPos b) {
        var st = HotelTests.hotel().getBlockState(b);
        return st.contains(com.windykindy49.dreamrift.hotel.block.HotelLamp.LIT) && st.get(com.windykindy49.dreamrift.hotel.block.HotelLamp.LIT);
    }

    /** Somewhere on the way of the cart, well inside. */
    private static Vec3d middle() {
        if (room.plan.track.isEmpty()) {
            return Vec3d.ofBottomCenter(room.entrance().add(0, 0, room.plan.sz / 2 - 1));
        }
        BlockPos a = room.plan.track.get(0), b = room.plan.track.get(room.plan.track.size() - 1);
        return Vec3d.ofBottomCenter(room.pos((a.getX() + b.getX()) / 2, a.getY(), (a.getZ() + b.getZ()) / 2));
    }

    /** Beside the way of the cart, as near to the wall as one can stand. */
    private static Vec3d wall() {
        Vec3d m = middle();
        for (double dx = 0.0; dx < 4.0; dx += 0.05) {
            if (!HotelBot.free(HotelTests.hotel(), m.x + dx + 0.05, m.y + 0.07, m.z)) {
                return m.add(dx, 0.07, 0.0);
            }
        }
        return m;
    }

    /** In front of where he is just now, so far from the wall. */
    private static void stand(PapererEntity e, double off) {
        if (e == null || greta.lodger().heldBy != null) {
            return;
        }
        Direction f = e.face();
        Vec3d v = new Vec3d(e.getX() + f.getOffsetX() * off, room.at.getY() + 1.0, e.getZ() + f.getOffsetZ() * off);
        for (int i = 0; i < 12; i++) {
            if (HotelBot.free(HotelTests.hotel(), v.x, v.y + i / 16.0, v.z)) {
                greta.moveTo(v.add(0.0, i / 16.0, 0.0), 0.0F, 0.0F);
                return;
            }
        }
    }

    private static Vec3d nearest() {
        Vec3d here = greta.p.getPos();
        return HotelTests.hotel().getEntitiesByClass(net.minecraft.entity.ItemEntity.class, room.space(), e -> true).stream().map(Entity::getPos).min(java.util.Comparator.comparingDouble(v -> v.squaredDistanceTo(here)))
            .orElse(here);
    }
}
