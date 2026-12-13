package com.windykindy49.dreamrift.core;

import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

/**
 * The garden of one's own dream. A dream is made anew every night, but the garden beds its dreamer has set down by the bed of the
 * dream are remembered, with what stood on each when they woke, and stand there again the next night. What is planted on a bed
 * grows while its owner sleeps: a sapling comes up into a sleep tree, sleep grass seeds itself onto the bare beds beside it and
 * sheds a tuft now and then.
 */
public final class Garden {
    /** How many beds a dream keeps, and how far from the bed of the dream one may stand. */
    public static final int MOST = 8, NEAR = 12;
    public static final String GRASS = "grass", SAPLING = "sapling", TREE = "tree";
    /** How many tufts a bed of grass sheds in one sleep. */
    public static final int TUFTS = 2;
    /** The dreamers whose garden stands in the dream they are having: only theirs is looked at when they wake. */
    private static final Set<UUID> SHOWN = new HashSet<>();
    private static final java.util.Map<Long, Integer> SHED = new java.util.HashMap<>();

    private Garden() {
    }

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Garden::tick);
    }

    public static NbtList beds(Dreamer d) {
        return d.memory.getList("garden", NbtElement.COMPOUND_TYPE);
    }

    private static BlockPos at(Dreamer d, NbtCompound bed) {
        return DreamWorld.origin(d.home()).add(bed.getInt("dx"), bed.getInt("dy"), bed.getInt("dz"));
    }

    /** Whether the player is in their own dream, the one that is theirs night after night. */
    public static boolean inOwn(ServerPlayerEntity player, Dreamer d) {
        return SleepManager.isAsleep(player) && d.hostType.isEmpty() && d.guestOf == null && !d.away && d.nightmare.isEmpty() && player.getWorld() == DreamWorld.world(player.getServer())
            && d.plot >= 0;
    }

    /** A bed has been set down. It is kept if it stands in its owner's own dream, by the bed of it, and there are not too many; otherwise it comes straight back to hand. */
    public static boolean placed(ServerPlayerEntity player, ServerWorld world, BlockPos pos) {
        Dreamer d = DreamerState.of(player);
        String refuse = null;
        if (!DreamWorld.isDreamWorld(world)) {
            // in the waking world it is a block like any other, and nothing is remembered of it
            return false;
        }
        BlockPos o = inOwn(player, d) ? DreamWorld.origin(d.plot) : null;
        NbtList beds = beds(d);
        if (o == null) {
            refuse = "elsewhere";
        } else if (Math.abs(pos.getX() - o.getX()) > NEAR || Math.abs(pos.getZ() - o.getZ()) > NEAR || Math.abs(pos.getY() - o.getY()) > 8) {
            refuse = "far";
        } else if (beds.size() >= MOST) {
            refuse = "many";
        }
        if (refuse != null) {
            world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
            if (!player.isCreative()) {
                ItemStack back = new ItemStack(ModItems.GARDEN_BED);
                if (!player.getInventory().insertStack(back)) {
                    player.dropItem(back, false);
                }
            }
            player.sendMessage(Text.translatable("message.dreamrift.garden." + refuse, MOST).formatted(Formatting.GRAY), true);
            return false;
        }
        NbtCompound bed = new NbtCompound();
        bed.putInt("dx", pos.getX() - o.getX());
        bed.putInt("dy", pos.getY() - o.getY());
        bed.putInt("dz", pos.getZ() - o.getZ());
        bed.putString("plant", "");
        beds.add(bed);
        d.memory.put("garden", beds);
        SHOWN.add(player.getUuid());
        Sonnik.learn(player, "garden");
        return true;
    }

    /** A bed has been taken up by hand: it is remembered no longer. */
    public static void taken(ServerPlayerEntity player, ServerWorld world, BlockPos pos) {
        Dreamer d = DreamerState.of(player);
        if (!inOwn(player, d)) {
            return;
        }
        NbtList beds = beds(d);
        beds.removeIf(e -> at(d, (NbtCompound)e).equals(pos));
        d.memory.put("garden", beds);
    }

    private static String plantOn(ServerWorld world, BlockPos bed) {
        BlockState above = world.getBlockState(bed.up());
        return above.isOf(ModBlocks.SLEEP_GRASS) ? GRASS : above.isOf(ModBlocks.SLEEP_SAPLING) ? SAPLING : above.isOf(ModBlocks.SLEEP_LOG) ? TREE : "";
    }

    /** The dreamer wakes: what stands on each bed now is what will stand on it next night. A bed that is no longer there is forgotten. */
    public static void remember(MinecraftServer server, UUID uuid, Dreamer d) {
        if (!SHOWN.remove(uuid) || d.home() < 0) {
            return;
        }
        ServerWorld world = DreamWorld.world(server);
        NbtList beds = beds(d);
        for (int i = beds.size() - 1; i >= 0; i--) {
            NbtCompound bed = beds.getCompound(i);
            BlockPos pos = at(d, bed);
            if (!world.getBlockState(pos).isOf(ModBlocks.GARDEN_BED)) {
                beds.remove(i);
                continue;
            }
            bed.putString("plant", plantOn(world, pos));
            SHED.remove(pos.asLong());
        }
        d.memory.put("garden", beds);
    }

    /** The dream is built: the beds are set down where they stood, each with what grew on it. A bed whose place is taken lies by the bed of the dream, to be set down again. */
    public static int furnish(ServerWorld world, ServerPlayerEntity player, Dreamer d) {
        BlockPos o = DreamWorld.origin(d.plot);
        NbtList beds = beds(d);
        int stood = 0;
        for (int i = beds.size() - 1; i >= 0; i--) {
            NbtCompound bed = beds.getCompound(i);
            BlockPos pos = o.add(bed.getInt("dx"), bed.getInt("dy"), bed.getInt("dz"));
            boolean free = world.getBlockState(pos).isReplaceable() && world.getBlockState(pos.up()).isReplaceable()
                && !world.getBlockState(pos.down()).getCollisionShape(world, pos.down()).isEmpty();
            if (!free) {
                beds.remove(i);
                ItemEntity back = new ItemEntity(world, o.getX() + 0.5, o.getY() + 1.2, o.getZ() + 0.5, new ItemStack(ModItems.GARDEN_BED), 0.0, 0.0, 0.0);
                back.setPickupDelay(0);
                world.spawnEntity(back);
                continue;
            }
            world.setBlockState(pos, ModBlocks.GARDEN_BED.getDefaultState(), 2 | 16);
            String plant = bed.getString("plant");
            if (plant.equals(GRASS)) {
                world.setBlockState(pos.up(), ModBlocks.SLEEP_GRASS.getDefaultState(), 2 | 16);
            } else if (plant.equals(SAPLING) || plant.equals(TREE)) {
                world.setBlockState(pos.up(), ModBlocks.SLEEP_SAPLING.getDefaultState(), 2 | 16);
                if (plant.equals(TREE)) {
                    grow(world, pos.up());
                }
            }
            stood++;
        }
        d.memory.put("garden", beds);
        SHOWN.add(player.getUuid());
        return stood;
    }

    /** A sapling comes up into a tree, if there is room over it. */
    public static boolean grow(ServerWorld world, BlockPos sapling) {
        BlockState state = world.getBlockState(sapling);
        if (state.isOf(ModBlocks.SLEEP_SAPLING) && com.windykindy49.dreamrift.block.PlaneBlocks.Sapling.room(world, sapling)) {
            com.windykindy49.dreamrift.block.PlaneBlocks.growTree(world, sapling, 4 + world.random.nextInt(3), world.random.nextLong());
        }
        return world.getBlockState(sapling).isOf(ModBlocks.SLEEP_LOG);
    }

    private static void tick(MinecraftServer server) {
        if (server.getTicks() % 100 != 61) {
            return;
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            Dreamer d = DreamerState.of(player);
            if (inOwn(player, d) && SHOWN.contains(player.getUuid())) {
                grow(player, d, player.getRandom(), 8, 6);
            }
        }
    }

    /**
     * One breath of growth over the garden of a sleeping dreamer: each sapling has one chance in so many of coming up, each bed of
     * grass one in so many of seeding. Returns how many beds changed.
     */
    public static int grow(ServerPlayerEntity player, Dreamer d, Random random, int treeOdds, int grassOdds) {
        ServerWorld world = DreamWorld.world(player.getServer());
        NbtList beds = beds(d);
        int changed = 0;
        for (NbtElement e : beds) {
            BlockPos pos = at(d, (NbtCompound)e);
            if (!world.getBlockState(pos).isOf(ModBlocks.GARDEN_BED)) {
                continue;
            }
            String plant = plantOn(world, pos);
            if (plant.equals(SAPLING) && random.nextInt(treeOdds) == 0) {
                if (grow(world, pos.up())) {
                    changed++;
                    world.playSound(null, pos, ModSounds.GARDEN_GROW, SoundCategory.BLOCKS, 0.9F, 0.9F);
                    world.spawnParticles(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 2.5, pos.getZ() + 0.5, 30, 0.8, 1.5, 0.8, 0.02);
                    d.bump("garden_trees", 1);
                }
            } else if (plant.equals(GRASS) && random.nextInt(grassOdds) == 0) {
                // onto a bare bed beside it, if there is one; otherwise a tuft comes loose, a few times a sleep
                BlockPos bare = null;
                for (NbtElement other : beds) {
                    BlockPos q = at(d, (NbtCompound)other);
                    if (q.getManhattanDistance(pos) <= 2 && !q.equals(pos) && world.getBlockState(q).isOf(ModBlocks.GARDEN_BED) && world.getBlockState(q.up()).isAir()) {
                        bare = q;
                        break;
                    }
                }
                if (bare != null) {
                    world.setBlockState(bare.up(), ModBlocks.SLEEP_GRASS.getDefaultState(), 3);
                } else if (SHED.merge(pos.asLong(), 1, Integer::sum) <= TUFTS) {
                    ItemEntity tuft = new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 1.3, pos.getZ() + 0.5, new ItemStack(ModItems.SLEEP_GRASS), 0.0, 0.12, 0.0);
                    tuft.setPickupDelay(10);
                    world.spawnEntity(tuft);
                } else {
                    continue;
                }
                changed++;
                d.bump("garden_grass", 1);
                world.playSound(null, pos, ModSounds.GARDEN_GROW, SoundCategory.BLOCKS, 0.6F, 1.3F);
                world.spawnParticles(ModParticles.DREAM_DUST, pos.getX() + 0.5, pos.getY() + 1.4, pos.getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.01);
            }
        }
        return changed;
    }
}
