package com.windykindy49.dreamrift.deep.wakeful;

import com.windykindy49.dreamrift.deep.item.DeepItems;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.registry.Registries;

/**
 * A thing that has been woken with pearls. On the thing itself stands only who woke it and what it remembers; what it has lived through is written down with the one who woke it ({@link Things}), so that
 * a sword does not have to be told anew to everybody's game with every blow. A thing that is not in its owner's list any more is a thing like any other.
 */
public final class Wake {
    public static final String TAG = "DreamriftWake";
    /** How many woken things one may have, and how many pearls it takes to wake one. */
    public static int MOST = 3, PEARLS = 3;
    /** How much a thing has to live through before it can remember a first, a second and a third thing. */
    public static int FIRST = 100, SECOND = 300, THIRD = 700;

    /** What sort of thing it is: what it can live through goes by that. */
    public enum Kind {
        SWORD, AXE, PICKAXE, SHOVEL, HOE, BOW, CROSSBOW, TRIDENT, SHIELD, HELMET, CHEST, LEGS, BOOTS, ELYTRA, ROD, DEVICE;

        /** The sort of a thing, or null if it is of none that can be woken. */
        public static Kind of(ItemStack stack) {
            Item i = stack.getItem();
            if (stack.isEmpty() || stack.getMaxCount() != 1) {
                return null;
            }
            if (Registries.ITEM.getId(i).getNamespace().equals(com.windykindy49.dreamrift.Dreamrift.ID) && !(i instanceof SwordItem) && !(i instanceof ArmorItem) && !(i instanceof AxeItem) && !(i instanceof PickaxeItem)
                && !(i instanceof ShovelItem) && !(i instanceof HoeItem) && !(i instanceof ShieldItem) && !(i instanceof ElytraItem) && !(i instanceof BowItem) && !(i instanceof CrossbowItem)) {
                return stack.isDamageable() ? i instanceof FishingRodItem ? ROD : DEVICE : null;
            }
            if (i instanceof SwordItem) {
                return SWORD;
            }
            if (i instanceof AxeItem) {
                return AXE;
            }
            if (i instanceof PickaxeItem) {
                return PICKAXE;
            }
            if (i instanceof ShovelItem) {
                return SHOVEL;
            }
            if (i instanceof HoeItem) {
                return HOE;
            }
            if (i instanceof BowItem) {
                return BOW;
            }
            if (i instanceof CrossbowItem) {
                return CROSSBOW;
            }
            if (i instanceof TridentItem) {
                return TRIDENT;
            }
            if (i instanceof ShieldItem) {
                return SHIELD;
            }
            if (i instanceof ElytraItem) {
                return ELYTRA;
            }
            if (i instanceof FishingRodItem) {
                return ROD;
            }
            if (i instanceof ArmorItem a) {
                return switch (a.getType()) {
                    case HELMET -> HELMET;
                    case CHESTPLATE -> CHEST;
                    case LEGGINGS -> LEGS;
                    case BOOTS -> BOOTS;
                };
            }
            return null;
        }

        public boolean worn() {
            return this == HELMET || this == CHEST || this == LEGS || this == BOOTS || this == ELYTRA;
        }

        public boolean strikes() {
            return this == SWORD || this == AXE || this == TRIDENT;
        }

        public boolean shoots() {
            return this == BOW || this == CROSSBOW;
        }
    }

    private Wake() {
    }

    // ---- what is written on it
    private static NbtCompound tag(ItemStack stack) {
        NbtCompound all = stack.getNbt();
        return all != null && all.contains(TAG, NbtElement.COMPOUND_TYPE) ? all.getCompound(TAG) : null;
    }

    public static boolean awake(ItemStack stack) {
        return tag(stack) != null;
    }

    public static UUID id(ItemStack stack) {
        NbtCompound t = tag(stack);
        return t != null && t.containsUuid("Id") ? t.getUuid("Id") : null;
    }

    public static UUID owner(ItemStack stack) {
        NbtCompound t = tag(stack);
        return t != null && t.containsUuid("Owner") ? t.getUuid("Owner") : null;
    }

    public static String ownerName(ItemStack stack) {
        NbtCompound t = tag(stack);
        return t == null ? "" : t.getString("OwnerName");
    }

    public static boolean owns(Entity who, ItemStack stack) {
        return who != null && who.getUuid().equals(owner(stack));
    }

    /** What it remembers, in the order it was chosen. */
    public static List<String> memories(ItemStack stack) {
        NbtCompound t = tag(stack);
        List<String> all = new ArrayList<>();
        if (t != null) {
            for (NbtElement e : t.getList("Memories", NbtElement.STRING_TYPE)) {
                all.add(e.asString());
            }
        }
        return all;
    }

    /** Whether it does for this one what it remembers: with a second memory it knows its owner, and is to anybody else a thing like any other. */
    public static boolean serves(Entity who, ItemStack stack) {
        NbtCompound t = tag(stack);
        return t != null && (t.getList("Memories", NbtElement.STRING_TYPE).size() < 2 || owns(who, stack));
    }

    /** Whether it remembers this, and lets this one have the good of it. */
    public static boolean has(Entity who, ItemStack stack, String memory) {
        NbtCompound t = stack.isEmpty() ? null : tag(stack);
        if (t == null) {
            return false;
        }
        NbtList all = t.getList("Memories", NbtElement.STRING_TYPE);
        if (all.isEmpty() || all.size() >= 2 && !owns(who, stack)) {
            return false;
        }
        for (int i = 0; i < all.size(); i++) {
            if (all.getString(i).equals(memory)) {
                return true;
            }
        }
        return false;
    }

    /** It goes with its owner into sleep and out of it. */
    public static boolean goes(PlayerEntity player, ItemStack stack) {
        return awake(stack) && owns(player, stack);
    }

    /** Its true name, told by the memory it goes by; null as long as it has none. */
    public static String name(ItemStack stack) {
        NbtCompound t = tag(stack);
        return t != null && t.contains("Name", NbtElement.STRING_TYPE) ? t.getString("Name") : null;
    }

    static void name(ItemStack stack, String name) {
        NbtCompound t = tag(stack);
        if (t != null) {
            t.putString("Name", name);
        }
    }

    static void unname(ItemStack stack) {
        NbtCompound t = tag(stack);
        if (t != null) {
            t.remove("Name");
        }
    }

    /** On which day of the world it has last kept its owner from dying; -1 if it never has. */
    static long saved(ItemStack stack) {
        NbtCompound t = tag(stack);
        return t != null && t.contains("Saved") ? t.getLong("Saved") : -1L;
    }

    static void saved(ItemStack stack, long day) {
        NbtCompound t = tag(stack);
        if (t != null) {
            t.putLong("Saved", day);
        }
    }

    // ---- writing on it
    static void write(ItemStack stack, UUID id, PlayerEntity owner, List<String> memories) {
        NbtCompound t = new NbtCompound();
        t.putUuid("Id", id);
        t.putUuid("Owner", owner.getUuid());
        t.putString("OwnerName", owner.getGameProfile().getName());
        NbtList all = new NbtList();
        memories.forEach(m -> all.add(NbtString.of(m)));
        t.put("Memories", all);
        stack.setSubNbt(TAG, t);
    }

    /** How such a thing looks once it is awake, for those who show how things are made: nobody's, and with nothing to remember yet. */
    public static ItemStack shown(ItemStack stack) {
        ItemStack awake = stack.copy();
        awake.getOrCreateSubNbt(TAG).put("Memories", new NbtList());
        return awake;
    }

    static void memories(ItemStack stack, List<String> memories) {
        NbtCompound t = tag(stack);
        if (t != null) {
            NbtList all = new NbtList();
            memories.forEach(m -> all.add(NbtString.of(m)));
            t.put("Memories", all);
        }
    }

    static void soaks(ItemStack stack, int night) {
        NbtCompound t = tag(stack);
        if (t != null) {
            t.putInt("Soaks", night);
        }
    }

    /** In which night of its owner's it was left in the water of a deep layer; -1 if it was not. */
    static int soaks(ItemStack stack) {
        NbtCompound t = tag(stack);
        return t != null && t.contains("Soaks") ? t.getInt("Soaks") : -1;
    }

    static void dries(ItemStack stack) {
        NbtCompound t = tag(stack);
        if (t != null) {
            t.remove("Soaks");
        }
    }

    /** It falls asleep again, and is what it was. */
    public static void sleep(ItemStack stack) {
        stack.removeSubNbt(TAG);
    }

    /** Whether this is one of what can be woken at all. What never leaves dreams is not: the table is the same one at home, and would carry it out. */
    public static boolean can(ItemStack stack) {
        return Kind.of(stack) != null && !(stack.getItem() instanceof DeepItems.Camera) && !com.windykindy49.dreamrift.core.Onirite.refused(stack);
    }
}
