package com.windykindy49.dreamrift.deep.vigil;

import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepBuild;
import com.windykindy49.dreamrift.deep.DeepField;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ocean;
import com.windykindy49.dreamrift.deep.Sleeper;
import com.windykindy49.dreamrift.deep.block.BottomBlocks;
import com.windykindy49.dreamrift.deep.entity.InsomniaEntity;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * The seven bells on his face, and the tune they play when they are rung in the right order: the one that is hummed all the way down and never to its end. Each has the sign of a layer on it, and the order is
 * that in which one came down. Rung backwards when he sleeps soundly, they call her who has gone.
 */
public final class Lullaby {
    /** How much faster than it was recorded the one sound is played for each of the seven: the first seven notes of the tune. */
    public static final float[] PITCH = {1.1225F, 1.3348F, 1.1225F, 1.0F, 0.8909F, 0.7492F, 0.8909F};
    /** Where the bells stand, told from the middle of the face: four along the brow, three on the cheekbone. */
    public static final int[][] SPOTS = {{-12, -36}, {-22, -39}, {-33, -38}, {-43, -32}, {-14, 9}, {-26, 13}, {-38, 9}};
    /** After so many ticks without a bell the tune is begun anew. */
    private static final int WAITS = 360;

    private static final class Tune {
        int on, back;
        long at;
    }

    private static final Map<Integer, Tune> TUNES = new HashMap<>();

    private Lullaby() {
    }

    static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> TUNES.clear());
    }

    /** Which sign the bell at each spot has: shuffled anew in every ocean. */
    public static int[] signs(long seed) {
        int[] s = {0, 1, 2, 3, 4, 5, 6};
        for (int i = 6; i > 0; i--) {
            int k = (int)(DeepField.chance(seed + 811, i, 3) * (i + 1)), was = s[i];
            s[i] = s[k];
            s[k] = was;
        }
        return s;
    }

    /** Where a bell is in one of the two places that have them. */
    public static BlockPos at(Ocean ocean, int frame, int i) {
        int u = SPOTS[i][0], v = SPOTS[i][1];
        return Frame.block(ocean, frame, u, v, (int)Math.round(Sleeper.at(u, v, 0.0).high()) + 1);
    }

    /** Both sets of them, for the generator. On the wall each stands on a little shelf of its own. */
    public static void plan(List<DeepBuild.Piece> all, Ocean ocean) {
        int[] signs = signs(ocean.seed);
        for (int frame = Frame.FACE; frame <= Frame.WALL; frame++) {
            for (int i = 0; i < SPOTS.length; i++) {
                BlockPos p = at(ocean, frame, i);
                int dx = p.getX() - ocean.x(), dz = p.getZ() - ocean.z(), sign = signs[i];
                boolean wall = frame == Frame.WALL;
                all.add(new DeepBuild.Piece("lullaby", Sleeper.LAYER, dx - (wall ? 1 : 0), dz, dx + (wall ? 1 : 0), dz, pen -> {
                    pen.set(dx, p.getY(), dz, DeepThings.LULLABY_BELL.getDefaultState().with(BottomBlocks.LullabyBell.SIGN, sign));
                    pen.set(dx, p.getY() - 1, dz, DeepThings.PIPING);
                    if (wall) {
                        pen.set(dx + 1, p.getY() - 1, dz, DeepThings.PIPING);
                    }
                }));
            }
        }
    }

    static void stops(Ocean ocean) {
        TUNES.remove(ocean.index);
    }

    /** How many bells of the tune have been rung rightly one after another. */
    public static int on(Ocean ocean) {
        Tune t = TUNES.get(ocean.index);
        return t == null ? 0 : t.on;
    }

    /** Somebody has rung one. */
    public static void rung(ServerWorld world, ServerPlayerEntity player, BlockPos pos, int sign) {
        Ocean ocean = Ocean.at(pos.getX());
        if (ocean == null || !Deep.is(world) || Deep.layer(pos.getY()) != Sleeper.LAYER) {
            return;
        }
        Tune tune = TUNES.computeIfAbsent(ocean.index, i -> new Tune());
        if (world.getTime() - tune.at > WAITS || world.getTime() < tune.at) {
            tune.on = tune.back = 0;
        }
        tune.at = world.getTime();
        Vigil v = Vigil.of(ocean);
        if (v == null && !ocean.calm) {
            Vec3d on = Frame.middle(ocean, Frame.FACE);
            List<InsomniaEntity> she = world.getEntitiesByClass(InsomniaEntity.class, new Box(on, on).expand(60.0), e -> !e.isRemoved());
            if (!she.isEmpty()) {
                v = Vigil.begin(world, ocean, she.get(0), false);
            }
        }
        boolean right = sign == tune.on;
        tune.on = right ? tune.on + 1 : sign == 0 ? 1 : 0;
        boolean whole = tune.on == PITCH.length;
        // the other way about
        tune.back = sign == PITCH.length - 1 - tune.back ? tune.back + 1 : sign == PITCH.length - 1 ? 1 : 0;
        boolean called = tune.back == PITCH.length;
        if (v != null) {
            world.playSound(null, pos, right || sign == 0 ? DeepSounds.LULLABY_RIGHT : DeepSounds.LULLABY_WRONG, SoundCategory.RECORDS, 0.8F, right ? 0.9F + 0.06F * sign : 1.0F);
            world.spawnParticles(right || sign == 0 ? DeepThings.SONG : DeepThings.MOTH, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, right ? 5 : 3, 0.3, 0.3, 0.3, 0.02);
            v.rung(world, right || sign == 0, whole);
        } else if (whole) {
            world.playSound(null, pos, DeepSounds.LULLABY_WHOLE, SoundCategory.RECORDS, 1.6F, 1.0F);
            Diver.log(player, "deep_sleeper");
        } else if (called && ocean.calm) {
            Vigil.begin(world, ocean, null, true);
        }
        if (whole) {
            tune.on = 0;
        }
        if (called) {
            tune.back = 0;
        }
    }
}
