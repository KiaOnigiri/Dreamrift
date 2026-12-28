package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.in;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;
import static com.windykindy49.dreamrift.quiet.DevQuiet.sit;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.quiet.entity.CockerelEntity;
import com.windykindy49.dreamrift.quiet.entity.PillowShotEntity;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.village.VillagerProfession;

/** q6: the First Cockerel. How he comes, how each of the three ways stops his crow, what harms him and what does not, how he is beaten, and what it is when he crows for the third time. */
final class DevQuietCock {
    static BlockPos b, chair;
    static ServerPlayerEntity p;
    static Duty duty;
    static CockerelEntity cock;
    static float was, health;
    static int times;

    private DevQuietCock() {
    }

    private static boolean keep(boolean what) {
        ((Sleeper)duty.ward).depth = Math.max(80.0F, ((Sleeper)duty.ward).depth);
        p.setHealth(p.getMaxHealth());
        return what;
    }

    private static void near(double far) {
        // on the ground before him, looking up into his face
        float yaw = cock.bodyYaw * 0.017453292F;
        Vec3d at = cock.getPos().add(-Math.sin(yaw) * far, 0.0, Math.cos(yaw) * far), floor = Daybreak.under(duty, new Vec3d(at.x, duty.island.here.getY() + 1.0, at.z));
        Vec3d to = floor == null ? at : floor, off = cock.beak().subtract(to.add(0.0, p.getStandingEyeHeight(), 0.0));
        p.teleport(duty.world, to.x, to.y, to.z, (float)(Math.atan2(off.z, off.x) * 57.2957795) - 90.0F, (float)(-Math.atan2(off.y, off.horizontalLength()) * 57.2957795));
    }

    private static void looks(Vec3d at) {
        Vec3d off = at.subtract(p.getEyePos());
        p.teleport(duty.world, p.getX(), p.getY(), p.getZ(), (float)(Math.atan2(off.z, off.x) * 57.2957795) - 90.0F, (float)(-Math.atan2(off.y, off.horizontalLength()) * 57.2957795));
    }

    private static boolean clear(Vec3d from, Vec3d to) {
        return duty.world.raycast(new net.minecraft.world.RaycastContext(from, to, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, p)).getType() == net.minecraft.util.hit.HitResult.Type.MISS;
    }

    /** One goes to where one sees his beak from the ground; false if there is no such place about the house. */
    private static boolean sight() {
        for (double far = 6.0; far <= 16.0; far += 1.0) {
            for (int n = 0; n < 24; n++) {
                double x = Math.cos(n * Math.PI / 12.0), z = Math.sin(n * Math.PI / 12.0);
                Vec3d at = Daybreak.under(duty, new Vec3d(cock.getX() + x * far, duty.island.here.getY() + 1.0, cock.getZ() + z * far));
                if (at == null || at.y > duty.island.here.getY() + 1.6) {
                    continue;
                }
                Vec3d eye = at.add(0.0, p.getStandingEyeHeight(), 0.0), beak = cock.getPos().add(x * 1.2, 4.0, z * 1.2);
                if (clear(eye, beak) && clear(eye.add(0.0, 0.5, 0.0), beak.add(0.0, 0.3, 0.0))) {
                    p.teleport(duty.world, at.x, at.y, at.z, 0.0F, 0.0F);
                    looks(beak);
                    note("one sees his beak from " + far + " off");
                    return true;
                }
            }
        }
        return false;
    }

    private static void night(MinecraftServer server, String what) {
        after(2, () -> {
            DevSelfTest.night();
            sit(p, chair);
        });
        until(what + ": one nods off", 3000, () -> in(p));
        after(3, () -> {
            duty = Duty.of(p.getUuid());
            p.stopRiding();
            duty.ticks = duty.start(duty.hours) - 6;
        });
        until(what + ": at six he comes", 60, () -> keep(duty.cock != null));
        after(1, () -> {
            cock = duty.cock;
            times = 0;
            check("from the east, and from where he goes about by himself: " + cock.getPos().subtract(Vec3d.ofBottomCenter(duty.island.here)), cock.getX() > duty.island.here.getX() + 28.0
                && (cock.getBlockX() >> 4) - (duty.island.here.getX() >> 4) <= 2);
        });
        until(what + ": he sits down on the roof", 260, () -> keep(cock.state() == CockerelEntity.PERCHES || cock.state() == CockerelEntity.BREATHES));
    }

    static void script(MinecraftServer server) {
        after(1, () -> {
            DevSelfTest.night();
            b = new BlockPos(3900, 150, 600);
            DevHouses.hold(ow, b, true);
            DevHouses.land(ow, b, 33);
            DevHouses.room(ow, b, true);
            chair = DevHouses.bed(ow, b.add(-1, 0, -2));
            DevHouses.sleeper(ow, b.add(-1, 0, -2), false, VillagerProfession.FARMER);
            ow.setBlockState(b.add(5, 0, 5), Blocks.TORCH.getDefaultState());
            p = DevQuiet.guest(server, "Crower", b);
            Quiet.data(DreamerState.of(p)).putInt(Quiet.CRADLES, 1);
            p.getInventory().setStack(4, new ItemStack(Items.STRING, 8));
            p.getInventory().setStack(5, new ItemStack(Items.RED_CARPET, 8));
        });
        night(server, "the first");
        after(1, () -> {
            check("over the house: " + cock.getPos().subtract(Vec3d.ofBottomCenter(duty.island.here)), cock.getY() > duty.island.here.getY() + 3.9 && Math.hypot(cock.getX() - duty.head().x, cock.getZ() - duty.head().z) < 9.0);
            check("no guard stirs while he is there", Foes.boss(cock) && Foes.hushed(duty.world, duty.head()));
            health = cock.getHealth();
            was = duty.ward.left();
        });
        // ---- the first crow: nobody does anything
        until("he draws breath", 40, () -> cock.state() == CockerelEntity.BREATHES);
        after(20, () -> {
            check("nothing harms him now", !cock.damage(p.getDamageSources().playerAttack(p), 20.0F) && cock.getHealth() == health);
            cock.setHealth(cock.getMaxHealth() * 0.4F);
            near(5.0);
        });
        until("he crows", 140, () -> cock.crowed() == 1 || !keep(true));
        after(1, () -> {
            check("and he is the stronger for it, since nobody has stopped him: " + cock.getHealth() + " of " + cock.getMaxHealth(), Math.abs(cock.getHealth() - cock.getMaxHealth() * (0.4 + CockerelEntity.REVIVES)) < 0.5);
            health = cock.getHealth();
            check("they sleep the less for it: " + duty.ward.left(), duty.ward.left() <= 0.62F && duty.phase == Duty.RUNS);
            check("and the lamps about the house have gone out", !duty.world.getBlockState(duty.island.dreamt(b.add(5, 0, 5))).isOf(Blocks.TORCH));
        });
        until("then he comes down himself", 120, () -> keep(cock.state() == CockerelEntity.STANDS));
        after(1, () -> {
            check("and stands on the ground: " + cock.getPos().subtract(Vec3d.ofBottomCenter(duty.island.here)), cock.getY() < duty.island.here.getY() + 2.5 && Daybreak.holds(duty, cock.getPos()));
            float left = duty.ward.left();
            check("there he can be struck", cock.damage(p.getDamageSources().playerAttack(p), 8.0F) && cock.getHealth() < health);
            check("and hardly anybody hears that through his feathers: " + (left - duty.ward.left()), duty.ward.left() > left - 0.005F);
            check("but not by a guard, nor by a fall", !cock.damage(duty.world.getDamageSources().generic(), 8.0F));
            near(4.0);
            times = 0;
        });
        until("he does all three: pecks, stamps, beats his wings", 1600, () -> {
            times |= cock.state() == CockerelEntity.PECKS ? 1 : cock.state() == CockerelEntity.STOMPS ? 2 : cock.state() == CockerelEntity.FLAPS ? 4 : 0;
            if (duty.ticks % 60 == 0) {
                near(times == 1 ? 8.0 : 4.0);
            }
            if (cock.state() == CockerelEntity.STANDS || cock.state() == CockerelEntity.PECKS) {
                // (he has all the time he needs for it)
                keep(true);
            }
            return keep(times == 7) || cock.crowed() > 1;
        });
        after(1, () -> note("what he has done by then: " + times + ", he is " + cock.state() + ", has crowed " + cock.crowed()));
        // ---- a pillow
        until("he is on the roof again", 1400, () -> keep(cock.state() == CockerelEntity.BREATHES));
        after(2, () -> check("from the ground one sees his beak", sight()));
        // (he turns to whoever stands there)
        until("he looks that way", 60, () -> {
            looks(cock.beak().add(0.0, 0.25, 0.0));
            return keep(cock.since > 12 && clear(p.getEyePos(), cock.beak()) && cock.beak().subtract(cock.getPos()).multiply(1.0, 0.0, 1.0).normalize().dotProduct(p.getPos().subtract(cock.getPos()).multiply(1.0, 0.0, 1.0).normalize()) > 0.97);
        });
        after(1, () -> PillowShotEntity.thrown(p, new ItemStack(QuietThings.PILLOW)));
        until("a pillow in his beak, and there is no crow", 40, () -> {
            for (PillowShotEntity e : duty.world.getEntitiesByClass(PillowShotEntity.class, new net.minecraft.util.math.Box(cock.getPos(), cock.getPos()).expand(20.0), e -> true)) {
                note("the pillow is at " + e.getPos().subtract(cock.getPos()) + (e.home() ? ", on its way back" : "") + "; he is " + cock.state() + " since " + cock.since + ", his beak " + cock.beak().subtract(cock.getPos()));
            }
            return keep(cock.state() == CockerelEntity.CHOKES && cock.stuffed());
        });
        until("he falls off the roof", 60, () -> keep(cock.state() == CockerelEntity.LIES));
        after(4, () -> {
            health = cock.getHealth();
            float all = cock.getMaxHealth();
            cock.timeUntilRegen = 0;
            cock.damage(p.getDamageSources().playerAttack(p), 10.0F);
            check("lying there he feels it the more: " + (health - cock.getHealth()) + " of " + all, health - cock.getHealth() > 10.0F);
        });
        until("the pillow comes back into one's hands", 160, () -> keep(p.getInventory().count(QuietThings.PILLOW) >= 2));
        // ---- a thread: he has learnt about pillows
        until("and up again", 1400, () -> keep(cock.state() == CockerelEntity.BREATHES && cock.since > 12));
        after(1, () -> {
            near(7.0);
            check("a second pillow he spits out", !cock.stuff(p, cock.beak()) && cock.state() == CockerelEntity.BREATHES);
            check("a thread goes about his neck", cock.noose(p) && cock.puller() == p);
        });
        until("and he is pulled down by it", 90, () -> {
            cock.pulls(p);
            return keep(cock.state() == CockerelEntity.LIES);
        });
        // ---- a cloth
        until("once more", 1400, () -> keep(cock.state() == CockerelEntity.BREATHES && cock.since > 12));
        after(1, () -> {
            check("from down there it cannot be thrown over his head", p.squaredDistanceTo(cock) < 60.0 || !cock.covers(p, 14));
            p.teleport(duty.world, cock.getX() + 1.5, cock.getY(), cock.getZ(), 90.0F, -20.0F);
            check("up there it can", cock.covers(p, 14) && cock.cloth() == 14 && cock.state() == CockerelEntity.CHOKES);
        });
        until("and he drops off, and off the roof", 60, () -> keep(cock.state() == CockerelEntity.LIES));
        after(2, () -> {
            cock.timeUntilRegen = 0;
            cock.damage(p.getDamageSources().playerAttack(p), 1000.0F);
            check("he has had enough", cock.state() == CockerelEntity.BEATEN && cock.isAlive());
        });
        after(3, () -> check("it is remembered", DreamerState.of(p).count(Quiet.COCKERELS) == 1));
        until("the sun is up", CockerelEntity.GIVES + 30, () -> duty.phase == Duty.ENDS && duty.well);
        until("one wakes", 300, () -> !in(p));
        after(3, () -> {
            check("with a weathervane", p.getInventory().count(QuietThings.TROPHY) == 1);
            check("a week without a care for whoever has slept", !ow.getEntitiesByClass(net.minecraft.entity.passive.VillagerEntity.class, new net.minecraft.util.math.Box(b).expand(8.0), Restless::well).isEmpty());
            p.stopRiding();
        });
        // ---- and three crows
        after(20, () -> { });
        night(server, "the second");
        until("he crows for the third time, and everybody is awake", 3200, () -> {
            p.setHealth(p.getMaxHealth());
            if (cock.crowed() < CockerelEntity.THIRD) {
                // (somebody draws their blanket up again and again)
                ((Sleeper)duty.ward).depth = Math.max(24.0F, ((Sleeper)duty.ward).depth);
            }
            return duty.phase != Duty.RUNS;
        });
        after(1, () -> note("he is " + cock.state() + ", has crowed " + cock.crowed() + ", the phase is " + duty.phase + (duty.well ? ", well" : ", not well") + ", left " + duty.ward.left()));
        after(1, () -> check("that was that", !duty.well && cock.crowed() == CockerelEntity.THIRD && duty.ward.left() <= 0.0F));
        until("one is awake as well", 300, () -> !in(p));
        after(2, () -> p.stopRiding());
    }
}
