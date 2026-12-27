package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.block.Bricks;
import com.windykindy49.dreamrift.bed.block.Fort;
import com.windykindy49.dreamrift.bed.draw.DrawingItem;
import com.windykindy49.dreamrift.bed.draw.FriendEntity;
import com.windykindy49.dreamrift.bed.draw.Leaf;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Toys;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** Things set up for the camera in the room: a fort, a building of bricks, drawings, all the finds in a row. Never shipped. */
final class DevBedScenes {
    private DevBedScenes() {
    }

    /** A child's drawing of somebody: outlined, a face, a striped shirt. {@code c}: the wax it is mostly of. */
    static byte[] somebody(int c) {
        String[] rows = {
            "......kkkkkk......", ".....kwwwwwwk.....", "....kwwwwwwwwk....", "....kwkwwwwkwk....", "....kwwwwwwwwk....", "....kwkwwwwkwk....", "....kwwkkkkwwk....", ".....kwwwwwwk.....", "......kkkkkk......",
            "....kkccccccckk...", "...kcckccccckcck..", "..kcc.kccccck.cck.", "..kwk.kpppppk.kwk.", "...k..kccccck..k..", "......kpppppk.....", "......kccccck.....", "......kbbbbbk.....", "......kbk.kbk.....", "......kbk.kbk.....",
            "......kbk.kbk.....", ".....kkkk.kkkk....", ".....kkkk.kkkk...."};
        byte[] out = Leaf.blank();
        int top = Leaf.SIDE - rows.length - 1;
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                char k = rows[y].charAt(x);
                out[(y + top) * Leaf.SIDE + x + 7] = (byte)(k == '.' ? 0 : k == 'k' ? 6 : k == 'w' ? 0 : k == 'c' ? c : k == 'p' ? 1 : 3);
            }
        }
        return out;
    }

    /** A picture for a wall: a house, a sun, two people and a dog. */
    static byte[] landscape() {
        byte[] b = Leaf.blank();
        for (int x = 0; x < 32; x++) {
            for (int y = 26; y < 32; y++) {
                b[y * 32 + x] = (byte)((x * 7 + y * 3) % 5 == 0 ? 0 : 4);
            }
        }
        for (int x = 5; x <= 16; x++) {
            for (int y = 14; y <= 26; y++) {
                b[y * 32 + x] = (byte)(x == 5 || x == 16 || y == 14 || y == 26 ? 2 : x >= 8 && x <= 10 && y >= 17 && y <= 19 ? 3 : x >= 12 && x <= 14 && y >= 20 ? 6 : 0);
            }
        }
        for (int k = 0; k < 8; k++) {
            for (int x = 3 + k; x <= 18 - k; x++) {
                b[(13 - k) * 32 + x] = 5;
            }
        }
        for (int y = 2; y < 9; y++) {
            for (int x = 23; x < 30; x++) {
                if ((x - 26) * (x - 26) + (y - 5) * (y - 5) < 8) {
                    b[y * 32 + x] = 1;
                }
            }
        }
        for (int[] p : new int[][]{{21, 7}, {31, 20}, {26, 10}, {22, 1}, {30, 1}}) {
            b[Math.min(31, p[1]) * 32 + Math.min(31, p[0])] = 1;
        }
        for (int i = 0; i < 2; i++) {
            int x = 20 + i * 5, c = i == 0 ? 7 : 5;
            b[17 * 32 + x] = b[17 * 32 + x + 1] = b[18 * 32 + x] = b[18 * 32 + x + 1] = 6;
            for (int y = 19; y < 25; y++) {
                b[y * 32 + x] = b[y * 32 + x + 1] = (byte)c;
            }
            b[20 * 32 + x - 1] = b[20 * 32 + x + 2] = (byte)c;
            b[25 * 32 + x - 1] = b[25 * 32 + x + 2] = 6;
        }
        return b;
    }

    static int run(String name, String[] w, ServerPlayerEntity viewer, List<Entity> made) {
        ServerWorld world = viewer.getServerWorld();
        int plot = Rooms.plotAt(viewer.getX());
        BlockPos o = w.length <= 4 || name.equals("said") ? viewer.getBlockPos() : Rooms.is(world) ? Rooms.pos(plot, Integer.parseInt(w[2]), Integer.parseInt(w[3]), Integer.parseInt(w[4]))
            : new BlockPos(Integer.parseInt(w[2]), Integer.parseInt(w[3]), Integer.parseInt(w[4]));
        switch (name) {
            case "fort" -> {
                // four pegs and a blanket, a string of lamps within
                Block peg = Fort.PEG;
                for (int[] p : new int[][]{{0, 0}, {5, 0}, {0, 4}, {5, 4}, {2, 6}}) {
                    BlockPos at = o.add(p[0], 0, p[1]);
                    place(viewer, world, at, new ItemStack(BedItems.PEG));
                }
                Dreamrift.LOG.info("GALLERY fort: " + Fort.cover(world, o, w.length > 5 ? Direction.byName(w[5]) : Direction.NORTH));
                world.setBlockState(o.add(2, 0, 2), BedThings.SPOOL_TABLE.getDefaultState());
                world.setBlockState(o.add(4, 1, 2), BedThings.GARLAND.getDefaultState());
            }
            case "tent" -> Fort.pitch(world, o, w.length > 5 ? Direction.byName(w[5]) : Direction.NORTH);
            case "bricks" -> {
                // every form in every colour, and a small house
                for (DyeColor c : DyeColor.values()) {
                    for (int f = 0; f < 6; f++) {
                        BlockState s = Bricks.BLOCKS[f][c.getId()].getDefaultState();
                        world.setBlockState(o.add(c.getId() * 2, 0, f * 2), s);
                    }
                }
            }
            case "awake" -> {
                // a room in the waking world, of the game's own blocks, for what one carries home to stand in
                for (int x = -9; x <= 9; x++) {
                    for (int z = -7; z <= 7; z++) {
                        world.setBlockState(o.add(x, -1, z), net.minecraft.block.Blocks.SPRUCE_PLANKS.getDefaultState());
                        for (int y = 0; y < 7; y++) {
                            boolean rim = Math.abs(x) == 9 || z == 7;
                            world.setBlockState(o.add(x, y, z), rim ? (y == 0 ? net.minecraft.block.Blocks.STRIPPED_OAK_LOG : net.minecraft.block.Blocks.WHITE_TERRACOTTA).getDefaultState() : net.minecraft.block.Blocks.AIR.getDefaultState());
                        }
                    }
                }
                Direction d = Direction.SOUTH;
                world.setBlockState(o.add(-6, 0, 4), net.minecraft.block.Blocks.LIGHT_BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, d).with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.FOOT));
                world.setBlockState(o.add(-6, 0, 5), net.minecraft.block.Blocks.LIGHT_BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, d).with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.HEAD));
                world.setBlockState(o.add(-4, 0, 6), net.minecraft.block.Blocks.LANTERN.getDefaultState());
                world.setBlockState(o.add(7, 0, 6), net.minecraft.block.Blocks.LANTERN.getDefaultState());
                com.windykindy49.dreamrift.bed.entity.BundleEntity parcel = new com.windykindy49.dreamrift.bed.entity.BundleEntity(BedEntities.BUNDLE, world);
                parcel.of(java.util.List.of(new ItemStack(BedItems.COG, 3)), viewer.getUuid(), true);
                parcel.refreshPositionAndAngles(o.getX() - 5.0, o.getY(), o.getZ() + 4.7, 100.0F, 0.0F);
                world.spawnEntity(parcel);
                made.add(parcel);
            }
            // awake: what one brings home from other children and out of the books. gifts5 0 sets it up, gifts5 1..5 looks at a part of it
            case "gifts5" -> com.windykindy49.dreamrift.bed.other.DevShots5.gifts(world, viewer, made, Integer.parseInt(w[2]));
            // awake, by night: a room of boards with a bed in it, and the night light on a barrel; the viewer in the corner by the door
            // the house of cubes that stands on the carpet if nothing is about the bed of the sleeper
            case "toyhouse" -> com.windykindy49.dreamrift.bed.DevBedTest.toyHouse(DevBedShots.night(), viewer.getUuid());
            // the doors one draws for a friend, and that which leads a guest home
            case "chalk" -> {
                for (int i = 0; i < 2; i++) {
                    com.windykindy49.dreamrift.bed.entity.WayEntity way = new com.windykindy49.dreamrift.bed.entity.WayEntity(BedEntities.WAY, world);
                    Vec3d at = DevBedShots.night().at(com.windykindy49.dreamrift.bed.room.Wardrobe.X1 + 0.94, com.windykindy49.dreamrift.bed.room.Wardrobe.FLOOR, com.windykindy49.dreamrift.bed.room.Wardrobe.DOORS[1 + i * 3]);
                    way.refreshPositionAndAngles(at.x, at.y, at.z, 90.0F, 0.0F);
                    way.friend(plot, viewer.getUuid(), viewer.getGameProfile().getName(), i == 1);
                    world.spawnEntity(way);
                    made.add(way);
                }
            }
            case "lamproom" -> {
                for (int x = -5; x <= 5; x++) {
                    for (int z = -5; z <= 5; z++) {
                        for (int y = -1; y <= 5; y++) {
                            boolean rim = Math.abs(x) == 5 || Math.abs(z) == 5 || y == -1 || y == 5;
                            net.minecraft.block.BlockState b = !rim ? net.minecraft.block.Blocks.AIR.getDefaultState() : y == -1 ? net.minecraft.block.Blocks.SPRUCE_PLANKS.getDefaultState()
                                : y == 5 ? net.minecraft.block.Blocks.DARK_OAK_PLANKS.getDefaultState() : (Math.abs(x) == 5 && Math.abs(z) == 5) ? net.minecraft.block.Blocks.STRIPPED_DARK_OAK_LOG.getDefaultState()
                                : z == 5 && Math.abs(x) <= 1 && (y == 2 || y == 3) ? net.minecraft.block.Blocks.GLASS.getDefaultState() : net.minecraft.block.Blocks.WHITE_TERRACOTTA.getDefaultState();
                            world.setBlockState(o.add(x, y, z), b);
                        }
                    }
                }
                Direction d = Direction.SOUTH;
                world.setBlockState(o.add(-3, 0, 3), net.minecraft.block.Blocks.BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, d).with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.FOOT));
                world.setBlockState(o.add(-3, 0, 4), net.minecraft.block.Blocks.BLUE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, d).with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.HEAD));
                world.setBlockState(o.add(0, 0, 3), net.minecraft.block.Blocks.BARREL.getDefaultState());
                world.setBlockState(o.add(0, 1, 3), com.windykindy49.dreamrift.bed.block.StarLamp.LAMP.getDefaultState());
                for (int x = -1; x <= 2; x++) {
                    for (int z = -2; z <= 1; z++) {
                        world.setBlockState(o.add(x, 0, z), net.minecraft.block.Blocks.LIGHT_BLUE_CARPET.getDefaultState());
                    }
                }
                viewer.changeGameMode(net.minecraft.world.GameMode.SPECTATOR);
                viewer.setNoGravity(true);
                viewer.teleport(world, o.getX() + 4.2, o.getY() + 0.9, o.getZ() - 3.6, 38.0F, 2.0F);
            }
            // he who goes with one, on the grass by night; and the same, when too many are after one
            case "bogle", "boglegrows" -> {
                made.forEach(Entity::discard);
                made.clear();
                boolean large = name.equals("boglegrows");
                BlockPos on = world.getTopPosition(net.minecraft.world.Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, o.add(large ? 0 : 40, 0, 0));
                // (a clearing, wherever it may be)
                for (BlockPos q : BlockPos.iterate(on.add(-14, -1, -14), on.add(14, 18, 12))) {
                    world.setBlockState(q, q.getY() < on.getY() ? net.minecraft.block.Blocks.GRASS_BLOCK.getDefaultState() : net.minecraft.block.Blocks.AIR.getDefaultState(), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
                }
                viewer.changeGameMode(net.minecraft.world.GameMode.SPECTATOR);
                viewer.setNoGravity(true);
                viewer.teleport(world, on.getX() + 0.5, on.getY() + (large ? 1.2 : 0.2), on.getZ() - (large ? 9.0 : 2.6), 0.0F, large ? -10.0F : 14.0F);
                com.windykindy49.dreamrift.entity.CompanionEntity c = com.windykindy49.dreamrift.registry.ModEntities.COMPANION.create(world);
                c.setKind(com.windykindy49.dreamrift.entity.CompanionEntity.BOGEY);
                c.setOwner(java.util.UUID.nameUUIDFromBytes(new byte[]{1, 2, 3}));
                c.refreshPositionAndAngles(on.getX() + 0.5, on.getY(), on.getZ() + (large ? 3.0 : 0.5), 180.0F, 0.0F);
                c.setLarge(large ? 8.0F : 0.0F);
                world.spawnEntity(c);
                made.add(c);
                if (large) {
                    for (int i = 0; i < 4; i++) {
                        net.minecraft.entity.mob.ZombieEntity z = new net.minecraft.entity.mob.ZombieEntity(world);
                        z.refreshPositionAndAngles(on.getX() - 4.0 + i * 2.8, on.getY(), on.getZ() - 4.0, 180.0F, 0.0F);
                        z.bodyYaw = z.headYaw = 180.0F;
                        z.setAiDisabled(true);
                        world.spawnEntity(z);
                        made.add(z);
                    }
                }
            }
            case "house" -> {
                int[] wall = {14, 0};
                for (int y = 0; y < 4; y++) {
                    for (int x = 0; x < 7; x++) {
                        for (int z = 0; z < 6; z++) {
                            boolean rim = x == 0 || z == 0 || x == 6 || z == 5;
                            if (!rim || z == 0 && x == 3 && y < 2) {
                                continue;
                            }
                            boolean pane = y == 1 && (x == 1 && z == 0 || x == 5 && z == 0 || (x == 0 || x == 6) && (z == 2 || z == 3));
                            Block b = pane ? Bricks.BLOCKS[5][3] : Bricks.BLOCKS[0][(x + z + y) % 2 == 0 ? wall[0] : 4];
                            world.setBlockState(o.add(x, y, z), b.getDefaultState());
                        }
                    }
                }
                for (int k = 0; k < 3; k++) {
                    for (int x = -1; x < 8; x++) {
                        world.setBlockState(o.add(x, 4 + k, k), Bricks.BLOCKS[2][11].getDefaultState().with(com.windykindy49.dreamrift.bed.block.Mats.FACING, Direction.NORTH));
                        world.setBlockState(o.add(x, 4 + k, 5 - k), Bricks.BLOCKS[2][11].getDefaultState().with(com.windykindy49.dreamrift.bed.block.Mats.FACING, Direction.SOUTH));
                    }
                }
                world.setBlockState(o.add(8, 0, 0), Bricks.BLOCKS[4][0].getDefaultState());
                world.setBlockState(o.add(8, 1, 0), Bricks.BLOCKS[4][0].getDefaultState());
                world.setBlockState(o.add(8, 2, 0), Bricks.BLOCKS[1][1].getDefaultState());
                for (int x = 0; x < 9; x++) {
                    for (int z = -3; z < 0; z++) {
                        world.setBlockState(o.add(x, 0, z), Bricks.BLOCKS[1][5].getDefaultState());
                    }
                }
            }
            case "furniture" -> {
                Block[] all = {BedThings.MATCHBOX_BED, BedThings.SPOOL_TABLE, BedThings.PENCIL_CASE, BedThings.BOOK_PILE, BedThings.CALTROPS, BedThings.DOMINO, BedThings.GARLAND};
                for (int i = 0; i < all.length; i++) {
                    world.setBlockState(o.add(i * 2 + (i > 0 ? 1 : 0), 0, 0), all[i].getDefaultState());
                }
                for (int i = 0; i < 9; i++) {
                    world.setBlockState(o.add(i, 0, 3), BedThings.DOMINO.getDefaultState().with(com.windykindy49.dreamrift.bed.block.Mats.FACING, Direction.EAST).with(com.windykindy49.dreamrift.bed.block.Mats.PIPS, i % 7));
                }
                if (world.getBlockEntity(o.add(3, 0, 0)) instanceof BedThings.HolderEntity h) {
                    h.stack = new ItemStack(BedItems.COG);
                    h.markDirty();
                    world.getChunkManager().markForUpdate(h.getPos());
                }
            }
            case "finds" -> {
                int i = 0;
                for (Item it : BedItems.ALL) {
                    String id = Registries.ITEM.getId(it).getPath();
                    if (id.contains("crayon") || id.contains("badge") || id.contains("matchbox_bed") || id.contains("travel")) {
                        continue;
                    }
                    FoundEntity f = new FoundEntity(BedEntities.FOUND, world);
                    f.lie(Toys.fresh(it), false, 0);
                    f.refreshPositionAndAngles(o.getX() + 0.5 + i % 8 * 3.0, o.getY(), o.getZ() + 0.5 + i / 8 * 3.4, i * 23.0F, 0.0F);
                    world.spawnEntity(f);
                    made.add(f);
                    i++;
                }
            }
            case "draw" -> {
                // a wall and a floor drawn on in every wax
                String[] wax = {"yellow", "blue", "green", "red", "pink"};
                Direction d = w.length > 5 ? Direction.byName(w[5]) : Direction.UP;
                Block b = Registries.BLOCK.get(new Identifier(Dreamrift.ID, "bed_scribble"));
                for (int i = 0; i < wax.length; i++) {
                    String at = wax[i];
                    for (int k = 0; k < 4; k++) {
                        BlockPos p = d == Direction.UP ? o.add(i * 2 + (at.equals("red") ? k : k % 2) - (at.equals("red") ? 1 : 0), 0, at.equals("red") ? 5 : k / 2) : o.add(d.getAxis() == Direction.Axis.X ? 0 : i * 2 + k % 2, k / 2, d.getAxis() == Direction.Axis.X ? i * 2 + k % 2 : 0);
                        world.getServer().getCommandManager().executeWithPrefix(world.getServer().getCommandSource().withWorld(world).withSilent(),
                            "setblock " + p.getX() + " " + p.getY() + " " + p.getZ() + " dreamrift:bed_scribble[facing=" + d.getName() + ",wax=" + at + "]");
                    }
                }
                Dreamrift.LOG.info("GALLERY drew with " + b);
            }
            case "friend" -> {
                ItemStack leaf = DrawingItem.of(somebody(Integer.parseInt(w[5])), "Коля");
                viewer.setStackInHand(Hand.MAIN_HAND, leaf);
                viewer.changeGameMode(net.minecraft.world.GameMode.CREATIVE);
                ((ServerWorld)viewer.getWorld()).getEntitiesByType(BedEntities.FRIEND, e -> true).forEach(Entity::discard);
                net.minecraft.util.ActionResult r = leaf.useOnBlock(new net.minecraft.item.ItemUsageContext(viewer, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofBottomCenter(o), Direction.UP, o.down(), false)));
                for (FriendEntity f : ((ServerWorld)viewer.getWorld()).getEntitiesByType(BedEntities.FRIEND, e -> true)) {
                    f.setAiDisabled(true);
                    f.setYaw(w.length > 6 ? Float.parseFloat(w[6]) : 0.0F);
                    f.bodyYaw = f.headYaw = f.getYaw();
                    made.add(f);
                }
                Dreamrift.LOG.info("GALLERY friend " + r);
                return 60;
            }
            case "picture" -> {
                ItemStack leaf = DrawingItem.of(landscape(), "Коля");
                Direction d = Direction.byName(w[5]);
                viewer.changeGameMode(net.minecraft.world.GameMode.CREATIVE);
                viewer.setStackInHand(Hand.MAIN_HAND, leaf);
                Dreamrift.LOG.info("GALLERY picture " + leaf.useOnBlock(new net.minecraft.item.ItemUsageContext(viewer, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(o), d, o, false))));
            }
            case "said" -> {
                // what the chapter says to one, brought about by the thing itself: said <what>
                viewer.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
                viewer.setNoGravity(true);
                com.windykindy49.dreamrift.bed.night.NightRun run = Rooms.run(viewer);
                String what = w[2];
                BlockPos here = viewer.getBlockPos();
                viewer.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                switch (what) {
                    case "captain" -> world.getEntitiesByClass(com.windykindy49.dreamrift.bed.entity.CaptainEntity.class, new net.minecraft.util.math.Box(here).expand(300.0), e -> true).stream().findFirst()
                        .ifPresentOrElse(c -> c.interact(viewer, Hand.MAIN_HAND), () -> Dreamrift.LOG.warn("GALLERY no captain here"));
                    case "train" -> world.getEntitiesByClass(com.windykindy49.dreamrift.bed.entity.TrainEntity.class, new net.minecraft.util.math.Box(here).expand(300.0), e -> e.car() == 0).stream().findFirst()
                        .ifPresentOrElse(c -> c.interact(viewer, Hand.MAIN_HAND), () -> Dreamrift.LOG.warn("GALLERY no train here"));
                    case "bucket" -> {
                        run.record().putInt("bucket_night", run.count());
                        run.record().putInt("bucket", com.windykindy49.dreamrift.bed.block.BedThings.HANDFULS);
                        Registries.BLOCK.get(new Identifier(Dreamrift.ID, "bed_bucket")).getDefaultState().onUse(world, viewer, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(here), Direction.UP, here, false));
                    }
                    case "rest" -> run.rest(viewer, here);
                    case "box" -> {
                        com.windykindy49.dreamrift.core.Dreamer d = com.windykindy49.dreamrift.core.DreamerState.of(viewer);
                        d.memory.putLong("bed_sent_sleep", d.sleepStart);
                        d.memory.putInt("bed_sent", com.windykindy49.dreamrift.bed.Gifts.A_NIGHT);
                        com.windykindy49.dreamrift.bed.Gifts.mayLay(viewer, new ItemStack(BedItems.BUTTON));
                    }
                    case "soldier" -> {
                        List<com.windykindy49.dreamrift.bed.entity.SoldierEntity> mine = world.getEntitiesByClass(com.windykindy49.dreamrift.bed.entity.SoldierEntity.class, new net.minecraft.util.math.Box(here).expand(12.0),
                            e -> viewer.getUuid().equals(e.ownerId()));
                        com.windykindy49.dreamrift.bed.entity.SoldierEntity s = mine.isEmpty() ? new com.windykindy49.dreamrift.bed.entity.SoldierEntity(BedEntities.SOLDIER, world) : mine.get(0);
                        if (mine.isEmpty()) {
                            Vec3d at = viewer.getPos().add(viewer.getRotationVec(1.0F).multiply(3.0, 0.0, 3.0));
                            s.of(viewer);
                            s.refreshPositionAndAngles(at.x, viewer.getY(), at.z, viewer.getYaw() + 180.0F, 0.0F);
                            world.spawnEntity(s);
                            made.add(s);
                        }
                        s.interact(viewer, Hand.MAIN_HAND);
                    }
                    case "bundle", "parcel" -> {
                        com.windykindy49.dreamrift.bed.entity.BundleEntity b = new com.windykindy49.dreamrift.bed.entity.BundleEntity(BedEntities.BUNDLE, world);
                        java.util.UUID other = java.util.UUID.nameUUIDFromBytes("somebody".getBytes());
                        world.getServer().getUserCache().add(new com.mojang.authlib.GameProfile(other, "Mira"));
                        b.of(List.of(new ItemStack(BedItems.BUTTON)), other, what.equals("parcel"));
                        b.refreshPositionAndAngles(viewer.getX(), viewer.getY(), viewer.getZ(), 0.0F, 0.0F);
                        b.interact(viewer, Hand.MAIN_HAND);
                    }
                    case "blanket" -> {
                        // a blanket for pegs that have one already: the nearest one that stands here
                        for (BlockPos q : BlockPos.iterateOutwards(here, 8, 3, 8)) {
                            if (world.getBlockState(q).isOf(Fort.PEG)) {
                                ItemStack b = new ItemStack(BedItems.BLANKET);
                                viewer.setStackInHand(Hand.MAIN_HAND, b);
                                b.useOnBlock(new net.minecraft.item.ItemUsageContext(viewer, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(q), Direction.NORTH, q.toImmutable(), false)));
                                break;
                            }
                        }
                    }
                    case "tent" -> {
                        ItemStack b = new ItemStack(BedItems.TRAVEL_FORT);
                        viewer.setStackInHand(Hand.MAIN_HAND, b);
                        b.useOnBlock(new net.minecraft.item.ItemUsageContext(viewer, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(here), Direction.DOWN, here, false)));
                    }
                    case "friend", "wet" -> {
                        ItemStack leaf = DrawingItem.of(somebody(5), "Коля");
                        if (what.equals("wet")) {
                            leaf.getOrCreateNbt().putLong("washed", run != null ? run.count() : -1L - world.getTimeOfDay() / 24000L);
                        }
                        viewer.setStackInHand(Hand.MAIN_HAND, leaf);
                        leaf.useOnBlock(new net.minecraft.item.ItemUsageContext(viewer, Hand.MAIN_HAND, new BlockHitResult(viewer.getPos().add(viewer.getRotationVec(1.0F).multiply(3.0, 0.0, 3.0)), Direction.UP, here.down(), false)));
                        world.getEntitiesByType(BedEntities.FRIEND, e -> true).forEach(made::add);
                    }
                    // the rest as it stands in the word list: said key <what> [numbers]
                    case "key" -> viewer.sendMessage(net.minecraft.text.Text.translatable(w[3], (Object[])java.util.Arrays.copyOfRange(w, 4, w.length)), true);
                    default -> throw new IllegalArgumentException(what);
                }
                viewer.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
                return 6;
            }
            default -> throw new IllegalArgumentException(name);
        }
        return 20;
    }

    static void place(ServerPlayerEntity by, ServerWorld world, BlockPos at, ItemStack what) {
        ItemPlacementContext ctx = new ItemPlacementContext(world, by, Hand.MAIN_HAND, what, new BlockHitResult(Vec3d.ofBottomCenter(at), Direction.UP, at.down(), false));
        ((net.minecraft.item.BlockItem)what.getItem()).place(ctx);
    }
}
