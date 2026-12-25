package com.windykindy49.dreamrift.bed.night;

import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Strip;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;

/**
 * Lays the light of the door on the floor: the blocks it falls on have a lit face. It narrows a step at a time, and a step is told to the
 * floor over several ticks, so that no tick has much to do.
 */
final class StripLight {
    /** The spots of the floor that go dark at each step, the farther from the door the later in the list. */
    private static final List<List<int[]>> SPOTS = spots();
    private static final int AT_ONCE = 130;
    private final NightRun run;
    private final ArrayDeque<int[]> todo = new ArrayDeque<>();
    private int step;

    StripLight(NightRun run) {
        this.run = run;
    }

    private static List<List<int[]>> spots() {
        List<List<int[]>> out = new ArrayList<>();
        for (int k = 0; k <= Strip.STEPS; k++) {
            out.add(new ArrayList<>());
        }
        for (int x = Room.W - 1; x >= 0; x--) {
            for (int z = 0; z < Room.L; z++) {
                for (int k = 1; k <= Strip.STEPS; k++) {
                    if (Strip.in(x + 0.5, z + 0.5, k / (double)Strip.STEPS)) {
                        out.get(k).add(new int[]{x, z});
                        break;
                    }
                }
            }
        }
        return out;
    }

    /** What the floor was told last, in a room that is come back to. */
    void from(int step) {
        this.step = Math.max(0, Math.min(Strip.STEPS, step));
    }

    int step() {
        return this.step;
    }

    void to(double open) {
        int want = (int)Math.round(open * Strip.STEPS);
        while (this.step < want) {
            this.step++;
            this.add(this.step, 1);
        }
        while (this.step > want) {
            this.add(this.step, 0);
            this.step--;
        }
    }

    private void add(int k, int on) {
        for (int[] s : SPOTS.get(k)) {
            this.todo.add(new int[]{s[0], s[1], on});
        }
    }

    void tick(ServerWorld world) {
        // (when the door has just been set ajar there is much to do and nothing else going on)
        int most = this.todo.size() > 1500 ? AT_ONCE * 2 : AT_ONCE;
        for (int i = 0; i < most && !this.todo.isEmpty(); i++) {
            int[] s = this.todo.poll();
            for (int y = -1; y <= Room.PILE; y++) {
                BlockPos p = this.run.pos(s[0], y, s[1]);
                BlockState state = world.getBlockState(p);
                if (ours(state) && state.get(Properties.LIT) != (s[2] == 1)) {
                    world.setBlockState(p, state.with(Properties.LIT, s[2] == 1), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                }
            }
        }
    }

    private static boolean ours(BlockState state) {
        return state.isOf(BedBlocks.BOARDS) || state.isOf(BedBlocks.CARPET) || state.isOf(BedBlocks.PILE);
    }
}
