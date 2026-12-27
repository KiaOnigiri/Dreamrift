package com.windykindy49.dreamrift.hotel;

import java.util.UUID;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;

/** One guest of the company for the length of a stay: where they are, how they feel, what is being done with them. */
public final class Lodger {
    public final Stay stay;
    public final UUID id;
    /** The room they are in; null for a moment between rooms. */
    public Room room;
    /** The number on the last door they went through. */
    public int number;
    /** How badly their hands shake: 0 to 100. */
    public float tremble;
    /** Ticks they have stood without moving. */
    public int still;
    /** Ticks since they were last frightened. */
    public int calm = 1000;
    /** Where they were a tick ago. */
    public Vec3d was = Vec3d.ZERO;
    /** What they moved in this tick. */
    public Vec3d step = Vec3d.ZERO;
    /** They have rung for the bill: the waking that follows is a check-out. */
    boolean leaving;
    /** They are being taken from one place to another behind a curtain. */
    Crossing crossing;
    /** How many times they asked to wake in a room, and when. */
    int wakeAsked;
    /** When they struck something last. */
    int lastBlow = -100;
    /** Who holds them, if they are held: they can go nowhere until let go. */
    public net.minecraft.entity.Entity heldBy;
    /** By how many degrees they have turned their head of late, lying down; it is forgotten again. */
    public float turned;
    private float yaw, pitch;
    /** How many times one of those who have overslept has laid a hand on them, and when last. */
    public int touches, touchedAt = -10000;
    /** They sit in a wardrobe, a niche or under a blanket. */
    public boolean hidden;
    int shownTremble = -1;
    /** From which number on a supper they have ordered may come; 0 if they have not. */
    int supper;
    /** Whether somebody else is to knock before it. */
    boolean other;
    /** Ticks since they were put down somewhere behind a curtain; -1 when that is long ago. */
    int put = -1;
    /** The Porter has shown his appreciation tonight. */
    public boolean thanked;
    /** Where they have been, and how. */
    public final Trace trace = new Trace();
    /** For how long they have been followed by themselves, 0 if they are not; by whom; and what their feet and its feet have done of late (room/Echoes). */
    public int echoes, foot = 1;
    public com.windykindy49.dreamrift.hotel.entity.EchoEntity echo;
    public Vec3d printed;
    public double echoed;
    /** When somebody of yesterday last went through them. */
    public int brushed = -100;

    /** A passage that is hidden from the eyes of the one who makes it. */
    static final class Crossing {
        /** Ticks till the eyes are covered and the step can be made. */
        int in = Stay.CLOSING;
        Room to;
        /** What to add to where they are, or, if {@link #set}, where to put them. */
        Vec3d by;
        boolean set;
        float yaw;
        Runnable then;
        /** Where they stood when their eyes were covered, if they have to wait for the room they are taken to. */
        Vec3d from;
    }

    Lodger(Stay stay, UUID id) {
        this.stay = stay;
        this.id = id;
    }

    public ServerPlayerEntity player() {
        return this.stay.world.getServer().getPlayerManager().getPlayer(this.id);
    }

    public HotelGuest guest() {
        return HotelGuest.of(this.player());
    }

    /** Whether they lie in a bed. */
    public boolean lies() {
        ServerPlayerEntity p = this.player();
        return p != null && p.getVehicle() instanceof com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity seat && seat.kind() == com.windykindy49.dreamrift.hotel.entity.HotelSeatEntity.BED;
    }

    /** Takes note of how they turn their head. Called once a tick. */
    void looks(ServerPlayerEntity p) {
        float by = Math.abs(net.minecraft.util.math.MathHelper.wrapDegrees(p.getYaw() - this.yaw)) + Math.abs(p.getPitch() - this.pitch);
        this.yaw = p.getYaw();
        this.pitch = p.getPitch();
        // (whoever has only just lain down is still settling)
        this.turned = this.lies() && p.getVehicle().age < 16 ? 0.0F : Math.max(0.0F, this.turned + (by > 0.4F ? by : 0.0F) - 0.6F);
    }

    /** They have been put down somewhere else in the same moment: their game is to be told of the light there. */
    public void moved() {
        this.put = 0;
    }

    /** Whether they are being taken from one place to another behind a curtain. */
    public boolean crossing() {
        return this.crossing != null;
    }

    public boolean is(net.minecraft.entity.Entity e) {
        return e != null && e.getUuid().equals(this.id);
    }

    @Override
    public String toString() {
        ServerPlayerEntity p = this.player();
        return (p == null ? this.id.toString() : p.getGameProfile().getName()) + " at " + (this.room == null ? "nowhere" : this.room.toString());
    }
}
