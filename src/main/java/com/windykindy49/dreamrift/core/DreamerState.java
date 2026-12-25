package com.windykindy49.dreamrift.core;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.PersistentState;

/** The saved table of dreamers, kept with the overworld. */
public final class DreamerState extends PersistentState {
    private final Map<UUID, Dreamer> dreamers = new HashMap<>();
    private int nextPlot;
    /** Whether the plane of this world has a lie to it, and whether that has been settled yet: it is settled once, when the world is first opened with the mod. */
    private boolean relief, reliefKnown;
    /** Whether the upper reaches of the plane of this world are narrow and torn; settled once, like the relief. */
    private boolean torn, tornKnown;

    /** Whether the far streams of this world are narrow and torn. A world that knew the mod before there was such a thing keeps its streams whole. */
    public boolean torn() {
        if (!this.tornKnown) {
            this.torn = true;
            this.tornKnown = true;
            this.markDirty();
        }
        return this.torn;
    }

    /** Whether the plane of this world rises and falls. A world that knew the mod before there was such a thing keeps its plane flat. */
    public boolean relief() {
        if (!this.reliefKnown) {
            this.relief = true;
            this.reliefKnown = true;
            this.markDirty();
        }
        return this.relief;
    }
    /** Dreams lost into the void of the plane that have not washed up on a shoal yet. */
    public int lostDreams;
    /** What was laid for the fair of the plane that stands now: taken up again when it sinks. */
    public long[] fair = new long[0];
    /** The ruins out of dreams that stand on islands of the plane, by island: whose, out of which place, who has walked in each. */
    public NbtCompound ruins = new NbtCompound();
    /** The raids that were raised by a weak omen (see WeakRaid), by world and number. */
    public NbtCompound raids = new NbtCompound();
    /** Whom the creatures of the world remember: by creature, the players it has had to do with and how they looked. */
    public NbtCompound meetings = new NbtCompound();
    /** Which nests of the Eater stand over their thresholds just now, a bit for each: one that stands when the server comes up is what a server that fell over has left. */
    public int nests;
    /** The invasion of nightmares: how many stand unsolved, and, while a Great Nightmare is abroad, where it is, how much life it has and who has struck it. */
    public NbtCompound invasion = new NbtCompound();
    /** The letters the streams of the plane are keeping: who wrote each, what it says, and who has read it. */
    public NbtCompound bottles = new NbtCompound();

    public static DreamerState of(MinecraftServer server) {
        return of(server.getOverworld());
    }

    /** The same, asked of the upper world itself: for the moment it has just opened and the server does not yet know it by name. */
    public static DreamerState of(net.minecraft.server.world.ServerWorld overworld) {
        return overworld.getPersistentStateManager().getOrCreate(DreamerState::read, DreamerState::new, "dreamrift_dreamers");
    }

    public static Dreamer of(PlayerEntity player) {
        DreamerState state = of(player.getServer());
        state.markDirty();
        return state.dreamers.computeIfAbsent(player.getUuid(), u -> new Dreamer());
    }

    /** The dreamer if one is recorded, without creating a record. */
    public static Dreamer peek(MinecraftServer server, UUID uuid) {
        return of(server).dreamers.get(uuid);
    }

    public int claimPlot() {
        this.markDirty();
        return this.nextPlot++;
    }

    public Map<UUID, Dreamer> all() {
        return this.dreamers;
    }

    private static DreamerState read(NbtCompound nbt) {
        DreamerState s = new DreamerState();
        s.nextPlot = nbt.getInt("nextPlot");
        // what was saved before the plane had a lie has no word of it, and stays flat
        s.relief = nbt.getBoolean("relief");
        s.reliefKnown = true;
        s.torn = nbt.getBoolean("torn");
        s.tornKnown = true;
        s.lostDreams = nbt.getInt("lostDreams");
        s.fair = nbt.getLongArray("fair");
        s.ruins = nbt.getCompound("ruins");
        s.raids = nbt.getCompound("raids");
        s.meetings = nbt.getCompound("meetings");
        s.nests = nbt.getInt("nests");
        s.invasion = nbt.getCompound("invasion");
        s.bottles = nbt.getCompound("bottles");
        NbtCompound all = nbt.getCompound("dreamers");
        for (String k : all.getKeys()) {
            s.dreamers.put(UUID.fromString(k), Dreamer.read(all.getCompound(k)));
        }
        return s;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putInt("nextPlot", this.nextPlot);
        nbt.putBoolean("relief", this.relief);
        nbt.putBoolean("torn", this.torn);
        nbt.putInt("lostDreams", this.lostDreams);
        nbt.putLongArray("fair", this.fair);
        nbt.put("ruins", this.ruins);
        nbt.put("raids", this.raids);
        nbt.put("meetings", this.meetings);
        nbt.putInt("nests", this.nests);
        nbt.put("invasion", this.invasion);
        nbt.put("bottles", this.bottles);
        NbtCompound all = new NbtCompound();
        this.dreamers.forEach((u, d) -> all.put(u.toString(), d.write()));
        nbt.put("dreamers", all);
        return nbt;
    }
}
