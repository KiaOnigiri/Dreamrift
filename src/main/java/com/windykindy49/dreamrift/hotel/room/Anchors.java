package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.FloorPlan;
import com.windykindy49.dreamrift.hotel.Found;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelScreens;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.RoomKind;
import com.windykindy49.dreamrift.hotel.Stay;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import com.windykindy49.dreamrift.hotel.entity.HotelCatEntity;
import com.windykindy49.dreamrift.hotel.entity.LiftmanEntity;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import com.windykindy49.dreamrift.hotel.waking.Bell;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** The lobby and the landings: the places where the hotel lets one be. */
public final class Anchors {
    private Anchors() {
    }

    /** Anywhere with a desk and the Porter behind it. */
    public abstract static class Desk extends RoomKind {
        /** Three rings within so many ticks are three rings in a row. */
        public static int IN_A_ROW = 100;
        /** For how long he will not speak to one who has rung three times in the lobby. */
        public static int AFFRONTED = 1200;
        protected PorterEntity porter;
        private final Map<UUID, int[]> rings = new HashMap<>();
        /** Who has greeted him, and when: whoever leaves it at one ring is thanked for it. */
        private final Map<UUID, Integer> greeted = new HashMap<>();
        private int shut;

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
            Room.Place p = this.room.spot("porter");
            if (p != null) {
                this.porter = this.room.spawn(HotelEntities.PORTER, p.floor(), p.facing().asRotation());
            }
            Room.Place l = this.room.spot("liftman");
            if (l != null) {
                LiftmanEntity e = this.room.spawn(HotelEntities.LIFTMAN, l.floor(), l.facing().asRotation());
                e.setBodyYaw(l.facing().asRotation());
            }
            HotelCatEntity.put(this.room, HotelCatEntity.SLEEPS);
        }

        @Override
        protected void entered(Lodger l, boolean first) {
            HotelNet.sky(l.player(), HotelNet.RAIN);
        }

        // ---- the bell

        @Override
        protected boolean used(Lodger l, BlockPos pos, BlockState st, BlockHitResult hit, Hand hand) {
            if (st.isOf(HotelBlocks.BELL)) {
                Bell.ring(this.room.world(), pos.toCenterPos(), l.player());
                this.rung(l);
                return true;
            }
            if (st.isOf(HotelBlocks.VENDING)) {
                HotelScreens.openMachine(l.player(), Furniture.Tall.base(st, pos));
                Hotel.learn(l.player(), "hotel_landing");
                return true;
            }
            if (st.isOf(HotelBlocks.LIFT_PANEL)) {
                this.lift(l.player());
                return true;
            }
            return false;
        }

        /** Whoever stands behind the desk; if the one who was put there is not there any more, whoever is there instead. */
        protected PorterEntity porter() {
            if (this.porter == null || !this.porter.isAlive()) {
                List<PorterEntity> there = this.room.world().getEntitiesByClass(PorterEntity.class, this.room.space(), PorterEntity::isAlive);
                this.porter = there.isEmpty() ? null : there.get(0);
            }
            return this.porter;
        }

        @Override
        protected void tick() {
            if (this.greeted.isEmpty() || this.room.age % 10 != 0) {
                return;
            }
            for (Lodger l : this.room.here()) {
                Integer at = this.greeted.get(l.id);
                ServerPlayerEntity p = l.player();
                if (at == null || this.room.stay.ticks - at < IN_A_ROW || p.currentScreenHandler != p.playerScreenHandler) {
                    continue;
                }
                this.greeted.remove(l.id);
                if (!l.thanked && this.porter() != null && p.squaredDistanceTo(this.porter()) < 64.0) {
                    // a coin over the desk, once a night
                    l.thanked = true;
                    this.porter.mood(PorterEntity.HANDS, 40);
                    this.porter.playSound(HotelSounds.PORTER_SPEAKS, 0.8F, 1.15F);
                    this.room.give(p, this.found(new ItemStack(HotelItems.TIP)));
                    p.playSound(HotelSounds.TIPS, SoundCategory.PLAYERS, 0.8F, 1.0F);
                    say(p, "polite");
                }
            }
        }

        /** Somebody has rung. Once is polite; twice he raises a finger; three times in a row is too much. */
        public void rung(Lodger l) {
            int[] r = this.rings.computeIfAbsent(l.id, k -> new int[2]);
            r[0] = this.room.stay.ticks - r[1] > IN_A_ROW ? 1 : r[0] + 1;
            r[1] = this.room.stay.ticks;
            ServerPlayerEntity p = l.player();
            HotelGuest g = l.guest();
            if (this.porter() == null) {
                return;
            }
            if (this.room.stay.ticks < this.shut) {
                this.porter.playSound(HotelSounds.PORTER_ANGRY, 0.7F, 1.1F);
                return;
            }
            if (r[0] == 1) {
                g.meet("bell");
                this.speak(p, this.porter);
            } else if (r[0] == 2) {
                this.greeted.remove(l.id);
                l.thanked = true;
                this.porter.mood(PorterEntity.WARNS, 60);
                this.porter.playSound(HotelSounds.PORTER_SPEAKS, 1.0F, 0.75F);
                p.closeHandledScreen();
                say(p, "twice");
            } else {
                r[0] = 0;
                p.closeHandledScreen();
                this.porter.mood(PorterEntity.AFFRONTED, AFFRONTED);
                this.porter.playSound(HotelSounds.PORTER_ANGRY, 1.2F, 1.0F);
                Hotel.grant(p, "rang_thrice");
                Tremble.fright(l, 10.0F);
                this.offended(l);
            }
        }

        /** What a third ring costs here. */
        protected void offended(Lodger l) {
            this.shut = this.room.stay.ticks + AFFRONTED;
            say(l.player(), "shut");
        }

        // ---- the Porter

        /** The Porter says something to a guest: a line in the chat, as anybody's. */
        public static void say(ServerPlayerEntity p, String line) {
            p.sendMessage(Text.translatable("chat.type.text", HotelEntities.PORTER.getName(), Text.translatable("hotel.dreamrift.porter." + line)), false);
        }

        public void speak(ServerPlayerEntity p, PorterEntity porter) {
            if (this.room.stay.ticks < this.shut) {
                porter.playSound(HotelSounds.PORTER_ANGRY, 0.7F, 1.1F);
                say(p, "shut");
                return;
            }
            HotelGuest g = HotelGuest.of(p);
            porter.playSound(HotelSounds.PORTER_SPEAKS, 1.0F, 1.0F);
            if (!g.known()) {
                // the first evening: he hands over a card, and the rules of the house
                g.setKnown();
                g.meet("lobby");
                porter.mood(PorterEntity.HANDS, 60);
                give(p, new ItemStack(HotelItems.CARD));
                give(p, new ItemStack(HotelItems.BOOKLET));
                say(p, "welcome");
                Hotel.learn(p, "hotel_card");
                Hotel.grant(p, "carded");
                return;
            }
            g.meet("lobby");
            porter.mood(PorterEntity.BOWS, 40);
            this.greeted.put(p.getUuid(), this.room.stay.ticks);
            HotelScreens.openDesk(p, this.room.number);
        }

        static void give(ServerPlayerEntity p, ItemStack s) {
            Found.keep(s);
            if (!p.getInventory().insertStack(s)) {
                p.dropItem(s, false);
            }
        }

        // ---- the lift

        public void lift(ServerPlayerEntity p) {
            Staff.met(p, "liftman");
            HotelScreens.openLift(p, this.room.number);
        }
    }

    /**
     * Rides to a landing one has been to, or to the lobby. The Liftman takes a tip for going where he is told; without one he goes where he likes,
     * which is anywhere he may.
     */
    public static void ride(ServerPlayerEntity p, int to, boolean paid) {
        Lodger l = Stay.lodger(p);
        if (l == null || l.room == null || l.room.lane != null || l.crossing()) {
            return;
        }
        int goal = to;
        if (!paid) {
            List<Integer> any = new ArrayList<>();
            for (int n = 0; n <= HotelGuest.of(p).landing(); n += 10) {
                if (n != l.room.number) {
                    any.add(n);
                }
            }
            if (any.isEmpty()) {
                return;
            }
            goal = any.get(p.getRandom().nextInt(any.size()));
        }
        Room there = l.stay.anchor(goal);
        Room.Place out = there.spot("lift_out");
        if (out == null) {
            return;
        }
        final int landing = goal;
        p.playSound(HotelSounds.LIFT_DOORS, SoundCategory.BLOCKS, 0.8F, 1.0F);
        p.playSound(HotelSounds.LIFT_MOVES, SoundCategory.BLOCKS, 0.8F, 1.0F);
        l.stay.carry(l, there, out.floor(), out.facing().asRotation(), HotelNet.DARK, 44, () -> {
            l.number = landing;
            p.playSound(HotelSounds.LIFT_DING, SoundCategory.BLOCKS, 0.9F, 1.0F);
            p.playSound(HotelSounds.LIFT_DOORS, SoundCategory.BLOCKS, 0.8F, 1.0F);
        });
    }

    // ------------------------------------------------------------------------------------------------ the lobby

    /** The musical box on the desk. Each hears its tune from the beginning, from where it stands. On the landings above the second it runs down: slower and lower from one to the next. */
    static final class MusicBox {
        private MusicBox() {
        }

        static void play(Room room, Map<UUID, Integer> hears, float pitch) {
            Room.Place box = room.spot("music");
            Vec3d at = box == null ? room.space().getCenter() : box.pos().toCenterPos();
            int whole = Math.round(Lobby.TUNE / pitch);
            for (Lodger l : room.here()) {
                if (hears.merge(l.id, 1, Integer::sum) % whole == 30) {
                    l.player().networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket(net.minecraft.registry.Registries.SOUND_EVENT.getEntry(HotelSounds.LOBBY_MUSIC),
                        SoundCategory.RECORDS, at.x, at.y, at.z, 2.2F, pitch, 0L));
                }
            }
        }

        static void stop(Lodger l, Map<UUID, Integer> hears) {
            hears.remove(l.id);
            ServerPlayerEntity p = l.player();
            if (p != null) {
                p.networkHandler.sendPacket(new StopSoundS2CPacket(HotelSounds.LOBBY_MUSIC.getId(), SoundCategory.RECORDS));
            }
        }
    }

    public static final class Lobby extends Desk {
        /** How long the lobby's tune lasts, in ticks. */
        public static final int TUNE = 1920;
        private final Map<UUID, Integer> hears = new HashMap<>();
        private int whale = 900;

        @Override
        protected void built() {
            super.built();
            Room.Place f = this.room.spot("front");
            if (f != null) {
                this.room.door(f.pos(), f.facing(), RoomDoor.Role.SIDE, "");
            }
        }

        @Override
        protected void entered(Lodger l, boolean first) {
            super.entered(l, first);
            this.hears.put(l.id, 0);
        }

        @Override
        protected void left(Lodger l) {
            MusicBox.stop(l, this.hears);
        }

        @Override
        protected void tick() {
            super.tick();
            // each hears the tune from its beginning, from where the box stands
            MusicBox.play(this.room, this.hears, 1.0F);
            for (Lodger l : this.room.here()) {
                if (this.hears.get(l.id) == 60 && !l.guest().known()) {
                    say(l.player(), "expected");
                    if (this.porter() != null) {
                        this.porter().mood(PorterEntity.BOWS, 60);
                    }
                }
            }
            // once in an evening something very large goes by behind the rain
            if (this.room.age == this.whale) {
                this.room.sound(this.room.space().getCenter(), HotelSounds.WHALE, SoundCategory.AMBIENT, 2.0F, 1.0F);
                this.room.here().forEach(l -> HotelNet.sky(l.player(), HotelNet.RAIN | 16));
                this.whale += 3600;
            }
            Room.Place f = this.room.spot("front");
            if (f != null) {
                for (Lodger l : this.room.here()) {
                    ServerPlayerEntity p = l.player();
                    RoomDoor d = this.room.doorAt(f.pos());
                    if (d != null && d.open && p.getBlockPos().equals(f.pos()) && !l.crossing()) {
                        // out of the front door, home
                        Hotel.checkOut(p);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ a landing

    public static final class Landing extends Desk {
        /** How much slower the box runs for every ten numbers. */
        public static final float SLOWS = 0.045F;
        private final Map<UUID, Integer> hears = new HashMap<>();

        @Override
        protected void entered(Lodger l, boolean first) {
            super.entered(l, first);
            l.guest().meet("landing");
            this.hears.put(l.id, 0);
        }

        @Override
        protected void left(Lodger l) {
            MusicBox.stop(l, this.hears);
        }

        @Override
        protected void tick() {
            super.tick();
            if (this.room.spot("music") != null) {
                MusicBox.play(this.room, this.hears, this.pitch());
            }
        }

        /** How fast the box runs here, of its whole speed. */
        public float pitch() {
            return Math.max(0.5F, 1.0F - SLOWS * this.room.number / 10.0F);
        }

        @Override
        protected void offended(Lodger l) {
            // the lift comes for whoever cannot wait, and takes them down
            ServerPlayerEntity p = l.player();
            say(p, "lift");
            p.playSound(HotelSounds.LIFT_DOORS, SoundCategory.BLOCKS, 0.8F, 1.0F);
            p.playSound(HotelSounds.LIFT_MOVES, SoundCategory.BLOCKS, 0.9F, 0.8F);
            l.stay.back(l, FloorPlan.back(this.room.number, Hotel.BELL_BACK), HotelNet.DARK, "lift", null);
        }

        @Override
        protected boolean opens(Lodger l, RoomDoor door) {
            if (door == this.room.exit && door.number.isEmpty()) {
                // the floor above is being made up
                l.player().sendMessage(Text.translatable("message.dreamrift.hotel.no_floor"), true);
            }
            return true;
        }
    }
}
