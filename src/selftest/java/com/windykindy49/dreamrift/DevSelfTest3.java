package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.blocksInPlot;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;
import static com.windykindy49.dreamrift.DevSelfTest.hold;
import static com.windykindy49.dreamrift.DevSelfTest.inPlot;
import static com.windykindy49.dreamrift.DevSelfTest.night;

import com.windykindy49.dreamrift.block.DreamMobileBlock;
import com.windykindy49.dreamrift.block.InterpreterTableBlock;
import com.windykindy49.dreamrift.block.MoonBasinBlock;
import com.windykindy49.dreamrift.block.NightmareBlocks;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.Fear;
import com.windykindy49.dreamrift.core.Gifts;
import com.windykindy49.dreamrift.core.Healing;
import com.windykindy49.dreamrift.core.Interpreter;
import com.windykindy49.dreamrift.core.Lull;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.Seepage;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.entity.DreamMoteEntity;
import com.windykindy49.dreamrift.entity.NightmareEntity;
import com.windykindy49.dreamrift.entity.ShadeEntity;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.item.DreamEssenceItem;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModPotions;
import com.windykindy49.dreamrift.station.StationBlock;
import com.windykindy49.dreamrift.station.StationBlockEntity;
import java.util.List;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtil;
import net.minecraft.potion.Potions;
import net.minecraft.recipe.BrewingRecipeRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

/** The checks of the third stage: potions, stations, lulling, nightmares and what follows them. */
final class DevSelfTest3 {
    private static ServerPlayerEntity p;
    private static ServerWorld ow;
    private static BlockPos home;
    private static int Y;
    private static CowEntity cow;
    private static ZombieEntity zombie;
    private static VillagerEntity villager;
    private static BlockPos wheel, still, basin, stand, table;
    private static Vec3d bodyAt;

    private DevSelfTest3() {
    }

    private static void during(int ticks, Runnable run) {
        for (int i = 0; i < ticks; i++) {
            after(1, run);
        }
    }

    private static void aim(Vec3d target) {
        Vec3d e = p.getEyePos();
        double dx = target.x - e.x, dy = target.y - e.y, dz = target.z - e.z;
        p.setYaw((float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F);
        p.setPitch((float)(-Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI));
        // nobody ticks a player who has no client behind them, so the head has to be turned by hand
        p.setHeadYaw(p.getYaw());
    }

    private static Nightmares.Session s() {
        return Nightmares.of(p.getUuid());
    }

    /** Lays the dreamer down at home into a nightmare of this rule. */
    private static void dreamBadly(Fear fear) {
        if (SleepManager.isAsleep(p)) {
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        }
        p.removeStatusEffect(ModEffects.WEARINESS);
        p.setHealth(p.getMaxHealth());
        p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
        d().badDream = true;
        d().badRule = fear.id;
        SleepManager.fallAsleep(p, false);
    }

    private static void solved(Fear fear) {
        Nightmares.Session s = s();
        check("nightmare of " + fear.id + " is beaten by its rule", s != null && s.solved && d().known.contains("fear." + fear.id) && !d().badDream && SleepManager.isDreaming(p));
        check("  and it leaves dreams and a scrap", inPlot(DreamMoteEntity.class).size() >= 16
            && inPlot(ItemEntity.class).stream().anyMatch(e -> e.getStack().isOf(ModItems.NIGHTMARE_SCRAP)));
        check("  and the dream is calm again", inPlot(NightmareEntity.class).isEmpty() && inPlot(ShadeEntity.class).isEmpty());
    }

    static void script(MinecraftServer server) {
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            home = DevSelfTest.home;
            Y = DevSelfTest.Y;
            Nightmares.allowStrong = false;
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            for (String r : new String[]{"spinning_wheel", "moon_basin", "interpreter_table", "dream_still", "night_light", "music_box", "sleepy_dart", "lullaby_flute", "wind_chimes",
                "nightmare_seed", "sleep_incense", "sleepy_tea", "sleep_trap", "bed_leash", "dream_thread", "dream_mobile"}) {
                check("recipe " + r, server.getRecipeManager().get(Dreamrift.id(r)).isPresent());
            }
            check("six potions", Registries.POTION.getIds().stream().filter(i -> i.getNamespace().equals("dreamrift")).count() == 6);
            ItemStack awkward = PotionUtil.setPotion(new ItemStack(Items.POTION), Potions.AWKWARD);
            check("sleep is brewed from sand", PotionUtil.getPotion(BrewingRecipeRegistry.craft(new ItemStack(ModItems.SLEEPY_SAND), awkward)) == ModPotions.SLEEP);
            check("deep sleep from sleep and redstone", PotionUtil.getPotion(BrewingRecipeRegistry.craft(new ItemStack(Items.REDSTONE), PotionUtil.setPotion(new ItemStack(Items.POTION), ModPotions.SLEEP)))
                == ModPotions.DEEP_SLEEP);
            // a stand with nobody near who knows the recipe
            stand = home.add(-5, 0, -5);
            ow.setBlockState(stand, Blocks.BREWING_STAND.getDefaultState());
            BrewingStandBlockEntity be = (BrewingStandBlockEntity)ow.getBlockEntity(stand);
            be.setStack(0, awkward.copy());
            be.setStack(3, new ItemStack(ModItems.SLEEPY_SAND));
            be.setStack(4, new ItemStack(Items.BLAZE_POWDER));
            // creatures to work on
            zombie = EntityType.ZOMBIE.create(ow);
            zombie.refreshPositionAndAngles(home.getX() + 8.5, Y, home.getZ() - 6.5, 0.0F, 0.0F);
            zombie.setPersistent();
            zombie.setAiDisabled(false);
            ow.spawnEntity(zombie);
            Slumber.drowse(zombie);
            check("a soft push only makes a creature drowsy", zombie.hasStatusEffect(ModEffects.DROWSINESS) && !zombie.hasStatusEffect(ModEffects.SLEEP));
            Slumber.drowse(zombie);
            check("the next one lays it down", zombie.hasStatusEffect(ModEffects.SLEEP));
            Slumber.dose(zombie, false, true);
            check("a deep dose makes the sleep deaf to noise", zombie.hasStatusEffect(ModEffects.DEEP_SLEEP) && !Slumber.rouse(zombie) && zombie.hasStatusEffect(ModEffects.SLEEP));
            zombie.damage(ow.getDamageSources().generic(), 1.0F);
            check("but harm still wakes", !zombie.hasStatusEffect(ModEffects.SLEEP));
            zombie.discard();
            cow = EntityType.COW.create(ow);
            cow.refreshPositionAndAngles(home.getX() - 8.5, Y, home.getZ() + 6.5, 0.0F, 0.0F);
            cow.setPersistent();
            cow.setAiDisabled(true);
            ow.spawnEntity(cow);
            for (int i = 0; i < 11; i++) {
                Lull.expose(cow, 20, 240);
            }
            check("music does nothing at once", !cow.hasStatusEffect(ModEffects.DROWSINESS));
            Lull.expose(cow, 20, 240);
            check("it adds up", cow.hasStatusEffect(ModEffects.DROWSINESS));
            cow.removeStatusEffect(ModEffects.DROWSINESS);
            // the spinning wheel with nobody asleep near it
            wheel = home.add(-9, 0, 9);
            ow.setBlockState(wheel, ModBlocks.SPINNING_WHEEL.getDefaultState());
            StationBlockEntity w = (StationBlockEntity)ow.getBlockEntity(wheel);
            w.setStack(0, new ItemStack(ModItems.TANGLED_THREAD));
            w.setStack(1, new ItemStack(ModItems.DREAM_POLLEN, 4));
        });
        after(60, () -> {
            BrewingStandBlockEntity be = (BrewingStandBlockEntity)ow.getBlockEntity(stand);
            check("a stand does not brew what nobody near has read of", PotionUtil.getPotion(be.getStack(0)) == Potions.AWKWARD && !be.getStack(3).isEmpty());
            d().known.add("potion.sleep");
            p.teleport(ow, stand.getX() + 2.5, Y, stand.getZ() + 0.5, 0.0F, 0.0F);
            StationBlockEntity w = (StationBlockEntity)ow.getBlockEntity(wheel);
            check("the wheel stands dead while nobody sleeps near", w.properties.get(2) == StationBlockEntity.BLOCKED && w.getStack(StationBlockEntity.OUTPUT).isEmpty()
                && !ow.getBlockState(wheel).get(StationBlock.WORKING));
            Slumber.sleep(cow, 2000);
        });
        after(140, () -> {
            StationBlockEntity w = (StationBlockEntity)ow.getBlockEntity(wheel);
            check("with a sleeper near, thread and dreams spin into dream thread", w.getStack(StationBlockEntity.OUTPUT).isOf(ModItems.DREAM_THREAD) && w.getStack(StationBlockEntity.OUTPUT).getCount() == 2
                && w.getStack(0).isEmpty() && w.getStack(1).isEmpty());
            // the still, at night
            night();
            still = home.add(-9, 0, 5);
            ow.setBlockState(still, ModBlocks.DREAM_STILL.getDefaultState());
            StationBlockEntity st = (StationBlockEntity)ow.getBlockEntity(still);
            ItemStack vial = new ItemStack(ModItems.DREAM_VIAL);
            DreamVialItem.setDreams(vial, 20);
            st.setStack(0, vial);
            st.setStack(1, DreamFragmentItem.of(EntityType.COW));
            st.setStack(2, ItemStack.EMPTY);
            // the basin under the open sky
            basin = home.add(-12, 0, 0);
            ow.setBlockState(basin, ModBlocks.MOON_BASIN.getDefaultState());
        });
        after(3, () -> {
            for (int i = 0; i < 5; i++) {
                ow.getBlockState(basin).scheduledTick(ow, basin, ow.random);
            }
            check("the basin gathers moonlight into water", ow.getBlockState(basin).get(MoonBasinBlock.WATER) >= 1);
            p.teleport(ow, basin.getX() + 1.5, Y, basin.getZ() + 0.5, 0.0F, 0.0F);
            hold(new ItemStack(Items.GLASS_BOTTLE));
            ow.getBlockState(basin).onUse(ow, p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(basin), Direction.UP, basin, false));
            check("a bottle takes moon water out of it", countItem(ModItems.MOON_WATER) == 1);
        });
        after(330, () -> {
            BrewingStandBlockEntity be = (BrewingStandBlockEntity)ow.getBlockEntity(stand);
            check("once the page is read, the stand brews the potion of sleep", PotionUtil.getPotion(be.getStack(0)) == ModPotions.SLEEP);
        });
        after(90, () -> {
            StationBlockEntity st = (StationBlockEntity)ow.getBlockEntity(still);
            ItemStack out = st.getStack(StationBlockEntity.OUTPUT);
            check("the still makes the essence of that creature's dream", out.isOf(ModItems.DREAM_ESSENCE) && "minecraft:cow".equals(DreamEssenceItem.mob(out)));
            check("out of eight dreams of the vial", DreamVialItem.dreams(st.getStack(0)) == 12);
            st.setStack(1, DreamFragmentItem.of(EntityType.PIG));
        });
        after(10, () -> {
            StationBlockEntity st = (StationBlockEntity)ow.getBlockEntity(still);
            check("one essence a night", st.properties.get(2) == StationBlockEntity.SPENT);
            // the interpreter's table
            table = home.add(-9, 0, 2);
            ow.setBlockState(table, ModBlocks.INTERPRETER_TABLE.getDefaultState().with(InterpreterTableBlock.BOOK, true));
            Dreamer d = d();
            ItemStack scraps = DreamFragmentItem.of(EntityType.COW);
            scraps.setCount(3);
            ItemStack first = Interpreter.fold(ow, table, p, d, scraps);
            check("three scraps fold into a page with a potion", first.isOf(ModItems.POTION_PAGE));
            ItemStack second = Interpreter.fold(ow, table, p, d, scraps);
            check("or into a map or a page", second.isOf(Items.FILLED_MAP) || second.isOf(ModItems.SONNIK_PAGE) || second.isOf(ModItems.POTION_PAGE));
            hold(first);
            int before = Interpreter.unknownPotions(d).size();
            ModItems.POTION_PAGE.use(ow, p, Hand.MAIN_HAND);
            check("the page teaches one potion", Interpreter.unknownPotions(d).size() == before - 1);
            List<net.minecraft.text.Text> hint = Interpreter.hint(p, d);
            check("a scrap of a nightmare gives a rule away", hint != null && d.known.stream().anyMatch(k -> k.startsWith("hint.")));
            // a potion of sleep drunk: one lies down where one stands
            p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            p.addStatusEffect(new StatusEffectInstance(ModEffects.DEEP_SLEEP, 2000, 0));
            p.addStatusEffect(new StatusEffectInstance(ModEffects.SLEEPWALKING, 600, 0));
            Slumber.dose(p, true, false);
        });
        after(3, () -> {
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            check("a potion of sleep lays the drinker down at once", SleepManager.isDreaming(p) && body != null);
            check("a deep sleep is not broken by a bell", d().deep && body != null && !Slumber.rouse(body) && SleepManager.isDreaming(p));
            check("a sleepwalker's body gets up", body != null && body.isWalking());
            bodyAt = body == null ? Vec3d.ZERO : body.getPos();
        });
        after(100, () -> {
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            check("and wanders off", body != null && body.getPos().distanceTo(bodyAt) > 1.5);
            bodyAt = body == null ? Vec3d.ZERO : body.getPos();
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(3, () -> {
            check("one wakes where the body has got to", !SleepManager.isAsleep(p) && p.getPos().distanceTo(bodyAt) < 2.5);
            p.removeStatusEffect(ModEffects.DEEP_SLEEP);
            // tied to the bed, it stays
            p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            ow.setBlockState(home.add(1, 0, 1), ModBlocks.BED_LEASH.getDefaultState());
            p.addStatusEffect(new StatusEffectInstance(ModEffects.SLEEPWALKING, 600, 0));
            SleepManager.fallAsleep(p, false);
        });
        after(3, () -> {
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            check("a tethered body does not walk", body != null && !body.isWalking());
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            ow.setBlockState(home.add(1, 0, 1), Blocks.AIR.getDefaultState());
            p.removeStatusEffect(ModEffects.SLEEPWALKING);
            // the mobile over the place one sleeps at
            BlockPos over = home.up(3);
            ow.setBlockState(over.up(), Blocks.OAK_PLANKS.getDefaultState());
            ow.setBlockState(over, ModBlocks.DREAM_MOBILE.getDefaultState().with(DreamMobileBlock.FILLED, true));
            ((DreamMobileBlock.Entity)ow.getBlockEntity(over)).essence = DreamEssenceItem.of(EntityType.COW);
            d().badDream = false;
        });

        // ---- nightmares, one rule after another; by day, so that no long night sends the Sleepless to the body
        after(1, DevSelfTest::day);
        after(3, () -> dreamBadly(Fear.CHASE));
        after(3, () -> {
            Nightmares.Session s = s();
            check("a bad dream is a nightmare by its rule", s != null && s.rules.equals(List.of(Fear.CHASE)) && s.nightmare != null && s.nightmare.getMode() == NightmareEntity.CHASE);
            check("the mobile adds an island of that creature's dream", "minecraft:cow".equals(d().essence) && blocksInPlot(Blocks.GRASS_BLOCK) > 40);
            check("the nightmare has its stage", blocksInPlot(Blocks.POLISHED_BLACKSTONE_BRICKS) > 60 && blocksInPlot(ModBlocks.NIGHTMARE_TRACE) > 3);
            ow.setBlockState(home.up(3), Blocks.AIR.getDefaultState());
            p.teleport(DreamWorld.world(server), s.stage.getX() + 6.5, s.stage.getY(), s.stage.getZ() + 0.5, 0.0F, 0.0F);
        });
        during(20, () -> {
            // looking away: it comes
            Nightmares.Session s = s();
            aim(s.nightmare.getEyePos().add(0.0, 0.0, 0.0).multiply(-1.0, 1.0, -1.0));
        });
        after(1, () -> check("unwatched, the nightmare of the chase comes on", s().look == 0 && !s().nightmare.isHeld()));
        during(110, () -> {
            Nightmares.Session s = s();
            if (s == null) {
                return;
            }
            if (s.nightmare != null && s.nightmare.isAlive()) {
                aim(s.nightmare.getEyePos());
            }
            if (p.age % 20 == 0) {
                Dreamrift.LOG.info("SELFTEST note: chase look=" + s.look + " held=" + (s.nightmare != null && s.nightmare.isHeld()) + " dist=" + (s.nightmare == null ? -1 : s.nightmare.distanceTo(p))
                    + " hp=" + p.getHealth() + " sees=" + (s.nightmare != null && p.canSee(s.nightmare)) + " solved=" + s.solved + " driven=" + s.driven + " pos=" + p.getPos());
            }
        });
        after(2, () -> {
            solved(Fear.CHASE);
            check("the first nightmare beaten makes one Lucid", d().rank == Dreamer.RANK_LUCID);
        });
        after(3, () -> check("a Lucid dreamer may fly in their own dream", p.getAbilities().allowFlying));

        after(3, () -> dreamBadly(Fear.DARKNESS));
        after(3, () -> {
            Nightmares.Session s = s();
            check("the dark sets out its flames", s != null && s.flames.size() >= 4 && blocksInPlot(ModBlocks.DREAM_FLAME) >= 4);
        });
        during(45, () -> {
            Nightmares.Session s = s();
            BlockPos f = s.flames.get(0);
            p.teleport(DreamWorld.world(server), f.getX() + 0.5, f.getY() + 1.0, f.getZ() + 0.5, 0.0F, 90.0F);
            aim(Vec3d.ofCenter(f));
        });
        after(1, () -> {
            Nightmares.Session s = s();
            int lit = 0;
            for (BlockPos f : s.flames) {
                if (DreamWorld.world(server).getBlockState(f).isOf(ModBlocks.DREAM_FLAME) && DreamWorld.world(server).getBlockState(f).get(NightmareBlocks.Flame.LIT)) {
                    lit++;
                }
            }
            check("flames one has turned from go out, and the last one leaves its place", lit == 0 && s.wisp != null && !s.wisp.isRemoved());
        });
        during(560, () -> {
            Nightmares.Session s = s();
            if (s != null && s.wisp != null && !s.wisp.isRemoved()) {
                p.teleport(DreamWorld.world(server), s.wisp.getX() - 2.0, s.wisp.getY() - 1.0, s.wisp.getZ(), 0.0F, 0.0F);
                aim(s.wisp.getPos());
            }
        });
        after(2, () -> solved(Fear.DARKNESS));

        after(3, () -> dreamBadly(Fear.DOORS));
        after(3, () -> {
            Nightmares.Session s = s();
            check("the doors: eight alike, and one came by one of them", s != null && s.doors.size() == 8 && s.entry != null && blocksInPlot(Blocks.DARK_OAK_DOOR) == 16
                && p.getBlockPos().getSquaredDistance(s.entry) <= 2.0);
            BlockPos wrong = s.doors.get(s.doors.indexOf(s.entry) == 0 ? 1 : 0);
            p.teleport(DreamWorld.world(server), wrong.getX() + 0.5, wrong.getY(), wrong.getZ() + 0.5, 0.0F, 0.0F);
        });
        after(2, () -> {
            Nightmares.Session s = s();
            check("any other door leads back into the room", s.wrong == 1 && p.getPos().distanceTo(s.room) < 1.0 && p.getHealth() < p.getMaxHealth());
            p.teleport(DreamWorld.world(server), s.entry.getX() + 0.5, s.entry.getY(), s.entry.getZ() + 0.5, 0.0F, 0.0F);
        });
        after(2, () -> solved(Fear.DOORS));

        after(3, () -> dreamBadly(Fear.FALLING));
        after(3, () -> {
            p.setOnGround(true);
            BlockPos o = DreamWorld.origin(d().plot);
            p.teleport(DreamWorld.world(server), o.getX() + 0.5, o.getY(), o.getZ() + 1.5, 0.0F, 0.0F);
        });
        during(40, () -> p.setOnGround(true));
        after(1, () -> {
            BlockPos o = DreamWorld.origin(d().plot);
            Dreamrift.LOG.info("SELFTEST note: under the dreamer " + DreamWorld.world(server).getBlockState(o.add(0, -1, 1)) + " holding=" + s().holding + " ground=" + p.isOnGround() + " at " + p.getPos() + " o=" + o);
            check("the floor crumbles under the one who holds on", DreamWorld.world(server).getBlockState(o.add(0, -1, 1)).isAir());
            p.teleport(DreamWorld.world(server), p.getX(), DreamWorld.FALL_BELOW - 4.0, p.getZ(), 0.0F, 0.0F);
        });
        after(3, () -> {
            solved(Fear.FALLING);
            check("  for the bottom was the way out", p.getY() > DreamWorld.FALL_BELOW + 20);
        });

        after(3, () -> dreamBadly(Fear.SILENCE));
        after(3, () -> {
            Nightmares.Session s = s();
            check("the silence has its bell", s != null && s.bell != null && DreamWorld.world(server).getBlockState(s.bell).isOf(Blocks.BELL));
            p.teleport(DreamWorld.world(server), s.stage.getX() + 0.5, s.stage.getY(), s.stage.getZ() - 7.5, 0.0F, 0.0F);
            p.setSprinting(true);
        });
        during(30, () -> {
            // running about: every step is heard
            p.teleport(DreamWorld.world(server), p.getX() + (p.age % 2 == 0 ? 0.3 : -0.3), p.getY(), p.getZ(), 0.0F, 0.0F);
        });
        after(1, () -> {
            Nightmares.Session s = s();
            check("noise calls the nightmare", s.nightmare.distanceTo(p) < 6.0 || p.getHealth() < p.getMaxHealth());
            p.setSprinting(false);
            UseBlockCallback.EVENT.invoker().interact(p, p.getWorld(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(s.bell), Direction.UP, s.bell, false));
        });
        after(2, () -> solved(Fear.SILENCE));

        after(3, () -> dreamBadly(Fear.MIRE));
        after(3, () -> {
            Nightmares.Session s = s();
            check("the mire sends its nightmare slowly", s != null && s.nightmare != null && s.nightmare.getMode() == NightmareEntity.MIRE);
        });
        during(60, () -> p.teleport(DreamWorld.world(server), p.getX() + (p.age % 2 == 0 ? 0.25 : -0.25), p.getY(), p.getZ(), 0.0F, 0.0F));
        after(1, () -> check("the harder one pulls, the slower one goes", p.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS) && s().still == 0));
        after(175, () -> solved(Fear.MIRE));

        after(3, () -> dreamBadly(Fear.DOUBLE));
        after(3, () -> {
            Nightmares.Session s = s();
            check("the double wears one's own face and one holds a blade", s != null && s.nightmare != null && p.getUuid().equals(s.nightmare.getFace()) && p.getMainHandStack().isOf(ModItems.NIGHTMARE_BLADE));
            p.teleport(DreamWorld.world(server), s.stage.getX() + 4.5, s.stage.getY(), s.stage.getZ() + 0.5, 90.0F, 0.0F);
            float before = p.getHealth();
            AttackEntityCallback.EVENT.invoker().interact(p, p.getWorld(), Hand.MAIN_HAND, s.nightmare, null);
            check("every blow of one's own lands on oneself", p.getHealth() < before && s.nightmare.getHealth() == s.nightmare.getMaxHealth());
            p.getInventory().selectedSlot = (p.getInventory().selectedSlot + 1) % 9;
            p.getInventory().setStack(p.getInventory().selectedSlot, ItemStack.EMPTY);
        });
        after(90, () -> {
            solved(Fear.DOUBLE);
            check("  and the blade is gone with it", countItem(ModItems.NIGHTMARE_BLADE) == 0);
        });

        after(3, () -> dreamBadly(Fear.FAMILIAR));
        after(3, () -> {
            Nightmares.Session s = s();
            check("six familiar faces, five of them with shadows", s != null && s.faces.size() == 6 && s.trueFace != null && blocksInPlot(ModBlocks.NIGHTMARE_TRACE) == 5);
            Entity wrong = s.faces.get(s.faces.get(0) == s.trueFace ? 1 : 0);
            UseEntityCallback.EVENT.invoker().interact(p, p.getWorld(), Hand.MAIN_HAND, wrong, null);
            check("a wrong guess turns into a shade", s.wrong == 1 && s.faces.size() == 5 && inPlot(ShadeEntity.class).size() == 1);
            UseEntityCallback.EVENT.invoker().interact(p, p.getWorld(), Hand.MAIN_HAND, s.trueFace, null);
        });
        after(2, () -> solved(Fear.FAMILIAR));

        after(3, () -> dreamBadly(Fear.LATENESS));
        after(3, () -> {
            Nightmares.Session s = s();
            check("being late: a goal one cannot reach", s != null && s.goal != null && !s.goal.isRemoved());
            Vec3d was = s.goal.getPos();
            p.teleport(DreamWorld.world(server), p.getX() + (was.x - p.getX()) * 0.05, p.getY(), p.getZ() + (was.z - p.getZ()) * 0.05, 0.0F, 0.0F);
        });
        during(4, () -> {
            Nightmares.Session s = s();
            Vec3d g = s.goal.getPos();
            p.teleport(DreamWorld.world(server), p.getX() + Math.signum(g.x - p.getX()) * 0.4, p.getY(), p.getZ() + Math.signum(g.z - p.getZ()) * 0.4, 0.0F, 0.0F);
        });
        after(1, () -> {
            Nightmares.Session s = s();
            check("it draws away from one who goes after it", s.goal.getPos().distanceTo(p.getPos()) > 9.0);
        });
        after(700, () -> solved(Fear.LATENESS));

        // ---- driving a nightmare off by force, and what follows a nightmare
        after(3, () -> {
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.setHealth(p.getMaxHealth());
            // by the bed with the headboard this time, so that the place remembers
            p.teleport(ow, DevSelfTest.bedFoot.getX() + 0.5, Y, DevSelfTest.bedFoot.getZ() + 0.5, 0.0F, 0.0F);
            d().badDream = true;
            d().badRule = Fear.CHASE.id;
            SleepManager.fallAsleep(p, false);
        });
        after(3, () -> {
            Nightmares.Session s = s();
            check("a rule beaten before is beaten quicker", s != null && s.ease < 1.0);
            s.nightmare.damage(p.getDamageSources().playerAttack(p), 500.0F);
        });
        after(25, () -> {
            Nightmares.Session s = s();
            check("struck down, the nightmare is only driven off", s != null && s.driven && !s.solved && inPlot(NightmareEntity.class).isEmpty());
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        after(3, () -> {
            BlockPos board = Seepage.headboard(ow, p.getBlockPos());
            check("it waits for the next night", d().badDream && d().badRule.equals(Fear.CHASE.id));
            check("and leaves a dark stain on the headboard", board != null && Seepage.stains(ow, board) == 1);
            if (board != null) {
                check("moon water washes the stain off", Seepage.wash(ow, board) && Seepage.stains(ow, board) == 0);
                for (int i = 0; i < 3; i++) {
                    d().bodyX = board.getX() + 0.5;
                    d().bodyY = board.getY();
                    d().bodyZ = board.getZ() + 1.5;
                    Seepage.onFullSleep(p, d());
                }
                check("the headboard remembers full dreams slept by it", Seepage.dreams(ow, board) == 3);
            }
        });
        after(110, () -> {
            check("a bad dream that waits is felt in the waking world", p.hasStatusEffect(ModEffects.BAD_DREAM));
            hold(new ItemStack(ModItems.MOON_WATER));
            ModItems.MOON_WATER.finishUsing(p.getMainHandStack(), ow, p);
            check("moon water takes it away", !d().badDream && !p.hasStatusEffect(ModEffects.BAD_DREAM));
            // morning gifts
            Dreamer d = d();
            d.earned.clear();
            d.earned.add(Gifts.FEARLESS);
            d.dreamsThisSleep = 35;
            Gifts.onWake(p, d, true, true, true, true);
            check("two gifts earned: one is to be chosen", d.gifts.size() == 2 && !p.hasStatusEffect(ModEffects.FEARLESS));
            check("the chosen one is given", Gifts.claim(p, Gifts.FEARLESS) && p.hasStatusEffect(ModEffects.FEARLESS) && d.gifts.isEmpty());
            d.dreamsThisSleep = 0;
            p.getHungerManager().setFoodLevel(6);
            Gifts.onWake(p, d, true, true, true, false);
            check("a quiet full night feeds", p.getHungerManager().getFoodLevel() == 20);
            Gifts.onWake(p, d, false, true, true, false);
            check("no gift for one who was woken", d.gifts.isEmpty());
            // with many rules known, a nightmare may come by two at once
            Nightmares.allowStrong = true;
            d.badDream = true;
            d.badRule = Fear.CHASE.id;
            int two = 0;
            for (int i = 0; i < 60; i++) {
                if (Nightmares.decide(p, d, ow, home).contains("+")) {
                    two++;
                }
            }
            check("one who knows many fears meets them two at a time", two > 15 && two < 58);
            Nightmares.allowStrong = false;
            d.badDream = false;
            d.badRule = "";
            // someone else's nightmare
            villager = EntityType.VILLAGER.create(ow);
            villager.refreshPositionAndAngles(home.getX() + 4.5, Y, home.getZ() + 4.5, 0.0F, 0.0F);
            villager.setPersistent();
            ow.spawnEntity(villager);
            Slumber.sleep(villager, 6000);
            Healing.trouble(villager, Fear.DOORS);
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.teleport(ow, home.getX() + 3.5, Y, home.getZ() + 3.5, 0.0F, 0.0F);
        });
        after(3, () -> {
            hold(new ItemStack(ModItems.DREAM_SPINDLE));
            ModItems.DREAM_SPINDLE.useOnEntity(p.getMainHandStack(), p, villager, Hand.MAIN_HAND);
        });
        after(3, () -> {
            Nightmares.Session s = s();
            check("a troubled villager dreams a nightmare with a rule of its own", SleepManager.isDreaming(p) && s != null && s.rules.equals(List.of(Fear.DOORS)) && blocksInPlot(Blocks.COBBLESTONE) > 100);
            if (s != null && s.entry != null) {
                p.teleport(DreamWorld.world(server), s.entry.getX() + 0.5, s.entry.getY(), s.entry.getZ() + 0.5, 0.0F, 0.0F);
            }
        });
        after(3, () -> {
            check("beating it there heals the villager", !Healing.troubled(villager) && villager.getGossip().getReputationFor(p.getUuid(), t -> true) > 0 && d().earned.contains(Gifts.GRATITUDE));
            check("  and it is not one's own fear that was beaten", SleepManager.isDreaming(p));
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            villager.discard();
            cow.discard();
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.removeStatusEffect(ModEffects.FEARLESS);
            p.setHealth(p.getMaxHealth());
            p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }
}
