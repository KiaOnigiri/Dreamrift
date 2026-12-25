package com.windykindy49.dreamrift.hotel;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.windykindy49.dreamrift.Dreamrift;
import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.block.BlockState;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;

/** The rooms and the decors of the hotel as the data packs have them. */
public final class RoomPlans {
    static final String ROOMS = "dreamrift_hotel_rooms", DECORS = "dreamrift_hotel_decor", FLOORS = "dreamrift_hotel_floors";
    private static final Map<Identifier, RoomPlan> PLANS = new TreeMap<>();
    private static final Map<String, Decor> SETS = new TreeMap<>();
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
                SETS.clear();
                FloorPlan.clear();
                each(manager, FLOORS, FloorPlan::read);
                each(manager, DECORS, (id, o) -> SETS.put(id.getPath(), Decor.parse(id.getPath(), o)));
                each(manager, ROOMS, (id, o) -> PLANS.put(id, RoomPlan.parse(id, o)));
                check();
                TROUBLES.forEach(t -> Dreamrift.LOG.warn("Hotel: {}", t));
                Dreamrift.LOG.info("The hotel has {} rooms and {} decors to put them in", PLANS.size(), SETS.size());
            }
        });
    }

    private interface Reader {
        void read(Identifier id, JsonObject o);
    }

    private static void each(ResourceManager manager, String folder, Reader reader) {
        for (Map.Entry<Identifier, Resource> e : manager.findResources(folder, id -> id.getPath().endsWith(".json")).entrySet()) {
            String path = e.getKey().getPath();
            Identifier id = new Identifier(e.getKey().getNamespace(), path.substring(folder.length() + 1, path.length() - 5));
            try (BufferedReader in = e.getValue().getReader()) {
                reader.read(id, JsonParser.parseReader(in).getAsJsonObject());
            } catch (Exception x) {
                TROUBLES.add(folder + "/" + id + ": " + x.getMessage());
            }
        }
    }

    /** Dresses every room once in everything it could be dressed in: what cannot be read is found now and not behind a door. */
    private static void check() {
        Consumer<String> tell = t -> {
            if (!TROUBLES.contains(t)) {
                TROUBLES.add(t);
            }
        };
        for (RoomPlan plan : PLANS.values()) {
            List<Decor> worn = new ArrayList<>();
            if (!plan.decor.isEmpty()) {
                Decor own = SETS.get(plan.decor);
                if (own == null) {
                    tell.accept(plan.id + " asks for the decor '" + plan.decor + "', which there is none of");
                } else {
                    worn.add(own);
                }
            } else {
                SETS.values().stream().filter(d -> d.to > 0 && d.from <= Math.max(plan.to, 1) && d.to >= Math.max(plan.from, 1)).forEach(worn::add);
            }
            for (Decor d : worn) {
                for (int i = 1; i < plan.palette.length; i++) {
                    BlockState st = d.state(plan.palette[i]);
                    if (st == null) {
                        tell.accept(plan.id + " in " + d.id + ": there is no block '" + d.dress(plan.palette[i]) + "'");
                    }
                }
            }
            if (plan.to > 0 && (plan.in == null || plan.out == null)) {
                tell.accept(plan.id + " has no way in or no way out");
            }
            if (!RoomKinds.has(plan.kind)) {
                tell.accept(plan.id + " is of the kind '" + plan.kind + "', which nobody runs");
            }
        }
    }

    public static RoomPlan plan(String path) {
        return PLANS.get(Dreamrift.id(path));
    }

    public static java.util.Collection<RoomPlan> all() {
        return PLANS.values();
    }

    public static Decor decor(String id) {
        return SETS.get(id);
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
