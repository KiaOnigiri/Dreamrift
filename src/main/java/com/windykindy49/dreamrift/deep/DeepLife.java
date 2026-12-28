package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.entity.AnchormanEntity;
import com.windykindy49.dreamrift.deep.entity.AnglerEntity;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.entity.DiverEntity;
import com.windykindy49.dreamrift.deep.entity.FallenWhaleEntity;
import com.windykindy49.dreamrift.deep.entity.FerrywomanEntity;
import com.windykindy49.dreamrift.deep.entity.GoldfishEntity;
import com.windykindy49.dreamrift.deep.entity.LampJellyEntity;
import com.windykindy49.dreamrift.deep.entity.LettersEntity;
import com.windykindy49.dreamrift.deep.entity.LooseDreamEntity;
import com.windykindy49.dreamrift.deep.entity.PassingEntity;
import com.windykindy49.dreamrift.deep.entity.SparkEntity;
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
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;

/** Who lives in the deep: those who are always there (the ferrywoman, her bell, four divers, the whale) and those who come by. Only about those who are there to see them. */
public final class DeepLife {
    /** How many jellyfish and how many scissor-fish there are about one diver at most. */
    public static int JELLIES = 4, TAILORS = 4;
    /** How many crabs walk about one diver in the Forest of Anchors at most, and how long none comes after one has been beaten, in ticks. */
    public static int CRABS = 2, CRABS_REST = 6000;

    /** How many Anglers lie in wait about one diver in the Silence at most; and after how many ticks the one who goes by comes by, at least and at most. */
    public static int ANGLERS = 2, PASSES_LEAST = 3600, PASSES_MOST = 7200;
    /** For each diver in the Silence, how long it is yet till that one comes. */
    private static final java.util.Map<java.util.UUID, Integer> COMES = new java.util.HashMap<>();

    private DeepLife() {
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(DeepLife::tick);
    }

    /** The chapters of the log about the layers, from the uppermost down. */
    public static final String[] LOG = {"deep_twilight", "deep_street", "deep_whales", "deep_anchors", "deep_silence", "deep_white", "deep_sleeper"};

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
                int known = Math.min(Deep.LAYERS - 1, layer);
                Diver.log(player, LOG[known]);
                DeepDeeds.give(player, "layer_" + known);
            }
        }
    }

    private static <T extends Entity> List<T> near(ServerWorld w, Class<T> kind, Vec3d at, double r) {
        return w.getEntitiesByClass(kind, new Box(at, at).expand(r), e -> !e.isRemoved());
    }

    private static boolean seen(ServerWorld deep, BlockPos at, int r) {
        return there(deep, at) && deep.getClosestPlayer(at.getX(), at.getY(), at.getZ(), r, false) != null;
    }

    /** Whether the place is awake, and those who were left there with it: they are read a moment after the ground is, and must not be taken for gone till then. */
    static boolean there(ServerWorld deep, BlockPos at) {
        return Ground.lies(deep, at.getX() >> 4, at.getZ() >> 4) && deep.isChunkLoaded(ChunkPos.toLong(at));
    }

    /** One of these and no more. False if there is none. */
    private static <T extends Entity> boolean one(List<T> all) {
        for (int i = 1; i < all.size(); i++) {
            all.get(i).discard();
        }
        return !all.isEmpty();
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
        if (seen(deep, her, 80) && !one(near(deep, FerrywomanEntity.class, Vec3d.ofCenter(her), 12.0))) {
            spawn(deep, DeepThings.FERRYWOMAN, her.getX() + 1.0, her.getY() + 0.5, her.getZ() + 0.55, 0.0F).home(her);
        }
        bell(deep, ocean);
        int[][] at = DeepBuild.divers();
        for (int i = 0; i < at.length; i++) {
            BlockPos p = new BlockPos(ocean.x() + at[i][0], DeepField.GROUND[1] + 1, ocean.z() + at[i][1]);
            int which = i;
            if (ocean.named[i] != null) {
                friend(deep, ocean, i);
            } else if (seen(deep, p, 64) && !one(deep.getEntitiesByClass(DiverEntity.class, new Box(p).expand(40.0), d -> d.which() == which && !d.isRemoved()))) {
                DiverEntity d = spawn(deep, DeepThings.DIVER, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, deep.getRandom().nextFloat() * 360.0F);
                d.stand(i, p);
            }
        }
        BlockPos whale = new BlockPos(ocean.x() + DeepBuild.WHALE_X, DeepField.GROUND[2], ocean.z() + DeepBuild.WHALE_Z);
        if (seen(deep, whale, 140) && !one(near(deep, FallenWhaleEntity.class, Vec3d.ofCenter(whale), 40.0))) {
            int[] g = DeepField.nearGround(ocean.seed, 2, DeepBuild.WHALE_X, DeepBuild.WHALE_Z);
            spawn(deep, DeepThings.WHALE, whale.getX() + 0.5, g[2] + 0.6, whale.getZ() + 0.5, 24.0F);
        }
    }

    /** One who has a name goes with whoever gave it. Left behind where nobody is, he is there again as soon as they swim; and there is only one of each. */
    private static void friend(ServerWorld deep, Ocean ocean, int which) {
        ServerPlayerEntity p = deep.getServer().getPlayerManager().getPlayer(ocean.named[which].getUuid("owner"));
        if (p == null || p.getWorld() != deep || Ocean.at(p.getX()) != ocean || p.hasVehicle() || p.isSpectator() || p.getY() > Deep.SURFACE - 3) {
            return;
        }
        DiverEntity nearest = null;
        for (DiverEntity d : deep.getEntitiesByType(DeepThings.DIVER, d -> d.which() == which && !d.isRemoved() && Ocean.at(d.getX()) == ocean)) {
            if (nearest != null) {
                boolean closer = d.squaredDistanceTo(p) < nearest.squaredDistanceTo(p);
                (closer ? nearest : d).discard();
                nearest = closer ? d : nearest;
            } else {
                nearest = d;
            }
        }
        BlockPos at = nearest != null ? null : about(deep, p, 5, 12, 4);
        if (at != null) {
            spawn(deep, DeepThings.DIVER, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, p.getYaw()).remember(which, ocean.named[which]);
        }
    }

    /** One bell to an ocean. If it was left where nobody is, the ferrywoman has another up from somewhere. */
    public static BellEntity bell(ServerWorld deep, Ocean ocean) {
        List<BellEntity> all = deep.getEntitiesByClass(BellEntity.class, new Box(ocean.x() - 260, Deep.LOW, ocean.z() - 260, ocean.x() + 260, Deep.TOP + 12, ocean.z() + 260), b -> !b.isRemoved());
        if (!all.isEmpty()) {
            BellEntity best = all.get(0);
            for (BellEntity b : all) {
                best = b.hasPassengers() && !best.hasPassengers() ? b : best;
            }
            for (BellEntity b : all) {
                if (b != best && !b.hasPassengers()) {
                    b.discard();
                }
            }
            return best;
        }
        BlockPos dock = new BlockPos(ocean.x(), Deep.SURFACE, ocean.z());
        if (!there(deep, dock)) {
            return null;
        }
        BellEntity bell = DeepThings.BELL.create(deep);
        bell.refreshPositionAndAngles(ocean.x() + 0.5, BellEntity.DOCK, ocean.z() + 0.5, 90.0F, 0.0F);
        deep.spawnEntity(bell);
        return bell;
    }

    /** In the Forest: a crab or two on the ground, and as long as it is loose, the ferrywoman's dream over the tops of the chains. */
    private static void anchors(ServerWorld deep, Ocean ocean, ServerPlayerEntity player) {
        Vec3d at = player.getPos();
        List<LooseDreamEntity> loose = near(deep, LooseDreamEntity.class, at, 220.0);
        if (ocean.moored == null && !one(loose)) {
            double a = deep.getRandom().nextDouble() * Math.PI * 2.0, r = 58.0;
            BlockPos p = BlockPos.ofFloored(ocean.x() + Math.cos(a) * r, Anchorage.Y + LooseDreamEntity.FLOATS, ocean.z() + Math.sin(a) * r);
            if (there(deep, p)) {
                spawn(deep, DeepThings.LOOSE_DREAM, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0.0F);
            }
        }
        if (deep.getTime() >= ocean.crabsRest && near(deep, AnchormanEntity.class, at, 90.0).size() < CRABS && deep.getRandom().nextInt(6) == 0) {
            double a = deep.getRandom().nextDouble() * Math.PI * 2.0, r = 26.0 + deep.getRandom().nextDouble() * 24.0;
            int[] g = DeepField.nearGround(ocean.seed, Anchorage.LAYER, (int)(at.x + Math.cos(a) * r) - ocean.x(), (int)(at.z + Math.sin(a) * r) - ocean.z());
            BlockPos p = new BlockPos(ocean.x() + g[0], g[2] + 1, ocean.z() + g[1]);
            if (there(deep, p) && !Anchorage.taken(g[0], g[1], 3) && p.getSquaredDistance(at) > 20.0 * 20.0 && deep.getBlockState(p).isOf(net.minecraft.block.Blocks.AIR) && deep.isSpaceEmpty(DeepThings.ANCHORMAN.getDimensions().getBoxAt(p.getX() + 0.5, p.getY(), p.getZ() + 0.5))) {
                spawn(deep, DeepThings.ANCHORMAN, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, deep.getRandom().nextFloat() * 360.0F);
            }
        }
    }

    /** In the Silence: the goldfish in its bowl, the things somebody has lost, those who hold out things that nobody has, and the one who goes by. */
    private static void silence(ServerWorld deep, Ocean ocean, ServerPlayerEntity player) {
        BlockPos bowl = new BlockPos(ocean.x() + Stillness.BOWL_X, Stillness.FLOOR, ocean.z() + Stillness.BOWL_Z);
        if (seen(deep, bowl, 120) && !one(near(deep, GoldfishEntity.class, Vec3d.ofCenter(bowl), 5.0))) {
            spawn(deep, DeepThings.GOLDFISH, bowl.getX() + 0.5, bowl.getY(), bowl.getZ() + 0.5, 0.0F);
        }
        for (int i = 0; i < Stillness.THINGS; i++) {
            int[] at = Stillness.thing(ocean.seed, i);
            BlockPos p = new BlockPos(ocean.x() + at[0], Stillness.FLOOR + 1, ocean.z() + at[1]);
            if ((ocean.things >> i & 1) == 0 && seen(deep, p, 120) && !one(near(deep, SparkEntity.class, Vec3d.ofCenter(p), 2.0))) {
                spawn(deep, DeepThings.SPARK, p.getX() + 0.5, p.getY() + 0.1, p.getZ() + 0.5, 0.0F).real(i, Stillness.loss(ocean.seed, i));
            }
        }
        Vec3d at = player.getPos();
        boolean out = !Memory.sheltered(player);
        if (out && player.getY() < Stillness.FLOOR + 40 && near(deep, AnglerEntity.class, at, 90.0).size() < ANGLERS && deep.getRandom().nextInt(8) == 0) {
            double a = deep.getRandom().nextDouble() * Math.PI * 2.0, r = 34.0 + deep.getRandom().nextDouble() * 26.0;
            BlockPos p = BlockPos.ofFloored(at.x + Math.cos(a) * r, Stillness.FLOOR, at.z + Math.sin(a) * r);
            if (there(deep, p) && Stillness.free(ocean, p.getX() - ocean.x(), p.getZ() - ocean.z())) {
                AnglerEntity angler = spawn(deep, DeepThings.ANGLER, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, (float)Math.toDegrees(Math.atan2(at.z - p.getZ(), at.x - p.getX())) - 90.0F);
                angler.bodyYaw = angler.headYaw = angler.getYaw();
            }
        }
        if (out || player.getVehicle() instanceof BellEntity) {
            int left = COMES.merge(player.getUuid(), -20, (was, less) -> was + less);
            if (left == -20) {
                COMES.put(player.getUuid(), PASSES_LEAST / 3 + deep.getRandom().nextInt(PASSES_LEAST / 2));
            } else if (left <= 0) {
                COMES.put(player.getUuid(), PASSES_LEAST + deep.getRandom().nextInt(Math.max(1, PASSES_MOST - PASSES_LEAST)));
                if (near(deep, PassingEntity.class, at, 160.0).isEmpty()) {
                    PassingEntity.send(deep, player);
                }
            }
        }
    }

    /** Those who come by. */
    private static void passing(ServerWorld deep, Ocean ocean, ServerPlayerEntity player) {
        int layer = Deep.layer(player.getY());
        if (layer == Anchorage.LAYER) {
            anchors(deep, ocean, player);
        } else if (layer == Stillness.LAYER) {
            silence(deep, ocean, player);
        } else if (layer >= White.LAYER) {
            Post.settled(deep, ocean);
            com.windykindy49.dreamrift.deep.vigil.Vigil.settled(deep, ocean);
        }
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
            if (p.getY() < Deep.SURFACE - 3 && Deep.layer(p.getY()) == Deep.layer(player.getY()) && Ground.lies(deep, p.getX() >> 4, p.getZ() >> 4) && deep.getBlockState(p).isOf(net.minecraft.block.Blocks.AIR)
                && deep.getBlockState(p.up()).isOf(net.minecraft.block.Blocks.AIR) && deep.getBlockState(p.down()).isOf(net.minecraft.block.Blocks.AIR)) {
                return p;
            }
        }
        return null;
    }
}
