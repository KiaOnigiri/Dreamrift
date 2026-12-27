package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.Fertilizable;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.screen.AnvilScreenHandler;
import net.minecraft.screen.CartographyTableScreenHandler;
import net.minecraft.screen.GrindstoneScreenHandler;
import net.minecraft.screen.LoomScreenHandler;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerContext;
import net.minecraft.screen.SmithingScreenHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

/**
 * What nobody was meant to do and an operator or a player with the creative inventory will: every creature of the mod called up bare in every world there is, clicked on, hit and killed; every
 * block laid anywhere in all of its states, clicked, stepped on, moved, blown up; every thing out of the creative inventory, without anything of what a thing earned has in it, and
 * renamed, used on everything in every world; and an operator who goes into the worlds of the chapters by command. Nothing may throw: whatever throws in a tick ends a server.
 */
public final class DevSelfTest5x {
    private static final int FAR = 21000, SIDE = 40;
    private static final List<String> SLOW = new ArrayList<>();
    private static final Map<String, List<Entity>> CALLED = new TreeMap<>();
    private static ServerPlayerEntity m;
    private static long calls;

    private DevSelfTest5x() {
    }

    private interface Deed {
        void run() throws Throwable;
    }

    private static void tried(String what, Deed deed) {
        long t = System.nanoTime();
        DevTrial.now = what;
        calls++;
        try {
            deed.run();
        } catch (Throwable e) {
            DevTrial.caught(what, e);
        }
        t = (System.nanoTime() - t) / 1000000L;
        if (t > 400L && SLOW.size() < 40) {
            SLOW.add(what + " " + t + " ms");
        }
    }

    private static String name(World w) {
        return w.getRegistryKey().getValue().getPath();
    }

    private static <T> List<T> ours(net.minecraft.registry.Registry<T> of) {
        List<T> out = new ArrayList<>();
        for (T one : of) {
            if (of.getId(one).getNamespace().equals("dreamrift")) {
                out.add(one);
            }
        }
        return out;
    }

    /** Where it is done in a world: far from everything, a floor of stone with a wall behind it, kept awake. */
    private static BlockPos floor(ServerWorld w) {
        // (some of the worlds are not so high)
        return new BlockPos(FAR, Math.min(w.getRegistryKey() == World.NETHER ? 90 : 110, w.getTopY() - 24), FAR);
    }

    private static void lay(ServerWorld w) {
        BlockPos o = floor(w);
        ChunkPos c = new ChunkPos(o);
        for (int dz = -1; dz <= 3; dz++) {
            for (int dx = -1; dx <= 3; dx++) {
                w.setChunkForced(c.x + dx, c.z + dz, true);
                w.getChunk(c.x + dx, c.z + dz);
            }
        }
        clean(w);
    }

    private static void clean(ServerWorld w) {
        BlockPos o = floor(w);
        for (Entity e : w.getOtherEntities(null, new Box(o).expand(SIDE + 24.0), e -> !e.isPlayer())) {
            e.discard();
        }
        for (BlockPos q : BlockPos.iterate(o.add(-1, -2, -1), o.add(SIDE, 12, SIDE))) {
            BlockState s = q.getY() < o.getY() ? Blocks.STONE.getDefaultState() : Blocks.AIR.getDefaultState();
            if (w.getBlockState(q) != s) {
                w.removeBlockEntity(q);
                w.setBlockState(q, s, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            }
        }
    }

    /** The meddler stands there awake, whole and with empty hands, whatever the last thing did to them. */
    private static void stand(ServerWorld w, double dx, double dz) {
        tried("putting right", () -> {
            if (SleepManager.isAsleep(m)) {
                SleepManager.wake(m, SleepManager.Wake.WOKEN, 0.0F, null);
            }
        });
        if (m.isDead() || m.isRemoved()) {
            m = m.getServer().getPlayerManager().respawnPlayer(m, false);
        }
        m.stopRiding();
        m.clearActiveItem();
        if (m.currentScreenHandler != m.playerScreenHandler) {
            tried("shutting " + m.currentScreenHandler.getClass().getSimpleName(), () -> m.closeHandledScreen());
        }
        m.clearStatusEffects();
        m.setHealth(m.getMaxHealth());
        m.getHungerManager().setFoodLevel(15);
        m.setFireTicks(0);
        BlockPos o = floor(w);
        if (m.getWorld() != w || m.squaredDistanceTo(o.getX() + dx, o.getY(), o.getZ() + dz) > 0.01) {
            m.teleport(w, o.getX() + dx, o.getY(), o.getZ() + dz, 0.0F, 0.0F);
        }
    }

    // ------------------------------------------------------------------------------------------------ creatures

    private static void call(ServerWorld w) {
        BlockPos o = floor(w);
        List<Entity> out = new ArrayList<>();
        int i = 0;
        for (EntityType<?> type : ours(Registries.ENTITY_TYPE)) {
            double x = o.getX() + 2.5 + i % 10 * 3.6, z = o.getZ() + 2.5 + i / 10 * 3.6;
            i++;
            String id = Registries.ENTITY_TYPE.getId(type).getPath();
            tried("calling " + id + " into " + name(w), () -> {
                // (as the command does it)
                NbtCompound n = new NbtCompound();
                n.putString("id", "dreamrift:" + id);
                Entity e = EntityType.loadEntityWithPassengers(n, w, one -> {
                    one.refreshPositionAndAngles(x, o.getY(), z, one.getYaw(), one.getPitch());
                    return one;
                });
                if (e == null) {
                    if (type.isSummonable()) {
                        throw new IllegalStateException("does not come");
                    }
                    return;
                }
                if (e instanceof MobEntity mob) {
                    mob.initialize(w, w.getLocalDifficulty(e.getBlockPos()), SpawnReason.COMMAND, null, null);
                }
                if (w.spawnNewEntityAndPassengers(e)) {
                    out.add(e);
                }
            });
        }
        CALLED.put(name(w), out);
    }

    private static String id(Entity e) {
        return Registries.ENTITY_TYPE.getId(e.getType()).getPath();
    }

    private static void meddle(ServerWorld w) {
        List<Entity> all = CALLED.get(name(w));
        List<ItemStack> hands = List.of(ItemStack.EMPTY, new ItemStack(Items.STICK), new ItemStack(Items.NAME_TAG).setCustomName(Text.literal("Bob")), new ItemStack(Items.LEAD), new ItemStack(Items.BUCKET), new ItemStack(Items.SHEARS),
            new ItemStack(Items.SADDLE), new ItemStack(Items.WHEAT, 8), new ItemStack(Items.WATER_BUCKET));
        for (Entity e : all) {
            String what = " " + id(e) + " in " + name(w);
            for (ItemStack in : hands) {
                if (e.isRemoved()) {
                    break;
                }
                stand(w, 1.0, 1.0);
                m.setStackInHand(Hand.MAIN_HAND, in.copy());
                tried("click with " + in.getItem() + " on" + what, () -> {
                    e.interactAt(m, new Vec3d(0.0, 0.5, 0.0), Hand.MAIN_HAND);
                    m.interact(e, Hand.MAIN_HAND);
                    m.interact(e, Hand.OFF_HAND);
                });
                m.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
            }
            if (e.isRemoved()) {
                continue;
            }
            stand(w, 1.0, 1.0);
            tried("asking about" + what, () -> {
                e.getDisplayName().getString();
                e.getPickBlockStack();
                e.canHit();
                e.getVehicle();
                e.getTeamColorValue();
                if (e instanceof Inventory inv) {
                    hopper(inv);
                }
            });
            tried("writing down" + what, () -> {
                NbtCompound n = new NbtCompound();
                if (e.saveSelfNbt(n)) {
                    Entity again = EntityType.loadEntityWithPassengers(n, w, one -> one);
                    if (again == null) {
                        throw new IllegalStateException("is not read back");
                    }
                    NbtCompound twice = new NbtCompound();
                    again.saveSelfNbt(twice);
                }
            });
            tried("sending" + what, () -> {
                e.createSpawnPacket();
                e.getDataTracker().getChangedEntries();
            });
            tried("climbing on" + what, () -> {
                m.startRiding(e, true);
                m.stopRiding();
                CowEntity cow = new CowEntity(EntityType.COW, w);
                cow.refreshPositionAndAngles(e.getX(), e.getY(), e.getZ(), 0.0F, 0.0F);
                w.spawnEntity(cow);
                e.startRiding(cow, true);
                e.stopRiding();
                cow.discard();
            });
            tried("lightning on" + what, () -> {
                net.minecraft.entity.LightningEntity bolt = new net.minecraft.entity.LightningEntity(EntityType.LIGHTNING_BOLT, w);
                e.onStruckByLightning(w, bolt);
            });
            tried("an arrow into" + what, () -> {
                ArrowEntity arrow = new ArrowEntity(w, m);
                e.damage(w.getDamageSources().arrow(arrow, m), 1.0F);
            });
            for (net.minecraft.entity.damage.DamageSource s : List.of(w.getDamageSources().inFire(), w.getDamageSources().fall(), w.getDamageSources().magic(), w.getDamageSources().explosion(null, null), w.getDamageSources().playerAttack(m),
                w.getDamageSources().drown(), w.getDamageSources().wither())) {
                tried("harm of " + s.getName() + " to" + what, () -> {
                    e.timeUntilRegen = 0;
                    e.damage(s, 0.5F);
                });
            }
            tried("a blow at" + what, () -> m.attack(e));
        }
        stand(w, 1.0, 1.0);
    }

    private static void hopper(Inventory inv) {
        for (int i = 0; i < Math.min(4, inv.size()); i++) {
            inv.isValid(i, new ItemStack(Items.DIRT));
            inv.getStack(i);
        }
    }

    /** Into another world and back, as through a portal or by a command, and then killed. */
    private static void carry(ServerWorld w, ServerWorld other) {
        for (Entity e : List.copyOf(CALLED.get(name(w)))) {
            if (e.isRemoved()) {
                continue;
            }
            BlockPos to = floor(other);
            tried("taking " + id(e) + " from " + name(w) + " to " + name(other), () -> e.teleport(other, to.getX() + 5.5, to.getY(), to.getZ() + 5.5, java.util.Set.of(), 0.0F, 0.0F));
        }
        for (Entity e : other.getOtherEntities(null, new Box(floor(other)).expand(30.0), e -> !e.isPlayer() && Registries.ENTITY_TYPE.getId(e.getType()).getNamespace().equals("dreamrift"))) {
            tried("the end of " + id(e) + " in " + name(other), () -> {
                e.timeUntilRegen = 0;
                if (e instanceof LivingEntity one) {
                    one.setHealth(1.0F);
                    e.damage(other.getDamageSources().playerAttack(m), 1000.0F);
                }
                if (!e.isRemoved()) {
                    e.kill();
                }
            });
        }
    }

    // ------------------------------------------------------------------------------------------------ blocks

    private static List<BlockState> states(Block b, int most) {
        List<BlockState> all = new ArrayList<>(b.getStateManager().getStates());
        if (all.size() <= most) {
            return all;
        }
        List<BlockState> out = new ArrayList<>();
        out.add(b.getDefaultState());
        for (int i = 1; i < most; i++) {
            out.add(all.get((int)((long)i * 7919L % all.size())));
        }
        return out;
    }

    private static void block(ServerWorld w, BlockPos at, BlockState s) {
        String what = " " + s.toString().replace("Block{dreamrift:", "").replace("}", "") + " in " + name(w);
        BlockHitResult top = new BlockHitResult(at.toCenterPos().add(0.0, 0.4, 0.0), Direction.UP, at, false), side = new BlockHitResult(at.toCenterPos().add(0.0, 0.0, -0.5), Direction.NORTH, at, false);
        stand(w, at.getX() - floor(w).getX() + 0.5, at.getZ() - floor(w).getZ() - 1.0);
        tried("laying" + what, () -> {
            s.canPlaceAt(w, at);
            w.setBlockState(at, s, Block.NOTIFY_ALL);
            s.getBlock().onPlaced(w, at, s, m, new ItemStack(s.getBlock()));
        });
        tried("asking of" + what, () -> {
            s.getOutlineShape(w, at);
            s.getCollisionShape(w, at);
            s.getCullingShape(w, at);
            s.getRaycastShape(w, at);
            s.getCameraCollisionShape(w, at, net.minecraft.block.ShapeContext.of(m));
            s.getMapColor(w, at);
            s.getHardness(w, at);
            s.calcBlockBreakingDelta(m, w, at);
            for (NavigationType n : NavigationType.values()) {
                s.canPathfindThrough(w, at, n);
            }
            for (BlockRotation r : BlockRotation.values()) {
                s.rotate(r);
            }
            for (BlockMirror r : BlockMirror.values()) {
                s.mirror(r);
            }
            for (Direction d : Direction.values()) {
                s.getWeakRedstonePower(w, at, d);
                s.getStrongRedstonePower(w, at, d);
                s.isSideSolidFullSquare(w, at, d);
            }
            if (s.hasComparatorOutput()) {
                s.getComparatorOutput(w, at);
            }
            s.getBlock().getPickStack(w, at, s);
            s.getSoundGroup();
            s.getFluidState();
            s.getPistonBehavior();
            if (s.getBlock() instanceof Fertilizable f && f.isFertilizable(w, at, s, false) && f.canGrow(w, w.random, at, s)) {
                f.grow(w, w.random, at, s);
            }
        });
        for (ItemStack in : List.of(ItemStack.EMPTY, new ItemStack(Items.STICK), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.FLINT_AND_STEEL), new ItemStack(Items.WHITE_DYE), new ItemStack(Items.IRON_AXE), new ItemStack(Items.BUCKET))) {
            if (w.getBlockState(at).getBlock() != s.getBlock()) {
                tried("laying" + what, () -> w.setBlockState(at, s, Block.NOTIFY_LISTENERS));
            }
            stand(w, at.getX() - floor(w).getX() + 0.5, at.getZ() - floor(w).getZ() - 1.0);
            m.setStackInHand(Hand.MAIN_HAND, in.copy());
            tried("click with " + in.getItem() + " on" + what, () -> {
                m.interactionManager.interactBlock(m, w, m.getMainHandStack(), Hand.MAIN_HAND, side);
                m.interactionManager.interactBlock(m, w, m.getMainHandStack(), Hand.MAIN_HAND, top);
            });
            m.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
        }
        stand(w, at.getX() - floor(w).getX() + 0.5, at.getZ() - floor(w).getZ() - 1.0);
        if (w.getBlockState(at).getBlock() != s.getBlock()) {
            tried("laying" + what, () -> w.setBlockState(at, s, Block.NOTIFY_LISTENERS));
        }
        tried("the ticks of" + what, () -> {
            w.getBlockState(at).randomTick(w, at, w.random);
        });
        tried("the asked tick of" + what, () -> {
            BlockState now = w.getBlockState(at);
            if (now.getBlock() == s.getBlock()) {
                now.scheduledTick(w, at, w.random);
            }
        });
        tried("a neighbour of" + what, () -> {
            for (Direction d : Direction.values()) {
                BlockState now = w.getBlockState(at);
                if (now.getBlock() == s.getBlock()) {
                    now.getStateForNeighborUpdate(d, Blocks.AIR.getDefaultState(), w, at, at.offset(d));
                    now.neighborUpdate(w, at, Blocks.REDSTONE_BLOCK, at.offset(d), false);
                }
            }
        });
        tried("feet on" + what, () -> {
            CowEntity cow = new CowEntity(EntityType.COW, w);
            cow.refreshPositionAndAngles(at.getX() + 0.5, at.getY() + 0.1, at.getZ() + 0.5, 0.0F, 0.0F);
            ItemEntity thing = new ItemEntity(w, at.getX() + 0.5, at.getY() + 0.1, at.getZ() + 0.5, new ItemStack(Items.DIRT));
            for (Entity e : List.of(m, cow, thing)) {
                BlockState now = w.getBlockState(at);
                now.onEntityCollision(w, at, e);
                now.getBlock().onSteppedOn(w, at, now, e);
                now.getBlock().onLandedUpon(w, now, at, e, 5.0F);
                now.getBlock().onEntityLand(w, e);
            }
        });
        tried("an arrow at" + what, () -> {
            ArrowEntity arrow = new ArrowEntity(w, m);
            arrow.refreshPositionAndAngles(at.getX() + 0.5, at.getY() + 0.5, at.getZ() - 0.5, 0.0F, 0.0F);
            BlockState now = w.getBlockState(at);
            now.onProjectileHit(w, now, side, arrow);
        });
        BlockEntity be = w.getBlockEntity(at);
        if (be != null) {
            tried("what is kept in" + what, () -> {
                NbtCompound n = be.createNbtWithIdentifyingData();
                BlockEntity again = BlockEntity.createFromNbt(at, w.getBlockState(at), n);
                if (again == null) {
                    throw new IllegalStateException("is not read back");
                }
                be.toInitialChunkDataNbt();
                be.toUpdatePacket();
                be.markDirty();
                if (be instanceof Inventory inv) {
                    for (int i = 0; i < inv.size(); i++) {
                        inv.isValid(i, new ItemStack(Items.DIRT));
                        inv.getStack(i);
                    }
                    if (inv instanceof net.minecraft.inventory.SidedInventory sided) {
                        for (Direction d : Direction.values()) {
                            for (int slot : sided.getAvailableSlots(d)) {
                                sided.canInsert(slot, new ItemStack(Items.DIRT), d);
                                sided.canExtract(slot, sided.getStack(slot), d);
                            }
                        }
                    }
                }
            });
        }
        tried("the board of" + what, () -> {
            NamedScreenHandlerFactory f = w.getBlockState(at).createScreenHandlerFactory(w, at);
            if (f != null) {
                m.openHandledScreen(f);
                if (m.currentScreenHandler != m.playerScreenHandler) {
                    fumble(what);
                }
            }
        });
        stand(w, at.getX() - floor(w).getX() + 0.5, at.getZ() - floor(w).getZ() - 1.0);
        tried("breaking" + what, () -> {
            BlockState now = w.getBlockState(at);
            now.onBlockBreakStart(w, at, m);
            Block.getDroppedStacks(now, w, at, w.getBlockEntity(at), m, new ItemStack(Items.IRON_PICKAXE));
            m.interactionManager.tryBreakBlock(at);
        });
        tried("blowing up" + what, () -> {
            w.setBlockState(at, s, Block.NOTIFY_LISTENERS);
            w.createExplosion(null, at.getX() + 0.5, at.getY() + 1.2, at.getZ() + 0.5, 1.2F, World.ExplosionSourceType.BLOCK);
        });
        tried("a piston at" + what, () -> {
            w.setBlockState(at, s, Block.NOTIFY_LISTENERS);
            BlockState piston = Blocks.PISTON.getDefaultState().with(net.minecraft.block.PistonBlock.FACING, Direction.SOUTH);
            w.setBlockState(at.north(), piston, Block.NOTIFY_ALL);
            w.setBlockState(at.north(2), Blocks.REDSTONE_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
        });
    }

    /** Clicks about in a board that is open: every slot, by every way there is. */
    private static void fumble(String what) {
        ScreenHandler h = m.currentScreenHandler;
        int slots = h.slots.size();
        h.setCursorStack(new ItemStack(Items.DIRT, 5));
        for (int i = 0; i < slots; i++) {
            h.onSlotClick(i, 0, net.minecraft.screen.slot.SlotActionType.PICKUP, m);
            h.onSlotClick(i, 1, net.minecraft.screen.slot.SlotActionType.PICKUP, m);
            h.onSlotClick(i, 0, net.minecraft.screen.slot.SlotActionType.QUICK_MOVE, m);
            h.onSlotClick(i, 3, net.minecraft.screen.slot.SlotActionType.SWAP, m);
            h.onSlotClick(i, 40, net.minecraft.screen.slot.SlotActionType.SWAP, m);
            h.onSlotClick(i, 0, net.minecraft.screen.slot.SlotActionType.THROW, m);
            h.onSlotClick(i, 0, net.minecraft.screen.slot.SlotActionType.PICKUP_ALL, m);
        }
        for (int b = -1; b < 12; b++) {
            h.onButtonClick(m, b);
        }
        h.sendContentUpdates();
        h.canUse(m);
    }

    // ------------------------------------------------------------------------------------------------ things

    private static final List<BlockState> TARGETS = new ArrayList<>();

    private static void thing(ServerWorld w, Item item, int shape) {
        BlockPos o = floor(w), at = o.add(6, 0, 6);
        ItemStack one = new ItemStack(item, shape == 1 ? item.getMaxCount() : 1);
        if (shape == 1) {
            one.setCustomName(Text.literal("Bob"));
        }
        String what = " " + Registries.ITEM.getId(item).getPath() + (shape == 1 ? " (renamed)" : "") + " in " + name(w);
        tried("the words of" + what, () -> {
            one.getName().getString();
            one.getTooltip(m, TooltipContext.Default.ADVANCED);
            one.getTooltip(null, TooltipContext.Default.BASIC);
            one.getRarity();
            one.hasGlint();
            one.getItemBarStep();
            one.getItemBarColor();
            one.isItemBarVisible();
            one.getMaxUseTime();
            one.getUseAction();
            one.getAttributeModifiers(net.minecraft.entity.EquipmentSlot.MAINHAND);
            one.getAttributeModifiers(net.minecraft.entity.EquipmentSlot.CHEST);
            one.getTranslationKey();
            one.getItem().getRecipeRemainder();
        });
        for (Hand hand : Hand.values()) {
            stand(w, 6.5, 3.5);
            m.setStackInHand(hand, one.copy());
            tried("using" + what + " by " + hand, () -> {
                m.setPitch(0.0F);
                m.interactionManager.interactItem(m, w, m.getStackInHand(hand), hand);
                if (m.isUsingItem()) {
                    for (int k = 0; k < 6; k++) {
                        m.getActiveItem().usageTick(w, m, m.getItemUseTimeLeft() - k);
                    }
                    m.getActiveItem().copy().finishUsing(w, m);
                    m.stopUsingItem();
                }
            });
            if (m.currentScreenHandler != m.playerScreenHandler) {
                tried("the board of" + what, () -> fumble(what));
            }
            stand(w, 6.5, 3.5);
            m.setStackInHand(hand, one.copy());
            tried("using" + what + " by " + hand + ", crouching", () -> {
                m.setSneaking(true);
                m.interactionManager.interactItem(m, w, m.getStackInHand(hand), hand);
                m.setSneaking(false);
                m.clearActiveItem();
            });
            m.setSneaking(false);
            m.setStackInHand(hand, ItemStack.EMPTY);
        }
        for (Direction d : List.of(Direction.UP, Direction.NORTH, Direction.DOWN)) {
            stand(w, 6.5, 3.5);
            m.setStackInHand(Hand.MAIN_HAND, one.copy());
            w.setBlockState(at, Blocks.STONE.getDefaultState(), 2);
            tried("using" + what + " on stone from " + d, () -> m.interactionManager.interactBlock(m, w, m.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(at.toCenterPos().add(Vec3d.of(d.getVector()).multiply(0.5)), d, at, false)));
            around(w, at);
        }
        m.setStackInHand(Hand.MAIN_HAND, one.copy());
        tried("the pockets with" + what, () -> {
            for (int k = 0; k < 3; k++) {
                m.getInventory().updateItems();
            }
            m.getInventory().setStack(20, one.copy());
            m.getInventory().updateItems();
            m.getInventory().setStack(20, ItemStack.EMPTY);
            one.copy().onCraft(w, m, 1);
        });
        tried("wearing" + what, () -> {
            net.minecraft.entity.EquipmentSlot slot = LivingEntity.getPreferredEquipmentSlot(one);
            m.equipStack(slot, one.copy());
            m.getInventory().updateItems();
            m.equipStack(slot, ItemStack.EMPTY);
        });
        CowEntity cow = new CowEntity(EntityType.COW, w);
        cow.refreshPositionAndAngles(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
        w.spawnEntity(cow);
        stand(w, 6.5, 3.5);
        m.setStackInHand(Hand.MAIN_HAND, one.copy());
        tried("using" + what + " on a cow", () -> m.interact(cow, Hand.MAIN_HAND));
        stand(w, 6.5, 3.5);
        m.setStackInHand(Hand.MAIN_HAND, one.copy());
        tried("hitting a cow with" + what, () -> m.attack(cow));
        m.setStackInHand(Hand.MAIN_HAND, one.copy());
        w.setBlockState(at, Blocks.DIRT.getDefaultState(), 2);
        tried("digging with" + what, () -> m.interactionManager.tryBreakBlock(at));
        around(w, at);
        cow.discard();
        tried("boards with" + what, () -> {
            ScreenHandlerContext here = ScreenHandlerContext.create(w, at);
            for (ScreenHandler h : List.of(new AnvilScreenHandler(90, m.getInventory(), here), new GrindstoneScreenHandler(91, m.getInventory(), here), new SmithingScreenHandler(92, m.getInventory(), here),
                new LoomScreenHandler(93, m.getInventory(), here), new CartographyTableScreenHandler(94, m.getInventory(), here))) {
                for (int i = 0; i < Math.min(3, h.slots.size()); i++) {
                    if (h.slots.get(i).canInsert(one)) {
                        h.slots.get(i).setStack(one.copy());
                    }
                }
                h.sendContentUpdates();
            }
            m.playerScreenHandler.getCraftingInput().setStack(0, one.copy());
            m.playerScreenHandler.getCraftingInput().setStack(1, one.copy());
            m.playerScreenHandler.onContentChanged(m.playerScreenHandler.getCraftingInput());
            m.playerScreenHandler.getCraftingInput().clear();
        });
        tried("a dispenser with" + what, () -> {
            w.setBlockState(at, Blocks.DISPENSER.getDefaultState().with(net.minecraft.block.DispenserBlock.FACING, Direction.UP), 2);
            ((DispenserBlockEntity)w.getBlockEntity(at)).setStack(0, one.copy());
            w.getBlockState(at).scheduledTick(w, at, w.random);
        });
        tried("a box with" + what, () -> {
            w.setBlockState(at, Blocks.HOPPER.getDefaultState(), 2);
            Inventory hopper = (Inventory)w.getBlockEntity(at);
            hopper.setStack(0, one.copy());
            w.updateComparators(at, w.getBlockState(at).getBlock());
            hopper.clear();
        });
        around(w, at);
        tried("throwing" + what, () -> {
            stand(w, 6.5, 3.5);
            ItemEntity e = m.dropItem(one.copy(), false);
            if (e != null) {
                for (int k = 0; k < 4 && !e.isRemoved(); k++) {
                    e.tick();
                }
                e.damage(w.getDamageSources().inFire(), 1.0F);
            }
        });
    }

    /** What was laid about the spot by the last thing goes, and whatever flies there. */
    private static void around(ServerWorld w, BlockPos at) {
        for (BlockPos q : BlockPos.iterate(at.add(-2, -1, -2), at.add(2, 3, 2))) {
            BlockState s = q.getY() < at.getY() ? Blocks.STONE.getDefaultState() : Blocks.AIR.getDefaultState();
            if (w.getBlockState(q) != s) {
                w.removeBlockEntity(q);
                w.setBlockState(q, s, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            }
        }
        for (Entity e : w.getOtherEntities(null, new Box(at).expand(10.0), e -> !e.isPlayer() && !(e instanceof CowEntity))) {
            e.discard();
        }
    }

    /** A thing used on every block of the mod that has something to say to whoever clicks on it. */
    private static void onAll(ServerWorld w, Item item) {
        BlockPos o = floor(w), at = o.add(6, 0, 6);
        for (BlockState s : TARGETS) {
            stand(w, 6.5, 3.5);
            m.setStackInHand(Hand.MAIN_HAND, new ItemStack(item));
            tried("using " + Registries.ITEM.getId(item).getPath() + " on " + s, () -> {
                w.setBlockState(at, s, Block.NOTIFY_LISTENERS);
                s.onUse(w, m, Hand.MAIN_HAND, new BlockHitResult(at.toCenterPos().add(0.0, 0.0, -0.5), Direction.NORTH, at, false));
                if (m.currentScreenHandler != m.playerScreenHandler) {
                    m.closeHandledScreen();
                }
            });
        }
        around(w, at);
    }

    // ------------------------------------------------------------------------------------------------ the sitting

    private static void none(String name, int from) {
        List<String> now = DevTrial.CAUGHT.entrySet().stream().map(e -> e.getKey() + " x" + e.getValue()).toList();
        check(name, now.size() == from);
    }

    private static int before;

    static void script(MinecraftServer server) {
        String parts = System.getProperty("dreamrift.trial", "cbt");
        List<ServerWorld> worlds = new ArrayList<>();
        server.getWorlds().forEach(worlds::add);
        String only = System.getProperty("dreamrift.trial.worlds", "");
        worlds.removeIf(w -> !only.isEmpty() && !List.of(only.split(",")).contains(name(w)));
        after(5, () -> {
            DevTrial.on = true;
            m = DevSelfTest.fake(server, "Meddler");
            m.changeGameMode(GameMode.SURVIVAL);
            Dreamer d = DreamerState.of(m);
            d.awakened = true;
            d.rank = Dreamer.RANK_WALKER;
            Dreamrift.LOG.info("SELFTEST note: worlds " + worlds.stream().map(DevSelfTest5x::name).toList() + ", creatures " + ours(Registries.ENTITY_TYPE).size() + ", blocks " + ours(Registries.BLOCK).size() + ", things "
                + ours(Registries.ITEM).size());
        });
        for (ServerWorld w : worlds) {
            after(2, () -> tried("laying a floor in " + name(w), () -> lay(w)));
        }
        // ---- an operator goes there by command, awake, stands about for a while, and dies there
        for (ServerWorld w : worlds) {
            after(2, () -> {
                before = DevTrial.CAUGHT.size();
                stand(w, 8.5, 8.5);
            });
            after(40, () -> {
                tried("a word of the book in " + name(w), () -> com.windykindy49.dreamrift.core.Sonnik.learnRandom(m));
                m.damage(w.getDamageSources().outOfWorld(), 1000.0F);
            });
            after(5, () -> {
                stand(w, 8.5, 8.5);
                none("an operator stands about in " + name(w) + " awake and dies there: nothing throws", before);
            });
        }
        if (parts.contains("c")) {
            for (int i = 0; i < worlds.size(); i++) {
                ServerWorld w = worlds.get(i), other = worlds.get((i + 1) % worlds.size());
                after(2, () -> {
                    before = DevTrial.CAUGHT.size();
                    stand(w, 1.0, 1.0);
                    call(w);
                });
                after(70, () -> {
                    List<Entity> all = CALLED.get(name(w));
                    Dreamrift.LOG.info("SELFTEST note: called into " + name(w) + ": " + all.size() + ", still there " + all.stream().filter(e -> !e.isRemoved()).count() + ", gone " + new TreeSet<>(all.stream().filter(Entity::isRemoved).map(DevSelfTest5x::id).toList()));
                    meddle(w);
                });
                after(30, () -> carry(w, other));
                after(30, () -> {
                    none("every creature of the mod called up bare in " + name(w) + ", clicked on, hit, saved and read, taken to " + name(other) + " and killed: nothing throws", before);
                    clean(w);
                    clean(other);
                });
            }
        }
        if (parts.contains("b")) {
            List<Block> blocks = ours(Registries.BLOCK);
            for (ServerWorld w : worlds) {
                int most = Integer.getInteger("dreamrift.trial.states", w.getRegistryKey() == World.OVERWORLD ? 12 : 3);
                after(2, () -> before = DevTrial.CAUGHT.size());
                for (int from = 0; from < blocks.size(); from += 8) {
                    int f = from;
                    after(1, () -> {
                        int k = 0;
                        for (int i = f; i < Math.min(blocks.size(), f + 8); i++) {
                            for (BlockState s : states(blocks.get(i), most)) {
                                block(w, floor(w).add(3 + k % 9 * 4, 0, 4 + k / 9 % 9 * 4), s);
                                k++;
                            }
                        }
                    });
                    after(2, () -> clean(w));
                }
                after(20, () -> none("every block of the mod laid in " + name(w) + " in its states, clicked, stepped on, moved, broken, blown up: nothing throws", before));
            }
        }
        if (parts.contains("t")) {
            List<Item> items = ours(Registries.ITEM);
            for (ServerWorld w : worlds) {
                after(2, () -> before = DevTrial.CAUGHT.size());
                for (int from = 0; from < items.size(); from += 10) {
                    int f = from;
                    after(1, () -> {
                        for (int i = f; i < Math.min(items.size(), f + 10); i++) {
                            thing(w, items.get(i), 0);
                            if (w.getRegistryKey() == World.OVERWORLD || i % 4 == 0) {
                                thing(w, items.get(i), 1);
                            }
                        }
                    });
                }
                after(10, () -> {
                    clean(w);
                    none("every thing out of the creative inventory used in " + name(w) + ": nothing throws", before);
                });
            }
        }
        if (parts.contains("o")) {
            List<Item> items = ours(Registries.ITEM);
            ServerWorld w = worlds.get(0);
            after(2, () -> {
                before = DevTrial.CAUGHT.size();
                for (Block b : ours(Registries.BLOCK)) {
                    try {
                        if (b instanceof net.minecraft.block.BlockEntityProvider || b.getClass().getMethod(onUse(), BlockState.class, World.class, BlockPos.class, PlayerEntity.class, Hand.class, BlockHitResult.class).getDeclaringClass() != b.getClass().getSuperclass()) {
                            TARGETS.add(b.getDefaultState());
                        }
                    } catch (ReflectiveOperationException e) {
                        TARGETS.add(b.getDefaultState());
                    }
                }
                Dreamrift.LOG.info("SELFTEST note: things on blocks: " + items.size() + " on " + TARGETS.size());
            });
            for (int from = 0; from < items.size(); from += 4) {
                int f = from;
                after(1, () -> {
                    for (int i = f; i < Math.min(items.size(), f + 4); i++) {
                        onAll(w, items.get(i));
                    }
                });
            }
            after(10, () -> none("every thing used on every block of the mod: nothing throws", before));
        }
        after(5, () -> {
            for (Map.Entry<String, Integer> e : DevTrial.CAUGHT.entrySet()) {
                Dreamrift.LOG.info("SELFTEST trial: " + e.getValue() + " x " + e.getKey());
            }
            Dreamrift.LOG.info("SELFTEST note: trials " + calls + ", slow ones " + SLOW);
            stand(worlds.get(0), 1.0, 1.0);
            m.networkHandler.onDisconnected(Text.literal("left"));
            for (ServerWorld w : worlds) {
                ChunkPos c = new ChunkPos(floor(w));
                for (int dz = -1; dz <= 3; dz++) {
                    for (int dx = -1; dx <= 3; dx++) {
                        w.setChunkForced(c.x + dx, c.z + dz, false);
                    }
                }
            }
            DevTrial.on = false;
        });
    }

    private static String onUse() {
        return net.fabricmc.loader.api.FabricLoader.getInstance().getMappingResolver().mapMethodName("intermediary", "net.minecraft.class_4970", "method_9534",
            "(Lnet/minecraft/class_2680;Lnet/minecraft/class_1937;Lnet/minecraft/class_2338;Lnet/minecraft/class_1657;Lnet/minecraft/class_1268;Lnet/minecraft/class_3965;)Lnet/minecraft/class_1269;");
    }
}
