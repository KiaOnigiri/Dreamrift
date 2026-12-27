package com.windykindy49.dreamrift.guard.night;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.Onirite;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.block.Block;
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
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Where a guard may be set, and what becomes of one that is dreamt of. What stands by one's house stands there in one's dream too, and minds that; it is made of the dream then, and nothing can be had of it. While
 * the dream is a nightmare it sleeps, as everything does that would be of any help.
 */
final class Grounds {
    /** How near to something great and evil no guard can be set, in blocks. */
    private static final double BOSS = 40.0;
    /** Whose each plot of the dreams is, once it has been looked up. */
    private static final Map<MinecraftServer, Map<Integer, UUID>> PLOTS = new WeakHashMap<>();

    private Grounds() {
    }

    /** Whether somebody may set a guard here: in no world of the mod but their own dream, and not under the nose of anything great. */
    static boolean open(World world, BlockPos pos, PlayerEntity player) {
        if (player == null || player.getAbilities().creativeMode) {
            return true;
        }
        if (world.getRegistryKey().getValue().getNamespace().equals(Dreamrift.ID)) {
            // (whoever only looks on does not know whose dream it is, and leaves it to the one who does)
            return DreamWorld.isDreamWorld(world) && (!(player instanceof ServerPlayerEntity p) || Onirite.ownDream(p, DreamerState.of(p)));
        }
        return world.isClient() || world.getEntitiesByClass(LivingEntity.class, new Box(pos).expand(BOSS), e -> e.isAlive() && (Foes.boss(e) || e instanceof EnderDragonEntity || e instanceof Monster && e.getMaxHealth() > 150.0F)).isEmpty();
    }

    /** The same, and it is said why nothing comes of it. */
    static boolean refused(World world, BlockPos pos, PlayerEntity player) {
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
    static boolean full(PlayerEntity player, BlockPos pos) {
        if (!(player instanceof ServerPlayerEntity p) || Muster.room(p, pos)) {
            return false;
        }
        p.currentScreenHandler.syncState();
        return true;
    }

    /** It stands here, and is on the roll by the name of its block. (Said again of one that is on it already it changes nothing.) */
    static void stands(World world, BlockPos pos, UUID owner, Block what) {
        if (world instanceof ServerWorld w) {
            Muster.enter(w, pos, owner, what.getTranslationKey());
        }
    }

    /** Whether there is nobody about whom it could guard. It dozes then. */
    static boolean alone(ServerWorld world, BlockPos pos, UUID owner) {
        return !Muster.attended(world, Vec3d.ofCenter(pos), owner);
    }

    /** Whether this is only dreamt: it stands in a dream, and nobody has set it there. */
    static boolean dreamt(World world, UUID owner) {
        return owner == null && DreamWorld.isDreamWorld(world);
    }

    /** Whether the dream it stands in is a nightmare that nobody has answered yet. */
    static boolean nightmare(ServerWorld world, BlockPos pos) {
        if (!DreamWorld.isDreamWorld(world)) {
            return false;
        }
        Nightmares.Session s = Nightmares.of(dreamer(world, pos));
        return s != null && !s.solved && !s.driven;
    }

    /** Whose dream is dreamt here. */
    static UUID dreamer(ServerWorld world, BlockPos pos) {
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
    static long turn(BlockPos pos) {
        return pos.hashCode() * 0x9E3779B1L >>> 7 & 63L;
    }

    /** Whether players may be stopped by such things at all: where they may fight, and the server is not a peaceful one. */
    static boolean war(ServerWorld world) {
        return world.getServer().isPvpEnabled() && Rules.mode() != Rules.Mode.PEACEFUL && !DreamWorld.isDreamWorld(world);
    }
}
