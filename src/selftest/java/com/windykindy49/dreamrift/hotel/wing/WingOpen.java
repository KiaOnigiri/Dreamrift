package com.windykindy49.dreamrift.hotel.wing;

import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.entity.HotelCatEntity;
import com.windykindy49.dreamrift.plane.PlaneField;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** What the sittings of the hotel, and the pictures, have to know of the wing: a bot that goes through its rooms by their rules minds what is untrue in them besides. */
public final class WingOpen {
    private static ThirteenCat cat;
    private static RevolvingDoor door;

    private WingOpen() {
    }

    /** Whether one has to stand still in this room for now. */
    public static boolean still(Room r) {
        for (Twist t : r.twists) {
            if (t instanceof Twists.Waltz w && !w.plays()) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------ for pictures

    /** Whether the door that is not there has come. */
    public static boolean last(Room r) {
        return r.kind instanceof LastRoom k && k.open();
    }

    /** Has the clock of a room strike so many times. */
    public static void strike(Room r, int times) {
        for (Twist t : r.twists) {
            for (int i = 0; t instanceof Twists.Clock c && c.struck() < times && i < 60000; i++) {
                c.tick();
            }
        }
    }

    public static void pull(World w, BlockPos d) {
        ChainEntity.pull(w, d);
    }

    public static List<ItemStack> windows() {
        return ViewEntity.both();
    }

    /** The cat with the number thirteen, sitting there. */
    public static void cat(ServerPlayerEntity p, Vec3d at) {
        cat = ThirteenCat.come(p, com.windykindy49.dreamrift.hotel.HotelGuest.of(p).raw());
        cat.refreshPositionAndAngles(at.x, at.y, at.z, 200.0F, 0.0F);
        cat.setAiDisabled(true);
        cat.state(HotelCatEntity.SITS);
    }

    /** He sleeps there, as he does when whoever he belongs to is asleep. */
    public static void lie(Vec3d at) {
        cat.setNoGravity(true);
        cat.refreshPositionAndAngles(at.x, at.y, at.z, 180.0F, 0.0F);
        cat.interact(cat.whose(), net.minecraft.util.Hand.MAIN_HAND);
        cat.state(HotelCatEntity.SLEEPS);
    }

    public static void gone() {
        ThirteenCat.loaded().forEach(net.minecraft.entity.Entity::discard);
    }

    /** A place on a stream of the plane that is wide enough for a door, not far from here; null if there is none. */
    public static int[] stream(int x, int z) {
        // (as wide as can be had: some rivers are broader than others)
        for (int wide = 5; wide >= 3; wide--) {
            for (int r = 0; r < 900; r += 4) {
                int n = Math.max(12, r / 3);
                for (int i = 0; i < n; i++) {
                    double a = Math.PI * 2.0 * i / n;
                    int sx = (int)Math.floor(x + Math.cos(a) * r), sz = (int)Math.floor(z + Math.sin(a) * r);
                    boolean all = PlaneField.stream(sx, sz);
                    for (int dx = -wide; dx <= wide && all; dx++) {
                        for (int dz = -wide; dz <= wide && all; dz++) {
                            all = PlaneField.stream(sx + dx, sz + dz);
                        }
                    }
                    if (all) {
                        return new int[]{sx, sz};
                    }
                }
            }
        }
        return null;
    }

    public static void toRiver(ServerPlayerEntity p) {
        int[] at = stream(p.getBlockX(), p.getBlockZ());
        if (at != null) {
            p.getAbilities().flying = true;
            p.sendAbilitiesUpdate();
            p.networkHandler.requestTeleport(at[0] + 0.5, p.getY() + 12.0, at[1] + 0.5, 0.0F, 30.0F);
        }
    }

    public static void down(ServerPlayerEntity p) {
        BlockPos top = p.getWorld().getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, p.getBlockPos());
        p.networkHandler.requestTeleport(p.getX(), top.getY() + 0.1, p.getZ(), 0.0F, 0.0F);
    }

    public static void rise(ServerPlayerEntity p) {
        door = RevolvingDoor.rise(p);
    }

    public static boolean risen() {
        return door != null;
    }

    public static Vec3d door(ServerPlayerEntity p) {
        return door == null || door.isRemoved() ? null : door.getPos();
    }
}
