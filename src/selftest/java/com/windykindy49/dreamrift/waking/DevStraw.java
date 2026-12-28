package com.windykindy49.dreamrift.waking;

import static com.windykindy49.dreamrift.DevWakingDoor.after;
import static com.windykindy49.dreamrift.DevWakingDoor.check;
import static com.windykindy49.dreamrift.DevWakingDoor.note;
import static com.windykindy49.dreamrift.waking.DevScenes.look;
import static com.windykindy49.dreamrift.waking.DevScenes.m;
import static com.windykindy49.dreamrift.waking.DevScenes.ready;
import static com.windykindy49.dreamrift.waking.DevScenes.to;
import static com.windykindy49.dreamrift.waking.DevScenes.ww;
import static com.windykindy49.dreamrift.waking.DevWaking.d;
import static com.windykindy49.dreamrift.waking.DevWaking.home;
import static com.windykindy49.dreamrift.waking.DevWaking.ow;
import static com.windykindy49.dreamrift.waking.DevWaking.p;
import static com.windykindy49.dreamrift.waking.DevWaking.sleep;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.guard.strange.ScarecrowBlock;
import com.windykindy49.dreamrift.guard.strange.Strange;
import com.windykindy49.dreamrift.guard.strange.StrangeStraw;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

/** How one comes by a scarecrow: it stands in the field of a false morning, and nearer in each; one goes up to it without looking away, and it is by the bed when one wakes. */
public final class DevStraw {
    private static int[] ring;
    private static BlockPos pole;

    private DevStraw() {
    }

    private static BlockPos find(ServerWorld w, BlockPos about, int r) {
        for (BlockPos q : BlockPos.iterate(about.add(-r, -9, -r), about.add(r, 9, r))) {
            if (w.getBlockState(q).isOf(Strange.SCARECROW) && w.getBlockState(q).get(ScarecrowBlock.HALF) == DoubleBlockHalf.LOWER) {
                return q.toImmutable();
            }
        }
        return null;
    }

    private static double far() {
        Vec3d house = m().home.middle().add(m().shot.shift, 0.0, 0.0);
        return Math.hypot(pole.getX() - house.x, pole.getZ() - house.z);
    }

    /** One stands so many blocks from its poles, on the side of the house, and looks at them or away from them. */
    private static void by(double blocks, boolean looks) {
        Vec3d foot = Vec3d.ofBottomCenter(pole), house = m().home.middle().add(m().shot.shift, 0.0, 0.0), way = house.subtract(foot).multiply(1.0, 0.0, 1.0).normalize();
        Vec3d at = foot.add(way.multiply(blocks));
        double y = ww().getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(at.x), (int)Math.floor(at.z));
        to(new Vec3d(at.x, y, at.z));
        look(looks ? foot.add(0.0, 1.4, 0.0) : at.add(way.multiply(20.0)).add(0.0, 1.4, 0.0));
    }

    private static ActionResult touches() {
        return p.interactionManager.interactBlock(p, ww(), p.getMainHandStack(), Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(pole), Direction.UP, pole, false));
    }

    private static void morning(int stage, Runnable first) {
        after(5, () -> {
            DevWaking.begin();
            ready(stage);
            Morning.forcedKind = 1;
        });
        sleep();
        DevWaking.laidOut(170, () -> SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null));
        after(30, first);
    }

    public static void script(MinecraftServer server) {
        after(1, () -> {
            DevWaking.begin();
            WakingData.of(d()).remove("straw");
            WakingData.stage(d(), 0);
            check("before the first of them has been seen through nobody stands there", () -> Straw.near(d()) == -1);
        });
        morning(Straw.FIRST, () -> {
            pole = find(ww(), home.o.add(m().shot.shift, 0, 0), 44);
            note("it stands at " + pole + (pole == null ? "" : ", " + far() + " from the house") + ", " + m().straw);
            check("then somebody stands at the far end of the field", () -> m().straw == 0 && pole != null && StrangeStraw.wild(ww(), pole) && far() > 20.0 && !StrangeStraw.out(ww(), pole));
            DevWaking.awake(ww(), pole.add(-20, 0, -20), pole.add(20, 0, 20));
            by(11.0, true);
        });
        after(40, () -> {
            check("it bides as long as one looks at it", () -> !StrangeStraw.out(ww(), pole) && WakingData.peek(d()).getInt("straw") == 1);
            by(8.0, false);
        });
        DevSelfTest.until("one looks away", 60, () -> StrangeStraw.out(ww(), pole));
        after(1, () -> {
            Vec3d at = StrangeStraw.where(ww(), pole);
            note("it stands " + at.distanceTo(p.getPos()) + " from her");
            check("whoever looks away finds the poles bare, and it stands somewhere else and watches", () -> StrangeStraw.out(ww(), pole) && at.distanceTo(Vec3d.ofBottomCenter(pole)) > 1.5);
            by(2.0, true);
            touches();
            check("a hand on bare poles is a hand on two poles", () -> !WakingData.peek(d()).getBoolean("straw_comes"));
            by(30.0, false);
        });
        DevSelfTest.until("it is left alone", 600, () -> !StrangeStraw.out(ww(), pole));
        after(1, () -> {
            check("left alone it comes back", () -> !StrangeStraw.out(ww(), pole));
            by(2.0, true);
        });
        after(20, () -> {
            check("and there it is, and one stands before it", () -> !StrangeStraw.out(ww(), pole));
            d().known.remove("entry.guard_scarecrow");
            ActionResult r = touches();
            check("a hand is laid on it, and the book has a chapter about it", () -> r.isAccepted() && WakingData.peek(d()).getBoolean("straw_comes") && Sonnik.knows(d(), "guard_scarecrow"));
            m().leave(p);
        });
        after(10, () -> {
            pole = find(ow, p.getBlockPos(), 5);
            note("awake at " + p.getPos() + ", it stands at " + pole + ", in the pocket " + p.getInventory().count(Strange.SCARECROW_ITEM));
            check("awake in earnest, one has it by one's bed", () -> !SleepManager.isAsleep(p) && p.getWorld() == ow && pole != null && StrangeStraw.wild(ow, pole) && pole.isWithinDistance(p.getPos(), 5.5));
            check("and it is taken along once", () -> !WakingData.peek(d()).getBoolean("straw_comes") && WakingData.peek(d()).getInt("straw") == -Straw.AGAIN);
            if (pole != null) {
                check("it is nobody's till a hand is laid on it", () -> !StrangeStraw.out(ow, pole) && Muster.who(ow, pole) == null);
                ScarecrowBlock.touch(ow, pole, p);
                check("and then it is theirs, and keeps watch", () -> !StrangeStraw.wild(ow, pole) && p.getUuid().equals(ScarecrowBlock.entity(ow, pole).owner()) && "block.dreamrift.scarecrow".equals(Muster.who(ow, pole)));
                ow.breakBlock(pole, false);
            }
            // ---- and nearer each time
            WakingData.of(d()).putInt("straw", -2);
            WakingData.stage(d(), Straw.FIRST);
            check("then it stays away for a few mornings, and comes back from the far end", () -> Straw.near(d()) == -1 && Straw.near(d()) == -1 && Straw.near(d()) == 0 && Straw.near(d()) == 0);
            WakingData.of(d()).putInt("straw", 3);
        });
        morning(Straw.FIRST, () -> {
            pole = find(ww(), home.o.add(m().shot.shift, 0, 0), 44);
            note("the fourth time it stands at " + pole + (pole == null ? "" : ", " + far() + " from the house"));
            // (on hilly ground there may be no place just there)
            check("each morning it stands nearer to the house", () -> m().straw == 3 && pole != null && far() < (ow.getChunkManager().getChunkGenerator() instanceof net.minecraft.world.gen.chunk.FlatChunkGenerator ? 14.0 : 19.0));
            m().leave(p);
        });
        after(10, () -> {
            WakingData.of(d()).putInt("straw", 3);
            ring = Straw.NEAR[3].clone();
            Straw.NEAR[3][0] = Straw.NEAR[3][1] = 400;
        });
        morning(Straw.FIRST, () -> {
            Straw.NEAR[3][0] = ring[0];
            Straw.NEAR[3][1] = ring[1];
            pole = find(ww(), home.o.add(m().shot.shift, 0, 0), 44);
            note("with no place so far off it stands at " + pole + (pole == null ? "" : ", " + far() + " from the house"));
            check("where there is no place so far off it stands somewhere else, and does not stay away for ever", () -> m().straw == 3 && pole != null);
            m().leave(p);
        });
        after(10, () -> {
            check("whoever has not laid a hand on it finds nobody by their bed", () -> find(ow, p.getBlockPos(), 5) == null && p.getInventory().count(Strange.SCARECROW_ITEM) == 0);
            Morning.forcedKind = 0;
            WakingData.of(d()).remove("straw");
        });
        after(5, DevWaking::end);
    }
}
