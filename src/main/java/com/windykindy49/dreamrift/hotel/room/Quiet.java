package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.Stash;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.block.Fittings;
import com.windykindy49.dreamrift.hotel.entity.HotelCatEntity;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.BlockState;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** Rooms where nothing is untrue, though in some of them something is going on. */
public final class Quiet {
    private Quiet() {
    }

    /** What hangs outside of the windows of a room, as its plan says. */
    static void sky(Room r, Lodger l) {
        String s = net.minecraft.util.JsonHelper.getString(r.plan.args, "sky", "rain");
        HotelNet.sky(l.player(), switch (s) {
            case "stars" -> HotelNet.STARS;
            case "rising" -> HotelNet.RISING;
            case "moon" -> HotelNet.MOON;
            case "none" -> HotelNet.NOTHING;
            default -> HotelNet.RAIN;
        });
    }

    /** One of these stands on every floor: tea, a fire, a blanket, and a cat asleep, which says all there is to say about the place. */
    public static final class Cozy extends RoomKind {
        @Override
        protected boolean safe() {
            return true;
        }

        @Override
        protected boolean visited() {
            return false;
        }

        @Override
        protected void built() {
            Room.Place c = this.room.spot("cat");
            if (c != null) {
                HotelCatEntity cat = this.room.spawn(HotelEntities.CAT, new Vec3d(c.pos().getX() + 0.5, c.pos().getY() + (c.arg().isEmpty() ? 0.0 : Double.parseDouble(c.arg())), c.pos().getZ() + 0.5), c.facing().asRotation());
                cat.state(HotelCatEntity.SLEEPS);
            }
        }

        @Override
        protected void entered(Lodger l, boolean first) {
            sky(this.room, l);
            Hotel.learn(l.player(), "hotel_cozy");
        }

        @Override
        protected void tick() {
            // the tea in this house does not run out
            if (this.room.age % 600 == 599) {
                for (Room.Place t : this.room.spots("tea")) {
                    BlockState st = this.room.world().getBlockState(t.pos());
                    if (st.getBlock() instanceof Fittings.TeaSet && !st.get(Fittings.TeaSet.FULL)) {
                        this.room.set(t.pos(), st.with(Fittings.TeaSet.FULL, true));
                    }
                }
            }
        }
    }

    /** A telephone rings in an empty room. The voice in it is one's own, and it knows where the key is. */
    public static final class Phone extends RoomKind {
        /** The last thing each player said to all, for their own voice to say again. */
        private static final Map<java.util.UUID, String> SAID = new HashMap<>();
        private int rings = -1;
        private boolean answered;

        public static void said(java.util.UUID who, String words) {
            SAID.put(who, words.length() > 60 ? words.substring(0, 60) : words);
            if (SAID.size() > 400) {
                SAID.clear();
            }
        }

        @Override
        protected void built() {
            this.room.wantsKey = true;
        }

        @Override
        protected void entered(Lodger l, boolean first) {
            sky(this.room, l);
        }

        @Override
        protected void tick() {
            Room.Place at = this.room.spot("phone");
            if (at == null || this.answered || this.room.age < 60) {
                return;
            }
            if (this.room.age % 60 == 0) {
                this.rings++;
                this.room.sound(at.pos().toCenterPos(), HotelSounds.PHONE_RINGS, SoundCategory.BLOCKS, 1.2F, 1.0F);
                if (this.rings > 2) {
                    Scares.fright(this.room, 2.0F);
                }
            }
        }

        @Override
        protected boolean used(Lodger l, BlockPos pos, BlockState st, BlockHitResult hit, Hand hand) {
            if (!st.isOf(HotelBlocks.PHONE)) {
                return false;
            }
            this.room.sound(pos.toCenterPos(), HotelSounds.PHONE_VOICE, SoundCategory.VOICE, 0.9F, 1.0F);
            if (!this.answered) {
                this.answered = true;
                l.guest().meet("phone");
                Tremble.fright(l, 12.0F);
                String own = SAID.get(l.id);
                l.player().sendMessage(own == null || Hotel.gentle() ? Text.translatable("hotel.dreamrift.phone.breath").formatted(Formatting.GRAY, Formatting.ITALIC)
                    : Text.translatable("hotel.dreamrift.phone.own", own).formatted(Formatting.GRAY, Formatting.ITALIC), false);
            }
            // then it says where to look, by the place's own name and side
            for (Stash s : this.room.stashes.values()) {
                if (s.hasKey()) {
                    String side = s.pos.getX() < pos.getX() ? "right" : s.pos.getX() > pos.getX() ? "left" : "behind";
                    l.player().sendMessage(Text.translatable("hotel.dreamrift.phone.key." + side, this.room.world().getBlockState(s.pos).getBlock().getName()).formatted(Formatting.GRAY, Formatting.ITALIC), false);
                    this.room.world().spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, s.pos.getX() + 0.5, s.pos.getY() + 0.8, s.pos.getZ() + 0.5, 6, 0.3, 0.2, 0.3, 0.0);
                    break;
                }
            }
            return true;
        }
    }

    /** A piano plays by itself, until somebody comes near it. Behind their back it goes on. */
    public static final class Player extends RoomKind {
        private static final int[] TUNE = {12, 15, 19, 15, 12, 15, 19, -1, 11, 14, 19, 14, 11, 14, 19, -1, 10, 14, 17, 14, 10, 14, 17, -1, 8, 12, 15, 12, 11, 14, 19, -1};
        private int note;

        @Override
        protected void entered(Lodger l, boolean first) {
            sky(this.room, l);
        }

        @Override
        protected void tick() {
            Room.Place at = this.room.spot("piano");
            if (at == null || this.room.age % 7 != 0) {
                return;
            }
            for (Lodger l : this.room.here()) {
                if (l.player().squaredDistanceTo(at.pos().toCenterPos()) < 12.0 && com.windykindy49.dreamrift.hotel.Unseen.sees(l.player(), new net.minecraft.util.math.Box(at.pos()))) {
                    if (this.note % 8 != 0) {
                        this.note = this.note / 8 * 8;
                    }
                    return;
                }
            }
            int k = TUNE[this.note++ % TUNE.length];
            if (k >= 0) {
                Fittings.Piano.play(this.room.world(), at.pos(), k, 0.8F);
            }
        }

        @Override
        protected boolean used(Lodger l, BlockPos pos, BlockState st, BlockHitResult hit, Hand hand) {
            return false;
        }
    }

    /** A corridor of doors. Somebody lives behind each of the others; knocked on, they knock back. */
    public static final class ManyDoors extends RoomKind {
        private int next = 90;

        @Override
        protected void built() {
            // numbers that are not the next one, out of order, as if somebody had hung them so
            int n = this.room.number;
            for (RoomDoor d : this.room.doors) {
                if (d.role == RoomDoor.Role.SHUT) {
                    int k;
                    do {
                        k = Math.max(1, n + (this.room.random.nextInt(25) - 12) * 3 + this.room.random.nextInt(3));
                    } while (Integer.toString(k).equals(this.room.exit.number) || k % 100 == 13);
                    d.number = Integer.toString(k);
                    d.glow = this.room.random.nextInt(3) == 0;
                }
            }
        }

        @Override
        protected void entered(Lodger l, boolean first) {
            sky(this.room, l);
        }

        @Override
        protected void tick() {
            if (this.room.age != this.next) {
                return;
            }
            this.next += 100 + this.room.random.nextInt(140);
            for (int i = 0; i < 6; i++) {
                RoomDoor d = this.room.doors.get(this.room.random.nextInt(this.room.doors.size()));
                if (d.role == RoomDoor.Role.SHUT) {
                    d.knock(2);
                    for (Lodger l : this.room.here()) {
                        if (l.player().squaredDistanceTo(d.middle()) < 9.0) {
                            Tremble.fright(l, 9.0F);
                        }
                    }
                    return;
                }
            }
        }

        @Override
        protected boolean opens(Lodger l, RoomDoor door) {
            if (door.role == RoomDoor.Role.SHUT) {
                door.sound(HotelSounds.DOOR_LOCKED, 0.7F, 1.0F);
                // whoever is in there answers in a moment, and the light under the door goes out
                if (door.glow && this.room.random.nextInt(2) == 0) {
                    door.knock(3);
                    door.glow = false;
                    door.show();
                    Tremble.fright(l, 8.0F);
                    return false;
                }
            }
            return true;
        }
    }
}
