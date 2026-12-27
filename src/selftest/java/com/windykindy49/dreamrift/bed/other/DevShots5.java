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
    /** What is done each tick while a picture is waited for. */
    public static Runnable holds;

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
            // away hold [x y z yaw]: whoever has come stays where they are just now, or there, as if it were one moment; away go
            case "hold" -> {
                com.windykindy49.dreamrift.bed.entity.DreadEntity e = a.world().getEntitiesByClass(com.windykindy49.dreamrift.bed.entity.DreadEntity.class, a.box(), x -> true).get(0);
                net.minecraft.util.math.Vec3d at = w.length > 5 ? a.at(Double.parseDouble(w[2]), Double.parseDouble(w[3]), Double.parseDouble(w[4])) : e.getPos();
                float yaw = w.length > 5 ? Float.parseFloat(w[5]) : e.getYaw();
                holds = () -> {
                    if (!e.isRemoved()) {
                        e.setPosition(at);
                        e.setYaw(yaw);
                    }
                };
            }
            case "go" -> holds = null;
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
                // ("own": counted from where it looks)
                to = w.length > 5 ? net.minecraft.util.math.Vec3d.fromPolar(0.0F, e.getYaw()) : to;
                to = (w.length <= 5 && to.length() < 4.0 ? new net.minecraft.util.math.Vec3d(0.8, 0.0, -0.6) : to.normalize()).rotateY(w.length > 4 ? Float.parseFloat(w[4]) * 0.017453292F : 0.0F);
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

    private static net.minecraft.util.math.BlockPos o;

    private static void sticks(net.minecraft.server.world.ServerWorld world, List<net.minecraft.entity.Entity> made, int which, net.minecraft.util.math.BlockPos on, net.minecraft.util.math.Direction side, double right, double up, float roll) {
        com.windykindy49.dreamrift.bed.entity.StickerEntity s = new com.windykindy49.dreamrift.bed.entity.StickerEntity(com.windykindy49.dreamrift.bed.entity.BedEntities.STICKER, world);
        net.minecraft.util.math.Vec3d at = net.minecraft.util.math.Vec3d.ofCenter(on).add(side.getOffsetX() * 0.5 + (side.getAxis() == net.minecraft.util.math.Direction.Axis.Z ? right : 0.0), side.getOffsetY() * 0.5 + up, side.getOffsetZ() * 0.5
            + (side.getAxis() == net.minecraft.util.math.Direction.Axis.X ? right : 0.0));
        s.stick(which, on, side, at, roll, 0.0F);
        world.spawnEntity(s);
        made.add(s);
    }

    private static net.minecraft.item.ItemStack worn(net.minecraft.item.Item item, int... which) {
        net.minecraft.item.ItemStack s = new net.minecraft.item.ItemStack(item);
        for (int n : which) {
            Stickers.stick(s, n);
        }
        return s;
    }

    /** On the grass by day: a wall with all the stickers, a chest and a door with some, somebody who wears them, the ship on a pond, him who ploughs, and stars on a dark wall. */
    public static void gifts(net.minecraft.server.world.ServerWorld world, ServerPlayerEntity viewer, List<net.minecraft.entity.Entity> made, int look) {
        if (look == 0) {
            made.forEach(net.minecraft.entity.Entity::discard);
            made.clear();
            net.minecraft.util.math.BlockPos v = viewer.getBlockPos();
            o = new net.minecraft.util.math.BlockPos(v.getX() + 30, 120, v.getZ());
            var air = net.minecraft.block.Blocks.AIR.getDefaultState();
            for (net.minecraft.util.math.BlockPos q : net.minecraft.util.math.BlockPos.iterate(o.add(-16, -2, -12), o.add(16, 9, 10))) {
                world.setBlockState(q, q.getY() == o.getY() - 1 ? net.minecraft.block.Blocks.GRASS_BLOCK.getDefaultState() : q.getY() < o.getY() ? net.minecraft.block.Blocks.DIRT.getDefaultState() : air, net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
            }
            for (int n = 0; n < Stickers.MANY; n++) {
                net.minecraft.util.math.BlockPos b = o.add(4 - n % 8, 2 - n / 8, 6);
                world.setBlockState(b, net.minecraft.block.Blocks.SMOOTH_QUARTZ.getDefaultState());
                sticks(world, made, n, b, net.minecraft.util.math.Direction.NORTH, 0.0, 0.0, (n * 7 % 5 - 2) * 4.0F);
            }
            var north = net.minecraft.util.math.Direction.NORTH;
            world.setBlockState(o.add(8, 0, 4), net.minecraft.block.Blocks.CHEST.getDefaultState());
            sticks(world, made, 14, o.add(8, 0, 4), north, 0.22, -0.08, 9.0F);
            sticks(world, made, 6, o.add(8, 0, 4), north, -0.26, -0.18, -12.0F);
            world.setBlockState(o.add(10, 0, 4), net.minecraft.block.Blocks.FURNACE.getDefaultState());
            sticks(world, made, 20, o.add(10, 0, 4), north, 0.2, 0.26, 5.0F);
            world.setBlockState(o.add(12, 0, 4), net.minecraft.block.Blocks.CRAFTING_TABLE.getDefaultState());
            sticks(world, made, 23, o.add(12, 0, 4), net.minecraft.util.math.Direction.UP, 0.0, 0.0, 20.0F);
            sticks(world, made, 9, o.add(12, 0, 4), north, 0.0, 0.1, -6.0F);
            net.minecraft.entity.decoration.ArmorStandEntity a = new net.minecraft.entity.decoration.ArmorStandEntity(world, o.getX() - 6.5, o.getY(), o.getZ() + 4.5);
            a.setYaw(180.0F);
            a.equipStack(net.minecraft.entity.EquipmentSlot.HEAD, worn(net.minecraft.item.Items.IRON_HELMET, 3, 7, 21));
            a.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, worn(net.minecraft.item.Items.DIAMOND_CHESTPLATE, 0, 12, 20));
            a.equipStack(net.minecraft.entity.EquipmentSlot.LEGS, worn(net.minecraft.item.Items.GOLDEN_LEGGINGS, 5, 18));
            a.equipStack(net.minecraft.entity.EquipmentSlot.FEET, worn(net.minecraft.item.Items.LEATHER_BOOTS, 8, 9));
            world.spawnEntity(a);
            made.add(a);
            // the pond and the ship
            for (net.minecraft.util.math.BlockPos q : net.minecraft.util.math.BlockPos.iterate(o.add(-14, -1, -9), o.add(-6, -1, -1))) {
                world.setBlockState(q, net.minecraft.block.Blocks.WATER.getDefaultState());
            }
            com.windykindy49.dreamrift.bed.entity.ShipEntity ship = new com.windykindy49.dreamrift.bed.entity.ShipEntity(com.windykindy49.dreamrift.bed.entity.BedEntities.SHIP, world);
            ship.refreshPositionAndAngles(o.getX() - 9.5, o.getY() - 0.4, o.getZ() - 4.5, 60.0F, 0.0F);
            world.spawnEntity(ship);
            made.add(ship);
            // he who ploughs, and what he has left behind him
            for (int z = -8; z <= -2; z++) {
                for (int x = 5; x <= 7; x++) {
                    world.setBlockState(o.add(x, -1, z), net.minecraft.block.Blocks.FARMLAND.getDefaultState().with(net.minecraft.block.FarmlandBlock.MOISTURE, 7));
                }
            }
            com.windykindy49.dreamrift.bed.entity.PloughEntity t = new com.windykindy49.dreamrift.bed.entity.PloughEntity(com.windykindy49.dreamrift.bed.entity.BedEntities.PLOUGH, world);
            t.refreshPositionAndAngles(o.getX() + 6.5, o.getY(), o.getZ() - 1.0, 0.0F, 0.0F);
            world.spawnEntity(t);
            made.add(t);
            // stars on a dark wall
            for (int x = 9; x <= 15; x++) {
                for (int y = 0; y < 5; y++) {
                    world.setBlockState(o.add(x, y, -8), net.minecraft.block.Blocks.BLUE_CONCRETE.getDefaultState());
                    if ((x * 5 + y * 3) % 4 == 0) {
                        world.setBlockState(o.add(x, y, -7), com.windykindy49.dreamrift.bed.block.GlowStar.STAR.getDefaultState().with(com.windykindy49.dreamrift.bed.block.GlowStar.FACING, net.minecraft.util.math.Direction.SOUTH));
                    }
                }
            }
        }
        double[][] eyes = {{0.5, 4.5, -7.0, 0.5, 1.0, 5.0}, {0.5, 1.5, 0.6, 0.5, 1.5, 6.0}, {10.5, 1.9, 1.0, 10.5, 0.6, 4.5}, {-6.5, 1.5, 1.6, -6.5, 1.0, 4.5}, {-4.0, 2.6, -8.0, -9.5, 0.8, -4.5}, {9.6, 1.8, 1.6, 6.5, 0.4, -2.0}, {12.5, 2.0, -1.5, 12.5, 2.4, -7.5}};
        double[] e = eyes[Math.min(look, eyes.length - 1)];
        com.windykindy49.dreamrift.DevBedDoor.looks(viewer, new net.minecraft.util.math.Vec3d(o.getX() + e[0], o.getY() + e[1], o.getZ() + e[2]), new net.minecraft.util.math.Vec3d(o.getX() + e[3], o.getY() + e[4], o.getZ() + e[5]));
    }
}
