package com.windykindy49.dreamrift.hotel;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.windykindy49.dreamrift.Dreamrift;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;

/** The rooms and the decors of the hotel as the data packs have them. */
public final class RoomPlans {
    static final String ROOMS = "dreamrift_hotel_rooms", DECORS = "dreamrift_hotel_decor", FLOORS = "dreamrift_hotel_floors";
    private static final Map<Identifier, RoomPlan> PLANS = new TreeMap<>();
    private static final Map<String, Decor> SETS = new TreeMap<>();
    /** Rooms a data pack has put others in the place of under the same name: they stand in for what cannot stand, for without a lobby there is no hotel. */
    private static final Map<Identifier, RoomPlan> UNDER = new TreeMap<>();
    /** What was wrong with the files at the last reading. */
    public static final List<String> TROUBLES = new ArrayList<>();

    private RoomPlans() {
    }

    static void init() {
        ResourceManagerHelper.get(ResourceType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return Dreamrift.id("hotel_rooms");
            }

            @Override
            public void reload(ResourceManager manager) {
                TROUBLES.clear();
                PLANS.clear();
                UNDER.clear();
                SETS.clear();
                FloorPlan.clear();
                each(manager, FLOORS, FloorPlan::read);
                each(manager, DECORS, (id, o) -> SETS.put(RoomPlan.name(id), Decor.parse(RoomPlan.name(id), o)));
                each(manager, ROOMS, (id, o) -> {
                    RoomPlan plan = RoomPlan.parse(id, o, manager);
                    if (PLANS.putIfAbsent(id, plan) != null) {
                        UNDER.put(id, plan);
                    }
                });
                read = true;
            }
        });
        // (only then is it known what one climbs and what one swims in: when the first plans are read the blocks have not been told yet)
        CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> {
            if (client || !read) {
                return;
            }
            read = false;
            check();
            TROUBLES.forEach(t -> Dreamrift.LOG.warn("Hotel: {}", t));
            Dreamrift.LOG.info("The hotel has {} rooms and {} decors to put them in", PLANS.size(), SETS.size());
        });
    }

    /** Whether the files have been read and what they say has not been looked over yet. */
    private static boolean read;

    private interface Reader {
        void read(Identifier id, JsonObject o);
    }

    private static void each(ResourceManager manager, String folder, Reader reader) {
        for (Map.Entry<Identifier, List<Resource>> e : manager.findAllResources(folder, id -> id.getPath().endsWith(".json")).entrySet()) {
            String path = e.getKey().getPath();
            Identifier id = new Identifier(e.getKey().getNamespace(), path.substring(folder.length() + 1, path.length() - 5));
            List<Resource> all = e.getValue();
            // (the last of them is the one that counts. What it was to take the place of is read after it: a room for when that one cannot stand, all else only if it cannot be read)
            boolean had = false;
            for (int i = all.size() - 1; i >= 0 && (!had || folder.equals(ROOMS)); i--) {
                try (BufferedReader in = all.get(i).getReader()) {
                    reader.read(id, JsonParser.parseReader(in).getAsJsonObject());
                    had = true;
                } catch (Exception x) {
                    TROUBLES.add(id + " (" + folder + ") is left out: " + (x instanceof RuntimeException && x.getMessage() != null ? x.getMessage() : x.toString()));
                }
            }
        }
    }

    /** Looks every room over in everything it could be dressed in: what does not hold together is found now and not behind a door. */
    private static void check() {
        Consumer<String> tell = t -> {
            if (!TROUBLES.contains(t)) {
                TROUBLES.add(t);
            }
        };
        Map<Integer, Set<String>> asked = FloorPlan.asked(tell);
        for (Identifier id : List.copyOf(PLANS.keySet())) {
            RoomPlan under = UNDER.get(id);
            if (stands(PLANS.get(id), asked, tell)) {
                continue;
            }
            if (under != null && stands(under, asked, tell)) {
                PLANS.put(id, under);
            } else {
                PLANS.remove(id);
            }
        }
        UNDER.clear();
    }

    private static boolean stands(RoomPlan plan, Map<Integer, Set<String>> asked, Consumer<String> tell) {
        List<Decor> worn = new ArrayList<>();
        if (!plan.decor.isEmpty()) {
            if (decorOf(plan) != null) {
                worn.add(decorOf(plan));
            }
        } else {
            int from = Math.max(1, Math.min(plan.from, Further.HOUSE)), to = Math.max(from, Math.min(plan.to, Further.HOUSE));
            SETS.values().stream().filter(d -> d.to > 0 && d.from <= to && d.to >= (plan.from > Further.HOUSE ? 1 : from)).forEach(worn::add);
        }
        try {
            return RoomCheck.stands(plan, worn, asked, tell);
        } catch (RuntimeException x) {
            // (a word where there should be a number, one name where there should be a list of them: a room is left out for that, and not the whole world)
            tell.accept(plan.id + " is left out: " + (x.getMessage() == null ? x.toString() : x.getMessage()));
            return false;
        }
    }

    /** A room by its name: one of the mod's own by that alone, one of a data pack with the name of the pack before it. */
    public static RoomPlan plan(String name) {
        return PLANS.get(name.indexOf(':') < 0 ? Dreamrift.id(name) : Identifier.tryParse(name));
    }

    public static java.util.Collection<RoomPlan> all() {
        return PLANS.values();
    }

    public static Decor decor(String id) {
        return SETS.get(id);
    }

    /** The decor a room asks for by name: that of its own data pack, or one of the mod's; null if it asks for none, or there is none of that name. */
    static Decor decorOf(RoomPlan plan) {
        Identifier own = plan.decor.isEmpty() ? null : Identifier.tryParse(plan.decor.indexOf(':') < 0 ? plan.id.getNamespace() + ":" + plan.decor : plan.decor);
        Decor d = own == null ? null : SETS.get(RoomPlan.name(own));
        return d != null ? d : SETS.get(plan.decor);
    }

    static java.util.Collection<Decor> decors() {
        return SETS.values();
    }

    /** One of the decors of the floor this number is on. */
    static Decor decorFor(int number, java.util.Random random, Decor before) {
        List<Decor> fit = new ArrayList<>();
        int n = number > 100 ? (number - 1) % 100 + 1 : number;
        for (Decor d : SETS.values()) {
            if (d.to > 0 && n >= d.from && n <= d.to && d != before) {
                fit.add(d);
            }
        }
        if (fit.isEmpty()) {
            return before != null ? before : SETS.values().stream().filter(d -> d.to > 0).findFirst().orElse(null);
        }
        return fit.get(random.nextInt(fit.size()));
    }
}
