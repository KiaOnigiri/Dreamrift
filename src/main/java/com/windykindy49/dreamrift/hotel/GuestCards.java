package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * The guest card. The hotel gives one at the twentieth number and a better one at every twentieth after that, and each works in every dream of the
 * mod: bronze sends a bellhop once a night with something out of one's cloakroom; silver buys a later check-out. The steps after those come with
 * the floors they are given on.
 */
public final class GuestCards {
    public static final int BRONZE = 1, SILVER = 2, GOLD = 3, BLACK = 4, PERMANENT = 5;

    private GuestCards() {
    }

    /** The landing after a twentieth number has been reached. */
    static void earned(ServerPlayerEntity p, HotelGuest g, int step) {
        if (step < 1 || step > PERMANENT || g.card() >= step) {
            return;
        }
        g.setCard(step);
        // the card before it is handed in
        for (int i = 0; i < p.getInventory().size(); i++) {
            if (p.getInventory().getStack(i).isOf(HotelItems.GUEST_CARD)) {
                p.getInventory().setStack(i, ItemStack.EMPTY);
            }
        }
        ItemStack card = Things.GuestCard.of(step);
        Found.keep(card);
        if (!p.getInventory().insertStack(card)) {
            p.dropItem(card, false);
        }
        p.playSound(HotelSounds.RIGHT, SoundCategory.PLAYERS, 0.8F, 1.0F);
        p.sendMessage(Text.translatable("message.dreamrift.hotel.card_earned", Things.GuestCard.of(step).getName()).formatted(Formatting.GOLD), false);
        Hotel.learn(p, "hotel_guest_card");
        Hotel.grant(p, "card_" + step);
    }

    /** The number of this night, for things that are done once a night. */
    static long night(ServerPlayerEntity p) {
        return (p.getServer().getOverworld().getTimeOfDay() + 6000L) / 24000L;
    }

    /** The card is shown in a dream: a bellhop can be sent for. Returns whether anything came of it. */
    static boolean show(ServerPlayerEntity p) {
        HotelGuest g = HotelGuest.of(p);
        if (!SleepManager.isDreaming(p) || !Hotel.enabled(p.getServer())) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.card_awake").formatted(Formatting.GRAY), true);
            return false;
        }
        if (g.card() < BRONZE) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.card_not_yours").formatted(Formatting.GRAY), true);
            return false;
        }
        if (g.served() == night(p)) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.card_served").formatted(Formatting.GRAY), true);
            return false;
        }
        if (g.store().stream().allMatch(ItemStack::isEmpty)) {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.card_empty").formatted(Formatting.GRAY), true);
            return false;
        }
        HotelScreens.openCall(p);
        return true;
    }

    /** The guest has chosen what is to be brought. */
    static void bring(ServerPlayerEntity p, int slot) {
        HotelGuest g = HotelGuest.of(p);
        List<ItemStack> store = new ArrayList<>(g.store());
        if (!SleepManager.isDreaming(p) || g.card() < BRONZE || g.served() == night(p) || slot < 0 || slot >= Cloakroom.places(g) || store.get(slot).isEmpty()) {
            return;
        }
        Vec3d at = near(p);
        BellhopEntity b = HotelEntities.BELLHOP.create(p.getServerWorld());
        if (b == null) {
            return;
        }
        ItemStack stack = store.get(slot);
        store.set(slot, ItemStack.EMPTY);
        g.setStore(store);
        g.setServed(night(p));
        b.refreshPositionAndAngles(at.x, at.y, at.z, 0.0F, 0.0F);
        b.serve(p, stack);
        p.getServerWorld().spawnEntity(b);
        p.playSound(HotelSounds.BELL, SoundCategory.PLAYERS, 0.7F, 1.0F);
        Hotel.grant(p, "served");
    }

    /** Somewhere to step out of thin air: behind the guest's back, on ground they could stand on. */
    private static Vec3d near(ServerPlayerEntity p) {
        Vec3d back = Vec3d.fromPolar(0.0F, p.getYaw()).multiply(-1.0);
        for (double r = 6.0; r >= 1.0; r -= 1.0) {
            for (int turn = 0; turn < 7; turn++) {
                double a = (turn % 2 == 0 ? 1 : -1) * (turn + 1) / 2 * 0.45;
                double x = p.getX() + (back.x * Math.cos(a) - back.z * Math.sin(a)) * r, z = p.getZ() + (back.x * Math.sin(a) + back.z * Math.cos(a)) * r;
                for (int dy = 1; dy >= -2; dy--) {
                    BlockPos b = BlockPos.ofFloored(x, p.getY() + dy, z);
                    if (p.getWorld().getBlockState(b.down()).isSideSolidFullSquare(p.getWorld(), b.down(), net.minecraft.util.math.Direction.UP)
                        && p.getWorld().getBlockState(b).getCollisionShape(p.getWorld(), b).isEmpty() && p.getWorld().getBlockState(b.up()).getCollisionShape(p.getWorld(), b.up()).isEmpty()) {
                        return Vec3d.ofBottomCenter(b);
                    }
                }
            }
        }
        return p.getPos();
    }
}
