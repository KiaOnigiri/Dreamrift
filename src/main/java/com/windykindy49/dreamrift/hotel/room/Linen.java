package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.Found;
import com.windykindy49.dreamrift.hotel.Hotel;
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
import com.windykindy49.dreamrift.hotel.entity.BreathEntity;
import com.windykindy49.dreamrift.hotel.entity.MatronEntity;
import com.windykindy49.dreamrift.hotel.entity.OversleeperEntity;
import com.windykindy49.dreamrift.hotel.entity.ReflectionEntity;
import com.windykindy49.dreamrift.hotel.entity.ShadeEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** The linen floor: whoever goes about behind the sheets, walls that breathe, a mirror with a will of its own, and a ward after lights out. */
public final class Linen {
    private Linen() {
    }

    // ------------------------------------------------------------------------------------------------ behind the sheets

    /** When somebody goes by there next, by the age of the room. */
    private static final Map<Room, Integer> NEXT = new WeakHashMap<>();

    /** In any room whose plan has a place for it, somebody walks behind the sheets now and then. Called every tick for a room with somebody in it. */
    static void shades(Room r) {
        List<Room.Place> all = r.spots("shade");
        if (all.isEmpty()) {
            return;
        }
        int at = NEXT.computeIfAbsent(r, k -> 50 + r.random.nextInt(60));
        if (r.age < at || r.run != null && !r.run.over) {
            return;
        }
        NEXT.put(r, r.age + 170 + r.random.nextInt(200));
        Room.Place p = all.get(r.random.nextInt(all.size()));
        String[] to = p.arg().split(",");
        BlockPos end = r.pos(Integer.parseInt(to[0]), Integer.parseInt(to[1]), Integer.parseInt(to[2]));
        Vec3d a = p.floor(), b = Vec3d.ofBottomCenter(end);
        ShadeEntity e = HotelEntities.SHADE.create(r.world());
        boolean back = r.random.nextBoolean();
        r.world().spawnEntity(e.walk(r, back ? b : a, back ? a : b, r.random.nextInt(3)));
    }

    // ------------------------------------------------------------------------------------------------ the walls breathe

    /** The walls come in when the room draws breath, and stand back when it lets it out. Between breaths one walks; through a breath one waits in a niche. */
    public static final class Breathing extends RoomKind {
        /** What being squeezed costs, in halves of a heart. */
        public static float SQUEEZES = 4.0F;
        private BreathEntity breath;
        private int caught;

        @Override
        protected void built() {
            StringBuilder niches = new StringBuilder("0".repeat(this.room.plan.sz));
            for (Room.Place p : this.room.spots("niche")) {
                // (a niche is two cells long)
                char side = p.pos().getX() - this.room.at.getX() < this.room.plan.sx / 2 ? '1' : '2';
                for (int i = 0; i < 2; i++) {
                    niches.setCharAt(p.pos().getZ() - this.room.at.getZ() + i, side);
                }
            }
            this.breath = HotelEntities.BREATH.create(this.room.world());
            this.breath.of(this.room.at, this.room.plan.sx, this.room.plan.sz, niches.toString());
            this.room.world().spawnEntity(this.breath);
        }

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Untrue.solved(l, "breathing");
            }
        }

        @Override
        protected void closed() {
            if (this.breath != null) {
                this.breath.discard();
            }
        }

        @Override
        protected void tick() {
            double phase = this.breath.phase(this.room.world().getTime());
            Vec3d middle = this.room.space().getCenter();
            if ((int)phase == BreathEntity.REST - 14) {
                // one hears it before one sees it
                this.room.sound(middle, HotelSounds.WALLS_IN, SoundCategory.HOSTILE, 1.6F, 1.0F);
            } else if ((int)phase == BreathEntity.REST + BreathEntity.IN + BreathEntity.HELD) {
                this.room.sound(middle, HotelSounds.WALLS_OUT, SoundCategory.HOSTILE, 1.6F, 1.0F);
            }
            double in = BreathEntity.in(phase);
            if (in < 0.05) {
                return;
            }
            for (Lodger l : this.room.here()) {
                ServerPlayerEntity p = l.player();
                if (l.crossing() || p.isSpectator() || p.isCreative()) {
                    continue;
                }
                double x = p.getX() - this.room.at.getX(), z = p.getZ() - this.room.at.getZ(), y = p.getY() - this.room.at.getY();
                double west = 1.0 + in * BreathEntity.FAR * this.breath.swell(false, z, y), east = this.room.plan.sx - 1.0 - in * BreathEntity.FAR * this.breath.swell(true, z, y);
                if (east - west < 0.62) {
                    this.squeezed(l, p);
                    continue;
                }
                double push = x - 0.3 < west ? west - (x - 0.3) : x + 0.3 > east ? east - (x + 0.3) : 0.0;
                if (push != 0.0) {
                    p.addVelocity(MathHelper.clamp(push, -0.24, 0.24), 0.0, 0.0);
                    p.velocityModified = true;
                }
            }
        }

        /** Drawn in with the breath, and breathed out again before the first door. */
        private void squeezed(Lodger l, ServerPlayerEntity p) {
            this.caught++;
            p.playSound(HotelSounds.WALLS_OUT, SoundCategory.HOSTILE, 1.0F, 0.8F);
            Tremble.fright(l, 18.0F);
            l.stay.carry(l, this.room, Vec3d.ofBottomCenter(this.room.entrance()), 0.0F, HotelNet.DARK, () -> {
                if (p.getHealth() > SQUEEZES + 1.0F) {
                    p.damage(p.getDamageSources().magic(), Hotel.gentle() ? SQUEEZES / 2.0F : SQUEEZES);
                }
                p.sendMessage(Text.translatable("message.dreamrift.hotel.squeezed"), true);
            });
        }

        /** For checks: how far in the walls are now, and how often somebody has been caught. */
        public double in() {
            return BreathEntity.in(this.breath.phase(this.room.world().getTime()));
        }

        public int caught() {
            return this.caught;
        }
    }

    // ------------------------------------------------------------------------------------------------ the mirror

    /**
     * Behind the glass is the same room the other way round, and in it whoever looks. As long as one looks at them they do as one does; let out of sight, they go back to what they were doing.
     * Their door stands open and the key lies on their table. One leads them to it, and they hand it through.
     */
    public static final class Mirror extends RoomKind {
        /** For how many ticks one may look away before one's reflection has had enough. */
        public static int PATIENCE = 26;
        private ReflectionEntity other;
        private ItemEntity key;
        private Lodger owner;
        private Vec3d home = Vec3d.ZERO;
        private int away, hands = -1, gone;

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            Room.Place o = this.room.spot("other"), k = this.room.spot("key"), d = this.room.spot("other_door");
            this.home = o.floor();
            this.other = this.room.spawn(HotelEntities.REFLECTION, this.home, 0.0F);
            this.key = new ItemEntity(this.room.world(), k.pos().getX() + 0.5, k.pos().getY() + 0.02, k.pos().getZ() + 0.5, Things.Key.of(this.room.exit.number), 0.0, 0.0, 0.0);
            this.key.setPickupDelayInfinite();
            this.key.setNeverDespawn();
            this.key.setNoGravity(true);
            this.room.world().spawnEntity(this.key);
            // theirs stands open, and says what ours says
            RoomDoor open = this.room.door(d.pos(), d.facing(), RoomDoor.Role.SIDE, this.room.exit.number);
            open.open();
            this.room.exit.locked = true;
        }

        @Override
        protected void entered(Lodger l, boolean first) {
            if (this.owner == null) {
                this.owner = l;
                this.other.setOwner(l.id);
            }
        }

        @Override
        protected void left(Lodger l) {
            if (l.player() != null && l.room != null && l.room.order > this.room.order) {
                Untrue.solved(l, "mirror");
            }
            if (l == this.owner) {
                this.owner = null;
            }
        }

        /** Whether this one has the reflection before their eyes, through the glass. */
        private boolean looks(Lodger l) {
            ServerPlayerEntity p = l.player();
            Vec3d d = this.other.getPos().add(0.0, 1.1, 0.0).subtract(p.getEyePos());
            return d.normalize().dotProduct(p.getRotationVec(1.0F)) > 0.72;
        }

        @Override
        protected void tick() {
            for (RoomDoor d : this.room.doors) {
                if (d.role == RoomDoor.Role.SIDE) {
                    // (it never shuts)
                    d.openFor = 0;
                }
            }
            if (this.owner == null || this.owner.player() == null || this.owner.room != this.room) {
                List<Lodger> all = this.room.here();
                this.owner = all.isEmpty() ? null : all.get(0);
                if (this.owner == null) {
                    return;
                }
                this.other.setOwner(this.owner.id);
            }
            if (this.gone > 0) {
                if (--this.gone == 0) {
                    this.other.refreshPositionAndAngles(this.home.x, this.home.y, this.home.z, 0.0F, 0.0F);
                }
                return;
            }
            if (this.hands >= 0) {
                this.hand();
                return;
            }
            if (this.looks(this.owner)) {
                if (!this.other.follows()) {
                    this.other.setFollows(true);
                    this.room.sound(this.other.getPos(), HotelSounds.MIRROR, SoundCategory.AMBIENT, 0.6F, 1.0F);
                }
                this.away = 0;
                this.other.step(new Vec3d(-this.owner.step.x, 0.0, this.owner.step.z), MathHelper.wrapDegrees(-this.owner.player().getYaw()));
            } else if (++this.away > PATIENCE) {
                // unobserved it goes back to where it was, looking out of its own door
                if (this.other.follows()) {
                    this.other.setFollows(false);
                }
                Vec3d d = this.home.subtract(this.other.getPos()).multiply(1.0, 0.0, 1.0);
                if (d.length() > 0.3) {
                    Vec3d s = d.normalize().multiply(0.12);
                    if (this.other.step(s, (float)(MathHelper.atan2(s.z, s.x) * 180.0 / Math.PI) - 90.0F) < 0.02) {
                        // round whatever is in its way
                        this.other.step(new Vec3d(s.z, 0.0, -s.x), this.other.getYaw());
                    }
                } else {
                    this.other.setYaw(0.0F);
                }
            }
            Vec3d at = this.other.getPos();
            if (this.key != null && this.key.isAlive() && at.squaredDistanceTo(this.key.getPos().add(0.0, -1.0, 0.0)) < 2.6) {
                this.key.discard();
                this.key = null;
                this.other.setKey(true);
                this.room.sound(at, HotelSounds.KEYS, SoundCategory.PLAYERS, 0.9F, 1.0F);
                this.hands = 0;
                return;
            }
            Room.Place door = this.room.spot("other_door");
            if (at.squaredDistanceTo(door.floor()) < 0.8) {
                // led too near to its own door, it takes its leave
                this.gone = 120;
                this.other.setFollows(false);
                this.other.setPosition(at.x, at.y - 40.0, at.z);
                this.room.sound(door.floor(), HotelSounds.DOOR_CLOSES, SoundCategory.BLOCKS, 0.7F, 1.0F);
                Tremble.fright(this.owner, 14.0F);
                this.owner.player().sendMessage(Text.translatable("message.dreamrift.hotel.reflection_left"), true);
            }
        }

        /** It comes to the glass, opposite of whoever it belongs to, and holds the key out to them, through it. */
        private void hand() {
            ServerPlayerEntity p = this.owner.player();
            Room.Place glass = this.room.spot("glass");
            Vec3d at = new Vec3d(glass.pos().getX() + 1.5, this.other.getY(), MathHelper.clamp(p.getZ(), this.room.at.getZ() + 2.5, this.room.at.getZ() + this.room.plan.sz - 2.5));
            Vec3d d = at.subtract(this.other.getPos()).multiply(1.0, 0.0, 1.0);
            if (this.hands < 200 && d.length() > 0.35) {
                this.hands++;
                this.other.noClip = this.hands > 60;
                Vec3d s = d.normalize().multiply(Math.min(0.16, d.length()));
                this.other.step(s, (float)(MathHelper.atan2(s.z, s.x) * 180.0 / Math.PI) - 90.0F);
                return;
            }
            this.other.setYaw(90.0F);
            this.hands = Math.max(this.hands, 200) + 1;
            if (this.hands == 222) {
                this.other.setKey(false);
                Vec3d out = new Vec3d(glass.pos().getX() - 0.35, this.other.getY() + 1.2, at.z);
                ItemEntity e = new ItemEntity(this.room.world(), out.x, out.y, out.z, Found.mark(Things.Key.of(this.room.exit.number), this.room.stay), -0.12, 0.08, 0.0);
                e.setPickupDelay(6);
                this.room.world().spawnEntity(e);
                this.room.sound(out, HotelSounds.MIRROR, SoundCategory.AMBIENT, 1.0F, 1.0F);
                this.room.sound(out, HotelSounds.FOUND, SoundCategory.PLAYERS, 0.6F, 1.0F);
            }
            if (this.hands > 260) {
                this.hands = -1;
                this.other.noClip = false;
                this.away = PATIENCE + 1;
            }
        }

        public ReflectionEntity other() {
            return this.other;
        }

        public boolean given() {
            return this.key == null && !this.other.held().isOf(HotelItems.KEY);
        }
    }

    // ------------------------------------------------------------------------------------------------ the ward

    /** Lights out. Somebody sleeps in every bed but one; the way on is shut till the Matron has been round, and she comes at once. */
    public static final class Ward extends RoomKind {
        /** When the lamps go out, when she is at the door, and for how long at most the way on stays shut. */
        public static int DARK = 50, COMES = 210, LAST = 1500;
        private MatronEntity matron;
        private int began = -1;
        private boolean over;
        private final List<BlockPos> beds = new ArrayList<>();

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            List<Room.Place> all = this.room.spots("bed");
            // (as many are left free as there are guests)
            int free = Math.max(1, this.room.stay.lodgers.size());
            java.util.Collections.shuffle(all, this.room.random);
            for (int i = 0; i < all.size(); i++) {
                Room.Place p = all.get(i);
                if (i < free && all.size() - i > 0) {
                    this.beds.add(p.pos());
                    continue;
                }
                OversleeperEntity e = this.room.spawn(HotelEntities.OVERSLEEPER, Vec3d.ofBottomCenter(p.pos()).add(0.0, 0.56, 0.0), 0.0F);
                e.asleep(OversleeperEntity.BED, p.facing(), true, true);
            }
        }

        @Override
        protected boolean opens(Lodger l, RoomDoor door) {
            if (!this.over && door == this.room.exit) {
                door.rattle();
                l.player().sendMessage(Text.translatable("message.dreamrift.hotel.lights_out"), true);
                return false;
            }
            return true;
        }

        @Override
        protected void tick() {
            if (this.began < 0) {
                for (Lodger l : this.room.here()) {
                    if (l.player().getZ() > this.room.at.getZ() + 2.6) {
                        this.began = this.room.age;
                    }
                }
                return;
            }
            int t = this.room.age - this.began;
            if (t == 1) {
                this.room.sound(Vec3d.ofBottomCenter(this.room.entrance()).add(0.0, 0.0, -6.0), HotelSounds.MATRON_KEYS_FAR, SoundCategory.HOSTILE, 1.2F, 1.0F);
                this.room.here().forEach(l -> l.player().sendMessage(Text.translatable("message.dreamrift.hotel.lights_out"), true));
            }
            if (t == DARK) {
                this.room.sound(this.room.space().getCenter(), HotelSounds.LAMP_CLICK, SoundCategory.BLOCKS, 0.9F, 0.8F);
                List<BlockPos> lamps = new ArrayList<>(this.room.lamps);
                for (int i = 0; i < lamps.size(); i++) {
                    // one night light is left
                    this.room.light(lamps.get(i), i == lamps.size() / 2);
                }
            }
            if (t > DARK && t < COMES && t % 46 == 0) {
                float k = (t - DARK) / (float)(COMES - DARK);
                this.room.sound(Vec3d.ofBottomCenter(this.room.entrance()).add(0.0, 0.0, -5.0 + k * 4.0), HotelSounds.MATRON_KEYS, SoundCategory.HOSTILE, 0.6F + k, 1.0F);
            }
            if (t == COMES) {
                this.matron = Staff.matron(this.room, false);
            }
            if (!this.over && (t > COMES && (this.matron == null || this.matron.isRemoved()) || t > LAST)) {
                this.over = true;
                this.room.light(true);
                this.room.exit.sound(HotelSounds.KEY_TURNS, 1.0F, 1.0F);
                this.room.here().forEach(l -> Hotel.grant(l.player(), "ward"));
            }
        }

        /** Where nobody lies. For checks. */
        public List<BlockPos> free() {
            return this.beds;
        }

        public boolean over() {
            return this.over;
        }
    }
}
