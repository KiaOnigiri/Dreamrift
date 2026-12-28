package com.windykindy49.dreamrift.hotel;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;

/**
 * The builders of the hotel. Rooms are put up ahead of the guests and taken down behind them, a little every tick, without a sound and without
 * telling the neighbours; what somebody already waits for is finished at once.
 */
public final class Works {
    /** So many blocks are laid or taken away in one tick, over the whole hotel. */
    public static int BLOCKS_PER_TICK = 450;
    static final int FLAGS = Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS;
    /** Holds the ground of a room that is wanted soon, for a quarter of a minute at a time. */
    private static final ChunkTicketType<ChunkPos> AHEAD = ChunkTicketType.create("dreamrift_hotel", Comparator.comparingLong(ChunkPos::toLong), 320);
    private static final Deque<Job> JOBS = new ArrayDeque<>();

    private Works() {
    }

    /** A piece of work that can be done by portions. */
    abstract static class Job {
        final int[] box;
        boolean done;
        private int waited;

        Job(int[] box) {
            this.box = box;
        }

        /** Does up to {@code budget} blocks' worth of it, and returns how many it did. */
        abstract int work(ServerWorld world, int budget);

        /** Whether the ground is there to work on; asks for it if it is not. */
        boolean ground(ServerWorld world) {
            boolean all = true;
            for (int cx = this.box[0] >> 4; cx <= this.box[3] >> 4; cx++) {
                for (int cz = this.box[2] >> 4; cz <= this.box[5] >> 4; cz++) {
                    // (asked for in the way that never waits: a piece of ground that is on its way would hold the whole server up till it has come)
                    if (world.getChunkManager().getWorldChunk(cx, cz) == null || !this.peopled(world, cx, cz)) {
                        if (this.waited % 40 == 0) {
                            world.getChunkManager().addTicket(AHEAD, new ChunkPos(cx, cz), 1, new ChunkPos(cx, cz));
                        }
                        all = false;
                    }
                }
            }
            // (it does not wait for ever: then the ground is simply taken, and the server waits for it. Whoever needs a room at once has it finished and does not come this way)
            return all || ++this.waited > this.patience();
        }

        /** Whether whoever stands in this part of the ground is there too: they come back from the disk a moment after it, and are waited for, to be swept out. */
        private boolean peopled(ServerWorld world, int cx, int cz) {
            return world.isChunkLoaded(ChunkPos.toLong(cx, cz));
        }

        int patience() {
            return 200;
        }

        final void finish(ServerWorld world) {
            while (!this.done) {
                this.work(world, Integer.MAX_VALUE);
            }
        }
    }

    /** Takes away everything in a box. */
    static final class Clear extends Job {
        private int at;

        Clear(int[] box) {
            super(box);
        }

        @Override
        int patience() {
            return 600;
        }

        @Override
        int work(ServerWorld world, int budget) {
            int sx = this.box[3] - this.box[0] + 1, sy = this.box[4] - this.box[1] + 1, sz = this.box[5] - this.box[2] + 1;
            int all = sx * sy * sz, did = 0, looked = 0;
            if (this.at == 0) {
                sweep(world, this.box);
            }
            BlockPos.Mutable p = new BlockPos.Mutable();
            // from the ceiling down, so that nothing hangs or stands on what is gone; looking at an empty place costs a twentieth of clearing a full one
            while (this.at < all && did < budget && looked < budget * 20L) {
                int i = all - 1 - this.at++;
                p.set(this.box[0] + i % sx, this.box[1] + i / (sx * sz), this.box[2] + i / sx % sz);
                looked++;
                if (!world.getBlockState(p).isAir()) {
                    world.setBlockState(p, Blocks.AIR.getDefaultState(), FLAGS);
                    did++;
                }
            }
            if (this.at >= all) {
                sweep(world, this.box);
                this.done = true;
            }
            return did + looked / 20;
        }
    }

    /** Whoever and whatever was left in a room goes with it, except guests. */
    static void sweep(ServerWorld world, int[] b) {
        for (Entity e : world.getOtherEntities(null, new Box(b[0], b[1], b[2], b[3] + 1.0, b[4] + 1.0, b[5] + 1.0), e -> !(e instanceof PlayerEntity))) {
            e.discard();
        }
    }

    static void add(Job job) {
        JOBS.add(job);
    }

    /** Has whatever stands in this box taken away, by and by. */
    public static void clear(int[] box) {
        add(new Clear(box));
    }

    /** Whatever is still to be done in this box is done now: something else is to be laid there, and would be taken away with what was there before. */
    public static void settle(ServerWorld world, int[] box) {
        for (Job j : touching(box)) {
            finish(world, j);
            HotelState.of(world.getServer()).cleared(j.box);
        }
    }

    /** Builds go before clearing. */
    static void addFirst(Job job) {
        JOBS.addFirst(job);
    }

    /** Whether something is still to be cleared or built inside this box. */
    static List<Job> touching(int[] box) {
        List<Job> out = new ArrayList<>();
        for (Job j : JOBS) {
            int[] o = j.box;
            if (o[0] <= box[3] && o[3] >= box[0] && o[1] <= box[4] && o[4] >= box[1] && o[2] <= box[5] && o[5] >= box[2]) {
                out.add(j);
            }
        }
        return out;
    }

    static void finish(ServerWorld world, Job job) {
        job.finish(world);
        JOBS.remove(job);
    }

    static void hold(ServerWorld world, int[] box) {
        for (int cx = box[0] >> 4; cx <= box[3] >> 4; cx++) {
            for (int cz = box[2] >> 4; cz <= box[5] >> 4; cz++) {
                world.getChunkManager().addTicket(AHEAD, new ChunkPos(cx, cz), 2, new ChunkPos(cx, cz));
            }
        }
    }

    static int waiting() {
        return JOBS.size();
    }

    static void tick(ServerWorld world, HotelState state) {
        int budget = BLOCKS_PER_TICK;
        for (Iterator<Job> it = JOBS.iterator(); it.hasNext() && budget > 0;) {
            Job job = it.next();
            // (a room that was given up before it stood is not put up any further)
            if (!job.done && job.ground(world)) {
                budget -= job.work(world, budget);
            }
            if (job.done) {
                it.remove();
                if (job instanceof Clear) {
                    state.cleared(job.box);
                }
            }
        }
    }

    static void forget() {
        JOBS.clear();
    }

    static BlockState air() {
        return Blocks.AIR.getDefaultState();
    }
}
