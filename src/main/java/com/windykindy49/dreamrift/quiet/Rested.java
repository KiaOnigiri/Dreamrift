package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.registry.ModItems;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentLevelEntry;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.random.Random;
import net.minecraft.village.TradeOffer;
import net.minecraft.village.VillagerProfession;

/** What somebody who is rested finds at the bottom of a chest and is ready to part with: by each trade something else, and nothing they would sell at any other time. */
final class Rested {
    private Rested() {
    }

    static TradeOffer offer(VillagerEntity v, Random random) {
        VillagerProfession is = v.getVillagerData().getProfession();
        ItemStack what;
        int price, times = 2;
        if (is == VillagerProfession.FARMER) {
            what = new ItemStack(Items.GOLDEN_APPLE, 2);
            price = 12;
        } else if (is == VillagerProfession.LIBRARIAN) {
            Enchantment[] rare = {Enchantments.MENDING, Enchantments.FROST_WALKER, Enchantments.SOUL_SPEED, Enchantments.SWIFT_SNEAK};
            Enchantment e = rare[random.nextInt(rare.length)];
            what = EnchantedBookItem.forEnchantment(new EnchantmentLevelEntry(e, e.getMaxLevel()));
            price = 26;
            times = 1;
        } else if (is == VillagerProfession.CLERIC) {
            what = new ItemStack(ModItems.NIGHT_VIAL);
            price = 9;
        } else if (is == VillagerProfession.ARMORER) {
            what = new ItemStack(Items.NETHERITE_SCRAP);
            price = 30;
            times = 1;
        } else if (is == VillagerProfession.TOOLSMITH || is == VillagerProfession.WEAPONSMITH) {
            what = new ItemStack(Items.DIAMOND, 3);
            price = 18;
        } else if (is == VillagerProfession.CARTOGRAPHER) {
            what = new ItemStack(Items.ECHO_SHARD);
            price = 14;
        } else if (is == VillagerProfession.FISHERMAN) {
            what = new ItemStack(Items.NAUTILUS_SHELL, 2);
            price = 12;
        } else if (is == VillagerProfession.FLETCHER) {
            what = new ItemStack(Items.SPECTRAL_ARROW, 24);
            price = 8;
        } else if (is == VillagerProfession.SHEPHERD) {
            what = new ItemStack(ModItems.DREAM_THREAD, 4);
            price = 8;
        } else if (is == VillagerProfession.LEATHERWORKER) {
            what = new ItemStack(Items.SADDLE);
            price = 6;
        } else if (is == VillagerProfession.MASON) {
            what = new ItemStack(Items.CALCITE, 32);
            price = 6;
        } else if (is == VillagerProfession.BUTCHER) {
            what = new ItemStack(Items.GOLDEN_CARROT, 24);
            price = 10;
        } else if (is == VillagerProfession.NONE || is == VillagerProfession.NITWIT) {
            return null;
        } else {
            // (whatever else a pack has them be)
            what = new ItemStack(ModItems.NIGHT_VIAL);
            price = 10;
        }
        return new TradeOffer(new ItemStack(Items.EMERALD, price), what, times, 12, 0.05F);
    }

    static String name(TradeOffer o) {
        return Registries.ITEM.getId(o.getSellItem().getItem()).toString().replace(':', '-').replace('/', '-');
    }

    /** Whether it is one of these, and not something of the same name they sell anyway. */
    static boolean rare(TradeOffer o) {
        return o.getOriginalFirstBuyItem().isOf(Items.EMERALD) && o.getMaxUses() <= 2 && o.getMerchantExperience() == 12;
    }
}
