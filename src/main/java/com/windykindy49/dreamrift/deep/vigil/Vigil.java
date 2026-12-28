package com.windykindy49.dreamrift.deep.vigil;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Gifts;
import com.windykindy49.dreamrift.deep.Lost;
import com.windykindy49.dreamrift.deep.Memory;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.Photos;
import com.windykindy49.dreamrift.deep.Sleeper;
import com.windykindy49.dreamrift.deep.entity.InsomniaEntity;
import com.windykindy49.dreamrift.deep.entity.LidEntity;
import com.windykindy49.dreamrift.deep.entity.PassingEntity;
import com.windykindy49.dreamrift.deep.entity.TearEntity;
import com.windykindy49.dreamrift.deep.entity.ThoughtEntity;
import com.windykindy49.dreamrift.deep.entity.WithinEntity;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The vigil by the one who sleeps: how one meets Insomnia. She holds a lid of his and lifts it, beat after beat; when it is open altogether everybody wakes. One puts her hundred eyes to sleep, with a light or
 * with a photograph; one drives her off the lid with a blow; and seven bells on the brow and on the cheek play the tune that brings the lid down again. It goes on in three places: on the lid; on the lashes,
 * when he has turned his head; and inside the eye. At last there are only her own two eyes, and those no light puts to sleep.
 *
 * Nothing of it begins by itself: she sits there and looks, until somebody shines into her eyes, strikes her or rings a bell.
 */
public final class Vigil {
    /** How much the lid goes up while she holds it, in hundredths of a hundredth a second, and with each beat of her wings; and how much it sinks when nobody holds it. */
    public static int LIFTS = 130, BEAT_LIFTS = 170, SINKS = 30;
    /** For how long a light must rest on an eye to shut it, in ticks; from how far off, in blocks. How hard a blow drives her off the lid. And how many blows, in all their weight, shut an eye without any light. */
    public static int SHUTS = 18, REACHES = 18, SHAKES = 14, BLOWS_SHUT = 12;
    /** How many eyes a photograph shuts at the least, and how many more for each thing it holds. */
    public static int PHOTO_SHUTS = 4, PHOTO_MORE = 2;
    /** How far a right bell brings the lid down, how far a wrong one sends it up, and the whole lullaby down, in hundredths; and how long she sleeps for it, in ticks. */
    public static int BELL_LOWERS = 3, BELL_LIFTS = 3, SONG_LOWERS = 35, SONG_LASTS = 160;
    /** How many eyes are open yet when he turns his head, and when she goes into the eye. */
    public static int TURNS_AT = 65, ENTERS_AT = 30;
    public static int GUST_HURTS = 3, DUST_HURTS = 1, GAZE_HURTS = 6, THOUGHT_HURTS = 2;
    /** For how long all lights must be out and everybody still for her to fold her wings, in ticks; and how often a tear runs down in the second place. */
    public static int STILL = 60, TEARS = 500;
    private static final int STARTLED_LASTS = 78, CARRIES_AT = 60;
    /** How far the lid is open while she only sits there. */
    private static final float RESTS_AT = 9.0F;
    private static final Map<Integer, Vigil> ALL = new HashMap<>();

    private final Ocean ocean;
    private final ServerBossBar bar = new ServerBossBar(Text.translatable("entity.dreamrift.deep_insomnia"), BossBar.Color.WHITE, BossBar.Style.NOTCHED_20);
    private int frame = Frame.FACE, state = Rig.SITS, t, alone, attacks, wants, lastDone = -1, song, still, wing, number = 1, tearIn = 200;
    private long rungAt;
    private float open = RESTS_AT, shaken, blows;
    private long low, high;
    private final int[] lit = new int[Rig.EYES_ALL];
    private InsomniaEntity she;
    private Vec3d at = Vec3d.ZERO, from = Vec3d.ZERO, mark, heading = Vec3d.ZERO, facing = Vec3d.ZERO;
    private Quaternionf turn = new Quaternionf(), fromTurn = new Quaternionf();
    private double phase;
    private final ArrayDeque<Vec3d[]> past = new ArrayDeque<>();
    private final List<double[]> dust = new ArrayList<>();
    private final Set<UUID> carried = new HashSet<>();
    private boolean again, over;

    private Vigil(Ocean ocean) {
        this.ocean = ocean;
    }

    // ---- the start, and who asks
    public static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ALL.clear());
        ServerTickEvents.END_SERVER_TICK.register(Vigil::tick);
        Lullaby.init();
        Dawns.init();
        Smile.init();
        Names.init();
    }

    private static void tick(MinecraftServer server) {
        ServerWorld deep = Deep.world(server);
        if (deep == null || ALL.isEmpty()) {
            return;
        }
        for (Vigil v : new ArrayList<>(ALL.values())) {
            v.tick(deep);
            if (v.over) {
                ALL.remove(v.ocean.index, v);
            }
        }
    }

    public static Vigil of(Ocean ocean) {
        return ocean == null ? null : ALL.get(ocean.index);
    }

    /** What lies there for whoever only comes by: two lids, and as long as he does not sleep soundly, she. Once a second, while somebody is near. */
    public static void settled(ServerWorld deep, Ocean ocean) {
        if (of(ocean) != null) {
            return;
        }
        LidEntity lid = lids(deep, ocean, Frame.FACE);
        if (lid != null) {
            lid.open(ocean.calm ? 0.0F : RESTS_AT / 100.0F);
        }
        Vec3d middle = Frame.middle(ocean, Frame.FACE);
        if (!ocean.calm && loaded(deep, middle)) {
            List<InsomniaEntity> all = moths(deep, middle);
            for (int i = 1; i < all.size(); i++) {
                all.get(i).discard();
            }
            if (all.isEmpty()) {
                spawn(deep, ocean, Rig.SITS);
            }
        }
    }

    private static List<InsomniaEntity> moths(ServerWorld deep, Vec3d at) {
        return deep.getEntitiesByClass(InsomniaEntity.class, new Box(at, at).expand(70.0), e -> !e.isRemoved());
    }

    private static boolean loaded(ServerWorld deep, Vec3d at) {
        int x = MathHelper.floor(at.x) >> 4, z = MathHelper.floor(at.z) >> 4;
        return Ground.lies(deep, x, z) && deep.isChunkLoaded(ChunkPos.toLong(x, z));
    }

    private static InsomniaEntity spawn(ServerWorld deep, Ocean ocean, int state) {
        InsomniaEntity she = DeepThings.INSOMNIA.create(deep);
        Vec3d[] sits = perch(ocean, Frame.FACE, RESTS_AT, null);
        she.stand(sits[0], Rig.turned(sits[1], sits[2]));
        she.does(state);
        deep.spawnEntity(she);
        return she;
    }

    /** The two lids of a place: that of the eye it is about is given back; null as long as the ground there is not awake. */
    private static LidEntity lids(ServerWorld deep, Ocean ocean, int frame) {
        LidEntity near = null;
        for (int i = 0; i < 2; i++) {
            boolean other = i == 1;
            Vec3d at = Frame.spot(ocean, frame, other ? -Frame.U : Frame.U, Frame.V, Frame.TOP);
            if (!loaded(deep, at)) {
                continue;
            }
            List<LidEntity> all = deep.getEntitiesByClass(LidEntity.class, new Box(at, at).expand(6.0), e -> !e.isRemoved() && e.other() == other);
            LidEntity lid = all.isEmpty() ? DeepThings.LID.create(deep) : all.get(0);
            if (all.isEmpty()) {
                lid.of(ocean, frame, other);
                deep.spawnEntity(lid);
            }
            near = other ? near : lid;
        }
        return near;
    }

    /** While nobody has done anything to her: she looks at whoever comes near. A light in one of her eyes puts it out; and at the second she has had enough. */
    public static void idle(ServerWorld deep, InsomniaEntity she) {
        Ocean ocean = Ocean.at(she.getX());
        Vigil v = of(ocean);
        if (v != null) {
            if (v.she != she) {
                she.discard();                                               // (there is one of her)
            }
            return;
        }
        if (ocean == null || ocean.calm) {
            she.discard();
            return;
        }
        ServerPlayerEntity near = null;
        for (ServerPlayerEntity p : deep.getPlayers(p -> !p.isSpectator() && p.squaredDistanceTo(she) < 60.0 * 60.0)) {
            near = near == null || p.squaredDistanceTo(she) < near.squaredDistanceTo(she) ? p : near;
        }
        she.looks(near);
        she.open(RESTS_AT / 100.0F);
        if (near == null) {
            if (she.age > 100 && she.age % 40 == 0 && deep.getClosestPlayer(she, 140.0) == null) {
                she.discard();
            }
            return;
        }
        if (she.age % 160 == 40) {
            she.playSound(DeepSounds.INSOMNIA_AMBIENT, 1.2F, 0.95F + deep.getRandom().nextFloat() * 0.1F);
        }
        Vec3d[] eyes = eyes(she);
        for (ServerPlayerEntity p : deep.getPlayers(p -> !p.isSpectator() && shines(p) && p.squaredDistanceTo(she) < 40.0 * 40.0)) {
            for (int i = 0; i < eyes.length; i++) {
                if (!she.shut(i) && falls(deep, p, eyes[i], Rig.eye(i)[4] / 16.0) && IRKED.merge(she.getId() * 100 + i, 1, Integer::sum) > SHUTS) {
                    IRKED.clear();
                    boolean second = she.awake() < Rig.EYES_ALL;
                    long[] b = bit(i, she.low(), she.high());
                    she.shut(b[0], b[1]);
                    deep.playSound(null, eyes[i].x, eyes[i].y, eyes[i].z, DeepSounds.INSOMNIA_SHUT, SoundCategory.HOSTILE, 1.2F, 1.0F);
                    she.playSound(DeepSounds.INSOMNIA_STARTLED, 1.4F, 1.1F);
                    if (second) {
                        begin(deep, ocean, she, false);
                    }
                    return;
                }
            }
        }
    }

    private static final Map<Integer, Integer> IRKED = new HashMap<>();

    private static long[] bit(int eye, long low, long high) {
        return eye < 64 ? new long[]{low | 1L << eye, high} : new long[]{low, high | 1L << eye - 64};
    }

    /** It begins. again: she was called back, and comes from far. */
    static Vigil begin(ServerWorld deep, Ocean ocean, InsomniaEntity she, boolean again) {
        Vigil v = of(ocean);
        if (v != null) {
            return v;
        }
        IRKED.clear();
        v = new Vigil(ocean);
        v.again = again;
        v.she = she != null ? she : spawn(deep, ocean, Rig.COMES);
        // (what was shut while she still sat there stays shut)
        v.low = v.she.low();
        v.high = v.she.high();
        v.at = v.she.middle();
        v.turn = new Quaternionf(v.she.turned());
        if (again) {
            v.at = Frame.middle(ocean, Frame.FACE).add(-40.0, 52.0, 30.0);
            v.phase = 2.4;
        }
        ALL.put(ocean.index, v);
        v.enter(again ? Rig.COMES : Rig.RISES);
        v.sound(deep, DeepSounds.INSOMNIA_STARTLED, 2.4F, 1.0F);
        for (ServerPlayerEntity p : v.here(deep)) {
            Diver.log(p, "deep_insomnia");
        }
        return v;
    }

    /** She was struck. */
    public static void struck(ServerWorld deep, InsomniaEntity she, ServerPlayerEntity by, float amount) {
        Ocean ocean = Ocean.at(she.getX());
        if (ocean == null) {
            return;
        }
        Vigil v = of(ocean);
        if (v == null) {
            begin(deep, ocean, she, false);
        } else {
            v.struck(deep, by, amount);
        }
    }

    // ---- where she is
    /** Where she sits on the lid when it is so far open, in hundredths: her middle, which way her front looks, which way her back. */
    private static Vec3d[] perch(Ocean ocean, int frame, float open, Vec3d to) {
        Vec3d back = Frame.way(frame, 0.0, 0.0, 1.0), spot, ahead;
        if (frame == Frame.WITHIN) {
            spot = Frame.spot(ocean, frame, -8.5, 0.0, 4.2);
            ahead = Frame.way(frame, 1.0, 0.0, 0.0);
        } else {
            double v = Lids.edge(0.0, open / 100.0) - 4.0;
            spot = Frame.spot(ocean, frame, Frame.U, Frame.V + v, Sleeper.face(Frame.U, Frame.V + v, 0.0) + 1.7);
            ahead = Frame.way(frame, 0.0, 1.0, 0.0);
        }
        if (to != null) {
            Vec3d way = to.subtract(spot);
            way = way.subtract(back.multiply(way.dotProduct(back)));
            ahead = way.lengthSquared() > 1.0 ? way.normalize() : ahead;
        }
        return new Vec3d[]{spot, ahead, back};
    }

    /** Where she is on her round before the lid, when she has gone so far round it. */
    private Vec3d round(double a) {
        Vec3d c = Frame.middle(this.ocean, this.frame), x = Frame.way(this.frame, 1.0, 0.0, 0.0), y = Frame.way(this.frame, 0.0, 1.0, 0.0), n = Frame.way(this.frame, 0.0, 0.0, 1.0);
        double r = this.frame == Frame.WITHIN ? 9.5 : this.frame == Frame.WALL ? 15.0 : 18.0, h = this.frame == Frame.WITHIN ? 1.0 : this.frame == Frame.WALL ? 17.0 : 12.0;
        return c.add(x.multiply(Math.cos(a) * r * 1.1)).add(y.multiply(Math.sin(a) * r * 0.85)).add(n.multiply(h + (this.frame == Frame.WITHIN ? 4.0 : 2.6) * Math.sin(a * 2.3 + 0.7)));
    }

    private Vec3d up() {
        Vec3d n = Frame.way(this.frame, 0.0, 0.0, 1.0);
        return this.frame == Frame.FACE ? n : new Vec3d(0.0, 0.86, 0.0).add(n.multiply(0.3)).normalize();
    }

    private static Quaternionf facing(Vec3d ahead, Vec3d up) {
        Vec3d f = ahead.normalize(), u = up.subtract(f.multiply(up.dotProduct(f)));
        if (u.lengthSquared() < 1.0E-4) {
            u = Math.abs(f.y) < 0.9 ? new Vec3d(0.0, 1.0, 0.0) : new Vec3d(1.0, 0.0, 0.0);
            u = u.subtract(f.multiply(u.dotProduct(f)));
        }
        return Rig.turned(f, u.normalize());
    }

    private void enter(int state) {
        this.state = state;
        this.t = 0;
        this.from = this.at;
        this.fromTurn = new Quaternionf(this.turn);
        if (this.she != null) {
            this.she.does(state);
        }
        if (state == Rig.HOLDS) {
            this.shaken = 0.0F;
        }
    }

    /** She goes from where she was to where she is to be, in so many ticks. */
    private void go(Vec3d to, Quaternionf turned, int ticks) {
        double s = MathHelper.clamp(this.t / (double)ticks, 0.0, 1.0);
        s = s * s * (3.0 - 2.0 * s);
        this.at = this.from.lerp(to, s);
        this.turn = new Quaternionf(this.fromTurn).slerp(turned, (float)s);
    }

    private void moves(ServerWorld deep, ServerPlayerEntity target) {
        double pace = (this.frame == Frame.WITHIN ? 0.34 : 0.52) / (this.frame == Frame.WITHIN ? 9.5 : 17.0);
        Vec3d eye = target == null ? Frame.middle(this.ocean, this.frame) : target.getEyePos();
        switch (this.state) {
            case Rig.HOLDS, Rig.LANDS, Rig.DREAMS, Rig.LAST -> {
                if (this.t <= 1 || this.facing.lengthSquared() < 0.5) {
                    this.facing = perch(this.ocean, this.frame, this.open, eye)[1];
                }
                Vec3d[] p = perch(this.ocean, this.frame, this.open, null);
                this.go(p[0], Rig.turned(this.facing, p[2]), this.state == Rig.HOLDS ? 8 : 38);
            }
            case Rig.RISES, Rig.FLIES, Rig.COMES -> {
                if (this.t <= 1 && this.state == Rig.RISES) {
                    // into the round at the side she looks to
                    Vec3d c = Frame.middle(this.ocean, this.frame), off = this.at.subtract(c);
                    this.phase = Math.atan2(off.dotProduct(Frame.way(this.frame, 0.0, 1.0, 0.0)) / 0.85, off.dotProduct(Frame.way(this.frame, 1.0, 0.0, 0.0)) / 1.1) + 0.5;
                }
                this.phase += pace;
                Vec3d to = this.round(this.phase), on = this.round(this.phase + 0.08).subtract(to), c = Frame.middle(this.ocean, this.frame).subtract(to);
                Vec3d lean = this.up().add(c.normalize().multiply(0.35));
                Quaternionf q = facing(on, lean);
                if (this.state == Rig.FLIES) {
                    this.at = to;
                    this.turn.slerp(q, 0.25F);
                } else {
                    this.go(to, q, this.state == Rig.COMES ? 60 : 30);
                }
            }
            case Rig.GUST, Rig.THINKS, Rig.GAZE -> {
                // she stands in the air, and her face is to the one she means
                Vec3d hover = this.from.add(0.0, 0.5 * Math.sin(this.t * 0.18), 0.0);
                double blow = this.state == Rig.GUST ? 1.3 * Math.exp(-Math.pow((this.t - Rig.BLOWS - 4) / 5.0, 2.0)) : 0.0;
                Vec3d way = eye.subtract(this.at), f = way.lengthSquared() < 0.01 ? new Vec3d(0.0, 0.0, 1.0) : way.normalize();
                this.at = hover.subtract(f.multiply(blow * 1.4));
                this.turn.slerp(facing(f, this.up().subtract(f.multiply(this.state == Rig.GUST && this.t < Rig.BLOWS ? 0.5 : 0.0))), 0.16F);
            }
            case Rig.DUST -> {
                // right over them, from one side to the other
                double s = this.t / 56.0;
                this.at = this.from.lerp(this.heading, MathHelper.clamp(s, 0.0, 1.0)).add(0.0, 0.0, 0.0);
                this.turn.slerp(facing(this.heading.subtract(this.from), this.up()), 0.14F);
            }
            case Rig.STARTLED -> {
                Vec3d n = Frame.way(this.frame, 0.0, 0.0, 1.0), to = Frame.middle(this.ocean, this.frame).add(n.multiply(this.frame == Frame.WITHIN ? 14.0 : 11.0));
                this.go(to, facing(eye.subtract(to).lengthSquared() < 1.0 ? n : eye.subtract(to), this.up()), 24);
            }
            default -> {
                // she has folded her wings, and sinks a little, as one does in an armchair
                this.at = this.at.add(0.0, 0.0, 0.0);
            }
        }
        this.she.stand(this.at, this.turn);
    }

    // ---- who is there
    /** Everybody who is with her now. */
    private List<ServerPlayerEntity> here(ServerWorld deep) {
        Vec3d c = Frame.middle(this.ocean, this.frame);
        double far = this.frame == Frame.WITHIN ? 60.0 : 86.0;
        return deep.getPlayers(p -> !p.isSpectator() && p.isAlive() && Ocean.at(p.getX()) == this.ocean && (SleepManager.isAsleep(p) || p.isCreative()) && p.squaredDistanceTo(c) < far * far);
    }

    private ServerPlayerEntity target(List<ServerPlayerEntity> here) {
        ServerPlayerEntity near = null;
        for (ServerPlayerEntity p : here) {
            if (!p.isCreative() || here.size() == 1) {
                near = near == null || p.squaredDistanceTo(this.at) < near.squaredDistanceTo(this.at) ? p : near;
            }
        }
        return near == null && !here.isEmpty() ? here.get(0) : near;
    }

    /** Whether this one has a light in the hand. */
    public static boolean shines(ServerPlayerEntity p) {
        return PassingEntity.shines(p.getMainHandStack()) || PassingEntity.shines(p.getOffHandStack());
    }

    /** Whether the light this one holds falls on a spot of that size: it goes where they look, and widens. */
    private static boolean falls(ServerWorld deep, ServerPlayerEntity p, Vec3d spot, double size) {
        Vec3d eye = p.getEyePos(), to = spot.subtract(eye), look = p.getRotationVec(1.0F);
        double along = to.dotProduct(look), wide = size + 0.34 + along * 0.024;
        if (along < 0.3 || along > REACHES || to.lengthSquared() - along * along > wide * wide) {
            return false;
        }
        // (a little before the eye: what bears her must not stand in its light)
        Vec3d short_ = eye.add(to.multiply(Math.max(0.0, 1.0 - 1.4 / Math.max(1.4, to.length()))));
        return deep.raycast(new RaycastContext(eye, short_, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, p)).getType() == HitResult.Type.MISS;
    }

    private static Vec3d[] eyes(InsomniaEntity she) {
        Vector3f[] on = Rig.eyes(Rig.pose(she.state(), she.since(), she.was(), she.getWorld().getTime() & 0xFFFFFL, she.wing()));
        Vec3d[] all = new Vec3d[on.length];
        Vec3d c = she.middle();
        Quaternionf q = she.turned();
        for (int i = 0; i < on.length; i++) {
            all[i] = c.add(Rig.world(q, on[i]));
        }
        return all;
    }

    private boolean isShut(int i) {
        return ((i < 64 ? this.low >>> i : this.high >>> i - 64) & 1L) != 0L;
    }

    public int awake() {
        return Rig.EYES_ALL - Long.bitCount(this.low) - Long.bitCount(this.high);
    }

    private void shut(ServerWorld deep, int i, Vec3d where) {
        if (this.isShut(i)) {
            return;
        }
        long[] b = bit(i, this.low, this.high);
        this.low = b[0];
        this.high = b[1];
        this.lit[i] = 0;
        this.open = Math.max(0.0F, this.open - 0.25F);
        this.she.shut(this.low, this.high);
        deep.playSound(null, where.x, where.y, where.z, DeepSounds.INSOMNIA_SHUT, SoundCategory.HOSTILE, 1.3F, 0.85F + (100 - this.awake()) * 0.004F + deep.getRandom().nextFloat() * 0.06F);
        deep.spawnParticles(DeepThings.MOTH, where.x, where.y, where.z, 3, 0.3, 0.3, 0.3, 0.02);
    }

    /** What the lights they hold do: to the eyes on her wings, and to what she has let out of her head. */
    private void shine(ServerWorld deep, List<ServerPlayerEntity> here) {
        this.past.addFirst(eyes(this.she));
        while (this.past.size() > 12) {
            this.past.removeLast();
        }
        if (this.state == Rig.FOLDS || this.state == Rig.STARTLED) {
            return;
        }
        Vec3d[][] was = this.past.toArray(new Vec3d[0][]);
        boolean[] on = new boolean[Rig.EYES_ALL];
        double kind = this.awake() <= 8 ? 0.6 : this.awake() <= 16 ? 0.25 : 0.0;
        for (ServerPlayerEntity p : here) {
            if (!shines(p)) {
                continue;
            }
            // they see her as she was a moment ago: that is what they aim at
            Vec3d[] seen = was[Math.min(was.length - 1, MathHelper.clamp(3 + p.pingMilliseconds / 50, 3, 9))];
            for (int i = 0; i < seen.length; i++) {
                on[i] |= !on[i] && !this.isShut(i) && falls(deep, p, seen[i], Rig.eye(i)[4] / 16.0 + kind);
            }
            for (ThoughtEntity th : deep.getEntitiesByClass(ThoughtEntity.class, p.getBoundingBox().expand(REACHES), th -> !th.sleeps())) {
                if (falls(deep, p, th.getPos().add(0.0, 0.35, 0.0), 0.35)) {
                    th.lit();
                }
            }
        }
        int needs = this.state == Rig.DREAMS ? Math.max(1, SHUTS / 2) : SHUTS;
        for (int i = 0; i < on.length; i++) {
            this.lit[i] = on[i] ? this.lit[i] + 1 : Math.max(0, this.lit[i] - (this.t % 3 == 0 ? 1 : 0));
            // (five of them are one eye to whoever looks: they shut one after another, and its lid comes down)
            if (this.lit[i] >= needs + i % Rig.EACH * needs * 3 / 10) {
                this.shut(deep, i, was[0][i]);
            }
        }
    }

    /** A photograph is held out to her. She looks at it with all the eyes that are near; and what is on it goes out of it, till another night. False if she is not there to look. */
    public static boolean photo(ServerPlayerEntity p, ItemStack photo) {
        Ocean ocean = Deep.is(p.getWorld()) ? Ocean.at(p.getX()) : null;
        ServerWorld deep = p.getServerWorld();
        if (ocean == null || !photo.hasNbt()) {
            return false;
        }
        Vigil v = of(ocean);
        InsomniaEntity she = v != null ? v.she : moths(deep, p.getPos()).stream().findFirst().orElse(null);
        if (she == null || she.isRemoved() || she.squaredDistanceTo(p) > 34.0 * 34.0) {
            return false;
        }
        Vec3d[] eyes = eyes(she);
        Vec3d eye = p.getEyePos(), look = p.getRotationVec(1.0F);
        int best = -1;
        double off = 5.0 * 5.0;
        for (int i = 0; i < eyes.length; i++) {
            Vec3d to = eyes[i].subtract(eye);
            double along = to.dotProduct(look), o = to.lengthSquared() - along * along;
            if (along > 0.0 && o < off) {
                off = o;
                best = i;
            }
        }
        if (best < 0) {
            return false;
        }
        if (photo.getNbt().getInt("Faded") >= Diver.PHOTO_HOLDS) {
            return true;                                                     // it is white: there is nothing on it to look at
        }
        if (v == null) {
            v = begin(deep, ocean, she, false);
        }
        if (v.state == Rig.FOLDS || v.state == Rig.STARTLED || v.state == Rig.LAST) {
            return true;
        }
        int many = Math.min(12, PHOTO_SHUTS + PHOTO_MORE * Integer.bitCount(Photos.holds(photo)));
        Vec3d middle = eyes[best];
        for (int n = 0; n < many; n++) {
            int near = -1;
            for (int i = 0; i < eyes.length; i++) {
                if (!v.isShut(i) && (near < 0 || eyes[i].squaredDistanceTo(middle) < eyes[near].squaredDistanceTo(middle))) {
                    near = i;
                }
            }
            if (near >= 0) {
                v.shut(deep, near, eyes[near]);
            }
        }
        photo.getNbt().putInt("Faded", Diver.PHOTO_HOLDS);
        deep.playSound(null, p.getBlockPos(), DeepSounds.DEVELOP, SoundCategory.PLAYERS, 1.0F, 0.8F);
        DeepDeeds.give(p, "photo_shown");
        return true;
    }

    private void struck(ServerWorld deep, ServerPlayerEntity by, float amount) {
        int many = Math.max(1, this.here(deep).size());
        if (this.state == Rig.LAST) {
            // that only wakes her
            this.still = 0;
            this.open += 2.0F;
            return;
        }
        this.blows += amount;
        while (this.blows >= BLOWS_SHUT && BLOWS_SHUT > 0) {
            this.blows -= BLOWS_SHUT;
            Vec3d[] eyes = eyes(this.she);
            int near = -1;
            for (int i = 0; i < eyes.length; i++) {
                if (!this.isShut(i) && (near < 0 || eyes[i].squaredDistanceTo(by.getEyePos()) < eyes[near].squaredDistanceTo(by.getEyePos()))) {
                    near = i;
                }
            }
            if (near >= 0) {
                this.shut(deep, near, eyes[near]);
            }
        }
        if (this.state == Rig.HOLDS && (this.shaken += amount) >= SHAKES * (0.5F + 0.5F * many)) {
            this.open = Math.max(0.0F, this.open - 2.0F);
            this.enter(Rig.RISES);
        } else if (this.state == Rig.DREAMS && this.t > 30) {
            this.enter(Rig.RISES);
        }
    }

    // ---- the bells
    /** One of the seven bells was rung by somebody. Told by {@link Lullaby}, which knows how far the tune has got: right, wrong, or the whole of it. */
    void rung(ServerWorld deep, boolean right, boolean whole) {
        if (this.state == Rig.STARTLED || this.state == Rig.LAST || this.state == Rig.FOLDS) {
            return;
        }
        this.open = MathHelper.clamp(this.open + (right ? -BELL_LOWERS : BELL_LIFTS), 0.0F, 99.0F);
        if (whole) {
            this.enter(Rig.DREAMS);
            this.sound(deep, DeepSounds.LULLABY_WHOLE, 3.0F, 1.0F);
        }
    }

    // ---- as time goes
    private void sound(ServerWorld deep, SoundEvent what, float loud, float high) {
        deep.playSound(null, this.at.x, this.at.y, this.at.z, what, SoundCategory.HOSTILE, loud, high);
    }

    private void tick(ServerWorld deep) {
        List<ServerPlayerEntity> here = this.here(deep);
        if (this.state == Rig.STARTLED && this.t > CARRIES_AT || this.state == Rig.FOLDS && this.t >= 120) {
            // they are on their way from one place to the next, and she waits for nobody
            this.t++;
            this.does(deep, here, null);
            return;
        }
        if (here.isEmpty() && this.arrived(deep)) {
            if (++this.alone > 160) {
                this.leave(deep);
            }
            this.players(here);
            return;
        }
        this.alone = 0;
        if (this.she == null || this.she.isRemoved()) {
            if (!loaded(deep, this.at)) {
                return;
            }
            this.she = DeepThings.INSOMNIA.create(deep);
            this.she.stand(this.at, this.turn);
            this.she.does(this.state);
            this.she.shut(this.low, this.high);
            deep.spawnEntity(this.she);
        }
        this.t++;
        ServerPlayerEntity target = this.target(here);
        this.she.looks(target);
        this.moves(deep, target);
        this.shine(deep, here);
        this.does(deep, here, target);
        if (this.over) {
            return;
        }
        this.lid(deep, here);
        this.dust(deep, here);
        this.players(here);
        if (this.frame == Frame.WALL && --this.tearIn <= 0) {
            this.tearIn = TEARS;
            TearEntity tear = DeepThings.TEAR.create(deep);
            if (tear.start(this.ocean)) {
                deep.spawnEntity(tear);
            }
        }
    }

    private void players(List<ServerPlayerEntity> here) {
        for (ServerPlayerEntity p : new ArrayList<>(this.bar.getPlayers())) {
            if (!here.contains(p)) {
                this.bar.removePlayer(p);
            }
        }
        here.forEach(this.bar::addPlayer);
        this.bar.setPercent(MathHelper.clamp(this.awake() / 100.0F, 0.0F, 1.0F));
    }

    private void does(ServerWorld deep, List<ServerPlayerEntity> here, ServerPlayerEntity target) {
        int many = Math.max(1, here.size());
        if (this.state != Rig.STARTLED && this.state != Rig.LAST && this.state != Rig.FOLDS) {
            if (this.frame == Frame.FACE && this.awake() <= TURNS_AT || this.frame == Frame.WALL && this.awake() <= ENTERS_AT) {
                this.startled(deep);
                return;
            }
            if (this.awake() == 0) {
                this.still = 0;
                this.enter(Rig.LAST);
                this.sound(deep, DeepSounds.INSOMNIA_STARTLED, 2.0F, 0.8F);
                // (from now on one is to lie still: her thoughts have shut their eyes with the last of hers)
                deep.getEntitiesByClass(ThoughtEntity.class, new Box(this.at, this.at).expand(90.0), th -> !th.sleeps()).forEach(ThoughtEntity::nods);
                return;
            }
        }
        switch (this.state) {
            case Rig.HOLDS -> {
                int q = this.t % Rig.BEAT;
                if (this.t > 12 && q == Rig.UP) {
                    this.sound(deep, DeepSounds.INSOMNIA_WING, 1.4F, 0.8F);
                }
                if (this.t > 12 && q == Rig.DOWN) {
                    this.open += BEAT_LIFTS / 100.0F * (0.5F + 0.5F * this.awake() / 100.0F) * (1.0F + 0.30F * (many - 1));
                    this.sound(deep, DeepSounds.LID_LIFT, 1.8F, 0.9F + this.open * 0.002F);
                    this.shove(here, this.at, 7.5, 0.42, 0);
                }
                if (this.t > 180 + 12 * (100 - this.awake()) / 10) {
                    this.enter(Rig.RISES);
                }
            }
            case Rig.RISES -> {
                if (this.t == 2) {
                    this.sound(deep, DeepSounds.INSOMNIA_WING, 1.6F, 1.0F);
                    this.attacks = 0;
                    this.wants = this.frame == Frame.FACE ? 1 : 2;
                }
                if (this.t >= 30) {
                    this.enter(Rig.FLIES);
                }
            }
            case Rig.COMES -> {
                if (this.t >= 74) {
                    this.attacks = 0;
                    this.wants = 1;
                    this.enter(Rig.FLIES);
                }
            }
            case Rig.FLIES -> {
                if (this.t % 17 == 4) {
                    this.sound(deep, DeepSounds.INSOMNIA_WING, 1.2F, 0.95F + deep.getRandom().nextFloat() * 0.1F);
                }
                if (this.attacks < this.wants && this.t >= 26 && target != null) {
                    this.attack(deep, target);
                } else if (this.attacks >= this.wants && this.t >= 34) {
                    this.enter(Rig.LANDS);
                }
            }
            case Rig.LANDS -> {
                if (this.t >= 40) {
                    this.sound(deep, DeepSounds.INSOMNIA_AMBIENT, 1.2F, 1.0F);
                    this.enter(Rig.HOLDS);
                }
            }
            case Rig.GUST -> {
                if (this.t == Rig.BLOWS) {
                    this.sound(deep, DeepSounds.INSOMNIA_GUST, 2.4F, 1.0F);
                    this.gust(deep, here, target);
                }
                this.after(Rig.GUST_LASTS);
            }
            case Rig.DUST -> {
                if (this.t % 4 == 1 && this.t < 54) {
                    double side = (this.t / 4 % 3 - 1) * 2.6;
                    Vec3d across = this.heading.subtract(this.from).crossProduct(this.up()).normalize().multiply(side);
                    this.dust.add(new double[]{this.at.x + across.x, this.at.y - 1.6, this.at.z + across.z, this.t % 8 < 4 ? 0.0 : 1.6});
                }
                if (this.t == 3) {
                    this.sound(deep, DeepSounds.INSOMNIA_DUST, 1.8F, 1.0F);
                }
                this.after(58);
            }
            case Rig.GAZE -> this.gaze(deep, here, target);
            case Rig.THINKS -> {
                if (this.t == Rig.THINKS_AT) {
                    this.thinks(deep, here);
                }
                this.after(Rig.THINKS_LASTS);
            }
            case Rig.DREAMS -> {
                if (this.t % 50 == 44) {
                    this.sound(deep, DeepSounds.INSOMNIA_SLEEPS, 1.4F, 1.0F);
                }
                if (this.t >= SONG_LASTS + 38) {
                    this.enter(Rig.HOLDS);
                }
            }
            case Rig.STARTLED -> this.turns(deep, here);
            case Rig.LAST -> this.last(deep, here);
            case Rig.FOLDS -> {
                if (this.t == 78) {
                    this.sound(deep, DeepSounds.SLEEPER_SIGH, 4.0F, 1.0F);
                }
                if (this.t == 120) {
                    this.carry(deep, here, Frame.FACE);
                }
                if (this.t >= 138 && this.arrived(deep)) {
                    this.won(deep);
                }
            }
            default -> this.enter(Rig.RISES);
        }
    }

    private void after(int ticks) {
        if (this.t >= ticks) {
            this.attacks++;
            this.phase = this.nearest();
            this.enter(Rig.RISES);
            this.t = 3;                                                      // (she has only been out of her round, not off her lid)
        }
    }

    /** At which point of her round she is nearest to it now. */
    private double nearest() {
        double best = 0.0, far = Double.MAX_VALUE;
        for (int i = 0; i < 32; i++) {
            double a = i * Math.PI / 16.0, d = this.round(a).squaredDistanceTo(this.at);
            if (d < far) {
                far = d;
                best = a;
            }
        }
        return best;
    }

    private void attack(ServerWorld deep, ServerPlayerEntity target) {
        int[] all = this.frame == Frame.WITHIN ? new int[]{Rig.GUST, Rig.THINKS, Rig.GAZE} : new int[]{Rig.GUST, Rig.DUST, Rig.THINKS, Rig.GAZE};
        int next;
        do {
            next = all[deep.getRandom().nextInt(all.length)];
        } while (next == this.lastDone);
        this.attack(deep, target, next);
    }

    /** She goes for this one, in this way. */
    public void attack(ServerWorld deep, ServerPlayerEntity target, int next) {
        if (this.she == null) {
            return;
        }
        this.lastDone = next;
        if (next == Rig.DUST) {
            Vec3d over = target.getPos().add(this.up().multiply(9.0)), way = over.subtract(this.at);
            this.heading = this.at.add(way.multiply(1.0 + 12.0 / Math.max(12.0, way.length())));
        } else if (next == Rig.GAZE) {
            // the wing that has more eyes open
            int left = 0, right = 0;
            for (int i = 0; i < Rig.EYES_ALL; i++) {
                left += !this.isShut(i) && Rig.side(i) == 0 ? 1 : 0;
                right += !this.isShut(i) && Rig.side(i) == 1 ? 1 : 0;
            }
            this.wing = left > right || left == right && deep.getRandom().nextBoolean() ? 0 : 1;
            this.she.wing(this.wing);
            this.mark = target.getPos().add(0.0, 0.9, 0.0);
            this.she.mark(this.mark);
        }
        this.enter(next);
    }

    /** Pushes away whoever is so near to a spot; and takes some of their memory with it. */
    private void shove(List<ServerPlayerEntity> here, Vec3d from, double reach, double hard, int hurts) {
        for (ServerPlayerEntity p : here) {
            Vec3d way = p.getPos().add(0.0, 0.9, 0.0).subtract(from);
            double far = way.length();
            if (far > reach || p.isCreative() && p.getAbilities().flying) {
                continue;
            }
            Vec3d v = way.multiply(hard * (1.0 - far / reach * 0.55) / Math.max(0.6, far) * Gifts.pushed(p));
            p.addVelocity(v.x, v.y + 0.04, v.z);
            p.velocityModified = true;
            if (hurts > 0) {
                p.damage(p.getDamageSources().mobAttack(this.she), hurts);
                Memory.take(p, 4);
            }
        }
    }

    private void gust(ServerWorld deep, List<ServerPlayerEntity> here, ServerPlayerEntity target) {
        Vec3d f = target == null ? new Vec3d(0.0, 0.0, 1.0) : target.getEyePos().subtract(this.at).normalize();
        List<ServerPlayerEntity> before = new ArrayList<>(here);
        before.removeIf(p -> p.getEyePos().subtract(this.at).normalize().dotProduct(f) < 0.45);
        this.shove(before, this.at, 34.0, 2.1, GUST_HURTS);
        for (int i = 0; i < 26; i++) {
            double a = i * 2.4, r = 0.5 + i % 5 * 0.6;
            Vec3d side = f.crossProduct(this.up()).normalize(), up = side.crossProduct(f), p = this.at.add(f.multiply(2.5)).add(side.multiply(Math.cos(a) * r)).add(up.multiply(Math.sin(a) * r)), v = f.add(side.multiply(Math.cos(a) * 0.3)).add(up.multiply(Math.sin(a) * 0.3));
            deep.spawnParticles(DeepThings.DUST, p.x, p.y, p.z, 0, v.x, v.y, v.z, 1.1);
        }
    }

    /** The eyes of one wing look at one spot, all at once. One sees whither; and then it is hot there. */
    private void gaze(ServerWorld deep, List<ServerPlayerEntity> here, ServerPlayerEntity target) {
        if (this.t < Rig.STRIKES - 18 && target != null) {
            this.mark = this.mark.lerp(target.getPos().add(0.0, 0.9, 0.0), 0.16);
        }
        this.she.mark(this.mark);
        if (this.t == 4) {
            this.sound(deep, DeepSounds.INSOMNIA_GAZE, 2.0F, 1.0F);
        }
        if (this.t == Rig.STRIKES) {
            deep.playSound(null, this.mark.x, this.mark.y, this.mark.z, DeepSounds.INSOMNIA_FLASH, SoundCategory.HOSTILE, 1.8F, 1.0F);
            int open = 0;
            for (int i = 0; i < Rig.EYES_ALL; i++) {
                open += !this.isShut(i) && Rig.side(i) == this.wing ? 1 : 0;
            }
            float hurts = GAZE_HURTS * (0.4F + 0.6F * open / Rig.SIDE);
            for (ServerPlayerEntity p : here) {
                if (p.getPos().add(0.0, 0.9, 0.0).distanceTo(this.mark) < 2.7 && p.canSee(this.she)) {
                    if (p.damage(p.getDamageSources().mobAttack(this.she), hurts)) {
                        Memory.take(p, 10);
                    }
                }
            }
        }
        this.after(Rig.GAZE_LASTS);
    }

    private void thinks(ServerWorld deep, List<ServerPlayerEntity> here) {
        int there = deep.getEntitiesByClass(ThoughtEntity.class, new Box(this.at, this.at).expand(70.0), e -> !e.isRemoved()).size(), many = Math.min(2 + this.frame + here.size(), 7 - there);
        this.sound(deep, DeepSounds.THOUGHT, 1.8F, 0.8F);
        for (int i = 0; i < many && !here.isEmpty(); i++) {
            ThoughtEntity th = DeepThings.THOUGHT.create(deep);
            Vector3f f = new Vector3f(0.0F, 0.2F, -3.4F).rotate(this.turn);
            th.refreshPositionAndAngles(this.at.x + f.x + (deep.getRandom().nextDouble() - 0.5) * 2.0, this.at.y + f.y, this.at.z + f.z + (deep.getRandom().nextDouble() - 0.5) * 2.0, 0.0F, 0.0F);
            th.of(deep.getRandom().nextInt(ThoughtEntity.LINES), here.get(i % here.size()));
            th.setVelocity(f.x * 0.12, 0.1, f.z * 0.12);
            deep.spawnEntity(th);
        }
    }

    private void dust(ServerWorld deep, List<ServerPlayerEntity> here) {
        for (var it = this.dust.iterator(); it.hasNext();) {
            double[] d = it.next();
            d[1] -= 0.055;
            d[3] += 1.0;
            if (d[3] > 150.0) {
                it.remove();
                continue;
            }
            if ((int)d[3] % 3 == 0) {
                deep.spawnParticles(DeepThings.DUST, d[0], d[1], d[2], 2, 0.8, 0.5, 0.8, 0.0);
            }
            if ((int)d[3] % 10 == 0) {
                for (ServerPlayerEntity p : here) {
                    if (p.squaredDistanceTo(d[0], d[1] - 0.9, d[2]) < 3.2 && p.damage(p.getDamageSources().mobAttack(this.she), DUST_HURTS)) {
                        p.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 50, 1, true, false, true));
                        Memory.take(p, 2);
                    }
                }
            }
        }
    }

    /** How far the lid is. */
    private void lid(ServerWorld deep, List<ServerPlayerEntity> here) {
        float many = 1.0F + 0.30F * (Math.max(1, here.size()) - 1), awake = this.awake() / 100.0F;
        if (this.state == Rig.HOLDS) {
            this.open += LIFTS / 2000.0F * (0.4F + 0.6F * awake) * many;
        } else if (this.state == Rig.DREAMS) {
            this.open -= SONG_LOWERS / (float)Math.max(1, SONG_LASTS);
        } else if (this.state != Rig.LAST) {
            this.open -= SINKS / 2000.0F;
        }
        this.open = Math.max(this.frame == Frame.WITHIN && this.state != Rig.FOLDS ? 24.0F : 0.0F, this.open);
        if (this.state == Rig.FOLDS) {
            this.open = Math.max(0.0F, this.open - 0.9F);
        }
        if (this.open >= 100.0F) {
            this.lost(deep, here);
            return;
        }
        this.she.open(this.open / 100.0F);
        if (this.frame == Frame.WITHIN) {
            WithinEntity eye = this.within(deep);
            if (eye != null) {
                eye.open(this.open / 100.0F);
            }
            if (this.t % 40 == 1) {
                here.forEach(DeepNet::sleepers);
            }
        } else {
            LidEntity lid = lids(deep, this.ocean, this.frame);
            if (lid != null) {
                lid.open(this.state == Rig.STARTLED ? 0.0F : this.open / 100.0F);
            }
        }
    }

    private WithinEntity within(ServerWorld deep) {
        Vec3d at = Frame.middle(this.ocean, Frame.WITHIN);
        if (!loaded(deep, at)) {
            return null;
        }
        List<WithinEntity> all = deep.getEntitiesByClass(WithinEntity.class, new Box(at, at).expand(4.0), e -> !e.isRemoved());
        if (!all.isEmpty()) {
            return all.get(0);
        }
        WithinEntity eye = DeepThings.WITHIN.create(deep);
        eye.of(this.ocean);
        deep.spawnEntity(eye);
        return eye;
    }

    // ---- from one place to the next
    private void startled(ServerWorld deep) {
        this.enter(Rig.STARTLED);
        this.sound(deep, DeepSounds.INSOMNIA_STARTLED, 2.6F, 1.0F);
        this.dust.clear();
        // the ground of the next place wakes in the meantime
        ready(deep, this.ocean, this.frame + 1);
    }

    static void ready(ServerWorld deep, Ocean ocean, int frame) {
        BlockPos p = BlockPos.ofFloored(Frame.comes(ocean, frame, 0));
        deep.getChunkManager().addTicket(ChunkTicketType.PORTAL, new ChunkPos(p), 4, p);
    }

    private void turns(ServerWorld deep, List<ServerPlayerEntity> here) {
        if (this.t == 12) {
            this.sound(deep, this.frame == Frame.FACE ? DeepSounds.SLEEPER_TURNS : DeepSounds.LID_LIFT, 4.0F, this.frame == Frame.FACE ? 1.0F : 0.7F);
        }
        if (this.t == CARRIES_AT) {
            this.carry(deep, here, this.frame + 1);
        }
        if (this.t >= STARTLED_LASTS && this.arrived(deep)) {
            this.move(deep, this.frame + 1);
        }
    }

    /** She and what belongs to her is in another place now. */
    private void move(ServerWorld deep, int to) {
        this.tidy(deep);
        this.frame = to;
        if (this.she != null) {
            this.she.discard();
        }
        this.she = null;
        this.past.clear();
        this.open = to == Frame.WITHIN ? 46.0F : to == Frame.WALL ? 12.0F : 0.0F;
        this.phase = 2.2;
        this.at = this.round(this.phase).add(Frame.way(to, 0.0, 0.0, 1.0).multiply(to == Frame.WITHIN ? 4.0 : 26.0));
        this.tearIn = 260;
        Lullaby.stops(this.ocean);
        this.enter(Rig.COMES);
    }

    /** Takes everybody who is there along, behind the haze. */
    private void carry(ServerWorld deep, List<ServerPlayerEntity> here, int to) {
        int n = 0;
        this.carried.clear();
        ready(deep, this.ocean, to);
        for (ServerPlayerEntity p : here) {
            Vec3d spot = Frame.comes(this.ocean, to, n++);
            UUID who = p.getUuid();
            this.carried.add(who);
            p.stopRiding();
            Deep.behindVeil(p, () -> Ground.comes(deep, BlockPos.ofFloored(spot), 1), () -> {
                this.carried.remove(who);
                DeepNet.veil(p, true);
                deep.getChunk(BlockPos.ofFloored(spot));
                SleepManager.move(p, deep, spot.x, spot.y, spot.z, Frame.looks(to), 0.0F);
                p.setVelocity(Vec3d.ZERO);
                p.velocityModified = true;
            });
        }
    }

    /** Whether nobody is on the way any more. Whoever has woken, died or left the game behind the haze does not come, and is not waited for. */
    private boolean arrived(ServerWorld deep) {
        this.carried.removeIf(u -> {
            ServerPlayerEntity p = deep.getServer().getPlayerManager().getPlayer(u);
            return p == null || !Deep.waits(p);
        });
        return this.carried.isEmpty();
    }

    // ---- the end
    /** Only her own two eyes are open yet, and a light makes them only wider. One puts it out, and keeps still, all together; and after a while they shut. */
    private void last(ServerWorld deep, List<ServerPlayerEntity> here) {
        boolean quiet = this.t > 44, light = false;
        for (ServerPlayerEntity p : here) {
            boolean shines = shines(p);
            light |= shines;
            quiet &= !shines && Math.hypot(p.getX() - p.prevX, p.getZ() - p.prevZ) < 0.035 && Math.abs(p.getY() - p.prevY) < 0.06 && !p.handSwinging;
        }
        this.still = quiet ? this.still + 1 : Math.max(0, this.still - 4);
        this.open += light ? 0.045F : 0.0F;
        this.she.calms(MathHelper.clamp(this.still / (float)Math.max(1, STILL), 0.0F, 1.0F));
        if (this.t % 60 == 20 && light) {
            this.sound(deep, DeepSounds.INSOMNIA_AMBIENT, 1.4F, 1.15F);
        }
        if (this.still >= STILL) {
            this.enter(Rig.FOLDS);
            this.sound(deep, DeepSounds.INSOMNIA_FOLDS, 2.4F, 1.0F);
        }
    }

    private void won(ServerWorld deep) {
        this.tidy(deep);
        if (this.she != null) {
            this.she.discard();
        }
        boolean first = !this.ocean.calm;
        this.ocean.calm = true;
        Ocean.dirty();
        this.frame = Frame.FACE;
        Vec3d on = Frame.middle(this.ocean, Frame.FACE);
        for (ServerPlayerEntity p : this.here(deep)) {
            Diver diver = Diver.of(p);
            boolean new_ = diver.done(p, Sleeper.LAYER);
            Memory.give(p, 100);
            Diver.log(p, "deep_insomnia");
            Diver.log(p, "deep_sleeper");
            DeepDeeds.give(p, "insomnia");
            com.windykindy49.dreamrift.core.DreamerState.of(p).bump("wins.deep_insomnia", 1);
            p.addExperience(new_ ? 400 : 120);
            p.getInventory().offerOrDrop(new_ ? new ItemStack(DeepThings.TIN) : new ItemStack(DeepThings.PEARL, 3));
            if (com.windykindy49.dreamrift.block.Keepsakes.due(com.windykindy49.dreamrift.core.DreamerState.of(p), "insomnia", p.getRandom())) {
                p.getInventory().offerOrDrop(new ItemStack(DeepThings.FOLDED_ITEM));
            }
            com.windykindy49.dreamrift.core.Sonnik.learn(p, "deep_names");
        }
        deep.playSound(null, on.x, on.y, on.z, DeepSounds.SLEEPER_SIGH, SoundCategory.NEUTRAL, 5.0F, 0.9F);
        if (first) {
            Smile.begins(this.ocean, true);
        }
        Dawns.blows(deep.getServer());
        this.bar.clearPlayers();
        this.over = true;
    }

    /** The lid is open. Everybody wakes; what was gathered stays at the bottom; and up there, for a day, it does not know any more when it is to grow light. */
    private void lost(ServerWorld deep, List<ServerPlayerEntity> here) {
        this.sound(deep, DeepSounds.LID_OPEN, 5.0F, 1.0F);
        for (ServerPlayerEntity p : new ArrayList<>(here)) {
            Diver.log(p, "deep_insomnia");
            DeepDeeds.give(p, "wide_awake");
            Diver.of(p).talk |= com.windykindy49.dreamrift.deep.Ferry.WOKE;
            if (SleepManager.isAsleep(p)) {
                Lost.tell(p, Lost.sink(p));
                p.stopRiding();
                SleepManager.wake(p, SleepManager.Wake.ENDED, 0.0F, null);
            }
        }
        if (this.ocean.calm) {
            this.ocean.calm = false;
            Ocean.dirty();
            Smile.begins(this.ocean, false);
        }
        Dawns.falter(deep.getServer());
        this.leave(deep);
    }

    /** Whatever she has let out, and what stood open. */
    private void tidy(ServerWorld deep) {
        this.dust.clear();
        Vec3d c = Frame.middle(this.ocean, this.frame);
        for (Entity e : deep.getOtherEntities(null, new Box(c, c).expand(90.0), e -> e instanceof ThoughtEntity || e instanceof TearEntity || e instanceof WithinEntity)) {
            e.discard();
        }
        if (this.frame != Frame.WITHIN) {
            LidEntity lid = lids(deep, this.ocean, this.frame);
            if (lid != null) {
                lid.open(0.0F);
            }
        }
    }

    /** Nobody is there any more: she sits down again where she sat, with all her eyes open. */
    private void leave(ServerWorld deep) {
        this.tidy(deep);
        this.players(List.of());
        this.bar.clearPlayers();
        if (this.she != null) {
            this.she.discard();
        }
        this.over = true;
    }

    // ---- for the checks
    public int frame() {
        return this.frame;
    }

    public int state() {
        return this.state;
    }

    public float open() {
        return this.open;
    }

    public void open(float open) {
        this.open = open;
    }

    public InsomniaEntity she() {
        return this.she;
    }

    /** Shuts so many of them at once. */
    public void shuts(ServerWorld deep, int many) {
        if (this.she == null) {
            return;
        }
        Vec3d[] eyes = eyes(this.she);
        for (int i = 0; i < Rig.EYES_ALL && many > 0; i++) {
            if (!this.isShut(i)) {
                this.shut(deep, i, eyes[i]);
                many--;
            }
        }
    }

    public void does(int state) {
        this.enter(state);
    }

    public static Vec3d[] eyesOf(InsomniaEntity she) {
        return eyes(she);
    }
}
