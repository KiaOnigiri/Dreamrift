package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.countItem;
import static com.windykindy49.dreamrift.DevSelfTest.d;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.Inner;
import com.windykindy49.dreamrift.core.Nightmares;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Slumber;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.entity.DoubleEntity;
import com.windykindy49.dreamrift.entity.DreamMoteEntity;
import com.windykindy49.dreamrift.entity.RiftEntity;
import com.windykindy49.dreamrift.item.DreamFragmentItem;
import com.windykindy49.dreamrift.plane.Doubles;
import com.windykindy49.dreamrift.plane.Nights;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.plane.PlaneField;
import com.windykindy49.dreamrift.registry.ModEffects;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * The checks of the double and of the dream within a dream: what way is remembered and what is not, where the double stands, how it
 * runs, who is at the end first and what comes of it; and the second rift, the dream that hangs behind it the other way up, what lies
 * in it, the ways out of it, and that weight runs the other way nowhere else.
 */
final class DevSelfTest5m {
    private static ServerPlayerEntity p;
    private static ServerWorld ow, plane, dreams;
    private static int Y, level;
    private static BlockPos home, bank;
    private static DoubleEntity shade;
    private static CowEntity cow;
    private static List<Vec3d> walked;
    private static boolean ok;
    private static int motesBelow;

    private DevSelfTest5m() {
    }

    private static void force(double x, double z, int rad, boolean on) {
        int cx = MathHelper.floor(x) >> 4, cz = MathHelper.floor(z) >> 4;
        for (int dz = -rad; dz <= rad; dz++) {
            for (int dx = -rad; dx <= rad; dx++) {
                plane.setChunkForced(cx + dx, cz + dz, on);
                if (on) {
                    plane.getChunk(cx + dx, cz + dz);
                }
            }
        }
    }

    private static void stand(double x, double z) {
        p.teleport(plane, x, com.windykindy49.dreamrift.plane.PlaneField.level(net.minecraft.util.math.MathHelper.floor(x), net.minecraft.util.math.MathHelper.floor(z)) + 1.0, z, 0.0F, 0.0F);
        p.setOnGround(true);
    }

    /** A way down the stream from the bank, a spot every four blocks, as long as it runs. */
    private static List<Vec3d> downstream(int spots) {
        List<Vec3d> out = new ArrayList<>();
        double x = bank.getX() + 0.5, z = bank.getZ() + 0.5;
        // (the way lies at the height the plane has at each of its spots, not at one height)
        out.add(new Vec3d(x, PlaneField.level(MathHelper.floor(x), MathHelper.floor(z)) + 1.0, z));
        for (int n = 1; n < spots; n++) {
            Vec3d flow = PlaneField.flow(x, z);
            if (flow.lengthSquared() < 1.0e-8) {
                break;
            }
            flow = flow.normalize().multiply(4.0);
            BlockPos next = PlaneField.nearestStream(MathHelper.floor(x + flow.x), MathHelper.floor(z + flow.z), 4);
            if (next == null) {
                break;
            }
            x = next.getX() + 0.5;
            z = next.getZ() + 0.5;
            out.add(new Vec3d(x, PlaneField.level(MathHelper.floor(x), MathHelper.floor(z)) + 1.0, z));
        }
        return out;
    }

    private static void sleepAndGoOut() {
        p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
        p.removeStatusEffect(ModEffects.WEARINESS);
        SleepManager.fallAsleep(p, false);
    }

    private static boolean open(BlockPos pos) {
        return dreams.getBlockState(pos).getCollisionShape(dreams, pos).isEmpty();
    }

    static void script(MinecraftServer server) {
        final NbtList[] put = new NbtList[1];
        after(5, () -> {
            p = DevSelfTest.p;
            ow = DevSelfTest.ow;
            Y = DevSelfTest.Y;
            home = DevSelfTest.home;
            level = PlaneField.LEVEL;
            plane = Plane.world(server);
            dreams = DreamWorld.world(server);
            if (SleepManager.isAsleep(p)) {
                SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            }
            p.clearStatusEffects();
            DevSelfTest.day();
            Rules.set(Rules.Mode.WAR);
            Nights.forced = 0;
            Nightmares.quiet = true;
            Dreamer d = d();
            d.badDream = false;
            d.nightmare = "";
            d.memory = new NbtCompound();
            d.counters.remove("doubles_beaten");
            d.counters.remove("inner_dreams");
            d.known.removeIf(k -> k.equals("entry.double") || k.equals("entry.inner_dream"));
            put[0] = p.getInventory().writeNbt(new NbtList());
            p.getInventory().clear();
            Doubles.reset();
            check("the book has pages for the double and for the dream within a dream", Sonnik.ENTRIES.contains("double") && Sonnik.ENTRIES.contains("inner_dream"));
            sleepAndGoOut();
        });
        after(30, () -> Plane.enter(p, d()));
        after(70, () -> {
            ok = SleepManager.isDreaming(p) && Plane.is(p.getWorld());
            bank = ok ? PlaneField.nearestStream(p.getBlockX(), p.getBlockZ(), 64) : null;
            ok &= bank != null;
            check("the dreamer is out on the plane, by a stream", ok);
            if (!ok) {
                return;
            }
            // (the nearest may lie in a backwater, or a little above one, and carries nobody far: then one that does)
            walked = downstream(30);
            for (int k = 0; k < 90 && !(walked.size() == 30 && Doubles.worth(walked)); k++) {
                BlockPos other = PlaneField.nearestStream(p.getBlockX() + (int)(Math.cos(k * 2.4) * (40 + k * 8)), p.getBlockZ() + (int)(Math.sin(k * 2.4) * (40 + k * 8)), 48);
                if (other != null) {
                    bank = other;
                    walked = downstream(30);
                }
            }
            force(bank.getX(), bank.getZ(), 8, true);
            check("the stream runs on a hundred blocks from there", walked.size() == 30 && Doubles.worth(walked));
            ok = walked.size() == 30;
            if (!ok) {
                return;
            }
            // ---- a way is remembered as it is walked: a spot for every three blocks gone, and nothing for standing still
            Dreamer d = d();
            d.memory.remove("walk_today");
            stand(walked.get(0).x, walked.get(0).z);
            Doubles.remember(p, d);
            Doubles.remember(p, d);
            int one = d.memory.getCompound("walk_today").getLongArray("way").length;
            stand(walked.get(0).x + 1.0, walked.get(0).z);
            Doubles.remember(p, d);
            int still = d.memory.getCompound("walk_today").getLongArray("way").length;
            for (int n = 1; n < 6; n++) {
                stand(walked.get(n).x, walked.get(n).z);
                Doubles.remember(p, d);
            }
            int six = d.memory.getCompound("walk_today").getLongArray("way").length;
            // in the air nothing is remembered
            p.setOnGround(false);
            stand(walked.get(6).x, walked.get(6).z);
            p.setOnGround(false);
            Doubles.remember(p, d);
            int air = d.memory.getCompound("walk_today").getLongArray("way").length;
            p.setOnGround(true);
            // a step too long to be a step: the way before it is forgotten
            stand(walked.get(12).x, walked.get(12).z);
            Doubles.remember(p, d);
            int broken = d.memory.getCompound("walk_today").getLongArray("way").length;
            check("a way is remembered as it is walked on the ground: a spot for every three blocks; one that is carried further than a step begins the way anew", one == 1 && still == 1 && six == 6
                && air == 6 && broken == 1);
            // ---- a short walk is not worth a double
            d.memory.remove("walk_today");
            for (int n = 0; n < 5; n++) {
                stand(walked.get(n).x, walked.get(n).z);
                Doubles.remember(p, d);
            }
            d.dreamsThisSleep = 40;
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            check("a walk of a few steps leaves no way for a double", !Doubles.waiting(d()) && !d().memory.contains("walk_today"));
            sleepAndGoOut();
        });
        after(30, () -> {
            if (ok) {
                Plane.enter(p, d());
            }
        });
        after(70, () -> {
            if (!ok) {
                return;
            }
            // ---- the whole way, and twenty dreams gathered in that sleep
            Dreamer d = d();
            check("no double stands on the plane for one who has no way behind them", Doubles.of(p.getUuid()) == null);
            d.memory.remove("walk_today");
            for (Vec3d at : walked) {
                stand(at.x, at.z);
                Doubles.remember(p, d);
            }
            d.dreamsThisSleep = 20;
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            NbtCompound was = d.memory.getCompound("walk_before");
            check("a long walk is kept for the next time, with half the dreams of that sleep", Doubles.waiting(d) && was.getLongArray("way").length == 30 && was.getInt("dreams") == 10);
            sleepAndGoOut();
        });
        after(30, () -> {
            if (ok) {
                Plane.enter(p, d());
            }
        });
        after(70, () -> {
            if (!ok) {
                return;
            }
            stand(walked.get(0).x + 3.0, walked.get(0).z);
        });
        after(50, () -> {
            if (!ok) {
                return;
            }
            shade = Doubles.of(p.getUuid());
            ok = shade != null;
            check("the next time out, one's double stands where the way began, and waits", ok && shade.getPos().distanceTo(walked.get(0)) < 1.5 && !shade.isRunning() && p.getUuid().equals(shade.getWho())
                && shade.getHow().equals(DoubleEntity.HOW) && Sonnik.knows(d(), "double"));
            if (!ok) {
                return;
            }
            // ---- touched, it runs the way
            shade.interact(p, Hand.MAIN_HAND);
        });
        after(60, () -> {
            if (!ok) {
                return;
            }
            double gone = shade.getPos().distanceTo(walked.get(0));
            double off = Double.MAX_VALUE;
            for (int n = 1; n < walked.size(); n++) {
                Vec3d a = walked.get(n - 1), b = walked.get(n), ab = b.subtract(a);
                double t = MathHelper.clamp(shade.getPos().subtract(a).dotProduct(ab) / ab.lengthSquared(), 0.0, 1.0);
                off = Math.min(off, shade.getPos().distanceTo(a.add(ab.multiply(t))));
            }
            Dreamrift.LOG.info("SELFTEST note: the double has gone " + gone + " in sixty ticks, and is " + off + " off the way");
            check("touched by its own dreamer it runs the way that was walked, at its own pace", shade.isRunning() && !shade.arrived() && gone > 9.0 && gone < 16.0 && off < 0.05);
            // ---- the dreamer is at the end first
            p.getInventory().clear();
            Vec3d end = walked.get(walked.size() - 1);
            stand(end.x + 1.0, end.z);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            check("the dreamer who is at the end of the way before it has the dreams it carried; the double is gone, and that way is not run again", shade.isRemoved() && countItem(ModItems.DREAM) == 10
                && d.count("doubles_beaten") == 1 && !Doubles.waiting(d) && Doubles.of(p.getUuid()) == null);
            p.getInventory().clear();
            // ---- and when the double is there first
            NbtCompound was = d.memory.getCompound("walk_before");
            was.putBoolean("run", false);
            d.memory.put("walk_before", was);
            stand(walked.get(0).x + 3.0, walked.get(0).z);
        });
        after(50, () -> {
            if (!ok) {
                return;
            }
            shade = Doubles.of(p.getUuid());
            ok = shade != null;
            if (!ok) {
                check("the double stands again for a way not yet run", false);
                return;
            }
            shade.interact(p, Hand.MAIN_HAND);
            shade.hurry();
        });
        after(Doubles.LINGERS + 20, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            check("a double that is at the end first stands there a moment and is gone with what it carried", shade.isRemoved() && countItem(ModItems.DREAM) == 0 && d.count("doubles_beaten") == 1
                && !Doubles.waiting(d));
            // ---- a race that is left is a race that is lost; a double not yet touched waits for another night
            NbtCompound was = d.memory.getCompound("walk_before");
            was.putBoolean("run", false);
            d.memory.put("walk_before", was);
            d.memory.remove("walk_today");
            stand(walked.get(0).x + 3.0, walked.get(0).z);
        });
        after(50, () -> {
            if (!ok) {
                return;
            }
            shade = Doubles.of(p.getUuid());
            ok = shade != null;
            if (!ok) {
                check("the double stands a third time", false);
                return;
            }
            d().memory.remove("walk_today");
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            boolean waits = shade.isRemoved() && Doubles.waiting(d());
            sleepAndGoOut();
            ok = waits;
        });
        after(30, () -> {
            if (ok) {
                Plane.enter(p, d());
            }
        });
        after(70, () -> {
            if (!ok) {
                check("a double that was not touched waits for another night", false);
                return;
            }
            stand(walked.get(0).x + 3.0, walked.get(0).z);
        });
        after(50, () -> {
            if (!ok) {
                return;
            }
            shade = Doubles.of(p.getUuid());
            boolean again = shade != null;
            if (again) {
                shade.interact(p, Hand.MAIN_HAND);
            }
            d().memory.remove("walk_today");
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            check("a double that was not touched waits for another night; one that was set running and left is lost", again && shade.isRemoved() && !Doubles.waiting(d()));
            force(bank.getX(), bank.getZ(), 8, false);
            d().memory.remove("walk_before");

            // ---- a dream within a dream: never unless chance has it, always when it has
            Inner.forced = 0;
            cow = EntityType.COW.create(ow);
            cow.refreshPositionAndAngles(home.getX() + 5.5, Y, home.getZ() - 3.5, 0.0F, 0.0F);
            cow.setAiDisabled(true);
            ow.spawnEntity(cow);
            Slumber.sleep(cow, 12000);
            p.getInventory().clear();
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.teleport(ow, cow.getX() + 1.0, Y, cow.getZ(), 0.0F, 0.0F);
            SleepManager.fallAsleep(p, false, cow);
        });
        after(12, () -> {
            Dreamer d = d();
            ok = SleepManager.isDreaming(p) && !d.hostType.isEmpty();
            List<RiftEntity> rifts = DevSelfTest.inPlot(RiftEntity.class);
            motesBelow = DevSelfTest.inPlot(DreamMoteEntity.class).size();
            check("most dreams of a creature have no second rift", ok && d.inner == null && rifts.stream().noneMatch(r -> r.getKind() == RiftEntity.DEEPER));
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            Inner.forced = 1;
            p.removeStatusEffect(ModEffects.WEARINESS);
            p.teleport(ow, cow.getX() + 1.0, Y, cow.getZ(), 0.0F, 0.0F);
        });
        after(10, () -> SleepManager.fallAsleep(p, false, cow));
        after(12, () -> {
            Dreamer d = d();
            BlockPos o = DreamWorld.origin(d.plot);
            List<RiftEntity> deeper = DevSelfTest.inPlot(RiftEntity.class).stream().filter(r -> r.getKind() == RiftEntity.DEEPER).toList();
            ok = SleepManager.isDreaming(p) && d.inner != null && deeper.size() == 1;
            check("one that has, has it at the far end of the dream, on ground one can stand on", ok && open(deeper.get(0).getBlockPos()) && !open(deeper.get(0).getBlockPos().down())
                && deeper.get(0).squaredDistanceTo(p) > 36.0 && d.inner.equals(o.up(Inner.UP)));
            if (!ok) {
                return;
            }
            BlockPos c = d.inner;
            // ---- what hangs behind it
            int ground = 0, holes = 0;
            for (int dz = -Inner.RADIUS + 2; dz <= Inner.RADIUS - 2; dz++) {
                for (int dx = -Inner.RADIUS + 2; dx <= Inner.RADIUS - 2; dx++) {
                    if (dx * dx + dz * dz <= (Inner.RADIUS - 3) * (Inner.RADIUS - 3)) {
                        if (open(c.add(dx, 0, dz))) {
                            holes++;
                        } else {
                            ground++;
                        }
                    }
                }
            }
            Box under = new Box(c).expand(Inner.RADIUS + 1, 6.0, Inner.RADIUS + 1);
            List<DreamMoteEntity> motes = dreams.getEntitiesByClass(DreamMoteEntity.class, under, m -> true);
            List<ItemEntity> prize = dreams.getEntitiesByClass(ItemEntity.class, under, i -> true);
            List<RiftEntity> back = dreams.getEntitiesByClass(RiftEntity.class, under, r -> r.getKind() == RiftEntity.SHALLOWER);
            boolean hung = motes.stream().allMatch(m -> m.getY() < c.getY() - 0.05 && m.getY() > c.getY() - 1.6 && !open(BlockPos.ofFloored(m.getX(), c.getY(), m.getZ())));
            Dreamrift.LOG.info("SELFTEST note: the inner dream has ground " + ground + ", holes " + holes + ", motes " + motes.size() + " against " + motesBelow + " below, things " + prize.size());
            check("behind it hangs a small dream the other way up: ground overhead with two holes in it, twice the dreams of the dream below hung under the ground", ground > 110 && holes >= 8 && holes <= 26
                && motes.size() == motesBelow * 2 && hung);
            check("at its far end hang the scrap of this creature's dream and a loose page of the dream book, and by the way in is the way out", prize.size() == 2
                && prize.stream().anyMatch(i -> i.getStack().isOf(ModItems.DREAM_FRAGMENT) && "minecraft:cow".equals(DreamFragmentItem.mob(i.getStack()))) && prize.stream().anyMatch(i -> i.getStack().isOf(ModItems.SONNIK_PAGE))
                && prize.stream().allMatch(i -> i.hasNoGravity() && i.getZ() > c.getZ() + 4) && back.size() == 1 && back.get(0).getZ() < c.getZ() - 5);
            Vec3d in = Inner.entry(d);
            BlockPos feet = BlockPos.ofFloored(in);
            check("one comes in under the ground with room to stand, and the ground is there overhead", open(feet) && open(feet.up()) && !open(new BlockPos(feet.getX(), c.getY(), feet.getZ())));
            // ---- stepping in
            check("weight is the right way round in the dream below", !Inner.inverted(p) && !d.within);
            deeper.get(0).interact(p, Hand.MAIN_HAND);
            boolean looked = Sonnik.knows(d, "inner_dream") && !d.within;
            Plane.step(p, deeper.get(0));
            check("a look into the second rift tells what it is; a step into it is a step into the dream within, where weight runs the other way", looked && d.within && Inner.inverted(p)
                && p.getPos().distanceTo(in) < 0.5 && d.count("inner_dreams") == 1);
        });
        after(20, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            check("there is no flying in a dream within a dream", !p.getAbilities().allowFlying && Inner.inverted(p));
            // ---- the way back
            RiftEntity back = dreams.getEntitiesByClass(RiftEntity.class, new Box(d.inner).expand(Inner.RADIUS + 1, 6.0, Inner.RADIUS + 1), r -> r.getKind() == RiftEntity.SHALLOWER).get(0);
            Plane.step(p, back);
            boolean held = d.within;
            Dreamrift.LOG.info("SELFTEST note: a second step at once: within " + d.within);
            ok = held;
        });
        after(70, () -> {
            if (!ok) {
                check("one is not thrown back out by the rift one has just come through", false);
                return;
            }
            Dreamer d = d();
            RiftEntity back = dreams.getEntitiesByClass(RiftEntity.class, new Box(d.inner).expand(Inner.RADIUS + 1, 6.0, Inner.RADIUS + 1), r -> r.getKind() == RiftEntity.SHALLOWER).get(0);
            Plane.step(p, back);
            BlockPos at = p.getBlockPos();
            check("the pale rift leads back into the dream below, beside the second rift, and weight is the right way round again", !d.within && !Inner.inverted(p) && p.getY() < d.inner.getY() - 40
                && open(at) && open(at.up()) && !open(at.down()) && SleepManager.isDreaming(p));
        });
        after(70, () -> {
            if (!ok) {
                return;
            }
            // ---- in again, and out the other way: down
            Dreamer d = d();
            RiftEntity deeper = DevSelfTest.inPlot(RiftEntity.class).stream().filter(r -> r.getKind() == RiftEntity.DEEPER).findFirst().orElse(null);
            Plane.step(p, deeper);
            boolean in = d.within;
            p.teleport(dreams, d.inner.getX() + 0.5, d.inner.getY() - Inner.BELOW - 2.0, d.inner.getZ() + 0.5, 0.0F, 0.0F);
            ok = in;
        });
        after(5, () -> {
            if (!ok) {
                return;
            }
            Dreamer d = d();
            check("one who is far below its ground is not in it any more: weight rights itself, and one comes down lightly", !d.within && !Inner.inverted(p) && p.hasStatusEffect(StatusEffects.SLOW_FALLING)
                && SleepManager.isDreaming(p));
            BlockPos o = DreamWorld.origin(d.plot);
            p.teleport(dreams, o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0.0F, 0.0F);
            p.removeStatusEffect(StatusEffects.SLOW_FALLING);
        });
        after(70, () -> {
            if (!ok) {
                return;
            }
            // ---- and up: out of the dream
            Dreamer d = d();
            RiftEntity deeper = DevSelfTest.inPlot(RiftEntity.class).stream().filter(r -> r.getKind() == RiftEntity.DEEPER).findFirst().orElse(null);
            Plane.step(p, deeper);
            p.getInventory().insertStack(new net.minecraft.item.ItemStack(ModItems.DREAM, 5));
            p.teleport(dreams, d.inner.getX() + 0.5, d.inner.getY() + Inner.FALLS_OUT + 2.0, d.inner.getZ() + 0.5, 0.0F, 0.0F);
        });
        after(10, () -> {
            if (!ok) {
                return;
            }
            check("one who falls up past its ground falls out of sleep, as off the edge of any dream: weary, and without the dreams of that sleep", !SleepManager.isAsleep(p) && !Inner.inverted(p)
                && p.hasStatusEffect(ModEffects.WEARINESS) && countItem(ModItems.DREAM) == 0 && d().inner == null);
            // ---- nowhere else does weight run the other way
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(ModEffects.INVERSION, 600, 0));
        });
        after(5, () -> {
            check("in the waking world weight cannot be turned over: whatever was left on one is taken off at once", !p.hasStatusEffect(ModEffects.INVERSION));
            // tidying up
            Inner.forced = 0;
            if (cow != null) {
                cow.discard();
            }
            Doubles.reset();
            Dreamer d = d();
            d.memory = new NbtCompound();
            p.getInventory().clear();
            p.getInventory().readNbt(put[0]);
            p.clearStatusEffects();
            p.setHealth(20.0F);
            p.teleport(ow, home.getX() + 0.5, Y, home.getZ() + 0.5, 0.0F, 0.0F);
            DevSelfTest.day();
        });
    }
}
