package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.item.MidnightItems;
import com.windykindy49.dreamrift.waking.client.HeldFrame;
import com.windykindy49.dreamrift.waking.client.Hands;
import com.windykindy49.dreamrift.waking.client.WakingClient;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.block.BedBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameRules;
import net.minecraft.world.Heightmap;
import net.minecraft.world.RaycastContext;

/** Pictures of this chapter out of the real game: a house, somebody who sleeps in it, and a camera that goes where there is something to see. Never shipped. */
public final class DevWakingShots {
    private record Step(String name, Consumer<MinecraftClient> act, BooleanSupplier until, int most, int pause, String shot) {
    }

    private static final ArrayDeque<Step> STEPS = new ArrayDeque<>();
    private static boolean begun, acted, ended, noisy;
    private static int ticks, since, frames, framesAt, number, inWorld;
    private static boolean reached;
    public static DevHome home;

    private DevWakingShots() {
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(DevWakingShots::tick);
        ClientTickEvents.END_CLIENT_TICK.register(DevWakingEars::tick);
        WorldRenderEvents.END.register(c -> {
            frames++;
            if (filming > 0) {
                filming--;
                MinecraftClient client = MinecraftClient.getInstance();
                net.minecraft.client.texture.NativeImage img = ScreenshotRecorder.takeScreenshot(client.getFramebuffer());
                java.io.File to = new java.io.File(client.runDirectory, "screenshots/" + String.format("%03d_%s.png", number++, film));
                String where = String.format(java.util.Locale.ROOT, "%.2f, %.2f, %.2f", client.player.getX(), client.player.getY(), client.player.getZ());
                say(to.getName() + " at " + where + " in " + client.world.getRegistryKey().getValue().getPath() + (client.currentScreen == null ? "" : ", behind " + client.currentScreen.getClass().getSimpleName()));
                net.minecraft.util.Util.getIoWorkerExecutor().execute(() -> {
                    try (img) {
                        to.getParentFile().mkdirs();
                        img.writeTo(to);
                    } catch (java.io.IOException e) {
                        Dreamrift.LOG.error("WAKINGSHOT " + to + " threw", e);
                    }
                });
            }
        });
    }

    private static int filming;
    private static String film;

    /** Every picture the game draws, one after another, so many of them: whether there is a seam in what goes on just now. */
    public static void film(String name, int many, Consumer<MinecraftClient> act) {
        step("film " + name, c -> {
            film = name;
            filming = many;
            act.accept(c);
        }, () -> filming <= 0, 4000, 0, null);
    }

    private static void say(String words) {
        Dreamrift.LOG.info("WAKINGSHOT " + words);
    }

    // ------------------------------------------------------------------------------------------------ the frame of it

    private static void tick(MinecraftClient client) {
        if (ended) {
            return;
        }
        if (client.world == null || client.player == null) {
            if (client.currentScreen instanceof net.minecraft.client.gui.screen.BackupPromptScreen ask) {
                for (net.minecraft.client.gui.Element e : ask.children()) {
                    if (e instanceof net.minecraft.client.gui.widget.ButtonWidget button && button.getMessage().getContent() instanceof net.minecraft.text.TranslatableTextContent words && words.getKey().equals("selectWorld.backupJoinSkipButton")) {
                        button.onPress();
                        break;
                    }
                }
            }
            return;
        }
        if (!begun) {
            if (++inWorld > 40) {
                begun = true;
                try {
                    script();
                } catch (RuntimeException e) {
                    Dreamrift.LOG.error("WAKINGSHOT the script does not hold", e);
                }
            }
            return;
        }
        if (STEPS.isEmpty()) {
            ended = true;
            say("GALLERY DONE, " + number + " pictures");
            client.scheduleStop();
            return;
        }
        if (!noisy) {
            // nothing is to lie over the picture: no word, no notice
            client.getToastManager().clear();
            client.inGameHud.getChatHud().clear(true);
        }
        Step s = STEPS.peek();
        if (!acted) {
            acted = true;
            reached = false;
            ticks = since = 0;
            framesAt = frames;
            try {
                s.act.accept(client);
            } catch (RuntimeException e) {
                Dreamrift.LOG.error("WAKINGSHOT " + s.name + " threw", e);
            }
            return;
        }
        ticks++;
        if (!reached) {
            boolean ok = false;
            try {
                ok = s.until == null || s.until.getAsBoolean();
            } catch (RuntimeException e) {
                Dreamrift.LOG.error("WAKINGSHOT " + s.name + " threw", e);
            }
            if (!ok && ticks < s.most) {
                return;
            }
            if (!ok) {
                say("TIMEOUT " + s.name);
            }
            reached = true;
            since = 0;
            framesAt = frames;
        }
        since++;
        if (since < s.pause || frames - framesAt < (s.shot == null ? 0 : 2)) {
            return;
        }
        if (s.shot != null && !skip) {
            shoot(client, s.shot);
        }
        skip = false;
        STEPS.poll();
        acted = false;
    }

    private static void shoot(MinecraftClient client, String name) {
        String file = String.format("%03d_%s.png", number++, name);
        ScreenshotRecorder.saveScreenshot(client.runDirectory, file, client.getFramebuffer(), text -> { });
        say(file + " at " + client.player.getBlockPos().toShortString() + " in " + client.world.getRegistryKey().getValue().getPath() + (WakingClient.kind != 0 ? ", false morning " + WakingClient.kind : ""));
    }

    public static void step(String name, Consumer<MinecraftClient> act, BooleanSupplier until, int most, int wait, String shot) {
        STEPS.add(new Step(name, act, until, most, wait, shot));
    }

    /** Something is done on the side of the server, and so many ticks go by. */
    public static void server(String name, int wait, Consumer<ServerPlayerEntity> act) {
        boolean[] done = new boolean[1];
        step(name, c -> c.getServer().execute(() -> {
            try {
                act.accept(player(c));
            } catch (RuntimeException e) {
                Dreamrift.LOG.error("WAKINGSHOT " + name + " threw", e);
            }
            done[0] = true;
        }), () -> done[0], 400, wait, null);
    }

    public static void shot(String name, int wait) {
        step(name, c -> { }, null, 0, wait, name);
    }

    public static ServerPlayerEntity player(MinecraftClient c) {
        return c.getServer().getPlayerManager().getPlayer(c.player.getUuid());
    }

    public static Dreamer d(ServerPlayerEntity p) {
        return DreamerState.of(p);
    }

    /** The camera goes there and looks at that. In the coordinates of the home; the dream may lie aside from it. */
    static void see(double x, double y, double z, double tx, double ty, double tz, int wait, String shot) {
        boolean[] done = new boolean[1];
        step("see " + shot, c -> c.getServer().execute(() -> {
            ServerPlayerEntity p = player(c);
            place(p, new Vec3d(home.o.getX() + x + shift(), home.o.getY() + y, home.o.getZ() + z), new Vec3d(home.o.getX() + tx + shift(), home.o.getY() + ty, home.o.getZ() + tz));
            done[0] = true;
        }), () -> done[0], 200, wait, shot);
    }

    static int shift() {
        Morning m = Morning.of(MinecraftClient.getInstance().player.getUuid());
        return m != null && m.state == Morning.RISEN ? m.shot.shift : 0;
    }

    public static void place(ServerPlayerEntity p, Vec3d eye, Vec3d at) {
        Vec3d to = at.subtract(eye);
        float yaw = (float)(MathHelper.atan2(to.z, to.x) * 180.0 / Math.PI) - 90.0F, pitch = (float)(-MathHelper.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z)) * 180.0 / Math.PI);
        p.getAbilities().allowFlying = true;
        p.getAbilities().flying = true;
        p.sendAbilitiesUpdate();
        p.teleport(p.getServerWorld(), eye.x, eye.y - 1.62, eye.z, yaw, pitch);
        p.setVelocity(Vec3d.ZERO);
    }

    public static void time(long at) {
        server("time", 2, p -> p.getServer().getOverworld().setTimeOfDay(at));
    }

    /** Lies down to sleep and dreams; the next waking is a false one if the coin is under the pillow. */
    static void sleep() {
        server("night", 4, p -> p.getServer().getOverworld().setTimeOfDay(p.getServer().getOverworld().getTimeOfDay() / 24000L * 24000L + 14000L));
        server("to bed", 1, p -> {
            p.getAbilities().flying = false;
            p.getAbilities().allowFlying = false;
            p.sendAbilitiesUpdate();
            p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            p.teleport(p.getServer().getOverworld(), home.foot.getX() + 1.5, home.foot.getY(), home.foot.getZ() + 0.5, 90.0F, 0.0F);
            p.trySleep(home.head);
        });
        step("asleep", c -> { }, () -> SleepManager.isDreaming(player(MinecraftClient.getInstance())), 600, 5, null);
    }

    static void ready() {
        step("the home is looked over", c -> { }, () -> {
            Morning m = Morning.of(MinecraftClient.getInstance().player.getUuid());
            return m != null && m.state == Morning.READY;
        }, 900, 30, null);
    }

    static void wake() {
        server("wake", 1, p -> SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null));
    }

    public static void settled(int wait) {
        step("the world has come", c -> { }, () -> {
            MinecraftClient c = MinecraftClient.getInstance();
            return c.currentScreen == null && c.world != null && c.worldRenderer.isTerrainRenderComplete() && !HeldFrame.holding();
        }, 900, wait, null);
    }

    static void under(boolean yes) {
        server("coin", 2, p -> {
            if (d(p).count(MidnightItems.WINS) < 1) {
                d(p).bump(MidnightItems.WINS, 1);
            }
            WakingData.coin(d(p), yes ? WakingData.UNDER : WakingData.TAKEN, yes ? home.head : null, yes ? "minecraft:overworld" : null);
        });
    }

    // ------------------------------------------------------------------------------------------------ the script

    private static void script() {
        String groups = System.getProperty("dreamrift.waking.shots");
        server("the house", 30, p -> {
            MinecraftServer server = p.getServer();
            ServerWorld w = server.getOverworld();
            w.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
            w.getGameRules().get(GameRules.DO_WEATHER_CYCLE).set(false, server);
            w.getGameRules().get(GameRules.RANDOM_TICK_SPEED).set(0, server);
            w.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(true, server);
            w.setTimeOfDay(1200L);
            BlockPos at = level(w);
            say("the house stands at " + at.toShortString());
            home = DevHome.build(w, at);
            p.teleport(w, at.getX() + 9.5, at.getY(), at.getZ() + 12.5, 180.0F, 0.0F);
        });
        settled(20);
        for (String g : groups.split(",")) {
            switch (g.split(":")[0]) {
                case "path" -> path();
                case "odd" -> odd(List.of(g.substring(4).split("\\+")));
                case "hands" -> hands();
                case "signs" -> signs(g.contains(":") ? List.of(g.substring(g.indexOf(':') + 1).split("\\+")) : List.of("chase", "darkness", "doors", "falling", "silence", "lateness", "double", "mire", "familiar"));
                case "yesterday" -> yesterday();
                case "dayoff" -> dayOff();
                case "inside" -> inside();
                case "nobody" -> nobody(g.endsWith("first"));
                case "eyes" -> eyes(g.endsWith("mouse"));
                case "table" -> table(!g.endsWith("right"), !g.endsWith("duel"));
                case "guard" -> guard();
                case "errands" -> errands();
                case "pillow" -> pillow();
                case "note" -> sheet();
                case "guest" -> guest();
                case "body" -> body();
                case "joins" -> joins();
                case "mask" -> mask();
                case "trail" -> trail();
                case "eater" -> eater();
                case "book" -> book(g.contains(":") ? List.of(g.substring(g.indexOf(':') + 1).split("\\+")) : com.windykindy49.dreamrift.core.Sonnik.ENTRIES.stream().filter(e -> e.startsWith("waking_")).toList());
                case "deeds" -> deeds();
                case "words" -> words();
                case "quiet" -> com.windykindy49.dreamrift.quiet.DevQuietShots.all(g.contains(":") ? List.of(g.substring(g.indexOf(':') + 1).split("\\+")) : List.of("way", "sky", "sleep", "foes", "end"));
                case "own" -> DevOwnShots.own(List.of(g.substring(4).split("\\+")));
                case "wing" -> DevOwnShots.wing(List.of(g.substring(5).split("\\+")));
                case "ears" -> DevWakingEars.all(g.contains(":") ? List.of(g.substring(g.indexOf(':') + 1).split("\\+")) : List.of("steps_extra", "steps_early", "steps_other", "door_late", "voice_other", "rooster_low", "halls"));
                default -> say("no such pictures: " + g);
            }
        }
    }

    /** A place near the middle of the world where the ground is as level as it gets. */
    private static BlockPos level(ServerWorld w) {
        BlockPos best = null;
        double least = Double.MAX_VALUE;
        BlockPos spawn = w.getSpawnPos();
        for (int z = -96; z <= 96; z += 8) {
            for (int x = -96; x <= 96; x += 8) {
                int low = 999, high = -999, wet = 0;
                double sum = 0.0;
                int n = 0;
                for (int dz = -14; dz <= 26; dz += 5) {
                    for (int dx = -14; dx <= 30; dx += 5) {
                        BlockPos q = new BlockPos(spawn.getX() + x + dx, 0, spawn.getZ() + z + dz);
                        int y = w.getChunk(q).sampleHeightmap(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, q.getX() & 15, q.getZ() & 15) + 1;
                        wet += w.getFluidState(new BlockPos(q.getX(), y - 1, q.getZ())).isIn(FluidTags.WATER) ? 1 : 0;
                        low = Math.min(low, y);
                        high = Math.max(high, y);
                        sum += y;
                        n++;
                    }
                }
                double score = high - low + wet * 1.5;
                if (score < least) {
                    least = score;
                    best = new BlockPos(spawn.getX() + x, (int)Math.round(sum / n), spawn.getZ() + z);
                }
            }
        }
        return best;
    }

    /** The neighbours like to stand on one's bed: they wait in the yard, or go about again. */
    private static void hold(boolean still) {
        server("the neighbours " + (still ? "wait" : "go about"), 3, p -> p.getServerWorld().getEntitiesByClass(net.minecraft.entity.passive.VillagerEntity.class, new net.minecraft.util.math.Box(home.head).expand(40.0), e -> true).forEach(v -> {
            v.wakeUp();
            v.setAiDisabled(still);
            if (still) {
                v.refreshPositionAndAngles(home.outside.getX() + 0.5 + v.getRandom().nextInt(5), home.outside.getY(), home.outside.getZ() + 4.5 + v.getRandom().nextInt(3), 180.0F, 0.0F);
            }
        }));
    }

    /** The way through the chapter as one goes it: the coin, the pillow, the false morning, what is seen through and how it ends. */
    private static void path() {
        see(17.0, 6.5, 19.0, 6.0, 1.5, 6.0, 20, "house_awake");
        see(4.6, 2.2, 6.6, 2.4, 0.4, 2.0, 10, "bedroom_awake");
        server("the Terror is beaten", 2, p -> {
            d(p).bump(MidnightItems.WINS, 1);
            p.getInventory().clear();
            p.getInventory().setStack(0, new ItemStack(Items.IRON_SWORD));
            p.getInventory().selectedSlot = 1;
        });
        sleep();
        wake();
        settled(20);
        hold(true);
        see(3.6, 1.75, 3.6, 2.45, 0.6, 2.4, 14, "coin_on_pillow");
        see(2.9, 1.15, 3.1, 2.5, 0.75, 2.35, 14, "coin_near");
        server("takes it", 4, p -> {
            WakingCoinEntity coin = p.getServerWorld().getEntitiesByType(WakingThings.COIN_ENTITY, e -> true).get(0);
            coin.interact(p, Hand.MAIN_HAND);
        });
        shot("coin_in_hand", 12);
        server("tosses it", 9, p -> p.getMainHandStack().use(p.getWorld(), p, Hand.MAIN_HAND));
        shot("coin_flies", 0);
        shot("coin_lies", 40);
        step("it is back in the hand", c -> { }, () -> player(MinecraftClient.getInstance()).getInventory().count(WakingThings.COIN) > 0, 200, 2, null);
        server("under the pillow", 6, p -> {
            WakingData.coin(d(p), WakingData.UNDER, home.head, "minecraft:overworld");
            p.getInventory().clear();
        });
        see(3.4, 1.6, 3.4, 2.5, 0.6, 2.4, 25, "coin_under_pillow");
        hold(false);
        step("so much is wrong", c -> Morning.forcedOdd = List.of("torch_over", "chest_mirror", "shadow_sun"), null, 0, 1, null);
        sleep();
        ready();
        shot("last_seen_of_the_dream", 1);
        wake();
        for (int i = 0; i < 6; i++) {
            shot("waking_" + i, 3);
        }
        settled(12);
        shot("false_morning_first_sight", 2);
        see(4.6, 2.2, 6.6, 2.4, 0.4, 2.0, 14, "bedroom_dreamt");
        see(17.0, 6.5, 19.0, 6.0, 1.5, 6.0, 30, "house_dreamt");
        for (float t : new float[]{8.0F, 20.0F, 32.0F, 44.0F, 58.0F}) {
            step("seams", c -> HeldFrame.stage(t, 5L), null, 0, 0, "seams_" + (int)t);
        }
        step("whole again", c -> HeldFrame.stage(200.0F, 5L), null, 0, 5, null);
        server("lucid", 1, p -> {
            for (int i = 0; i < 3; i++) {
                net.minecraft.entity.mob.ZombieEntity z = net.minecraft.entity.EntityType.ZOMBIE.create(p.getServerWorld());
                z.refreshPositionAndAngles(home.o.getX() + shift() + 7.5 + i * 2.2, home.o.getY(), home.o.getZ() + 13.5, 0.0F, 0.0F);
                p.getServerWorld().spawnEntity(z);
            }
            WakingData.add(d(p), "checks", "read");
            WakingData.add(d(p), "checks", "jump");
        });
        see(9.5, 1.7, 18.0, 9.5, 1.0, 13.0, 16, "before_lucid");
        server("asks for the moment", 1, p -> Lucid.ask(p));
        shot("lucid_begins", 6);
        shot("lucid", 25);
        shot("lucid_over", 80);
        server("sees through it", 1, p -> Morning.in(p).seenThrough(p));
        for (int i = 0; i < 8; i++) {
            shot("through_" + i, 8);
        }
        settled(20);
        shot("awake", 5);
        step("odd again", c -> Morning.forcedOdd = List.of(), null, 0, 1, null);
    }

    static void stage(int seen) {
        under(true);
        server("so far", 1, p -> WakingData.stage(d(p), seen));
        sleep();
        ready();
        wake();
        settled(24);
    }

    private static Morning m(ServerPlayerEntity p) {
        return Morning.of(p.getUuid());
    }

    /** The camera stands so far from somebody, to that side of them, and looks at them. */
    private static void by(String shot, java.util.function.Function<ServerPlayerEntity, Entity> whom, double far, double up, float side, int wait) {
        boolean[] done = new boolean[1];
        if (wait > 5) {
            step("till " + shot, c -> { }, null, 0, wait - 5, null);
        }
        // (he walks on meanwhile: the place to look from is chosen when it is time)
        step("by " + shot, c -> c.getServer().execute(() -> {
            ServerPlayerEntity p = player(c);
            Entity e = whom.apply(p);
            if (e == null) {
                say("NOBODY THERE " + shot);
            } else {
                Vec3d at = e.getPos().add(0.0, e.getHeight() * 0.72, 0.0);
                place(p, view(p, e, at, far, up, side), at);
            }
            done[0] = true;
        }), () -> done[0], 200, 5, shot);
    }

    /** A place to look at him from: the one asked for, or the nearest to it from which no wall and nobody else is in the way. */
    private static Vec3d view(ServerPlayerEntity p, Entity e, Vec3d at, double far, double up, float side) {
        for (double near : new double[]{1.0, 0.8, 0.6, 0.45}) {
            for (int k = 0; k < 15; k++) {
                Vec3d way = Vec3d.fromPolar(0.0F, e.getYaw() + side + (k % 2 == 0 ? 1 : -1) * (k + 1) / 2 * 24.0F);
                Vec3d eye = e.getPos().add(way.x * far * near, up, way.z * far * near);
                net.minecraft.util.math.Box about = net.minecraft.util.math.Box.of(eye, 0.6, 0.6, 0.6);
                if (e.getWorld().isSpaceEmpty(about) && e.getWorld().raycast(new net.minecraft.world.RaycastContext(eye, at, net.minecraft.world.RaycastContext.ShapeType.VISUAL, net.minecraft.world.RaycastContext.FluidHandling.NONE, p)).getType() == net.minecraft.util.hit.HitResult.Type.MISS
                    && e.getWorld().getOtherEntities(p, new net.minecraft.util.math.Box(eye, at).expand(1.0), o -> o != e && o instanceof net.minecraft.entity.LivingEntity && o.getBoundingBox().expand(0.3).raycast(eye, at).isPresent()).isEmpty()) {
                    return eye;
                }
            }
        }
        Vec3d way = Vec3d.fromPolar(0.0F, e.getYaw() + side);
        return e.getPos().add(way.x * far, up, way.z * far);
    }

    /** The third morning: one's own figure of yesterday goes about the house. */
    private static void yesterday() {
        server("dressed", 2, p -> {
            p.getInventory().clear();
            p.getInventory().setStack(0, new ItemStack(Items.IRON_SWORD));
            p.getInventory().selectedSlot = 0;
            p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            p.equipStack(net.minecraft.entity.EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
        });
        stage(2);
        shot("yesterday_first_sight", 2);
        server("nobody is seen", 1, p -> p.changeGameMode(net.minecraft.world.GameMode.SPECTATOR));
        java.util.function.Function<ServerPlayerEntity, Entity> he = p -> ((Yesterday)m(p).scene).he();
        by("yesterday_he_from_behind", he, 2.6, 2.0, 165.0F, 14);
        by("yesterday_he_before", he, 2.4, 1.7, 25.0F, 40);
        see(11.0, 2.7, 1.6, 8.5, 0.8, 6.0, 30, "yesterday_the_other_room");
        by("yesterday_he_goes", he, 3.0, 2.2, 140.0F, 20);
        server("to the door", 1, p -> ((Yesterday)m(p).scene).skip(((Yesterday)m(p).scene).through() - 16));
        see(9.5, 1.62, 4.0, 9.5, 1.2, 10.0, 12, "yesterday_out_of_the_door");
        see(9.5, 1.62, 6.0, 9.5, 1.2, 14.0, 24, "yesterday_the_way_is_open");
        for (float t : new float[]{1.2F, 2.4F, 3.2F, 9.5F, 12.0F}) {
            step("blink", c -> com.windykindy49.dreamrift.waking.client.Blink.stage(t), null, 0, 0, "blink_" + t);
        }
        step("eyes open", c -> com.windykindy49.dreamrift.waking.client.Blink.stage(-1.0F), null, 0, 3, null);
        leave();
    }

    private static void leave() {
        server("wakes", 5, p -> {
            p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
            if (m(p) != null) {
                m(p).leave(p);
            }
        });
        settled(10);
    }

    /** The second: they all go round, and one of them is oneself. */
    private static void dayOff() {
        stage(1);
        server("nobody is in the way", 1, p -> p.changeGameMode(net.minecraft.world.GameMode.SPECTATOR));
        see(23.0, 7.0, 20.0, 9.0, 0.0, 8.0, 60, "dayoff_the_yard");
        see(23.0, 7.0, 20.0, 9.0, 0.0, 8.0, 100, "dayoff_the_yard_later");
        java.util.function.Function<ServerPlayerEntity, Entity> odd = p -> p.getServerWorld().getEntity(((DayOff)m(p).scene).odd.here);
        server("he slips", 1, p -> ((DayOff)m(p).scene).slipNow());
        by("dayoff_he_looks", odd, 3.0, 1.7, 40.0F, 34);
        server("found", 1, p -> ((DayOff)m(p).scene).findNow(m(p), p));
        by("dayoff_he_leaves", odd, 4.0, 2.4, 150.0F, 50);
        step("behind the house", c -> { }, () -> {
            boolean[] there = new boolean[1];
            MinecraftClient c = MinecraftClient.getInstance();
            ServerPlayerEntity p = player(c);
            if (m(p) != null && m(p).scene instanceof DayOff o) {
                there[0] = o.he() != null && o.arrivedFor() > 20;
                Entity e = o.he() != null ? o.he() : p.getServerWorld().getEntity(o.odd.here);
                if (e != null && c.world.getTime() % 10 == 0) {
                    c.getServer().execute(() -> place(p, e.getPos().add(-2.5, 4.2, -2.5), e.getPos().add(-9.0, 6.0, -9.0)));
                }
            }
            return there[0];
        }, 900, 4, null);
        by("dayoff_with_his_face_to_the_wall", p -> ((DayOff)m(p).scene).he(), 3.0, 1.7, 170.0F, 6);
        by("dayoff_he_turns", p -> ((DayOff)m(p).scene).he(), 2.8, 1.65, 150.0F, 40);
        shot("dayoff_it_is_oneself", 34);
        settled(30);
        shot("dayoff_awake", 4);
        server("back", 2, p -> p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL));
    }

    /** The fourth: rooms under the sky, and the halls out of doors. */
    private static void inside() {
        stage(3);
        shot("inside_first_sight", 10);
        see(4.6, 2.2, 7.6, 2.4, 1.2, 1.0, 20, "inside_bedroom");
        see(4.4, 1.0, 7.6, 2.2, 5.0, 1.0, 10, "inside_sky_over_the_bed");
        see(8.0, 2.2, 1.5, 9.6, 1.4, 9.0, 14, "inside_the_other_room");
        see(9.5, 1.62, 8.4, 9.5, 1.5, 14.0, 6, null);
        server("the door", 4, p -> Doings.leaf(p.getServerWorld(), m(p).shot.dreamt(home.door), true));
        shot("inside_out_of_the_door", 14);
        see(9.5, 1.62, 12.5, 9.5, 1.5, 26.0, 60, "inside_the_first_hall");
        see(9.5, 1.62, 12.5, 22.0, 1.5, 12.0, 30, "inside_to_the_side");
        see(6.0, 5.0, 26.0, 20.0, 1.0, 40.0, 40, "inside_from_above");
        for (int far = 7; far >= 1; far--) {
            int f = far;
            hall("inside_painting_" + f, o -> o.canvasAt(f), 3.1);
        }
        for (int kind = 0; kind < 7; kind++) {
            int k = kind;
            hall("inside_hall_" + new String[]{"shelves", "gallery", "beds", "tables", "stores", "rain", "doors"}[k], o -> o.hallOf(k), 0.0);
        }
        hall("inside_the_house", o -> new Vec3d[]{Vec3d.ofBottomCenter(o.before()).add(Vec3d.of(o.faces().getVector()).multiply(15.0)).add(4.0, 2.4, 0.0), Vec3d.ofBottomCenter(o.before()).add(0.0, 2.5, 0.0)}, 0.0);
        hall("inside_before_its_door", o -> new Vec3d[]{Vec3d.ofBottomCenter(o.before()).add(Vec3d.of(o.faces().getVector()).multiply(3.5)).add(0.0, 1.62, 0.0), Vec3d.ofBottomCenter(o.before()).add(0.0, 1.4, 0.0)}, 0.0);
        leave();
    }

    /** The cat of the house is one's own from now on; or nobody's. */
    static void owned(boolean own, net.minecraft.entity.EntityType<?> what) {
        server("whose the cat is", 2, p -> {
            for (Entity e : home.folk) {
                if (e instanceof net.minecraft.entity.passive.CatEntity cat) {
                    cat.setTamed(own && what == net.minecraft.entity.EntityType.CAT);
                    cat.setOwnerUuid(own && what == net.minecraft.entity.EntityType.CAT ? p.getUuid() : null);
                }
            }
        });
    }

    /** The one who plays goes where a beast would be, and looks at that: on their own feet, for a beast does not fly. */
    private static void crawl(String shot, java.util.function.Function<ServerPlayerEntity, Vec3d[]> where, int wait) {
        boolean[] done = new boolean[1];
        step("crawl " + shot, c -> c.getServer().execute(() -> {
            ServerPlayerEntity p = player(c);
            Vec3d[] v = where.apply(p);
            if (v != null) {
                Vec3d eye = v[0].add(0.0, p.getStandingEyeHeight(), 0.0), to = v[1].subtract(eye);
                float yaw = (float)(MathHelper.atan2(to.z, to.x) * 180.0 / Math.PI) - 90.0F, pitch = (float)(-MathHelper.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z)) * 180.0 / Math.PI);
                p.teleport(p.getServerWorld(), v[0].x, v[0].y, v[0].z, yaw, pitch);
            }
            done[0] = true;
        }), () -> done[0], 200, wait, shot);
    }

    private static Vec3d at(double x, double y, double z) {
        return new Vec3d(home.o.getX() + shift() + x, home.o.getY() + y, home.o.getZ() + z);
    }

    static OtherEyes eyes(ServerPlayerEntity p) {
        return (OtherEyes)m(p).scene;
    }

    /** The sixth morning: one's own cat, and he with the key at his belt. */
    private static void eyes(boolean mouse) {
        String who = mouse ? "mouse_" : "cat_";
        owned(!mouse, net.minecraft.entity.EntityType.CAT);
        server("something to wear", 1, p -> {
            p.getInventory().clear();
            p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            p.equipStack(net.minecraft.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
        });
        stage(5);
        shot(who + "first_sight", 6);
        crawl(who + "room", p -> new Vec3d[]{at(4.5, 0.0, 7.4), at(2.6, 0.8, 1.0)}, 10);
        crawl(who + "looks_down", p -> new Vec3d[]{at(4.5, 0.0, 4.6), at(4.5, 0.0, 4.1)}, 10);
        chest();
        crawl(who + "he_works", p -> {
            Vec3d h = eyes(p).he().getPos(), b = spot(p, 1.6, 2.9, false);
            return new Vec3d[]{b == null ? h : b, h.add(0.0, 0.95, 0.0)};
        }, 5);
        chest();
        crawl(who + "the_key", p -> {
            Vec3d h = eyes(p).he().getPos(), b = Vec3d.fromPolar(0.0F, eyes(p).he().bodyYaw + 150.0F).multiply(1.05);
            return new Vec3d[]{new Vec3d(h.x + b.x, home.o.getY(), h.z + b.z), eyes(p).keyAt()};
        }, 5);
        step("a paw", c -> com.windykindy49.dreamrift.waking.client.BeastView.does(true), null, 0, 0, null);
        step("strikes", c -> c.player.swingHand(Hand.MAIN_HAND), null, 0, 3, who + "paw");
        server("has it", 3, p -> {
            if (eyes(p).key()) {
                Vec3d h = eyes(p).he().getPos(), b = Vec3d.fromPolar(0.0F, eyes(p).he().bodyYaw + 170.0F).multiply(1.0);
                p.setPosition(h.x + b.x, home.o.getY(), h.z + b.z);
                Vec3d eye = p.getEyePos(), to = eyes(p).keyAt().subtract(eye);
                p.setYaw((float)(MathHelper.atan2(to.z, to.x) * 180.0 / Math.PI) - 90.0F);
                p.setPitch((float)(-MathHelper.atan2(to.y, to.horizontalLength()) * 180.0 / Math.PI));
                eyes(p).paws(m(p), p);
            }
        });
        crawl(who + "with_the_key", p -> new Vec3d[]{at(10.4, 0.0, 3.0), at(9.5, 0.9, 9.0)}, 12);
        step("from behind", c -> c.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_BACK), null, 0, 6, who + "from_behind");
        step("from before", c -> c.options.setPerspective(net.minecraft.client.option.Perspective.THIRD_PERSON_FRONT), null, 0, 6, who + "from_before");
        step("one's own eyes", c -> c.options.setPerspective(net.minecraft.client.option.Perspective.FIRST_PERSON), null, 0, 2, null);
        step("he feels for it", c -> { }, () -> eyes(player(MinecraftClient.getInstance())).does() == OtherEyes.Does.FEELS || eyes(player(MinecraftClient.getInstance())).does() == OtherEyes.Does.HUNTS, 200, 14, null);
        crawl(who + "he_feels", p -> {
            Vec3d b = spot(p, 2.4, 4.5, true);
            return b == null ? null : new Vec3d[]{b, eyes(p).he().getPos().add(0.0, 1.1, 0.0)};
        }, 3);
        step("he comes", c -> { }, () -> eyes(player(MinecraftClient.getInstance())).does() == OtherEyes.Does.HUNTS, 200, 1, null);
        crawl(who + "he_comes", p -> {
            Vec3d b = spot(p, 3.0, 5.5, true);
            return b == null ? null : new Vec3d[]{b, eyes(p).he().getPos().add(0.0, 1.2, 0.0)};
        }, 5);
        step("caught", c -> { }, () -> eyes(player(MinecraftClient.getInstance())).taken() > 0, 300, 26, who + "on_the_bed");
        step("he goes on with it", c -> { }, () -> eyes(player(MinecraftClient.getInstance())).does() == OtherEyes.Does.WORKS, 400, 6, null);
        crawl(null, p -> {
            Vec3d b = spot(p, 2.2, 4.0, false);
            return b == null ? null : new Vec3d[]{b, eyes(p).he().getPos().add(0.0, 1.0, 0.0)};
        }, 3);
        server("calls him", 1, p -> eyes(p).says(m(p), p));
        step("he bends down", c -> { }, () -> eyes(player(MinecraftClient.getInstance())).does() == OtherEyes.Does.STROKES, 200, 22, null);
        crawl(who + "strokes", p -> new Vec3d[]{p.getPos(), eyes(p).he().getPos().add(0.0, 1.2, 0.0)}, 6);
        leave();
        owned(false, null);
    }

    /** A spot of the floor so far from him, where he can come to, and from which he is seen: from before, or from behind. */
    private static Vec3d spot(ServerPlayerEntity p, double from, double to, boolean before) {
        OtherEyes e = eyes(p);
        Vec3d h = e.he().getPos(), way = Vec3d.fromPolar(0.0F, e.he().bodyYaw), best = null;
        double most = -9.0;
        for (BlockPos q : BlockPos.iterate(e.here().add(-6, -1, -6), e.here().add(6, 1, 6))) {
            BlockPos at = q.toImmutable();
            if (!e.home().stands(at) || e.home().housed() && !e.home().room(at) || Way.find(e.home(), e.here(), at, true, 4000).isEmpty()) {
                continue;
            }
            Vec3d on = Way.stand(e.home(), at).add(m(p).shot.shift, 0.0, 0.0), out = on.subtract(h);
            double far = out.horizontalLength(), good = far < 0.01 ? -9.0 : out.normalize().dotProduct(way) * (before ? 1.0 : -1.0);
            if (far >= from && far <= to && good > most && Yesterday.clear(p.getServerWorld(), on.add(0.0, 0.44, 0.0), e.he().getEyePos(), p)) {
                most = good;
                best = on;
            }
        }
        return best;
    }

    /** He has his head in a chest, and only just. */
    private static void chest() {
        step("he is at a chest", c -> { }, () -> {
            OtherEyes e = eyes(player(MinecraftClient.getInstance()));
            return e.does() == OtherEyes.Does.WORKS && e.at() == 'c' && e.since() > 12 && e.since() < 50;
        }, 1500, 0, null);
    }

    static Table table(ServerPlayerEntity p) {
        return (Table)m(p).scene;
    }

    /** The seventh morning: the table, what he asks, what becomes of him, the fight, and how it ends. */
    private static void table(boolean duel, boolean right) {
        server("what one has", 1, p -> {
            p.getInventory().clear();
            p.getInventory().setStack(0, new ItemStack(Items.DIAMOND_SWORD));
            p.equipStack(net.minecraft.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            p.equipStack(net.minecraft.entity.EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
            p.equipStack(net.minecraft.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
            p.equipStack(net.minecraft.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        });
        for (int round = 0; round < 2; round++) {
            boolean all = round == 1;
            if (!(all ? right : duel)) {
                continue;
            }
            server("it is not agreed yet", 1, p -> WakingData.of(p).remove("passed"));
            stage(6);
            if (!all) {
                boolean[] done = new boolean[1];
                step("the table", c -> c.getServer().execute(() -> {
                    ServerPlayerEntity p = player(c);
                    Table t = table(p);
                    Vec3d mid = Vec3d.ofBottomCenter(t.table()), side = Vec3d.of(t.own().subtract(t.table())), across = new Vec3d(-side.z, 0.0, side.x);
                    place(p, mid.add(shift(), 1.75, 0.0).add(side.multiply(1.7)).add(across.multiply(1.9)), mid.add(shift(), 0.85, 0.0));
                    done[0] = true;
                }), () -> done[0], 200, 50, "table_from_the_side");
            }
            server("sits down", 14, p -> table(p).sit(m(p), p));
            step("he says it", c -> hurry(c), null, 0, 4, all ? null : "table_he_speaks");
            for (int i = 0; i < 3; i++) {
                server("answers", 4, p -> table(p).answered(m(p), p, 0));
            }
            step("he asks", c -> hurry(c), null, 0, 5, all ? null : "table_first_question");
            for (int i = 0; i < Table.NINE; i++) {
                int k = i;
                server("answers", 2, p -> table(p).answered(m(p), p, !all && k % 3 == 2 ? (table(p).truth() + 1) % 4 : table(p).truth()));
                step("he says to that", c -> hurry(c), null, 0, 8, (all ? "table_right_" : "table_answer_") + (k + 1));
                step("the next", c -> { }, () -> table(player(MinecraftClient.getInstance())).phase() != Table.Phase.HEARS, 200, 6, null);
                if (!all && (k == 1 || k == 4)) {
                    step("he asks", c -> hurry(c), null, 0, 4, "table_question_" + (k + 2));
                }
            }
            if (!all) {
                step("the room gives", c -> { }, () -> table(player(MinecraftClient.getInstance())).told(m(player(MinecraftClient.getInstance()))).getBoolean("white"), 200, 10, "table_the_room_gives");
                shot("duel_0", 60);
                shot("duel_1", 16);
                server("struck", 12, p -> table(p).he().damage(p.getDamageSources().playerAttack(p), table(p).he().getMaxHealth() * 0.5F));
                server("struck", 16, p -> table(p).he().damage(p.getDamageSources().playerAttack(p), table(p).he().getMaxHealth() * 0.15F));
                shot("duel_two_of_him", 6);
                server("healed", 1, p -> p.setHealth(p.getMaxHealth()));
                step("struck down", c -> c.getServer().execute(() -> {
                    ServerPlayerEntity p = player(c);
                    table(p).he().hurtTime = 0;
                    table(p).he().timeUntilRegen = 0;
                    table(p).he().damage(p.getDamageSources().playerAttack(p), 600.0F);
                }), () -> table(player(MinecraftClient.getInstance())).phase() != Table.Phase.FIGHTS, 200, 30, "duel_yields");
            }
            step("his hand", c -> { }, () -> table(player(MinecraftClient.getInstance())).phase() == Table.Phase.HAND, 300, 16, all ? "table_the_hand" : "duel_the_hand");
            server("takes it", 4, p -> table(p).touched(m(p), p, table(p).he()));
            step("he asks one thing more", c -> hurry(c), null, 0, 5, all ? "table_last" : "duel_last");
            server("answers", 6, p -> table(p).answered(m(p), p, 0));
            shot(all ? "table_whole_again" : "duel_whole_again", 14);
            settled(60);
        }
    }

    private static void hurry(MinecraftClient c) {
        if (c.currentScreen instanceof com.windykindy49.dreamrift.waking.client.TalkScreen talk) {
            talk.hurry();
        }
    }

    // ------------------------------------------------------------------------------------------------ afterwards

    private static ServerPlayerEntity owl;

    private static WakingDoubleEntity hers() {
        // (not the one who only just nods and goes)
        WakingDoubleEntity he = owl == null ? null : Guard.by(owl.getUuid());
        return he != null && he.mind instanceof Guard g && g.state().contains("parting -1") ? he : null;
    }

    /** Whether he is there and about something of this kind. */
    private static boolean busy(java.util.function.Predicate<Errand> with) {
        WakingDoubleEntity he = hers();
        return he != null && ((Guard)he.mind).errand != null && with.test(((Guard)he.mind).errand);
    }

    /** Somebody else sleeps in that bed, who has come to terms with their double; the camera is awake. */
    private static void owl(ItemStack asks) {
        server("somebody else sleeps there", 2, p -> {
            ServerWorld w = p.getServer().getOverworld();
            p.changeGameMode(net.minecraft.world.GameMode.SPECTATOR);
            if (owl == null) {
                owl = com.windykindy49.dreamrift.DevWakingDoor.fake(p.getServer(), "Nightowl");
            }
            if (SleepManager.isAsleep(owl)) {
                SleepManager.wake(owl, SleepManager.Wake.SELF, 0.0F, null);
            }
            Dreamer d = DreamerState.of(owl);
            d.awakened = true;
            if (d.count(MidnightItems.WINS) < 1) {
                d.bump(MidnightItems.WINS, 1);
            }
            WakingData.of(d).putBoolean("passed", true);
            WakingData.of(d).remove("guardBack");
            WakingData.of(d).remove("note");
            WakingData.of(d).remove("errand");
            WakingData.stage(d, Waking.MORNINGS);
            WakingData.coin(d, WakingData.TAKEN, null, null);
            owl.clearStatusEffects();
            owl.getInventory().clear();
            owl.getInventory().setStack(3, new ItemStack(Items.IRON_SWORD));
            owl.equipStack(net.minecraft.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            owl.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            owl.equipStack(net.minecraft.entity.EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
            owl.equipStack(net.minecraft.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
            if (!asks.isEmpty()) {
                net.minecraft.nbt.NbtCompound n = new net.minecraft.nbt.NbtCompound();
                n.putLong("bed", home.head.asLong());
                n.putString("world", "minecraft:overworld");
                n.put("thing", asks.writeNbt(new net.minecraft.nbt.NbtCompound()));
                WakingData.of(d).put("errand", n);
            }
            w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + 14000L);
        });
        server("to bed", 1, p -> {
            owl.teleport(p.getServer().getOverworld(), home.foot.getX() + 1.5, home.foot.getY(), home.foot.getZ() + 0.5, 90.0F, 0.0F);
            owl.trySleep(home.head);
        });
        step("he has come", c -> { }, () -> hers() != null, 900, 20, null);
    }

    private static Entity him(ServerPlayerEntity p) {
        return hers();
    }

    /** He stands by somebody who sleeps, and fights for them; and then as one sees him oneself, waking. */
    private static void guard() {
        hold(true);
        owl(ItemStack.EMPTY);
        step("whose bodies there are", c -> {
            for (Entity e : c.world.getEntities()) {
                if (e instanceof com.windykindy49.dreamrift.entity.SleepingBodyEntity b) {
                    say("a body of " + b.getOwnerName() + " at " + b.getPos().subtract(Vec3d.of(home.o)) + " yaw " + b.getYaw() + " in bed " + b.isInBed() + " invisible " + b.isInvisible() + " box " + b.getBoundingBox().getXLength() + " " + b.getBoundingBox().getYLength());
                }
            }
            var body = SleepManager.body(owl.getUuid());
            say("on the server: " + (body == null ? null : body.getPos().subtract(Vec3d.of(home.o)) + " removed " + body.isRemoved() + " in " + body.getWorld().getRegistryKey().getValue()));
        }, null, 0, 1, null);
        see(5.3, 2.3, 7.6, 2.4, 0.8, 2.8, 20, "guard_stands");
        by("guard_near", DevWakingShots::him, 2.4, 1.7, 30.0F, 20);
        server("somebody comes", 1, p -> {
            net.minecraft.entity.mob.ZombieEntity z = net.minecraft.entity.EntityType.ZOMBIE.create(p.getServerWorld());
            z.refreshPositionAndAngles(home.o.getX() + 4.5, home.o.getY(), home.o.getZ() + 7.5, 180.0F, 0.0F);
            z.setPersistent();
            p.getServerWorld().spawnEntity(z);
        });
        see(5.4, 2.4, 3.0, 3.4, 0.9, 5.4, 26, "guard_fights_1");
        see(1.4, 2.4, 7.6, 3.2, 0.9, 4.6, 14, "guard_fights_2");
        server("nobody any more", 5, p -> {
            p.getServerWorld().getEntitiesByClass(net.minecraft.entity.mob.ZombieEntity.class, p.getBoundingBox().expand(30.0), e -> true).forEach(Entity::discard);
            SleepManager.wake(owl, SleepManager.Wake.SELF, 0.0F, null);
        });
        // and now it is oneself who sleeps there
        server("oneself", 140, p -> {
            p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
            if (d(p).count(MidnightItems.WINS) < 1) {
                d(p).bump(MidnightItems.WINS, 1);
            }
            WakingData.of(p).putBoolean("passed", true);
            WakingData.coin(d(p), WakingData.TAKEN, null, null);
            p.getInventory().clear();
            p.getInventory().setStack(0, new ItemStack(Items.IRON_SWORD));
            p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            owl.teleport(p.getServerWorld(), home.o.getX() + 9.5, home.o.getY(), home.o.getZ() + 30.0, 0.0F, 0.0F);
        });
        sleep();
        step("he has come", c -> { }, () -> Guard.by(MinecraftClient.getInstance().player.getUuid()) != null, 400, 30, null);
        wake();
        for (int i = 0; i < 9; i++) {
            shot("guard_waking_" + i, 14);
        }
        hold(false);
    }

    /** Bodies in beds that stand in the open, one to each side, and one on the ground: how they lie. */
    private static void body() {
        server("beds in the open", 20, p -> {
            ServerWorld w = p.getServerWorld();
            BlockPos.iterate(floor(-4, -1, -4), floor(24, -1, 4)).forEach(q -> w.setBlockState(q, net.minecraft.block.Blocks.SMOOTH_STONE.getDefaultState()));
            int k = 0;
            for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                BlockPos head = floor(k++ * 5, 0, 0);
                w.setBlockState(head, net.minecraft.block.Blocks.WHITE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, d).with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.HEAD), 18);
                w.setBlockState(head.offset(d.getOpposite()), net.minecraft.block.Blocks.WHITE_BED.getDefaultState().with(net.minecraft.block.BedBlock.FACING, d).with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.FOOT), 18);
            }
            w.setBlockState(floor(k * 5, -1, 0), net.minecraft.block.Blocks.GOLD_BLOCK.getDefaultState());
        });
        see(10.5, 27.0, 38.0, 10.5, 24.5, 30.5, 20, null);
        // (only in the eyes of the one who looks: a body whose owner is not asleep is taken away by the server)
        step("bodies in them", c -> {
            int k = 0;
            for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.Type.HORIZONTAL) {
                body(c, Vec3d.ofBottomCenter(floor(k * 5, 0, 0)).add(0.0, 0.5625, 0.0), d.asRotation(), true, k++);
            }
            body(c, Vec3d.ofBottomCenter(floor(k * 5, 0, 0)), 0.0F, false, k);
        }, null, 0, 5, null);
        for (int k = 0; k < 5; k++) {
            see(0.5 + k * 5, 27.6, 33.6, 0.5 + k * 5, 24.4, 30.5, 14, "body_" + k);
        }
        see(10.5, 32.0, 38.0, 10.5, 24.5, 30.5, 14, "body_all");
    }

    private static BlockPos floor(int x, int y, int z) {
        return home.o.add(x, 24 + y, 30 + z);
    }

    static void body(MinecraftClient c, Vec3d at, float yaw, boolean inBed, int k) {
        com.windykindy49.dreamrift.entity.SleepingBodyEntity body = new com.windykindy49.dreamrift.entity.SleepingBodyEntity(com.windykindy49.dreamrift.registry.ModEntities.SLEEPING_BODY, c.world);
        body.setOwner(new java.util.UUID(5L, 71L * k + 3L), "Sleeper" + k);
        body.setInBed(inBed);
        body.refreshPositionAndAngles(at.x, at.y, at.z, yaw, 0.0F);
        body.setId(1900000 + k);
        c.world.addEntity(body.getId(), body);
    }

    /** What he does while somebody sleeps. */
    private static void errands() {
        hold(true);
        server("so much is to be done", 5, p -> {
            ServerWorld w = p.getServerWorld();
            for (BlockPos q : BlockPos.iterate(home.o.add(15, -4, -14), home.o.add(24, -1, -6))) {
                w.setBlockState(q, q.getY() == home.o.getY() - 4 ? net.minecraft.block.Blocks.DIRT.getDefaultState() : net.minecraft.block.Blocks.WATER.getDefaultState());
            }
            Errand.inside(w, home.chest).setStack(7, new ItemStack(Items.RAW_IRON, 9));
            for (int i = 0; i < 2; i++) {
                net.minecraft.entity.passive.SheepEntity sheep = net.minecraft.entity.EntityType.SHEEP.create(w);
                sheep.refreshPositionAndAngles(home.o.getX() + 13.5 + i * 2, home.o.getY(), home.o.getZ() + 2.5, 40.0F, 0.0F);
                w.spawnEntity(sheep);
            }
        });
        owl(new ItemStack(Items.IRON_HOE));
        step("at the field", c -> { }, () -> hers() != null && hers().getX() > home.o.getX() + 14.0, 700, 30, null);
        by("errand_field_1", DevWakingShots::him, 3.4, 2.0, 40.0F, 6);
        by("errand_field_2", DevWakingShots::him, 3.6, 2.4, 150.0F, 40);
        owl(new ItemStack(Items.CHEST));
        step("at the chests", c -> { }, () -> busy(e -> e.kind == Errand.Kind.CHESTS && e.state().contains("pause 1")), 600, 0, null);
        by("errand_chests", DevWakingShots::him, 2.8, 2.0, 150.0F, 0);
        owl(new ItemStack(Items.COAL, 8));
        step("at the furnace", c -> { }, () -> MinecraftClient.getInstance().getServer().getOverworld().getBlockState(home.o.add(11, 0, 1)).get(net.minecraft.block.FurnaceBlock.LIT), 900, 0, null);
        by("errand_furnace", DevWakingShots::him, 2.8, 2.0, 150.0F, 0);
        owl(new ItemStack(Items.WHEAT, 16));
        step("with the animals", c -> { }, () -> busy(e -> e.work() instanceof ErrandHerd h && h.fed() > 0), 900, 2, null);
        by("errand_herd", DevWakingShots::him, 3.2, 2.0, 40.0F, 0);
        owl(new ItemStack(Items.FISHING_ROD));
        step("at the water", c -> { }, () -> hers() != null && hers().casting() != null, 900, 30, null);
        by("errand_rod_1", DevWakingShots::him, 4.4, 2.2, 120.0F, 6);
        by("errand_rod_2", DevWakingShots::him, 3.2, 2.6, 165.0F, 6);
        server("wakes", 5, p -> SleepManager.wake(owl, SleepManager.Wake.SELF, 0.0F, null));
        hold(false);
    }

    /** What lies under the pillow by day. */
    private static void pillow() {
        aside();
        server("one may be asked", 2, p -> {
            WakingData.of(p).putBoolean("passed", true);
            if (d(p).count(MidnightItems.WINS) < 1) {
                d(p).bump(MidnightItems.WINS, 1);
            }
            WakingData.coin(d(p), WakingData.UNDER, home.head, "minecraft:overworld");
            p.getServerWorld().setTimeOfDay(p.getServerWorld().getTimeOfDay() / 24000L * 24000L + 3000L);
        });
        for (net.minecraft.item.Item item : new net.minecraft.item.Item[]{Items.IRON_HOE, Items.FISHING_ROD, Items.CHEST, Items.BARREL, Items.COAL, Items.WHEAT}) {
            server("lays it there", 24, p -> {
                net.minecraft.nbt.NbtCompound n = new net.minecraft.nbt.NbtCompound();
                n.putLong("bed", home.head.asLong());
                n.putString("world", "minecraft:overworld");
                n.put("thing", new ItemStack(item).writeNbt(new net.minecraft.nbt.NbtCompound()));
                WakingData.of(p).put("errand", n);
                p.getServerWorld().getEntitiesByType(WakingThings.COIN_ENTITY, e -> e.pose() == WakingCoinEntity.THING).forEach(Entity::discard);
            });
            see(4.2, 1.9, 3.9, 2.5, 0.55, 2.4, 6, "pillow_" + net.minecraft.registry.Registries.ITEM.getId(item).getPath());
        }
        server("it is taken out", 2, p -> WakingData.of(p).remove("errand"));
    }

    /** Whoever lives there and would stand in the picture stands in the yard. */
    private static void aside() {
        server("the neighbours go out", 6, p -> p.getServer().getOverworld().iterateEntities().forEach(e -> {
            if (e instanceof net.minecraft.entity.passive.VillagerEntity || e instanceof net.minecraft.entity.passive.CatEntity) {
                ((net.minecraft.entity.mob.MobEntity)e).setAiDisabled(true);
                e.refreshPositionAndAngles(home.o.getX() + 6.5 + e.getId() % 5, home.o.getY(), home.o.getZ() + 26.5, 0.0F, 0.0F);
            }
        }));
    }

    /** The sheet on the table, and what stands on it. */
    private static void sheet() {
        aside();
        server("a table by the bed", 5, p -> {
            ServerWorld w = p.getServerWorld();
            w.setBlockState(home.o.add(4, 0, 4), net.minecraft.block.Blocks.CRAFTING_TABLE.getDefaultState());
            WakingData.of(p).putBoolean("passed", true);
            Vec3d at = Note.place(w, home.head, p);
            say("the note lies at " + (at == null ? null : at.subtract(Vec3d.of(home.o))));
            net.minecraft.nbt.NbtCompound n = new net.minecraft.nbt.NbtCompound();
            n.putDouble("x", at.x);
            n.putDouble("y", at.y);
            n.putDouble("z", at.z);
            n.putFloat("yaw", 24.0F);
            n.putString("world", "minecraft:overworld");
            net.minecraft.nbt.NbtList lines = new net.minecraft.nbt.NbtList();
            java.util.Map<Object, Integer> crop = new java.util.LinkedHashMap<>(), came = new java.util.LinkedHashMap<>();
            crop.put(Items.WHEAT, 43);
            crop.put(Items.WHEAT_SEEDS, 31);
            crop.put(Items.CARROT, 12);
            came.put(com.windykindy49.dreamrift.registry.ModEntities.SLEEPLESS, 2);
            came.put(net.minecraft.entity.EntityType.ZOMBIE, 1);
            for (net.minecraft.text.Text t : new net.minecraft.text.Text[]{net.minecraft.text.Text.translatable("note.dreamrift.field.cut", Errand.list(crop)), net.minecraft.text.Text.translatable("note.dreamrift.field.sown", 55),
                net.minecraft.text.Text.translatable("note.dreamrift.where.chest"), net.minecraft.text.Text.translatable("note.dreamrift.night.came", Errand.list(came))}) {
                lines.add(net.minecraft.nbt.NbtString.of(net.minecraft.text.Text.Serializer.toJson(t)));
            }
            n.put("lines", lines);
            WakingData.of(p).put("note", n);
        });
        see(3.0, 2.0, 5.6, 4.5, 1.0, 4.5, 40, "note_on_the_table");
        server("reads it", 12, p -> p.getServerWorld().getEntitiesByType(WakingThings.COIN_ENTITY, e -> e.pose() == WakingCoinEntity.NOTE).forEach(e -> Note.read(p, e)));
        shot("note_read", 4);
        step("puts it down", c -> c.setScreen(null), null, 0, 3, null);
        // the longest there can be: many kinds of animals, some of them too many, some of them alone, and a night full of guests
        server("a long one", 1, p -> {
            java.util.Map<Object, Integer> fed = new java.util.LinkedHashMap<>(), apart = new java.util.LinkedHashMap<>(), came = new java.util.LinkedHashMap<>();
            net.minecraft.entity.EntityType<?>[] kinds = {net.minecraft.entity.EntityType.MOOSHROOM, net.minecraft.entity.EntityType.COW, net.minecraft.entity.EntityType.SHEEP, net.minecraft.entity.EntityType.GOAT};
            for (int i = 0; i < kinds.length; i++) {
                fed.put(kinds[i], 22 - i);
                apart.put(kinds[i], 1);
            }
            came.put(com.windykindy49.dreamrift.registry.ModEntities.SLEEPLESS, 12);
            came.put(net.minecraft.entity.EntityType.ZOMBIE_VILLAGER, 11);
            came.put(net.minecraft.entity.EntityType.CAVE_SPIDER, 10);
            came.put(net.minecraft.entity.EntityType.SKELETON, 3);
            net.minecraft.nbt.NbtList lines = new net.minecraft.nbt.NbtList();
            for (net.minecraft.text.Text t : new net.minecraft.text.Text[]{net.minecraft.text.Text.translatable("note.dreamrift.herd.fed", Errand.list(fed)), net.minecraft.text.Text.translatable("note.dreamrift.herd.apart", Errand.list(apart)),
                net.minecraft.text.Text.translatable("note.dreamrift.herd.crowded", kinds[0].getName(), 24), net.minecraft.text.Text.translatable("note.dreamrift.herd.crowded", kinds[1].getName(), 24),
                net.minecraft.text.Text.translatable("note.dreamrift.left_over", Items.WHEAT.getName(), 12), net.minecraft.text.Text.translatable("note.dreamrift.night.came", Errand.list(came))}) {
                lines.add(net.minecraft.nbt.NbtString.of(net.minecraft.text.Text.Serializer.toJson(t)));
            }
            WakingData.of(p).getCompound("note").put("lines", lines);
        });
        server("reads the long one", 12, p -> p.getServerWorld().getEntitiesByType(WakingThings.COIN_ENTITY, e -> e.pose() == WakingCoinEntity.NOTE).forEach(e -> Note.read(p, e)));
        shot("note_long", 4);
        step("puts it down", c -> c.setScreen(null), null, 0, 3, null);
        server("the table is gone", 5, p -> p.getServerWorld().setBlockState(home.o.add(4, 0, 4), net.minecraft.block.Blocks.AIR.getDefaultState()));
        server("then it lies on the bed", 30, p -> {
            Vec3d at = Note.place(p.getServerWorld(), home.head, p);
            net.minecraft.nbt.NbtCompound n = new net.minecraft.nbt.NbtCompound();
            n.putDouble("x", at.x);
            n.putDouble("y", at.y);
            n.putDouble("z", at.z);
            n.putFloat("yaw", 10.0F);
            n.putString("world", "minecraft:overworld");
            n.put("lines", new net.minecraft.nbt.NbtList());
            WakingData.of(p).put("note", n);
        });
        see(4.0, 2.0, 5.0, 2.5, 0.6, 3.3, 20, "note_on_the_bed");
        server("crumpled", 2, p -> WakingData.of(p).remove("note"));
    }

    /** The other way about: somebody else is in a false morning, and one comes there oneself, with a spindle, from the waking world. */
    private static void joins() {
        server("somebody else's morning", 2, p -> {
            ServerWorld w = p.getServer().getOverworld();
            if (owl == null) {
                owl = com.windykindy49.dreamrift.DevWakingDoor.fake(p.getServer(), "Nightowl");
            }
            Dreamer d = DreamerState.of(owl);
            d.awakened = true;
            if (d.count(MidnightItems.WINS) < 1) {
                d.bump(MidnightItems.WINS, 1);
            }
            WakingData.stage(d, 0);
            WakingData.coin(d, WakingData.UNDER, home.head, "minecraft:overworld");
            owl.clearStatusEffects();
            w.setTimeOfDay(w.getTimeOfDay() / 24000L * 24000L + 14000L);
        });
        server("to bed", 1, p -> {
            owl.teleport(p.getServer().getOverworld(), home.foot.getX() + 1.5, home.foot.getY(), home.foot.getZ() + 0.5, 90.0F, 0.0F);
            owl.trySleep(home.head);
        });
        step("it is made ready", c -> { }, () -> Morning.of(owl.getUuid()) != null && Morning.of(owl.getUuid()).state == Morning.READY, 900, 10, null);
        server("it has begun", 40, p -> {
            SleepManager.wake(owl, SleepManager.Wake.SELF, 0.0F, null);
            p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
            DreamerState.of(p).awakened = true;
            p.clearStatusEffects();
            p.getInventory().clear();
            p.getInventory().setStack(0, new ItemStack(com.windykindy49.dreamrift.registry.ModItems.DREAM_SPINDLE));
            p.getInventory().selectedSlot = 0;
            p.getAbilities().flying = false;
            p.sendAbilitiesUpdate();
            p.teleport(p.getServerWorld(), home.foot.getX() + 1.7, home.foot.getY(), home.foot.getZ() + 1.4, 125.0F, 32.0F);
            SleepManager.offer(p, owl);
            SleepManager.offer(owl, p);
        });
        shot("joins_before", 4);
        server("lays the spindle on", 0, p -> say("joins: " + net.fabricmc.fabric.api.event.player.UseEntityCallback.EVENT.invoker().interact(p, p.getServerWorld(), Hand.MAIN_HAND, SleepManager.body(owl.getUuid()), null)));
        for (int i = 0; i < 12; i++) {
            shot("joins_" + i, 5);
        }
        server("lies down there", 0, p -> {
            Morning m = Morning.in(p);
            say("is in the morning of " + (m == null ? null : m.name));
            if (m != null) {
                m.leave(p);
            }
        });
        for (int i = 0; i < 8; i++) {
            shot("joins_back_" + i, 6);
        }
        server("the other wakes", 5, p -> SleepManager.wake(owl, SleepManager.Wake.LEFT, 0.0F, null));
    }

    /** A friend has come into one's morning, and there are two of the friend. */
    private static void guest() {
        ServerPlayerEntity[] friend = new ServerPlayerEntity[1];
        stage(0);
        server("a friend comes", 40, p -> {
            friend[0] = com.windykindy49.dreamrift.DevWakingDoor.fake(p.getServer(), "Companion");
            DreamerState.of(friend[0]).awakened = true;
            Guest.ONE_IN = 1;
            ServerWorld ow = p.getServer().getOverworld();
            friend[0].teleport(ow, home.foot.getX() + 1.5, home.foot.getY(), home.foot.getZ() + 1.5, 90.0F, 0.0F);
            friend[0].equipStack(net.minecraft.entity.EquipmentSlot.CHEST, new ItemStack(Items.LEATHER_CHESTPLATE));
            SleepManager.offer(friend[0], p);
            SleepManager.offer(p, friend[0]);
            say("comes: " + Guest.joins(friend[0], p));
            Guest.ONE_IN = 2;
        });
        server("both before one", 1, p -> {
            Guest g = m(p).guest(friend[0].getUuid());
            Vec3d at = Vec3d.ofBottomCenter(m(p).shot.dreamt(home.o.add(8, 0, 13)));
            friend[0].networkHandler.requestTeleport(at.x, at.y, at.z, 0.0F, 0.0F);
            friend[0].setPosition(at);
            if (g != null && g.other != null) {
                g.other.refreshPositionAndAngles(at.x + 2.2, at.y, at.z, 0.0F, 0.0F);
            }
        });
        see(9.6, 1.8, 16.5, 9.4, 1.2, 13.0, 30, "guest_two_of_them");
        shot("guest_two_of_them_later", 40);
        server("wakes", 5, p -> {
            m(p).leave(p);
            p.getServer().getPlayerManager().remove(friend[0]);
        });
        settled(10);
    }

    /** The fifth morning: bare canvas, and on it only what one looks at. */
    private static void nobody(boolean first) {
        under(true);
        server("so far", 1, p -> WakingData.stage(d(p), 4));
        sleep();
        ready();
        wake();
        // (this world is never drawn up: it changes wherever one looks. The pictures count from when it is before one's eyes, as the morning does)
        open(4, "nobody_opens");
        server("nobody behind one yet", 0, p -> ((Nobody)m(p).scene).hush(100000));
        open(26, "nobody_the_dream_lingers");
        open(48, "nobody_nothing_0");
        open(Nobody.OPENS - 3, "nobody_nothing_1");
        if (first) {
            open(Nobody.OPENS + 8, "nobody_first_threads");
            open(Nobody.OPENS + 16, "nobody_first_wall");
            open(Nobody.OPENS + 60, "nobody_first_corner");
            leave();
            return;
        }
        see(4.5, 1.62, 7.6, 3.4, 1.0, 1.0, 1, null);
        open(Nobody.OPENS + 2, "nobody_look_0");
        shot("nobody_look_1", 4);
        shot("nobody_look_2", 6);
        shot("nobody_look_3", 12);
        shot("nobody_look_4", 30);
        see(4.5, 1.62, 3.0, 2.0, 1.3, 9.0, 1, "nobody_round_0");
        shot("nobody_round_1", 5);
        shot("nobody_round_2", 12);
        see(4.5, 1.62, 7.6, 4.4, 1.0, 1.0, 6, "nobody_back_again");
        see(9.5, 1.7, 22.0, 6.0, 2.0, 9.0, 34, "nobody_house_from_the_yard");
        see(9.5, 1.7, 13.0, 9.5, 0.8, 30.0, 34, "nobody_yard");
        // somebody behind one's back
        see(4.5, 1.62, 3.4, 3.2, 1.1, 1.0, 40, null);
        server("somebody comes", 40, p -> ((Nobody)m(p).scene).hush(1));
        shot("nobody_noise", 0);
        // (down the length of the room, where there is room for him)
        step("turns round", c -> c.player.setYaw(c.player.getYaw() + 158.0F), null, 0, 3, "nobody_he_0");
        shot("nobody_he_1", 3);
        shot("nobody_he_2", 3);
        settled(20);
        shot("nobody_after", 6);
        int[] keep = new int[1];
        server("the house is looked through", 1, p -> {
            keep[0] = Nobody.KEEP;
            Nobody.KEEP = 5;
            ((Nobody)m(p).scene).hush(100000);
        });
        for (double[] at : new double[][]{{4.5, 6.5}, {3.5, 4.5}, {8.5, 3.5}, {10.5, 7.0}}) {
            for (int i = 0; i < 24; i++) {
                double a = i % 8 * Math.PI / 4.0, h = new double[]{-0.2, -1.6, 1.2}[i / 8];
                see(at[0], 1.62, at[1], at[0] + Math.cos(a), 1.62 + h, at[1] + Math.sin(a), 9, null);
            }
        }
        see(4.7, 2.3, 7.4, 2.3, 0.5, 2.0, 6, "nobody_all_but_the_bed");
        see(17.0, 6.5, 19.0, 6.0, 1.5, 6.0, 30, "nobody_the_house_stays");
        see(4.6, 1.7, 5.4, 2.4, 0.5, 2.9, 14, "nobody_bed_0");
        shot("nobody_bed_1", 20);
        server("as it was", 1, p -> Nobody.KEEP = keep[0]);
        leave();
    }

    /** A picture so many ticks after the morning has come before one's eyes. */
    private static void open(int since, String shot) {
        step("the morning is before one's eyes for " + since, c -> { }, () -> {
            ServerPlayerEntity p = player(MinecraftClient.getInstance());
            return m(p) != null && m(p).state == Morning.RISEN && m(p).open(p) >= since;
        }, 900, 0, shot);
    }

    /** The camera stands where the scene says, and looks where it says; or before something that hangs, so far from it. */
    private static void hall(String shot, java.util.function.Function<InsideOut, Vec3d[]> where, double off) {
        boolean[] done = new boolean[1];
        step("hall " + shot, c -> c.getServer().execute(() -> {
            ServerPlayerEntity p = player(c);
            Morning m = m(p);
            Vec3d[] v = m.scene instanceof InsideOut o ? where.apply(o) : null;
            if (v == null) {
                say("NO SUCH HALL " + shot);
            } else {
                Vec3d by = new Vec3d(m.shot.shift, 0.0, 0.0);
                Vec3d eye = off > 0.0 ? v[0].add(v[1].multiply(off)) : v[0], at = off > 0.0 ? v[0] : v[1];
                place(p, eye.add(by), at.add(by));
            }
            done[0] = true;
        }), () -> done[0], 200, 6, null);
        settled(30);
        shot(shot, 2);
    }

    // ------------------------------------------------------------------------------------------------ what comes of it by day and by night

    private static net.minecraft.entity.mob.ZombieEntity zombie(ServerPlayerEntity p, double x, double z) {
        net.minecraft.entity.mob.ZombieEntity foe = net.minecraft.entity.EntityType.ZOMBIE.create(p.getServerWorld());
        foe.refreshPositionAndAngles(home.o.getX() + x, home.o.getY(), home.o.getZ() + z, 0.0F, 0.0F);
        foe.equipStack(net.minecraft.entity.EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        foe.setPersistent();
        p.getServerWorld().spawnEntity(foe);
        return foe;
    }

    /** The mask in one's hand, in the air, and whoever stands up where it fell, with those about him who were out for one. */
    private static void mask() {
        server("a mask", 4, p -> {
            p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
            p.getServer().getOverworld().setTimeOfDay(1500L);
            if (d(p).count(MidnightItems.WINS) < 1) {
                d(p).bump(MidnightItems.WINS, 1);
            }
            p.getInventory().clear();
            p.getInventory().setStack(0, new ItemStack(WakingThings.FACE));
            p.getInventory().selectedSlot = 0;
            p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            p.equipStack(net.minecraft.entity.EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
        });
        see(9.5, 1.7, 13.0, 9.5, 1.2, 20.0, 12, "mask_in_hand");
        server("foes", 2, p -> {
            zombie(p, 6.0, 22.0);
            zombie(p, 14.0, 21.0);
            zombie(p, 9.0, 24.0);
        });
        server("throws it", 3, p -> p.getMainHandStack().use(p.getWorld(), p, Hand.MAIN_HAND));
        shot("mask_flies", 0);
        step("he stands", c -> { }, () -> {
            boolean[] there = new boolean[1];
            ServerPlayerEntity p = player(MinecraftClient.getInstance());
            there[0] = !p.getServerWorld().getEntitiesByClass(WakingDoubleEntity.class, p.getBoundingBox().expand(40.0), e -> true).isEmpty();
            return there[0];
        }, 100, 2, "mask_stands_up");
        by("mask_he_and_they", p -> p.getServerWorld().getEntitiesByClass(WakingDoubleEntity.class, p.getBoundingBox().expand(40.0), e -> true).stream().findFirst().orElse(null), 5.0, 2.6, 40.0F, 60);
        shot("mask_he_and_they_later", 50);
        server("no more of them", 5, p -> p.getServerWorld().getEntitiesByClass(net.minecraft.entity.mob.ZombieEntity.class, p.getBoundingBox().expand(60.0), e -> true).forEach(Entity::discard));
        shot("mask_back_in_hand", 150);
    }

    /** One of those who dream on the plane, by the short way. */
    private static void plane() {
        server("night", 4, p -> p.getServer().getOverworld().setTimeOfDay(p.getServer().getOverworld().getTimeOfDay() / 24000L * 24000L + 14000L));
        server("to the plane", 4, p -> {
            p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
            Dreamer d = d(p);
            d.rank = Math.max(d.rank, Dreamer.RANK_WALKER);
            if (d.count(MidnightItems.WINS) < 1) {
                d.bump(MidnightItems.WINS, 1);
            }
            com.windykindy49.dreamrift.core.Nightmares.quiet = true;
            p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            WakingData.coin(d, WakingData.TAKEN, null, null);
            SleepManager.fallAsleep(p, false);
        });
        server("onto it", 10, p -> com.windykindy49.dreamrift.plane.Plane.enter(p, d(p)));
    }

    /** In the upper reaches somebody goes the way one went. */
    private static void trail() {
        plane();
        List<Vec3d> way = new ArrayList<>();
        int[] was = {Hindrance.BEHIND};
        server("far out", 20, p -> {
            ServerWorld plane = p.getServerWorld();
            BlockPos on = com.windykindy49.dreamrift.plane.PlaneField.nearestWay(3500, 400, 300);
            say("a stream at " + on);
            double x = on.getX() + 0.5, z = on.getZ() + 0.5;
            for (int k = 0; k < 160; k++) {
                double[] mid = com.windykindy49.dreamrift.plane.PlaneField.centre(x, z);
                if (mid == null) {
                    break;
                }
                double[] down = com.windykindy49.dreamrift.plane.PlaneField.downstream(com.windykindy49.dreamrift.plane.PlaneField.fieldOf(mid[0], mid[1]), mid[0], mid[1]);
                way.add(new Vec3d(mid[0], com.windykindy49.dreamrift.plane.PlaneField.level((int)Math.floor(mid[0]), (int)Math.floor(mid[1])), mid[1]));
                x = mid[0] + down[0];
                z = mid[1] + down[1];
            }
            say("so many steps along it " + way.size());
            Hindrance.BEHIND = 130;
            Vec3d first = way.get(0);
            plane.getChunk((int)first.x >> 4, (int)first.z >> 4);
            int y = plane.getTopY(Heightmap.Type.MOTION_BLOCKING, (int)Math.floor(first.x), (int)Math.floor(first.z));
            p.teleport(plane, first.x, y + 0.1, first.z, 0.0F, 0.0F);
        });
        settled(20);
        int[] walked = new int[1];
        step("walks", c -> { }, () -> {
            MinecraftClient c = MinecraftClient.getInstance();
            walked[0]++;
            // to where the stream goes a few steps on
            int near = 0;
            for (int i = 0; i < way.size(); i++) {
                near = way.get(i).subtract(c.player.getPos()).horizontalLengthSquared() < way.get(near).subtract(c.player.getPos()).horizontalLengthSquared() ? i : near;
            }
            Vec3d to = way.get(Math.min(way.size() - 1, near + 5));
            c.player.setYaw(Way.yaw(c.player.getPos(), to));
            c.player.setPitch(4.0F);
            boolean on = walked[0] < 360 && near < way.size() - 6;
            c.options.forwardKey.setPressed(on);
            return !on;
        }, 500, 1, "trail_ahead");
        for (int k = 0; k < 4; k++) {
            step("looks back", c -> {
                WakingDoubleEntity he = Hindrance.behind(player(c));
                say("behind one: " + (he == null ? Hindrance.trail(player(c)) : he.getPos() + ", " + he.getPos().distanceTo(c.player.getPos())));
                if (he != null) {
                    c.player.setYaw(Way.yaw(c.player.getEyePos(), he.getEyePos()));
                    c.player.setPitch(Way.pitch(c.player.getEyePos(), he.getEyePos()));
                }
            }, null, 0, 5, "trail_behind_" + k);
        }
        shot("trail_nobody", 60);
        server("awake", 5, p -> {
            Hindrance.BEHIND = was[0];
            SleepManager.wake(p, SleepManager.Wake.SELF, 0.0F, null);
        });
        settled(10);
    }

    /** On the round floor: the Eater at half its life, and whoever steps out: against one first, and then, when the chapter is behind one, for one. */
    private static void eater() {
        plane();
        fight(false);
        fight(true);
        server("over", 5, p -> {
            WakingData.of(d(p)).remove("passed");
            com.windykindy49.dreamrift.plane.NestRun.still = false;
            com.windykindy49.dreamrift.plane.NestRun.reset();
            p.clearStatusEffects();
            p.getAbilities().flying = false;
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
        });
        settled(10);
    }

    private static void fight(boolean friend) {
        String name = friend ? "eater_friend_" : "eater_";
        com.windykindy49.dreamrift.plane.NestRun[] run = new com.windykindy49.dreamrift.plane.NestRun[1];
        java.util.function.Function<ServerPlayerEntity, Entity> he = p -> Hindrance.out(run[0]).stream().filter(e -> !e.isRemoved()).findFirst().orElse(null);
        server("into the nest", 20, p -> {
            WakingData.of(d(p)).putBoolean("passed", friend);
            com.windykindy49.dreamrift.plane.NestRun.reset();
            com.windykindy49.dreamrift.plane.NestRun.still = true;
            if (!com.windykindy49.dreamrift.plane.Plane.is(p.getWorld())) {
                com.windykindy49.dreamrift.plane.Plane.enter(p, d(p));
            }
            com.windykindy49.dreamrift.plane.NestRun.enter(p, com.windykindy49.dreamrift.plane.Nest.spot(0));
            run[0] = com.windykindy49.dreamrift.plane.NestRun.of(p.getUuid());
            p.getAbilities().flying = false;
            p.sendAbilitiesUpdate();
            p.getInventory().clear();
            p.getInventory().selectedSlot = 0;
            p.getInventory().setStack(0, new ItemStack(Items.DIAMOND_SWORD));
            p.equipStack(net.minecraft.entity.EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
            p.equipStack(net.minecraft.entity.EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
            p.equipStack(net.minecraft.entity.EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
            p.equipStack(net.minecraft.entity.EquipmentSlot.FEET, new ItemStack(Items.IRON_BOOTS));
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.RESISTANCE, 100000, 4, false, false));
            p.getAttributeInstance(net.minecraft.entity.attribute.EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE).setBaseValue(1.0);
            p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION, 100000, 0, false, false));
        });
        settled(20);
        server("onto the floor", 20, p -> {
            Vec3d at = run[0].middle().add(Vec3d.of(com.windykindy49.dreamrift.plane.Nest.spot(0).out().rotateYClockwise().getVector()).multiply(6.5));
            p.teleport(p.getServerWorld(), at.x, at.y + 0.2, at.z, Way.yaw(at, run[0].middle()), 0.0F);
        });
        settled(20);
        server("it wakes", 60, p -> run[0].wake(p.getServer()));
        if (!friend) {
            shot("eater_whole", 2);
        }
        server("half its life", 14, p -> run[0].eater().setHealth(run[0].eater().getMaxHealth() * 0.49F));
        // he comes out on the far side of it, and round it; from beside him one sees both
        for (int k = 0; k < (friend ? 4 : 3); k++) {
            int n = k;
            boolean[] done = new boolean[1];
            step("beside him", c -> c.getServer().execute(() -> {
                ServerPlayerEntity p = player(c);
                Entity e = he.apply(p);
                if (e == null) {
                    say("NOBODY STEPPED OUT");
                } else {
                    say("out: " + e.distanceTo(run[0].eater()) + " from the Eater");
                    Vec3d mid = run[0].middle(), off = e.getPos().subtract(mid).multiply(1.0, 0.0, 1.0).normalize();
                    Vec3d eye = e.getPos().add(new Vec3d(off.z, 0.0, -off.x).multiply(friend ? 4.6 : 3.4)).add(off.multiply(friend ? 2.4 : 2.6));
                    place(p, new Vec3d(eye.x, mid.y + 3.1, eye.z), e.getPos().multiply(0.72).add(mid.multiply(0.28)).add(0.0, 0.9, 0.0));
                }
                done[0] = true;
            }), () -> done[0], 100, n == 0 ? 3 : friend ? 22 : 5, name + "he_steps_out_" + k);
        }
        if (friend) {
            by(name + "he_strikes_it", he, 3.4, 2.0, 115.0F, 6);
            by(name + "he_strikes_it_again", he, 3.0, 1.9, -110.0F, 9);
            return;
        }
        server("onto one's feet", 2, p -> {
            p.getAbilities().flying = false;
            p.sendAbilitiesUpdate();
            // (between him and the Eater: there is floor)
            Vec3d mid = run[0].middle(), at = he.apply(p).getPos().add(mid.subtract(he.apply(p).getPos()).multiply(1.0, 0.0, 1.0).normalize().multiply(4.5));
            p.teleport(p.getServerWorld(), at.x, mid.y + 0.1, at.z, Way.yaw(at, he.apply(p).getPos()), 4.0F);
        });
        for (int k = 0; k < 7; k++) {
            step("looks at him", c -> {
                Entity e = he.apply(player(c));
                if (e != null) {
                    c.player.setYaw(Way.yaw(c.player.getEyePos(), e.getEyePos()));
                    c.player.setPitch(Way.pitch(c.player.getEyePos(), e.getEyePos().add(0.0, -0.4, 0.0)));
                }
            }, null, 0, 7, "eater_he_comes_" + k);
        }
        server("struck down", 2, p -> {
            Entity e = he.apply(p);
            e.timeUntilRegen = 0;
            e.damage(p.getServerWorld().getDamageSources().playerAttack(p), 1000.0F);
        });
        shot("eater_he_comes_undone", 1);
        shot("eater_he_is_gone", 14);
    }

    // ------------------------------------------------------------------------------------------------ what is written of it

    /** The pages, turn by turn. */
    private static void book(List<String> chapters) {
        server("all is known", 2, p -> {
            Dreamer d = d(p);
            for (String e : com.windykindy49.dreamrift.core.Sonnik.ENTRIES) {
                if (!e.startsWith("page_")) {
                    d.known.add("entry." + e);
                }
            }
            for (String id : List.of("read", "lever", "hands")) {
                WakingData.add(d, "checks", id);
            }
            int n = 0;
            for (String id : Oddities.ALL.keySet()) {
                if (n++ % 3 != 1) {
                    WakingData.add(d, "oddities", id);
                }
            }
            WakingData.of(d).putInt("tithe", 17);
            WakingData.stage(d, 3);
            d.bump("false_mornings", 5);
            p.getInventory().clear();
        });
        turn("book_home", null, 0);
        turn("book_section", "#waking", 0);
        for (String c : chapters) {
            for (int spread = 0; spread < 8; spread++) {
                turn("book_" + c.replace("waking_", "") + "_" + spread, c, spread);
            }
        }
        step("shut", c -> c.setScreen(null), null, 0, 4, null);
    }

    private static void turn(String name, String chapter, int spread) {
        STEPS.add(new Step(name, c -> {
            if (!(c.currentScreen instanceof com.windykindy49.dreamrift.client.book.BookScreen)) {
                c.getServer().execute(() -> com.windykindy49.dreamrift.core.Sonnik.open(player(c)));
            }
        }, () -> {
            MinecraftClient c = MinecraftClient.getInstance();
            // (nothing is to lie over the page)
            c.getToastManager().clear();
            if (!(c.currentScreen instanceof com.windykindy49.dreamrift.client.book.BookScreen b)) {
                return false;
            }
            if (chapter == null) {
                b.showSection(null);
            } else if (chapter.startsWith("#")) {
                b.showSection(chapter.substring(1));
            } else {
                b.show(chapter, spread);
                if (!b.state().contains(":" + spread + " ")) {
                    // there are no more pages in it
                    skip = true;
                }
            }
            return true;
        }, 100, 3, name));
    }

    private static boolean skip;

    /** The tab of deeds, with everything in it done. */
    private static void deeds() {
        step("hear", c -> noisy = true, null, 0, 1, null);
        server("all of it done", 10, p -> {
            Dreamer d = d(p);
            d.bump(MidnightItems.WINS, 1);
            for (String m : List.of("laid", "met", "twice", "lucid", "thrown")) {
                WakingBook.mark(d, m);
            }
            Checks.FIVE.forEach(k -> WakingData.add(d, "checks", k));
            Oddities.ALL.keySet().forEach(k -> WakingData.add(d, "oddities", k));
            WakingData.stage(d, 4);
            WakingBook.level(p, d);
        });
        shot("deeds_toasts", 30);
        step("hush", c -> noisy = false, null, 0, 1, null);
        step("the tab", c -> {
            var screen = new net.minecraft.client.gui.screen.advancement.AdvancementsScreen(c.player.networkHandler.getAdvancementHandler());
            c.setScreen(screen);
            var root = c.player.networkHandler.getAdvancementHandler().getManager().get(Dreamrift.id("waking/root"));
            c.player.networkHandler.getAdvancementHandler().selectTab(root, true);
            c.getToastManager().clear();
            // (the pointer lies over no deed, or its words would hide the rest)
            org.lwjgl.glfw.GLFW.glfwSetCursorPos(c.getWindow().getHandle(), 4.0, 4.0);
        }, null, 0, 10, "deeds_tab");
        step("further on", c -> ((net.minecraft.client.gui.screen.advancement.AdvancementsScreen)c.currentScreen).mouseDragged(c.getWindow().getScaledWidth() / 2.0, c.getWindow().getScaledHeight() / 2.0, 0, 0.0, 60.0), null, 0, 6, "deeds_tab_above");
        step("and below", c -> ((net.minecraft.client.gui.screen.advancement.AdvancementsScreen)c.currentScreen).mouseDragged(c.getWindow().getScaledWidth() / 2.0, c.getWindow().getScaledHeight() / 2.0, 0, 0.0, -120.0), null, 0, 6, "deeds_tab_below");
        step("shut", c -> c.setScreen(null), null, 0, 4, null);
    }

    /** What the game says of the chapter by itself: in the chat, under its sounds, over the chapters of the book that are still shut. */
    private static void words() {
        step("hear", c -> noisy = true, null, 0, 1, null);
        server("asks for it", 6, p -> {
            for (String w : List.of("waking", "waking off", "waking", "waking on")) {
                p.getServer().getCommandManager().executeWithPrefix(p.getCommandSource().withLevel(4), "dreamrift " + w);
            }
        });
        shot("words_commands", 6);
        step("under every sound", c -> {
            c.options.getShowSubtitles().setValue(true);
            for (java.lang.reflect.Field f : net.minecraft.client.gui.hud.InGameHud.class.getDeclaredFields()) {
                if (f.getType() != net.minecraft.client.gui.hud.SubtitlesHud.class) {
                    continue;
                }
                try {
                    f.setAccessible(true);
                    var hud = (net.minecraft.client.gui.hud.SubtitlesHud)f.get(c.inGameHud);
                    for (net.minecraft.util.Identifier id : net.minecraft.registry.Registries.SOUND_EVENT.getIds()) {
                        if (id.getNamespace().equals("dreamrift") && id.getPath().contains("waking")) {
                            hud.onSoundPlayed(new net.minecraft.client.sound.PositionedSoundInstance(net.minecraft.registry.Registries.SOUND_EVENT.get(id), net.minecraft.sound.SoundCategory.PLAYERS, 1.0F, 1.0F, c.player.getRandom(),
                                c.player.getX(), c.player.getEyeY(), c.player.getZ()), c.getSoundManager().get(id));
                        }
                    }
                } catch (ReflectiveOperationException e) {
                    say("NOT HEARD " + e);
                }
            }
        }, null, 0, 6, "words_subtitles");
        step("and no more of them", c -> c.options.getShowSubtitles().setValue(false), null, 0, 1, null);
        step("hush", c -> noisy = false, null, 0, 1, null);
        server("only the coin is known", 2, p -> {
            d(p).known.removeIf(e -> e.startsWith("entry.waking_"));
            d(p).known.add("entry.waking_coin");
        });
        turn("words_shut", "#waking", 0);
        for (int k = 1; k <= 10; k++) {
            int row = k;
            step("over " + k, c -> point(c, 590.0, 117.0 + 22.0 * row), null, 0, 5, "words_hint_" + k);
        }
        step("shut", c -> {
            point(c, 4.0, 4.0);
            c.setScreen(null);
        }, null, 0, 4, null);
    }

    /** Puts the pointer there, for the game: a window nobody looks at is not told of it by the system. The first two broad numbers its mouse keeps are where it is. */
    private static void point(MinecraftClient c, double x, double y) {
        double[] to = {x, y};
        int n = 0;
        for (java.lang.reflect.Field f : net.minecraft.client.Mouse.class.getDeclaredFields()) {
            if (f.getType() == double.class && n < 2) {
                try {
                    f.setAccessible(true);
                    f.setDouble(c.mouse, to[n++]);
                } catch (ReflectiveOperationException e) {
                    say("NOT POINTED " + e);
                }
            }
        }
    }

    /** The lucid moment in every kind of nightmare: over what settles it hangs a sign. */
    private static void signs(List<String> fears) {
        for (String fear : fears) {
            server("night", 4, p -> p.getServer().getOverworld().setTimeOfDay(p.getServer().getOverworld().getTimeOfDay() / 24000L * 24000L + 14000L));
            server("into a nightmare of " + fear, 2, p -> {
                Dreamer d = d(p);
                if (SleepManager.isAsleep(p)) {
                    SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
                }
                p.changeGameMode(net.minecraft.world.GameMode.SURVIVAL);
                p.getAbilities().flying = false;
                p.clearStatusEffects();
                p.setHealth(20.0F);
                p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.RESISTANCE, 100000, 4, false, false));
                p.addStatusEffect(new net.minecraft.entity.effect.StatusEffectInstance(net.minecraft.entity.effect.StatusEffects.NIGHT_VISION, 100000, 0, false, false));
                if (d.count(MidnightItems.WINS) < 1) {
                    d.bump(MidnightItems.WINS, 1);
                }
                for (String check : Checks.FIVE) {
                    WakingData.add(d, "checks", check);
                }
                d.badDream = true;
                d.badRule = fear;
                d.awakened = true;
                p.teleport(p.getServer().getOverworld(), home.foot.getX() + 1.5, home.foot.getY(), home.foot.getZ() + 0.5, 90.0F, 0.0F);
                SleepManager.fallAsleep(p, false);
            });
            settled(40);
            server("the moment", 9, p -> Lucid.ask(p));
            step("looks aside", c -> {
                c.player.setYaw(c.player.getYaw() + 125.0F);
                c.player.setPitch(6.0F);
            }, null, 0, 4, "sign_" + fear + "_aside");
            for (int k = 0; k < 2; k++) {
                int n = k;
                step("looks at the sign", c -> {
                    List<Vec3d> marks = com.windykindy49.dreamrift.waking.client.LucidView.marks();
                    say(fear + ": signs " + marks.size());
                    if (n < marks.size()) {
                        c.player.setYaw(Way.yaw(c.player.getEyePos(), marks.get(n)));
                        c.player.setPitch(Way.pitch(c.player.getEyePos(), marks.get(n)));
                    } else {
                        skip = true;
                    }
                }, null, 0, 4, "sign_" + fear + (k == 0 ? "" : "_second"));
            }
        }
        server("awake", 5, p -> {
            SleepManager.wake(p, SleepManager.Wake.WOKEN, 0.0F, null);
            p.clearStatusEffects();
        });
        settled(10);
    }

    private static void hands() {
        server("empty hands", 3, p -> {
            p.getInventory().clear();
            p.getServer().getOverworld().setTimeOfDay(1500L);
        });
        see(4.5, 1.62, 6.5, 4.0, 0.0, 6.0, 12, null);
        for (int what = 0; what <= 2; what++) {
            int w = what;
            step("hands", c -> Hands.stage(1.0F, w), null, 0, 6, "hands_" + new String[]{"own", "six", "anothers"}[what]);
        }
        step("hands half", c -> Hands.stage(0.5F, 1), null, 0, 6, "hands_half_raised");
        step("hands down", c -> Hands.stage(0.0F, 0), null, 0, 2, null);
    }

    /** Where some of them are seen from: the eyes, and what they look at, in the coordinates of the home. */
    private static final java.util.Map<String, double[]> EYES = java.util.Map.ofEntries(
        java.util.Map.entry("roof_snow", new double[]{19.0, 1.62, 20.0, 8.0, 5.0, 7.0}), java.util.Map.entry("rain_alone", new double[]{14.5, 1.8, 15.5, 9.0, 2.0, 12.0}),
        java.util.Map.entry("leaves_up", new double[]{9.0, 1.7, 18.5, 2.5, 2.4, 13.0}), java.util.Map.entry("shadow_sun", new double[]{-7.5, 4.2, 13.5, -1.2, 0.0, 5.5}),
        java.util.Map.entry("smoke_down", new double[]{18.6, 2.1, 3.4, 22.6, 0.5, 1.4}), java.util.Map.entry("flames_lean", new double[]{3.6, 2.3, 3.4, 4.9, 2.5, 2.5}),
        java.util.Map.entry("clock_back", new double[]{3.2, 1.62, 4.9, 5.9, 1.5, 4.5}), java.util.Map.entry("sign_shift", new double[]{9.2, 1.62, 7.6, 7.1, 1.5, 7.5}),
        java.util.Map.entry("sun_west", new double[]{12.0, 8.5, 20.0, 11.0, 8.8, 20.0}));

    /** Each of these oddities in turn, from where one would see it; and the stitches that answer. */
    private static void odd(List<String> ids) {
        under(true);
        step("so much is wrong", c -> {
            // (one more that has no picture, so that the morning is not seen through while pictures are taken)
            Morning.forcedOdd = new ArrayList<>(ids);
            Morning.forcedOdd.add("steps_extra");
        }, null, 0, 1, null);
        sleep();
        ready();
        wake();
        settled(20);
        // nobody runs away from the camera
        server("still", 2, p -> p.getServerWorld().iterateEntities().forEach(e -> {
            if (e instanceof net.minecraft.entity.mob.MobEntity mob) {
                mob.setAiDisabled(true);
            }
        }));
        for (String id : ids) {
            boolean[] done = new boolean[1];
            step("odd " + id, c -> c.getServer().execute(() -> {
                ServerPlayerEntity p = player(c);
                Morning m = Morning.in(p);
                Odd o = m == null ? null : m.odd.stream().filter(x -> x.what.id.equals(id)).findFirst().orElse(null);
                if (o == null) {
                    say("NOT THERE " + id);
                } else {
                    aim(p, m, o);
                }
                done[0] = true;
            }), () -> done[0], 200, 16, "odd_" + id);
            step("stitches " + id, c -> { }, null, 0, 34, "odd_" + id + "_noticed");
            if (id.equals("sign_shift")) {
                // one looks away, and reads it again
                step("looks away", c -> c.player.setYaw(c.player.getYaw() + 170.0F), null, 0, 26, null);
                step("reads it again", c -> c.player.setYaw(c.player.getYaw() - 170.0F), null, 0, 12, "odd_" + id + "_again");
            } else if (id.equals("clock_back") || id.equals("flames_lean") || id.equals("smoke_down") || id.equals("cat_shadow")) {
                shot("odd_" + id + "_later", 30);
            }
        }
        server("wakes", 5, p -> {
            Morning m = Morning.in(p);
            if (m != null) {
                m.leave(p);
            }
        });
        settled(10);
        step("no more", c -> Morning.forcedOdd = List.of(), null, 0, 1, null);
    }

    /** Finds a spot from which this can be seen well, and stands there. */
    private static void aim(ServerPlayerEntity p, Morning m, Odd o) {
        double[] eyes = EYES.get(o.what.id);
        if (eyes != null) {
            BlockPos h = home.o;
            place(p, new Vec3d(h.getX() + eyes[0] + m.shot.shift, h.getY() + eyes[1], h.getZ() + eyes[2]), new Vec3d(h.getX() + eyes[3] + m.shot.shift, h.getY() + eyes[4], h.getZ() + eyes[5]));
            return;
        }
        if (o.what.how == Oddity.How.SKY) {
            Vec3d sky = Noticing.sky(m, o), eye = new Vec3d(home.o.getX() + 12.0 + m.shot.shift, home.o.getY() + 1.62, home.o.getZ() + 18.0);
            place(p, eye, eye.add(sky == null ? new Vec3d(1.0, 0.2, 0.0) : sky.multiply(10.0)));
            return;
        }
        Vec3d at = null;
        double size = 1.0;
        if (!o.whom.isEmpty()) {
            Entity e = p.getServerWorld().getEntity(o.whom.get(0));
            if (e != null) {
                at = e.getBoundingBox().getCenter();
                size = Math.max(e.getWidth(), e.getHeight());
            }
        } else if (!o.where.isEmpty()) {
            Box b = o.where.get(0).offset(m.shot.shift, 0.0, 0.0);
            at = b.getCenter();
            size = Math.max(b.getXLength(), Math.max(b.getYLength(), b.getZLength()));
        }
        if (at == null) {
            Vec3d eye = new Vec3d(home.o.getX() + 9.5 + m.shot.shift, home.o.getY() + 1.62, home.o.getZ() + 13.5);
            place(p, eye, eye.add(0.0, -0.6, -2.0));
            return;
        }
        if (o.what.id.equals("beast_big") || o.what.id.equals("beast_small")) {
            Box seen = Noticing.seen(o.what.id, p.getServerWorld().getEntity(o.whom.get(0)));
            at = seen.getCenter();
            size = Math.max(seen.getXLength(), seen.getYLength());
        }
        if (o.what.id.equals("footprints")) {
            Vec3d mid = o.where.get(o.where.size() / 2).getCenter().add(m.shot.shift, 0.0, 0.0), last = o.where.get(o.where.size() - 1).getCenter().add(m.shot.shift, 0.0, 0.0);
            Vec3d along = last.subtract(mid).multiply(1.0, 0.0, 1.0).normalize();
            place(p, mid.add(along.multiply(-1.6)).add(0.0, 1.9, 0.0), mid.add(along.multiply(0.5)));
            return;
        }
        if (o.what.id.equals("sign_name")) {
            BlockPos hung = BlockPos.ofFloored(at);
            Direction out = p.getServerWorld().getBlockState(hung).getOrEmpty(net.minecraft.state.property.Properties.HORIZONTAL_FACING).orElse(Direction.SOUTH);
            place(p, at.add(out.getOffsetX() * 1.9 + out.getOffsetZ() * 0.5, 0.0, out.getOffsetZ() * 1.9 + out.getOffsetX() * 0.5), at);
            return;
        }
        double want = MathHelper.clamp(1.5 + size * 1.25, o.what.id.equals("item_hangs") || o.what.id.equals("sign_name") ? 1.9 : 2.6, 9.0);
        List<BlockPos> spots = new ArrayList<>(m.home.floor);
        if (!o.what.id.startsWith("window_")) {
            // (another night, or the deep, is seen in a window only from within)
            spots.addAll(m.home.open);
        }
        Vec3d best = null;
        double worth = Double.MAX_VALUE;
        for (BlockPos s : spots) {
            Vec3d eye = new Vec3d(s.getX() + 0.5 + m.shot.shift, s.getY() + 1.62, s.getZ() + 0.5);
            double far = eye.distanceTo(at), score = Math.abs(far - want) + Math.abs(at.y - eye.y) * 0.1;
            if (score >= worth || far > o.what.reach || far < 1.2) {
                continue;
            }
            Vec3d about = at;
            if (!p.getServerWorld().getOtherEntities(p, new Box(eye, eye).expand(1.1)).stream().allMatch(e -> e.getBoundingBox().contains(about))) {
                continue;
            }
            HitResult hit = p.getWorld().raycast(new RaycastContext(eye, at, RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, p));
            if (hit.getType() == HitResult.Type.MISS || hit.getPos().distanceTo(at) < size * 0.62 + 0.15) {
                best = eye;
                worth = score;
            }
        }
        if (best == null) {
            say("NOWHERE TO SEE IT FROM " + o.what.id);
            best = at.add(2.0, 1.0, 2.0);
        }
        place(p, best, at);
    }
}
