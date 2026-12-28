package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.BundleEntity;
import com.windykindy49.dreamrift.bed.entity.FoundEntity;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.core.Snapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.AbstractCauldronBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.CakeBlock;
import net.minecraft.block.CandleCakeBlock;
import net.minecraft.block.CaveVines;
import net.minecraft.block.ComposterBlock;
import net.minecraft.block.DragonEggBlock;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * What stands on the clearing in the carpet: the place where the dreamer lies awake, as small as such houses are. It is a likeness and no more: nothing of it comes off, nothing of it opens but
 * doors, and nobody lies down in its bed. Whoever sleeps where there is nothing about them has a house of toy cubes there, with a book for a roof.
 */
public final class LittleHouse {
    /** How far it reaches from its middle, and how high. */
    static final int REACH = 5, HIGH = 7;
    /** With fewer blocks than so many there is nothing to speak of. */
    private static final int SOME = 4;
    private static final int LAYS = Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS;

    private LittleHouse() {
    }

    static void init() {
        AttackBlockCallback.EVENT.register((player, world, hand, pos, side) -> player.isCreative() || player.isSpectator() || !of(world, pos) ? ActionResult.PASS : ActionResult.FAIL);
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> player.isCreative() || !of(world, pos));
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (player.isCreative() || player.isSpectator()) {
                return ActionResult.PASS;
            }
            BlockPos at = hit.getBlockPos();
            boolean builds = player.getStackInHand(hand).getItem() instanceof BlockItem && (of(world, at) || of(world, at.offset(hit.getSide())));
            return builds || of(world, at) && answers(world.getBlockState(at)) ? ActionResult.FAIL : ActionResult.PASS;
        });
    }

    /** Whether this spot is one of the likeness. */
    public static boolean of(World world, BlockPos at) {
        if (!Rooms.is(world) || Rooms.strip(at.getZ()) != 0) {
            return false;
        }
        BlockPos l = Rooms.local(at);
        return l.getY() >= 0 && l.getY() <= HIGH && Math.abs(l.getX() - Room.GLADE_X) <= REACH && Math.abs(l.getZ() - Room.GLADE_Z) <= REACH;
    }

    /** What would do something at a touch that it must not do here: a bed, and whatever has something in it or on it, or goes somewhere, or sets something going. */
    private static boolean answers(BlockState s) {
        Block b = s.getBlock();
        return s.hasBlockEntity() || b instanceof BedBlock || b instanceof RespawnAnchorBlock || b instanceof DragonEggBlock || b instanceof FlowerPotBlock || b instanceof LeverBlock || b instanceof ButtonBlock || b == BedThings.MATCHBOX_BED
            || b instanceof ComposterBlock || b instanceof AbstractCauldronBlock || b instanceof SweetBerryBushBlock || b instanceof CaveVines || b instanceof CakeBlock || b instanceof CandleCakeBlock;
    }

    /** Sets it up anew: with what was about the dreamer when they lay down, or, if that is not known, only where nothing stands yet. */
    static void lay(NightRun run, UUID whose, NbtCompound about) {
        ServerWorld world = run.world();
        BlockPos mid = run.pos(Room.GLADE_X, 0, Room.GLADE_Z);
        if (about == null) {
            if (stands(world, mid) < SOME) {
                toy(world, mid);
                aside(world, mid);
            }
            return;
        }
        clear(world, mid, whose);
        Snapshot.each(about, (dx, dy, dz, state) -> {
            // (the ground it stood on is left out: the carpet is its ground)
            if (dy >= 0 && dy < HIGH && Math.abs(dx) <= REACH && Math.abs(dz) <= REACH && (Snapshot.dreamable(state) || state.getBlock() instanceof BedBlock) && state.getFluidState().isEmpty()) {
                world.setBlockState(mid.add(dx, dy, dz), state, LAYS);
            }
        });
        if (stands(world, mid) < SOME) {
            clear(world, mid, whose);
            toy(world, mid);
        }
        aside(world, mid);
    }

    /** What lay on the glade and would now lie in a wall is moved to its edge. */
    private static void aside(ServerWorld world, BlockPos mid) {
        for (Entity e : world.getOtherEntities(null, new Box(mid.add(-REACH, 0, -REACH), mid.add(REACH + 1, HIGH, REACH + 1)), e -> e instanceof FoundEntity || e instanceof ItemEntity || e instanceof BundleEntity)) {
            if (!world.isSpaceEmpty(e, e.getBoundingBox().contract(0.06))) {
                e.refreshPositionAndAngles(mid.getX() + 0.5 + (e.getX() < mid.getX() + 0.5 ? -REACH - 1.5 : REACH + 1.5), mid.getY() + 0.02, e.getZ(), e.getYaw(), 0.0F);
            }
        }
    }

    /** How many blocks stand there that one could knock one's head on; a bed is as good as a house. */
    private static int stands(ServerWorld world, BlockPos mid) {
        int n = 0;
        for (BlockPos p : BlockPos.iterate(mid.add(-REACH, 0, -REACH), mid.add(REACH, HIGH, REACH))) {
            BlockState s = world.getBlockState(p);
            n += s.isAir() ? 0 : s.getBlock() instanceof BedBlock ? SOME : s.getCollisionShape(world, p).isEmpty() ? 0 : 1;
        }
        return n;
    }

    /** Takes away what stands there. If somebody has laid something in it, that is tied up in a bundle and lies beside it. */
    private static void clear(ServerWorld world, BlockPos mid, UUID whose) {
        List<ItemStack> in = new ArrayList<>();
        for (BlockPos p : BlockPos.iterate(mid.add(-REACH, 0, -REACH), mid.add(REACH, HIGH, REACH))) {
            if (world.getBlockState(p).isAir()) {
                continue;
            }
            if (world.getBlockEntity(p) instanceof Inventory inv) {
                for (int i = 0; i < inv.size(); i++) {
                    if (!inv.getStack(i).isEmpty()) {
                        in.add(inv.removeStack(i));
                    }
                }
            }
            world.setBlockState(p, Blocks.AIR.getDefaultState(), LAYS);
        }
        if (!in.isEmpty()) {
            BundleEntity b = new BundleEntity(BedEntities.BUNDLE, world);
            Vec3d at = Vec3d.ofBottomCenter(mid.add(REACH + 2, 0, 0));
            b.refreshPositionAndAngles(at.x, at.y, at.z, 90.0F, 0.0F);
            b.of(in, whose, false);
            world.spawnEntity(b);
        }
    }

    /** Four cubes to a side and two high, a gap for a door and one for a window; an open book for a roof. */
    private static void toy(ServerWorld world, BlockPos mid) {
        for (int x = -4; x <= 2; x += 2) {
            for (int z = -4; z <= 2; z += 2) {
                for (int y = 0; y <= 2; y += 2) {
                    boolean rim = x == -4 || x == 2 || z == -4 || z == 2, door = z == 2 && x == -2 && y == 0, window = x == 2 && z == -2 && y == 0;
                    for (int k = 0; k < 8 && rim && !door; k++) {
                        int a = k & 1, b = k >> 1 & 1, c = k >> 2 & 1;
                        String of = window ? "bed_pane" : "bed_cube[cx=" + a + ",cy=" + b + ",cz=" + c + ",pic=" + Math.floorMod(x * 3 + z * 5 + y * 7, 8) + "]";
                        world.setBlockState(mid.add(x + a, y + b, z + c), Mats.state("dreamrift:" + of), LAYS);
                    }
                }
            }
        }
        for (int i = 0; i < 5; i++) {
            int y = 4 + i / 2;
            for (int z = -REACH; z <= 4; z++) {
                boolean end = z == -REACH || z == 4;
                for (int x : new int[]{-REACH + i, 4 - i}) {
                    world.setBlockState(mid.add(x, y, z), Mats.state("dreamrift:bed_cover[color=red,gilt=" + (z == -4 || z == 3) + "]"), LAYS);
                    for (int q = 4; q < y && !end; q++) {
                        world.setBlockState(mid.add(x, q, z), Mats.state("dreamrift:bed_pages[axis=z]"), LAYS);
                    }
                }
            }
        }
        BlockState bed = Blocks.RED_BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH);
        world.setBlockState(mid.add(1, 0, -1), bed.with(BedBlock.PART, BedPart.FOOT), LAYS);
        world.setBlockState(mid.add(1, 0, -2), bed.with(BedBlock.PART, BedPart.HEAD), LAYS);
    }
}
