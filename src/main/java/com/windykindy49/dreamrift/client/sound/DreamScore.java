package com.windykindy49.dreamrift.client.sound;

import com.windykindy49.dreamrift.entity.DreamEaterEntity;
import com.windykindy49.dreamrift.entity.NightTerrorEntity;
import com.windykindy49.dreamrift.registry.ModSounds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;

import java.util.Arrays;

/**
 * The music of the mod. In its places it plays its own, with rests between the pieces; when one of the two great ones fights, the piece
 * of that one, round and round. The music of the game itself waits until the place is left.
 */
public final class DreamScore {
    private static Line playing;
    private static Place at;
    private static SoundEvent last;
    private static int rest = 160;
    private static int lookIn;
    private static Place fight;

    private DreamScore() {
    }

    /** Whether the music of the game is to keep silent now. */
    public static boolean rules() {
        return SoundSettings.music && (at != null || playing != null || DreamAir.ground() != null && DreamAir.ground().quiet);
    }

    /** What is played now, for the tests; null in a rest. */
    public static SoundEvent playing() {
        return playing == null || playing.isLeaving() ? null : last;
    }

    static void leave() {
        playing = null;
        at = null;
        fight = null;
        rest = 160;
    }

    static void tick(MinecraftClient client) {
        if (!SoundSettings.music) {
            return;
        }
        if (--lookIn <= 0) {
            lookIn = 10;
            fight = fight(client);
        }
        Place near = DreamAir.near(), ground = DreamAir.ground();
        boolean by = near != null && near.music.length > 0 && DreamAir.closeness() > (near.round ? 0.05F : 0.6F);
        Place now = fight != null ? fight : by ? near : ground != null && ground.music.length > 0 ? ground : null;
        Random random = client.world.random;
        if (now != at && now != null && at != null && !now.round && !at.round && Arrays.equals(now.music, at.music)) {
            at = now;                                       // a room and what is before its door may share their music: it goes on, and so does a rest
        }
        if (now != at) {
            boolean sudden = fight != null || at != null && at.round;
            if (playing != null) {
                playing.leave(sudden ? 0.016F : 0.007F);
            }
            at = now;
            rest = now == null ? 160 : now.round ? 4 : 120 + random.nextInt(240);
        }
        if (playing != null) {
            if (playing.isDone() || playing.age > 60 && !client.getSoundManager().isPlaying(playing)) {
                boolean left = playing.isLeaving();
                playing = null;
                if (!left && at != null && !at.round) {
                    rest = at.restLeast + random.nextInt(Math.max(1, at.restMost - at.restLeast));
                }
            } else if (!playing.isLeaving() && at != null) {
                playing.want = at.musicLoud * (at == near ? DreamAir.closeness() : 1.0F);
            }
            return;
        }
        if (at == null || at.music.length == 0 || --rest > 0) {
            return;
        }
        SoundEvent piece = at.music[random.nextInt(at.music.length)];
        if (piece == last && at.music.length > 1) {
            piece = at.music[random.nextInt(at.music.length)];
        }
        if (piece == ModSounds.LULLABY && (com.windykindy49.dreamrift.client.ClientDream.sleepless > 0 || com.windykindy49.dreamrift.client.ClientDream.stranger)) {
            piece = ModSounds.LULLABY_BROKEN;           // somebody is about who ought not to be: the tune knows it before the sleeper does
        }
        last = piece;
        playing = new Line(at, piece, SoundCategory.MUSIC, at.round, at.round ? 0.03F : 0.02F);
        playing.want = at.musicLoud * (at == near ? DreamAir.closeness() : 1.0F);
        client.getSoundManager().play(playing);
    }

    private static Place fight(MinecraftClient client) {
        Box box = client.player.getBoundingBox();
        if (!client.world.getEntitiesByClass(NightTerrorEntity.class, box.expand(48.0), e -> e.isAlive() && !e.isAiDisabled()).isEmpty()) {
            return Places.TERROR;
        }
        if (!client.world.getEntitiesByClass(DreamEaterEntity.class, box.expand(96.0), e -> e.isAlive() && !e.isAiDisabled() && e.state() != DreamEaterEntity.ASLEEP).isEmpty()) {
            return Places.EATER;
        }
        return null;
    }
}
