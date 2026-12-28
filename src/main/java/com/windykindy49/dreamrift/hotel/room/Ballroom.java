package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.hotel.Found;
import com.windykindy49.dreamrift.hotel.GuestCards;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelParticles;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Master;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.RoomDoor;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.entity.DancerEntity;
import com.windykindy49.dreamrift.hotel.waking.Bell;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * The hundredth number. First a cloakroom with a desk and a lift, as on any landing; then the ballroom, round as a dial, with thirteen columns for its thirteen hours, and under its floor the same hall
 * once more, on its head. They dance there, softly, and in the middle of the floor stands a clock. Nothing begins till somebody rings.
 */
public final class Ballroom extends Anchors.Landing {
    /** How long the waltz of the hall lasts, in ticks. */
    public static final int WALTZ = 1248;
    private Fight fight;
    private final List<DancerEntity> couples = new ArrayList<>();
    private final Map<BlockPos, BlockState> gate = new HashMap<>();
    private final Set<UUID> inside = new HashSet<>(), armed = new HashSet<>();
    private boolean shut, hushed, done;
    private int waltz;

    /** While they fight nobody is safe here, and nothing is soothed. */
    @Override
    protected boolean safe() {
        return this.fight == null || !this.fight.on();
    }

    @Override
    protected void built() {
        super.built();
        // whoever comes back after he has been stopped finds him standing: the way on is open to those who have stopped him
        this.fight = new Fight(this, this.room);
        if (this.room.exit != null && this.room.stay.lodgers.values().stream().noneMatch(l -> l.player() != null && Master.beaten(com.windykindy49.dreamrift.core.DreamerState.of(l.player())))) {
            this.room.exit.number = "";
        }
        this.dancers();
    }

    private void dancers() {
        int i = 0;
        for (Room.Place c : this.room.spots("dance")) {
            String[] a = c.arg().split(",");
            double wide = java.lang.Double.parseDouble(a[0]), deep = java.lang.Double.parseDouble(a[1]);
            int n = Integer.parseInt(a[2]);
            for (int k = 0; k < n; k++) {
                DancerEntity d = this.room.spawn(HotelEntities.DANCER, c.floor(), 0.0F);
                d.dance(c.floor(), wide, deep, k * Math.PI * 2.0 / n, (i % 2 == 0 ? 0.1 : -0.1) / Math.max(wide, deep), i * 5 + k);
                this.couples.add(d);
            }
            i++;
        }
    }

    public Fight fight() {
        return this.fight;
    }

    @Override
    protected void entered(Lodger l, boolean first) {
        super.entered(l, first);
        HotelNet.sky(l.player(), HotelNet.STARS);
        this.waltz = 0;
    }

    @Override
    protected void left(Lodger l) {
        super.left(l);
        this.inside.remove(l.id);
    }

    @Override
    protected void closed() {
        if (this.fight != null) {
            this.fight.closed();
        }
        super.closed();
    }

    @Override
    protected void stands() {
        super.stands();
        if (this.fight != null && !this.fight.on()) {
            this.fight.idle();
        }
    }

    @Override
    protected void tick() {
        if (this.fight == null) {
            return;
        }
        if (!this.fight.on()) {
            super.tick();
            if (!this.fight.won()) {
                this.music();
            }
        }
        this.fight.tick();
        for (Lodger l : this.room.here()) {
            boolean in = this.fight.within(l.player().getPos());
            if (in != this.inside.contains(l.id) && !this.fight.on()) {
                // the hall sounds otherwise than the cloakroom before it
                HotelNet.place(l.player(), in ? "hall" : "landing");
                if (in) {
                    this.inside.add(l.id);
                    MusicOff.stop(l);
                    Hotel.learn(l.player(), "hotel_hall");
                } else {
                    this.inside.remove(l.id);
                }
            }
        }
    }

    /** The waltz: it is played for all of them together, from somewhere above. */
    private void music() {
        if (this.hushed || this.inside.isEmpty()) {
            return;
        }
        if (this.waltz-- <= 0) {
            this.waltz = WALTZ + 60;
            this.room.sound(this.fight.up.add(0.0, 9.0, 0.0), HotelSounds.WALTZ_HALL, SoundCategory.RECORDS, 2.4F, 1.0F);
        }
    }

    /** The little box on the desk of the cloakroom is not to be heard in here. */
    private static final class MusicOff {
        static void stop(Lodger l) {
            l.player().networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.StopSoundS2CPacket(HotelSounds.LOBBY_MUSIC.getId(), SoundCategory.RECORDS));
        }
    }

    @Override
    protected boolean used(Lodger l, BlockPos pos, BlockState st, BlockHitResult hit, Hand hand) {
        if (st.isOf(HotelBlocks.BELL) && this.fight != null && this.fight.within(pos.toCenterPos())) {
            // this one is not the Porter's
            Bell.ring(this.room.world(), pos.toCenterPos(), l.player());
            this.fight.asked(l.player());
            return true;
        }
        if (st.isOf(HotelBlocks.UMBRELLA_STAND)) {
            // canes that somebody has left, one for each
            if (this.armed.add(l.id)) {
                this.room.give(l.player(), this.found(new ItemStack(HotelItems.CANE)));
                this.room.sound(pos.toCenterPos(), HotelSounds.FOUND, SoundCategory.PLAYERS, 0.6F, 0.9F);
            }
            return true;
        }
        return super.used(l, pos, st, hit, hand);
    }

    // ------------------------------------------------------------------------------------------------ what the fight asks for

    /** They stop dancing and leave him the floor, and the hall falls silent. */
    void hush() {
        this.hushed = true;
        this.couples.removeIf(d -> d.isRemoved());
        Room.Place g = this.room.spot("gallery");
        if (g == null) {
            this.couples.forEach(d -> d.music(false));
        } else {
            // each to the place that is nearest by the way they stand: they look on from between the columns
            Vec3d m = g.floor();
            double r = java.lang.Double.parseDouble(g.arg());
            int n = this.couples.size();
            java.util.function.ToDoubleFunction<DancerEntity> way = d -> net.minecraft.util.math.MathHelper.atan2(d.getZ() - m.z, d.getX() - m.x);
            List<DancerEntity> all = new ArrayList<>(this.couples);
            all.sort(java.util.Comparator.comparingDouble(way));
            double first = n == 0 ? 0.0 : way.applyAsDouble(all.get(0));
            for (int i = 0; i < n; i++) {
                double a = first + i * Math.PI * 2.0 / n;
                all.get(i).leaves(m.add(Math.cos(a) * r, 0.0, Math.sin(a) * r), this.fight.up);
            }
        }
        for (Lodger l : this.room.here()) {
            l.player().networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.StopSoundS2CPacket(HotelSounds.WALTZ_HALL.getId(), SoundCategory.RECORDS));
        }
    }

    /** He is a clock again, and they dance on. */
    void again() {
        this.hushed = false;
        this.waltz = 40;
        this.couples.removeIf(d -> d.isRemoved());
        this.couples.forEach(d -> d.music(true));
        for (Lodger l : this.room.here()) {
            HotelNet.place(l.player(), this.fight != null && this.fight.within(l.player().getPos()) ? "hall" : "landing");
        }
    }

    /** Shuts the arch between the cloakroom and the hall with velvet, and opens it again. */
    void gate(boolean shut) {
        if (this.shut == shut) {
            return;
        }
        this.shut = shut;
        if (shut) {
            Room.Place a = this.room.spot("gate"), b = this.room.spot("gate_to");
            if (a == null || b == null) {
                return;
            }
            this.gate.clear();
            for (BlockPos p : BlockPos.iterate(a.pos(), b.pos())) {
                this.gate.put(p.toImmutable(), this.room.world().getBlockState(p));
                this.room.set(p, HotelBlocks.VELVET.getDefaultState());
            }
            this.room.sound(a.pos().toCenterPos(), HotelSounds.CURTAIN, SoundCategory.BLOCKS, 1.6F, 0.7F);
        } else {
            this.gate.forEach(this.room::set);
            this.gate.clear();
        }
    }

    /** He has been stopped: what comes of it, tick by tick. */
    void finale(int t, List<Lodger> guests) {
        Vec3d m = this.fight.up;
        if (t == 70) {
            // everybody who has ever overslept here has been signed out
            this.room.sound(m.add(0.0, 5.0, 0.0), HotelSounds.HALL_APPLAUSE, SoundCategory.AMBIENT, 2.0F, 1.0F);
            this.couples.removeIf(d -> d.isRemoved());
            this.couples.forEach(d -> d.music(true));
        }
        if (t == 90) {
            this.room.sound(m.add(0.0, 9.0, 0.0), HotelSounds.WALTZ_HALL, SoundCategory.RECORDS, 2.4F, 1.0F);
        }
        if (t == 100) {
            this.gate(false);
            this.rewards(guests);
        }
        if (t > 160 && t % 40 == 0 && !this.couples.isEmpty()) {
            // one after another they turn into lights, and go home
            DancerEntity d = this.couples.remove(this.room.random.nextInt(this.couples.size()));
            this.room.world().spawnParticles(HotelParticles.GUEST, d.getX(), d.getY() + 1.0, d.getZ(), 26, 0.4, 0.8, 0.4, 0.02);
            this.room.sound(d.getPos().add(0.0, 1.0, 0.0), HotelSounds.RIGHT, SoundCategory.AMBIENT, 0.8F, 1.1F + this.room.random.nextFloat() * 0.3F);
            d.discard();
        }
        if (t % 9 == 0 && t < 900) {
            double a = this.room.random.nextDouble() * Math.PI * 2.0, r = this.room.random.nextDouble() * this.fight.wide;
            this.room.world().spawnParticles(HotelParticles.GUEST, m.x + Math.cos(a) * r, m.y + 0.6, m.z + Math.sin(a) * r, 2, 0.3, 0.3, 0.3, 0.01);
        }
        if (t == 140) {
            for (Lodger l : this.room.here()) {
                HotelNet.place(l.player(), this.fight.within(l.player().getPos()) ? "hall" : "landing");
            }
        }
    }

    private void rewards(List<Lodger> guests) {
        if (this.done) {
            return;
        }
        this.done = true;
        for (Lodger l : guests) {
            ServerPlayerEntity p = l.player();
            HotelGuest g = l.guest();
            boolean first = !Master.beaten(com.windykindy49.dreamrift.core.DreamerState.of(p));
            Tremble.soothe(p, 100.0F);
            p.setHealth(p.getMaxHealth());
            if (first || !has(p)) {
                this.keep(p, new ItemStack(HotelItems.WATCH));
            }
            if (com.windykindy49.dreamrift.block.Keepsakes.due(com.windykindy49.dreamrift.core.DreamerState.of(p), "manager", p.getRandom())) {
                this.keep(p, new ItemStack(com.windykindy49.dreamrift.registry.ModItems.MANAGER_TROPHY));
            }
            this.keep(p, com.windykindy49.dreamrift.hotel.waking.Lodging.key(this.room.random));
            this.room.give(p, this.found(new ItemStack(HotelItems.TIP, 13)));
            this.keep(p, new ItemStack(com.windykindy49.dreamrift.registry.ModItems.DREAM, 13));
            GuestCards.earned(p, g, GuestCards.PERMANENT);
            g.meet("manager");
            Hotel.learn(p, "hotel_manager");
            Hotel.grant(p, "stopped");
            if (guests.size() == 1) {
                Hotel.grant(p, "stopped_alone");
            }
            // and last of all: whatever else there is to this listens there
            Master.beat(p);
        }
        RoomDoor out = this.room.exit;
        if (out != null) {
            if (out.number.isEmpty()) {
                out.number = this.room.stay.says(this.room);
            }
            out.glow = true;
            out.show();
            out.sound(HotelSounds.KEY_TURNS, 1.0F, 1.0F);
        }
    }

    /** Whether this guest is in the fight with him now. */
    public boolean fights(Lodger l) {
        return this.fight != null && this.fight.on() && this.fight.guests().contains(l.id);
    }

    /** Whether he has been stopped and what comes of it is still to be given: dawn waits for that. */
    public boolean owes() {
        return this.fight != null && this.fight.won() && !this.done && !this.room.here().isEmpty();
    }

    /** Whether they carry his watch, or have it in the cloakroom. */
    private static boolean has(ServerPlayerEntity p) {
        return p.getInventory().containsAny(Set.of(HotelItems.WATCH)) || HotelGuest.of(p).store().stream().anyMatch(s -> s.isOf(HotelItems.WATCH));
    }

    private void keep(ServerPlayerEntity p, ItemStack stack) {
        this.room.give(p, Found.keep(stack));
    }

    /** The whole of the hall, up and down. */
    Box space() {
        return this.room.space();
    }
}
