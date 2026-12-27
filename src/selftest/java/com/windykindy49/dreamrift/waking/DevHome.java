package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.CropBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.ChestType;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.block.enums.SlabType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.decoration.painting.PaintingEntity;
import net.minecraft.entity.decoration.painting.PaintingVariants;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** A home to dream of, for checks and pictures: a house of two rooms with everything in it that a dream can get wrong, a yard, a well, a field, a tree and those who live there. */
public final class DevHome {
    final ServerWorld w;
    /** The north-western corner of the house, at the level of its floor. */
    public final BlockPos o;
    public final BlockPos head, foot, door, inner, chest, sign, well, outside;
    final List<Entity> folk = new ArrayList<>();

    private DevHome(ServerWorld w, BlockPos o) {
        this.w = w;
        this.o = o;
        this.head = o.add(2, 0, 2);
        this.foot = o.add(2, 0, 3);
        this.door = o.add(9, 0, 9);
        this.inner = o.add(6, 0, 4);
        this.chest = o.add(4, 0, 1);
        this.sign = o.add(7, 1, 7);
        this.well = o.add(18, 0, 6);
        this.outside = o.add(9, 0, 12);
    }

    private void set(int x, int y, int z, BlockState st) {
        this.w.setBlockState(this.o.add(x, y, z), st, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
    }

    private void set(int x, int y, int z, Block b) {
        this.set(x, y, z, b.getDefaultState());
    }

    /** Pane, fence: joined to what is beside it, as the game joins them. */
    private void join(int x0, int y0, int z0, int x1, int y1, int z1) {
        for (BlockPos p : BlockPos.iterate(this.o.add(x0, y0, z0), this.o.add(x1, y1, z1))) {
            BlockState st = this.w.getBlockState(p);
            BlockState joined = Block.postProcessState(st, this.w, p);
            if (joined != st) {
                this.w.setBlockState(p, joined, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }

    private <T extends Entity> T put(T e, double x, double y, double z, float yaw) {
        e.refreshPositionAndAngles(this.o.getX() + x, this.o.getY() + y, this.o.getZ() + z, yaw, 0.0F);
        if (e instanceof MobEntity mob) {
            mob.setPersistent();
            mob.setHeadYaw(yaw);
            mob.setBodyYaw(yaw);
        }
        this.w.spawnEntity(e);
        this.folk.add(e);
        return e;
    }

    static DevHome build(ServerWorld w, BlockPos o) {
        DevHome h = new DevHome(w, o);
        // level ground, with grass on it
        for (int z = -14; z <= 24; z++) {
            for (int x = -14; x <= 28; x++) {
                for (int y = 0; y <= 14; y++) {
                    if (!w.getBlockState(o.add(x, y, z)).isAir()) {
                        h.set(x, y, z, Blocks.AIR);
                    }
                }
                h.set(x, -1, z, Blocks.GRASS_BLOCK);
                h.set(x, -2, z, Blocks.DIRT);
                h.set(x, -3, z, Blocks.DIRT);
            }
        }
        for (int z = 0; z <= 9; z++) {
            for (int x = 0; x <= 12; x++) {
                h.set(x, -1, z, Blocks.SPRUCE_PLANKS);
                boolean wall = x == 0 || x == 12 || z == 0 || z == 9, corner = (x == 0 || x == 12) && (z == 0 || z == 9);
                for (int y = 0; y <= 3; y++) {
                    if (corner) {
                        h.set(x, y, z, Blocks.OAK_LOG);
                    } else if (wall) {
                        h.set(x, y, z, y == 0 ? Blocks.COBBLESTONE : Blocks.OAK_PLANKS);
                    } else if (x == 6) {
                        h.set(x, y, z, y == 0 ? Blocks.COBBLESTONE : Blocks.OAK_PLANKS);
                    }
                }
                h.set(x, 4, z, Blocks.SPRUCE_PLANKS);
            }
        }
        // a pitched roof along the house
        for (int k = 0; k <= 5; k++) {
            for (int x = -1; x <= 13; x++) {
                h.set(x, 4 + k, -1 + k, Blocks.SPRUCE_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.SOUTH));
                h.set(x, 4 + k, 10 - k, Blocks.SPRUCE_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.NORTH));
                for (int z = k; z <= 9 - k && (x == 0 || x == 12); z++) {
                    h.set(x, 4 + k, z, Blocks.OAK_PLANKS);
                }
            }
        }
        // doors
        BlockState door = Blocks.OAK_DOOR.getDefaultState();
        h.set(9, 0, 9, door.with(DoorBlock.FACING, Direction.NORTH).with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        h.set(9, 1, 9, door.with(DoorBlock.FACING, Direction.NORTH).with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        h.set(6, 0, 4, door.with(DoorBlock.FACING, Direction.EAST).with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        h.set(6, 1, 4, door.with(DoorBlock.FACING, Direction.EAST).with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        // windows
        for (int y = 1; y <= 2; y++) {
            for (int z = 5; z <= 6; z++) {
                h.set(0, y, z, Blocks.GLASS_PANE);
                h.set(12, y, z, Blocks.GLASS_PANE);
            }
            h.set(8, y, 0, Blocks.GLASS_PANE);
            h.set(9, y, 0, Blocks.GLASS_PANE);
            h.set(3, y, 9, Blocks.GLASS_PANE);
        }
        // the bedroom
        BlockState bed = Blocks.RED_BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH);
        h.set(2, 0, 2, bed.with(BedBlock.PART, BedPart.HEAD));
        h.set(2, 0, 3, bed.with(BedBlock.PART, BedPart.FOOT));
        h.set(2, 0, 1, ModBlocks.DREAMER_HEADBOARD);
        h.set(4, 0, 1, Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, Direction.SOUTH));
        h.set(1, 0, 1, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP));
        h.set(1, 1, 1, Blocks.POTTED_RED_TULIP);
        h.set(5, 2, 2, Blocks.WALL_TORCH.getDefaultState().with(WallTorchBlock.FACING, Direction.WEST));
        h.set(1, 2, 8, Blocks.WALL_TORCH.getDefaultState().with(WallTorchBlock.FACING, Direction.EAST));
        for (int z = 6; z <= 8; z++) {
            h.set(5, 0, z, Blocks.BOOKSHELF);
            h.set(5, 1, z, Blocks.BOOKSHELF);
        }
        for (int z = 5; z <= 6; z++) {
            for (int x = 2; x <= 3; x++) {
                h.set(x, 0, z, Blocks.LIGHT_BLUE_CARPET);
            }
        }
        // the other room
        h.set(11, 0, 1, Blocks.FURNACE.getDefaultState().with(FurnaceBlock.FACING, Direction.SOUTH));
        h.set(10, 0, 1, Blocks.CRAFTING_TABLE);
        h.set(11, 0, 3, Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, Direction.WEST).with(ChestBlock.CHEST_TYPE, ChestType.RIGHT));
        h.set(11, 0, 4, Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, Direction.WEST).with(ChestBlock.CHEST_TYPE, ChestType.LEFT));
        h.set(7, 2, 1, Blocks.WALL_TORCH.getDefaultState().with(WallTorchBlock.FACING, Direction.EAST));
        h.set(11, 2, 8, Blocks.WALL_TORCH.getDefaultState().with(WallTorchBlock.FACING, Direction.WEST));
        h.set(9, 3, 5, Blocks.LANTERN.getDefaultState().with(Properties.HANGING, true));
        h.set(9, 0, 5, Blocks.OAK_FENCE);
        h.set(9, 1, 5, Blocks.OAK_PRESSURE_PLATE);
        h.set(8, 0, 5, Blocks.OAK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.WEST));
        h.set(10, 0, 5, Blocks.OAK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.EAST));
        // a ladder to the loft, and three steps in the corner
        for (int y = 0; y <= 3; y++) {
            h.set(7, y, 2, Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, Direction.EAST));
        }
        h.set(7, 4, 2, Blocks.LADDER.getDefaultState().with(LadderBlock.FACING, Direction.EAST));
        h.set(6, 4, 2, Blocks.SPRUCE_PLANKS);
        for (int k = 0; k <= 2; k++) {
            h.set(9 + k, k, 8, Blocks.STONE_BRICK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.EAST).with(StairsBlock.HALF, BlockHalf.BOTTOM));
            for (int y = 0; y < k; y++) {
                h.set(9 + k, y, 8, Blocks.STONE_BRICKS);
            }
        }
        h.set(9, 0, 8, Blocks.AIR);
        h.set(11, 2, 8, Blocks.AIR);
        h.set(11, 2, 7, Blocks.WALL_TORCH.getDefaultState().with(WallTorchBlock.FACING, Direction.WEST));
        h.set(7, 1, 7, Blocks.OAK_WALL_SIGN.getDefaultState().with(WallSignBlock.FACING, Direction.EAST));
        if (w.getBlockEntity(h.sign) instanceof SignBlockEntity sign) {
            sign.setText(new SignText().withMessage(0, Text.literal("Don't forget")).withMessage(1, Text.literal("to feed the cat")).withMessage(2, Text.literal("before noon")), true);
        }
        h.set(7, 1, 8, Blocks.LEVER.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.EAST));
        if (w.getBlockEntity(h.chest) instanceof ChestBlockEntity chest) {
            chest.setStack(0, new ItemStack(Items.IRON_SWORD));
            chest.setStack(1, new ItemStack(Items.BREAD, 12));
            chest.setStack(3, new ItemStack(Items.COMPASS));
            chest.setStack(9, new ItemStack(Items.OAK_LOG, 40));
            chest.setStack(26, new ItemStack(Items.EMERALD, 5));
        }
        if (w.getBlockEntity(o.add(11, 0, 3)) instanceof ChestBlockEntity chest) {
            chest.setStack(2, new ItemStack(Items.WHEAT, 33));
        }
        // the yard: a path, a fence with a gate, a well, a field, a tree, a fire
        for (int z = 10; z <= 15; z++) {
            h.set(9, -1, z, Blocks.DIRT_PATH);
        }
        for (int x = -3; x <= 25; x++) {
            h.set(x, 0, 15, x == 9 ? Blocks.OAK_FENCE_GATE.getDefaultState().with(FenceGateBlock.FACING, Direction.SOUTH) : Blocks.OAK_FENCE.getDefaultState());
            h.set(x, 0, -4, Blocks.OAK_FENCE);
        }
        for (int z = -4; z <= 15; z++) {
            h.set(-3, 0, z, Blocks.OAK_FENCE);
            h.set(25, 0, z, Blocks.OAK_FENCE);
        }
        for (int z = 5; z <= 7; z++) {
            for (int x = 17; x <= 19; x++) {
                boolean mid = x == 18 && z == 6;
                h.set(x, 0, z, mid ? Blocks.AIR : Blocks.COBBLESTONE);
                h.set(x, -1, z, mid ? Blocks.WATER : Blocks.COBBLESTONE);
                h.set(x, -2, z, mid ? Blocks.WATER : Blocks.COBBLESTONE);
                h.set(x, -3, z, Blocks.COBBLESTONE);
            }
        }
        for (int z = 10; z <= 13; z++) {
            for (int x = 15; x <= 21; x++) {
                h.set(x, -1, z, x == 18 ? Blocks.WATER.getDefaultState() : Blocks.FARMLAND.getDefaultState().with(Properties.MOISTURE, 7));
                if (x != 18) {
                    h.set(x, 0, z, ((CropBlock)Blocks.WHEAT).withAge(x < 18 ? 7 : 2));
                }
            }
        }
        for (int y = 0; y <= 4; y++) {
            h.set(2, y, 13, Blocks.OAK_LOG);
        }
        for (int y = 3; y <= 6; y++) {
            int r = y < 5 ? 2 : 1;
            for (int z = -r; z <= r; z++) {
                for (int x = -r; x <= r; x++) {
                    if ((x != 0 || z != 0 || y > 4) && !(Math.abs(x) == r && Math.abs(z) == r && (y == 6 || y % 2 == 0))) {
                        h.set(2 + x, y, 13 + z, Blocks.OAK_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, true).with(LeavesBlock.DISTANCE, 1));
                    }
                }
            }
        }
        h.set(22, 0, 1, Blocks.CAMPFIRE.getDefaultState().with(Properties.LIT, true));
        h.set(20, 0, -1, Blocks.HAY_BLOCK);
        h.set(21, 0, -1, Blocks.HAY_BLOCK);
        h.join(-4, 0, -5, 26, 3, 16);
        // who lives there
        h.put(EntityType.COW.create(w), 21.5, 0, 3.5, 90.0F);
        h.put(EntityType.PIG.create(w), 15.5, 0, 2.5, 20.0F);
        SheepEntity sheep = h.put(EntityType.SHEEP.create(w), 16.5, 0, -1.5, 200.0F);
        sheep.setSheared(false);
        h.put(EntityType.CHICKEN.create(w), 14.5, 0, 8.5, 100.0F);
        h.put(EntityType.CHICKEN.create(w), 13.5, 0, 11.5, 40.0F);
        CatEntity cat = h.put(EntityType.CAT.create(w), 8.5, 0, 7.5, 180.0F);
        cat.setCustomName(Text.literal("Whisker"));
        cat.setVariant(Registries.CAT_VARIANT.get(TABBY));
        h.put(EntityType.VILLAGER.create(w), 5.5, 0, 12.5, 0.0F);
        h.put(EntityType.VILLAGER.create(w), 12.5, 0, 13.0, 90.0F);
        ArmorStandEntity stand = EntityType.ARMOR_STAND.create(w);
        stand.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
        stand.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        h.put(stand, 1.5, 0, 7.5, 0.0F);
        PaintingEntity painting = new PaintingEntity(w, o.add(1, 1, 3), Direction.EAST, Registries.PAINTING_VARIANT.getEntry(PaintingVariants.WANDERER).orElseThrow());
        w.spawnEntity(painting);
        h.folk.add(painting);
        h.frame(new BlockPos(5, 1, 4), Direction.WEST, Items.CLOCK, 0);
        h.frame(new BlockPos(7, 1, 5), Direction.EAST, Items.COMPASS, 0);
        return h;
    }

    private static final net.minecraft.registry.RegistryKey<net.minecraft.entity.passive.CatVariant> TABBY = net.minecraft.entity.passive.CatVariant.TABBY;

    private void frame(BlockPos at, Direction out, Item item, int turned) {
        ItemFrameEntity frame = new ItemFrameEntity(this.w, this.o.add(at), out);
        frame.setHeldItemStack(new ItemStack(item), false);
        frame.setRotation(turned);
        this.w.spawnEntity(frame);
        this.folk.add(frame);
    }

    /** Lays the ground bare again where the house stood. */
    void clear() {
        for (Entity e : this.folk) {
            e.discard();
        }
    }

    /** Every block and everything kept in a block about the home: the waking world must come out of any dream with the same. */
    java.util.Map<BlockPos, String> print() {
        java.util.Map<BlockPos, String> out = new java.util.HashMap<>();
        for (BlockPos p : BlockPos.iterate(this.o.add(-20, -6, -20), this.o.add(34, 16, 30))) {
            BlockState st = this.w.getBlockState(p);
            if (!st.isAir()) {
                net.minecraft.block.entity.BlockEntity be = st.hasBlockEntity() ? this.w.getBlockEntity(p) : null;
                // (a villager may lie down in the bed at night, and get up, and go through a door: that is nobody's doing but theirs)
                String was = st.toString().replace("occupied=true", "occupied=false");
                // (nor whether a cat stands on the plate before the door)
                was = st.getBlock() instanceof net.minecraft.block.PressurePlateBlock ? was.replace("powered=true", "powered=false") : was;
                // (and leaves count how far it is to their trunk whenever anything is said to them)
                was = st.getBlock() instanceof net.minecraft.block.LeavesBlock ? was.replaceAll("distance=\\d", "distance=1") : was;
                // (nor whether the headboard glows, which it does while somebody is about to sleep by it)
                was = st.isOf(ModBlocks.DREAMER_HEADBOARD) ? was.replace("lit=true", "lit=false") : was;
                out.put(p.toImmutable(), (st.getBlock() instanceof DoorBlock ? was.replace("open=true", "open=false") : was) + (be == null ? "" : " " + be.createNbt()));
            }
        }
        return out;
    }

    /** What is not as it was, in words; empty if nothing. */
    String changed(java.util.Map<BlockPos, String> was) {
        java.util.Map<BlockPos, String> now = this.print();
        StringBuilder s = new StringBuilder();
        for (BlockPos p : now.keySet()) {
            if (!now.get(p).equals(was.get(p)) && s.length() < 600) {
                s.append(p.subtract(this.o).toShortString()).append(": ").append(was.get(p)).append(" -> ").append(now.get(p)).append("; ");
            }
        }
        for (BlockPos p : was.keySet()) {
            if (!now.containsKey(p) && s.length() < 600) {
                s.append(p.subtract(this.o).toShortString()).append(": ").append(was.get(p)).append(" gone; ");
            }
        }
        return s.toString();
    }
}
