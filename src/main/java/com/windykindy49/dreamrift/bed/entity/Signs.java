package com.windykindy49.dreamrift.bed.entity;

/**
 * What a creature of the chapter tells those who see it with one byte: that it does something once. The game has such bytes of its own and
 * does not ask whose they are: 63 is a sniffer that digs, 60 the smoke of one that has died. These are none of them.
 */
public final class Signs {
    /** The captain puts his hand to his hat; a broken soldier thrusts; a tin one has fired; the bear boxes somebody's ears. */
    public static final byte SALUTE = 100, STAB = 101, SHOT = 102, BOX = 103;

    private Signs() {
    }
}
