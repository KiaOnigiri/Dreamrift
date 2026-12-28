package com.windykindy49.dreamrift.guard.strange;

import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.hotel.Found;
import com.windykindy49.dreamrift.hotel.HotelGuest;
import com.windykindy49.dreamrift.hotel.Stay;
import com.windykindy49.dreamrift.hotel.entity.PorterEntity;
import com.windykindy49.dreamrift.hotel.room.Anchors;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;

/** How one comes by a door to nowhere. There is no number for it, so it stands under the desk of the hotel, until a guest who has a number of their own has come by often enough. */
public final class DoorDesk {
    /** On which of the nights after the one on which the number was written down the Porter gives a pair of them away; and what he takes for another pair after that, in tips. */
    public static int NIGHT = 2, PRICE = 20;

    private DoorDesk() {
    }

    /** The number has been written down tonight: from here on the nights are counted. */
    public static void numbered(ServerPlayerEntity p) {
        Stay s = Stay.of(p.getUuid());
        HotelGuest.of(p).raw().putInt("doorStay", s == null ? 0 : s.id);
    }

    public static boolean given(ServerPlayerEntity p) {
        return HotelGuest.of(p).raw().getBoolean("doorGiven");
    }

    /** A guest with a number of their own stands at the desk. Returns whether the Porter has something to put on it, before he turns the book round. */
    public static boolean spoken(ServerPlayerEntity p, PorterEntity porter) {
        NbtCompound n = HotelGuest.of(p).raw();
        Stay s = Stay.of(p.getUuid());
        if (s == null || n.getBoolean("doorGiven") || n.getInt("doorStay") == s.id) {
            return false;
        }
        n.putInt("doorStay", s.id);
        n.putInt("doorNights", n.getInt("doorNights") + 1);
        if (n.getInt("doorNights") < NIGHT) {
            return false;
        }
        n.putBoolean("doorGiven", true);
        porter.mood(PorterEntity.HANDS, 100);
        ItemStack two = pair();
        if (!p.getInventory().insertStack(two) && !two.isEmpty()) {
            p.dropItem(two, false);
        }
        p.playSound(Strange.DOOR_LOCKS, SoundCategory.BLOCKS, 0.8F, 0.9F);
        Anchors.Desk.say(p, "own.door");
        Sonnik.learn(p, "guard_door");
        return true;
    }

    /** Two of them, which go home with whoever has them however the night ends. */
    public static ItemStack pair() {
        return Found.keep(new ItemStack(Strange.NOWHERE_DOOR_ITEM, 2));
    }
}
