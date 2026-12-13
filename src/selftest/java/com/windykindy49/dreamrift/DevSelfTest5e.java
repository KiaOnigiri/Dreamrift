package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.SleeplessEntity;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.forge.Forge;
import com.windykindy49.dreamrift.forge.ForgeBlock;
import com.windykindy49.dreamrift.forge.ForgeEffects;
import com.windykindy49.dreamrift.forge.MoonNotchRecipe;
import com.windykindy49.dreamrift.item.DreamEssenceItem;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** The checks of the oniric forge: what it takes, sockets and the three ways of opening each, the pairings, the work done in sleep, and what every property does. */
final class DevSelfTest5e {
    private static ServerPlayerEntity p, q;
    private static ServerWorld ow, plane;
    private static int Y;
    private static BlockPos at;
    private static ForgeBlock.Entity forge;
    private static ItemStack helmet, chest, sword, mended, legs, loyal;
    private static CowEntity cow, shot, sleeper;
    private static ZombieEntity zombie;
    private static PhantomEntity phantom;
    private static int sleeps;

    private DevSelfTest5e() {
    }

    private static ItemStack with(Item item, int sockets, String... props) {
        ItemStack stack = new ItemStack(item);
        Forge.open(stack, sockets);
        for (String prop : props) {
            NbtCompound tag = stack.getOrCreateSubNbt(Forge.TAG);
            net.minecraft.nbt.NbtList list = tag.getList("Props", 10);
            NbtCompound one = new NbtCompound();
            int colon = prop.indexOf('@');
            one.putString("Id", colon < 0 ? prop : prop.substring(0, colon));
            if (colon >= 0) {
                one.putString("Mob", prop.substring(colon + 1));
            }
            one.putBoolean("Big", List.of("sleep_not_death", "third_eye", "waking_dash", "air_step", "fear", "moon_lode", "loyalty").contains(one.getString("Id")));
            list.add(one);
            tag.put("Props", list);
        }
        return stack;
    }

    private static ItemStack essence(EntityType<?> of) {
        return DreamEssenceItem.of(of);
    }

    private static ItemStack vial(int dreams) {
        ItemStack vial = new ItemStack(ModItems.DREAM_VIAL);
        DreamVialItem.setDreams(vial, dreams);
        return vial;
    }

    private static String pair(ItemStack thing, Item crystal, ItemStack a, ItemStack b) {
        Forge.Combo combo = Forge.match(thing, new ItemStack(crystal), a, b);
        return combo == null ? null : combo.property();
    }

    private static void lay(ItemStack thing, ItemStack crystal, ItemStack a, ItemStack b) {
        forge.setStack(ForgeBlock.THING, thing);
        forge.setStack(ForgeBlock.CRYSTAL, crystal);
        forge.setStack(ForgeBlock.FIRST, a);
        forge.setStack(ForgeBlock.SECOND, b);
    }

    private static void strip() {
        p.getInventory().clear();
    }

    /** A sleep of the given length is slept through in a moment: the sleeper lies down now, and the next step wakes them as if that long had passed. */
    private static void lieDown() {
        p.removeStatusEffect(ModEffects.WEARINESS);
        p.teleport(ow, at.getX() + 3.5, Y, at.getZ() + 0.5, 0.0F, 0.0F);
        SleepManager.fallAsleep(p, false);
    }

    private static void rise(long slept) {
        d().sleepStart = p.getServer().getOverworld().getTime() - slept;
        d().lastFullSleepDay = -1L;
        SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        p.removeStatusEffect(ModEffects.WEARINESS);
        sleeps++;
    }

    static void script(MinecraftServer server) {
        // the dreamer's own things are put by while this goes on, and given back at the end
        final net.minecraft.nbt.NbtList[] put = new net.minecraft.nbt.NbtList[1];
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            plane = Plane.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.clearStatusEffects();
            DevSelfTest.day();
            Rules.set(Rules.Mode.WAR);
            ForgeEffects.reset();
            d().badDream = false;
            d().nightmare = "";
            d().memory = new NbtCompound();
            d().diary.clear();
            put[0] = p.getInventory().writeNbt(new net.minecraft.nbt.NbtList());
            strip();
            at = DevSelfTest.home.add(-5, 0, -3);
            p.teleport(ow, at.getX() + 3.5, Y, at.getZ() + 0.5, 0.0F, 0.0F);
            q = DevSelfTest.fake(server, "Smith");
            DreamerState.of(q).awakened = true;
            q.teleport(ow, at.getX() + 60.5, Y, at.getZ() + 0.5, 0.0F, 0.0F);

            // ---- what is written down
            check("twenty-eight pairings of the forge are described", Forge.combos().size() == 28);
            check("the forge and the three notches can be made", List.of("oniric_forge", "small_notch", "weaver_notch", "moon_notch").stream().allMatch(n -> server.getRecipeManager().get(Dreamrift.id(n)).isPresent()));
            check("the book has pages for the forge", Sonnik.ENTRIES.containsAll(List.of("forge", "sockets", "small_properties", "essence_properties", "big_properties")));
            // ---- what the forge takes, and as what
            ItemStack axe = new ItemStack(Items.IRON_AXE), bow = new ItemStack(Items.BOW), shield = new ItemStack(Items.SHIELD), rod = new ItemStack(Items.FISHING_ROD);
            check("the forge knows a thing by its kind", Forge.fits(Forge.Target.HELMET, new ItemStack(Items.IRON_HELMET)) && !Forge.fits(Forge.Target.BOOTS, new ItemStack(Items.IRON_HELMET))
                && Forge.fits(Forge.Target.MELEE, new ItemStack(Items.DIAMOND_SWORD)) && !Forge.fits(Forge.Target.DIGGER, new ItemStack(Items.DIAMOND_SWORD))
                && Forge.fits(Forge.Target.MELEE, axe) && Forge.fits(Forge.Target.DIGGER, axe) && Forge.fits(Forge.Target.RANGED, bow) && Forge.fits(Forge.Target.RANGED, new ItemStack(Items.CROSSBOW))
                && Forge.fits(Forge.Target.SHIELD, shield) && Forge.fits(Forge.Target.ROD, rod) && Forge.fits(Forge.Target.PICKAXE, new ItemStack(ModItems.DREAMSTONE_PICKAXE))
                && Forge.fits(Forge.Target.CHESTPLATE, new ItemStack(Items.ELYTRA)));
            check("it takes armour, weapons, tools and shields, and nothing else", Forge.forgeable(axe) && Forge.forgeable(shield) && Forge.forgeable(rod) && Forge.forgeable(new ItemStack(Items.LEATHER_BOOTS))
                && !Forge.forgeable(new ItemStack(Items.STICK)) && !Forge.forgeable(new ItemStack(Items.CARVED_PUMPKIN)) && !Forge.forgeable(new ItemStack(Items.FLINT_AND_STEEL)));
            check("each kind of thing has its deed for the second socket", Forge.deedOf(new ItemStack(Items.IRON_HELMET)) == Forge.Deed.LONG_NIGHT && Forge.deedOf(bow) == Forge.Deed.KILLS
                && Forge.deedOf(axe) == Forge.Deed.KILLS && Forge.deedOf(new ItemStack(Items.IRON_SHOVEL)) == Forge.Deed.MINED && Forge.deedOf(shield) == Forge.Deed.BLOCKED && Forge.deedOf(rod) == Forge.Deed.CAUGHT);

            // ---- the pairings
            ItemStack hat = with(Items.IRON_HELMET, 3), plate = with(Items.IRON_CHESTPLATE, 3), boots = with(Items.IRON_BOOTS, 3), blade = with(Items.IRON_SWORD, 3), pick = with(Items.IRON_PICKAXE, 3);
            Item ripe = ModItems.MATURE_ONIRITE, hard = ModItems.REINFORCED_ONIRITE;
            ItemStack none = ItemStack.EMPTY;
            check("ripe onirite and a plain catalyst give a small property after the kind of thing", "moon_gaze".equals(pair(hat, ripe, new ItemStack(ModItems.MOON_WATER), none))
                && "moon_catch".equals(pair(with(Items.FISHING_ROD, 1), ripe, new ItemStack(ModItems.MOON_WATER), none)) && "light_sleep".equals(pair(hat, ripe, none, new ItemStack(Items.AMETHYST_SHARD)))
                && "sleep_mending".equals(pair(blade, ripe, new ItemStack(Items.AMETHYST_SHARD), none)) && "calm".equals(pair(plate, ripe, new ItemStack(ModItems.SLEEP_GRASS), none))
                && "quiet_hand".equals(pair(pick, ripe, new ItemStack(ModItems.SLEEP_GRASS), none)) && "lulling".equals(pair(with(Items.IRON_AXE, 1), ripe, new ItemStack(ModItems.SLEEPY_SAND), none))
                && "sand_hide".equals(pair(plate, ripe, new ItemStack(ModItems.SLEEPY_SAND), none)) && "ward".equals(pair(with(Items.SHIELD, 1), ripe, new ItemStack(ModItems.DREAM_CATCHER), none))
                && "sleepy_string".equals(pair(with(Items.BOW, 1), ripe, new ItemStack(ModItems.SLEEPY_DART), none)));
            check("two catalysts go in either order", "soft_step".equals(pair(boots, ripe, new ItemStack(Items.FEATHER), new ItemStack(ModItems.DREAM_POLLEN)))
                && "soft_step".equals(pair(boots, ripe, new ItemStack(ModItems.DREAM_POLLEN), new ItemStack(Items.FEATHER))) && "cloud_sole".equals(pair(boots, ripe, new ItemStack(ModItems.CLOUD_WOOL), none))
                && pair(boots, ripe, new ItemStack(Items.FEATHER), none) == null);
            check("the essence of a dream gives what was particular to the dreamer", "fish_breath".equals(pair(plate, ripe, essence(EntityType.COD), none)) && "bat_sense".equals(pair(hat, ripe, essence(EntityType.BAT), none))
                && "cat_ward".equals(pair(hat, ripe, none, essence(EntityType.OCELOT))) && "spider_tread".equals(pair(boots, ripe, essence(EntityType.CAVE_SPIDER), none))
                && "golem_weight".equals(pair(plate, ripe, essence(EntityType.IRON_GOLEM), none)) && "fox_run".equals(pair(with(Items.IRON_LEGGINGS, 1), ripe, essence(EntityType.FOX), none))
                && pair(hat, ripe, essence(EntityType.COW), none) == null);
            check("the essence of anything hostile makes a weapon remember that kind, and of nothing else", "hunter".equals(pair(blade, ripe, essence(EntityType.ZOMBIE), none))
                && "hunter".equals(pair(with(Items.BOW, 1), ripe, essence(EntityType.SPIDER), none)) && pair(blade, ripe, essence(EntityType.COW), none) == null);
            check("onirite tempered in a nightmare and something rare give a big property", "third_eye".equals(pair(hat, hard, new ItemStack(ModItems.MOON_GLASS), essence(EntityType.COW)))
                && "moon_lode".equals(pair(pick, hard, new ItemStack(ModItems.MOON_GLASS), none)) && "sleep_not_death".equals(pair(plate, hard, new ItemStack(ModItems.NIGHTMARE_STING), none))
                && "air_step".equals(pair(boots, hard, new ItemStack(Items.PHANTOM_MEMBRANE), new ItemStack(ModItems.CLOUD_WOOL))) && "fear".equals(pair(blade, hard, new ItemStack(ModItems.NIGHTMARE_SEED), none))
                && "waking_dash".equals(pair(with(Items.IRON_LEGGINGS, 2), hard, new ItemStack(ModItems.DREAM_THREAD), new ItemStack(Items.ENDER_PEARL)))
                && pair(boots, hard, new ItemStack(ModItems.CLOUD_WOOL), none) == null && pair(pick, ripe, new ItemStack(ModItems.MOON_GLASS), none) == null);
            check("loyalty takes ripe onirite and sixteen dreams out of a vial, on any thing", "loyalty".equals(pair(pick, hard, new ItemStack(ripe), vial(20))) && "loyalty".equals(pair(hat, hard, vial(16), new ItemStack(ripe)))
                && pair(pick, hard, new ItemStack(ripe), vial(10)) == null);
            Forge.Combo small = Forge.match(hat, new ItemStack(ripe), new ItemStack(ModItems.MOON_WATER), none), big = Forge.match(hat, new ItemStack(hard), new ItemStack(ModItems.MOON_GLASS), essence(EntityType.COW));
            check("a small property takes one socket, a big one two, and none goes where there is no room", Forge.cannotSet(with(Items.IRON_HELMET, 0), small) != null && Forge.cannotSet(with(Items.IRON_HELMET, 1), small) == null
                && "no_socket".equals(Forge.cannotSet(with(Items.IRON_HELMET, 1), big)) && Forge.cannotSet(with(Items.IRON_HELMET, 2), big) == null
                && "no_socket".equals(Forge.cannotSet(with(Items.IRON_HELMET, 3, "third_eye", "light_sleep"), small)) && "has".equals(Forge.cannotSet(with(Items.IRON_HELMET, 3, "moon_gaze"), small)));
            // the moon notch, made by hand
            CraftingInventory grid = new CraftingInventory(new ScreenHandler(null, -1) {
                @Override
                public ItemStack quickMove(net.minecraft.entity.player.PlayerEntity player, int slot) {
                    return ItemStack.EMPTY;
                }

                @Override
                public boolean canUse(net.minecraft.entity.player.PlayerEntity player) {
                    return true;
                }
            }, 3, 3);
            grid.setStack(0, new ItemStack(ModItems.MOON_GLASS));
            grid.setStack(4, essence(EntityType.COW));
            grid.setStack(8, vial(20));
            MoonNotchRecipe recipe = (MoonNotchRecipe)server.getRecipeManager().get(Dreamrift.id("moon_notch")).orElseThrow();
            boolean made = recipe.matches(grid, ow) && recipe.craft(grid, ow.getRegistryManager()).isOf(ModItems.MOON_NOTCH) && DreamVialItem.dreams(recipe.getRemainder(grid).get(8)) == 4;
            grid.setStack(8, vial(15));
            check("a moon notch is made of moon glass, an essence and sixteen dreams out of a vial; the vial stays", made && !recipe.matches(grid, ow));

            // ---- at the forge: notches, at once
            ow.setBlockState(at, ModBlocks.ONIRIC_FORGE.getDefaultState());
            ModBlocks.ONIRIC_FORGE.onPlaced(ow, at, ow.getBlockState(at), p, new ItemStack(ModItems.ONIRIC_FORGE));
            forge = (ForgeBlock.Entity)ow.getBlockEntity(at);
            check("the forge belongs to whoever set it down", forge != null && p.getUuid().equals(forge.owner) && forge.status(p) == ForgeBlock.EMPTY);
            sword = new ItemStack(Items.IRON_SWORD);
            lay(new ItemStack(Items.STICK), none, none, none);
            boolean unfit = forge.status(p) == ForgeBlock.UNFIT;
            lay(sword, new ItemStack(ModItems.MOON_NOTCH), none, none);
            boolean order = forge.status(p) == ForgeBlock.NOTCH_ORDER && !forge.strike(p);
            lay(sword, new ItemStack(ModItems.SMALL_NOTCH, 2), none, none);
            boolean ready = forge.status(p) == ForgeBlock.NOTCH && Forge.sockets(forge.preview()) == 1 && Forge.sockets(sword) == 0;
            boolean cut = forge.strike(p) && Forge.sockets(sword) == 1 && forge.getStack(ForgeBlock.CRYSTAL).getCount() == 1 && forge.status(p) == ForgeBlock.NOTCH_ORDER;
            check("sockets are opened in order, and a notch is cut at once", unfit && order && ready && cut);
            forge.setStack(ForgeBlock.CRYSTAL, new ItemStack(ModItems.MOON_NOTCH));
            forge.strike(p);
            forge.setStack(ForgeBlock.CRYSTAL, new ItemStack(ModItems.WEAVER_NOTCH));
            forge.strike(p);
            forge.setStack(ForgeBlock.CRYSTAL, new ItemStack(ModItems.WEAVER_NOTCH));
            check("no thing has more than three sockets", Forge.sockets(sword) == 3 && forge.status(p) == ForgeBlock.NOTCH_ORDER && !forge.strike(p));

            // ---- at the forge: a property waits for its owner's sleep
            helmet = new ItemStack(Items.IRON_HELMET);
            lay(helmet, new ItemStack(ripe, 2), new ItemStack(ModItems.MOON_WATER, 2), none);
            boolean shut = forge.status(p) == ForgeBlock.NO_SOCKET && !ow.getBlockState(at).get(ForgeBlock.PRIMED);
            Forge.open(helmet, 1);
            forge.markDirty();
            check("with a socket open, a crystal and a catalyst laid, the forge waits for its owner's sleep", shut && forge.status(p) == ForgeBlock.READY && forge.status(q) == ForgeBlock.READY_OTHERS
                && ow.getBlockState(at).get(ForgeBlock.PRIMED) && Forge.has(forge.preview(), "moon_gaze") && !Forge.has(helmet, "moon_gaze") && !forge.strike(p));
            forge.setStack(ForgeBlock.SECOND, new ItemStack(Items.DIRT));
            boolean spoiled = forge.status(p) == ForgeBlock.NO_PAIR && !ow.getBlockState(at).get(ForgeBlock.PRIMED);
            forge.setStack(ForgeBlock.SECOND, none);
            check("what does not go together is not forged", spoiled && forge.status(p) == ForgeBlock.READY);
            // things to carry through the sleeps: one to have its first socket opened by sleeping, one to mend
            Sonnik.learn(p, "forge");
            chest = new ItemStack(Items.IRON_CHESTPLATE);
            mended = with(Items.IRON_SWORD, 1, "sleep_mending");
            mended.setDamage(100);
            p.getInventory().insertStack(chest);
            p.getInventory().insertStack(mended);
            chest = p.getInventory().getStack(0);
            mended = p.getInventory().getStack(1);
            lieDown();
        });
        after(6, () -> {
            check("(asleep by the forge)", SleepManager.isAsleep(p));
            rise(400L);
        });
        after(3, () -> {
            check("woken before the sleep was a full one, nothing is spent and nothing is done", !Forge.has(helmet, "moon_gaze") && forge.getStack(ForgeBlock.CRYSTAL).getCount() == 2
                && forge.status(p) == ForgeBlock.READY && Forge.count(chest = p.getInventory().getStack(0), "sleeps") == 0 && p.getInventory().getStack(1).getDamage() == 100);
            lieDown();
        });
        after(6, () -> rise(SleepManager.FULL_SLEEP + 10L));
        after(3, () -> {
            helmet = forge.getStack(ForgeBlock.THING);
            chest = p.getInventory().getStack(0);
            mended = p.getInventory().getStack(1);
            check("after a full sleep of its owner within eight blocks the property is in the thing, and the crystal and the catalyst are spent", Forge.has(helmet, "moon_gaze") && Forge.used(helmet) == 1
                && forge.getStack(ForgeBlock.CRYSTAL).getCount() == 1 && forge.getStack(ForgeBlock.FIRST).getCount() == 1 && forge.status(p) == ForgeBlock.HAS && !ow.getBlockState(at).get(ForgeBlock.PRIMED)
                && d().count("properties_forged") == 1 && Sonnik.knows(d(), "small_properties"));
            check("a full sleep with a thing counts towards its first socket", Forge.count(chest, "sleeps") == 1 && Forge.sockets(chest) == 0);
            check("a thing that mends in sleep is a tenth mended by each sleep", mended.getDamage() == 100 - mended.getMaxDamage() / 10);
            // the last property can be taken out again
            lay(helmet, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY);
            boolean can = forge.status(p) == ForgeBlock.REMOVE && !Forge.has(forge.preview(), "moon_gaze");
            check("the forge takes the last property out: the socket stays open, the crystal comes back raw", can && forge.strike(p) && !Forge.has(helmet, "moon_gaze") && Forge.sockets(helmet) == 1
                && forge.getStack(ForgeBlock.CRYSTAL).isOf(ModItems.RAW_ONIRITE) && forge.status(p) == ForgeBlock.NO_PAIR);
            forge.clear();
            lieDown();
        });
        after(6, () -> rise(SleepManager.FULL_SLEEP + 10L));
        after(3, DevSelfTest5e::lieDown);
        after(6, () -> rise(SleepManager.FULL_SLEEP + 10L));
        after(3, () -> {
            chest = p.getInventory().getStack(0);
            check("three full sleeps with a thing open its first socket", Forge.sockets(chest) == 1 && Forge.count(chest, "sleeps") == Forge.SLEEPS && sleeps == 4);

            // ---- the deeds of the second socket
            ItemStack worn = with(Items.IRON_LEGGINGS, 1);
            p.equipStack(EquipmentSlot.LEGS, worn);
            ForgeEffects.sleepEnded(p, d(), SleepManager.Wake.WOKEN, false, 0L, true);
            boolean notWoken = Forge.sockets(worn) == 1;
            ForgeEffects.sleepEnded(p, d(), SleepManager.Wake.SELF, false, 0L, true);
            check("armour slept in through a long night, with the sleeper waking of themselves, opens its second socket", notWoken && Forge.sockets(worn) == 2);
            ItemStack killer = with(Items.IRON_SWORD, 1);
            DevSelfTest.hold(killer);
            ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.invoker().afterKilledOtherEntity(ow, p, EntityType.ZOMBIE.create(ow));
            boolean others = Forge.count(killer, "kills") == 0;
            SleeplessEntity sleepless = ModEntities.SLEEPLESS.create(ow);
            for (int i = 0; i < Forge.KILLS - 1; i++) {
                ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.invoker().afterKilledOtherEntity(ow, p, sleepless);
            }
            boolean nine = Forge.sockets(killer) == 1 && Forge.count(killer, "kills") == Forge.KILLS - 1;
            ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.invoker().afterKilledOtherEntity(ow, p, sleepless);
            check("a weapon that has killed ten of the Sleepless opens its second socket", others && nine && Forge.sockets(killer) == 2);
            ItemStack digger = with(Items.IRON_PICKAXE, 1);
            DevSelfTest.hold(digger);
            PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(ow, p, at.north(3), Blocks.STONE.getDefaultState(), null);
            boolean elsewhere = Forge.count(digger, "mined") == 0;
            for (int i = 0; i < Forge.MINED; i++) {
                PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(plane, p, new BlockPos(0, 90, 0), ModBlocks.DREAMSTONE.getDefaultState(), null);
            }
            check("a tool that has dug sixty-four blocks on the plane opens its second socket", elsewhere && Forge.sockets(digger) == 2);
            ItemStack rod = with(Items.FISHING_ROD, 1);
            for (int i = 0; i < Forge.CAUGHT; i++) {
                ForgeEffects.fished(p, rod, p.getPos());
            }
            check("a rod that has landed sixteen catches opens its second socket", Forge.sockets(rod) == 2);
            // ---- the third
            ItemStack onBody = with(Items.IRON_BOOTS, 2), inPocket = with(Items.IRON_SHOVEL, 2), early = with(Items.IRON_HELMET, 1);
            p.equipStack(EquipmentSlot.FEET, onBody);
            p.equipStack(EquipmentSlot.HEAD, early);
            p.getInventory().insertStack(inPocket);
            ForgeEffects.bossBeaten(p);
            check("a great nightmare beaten opens the third socket of what was worn or held, and of nothing else", Forge.sockets(onBody) == 3 && Forge.sockets(early) == 1
                && countItem(Items.IRON_SHOVEL) == 1 && p.getInventory().containsAny(s -> s.isOf(Items.IRON_SHOVEL) && Forge.sockets(s) == 2));
            strip();
            p.equipStack(EquipmentSlot.FEET, ItemStack.EMPTY);
            p.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
            p.equipStack(EquipmentSlot.LEGS, ItemStack.EMPTY);

            // ---- what the properties do: blows
            ForgeEffects.reset();
            p.equipStack(EquipmentSlot.FEET, with(Items.IRON_BOOTS, 1, "cloud_sole"));
            float soft = ForgeEffects.hurt(p, ow.getDamageSources().fall(), 9.0F);
            p.equipStack(EquipmentSlot.FEET, ItemStack.EMPTY);
            check("a cloud sole takes a third off a fall", Math.abs(soft - 6.0F) < 0.01F && ForgeEffects.hurt(p, ow.getDamageSources().fall(), 9.0F) == 9.0F);
            zombie = EntityType.ZOMBIE.create(ow);
            zombie.refreshPositionAndAngles(at.getX() + 3.5, Y, at.getZ() + 2.5, 0.0F, 0.0F);
            zombie.setAiDisabled(true);
            ow.spawnEntity(zombie);
            cow = EntityType.COW.create(ow);
            cow.refreshPositionAndAngles(at.getX() + 5.5, Y, at.getZ() + 2.5, 0.0F, 0.0F);
            cow.setAiDisabled(true);
            ow.spawnEntity(cow);
            shot = EntityType.COW.create(ow);
            shot.refreshPositionAndAngles(at.getX() + 7.5, Y, at.getZ() + 2.5, 0.0F, 0.0F);
            shot.setAiDisabled(true);
            ow.spawnEntity(shot);
            DevSelfTest.hold(with(Items.IRON_SWORD, 1, "hunter@minecraft:zombie"));
            check("a weapon that remembers a kind hurts that kind a quarter more", Math.abs(ForgeEffects.hurt(zombie, ow.getDamageSources().playerAttack(p), 8.0F) - 10.0F) < 0.01F
                && ForgeEffects.hurt(cow, ow.getDamageSources().playerAttack(p), 8.0F) == 8.0F);
            DevSelfTest.hold(with(Items.IRON_SWORD, 1, "lulling"));
            for (int i = 0; i < 4; i++) {
                ForgeEffects.hurt(cow, ow.getDamageSources().playerAttack(p), 1.0F);
            }
            boolean four = !cow.hasStatusEffect(ModEffects.DROWSINESS);
            ForgeEffects.hurt(cow, ow.getDamageSources().playerAttack(p), 1.0F);
            check("every fifth blow of a lulling weapon makes a creature drowsy", four && cow.hasStatusEffect(ModEffects.DROWSINESS));
            Rules.set(Rules.Mode.PEACEFUL);
            for (int i = 0; i < 5; i++) {
                ForgeEffects.hurt(q, ow.getDamageSources().playerAttack(p), 1.0F);
            }
            boolean spared = !q.hasStatusEffect(ModEffects.DROWSINESS);
            Rules.set(Rules.Mode.WAR);
            for (int i = 0; i < 5; i++) {
                ForgeEffects.hurt(q, ow.getDamageSources().playerAttack(p), 1.0F);
            }
            check("against a player it works as far as the way of the server lets it", spared && q.hasStatusEffect(ModEffects.DROWSINESS));
            q.clearStatusEffects();
            DevSelfTest.hold(with(Items.IRON_SWORD, 2, "fear"));
            ForgeEffects.hurt(zombie, ow.getDamageSources().playerAttack(p), 1.0F);
            boolean fled = ForgeEffects.fleeing(zombie);
            ForgeEffects.hurt(cow, ow.getDamageSources().playerAttack(p), 1.0F);
            check("a blow of fear sends a creature fleeing, once in thirty seconds", fled && !ForgeEffects.fleeing(cow));
            p.equipStack(EquipmentSlot.CHEST, with(Items.IRON_CHESTPLATE, 1, "sand_hide"));
            zombie.setPosition(p.getX() + 1.0, p.getY(), p.getZ());
            ForgeEffects.hurt(p, ow.getDamageSources().mobAttack(zombie), 2.0F);
            boolean drowsy = zombie.hasStatusEffect(ModEffects.DROWSINESS);
            zombie.removeStatusEffect(ModEffects.DROWSINESS);
            ForgeEffects.hurt(p, ow.getDamageSources().mobAttack(zombie), 2.0F);
            check("who strikes a hide of sand close by grows drowsy, once in twenty seconds", drowsy && !zombie.hasStatusEffect(ModEffects.DROWSINESS));
            p.equipStack(EquipmentSlot.CHEST, ItemStack.EMPTY);
            DevSelfTest.hold(with(Items.BOW, 1, "sleepy_string"));
            ArrowEntity arrow = new ArrowEntity(ow, p);
            for (int i = 0; i < 5; i++) {
                ForgeEffects.hurt(shot, ow.getDamageSources().arrow(arrow, p), 1.0F);
            }
            DevSelfTest.night();
        });
        after(4, () -> {
            check("every fifth arrow from a sleepy string puts to sleep", Slumber.sleeps(shot));
            // ---- by night
            boolean night = ForgeEffects.night(ow);
            p.equipStack(EquipmentSlot.FEET, with(Items.IRON_BOOTS, 1, "soft_step"));
            boolean quiet = MidnightItems.quiet(p);
            p.equipStack(EquipmentSlot.FEET, ItemStack.EMPTY);
            check("by night a soft step wakes no one", night && quiet && !MidnightItems.quiet(p));
            ItemStack reaper = with(Items.IRON_SWORD, 1, "dream_harvest");
            DevSelfTest.hold(reaper);
            for (int i = 0; i < 300; i++) {
                ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.invoker().afterKilledOtherEntity(ow, p, zombie);
            }
            List<ItemEntity> pollen = ow.getEntitiesByClass(ItemEntity.class, new Box(zombie.getBlockPos()).expand(4.0), e -> e.getStack().isOf(ModItems.DREAM_POLLEN));
            Dreamrift.LOG.info("SELFTEST note: pollen from 300 kills by night " + pollen.size());
            check("a harvest of dreams: by night some of the killed drop dream pollen", pollen.size() > 20 && pollen.size() < 75);
            pollen.forEach(ItemEntity::discard);
            ItemStack lode = with(Items.IRON_PICKAXE, 2, "moon_lode");
            DevSelfTest.hold(lode);
            BlockPos ore = at.north(4);
            for (int i = 0; i < 9; i++) {
                PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(ow, p, ore, Blocks.IRON_ORE.getDefaultState(), null);
            }
            boolean nine = ow.getEntitiesByClass(ItemEntity.class, new Box(ore).expand(3.0), e -> e.getStack().isOf(Items.RAW_IRON)).isEmpty();
            PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(ow, p, ore, Blocks.IRON_ORE.getDefaultState(), null);
            List<ItemEntity> twice = ow.getEntitiesByClass(ItemEntity.class, new Box(ore).expand(3.0), e -> e.getStack().isOf(Items.RAW_IRON));
            check("a moon lode: by night every tenth ore gives twice", nine && !twice.isEmpty());
            twice.forEach(ItemEntity::discard);
            ItemStack moonRod = with(Items.FISHING_ROD, 1, "moon_catch");
            for (int i = 0; i < 300; i++) {
                ForgeEffects.fished(p, moonRod, p.getPos().add(3.0, 0.0, 0.0));
            }
            List<ItemEntity> scraps = ow.getEntitiesByClass(ItemEntity.class, new Box(p.getBlockPos()).expand(8.0), e -> e.getStack().isOf(ModItems.DREAM_FRAGMENT));
            Dreamrift.LOG.info("SELFTEST note: scraps of fish dreams from 300 catches by night " + scraps.size());
            check("a moon catch: by night a rod now and then lands a scrap of a fish's dream", scraps.size() > 15 && scraps.size() < 65
                && scraps.stream().allMatch(e -> List.of("minecraft:cod", "minecraft:salmon", "minecraft:tropical_fish", "minecraft:pufferfish").contains(com.windykindy49.dreamrift.item.DreamFragmentItem.mob(e.getStack()))));
            scraps.forEach(ItemEntity::discard);
            // a quiet hand
            sleeper = EntityType.COW.create(ow);
            sleeper.refreshPositionAndAngles(at.getX() + 0.5, Y, at.getZ() - 5.5, 0.0F, 0.0F);
            sleeper.setAiDisabled(true);
            ow.spawnEntity(sleeper);
            Slumber.sleep(sleeper, 100000);
            sleeper.addCommandTag(Slumber.NATURAL);
            DevSelfTest.hold(with(Items.IRON_PICKAXE, 1, "quiet_hand"));
            PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(ow, p, sleeper.getBlockPos().east(2), Blocks.STONE.getDefaultState(), null);
            boolean slept = Slumber.sleeps(sleeper) && ForgeEffects.quietHand(p);
            DevSelfTest.hold(new ItemStack(Items.IRON_PICKAXE));
            PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(ow, p, sleeper.getBlockPos().east(2), Blocks.STONE.getDefaultState(), null);
            check("digging close to a sleeper wakes it, unless the hand is a quiet one", slept && !Slumber.sleeps(sleeper) && !ForgeEffects.quietHand(p));
            // what goes on all the time: put on now, looked at in a moment
            Slumber.sleep(sleeper, 100000);
            p.equipStack(EquipmentSlot.HEAD, with(Items.IRON_HELMET, 3, "moon_gaze", "third_eye"));
            p.equipStack(EquipmentSlot.CHEST, with(Items.IRON_CHESTPLATE, 3, "golem_weight", "calm"));
            p.equipStack(EquipmentSlot.LEGS, with(Items.IRON_LEGGINGS, 1, "fox_run"));
            p.addStatusEffect(new StatusEffectInstance(ModEffects.DROWSINESS, 400, 0));
            phantom = EntityType.PHANTOM.create(ow);
            phantom.refreshPositionAndAngles(p.getX(), p.getY() + 12.0, p.getZ(), 0.0F, 0.0F);
            phantom.setAiDisabled(true);
            ow.spawnEntity(phantom);
            phantom.setTarget(p);
            DevSelfTest.hold(ItemStack.EMPTY);
        });
        after(25, () -> {
            check("a moon gaze: by night under the open sky one sees as by day", p.hasStatusEffect(StatusEffects.NIGHT_VISION));
            // drowsiness slows too, so the run of a fox is looked for by name, not by the speed that comes of everything together
            check("the weight of a golem halves how far one is thrown, and the run of a fox quickens the night", Math.abs(p.getAttributeValue(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE) - 0.5) < 0.01
                && p.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).getModifiers().stream().anyMatch(m -> m.getName().equals("Run of a fox") && Math.abs(m.getValue() - 0.1) < 1.0e-6));
            StatusEffectInstance left = p.getStatusEffect(ModEffects.DROWSINESS);
            check("calm halves a spell of drowsiness", left != null && left.getDuration() <= 200);
            List<Integer> ids = new ArrayList<>(), colours = new ArrayList<>();
            ForgeEffects.outlines(p, ids, colours, 1, 2);
            check("a third eye shows sleepers by night", ForgeEffects.sees(p) && ids.contains(sleeper.getId()) && !ids.contains(zombie.getId()));
            boolean hunted = phantom.getTarget() == p;
            p.equipStack(EquipmentSlot.HEAD, with(Items.IRON_HELMET, 1, "cat_ward"));
            p.equipStack(EquipmentSlot.CHEST, ItemStack.EMPTY);
            p.equipStack(EquipmentSlot.LEGS, ItemStack.EMPTY);
            p.clearStatusEffects();
            check("(a phantom has its eye on the dreamer)", hunted);
        });
        after(25, () -> {
            check("phantoms do not come at one who wears a cat's ward", phantom.getTarget() == null);
            check("what was taken off works no longer", p.getAttributeValue(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE) < 0.01
                && Math.abs(p.getAttributeValue(EntityAttributes.GENERIC_MOVEMENT_SPEED) - p.getAttributeBaseValue(EntityAttributes.GENERIC_MOVEMENT_SPEED)) < 1.0e-6);
            phantom.discard();
            cow.discard();
            shot.discard();
            zombie.discard();
            sleeper.discard();
            // ---- the step on air
            p.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
            p.equipStack(EquipmentSlot.FEET, with(Items.IRON_BOOTS, 2, "air_step"));
            p.setOnGround(true);
            boolean grounded = !ForgeEffects.airStep(p);
            p.setOnGround(false);
            p.setVelocity(0.1, -0.4, 0.0);
            boolean stepped = ForgeEffects.airStep(p) && Math.abs(p.getVelocity().y - 0.62) < 0.01 && Math.abs(p.getVelocity().x - 0.1) < 0.01;
            check("a step on air: a second jump from the air, and then a rest", grounded && stepped && !ForgeEffects.airStep(p));
            p.setVelocity(Vec3d.ZERO);
            p.setOnGround(true);
            p.equipStack(EquipmentSlot.FEET, ItemStack.EMPTY);

            // ---- sleep instead of death
            DevSelfTest.day();
            chest = with(Items.IRON_CHESTPLATE, 2, "sleep_not_death");
            p.equipStack(EquipmentSlot.CHEST, chest);
            p.setHealth(6.0F);
            p.damage(ow.getDamageSources().genericKill(), 1000.0F);
        });
        after(6, () -> {
            check("a killing blow does not kill: the dreamer sleeps, and the body has one heart in it", p.isAlive() && SleepManager.isAsleep(p) && Math.abs(d().realHealth - 2.0F) < 0.01F
                && Forge.count(p.getServer() == null ? chest : chest, "spent") == 1);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            p.removeStatusEffect(ModEffects.WEARINESS);
        });
        after(3, () -> {
            chest = p.getEquippedStack(EquipmentSlot.CHEST);
            boolean spent = Forge.count(chest, "spent") == 1;
            ForgeEffects.sleepEnded(p, d(), SleepManager.Wake.SELF, true, SleepManager.FULL_SLEEP, false);
            check("it is spent until a full sleep brings it back", spent && Forge.count(chest, "spent") == 0);
            p.setHealth(20.0F);
            p.equipStack(EquipmentSlot.CHEST, ItemStack.EMPTY);
            strip();

            // ---- loyalty, and what goes into the dream with the sleeper
            loyal = with(Items.IRON_PICKAXE, 2, "loyalty");
            loyal.setCustomName(net.minecraft.text.Text.literal("Верная"));
            p.getInventory().insertStack(loyal);
            p.getInventory().insertStack(new ItemStack(Items.IRON_SHOVEL));
            int kept = ForgeEffects.keepLoyal(p);
            check("a loyal thing does not fall with the rest when its owner dies: it goes to wait", kept == 1 && countItem(Items.IRON_PICKAXE) == 0 && countItem(Items.IRON_SHOVEL) == 1
                && ForgeEffects.waiting(d()).size() == 1 && ForgeEffects.found(ForgeEffects.waiting(d()).get(0)));
            strip();
            p.equipStack(EquipmentSlot.HEAD, with(Items.IRON_HELMET, 3, "moon_gaze", "light_sleep"));
            legs = with(Items.IRON_LEGGINGS, 3, "body_anchor", "waking_dash");
            p.equipStack(EquipmentSlot.LEGS, legs);
            lieDown();
        });
        after(8, () -> {
            ServerWorld dreams = DreamWorld.world(p.getServer());
            BlockPos o = DreamWorld.origin(d().plot);
            check("what the armour on the body can do goes into the dream with the sleeper", SleepManager.isAsleep(p) && p.getEquippedStack(EquipmentSlot.HEAD).isEmpty() && Forge.has(p, "moon_gaze")
                && Forge.has(p, "body_anchor") && !Forge.has(p, "calm") && ForgeEffects.asleepHas(p.getServer(), p.getUuid(), "waking_dash"));
            List<ItemEntity> waits = dreams.getEntitiesByClass(ItemEntity.class, new Box(o).expand(12.0), e -> ForgeEffects.found(e.getStack()));
            check("the loyal thing waits in its owner's own dream, for its owner alone", waits.size() == 1 && waits.get(0).getStack().isOf(Items.IRON_PICKAXE)
                && waits.get(0).writeNbt(new NbtCompound()).containsUuid("Owner") && p.getUuid().equals(waits.get(0).writeNbt(new NbtCompound()).getUuid("Owner")));
            Dreamrift.LOG.info("SELFTEST note: loyal things waiting in the dream " + waits.size());
            if (!waits.isEmpty()) {
                p.getInventory().insertStack(waits.get(0).getStack().copy());
                waits.get(0).discard();
            }
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            check("an anchor of the body: sleepwalking does not lead it away", body != null && !body.walk(200, null) && !body.isWalking());
            // a stranger comes up to the body of a light sleeper
            q.teleport(ow, at.getX() + 5.5, Y, at.getZ() + 0.5, 0.0F, 0.0F);
        });
        after(25, () -> {
            check("a light sleeper is woken by a stranger who comes close", !SleepManager.isAsleep(p) && p.getWorld() == ow);
            check("found in the dream, the loyal thing is carried out of it and waits no longer", countItem(Items.IRON_PICKAXE) == 1 && ForgeEffects.waiting(d()).isEmpty()
                && p.getInventory().containsAny(s -> s.isOf(Items.IRON_PICKAXE) && Forge.has(s, "loyalty") && !ForgeEffects.found(s) && s.hasCustomName()));
            check("awake again, the dreamer's side is told nothing of the body's armour any more", !d().memory.contains("forged") && Forge.has(p, "moon_gaze"));
            q.teleport(ow, at.getX() + 60.5, Y, at.getZ() + 0.5, 0.0F, 0.0F);
            p.equipStack(EquipmentSlot.HEAD, ItemStack.EMPTY);
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.clearStatusEffects();
            lieDown();
        });
        after(8, () -> {
            SleepingBodyEntity body = SleepManager.body(p.getUuid());
            if (body != null) {
                SleepManager.onBodyHit(body, ow.getDamageSources().generic(), 1.0F);
            }
        });
        after(2, () -> {
            check("a dash out of sleep: woken by a blow, nothing holds the dreamer and for three seconds nothing hurts", !SleepManager.isAsleep(p) && !p.hasStatusEffect(StatusEffects.SLOWNESS)
                && ForgeEffects.hurt(p, ow.getDamageSources().generic(), 5.0F) == 0.0F);
        });
        after(ForgeEffects.DASH + 5, () -> {
            check("and after that it hurts again", ForgeEffects.hurt(p, ow.getDamageSources().generic(), 5.0F) == 5.0F);
            // tidying up
            q.networkHandler.onDisconnected(net.minecraft.text.Text.literal("done"));
            forge.clear();
            ow.setBlockState(at, Blocks.AIR.getDefaultState());
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                p.equipStack(slot, ItemStack.EMPTY);
            }
            p.getInventory().clear();
            p.getInventory().readNbt(put[0]);
            p.clearStatusEffects();
            p.setHealth(20.0F);
            d().memory = new NbtCompound();
            d().badDream = false;
            d().known.remove("entry.forge");
            ForgeEffects.reset();
            Rules.set(Rules.Mode.WAR);
            p.teleport(ow, DevSelfTest.home.getX() + 0.5, Y, DevSelfTest.home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }
}
