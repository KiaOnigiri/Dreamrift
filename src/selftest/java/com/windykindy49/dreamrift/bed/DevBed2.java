package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.draw.CrayonItem;
import com.windykindy49.dreamrift.bed.entity.BearEntity;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.BundleEntity;
import com.windykindy49.dreamrift.bed.entity.ChildEntity;
import com.windykindy49.dreamrift.bed.entity.DustEntity;
import com.windykindy49.dreamrift.bed.entity.Foe;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.Child;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.core.SleepManager;
import java.util.List;
import java.util.Map;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** b2: a night from its evening to its morning; what frightens the child and what calms them; what comes of a night that ends badly, and of one watched through. */
final class DevBed2 {
    private static DustEntity walker;
    private static int farBefore, litWide;
    private static float before;
    private static Map<String, Float> why;

    private DevBed2() {
    }

    /** How many spots of the floor the light from the door lies on. */
    static int lit() {
        int n = 0;
        for (int x = 0; x < Room.W; x += 2) {
            for (int z = 60; z < Room.L; z += 2) {
                BlockState s = state(x, -1, z);
                if (s.contains(Mats.LIT) && s.get(Mats.LIT)) {
                    n++;
                }
            }
        }
        return n;
    }

    static DustEntity dust(double x, double y, double z, int mass) {
        DustEntity e = new DustEntity(BedEntities.DUST, rooms());
        e.weigh(mass);
        Vec3d at = vec(x, y, z);
        e.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
        rooms().spawnEntity(e);
        run().foes.add(e);
        return e;
    }

    private static boolean has(String what, double from, double to) {
        Float f = run().child.why.get(what);
        return f != null && f >= from && f <= to;
    }

    private static BlockPos bedThere() {
        for (BlockPos q : BlockPos.iterate(at(Room.GLADE_X - 5, 0, Room.GLADE_Z - 5), at(Room.GLADE_X + 5, 4, Room.GLADE_Z + 5))) {
            if (rooms().getBlockState(q).getBlock() instanceof BedBlock) {
                return q.toImmutable();
            }
        }
        return null;
    }

    /** The little house is a likeness: its bed does not go off, nothing comes off it, nothing opens in it, nothing is put to it; and whoever sleeps in the open has one of cubes. */
    private static void likeness() {
        BlockPos bed = bedThere();
        if (bed == null) {
            return;
        }
        com.windykindy49.dreamrift.core.Dreamer d = d();
        net.minecraft.nbt.NbtCompound had = d.bedroom;
        net.minecraft.world.GameMode was = p.interactionManager.getGameMode();
        p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
        put(p, Room.GLADE_X + 0.5, 0.0, Room.GLADE_Z + 7.5, 180.0F, 0.0F);
        hold(ItemStack.EMPTY);
        boolean lies = click(bed, net.minecraft.util.math.Direction.UP).isAccepted();
        check("bed: nobody lies down in the bed of the little house, and it does not go off", !lies && rooms().getBlockState(bed).getBlock() instanceof BedBlock && !p.isSleeping() && p.getHealth() == 20.0F);
        BlockPos chest = at(Room.GLADE_X + 5, 0, Room.GLADE_Z + 5);
        net.minecraft.block.BlockState there = rooms().getBlockState(chest);
        rooms().setBlockState(chest, net.minecraft.block.Blocks.ENDER_CHEST.getDefaultState());
        boolean opens = click(chest, net.minecraft.util.math.Direction.UP).isAccepted() || p.currentScreenHandler != p.playerScreenHandler;
        boolean comes = p.interactionManager.tryBreakBlock(chest);
        check("bed: nothing opens in it, and nothing comes off it", !opens && !comes && rooms().getBlockState(chest).isOf(net.minecraft.block.Blocks.ENDER_CHEST));
        hold(new ItemStack(net.minecraft.item.Items.OAK_PLANKS));
        boolean put = click(chest, net.minecraft.util.math.Direction.UP).isAccepted();
        check("bed: and nothing is put to it", !put && rooms().getBlockState(chest.up()).isAir() && held().getCount() == 1);
        hold(ItemStack.EMPTY);
        rooms().setBlockState(chest, net.minecraft.block.Blocks.SWEET_BERRY_BUSH.getDefaultState().with(net.minecraft.block.SweetBerryBushBlock.AGE, 3), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
        click(chest, net.minecraft.util.math.Direction.UP);
        check("bed: nobody picks anything there either", rooms().getBlockState(chest).get(net.minecraft.block.SweetBerryBushBlock.AGE) == 3);
        rooms().setBlockState(chest, there);
        // ---- somebody who sleeps in the open
        BlockPos high = DevBedDoor.overworld().getSpawnPos().withY(250);
        d.bedroom = com.windykindy49.dreamrift.core.Snapshot.capture(DevBedDoor.overworld(), high, 5, 1, 5);
        Gifts.own(run());
        int cubes = 0;
        for (BlockPos q : BlockPos.iterate(at(Room.GLADE_X - 5, 0, Room.GLADE_Z - 5), at(Room.GLADE_X + 5, 7, Room.GLADE_Z + 5))) {
            cubes += rooms().getBlockState(q).isOf(com.windykindy49.dreamrift.bed.block.BedBlocks.CUBE) ? 1 : 0;
        }
        note("a house of cubes: " + cubes + " of them, the bed " + (bedThere() != null) + ", one comes in " + (rooms().getBlockState(at(Room.GLADE_X - 2, 0, Room.GLADE_Z + 3)).isAir() && rooms().getBlockState(at(Room.GLADE_X - 2, 1, Room.GLADE_Z + 2)).isAir()));
        check("bed: for whoever sleeps in the open there stands a house of toy cubes, with a bed in it", cubes > 120 && bedThere() != null && rooms().getBlockState(at(Room.GLADE_X - 2, 0, Room.GLADE_Z + 3)).isAir());
        d.bedroom = had;
        Gifts.own(run());
        check("bed: and with what one had about one it is one's own again", bedThere() != null);
        p.changeGameMode(was);
    }

    static void script() {
        into(1);
        after(100, () -> {
            NightRun run = run();
            check("bed: in the room", inRoom(p) && run != null);
            litWide = lit();
            check("bed: in the evening the door is ajar, and a broad strip of light lies over the floor from it to the crack", litWide > 1000 && run.open() > 0.9 && run.lit(vec(30, 0, Room.CRACK_Z + 1)));
            List<Foe> foes = about(Foe.class);
            note("tonight: " + foes.stream().map(f -> f.getType().getUntranslatedName() + (f.thing() ? "" : " up") + (f.isAlive() ? "" : " dead") + " " + Rooms.local(f.getPos())).toList());
            check("bed: nine lumps of dust and a sock lie about the first night, and nothing else; in the evening each is a thing", foes.size() == 10 && foes.stream().filter(f -> f instanceof DustEntity).count() == 9
                && foes.stream().allMatch(Foe::thing) && run.foes.up().isEmpty());
            List<String> shut = new java.util.ArrayList<>();
            for (int[] a : com.windykindy49.dreamrift.bed.night.Foes.places()) {
                if (!rooms().isSpaceEmpty(new net.minecraft.util.math.Box(vec(a[0] - 0.9, 0.05, a[2] - 0.9), vec(a[0] + 1.9, 1.9, a[2] + 1.9)))) {
                    shut.add(a[0] + " " + a[2]);
                }
            }
            check("bed: every place where one of them may lie is free " + shut, shut.isEmpty());
            check("bed: somebody sleeps in the great bed", about(ChildEntity.class).size() == 1 && p.getUuid().equals(about(ChildEntity.class).get(0).who()));
            boolean home = false;
            for (BlockPos q : BlockPos.iterate(at(Room.GLADE_X - 5, 0, Room.GLADE_Z - 5), at(Room.GLADE_X + 5, 4, Room.GLADE_Z + 5))) {
                home |= rooms().getBlockState(q).getBlock() instanceof BedBlock;
            }
            check("bed: on the carpet stands the dreamer's own house, and their bed in it", home);
            likeness();
            run.set(NightRun.Phase.EVENING, NightRun.EVENING * 3 / 4, 0.0F);
            // one stands and looks at a lump of dust; it is turned the other way
            walker = dust(130.0, 0.0, 226.0, 1);
            walker.setYaw(0.0F);
            put(p, 124.0, 0.0, 226.0, -90.0F, 0.0F);
        });
        after(60, () -> {
            check("bed: a thing one looks at does not stir", Math.abs(walker.getYaw()) < 0.1F);
            turn(p, 90.0F, 0.0F);
        });
        after(60, () -> {
            check("bed: whoever looks away, and looks again, finds it turned to them", Math.abs(net.minecraft.util.math.MathHelper.wrapDegrees(walker.getYaw() - 90.0F)) < 8.0F && walker.thing());
            walker.discard();
            int now = lit();
            note("the strip of light: " + litWide + " spots at first, " + now + " at three quarters of the evening");
            check("bed: as the evening goes on the strip grows narrow", now < litWide * 0.6 && now > 20);
            before = run().fear();
            Child.loud(p, 3.0F);
            // nobody comes near the bed for a while
            put(150.0, 0.0, 40.0);
            run().set(NightRun.Phase.EVENING, NightRun.EVENING - 2, 0.0F);
        });
        after(120, () -> {
            NightRun run = run();
            check("bed: then the door is shut and it is dark", run.phase() == NightRun.Phase.DARK && lit() == 0 && run.dark());
            check("bed: before their hour they lie still in the dark too", about(Foe.class).stream().filter(f -> f.wakes > run.ticks() + 5).allMatch(Foe::thing));
            check("bed: the child has a page now", knows("bed_child") && knows("bed_defence"));
            quiet();
            why = run.child.why;
        });
        after(25, () -> {
            check("bed: in the dark with no light by the bed fear grows slowly, for the dark and for the want of a light", has("dark", 0.09, 0.11) && has("no_light", 0.29, 0.31) && why.size() == 2 && run().fear() > 0.0F);
            before = run().fear();
            // a light by the bed: a sun in yellow wax
            rooms().setBlockState(at(Room.BED_X1 + 3, 0, 190), com.windykindy49.dreamrift.bed.draw.Scribbles.SCRIBBLE.getDefaultState());
        });
        after(45, () -> {
            check("bed: with a light by the bed it does not grow at all", has("lamp", -0.13, -0.11) && !why.containsKey("no_light") && run().child.lamped() && run().fear() <= before + 0.5F);
            // ---- something by the bed
            run().set(NightRun.Phase.DARK, 2000, 40.0F);
            walker = dust(Room.BED_X1 + 4.5, 0.0, 180.0, 2);
            walker.setAiDisabled(true);
        });
        after(45, () -> {
            check("bed: what stands by the bed in the dark frightens the child", !walker.thing() && has("foes", 0.3, 2.0));
            before = why.getOrDefault("foes", 0.0F);
            check("bed: and is the larger for that", walker.size() > 1.3F);
            walker.smiledAt();
        });
        after(45, () -> {
            note("up: " + run().foes.up().stream().map(f -> f.getType().getUntranslatedName() + " " + f.funny() + " " + f.dread() + " " + Rooms.local(f.getPos())).toList());
            note("at a smile: funny " + walker.funny() + ", " + why + ", before " + before + ", size " + walker.size() + ", fear " + run().fear());
            check("bed: at a smile it is small and silly, and frightens a quarter as much", walker.funny() && why.getOrDefault("foes", 0.0F) < before * 0.4F);
            run().child.car();
        });
        after(25, () -> {
            check("bed: while the lights of a car go over the ceiling everything is a thing", walker.thing() && !why.containsKey("foes"));
            walker.discard();
            put(Room.BED_X1 + 6.0, 0.0, 170.0);
            Child.loud(p, 1.0F);
        });
        after(20, () -> {
            check("bed: a noise by the bed frightens the child", has("noise", 0.5, 1.5));
            put(190.0, 0.0, 20.0);
            Child.loud(p, 3.0F);
        });
        after(20, () -> {
            check("bed: one at the other end of the room does not", !why.containsKey("noise"));
            // ---- the music box
            BlockPos box = at(Room.MUSIC_BOX[0], Room.MUSIC_BOX[1], Room.MUSIC_BOX[2]);
            put(Room.MUSIC_BOX[0] + 2.5, 0.0, Room.MUSIC_BOX[2] + 0.5);
            boolean is = rooms().getBlockEntity(box) instanceof BedThings.MusicBoxEntity;
            for (int i = 0; i < 8; i++) {
                click(box, Direction.UP);
            }
            check("bed: the music box stands by the bed and is wound by hand", is && rooms().getBlockEntity(box) instanceof BedThings.MusicBoxEntity m && m.wound >= BedThings.TUNE - 8 && m.wound <= BedThings.TUNE);
            BearEntity bear = new BearEntity(BedEntities.BEAR, rooms());
            bear.of(p, new ItemStack(BedItems.BEAR));
            Vec3d by = vec(Room.BED_X1 + 6.0, 0.0, 200.0);
            bear.refreshPositionAndAngles(by.x, by.y, by.z, 0.0F, 0.0F);
            rooms().spawnEntity(bear);
            // a smile on the wall over the bed's foot, drawn from the floor
            p.setPitch(0.0F);
            run().set(NightRun.Phase.DARK, 2000, 40.0F);
        });
        after(45, () -> {
            check("bed: its tune calms the child, and so does a bear that sits by the bed", has("music", -0.95, -0.85) && has("bear", -0.5, -0.4) && run().fear() < 39.0F);
            about(BearEntity.class).forEach(Entity::discard);
            int drawn = 0;
            for (int i = 0; i < 4; i++) {
                boolean one = wax(CrayonItem.Wax.PINK, 3.5, 0.0, 138.5 + i, 90.0F, -25.0F);
                drawn += one ? 1 : 0;
                note("smile " + i + " " + one + " " + held() + " worn " + held().getDamage() + " " + state(0, 3, 138 + i) + " eye " + Rooms.local(p.getEyePos()) + " looks " + p.getRotationVec(1.0F));
            }
            check("bed: smiles can be drawn on the wall by the bed", drawn == 4);
        });
        after(25, () -> {
            check("bed: smiles calm the child, and no more than three of them count", com.windykindy49.dreamrift.bed.draw.Scribbles.smiles(run()) == 4 && has("smiles", -0.61, -0.59));
            // ---- the bed itself is no way through
            put(25.0, 0.0, 200.0);
        });
        after(10, () -> {
            Vec3d at = Rooms.local(p.getPos());
            check("bed: whoever goes far in under the great bed finds themselves on the way out again", at.x > Room.BED_X1 - 14.0 && p.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.DARKNESS));
            // ---- the way there for one who walks there
            quiet();
            put(150.0, 0.0, 20.0);
            run().set(NightRun.Phase.DARK, 2000, 0.0F);
            walker = dust(170.0, 0.0, 120.0, 1);
        });
        after(5, () -> farBefore = run().field.far(walker.getPos()));
        after(160, () -> {
            int now = run().field.far(walker.getPos());
            note("a lump of dust on its way to the bed: " + farBefore + " steps from it, eight seconds later " + now);
            check("bed: what has got up goes to the bed, by the way there is", walker.isAlive() && !walker.thing() && farBefore > 60 && now < farBefore - 12);
            quiet();
            // ---- a night that ends badly
            p.getInventory().clear();
            p.getInventory().setStack(3, new ItemStack(BedItems.THREAD, 6));
            d().memory.getCompound("bed_came_with").remove("items");
            put(60.0, 0.0, 200.0);
            run().set(NightRun.Phase.DARK, 3000, 99.9F);
            run().frighten(5.0F);
        });
        after(20, () -> {
            NightRun run = run();
            int shade = 0;
            for (BlockPos q : BlockPos.iterate(at(85, 90, 103), at(115, 119, 133))) {
                BlockState s = rooms().getBlockState(q);
                shade += s.isOf(BedBlocks.SHADE) && s.get(Mats.LIT) ? 1 : 0;
            }
            check("bed: when the child can bear no more they wake and cry, and the paper moon goes on under the ceiling", run != null && run.phase() == NightRun.Phase.CRY && shade > 50 && !run.dark() && deed(p, "cried"));
        });
        after(NightRun.CRYING + 5, () -> {
            check("bed: and everybody is carried out: one is awake, and the night does not count", !SleepManager.isAsleep(p) && Bed.nights(d()) == 0 && p.getWorld() == DevBedDoor.overworld());
            check("bed: what one found that night is not in one's pockets any more", !d().memory.getCompound("bed_pockets").toString().contains("bed_thread"));
            // ---- the next sleep: the bundle lies where one stood
            sleep(p);
            Rooms.crawl(p, d().home());
        });
        after(230, () -> {
            List<BundleEntity> left = about(BundleEntity.class);
            check("bed: it lies in a bundle where one stood", left.size() == 1 && !left.get(0).parcel() && left.get(0).in().stream().anyMatch(s -> s.isOf(BedItems.THREAD) && s.getCount() == 6)
                && Rooms.local(left.get(0).getPos()).distanceTo(new Vec3d(60.0, 0.0, 200.0)) < 3.0);
            if (!left.isEmpty()) {
                Vec3d by = Rooms.local(left.get(0).getPos());
                put(by.x + 1.0, by.y, by.z);
                touch(left.get(0));
            }
            check("bed: and is untied there", count(BedItems.THREAD) == 6 && about(BundleEntity.class).isEmpty());
            check("bed: the paper moon is out again", run().phase() == NightRun.Phase.EVENING);
            // ---- one falls there
            p.getInventory().setStack(9, new ItemStack(BedItems.RUBBER, 2));
            put(120.0, 0.0, 20.0);
            p.damage(p.getDamageSources().generic(), 200.0F);
        });
        after(10, () -> {
            check("bed: whoever falls in the room only wakes", !SleepManager.isAsleep(p) && p.isAlive() && p.getWorld() == DevBedDoor.overworld());
            sleep(p);
            Rooms.crawl(p, d().home());
        });
        after(230, () -> {
            List<BundleEntity> left = about(BundleEntity.class);
            check("bed: and finds what they had found that night where they fell, and what they had before in their pockets", left.size() == 1 && left.get(0).in().stream().anyMatch(s -> s.isOf(BedItems.RUBBER))
                && count(BedItems.RUBBER) == 0);
            left.forEach(Entity::discard);
            // ---- a rest in the evening, and a night watched through
            put(60.0, 0.0, 150.0);
            hold(new ItemStack(BedItems.MATCHBOX_BED));
            BlockPos floor = at(60, -1, 154);
            click(floor, Direction.UP);
            boolean stands = rooms().getBlockState(floor.up()).isOf(BedThings.MATCHBOX_BED) || rooms().getBlockState(floor.up().south()).isOf(BedThings.MATCHBOX_BED);
            click(floor.up(), Direction.UP);
            check("bed: whoever lies down in a bed of a matchbox lets the evening go by", stands && run().ticks() >= NightRun.EVENING - 300 && run().phase() == NightRun.Phase.EVENING);
            quiet();
            p.getInventory().setStack(4, new ItemStack(BedItems.KEY));
            run().set(NightRun.Phase.DARK, NightRun.DARKNESS - 3, 20.0F);
        });
        after(20, () -> check("bed: after the dark comes the morning, and nothing gets up in it", run().phase() == NightRun.Phase.DAWN && !run().dark()));
        after(NightRun.DAWN + 10, () -> {
            check("bed: in the morning one wakes of oneself, and the night counts", !SleepManager.isAsleep(p) && Bed.nights(d()) == 1 && deed(p, "night_1") && knows("bed_badges"));
            List<BundleEntity> parcels = near(DevBedDoor.overworld(), BundleEntity.class, p.getPos(), 6.0);
            check("bed: under the bed lies the gift of the first night: the badge, and a fort for the way", parcels.size() == 1 && parcels.get(0).in().stream().anyMatch(s -> s.isOf(BedItems.BADGES[0]))
                && parcels.get(0).in().stream().anyMatch(s -> s.isOf(BedItems.TRAVEL_FORT)));
            parcels.forEach(Entity::discard);
            check("bed: what one had in one's pockets in the room stays there", d().memory.getCompound("bed_pockets").toString().contains("bed_key"));
        });
    }
}
