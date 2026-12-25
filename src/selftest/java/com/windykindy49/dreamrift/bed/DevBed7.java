package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.block.Bricks;
import com.windykindy49.dreamrift.bed.entity.BrokenEntity;
import com.windykindy49.dreamrift.bed.entity.BundleEntity;
import com.windykindy49.dreamrift.bed.entity.CaptainEntity;
import com.windykindy49.dreamrift.bed.entity.CaptainEntity.Order;
import com.windykindy49.dreamrift.bed.entity.DustEntity;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.entity.SoldierEntity;
import com.windykindy49.dreamrift.bed.entity.TrainEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Track;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** b7: the second night's town: the captain and his orders, the train, the tin soldiers; the badges of courage in a dream, in a nightmare, and the door drawn with a stub of wax. */
final class DevBed7 {
    private static CaptainEntity captain;
    private static TrainEntity engine, wagon;
    private static DustEntity dust;
    private static ZombieEntity zombie;
    private static double along;
    private static float health;
    private static int bricks;
    private static BlockPos wall;

    private DevBed7() {
    }

    private static int bricks() {
        int n = 0;
        for (int i = 0; i < p.getInventory().size(); i++) {
            n += Bricks.all().contains(p.getInventory().getStack(i).getItem()) ? p.getInventory().getStack(i).getCount() : 0;
        }
        return n;
    }

    /** An order as if it had just been given. */
    private static NbtCompound order(Order o) {
        NbtCompound r = run().record();
        r.putInt("order_night", run().count());
        r.putInt("order", o.ordinal());
        r.putInt("order_state", 1);
        r.putInt("order_done", 0);
        return r;
    }

    private static SoldierEntity soldier(double x, double z) {
        hold(new ItemStack(BedItems.SOLDIER));
        int n = about(SoldierEntity.class).size();
        click(at((int)x, -1, (int)z), Direction.UP);
        List<SoldierEntity> all = about(SoldierEntity.class);
        return all.size() > n ? all.stream().max(java.util.Comparator.comparingInt(Entity::getId)).orElse(null) : null;
    }

    static void script() {
        into(2);
        after(20, () -> {
            check("bed: in the room on the second night", inRoom(p) && run().night() == 2 && knows("bed_town"));
            p.getInventory().clear();
            List<CaptainEntity> camp = about(CaptainEntity.class);
            captain = camp.isEmpty() ? null : camp.get(0);
            Set<Item> toys = about(FoundEntity.class).stream().map(f -> f.stack().getItem()).collect(Collectors.toSet());
            check("bed: the captain stands in his camp, three broken soldiers lie about, and the toys of the town are there to be found", camp.size() == 1 && about(BrokenEntity.class).size() == 3
                && toys.containsAll(List.of(BedItems.BROKEN_SLINGSHOT, BedItems.BROKEN_TOP, BedItems.BROKEN_CAR, BedItems.DOMINO)));
            if (captain == null) {
                return;
            }
            quietBut();
            Vec3d by = Rooms.local(captain.getPos());
            put(by.x - 2.0, 0.0, by.z);
            hold(ItemStack.EMPTY);
            touch(captain);
            check("bed: the first time he gives one the key of the train", count(BedItems.KEY) == 1 && knows("bed_captain") && deed(p, "captain"));
            p.getInventory().clear();
            touch(captain);
            check("bed: then he has an order, and the first is for buttons", CaptainEntity.order(run()) == Order.BUTTONS && run().record().getInt("order_state") == 1);
            check("bed: he says it over his head", captain.speech().now() != null && captain.speech().now().getContent() instanceof net.minecraft.text.TranslatableTextContent t && t.getKey().equals(Order.BUTTONS.key()));
            touch(captain);
            p.getInventory().setStack(9, new ItemStack(BedItems.BUTTON, 3));
            hold(ItemStack.EMPTY);
            touch(captain);
            check("bed: of too few he takes none, and asks again", count(BedItems.BUTTON) == 3 && run().record().getInt("order_done") == 0 && run().record().getInt("order_state") == 1);
            p.getInventory().setStack(9, new ItemStack(BedItems.BUTTON, 6));
            touch(captain);
            check("bed: when he has them all he gives soldiers, marbles and bricks, and takes no more than he asked for", count(BedItems.BUTTON) == 2 && count(BedItems.SOLDIER) == 2 && count(BedItems.MARBLE) == 6
                && bricks() >= 12 && deed(p, "order") && d().count("bed_orders") >= 1);
            int had = count(BedItems.SOLDIER);
            touch(captain);
            check("bed: one order a night", count(BedItems.SOLDIER) == had && run().record().getInt("order_state") == 2);
            // ---- orders that are deeds
            p.getInventory().clear();
            order(Order.DUST);
            run().set(NightRun.Phase.DARK, 2000, 0.0F);
            for (int i = 0; i < 6; i++) {
                DustEntity e = DevBed2.dust(124.0, 0.0, 226.0, 1);
                e.damage(p.getDamageSources().playerAttack(p), 50.0F);
            }
            check("bed: an order to beat dust counts the dust one beats", run().record().getInt("order_done") == 6);
            touch(captain);
            check("bed: and is rewarded", count(BedItems.SOLDIER) == 1 && run().record().getInt("order_state") == 2);
            order(Order.UNSPRUNG);
            BrokenEntity b = new BrokenEntity(com.windykindy49.dreamrift.bed.entity.BedEntities.BROKEN, rooms());
            Vec3d at = vec(124.0, 0.0, 226.0);
            b.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
            rooms().spawnEntity(b);
            run().foes.add(b);
            hold(ItemStack.EMPTY);
            touch(b);
            check("bed: so does one to pull springs", run().record().getInt("order_done") == 1);
            quietBut();
            // ---- the train
            run().set(NightRun.Phase.EVENING, 500, 0.0F);
            engine = run().foes.engine();
            List<TrainEntity> train = about(TrainEntity.class);
            check("bed: the train of an engine and three cars stands on the line", train.size() == TrainEntity.CARS && engine != null && engine.car() == 0 && !engine.wound());
            double off = 0.0;
            for (TrainEntity t : train) {
                Vec3d l = Rooms.local(t.getPos());
                off = Math.max(off, Track.nearest(l.x, l.z)[1]);
            }
            check("bed: every one of them on the rails", off < 0.8);
            hold(ItemStack.EMPTY);
            touch(engine);
            check("bed: without the key it does not go", !engine.wound());
            along = engine.along();
            hold(new ItemStack(BedItems.KEY));
            touch(engine);
            wagon = train.stream().filter(t -> t.car() == 1).findFirst().orElse(null);
            hold(ItemStack.EMPTY);
            touch(wagon);
            check("bed: wound with it one may get into a car", engine.wound() && p.getVehicle() == wagon && count(BedItems.KEY) == 0);
        });
        after(200, () -> {
            double gone = (engine.along() - along + Track.LONG) % Track.LONG;
            Vec3d l = Rooms.local(p.getPos());
            check("bed: and when he has said it, it is gone", captain.speech().now() == null);
            note("the train has gone " + gone + " blocks in ten seconds, at " + engine.pace() + " a tick; whoever rides is at " + l);
            check("bed: it goes round the room and takes along who sits in it", gone > 30.0 && p.getVehicle() == wagon && Track.nearest(l.x, l.z)[1] < 1.6);
            check("bed: the cars keep behind the engine", about(TrainEntity.class).stream().allMatch(t -> t.car() == 0 || Math.abs(Rooms.local(t.getPos()).distanceTo(Rooms.local(engine.getPos())) - t.car() * TrainEntity.GAP) < TrainEntity.GAP * 0.6 * t.car()));
            // something on the line
            run().set(NightRun.Phase.DARK, 2000, 0.0F);
            double[] ahead = Track.at(engine.along() + 14.0);
            dust = DevBed2.dust(ahead[0], 0.0, ahead[1], 1);
            dust.setAiDisabled(true);
            health = dust.getHealth();
        });
        after(100, () -> {
            check("bed: whoever stands on the line in the dark is thrown off it", !dust.isAlive() || dust.getHealth() < health);
            quietBut();
            p.stopRiding();
            engine.restore(engine.along(), 3);
        });
        after(120, () -> {
            check("bed: when its spring has run down it stops where it is", !engine.wound() && engine.pace() < 0.01);
            along = engine.along();
            // ---- the soldiers
            p.getInventory().clear();
            put(124.0, 0.0, 226.0);
            int n = 0;
            for (int i = 0; i < 8; i++) {
                n += soldier(120.0 + i, 229.0) != null ? 1 : 0;
            }
            check("bed: six tin soldiers follow one commander in the room, and no more", n == SoldierEntity.SQUAD && SoldierEntity.SQUAD == 6 && !about(SoldierEntity.class).get(0).small());
            about(SoldierEntity.class).stream().skip(2).forEach(Entity::discard);
            SoldierEntity one = about(SoldierEntity.class).get(0), two = about(SoldierEntity.class).get(1);
            hold(ItemStack.EMPTY);
            touch(one);
            check("bed: at a touch he holds his place", one.holds() && !two.holds());
            put(150.0, 0.0, 232.0);
        });
        after(120, () -> {
            List<SoldierEntity> all = about(SoldierEntity.class);
            SoldierEntity holds = all.stream().filter(SoldierEntity::holds).findFirst().orElseThrow(), goes = all.stream().filter(s -> !s.holds()).findFirst().orElseThrow();
            check("bed: he who holds stays, the other comes along", holds.squaredDistanceTo(p) > 200.0 && goes.squaredDistanceTo(p) < 80.0);
            run().set(NightRun.Phase.DARK, 2000, 0.0F);
            Vec3d l = Rooms.local(holds.getPos());
            // (one by itself: of a heavier one pieces come off, and what has come off rolls back to it and makes it whole)
            dust = DevBed2.dust(l.x + 5.0, 0.0, l.z, 1);
            dust.setAiDisabled(true);
            health = dust.getHealth();
        });
        after(130, () -> {
            check("bed: they shoot at what gets up in the dark", !dust.isAlive() || dust.getHealth() < health - 2.0F);
            quietBut();
            SoldierEntity holds = about(SoldierEntity.class).stream().filter(SoldierEntity::holds).findFirst().orElseThrow();
            check("bed: his commander does not hurt him", !holds.damage(p.getDamageSources().playerAttack(p), 5.0F));
            about(ItemEntity.class).forEach(Entity::discard);
            holds.damage(p.getDamageSources().generic(), 100.0F);
            check("bed: a tin soldier who falls can be put right again", holds.isRemoved() && about(ItemEntity.class).stream().anyMatch(i -> i.getStack().isOf(BedItems.BROKEN_SOLDIER)));
            SoldierEntity goes = about(SoldierEntity.class).get(0);
            p.setSneaking(true);
            hold(ItemStack.EMPTY);
            touch(goes);
            p.setSneaking(false);
            check("bed: crouching one takes him up", goes.isRemoved() && count(BedItems.SOLDIER) == 1);
            // ---- an order for calm, and the morning after it
            NbtCompound r = order(Order.CALM);
            r.putFloat("worst", 20.0F);
            quietBut();
            p.getInventory().clear();
            put(124.0, 0.0, 226.0);
            run().set(NightRun.Phase.DARK, NightRun.DARKNESS - 3, 5.0F);
        });
        after(NightRun.DAWN + 30, () -> {
            check("bed: an order for calm is carried out when the child was never much afraid", !SleepManager.isAsleep(p) && d().memory.getCompound("bed_pockets").toString().contains("bed_tin_soldier")
                | d().memory.getCompound("bed_pockets").toString().contains("bed_soldier"));
            List<BundleEntity> parcel = near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 6.0);
            check("bed: for the second night there are the badge, a squad of three, and bricks", parcel.size() == 1 && parcel.get(0).in().stream().anyMatch(s -> s.isOf(BedItems.BADGES[1]))
                && parcel.get(0).in().stream().anyMatch(s -> s.isOf(BedItems.SOLDIER) && s.getCount() == 3) && parcel.get(0).in().stream().filter(s -> Bricks.all().contains(s.getItem())).count() >= 1);
            parcel.forEach(Entity::discard);
            // ---- soldiers awake
            ServerWorld ow = DevBedDoor.overworld();
            p.getInventory().clear();
            DevBedDoor.night();
            BlockPos g = new BlockPos(14, DevBedDoor.ground(), 14);
            for (BlockPos q : BlockPos.iterate(g.add(-10, 0, -10), g.add(10, 6, 10))) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
            }
            stand(p, ow, g.getX() + 0.5, g.getY(), g.getZ() + 0.5, 0.0F, 40.0F);
            hold(new ItemStack(BedItems.SOLDIER, 5));
            for (int i = 0; i < 5; i++) {
                click(g.add(i - 2, -1, 3), Direction.UP);
            }
            check("bed: awake there are three to a squad", near(ow, SoldierEntity.class, p.getPos(), 12.0).size() == SoldierEntity.SQUAD_AWAKE && held().getCount() == 2);
            zombie = EntityType.ZOMBIE.create(ow);
            zombie.refreshPositionAndAngles(g.getX() + 0.5, g.getY(), g.getZ() + 9.5, 180.0F, 0.0F);
            zombie.setAiDisabled(true);
            zombie.setPersistent();
            ow.spawnEntity(zombie);
            health = zombie.getHealth();
        });
        after(120, () -> {
            ServerWorld ow = DevBedDoor.overworld();
            List<SoldierEntity> squad = near(ow, SoldierEntity.class, p.getPos(), 20.0);
            check("bed: no higher than half a block, and they shoot at monsters", squad.size() == 3 && squad.stream().allMatch(s -> s.small() && s.getHeight() < 0.62F) && zombie.getHealth() < health);
            squad.forEach(Entity::discard);
            zombie.discard();
            p.getInventory().clear();
            // ---- the first badge: the Shades of one's own dream
            d().counters.put("bed_nights", 0);
            sleep(p);
        });
        after(20, () -> {
            BlockPos o = DreamWorld.origin(d().home());
            stand(p, dreams(), o.getX() + 1.5, o.getY() + 1.0, o.getZ() + 1.5, 0.0F, 0.0F);
            float bare = blow();
            d().counters.put("bed_nights", 1);
            float worn = blow();
            note("a Shade's blow: " + bare + " without the badge, " + worn + " with it");
            // (in an easy world half of every blow and one more is what lands)
            boolean easy = dreams().getDifficulty() == net.minecraft.world.Difficulty.EASY;
            float whole = easy ? (bare - 1.0F) * 2.0F * 0.9F / 2.0F + 1.0F : bare * 0.9F;
            check("bed: the first badge: the Shades of one's own dream strike a tenth weaker", bare > 0.0F && worn < bare && Math.abs(worn - whole) < 0.03F);
            check("bed: and there is no stub of wax yet", count(BedItems.DOOR_WAX) == 0);
            up();
            check("bed: awake it does not help", Badges.shade(p) == 1.0F);
            // ---- the second: a soldier in a nightmare
            d().counters.put("bed_nights", 2);
            d().badDream = true;
            d().badRule = "chase";
            sleep(p);
        });
        after(60, () -> {
            p.setOnGround(true);
            note("the nightmare: '" + d().nightmare + "', session " + (Nightmares.of(p.getUuid()) != null));
        });
        after(30, () -> {
            SoldierEntity by = Badges.by(p);
            Nightmares.Session s = Nightmares.of(p.getUuid());
            check("bed: the second badge: in a nightmare a tin soldier stands by one", s != null && by != null && by.lent() && by.squaredDistanceTo(p) < 100.0);
            if (s == null || by == null) {
                return;
            }
            health = p.getHealth();
            p.timeUntilRegen = 0;
            com.windykindy49.dreamrift.entity.NightmareEntity n = s.nightmare != null ? s.nightmare : ModEntities.NIGHTMARE.create(dreams());
            n.refreshPositionAndAngles(p.getX() + 1.0, p.getY(), p.getZ(), 0.0F, 0.0F);
            n.strike(p, 8.0F);
            boolean first = p.getHealth() == health && by.isRemoved() && Badges.by(p) == null;
            check("bed: he takes the first blow, and falls", first);
            Vec3d was = p.getPos();
            com.windykindy49.dreamrift.entity.NightmareEntity m = ModEntities.NIGHTMARE.create(dreams());
            m.refreshPositionAndAngles(was.x + 1.0, was.y, was.z, 0.0F, 0.0F);
            boolean lands = m.strike(p, 4.0F);
            check("bed: the second lands", lands && (p.getHealth() < health || !SleepManager.isAsleep(p)));
        });
        after(40, () -> {
            check("bed: another does not come in the same sleep", Badges.by(p) == null);
            up();
            // ---- the third: a door
            d().counters.put("bed_nights", 3);
            p.getInventory().clear();
            sleep(p);
        });
        after(45, () -> {
            check("bed: the third badge: a stub of black wax is in one's pocket once one sleeps", count(BedItems.DOOR_WAX) == 1);
            BlockPos o = DreamWorld.origin(d().home());
            wall = o.add(3, 0, 4);
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 2; y++) {
                    dreams().setBlockState(wall.add(x, y, 0), Blocks.STONE.getDefaultState());
                    dreams().setBlockState(wall.add(x, y, 1), y < 0 ? Blocks.STONE.getDefaultState() : Blocks.AIR.getDefaultState());
                }
            }
            p.getInventory().clear();
            hold(new ItemStack(BedItems.DOOR_WAX));
            stand(p, dreams(), wall.getX() + 0.5, wall.getY(), wall.getZ() + 2.5, 180.0F, 0.0F);
            click(wall.up(), Direction.SOUTH);
            check("bed: with it one draws a door on a wall, from the floor up", dreams().getBlockState(wall.south()).isOf(Doors.DOOR) && dreams().getBlockState(wall.south().up()).isOf(Doors.DOOR) && held().isEmpty());
            // in front of it nothing happens; into it one goes
            stand(p, dreams(), wall.getX() + 0.5, wall.getY(), wall.getZ() + 1.75, 180.0F, 0.0F);
            dreams().getBlockState(wall.south()).onEntityCollision(dreams(), wall.south(), p);
        });
        after(3, () -> {
            check("bed: before it one still sleeps", SleepManager.isAsleep(p));
            stand(p, dreams(), wall.getX() + 0.5, wall.getY(), wall.getZ() + 1.2, 180.0F, 0.0F);
            dreams().getBlockState(wall.south()).onEntityCollision(dreams(), wall.south(), p);
        });
        after(3, () -> {
            check("bed: whoever walks into it has gone home", !SleepManager.isAsleep(p) && deed(p, "went_out"));
            check("bed: and there is no wax in one's pocket awake", count(BedItems.DOOR_WAX) == 0);
            // out of a nightmare
            d().badDream = true;
            d().badRule = "chase";
            sleep(p);
        });
        after(60, () -> {
            boolean held = !d().nightmare.isEmpty() && Nightmares.of(p.getUuid()) != null;
            BlockPos at = p.getBlockPos();
            for (int y = -1; y <= 1; y++) {
                dreams().setBlockState(at.add(0, y, -1), Blocks.STONE.getDefaultState());
                dreams().setBlockState(at.add(0, y, 0), y < 0 ? Blocks.STONE.getDefaultState() : Blocks.AIR.getDefaultState());
            }
            boolean drew = Doors.draw(p, at, Direction.SOUTH);
            stand(p, dreams(), at.getX() + 0.5, at.getY(), at.getZ() + 0.2, 180.0F, 0.0F);
            dreams().getBlockState(at).onEntityCollision(dreams(), at, p);
            check("bed: a door can be drawn in a nightmare too", held && drew);
        });
        after(5, () -> {
            check("bed: and it stays on the other side", !SleepManager.isAsleep(p) && Nightmares.of(p.getUuid()) == null && d().count("nightmares_solved") >= 0);
            d().counters.put("bed_nights", 0);
            d().badDream = false;
        });
    }

    /** The foes out of the room, but the captain and the train left where they are. */
    private static void quietBut() {
        for (Foe f : about(Foe.class)) {
            f.discard();
        }
    }

    /** How hard a Shade of this dream strikes the player just now. */
    private static float blow() {
        p.setHealth(20.0F);
        p.timeUntilRegen = 0;
        ShadeEntity s = ModEntities.SHADE.create(dreams());
        s.refreshPositionAndAngles(p.getX() + 0.8, p.getY(), p.getZ(), 0.0F, 0.0F);
        s.tryAttack(p);
        float by = 20.0F - p.getHealth();
        p.setHealth(20.0F);
        p.timeUntilRegen = 0;
        return by;
    }
}
