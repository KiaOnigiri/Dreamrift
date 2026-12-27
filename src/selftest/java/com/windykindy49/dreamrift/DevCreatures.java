package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Property;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;

/**
 * One thing at a time before the camera: every creature of the mod from before and from behind, by day and those that shine by night too (-Ddreamrift.selftest=creatures), or
 * every block (blocks). The camera and the stage wait for one another, so that a slow machine takes the same pictures as a quick one. -Ddreamrift.gallery.from=<n>
 * goes on from the n-th view, -Ddreamrift.gallery.only=<part of a name>,... takes only those. Never shipped.
 */
public final class DevCreatures {
    /** What the camera is asked to take; it sets this back to null when it has. */
    static volatile String want;
    static volatile int patience;
    static volatile boolean over;
    /** A state the client alone is to see in the middle of the stage. */
    static volatile BlockState clientState;
    /** What the client is to do by itself just before the picture is taken. */
    static volatile Runnable clientDo;
    static volatile BlockPos stageAt;
    private static final int Y = 150;
    private static final List<View> VIEWS = new ArrayList<>();
    private static ServerPlayerEntity viewer;
    private static int t = -1, at, settle;
    private static Entity shown;

    private DevCreatures() {
    }

    private record View(String name, Runnable set, int settle) {
    }

    /** One more picture to be taken: what is to be done for it, what the client does by itself just before, and for how long all of it is let be. */
    static void add(String name, Runnable set, Runnable client, int settle) {
        VIEWS.add(new View(name, () -> {
            set.run();
            clientDo = client;
        }, settle));
    }

    public static void init(String mode) {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (viewer == null) {
                viewer = handler.player;
                t = 0;
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> tick(server, mode));
    }

    private static void tick(MinecraftServer server, String mode) {
        if (viewer == null || t < 0) {
            return;
        }
        t++;
        ServerWorld w = server.getOverworld();
        if (t == 20) {
            stage(server, w);
            switch (mode) {
                case "blocks" -> blocks(w);
                case "screens" -> screens(w);
                case "wonders" -> DevWonders.views(viewer);
                case "greats" -> greats(w);
                case "nail" -> nails(w);
                default -> creatures(w);
            }
            String only = System.getProperty("dreamrift.gallery.only", "");
            if (!only.isEmpty()) {
                VIEWS.removeIf(v -> java.util.Arrays.stream(only.split(",")).noneMatch(v.name::contains));
            }
            at = Integer.getInteger("dreamrift.gallery.from", 0) - 1;
            Dreamrift.LOG.info("GALLERY of " + VIEWS.size() + " views");
        }
        if (t < 60 || want != null || --settle > 0) {
            return;
        }
        if (++at >= VIEWS.size()) {
            Dreamrift.LOG.info("GALLERY DONE");
            t = -1;
            over = true;
            return;
        }
        View v = VIEWS.get(at);
        Dreamrift.LOG.info("GALLERY view " + at + " " + v.name);
        v.set.run();
        settle = 2;
        patience = v.settle;
        want = v.name;
        stageAt = new BlockPos(0, Y, 0);
    }

    private static void stage(MinecraftServer server, ServerWorld w) {
        w.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
        w.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(false, server);
        w.getGameRules().get(GameRules.RANDOM_TICK_SPEED).set(0, server);
        w.setWeather(100000, 0, false, false);
        w.setTimeOfDay(4500L);
        viewer.changeGameMode(GameMode.SPECTATOR);
        viewer.teleport(w, 0.5, Y + 2, -6.0, 0.0F, 0.0F);
        for (int x = -14; x <= 14; x++) {
            for (int z = -14; z <= 14; z++) {
                w.setBlockState(new BlockPos(x, Y - 1, z), Blocks.SMOOTH_STONE.getDefaultState(), Block.NOTIFY_LISTENERS);
            }
        }
    }

    /** The camera: round is the angle from the front of what stands in the middle, up how high over its middle, both in degrees. */
    private static void camera(ServerWorld w, double midX, double midY, double midZ, double away, double round, double up) {
        double r = Math.toRadians(round), u = Math.toRadians(up);
        double cx = midX - Math.sin(r) * Math.cos(u) * away, cz = midZ - Math.cos(r) * Math.cos(u) * away, cy = midY + Math.sin(u) * away;
        float yaw = (float)Math.toDegrees(Math.atan2(-(midX - cx), midZ - cz)), pitch = (float)up;
        viewer.teleport(w, cx, cy - viewer.getStandingEyeHeight(), cz, yaw, pitch);
    }

    private static void set(Entity e, String states) {
        for (String s : states.isEmpty() ? new String[0] : states.split(";")) {
            String[] kv = s.split("=");
            for (Class<?> c = e.getClass(); c != null; c = c.getSuperclass()) {
                try {
                    Field f = c.getDeclaredField(kv[0]);
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked") TrackedData<Object> data = (TrackedData<Object>)f.get(null);
                    Object now = e.getDataTracker().get(data);
                    e.getDataTracker().set(data, now instanceof Boolean ? (Object)Boolean.valueOf(kv[1]) : now instanceof Byte ? (Object)Byte.valueOf(kv[1]) : now instanceof Float ? (Object)Float.valueOf(kv[1])
                        : (Object)Integer.valueOf(kv[1]));
                    break;
                } catch (NoSuchFieldException none) {
                    // it may be a field of the class it is made from
                } catch (Exception wrong) {
                    Dreamrift.LOG.error("GALLERY could not set " + s + " of " + e, wrong);
                }
            }
        }
    }

    private static void one(ServerWorld w, String name, EntityType<?> type, String states, double round, double up, double near, boolean night) {
        VIEWS.add(new View(name, () -> {
            w.setTimeOfDay(night ? 18000L : 4500L);
            for (Entity e : w.getEntitiesByClass(Entity.class, new Box(-40, Y - 30, -40, 40, Y + 60, 40), e -> !(e instanceof PlayerEntity))) {
                e.discard();
            }
            Entity e = type.create(w);
            shown = e;
            double h = e.getHeight();
            e.refreshPositionAndAngles(0.5, Y + (e instanceof com.windykindy49.dreamrift.entity.SkyWhaleEntity ? 6 : e instanceof com.windykindy49.dreamrift.entity.DreamMothEntity ? 1 : 0), 0.5, 180.0F, 0.0F);
            e.setNoGravity(true);
            if (e instanceof MobEntity m) {
                m.setAiDisabled(true);
                m.setPersistent();
                m.bodyYaw = m.prevBodyYaw = 180.0F;
                m.headYaw = m.prevHeadYaw = 180.0F;
            }
            set(e, states);
            if (e instanceof com.windykindy49.dreamrift.entity.SkyWhaleEntity whale) {
                // lying by its bank: it leaves when the time comes round, and that is not now
                BlockPos bank = new BlockPos(0, Y + 7, 0);
                whale.setRoute(bank, bank.add(0, 0, -200), w.getTime() - com.windykindy49.dreamrift.entity.SkyWhaleEntity.DOCK + 45L);
            }
            w.spawnEntity(e);
            double size = Math.max(h, e.getWidth() * 1.1);
            camera(w, 0.5, e.getY() + h * 0.5, 0.5, (size * 1.05 + 0.7) * near, round, up);
        }, 14));
    }

    /** The face from near by, a little from the side, at the height of the eyes. */
    private static void face(ServerWorld w, String name, EntityType<?> type, String states) {
        one(w, name, type, states, -24.0, 4.0, 1.0, false);
        View plain = VIEWS.remove(VIEWS.size() - 1);
        VIEWS.add(new View(name, () -> {
            plain.set.run();
            camera(w, 0.5, shown.getEyeY(), 0.5, Math.max(1.1, shown.getWidth() * 1.25 + 0.6), -24.0, 4.0);
        }, plain.settle));
    }

    private static void creatures(ServerWorld w) {
        Object[][] who = {
            {"sandman", ModEntities.SANDMAN, "", 1.0}, {"sleepwalker", ModEntities.SLEEPWALKER, "", 1.0}, {"sleepwalker_awake", ModEntities.SLEEPWALKER, "AWAKE=true", 1.0},
            {"first_dreamer", ModEntities.FIRST_DREAMER, "", 1.0}, {"uninvited", ModEntities.UNINVITED, "", 1.0}, {"crypt_guard", ModEntities.CRYPT_GUARD, "", 1.0},
            {"crypt_guard_kneeling", ModEntities.CRYPT_GUARD, "KNEELING=true", 1.0}, {"woven_guardian", ModEntities.WOVEN_GUARDIAN, "", 1.0}, {"woven_guardian_roused", ModEntities.WOVEN_GUARDIAN, "ROUSED=true", 1.0},
            {"passerby", ModEntities.PASSERBY, "", 1.0}, {"rag_guardian", ModEntities.RAG_GUARDIAN, "", 1.0}, {"dream_moth", ModEntities.DREAM_MOTH, "", 1.2}, {"drowser", ModEntities.DROWSER, "", 1.0},
            {"companion_calf", ModEntities.COMPANION, "KIND=1", 0.9}, {"companion_sheep", ModEntities.COMPANION, "KIND=2", 1.2}, {"companion_nightmare", ModEntities.COMPANION, "KIND=3", 1.2},
            {"companion_firefly", ModEntities.COMPANION, "KIND=0", 1.2}, {"dream_firefly", ModEntities.DREAM_FIREFLY, "", 1.2},
            {"raft", ModEntities.RAFT, "", 1.0}, {"sky_whale", ModEntities.SKY_WHALE, "", 1.1}, {"sleepless", ModEntities.SLEEPLESS, "", 1.0}, {"nightmare", ModEntities.NIGHTMARE, "", 1.0},
            {"night_terror", ModEntities.NIGHT_TERROR, "VEILED=false", 1.35}, {"night_terror_veiled", ModEntities.NIGHT_TERROR, "", 1.35}, {"night_terror_stunned", ModEntities.NIGHT_TERROR, "VEILED=false;STATE=4", 1.35}, {"night_terror_calls", ModEntities.NIGHT_TERROR, "VEILED=false;STATE=2", 1.35}, {"terror_shadow", ModEntities.TERROR_SHADOW, "", 1.35}, {"wandering_nightmare", ModEntities.WANDERING_NIGHTMARE, "", 1.2},
            {"great_nightmare", ModEntities.WANDERING_NIGHTMARE, "GREAT=true", 2.2}, {"dream_eater", ModEntities.DREAM_EATER, "STATE=1", 2.3}, {"shade", ModEntities.SHADE, "", 1.0},
            {"rift", ModEntities.RIFT, "", 1.0}};
        for (Object[] c : who) {
            one(w, "a_" + c[0] + "_1", (EntityType<?>)c[1], (String)c[2], 32.0, 10.0, (Double)c[3], false);
            one(w, "a_" + c[0] + "_2", (EntityType<?>)c[1], (String)c[2], 212.0, 14.0, (Double)c[3], false);
        }
        one(w, "a_dream_eater_side", ModEntities.DREAM_EATER, "STATE=1", 80.0, 4.0, 2.0, false);
        one(w, "a_dream_eater_side2", ModEntities.DREAM_EATER, "STATE=1", -80.0, 4.0, 2.0, false);
        for (Object[] c : new Object[][]{{"asleep", "STATE=0"}, {"open", "STATE=1;JAW=1.0"}, {"stunned", "STATE=2;JAW=0.4"}}) {
            one(w, "a_dream_eater_" + c[0], ModEntities.DREAM_EATER, (String)c[1], 32.0, 10.0, 2.2, false);
            one(w, "n_dream_eater_" + c[0], ModEntities.DREAM_EATER, (String)c[1], -24.0, 5.0, 2.0, true);
        }
        one(w, "a_wandering_nightmare_front", ModEntities.WANDERING_NIGHTMARE, "", 28.0, 8.0, 1.6, false);
        one(w, "a_sky_whale_top", ModEntities.SKY_WHALE, "", 50.0, 40.0, 1.2, false);
        for (Object[] c : who) {
            String n = (String)c[0];
            face(w, "h_" + n, (EntityType<?>)c[1], (String)c[2]);
            if (List.of("sleepwalker", "sleepwalker_awake", "crypt_guard", "woven_guardian_roused", "drowser", "sleepless", "nightmare", "night_terror", "terror_shadow", "wandering_nightmare", "great_nightmare",
                "dream_eater", "companion_nightmare", "companion_firefly", "dream_firefly", "sky_whale").contains(n)) {
                one(w, "n_" + n, (EntityType<?>)c[1], (String)c[2], -32.0, 8.0, (Double)c[3], true);
            }
        }
    }

    private static void block(ServerWorld w, String name, BlockState s, BlockState beside, BlockPos off, Runnable after, int settle) {
        VIEWS.add(new View(name, () -> {
            w.setTimeOfDay(4500L);
            for (BlockPos p : BlockPos.iterate(-3, Y, -3, 3, Y + 4, 3)) {
                w.setBlockState(p, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
            }
            for (Entity e : w.getEntitiesByClass(Entity.class, new Box(-40, Y - 30, -40, 40, Y + 60, 40), e -> !(e instanceof PlayerEntity))) {
                e.discard();
            }
            BlockPos at = new BlockPos(0, Y, 0);
            if (beside != null) {
                w.setBlockState(at.add(off), beside, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            }
            w.setBlockState(at, s, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            if (after != null) {
                after.run();
            }
            camera(w, 0.5, Y + 0.5, 0.5, 1.95, -28.0, 24.0);
        }, settle));
    }

    /** The great ones from several sides, by day and by night, their trophies all round, in a slot and on a shelf, and their pages. */
    private static void greats(ServerWorld w) {
        one(w, "0_first", ModEntities.SANDMAN, "", 32.0, 10.0, 1.0, false);
        for (Object[] c : new Object[][]{{"1", 34.0, 10.0, 4.0, false}, {"2", 208.0, 16.0, 4.0, false}, {"3_side", 86.0, 4.0, 4.4, false}, {"4_front", -14.0, 5.0, 3.6, false}, {"5_night", 30.0, 6.0, 3.6, true}, {"6_night_side", -80.0, 4.0, 4.2, true}}) {
            one(w, "g_nightmare_" + c[0], ModEntities.WANDERING_NIGHTMARE, "GREAT=true", (Double)c[1], (Double)c[2], (Double)c[3], (Boolean)c[4]);
        }
        BlockState terror = ModBlocks.TERROR_TROPHY.getDefaultState(), eater = ModBlocks.EATER_TROPHY.getDefaultState();
        for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
            block(w, "t_eater_" + d.asString(), eater.with(net.minecraft.block.HorizontalFacingBlock.FACING, d), null, BlockPos.ORIGIN, null, 9);
        }
        block(w, "t_pair", eater, terror, new BlockPos(1, 0, 0), null, 9);
        screen("t_slot", () -> {
            net.minecraft.inventory.SimpleInventory chest = new net.minecraft.inventory.SimpleInventory(9);
            chest.setStack(3, new net.minecraft.item.ItemStack(com.windykindy49.dreamrift.registry.ModItems.EATER_TROPHY));
            chest.setStack(5, new net.minecraft.item.ItemStack(com.windykindy49.dreamrift.registry.ModItems.TERROR_TROPHY));
            viewer.openHandledScreen(new net.minecraft.screen.SimpleNamedScreenHandlerFactory((id, pockets, player) -> new net.minecraft.screen.GenericContainerScreenHandler(net.minecraft.screen.ScreenHandlerType.GENERIC_9X1, id, pockets, chest, 1), net.minecraft.text.Text.literal("...")));
        }, null);
        for (int i = 0; i < 4; i++) {
            book("eater_" + i, "eater", i);
        }
        for (int i = 0; i < 3; i++) {
            book("invasion_" + i, "invasion", i);
        }
        book("wanderers", "wanderers", 0);
    }

    /** The nails, set down and driven in; the moon on its thread; those who have come to pull. */
    private static void nails(ServerWorld w) {
        Block[] all = {ModBlocks.BAD_NAIL, ModBlocks.MIDNIGHT_NAIL, ModBlocks.PIN_NAIL, ModBlocks.EATER_NAIL, ModBlocks.DOUBLE_NAIL, ModBlocks.THIRTEENTH_NAIL, ModBlocks.SLEEPLESS_NAIL, ModBlocks.COCKEREL_NAIL};
        net.minecraft.state.property.IntProperty in = com.windykindy49.dreamrift.block.MoonNailBlock.DRIVEN;
        net.minecraft.state.property.BooleanProperty holds = com.windykindy49.dreamrift.block.MoonNailBlock.HOLDS;
        Runnable lawn = () -> {
            for (Entity e : w.getEntitiesByClass(Entity.class, new Box(-40, Y - 30, -40, 40, Y + 60, 40), e -> !(e instanceof PlayerEntity))) {
                e.discard();
            }
            for (int x = -14; x <= 14; x++) {
                for (int z = -14; z <= 14; z++) {
                    w.setBlockState(new BlockPos(x, Y - 1, z), Blocks.GRASS_BLOCK.getDefaultState(), Block.NOTIFY_LISTENERS);
                    for (int y = 0; y < 5; y++) {
                        w.setBlockState(new BlockPos(x, Y + y, z), Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.SKIP_DROPS);
                    }
                }
            }
            com.windykindy49.dreamrift.net.Net.nail(viewer, null, 0, 0, null);
        };
        // (the first picture of all comes before the hour has changed: it is not looked at)
        VIEWS.add(new View("n0_nothing", () -> {
            lawn.run();
            w.setTimeOfDay(4500L);
            camera(w, 0.5, Y + 0.4, 0.5, 4.6, 0.0, 26.0);
        }, 40));
        for (int k = 0; k < all.length; k++) {
            Block nail = all[k];
            String id = Registries.BLOCK.getId(nail).getPath();
            VIEWS.add(new View("n1_" + id, () -> {
                lawn.run();
                w.setTimeOfDay(4500L);
                for (int i = 0; i < 4; i++) {
                    w.setBlockState(new BlockPos(3 - i * 2, Y, 0), nail.getDefaultState().with(in, i), Block.NOTIFY_LISTENERS);
                }
                camera(w, 0.5, Y + 0.4, 0.5, 4.6, 0.0, 26.0);
            }, 30));
            VIEWS.add(new View("n2_" + id + "_near", () -> {
                lawn.run();
                w.setTimeOfDay(18000L);
                w.setBlockState(new BlockPos(0, Y, 0), nail.getDefaultState().with(in, 2).with(holds, true), Block.NOTIFY_LISTENERS);
                com.windykindy49.dreamrift.net.Net.nail(viewer, new BlockPos(0, Y, 0), 2, 0, null);
                camera(w, 0.5, Y + 0.45, 0.5, 1.7, 24.0, 32.0);
            }, 60));
        }
        for (int k = 0; k < 3; k++) {
            int far = new int[]{4, 11, 26}[k];
            VIEWS.add(new View("n3_moon_" + k, () -> {
                lawn.run();
                w.setTimeOfDay(15000L);
                w.setBlockState(new BlockPos(0, Y, 0), ModBlocks.MIDNIGHT_NAIL.getDefaultState().with(in, 3).with(holds, true), Block.NOTIFY_LISTENERS);
                com.windykindy49.dreamrift.net.Net.nail(viewer, new BlockPos(0, Y, 0), 3, 0, null);
                viewer.teleport(w, 0.5 - far, Y + (far > 20 ? 4.0 : 0.2), 0.5 + far * 0.35, -90.0F - (float)Math.toDegrees(Math.atan2(0.35, 1.0)) * 0.6F, far > 20 ? -16.0F : -20.0F);
            }, 70));
        }
        for (int k = 0; k < 2; k++) {
            int kind = k;
            VIEWS.add(new View("n4_pullers_" + (k == 0 ? "at_it" : "from_afar"), () -> {
                lawn.run();
                w.setTimeOfDay(15500L);
                w.setBlockState(new BlockPos(0, Y, 0), ModBlocks.EATER_NAIL.getDefaultState().with(in, 2).with(holds, true), Block.NOTIFY_LISTENERS);
                com.windykindy49.dreamrift.net.Net.nail(viewer, new BlockPos(0, Y, 0), 2, 0, null);
                for (int i = 0; i < 3; i++) {
                    com.windykindy49.dreamrift.entity.SleeplessEntity e = ModEntities.SLEEPLESS.create(w);
                    double a = i * 2.1 + 0.5, r = kind == 0 ? 1.5 : 6.0 + i;
                    double x = 0.5 + Math.cos(a) * r, z = 0.5 + Math.sin(a) * r;
                    float yaw = (float)Math.toDegrees(Math.atan2(-(0.5 - x), 0.5 - z));
                    e.refreshPositionAndAngles(x, Y, z, yaw, 0.0F);
                    e.setAiDisabled(true);
                    e.setPersistent();
                    e.bodyYaw = e.prevBodyYaw = e.headYaw = e.prevHeadYaw = yaw;
                    set(e, "HANDS=" + (kind == 0 ? 2 : 1));
                    w.spawnEntity(e);
                }
                camera(w, 0.5, Y + (kind == 0 ? 0.8 : 2.4), 0.5, kind == 0 ? 4.2 : 10.0, 64.0, kind == 0 ? 10.0 : -6.0);
            }, 60));
        }
        // about a drawing pin they are toys, and a step farther off they are not; and of a nail with two heads there are two, each on a thread
        VIEWS.add(new View("n6_toys", () -> {
            lawn.run();
            w.setTimeOfDay(15500L);
            w.setBlockState(new BlockPos(0, Y, 0), ModBlocks.PIN_NAIL.getDefaultState().with(in, 2).with(holds, true), Block.NOTIFY_LISTENERS);
            com.windykindy49.dreamrift.net.Net.nail(viewer, new BlockPos(0, Y, 0), 2, 0, null);
            for (int i = 0; i < 4; i++) {
                com.windykindy49.dreamrift.entity.SleeplessEntity e = ModEntities.SLEEPLESS.create(w);
                double a = i * 1.7 + 0.5, r = i == 3 ? 4.0 : 1.4;
                double x = 0.5 + Math.cos(a) * r, z = 0.5 + Math.sin(a) * r;
                float yaw = (float)Math.toDegrees(Math.atan2(-(0.5 - x), 0.5 - z));
                e.refreshPositionAndAngles(x, Y, z, yaw, 0.0F);
                e.setAiDisabled(true);
                e.setPersistent();
                e.bodyYaw = e.prevBodyYaw = e.headYaw = e.prevHeadYaw = yaw;
                e.shrink(i < 3);
                w.spawnEntity(e);
            }
            camera(w, 0.5, Y + 0.7, 0.5, 5.0, 64.0, 14.0);
        }, 70));
        VIEWS.add(new View("n7_two_of_them", () -> {
            lawn.run();
            w.setTimeOfDay(15000L);
            BlockPos other = new BlockPos(3, Y, -5);
            for (BlockPos q : new BlockPos[]{new BlockPos(0, Y, 0), other}) {
                w.setBlockState(q, ModBlocks.DOUBLE_NAIL.getDefaultState().with(in, 2).with(holds, true), Block.NOTIFY_LISTENERS);
            }
            com.windykindy49.dreamrift.net.Net.nail(viewer, new BlockPos(0, Y, 0), 2, 0, other);
            viewer.teleport(w, 0.5 - 7.0, Y + 0.2, 0.5 + 1.0, -100.0F, -12.0F);
        }, 70));
        // what is kept of the last ones: on a wall, on the floor, and in the light of day
        for (int k = 0; k < 4; k++) {
            int how = k;
            VIEWS.add(new View("n8_keepsakes_" + k, () -> {
                lawn.run();
                w.setTimeOfDay(how == 3 ? 18000L : 4500L);
                Block[] kept = {ModBlocks.MANAGER_TROPHY, ModBlocks.BOGEY_TROPHY, ModBlocks.DOUBLE_TROPHY};
                for (int x = -4; x <= 4; x++) {
                    for (int y = 0; y < 4; y++) {
                        w.setBlockState(new BlockPos(x, Y + y, 2), (y == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.CALCITE).getDefaultState(), Block.NOTIFY_LISTENERS);
                    }
                }
                net.minecraft.state.property.DirectionProperty facing = net.minecraft.block.HorizontalFacingBlock.FACING;
                for (int i = 0; i < 3; i++) {
                    BlockPos on = new BlockPos(2 - i * 2, i == 2 ? Y + 1 : Y + 1, 1);
                    if (i == 2) {
                        w.setBlockState(on.down(), Blocks.DARK_OAK_SLAB.getDefaultState().with(net.minecraft.block.SlabBlock.TYPE, net.minecraft.block.enums.SlabType.TOP), Block.NOTIFY_LISTENERS);
                    }
                    w.setBlockState(on, kept[i].getDefaultState().with(facing, net.minecraft.util.math.Direction.NORTH), Block.NOTIFY_LISTENERS);
                    w.setBlockState(new BlockPos(3 - i * 3, Y, -3), kept[i].getDefaultState().with(facing, net.minecraft.util.math.Direction.NORTH), Block.NOTIFY_LISTENERS);
                }
                if (how == 3) {
                    w.setBlockState(new BlockPos(3, Y + 2, 1), Blocks.WALL_TORCH.getDefaultState().with(net.minecraft.block.WallTorchBlock.FACING, net.minecraft.util.math.Direction.NORTH), Block.NOTIFY_LISTENERS);
                    w.setBlockState(new BlockPos(-3, Y + 2, 1), Blocks.WALL_TORCH.getDefaultState().with(net.minecraft.block.WallTorchBlock.FACING, net.minecraft.util.math.Direction.NORTH), Block.NOTIFY_LISTENERS);
                }
                if (how == 0 || how == 3) {
                    camera(w, 0.5, Y + 1.5, 1.6, 3.4, 0.0, 8.0);
                } else if (how == 1) {
                    camera(w, 0.5, Y + 0.4, -2.5, 4.2, 20.0, 24.0);
                } else {
                    camera(w, -2.5, Y + 0.3, -2.5, 1.5, 25.0, 42.0);
                }
            }, how == 1 ? 47 : 40));
        }
        // those who sit on the moon: as one sees them, and through half-closed eyes
        for (int k = 0; k < 4; k++) {
            int many = k == 0 ? 2 : k == 1 ? 4 : 9, wide = k == 3 ? 70 : 30;
            add("n5_from_the_moon_" + k, () -> {
                lawn.run();
                w.setTimeOfDay(15000L);
                w.setBlockState(new BlockPos(0, Y, 0), ModBlocks.EATER_NAIL.getDefaultState().with(in, 2).with(holds, true), Block.NOTIFY_LISTENERS);
                com.windykindy49.dreamrift.net.Net.nail(viewer, new BlockPos(0, Y, 0), 2, many, null);
                viewer.teleport(w, 0.5 - 7.0, Y + 0.2, 0.5 + 3.0, -90.0F, -35.0F);
            }, () -> net.minecraft.client.MinecraftClient.getInstance().options.getFov().setValue(wide), 60 + k * 9);
        }
    }

    private static void blocks(ServerWorld w) {
        for (Block b : Registries.BLOCK) {
            String id = Registries.BLOCK.getId(b).getPath();
            if (!Registries.BLOCK.getId(b).getNamespace().equals("dreamrift")) {
                continue;
            }
            // every state that has a form of its own, but of the ways a block may face only one
            List<BlockState> states = new ArrayList<>();
            for (BlockState s : b.getStateManager().getStates()) {
                boolean plain = true;
                for (Property<?> p : s.getProperties()) {
                    String n = p.getName();
                    plain &= n.equals("facing") ? s.get(p).toString().equals("north") : !n.equals("waterlogged") && !n.equals("powered") && !n.equals("persistent") && !n.equals("distance") && !n.equals("axis")
                        || s.get(p).equals(b.getDefaultState().get(p));
                }
                if (plain && states.size() < 6) {
                    states.add(s);
                }
            }
            for (int i = 0; i < states.size(); i++) {
                block(w, "b_" + id + "_" + i, states.get(i), null, BlockPos.ORIGIN, null, 9);
            }
        }
        // the stations at work: the server would say they stand idle, so the client alone is told
        Block[] at = {ModBlocks.SPINNING_WHEEL, ModBlocks.DREAM_LOOM, ModBlocks.DREAM_STILL, ModBlocks.DREAMER_WORKBENCH};
        for (Block b : at) {
            for (int k = 0; k < 4; k++) {
                BlockState idle = b.getDefaultState();
                block(w, "c_" + Registries.BLOCK.getId(b).getPath() + "_works_" + k, idle, null, BlockPos.ORIGIN,
                    () -> clientState = idle.with(com.windykindy49.dreamrift.station.StationBlock.WORKING, true), 14 + k * 5);
            }
        }
    }

    // ------------------------------------------------------------------ what is seen on screens: the stations, the forge, the book
    private static void screen(String name, Runnable open, Runnable client) {
        VIEWS.add(new View(name, () -> {
            viewer.closeHandledScreen();
            open.run();
            clientDo = client;
        }, 16));
    }

    private static void station(ServerWorld w, String name, Block block, net.minecraft.item.ItemStack... in) {
        screen("s_" + name, () -> {
            BlockPos at = new BlockPos(0, Y, 0);
            w.setBlockState(at, Blocks.AIR.getDefaultState());
            w.setBlockState(at, block.getDefaultState());
            viewer.changeGameMode(GameMode.CREATIVE);
            viewer.teleport(w, 0.5, Y, -2.0, 0.0F, 20.0F);
            if (w.getBlockEntity(at) instanceof net.minecraft.inventory.Inventory inv) {
                for (int i = 0; i < in.length; i++) {
                    inv.setStack(i, in[i]);
                }
            }
            if (w.getBlockEntity(at) instanceof net.minecraft.screen.NamedScreenHandlerFactory f) {
                viewer.openHandledScreen(f);
            }
        }, null);
    }

    private static boolean surveyed;

    private static void book(String name, String chapter, int spread) {
        screen("k_" + name, () -> {
            com.windykindy49.dreamrift.core.Dreamer d = com.windykindy49.dreamrift.core.DreamerState.of(viewer);
            // (-Ddreamrift.gallery.known=moth,sand: a reader who has met nothing else yet)
            String known = System.getProperty("dreamrift.gallery.known");
            for (String entry : known == null ? com.windykindy49.dreamrift.core.Sonnik.ENTRIES : List.of(known.split(","))) {
                d.known.add(entry.startsWith("page_") ? "story." + entry.substring(5) : "entry." + entry);
            }
            com.windykindy49.dreamrift.core.Sonnik.open(viewer);
        }, () -> {
            if (net.minecraft.client.MinecraftClient.getInstance().currentScreen instanceof com.windykindy49.dreamrift.client.book.BookScreen b) {
                if (!surveyed) {
                    surveyed = true;
                    Dreamrift.LOG.info("GALLERY book: " + b.survey());
                }
                if (chapter == null) {
                    b.showSection(null);
                } else if (chapter.startsWith("#")) {
                    b.showSection(chapter.substring(1));
                } else if (chapter.equals("*")) {
                    b.showSky(spread);
                } else {
                    b.show(chapter, spread);
                }
            }
        });
    }

    private static void client(String name, java.util.function.Supplier<net.minecraft.client.gui.screen.Screen> made) {
        screen(name, () -> { }, () -> net.minecraft.client.MinecraftClient.getInstance().setScreen(made.get()));
    }

    /** Every thing of the mod as it lies in a chest, and those that are worn or held on a figure of wood. */
    private static void things(ServerWorld w) {
        List<net.minecraft.item.Item> all = new ArrayList<>();
        for (net.minecraft.item.Item item : Registries.ITEM) {
            if (Registries.ITEM.getId(item).getNamespace().equals("dreamrift")) {
                all.add(item);
            }
        }
        for (int from = 0, n = 0; from < all.size(); from += 54, n++) {
            net.minecraft.inventory.SimpleInventory chest = new net.minecraft.inventory.SimpleInventory(54);
            for (int i = 0; i < 54 && from + i < all.size(); i++) {
                chest.setStack(i, new net.minecraft.item.ItemStack(all.get(from + i)));
            }
            int page = n;
            screen("i_" + n, () -> viewer.openHandledScreen(new net.minecraft.screen.SimpleNamedScreenHandlerFactory(
                (id, pockets, player) -> net.minecraft.screen.GenericContainerScreenHandler.createGeneric9x6(id, pockets, chest), net.minecraft.text.Text.literal("Dreamrift " + (page + 1)))), null);
        }
        for (net.minecraft.item.Item item : all) {
            // (what an earlier showing left on the stage goes with the first of these)
            net.minecraft.item.ItemStack stack = new net.minecraft.item.ItemStack(item);
            boolean worn = item instanceof net.minecraft.item.ArmorItem;
            boolean held = !worn && !(item instanceof net.minecraft.item.BlockItem) && item.getMaxCount() == 1;
            if (!worn && !held) {
                continue;
            }
            for (int round : worn ? new int[]{25, 205} : new int[]{-50}) {
                VIEWS.add(new View("w_" + Registries.ITEM.getId(item).getPath() + (worn ? round < 90 ? "_1" : "_2" : ""), () -> {
                    viewer.closeHandledScreen();
                    viewer.changeGameMode(GameMode.SPECTATOR);
                    w.setBlockState(new BlockPos(0, Y, 0), Blocks.AIR.getDefaultState());
                    for (Entity e : w.getEntitiesByClass(Entity.class, new Box(-40, Y - 30, -40, 40, Y + 60, 40), e -> !(e instanceof PlayerEntity))) {
                        e.discard();
                    }
                    net.minecraft.entity.decoration.ArmorStandEntity figure = new net.minecraft.entity.decoration.ArmorStandEntity(w, 0.5, Y, 0.5);
                    net.minecraft.nbt.NbtCompound nbt = new net.minecraft.nbt.NbtCompound();
                    nbt.putBoolean("ShowArms", true);
                    nbt.putBoolean("NoBasePlate", true);
                    figure.readCustomDataFromNbt(nbt);
                    figure.setYaw(180.0F);
                    figure.setBodyYaw(180.0F);
                    figure.setHeadYaw(180.0F);
                    if (held) {
                        figure.setRightArmRotation(new net.minecraft.util.math.EulerAngle(-35.0F, 0.0F, 0.0F));
                    }
                    figure.equipStack(worn ? ((net.minecraft.item.ArmorItem)item).getSlotType() : net.minecraft.entity.EquipmentSlot.MAINHAND, stack.copy());
                    w.spawnEntity(figure);
                    shown = figure;
                    camera(w, 0.5, Y + (held ? 0.9 : 1.05), 0.5, held ? 2.0 : 2.7, round, 8);
                }, 10));
            }
        }
    }

    /** The viewer seen from without, with the mask and the amulet in the slots of Trinkets. */
    private static void slots(ServerWorld w) {
        for (boolean front : new boolean[]{true, false}) {
            VIEWS.add(new View("t_slots_" + (front ? "front" : "back"), () -> {
                viewer.closeHandledScreen();
                viewer.changeGameMode(GameMode.CREATIVE);
                for (Entity e : w.getEntitiesByClass(Entity.class, new Box(-40, Y - 30, -40, 40, Y + 60, 40), e -> !(e instanceof PlayerEntity))) {
                    e.discard();
                }
                viewer.teleport(w, 0.5, Y, 0.5, 160.0F, 5.0F);
                try {
                    Object found = Class.forName("dev.emi.trinkets.api.TrinketsApi").getMethod("getTrinketComponent", net.minecraft.entity.LivingEntity.class).invoke(null, viewer);
                    Object worn = ((java.util.Optional<?>)found).get();
                    java.util.Map<?, ?> places = (java.util.Map<?, ?>)Class.forName("dev.emi.trinkets.api.TrinketComponent").getMethod("getInventory").invoke(worn);
                    ((net.minecraft.inventory.Inventory)((java.util.Map<?, ?>)places.get("head")).get("face")).setStack(0, new net.minecraft.item.ItemStack(com.windykindy49.dreamrift.registry.ModItems.SLEEPWALKER_MASK));
                    ((net.minecraft.inventory.Inventory)((java.util.Map<?, ?>)places.get("chest")).get("necklace")).setStack(0, new net.minecraft.item.ItemStack(com.windykindy49.dreamrift.registry.ModItems.DREAMER_AMULET));
                } catch (ReflectiveOperationException | RuntimeException wrong) {
                    Dreamrift.LOG.error("GALLERY could not put things into the slots", wrong);
                }
                clientDo = () -> net.minecraft.client.MinecraftClient.getInstance().options.setPerspective(front ? net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT
                    : net.minecraft.client.option.Perspective.THIRD_PERSON_BACK);
            }, 24));
        }
    }

    private static void screens(ServerWorld w) {
        net.minecraft.item.Item dream = com.windykindy49.dreamrift.registry.ModItems.DREAM;
        station(w, "wheel", ModBlocks.SPINNING_WHEEL, new net.minecraft.item.ItemStack(com.windykindy49.dreamrift.registry.ModItems.TANGLED_THREAD, 3), new net.minecraft.item.ItemStack(dream, 12));
        station(w, "still", ModBlocks.DREAM_STILL, new net.minecraft.item.ItemStack(dream, 12));
        station(w, "loom", ModBlocks.DREAM_LOOM, new net.minecraft.item.ItemStack(com.windykindy49.dreamrift.registry.ModItems.DREAM_THREAD, 8));
        station(w, "workbench", ModBlocks.DREAMER_WORKBENCH, new net.minecraft.item.ItemStack(dream, 5));
        station(w, "forge", ModBlocks.ONIRIC_FORGE);
        book("index", null, 0);
        for (String c : DevGallery.SECTIONS) {
            book("cat_" + c, "#" + c, 0);
        }
        book("sky", "*", 7);
        // -Ddreamrift.gallery.book=moth,streams:1,... : these chapters of the dream book, each at the given turn of its pages
        for (String c : System.getProperty("dreamrift.gallery.book", "").split(",")) {
            if (!c.isBlank()) {
                String[] at = c.split(":");
                book("page_" + at[0] + (at.length > 1 ? "_" + at[1] : ""), at[0], at.length > 1 ? Integer.parseInt(at[1]) : 0);
            }
        }
        client("l_letter", () -> new com.windykindy49.dreamrift.client.LetterScreen(net.minecraft.util.Hand.MAIN_HAND, "Кто бы это ни нашёл: я был здесь, я спал, и это было красиво."));
        client("l_waypost", () -> new com.windykindy49.dreamrift.client.WaypostScreen(new BlockPos(0, Y, 0), "Тихая заводь"));
        things(w);
        if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("trinkets")) {
            slots(w);
        }
        // where the short notes on things stand: the last leaves of the chapters that have them, and the longest chapters
        for (String c : System.getProperty("dreamrift.gallery.chapters", "moth,vials,thread,essence,mobile,bedside,nightmare,terror,loom,forge,plane,eater,companions").split(",")) {
            for (int k = 0; k < 3; k++) {
                book(c + "_" + k, c, k);
            }
        }
    }
}
