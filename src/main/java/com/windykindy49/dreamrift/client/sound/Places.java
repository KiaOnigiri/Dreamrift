package com.windykindy49.dreamrift.client.sound;

import com.windykindy49.dreamrift.client.sound.Place.Echo;
import com.windykindy49.dreamrift.registry.ModSounds;

/** The places of the mod, and what each of them sounds of. */
public final class Places {
    // ---- one's own dream
    public static final Place DREAM = new Place("dream").air(ModSounds.DREAM_AMBIENT, 0.60F).far(ModSounds.DREAM_FAR, 500, 1500).farAway(10.0, 18.0, false)
        .music(700, 2200, ModSounds.MUSIC_DREAM, ModSounds.MUSIC_DREAM, ModSounds.MUSIC_DREAM, ModSounds.LULLABY).echo(new Echo(3.4F, 0.50F, 0.32F, 0.30F, 0.90F, 0.03F, 0.92F, 0.2F));
    public static final Place DREAM_STORM = new Place("dream_storm").air(ModSounds.AIR_DREAM_STORM, 0.75F).far(ModSounds.DREAM_FAR, 700, 1700).farAway(10.0, 18.0, false)
        .music(900, 2600, ModSounds.MUSIC_DREAM, ModSounds.LULLABY).echo(new Echo(2.6F, 0.45F, 0.28F, 0.25F, 0.80F, 0.02F, 0.80F, 0.2F));
    /** A dream within a dream: as from inside a shell. */
    public static final Place INNER = new Place("inner").air(ModSounds.AIR_INNER, 0.70F).far(ModSounds.DREAM_FAR, 500, 1300).farAway(8.0, 14.0, false)
        .music(900, 2400, ModSounds.MUSIC_DREAM).echo(new Echo(5.5F, 0.40F, 0.55F, 0.35F, 1.10F, 0.06F, 0.60F, 0.7F));
    public static final Place NIGHTMARE = new Place("nightmare").air(ModSounds.NIGHTMARE_LOOP, 0.80F).far(ModSounds.NIGHTMARE_FAR, 260, 800).farAway(4.0, 11.0, true)
        .music(500, 1500, ModSounds.MUSIC_NIGHTMARE, ModSounds.LULLABY_BROKEN).echo(new Echo(4.2F, 0.32F, 0.42F, 0.30F, 1.00F, 0.05F, 0.80F, 0.4F));

    // ---- under the altar
    public static final Place CRYPT = new Place("crypt").air(ModSounds.AIR_CRYPT, 0.75F).far(ModSounds.CRYPT_FAR, 260, 700).farAway(7.0, 15.0, false)
        .music(700, 1900, ModSounds.MUSIC_CRYPT).echo(new Echo(3.8F, 0.48F, 0.45F, 0.55F, 1.00F, 0.025F, 1.0F, 0.0F));
    public static final Place TERROR = new Place("terror").round(ModSounds.MUSIC_TERROR, 0.60F);

    // ---- the common plane
    private static final Echo OPEN = new Echo(4.6F, 0.40F, 0.30F, 0.10F, 0.90F, 0.09F, 0.40F, 0.3F);
    public static final Place PLANE = new Place("plane").air(ModSounds.PLANE_AMBIENT, 0.65F).far(ModSounds.PLANE_FAR, 600, 1800).farAway(12.0, 20.0, false)
        .music(1000, 3000, ModSounds.MUSIC_PLANE, ModSounds.MUSIC_PLANE, ModSounds.MUSIC_PLANE, ModSounds.PLANE_BELLS).echo(OPEN);
    public static final Place PLANE_STORM = new Place("plane_storm").air(ModSounds.AIR_STORM, 0.80F).far(ModSounds.PLANE_FAR, 700, 1800).farAway(12.0, 20.0, false)
        .music(1200, 3000, ModSounds.MUSIC_PLANE, ModSounds.PLANE_BELLS).echo(new Echo(3.2F, 0.35F, 0.26F, 0.08F, 0.80F, 0.06F, 0.34F, 0.3F));
    public static final Place UPPER = new Place("upper").air(ModSounds.AIR_UPPER, 0.75F).far(ModSounds.PLANE_FAR, 700, 2000).farAway(14.0, 22.0, false)
        .music(1200, 3200, ModSounds.MUSIC_UPPER, ModSounds.PLANE_BELLS).echo(new Echo(2.8F, 0.55F, 0.20F, 0.05F, 0.70F, 0.12F, 0.50F, 0.2F));
    public static final Place SOURCE = new Place("source").air(ModSounds.AIR_SOURCE, 0.80F).far(ModSounds.PLANE_FAR, 800, 2200).farAway(14.0, 22.0, false)
        .music(900, 2600, ModSounds.MUSIC_SOURCE).echo(new Echo(6.5F, 0.35F, 0.40F, 0.12F, 1.00F, 0.10F, 0.30F, 0.5F));
    public static final Place BELLY = new Place("belly").air(ModSounds.AIR_BELLY, 0.95F).echo(new Echo(1.3F, 0.20F, 0.60F, 0.80F, 1.00F, 0.008F, 0.30F, 0.1F));
    /** Behind the maw: the way through a nest, and the floor at the end of it. */
    public static final Place DEEP = new Place("deep_nest").air(ModSounds.AIR_NEST, 1.0F).far(ModSounds.NEST_FAR, 200, 560).farAway(8.0, 16.0, false)
        .music(400, 1200, ModSounds.MUSIC_NEST).echo(new Echo(3.6F, 0.38F, 0.50F, 0.50F, 1.00F, 0.02F, 0.40F, 0.2F));
    public static final Place EATER = new Place("eater").round(ModSounds.MUSIC_EATER, 0.60F);

    // ---- what lies on it: heard over the plane, the nearer the louder
    public static final Place STREAM = new Place("stream").air(ModSounds.AIR_STREAM, 0.40F);
    public static final Place GROVE = new Place("grove").air(ModSounds.AIR_GROVE, 0.70F);
    public static final Place RUIN = new Place("ruin").air(ModSounds.AIR_RUIN, 0.75F).echo(new Echo(2.4F, 0.50F, 0.34F, 0.40F, 0.80F, 0.02F, 0.45F, 0.1F));
    public static final Place LAKE = new Place("lake").air(ModSounds.AIR_LAKE, 0.70F).echo(new Echo(3.0F, 0.80F, 0.36F, 0.25F, 0.90F, 0.03F, 0.55F, 0.5F));
    public static final Place READING = new Place("reading").air(ModSounds.AIR_READING, 0.80F).echo(new Echo(0.7F, 0.45F, 0.26F, 0.50F, 0.60F, 0.006F, 0.60F, 0.0F));
    public static final Place MAZE = new Place("maze").air(ModSounds.AIR_MAZE, 0.90F).echo(new Echo(0.6F, 0.20F, 0.22F, 0.40F, 0.50F, 0.005F, 0.30F, 0.0F));
    public static final Place LIGHTHOUSE = new Place("lighthouse").air(ModSounds.AIR_LIGHTHOUSE, 0.75F);
    public static final Place SHOP = new Place("shop").air(ModSounds.AIR_SHOP, 0.80F);
    public static final Place FAIR = new Place("fair").air(ModSounds.AIR_FAIR, 0.85F).round(ModSounds.MUSIC_FAIR, 0.55F).echo(new Echo(1.4F, 0.60F, 0.20F, 0.25F, 0.60F, 0.02F, 0.75F, 0.0F));
    public static final Place FIRST = new Place("first").air(ModSounds.AIR_FIRST, 0.85F).music(300, 900, ModSounds.MUSIC_FIRST).echo(new Echo(3.0F, 0.60F, 0.26F, 0.15F, 0.80F, 0.04F, 0.70F, 0.1F));
    public static final Place NEST = new Place("nest").air(ModSounds.AIR_NEST, 0.90F).far(ModSounds.NEST_FAR, 260, 700).farAway(8.0, 16.0, false)
        .music(600, 1600, ModSounds.MUSIC_NEST).echo(new Echo(3.0F, 0.38F, 0.44F, 0.50F, 1.00F, 0.02F, 0.45F, 0.1F));

    /** The sleeper's sight has gone out into the waking world, and hears it as through water. */
    public static final Place GAZE = new Place("gaze").echo(new Echo(2.0F, 0.30F, 0.22F, 0.10F, 0.70F, 0.04F, 0.24F, 0.5F));

    private Places() {
    }
}
