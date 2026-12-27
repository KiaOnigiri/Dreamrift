package com.windykindy49.dreamrift.hotel;

import static com.windykindy49.dreamrift.hotel.DevHotelShots.Y;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.add;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.look;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.seen;
import static com.windykindy49.dreamrift.hotel.DevHotelShots.viewer;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Snapshot;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.guard.watch.HollowGuardEntity;
import com.windykindy49.dreamrift.guard.watch.StoneOwlBlock;
import com.windykindy49.dreamrift.guard.watch.StoneOwlBlockEntity;
import com.windykindy49.dreamrift.guard.watch.Watch;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.SlabType;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.EulerAngle;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/** Pictures of those who stand watch: the owl on all it can sit on, and the hollow guard from the lighting of its candle to the end of it. Names begin with g_. */
final class DevWatchShots {
    private static ServerWorld w;

    private DevWatchShots() {
    }

    private static void set(int x, int y, int z, BlockState s) {
        w.setBlockState(new BlockPos(x, Y + y, z), s, 2);
    }

    /** Bare grass under a sky of its own, by day or by night. */
    private static void stage(long hour) {
        w = viewer.getServer().getOverworld();
        up();
        HollowGuardEntity.held = -1.0F;
        w.setTimeOfDay(hour);
        w.getEntitiesByClass(Entity.class, new Box(-40, Y - 30, -40, 40, Y + 60, 40), e -> e != viewer && !(e instanceof HollowGuardEntity)).forEach(Entity::discard);
        w.getEntitiesByClass(HollowGuardEntity.class, new Box(-40, Y - 30, -40, 40, Y + 60, 40), e -> true).forEach(Entity::discard);
        w.getEntitiesByClass(ArmorStandEntity.class, new Box(-40, Y - 30, -40, 40, Y + 60, 40), e -> true).forEach(Entity::discard);
        for (BlockPos q : BlockPos.iterate(-14, Y - 2, -14, 14, Y + 10, 14)) {
            w.setBlockState(q, q.getY() == Y - 1 ? Blocks.GRASS_BLOCK.getDefaultState() : q.getY() == Y - 2 ? Blocks.DIRT.getDefaultState() : Blocks.AIR.getDefaultState(), 2 | net.minecraft.block.Block.SKIP_DROPS | net.minecraft.block.Block.FORCE_STATE);
        }
    }

    /** In the air, and somebody to guard all the same: a guard takes no notice of whoever only looks on. */
    private static void up() {
        viewer.changeGameMode(GameMode.CREATIVE);
        viewer.getAbilities().flying = true;
        viewer.sendAbilitiesUpdate();
    }

    private static void owl(int x, int y, int z, int turned, boolean strangers) {
        set(x, y, z, Watch.STONE_OWL.getDefaultState().with(StoneOwlBlock.ROTATION, turned).with(StoneOwlBlock.STRANGERS, strangers));
        if (w.getBlockEntity(new BlockPos(x, Y + y, z)) instanceof StoneOwlBlockEntity o) {
            o.setOwner(viewer.getUuid());
        }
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

    private static ItemStack[] suit(Item main, Item off, Item head, Item chest, Item legs, Item feet) {
        return new ItemStack[]{new ItemStack(main), new ItemStack(off), new ItemStack(feet), new ItemStack(legs), new ItemStack(chest), new ItemStack(head)};
    }

    private static final Item N = Items.AIR;

    private static ItemStack[] iron(Item main, Item off) {
        return suit(main, off, Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
    }

    private static ArmorStandEntity stand(double x, double z, float yaw, ItemStack[] on) {
        ArmorStandEntity s = EntityType.ARMOR_STAND.create(w);
        s.refreshPositionAndAngles(x, Y, z, yaw, 0.0F);
        for (EquipmentSlot e : EquipmentSlot.values()) {
            s.equipStack(e, on[e.ordinal()]);
        }
        w.spawnEntity(s);
        return s;
    }

    /** One raised, at once. */
    private static HollowGuardEntity guard(double x, double z, float yaw, ItemStack[] on) {
        return guard(stand(x, z, yaw, on));
    }

    private static HollowGuardEntity guard(ArmorStandEntity s) {
        Vec3d at = s.getPos();
        viewer.getInventory().selectedSlot = 0;
        viewer.getInventory().setStack(0, new ItemStack(Watch.WATCH_CANDLE));
        com.windykindy49.dreamrift.guard.watch.WatchDoor.raise(viewer, s);
        viewer.getInventory().setStack(0, ItemStack.EMPTY);
        return w.getEntitiesByClass(HollowGuardEntity.class, Box.of(at, 1.0, 4.0, 1.0), e -> !e.isRemoved()).stream().findFirst().orElseThrow();
    }

    private static void eye(double x, double y, double z, double tx, double ty, double tz) {
        look(w, new Vec3d(x, Y + y, z), new Vec3d(tx, Y + ty, tz));
    }

    /** A house by night with a yard: somebody sleeps in it, and somebody stands watch. */
    private static void house() {
        for (int x = -4; x <= 4; x++) {
            for (int z = 3; z <= 9; z++) {
                boolean edge = x == -4 || x == 4 || z == 3 || z == 9, corner = (x == -4 || x == 4) && (z == 3 || z == 9);
                set(x, -1, z, Blocks.OAK_PLANKS.getDefaultState());
                for (int y = 0; y < 3; y++) {
                    if (edge) {
                        set(x, y, z, corner ? Blocks.SPRUCE_LOG.getDefaultState() : y == 0 ? Blocks.COBBLESTONE.getDefaultState() : Blocks.SPRUCE_PLANKS.getDefaultState());
                    }
                }
            }
        }
        for (int k = 0; k <= 4; k++) {
            for (int z = 2; z <= 10; z++) {
                BlockState left = Blocks.DARK_OAK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.EAST), right = Blocks.DARK_OAK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.WEST);
                set(-5 + k, 2 + k, z, left);
                set(5 - k, 2 + k, z, right);
                for (int x = -4 + k; x <= 4 - k && (z == 3 || z == 9); x++) {
                    set(x, 2 + k, z, Blocks.SPRUCE_PLANKS.getDefaultState());
                }
            }
        }
        for (int z = 2; z <= 10; z++) {
            set(0, 6, z, Blocks.DARK_OAK_SLAB.getDefaultState());
            set(0, 7, z, Blocks.AIR.getDefaultState());
        }
        set(0, 0, 3, Blocks.SPRUCE_DOOR.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.SOUTH));
        set(0, 1, 3, Blocks.SPRUCE_DOOR.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.SOUTH).with(Properties.DOUBLE_BLOCK_HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER));
        for (int x : new int[]{-2, 2}) {
            set(x, 1, 3, Blocks.GLASS_PANE.getDefaultState().with(Properties.EAST, true).with(Properties.WEST, true));
        }
        set(1, 2, 2, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
        set(1, 3, 2, Blocks.SPRUCE_SLAB.getDefaultState());
        set(-1, 0, 6, Blocks.GLOWSTONE.getDefaultState());
        for (int x = -9; x <= 9; x++) {
            if (Math.abs(x) > 1) {
                set(x, 0, -7, Blocks.SPRUCE_FENCE.getDefaultState().with(FenceBlock.EAST, x != -2 && x != 9).with(FenceBlock.WEST, x != 2 && x != -9));
            }
        }
        for (int z = -8; z < 3; z++) {
            set(0, -1, z, Blocks.DIRT_PATH.getDefaultState());
        }
    }

    static void views() {
        // ---- the owl
        add("g_owl_day", 40, () -> {
            stage(5000L);
            owl(0, 0, 0, 0, false);
            eye(1.7, 0.95, 2.1, 0.5, 0.45, 0.5);
        });
        add("g_owl_day_back", 14, () -> eye(-0.9, 1.1, -1.0, 0.5, 0.45, 0.5));
        add("g_owl_night", 40, () -> {
            stage(18000L);
            owl(0, 0, 0, 0, false);
            eye(1.7, 0.95, 2.1, 0.5, 0.45, 0.5);
        });
        add("g_owl_foe", 60, () -> {
            stage(18000L);
            owl(0, 0, 0, 0, true);
            put(EntityType.ZOMBIE, 5.5, 5.5, 135.0F);
            eye(1.5, 0.9, 2.0, 0.5, 0.45, 0.5);
        });
        add("g_owl_behind", 60, () -> {
            stage(5000L);
            owl(0, 0, 0, 8, true);
            put(EntityType.ZOMBIE, 0.5, 6.5, 180.0F);
            eye(1.4, 0.9, 2.2, 0.5, 0.45, 0.5);
        });
        add("g_owl_hoots", 6, () -> w.addSyncedBlockEvent(new BlockPos(0, Y, 0), Watch.STONE_OWL, 2, 0));
        add("g_owl_seats", 50, () -> {
            stage(5000L);
            set(-6, 0, 0, Blocks.SPRUCE_FENCE.getDefaultState());
            owl(-6, 1, 0, 0, false);
            set(-4, 0, 0, Blocks.COBBLESTONE_WALL.getDefaultState());
            owl(-4, 1, 0, 1, true);
            set(-2, 0, 0, Blocks.STONE_BRICK_SLAB.getDefaultState());
            owl(-2, 1, 0, 0, false);
            set(0, 0, 0, Blocks.CHEST.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.SOUTH));
            owl(0, 1, 0, 15, false);
            set(2, 0, 0, Blocks.DARK_OAK_STAIRS.getDefaultState().with(StairsBlock.FACING, Direction.NORTH));
            owl(2, 1, 0, 0, true);
            set(4, 0, 0, Blocks.STONE_BRICKS.getDefaultState());
            owl(4, 1, 0, 14, false);
            set(6, 0, 0, Blocks.OAK_LOG.getDefaultState());
            owl(6, 1, 0, 2, true);
            eye(0.5, 2.6, 7.2, 0.5, 1.0, 0.5);
        });
        // ---- the guard: how it gets up
        int[] moments = {0, 6, 12, 17, 22, 28, 34, 40};
        for (int i = 0; i < moments.length; i++) {
            int m = moments[i], k = i;
            add("g_rise_" + i, k == 0 ? 40 : 10, () -> {
                if (k == 0) {
                    stage(18000L);
                    ArmorStandEntity s = stand(0.5, 0.5, 0.0F, iron(Items.IRON_SWORD, N));
                    s.setRightArmRotation(new EulerAngle(-60.0F, 10.0F, 0.0F));
                    s.setHeadRotation(new EulerAngle(8.0F, 14.0F, 0.0F));
                    HollowGuardEntity g = guard(s);
                    g.setAiDisabled(true);
                    eye(1.7, 1.5, 3.4, 0.5, 1.0, 0.5);
                }
                HollowGuardEntity.held = m;
            });
        }
        // ---- what it may be dressed in
        add("g_suits", 60, () -> {
            stage(18000L);
            guard(-5.5, 0.5, 0.0F, suit(Items.WOODEN_SWORD, N, Items.LEATHER_HELMET, Items.LEATHER_CHESTPLATE, Items.LEATHER_LEGGINGS, Items.LEATHER_BOOTS));
            guard(-3.5, 0.5, 0.0F, suit(Items.STONE_AXE, N, Items.CHAINMAIL_HELMET, Items.CHAINMAIL_CHESTPLATE, Items.CHAINMAIL_LEGGINGS, Items.CHAINMAIL_BOOTS));
            guard(-1.5, 0.5, 0.0F, iron(Items.IRON_SWORD, Items.SHIELD));
            guard(0.5, 0.5, 0.0F, suit(Items.BOW, N, Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS));
            guard(2.5, 0.5, 0.0F, suit(Items.DIAMOND_SWORD, N, Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS));
            guard(4.5, 0.5, 0.0F, suit(Items.NETHERITE_AXE, N, Items.NETHERITE_HELMET, Items.NETHERITE_CHESTPLATE, Items.NETHERITE_LEGGINGS, Items.NETHERITE_BOOTS));
            guard(6.5, 0.5, 0.0F, suit(Items.TRIDENT, Items.LANTERN, Items.TURTLE_HELMET, N, N, N));
        });
        add("g_suits_a", 60, () -> eye(-2.5, 1.7, 5.2, -2.5, 1.0, 0.5));
        add("g_suits_b", 14, () -> eye(3.5, 1.7, 5.2, 3.5, 1.0, 0.5));
        add("g_odd", 70, () -> {
            stage(18000L);
            guard(-4.5, 0.5, 0.0F, suit(N, N, Items.CARVED_PUMPKIN, Items.IRON_CHESTPLATE, N, N));
            guard(-2.5, 0.5, 0.0F, suit(N, N, Items.SKELETON_SKULL, Items.CHAINMAIL_CHESTPLATE, Items.IRON_LEGGINGS, N));
            ArmorStandEntity small = stand(-0.5, 0.5, 0.0F, iron(Items.IRON_SWORD, N));
            net.minecraft.nbt.NbtCompound n = small.writeNbt(new net.minecraft.nbt.NbtCompound());
            n.putBoolean("Small", true);
            small.readNbt(n);
            guard(small);
            HollowGuardEntity blue = guard(1.5, 0.5, 0.0F, iron(Items.IRON_SWORD, N));
            com.windykindy49.dreamrift.guard.watch.WatchDoor.minds(blue, true);
            guard(3.5, 0.5, 0.0F, suit(Items.IRON_SWORD, N, Items.IRON_HELMET, Items.ELYTRA, N, Items.IRON_BOOTS));
            guard(5.5, 0.5, 0.0F, suit(Items.CROSSBOW, N, com.windykindy49.dreamrift.registry.ModItems.SLEEPWALKER_MASK, com.windykindy49.dreamrift.registry.ModItems.MIDNIGHT_CLOAK, N, N));
        });
        add("g_odd_a", 60, () -> eye(-2.5, 1.7, 4.8, -2.5, 1.0, 0.5));
        add("g_odd_b", 14, () -> eye(3.2, 1.7, 4.8, 3.2, 1.0, 0.5));
        // ---- the light in its helmet, near by
        add("g_face", 70, () -> {
            stage(18000L);
            guard(0.5, 0.5, 0.0F, iron(Items.IRON_SWORD, N));
            eye(0.75, 1.72, 2.0, 0.5, 1.62, 0.5);
        });
        add("g_face_side", 14, () -> eye(-0.9, 1.75, 1.3, 0.5, 1.6, 0.5));
        add("g_face_under", 14, () -> eye(0.8, 1.1, 1.9, 0.5, 1.7, 0.5));
        add("g_face_day", 40, () -> {
            w.setTimeOfDay(5000L);
            eye(0.75, 1.72, 2.0, 0.5, 1.62, 0.5);
        });
        // ---- at work
        String[] work = {"sword", "bow", "crossbow", "shield", "trident", "fists"};
        Item[] with = {Items.IRON_SWORD, Items.BOW, Items.CROSSBOW, Items.IRON_SWORD, Items.TRIDENT, N};
        for (int i = 0; i < work.length; i++) {
            int k = i;
            DevHotelShots.when("g_work_" + work[i], 0, false, () -> {
                stage(18000L);
                HollowGuardEntity g = guard(0.5, 0.5, -90.0F, iron(with[k], k == 3 ? Items.SHIELD : N));
                eye(2.6, 1.6, 4.2, 2.0, 1.0, 0.5);
                foe = null;
                worker = g;
            }, () -> {
                if (worker.state() == HollowGuardEntity.STANDS && foe == null) {
                    foe = k == 1 || k == 2 ? put(EntityType.SKELETON, 7.5, 0.5, 90.0F) : put(EntityType.HUSK, 2.6, 0.5, 90.0F);
                    foe.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000.0);
                    foe.setHealth(1000.0F);
                    since = 0;
                }
                since++;
                return foe != null && since > 26 && (k == 1 ? worker.getItemUseTime() > 12 : k == 2 ? worker.getItemUseTime() > 10 : k == 3 ? worker.isBlocking() : worker.handSwinging);
            });
        }
        // ---- the same, held still
        add("g_pose", 60, () -> {
            stage(18000L);
            Item[] in = {Items.BOW, Items.CROSSBOW, Items.CROSSBOW, Items.IRON_SWORD, Items.IRON_SWORD};
            for (int i = 0; i < in.length; i++) {
                HollowGuardEntity g = guard(-3.5 + i * 2.0, 0.5, -30.0F, iron(in[i], i == 3 ? Items.SHIELD : N));
                com.windykindy49.dreamrift.guard.watch.WatchDoor.state(g, HollowGuardEntity.GOES);
                g.setAiDisabled(true);
                if (i == 2) {
                    net.minecraft.item.CrossbowItem.setCharged(g.getMainHandStack(), true);
                } else if (i < 4) {
                    g.setCurrentHand(i == 3 ? net.minecraft.util.Hand.OFF_HAND : net.minecraft.util.Hand.MAIN_HAND);
                }
                if (i == 4) {
                    com.windykindy49.dreamrift.guard.watch.WatchDoor.hushed(g, true);
                }
            }
            eye(0.8, 1.7, 6.0, 0.5, 1.0, 0.5);
        });
        // ---- how it lies down, and a blow
        for (int i = 0; i < 4; i++) {
            int k = i;
            add("g_sink_" + i, k == 0 ? 60 : 10, () -> {
                if (k == 0) {
                    stage(18000L);
                    worker = guard(0.5, 0.5, 0.0F, iron(Items.IRON_SWORD, N));
                    com.windykindy49.dreamrift.guard.watch.WatchDoor.state(worker, HollowGuardEntity.SINKS);
                    worker.setAiDisabled(true);
                    eye(1.7, 1.5, 3.4, 0.5, 1.0, 0.5);
                }
                HollowGuardEntity.held = new float[]{5.0F, 11.0F, 16.0F, 24.0F}[k];
            });
        }
        // ---- the yard
        add("g_yard", 120, () -> {
            stage(18000L);
            house();
            owl(3, 1, -7, 8, true);
            owl(0, 6, 2, 8, false);
            guard(2.0, 1.5, 180.0F, iron(Items.IRON_SWORD, Items.SHIELD));
            guard(-1.0, 1.5, 180.0F, suit(Items.BOW, N, Items.DIAMOND_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS));
            put(ModEntities.SLEEPLESS, -5.5, -5.5, -60.0F);
            put(EntityType.ZOMBIE, 6.5, -4.0, 60.0F);
            eye(5.6, 2.9, -9.4, 0.2, 1.7, 1.5);
        });
        add("g_yard_owl", 30, () -> eye(4.6, 2.2, -9.0, 3.2, 1.5, -6.0));
        add("g_yard_day", 60, () -> {
            w.setTimeOfDay(4000L);
            eye(5.6, 2.9, -9.4, 0.2, 1.7, 1.5);
        });
        // ---- the same house in a dream, and the owl on its roof
        DevHotelShots.when("g_dream", 60, false, () -> {
            stage(18000L);
            house();
            owl(0, 6, 2, 8, false);
            Dreamer d = DreamerState.of(viewer);
            d.awakened = true;
            d.nightmare = "";
            Visits.Place home = new Visits.Place();
            home.x = 0;
            home.y = Y;
            home.z = 5;
            home.count = 400.0F;
            home.snapshot = Snapshot.capture(w, new BlockPos(0, Y, 5), Visits.RADIUS, 4, 10);
            d.places.clear();
            d.places.put(home.key(), home);
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.removeStatusEffect(ModEffects.WEARINESS);
            viewer.teleport(w, 1.5, Y, 6.5, 0.0F, 0.0F);
            Dreamrift.LOG.info("GALLERY by the owl: asleep " + SleepManager.fallAsleep(viewer, false));
        }, () -> SleepManager.isDreaming(viewer) && viewer.getWorld() != w);
        for (int i = 0; i < 2; i++) {
            int k = i;
            add("g_dream_owl_" + i, k == 0 ? 90 : 30, () -> {
                up();
                ServerWorld dw = DreamWorld.world(viewer.getServer());
                BlockPos o = DreamWorld.origin(DreamerState.of(viewer).plot), at = null;
                for (BlockPos q : BlockPos.iterate(o.add(-48, -14, -48), o.add(48, 24, 48))) {
                    if (dw.getBlockState(q).isOf(Watch.STONE_OWL) && (at == null || q.getSquaredDistance(o) < at.getSquaredDistance(o))) {
                        at = q.toImmutable();
                    }
                }
                Dreamrift.LOG.info("GALLERY the owl of the dream sits at " + at + " of " + o);
                if (at == null) {
                    at = o.up(3);
                }
                Vec3d eyes = Vec3d.ofCenter(at);
                look(dw, k == 0 ? eyes.add(2.0, 0.7, -2.6) : eyes.add(5.0, 3.0, -9.0), eyes);
                if (k == 0) {
                    com.windykindy49.dreamrift.entity.ShadeEntity shade = ModEntities.SHADE.create(dw);
                    shade.refreshPositionAndAngles(eyes.x - 3.0, eyes.y - 1.0, eyes.z - 5.0, 0.0F, 0.0F);
                    shade.setAiDisabled(true);
                    dw.spawnEntity(shade);
                }
            });
        }
        add("g_dream_over", 20, () -> {
            SleepManager.wake(viewer, SleepManager.Wake.WOKEN, 0.0F, null);
            stage(5000L);
        });
        // ---- in a pocket and in the book
        seen("g_hand", 40, () -> {
            stage(5000L);
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.getInventory().clear();
            viewer.getInventory().setStack(0, new ItemStack(Watch.STONE_OWL_ITEM, 3));
            viewer.getInventory().setStack(1, new ItemStack(Watch.WATCH_CANDLE, 16));
            // (one half burnt, and what is left of one)
            for (int k = 0; k < 2; k++) {
                ItemStack stub = new ItemStack(Watch.WATCH_CANDLE);
                stub.getOrCreateNbt().putInt("Wax", k == 0 ? 6200 : 1800);
                viewer.getInventory().setStack(2 + k, stub);
            }
            viewer.getInventory().setStack(4, new ItemStack(com.windykindy49.dreamrift.registry.ModItems.NIGHT_VIAL));
            ItemStack minds = new ItemStack(Watch.STONE_OWL_ITEM);
            minds.getOrCreateSubNbt(net.minecraft.item.BlockItem.BLOCK_ENTITY_TAG_KEY).putBoolean("Strangers", true);
            viewer.getInventory().setStack(5, minds);
            viewer.getInventory().selectedSlot = 0;
            viewer.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(0));
            eye(0.5, 1.62, 6.5, 0.5, 1.4, 0.5);
        });
        seen("g_hand_candle", 30, () -> {
            viewer.getInventory().selectedSlot = 1;
            viewer.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(1));
        });
        seen("g_hand_stub", 30, () -> {
            viewer.getInventory().selectedSlot = 3;
            viewer.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(3));
        });
        // ---- done with a real hand: what the game of whoever clicks believes, and what is so
        seen("g_click_0", 40, () -> {
            stage(18000L);
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.getInventory().clear();
            viewer.getInventory().setStack(0, new ItemStack(Watch.WATCH_CANDLE, 3));
            viewer.getInventory().setStack(2, new ItemStack(Watch.STONE_OWL_ITEM, 8));
            slot(0);
            stand(0.5, 0.5, 0.0F, iron(Items.IRON_SWORD, N));
            eye(0.5, 1.62, 3.0, 0.5, 1.2, 0.5);
            Hands.tells("before", null);
        });
        seen("g_click_1", 14, Hands::use);
        seen("g_click_2", 50, () -> Hands.tells("a candle held to the stand", null));
        seen("g_click_3", 30, () -> {
            slot(1);
            Hands.use();
        });
        seen("g_click_4", 6, () -> Hands.tells("an empty hand", null));
        int[] at = {-3, -1, 3, 4, 5};
        for (int i = 0; i < at.length; i++) {
            BlockPos on = new BlockPos(at[i], Y - 1, 1);
            seen("g_click_" + (5 + 2 * i), 14, () -> {
                slot(2);
                eye(on.getX() + 0.5, 1.62, 3.4, on.getX() + 0.5, 0.0, 1.5);
            });
            seen("g_click_" + (6 + 2 * i), 14, () -> {
                Hands.use();
                Hands.later("an owl set down", on.up());
            });
        }
        for (String c : new String[]{"guard_owl", "guard_hollow"}) {
            for (int k = 0; k < 3; k++) {
                int spread = k;
                seen("g_book_" + c + "_" + k, 40, () -> DevHotelShots.Seen.book(c, spread));
            }
        }
        seen("g_book_shut", 10, DevHotelShots.Seen::shut);
    }

    private static void slot(int slot) {
        viewer.getInventory().selectedSlot = slot;
        viewer.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.UpdateSelectedSlotS2CPacket(slot));
    }

    /** The hands of the real game. */
    private static final class Hands {
        /** The key for using things, pressed once. */
        private static void use() {
            DevHotelShots.Seen.onClient(() -> net.minecraft.client.option.KeyBinding.onKeyPressed(net.minecraft.client.MinecraftClient.getInstance().options.useKey.getDefaultKey()));
        }

        /** What is in the hand and what stands there, as the server has it and as the player sees it. */
        private static void tells(String after, BlockPos at) {
            String so = viewer.getMainHandStack() + ", " + w.getEntitiesByClass(HollowGuardEntity.class, new Box(-12, Y - 3, -12, 12, Y + 6, 12), e -> !e.isRemoved()).stream().map(g -> "a guard, minds " + g.minds()).toList()
                + w.getEntitiesByClass(ArmorStandEntity.class, new Box(-12, Y - 3, -12, 12, Y + 6, 12), e -> !e.isRemoved()).size() + " stands" + (at == null ? "" : ", " + w.getBlockState(at).getBlock().getTranslationKey());
            DevHotelShots.Seen.onClient(() -> {
                net.minecraft.client.MinecraftClient c = net.minecraft.client.MinecraftClient.getInstance();
                String seems = c.player.getMainHandStack() + ", " + c.world.getEntitiesByClass(HollowGuardEntity.class, new Box(-12, Y - 3, -12, 12, Y + 6, 12), e -> !e.isRemoved()).stream().map(g -> "a guard, minds " + g.minds()).toList()
                    + c.world.getEntitiesByClass(ArmorStandEntity.class, new Box(-12, Y - 3, -12, 12, Y + 6, 12), e -> !e.isRemoved()).size() + " stands" + (at == null ? "" : ", " + c.world.getBlockState(at).getBlock().getTranslationKey());
                Dreamrift.LOG.info("GALLERY click: " + after + ": " + so + (so.equals(seems) ? ", and so it seems" : "; BUT IT SEEMS " + seems));
            });
        }

        private static void later(String after, BlockPos at) {
            net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(new net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick() {
                private int in = 10;

                @Override
                public void onEndTick(net.minecraft.server.MinecraftServer server) {
                    if (--this.in == 0) {
                        tells(after, at);
                    }
                }
            });
        }
    }

    private static HollowGuardEntity worker;
    private static LivingEntity foe;
    private static int since;
}
