package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * The riddles of the oddities. On some islands four doors without walls stand about a moon dial, each with a moon over it: new,
 * crescent, half, full. Whoever walks through them as the moon grows is given what the island hides. A wrong door, and the moon
 * is new again. Each island pays each dreamer once.
 */
public final class Riddles {
    public static final int DOORS = 4, REACH = 3;
    public static final Identifier LOOT = Dreamrift.id("gameplay/riddle_cache");
    public static final TagKey<EntityType<?>> RARE = TagKey.of(RegistryKeys.ENTITY_TYPE, Dreamrift.id("rare_dreams"));
    /** Where the doors stand about the middle, in the order they are set out in; which moon hangs over which is the island's own secret. */
    public static final int[][] AT = {{0, -REACH}, {REACH, 0}, {0, REACH}, {-REACH, 0}};
    /** For each walker: the island they are on with the riddle, and how many doors they have passed rightly. */
    private static final Map<UUID, long[]> PROGRESS = new HashMap<>();
    /** For each walker: the door they stand in, and when they were last seen in it. */
    private static final Map<UUID, long[]> STANDING = new HashMap<>();

    private Riddles() {
    }

    /** Whether the island has its riddle: there must be ground for the dial and for every door. */
    public static boolean stands(PlaneField.Island island) {
        // an island that lies against another has no riddle: what stands on the other could stand in a door
        if (island.kind() != PlaneField.RIDDLE || !PlanePlaces.stands(island) || !PlaneField.alone(island, 1)) {
            return false;
        }
        for (int[] at : AT) {
            int x = island.x() + at[0], z = island.z() + at[1];
            if (!island.covers(x, z) || PlaneField.stream(x, z)) {
                return false;
            }
        }
        return true;
    }

    /** Which moon hangs over the door that stands at this place of {@link #AT}: 0 new, 1 crescent, 2 half, 3 full. */
    public static int phaseAt(PlaneField.Island island, int place) {
        int[] order = {0, 1, 2, 3};
        long h = PlaneField.hash(island.seed() + 77, island.x(), island.z()) >>> 4;
        for (int i = DOORS - 1; i > 0; i--) {
            int j = (int)Math.floorMod(h, (long)(i + 1));
            h /= i + 1;
            int swap = order[i];
            order[i] = order[j];
            order[j] = swap;
        }
        return order[place];
    }

    /** Whether one of the four doors of this island's riddle stands on this column. */
    public static boolean doorAt(PlaneField.Island island, int x, int z) {
        for (int[] at : AT) {
            if (island.x() + at[0] == x && island.z() + at[1] == z) {
                return true;
            }
        }
        return false;
    }

    /** The door that stands at a place of {@link #AT}, its lower half: under which moon, and which way it is set. */
    public static net.minecraft.block.BlockState door(PlaneField.Island island, int place) {
        return com.windykindy49.dreamrift.registry.ModBlocks.RIDDLE_DOOR.getDefaultState().with(com.windykindy49.dreamrift.block.RiddleBlocks.PHASE, phaseAt(island, place))
            .with(com.windykindy49.dreamrift.block.RiddleBlocks.AXIS, AT[place][0] == 0 ? net.minecraft.util.math.Direction.Axis.X : net.minecraft.util.math.Direction.Axis.Z);
    }

    /**
     * A riddle mends itself: a door of it that is gone stands again. A riddle wants all four of its doors, and an island laid before
     * the hidden ways learnt to leave them alone may have lost one. Gives back how many doors it set up again.
     */
    public static int mend(ServerWorld plane, PlaneField.Island island) {
        if (island == null || !stands(island)) {
            return 0;
        }
        int mended = 0, top = PlaneField.level(island) + 1;
        for (int place = 0; place < DOORS; place++) {
            BlockPos at = new BlockPos(island.x() + AT[place][0], top, island.z() + AT[place][1]);
            net.minecraft.block.BlockState door = door(island, place);
            if (!plane.getBlockState(at).isOf(door.getBlock()) || !plane.getBlockState(at.up()).isOf(door.getBlock())) {
                plane.setBlockState(at, door, 3);
                plane.setBlockState(at.up(), door.with(com.windykindy49.dreamrift.block.RiddleBlocks.HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER), 3);
                mended++;
            }
        }
        return mended;
    }

    public static PlaneField.Island islandOf(BlockPos pos) {
        for (PlaneField.Island island : PlaneField.islands(pos.getX() - 1, pos.getZ() - 1, pos.getX() + 1, pos.getZ() + 1)) {
            if (island.kind() == PlaneField.RIDDLE && Math.abs(pos.getX() - island.x()) <= REACH && Math.abs(pos.getZ() - island.z()) <= REACH) {
                return island;
            }
        }
        return null;
    }

    public static int progress(ServerPlayerEntity player) {
        long[] p = PROGRESS.get(player.getUuid());
        return p == null ? 0 : (int)p[1];
    }

    /** A walker is in a door. Standing in it is not passing it again. */
    public static void in(ServerPlayerEntity player, BlockPos door, int phase) {
        long now = player.getWorld().getTime();
        long[] standing = STANDING.get(player.getUuid());
        boolean still = standing != null && standing[0] == door.asLong() && now - standing[1] < 15L;
        STANDING.put(player.getUuid(), new long[]{door.asLong(), now});
        if (!still) {
            pass(player, door, phase);
        }
    }

    /** A walker has gone through a door with this moon over it. Returns how many doors they have now passed rightly; 0 after a wrong one, {@link #DOORS} when it is solved. */
    public static int pass(ServerPlayerEntity player, BlockPos door, int phase) {
        PlaneField.Island island = islandOf(door);
        if (island == null || !SleepManager.isDreaming(player) || !(player.getWorld() instanceof ServerWorld plane)) {
            return 0;
        }
        mend(plane, island);
        long key = BlockPos.asLong(island.x(), 0, island.z());
        long[] p = PROGRESS.get(player.getUuid());
        int passed = p != null && p[0] == key ? (int)p[1] : 0;
        if (phase == passed) {
            passed++;
        } else if (phase == 0) {
            // the new moon: it begins again from here
            passed = 1;
        } else {
            passed = 0;
        }
        PROGRESS.put(player.getUuid(), new long[]{key, passed});
        Vec3d at = Vec3d.ofCenter(door);
        if (passed == 0) {
            plane.playSound(null, door, ModSounds.RIDDLE_WRONG, SoundCategory.BLOCKS, 0.9F, 1.0F);
            plane.spawnParticles(net.minecraft.particle.ParticleTypes.SMOKE, at.x, at.y + 0.5, at.z, 12, 0.3, 0.6, 0.3, 0.01);
            player.sendMessage(Text.translatable("message.dreamrift.riddle.wrong").formatted(Formatting.GRAY), true);
            return 0;
        }
        plane.playSound(null, door, ModSounds.RIDDLE_STEP, SoundCategory.BLOCKS, 0.9F, 0.75F + 0.17F * passed);
        plane.spawnParticles(ModParticles.DREAM_DUST, at.x, at.y + 0.5, at.z, 10 + passed * 6, 0.3, 0.7, 0.3, 0.02);
        if (passed < DOORS) {
            player.sendMessage(Text.translatable("message.dreamrift.riddle.step", passed, DOORS).formatted(Formatting.LIGHT_PURPLE), true);
            return passed;
        }
        PROGRESS.remove(player.getUuid());
        solved(plane, player, island);
        return DOORS;
    }

    private static void solved(ServerWorld plane, ServerPlayerEntity player, PlaneField.Island island) {
        Dreamer d = DreamerState.of(player);
        BlockPos dial = new BlockPos(island.x(), PlaneField.level(island) + 1, island.z());
        plane.playSound(null, dial, ModSounds.RIDDLE_SOLVED, SoundCategory.BLOCKS, 1.0F, 1.0F);
        plane.spawnParticles(ModParticles.DREAM_DUST, dial.getX() + 0.5, dial.getY() + 1.4, dial.getZ() + 0.5, 60, 0.4, 0.8, 0.4, 0.06);
        Sonnik.learn(player, "riddles");
        if (!d.known.add("riddle." + island.x() + "_" + island.z())) {
            player.sendMessage(Text.translatable("message.dreamrift.riddle.again").formatted(Formatting.GRAY), true);
            return;
        }
        d.bump("riddles_solved", 1);
        List<ItemStack> gifts = new ArrayList<>();
        LootTable table = plane.getServer().getLootManager().getLootTable(LOOT);
        gifts.addAll(table.generateLoot(new LootContextParameterSet.Builder(plane).add(LootContextParameters.ORIGIN, Vec3d.ofCenter(dial)).add(LootContextParameters.THIS_ENTITY, player)
            .luck(player.getLuck()).build(LootContextTypes.GIFT)));
        // now and then, a scrap of a rare dream
        if (player.getRandom().nextInt(20) < 7) {
            List<EntityType<?>> rare = new ArrayList<>();
            for (RegistryEntry<EntityType<?>> e : Registries.ENTITY_TYPE.iterateEntries(RARE)) {
                rare.add(e.value());
            }
            if (!rare.isEmpty()) {
                gifts.add(DreamFragmentItem.of(rare.get(player.getRandom().nextInt(rare.size()))));
            }
        }
        for (ItemStack stack : gifts) {
            ItemEntity item = new ItemEntity(plane, dial.getX() + 0.5, dial.getY() + 1.2, dial.getZ() + 0.5, stack, 0.0, 0.15, 0.0);
            item.setPickupDelay(10);
            plane.spawnEntity(item);
        }
        player.sendMessage(Text.translatable("message.dreamrift.riddle.solved").formatted(Formatting.GOLD), true);
    }

    /** The dial is touched: it says what it is, and how far this walker has come. */
    public static void dial(ServerPlayerEntity player, BlockPos dial) {
        PlaneField.Island island = islandOf(dial);
        if (player.getWorld() instanceof ServerWorld plane) {
            mend(plane, island);
        }
        Dreamer d = DreamerState.of(player);
        if (island != null && d.known.contains("riddle." + island.x() + "_" + island.z())) {
            player.sendMessage(Text.translatable("message.dreamrift.riddle.again").formatted(Formatting.GRAY), true);
        } else {
            player.sendMessage(Text.translatable("message.dreamrift.riddle.dial", progress(player), DOORS).formatted(Formatting.LIGHT_PURPLE), true);
        }
        Sonnik.learn(player, "riddles");
    }

    public static void forget(UUID player) {
        PROGRESS.remove(player);
        STANDING.remove(player);
    }

    /** What the item for a fragment of a rare dream may be of: for checks. */
    public static boolean rare(EntityType<?> type) {
        return type.isIn(RARE);
    }

    static ItemStack dreams(int n) {
        return new ItemStack(ModItems.DREAM, n);
    }
}
