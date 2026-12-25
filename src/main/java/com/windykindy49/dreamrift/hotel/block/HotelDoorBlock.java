package com.windykindy49.dreamrift.hotel.block;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityTicker;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * A door with a number on it. In the waking world it is a wooden door like any other, and its number is made up of brass digits; in the hotel the
 * hotel itself decides whether it opens. The leaf is drawn by hand, so that it swings; the frame is an ordinary model.
 */
public class HotelDoorBlock extends DoorBlock implements BlockEntityProvider {
    /** What kind of door it is: set by a builder, one of the hotel's own rooms, or the lone door in a dream. */
    public static final int HOUSE = 0, ROOM = 1, ENTRY = 2;
    /** The block event that shakes the leaf in its frame. */
    public static final int SHAKE = 1;
    /** The most signs a number can have. */
    public static final int LONGEST = 4;

    public static final BlockSetType KIND = new BlockSetType("dreamrift_hotel", true, BlockSoundGroup.WOOD, HotelSounds.DOOR_CLOSES, HotelSounds.DOOR_OPENS,
        SoundEvents.BLOCK_WOODEN_TRAPDOOR_CLOSE, SoundEvents.BLOCK_WOODEN_TRAPDOOR_OPEN, SoundEvents.BLOCK_WOODEN_PRESSURE_PLATE_CLICK_OFF, SoundEvents.BLOCK_WOODEN_PRESSURE_PLATE_CLICK_ON,
        SoundEvents.BLOCK_WOODEN_BUTTON_CLICK_OFF, SoundEvents.BLOCK_WOODEN_BUTTON_CLICK_ON);

    public HotelDoorBlock(Settings settings) {
        super(settings, KIND);
    }

    public static BlockPos lower(BlockState state, BlockPos pos) {
        return state.get(HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
    }

    public static Entity entity(World world, BlockState state, BlockPos pos) {
        return world.getBlockEntity(lower(state, pos)) instanceof Entity e ? e : null;
    }

    /** The leaf swings and shakes, so it is drawn by hand and not with the walls. */
    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        Entity e = entity(world, state, pos);
        ItemStack held = player.getStackInHand(hand);
        if (e != null && e.kind == ENTRY) {
            if (!world.isClient() && player instanceof ServerPlayerEntity p) {
                Hotel.touchEntry(p, lower(state, pos), e);
            }
            return ActionResult.success(world.isClient());
        }
        if (e != null && e.kind == ROOM) {
            // the hotel answers for its own doors (see Hotel); a hand laid on one here is a hand laid on nothing
            return ActionResult.success(world.isClient());
        }
        if (held.isOf(HotelItems.DIGIT) && player.getAbilities().allowModifyWorld) {
            if (player instanceof ServerPlayerEntity p) {
                HotelNet.askNumber(p, lower(state, pos), e == null ? "" : e.number);
            }
            return ActionResult.success(world.isClient());
        }
        return super.onUse(state, world, pos, player, hand, hit);
    }

    @Override
    public void onEntityCollision(BlockState state, World world, BlockPos pos, net.minecraft.entity.Entity entity) {
        if (world.isClient() || !state.get(OPEN) || !(entity instanceof ServerPlayerEntity p)) {
            return;
        }
        Entity e = entity(world, state, pos);
        if (e != null && e.kind == ENTRY) {
            BlockPos low = lower(state, pos);
            if (Math.abs(p.getX() - low.getX() - 0.5) < 0.42 && Math.abs(p.getZ() - low.getZ() - 0.5) < 0.42 && Math.abs(p.getY() - low.getY()) < 1.0) {
                // (when the tick is over: the server is in the middle of the step they are making, and whoever is elsewhere at its end is put back to where it began)
                com.windykindy49.dreamrift.core.Slumber.later(() -> Hotel.throughEntry(p, low));
            }
        }
    }

    @Override
    public void onPlaced(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.onPlaced(world, pos, state, placer, stack);
        NbtCompound n = net.minecraft.item.BlockItem.getBlockEntityNbt(stack);
        if (n != null && world.getBlockEntity(pos) instanceof Entity e) {
            e.set(clean(n.getString("Number")), HOUSE, false, false);
        }
    }

    /** Only digits, at most four. */
    public static String clean(String number) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < number.length() && b.length() < LONGEST; i++) {
            if (number.charAt(i) >= '0' && number.charAt(i) <= '9') {
                b.append(number.charAt(i));
            }
        }
        return b.toString();
    }

    @Override
    public ItemStack getPickStack(net.minecraft.world.BlockView world, BlockPos pos, BlockState state) {
        ItemStack stack = super.getPickStack(world, pos, state);
        if (world.getBlockEntity(lower(state, pos)) instanceof Entity e && !e.number.isEmpty()) {
            NbtCompound n = new NbtCompound();
            n.putString("Number", e.number);
            net.minecraft.item.BlockItem.setBlockEntityNbt(stack, HotelBlocks.DOOR_ENTITY, n);
        }
        return stack;
    }

    @Override
    public boolean onSyncedBlockEvent(BlockState state, World world, BlockPos pos, int type, int data) {
        super.onSyncedBlockEvent(state, world, pos, type, data);
        BlockEntity e = world.getBlockEntity(pos);
        return e != null && e.onSyncedBlockEvent(type, data);
    }

    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return state.get(HALF) == DoubleBlockHalf.LOWER ? new Entity(pos, state) : null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
        return world.isClient() && type == HotelBlocks.DOOR_ENTITY ? (BlockEntityTicker<T>)(BlockEntityTicker<Entity>)(w, p, s, e) -> e.swing(s) : null;
    }

    /** What a door knows of itself: its number, whose it is, whether light falls from under it, and whether somebody stands behind it. */
    public static class Entity extends BlockEntity {
        public String number = "";
        public int kind;
        public boolean glow, feet;
        /** Which fear holds behind it, by its place in the Book of fears, from 1 on; 0 for none. */
        public int fear;
        /** Till when an eye looks through the spy hole, by the time of the world. */
        public long eye;
        /** For the eyes only: how far the leaf has swung, now and a tick ago, and how long it still shakes. */
        public float swung, swungBefore;
        public int shaking, strength;
        private boolean met;

        public Entity(BlockPos pos, BlockState state) {
            super(HotelBlocks.DOOR_ENTITY, pos, state);
        }

        public void set(String number, int kind, boolean glow, boolean feet) {
            this.number = number;
            this.kind = kind;
            this.glow = glow;
            this.feet = feet;
            this.markDirty();
            if (this.world instanceof ServerWorld w) {
                w.getChunkManager().markForUpdate(this.pos);
            }
        }

        /** Hangs the black plate of a fear on it. */
        public void warn(int fear) {
            this.fear = fear;
            this.markDirty();
            if (this.world instanceof ServerWorld w) {
                w.getChunkManager().markForUpdate(this.pos);
            }
        }

        /** Somebody puts an eye to the spy hole, from the other side, for so many ticks; 0 takes it away. */
        public void eye(int ticks) {
            this.eye = ticks <= 0 || this.world == null ? 0L : this.world.getTime() + ticks;
            this.markDirty();
            if (this.world instanceof ServerWorld w) {
                w.getChunkManager().markForUpdate(this.pos);
            }
        }

        void swing(BlockState state) {
            float to = state.get(OPEN) ? 1.0F : 0.0F;
            if (!this.met) {
                // seen for the first time as it stands
                this.met = true;
                this.swung = to;
            }
            this.swungBefore = this.swung;
            // it starts at once and comes to rest softly
            this.swung = Math.abs(to - this.swung) < 0.01F ? to : MathHelper.clamp(this.swung + (to - this.swung) * 0.3F + Math.signum(to - this.swung) * 0.03F, 0.0F, 1.0F);
            if (this.shaking > 0) {
                this.shaking--;
            }
        }

        @Override
        public boolean onSyncedBlockEvent(int type, int data) {
            if (type == SHAKE) {
                this.shaking = 12;
                this.strength = data;
                return true;
            }
            return super.onSyncedBlockEvent(type, data);
        }

        @Override
        protected void writeNbt(NbtCompound n) {
            super.writeNbt(n);
            if (!this.number.isEmpty()) {
                n.putString("Number", this.number);
            }
            n.putByte("Kind", (byte)this.kind);
            n.putBoolean("Glow", this.glow);
            n.putBoolean("Feet", this.feet);
            if (this.eye > 0L) {
                n.putLong("Eye", this.eye);
            }
            if (this.fear > 0) {
                n.putByte("Fear", (byte)this.fear);
            }
        }

        @Override
        public void readNbt(NbtCompound n) {
            super.readNbt(n);
            this.number = n.getString("Number");
            this.kind = n.getByte("Kind");
            this.glow = n.getBoolean("Glow");
            this.feet = n.getBoolean("Feet");
            this.eye = n.getLong("Eye");
            this.fear = n.getByte("Fear");
        }

        @Override
        public Packet<ClientPlayPacketListener> toUpdatePacket() {
            return BlockEntityUpdateS2CPacket.create(this);
        }

        @Override
        public NbtCompound toInitialChunkDataNbt() {
            return this.createNbt();
        }
    }
}
