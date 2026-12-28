package com.windykindy49.dreamrift.bed.other;

import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.Gifts;
import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.ChildEntity;
import com.windykindy49.dreamrift.bed.entity.GadgetEntity;
import com.windykindy49.dreamrift.bed.entity.HostEntity;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.night.BedLearn;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Dread;
import com.windykindy49.dreamrift.bed.room.Nursery;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.bed.room.Sheet;
import com.windykindy49.dreamrift.bed.room.Theme;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

/**
 * One short night in the room of another child. In the evening one looks about: its drawings by the window tell what it is afraid of, and whoever lives in the room has a request. Then it is dark, and
 * what it fears comes. When the morning comes, or the fear has been got the better of, there is a sticker for it, and something out of that room.
 */
public final class Visit extends Away {
    /** How long the evening lasts, and the dark at the most, and the morning, and the light after it has cried; in ticks. */
    public static int EVENING = 2400, DARKNESS = 4800, DAWN = 220, CRYING = 100;
    /** How often whoever lives there helps, when they have been helped, in ticks. */
    public static int HELPS = 700;
    /** Where whoever lives there waits. */
    static final double[] HOST = {Nursery.HOST_X, 0.0, Nursery.HOST_Z, -121.0};

    public final Theme theme;
    public final Dread dread;
    public final long seed;
    /** Places of the floor nothing stands on, and which of them have something on them now; places on the furniture, and where on the floor the way up to each of those begins. */
    List<int[]> spots = List.of(), ledges = List.of(), feet = List.of();
    final List<int[]> taken = new ArrayList<>();
    final Fright fright;
    private HostEntity host;
    private GadgetEntity lost;
    private boolean helped, greeted, calm;

    Visit(MinecraftServer server, int plot, long sleep, Theme theme, Dread dread, long seed) {
        super(server, plot, Elsewhere.ROOM, sleep);
        this.theme = theme;
        this.dread = dread;
        this.seed = seed;
        this.fright = switch (dread) {
            case HEIGHT -> new Heights(this);
            case WATER -> new Waters(this);
            case STORM -> new Storms(this);
            case SILENCE -> new Hush(this);
        };
    }

    @Override
    protected Sheet draw() {
        Nursery n = Nursery.of(this.theme, this.dread, this.seed);
        this.spots = List.copyOf(n.spots);
        this.ledges = List.copyOf(n.ledges);
        this.feet = List.copyOf(n.feet);
        return n.sheet();
    }

    @Override
    protected double[] entry() {
        return Nursery.ENTRY;
    }

    @Override
    public int kind() {
        return 1;
    }

    @Override
    public int[] lasts() {
        return new int[]{EVENING, DARKNESS, DAWN};
    }

    @Override
    protected void set() {
        this.taken.clear();
        ChildEntity child = new ChildEntity(BedEntities.CHILD, this.world());
        // (it is nobody one knows: but it is the same one if one comes back)
        child.of(new UUID(this.seed * 0x9E3779B97F4A7C15L, this.seed ^ 0x5DEECE66DL), "");
        this.keep(child, Room.HEAD[0], Room.HEAD[1], Room.HEAD[2], 0.0F);
        this.host = new HostEntity(BedEntities.HOST, this.world());
        this.host.of(this.theme);
        this.keep(this.host, HOST[0], HOST[1], HOST[2], (float)HOST[3]);
        this.fright.set();
        if (!this.helped) {
            this.loses();
        }
    }

    /** What they have lost lies where one does not see it from the door: on the furniture, or behind a toy. */
    private void loses() {
        int[] at = this.ledges.isEmpty() ? null : this.ledges.get(this.ledges.size() - 1);
        if (at == null) {
            List<int[]> s = this.fright.spots(1, 6.5);
            at = s.isEmpty() ? new int[]{60, 0, 226} : new int[]{s.get(0)[0], 0, s.get(0)[1]};
        }
        this.lost = this.keep(this.gadget(GadgetEntity.Kind.LOST), at[0] + 0.5, at[1], at[2] + 0.5, this.seed % 360);
    }

    /** Somebody has gone who had it in their pocket, and it has stayed here: then it lies again where it lay, unless one of the others has it. */
    void missed() {
        if (this.helped || this.lost == null || !this.lost.isRemoved() || this.phase != NightRun.Phase.EVENING && this.phase != NightRun.Phase.DARK) {
            return;
        }
        net.minecraft.item.Item what = BedItems.ERRANDS[this.theme.ordinal()];
        boolean here = !this.world().getEntitiesByClass(net.minecraft.entity.ItemEntity.class, this.box(), e -> e.getStack().isOf(what)).isEmpty();
        for (ServerPlayerEntity p : this.players()) {
            here |= p.getInventory().count(what) > 0 || p.currentScreenHandler.getCursorStack().isOf(what);
        }
        if (!here) {
            this.loses();
        }
    }

    GadgetEntity gadget(GadgetEntity.Kind kind) {
        GadgetEntity g = new GadgetEntity(BedEntities.GADGET, this.world());
        g.of(kind, this.theme);
        return g;
    }

    public HostEntity host() {
        return this.host;
    }

    public boolean helped() {
        return this.helped;
    }

    @Override
    protected void joins(ServerPlayerEntity player) {
        BedLearn.learn(player, "bed_others");
        BedLearn.learn(player, "bed_others_" + this.theme.id);
        BedLearn.grant(player, "bed_visited");
    }

    // ------------------------------------------------------------------ whoever lives there
    private Text says(String what) {
        return Text.translatable("bed.host." + what);
    }

    /** Somebody speaks to them, or gives them something. */
    public void meets(ServerPlayerEntity player, ItemStack with) {
        if (this.phase == NightRun.Phase.DAWN || this.phase == NightRun.Phase.CRY) {
            return;
        }
        if (!this.helped && with.isOf(BedItems.ERRANDS[this.theme.ordinal()])) {
            with.decrement(1);
            this.helped = true;
            this.host.cheers(true);
            this.host.say(Text.empty().append(this.says(this.theme.id + ".thanks")).append(" ").append(this.says("hint." + this.dread.id)));
            BedLearn.grant(player, "bed_errand");
        } else {
            this.host.say(this.helped ? this.says("hint." + this.dread.id) : this.says(this.theme.id + ".ask"));
        }
    }

    // ------------------------------------------------------------------ the night
    @Override
    protected void goes(List<ServerPlayerEntity> in) {
        Vec3d head = this.at(Room.HEAD[0], Room.HEAD[1] + 4.0, Room.HEAD[2]);
        if (this.phase != NightRun.Phase.CRY) {
            this.breathes(BedSounds.BREATH_IN, BedSounds.BREATH_OUT, head);
        }
        switch (this.phase) {
            case EVENING -> {
                if (!this.greeted && this.ticks > 30) {
                    for (ServerPlayerEntity p : in) {
                        if (!this.greeted && p.squaredDistanceTo(this.host) < 80.0) {
                            this.greeted = true;
                            this.meets(p, ItemStack.EMPTY);
                        }
                    }
                }
                this.fright.evening();
                if (this.ticks >= EVENING) {
                    this.phase = NightRun.Phase.DARK;
                    this.ticks = 0;
                    this.sound(BedSounds.LAMP_ON, this.at(100, 60, 180), 5.0F, 0.7F);
                    this.fright.dark();
                    this.tell();
                }
            }
            case DARK -> {
                this.fright.tick(in);
                if (this.helped && this.ticks % HELPS == HELPS - 1) {
                    this.host.cheers(false);
                    this.fright.help();
                }
                if (this.fear >= 100.0F) {
                    this.phase = NightRun.Phase.CRY;
                    this.ticks = 0;
                    this.sound(BedSounds.CHILD_CRIES, head, 9.0F, 1.12F);
                    this.sound(BedSounds.LAMP_ON, this.at(80, 60, 190), 9.0F, 1.0F);
                    this.fright.ends(false);
                    this.tell();
                } else if (this.fright.won() || this.ticks >= DARKNESS) {
                    this.dawns();
                }
            }
            case DAWN -> {
                this.fear = Math.max(0.0F, this.fear - 1.0F);
                this.fright.after(in);
                if (this.ticks >= DAWN) {
                    this.over(true);
                }
            }
            case CRY -> {
                this.fright.after(in);
                if (this.ticks >= CRYING) {
                    this.over(false);
                }
            }
            default -> {
            }
        }
    }

    void dawns() {
        this.calm = this.fright.won();
        this.phase = NightRun.Phase.DAWN;
        this.ticks = 0;
        this.sound(BedSounds.DAWN, this.at(70, 40, 185), 8.0F, 1.1F);
        this.host.say(this.says(this.theme.id + ".morning"));
        this.host.cheers(true);
        this.fright.ends(true);
        this.tell();
    }

    /** It is over: whoever is here is among their own coats again. For a quiet night there is a sticker, and something out of this room. */
    private void over(boolean morning) {
        this.phase = NightRun.Phase.OVER;
        this.ends();
        Elsewhere.done(this.server, this.plot);
        for (ServerPlayerEntity p : this.players()) {
            if (morning) {
                Dreamer d = DreamerState.of(p);
                Stickers.give(p, d, Stickers.of(this.theme, this.dread));
                int been = d.memory.getInt("bed_rooms");
                boolean first = (been & 1 << this.theme.ordinal()) == 0;
                d.memory.putInt("bed_rooms", been | 1 << this.theme.ordinal());
                // the first time what this room is known for; later something small out of it
                Gifts.wait(d, first ? new ItemStack[]{BedItems.reward(this.theme)} : BedItems.small(this.theme, p.getRandom()));
                if (first) {
                    BedLearn.learn(p, "bed_gift_" + this.theme.id);
                }
                BedLearn.grant(p, "bed_calmed");
                if (this.calm) {
                    BedLearn.learn(p, "bed_dread_" + this.dread.id);
                }
                if (Integer.bitCount(d.memory.getInt("bed_rooms")) >= Theme.values().length) {
                    BedLearn.grant(p, "bed_all_rooms");
                }
                p.playSound(BedSounds.BADGE, net.minecraft.sound.SoundCategory.PLAYERS, 0.8F, 1.15F);
            }
            Elsewhere.home(p);
        }
    }

    // ------------------------------------------------------------------ what is told
    /** Somebody has laid hands on one of the things here. */
    public void used(GadgetEntity what, ServerPlayerEntity by) {
        if (what.kind() == GadgetEntity.Kind.LOST) {
            what.discard();
            com.windykindy49.dreamrift.bed.block.BedThings.give(by, new ItemStack(BedItems.ERRANDS[this.theme.ordinal()]));
            by.getWorld().playSound(null, by.getBlockPos(), BedSounds.PICK, net.minecraft.sound.SoundCategory.PLAYERS, 0.7F, 1.0F);
            return;
        }
        this.fright.used(what, by);
    }

    /** What lies somewhere has fallen out of the room, or into something. */
    public void fallen(GadgetEntity what) {
        if (this.fright instanceof Heights h) {
            h.soft(what);
        }
    }

    @Override
    protected void write(PacketByteBuf buf) {
        buf.writeByte(this.theme.ordinal());
        buf.writeByte(this.dread.ordinal());
        buf.writeVarInt((int)this.seed);
        this.fright.write(buf);
    }

    @Override
    void close() {
        super.close();
        this.fright.ends(true);
    }

    @Override
    public void stand(NightRun.Phase phase, int ticks, float fear) {
        boolean dark = this.phase != NightRun.Phase.DARK && phase == NightRun.Phase.DARK;
        super.stand(phase, ticks, fear);
        if (dark) {
            this.fright.dark();
        }
    }

    /** How near a place of the room is to the bed. */
    static double fromBed(double x, double z) {
        double dx = Math.max(0.0, x - Room.BED_X1), dz = Math.max(0.0, Room.BED_Z0 - z);
        return Math.hypot(dx, dz);
    }

    Vec3d local(net.minecraft.entity.Entity e) {
        return Rooms.local(e.getPos());
    }
}
