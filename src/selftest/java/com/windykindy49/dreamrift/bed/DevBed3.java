package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.windykindy49.dreamrift.bed.draw.Scribbles;
import com.windykindy49.dreamrift.bed.entity.BearEntity;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.BranchEntity;
import com.windykindy49.dreamrift.bed.entity.BrokenEntity;
import com.windykindy49.dreamrift.bed.entity.DustEntity;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.entity.SockEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.night.Shade;
import com.windykindy49.dreamrift.bed.room.Room;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** b3: what gets up in the dark, each by its own rule: dust, the sock that has lost its other one, the broken soldier, the shadow of a branch. */
final class DevBed3 {
    private static DustEntity one, two;
    private static SockEntity sock;
    private static BrokenEntity broken;
    private static BranchEntity branch;
    private static float health, yaw;
    private static Vec3d stood;

    private DevBed3() {
    }

    private static <T extends Foe> T lay(T e, double x, double y, double z, float yaw) {
        Vec3d at = vec(x, y, z);
        e.refreshPositionAndAngles(at.x, at.y, at.z, yaw, 0.0F);
        e.bodyYaw = e.headYaw = yaw;
        rooms().spawnEntity(e);
        run().foes.add(e);
        return e;
    }

    private static int lies(net.minecraft.item.Item what) {
        return about(ItemEntity.class).stream().filter(i -> i.getStack().isOf(what)).mapToInt(i -> i.getStack().getCount()).sum();
    }

    private static void sweep() {
        about(ItemEntity.class).forEach(Entity::discard);
        quiet();
        p.setHealth(p.getMaxHealth());
        p.clearStatusEffects();
        p.timeUntilRegen = 0;
        p.hurtTime = 0;
    }

    static void script() {
        into(1);
        after(20, () -> {
            check("bed: in the room", inRoom(p));
            // the other sock of tonight's lies somewhere in the room
            List<SockEntity> socks = about(SockEntity.class);
            check("bed: the sock that crawls tonight has its other one lying somewhere in the room", socks.size() == 1 && about(FoundEntity.class).stream().anyMatch(f -> f.stack().isOf(BedItems.SOCK)
                && Toys.Sock.pattern(f.stack()) == socks.get(0).pattern()));
            quiet();
            put(190.0, 0.0, 20.0);
            run().set(NightRun.Phase.DARK, 2000, 0.0F);
            // ---- dust
            one = lay(new DustEntity(BedEntities.DUST, rooms()), 170.0, 0.0, 200.0, 0.0F);
            two = lay(new DustEntity(BedEntities.DUST, rooms()), 170.8, 0.0, 200.4, 0.0F);
            one.weigh(2);
            two.weigh(1);
        });
        after(120, () -> {
            List<DustEntity> left = about(DustEntity.class, Entity::isAlive);
            note("of two lumps: " + left.stream().map(e -> e.mass() + " " + e.getMaxHealth() + " " + Rooms.local(e.getPos()) + (e == one ? " one" : e == two ? " two" : "")).toList());
            check("bed: two lumps of dust that meet are one, of both their weight and life", left.size() == 1 && left.get(0).mass() == 3 && left.get(0).getMaxHealth() == 3.0F * DustEntity.LIFE);
            one = left.get(0);
            one.setAiDisabled(true);
            Vec3d at = Rooms.local(one.getPos());
            put(at.x + 1.5, at.y, at.z);
            one.timeUntilRegen = 0;
            one.damage(p.getDamageSources().playerAttack(p), DustEntity.LIFE + 1.0F);
            List<DustEntity> now = about(DustEntity.class, Entity::isAlive);
            check("bed: struck hard enough a piece comes off it", now.size() == 2 && one.mass() == 2 && now.stream().anyMatch(d -> d != one && d.mass() == 1) && knows("bed_dust"));
            for (int i = 0; i < 6; i++) {
                now.forEach(d -> d.wash(p));
            }
            check("bed: water makes an end of dust", about(DustEntity.class, Entity::isAlive).isEmpty() && d().count("bed_beaten") >= 2);
            sweep();
            // ---- it bites whoever stands in its way
            put(120.0, 0.0, 225.0);
            health = p.getHealth();
            one = lay(new DustEntity(BedEntities.DUST, rooms()), 126.0, 0.0, 225.0, 90.0F);
            one.weigh(1);
        });
        after(120, () -> {
            check("bed: dust bites whoever stands in its way", p.getHealth() < health && one.getTarget() == p);
            // ---- the torch
            p.setHealth(20.0F);
            stood = Rooms.local(one.getPos());
            put(p, stood.x - 5.0, 0.0, stood.z, -90.0F, 12.0F);
            hold(Toys.fresh(BedItems.TORCH));
            use();
            check("bed: a torch is switched on by hand", Toys.Torch.on(held()) && Toys.Torch.shines(p));
        });
        after(1, () -> LIVE.add(p));
        after(25, () -> {
            LIVE.clear();
            check("bed: what the light of a torch falls on stands still, is a thing and shrinks", one.thing() && one.shone() && one.size() < 0.85F && Toys.Torch.charge(held()) < Toys.Torch.CHARGE);
            use();
            check("bed: and is switched off", !Toys.Torch.shines(p));
        });
        after(Foe.BEAM_HOLDS + 15, () -> {
            check("bed: out of the light it is up again", !one.thing());
            sweep();
            // ---- the sock
            put(120.0, 0.0, 225.0);
            p.equipStack(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
            sock = lay(new SockEntity(BedEntities.SOCK, rooms()), 126.0, 0.0, 225.0, 90.0F);
            sock.pattern(3);
            health = p.getHealth();
        });
        after(120, () -> {
            check("bed: the sock has one's boots off one's feet, or one's feet are held", p.getHealth() < health && p.getEquippedStack(EquipmentSlot.FEET).isEmpty() && knows("bed_sock_snake"));
            p.setHealth(20.0F);
            hold(Toys.Sock.of(2));
            touch(sock);
            check("bed: a sock of another pattern is not the one it looks for", !sock.paired() && held().getCount() == 1);
            hold(Toys.Sock.of(3));
            touch(sock);
            check("bed: given its other one it is a pair of socks, and gives back what it took", sock.paired() && p.getEquippedStack(EquipmentSlot.FEET).isOf(Items.LEATHER_BOOTS) && deed(p, "pair")
                && lies(BedItems.THREAD) == 3 && lies(BedItems.COTTON) == 2);
        });
        after(30, () -> {
            check("bed: and does not get up again", sock.thing() && !sock.damage(p.getDamageSources().playerAttack(p), 10.0F));
            sock.discard();
            sweep();
            p.equipStack(EquipmentSlot.FEET, ItemStack.EMPTY);
            // ---- the broken soldier
            put(120.0, 0.0, 225.0);
            broken = lay(new BrokenEntity(BedEntities.BROKEN, rooms()), 121.9, 0.0, 225.0, 90.0F);
            health = p.getHealth();
        });
        after(70, () -> {
            note("the broken soldier: thing " + broken.thing() + ", at " + Rooms.local(broken.getPos()) + ", yaw " + broken.getYaw() + ", after " + broken.getTarget() + ", one's life " + p.getHealth() + ", dark " + run().dark()
                + ", lit " + run().lit(broken.getPos()));
            check("bed: the broken soldier's bayonet reaches whoever stands before him", p.getHealth() < health && broken.isAlive() && !broken.thing());
            p.setHealth(20.0F);
            hold(ItemStack.EMPTY);
            Vec3d ahead = Vec3d.fromPolar(0.0F, broken.getYaw());
            Vec3d at = Rooms.local(broken.getPos());
            put(at.x + ahead.x * 1.6, at.y, at.z + ahead.z * 1.6);
            touch(broken);
            boolean stands = broken.isAlive() && !broken.isRemoved();
            yaw = broken.getYaw();
            // quickly to the other side of him: he turns as a clock hand turns
            put(at.x - ahead.x * 2.4, at.y, at.z - ahead.z * 2.4);
            check("bed: from before him one cannot come at the spring", stands);
        });
        after(6, () -> {
            float turned = Math.abs(net.minecraft.util.math.MathHelper.wrapDegrees(broken.getYaw() - yaw));
            note("the broken soldier has turned by " + turned + " in six ticks");
            check("bed: he turns slowly", turned <= 45.0F);
            touch(broken);
            check("bed: from behind one can pull the spring out of his back, and he falls to pieces that can be mended", broken.isRemoved() && lies(BedItems.SPRING) == 1 && lies(BedItems.BROKEN_SOLDIER) == 1
                && deed(p, "unsprung") && knows("bed_broken"));
            sweep();
            // ---- a bear draws them off
            put(190.0, 0.0, 20.0);
            BearEntity bear = new BearEntity(BedEntities.BEAR, rooms());
            bear.of(p, new ItemStack(BedItems.BEAR));
            Vec3d at = vec(120.0, 0.0, 225.0);
            bear.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
            rooms().spawnEntity(bear);
            one = lay(new DustEntity(BedEntities.DUST, rooms()), 127.0, 0.0, 225.0, 90.0F);
            one.weigh(1);
        });
        after(140, () -> {
            BearEntity bear = about(BearEntity.class).stream().findFirst().orElse(null);
            check("bed: what comes near a bear goes for the bear, and he boxes its ears", bear != null && (bear.getHealth() < bear.getMaxHealth() || !one.isAlive()) && (!one.isAlive() || one.getHealth() < one.getMaxHealth()));
            about(BearEntity.class).forEach(Entity::discard);
            sweep();
            // ---- the shadow of a branch: it wants somebody with a light at their back by a wall
            run().setNight(3);
            List<BranchEntity> hangs = about(BranchEntity.class);
            check("bed: on the third night a shadow hangs on the wall", hangs.size() == 1);
            for (Entity e : List.copyOf(run().foes.all())) {
                if (e instanceof Foe && !(e instanceof BranchEntity)) {
                    e.discard();
                }
            }
            branch = hangs.isEmpty() ? null : hangs.get(0);
            put(p, 2.5, 0.0, 60.0, 90.0F, 0.0F);
            rooms().setBlockState(at(5, 1, 60), Scribbles.SCRIBBLE.getDefaultState(), 2);
            if (branch != null) {
                branch.hang(Direction.EAST, 0.0, 3.0, 66.0);
            }
            run().set(NightRun.Phase.DARK, 2000, 0.0F);
            health = p.getHealth();
        });
        after(5, () -> {
            // the lamp is found from where one stands, and one's shadow lies on the side away from it: farther up the wall the more afraid the child is
            Vec3d lamp = Shade.lamp(rooms(), p.getEyePos());
            double[] calm = Shade.onWall(p, 0.0, 9.0), afraid = Shade.onWall(p, 1.0, 9.0);
            note("the shadow of one by the wall: the lamp " + (lamp == null ? "none" : Rooms.local(lamp)) + ", on the wall " + java.util.Arrays.toString(calm) + ", in fear " + java.util.Arrays.toString(afraid));
            check("bed: a shadow falls on the wall away from the lamp", lamp != null && Rooms.local(lamp).squaredDistanceTo(5.5, 1.5, 60.5) < 0.1 && calm != null && calm[3] == 3.0 && calm[0] == 0.0 && Math.abs(calm[2] - 60.0) < 1.5 && afraid != null && afraid[1] >= calm[1]);
            check("bed: lamps seem to hang lower in fear", Shade.hangs(13.0, 0.0) == 13.0 && Shade.hangs(13.0, 1.0) < 4.0 && Shade.hangs(0.5, 1.0) == 0.5);
        });
        after(95, () -> {
            check("bed: whoever throws a shadow on a wall is taken hold of by it", branch != null && branch.held() == p.getId() && p.hasStatusEffect(StatusEffects.SLOWNESS) && p.getHealth() < health && knows("bed_branch"));
            check("bed: it cannot be struck", branch != null && !branch.damage(p.getDamageSources().playerAttack(p), 10.0F));
            rooms().removeBlock(at(5, 1, 60), false);
            p.setHealth(20.0F);
            put(p, 8.0, 0.0, 60.0, 90.0F, 0.0F);
        });
        after(20, () -> {
            check("bed: without the shadow it lets go", branch.held() == 0);
            hold(Toys.fresh(BedItems.TORCH));
            use();
            LIVE.add(p);
        });
        for (int i = 0; i < 80; i++) {
            after(2, () -> {
                if (!branch.isRemoved()) {
                    // one keeps the light on it wherever it goes along the wall
                    Vec3d at = Rooms.local(branch.getPos());
                    put(p, 8.0, Math.max(0.0, at.y - 1.6), at.z, 90.0F, 0.0F);
                }
            });
        }
        after(5, () -> {
            LIVE.clear();
            check("bed: in the light of a torch it burns away for the night", branch.isRemoved());
            int beaten = d().count("bed_beaten");
            sweep();
            branch = new BranchEntity(BedEntities.BRANCH, rooms());
            Vec3d at = vec(1.0, 4.0, 60.0);
            branch.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
            branch.hang(Direction.EAST, 0.0, 4.0, 60.0);
            rooms().spawnEntity(branch);
            run().foes.add(branch);
            health = beaten;
            put(190.0, 0.0, 20.0);
            for (int y = 2; y <= 6; y++) {
                for (int z = 56; z <= 64; z++) {
                    rooms().setBlockState(at(0, y, z), Scribbles.SCRIBBLE.getDefaultState().with(net.minecraft.state.property.Properties.FACING, Direction.EAST), 2);
                }
            }
        });
        after(150, () -> {
            note("the branch over a drawn sun: burnt " + branch.burnt() + ", gone " + branch.isRemoved());
            check("bed: so it does where a sun is drawn", branch.isRemoved() || branch.burnt() > 0.2F);
            sweep();
        });
    }
}
