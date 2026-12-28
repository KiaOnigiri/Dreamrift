package com.windykindy49.dreamrift.hotel.wing;

import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import com.windykindy49.dreamrift.hotel.Hotel;

/**
 * A chain on a door, on the side somebody has hung it from. From that side the door opens as it always has; from the other it gives a finger's breadth and no more, to a
 * hand, to whoever goes by on four legs or on two, and to redstone. It keeps nobody from breaking the door in.
 */
public class ChainEntity extends Entity {
    private static final TrackedData<Integer> SIDE = DataTracker.registerData(ChainEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<BlockPos> DOOR = DataTracker.registerData(ChainEntity.class, TrackedDataHandlerRegistry.BLOCK_POS);
    /** For the eyes: how long ago it was pulled taut. */
    public int taut = 100;
    private long pulled;

    public ChainEntity(EntityType<? extends ChainEntity> type, World world) {
        super(type, world);
        this.noClip = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(SIDE, 0);
        this.dataTracker.startTracking(DOOR, BlockPos.ORIGIN);
    }

    /** The side of the door it hangs on. */
    public Direction side() {
        return Direction.fromHorizontal(this.dataTracker.get(SIDE));
    }

    /** The lower half of the door. */
    public BlockPos door() {
        return this.dataTracker.get(DOOR);
    }

    public static BlockPos lower(BlockState st, BlockPos pos) {
        return st.get(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
    }

    public static ChainEntity on(World world, BlockPos door) {
        for (ChainEntity e : world.getEntitiesByClass(ChainEntity.class, new Box(door).expand(1.0), e -> e.isAlive() && e.door().equals(door))) {
            return e;
        }
        return null;
    }

    static boolean hang(World world, BlockPos door, Direction face, PlayerEntity by) {
        BlockState st = world.getBlockState(door);
        if (!(st.getBlock() instanceof DoorBlock) || on(world, door) != null) {
            return false;
        }
        Direction front = st.get(DoorBlock.FACING);
        Direction side = face.getAxis() == front.getAxis() ? face : (by.getX() - door.getX() - 0.5) * front.getOffsetX() + (by.getZ() - door.getZ() - 0.5) * front.getOffsetZ() > 0.0 ? front : front.getOpposite();
        ChainEntity e = WingThings.CHAIN_ENTITY.create(world);
        if (e == null) {
            return false;
        }
        e.dataTracker.set(SIDE, side.getHorizontal());
        e.dataTracker.set(DOOR, door.toImmutable());
        e.settle();
        world.spawnEntity(e);
        world.playSound(null, door, WingThings.CHAIN_SLIDES, SoundCategory.BLOCKS, 0.8F, 1.0F);
        return true;
    }

    /** On the post beside the handle, a little above it: it does not move with the leaf. */
    private void settle() {
        BlockState st = this.getWorld().getBlockState(this.door());
        Vec3d at = st.getBlock() instanceof DoorBlock ? com.windykindy49.dreamrift.hotel.entity.HotelSignEntity.place(st.with(DoorBlock.OPEN, false), this.door(), this.side()) : this.door().toCenterPos();
        this.setPosition(at.x, at.y + 0.42, at.z);
        this.setYaw(this.side().asRotation());
    }

    /** Whether the chain on this door keeps out somebody who is here; {@code who} null for what comes from nowhere, as redstone does. */
    public static boolean holds(World world, BlockPos door, Entity who) {
        ChainEntity c = on(world, door);
        if (c == null) {
            return false;
        }
        Direction s = c.side();
        return who == null || (who.getX() - door.getX() - 0.5) * s.getOffsetX() + (who.getZ() - door.getZ() - 0.5) * s.getOffsetZ() < 0.0;
    }

    /** The door was tried, and it holds. */
    public static void pull(World world, BlockPos door) {
        ChainEntity c = on(world, door);
        if (c != null && !world.isClient() && world.getTime() - c.pulled > 9L) {
            c.pulled = world.getTime();
            world.sendEntityStatus(c, (byte)13);
            world.playSound(null, door, WingThings.CHAIN_HOLDS, SoundCategory.BLOCKS, 0.9F, 0.95F + world.random.nextFloat() * 0.1F);
        }
    }

    @Override
    public void handleStatus(byte status) {
        if (status == 13) {
            this.taut = 0;
        } else {
            super.handleStatus(status);
        }
    }

    @Override
    public void tick() {
        super.tick();
        this.taut++;
        if (!this.getWorld().isClient() && this.age % 10 == 0) {
            if (!(this.getWorld().getBlockState(this.door()).getBlock() instanceof DoorBlock)) {
                this.take(null);
            } else {
                this.settle();
            }
        }
    }

    private void take(PlayerEntity by) {
        if (this.isRemoved()) {
            return;
        }
        ItemStack stack = new ItemStack(WingThings.CHAIN);
        if (by == null) {
            this.dropStack(stack);
        } else if (!by.isCreative()) {
            by.getInventory().offerOrDrop(stack);
        }
        this.getWorld().playSound(null, this.door(), WingThings.CHAIN_SLIDES, SoundCategory.BLOCKS, 0.7F, 0.85F);
        this.discard();
    }

    /** Whether somebody can get at it: from its own side, or with the door open. */
    private boolean reached(PlayerEntity p) {
        BlockState st = this.getWorld().getBlockState(this.door());
        return !holds(this.getWorld(), this.door(), p) || st.getBlock() instanceof DoorBlock && st.get(DoorBlock.OPEN);
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (!this.getWorld().isClient() && this.reached(player)) {
            this.take(player);
        }
        return ActionResult.success(this.getWorld().isClient());
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        if (!this.getWorld().isClient() && !this.isRemoved() && source.getAttacker() instanceof PlayerEntity p && this.reached(p)) {
            this.take(p);
            return true;
        }
        return false;
    }

    @Override
    public boolean canHit() {
        return true;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound n) {
        this.dataTracker.set(SIDE, n.getInt("Side"));
        this.dataTracker.set(DOOR, BlockPos.fromLong(n.getLong("Door")));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound n) {
        n.putInt("Side", this.dataTracker.get(SIDE));
        n.putLong("Door", this.door().asLong());
    }

    /** The thing in the hand. The hand of whoever holds it goes to the door before the door answers (see {@link Wing}). */
    public static class Chain extends Item {
        Chain(Settings settings) {
            super(settings);
        }
    }

    /** Somebody lays a hand on a door in the waking world: with a chain in it, the chain is hung; without, it may be held by one. */
    static ActionResult use(PlayerEntity player, World world, Hand hand, BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        BlockState st = world.getBlockState(pos);
        if (player.isSpectator() || !(st.getBlock() instanceof DoorBlock) || Hotel.is(world)) {
            return ActionResult.PASS;
        }
        BlockPos low = lower(st, pos);
        ItemStack held = player.getStackInHand(hand);
        if (held.isOf(WingThings.CHAIN) && on(world, low) == null) {
            if (player instanceof net.minecraft.server.network.ServerPlayerEntity p && com.windykindy49.dreamrift.core.Compat.guarded(world, low, p)) {
                // (on land that is guarded whoever guards it has the word, though this has been heard first: a stranger's chain would shut the household in)
                return ActionResult.PASS;
            }
            if (!world.isClient() && hang(world, low, hit.getSide(), player)) {
                if (!player.isCreative()) {
                    held.decrement(1);
                }
                if (player instanceof net.minecraft.server.network.ServerPlayerEntity p) {
                    Hotel.grant(p, "wing_chain");
                }
            }
            return ActionResult.success(world.isClient());
        }
        if (!st.get(DoorBlock.OPEN) && holds(world, low, player)) {
            if (hand == Hand.MAIN_HAND) {
                pull(world, low);
            }
            return ActionResult.success(world.isClient());
        }
        return ActionResult.PASS;
    }
}
