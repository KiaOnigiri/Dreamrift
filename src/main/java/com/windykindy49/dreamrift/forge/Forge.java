package com.windykindy49.dreamrift.forge;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.item.DreamEssenceItem;
import com.windykindy49.dreamrift.item.DreamVialItem;
import com.windykindy49.dreamrift.registry.ModItems;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Equipment;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PickaxeItem;
import net.minecraft.item.RangedWeaponItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.ShovelItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.TridentItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

/**
 * The oniric forge, as far as a thing itself is concerned: the sockets a thing has and how they are opened, the properties set in
 * them, and which crystal with which catalyst gives which property to what. The pairings are data: a file in
 * {@code data/<namespace>/dreamrift_forge} each. What a property does is in {@link ForgeEffects}.
 */
public final class Forge {
    public static final String TAG = "DreamForge";
    /** No thing has more sockets than this. */
    public static int MOST = 3;
    /** What it takes to open a socket by doing rather than by a notch. */
    public static int SLEEPS = 3, KILLS = 10, MINED = 64, BLOCKED = 20, CAUGHT = 16;
    public static final TagKey<Item> FORBIDDEN = TagKey.of(RegistryKeys.ITEM, Dreamrift.id("forge_forbidden"));

    /** What kind of thing a pairing is for. */
    public enum Target {
        HELMET, CHESTPLATE, LEGGINGS, BOOTS, MELEE, RANGED, SHIELD, DIGGER, PICKAXE, ROD, WEAPON, WEAPON_OR_TOOL, ANY;

        public static Target of(String name) {
            for (Target t : values()) {
                if (t.name().equalsIgnoreCase(name)) {
                    return t;
                }
            }
            throw new IllegalArgumentException("no such kind of thing: " + name);
        }
    }

    /** What a thing has to do to open its second socket without a notch. */
    public enum Deed {
        LONG_NIGHT("long"), KILLS("kills"), MINED("mined"), BLOCKED("blocked"), CAUGHT("caught");

        public final String key;

        Deed(String key) {
            this.key = key;
        }

        /** How many times it has to be done (a number a server may set, so asked each time). */
        public int need() {
            return switch (this) {
                case LONG_NIGHT -> 1;
                case KILLS -> Forge.KILLS;
                case MINED -> Forge.MINED;
                case BLOCKED -> Forge.BLOCKED;
                case CAUGHT -> Forge.CAUGHT;
            };
        }
    }

    /**
     * One pairing: the property it gives, whether it is a big one, the kind of thing it goes on, the catalysts laid beside the crystal.
     * {@code essence} asks for the essence of a dream as one of the catalysts: of one of the listed creatures, of any hostile one
     * ("#hostile"), or of any at all ("*"). {@code vial} asks for a vial with at least that many dreams, which are spent.
     */
    public record Combo(Identifier id, String property, boolean big, Target target, List<Ingredient> catalysts, List<String> essence, int vial) {
        public int size() {
            return this.catalysts.size() + (this.essence.isEmpty() ? 0 : 1) + (this.vial > 0 ? 1 : 0);
        }
    }

    /** One property set in a thing. {@code mob} is whose dream it came from, where that matters. */
    public record Prop(String id, boolean big, String mob) {
    }

    /** (taken whole each time it changes: on the game of one who has joined a server it is read while it comes) */
    private static volatile List<Combo> COMBOS = List.of();

    private Forge() {
    }

    public static void init() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return Dreamrift.id("forge");
            }

            @Override
            public void reload(ResourceManager manager) {
                List<Combo> read = new ArrayList<>();
                for (Map.Entry<Identifier, Resource> e : manager.findResources("dreamrift_forge", p -> p.getPath().endsWith(".json")).entrySet()) {
                    try (Reader reader = e.getValue().getReader()) {
                        JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                        if (!JsonHelper.getBoolean(json, "enabled", true)) {
                            continue;
                        }
                        List<Ingredient> catalysts = new ArrayList<>();
                        for (JsonElement c : JsonHelper.getArray(json, "catalysts", new com.google.gson.JsonArray())) {
                            catalysts.add(Ingredient.fromJson(c));
                        }
                        List<String> essence = new ArrayList<>();
                        if (json.has("essence")) {
                            if (json.get("essence").isJsonArray()) {
                                json.getAsJsonArray("essence").forEach(x -> essence.add(x.getAsString()));
                            } else {
                                essence.add(json.get("essence").getAsString());
                            }
                        }
                        Combo combo = new Combo(e.getKey(), JsonHelper.getString(json, "property"), JsonHelper.getString(json, "size", "small").equals("big"), Target.of(JsonHelper.getString(json, "target")),
                            catalysts, essence, JsonHelper.getInt(json, "vial", 0));
                        if (combo.size() < 1 || combo.size() > 2) {
                            throw new IllegalArgumentException("a pairing has one catalyst or two");
                        }
                        read.add(combo);
                    } catch (Exception ex) {
                        Dreamrift.LOG.error("Bad forge pairing {}: {}", e.getKey(), ex.toString());
                    }
                }
                // the more particular pairings are tried first, so that a general one does not take what a particular one was written for
                read.sort(Comparator.comparing((Combo c) -> c.essence.contains("*") || c.essence.contains("#hostile")).thenComparing(c -> c.target == Target.ANY || c.target == Target.WEAPON_OR_TOOL)
                    .thenComparing(c -> c.id.toString()));
                COMBOS = List.copyOf(read);
                Dreamrift.LOG.info("Dreamrift: {} pairings of the forge described", COMBOS.size());
            }
        });
    }

    public static List<Combo> combos() {
        return COMBOS;
    }

    /** On the game of one who has joined a server: the pairings as that server has them, for whatever shows recipes there. */
    public static void fromServer(List<Combo> pairings) {
        COMBOS = List.copyOf(pairings);
    }

    /** A kind of thing by its place in the list, as it is sent to those who join. */
    public static Target target(int ordinal) {
        return Target.values()[Math.floorMod(ordinal, Target.values().length)];
    }

    // ------------------------------------------------------------------------------------------------ kinds of things

    private static boolean armour(ItemStack stack, EquipmentSlot slot) {
        return stack.isDamageable() && stack.getItem() instanceof Equipment e && e.getSlotType() == slot;
    }

    public static boolean fits(Target target, ItemStack stack) {
        Item item = stack.getItem();
        return switch (target) {
            case HELMET -> armour(stack, EquipmentSlot.HEAD);
            case CHESTPLATE -> armour(stack, EquipmentSlot.CHEST);
            case LEGGINGS -> armour(stack, EquipmentSlot.LEGS);
            case BOOTS -> armour(stack, EquipmentSlot.FEET);
            case MELEE -> item instanceof SwordItem || item instanceof AxeItem || item instanceof TridentItem || stack.isIn(ItemTags.SWORDS) || stack.isIn(ItemTags.AXES);
            case RANGED -> item instanceof RangedWeaponItem;
            case SHIELD -> item instanceof ShieldItem;
            case PICKAXE -> item instanceof PickaxeItem || stack.isIn(ItemTags.PICKAXES);
            case DIGGER -> item instanceof PickaxeItem || item instanceof AxeItem || item instanceof ShovelItem || stack.isIn(ItemTags.PICKAXES) || stack.isIn(ItemTags.AXES) || stack.isIn(ItemTags.SHOVELS);
            case ROD -> item instanceof FishingRodItem;
            case WEAPON -> fits(Target.MELEE, stack) || fits(Target.RANGED, stack);
            case WEAPON_OR_TOOL -> fits(Target.WEAPON, stack) || fits(Target.DIGGER, stack) || fits(Target.ROD, stack) || item instanceof HoeItem || stack.isIn(ItemTags.HOES);
            case ANY -> forgeable(stack);
        };
    }

    public static boolean isArmour(ItemStack stack) {
        return fits(Target.HELMET, stack) || fits(Target.CHESTPLATE, stack) || fits(Target.LEGGINGS, stack) || fits(Target.BOOTS, stack);
    }

    /** Whether the forge takes this thing at all: armour, a weapon, a tool or a shield, whoever made it. */
    public static boolean forgeable(ItemStack stack) {
        return !stack.isEmpty() && stack.getMaxCount() == 1 && stack.isDamageable() && !stack.isIn(FORBIDDEN)
            && (isArmour(stack) || fits(Target.WEAPON_OR_TOOL, stack) || fits(Target.SHIELD, stack));
    }

    /** The deed that opens the second socket of this kind of thing. */
    public static Deed deedOf(ItemStack stack) {
        return isArmour(stack) ? Deed.LONG_NIGHT : fits(Target.SHIELD, stack) ? Deed.BLOCKED : fits(Target.WEAPON, stack) ? Deed.KILLS : fits(Target.ROD, stack) ? Deed.CAUGHT : Deed.MINED;
    }

    // ------------------------------------------------------------------------------------------------ what a thing carries

    private static NbtCompound tag(ItemStack stack) {
        return stack.hasNbt() && stack.getNbt().contains(TAG) ? stack.getNbt().getCompound(TAG) : null;
    }

    /** How many sockets of the thing are open. */
    public static int sockets(ItemStack stack) {
        NbtCompound tag = tag(stack);
        return tag == null ? 0 : Math.min(MOST, tag.getInt("Sockets"));
    }

    public static List<Prop> props(ItemStack stack) {
        NbtCompound tag = tag(stack);
        List<Prop> out = new ArrayList<>();
        if (tag != null) {
            for (NbtElement e : tag.getList("Props", NbtElement.COMPOUND_TYPE)) {
                NbtCompound p = (NbtCompound)e;
                out.add(new Prop(p.getString("Id"), p.getBoolean("Big"), p.contains("Mob") ? p.getString("Mob") : null));
            }
        }
        return out;
    }

    /** How many sockets the properties of the thing take up: a small one takes one, a big one two. */
    public static int used(ItemStack stack) {
        int n = 0;
        NbtCompound tag = tag(stack);
        for (NbtElement e : tag == null ? new NbtList() : tag.getList("Props", NbtElement.COMPOUND_TYPE)) {
            NbtCompound p = (NbtCompound)e;
            // (what it has been given into the bargain takes up none)
            n += p.getBoolean("Gift") ? 0 : p.getBoolean("Big") ? 2 : 1;
        }
        return n;
    }

    public static boolean has(ItemStack stack, String property) {
        return prop(stack, property) != null;
    }

    public static Prop prop(ItemStack stack, String property) {
        if (tag(stack) == null) {
            return null;
        }
        for (Prop p : props(stack)) {
            if (p.id.equals(property)) {
                return p;
            }
        }
        return null;
    }

    /** A number the thing keeps for itself: a count of blows, of deeds, a moment. */
    public static int count(ItemStack stack, String key) {
        NbtCompound tag = tag(stack);
        return tag == null ? 0 : tag.getCompound("Deeds").getInt(key);
    }

    public static void setCount(ItemStack stack, String key, int value) {
        NbtCompound tag = stack.getOrCreateSubNbt(TAG);
        NbtCompound deeds = tag.getCompound("Deeds");
        deeds.putInt(key, value);
        tag.put("Deeds", deeds);
    }

    public static int bump(ItemStack stack, String key) {
        int n = count(stack, key) + 1;
        setCount(stack, key, n);
        return n;
    }

    public static void open(ItemStack stack, int sockets) {
        stack.getOrCreateSubNbt(TAG).putInt("Sockets", Math.min(MOST, Math.max(sockets(stack), sockets)));
    }

    public static void add(ItemStack stack, Prop prop) {
        NbtCompound tag = stack.getOrCreateSubNbt(TAG);
        NbtList list = tag.getList("Props", NbtElement.COMPOUND_TYPE);
        NbtCompound p = new NbtCompound();
        p.putString("Id", prop.id);
        p.putBoolean("Big", prop.big);
        if (prop.mob != null) {
            p.putString("Mob", prop.mob);
        }
        list.add(p);
        tag.put("Props", list);
    }

    /** A small property besides those that have been set in it, which it has no socket for and which nobody can take out again: any that suits it and that it has not yet. A thing has one such at the most. */
    public static Prop gift(ItemStack stack, net.minecraft.util.math.random.Random random) {
        if (!forgeable(stack) || count(stack, "gift") > 0) {
            return null;
        }
        List<Combo> all = COMBOS.stream().filter(c -> !c.big && c.essence.isEmpty() && c.vial == 0 && fits(c.target, stack) && !has(stack, c.property)).toList();
        if (all.isEmpty()) {
            return null;
        }
        Prop p = new Prop(all.get(random.nextInt(all.size())).property, false, null);
        add(stack, p);
        NbtList list = stack.getOrCreateSubNbt(TAG).getList("Props", NbtElement.COMPOUND_TYPE);
        list.getCompound(list.size() - 1).putBoolean("Gift", true);
        setCount(stack, "gift", 1);
        return p;
    }

    /** Whether there is a property in it that can be taken out again. */
    public static boolean removable(ItemStack stack) {
        return used(stack) > 0;
    }

    /** Takes the property set last out of the thing. The socket stays open. Returns what was taken, or null. */
    public static Prop removeLast(ItemStack stack) {
        NbtCompound tag = tag(stack);
        if (tag == null) {
            return null;
        }
        NbtList list = tag.getList("Props", NbtElement.COMPOUND_TYPE);
        int last = list.size() - 1;
        while (last >= 0 && list.getCompound(last).getBoolean("Gift")) {
            last--;
        }
        if (last < 0) {
            return null;
        }
        NbtCompound p = (NbtCompound)list.remove(last);
        tag.put("Props", list);
        return new Prop(p.getString("Id"), p.getBoolean("Big"), p.contains("Mob") ? p.getString("Mob") : null);
    }

    // ------------------------------------------------------------------------------------------------ at the forge

    /** The socket a notch opens: 1 for a small notch, 2 for a moon notch, 3 for a Weaver's; 0 if the thing is no notch. */
    public static int notch(ItemStack stack) {
        return stack.isOf(ModItems.SMALL_NOTCH) ? 1 : stack.isOf(ModItems.MOON_NOTCH) ? 2 : stack.isOf(ModItems.WEAVER_NOTCH) ? 3 : 0;
    }

    /** Whether this notch can be cut into this thing now: sockets open in order, from the first to the third. */
    public static boolean canNotch(ItemStack thing, ItemStack notch) {
        return forgeable(thing) && notch(notch) == sockets(thing) + 1;
    }

    private static boolean essenceFits(List<String> wanted, ItemStack stack) {
        String mob = stack.isOf(ModItems.DREAM_ESSENCE) ? DreamEssenceItem.mob(stack) : null;
        if (mob == null) {
            return false;
        }
        if (wanted.contains("*") || wanted.contains(mob)) {
            return true;
        }
        if (wanted.contains("#hostile")) {
            EntityType<?> type = Registries.ENTITY_TYPE.getOrEmpty(new Identifier(mob)).orElse(null);
            return type != null && type.getSpawnGroup() == SpawnGroup.MONSTER;
        }
        return false;
    }

    /** Whether one catalyst answers one demand of a pairing: demand {@code i} counts through its plain catalysts, then its essence, then its vial. */
    private static boolean answers(Combo combo, int i, ItemStack stack) {
        if (i < combo.catalysts.size()) {
            // an essence or a vial is never taken for a plain catalyst, whatever a tag may say
            return !(stack.getItem() instanceof DreamVialItem) && combo.catalysts.get(i).test(stack);
        }
        i -= combo.catalysts.size();
        if (!combo.essence.isEmpty()) {
            if (i == 0) {
                return essenceFits(combo.essence, stack);
            }
            i--;
        }
        return stack.getItem() instanceof DreamVialItem && DreamVialItem.dreams(stack) >= combo.vial;
    }

    /** The pairing this crystal and these catalysts make for this thing, or null. */
    public static Combo match(ItemStack thing, ItemStack crystal, ItemStack a, ItemStack b) {
        boolean big = crystal.isOf(ModItems.REINFORCED_ONIRITE);
        if (!forgeable(thing) || !big && !crystal.isOf(ModItems.MATURE_ONIRITE)) {
            return null;
        }
        List<ItemStack> laid = new ArrayList<>();
        if (!a.isEmpty()) {
            laid.add(a);
        }
        if (!b.isEmpty()) {
            laid.add(b);
        }
        for (Combo combo : COMBOS) {
            if (combo.big != big || combo.size() != laid.size() || !fits(combo.target, thing)) {
                continue;
            }
            boolean straight = true, crossed = laid.size() == 2;
            for (int i = 0; i < laid.size(); i++) {
                straight &= answers(combo, i, laid.get(i));
                crossed &= answers(combo, i, laid.get(laid.size() - 1 - i));
            }
            if (straight || crossed) {
                return combo;
            }
        }
        return null;
    }

    /** Why this pairing cannot be set into this thing now, as the end of a message key; null if it can. */
    public static String cannotSet(ItemStack thing, Combo combo) {
        if (has(thing, combo.property)) {
            return "has";
        }
        return sockets(thing) - used(thing) < (combo.big ? 2 : 1) ? "no_socket" : null;
    }

    /** Sets the property of a pairing into the thing and spends the crystal and the catalysts. */
    public static void set(ItemStack thing, Combo combo, ItemStack crystal, ItemStack a, ItemStack b) {
        String mob = null;
        for (ItemStack c : new ItemStack[]{a, b}) {
            if (c.isOf(ModItems.DREAM_ESSENCE) && !combo.essence.isEmpty() && essenceFits(combo.essence, c)) {
                mob = DreamEssenceItem.mob(c);
            }
        }
        add(thing, new Prop(combo.property, combo.big, combo.property.equals("hunter") ? mob : null));
        crystal.decrement(1);
        for (ItemStack c : new ItemStack[]{a, b}) {
            if (c.getItem() instanceof DreamVialItem && combo.vial > 0) {
                DreamVialItem.setDreams(c, DreamVialItem.dreams(c) - combo.vial);
            } else if (!c.isEmpty()) {
                c.decrement(1);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ on whom it works

    /** The things on a body whose properties are at work: what is worn, and what is in the hands. */
    public static List<ItemStack> worn(LivingEntity entity) {
        List<ItemStack> out = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = entity.getEquippedStack(slot);
            // armour works where it is worn, a weapon, a tool or a shield where it is held
            if (!stack.isEmpty() && tag(stack) != null && (slot.getType() == EquipmentSlot.Type.HAND) != isArmour(stack)) {
                out.add(stack);
            }
        }
        return out;
    }

    /**
     * Whether a property is at work on this one. The properties of what a sleeper's body wears go with the sleeper into the dream:
     * they were written down when the sleeper lay down.
     */
    public static boolean has(LivingEntity entity, String property) {
        return holder(entity, property) != null || entity instanceof PlayerEntity player && asleep(player).contains(property);
    }

    /** The thing through which a property is at work on this one, or null. */
    public static ItemStack holder(LivingEntity entity, String property) {
        for (ItemStack stack : worn(entity)) {
            if (has(stack, property)) {
                return stack;
            }
        }
        return null;
    }

    /** What the client has been told of a dreamer's own body: the server keeps this with the dreamer. */
    public static List<String> clientAsleep = List.of();

    private static List<String> asleep(PlayerEntity player) {
        if (player.getWorld().isClient()) {
            return clientAsleep;
        }
        if (!(player instanceof net.minecraft.server.network.ServerPlayerEntity sp) || !SleepManager.isAsleep(sp)) {
            return List.of();
        }
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        List<String> out = new ArrayList<>();
        if (d != null) {
            for (NbtElement e : d.memory.getList("forged", NbtElement.STRING_TYPE)) {
                out.add(e.asString());
            }
        }
        return out;
    }

    /** The sleeper lies down: what the armour on the body can do is written down, to go into the dream with them. */
    public static List<String> lieDown(PlayerEntity player, Dreamer d) {
        NbtList list = new NbtList();
        List<String> out = new ArrayList<>();
        for (ItemStack stack : player.getArmorItems()) {
            for (Prop p : props(stack)) {
                if (!out.contains(p.id)) {
                    out.add(p.id);
                    list.add(NbtString.of(p.id));
                }
            }
        }
        d.memory.put("forged", list);
        return out;
    }
}
