package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.Folds;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.Unseen;
import com.windykindy49.dreamrift.hotel.block.Upper;
import com.windykindy49.dreamrift.hotel.entity.NeighbourEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The floor that is upside down: a carpet that goes over the ceiling, a picture one can walk into, and a room without a way out but for whoever counts right. */
public final class Upside {
    private Upside() {
    }

    // ------------------------------------------------------------------------------------------------ the carpet goes up the wall

    /**
     * Two rooms, one over the other, and the upper one is the lower one turned over about the way in. Whoever walks into the wall where the carpet climbs it is put into the other room,
     * at the place that is the same one there: what was the ceiling is now the floor under their feet. Their eyes are turned over after them, softly (client: FlipCamera), so it is the room that turns.
     */
    public static final class Flip extends RoomKind {
        /** For so many ticks after a turn one is not turned again. */
        private static final int RESTS = 12;
        private final Map<UUID, Integer> turned = new HashMap<>();
        private int times;

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Untrue.solved(l, "flip");
            }
        }

        @Override
        protected void tick() {
            for (Lodger l : this.room.here()) {
                ServerPlayerEntity p = l.player();
                if (l.crossing() || this.room.age - this.turned.getOrDefault(l.id, -100) < RESTS) {
                    continue;
                }
                BlockPos feet = BlockPos.ofFloored(p.getX(), p.getY() + 0.1, p.getZ());
                BlockState st = p.getWorld().getBlockState(feet);
                if (!(st.getBlock() instanceof Upper.Climbing) || st.get(Upper.Climbing.BEND) != Upper.Climbing.Bend.FOOT) {
                    continue;
                }
                Direction wall = st.get(Upper.Climbing.FACING);
                double near = wall == Direction.EAST ? feet.getX() + 1.0 - (p.getX() + 0.3) : p.getX() - 0.3 - feet.getX();
                if (near > 0.09 || Vec3d.fromPolar(0.0F, p.getYaw()).dotProduct(Vec3d.of(wall.getVector())) < 0.35) {
                    continue;
                }
                this.turn(l, p, wall);
            }
        }

        private void turn(Lodger l, ServerPlayerEntity p, Direction wall) {
            double w = this.room.plan.sx, x = p.getX() - this.room.at.getX(), h = this.room.plan.sy / 2.0;
            boolean up = p.getY() - this.room.at.getY() < h;
            // (what they saw last they would see from under the ceiling of the other room, with their head down: from there their eyes set out)
            HotelNet.flip(p, wall == Direction.EAST, (float)(h - 2.0 - 2.0 * p.getStandingEyeHeight()));
            // the same distance from the wall, on the other side of the turn
            Folds.by(p, w - 2.0 * x, up ? h : -h, 0.0);
            l.was = p.getPos();
            this.turned.put(l.id, this.room.age);
            this.times++;
            this.room.sound(p.getPos(), HotelSounds.TURNS_OVER, SoundCategory.AMBIENT, 1.0F, 1.0F);
        }

        /** How often somebody has gone round. For checks. */
        public int times() {
            return this.times;
        }
    }

    // ------------------------------------------------------------------------------------------------ the picture

    /** The corridor ends in a picture of a corridor. One walks into it. Inside everything is flat, and has not dried: whoever stands still sticks. */
    public static final class Painting extends RoomKind {
        /** For how long one may stand on wet paint before one sticks, and for how long one does, in ticks. */
        public static int DRIES = 56, STICKS = 50;
        private final Map<BlockPos, Unseen.Watch> gentlemen = new HashMap<>();
        private final Map<UUID, Integer> stands = new HashMap<>();
        private int steps;

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            Room.Place in = this.room.spot("inside");
            for (int z = in.pos().getZ(); z < this.room.at.getZ() + this.room.plan.sz; z++) {
                for (int x = 1; x < this.room.plan.sx - 1; x++) {
                    BlockPos p = new BlockPos(this.room.at.getX() + x, this.room.at.getY() + 1, z);
                    BlockState st = this.room.world().getBlockState(p);
                    if (st.isOf(HotelBlocks.FLAT) && st.get(Upper.Flat.WHAT) == 4) {
                        this.gentlemen.put(p, this.room.watch(new Box(p).stretch(0.0, 1.0, 0.0)));
                    }
                }
            }
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Untrue.solved(l, "painting");
            }
        }

        /** Whether somebody is in the picture and not before it. */
        private boolean inside(ServerPlayerEntity p) {
            return p.getZ() > this.room.spot("back").pos().getZ() - 0.8;
        }

        @Override
        protected void tick() {
            Room.Place canvas = this.room.spot("canvas"), back = this.room.spot("back");
            for (Lodger l : this.room.here()) {
                ServerPlayerEntity p = l.player();
                if (l.crossing()) {
                    continue;
                }
                double z = p.getZ();
                if (!this.inside(p) && z > canvas.pos().getZ() - 0.02) {
                    Folds.by(p, 0.0, 0.0, back.pos().getZ() + 0.34 - z);
                    l.was = p.getPos();
                    this.room.sound(p.getPos(), HotelSounds.INTO_PICTURE, SoundCategory.AMBIENT, 1.0F, 1.0F);
                } else if (this.inside(p) && z < back.pos().getZ() + 0.31 && l.step.z < -0.005) {
                    Folds.by(p, 0.0, 0.0, canvas.pos().getZ() - 0.4 - z);
                    l.was = p.getPos();
                    this.room.sound(p.getPos(), HotelSounds.INTO_PICTURE, SoundCategory.AMBIENT, 0.8F, 1.2F);
                }
                if (!this.inside(p)) {
                    this.stands.remove(l.id);
                    continue;
                }
                if (p.isOnGround() && l.still == DRIES) {
                    // stuck like a fly
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, STICKS, 5, true, false, false));
                    this.room.sound(p.getPos(), HotelSounds.PAINT, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    p.sendMessage(Text.translatable("message.dreamrift.hotel.wet_paint"), true);
                } else if (l.step.horizontalLength() > 0.03 && this.room.age % 9 == 0) {
                    this.room.sound(p.getPos(), HotelSounds.PAINT, SoundCategory.PLAYERS, 0.25F, 1.3F);
                }
            }
            this.gentlemen();
        }

        /** The gentlemen without a face have been painted in, each time a little nearer to the carpet, when nobody looks. */
        private void gentlemen() {
            for (Map.Entry<BlockPos, Unseen.Watch> e : new ArrayList<>(this.gentlemen.entrySet())) {
                if (e.getValue().unseen < 46 || this.steps >= 6 || this.room.here().stream().noneMatch(l -> this.inside(l.player()))) {
                    continue;
                }
                BlockPos p = e.getKey();
                BlockState st = this.room.world().getBlockState(p);
                int middle = this.room.at.getX() + this.room.plan.sx / 2;
                BlockPos to = p.getX() < middle - 1 ? p.east() : p.getX() > middle + 1 ? p.west() : p;
                if (!st.isOf(HotelBlocks.FLAT) || to.equals(p) || !this.room.world().getBlockState(to).isAir()) {
                    continue;
                }
                this.room.set(p, Blocks.AIR.getDefaultState());
                this.room.set(to, st);
                e.getValue().unseen = 0;
                this.gentlemen.remove(p);
                this.gentlemen.put(to, this.room.watch(new Box(to).stretch(0.0, 1.0, 0.0)));
                this.steps++;
                this.room.here().forEach(l -> Tremble.fright(l, 5.0F));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the room without a way out

    /** There is no second door here. There is somebody behind every wall, though, who knocks; who answers right three times has the way out broken for them. */
    public static final class Knocking extends RoomKind {
        public static int ROUNDS = 3;
        private int right, wrong, rest = 70;
        private NeighbourEntity now;
        private BlockState low, high;
        private boolean out;

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            // the way on is walled up
            RoomDoor d = this.room.exit;
            this.low = this.room.decor.state("dreamrift:hotel_panel_{wood}");
            this.high = this.room.decor.state("dreamrift:hotel_wallpaper_{paper}");
            this.room.set(d.pos.up(), this.high);
            this.room.set(d.pos, this.low);
            d.setGone(true);
        }

        @Override
        protected void tick() {
            if (this.out) {
                return;
            }
            if (this.now != null && !this.now.isRemoved()) {
                return;
            }
            if (--this.rest > 0) {
                return;
            }
            this.now = null;
            if (this.right >= ROUNDS || this.wrong >= 4) {
                this.open();
                return;
            }
            this.rest = 50;
            List<Room.Place> all = this.room.spots("neighbour");
            Room.Place p = all.get((this.right + this.wrong) % all.size());
            BlockPos wall = p.pos().up(1);
            for (int i = 0; i < 5; i++) {
                // (a little to one side, if something hangs in the way)
                Direction side = p.facing().rotateYClockwise();
                BlockPos q = wall.offset(side, i % 2 == 0 ? i / 2 : -(i + 1) / 2);
                if (NeighbourEntity.fits(this.room.world(), q, p.facing())) {
                    this.now = Staff.neighbour(this.room, q, p.facing(), 2 + this.room.random.nextInt(4), false, ok -> {
                        if (ok) {
                            this.right++;
                        } else {
                            this.wrong++;
                        }
                    });
                    return;
                }
            }
            this.wrong++;
        }

        /** He breaks the wall down from his side, and there is the door. */
        private void open() {
            this.out = true;
            RoomDoor d = this.room.exit;
            Block kind = net.minecraft.registry.Registries.BLOCK.get(com.windykindy49.dreamrift.Dreamrift.id("hotel_door_" + this.room.decor.value("door")));
            d.hang((kind instanceof DoorBlock ? kind : HotelBlocks.DOOR_MAHOGANY).getDefaultState().with(DoorBlock.HINGE, net.minecraft.block.enums.DoorHinge.LEFT));
            this.room.sound(d.middle(), HotelSounds.NEIGHBOUR_BREAKS, SoundCategory.BLOCKS, 1.6F, 1.0F);
            this.room.world().spawnParticles(new net.minecraft.particle.BlockStateParticleEffect(net.minecraft.particle.ParticleTypes.BLOCK, this.high), d.middle().x, d.middle().y, d.middle().z - 0.4, 50, 0.4, 0.8, 0.2, 0.1);
            Hotel.tear(this.room.world(), d.pos.up(2));
            if (this.right >= ROUNDS) {
                this.room.here().forEach(l -> Hotel.grant(l.player(), "good_neighbour"));
            }
        }

        public NeighbourEntity now() {
            return this.now;
        }

        public boolean out() {
            return this.out;
        }
    }
}
