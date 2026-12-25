package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.hotel.block.HotelLamp;
import com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity;
import net.minecraft.block.BlockState;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;

/**
 * The tremble. Fright gathers in the hands: they shake, the step grows short, the edges of sight darken. It goes off by itself, slowly; by a fire,
 * under a blanket, over a cup of tea it goes off at once.
 */
public final class Tremble {
    /** What a cup of tea takes off, of a hundred. */
    public static float TEA = 30.0F;
    /** What a minute of quiet takes off anywhere, and what a minute takes off in a safe place, by a fire, and under a blanket. */
    public static float QUIET = 8.0F, SAFE = 120.0F, FIRE = 260.0F, BLANKET = 340.0F;
    /** From where on the hands shake a little, much, and badly. */
    public static final int LITTLE = 25, MUCH = 50, BADLY = 75;

    private Tremble() {
    }

    /** Something has frightened this guest. In the robe one is a quarter braver; and the server may have asked for a gentler hotel. */
    public static void fright(Lodger l, float by) {
        ServerPlayerEntity p = l.player();
        if (p == null || p.isCreative() || p.isSpectator()) {
            return;
        }
        float k = (Things.Worn.robed(p) ? 0.75F : 1.0F) * (Hotel.gentle() ? 0.5F : 1.0F);
        int before = step(l.tremble);
        l.tremble = Math.min(100.0F, l.tremble + by * k);
        l.calm = 0;
        if (step(l.tremble) > before) {
            p.playSound(HotelSounds.SHIVER, SoundCategory.AMBIENT, 0.6F, 1.0F);
            if (l.guest().meet("tremble")) {
                Hotel.learn(p, "hotel_tremble");
            }
        }
    }

    /** Something warm. */
    public static void soothe(PlayerEntity p, float by) {
        Lodger l = Stay.lodger(p);
        if (l != null) {
            l.tremble = Math.max(0.0F, l.tremble - by);
        }
    }

    static int step(float tremble) {
        return tremble >= BADLY ? 3 : tremble >= MUCH ? 2 : tremble >= LITTLE ? 1 : 0;
    }

    /** Whether a fire burns within three blocks of here. */
    static boolean byFire(ServerPlayerEntity p) {
        for (BlockPos b : BlockPos.iterate(p.getBlockPos().add(-3, -1, -3), p.getBlockPos().add(3, 1, 3))) {
            BlockState st = p.getWorld().getBlockState(b);
            if (st.isOf(HotelBlocks.HEARTH) && st.get(HotelLamp.LIT)) {
                return true;
            }
        }
        return false;
    }

    static void tick(Lodger l, ServerPlayerEntity p) {
        if (l.stay.ticks % 10 != 0) {
            return;
        }
        if (l.tremble > 0.0F) {
            float perMinute = QUIET;
            if (l.room != null && l.room.kind.safe()) {
                perMinute = SAFE;
            }
            if (byFire(p)) {
                perMinute = Math.max(perMinute, FIRE);
            }
            if (p.getVehicle() instanceof HotelSeatEntity seat && seat.blanket()) {
                perMinute = BLANKET;
            }
            l.tremble = Math.max(0.0F, l.tremble - perMinute / 120.0F);
        }
        int step = step(l.tremble);
        if (step > 0 && !com.windykindy49.dreamrift.bed.Badges.bold(p)) {
            p.addStatusEffect(new StatusEffectInstance(HotelEffects.TREMBLE, 30, step - 1, true, false, true));
        }
        int shown = Math.round(l.tremble);
        if (shown != l.shownTremble) {
            l.shownTremble = shown;
            HotelNet.tremble(p, shown);
        }
    }
}
