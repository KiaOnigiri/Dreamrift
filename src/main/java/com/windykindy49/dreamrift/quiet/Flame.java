package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.quiet.block.UnfadingCandleBlock;
import com.windykindy49.dreamrift.quiet.block.VigilBlock;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.CandleBlock;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * A candle that is to burn till morning. It minds no noise, but it can be blown out: every gust bends the flame down, unless somebody holds their hands about it. Once an hour its wick wants trimming, or it
 * smokes and burns low. One that has burnt through a whole night by which somebody has sat never goes out any more.
 */
public final class Flame extends Thing {
    /** What a gust takes, and what is left of a gust behind two hands; what a drop of water does, and a loud bang. */
    public static double GUST = 11.0, BEHIND_HANDS = 1.2, WET = 8.0, BANG = 14.0;
    /** What comes back in a second by itself, and behind two hands; and what a wick that is too long costs. */
    public static double MENDS = 0.5, SHIELDED = 1.6, SMOKES = 0.35;
    /** For how long one is busy with the wick, and what that gives. */
    public static int TRIMS = 26;
    public static double TRIMMED = 7.0;

    private int wick, trim, cupped;

    Flame(ServerWorld from, BlockPos home) {
        super(from, home);
    }

    static boolean is(BlockState s) {
        return s.getBlock() instanceof CandleBlock && s.get(CandleBlock.LIT) && !s.get(CandleBlock.WATERLOGGED);
    }

    @Override
    Hours.Night night() {
        return Hours.Night.CANDLE;
    }

    @Override
    boolean still(ServerWorld from) {
        return !Ground.lies(from, this.home) || is(from.getBlockState(this.home));
    }

    /** It crackles, and draws itself in. */
    @Override
    void declines(ServerWorld from, ServerPlayerEntity who) {
        from.playSound(null, this.home, QuietThings.SPUTTERS, SoundCategory.BLOCKS, 0.9F, 1.0F);
        from.spawnParticles(ParticleTypes.SMOKE, this.home.getX() + 0.5, this.home.getY() + 0.6, this.home.getZ() + 0.5, 6, 0.03, 0.05, 0.03, 0.01);
    }

    @Override
    void enter(ServerWorld into) {
        this.shows(into, WardEntity.CANDLE);
        this.light();
    }

    @Override
    Vec3d chest() {
        return this.shown.getPos().add(0.0, 0.34, 0.0);
    }

    /** As it burns, so light it is about it. */
    private void light() {
        BlockPos here = this.duty.island.here;
        BlockState s = this.duty.world.getBlockState(here);
        int now = this.has > 60.0F ? 3 : this.has > 34.0F ? 2 : this.has > 12.0F ? 1 : 0;
        if (s.isOf(QuietThings.VIGIL) && s.get(VigilBlock.BRIGHT) != now) {
            this.duty.world.setBlockState(here, s.with(VigilBlock.BRIGHT, now));
        }
    }

    @Override
    void hears(float loud, Vec3d at) {
        if (loud >= 20.0F) {
            this.lose(BANG);
            this.shown.stir();
        }
    }

    /** A gust goes over it. */
    @Override
    void bare(int by) {
        this.calm = 0;
        this.lose(this.cupped > 0 ? BEHIND_HANDS : GUST);
        this.shown.stir();
        this.duty.world.playSound(null, this.duty.island.here, QuietThings.SPUTTERS, SoundCategory.BLOCKS, this.cupped > 0 ? 0.4F : 0.9F, 0.95F + this.duty.world.random.nextFloat() * 0.1F);
    }

    @Override
    public void struck() {
        this.bare(1);
    }

    @Override
    boolean splashed(Vec3d at) {
        if (at.squaredDistanceTo(this.shown.getPos()) > 1.7 * 1.7) {
            return false;
        }
        this.calm = 0;
        this.lose(this.cupped > 0 ? WET * 0.4 : WET);
        this.shown.stir();
        this.duty.world.playSound(null, this.duty.island.here, QuietThings.HISSES, SoundCategory.BLOCKS, 0.8F, 0.95F + this.duty.world.random.nextFloat() * 0.1F);
        this.duty.world.spawnParticles(ParticleTypes.CLOUD, at.x, at.y + 0.3, at.z, 5, 0.12, 0.1, 0.12, 0.01);
        return true;
    }

    @Override
    void tended(ServerPlayerEntity by, int ticks) {
        this.cupped = 8;
        if (this.duty.pressed()) {
            return;
        }
        if (this.wick > 0) {
            this.shown.tend(1);
            if (this.trim == 0) {
                this.duty.world.playSound(null, this.duty.island.here, QuietThings.TRIMS, SoundCategory.PLAYERS, 0.7F, 1.0F);
            }
            if (++this.trim >= TRIMS) {
                this.trim = 0;
                this.wick = 0;
                this.lose(-TRIMMED);
            }
            return;
        }
        this.trim = 0;
        this.shown.tend(2);
        this.lose(-SHIELDED / 20.0);
    }

    @Override
    void tick() {
        this.calm++;
        if (this.duty.strikes(20)) {
            this.wick = Math.min(3, this.wick + 1);
        }
        if (this.cupped > 0) {
            this.cupped--;
        } else {
            this.shown.tend(0);
        }
        if (this.calm > 90 && !this.duty.pressed() && this.wick < 2) {
            this.lose(-MENDS / 20.0 * (this.wick == 0 ? 1.0 : 0.4));
        }
        if (this.wick >= 2) {
            this.lose(SMOKES / 20.0 * (this.wick - 1));
        }
        if (this.duty.ticks % 10 == 0) {
            this.light();
        }
        this.shown.depth(this.left());
        this.shown.cover(this.wick);
    }

    /** In the morning it burns with another flame, and that one nobody puts out. If it has been blown out there, it is out here as well: it can be lit again. */
    @Override
    void leave(ServerWorld from, boolean well) {
        if (!Ground.lies(from, this.home)) {
            return;
        }
        BlockState now = from.getBlockState(this.home);
        if (!is(now)) {
            return;
        }
        if (well && this.duty.well) {
            from.setBlockState(this.home, UnfadingCandleBlock.of(now));
            from.playSound(null, this.home, QuietThings.STEADIES, SoundCategory.BLOCKS, 1.0F, 1.0F);
            from.spawnParticles(QuietThings.MOON, this.home.getX() + 0.5, this.home.getY() + 0.6, this.home.getZ() + 0.5, 14, 0.2, 0.2, 0.2, 0.02);
        } else if (!well) {
            CandleBlock.extinguish(null, now, from, this.home);
        }
    }
}
