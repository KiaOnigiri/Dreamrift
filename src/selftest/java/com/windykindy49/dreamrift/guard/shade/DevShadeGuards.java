package com.windykindy49.dreamrift.guard.shade;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.note;
import static com.windykindy49.dreamrift.DevDeepDoor.until;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeType;
import net.minecraft.registry.Registries;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/** Two that stand guard and have hardly a body: g8, one's own shadow; g9, the storyteller. */
public final class DevShadeGuards {
    static MinecraftServer server;
    static ServerWorld ow;
    static ServerPlayerEntity p;
    static int Y;
    /** Where all of it is tried: a round of grass with nothing on it. */
    static BlockPos at;
    private static final List<ItemStack> pockets = new ArrayList<>();
    private static int slot;
    private static NbtCompound waking;
    private static MobEntity one, two;
    private static float health;
    private static ServerPlayerEntity her;
    /** Whether the player of the checks lives, tick after tick, as one who is played does: after the world, and then comes what their hand does. */
    static boolean lives;
    static final Deque<Runnable> hand = new ArrayDeque<>();

    static {
        ServerTickEvents.END_SERVER_TICK.register(s -> {
            if (lives && p != null && !p.isRemoved()) {
                DevDeepDoor.lives(p, false);
                if (!hand.isEmpty()) {
                    hand.poll().run();
                }
            }
        });
    }

    private DevShadeGuards() {
    }

    // ---- the ground
    static void clear(int r) {
        for (Entity e : ow.getOtherEntities(null, new Box(at).expand(r + 24.0, 30.0, r + 24.0), e -> !(e instanceof ServerPlayerEntity))) {
            e.discard();
        }
        for (BlockPos q : BlockPos.iterate(at.add(-r, 0, -r), at.add(r, 7, r))) {
            if (!ow.getBlockState(q).isAir()) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            }
        }
        for (BlockPos q : BlockPos.iterate(at.add(-r, -1, -r), at.add(r, -1, r))) {
            ow.setBlockState(q, Blocks.GRASS_BLOCK.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
    }

    static void hour(long h) {
        ow.setTimeOfDay(ow.getTimeOfDay() - ow.getTimeOfDay() % 24000L + 24000L + h);
        ow.calculateAmbientDarkness();
    }

    static <T extends MobEntity> T stand(EntityType<T> type, double dx, double dz, boolean thinks) {
        T e = comes(type, dx, dz, thinks);
        e.setPersistent();
        return e;
    }

    /** One who has come out of the night like any other, and belongs to nobody. */
    static <T extends MobEntity> T comes(EntityType<T> type, double dx, double dz, boolean thinks) {
        T e = type.create(ow);
        e.refreshPositionAndAngles(at.getX() + 0.5 + dx, Y, at.getZ() + 0.5 + dz, 0.0F, 0.0F);
        e.setAiDisabled(!thinks);
        ow.spawnEntity(e);
        return e;
    }

    static int dropped(Item what) {
        return ow.getEntitiesByClass(ItemEntity.class, new Box(at).expand(40.0), e -> e.getStack().isOf(what)).stream().mapToInt(e -> e.getStack().getCount()).sum();
    }

    /** Uses what is in the hand on the top of a block. */
    static ActionResult use(ItemStack what, BlockPos on) {
        p.getInventory().setStack(p.getInventory().selectedSlot, what);
        BlockHitResult hit = new BlockHitResult(new Vec3d(on.getX() + 0.5, on.getY() + 1.0, on.getZ() + 0.5), Direction.UP, on, false);
        ActionResult r = p.getWorld().getBlockState(on).onUse(p.getWorld(), p, Hand.MAIN_HAND, hit);
        return r.isAccepted() || what.isEmpty() ? r : what.useOnBlock(new ItemUsageContext(p, Hand.MAIN_HAND, hit));
    }

    static CraftingRecipe recipe(CraftingInventory grid, Item... what) {
        for (int i = 0; i < what.length; i++) {
            grid.setStack(i, new ItemStack(what[i]));
        }
        return server.getRecipeManager().getFirstMatch(RecipeType.CRAFTING, grid, ow).orElse(null);
    }

    static CraftingInventory grid() {
        return new CraftingInventory(new PlayerScreenHandler(p.getInventory(), true, p), 3, 3);
    }

    static void check(String name, boolean ok) {
        DevDeepDoor.check(name, () -> ok);
    }

    static void check(String name, java.util.function.BooleanSupplier ok) {
        DevDeepDoor.check(name, ok);
    }

    static boolean deed(String name) {
        return p.getAdvancementTracker().getProgress(server.getAdvancementLoader().get(Dreamrift.id("deeds/" + name))).isDone();
    }

    /** Has them and their double agree, or fall out again. */
    private static void peace(boolean made) {
        Dreamer d = DreamerState.of(p);
        NbtCompound n = d.memory.getCompound("waking");
        n.putBoolean("passed", made);
        d.memory.put("waking", n);
    }

    public static void script(MinecraftServer s, Set<String> skip) {
        boolean eight = !skip.contains("g8"), nine = !skip.contains("g9");
        if (!eight && !nine) {
            return;
        }
        server = s;
        after(2, () -> {
            p = DevDeepDoor.player();
            ow = DevDeepDoor.overworld();
            Y = DevDeepDoor.ground();
            at = new BlockPos(24, Y, 24);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.clearStatusEffects();
            p.setHealth(20.0F);
            pockets.clear();
            for (int i = 0; i < p.getInventory().size(); i++) {
                pockets.add(p.getInventory().getStack(i).copy());
            }
            p.getInventory().clear();
            slot = p.getInventory().selectedSlot;
            p.getInventory().selectedSlot = 0;
            Dreamer d = DreamerState.of(p);
            waking = d.memory.contains("waking") ? d.memory.getCompound("waking").copy() : null;
            ow.setWeather(1000000, 0, false, false);
            for (int cx = -1; cx <= 3; cx++) {
                for (int cz = -1; cz <= 3; cz++) {
                    ow.setChunkForced(cx, cz, true);
                }
            }
            p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 30.5, 0.0F, 0.0F);
            lives = true;
        });
        until("the ground of the shadow and the storyteller is there", 1200, () -> {
            for (int cx = -1; cx <= 3; cx++) {
                for (int cz = -1; cz <= 3; cz++) {
                    if (!ow.shouldTickEntity(new BlockPos(cx * 16 + 8, Y, cz * 16 + 8))) {
                        return false;
                    }
                }
            }
            return true;
        });
        if (eight) {
            shadow();
        }
        if (nine) {
            tale();
        }
        after(5, () -> {
            clear(26);
            lives = false;
            hand.clear();
            p.clearStatusEffects();
            p.setSneaking(false);
            for (int i = 0; i < pockets.size(); i++) {
                p.getInventory().setStack(i, pockets.get(i));
            }
            p.getInventory().selectedSlot = slot;
            Dreamer d = DreamerState.of(p);
            if (waking == null) {
                d.memory.remove("waking");
            } else {
                d.memory.put("waking", waking);
            }
            p.teleport(ow, 0.5, Y, 0.5, 0.0F, 0.0F);
            hour(1000L);
        });
    }

    // ------------------------------------------------------------------------------------------------ one's own shadow

    private static PinnedShadowEntity it() {
        return Shadows.of(p.getUuid());
    }

    private static boolean out() {
        return it() != null && !it().isRemoved() && it().going() == PinnedShadowEntity.STAYS;
    }

    private static int pins() {
        return p.getInventory().count(ShadeGuards.SHADOW_PIN);
    }

    /** Pins it down in the middle of the field, or this far from it. */
    private static boolean pin(int dx, int dz) {
        p.getInventory().clear();
        return use(new ItemStack(ShadeGuards.SHADOW_PIN), at.add(dx, -1, dz)).isAccepted();
    }

    /** Pins it to the top of this block, so far from its corner. */
    private static boolean pin(BlockPos on, double dx, double dz) {
        p.getInventory().clear();
        ItemStack one = new ItemStack(ShadeGuards.SHADOW_PIN);
        holds(one);
        Vec3d hit = new Vec3d(on.getX() + dx, on.getY() + ow.getBlockState(on).getOutlineShape(ow, on).getMax(Direction.Axis.Y), on.getZ() + dz);
        return one.useOnBlock(new ItemUsageContext(p, Hand.MAIN_HAND, new BlockHitResult(hit, Direction.UP, on, false))).isAccepted();
    }

    private static void swing() {
        hand.add(() -> p.swingHand(Hand.MAIN_HAND));
    }

    private static void holds(ItemStack what) {
        p.getInventory().setStack(p.getInventory().selectedSlot, what);
    }

    /** Whoever of these words has just been told over the hotbar. */
    private static boolean said(String what) {
        List<String> said = DevDeepDoor.told(p);
        boolean is = said.size() == 1 && said.get(0).startsWith("over the hotbar: ");
        if (!is) {
            note("the shadow: said, where " + what + " was looked for: " + said);
        }
        return is;
    }

    private static void shadow() {
        after(2, () -> {
            clear(26);
            hour(15000L);
            peace(false);
            CraftingInventory grid = grid();
            CraftingRecipe r = recipe(grid, Items.AIR, Registries.ITEM.get(Dreamrift.id("double_trophy")), Items.AIR, ModItems.NIGHTMARE_SCRAP, Items.IRON_INGOT, ModItems.NIGHTMARE_SCRAP, Items.AIR, Items.IRON_NUGGET, Items.AIR);
            ItemStack made = r == null ? ItemStack.EMPTY : r.craft(grid, server.getRegistryManager());
            check("two pins are made of iron and the scraps of nightmares, and the cup of the Double stays whole", () -> made.isOf(ShadeGuards.SHADOW_PIN) && made.getCount() == 2 && r.getRemainder(grid).get(1).isOf(Registries.ITEM.get(Dreamrift.id("double_trophy"))));
            DevDeepDoor.told(p);
            boolean pinned = pin(0, 0);
            check("whoever has not made peace with their double has a shadow that does not hold", !pinned && said("not yet") && it() == null && pins() == 1);
            peace(true);
            hour(6000L);
        });
        after(3, () -> {
            DevDeepDoor.told(p);
            boolean pinned = pin(0, 0);
            check("by day it is too bright for it", !pinned && said("too bright") && it() == null && pins() == 1);
            hour(15000L);
        });
        after(3, () -> {
            boolean pinned = pin(0, 0);
            check("by night it is pinned down, and that is the pin gone", pinned && out() && pins() == 0 && Shadows.without(DreamerState.of(p)));
            check("it is on the roll", Muster.of(server, p.getUuid()) == 1 && "entity.dreamrift.pinned_shadow".equals(Muster.who(ow, at)));
            check("whoever has done it has a chapter about it", Sonnik.knows(DreamerState.of(p), "guard_shadow"));
            DevDeepDoor.told(p);
            check("nobody has two of them", !pin(3, 0) && said("without") && pins() == 1);
            p.getInventory().clear();
        });
        after(3, () -> {
            // ---- what will do for a floor
            it().interact(p, Hand.MAIN_HAND);
            for (BlockState floor : new BlockState[]{Blocks.GLASS.getDefaultState(), Blocks.OAK_SLAB.getDefaultState(), Blocks.DIRT_PATH.getDefaultState(), Blocks.SNOW.getDefaultState(), Blocks.WHITE_CARPET.getDefaultState()}) {
                ow.setBlockState(at, floor, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                double top = floor.getOutlineShape(ow, at).getMax(Direction.Axis.Y);
                check("it is pinned to " + Registries.BLOCK.getId(floor.getBlock()).getPath(), pin(at, 0.5, 0.5) && out() && Math.abs(it().getY() - at.getY() - top) < 0.001);
                if (!floor.isOf(Blocks.WHITE_CARPET)) {
                    it().interact(p, Hand.MAIN_HAND);
                }
            }
        });
        after(25, () -> {
            check("and stays there, on a carpet as on the bare ground", out());
            check("every pin that was pulled out has come back", pins() == 5);
            Muster.enter(ow, at, p.getUuid(), "block.dreamrift.hungry_rug");
            it().enters(ow);
            check("where another guard is on the roll with this place that one keeps its line", "block.dreamrift.hungry_rug".equals(Muster.who(ow, at)));
            Muster.leave(ow, at);
            it().enters(ow);
            it().interact(p, Hand.MAIN_HAND);
            ow.setBlockState(at, Blocks.CHEST.getDefaultState());
            check("a chest is no floor", !pin(at, 0.5, 0.5) && !out());
            for (int y = 0; y < 3; y++) {
                ow.setBlockState(at.add(0, y, 0), Blocks.AIR.getDefaultState());
                ow.setBlockState(at.add(1, y, 0), Blocks.STONE.getDefaultState());
            }
            check("hard by a wall there is room for it as well", pin(at.down(), 0.97, 0.5) && out());
            for (int y = 0; y < 3; y++) {
                ow.setBlockState(at.add(1, y, 0), Blocks.AIR.getDefaultState());
            }
            it().interact(p, Hand.MAIN_HAND);
            check("and once more in the middle", pin(0, 0) && out());
        });
        after(25, () -> {
            check("and so have these two", pins() == 2);
            p.getInventory().clear();
            p.setYaw(137.0F);
            p.setPitch(20.0F);
            p.setSneaking(true);
        });
        after(PinnedShadowEntity.LATE - 3, () -> check("it is a moment behind", () -> Math.abs(it().getYaw() - 137.0F) > 5.0F && !it().is(PinnedShadowEntity.SNEAKS)));
        after(6, () -> {
            check("and then it is as they were", Math.abs(it().getYaw() - 137.0F) < 1.0F && Math.abs(it().getPitch() - 20.0F) < 1.0F && it().is(PinnedShadowEntity.SNEAKS));
            check("while nobody is about it lies", !it().up());
            check("an arrow flies through it", it().canHit() && !it().canBeHitByProjectile());
            p.setSneaking(false);
            p.setYaw(0.0F);
            p.setPitch(0.0F);
            holds(new ItemStack(Items.DIAMOND_SWORD));
            one = stand(EntityType.HUSK, 2.0, 0.0, false);
            two = stand(EntityType.COW, -1.5, 0.0, false);
        });
        after(30, () -> {
            check("when a monster comes it gets up", it().up());
            check("by itself it does nothing", one.getHealth() == one.getMaxHealth());
            check("it holds what they hold", it().worn(net.minecraft.entity.EquipmentSlot.MAINHAND).isOf(Items.DIAMOND_SWORD));
            swing();
        });
        after(PinnedShadowEntity.LATE - 2, () -> check("they strike, and for a moment nothing comes of it", one.getHealth() == one.getMaxHealth()));
        after(5, () -> {
            float lost = one.getMaxHealth() - one.getHealth();
            note("the shadow: a blow with a diamond sword, seven, came to " + lost);
            check("then it has struck, half as hard as they would have", lost > 3.3F && lost < 3.55F);
            check("it is turned to whom it has struck", it().at() == one && Math.abs(net.minecraft.util.math.MathHelper.wrapDegrees(it().getYaw() + 90.0F)) < 3.0F);
            check("nobody stands behind that blow, and beasts are let be", one.getAttacker() == null && one.getPrimeAdversary() == null && two.getHealth() == two.getMaxHealth());
            check("that is a deed", deed("shadow_struck"));
            one.discard();
            one = stand(EntityType.HUSK, 2.0, 0.0, false);
            one.setCustomName(net.minecraft.text.Text.literal("Fred"));
        });
        after(30, DevShadeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            check("whoever has a name is somebody's, and no guard lays a hand on them", !Foes.monster(one) && one.getHealth() == one.getMaxHealth());
            one.discard();
        });
        // ---- a tired arm
        after(30, DevShadeGuards::swing);
        after(4, DevShadeGuards::swing);
        after(PinnedShadowEntity.LATE - 2, () -> one = stand(EntityType.HUSK, 2.0, 0.0, false));
        after(8, () -> {
            float lost = one.getMaxHealth() - one.getHealth();
            note("the shadow: a second blow four ticks after the first came to " + lost);
            check("a tired arm strikes as feebly there as here", lost > 0.3F && lost < 1.9F);
            one.setHealth(1.0F);
        });
        after(30, DevShadeGuards::swing);
        after(PinnedShadowEntity.LATE + 30, () -> {
            check("whom it has killed nobody has the good of", one.isDead() && ow.getEntitiesByClass(ExperienceOrbEntity.class, new Box(at).expand(20.0), e -> true).isEmpty());
            // ---- behind a wall
            clear(20);
        });
        after(3, () -> {
            check("what is cleared away takes no shadow with it that is written down", Shadows.without(DreamerState.of(p)));
            Shadows.back(server, p.getUuid());
        });
        after(25, () -> {
            check("and the pin of one that is lost comes back", pins() == 1 && !Shadows.without(DreamerState.of(p)));
            check("pinned again", pin(0, 0));
            for (int y = 0; y < 3; y++) {
                for (int z = -2; z <= 2; z++) {
                    ow.setBlockState(at.add(1, y, z), Blocks.STONE.getDefaultState());
                }
            }
            one = stand(EntityType.HUSK, 2.0, 0.0, false);
            holds(new ItemStack(Items.DIAMOND_SWORD));
        });
        after(30, DevShadeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            check("through a wall it strikes nobody", one.getHealth() == one.getMaxHealth());
            clearBlocks();
            // ---- while something great is about
            one.refreshPositionAndAngles(at.getX() + 2.5, Y, at.getZ() + 0.5, 0.0F, 0.0F);
            two = stand(ModEntities.NIGHT_TERROR, 20.0, 0.0, false);
        });
        after(30, DevShadeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            check("while a boss is about it strikes nobody, and lies", one.getHealth() == one.getMaxHealth() && !it().up());
            two.discard();
            p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 90.5, 0.0F, 0.0F);
        });
        after(30, DevShadeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            check("where nobody is whom it could guard it does nothing", one.getHealth() == one.getMaxHealth());
            p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 30.5, 0.0F, 0.0F);
        });
        after(30, DevShadeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            check("and when they are back it does again", one.getHealth() < one.getMaxHealth());
            // ---- a bow
            one.discard();
            one = stand(EntityType.HUSK, 10.0, 0.0, false);
            holds(new ItemStack(Items.BOW));
        });
        after(30, () -> hand.add(() -> {
            ArrowEntity a = new ArrowEntity(ow, p);
            a.setVelocity(p, 0.0F, 0.0F, 0.0F, 3.0F, 0.0F);
            ow.spawnEntity(a);
        }));
        after(4, () -> check("an arrow has a shadow too, a moment later", ow.getEntitiesByClass(ShadowShotEntity.class, new Box(at).expand(30.0), e -> true).isEmpty() && one.getHealth() == one.getMaxHealth()));
        after(PinnedShadowEntity.LATE + 8, () -> {
            float lost = one.getMaxHealth() - one.getHealth();
            note("the shadow: an arrow at full draw, six, came to " + lost);
            check("and it hits half as hard", lost > 2.6F && lost < 3.05F);
            // ---- a bare hand
            one.discard();
            clearBlocks();
            p.getInventory().clear();
            ow.setBlockState(at.add(0, 1, 2), Blocks.STONE.getDefaultState());
            ow.setBlockState(at.add(0, 1, 1), Blocks.LEVER.getDefaultState().with(net.minecraft.block.LeverBlock.FACE, net.minecraft.block.enums.WallMountLocation.WALL).with(net.minecraft.block.LeverBlock.FACING, Direction.NORTH));
        });
        after(30, DevShadeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            check("with an empty hand it moves the lever before it", ow.getBlockState(at.add(0, 1, 1)).get(net.minecraft.block.LeverBlock.POWERED));
            check("but it goes into nobody's chests", !Blocks.CHEST.getDefaultState().isIn(ShadeGuards.PRESSES) && Blocks.OAK_DOOR.getDefaultState().isIn(ShadeGuards.PRESSES) && Blocks.BELL.getDefaultState().isIn(ShadeGuards.PRESSES)
                && Blocks.STONE_BUTTON.getDefaultState().isIn(ShadeGuards.PRESSES));
            holds(new ItemStack(Items.STICK));
        });
        after(30, DevShadeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            check("and with something in its hand it does not", ow.getBlockState(at.add(0, 1, 1)).get(net.minecraft.block.LeverBlock.POWERED));
            holds(ItemStack.EMPTY);
        });
        after(30, DevShadeGuards::swing);
        after(3, () -> holds(new ItemStack(Items.STICK)));
        after(PinnedShadowEntity.LATE + 1, () -> {
            check("nor if they have taken something in their hand since", ow.getBlockState(at.add(0, 1, 1)).get(net.minecraft.block.LeverBlock.POWERED));
            clearBlocks();
            // ---- somebody else
            her = DevDeepDoor.fake(server, "Stranger");
            her.teleport(ow, at.getX() + 2.5, Y, at.getZ() + 0.5, 90.0F, 0.0F);
            her.setHealth(20.0F);
            DevDeepDoor.told(her);
            it().interact(her, Hand.MAIN_HAND);
            check("nobody pulls the pin out of somebody else's", out() && DevDeepDoor.told(her).size() == 1);
            holds(new ItemStack(Items.IRON_SWORD));
            // (nobody can hurt one who has only just come in)
            her.timeUntilRegen = 0;
        });
        after(30, DevShadeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            check("a stranger is no enemy", her.getHealth() == 20.0F);
            Foes.mark(her, 200);
        });
        after(30, DevShadeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            boolean war = server.isPvpEnabled() && com.windykindy49.dreamrift.core.Rules.mode() != com.windykindy49.dreamrift.core.Rules.Mode.PEACEFUL;
            note("the shadow: a stranger who has been pointed out has " + her.getHealth() + ", players may fight here: " + war);
            check("unless they have been pointed out, and players may fight", !war && her.getHealth() == 20.0F || war && (her.getHealth() < 20.0F || her.isInvulnerableTo(ShadeGuards.byShadow(ow)) || her.getHealth() == 20.0F));
            server.getPlayerManager().remove(her);
            her.discard();
            // ---- light
            ow.setBlockState(at.add(1, 0, 0), Blocks.TORCH.getDefaultState());
        });
        until("a torch wipes it out", 60, () -> it() == null || it().going() == PinnedShadowEntity.WIPED);
        after(30, () -> {
            check("the pin is left lying", dropped(ShadeGuards.SHADOW_PIN) == 1 && pins() == 0);
            check("it is on the roll no more", Muster.of(server, p.getUuid()) == 0);
            check("and there is none till the morning", Shadows.without(DreamerState.of(p)) && it() == null);
            clear(20);
            DevDeepDoor.told(p);
            check("nor can one be pinned down", !pin(0, 0) && said("without"));
            p.getInventory().clear();
            // (where the sun has been told to stand still there is no morning, and yet one comes)
            net.minecraft.world.GameRules.BooleanRule sun = ow.getGameRules().get(net.minecraft.world.GameRules.DO_DAYLIGHT_CYCLE);
            boolean goes = sun.get();
            sun.set(true, server);
            long a = com.windykindy49.dreamrift.guard.night.Grounds.morning(ow);
            sun.set(false, server);
            long b = com.windykindy49.dreamrift.guard.night.Grounds.morning(ow);
            sun.set(goes, server);
            check("a morning is waited for by the sun, or, if that stands still, by the clock", a == com.windykindy49.dreamrift.guard.night.Grounds.day(ow) && b - (1L << 40) == ow.getTime() / 24000L);
            hour(23200L);
        });
        after(30, () -> {
            check("in the morning they have one again, and no pin but the one that lay there", !Shadows.without(DreamerState.of(p)) && pins() == 0);
            hour(15000L);
        });
        // ---- the ways it comes back
        after(3, () -> check("the next night it holds again", pin(0, 0) && out()));
        after(20, () -> hour(23200L));
        after(50, () -> {
            check("the first light brings it home, and the pin with it", it() == null && pins() == 1 && !Shadows.without(DreamerState.of(p)) && Muster.of(server, p.getUuid()) == 0);
            hour(15000L);
        });
        after(3, () -> check("and again", pin(0, 0) && out()));
        after(20, () -> {
            day = ow.getTimeOfDay();
            ow.setTimeOfDay(day - 48000L);
        });
        after(50, () -> {
            check("a day of long ago is another day as well: it is home", it() == null && pins() == 1 && !Shadows.without(DreamerState.of(p)));
            ow.setTimeOfDay(day);
        });
        after(3, () -> check("and again", pin(0, 0) && out()));
        after(20, () -> {
            p.getInventory().clear();
            check("pulled out by whoever has put it in", it().interact(p, Hand.MAIN_HAND).isAccepted());
        });
        after(45, () -> {
            check("it goes home at once", it() == null && pins() == 1 && !Shadows.without(DreamerState.of(p)));
            check("and again", pin(0, 0) && out());
        });
        after(20, () -> {
            p.getInventory().clear();
            Shadows.leaves(server, p);
        });
        after(45, () -> {
            check("whoever leaves the game takes it along", it() == null && pins() == 1 && !Shadows.without(DreamerState.of(p)));
            check("and again", pin(0, 0) && out());
        });
        after(10, () -> ow.createExplosion(null, at.getX() + 5.0, Y + 0.5, at.getZ() + 0.5, 2.0F, World.ExplosionSourceType.NONE));
        after(5, () -> {
            check("a flash wipes it out like a torch", it() == null || it().going() == PinnedShadowEntity.WIPED);
            Shadows.back(server, p.getUuid());
        });
        after(45, () -> {
            clear(20);
            check("and again", pin(0, 0) && out());
        });
        after(10, () -> {
            LightningEntity bolt = EntityType.LIGHTNING_BOLT.create(ow);
            bolt.refreshPositionAfterTeleport(at.getX() + 8.5, Y, at.getZ() + 0.5);
            bolt.setCosmetic(true);
            ow.spawnEntity(bolt);
        });
        after(5, () -> {
            check("and so does lightning", it() == null || it().going() == PinnedShadowEntity.WIPED);
            Shadows.back(server, p.getUuid());
        });
        after(45, () -> {
            clear(20);
            check("without a floor there is nothing to be pinned to", pin(0, 0) && out());
            ow.setBlockState(at.down(), Blocks.AIR.getDefaultState());
        });
        after(45, () -> {
            check("it goes home then", it() == null && pins() == 1);
            clear(20);
            // ---- while they dream
            p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 5.5, 180.0F, 0.0F);
            check("and again, by one's bed", pin(0, 0) && out());
            quiet = Nightmares.quiet;
            Nightmares.quiet = true;
            Dreamer d = DreamerState.of(p);
            d.badDream = false;
            d.badRule = "";
            holds(new ItemStack(Items.DIAMOND_SWORD));
            lives = false;
            check("they fall asleep by it", SleepManager.fallAsleep(p, false));
        });
        until("they dream", 1200, () -> SleepManager.isDreaming(p) && p.getServerWorld() != ow && p.getServerWorld().shouldTickEntity(p.getBlockPos()));
        after(10, () -> {
            lives = true;
            check("it stays where it is", out() && it().getWorld() == ow);
            one = stand(EntityType.HUSK, 2.0, 0.0, false);
            note("the shadow: in the dream they hold " + p.getMainHandStack());
            holds(new ItemStack(Items.DIAMOND_SWORD));
        });
        after(40, DevShadeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            note("the shadow: a blow in a dream has left the husk outside " + one.getHealth() + " of " + one.getMaxHealth());
            check("whoever strikes in a dream strikes outside, by their shadow", one.getHealth() < one.getMaxHealth());
            holds(ItemStack.EMPTY);
            lives = false;
            day = com.windykindy49.dreamrift.guard.night.Grounds.day(ow);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            Nightmares.quiet = quiet;
            p.clearStatusEffects();
            p.setHealth(20.0F);
        });
        after(20, () -> {
            p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 30.5, 0.0F, 0.0F);
            lives = true;
            boolean morning = com.windykindy49.dreamrift.guard.night.Grounds.day(ow) > day;
            note("the shadow: after waking it is " + ow.getTimeOfDay() % 24000L + ", a new day: " + morning + ", and it is " + (out() ? "at its post" : "gone") + ", pins " + pins());
            check("after waking it is still at its post, unless they have slept till morning", morning ? !out() && !Shadows.without(DreamerState.of(p)) : out());
            one.discard();
            hour(15000L);
        });
        after(45, () -> {
            clear(20);
            Shadows.back(server, p.getUuid());
            check("one more night", pin(0, 0) && out());
        });
        after(3, () -> {
            long t = System.nanoTime();
            for (int k = 0; k < 2000; k++) {
                it().tick();
            }
            note("the guards: a pinned shadow takes " + String.format("%.4f", (System.nanoTime() - t) / 2000.0 / 1.0E6) + " ms a tick");
            for (int i = 0; i < 100; i++) {
                double a = i * 2.4, r = 3.0 + i * 37 % 100 * 0.1;
                stand(EntityType.HUSK, Math.cos(a) * r, Math.sin(a) * r, false);
            }
        });
        after(3, () -> {
            Vec3d eyes = Vec3d.ofCenter(at.up());
            int[] asked = new int[1];
            long t = System.nanoTime();
            for (int k = 0; k < 20; k++) {
                Foes.first(ow, eyes, 16.0, e -> {
                    asked[0]++;
                    return Foes.monster(e) && com.windykindy49.dreamrift.guard.Through.sees(ow, eyes, e);
                });
            }
            note("the guards: twenty that look for one enemy among a hundred ask " + asked[0] + " times whether one is to be seen, and take " + String.format("%.3f", (System.nanoTime() - t) / 1.0E6) + " ms together");
            check("they ask that of few", asked[0] >= 20 && asked[0] < 20 * 40);
        });
        after(3, () -> {
            clear(20);
            Shadows.back(server, p.getUuid());
        });
        after(25, () -> p.getInventory().clear());
    }

    private static boolean quiet;
    private static long day;

// ------------------------------------------------------------------------------------------------ the teller of tales
    private static final List<MobEntity> guests = new ArrayList<>();
    private static int page;
    private static Set<String> knew;

    private static StorytellerEntity stand() {
        return ow.getBlockEntity(at) instanceof StorytellerEntity e ? e : null;
    }

    /** A second one, some blocks off. */
    private static StorytellerEntity other() {
        return ow.getBlockEntity(at.add(0, 0, 5)) instanceof StorytellerEntity e ? e : null;
    }

    /** A signed book with these pages. */
    private static ItemStack book(String... pages) {
        ItemStack b = new ItemStack(Items.WRITTEN_BOOK);
        net.minecraft.nbt.NbtList list = new net.minecraft.nbt.NbtList();
        for (String s : pages) {
            list.add(net.minecraft.nbt.NbtString.of(net.minecraft.text.Text.Serializer.toJson(net.minecraft.text.Text.literal(s))));
        }
        b.getOrCreateNbt().put("pages", list);
        b.getNbt().putString("title", "Tale");
        b.getNbt().putString("author", "Dreamer");
        return b;
    }

    /** A story of so many pages, none like another; {@code which} makes it another story. */
    static ItemStack tale(String which, int pages) {
        String[] s = new String[pages];
        for (int i = 0; i < pages; i++) {
            s[i] = "Once upon a time, and it was the time of the " + which + ", there lived in house number " + (i + 1) + " somebody who could not sleep.";
        }
        return book(s);
    }

    /** With this in its hand the player lays that hand on the stand. */
    private static void lay(ItemStack what) {
        p.getInventory().clear();
        holds(what);
        BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(at), Direction.UP, at, false);
        ow.getBlockState(at).onUse(ow, p, Hand.MAIN_HAND, hit);
    }

    private static void known(boolean whole) {
        Dreamer d = DreamerState.of(p);
        for (int i = 1; i <= com.windykindy49.dreamrift.core.FirstDreamer.PAGES; i++) {
            if (whole) {
                d.known.add("story." + i);
            } else {
                d.known.remove("story." + i);
            }
        }
    }

    private static void guests(int n, double far) {
        guests.clear();
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * i / n;
            guests.add(comes(EntityType.HUSK, Math.cos(a) * far, Math.sin(a) * far, true));
        }
    }

    private static int listen() {
        return (int)guests.stream().filter(Tales::listens).count();
    }

    private static void tale() {
        after(2, () -> {
            clear(26);
            Tales.forget(ow);
            page = StorytellerEntity.PAGE;
            StorytellerEntity.PAGE = 70;
            hour(15000L);
            // (near enough that nobody vanishes by themselves; and whoever is not called to the story comes for them, but does them nothing)
            p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 22.5, 0.0F, 0.0F);
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.RESISTANCE, 1000000, 4, false, false));
            knew = new java.util.HashSet<>(DreamerState.of(p).known);
            known(false);
            CraftingInventory grid = grid();
            CraftingRecipe r = recipe(grid, Items.AIR, ModItems.DREAM_ESSENCE, Items.AIR, ModItems.SONNIK_PAGE, Items.LECTERN, ModItems.SONNIK_PAGE, Items.AIR, ModItems.SLEEP_PLANKS, Items.AIR);
            check("a storyteller is made of a lectern and what dreams are written on", r != null && r.craft(grid, server.getRegistryManager()).isOf(ShadeGuards.STORYTELLER_ITEM));
            p.getInventory().clear();
            check("it is set down, and is on the roll", use(new ItemStack(ShadeGuards.STORYTELLER_ITEM), at.down()).isAccepted() && stand() != null && "block.dreamrift.storyteller".equals(Muster.who(ow, at)));
            DevDeepDoor.told(p);
            lay(tale("moon", 3));
            check("whoever has not read the old story to its end is asked to do that first", said("not finished") && stand().book().isEmpty() && p.getMainHandStack().isOf(Items.WRITTEN_BOOK));
            known(true);
            lay(book("", "Too short.", "   "));
            check("a book with nothing in it is not taken", said("nothing in it") && stand().book().isEmpty());
            String one = "There was a lamp that was afraid of the dark, and so it never went out for anybody.", two = "And there was a dark that was afraid of lamps, and they never met, and that is all.";
            lay(book(one, "", two, one.toUpperCase(java.util.Locale.ROOT), "Hm.", "What the lamp dreamt of when it did sleep at last nobody has ever been told by it."));
            check("a signed book is taken off one's hand", !stand().book().isEmpty() && p.getMainHandStack().isEmpty() && Sonnik.knows(DreamerState.of(p), "guard_storyteller"));
            check("empty pages do not count, nor two that are alike", Tales.Story.of(stand().book(), 12).pages().size() == 3);
            check("no more is read than can be", Tales.Story.of(tale("many", 30), StorytellerEntity.MOST).pages().size() == StorytellerEntity.MOST);
        });
        after(45, () -> {
            check("while nobody is about it is silent", !stand().telling() && stand().fresh() && ow.getBlockState(at).getComparatorOutput(ow, at) == 0);
            guests(1, 6.0);
            guests.get(0).getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(300.0);
        });
        after(45, () -> {
            check("nor does it begin for one as great as the Wither", !stand().telling());
            guests.get(0).discard();
            guests(5, 8.0);
        });
        until("enemies come, and it begins to read", 60, () -> stand().telling());
        after(12, () -> {
            check("its candle burns, and a comparator knows the page", ow.getBlockState(at).get(Storyteller.TELLS) && ow.getLuminance(at) > 6 && ow.getBlockState(at).getComparatorOutput(ow, at) == 1);
            check("as many are called as it has pages", stand().called() == 3 && listen() == 3);
            check("no guard takes a listener for an enemy; the others it does", guests.stream().noneMatch(e -> Tales.listens(e) && Foes.monster(e)) && guests.stream().filter(Foes::monster).count() == 2);
            ShadowShotEntity shot = new ShadowShotEntity(ow, Vec3d.ofCenter(at.up(2)), guests.stream().filter(Foes::monster).findFirst().orElseThrow(), 1.0F);
            check("and what is shot at the others goes past those who listen", guests.stream().allMatch(e -> shot.canHit(e) != Tales.listens(e)));
        });
        // (whoever cannot get past the others to their place sits down where they are, and that takes them seven seconds)
        until("they come and sit down", 160, () -> stand() != null && stand().sit() == 3);
        after(2, () -> {
            note("the storyteller: they sit " + guests.stream().filter(Tales::listens).map(e -> String.format("%.1f", Math.sqrt(e.squaredDistanceTo(stand().eyes())))).toList() + " blocks off, on page " + stand().page());
            check("close about it, and not in one another's lap", guests.stream().filter(Tales::listens).allMatch(e -> e.squaredDistanceTo(stand().eyes()) < 36.0)
                && guests.stream().filter(Tales::listens).noneMatch(e -> guests.stream().anyMatch(f -> f != e && Tales.listens(f) && f.squaredDistanceTo(e) < 0.6)));
            one = guests.stream().filter(Tales::listens).findFirst().orElseThrow();
            health = (float)one.getX();
        });
        after(20, () -> check("whoever sits stays where they are, and thinks of nobody", () -> Math.abs(one.getX() - health) < 0.02 && one.getTarget() == null));
        until("it turns its pages", 200, () -> stand().page() == 2 && ow.getBlockState(at).getComparatorOutput(ow, at) == 3);
        until("and comes to an end", 200, () -> !stand().telling());
        after(3, () -> {
            check("then its candle is out", !ow.getBlockState(at).get(Storyteller.TELLS) && ow.getBlockState(at).getComparatorOutput(ow, at) == 0);
            check("that is a deed", deed("story_heard"));
            check("whoever has heard it to the end is still nobody's enemy", listen() == 3);
        });
        until("they go home and are gone, and the two others are not", 240, () -> guests.stream().filter(Entity::isRemoved).count() == 3);
        after(2, () -> {
            check("and leave nothing behind", ow.getEntitiesByClass(ExperienceOrbEntity.class, new Box(at).expand(40.0), e -> true).isEmpty() && ow.getEntitiesByClass(ItemEntity.class, new Box(at).expand(40.0), e -> true).isEmpty());
            guests.removeIf(Entity::isRemoved);
            // ---- the same once more
            for (MobEntity e : guests) {
                e.refreshPositionAndAngles(at.getX() + 5.5, Y, at.getZ() + 0.5 + guests.indexOf(e), 0.0F, 0.0F);
            }
        });
        after(60, () -> {
            check("a story is good for as many in a night as it has pages, and for no more", !stand().telling() && !stand().fresh());
            DevDeepDoor.told(p);
            lay(ItemStack.EMPTY);
            check("not even if one asks", !stand().telling() && said("heard already"));
            p.setSneaking(true);
            lay(ItemStack.EMPTY);
            p.setSneaking(false);
            check("crouching, one has one's book back", stand().book().isEmpty() && p.getMainHandStack().isOf(Items.WRITTEN_BOOK));
            lay(tale("sun", 4));
        });
        until("but to another", 60, () -> stand().telling());
        until("and they sit", 160, () -> stand().sit() == 2);
        after(2, () -> {
            // ---- a listener is struck
            one = guests.get(0);
            two = guests.get(1);
            one.damage(ow.getDamageSources().playerAttack(p), 1.0F);
            check("if one of them is struck it is over, for all of them", !stand().telling() && listen() == 0);
            check("and all are after whoever has done it", two.getTarget() == p);
            guests.forEach(Entity::discard);
            lay(ItemStack.EMPTY);
            check("that one is told for tonight, too", !stand().telling());
            p.setSneaking(true);
            lay(ItemStack.EMPTY);
            p.setSneaking(false);
            lay(tale("stars", 5));
            // ---- a signal
            ow.setBlockState(at.east(), Blocks.REDSTONE_BLOCK.getDefaultState());
            Tales.forget(ow);
            guests(1, 5.0);
        });
        after(50, () -> {
            check("a signal of redstone keeps it silent", !stand().telling() && stand().fresh());
            ow.setBlockState(at.east(), Blocks.AIR.getDefaultState());
            two = stand(ModEntities.NIGHT_TERROR, 20.0, 0.0, false);
        });
        after(50, () -> {
            check("and so does a boss", !stand().telling());
            two.discard();
            guests.forEach(Entity::discard);
            // ---- one who has come for the nail, and one who is about to go off
            guests.clear();
            com.windykindy49.dreamrift.entity.SleeplessEntity s = stand(ModEntities.SLEEPLESS, 9.0, 3.0, true);
            s.pullAt(at.add(-14, 0, 0));
            guests.add(s);
            net.minecraft.entity.mob.CreeperEntity c = stand(EntityType.CREEPER, -4.0, 2.0, true);
            c.setFuseSpeed(1);
            guests.add(c);
        });
        until("the Sleepless listen as well, whatever they have come for, and creepers", 200, () -> stand().telling() && stand().sit() == 2);
        after(35, () -> {
            check("nothing goes off meanwhile", guests.get(1).isAlive() && ((net.minecraft.entity.mob.CreeperEntity)guests.get(1)).getFuseSpeed() < 0);
            // ---- something else hurts one of them (whoever has come for the nail only a hand can hurt)
            guests.get(1).damage(ow.getDamageSources().magic(), 1.0F);
            boolean alone = stand().telling() && !Tales.listens(guests.get(1)) && Tales.listens(guests.get(0));
            if (!alone) {
                note("the storyteller: it reads " + stand().telling() + " on page " + stand().page() + ", listens " + guests.stream().map(e -> e.getType().getUntranslatedName() + " " + Tales.listens(e) + " " + e.getHealth()).toList());
            }
            check("whoever is hurt by nobody gets up alone", alone);
            guests.forEach(Entity::discard);
            clear(20);
        });
        // ---- one by one
        after(5, () -> {
            p.getInventory().clear();
            use(new ItemStack(ShadeGuards.STORYTELLER_ITEM), at.down());
            lay(tale("owl", 2));
            guests(1, 4.0);
        });
        until("one comes alone, and it reads to that one", 80, () -> stand().telling());
        until("to the end", 300, () -> !stand().telling());
        until("whoever has heard it goes home", 240, () -> guests.stream().allMatch(Entity::isRemoved));
        after(25, () -> {
            check("and there is a place left in the story", stand().fresh());
            guests(1, 4.0);
        });
        until("so that it is read to the next one, too", 80, () -> stand().telling());
        until("and to the end again", 300, () -> !stand().telling());
        after(25, () -> {
            check("then as many have heard it as it has pages", !stand().fresh());
            guests.forEach(Entity::discard);
            clear(20);
        });
        // ---- two that have the same book
        after(5, () -> {
            p.getInventory().clear();
            use(new ItemStack(ShadeGuards.STORYTELLER_ITEM), at.down());
            lay(tale("twins", 3));
            use(new ItemStack(ShadeGuards.STORYTELLER_ITEM), at.add(0, -1, 5));
            check("a copy of a book is laid on another stand", other() != null && other().takes(tale("twins", 3)) && other().fresh() && stand().fresh());
            guests(6, 4.0);
        });
        until("somebody comes to listen", 80, () -> listen() > 0);
        after(25, () -> {
            check("the two of them have no more places than one", listen() == 3 && stand().called() + other().called() == 3 && !stand().fresh() && !other().fresh());
            StorytellerEntity reads = stand().telling() ? stand() : other();
            check("so that only one of them reads", stand().telling() != other().telling());
            ow.setBlockState(reads.getPos(), Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL | Block.SKIP_DROPS);
            check("if that is taken away they all get up", listen() == 0);
        });
        after(30, () -> {
            StorytellerEntity left = stand() != null ? stand() : other();
            check("and whoever has heard how it begins is not told it again by the other", !left.telling() && !left.fresh());
            guests.forEach(Entity::discard);
            clear(20);
        });
        // ---- for the pleasure of it
        after(5, () -> {
            p.getInventory().clear();
            use(new ItemStack(ShadeGuards.STORYTELLER_ITEM), at.down());
            lay(tale("village", 5));
            guests.clear();
            net.minecraft.entity.passive.VillagerEntity big = stand(EntityType.VILLAGER, 4.0, 1.0, true), small = stand(EntityType.VILLAGER, -4.0, 1.0, true);
            small.setBaby(true);
            guests.add(big);
            guests.add(small);
            hour(2000L);
        });
        after(40, () -> {
            check("for villagers it does not open by itself", !stand().telling());
            lay(ItemStack.EMPTY);
            check("but if one asks it to", stand().telling());
        });
        until("they come, big and small", 160, () -> stand().sit() == 2);
        until("and hear it out", 600, () -> !stand().telling());
        after(5, () -> {
            net.minecraft.entity.passive.VillagerEntity v = (net.minecraft.entity.passive.VillagerEntity)guests.get(0);
            note("the storyteller: a villager who has heard five pages thinks of its owner " + v.getReputation(p));
            check("they think well of whoever it belongs to, and stay", v.getReputation(p) == 5 && guests.stream().noneMatch(Entity::isRemoved) && listen() == 0);
            guests.forEach(Entity::discard);
            check("it is a new day, and it is told for it", !stand().fresh());
            hour(2000L);
        });
        after(30, () -> {
            check("the next day they have forgotten it", stand().fresh());
            long t = System.nanoTime();
            for (int k = 0; k < 2000; k++) {
                StorytellerEntity.tick(ow, at, ow.getBlockState(at), stand());
            }
            note("the guards: a storyteller at rest takes " + String.format("%.4f", (System.nanoTime() - t) / 2000.0 / 1.0E6) + " ms a tick");
            // (blown up it may leave nothing of itself; and one whose guards keep what they have must not be the worse off for that)
            Dreamer him = DreamerState.of(p);
            String bogey = him.memory.getString("bogey");
            for (String beaten : new String[]{"", "beaten"}) {
                him.memory.putString("bogey", beaten);
                List<ItemStack> left = ow.getBlockState(at).getDroppedStacks(new net.minecraft.loot.context.LootContextParameterSet.Builder(ow).add(net.minecraft.loot.context.LootContextParameters.ORIGIN, Vec3d.ofCenter(at))
                    .add(net.minecraft.loot.context.LootContextParameters.TOOL, ItemStack.EMPTY).add(net.minecraft.loot.context.LootContextParameters.EXPLOSION_RADIUS, 1000000.0F)
                    .add(net.minecraft.loot.context.LootContextParameters.BLOCK_ENTITY, stand()));
                check("blown to pieces it leaves the book, whoever has set it" + (beaten.isEmpty() ? "" : ", and if they have beaten the Bogey"), left.stream().filter(b -> b.isOf(Items.WRITTEN_BOOK)).count() == 1);
            }
            him.memory.putString("bogey", bogey);
            Block.dropStacks(ow.getBlockState(at), ow, at, stand(), p, ItemStack.EMPTY);
            ow.setBlockState(at, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL | Block.SKIP_DROPS);
            check("broken, it leaves itself and the book", dropped(ShadeGuards.STORYTELLER_ITEM) == 1 && dropped(Items.WRITTEN_BOOK) == 1);
            check("and is on the roll no more", Muster.who(ow, at) == null && Muster.of(server, p.getUuid()) == 0);
            clear(20);
            StorytellerEntity.PAGE = page;
            Tales.forget(ow);
            Dreamer d = DreamerState.of(p);
            d.known.clear();
            d.known.addAll(knew);
        });
    }

    private static void clearBlocks() {
        for (BlockPos q : BlockPos.iterate(at.add(-6, 0, -6), at.add(6, 4, 6))) {
            if (!ow.getBlockState(q).isAir()) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            }
        }
    }
}
