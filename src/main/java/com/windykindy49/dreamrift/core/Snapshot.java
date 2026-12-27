package com.windykindy49.dreamrift.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

/** A piece of the waking world remembered block by block, so a dream can be put together from it later. */
public final class Snapshot {
    private Snapshot() {
    }

    /** Remembers the blocks in a box around {@code center}: {@code r} blocks each way, from {@code down} below to {@code up} above. */
    public static NbtCompound capture(ServerWorld world, BlockPos center, int r, int down, int up) {
        int sx = r * 2 + 1, sy = down + up + 1, sz = r * 2 + 1;
        List<BlockState> palette = new ArrayList<>();
        Map<BlockState, Integer> index = new HashMap<>();
        int[] data = new int[sx * sy * sz];
        BlockPos.Mutable p = new BlockPos.Mutable();
        int i = 0;
        for (int y = 0; y < sy; y++) {
            for (int z = 0; z < sz; z++) {
                for (int x = 0; x < sx; x++) {
                    p.set(center.getX() - r + x, center.getY() - down + y, center.getZ() - r + z);
                    BlockState st = world.isInBuildLimit(p) ? world.getBlockState(p) : Blocks.AIR.getDefaultState();
                    Integer k = index.get(st);
                    if (k == null) {
                        k = palette.size();
                        palette.add(st);
                        index.put(st, k);
                    }
                    data[i++] = k;
                }
            }
        }
        NbtCompound n = new NbtCompound();
        n.putInt("sx", sx);
        n.putInt("sy", sy);
        n.putInt("sz", sz);
        n.putInt("down", down);
        NbtList pal = new NbtList();
        for (BlockState st : palette) {
            pal.add(NbtHelper.fromBlockState(st));
        }
        n.put("palette", pal);
        n.putIntArray("data", data);
        return n;
    }

    public interface Sink {
        /** Called for every remembered block that is not air; dx and dz are measured from the middle column, dy from the level the capture was centred on. */
        void block(int dx, int dy, int dz, BlockState state);
    }

    public static void each(NbtCompound n, Sink sink) {
        int sx = n.getInt("sx"), sy = n.getInt("sy"), sz = n.getInt("sz"), down = n.getInt("down");
        NbtList pal = n.getList("palette", NbtElement.COMPOUND_TYPE);
        BlockState[] palette = new BlockState[pal.size()];
        for (int k = 0; k < palette.length; k++) {
            palette[k] = NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(), pal.getCompound(k));
        }
        int[] data = n.getIntArray("data");
        if (data.length != sx * sy * sz) {
            return;
        }
        int i = 0;
        for (int y = 0; y < sy; y++) {
            for (int z = 0; z < sz; z++) {
                for (int x = 0; x < sx; x++) {
                    int k = data[i++];
                    if (k >= 0 && k < palette.length && !palette[k].isAir()) {
                        sink.block(x - sx / 2, y - down, z - sz / 2, palette[k]);
                    }
                }
            }
        }
    }

    /** Whether a remembered block may stand in a dream as it is. Things that would run, burn or spread on their own are left out. */
    public static boolean dreamable(BlockState st) {
        Block b = st.getBlock();
        return b != Blocks.FIRE && b != Blocks.SOUL_FIRE && b != Blocks.LAVA && b != Blocks.TNT && b != Blocks.NETHER_PORTAL && b != Blocks.END_PORTAL
            && b != Blocks.END_GATEWAY && b != Blocks.SPAWNER && b != Blocks.BEDROCK && !(b instanceof BedBlock) && b != com.windykindy49.dreamrift.hotel.own.OwnThings.SHELL;
    }
}
