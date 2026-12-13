package com.windykindy49.dreamrift.plane;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Figures;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.BottleEntity;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtString;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;

/**
 * Letters in bottles. A dreamer writes a few words, corks them up and lets the bottle go down a stream of the plane. The letter is kept
 * for the whole server, and now and then a bottle with it drifts past some other walker; three may read it, and then it is gone. On a
 * server where no one has written yet, the streams carry the notes of dreamers who walked here before.
 */
public final class Bottles {
    /** How long a letter may be, how many are kept at once, and how many others may read each. */
    public static final int LENGTH = 96, KEPT = 64, READERS = 3;
    /** How many notes of the dreamers before there are. */
    public static final int OLD = 12;
    /** A walker is sent no more than this many in one sleep; and the odds of one, each time the plane looks about them. */
    public static final int PER_SLEEP = 2, ODDS = 45;
    /** What a letter read for the first time gives: so many dreams at the least, and up to so many more. */
    public static final int DREAMS_MIN = 2, DREAMS_SPAN = 3;
    public static final String TEXT = "Letter";
    /** For the tests: no bottle comes drifting of itself. */
    public static boolean quiet;
    private static final Map<UUID, long[]> SENT = new HashMap<>();

    private Bottles() {
    }

    private static NbtCompound state(MinecraftServer server) {
        return DreamerState.of(server).bottles;
    }

    private static NbtList letters(MinecraftServer server) {
        return state(server).getList("letters", NbtElement.COMPOUND_TYPE);
    }

    /** How many letters the streams of this server hold. */
    public static int held(MinecraftServer server) {
        return letters(server).size();
    }

    public static String textOf(ItemStack stack) {
        return stack.hasNbt() ? stack.getNbt().getString(TEXT) : "";
    }

    /** What may stand in a letter: one line, nothing that cannot be shown, no longer than a letter is. */
    public static String clean(String text) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length() && out.length() < LENGTH; i++) {
            char c = text.charAt(i);
            if (c == '\n' || c == '\r' || c == '\t') {
                c = ' ';
            }
            // nothing stands before the first word: the length of a letter is for its words
            if (c >= ' ' && c != 127 && c != 167 && (c != ' ' || out.length() > 0)) {
                out.append(c);
            }
        }
        return out.toString().strip();
    }

    /** The letter of the bottle in this hand is written, or written over; with nothing written it is an empty bottle again. */
    public static boolean write(ServerPlayerEntity player, Hand hand, String text) {
        ItemStack stack = player.getStackInHand(hand);
        if (!stack.isOf(ModItems.LETTER_BOTTLE)) {
            return false;
        }
        String clean = clean(text);
        // one bottle is written at a time: the rest of a stack stay empty
        ItemStack one = stack.split(1);
        if (clean.isEmpty()) {
            one.removeSubNbt(TEXT);
        } else {
            one.getOrCreateNbt().putString(TEXT, clean);
        }
        if (stack.isEmpty()) {
            player.setStackInHand(hand, one);
        } else {
            give(player, one);
        }
        if (!clean.isEmpty()) {
            player.getWorld().playSound(null, player.getBlockPos(), ModSounds.BOTTLE_WRITE, SoundCategory.PLAYERS, 0.7F, 1.0F);
        }
        Sonnik.learn(player, "bottles");
        return true;
    }

    private static void give(ServerPlayerEntity player, ItemStack stack) {
        if (!player.getInventory().insertStack(stack)) {
            ItemEntity dropped = player.dropItem(stack, false);
            if (dropped != null) {
                dropped.setPickupDelay(0);
            }
        }
    }

    /** The written bottle goes onto the stream at {@code on}, and its letter into the keeping of the streams. */
    public static BottleEntity cast(ServerPlayerEntity player, ItemStack stack, BlockPos on) {
        MinecraftServer server = player.getServer();
        String text = clean(textOf(stack));
        if (text.isEmpty()) {
            return null;
        }
        NbtCompound s = state(server);
        long id = s.getLong("seq") + 1;
        s.putLong("seq", id);
        NbtCompound letter = new NbtCompound();
        letter.putLong("id", id);
        letter.putUuid("author", player.getUuid());
        letter.putString("name", player.getGameProfile().getName());
        letter.putString("text", text);
        letter.putLong("t", server.getOverworld().getTime());
        letter.put("read", new NbtList());
        NbtList letters = letters(server);
        letters.add(letter);
        while (letters.size() > KEPT) {
            letters.remove(0);
        }
        s.put("letters", letters);
        DreamerState.of(server).markDirty();
        stack.decrement(1);
        ServerWorld world = player.getServerWorld();
        BottleEntity bottle = put(world, on.getX() + 0.5, on.getZ() + 0.5);
        bottle.carry(id, -1, text, player.getGameProfile().getName(), player.getUuid());
        world.playSound(null, on, ModSounds.BOTTLE_CAST, SoundCategory.PLAYERS, 0.8F, 1.0F);
        world.spawnParticles(ModParticles.DREAM_DUST, on.getX() + 0.5, on.getY() + 1.2, on.getZ() + 0.5, 10, 0.25, 0.1, 0.25, 0.02);
        player.sendMessage(Text.translatable("message.dreamrift.bottle.cast").formatted(Formatting.AQUA), true);
        DreamerState.of(player).bump("bottles_sent", 1);
        Sonnik.learn(player, "bottles");
        // a server keeps its own house: what its players send down the streams is in its log
        Dreamrift.LOG.info("Dreamrift: {} sent a letter down the stream: {}", player.getGameProfile().getName(), text);
        return bottle;
    }

    private static BottleEntity put(ServerWorld world, double x, double z) {
        BottleEntity bottle = ModEntities.BOTTLE.create(world);
        bottle.refreshPositionAndAngles(x, PlaneField.level(net.minecraft.util.math.MathHelper.floor(x), net.minecraft.util.math.MathHelper.floor(z)) + 1.0, z, world.random.nextFloat() * 360.0F, 0.0F);
        world.spawnEntity(bottle);
        return bottle;
    }

    private static boolean readBy(NbtCompound letter, UUID who) {
        for (NbtElement e : letter.getList("read", NbtElement.STRING_TYPE)) {
            if (e.asString().equals(who.toString())) {
                return true;
            }
        }
        return false;
    }

    private static NbtCompound letter(MinecraftServer server, long id) {
        for (NbtElement e : letters(server)) {
            if (((NbtCompound)e).getLong("id") == id) {
                return (NbtCompound)e;
            }
        }
        return null;
    }

    /** A spot some way up the stream from (x, z), from which a bottle will come drifting past; null if there is none. */
    public static BlockPos upstream(ServerWorld plane, double x, double z, Random random) {
        BlockPos on = PlaneField.nearestStream((int)Math.floor(x), (int)Math.floor(z), 12);
        if (on == null) {
            return null;
        }
        double px = on.getX() + 0.5, pz = on.getZ() + 0.5;
        int steps = 9 + random.nextInt(6);
        for (int n = 0; n < steps; n++) {
            Vec3d flow = PlaneField.flow(px, pz);
            if (flow.lengthSquared() < 1.0e-8) {
                break;
            }
            flow = flow.normalize().multiply(2.0);
            BlockPos next = PlaneField.nearestStream((int)Math.floor(px - flow.x), (int)Math.floor(pz - flow.z), 4);
            if (next == null) {
                break;
            }
            px = next.getX() + 0.5;
            pz = next.getZ() + 0.5;
        }
        BlockPos at = BlockPos.ofFloored(px, PlaneField.level(net.minecraft.util.math.MathHelper.floor(px), net.minecraft.util.math.MathHelper.floor(pz)), pz);
        double dx = px - x, dz = pz - z;
        if (dx * dx + dz * dz < 10.0 * 10.0 || !plane.isChunkLoaded(at.getX() >> 4, at.getZ() >> 4) || !plane.getBlockState(at.up()).isAir()) {
            return null;
        }
        return at;
    }

    /** Now and then, while a walker is on the plane, a bottle comes down the stream to them. */
    public static void around(ServerWorld plane, ServerPlayerEntity player, Random random) {
        if (quiet || random.nextInt(ODDS) != 0) {
            return;
        }
        drift(plane, player, random);
    }

    /** Sends a bottle down to this walker, if there is a letter for them and they have not had their share this sleep. */
    public static BottleEntity drift(ServerWorld plane, ServerPlayerEntity player, Random random) {
        Dreamer d = DreamerState.of(player);
        long[] sent = SENT.computeIfAbsent(player.getUuid(), u -> new long[2]);
        if (sent[0] != d.sleepStart) {
            sent[0] = d.sleepStart;
            sent[1] = 0;
        }
        if (sent[1] >= PER_SLEEP || !plane.getEntitiesByClass(BottleEntity.class, player.getBoundingBox().expand(64.0, 32.0, 64.0), b -> true).isEmpty()) {
            return null;
        }
        MinecraftServer server = plane.getServer();
        List<NbtCompound> fit = new ArrayList<>();
        for (NbtElement e : letters(server)) {
            NbtCompound letter = (NbtCompound)e;
            if (!letter.getUuid("author").equals(player.getUuid()) && !readBy(letter, player.getUuid())) {
                fit.add(letter);
            }
        }
        List<Integer> old = new ArrayList<>();
        if (fit.isEmpty()) {
            for (int n = 0; n < OLD; n++) {
                if (!d.known.contains("letter.old." + n)) {
                    old.add(n);
                }
            }
            if (old.isEmpty()) {
                return null;
            }
        }
        BlockPos at = upstream(plane, player.getX(), player.getZ(), random);
        if (at == null) {
            return null;
        }
        BottleEntity bottle = put(plane, at.getX() + 0.5, at.getZ() + 0.5);
        if (fit.isEmpty()) {
            bottle.carry(-1L, old.get(random.nextInt(old.size())), "", "", null);
        } else {
            NbtCompound letter = fit.get(random.nextInt(fit.size()));
            bottle.carry(letter.getLong("id"), -1, letter.getString("text"), letter.getString("name"), letter.getUuid("author"));
        }
        sent[1]++;
        return bottle;
    }

    /** A walker takes the bottle off the stream and reads what is in it. */
    public static void open(ServerPlayerEntity player, BottleEntity bottle) {
        if (bottle.isRemoved() || !SleepManager.isAsleep(player)) {
            return;
        }
        MinecraftServer server = player.getServer();
        ServerWorld world = player.getServerWorld();
        Dreamer d = DreamerState.of(player);
        Sonnik.learn(player, "bottles");
        if (player.getUuid().equals(bottle.author())) {
            // their own: it is in their hand again, and the streams keep it no longer
            NbtList letters = letters(server);
            letters.removeIf(e -> ((NbtCompound)e).getLong("id") == bottle.letter());
            state(server).put("letters", letters);
            DreamerState.of(server).markDirty();
            ItemStack back = new ItemStack(ModItems.LETTER_BOTTLE);
            back.getOrCreateNbt().putString(TEXT, bottle.text());
            give(player, back);
            player.sendMessage(Text.translatable("message.dreamrift.bottle.own").formatted(Formatting.GRAY), true);
            bottle.discard();
            return;
        }
        boolean first;
        Text words;
        if (bottle.old() >= 0) {
            first = d.known.add("letter.old." + bottle.old());
            words = Text.translatable("message.dreamrift.bottle.reads_old", Text.translatable("letter.dreamrift.old." + bottle.old()));
        } else {
            NbtCompound letter = letter(server, bottle.letter());
            first = letter != null && !readBy(letter, player.getUuid());
            if (first) {
                NbtList read = letter.getList("read", NbtElement.STRING_TYPE);
                read.add(NbtString.of(player.getUuid().toString()));
                letter.put("read", read);
                if (read.size() >= READERS) {
                    NbtList letters = letters(server);
                    letters.removeIf(e -> ((NbtCompound)e).getLong("id") == bottle.letter());
                    state(server).put("letters", letters);
                }
                DreamerState.of(server).markDirty();
            }
            words = Text.translatable("message.dreamrift.bottle.reads", bottle.text(), bottle.name());
            ServerPlayerEntity author = bottle.author() == null ? null : server.getPlayerManager().getPlayer(bottle.author());
            if (author != null && first) {
                // the one who read it remembers the one who wrote it, by the letter
                Figures.remember(d, author, Figures.WROTE);
                DreamerState.of(author).bump("letters_read", 1);
                author.sendMessage(Text.translatable("message.dreamrift.bottle.was_read", player.getGameProfile().getName()).formatted(Formatting.AQUA), false);
            }
        }
        player.sendMessage(words.copy().formatted(Formatting.AQUA), false);
        if (first) {
            give(player, new ItemStack(ModItems.DREAM, DREAMS_MIN + player.getRandom().nextInt(DREAMS_SPAN)));
            d.bump("bottles_read", 1);
        }
        // and the bottle is theirs, to write a letter of their own
        give(player, new ItemStack(ModItems.LETTER_BOTTLE));
        world.playSound(null, bottle.getBlockPos(), ModSounds.BOTTLE_OPEN, SoundCategory.PLAYERS, 0.8F, 1.0F);
        world.spawnParticles(ModParticles.DREAM_DUST, bottle.getX(), bottle.getY() + 0.3, bottle.getZ(), 8, 0.2, 0.2, 0.2, 0.02);
        bottle.discard();
    }

    public static void reset() {
        SENT.clear();
    }
}
