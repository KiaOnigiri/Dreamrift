package com.windykindy49.dreamrift.guard.kept;

import com.windykindy49.dreamrift.core.Compat;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.Still;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;

/**
 * A hole that something has made in the ground, for one night. It is only ever made in ground that nobody has touched, a long way from whatever anybody has built; what was there is written down block by block, and is
 * put back the way it was.
 */
final class Crater {
    /** How far from it nothing may stand that somebody has made, in blocks, and how wide the ground round it has to be bare of trees. */
    private static final int LONELY = 20, BARE = 5;
    static final double WIDE = 3.7;
    /** What was there, in the order in which it was taken away. */
    private final Map<BlockPos, BlockState> was;
    /** Where whatever made it lies. */
    final BlockPos floor;

    private Crater(BlockPos floor, Map<BlockPos, BlockState> was) {
        this.floor = floor;
        this.was = was;
    }

    // ------------------------------------------------------------------------------------------------ where there may be one

    /** The highest block here that is ground, or null if what lies on top is none. */
    private static BlockPos ground(ServerWorld w, int x, int z) {
        BlockPos top = w.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).down();
        return w.getBlockState(top).isIn(KeptThings.GROUND) ? top : null;
    }

    /** Whether something may come down here: on natural ground, more or less level, with nothing about that anybody has built or guards. */
    static boolean may(ServerWorld w, BlockPos at, ServerPlayerEntity near) {
        if (!w.shouldTickEntity(at) || !w.isSkyVisible(at.up()) || !w.canPlayerModifyAt(near, at) || Compat.guarded(w, at, near) || Muster.here(w, at) > 0 || Still.why(w, at, w.getBlockState(at), false) != null) {
            return false;
        }
        for (int dx = -BARE; dx <= BARE; dx++) {
            for (int dz = -BARE; dz <= BARE; dz++) {
                if (dx * dx + dz * dz > BARE * BARE + 1) {
                    continue;
                }
                BlockPos g = ground(w, at.getX() + dx, at.getZ() + dz);
                if (g == null || Math.abs(g.getY() - at.getY()) > 2) {
                    return false;
                }
                for (int d = 1; d < 4; d++) {
                    // (nor may it break through into a cave, or let water in)
                    BlockState under = w.getBlockState(g.down(d));
                    if (under.isAir() || !under.getFluidState().isEmpty()) {
                        return false;
                    }
                }
            }
        }
        return lonely(w, at);
    }

    /** Whether nothing stands about here that somebody has made. */
    static boolean lonely(ServerWorld w, BlockPos at) {
        ChunkPos a = new ChunkPos(at.add(-LONELY, 0, -LONELY)), b = new ChunkPos(at.add(LONELY, 0, LONELY));
        for (int cx = a.x; cx <= b.x; cx++) {
            for (int cz = a.z; cz <= b.z; cz++) {
                if (!Ground.lies(w, cx, cz) || !w.isChunkLoaded(ChunkPos.toLong(cx, cz))) {
                    return false;
                }
                for (BlockPos p : w.getChunk(cx, cz).getBlockEntityPositions()) {
                    if (Math.abs(p.getX() - at.getX()) <= LONELY && Math.abs(p.getZ() - at.getZ()) <= LONELY && Math.abs(p.getY() - at.getY()) <= LONELY) {
                        return false;
                    }
                }
            }
        }
        // every other block: whoever builds seldom sets down one alone
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int dx = -LONELY; dx <= LONELY; dx += 2) {
            for (int dz = -LONELY; dz <= LONELY; dz += 2) {
                int top = w.getTopY(Heightmap.Type.WORLD_SURFACE, at.getX() + dx, at.getZ() + dz);
                for (int y = Math.max(w.getBottomY(), top - 4); y <= top; y++) {
                    if (w.getBlockState(p.set(at.getX() + dx, y, at.getZ() + dz)).isIn(KeptThings.BUILT)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /** Somewhere about here, as near and as far as this; null if there is no such place. */
    static BlockPos spot(ServerWorld w, ServerPlayerEntity p, double near, double far, int tries) {
        for (int i = 0; i < tries; i++) {
            double a = w.random.nextDouble() * Math.PI * 2.0, r = near + w.random.nextDouble() * (far - near);
            BlockPos column = BlockPos.ofFloored(p.getX() + Math.cos(a) * r, p.getY(), p.getZ() + Math.sin(a) * r);
            if (!Ground.lies(w, column)) {
                continue;
            }
            BlockPos g = ground(w, column.getX(), column.getZ());
            if (g != null && Math.abs(g.getY() - p.getY()) < 40.0 && may(w, g, p)) {
                return g;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------ how it is made, and how it heals

    /** Makes one round this block of the ground. */
    static Crater dig(ServerWorld w, BlockPos middle) {
        Map<BlockPos, BlockState> was = new LinkedHashMap<>();
        Random r = Random.create(middle.asLong());
        int reach = (int)Math.ceil(WIDE) + 1;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz) + (r.nextDouble() - 0.5) * 0.4;
                BlockPos g = ground(w, middle.getX() + dx, middle.getZ() + dz);
                if (g == null || d > WIDE + 1.0) {
                    continue;
                }
                if (d > WIDE) {
                    // what it has thrown out lies round it
                    if (r.nextInt(5) < 3 && w.getBlockState(g.up()).isReplaceable() && w.getFluidState(g.up()).isEmpty()) {
                        clears(w, g.up(2), was);
                        puts(w, g.up(), Blocks.COARSE_DIRT.getDefaultState(), was);
                    }
                    continue;
                }
                int deep = d < 1.5 ? 3 : d < 2.6 ? 2 : 1;
                clears(w, g.up(2), was);
                clears(w, g.up(), was);
                for (int i = 0; i < deep; i++) {
                    puts(w, g.down(i), Blocks.AIR.getDefaultState(), was);
                }
                Block floor = dx == 0 && dz == 0 ? Blocks.BLACKSTONE : d < 1.5 ? r.nextInt(3) == 0 ? Blocks.MAGMA_BLOCK : Blocks.BLACKSTONE : d < 2.6 ? r.nextInt(3) == 0 ? Blocks.BLACKSTONE : Blocks.TUFF : r.nextInt(3) == 0 ? Blocks.TUFF : Blocks.COARSE_DIRT;
                puts(w, g.down(deep), floor.getDefaultState(), was);
            }
        }
        BlockPos floor = middle.down(2);
        puts(w, floor, Blocks.LIGHT.getDefaultState(), was);
        return new Crater(floor, was);
    }

    private static void clears(ServerWorld w, BlockPos p, Map<BlockPos, BlockState> was) {
        if (!w.getBlockState(p).isAir() && w.getBlockState(p).isReplaceable() || w.getBlockState(p).getCollisionShape(w, p).isEmpty() && !w.getBlockState(p).isAir()) {
            puts(w, p, Blocks.AIR.getDefaultState(), was);
        }
    }

    private static void puts(ServerWorld w, BlockPos p, BlockState now, Map<BlockPos, BlockState> was) {
        was.putIfAbsent(p.toImmutable(), w.getBlockState(p));
        w.setBlockState(p, now, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
    }

    /** Whether what stands here is of its making, or of no account: what somebody has set down in the hole meanwhile, where that can be done, is theirs and stays. */
    private static boolean own(BlockState is) {
        return is.isAir() || is.isReplaceable() || is.isOf(Blocks.LIGHT) || is.isOf(Blocks.BLACKSTONE) || is.isOf(Blocks.MAGMA_BLOCK) || is.isOf(Blocks.TUFF) || is.isOf(Blocks.COARSE_DIRT);
    }

    /** Whether all of it is where something can be done to it. */
    boolean here(ServerWorld w) {
        return Ground.lies(w, this.floor.add(-6, 0, -6)) && Ground.lies(w, this.floor.add(6, 0, 6)) && Ground.lies(w, this.floor.add(-6, 0, 6)) && Ground.lies(w, this.floor.add(6, 0, -6));
    }

    int left() {
        return this.was.size();
    }

    /** The ground closes, a little of it at a time, from the bottom and the rim. Says whether it is whole again. */
    boolean heals(ServerWorld w, int blocks) {
        List<Map.Entry<BlockPos, BlockState>> all = new ArrayList<>(this.was.entrySet());
        all.sort(java.util.Comparator.comparingInt(e -> e.getKey().getY() * 100 - (int)(e.getKey().getSquaredDistance(this.floor.getX(), e.getKey().getY(), this.floor.getZ()))));
        for (Map.Entry<BlockPos, BlockState> e : all.subList(0, Math.min(blocks, all.size()))) {
            BlockPos p = e.getKey();
            BlockState to = e.getValue();
            this.was.remove(p);
            if (!own(w.getBlockState(p))) {
                continue;
            }
            if (!to.getCollisionShape(w, p).isEmpty()) {
                // whoever stands there stands on it then
                for (Entity in : w.getOtherEntities(null, new Box(p), x -> !x.noClip && !x.hasVehicle())) {
                    in.requestTeleport(in.getX(), p.getY() + 1.0, in.getZ());
                }
            }
            w.setBlockState(p, to, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            if (w.random.nextInt(4) == 0 && !to.isAir()) {
                w.playSound(null, p, to.getSoundGroup().getPlaceSound(), SoundCategory.BLOCKS, 0.4F, 0.7F + w.random.nextFloat() * 0.2F);
            }
        }
        return this.was.isEmpty();
    }

    // ---- what is kept
    NbtCompound write() {
        NbtCompound n = new NbtCompound();
        n.putLong("floor", this.floor.asLong());
        NbtList list = new NbtList();
        this.was.forEach((p, s) -> {
            NbtCompound c = NbtHelper.fromBlockState(s);
            c.putLong("at", p.asLong());
            list.add(c);
        });
        n.put("was", list);
        return n;
    }

    static Crater read(ServerWorld w, NbtCompound n) {
        Map<BlockPos, BlockState> was = new LinkedHashMap<>();
        for (NbtElement e : n.getList("was", NbtElement.COMPOUND_TYPE)) {
            NbtCompound c = (NbtCompound)e;
            was.put(BlockPos.fromLong(c.getLong("at")), NbtHelper.toBlockState(w.createCommandRegistryWrapper(RegistryKeys.BLOCK), c));
        }
        return new Crater(BlockPos.fromLong(n.getLong("floor")), was);
    }
}
