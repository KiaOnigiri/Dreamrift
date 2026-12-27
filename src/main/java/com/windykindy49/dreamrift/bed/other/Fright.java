package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.bed.BedNet;
import com.windykindy49.dreamrift.bed.entity.GadgetEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;

/** What a child is afraid of, and by what rule it goes: what stands in the room for it, what comes in the dark, and what is to be done. */
public abstract class Fright {
    /** What is told to all who are there at the moment it happens. */
    static final int TILE = 1, FLASH = 2, THUNDER = 3, FALLS = 4;
    final Visit v;

    Fright(Visit v) {
        this.v = v;
    }

    /** In the evening: what there is in the room that belongs to it. */
    abstract void set();

    /** Each tick of the evening. */
    void evening() {
    }

    /** It has grown dark. */
    abstract void dark();

    /** Each tick of the dark. */
    abstract void tick(List<ServerPlayerEntity> in);

    /** What one can do about it has been done. */
    abstract boolean won();

    /** Somebody has laid hands on something. False when that means nothing. */
    boolean used(GadgetEntity what, ServerPlayerEntity by) {
        return false;
    }

    /** Whoever lives here helps, for they have been helped: every now and then in the dark. */
    abstract void help();

    /** The dark is over: with {@code calm} it has been got the better of or outlasted, without it the child has cried. */
    abstract void ends(boolean calm);

    /** The morning goes on, or the lamp is lit. */
    void after(List<ServerPlayerEntity> in) {
    }

    abstract void write(PacketByteBuf buf);

    final void event(int what, Consumer<PacketByteBuf> of) {
        for (ServerPlayerEntity p : this.v.players()) {
            BedNet.event(p, what, of);
        }
    }

    /** So many free places of the floor, each as far from the others as can be had. */
    final List<int[]> spots(int n, double apart) {
        List<int[]> out = new ArrayList<>();
        for (double far = apart; far > 6.0 && out.size() < n; far *= 0.8) {
            for (int[] s : this.v.spots) {
                if (out.size() < n && !this.v.taken.contains(s)) {
                    double least = far;
                    boolean free = true;
                    for (int[] o : out) {
                        free &= Math.hypot(o[0] - s[0], o[1] - s[1]) >= least;
                    }
                    if (free) {
                        out.add(s);
                        this.v.taken.add(s);
                    }
                }
            }
        }
        return out;
    }

    static double flat(double x0, double z0, double x1, double z1) {
        return Math.hypot(x0 - x1, z0 - z1);
    }
}
