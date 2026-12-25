package com.windykindy49.dreamrift.bed.room;

/**
 * What light does in the room. The game keeps two lights for every spot, that of the sky and that of lamps, and asks for the colour of each
 * pair of them. The ceiling of the room lets the light of the sky through, so here that light is the air of the room itself: full in the
 * open, less and less under the furniture, none far under the bed. How bright that air is and of what colour changes as the evening goes
 * into night and the night into morning, and with the fear of the child.
 */
public final class RoomLight {
    /** The time of the room as the eye takes it: how far the evening has gone, how dark it is, how far the morning has come, how afraid the child is; each 0 to 1. */
    public float evening, dark, dawn, fear;
    /** The lamp under the ceiling has been lit: the child has woken. */
    public float lamp;
    /** One has a torch on in one's own hand: what is quite dark is a little less so, or its light would have nothing to fall on. */
    public float torch;

    private static final float[] EVENING = {1.00F, 0.88F, 0.70F}, EVENING_SHADE = {0.34F, 0.25F, 0.27F}, LATE = {0.80F, 0.60F, 0.50F}, LATE_SHADE = {0.17F, 0.12F, 0.19F},
        NIGHT = {0.19F, 0.25F, 0.45F}, NIGHT_SHADE = {0.012F, 0.012F, 0.035F}, FEAR = {0.085F, 0.12F, 0.20F}, FEAR_SHADE = {0.004F, 0.004F, 0.012F},
        TORCH_SHADE = {0.085F, 0.08F, 0.085F}, DAWN = {1.00F, 0.84F, 0.78F}, DAWN_SHADE = {0.30F, 0.24F, 0.34F}, LAMP = {1.00F, 0.96F, 0.88F}, LAMP_SHADE = {0.45F, 0.42F, 0.44F};

    private static float mix(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static float smooth(float t) {
        t = Math.max(0.0F, Math.min(1.0F, t));
        return t * t * (3.0F - 2.0F * t);
    }

    /** The colour of a pair of lights, each 0 to 15, into {@code out}: red, green, blue, each 0 to 1. {@code gamma} is the brightness the player has set, 0 to 1. */
    public void at(int block, int sky, float gamma, float[] out) {
        float s = sky / 15.0F, open = (float)Math.pow(s, 1.35);
        float late = smooth(this.evening), d = smooth(this.dark), m = smooth(this.dawn), f = smooth(this.fear) * d;
        // a lamp: warm, strong near it, soon gone; the more afraid the child, the less far it reaches
        float b = block / 15.0F, near = (float)Math.pow(b, mix(1.25F, 2.0F, Math.max(d * 0.28F, f)));
        float[] glow = {near * 1.02F, near * mix(0.86F, 0.80F, d), near * mix(0.66F, 0.52F, d)};
        for (int i = 0; i < 3; i++) {
            float air = mix(mix(EVENING_SHADE[i], LATE_SHADE[i], late), mix(EVENING[i], LATE[i], late), open);
            float shade = Math.max(mix(NIGHT_SHADE[i], FEAR_SHADE[i], f), TORCH_SHADE[i] * this.torch);
            float night = mix(shade, mix(NIGHT[i], FEAR[i], f), open);
            float v = mix(air, night, d);
            v = mix(v, mix(DAWN_SHADE[i], DAWN[i], open), m);
            v = mix(v, mix(LAMP_SHADE[i], LAMP[i], open), this.lamp);
            float g = Math.min(1.0F, glow[i]);
            v = 1.0F - (1.0F - v) * (1.0F - g);
            float bright = 1.0F - (1.0F - v) * (1.0F - v);
            out[i] = Math.max(0.0F, Math.min(1.0F, mix(v, bright, gamma * 0.35F)));
        }
    }
}
