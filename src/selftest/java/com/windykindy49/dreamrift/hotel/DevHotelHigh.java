package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.hotel.DevHotelShots.Y;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.add;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.b;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.eye;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.look;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.room;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.seen;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.stand;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.viewer;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.when;

import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.block.Upper;
import com.windykindy49.dreamrift.hotel.entity.GiantEntity;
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
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/** The showroom above the twentieth number: every room (u_), its landings (o_), who walks there (n_), what happens there (y_), what of it comes home (z_). Never shipped. */
final class DevHotelHigh {
    private DevHotelHigh() {
    }

    private static <T extends Entity> T find(EntityType<T> type) {
        return room.world().getEntitiesByType(type, e -> e.isAlive() && room.space().expand(2.0).contains(e.getPos())).stream().findFirst().orElse(null);
    }

    private static int bent;
    private static boolean sent;

    /** Has somebody come in as soon as the one who looks has their eyes open; true from then on. */
    private static boolean calls(Runnable who) {
        if (!sent && DevHotelShots.open && room.age > 6) {
            who.run();
            sent = true;
        }
        return sent;
    }

    private static void ghost() {
        viewer.stopRiding();
        viewer.closeHandledScreen();
        viewer.changeGameMode(GameMode.SPECTATOR);
        DevHotelShots.back = false;
    }

    private static void guest() {
        viewer.stopRiding();
        viewer.closeHandledScreen();
        viewer.changeGameMode(GameMode.ADVENTURE);
        viewer.setHealth(20.0F);
        viewer.clearStatusEffects();
        DevHotelShots.back = false;
    }

    private static Vec3d in(double x, double y, double z) {
        return Vec3d.of(room.at).add(x, y, z);
    }

    /** From so far before somebody's face, a little to one side. */
    private static void before(Entity e, double away, double aside, double up, double at) {
        Vec3d f = Vec3d.fromPolar(0.0F, e.getYaw()), s = new Vec3d(-f.z, 0.0, f.x);
        look(room.world(), e.getPos().add(f.multiply(away)).add(s.multiply(aside)).add(0.0, up, 0.0), e.getPos().add(0.0, at, 0.0));
    }

    // ------------------------------------------------------------------------------------------------ who walks there

    static void people() {
        for (int s : new int[]{MatronEntity.WALKS, MatronEntity.LISTENS, MatronEntity.FINDS, MatronEntity.TUCKS, MatronEntity.SCOLDS}) {
            DevHotelShots.one("n_matron_" + s, HotelEntities.MATRON, "STATE=" + s, 28.0, 6.0, 1.55);
        }
        DevHotelShots.one("n_matron_back", HotelEntities.MATRON, "STATE=0", 205.0, 10.0, 1.55);
        for (int k = 0; k < 4; k++) {
            DevHotelShots.one("n_oversleeper_" + k, HotelEntities.OVERSLEEPER, "STATE=3;PLACE=3;LOOK=" + k, 24.0 + k * 12.0, 8.0, 1.35);
        }
        DevHotelShots.one("n_oversleeper_back", HotelEntities.OVERSLEEPER, "STATE=3;PLACE=3;LOOK=1", 205.0, 12.0, 1.35);
        DevHotelShots.one("n_oversleeper_touches", HotelEntities.OVERSLEEPER, "STATE=4;PLACE=3;LOOK=0", 40.0, 6.0, 1.35);
        DevHotelShots.one("n_paperer", HotelEntities.PAPERER, "STATE=1", 30.0, 6.0, 1.2);
    }

    // ------------------------------------------------------------------------------------------------ what happens there

    static void happens() {
        // ---- the Matron at her work
        when("y_matron_comes", 4, false, () -> {
            guest();
            room = HotelTests.put(eye, "linen_night");
            stand(Vec3d.ofBottomCenter(room.entrance().add(0, 0, 4)), 0.0F, 4.0F);
        }, () -> room.age > 90);
        when("y_matron_ward", 2, false, () -> {
            ghost();
            sent = false;
            Vec3d c = room.space().getCenter();
            look(room.world(), new Vec3d(c.x + 1.0, room.at.getY() + 2.7, room.at.getZ() + 10.0), new Vec3d(c.x, room.at.getY() + 1.7, room.at.getZ() + 3.0));
        }, () -> calls(() -> Staff.matron(room, false)) && find(HotelEntities.MATRON) != null && find(HotelEntities.MATRON).age > 24);
        when("y_matron_bends", 1, false, () -> {
            guest();
            sent = false;
            room = HotelTests.put(eye, "linen_bedroom");
            lie();
        }, () -> {
            MatronEntity m = calls(() -> Staff.matron(room, false)) ? find(HotelEntities.MATRON) : null;
            if (m == null || m.state() != MatronEntity.BENDS) {
                bent = 0;
                return false;
            }
            Vec3d to = m.getPos().subtract(viewer.getPos()).withAxis(Direction.Axis.Y, 0.0).normalize();
            DevHotelShots.aim = viewer.getEyePos().add(to.multiply(0.42)).add(0.0, 0.36, 0.0);
            return ++bent > 16;
        });
        when("y_matron_finds", 1, false, () -> {
            guest();
            sent = false;
            bent = 0;
            room = HotelTests.put(eye, "linen_twin");
            stand(Vec3d.ofBottomCenter(room.entrance().add(0, 0, room.plan.sz / 2)), 180.0F, -8.0F);
        }, () -> {
            MatronEntity m = calls(() -> Staff.matron(room, false)) ? find(HotelEntities.MATRON) : null;
            if (m != null) {
                DevHotelShots.aim = m.getPos().add(0.0, 2.3, 0.0);
            }
            return m != null && m.state() == MatronEntity.FINDS && ++bent > 9;
        });

        // ---- those who have overslept
        when("y_sleepers", 6, false, () -> {
            ghost();
            room = HotelTests.put(eye, "flood_sleepers");
            Vec3d c = room.space().getCenter();
            look(room.world(), new Vec3d(c.x, room.at.getY() + 2.6, room.at.getZ() + 1.6), new Vec3d(c.x, room.at.getY() + 2.4, room.at.getZ() + room.plan.sz));
        }, () -> room.age > 60);
        for (int place : new int[]{OversleeperEntity.CHAIR, OversleeperEntity.AFLOAT}) {
            when("y_sleeper_" + place, 6, false, () -> {
                ghost();
                since = room.age;
            }, () -> {
                OversleeperEntity e = room.world().getEntitiesByType(HotelEntities.OVERSLEEPER, x -> room.contains(x.getPos()) && x.place() == place).stream().findFirst().orElse(null);
                if (e != null) {
                    before(e, place == OversleeperEntity.CHAIR ? 1.9 : 2.2, 0.8, place == OversleeperEntity.CHAIR ? 1.3 : -1.1, place == OversleeperEntity.CHAIR ? 0.9 : 0.1);
                }
                return room.age > since + 30;
            });
        }
        when("y_sleeper_rises", 6, false, () -> {
            OversleeperEntity e = room.world().getEntitiesByType(HotelEntities.OVERSLEEPER, x -> room.contains(x.getPos()) && x.place() == OversleeperEntity.CHAIR).stream().findFirst().orElse(null);
            if (e != null) {
                before(e, 3.2, 0.9, 1.6, 1.1);
                e.damage(room.world().getDamageSources().generic(), 1.0F);
            }
        }, () -> room.world().getEntitiesByType(HotelEntities.OVERSLEEPER, x -> room.contains(x.getPos()) && x.state() == OversleeperEntity.WALKS).size() > 0);

        // ---- the Neighbour
        when("y_neighbour_knocks", 1, false, () -> {
            ghost();
            room = HotelTests.put(eye, "lesson_neighbour");
            knocker(4);
        }, () -> find(HotelEntities.NEIGHBOUR) != null && find(HotelEntities.NEIGHBOUR).state() == NeighbourEntity.KNOCKS && find(HotelEntities.NEIGHBOUR).age % 13 == 6);
        when("y_neighbour_gives", 18, false, () -> {
        }, () -> {
            NeighbourEntity n = find(HotelEntities.NEIGHBOUR);
            if (n != null && n.state() == NeighbourEntity.LISTENS && n.answers() < n.count() && room.age % 7 == 0) {
                NeighbourEntity.heard(eye.lodger(), n.wall());
            }
            return n != null && n.state() == NeighbourEntity.GIVES;
        });
        when("y_neighbour_breaks", 16, false, () -> {
            room = HotelTests.put(eye, "bedroom_small");
            knocker(2);
        }, () -> find(HotelEntities.NEIGHBOUR) != null && find(HotelEntities.NEIGHBOUR).state() == NeighbourEntity.BREAKS);
        when("y_hands", 24, false, () -> {
            guest();
            room = HotelTests.put(eye, "corridor");
            stand(Vec3d.ofBottomCenter(room.entrance().add(1, 0, 6)), -50.0F, 0.0F);
            Scares.now(room, 8);
        }, () -> find(HotelEntities.NEIGHBOUR) != null);

        // ---- the room that breathes: out, on its way, met
        for (int k = 0; k < 4; k++) {
            double want = new double[]{0.0, 0.45, 0.98, 0.98}[k];
            int n = k;
            when("y_breath_" + k, 0, false, () -> {
                ghost();
                if (n == 0) {
                    room = HotelTests.put(eye, "breathing");
                }
                Vec3d e = Vec3d.ofBottomCenter(room.entrance());
                look(room.world(), n == 3 ? e.add(-2.6, 1.6, 15.0) : e.add(0.0, 1.62, 0.2), n == 3 ? e.add(2.0, 1.4, 17.6) : e.add(0.0, 1.5, 14.0));
            }, () -> room.age > 60 && room.kind instanceof Linen.Breathing b && Math.abs(b.in() - want) < 0.05);
        }

        // ---- the mirror: one looks into it, on one's own feet
        when("y_mirror", 20, false, () -> {
            guest();
            room = HotelTests.put(eye, "mirror");
            stand(in(room.flip ? room.plan.sx - 5.5 : 5.5, 1.0, 6.5), room.flip ? 90.0F : -90.0F, 2.0F);
        }, () -> room.age > 40);
        when("y_mirror_near", 20, false, () -> stand(in(room.flip ? room.plan.sx - 7.4 : 7.4, 1.0, 4.5), room.flip ? 90.0F : -90.0F, 4.0F), () -> true);
        when("y_mirror_hands", 6, false, () -> {
            Linen.Mirror m = (Linen.Mirror)room.kind;
            Room.Place k = room.spot("key");
            m.other().setPosition(Vec3d.ofBottomCenter(k.pos().down()).add(0.0, 0.0, -1.0));
        }, () -> room.kind instanceof Linen.Mirror m && m.given());

        // ---- the rain that stands
        when("y_downpour", 8, false, () -> {
            guest();
            room = HotelTests.put(eye, "downpour");
            stand(Vec3d.ofBottomCenter(room.entrance().add(0, 0, 1)), room.flip ? 25.0F : -25.0F, 8.0F);
        }, () -> room.age > 50);
        when("y_downpour_runs", 0, false, () -> eye.use(room.spot("clock").pos()), () -> room.kind instanceof Flooded.Downpour d && d.running() && room.spots("drop_a").stream().noneMatch(p -> room.world().getBlockState(p.pos()).isOf(HotelBlocks.DROP)));
        when("y_downpour_clock", 8, false, () -> {
            ghost();
            Vec3d c = room.spot("clock").pos().toCenterPos();
            look(room.world(), c.add(room.flip ? -2.4 : 2.4, 1.3, -3.0), new Vec3d(room.space().getCenter().x, room.at.getY() + 8.0, room.space().getCenter().z + 2.0));
        }, () -> room.kind instanceof Flooded.Downpour d && !d.running() && d.second());

        // ---- the carpet that goes up the wall: before it, in the middle of the turn, after it
        when("y_flip_0", 6, false, () -> {
            guest();
            room = HotelTests.put(eye, "flip_hall");
            BlockPos foot = carpet();
            Direction wall = room.world().getBlockState(foot).get(Upper.Climbing.FACING);
            stand(Vec3d.ofBottomCenter(foot.offset(wall.getOpposite(), 3)), wall.asRotation(), 4.0F);
        }, () -> room.age > 60);
        for (int k = 1; k < 4; k++) {
            int n = k;
            when("y_flip_" + k, n == 1 ? 3 : n == 2 ? 5 : 30, false, () -> {
                if (n == 1) {
                    BlockPos foot = carpet();
                    Direction wall = room.world().getBlockState(foot).get(Upper.Climbing.FACING);
                    stand(Vec3d.ofBottomCenter(foot).add(wall.getOffsetX() * 0.18, 0.0, 0.0), wall.asRotation(), 4.0F);
                }
            }, () -> room.kind instanceof Upside.Flip f && f.times() > 0);
        }

        // ---- the picture, from without and from within
        when("y_painting", 8, false, () -> {
            guest();
            room = HotelTests.put(eye, "painting");
            stand(Vec3d.ofBottomCenter(room.spot("canvas").pos().north(5)), 0.0F, 0.0F);
        }, () -> room.age > 40);
        when("y_painting_in", 8, false, () -> stand(room.spot("inside").floor().add(0.0, 0.0, 2.0), 0.0F, 0.0F), () -> true);
        when("y_painting_far", 8, false, () -> {
            ghost();
            Vec3d c = room.spot("inside").floor();
            look(room.world(), c.add(1.6, 2.2, 6.0), c.add(-0.6, 1.2, 16.0));
        }, () -> true);

        // ---- the tree with doors on it
        when("y_tree", 8, false, () -> {
            guest();
            room = HotelTests.put(eye, "door_tree");
            stand(Vec3d.ofBottomCenter(room.entrance().add(0, 0, 3)), room.flip ? 40.0F : -40.0F, -14.0F);
        }, () -> room.age > 60);
        when("y_tree_bud", 8, false, () -> {
            ghost();
            Garden.DoorTree.Fruit f = ((Garden.DoorTree)room.kind).fruits().get(0);
            look(room.world(), f.pos.toCenterPos().add(0.8, -1.2, f.pos.getZ() > room.space().getCenter().z ? -2.0 : 2.0), f.pos.toCenterPos());
        }, () -> true);
        when("y_tree_doorway", 8, false, () -> {
            Vec3d c = room.exit.middle();
            look(room.world(), c.add(1.2, 0.6, -3.4), c.add(0.0, 0.5, 0.0));
        }, () -> true);

        // ---- the giant
        when("y_giant", 8, false, () -> {
            guest();
            room = HotelTests.put(eye, "giant");
            stand(Vec3d.ofBottomCenter(room.entrance().add(0, 0, 1)), room.flip ? 30.0F : -30.0F, -14.0F);
        }, () -> room.age > 80);
        when("y_giant_above", 8, false, () -> {
            ghost();
            GiantEntity g = ((Garden.Giant)room.kind).giant();
            look(room.world(), g.getPos().add(7.0, 9.0, -13.0), g.getPos().add(0.0, 1.0, 0.0));
        }, () -> true);
        when("y_giant_wakes", 1, false, () -> {
            GiantEntity g = ((Garden.Giant)room.kind).giant();
            Vec3d on = Vec3d.of(Direction.fromRotation(g.getYaw()).getVector());
            look(room.world(), g.getPos().add(on.multiply(-6.0)).add(room.flip ? 5.0 : -5.0, 7.5, 0.0), g.getPos().add(on.multiply(1.0)).add(0.0, 2.0, 0.0));
            since = 0;
        }, () -> {
            // (he would go on sleeping, for there is nobody he could hear)
            ((Garden.Giant)room.kind).giant().setState(GiantEntity.REACHES);
            return DevHotelShots.open && ++since > 26;
        });
        when("y_giant_under", 8, false, () -> {
            Vec3d c = room.space().getCenter();
            look(room.world(), new Vec3d(c.x, room.at.getY() + 2.2, room.at.getZ() + 9.0), new Vec3d(c.x + 2.0, room.at.getY() + 1.8, room.at.getZ() + 30.0));
        }, () -> true);
        when("y_giant_reaches", 24, false, () -> {
            guest();
            Room.Place h = room.spot("hand");
            stand(h.floor().add(room.flip ? 6.0 : -3.0, 0.0, -6.0).withAxis(Direction.Axis.Y, room.entrance().getY()), 0.0F, -10.0F);
        }, () -> {
            for (int i = 0; i < 3; i++) {
                viewer.setPosition(viewer.getX(), room.entrance().getY() + (room.age % 4 < 2 ? 0.55 : 0.0), viewer.getZ());
            }
            return room.kind instanceof Garden.Giant g && g.giant().state() == GiantEntity.REACHES;
        });

        // ---- one's own bedroom
        when("y_own", 10, false, () -> {
            guest();
            room = HotelTests.put(eye, "own_bedroom");
        }, () -> room.kind instanceof OwnRoom o && o.copied());
        when("y_own_home", 10, false, () -> {
            OwnRoom o = (OwnRoom)room.kind;
            if (o.stand() != null) {
                Vec3d s = Vec3d.ofBottomCenter(o.stand()), bed = room.spot("home").pos().add(9, 0, 9).toCenterPos();
                viewer.changeGameMode(GameMode.SPECTATOR);
                look(room.world(), s.add(s.subtract(bed).multiply(1.0, 0.0, 1.0).normalize().multiply(1.5)).add(0.0, 1.9, 0.0), bed);
            }
        }, () -> true);

        // ---- somebody looks out through a door that is never opened
        when("y_eye", 20, false, () -> {
            guest();
            room = HotelTests.put(eye, "many_doors");
            RoomDoor d = room.doors.stream().filter(x -> x.role == RoomDoor.Role.SHUT && x.hangs()).findFirst().orElse(room.exit);
            if (room.world().getBlockEntity(d.pos) instanceof com.windykindy49.dreamrift.hotel.block.HotelDoorBlock.Entity e) {
                // (so long that it has been open for a while when the picture is taken)
                e.eye(100);
            }
            Vec3d front = Vec3d.ofBottomCenter(d.pos.offset(d.facing.getOpposite(), 1)).add(0.0, 0.0, 0.3);
            Vec3d to = d.middle().subtract(front).multiply(1.0, 0.0, 1.0);
            stand(front, (float)Math.toDegrees(Math.atan2(-to.x, to.z)), -14.0F);
        }, () -> true);

        // ---- somebody behind the washing: from the other side of the nearest sheet
        when("y_shades", 1, false, () -> {
            ghost();
            room = HotelTests.put(eye, "linen_drying");
        }, () -> {
            com.windykindy49.dreamrift.hotel.entity.ShadeEntity e = find(HotelEntities.SHADE);
            if (e == null) {
                return false;
            }
            BlockPos at = e.getBlockPos();
            for (Direction d : Direction.Type.HORIZONTAL) {
                for (int i = 1; i <= 2; i++) {
                    BlockState st = room.world().getBlockState(at.offset(d, i).up());
                    if (st.isOf(com.windykindy49.dreamrift.hotel.HotelBlocks.SHEET) && room.space().contains(at.offset(d, i + 2).toCenterPos())) {
                        look(room.world(), Vec3d.ofBottomCenter(at.offset(d, i + 2)).add(0.0, 1.6, 0.0), e.getPos().add(0.0, 1.2, 0.0));
                        return e.shown > 0.98F && ++bent > 6;
                    }
                }
            }
            bent = 0;
            return false;
        });

        // ---- the screens there are up there
        seen("y_s_lift", 20, () -> {
            guest();
            room = eye.lodger().stay.anchor(0);
            Folds.to(viewer, room.spot("lift_out").floor(), 0.0F);
            HotelTests.record(eye).reach(60);
            HotelTests.record(eye).addTips(7);
            HotelScreens.openLift(viewer, 0);
        });
        seen("y_s_desk", 20, () -> HotelScreens.openDesk(viewer, 30));
        seen("y_s_floors", 20, () -> {
            viewer.closeHandledScreen();
            HotelNet.floors(viewer, viewer.getBlockPos(), List.of("1", "2", "77", "4", "5"), 1);
        });
        seen("y_s_dial", 20, () -> HotelNet.askWhom(viewer, viewer.getBlockPos()));
        seen("y_s_rules", 20, () -> {
            for (String met : Rulebook.LINES) {
                HotelGuest.of(viewer).meet(met);
            }
            HotelNet.openRules(viewer);
        });
        seen("y_s_end", 10, DevHotelShots.Seen::shut);

        // ---- the chapters of the book that tell of it, as they lie open
        for (String c : List.of("linen", "linen/1", "flood", "upside", "garden", "matron", "matron/1", "oversleeper", "oversleeper/1", "neighbour", "room_breathing", "room_mirror", "room_downpour", "room_flip", "room_painting",
            "room_door_tree", "room_giant", "room_own", "livery", "through_door", "watering_can", "phone", "plan_lift", "plan_lift/1", "guest_card", "out", "out/1", "cloakroom", "cloakroom/1", "cloakroom/2")) {
            String[] at = c.split("/");
            seen("b_" + c.replace('/', '_'), 6, () -> DevHotelShots.Seen.book("hotel_" + at[0], at.length > 1 ? Integer.parseInt(at[1]) : 0));
        }
        seen("b_zz_end", 5, DevHotelShots.Seen::shut);
    }

    private static int since;

    /** Has the Neighbour knock on the first wall there is for him, and looks at it aslant. */
    private static void knocker(int times) {
        for (BlockPos p : BlockPos.iterate(room.at.up(2).add(0, 0, 3), room.at.add(room.plan.sx - 1, 2, room.plan.sz - 1))) {
            for (Direction f : Direction.Type.HORIZONTAL) {
                if (room.within(p.offset(f, 3)) && NeighbourEntity.fits(room.world(), p, f) && room.world().isAir(p.offset(f, 3))) {
                    Staff.neighbour(room, p.toImmutable(), f, times, false, null);
                    Direction s = f.rotateYClockwise();
                    Vec3d c = p.toCenterPos();
                    look(room.world(), c.add(f.getOffsetX() * 2.6 + s.getOffsetX() * 1.5, 0.35, f.getOffsetZ() * 2.6 + s.getOffsetZ() * 1.5), c);
                    return;
                }
            }
        }
    }

    private static void lie() {
        for (BlockPos p : BlockPos.iterate(room.at, room.at.add(room.plan.sx - 1, 3, room.plan.sz - 1))) {
            if (room.world().getBlockState(p).isOf(HotelBlocks.BED)) {
                Vec3d v = HotelBot.beside(room.world(), Vec3d.ofBottomCenter(room.entrance()), p.toImmutable());
                if (v != null) {
                    stand(v, 0.0F, 0.0F);
                    eye.use(p.toImmutable());
                    return;
                }
            }
        }
    }

    private static BlockPos carpet() {
        for (BlockPos p : BlockPos.iterate(room.at, room.at.add(room.plan.sx - 1, room.plan.sy / 2 - 1, room.plan.sz - 1))) {
            BlockState st = room.world().getBlockState(p);
            if (st.getBlock() instanceof Upper.Climbing && st.get(Upper.Climbing.BEND) == Upper.Climbing.Bend.FOOT) {
                return p.toImmutable();
            }
        }
        return room.entrance();
    }

    // ------------------------------------------------------------------------------------------------ what comes home

    private static void put(ServerWorld w, int x, int y, int z, BlockState s) {
        w.setBlockState(new BlockPos(x, Y + y, z), s, Block.NOTIFY_ALL);
    }

    static void home() {
        add("z_doors", 40, () -> {
            ghost();
            ServerWorld w = DevHotelShots.daylight();
            for (int x = -5; x <= 5; x++) {
                for (int y = 0; y < 4; y++) {
                    put(w, x, y, 3, b(y == 0 ? "panel_navy" : "wallpaper_moth_blue").getDefaultState());
                }
            }
            java.util.UUID pair = java.util.UUID.randomUUID();
            for (int x : new int[]{-2, 2}) {
                BlockState d = HotelBlocks.THROUGH_DOOR.getDefaultState().with(DoorBlock.FACING, Direction.SOUTH);
                BlockPos p = new BlockPos(x, Y, 3);
                w.setBlockState(p, d, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                w.setBlockState(p.up(), d.with(DoorBlock.HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                ItemStack s = new ItemStack(HotelBlocks.THROUGH_DOOR);
                s.getOrCreateNbt().putUuid("Pair", pair);
                HotelBlocks.THROUGH_DOOR.onPlaced(w, p, d, viewer, s);
            }
            ((DoorBlock)HotelBlocks.THROUGH_DOOR).setOpen(viewer, w, w.getBlockState(new BlockPos(2, Y, 3)), new BlockPos(2, Y, 3), true);
            look(w, new Vec3d(1.8, Y + 1.7, -1.4), new Vec3d(0.8, Y + 1.1, 3.0));
        });
        add("z_lift", 40, () -> {
            ServerWorld w = DevHotelShots.daylight();
            for (int x = -3; x <= 3; x++) {
                for (int z = 0; z <= 4; z++) {
                    for (int y = 0; y <= 3; y++) {
                        boolean wall = Math.abs(x) >= 2 || z == 0 || z == 4 || y == 3;
                        put(w, x, y, z, wall ? b(y == 0 ? "panel_mahogany" : y == 3 ? "ceiling" : "wallpaper_stripe_red").getDefaultState() : Blocks.AIR.getDefaultState());
                    }
                }
            }
            for (int k = 0; k < 2; k++) {
                BlockState d = HotelBlocks.LIFT_DOOR.getDefaultState().with(Furniture.FACING, Direction.NORTH).with(Furniture.PART, k == 0 ? Furniture.Part.LEFT : Furniture.Part.RIGHT).with(Furniture.OPEN, k < 2);
                BlockPos p = new BlockPos(-k, Y, 0);
                w.setBlockState(p, d, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                w.setBlockState(p.up(), d.with(Furniture.HALF, DoubleBlockHalf.UPPER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
            put(w, 1, 1, 2, HotelBlocks.LIFT_PANEL.getDefaultState().with(Furniture.FACING, Direction.WEST));
            put(w, 0, 2, -1, HotelBlocks.LIFT_DIAL.getDefaultState().with(Furniture.FACING, Direction.NORTH));
            put(w, 2, 1, -1, HotelBlocks.PLATE.getDefaultState().with(Fittings.Plate.FACING, Direction.NORTH));
            if (w.getBlockEntity(new BlockPos(2, Y + 1, -1)) instanceof Fittings.Numbered n) {
                n.set("2");
            }
            put(w, 0, 1, 3, b("sconce").getDefaultState().with(Furniture.FACING, Direction.NORTH));
            look(w, new Vec3d(1.9, Y + 1.7, -3.6), new Vec3d(-0.1, Y + 1.3, 0.5));
        });
        add("z_lift_within", 20, () -> look(viewer.getServerWorld(), new Vec3d(-0.8, Y + 1.7, 3.2), new Vec3d(1.6, Y + 1.4, 1.6)));
        add("z_phone", 30, () -> {
            ServerWorld w = DevHotelShots.daylight();
            for (int x = -2; x <= 3; x++) {
                put(w, x, 0, 1, b("panel_walnut").getDefaultState());
                put(w, x, 1, 1, b("wallpaper_sprig_green").getDefaultState());
                put(w, x, 2, 1, b("wallpaper_sprig_green").getDefaultState());
            }
            put(w, 0, 0, 0, b("nightstand").getDefaultState().with(Furniture.FACING, Direction.NORTH));
            put(w, 0, 1, 0, HotelBlocks.PHONE.getDefaultState().with(Furniture.FACING, Direction.NORTH));
            if (w.getBlockEntity(new BlockPos(0, Y + 1, 0)) instanceof Fittings.Numbered n) {
                n.set("207");
            }
            look(w, new Vec3d(1.5, Y + 2.0, -1.5), new Vec3d(0.5, Y + 1.2, 0.5));
        });
        add("z_sheets", 30, () -> {
            ServerWorld w = DevHotelShots.daylight();
            for (int k = 0; k < 3; k++) {
                for (int x = -2; x <= 2; x++) {
                    for (int y = 0; y < 3; y++) {
                        BlockState st = HotelBlocks.SHEET.getDefaultState().with(Furniture.FACING, Direction.NORTH).with(Furniture.COLOR, k == 0 ? net.minecraft.util.DyeColor.WHITE : k == 1 ? net.minecraft.util.DyeColor.LIGHT_BLUE : net.minecraft.util.DyeColor.PINK)
                            .with(Upper.Sheet.HEIGHT, y == 0 ? Furniture.Curtain.Height.BOTTOM : y == 1 ? Furniture.Curtain.Height.MIDDLE : Furniture.Curtain.Height.TOP).with(Upper.Sheet.PARTED, k == 0 && x == 0);
                        w.setBlockState(new BlockPos(x + k, Y + y, k * 2), st, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    }
                }
            }
            look(w, new Vec3d(-2.4, Y + 1.9, -3.6), new Vec3d(1.0, Y + 1.3, 1.5));
        });
        seen("z_livery", 30, () -> {
            guest();
            ServerWorld w = DevHotelShots.daylight();
            viewer.changeGameMode(GameMode.ADVENTURE);
            viewer.equipStack(EquipmentSlot.HEAD, new ItemStack(HotelItems.LIVERY_CAP));
            viewer.equipStack(EquipmentSlot.CHEST, new ItemStack(HotelItems.LIVERY_COAT));
            viewer.equipStack(EquipmentSlot.FEET, ItemStack.EMPTY);
            HotelTests.hold(eye, new ItemStack(HotelItems.CAN));
            look(w, new Vec3d(0.5, Y + 1.62, -1.0), new Vec3d(0.5, Y + 1.3, 6.0));
            DevHotelShots.back = true;
        });
        seen("z_can", 20, () -> DevHotelShots.back = false);
        add("z_end", 5, () -> {
            viewer.getInventory().clear();
            ghost();
        });
    }
}
