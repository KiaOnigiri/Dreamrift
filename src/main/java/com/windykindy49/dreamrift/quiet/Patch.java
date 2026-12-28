package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.core.Compat;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.quiet.block.GiantCropBlock;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.CropBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.block.TorchflowerBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * A bed of plants that dreams, and in its dream everything on it is ripe already. Those who are hungry come for it, and carry it off mouthful by mouthful; whatever is left in the morning has grown to twice its size.
 * What was eaten there is here as it was: one loses nothing by it but the night.
 */
public final class Patch extends Thing {
    /** How many plants one can sit by at once, how far they may lie from the first, and how many mouthfuls there are in each. */
    public static int MOST = 24, FAR = 5, MOUTHFULS = 3;
    /** How long one has to see to a plant till it has recovered by a mouthful, in ticks. */
    public static int NURSED = 30;

    /** One of them: here, and there; what it is when it is ripe; how much is left of it, and who is at it. */
    private static final class Plant {
        final BlockPos home;
        final BlockState ripe;
        BlockPos here;
        int left = MOUTHFULS;
        UUID by;

        Plant(BlockPos home, BlockState ripe) {
            this.home = home;
            this.ripe = ripe;
        }
    }

    private final List<Plant> plants;
    private int nursed, hands;
    private Plant nurses;

    private Patch(ServerWorld from, BlockPos middle, List<Plant> plants) {
        super(from, middle);
        this.plants = plants;
    }

    static boolean is(BlockState s) {
        return s.getBlock() instanceof CropBlock && !(s.getBlock() instanceof TorchflowerBlock) || s.getBlock() instanceof NetherWartBlock;
    }

    private static IntProperty age(BlockState s) {
        return s.getBlock() instanceof NetherWartBlock ? NetherWartBlock.AGE : (IntProperty)s.getProperties().stream().filter(p -> p instanceof IntProperty && p.getName().equals("age")).findFirst().orElse(null);
    }

    private static int most(BlockState s) {
        IntProperty age = age(s);
        return age == null ? 0 : age.getValues().stream().mapToInt(Integer::intValue).max().orElse(0);
    }

    private static BlockState grown(BlockState s, float part) {
        IntProperty age = age(s);
        return age == null ? s : s.with(age, MathHelper.clamp(Math.round(most(s) * part), 0, most(s)));
    }

    /** All that grows about there, plant by plant from the one that was found; a ditch between two rows does not matter. */
    static Patch about(ServerWorld world, BlockPos first, BlockPos chair, ServerPlayerEntity who) {
        List<BlockPos> all = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> next = new ArrayDeque<>(List.of(first));
        seen.add(first);
        while (!next.isEmpty() && all.size() < 200) {
            BlockPos p = next.poll();
            all.add(p);
            for (BlockPos q : BlockPos.iterate(p.add(-2, -1, -2), p.add(2, 1, 2))) {
                if (Math.abs(q.getX() - first.getX()) <= FAR && Math.abs(q.getZ() - first.getZ()) <= FAR && !seen.contains(q) && is(world.getBlockState(q)) && !Compat.guarded(world, q, who)) {
                    BlockPos at = q.toImmutable();
                    seen.add(at);
                    next.add(at);
                }
            }
        }
        all.sort(Comparator.comparingDouble(p -> p.getSquaredDistance(chair)));
        List<Plant> plants = new ArrayList<>();
        double x = 0.0, z = 0.0;
        for (BlockPos p : all.subList(0, Math.min(MOST, all.size()))) {
            plants.add(new Plant(p, grown(world.getBlockState(p), 1.0F)));
            x += p.getX();
            z += p.getZ();
        }
        double mx = x / plants.size(), mz = z / plants.size();
        BlockPos middle = plants.stream().map(p -> p.home).min(Comparator.comparingDouble(p -> (p.getX() - mx) * (p.getX() - mx) + (p.getZ() - mz) * (p.getZ() - mz))).orElse(first);
        return new Patch(world, middle, plants);
    }

    @Override
    Hours.Night night() {
        return Hours.Night.GARDEN;
    }

    @Override
    boolean still(ServerWorld from) {
        return !Ground.lies(from, this.home) || this.plants.stream().anyMatch(p -> from.getBlockState(p.home).isOf(p.ripe.getBlock()));
    }

    /** A rustle goes through the leaves. */
    @Override
    void declines(ServerWorld from, ServerPlayerEntity who) {
        for (Plant p : this.plants) {
            from.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, p.ripe), p.home.getX() + 0.5, p.home.getY() + 0.4, p.home.getZ() + 0.5, 3, 0.2, 0.2, 0.2, 0.0);
        }
        from.playSound(null, this.home, SoundEvents.BLOCK_SWEET_BERRY_BUSH_PLACE, SoundCategory.BLOCKS, 0.7F, 0.8F);
    }

    @Override
    void prepare(Island land, ServerWorld from) {
        for (Plant p : this.plants) {
            land.put(p.home, p.ripe);
        }
    }

    @Override
    int[] goals(Island land) {
        int[] out = this.plants.stream().filter(p -> p.left > 0).mapToInt(p -> land.index(land.dreamt(p.home))).filter(k -> k >= 0).toArray();
        return out.length == 0 ? new int[]{land.index(land.here)} : out;
    }

    @Override
    void enter(ServerWorld into) {
        for (Plant p : this.plants) {
            p.here = this.duty.island.dreamt(p.home);
        }
        this.shows(into, WardEntity.GARDEN);
    }

    private Plant at(Vec3d at) {
        Plant best = null;
        double least = 1.8 * 1.8;
        for (Plant p : this.plants) {
            double far = p.left <= 0 ? 99.0 : at.squaredDistanceTo(Vec3d.ofBottomCenter(p.here));
            if (far < least) {
                least = far;
                best = p;
            }
        }
        return best;
    }

    /** The nearest that nobody else is at; and where all of them are taken, the nearest. */
    @Override
    Vec3d piece(MobEntity who) {
        Plant best = null;
        double least = Double.MAX_VALUE;
        for (Plant p : this.plants) {
            if (p.left <= 0) {
                continue;
            }
            if (p.by != null && !p.by.equals(who.getUuid())) {
                Entity by = this.duty.world.getEntity(p.by);
                if (by == null || !by.isAlive() || by.squaredDistanceTo(Vec3d.ofCenter(p.here)) > 400.0) {
                    p.by = null;
                }
            }
            double far = who.squaredDistanceTo(Vec3d.ofBottomCenter(p.here)) + (p.by != null && !p.by.equals(who.getUuid()) ? 400.0 : 0.0);
            if (far < least) {
                least = far;
                best = p;
            }
        }
        if (best == null) {
            return null;
        }
        for (Plant p : this.plants) {
            if (who.getUuid().equals(p.by)) {
                p.by = null;
            }
        }
        if (best.by == null) {
            best.by = who.getUuid();
        }
        return Vec3d.ofBottomCenter(best.here);
    }

    @Override
    boolean bitten(Vec3d at) {
        Plant p = this.at(at);
        if (p == null) {
            return false;
        }
        this.takes(p, 1);
        return true;
    }

    private void takes(Plant p, int mouthfuls) {
        ServerWorld world = this.duty.world;
        world.spawnParticles(new BlockStateParticleEffect(ParticleTypes.BLOCK, p.ripe), p.here.getX() + 0.5, p.here.getY() + 0.4, p.here.getZ() + 0.5, 9, 0.2, 0.2, 0.2, 0.02);
        p.left = Math.max(0, p.left - mouthfuls);
        this.calm = 0;
        this.shows(p);
        if (p.left == 0) {
            p.by = null;
            world.playSound(null, p.here, SoundEvents.BLOCK_CROP_BREAK, SoundCategory.BLOCKS, 0.9F, 0.9F);
            this.duty.aims();
        }
    }

    private void shows(Plant p) {
        Firm.own(() -> this.duty.world.setBlockState(p.here, p.left <= 0 ? Blocks.AIR.getDefaultState() : grown(p.ripe, p.left / (float)MOUTHFULS), Block.NOTIFY_LISTENERS | Block.FORCE_STATE));
    }

    private void mends(Plant p) {
        if (p.left > 0 && p.left < MOUTHFULS) {
            p.left++;
            this.shows(p);
            this.duty.world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, p.here.getX() + 0.5, p.here.getY() + 0.5, p.here.getZ() + 0.5, 5, 0.25, 0.25, 0.25, 0.0);
        }
    }

    /** What falls on a bed waters it. */
    @Override
    boolean splashed(Vec3d at) {
        boolean near = false;
        for (Plant p : this.plants) {
            if (p.left > 0 && at.squaredDistanceTo(Vec3d.ofBottomCenter(p.here)) < 1.6 * 1.6) {
                near = true;
                this.mends(p);
            }
        }
        return near;
    }

    /** One is on one's knees by a plant that has been nibbled at. */
    @Override
    void tended(ServerPlayerEntity by, int ticks) {
        this.hands = 8;
        this.shown.tend(1);
        HitResult hit = by.raycast(4.5, 1.0F, false);
        Plant at = null;
        if (hit instanceof BlockHitResult b && hit.getType() == HitResult.Type.BLOCK) {
            for (Plant p : this.plants) {
                if (p.here.equals(b.getBlockPos())) {
                    at = p;
                }
            }
        }
        if (at == null || at != this.nurses) {
            this.nurses = at;
            this.nursed = 0;
            return;
        }
        if (this.nursed % 14 == 3) {
            this.duty.world.playSound(null, at.here, SoundEvents.BLOCK_SWEET_BERRY_BUSH_PLACE, SoundCategory.PLAYERS, 0.35F, 1.2F);
        }
        if (++this.nursed >= NURSED) {
            this.nursed = 0;
            this.mends(at);
        }
    }

    /** Bone meal helps at once. False if there is nothing the matter with it. */
    boolean feeds(BlockPos at) {
        for (Plant p : this.plants) {
            if (p.here.equals(at) && p.left > 0 && p.left < MOUTHFULS) {
                this.mends(p);
                return true;
            }
        }
        return false;
    }

    /** Leaves come down. */
    @Override
    void crowed(int time, int of) {
        for (Plant p : this.plants) {
            if (p.left > 0) {
                this.takes(p, time >= of ? MOUTHFULS : 1);
            }
        }
    }

    /** Whoever comes and eats nothing tramples about on it. */
    @Override
    public void beset(float harm) {
        this.calm = 0;
        if (this.duty.world.random.nextFloat() < harm * 0.12F) {
            List<Plant> all = this.plants.stream().filter(p -> p.left > 0).toList();
            if (!all.isEmpty()) {
                this.takes(all.get(this.duty.world.random.nextInt(all.size())), 1);
            }
        }
    }

    @Override
    void soothed(float much) {
    }

    @Override
    void tick() {
        if (this.hands > 0) {
            this.hands--;
        } else {
            this.shown.tend(0);
            this.nurses = null;
        }
        if (this.duty.ticks % 10 == 0) {
            for (Plant p : this.plants) {
                // (somebody has picked it themselves, or trodden on it)
                if (p.left > 0 && !this.duty.world.getBlockState(p.here).isOf(p.ripe.getBlock())) {
                    p.left = 0;
                    this.duty.aims();
                }
            }
        }
        this.shown.depth(this.left());
    }

    @Override
    float left() {
        return this.plants.stream().mapToInt(p -> p.left).sum() / (float)(MOUTHFULS * this.plants.size());
    }

    /** Whether nobody has had so much as a mouthful of any. */
    boolean whole() {
        return this.plants.stream().allMatch(p -> p.left == MOUTHFULS);
    }

    /** How many of them there are yet. */
    int plants() {
        return (int)this.plants.stream().filter(p -> p.left > 0).count();
    }

    @Override
    void leave(ServerWorld from, boolean well) {
        if (!well || !this.duty.well) {
            return;
        }
        for (Plant p : this.plants) {
            if (p.left > 0 && Ground.lies(from, p.home) && from.getBlockState(p.home).isOf(p.ripe.getBlock())) {
                GiantCropBlock.grows(from, p.home, p.ripe);
            }
        }
        from.playSound(null, this.home, QuietThings.GROWS, SoundCategory.BLOCKS, 1.0F, 1.0F);
    }
}
