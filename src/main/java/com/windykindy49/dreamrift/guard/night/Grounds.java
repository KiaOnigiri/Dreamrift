package com.windykindy49.dreamrift.guard.night;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.watch.Owls;
import com.windykindy49.dreamrift.quiet.QuietWorld;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

/**
 * Where a guard may be set, and what becomes of one that is dreamt of. What stands by one's house stands there in one's dream too, and minds that; it is made of the dream then, and nothing can be had of it. While
 * the dream is a nightmare it sleeps, as everything does that would be of any help.
 */
public final class Grounds {
    /** How near to something great and evil no guard can be set, in blocks. */
    private static final double BOSS = 40.0;
    /** Whose each plot of the dreams is, once it has been looked up. */
    private static final Map<MinecraftServer, Map<Integer, UUID>> PLOTS = new WeakHashMap<>();

    private Grounds() {
    }

    /** Whether somebody may set a guard here, whichever it is: in no world of the mod but their own dream, unless that is a nightmare, and the island they watch on (when, is for the island to say); and not under the nose of anything great. */
    public static boolean open(World world, BlockPos pos, PlayerEntity player) {
        if (player == null || player.getAbilities().creativeMode || QuietWorld.is(world)) {
            return true;
        }
        if (world.getRegistryKey().getValue().getNamespace().equals(Dreamrift.ID)) {
            // (whoever only looks on does not know whose dream it is, and leaves it to the one who does)
            return DreamWorld.isDreamWorld(world) && (!(world instanceof ServerWorld w && player instanceof ServerPlayerEntity p) || Owls.dreamer(w, pos) == p && DreamerState.of(p).nightmare.isEmpty());
        }
        return world.isClient() || !Foes.hushed(world, Vec3d.ofCenter(pos)) && world.getEntitiesByClass(LivingEntity.class, new Box(pos).expand(BOSS), e -> e.isAlive() && (Foes.boss(e) || e instanceof EnderDragonEntity || e instanceof Monster && e.getMaxHealth() > 150.0F)).isEmpty();
    }

    /** Whether one that is a block can stand on this: on whatever a lantern stands on, and on a trodden path and a field as well, which are hardly any lower. (Over half a block it would hang in the air.) */
    public static boolean bears(WorldView world, BlockPos under) {
        BlockState s = world.getBlockState(under);
        return Block.sideCoversSmallSquare(world, under, Direction.UP) || s.isOf(Blocks.DIRT_PATH) || s.isOf(Blocks.FARMLAND);
    }

    /** The same, and it is said why nothing comes of it. */
    public static boolean refused(World world, BlockPos pos, PlayerEntity player) {
        if (open(world, pos, player)) {
            return false;
        }
        if (player instanceof ServerPlayerEntity p) {
            p.sendMessage(Text.translatable("message.dreamrift.guard.not_here"), true);
            p.currentScreenHandler.syncState();
        }
        return true;
    }

    /** Whether there are as many guards in this place, or as many of this player's, as there may be. That is said too, by the roll itself; whoever only looks on leaves it to the one who knows. */
    public static boolean full(PlayerEntity player, BlockPos pos) {
        return full(player, pos, true);
    }

    /** The same; and where nothing can be built just now there is still room for what is not {@code built}. */
    public static boolean full(PlayerEntity player, BlockPos pos, boolean built) {
        if (!(player instanceof ServerPlayerEntity p) || Muster.room(p, pos, built)) {
            return false;
        }
        p.currentScreenHandler.syncState();
        return true;
    }

    /** It stands here, and is on the roll by the name of its block. (Said again of one that is on it already it changes nothing.) */
    public static void stands(World world, BlockPos pos, UUID owner, Block what) {
        if (world instanceof ServerWorld w) {
            Muster.enter(w, pos, owner, what.getTranslationKey());
        }
    }

    /** Whether there is nobody about whom it could guard. It dozes then. */
    public static boolean alone(ServerWorld world, BlockPos pos, UUID owner) {
        return !Muster.attended(world, Vec3d.ofCenter(pos), owner);
    }

    /** Whose victories count for this one: those of whoever has set it, or, if it is only dreamt of, of whoever dreams. */
    private static UUID whose(ServerWorld world, BlockPos pos, UUID owner) {
        return owner == null && DreamWorld.isDreamWorld(world) ? dreamer(world, pos) : owner;
    }

    /** How much farther than others this one sees. */
    public static double sight(ServerWorld world, BlockPos pos, UUID owner) {
        return Muster.sight(world, pos, whose(world, pos, owner));
    }

    /** Whether it keeps what it has when it is taken up. */
    public static boolean keeps(World world, UUID owner) {
        return world instanceof ServerWorld w && Muster.won(w.getServer(), owner, Muster.Won.BOGEY);
    }

    /** Which day it is. A new one begins with the first light, as it does for the roll. */
    public static long day(ServerWorld world) {
        return (world.getServer().getOverworld().getTimeOfDay() + 1000L) / 24000L;
    }

    /** By what whoever is good for nothing till the morning knows that it has come: it is another as soon as a new day has begun, and where the sun has been told to stand still after as long a time. */
    public static long morning(ServerWorld world) {
        ServerWorld over = world.getServer().getOverworld();
        return over.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE) ? day(world) : (1L << 40) + over.getTime() / 24000L;
    }

    /** Something has gone off, and all these blocks go with it. The guards of whoever has got the better of the Eater of Dreams do not, nor what they stand on; but they are good for nothing till the morning. */
    public static void blast(ServerWorld world, List<BlockPos> goes) {
        Set<BlockPos> stays = new HashSet<>();
        for (BlockPos q : goes) {
            // either it is hit itself, or the ground goes from under it
            BlockPos low = standsAt(world, q) ? q : standsAt(world, q.up()) ? q.up() : standsAt(world, q.down()) && world.getBlockState(q).isOf(NightGuards.MOONFLOWER) ? q.down() : null;
            if (low != null && !stays.contains(low) && (world.getBlockEntity(low) instanceof MoonflowerEntity f ? f.harmed() : world.getBlockEntity(low) instanceof SpindleEntity e && e.harmed())) {
                stays.addAll(List.of(low.toImmutable(), low.up().toImmutable(), low.down().toImmutable()));
            }
        }
        goes.removeAll(stays);
    }

    private static boolean standsAt(ServerWorld world, BlockPos pos) {
        BlockState s = world.getBlockState(pos);
        return s.isOf(NightGuards.SPINDLE) || s.isOf(NightGuards.MOONFLOWER) && s.get(Moonflower.HALF) == DoubleBlockHalf.LOWER;
    }

    /** Whether this is only dreamt: it stands in a dream, and nobody has set it there. */
    public static boolean dreamt(World world, UUID owner) {
        return owner == null && DreamWorld.isDreamWorld(world);
    }

    /** Whether the dream it stands in is a nightmare that nobody has answered yet. */
    public static boolean nightmare(ServerWorld world, BlockPos pos) {
        if (!DreamWorld.isDreamWorld(world)) {
            return false;
        }
        Nightmares.Session s = Nightmares.of(dreamer(world, pos));
        return s != null && !s.solved && !s.driven;
    }

    /** Whose dream is dreamt here. */
    public static UUID dreamer(ServerWorld world, BlockPos pos) {
        int plot = Math.floorDiv(pos.getX() - 8 + DreamWorld.PLOT / 2, DreamWorld.PLOT);
        Map<Integer, UUID> known = PLOTS.computeIfAbsent(world.getServer(), k -> new java.util.HashMap<>());
        UUID who = known.get(plot);
        if (who == null) {
            for (Map.Entry<UUID, Dreamer> d : DreamerState.of(world.getServer()).all().entrySet()) {
                if (d.getValue().plot == plot) {
                    known.put(plot, who = d.getKey());
                    break;
                }
            }
        }
        return who;
    }

    /** Not all of them look about in one tick: by how many this one is behind the others. */
    public static long turn(BlockPos pos) {
        return pos.hashCode() * 0x9E3779B1L >>> 7 & 63L;
    }

    /** Whether players may be stopped by such things at all: where they may fight, and the server is not a peaceful one. */
    public static boolean war(ServerWorld world) {
        return world.getServer().isPvpEnabled() && Rules.mode() != Rules.Mode.PEACEFUL && !DreamWorld.isDreamWorld(world);
    }
}
