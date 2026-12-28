package com.windykindy49.dreamrift.hotel.own;

import com.windykindy49.dreamrift.hotel.HotelBot;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelOpen;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** What the sittings of the wing, and the pictures, have to know of a number of one's own. */
public final class OwnOpen {
    private OwnOpen() {
    }

    /** What the Porter says to a number: 0 there is none, 1 it is free, 2 it is taken, 3 it is yours. */
    public static int says(ServerPlayerEntity p, int number) {
        int how = OwnDesk.says(p, number);
        return how == OwnDesk.NONE ? 0 : how == OwnDesk.FREE ? 1 : how == OwnDesk.TAKEN ? 2 : 3;
    }

    // ------------------------------------------------------------------------------------------------ for pictures

    /** The number of this player; one is given to them if they have none. */
    public static Suite give(ServerPlayerEntity p, int number) {
        Suite s = OwnState.of(p.getServer()).of(p.getUuid());
        return s != null ? s : OwnDesk.give(p, number);
    }

    public static void hang(ServerPlayerEntity p, Suite s, BlockPos door, Direction side, boolean settled) {
        Own.hang(p, p.getServerWorld(), door, side, OwnThings.made(OwnThings.PLATE, s, 0));
        s.doors.forEach(h -> h.settled = settled);
        Own.lodged(s);
    }

    /** Its key is put into the hand, and turned in this door. */
    public static void turn(ServerPlayerEntity p, Suite s, BlockPos door, Direction side) {
        ItemStack key = OwnThings.made(OwnThings.KEY, s, s.key);
        p.setStackInHand(Hand.MAIN_HAND, key);
        p.interactionManager.interactBlock(p, p.getServerWorld(), key, Hand.MAIN_HAND, new BlockHitResult(door.toCenterPos(), side, door, false));
    }

    /** The door is tried from within: it leads to where they came from. */
    public static void within(ServerPlayerEntity p, Suite s) {
        Suite.Visit v = Own.visit(p, s);
        Gate.ask(Own.byVisit(p.getServer(), s, v), v.in, p, true, false);
    }

    /** Its first door is nobody's any more. */
    public static void unhang(ServerPlayerEntity p, Suite s) {
        if (!s.doors.isEmpty()) {
            Own.unhang(p.getServer(), s, s.doors.get(0), p);
        }
    }

    public static boolean open(Suite s) {
        return Gate.of(s) != null && Gate.of(s).open;
    }

    public static void shut(Suite s) {
        if (Gate.of(s) != null) {
            Gate.of(s).close(true);
        }
    }

    /** Has it made as large as this. */
    public static void size(Suite s, int size, String decor) {
        if (decor != null) {
            s.decor = decor;
            if (s.laid < 0) {
                // (they have only just begun, and in other colours)
                Own.FITTING.remove(s.slot);
            }
        }
        s.size = size;
        Own.fit(s);
    }

    public static boolean fitted(Suite s) {
        return s.laid == s.size && Own.fitted(s);
    }

    /** Somebody comes in by the first of its doors. */
    public static void enter(ServerPlayerEntity p, Suite s) {
        Suite.Hung h = s.doors.get(0);
        ServerWorld w = p.getServer().getOverworld();
        BlockState st = w.getBlockState(h.pos);
        Own.in(p, new Own.Place(s, h, w, h.pos, Own.Kind.TRUE), h.side.getOpposite(), s.entry(Own.world(p.getServer())), 0.0F);
        Gate.wear(Own.world(p.getServer()), s.door(), st.getBlock() instanceof DoorBlock ? st : net.minecraft.block.Blocks.OAK_DOOR.getDefaultState(), h.side.getOpposite(), s, false);
    }

    /** Whoever this is, they are out of it again. */
    public static void leave(ServerPlayerEntity p, Suite s) {
        Suite.Visit v = Own.visit(p, s);
        if (v != null) {
            Own.go(p.getServer(), s, v, Own.Why.DAWN);
        }
    }

    /** Rain, or stars, before its windows. */
    public static void sky(ServerPlayerEntity p, Suite s, boolean rain) {
        s.skyNight = Own.nightOf(p.getServer());
        s.sky = rain ? HotelNet.RAIN : HotelNet.STARS;
        OwnNet.sky(p, s.sky, Math.max(0, s.laid));
    }

    /** Somebody else is inside, who has come by its first door. */
    public static void lodge(Suite s, ServerPlayerEntity somebody) {
        Suite.Hung h = s.doors.get(0);
        s.awake.put(somebody.getUuid(), new Suite.Visit(somebody.getUuid(), h.world, h.pos, h.side.getOpposite(), false, h));
        SleepThere.put(somebody, s);
        Own.lodged(s);
    }

    /** (they stand there without having gone there) */
    private static final class SleepThere {
        static void put(ServerPlayerEntity p, Suite s) {
            Vec3d at = Vec3d.ofBottomCenter(s.door().add(2, 0, 4));
            com.windykindy49.dreamrift.core.SleepManager.move(p, Own.world(p.getServer()), at.x, at.y, at.z, 180.0F, 0.0F);
        }
    }

    public static HotelBot guest(String name) {
        return HotelOpen.guest(name, false);
    }
}
