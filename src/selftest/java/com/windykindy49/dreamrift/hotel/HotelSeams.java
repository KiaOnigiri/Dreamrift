package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.seam.Seam;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.block.DoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The ways into the hotel, out of it and about in it, to be looked at frame after frame (see DevSeam; -Ddreamrift.seam.only=0_home,h). Never shipped. */
public final class HotelSeams {
    /** Where the scenes are put down one after another. */
    public interface Stage {
        void add(String name, int lasts, boolean shot, Consumer<ServerPlayerEntity> act, Predicate<ServerPlayerEntity> when);
    }

    private HotelSeams() {
    }

    private static void walk(boolean on) {
        MinecraftClient.getInstance().options.forwardKey.setPressed(on);
    }

    private static HotelBot hands(ServerPlayerEntity v) {
        HotelTests.server = v.getServer();
        return HotelBot.of(v);
    }

    private static boolean settled() {
        return Seam.state().startsWith("NONE");
    }

    /** {@code bed} is the head of a bed with a headboard, {@code sleep} lies down in it. */
    public static void scenes(Stage stage, BlockPos bed, Consumer<ServerPlayerEntity> sleep) {
        Predicate<ServerPlayerEntity> at = v -> true, inside = v -> Hotel.is(v.getWorld()) && settled() && Stay.lodger(v) != null && Stay.lodger(v).room != null && !Stay.lodger(v).crossing(),
            home = v -> !SleepManager.isAsleep(v) && settled();
        Consumer<ServerPlayerEntity> card = v -> {
            walk(false);
            v.getInventory().clear();
            v.getInventory().insertStack(HotelTests.vial(20));
            Dreamrift.LOG.info("SEAM the card lies under the pillow: " + Hotel.underPillow(v, bed, new ItemStack(HotelItems.CARD)));
            sleep.accept(v);
        };
        Consumer<ServerPlayerEntity> room = v -> {
            walk(false);
            HotelTests.put(hands(v), "bedroom_twin");
        }, nothing = v -> walk(false);
        // by the lone door
        stage.add("h0_dream", 20, false, v -> {
            DreamerState.of(v).rank = Dreamer.RANK_WALKER;
            sleep.accept(v);
        }, v -> SleepManager.isDreaming(v) && settled() && Hotel.entry(v.getUuid()) != null);
        stage.add("h1_before", 30, false, v -> {
            BlockPos d = Hotel.entry(v.getUuid());
            Direction way = v.getServerWorld().getBlockState(d).get(DoorBlock.FACING);
            // (only the one cell before it is sure to have ground)
            v.teleport(v.getServerWorld(), d.getX() + 0.5 - way.getOffsetX() * 1.25, d.getY(), d.getZ() + 0.5 - way.getOffsetZ() * 1.25, way.asRotation(), 2.0F);
            Hotel.touchEntry(v, d, (HotelDoorBlock.Entity)v.getServerWorld().getBlockEntity(d));
        }, v -> v.getWorld().getBlockState(Hotel.entry(v.getUuid())).get(DoorBlock.OPEN));
        stage.add("h1_door", 70, true, v -> walk(true), at);
        // the bill is asked for at once, in the lobby
        stage.add("h1_wait", 30, false, nothing, inside);
        stage.add("h2_out", 130, true, SleepManager::tryWake, at);
        // on the card
        stage.add("h3_home", 10, false, nothing, home);
        stage.add("h3_card", 130, true, card, at);
        // through the curtain of the lobby, on foot
        stage.add("h3_wait", 5, false, nothing, inside);
        stage.add("h3_before", 20, false, v -> {
            Room.Place out = Stay.lodger(v).stay.anchor(0).spot("curtain_out");
            Folds.to(v, Vec3d.ofBottomCenter(out.pos()).add(0.0, 0.0, -2.4), 0.0F);
        }, at);
        stage.add("h4_curtain", 44, true, v -> walk(true), at);
        // out of a room: under the dust sheet, back to an earlier number
        stage.add("h4_wait", 5, false, nothing, inside);
        stage.add("h4_room", 30, false, room, inside);
        stage.add("h5_sheet", 60, true, v -> {
            Lodger l = Stay.lodger(v);
            l.stay.back(l, 1, HotelNet.SHEET, "cart", null);
        }, at);
        // by the lift, to a landing
        stage.add("h5_wait", 5, false, nothing, inside);
        stage.add("h6_lift", 90, true, v -> {
            Lodger l = Stay.lodger(v);
            Room there = l.stay.anchor(20);
            Room.Place out = there.spot("lift_out");
            l.stay.carry(l, there, out.floor(), out.facing().asRotation(), HotelNet.DARK, 44, () -> l.number = 20);
        }, at);
        // out of a room by one's own will
        stage.add("h6_wait", 5, false, nothing, inside);
        stage.add("h6_room", 30, false, room, inside);
        stage.add("h7_evicted", 130, true, v -> {
            SleepManager.tryWake(v);
            SleepManager.tryWake(v);
        }, at);
        // and by death
        stage.add("h7_wait", 10, false, nothing, home);
        stage.add("h7_card", 5, false, card, inside);
        stage.add("h7_room", 30, false, room, inside);
        stage.add("h8_death", 80, true, v -> v.damage(v.getDamageSources().generic(), 1000.0F), at);
        // and by the hand of the waking world, in the middle of a passage
        stage.add("h8_wait", 10, false, nothing, home);
        stage.add("h8_card", 5, false, card, inside);
        stage.add("h8_room", 30, false, room, inside);
        stage.add("h9_struck", 70, true, v -> {
            Lodger l = Stay.lodger(v);
            l.stay.back(l, 1, HotelNet.SHEET, "cart", null);
            struck = 8;
        }, at);
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (struck > 0 && --struck == 0) {
                ServerPlayerEntity v = server.getPlayerManager().getPlayerList().get(0);
                SleepManager.wake(v, SleepManager.Wake.DAMAGE, 1.0F, v.getDamageSources().generic());
            }
        });
    }

    private static int struck;
}
