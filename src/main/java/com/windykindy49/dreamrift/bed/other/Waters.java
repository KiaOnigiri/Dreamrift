package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.DreadEntity;
import com.windykindy49.dreamrift.bed.entity.FloatEntity;
import com.windykindy49.dreamrift.bed.entity.GadgetEntity;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Nursery;
import com.windykindy49.dreamrift.bed.room.Sheet;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Water. In the evening a tap drips; in the dark it is open, and the room fills, a hand's breadth and another. In the water is he who lives where water goes out: a pike as long as the carpet. He comes to
 * whoever swims for longer than a breath or two; what floats he takes for a thing. Three plugs there are in the floor, each on its chain, and they come out only when there is water on them.
 */
public final class Waters extends Fright {
    /** How high it rises at the most, how long each step of it takes in ticks, and how long one may be in it before he comes. */
    static final int DEEP = 10;
    public static int A_STEP = 400, SWIMS = 60;
    /** How often a chain has to be pulled. */
    static final int TUGS = 5;
    static float A_SECOND = 0.18F, A_DEPTH = 0.055F, A_BITE = 8.0F, A_BUMP = 6.0F;
    private static final int W = Nursery.X1 + 1, L = Nursery.Z1 - Nursery.Z0 + 1;
    /** Every place water gets to, in the order in which it does; and where each step of it begins. */
    private final List<BlockPos> cells = new ArrayList<>();
    private final int[] begins = new int[DEEP + 1];
    /** Where one can swim: how high it is free above the floor, for each spot. */
    private final byte[] open = new byte[W * L];
    private int wet, lower;
    private double rises;
    private final List<GadgetEntity> plugs = new ArrayList<>();
    private final Map<GadgetEntity, Integer> pulled = new HashMap<>();
    private GadgetEntity tap;
    private DreadEntity pike;
    private final Map<UUID, Integer> swims = new HashMap<>();
    private UUID after;
    private double way;
    private int rest, bump = 500;

    Waters(Visit v) {
        super(v);
    }

    @Override
    void set() {
        this.tap = this.v.gadget(GadgetEntity.Kind.TAP);
        this.v.keep(this.tap, 56.0, 15.0, Nursery.Z0 + 1.0, 0.0F);
        this.plugs.clear();
        for (int[] s : this.spots(3, 40.0)) {
            this.plugs.add(this.v.keep(this.v.gadget(GadgetEntity.Kind.PLUG), s[0] + 0.5, 0.0, s[1] + 0.5, s[0] * 7 % 360));
        }
        for (int[] s : this.spots(2, 26.0)) {
            FloatEntity f = new FloatEntity(BedEntities.FLOAT, this.v.world());
            f.of(this.v.theme);
            this.v.keep(f, s[0] + 0.5, 0.05, s[1] + 0.5, s[1] * 13 % 360);
        }
        this.cells.clear();
        double fx = 56.0, fz = Nursery.Z0 + 3.0;
        for (int y = 0; y < DEEP; y++) {
            this.begins[y] = this.cells.size();
            List<BlockPos> step = new ArrayList<>();
            for (int z = 0; z < L; z++) {
                for (int x = 0; x < W; x++) {
                    BlockPos p = this.v.pos(x, y, Nursery.Z0 + z);
                    BlockState s = this.v.world().getBlockState(p);
                    if (s.isAir()) {
                        step.add(p);
                        if (this.open[z * W + x] == y) {
                            this.open[z * W + x]++;
                        }
                    }
                }
            }
            BlockPos o = this.v.pos(0, 0, 0);
            step.sort(Comparator.comparingDouble(p -> Math.hypot(p.getX() - o.getX() - fx, p.getZ() - o.getZ() - fz) + Sheet.chance(p.getX() & 1023, p.getY(), p.getZ() & 1023, 71) * 9.0));
            this.cells.addAll(step);
        }
        this.begins[DEEP] = this.cells.size();
    }

    /** How deep it stands. */
    private int depth() {
        int d = 0;
        while (d < DEEP && this.wet >= this.begins[d + 1]) {
            d++;
        }
        return d;
    }

    private int out() {
        int n = 0;
        for (GadgetEntity p : this.plugs) {
            n += p.state() == 2 ? 1 : 0;
        }
        return n;
    }

    @Override
    void evening() {
        if (this.v.ticks() % 46 == 0) {
            this.v.sound(BedSounds.TAP_DRIPS, this.tap.getPos(), 1.8F, 0.94F + this.v.world().random.nextFloat() * 0.12F);
        }
    }

    @Override
    void dark() {
        this.tap.state(1);
    }

    private void pours(int many) {
        for (int i = 0; i < many && this.wet < this.cells.size(); i++) {
            BlockPos p = this.cells.get(this.wet++);
            if (this.v.world().getBlockState(p).isAir()) {
                this.v.world().setBlockState(p, BedBlocks.TIDE.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }

    private void drains(int many) {
        for (int i = 0; i < many && this.wet > 0; i++) {
            BlockPos p = this.cells.get(--this.wet);
            if (this.v.world().getBlockState(p).isOf(BedBlocks.TIDE)) {
                this.v.world().setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
        }
    }

    @Override
    void tick(List<ServerPlayerEntity> in) {
        int out = this.out();
        if (out >= 3) {
            this.drains(260);
        } else if (this.lower > 0) {
            // (each plug that comes out lets go of a hand's breadth at once)
            int by = Math.min(160, this.lower);
            this.drains(by);
            this.lower -= by;
        } else {
            this.rises += this.cells.size() / (double)(DEEP * A_STEP) * (1.0 - out * 0.3);
            int many = (int)this.rises;
            this.rises -= many;
            this.pours(many);
        }
        int depth = this.depth();
        if (this.v.ticks() % 20 == 0) {
            this.v.frighten(A_SECOND + A_DEPTH * depth);
        }
        if (this.v.ticks() % 36 == 0 && out < 3) {
            this.v.sound(BedSounds.TAP_RUNS, this.tap.getPos(), 2.6F, 1.0F);
        }
        this.pike(in, depth);
    }

    // ------------------------------------------------------------------ he who lives where water goes out
    private boolean open(double x, double z, int high) {
        int i = MathHelper.floor(x), j = MathHelper.floor(z) - Nursery.Z0;
        return i >= 0 && j >= 0 && i < W && j < L && this.open[j * W + i] >= high;
    }

    private boolean clear(double x, double z) {
        return this.open(x, z, 3) && this.open(x + 2.0, z, 3) && this.open(x - 2.0, z, 3) && this.open(x, z + 2.0, 3) && this.open(x, z - 2.0, 3);
    }

    private void pike(List<ServerPlayerEntity> in, int depth) {
        for (ServerPlayerEntity p : in) {
            boolean wet = p.isTouchingWater() && !p.hasVehicle() && !p.isSpectator() && this.v.world().getEntitiesByClass(FloatEntity.class, p.getBoundingBox().expand(0.2, 0.6, 0.2), f -> f.getY() < p.getY()).isEmpty();
            this.swims.put(p.getUuid(), wet ? this.swims.getOrDefault(p.getUuid(), 0) + 1 : Math.max(0, this.swims.getOrDefault(p.getUuid(), 0) - 3));
        }
        if (this.pike == null) {
            if (depth >= 2) {
                this.pike = new DreadEntity(BedEntities.DREAD, this.v.world());
                this.pike.of(Dread.WATER);
                int[] from = this.plugs.isEmpty() ? new int[]{80, 184} : new int[]{(int)this.v.local(this.plugs.get(0)).x, (int)this.v.local(this.plugs.get(0)).z};
                this.v.keep(this.pike, from[0], 0.4, from[1], 0.0F);
                this.v.sound(BedSounds.PIKE_COMES, this.pike.getPos(), 5.0F, 1.0F);
            }
            return;
        }
        if (depth < 1) {
            this.pike.state(4);
            return;
        }
        Vec3d at = this.v.local(this.pike);
        // one who has been in it for too long
        ServerPlayerEntity prey = null;
        if (--this.rest <= 0) {
            for (ServerPlayerEntity p : in) {
                if (this.swims.getOrDefault(p.getUuid(), 0) > SWIMS && (prey == null || this.pike.squaredDistanceTo(p) < this.pike.squaredDistanceTo(prey))) {
                    prey = p;
                }
            }
        }
        double pace = 0.24, goalX, goalZ;
        if (prey != null) {
            Vec3d l = this.v.local(prey);
            goalX = l.x;
            goalZ = l.z;
            pace = 0.62;
            if (!prey.getUuid().equals(this.after)) {
                this.after = prey.getUuid();
                this.v.sound(BedSounds.PIKE_COMES, this.pike.getPos(), 5.0F, 1.2F);
            }
            this.pike.state(2);
            if (flat(at.x, at.z, l.x, l.z) < 3.4) {
                this.bites(prey);
            }
        } else {
            this.after = null;
            this.pike.state(1);
            if (--this.bump <= 0 && depth >= 4) {
                // now and then he goes along the bed, and rubs against it
                goalX = 58.0;
                goalZ = 196.0;
                if (flat(at.x, at.z, goalX, goalZ) < 7.0 || this.bump < -400) {
                    this.bump = 520;
                    this.v.frighten(A_BUMP);
                    this.v.sound(BedSounds.PIKE_BUMPS, this.v.at(51, 4, 196), 5.0F, 1.0F);
                }
            } else {
                goalX = 80.0 + Math.sin(this.v.ticks() * 0.0061) * 30.0;
                goalZ = 184.0 + Math.cos(this.v.ticks() * 0.0047) * 46.0;
            }
        }
        // he turns towards it, and away from what stands in the way
        double want = Math.atan2(goalZ - at.z, goalX - at.x), best = this.way;
        for (int k = 0; k < 13; k++) {
            double turn = want + (k % 2 == 0 ? 1 : -1) * ((k + 1) / 2) * 0.45;
            if (this.clear(at.x + Math.cos(turn) * 6.0, at.z + Math.sin(turn) * 6.0) && this.clear(at.x + Math.cos(turn) * 3.0, at.z + Math.sin(turn) * 3.0)) {
                best = turn;
                break;
            }
        }
        this.way += MathHelper.clamp(Math.IEEEremainder(best - this.way, Math.PI * 2.0), -0.13, 0.13);
        double nx = at.x + Math.cos(this.way) * pace, nz = at.z + Math.sin(this.way) * pace;
        if (!this.open(nx, nz, 1)) {
            this.way = best;
            nx = at.x + Math.cos(best) * pace;
            nz = at.z + Math.sin(best) * pace;
        }
        // there is not water enough for one like him: his back stands out of it. Only beneath what floats he goes down
        double low = depth >= 3 && !this.v.world().getEntitiesByClass(FloatEntity.class, this.pike.getBoundingBox().expand(12.0, 4.0, 12.0), f -> true).isEmpty() ? 2.7 : 1.4;
        Vec3d to = this.v.at(MathHelper.clamp(nx, 4.0, W - 4.0), Math.max(0.1, depth - low), MathHelper.clamp(nz, Nursery.Z0 + 4.0, Nursery.Z1 - 4.0));
        this.pike.setPosition(to.x, MathHelper.lerp(0.06, this.pike.getY(), to.y), to.z);
        this.pike.setYaw((float)(this.way * 57.29577951308232) - 90.0F);
    }

    private void bites(ServerPlayerEntity p) {
        this.rest = 110;
        this.swims.put(p.getUuid(), 0);
        this.pike.state(3);
        Vec3d off = p.getPos().subtract(this.pike.getPos()).multiply(1.0, 0.0, 1.0);
        off = off.lengthSquared() < 0.01 ? new Vec3d(1.0, 0.0, 0.0) : off.normalize();
        p.damage(new net.minecraft.entity.damage.DamageSource(this.v.world().getRegistryManager().get(net.minecraft.registry.RegistryKeys.DAMAGE_TYPE).entryOf(net.minecraft.entity.damage.DamageTypes.MOB_ATTACK_NO_AGGRO), this.pike), 3.0F);
        if (Elsewhere.at(p) != this.v) {
            return;                                                          // (that was too much, and they lie awake: nobody is to be thrown out of their own bed)
        }
        p.setVelocity(off.x * 0.9, 1.15, off.z * 0.9);
        p.velocityModified = true;
        p.fallDistance = 0.0F;
        this.v.frighten(A_BITE);
        this.v.sound(BedSounds.PIKE_BITES, p.getPos(), 3.0F, 1.0F);
    }

    // ------------------------------------------------------------------ the plugs
    @Override
    boolean used(GadgetEntity what, ServerPlayerEntity by) {
        if (what.kind() == GadgetEntity.Kind.TAP) {
            // it is as old as the house, and turns, and turns
            this.v.sound(BedSounds.PLUG_TUG, what.getPos(), 1.0F, 1.6F);
            return true;
        }
        if (what.kind() != GadgetEntity.Kind.PLUG || what.state() == 2) {
            return false;
        }
        BlockPos on = what.getBlockPos();
        if (this.v.phase() != NightRun.Phase.DARK || !this.v.world().getBlockState(on).isOf(BedBlocks.TIDE)) {
            // (dry it sits as if it had grown there)
            this.v.sound(BedSounds.PLUG_TUG, what.getPos(), 0.8F, 0.7F);
            return true;
        }
        int n = this.pulled.merge(what, 1, Integer::sum);
        what.state(1);
        this.v.sound(BedSounds.PLUG_TUG, what.getPos(), 1.2F, 0.8F + n * 0.09F);
        if (n >= TUGS) {
            this.opens(what);
        }
        return true;
    }

    private void opens(GadgetEntity plug) {
        plug.state(2);
        this.v.sound(BedSounds.PLUG_OUT, plug.getPos(), 4.0F, 1.0F);
        int d = Math.max(1, this.depth());
        this.lower += this.begins[d] - this.begins[d - 1];
        this.v.frighten(-8.0F);
    }

    @Override
    void help() {
        for (GadgetEntity p : this.plugs) {
            if (p.state() != 2 && this.out() < 2 && this.v.world().getBlockState(p.getBlockPos()).isOf(BedBlocks.TIDE)) {
                this.opens(p);
                return;
            }
        }
    }

    @Override
    boolean won() {
        return this.out() >= 3 && this.wet <= this.begins[1];
    }

    @Override
    void ends(boolean calm) {
        if (this.tap != null) {
            this.tap.state(0);
        }
        if (this.pike != null) {
            this.pike.state(4);
        }
    }

    @Override
    void after(List<ServerPlayerEntity> in) {
        this.drains(900);
    }

    @Override
    void write(PacketByteBuf buf) {
        buf.writeByte(this.depth());
    }

    /** So deep at once. */
    void fills(int deep) {
        while (this.depth() < deep && this.wet < this.cells.size()) {
            this.pours(1000);
        }
    }

    int[] stands() {
        return new int[]{this.depth(), this.out(), this.pike == null ? -1 : this.pike.state(), this.wet};
    }

    List<GadgetEntity> plugs() {
        return this.plugs;
    }
}
