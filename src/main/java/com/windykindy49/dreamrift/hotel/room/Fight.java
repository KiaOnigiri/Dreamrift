package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.Folds;
import com.windykindy49.dreamrift.hotel.Found;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelParticles;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.Trace;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.block.HotelLamp;
import com.windykindy49.dreamrift.hotel.block.Late;
import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import com.windykindy49.dreamrift.hotel.entity.BillEntity;
import com.windykindy49.dreamrift.hotel.entity.CartEntity;
import com.windykindy49.dreamrift.hotel.entity.ClockHandEntity;
import com.windykindy49.dreamrift.hotel.entity.EchoEntity;
import com.windykindy49.dreamrift.hotel.entity.ManagerEntity;
import com.windykindy49.dreamrift.hotel.entity.MatronEntity;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The fight with the master of the house. Everything he does he does on the beat and in acts with a beginning that can be seen; every tick of it is taken down. When he puts his watch back, the last
 * five seconds go by once more: all stand where they stood, what was done to him is undone, and he does again what he did. Only the guests need not; in the place of each of them stands their echo, and
 * strikes when they struck. His case opens to three knocks within a second, and one hand cannot knock three times so fast.
 */
public final class Fight {
    /** Ticks from one stroke of the clock to the next, how much of the time he puts back, and how long he winds before. */
    public static final int PERIOD = 260, BACK = 100, TELL = 30;
    /** Within how many ticks how many knocks open the case, and how many ticks lie at least between two knocks of one hand. */
    public static int WITHIN = 20, KNOCKS = 3, ONE_HAND = 10;
    /** His life for one guest, and by how much of that it grows with every other. */
    public static float LIFE = 240.0F, MORE = 1.2F;
    /** For how long he keeps a hand on the door of his case when he has got up again, in ticks; twice as long if there is more than one to knock. While he needs that hand for something else, nobody holds the door. */
    public static int GUARDS = 100;
    /** For how long the case stands open in each of the three stages, and when he has been knocked down by one of his own. */
    public static int[] OPENS = {108, 92, 84};
    public static int FELLED = 96;
    /** The most and the least one blow takes from the pendulum: a guest with nothing but a cane is to get there too. */
    public static float MOST = 13.0F, LEAST = 1.0F;
    /** What he does to a guest, in halves of a heart: with the hand of his dial, by a ring in the floor, with the great hand, and what a fall through the floor costs. */
    public static float SWEEP = 6.0F, RING = 4.0F, HAND = 4.0F, FALL = 5.0F, CART = 6.0F, TUCK = 3.0F;
    /** Ticks from one count to the next in the last hour, and by how many an opened case puts it back. */
    public static int COUNT_EVERY = 96, PUT_BACK = 3;
    /** How far his arm reaches with the hand in it. */
    public static double REACH = 4.7;

    static final int TURNED = 0, DARK = 1, WET = 2, GLASS = 3;

    private static final class Throw {
        final Vec3d at, by;

        Throw(Vec3d at, Vec3d by) {
            this.at = at;
            this.by = by;
        }
    }

    /** Everything as it was in one tick. */
    private static final class Frame {
        double x, z, h;
        float yaw, hand, life;
        int act, since;
        final Map<UUID, Trace.Step> where = new HashMap<>();
        final Map<UUID, Float> health = new HashMap<>();
        final Set<UUID> landed = new HashSet<>();
        final List<Throw> bills = new ArrayList<>();
    }

    private static final class Ring {
        final Vec3d at;
        int t;
        final Set<UUID> hit = new HashSet<>();

        Ring(Vec3d at) {
            this.at = at;
        }

        double radius() {
            return 1.4 + this.t * 0.62;
        }
    }

    /** The echo of a guest: what they did in the five seconds that have been put back. */
    private static final class Ghost {
        final UUID owner;
        final List<Trace.Step> steps = new ArrayList<>();
        /** Where they stood as seen from him, and whether they struck his case. */
        final List<Vec3d> from = new ArrayList<>();
        final List<Boolean> landed = new ArrayList<>();
        EchoEntity e;
        int at;

        Ghost(UUID owner) {
            this.owner = owner;
        }
    }

    final Ballroom hall;
    final Room room;
    final ServerWorld world;
    /** The middle of the floor of the hall, and of its double that stands on its head; how far the floor goes, and how high it is. */
    final Vec3d up, down;
    final double wide, high;
    private final Random random;
    ManagerEntity boss, glass;
    private final Set<UUID> guests = new LinkedHashSet<>();
    private final Deque<Frame> tape = new ArrayDeque<>();
    private Frame now;
    private List<Frame> replay;
    private int replayed;
    private final List<Ghost> ghosts = new ArrayList<>();
    private final List<Ring> rings = new ArrayList<>();
    private final Map<Object, Integer> hands = new HashMap<>();
    private final List<Integer> knocks = new ArrayList<>();
    private final Map<UUID, Integer> swept = new HashMap<>();
    private float life, most;
    private int time, clock, strokes, stage, openFor, stands, sinceStep, lastChange, opened, backs, guards;
    private double x, z, h;
    private float yaw;
    // ---- the hall
    private boolean turned, dark, wet;
    private int next = -1, after = -1;
    private final Deque<BlockPos> lampsOut = new ArrayDeque<>(), lampsOn = new ArrayDeque<>(), fill = new ArrayDeque<>(), drain = new ArrayDeque<>();
    private final Map<Boolean, List<BlockPos>> ground = new HashMap<>();
    // ---- the staff
    private final List<String> called = new ArrayList<>();
    private Entity staff;
    private String comes = "";
    private int comesIn;
    private Vec3d from, to;
    // ---- the last hour
    private ClockHandEntity hand;
    private float angle;
    private int count = -1, countIn;
    private final List<Map<BlockPos, BlockState>> hours = new ArrayList<>();
    private final Set<Integer> gone = new HashSet<>();
    private final Deque<BlockPos> falls = new ArrayDeque<>();
    private final Deque<BlockPos> rises = new ArrayDeque<>();
    // ---- the great clocks, one under the ceiling and one in the floor of the hall that is turned over, and what they were last told; the tiles that shine, hour by hour
    private final List<BlockPos> dials = new ArrayList<>();
    private int[] dial = new int[0];
    private List<List<BlockPos>> tiles;
    private final Deque<List<BlockPos>> tilesTo = new ArrayDeque<>();
    private boolean tilesLit = true;
    /** 0 while he is but a clock; 1 while it goes on; 2 when he has been stopped; 3 when it is over and he has won. */
    private int state;
    private int ending;

    Fight(Ballroom hall, Room room) {
        this.hall = hall;
        this.room = room;
        this.world = room.world();
        this.random = new Random(room.seed * 31L + room.stay.ticks);
        Room.Place a = room.spot("hall"), b = room.spot("dome");
        this.up = a.floor();
        this.down = b == null ? a.floor() : b.floor();
        String[] s = a.arg().split(",");
        this.wide = java.lang.Double.parseDouble(s[0]);
        this.high = java.lang.Double.parseDouble(s[1]);
        for (BlockPos p : BlockPos.iterate(BlockPos.ofFloored(this.up.x, this.down.y - 4.0, this.up.z), BlockPos.ofFloored(this.up.x, this.up.y + this.high + 4.0, this.up.z))) {
            if (this.world.getBlockState(p).isOf(HotelBlocks.GREAT_CLOCK)) {
                this.dials.add(p.toImmutable());
            }
        }
        this.boss = room.spawn(HotelEntities.MANAGER, this.up, 180.0F);
        this.boss.fight = this;
        this.x = this.z = 0.0;
        this.yaw = 180.0F;
        this.boss.bar().setPercent(1.0F);
    }

    // ------------------------------------------------------------------------------------------------ for others

    /** Whether it goes on. */
    public boolean on() {
        return this.state == 1;
    }

    public boolean won() {
        return this.state == 2;
    }

    public ManagerEntity boss() {
        return this.boss;
    }

    public int stage() {
        return this.stage;
    }

    public float life() {
        return this.life;
    }

    public int count() {
        return this.count;
    }

    public int openings() {
        return this.opened;
    }

    /** How often time has been put back. */
    public int backs() {
        return this.backs;
    }

    public boolean repeats() {
        return this.replay != null;
    }

    /** Whether somebody falls for nothing just now. For checks. */
    public boolean softly(UUID who) {
        return this.soft.containsKey(who);
    }

    public int echoes() {
        return this.ghosts.size();
    }

    public boolean isTurned() {
        return this.turned;
    }

    public boolean isDark() {
        return this.dark;
    }

    public boolean isWet() {
        return this.wet;
    }

    public boolean mirrored() {
        return this.glass != null;
    }

    public Set<UUID> guests() {
        return this.guests;
    }

    public boolean shows(ServerPlayerEntity p) {
        return this.state == 1 && this.guests.contains(p.getUuid());
    }

    /** For checks: takes so much from him now; and has the hall change so at the next stroke. */
    public void hurry(float life, int change) {
        if (life > 0.0F) {
            this.life = Math.max(1.0F, this.life - life);
        }
        this.next = change;
        this.after = -1;
    }

    /** For checks: has him ring for this one of the staff now, and for nobody after. */
    public void send(String who) {
        this.called.clear();
        this.called.add(who);
        this.act(ManagerEntity.RINGS, 0);
    }

    /** For checks: a knock of whoever it be. */
    public void knocked(Object who) {
        this.knock(who, this.where().add(Vec3d.fromPolar(0.0F, this.yaw).multiply(2.0)));
    }

    /** For checks: who has been rung for. */
    public Entity staffed() {
        return this.staff;
    }

    /** For checks: how long it is since the last stroke. */
    public int clock() {
        return this.clock;
    }

    /** For checks: how many divisions of the dial are gone. */
    public int fell() {
        return this.gone.size();
    }

    /** The middle of the floor all stand on now. */
    private Vec3d middle() {
        return this.turned ? this.down : this.up;
    }

    /** Whether somebody is in the hall, and not in the cloakroom before it. */
    boolean within(Vec3d at) {
        double dx = at.x - this.up.x, dz = at.z - this.up.z;
        return dx * dx + dz * dz < (this.wide + 4.5) * (this.wide + 4.5) && at.y > this.down.y - 6.0 && at.y < this.up.y + this.high + 2.0;
    }

    private List<Lodger> fighters() {
        List<Lodger> out = new ArrayList<>();
        for (Lodger l : this.room.here()) {
            if (this.guests.contains(l.id)) {
                out.add(l);
            }
        }
        return out;
    }

    private void sound(Vec3d at, SoundEvent s, float volume, float pitch) {
        this.world.playSound(null, at.x, at.y, at.z, s, SoundCategory.HOSTILE, volume, pitch);
    }

    private Vec3d where() {
        Vec3d m = this.middle();
        return new Vec3d(m.x + this.x, m.y + this.h, m.z + this.z);
    }

    // ------------------------------------------------------------------------------------------------ the beginning

    /** Somebody lays a hand on him, or rings for him. */
    public void asked(ServerPlayerEntity p) {
        if (this.state != 0 || !this.within(p.getPos())) {
            return;
        }
        for (Lodger l : this.room.here()) {
            if (this.within(l.player().getPos()) && !l.player().isSpectator() && !l.crossing()) {
                this.guests.add(l.id);
            }
        }
        if (this.guests.isEmpty()) {
            return;
        }
        this.state = 1;
        this.time = this.clock = this.strokes = this.stage = 0;
        this.most = this.life = LIFE * (1.0F + MORE * (this.guests.size() - 1));
        this.hall.gate(true);
        this.boss.act(ManagerEntity.BOWS, 0);
        this.sound(this.boss.getPos(), HotelSounds.MANAGER_WAKES, 2.0F, 1.0F);
        for (Lodger l : this.fighters()) {
            this.boss.bar().addPlayer(l.player());
            Echoes.leave(l);
            HotelNet.place(l.player(), "still");
            Staff.met(l.player(), "manager");
        }
        this.hall.hush();
    }

    // ------------------------------------------------------------------------------------------------ the tick

    void tick() {
        this.soften();
        if (this.boss == null || this.boss.isRemoved()) {
            if (this.state < 2) {
                this.reset();
            }
            return;
        }
        if (this.state == 0) {
            this.boss.put(this.up, this.yaw);
            return;
        }
        this.time++;
        this.works();
        this.dials();
        if (this.state == 2) {
            this.finale();
            return;
        }
        this.gather();
        if (this.guests.isEmpty()) {
            this.reset();
            return;
        }
        this.now = new Frame();
        this.hurtNow.forEach(this.now.landed::add);
        this.hurtNow.clear();
        int act = this.boss.act();
        if (act == ManagerEntity.BOWS) {
            this.boss.on();
            this.turnTo(this.nearest(), 4.0F);
            if (this.boss.since() >= 64) {
                this.stand(16);
                this.fighters().forEach(l -> HotelNet.place(l.player(), "fight_1"));
            }
            this.place();
            return;
        }
        if (this.replay != null) {
            this.again();
        } else {
            this.boss.on();
            this.live();
        }
        if (!this.boss.open()) {
            // (while his case stands open time does not go on)
            this.clock++;
            this.hour();
            this.guards = Math.max(0, this.guards - 1);
        }
        this.boss.guards(this.guarded());
        this.place();
        this.ghostly();
        this.rings();
        this.great();
        this.staff();
        this.fallen();
        this.note();
        this.boss.bar().setPercent(MathHelper.clamp(this.life / this.most, 0.0F, 1.0F));
    }

    private final Set<UUID> hurtNow = new HashSet<>();
    /** Who is falling from what was the floor, and for how many ticks. It is as high as a house, but it is a dream, and he has not meant it so. */
    private final Map<UUID, Integer> soft = new HashMap<>();

    private void soften() {
        for (var it = this.soft.entrySet().iterator(); it.hasNext();) {
            Map.Entry<UUID, Integer> e = it.next();
            Lodger l = this.room.stay.lodgers.get(e.getKey());
            ServerPlayerEntity p = l == null ? null : l.player();
            if (p == null || e.getValue() > 8 && p.isOnGround() || e.getValue() > 120) {
                it.remove();
                continue;
            }
            e.setValue(e.getValue() + 1);
            p.fallDistance = 0.0F;
        }
    }

    /** Whoever is not in it any more is let go of. */
    private void gather() {
        for (UUID id : new ArrayList<>(this.guests)) {
            Lodger l = this.room.stay.lodgers.get(id);
            ServerPlayerEntity p = l == null ? null : l.player();
            if (p == null || l.room != null && l.room != this.room || !p.isAlive()) {
                this.guests.remove(id);
                for (Ghost g : this.ghosts) {
                    if (g.owner.equals(id) && g.e != null) {
                        g.e.fade();
                    }
                }
                this.ghosts.removeIf(g -> g.owner.equals(id));
                if (p != null) {
                    this.boss.bar().removePlayer(p);
                }
            } else if (!l.crossing() && !this.within(p.getPos()) && this.time % 10 == 0) {
                // out by a door that is shut: back in
                Folds.to(p, this.safe(this.middle().add(0.0, 0.0, -this.wide * 0.6)), 0.0F);
            }
        }
    }

    private void place() {
        Vec3d at = this.where();
        this.boss.put(at, this.yaw);
        if (this.state == 1) {
            // nobody stands in him: he is of oak
            for (Lodger l : this.fighters()) {
                ServerPlayerEntity p = l.player();
                double dx = p.getX() - at.x, dz = p.getZ() - at.z, d = Math.hypot(dx, dz);
                if (d < 1.12 && Math.abs(p.getY() - at.y) < 5.0 && !l.crossing()) {
                    double by = 0.05 + (1.12 - d) * 0.22;
                    p.addVelocity(d < 0.01 ? by : dx / d * by, 0.0, d < 0.01 ? 0.0 : dz / d * by);
                    p.velocityModified = true;
                }
            }
        }
        if (this.glass != null) {
            Vec3d m = this.middle();
            this.glass.put(new Vec3d(m.x - this.x, m.y + this.h, m.z + this.z), -this.yaw);
        }
    }

    private void act(int act, int from) {
        this.boss.act(act, from);
        if (this.glass != null) {
            this.glass.act(act, from);
        }
    }

    private Lodger nearest() {
        Vec3d at = this.where();
        return this.fighters().stream().filter(l -> !l.crossing()).min(Comparator.comparingDouble(l -> l.player().squaredDistanceTo(at))).orElse(null);
    }

    private void turnTo(Lodger l, float most) {
        if (l == null) {
            return;
        }
        Vec3d d = l.player().getPos().subtract(this.where());
        if (d.horizontalLengthSquared() > 0.01) {
            float to = (float)(MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F;
            this.yaw += MathHelper.clamp(MathHelper.wrapDegrees(to - this.yaw), -most, most);
        }
    }

    /** Shows whoever is nearest his back. */
    private void turnFrom(Lodger l, float most) {
        if (l != null) {
            Vec3d d = this.where().subtract(l.player().getPos());
            float to = (float)(MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F;
            this.yaw += MathHelper.clamp(MathHelper.wrapDegrees(to - this.yaw), -most, most);
        }
    }

    private double distance(Lodger l) {
        return l == null ? 1.0E6 : Math.hypot(l.player().getX() - this.where().x, l.player().getZ() - this.where().z);
    }

    private void stand(int ticks) {
        this.stands = ticks;
        this.act(this.stage == 2 ? ManagerEntity.COUNTS : ManagerEntity.STANDS, 0);
    }

    // ------------------------------------------------------------------------------------------------ what he does

    /** How long each of his acts lasts, in ticks. */
    private int length(int act) {
        return switch (act) {
            case ManagerEntity.STEPS -> ManagerEntity.BEAT;
            case ManagerEntity.SWEEPS -> 30;
            case ManagerEntity.STAMPS -> 36;
            case ManagerEntity.BILLS -> 36;
            case ManagerEntity.RINGS -> 30;
            case ManagerEntity.WINDS -> TELL;
            case ManagerEntity.RISES -> 20;
            case ManagerEntity.FALLS -> 40;
            default -> this.stands;
        };
    }

    private void live() {
        int act = this.boss.act(), t = this.boss.since();
        Lodger l = this.nearest();
        switch (act) {
            case ManagerEntity.OPEN -> {
                if (t >= this.openFor) {
                    this.shut();
                }
                return;
            }
            case ManagerEntity.STANDS, ManagerEntity.COUNTS -> {
                if (this.aside > 0) {
                    this.aside--;
                    this.turnFrom(l, 12.0F);
                } else {
                    this.turnTo(l, 6.0F);
                }
            }
            case ManagerEntity.STEPS -> {
                if (t <= 6 && l != null) {
                    // forward by a step, on the beat, and then he is still
                    this.turnTo(l, 14.0F);
                    double by = Math.min(this.stage == 0 ? 0.30 : 0.36, Math.max(0.0, this.distance(l) - 2.6));
                    Vec3d f = Vec3d.fromPolar(0.0F, this.yaw);
                    this.x += f.x * by;
                    this.z += f.z * by;
                    this.keep();
                }
                this.h = t < 6 ? Math.sin(t / 6.0 * Math.PI) * 0.32 : 0.0;
            }
            case ManagerEntity.SWEEPS -> {
                if (t < 15) {
                    this.turnTo(l, 7.0F);
                }
            }
            case ManagerEntity.STAMPS -> this.h = t >= 11 && t < 19 ? Math.sin((t - 11) / 8.0 * Math.PI) * 1.7 : 0.0;
            case ManagerEntity.BILLS -> {
                this.turnTo(l, 8.0F);
                if ((t == 14 || t == 20 || t == 26) && l != null) {
                    Vec3d from = this.where().add(0.0, 2.6, 0.0).add(Vec3d.fromPolar(0.0F, this.yaw).multiply(1.4));
                    Vec3d aim = l.player().getPos().add(0.0, 1.0, 0.0).add(l.step.multiply(1.0, 0.0, 1.0).multiply(5.0)).subtract(from).normalize();
                    int fan = this.stage == 0 ? 1 : this.stage == 1 ? 3 : 5;
                    for (int i = 0; i < fan; i++) {
                        double a = (i - (fan - 1) / 2.0) * 0.26;
                        this.now.bills.add(new Throw(from, new Vec3d(aim.x * Math.cos(a) - aim.z * Math.sin(a), aim.y, aim.x * Math.sin(a) + aim.z * Math.cos(a)).multiply(0.52)));
                    }
                }
            }
            case ManagerEntity.WINDS -> {
                // (whoever has broken in on him at it once finds only oak the next time, unless another stands on his other side)
                if (this.shy) {
                    this.turnFrom(l, 11.0F);
                } else {
                    this.turnTo(l, 5.0F);
                }
            }
            case ManagerEntity.FALLS -> {
                double was = this.h;
                this.h = Math.max(0.0, this.h - Math.min(1.6, 0.045 * t));
                if (was > 0.0 && this.h <= 0.0) {
                    this.sound(this.where(), HotelSounds.MANAGER_STAMPS, 1.8F, 0.85F);
                    this.world.spawnParticles(ParticleTypes.CLOUD, this.where().x, this.middle().y + 0.1, this.where().z, 18, 1.0, 0.05, 1.0, 0.02);
                }
            }
            default -> {
            }
        }
        this.perform(act, t);
        if (t >= this.length(act)) {
            if (act == ManagerEntity.WINDS) {
                this.back();
                return;
            }
            if (act == ManagerEntity.RINGS) {
                this.call();
                this.stand(comesIn(this.comes));
                return;
            }
            this.decide(l);
        }
    }

    /** He folds his hands behind his back and waits what comes of it. */
    private static int comesIn(String who) {
        return who.equals("cart") ? 104 : 46;
    }

    /** What comes of an act at one of its ticks, whether it is done for the first time or again. */
    private void perform(int act, int t) {
        Vec3d at = this.where();
        switch (act) {
            case ManagerEntity.STEPS -> {
                if (t == 6) {
                    this.sound(at, HotelSounds.MANAGER_STEPS, 1.2F, (this.sinceStep++ & 1) == 0 ? 1.0F : 0.88F);
                }
            }
            case ManagerEntity.SWEEPS -> {
                if (t == 1) {
                    this.sound(at, HotelSounds.MANAGER_RAISES, 1.4F, 1.0F);
                }
                if (t == 16) {
                    this.sound(at, HotelSounds.MANAGER_SWEEPS, 1.6F, 1.0F);
                    for (Lodger l : this.fighters()) {
                        ServerPlayerEntity p = l.player();
                        Vec3d d = p.getPos().subtract(at);
                        // half round him, from the floor to over a man's head; close behind him one is out of it
                        if (d.horizontalLength() < REACH && Math.abs(d.y) < 3.0 && d.multiply(1.0, 0.0, 1.0).normalize().dotProduct(Vec3d.fromPolar(0.0F, this.yaw)) > -0.25) {
                            this.hurt(l, SWEEP, d, 0.75);
                        }
                    }
                }
            }
            case ManagerEntity.STAMPS -> {
                if (t == 2) {
                    this.sound(at, HotelSounds.MANAGER_RAISES, 1.2F, 0.75F);
                }
                if (t == 19) {
                    this.sound(at, HotelSounds.MANAGER_STAMPS, 2.0F, 1.0F);
                    this.rings.add(new Ring(new Vec3d(at.x, this.middle().y, at.z)));
                    this.world.spawnParticles(ParticleTypes.CLOUD, at.x, this.middle().y + 0.1, at.z, 18, 1.0, 0.05, 1.0, 0.02);
                }
            }
            case ManagerEntity.RINGS -> {
                if (t == 8 || t == 15 || t == 22) {
                    this.sound(at.add(0.0, 3.0, 0.0), HotelSounds.MANAGER_RINGS, 1.6F, 1.0F);
                }
            }
            case ManagerEntity.WINDS -> {
                if (t == 1) {
                    this.sound(at, HotelSounds.MANAGER_WINDS, 1.8F, 1.0F);
                }
            }
            default -> {
            }
        }
        for (Throw b : this.now.bills) {
            BillEntity e = HotelEntities.BILL.create(this.world);
            if (e != null) {
                e.refreshPositionAndAngles(b.at.x, b.at.y, b.at.z, 0.0F, 0.0F);
                this.world.spawnEntity(e.thrown(b.by));
            }
        }
        if (!this.now.bills.isEmpty()) {
            this.sound(at.add(0.0, 2.6, 0.0), HotelSounds.BILL_THROWN, 1.0F, 1.0F);
        }
    }

    private void hurt(Lodger l, float by, Vec3d away, double push) {
        ServerPlayerEntity p = l.player();
        if (p.isCreative() || p.isSpectator() || l.crossing()) {
            return;
        }
        Tremble.fright(l, 7.0F);
        p.damage(p.getDamageSources().mobAttack(this.boss), Hotel.gentle() ? by * 0.6F : by);
        Vec3d d = away.multiply(1.0, 0.0, 1.0);
        d = d.lengthSquared() < 1.0E-4 ? Vec3d.fromPolar(0.0F, this.yaw) : d.normalize();
        p.setVelocity(d.x * push, 0.32, d.z * push);
        p.velocityModified = true;
    }

    /** He does not leave the floor, nor go into a wall. */
    private void keep() {
        double r = Math.hypot(this.x, this.z), most = this.wide - 2.2;
        if (r > most) {
            this.x *= most / r;
            this.z *= most / r;
        }
    }

    /** What next. */
    private void decide(Lodger l) {
        this.h = 0.0;
        // the watch: not before the last change of the hall is far enough behind, and early enough for all of it to go by again before the next
        int earliest = this.lastChange + BACK - TELL + 2, latest = PERIOD - BACK - TELL - 2;
        boolean winds = this.stage > 0 || this.strokes % 2 == 0;
        // (if he has to turn away first and there is no time left for that, then not this time)
        winds &= !this.shy || this.turnedAway || this.clock + TURNS <= latest;
        if (winds && this.wound != this.strokes && this.clock <= latest && this.staff == null && this.comes.isEmpty() && this.tape.size() >= BACK) {
            if (this.clock >= earliest) {
                if (this.shy && !this.turnedAway) {
                    // first of all, and with his hand on the door
                    this.turnedAway = true;
                    this.aside = TURNS;
                    this.guards = Math.max(this.guards, TURNS + 2);
                    this.stand(TURNS);
                    return;
                }
                this.turnedAway = false;
                this.wound = this.strokes;
                this.act(ManagerEntity.WINDS, 0);
                return;
            }
            if (this.clock > earliest - 34) {
                this.stand(earliest - this.clock);
                return;
            }
        }
        if (this.stage == 0 && this.strokes % 2 == 1 && this.rang != this.strokes && this.clock > 34 && this.clock < 90) {
            this.rang = this.strokes;
            this.act(ManagerEntity.RINGS, 0);
            return;
        }
        int last = this.boss.act();
        if (last != ManagerEntity.STANDS && last != ManagerEntity.COUNTS && last != ManagerEntity.STEPS) {
            // after everything he does there is a moment in which he does nothing
            this.stand(this.stage == 0 ? 20 : this.stage == 1 ? 12 : 14);
            return;
        }
        double d = this.distance(l);
        int k = this.random.nextInt(100);
        if (this.stage < 2 && d > REACH - 0.8 && this.steps < (d > 9.0 ? 3 : 4) && k < 78) {
            this.steps++;
            this.act(ManagerEntity.STEPS, 0);
            return;
        }
        this.steps = 0;
        if (d < REACH + 0.4 && k < 58) {
            this.act(ManagerEntity.SWEEPS, 0);
        } else if (k < 76 || d < 4.0 || this.guards > GUARDS) {
            // (among several he does not take his hand off the door for a bill till he has had time to take out his watch)
            this.act(ManagerEntity.STAMPS, 0);
        } else {
            this.act(ManagerEntity.BILLS, 0);
        }
    }

    private int steps, wound = -1, rang = -1;
    /** How long it takes him to turn his back on somebody; for how long he goes on doing so; and whether he has done it. */
    private static final int TURNS = 16;
    private int aside;
    private boolean turnedAway;
    /** Whether he was opened the last time he was at his watch, and has not had it wound since. */
    private boolean shy;

    /** For checks: whether he will turn his back when he winds his watch. */
    public boolean shy() {
        return this.shy;
    }

    // ------------------------------------------------------------------------------------------------ time put back

    /** Every tick is taken down. */
    private void note() {
        Frame f = this.now;
        f.x = this.x;
        f.z = this.z;
        f.h = this.h;
        f.yaw = this.yaw;
        f.act = this.boss.act();
        f.since = this.boss.since();
        f.life = this.life;
        f.hand = this.angle;
        for (Lodger l : this.fighters()) {
            Trace.Step s = l.trace.ago(0);
            if (s != null && !l.crossing()) {
                Trace.Step c = l.trace.last(1).get(0);
                f.where.put(l.id, c);
                f.health.put(l.id, l.player().getHealth());
            }
        }
        this.tape.addLast(f);
        while (this.tape.size() > BACK) {
            this.tape.removeFirst();
        }
    }

    /** All stand where they stood five seconds ago. */
    private void back() {
        if (this.tape.size() < BACK) {
            this.stand(10);
            return;
        }
        this.backs++;
        this.shy = false;
        List<Frame> all = new ArrayList<>(this.tape);
        Frame was = all.get(0);
        this.sound(this.middle().add(0.0, 3.0, 0.0), HotelSounds.MANAGER_TURNS_BACK, 3.0F, 1.0F);
        this.rings.clear();
        this.bills();
        this.life = Math.min(this.most * (3 - this.stage) / 3.0F, was.life);
        if (this.stage < 1) {
            // at the reception everybody has one echo, and the last one goes when the next one comes
            this.ghosts.forEach(g -> {
                if (g.e != null) {
                    g.e.fade();
                }
            });
            this.ghosts.clear();
        }
        for (Lodger l : this.fighters()) {
            Trace.Step s = was.where.get(l.id);
            if (s == null || l.crossing()) {
                continue;
            }
            Ghost g = new Ghost(l.id);
            for (Frame f : all) {
                Trace.Step at = f.where.get(l.id);
                at = at == null ? g.steps.isEmpty() ? s : g.steps.get(g.steps.size() - 1) : at;
                g.steps.add(at);
                g.from.add(new Vec3d(at.x - this.middle().x - f.x, at.y - this.middle().y, at.z - this.middle().z - f.z));
                g.landed.add(f.landed.contains(l.id));
            }
            List<Ghost> mine = new ArrayList<>(this.ghosts);
            mine.removeIf(o -> !o.owner.equals(l.id));
            if (mine.size() >= 3) {
                if (mine.get(0).e != null) {
                    mine.get(0).e.fade();
                }
                this.ghosts.remove(mine.get(0));
            }
            this.ghosts.add(g);
            ServerPlayerEntity p = l.player();
            HotelNet.time(p, true);
            Folds.to(p, this.safe(s.pos()), s.yaw);
            p.setVelocity(Vec3d.ZERO);
            p.velocityModified = true;
            l.was = p.getPos();
            // what was done to them in those seconds is undone as well
            p.setHealth(Math.max(p.getHealth(), Math.min(p.getMaxHealth(), was.health.getOrDefault(l.id, 0.0F))));
            Hotel.grant(p, "put_back");
        }
        for (Ghost g : this.ghosts) {
            g.at = 0;
        }
        this.replay = all;
        this.replayed = 0;
        this.boss.back(true);
        if (this.glass != null) {
            this.glass.back(true);
        }
        this.again();
    }

    /** He does again what he did. */
    private void again() {
        Frame f = this.replay.get(this.replayed++);
        this.x = f.x;
        this.z = f.z;
        this.h = f.h;
        this.yaw = f.yaw;
        this.angle = f.hand;
        if (this.boss.act() != f.act || this.boss.since() + 1 != f.since) {
            this.act(f.act, f.since);
        } else {
            this.boss.on();
        }
        this.now.bills.addAll(f.bills);
        this.perform(f.act, f.since);
        if (this.replayed >= this.replay.size()) {
            this.replay = null;
            this.boss.back(false);
            if (this.glass != null) {
                this.glass.back(false);
            }
            // (what he did last was to wind his watch; that he does not do again)
            this.stand(10);
        }
    }

    private void bills() {
        BillEntity.clear(this.world, new Box(this.up, this.up).expand(this.wide + 6.0, this.high * 2.0 + 6.0, this.wide + 6.0));
    }

    private void ghostly() {
        for (Ghost g : new ArrayList<>(this.ghosts)) {
            Vec3d m = this.middle();
            int i = Math.min(g.at, g.steps.size() - 1);
            Trace.Step s = g.steps.get(i);
            Vec3d d = g.from.get(i);
            Vec3d at = new Vec3d(m.x + this.x + d.x, m.y + Math.max(0.0, d.y), m.z + this.z + d.z);
            if (g.e == null || g.e.isRemoved()) {
                g.e = this.room.spawn(HotelEntities.ECHO, at, s.yaw).as(g.owner, EchoEntity.ECHO);
            }
            g.e.go(at, s.yaw, s.pitch, s.how);
            g.e.hold(s.hand);
            if (g.at >= g.steps.size()) {
                // it has done what it had to do; it waits for the next time, or thins out
                if (this.stage < 1) {
                    g.e.fade();
                    this.ghosts.remove(g);
                }
                continue;
            }
            if (s.is(Trace.STRIKES)) {
                g.e.strike();
            }
            if (g.landed.get(i) && Math.hypot(d.x, d.z) < 6.5) {
                g.e.strike();
                this.knock(g, at);
            }
            g.at++;
        }
    }

    // ------------------------------------------------------------------------------------------------ the case and the pendulum

    /** A guest has struck him, or his image in the glass. */
    public void struck(ManagerEntity whom, ServerPlayerEntity p, DamageSource source, float amount) {
        if (this.state == 0) {
            this.asked(p);
            return;
        }
        if (this.state != 1 || !this.guests.contains(p.getUuid())) {
            return;
        }
        if (whom.glass()) {
            this.sound(p.getEyePos().add(p.getRotationVector()), HotelSounds.MIRROR, 1.0F, 1.3F);
            return;
        }
        Vec3d from = source.getSource() == null || source.getSource() == p ? p.getPos() : source.getSource().getPos();
        if (this.boss.open()) {
            if (this.boss.before(from)) {
                this.hit(p, source, amount);
            } else {
                this.sound(this.where().add(0.0, 1.5, 0.0), HotelSounds.MANAGER_KNOCKED, 0.8F, 0.6F);
            }
            return;
        }
        this.hurtNow.add(p.getUuid());
        this.knock(p.getUuid(), from);
    }

    /** Whether his hand lies on the door now: then it stays shut, whoever knocks. */
    public boolean guarded() {
        int act = this.boss.act();
        // (to throw his bills, to ring and to wind his watch he needs it)
        return this.guards > 0 && this.replay == null && (act == ManagerEntity.STANDS || act == ManagerEntity.STEPS || act == ManagerEntity.SWEEPS || act == ManagerEntity.STAMPS || act == ManagerEntity.COUNTS);
    }

    private void knock(Object who, Vec3d from) {
        int act = this.boss.act();
        if (act == ManagerEntity.OPEN || act == ManagerEntity.RISES || act == ManagerEntity.BOWS || act == ManagerEntity.STOPS) {
            return;
        }
        Integer last = this.hands.get(who);
        if (last != null && this.time - last < ONE_HAND) {
            return;
        }
        this.hands.put(who, this.time);
        // (his hand is on it; or it was his back, and the door is on his other side)
        if (this.guarded() || !this.boss.before(from)) {
            this.sound(this.where().add(0.0, 2.0, 0.0), HotelSounds.MANAGER_KNOCKED, 0.9F, 0.55F);
            return;
        }
        this.knocks.add(this.time);
        this.knocks.removeIf(k -> this.time - k >= WITHIN);
        int n = Math.min(KNOCKS, this.knocks.size());
        this.boss.knocked(n);
        Vec3d at = this.where().add(0.0, 2.0, 0.0);
        this.sound(at, HotelSounds.MANAGER_KNOCKED, 1.3F, 0.84F + n * 0.16F);
        Vec3d d = from.subtract(this.where()).multiply(1.0, 0.0, 1.0).normalize().multiply(0.95);
        this.world.spawnParticles(HotelParticles.BRASS, at.x + d.x, at.y - 0.3, at.z + d.z, 3 + n * 2, 0.15, 0.3, 0.15, 0.06);
        if (n >= KNOCKS) {
            this.open(OPENS[Math.min(2, this.stage)]);
        }
    }

    /** One of his own has run into him, or somebody has knocked in time: the case flies open. */
    void open(int ticks) {
        if (this.state != 1 || this.boss.open()) {
            return;
        }
        this.replay = null;
        this.shy |= this.boss.act() == ManagerEntity.WINDS;
        this.turnedAway = false;
        this.aside = 0;
        this.boss.back(false);
        this.knocks.clear();
        this.hands.clear();
        this.rings.clear();
        this.opened++;
        this.openFor = ticks;
        this.h = 0.0;
        this.act(ManagerEntity.OPEN, 0);
        this.sound(this.where().add(0.0, 2.0, 0.0), HotelSounds.MANAGER_OPENS, 2.0F, 1.0F);
        if (this.stage == 2) {
            for (int i = 0; i < PUT_BACK && this.count < 13; i++) {
                this.hourBack();
            }
            this.countIn = COUNT_EVERY;
        }
        // small change falls out of him
        Vec3d at = this.where().add(Vec3d.fromPolar(0.0F, this.yaw).multiply(1.3));
        ItemEntity tip = new ItemEntity(this.world, at.x, at.y + 1.6, at.z, Found.mark(new ItemStack(HotelItems.TIP), this.room.stay), this.random.nextGaussian() * 0.05, 0.2, this.random.nextGaussian() * 0.05);
        tip.setPickupDelay(10);
        this.world.spawnEntity(tip);
        this.fighters().forEach(l -> Hotel.grant(l.player(), "case_open"));
    }

    /** By one of the staff. */
    public void felled() {
        if (this.state == 1 && !this.boss.open()) {
            this.sound(this.where(), HotelSounds.MANAGER_STAMPS, 1.6F, 0.8F);
            this.fighters().forEach(l -> Hotel.grant(l.player(), "own_staff"));
            this.open(FELLED);
        }
    }

    private void hit(ServerPlayerEntity p, DamageSource source, float amount) {
        float by = MathHelper.clamp(amount, LEAST, MOST), floor = this.most * (2 - this.stage) / 3.0F;
        this.life = Math.max(floor, this.life - by);
        this.world.sendEntityDamage(this.boss, source);
        Vec3d at = this.where().add(Vec3d.fromPolar(0.0F, this.yaw).multiply(1.2)).add(0.0, 1.5, 0.0);
        this.sound(at, HotelSounds.MANAGER_HURT, 1.4F, 0.9F + 0.35F * this.life / this.most);
        this.world.spawnParticles(HotelParticles.BRASS, at.x, at.y, at.z, 6, 0.25, 0.4, 0.25, 0.09);
        if (this.life <= floor + 0.01F) {
            if (this.stage == 2) {
                this.stop();
            } else {
                this.stage++;
                this.boss.stage(this.stage);
                this.sound(this.middle().add(0.0, 4.0, 0.0), HotelSounds.MANAGER_STRIKES, 2.6F, 0.8F);
                this.shut();
                this.fighters().forEach(l -> HotelNet.place(l.player(), this.stage == 1 ? "fight_2" : "fight_3"));
                if (this.stage == 2) {
                    this.lastHour();
                }
            }
        }
    }

    private void shut() {
        this.act(ManagerEntity.RISES, 0);
        this.guards = GUARDS * (this.guests.size() > 1 ? 2 : 1) + this.length(ManagerEntity.RISES);
        this.sound(this.where().add(0.0, 2.0, 0.0), HotelSounds.MANAGER_SHUTS, 1.5F, 1.0F);
        // (he does not put back at once what has just been done to him: only what was done to him last)
        this.tape.clear();
        if (this.stage > 0) {
            this.wound = -1;
        }
        // the clock has stood still, and he is late: no stroke before he is up again
        this.clock = Math.min(this.clock, PERIOD - 50);
    }

    // ------------------------------------------------------------------------------------------------ rings in the floor, and the great hand

    private void rings() {
        double y = this.middle().y;
        for (Ring r : new ArrayList<>(this.rings)) {
            r.t++;
            double rad = r.radius();
            if (rad > this.wide * 1.7 || this.turned != r.at.y < (this.up.y + this.down.y) / 2.0) {
                this.rings.remove(r);
                continue;
            }
            int n = (int)(rad * 5.0);
            for (int i = r.t % 2; i < n; i += 2) {
                double a = i * Math.PI * 2.0 / n, px = r.at.x + Math.cos(a) * rad, pz = r.at.z + Math.sin(a) * rad;
                if (Math.hypot(px - this.up.x, pz - this.up.z) < this.wide) {
                    this.world.spawnParticles(HotelParticles.BRASS, px, y + 0.08, pz, 1, 0.03, 0.02, 0.03, 0.02);
                }
            }
            for (Lodger l : this.fighters()) {
                ServerPlayerEntity p = l.player();
                double d = Math.hypot(p.getX() - r.at.x, p.getZ() - r.at.z);
                if (Math.abs(d - rad) < 0.55 && p.getY() - y < 0.45 && p.getY() - y > -1.0 && r.hit.add(l.id)) {
                    this.hurt(l, RING, p.getPos().subtract(r.at), 0.35);
                }
            }
        }
    }

    /** In the last hour the hand of the dial in the floor goes round. */
    private void great() {
        if (this.hand == null) {
            return;
        }
        if (!this.boss.open() && this.replay == null) {
            this.angle = MathHelper.wrapDegrees(this.angle + 360.0F / 290.0F);
        }
        this.hand.points(this.angle);
        for (Lodger l : this.fighters()) {
            ServerPlayerEntity p = l.player();
            Vec3d a = this.hand.across(p.getPos());
            if (Math.abs(a.x) < 0.5 && a.z > 2.2 && a.z < ClockHandEntity.LONG && a.y < 0.62 && a.y > -1.0 && !this.boss.open() && this.time - this.swept.getOrDefault(l.id, -100) > 24) {
                this.swept.put(l.id, this.time);
                this.hurt(l, HAND, Vec3d.fromPolar(0.0F, this.angle + 90.0F), 0.8);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the hall

    /** What the clock has to say: the stroke, and what is heard before it. */
    private void hour() {
        if (this.stage == 2) {
            this.countDown();
            if (this.clock >= PERIOD) {
                this.clock = 0;
                this.lastChange = 0;
                this.strokes++;
            }
            return;
        }
        if (this.clock == PERIOD - 30) {
            this.next = this.next >= 0 ? this.next : this.draw(-1);
            this.after = this.stage == 1 ? this.draw(this.next) : -1;
            this.warn(this.next);
        }
        if (this.after >= 0 && this.clock == 8 && this.strokes > 0) {
            this.warn(this.after);
        }
        if (this.after >= 0 && this.clock == 36) {
            this.change(this.after);
            this.after = -1;
        }
        if (this.clock >= PERIOD) {
            this.clock = 0;
            this.strokes++;
            this.sound(this.middle().add(0.0, 6.0, 0.0), HotelSounds.MANAGER_STRIKES, 3.0F, 1.0F);
            this.unstaff();
            this.undo(this.next);
            this.change(this.next);
            this.next = -1;
        }
    }

    private int draw(int but) {
        List<Integer> can = new ArrayList<>(List.of(TURNED, DARK, WET, GLASS));
        can.remove(Integer.valueOf(but));
        can.remove(Integer.valueOf(this.drawn));
        // (the first time he shows what is harmless)
        int out = this.strokes == 0 && but < 0 ? WET : can.get(this.random.nextInt(can.size()));
        this.drawn = out;
        return out;
    }

    private int drawn = -1;

    /** Each change is heard before it comes. */
    private void warn(int what) {
        Vec3d at = this.middle().add(0.0, 6.0, 0.0);
        this.sound(at, what == TURNED ? HotelSounds.HALL_SWAYS : what == DARK ? HotelSounds.HALL_FLICKERS : what == WET ? HotelSounds.HALL_PIPES : HotelSounds.HALL_GLASS, 2.6F, 1.0F);
    }

    private void change(int what) {
        this.lastChange = this.clock;
        switch (what) {
            case TURNED -> this.turnOver();
            case DARK -> {
                this.dark = true;
                this.lights(false);
            }
            case WET -> {
                this.wet = true;
                this.drain.clear();
                this.fill.addAll(this.ground(this.turned));
                this.sound(this.middle(), HotelSounds.HALL_FILLS, 2.0F, 1.0F);
            }
            default -> {
                this.glass = this.room.spawn(HotelEntities.MANAGER, this.where(), this.yaw);
                this.glass.fight = this;
                this.glass.glass(true);
                this.glass.stage(this.stage);
                this.glass.count(this.boss.count());
                this.glass.act(this.boss.act(), this.boss.since());
                this.sound(this.middle().add(0.0, 4.0, 0.0), HotelSounds.MIRROR, 2.4F, 0.8F);
            }
        }
    }

    /** All is as it was before the last stroke; but for what is to come again. */
    private void undo(int but) {
        if (this.glass != null) {
            this.glass.discard();
            this.glass = null;
        }
        if (this.dark) {
            this.dark = false;
            this.lights(true);
        }
        if (this.wet) {
            this.wet = false;
            this.fill.clear();
            this.drain.addAll(this.ground(this.turned));
        }
        if (this.turned) {
            this.turnOver();
        }
    }

    private void lights(boolean on) {
        double mid = (this.up.y + this.down.y + this.high) / 2.0;
        List<BlockPos> all = new ArrayList<>();
        for (BlockPos p : this.room.lamps) {
            if (this.within(p.toCenterPos()) && (on || p.getY() < mid == this.turned)) {
                all.add(p);
            }
        }
        // one after another, round the hall
        all.sort(Comparator.comparingDouble(p -> MathHelper.atan2(p.getZ() + 0.5 - this.up.z, p.getX() + 0.5 - this.up.x)));
        this.lampsOn.clear();
        this.lampsOut.clear();
        (on ? this.lampsOn : this.lampsOut).addAll(all);
        // and the hours in the floor with them
        this.tilesTo.clear();
        if (on || !this.turned) {
            this.tilesLit = on;
            this.tilesTo.addAll(this.tiles());
        }
    }

    /** The tiles of the floor that shine, by the hour they belong to. */
    private List<List<BlockPos>> tiles() {
        if (this.tiles == null) {
            this.tiles = new ArrayList<>();
            for (int i = 0; i < 13; i++) {
                this.tiles.add(new ArrayList<>());
            }
            BlockPos mid = BlockPos.ofFloored(this.up).down();
            int r = (int)Math.ceil(this.wide);
            for (BlockPos p : BlockPos.iterate(mid.add(-r, 0, -r), mid.add(r, 0, r))) {
                if (this.world.getBlockState(p).getBlock() instanceof Late.Hour) {
                    this.tiles.get(this.division(p.getX() - mid.getX(), p.getZ() - mid.getZ())).add(p.toImmutable());
                }
            }
        }
        return this.tiles;
    }

    private void shine(BlockPos p, boolean on) {
        BlockState st = this.world.getBlockState(p);
        if (st.getBlock() instanceof Late.Hour && st.get(Late.Hour.LIT) != on) {
            this.world.setBlockState(p, st.with(Late.Hour.LIT, on), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
        }
    }

    /** The long hand of the great clocks goes round once from stroke to stroke, or from count to count, and stands still when time does; the short one shows how many there have been, or are left. */
    private void dials() {
        int[] d = {};
        if (this.state == 1 && this.boss.act() != ManagerEntity.BOWS) {
            boolean last = this.stage == 2;
            int every = last ? COUNT_EVERY : PERIOD, done = last ? COUNT_EVERY - this.countIn : this.clock, hour = last ? this.count : this.strokes % 13;
            d = this.boss.open() ? new int[]{0, done, every, hour} : new int[]{1, (int)(this.world.getTime() - done & 0x3FFFFFFFL), every, hour};
        }
        if (!java.util.Arrays.equals(d, this.dial)) {
            this.dial = d;
            for (BlockPos p : this.dials) {
                if (this.world.getBlockEntity(p) instanceof com.windykindy49.dreamrift.hotel.block.Fittings.Face f) {
                    f.set(d);
                }
            }
        }
    }

    /** What the great clocks show, for checks. */
    public int[] dial() {
        return this.dial;
    }

    /** The free places on the floor, from the middle outwards. */
    private List<BlockPos> ground(boolean below) {
        return this.ground.computeIfAbsent(below, k -> {
            List<BlockPos> out = new ArrayList<>();
            BlockPos mid = BlockPos.ofFloored(below ? this.down : this.up);
            Set<BlockPos> seen = new HashSet<>();
            Deque<BlockPos> open = new ArrayDeque<>();
            for (int dx = -2; dx <= 2; dx++) {
                open.add(mid.add(dx, 0, 3));
            }
            while (!open.isEmpty() && out.size() < 2600) {
                BlockPos p = open.poll();
                if (!seen.add(p) || !this.within(p.toCenterPos()) || !this.world.getBlockState(p).isAir() && !this.world.getBlockState(p).isOf(HotelBlocks.HIGH_WATER)) {
                    continue;
                }
                out.add(p);
                for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                    open.add(p.offset(d));
                }
            }
            return out;
        });
    }

    /** What was the ceiling is the floor: everybody is, for a moment, where they were, and then they fall. */
    private void turnOver() {
        this.turned = !this.turned;
        this.sound(this.up.add(0.0, 4.0, 0.0), HotelSounds.HALL_TURNS, 3.0F, 1.0F);
        this.sound(this.down.add(0.0, 4.0, 0.0), HotelSounds.HALL_TURNS, 3.0F, 1.0F);
        Vec3d was = this.turned ? this.up : this.down, is = this.middle();
        this.rings.clear();
        this.bills();
        if (this.wet) {
            this.drain.addAll(this.ground(!this.turned));
            this.fill.clear();
            this.fill.addAll(this.ground(this.turned));
        }
        if (this.dark) {
            this.lights(false);
        }
        for (Lodger l : this.fighters()) {
            ServerPlayerEntity p = l.player();
            if (l.crossing()) {
                continue;
            }
            double eye = p.getStandingEyeHeight(), over = MathHelper.clamp(p.getY() - was.y, 0.0, this.high - 4.0);
            Vec3d to = new Vec3d(is.x - (p.getX() - was.x), is.y + this.high - over - 2.0 * eye, is.z + (p.getZ() - was.z));
            p.stopRiding();
            HotelNet.flip(p, p.getX() > was.x, 0.0F);
            Folds.by(p, to.x - p.getX(), to.y - p.getY(), to.z - p.getZ());
            l.was = p.getPos();
            l.moved();
            this.soft.put(l.id, 0);
        }
        for (Ghost g : this.ghosts) {
            if (g.e != null) {
                g.e.discard();
                g.e = null;
            }
        }
        this.x = -this.x;
        this.yaw = -this.yaw;
        this.h = this.high - 6.0;
        this.replay = null;
        this.boss.back(false);
        this.act(ManagerEntity.FALLS, 0);
    }

    /** Lamps, water and floor, a little every tick. */
    private void works() {
        for (int i = 0; i < 2 && !this.lampsOut.isEmpty(); i++) {
            this.room.light(this.lampsOut.poll(), false);
        }
        for (int i = 0; i < 2 && !this.lampsOn.isEmpty(); i++) {
            this.room.light(this.lampsOn.poll(), true);
        }
        if ((this.room.stay.ticks & 1) == 0 && !this.tilesTo.isEmpty()) {
            this.tilesTo.poll().forEach(p -> this.shine(p, this.tilesLit));
        }
        for (int i = 0; i < 70 && !this.fill.isEmpty(); i++) {
            BlockPos p = this.fill.poll();
            if (this.world.getBlockState(p).isAir()) {
                this.room.set(p, HotelBlocks.HIGH_WATER.getDefaultState());
            }
        }
        for (int i = 0; i < 90 && !this.drain.isEmpty(); i++) {
            BlockPos p = this.drain.poll();
            if (this.world.getBlockState(p).isOf(HotelBlocks.HIGH_WATER)) {
                this.room.set(p, Blocks.AIR.getDefaultState());
            }
        }
        for (int i = 0; i < 9 && !this.falls.isEmpty(); i++) {
            BlockPos p = this.falls.poll();
            BlockState st = this.world.getBlockState(p);
            if (!st.isAir()) {
                this.room.set(p, Blocks.AIR.getDefaultState());
                if (i % 3 == 0) {
                    this.world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, st), p.getX() + 0.5, p.getY() + 0.7, p.getZ() + 0.5, 5, 0.3, 0.2, 0.3, 0.02);
                }
            }
        }
        for (int i = 0; i < 14 && !this.rises.isEmpty(); i++) {
            BlockPos p = this.rises.poll();
            BlockState st = this.floorAt(p);
            if (st != null && this.world.getBlockState(p).isAir()) {
                this.room.set(p, st);
            }
        }
    }

    private BlockState floorAt(BlockPos p) {
        for (Map<BlockPos, BlockState> h : this.hours) {
            BlockState st = h.get(p);
            if (st != null) {
                return st;
            }
        }
        return null;
    }

    /** Somewhere to stand at or near this place. */
    private Vec3d safe(Vec3d at) {
        for (double k = 1.0; k > 0.0; k -= 0.12) {
            Vec3d q = this.middle().add((at.x - this.middle().x) * k, 0.0, (at.z - this.middle().z) * k);
            BlockPos b = BlockPos.ofFloored(q);
            if (!this.world.getBlockState(b.down()).isAir() && this.world.getBlockState(b).getCollisionShape(this.world, b).isEmpty()) {
                return new Vec3d(q.x, Math.max(at.y, this.middle().y), q.z);
            }
        }
        return this.middle().add(0.0, 0.0, 3.0);
    }

    // ------------------------------------------------------------------------------------------------ the staff

    private void call() {
        if (this.called.isEmpty()) {
            this.called.addAll(List.of("cart", "matron", "bellhop"));
            Collections.shuffle(this.called, this.random);
        }
        this.comes = this.called.remove(0);
        if (this.turned && this.comes.equals("matron")) {
            // (there are no beds on the ceiling: she comes another time)
            if (this.called.isEmpty()) {
                this.called.add(this.random.nextBoolean() ? "cart" : "bellhop");
            }
            this.called.add("matron");
            this.comes = this.called.remove(0);
        }
        Lodger l = this.nearest();
        Vec3d m = this.middle(), g = l == null ? m : l.player().getPos(), b = this.where();
        Vec3d d = g.subtract(b).multiply(1.0, 0.0, 1.0);
        d = d.lengthSquared() < 0.01 ? new Vec3d(0.0, 0.0, -1.0) : d.normalize();
        if (this.comes.equals("cart")) {
            // from behind the guest, over the place where they stand, and on to where he stands himself
            this.from = this.rim(b, d);
            this.to = this.rim(b, d.multiply(-1.0));
            this.comesIn = 46;
        } else {
            double a = this.random.nextDouble() * Math.PI * 2.0;
            this.from = m.add(Math.cos(a) * (this.wide - 1.0), 0.0, Math.sin(a) * (this.wide - 1.0));
            this.comesIn = this.comes.equals("matron") ? 40 : 20;
        }
    }

    /** Where a line from here in this direction leaves the floor. */
    private Vec3d rim(Vec3d at, Vec3d d) {
        Vec3d m = this.middle();
        double r = 0.0;
        while (r < this.wide * 2.0 && Math.hypot(at.x + d.x * r - m.x, at.z + d.z * r - m.z) < this.wide - 0.6) {
            r += 0.5;
        }
        return new Vec3d(at.x + d.x * r, m.y, at.z + d.z * r);
    }

    private void staff() {
        if (this.staff != null && (this.staff.isRemoved() || !this.staff.isAlive())) {
            this.staff = null;
            this.comes = "";
        }
        if (this.comes.isEmpty() || this.staff != null) {
            return;
        }
        this.comesIn--;
        switch (this.comes) {
            case "cart" -> {
                if (this.comesIn % 13 == 0) {
                    this.sound(this.from, HotelSounds.CART_SQUEAKS, 1.6F, 1.0F);
                }
                // the lamps over its way blink, one after another
                int k = 46 - this.comesIn;
                for (BlockPos p : this.room.lamps) {
                    if (this.within(p.toCenterPos()) && Math.abs(p.getY() - this.middle().y) < this.high) {
                        Vec3d a = p.toCenterPos().subtract(this.from), way = this.to.subtract(this.from);
                        double along = (a.x * way.x + a.z * way.z) / way.horizontalLengthSquared(), off = Math.abs(a.x * way.z - a.z * way.x) / way.horizontalLength();
                        int due = 4 + (int)(along * 30.0);
                        if (off < 3.5 && along > 0.0 && along < 1.0 && !this.dark && (k == due || k == due + 6)) {
                            this.room.light(p, k != due);
                        }
                    }
                }
                if (this.comesIn <= 0) {
                    CartEntity c = this.room.spawn(HotelEntities.CART, this.from, 0.0F);
                    c.across(this.room, List.of(this.from, this.to), this);
                    this.staff = c;
                }
            }
            case "matron" -> {
                if (this.comesIn % 18 == 0) {
                    this.sound(this.from, HotelSounds.MATRON_KEYS, 1.5F, 1.0F);
                }
                if (this.comesIn <= 0) {
                    MatronEntity m = this.room.spawn(HotelEntities.MATRON, this.from, 0.0F);
                    m.hall(this.room, this);
                    this.staff = m;
                }
            }
            default -> {
                if (this.comesIn == 10) {
                    this.sound(this.from, HotelSounds.BELLHOP_LOCKS, 1.4F, 1.0F);
                }
                Lodger l = this.nearest();
                if (this.comesIn <= 0 && l != null) {
                    BellhopEntity b = this.room.spawn(HotelEntities.BELLHOP, this.from, 0.0F);
                    b.come(l, false);
                    b.hall(this);
                    this.staff = b;
                }
            }
        }
    }

    /** What the cart does to a guest who stands in its way. */
    public void run(ServerPlayerEntity p, Vec3d along) {
        Lodger l = this.room.stay.lodgers.get(p.getUuid());
        if (l != null) {
            this.hurt(l, CART, along, 0.9);
        }
    }

    /** What it costs to be put to bed in the middle of a fight. */
    public void tucked(ServerPlayerEntity p) {
        Lodger l = this.room.stay.lodgers.get(p.getUuid());
        if (l != null) {
            this.hurt(l, TUCK, new Vec3d(0.0, 0.0, 0.0), 0.0);
        }
    }

    private void unstaff() {
        if (this.staff != null && !this.staff.isRemoved()) {
            this.world.spawnParticles(ParticleTypes.POOF, this.staff.getX(), this.staff.getBodyY(0.5), this.staff.getZ(), 12, 0.4, 0.6, 0.4, 0.01);
            this.staff.discard();
        }
        this.staff = null;
        this.comes = "";
    }

    // ------------------------------------------------------------------------------------------------ the last hour

    /** He stands in the middle of the dial and counts. */
    private void lastHour() {
        this.unstaff();
        this.undo(-1);
        this.next = this.after = -1;
        this.lastChange = 0;
        this.clock = 0;
        this.x = this.z = 0.0;
        this.ghosts.forEach(g -> {
            if (g.e != null) {
                g.e.fade();
            }
        });
        this.ghosts.clear();
        this.count = 13;
        this.countIn = COUNT_EVERY;
        this.boss.count(13);
        this.hand = this.room.spawn(HotelEntities.CLOCK_HAND, this.up.add(0.0, 0.02, 0.0), 0.0F);
        Lodger l = this.nearest();
        // (it starts out from behind them)
        this.angle = l == null ? 0.0F : (float)(MathHelper.atan2(l.player().getZ() - this.up.z, l.player().getX() - this.up.x) * 180.0 / Math.PI) - 90.0F + 40.0F;
        this.divide();
    }

    /** Which of the thirteen divisions of the dial a place is in, 0 to 12. */
    int division(double dx, double dz) {
        double a = MathHelper.atan2(dx, -dz) / (Math.PI * 2.0);
        return Math.floorMod((int)Math.floor(a * 13.0 + 0.5), 13);
    }

    private void divide() {
        this.hours.clear();
        for (int i = 0; i < 13; i++) {
            this.hours.add(new LinkedHashMap<>());
        }
        BlockPos mid = BlockPos.ofFloored(this.up).down();
        int r = (int)Math.ceil(this.wide);
        List<BlockPos> all = new ArrayList<>();
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double d = Math.hypot(dx, dz);
                if (d > 4.6 && d < this.wide - 0.4) {
                    all.add(mid.add(dx, 0, dz));
                }
            }
        }
        // from the rim inwards
        all.sort(Comparator.comparingDouble(p -> -p.getSquaredDistance(mid)));
        for (BlockPos p : all) {
            BlockState st = this.world.getBlockState(p);
            if (!st.isAir()) {
                // (as it is when it shines: it may have been dark a moment ago)
                this.hours.get(this.division(p.getX() - mid.getX(), p.getZ() - mid.getZ())).put(p, st.getBlock() instanceof Late.Hour ? st.with(Late.Hour.LIT, true) : st);
            }
        }
    }

    private void countDown() {
        this.countIn--;
        int goes = 13 - this.count;
        if (this.countIn == 34 && this.count > 0) {
            this.blink(goes, false);
            this.sound(this.edge(goes), HotelSounds.HALL_CRACKS, 2.0F, 1.0F);
        }
        if (this.count > 0 && this.countIn < 34 && this.countIn > 0 && this.countIn % 6 == 0) {
            this.blink(goes, this.countIn % 12 == 0);
        }
        if (this.countIn > 0) {
            return;
        }
        this.countIn = COUNT_EVERY;
        this.count--;
        this.boss.count(this.count);
        this.sound(this.middle().add(0.0, 5.0, 0.0), HotelSounds.MANAGER_COUNTS, 2.6F, 0.8F + 0.03F * (13 - this.count));
        if (goes < 13 && this.gone.add(goes)) {
            this.sound(this.edge(goes), HotelSounds.HALL_FALLS, 2.4F, 1.0F);
            this.falls.addAll(this.hours.get(goes).keySet());
            this.light(goes, false);
        }
        if (this.count <= 0) {
            this.checkout();
        }
    }

    private Vec3d edge(int hour) {
        double a = hour * Math.PI * 2.0 / 13.0;
        return this.up.add(Math.sin(a) * this.wide * 0.7, 0.0, -Math.cos(a) * this.wide * 0.7);
    }

    /** The tile with the number of an hour. */
    private void blink(int hour, boolean on) {
        for (Map.Entry<BlockPos, BlockState> e : this.hours.get(hour).entrySet()) {
            if (e.getValue().getBlock() instanceof Late.Hour) {
                this.shine(e.getKey(), on);
            }
        }
    }

    /** The lamp on the column of an hour. */
    private void light(int hour, boolean on) {
        double mid = (this.up.y + this.down.y + this.high) / 2.0;
        for (BlockPos p : this.room.lamps) {
            double dx = p.getX() + 0.5 - this.up.x, dz = p.getZ() + 0.5 - this.up.z;
            if (p.getY() > mid && Math.hypot(dx, dz) > this.wide * 0.55 && this.within(p.toCenterPos()) && this.division(dx, dz) == hour) {
                (on ? this.lampsOn : this.lampsOut).add(p);
            }
        }
    }

    /** One hour is given back. */
    private void hourBack() {
        int back = 13 - this.count - 1;
        this.count++;
        this.boss.count(this.count);
        if (this.gone.remove(back)) {
            this.falls.removeIf(this.hours.get(back)::containsKey);
            this.rises.addAll(this.hours.get(back).keySet());
            this.light(back, true);
            this.sound(this.edge(back), HotelSounds.HALL_RETURNS, 1.6F, 1.0F);
        }
        this.blink(back, true);
    }

    /** Whoever has gone through the floor is set down on what there is of it. */
    private void fallen() {
        for (Lodger l : this.fighters()) {
            ServerPlayerEntity p = l.player();
            if (!l.crossing() && this.stage == 2 && p.getY() < this.up.y - 5.0) {
                p.fallDistance = 0.0F;
                if (this.state == 1) {
                    // (when he has been stopped there are holes in the floor yet, but it costs nobody anything to fall through one)
                    p.damage(p.getDamageSources().magic(), Hotel.gentle() ? FALL / 2.0F : FALL);
                    Tremble.fright(l, 12.0F);
                }
                if (p.isAlive() && Hotel.is(p.getWorld())) {
                    double a = this.random.nextDouble() * Math.PI * 2.0;
                    l.stay.carry(l, this.room, this.up.add(Math.cos(a) * 3.4, 0.0, Math.sin(a) * 3.4), p.getYaw(), HotelNet.DARK, null);
                }
            }
        }
    }

    /** Nought: the bill is made out. */
    private void checkout() {
        this.state = 3;
        for (Lodger l : this.fighters()) {
            ServerPlayerEntity p = l.player();
            p.playSound(HotelSounds.MANAGER_STRIKES, SoundCategory.HOSTILE, 1.0F, 0.6F);
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        this.guests.clear();
        this.reset();
    }

    // ------------------------------------------------------------------------------------------------ the end

    /** He has stopped. */
    private void stop() {
        this.state = 2;
        this.ending = 0;
        this.replay = null;
        this.rings.clear();
        this.bills();
        this.unstaff();
        this.act(ManagerEntity.STOPS, 0);
        this.boss.back(false);
        this.boss.count(13);
        this.boss.bar().clearPlayers();
        this.life = 0.0F;
        for (Ghost g : this.ghosts) {
            if (g.e != null) {
                g.e.fade();
            }
        }
        this.ghosts.clear();
        if (this.hand != null) {
            this.hand.discard();
            this.hand = null;
        }
        this.sound(this.where().add(0.0, 2.0, 0.0), HotelSounds.MANAGER_STOPS, 3.0F, 1.0F);
        this.fighters().forEach(l -> HotelNet.place(l.player(), "still"));
    }

    private void finale() {
        this.ending++;
        this.boss.on();
        this.place();
        this.fallen();
        if (this.ending == 30) {
            while (this.count < 13 && this.count >= 0) {
                this.hourBack();
            }
            this.lights(true);
        }
        this.hall.finale(this.ending, this.fighters());
    }

    /** All as it was before anybody rang. */
    void reset() {
        this.unstaff();
        this.bills();
        this.undo(-1);
        this.rings.clear();
        for (Ghost g : this.ghosts) {
            if (g.e != null) {
                g.e.discard();
            }
        }
        this.ghosts.clear();
        this.tape.clear();
        this.replay = null;
        if (this.hand != null) {
            this.hand.discard();
            this.hand = null;
        }
        if (!this.hours.isEmpty()) {
            while (this.count < 13 && this.count >= 0) {
                this.hourBack();
            }
        }
        this.lights(true);
        this.turned = false;
        this.gone.clear();
        this.guests.clear();
        this.count = -1;
        this.stage = 0;
        this.x = this.z = this.h = 0.0;
        this.yaw = 180.0F;
        this.knocks.clear();
        this.hands.clear();
        this.called.clear();
        this.wound = this.rang = this.drawn = -1;
        this.next = this.after = -1;
        this.guards = 0;
        this.state = 0;
        if (this.boss == null || this.boss.isRemoved()) {
            this.boss = this.room.spawn(HotelEntities.MANAGER, this.up, 180.0F);
            this.boss.fight = this;
        }
        this.boss.bar().clearPlayers();
        this.boss.back(false);
        this.boss.stage(0);
        this.boss.count(-1);
        this.boss.act(ManagerEntity.CLOCK, 0);
        this.dials();
        this.hall.gate(false);
        this.hall.again();
    }

    /** The room is being taken down. */
    void closed() {
        for (Entity e : new Entity[]{this.boss, this.glass, this.hand, this.staff}) {
            if (e != null && !e.isRemoved()) {
                e.discard();
            }
        }
    }

    /** What goes on also when nobody fights: lamps that come on again, the floor that comes back. */
    void idle() {
        if (this.state == 0) {
            this.works();
        }
    }
}
