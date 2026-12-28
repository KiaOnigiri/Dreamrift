package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.block.Keepsakes;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.quiet.block.SpentLightBlock;
import com.windykindy49.dreamrift.quiet.entity.CockerelEntity;
import com.windykindy49.dreamrift.quiet.entity.LightEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** It is six, and there is one more who comes: where he sits down, where he falls to, what his crow does, and what is left when he has been got the better of. What he does himself is in {@link CockerelEntity}. */
public final class Daybreak {
    /** How far from the bed he sits down, and how high over it at the most. */
    public static int NEAR = 8, HIGH = 16;
    /** How often he leaves an egg behind, after the first time. */
    public static double LAYS = 0.25;

    private Daybreak() {
    }

    /** The clock has struck six, and he sets out from where the sun would come up. */
    static void comes(Duty duty) {
        CockerelEntity cock = QuietThings.COCKEREL.create(duty.world);
        if (cock == null) {
            duty.end(true);
            return;
        }
        for (net.minecraft.entity.mob.MobEntity e : new ArrayList<>(duty.foes.values())) {
            // (whoever is still about by then has no business here any more)
            QuietThings.melt(duty.world, e);
            e.discard();
        }
        duty.foes.clear();
        // (from no farther off than where whatever is there goes about: beyond that he would hang in the air on a server that keeps to a few chunks about everybody, and the night would never end)
        int east = Math.min(44, ((duty.island.here.getX() >> 4) + Island.KEPT - 1 << 4) - 2 - duty.island.here.getX());
        Vec3d perch = perch(duty), from = Vec3d.ofCenter(duty.island.here).add(east, 22.0, -8.0);
        cock.sets(from, perch, duty.inside().size() + duty.more / duty.hours);
        duty.cock = cock;
        if (!duty.world.spawnEntity(cock)) {
            duty.end(true);
        }
    }

    /** The topmost of all that stands in this column; null if there is nothing. */
    private static BlockPos top(Duty duty, int x, int z, int from) {
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int y = from; y > duty.island.here.getY() - 12; y--) {
            BlockState s = duty.world.getBlockState(p.set(x, y, z));
            if (!s.isAir() && (!s.getCollisionShape(duty.world, p).isEmpty() || !s.getFluidState().isEmpty())) {
                return p.toImmutable();
            }
        }
        return null;
    }

    private static double over(Duty duty, BlockPos p) {
        BlockState s = duty.world.getBlockState(p);
        net.minecraft.util.shape.VoxelShape shape = s.getCollisionShape(duty.world, p);
        return p.getY() + (shape.isEmpty() ? 0.86 : shape.getMax(net.minecraft.util.math.Direction.Axis.Y));
    }

    /** Where he sits down: on the highest there is about the bed, but not out of all reach. */
    static Vec3d perch(Duty duty) {
        BlockPos bed = duty.island.here;
        BlockPos best = null;
        double most = -1.0E9;
        for (int i = -NEAR; i <= NEAR; i++) {
            for (int k = -NEAR; k <= NEAR; k++) {
                double far = Math.sqrt(i * i + k * k);
                BlockPos p = far > NEAR ? null : top(duty, bed.getX() + i, bed.getZ() + k, bed.getY() + 60);
                if (p == null || p.getY() > bed.getY() + (duty.island.under ? 60 : HIGH)) {
                    continue;
                }
                // (over open ground he keeps off the bed itself)
                double score = p.getY() - far * 0.14 - (p.getY() < bed.getY() + 2 && far < 5.0 ? 9.0 : 0.0);
                if (score > most) {
                    most = score;
                    best = p;
                }
            }
        }
        return best == null ? Vec3d.ofBottomCenter(bed).add(5.0, 0.0, 0.0) : new Vec3d(best.getX() + 0.5, over(duty, best), best.getZ() + 0.5);
    }

    /** Where there is only rock over the bed he makes himself a hole in it: one is to hear him, and he wants to be seen. */
    public static void opens(Duty duty, CockerelEntity cock) {
        if (!duty.island.under || cock.crowed() > 0 || cock.getCommandTags().contains("open")) {
            return;
        }
        cock.addCommandTag("open");
        BlockPos bed = duty.island.here;
        BlockPos.Mutable p = new BlockPos.Mutable();
        int top = MathHelper.floor(cock.getY()) + 1, down = top;
        for (int y = top; y > bed.getY() + 1; y--) {
            boolean rock = false;
            for (int i = -3; i <= 3; i++) {
                for (int k = -3; k <= 3; k++) {
                    if (i * i + k * k > 8) {
                        continue;
                    }
                    BlockState s = duty.world.getBlockState(p.set(bed.getX() + i, y, bed.getZ() + k));
                    if (!s.isAir() && s.getHardness(duty.world, p) >= 0.0F && s.getFluidState().isEmpty()) {
                        rock |= i * i + k * k < 3;
                        BlockPos goes = p.toImmutable();
                        Firm.own(() -> duty.world.setBlockState(goes, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL | Block.SKIP_DROPS));
                        if (duty.world.random.nextInt(3) == 0) {
                            duty.world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, s), p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 8, 0.4, 0.4, 0.4, 0.1);
                        }
                    }
                }
            }
            if (!rock && y < top - 2) {
                break;
            }
            down = y;
        }
        duty.heard(2.0F, cock.getPos(), cock);
        BlockPos rim = top(duty, bed.getX() + 4, bed.getZ(), top + 4);
        cock.perch(new Vec3d(bed.getX() + 4.3, rim == null || rim.getY() < down ? cock.getY() : over(duty, rim), bed.getZ() + 0.5));
    }

    /** Where one could stand here: the floor, no more than a step up and no farther down than one gets up from. */
    public static Vec3d under(Duty duty, Vec3d spot) {
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int y = MathHelper.floor(spot.y) + 1; y > MathHelper.floor(spot.y) - 6; y--) {
            BlockState s = duty.world.getBlockState(p.set(MathHelper.floor(spot.x), y - 1, MathHelper.floor(spot.z)));
            if (!s.getCollisionShape(duty.world, p).isEmpty() && duty.world.getBlockState(p.up()).getCollisionShape(duty.world, p.up()).isEmpty()) {
                return new Vec3d(spot.x, over(duty, p.toImmutable()), spot.z);
            }
        }
        return null;
    }

    public static boolean holds(Duty duty, Vec3d spot) {
        return under(duty, spot) != null;
    }

    /** Where he comes down: out of doors, on level ground, not on the bed; towards {@code toward} if somebody drags him. In the rock, into the room. Null if there is no such place. */
    public static Vec3d ground(Duty duty, CockerelEntity cock, Entity toward) {
        BlockPos bed = duty.island.here;
        if (duty.island.under) {
            Field field = duty.field(Field.Gait.FOOT);
            Vec3d best = null;
            double least = 1.0E9;
            for (int i = -5; field.ready() && i <= 5; i++) {
                for (int k = -5; k <= 5; k++) {
                    for (int j = -2; j <= 2; j++) {
                        int at = duty.island.index(bed.add(i, j, k));
                        double far = Math.sqrt(i * i + k * k);
                        if (at >= 0 && far >= 2.0 && field.far(at) != Field.NO && (field.ground(at) & Field.PASS) != 0 && field.held(at) && Math.abs(far - 2.6) < least) {
                            least = Math.abs(far - 2.6);
                            best = Vec3d.ofBottomCenter(bed.add(i, j, k));
                        }
                    }
                }
            }
            return best;
        }
        Vec3d perch = cock.getPos();
        double want = toward == null ? 0.0 : MathHelper.atan2(toward.getZ() - perch.z, toward.getX() - perch.x);
        Vec3d best = null;
        double least = 1.0E9;
        for (int n = 0; n < 24; n++) {
            double a = n * Math.PI / 12.0;
            for (double r = 3.0; r <= 16.0; r += 1.3) {
                int x = MathHelper.floor(perch.x + Math.cos(a) * r), z = MathHelper.floor(perch.z + Math.sin(a) * r);
                BlockPos p = top(duty, x, z, MathHelper.floor(perch.y) + 8);
                if (p == null || p.getY() > perch.y - 1.5 && perch.y > bed.getY() + 3.0 || Math.hypot(x - bed.getX(), z - bed.getZ()) < 3.2) {
                    continue;
                }
                int off = 0;
                for (int i = -1; i <= 1; i++) {
                    for (int k = -1; k <= 1; k++) {
                        BlockPos q = top(duty, x + i, z + k, p.getY() + 5);
                        off += q == null ? 9 : Math.min(5, Math.abs(q.getY() - p.getY()) * 2);
                    }
                }
                double turn = toward == null ? 0.0 : Math.abs(MathHelper.wrapDegrees((a - want) * 57.2957795)) / 24.0;
                double score = off + Math.abs(r - 6.5) * 0.35 + turn + (duty.world.getBlockState(p).getFluidState().isEmpty() ? 0.0 : 6.0) + Math.abs(p.getY() - bed.getY()) * 0.25;
                if (score < least) {
                    least = score;
                    best = new Vec3d(x + 0.5, over(duty, p), z + 0.5);
                }
            }
        }
        if (best != null && !duty.world.getBlockState(BlockPos.ofFloored(best.x, best.y - 0.5, best.z)).getFluidState().isEmpty()) {
            // (in the sea he goes to the bottom)
            BlockPos.Mutable p = BlockPos.ofFloored(best).mutableCopy();
            while (p.getY() > bed.getY() - 12 && duty.world.getBlockState(p).getCollisionShape(duty.world, p).isEmpty()) {
                p.move(0, -1, 0);
            }
            best = new Vec3d(best.x, over(duty, p.toImmutable()), best.z);
        }
        return best;
    }

    /** Whether he can walk about there. */
    public static boolean dry(Duty duty, Vec3d at) {
        return !duty.island.under && duty.world.getFluidState(BlockPos.ofFloored(at.x, at.y + 0.5, at.z)).isEmpty();
    }

    /** Whether there is too little room for him where he is. */
    public static boolean tight(Duty duty, CockerelEntity cock) {
        return !duty.world.isSpaceEmpty(cock, cock.getBoundingBox().contract(0.15).offset(0.0, 0.1, 0.0));
    }

    // ------------------------------------------------------------------------------------------------ his voice, and his wings

    /** He has crowed, and nobody has stopped him. */
    public static void crowed(Duty duty, CockerelEntity cock, int time) {
        duty.ward.crowed(time, CockerelEntity.THIRD);
        blown(duty, cock.getPos(), 13.0, null, 3);
        for (ServerPlayerEntity p : duty.inside()) {
            Vec3d off = p.getPos().subtract(cock.getPos()).multiply(1.0, 0.0, 1.0);
            double far = off.length();
            if (far < 16.0 && far > 0.1) {
                p.addVelocity(off.x / far * 0.4 * (1.0 - far / 18.0), 0.12, off.z / far * 0.4 * (1.0 - far / 18.0));
                p.velocityModified = true;
            }
        }
        if (time >= CockerelEntity.THIRD) {
            duty.end(false);
        }
    }

    /** He beats his wings that way. */
    public static void blows(Duty duty, CockerelEntity cock, Vec3d way) {
        blown(duty, cock.getPos(), 12.0, way, 2);
        Vec3d off = duty.head().subtract(cock.getPos());
        if (off.horizontalLength() < 9.0 && off.multiply(1.0, 0.0, 1.0).normalize().dotProduct(way) > 0.6 && duty.world.random.nextInt(4) == 0) {
            duty.bares();
        }
    }

    /** So many of the lights that burn about there go out, those farther on after those that are nearer. */
    private static void blown(Duty duty, Vec3d at, double far, Vec3d way, int many) {
        List<BlockPos> burn = new ArrayList<>();
        BlockPos o = BlockPos.ofFloored(at);
        int r = MathHelper.ceil(far);
        for (BlockPos p : BlockPos.iterate(o.add(-r, -8, -r), o.add(r, 4, r))) {
            double d = p.getSquaredDistance(at);
            if (d < far * far && SpentLightBlock.burns(duty.world.getBlockState(p)) && (way == null || Vec3d.ofCenter(p).subtract(at).multiply(1.0, 0.0, 1.0).normalize().dotProduct(way) > 0.3)) {
                burn.add(p.toImmutable());
            }
        }
        burn.sort(java.util.Comparator.comparingDouble(p -> p.getSquaredDistance(at)));
        for (int n = 0; n < Math.min(many, burn.size()); n++) {
            SpentLightBlock.out(duty.world, burn.get(n));
        }
    }

    // ------------------------------------------------------------------------------------------------ and what is left

    /** He has been got the better of: everybody who has kept this watch, or has had a hand in it, is remembered for it. */
    public static void won(Duty duty, CockerelEntity cock) {
        LightEntity.scatter(duty.world, cock.getPos().add(0.0, 1.6, 0.0), 16);
        for (ServerPlayerEntity p : duty.keepers()) {
            if (!cock.fought.contains(p.getUuid()) && !duty.stood(p)) {
                continue;
            }
            Dreamer d = DreamerState.of(p);
            d.bump(Quiet.COCKERELS, 1);
            QuietLearn.grant(p, "cockerel");
            if (cock.crowed() == 0) {
                QuietLearn.grant(p, "silent");
            }
            if (Keepsakes.due(d, "cockerel", p.getRandom())) {
                // (what is left of him: this one line says what it is)
                Quiet.owes(p, new ItemStack(QuietThings.TROPHY));
            }
            // (they say that a cockerel lays an egg once in his life; this one does it now and then)
            if (!Quiet.data(d).getBoolean("egg") || p.getRandom().nextFloat() < LAYS) {
                Quiet.data(d).putBoolean("egg", true);
                Quiet.owes(p, new ItemStack(QuietThings.EGG_ITEM));
            }
            DreamerState.of(p.getServer()).markDirty();
        }
    }
}
