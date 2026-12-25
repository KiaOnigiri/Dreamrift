package com.windykindy49.dreamrift.bed;

import static com.windykindy49.dreamrift.DevBedDoor.after;
import static com.windykindy49.dreamrift.DevBedDoor.check;
import static com.windykindy49.dreamrift.DevBedDoor.note;
import static com.windykindy49.dreamrift.bed.DevBedTest.*;

import com.windykindy49.dreamrift.DevBedDoor;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.block.Bricks;
import com.windykindy49.dreamrift.bed.block.Fort;
import com.windykindy49.dreamrift.bed.entity.DustEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.core.SleepManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** b5: the fort of pegs and a blanket and whom it hides; furniture; what is put in their way: books, scattered bricks, lamps, dominoes, walls; the bricks; the fort for the way, awake. */
final class DevBed5 {
    private static DustEntity dust;
    private static ZombieEntity zombie;
    private static float health;
    private static int stood;

    private DevBed5() {
    }

    private static boolean fallen(BlockPos q) {
        BlockState s = rooms().getBlockState(q);
        return s.isOf(BedThings.DOMINO) && s.get((net.minecraft.state.property.BooleanProperty)BedThings.DOMINO.getStateManager().getProperty("fallen"));
    }

    static void script() {
        into(1);
        after(20, () -> {
            check("bed: in the room", inRoom(p));
            quiet();
            // ---- the fort: four pegs and a blanket. South of the carpet, where the floor is bare
            p.getInventory().clear();
            put(65.0, 0.0, 155.0);
            for (int[] at : new int[][]{{62, 158}, {67, 158}, {62, 163}, {67, 163}}) {
                hold(new ItemStack(BedItems.PEG));
                click(at(at[0], -1, at[1]), Direction.UP);
            }
            boolean pegs = true;
            for (int[] at : new int[][]{{62, 158}, {67, 158}, {62, 163}, {67, 163}}) {
                for (int y = 0; y < 3; y++) {
                    pegs &= state(at[0], y, at[1]).isOf(Fort.PEG);
                }
            }
            check("bed: a clothes-peg set on end is a post three blocks high", pegs);
            hold(new ItemStack(BedItems.BLANKET));
            turn(p, 0.0F, 0.0F);
            click(at(62, 1, 158), Direction.EAST);
            Fort.FortEntity fort = Fort.over(rooms(), vec(64.8, 0.0, 160.8));
            check("bed: a blanket thrown over the posts is a fort", fort != null && held().isEmpty() && fort.posts().length == 4 && !fort.travels() && knows("bed_fort") && deed(p, "fort_built"));
            check("bed: over the middle of it, under the middle of it and at its sides it is what it looks like", fort != null && fort.tent().high(64.8 - Rooms.local(fort.getPos()).getX(), 160.8 - Rooms.local(fort.getPos()).getZ()) > 1.9
                && rooms().isSpaceEmpty(new net.minecraft.util.math.Box(vec(64.4, 0.05, 160.4), vec(65.2, 1.85, 161.2))));
            run().set(NightRun.Phase.DARK, 2000, 0.0F);
            put(64.8, 0.0, 160.8);
        });
        after(200, () -> {
            check("bed: without a light under it one is not hidden", !Fort.hides(p));
            rooms().setBlockState(at(66, 0, 162), com.windykindy49.dreamrift.bed.draw.Scribbles.SCRIBBLE.getDefaultState());
        });
        after(10, () -> {
            check("bed: with a light under it one is", Fort.hides(p));
            dust = DevBed2.dust(64.8, 0.0, 154.0, 1);
        });
        after(120, () -> {
            check("bed: what gets up in the dark does not find one there", p.getHealth() == p.getMaxHealth() && dust.getTarget() == null);
            quiet();
            // one it was after has slipped in: it tugs at the blanket
            put(64.8, 0.0, 154.0);
            p.setHealth(20.0F);
            dust = DevBed2.dust(64.8, 0.0, 150.5, 4);
        });
        after(40, () -> {
            check("bed: outside it does", dust.getTarget() == p);
            put(64.8, 0.0, 160.8);
            p.setInvulnerable(true);
            stood = server.getTicks();
            Fort.HOLDS = 4;
            Fort.FortEntity f = Fort.over(rooms(), p.getPos());
            if (f != null) {
                f.tug(27.0F);
            }
        });
        after(400, () -> {
            boolean down = Fort.over(rooms(), vec(64.8, 0.0, 160.8)) == null;
            note("the blanket is down: " + down + ", items about " + about(ItemEntity.class).stream().map(i -> i.getStack().toString()).toList());
            check("bed: what was after one who has slipped in tugs at the blanket till it is down", down && about(ItemEntity.class).stream().anyMatch(i -> i.getStack().isOf(BedItems.BLANKET)));
            Fort.HOLDS = 30;
            p.setInvulnerable(false);
            quiet();
            about(ItemEntity.class).forEach(Entity::discard);
            p.setHealth(20.0F);
            boolean clean = true;
            for (BlockPos q : BlockPos.iterate(at(56, 0, 152), at(74, 5, 170))) {
                clean &= !rooms().getBlockState(q).isOf(Fort.CLOTH) && !rooms().getBlockState(q).isOf(Fort.HUB);
            }
            check("bed: nothing of it is left hanging", clean);
            // thrown over again, and taken down by hand
            put(60.0, 0.0, 156.0);
            hold(new ItemStack(BedItems.BLANKET));
            click(at(62, 1, 158), Direction.EAST);
            Fort.FortEntity f = Fort.over(rooms(), vec(64.8, 0.0, 160.8));
            hold(ItemStack.EMPTY);
            BlockPos cloth = null;
            for (BlockPos q : BlockPos.iterate(at(56, 0, 152), at(74, 5, 170))) {
                if (rooms().getBlockState(q).isOf(Fort.CLOTH)) {
                    cloth = q.toImmutable();
                }
            }
            p.setSneaking(true);
            if (cloth != null) {
                click(cloth, Direction.UP);
            }
            p.setSneaking(false);
            check("bed: crouching one takes the blanket down into one's hand", f != null && cloth != null && f.isRemoved() && count(BedItems.BLANKET) == 1);
            // a post taken away
            click(at(62, 1, 158), Direction.EAST);
            hold(ItemStack.EMPTY);
            Fort.FortEntity g = Fort.over(rooms(), vec(64.8, 0.0, 160.8));
            rooms().breakBlock(at(62, 0, 158), true, p);
            check("bed: with a post gone the blanket comes down", g != null && g.isRemoved() && !state(62, 2, 158).isOf(Fort.PEG));
            for (BlockPos q : BlockPos.iterate(at(56, 0, 152), at(74, 5, 170))) {
                if (rooms().getBlockState(q).isOf(Fort.PEG)) {
                    rooms().removeBlock(q, false);
                }
            }
            about(ItemEntity.class).forEach(Entity::discard);
            p.getInventory().clear();
            rooms().removeBlock(at(66, 0, 162), false);
            // ---- furniture
            hold(new ItemStack(BedItems.SPOOL_TABLE));
            click(at(70, -1, 160), Direction.UP);
            hold(new ItemStack(BedItems.COIN, 5));
            click(at(70, 0, 160), Direction.UP);
            check("bed: on a table of a spool one lays one thing, to look at", rooms().getBlockEntity(at(70, 0, 160)) instanceof BedThings.HolderEntity h && h.stack.isOf(BedItems.COIN) && h.stack.getCount() == 1 && held().getCount() == 4);
            hold(new ItemStack(BedItems.PENCIL_CASE));
            click(at(72, -1, 160), Direction.UP);
            put(72.5, 0.0, 158.0);
            hold(ItemStack.EMPTY);
            click(at(72, 0, 160), Direction.UP);
            boolean opens = p.currentScreenHandler instanceof GenericContainerScreenHandler c && c.getInventory().size() == 27;
            if (p.currentScreenHandler instanceof GenericContainerScreenHandler c) {
                c.getInventory().setStack(3, new ItemStack(BedItems.COG, 9));
            }
            p.closeHandledScreen();
            check("bed: a pencil case is a chest of twenty-seven", opens && rooms().getBlockEntity(at(72, 0, 160)) instanceof BedThings.PencilCaseEntity);
            rooms().breakBlock(at(72, 0, 160), true, p);
            check("bed: broken, it lets out what was in it", about(ItemEntity.class).stream().anyMatch(i -> i.getStack().isOf(BedItems.COG) && i.getStack().getCount() == 9)
                && about(ItemEntity.class).stream().anyMatch(i -> i.getStack().isOf(BedItems.PENCIL_CASE)));
            about(ItemEntity.class).forEach(Entity::discard);
            // ---- a string of lamps
            hold(new ItemStack(BedItems.GARLAND));
            put(4.0, 0.0, 143.5);
            click(at(0, 3, 143), Direction.EAST);
            check("bed: a string of lamps hangs on the wall", state(1, 3, 143).isOf(BedThings.GARLAND));
        });
        after(10, () -> {
            check("bed: and what stands in its light is a thing", run().lit(vec(2.5, 1.5, 143.5)));
            check("bed: hung by the bed it is a light by the bed", run().child.lamped());
            rooms().removeBlock(at(1, 3, 143), false);
            // ---- scattered bricks and dominoes, out on the floor by the door
            hold(new ItemStack(BedItems.CALTROPS, 4));
            put(134.0, 0.0, 226.0);
            for (int x = 130; x <= 132; x++) {
                click(at(x, -1, 229), Direction.UP);
            }
            check("bed: bricks can be scattered on the floor", state(130, 0, 229).isOf(BedThings.CALTROPS) && held().getCount() == 1);
            dust = DevBed2.dust(131.5, 0.0, 229.5, 2);
            health = dust.getHealth();
            put(100.0, 0.0, 20.0);
        });
        after(60, () -> {
            check("bed: whoever walks over them in the dark hurts their feet", !dust.isAlive() || dust.getHealth() < health);
            quiet();
            for (int x = 130; x <= 132; x++) {
                rooms().removeBlock(at(x, 0, 229), false);
            }
            // a row of six that turns a corner, with something at the end of it
            Direction[] face = {Direction.EAST, Direction.EAST, Direction.EAST, Direction.SOUTH, Direction.SOUTH, Direction.SOUTH};
            int[][] at = {{124, 226}, {125, 226}, {126, 226}, {127, 227}, {127, 228}, {127, 229}};
            put(122.5, 0.0, 226.5);
            for (int i = 0; i < 6; i++) {
                hold(new ItemStack(BedItems.DOMINO));
                turn(p, face[i].asRotation(), 0.0F);
                click(at(at[i][0], -1, at[i][1]), Direction.UP);
            }
            boolean stand = true;
            for (int[] a : at) {
                stand &= state(a[0], 0, a[1]).isOf(BedThings.DOMINO) && !fallen(at(a[0], 0, a[1]));
            }
            check("bed: dominoes stand in a row", stand);
            dust = DevBed2.dust(127.5, 0.0, 230.6, 3);
            dust.setAiDisabled(true);
            health = dust.getHealth();
            hold(ItemStack.EMPTY);
            turn(p, Direction.EAST.asRotation(), 0.0F);
            click(at(124, 0, 226), Direction.WEST);
        });
        after(30, () -> {
            boolean all = true;
            for (int[] a : new int[][]{{124, 226}, {125, 226}, {126, 226}, {127, 227}, {127, 228}, {127, 229}}) {
                all &= fallen(at(a[0], 0, a[1]));
            }
            check("bed: the first pushed over they all go, round the corner too", all);
            check("bed: and the last falls on what stands there", dust.getHealth() <= health - BedThings.DOMINO_HURTS + 0.1F);
            click(at(124, 0, 226), Direction.UP);
            check("bed: a fallen one is set up again by hand", !fallen(at(124, 0, 226)));
            quiet();
            for (int[] a : new int[][]{{124, 226}, {125, 226}, {126, 226}, {127, 227}, {127, 228}, {127, 229}}) {
                rooms().removeBlock(at(a[0], 0, a[1]), false);
            }
            about(ItemEntity.class).forEach(Entity::discard);
            // ---- a wall: something shut in on all sides takes it apart
            Block brick = Bricks.BLOCKS[0][DyeColor.RED.getId()];
            for (int x = 122; x <= 128; x++) {
                for (int z = 224; z <= 230; z++) {
                    if (x == 122 || x == 128 || z == 224 || z == 230) {
                        for (int y = 0; y < 3; y++) {
                            rooms().setBlockState(at(x, y, z), brick.getDefaultState());
                        }
                    }
                }
            }
            stood = 0;
            dust = DevBed2.dust(125.5, 0.0, 227.5, 1);
        });
        after(130, () -> {
            for (BlockPos q : BlockPos.iterate(at(122, 0, 224), at(128, 2, 230))) {
                stood += Bricks.BLOCKS[0][DyeColor.RED.getId()] == rooms().getBlockState(q).getBlock() ? 1 : 0;
            }
            check("bed: a wall of bricks holds up what comes to it", stood == 72 && Math.abs(Rooms.local(dust.getPos()).x - 125.5) < 3.0);
        });
        after(500, () -> {
            int now = 0;
            for (BlockPos q : BlockPos.iterate(at(122, 0, 224), at(128, 2, 230))) {
                now += Bricks.BLOCKS[0][DyeColor.RED.getId()] == rooms().getBlockState(q).getBlock() ? 1 : 0;
            }
            Vec3d l = Rooms.local(dust.getPos());
            note("of the wall " + stood + " bricks stood, now " + now + "; the dust is at " + l);
            check("bed: but where there is no way round it is taken apart piece by piece", now < stood && now >= stood - 12);
            quiet();
            for (BlockPos q : BlockPos.iterate(at(122, 0, 224), at(128, 2, 230))) {
                if (Bricks.BLOCKS[0][DyeColor.RED.getId()] == rooms().getBlockState(q).getBlock()) {
                    rooms().setBlockState(q, Blocks.AIR.getDefaultState(), 2);
                }
            }
            about(ItemEntity.class).forEach(Entity::discard);
            // ---- the bucket
            BlockPos bucket = at(Room.BUCKET[0], Room.BUCKET[1], Room.BUCKET[2]);
            put(Room.BUCKET[0] + 2.5, 0.0, Room.BUCKET[2] + 2.5);
            p.getInventory().clear();
            for (int i = 0; i < BedThings.HANDFULS + 3; i++) {
                click(bucket, Direction.UP);
            }
            int got = 0, kinds = 0;
            for (int i = 0; i < p.getInventory().size(); i++) {
                ItemStack s = p.getInventory().getStack(i);
                if (Bricks.all().contains(s.getItem())) {
                    got += s.getCount();
                    kinds++;
                }
            }
            check("bed: from the bucket one takes bricks by the handful, twelve times a night and no more", got >= BedThings.HANDFULS * 12 && got <= BedThings.HANDFULS * 20 && kinds >= 4);
            // ---- a brick goes on with a click and comes off at a touch
            boolean on = true, off = true, dropped = true;
            for (Bricks.Form form : Bricks.Form.values()) {
                Block b = Bricks.BLOCKS[form.ordinal()][DyeColor.BLUE.getId()];
                hold(new ItemStack(Bricks.ITEMS[form.ordinal()][DyeColor.BLUE.getId()]));
                put(66.0, 0.0, 156.0);
                click(at(66, -1, 160), Direction.UP);
                BlockState s = state(66, 0, 160);
                on &= s.isOf(b);
                off &= s.isOf(b) && s.calcBlockBreakingDelta(p, rooms(), at(66, 0, 160)) >= 1.0F;
                about(ItemEntity.class).forEach(Entity::discard);
                p.getInventory().setStack(0, ItemStack.EMPTY);
                p.interactionManager.tryBreakBlock(at(66, 0, 160));
                dropped &= about(ItemEntity.class).stream().anyMatch(i -> Block.getBlockFromItem(i.getStack().getItem()) == b);
            }
            check("bed: every form of brick is set, comes off at one touch with any hand, and is there again to be set", on && off && dropped);
            about(ItemEntity.class).forEach(Entity::discard);
            // studs: hidden where another brick stands on them
            Block cube = Bricks.BLOCKS[0][DyeColor.LIME.getId()];
            rooms().setBlockState(at(66, 0, 160), cube.getDefaultState());
            rooms().setBlockState(at(66, 1, 160), cube.getDefaultState());
            check("bed: the studs under another brick are not seen", !state(66, 0, 160).get(Bricks.STUDS) && state(66, 1, 160).get(Bricks.STUDS));
            rooms().setBlockState(at(66, 1, 160), Blocks.AIR.getDefaultState());
            check("bed: and are when it is taken off", state(66, 0, 160).get(Bricks.STUDS));
            rooms().setBlockState(at(66, 0, 160), Blocks.AIR.getDefaultState());
            int sorts = 0;
            for (Item i : Bricks.all()) {
                sorts += server.getRecipeManager().values().stream().anyMatch(r -> r.getOutput(server.getRegistryManager()).isOf(i)) ? 1 : 0;
            }
            check("bed: awake each of the ninety-six bricks can be made", Bricks.all().size() == 96 && sorts == 96 && Bricks.all().stream().allMatch(Item::isFireproof));
            // everything one can build with has a recipe, and what it wants is to be had
            List<String> none = new ArrayList<>();
            for (Item i : new Item[]{BedItems.PEG, BedItems.BLANKET, BedItems.MATCHBOX_BED, BedItems.SPOOL_TABLE, BedItems.PENCIL_CASE, BedItems.GARLAND, BedItems.BOOK_PILE, BedItems.CALTROPS, BedItems.PLANE}) {
                if (server.getRecipeManager().values().stream().noneMatch(r -> r.getOutput(server.getRegistryManager()).isOf(i))) {
                    none.add(Registries.ITEM.getId(i).getPath());
                }
            }
            check("bed: what one furnishes and guards the room with is made by hand " + none, none.isEmpty());
            up();
        });
        // ---- the fort for the way, awake
        after(10, () -> {
            ServerWorld ow = DevBedDoor.overworld();
            p.getInventory().clear();
            DevBedDoor.night();
            BlockPos g = new BlockPos(14, DevBedDoor.ground(), 14);
            for (BlockPos q : BlockPos.iterate(g.add(-10, 0, -10), g.add(10, 5, 10))) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState(), 2);
            }
            stand(p, ow, g.getX() + 0.5, g.getY(), g.getZ() - 3.5, 0.0F, 40.0F);
            hold(new ItemStack(BedItems.TRAVEL_FORT));
            click(g.down(), Direction.UP);
            check("bed: awake the travelling fort unfolds from the hand, posts and all", ow.getBlockState(g).isOf(Fort.TRAVEL) && held().isEmpty());
            stand(p, ow, g.getX() + 0.5, g.getY() + 0.2, g.getZ() + 0.5, 0.0F, 0.0F);
            zombie = EntityType.ZOMBIE.create(ow);
            zombie.refreshPositionAndAngles(g.getX() + 0.5, g.getY(), g.getZ() - 6.5, 0.0F, 0.0F);
            zombie.setPersistent();
            ow.spawnEntity(zombie);
            zombie.setTarget(p);
        });
        after(25, () -> {
            check("bed: whoever is under it is lost to whatever was after them", zombie.getTarget() == null && Fort.hides(p));
            zombie.discard();
            p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            click(new BlockPos(14, DevBedDoor.ground(), 14), Direction.UP);
            check("bed: and one can fall asleep in it, with no bed", SleepManager.isAsleep(p));
            up();
        });
        after(5, () -> {
            ServerWorld ow = DevBedDoor.overworld();
            BlockPos g = new BlockPos(14, DevBedDoor.ground(), 14);
            p.setSneaking(true);
            click(g, Direction.UP);
            p.setSneaking(false);
            check("bed: folded up it is in the hand again", ow.getBlockState(g).isAir() && count(BedItems.TRAVEL_FORT) == 1);
        });
    }
}
