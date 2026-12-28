package com.windykindy49.dreamrift.waking;

import static com.windykindy49.dreamrift.DevWakingDoor.after;
import static com.windykindy49.dreamrift.DevWakingDoor.check;
import static com.windykindy49.dreamrift.DevWakingDoor.note;
import static com.windykindy49.dreamrift.waking.DevWaking.d;
import static com.windykindy49.dreamrift.waking.DevWaking.home;
import static com.windykindy49.dreamrift.waking.DevWaking.ow;
import static com.windykindy49.dreamrift.waking.DevWaking.p;
import static com.windykindy49.dreamrift.waking.DevWaking.sleep;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.item.MidnightItems;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** The checks of the second, the third and the fourth morning, and of two in one night. */
final class DevScenes {
    private DevScenes() {
    }

    /** The coin is under the pillow, and so many mornings have been seen through. */
    static void ready(int stage) {
        if (d().count(MidnightItems.WINS) < 1) {
            d().bump(MidnightItems.WINS, 1);
        }
        WakingData.coin(d(), WakingData.UNDER, home.head, "minecraft:overworld");
        WakingData.stage(d(), stage);
    }

    static Morning m() {
        return Morning.of(p.getUuid());
    }

    static ServerWorld ww() {
        return WakingWorld.world(p.getServer());
    }

    static void look(Vec3d at) {
        Vec3d eye = p.getEyePos();
        p.setYaw(Way.yaw(eye, at));
        p.setHeadYaw(p.getYaw());
        p.setPitch(Way.pitch(eye, at));
    }

    static void to(Vec3d at) {
        p.networkHandler.requestTeleport(at.x, at.y, at.z, p.getYaw(), p.getPitch());
        p.setPosition(at);
    }

    // ------------------------------------------------------------------------------------------------ the day log and yesterday

    static void yesterday(MinecraftServer server) {
        List<Vec3d> walk = new ArrayList<>();
        BlockPos[] shelf = new BlockPos[1];
        after(5, () -> {
            DevWaking.begin();
            ready(2);
            DayLog.forget(p);
            DevWakingDoorDay.day(server);
            HomeShot shot = DevWaking.shot(server);
            Home h = Home.read(shot);
            BlockPos from = Way.near(h, Vec3d.ofCenter(home.head).add(1.0, 0.0, 1.5), 3), chest = Way.near(h, Vec3d.ofCenter(home.chest).add(0.0, 0.0, 1.0), 2);
            List<BlockPos> a = Way.find(h, from, chest, true, 4000), b = Way.find(h, chest, home.o.add(8, 0, 3), true, 4000);
            check("there are ways on foot in the house: to the chest, and through the inner door into the other room", () -> a.size() > 1 && b.size() > 5);
            check("and one out of it by the front door", () -> !Way.find(h, from, home.o.add(9, 0, 11), true, 9000).isEmpty());
            check("and none through a wall when the doors are shut", () -> Way.find(h, from, home.o.add(9, 0, 11), false, 9000).isEmpty());
            // the day begins where every day does, and where one will stand again in the false morning: where one gets up
            BlockPos up = BlockPos.ofFloored(net.minecraft.block.BedBlock.findWakeUpPosition(net.minecraft.entity.EntityType.PLAYER, ow, home.head, ow.getBlockState(home.head).get(net.minecraft.block.BedBlock.FACING), d().bodyYaw).orElse(Vec3d.ofBottomCenter(from)));
            walk.addAll(java.util.Collections.nCopies(12, Way.stand(h, up)));
            walk.addAll(Way.walk(h, Way.find(h, up, from, true, 4000), 0.2));
            walk.addAll(Way.walk(h, a, 0.2));
            int at = walk.size();
            walk.addAll(java.util.Collections.nCopies(30, walk.get(at - 1)));
            walk.addAll(Way.walk(h, b, 0.2));
            shelf[0] = home.o.add(8, 0, 2);
            p.getInventory().clear();
            DevWaking.hand(new ItemStack(Items.IRON_PICKAXE));
            p.setPosition(walk.get(0));
            check("nothing is remembered of a day before the coin lay there", () -> DayLog.of(p).n == 0);
        });
        boolean[] through = new boolean[1];
        for (int i = 0; i < 190; i++) {
            int k = i;
            after(1, () -> {
                if (k < walk.size()) {
                    Vec3d at = walk.get(k), next = walk.get(Math.min(walk.size() - 1, k + 1));
                    p.setPosition(at);
                    if (next.squaredDistanceTo(at) > 1.0E-4) {
                        p.setYaw(Way.yaw(at, next));
                    }
                    p.setOnGround(true);
                    // the inner door
                    if (at.distanceTo(Vec3d.ofBottomCenter(home.inner)) < 1.3 && !through[0]) {
                        // (a neighbour may have left it open: then it is shut first)
                        through[0] = true;
                        Doings.leaf(ow, home.inner, false);
                        DevWaking.use(ow, home.inner);
                        Doings.leaf(ow, home.inner, true);
                    }
                    if (k > 12 && p.currentScreenHandler == p.playerScreenHandler && at.distanceTo(Vec3d.ofBottomCenter(home.chest)) < 1.7 && next.squaredDistanceTo(at) < 1.0E-6 && DayLog.of(p).chests().isEmpty() && ow.getBlockEntity(home.chest) instanceof ChestBlockEntity c) {
                        DevWaking.use(ow, home.chest);
                        p.openHandledScreen(c);
                    } else if (p.currentScreenHandler != p.playerScreenHandler && next.squaredDistanceTo(at) > 1.0E-4) {
                        p.closeHandledScreen();
                    }
                } else if (k == walk.size() + 4) {
                    DevWaking.hand(new ItemStack(Items.STONE_BRICKS, 3));
                    DevWaking.use(ow, shelf[0].down());
                    ow.setBlockState(shelf[0], Blocks.STONE_BRICKS.getDefaultState(), Block.NOTIFY_ALL);
                } else if (k == walk.size() + 14) {
                    p.setSneaking(true);
                } else if (k == walk.size() + 22) {
                    p.setSneaking(false);
                }
            });
        }
        after(3, () -> {
            DayLog log = DayLog.of(p);
            note("day: " + log.n + " pictures, " + log.deeds.stream().map(e -> e.kind() + "@" + e.at()).toList());
            check("the day at home is remembered, step by step", () -> log.n > 50 && log.at(0).distanceTo(walk.get(0)) < 0.6);
            check("and what one did in it: the chest, the door, the block one set there", () -> log.chests().contains(home.chest) && log.deeds.stream().anyMatch(e -> e.kind() == Track.Kind.LEAF && e.pos().equals(home.inner)) && log.deeds.stream().anyMatch(e -> e.kind() == Track.Kind.PLACE && e.pos().equals(shelf[0]))
                && log.deeds.stream().anyMatch(e -> e.kind() == Track.Kind.SHUT) && log.deeds.stream().anyMatch(e -> e.kind() == Track.Kind.HOLD && e.with().isOf(Items.IRON_PICKAXE)));
            check("a chest one has opened oneself may be seen in a dream", () -> NbtLongs.has(WakingData.peek(d()).getLongArray("opened"), home.chest.asLong()));
            DayLog.keep(p);
            check("it is written down with the rest, and can be read again", () -> WakingData.peek(d()).getCompound("day").getByteArray("frames").length == log.n * DayLog.BYTES && WakingData.peek(d()).getCompound("day").getList("deeds", 10).size() == log.deeds.size());
            p.setPosition(Vec3d.ofBottomCenter(home.foot).add(1.0, 0.0, 0.0));
            // one goes to bed and leaves the house open: yesterday it was shut
            Doings.leaf(ow, home.door, true);
            DevWaking.print = home.print();
        });
        sleep();
        DevWaking.laidOut(125, () -> {
            Morning m = m();
            check("the third morning is made ready: yesterday, and it is a day that was", () -> m != null && m.state == Morning.READY && m.kind == 3 && m.scene instanceof Yesterday y && y.remembered && y.door() != null);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(3, () -> {
            Morning m = m();
            Yesterday y = (Yesterday)m.scene;
            note("yesterday: " + y.track().ticks() + " ticks, first seen at " + y.from() + ", through the door at " + y.through() + ", door " + y.door());
            check("where one gets up it does not stand in one's way, though its day begins there: it is seen a few steps further on, and has not seen anybody", () -> y.track().pos.get(0).distanceTo(p.getPos().add(-m.shot.shift, 0.0, 0.0)) < 0.95
                && y.from() > 0 && y.he().getPos().distanceTo(p.getPos()) > 1.9 && y.rounds() == 1 && y.glance() == 0.0F);
            check("one's own figure is in the house, with one's name but for two letters", () -> y.he() != null && !y.he().isRemoved() && p.getUuid().equals(y.he().who()) && !y.he().getCustomName().getString().equals(p.getGameProfile().getName())
                && y.he().getCustomName().getString().length() == p.getGameProfile().getName().length());
            check("it holds what one held then", () -> y.he().getMainHandStack().isOf(Items.IRON_PICKAXE));
            check("what one built yesterday is not there yet", () -> ww().getBlockState(m.shot.dreamt(shelf[0])).isAir());
            BlockPos door = m.shot.dreamt(y.door().at());
            check("the door does not open to anybody else", () -> DevWaking.use(ww(), door) == ActionResult.SUCCESS && !Doings.isOpen(ww(), door));
            // a neighbour has opened it, as neighbours will
            Doings.leaf(ww(), door, true);
            // out of its sight
            to(Vec3d.ofBottomCenter(m.shot.dreamt(home.o)).add(6.0, 11.0, 5.0));
            p.setNoGravity(true);
        });
        int[] was = new int[2];
        boolean[] falls = new boolean[1];
        after(Yesterday.STANDS + 40, () -> {
            Yesterday y = (Yesterday)m().scene;
            Vec3d at = y.he().getPos().add(-m().shot.shift, 0.0, 0.0);
            check("it goes the way one went", () -> walk.stream().anyMatch(w -> w.distanceTo(at) < 0.35));
            // (somebody who lives there may open it once more in this very moment)
            falls[0] = false;
        });
        for (int i = 0; i < 6; i++) {
            after(1, () -> falls[0] |= !Doings.isOpen(ww(), m().shot.dreamt(((Yesterday)m().scene).door().at())));
        }
        after(1, () -> check("what a neighbour has opened falls to again", () -> falls[0]));
        after(23, () -> {
            // it is let come to the block it sets; how long the way there is depends on the house
            Yesterday y = (Yesterday)m().scene;
            int sets = y.track().acts.entrySet().stream().filter(e -> e.getValue().stream().anyMatch(a -> a.kind() == Track.Kind.PLACE)).mapToInt(Map.Entry::getKey).min().orElse(-1);
            note("it sets the block at " + sets + " of " + y.track().ticks() + ", and out at " + y.through());
            y.skip(sets - 6);
        });
        after(16, () -> {
            Morning m = m();
            Yesterday y = (Yesterday)m.scene;
            check("and sets the same block in the same place", () -> ww().getBlockState(m.shot.dreamt(shelf[0])).isOf(Blocks.STONE_BRICKS));
            check("and nobody was seen", () -> y.rounds() == 1 && y.glance() == 0.0F);
            // now one steps before its eyes
            Vec3d eyes = y.he().getPos().add(y.he().getRotationVec(1.0F).multiply(1.0, 0.0, 1.0).normalize().multiply(1.6));
            to(eyes);
            was[0] = y.rounds();
        });
        after(70, () -> {
            Morning m = m();
            Yesterday y = (Yesterday)m.scene;
            check("whoever is seen by it stands by the bed again, and it is early, and nothing has been done yet", () -> y.rounds() == was[0] + 1 && p.getPos().distanceTo(Vec3d.ofCenter(m.shot.dreamt(home.head))) < 3.2 && ww().getBlockState(m.shot.dreamt(shelf[0])).isAir() && m.timeNow() % 24000L < 200L
                && WakingData.stage(d()) == 2);
            to(Vec3d.ofBottomCenter(m.shot.dreamt(home.o)).add(6.0, 11.0, 5.0));
        });
        after(Yesterday.STANDS + 10, () -> {
            Yesterday y = (Yesterday)m().scene;
            y.skip(y.through() - 12);
        });
        after(30, () -> {
            Morning m = m();
            Yesterday y = (Yesterday)m.scene;
            note("yesterday has gone out: " + y.passed() + ", the door is open: " + Doings.isOpen(ww(), m.shot.dreamt(y.door().at())) + ", glance " + y.glance() + ", rounds " + y.rounds());
            check("when it has gone out the door stands open", () -> y.passed() && Doings.isOpen(ww(), m.shot.dreamt(y.door().at())));
            // a neighbour shuts it behind him
            Doings.leaf(ww(), m.shot.dreamt(y.door().at()), false);
            p.setNoGravity(false);
            to(Vec3d.ofBottomCenter(m.shot.dreamt(y.door().inner())));
        });
        after(4, () -> {
            Morning m = m();
            check("and it stays open, whoever would shut it", () -> Doings.isOpen(ww(), m.shot.dreamt(((Yesterday)m.scene).door().at())));
            to(Vec3d.ofBottomCenter(m.shot.dreamt(((Yesterday)m.scene).door().outer())));
        });
        after(14, () -> {
            check("whoever goes out after it is awake, and has got a morning further", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow && WakingData.stage(d()) == 3);
            check("and yesterday has touched nothing", DevWaking::untouched);
            ow.setBlockState(shelf[0], Blocks.AIR.getDefaultState());
            Doings.leaf(ow, home.inner, false);
        });
        // a home nobody has done anything in
        after(5, () -> {
            DayLog.forget(p);
            HomeShot shot = DevWaking.shot(server);
            Morning probe = Morning.probe(p, shot.again(0), 77L);
            Yesterday y = new Yesterday();
            y.bake(probe);
            com.windykindy49.dreamrift.Dreamrift.LOG.info("SELFTEST note: yesterday made up: remembered " + y.remembered + ", door " + (y.door() == null ? null : y.door().at().toShortString()) + ", track " + (y.track() == null ? null : y.track().ticks() + " ticks, from "
                + y.track().pos.get(0) + ", " + y.track().acts.values().stream().flatMap(List::stream).map(e -> e.kind() + " " + e.at().subtract(home.o).toShortString()).toList()) + "; furniture " + probe.home.furniture.stream().map(q -> probe.home.at(q).getBlock().toString().replaceAll(".*:|}", "") + " " + q.subtract(home.o).toShortString()).toList());
            check("where nothing is remembered it does what one does in a house: goes about it, opens the chests, and out", () -> !y.remembered && y.track() != null && y.track().ticks() > 200 && y.track().acts.values().stream().flatMap(List::stream).anyMatch(e -> e.kind() == Track.Kind.OPEN) && y.door() != null);
            Morning bare = Morning.probe(p, new HomeShot(p.getUuid(), ow, WakingWorld.world(server), new BlockPos(20, DevWakingDoorDay.ground(), 20), 1, 0, q -> true), 5L);
            // (a chunk or two of open ground, with nothing on it)
            bare.shot.look(ow, 500, 0L);
            bare.home = Home.read(bare.shot);
            Yesterday lone = new Yesterday();
            lone.bake(bare);
            check("under the open sky there is a door that stands by itself", () -> lone.track() != null && lone.door() != null && lone.door().leaf() && bare.shot.altered(lone.door().at()));
        });
        after(5, DevWaking::end);
    }

    // ------------------------------------------------------------------------------------------------ the day off

    /** A free place so far from somebody, from which one sees them; null if there is none. */
    private static Vec3d seen(Entity whom, double far) {
        for (int i = 0; i < 16; i++) {
            Vec3d at = whom.getPos().add(new Vec3d(far, 0.0, 0.0).rotateY((float)(Math.PI / 8.0 * i)));
            if (ww().isSpaceEmpty(p, p.getDimensions(p.getPose()).getBoxAt(at)) && !ww().getBlockState(BlockPos.ofFloored(at).down()).isAir()
                && Yesterday.clear(ww(), at.add(0.0, 1.62, 0.0), whom.getBoundingBox().getCenter(), p)) {
                return at;
            }
        }
        return null;
    }

    static void dayOff(MinecraftServer server) {
        Map<UUID, Vec3d> first = new HashMap<>();
        after(5, () -> {
            DevWaking.begin();
            ready(1);
            DevWaking.print = home.print();
        });
        sleep();
        DevWaking.laidOut(125, () -> {
            Morning m = m();
            check("the second morning is made ready: a day off", () -> m != null && m.state == Morning.READY && m.kind == 2 && m.scene instanceof DayOff);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            DayOff o = (DayOff)m.scene;
            note("day off: " + o.rounds.size() + " of them, " + o.rounds.stream().filter(r -> r.walks).count() + " walk, the odd one a " + (o.odd == null ? "nobody" : o.odd.kind) + ", behind the house is " + (o.behindAt() == null ? null : o.behindAt().subtract(home.o)));
            check("whoever lives there goes round, and one of them is not like the others", () -> o.rounds.size() >= DayOff.FEWEST && o.rounds.stream().filter(r -> r.walks).count() >= 4 && o.odd != null && o.odd.kind.equals("villager"));
            check("and there is a place behind the house, where the door is not", () -> o.behindAt() != null && (o.behindAt().getZ() < home.o.getZ() || o.behindAt().getX() < home.o.getX() || o.behindAt().getX() > home.o.getX() + 12));
            to(Vec3d.ofBottomCenter(m.shot.dreamt(home.o)).add(6.0, 11.0, 5.0));
            p.setNoGravity(true);
        });
        after(160, () -> {
            DayOff o = (DayOff)m().scene;
            for (DayOff.Round r : o.rounds) {
                Entity e = r.here == null ? null : ww().getEntity(r.here);
                if (e != null) {
                    first.put(r.here, e.getPos());
                }
            }
            check("they are where the round has them", () -> first.size() == o.rounds.size());
        });
        after(DayOff.MINUTE, () -> {
            DayOff o = (DayOff)m().scene;
            int same = 0, off = 0;
            for (DayOff.Round r : o.rounds) {
                Entity e = r.here == null ? null : ww().getEntity(r.here);
                if (e != null && first.containsKey(r.here)) {
                    if (r != o.odd) {
                        same += e.getPos().distanceTo(first.get(r.here)) < 0.01 ? 1 : 0;
                    } else {
                        off += o.odd.lag > 5.0 ? 1 : 0;
                    }
                }
            }
            int s = same, f = off;
            note("after a minute: " + s + " of " + (o.rounds.size() - 1) + " stand where they stood, the odd one is " + o.odd.lag + " ticks behind");
            check("after a minute every one of them is again where they were, step for step", () -> s == o.rounds.size() - 1);
            check("but for one, who is late", () -> f == 1);
            check("nobody has been found out by not looking", () -> o.phase == DayOff.RINGS);
            Entity e = ww().getEntity(o.odd.here);
            p.setNoGravity(false);
            // three steps off, where nothing is between
            Vec3d by = seen(e, 3.0);
            to(by == null ? e.getPos().add(3.0, 0.0, 0.0) : by);
            o.slipNow();
        });
        for (int i = 0; i < 60; i++) {
            after(1, () -> {
                if (m().scene instanceof DayOff o && o.phase == DayOff.RINGS && ww().getEntity(o.odd.here) != null) {
                    look(ww().getEntity(o.odd.here).getBoundingBox().getCenter());
                }
            });
        }
        after(1, () -> {
            DayOff o = (DayOff)m().scene;
            Entity e = o.he() != null ? o.he() : ww().getEntity(o.odd.here);
            note("looked at him for " + o.gaze() + ", " + p.distanceTo(e) + " blocks away, stood for " + m().still + ", he is at " + e.getPos().subtract(home.o.getX() + m().shot.shift, home.o.getY(), home.o.getZ()) + ", I am at " + p.getPos().subtract(home.o.getX() + m().shot.shift, home.o.getY(), home.o.getZ()) + " clear " + Yesterday.clear(ww(), p.getEyePos(), e.getBoundingBox().getCenter(), p));
        });
        after(1, () -> check("whoever stands and looks at him while he slips has found him, and he leaves the ring", () -> ((DayOff)m().scene).phase == DayOff.LEADS));
        for (int i = 0; i < 700; i++) {
            after(1, () -> {
                if (m() != null && m().scene instanceof DayOff o && (o.phase == DayOff.LEADS || o.phase == DayOff.WAITS)) {
                    Entity e = o.he() != null ? o.he() : ww().getEntity(o.odd.here);
                    // one goes after him, five steps behind, and looks where one goes
                    if (e != null && p.squaredDistanceTo(e) > 4.0 * 4.0) {
                        Vec3d by = p.getPos().subtract(e.getPos()).multiply(1.0, 0.0, 1.0).normalize().multiply(o.he() != null ? 3.4 : 3.9);
                        p.setPosition(e.getX() + by.x, e.getY(), e.getZ() + by.z);
                    }
                    if (o.he() != null && !Yesterday.clear(ww(), p.getEyePos(), e.getBoundingBox().getCenter(), p)) {
                        // there is a corner of the house between them: whoever comes after him on foot comes round it too
                        Vec3d at = seen(e, 3.0);
                        at = at == null ? seen(e, 2.0) : at;
                        if (at != null) {
                            p.setPosition(at);
                        }
                    }
                    if (e != null) {
                        if (o.he() == null) {
                            look(e.getPos().add(e.getPos().subtract(p.getPos()).multiply(-4.0)));
                        } else {
                            look(e.getEyePos());
                        }
                    }
                }
            });
        }
        after(2, () -> {
            boolean through = WakingData.stage(d()) == 2;
            if (!through && m() != null && m().scene instanceof DayOff o) {
                note("still in phase " + o.phase + ", swapped " + o.swapped() + ", he " + o.he());
            }
            check("he goes behind the house, and there he is oneself, and one wakes", () -> through && !SleepManager.isAsleep(p) && p.getWorld() == ow);
            check("and nobody in the waking world has gone anywhere", DevWaking::untouched);
        });
        after(5, DevWaking::end);
    }

    // ------------------------------------------------------------------------------------------------ inside out

    static void insideOut(MinecraftServer server) {
        after(5, () -> {
            DevWaking.begin();
            ready(3);
            DevWaking.print = home.print();
        });
        sleep();
        // (the largest of them is left to be settled as it is in the game: by other hands, and nobody waits)
        after(1, () -> Morning.waits = false);
        DevWaking.laidOut(170, () -> Morning.waits = !DevWaking.LIVE);
        after(3, () -> {
            Morning m = m();
            check("what it is like has been settled aside from the server's own thread", () -> m != null && !m.by.isEmpty() && !m.by.startsWith("Server thread"));
            check("the fourth morning is made ready: inside out", () -> m != null && m.state == Morning.READY && m.kind == 4 && m.scene instanceof InsideOut && m.shot.ground != null);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(60, () -> {
            Morning m = m();
            InsideOut o = (InsideOut)m.scene;
            note("inside out: floor " + o.floorAt() + ", halls to each side " + o.reaches() + ", the house by " + o.houseBy() + " its door before " + o.before() + ", steps " + o.stepsFrom(home.head) + ", canvases " + o.canvases());
            try {
                net.minecraft.nbt.NbtIo.writeCompressed(o.told(m), new java.io.File("canvas.nbt"));
            } catch (java.io.IOException e) {
                note("the paintings cannot be kept: " + e);
            }
            BlockPos bed = m.shot.dreamt(home.head);
            check("over the bed there is sky", () -> ww().isSkyVisible(bed.up()) && ww().getTopY(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING, bed.getX(), bed.getZ() + 2) <= bed.getY() + 2);
            check("and grass on the floor, and the chest stands in it with what is in it", () -> ww().getBlockState(m.shot.dreamt(home.foot).add(1, -1, 1)).isOf(Blocks.GRASS_BLOCK) && ww().getBlockEntity(m.shot.dreamt(home.chest)) instanceof ChestBlockEntity c && c.count(Items.BREAD) == 12);
            BlockPos out = m.shot.dreamt(home.door.south(2));
            check("out of doors there is a floor, and a ceiling over it", () -> !ww().getBlockState(out.down()).isAir() && !ww().getBlockState(out.down()).isOf(Blocks.GRASS_BLOCK) && ww().getBlockState(out).isAir() && !ww().isSkyVisible(out));
            note("light before the door " + ww().getLightLevel(net.minecraft.world.LightType.BLOCK, out) + ", in the next hall " + ww().getLightLevel(net.minecraft.world.LightType.BLOCK, new BlockPos(o.cornerOf(1, 1)[0] + m.shot.shift + 7, o.floorAt() + 2, o.cornerOf(1, 1)[1] + 7)));
            check("and it is light enough to see by", () -> ww().getLightLevel(net.minecraft.world.LightType.BLOCK, out) >= 7);
            check("the house is some halls off, and on many walls there is a painting of it", () -> o.stepsFrom(home.door.south(2)) >= 3 && o.canvases() > 20);
        });
        after(5, () -> {
            InsideOut o = (InsideOut)m().scene;
            // hall by hall, the way the paintings point
            int[] c = o.cornerOf(0, 0);
            int cx = Math.floorDiv(home.door.getX() - c[0], InsideOut.WIDE), cz = Math.floorDiv(home.door.getZ() + 2 - c[1], InsideOut.WIDE), n = 0;
            boolean nearer = true;
            while (o.nextFrom(cx, cz) != null && n < 40) {
                int was = o.stepsFrom(new BlockPos(c[0] + cx * 16 + 8, 0, c[1] + cz * 16 + 8));
                net.minecraft.util.math.Direction d = o.nextFrom(cx, cz);
                cx += d.getOffsetX();
                cz += d.getOffsetZ();
                nearer &= o.stepsFrom(new BlockPos(c[0] + cx * 16 + 8, 0, c[1] + cz * 16 + 8)) == was - 1;
                n++;
            }
            boolean ok = nearer;
            int steps = n;
            check("whoever goes where it is nearer on the painting comes to it", () -> ok && steps >= 2 && steps < 40);
            Vec3d there = Vec3d.ofBottomCenter(m().shot.dreamt(o.before())).add(Vec3d.of(o.faces().getVector()).multiply(3.0));
            to(there);
            p.setYaw(o.faces().getOpposite().asRotation());
        });
        // it has to be laid first: one walks there, and does not fly
        after(120, () -> {
            Morning m = m();
            InsideOut o = (InsideOut)m.scene;
            BlockPos door = m.shot.dreamt(o.before().offset(o.faces().getOpposite()));
            int same = 0, all = 0;
            for (BlockPos q : BlockPos.iterate(home.o.add(0, 0, 0), home.o.add(12, 8, 9))) {
                BlockState a = ow.getBlockState(q), b = ww().getBlockState(m.shot.dreamt(q.add(o.houseBy())));
                all++;
                same += a.getBlock() == b.getBlock() ? 1 : 0;
            }
            int s = same, n = all;
            note("the house in the hall: " + s + " of " + n + " blocks are as at home");
            check("there it stands, whole, with its roof on", () -> s > n * 0.96);
            check("it has a door, and the door opens", () -> ww().getBlockState(door).getBlock() instanceof DoorBlock);
            check("the door one came out by is not there any more", o::doorGone);
            check("standing before it is not being in it", () -> WakingWorld.is(p.getWorld()) && WakingData.stage(d()) == 3);
            Doings.leaf(ww(), door, true);
            to(Vec3d.ofBottomCenter(door.offset(o.faces().getOpposite())));
        });
        after(20, () -> {
            check("whoever goes into it from outside is out", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow && WakingData.stage(d()) == 4);
            check("and the house at home is as it was", DevWaking::untouched);
        });
        // a bed under the open sky, and one in the rock: they too can be turned inside out
        after(5, () -> {
            for (int k = 0; k < 2; k++) {
                BlockPos at = k == 0 ? new BlockPos(20, DevWakingDoorDay.ground(), 20) : new BlockPos(20, DevWakingDoorDay.ground() - 2, 20);
                HomeShot shot = new HomeShot(p.getUuid(), ow, WakingWorld.world(server), at, 6, 0, q -> true);
                Morning probe = Morning.probe(p, shot, 9L + k);
                probe.into = WakingWorld.world(server);
                InsideOut o = new InsideOut();
                o.bake(probe);
                String what = k == 0 ? "a bed under the open sky" : "a bed in the rock";
                check(what + " is turned inside out too: there is a house to go into", () -> o.within().size() > 20 && o.canvases() > 10);
            }
        });
        after(5, DevWaking::end);
    }

    // ------------------------------------------------------------------------------------------------ two in one night

    static void twice(MinecraftServer server) {
        int[] was = new int[1];
        after(5, () -> {
            DevWaking.begin();
            ready(0);
            was[0] = Morning.SECOND_ONE_IN;
            Morning.SECOND_ONE_IN = 1;
            p.getInventory().clear();
            p.getInventory().insertStack(new ItemStack(Items.DIAMOND, 7));
            DevWaking.print = home.print();
        });
        sleep();
        DevWaking.laidOut(125, () -> SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null));
        Morning[] one = new Morning[1];
        after(160, () -> {
            Morning m = one[0] = m();
            check("a first false morning, with three things wrong with it", () -> m != null && m.kind == 1 && m.state == Morning.RISEN && m.odd.size() == 3);
            m.odd.forEach(o -> m.notice(o, p));
        });
        after(60, () -> {
            Morning m = m();
            check("behind the seams there is another one, on another spot, and one sleeps on", () -> SleepManager.isAsleep(p) && WakingWorld.is(p.getWorld()) && m != null && m != one[0] && m.kind == 2 && m.state == Morning.RISEN && m.shot.shift != one[0].shot.shift && WakingData.stage(d()) == 1);
            check("with what one has in one's pockets", () -> p.getInventory().count(Items.DIAMOND) == 7);
            check("and of the first nobody is left", () -> {
                int left = 0;
                for (Entity e : ww().iterateEntities()) {
                    left += e != p && Math.abs(e.getX() - one[0].shot.dreamt(home.head).getX()) < 200.0 ? 1 : 0;
                }
                return left == 0;
            });
            m.leave(p);
            check("then one wakes in earnest", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow && p.getInventory().count(Items.DIAMOND) == 7 && !WakingData.peek(d()).contains("stash"));
            check("no more than two in a night", () -> m.tonight == Morning.PER_NIGHT);
            check("and the house is untouched", DevWaking::untouched);
            Morning.SECOND_ONE_IN = was[0];
        });
        after(5, DevWaking::end);
    }

    // ------------------------------------------------------------------------------------------------ what is written of it

    private static boolean knows(String entry) {
        return com.windykindy49.dreamrift.core.Sonnik.knows(d(), entry);
    }

    private static boolean done(MinecraftServer server, String deed) {
        var a = server.getAdvancementLoader().get(com.windykindy49.dreamrift.Dreamrift.id("waking/" + deed));
        return a != null && p.getAdvancementTracker().getProgress(a).isDone();
    }

    static void written(MinecraftServer server) {
        java.util.Set<String> was = new java.util.HashSet<>();
        after(5, () -> {
            DevWaking.begin();
            ready(0);
            for (String k : new String[]{"been", "marks", "checks", "oddities", "faceDue", "gifts", "tithe", "kept"}) {
                WakingData.of(d()).remove(k);
            }
            d().known.removeIf(k -> k.startsWith("entry.waking_"));
        });
        sleep();
        DevWaking.laidOut(125, () -> SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null));
        // (whoever has only just come is found when the land they stand on is there, and a server that is hurried on makes its ticks faster than its land: here it is waited for)
        after(20, () -> {
            BlockPos from = m().shot.dreamt(home.o.add(-14, 0, -14)), to = m().shot.dreamt(home.o.add(28, 0, 24));
            for (int x = from.getX() >> 4; x <= to.getX() >> 4; x++) {
                for (int z = from.getZ() >> 4; z <= to.getZ() >> 4; z++) {
                    ww().getChunk(x, z);
                }
            }
        });
        after(20, () -> {
            if (!m().told) {
                m().odd.forEach(o -> note("wrong: " + o.what.id + ", with " + o.whom.stream().map(id -> id + " " + ww().getEntity(id)).toList()));
            }
            check("the game of the dreamer has been told of everybody something is wrong with", () -> m().told);
            check("in a false morning the book says nothing", () -> WakingWorld.is(p.getWorld()) && d().known.stream().noneMatch(k -> k.startsWith("entry.waking_")));
            m().leave(p);
            check("one that was not seen through has its page all the same, and of the rest nothing is said yet", () -> knows("waking_plain") && !knows("waking_mornings") && !knows("waking_oddities") && !knows("waking_checks") && !knows("waking_day_off"));
        });
        sleep();
        DevWaking.laidOut(125, () -> SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null));
        after(60, () -> {
            Checks.made(p, "lever");
            Checks.made(p, "jump");
            check("one check is learnt in a morning, no more", () -> Checks.learnt(d()) == 1 && Checks.knows(d(), "lever"));
            Morning m = m();
            m.odd.forEach(o -> m.notice(o, p));
        });
        after(60, () -> {
            check("seen through: now one may read of it", () -> !SleepManager.isAsleep(p) && knows("waking_mornings") && knows("waking_oddities") && knows("waking_checks") && knows("waking_lucid") && !knows("waking_double") && !knows("waking_face"));
            java.util.Map<String, net.minecraft.text.Text> notes = new java.util.HashMap<>();
            WakingBook.notes(d(), notes);
            note("noted: " + notes.keySet() + ", oddities " + WakingData.words(d(), "oddities"));
            check("the book has noted what one has found and learnt", () -> notes.containsKey("waking_oddities") && notes.get("waking_oddities").getSiblings().size() == 2 * WakingData.words(d(), "oddities").size() && WakingData.words(d(), "oddities").size() >= 3 && notes.containsKey("waking_checks") && notes.containsKey("waking_mornings") && !notes.containsKey("waking_double"));
            WakingBook.level(p, d());
            check("and the tab is filled in as far as one has come", () -> done(server, "root") && done(server, "seen_through") && done(server, "check") && !done(server, "all_checks") && !done(server, "keenest"));
            // a loose page tells of what is on the way, and not of what lies beside it
            was.addAll(d().known);
            for (String e : com.windykindy49.dreamrift.core.Sonnik.ENTRIES) {
                if (!e.startsWith("waking_")) {
                    d().known.add("entry." + e);
                }
            }
            check("no loose page tells of it", () -> com.windykindy49.dreamrift.core.Sonnik.learnRandom(p) == null && !knows("waking_double"));
            d().known.retainAll(was);
        });
        after(5, DevWaking::end);
    }
}
