package com.windykindy49.dreamrift.guard.strange;

import static com.windykindy49.dreamrift.DevSelfTest.Y;
import static com.windykindy49.dreamrift.DevSelfTest.ow;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.registry.ModEffects;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

/** The master of a guard lies down, to dream of the place it stands in. */
final class StrangeDream {
    private StrangeDream() {
    }

    static boolean lies(ServerPlayerEntity who, BlockPos at) {
        Dreamer d = DreamerState.of(who);
        Visits.Place home = new Visits.Place();
        home.x = at.getX();
        home.y = Y;
        home.z = at.getZ();
        home.count = 400.0F;
        home.snapshot = Snapshot.capture(ow, at, Visits.RADIUS, 4, 8);
        d.places.clear();
        d.places.put(home.key(), home);
        d.badDream = false;
        who.removeStatusEffect(ModEffects.WEARINESS);
        return SleepManager.fallAsleep(who, false);
    }

    static ServerWorld world(ServerPlayerEntity who) {
        return DreamWorld.world(who.getServer());
    }

    /** Where in the dream of this one there is such a thing; null for nowhere. */
    static BlockPos find(ServerPlayerEntity who, Predicate<BlockState> what) {
        BlockPos o = DreamWorld.origin(DreamerState.of(who).plot);
        for (BlockPos q : BlockPos.iterate(o.add(-48, -14, -48), o.add(48, 20, 48))) {
            if (what.test(world(who).getBlockState(q))) {
                return q.toImmutable();
            }
        }
        return null;
    }

    /** Nobody is about: a dream has shades of its own. */
    static void empty(ServerPlayerEntity who, BlockPos about, boolean mobs) {
        world(who).getEntitiesByClass(Entity.class, new Box(about).expand(60.0), e -> (mobs ? e instanceof MobEntity : e instanceof LivingEntity) && !(e instanceof ServerPlayerEntity)).forEach(Entity::discard);
    }
}
