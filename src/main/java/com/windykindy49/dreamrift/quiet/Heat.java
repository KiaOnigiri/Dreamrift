package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.forge.ForgeBlock;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * The oniric forge, with something laid on it that is to be made. It does its work while whoever owns it sleeps; whoever keeps its fire up through a whole night instead has it done all the same, and something into the bargain.
 * Of itself it grows cold. There are bellows to it; and whatever is carried off from it can be carried back.
 */
public final class Heat extends Thing {
    /** What of its heat goes in a second by itself, and what comes with a second of the bellows; and what a gust of wind does it good. */
    public static double COOLS = 0.5, BLOWN = 2.4, FANNED = 5.0;
    /** What goes with every pair of tongs, and with a drop of water. */
    public static double LOAD = 9.0, WET = 7.0;
    private ItemStack thing = ItemStack.EMPTY;
    private int hands;

    Heat(ServerWorld from, BlockPos home) {
        super(from, home);
        if (from.getBlockEntity(home) instanceof ForgeBlock.Entity forge) {
            this.thing = forge.getStack(ForgeBlock.THING).copy();
        }
    }

    /** Whether there is a forge that waits for this one's sleep, and for nothing else; or one whose fire somebody keeps up already, whoever it belongs to: there is room for four. */
    static boolean is(ServerWorld world, BlockPos at, BlockState s, ServerPlayerEntity who) {
        return s.getBlock() instanceof ForgeBlock && s.get(ForgeBlock.PRIMED) && world.getBlockEntity(at) instanceof ForgeBlock.Entity forge && forge.status(Duty.kept(id(world, at)) ? null : who) == ForgeBlock.READY;
    }

    @Override
    int stage() {
        return 2;
    }

    @Override
    Hours.Night night() {
        return Hours.Night.FORGE;
    }

    @Override
    boolean still(ServerWorld from) {
        return !Ground.lies(from, this.home) || from.getBlockEntity(this.home) instanceof ForgeBlock.Entity forge && forge.status(null) == ForgeBlock.READY;
    }

    /** It goes out for a moment, and lights up again. */
    @Override
    void declines(ServerWorld from, ServerPlayerEntity who) {
        from.playSound(null, this.home, QuietThings.HISSES, SoundCategory.BLOCKS, 0.7F, 0.8F);
        from.spawnParticles(ParticleTypes.SMOKE, this.home.getX() + 0.5, this.home.getY() + 1.1, this.home.getZ() + 0.5, 10, 0.2, 0.05, 0.2, 0.01);
    }

    @Override
    NbtCompound looks() {
        NbtCompound n = super.looks();
        n.put("thing", this.thing.writeNbt(new NbtCompound()));
        return n;
    }

    @Override
    void enter(ServerWorld into) {
        this.shows(into, WardEntity.FORGE);
        this.shines();
    }

    @Override
    Vec3d chest() {
        return this.shown.getPos().add(0.0, 1.05, 0.0);
    }

    private void sound(net.minecraft.sound.SoundEvent sound, float loud) {
        this.duty.world.playSound(null, this.duty.island.here, sound, SoundCategory.BLOCKS, loud, 0.95F + this.duty.world.random.nextFloat() * 0.1F);
    }

    /** (A coal that is blown upon glows the more.) */
    @Override
    void bare(int by) {
        this.lose(-FANNED);
        this.shown.stir();
        this.sound(QuietMore.FORGE_FLARES, 0.9F);
    }

    @Override
    public void struck() {
        this.shown.stir();
    }

    @Override
    boolean splashed(Vec3d at) {
        if (at.squaredDistanceTo(this.shown.getPos()) > 2.0 * 2.0) {
            return false;
        }
        this.calm = 0;
        this.lose(WET);
        this.sound(QuietThings.HISSES, 1.0F);
        this.duty.world.spawnParticles(ParticleTypes.CLOUD, at.x, at.y + 0.8, at.z, 9, 0.2, 0.15, 0.2, 0.01);
        return true;
    }

    @Override
    ItemStack scooped() {
        if (this.has < 4.0F) {
            return ItemStack.EMPTY;
        }
        this.calm = 0;
        this.lose(LOAD);
        this.shown.stir();
        return new ItemStack(QuietMore.EMBER);
    }

    @Override
    Item tool(boolean full) {
        return full ? QuietMore.TONGS_FULL : QuietMore.TONGS;
    }

    @Override
    void tended(ServerPlayerEntity by, int ticks) {
        this.hands = 8;
        this.shown.tend(2);
        if (this.duty.pressed()) {
            return;
        }
        if (this.returns(by, QuietMore.EMBER, ticks, LOAD)) {
            this.shown.stir();
            this.sound(QuietMore.EMBER_BACK, 0.9F);
            return;
        }
        this.lose(-BLOWN / 20.0);
        if (ticks % 26 == 3) {
            this.sound(QuietMore.BELLOWS, 0.8F);
        }
    }

    @Override
    void tick() {
        this.calm++;
        if (this.hands > 0) {
            this.hands--;
        } else {
            this.shown.tend(0);
            this.lose(COOLS / 20.0);
        }
        if (this.duty.ticks % 10 == 0) {
            this.shines();
        }
        this.shown.depth(this.left());
    }

    /** In the morning it is done, as if whoever owns it had slept there; and one thing besides is in it that nobody has laid there. */
    @Override
    void leave(ServerWorld from, boolean well) {
        if (this.duty.won && Ground.lies(from, this.home) && from.getBlockEntity(this.home) instanceof ForgeBlock.Entity forge && forge.owner != null
            && from.getServer().getPlayerManager().getPlayer(forge.owner) != null) {
            forge.watched(from.getServer().getPlayerManager().getPlayer(forge.owner));
        } else if (!well) {
            this.declines(from, null);
        }
    }
}
