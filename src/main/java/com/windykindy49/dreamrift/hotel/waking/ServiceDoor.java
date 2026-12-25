package com.windykindy49.dreamrift.hotel.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.GuestCards;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.entity.ServiceDoorEntity;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** What the black card buys: the staff of the house have doors of their own everywhere. Once a night one of them comes to whoever shows the card in a dream, and behind it is the highest landing they have been to. */
public final class ServiceDoor {
    private static final String NIGHT = "service";

    private ServiceDoor() {
    }

    /** The card is held up, crouching. Returns whether a door has come. */
    public static boolean call(ServerPlayerEntity p) {
        Dreamer d = DreamerState.of(p);
        HotelGuest g = HotelGuest.of(d);
        // (out of the arena of a great one no door leads)
        if (g.card() < GuestCards.BLACK || !SleepManager.isDreaming(p) || Hotel.is(p.getWorld()) || !Hotel.enabled(p.getServer()) || d.terror != null || g.raw().contains(NIGHT) && g.raw().getLong(NIGHT) == GuestCards.night(p)) {
            p.playSound(HotelSounds.DOOR_LOCKED, SoundCategory.PLAYERS, 0.7F, 1.2F);
            return false;
        }
        ServerWorld w = p.getServerWorld();
        for (Entity e : w.getEntitiesByClass(ServiceDoorEntity.class, p.getBoundingBox().expand(24.0), e -> true)) {
            e.discard();
        }
        Vec3d look = Vec3d.fromPolar(0.0F, p.getYaw());
        for (double r = 2.6; r >= 1.4; r -= 0.4) {
            for (double dy : new double[]{0.0, 1.0, -1.0}) {
                Vec3d at = p.getPos().add(look.multiply(r)).add(0.0, dy, 0.0);
                BlockPos b = BlockPos.ofFloored(at);
                if (w.getBlockState(b).getCollisionShape(w, b).isEmpty() && w.getBlockState(b.up()).getCollisionShape(w, b.up()).isEmpty() && (dy != 0.0 || !w.getBlockState(b.down()).isAir() || !p.isOnGround())) {
                    ServiceDoorEntity e = HotelEntities.SERVICE_DOOR.create(w);
                    if (e == null) {
                        return false;
                    }
                    e.called(p.getUuid());
                    e.refreshPositionAndAngles(at.x, p.isOnGround() ? b.getY() : at.y, at.z, p.getYaw(), 0.0F);
                    w.spawnEntity(e);
                    w.playSound(null, at.x, at.y + 1.0, at.z, HotelSounds.UNFOLDS, SoundCategory.BLOCKS, 0.9F, 1.1F);
                    Hotel.service(p);
                    return true;
                }
            }
        }
        p.playSound(HotelSounds.DOOR_LOCKED, SoundCategory.PLAYERS, 0.7F, 1.2F);
        return false;
    }

    /** Whether there is anything behind it yet. */
    public static boolean ready(ServerPlayerEntity p) {
        return Hotel.service(p).ready();
    }

    public static void through(ServerPlayerEntity p) {
        if (Hotel.throughService(p)) {
            HotelGuest.of(p).raw().putLong(NIGHT, GuestCards.night(p));
            Hotel.grant(p, "service_door");
        }
    }
}
