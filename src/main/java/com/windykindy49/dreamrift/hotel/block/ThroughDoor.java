package com.windykindy49.dreamrift.hotel.block;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.waking.Pairs;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** One of two doors with one room behind them. Whoever goes in by the one comes out by the other: guests, animals, arrows and things. Both open and shut together. */
public class ThroughDoor extends HotelDoorBlock {
    public ThroughDoor(Settings settings) {
        super(settings);
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.onPlaced(world, pos, state, placer, stack);
        if (world instanceof ServerWorld w && w.getBlockEntity(pos) instanceof Leaf l) {
            l.pair = stack.getSubNbt("Pair") != null || !stack.hasNbt() || !stack.getNbt().containsUuid("Pair") ? UUID.randomUUID() : stack.getNbt().getUuid("Pair");
            Pairs all = Pairs.of(w);
            all.hang(l.pair, pos);
            BlockPos other = all.other(l.pair, pos);
            l.link(other != null);
            if (other != null && Ground.lies(w, other) && w.getBlockEntity(other) instanceof Leaf o) {
                o.link(true);
            }
            if (other != null) {
                // (both of them say that they have found each other, and there is light under them from now on)
                w.playSound(null, pos, HotelSounds.PASSES, SoundCategory.BLOCKS, 0.9F, 0.9F);
                w.playSound(null, other, HotelSounds.PASSES, SoundCategory.BLOCKS, 0.9F, 0.9F);
            }
        }
    }

    @Override
    public void onStateReplaced(BlockState state, World world, BlockPos pos, BlockState newState, boolean moved) {
        if (!newState.isOf(this) && state.get(HALF) == DoubleBlockHalf.LOWER && world instanceof ServerWorld w && w.getBlockEntity(pos) instanceof Leaf l && l.pair != null) {
            Pairs all = Pairs.of(w);
            BlockPos other = all.other(l.pair, pos);
            all.take(l.pair, pos);
            if (other != null && Ground.lies(w, other) && w.getBlockEntity(other) instanceof Leaf o) {
                o.link(false);
            }
        }
        super.onStateReplaced(state, world, pos, newState, moved);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return state.get(HALF) == DoubleBlockHalf.LOWER ? new Leaf(pos, state) : null;
    }

    @Override
    public ItemStack getPickStack(net.minecraft.world.BlockView world, BlockPos pos, BlockState state) {
        ItemStack s = super.getPickStack(world, pos, state);
        if (world.getBlockEntity(lower(state, pos)) instanceof Leaf l && l.pair != null) {
            s.getOrCreateNbt().putUuid("Pair", l.pair);
        }
        return s;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return type != HotelBlocks.DOOR_ENTITY ? null : world.isClient() ? super.getTicker(world, state, type) : (BlockEntityTicker<T>)(BlockEntityTicker<HotelDoorBlock.Entity>)(w, p, s, e) -> {
            if (e instanceof Leaf l) {
                l.watch((ServerWorld)w, s);
            }
        };
    }

    /** What such a door knows besides its number: which pair it is one of, whether the other hangs, and who is before it. */
    public static class Leaf extends HotelDoorBlock.Entity {
        public UUID pair;
        public boolean linked;
        private boolean was;
        /** Where everybody near it was a tick ago, by number of entity. */
        private Map<Integer, Vec3d> before = new HashMap<>();

        public Leaf(BlockPos pos, BlockState state) {
            super(pos, state);
        }

        void link(boolean on) {
            this.linked = on;
            this.set(this.number, this.kind, on, false);
        }

        /** Every tick: the two swing together, and whoever crosses the threshold crosses the other one. */
        void watch(ServerWorld w, BlockState st) {
            boolean open = st.get(OPEN);
            BlockPos other = this.pair == null || !open && !this.was ? null : Pairs.of(w).other(this.pair, this.pos);
            if (open != this.was) {
                this.was = open;
                if (other != null && Ground.lies(w, other) && w.getBlockEntity(other) instanceof Leaf o && w.getBlockState(other).get(OPEN) != open) {
                    o.was = open;
                    for (BlockPos p : new BlockPos[]{other, other.up()}) {
                        BlockState s = w.getBlockState(p);
                        if (s.isOf(st.getBlock())) {
                            w.setBlockState(p, s.with(OPEN, open), Block.NOTIFY_LISTENERS | Block.REDRAW_ON_MAIN_THREAD);
                        }
                    }
                    w.playSound(null, other, open ? HotelSounds.DOOR_OPENS : HotelSounds.DOOR_CLOSES, SoundCategory.BLOCKS, 0.8F, 1.0F);
                }
                if ((other != null) != this.linked) {
                    this.link(other != null);
                }
            }
            if (!open || other == null) {
                this.before.clear();
                return;
            }
            if (!Ground.lies(w, other)) {
                // (the ground behind the other one is asked for as long as this one stands open; till it is there, the doorway is dark and leads through itself)
                w.getChunkManager().addTicket(AHEAD, new net.minecraft.util.math.ChunkPos(other), 2, new net.minecraft.util.math.ChunkPos(other));
                this.before.clear();
                return;
            }
            Direction f = st.get(FACING);
            Vec3d m = new Vec3d(this.pos.getX() + 0.5, this.pos.getY(), this.pos.getZ() + 0.5);
            Map<Integer, Vec3d> now = new HashMap<>();
            List<net.minecraft.entity.Entity> near = w.getOtherEntities(null, new Box(this.pos).stretch(0.0, 1.0, 0.0).expand(3.0, 1.0, 3.0), e -> !e.isSpectator() && !e.hasVehicle() && !e.hasPassengers());
            for (net.minecraft.entity.Entity e : near) {
                Vec3d at = e.getPos(), from = this.before.get(e.getId());
                if (from == null) {
                    from = e instanceof PlayerEntity ? null : new Vec3d(e.prevX, e.prevY, e.prevZ);
                }
                if (from != null && crosses(from.subtract(m), at.subtract(m), f, e.getHeight())) {
                    this.pass(w, e, other, at.subtract(m), at.subtract(from), f);
                } else {
                    now.put(e.getId(), at);
                }
            }
            this.before = now;
        }

        /** Whether the way from one point to another, both seen from the threshold, goes through the opening. */
        static boolean crosses(Vec3d a, Vec3d b, Direction f, float height) {
            double sa = a.x * f.getOffsetX() + a.z * f.getOffsetZ(), sb = b.x * f.getOffsetX() + b.z * f.getOffsetZ();
            if (sa * sb > 0.0 || sa == sb) {
                return false;
            }
            Vec3d p = a.lerp(b, sa / (sa - sb));
            double aside = p.x * f.getOffsetZ() - p.z * f.getOffsetX();
            return Math.abs(aside) < 0.56 && p.y > -0.4 && p.y + Math.min(height, 0.5) < 2.1;
        }

        private void pass(ServerWorld w, net.minecraft.entity.Entity e, BlockPos other, Vec3d at, Vec3d moved, Direction f) {
            BlockState there = w.getBlockState(other);
            if (!(there.getBlock() instanceof ThroughDoor) || !(w.getBlockEntity(other) instanceof Leaf o)) {
                return;
            }
            // in by the face of the one, out by the face of the other: this door's way in is that one's way out
            Direction g = there.get(FACING).getOpposite();
            float turn = MathHelper.wrapDegrees(g.asRotation() - f.asRotation());
            Vec3d to = new Vec3d(other.getX() + 0.5, other.getY(), other.getZ() + 0.5).add(turned(at, turn));
            Vec3d v = turned(e instanceof PlayerEntity ? moved : e.getVelocity(), turn);
            if (e instanceof ServerPlayerEntity p) {
                Set<PositionFlag> look = EnumSet.of(PositionFlag.X_ROT, PositionFlag.Y_ROT);
                p.networkHandler.requestTeleport(to.x, to.y, to.z, p.getYaw() + turn, p.getPitch(), look);
                p.networkHandler.syncWithPlayerPosition();
                p.setVelocity(v);
                p.velocityModified = true;
                com.windykindy49.dreamrift.hotel.Hotel.grant(p, "through_door");
            } else {
                e.refreshPositionAndAngles(to.x, to.y, to.z, e.getYaw() + turn, e.getPitch());
                e.setVelocity(v);
                e.velocityModified = true;
                e.velocityDirty = true;
            }
            o.before.put(e.getId(), to);
            w.playSound(null, this.pos, HotelSounds.PASSES, SoundCategory.BLOCKS, 0.5F, 1.0F);
            w.playSound(null, other, HotelSounds.PASSES, SoundCategory.BLOCKS, 0.5F, 1.1F);
        }

        /** A way as it is after a turn to the right by so many degrees. */
        private static Vec3d turned(Vec3d v, float degrees) {
            double a = Math.toRadians(degrees), c = Math.cos(a), s = Math.sin(a);
            return new Vec3d(v.x * c - v.z * s, v.y, v.x * s + v.z * c);
        }

        @Override
        protected void writeNbt(NbtCompound n) {
            super.writeNbt(n);
            if (this.pair != null) {
                n.putUuid("Pair", this.pair);
            }
            n.putBoolean("Linked", this.linked);
        }

        @Override
        public void readNbt(NbtCompound n) {
            super.readNbt(n);
            this.pair = n.containsUuid("Pair") ? n.getUuid("Pair") : null;
            this.linked = n.getBoolean("Linked");
        }
    }

    private static final net.minecraft.server.world.ChunkTicketType<net.minecraft.util.math.ChunkPos> AHEAD = net.minecraft.server.world.ChunkTicketType.create("dreamrift_hotel_through",
        java.util.Comparator.comparingLong(net.minecraft.util.math.ChunkPos::toLong), 100);
}
