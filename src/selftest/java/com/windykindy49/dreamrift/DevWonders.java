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
    static void home(ServerWorld w, BlockPos o) {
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

    /** What the client does by itself for as long as the picture is waited for: walk, look up, stand still. */
    private static volatile java.util.function.Consumer<MinecraftClient> doing;
    /** What is looked at for as long as the picture is waited for: things that come together only while somebody looks. */
    private static volatile Vec3d watch;

    /** One picture: the wonder, how long it has been there, where the eye is from the bed, and which way it looks aside of what there is to be seen. */
    private static void view(ServerPlayerEntity viewer, String name, Wonder w, int skip, double dx, double dy, double dz, float aside, float up, int settle) {
        view(viewer, name, w, skip, () -> Vec3d.ofBottomCenter(DreamWorld.origin(DreamerState.of(viewer).plot)).add(dx, dy, dz), null, aside, up, settle, true, null);
    }

    /** The same from near by: the eye so far from the wonder, towards the bed or round about it, and so much higher; it looks at the wonder, or a little over it. */
    private static void near(ServerPlayerEntity viewer, String name, Wonder w, int skip, double away, double round, double high, double over, float aside, int settle, java.util.function.Consumer<MinecraftClient> does) {
        java.util.function.Supplier<Vec3d> at = () -> live(viewer).isEmpty() ? null : Vec3d.ofBottomCenter(live(viewer).get(0).at);
        view(viewer, name, w, skip, () -> {
            Vec3d a = at.get(), o = Vec3d.ofBottomCenter(DreamWorld.origin(DreamerState.of(viewer).plot));
            if (a == null) {
                return o.add(0, 4, 0);
            }
            double t = Math.atan2(o.z - a.z, o.x - a.x) + Math.toRadians(round);
            return a.add(Math.cos(t) * away, high, Math.sin(t) * away);
        }, () -> at.get() == null ? null : at.get().add(0, over, 0), aside, 0, settle, does == null, does);
    }

    private static void view(ServerPlayerEntity viewer, String name, Wonder w, int skip, java.util.function.Supplier<Vec3d> eye, java.util.function.Supplier<Vec3d> look, float aside, float up, int settle, boolean flies,
                             java.util.function.Consumer<MinecraftClient> does) {
        Vec3d[] to = {null};
        DevCreatures.add("w_" + w.id + "_" + name, () -> {
            viewer.closeHandledScreen();
            doing = null;
            watch = null;
            viewer.getServer().getOverworld().setTimeOfDay(15000L);
            if (now != w) {
                now = w;
                sleep(viewer, w);
                // (they are told of the wonders of the dream they are in at the end of the tick)
            }
            viewer.getAbilities().flying = flies;
            viewer.sendAbilitiesUpdate();
            Vec3d e = null;
            for (Wonders.Active a : live(viewer)) {
                if (a.wonder == Wonder.STAR_FELL && name.startsWith("2")) {
                    a.data.putInt("falls", 61);
                }
            }
            e = eye.get();
            to[0] = look == null ? null : look.get();
            viewer.teleport(DreamWorld.world(viewer.getServer()), e.x, e.y, e.z, 0.0F, 0.0F);
            watch = to[0];
            doing = does;
        }, () -> {
            MinecraftClient client = MinecraftClient.getInstance();
            ClientPlayerEntity p = client.player;
            WonderClient.skip(skip);
            for (int k = 0; k < 200 && w == Wonder.RAIN_UP && WonderClient.find(w.id) == null; k++) {
                WonderClient.skip(20);
            }
            Vec3d at = to[0] != null ? to[0] : WonderClient.find(w.id);
            Dreamrift.LOG.info("GALLERY " + w.id + " has " + WonderClient.count() + " shown, to be seen at " + at);
            if (at != null && (does == null || flies || to[0] != null)) {
                Vec3d d = at.subtract(p.getEyePos());
                turn(p, (float)Math.toDegrees(Math.atan2(-d.x, d.z)) + aside, (float)-Math.toDegrees(Math.atan2(d.y, d.horizontalLength())) - up);
            }
        }, settle);
    }

    private static List<Wonders.Active> live(ServerPlayerEntity viewer) {
        return Wonders.of(viewer.getUuid());
    }

    private static void turn(ClientPlayerEntity p, float yaw, float pitch) {
        p.setYaw(yaw);
        p.setPitch(pitch);
        p.prevYaw = p.headYaw = p.prevHeadYaw = yaw;
        p.prevPitch = pitch;
    }

    static void init() {
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.START_CLIENT_TICK.register(client -> {
            java.util.function.Consumer<MinecraftClient> what = doing;
            if (client.player != null && client.world != null) {
                if (now == Wonder.RAIN_UP && WonderClient.count() > 0 && WonderClient.find("rain_up") == null) {
                    WonderClient.skip(20);
                }
                boolean walks = what != null;
                if (walks) {
                    what.accept(client);
                } else {
                    Vec3d at = watch;
                    if (at != null) {
                        Vec3d d = at.subtract(client.player.getEyePos());
                        turn(client.player, (float)Math.toDegrees(Math.atan2(-d.x, d.z)), (float)-Math.toDegrees(Math.atan2(d.y, d.horizontalLength())));
                    }
                    client.options.forwardKey.setPressed(false);
                    client.options.jumpKey.setPressed(false);
                    client.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON);
                    client.options.getFov().setValue(56);
                }
            }
        });
    }

    static void views(ServerPlayerEntity v) {
        view(v, "0_first", Wonder.WHALE, 700, 0, 7, 0, 0, 0, 190);
        view(v, "1_comes", Wonder.WHALE, 30, 0, 7, 0, 0, 0, 14);
        view(v, "2_under", Wonder.WHALE, 330, 0, 7, 0, 0, 0, 14);
        view(v, "3_goes", Wonder.WHALE, 300, 0, 7, 0, 0, 0, 14);
        view(v, "1_far", Wonder.SLEEPER, 60, 0, 7, 0, 0, 0, 40);
        view(v, "2_side", Wonder.SLEEPER, 80, 16, 8, 0, 14, 0, 14);
        far(v, "3_face", Wonder.SLEEPER, 40);
        view(v, "1_brings", Wonder.HAND, 330, 0, 7, 0, 0, 0, 40);
        view(v, "2_sets", Wonder.HAND, 60, 0, 7, 0, 0, 0, 14);
        near(v, "3_lives", Wonder.HAND, 420, 0, 0, 7, 1000, 0, 14, null);
        view(v, "1_ajar", Wonder.DOOR, 60, 0, 7, 0, 0, 0, 40);
        view(v, "2_opens", Wonder.DOOR, 60, () -> Vec3d.ofBottomCenter(DreamWorld.origin(DreamerState.of(v).plot)).add(0, 7, 0), null, 0, 0, 80, true, c -> com.windykindy49.dreamrift.client.ClientDream.timeOfDay = 20500);
        view(v, "3_open", Wonder.DOOR, 60, () -> Vec3d.ofBottomCenter(DreamWorld.origin(DreamerState.of(v).plot)).add(0, 7, 0), null, 0, 0, 240, true, c -> com.windykindy49.dreamrift.client.ClientDream.timeOfDay = 22400);
        view(v, "1_line", Wonder.WALK, 60, 0, 7, 0, 0, 0, 40);
        view(v, "2_near", Wonder.WALK, 60, 0, 7, 0, 20, 0, 14);
        view(v, "1_far", Wonder.SHIP, 500, 0, 7, 0, 0, 0, 40);
        view(v, "2_by", Wonder.SHIP, 480, 0, 7, 0, 0, 0, 14);
        view(v, "1_tree", Wonder.TREE, 60, 0, 7, 0, 0, 0, 40);
        view(v, "2_low", Wonder.TREE, 60, 0, 7, 0, 10, -14, 14);
        view(v, "1_over", Wonder.OVER, 60, 0, 7, 0, 0, 0, 160);
        view(v, "2_over", Wonder.OVER, 60, 9, 2, 6, 10, -20, 60);
        view(v, "1_high", Wonder.TIDE, 1900, 0, 9, 0, 0, 0, 40);
        view(v, "2_high", Wonder.TIDE, 60, 14, 3, 4, 40, 0, 14);
        view(v, "1_near", Wonder.MOON, 260, 0, 7, 0, 0, 0, 40);
        view(v, "2_near", Wonder.MOON, 400, 0, 7, 0, 0, 0, 14);
        near(v, "1", Wonder.DOOR_PAIR, 0, 2.4, 20, 0.5, 1.0, 0, 40, null);
        java.util.function.Supplier<Vec3d> second = () -> live(v).isEmpty() ? null : Vec3d.ofBottomCenter(BlockPos.fromLong(live(v).get(0).data.getLong("b")));
        view(v, "2", Wonder.DOOR_PAIR, 0, () -> {
            Vec3d b = second.get(), o = Vec3d.ofBottomCenter(DreamWorld.origin(DreamerState.of(v).plot));
            double turn = b == null ? 0.0 : Math.atan2(o.z - b.z, o.x - b.x) + 1.7;
            return b == null ? o.add(0, 5, 0) : b.add(Math.cos(turn) * 6.0, 2.0, Math.sin(turn) * 6.0);
        }, () -> second.get() == null ? null : second.get().add(0, 1.0, 0), 0, 0, 14, true, null);
        near(v, "1", Wonder.STAIR_HOME, 0, 18, 40, -5, -5, 0, 40, null);
        near(v, "2", Wonder.STAIR_HOME, 0, 6, 0, 3, 0, 0, 14, null);
        near(v, "1", Wonder.SMALL_HOUSE, 0, 2.0, 0, 0.4, 0.8, 0, 90, null);
        near(v, "2", Wonder.SMALL_HOUSE, 0, 1.5, 180, 0.2, 0.8, 0, 60, null);
        near(v, "3", Wonder.SMALL_HOUSE, 0, 1.6, 180, 0.4, 14, 0, 60, null);
        near(v, "1", Wonder.GREAT_TABLE, 0, 24, 30, -5, -2, 0, 40, null);
        near(v, "2", Wonder.GREAT_TABLE, 0, 9, 120, 3, 0.5, 0, 14, null);
        near(v, "1", Wonder.AIR_WALK, 0, 3, 0, 1.0, 0.5, 0, 40, null);
        near(v, "1", Wonder.WATER_BALL, 0, 10, 10, 1.0, 0.5, 0, 40, null);
        near(v, "2", Wonder.WATER_BALL, 0, 5.5, 40, 0.0, 0.5, 0, 14, null);
        near(v, "1", Wonder.LIGHT_COLUMN, 0, 17, 20, 4, 8, 0, 40, null);
        near(v, "2", Wonder.LIGHT_COLUMN, 0, 4, 80, 1, 2.4, 0, 14, null);
        near(v, "1", Wonder.BED_FIELD, 0, 13, 20, 6, 0, 0, 40, null);
        near(v, "2", Wonder.BED_FIELD, 0, 7, 70, 2.5, 0, 0, 14, null);
        near(v, "1", Wonder.PARLOUR, 0, 4.5, 10, 0.4, 1.0, 0, 40, null);
        near(v, "2", Wonder.PARLOUR, 0, 17, 30, 5, 1.0, 0, 14, null);
        near(v, "1", Wonder.SWING, 0, 6, 50, 0.8, 1.6, 0, 40, null);
        near(v, "1", Wonder.MUSIC_FAR, 0, 5, 10, 0.6, 0.2, 0, 40, null);
        view(v, "0_from", Wonder.RED_THREAD, 0, 3, 3, 4, 0, 0, 40);
        near(v, "1", Wonder.RED_THREAD, 0, 6, 0, 1.6, 0.0, 0, 14, null);
        near(v, "1", Wonder.BACK_TURNED, 0, 3.0, 15, 0.4, 0.4, 0, 40, null);
        near(v, "2", Wonder.BACK_TURNED, 0, 3.6, 110, 0.2, 0.2, 0, 14, null);
        near(v, "1", Wonder.CROWD, 0, 11, 10, 2.5, 0.8, 0, 40, null);
        near(v, "2", Wonder.CROWD, 0, 5, 200, 0.6, 0.8, 0, 14, null);
        near(v, "1", Wonder.STAR_FELL, 0, 9, 0, 2, 3.0, 0, 40, null);
        near(v, "2_lies", Wonder.STAR_FELL, 0, 7, 0, 2, 0.4, 0, 100, null);
        near(v, "1", Wonder.SNOW_TREE, 0, 9, 10, 2, 3.2, 0, 60, null);
        view(v, "1", Wonder.FISH_AIR, 0, 0, 6, 0, 0, 0, 60);
        view(v, "2", Wonder.FISH_AIR, 100, 8, 8, 8, 0, 0, 30);
        view(v, "1", Wonder.RAIN_UP, 380, 24, 2, 0, 0, 0, 60);
        near(v, "1", Wonder.WORDS, 0, 11, 0, 2, 4.6, 0, 130, null);
        near(v, "2", Wonder.WORDS, 0, 11, 0, 2, 4.6, 0, 60, null);
        near(v, "1", Wonder.MOTH_SHAPE, 0, 9, 60, 3, 4.6, 0, 130, null);
        near(v, "2", Wonder.MOTH_SHAPE, 0, 10, 120, 5, 4.6, 0, 130, null);
        view(v, "1", Wonder.FEATHERS, 60, 6, 3, 6, 0, 0, 90);
        view(v, "1", Wonder.LANTERNS, 60, 0, 7, 0, 0, 0, 60);
        view(v, "1", Wonder.PAPER_BIRDS, 60, 0, 4, 0, 0, 0, 60);
        view(v, "1", Wonder.WAVE_SELF, 60, 0, 6, 0, 0, 0, 60);
        view(v, "1", Wonder.DAWN_TWICE, 1240, 0, 7, 0, 0, 0, 60);
        view(v, "1", Wonder.BREATH, 60, 0, 6, 0, 0, 0, 92);
        // those that something has to be done for: on the ground of the island to the east, walking, jumping, standing still
        java.util.function.Consumer<MinecraftClient> walk = c -> {
            c.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK);
            c.options.forwardKey.setPressed(true);
            c.player.setYaw(c.player.getYaw() + 9.0F);
            c.player.setPitch(34.0F);
        }, jump = c -> {
            c.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK);
            c.options.forwardKey.setPressed(false);
            c.options.jumpKey.setPressed(c.player.age % 40 < 3);
            c.player.setPitch(38.0F);
        }, stand = c -> {
            c.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT);
            c.options.forwardKey.setPressed(false);
            c.options.jumpKey.setPressed(false);
            c.player.setPitch(-24.0F);
        };
        ground(v, "2_walk", Wonder.PETALS, 150, walk);
        ground(v, "2_jump", Wonder.RIPPLE, 60, jump);
        ground(v, "3_walk", Wonder.RIPPLE, 60, walk);
        ground(v, "2_still", Wonder.PAPER_BIRDS, 330, stand);
        ground(v, "2_walk", Wonder.LATE_SHADOW, 70, walk);
        ground(v, "3_still", Wonder.LATE_SHADOW, 60, stand);
        Dreamrift.LOG.info("GALLERY wonders: " + Wonder.values().length + " " + Wonder.WHALE.name().toLowerCase(Locale.ROOT));
    }

    /** What stands on the horizon, from half the way to it. */
    private static void far(ServerPlayerEntity viewer, String name, Wonder w, int settle) {
        view(viewer, name, w, 0, () -> Vec3d.ofBottomCenter(DreamWorld.origin(DreamerState.of(viewer).plot)).add(0, 9, 0), null, 0, 0, settle, true, c -> c.options.getFov().setValue(30));
    }

    /** On the ground of one of the islands, seen from outside of oneself. */
    private static void ground(ServerPlayerEntity viewer, String name, Wonder w, int settle, java.util.function.Consumer<MinecraftClient> does) {
        view(viewer, name, w, 0, () -> {
            Dreamer d = DreamerState.of(viewer);
            BlockPos o = DreamWorld.origin(d.plot), best = o.up();
            ServerWorld world = DreamWorld.world(viewer.getServer());
            int most = 0;
            for (long[] isle : d.isles) {
                for (BlockPos p : BlockPos.iterate(new BlockPos((int)isle[0] - 6, (int)isle[1] - 6, (int)isle[2] - 6), new BlockPos((int)isle[0] + 6, (int)isle[1] + 6, (int)isle[2] + 6))) {
                    int good = 0;
                    for (BlockPos q : BlockPos.iterate(p.add(-3, 0, -3), p.add(3, 0, 3))) {
                        good += world.getBlockState(q.down()).isSolidBlock(world, q.down()) && world.getBlockState(q).getCollisionShape(world, q).isEmpty() && world.getBlockState(q.up()).isAir() ? 1 : 0;
                    }
                    if (good > most) {
                        most = good;
                        best = p.toImmutable();
                    }
                }
            }
            Dreamrift.LOG.info("GALLERY stands at " + best.toShortString() + ", with " + most + " of 49 blocks of ground about it");
            return Vec3d.ofBottomCenter(best);
        }, null, 0, 0, settle, false, does);
    }
}
