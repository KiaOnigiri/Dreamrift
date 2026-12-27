package com.windykindy49.dreamrift.deep.wakeful;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.deep.DeepDeeds;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

/** The woken things of each dreamer, and what each of them has lived through with them. It is kept with whatever else the mod remembers of a dreamer. */
public final class Things {
    private static final String KEY = "deep_things";
    private static final Map<UUID, Things> KNOWN = new HashMap<>();
    /** So many places a thing remembers at most, the oldest forgotten first. */
    static final int PLACES = 6;

    /** One of them. */
    public static final class Thing {
        public final UUID id;
        public final long day;
        /** How much it has lived through in all, in hundredths of a deed; and what, each thing by its own count. */
        public int weight;
        public final Map<String, Integer> lived = new LinkedHashMap<>();
        public final List<String> memories = new ArrayList<>();
        public final List<Place> places = new ArrayList<>();
        /** What it was when last seen: an item's name, for the list. */
        public String what = "";
        /** Its true name, or "" as long as nobody has said it. */
        public String name = "";
        /** Up to which memory its owner has been told that there is one to choose. */
        private int told;

        Thing(UUID id, long day) {
            this.id = id;
            this.day = day;
        }

        public int count(String what) {
            return this.lived.getOrDefault(what, 0);
        }

        /** Whole deeds. */
        public int deeds() {
            return this.weight / 100;
        }

        /** How many deeds the next memory asks for; 0 if it has all three. */
        public int next() {
            return switch (this.memories.size()) {
                case 0 -> Wake.FIRST;
                case 1 -> Wake.SECOND;
                case 2 -> Wake.THIRD;
                default -> 0;
            };
        }

        public boolean ready() {
            return this.next() > 0 && this.deeds() >= this.next();
        }
    }

    /** Where something happened that it has not forgotten. */
    public record Place(String world, BlockPos at, String what) {
    }

    private final Dreamer d;
    public final List<Thing> all = new ArrayList<>();
    /** What lies on the table, whichever table it is, and the pearls beside it. */
    public ItemStack lies = ItemStack.EMPTY, pearls = ItemStack.EMPTY;
    /** Those that were lost, and wait on the ground of the Twilight. */
    public final List<ItemStack> waits = new ArrayList<>();

    private Things(Dreamer d) {
        this.d = d;
        NbtCompound n = d.memory.getCompound(KEY);
        for (NbtElement e : n.getList("all", NbtElement.COMPOUND_TYPE)) {
            NbtCompound c = (NbtCompound)e;
            Thing t = new Thing(c.getUuid("id"), c.getLong("day"));
            t.weight = c.getInt("weight");
            t.told = c.getInt("told");
            t.what = c.getString("what");
            t.name = c.getString("name");
            NbtCompound l = c.getCompound("lived");
            l.getKeys().forEach(k -> t.lived.put(k, l.getInt(k)));
            c.getList("memories", NbtElement.STRING_TYPE).forEach(m -> t.memories.add(m.asString()));
            for (NbtElement q : c.getList("places", NbtElement.COMPOUND_TYPE)) {
                NbtCompound p = (NbtCompound)q;
                t.places.add(new Place(p.getString("world"), BlockPos.fromLong(p.getLong("at")), p.getString("what")));
            }
            this.all.add(t);
        }
        this.lies = ItemStack.fromNbt(n.getCompound("lies"));
        this.pearls = ItemStack.fromNbt(n.getCompound("pearls"));
        n.getList("waits", NbtElement.COMPOUND_TYPE).forEach(e -> this.waits.add(ItemStack.fromNbt((NbtCompound)e)));
    }

    static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> KNOWN.clear());
    }

    public static Things of(ServerPlayerEntity player) {
        return of(player.getUuid(), DreamerState.of(player));
    }

    private static Things of(UUID who, Dreamer d) {
        Things t = KNOWN.get(who);
        if (t == null || t.d != d) {
            t = new Things(d);
            KNOWN.put(who, t);
        }
        return t;
    }

    /** What is known of one who need not be there; null if nothing is. */
    static Things peek(net.minecraft.server.MinecraftServer server, UUID who) {
        Dreamer d = DreamerState.peek(server, who);
        return d == null ? null : of(who, d);
    }

    public void save() {
        NbtCompound n = new NbtCompound();
        NbtList list = new NbtList();
        for (Thing t : this.all) {
            NbtCompound c = new NbtCompound();
            c.putUuid("id", t.id);
            c.putLong("day", t.day);
            c.putInt("weight", t.weight);
            c.putInt("told", t.told);
            c.putString("what", t.what);
            c.putString("name", t.name);
            NbtCompound l = new NbtCompound();
            t.lived.forEach(l::putInt);
            c.put("lived", l);
            NbtList m = new NbtList();
            t.memories.forEach(k -> m.add(NbtString.of(k)));
            c.put("memories", m);
            NbtList ps = new NbtList();
            for (Place p : t.places) {
                NbtCompound q = new NbtCompound();
                q.putString("world", p.world);
                q.putLong("at", p.at.asLong());
                q.putString("what", p.what);
                ps.add(q);
            }
            c.put("places", ps);
            list.add(c);
        }
        n.put("all", list);
        n.put("lies", this.lies.writeNbt(new NbtCompound()));
        n.put("pearls", this.pearls.writeNbt(new NbtCompound()));
        NbtList w = new NbtList();
        this.waits.forEach(s -> w.add(s.writeNbt(new NbtCompound())));
        n.put("waits", w);
        this.d.memory.put(KEY, n);
    }

    /** What is written down of this thing, or null if it is not one of theirs (any more). */
    public Thing get(ItemStack stack) {
        UUID id = Wake.id(stack);
        if (id != null) {
            for (Thing t : this.all) {
                if (t.id.equals(id)) {
                    return t;
                }
            }
        }
        return null;
    }

    // ---- what happens on the table
    /** Whether this can be woken now, by one who has the pearls; else why not, as a line of the game ("" for a thing of no sort that wakes). */
    public String cannot(ItemStack stack, int pearls) {
        return Wake.awake(stack) ? "awake" : !Wake.can(stack) ? "never" : this.all.size() >= Wake.MOST ? "most" : pearls < Wake.PEARLS ? "pearls" : null;
    }

    public boolean wake(ServerPlayerEntity player) {
        if (this.cannot(this.lies, this.pearls.getCount()) != null) {
            return false;
        }
        this.pearls.decrement(Wake.PEARLS);
        Thing t = new Thing(UUID.randomUUID(), player.getServer().getOverworld().getTimeOfDay() / 24000L);
        t.what = net.minecraft.registry.Registries.ITEM.getId(this.lies.getItem()).toString();
        this.all.add(t);
        Wake.write(this.lies, t.id, player, t.memories);
        this.save();
        player.getWorld().playSound(null, player.getBlockPos(), DeepSounds.THING_WAKES, SoundCategory.PLAYERS, 0.9F, 1.0F);
        Diver.log(player, "deep_things");
        DeepDeeds.give(player, "awake");
        return true;
    }

    /** Which memories it may choose among now: of what it has lived through enough of, the three it has most of. */
    public static List<Memories> offers(ItemStack stack, Thing t) {
        Wake.Kind kind = Wake.Kind.of(stack);
        List<Memories> all = new ArrayList<>();
        for (Memories m : Memories.values()) {
            if (m.suits(kind) && !t.memories.contains(m.id()) && t.count(m.counts) >= m.least) {
                all.add(m);
            }
        }
        all.sort(java.util.Comparator.comparingDouble(m -> -(double)t.count(m.counts) / m.least));
        return all.size() > 3 ? new ArrayList<>(all.subList(0, 3)) : all;
    }

    public boolean choose(ServerPlayerEntity player, String memory) {
        Thing t = this.get(this.lies);
        if (t == null || !t.ready() || offers(this.lies, t).stream().noneMatch(m -> m.id().equals(memory))) {
            return false;
        }
        t.memories.add(memory);
        Wake.memories(this.lies, t.memories);
        this.save();
        player.getWorld().playSound(null, player.getBlockPos(), DeepSounds.THING_REMEMBERS, SoundCategory.PLAYERS, 0.9F, 0.9F + 0.1F * t.memories.size());
        Diver.log(player, "deep_memories");
        DeepDeeds.give(player, t.memories.size() == 1 ? "remembers" : t.memories.size() == 2 ? "knows_you" : "speaks");
        return true;
    }

    /** He who sleeps at the bottom has said what it is called. Null if this is not one of theirs, or has not three memories yet. */
    public Memories named(ServerPlayerEntity player, ItemStack stack) {
        Thing t = this.get(stack);
        if (t == null || t.memories.size() < 3) {
            return null;
        }
        Memories name = t.name.isEmpty() ? Named.name(stack, t) : Memories.of(t.name);
        name = name == null ? Named.name(stack, t) : name;
        t.name = name.id();
        Wake.name(stack, t.name);
        this.save();
        return name;
    }

    /** One lets it go to sleep again: what it was is gone for good, and there is room for another. */
    public boolean sleep(ServerPlayerEntity player) {
        Thing t = this.get(this.lies);
        if (t == null) {
            if (Wake.awake(this.lies) && Wake.owns(player, this.lies)) {
                Wake.sleep(this.lies);
                this.save();
                return true;
            }
            return false;
        }
        this.all.remove(t);
        Wake.sleep(this.lies);
        this.save();
        player.getWorld().playSound(null, player.getBlockPos(), DeepSounds.THING_SLEEPS, SoundCategory.PLAYERS, 0.8F, 1.0F);
        return true;
    }

    /** One lets go of one of the three that does not lie here, by its place in the list: wherever it is it falls asleep, if it is anywhere, and there is room for another. */
    public boolean letGo(ServerPlayerEntity player, int i) {
        if (i < 0 || i >= this.all.size()) {
            return false;
        }
        Thing t = this.all.remove(i);
        if (t.id.equals(Wake.id(this.lies))) {
            Wake.sleep(this.lies);
        }
        this.save();
        player.getWorld().playSound(null, player.getBlockPos(), DeepSounds.THING_SLEEPS, SoundCategory.PLAYERS, 0.8F, 1.0F);
        return true;
    }

    /** Every second, of whatever somebody has about them: what has come out of the water, what has been let go of meanwhile, and what has been made into something better. */
    static void about(ServerPlayerEntity player, ItemStack stack) {
        if (!Wake.awake(stack)) {
            return;
        }
        Waits.taken(stack, player);
        UUID owner = Wake.owner(stack);
        Things all = owner == null ? null : peek(player.getServer(), owner);
        Thing t = all == null ? null : all.get(stack);
        if (t == null) {
            Wake.sleep(stack);
        } else {
            t.what = net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).toString();
        }
    }

    /** Water has washed out what it remembered; what it has lived through it still has, and it may choose anew. */
    void washed(ItemStack stack) {
        Thing t = this.get(stack);
        Wake.dries(stack);
        if (t != null) {
            t.memories.clear();
            t.told = 0;
            t.name = "";
            Wake.memories(stack, t.memories);
            Wake.unname(stack);
            this.save();
        }
    }

    // ---- living through things
    /** Something has happened to it, or been done with it: counted under this name, so many times, and so many hundredths of a deed in all. */
    static void lived(ServerPlayerEntity player, ItemStack stack, String what, int n, int weight) {
        if (n <= 0 && weight <= 0 || !Wake.awake(stack) || !Wake.owns(player, stack)) {
            return;
        }
        Things all = of(player);
        Thing t = all.get(stack);
        if (t == null) {
            return;
        }
        if (what != null && n > 0) {
            t.lived.merge(what, n, Integer::sum);
        }
        t.weight += weight;
        if (t.ready() && t.told <= t.memories.size()) {
            t.told = t.memories.size() + 1;
            all.save();
            // it gives a start, as somebody does who has a word on the tip of the tongue
            player.playSound(DeepSounds.THING_READY, SoundCategory.PLAYERS, 0.8F, 1.0F);
            if (player.getMainHandStack() == stack || player.getOffHandStack() == stack) {
                DeepNet.stir(player, player.getMainHandStack() == stack ? Hand.MAIN_HAND : Hand.OFF_HAND);
            }
        }
    }

    /** It will not forget what has happened here. */
    static void place(ServerPlayerEntity player, ItemStack stack, String what) {
        Thing t = Wake.awake(stack) && Wake.owns(player, stack) ? of(player).get(stack) : null;
        if (t == null || t.places.stream().anyMatch(p -> p.what.equals(what) && p.world.equals(world(player)) && p.at.isWithinDistance(player.getBlockPos(), 48.0))) {
            return;
        }
        if (t.places.size() >= PLACES) {
            t.places.remove(0);
        }
        t.places.add(new Place(world(player), player.getBlockPos(), what));
    }

    static String world(ServerPlayerEntity player) {
        return player.getWorld().getRegistryKey().getValue().toString();
    }
}
