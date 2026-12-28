package com.windykindy49.dreamrift.hotel;

import com.windykindy49.dreamrift.hotel.entity.BellhopEntity;
import com.windykindy49.dreamrift.hotel.entity.BillEntity;
import com.windykindy49.dreamrift.hotel.entity.CartEntity;
import com.windykindy49.dreamrift.hotel.entity.ClockHandEntity;
import com.windykindy49.dreamrift.hotel.entity.ManagerEntity;
import com.windykindy49.dreamrift.hotel.room.Echoes;
import com.windykindy49.dreamrift.hotel.room.Fight;
import java.util.List;
import java.util.Random;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * A guest who fights the master of the house like somebody who has read the chapter about him and is neither quick nor careless: they walk, run, leap and fall as a player does, see what he is about to
 * do some ticks late, and now and then do not see it at all. For the checks, to learn how long it takes and what it costs.
 */
final class HotelFencer {
    /** For how many ticks they have seen something before their feet do anything about it. */
    private static final int LATE = 5;
    private final HotelBot b;
    private final Fight f;
    private final Random random;
    /** Out of a hundred, how often they do the right thing when he raises his cane or goes down on his knees. */
    private final int minds;
    private double vy, kx, kz;
    private boolean ground = true, heeds = true;
    private int knocked = -100, struck = -100, ringT = -1, act = -1, side = 1;
    private Vec3d ringAt;
    private float health;
    float lost, dealt;
    int hits, leaps, ticks, winds, bills, rings;
    /** Golden apples on them, as anybody has who goes there prepared: eaten when it gets close. */
    int apples, eaten;
    boolean asleep;

    HotelFencer(HotelBot b, Fight f, int minds, long seed) {
        this.b = b;
        this.f = f;
        this.minds = minds;
        this.random = new Random(seed);
        this.health = b.p.getHealth();
    }

    private ServerWorld w() {
        return this.b.p.getServerWorld();
    }

    private boolean free(double x, double y, double z) {
        return HotelBot.free(this.w(), x, y, z);
    }

    /** One tick of it. */
    void tick() {
        ManagerEntity boss = this.f.boss();
        Lodger l = this.b.lodger();
        if (l == null || l.crossing() || !this.b.p.isAlive()) {
            return;
        }
        this.ticks++;
        this.b.live();
        float now = this.b.p.getHealth();
        if (now < this.health - 0.01F) {
            this.lost += this.health - now;
            this.hits++;
            // thrown back a little by every blow
            Vec3d away = this.b.p.getPos().subtract(boss.getPos()).multiply(1.0, 0.0, 1.0).normalize();
            this.kx = away.x * 0.35;
            this.kz = away.z * 0.35;
            this.vy = Math.max(this.vy, 0.3);
        }
        if (now <= 8.0F && this.apples > 0) {
            this.apples--;
            this.eaten++;
            now = Math.min(this.b.p.getMaxHealth(), now + 8.0F);
            this.b.p.setHealth(now);
        }
        this.health = now;
        Vec3d at = this.b.p.getPos(), m = boss.getPos();
        Vec3d d = at.subtract(m).multiply(1.0, 0.0, 1.0);
        double far = d.length();
        Vec3d dir = far < 0.05 ? new Vec3d(0.0, 0.0, -1.0) : d.normalize(), face = Vec3d.fromPolar(0.0F, boss.getYaw()), across = new Vec3d(-dir.z, 0.0, dir.x);
        int act = boss.act(), t = boss.since();
        if (act != this.act) {
            this.act = act;
            this.winds += act == ManagerEntity.WINDS ? 1 : 0;
            this.bills += act == ManagerEntity.BILLS ? 1 : 0;
            this.rings += act == ManagerEntity.RINGS ? 1 : 0;
            this.heeds = this.random.nextInt(100) < this.minds;
            this.side = this.random.nextBoolean() ? 1 : -1;
        }
        Vec3d goal = m.add(dir.multiply(2.7));
        double pace = HotelBot.WALK;
        boolean leap = false;
        if (boss.open()) {
            goal = m.add(face.multiply(2.2));
            pace = HotelBot.RUN;
            if (t > LATE && far < 3.6 && boss.before(at) && this.ticks - this.struck >= 13) {
                this.struck = this.ticks;
                float by = Echoes.weight(this.b.p.getMainHandStack());
                float before = this.f.life();
                this.swing(boss, by);
                this.dealt += before - this.f.life();
            }
        } else if (act == ManagerEntity.SWEEPS && t >= LATE && t < 18 && this.heeds) {
            goal = m.add(dir.multiply(6.0));
            pace = HotelBot.RUN;
        } else if (act == ManagerEntity.WINDS && t > LATE && this.heeds) {
            // round to where his door is
            goal = m.add(face.multiply(2.6));
            pace = HotelBot.RUN;
        } else if (act == ManagerEntity.BILLS && this.heeds || !this.w().getEntitiesByClass(BillEntity.class, new Box(at, at).expand(4.0), e -> true).isEmpty()) {
            goal = at.add(across.multiply(this.side * 3.0));
            pace = HotelBot.RUN;
            if (this.ticks % 17 == 0) {
                this.side = -this.side;
            }
        }
        // the cart comes from behind: out of its way
        for (CartEntity c : this.w().getEntitiesByClass(CartEntity.class, new Box(at, at).expand(12.0, 4.0, 12.0), e -> true)) {
            Vec3d v = at.subtract(c.getPos()).multiply(1.0, 0.0, 1.0);
            if (v.length() < 8.0 && this.minds > this.random.nextInt(120)) {
                goal = at.add(across.multiply(this.side * 4.0));
                pace = HotelBot.RUN;
            }
        }
        for (BellhopEntity h : this.w().getEntitiesByClass(BellhopEntity.class, new Box(at, at).expand(4.0), e -> e.state() == BellhopEntity.ASKS)) {
            if (this.b.count(HotelItems.TIP) > 0) {
                int slot = this.b.p.getInventory().selectedSlot;
                this.b.p.getInventory().selectedSlot = this.b.p.getInventory().getSlotWithStack(new net.minecraft.item.ItemStack(HotelItems.TIP)) % 9;
                this.b.touch(h);
                this.b.p.getInventory().selectedSlot = slot;
            }
        }
        // a ring in the floor
        if (act == ManagerEntity.STAMPS && t == 19) {
            this.ringAt = m;
            this.ringT = 0;
        } else if (this.ringT >= 0) {
            this.ringT++;
            double r = 1.4 + 0.62 * this.ringT, q = at.subtract(this.ringAt).horizontalLength();
            if (r > 40.0) {
                this.ringT = -1;
            } else if (q > r && q - r < 0.62 * 4 && this.heeds) {
                leap = true;
            }
        }
        // the hand of the dial
        for (ClockHandEntity h : this.w().getEntitiesByClass(ClockHandEntity.class, new Box(m, m).expand(6.0), e -> true)) {
            Vec3d a = h.across(at);
            if (a.z > 2.0 && a.x > -0.2 && a.x < 1.6 && this.random.nextInt(100) < this.minds) {
                leap = true;
            }
        }
        if (!boss.open() && far < 3.7 && this.ticks - this.knocked >= 10 && act != ManagerEntity.RISES && act != ManagerEntity.BOWS) {
            this.knocked = this.ticks;
            this.swing(boss, Echoes.weight(this.b.p.getMainHandStack()));
        }
        this.body(at, goal, pace, leap);
        this.b.look(boss.getPos().add(0.0, 2.0, 0.0));
    }

    private void swing(ManagerEntity boss, float by) {
        this.b.p.swingHand(Hand.MAIN_HAND);
        boss.damage(this.b.p.getDamageSources().playerAttack(this.b.p), by);
    }

    private void body(Vec3d at, Vec3d goal, double pace, boolean leap) {
        // (somebody else has put them somewhere)
        double x = at.x, y = at.y, z = at.z;
        boolean wet = this.w().getFluidState(net.minecraft.util.math.BlockPos.ofFloored(x, y + 0.2, z)).isIn(net.minecraft.registry.tag.FluidTags.WATER);
        this.ground = !this.free(x, y - 0.06, z);
        if (this.ground && this.vy <= 0.0) {
            this.vy = 0.0;
            if (leap) {
                this.vy = 0.42;
                this.leaps++;
            }
        } else {
            this.vy = (this.vy - 0.08) * 0.98;
        }
        Vec3d to = goal.subtract(at).multiply(1.0, 0.0, 1.0);
        double most = wet ? pace * 0.6 : pace, l = to.length();
        double dx = l < 0.05 ? 0.0 : to.x / l * Math.min(l, most), dz = l < 0.05 ? 0.0 : to.z / l * Math.min(l, most);
        dx += this.kx;
        dz += this.kz;
        this.kx *= 0.7;
        this.kz *= 0.7;
        // not off the edge of what there is of a floor
        if (this.ground && this.vy == 0.0 && this.free(x + dx * 2.0, y - 0.6, z + dz * 2.0) && this.minds > 20) {
            dx = this.kx;
            dz = this.kz;
        }
        if (this.free(x + dx, y, z)) {
            x += dx;
        }
        if (this.free(x, y, z + dz)) {
            z += dz;
        }
        double fall = this.vy;
        while (Math.abs(fall) > 1.0E-6) {
            double s = MathHelper.clamp(fall, -0.05, 0.05);
            if (!this.free(x, y + s, z)) {
                this.vy = 0.0;
                break;
            }
            y += s;
            fall -= s;
        }
        this.b.moveTo(new Vec3d(x, y, z), this.b.p.getYaw(), 0.0F);
        this.b.p.setOnGround(this.vy == 0.0);
    }

    static List<HotelFencer> of(Fight f, int minds, HotelBot... all) {
        List<HotelFencer> out = new java.util.ArrayList<>();
        for (int i = 0; i < all.length; i++) {
            out.add(new HotelFencer(all[i], f, minds, 77L + i));
        }
        return out;
    }

    @Override
    public String toString() {
        return this.b.p.getGameProfile().getName() + ": " + this.hits + " blows, " + Math.round(this.lost) + " halves of a heart, " + this.leaps + " leaps, " + this.eaten + " apples, took " + Math.round(this.dealt) + " from him, saw him at his watch " + this.winds + " times, at his bills " + this.bills + ", ring " + this.rings;
    }
}
