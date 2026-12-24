package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.core.Dreamer;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

/**
 * «Under the bed»: a chapter to one side of the way. Under one's bed, once a nightmare has been answered, there is light; whoever crawls
 * in after it comes out in the room they were small in, and is as small there as a thumb. The one who sleeps in the great bed is they
 * themselves, long ago, and somebody has to see to it that they sleep till morning.
 *
 * <p>Nothing of it ever begins of itself: one goes in by crawling under the bed, each time.
 */
public final class Bed {
    /** 1: the chapter is there; 0: it is not, no light comes from under any bed. */
    public static int OPEN = 1;

    private Bed() {
    }

    public static void init() {
        BedSounds.init();
        BedBlocks.init();
        com.windykindy49.dreamrift.bed.draw.Scribbles.init();
        com.windykindy49.dreamrift.bed.draw.Holes.init();
        Doors.init();
        Badges.init();
        BedEntities.init();
        BedItems.init();
        Registry.register(Registries.CHUNK_GENERATOR, Dreamrift.id("bed_room"), RoomChunkGenerator.CODEC);
        BedNet.initServer();
        Rooms.init();
    }

    /** Whether light comes from under this dreamer's bed: a nightmare has been answered, and the keeper of the server has not shut the chapter. */
    public static boolean open(Dreamer d) {
        return OPEN > 0 && d.count("nightmares_solved") > 0;
    }

    /** How many nights this dreamer has watched through till morning. */
    public static int nights(Dreamer d) {
        return d.count("bed_nights");
    }
}
