package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.RoomLight;
import com.windykindy49.dreamrift.bed.room.Strip;
import com.windykindy49.dreamrift.waking.client.LucidView;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.MathHelper;

/** The night of the room as one who is in it sees it. The server says twice a second how it stands; between two such words it goes on here by itself. */
public final class Night {
    private static final int SHUTS = 90;
    private static int plot, ticks, evening = 4800, darkness = 6000, dawnLong = 220, number = 1, lullaby, moon;
    private static NightRun.Phase phase = NightRun.Phase.EVENING;
    private static float fear, fearShown, fearWas, torch, torchWas, breath, breathWas;
    private static boolean known;
    private static final RoomLight LIGHT = new RoomLight();
    /** How long ago a car went by, in ticks; -1 for none. */
    static int car = -1;

    private Night() {
    }

    static void read(PacketByteBuf buf) {
        plot = buf.readVarInt();
        NightRun.Phase now = NightRun.Phase.values()[MathHelper.clamp(buf.readByte(), 0, NightRun.Phase.values().length - 1)];
        int at = buf.readVarInt();
        evening = Math.max(1, buf.readVarInt());
        darkness = Math.max(1, buf.readVarInt());
        dawnLong = Math.max(1, buf.readVarInt());
        number = buf.readByte();
        fear = buf.readFloat();
        lullaby = buf.readVarInt();
        moon = buf.readByte();
        // (a breath is not put right all at once: the blanket would jump)
        float off = (float)Math.IEEEremainder(buf.readFloat() - breath, 1.0);
        breath += known ? off * 0.35F : off;
        if (!known || now != phase || Math.abs(at - ticks) > 4) {
            ticks = at;
        }
        if (!known) {
            fearShown = fearWas = fear;
        }
        phase = now;
        known = true;
        int was = Abroad.kind(), kind = buf.readByte();
        Abroad.read(kind, buf);
        if (kind != was) {
            // (another place has another fear: it does not come over slowly from here to there)
            fearShown = fearWas = fear;
            ticks = at;
            car = -1;
        }
    }

    /** Whether one is in a room of one's own, or a friend's: and not in one of the other places. */
    static boolean own() {
        return Abroad.kind() == 0;
    }

    /** Where the light by the bed burns, in the measure of the room one is in. */
    static double[] lamp() {
        com.windykindy49.dreamrift.bed.room.Theme t = Abroad.theme();
        return t != null ? com.windykindy49.dreamrift.bed.room.Nursery.lamp(t) : new double[]{com.windykindy49.dreamrift.bed.room.Room.NIGHT_LIGHT[0] + 3.0, com.windykindy49.dreamrift.bed.room.Room.NIGHT_LIGHT[1], com.windykindy49.dreamrift.bed.room.Room.NIGHT_LIGHT[2]};
    }

    /** What a patch of the quilt over the sleeper is made of. */
    static String patch(int x, int z) {
        com.windykindy49.dreamrift.bed.room.Theme t = Abroad.theme();
        return t != null ? com.windykindy49.dreamrift.bed.room.Nursery.patch(t, x, z) : com.windykindy49.dreamrift.bed.room.Room.patch(x, z);
    }

    static void forget() {
        known = false;
        phase = NightRun.Phase.EVENING;
        ticks = 0;
        fear = fearShown = fearWas = 0.0F;
        car = -1;
        Abroad.forget();
    }

    static void tick(MinecraftClient client) {
        if (!in(client.world)) {
            if (known && client.world != null) {
                forget();
            }
            return;
        }
        // (in a lucid moment nothing moves but the dreamers: not the hands of the clock, nor the blanket over the sleeper)
        boolean still = LucidView.still();
        if (known && !still) {
            ticks++;
        }
        fearWas = fearShown;
        fearShown += (fear - fearShown) * 0.06F;
        breathWas = breath;
        breath += still ? 0.0F : 1.0F / (88.0F - 46.0F * fearShown / 100.0F);
        torchWas = torch;
        torch += ((client.player != null && Toys.Torch.shines(client.player) ? 1.0F : 0.0F) - torch) * 0.35F;
        if (car >= 0 && ++car > 130) {
            car = -1;
        }
    }

    /** Whether this world is that of the rooms. */
    public static boolean in(ClientWorld world) {
        return world != null && Rooms.is(world);
    }

    static boolean known() {
        return known;
    }

    static int plot() {
        return plot;
    }

    static int number() {
        return number;
    }

    /** Which face the moon of the waking world has tonight: 0 full, 4 none. */
    static int moon() {
        return moon;
    }

    static NightRun.Phase phase() {
        return phase;
    }

    static float ticks(float delta) {
        return ticks + delta;
    }

    static float fear(float delta) {
        return MathHelper.lerp(delta, fearWas, fearShown) / 100.0F;
    }

    static float torch(float delta) {
        return MathHelper.lerp(delta, torchWas, torch);
    }

    /** How full of air the sleeper is, 0 to 1: it comes in quicker than it goes out, and between two breaths there is a rest. */
    static float breath(float delta) {
        float t = MathHelper.lerp(delta, breathWas, breath);
        t -= MathHelper.floor(t);
        return t < 0.40F ? Look.ease(t / 0.40F) : t < 0.88F ? 1.0F - Look.ease((t - 0.40F) / 0.48F) : 0.0F;
    }

    /** How far the evening has gone, 0 to 1. */
    static float evening(float delta) {
        return phase == NightRun.Phase.EVENING ? MathHelper.clamp((ticks + delta) / evening, 0.0F, 1.0F) : 1.0F;
    }

    /** How far the dark has gone, 0 to 1. */
    static float darkness(float delta) {
        return phase == NightRun.Phase.EVENING ? 0.0F : phase == NightRun.Phase.DARK ? MathHelper.clamp((ticks + delta) / darkness, 0.0F, 1.0F) : 1.0F;
    }

    /** How dark it is, 0 to 1. */
    static float dark(float delta) {
        return switch (phase) {
            case EVENING -> 0.0F;
            case DARK -> MathHelper.clamp((ticks + delta) / SHUTS, 0.0F, 1.0F);
            default -> 1.0F;
        };
    }

    static float dawn(float delta) {
        return phase == NightRun.Phase.DAWN ? MathHelper.clamp((ticks + delta) / dawnLong, 0.0F, 1.0F) : 0.0F;
    }

    static float lamp(float delta) {
        // it flickers once as it comes on, as such lamps do
        float t = ticks + delta;
        return phase != NightRun.Phase.CRY ? 0.0F : t < 6.0F ? 0.0F : t < 9.0F ? 0.7F : t < 13.0F ? 0.15F : Math.min(1.0F, (t - 13.0F) / 5.0F + 0.5F);
    }

    /** How far open the door is, 0 to 1: the same as the server reckons it (see {@link NightRun#openAt}), by the lengths the server has sent. */
    static float open(float delta) {
        if (phase != NightRun.Phase.EVENING || !own()) {
            return 0.0F;
        }
        double t = ticks + delta;
        if (t < NightRun.OPENS) {
            double s = Math.max(0.0, t / NightRun.OPENS);
            return (float)(s * s * (3.0 - 2.0 * s));
        }
        return (float)Strip.open((t - NightRun.OPENS) / Math.max(1.0, evening - NightRun.OPENS));
    }

    static RoomLight light(float delta) {
        LIGHT.evening = evening(delta);
        LIGHT.dark = dark(delta);
        LIGHT.dawn = dawn(delta);
        LIGHT.lamp = lamp(delta);
        LIGHT.fear = fear(delta);
        LIGHT.torch = torch(delta);
        if (Abroad.book()) {
            // on a page it is as bright as where somebody reads
            LIGHT.evening = LIGHT.dark = LIGHT.dawn = LIGHT.fear = 0.0F;
            LIGHT.lamp = 1.0F;
        } else {
            LIGHT.lamp = Math.max(LIGHT.lamp, Abroad.flash(delta) * 0.92F);
        }
        return LIGHT;
    }

    private static final float[] RGB = new float[3];

    /** The colour of a pair of lights here and now, as the picture the game keeps of them wants it. */
    public static int colour(int block, int sky, float gamma, float delta) {
        light(delta).at(block, sky, gamma, RGB);
        return 0xFF000000 | (int)(RGB[2] * 255.0F) << 16 | (int)(RGB[1] * 255.0F) << 8 | (int)(RGB[0] * 255.0F);
    }
}
