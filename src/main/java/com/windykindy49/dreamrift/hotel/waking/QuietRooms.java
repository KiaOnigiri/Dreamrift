package com.windykindy49.dreamrift.hotel.waking;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.entity.HotelSignEntity;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * What a sign on a door does in the waking world. Behind a door with "Do not disturb" nothing hostile looks for anybody, and such a door is not broken
 * down. Behind one with "Please make up the room" what lies on the floor finds its way into the nearest chest. The room is whatever is shut off behind
 * the door, on the side the sign does not hang on; a place that is not shut off is no room.
 */
public final class QuietRooms {
    /** The most blocks of air a room can have. */
    public static int LARGEST = 900;
    /** How often a room is measured anew and how often it is made up, in ticks. */
    private static final int MEASURED = 100, MADE_UP = 30;

    private static final class Zone {
        final ServerWorld world;
        final BlockPos door;
        final boolean tidy;
        LongOpenHashSet cells = new LongOpenHashSet();
        Box box;
        long measured, seen;

        Zone(ServerWorld world, BlockPos door, boolean tidy) {
            this.world = world;
            this.door = door;
            this.tidy = tidy;
        }

        boolean holds(Entity e) {
            return this.box != null && e.getWorld() == this.world && this.box.contains(e.getPos()) && (this.cells.contains(BlockPos.asLong(e.getBlockX(), e.getBlockY(), e.getBlockZ()))
                || this.cells.contains(BlockPos.asLong(e.getBlockX(), (int)Math.floor(e.getY() + 0.6), e.getBlockZ())));
        }
    }

    private static final Map<String, Zone> ZONES = new HashMap<>();

    private QuietRooms() {
    }

    private static String key(World world, BlockPos door) {
        return world.getRegistryKey().getValue() + "@" + door.asLong();
    }

    public static void changed(World world, BlockPos door) {
        ZONES.remove(key(world, door));
    }

    /** A sign has just been hung: its room is measured at once, and whoever was after somebody in there has lost them. */
    public static void hung(HotelSignEntity sign) {
        if (!(sign.getWorld() instanceof ServerWorld world) || Hotel.is(world)) {
            return;
        }
        Zone z = new Zone(world, sign.door().toImmutable(), sign.tidy());
        z.seen = world.getTime();
        z.measured = Math.max(1L, world.getTime());
        measure(z, sign.side().getOpposite());
        ZONES.put(key(world, sign.door()), z);
        if (!z.tidy && z.box != null) {
            lose(z);
        }
    }

    static void clear() {
        ZONES.clear();
    }

    static void tick(net.minecraft.server.MinecraftServer server) {
        if (server.getTicks() % 10 != 3) {
            return;
        }
        for (HotelSignEntity sign : HotelSignEntity.hung()) {
            if (!(sign.getWorld() instanceof ServerWorld world) || world.getServer() != server || Hotel.is(world) || world.getPlayers().isEmpty()) {
                continue;
            }
            Zone z = ZONES.computeIfAbsent(key(world, sign.door()), k -> new Zone(world, sign.door().toImmutable(), sign.tidy()));
            z.seen = world.getTime();
            if (z.measured == 0L || world.getTime() - z.measured >= MEASURED) {
                z.measured = Math.max(1L, world.getTime());
                measure(z, sign.side().getOpposite());
            }
        }
        for (Iterator<Zone> it = ZONES.values().iterator(); it.hasNext();) {
            Zone z = it.next();
            if (z.world.getTime() - z.seen > 200) {
                it.remove();
            } else if (z.box != null) {
                if (z.tidy) {
                    if (server.getTicks() % MADE_UP == 3) {
                        makeUp(z);
                    }
                } else {
                    lose(z);
                }
            }
        }
    }

    /** Walks through the air behind the door as far as walls and shut doors let it. */
    private static void measure(Zone z, Direction in) {
        LongOpenHashSet cells = new LongOpenHashSet();
        Deque<BlockPos> open = new ArrayDeque<>();
        BlockPos first = z.door.offset(in);
        open.add(first);
        cells.add(first.asLong());
        int x0 = first.getX(), y0 = first.getY(), z0 = first.getZ(), x1 = x0, y1 = y0, z1 = z0;
        while (!open.isEmpty()) {
            BlockPos p = open.poll();
            x0 = Math.min(x0, p.getX());
            y0 = Math.min(y0, p.getY());
            z0 = Math.min(z0, p.getZ());
            x1 = Math.max(x1, p.getX());
            y1 = Math.max(y1, p.getY());
            z1 = Math.max(z1, p.getZ());
            for (Direction d : Direction.values()) {
                BlockPos q = p.offset(d);
                if (cells.contains(q.asLong())) {
                    continue;
                }
                if (!Ground.lies(z.world, q)) {
                    // (at the rim of what is loaded the room is let be as it was measured when all of it was there: the whole server would wait for the other half of it, every five seconds)
                    return;
                }
                if (shut(z.world, q)) {
                    continue;
                }
                cells.add(q.asLong());
                open.add(q);
                if (cells.size() > LARGEST) {
                    // it goes on and on: this is no room
                    z.cells = new LongOpenHashSet();
                    z.box = null;
                    return;
                }
            }
        }
        z.cells = cells;
        z.box = new Box(x0, y0, z0, x1 + 1.0, y1 + 1.0, z1 + 1.0);
    }

    /** What bounds a room: anything that fills its block, a pane, and any door, open or shut. */
    private static boolean shut(World world, BlockPos p) {
        BlockState st = world.getBlockState(p);
        return st.getBlock() instanceof DoorBlock || st.getBlock() instanceof net.minecraft.block.TrapdoorBlock || st.getBlock() instanceof net.minecraft.block.PaneBlock
            || st.isFullCube(world, p) || st.isIn(net.minecraft.registry.tag.BlockTags.WALLS) || st.isIn(net.minecraft.registry.tag.BlockTags.IMPERMEABLE);
    }

    /** Whether nothing hostile outside of its room may look for this one. */
    public static boolean undisturbed(LivingEntity who, Entity by) {
        if (ZONES.isEmpty()) {
            return false;
        }
        for (Zone z : ZONES.values()) {
            if (!z.tidy && z.holds(who) && !z.holds(by)) {
                return true;
            }
        }
        return false;
    }

    /** Whether "Do not disturb" hangs on this door. */
    public static boolean quiet(World world, BlockPos door) {
        if (ZONES.isEmpty()) {
            return false;
        }
        BlockState st = world.getBlockState(door);
        BlockPos low = st.getBlock() instanceof DoorBlock && st.get(DoorBlock.HALF) == net.minecraft.block.enums.DoubleBlockHalf.UPPER ? door.down() : door;
        Zone z = ZONES.get(key(world, low));
        return z != null && !z.tidy;
    }

    /** Those who were already after somebody lose them once the door with the sign is between them. */
    private static void lose(Zone z) {
        for (LivingEntity who : z.world.getEntitiesByClass(LivingEntity.class, z.box, z::holds)) {
            for (MobEntity mob : z.world.getEntitiesByClass(MobEntity.class, who.getBoundingBox().expand(24.0), m -> m.getTarget() == who && !z.holds(m))) {
                mob.setTarget(null);
                mob.getBrain().forget(net.minecraft.entity.ai.brain.MemoryModuleType.ATTACK_TARGET);
            }
        }
    }

    private static void makeUp(Zone z) {
        for (ItemEntity e : z.world.getEntitiesByClass(ItemEntity.class, z.box, i -> i.isAlive() && i.getItemAge() > 40 && z.holds(i))) {
            Inventory best = null;
            double d = 1.0E9;
            BlockPos at = null;
            for (BlockEntity be : chests(z)) {
                double q = be.getPos().getSquaredDistance(e.getPos());
                if (q < d && be instanceof Inventory inv && takes(inv, e.getStack())) {
                    d = q;
                    best = HopperBlockEntity.getInventoryAt(z.world, be.getPos());
                    at = be.getPos();
                }
            }
            if (best == null) {
                continue;
            }
            ItemStack left = HopperBlockEntity.transfer(null, best, e.getStack().copy(), null);
            if (left.getCount() == e.getStack().getCount()) {
                continue;
            }
            Vec3d p = e.getPos();
            z.world.spawnParticles(net.minecraft.particle.ParticleTypes.POOF, p.x, p.y + 0.1, p.z, 3, 0.1, 0.05, 0.1, 0.01);
            z.world.playSound(null, at, HotelSounds.FOUND, SoundCategory.BLOCKS, 0.25F, 1.4F);
            if (left.isEmpty()) {
                e.discard();
            } else {
                e.setStack(left);
            }
        }
    }

    private static boolean takes(Inventory inv, ItemStack stack) {
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (inv.isValid(i, stack) && (s.isEmpty() || ItemStack.canCombine(s, stack) && s.getCount() < s.getMaxCount())) {
                return true;
            }
        }
        return false;
    }

    private static java.util.List<BlockEntity> chests(Zone z) {
        java.util.List<BlockEntity> out = new ArrayList<>();
        for (int cx = (int)z.box.minX - 1 >> 4; cx <= (int)z.box.maxX + 1 >> 4; cx++) {
            for (int cz = (int)z.box.minZ - 1 >> 4; cz <= (int)z.box.maxZ + 1 >> 4; cz++) {
                net.minecraft.world.chunk.WorldChunk ground = z.world.getChunkManager().getWorldChunk(cx, cz);
                if (ground == null) {
                    continue;
                }
                for (BlockEntity be : ground.getBlockEntities().values()) {
                    if (be instanceof net.minecraft.block.entity.LockableContainerBlockEntity && !(be instanceof net.minecraft.block.entity.AbstractFurnaceBlockEntity)
                        && !(be instanceof HopperBlockEntity) && !(be instanceof net.minecraft.block.entity.BrewingStandBlockEntity) && beside(z, be.getPos())) {
                        out.add(be);
                    }
                }
            }
        }
        return out;
    }

    private static boolean beside(Zone z, BlockPos p) {
        if (z.cells.contains(p.asLong())) {
            return true;
        }
        for (Direction d : Direction.values()) {
            if (z.cells.contains(p.offset(d).asLong())) {
                return true;
            }
        }
        return false;
    }
}
