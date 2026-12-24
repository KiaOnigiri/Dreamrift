package com.windykindy49.dreamrift.registry;

import net.minecraft.sound.BlockSoundGroup;

/** What the things of dreams sound of when one walks on them, strikes them, breaks them and puts them down. The names are those of tools/sound/blocks.py. */
public final class ModSoundGroups {
    /** The ground of the common plane: something between felt and stone. */
    public static final BlockSoundGroup DREAMSTONE = of("dreamstone", 1.0F, 1.0F);
    /** Wood that has been asleep for a long time. */
    public static final BlockSoundGroup DREAMWOOD = of("dreamwood", 1.0F, 1.0F);
    /** Cloud, wool of cloud, whatever gives under the foot. */
    public static final BlockSoundGroup CLOUD = of("cloud", 1.0F, 1.0F);
    /** Light dense enough to be stepped on. */
    public static final BlockSoundGroup LIGHT = of("light", 1.0F, 1.0F);
    public static final BlockSoundGroup CRYSTAL = of("crystal", 1.0F, 1.0F);
    /** Woven walls, knots, dolls of rag. */
    public static final BlockSoundGroup WEAVE = of("weave", 1.0F, 1.0F);
    public static final BlockSoundGroup BELLY = of("belly", 1.0F, 1.0F);
    public static final BlockSoundGroup BONE = of("bone", 1.0F, 1.0F);
    public static final BlockSoundGroup FOLIAGE = of("foliage", 1.0F, 1.0F);
    public static final BlockSoundGroup BRASS = of("brass", 1.0F, 1.0F);
    /** What a nightmare leaves behind. */
    public static final BlockSoundGroup ASH = of("ash", 1.0F, 1.0F);

    private ModSoundGroups() {
    }

    private static BlockSoundGroup of(String matter, float volume, float pitch) {
        String at = "block." + matter + ".";
        return new BlockSoundGroup(volume, pitch, ModSounds.add(at + "break"), ModSounds.add(at + "step"), ModSounds.add(at + "place"), ModSounds.add(at + "hit"), ModSounds.add(at + "fall"));
    }
}
