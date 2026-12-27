package com.windykindy49.dreamrift.guard.strange;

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

/** The two stranger ones that stand guard: g8, one's own shadow; g9, the storyteller. */
public final class DevStrangeGuards {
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

    private DevStrangeGuards() {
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
        T e = type.create(ow);
        e.refreshPositionAndAngles(at.getX() + 0.5 + dx, Y, at.getZ() + 0.5 + dz, 0.0F, 0.0F);
        e.setAiDisabled(!thinks);
        e.setPersistent();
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
        boolean eight = !skip.contains("g8");
        if (!eight) {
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
        until("the ground of the stranger guards is there", 1200, () -> {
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
        return p.getInventory().count(StrangeGuards.SHADOW_PIN);
    }

    /** Pins it down in the middle of the field, or this far from it. */
    private static boolean pin(int dx, int dz) {
        p.getInventory().clear();
        return use(new ItemStack(StrangeGuards.SHADOW_PIN), at.add(dx, -1, dz)).isAccepted();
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
            check("two pins are made of iron and the scraps of nightmares, and the cup of the Double stays whole", () -> made.isOf(StrangeGuards.SHADOW_PIN) && made.getCount() == 2 && r.getRemainder(grid).get(1).isOf(Registries.ITEM.get(Dreamrift.id("double_trophy"))));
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
            p.setYaw(137.0F);
            p.setPitch(20.0F);
            p.setSneaking(true);
        });
        after(PinnedShadowEntity.LATE - 3, () -> check("it is a moment behind", () -> Math.abs(it().getYaw() - 137.0F) > 5.0F && !it().is(PinnedShadowEntity.SNEAKS)));
        after(6, () -> {
            check("and then it is as they were", Math.abs(it().getYaw() - 137.0F) < 1.0F && Math.abs(it().getPitch() - 20.0F) < 1.0F && it().is(PinnedShadowEntity.SNEAKS));
            check("while nobody is about it lies", !it().up());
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
        });
        // ---- a tired arm
        after(30, DevStrangeGuards::swing);
        after(4, DevStrangeGuards::swing);
        after(PinnedShadowEntity.LATE - 2, () -> one = stand(EntityType.HUSK, 2.0, 0.0, false));
        after(8, () -> {
            float lost = one.getMaxHealth() - one.getHealth();
            note("the shadow: a second blow four ticks after the first came to " + lost);
            check("a tired arm strikes as feebly there as here", lost > 0.3F && lost < 1.9F);
            one.setHealth(1.0F);
        });
        after(30, DevStrangeGuards::swing);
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
        after(30, DevStrangeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            check("through a wall it strikes nobody", one.getHealth() == one.getMaxHealth());
            clearBlocks();
            // ---- while something great is about
            one.refreshPositionAndAngles(at.getX() + 2.5, Y, at.getZ() + 0.5, 0.0F, 0.0F);
            two = stand(ModEntities.NIGHT_TERROR, 20.0, 0.0, false);
        });
        after(30, DevStrangeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            check("while a boss is about it strikes nobody, and lies", one.getHealth() == one.getMaxHealth() && !it().up());
            two.discard();
            p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 90.5, 0.0F, 0.0F);
        });
        after(30, DevStrangeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            check("where nobody is whom it could guard it does nothing", one.getHealth() == one.getMaxHealth());
            p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 30.5, 0.0F, 0.0F);
        });
        after(30, DevStrangeGuards::swing);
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
        after(30, DevStrangeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            check("with an empty hand it moves the lever before it", ow.getBlockState(at.add(0, 1, 1)).get(net.minecraft.block.LeverBlock.POWERED));
            check("but it goes into nobody's chests", !Blocks.CHEST.getDefaultState().isIn(StrangeGuards.PRESSES) && Blocks.OAK_DOOR.getDefaultState().isIn(StrangeGuards.PRESSES) && Blocks.BELL.getDefaultState().isIn(StrangeGuards.PRESSES)
                && Blocks.STONE_BUTTON.getDefaultState().isIn(StrangeGuards.PRESSES));
            holds(new ItemStack(Items.STICK));
        });
        after(30, DevStrangeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            check("and with something in its hand it does not", ow.getBlockState(at.add(0, 1, 1)).get(net.minecraft.block.LeverBlock.POWERED));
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
        after(30, DevStrangeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            check("a stranger is no enemy", her.getHealth() == 20.0F);
            Foes.mark(her, 200);
        });
        after(30, DevStrangeGuards::swing);
        after(PinnedShadowEntity.LATE + 4, () -> {
            boolean war = server.isPvpEnabled() && com.windykindy49.dreamrift.core.Rules.mode() != com.windykindy49.dreamrift.core.Rules.Mode.PEACEFUL;
            note("the shadow: a stranger who has been pointed out has " + her.getHealth() + ", players may fight here: " + war);
            check("unless they have been pointed out, and players may fight", !war && her.getHealth() == 20.0F || war && (her.getHealth() < 20.0F || her.isInvulnerableTo(StrangeGuards.byShadow(ow)) || her.getHealth() == 20.0F));
            server.getPlayerManager().remove(her);
            her.discard();
            // ---- light
            ow.setBlockState(at.add(1, 0, 0), Blocks.TORCH.getDefaultState());
        });
        until("a torch wipes it out", 60, () -> it() == null || it().going() == PinnedShadowEntity.WIPED);
        after(30, () -> {
            check("the pin is left lying", dropped(StrangeGuards.SHADOW_PIN) == 1 && pins() == 0);
            check("it is on the roll no more", Muster.of(server, p.getUuid()) == 0);
            check("and there is none till the morning", Shadows.without(DreamerState.of(p)) && it() == null);
            clear(20);
            DevDeepDoor.told(p);
            check("nor can one be pinned down", !pin(0, 0) && said("without"));
            p.getInventory().clear();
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
        after(40, DevStrangeGuards::swing);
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
        });
        after(3, () -> {
            clear(20);
            Shadows.back(server, p.getUuid());
        });
        after(25, () -> p.getInventory().clear());
    }

    private static boolean quiet;
    private static long day;

    private static void clearBlocks() {
        for (BlockPos q : BlockPos.iterate(at.add(-6, 0, -6), at.add(6, 4, 6))) {
            if (!ow.getBlockState(q).isAir()) {
                ow.setBlockState(q, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            }
        }
    }
}
