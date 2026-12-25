package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.core.Dreamer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;

/**
 * «Under the bed»: a chapter to one side of the way. Under one's bed, once a nightmare has been answered, there is light; whoever crawls
 * in after it comes out in the room they were small in, and is as small there as a thumb. The one who sleeps in the great bed is they
 * themselves, long ago, and somebody has to see to it that they sleep till morning.
 *
 * <p>Nothing of it ever begins of itself: one goes in by crawling under the bed, each time.
 */
public final class Bed {
    /** 1: the chapter is there; 0: it is not, no light comes from under any bed. (Kept with the other switches of a server: core/Rules, "under_the_bed".) */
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
        com.windykindy49.dreamrift.bed.item.Small.init();
        BedEntities.init();
        BedItems.init();
        Registry.register(Registries.CHUNK_GENERATOR, Dreamrift.id("bed_room"), RoomChunkGenerator.CODEC);
        BedNet.initServer();
        Rooms.init();
        CommandRegistrationCallback.EVENT.register((dispatcher, access, env) -> {
            var bed = CommandManager.literal("bed").requires(s -> s.hasPermissionLevel(2)).executes(c -> {
                c.getSource().sendFeedback(() -> Text.translatable(OPEN > 0 ? "command.dreamrift.bed.on" : "command.dreamrift.bed.off"), false);
                return OPEN;
            });
            for (boolean on : new boolean[]{true, false}) {
                bed.then(CommandManager.literal(on ? "on" : "off").executes(c -> {
                    OPEN = on ? 1 : 0;
                    com.windykindy49.dreamrift.core.Rules.save();
                    c.getSource().sendFeedback(() -> Text.translatable(on ? "command.dreamrift.bed.on" : "command.dreamrift.bed.off"), true);
                    return 1;
                }));
            }
            dispatcher.register(CommandManager.literal("dreamrift").then(bed));
        });
    }

    /** Whether light comes from under this dreamer's bed: a nightmare has been answered, and the keeper of the server has not shut the chapter. */
    public static boolean open(Dreamer d) {
        return OPEN > 0 && d.count("nightmares_solved") > 0;
    }

    /** How many nights this dreamer has watched through till morning. */
    public static int nights(Dreamer d) {
        return d.count("bed_nights");
    }

    /** How many of the nights that have something of their own this dreamer has lived through. (Whoever had watched through more nights than there was anything told of, in an earlier state of the mod, goes on from the third.) */
    public static int story(Dreamer d) {
        return d.memory.contains("bed_story") ? d.memory.getInt("bed_story") : Math.min(3, nights(d));
    }

    /** One more of them. Gives which it was, or 0 when there is none left. */
    static int lived(Dreamer d) {
        int n = story(d);
        d.bump("bed_nights", 1);
        if (n >= com.windykindy49.dreamrift.bed.night.NightRun.TOLD) {
            return 0;
        }
        d.memory.putInt("bed_story", n + 1);
        return n + 1;
    }
}
