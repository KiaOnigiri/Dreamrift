package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.block.SleepBlocks;
import com.windykindy49.dreamrift.entity.DreamMothEntity;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModParticles;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.PersistentState;
import net.minecraft.world.World;

/**
 * Seepage: dreaming leaves a trace in the waking world. The more full dreams are slept by a headboard (the last ten count), the more
 * the place around it changes; and every nightmare driven off but not solved leaves a dark stain there. It belongs to the block, not to the player.
 */
public final class Seepage extends PersistentState {
    public static int LIGHT = 3, MARKED = 6, STRONG = 10, MAX_STAINS = 3;
    public static int REACH = 4;

    public static final class Spot {
        public int dreams;
        public int stains;
        /** The day the bedside shade last stood up here. */
        public long shadeDay = -1L;
    }

    private final Map<String, Spot> spots = new HashMap<>();

    private static String key(World world, BlockPos pos) {
        return world.getRegistryKey().getValue() + "|" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    public static Seepage of(MinecraftServer server) {
        return server.getOverworld().getPersistentStateManager().getOrCreate(Seepage::read, Seepage::new, "dreamrift_seepage");
    }

    private static Seepage read(NbtCompound nbt) {
        Seepage s = new Seepage();
        NbtCompound all = nbt.getCompound("spots");
        for (String k : all.getKeys()) {
            NbtCompound n = all.getCompound(k);
            Spot spot = new Spot();
            spot.dreams = n.getInt("dreams");
            spot.stains = n.getInt("stains");
            spot.shadeDay = n.getLong("shadeDay");
            s.spots.put(k, spot);
        }
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtCompound all = new NbtCompound();
        this.spots.forEach((k, spot) -> {
            NbtCompound n = new NbtCompound();
            n.putInt("dreams", spot.dreams);
            n.putInt("stains", spot.stains);
            n.putLong("shadeDay", spot.shadeDay);
            all.put(k, n);
        });
        nbt.put("spots", all);
        return nbt;
    }

    /** The headboard by which someone sleeps at {@code bed}, or null. */
    public static BlockPos headboard(World world, BlockPos bed) {
        for (BlockPos p : BlockPos.iterate(bed.add(-2, -1, -2), bed.add(2, 1, 2))) {
            if (world.getBlockState(p).isOf(ModBlocks.DREAMER_HEADBOARD)) {
                return p.toImmutable();
            }
        }
        return null;
    }

    public static Spot at(ServerWorld world, BlockPos headboard, boolean create) {
        Seepage s = of(world.getServer());
        String k = key(world, headboard);
        Spot spot = s.spots.get(k);
        if (spot == null && create) {
            spot = new Spot();
            s.spots.put(k, spot);
            s.markDirty();
        }
        return spot;
    }

    /**
     * Whether dreams seep into the waking world at all: the server says (config, /dreamrift seepage). Off, no headboard counts dreams or
     * stains and none does anything to its room; what was counted before is kept, and is there again when it is turned back on.
     */
    public static boolean enabled = true;

    /** How many of the last ten full dreams were slept by this headboard. */
    public static int dreams(World world, BlockPos headboard) {
        if (!enabled || !(world instanceof ServerWorld sw) || headboard == null) {
            return 0;
        }
        Spot spot = at(sw, headboard, false);
        return spot == null ? 0 : spot.dreams;
    }

    public static int stains(World world, BlockPos headboard) {
        if (!enabled || !(world instanceof ServerWorld sw) || headboard == null) {
            return 0;
        }
        Spot spot = at(sw, headboard, false);
        return spot == null ? 0 : spot.stains;
    }

    /** The strongest seepage of any headboard within {@code reach} of a place; things that draw on it ask here. */
    public static int near(World world, BlockPos pos, int reach) {
        int best = 0;
        for (BlockPos p : BlockPos.iterate(pos.add(-reach, -2, -reach), pos.add(reach, 2, reach))) {
            if (world.getBlockState(p).isOf(ModBlocks.DREAMER_HEADBOARD)) {
                best = Math.max(best, dreams(world, p));
            }
        }
        return best;
    }

    private static ServerWorld bodyWorld(ServerPlayerEntity player, Dreamer d) {
        return player.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
    }

    /** A full dream was slept: the headboard it was slept by remembers it. */
    public static void onFullSleep(ServerPlayerEntity player, Dreamer d) {
        ServerWorld world = bodyWorld(player, d);
        BlockPos board = !enabled || world == null ? null : headboard(world, BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ));
        if (board == null) {
            return;
        }
        Spot spot = at(world, board, true);
        if (spot.dreams < STRONG) {
            spot.dreams++;
            of(world.getServer()).markDirty();
            if (spot.dreams == LIGHT || spot.dreams == MARKED || spot.dreams == STRONG) {
                Sonnik.learn(player, "seepage");
            }
        }
    }

    /** A nightmare ended by this headboard: solved, it washes the stains away; driven off, it leaves one more, unless a night light stands by. */
    public static void onNightmare(ServerPlayerEntity player, Dreamer d, boolean solved) {
        // solved or not, it is counted for the whole server
        if (solved) {
            Invasion.shrink(player.getServer(), Invasion.OWN);
        } else {
            Invasion.grow(player.getServer(), Invasion.OWN);
        }
        ServerWorld world = bodyWorld(player, d);
        BlockPos bed = BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ);
        BlockPos board = !enabled || world == null ? null : headboard(world, bed);
        if (board == null) {
            return;
        }
        Spot spot = at(world, board, true);
        if (solved) {
            spot.stains = 0;
        } else if (!SleepBlocks.NightLight.near(world, bed) && spot.stains < MAX_STAINS) {
            spot.stains++;
            Sonnik.learn(player, "stains");
        }
        of(world.getServer()).markDirty();
    }

    /** Moon water poured on a headboard. Returns whether there was anything to wash off. */
    public static boolean wash(ServerWorld world, BlockPos headboard) {
        Spot spot = at(world, headboard, false);
        if (spot == null || spot.stains == 0) {
            return false;
        }
        spot.stains = 0;
        of(world.getServer()).markDirty();
        return true;
    }

    public static void forget(ServerWorld world, BlockPos headboard) {
        Seepage s = of(world.getServer());
        if (s.spots.remove(key(world, headboard)) != null) {
            s.markDirty();
        }
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTicks() % 40 != 0) {
                return;
            }
            Seepage s = of(server);
            if (!enabled || s.spots.isEmpty()) {
                return;
            }
            for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                ServerWorld world = player.getServerWorld();
                if (DreamWorld.isDreamWorld(world)) {
                    continue;
                }
                String prefix = world.getRegistryKey().getValue() + "|";
                for (Map.Entry<String, Spot> e : s.spots.entrySet()) {
                    if (!e.getKey().startsWith(prefix)) {
                        continue;
                    }
                    String[] c = e.getKey().substring(prefix.length()).split(",");
                    BlockPos board = new BlockPos(Integer.parseInt(c[0]), Integer.parseInt(c[1]), Integer.parseInt(c[2]));
                    if (board.getSquaredDistance(player.getBlockPos()) > 40.0 * 40.0 || !world.isChunkLoaded(board)) {
                        continue;
                    }
                    if (!world.getBlockState(board).isOf(ModBlocks.DREAMER_HEADBOARD)) {
                        continue;
                    }
                    around(world, board, e.getValue(), server.getTicks());
                }
            }
        });
    }

    /** What a headboard does to the room it stands in. Called every two seconds while a player is near. */
    private static void around(ServerWorld world, BlockPos board, Spot spot, int ticks) {
        net.minecraft.util.math.random.Random r = world.random;
        boolean night = !world.isDay();
        double x = board.getX() + 0.5, y = board.getY() + 0.5, z = board.getZ() + 0.5;
        if (spot.dreams >= LIGHT && night) {
            world.spawnParticles(ModParticles.DREAM_DUST, x, y + 0.9, z, 2 + spot.dreams / 3, 1.2, 0.5, 1.2, 0.004);
            if (ticks % 400 == 0 && world.getEntitiesByClass(DreamMothEntity.class, new Box(board).expand(12.0), e -> true).size() < 2 + spot.dreams / 4) {
                DreamMothEntity moth = ModEntities.DREAM_MOTH.create(world);
                BlockPos at = board.add(r.nextInt(7) - 3, 1 + r.nextInt(2), r.nextInt(7) - 3);
                if (moth != null && world.getBlockState(at).isAir()) {
                    moth.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, r.nextFloat() * 360.0F, 0.0F);
                    world.spawnEntity(moth);
                }
            }
        }
        if (spot.dreams >= MARKED) {
            // sleep-grass sprouts by itself: the only way to grow it in the waking world
            if (ticks % 1200 == 0) {
                int have = 0;
                for (BlockPos p : BlockPos.iterate(board.add(-REACH, -2, -REACH), board.add(REACH, 2, REACH))) {
                    if (world.getBlockState(p).isOf(ModBlocks.SLEEP_GRASS)) {
                        have++;
                    }
                }
                for (int i = 0; i < 12 && have < 6; i++) {
                    BlockPos p = board.add(r.nextInt(REACH * 2 + 1) - REACH, r.nextInt(4) - 2, r.nextInt(REACH * 2 + 1) - REACH);
                    BlockState floor = world.getBlockState(p.down());
                    if (world.getBlockState(p).isAir() && (floor.isIn(BlockTags.DIRT) || floor.isOf(Blocks.FARMLAND) || floor.isOf(Blocks.MOSS_BLOCK))) {
                        world.setBlockState(p, ModBlocks.SLEEP_GRASS.getDefaultState(), 3);
                        world.spawnParticles(ModParticles.DREAM_DUST, p.getX() + 0.5, p.getY() + 0.4, p.getZ() + 0.5, 8, 0.2, 0.2, 0.2, 0.01);
                        break;
                    }
                }
            }
            // small things dropped here hang a little above the floor
            for (ItemEntity item : world.getEntitiesByClass(ItemEntity.class, new Box(board).expand(REACH, 2.0, REACH), e -> e.isOnGround())) {
                item.setVelocity(item.getVelocity().x, 0.16 + r.nextDouble() * 0.05, item.getVelocity().z);
                item.velocityModified = true;
            }
        }
        if (spot.dreams >= STRONG && night) {
            // a window flickers in the room, and through it the plane of dreams shows
            for (int i = 0; i < 10; i++) {
                world.spawnParticles(ModParticles.EDGE_SHARD, x + 2.5, y + 0.4 + r.nextDouble() * 1.8, z + (r.nextDouble() - 0.5) * 1.4, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
        if (spot.stains >= 1) {
            world.spawnParticles(ModParticles.NIGHTMARE_DUST, x, y + 0.6, z, spot.stains * 2, 0.5, 0.4, 0.5, 0.004);
            if (night) {
                // the lights about it grow dim
                for (ServerPlayerEntity p : world.getEntitiesByClass(ServerPlayerEntity.class, new Box(board).expand(REACH), e -> !e.isSpectator())) {
                    p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 80, 0, true, false, false));
                }
            }
        }
        if (spot.stains >= MAX_STAINS && night) {
            long day = world.getTimeOfDay() / 24000L;
            boolean sleeper = !world.getEntitiesByClass(SleepingBodyEntity.class, new Box(board).expand(4.0), e -> true).isEmpty()
                || !world.getEntitiesByClass(ServerPlayerEntity.class, new Box(board).expand(4.0), ServerPlayerEntity::isSleeping).isEmpty();
            // (on Peaceful nothing comes of itself to do harm)
            if (sleeper && spot.shadeDay != day && world.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL) {
                spot.shadeDay = day;
                of(world.getServer()).markDirty();
                bedsideShade(world, board);
            }
        }
    }

    /** The Shade that three stains raise by the bed: weak, it hardly hurts, but it wakes the sleeper. Nothing falls from it. */
    private static void bedsideShade(ServerWorld world, BlockPos board) {
        for (int i = 0; i < 16; i++) {
            BlockPos at = board.add(world.random.nextInt(7) - 3, world.random.nextInt(3) - 1, world.random.nextInt(7) - 3);
            if (world.getBlockState(at).isAir() && world.getBlockState(at.up()).isAir() && world.getBlockState(at.down()).isSolidBlock(world, at.down())) {
                ShadeEntity shade = new ShadeEntity(ModEntities.SHADE, world);
                shade.setSource(EntityType.ZOMBIE);
                shade.setBedside();
                shade.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
                world.spawnEntity(shade);
                world.spawnParticles(ModParticles.NIGHTMARE_DUST, at.getX() + 0.5, at.getY() + 1.0, at.getZ() + 0.5, 30, 0.3, 0.8, 0.3, 0.03);
                return;
            }
        }
    }
}
