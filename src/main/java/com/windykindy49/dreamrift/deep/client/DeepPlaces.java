package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.client.sound.Place;
import com.windykindy49.dreamrift.client.sound.Place.Echo;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Sleeper;
import com.windykindy49.dreamrift.deep.Stillness;
import com.windykindy49.dreamrift.deep.White;
import com.windykindy49.dreamrift.deep.entity.FallenWhaleEntity;
import com.windykindy49.dreamrift.deep.entity.InsomniaEntity;
import com.windykindy49.dreamrift.deep.vigil.Rig;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * What each depth sounds of, told to the mod's own {@link com.windykindy49.dreamrift.client.sound.DreamAir}: the pier over the water, the layers under it, and in
 * each of them the inside of the bell, of a dome and of a house. Out in the water every sound loses its heights and comes back late from very far; under brass it rings;
 * in a room it is dry. The music of a layer is one and the same in all of its places, and goes on when one steps in from the water. The Silence has neither air nor music
 * nor anything far off (what is left of any sound there see {@link Hush}).
 */
public final class DeepPlaces {
    private static final SoundEvent[] AIRS = {DeepSounds.AIR_TWILIGHT, DeepSounds.AIR_STREET, DeepSounds.AIR_GRAVES, DeepSounds.AIR_ANCHORS, null, DeepSounds.AIR_WHITE, DeepSounds.AIR_BED},
        FARS = {DeepSounds.FAR_TWILIGHT, DeepSounds.FAR_STREET, DeepSounds.FAR_GRAVES, DeepSounds.FAR_ANCHORS, null, DeepSounds.FAR_WHITE, DeepSounds.FAR_BED}, TUNES = {DeepSounds.MUSIC_TWILIGHT, DeepSounds.MUSIC_STREET, DeepSounds.MUSIC_GRAVES, DeepSounds.MUSIC_ANCHORS, null, DeepSounds.MUSIC_WHITE, DeepSounds.MUSIC_BED};
    private static final Echo[] ECHOES = {new Echo(4.5F, 0.25F, 0.46F, 0.10F, 1.00F, 0.06F, 0.36F, 0.6F), new Echo(3.2F, 0.30F, 0.46F, 0.45F, 0.90F, 0.03F, 0.32F, 0.5F), new Echo(7.0F, 0.20F, 0.56F, 0.10F, 1.10F, 0.10F, 0.26F, 0.7F),
        new Echo(5.2F, 0.42F, 0.44F, 0.12F, 1.00F, 0.08F, 0.40F, 0.9F), new Echo(0.2F, 0.10F, 0.0F, 0.0F, 0.0F, 0.005F, 0.20F, 0.0F),
        // over snow every sound is short; and by one who sleeps it is as in a very large room with curtains
        new Echo(0.9F, 0.20F, 0.14F, 0.10F, 0.60F, 0.03F, 0.92F, 0.2F), new Echo(8.5F, 0.30F, 0.50F, 0.10F, 1.20F, 0.09F, 0.34F, 0.5F)};
    private static final Echo BRASS = new Echo(1.1F, 0.50F, 0.42F, 0.80F, 0.70F, 0.006F, 0.82F, 0.0F), DOME = new Echo(1.7F, 0.75F, 0.36F, 0.50F, 0.80F, 0.014F, 0.92F, 0.0F), WALLS = new Echo(0.6F, 0.45F, 0.28F, 0.55F, 0.50F, 0.005F, 0.88F, 0.0F);
    private static final int[] REST = {900, 2600};

    public static final Place PIER = new Place("deep_pier").air(DeepSounds.AIR_PIER, 0.75F).far(DeepSounds.FAR_PIER, 500, 1500).farAway(12.0, 22.0, false).music(REST[0], REST[1], DeepSounds.MUSIC_PIER)
        .echo(new Echo(2.6F, 0.50F, 0.20F, 0.05F, 0.60F, 0.10F, 0.95F, 0.1F));
    /** In the bell while it hangs over the water, and then in each of the layers. */
    private static final Place[] BELLS = new Place[Deep.LAYERS + 1];
    private static final Place[] WATERS = new Place[Deep.LAYERS], DOMES = new Place[Deep.LAYERS], ROOMS = new Place[Deep.LAYERS];
    /** Out on a layer while somewhere near a piano plays by itself, or the whale sings: nothing else plays then. */
    private static final Place[] HUSHED = new Place[Deep.LAYERS];

    static {
        String[] names = {"twilight", "street", "graves", "anchors", "silence", "white", "bed"};
        BELLS[0] = new Place("deep_bell_pier").air(DeepSounds.AIR_BELL, 0.45F).far(DeepSounds.FAR_PIER, 700, 1900).farAway(16.0, 24.0, false).music(REST[0], REST[1], DeepSounds.MUSIC_PIER).echo(BRASS);
        for (int i = 0; i < Deep.LAYERS; i++) {
            if (AIRS[i] == null) {
                WATERS[i] = HUSHED[i] = new Place("deep_" + names[i]).echo(ECHOES[i]);
                BELLS[i + 1] = new Place("deep_bell_" + names[i]).air(DeepSounds.AIR_BELL, 0.55F).echo(BRASS);
                DOMES[i] = new Place("deep_dome_" + names[i]).air(DeepSounds.AIR_ROOM, 0.50F).echo(DOME);
                ROOMS[i] = new Place("deep_room_" + names[i]).air(DeepSounds.AIR_ROOM, 0.50F).echo(WALLS);
                continue;
            }
            // the deeper, the more often something is heard
            int least = 520 - 90 * Math.min(2, i), most = 1500 - 260 * Math.min(2, i);
            WATERS[i] = new Place("deep_" + names[i]).air(AIRS[i], 0.80F).far(FARS[i], least, most).farAway(12.0, 24.0, false).music(REST[0], REST[1], TUNES[i]).echo(ECHOES[i]);
            HUSHED[i] = new Place("deep_" + names[i] + "_hushed").air(AIRS[i], 0.80F).far(FARS[i], least * 2, most * 2).farAway(12.0, 24.0, false).echo(ECHOES[i]);
            BELLS[i + 1] = new Place("deep_bell_" + names[i]).air(DeepSounds.AIR_BELL, 0.80F).far(FARS[i], least + 200, most + 500).farAway(18.0, 28.0, false).music(REST[0], REST[1], TUNES[i]).echo(BRASS);
            DOMES[i] = new Place("deep_dome_" + names[i]).air(DeepSounds.AIR_ROOM, 0.80F).far(FARS[i], least + 400, most + 900).farAway(18.0, 28.0, false).music(REST[0], REST[1], TUNES[i]).echo(DOME);
            ROOMS[i] = new Place("deep_room_" + names[i]).air(DeepSounds.AIR_ROOM, 0.80F).far(FARS[i], least + 200, most + 500).farAway(14.0, 22.0, false).music(REST[0], REST[1], TUNES[i]).echo(WALLS);
        }
    }

    /** While the sleepless one does not let him sleep: on his lid, among his lashes, and in the eye itself. */
    private static final Place[] VIGILS = {new Place("deep_insomnia_lid").air(DeepSounds.AIR_BED, 0.55F).round(DeepSounds.FIGHT_LID, 0.62F).echo(ECHOES[6]),
        new Place("deep_insomnia_lashes").air(DeepSounds.AIR_BED, 0.55F).round(DeepSounds.FIGHT_LASHES, 0.62F).echo(ECHOES[6]),
        new Place("deep_insomnia_within").air(DeepSounds.AIR_BED, 0.40F).round(DeepSounds.FIGHT_WITHIN, 0.62F).echo(new Echo(5.5F, 0.85F, 0.44F, 0.30F, 1.00F, 0.04F, 0.55F, 0.4F))};

    /** The layer one was in when last asked: at the very border one is still in the one one came from. */
    private static int layer = -1;
    private static boolean hush;

    private DeepPlaces() {
    }

    /** Where the listener is, or null if not in the deep. */
    public static Place here(MinecraftClient client) {
        if (client.world == null || client.player == null || !DeepClient.here()) {
            layer = -1;
            hush = false;
            return null;
        }
        boolean sits = DeepClient.bell() != null;
        Vec3d eye = client.gameRenderer.getCamera().getPos();
        if (eye.y >= Deep.SURFACE) {
            layer = -1;
            return sits ? BELLS[0] : PIER;
        }
        if (White.airy(eye.y) || White.golden(eye.y)) {
            // under the last skin of the first water there is no between: air is air, and the second sea is another one
            layer = White.airy(eye.y) ? White.LAYER : Sleeper.LAYER;
            hush = false;
            InsomniaEntity she = layer == Sleeper.LAYER ? DeepHud.she() : null;
            // (at the very end, when all one has to do is to be still, nothing is played either)
            if (she != null && she.state() != Rig.SITS && she.state() != Rig.LAST && she.state() != Rig.FOLDS) {
                return VIGILS[DeepSky.within(eye) ? 2 : eye.x - DeepClient.oceanX > 500.0 ? 1 : 0];
            }
            return sits ? BELLS[layer + 1] : roof(client, BlockPos.ofFloored(eye)) ? ROOMS[layer] : WATERS[layer];
        }
        int now = Math.min(Deep.LAYERS - 1, Deep.layer(eye.y));
        if (now == White.LAYER) {
            now = Stillness.LAYER;                                           // (the last of the dark water is as still as the Silence)
        }
        if (layer < 0 || Math.min(Stillness.LAYER, Deep.layer(eye.y - 4.0)) != layer && Math.min(Deep.LAYERS - 1, Deep.layer(Math.min(Deep.SURFACE - 0.1, eye.y + 4.0))) != layer) {
            layer = now;
        }
        if (sits) {
            return BELLS[layer + 1];
        }
        BlockPos at = BlockPos.ofFloored(eye);
        if (!DeepClient.inWater() && !Deep.wet(client.world, at)) {
            return glass(client, at) ? DOMES[layer] : ROOMS[layer];
        }
        double reach = hush ? 46.0 : 36.0;
        hush = Shifting.pianoIs(eye) < reach || layer == 2 && !client.world.getEntitiesByClass(FallenWhaleEntity.class, client.player.getBoundingBox().expand(reach + 20.0), FallenWhaleEntity::sings).isEmpty();
        return hush ? HUSHED[layer] : WATERS[layer];
    }

    /** Whether somebody has built something over one's head: the house at the halt. */
    private static boolean roof(MinecraftClient client, BlockPos at) {
        for (int i = 1; i <= 7; i++) {
            if (client.world.getBlockState(at.up(i)).isOpaqueFullCube(client.world, at.up(i))) {
                return true;
            }
        }
        return false;
    }

    /** The air of the layer outside, for one who sits in the dry and hears it through the wall; null over the water. */
    static SoundEvent outside() {
        return layer < 0 ? null : AIRS[layer];
    }

    /** Whether what is overhead is the glass of a dome and not a ceiling. */
    private static boolean glass(MinecraftClient client, BlockPos at) {
        for (int i = 1; i <= 16; i++) {
            BlockState state = client.world.getBlockState(at.up(i));
            if (!state.isAir()) {
                return state.isOf(DeepThings.GLASS);
            }
        }
        return false;
    }
}
