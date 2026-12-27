package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.item.DeepItems;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import java.util.ArrayList;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;

/**
 * What the water of the deep takes. Out in it memory runs down, the faster the deeper one is; under a dome, in the bell and near a whale that sings it comes
 * back. As it goes, first the names of things are gone, then numbers, then colours, then faces, then one's own self; and with the last of it the way. All of
 * that is only shown, on the screen of the one who forgets: nothing that they carry is changed. A photograph keeps what is on it.
 */
public final class Memory {
    public static final int NAMES = 1, NUMBERS = 2, COLOURS = 4, FACES = 8, SELF = 16, WAY = 32;
    /** At what share of memory, in hundredths, each goes: names, numbers, colours, faces, oneself. */
    public static final int[] GOES = {80, 60, 45, 30, 15};
    /** How much memory the open water takes in a minute in each layer. */
    public static int TWILIGHT_TAKES = 8, STREET_TAKES = 13, WHALES_TAKE = 19, ANCHORS_TAKE = 25, SILENCE_TAKES = 32, LAST_TAKES = 38;
    /** How much of it comes back in a minute under a dome or in the bell, and near a whale that sings. */
    public static int SHELTER_GIVES = 60, SONG_GIVES = 40;
    /** And in the second sea, where he remembers for one who lies in it. */
    public static int SLEEPER_GIVES = 12;
    /** How much a pearl brings back, and a look at a photograph. */
    public static int PEARL_GIVES = 25, LOOK_GIVES = 10;
    private static final int EVERY = 10, TURNS = 60;

    private Memory() {
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(Memory::tick);
    }

    /** Out of the water: over it, in the bell, under a dome, in a house that still has its air. */
    public static boolean sheltered(ServerPlayerEntity player) {
        return player.getVehicle() instanceof BellEntity || !Deep.wet(player.getWorld(), BlockPos.ofFloored(player.getEyePos()));
    }

    /** Where one's memory comes back. */
    public static boolean restores(ServerPlayerEntity player) {
        return player.getVehicle() instanceof BellEntity || player.getEyeY() >= Deep.SURFACE || Domes.inside(player);
    }

    private static void tick(MinecraftServer server) {
        ServerWorld deep = Deep.world(server);
        if (deep == null || server.getTicks() % EVERY != 0) {
            return;
        }
        for (ServerPlayerEntity player : new ArrayList<>(deep.getPlayers())) {
            if (SleepManager.isAsleep(player)) {
                tick(player, Diver.of(player), EVERY);
            }
        }
    }

    /** Lets so many ticks of time go over a diver where they are. */
    public static void tick(ServerPlayerEntity player, Diver diver, int ticks) {
        if (diver.losing > 0) {
            losing(player, diver, ticks);
            return;
        }
        float minute = ticks / 1200.0F, before = diver.memory;
        Ocean ocean = Ocean.at(player.getX());
        boolean restores = restores(player), sheltered = restores || sheltered(player);
        if (restores) {
            diver.memory += SHELTER_GIVES * minute;
        } else if (!sheltered && !player.isCreative() && !player.isSpectator() && !Stillness.listens(player)) {
            int layer = Deep.layer(player.getEyeY());
            int takes = switch (Math.max(0, layer)) {
                case 0 -> TWILIGHT_TAKES;
                case 1 -> STREET_TAKES;
                case 2 -> WHALES_TAKE;
                case 3 -> ANCHORS_TAKE;
                case 4 -> SILENCE_TAKES;
                case 5 -> LAST_TAKES;
                default -> 0;
            };
            diver.memory += White.golden(player.getEyeY()) ? SLEEPER_GIVES * minute : -takes * minute * (1.0F - 0.125F * DeepItems.Suit.worn(player));
            for (int i = 0; i < diver.slots(); i++) {
                if (!diver.shelf[i].isEmpty() && takes > 0) {
                    diver.faded[i] = Math.min(Diver.PHOTO_HOLDS, diver.faded[i] + ticks);
                }
            }
        }
        if (ocean != null && ocean.sings() && player.squaredDistanceTo(ocean.x() + DeepBuild.WHALE_X, DeepField.GROUND[2] + 3, ocean.z() + DeepBuild.WHALE_Z) < 56 * 56) {
            diver.memory += SONG_GIVES * minute;
        }
        diver.memory = Math.max(0.0F, Math.min(diver.most(), diver.memory));
        if (diver.stolenSlot >= 0 && player.getServer().getTicks() > diver.stolenUntil) {
            diver.stolenSlot = -1;
        }
        int bits = bits(player, diver);
        if (bits != diver.bits) {
            boolean lost = Integer.bitCount(bits) > Integer.bitCount(diver.bits);
            player.playSound(lost ? DeepSounds.MEMORY_FADE : DeepSounds.MEMORY_BACK, SoundCategory.PLAYERS, 0.7F, 1.0F);
            diver.bits = bits;
            diver.shown = -1;
            if (lost) {
                Diver.log(player, "deep_memory");
            }
        }
        int now = Math.round(diver.memory);
        if (now != diver.shown || player.getServer().getTicks() % 100 == 0) {
            diver.shown = now;
            DeepNet.state(player, diver);
        }
        if (player.getServer().getTicks() % 200 == 0) {
            diver.save();
        }
        if (diver.memory <= 0.0F && before > 0.0F) {
            diver.losing = 1;
            diver.turnsWith = held(diver) & WAY;
            DeepNet.turn(player);
            player.playSound(DeepSounds.MEMORY_GONE, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
    }

    /** The last of it is gone: up and down change places, and one wakes. What was gathered stays where one let go of it; but not for one who still has their own bed before their eyes. */
    private static void losing(ServerPlayerEntity player, Diver diver, int ticks) {
        diver.losing += ticks;
        player.setVelocity(player.getVelocity().multiply(0.5));
        player.velocityModified = true;
        if (diver.losing < TURNS) {
            return;
        }
        diver.losing = 0;
        com.windykindy49.dreamrift.deep.entity.BundleEntity left = diver.turnsWith != 0 ? null : Lost.sink(player);
        Diver.log(player, "deep_memory");
        DeepDeeds.give(player, "forgot");
        SleepManager.wake(player, SleepManager.Wake.ENDED, 0.0F, null);
        Lost.tell(player, left);
    }

    /** What the photographs on the shelf that have not faded keep. */
    public static int held(Diver diver) {
        int mask = 0;
        for (int i = 0; i < diver.slots(); i++) {
            ItemStack photo = diver.shelf[i];
            if (!photo.isEmpty() && diver.faded[i] < Diver.PHOTO_HOLDS) {
                mask |= Photos.holds(photo);
            }
        }
        return mask;
    }

    /** What this diver has forgotten just now. */
    public static int bits(ServerPlayerEntity player, Diver diver) {
        int percent = diver.percent(), bits = 0;
        for (int i = 0; i < GOES.length; i++) {
            int goes = GOES[i];
            if (i == 2 && percent < goes) {
                // while there is one by who still sees colours, one's own hold out as long as faces do
                for (ServerPlayerEntity other : player.getServerWorld().getPlayers(p -> p != player && p.squaredDistanceTo(player) < 144.0)) {
                    if ((Diver.of(other).bits & COLOURS) == 0) {
                        goes = GOES[3];
                        break;
                    }
                }
            }
            bits |= percent < goes ? 1 << i : 0;
        }
        return bits & ~held(diver);
    }

    /** Brings back so much of the whole, in hundredths. */
    public static void give(ServerPlayerEntity player, int percent) {
        Diver diver = Diver.of(player);
        diver.memory = Math.min(diver.most(), diver.memory + diver.most() * percent / 100.0F);
        diver.shown = -1;
        player.getWorld().playSound(null, player.getBlockPos(), DeepSounds.MEMORY_BACK, SoundCategory.PLAYERS, 0.8F, 1.2F);
    }

    public static void take(LivingEntity who, int percent) {
        if (who instanceof ServerPlayerEntity player && Deep.is(player.getWorld())) {
            Diver diver = Diver.of(player);
            diver.memory = Math.max(1.0F, diver.memory - diver.most() * percent / 100.0F);
            diver.shown = -1;
        }
    }

    static void sync(ServerPlayerEntity player) {
        Diver diver = Diver.of(player);
        diver.bits = bits(player, diver);
        DeepNet.state(player, diver);
    }

    static void left(ServerPlayerEntity player) {
        Diver diver = Diver.of(player);
        diver.memory = diver.most();
        diver.bits = 0;
        diver.losing = 0;
        diver.stolenSlot = -1;
        DeepNet.state(player, diver);
    }
}
