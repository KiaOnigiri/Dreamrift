package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.bed.BedNet;
import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.DreadEntity;
import com.windykindy49.dreamrift.bed.entity.GadgetEntity;
import com.windykindy49.dreamrift.bed.room.Dread;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * A storm. There is a flash, one counts, and then it thunders. Whoever comes with it is seen in the flash only, and with every thunder he stands a step nearer to the bed. But a noise one has made oneself
 * frightens nobody: whoever strikes something loud after the flash and before the thunder has made that thunder theirs, and he goes a step back. The same thing twice running he does not believe.
 */
public final class Storms extends Fright {
    static final int STEPS = 8;
    public static int NEED = 7;
    static float A_SECOND = 0.10F, A_THUNDER = 8.0F, BY_THE_BED = 22.0F, OUT_OF_TIME = 4.0F, OWN = 5.0F;
    /** From one flash to the next, in ticks, at first and at last; and how long one counts when he is far, and when he is near. */
    static final int FAR_BETWEEN = 280, CLOSE = 170, COUNT = 74, COUNT_NEAR = 34;
    private final List<GadgetEntity> loud = new ArrayList<>();
    private DreadEntity lug;
    private int next = 120, since = 9999, count, step, own, helps;
    private boolean answered, over;
    private GadgetEntity last;

    Storms(Visit v) {
        super(v);
    }

    @Override
    void set() {
        this.loud.clear();
        int i = 0;
        for (int[] s : this.spots(3, 40.0)) {
            GadgetEntity g = this.v.gadget(GadgetEntity.Kind.LOUD);
            g.which(i++);
            this.loud.add(this.v.keep(g, s[0] + 0.5, 0.0, s[1] + 0.5, (float)(MathHelper.atan2(184 - s[1], 80 - s[0]) * 57.29577951308232) - 90.0F));
        }
    }

    @Override
    void dark() {
        this.lug = new DreadEntity(BedEntities.DREAD, this.v.world());
        this.lug.of(Dread.STORM);
        double[] p = place(0);
        this.v.keep(this.lug, p[0], 0.0, p[1], 0.0F);
    }

    /** Where he stands after so many steps: from under the window to the side of the bed, not in a straight line. */
    private static double[] place(int step) {
        double t = step / (double)STEPS;
        return new double[]{MathHelper.lerp(t, 96.0, 57.0) + Math.sin(t * Math.PI) * 6.0, MathHelper.lerp(t, 152.0, 206.0)};
    }

    private void stands() {
        double[] p = place(this.step);
        Vec3d at = this.v.at(p[0], 0.0, p[1]);
        this.lug.setPosition(at.x, at.y, at.z);
        // he looks to the bed
        this.lug.setYaw((float)(MathHelper.atan2(212.0 - p[1], 24.0 - p[0]) * 57.29577951308232) - 90.0F);
        this.lug.near(this.step);
    }

    @Override
    void tick(List<ServerPlayerEntity> in) {
        if (this.v.ticks() % 20 == 0) {
            this.v.frighten(A_SECOND);
        }
        this.since++;
        if (--this.next <= 0) {
            this.flash();
        }
        if (this.since == this.count) {
            if (this.answered) {
                this.step = Math.max(0, this.step - 1);
            } else if (this.helps > 0) {
                // whoever lives here has struck something themselves
                this.helps--;
                this.own++;
                this.v.host().cheers(true);
                this.event(THUNDER, b -> b.writeFloat(0.3F));
                this.v.sound(BedSounds.RINGS[this.v.theme.ordinal()], this.v.host().getPos(), 5.0F, 1.0F);
                this.step = Math.max(0, this.step - 1);
            } else {
                this.thunder(in);
            }
            this.stands();
        }
        // in the dark one may run into him
        for (ServerPlayerEntity p : in) {
            if (this.v.ticks() % 30 == 0 && !p.isSpectator() && p.squaredDistanceTo(this.lug.getPos()) < 14.0) {
                Vec3d off = p.getPos().subtract(this.lug.getPos()).multiply(1.0, 0.0, 1.0).normalize();
                p.setVelocity(off.x * 0.9, 0.35, off.z * 0.9);
                p.velocityModified = true;
                this.v.sound(BedSounds.LUG_PUSHES, p.getPos(), 1.6F, 1.0F);
                this.v.frighten(1.5F);
            }
        }
    }

    private void flash() {
        double t = Math.min(1.0, this.v.ticks() / 3400.0);
        this.next = (int)MathHelper.lerp(t, FAR_BETWEEN, CLOSE);
        this.count = (int)MathHelper.lerp(this.step / (double)STEPS, COUNT, COUNT_NEAR);
        this.since = 0;
        this.answered = false;
        this.stands();
        this.lug.state(1 + this.lug.state() % 2);
        this.event(FLASH, b -> {
            b.writeVarInt(this.count);
            b.writeByte(this.step);
        });
    }

    private void thunder(List<ServerPlayerEntity> in) {
        this.v.frighten(this.step >= STEPS ? BY_THE_BED : A_THUNDER);
        this.step = Math.min(STEPS, this.step + 1);
        this.event(THUNDER, b -> b.writeFloat(1.0F));
        Vec3d where = this.lug.getPos().add(0.0, 14.0, 0.0);
        this.v.sound(BedSounds.THUNDER, where, 9.0F, 1.0F - this.step * 0.02F);
        for (ServerPlayerEntity p : in) {
            BedNet.shakes(p, 1.0F, p.getPos());
        }
    }

    @Override
    boolean used(GadgetEntity what, ServerPlayerEntity by) {
        if (what.kind() != GadgetEntity.Kind.LOUD) {
            return false;
        }
        boolean same = what == this.last, dark = this.v.phase() == com.windykindy49.dreamrift.bed.night.NightRun.Phase.DARK;
        what.struck();
        this.v.sound(BedSounds.RINGS[this.v.theme.ordinal()], what.getPos().add(0.0, 2.0, 0.0), dark ? 5.0F : 3.0F, same && dark ? 0.72F : 1.0F + what.which() * 0.10F);
        if (!dark || this.over) {
            return true;
        }
        if (this.since < this.count && !this.answered && !same) {
            this.answered = true;
            this.own++;
            this.last = what;
            for (GadgetEntity g : this.loud) {
                g.state(g == what ? 1 : 0);
            }
            this.v.frighten(-OWN);
            this.event(THUNDER, b -> b.writeFloat(0.35F));
            this.lug.recoils();
        } else if (!this.answered || this.since >= this.count) {
            this.v.frighten(OUT_OF_TIME);
        }
        return true;
    }

    @Override
    void help() {
        this.helps = 1;
    }

    @Override
    boolean won() {
        return this.own >= NEED;
    }

    @Override
    void ends(boolean calm) {
        this.over = true;
        if (this.lug != null) {
            this.lug.state(9);
        }
    }

    @Override
    void write(PacketByteBuf buf) {
        buf.writeByte(this.own);
    }

    void steps(int n) {
        this.step = n;
        this.stands();
    }

    int[] standing() {
        return new int[]{this.step, this.own, this.since, this.count, this.next};
    }

    List<GadgetEntity> loud() {
        return this.loud;
    }
}
