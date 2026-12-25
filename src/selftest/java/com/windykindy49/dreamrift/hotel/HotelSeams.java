package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.hotel.block.HotelDoorBlock;
import java.util.function.Consumer;
import net.minecraft.block.DoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The ways into the hotel, out of it and about in it, to be looked at frame after frame (see DevSeam; -Ddreamrift.seam.only=h). Never shipped. */
public final class HotelSeams {
    /** Where the scenes are put down one after another. */
    public interface Stage {
        void add(String name, int lasts, boolean shot, Consumer<ServerPlayerEntity> act);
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

    /** {@code bed} is the head of a bed with a headboard, {@code sleep} lies down in it. */
    public static void scenes(Stage stage, BlockPos bed, Consumer<ServerPlayerEntity> sleep) {
        Consumer<ServerPlayerEntity> card = v -> {
            walk(false);
            v.getInventory().clear();
            v.getInventory().insertStack(HotelTests.vial(20));
            ItemStack stack = new ItemStack(HotelItems.CARD);
            Dreamrift.LOG.info("SEAM the card lies under the pillow: " + Hotel.underPillow(v, bed, stack));
            sleep.accept(v);
        };
        Consumer<ServerPlayerEntity> room = v -> {
            walk(false);
            HotelTests.put(hands(v), "bedroom_twin");
        };
        // by the lone door
        stage.add("h0_dream", 260, false, v -> {
            DreamerState.of(v).rank = Dreamer.RANK_WALKER;
            sleep.accept(v);
        });
        stage.add("h0_before", 50, false, v -> {
            BlockPos d = Hotel.entry(v.getUuid());
            Direction way = v.getServerWorld().getBlockState(d).get(DoorBlock.FACING);
            v.teleport(v.getServerWorld(), d.getX() + 0.5 - way.getOffsetX() * 2.3, d.getY(), d.getZ() + 0.5 - way.getOffsetZ() * 2.3, way.asRotation(), 2.0F);
            Hotel.touchEntry(v, d, (HotelDoorBlock.Entity)v.getServerWorld().getBlockEntity(d));
        });
        stage.add("h1_door", 90, true, v -> walk(true));
        // the bill is asked for at once, in the lobby
        stage.add("h1_wait", 60, false, v -> walk(false));
        stage.add("h2_out", 160, true, SleepManager::tryWake);
        // on the card
        stage.add("h3_card", 200, true, card);
        // through the curtain of the lobby, on foot
        stage.add("h3_before", 40, false, v -> {
            Room.Place out = Stay.lodger(v).stay.anchor(0).spot("curtain_out");
            Folds.to(v, Vec3d.ofBottomCenter(out.pos()).add(0.0, 0.0, -2.4), 0.0F);
        });
        stage.add("h4_curtain", 50, true, v -> walk(true));
        // out of a room: under the dust sheet, back to an earlier number
        stage.add("h4_room", 60, false, room);
        stage.add("h5_sheet", 70, true, v -> {
            Lodger l = Stay.lodger(v);
            l.stay.back(l, 1, HotelNet.SHEET, "cart", null);
        });
        // by the lift, to a landing
        stage.add("h6_lift", 100, true, v -> {
            Lodger l = Stay.lodger(v);
            Room there = l.stay.anchor(20);
            Room.Place out = there.spot("lift_out");
            l.stay.carry(l, there, out.floor(), out.facing().asRotation(), HotelNet.DARK, 44, () -> l.number = 20);
        });
        // out of a room by one's own will
        stage.add("h6_room", 60, false, room);
        stage.add("h7_evicted", 160, true, v -> {
            SleepManager.tryWake(v);
            SleepManager.tryWake(v);
        });
        // and by death
        stage.add("h7_card", 200, false, card);
        stage.add("h7_room", 60, false, room);
        stage.add("h8_death", 90, true, v -> v.damage(v.getDamageSources().generic(), 1000.0F));
        // and by the hand of the waking world, in the middle of a passage
        stage.add("h8_card", 200, false, card);
        stage.add("h8_room", 60, false, room);
        stage.add("h9_struck", 90, true, v -> {
            Lodger l = Stay.lodger(v);
            l.stay.back(l, 1, HotelNet.SHEET, "cart", null);
            v.getServer().execute(() -> SleepManager.wake(v, SleepManager.Wake.DAMAGE, 1.0F, v.getDamageSources().generic()));
        });
    }
}
