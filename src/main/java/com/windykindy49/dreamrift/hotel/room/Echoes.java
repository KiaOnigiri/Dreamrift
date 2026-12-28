package com.windykindy49.dreamrift.hotel.room;

import com.windykindy49.dreamrift.core.Ground;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelEntities;
import com.windykindy49.dreamrift.hotel.HotelParticles;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Lodger;
import com.windykindy49.dreamrift.hotel.Room;
import com.windykindy49.dreamrift.hotel.Trace;
import com.windykindy49.dreamrift.hotel.Tremble;
import com.windykindy49.dreamrift.hotel.entity.EchoEntity;
import java.util.List;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The echo: oneself ten seconds ago. It goes where one went, stops where one stopped and has in its hand what one had. One's own steps are heard behind one, and the prints of one's feet shine on
 * the carpet until it has trodden in them. Whoever goes back over their own track walks into it, and is struck with their own weapon; whoever stands still and lets it come takes it in again.
 */
public final class Echoes {
    /** How near it has to be, and for how long one must have stood still to take it in. */
    public static double REACH = 0.8;
    public static int STANDS = 24;
    /** The least and the most a blow of its does, in halves of a heart, whatever it holds. */
    public static float SOFTEST = 2.0F, HARDEST = 9.0F;

    private Echoes() {
    }

    /** From now on somebody is followed by themselves. */
    public static void follow(Lodger l) {
        if (l.echoes == 0) {
            l.trace.forget();
        }
        l.echoes = 1;
    }

    /** And from now on not any more. */
    public static void leave(Lodger l) {
        if (l.echo != null) {
            l.echo.fade();
            l.echo = null;
        }
        l.echoes = 0;
        l.printed = null;
    }

    /** Whether somebody is followed. */
    public static boolean follows(Lodger l) {
        return l.echoes > 0;
    }

    /** What a blow with this in the hand does, without anybody's strength. */
    public static float weight(ItemStack stack) {
        double d = 1.0;
        for (EntityAttributeModifier m : stack.getAttributeModifiers(EquipmentSlot.MAINHAND).get(EntityAttributes.GENERIC_ATTACK_DAMAGE)) {
            if (m.getOperation() == EntityAttributeModifier.Operation.ADDITION) {
                d += m.getValue();
            }
        }
        return (float)d;
    }

    /** Leaves the print of a foot: it shines for so many ticks. side: 1 for the right one, -1 for the left. */
    public static void print(ServerWorld world, Vec3d at, float yaw, int side, int ticks, boolean past) {
        double a = Math.toRadians(yaw);
        double x = at.x - Math.cos(a) * 0.13 * side, z = at.z - Math.sin(a) * 0.13 * side, y = at.y;
        // (on a carpet, not under it)
        BlockPos on = BlockPos.ofFloored(x, at.y + 0.02, z);
        if (Ground.open(world, on)) {
            y = Math.max(y, on.getY() + Ground.over(world, on));
        }
        // (the speed of it is no speed: it says which way the foot stood, and for how long it is to be seen)
        world.spawnParticles(past ? HotelParticles.PAST_STEP : HotelParticles.STEP, x, y + 0.02, z, 0, -Math.sin(a) * (side > 0 ? 1.0 : 1.5), ticks / 1000.0, Math.cos(a) * (side > 0 ? 1.0 : 1.5), 1.0);
    }

    /** Whoever goes about in a room with the face of a guest who is not there any more gets that of one who is: of somebody who has left nothing is drawn, and it would strike unseen. */
    static void face(Room r, EchoEntity e) {
        List<Lodger> here = r.here();
        if (!here.isEmpty() && here.stream().noneMatch(l -> l.id.equals(e.owner()))) {
            e.as(here.get(0).id, e.style());
        }
    }

    /** Called once a tick for every guest. */
    public static void tick(Lodger l, ServerPlayerEntity p) {
        if (l.echoes == 0) {
            return;
        }
        Room r = l.room;
        if (r == null || r.lane == null || l.crossing() || r.kind.isSafe()) {
            // to a safe place nobody is followed
            if (r != null && !l.crossing()) {
                leave(l);
            } else {
                l.trace.forget();
            }
            return;
        }
        if (r.stay.lucid()) {
            if (l.echo != null) {
                l.echo.stay();
            }
            return;
        }
        l.echoes++;
        // the prints
        if (p.isOnGround() && !p.hasVehicle()) {
            Vec3d at = p.getPos();
            if (l.printed == null || l.printed.squaredDistanceTo(at) > 9.0) {
                l.printed = at;
            } else if (l.printed.squaredDistanceTo(at) > 0.52) {
                Vec3d d = at.subtract(l.printed);
                l.foot = -l.foot;
                print(p.getServerWorld(), at, (float)(MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F, l.foot, Trace.DELAY, false);
                l.printed = at;
            }
        }
        Trace.Step s = l.trace.ago(Trace.DELAY);
        if (s == null || s.room == null || s.room.lane != r.lane || s.is(Trace.LEAPT)) {
            if (l.echo != null) {
                l.echo.fade();
                l.echo = null;
            }
            return;
        }
        Trace.Step before = l.trace.ago(Trace.DELAY + 1);
        double pace = before == null ? 0.0 : Math.hypot(s.x - before.x, s.z - before.z);
        l.echoed += pace;
        if (l.echoed > (s.is(Trace.RUNS) ? 1.7 : 1.25) && !s.is(Trace.SNEAKS)) {
            // one's own steps, behind one
            l.echoed = 0.0;
            p.getWorld().playSound(null, s.x, s.y, s.z, HotelSounds.ECHO_STEPS, SoundCategory.HOSTILE, 0.9F, s.is(Trace.RUNS) ? 1.08F : 1.0F);
        }
        if (s.room.closed()) {
            // it is still in a room that is not there any more: it is heard, and comes in by the door
            return;
        }
        if (l.echo == null || l.echo.isRemoved() || l.echo.going()) {
            l.echo = r.spawn(HotelEntities.ECHO, s.pos(), s.yaw).as(l.id, EchoEntity.ECHO);
            if (s.room == r) {
                p.playSound(HotelSounds.ECHO_COMES, SoundCategory.HOSTILE, 0.7F, 1.0F);
            }
        }
        l.echo.go(s);
        double dx = p.getX() - s.x, dz = p.getZ() - s.z;
        if (s.room == r && dx * dx + dz * dz < REACH * REACH && Math.abs(p.getY() - s.y) < 1.5) {
            meets(l, p, s);
        }
    }

    private static void meets(Lodger l, ServerPlayerEntity p, Trace.Step s) {
        if (l.still >= STANDS || p.hasVehicle()) {
            // where one stands is where it was going
            l.echo.fade();
            l.echo = null;
            l.trace.forget();
            p.playSound(HotelSounds.ECHO_RETURNS, SoundCategory.HOSTILE, 0.8F, 1.0F);
            p.getServerWorld().spawnParticles(com.windykindy49.dreamrift.registry.ModParticles.DREAM_DUST, p.getX(), p.getBodyY(0.5), p.getZ(), 10, 0.25, 0.5, 0.25, 0.01);
            Hotel.grant(p, "echo_returned");
            return;
        }
        l.echo.strike();
        strike(l, p, s.pos(), s.hand, !l.guest().met("echo"));
        l.echo.fade();
        l.echo = null;
        l.trace.forget();
        Staff.met(p, "echo");
    }

    /** Somebody is struck by themselves. light: for the first time, that costs a fright and nothing else. */
    public static void strike(Lodger l, ServerPlayerEntity p, Vec3d from, ItemStack with, boolean light) {
        p.getWorld().playSound(null, p.getX(), p.getY(), p.getZ(), HotelSounds.ECHO_STRIKES, SoundCategory.HOSTILE, 1.1F, 1.0F);
        Tremble.fright(l, 18.0F);
        if (p.isCreative() || p.isSpectator()) {
            return;
        }
        if (!light) {
            float by = MathHelper.clamp(weight(with), SOFTEST, HARDEST);
            p.damage(p.getDamageSources().mobAttack(null), Hotel.gentle() ? by / 3.0F : by);
        }
        Vec3d d = p.getPos().subtract(from).multiply(1.0, 0.0, 1.0);
        d = d.lengthSquared() < 1.0E-4 ? Vec3d.fromPolar(0.0F, p.getYaw()).multiply(-1.0) : d.normalize();
        p.setVelocity(d.x * 0.5, 0.28, d.z * 0.5);
        p.velocityModified = true;
    }
}
