package com.windykindy49.dreamrift.hotel.own;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.AbstractDecorationEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.Decor;
import com.windykindy49.dreamrift.hotel.Plans;
import com.windykindy49.dreamrift.hotel.RoomPlan;
import com.windykindy49.dreamrift.hotel.RoomPlans;
import com.windykindy49.dreamrift.hotel.block.Fittings;

/**
 * Those who fit out a number: they put up the first room, and later move its walls out. They work a little every tick, and only while nobody is inside.
 * What the hotel has put there and nobody has touched they change for new; whatever a guest has built or laid down stays as it is, where it is.
 */
final class Fitters {
    /** So many blocks they lay or take away in one tick. */
    static int PACE = 200;

    final Suite suite;
    private final ServerWorld world;
    private final int from, to;
    private final RoomPlan was, plan;
    private final Decor decor;
    /** What is somebody's own among the old walls; and what of the new furniture has no room because of it. */
    private final Set<BlockPos> theirs = new HashSet<>(), without = new HashSet<>();
    private final List<BlockPos> joints = new ArrayList<>();
    private int cell, plaster;
    private boolean looked;
    boolean done;

    Fitters(Suite suite, ServerWorld world) {
        this.suite = suite;
        this.world = world;
        this.from = suite.laid;
        this.to = suite.size;
        this.was = this.from < 0 ? null : plan(this.from);
        this.plan = plan(this.to);
        this.decor = decor(suite);
        if (this.plan == null || this.decor == null) {
            Dreamrift.LOG.warn("There is no plan for a number of somebody's own of the size {}, dressed as '{}'", Suite.SIZE[this.to], suite.decor);
            this.done = true;
        }
    }

    static RoomPlan plan(int size) {
        // (the rooms of the ninth floor are called own_: they are the guest's own floor, and not this)
        return RoomPlans.plan("number_" + Suite.SIZE[size]);
    }

    /** Whether there is a plan for what this number is to be: a data pack may have spoilt it, and then what stands there has to do. */
    static boolean can(Suite s) {
        return plan(s.size) != null && decor(s) != null;
    }

    static Decor decor(Suite s) {
        Decor d = Plans.decor(s.decor);
        return d != null ? d : Plans.decor("own_navy");
    }

    /** What the plan of this size has at a place of the world, or null for nothing: the plan reaches as far as the walls that can be taken down. */
    private BlockState planned(RoomPlan plan, int size, BlockPos p) {
        int[] b = this.suite.walls(size);
        return Plans.at(plan, this.decor, p.getX() - b[0], p.getY() - b[1], p.getZ() - b[2]);
    }

    private static boolean in(int[] b, BlockPos p) {
        return p.getX() >= b[0] && p.getX() <= b[3] && p.getY() >= b[1] && p.getY() <= b[4] && p.getZ() >= b[2] && p.getZ() <= b[5];
    }

    /** Whether a cell is one of the walls of the box, its ceiling or its floor, and not of the room between them. */
    private static boolean wall(int[] b, BlockPos p) {
        return p.getX() == b[0] || p.getX() == b[3] || p.getY() == b[1] || p.getY() == b[4] || p.getZ() == b[2] || p.getZ() == b[5];
    }

    /** Does a tick's worth of it. */
    void work() {
        this.work(PACE);
    }

    void finish() {
        while (!this.done) {
            this.work(Integer.MAX_VALUE);
        }
    }

    /** Whether anything has been touched yet. */
    boolean begun() {
        return this.looked;
    }

    private void work(int budget) {
        if (this.done) {
            return;
        }
        if (!this.looked) {
            this.looked = true;
            if (this.from >= 0) {
                this.look();
            }
        }
        int[] b = this.suite.shell(this.to);
        int sx = b[3] - b[0] + 1, sy = b[4] - b[1] + 1, sz = b[5] - b[2] + 1, all = sx * sy * sz, did = 0, seen = 0;
        // first everything is put up, then it is joined to what is beside it, and last the plaster round it is seen to
        while (!this.done && did < budget && seen < budget * 20L) {
            if (this.cell < all) {
                int i = this.cell++;
                seen++;
                did += this.lay(new BlockPos(b[0] + i % sx, b[1] + i / (sx * sz), b[2] + i / sx % sz)) ? 1 : 0;
            } else if (!this.joints.isEmpty()) {
                BlockPos p = this.joints.remove(this.joints.size() - 1);
                this.set(p, Plans.joined(this.world, p));
                did++;
            } else if (this.plaster < all) {
                int i = this.plaster++;
                seen++;
                BlockPos p = new BlockPos(b[0] + i % sx, b[1] + i / (sx * sz), b[2] + i / sx % sz);
                if (!in(this.suite.walls(this.to), p)) {
                    BlockState st = this.world.getBlockState(p);
                    did += st.isOf(OwnThings.SHELL) && this.set(p, Shell.among(this.world, p, st)) ? 1 : 0;
                }
            } else {
                this.end();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ what is there already

    private static boolean holds(ServerWorld world, BlockPos p) {
        BlockEntity e = world.getBlockEntity(p);
        return e instanceof Inventory i && !i.isEmpty();
    }

    /** Whether what stands here is what the hotel has put here, as it put it: only its lamps may have been lit or put out, its drawers opened. */
    private boolean untouched(BlockPos p, BlockState now) {
        BlockState then = this.planned(this.was, this.from, p);
        if (then == null || !then.isOf(now.getBlock()) || holds(this.world, p)) {
            return false;
        }
        for (BlockPos o : pieces(now, p)) {
            if (holds(this.world, o)) {
                return false;
            }
        }
        return !then.contains(Properties.HORIZONTAL_FACING) || then.get(Properties.HORIZONTAL_FACING) == now.get(Properties.HORIZONTAL_FACING);
    }

    /** The other half of something that takes up two blocks; empty for anything else. */
    static List<BlockPos> pieces(BlockState st, BlockPos p) {
        if (st.getBlock() instanceof BedBlock) {
            return List.of(p.offset(BedBlock.getOppositePartDirection(st)));
        }
        if (st.contains(Properties.DOUBLE_BLOCK_HALF)) {
            return List.of(st.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.LOWER ? p.up() : p.down());
        }
        if (st.getBlock() instanceof Fittings.Wide) {
            return List.of(p.offset(Fittings.Wide.other(st)));
        }
        return List.of();
    }

    private void look() {
        int[] b = this.suite.walls(this.from);
        for (BlockPos p : BlockPos.iterate(b[0], b[1], b[2], b[3], b[4], b[5])) {
            BlockState now = this.world.getBlockState(p);
            if (!now.isAir() && !now.isOf(OwnThings.DOOR) && !this.untouched(p, now)) {
                this.theirs.add(p.toImmutable());
            }
        }
        // a piece of the new furniture has room if all of it has, and what is to stand on it has if it stands
        int[] n = this.suite.walls(this.to);
        for (BlockPos q : BlockPos.iterate(n[0] + 1, n[1] + 1, n[2] + 1, n[3] - 1, n[4] - 1, n[5] - 1)) {
            BlockState st = this.planned(this.plan, this.to, q);
            if (st == null || this.without.contains(q)) {
                continue;
            }
            BlockPos p = q.toImmutable();
            List<BlockPos> whole = new ArrayList<>(pieces(st, p));
            whole.add(p);
            boolean room = true;
            for (BlockPos o : whole) {
                room &= !this.theirs.contains(o) && !(this.without.contains(o.down()) && this.planned(this.plan, this.to, o.down()) != null);
            }
            if (!room) {
                this.without.addAll(whole);
            }
        }
        // what hangs on walls that go is taken down and kept for whose number it is
        for (AbstractDecorationEntity e : this.world.getEntitiesByClass(AbstractDecorationEntity.class, this.suite.space(this.from), e -> true)) {
            BlockPos behind = e.getDecorationBlockPos().offset(e.getHorizontalFacing().getOpposite());
            BlockState on = this.world.getBlockState(behind);
            if (!on.isAir() && !this.theirs.contains(behind) && this.goes(behind)) {
                if (e instanceof net.minecraft.entity.decoration.ItemFrameEntity f && !f.getHeldItemStack().isEmpty()) {
                    this.keep(f.getHeldItemStack().copy());
                    f.setHeldItemStack(ItemStack.EMPTY, false);
                }
                ItemStack itself = e.getPickBlockStack();
                if (itself != null && !itself.isEmpty()) {
                    this.keep(itself.copy());
                }
                e.discard();
            }
        }
    }

    /** Whether there will be nothing any more where this is now. */
    private boolean goes(BlockPos p) {
        return this.planned(this.plan, this.to, p) == null || this.without.contains(p);
    }

    /** Lays something by for whose number this is: they find it at the threshold. */
    private void keep(ItemStack stack) {
        if (!stack.isEmpty()) {
            this.suite.left.computeIfAbsent(this.suite.owner, k -> new NbtList()).add(stack.writeNbt(new NbtCompound()));
            OwnState.of(this.world.getServer()).markDirty();
        }
    }

    // ------------------------------------------------------------------------------------------------ the work

    private boolean set(BlockPos p, BlockState st) {
        if (this.world.getBlockState(p) == st) {
            return false;
        }
        this.world.setBlockState(p, st, Plans.QUIETLY);
        return true;
    }

    private boolean lay(BlockPos p) {
        BlockPos door = this.suite.door();
        if (p.equals(door) || p.equals(door.up())) {
            BlockState st = OwnThings.DOOR.getDefaultState().with(DoorBlock.FACING, Direction.SOUTH).with(DoorBlock.HINGE, DoorHinge.LEFT);
            return !this.world.getBlockState(p).isOf(OwnThings.DOOR) && this.set(p, st.with(DoorBlock.HALF, p.equals(door) ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER));
        }
        int[] walls = this.suite.walls(this.to);
        if (!in(walls, p)) {
            return !this.world.getBlockState(p).isOf(OwnThings.SHELL) && this.set(p, OwnThings.SHELL.getDefaultState());
        }
        if (this.theirs.contains(p)) {
            return false;
        }
        BlockState st = this.planned(this.plan, this.to, p);
        if (st == null || this.without.contains(p) && !wall(walls, p)) {
            return this.set(p, Blocks.AIR.getDefaultState());
        }
        if (Plans.joins(st)) {
            this.joints.add(p);
        }
        return this.set(p, st);
    }

    private void end() {
        // whatever of theirs was fastened to a wall that is gone comes down, and waits for them with the rest
        for (BlockPos p : this.theirs) {
            BlockState st = this.world.getBlockState(p);
            if (!st.isAir() && !st.canPlaceAt(this.world, p)) {
                Block.getDroppedStacks(st, this.world, p, this.world.getBlockEntity(p)).forEach(this::keep);
                this.set(p, Blocks.AIR.getDefaultState());
            }
        }
        // whoever has been left here and is in the middle of a wall now, or of a shelf, waits by the door
        for (LivingEntity e : this.world.getEntitiesByClass(LivingEntity.class, this.suite.space(this.to), LivingEntity::isInsideWall)) {
            Vec3d at = this.suite.entry(this.world);
            e.refreshPositionAndAngles(at.x, at.y, at.z, e.getYaw(), e.getPitch());
        }
        this.suite.laid = this.to;
        OwnState.of(this.world.getServer()).markDirty();
        this.done = true;
    }

    /** Sees to it that the plaster is whole: whatever may have got at it, nobody is to find a way out into nothing. */
    static void mend(Suite s, ServerWorld world) {
        if (s.laid < 0) {
            return;
        }
        int[] b = s.shell(s.laid), w = s.walls(s.laid);
        for (BlockPos p : BlockPos.iterate(b[0], b[1], b[2], b[3], b[4], b[5])) {
            if (!in(w, p) && !world.getBlockState(p).isOf(OwnThings.SHELL)) {
                BlockPos at = p.toImmutable();
                world.setBlockState(at, Shell.among(world, at, OwnThings.SHELL.getDefaultState()), Plans.QUIETLY);
            }
        }
        BlockPos d = s.door();
        for (BlockPos p : new BlockPos[]{d, d.up()}) {
            if (!world.getBlockState(p).isOf(OwnThings.DOOR)) {
                world.setBlockState(p, OwnThings.DOOR.getDefaultState().with(DoorBlock.FACING, Direction.SOUTH).with(DoorBlock.HALF, p == d ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER), Plans.QUIETLY);
            }
        }
    }
}
