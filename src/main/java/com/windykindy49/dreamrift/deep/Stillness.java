package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.deep.DeepBuild.Pen;
import com.windykindy49.dreamrift.deep.DeepBuild.Piece;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks.Phone;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.RailShape;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsage;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Properties;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/**
 * The Silence: a black floor as level as a table, no sound, and light that gives out after five steps. In the middle of nothing stand single things, as if a house had been taken away from about them: a
 * door, a bed, a row of chairs, a lamp in a street, a swing that hangs from the dark, the platform of a station. A telephone rings there for whoever comes.
 */
public final class Stillness {
    public static final int LAYER = 4, FLOOR = DeepField.GROUND[LAYER] + 1;
    /** Told from the chain. The swing is only on the screen of whoever looks (client/Sparks): nobody can touch it. */
    public static final int DOOR_X = -34, DOOR_Z = 22, BED_X = 18, BED_Z = -46, CHAIRS_X = 50, CHAIRS_Z = 26, LAMP_X = -62, LAMP_Z = -28, SWING_X = -14, SWING_Z = 72, TRACK_X = 74, TRACK_Z = -56, PHONE_X = 30, PHONE_Z = 60,
        BOWL_X = -46, BOWL_Z = -62;
    /** How many real things lie there in the dark, each with a spark over it. */
    public static final int THINGS = 6;

    private Stillness() {
    }

    /** Where one of the real things lies, told from the chain. */
    public static int[] thing(long seed, int i) {
        double a = (i + DeepField.chance(seed + 401, i, 1) * 0.6) * Math.PI * 2.0 / THINGS + 0.35, far = 46.0 + DeepField.chance(seed + 401, i, 2) * 62.0;
        return new int[]{(int)(Math.cos(a) * far), (int)(Math.sin(a) * far)};
    }

    /** Whether the ground is bare here for a good way about: nothing stands there, and nothing real lies there. */
    static boolean free(Ocean ocean, int x, int z) {
        for (int[] at : new int[][]{{0, 0}, {DOOR_X, DOOR_Z}, {BED_X, BED_Z}, {CHAIRS_X, CHAIRS_Z}, {LAMP_X, LAMP_Z}, {SWING_X, SWING_Z}, {PHONE_X, PHONE_Z}, {BOWL_X, BOWL_Z}}) {
            if (Math.hypot(at[0] - x, at[1] - z) < 16.0) {
                return false;
            }
        }
        for (int i = 0; i < THINGS; i++) {
            int[] at = thing(ocean.seed, i);
            if (Math.hypot(at[0] - x, at[1] - z) < 14.0) {
                return false;
            }
        }
        return (Math.abs(x - TRACK_X) > 40 || Math.abs(z - TRACK_Z) > 12) && Math.hypot(x, z) < Deep.PLOT / 2.0 - 40.0;
    }

    static void plan(List<Piece> all, Ocean ocean) {
        all.add(new Piece("door", LAYER, DOOR_X - 1, DOOR_Z - 1, DOOR_X + 1, DOOR_Z + 1, Stillness::door));
        all.add(new Piece("bed", LAYER, BED_X - 2, BED_Z - 2, BED_X + 2, BED_Z + 2, Stillness::bed));
        all.add(new Piece("chairs", LAYER, CHAIRS_X - 9, CHAIRS_Z - 2, CHAIRS_X + 9, CHAIRS_Z + 3, Stillness::chairs));
        all.add(new Piece("street_lamp", LAYER, LAMP_X - 1, LAMP_Z - 1, LAMP_X + 1, LAMP_Z + 1, p -> DeepBuild.lamppost(p, LAMP_X, FLOOR - 1, LAMP_Z)));
        all.add(new Piece("platform", LAYER, TRACK_X - 30, TRACK_Z - 4, TRACK_X + 30, TRACK_Z + 3, Stillness::platform));
        all.add(new Piece("phone", LAYER, PHONE_X, PHONE_Z, PHONE_X, PHONE_Z, p -> p.set(PHONE_X, FLOOR, PHONE_Z, DeepThings.PHONE.getDefaultState().with(Phone.FACING, Direction.NORTH))));
    }

    /** A door, and nothing to either side of it. It stands ajar. */
    private static void door(Pen p) {
        BlockState s = Blocks.DARK_OAK_DOOR.getDefaultState().with(DoorBlock.FACING, Direction.NORTH).with(DoorBlock.OPEN, true);
        p.set(DOOR_X, FLOOR, DOOR_Z, s.with(DoorBlock.HALF, net.minecraft.block.enums.DoubleBlockHalf.LOWER));
        p.set(DOOR_X, FLOOR + 1, DOOR_Z, s.with(DoorBlock.HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER));
        p.set(DOOR_X, FLOOR, DOOR_Z - 1, Blocks.BROWN_CARPET);
    }

    private static void bed(Pen p) {
        DeepBuild.bed(p, BED_X, FLOOR, BED_Z, Direction.NORTH, Blocks.WHITE_BED);
        p.set(BED_X + 1, FLOOR, BED_Z - 1, Blocks.BARREL.getDefaultState().with(Properties.FACING, Direction.UP));
        p.set(BED_X + 1, FLOOR + 1, BED_Z - 1, Blocks.CANDLE.getDefaultState().with(Properties.CANDLES, 1).with(Properties.LIT, false));
        p.set(BED_X - 1, FLOOR, BED_Z, Blocks.LIGHT_GRAY_CARPET);
    }

    /** Seven chairs in a row, as before a stage. The fourth of them is turned the other way. */
    private static void chairs(Pen p) {
        for (int i = -3; i <= 3; i++) {
            p.set(CHAIRS_X + i * 2, FLOOR, CHAIRS_Z, DeepBuild.stair(Blocks.DARK_OAK_STAIRS, i == 0 ? Direction.NORTH : Direction.SOUTH, false));
        }
    }

    /** The platform of a station: a bench, a clock, a lamp at one end; rails that come out of the dark on one side and go into it on the other. Somebody does go by here, only it is no train. */
    private static void platform(Pen p) {
        BlockState brick = DeepThings.SHELLSTONE_BRICKS.getDefaultState();
        for (int x = -13; x <= 13; x++) {
            for (int z = -1; z <= 3; z++) {
                p.set(TRACK_X + x, FLOOR, TRACK_Z + z, z == -1 ? DeepThings.PEARL_TILE.getDefaultState() : brick);
            }
        }
        for (int x = -30; x <= 30; x++) {
            // the rails are whole in front of the platform and thin out away from it
            if (Math.abs(x) < 17 || DeepField.chance(411L, x, 1) > (Math.abs(x) - 15) / 16.0) {
                p.set(TRACK_X + x, FLOOR, TRACK_Z - 3, Blocks.RAIL.getDefaultState().with(Properties.RAIL_SHAPE, RailShape.EAST_WEST));
            }
        }
        for (int x = -2; x <= 2; x++) {
            p.set(TRACK_X + x, FLOOR + 1, TRACK_Z + 2, DeepBuild.stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, false));
        }
        p.set(TRACK_X + 4, FLOOR + 1, TRACK_Z + 2, DeepThings.TALL_CLOCK.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH));
        p.set(TRACK_X - 4, FLOOR + 1, TRACK_Z + 2, net.minecraft.block.Blocks.BROWN_WOOL);
        p.set(TRACK_X - 4, FLOOR + 2, TRACK_Z + 2, net.minecraft.block.Blocks.SPRUCE_TRAPDOOR);
        DeepBuild.lamppost(p, TRACK_X + 11, FLOOR, TRACK_Z + 2);
        DeepBuild.lamppost(p, TRACK_X - 11, FLOOR, TRACK_Z + 2);
        for (int x : new int[]{-14, 14}) {
            for (int z = 0; z <= 2; z++) {
                p.set(TRACK_X + x, FLOOR, TRACK_Z + z, DeepBuild.stair(DeepThings.SHELLSTONE_STAIRS, x < 0 ? Direction.EAST : Direction.WEST, false));
            }
        }
    }

    // ---- the telephone
    /** Who has the receiver at their ear: where the telephone stands, and till when. */
    private static final Map<UUID, Call> CALLS = new HashMap<>();

    private record Call(BlockPos at, long until) {
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Stillness::tick);
        // the water of the Silence can be taken up in a bottle, and the silence with it
        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack held = player.getStackInHand(hand);
            if (!held.isOf(Items.GLASS_BOTTLE) || !fills(player)) {
                return TypedActionResult.pass(held);
            }
            if (world.isClient()) {
                return TypedActionResult.success(held);
            }
            world.playSound(null, player.getBlockPos(), DeepSounds.SILENCE_FILL, SoundCategory.PLAYERS, 0.8F, 1.0F);
            ItemStack left = ItemUsage.exchangeStack(held, player, new ItemStack(DeepThings.SILENCE_BOTTLE));
            player.setStackInHand(hand, left);
            if (player instanceof ServerPlayerEntity sp) {
                DeepDeeds.give(sp, "silence_bottle");
            }
            return TypedActionResult.success(left);
        });
    }

    /** Whether one is where a bottle fills with silence: out in the water of this layer. */
    public static boolean fills(PlayerEntity player) {
        return Deep.is(player.getWorld()) && !player.hasVehicle() && Deep.layer(player.getEyeY()) == LAYER && Deep.wet(player.getWorld(), BlockPos.ofFloored(player.getEyePos()));
    }

    // ---- the things that somebody has lost there
    private static ItemStack[] losses(long seed) {
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        net.minecraft.item.EnchantedBookItem.addEnchantment(book, new net.minecraft.enchantment.EnchantmentLevelEntry(DeepField.chance(seed + 409, 1, 1) < 0.5 ? net.minecraft.enchantment.Enchantments.MENDING : net.minecraft.enchantment.Enchantments.SOUL_SPEED, 1));
        return new ItemStack[]{new ItemStack(DeepThings.PEARL, 4), new ItemStack(DeepThings.SHACKLE, 2), book, new ItemStack(Items.GOLDEN_APPLE, 2), new ItemStack(Items.MUSIC_DISC_5), new ItemStack(DeepThings.HARPOON_ITEM), new ItemStack(Items.RECOVERY_COMPASS),
            new ItemStack(DeepThings.TOY, 2), new ItemStack(Items.NAME_TAG, 2), new ItemStack(Items.SPYGLASS)};
    }

    /** Which thing it is that lies at the place of this number. */
    public static ItemStack loss(long seed, int i) {
        ItemStack[] all = losses(seed);
        int from = (int)(DeepField.chance(seed + 407, 3, 5) * all.length), step = new int[]{1, 3, 7, 9}[(int)(DeepField.chance(seed + 407, 5, 3) * 4.0)];
        return all[Math.floorMod(from + i * step, all.length)];
    }

    public static boolean listens(ServerPlayerEntity player) {
        return CALLS.containsKey(player.getUuid());
    }

    /** The receiver is lifted: somebody breathes on the other end, slowly, and after a while hums a tune. */
    public static void lifted(ServerPlayerEntity player, BlockPos at) {
        CALLS.put(player.getUuid(), new Call(at.toImmutable(), player.getServer().getTicks() + Phone.LISTENS));
        player.getWorld().playSound(null, at, DeepSounds.PHONE_VOICE, SoundCategory.RECORDS, 1.0F, 1.0F);
    }

    private static void tick(MinecraftServer server) {
        if (CALLS.isEmpty()) {
            return;
        }
        CALLS.entrySet().removeIf(e -> {
            ServerPlayerEntity player = server.getPlayerManager().getPlayer(e.getKey());
            Call call = e.getValue();
            if (player == null || player.squaredDistanceTo(Vec3d.ofCenter(call.at)) > 36.0) {
                return true;
            }
            if (server.getTicks() < call.until) {
                return false;
            }
            if (Deep.is(player.getWorld())) {
                Diver.log(player, "deep_silence");
                Diver.of(player).done(player, LAYER);
            }
            return true;
        });
    }
}
