package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.quiet.entity.DawnChickEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;

/**
 * An egg that the First Cockerel has left behind. It has to be kept warm: by a fire near it, by two hands on it; and whoever is cold comes and wants it for himself, and the Sleepless knock at it till it cracks. In the morning
 * somebody comes out of it who is nowhere else to be found. If it has grown cold there, it lies here as it lay, and one may try again another night.
 */
public final class Egg extends Thing {
    /** What it loses in a second where nothing warms it, what it gains by a fire, and under two hands. */
    public static double COOLS = 0.30, WARMS = 0.55, HANDS = 1.6;
    /** How light it has to be about it for something to be near enough to warm it. */
    public static int NEAR = 11;
    /** What a cold gust takes, and cold water; and a crack in the shell. */
    public static double GUST = 6.0, WET = 6.0, CRACKED = 14.0;

    private int hands;
    private boolean warm;

    Egg(ServerWorld from, BlockPos home) {
        super(from, home);
    }

    static boolean is(BlockState s) {
        return s.isOf(QuietThings.EGG);
    }

    @Override
    Hours.Night night() {
        return Hours.Night.EGG;
    }

    @Override
    boolean still(ServerWorld from) {
        return !Ground.lies(from, this.home) || is(from.getBlockState(this.home));
    }

    @Override
    void declines(ServerWorld from, ServerPlayerEntity who) {
        from.playSound(null, this.home, QuietThings.EGG_PEEPS, SoundCategory.BLOCKS, 0.8F, 1.0F);
    }

    @Override
    void enter(ServerWorld into) {
        this.shows(into, WardEntity.EGG);
    }

    @Override
    Vec3d chest() {
        return this.shown.getPos().add(0.0, 0.8, 0.0);
    }

    @Override
    void bare(int by) {
        this.calm = 0;
        this.lose(this.hands > 0 ? GUST * 0.3 : GUST);
    }

    @Override
    public void struck() {
        this.calm = 0;
        this.lose(CRACKED);
        this.shown.stir();
        this.duty.world.playSound(null, this.duty.island.here, QuietThings.EGG_CRACKS, SoundCategory.BLOCKS, 0.9F, 0.95F + this.duty.world.random.nextFloat() * 0.1F);
    }

    @Override
    boolean splashed(Vec3d at) {
        if (at.squaredDistanceTo(this.shown.getPos()) > 1.7 * 1.7) {
            return false;
        }
        this.calm = 0;
        this.lose(WET);
        return true;
    }

    @Override
    void tended(ServerPlayerEntity by, int ticks) {
        this.hands = 8;
        this.shown.tend(2);
        if (!this.duty.pressed()) {
            this.lose(-HANDS / 20.0);
        }
        if (ticks % 90 == 40) {
            this.duty.world.playSound(null, this.duty.island.here, QuietThings.EGG_PEEPS, SoundCategory.BLOCKS, 0.5F, 0.95F + this.duty.world.random.nextFloat() * 0.15F);
        }
    }

    @Override
    void tick() {
        this.calm++;
        if (this.hands > 0) {
            this.hands--;
        } else {
            this.shown.tend(0);
        }
        BlockPos here = this.duty.island.here;
        if (this.duty.ticks % 20 == 0) {
            this.warm = this.duty.world.getLightLevel(LightType.BLOCK, here.up()) >= NEAR;
        }
        if (this.warm && this.calm > 60) {
            this.lose(-WARMS / 20.0);
        } else if (!this.warm) {
            this.lose(COOLS / 20.0);
        }
        this.shown.mood(this.warm || this.hands > 0 ? WardEntity.SLEEPS : WardEntity.WHIMPERS);
        this.shown.depth(this.left());
        // (towards morning it stirs more and more, whoever is in there)
        if (this.duty.world.random.nextInt(Math.max(30, 320 - this.duty.hour() * 36)) == 0) {
            this.shown.stir();
            this.duty.world.playSound(null, here, QuietThings.EGG_TAPS, SoundCategory.BLOCKS, 0.6F, 0.95F + this.duty.world.random.nextFloat() * 0.1F);
        }
    }

    @Override
    void leave(ServerWorld from, boolean well) {
        if (!well || !this.duty.won || !Ground.lies(from, this.home) || !is(from.getBlockState(this.home))) {
            return;
        }
        from.syncWorldEvent(2001, this.home, net.minecraft.block.Block.getRawIdFromState(from.getBlockState(this.home)));
        from.removeBlock(this.home, false);
        DawnChickEntity chick = QuietThings.CHICK.create(from);
        if (chick != null) {
            chick.refreshPositionAndAngles(this.home.getX() + 0.5, this.home.getY() + 0.05, this.home.getZ() + 0.5, from.random.nextFloat() * 360.0F, 0.0F);
            chick.hatches(this.whose());
            from.spawnEntity(chick);
        }
        from.playSound(null, this.home, QuietThings.HATCHES, SoundCategory.NEUTRAL, 1.0F, 1.0F);
        from.spawnParticles(QuietThings.MOON, this.home.getX() + 0.5, this.home.getY() + 0.5, this.home.getZ() + 0.5, 18, 0.25, 0.25, 0.25, 0.03);
    }
}
