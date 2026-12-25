package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.FloorPlan;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.Things;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.block.Upper;
import com.windykindy49.dreamrift.hotel.entity.GiantEntity;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The winter garden: a tree doors grow on, and a bed as high as a house. */
public final class Garden {
    private Garden() {
    }

    /** The door of the wood of this room, as it hangs. */
    static BlockState leaf(Room r) {
        Block kind = Registries.BLOCK.get(Dreamrift.id("hotel_door_" + r.decor.value("door")));
        return (kind instanceof DoorBlock ? kind : HotelBlocks.DOOR_MAHOGANY).getDefaultState().with(DoorBlock.HINGE, net.minecraft.block.enums.DoorHinge.LEFT);
    }

    // ------------------------------------------------------------------------------------------------ the tree

    /**
     * There is a doorway with a number over it, and no door in it. Doors hang on the tree, green ones, each with a number that is too low. When one is watered its number goes up: one of them by one,
     * another by two, by three or by four. The one that comes to the right number is ripe, falls, and can be hung. One that goes past it was the wrong one.
     */
    public static final class DoorTree extends RoomKind {
        /** Ticks a bud needs for a sip, and how long it takes for another to grow where one has burst. */
        public static int SIPS = 16, AGAIN = 70;

        /** One of the doors on the tree. */
        public static final class Fruit {
            public final BlockPos pos;
            final Direction facing;
            public final int first, by;
            public int number, sips;
            int busy, again;
            public boolean ripe;

            Fruit(BlockPos pos, Direction facing, int first, int by) {
                this.pos = pos;
                this.facing = facing;
                this.first = first;
                this.by = by;
                this.number = first;
            }
        }

        private final List<Fruit> fruits = new ArrayList<>();
        private int want;
        private boolean picked, hung;
        private int missing;

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            RoomDoor d = this.room.exit;
            this.want = d.number.matches("\\d+") ? Integer.parseInt(d.number) : FloorPlan.after(this.room.number);
            // a doorway with cloth in it instead of a door, and over it what the door ought to say
            this.room.set(d.pos, HotelBlocks.VELVET.getDefaultState());
            this.room.set(d.pos.up(), HotelBlocks.VELVET.getDefaultState());
            d.setGone(true);
            BlockPos over = d.pos.up(2).north();
            this.room.set(over, HotelBlocks.PLATE.getDefaultState().with(Fittings.Plate.FACING, Direction.NORTH));
            if (this.room.world().getBlockEntity(over) instanceof Fittings.Numbered n) {
                n.set(Integer.toString(this.want));
            }
            // one of them comes out right, and the others do not
            List<Integer> steps = new ArrayList<>(List.of(1, 2, 3, 4));
            java.util.Collections.shuffle(steps, this.room.random);
            List<Room.Place> all = this.room.spots("bud");
            int right = this.room.random.nextInt(Math.max(1, all.size()));
            for (int i = 0; i < all.size(); i++) {
                int by = steps.get(i % steps.size());
                if (i != right && by == 1) {
                    // (one that goes up by one always gets there: only the right one may)
                    by = 3 + this.room.random.nextInt(2);
                }
                int times = by == 1 ? 3 + this.room.random.nextInt(2) : 2 + this.room.random.nextInt(2);
                int from = this.want - by * times + (i == right ? 0 : 1 + this.room.random.nextInt(by - 1));
                Fruit f = new Fruit(all.get(i).pos(), all.get(i).facing(), Math.max(1, from), by);
                this.fruits.add(f);
                this.show(f);
            }
            Room.Place can = this.room.spot("can");
            ItemEntity e = new ItemEntity(this.room.world(), can.pos().getX() + 0.5, can.pos().getY() + 0.1, can.pos().getZ() + 0.5, new ItemStack(HotelItems.CAN), 0.0, 0.0, 0.0);
            e.setNeverDespawn();
            this.room.world().spawnEntity(e);
        }

        private void show(Fruit f) {
            this.room.set(f.pos, HotelBlocks.BUD.getDefaultState().with(Upper.Bud.FACING, f.facing).with(Upper.Bud.SIZE, Math.min(2, f.sips)));
            if (this.room.world().getBlockEntity(f.pos) instanceof Fittings.Numbered n) {
                n.set(Integer.toString(f.number));
            }
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Untrue.solved(l, "door_tree");
            }
        }

        @Override
        protected boolean used(Lodger l, BlockPos pos, BlockState state, BlockHitResult hit, Hand hand) {
            ServerPlayerEntity p = l.player();
            ItemStack held = p.getStackInHand(hand);
            RoomDoor d = this.room.exit;
            if (!this.hung && (pos.equals(d.pos) || pos.equals(d.pos.up()))) {
                if (held.hasNbt() && held.getNbt().getBoolean("Ripe")) {
                    held.decrement(1);
                    this.hung = true;
                    d.hang(leaf(this.room));
                    d.locked = false;
                    d.sound(HotelSounds.DOOR_CLOSES, 1.0F, 0.9F);
                    this.room.sound(d.middle(), HotelSounds.RIGHT, SoundCategory.AMBIENT, 0.8F, 1.0F);
                } else {
                    // (there is nothing on these hinges)
                    this.room.sound(d.middle(), HotelSounds.CREAK, SoundCategory.BLOCKS, 0.4F, 1.5F);
                }
                return true;
            }
            if (!state.isOf(HotelBlocks.BUD)) {
                return false;
            }
            for (Fruit f : this.fruits) {
                if (f.pos.equals(pos)) {
                    if (!held.isOf(HotelItems.CAN) || !Things.Can.pour(held)) {
                        // it rustles, as dry things do
                        this.room.sound(pos.toCenterPos(), net.minecraft.sound.SoundEvents.BLOCK_SWEET_BERRY_BUSH_BREAK, SoundCategory.BLOCKS, 0.8F, 0.6F);
                        this.room.world().spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.BLOCK, net.minecraft.block.Blocks.DEAD_BUSH.getDefaultState()), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.2, 0.2, 0.2, 0.0);
                    } else if (f.busy == 0 && !f.ripe) {
                        f.busy = SIPS;
                        this.room.sound(pos.toCenterPos(), HotelSounds.WATERS, SoundCategory.PLAYERS, 0.9F, 1.0F);
                        this.room.world().spawnParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 14, 0.3, 0.1, 0.3, 0.05);
                    }
                    return true;
                }
            }
            return true;
        }

        @Override
        protected void tick() {
            for (Fruit f : this.fruits) {
                if (f.again > 0 && --f.again == 0) {
                    f.number = f.first;
                    f.sips = 0;
                    this.show(f);
                }
                if (f.busy == 0 || --f.busy > 0) {
                    continue;
                }
                f.sips++;
                f.number += f.by;
                Vec3d at = f.pos.toCenterPos();
                this.room.sound(at, HotelSounds.DOOR_GROWS, SoundCategory.BLOCKS, 1.0F, 0.9F + f.sips * 0.08F);
                if (f.number < this.want) {
                    this.show(f);
                    continue;
                }
                this.room.set(f.pos, Blocks.AIR.getDefaultState());
                if (f.number == this.want && !this.picked) {
                    f.ripe = true;
                    this.picked = true;
                    this.drop(at);
                    this.room.sound(at, HotelSounds.RIGHT, SoundCategory.AMBIENT, 0.7F, 1.0F);
                } else {
                    // past its number: it comes to pieces, and another begins to grow
                    this.room.world().spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, HotelBlocks.BUD.getDefaultState()), at.x, at.y, at.z, 26, 0.3, 0.4, 0.3, 0.05);
                    this.room.sound(at, HotelSounds.DOOR_FALLS, SoundCategory.BLOCKS, 0.8F, 1.3F);
                    f.again = AGAIN;
                }
            }
            // a ripe door does not get lost
            if (this.picked && !this.hung && this.room.age % 40 == 0) {
                boolean there = !this.room.world().getEntitiesByClass(ItemEntity.class, this.room.space(), e -> ripe(e.getStack())).isEmpty();
                for (Lodger l : this.room.here()) {
                    for (int i = 0; i < l.player().getInventory().size(); i++) {
                        there |= ripe(l.player().getInventory().getStack(i));
                    }
                    there |= ripe(l.player().currentScreenHandler.getCursorStack());
                }
                this.missing = there ? 0 : this.missing + 1;
                if (this.missing > 3) {
                    this.missing = 0;
                    this.drop(this.fruits.get(0).pos.toCenterPos());
                }
            }
        }

        private static boolean ripe(ItemStack s) {
            return s.hasNbt() && s.getNbt().getBoolean("Ripe");
        }

        private void drop(Vec3d at) {
            ItemStack s = new ItemStack(leaf(this.room).getBlock());
            net.minecraft.nbt.NbtCompound tag = new net.minecraft.nbt.NbtCompound();
            tag.putString("Number", Integer.toString(this.want));
            s.setSubNbt("BlockEntityTag", tag);
            s.getOrCreateNbt().putBoolean("Ripe", true);
            ItemEntity e = new ItemEntity(this.room.world(), at.x, at.y, at.z, s, 0.0, 0.0, 0.0);
            e.setNeverDespawn();
            e.setPickupDelay(20);
            this.room.world().spawnEntity(e);
            this.room.sound(at.subtract(0.0, 4.0, 0.0), HotelSounds.DOOR_FALLS, SoundCategory.BLOCKS, 1.1F, 1.0F);
        }

        public List<Fruit> fruits() {
            return this.fruits;
        }

        public int want() {
            return this.want;
        }

        public boolean hung() {
            return this.hung;
        }
    }

    // ------------------------------------------------------------------------------------------------ the giant

    /** Somebody lies in a bed as high as a house, and the way out is on the other side of it. One goes under it. There are boards that creak. */
    public static final class Giant extends RoomKind {
        /** How much noise it takes to stir him, and to wake him; and what goes by of it in a tick. */
        public static float STIRS = 45.0F, WAKES = 100.0F, QUIETS = 0.5F;
        private GiantEntity giant;
        private float noise;
        private int awake = -1;
        private final Set<BlockPos> boards = new HashSet<>();

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            Room.Place p = this.room.spot("giant");
            this.giant = this.room.spawn(HotelEntities.GIANT, p.floor(), p.facing().asRotation());
            this.room.spots("creaks").forEach(c -> this.boards.add(c.pos()));
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Untrue.solved(l, "giant");
            }
        }

        @Override
        protected void tick() {
            if (this.awake >= 0) {
                this.wakes();
                return;
            }
            float by = -QUIETS;
            Lodger loud = null;
            float most = 0.0F;
            for (Lodger l : this.room.here()) {
                ServerPlayerEntity p = l.player();
                if (p.isSpectator() || p.isCreative()) {
                    continue;
                }
                boolean soft = p.isSneaking() || Things.Worn.quiet(p);
                float one = 0.0F;
                if (l.step.horizontalLength() > 0.02 && p.isOnGround() && !soft) {
                    one += p.isSprinting() ? 2.2F : 0.35F;
                }
                if (l.step.y > 0.3 && !Things.Worn.quiet(p)) {
                    one += 12.0F;
                }
                BlockPos under = BlockPos.ofFloored(p.getX(), p.getY() - 0.2, p.getZ());
                if (this.boards.contains(under) && l.step.horizontalLength() > 0.01 && p.isOnGround() && !BlockPos.ofFloored(l.was.subtract(l.step)).equals(BlockPos.ofFloored(l.was))) {
                    this.room.sound(under.toCenterPos(), HotelSounds.CREAK, SoundCategory.BLOCKS, soft ? 0.4F : 1.2F, 0.9F);
                    one += soft ? 7.0F : 26.0F;
                }
                by += one;
                if (one > most) {
                    most = one;
                    loud = l;
                }
            }
            this.noise = Math.max(0.0F, this.noise + by);
            int s = this.noise >= STIRS ? GiantEntity.STIRS : GiantEntity.SLEEPS;
            if (s != this.giant.state()) {
                this.giant.setState(s);
                if (s == GiantEntity.STIRS) {
                    this.room.sound(this.giant.getPos(), HotelSounds.GIANT_STIRS, SoundCategory.HOSTILE, 3.0F, 1.0F);
                    // dust from between the boards, over everybody's head
                    Vec3d c = this.giant.getPos();
                    this.room.world().spawnParticles(ParticleTypes.WHITE_ASH, c.x, this.room.at.getY() + 7.0, c.z - 4.0, 120, 6.0, 0.2, 9.0, 0.0);
                    this.room.here().forEach(l -> Tremble.fright(l, 9.0F));
                }
            }
            if (this.noise >= WAKES) {
                this.awake = 0;
                this.giant.setState(GiantEntity.REACHES);
                this.room.sound(this.giant.getPos(), HotelSounds.GIANT_WAKES, SoundCategory.HOSTILE, 3.0F, 1.0F);
            }
        }

        /** A hand as large as a cupboard feels about on the floor. */
        private void wakes() {
            this.awake++;
            if (this.awake == 34) {
                for (Lodger l : this.room.here()) {
                    ServerPlayerEntity p = l.player();
                    if (l.crossing() || p.isCreative() || p.isSpectator()) {
                        continue;
                    }
                    Tremble.fright(l, 24.0F);
                    // put out of the door like a mouse
                    l.stay.carry(l, this.room, Vec3d.ofBottomCenter(this.room.entrance()), 0.0F, HotelNet.DARK, () -> {
                        if (p.getHealth() > 7.0F && !Hotel.gentle()) {
                            p.damage(p.getDamageSources().magic(), 6.0F);
                        }
                    });
                }
            }
            if (this.awake > 76) {
                this.awake = -1;
                this.noise = 0.0F;
                this.giant.setState(GiantEntity.SLEEPS);
            }
        }

        public float noise() {
            return this.noise;
        }

        public GiantEntity giant() {
            return this.giant;
        }
    }
}
