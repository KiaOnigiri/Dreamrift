package com.windykindy49.dreamrift.hotel.waking;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.Things;
import com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity;
import com.windykindy49.dreamrift.hotel.entity.HotelStaff;
import com.windykindy49.dreamrift.hotel.room.Quiet;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;

/** What the things of the hotel do outside of it, that takes watching over. */
public final class Waking {
    private Waking() {
    }

    public static void init() {
        PutBack.init();
        Lodging.init();
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            PutBack.tick(server);
            Lodging.tick(server);
            Bell.tick();
            QuietRooms.tick(server);
            Lifts.tick();
            Phones.tick(server);
            if (server.getTicks() % 20 == 9) {
                Watch.tick(server);
            }
            if (server.getTicks() % 10 == 5) {
                for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                    // in the robe one does not grow hungry in a dream
                    if (Things.Worn.robed(p) && SleepManager.isDreaming(p)) {
                        p.getHungerManager().setExhaustion(0.0F);
                    }
                }
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            QuietRooms.clear();
            Lifts.clear();
            Phones.clear();
            Watch.clear();
            PutBack.clear();
            Lodging.clear();
        });
        // whoever has a handset at their ear is heard at the other end and by nobody else
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> !Phones.said(sender, message.getContent().getString()));
        // one's own voice in the telephone says again what one said last
        ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> Quiet.Phone.said(sender.getUuid(), message.getContent().getString()));
    }

    /** Whether this one stands hidden in a wardrobe. */
    public static boolean hidden(LivingEntity e) {
        return e.getVehicle() instanceof HotelSeatEntity s && s.kind() == HotelSeatEntity.WARDROBE;
    }

    /** Whether this creature cannot see that one: it listens to a bell, or the other is in a wardrobe or behind a door with a sign. */
    public static boolean blind(LivingEntity by, LivingEntity who) {
        return by instanceof MobEntity m && !(by instanceof HotelStaff) && (Bell.minds(m) || hidden(who) && by.squaredDistanceTo(who) > 2.0 || QuietRooms.undisturbed(who, by));
    }

    /** From how far off this one is noticed, against anybody else: twice as far with the lighter, less far in slippers. */
    public static double noticed(LivingEntity e) {
        return (Things.Lighter.carried(e) ? 2.0 : 1.0) * (Things.Worn.quiet(e) ? 0.8 : 1.0);
    }
}
