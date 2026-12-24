package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import com.windykindy49.dreamrift.hotel.room.Anchors;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Supper in one's room. It is ordered at a desk; some numbers later the Bellhop brings it to the door one has come by, knocks twice and waits. If there
 * are three knocks, it is not he. Whoever opens to three lets in somebody whom nobody sees, and has no supper that night.
 */
public final class RoomService {
    /** Of a hundred suppers, before how many somebody else comes to the door. */
    public static int OTHERS = 45;
    /** How long it is from one knocking to the next, in ticks. */
    public static int WAITS = 170;
    /** How many times he knocks before he goes and tries a later room. */
    private static final int CALLS = 4;
    /** From how far away a knock is heard as a knock. */
    private static final double NEAR = 18.0;

    private final Room room;
    private final Lodger guest;
    private final RoomDoor door;
    /** Whether it is the one who knocks three times. */
    public final boolean other;
    private final int[] box;
    private BellhopEntity bellhop;
    private final List<BlockPos> dark = new ArrayList<>();
    private int t, opened = -1, shut = -1, knocks;
    private boolean over;

    private RoomService(Room room, Lodger guest, RoomDoor door, RoomPlan plan, BlockPos at, boolean other) {
        this.room = room;
        this.guest = guest;
        this.door = door;
        this.other = other;
        this.box = box(plan, at);
        HotelState.of(room.world().getServer()).standing(this.box);
        List<BlockPos> lamps = new ArrayList<>();
        Room.lay(room.world(), plan, room.stay.passageDecor(room.number), at, lamps);
        if (other) {
            lamps.forEach(p -> room.light(p, false));
        }
    }

    private static int[] box(RoomPlan plan, BlockPos at) {
        return new int[]{at.getX(), at.getY(), at.getZ(), at.getX() + plan.sx - 1, at.getY() + plan.sy - 1, at.getZ() + plan.sz - 1};
    }

    static ItemStack supper() {
        return Found.keep(new ItemStack(HotelItems.SUPPER));
    }

    // ------------------------------------------------------------------------------------------------ the order

    /** Whether there is a room above this landing it could be brought to. */
    static boolean serves(int landing) {
        return FloorPlan.exists(FloorPlan.after(landing));
    }

    static void order(ServerPlayerEntity p, int landing) {
        Lodger l = Stay.lodger(p);
        if (l == null || !serves(landing)) {
            return;
        }
        if (l.supper > 0) {
            Anchors.Desk.say(p, "supper.coming");
        } else if (HotelScreens.pay(p, HotelScreens.SUPPER_PRICE)) {
            l.supper = landing + 2 + l.stay.world.random.nextInt(3);
            l.other = l.stay.world.random.nextInt(100) < OTHERS;
            l.guest().meet("supper");
            Anchors.Desk.say(p, "supper");
        } else {
            p.sendMessage(Text.translatable("message.dreamrift.hotel.poor").formatted(Formatting.GRAY), true);
        }
    }

    /** What was ordered below and found nobody to open is brought to the landing, without any knocking. */
    static void late(Lodger l, Room landing) {
        if (l.supper <= 0) {
            return;
        }
        l.supper = 0;
        l.other = false;
        Room.Place desk = landing.spot("porter");
        ServerPlayerEntity p = l.player();
        Vec3d at = desk == null ? p.getPos().add(0.0, 0.0, -1.5) : Vec3d.ofBottomCenter(desk.pos().offset(desk.facing(), 3));
        BellhopEntity b = landing.spawn(HotelEntities.BELLHOP, at, 180.0F);
        if (b != null) {
            b.serve(p, supper());
        }
    }

    /** A supper that never came is not paid for. */
    static void settle(Lodger l, HotelGuest g) {
        if (l.supper > 0) {
            l.supper = 0;
            g.addTips(HotelScreens.SUPPER_PRICE);
        }
    }

    // ------------------------------------------------------------------------------------------------ at the door

    /** Called every tick for a room of a chain with somebody in it. */
    static void tick(Room r) {
        if (r.service != null) {
            if (!r.service.over) {
                r.service.step();
            }
            return;
        }
        if (r.age % 20 != 0 || r.age < 80 || r.order < 2 || !r.kind.served() || !r.visitor.isEmpty() || r.run != null && !r.run.over) {
            return;
        }
        Room before = r.lane.room(r.order - 1);
        if (before == null || !before.closed || before.exit == null || !before.exit.hangs() || before.exit.open || before.plan.spot("exit_door") != null) {
            return;
        }
        for (Lodger l : r.here()) {
            if (l.supper > 0 && r.number >= l.supper && !l.crossing() && l.heldBy == null && l.player().squaredDistanceTo(before.exit.middle()) < NEAR * NEAR) {
                RoomPlan plan = RoomPlans.plan("service");
                if (plan == null) {
                    return;
                }
                BlockPos at = before.exit.pos.add(-plan.sx / 2, -1, -plan.sz);
                // (the room that stood there is still being cleared away)
                if (Works.touching(box(plan, at)).isEmpty()) {
                    // nobody but the Bellhop finds the way into a cosy room
                    r.service = new RoomService(r, l, before.exit, plan, at, l.other && !r.kind.safe());
                }
                return;
            }
        }
    }

    /** Has somebody come to the door of this room at the next opportunity: for checks. */
    public static void expect(Lodger l, int number, boolean other) {
        l.supper = number;
        l.other = other;
    }

    private int first() {
        return this.other ? 66 : 46;
    }

    private void step() {
        this.t++;
        if (this.opened < 0) {
            this.knocks();
        } else if (this.other) {
            this.nobody(this.t - this.opened);
        } else {
            this.served(this.t - this.opened);
        }
    }

    private Vec3d outside(double far) {
        return new Vec3d(this.door.pos.getX() + 0.5, this.door.pos.getY(), this.door.pos.getZ() + 0.5 - far);
    }

    /** One hears who it is before he knocks: small quick feet, or a slow tread on the carpet. */
    private void steps(double far, float volume) {
        if (this.other) {
            if (this.t % 14 == 0) {
                this.room.sound(this.outside(far), SoundEvents.BLOCK_WOOL_STEP, SoundCategory.HOSTILE, volume * 1.5F, 0.55F);
            }
        } else if (this.t % 5 == 0) {
            this.room.sound(this.outside(far), HotelSounds.BELLHOP_STEPS, SoundCategory.NEUTRAL, volume, 1.0F);
        }
    }

    private void knocks() {
        int first = this.first();
        if (this.t < first) {
            float k = this.t / (float)first;
            this.steps(10.0 - k * 8.6, 0.35F + k * 0.6F);
            if (!this.other && this.t == first - 16) {
                this.bellhop = this.room.spawn(HotelEntities.BELLHOP, this.outside(1.0), 0.0F);
                this.bellhop.await(this.guest.player(), supper());
            }
            return;
        }
        int call = (this.t - first) / WAITS, in = (this.t - first) % WAITS, gap = this.other ? 14 : 8;
        if (call >= CALLS) {
            // nobody has opened: he goes away again
            if (in == 0 && this.bellhop != null) {
                this.bellhop.leave();
            }
            this.steps(1.4 + in * 0.2, Math.max(0.1F, 0.9F - in * 0.02F));
            if (in >= 44) {
                this.end();
            }
        } else if (in % gap == 0 && in / gap < (this.other ? 3 : 2)) {
            this.knocks++;
            this.door.sound(HotelSounds.KNOCK, 1.0F, this.other ? 0.8F : 1.0F);
            this.door.shake(this.other ? 3 : 2);
        }
    }

    /** Whether this is a part of the door it is about. */
    boolean at(BlockPos pos) {
        return this.door.pos.equals(pos) || this.door.pos.up().equals(pos);
    }

    /** Whether somebody stands in the little place behind the door. */
    boolean contains(Vec3d p) {
        return !this.over && p.x >= this.box[0] && p.x < this.box[3] + 1.0 && p.y >= this.box[1] && p.y < this.box[4] + 1.0 && p.z >= this.box[2] && p.z < this.box[5] + 2.0;
    }

    /** A hand is laid on the door. Returns false if there is nobody behind it, or nobody yet. */
    boolean touched(Lodger by) {
        if (this.over || this.opened < 0 && this.t < this.first()) {
            return false;
        }
        if (this.opened >= 0) {
            return true;
        }
        if ((this.t - this.first()) / WAITS >= CALLS) {
            return false;
        }
        this.opened = this.t;
        this.door.open();
        ServerPlayerEntity p = by.player();
        by.guest().meet("supper");
        if (!this.other && this.bellhop != null) {
            this.bellhop.opened(this.guest.room == this.room && this.guest.player() != null ? this.guest.player() : p);
            Hotel.grant(p, "supper");
        }
        return true;
    }

    /** Two knocks: he hands over what he has brought, bows, and pulls the door to behind him. */
    private void served(int k) {
        boolean gone = this.bellhop == null || !this.bellhop.isAlive();
        if (this.shut < 0) {
            if (k > 10 && (gone || this.bellhop.bowed()) && this.clear()) {
                if (!gone && !this.contains(this.bellhop.getPos())) {
                    this.bellhop.vanish();
                }
                this.guest.supper = 0;
                this.guest.other = false;
                this.door.close();
                this.shut = this.t;
            }
        } else if (this.t > this.shut + 10) {
            this.end();
        }
    }

    /** Three knocks: there is nobody. The lamps go out from the door on, and somebody walks past into the room. */
    private void nobody(int k) {
        List<BlockPos> lamps = new ArrayList<>(this.room.lamps);
        Vec3d from = this.outside(0.0);
        lamps.sort(Comparator.comparingDouble(p -> p.getSquaredDistance(from)));
        int each = Math.max(1, 30 / Math.max(1, lamps.size()));
        boolean voices = !Hotel.gentle();
        if (k == 5) {
            for (Lodger l : this.room.here()) {
                Tremble.fright(l, 18.0F);
            }
        }
        for (int i = 0; i < lamps.size(); i++) {
            if (k == 8 + i * each) {
                this.room.light(lamps.get(i), false);
                this.room.sound(lamps.get(i).toCenterPos(), HotelSounds.LAMP_BLINKS, SoundCategory.AMBIENT, 0.7F, 0.85F);
                this.dark.add(lamps.get(i));
            } else if (k == 118 + i * 4 && this.dark.remove(lamps.get(i))) {
                this.room.light(lamps.get(i), true);
            }
        }
        if (this.door.open && k >= 34 && this.clear()) {
            this.door.close();
            this.door.sound(HotelSounds.DOOR_CLOSES, 1.2F, 0.65F);
        }
        Lodger l = this.guest.room == this.room && this.guest.player() != null ? this.guest : this.room.here().isEmpty() ? null : this.room.here().get(0);
        if (voices && l != null) {
            Vec3d back = l.player().getPos().add(Vec3d.fromPolar(0.0F, l.player().getYaw()).multiply(-1.3));
            if (k >= 14 && k <= 84 && k % 12 == 2) {
                this.room.sound(from.lerp(back, (k - 14) / 70.0), SoundEvents.BLOCK_WOOL_STEP, SoundCategory.HOSTILE, 1.3F, 0.55F);
            }
            if (k == 98) {
                this.room.sound(back.add(0.0, 1.5, 0.0), HotelSounds.WHISPER, SoundCategory.HOSTILE, 0.9F, 0.8F);
                Tremble.fright(l, 14.0F);
            }
        }
        if (k == 112) {
            this.guest.supper = 0;
            this.guest.other = false;
            ServerPlayerEntity p = this.guest.player();
            if (p != null) {
                p.sendMessage(Text.translatable("message.dreamrift.hotel.no_supper").formatted(Formatting.GRAY), true);
            }
        }
        if (k > 124 + lamps.size() * 4 && !this.door.open) {
            this.end();
        }
    }

    private boolean clear() {
        for (Lodger l : this.room.stay.lodgers.values()) {
            ServerPlayerEntity p = l.player();
            if (p != null && (this.contains(p.getPos()) || p.getBoundingBox().intersects(new net.minecraft.util.math.Box(this.door.pos).stretch(0.0, 1.0, 0.0).expand(0.35, 0.0, 0.6)))) {
                return false;
            }
        }
        return true;
    }

    /** It is over, or the room is: what stood behind the door is taken away. */
    void end() {
        if (this.over) {
            return;
        }
        boolean waits = this.opened < 0 || !this.other && this.shut < 0 && this.bellhop != null && !this.bellhop.holds().isEmpty();
        if (waits && this.guest.supper > 0) {
            // whoever was not opened to tries a later room; and he who knocks three times does so once
            this.guest.supper = Math.max(this.guest.supper, this.room.number + 1);
            this.guest.other &= !this.other;
        }
        this.over = true;
        if (this.door.open) {
            this.door.close();
        }
        if (this.bellhop != null && this.bellhop.isAlive()) {
            this.bellhop.leave();
        }
        for (BlockPos p : this.dark) {
            this.room.light(p, true);
        }
        this.dark.clear();
        Works.add(new Works.Clear(this.box));
    }

    // ---- for checks

    public boolean over() {
        return this.over;
    }

    public BellhopEntity who() {
        return this.bellhop;
    }

    public RoomDoor door() {
        return this.door;
    }

    public int knocked() {
        return this.knocks;
    }

    /** Ticks since it began, and since the door was opened: -1 if it was not. */
    public int since() {
        return this.t;
    }

    public int openFor() {
        return this.opened < 0 ? -1 : this.t - this.opened;
    }

    public int[] place() {
        return this.box.clone();
    }
}
