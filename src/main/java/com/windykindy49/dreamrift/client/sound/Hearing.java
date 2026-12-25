package com.windykindy49.dreamrift.client.sound;

import com.windykindy49.dreamrift.Dreamrift;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/**
 * How one hears while one goes from waking into sleep and back. With the lids the hearing sinks as well: whatever sounds loses its heights, goes farther off and
 * runs a little slower, as if the pillow came up over one's ears; and it opens again with the eyes. This is done with the filters {@link DreamEcho} makes, and
 * where there are none, or the listener has turned them off, one hears as always.
 */
public final class Hearing {
    private static float deep;

    private Hearing() {
    }

    /** Once a tick: how far one has sunk, 0 to 1. */
    public static void sink(float to) {
        to = MathHelper.clamp(to, 0.0F, 1.0F);
        if (to != deep) {
            deep = to;
            if (DreamEcho.works()) {
                ((Ears)MinecraftClient.getInstance().getSoundManager()).dreamrift$sink(to);
            }
        }
    }

    public static float deep() {
        return DreamEcho.works() ? deep : 0.0F;
    }

    /** By how much a sound runs slower for one who has sunk so far. */
    public static float slow(float deep) {
        return 1.0F - 0.11F * deep;
    }

    /** What carries one over, the hum of the headboard and the sounds of falling asleep and waking, is not of the world that sinks. */
    public static boolean sinks(SoundInstance sound) {
        Identifier id = sound.getId();
        return !id.getNamespace().equals(Dreamrift.ID) || !id.getPath().startsWith("dream.fall_asleep") && !id.getPath().startsWith("dream.wake_") && !id.getPath().equals("block.headboard.hum");
    }

    private static int carried = -1;

    /**
     * One goes from one world into another, and the picture of the first stays before one's eyes for a while: so does what is heard of it. Called where the game would make everything silent at once.
     * From here on what sounded in the first world only sinks, whatever one's own hearing does.
     */
    public static void carry() {
        ((Carrier)MinecraftClient.getInstance().getSoundManager()).dreamrift$carry();
        carried = 0;
    }

    /** Once a tick, with whether the first world is to be heard still. (Never for longer than ten seconds.) */
    public static void carries(boolean still) {
        if (carried >= 0 && (!still || ++carried > 200)) {
            letGo();
        }
    }

    public static boolean carrying() {
        return carried >= 0;
    }

    public static void letGo() {
        if (carried >= 0) {
            carried = -1;
            ((Carrier)MinecraftClient.getInstance().getSoundManager()).dreamrift$letGo();
        }
    }

    /** What is sounded anew on the other side, and is not to be heard twice. */
    public static boolean again(SoundInstance sound) {
        return sound.getId().getNamespace().equals(Dreamrift.ID) && sound.getId().getPath().startsWith("dream.fall_asleep");
    }

    /** Whether this goes on into the other world as it is: the air of a place comes and goes by itself, and what carries one over sounds to its end. */
    public static boolean goesOn(SoundInstance sound) {
        return sound instanceof Line || !sinks(sound);
    }

    /** The air of a place one has left, that is still going down. */
    public static boolean fades(SoundInstance sound) {
        return sound instanceof Line line && line.isLeaving();
    }

    /** The system of sounds, as far as one who goes from world to world needs it. */
    public interface Carrier {
        void dreamrift$carry();

        void dreamrift$letGo();
    }

    /** Something that can be told how far the one who hears it has sunk: all that sounds, or one sound. */
    public interface Ears {
        void dreamrift$sink(float deep);
    }
}
