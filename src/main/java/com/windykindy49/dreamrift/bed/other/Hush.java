package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.DreadEntity;
import com.windykindy49.dreamrift.bed.entity.GadgetEntity;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Nursery;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * Silence. She is white and soft and has no mouth, and near her nothing whatever is to be heard. She goes to what sounds, and lies down on it till it is still. By the bed there must always be something
 * that ticks or sings; and somewhere else something that sings better. In the box she would have it quite to herself: and boxes have lids.
 */
public final class Hush extends Fright {
    /** How long something sings when it has been wound, how long she lies on it, and how long she stays in the box before she grows tired of it; in ticks. */
    public static int SINGS = 520, LIES = 150, IN_BOX = 170;
    /** How near the bed something has to sound for the child to hear it. */
    static final double HEARD = 32.0;
    static float QUIET = 0.85F, SOUNDS = -0.25F, ON_BED = 1.0F;
    static final double PACE = 0.19;
    private final List<GadgetEntity> things = new ArrayList<>();
    private final Map<GadgetEntity, Integer> left = new HashMap<>();
    private GadgetEntity box, on;
    private DreadEntity hush;
    private int at;
    private boolean caught;

    Hush(Visit v) {
        super(v);
    }

    @Override
    void set() {
        this.things.clear();
        this.left.clear();
        int i = 0;
        // two within hearing of the bed, two not; and the box as far off as may be
        List<int[]> all = this.spots(8, 13.0);
        List<int[]> near = new ArrayList<>(all), far = new ArrayList<>(all);
        near.sort(java.util.Comparator.comparingDouble(s -> Visit.fromBed(s[0], s[1])));
        far.sort(java.util.Comparator.comparingDouble(s -> -Visit.fromBed(s[0], s[1])));
        List<int[]> take = new ArrayList<>();
        int[] lid = far.isEmpty() ? new int[]{97, 222} : far.get(0);
        for (List<int[]> l : List.of(near, far)) {
            int n = 0;
            for (int[] s : l) {
                if (n < 2 && s != lid && !take.contains(s)) {
                    take.add(s);
                    n++;
                }
            }
        }
        for (int[] s : take) {
            GadgetEntity g = this.v.gadget(GadgetEntity.Kind.SOUNDER);
            g.which(i++);
            this.things.add(this.v.keep(g, s[0] + 0.5, 0.0, s[1] + 0.5, (float)(MathHelper.atan2(200 - s[1], 40 - s[0]) * 57.29577951308232) - 90.0F));
        }
        this.box = this.v.gadget(GadgetEntity.Kind.CASKET);
        this.v.keep(this.box, lid[0] + 0.5, 0.0, lid[1] + 0.5, (float)(MathHelper.atan2(184 - lid[1], 74 - lid[0]) * 57.29577951308232) - 90.0F);
    }

    @Override
    void dark() {
        this.hush = new DreadEntity(BedEntities.DREAD, this.v.world());
        this.hush.of(Dread.SILENCE);
        this.v.keep(this.hush, Nursery.WX0 + 18.0, 0.0, 150.0, 0.0F);
        if (this.v.world().random.nextBoolean() && !this.things.isEmpty()) {
            // (one of them is still going from the evening)
            this.wind(this.things.get(0), SINGS / 2);
        }
    }

    private void wind(GadgetEntity g, int ticks) {
        g.state(1);
        this.left.put(g, ticks);
    }

    private boolean sings(GadgetEntity g) {
        return g.state() == 1 && this.left.getOrDefault(g, 0) > 0;
    }

    /** What has been wound goes on by itself: in the evening too. */
    private void plays() {
        for (GadgetEntity g : this.all()) {
            int l = this.left.getOrDefault(g, 0);
            if (g.state() == 1) {
                if (l <= 0) {
                    g.state(0);
                } else {
                    if (l % 40 == 0) {
                        this.v.sound(g == this.box ? BedSounds.BOX_SINGS : BedSounds.SINGS[this.v.theme.ordinal()], g.getPos().add(0.0, 1.5, 0.0), g == this.box ? 3.4F : 2.6F, g == this.box ? 1.0F : 0.92F + g.which() * 0.07F);
                    }
                    this.left.put(g, l - 1);
                }
            }
        }
    }

    private List<GadgetEntity> all() {
        List<GadgetEntity> all = new ArrayList<>(this.things);
        if (this.box != null) {
            all.add(this.box);
        }
        return all;
    }

    private Vec3d where() {
        return this.v.local(this.hush);
    }

    private void goes(double x, double z, double pace) {
        Vec3d at = this.where();
        double dx = x - at.x, dz = z - at.z, far = Math.hypot(dx, dz);
        if (far < 0.05) {
            return;
        }
        double by = Math.min(pace, far);
        Vec3d to = this.v.at(at.x + dx / far * by, 0.0, at.z + dz / far * by);
        this.hush.setPosition(to.x, MathHelper.lerp(0.15, this.hush.getY(), to.y), to.z);
        float want = (float)(MathHelper.atan2(dz, dx) * 57.29577951308232) - 90.0F;
        this.hush.setYaw(this.hush.getYaw() + MathHelper.clamp(MathHelper.wrapDegrees(want - this.hush.getYaw()), -6.0F, 6.0F));
    }

    /** 0 she goes, 1 she lies on something, 2 she lies on the bed, 3 she is in the box, 4 it is shut. */
    @Override
    void tick(List<ServerPlayerEntity> in) {
        this.plays();
        this.at++;
        Vec3d at = this.where();
        switch (this.hush.state()) {
            case 0, 2 -> {
                GadgetEntity to = null;
                double least = 1.0E9;
                for (GadgetEntity g : this.all()) {
                    if (this.sings(g)) {
                        double far = this.hush.distanceTo(g) * (g == this.box ? 0.8 : 1.0);
                        if (far < least) {
                            least = far;
                            to = g;
                        }
                    }
                }
                if (to != null) {
                    this.hush.state(0);
                    Vec3d l = this.v.local(to);
                    this.goes(l.x, l.z, PACE);
                    if (flat(at.x, at.z, l.x, l.z) < 1.0) {
                        this.on = to;
                        this.at = 0;
                        if (to == this.box) {
                            this.hush.state(3);
                            this.box.state(2);
                            this.hush.setPosition(this.box.getPos().add(0.0, 1.0, 0.0));
                        } else {
                            to.state(2);
                            this.hush.state(1);
                            this.hush.setPosition(to.getPos().add(0.0, 2.6, 0.0));
                        }
                    }
                } else if (flat(at.x, at.z, 55.0, 204.0) > 1.5) {
                    this.hush.state(0);
                    this.goes(55.0, 204.0, PACE * 0.8);
                } else {
                    this.hush.state(2);
                }
            }
            case 1 -> {
                if (this.at > LIES) {
                    if (this.on != null) {
                        this.on.state(0);
                        this.left.put(this.on, 0);
                    }
                    this.hush.state(0);
                    Vec3d l = this.where();
                    this.hush.setPosition(this.v.at(l.x + 2.0, 0.6, l.z + 1.0));
                }
            }
            case 3 -> {
                if (this.at > IN_BOX) {
                    // nobody has shut it: she has heard it to the end
                    this.box.state(0);
                    this.left.put(this.box, 0);
                    this.hush.state(0);
                    Vec3d l = this.where();
                    this.hush.setPosition(this.v.at(l.x, 0.6, l.z + 5.0));
                }
            }
            default -> {
            }
        }
        if (this.v.ticks() % 20 == 0) {
            boolean heard = false;
            for (GadgetEntity g : this.all()) {
                Vec3d l = this.v.local(g);
                heard |= this.sings(g) && Visit.fromBed(l.x, l.z) < HEARD;
            }
            // (when it is she who is shut up, it is quiet, but only as nights are)
            this.v.frighten((heard || this.hush.state() == 3 ? SOUNDS : QUIET) + (this.hush.state() == 2 ? ON_BED : 0.0F));
        }
    }

    @Override
    boolean used(GadgetEntity what, ServerPlayerEntity by) {
        if (what == this.box) {
            if (what.state() == 2) {
                what.state(3);
                this.hush.state(4);
                this.caught = true;
                this.v.sound(BedSounds.BOX_SHUTS, what.getPos(), 3.0F, 1.0F);
            } else if (what.state() == 0) {
                this.wind(what, SINGS);
                this.v.sound(BedSounds.WIND_UP, what.getPos(), 1.4F, 0.8F);
            }
            return true;
        }
        if (what.kind() == GadgetEntity.Kind.SOUNDER && what.state() != 2) {
            this.wind(what, SINGS);
            what.struck();
            this.v.sound(BedSounds.WIND_UP, what.getPos(), 1.2F, 1.2F);
            return true;
        }
        return false;
    }

    @Override
    void help() {
        for (GadgetEntity g : this.things) {
            Vec3d l = this.v.local(g);
            if (g.state() == 0 && Visit.fromBed(l.x, l.z) < HEARD) {
                this.wind(g, SINGS);
                return;
            }
        }
    }

    @Override
    boolean won() {
        return this.caught;
    }

    @Override
    void ends(boolean calm) {
        if (this.hush != null && !this.caught) {
            this.hush.state(5);
        }
    }

    @Override
    void after(List<ServerPlayerEntity> in) {
        this.plays();
    }

    @Override
    void write(PacketByteBuf buf) {
        buf.writeByte(this.hush == null ? 0 : this.hush.state());
    }

    /** In the evening one may try them. */
    @Override
    void evening() {
        this.plays();
    }

    int[] standing() {
        return new int[]{this.hush == null ? -1 : this.hush.state(), this.box == null ? -1 : this.box.state(), this.at};
    }

    List<GadgetEntity> things() {
        return this.things;
    }

    GadgetEntity box() {
        return this.box;
    }

    DreadEntity herself() {
        return this.hush;
    }
}
