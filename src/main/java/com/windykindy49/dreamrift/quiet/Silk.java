package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.entity.DreamMothEntity;
import com.windykindy49.dreamrift.quiet.entity.MoonMothEntity;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import com.windykindy49.dreamrift.registry.ModEntities;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;

/** A cocoon. Whoever is in it has till morning to become what they are to be, and every hour of it is needed: opened too early, what comes out is what went in. It wants it dark; and every hole in it can be spun over again. */
public final class Silk extends Thing {
    /** What a second of light costs it, and from how much light on; what comes back in a second under two hands; and what a gust, a drop, and a blow cost. */
    public static double LIT = 0.7, SPUN = 1.6, SWINGS = 6.0, WET = 3.0, TORN = 9.0;
    public static int LIGHT = 8;
    private int hands;
    private boolean bright;

    Silk(ServerWorld from, BlockPos home) {
        super(from, home);
    }

    static boolean is(BlockState s) {
        return s.isOf(QuietMore.COCOON);
    }

    @Override
    int stage() {
        return 3;
    }

    @Override
    Hours.Night night() {
        return Hours.Night.SILK;
    }

    @Override
    boolean still(ServerWorld from) {
        return !Ground.lies(from, this.home) || is(from.getBlockState(this.home));
    }

    @Override
    void declines(ServerWorld from, ServerPlayerEntity who) {
        from.playSound(null, this.home, QuietMore.COCOON_STIRS, SoundCategory.BLOCKS, 1.0F, 0.8F);
    }

    @Override
    void enter(ServerWorld into) {
        this.shows(into, WardEntity.COCOON);
    }

    @Override
    Vec3d chest() {
        return this.shown.getPos().add(0.0, 0.75, 0.0);
    }

    private void torn(double much) {
        this.calm = 0;
        this.lose(much);
        this.shown.stir();
        this.duty.world.playSound(null, this.duty.island.here, QuietMore.COCOON_TEARS, SoundCategory.BLOCKS, 0.7F, 0.95F + this.duty.world.random.nextFloat() * 0.1F);
    }

    @Override
    void bare(int by) {
        this.torn(this.hands > 0 ? SWINGS * 0.3 : SWINGS);
    }

    @Override
    public void struck() {
        this.torn(TORN);
    }

    @Override
    boolean splashed(Vec3d at) {
        if (at.squaredDistanceTo(this.shown.getPos()) > 1.7 * 1.7) {
            return false;
        }
        this.torn(WET);
        return true;
    }

    /** Thread by thread. */
    @Override
    void tended(ServerPlayerEntity by, int ticks) {
        this.hands = 8;
        this.shown.tend(2);
        if (!this.duty.pressed()) {
            this.lose(-SPUN / 20.0);
        }
        if (ticks % 24 == 4) {
            this.duty.world.playSound(null, this.duty.island.here, QuietMore.COCOON_SPUN, SoundCategory.BLOCKS, 0.6F, 0.95F + this.duty.world.random.nextFloat() * 0.1F);
        }
    }

    @Override
    void tick() {
        this.calm++;
        BlockPos here = this.duty.island.here;
        if (this.hands > 0) {
            this.hands--;
        } else {
            this.shown.tend(0);
        }
        if (this.duty.ticks % 20 == 0) {
            int light = 0;
            for (BlockPos p : new BlockPos[]{here.north(), here.south(), here.west(), here.east(), here.down()}) {
                light = Math.max(light, this.duty.world.getLightLevel(LightType.BLOCK, p));
            }
            this.bright = light >= LIGHT;
        }
        if (this.bright && this.hands == 0) {
            this.lose(LIT / 20.0);
        }
        this.shown.mood(this.bright ? WardEntity.WHIMPERS : WardEntity.SLEEPS);
        this.shown.depth(this.left());
        // (and towards morning there is more and more life in it)
        if (this.duty.world.random.nextInt(Math.max(30, 330 - this.duty.hour() * 38)) == 0) {
            this.shown.stir();
            this.duty.world.playSound(null, here, QuietMore.COCOON_STIRS, SoundCategory.BLOCKS, 0.6F, 0.95F + this.duty.world.random.nextFloat() * 0.1F);
        }
    }

    @Override
    void leave(ServerWorld from, boolean well) {
        if (!Ground.lies(from, this.home) || !is(from.getBlockState(this.home)) || well && !this.duty.won) {
            return;
        }
        double x = this.home.getX() + 0.5, y = this.home.getY() + 0.3, z = this.home.getZ() + 0.5;
        from.syncWorldEvent(2001, this.home, Block.getRawIdFromState(from.getBlockState(this.home)));
        from.removeBlock(this.home, false);
        if (this.duty.won) {
            MoonMothEntity moth = QuietMore.MOON_MOTH.create(from);
            if (moth != null) {
                moth.refreshPositionAndAngles(x, y, z, from.random.nextFloat() * 360.0F, 0.0F);
                moth.hatches(this.whose());
                from.spawnEntity(moth);
            }
            from.playSound(null, this.home, QuietMore.COCOON_OPENS, SoundCategory.NEUTRAL, 1.0F, 1.0F);
            from.spawnParticles(QuietThings.MOON, x, y + 0.3, z, 24, 0.3, 0.3, 0.3, 0.03);
        } else {
            // it has come out too early, and is what it was
            DreamMothEntity moth = ModEntities.DREAM_MOTH.create(from);
            if (moth != null) {
                moth.refreshPositionAndAngles(x, y, z, from.random.nextFloat() * 360.0F, 0.0F);
                from.spawnEntity(moth);
            }
            Block.dropStack(from, this.home, new ItemStack(Items.STRING, 2));
            from.playSound(null, this.home, QuietMore.COCOON_TEARS, SoundCategory.NEUTRAL, 1.0F, 0.8F);
        }
    }
}
