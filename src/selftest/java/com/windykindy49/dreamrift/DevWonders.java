package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.client.wonder.WonderClient;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Visits;
import com.windykindy49.dreamrift.core.Wonders;
import com.windykindy49.dreamrift.core.Wonders.Wonder;
import java.util.List;
import java.util.Locale;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.enums.BedPart;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/** The wonders of a dream, one after another, each as it is met: a small lived-in place is dreamt of, with that one wonder in it (-Ddreamrift.selftest=wonders). Never shipped. */
final class DevWonders {
    private static boolean asleep;
    private static Wonder now;

    private DevWonders() {
    }

    /** A cottage with a garden to sleep in, and three places round about to have been in. */
    private static void home(ServerWorld w, BlockPos o) {
        for (BlockPos p : BlockPos.iterate(o.add(-40, -2, -40), o.add(40, 14, 40))) {
            int y = p.getY() - o.getY();
            w.setBlockState(p, y < -1 ? Blocks.DIRT.getDefaultState() : y == -1 ? Blocks.GRASS_BLOCK.getDefaultState() : Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        }
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                w.setBlockState(o.add(x, -1, z), Blocks.SPRUCE_PLANKS.getDefaultState());
                if (Math.max(Math.abs(x), Math.abs(z)) == 3) {
                    for (int y = 0; y < 3; y++) {
                        boolean gap = x == 0 && z == 3 && y < 2 || y == 1 && (Math.abs(x) == 3 && Math.abs(z) < 2 || z == 3 && Math.abs(x) == 2);
                        w.setBlockState(o.add(x, y, z), gap ? (x == 0 ? Blocks.AIR.getDefaultState() : Blocks.GLASS.getDefaultState()) : (Math.abs(x) == Math.abs(z) ? Blocks.OAK_LOG : Blocks.OAK_PLANKS).getDefaultState());
                    }
                }
            }
        }
        w.setBlockState(o.add(2, 0, -2), Blocks.BOOKSHELF.getDefaultState());
        w.setBlockState(o.add(2, 1, -2), Blocks.LANTERN.getDefaultState());
        w.setBlockState(o.add(-2, 0, -2), Blocks.CHEST.getDefaultState());
        w.setBlockState(o.add(-2, 0, 2), Blocks.CRAFTING_TABLE.getDefaultState());
        w.setBlockState(o, Blocks.LIGHT_BLUE_BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH).with(BedBlock.PART, BedPart.HEAD), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        w.setBlockState(o.south(), Blocks.LIGHT_BLUE_BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH).with(BedBlock.PART, BedPart.FOOT), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
    }

    private static void sleep(ServerPlayerEntity viewer, Wonder w) {
        ServerWorld over = viewer.getServer().getOverworld();
        Dreamer d = DreamerState.of(viewer);
        if (!asleep) {
            asleep = true;
            d.awakened = true;
            BlockPos o = new BlockPos(200, 120, 200);
            home(over, o);
            viewer.changeGameMode(GameMode.SURVIVAL);
            viewer.teleport(over, o.getX() + 1.5, o.getY(), o.getZ() + 0.5, 0.0F, 0.0F);
            for (int[] p : new int[][]{{24, 0}, {-20, 16}, {2, -26}}) {
                BlockPos at = o.add(p[0], 0, p[1]);
                for (int k = 0; k < 40; k++) {
                    int x = over.random.nextInt(15) - 7, z = over.random.nextInt(15) - 7;
                    over.setBlockState(at.add(x, 0, z), (k % 4 == 0 ? Blocks.POPPY : k % 4 == 1 ? Blocks.OXEYE_DAISY : Blocks.GRASS).getDefaultState());
                }
                for (int y = 0; y < 5; y++) {
                    over.setBlockState(at.add(3, y, -2), Blocks.OAK_LOG.getDefaultState());
                }
                for (BlockPos q : BlockPos.iterate(at.add(1, 3, -4), at.add(5, 6, 0))) {
                    if (over.getBlockState(q).isAir() && q.getSquaredDistance(at.add(3, 4, -2)) < 8.0) {
                        over.setBlockState(q, Blocks.OAK_LEAVES.getDefaultState());
                    }
                }
                Visits.Place place = new Visits.Place();
                place.x = at.getX();
                place.y = at.getY();
                place.z = at.getZ();
                place.count = 50.0F;
                place.snapshot = com.windykindy49.dreamrift.core.Snapshot.capture(over, at, Visits.RADIUS, 4, 8);
                d.places.put(place.key(), place);
            }
            Wonders.forced = List.of(w);
            Dreamrift.LOG.info("GALLERY asleep: " + SleepManager.fallAsleep(viewer, false));
        } else {
            Wonders.forced = List.of(w);
            DreamWorld.Built built = DreamWorld.build(viewer.getServer(), d, 77L + w.ordinal(), Blocks.LIGHT_BLUE_BED.getDefaultState().with(BedBlock.FACING, Direction.NORTH), viewer);
            Vec3d s = built.spawn();
            viewer.teleport(DreamWorld.world(viewer.getServer()), s.x, s.y, s.z, 0.0F, 0.0F);
        }
        // (whoever flies about here is to be seen where the wonder shows them, so it is not the way of a spectator)
        viewer.changeGameMode(GameMode.CREATIVE);
        viewer.getAbilities().allowFlying = true;
        viewer.getAbilities().flying = true;
        viewer.getAbilities().invulnerable = true;
        viewer.sendAbilitiesUpdate();
    }

    /** One picture: the wonder, how long it has been there, where the eye is from the bed, and which way it looks aside of what there is to be seen. */
    private static void view(ServerPlayerEntity viewer, String name, Wonder w, int skip, double dx, double dy, double dz, float aside, float up, int settle) {
        DevCreatures.add("w_" + w.id + "_" + name, () -> {
            viewer.closeHandledScreen();
            if (now != w) {
                now = w;
                sleep(viewer, w);
            }
            Vec3d o = Vec3d.ofBottomCenter(DreamWorld.origin(DreamerState.of(viewer).plot));
            viewer.getAbilities().flying = true;
            viewer.sendAbilitiesUpdate();
            viewer.teleport(DreamWorld.world(viewer.getServer()), o.x + dx, o.y + dy, o.z + dz, 0.0F, 0.0F);
        }, () -> {
            MinecraftClient client = MinecraftClient.getInstance();
            ClientPlayerEntity p = client.player;
            WonderClient.skip(skip);
            Vec3d at = WonderClient.find(w.id);
            Dreamrift.LOG.info("GALLERY " + w.id + " has " + WonderClient.count() + " shown, to be seen at " + at);
            if (at != null) {
                Vec3d to = at.subtract(p.getEyePos());
                float yaw = (float)Math.toDegrees(Math.atan2(-to.x, to.z)) + aside, pitch = (float)-Math.toDegrees(Math.atan2(to.y, to.horizontalLength())) - up;
                p.refreshPositionAndAngles(p.getX(), p.getY(), p.getZ(), yaw, pitch);
                p.prevYaw = p.headYaw = p.prevHeadYaw = yaw;
                p.prevPitch = pitch;
            }
        }, settle);
    }

    static void views(ServerPlayerEntity v) {
        view(v, "1_comes", Wonder.WHALE, 760, 0, 7, 0, 0, 0, 40);
        view(v, "2_under", Wonder.WHALE, 330, 0, 7, 0, 0, 0, 14);
        view(v, "3_goes", Wonder.WHALE, 400, 0, 7, 0, 0, 0, 14);
        view(v, "1_far", Wonder.SLEEPER, 60, 0, 7, 0, 0, 0, 40);
        view(v, "2_side", Wonder.SLEEPER, 80, 16, 8, 0, 14, 0, 14);
        view(v, "1_brings", Wonder.HAND, 400, 0, 7, 0, 0, 0, 40);
        view(v, "2_sets", Wonder.HAND, 60, 0, 7, 0, 0, 0, 14);
        view(v, "3_lives", Wonder.HAND, 420, 0, 7, 0, 0, 0, 14);
        view(v, "1_ajar", Wonder.DOOR, 60, 0, 7, 0, 0, 0, 40);
        view(v, "1_line", Wonder.WALK, 60, 0, 7, 0, 0, 0, 40);
        view(v, "2_near", Wonder.WALK, 60, 0, 7, 0, 20, 0, 14);
        view(v, "1_far", Wonder.SHIP, 500, 0, 7, 0, 0, 0, 40);
        view(v, "2_by", Wonder.SHIP, 480, 0, 7, 0, 0, 0, 14);
        view(v, "3_goes", Wonder.SHIP, 420, 0, 7, 0, 0, 0, 14);
        view(v, "1_tree", Wonder.TREE, 60, 0, 7, 0, 0, 0, 40);
        view(v, "2_low", Wonder.TREE, 60, 0, 7, 0, 10, -14, 14);
        view(v, "1_over", Wonder.OVER, 60, 0, 7, 0, 0, 0, 160);
        view(v, "2_over", Wonder.OVER, 60, 9, 2, 6, 10, -20, 60);
        view(v, "1_low", Wonder.TIDE, 60, 0, 9, 0, 0, 0, 40);
        view(v, "1_near", Wonder.MOON, 60, 0, 7, 0, 0, 0, 40);
        for (Wonder w : Wonder.values()) {
            if (!w.giant) {
                view(v, "1", w, 60, 0, 7, 0, 0, 0, 60);
                view(v, "2", w, 60, 0, 3, 0, 0, 0, 20);
            }
        }
        Dreamrift.LOG.info("GALLERY wonders: " + Wonder.values().length + " " + Wonder.WHALE.name().toLowerCase(Locale.ROOT));
    }
}
