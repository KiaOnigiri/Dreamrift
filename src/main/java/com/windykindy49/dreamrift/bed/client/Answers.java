package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.block.Fort;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.client.sound.DreamAir;
import com.windykindy49.dreamrift.client.sound.Place;
import com.windykindy49.dreamrift.client.sound.Place.Echo;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

/**
 * How the room answers to what sounds in it: to one the size of a thumb it is as large as a church, only softer, with a carpet and curtains
 * in it. Under a blanket everything outside is farther off, and under the great bed one hears it as through a floor. The game's own
 * music is not heard here: there is the music box.
 */
final class Answers {
    static final Place ROOM = new Place("bed_room").echo(new Echo(2.0F, 0.40F, 0.18F, 0.20F, 0.70F, 0.035F, 0.96F, 0.05F)),
        BLANKET = new Place("bed_blanket").echo(new Echo(0.4F, 0.25F, 0.14F, 0.50F, 0.40F, 0.004F, 0.58F, 0.0F)),
        UNDER = new Place("bed_under").echo(new Echo(1.2F, 0.25F, 0.28F, 0.50F, 0.80F, 0.012F, 0.62F, 0.10F));

    private Answers() {
    }

    static void init() {
        DreamAir.GUESTS.add(Answers::here);
    }

    static Place here(MinecraftClient client) {
        if (client.player == null || !Night.in(client.world)) {
            return null;
        }
        if (Fort.over(client.world, client.player.getPos()) != null) {
            return BLANKET;
        }
        Vec3d at = Rooms.local(client.player.getPos());
        return at.y < Room.BED_UNDER && at.x > Room.BED_X0 && at.x < Room.BED_X1 - 3 && at.z > Room.BED_Z0 + 3 && at.z < Room.BED_Z1 ? UNDER : ROOM;
    }
}
