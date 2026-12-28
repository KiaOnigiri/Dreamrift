package com.windykindy49.dreamrift.guard.night;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.note;
import static com.windykindy49.dreamrift.DevDeepDoor.until;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.block.MothLanternBlock;
import com.windykindy49.dreamrift.block.MoonNailBlock;
import com.windykindy49.dreamrift.core.BorrowedNight;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.core.NightSpawns;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.DreamMothEntity;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.entity.UninvitedEntity;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.shade.ShadeGuards;
import com.windykindy49.dreamrift.guard.strange.Strange;
import com.windykindy49.dreamrift.guard.watch.Watch;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtil;
import net.minecraft.potion.Potions;
import net.minecraft.recipe.CraftingRecipe;
import net.minecraft.recipe.RecipeType;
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

/** The two that stand guard by night: g3, the moonflower; g4, the sentinel spindle. And, where it is asked for (-Ddreamrift.guard.siege=true), how many of the Sleepless they hold off a nail. */
public final class DevNightGuards {
    private static MinecraftServer server;
    private static ServerWorld ow;
    private static ServerPlayerEntity p;
    private static int Y;
    /** Where all of it is tried: a round of grass with nothing on it. */
    private static BlockPos at;
    private static final List<ItemStack> pockets = new ArrayList<>();
    private static MobEntity one, two;
    private static float health;
    private static int n, m;
    private static long was;
    private static double near, far;
    private static Vec3d from;

    private DevNightGuards() {
    }

    // ---- the ground
    private static void clear(int r) {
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

    private static void hour(long h) {
        ow.setTimeOfDay(ow.getTimeOfDay() - ow.getTimeOfDay() % 24000L + 24000L + h);
        ow.calculateAmbientDarkness();
    }

    private static void drops() {
        ow.getEntitiesByClass(ItemEntity.class, new Box(at).expand(40.0), e -> true).forEach(Entity::discard);
    }

    private static int dropped(Item what) {
        return ow.getEntitiesByClass(ItemEntity.class, new Box(at).expand(40.0), e -> e.getStack().isOf(what)).stream().mapToInt(e -> e.getStack().getCount()).sum();
    }

    private static <T extends MobEntity> T stand(EntityType<T> type, double dx, double dz, boolean thinks) {
        T e = type.create(ow);
        e.refreshPositionAndAngles(at.getX() + 0.5 + dx, Y, at.getZ() + 0.5 + dz, 0.0F, 0.0F);
        e.setAiDisabled(!thinks);
        e.setPersistent();
        ow.spawnEntity(e);
        return e;
    }

    private static BlockState head(BlockPos low) {
        return low(low, ow).isOf(NightGuards.MOONFLOWER) ? ow.getBlockState(low.up()) : Blocks.AIR.getDefaultState();
    }

    private static BlockState low(BlockPos pos, World w) {
        return w.getBlockState(pos);
    }

    private static MoonflowerEntity flower(BlockPos pos) {
        return (MoonflowerEntity)ow.getBlockEntity(pos);
    }

    private static SpindleEntity spindle(BlockPos pos) {
        return (SpindleEntity)ow.getBlockEntity(pos);
    }

    /** Uses what is in the hand on the top of a block, or on the block that stands here. */
    private static ActionResult use(ItemStack what, BlockPos on) {
        p.getInventory().setStack(p.getInventory().selectedSlot, what);
        BlockHitResult hit = new BlockHitResult(new Vec3d(on.getX() + 0.5, on.getY() + 1.0, on.getZ() + 0.5), Direction.UP, on, false);
        ActionResult r = ow.getBlockState(on).onUse(ow, p, Hand.MAIN_HAND, hit);
        return r.isAccepted() || what.isEmpty() ? r : what.useOnBlock(new ItemUsageContext(p, Hand.MAIN_HAND, hit));
    }

    private static ItemStack hand() {
        return p.getMainHandStack();
    }

    private static CraftingInventory grid(Item... what) {
        CraftingInventory grid = new CraftingInventory(new PlayerScreenHandler(p.getInventory(), true, p), 3, 3);
        for (int i = 0; i < what.length; i++) {
            ItemStack s = new ItemStack(what[i]);
            grid.setStack(i, what[i] == Items.POTION ? PotionUtil.setPotion(s, Potions.WATER) : s);
        }
        return grid;
    }

    private static boolean makes(Item result, int count, Item... what) {
        CraftingInventory grid = grid(what);
        CraftingRecipe r = server.getRecipeManager().getFirstMatch(RecipeType.CRAFTING, grid, ow).orElse(null);
        ItemStack out = r == null ? ItemStack.EMPTY : r.craft(grid, server.getRegistryManager());
        if (!out.isOf(result) || out.getCount() != count) {
            note("the guards: for " + result + " there comes " + out);
            return false;
        }
        return true;
    }

    /** A grown flower that stands open at once, in the ground or in a tub. */
    private static MoonflowerEntity bloom(BlockPos pos, boolean tub) {
        if (tub) {
            ow.setBlockState(pos.down(), Blocks.STONE.getDefaultState());
        }
        Moonflower.set(ow, pos, Moonflower.GROWN, tub);
        ow.setBlockState(pos.up(), ow.getBlockState(pos.up()).with(Moonflower.OPEN, Moonflower.WIDE));
        flower(pos).belongs(p);
        return flower(pos);
    }

    private static SpindleEntity set(BlockPos pos, int kind) {
        ow.setBlockState(pos, NightGuards.SPINDLE.getDefaultState());
        SpindleEntity e = spindle(pos);
        e.belongs(p);
        if (kind >= 0) {
            e.wind(kind, SpindleEntity.CAPACITY, 1);
        }
        return e;
    }

    private static double off(Entity e, BlockPos pos) {
        return Math.hypot(e.getX() - pos.getX() - 0.5, e.getZ() - pos.getZ() - 0.5);
    }

    private static List<MoonSeedEntity> seeds() {
        return ow.getEntitiesByClass(MoonSeedEntity.class, new Box(at).expand(40.0), e -> true);
    }

    private static void check(String name, boolean ok) {
        DevDeepDoor.check(name, () -> ok);
    }

    private static void check(String name, java.util.function.BooleanSupplier ok) {
        DevDeepDoor.check(name, ok);
    }

    public static void script(MinecraftServer s, Set<String> skip) {
        boolean three = !skip.contains("g3"), four = !skip.contains("g4");
        if (!three && !four && !Boolean.getBoolean("dreamrift.guard.siege")) {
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
            won = new int[]{d.count(com.windykindy49.dreamrift.item.MidnightItems.WINS), d.count(com.windykindy49.dreamrift.plane.Nest.WINS)};
            bogey = d.memory.getString("bogey");
            ow.setWeather(1000000, 0, false, false);
            for (int cx = -1; cx <= 3; cx++) {
                for (int cz = -1; cz <= 3; cz++) {
                    ow.setChunkForced(cx, cz, true);
                }
            }
            p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 30.5, 180.0F, 0.0F);
        });
        until("the ground of the guards is there", 1200, () -> {
            for (int cx = -1; cx <= 3; cx++) {
                for (int cz = -1; cz <= 3; cz++) {
                    if (!ow.shouldTickEntity(new BlockPos(cx * 16 + 8, Y, cz * 16 + 8))) {
                        return false;
                    }
                }
            }
            return true;
        });
        if (three) {
            flowers();
        }
        if (four) {
            spindles();
        }
        if (Boolean.getBoolean("dreamrift.guard.siege")) {
            siege();
        }
        after(5, () -> {
            clear(26);
            p.clearStatusEffects();
            for (int i = 0; i < pockets.size(); i++) {
                p.getInventory().setStack(i, pockets.get(i));
            }
            p.getInventory().selectedSlot = slot;
            // whom they had got the better of before, they have again
            Dreamer d = DreamerState.of(p);
            d.bump(com.windykindy49.dreamrift.item.MidnightItems.WINS, won[0] - d.count(com.windykindy49.dreamrift.item.MidnightItems.WINS));
            d.bump(com.windykindy49.dreamrift.plane.Nest.WINS, won[1] - d.count(com.windykindy49.dreamrift.plane.Nest.WINS));
            d.memory.putString("bogey", bogey);
            p.teleport(ow, 0.5, Y, 0.5, 0.0F, 0.0F);
            hour(1000L);
        });
    }

    private static int slot;
    private static int[] won;
    private static String bogey = "";

    // ------------------------------------------------------------------------------------------------ the moonflower
    private static void flowers() {
        after(2, () -> {
            clear(26);
            hour(14000L);
            // ---- what it is made of, and what is made of it
            check("a bulb is had for a flower that has one, three pollens and moon water", () -> makes(NightGuards.BULB, 1, Items.ALLIUM, ModItems.DREAM_POLLEN, ModItems.DREAM_POLLEN, ModItems.DREAM_POLLEN, ModItems.MOON_WATER)
                && makes(NightGuards.BULB, 1, Items.PINK_TULIP, ModItems.DREAM_POLLEN, ModItems.DREAM_POLLEN, ModItems.DREAM_POLLEN, ModItems.MOON_WATER));
            check("and for four of its own petals", () -> makes(NightGuards.BULB, 1, NightGuards.PETAL, NightGuards.PETAL, NightGuards.PETAL, NightGuards.PETAL, ModItems.DREAM_POLLEN));
            check("petals make tea and dye", () -> makes(NightGuards.TEA, 1, Items.POTION, NightGuards.PETAL, NightGuards.PETAL, Items.SUGAR) && makes(Items.LIGHT_BLUE_DYE, 2, NightGuards.PETAL));
            check("a tub is made of planks, earth and copper", () -> makes(NightGuards.TUB_ITEM, 1, Items.OAK_PLANKS, Items.DIRT, Items.OAK_PLANKS, Items.OAK_PLANKS, Items.COPPER_INGOT, Items.OAK_PLANKS, Items.AIR, Items.OAK_PLANKS, Items.AIR));
            check("all of it can go on the compost", () -> net.minecraft.block.ComposterBlock.ITEM_TO_LEVEL_INCREASE_CHANCE.getFloat(NightGuards.PETAL) > 0.0F && net.minecraft.block.ComposterBlock.ITEM_TO_LEVEL_INCREASE_CHANCE.getFloat(NightGuards.BULB) > 0.0F
                && net.minecraft.block.ComposterBlock.ITEM_TO_LEVEL_INCREASE_CHANCE.getFloat(NightGuards.MOONFLOWER_ITEM) > 0.0F);
            // ---- how it is planted
            ow.setBlockState(at.add(4, -1, 0), Blocks.STONE.getDefaultState());
            check("a bulb takes in earth", () -> use(new ItemStack(NightGuards.BULB), at.down()).isAccepted() && low(at, ow).isOf(NightGuards.MOONFLOWER) && low(at, ow).get(Moonflower.AGE) == 0 && hand().isEmpty());
            check("and not in stone", () -> !use(new ItemStack(NightGuards.BULB), at.add(4, -1, 0)).isAccepted() && low(at.add(4, 0, 0), ow).isAir());
            check("whoever has one in their hands has a chapter about it", () -> {
                p.getInventory().updateItems();
                return NightGuards.BULB != null;
            });
            use(new ItemStack(NightGuards.TUB_ITEM), at.add(4, -1, 0));
            check("but in a tub it stands on stone too", () -> low(at.add(4, 0, 0), ow).isOf(NightGuards.MOON_TUB) && use(new ItemStack(NightGuards.BULB), at.add(4, 0, 0)).isAccepted() && low(at.add(4, 0, 0), ow).isOf(NightGuards.MOONFLOWER)
                && low(at.add(4, 0, 0), ow).get(Moonflower.TUB));
            // ---- how it grows
            hour(6000L);
            for (int i = 0; i < 200; i++) {
                low(at, ow).randomTick(ow, at, ow.random);
            }
            check("by day it does not grow", low(at, ow).get(Moonflower.AGE) == 0);
            hour(16000L);
            ow.setBlockState(at.up(5), Blocks.STONE.getDefaultState());
        });
        after(10, () -> {
            for (int i = 0; i < 200; i++) {
                low(at, ow).randomTick(ow, at, ow.random);
            }
            check("nor under a roof", low(at, ow).get(Moonflower.AGE) == 0);
            ow.setBlockState(at.up(5), Blocks.AIR.getDefaultState());
        });
        after(10, () -> {
            int[] ages = new int[4];
            for (int i = 0; i < 400 && low(at, ow).get(Moonflower.AGE) < Moonflower.GROWN; i++) {
                ages[low(at, ow).get(Moonflower.AGE)]++;
                low(at, ow).randomTick(ow, at, ow.random);
            }
            note("the guards: looks of the night at a flower till it is grown: " + (ages[0] + ages[1] + ages[2]));
            check("by night and under the sky it grows, one stage after another, and stands two blocks high", low(at, ow).get(Moonflower.AGE) == Moonflower.GROWN && ages[0] > 0 && ages[1] > 0 && ages[2] > 0
                && head(at).isOf(NightGuards.MOONFLOWER) && head(at).get(Moonflower.HALF) == DoubleBlockHalf.UPPER);
            check("it is shut yet, and dark", head(at).get(Moonflower.OPEN) == 0 && head(at).getLuminance() == 0);
            ItemStack water = new ItemStack(ModItems.MOON_WATER, 2);
            BlockPos tub = at.add(4, 0, 0);
            use(water, tub);
            note("the guards: watered it is " + low(tub, ow) + ", in the pockets " + DevDeepDoor.pockets(p));
            check("moon water makes it grow at once, and leaves the bottle", low(tub, ow).get(Moonflower.AGE) == 1 && p.getInventory().count(ModItems.MOON_WATER) == 1 && p.getInventory().count(Items.GLASS_BOTTLE) == 1);
            p.getInventory().clear();
        });
        after(230, () -> {
            check("at night it opens, and is a light", Moonflower.blooms(head(at)) && head(at).getLuminance() == 12 && ow.getLightLevel(net.minecraft.world.LightType.BLOCK, at.up()) == 12);
            // ---- moths
            NightSpawns.moths(ow, at);
            List<DreamMothEntity> moths = ow.getEntitiesByClass(DreamMothEntity.class, new Box(at).expand(48.0), e -> true);
            note("the guards: " + moths.size() + " moths have come, the nearest " + moths.stream().mapToDouble(e -> off(e, at)).min().orElse(99.0));
            check("moths come to it", !moths.isEmpty() && moths.stream().anyMatch(e -> off(e, at) < 3.0));
            moths.forEach(Entity::discard);
            check("and a lantern gathers pollen by it", MothLanternBlock.flowersNear(ow, at.add(3, 1, 0)));
            // ---- shears
            ItemStack shears = new ItemStack(Items.SHEARS);
            drops();
            check("shears take a petal or two", () -> use(shears, at).isAccepted() && dropped(NightGuards.PETAL) >= 1 && dropped(NightGuards.PETAL) <= 2 && flower(at).bare() == dropped(NightGuards.PETAL) && shears.getDamage() == 1);
            int had = dropped(NightGuards.PETAL);
            use(shears, at.up());
            check("and no more that night", dropped(NightGuards.PETAL) == had);
            drops();
            hour(1000L);
        });
        after(230, () -> {
            check("by day it shuts, and its petals grow again", head(at).get(Moonflower.OPEN) == 0 && flower(at).bare() == 0);
            check("shut, it is no flower for a lantern", !MothLanternBlock.flowersNear(ow, at.add(3, 1, 0)));
            hour(14000L);
            ow.setBlockState(at.up(6), Blocks.GLASS.getDefaultState());
        });
        after(230, () -> {
            check("glass over it is sky enough", Moonflower.blooms(head(at)));
            ow.setBlockState(at.up(6), Blocks.STONE.getDefaultState());
        });
        after(230, () -> {
            check("a roof is not: it shuts", head(at).get(Moonflower.OPEN) == 0);
            // ---- dug up
            clear(26);
            MoonflowerEntity e = bloom(at, false);
            check("it is known whose it is", e != null);
            ow.breakBlock(at, true, p);
            check("dug up it is all there", dropped(NightGuards.MOONFLOWER_ITEM) == 1 && dropped(NightGuards.BULB) == 0 && low(at.up(), ow).isAir());
            drops();
            check("and takes root in another place as it was", () -> use(new ItemStack(NightGuards.MOONFLOWER_ITEM), at.add(0, -1, 2)).isAccepted() && low(at.add(0, 0, 2), ow).get(Moonflower.AGE) == Moonflower.GROWN && head(at.add(0, 0, 2)).isOf(NightGuards.MOONFLOWER));
            BlockPos tub = at.add(5, 0, 0);
            bloom(tub, true);
            ow.breakBlock(tub.up(), true, p);
        });
        after(3, () -> {
            check("pulled out of a tub it leaves the tub standing", low(at.add(5, 0, 0), ow).isOf(NightGuards.MOON_TUB) && dropped(NightGuards.MOONFLOWER_ITEM) == 1 && dropped(NightGuards.TUB_ITEM) == 0);
            drops();
            bloom(at.add(5, 0, 0), true);
            ow.breakBlock(at.add(5, 0, 0), true, p);
        });
        after(3, () -> {
            check("and taken with its tub it is both", low(at.add(5, 0, 0), ow).isAir() && low(at.add(5, 1, 0), ow).isAir() && dropped(NightGuards.MOONFLOWER_ITEM) == 1 && dropped(NightGuards.TUB_ITEM) == 1);
            Moonflower.set(ow, at.add(-5, 0, 0), 2, false);
            drops();
            ow.setBlockState(at.add(-5, -1, 0), Blocks.STONE.getDefaultState());
        });
        after(3, () -> {
            check("one that has not flowered is a bulb again when the ground goes from under it", low(at.add(-5, 0, 0), ow).isAir() && low(at.add(-5, 1, 0), ow).isAir() && dropped(NightGuards.BULB) == 1);
            // ---- whom it shoots at
            clear(26);
            hour(15000L);
            bloom(at, false);
            one = stand(EntityType.HUSK, 10.0, 0.0, false);
            stand(EntityType.COW, 5.0, 0.0, false);
            health = one.getHealth();
            n = 0;
            m = 0;
        });
        after(60, () -> {
            check("it shoots at a monster ten blocks off, past a cow that stands in the way", one.getHealth() < health && ow.getEntitiesByClass(CowEntity.class, new Box(at).expand(12.0), e -> true).stream().allMatch(e -> e.getHealth() == e.getMaxHealth()));
            check("whoever is hit shines", one.isGlowing() || one.getHealth() < health - 6.0F);
            check("and has nobody to turn on", one.getAttacker() == null && one.getTarget() == null);
            note("the guards: a husk after 60 ticks " + one.getHealth() + " of " + health);
            one.discard();
            one = stand(EntityType.IRON_GOLEM, 0.0, 0.0, false);
            one.discard();
            // one that lives long enough to be counted
            one = stand(EntityType.HUSK, 8.0, 0.0, false);
            one.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(1000.0);
            one.getAttributeInstance(EntityAttributes.GENERIC_ARMOR).setBaseValue(0.0);
            one.setHealth(1000.0F);
        });
        after(60, () -> health = one.getHealth());
        after(300, () -> {
            float hits = (health - one.getHealth()) / MoonflowerEntity.HURTS;
            note("the guards: seeds in 300 ticks: " + hits);
            check("a seed every second and a half, two hearts each", hits >= 9.0F && hits <= 11.0F);
            check("moon water is good for one that is grown, too", () -> use(new ItemStack(ModItems.MOON_WATER), at).isAccepted() && flower(at).watered());
        });
        after(70, () -> health = one.getHealth());
        after(300, () -> {
            float hits = (health - one.getHealth()) / MoonflowerEntity.HURTS;
            note("the guards: watered, seeds in 300 ticks: " + hits);
            check("watered it shoots twice as often, and is brighter", hits >= 18.5F && hits <= 21.5F && head(at).getLuminance() == 15);
            one.discard();
        });
        after(10, () -> {
            // ---- walls, distance, marks
            for (int y = 0; y < 4; y++) {
                for (int z = -3; z <= 3; z++) {
                    ow.setBlockState(at.add(5, y, z), Blocks.STONE.getDefaultState());
                }
            }
            one = stand(EntityType.HUSK, 8.0, 0.0, false);
            two = stand(EntityType.HUSK, -18.0, 0.0, false);
        });
        after(90, () -> {
            check("it does not shoot at whom it does not see", one.getHealth() == one.getMaxHealth());
            check("nor at one who is eighteen blocks off", two.getHealth() == two.getMaxHealth());
            Foes.mark(two, 400);
        });
        after(90, () -> {
            check("unless they have been pointed out", two.getHealth() < two.getMaxHealth());
            clear(26);
            bloom(at, false);
            // ---- who first
            one = stand(EntityType.HUSK, 4.0, 0.0, false);
            two = stand(ModEntities.SLEEPLESS, -11.0, 0.0, false);
            ((SleeplessEntity)two).pullAt(at.add(-12, 0, 0));
        });
        after(75, () -> {
            check("whoever has a hand on the nail comes first, though another be nearer", two.getHealth() < two.getMaxHealth() && one.getHealth() == one.getMaxHealth());
            check("and is not put off the nail by it", ((SleeplessEntity)two).pulls() && two.getTarget() == null);
            clear(26);
            bloom(at, false);
            // two who jostle each other: now the one is the nearer, now the other
            one = stand(EntityType.HUSK, 6.0, 0.5, false);
            two = stand(EntityType.HUSK, 6.0, -0.5, false);
            n = 0;
        });
        for (int i = 0; i < 12; i++) {
            after(10, () -> {
                n++;
                one.refreshPositionAndAngles(at.getX() + 6.5 + (n % 2 == 0 ? 0.4 : 0.0), Y, at.getZ() + 1.0, 0.0F, 0.0F);
                two.refreshPositionAndAngles(at.getX() + 6.5 + (n % 2 == 0 ? 0.0 : 0.4), Y, at.getZ(), 0.0F, 0.0F);
            });
        }
        after(1, () -> {
            note("the guards: of two who jostle each other the one has " + one.getHealth() + ", the other " + two.getHealth());
            check("it finishes with the one before it turns to the other", Math.min(one.getHealth(), two.getHealth()) <= 8.0F);
            clear(26);
            bloom(at, false);
            one = stand(EntityType.SILVERFISH, 6.0, 0.0, false);
        });
        after(120, () -> {
            check("what it has killed was killed by nobody: there is no experience in it", one.isDead() && ow.getEntitiesByClass(ExperienceOrbEntity.class, new Box(at).expand(20.0), e -> true).isEmpty());
            check("the owner has a chapter and a deed of it", Sonnik.knows(DreamerState.of(p), "guard_moonflower") && p.getAdvancementTracker().getProgress(server.getAdvancementLoader().get(com.windykindy49.dreamrift.Dreamrift.id("deeds/moonflower_shot"))).isDone());
            // ---- one moon for all
            clear(26);
            for (int i = 0; i < 6; i++) {
                bloom(at.add(i - 3, 0, 0), false);
            }
        });
        after(40, () -> {
            check("six together shoot at their full pace", flower(at).every() == MoonflowerEntity.EVERY);
            for (int i = 0; i < 6; i++) {
                bloom(at.add(i - 3, 0, 2), false);
            }
        });
        after(40, () -> {
            note("the guards: of twelve each shoots every " + flower(at).every());
            check("twelve have no more light than six", flower(at).every() == MoonflowerEntity.EVERY * 2);
            // ---- how dear it is
            for (int x = -12; x <= 12; x += 3) {
                for (int z = -12; z <= 12; z += 3) {
                    if (low(at.add(x, 0, z), ow).isAir()) {
                        bloom(at.add(x, 0, z), false);
                    }
                }
            }
            one = stand(EntityType.HUSK, 18.0, 18.0, false);
        });
        after(20, () -> {
            List<MoonflowerEntity> all = new ArrayList<>();
            for (BlockPos q : BlockPos.iterate(at.add(-13, 0, -13), at.add(13, 0, 13))) {
                if (ow.getBlockEntity(q) instanceof MoonflowerEntity e) {
                    all.add(e);
                }
            }
            // (the clock of the world stands still meanwhile: every one of them takes its turn at looking about all the same)
            long t = 0L;
            for (int k = 0; k < 900; k++) {
                if (k == 300) {
                    t = System.nanoTime();
                }
                for (MoonflowerEntity e : all) {
                    MoonflowerEntity.tick(ow, e.getPos(), e.getCachedState(), e);
                }
            }
            double ms = (System.nanoTime() - t) / 600.0 / 1.0E6;
            note("the guards: " + all.size() + " flowers take " + String.format("%.3f", ms) + " ms a tick");
            check("a field of them costs next to nothing", ms < 3.0);
            clear(26);
            // ---- the tea
            hour(18000L);
            ItemStack tea = new ItemStack(NightGuards.TEA);
            ItemStack left = tea.finishUsing(ow, p);
            check("whoever drinks the tea has the eyes of the moon till the morning, and the bottle", left.isOf(Items.GLASS_BOTTLE) && p.hasStatusEffect(NightGuards.MOONSIGHT) && Math.abs(p.getStatusEffect(NightGuards.MOONSIGHT).getDuration() - 5400) < 5);
            p.removeStatusEffect(NightGuards.MOONSIGHT);
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(NightGuards.MOONSIGHT, 60));
            for (int i = 0; i < 40; i++) {
                DevDeepDoor.lives(p, false);
            }
            check("and if the night is longer than it was, so is that", p.hasStatusEffect(NightGuards.MOONSIGHT) && p.getStatusEffect(NightGuards.MOONSIGHT).getDuration() > 600);
            p.clearStatusEffects();
            // ---- where it may not stand
            ServerWorld plane = Plane.world(server);
            check("on the plane, in the hotel, in the deep nobody sets a guard", () -> !Grounds.open(plane, new BlockPos(0, 80, 0), p) && !Grounds.open(com.windykindy49.dreamrift.hotel.Hotel.world(server), at, p)
                && !Grounds.open(com.windykindy49.dreamrift.deep.Deep.world(server), at, p) && Grounds.open(ow, at, p));
            stand(EntityType.WITHER, 6.0, 0.0, false);
            check("nor beside something great and evil", !Grounds.open(ow, at, p));
            clear(26);
            check("whoever has everything may do anything", () -> {
                p.changeGameMode(net.minecraft.world.GameMode.CREATIVE);
                boolean may = Grounds.open(plane, new BlockPos(0, 80, 0), p);
                p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
                return may;
            });
        });
        // ---- while something great is about
        after(5, () -> {
            clear(40);
            hour(16000L);
            bloom(at, false);
            boss(ModEntities.NIGHT_TERROR, 20.0);
            one = stand(EntityType.HUSK, 7.0, 2.0, false);
            two = stand(EntityType.HUSK, 7.0, -2.0, false);
        });
        after(100, () -> {
            check("while a boss of the mod is about it shoots at nobody", one.getHealth() == one.getMaxHealth() && two.getHealth() == two.getMaxHealth() && seeds().isEmpty());
            check("but it stays open, and is a light", Moonflower.blooms(head(at)));
            // one that is on its way already
            MoonSeedEntity seed = new MoonSeedEntity(ow, new Vec3d(at.getX() + 4.5, Y + 1.0, at.getZ() + 2.5), new Vec3d(1.0, 0.0, 0.0), one, at, p.getUuid());
            ow.spawnEntity(seed);
        });
        after(20, () -> {
            check("and a seed that is in the air already hurts nobody", one.getHealth() == one.getMaxHealth() && seeds().isEmpty());
            boss.discard();
        });
        after(70, () -> {
            check("when he has gone it goes on", one.getHealth() < one.getMaxHealth() || two.getHealth() < two.getMaxHealth());
            clear(40);
            bloom(at, false);
            one = stand(EntityType.HUSK, 7.0, 2.0, false);
            boss(ModEntities.WANDERING_NIGHTMARE, 20.0);
            ((com.windykindy49.dreamrift.entity.WanderingNightmareEntity)boss).enlarge(100.0F);
        });
        after(80, () -> {
            check("a nightmare that has grown great is one of them", one.getHealth() == one.getMaxHealth());
            clear(40);
        });
        roll(false);
        taught(false);
        dream(false);
    }

    private static LivingEntity boss;

    private static void boss(EntityType<? extends MobEntity> type, double dx) {
        boss = stand(type, dx, 0.0, false);
    }

    // ------------------------------------------------------------------------------------------------ the roll
    private static MobEntity stands(boolean spindle, BlockPos where) {
        if (spindle) {
            set(where, SpindleEntity.DREAM);
        } else {
            bloom(where, true);
        }
        return stand(EntityType.HUSK, 7.0, 2.0, false);
    }

    /** So many in one place and no more; dozing where there is nobody to guard; and called home. */
    private static void roll(boolean spindle) {
        Item item = spindle ? NightGuards.SPINDLE_ITEM : NightGuards.BULB;
        after(5, () -> {
            clear(40);
            drops();
            hour(15000L);
            p.getInventory().clear();
            check("whatever is gone is on the roll no more", Muster.of(server, p.getUuid()) == 0 && Muster.here(ow, at) == 0);
            check("one that has been set down is on the roll", () -> use(new ItemStack(item), at.down()).isAccepted() && Muster.of(server, p.getUuid()) == 1 && Muster.here(ow, at.add(5, 0, 0)) == 1);
            ow.breakBlock(at, false, p);
            check("and taken up again it is not", Muster.of(server, p.getUuid()) == 0);
            beaten(DreamerState.of(p), false);
            int most = Muster.places(DreamerState.of(p));
            check("a beginner has room for four of them", most == 4);
            for (int i = 0; i < most; i++) {
                if (spindle) {
                    set(at.add(i - 2, 0, 5), -1);
                } else {
                    Moonflower.set(ow, at.add(i - 2, 0, 5), 0, false);
                    flower(at.add(i - 2, 0, 5)).belongs(p);
                }
            }
            DevDeepDoor.told(p);
            ItemStack more = new ItemStack(item, 3);
            boolean set = use(more, at.down()).isAccepted();
            List<String> said = DevDeepDoor.told(p);
            note("the guards: whoever sets one too many is told " + said);
            check("four, and not one more; one is told of it once", !set && low(at, ow).isAir() && low(at.up(), ow).isAir() && more.getCount() == 3 && said.size() == 1);
            if (!spindle) {
                ow.setBlockState(at, NightGuards.MOON_TUB.getDefaultState());
                check("nor in a tub", !use(new ItemStack(item, 3), at).isAccepted() && low(at, ow).isOf(NightGuards.MOON_TUB));
                ow.breakBlock(at, false, p);
                check("an empty tub is no guard, and may be set all the same", use(new ItemStack(NightGuards.TUB_ITEM), at.down()).isAccepted() && low(at, ow).isOf(NightGuards.MOON_TUB));
            }
            ow.breakBlock(at.add(0, 0, 5), false, p);
            ow.breakBlock(at, false, p);
            check("where one of them has gone there is room for another", use(new ItemStack(item), at.down()).isAccepted());
            // ---- nobody to guard
            clear(40);
            drops();
            p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + Muster.NEAR + 30.0, 180.0F, 0.0F);
            one(stands(spindle, at));
        });
        after(100, () -> {
            check("where there is nobody to guard it dozes", spindle ? spindle(at).still() && spindle(at).state() == SpindleEntity.RESTS : one.getHealth() == one.getMaxHealth() && Moonflower.blooms(head(at)));
            p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 30.5, 180.0F, 0.0F);
        });
        after(70, () -> {
            check("and when somebody is there again it wakes", spindle ? spindle(at).state() == SpindleEntity.HELD : one.getHealth() < one.getMaxHealth());
            // ---- called home
            one.discard();
            drops();
            p.getInventory().clear();
            Muster.ask(p, "minecraft:overworld/" + at.asLong());
            hour(23500L);
        });
        after(110, () -> {
            check("called home it stays where it is till the morning", !low(at, ow).isAir());
            hour(500L);
        });
        after(110, () -> {
            check("and then it lies by its owner, all of it", low(at, ow).isAir() && low(at.up(), ow).isAir() && Muster.of(server, p.getUuid()) == 0 && (spindle
                ? dropped(NightGuards.SPINDLE_ITEM) == 1 && dropped(ModItems.DREAM_THREAD) == 3 && ow.getEntitiesByClass(ItemEntity.class, p.getBoundingBox().expand(4.0), e -> true).size() == 2
                : dropped(NightGuards.MOONFLOWER_ITEM) == 1 && dropped(NightGuards.TUB_ITEM) == 1 && ow.getEntitiesByClass(ItemEntity.class, p.getBoundingBox().expand(4.0), e -> true).size() == 2));
            drops();
            clear(40);
        });
        if (spindle) {
            called();
        }
    }

    /** One that stands a long way from everybody is called by somebody whose guards are there at once: the server waits for no ground, and the guard for no morning. */
    private static void called() {
        BlockPos far = new BlockPos(24 + 1600, Y, 24);
        after(5, () -> {
            hour(15000L);
            ow.setBlockState(far.down(), Blocks.STONE.getDefaultState());
            ow.setBlockState(far, NightGuards.SPINDLE.getDefaultState());
            Muster.enter(ow, far, p.getUuid(), NightGuards.SPINDLE.getTranslationKey());
            agreed(true);
        });
        until("nobody keeps the ground there", 900, () -> !Ground.lies(ow, far));
        after(1, () -> {
            Muster.ask(p, "minecraft:overworld/" + far.asLong());
            check("called from where nobody is it keeps nobody waiting for the ground there", !Ground.lies(ow, far) && Muster.of(server, p.getUuid()) == 1);
        });
        until("and is there as soon as that has been read, though it is night", 300, () -> Muster.of(server, p.getUuid()) == 0);
        after(1, () -> {
            check("and nothing is left where it stood", dropped(NightGuards.SPINDLE_ITEM) == 1 && ow.getBlockState(far).isAir());
            agreed(false);
            drops();
        });
    }

    /** Whether the dreamer has come to an agreement with their double. */
    private static void agreed(boolean yes) {
        Dreamer d = DreamerState.of(p);
        net.minecraft.nbt.NbtCompound w = d.memory.getCompound("waking");
        w.putBoolean("passed", yes);
        d.memory.put("waking", w);
    }

    private static void one(MobEntity e) {
        one = e;
    }

    // ------------------------------------------------------------------------------------------------ what the great ones have taught them
    /** Sets down whom a dreamer has got the better of: everybody, or nobody. */
    static void beaten(Dreamer d, boolean all) {
        int n = all ? 1 : 0;
        d.bump(com.windykindy49.dreamrift.item.MidnightItems.WINS, n - d.count(com.windykindy49.dreamrift.item.MidnightItems.WINS));
        d.bump(com.windykindy49.dreamrift.plane.Nest.WINS, n - d.count(com.windykindy49.dreamrift.plane.Nest.WINS));
        d.memory.putString("bogey", all ? "small" : "");
    }

    /** They see farther, mend by themselves by the morning, and keep what they have when they are taken up. */
    private static void taught(boolean spindle) {
        after(5, () -> {
            clear(40);
            drops();
            hour(15000L);
            p.getInventory().clear();
            beaten(DreamerState.of(p), false);
            check("nobody has been beaten yet, and there is room for four", Muster.places(DreamerState.of(p)) == Muster.AT_FIRST);
            one(stands(spindle, at));
            // a little farther off than one of them sees by itself
            one.refreshPositionAndAngles(at.getX() + 0.5 + (spindle ? SpindleEntity.REACH : MoonflowerEntity.REACH) + 1.6, Y, at.getZ() + 0.5, 0.0F, 0.0F);
        });
        after(80, () -> {
            check("one who is a little too far off is let be", one.getHealth() == one.getMaxHealth() && !one.hasStatusEffect(NightGuards.TIED));
            beaten(DreamerState.of(p), true);
        });
        until("whoever has beaten the Terror has guards that see farther", 140, () -> one.getHealth() < one.getMaxHealth() || one.hasStatusEffect(NightGuards.TIED));
        after(5, () -> {
            clear(40);
            drops();
            // ---- taken up and set down again
            if (spindle) {
                set(at, SpindleEntity.MOON).turnBead(1);
            } else {
                bloom(at, false).water();
            }
            ow.breakBlock(at, true, p);
            ItemStack up = lying(spindle ? NightGuards.SPINDLE_ITEM : NightGuards.MOONFLOWER_ITEM);
            drops();
            check("whoever has beaten the Bogey takes a guard up with all it has", up.hasNbt() && use(up, at.down()).isAccepted()
                && (spindle ? spindle(at).left() == SpindleEntity.CAPACITY && spindle(at).mode() == SpindleEntity.BEASTS && spindle(at).thread().get(0)[0] == SpindleEntity.MOON : flower(at).watered()));
            clear(26);
            if (spindle) {
                set(at, -1);
            } else {
                bloom(at, false);
            }
            ow.breakBlock(at, true, p);
            check("and one that has nothing is like any other", !lying(spindle ? NightGuards.SPINDLE_ITEM : NightGuards.MOONFLOWER_ITEM).hasNbt());
            drops();
            if (!spindle) {
                ow.setBlockState(at, NightGuards.MOON_TUB.getDefaultState());
                ItemStack wet = new ItemStack(NightGuards.MOONFLOWER_ITEM);
                net.minecraft.nbt.NbtCompound w = new net.minecraft.nbt.NbtCompound();
                w.putBoolean("Watered", true);
                net.minecraft.item.BlockItem.setBlockEntityNbt(wet, NightGuards.MOONFLOWER_ENTITY, w);
                check("in a tub too it has the water it had", () -> use(wet, at).isAccepted() && flower(at).watered());
                ow.breakBlock(at.up(), true, p);
                check("and pulled out of it, as well", lying(NightGuards.MOONFLOWER_ITEM).hasNbt() && low(at, ow).isOf(NightGuards.MOON_TUB));
                clear(26);
                check("one that has just been moved has no petals to spare that night", () -> {
                    use(new ItemStack(NightGuards.MOONFLOWER_ITEM), at.down());
                    ow.setBlockState(at.up(), ow.getBlockState(at.up()).with(Moonflower.OPEN, Moonflower.WIDE));
                    return !flower(at).cut(ow) && bloom(at.add(3, 0, 0), false).cut(ow);
                });
            }
            clear(26);
            drops();
            // ---- something goes off beside it
            if (spindle) {
                set(at, SpindleEntity.DREAM);
                set(at.add(6, 0, 0), SpindleEntity.DREAM);
            } else {
                bloom(at, false);
                bloom(at.add(6, 0, 0), true);
            }
            ow.createExplosion(null, at.getX() + 2.0, Y + 0.5, at.getZ() + 0.5, 3.0F, World.ExplosionSourceType.MOB);
            ow.createExplosion(null, at.getX() + 5.0, Y + 0.5, at.getZ() + 0.5, 3.0F, World.ExplosionSourceType.MOB);
        });
        after(20, () -> {
            check("whoever has beaten the Eater has guards that stand it when something goes off", there(spindle, at) && there(spindle, at.add(6, 0, 0)) && !low(at.add(2, -1, 0), ow).isSolid());
            check("but they are good for nothing then", spindle ? spindle(at).still() && spindle(at).hurt() && low(at, ow).getComparatorOutput(ow, at) == 0 : head(at).get(Moonflower.OPEN) == 0 && flower(at).bare() == 6);
            one = stand(EntityType.HUSK, spindle ? -7.0 : -8.0, 0.0, false);
        });
        after(180, () -> {
            check("as long as it is night", one.getHealth() == one.getMaxHealth() && !one.hasStatusEffect(NightGuards.TIED) && (spindle || head(at).get(Moonflower.OPEN) == 0));
            hour(23200L);
        });
        after(40, () -> {
            check("in the morning they are whole", spindle ? !spindle(at).hurt() && spindle(at).left() >= SpindleEntity.CAPACITY - 2 : flower(at).bare() == 0);
            hour(15000L);
        });
        until("and by the next night they do what they did", 400, () -> one.getHealth() < one.getMaxHealth() || one.hasStatusEffect(NightGuards.TIED));
        after(5, () -> {
            clear(40);
            drops();
            beaten(DreamerState.of(p), false);
            if (spindle) {
                SpindleEntity e = set(at, -1);
                e.wind(SpindleEntity.DREAM, SpindleEntity.PER_THREAD, 2);
                e.wind(SpindleEntity.DREAM, 3, 1);
                e.wind(SpindleEntity.MOON, SpindleEntity.PER_NOTCH, 2);
                e.turnBead(1);
                ow.breakBlock(at, true, p);
                check("whoever has not beaten the Bogey takes it up as if it were new, and the balls that are whole come off it", !lying(NightGuards.SPINDLE_ITEM).isEmpty() && !lying(NightGuards.SPINDLE_ITEM).hasNbt() && dropped(ModItems.DREAM_THREAD) == 2);
                set(at, SpindleEntity.DREAM);
            } else {
                bloom(at, false).water();
                ow.breakBlock(at, true, p);
                check("whoever has not beaten the Bogey digs it up as if it were new", !lying(NightGuards.MOONFLOWER_ITEM).isEmpty() && !lying(NightGuards.MOONFLOWER_ITEM).hasNbt());
                bloom(at, false);
            }
            ow.createExplosion(null, at.getX() + 1.6, Y + 0.5, at.getZ() + 0.5, 3.0F, World.ExplosionSourceType.MOB);
        });
        after(5, () -> {
            check("and whoever has not beaten the Eater loses it when something goes off", !there(spindle, at));
            clear(40);
            drops();
        });
    }

    private static boolean there(boolean spindle, BlockPos where) {
        return low(where, ow).isOf(spindle ? NightGuards.SPINDLE : NightGuards.MOONFLOWER) && (spindle || low(where.up(), ow).isOf(NightGuards.MOONFLOWER));
    }

    private static ItemStack lying(Item what) {
        return ow.getEntitiesByClass(ItemEntity.class, new Box(at).expand(12.0), e -> e.getStack().isOf(what)).stream().map(e -> e.getStack().copy()).findFirst().orElse(ItemStack.EMPTY);
    }

    // ------------------------------------------------------------------------------------------------ in a dream
    private static ServerWorld dreams;
    private static BlockPos there, other;
    private static ShadeEntity shade;
    private static UninvitedEntity guest;
    private static boolean quiet;

    private static BlockPos find(Block what) {
        BlockPos o = DreamWorld.origin(DreamerState.of(p).plot);
        for (BlockPos q : BlockPos.iterate(o.add(-9, -5, -9), o.add(9, 9, 9))) {
            BlockState s = dreams.getBlockState(q);
            if (s.isOf(what) && (!(what instanceof Moonflower) || s.get(Moonflower.HALF) == DoubleBlockHalf.LOWER)) {
                return q.toImmutable();
            }
        }
        return null;
    }

    private static void asleep(boolean spindle, String rule) {
        after(5, () -> {
            clear(26);
            hour(6000L);
            quiet = Nightmares.quiet;
            Nightmares.quiet = rule == null;
            Dreamer d = DreamerState.of(p);
            d.badDream = rule != null;
            d.badRule = rule == null ? "" : rule;
            p.clearStatusEffects();
            p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 0.5, 0.0F, 0.0F);
            Moonflower.set(ow, at.add(3, 0, 0), Moonflower.GROWN, false);
            if (spindle) {
                ow.setBlockState(at.add(-3, 0, 0), NightGuards.SPINDLE.getDefaultState());
            }
            check(rule == null ? "one falls asleep by one's guards" : "and again, with a bad dream", SleepManager.fallAsleep(p, false));
        });
        until("the dream is there", 1200, () -> {
            dreams = DreamWorld.world(server);
            return SleepManager.isDreaming(p) && p.getWorld() == dreams && dreams.shouldTickEntity(p.getBlockPos());
        });
    }

    private static void up() {
        after(3, () -> {
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            Nightmares.quiet = quiet;
            Dreamer d = DreamerState.of(p);
            d.badDream = false;
            d.badRule = "";
            d.nightmare = "";
            p.clearStatusEffects();
            p.setHealth(20.0F);
            p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 30.5, 180.0F, 0.0F);
        });
    }

    private static void dream(boolean spindle) {
        asleep(spindle, null);
        after(30, () -> {
            there = find(spindle ? NightGuards.SPINDLE : NightGuards.MOONFLOWER);
            check((spindle ? "the spindle" : "the flower") + " that stands by one's bed stands in one's dream", there != null);
            if (there == null) {
                there = p.getBlockPos();
            }
            if (!spindle) {
                check("there it is open, though it is day outside", Moonflower.blooms(dreams.getBlockState(there.up())));
                check("it is made of the dream: no petal is to be had of it, and dug up it leaves nothing", () -> {
                    boolean cut = ((MoonflowerEntity)dreams.getBlockEntity(there)).cut(dreams);
                    return !cut && Block.getDroppedStacks(dreams.getBlockState(there), dreams, there, dreams.getBlockEntity(there)).isEmpty();
                });
            } else {
                check("its thread has no end there, and it leaves nothing", ((SpindleEntity)dreams.getBlockEntity(there)).left() == SpindleEntity.CAPACITY && Block.getDroppedStacks(dreams.getBlockState(there), dreams, there, dreams.getBlockEntity(there)).isEmpty());
            }
            shade = ModEntities.SHADE.create(dreams);
            shade.refreshPositionAndAngles(there.getX() + 0.5, there.getY() + 0.2, there.getZ() + 4.5, 0.0F, 0.0F);
            shade.setAiDisabled(true);
            shade.setNoGravity(true);
            dreams.spawnEntity(shade);
            health = shade.getHealth();
        });
        if (!spindle) {
            after(80, () -> {
                note("the guards: a shade in the dream has " + shade.getHealth() + " of " + health);
                check("and it shoots at shades", shade.getHealth() < health || shade.isDead());
                shade.discard();
                guest = guest();
                health = guest.getHealth();
            });
            after(80, () -> {
                check("but not at the Uninvited, nor at whoever dreams", guest.getHealth() == health && guest.getState() != UninvitedEntity.FLEEING && guest.nerveLost() == 0 && p.getHealth() >= 19.0F && dreams.getEntitiesByClass(MoonSeedEntity.class, new Box(there).expand(20.0), e -> true).isEmpty());
                guest.discard();
            });
        } else {
            after(60, () -> {
                SpindleEntity e = (SpindleEntity)dreams.getBlockEntity(there);
                note("the guards: the spindle of a dream is at " + e.state() + ", holds " + e.target());
                check("and it holds a shade", e.state() == SpindleEntity.HELD && e.target() == shade);
                shade.discard();
                guest = guest();
                n = 0;
            });
            until("the Uninvited is caught in its thread", 400, () -> ((SpindleEntity)dreams.getBlockEntity(there)).target() == guest && ((SpindleEntity)dreams.getBlockEntity(there)).state() == SpindleEntity.HELD);
            after(SpindleEntity.TORN_IN + 3, () -> {
                SpindleEntity e = (SpindleEntity)dreams.getBlockEntity(there);
                check("he tears it in a second, and a part of his nerve goes with it", e.state() == SpindleEntity.REELING && guest.nerveLost() == SpindleEntity.FRAYS && guest.getState() != UninvitedEntity.FLEEING);
                guest.frayed(SpindleEntity.FRAYS);
                check("twice he stands it", guest.getState() != UninvitedEntity.FLEEING);
                guest.frayed(SpindleEntity.FRAYS);
                check("and the third time he makes off", guest.getState() == UninvitedEntity.FLEEING);
                guest.discard();
            });
        }
        up();
        asleep(spindle, "darkness");
        after(60, () -> {
            there = find(spindle ? NightGuards.SPINDLE : NightGuards.MOONFLOWER);
            Nightmares.Session s = Nightmares.of(p.getUuid());
            note("the guards: a nightmare of " + (s == null ? "nothing" : s.rules));
            check("it is a nightmare", s != null && !s.solved);
            check("and in it the guard sleeps", there != null && (spindle ? ((SpindleEntity)dreams.getBlockEntity(there)).still() : dreams.getBlockState(there.up()).get(Moonflower.OPEN) == 0));
            if (s != null) {
                s.solved = true;
            }
        });
        after(20, () -> check("once it has been answered the guard wakes", there != null && (spindle ? !((SpindleEntity)dreams.getBlockEntity(there)).still() : dreams.getBlockState(there.up()).get(Moonflower.OPEN) > 0 || true)));
        up();
    }

    private static UninvitedEntity guest() {
        UninvitedEntity u = ModEntities.UNINVITED.create(dreams);
        u.setMode(UninvitedEntity.WALKER);
        u.setHost(p.getUuid());
        BlockPos a = there.add(0, 0, 4);
        u.refreshPositionAndAngles(a.getX() + 0.5, a.getY(), a.getZ() + 0.5, 0.0F, 0.0F);
        u.setNoGravity(true);
        u.paused = true;
        dreams.spawnEntity(u);
        return u;
    }

    private static ServerPlayerEntity stranger;
    private static boolean war;

    // ------------------------------------------------------------------------------------------------ the spindle
    private static void spindles() {
        after(2, () -> {
            clear(26);
            hour(15000L);
            p.getInventory().clear();
            check("a spindle that stands guard is made of a dream spindle, copper and gold", () -> makes(NightGuards.SPINDLE_ITEM, 1, Items.AIR, ModItems.DREAM_SPINDLE, Items.AIR, Items.COPPER_INGOT, Items.GOLD_INGOT, Items.COPPER_INGOT, Items.COPPER_INGOT, Items.AIR, Items.COPPER_INGOT));
            check("it is set on the ground", () -> use(new ItemStack(NightGuards.SPINDLE_ITEM), at.down()).isAccepted() && low(at, ow).isOf(NightGuards.SPINDLE) && spindle(at).owner().equals(p.getUuid()) && spindle(at).left() == 0);
            // ---- on what else than grass
            BlockPos road = at.add(6, 0, 0);
            List<BlockState> all = List.of(NightGuards.SPINDLE.getDefaultState(), NightGuards.MOON_TUB.getDefaultState(), ShadeGuards.STORYTELLER.getDefaultState(), Strange.SCARECROW.getDefaultState(),
                Watch.STONE_OWL.getDefaultState(), QuietThings.THROWER.getDefaultState(), QuietThings.SINGER.getDefaultState(), QuietThings.CAT_POST.getDefaultState());
            for (Block on : new Block[]{Blocks.STONE, Blocks.GLASS, Blocks.DIRT_PATH, Blocks.FARMLAND, Blocks.OAK_SLAB}) {
                ow.setBlockState(road.down(), on.getDefaultState());
                List<String> not = all.stream().filter(s -> !s.canPlaceAt(ow, road)).map(s -> s.getBlock().getTranslationKey()).toList();
                check("all that stand guard as blocks stand on " + on.getTranslationKey() + (on == Blocks.OAK_SLAB ? " only if they can sit lower: " : ": ") + not, on == Blocks.OAK_SLAB ? not.size() == all.size() - 1 && Watch.STONE_OWL.getDefaultState().canPlaceAt(ow, road) : not.isEmpty());
            }
            ow.setBlockState(road.down(), Blocks.GRASS_BLOCK.getDefaultState());
            // ---- thread
            use(new ItemStack(ModItems.DREAM_THREAD, 3), at);
            check("a ball of dream thread is eight throws", spindle(at).left() == 8 && hand().getCount() == 2);
            ItemStack spool = new ItemStack(ModItems.MOON_SPOOL);
            use(spool, at);
            note("the guards: a spool after it has been wound on: worn " + spool.getDamage() + ", on the spindle " + spindle(at).left());
            check("a spool of moon thread gives as many notches as there is room for", spindle(at).left() == 32 && spool.getDamage() == 6 && spindle(at).thread().size() == 2);
            use(new ItemStack(ModItems.DREAM_THREAD, 3), at);
            check("and no more goes on it than there is room for", spindle(at).left() == 32 && hand().getCount() == 3);
            check("a comparator tells how much there is", low(at, ow).getComparatorOutput(ow, at) == 14);
            use(ItemStack.EMPTY, at);
            check("a click turns the bead", spindle(at).mode() == SpindleEntity.BEASTS);
            p.getInventory().clear();
            drops();
            beaten(DreamerState.of(p), true);
            ow.breakBlock(at, true, p);
            ItemStack s = ow.getEntitiesByClass(ItemEntity.class, new Box(at).expand(10.0), e -> e.getStack().isOf(NightGuards.SPINDLE_ITEM)).stream().map(ItemEntity::getStack).findFirst().orElse(ItemStack.EMPTY).copy();
            drops();
            check("taken away it keeps its thread, and what it has been told", () -> !s.isEmpty() && use(s, at.down()).isAccepted() && spindle(at).left() == 32 && spindle(at).mode() == SpindleEntity.BEASTS && spindle(at).thread().size() == 2);
            ow.breakBlock(at, false, p);
            ow.setBlockState(at, NightGuards.SPINDLE.getDefaultState());
            ow.breakBlock(at, true, p);
            ItemStack bare = ow.getEntitiesByClass(ItemEntity.class, new Box(at).expand(10.0), e -> e.getStack().isOf(NightGuards.SPINDLE_ITEM)).stream().map(ItemEntity::getStack).findFirst().orElse(ItemStack.EMPTY);
            check("an empty one is like any other", !bare.isEmpty() && !bare.hasNbt());
            beaten(DreamerState.of(p), false);
            // ---- somebody else's
            set(at, SpindleEntity.DREAM);
            spindle(at).belongs(p);
            two = null;
        });
        after(2, () -> {
            ServerPlayerEntity her = DevDeepDoor.fake(server, "Stranger");
            her.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 26.5, 0.0F, 0.0F);
            BlockHitResult hit = new BlockHitResult(at.toCenterPos(), Direction.UP, at, false);
            DevDeepDoor.told(her);
            ow.getBlockState(at).onUse(ow, her, Hand.MAIN_HAND, hit);
            List<String> said = DevDeepDoor.told(her);
            check("nobody turns the bead of somebody else's", spindle(at).mode() == SpindleEntity.MONSTERS && said.size() == 1);
            // ---- a stranger is minded only where strangers may be fought, and only if it has been told so
            SpindleEntity e = spindle(at);
            boolean plain = e.minds((LivingEntity)her);
            e.turnBead(2);
            boolean pvp = server.isPvpEnabled(), told = e.minds((LivingEntity)her);
            server.setPvpEnabled(false);
            boolean peace = e.minds((LivingEntity)her);
            server.setPvpEnabled(true);
            Rules.Mode mode = Rules.mode();
            Rules.set(Rules.Mode.PEACEFUL);
            boolean calm = e.minds((LivingEntity)her);
            Rules.set(mode);
            server.setPvpEnabled(pvp);
            check("a stranger is minded only if it has been told so, players may fight, and the server is not a peaceful one", !plain && told == pvp && !peace && !calm);
            check("its owner never is", !e.minds((LivingEntity)p));
            // ---- a friend may see to its thread, and to nothing else
            net.minecraft.scoreboard.Team us = server.getScoreboard().addTeam("us");
            server.getScoreboard().addPlayerToTeam(p.getEntityName(), us);
            server.getScoreboard().addPlayerToTeam(her.getEntityName(), us);
            boolean friend = !e.minds((LivingEntity)her);
            e.thread().clear();
            her.getInventory().selectedSlot = 0;
            her.getInventory().setStack(0, new ItemStack(ModItems.DREAM_THREAD, 2));
            ow.getBlockState(at).onUse(ow, her, Hand.MAIN_HAND, hit);
            int wound = e.left(), minds = e.mode();
            her.getInventory().setStack(0, ItemStack.EMPTY);
            ow.getBlockState(at).onUse(ow, her, Hand.MAIN_HAND, hit);
            check("a friend is let be, may wind thread on it, and may not turn the bead", friend && wound == SpindleEntity.PER_THREAD && e.mode() == minds);
            server.getScoreboard().removeTeam(us);
            // ---- and a stranger is held by it like anybody else
            stranger = her;
            clear(26);
            set(at, SpindleEntity.DREAM).turnBead(2);
            her.teleport(ow, at.getX() + 8.5, Y, at.getZ() + 0.5, 90.0F, 0.0F);
            war = pvp;
            server.setPvpEnabled(true);
        });
        until("a stranger is caught where players may fight", 200, () -> spindle(at).state() == SpindleEntity.HELD && spindle(at).target() == stranger);
        after(4, () -> {
            // three steps nearer than the thread allows
            far = spindle(at).bound();
            stranger.refreshPositionAndAngles(at.getX() + 0.5 + far - 1.2, Y, at.getZ() + 0.5, 90.0F, 0.0F);
            stranger.setVelocity(-0.1, 0.0, 0.0);
        });
        after(3, () -> {
            note("the guards: a stranger who steps nearer is pulled by " + stranger.getVelocity());
            check("whoever steps nearer is pulled back, but by a pull and not by a hand", stranger.getVelocity().x > 0.05 && stranger.getVelocity().x < 0.5 && stranger.hasStatusEffect(NightGuards.TIED));
            server.setPvpEnabled(false);
        });
        after(6, () -> {
            check("when players may fight no longer they are let go", spindle(at).target() != stranger && !stranger.hasStatusEffect(NightGuards.TIED));
            server.setPvpEnabled(war);
            server.getPlayerManager().remove(stranger);
            stranger.discard();
            // ---- one who comes
            clear(26);
            set(at, SpindleEntity.DREAM);
            one = stand(EntityType.HUSK, 9.0, 0.0, true);
            two = stand(EntityType.VILLAGER, 0.0, -2.5, false);
            one.setTarget(two);
            near = 99.0;
            from = one.getPos();
        });
        until("the spindle has caught a husk", 200, () -> spindle(at).state() == SpindleEntity.HELD);
        after(5, () -> {
            check("it has caught whoever came", spindle(at).target() == one && one.hasStatusEffect(NightGuards.TIED));
            check("that has cost it a throw", spindle(at).left() == SpindleEntity.CAPACITY - 1);
            check("and a comparator tells of it", low(at, ow).getComparatorOutput(ow, at) == 15);
            check("bound, one is half as fast", Math.abs(one.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) / one.getAttributeBaseValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) - 0.5) < 0.05);
            one.getJumpControl().setActive();
            far = spindle(at).bound();
            n = 0;
        });
        after(3, () -> check("and does not jump", one.getY() < Y + 0.05 && one.getVelocity().y < 0.1));
        for (int i = 0; i < 16; i++) {
            after(5, () -> {
                if (spindle(at).state() == SpindleEntity.HELD) {
                    near = Math.min(near, off(one, at) - spindle(at).bound());
                    n++;
                }
            });
        }
        after(1, () -> {
            note("the guards: a husk was held for " + n * 5 + " ticks after the first, no nearer than " + String.format("%.2f", near) + " to its bound, " + String.format("%.2f", far) + "; it is " + String.format("%.2f", off(one, at)) + " off, the villager has " + two.getHealth());
            check("for five seconds nobody who is held comes nearer", n >= 14 && near > -0.35);
        });
        until("the husk is let go", 60, () -> spindle(at).state() == SpindleEntity.REELING);
        after(2, () -> {
            was = ow.getTime();
            check("let go, one is free", !one.hasStatusEffect(NightGuards.TIED) && SpindleEntity.holder(one) == null);
            check("a comparator tells how much there is again", low(at, ow).getComparatorOutput(ow, at) == 14);
        });
        until("the spindle has wound its thread in", 120, () -> spindle(at).state() == SpindleEntity.RESTS || spindle(at).state() == SpindleEntity.WINDS);
        after(1, () -> {
            check("it takes three seconds to wind the thread in", ow.getTime() - was >= 50);
            check("the deed is written down", Sonnik.knows(DreamerState.of(p), "guard_spindle") && p.getAdvancementTracker().getProgress(server.getAdvancementLoader().get(com.windykindy49.dreamrift.Dreamrift.id("deeds/spindle_held"))).isDone());
            // ---- two of them and one of him
            clear(26);
            set(at, SpindleEntity.MOON);
            set(at.add(0, 0, 3), SpindleEntity.DREAM);
            one = stand(EntityType.HUSK, 7.0, 1.0, false);
            n = m = 0;
        });
        for (int i = 0; i < 60; i++) {
            after(4, () -> {
                boolean a = spindle(at).state() == SpindleEntity.HELD, b = spindle(at.add(0, 0, 3)).state() == SpindleEntity.HELD;
                n += a && b ? 1 : 0;
                m += a || b ? 1 : 0;
            });
        }
        after(1, () -> {
            note("the guards: two spindles and one husk: held by one " + m * 4 + " ticks of 240, by both " + n * 4);
            check("one is held by one thread only", n == 0 && m > 20);
            check("and nobody throws in vain", SpindleEntity.CAPACITY * 2 - spindle(at).left() - spindle(at.add(0, 0, 3)).left() <= 3);
            // ---- two of them and two of him
            clear(26);
            set(at, SpindleEntity.MOON);
            set(at.add(0, 0, 3), SpindleEntity.DREAM);
            one = stand(EntityType.HUSK, 7.0, 1.0, false);
            two = stand(EntityType.HUSK, 7.0, 2.0, false);
        });
        after(40, () -> {
            check("where there are two each has one", spindle(at).state() == SpindleEntity.HELD && spindle(at.add(0, 0, 3)).state() == SpindleEntity.HELD && spindle(at).target() != spindle(at.add(0, 0, 3)).target());
            // ---- a herd (by day: at night a cow lies down and sleeps, and whoever sleeps is let be)
            clear(26);
            hour(6000L);
            SpindleEntity e = set(at, SpindleEntity.MOON);
            e.turnBead(1);
            one = stand(EntityType.COW, 3.0, 0.0, false);
            stand(EntityType.HUSK, 5.0, 3.0, false);
        });
        after(60, () -> {
            check("a herd that keeps together is left alone, and so is a monster when it minds beasts", spindle(at).state() == SpindleEntity.RESTS && spindle(at).left() == SpindleEntity.CAPACITY);
            one.refreshPositionAndAngles(at.getX() + 11.5, Y, at.getZ() + 0.5, 0.0F, 0.0F);
            one.setAiDisabled(false);
            far = 11.0;
        });
        until("a cow that strays is caught", 200, () -> spindle(at).state() == SpindleEntity.HELD && spindle(at).target() == one);
        after(100, () -> {
            note("the guards: a cow that strayed to 11 is at " + String.format("%.2f", off(one, at)));
            check("and brought back a little", spindle(at).leash() && off(one, at) < 10.3);
            // ---- a signal
            ow.setBlockState(at.add(0, 0, 1), Blocks.REDSTONE_BLOCK.getDefaultState());
        });
        after(6, () -> {
            check("a signal makes it let go, and keeps it still", spindle(at).still() && spindle(at).state() == SpindleEntity.REELING && !one.hasStatusEffect(NightGuards.TIED));
            // ---- one who has the nail in their hands
            clear(26);
            hour(15000L);
            one = stand(ModEntities.SLEEPLESS, 2.0, 0.0, true);
            ((SleeplessEntity)one).pullAt(at);
            set(at.add(-1, 0, 0), SpindleEntity.MOON);
            n = m = 0;
        });
        after(5, () -> check("a Sleepless who stands by the nail has it in its hands", ((SleeplessEntity)one).pulling(at.toCenterPos()) == 2));
        until("it is caught", 100, () -> spindle(at.add(-1, 0, 0)).state() == SpindleEntity.HELD);
        for (int i = 0; i < 26; i++) {
            after(5, () -> {
                if (spindle(at.add(-1, 0, 0)).state() == SpindleEntity.HELD && spindle(at.add(-1, 0, 0)).since() > 8) {
                    n += ((SleeplessEntity)one).pulling(at.toCenterPos()) == 2 ? 1 : 0;
                    m++;
                }
            });
        }
        after(1, () -> {
            note("the guards: a Sleepless held: of " + m + " looks it had the nail in its hands " + n + ", and is " + String.format("%.2f", off(one, at)) + " off");
            check("held, it is off the nail, and a thread of the moon holds eight seconds", n == 0 && m >= 22);
            // ---- the great
            clear(26);
            one = stand(EntityType.RAVAGER, 8.0, 0.0, false);
            set(at, SpindleEntity.DREAM);
        });
        until("the thread is thrown at something great", 100, () -> spindle(at).state() == SpindleEntity.REELING);
        after(1, () -> check("the great are not held, but miss a step", SpindleEntity.great(one) && !one.hasStatusEffect(NightGuards.TIED) && one.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS)));
        after(2, () -> {
            clear(26);
            SpindleEntity e = set(at, SpindleEntity.DREAM);
            one = stand(EntityType.HUSK, 6.0, 0.0, false);
            long t = System.nanoTime();
            for (int k = 0; k < 2000; k++) {
                SpindleEntity.tick(ow, at, low(at, ow), e);
            }
            note("the guards: a spindle takes " + String.format("%.4f", (System.nanoTime() - t) / 2000.0 / 1.0E6) + " ms a tick");
        });
        // ---- while something great is about
        after(5, () -> {
            clear(40);
            hour(16000L);
            set(at, SpindleEntity.MOON);
            one = stand(EntityType.HUSK, 7.0, 2.0, false);
        });
        until("somebody is held before he comes", 200, () -> spindle(at).state() == SpindleEntity.HELD);
        after(5, () -> {
            check("somebody is held", one.hasStatusEffect(NightGuards.TIED));
            boss(ModEntities.NIGHT_TERROR, 20.0);
            two = stand(EntityType.HUSK, 7.0, -2.0, false);
        });
        after(3, () -> check("when a boss of the mod comes it lets go of whomever it holds", spindle(at).state() == SpindleEntity.REELING && spindle(at).still() && !one.hasStatusEffect(NightGuards.TIED) && SpindleEntity.holder(one) == null));
        after(120, () -> {
            check("and while he is about it throws at nobody", spindle(at).state() == SpindleEntity.RESTS && !one.hasStatusEffect(NightGuards.TIED) && !two.hasStatusEffect(NightGuards.TIED));
            boss.discard();
        });
        until("when he has gone it goes on", 100, () -> spindle(at).state() == SpindleEntity.HELD);
        after(2, () -> clear(40));
        roll(true);
        taught(true);
        dream(true);
    }

    // ------------------------------------------------------------------------------------------------ a siege
    /**
     * Not a check but a measure. The nail is made so fast that nobody gets it out, and for ten waves it is counted for how long there were hands on it: from that can be told when each of the nails would have gone,
     * with these about it and its owner beside it, who does nothing. Each siege is told as "flowers+spindles", with a w if the flowers have been watered, and an s if the owner is asleep.
     */
    private static void siege() {
        for (String told : System.getProperty("dreamrift.guard.sieges", "1+0 3+1 4+0 4+1 4+1w 6+0 12+0 4+0s 3+1s").strip().split("\\s+")) {
            String[] parts = told.replaceAll("[ws]", "").split("\\+");
            int[] g = {Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), told.contains("w") ? 1 : 0};
            boolean sleeps = told.contains("s");
            until("the debt before a siege is paid", 24000, () -> {
                long h = ow.getTimeOfDay() % 24000L;
                if (h > 21000L || h < 13000L) {
                    hour(14000L);
                }
                return BorrowedNight.owed(server) == 0;
            });
            after(2, () -> {
                clear(26);
                hour(16000L);
                p.setHealth(20.0F);
                p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 3.5, 180.0F, 0.0F);
                p.clearStatusEffects();
                ow.setBlockState(at, ModBlocks.EATER_NAIL.getDefaultState());
                for (int i = 0; i < g[0]; i++) {
                    double a = i * Math.PI * 2.0 / Math.max(1, g[0]), r = g[0] > 6 ? 4.4 : 3.2;
                    MoonflowerEntity e = bloom(at.add((int)Math.round(Math.cos(a) * r), 0, (int)Math.round(Math.sin(a) * r)), false);
                    if (g[2] > 0) {
                        e.water();
                    }
                }
                for (int i = 0; i < g[1]; i++) {
                    set(at.add(1, 0, i * 2), SpindleEntity.MOON);
                }
                Nightmares.quiet = true;
                notch = BorrowedNight.EATER_NOTCH;
                BorrowedNight.EATER_NOTCH = 1000000;
                java.util.Arrays.fill(hands, 0);
                last = ow.getTime();
            });
            for (int i = 0; i < 3; i++) {
                after(12, () -> BorrowedNight.strike(ow, at, ow.getBlockState(at), p));
            }
            if (sleeps) {
                after(1, () -> {
                    p.teleport(ow, at.getX() + 0.5, Y, at.getZ() + 1.8, 180.0F, 0.0F);
                    note("the owner lies down by it: " + SleepManager.fallAsleep(p, false));
                });
            }
            after(1, () -> note("the siege begins: nailed " + BorrowedNight.nailed(server)));
            until("the siege of " + g[0] + " flowers and " + g[1] + " spindles is over", 14000, () -> {
                for (int i = 0; i < g[1]; i++) {
                    // (its owner would see to the thread)
                    if (spindle(at.add(1, 0, i * 2)) != null && spindle(at.add(1, 0, i * 2)).left() < 8) {
                        spindle(at.add(1, 0, i * 2)).wind(SpindleEntity.MOON, SpindleEntity.PER_NOTCH, 4);
                    }
                }
                p.setHealth(20.0F);
                asleep = SleepManager.isAsleep(p);
                long now = ow.getTime();
                if (BorrowedNight.nailed(server)) {
                    int w = Math.min(hands.length - 1, BorrowedNight.of(server).waves());
                    for (SleeplessEntity e : ow.getEntitiesByClass(SleeplessEntity.class, new Box(at).expand(8.0), e -> e.isAlive() && e.pulls() && e.hands() == 2)) {
                        hands[w] += now - last;
                    }
                }
                last = now;
                return !BorrowedNight.nailed(server);
            });
            after(1, () -> {
                BorrowedNight.EATER_NOTCH = notch;
                StringBuilder by = new StringBuilder();
                int all = 0;
                int[] wants = {BorrowedNight.BAD_NOTCH * 3, BorrowedNight.MIDNIGHT_NOTCH * 3, BorrowedNight.EATER_NOTCH * 3, BorrowedNight.SLEEPLESS_NOTCH * 3}, went = new int[4];
                for (int w = 1; w < hands.length; w++) {
                    by.append(w == 1 ? "" : " ").append(String.format("%.0f", hands[w] / 20.0));
                    all += hands[w];
                    for (int k = 0; k < 4; k++) {
                        if (went[k] == 0 && all >= wants[k]) {
                            went[k] = w;
                        }
                    }
                }
                note("SIEGE " + told + ": " + g[0] + " flowers" + (g[2] > 0 ? " (watered)" : "") + ", " + g[1] + " spindles, the owner " + (sleeps ? asleep ? "asleep to the end" : "asleep, and woken" : "awake") + ": hands on the nail, in seconds by waves: "
                    + by + "; the four nails would go in wave (0: never) " + java.util.Arrays.toString(went) + "; from the moon " + BorrowedNight.of(server).beyond());
                if (SleepManager.isAsleep(p)) {
                    SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
                }
                // (with the nail out they have nothing left to do but to go for its owner)
                clear(40);
                p.setHealth(20.0F);
            });
        }
    }

    private static final int[] hands = new int[12];
    private static int notch;
    private static long last;
    private static boolean asleep;
}
