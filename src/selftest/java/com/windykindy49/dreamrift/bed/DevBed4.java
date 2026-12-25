package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.draw.CrayonItem;
import com.windykindy49.dreamrift.bed.draw.Scribbles;
import com.windykindy49.dreamrift.bed.entity.BearEntity;
import com.windykindy49.dreamrift.bed.entity.CarEntity;
import com.windykindy49.dreamrift.bed.entity.DustEntity;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.entity.PlaneEntity;
import com.windykindy49.dreamrift.bed.entity.ShotEntity;
import com.windykindy49.dreamrift.bed.entity.TopEntity;
import com.windykindy49.dreamrift.bed.entity.YoyoEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Mending;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.night.Field;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** b4: what is found and mended, and every toy: torch, yo-yo, slingshot, water pistol, top, paper plane, clockwork car, plush bear; in the room and awake. */
final class DevBed4 {
    private static DustEntity dust;
    private static ZombieEntity zombie;
    private static CowEntity cow;
    private static CarEntity car;
    private static ServerPlayerEntity friend;
    private static float health;
    private static int was;
    private static Vec3d from;

    private DevBed4() {
    }

    private static DustEntity lump(double x, double z, int mass) {
        DustEntity e = DevBed2.dust(x, 0.0, z, mass);
        e.setAiDisabled(true);
        e.shoneFor(100000);
        return e;
    }

    static void script() {
        into(1);
        after(20, () -> {
            check("bed: in the room", inRoom(p));
            quiet();
            List<FoundEntity> all = about(FoundEntity.class);
            List<FoundEntity> stuck = all.stream().filter(f -> !rooms().isSpaceEmpty(f, f.getBoundingBox().contract(0.06)) || Rooms.local(f.getPos()).y < -0.1).toList();
            if (!stuck.isEmpty()) {
                note("lie in something: " + stuck.stream().map(f -> f.stack() + " " + Rooms.local(f.getPos())).toList());
            }
            List<FoundEntity> shut = all.stream().filter(f -> {
                Vec3d l = Rooms.local(f.getPos());
                return !Field.free(0, (int)Math.floor(l.x), (int)Math.floor(l.z));
            }).toList();
            if (!shut.isEmpty()) {
                note("lie where one cannot walk: " + shut.stream().map(f -> f.stack() + " " + Rooms.local(f.getPos())).toList());
            }
            check("bed: nothing that lies about lies in a wall or in a thing, and one can come at all of it", all.size() >= 40 && stuck.isEmpty() && shut.size() <= 1);
            java.util.Set<Item> toys = all.stream().map(f -> f.stack().getItem()).collect(Collectors.toSet());
            check("bed: in the first night there are to be found a torch, a blanket, pegs, a paper plane, a broken yo-yo and a leaking pistol; and nothing of the later nights", toys.containsAll(List.of(BedItems.TORCH,
                BedItems.BLANKET, BedItems.PEG, BedItems.PLANE, BedItems.BROKEN_YOYO, BedItems.BROKEN_PISTOL)) && !toys.contains(BedItems.BROKEN_CAR) && !toys.contains(BedItems.ALBUM));
            FoundEntity torch = all.stream().filter(f -> f.stack().isOf(BedItems.TORCH)).findFirst().orElseThrow();
            Vec3d at = Rooms.local(torch.getPos());
            put(at.x + 1.0, at.y, at.z);
            touch(torch);
            ItemStack got = ItemStack.EMPTY;
            for (int i = 0; i < p.getInventory().size(); i++) {
                got = p.getInventory().getStack(i).isOf(BedItems.TORCH) ? p.getInventory().getStack(i) : got;
            }
            check("bed: a torch that is found is a full one, and its page opens", !got.isEmpty() && Toys.Torch.charge(got) == Toys.Torch.CHARGE && knows("bed_flashlight"));
            // ---- the pincushion
            BlockPos cushion = at(Room.PINCUSHION[0], Room.PINCUSHION[1], Room.PINCUSHION[2]);
            put(Room.PINCUSHION[0] + 2.5, 0.0, Room.PINCUSHION[2] + 0.5);
            check("bed: the pincushion stands by the crack", rooms().getBlockEntity(cushion) instanceof BedThings.PincushionEntity);
            int whole = 0;
            for (Mending m : Mending.ALL) {
                p.getInventory().clear();
                hold(new ItemStack(m.broken()));
                click(cushion, Direction.UP);
                BedThings.PincushionEntity be = (BedThings.PincushionEntity)rooms().getBlockEntity(cushion);
                boolean on = be != null && be.on() == m && held().isEmpty();
                // the first of its parts by hand, one short; then the rest at once with an empty hand
                ItemStack first = m.parts().get(0);
                hold(first.copy());
                click(cushion, Direction.UP);
                boolean more = m.parts().size() > 1;
                boolean done = !more ? count(m.result().getItem()) == 1 : count(m.result().getItem()) == 0;
                if (more) {
                    p.getInventory().clear();
                    for (int i = 1; i < m.parts().size(); i++) {
                        p.getInventory().setStack(10 + i, m.parts().get(i).copyWithCount(m.parts().get(i).getCount() + 2));
                    }
                    click(cushion, Direction.UP);
                    done &= count(m.result().getItem()) == 1;
                    for (int i = 1; i < m.parts().size(); i++) {
                        done &= count(m.parts().get(i).getItem()) == 2;
                    }
                }
                if (on && done && be.toy.isEmpty()) {
                    whole++;
                } else {
                    note("not mended: " + m + " laid " + on + " done " + done);
                }
            }
            note("mended " + whole + ", counted " + d().count("bed_mended") + ", known " + d().known.stream().filter(k -> k.startsWith("bed.mended")).toList() + " deeds " + deed(p, "mending") + deed(p, "toymaker"));
            check("bed: each of the seven broken toys is mended on the pincushion with what it wants, and with no more; and a rapier and a pin on a thread are made there", whole == 9 && Mending.ALL.size() == 9 && Mending.toys() == 7 && deed(p, "mending") && deed(p, "toymaker"));
            // begun and thought better of
            p.getInventory().clear();
            hold(new ItemStack(BedItems.BROKEN_BEAR));
            click(cushion, Direction.UP);
            hold(new ItemStack(BedItems.COTTON, 2));
            click(cushion, Direction.UP);
            click(cushion, Direction.UP);
            check("bed: a toy that is taken off the pincushion half mended gives back what was sewn into it", count(BedItems.BROKEN_BEAR) == 1 && count(BedItems.COTTON) == 2);
            p.getInventory().clear();
            // ---- the torch
            hold(Toys.fresh(BedItems.TORCH));
            use();
            LIVE.add(p);
            run().set(NightRun.Phase.DARK, 2000, 0.0F);
        });
        after(210, () -> {
            int left = Toys.Torch.charge(held());
            check("bed: a torch burns down as it shines, a tick for a tick", Toys.Torch.on(held()) && left <= Toys.Torch.CHARGE - 190 && left >= Toys.Torch.CHARGE - 220);
            use();
            was = Toys.Torch.charge(held());
        });
        after(60, () -> {
            check("bed: and does not fill in the dark", Toys.Torch.charge(held()) == was);
            run().set(NightRun.Phase.EVENING, 1000, 0.0F);
            quiet();
        });
        after(100, () -> {
            check("bed: it fills again wherever there is light", Toys.Torch.charge(held()) == Toys.Torch.CHARGE);
            // ---- the yo-yo
            put(p, 120.0, 0.0, 222.0, -90.0F, 14.0F);
            dust = lump(124.5, 222.0, 4);
            health = dust.getHealth();
            hold(new ItemStack(BedItems.YOYO));
            use();
            check("bed: the yo-yo flies off the hand", about(YoyoEntity.class).size() == 1);
        });
        after(24, () -> {
            check("bed: it strikes what is in its way going out and coming back, and is in the hand again", about(YoyoEntity.class).isEmpty() && Math.abs(health - dust.getHealth() - 2.0F * YoyoEntity.BLOW) < 0.1F
                && held().getDamage() == 1);
            quiet();
            dust = lump(128.5, 222.0, 1);
            health = dust.getHealth();
            use();
        });
        after(24, () -> {
            check("bed: it does not reach further than its string", dust.getHealth() == health);
            quiet();
            // ---- the slingshot
            dust = lump(130.0, 222.0, 3);
            health = dust.getHealth();
            put(p, 120.0, 0.0, 222.0, -90.0F, 1.0F);
            hold(new ItemStack(BedItems.SLINGSHOT));
            use();
            check("bed: the slingshot does nothing with nothing to shoot", !p.isUsingItem());
            p.getInventory().setStack(20, new ItemStack(BedItems.MARBLE, 3));
            use();
            check("bed: with a marble it is drawn", p.isUsingItem());
        });
        after(20, () -> p.stopUsingItem());
        after(2, () -> check("bed: and the marble flies", about(ShotEntity.class).size() == 1 && count(BedItems.MARBLE) == 2 && held().getDamage() == 1));
        after(20, () -> {
            check("bed: a marble strikes hard", dust.getHealth() <= health - 4.0F);
            quiet();
            about(ShotEntity.class).forEach(Entity::discard);
            // ---- the water pistol
            hold(new ItemStack(BedItems.PISTOL));
            put(p, Room.SAUCER[0] + 3.4, 0.0, Room.SAUCER[2] + 0.5, 90.0F, 42.0F);
            use();
            check("bed: a water pistol is filled at the saucer in the room", Toys.Pistol.water(held()) == Toys.Pistol.HOLDS);
            boolean drew = wax(CrayonItem.Wax.RED, 68.5, 0.0, 192.5, -90.0F, 35.0F);
            check("bed: a red line is drawn on the floor", drew && about(ShotEntity.class).isEmpty());
            hold(Toys.fresh(BedItems.PISTOL));
            put(p, 68.5, 0.0, 192.5, -90.0F, 35.0F);
            dust = lump(70.0, 215.0, 1);
            use();
        });
        after(20, () -> {
            p.stopUsingItem();
            check("bed: while it is held it squirts", Toys.Pistol.water(held()) < Toys.Pistol.HOLDS - 4 && Toys.Pistol.water(held()) > Toys.Pistol.HOLDS - 10);
        });
        after(10, () -> {
            int red = 0;
            for (BlockPos q : BlockPos.iterate(at(68, 0, 190), at(74, 0, 195))) {
                red += rooms().getBlockState(q).isOf(Scribbles.SCRIBBLE) ? 1 : 0;
            }
            check("bed: water washes what is drawn off the floor", red == 0);
            // the same on dust
            Vec3d d = Rooms.local(dust.getPos());
            put(p, d.x - 3.0, 0.0, d.z, -90.0F, 24.0F);
            use();
        });
        after(20, () -> {
            p.stopUsingItem();
            check("bed: and makes an end of dust", !dust.isAlive());
            // ---- the top
            put(p, 120.0, 0.0, 222.0, -90.0F, 30.0F);
            hold(new ItemStack(BedItems.TOP));
            use();
            dust = lump(122.6, 222.0, 2);
            dust.setAiDisabled(false);
            health = dust.getHealth();
            from = dust.getPos();
        });
        after(60, () -> {
            List<TopEntity> tops = about(TopEntity.class);
            check("bed: the top hums on the spot where it came down", tops.size() == 1 && tops.get(0).left() > 0 && held().isEmpty() && Rooms.local(tops.get(0).getPos()).distanceTo(new Vec3d(122.0, 0.0, 222.0)) < 3.5);
            check("bed: and throws aside whoever stands near it", dust.getHealth() < health && dust.getPos().distanceTo(from) > 0.8);
            from = tops.isEmpty() ? from : tops.get(0).getPos();
        });
        after(100, () -> {
            List<TopEntity> tops = about(TopEntity.class);
            check("bed: it does not wander off", tops.size() == 1 && tops.get(0).getPos().distanceTo(from) < 1.2);
            quiet();
        });
        after(TopEntity.SPINS - 130, () -> {
            check("bed: when it has run down it is taken up again", (about(TopEntity.class).size() == 1 && touchTop()) || count(BedItems.TOP) == 1 || about(net.minecraft.entity.ItemEntity.class).stream()
                .anyMatch(i -> i.getStack().isOf(BedItems.TOP)));
            about(net.minecraft.entity.ItemEntity.class).forEach(Entity::discard);
            about(TopEntity.class).forEach(Entity::discard);
            p.getInventory().clear();
            // ---- the bear
            hold(new ItemStack(BedItems.BEAR));
            put(p, 120.0, 0.0, 222.0, -90.0F, 30.0F);
            click(at(123, -1, 222), Direction.UP);
            BearEntity bear = about(BearEntity.class).stream().findFirst().orElse(null);
            check("bed: the bear sits down where he is put", bear != null && held().isEmpty());
            if (bear != null) {
                bear.damage(bear.getDamageSources().generic(), 30.0F);
                float hurt = bear.getHealth();
                hold(new ItemStack(BedItems.COTTON, 2));
                touch(bear);
                boolean mended = Math.abs(bear.getHealth() - Math.min(bear.getMaxHealth(), hurt + BearEntity.COTTON)) < 0.1F && held().getCount() == 1;
                hold(ItemStack.EMPTY);
                p.setSneaking(true);
                touch(bear);
                p.setSneaking(false);
                check("bed: he is mended with cotton, and taken up again as whole as he then is", mended && bear.isRemoved() && count(BedItems.BEAR) == 1);
                click(at(123, -1, 222), Direction.UP);
                bear = about(BearEntity.class).stream().findFirst().orElse(null);
                check("bed: a bear that is set down again is no more whole than he was", bear != null && bear.getHealth() < bear.getMaxHealth());
                if (bear != null) {
                    bear.damage(bear.getDamageSources().generic(), 500.0F);
                    check("bed: torn to pieces he can be mended", about(net.minecraft.entity.ItemEntity.class).stream().anyMatch(i -> i.getStack().isOf(BedItems.BROKEN_BEAR)));
                }
            }
            about(net.minecraft.entity.ItemEntity.class).forEach(Entity::discard);
            about(BearEntity.class).forEach(Entity::discard);
            // ---- the car
            p.getInventory().clear();
            hold(new ItemStack(BedItems.CAR));
            click(at(124, -1, 222), Direction.UP);
            car = about(CarEntity.class).stream().findFirst().orElse(null);
            check("bed: the car stands where it is set down", car != null);
            if (car == null) {
                return;
            }
            p.setSneaking(true);
            int n = 0;
            for (; n < 20 && car.wound() < CarEntity.WINDS / 4; n++) {
                touch(car);
            }
            int byHand = car.wound();
            p.setSneaking(false);
            hold(new ItemStack(BedItems.KEY));
            for (int i = 0; i < 8; i++) {
                touch(car);
            }
            check("bed: it is wound by hand a little, and with the key all the way", byHand >= CarEntity.WINDS / 4 && byHand < CarEntity.WINDS / 2 && car.wound() == CarEntity.WINDS && count(BedItems.KEY) == 1);
            hold(ItemStack.EMPTY);
            touch(car);
            friend = DevBedDoor.fake(server, "Friend");
            friend.teleport(rooms(), car.getX(), car.getY(), car.getZ() + 1.0, 0.0F, 0.0F);
            friend.interact(car, Hand.MAIN_HAND);
            check("bed: it takes two", car.getPassengerList().size() == 2 && car.getControllingPassenger() == p);
            dust = lump(131.0, 222.0, 1);
            dust.setAiDisabled(false);
            health = dust.getHealth();
            was = car.wound();
        });
        for (int i = 0; i < 16; i++) {
            // the game of the one who drives moves it; here the script does
            after(1, () -> {
                if (car != null && !car.isRemoved()) {
                    car.setYaw(-90.0F);
                    car.updatePositionAndAngles(car.getX() + CarEntity.PACE, car.getY(), car.getZ(), -90.0F, 0.0F);
                }
            });
        }
        after(2, () -> {
            check("bed: driven, it runs down, and throws aside what it drives into", car != null && car.wound() < was && car.wound() > was - 40 && dust.getHealth() < health);
            quiet();
            if (car == null) {
                return;
            }
            p.stopRiding();
            friend.stopRiding();
            server.getPlayerManager().remove(friend);
            p.setSneaking(true);
            car.wind(CarEntity.WINDS);
            hold(ItemStack.EMPTY);
            touch(car);
            p.setSneaking(false);
            check("bed: and is taken up again", car.isRemoved() && count(BedItems.CAR) == 1);
            // ---- the plane
            p.getInventory().clear();
            put(p, 110.5, Room.DESK_TOP + 1.0, 28.5, 0.0F, 5.0F);
            hold(new ItemStack(BedItems.PLANE));
            use();
            check("bed: one sits on the paper plane as one lets it go", p.getVehicle() instanceof PlaneEntity && held().isEmpty());
        });
        after(90, () -> {
            check("bed: when it lies still it is in the hand again", !p.hasVehicle() && count(BedItems.PLANE) == 1);
            LIVE.clear();
            // ---- in the waking world
            up();
        });
        after(10, () -> {
            ServerWorld ow = DevBedDoor.overworld();
            p.getInventory().clear();
            DevBedDoor.night();
            BlockPos g = new BlockPos(14, DevBedDoor.ground(), 14);
            for (BlockPos q : BlockPos.iterate(g.add(-10, 0, -10), g.add(10, 5, 10))) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
            }
            stand(p, ow, g.getX() + 0.5, g.getY(), g.getZ() + 0.5, -90.0F, 12.0F);
            zombie = EntityType.ZOMBIE.create(ow);
            zombie.refreshPositionAndAngles(g.getX() + 4.5, g.getY(), g.getZ() + 0.5, 90.0F, 0.0F);
            zombie.setAiDisabled(true);
            zombie.setPersistent();
            ow.spawnEntity(zombie);
            cow = EntityType.COW.create(ow);
            cow.refreshPositionAndAngles(g.getX() + 0.5, g.getY(), g.getZ() - 5.5, 0.0F, 0.0F);
            ow.spawnEntity(cow);
            health = zombie.getHealth();
            hold(new ItemStack(BedItems.YOYO));
            use();
        });
        after(24, () -> {
            check("bed: awake the yo-yo strikes too", zombie.getHealth() < health && near(DevBedDoor.overworld(), YoyoEntity.class, p.getPos(), 12.0).isEmpty());
            hold(Toys.fresh(BedItems.TORCH));
            use();
            LIVE.add(p);
        });
        after(6, () -> {
            check("bed: the torch only dazzles there", zombie.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS));
            LIVE.clear();
            zombie.setAiDisabled(false);
            zombie.setHealth(20.0F);
            health = cow.getHealth();
            turn(p, 180.0F, 20.0F);
            hold(new ItemStack(BedItems.TOP));
            use();
        });
        after(60, () -> {
            check("bed: the top hurts nobody who is not a foe", cow.isAlive() && cow.getHealth() == health);
            near(DevBedDoor.overworld(), TopEntity.class, p.getPos(), 16.0).forEach(Entity::discard);
            zombie.discard();
            cow.discard();
            p.setHealth(20.0F);
        });
    }

    private static boolean touchTop() {
        touch(about(TopEntity.class).get(0));
        return count(BedItems.TOP) == 1;
    }
}
