package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.Mats;
import com.windykindy49.dreamrift.bed.room.Sheet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EmptyBlockView;

/**
 * Lays out a place that has been drawn on a sheet, some thousands of blocks a tick, over whatever stood there the last time. Whoever is on the way there has the dark before their eyes
 * meanwhile. What nobody can ever see, since it is closed in on every side, is left as it is.
 */
final class Laying {
    private static final int SETS = 6000, LOOKS = 120000;
    private final ServerWorld world;
    private final Sheet s;
    private final int x, z;
    private final BlockState[] states;
    private final boolean[] full;
    private final ArrayDeque<int[]> todo = new ArrayDeque<>();
    private int at;

    Laying(ServerWorld world, int plot, int strip, Sheet s, double fromX, double fromZ) {
        this.world = world;
        this.s = s;
        BlockPos o = Rooms.pos(plot, strip, 0, 0, 0);
        this.x = o.getX();
        this.z = o.getZ();
        List<String> names = s.names();
        this.states = new BlockState[names.size()];
        this.full = new boolean[names.size()];
        for (int i = 0; i < this.states.length; i++) {
            this.states[i] = Mats.state(names.get(i));
            this.full[i] = this.states[i].isOpaqueFullCube(EmptyBlockView.INSTANCE, BlockPos.ORIGIN);
        }
        List<int[]> all = new ArrayList<>();
        for (int cz = this.z + s.z0 >> 4; cz <= this.z + s.z1 >> 4; cz++) {
            for (int cx = this.x + s.x0 >> 4; cx <= this.x + s.x1 >> 4; cx++) {
                all.add(new int[]{cx, cz});
            }
        }
        all.sort(Comparator.comparingDouble(c -> Math.hypot((c[0] << 4) + 8 - this.x - fromX, (c[1] << 4) + 8 - this.z - fromZ)));
        this.todo.addAll(all);
    }

    private boolean closed(int px, int py, int pz) {
        return this.solid(px, py, pz) && this.solid(px - 1, py, pz) && this.solid(px + 1, py, pz) && this.solid(px, py - 1, pz) && this.solid(px, py + 1, pz) && this.solid(px, py, pz - 1) && this.solid(px, py, pz + 1);
    }

    private boolean solid(int px, int py, int pz) {
        return this.s.inside(px, py, pz) && this.full[this.s.get(px, py, pz)];
    }

    /** Goes on with it. True when all of it is laid. */
    boolean tick() {
        int sets = 0, looks = 0, waits = 0;
        BlockPos.Mutable p = new BlockPos.Mutable();
        while (!this.todo.isEmpty() && sets < SETS && looks < LOOKS && waits < this.todo.size()) {
            int[] c = this.todo.peek();
            if (this.world.getChunkManager().getWorldChunk(c[0], c[1]) == null) {
                if (this.at == 0) {
                    this.todo.add(this.todo.poll());
                    waits++;
                    continue;
                }
                break;
            }
            int x0 = Math.max(this.s.x0, (c[0] << 4) - this.x), x1 = Math.min(this.s.x1, (c[0] << 4) + 15 - this.x), z0 = Math.max(this.s.z0, (c[1] << 4) - this.z), z1 = Math.min(this.s.z1, (c[1] << 4) + 15 - this.z);
            int w = x1 - x0 + 1, l = z1 - z0 + 1, all = w * l * (this.s.y1 - this.s.y0 + 1);
            for (; this.at < all && sets < SETS && looks < LOOKS; this.at++, looks++) {
                int px = x0 + this.at % w, pz = z0 + this.at / w % l, py = this.s.y0 + this.at / (w * l);
                BlockState want = this.states[this.s.get(px, py, pz)];
                if (this.world.getBlockState(p.set(this.x + px, Rooms.Y0 + py, this.z + pz)) != want && !this.closed(px, py, pz)) {
                    this.world.setBlockState(p.toImmutable(), want, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
                    sets++;
                }
            }
            if (this.at >= all) {
                this.at = 0;
                this.todo.poll();
            }
        }
        return this.todo.isEmpty();
    }
}
