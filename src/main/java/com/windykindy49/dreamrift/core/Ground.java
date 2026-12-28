package com.windykindy49.dreamrift.core;

import net.minecraft.server.world.ChunkTicketType;
import net.minecraft.server.world.ServerChunkManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.ChunkPos;

/**
 * A stretch of a world that is kept up for somebody, however far from it they are. It is asked for from the spot outwards where they are to be, ring after ring, each once the one within it is there: a
 * chunk that is asked for before its neighbours are up is tied beforehand to nearly three hundred of them in each of six stages, and holds a third of a megabyte until it is laid. Asked for in one go a
 * single dream takes a fifth of a gigabyte that way, and ten that begin together more than a small server has; and the spot itself, which is all one needs at first, waits in one queue with the rim.
 */
public final class Ground {
    /** So many chunks about the spot are asked for at first, then so many more from the middle with each ring; and the next ring is asked for after so many ticks at the latest, whatever has become of the last. */
    private static final int FIRST = 3, RING = 2, PATIENCE = 100;

    private final ServerWorld world;
    private final ChunkPos spot, middle;
    private final int most;
    private final Ticket on, off;
    private int r, waited;
    private boolean whole;

    /** How one ticket is given or taken back. (Each ticket type of the game has a kind of owner of its own.) */
    private interface Ticket {
        void of(ChunkPos at, int radius);
    }

    private Ground(ServerWorld world, ChunkPos spot, ChunkPos middle, int most, Ticket on, Ticket off) {
        this.world = world;
        this.spot = spot;
        this.middle = middle;
        this.most = most;
        this.on = on;
        this.off = off;
        on.of(spot, FIRST);
    }

    /** All that lies within so many chunks of the middle is kept, and the spot is there first. It is to be ticked once a tick, and to be let go of. */
    public static <T> Ground keep(ServerWorld world, ChunkTicketType<T> type, ChunkPos spot, ChunkPos middle, int most, T whose) {
        ServerChunkManager chunks = world.getChunkManager();
        return new Ground(world, spot, middle, most, (at, r) -> chunks.addTicket(type, at, r, whose), (at, r) -> chunks.removeTicket(type, at, r, whose));
    }

    public void tick() {
        if (this.whole || !this.up() && ++this.waited <= PATIENCE) {
            return;
        }
        this.waited = 0;
        int was = this.r;
        if (was >= this.most) {
            this.whole = true;
            this.off.of(this.spot, FIRST);
            return;
        }
        this.r = Math.min(this.most, (was == 0 ? FIRST : was) + RING);
        this.on.of(this.middle, this.r);
        if (was > 0) {
            this.off.of(this.middle, was);
        }
    }

    /** Whether every chunk of the last ring is there. */
    private boolean up() {
        ChunkPos at = this.r == 0 ? this.spot : this.middle;
        int ring = this.r == 0 ? FIRST : this.r;
        for (int i = -ring; i <= ring; i++) {
            if (!this.there(at.x + i, at.z - ring) || !this.there(at.x + i, at.z + ring) || !this.there(at.x - ring, at.z + i) || !this.there(at.x + ring, at.z + i)) {
                return false;
            }
        }
        return true;
    }

    private boolean there(int x, int z) {
        return this.world.getChunkManager().getWorldChunk(x, z) != null;
    }

    /**
     * Whether this chunk of a world lies ready. (The game's own question, isChunkLoaded, is answered with yes as soon as the chunk has been asked for; and whoever then looks at a block in it waits
     * till it is there, and the whole server with them. In a world as high as the deep that is long.)
     */
    public static boolean lies(net.minecraft.world.World world, int chunkX, int chunkZ) {
        return world.getChunkManager().getWorldChunk(chunkX, chunkZ) != null;
    }

    public static boolean lies(net.minecraft.world.World world, net.minecraft.util.math.BlockPos at) {
        return lies(world, at.getX() >> 4, at.getZ() >> 4);
    }

    /** What lies flat on a floor and is walked over: a carpet, a repeater, two layers of snow. */
    private static final double FLAT = 0.13;

    /** Whether there is room at this spot: nothing one would run into, or only what lies flat on the floor. (Somebody's bedroom has a carpet from wall to wall more often than not.) */
    public static boolean open(net.minecraft.world.BlockView world, net.minecraft.util.math.BlockPos at) {
        net.minecraft.util.shape.VoxelShape s = world.getBlockState(at).getCollisionShape(world, at);
        return s.isEmpty() || s.getMax(net.minecraft.util.math.Direction.Axis.Y) <= FLAT;
    }

    /** Whether this bears somebody as a floor does: whole ground, slabs of either kind, glass, a trodden path; and not a chest, a fence or the head of a bed. */
    public static boolean firm(net.minecraft.world.BlockView world, net.minecraft.util.math.BlockPos at) {
        net.minecraft.block.BlockState s = world.getBlockState(at);
        return s.isSolidBlock(world, at) || s.getBlock() instanceof net.minecraft.block.SlabBlock || s.isOf(net.minecraft.block.Blocks.DIRT_PATH) || s.isOf(net.minecraft.block.Blocks.FARMLAND)
            || s.isSideSolidFullSquare(world, at, net.minecraft.util.math.Direction.UP);
    }

    /** How far above the floor of this spot one stands who stands in it: a carpet's height, or nothing. */
    public static double over(net.minecraft.world.BlockView world, net.minecraft.util.math.BlockPos at) {
        net.minecraft.util.shape.VoxelShape s = world.getBlockState(at).getCollisionShape(world, at);
        return s.isEmpty() ? 0.0 : s.getMax(net.minecraft.util.math.Direction.Axis.Y);
    }

    /** Whether something can be set down here: there is nothing but air, or what gives way to it, or what lies flat on the floor. */
    public static boolean bare(net.minecraft.world.BlockView world, net.minecraft.util.math.BlockPos at) {
        net.minecraft.block.BlockState s = world.getBlockState(at);
        if (s.isAir()) {
            return true;
        }
        if (!s.getFluidState().isEmpty() || s.isIn(net.minecraft.registry.tag.BlockTags.FIRE)) {
            return false;
        }
        return s.isReplaceable() || s.isIn(net.minecraft.registry.tag.BlockTags.WOOL_CARPETS) || s.getBlock() instanceof net.minecraft.block.CarpetBlock;
    }

    /** Asks for the ground about a spot, and says whether it lies there: so many chunks to every side. It is to be asked again until it does, and nobody stands still for it. */
    public static boolean comes(ServerWorld world, net.minecraft.util.math.BlockPos spot, int around) {
        ChunkPos at = new ChunkPos(spot);
        world.getChunkManager().addTicket(ChunkTicketType.PORTAL, at, around + 1, spot.toImmutable());
        for (int x = -around; x <= around; x++) {
            for (int z = -around; z <= around; z++) {
                if (!lies(world, at.x + x, at.z + z)) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Whether this is the stretch about that chunk. */
    public boolean about(ChunkPos middle) {
        return this.middle.equals(middle);
    }

    public void letGo() {
        if (!this.whole) {
            this.off.of(this.spot, FIRST);
        }
        if (this.r > 0) {
            this.off.of(this.middle, this.r);
        }
    }
}
