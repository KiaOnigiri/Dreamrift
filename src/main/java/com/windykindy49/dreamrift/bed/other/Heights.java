package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.DreadEntity;
import com.windykindy49.dreamrift.bed.entity.GadgetEntity;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Nursery;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/**
 * Height. The floor goes, tile after tile, and there is nothing under it but the dark, and somebody who stands in the dark on legs that have no end. She puts her head up through a hole and looks about;
 * and she takes the tile from under whoever looks down. Whoever falls falls for long, and comes out from under the ceiling, as one does in dreams of falling. But it is only height as long as it is hard
 * down there: with seven pillows it is a bed.
 */
public final class Heights extends Fright {
    /** How wide a tile is, how many pillows it takes. */
    static final int SIDE = 4, PILLOWS = 11;
    public static int NEED = 7;
    /** How much more afraid it grows each second; for each who falls; and how much each pillow takes away. */
    static float A_SECOND = 0.50F, A_FALL = 10.0F, A_PILLOW = 7.0F;
    private static final int NI = (Nursery.X1 + 1) / SIDE, NJ = (Nursery.Z1 - Nursery.Z0 + 1) / SIDE;
    private final BlockState[] floor = new BlockState[(Nursery.X1 + 1) * (Nursery.Z1 - Nursery.Z0 + 1)];
    /** Which tiles are free to go, which are kept for one to get about by, and which are gone. */
    private final boolean[] free = new boolean[NI * NJ], kept = new boolean[NI * NJ], gone = new boolean[NI * NJ];
    private final ArrayDeque<Integer> order = new ArrayDeque<>();
    private int every = 5, soft, at, rest;
    private boolean over;
    private DreadEntity heron;
    private UUID watched;
    private int[] hole;
    /** The tile she is after just now. */
    private int prey = -1;
    private final Map<UUID, Integer> looks = new HashMap<>();

    Heights(Visit v) {
        super(v);
    }

    private static int cell(int x, int z) {
        return (z - Nursery.Z0) * (Nursery.X1 + 1) + x;
    }

    private static int tile(double x, double z) {
        int i = MathHelper.floor(x) / SIDE, j = (MathHelper.floor(z) - Nursery.Z0) / SIDE;
        return x < 0 || z < Nursery.Z0 || i >= NI || j >= NJ ? -1 : j * NI + i;
    }

    private static double midX(int t) {
        return t % NI * SIDE + SIDE * 0.5;
    }

    private static double midZ(int t) {
        return Nursery.Z0 + t / NI * SIDE + SIDE * 0.5;
    }

    @Override
    void set() {
        for (int x = 0; x <= Nursery.X1; x++) {
            for (int z = Nursery.Z0; z <= Nursery.Z1; z++) {
                this.floor[cell(x, z)] = this.v.world().getBlockState(this.v.pos(x, -1, z));
            }
        }
        // pillows wherever pillows get to
        List<int[]> at = new ArrayList<>();
        for (int i = 0; i + 1 < this.v.ledges.size() && at.size() < 5; i++) {
            at.add(this.v.ledges.get(i));
        }
        for (int[] s : this.spots(PILLOWS - at.size(), 14.0)) {
            at.add(new int[]{s[0], 0, s[1]});
        }
        for (int[] p : at) {
            this.v.keep(this.v.gadget(GadgetEntity.Kind.PILLOW), p[0] + 0.5, p[1] + 0.1, p[2] + 0.5, (p[0] * 37 + p[2] * 11) % 360);
        }
    }

    @Override
    void dark() {
        Random dice = new Random(this.v.seed + 5);
        for (int t = 0; t < this.free.length; t++) {
            boolean bare = true;
            int x0 = t % NI * SIDE, z0 = Nursery.Z0 + t / NI * SIDE;
            for (int x = x0; x < x0 + SIDE; x++) {
                for (int z = z0; z < z0 + SIDE; z++) {
                    bare &= x > 0 && x < Nursery.X1 && z > Nursery.Z0 && z < Nursery.Z1 && this.v.world().getBlockState(this.v.pos(x, 0, z)).isAir() && this.v.world().getBlockState(this.v.pos(x, 1, z)).isAir();
                }
            }
            this.free[t] = bare;
        }
        // from the wardrobe there stays a way to the bed, to whoever lives here, and to each of the places something lies in: narrow, and not straight
        int from = tile(Nursery.ENTRY[0], Nursery.ENTRY[2]);
        List<Integer> to = new ArrayList<>(List.of(tile(62, 157), tile(56, 205), tile(Visit.HOST[0], Visit.HOST[2])));
        for (List<int[]> some : List.of(this.v.taken, this.v.feet)) {
            for (int[] s : some) {
                to.add(tile(s[0], s[1]));
            }
        }
        for (int goal : to) {
            this.keeps(from, goal, dice);
        }
        List<Integer> all = new ArrayList<>(), last = new ArrayList<>();
        for (int t = 0; t < this.free.length; t++) {
            if (this.free[t]) {
                (this.kept[t] ? last : all).add(t);
            }
        }
        Collections.shuffle(all, dice);
        Collections.shuffle(last, dice);
        this.order.addAll(all);
        this.every = Math.max(2, 2800 / Math.max(1, all.size()));
        this.heron = new DreadEntity(BedEntities.DREAD, this.v.world());
        this.heron.of(Dread.HEIGHT);
        this.v.keep(this.heron, 80.0, -14.0, 184.0, 0.0F);
        this.rest = 160;
    }

    /** Keeps the tiles of one way from here to there; what stands in between is gone round. */
    private void keeps(int from, int goal, Random dice) {
        if (from < 0 || goal < 0) {
            return;
        }
        int[] back = new int[this.free.length];
        java.util.Arrays.fill(back, -2);
        ArrayDeque<Integer> todo = new ArrayDeque<>();
        todo.add(from);
        back[from] = -1;
        int[][] ways = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!todo.isEmpty() && back[goal] == -2) {
            // (not always the first of them, so that the way is not a straight one)
            int t = dice.nextInt(3) == 0 ? todo.pollLast() : todo.pollFirst();
            int off = dice.nextInt(4);
            for (int k = 0; k < 4; k++) {
                int[] w = ways[(k + off) % 4];
                int i = t % NI + w[0], j = t / NI + w[1], n = j * NI + i;
                if (i >= 0 && j >= 0 && i < NI && j < NJ && back[n] == -2 && (this.free[n] || n == goal)) {
                    back[n] = t;
                    todo.add(n);
                }
            }
        }
        for (int t = goal; t >= 0 && back[t] != -2; t = back[t]) {
            this.kept[t] = true;
        }
    }

    /** Whether nothing stands beside this tile either. */
    private boolean roomy(int t) {
        for (int j = -1; j <= 1; j++) {
            for (int i = -1; i <= 1; i++) {
                int x = t % NI + i, z = t / NI + j;
                if (x < 0 || z < 0 || x >= NI || z >= NJ || !this.free[z * NI + x]) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Where she puts her head up the tiles about her neck come loose, those of the ways excepted. */
    private void widens(int t, List<ServerPlayerEntity> in) {
        for (int k = 0; k < 9 && t >= 0; k++) {
            int x = t % NI + k % 3 - 1, z = t / NI + k / 3 - 1, n = z * NI + x;
            if (x >= 0 && z >= 0 && x < NI && z < NJ && !this.kept[n] && !this.trodden(n, in)) {
                this.takes(n);
            }
        }
    }

    private void takes(int t) {
        if (t < 0 || this.gone[t] || !this.free[t]) {
            return;
        }
        this.gone[t] = true;
        int x0 = t % NI * SIDE, z0 = Nursery.Z0 + t / NI * SIDE;
        this.event(TILE, b -> {
            b.writeVarInt(x0);
            b.writeVarInt(z0);
        });
        for (int x = x0; x < x0 + SIDE; x++) {
            for (int z = z0; z < z0 + SIDE; z++) {
                this.v.world().setBlockState(this.v.pos(x, -1, z), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            }
        }
        if (this.v.world().random.nextInt(3) == 0) {
            this.v.sound(BedSounds.TILE_FALLS, this.v.at(x0 + 2, 0, z0 + 2), 1.4F, 0.8F + this.v.world().random.nextFloat() * 0.4F);
        }
    }

    private boolean trodden(int t, List<ServerPlayerEntity> in) {
        for (ServerPlayerEntity p : in) {
            Vec3d l = this.v.local(p);
            if (this.holds(l) == t && l.y < 3.0) {
                return true;
            }
        }
        return false;
    }

    private static final double[][] HEELS = {{0.3, 0.0}, {-0.3, 0.0}, {0.0, 0.3}, {0.0, -0.3}, {0.3, 0.3}, {-0.3, 0.3}, {0.3, -0.3}, {-0.3, -0.3}};

    /** The tile that holds whoever stands there: the one under them, or, if they lean out over the edge, the one their heels are on. */
    private int holds(Vec3d l) {
        int t = tile(l.x, l.z);
        for (double[] h : HEELS) {
            if (t >= 0 && !this.gone[t]) {
                break;
            }
            int o = tile(l.x + h[0], l.z + h[1]);
            t = o >= 0 && !this.gone[o] ? o : t;
        }
        return t;
    }

    @Override
    void tick(List<ServerPlayerEntity> in) {
        int now = this.v.ticks();
        if (now % this.every == 0 && !this.order.isEmpty()) {
            int t = this.order.poll();
            if (this.trodden(t, in)) {
                this.order.add(t);
            } else {
                this.takes(t);
            }
        }
        if (now % 20 == 0) {
            this.v.frighten(A_SECOND);
        }
        this.falls(in);
        this.heron(in);
    }

    /** Whoever has gone down through the floor comes out of the ceiling. */
    private void falls(List<ServerPlayerEntity> in) {
        for (ServerPlayerEntity p : in) {
            p.fallDistance = 0.0F;
            Vec3d l = this.v.local(p);
            if (l.y > -11.0 || p.isSpectator()) {
                continue;
            }
            int best = -1;
            double least = 1.0E9;
            for (int t = 0; t < this.free.length; t++) {
                double far = flat(midX(t), midZ(t), l.x, l.z);
                if (this.free[t] && !this.gone[t] && far < least) {
                    least = far;
                    best = t;
                }
            }
            Vec3d to = best < 0 ? this.v.at(Nursery.ENTRY[0], 60.0, Nursery.ENTRY[2]) : this.v.at(midX(best), Nursery.H - 3.0, midZ(best));
            p.networkHandler.requestTeleport(to.x, to.y, to.z, p.getYaw(), p.getPitch());
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.SLOW_FALLING, 30, 0, false, false, false));
            p.playSound(BedSounds.FALLING, net.minecraft.sound.SoundCategory.AMBIENT, 0.9F, 1.0F);
            this.v.frighten(A_FALL);
        }
    }

    /** Whether what this one looks at is nothing: the dark under the floor. */
    private boolean looksDown(ServerPlayerEntity p) {
        if (p.getPitch() < 24.0F || p.isSpectator()) {
            return false;
        }
        Vec3d eye = p.getEyePos(), to = eye.add(p.getRotationVec(1.0F).multiply(26.0));
        HitResult hit = p.getWorld().raycast(new RaycastContext(eye, to, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, p));
        double y = com.windykindy49.dreamrift.bed.Rooms.local(hit.getPos()).y;
        return y < -1.2 && (hit.getType() == HitResult.Type.MISS || y < -1.5);
    }

    /** 0 she stands below, 1 her head comes up, 2 she looks about, 3 she takes a tile, 4 she sinks, 5 she sleeps. */
    private void heron(List<ServerPlayerEntity> in) {
        DreadEntity h = this.heron;
        if (h == null) {
            return;
        }
        Vec3d at = this.v.local(h);
        this.at++;
        switch (h.state()) {
            case 0 -> {
                if (--this.rest <= 0 && !in.isEmpty()) {
                    ServerPlayerEntity p = in.get(this.v.world().random.nextInt(in.size()));
                    Vec3d l = this.v.local(p);
                    int[] best = null;
                    double least = 1.0E9;
                    for (int t = 0; t < this.gone.length; t++) {
                        // (rather a little farther off than between the legs of a table)
                        double far = flat(midX(t), midZ(t), l.x, l.z) + (this.roomy(t) ? 0.0 : 60.0);
                        if (this.gone[t] && far > 5.0 && far < least) {
                            least = far;
                            best = new int[]{(int)midX(t), (int)midZ(t)};
                        }
                    }
                    this.hole = best;
                    this.watched = p.getUuid();
                    this.rest = best == null ? 40 : 0;
                }
                if (this.hole != null) {
                    // she goes there below, slowly, with steps one feels rather than hears
                    Vec3d to = new Vec3d(this.hole[0], at.y, this.hole[1]).subtract(at);
                    if (to.length() < 0.5) {
                        h.state(1);
                        h.aim(this.hole[0] - at.x, 16.0, this.hole[1] - at.z);
                        this.at = 0;
                        this.widens(tile(this.hole[0], this.hole[1]), in);
                        this.v.sound(BedSounds.HERON_RISES, this.v.at(this.hole[0], 0, this.hole[1]), 3.0F, 1.0F);
                    } else {
                        Vec3d by = to.normalize().multiply(0.42);
                        h.setPosition(h.getPos().add(by));
                        h.setYaw((float)(MathHelper.atan2(by.z, by.x) * 57.29577951308232) - 90.0F);
                        if (this.at % 26 == 0) {
                            this.v.sound(BedSounds.HERON_STEPS, this.v.at(at.x, -6, at.z), 2.4F, 1.0F);
                        }
                    }
                }
            }
            case 1 -> {
                if (this.at > 34) {
                    h.state(2);
                    this.at = 0;
                    this.looks.clear();
                }
            }
            case 2 -> {
                h.aim(this.hole[0] - at.x + Math.sin(this.at * 0.09) * 3.0, 23.0 + Math.sin(this.at * 0.05) * 2.0, this.hole[1] - at.z + Math.cos(this.at * 0.07) * 3.0);
                if (this.at % 20 == 0 && Visit.fromBed(this.hole[0], this.hole[1]) < 20.0) {
                    this.v.frighten(0.6F);
                }
                for (ServerPlayerEntity p : in) {
                    boolean down = p.squaredDistanceTo(h) < 42.0 * 42.0 && this.looksDown(p);
                    int n = down ? this.looks.getOrDefault(p.getUuid(), 0) + 1 : 0;
                    this.looks.put(p.getUuid(), n);
                    if (n > 8) {
                        this.snaps(this.v.local(p), this.holds(this.v.local(p)));
                        this.watched = p.getUuid();
                        return;
                    }
                }
                if (this.at > 120) {
                    int t = tile(this.hole[0] + this.v.world().random.nextInt(17) - 8, this.hole[1] + this.v.world().random.nextInt(17) - 8);
                    this.watched = null;
                    if (t >= 0 && this.free[t] && !this.gone[t] && !this.kept[t] && !this.trodden(t, in)) {
                        this.snaps(new Vec3d(midX(t), 0, midZ(t)), t);
                    } else {
                        h.state(4);
                        this.at = 0;
                    }
                }
            }
            case 3 -> {
                if (this.at == 9) {
                    Vec3d head = new Vec3d(at.x + h.aim().x, 0.0, at.z + h.aim().z);
                    this.takes(this.prey);
                    this.v.sound(BedSounds.HERON_SNAPS, this.v.at(head.x, 1, head.z), 3.0F, 1.0F);
                } else if (this.at > 26) {
                    h.state(4);
                    this.at = 0;
                }
            }
            case 4 -> {
                h.aim(0.0, 3.0, 4.0);
                if (this.at > 40) {
                    h.state(0);
                    this.hole = null;
                    this.rest = 70 + this.v.world().random.nextInt(90);
                    this.at = 0;
                }
            }
            default -> {
            }
        }
    }

    private void snaps(Vec3d where, int tile) {
        Vec3d at = this.v.local(this.heron);
        this.prey = tile;
        this.heron.state(3);
        this.heron.aim(where.x - at.x, 14.6, where.z - at.z);
        this.at = 0;
    }

    /** One more pillow lies down there. */
    void soft(GadgetEntity pillow) {
        if (this.over || this.v.phase() != com.windykindy49.dreamrift.bed.night.NightRun.Phase.DARK) {
            return;
        }
        this.soft++;
        this.v.frighten(-A_PILLOW);
        this.v.sound(BedSounds.CLOTH, pillow.getPos(), 2.0F, 0.7F + this.soft * 0.06F);
    }

    @Override
    void help() {
        if (this.soft < NEED - 1) {
            // (whoever lives here has found one too, and drops it over the edge)
            this.soft++;
            this.v.frighten(-A_PILLOW);
            this.v.sound(BedSounds.CLOTH, this.v.host().getPos(), 1.6F, 1.0F);
        }
    }

    @Override
    boolean won() {
        return this.soft >= NEED;
    }

    @Override
    void ends(boolean calm) {
        this.over = true;
        this.order.clear();
        if (this.heron != null) {
            this.heron.state(calm && this.won() ? 5 : 4);
            this.heron.aim(0.0, 1.0, 3.0);
        }
    }

    /** The floor comes back, from the wall to the wardrobe. */
    @Override
    void after(List<ServerPlayerEntity> in) {
        int many = Math.max(1, this.gone.length / 50);
        for (int k = 0; k < many; k++) {
            int t = (this.v.ticks() * many + k) % this.gone.length;
            this.back(t);
        }
        this.falls(in);
        if (this.v.ticks() > 60) {
            for (int t = 0; t < this.gone.length; t++) {
                this.back(t);
            }
        }
    }

    private void back(int t) {
        if (!this.gone[t]) {
            return;
        }
        this.gone[t] = false;
        int x0 = t % NI * SIDE, z0 = Nursery.Z0 + t / NI * SIDE;
        for (int x = x0; x < x0 + SIDE; x++) {
            for (int z = z0; z < z0 + SIDE; z++) {
                this.v.world().setBlockState(this.v.pos(x, -1, z), this.floor[cell(x, z)], Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }

    @Override
    void write(PacketByteBuf buf) {
        buf.writeByte(this.soft);
    }

    /** For its tests: how many tiles are gone, and how soft it is below. */
    int[] stands() {
        int n = 0;
        for (boolean g : this.gone) {
            n += g ? 1 : 0;
        }
        return new int[]{n, this.soft, this.heron == null ? -1 : this.heron.state()};
    }

    /** So many tiles at once. */
    void drops(int n) {
        for (int i = 0; i < n && !this.order.isEmpty(); i++) {
            this.takes(this.order.poll());
        }
    }

    boolean gone(int x, int z) {
        int t = tile(x, z);
        return t >= 0 && this.gone[t];
    }

    /** The hole nearest to there. */
    int[] hole(int x, int z) {
        int best = 0;
        for (int t = 0; t < this.gone.length; t++) {
            if (this.gone[t] && (!this.gone[best] || flat(midX(t), midZ(t), x, z) < flat(midX(best), midZ(best), x, z))) {
                best = t;
            }
        }
        return new int[]{(int)midX(best), (int)midZ(best)};
    }

    /** A place by a wide hole, near there, and the way one looks from it into the hole: x, z, yaw. */
    int[] edge(int x, int z) {
        int[] best = null;
        double least = 1.0E9;
        int[][] ways = {{0, 1, 0}, {-1, 0, 90}, {0, -1, 180}, {1, 0, -90}};
        for (int t = 0; t < this.gone.length; t++) {
            int i = t % NI, j = t / NI;
            for (int[] w : ways) {
                boolean wide = this.free[t] && !this.gone[t];
                for (int k = 1; k <= 3 && wide; k++) {
                    for (int side = -1; side <= 1; side++) {
                        int a = i + w[0] * k + w[1] * side, b = j + w[1] * k + w[0] * side;
                        wide &= a >= 0 && b >= 0 && a < NI && b < NJ && this.gone[b * NI + a];
                    }
                }
                double far = flat(midX(t), midZ(t), x, z);
                if (wide && far < least) {
                    least = far;
                    // (as near to the edge as one dares)
                    best = new int[]{(int)Math.floor(midX(t) + w[0] * 1.5), (int)Math.floor(midZ(t) + w[1] * 1.5), w[2]};
                }
            }
        }
        return best == null ? new int[]{x, z, 0} : best;
    }
}
