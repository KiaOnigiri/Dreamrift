package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;

/** What the chapter knows of one who goes down: their memory, what they have done in each layer, their bell, buoys and photographs. Kept with the rest of what the mod remembers of a dreamer. */
public final class Diver {
    /** The parts of the bell. */
    public static final int HULL = 1, HULL_2 = 2, LANTERN = 4, SCREW = 8, ARM = 16, SHELF = 32, HULL_3 = 64, HARPOON = 128, SONAR = 256, EVERY = 511;
    public static final int SLOTS = 6;
    /** What a layer gone through adds to one's memory, and how long a photograph holds in the water, in ticks. */
    public static int LAYER_ADDS = 10, PHOTO_HOLDS = 12000;
    private static final Map<UUID, Diver> KNOWN = new HashMap<>();

    private final Dreamer d;
    public float memory = 100.0F;
    public int nights, deeds, parts, talk;
    public boolean met;
    /** Where in each layer this diver has set a buoy: the height, 0 for nowhere. */
    public final int[] buoys = new int[Deep.LAYERS];
    public final ItemStack[] shelf = new ItemStack[SLOTS];
    /** How long each photograph on the shelf has been in the water since it was last whole. */
    public final int[] faded = new int[SLOTS];
    public long shellDay = -1L;
    /** When they last had a word with the one who sleeps, by the time of the world; -1 for never. */
    public long murmured = -1L;
    /** What they have still to choose among, of what they would have lost: see Kept. Null if nothing. */
    public NbtCompound kept;
    /** Whether they have been asked for it since they came. */
    public transient boolean asked;
    /** Which chapters of the log were written with holes in them, and how big the holes are, in tenths. */
    public final Map<String, Integer> holes = new HashMap<>();
    // for as long as one is there
    public transient boolean wayUsed, tuneEnded;
    /** Which kinds of dreams they have listened to in this sleep. */
    public transient int heard;
    public transient int losing, turnsWith;
    public transient int stolenSlot = -1, stolenUntil;
    public transient int bits, shown = -1;

    private Diver(Dreamer d) {
        this.d = d;
        for (int i = 0; i < SLOTS; i++) {
            this.shelf[i] = ItemStack.EMPTY;
        }
        NbtCompound n = d.memory.getCompound("deep");
        if (n.isEmpty()) {
            return;
        }
        this.memory = n.getFloat("memory");
        this.nights = n.getInt("nights");
        this.deeds = n.getInt("deeds");
        this.parts = n.getInt("parts");
        this.talk = n.getInt("talk");
        this.met = n.getBoolean("met");
        this.shellDay = n.getLong("shell");
        this.murmured = n.contains("murmured") ? n.getLong("murmured") : -1L;
        this.kept = n.contains("kept") ? n.getCompound("kept") : null;
        int[] b = n.getIntArray("buoys");
        System.arraycopy(b, 0, this.buoys, 0, Math.min(b.length, this.buoys.length));
        int[] f = n.getIntArray("faded");
        System.arraycopy(f, 0, this.faded, 0, Math.min(f.length, SLOTS));
        NbtList s = n.getList("shelf", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < Math.min(s.size(), SLOTS); i++) {
            this.shelf[i] = ItemStack.fromNbt(s.getCompound(i));
        }
        NbtCompound h = n.getCompound("holes");
        for (String k : h.getKeys()) {
            this.holes.put(k, h.getInt(k));
        }
    }

    public static Diver of(ServerPlayerEntity player) {
        Dreamer d = DreamerState.of(player);
        Diver diver = KNOWN.get(player.getUuid());
        if (diver == null || diver.d != d) {
            diver = new Diver(d);
            KNOWN.put(player.getUuid(), diver);
        }
        return diver;
    }

    /** What is known of them if anything is; nothing is begun by asking. */
    public static Diver peek(ServerPlayerEntity player) {
        Dreamer d = DreamerState.peek(player.getServer(), player.getUuid());
        return d == null || !d.memory.contains("deep") && !KNOWN.containsKey(player.getUuid()) ? null : of(player);
    }

    static void forget() {
        KNOWN.clear();
    }

    public void save() {
        NbtCompound n = new NbtCompound();
        n.putFloat("memory", this.memory);
        n.putInt("nights", this.nights);
        n.putInt("deeds", this.deeds);
        n.putInt("parts", this.parts);
        n.putInt("talk", this.talk);
        n.putBoolean("met", this.met);
        n.putLong("shell", this.shellDay);
        n.putLong("murmured", this.murmured);
        if (this.kept != null) {
            n.put("kept", this.kept);
        }
        n.putIntArray("buoys", this.buoys.clone());
        n.putIntArray("faded", this.faded.clone());
        NbtList s = new NbtList();
        for (ItemStack stack : this.shelf) {
            s.add(stack.writeNbt(new NbtCompound()));
        }
        n.put("shelf", s);
        NbtCompound h = new NbtCompound();
        this.holes.forEach(h::putInt);
        n.put("holes", h);
        this.d.memory.put("deep", n);
    }

    public float most() {
        return 100.0F + LAYER_ADDS * Integer.bitCount(this.deeds);
    }

    public int percent() {
        return Math.round(this.memory * 100.0F / this.most());
    }

    public boolean has(int part) {
        return (this.parts & part) != 0;
    }

    /** How deep this diver's bell goes. */
    public int limit() {
        return bears(this.parts);
    }

    /** What a bell made of these parts bears: as it was built a hundred and fifty, and with each hull three hundred more, but for the first. */
    public static int bears(int parts) {
        return (parts & HULL_3) != 0 ? 900 : (parts & HULL_2) != 0 ? 600 : (parts & HULL) != 0 ? 300 : 150;
    }

    public int slots() {
        return this.has(SHELF) ? SLOTS : 3;
    }

    /** Whether they have the gift of a layer. */
    public boolean gift(int layer) {
        return (this.deeds >> layer & 1) != 0;
    }

    /** They have come down again: photographs have developed anew, and one night more has passed over what they lost. */
    public void newNight(ServerPlayerEntity player) {
        this.nights++;
        this.memory = this.most();
        java.util.Arrays.fill(this.faded, 0);
        this.losing = 0;
        this.save();
    }

    /** The thing there was to do in a layer is done: memory grows by a tenth, and the layer gives its gift. */
    public boolean done(ServerPlayerEntity player, int layer) {
        if (this.gift(layer)) {
            return false;
        }
        this.deeds |= 1 << layer;
        this.memory = this.most();
        this.save();
        // nothing is said of it: one hears it, sees it rise about one, and there is a bubble more in the row
        player.getWorld().playSound(null, player.getX(), player.getY(), player.getZ(), DeepSounds.GIFT, SoundCategory.PLAYERS, 1.0F, 1.0F);
        for (int i = 0; i < 14; i++) {
            double a = i * Math.PI / 7.0, far = 2.6 + i % 3 * 0.7;
            player.getServerWorld().spawnParticles(DeepThings.TRAIL, player.getX() + Math.cos(a) * far, player.getY() + 0.1 + i * 5 % 7 * 0.22, player.getZ() + Math.sin(a) * far, 0, -Math.sin(a), 1.3, Math.cos(a), 0.022);
        }
        Sonnik.learn(player, "deep_gifts");
        Sonnik.call(player, "deep_gifts");
        DeepDeeds.give(player, "gift_" + layer);
        DeepNet.state(player, this);
        return true;
    }

    /** A chapter of the log is written: the less one remembered, the more holes there are in it. Written again with a clearer head, it is whole. */
    public static void log(ServerPlayerEntity player, String chapter) {
        boolean fresh = Sonnik.learn(player, chapter);
        Diver diver = of(player);
        int hole = !Deep.is(player.getWorld()) ? 0 : diver.percent() >= 80 ? 0 : diver.percent() >= 60 ? 1 : diver.percent() >= 45 ? 3 : diver.percent() >= 30 ? 5 : 7;
        Integer before = diver.holes.get(chapter);
        if (fresh ? hole > 0 : before != null && hole < before) {
            if (hole == 0) {
                diver.holes.remove(chapter);
            } else {
                diver.holes.put(chapter, hole);
            }
            diver.save();
            DeepNet.state(player, diver);
        }
    }
}
