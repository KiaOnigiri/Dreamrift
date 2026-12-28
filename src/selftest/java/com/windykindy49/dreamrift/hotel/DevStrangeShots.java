package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.hotel.DevHotelShots.Y;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.add;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.look;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.seen;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.viewer;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.strange.Strange;
import com.windykindy49.dreamrift.guard.strange.StrangeDoor;
import com.windykindy49.dreamrift.guard.strange.StrangeRug;
import com.windykindy49.dreamrift.guard.strange.StrangeStraw;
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

/** Pictures of the guards that are found: the door to nowhere (names begin with s5_), the hungry rug (s6_) and the scarecrow (s7_), each of them beside things of the game itself. */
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
        rugs();
        straws();
    }

    private static final BlockPos RUG = new BlockPos(0, Y, 0);

    private static void rug(BlockPos at, Direction facing) {
        StrangeRug.lay(w, at, facing, viewer.getUuid());
    }

    /** Somebody steps on it: one of the game itself, of their own will. */
    private static <T extends MobEntity> T treads(EntityType<T> type) {
        T e = type.create(w);
        e.refreshPositionAndAngles(0.5, Y + 0.07, 0.5, 0.0F, 0.0F);
        e.setPersistent();
        e.bodyYaw = e.prevBodyYaw = e.headYaw = e.prevHeadYaw = 0.0F;
        w.spawnEntity(e);
        return e;
    }

    private static void rugs() {
        // ---- the rug beside carpets, on a floor and on grass
        add("s6_row", 60, () -> {
            stage(5000L);
            for (int x = -8; x <= 9; x++) {
                for (int z = -4; z <= 3; z++) {
                    set(x, -1, z, Blocks.SPRUCE_PLANKS.getDefaultState());
                }
            }
            Block[] row = {Blocks.RED_CARPET, Blocks.HAY_BLOCK, Blocks.WHITE_CARPET, Blocks.BOOKSHELF, Blocks.CYAN_CARPET, Blocks.LOOM};
            for (int i = 0; i < row.length; i++) {
                set(-6 + i * 2 + (i >= 3 ? 2 : 0), 0, 0, row[i].getDefaultState());
            }
            rug(RUG, Direction.SOUTH);
            rug(new BlockPos(2, Y, 0), Direction.EAST);
            eye(1.0, 3.2, 5.2, 1.0, 0.0, 0.3);
        });
        add("s6_close", 14, () -> eye(0.5, 1.5, 2.1, 0.5, 0.0, 0.4));
        add("s6_low", 14, () -> eye(-0.9, 0.45, 1.9, 0.7, 0.05, 0.3));
        add("s6_door", 30, () -> {
            for (int x = -2; x <= 3; x++) {
                for (int y = 0; y < 4; y++) {
                    set(x, y, -1, (x == 0 && y < 2 ? Blocks.AIR : Blocks.SPRUCE_PLANKS).getDefaultState());
                }
            }
            door(0, -1, Blocks.SPRUCE_DOOR);
            set(2, 0, 0, Blocks.AIR.getDefaultState());
            set(2, 0, 0, Blocks.POTTED_FERN.getDefaultState());
            eye(2.6, 1.9, 4.2, 0.6, 0.8, 0.0);
        });
        // ---- with somebody in it
        add("s6_rolls", 3, () -> {
            stage(5000L);
            rug(RUG, Direction.SOUTH);
            eye(1.7, 1.7, 3.4, 0.5, 0.9, 0.5);
            treads(EntityType.ZOMBIE);
        });
        add("s6_holds", 20, () -> eye(1.7, 1.7, 3.4, 0.5, 0.9, 0.5));
        add("s6_holds_back", 12, () -> eye(-0.9, 1.7, -2.2, 0.5, 0.9, 0.5));
        add("s6_holds_top", 12, () -> eye(1.2, 3.1, 1.9, 0.5, 1.0, 0.5));
        add("s6_villager", 14, () -> {
            stage(5000L);
            rug(RUG, Direction.SOUTH);
            eye(1.7, 1.7, 3.4, 0.5, 0.9, 0.5);
            treads(EntityType.VILLAGER);
        });
        add("s6_spider", 14, () -> {
            stage(5000L);
            rug(RUG, Direction.SOUTH);
            eye(2.0, 1.9, 3.7, 0.5, 0.5, 0.5);
            treads(EntityType.SPIDER);
        });
        add("s6_chicken", 14, () -> {
            stage(5000L);
            rug(RUG, Direction.SOUTH);
            eye(1.5, 1.3, 2.5, 0.5, 0.3, 0.5);
            treads(EntityType.CHICKEN);
        });
        add("s6_golem", 14, () -> {
            stage(5000L);
            rug(RUG, Direction.SOUTH);
            eye(2.4, 2.0, 4.6, 0.5, 1.2, 0.5);
            treads(EntityType.IRON_GOLEM);
        });
        // ---- and after that
        add("s6_full", 30, () -> {
            stage(5000L);
            rug(RUG, Direction.SOUTH);
            StrangeRug.sated(w, RUG, 590);
            eye(1.4, 1.2, 2.3, 0.5, 0.1, 0.5);
        });
        add("s6_full_side", 25, () -> eye(-0.6, 0.6, 1.9, 0.5, 0.1, 0.5));
        add("s6_night", 40, () -> {
            stage(18000L);
            rug(RUG, Direction.SOUTH);
            eye(1.7, 1.7, 3.4, 0.5, 0.9, 0.5);
            treads(EntityType.ZOMBIE);
        });
        // ---- in a pocket and in the book
        seen("s6_hand", 40, () -> {
            stage(5000L);
            pocket(new ItemStack(Strange.HUNGRY_RUG_ITEM), Items.RED_CARPET, Items.WHITE_CARPET, Items.HAY_BLOCK, Items.LOOM, ours("hotel_runner_red").asItem());
            eye(0.5, 1.62, 6.5, 0.5, 1.4, 0.5);
        });
        for (int k = 0; k < 3; k++) {
            int spread = k;
            seen("s6_book_" + k, 40, () -> DevHotelShots.Seen.book("guard_rug", spread));
        }
    }

    private static final BlockPos POLE = new BlockPos(0, Y, 0);

    private static void straw(int pose, float head) {
        StrangeStraw.stand(w, POLE, Direction.SOUTH, viewer.getUuid());
        StrangeStraw.rests(w, POLE, pose, head);
    }

    private static void straws() {
        // ---- the scarecrow in a field, beside what the game has of that kind
        add("s7_row", 60, () -> {
            stage(5000L);
            straw(0, 0.0F);
            set(-3, 0, 0, Blocks.CARVED_PUMPKIN.getDefaultState());
            set(-5, 0, 0, Blocks.HAY_BLOCK.getDefaultState());
            for (int y = 0; y < 2; y++) {
                set(3, y, 0, Blocks.SPRUCE_FENCE.getDefaultState());
            }
            put(EntityType.VILLAGER, -1.7, 1.0, 0.0F);
            put(EntityType.ZOMBIE, 2.4, 1.0, 0.0F);
            put(EntityType.WITCH, 5.2, 0.5, 0.0F);
            eye(0.8, 1.7, 6.4, 0.8, 1.2, 0.5);
        });
        add("s7_close", 14, () -> eye(1.4, 1.9, 2.6, 0.5, 1.4, 0.5));
        add("s7_side", 14, () -> eye(3.2, 1.9, 0.9, 0.5, 1.3, 0.5));
        add("s7_back", 14, () -> eye(-0.7, 1.9, -2.6, 0.5, 1.3, 0.5));
        add("s7_field", 60, () -> {
            stage(23500L);
            field();
            straw(1, 30.0F);
            eye(3.4, 1.7, 6.5, 0.2, 1.1, 0.0);
        });
        add("s7_field_bare", 16, () -> {
            StrangeStraw.goes(w, POLE, new Vec3d(3.5, Y, 3.0), 20.0F, 5, true);
            eye(1.0, 1.7, 8.0, 1.6, 1.0, 1.0);
        });
        for (int k = 0; k < 4; k++) {
            int pose = k;
            add("s7_rest" + k, 10, () -> {
                straw(pose, new float[]{0, -25, 0, 45}[pose]);
                eye(1.6, 1.8, 3.6, 0.5, 1.3, 0.5);
            });
        }
        add("s7_goes", 40, () -> {
            stage(18000L);
            for (int k = 0; k < 4; k++) {
                BlockPos at = new BlockPos(-6 + 4 * k, Y, -4);
                StrangeStraw.stand(w, at, Direction.SOUTH, viewer.getUuid());
                StrangeStraw.goes(w, at, new Vec3d(-3.0 + 2.3 * k, Y, 0.5), 0.0F, 4 + k, k % 2 == 0);
            }
            w.setBlockState(new BlockPos(0, Y + 5, 3), Blocks.LIGHT.getDefaultState(), 2);
            eye(0.6, 1.8, 6.0, 0.6, 1.0, 0.0);
        });
        add("s7_goes_near", 12, () -> eye(-1.4, 1.7, 3.4, -2.6, 1.2, 0.5));
        // ---- in a pocket and in the book
        seen("s7_hand", 40, () -> {
            stage(5000L);
            pocket(new ItemStack(Strange.SCARECROW_ITEM), Items.ARMOR_STAND, Items.CARVED_PUMPKIN, Items.WHEAT, Items.LEATHER_CHESTPLATE, Items.HAY_BLOCK);
            eye(0.5, 1.62, 6.5, 0.5, 1.4, 0.5);
        });
        for (int k = 0; k < 3; k++) {
            int spread = k;
            seen("s7_book_" + k, 40, () -> DevHotelShots.Seen.book("guard_scarecrow", spread));
        }
    }

    /** Wheat in rows, some of it ripe. */
    private static void field() {
        for (int x = -6; x <= 7; x++) {
            for (int z = -6; z <= 4; z++) {
                if (z == -1 || x == 1 && z > -1) {
                    continue;
                }
                set(x, -1, z, Blocks.FARMLAND.getDefaultState().with(Properties.MOISTURE, 7));
                set(x, 0, z, Blocks.WHEAT.getDefaultState().with(Properties.AGE_7, z < 1 ? 7 : 4 + (x * 7 + z) % 3 & 7));
            }
        }
        set(0, -1, 0, Blocks.GRASS_BLOCK.getDefaultState());
        set(0, 0, 0, Blocks.AIR.getDefaultState());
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
