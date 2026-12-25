package com.windykindy49.dreamrift.hotel.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.GuestCards;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.HotelSounds;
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
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** What the golden card buys: while its owner dreams, wherever that may be, the Porter keeps an eye on the one who lies in the bed, and rings when somebody comes near. */
public final class Watch {
    /** How near, in blocks, and for how long nothing more is said of the same visitor, in ticks. */
    public static double NEAR = 16.0;
    public static int AGAIN = 1200;
    private static final Map<UUID, Map<UUID, Long>> TOLD = new HashMap<>();

    private Watch() {
    }

    static void clear() {
        TOLD.clear();
    }

    static void tick(MinecraftServer server) {
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            if (!SleepManager.isAsleep(p) || HotelGuest.of(p).card() < GuestCards.GOLD) {
                TOLD.remove(p.getUuid());
                continue;
            }
            Dreamer d = DreamerState.of(p);
            Identifier id = Identifier.tryParse(d.bodyWorld);
            ServerWorld w = id == null ? null : server.getWorld(RegistryKey.of(RegistryKeys.WORLD, id));
            Vec3d body = new Vec3d(d.bodyX, d.bodyY, d.bodyZ);
            if (w == null || !w.isChunkLoaded(BlockPos.ofFloored(body))) {
                continue;
            }
            Map<UUID, Long> told = TOLD.computeIfAbsent(p.getUuid(), k -> new HashMap<>());
            long now = w.getTime();
            LivingEntity who = null;
            double best = NEAR * NEAR;
            for (LivingEntity e : w.getEntitiesByClass(LivingEntity.class, Box.of(body, NEAR * 2.0, NEAR * 2.0, NEAR * 2.0), e -> e != p && e.isAlive() && !e.isSpectator() && (e instanceof ServerPlayerEntity || e instanceof HostileEntity))) {
                double q = e.squaredDistanceTo(body);
                if (q < best && now - told.getOrDefault(e.getUuid(), -100000L) > AGAIN && (e instanceof ServerPlayerEntity || e.squaredDistanceTo(body) < 64.0)) {
                    best = q;
                    who = e;
                }
            }
            if (who != null) {
                told.put(who.getUuid(), now);
                p.playSound(HotelSounds.BELL, SoundCategory.PLAYERS, 0.8F, 1.1F);
                p.sendMessage(Text.translatable("message.dreamrift.hotel.somebody_near", who.getDisplayName(), (int)Math.sqrt(best)), false);
            }
        }
    }
}
