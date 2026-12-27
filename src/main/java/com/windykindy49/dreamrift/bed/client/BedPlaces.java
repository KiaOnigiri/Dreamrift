package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.block.Fort;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.client.sound.DreamAir;
import com.windykindy49.dreamrift.client.sound.Place;
import com.windykindy49.dreamrift.client.sound.Place.Echo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

/**
 * What the child's room sounds of. In the evening there are two who talk behind the door, and a toy piano; in the dark there is the house, and what the house does by itself; and when the child is
 * afraid the dark is nearer. To one the size of a thumb the room answers like a church, only softer, for there is a carpet in it, and curtains. Under a blanket all of that is farther off, and under
 * the great bed it is heard as through a floor, and there is a wind. In the wood of coats there never was one.
 */
final class BedPlaces {
    private static final Echo LARGE = new Echo(2.0F, 0.40F, 0.18F, 0.20F, 0.70F, 0.035F, 0.96F, 0.05F), NEAR = new Echo(2.6F, 0.30F, 0.26F, 0.24F, 0.85F, 0.030F, 0.84F, 0.15F);
    static final Place EVENING = new Place("bed_evening").air(BedSounds.AIR_EVENING, 0.70F).far(BedSounds.EVENING_FAR, 240, 720).farAway(12.0, 18.0, false).music(700, 1800, BedSounds.MUSIC_EVENING).echo(LARGE),
        NIGHT = new Place("bed_night").air(BedSounds.AIR_NIGHT, 0.80F).far(BedSounds.NIGHT_FAR, 260, 820).farAway(11.0, 19.0, false).music(900, 2400, BedSounds.MUSIC_DARK).echo(LARGE),
        FEAR = new Place("bed_fear").air(BedSounds.AIR_FEAR, 0.80F).far(BedSounds.NIGHT_FAR, 160, 460).farAway(5.0, 11.0, true).quiet().echo(NEAR),
        /** With a music box playing somewhere in it: there is no other music then. */
        EVENING_BOX = new Place("bed_evening_box").air(BedSounds.AIR_EVENING, 0.45F).far(BedSounds.EVENING_FAR, 400, 1000).farAway(12.0, 18.0, false).quiet().echo(LARGE),
        NIGHT_BOX = new Place("bed_night_box").air(BedSounds.AIR_NIGHT, 0.55F).far(BedSounds.NIGHT_FAR, 400, 1100).farAway(11.0, 19.0, false).quiet().echo(LARGE),
        /** By day, or under the lamp: whatever is to be heard then is heard of itself. */
        LIGHT = new Place("bed_light").quiet().echo(LARGE),
        BLANKET = new Place("bed_blanket").air(BedSounds.AIR_BLANKET, 0.85F).quiet().echo(new Echo(0.4F, 0.25F, 0.14F, 0.50F, 0.40F, 0.004F, 0.58F, 0.0F)),
        UNDER = new Place("bed_under").air(BedSounds.AIR_UNDER, 0.85F).far(BedSounds.NIGHT_FAR, 300, 900).farAway(8.0, 14.0, true).quiet().echo(new Echo(1.2F, 0.25F, 0.28F, 0.50F, 0.80F, 0.012F, 0.62F, 0.10F));
    /** Behind the coats: wool on every side, and it takes in whatever one says. In the dark there is no music there, and what there is comes nearer. */
    static final Place WOOD = new Place("bed_wood").air(BedSounds.AIR_WOOD, 0.85F).far(BedSounds.WOOD_FAR, 200, 620).farAway(8.0, 18.0, true).music(300, 1600, BedSounds.MUSIC_WOOD).echo(new Echo(0.9F, 0.16F, 0.10F, 0.35F, 0.55F, 0.016F, 0.60F, 0.0F)),
        WOOD_NIGHT = new Place("bed_wood_night").air(BedSounds.AIR_WOOD, 0.95F).far(BedSounds.WOOD_FAR, 130, 420).farAway(5.0, 13.0, true).quiet().echo(new Echo(0.9F, 0.16F, 0.10F, 0.35F, 0.55F, 0.016F, 0.60F, 0.0F));
    /** With him who lives under the bed: the same tune three times, and it is less terrible each time, for so is he. */
    private static final Place[] BOGEY = {new Place("bed_bogey").air(BedSounds.AIR_FEAR, 0.70F).round(BedSounds.MUSIC_BOGEY, 0.80F).echo(NEAR), new Place("bed_bogey_large").round(BedSounds.MUSIC_BOGEY_LARGE, 0.75F).echo(LARGE),
        new Place("bed_bogey_small").round(BedSounds.MUSIC_BOGEY_SMALL, 0.75F).echo(LARGE)};
    /** In the room of another child: a smaller room, and it answers sooner. In the dark there is what it is afraid of; and where that is silence, there is nothing. */
    private static final Echo SMALL = new Echo(1.3F, 0.34F, 0.20F, 0.26F, 0.65F, 0.022F, 0.80F, 0.05F);
    static final Place OTHER = new Place("bed_other").air(BedSounds.AIR_OTHER, 0.70F).far(BedSounds.EVENING_FAR, 260, 760).farAway(10.0, 15.0, false).music(200, 1200, BedSounds.MUSIC_OTHER).echo(SMALL),
        OTHER_STORM = new Place("bed_other_storm").air(BedSounds.AIR_RAIN, 0.55F).music(300, 1600, BedSounds.MUSIC_OTHER).echo(SMALL);
    private static final Place[] DREADS = {new Place("bed_height").air(BedSounds.AIR_HEIGHT, 0.95F).quiet().echo(new Echo(3.4F, 0.34F, 0.30F, 0.16F, 0.75F, 0.060F, 1.05F, 0.10F)), new Place("bed_water").air(BedSounds.AIR_WATER, 0.85F).quiet().echo(new Echo(2.0F, 0.42F, 0.30F, 0.30F, 0.55F, 0.028F, 0.90F, 0.10F)),
        new Place("bed_storm").air(BedSounds.AIR_RAIN, 0.95F).quiet().echo(SMALL), new Place("bed_silence").air(BedSounds.AIR_NIGHT, 0.30F).quiet().echo(SMALL)};
    /** In a book: paper all round, and somebody who plays while it is read. */
    static final Place TALE = new Place("bed_tale").air(BedSounds.AIR_BLANKET, 0.35F).music(60, 900, BedSounds.MUSIC_BOOK).echo(new Echo(0.5F, 0.22F, 0.12F, 0.40F, 0.60F, 0.008F, 0.62F, 0.0F));
    /** The dark has come nearer; it goes back later than it came. */
    private static boolean afraid;

    private BedPlaces() {
    }

    static void init() {
        DreamAir.GUESTS.add(BedPlaces::here);
    }

    static Place here(MinecraftClient client) {
        if (client.player == null || !Night.in(client.world)) {
            afraid = false;
            return null;
        }
        if (Abroad.book()) {
            return TALE;
        }
        if (!Night.own()) {
            boolean rain = Abroad.storm();
            return Night.phase() == NightRun.Phase.EVENING ? rain ? OTHER_STORM : OTHER : Night.phase() == NightRun.Phase.DARK ? DREADS[Abroad.dread().ordinal()] : LIGHT;
        }
        float fear = Night.fear(0.0F);
        afraid = fear > (afraid ? 0.45F : 0.58F);
        com.windykindy49.dreamrift.bed.entity.BogeyEntity bogey = Night.phase() == NightRun.Phase.DARK ? com.windykindy49.dreamrift.bed.entity.BogeyEntity.here(client.world) : null;
        if (bogey != null && bogey.stage() < BOGEY.length) {
            return BOGEY[bogey.stage()];
        }
        if (Fort.over(client.world, client.player.getPos()) != null) {
            return BLANKET;
        }
        Vec3d at = Rooms.local(client.player.getPos());
        if (at.y < Room.BED_UNDER && at.x > Room.BED_X0 && at.x < Room.BED_X1 - 3 && at.z > Room.BED_Z0 + 3 && at.z < Room.BED_Z1) {
            return UNDER;
        }
        if (Shell.wood() > 0.6F) {
            return Night.phase() == NightRun.Phase.DARK ? WOOD_NIGHT : WOOD;
        }
        boolean box = client.world.getTime() - BedThings.MusicBoxEntity.heard < 60L;
        NightRun.Phase phase = Night.phase();
        return phase == NightRun.Phase.EVENING ? box ? EVENING_BOX : EVENING : phase != NightRun.Phase.DARK ? LIGHT : afraid ? FEAR : box ? NIGHT_BOX : NIGHT;
    }
}
