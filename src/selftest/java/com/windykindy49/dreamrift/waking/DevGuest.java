package com.windykindy49.dreamrift.waking;

import static com.windykindy49.dreamrift.DevWakingDoor.after;
import static com.windykindy49.dreamrift.DevWakingDoor.check;
import static com.windykindy49.dreamrift.DevWakingDoor.fake;
import static com.windykindy49.dreamrift.DevWakingDoor.note;
import static com.windykindy49.dreamrift.waking.DevScenes.m;
import static com.windykindy49.dreamrift.waking.DevScenes.ready;
import static com.windykindy49.dreamrift.waking.DevScenes.to;
import static com.windykindy49.dreamrift.waking.DevScenes.ww;
import static com.windykindy49.dreamrift.waking.DevWaking.d;
import static com.windykindy49.dreamrift.waking.DevWaking.home;
import static com.windykindy49.dreamrift.waking.DevWaking.ow;
import static com.windykindy49.dreamrift.waking.DevWaking.p;
import static com.windykindy49.dreamrift.waking.DevWaking.sleep;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.List;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

/** The checks of two in one false morning (w18): a friend comes in with a spindle, and there may be two of the friend. */
final class DevGuest {
    private static ServerPlayerEntity friend;

    private DevGuest() {
    }

    private static Guest guest() {
        return m() == null ? null : m().guest(friend.getUuid());
    }

    /** The friend stands by the body in the waking world with a spindle in the hand, and seven apples. */
    private static ActionResult spin() {
        friend.getInventory().clear();
        friend.getInventory().selectedSlot = 0;
        friend.getInventory().setStack(0, new ItemStack(ModItems.DREAM_SPINDLE));
        friend.getInventory().setStack(5, new ItemStack(Items.APPLE, 7));
        friend.clearStatusEffects();
        friend.teleport(ow, home.foot.getX() + 1.5, home.foot.getY(), home.foot.getZ() + 1.5, 90.0F, 0.0F);
        SleepManager.offer(friend, p);
        SleepManager.offer(p, friend);
        SleepingBodyEntity body = SleepManager.body(p.getUuid());
        return UseEntityCallback.EVENT.invoker().interact(friend, ow, Hand.MAIN_HAND, body, null);
    }

    private static Odd eyes(boolean seen) {
        return m().odd.stream().filter(o -> o.what.how == Oddity.How.LOOK && o.seen == seen).findFirst().orElse(null);
    }

    private static int found() {
        return (int)m().odd.stream().filter(o -> o.seen).count();
    }

    static void together(MinecraftServer server) {
        int[] was = new int[6];
        after(5, () -> {
            DevWaking.begin();
            ready(0);
            Morning.forcedOdd = List.of("torch_over", "chest_mirror", "shadow_sun");
            friend = fake(server, "Companion");
            Dreamer f = DreamerState.of(friend);
            f.awakened = true;
            f.rank = Math.max(f.rank, Dreamer.RANK_SLEEPER);
            was[3] = Guest.ONE_IN;
            Guest.ONE_IN = 1;
            Guest.quiet = 60;
        });
        sleep();
        DevWaking.laidOut(170, () -> {
            check("a morning is made ready", () -> m() != null && m().state == Morning.READY);
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
            Morning.forcedOdd = List.of();
        });
        after(30, () -> {
            check("one is in a false morning, and the body lies in the waking world", () -> m().state == Morning.RISEN && SleepManager.body(p.getUuid()) != null);
            check("a friend lays the spindle on it, and comes there", () -> spin() == ActionResult.SUCCESS && WakingWorld.is(friend.getWorld()) && SleepManager.isAsleep(friend) && guest() != null && Morning.in(friend) == m());
            check("with copies of what is theirs, and the friend's body lies by one's own", () -> friend.getInventory().count(Items.APPLE) == 7 && SleepManager.body(friend.getUuid()) != null
                && SleepManager.body(friend.getUuid()).squaredDistanceTo(SleepManager.body(p.getUuid())) < 25.0);
            WakingDoubleEntity he = guest().other;
            note("the friend at " + friend.getPos().subtract(p.getPos()) + ", the other at " + (he == null ? null : he.getPos().subtract(p.getPos()) + " called " + he.getName().getString()));
            check("and there are two of the friend", () -> he != null && he.getWorld() == ww() && friend.getUuid().equals(he.who()) && !he.getName().getString().equals("Companion") && he.getName().getString().length() == 9);
        });
        after(1, () -> {
            // the friend stands before something that is wrong and looks at it
            Odd odd = eyes(false);
            Vec3d at = odd.where.get(0).getCenter().add(m().shot.shift, 0.0, 0.0);
            Vec3d from = Errand.beside(ww(), at, 3.6, friend);
            friend.networkHandler.requestTeleport(from.x, from.y, from.z, 0.0F, 0.0F);
            friend.setPosition(from);
            friend.setYaw(Way.yaw(friend.getEyePos(), at));
            friend.setHeadYaw(friend.getYaw());
            friend.setPitch(Way.pitch(friend.getEyePos(), at));
            was[0] = found();
        });
        after(50, () -> check("what the friend sees is seen for both", () -> found() == was[0] + 1 && m().guests.size() == 1));
        after(1, () -> {
            // one turns one's back on the other of them
            WakingDoubleEntity he = guest().other;
            p.setYaw(Way.yaw(p.getPos(), he.getPos()) + 180.0F);
            p.setHeadYaw(p.getYaw());
            p.setPitch(0.0F);
            friend.setYaw(friend.getYaw() + 180.0F);
            friend.setHeadYaw(friend.getYaw());
            friend.setPitch(80.0F);
            was[1] = found();
        });
        // (one may well find it again a moment later: it is watched whether it was gone at all)
        for (int i = 0; i < 160; i++) {
            int t = i;
            after(1, () -> {
                if (was[4] == 0 && found() < was[1]) {
                    was[4] = 1;
                    note("gone after " + t);
                }
                if (t % 20 == 0) {
                    note("the other: " + guest().other.mind + ", in sight " + Noticing.inSight(p, guest().other.getBoundingBox()) + ", " + m().odd.stream().map(o -> o.what.id + " " + o.seen + " " + o.gaze).toList());
                }
                if (was[4] == 0) {
                    p.setYaw(Way.yaw(p.getPos(), guest().other.getPos()) + 180.0F);
                    p.setHeadYaw(p.getYaw());
                }
            });
        }
        after(1, () -> {
            note("behind one's back: found " + was[1] + " then, " + found() + " now, gone meanwhile " + (was[4] == 1) + "; he is " + guest().other.distanceTo(p) + " blocks away");
            check("behind one's back he takes back what has been found", () -> was[4] == 1);
            check("and goes where one goes", () -> guest().other.distanceTo(p) < 12.0);
            was[2] = found();
            WakingDoubleEntity he = guest().other;
            he.damage(ww().getDamageSources().playerAttack(p), 2.0F);
            check("one strike, and it was not the friend: he comes apart, and one of the things that are wrong with him", () -> he.isRemoved() && guest() != null && guest().other == null && found() == was[2] + 1
                && WakingData.has(d(), "marks", "not_the_one"));
        });
        after(5, () -> {
            check("struck, the friend stays, for there is no other any more", () -> AttackEntityCallback.EVENT.invoker().interact(p, ww(), Hand.MAIN_HAND, friend, null) == ActionResult.PASS && guest() != null);
            Morning.in(friend).leave(friend);
            check("the friend lies down there and wakes by one's bed, with all that was theirs", () -> !SleepManager.isAsleep(friend) && friend.getWorld() == ow && friend.getInventory().count(Items.APPLE) == 7
                && friend.getInventory().count(ModItems.DREAM_SPINDLE) == 1 && guest() == null && m().state == Morning.RISEN);
        });
        after(40, () -> check("and comes again", () -> spin() == ActionResult.SUCCESS && guest() != null && guest().other != null));
        after(5, () -> {
            WakingDoubleEntity he = guest().other;
            check("whoever strikes the friend instead wakes them, and the other is gone too", () -> AttackEntityCallback.EVENT.invoker().interact(p, ww(), Hand.MAIN_HAND, friend, null) == ActionResult.SUCCESS
                && !SleepManager.isAsleep(friend) && friend.getWorld() == ow && he.isRemoved() && m().state == Morning.RISEN);
        });
        after(40, () -> {
            Guest.ONE_IN = 0;
            check("a third time, alone", () -> spin() == ActionResult.SUCCESS && guest() != null && guest().other == null);
        });
        after(5, () -> {
            m().odd.forEach(o -> m().notice(o, p));
            to(p.getPos());
        });
        after(60, () -> {
            check("seen through, it is over for both of them", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow && !SleepManager.isAsleep(friend) && friend.getWorld() == ow);
            check("and the friend has what is theirs", () -> friend.getInventory().count(Items.APPLE) == 7 && !WakingData.peek(DreamerState.of(friend)).contains("stash"));
        });
        // where one is a cat there is no room for two
        after(5, () -> ready(5));
        sleep();
        DevWaking.laidOut(170, () -> SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null));
        after(20, () -> {
            check("into the sixth nobody else can come", () -> m().kind == 6 && m().state == Morning.RISEN && spin() == ActionResult.FAIL && !SleepManager.isAsleep(friend) && friend.getWorld() == ow);
            m().leave(p);
            Guest.ONE_IN = was[3];
            Guest.quiet = Guest.QUIET;
            friend.getInventory().clear();
            WakingData.coin(d(), WakingData.TAKEN, null, null);
        });
        after(10, () -> server.getPlayerManager().remove(friend));
        after(5, DevWaking::end);
    }
}
