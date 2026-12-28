package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import java.util.UUID;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Whoever, or whatever, is watched over: somebody who sleeps, or a thing that needs a quiet night. It says what it is that can be lost, how it is lost, and what may be done for it.
 */
public abstract class Ward {
    /** How far from a chair it may lie, in blocks. */
    public static int BY = 3;

    final UUID id;
    final RegistryKey<World> from;
    /** Where it lies in the waking world. */
    final BlockPos home;
    /** What of it is to be seen on the island. */
    WardEntity shown;
    Duty duty;
    /** What it is called in the book of watches. */
    net.minecraft.text.Text name = net.minecraft.text.Text.empty();

    Ward(UUID id, ServerWorld from, BlockPos home) {
        this.id = id;
        this.from = from.getRegistryKey();
        this.home = home.toImmutable();
    }

    /** Whom, or what, somebody on this chair would watch over: whoever sleeps nearest by, and if nobody does, a thing that needs a quiet night; an egg that lies nearer than they goes before them, and anything nearer before somebody of iron who is up and about. Null if there is nothing. */
    static Ward by(ServerWorld world, BlockPos chair, ServerPlayerEntity who) {
        Sleeper sleeps = Sleeper.by(world, chair, who);
        Thing lies = Thing.by(world, chair, who);
        // (somebody of iron who only comes by on his rounds is no reason not to sit by what the chair has been set down for)
        boolean before = sleeps != null && lies != null && (lies instanceof Egg || sleeps.kind == Sleeper.Kind.GOLEM && !Duty.kept(sleeps.id)) && lies.home.getSquaredDistance(chair) < sleeps.home.getSquaredDistance(chair);
        Ward first = sleeps == null || before ? lies : sleeps;
        if (first != null) {
            return first;
        }
        // (and under a shrieker that calls him sleeps he who hears everything)
        Below below = Below.by(world, chair, who);
        if (below != null) {
            return below;
        }
        // (and where there is nobody and nothing else, oneself; or whoever watches over themselves there already)
        Ward own = Sleeper.own(world, chair, who);
        return own != null ? own : Duty.own(world, chair);
    }

    /** Whether there is no morning to it: hour follows upon hour till it is lost. */
    boolean endless() {
        return false;
    }

    /** It is not there any more in the waking world, and of itself: whether that is as good as a night that has been stood. */
    boolean slept() {
        return false;
    }

    /** It has got up, and goes about looking for whoever has woken it: as long as it does the clock stands still, and nobody else comes. */
    boolean up() {
        return false;
    }

    /** Whether the First Cockerel comes for it when the night is over. */
    boolean crows() {
        return !this.cradle();
    }

    /** How much farther than others it hears; and whether the sculk tells it of whatever goes by. */
    double keen() {
        return 1.0;
    }

    boolean sculk() {
        return false;
    }

    /** Which of all that are watched over it is: see {@link WardEntity}. */
    int kind() {
        return this.shown == null ? 0 : this.shown.kind();
    }

    /** From when on one may watch over such as this: see {@link Quiet#open}. */
    abstract int stage();

    /** What kind of a night it is by it: who comes, and when. */
    abstract Hours.Night night();

    /** Whether that is a short one, for whoever has never watched before. */
    final boolean cradle() {
        return this.night() == Hours.Night.CRADLE;
    }

    /** Somebody sits by it who has nothing to look for here yet: it says so itself, in its own way. */
    void declines(ServerWorld from, ServerPlayerEntity who) {
    }

    /** Somebody sits by it once more in the same night: it has had its watch, and says that too. */
    void enough(ServerWorld from, ServerPlayerEntity who) {
        this.declines(from, who);
    }

    /** Somebody has sat down by it who may: from now on it is as it has to be for a watch. */
    void begins(ServerWorld from) {
    }

    /** Whether it is still there in the waking world, and as it was. */
    abstract boolean still(ServerWorld from);

    /** Sees to it that it stays so while it is watched over: whatever else would wake it by itself does not. */
    void keep(ServerWorld from) {
    }

    /** The watch is over, for better or worse. */
    void leave(ServerWorld from, boolean well) {
    }

    /** What it leaves whoever has watched over it to the end, besides what they are paid. */
    void gives(ServerPlayerEntity to, com.windykindy49.dreamrift.core.Dreamer d) {
    }

    /** What stands in its place on the island. Before that is cut. */
    void prepare(Island land, ServerWorld from) {
    }

    /** The spots of the island whoever comes for it wants to get to. */
    abstract int[] goals(Island land);

    /** It is set down on the island. */
    abstract void enter(ServerWorld into);

    /** Something is heard, so loud. */
    void hears(float loud, Vec3d at) {
    }

    /** Once a tick, while it is watched over. */
    void tick() {
    }

    /** Somebody holds out their hands to it, for so many ticks by now without a stop. */
    void tended(ServerPlayerEntity by, int ticks) {
    }

    /** One of those who come for it is there, and does to it what they do; once a tick. */
    public void beset(float harm) {
    }

    /** Something wet has burst on the ground there. True if that is the end of it: it has been drunk up, or has gone up in steam. */
    boolean splashed(Vec3d at) {
        return false;
    }

    /** Of what there are many: where the one is that this one would go to next, for nobody else is at it; null if it is all one, or if there is none left. */
    Vec3d piece(net.minecraft.entity.mob.MobEntity who) {
        return null;
    }

    /** A mouthful is taken of the one that stands there. False if there is nothing to be had there any more. */
    boolean bitten(Vec3d at) {
        return false;
    }

    /** A thief has reached into it: so much is gone, and here is what he has of it. */
    net.minecraft.item.ItemStack scooped() {
        return net.minecraft.item.ItemStack.EMPTY;
    }

    /** What thieves come with for it, and what that looks like when they have got something. */
    net.minecraft.item.Item tool(boolean full) {
        return net.minecraft.item.Items.AIR;
    }

    /** Something does it good, by so much. */
    void soothed(float much) {
    }

    /** The First Cockerel has crowed over it, for the so-many-eth time out of so many. */
    void crowed(int time, int of) {
    }

    /** What covers it is pulled off by so much. */
    void bare(int by) {
    }

    /** Somebody has struck it, of all things. */
    public void struck() {
    }

    /** Whether, when a whole night has been stood by it, it wants five minutes more. */
    boolean dozes() {
        return false;
    }

    /** It asks for them; {@code had} is how often it has had them already. */
    void mumbles(int had) {
    }

    /** It has them, for the so-many-eth time. */
    void dozesOff(int time) {
    }

    /** What is left of it to lose, from 1 to 0: at nought the watch is lost. */
    abstract float left();

    /** Where something would sit on it. */
    Vec3d chest() {
        return this.head();
    }

    /** Where its head is, on the island. */
    public Vec3d head() {
        return this.shown == null ? Vec3d.ofCenter(this.duty.island.here) : this.shown.head();
    }
}
