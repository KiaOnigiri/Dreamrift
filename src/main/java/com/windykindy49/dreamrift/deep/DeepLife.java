package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.entity.DiverEntity;
import com.windykindy49.dreamrift.deep.entity.FallenWhaleEntity;
import com.windykindy49.dreamrift.deep.entity.FerrywomanEntity;
import com.windykindy49.dreamrift.deep.entity.LampJellyEntity;
import com.windykindy49.dreamrift.deep.entity.LettersEntity;
import com.windykindy49.dreamrift.deep.entity.TailorFishEntity;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** Who lives in the deep: those who are always there (the ferrywoman, her bell, four divers, the whale) and those who come by. Only about those who are there to see them. */
public final class DeepLife {
    /** How many jellyfish and how many scissor-fish there are about one diver at most. */
    public static int JELLIES = 4, TAILORS = 4;

    private DeepLife() {
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(DeepLife::tick);
    }

    private static void tick(MinecraftServer server) {
        ServerWorld deep = Deep.world(server);
        if (deep == null || deep.getPlayers().isEmpty() || server.getTicks() % 20 != 0) {
            return;
        }
        List<Ocean> done = new ArrayList<>();
        for (ServerPlayerEntity player : new ArrayList<>(deep.getPlayers())) {
            Ocean ocean = Ocean.at(player.getX());
            if (ocean == null || !SleepManager.isAsleep(player) && !player.isCreative()) {
                continue;
            }
            if (!done.contains(ocean)) {
                done.add(ocean);
                settled(deep, ocean);
            }
            passing(deep, ocean, player);
            log(player);
        }
    }

    /** Which chapter of the log a layer opens, once one has seen it from outside the bell. */
    private static void log(ServerPlayerEntity player) {
        if (player.getServer().getTicks() % 100 == 0 && !(player.getVehicle() instanceof BellEntity)) {
            int layer = Deep.layer(player.getY());
            if (layer >= 0) {
                Diver.log(player, layer == 0 ? "deep_twilight" : layer == 1 ? "deep_street" : "deep_whales");
                DeepDeeds.give(player, "layer_" + Math.min(2, layer));
            }
        }
    }

    private static <T extends Entity> List<T> near(ServerWorld w, Class<T> kind, Vec3d at, double r) {
        return w.getEntitiesByClass(kind, new Box(at, at).expand(r), e -> !e.isRemoved());
    }

    private static boolean seen(ServerWorld deep, BlockPos at, int r) {
        return deep.isChunkLoaded(at.getX() >> 4, at.getZ() >> 4) && deep.getClosestPlayer(at.getX(), at.getY(), at.getZ(), r, false) != null;
    }

    private static <T extends Entity> T spawn(ServerWorld deep, EntityType<T> type, double x, double y, double z, float yaw) {
        T e = type.create(deep);
        e.refreshPositionAndAngles(x, y, z, yaw, 0.0F);
        deep.spawnEntity(e);
        return e;
    }

    /** Those who belong to the place. */
    public static void settled(ServerWorld deep, Ocean ocean) {
        BlockPos her = new BlockPos(ocean.x() + 33, Deep.SURFACE + 2, ocean.z() - 2);
        if (seen(deep, her, 80) && near(deep, FerrywomanEntity.class, Vec3d.ofCenter(her), 12.0).isEmpty()) {
            spawn(deep, DeepThings.FERRYWOMAN, her.getX() + 1.0, her.getY() + 0.5, her.getZ() + 0.55, 0.0F).home(her);
        }
        bell(deep, ocean);
        int[][] at = DeepBuild.divers();
        for (int i = 0; i < at.length; i++) {
            BlockPos p = new BlockPos(ocean.x() + at[i][0], DeepField.GROUND[1] + 1, ocean.z() + at[i][1]);
            int which = i;
            if (ocean.named[i] == null && seen(deep, p, 64) && deep.getEntitiesByClass(DiverEntity.class, new Box(p).expand(40.0), d -> d.which() == which).isEmpty()) {
                DiverEntity d = spawn(deep, DeepThings.DIVER, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, deep.getRandom().nextFloat() * 360.0F);
                d.stand(i, p);
            }
        }
        BlockPos whale = new BlockPos(ocean.x() + DeepBuild.WHALE_X, DeepField.GROUND[2], ocean.z() + DeepBuild.WHALE_Z);
        if (seen(deep, whale, 140) && near(deep, FallenWhaleEntity.class, Vec3d.ofCenter(whale), 40.0).isEmpty()) {
            int[] g = DeepField.nearGround(ocean.seed, 2, DeepBuild.WHALE_X, DeepBuild.WHALE_Z);
            spawn(deep, DeepThings.WHALE, whale.getX() + 0.5, g[2] + 0.6, whale.getZ() + 0.5, 24.0F);
        }
    }

    /** One bell to an ocean. If it was left where nobody is, the ferrywoman has another up from somewhere. */
    public static BellEntity bell(ServerWorld deep, Ocean ocean) {
        List<BellEntity> all = deep.getEntitiesByClass(BellEntity.class, new Box(ocean.x() - 260, -20, ocean.z() - 260, ocean.x() + 260, 520, ocean.z() + 260), b -> !b.isRemoved());
        if (!all.isEmpty()) {
            for (int i = 1; i < all.size(); i++) {
                if (!all.get(i).hasPassengers()) {
                    all.get(i).discard();
                }
            }
            return all.get(0);
        }
        BlockPos dock = new BlockPos(ocean.x(), Deep.SURFACE, ocean.z());
        if (!deep.isChunkLoaded(dock.getX() >> 4, dock.getZ() >> 4)) {
            return null;
        }
        BellEntity bell = DeepThings.BELL.create(deep);
        bell.refreshPositionAndAngles(ocean.x() + 0.5, BellEntity.DOCK, ocean.z() + 0.5, 90.0F, 0.0F);
        deep.spawnEntity(bell);
        return bell;
    }

    /** Those who come by. */
    private static void passing(ServerWorld deep, Ocean ocean, ServerPlayerEntity player) {
        int layer = Deep.layer(player.getY());
        if (layer < 0 || layer > 2 || deep.getRandom().nextInt(4) != 0) {
            return;
        }
        Vec3d at = player.getPos();
        if (layer < 2 && near(deep, LampJellyEntity.class, at, 52.0).size() < (layer == 0 ? JELLIES : JELLIES / 2)) {
            BlockPos p = about(deep, player, 14, 34, 9);
            if (p != null) {
                spawn(deep, DeepThings.LAMP_JELLY, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.0F);
            }
        }
        if (layer < 2 && near(deep, LettersEntity.class, at, 70.0).isEmpty() && deep.getRandom().nextInt(5) == 0) {
            BlockPos p = about(deep, player, 20, 34, 8);
            if (p != null) {
                spawn(deep, DeepThings.LETTERS, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.0F);
            }
        }
        if (layer >= 1 && near(deep, TailorFishEntity.class, at, 60.0).size() < (layer == 2 ? TAILORS : 1) && deep.getRandom().nextInt(layer == 2 ? 4 : 20) == 0) {
            BlockPos p = about(deep, player, 24, 40, 8);
            if (p != null) {
                for (int i = 0; i < (layer == 2 ? 2 : 1); i++) {
                    spawn(deep, DeepThings.TAILOR_FISH, p.getX() + 0.5 + i, p.getY() + i * 0.4, p.getZ() + 0.5, deep.getRandom().nextFloat() * 360.0F);
                }
            }
        }
    }

    private static BlockPos about(ServerWorld deep, ServerPlayerEntity player, int least, int most, int up) {
        for (int t = 0; t < 12; t++) {
            double a = deep.getRandom().nextDouble() * Math.PI * 2.0, r = least + deep.getRandom().nextDouble() * (most - least);
            BlockPos p = BlockPos.ofFloored(player.getX() + Math.cos(a) * r, player.getY() + deep.getRandom().nextInt(up * 2 + 1) - up / 2, player.getZ() + Math.sin(a) * r);
            if (p.getY() < Deep.SURFACE - 3 && Deep.layer(p.getY()) == Deep.layer(player.getY()) && deep.isChunkLoaded(p.getX() >> 4, p.getZ() >> 4) && deep.getBlockState(p).isOf(net.minecraft.block.Blocks.AIR)
                && deep.getBlockState(p.up()).isOf(net.minecraft.block.Blocks.AIR) && deep.getBlockState(p.down()).isOf(net.minecraft.block.Blocks.AIR)) {
                return p;
            }
        }
        return null;
    }
}
