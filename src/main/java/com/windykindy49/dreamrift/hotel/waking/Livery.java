package com.windykindy49.dreamrift.hotel.waking;

import com.windykindy49.dreamrift.hotel.HotelItems;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;

/** The livery of the house. Whoever wears a piece of it is taken for one of the staff in what that piece is for. */
public final class Livery {
    private Livery() {
    }

    /** In the cap one rides in the lift as the staff do, without a tip. */
    public static boolean capped(LivingEntity e) {
        return e != null && e.getEquippedStack(EquipmentSlot.HEAD).isOf(HotelItems.LIVERY_CAP);
    }

    /** In the coat the Matron goes by whoever stands still, as if they stood there on duty. */
    public static boolean coated(LivingEntity e) {
        return e != null && e.getEquippedStack(EquipmentSlot.CHEST).isOf(HotelItems.LIVERY_COAT);
    }
}
