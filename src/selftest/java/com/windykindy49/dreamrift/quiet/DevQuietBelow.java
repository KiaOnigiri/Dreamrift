package com.windykindy49.dreamrift.quiet;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;
import static com.windykindy49.dreamrift.quiet.DevQuiet.in;
import static com.windykindy49.dreamrift.quiet.DevQuiet.note;
import static com.windykindy49.dreamrift.quiet.DevQuiet.ow;
import static com.windykindy49.dreamrift.quiet.DevQuiet.sit;

import com.windykindy49.dreamrift.DevSelfTest;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.guard.Foes;
import com.windykindy49.dreamrift.quiet.block.ChairBlock;
import com.windykindy49.dreamrift.quiet.block.SleepingHeartBlock;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import java.util.List;
import net.minecraft.advancement.Advancement;
import net.minecraft.block.Blocks;
import net.minecraft.block.SculkSensorBlock;
import net.minecraft.block.SculkShriekerBlock;
import net.minecraft.block.enums.SculkSensorPhase;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.event.GameEvent;

/** q12: he who sleeps under the sculk: what he hears and from how far, what comes of it when he wakes, and that it is not over by that; and a heart like his, near which nothing is heard. */
final class DevQuietBelow {
    private static BlockPos b, chair, shrieker;
    private static ServerPlayerEntity p;
    private static Duty duty;
    private static WardenEntity he;
    private static float was;
    private static int seeks, dusk, stood;
    private static float hour;

    private DevQuietBelow() {
    }

    private static BlockPos isl(int x, int y, int z) {
        return duty.island.dreamt(b.add(x, y, z));
    }

    private static WardenEntity warden() {
        List<WardenEntity> all = duty.world.getEntitiesByClass(WardenEntity.class, new Box(isl(0, 0, 0)).expand(40.0), e -> true);
        return all.isEmpty() ? null : all.get(0);
    }

    private static boolean done(MinecraftServer server, ServerPlayerEntity who, String deed) {
        Advancement a = server.getAdvancementLoader().get(Dreamrift.id("quiet/" + deed));
        return a != null && who.getAdvancementTracker().getProgress(a).isDone();
    }

    static void script(MinecraftServer server) {
        after(1, () -> {
            seeks = Below.SEEKS;
            dusk = Duty.EVENING;
            Below.SEEKS = 60;
            Duty.EVENING = 80;
            DevSelfTest.night();
            b = new BlockPos(4700, 150, 600);
            DevHouses.hold(ow, b, true);
            DevHouses.land(ow, b, 33);
            DevHouses.room(ow, b, false);
            for (BlockPos q : BlockPos.iterate(b.add(-3, -1, -3), b.add(3, -1, 3))) {
                ow.setBlockState(q, Blocks.DEEPSLATE.getDefaultState());
            }
            shrieker = b.add(0, 0, -1);
            ow.setBlockState(shrieker, Blocks.SCULK_SHRIEKER.getDefaultState());
            chair = b.add(2, 0, -1);
            p = DevQuiet.guest(server, "Softly", b.add(1, 0, 2));
            ow.setBlockState(chair, QuietThings.CHAIR.getDefaultState().with(ChairBlock.FACING, Direction.WEST));
            ((ChairBlock.Kept)ow.getBlockEntity(chair)).owner = p.getUuid();
        });
        after(4, () -> {
            check("under a shrieker somebody has set there nobody sleeps", Ward.by(ow, chair, p) == null);
            ow.setBlockState(shrieker, Blocks.SCULK_SHRIEKER.getDefaultState().with(SculkShriekerBlock.CAN_SUMMON, true));
            Ward ward = Ward.by(ow, chair, p);
            check("under one that calls him, he does", ward instanceof Below);
            check("he lets nobody near who is new to this", !Quiet.open(server, p.getUuid(), ward.stage()));
            stood = DreamerState.of(p).count(Quiet.WATCHES);
            DreamerState.of(p).bump(Quiet.WATCHES, Quiet.OLD_HAND - stood);
            check("and an old hand he does", Quiet.open(server, p.getUuid(), ward.stage()));
            Duty.waits = Duty.probes = true;
            duty = Duty.probe(ow, ward);
        });
        until("his place is laid", 600, () -> duty.phase == Duty.READY);
        after(1, () -> {
            duty.phase = Duty.RUNS;
            duty.ticks = duty.ten + 10;
            check("he lies where the shrieker stood", duty.ward.shown.kind() == WardEntity.WARDEN && duty.world.getBlockState(isl(0, 0, -1)).isAir() && duty.world.getBlockState(isl(0, -1, -1)).isOf(Blocks.SCULK)
                && duty.world.getBlockState(isl(1, -1, 0)).isOf(Blocks.SCULK));
            check("whoever comes for him finds a place beside him: " + duty.ward.goals(duty.island).length, duty.ward.goals(duty.island).length >= 7);
        });
        after(3, () -> {
            was = duty.ward.left();
            duty.world.emitGameEvent(null, GameEvent.BLOCK_DESTROY, isl(3, 0, 19));
        });
        after(3, () -> {
            check("he hears from farther off than anybody: " + was + " " + duty.ward.left(), duty.ward.left() < was - 0.004F);
            was = duty.ward.left();
            duty.world.emitGameEvent(null, GameEvent.SCULK_SENSOR_TENDRILS_CLICKING, isl(3, 0, 6));
        });
        after(3, () -> {
            check("and the sculk tells him what it has heard: " + was + " " + duty.ward.left(), duty.ward.left() < was - 0.008F);
            check("one sees that he listens", duty.ward.shown.mood() == WardEntity.HALF);
            was = duty.ward.left();
            for (int n = 1; n < 60; n++) {
                duty.ward.tended(p, n);
            }
            check("scratching does him good: " + duty.ward.left(), duty.ward.left() > was + 0.02F);
            duty.send(Hours.Who.SLEEPLESS, new Duty.Gate(0, Vec3d.ofBottomCenter(isl(0, 0, 9))), 0);
            duty.send(Hours.Who.CREAK, new Duty.Gate(0, Vec3d.ofBottomCenter(isl(2, 0, 9))), 0);
            hour = duty.minutes();
            duty.ward.beset(1000.0F);
        });
        // ---- he wakes
        after(3, () -> {
            check("he is up, and whoever has come is gone", duty.ward.up() && duty.foes.isEmpty() && duty.phase == Duty.RUNS);
            check("one sees nothing of him, and nothing can be set down", duty.ward.shown.mood() == WardEntity.GONE && duty.time() == Firm.NOTHING);
            hour = duty.minutes();
        });
        until("the ground opens", 120, () -> warden() != null);
        after(2, () -> {
            he = warden();
            check("he climbs out of it: " + he.getPose(), he.getPose() == EntityPose.EMERGING);
            check("whoever stands guard does not meddle with him", !Foes.monster(he));
        });
        after(20, () -> check("the clock stands: " + hour + " " + duty.minutes(), duty.minutes() == hour && duty.pace() == 0.0F));
        until("he gives it up", 600, () -> he.getPose() == EntityPose.DIGGING);
        until("and lies there again", 200, () -> !duty.ward.up());
        after(2, () -> {
            check("the watch goes on: " + duty.ward.left(), duty.phase == Duty.RUNS && warden() == null && duty.ward.left() > 0.4F && duty.ward.shown.mood() != WardEntity.GONE);
            check("and so does the clock", duty.pace() > 0.0F);
            duty.ward.gives(p, DreamerState.of(p));
            boolean heart = false;
            for (NbtElement e : Quiet.data(DreamerState.of(p)).getList("owed", NbtElement.COMPOUND_TYPE)) {
                heart |= net.minecraft.item.ItemStack.fromNbt((NbtCompound)e).isOf(QuietMore.HEART_ITEM);
            }
            check("he leaves a heart", heart);
            Quiet.data(DreamerState.of(p)).remove("owed");
            duty.well = duty.won = true;
            duty.over();
            Duty.waits = Duty.probes = false;
            check("this shrieker calls nobody any more", !ow.getBlockState(shrieker).get(SculkShriekerBlock.CAN_SUMMON));
        });
        // ---- and with somebody there
        after(4, () -> {
            ow.setBlockState(shrieker, Blocks.SCULK_SHRIEKER.getDefaultState().with(SculkShriekerBlock.CAN_SUMMON, true));
            sit(p, chair);
        });
        until("one nods off by him", 3000, () -> in(p));
        after(4, () -> {
            duty = Duty.of(p.getUuid());
            p.stopRiding();
            p.setSneaking(true);
            duty.ward.beset(1000.0F);
        });
        until("he comes up", 200, () -> warden() != null);
        until("whoever keeps still is not found", 700, () -> !duty.ward.up() || duty.phase != Duty.RUNS);
        after(2, () -> {
            check("and has done something few have", in(p) && done(server, p, "hush"));
            check("it is dark no longer", !p.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.DARKNESS));
            duty.ward.beset(1000.0F);
        });
        after(60, () -> duty.torn(p));
        until("where nobody is left it is over", 200, () -> duty.phase >= Duty.ENDS && !in(p));
        until("altogether", 400, () -> duty.phase == Duty.OVER);
        after(2, () -> {
            check("and he is still there for another night", ow.getBlockState(shrieker).get(SculkShriekerBlock.CAN_SUMMON));
            p.stopRiding();
            p.setSneaking(false);
            Below.SEEKS = seeks;
            Duty.EVENING = dusk;
            // ---- a heart like his
            for (int x = -3; x <= 3; x++) {
                ow.setBlockState(b.add(x, 0, -1), Blocks.AIR.getDefaultState());
            }
            ow.setBlockState(b.add(-2, 0, 2), Blocks.SCULK_SENSOR.getDefaultState());
            p.teleport(ow, b.getX() + 0.5, b.getY(), b.getZ() + 60.5, 0.0F, 0.0F);
        });
        after(60, () -> ow.emitGameEvent(null, GameEvent.BLOCK_DESTROY, b.add(1, 0, 2)));
        until("a sensor hears what happens beside it", 20, () -> SculkSensorBlock.getPhase(ow.getBlockState(b.add(-2, 0, 2))) == SculkSensorPhase.ACTIVE);
        after(1, () -> {
            ow.setBlockState(b.add(2, 0, -2), QuietMore.HEART.getDefaultState());
            check("a heart is known of as soon as it is there", SleepingHeartBlock.near(ow, Vec3d.ofCenter(b)) && !SleepingHeartBlock.near(ow, Vec3d.ofCenter(b.add(0, 0, 14))));
        });
        after(70, () -> ow.emitGameEvent(null, GameEvent.BLOCK_DESTROY, b.add(1, 0, 2)));
        after(15, () -> {
            check("near a heart that sleeps it hears nothing", SculkSensorBlock.getPhase(ow.getBlockState(b.add(-2, 0, 2))) == SculkSensorPhase.INACTIVE);
            ow.setBlockState(b.add(3, 0, -2), Blocks.REDSTONE_BLOCK.getDefaultState());
        });
        after(3, () -> {
            check("a wire wakes it", ow.getBlockState(b.add(2, 0, -2)).get(SleepingHeartBlock.AWAKE) && !SleepingHeartBlock.near(ow, Vec3d.ofCenter(b)));
            ow.emitGameEvent(null, GameEvent.BLOCK_DESTROY, b.add(1, 0, 2));
        });
        until("and then it hears again", 60, () -> {
            if (ow.getTime() % 20 == 0) {
                ow.emitGameEvent(null, GameEvent.BLOCK_DESTROY, b.add(1, 0, 2));
            }
            return SculkSensorBlock.getPhase(ow.getBlockState(b.add(-2, 0, 2))) == SculkSensorPhase.ACTIVE;
        });
        after(1, () -> {
            ow.setBlockState(b.add(2, 0, -2), Blocks.AIR.getDefaultState());
            check("one that is gone is not remembered", !SleepingHeartBlock.near(ow, Vec3d.ofCenter(b)));
            note("he who sleeps below has been seen to");
        });
    }
}
