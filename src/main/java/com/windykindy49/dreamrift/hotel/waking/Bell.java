package com.windykindy49.dreamrift.hotel.waking;

import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.entity.HotelStaff;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** The desk bell. Everything within eight blocks that was after somebody forgets it for four seconds and turns to the sound; whoever sleeps there wakes. */
public final class Bell {
    /** How far it is heard so, and for how long it is minded, in ticks. */
    public static double REACH = 8.0;
    public static int MINDED = 80;
    private static final Map<MobEntity, Heard> HEARD = new WeakHashMap<>();

    private record Heard(Vec3d at, long until) {
    }

    private Bell() {
    }

    public static void ring(ServerWorld world, Vec3d at, PlayerEntity by) {
        world.playSound(null, at.x, at.y, at.z, HotelSounds.BELL, SoundCategory.BLOCKS, 1.2F, 1.0F);
        world.spawnParticles(net.minecraft.particle.ParticleTypes.NOTE, at.x, at.y + 0.4, at.z, 0, 0.55, 0.0, 0.0, 1.0);
        world.emitGameEvent(by, net.minecraft.world.event.GameEvent.BLOCK_ACTIVATE, at);
        if (Hotel.is(world)) {
            return;
        }
        for (Entity e : world.getOtherEntities(null, new Box(at, at).expand(REACH), e -> e.squaredDistanceTo(at) <= REACH * REACH)) {
            if (Slumber.sleeps(e)) {
                Slumber.rouse(e);
            }
            if (e instanceof MobEntity mob && !(e instanceof HotelStaff) && mob.getMaxHealth() <= 150.0F) {
                distract(mob, at, MINDED);
            }
        }
    }

    static void distract(MobEntity mob, Vec3d at, int ticks) {
        mob.setTarget(null);
        mob.setAttacker(null);
        mob.getBrain().forget(MemoryModuleType.ATTACK_TARGET);
        mob.getBrain().forget(MemoryModuleType.ANGRY_AT);
        mob.getNavigation().stop();
        HEARD.put(mob, new Heard(at, mob.getWorld().getTime() + ticks));
    }

    /** Whether this creature is listening to a bell and has no mind for a quarry. */
    public static boolean minds(MobEntity mob) {
        Heard h = HEARD.isEmpty() ? null : HEARD.get(mob);
        return h != null && h.until > mob.getWorld().getTime();
    }

    static void tick() {
        if (HEARD.isEmpty()) {
            return;
        }
        for (Map.Entry<MobEntity, Heard> e : new ArrayList<>(HEARD.entrySet())) {
            MobEntity mob = e.getKey();
            if (!mob.isAlive() || e.getValue().until <= mob.getWorld().getTime()) {
                HEARD.remove(mob);
                continue;
            }
            Vec3d at = e.getValue().at;
            mob.getLookControl().lookAt(at.x, at.y, at.z, 30.0F, 30.0F);
            double dx = at.x - mob.getX(), dz = at.z - mob.getZ();
            float yaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
            mob.setBodyYaw(yaw);
            mob.getBrain().forget(MemoryModuleType.ATTACK_TARGET);
        }
    }
}
