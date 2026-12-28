package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.ow;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.hotel.HotelTests.checkIn;
import static com.windykindy49.dreamrift.hotel.HotelTests.d;
import static com.windykindy49.dreamrift.hotel.HotelTests.foot;
import static com.windykindy49.dreamrift.hotel.HotelTests.guest;
import static com.windykindy49.dreamrift.hotel.HotelTests.put;
import static com.windykindy49.dreamrift.hotel.HotelTests.record;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.block.Upper;
import com.windykindy49.dreamrift.hotel.entity.GiantEntity;
import com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity;
import com.windykindy49.dreamrift.hotel.entity.MatronEntity;
import com.windykindy49.dreamrift.hotel.entity.NeighbourEntity;
import com.windykindy49.dreamrift.hotel.entity.OversleeperEntity;
import com.windykindy49.dreamrift.hotel.room.Flooded;
import com.windykindy49.dreamrift.hotel.room.Garden;
import com.windykindy49.dreamrift.hotel.room.Linen;
import com.windykindy49.dreamrift.hotel.room.OwnRoom;
import com.windykindy49.dreamrift.hotel.room.Scares;
import com.windykindy49.dreamrift.hotel.room.Staff;
import com.windykindy49.dreamrift.hotel.room.Upside;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Floors 21 to 60, one thing after another: every room by its rule and against it, the Matron, the Neighbour, those who have overslept, and what one cannot explain. */
final class HotelTest11 {
    private static HotelBot sven;
    private static Room room;
    private static int chance, at;
    private static float was;
    private static Vec3d here;
    private static BlockPos spot;
    private static Boolean answered;
    private static NeighbourEntity he;
    private static ItemStack gift;

    private HotelTest11() {
    }

    private static <T extends Entity> T find(EntityType<T> type) {
        List<? extends T> all = HotelTests.hotel().getEntitiesByType(type, e -> e.isAlive() && (room == null || room.space().expand(3.0).contains(e.getPos())));
        return all.isEmpty() ? null : all.get(0);
    }

    private static int now() {
        return HotelTests.server.getTicks();
    }

    private static BlockState state(BlockPos p) {
        return HotelTests.hotel().getBlockState(p);
    }

    private static void enter(String plan, ItemStack... things) {
        DevSelfTest.night();
        sven.p.closeHandledScreen();
        sven.p.stopRiding();
        sven.p.getInventory().clear();
        sven.p.clearStatusEffects();
        sven.p.setHealth(20.0F);
        sven.p.setSneaking(false);
        sven.avoid = java.util.Set.of();
        sven.speed = HotelBot.WALK;
        sven.minds = false;
        for (ItemStack s : things) {
            sven.p.getInventory().insertStack(s);
        }
        room = put(sven, plan);
    }

    private static void inside(String what, Runnable then) {
        until(what, 60, () -> sven.room() == room);
        after(2, then);
    }

    /** Through a room by its rule, from its door to the next. */
    private static void byRule(String plan, String kind) {
        after(2, () -> enter(plan));
        inside("in " + plan, () -> {
            sven.minds = true;
            sven.solve(room);
        });
        HotelTests.done(() -> sven, plan + ": who keeps its rule gets through", 6000);
        until("and is in the next room", 100, () -> sven.lodger().crossing == null && sven.room() != null && sven.room() != room);
        if (kind != null) {
            after(2, () -> check(plan + ": it is in the booklet and in the book", record(sven).met(kind) && Rulebook.lines(record(sven)).contains(kind) && Sonnik.knows(d(sven), "hotel_room_" + kind)));
        }
    }

    /** Lies down in the nearest bed at once. */
    private static void lie() {
        for (BlockPos p : BlockPos.iterate(room.at, room.at.add(room.plan.sx - 1, 3, room.plan.sz - 1))) {
            if (state(p).isOf(HotelBlocks.BED)) {
                Vec3d v = HotelBot.beside(HotelTests.hotel(), Vec3d.ofBottomCenter(room.entrance()), p.toImmutable());
                if (v != null) {
                    sven.moveTo(v, 0.0F, 0.0F);
                    sven.use(p.toImmutable());
                    return;
                }
            }
        }
    }

    private static MatronEntity she() {
        return find(HotelEntities.MATRON);
    }

    /** A strip of paper in a room behind which the Neighbour can stand, with somewhere to stand before it. */
    private static Room.Place wall() {
        for (BlockPos p : BlockPos.iterate(room.at.up(2), room.at.add(room.plan.sx - 1, 2, room.plan.sz - 1))) {
            for (Direction f : Direction.Type.HORIZONTAL) {
                if (room.within(p.offset(f)) && NeighbourEntity.fits(HotelTests.hotel(), p, f) && !Double.isNaN(HotelBot.stand(HotelTests.hotel(), p.offset(f).down()))) {
                    return new Room.Place(p.toImmutable(), f, "");
                }
            }
        }
        return null;
    }

    private static OversleeperEntity sleeper() {
        return find(HotelEntities.OVERSLEEPER);
    }

    static void script() {
        after(2, () -> {
            sven = guest("Sven", true);
            chance = Scares.CHANCE;
            Scares.CHANCE = 0;
            // his home: a floor, a chest with something in it, a sign with words on it
            BlockPos f = foot(sven);
            for (BlockPos p : BlockPos.iterate(f.add(-3, -1, -4), f.add(3, -1, 3))) {
                ow.setBlockState(p, Blocks.SPRUCE_PLANKS.getDefaultState());
            }
            ow.setBlockState(f.add(2, 0, -2), Blocks.CHEST.getDefaultState());
            ((ChestBlockEntity)ow.getBlockEntity(f.add(2, 0, -2))).setStack(0, new ItemStack(Items.DIAMOND, 7));
            ow.setBlockState(f.add(-2, 0, -2), Blocks.CRAFTING_TABLE.getDefaultState());
            ow.setBlockState(f.add(-2, 0, 2), Blocks.LIME_WOOL.getDefaultState());
            ow.setBlockState(f.add(2, 0, 2), Blocks.BLUE_TERRACOTTA.getDefaultState());
        });
        checkIn(() -> sven, "Sven");

        // ------------------------------------------------------------------------------------------------ each of the odd rooms by its rule
        byRule("breathing", "breathing");
        byRule("mirror", "mirror");
        byRule("linen_night", null);
        after(1, () -> check("the ward lets one out when the round is over, and there was a sweet on the pillow", sven.count(HotelItems.MINT) == 1));
        byRule("downpour", "downpour");
        byRule("flood_sleepers", null);
        byRule("garden_sleepers", null);
        byRule("flip_bedroom", "flip");
        byRule("flip_hall", "flip");
        byRule("painting", "painting");
        byRule("knocking", null);
        byRule("door_tree", "door_tree");
        byRule("giant", "giant");
        byRule("own_bedroom", "own");

        // ------------------------------------------------------------------------------------------------ and against it
        after(2, () -> enter("breathing"));
        inside("in the breathing room, away from every niche", () -> sven.moveTo(new Vec3d(room.at.getX() + 4.5, room.entrance().getY(), room.at.getZ() + 13.5), 0.0F, 0.0F));
        until("the walls meet, and whoever stands between them is caught", 300, () -> ((Linen.Breathing)room.kind).caught() > 0);
        until("breathed out at the door", 60, () -> sven.lodger().crossing == null && sven.p.squaredDistanceTo(Vec3d.ofBottomCenter(room.entrance())) < 2.0);
        after(1, () -> check("two hearts poorer, and still in the room", sven.p.getHealth() == 20.0F - Linen.SQUEEZES && sven.room() == room && sven.lodger().tremble > 10.0F));

        after(2, () -> enter("mirror"));
        inside("before the mirror", () -> {
            Linen.Mirror kind = (Linen.Mirror)room.kind;
            check("the way on is locked, and the key lies on the other side", room.exit.locked && !kind.given());
            sven.moveTo(new Vec3d(room.at.getX() + 5.5, room.entrance().getY(), room.at.getZ() + 6.5), -90.0F, 0.0F);
            here = kind.other().getPos();
        });
        after(4, () -> {
            Linen.Mirror kind = (Linen.Mirror)room.kind;
            sven.look(kind.other().getPos().add(0.0, 1.1, 0.0));
        });
        after(3, () -> {
            Linen.Mirror kind = (Linen.Mirror)room.kind;
            check("looked at, it does as one does", kind.other().follows());
            here = kind.other().getPos();
            for (int i = 0; i < 1; i++) {
                sven.moveTo(sven.p.getPos().add(0.0, 0.0, 0.2), sven.p.getYaw(), sven.p.getPitch());
            }
        });
        after(2, () -> {
            Linen.Mirror kind = (Linen.Mirror)room.kind;
            check("step for step", Math.abs(kind.other().getZ() - here.z - 0.2) < 0.06);
            sven.turn(90.0F);
        });
        after(Linen.PATIENCE + 6, () -> {
            Linen.Mirror kind = (Linen.Mirror)room.kind;
            check("out of sight it goes back to what it was doing", !kind.other().follows());
            kind.other().setPosition(room.spot("other_door").floor());
        });
        after(3, () -> check("at its own door it takes its leave", ((Linen.Mirror)room.kind).other().getY() < room.at.getY() - 20.0));
        until("and comes back after a while", 200, () -> ((Linen.Mirror)room.kind).other().getPos().distanceTo(room.spot("other").floor()) < 0.5);

        after(2, () -> enter("downpour"));
        inside("in the yard", () -> {
            check("the drops of the first order hang", room.spots("drop_a").stream().allMatch(p -> state(p.pos()).isOf(HotelBlocks.DROP)) && room.spots("drop_b").stream().noneMatch(p -> state(p.pos()).isOf(HotelBlocks.DROP)));
            sven.use(room.spot("clock").pos());
        });
        until("the clock goes, and the rain falls", 60, () -> ((Flooded.Downpour)room.kind).running() && room.spots("drop_a").stream().noneMatch(p -> state(p.pos()).isOf(HotelBlocks.DROP)));
        after(1, () -> at = now());
        until("and stands again", Flooded.GOES + 40, () -> !((Flooded.Downpour)room.kind).running());
        after(1, () -> {
            check("for five seconds, no more", now() - at <= Flooded.GOES + 2);
            check("and now the drops of the second order hang", room.spots("drop_b").stream().allMatch(p -> state(p.pos()).isOf(HotelBlocks.DROP)) && room.spots("drop_a").stream().noneMatch(p -> state(p.pos()).isOf(HotelBlocks.DROP)));
        });

        after(2, () -> enter("flip_hall"));
        inside("in the hall where the carpet goes up the wall", () -> spot = carpet(false));
        after(1, () -> {
            here = sven.p.getPos();
            climb();
        });
        after(3, () -> {
            check("up the wall with it, and one stands on what was the ceiling", ((Upside.Flip)room.kind).times() == 1 && sven.p.getY() > room.at.getY() + room.plan.sy / 2.0);
            spot = carpet(true);
        });
        after(16, HotelTest11::climb);
        after(3, () -> check("and down again the same way", ((Upside.Flip)room.kind).times() == 2 && sven.p.getY() < room.at.getY() + room.plan.sy / 2.0));

        after(2, () -> enter("painting"));
        inside("before the picture", () -> sven.moveTo(room.spot("inside").floor().add(0.0, 0.0, 3.0), 0.0F, 0.0F));
        until("whoever stands still on wet paint sticks", Upside.DRIES + 20, () -> sven.p.hasStatusEffect(StatusEffects.SLOWNESS));

        after(2, () -> enter("door_tree"));
        inside("in the garden", () -> {
            Garden.DoorTree kind = (Garden.DoorTree)room.kind;
            check("every door on the tree has a number that is too low, and one of them comes out right", kind.fruits().size() == 4 && kind.fruits().stream().allMatch(f -> f.first < kind.want() && HotelWays.numbered(HotelTests.hotel(), f.pos, "" + f.first))
                && kind.fruits().stream().filter(f -> (kind.want() - f.first) % f.by == 0).count() == 1);
            ItemStack can = new ItemStack(HotelItems.CAN);
            can.getOrCreateNbt().putInt("Water", 99);
            HotelTests.hold(sven, can);
            sven.use(room.exit.pos);
            check("there is nothing on the hinges", !kind.hung() && !room.exit.hangs());
        });
        until("watered too often, the wrong one falls to pieces", 400, () -> {
            Garden.DoorTree kind = (Garden.DoorTree)room.kind;
            Garden.DoorTree.Fruit f = kind.fruits().stream().filter(x -> (kind.want() - x.first) % x.by != 0).findFirst().orElseThrow();
            spot = f.pos;
            if (state(f.pos).isAir()) {
                return true;
            }
            sven.use(f.pos);
            return false;
        });
        until("and another grows in its place, from the beginning", Garden.DoorTree.AGAIN + 20, () -> state(spot).isOf(HotelBlocks.BUD)
            && ((Garden.DoorTree)room.kind).fruits().stream().anyMatch(f -> f.pos.equals(spot) && f.number == f.first && !f.ripe));

        after(2, () -> enter("giant"));
        inside("under the giant", () -> {
            Room.Place c = room.spots("creaks").get(0);
            sven.moveTo(c.floor().add(0.0, 1.0, 1.0), 0.0F, 0.0F);
        });
        after(3, () -> {
            was = ((Garden.Giant)room.kind).noise();
            sven.moveTo(room.spots("creaks").get(0).floor().add(0.0, 1.0, 0.0), 0.0F, 0.0F);
        });
        after(2, () -> check("a board creaks", ((Garden.Giant)room.kind).noise() > was + 20.0F));
        until("noise enough, and he turns over", 200, () -> {
            leap();
            return ((Garden.Giant)room.kind).giant().state() == GiantEntity.STIRS;
        });
        until("more of it, and he wakes", 300, () -> {
            leap();
            return ((Garden.Giant)room.kind).giant().state() == GiantEntity.REACHES;
        });
        until("one is put out at the door", 120, () -> sven.lodger().crossing == null && sven.p.squaredDistanceTo(Vec3d.ofBottomCenter(room.entrance())) < 2.0);
        after(1, () -> check("and not gently", sven.p.getHealth() == 14.0F && sven.lodger().tremble > 20.0F));
        until("then he sleeps again", 200, () -> ((Garden.Giant)room.kind).giant().state() == GiantEntity.SLEEPS);

        after(2, () -> enter("own_bedroom"));
        until("the house has copied his bedroom", 400, () -> ((OwnRoom)room.kind).copied());
        after(2, () -> {
            OwnRoom kind = (OwnRoom)room.kind;
            BlockPos home = room.spot("home").pos().add(9, 0, 9), f = foot(sven).north();
            int same = 0, all = 0;
            for (BlockPos p : BlockPos.iterate(-3, -1, -3, 3, 2, 4)) {
                BlockState there = ow.getBlockState(f.add(p)), copy = state(home.add(p));
                if (!there.isAir()) {
                    all++;
                    same += there == copy ? 1 : 0;
                }
            }
            check("all of it is as it is at home but for one thing (" + same + " of " + all + ")", kind.odd() != null && same == all - 1 && all > 40);
            check("what is in the chest nobody has looked at", !(HotelTests.hotel().getBlockEntity(home.add(2, 0, -1)) instanceof ChestBlockEntity c) || c.isEmpty());
            check("one lies there oneself", find(HotelEntities.SLEEPER) != null && find(HotelEntities.SLEEPER).getPos().distanceTo(home.toCenterPos()) < 1.2);
            sven.p.networkHandler.requestTeleport(kind.stand().getX() + 0.5, kind.stand().getY(), kind.stand().getZ() + 0.5, 0.0F, 0.0F);
            spot = kind.odd();
            at = 0;
        });
        until("a wrong guess is a wrong guess, four times", 120, () -> {
            OwnRoom kind = (OwnRoom)room.kind;
            BlockPos floor = kind.stand().down();
            if (now() % 16 == 0 && at < OwnRoom.GUESSES) {
                at++;
                sven.use(floor.equals(spot) ? floor.east() : floor);
            }
            return at >= OwnRoom.GUESSES;
        });
        after(1, () -> {
            OwnRoom kind = (OwnRoom)room.kind;
            check("there is no door yet", kind.way() == null);
            sven.use(spot);
            BlockPos home = room.spot("home").pos().add(9, 0, 9);
            check("the right one, and it is as it is at home, and there is a door", kind.odd() == null && kind.way() != null && state(spot) == ow.getBlockState(foot(sven).north().add(spot.subtract(home))));
            check("at home nothing has changed", ow.getBlockEntity(foot(sven).add(2, 0, -2)) instanceof ChestBlockEntity c && c.count(Items.DIAMOND) == 7 && ow.getBlockState(foot(sven).add(-2, 0, 2)).isOf(Blocks.LIME_WOOL));
        });

        // ---- a carpet from wall to wall
        after(2, () -> {
            for (BlockPos p : BlockPos.iterate(foot(sven).add(-2, 0, -3), foot(sven).add(2, 0, 2))) {
                if (ow.getBlockState(p).isAir() && ow.getBlockState(p.down()).isSideSolidFullSquare(ow, p.down(), Direction.UP)) {
                    ow.setBlockState(p, Blocks.LIME_CARPET.getDefaultState(), 2);
                }
            }
            enter("own_bedroom");
        });
        until("the house has copied the bedroom, and the carpet with it", 400, () -> ((OwnRoom)room.kind).copied());
        after(2, () -> {
            OwnRoom kind = (OwnRoom)room.kind;
            int floor = room.spot("home").pos().getY();
            check("one comes to oneself on the carpet, and not a block above it", kind.stand() != null && kind.stand().getY() == floor && state(kind.stand()).isOf(Blocks.LIME_CARPET));
            sven.p.networkHandler.requestTeleport(kind.stand().getX() + 0.5, kind.stand().getY(), kind.stand().getZ() + 0.5, 0.0F, 0.0F);
            sven.use(kind.odd());
            check("and the door out of there stands on the floor", kind.way() != null && kind.way().pos.getY() == floor && kind.way().hangs());
            for (BlockPos p : BlockPos.iterate(foot(sven).add(-2, 0, -3), foot(sven).add(2, 0, 2))) {
                if (ow.getBlockState(p).isOf(Blocks.LIME_CARPET)) {
                    ow.setBlockState(p, Blocks.AIR.getDefaultState(), 2);
                }
            }
        });

        // ------------------------------------------------------------------------------------------------ sheets, high water, furniture overhead
        after(2, () -> enter("linen_drying"));
        inside("among the sheets", () -> {
            spot = null;
            for (BlockPos p : BlockPos.iterate(room.at, room.at.add(room.plan.sx - 1, 1, room.plan.sz - 1))) {
                if (state(p).isOf(HotelBlocks.SHEET) && p.getY() == room.entrance().getY() && spot == null) {
                    spot = p.toImmutable();
                }
            }
            check("a sheet hangs to the floor", spot != null && !state(spot).get(Upper.Sheet.PARTED));
            sven.moveTo(Vec3d.ofBottomCenter(spot), 0.0F, 0.0F);
        });
        after(1, () -> {
            check("it gives way to whoever walks into it, from the hem to the line", state(spot).get(Upper.Sheet.PARTED) && state(spot.up()).get(Upper.Sheet.PARTED));
            sven.moveTo(Vec3d.ofBottomCenter(room.entrance()), 0.0F, 0.0F);
        });
        after(30, () -> check("and falls to behind them", !state(spot).get(Upper.Sheet.PARTED) && !state(spot.up()).get(Upper.Sheet.PARTED)));

        after(2, () -> enter("flood_pool"));
        inside("under standing water", () -> {
            spot = null;
            for (BlockPos p : BlockPos.iterate(room.at, room.at.add(room.plan.sx - 1, room.plan.sy - 2, room.plan.sz - 1))) {
                if (state(p).isOf(HotelBlocks.HIGH_WATER) && state(p.up()).isOf(HotelBlocks.HIGH_WATER) && state(p.down()).isOf(HotelBlocks.HIGH_WATER) && spot == null) {
                    spot = p.toImmutable();
                }
            }
            check("the water stands under the ceiling, with air under it", spot != null && HotelTests.hotel().getFluidState(spot).isIn(FluidTags.WATER) && lowest(spot).getFluidState().isEmpty());
        });
        until("whoever has their head in it is under water", 60, () -> {
            sven.moveTo(Vec3d.ofBottomCenter(spot.down()), 0.0F, 0.0F);
            sven.live();
            return sven.p.getAir() < 280;
        });
        after(1, () -> sven.moveTo(Vec3d.ofBottomCenter(room.entrance()), 0.0F, 0.0F));
        until("and down below gets their breath back", 120, () -> {
            sven.live();
            return sven.p.getAir() >= 300;
        });

        after(2, () -> enter("up_bedroom"));
        inside("in a bedroom on its head", () -> {
            Stash over = room.stashes.values().stream().filter(s -> HotelBlocks.TURNED.containsValue(state(s.pos).getBlock())).findFirst().orElse(null);
            check("a drawer hangs overhead", over != null);
            if (over != null) {
                Vec3d v = HotelWays.near(sven, over.pos);
                sven.moveTo(v == null ? sven.p.getPos() : v, 0.0F, 0.0F);
                sven.use(over.pos);
                check("and opens as any other", over.opened && state(over.pos).get(Furniture.OPEN));
            }
        });

        // ------------------------------------------------------------------------------------------------ the Matron
        after(2, () -> enter("linen_bedroom"));
        inside("a bedroom of the linen floor", () -> {
            Staff.send(room, "matron", false);
            at = now();
        });
        until("the keys, and then she", 300, () -> she() != null);
        after(1, () -> check("not sooner than six seconds after the first of them", now() - at >= Staff.MATRON_WARNS));
        until("whoever is up is found", 200, () -> she() != null && she().state() == MatronEntity.FINDS);
        after(4, HotelTest11::lie);
        until("in bed after all: she stops, and listens", 40, () -> she() != null && she().state() == MatronEntity.LISTENS);
        until("she bends over the bed", 200, () -> she() != null && she().state() == MatronEntity.BENDS);
        until("whoever does not stir finds a sweet on the pillow", 200, () -> {
            sven.gather();
            return sven.count(HotelItems.MINT) == 1;
        });
        until("and she goes", 700, () -> she() == null);
        after(1, () -> check("one is still asleep, and there still", SleepManager.isAsleep(sven.p) && sven.room() == room && sven.lodger().lies()));

        after(2, () -> enter("linen_bedroom"));
        inside("again", () -> {
            lie();
            check("one lies in a bed", sven.lodger().lies() && sven.p.getVehicle() instanceof HotelSeatEntity s && s.kind() == HotelSeatEntity.BED);
            Staff.matron(room, false);
        });
        until("she bends over the one who only pretends", 500, () -> she() != null && she().state() == MatronEntity.BENDS);
        after(4, () -> sven.p.setYaw(sven.p.getYaw() + 80.0F));
        until("a head has turned too far: she listens", 20, () -> she() != null && she().state() == MatronEntity.LISTENS);
        after(4, () -> {
            check("that is a fright and no more", sven.lodger().lies());
            sven.p.setYaw(sven.p.getYaw() - 80.0F);
        });
        until("it turns once more, and she knows", 20, () -> she() != null && she().state() == MatronEntity.FINDS);
        until("wrapped up and tucked in", 200, () -> sven.lodger() == null || sven.lodger().heldBy != null);
        until("so tightly that one wakes", 100, () -> !SleepManager.isAsleep(sven.p));
        after(3, () -> {
            check("that is being put out: the deposit is gone", record(sven).deposit() == 0 && Stay.lodger(sven.p) == null);
            sven.p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        });
        checkIn(() -> sven, "Sven, once more,");

        after(2, () -> {
            enter("linen_bedroom");
            sven.p.equipStack(EquipmentSlot.CHEST, new ItemStack(HotelItems.LIVERY_COAT));
        });
        inside("in the coat of the house", () -> Staff.matron(room, false));
        until("she makes her round", 200, () -> she() != null);
        until("and goes by whoever stands there like one of her own", 600, () -> she() == null);
        after(1, () -> check("without having found anybody", SleepManager.isAsleep(sven.p) && sven.room() == room && sven.count(HotelItems.MINT) == 0));

        after(2, () -> enter("linen_bedroom"));
        inside("the first time", () -> Staff.matron(room, true));
        until("she puts one to bed as she is", 500, () -> she() != null && she().state() == MatronEntity.TUCKS);
        until("but only wags a finger", 100, () -> she() != null && she().state() == MatronEntity.SCOLDS);
        until("and leaves", 500, () -> she() == null);
        after(1, () -> check("nobody has been put out", SleepManager.isAsleep(sven.p) && sven.room() == room && sven.lodger().heldBy == null));

        // ------------------------------------------------------------------------------------------------ the Neighbour
        after(2, () -> enter("bedroom_small"));
        inside("a room with paper on its walls", () -> knock(3));
        until("he knocks three times and listens", 200, () -> he.state() == NeighbourEntity.LISTENS);
        after(4, () -> sven.strike(he.wall()));
        after(8, () -> sven.strike(he.wall()));
        after(8, () -> sven.strike(he.wall()));
        until("three times is right: a hand comes through the paper", 100, () -> he.state() == NeighbourEntity.GIVES);
        after(20, () -> {
            check("the paper is torn there, and there is something in the hand", state(he.wall()).get(Fittings.Wallpaper.TORN) && !he.gift().isEmpty() && Boolean.TRUE.equals(answered));
            gift = he.gift().copy();
            sven.touch(he);
        });
        after(2, () -> {
            sven.gather();
            check("it is one's own now: " + gift, sven.count(gift.getItem()) == gift.getCount() || gift.isOf(HotelItems.TIP) && HotelScreens.purse(sven.p) >= gift.getCount());
        });
        until("and he is gone", 200, () -> !he.isAlive());

        after(2, () -> enter("bedroom_small"));
        inside("another wall", () -> knock(3));
        until("three knocks again", 200, () -> he.state() == NeighbourEntity.LISTENS);
        after(4, () -> sven.strike(he.wall()));
        until("one is not three: he is not pleased", 100, () -> he.state() == NeighbourEntity.FROWNS);
        until("and knocks another number", 200, () -> he.state() == NeighbourEntity.LISTENS && he.count() == 4);
        after(1, () -> {
            check("so far it costs nothing", sven.p.getHealth() == 20.0F);
            BlockPos w = he.wall();
            sven.moveTo(Vec3d.ofBottomCenter(w.offset(he.face()).down()), 0.0F, 0.0F);
        });
        until("nobody answers, and the wall gives way", 400, () -> he.state() == NeighbourEntity.BREAKS || !he.isAlive());
        after(16, () -> check("three hearts for whoever stands before it, and a hole", sven.p.getHealth() == 20.0F - NeighbourEntity.HURTS && state(he.wall()).get(Fittings.Wallpaper.TORN) && Boolean.FALSE.equals(answered)));
        until("then there is quiet", 200, () -> !he.isAlive());

        // ------------------------------------------------------------------------------------------------ those who have overslept
        after(2, () -> enter("flood_sleepers"));
        until("there they sit", 500, () -> chair() != null);
        inside("among those who sleep", () -> {
            check("they do", sleeper() != null && sleeper().isAsleep() && sleeper().state() == OversleeperEntity.SLEEPS);
            sven.p.setSneaking(true);
            for (Entity e : HotelTests.hotel().getEntitiesByType(HotelEntities.OVERSLEEPER, e -> room.space().contains(e.getPos()) && e != chair())) {
                e.discard();
            }
            here = chair().getPos();
            spot = BlockPos.ofFloored(here.add(0.0, 0.1, 0.0));
            check("one of them sits in an armchair", chair().place() == OversleeperEntity.CHAIR && state(spot).isOf(HotelBlocks.ARMCHAIR));
            Vec3d v = HotelBot.beside(HotelTests.hotel(), Vec3d.ofBottomCenter(room.entrance()), spot);
            sven.moveTo(v, 0.0F, 0.0F);
        });
        after(60, () -> {
            check("softly, one can stand beside him", sleeper().isAsleep());
            sven.p.setSneaking(false);
        });
        until("steps beside him, and he turns over", 200, () -> {
            leap();
            return sleeper().state() == OversleeperEntity.STIRS;
        });
        until("and gets up", 200, () -> {
            leap();
            return sleeper().state() == OversleeperEntity.RISES;
        });
        until("chair and all", 60, () -> sleeper().state() == OversleeperEntity.WALKS && !state(spot).isOf(HotelBlocks.ARMCHAIR));
        after(1, () -> {
            check("he is in the book now, and in the booklet", Sonnik.knows(d(sven), "hotel_oversleeper") && record(sven).met("oversleeper"));
            was = sven.lodger().stay.left();
            // a light in the hand, and he comes for it
            HotelTests.hold(sven, new ItemStack(HotelItems.LIGHTER));
            sven.lodger().number = 6;
        });
        until("three times his hand", 1500, () -> {
            OversleeperEntity e = sleeper();
            if (e != null && sven.room() == room && sven.lodger().crossing == null && e.squaredDistanceTo(sven.p) > 2.5) {
                e.refreshPositionAndAngles(sven.p.getX() + 0.9, sven.p.getY(), sven.p.getZ(), 0.0F, 0.0F);
            }
            return sven.lodger().crossing != null || sven.room() != room;
        });
        until("and one comes to oneself in an earlier room", 400, () -> sven.lodger().crossing == null && sven.room() != room && sven.room() != null);
        after(1, () -> check("before the door three numbers back, and the night is a minute shorter (" + sven.lodger().number + ", " + (was - sven.lodger().stay.left()) + ")", sven.lodger().number == FloorPlan.before(FloorPlan.back(6, Hotel.OVERSLEPT_BACK)) && was - sven.lodger().stay.left() >= Hotel.OVERSLEPT));

        after(2, () -> enter("flood_sleepers"));
        until("there they sit again", 500, () -> chair() != null);
        inside("among them again", () -> {
            for (Entity e : HotelTests.hotel().getEntitiesByType(HotelEntities.OVERSLEEPER, e -> room.space().contains(e.getPos()) && e != chair())) {
                e.discard();
            }
            sven.p.setSneaking(true);
            sven.p.attack(sleeper());
        });
        until("a blow wakes him too", 60, () -> sleeper() != null && sleeper().state() == OversleeperEntity.WALKS);
        after(1, () -> {
            check("and he can be hurt, alone of all of them", sleeper().getHealth() < sleeper().getMaxHealth() && sleeper().getMaxHealth() == 36.0F);
            // away from him, behind a wall of quiet, with a lamp burning beside him
            Vec3d p = sleeper().getPos();
            spot = BlockPos.ofFloored(p.add(1.0, 0.1, 0.0));
            room.set(spot, HotelBlocks.TABLE_LAMP.getDefaultState().with(com.windykindy49.dreamrift.hotel.block.HotelLamp.LIT, true));
            sven.moveTo(Vec3d.ofBottomCenter(room.entrance()), 0.0F, 0.0F);
        });
        until("by a lamp, when it is quiet, he falls asleep again", 700, () -> sleeper() != null && sleeper().isAsleep());
        after(1, () -> {
            sven.p.getInventory().clear();
            HotelTests.hold(sven, new ItemStack(Items.IRON_SWORD));
            sven.moveTo(sleeper().getPos().add(1.2, 0.0, 0.0), 90.0F, 0.0F);
        });
        until("struck often enough, he sleeps for good", 900, () -> {
            OversleeperEntity e = sleeper();
            if (e == null) {
                return true;
            }
            sven.p.setHealth(20.0F);
            sven.lodger().touches = 0;
            if (now() % 14 == 0) {
                e.damage(sven.p.getDamageSources().playerAttack(sven.p), 6.0F);
            }
            return false;
        });
        after(4, () -> {
            Box about = room.space();
            check("and something is left of him", !HotelTests.hotel().getEntitiesByClass(net.minecraft.entity.ItemEntity.class, about, e -> true).isEmpty());
        });

        // ------------------------------------------------------------------------------------------------ what one cannot explain
        after(2, () -> enter("bedroom_small"));
        inside("in a bedroom", () -> {
            lie();
            was = sven.lodger().tremble;
            Scares.now(room, 6);
        });
        until("somebody sits down on the edge of the bed", 200, () -> sven.lodger().tremble > was + 8.0F);
        after(2, () -> {
            check("there is nobody", find(HotelEntities.MATRON) == null && find(HotelEntities.OVERSLEEPER) == null);
            enter("corridor");
        });
        inside("in a corridor", () -> {
            Room.Place w = wall();
            check("with paper on its walls", w != null);
            sven.moveTo(Vec3d.ofBottomCenter(w.pos().offset(w.facing()).down()), 0.0F, 0.0F);
            Scares.now(room, 8);
        });
        until("hands come out of the paper after whoever goes by", 60, () -> find(HotelEntities.NEIGHBOUR) != null && find(HotelEntities.NEIGHBOUR).state() == NeighbourEntity.HANDS);
        until("and are gone again", 200, () -> find(HotelEntities.NEIGHBOUR) == null);
        after(1, () -> check("without having hurt anybody", sven.p.getHealth() == 20.0F));
        after(2, () -> enter("many_doors"));
        inside("in a corridor of other people's doors", () -> {
            RoomDoor d = room.doors.stream().filter(x -> x.role == RoomDoor.Role.SHUT && x.hangs()).findFirst().orElse(null);
            check("one of them is never opened", d != null);
            spot = d.pos;
            Vec3d front = Vec3d.ofBottomCenter(d.pos.offset(d.facing.getOpposite(), 3));
            sven.moveTo(front, 0.0F, 0.0F);
            sven.look(d.middle());
            Scares.now(room, 7);
        });
        after(6, () -> {
            HotelTests.hotel().getBlockEntity(spot);
            was = sven.lodger().tremble;
            sven.moveTo(sven.p.getPos().lerp(Vec3d.ofBottomCenter(spot), 0.55), sven.p.getYaw(), 0.0F);
        });
        until("somebody has looked out through the spy hole, and draws back", 100, () -> sven.lodger().tremble > was + 5.0F);

        after(2, () -> {
            Scares.CHANCE = chance;
            SleepManager.wake(sven.p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(3, () -> check("Sven has woken", !SleepManager.isAsleep(sven.p)));
        after(1, () -> sven.leaveGame());
    }

    private static OversleeperEntity chair() {
        return HotelTests.hotel().getEntitiesByType(HotelEntities.OVERSLEEPER, e -> e.isAlive() && room.space().contains(e.getPos()) && e.place() == OversleeperEntity.CHAIR).stream().findFirst().orElse(null);
    }

    /** Up into the air and down again: what the house takes for a leap. */
    private static void leap() {
        boolean up = now() % 6 == 0;
        Vec3d p = sven.p.getPos();
        double floor = Math.floor(p.y + 0.3);
        sven.p.refreshPositionAndAngles(p.x, up ? floor + 0.5 : floor + 0.001, p.z, sven.p.getYaw(), sven.p.getPitch());
        sven.p.setOnGround(!up);
    }

    /** The lowest block over the floor beneath this one that is no water. */
    private static BlockState lowest(BlockPos p) {
        BlockPos q = p;
        while (state(q).isOf(HotelBlocks.HIGH_WATER)) {
            q = q.down();
        }
        return state(q);
    }

    private static void knock(int times) {
        Room.Place w = wall();
        check("there is a wall for him", w != null);
        answered = null;
        he = Staff.neighbour(room, w.pos(), w.facing(), times, false, ok -> answered = ok);
        Vec3d v = Vec3d.ofBottomCenter(w.pos().offset(w.facing()).down());
        sven.moveTo(v, 0.0F, 0.0F);
        check("there is a chapter about him", Sonnik.knows(d(sven), "hotel_neighbour") && record(sven).met("neighbour"));
    }

    /** Where the carpet begins to climb the wall: below, or in the room above. */
    private static BlockPos carpet(boolean above) {
        int half = room.plan.sy / 2;
        for (BlockPos p : BlockPos.iterate(room.at.up(above ? half : 0), room.at.add(room.plan.sx - 1, above ? room.plan.sy - 1 : half - 1, room.plan.sz - 1))) {
            BlockState st = state(p);
            if (st.getBlock() instanceof Upper.Climbing && st.get(Upper.Climbing.BEND) == Upper.Climbing.Bend.FOOT) {
                return p.toImmutable();
            }
        }
        Dreamrift.LOG.error("SELFTEST note: no carpet climbs a wall " + (above ? "above" : "below"));
        return room.entrance();
    }

    private static void climb() {
        Direction wall = state(spot).get(Upper.Climbing.FACING);
        sven.moveTo(Vec3d.ofBottomCenter(spot).add(wall.getOffsetX() * 0.17, 0.0, wall.getOffsetZ() * 0.17), wall.asRotation(), 0.0F);
    }
}
