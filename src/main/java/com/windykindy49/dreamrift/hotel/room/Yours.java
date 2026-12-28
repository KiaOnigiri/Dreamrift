package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.Trace;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.Unseen;
import com.windykindy49.dreamrift.hotel.entity.EchoEntity;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Properties;
import net.minecraft.util.JsonHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** The last floor is made of oneself: of the walls of one's home, of places one is often in, of one's own face. In each number one thing is not where it belongs, and till it is found the door has no number. */
public final class Yours {
    private Yours() {
    }

    /** Takes the number off the way on, and gives it back. */
    private static final class Shut {
        private final Room room;
        private final String number;

        Shut(Room room) {
            this.room = room;
            this.number = room.exit == null ? "" : room.exit.number;
            if (room.exit != null) {
                room.exit.number = "";
            }
        }

        void open(Vec3d at) {
            this.room.sound(at, HotelSounds.RIGHT, SoundCategory.AMBIENT, 1.0F, 1.0F);
            if (this.room.exit != null) {
                this.room.exit.number = this.number;
                this.room.exit.glow = true;
                this.room.exit.show();
                this.room.exit.sound(HotelSounds.KEY_TURNS, 0.8F, 1.1F);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ a thing from home in a room of the house

    private record Odd(BlockPos pos, BlockState was, Shut shut) {
    }

    private static final Map<Room, Odd> ODD = new WeakHashMap<>();

    /** The room has just been laid: something from home stands in it where nobody would have put it. */
    public static void settle(Room r) {
        if (r.home == null || !JsonHelper.getBoolean(r.plan.args, "misplaced", false)) {
            return;
        }
        List<Room.Place> all = r.spots("odd");
        if (all.isEmpty() || r.home.things.isEmpty()) {
            return;
        }
        Room.Place at = all.get(r.random.nextInt(all.size()));
        BlockState thing = r.home.things.get(r.random.nextInt(r.home.things.size()));
        if (thing.contains(Properties.HORIZONTAL_FACING)) {
            thing = thing.with(Properties.HORIZONTAL_FACING, at.facing());
        }
        if (thing.contains(Properties.HANGING) && !r.world().getBlockState(at.pos().up()).isAir() && r.world().getBlockState(at.pos().down()).isAir()) {
            thing = thing.with(Properties.HANGING, true);
        }
        BlockState was = r.world().getBlockState(at.pos());
        r.set(at.pos(), thing);
        ODD.put(r, new Odd(at.pos(), was, new Shut(r)));
    }

    /** The room is over. (What is kept of it here holds on to the room itself, and would be kept for ever.) */
    public static void forget(Room r) {
        ODD.remove(r);
    }

    /** A hand is laid on something in the room, or it is struck. Whether that was what does not belong there. */
    public static boolean used(Lodger l, Room r, BlockPos pos) {
        Odd o = ODD.get(r);
        if (o == null || !o.pos.equals(pos)) {
            return false;
        }
        ODD.remove(r);
        r.set(pos, o.was.getBlock() == Blocks.AIR || o.was.isAir() ? Blocks.AIR.getDefaultState() : o.was);
        r.world().spawnParticles(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 16, 0.35, 0.35, 0.35, 0.02);
        o.shut.open(pos.toCenterPos());
        Untrue.solved(l, "misplaced");
        return true;
    }

    /** Where the thing is that does not belong here, or null. For checks. */
    public static BlockPos odd(Room r) {
        Odd o = ODD.get(r);
        return o == null ? null : o.pos;
    }

    // ------------------------------------------------------------------------------------------------ oneself, five times

    /**
     * One comes in, and is there already: in the armchair, at the window, by the shelf. All of them mind their own business but for one, who has no shadow, and looks at whoever has their back to it.
     * That one does not belong here.
     */
    public static final class Selves extends RoomKind {
        private final List<EchoEntity> all = new ArrayList<>();
        private final List<Room.Place> places = new ArrayList<>();
        private int odd, stare;
        private float yaw;
        private Shut shut;

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            this.places.addAll(this.room.spots("self"));
            this.odd = this.room.random.nextInt(Math.max(1, this.places.size()));
            this.shut = new Shut(this.room);
        }

        private UUID who() {
            List<Lodger> here = this.room.here();
            return here.isEmpty() ? null : here.get(0).id;
        }

        private static int how(Room.Place p) {
            return p.arg().startsWith("sit") ? Trace.SITS : p.arg().startsWith("lie") ? Trace.LIES | Trace.SITS : p.arg().startsWith("sneak") ? Trace.SNEAKS : 0;
        }

        @Override
        protected void entered(Lodger l, boolean first) {
            if (!first) {
                return;
            }
            for (int i = 0; i < this.places.size(); i++) {
                this.all.add(this.stands(i));
            }
            this.yaw = this.places.isEmpty() ? 0.0F : this.places.get(this.odd).facing().asRotation();
        }

        private EchoEntity stands(int i) {
            Room.Place p = this.places.get(i);
            EchoEntity e = this.room.spawn(HotelEntities.ECHO, this.at(p), p.facing().asRotation()).as(this.who(), EchoEntity.SELF);
            e.bare(i == this.odd);
            return e;
        }

        private Vec3d at(Room.Place p) {
            String[] s = p.arg().split(":");
            return p.floor().add(0.0, s.length > 1 ? java.lang.Double.parseDouble(s[1]) : 0.0, 0.0);
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Untrue.solved(l, "selves");
            }
        }

        @Override
        protected void tick() {
            if (this.stare > 0) {
                this.stare--;
            }
            for (int i = 0; i < this.all.size(); i++) {
                EchoEntity e = this.all.get(i);
                Room.Place p = this.places.get(i);
                if (e.going()) {
                    continue;
                }
                if (e.isRemoved()) {
                    // (nobody was here for a while, and they were gone with that; without the one who does not belong here the door would never give)
                    this.all.set(i, e = this.stands(i));
                }
                float yaw = p.facing().asRotation(), pitch = p.arg().startsWith("lie") ? -30.0F : 8.0F * MathHelper.sin(this.room.age * 0.01F + i * 2.0F);
                Lodger near = null;
                boolean seen = false;
                for (Lodger l : this.room.here()) {
                    seen |= Unseen.sees(l.player(), e.getBoundingBox());
                    near = near == null || l.player().squaredDistanceTo(e) < near.player().squaredDistanceTo(e) ? l : near;
                }
                if (near != null && (this.stare > 0 || i == this.odd)) {
                    Vec3d d = near.player().getPos().subtract(e.getPos());
                    float to = (float)(MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F;
                    if (i == this.odd && !seen) {
                        this.yaw = to;
                    }
                    yaw = this.stare > 0 ? to : this.yaw;
                }
                Echoes.face(this.room, e);
                e.go(this.at(p), yaw, pitch, how(p));
            }
        }

        @Override
        protected void likeness(Lodger l, EchoEntity of) {
            int i = this.all.indexOf(of);
            if (i < 0 || of.going() || this.shut == null) {
                return;
            }
            ServerPlayerEntity p = l.player();
            if (i == this.odd) {
                this.room.world().spawnParticles(ModParticles.DREAM_DUST, of.getX(), of.getBodyY(0.5), of.getZ(), 30, 0.3, 0.6, 0.3, 0.02);
                of.fade();
                this.shut.open(of.getPos());
                this.shut = null;
                Hotel.grant(p, "not_me");
            } else {
                this.stare = 40;
                this.room.sound(of.getPos(), HotelSounds.WRONG, SoundCategory.HOSTILE, 0.9F, 0.7F);
                Tremble.fright(l, 14.0F);
            }
        }

        /** The one who does not belong here. For checks. */
        public EchoEntity odd() {
            return this.odd < this.all.size() ? this.all.get(this.odd) : null;
        }

        public List<EchoEntity> all() {
            return this.all;
        }

        public boolean open() {
            return this.shut == null;
        }
    }

    static Direction front(BlockState st) {
        return st.contains(Properties.HORIZONTAL_FACING) ? st.get(Properties.HORIZONTAL_FACING) : Direction.SOUTH;
    }
}
