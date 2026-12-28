package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.bed.DevBedTest;
import java.util.Set;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BedPart;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;

/** Between the self-test and the sittings of the chapter «Under the bed», which lie in the chapter's own package. */
public final class DevBedDoor {
    private DevBedDoor() {
    }

    public static void after(int ticks, Runnable run) {
        DevSelfTest.after(ticks, run);
    }

    /** The script stands still till this is so. */
    public static void hold(java.util.function.BooleanSupplier till) {
        DevSelfTest.still(till);
    }

    /** For the pictures: sets the one who looks down there, with an eye on that spot. */
    public static void looks(ServerPlayerEntity viewer, net.minecraft.util.math.Vec3d eye, net.minecraft.util.math.Vec3d at) {
        net.minecraft.util.math.Vec3d by = at.subtract(eye);
        viewer.stopRiding();
        viewer.changeGameMode(net.minecraft.world.GameMode.SPECTATOR);
        viewer.teleport(viewer.getServerWorld(), eye.x, eye.y - viewer.getStandingEyeHeight(), eye.z, (float)(net.minecraft.util.math.MathHelper.atan2(-by.x, by.z) * 57.29577951308232),
            (float)(-net.minecraft.util.math.MathHelper.atan2(by.y, Math.hypot(by.x, by.z)) * 57.29577951308232));
        viewer.setNoGravity(true);
        DevBedShots.stands = viewer.getPos();
    }

    /** Whether it goes on just now. */
    public static boolean goes() {
        return DevSelfTest.hold == null;
    }

    public static void check(String name, boolean ok) {
        DevSelfTest.check(name, ok);
    }

    public static void note(String what) {
        Dreamrift.LOG.info("SELFTEST note: bed: " + what);
    }

    public static ServerPlayerEntity player() {
        return DevSelfTest.p;
    }

    public static ServerPlayerEntity fake(MinecraftServer server, String name) {
        return DevSelfTest.fake(server, name);
    }

    public static ServerWorld overworld() {
        return DevSelfTest.ow;
    }

    public static BlockPos bedHead() {
        return DevSelfTest.bedHead;
    }

    public static int ground() {
        return DevSelfTest.Y;
    }

    public static void night() {
        DevSelfTest.night();
    }

    /** Lies down in the bed of the script, rested: whoever went through a bad dream in a sitting before cannot sleep yet. */
    public static void lieDown() {
        DevSelfTest.p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
        DevSelfTest.bedSleep();
    }

    static void script(MinecraftServer server, Set<String> skip) {
        stage(server);
        DevBedTest.script(server, skip);
    }

    /** A bed with a headboard by night, for whoever sits under it, whether it is their own sitting or another's. */
    public static void stage(MinecraftServer server) {
        DevBedTest.server = server;
        // (the sittings before may have left it day, neither bed nor headboard where they were, and somebody ill-disposed near them; and that it is dark the world knows a tick after)
        after(1, () -> {
            DevSelfTest.night();
            bed(DevSelfTest.ow);
            DevSelfTest.ow.getEntitiesByClass(net.minecraft.entity.mob.HostileEntity.class, new net.minecraft.util.math.Box(DevSelfTest.bedHead).expand(16.0), e -> true).forEach(net.minecraft.entity.Entity::discard);
        });
    }

    private static void bed(ServerWorld ow) {
        ow.setBlockState(DevSelfTest.bedFoot, Blocks.RED_BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH).with(BedBlock.PART, BedPart.FOOT));
        ow.setBlockState(DevSelfTest.bedHead, Blocks.RED_BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH).with(BedBlock.PART, BedPart.HEAD));
        ow.setBlockState(DevSelfTest.bedHead.north(), com.windykindy49.dreamrift.registry.ModBlocks.DREAMER_HEADBOARD.getDefaultState());
    }

    /** Only the sittings of the chapter, on the least of a stage: -Ddreamrift.selftest=bedtest. */
    static void quick(MinecraftServer server) {
        ServerWorld ow = DevSelfTest.ow = server.getOverworld();
        ow.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
        ow.getGameRules().get(GameRules.DO_WEATHER_CYCLE).set(false, server);
        com.windykindy49.dreamrift.plane.Nights.forced = 0;
        com.windykindy49.dreamrift.plane.Fair.forced = 0;
        com.windykindy49.dreamrift.plane.Ruins.paused = true;
        com.windykindy49.dreamrift.core.Invasion.paused = true;
        com.windykindy49.dreamrift.plane.Bottles.quiet = true;
        com.windykindy49.dreamrift.core.Inner.forced = 0;
        for (int cz = -2; cz <= 2; cz++) {
            for (int cx = -2; cx <= 2; cx++) {
                ow.setChunkForced(cx, cz, true);
                ow.getChunk(cx, cz);
            }
        }
        DevSelfTest.Y = ow.getTopY(Heightmap.Type.WORLD_SURFACE, 0, 0);
        DevSelfTest.home = new BlockPos(0, DevSelfTest.Y, 0);
        DevSelfTest.bedFoot = new BlockPos(2, DevSelfTest.Y, 0);
        DevSelfTest.bedHead = DevSelfTest.bedFoot.north();
        after(1, () -> {
            try {
                org.spongepowered.asm.mixin.MixinEnvironment.getCurrentEnvironment().audit();
                check("mixin audit", true);
            } catch (Throwable e) {
                Dreamrift.LOG.error("audit", e);
                check("mixin audit", false);
            }
            DevSelfTest.p = DevSelfTest.fake(server, "Dreamer");
            DevSelfTest.p.teleport(ow, 0.5, DevSelfTest.Y, 0.5, 0.0F, 0.0F);
            bed(ow);
            DevSelfTest.night();
        });
        DevBedTest.script(server, Set.of(System.getProperty("dreamrift.selftest.skip", "").split(",")));
        after(5, DevSelfTest::enough);
    }
}
