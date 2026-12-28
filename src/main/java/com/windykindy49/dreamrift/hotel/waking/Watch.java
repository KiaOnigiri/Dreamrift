package com.windykindy49.dreamrift.hotel.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.GuestCards;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Things;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** What the golden card buys: while its owner dreams, wherever that may be, the house keeps an eye on the one who lies in the bed. A bell rings when somebody comes near, and the name is on the card. */
public final class Watch {
    /** How near, in blocks, and for how long it does not ring again for the same visitor, in ticks. */
    public static double NEAR = 16.0;
    public static int AGAIN = 1200;
    private static final Map<UUID, Map<UUID, Long>> TOLD = new HashMap<>();
    /** Whose name stands on the card of each of them now. */
    private static final Map<UUID, UUID> SHOWN = new HashMap<>();

    private Watch() {
    }

    static void clear() {
        TOLD.clear();
        SHOWN.clear();
    }

    static void forget(ServerPlayerEntity p) {
        TOLD.remove(p.getUuid());
        if (SHOWN.remove(p.getUuid()) != null) {
            // (else the name would stand on the card for ever)
            Things.GuestCard.visitor(p, null);
        }
    }

    static void tick(MinecraftServer server) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            Dreamer d = DreamerState.of(p);
            if (!SleepManager.isAsleep(p) || !HotelGuest.written(d) || HotelGuest.of(d).card() < GuestCards.GOLD) {
                TOLD.remove(p.getUuid());
                if (SHOWN.remove(p.getUuid()) != null) {
                    Things.GuestCard.visitor(p, null);
                }
                continue;
            }
            Identifier id = Identifier.tryParse(d.bodyWorld);
            ServerWorld w = id == null ? null : server.getWorld(RegistryKey.of(RegistryKeys.WORLD, id));
            Vec3d body = new Vec3d(d.bodyX, d.bodyY, d.bodyZ);
            if (w == null || !Ground.lies(w, BlockPos.ofFloored(body))) {
                continue;
            }
            Map<UUID, Long> told = TOLD.computeIfAbsent(p.getUuid(), k -> new HashMap<>());
            long now = w.getTime();
            LivingEntity who = null;
            double best = NEAR * NEAR;
            for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, Box.of(body, NEAR * 2.0, NEAR * 2.0, NEAR * 2.0), e -> e != p && e.isAlive() && !e.isSpectator() && (e instanceof ServerPlayerEntity || e instanceof HostileEntity))) {
                double q = e.squaredDistanceTo(body);
                if (q < best && (e instanceof ServerPlayerEntity || q < 64.0)) {
                    best = q;
                    who = e;
                }
            }
            if (!java.util.Objects.equals(SHOWN.get(p.getUuid()), who == null ? null : who.getUuid())) {
                // the name stands on the card as long as they are there, for whoever looks at it
                Things.GuestCard.visitor(p, who == null ? null : who.getDisplayName());
                if (who == null) {
                    SHOWN.remove(p.getUuid());
                } else {
                    SHOWN.put(p.getUuid(), who.getUuid());
                }
            }
            if (who != null && now - told.getOrDefault(who.getUuid(), -100000L) > AGAIN) {
                told.put(who.getUuid(), now);
                p.playSound(HotelSounds.BELL, SoundCategory.PLAYERS, 0.8F, 1.1F);
            }
        }
    }
}
