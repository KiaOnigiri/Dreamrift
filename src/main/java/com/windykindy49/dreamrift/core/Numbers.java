package com.windykindy49.dreamrift.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.windykindy49.dreamrift.Dreamrift;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.DefaultAttributeRegistry;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

/**
 * The numbers of the mod that a server may set for itself: how long things last, how many there are of them, how much they cost
 * and give, how far they reach, how strong the mod's creatures are. Each has a name, the value the mod was made with, and bounds
 * it is kept within. They are kept in config/dreamrift-numbers.json, one line a number, and a second file beside it,
 * dreamrift-numbers.txt, says of each what it is and what it may be; an operator reads the file again with /dreamrift numbers
 * reload. What a server has set is sent to those who join it, so that what their game shows agrees with what the server does.
 *
 * Most of them are the mod's own constants: {@link NumbersTable} names them, and they are set where they stand, which is why those
 * are not `final`. The life and the blow of each creature of the mod are numbers too, and are given to a creature as it comes into
 * the world. The lie of the plane and of a dream (where streams run, how big an island is, how far apart things are set) is not
 * among them: a world is laid by those once and would not survive their changing.
 */
public final class Numbers {
    /** One number: where it is kept, what it was made as, and the bounds it is held to. */
    public static final class Entry {
        public final String key, about;
        public final double made, least, most;
        public final boolean whole;
        private final Field field;
        private double value;

        private Entry(String key, String about, Field field, double made, double least, double most, boolean whole) {
            this.key = key;
            this.about = about;
            this.field = field;
            this.made = made;
            this.least = least;
            this.most = most;
            this.whole = whole;
            this.value = made;
        }

        public double value() {
            return this.value;
        }

        private void put(double v) {
            this.value = v;
            if (this.field == null) {
                return;
            }
            try {
                Class<?> type = this.field.getType();
                if (type == int.class) {
                    this.field.setInt(null, (int)Math.round(v));
                } else if (type == long.class) {
                    this.field.setLong(null, Math.round(v));
                } else if (type == float.class) {
                    this.field.setFloat(null, (float)v);
                } else {
                    this.field.setDouble(null, v);
                }
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    private static final Map<String, Entry> ALL = new LinkedHashMap<>();
    /** The creatures whose life and blow are numbers: for each, its two keys (the second null if it has no blow of its own). */
    private static final Map<EntityType<?>, String[]> CREATURES = new LinkedHashMap<>();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static boolean filled;

    private Numbers() {
    }

    private static Path file(String name) {
        return FabricLoader.getInstance().getConfigDir().resolve(name);
    }

    private static Field find(Class<?> owner, String name) {
        Field found = null;
        List<Class<?>> look = new ArrayList<>(List.of(owner));
        for (int i = 0; i < look.size(); i++) {
            for (Field f : look.get(i).getDeclaredFields()) {
                // (a number: an enum inside may have a constant of the same name, as the deeds of the forge have)
                if (f.getName().equals(name) && Modifier.isStatic(f.getModifiers()) && f.getType().isPrimitive() && f.getType() != boolean.class && f.getType() != char.class) {
                    if (found != null) {
                        throw new IllegalStateException(owner.getSimpleName() + " has two constants called " + name);
                    }
                    found = f;
                }
            }
            look.addAll(List.of(look.get(i).getDeclaredClasses()));
        }
        if (found == null) {
            throw new IllegalStateException(owner.getSimpleName() + " has no constant called " + name);
        }
        if (Modifier.isFinal(found.getModifiers())) {
            throw new IllegalStateException(owner.getSimpleName() + "." + name + " is final: the code would not see it change");
        }
        found.setAccessible(true);
        return found;
    }

    /**
     * Names a constant of the mod as a number a server may set. Its bounds, where none are given: a time (what is counted in ticks)
     * may be a hundredth to a hundred times what it was made as, anything else a tenth to ten times; a whole number is never less
     * than one.
     */
    static void expose(String key, Class<?> owner, String name, String about) {
        expose(key, owner, name, about, Double.NaN, Double.NaN);
    }

    static void expose(String key, Class<?> owner, String name, String about, double least, double most) {
        Field field = find(owner, name);
        try {
            boolean whole = field.getType() == int.class || field.getType() == long.class;
            // (a number kept as a float is told as it is written, 0.2 and not 0.20000000298)
            double made = field.getType() == float.class ? Double.parseDouble(Float.toString(field.getFloat(null))) : ((Number)field.get(null)).doubleValue();
            double wide = about.contains("ticks") ? 100.0 : 10.0;
            if (Double.isNaN(least)) {
                least = made <= 0.0 ? 0.0 : whole ? Math.max(1.0, Math.floor(made / wide)) : made / wide;
                most = Math.max(made * wide, whole ? 10.0 : 1.0);
            }
            if (made < least || made > most) {
                throw new IllegalStateException(key + " is made as " + made + ", out of its own bounds " + least + " .. " + most);
            }
            add(new Entry(key, about, field, made, least, most, whole));
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void add(Entry e) {
        if (ALL.put(e.key, e) != null) {
            throw new IllegalStateException("two numbers are called " + e.key);
        }
    }

    public static Collection<Entry> all() {
        return ALL.values();
    }

    public static Entry get(String key) {
        return ALL.get(key);
    }

    /** Sets a number, held to its bounds. False if there is no such number. */
    public static boolean set(String key, double value) {
        Entry e = ALL.get(key);
        if (e == null || Double.isNaN(value)) {
            return false;
        }
        double v = Math.max(e.least, Math.min(e.most, value));
        e.put(e.whole ? Math.round(v) : v);
        return true;
    }

    /** The numbers that stand otherwise than the mod was made with. */
    public static Map<String, Double> changed() {
        Map<String, Double> out = new LinkedHashMap<>();
        for (Entry e : ALL.values()) {
            if (e.value != e.made) {
                out.put(e.key, e.value);
            }
        }
        return out;
    }

    /**
     * Called as the mod starts, when its creatures are known to the game: the constants are named, the life and the blow of each
     * creature become numbers, made as the creature was made, and the file is read.
     */
    public static void init() {
        if (filled) {
            return;
        }
        filled = true;
        NumbersTable.fill();
        for (EntityType<?> type : Registries.ENTITY_TYPE) {
            Identifier id = Registries.ENTITY_TYPE.getId(type);
            // (the Dream Eater's life is a number of its own, eater.life: its fight reckons with it)
            if (!id.getNamespace().equals(Dreamrift.ID) || id.getPath().equals("dream_eater")) {
                continue;
            }
            @SuppressWarnings("unchecked")
            EntityType<? extends LivingEntity> living = (EntityType<? extends LivingEntity>)type;
            if (!DefaultAttributeRegistry.hasDefinitionFor(type)) {
                continue;
            }
            DefaultAttributeContainer made = DefaultAttributeRegistry.get(living);
            String life = "creature." + id.getPath() + ".life", blow = null;
            double health = made.getBaseValue(EntityAttributes.GENERIC_MAX_HEALTH);
            add(new Entry(life, "The life of this creature of the mod, in half hearts.", null, health, 1.0, Math.min(1024.0, Math.max(100.0, health * 20.0)), false));
            if (made.has(EntityAttributes.GENERIC_ATTACK_DAMAGE) && made.getBaseValue(EntityAttributes.GENERIC_ATTACK_DAMAGE) > 0.0) {
                blow = "creature." + id.getPath() + ".blow";
                double damage = made.getBaseValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
                add(new Entry(blow, "How hard this creature strikes, in half hearts.", null, damage, 0.0, Math.max(40.0, damage * 20.0), false));
            }
            CREATURES.put(type, new String[]{life, blow});
        }
        load();
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof LivingEntity living) {
                fit(living);
            }
        });
    }

    private static final java.util.UUID LIFE = java.util.UUID.fromString("5d1f6a52-0d0c-4b0e-9a57-3c1e7b5a0001"), BLOW = java.util.UUID.fromString("5d1f6a52-0d0c-4b0e-9a57-3c1e7b5a0002");

    /**
     * Gives a creature of the mod that comes into the world the life and the blow that are set for its kind. It is done by a
     * modifier that is kept with the creature, so that it is known on a later day what was given. A creature whose life its own
     * doings give it (the Great Nightmare is a wandering nightmare with the life invasion.health says) is left as it is. One that was
     * whole stays whole.
     */
    public static void fit(LivingEntity creature) {
        String[] keys = CREATURES.get(creature.getType());
        if (keys == null) {
            return;
        }
        boolean whole = creature.getHealth() >= creature.getMaxHealth() - 0.01F;
        if (fit(creature, EntityAttributes.GENERIC_MAX_HEALTH, LIFE, ALL.get(keys[0]))) {
            creature.setHealth(whole ? creature.getMaxHealth() : Math.min(creature.getHealth(), creature.getMaxHealth()));
        }
        if (keys[1] != null) {
            fit(creature, EntityAttributes.GENERIC_ATTACK_DAMAGE, BLOW, ALL.get(keys[1]));
        }
    }

    private static boolean fit(LivingEntity creature, EntityAttribute attribute, java.util.UUID id, Entry e) {
        EntityAttributeInstance has = creature.getAttributeInstance(attribute);
        if (has == null || e == null) {
            return false;
        }
        double times = has.getBaseValue() == e.made ? e.value / e.made - 1.0 : 0.0;
        net.minecraft.entity.attribute.EntityAttributeModifier old = has.getModifier(id);
        if (old == null ? times == 0.0 : old.getValue() == times) {
            return false;
        }
        has.removeModifier(id);
        if (times != 0.0) {
            has.addPersistentModifier(new net.minecraft.entity.attribute.EntityAttributeModifier(id, "Dreamrift numbers", times, net.minecraft.entity.attribute.EntityAttributeModifier.Operation.MULTIPLY_TOTAL));
        }
        return true;
    }

    /** After the file has been read anew: the creatures that are in the world already are fitted to it. */
    public static void fitAll(net.minecraft.server.MinecraftServer server) {
        for (net.minecraft.server.world.ServerWorld world : server.getWorlds()) {
            for (net.minecraft.entity.Entity e : world.iterateEntities()) {
                if (e instanceof LivingEntity living) {
                    fit(living);
                }
            }
        }
    }

    /**
     * What each number was made as in the version of the mod that wrote the files last: the words beside the numbers say so. A number that stands in the file just as that version made it is one that nobody has touched.
     */
    private static Map<String, Double> madeBefore() {
        Map<String, Double> out = new LinkedHashMap<>();
        Path words = file("dreamrift-numbers.txt");
        if (Files.exists(words)) {
            try {
                for (String line : Files.readAllLines(words)) {
                    int is = line.indexOf(" = "), end = line.indexOf(" (", is + 3);
                    if (is > 0 && end > is && ALL.containsKey(line.substring(0, is))) {
                        out.put(line.substring(0, is), Double.parseDouble(line.substring(is + 3, end)));
                    }
                }
            } catch (Exception e) {
                Dreamrift.LOG.warn("config/dreamrift-numbers.txt could not be read: every number is taken as it stands in dreamrift-numbers.json", e);
                out.clear();
            }
        }
        return out;
    }

    /**
     * Reads the file and sets what it says; writes it anew, whole, with every number in it, and the file of words beside it. A number nobody has touched since an older version of the mod wrote it there is not held to
     * what it was then: it is what this version makes it.
     */
    public static void load() {
        Path file = file("dreamrift-numbers.json");
        for (Entry e : ALL.values()) {
            e.put(e.made);
        }
        if (Files.exists(file)) {
            Map<String, Double> before = madeBefore();
            int anew = 0;
            try (Reader in = Files.newBufferedReader(file)) {
                JsonObject json = GSON.fromJson(in, JsonObject.class);
                if (json != null) {
                    for (Map.Entry<String, JsonElement> line : json.entrySet()) {
                        if (line.getKey().startsWith("_")) {
                            continue;
                        }
                        Entry e = ALL.get(line.getKey());
                        if (e == null) {
                            Dreamrift.LOG.warn("config/dreamrift-numbers.json: there is no number called {}", line.getKey());
                            continue;
                        }
                        double asked;
                        try {
                            asked = line.getValue().getAsDouble();
                        } catch (RuntimeException ex) {
                            Dreamrift.LOG.warn("config/dreamrift-numbers.json: {} is not a number; {} stays {}", line.getValue(), e.key, show(e, e.made));
                            continue;
                        }
                        Double was = before.get(e.key);
                        if (was != null && was != e.made && Math.abs(asked - was) < 1.0E-9) {
                            anew++;
                            continue;
                        }
                        set(e.key, asked);
                        if (e.value != (e.whole ? Math.round(asked) : asked)) {
                            Dreamrift.LOG.warn("config/dreamrift-numbers.json: {} may be {} to {}; {} was asked, {} is set", e.key, show(e, e.least), show(e, e.most), line.getValue(), show(e, e.value));
                        }
                    }
                }
            } catch (Exception ex) {
                Dreamrift.LOG.warn("config/dreamrift-numbers.json could not be read; every number stays as the mod was made", ex);
            }
            if (anew > 0) {
                Dreamrift.LOG.info("Dreamrift: {} numbers nobody has changed are now as this version makes them", anew);
            }
        }
        save();
        Map<String, Double> changed = changed();
        if (!changed.isEmpty()) {
            Dreamrift.LOG.info("Dreamrift: {} of {} numbers are set otherwise than the mod was made with: {}", changed.size(), ALL.size(), changed);
        }
    }

    private static String show(Entry e, double v) {
        return e.whole || v == Math.rint(v) ? Long.toString(Math.round(v)) : Double.toString(v);
    }

    private static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("_about", "The numbers of Dreamrift. Change a value and restart, or run /dreamrift numbers reload. What each is, what it was made as and what it may be is said in dreamrift-numbers.txt beside this file. A value out of bounds is held to them; a line taken out comes back as it was made.");
        StringBuilder words = new StringBuilder("The numbers of Dreamrift that a server may set, in config/dreamrift-numbers.json.\nname = as the mod was made (least .. most): what it is\nTwenty ticks are a second; 24000 are a day of the world.\n");
        String group = "";
        for (Entry e : ALL.values()) {
            if (e.whole) {
                json.addProperty(e.key, Math.round(e.value));
            } else {
                json.addProperty(e.key, e.value);
            }
            String g = e.key.substring(0, e.key.indexOf('.'));
            if (!g.equals(group)) {
                group = g;
                words.append('\n');
            }
            words.append(e.key).append(" = ").append(show(e, e.made)).append(" (").append(show(e, e.least)).append(" .. ").append(show(e, e.most)).append("): ").append(e.about).append('\n');
        }
        try {
            Files.createDirectories(file("x").getParent());
            try (Writer out = Files.newBufferedWriter(file("dreamrift-numbers.json"))) {
                GSON.toJson(json, out);
            }
            Files.writeString(file("dreamrift-numbers.txt"), words.toString());
        } catch (Exception ex) {
            Dreamrift.LOG.warn("config/dreamrift-numbers.json could not be written", ex);
        }
    }

    /** On the game of one who has joined a server: the numbers stand as that server has them, until they leave. */
    public static void fromServer(Map<String, Double> changed) {
        for (Entry e : ALL.values()) {
            e.put(e.made);
        }
        changed.forEach(Numbers::set);
    }
}
