package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.block.Candle;
import com.windykindy49.dreamrift.bed.block.Fort;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.BundleEntity;
import com.windykindy49.dreamrift.bed.entity.DustEntity;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.entity.HamsterEntity;
import com.windykindy49.dreamrift.bed.entity.HookEntity;
import com.windykindy49.dreamrift.bed.entity.MothEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Toys3;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Opened;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Sheet;
import com.windykindy49.dreamrift.bed.room.Wardrobe;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** b10: the fifth night. The wardrobe opens, and there is a wood in it; moths, what they eat, what they shun and what they fly into; whoever scratches there; the pin on its thread, the handkerchief, the slippers. */
public final class DevBed10 {
    private static MothEntity moth;
    private static HamsterEntity hamster;
    private static HookEntity hook;
    private static Vec3d was;
    private static float health, fear;
    private static double fell;
    private static int scratched;

    private DevBed10() {
    }

    private static boolean passes(BlockPos p) {
        // (what one climbs by is no wall, though it may hold one)
        return rooms().getBlockState(p).isIn(BlockTags.CLIMBABLE) || rooms().getBlockState(p).getCollisionShape(rooms(), p).isEmpty();
    }

    /** Whether one can stand on this spot: a floor under it that is not too high, and room for two blocks. Gives how high above the spot one stands, or less than nothing. */
    private static double floor(BlockPos p) {
        var in = rooms().getBlockState(p).getCollisionShape(rooms(), p);
        double up = in.isEmpty() ? 0.0 : in.getMax(Direction.Axis.Y);
        if (up > 0.6 || !passes(p.up()) && up > 0.2 || !passes(p.up())) {
            return -1.0;
        }
        if (in.isEmpty() && passes(p.down())) {
            return -1.0;
        }
        return up;
    }

    /** All the places that one who walks, jumps a block high, climbs and does not fear a fall of six comes to from here. */
    public static Set<BlockPos> reach(BlockPos from) {
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> todo = new ArrayDeque<>();
        todo.add(from);
        seen.add(from);
        while (!todo.isEmpty()) {
            BlockPos p = todo.poll();
            boolean climbs = rooms().getBlockState(p).isIn(BlockTags.CLIMBABLE);
            if (climbs) {
                for (BlockPos q : new BlockPos[]{p.up(), p.down()}) {
                    if (rooms().getBlockState(q).isIn(BlockTags.CLIMBABLE) || floor(q) >= 0.0) {
                        if (seen.add(q)) {
                            todo.add(q);
                        }
                    }
                }
            }
            for (Direction d : Direction.Type.HORIZONTAL) {
                for (int dy = 1; dy >= -6; dy--) {
                    BlockPos q = p.offset(d).up(dy);
                    boolean on = floor(q) >= 0.0 || dy >= 0 && rooms().getBlockState(q).isIn(BlockTags.CLIMBABLE) && passes(q.up());
                    if (on && (dy < 1 || passes(p.up(2)))) {
                        if (seen.add(q)) {
                            todo.add(q);
                        }
                        break;
                    }
                    if (dy <= 0 && !passes(q)) {
                        break;
                    }
                }
            }
            if (seen.size() > 400000) {
                break;
            }
        }
        return seen;
    }

    public static boolean comes(Set<BlockPos> all, int x, int y, int z, int r) {
        for (BlockPos q : BlockPos.iterate(at(x - r, y - 1, z - r), at(x + r, y + 1, z + r))) {
            if (all.contains(q)) {
                return true;
            }
        }
        return false;
    }

    private static MothEntity moth(double x, double y, double z) {
        MothEntity m = new MothEntity(BedEntities.MOTH, rooms());
        Vec3d v = vec(x, y, z);
        m.refreshPositionAndAngles(v.x, v.y, v.z, 0.0F, 0.0F);
        m.wakes = 0;
        rooms().spawnEntity(m);
        run().foes.add(m);
        return m;
    }

    private static int lying(Item item) {
        return about(FoundEntity.class, e -> e.stack().isOf(item)).stream().mapToInt(e -> e.stack().getCount()).sum();
    }

    static void script() {
        into(5);
        after(20, () -> {
            check("bed: in the fifth night the house and the wardrobe with its wood stand open", inRoom(p) && run().night() == 5 && (run().opened() & Opened.WAYS) == (Opened.HOUSE | Opened.WARDROBE | Opened.WOOD));
            int wrong = 0;
            String first = "";
            for (int place : new int[]{Opened.WARDROBE, Opened.WOOD}) {
                Sheet s = Opened.sheet(place);
                for (int y = s.y0; y <= s.y1; y++) {
                    for (int z = s.z0; z <= s.z1; z++) {
                        for (int x = s.x0; x <= s.x1; x++) {
                            if (place == Opened.WARDROBE && x >= Wardrobe.X0) {
                                continue;
                            }
                            BlockState want = com.windykindy49.dreamrift.bed.block.Mats.state(s.name(x, y, z)), is = rooms().getBlockState(at(x, y, z));
                            if (is != want && !is.contains(Properties.LIT) && !is.isOf(com.windykindy49.dreamrift.bed.block.Doll.SEWN)
                                && !is.isOf(com.windykindy49.dreamrift.guard.strange.Strange.HUNGRY_RUG)) {
                                wrong++;
                                first = first.isEmpty() ? x + " " + y + " " + z + " " + is + " for " + want : first;
                            }
                        }
                    }
                }
            }
            note("the wardrobe and the wood: " + wrong + " wrong " + first);
            check("bed: every block of the wardrobe and of the wood is where it is drawn", wrong == 0);
            // ---- one gets in on foot, and everywhere
            Set<BlockPos> ways = reach(at(150, 0, 87));
            StringBuilder lost = new StringBuilder();
            for (int[] h : Wardrobe.HIDES) {
                lost.append(comes(ways, h[0], h[1], h[2], 1) ? "" : " hide " + h[0] + "," + h[2]);
            }
            for (int[] f : Wardrobe.FINDS) {
                lost.append(comes(ways, f[0], f[1], f[2], 2) ? "" : " find " + f[0] + "," + f[1] + "," + f[2]);
            }
            // (what is strewn is strewn a little at a time)
            note("from the carpet one comes to " + ways.size() + " places; not to" + lost);
            // (the wood is far from the bed, and its corners wake one after another)
            com.windykindy49.dreamrift.DevBedDoor.hold(() -> about(MothEntity.class).size() == com.windykindy49.dreamrift.bed.night.Foes.MOTHS);
            check("bed: by the scarf one comes on foot into the wardrobe, through it, and to every corner of the wood and up to its shelf", lost.length() == 0 && comes(ways, Wardrobe.LAMP[0] + 2, Wardrobe.LAMP[1], Wardrobe.LAMP[2], 1));
        });
        after(120, () -> {
            // ---- what lies there
            note("seeds " + lying(BedItems.SEED) + ", fur " + lying(BedItems.FUR) + ", silk " + lying(BedItems.SILK) + ", pins " + lying(BedItems.HOOK) + ", lavender " + lying(BedItems.LAVENDER) + ", candles " + lying(BedItems.CANDLE));
            check("bed: there are seeds enough in it, and fur, silk and bent pins", lying(BedItems.SEED) >= 3 && lying(BedItems.FUR) > 0 && lying(BedItems.SILK) > 0 && lying(BedItems.HOOK) > 0);
            check("bed: the page of the wardrobe is open to whoever comes in this night", knows("bed_wardrobe"));
            // (where the wood has not come up yet on a slow machine, there one of them is not seen; but the night knows of all)
            List<MothEntity> all = about(MothEntity.class);
            all.forEach(m -> note("a moth at " + Rooms.local(m.getPos()) + ", " + (m.thing() ? "a thing" : "up") + ", " + m.size()));
            check("bed: by light the moths are small, and sit", !all.isEmpty() && all.stream().allMatch(m -> m.thing() && m.size() < 0.5F) && run().foes.all().stream().filter(e -> e instanceof MothEntity).count() == com.windykindy49.dreamrift.bed.night.Foes.MOTHS);
            hamster = run().closet.hamster();
            check("bed: whoever scratches there has a hole to sit in", hamster != null && !hamster.tame() && Rooms.local(hamster.getPos()).x > Wardrobe.X0);
            run().foes.all().stream().filter(e -> e instanceof com.windykindy49.dreamrift.bed.entity.Foe).toList().forEach(net.minecraft.entity.Entity::discard);
            // ---- it runs from one who strides, and stays for one who creeps with a seed
            was = hamster.getPos();
            Vec3d by = Rooms.local(was);
            put(p, by.x, by.y, by.z + 4.0, 180.0F, 0.0F);
            p.setSneaking(false);
        });
        after(60, () -> {
            check("bed: it runs from whoever comes up to it upright", hamster.getPos().distanceTo(was) > 4.0);
        });
        after(100, () -> {
            Vec3d at = Rooms.local(hamster.getPos());
            hold(new ItemStack(BedItems.SEED, 5));
            p.setSneaking(true);
            put(p, at.x - 2.5, at.y, at.z, -90.0F, 0.0F);
            was = hamster.getPos();
        });
        after(40, () -> {
            check("bed: it does not run from one who creeps with a seed in the hand", hamster.getPos().distanceTo(was) < 4.0 && hamster.trust() == 0);
            touch(hamster);
            check("bed: it takes the seed, and has a page in the book", hamster.trust() == 1 && count(BedItems.SEED) == 4 && knows("bed_hamster"));
            touch(hamster);
            check("bed: with its mouth full it takes no other", hamster.trust() == 1 && count(BedItems.SEED) == 4);
        });
        after(45, () -> touch(hamster));
        after(45, () -> {
            touch(hamster);
            check("bed: after three seeds it is one's own", hamster.tame() && count(BedItems.SEED) == 2);
            p.getInventory().clear();
            touch(hamster);
            check("bed: crouching one looks into its cheeks", p.currentScreenHandler instanceof net.minecraft.screen.GenericContainerScreenHandler h && h.getRows() == 2);
            hamster.cheeks().setStack(3, new ItemStack(BedItems.MARBLE, 7));
            p.closeHandledScreen();
            p.setSneaking(false);
            touch(hamster);
            check("bed: and otherwise one gets on its back, and it goes where one wants", p.getVehicle() == hamster && hamster.getControllingPassenger() == p && hamster.full() == 1);
            p.stopRiding();
            Vec3d to = vec(150.5, 0.0, 150.5);
            hamster.refreshPositionAndAngles(to.x, to.y, to.z, 45.0F, 0.0F);
            // ---- the dark. A moth, and somebody in slippers
            run().set(NightRun.Phase.DARK, 1000, 0.0F);
            put(p, 100.5, 0.0, 120.5, 0.0F, 0.0F);
            p.getInventory().clear();
            p.equipStack(EquipmentSlot.FEET, new ItemStack(BedItems.SLIPPERS));
            moth = moth(106.0, 2.0, 120.5);
            health = p.getHealth();
        });
        after(120, () -> {
            check("bed: slippers are worn on the feet", Toys3.Slippers.on(p) && p.getEquippedStack(EquipmentSlot.FEET).getAttributeModifiers(EquipmentSlot.FEET).size() == 1);
            check("bed: in the dark it is as large as a wolf, and flies", !moth.thing() && moth.size() > 0.85F && moth.hasNoGravity());
            note("health " + p.getHealth() + ", slippers worn by " + p.getEquippedStack(EquipmentSlot.FEET).getDamage());
            check("bed: it bites, and eats of what one has on", p.getHealth() < health && p.getEquippedStack(EquipmentSlot.FEET).getDamage() >= MothEntity.EATS && knows("bed_moth"));
            // ---- lavender
            p.setHealth(20.0F);
            p.getInventory().setStack(9, new ItemStack(BedItems.LAVENDER));
        });
        after(100, () -> {
            health = p.getHealth();
            was = moth.getPos();
        });
        after(80, () -> {
            double far = moth.getPos().distanceTo(p.getPos());
            note("with lavender it is " + far + " blocks off; the sachet is worn by " + p.getInventory().getStack(9).getDamage());
            check("bed: it leaves alone whoever has lavender on them, and keeps away", p.getHealth() >= health && moth.getTarget() == null && far > MothEntity.SCENT - 1.0);
            p.getInventory().clear();
            // ---- a flame
            BlockPos on = at(100, 0, 112);
            hold(new ItemStack(BedItems.CANDLE));
            rooms().setBlockState(on, Blocks.AIR.getDefaultState());
            put(p, 100.5, 0.0, 115.5, 180.0F, 60.0F);
            boolean lay = click(on.down(), Direction.UP).isAccepted();
            BlockState s = rooms().getBlockState(on);
            check("bed: the stub of a candle can be set down, and burns", lay && s.isOf(Candle.CANDLE) && s.get(Candle.WAX) == 4 && s.getLuminance() == 15 && Candle.near(rooms(), Vec3d.ofCenter(on), 3.0) != null);
            Vec3d v = vec(108.5, 3.0, 118.5);
            moth.refreshPositionAndAngles(v.x, v.y, v.z, 0.0F, 0.0F);
        });
        after(160, () -> {
            BlockState s = state(100, 0, 112);
            check("bed: a moth that sees it thinks of nothing else, and burns; and takes some of the wax with it", !moth.isAlive() && s.isOf(Candle.CANDLE) && s.get(Candle.WAX) == 3 && p.getHealth() >= health);
            hold(ItemStack.EMPTY);
            click(at(100, 0, 112), Direction.UP);
            check("bed: one takes up what is left of it", state(100, 0, 112).isAir() && held().isOf(BedItems.CANDLE) && held().getOrCreateNbt().getInt("wax") == 3);
            p.getInventory().clear();
            // ---- a blanket on its pegs
            for (int[] q : new int[][]{{70, 150}, {74, 150}, {70, 154}, {74, 154}}) {
                rooms().setBlockState(at(q[0], 0, q[1]), Fort.PEG.getDefaultState());
            }
            boolean made = Fort.cover(rooms(), at(70, 0, 150), Direction.NORTH);
            put(p, 100.5, 0.0, 100.5, 0.0F, 0.0F);
            check("bed: (a blanket hangs)", made && Fort.over(rooms(), vec(72.5, 0.1, 152.5)) != null);
            moth = moth(80.0, 3.0, 150.0);
        });
        for (int i = 0; i < 5; i++) {
            after(100, () -> moth.setHealth(18.0F));
        }
        after(5, () -> {
            check("bed: it eats a blanket off its pegs, and leaves scraps", Fort.over(rooms(), vec(72.5, 0.1, 152.5)) == null && about(ItemEntity.class, e -> e.getStack().isOf(BedItems.SCRAP)).size() > 0 && about(ItemEntity.class, e -> e.getStack().isOf(BedItems.BLANKET)).isEmpty());
            run().set(NightRun.Phase.DARK, 3000, 0.0F);
        });
        after(400, () -> {
            Vec3d at = Rooms.local(moth.getPos());
            note("then it was at " + at);
            check("bed: then it goes to the great blanket", moth.isAlive() && at.y > Room.BED_TOP - 4 && at.x < Room.BED_X1 + 12 && at.z > Room.BED_Z0 - 12);
            moth.shoneFor(200);
        });
        after(60, () -> {
            check("bed: caught in a light it is a small thing again, and comes down", moth.thing() && moth.size() < 0.5F);
            moth.discard();
            // ---- the pin on its thread
            LIVE.add(p);
            hold(new ItemStack(BedItems.GRAPPLE));
            put(p, 100.5, 0.0, 14.5, 180.0F, -20.0F);
            use();
            hook = HookEntity.of(p);
        });
        after(20, () -> {
            check("bed: the pin flies, catches in a wall and holds", hook != null && !hook.isRemoved() && hook.holds() && hook.side() == Direction.SOUTH && held().getDamage() == 1);
            p.setSneaking(true);
        });
        after(5, () -> {
            check("bed: whoever crouches lets go of it", hook.isRemoved() && HookEntity.of(p) == null);
            p.setSneaking(false);
            put(p, 100.5, 0.0, 120.5, 0.0F, -70.0F);
            p.getItemCooldownManager().remove(BedItems.GRAPPLE);
            use();
            hook = HookEntity.of(p);
        });
        after(16, () -> {
            check("bed: its thread is four and twenty blocks long and no longer", hook.isRemoved());
            DustEntity d = new DustEntity(BedEntities.DUST, rooms());
            Vec3d v = vec(100.5, 0.0, 130.5);
            d.refreshPositionAndAngles(v.x, v.y, v.z, 0.0F, 0.0F);
            d.shoneFor(400);
            rooms().spawnEntity(d);
            run().foes.add(d);
            p.getItemCooldownManager().remove(BedItems.GRAPPLE);
            turn(p, 0.0F, 5.0F);
            use();
        });
        after(40, () -> {
            check("bed: what is small comes to one on it", about(DustEntity.class).stream().anyMatch(d -> d.distanceTo(p) < 5.0F));
            quiet();
            LIVE.clear();
        });
        // ---- where the thread takes one: over the edge of a wall, from a little below it and from a good way; onto a floor beyond a gap; and up a wall that has no edge
        swing("over an edge the pin holds close under", 14, 0, -46.4F, 14.0, 132.0);
        swing("and over one it holds two blocks under", 14, 0, -43.0F, 14.0, 132.0);
        swing("onto a wall no thicker than a block", -14, 0, -44.5F, 14.0, 132.0);
        swing("onto a floor on the other side", 6, 6, 9.5F, 6.0, 132.0);
        swing("on a wall that goes on one hangs", 40, 0, -30.0F, 6.5, 131.0);
        after(1, () -> {
            check("bed: it is made of a bent pin, a spool and thread", com.windykindy49.dreamrift.bed.item.Mending.ALL.stream().anyMatch(q -> q.broken() == BedItems.HOOK && q.result().isOf(BedItems.GRAPPLE)));
            // ---- the handkerchief
            hold(new ItemStack(BedItems.PARACHUTE));
            put(p, 100.5, 30.0, 120.5, 0.0F, 0.0F);
            p.setOnGround(false);
            p.setVelocity(0.0, -1.0, 0.0);
            for (int i = 0; i < 12; i++) {
                held().inventoryTick(rooms(), p, 0, true);
            }
            check("bed: under a handkerchief one falls no faster than a feather", p.getVelocity().y > -0.2 && p.fallDistance == 0.0F);
            put(p, 100.5, 0.0, 120.5, 0.0F, 0.0F);
            p.setOnGround(true);
            // ---- whoever scratches, once one knows them, frightens nobody
            fear = run().fear();
            run().set(NightRun.Phase.DAWN, NightRun.DAWN - 3, 0.0F);
        });
        after(20, () -> {
            check("bed: the fifth night watched through has its badge", Bed.story(d()) == 5 && !inRoom(p));
            List<BundleEntity> parcels = near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 12.0);
            check("bed: and its gift is the spool with the pin", parcels.stream().anyMatch(b -> b.in().stream().anyMatch(s -> s.isOf(BedItems.GRAPPLE)) && b.in().stream().anyMatch(s -> s.isOf(BedItems.BADGES[4]))));
            parcels.forEach(net.minecraft.entity.Entity::discard);
        });
        after(5, () -> {
            sleep(p);
            Rooms.keep(server, d().home(), 1200);
        });
        after(60, () -> Rooms.crawl(p, d().home()));
        after(3, () -> DevBedDoor.hold(() -> inRoom(p)));
        after(20, () -> {
            HamsterEntity h = run().closet.hamster();
            check("bed: in the nights after the hamster is where it was left, one's own, with what it had in its cheeks", h != null && h.tame() && Rooms.local(h.getPos()).distanceTo(new Vec3d(150.5, 0.0, 150.5)) < 14.0 && h.cheeks().getStack(3).isOf(BedItems.MARBLE)
                && h.cheeks().getStack(3).getCount() == 7 && h.full() == 1);
        });
    }

    /**
     * A wall of planks so high stands twelve blocks off, a thin one if that is less than nothing (with a stand of its own height before one, if one is to begin up there), one throws the pin at it, looking up so far, and goes where the thread takes one, as a
     * player's own game has them do. In the end one is so high, and at least so far.
     */
    private static void swing(String what, int tall, int from, float pitch, double ends, double beyond) {
        int high = Math.abs(tall), back = tall < 0 ? 132 : 135;
        after(1, () -> {
            for (int y = 0; y < high; y++) {
                for (int x = 98; x <= 102; x++) {
                    for (int z = 132; z <= back; z++) {
                        rooms().setBlockState(at(x, y, z), Blocks.OAK_PLANKS.getDefaultState());
                    }
                }
            }
            for (int y = 0; y < from; y++) {
                rooms().setBlockState(at(100, y, 120), Blocks.OAK_PLANKS.getDefaultState());
            }
            p.getItemCooldownManager().remove(BedItems.GRAPPLE);
            hold(new ItemStack(BedItems.GRAPPLE));
            put(p, 100.5, from, 120.5, 0.0F, pitch);
            use();
            hook = HookEntity.of(p);
        });
        for (int i = 0; i < 90; i++) {
            after(1, () -> {
                Vec3d v = !hook.isRemoved() && hook.holds() ? hook.pulls(p) : p.getVelocity();
                p.setVelocity(v);
                p.move(net.minecraft.entity.MovementType.SELF, v);
                p.setVelocity(v.x * 0.91, p.isOnGround() ? -0.0784 : (v.y - 0.08) * 0.98, v.z * 0.91);
            });
        }
        after(1, () -> {
            Vec3d l = Rooms.local(p.getPos());
            note(what + ": at " + l + ", the pin " + (hook.isRemoved() ? "is back" : "still holds"));
            check("bed: the pin on its thread, " + what, Math.abs(l.y - ends) < 1.6 && l.z > beyond - 1.6 && (high > 20 ? !hook.isRemoved() : hook.isRemoved() && p.isOnGround() && Math.abs(l.y - ends) < 0.01 && l.z > beyond - 0.3));
            hook.back();
            for (int y = 0; y < high; y++) {
                for (int x = 98; x <= 102; x++) {
                    for (int z = 132; z <= back; z++) {
                        rooms().setBlockState(at(x, y, z), Blocks.AIR.getDefaultState());
                    }
                }
            }
            for (int y = 0; y < from; y++) {
                rooms().setBlockState(at(100, y, 120), Blocks.AIR.getDefaultState());
            }
            p.setVelocity(Vec3d.ZERO);
        });
    }
}
