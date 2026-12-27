package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.hotel.DevHotelShots.Y;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.add;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.look;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.seen;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.viewer;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.strange.Strange;
import com.windykindy49.dreamrift.guard.strange.StrangeDoor;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemConvertible;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/** Pictures of the guards that are found: the door to nowhere (names begin with s5_), each of them beside things of the game itself. */
final class DevStrangeShots {
    private static ServerWorld w;
    private static final BlockPos DOOR = new BlockPos(0, Y, 0), OTHER = new BlockPos(34, Y, 0);

    private DevStrangeShots() {
    }

    private static void set(int x, int y, int z, BlockState s) {
        w.setBlockState(new BlockPos(x, Y + y, z), s, 2);
    }

    /** Bare grass under a sky of its own, by day or by night. */
    private static void stage(long hour) {
        w = viewer.getServer().getOverworld();
        viewer.changeGameMode(GameMode.CREATIVE);
        viewer.getAbilities().flying = true;
        viewer.sendAbilitiesUpdate();
        w.setTimeOfDay(hour);
        w.getEntitiesByClass(Entity.class, new Box(-40, Y - 30, -40, 60, Y + 60, 40), e -> e != viewer).forEach(Entity::discard);
        for (BlockPos q : BlockPos.iterate(-14, Y - 2, -14, 38, Y + 10, 14)) {
            BlockState to = q.getY() == Y - 1 ? Blocks.GRASS_BLOCK.getDefaultState() : q.getY() == Y - 2 ? Blocks.DIRT.getDefaultState() : Blocks.AIR.getDefaultState();
            if (w.getBlockState(q) != to) {
                w.setBlockState(q, to, 2 | Block.SKIP_DROPS | Block.FORCE_STATE);
            }
        }
    }

    private static void eye(double x, double y, double z, double tx, double ty, double tz) {
        look(w, new Vec3d(x, Y + y, z), new Vec3d(tx, Y + ty, tz));
    }

    private static <T extends MobEntity> T put(EntityType<T> type, double x, double z, float yaw) {
        T e = type.create(w);
        e.refreshPositionAndAngles(x, Y, z, yaw, 0.0F);
        e.setAiDisabled(true);
        e.setPersistent();
        e.bodyYaw = e.prevBodyYaw = e.headYaw = e.prevHeadYaw = yaw;
        w.spawnEntity(e);
        return e;
    }

    /** A door of the game itself, shut, looking the same way. */
    private static void door(int x, int z, Block b) {
        BlockState s = b.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.NORTH);
        set(x, 0, z, s);
        set(x, 1, z, s.with(Properties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
    }

    private static Block ours(String id) {
        return Registries.BLOCK.get(Dreamrift.id(id));
    }

    private static void pair() {
        StrangeDoor.hang(w, DOOR, Direction.SOUTH, viewer.getUuid());
        StrangeDoor.hang(w, OTHER, Direction.SOUTH, viewer.getUuid());
    }

    static void views() {
        // ---- the door beside others
        add("s5_row", 60, () -> {
            stage(5000L);
            pair();
            door(-6, 0, Blocks.OAK_DOOR);
            door(-4, 0, Blocks.DARK_OAK_DOOR);
            door(-2, 0, ours("hotel_door_mahogany"));
            StrangeDoor.hang(w, new BlockPos(2, Y, 0), Direction.SOUTH, viewer.getUuid());
            door(4, 0, ours("hotel_door_navy"));
            door(6, 0, Blocks.MANGROVE_DOOR);
            door(8, 0, Blocks.CRIMSON_DOOR);
            eye(1.5, 1.4, 6.6, 1.5, 1.0, 0.5);
        });
        add("s5_day", 60, () -> {
            stage(5000L);
            pair();
            eye(2.4, 1.5, 3.4, 0.5, 0.95, 0.5);
        });
        add("s5_day_back", 14, () -> eye(-1.4, 1.5, -2.6, 0.5, 0.95, 0.5));
        add("s5_night", 40, () -> {
            stage(18000L);
            pair();
            eye(2.4, 1.5, 3.4, 0.5, 0.95, 0.5);
        });
        add("s5_knock", 9, () -> {
            StrangeDoor.knocks(w, DOOR);
            eye(1.6, 1.3, 2.9, 0.5, 0.7, 0.5);
        });
        add("s5_open_front", 9, () -> {
            eye(0.5, 1.62, 3.4, 0.5, 1.0, 0.5);
            StrangeDoor.opens(w, DOOR, false);
        });
        add("s5_open_far", 40, () -> eye(0.8, 1.62, 7.5, 0.5, 1.0, 0.5));
        add("s5_open_far2", 9, () -> StrangeDoor.opens(w, DOOR, false));
        add("s5_wait", 40, () -> eye(2.2, 1.62, 3.0, 0.5, 1.0, 0.5));
        add("s5_open_side", 9, () -> StrangeDoor.opens(w, DOOR, false));
        add("s5_wait2", 40, () -> eye(-1.4, 1.62, -2.6, 0.5, 1.0, 0.5));
        add("s5_open_behind", 9, () -> StrangeDoor.opens(w, DOOR, false));
        add("s5_wait3", 40, () -> eye(2.2, 2.2, 3.4, 0.5, 1.0, 0.8));
        add("s5_guest", 9, () -> {
            put(EntityType.ZOMBIE, 0.5, 1.45, 180.0F);
            StrangeDoor.opens(w, DOOR, false);
        });
        add("s5_moving", 4, () -> StrangeDoor.opens(w, DOOR, false));
        add("s5_locked", 40, () -> {
            stage(18000L);
            pair();
            StrangeDoor.lock(w, DOOR, 4000);
            eye(2.4, 1.5, 3.4, 0.5, 0.95, 0.5);
        });
        add("s5_open_day", 60, () -> {
            stage(5000L);
            pair();
            eye(1.5, 1.62, 3.4, 0.5, 1.0, 0.5);
        });
        add("s5_open_day2", 9, () -> StrangeDoor.opens(w, DOOR, false));
        // ---- in a pocket and in the book
        seen("s5_hand", 40, () -> {
            stage(5000L);
            pocket(new ItemStack(Strange.NOWHERE_DOOR_ITEM, 2), Items.OAK_DOOR, Items.DARK_OAK_DOOR, Items.MANGROVE_DOOR, ours("hotel_door_navy"), Items.WARPED_DOOR);
            eye(0.5, 1.62, 6.5, 0.5, 1.4, 0.5);
        });
        for (int k = 0; k < 3; k++) {
            int spread = k;
            seen("s5_book_" + k, 40, () -> DevHotelShots.Seen.book("guard_door", spread));
        }
    }

    private static void pocket(ItemStack first, ItemConvertible... others) {
        viewer.changeGameMode(GameMode.SURVIVAL);
        viewer.getInventory().clear();
        viewer.getInventory().setStack(0, first);
        for (int i = 0; i < others.length; i++) {
            viewer.getInventory().setStack(1 + i, new ItemStack(others[i]));
        }
        viewer.getInventory().selectedSlot = 0;
        viewer.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(0));
    }
}
