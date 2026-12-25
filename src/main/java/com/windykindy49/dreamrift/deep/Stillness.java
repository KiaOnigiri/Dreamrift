package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.deep.DeepBuild.Pen;
import com.windykindy49.dreamrift.deep.DeepBuild.Piece;
import com.windykindy49.dreamrift.deep.block.AnchorBlocks.Phone;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.RailShape;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.state.property.Properties;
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
