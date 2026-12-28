package com.windykindy49.dreamrift.guard;

import net.minecraft.util.math.Vec3d;

/**
 * Whoever comes for something: for one who sleeps, for the nail that holds the moon, for a thing that is not to be touched till morning. Whatever stands in its way need not know who it is, and
 * it need not know what stands there. All that the two have to do with one another is here: what it has come for ({@link #wants}), whether it has got there ({@link #there}), and its
 * {@link Mind}, through which it is kept from that for a while: held where it is, called away, turned back, made to forget what it came for, or put to sleep; and it may be set down elsewhere, or sent away for good.
 *
 * <p>A guard goes by way of {@link Mind#of}, which answers for every creature, whether it is one of these or not. Whoever makes a new comer says here how it moves when it does not go its own way,
 * and how well each of these works with it; everything that stands guard then works with it at once.
 */
public interface Comer {
    /** With what one of them can be struck. */
    enum Blow {
        /** A blade, an arrow, a hand; and the shadow of these. */
        IRON,
        /** A seed of a moonflower: light that strikes. */
        LIGHT,
        /** What a pillow is stuffed with. */
        DOWN
    }

    /** What it has come for: where that is at this moment. Null if it wants nothing, or nothing any more. */
    Vec3d wants();

    /** Whether it has got there, and does its harm. */
    boolean there();

    /** Its mind: one and the same for as long as it lives. Asked once a tick by the creature itself, before anything else it does: see {@link Mind#tick}. */
    Mind mind();

    /** How well this works with it just now: for what part of the time that is asked for it lets itself be kept so. 0: not at all; 1: as long as one likes; more than 1: it is fond of it. */
    default float yields(Mind.Way way) {
        return 1.0F;
    }

    /** Whether a blow of this kind does it any harm. Whoever strikes or shoots asks that first (see {@link Foes#monster(net.minecraft.entity.LivingEntity, Blow)}), and leaves alone whom nothing of the kind can harm. */
    default boolean feels(Blow with) {
        return true;
    }

    /** It goes towards a place that is not what it came for, in its own way; called every tick for as long as it does. {@code pace} is beside its own. */
    void heads(Vec3d to, double pace);

    /** It stays where it is; called every tick for as long as it is held. */
    void stays();

    /** It has been set down elsewhere, and has to find its way from there. */
    default void moved() {
    }

    /** It goes for good: somebody has made an end of it without a blow, or it has nothing more to look for here. What is left of it then is for it to say. */
    void leaves();
}
