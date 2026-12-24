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
    private static boolean begun, acted, ended;
    private static int ticks, since, frames, framesAt, number, inWorld;
    private static boolean reached;
    static DevHome home;

    private DevWakingShots() {
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(DevWakingShots::tick);
        WorldRenderEvents.END.register(c -> frames++);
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
        if (s.shot != null) {
            shoot(client, s.shot);
        }
        STEPS.poll();
        acted = false;
    }

    private static void shoot(MinecraftClient client, String name) {
        String file = String.format("%03d_%s.png", number++, name);
        ScreenshotRecorder.saveScreenshot(client.runDirectory, file, client.getFramebuffer(), text -> { });
        say(file + " at " + client.player.getBlockPos().toShortString() + " in " + client.world.getRegistryKey().getValue().getPath() + (WakingClient.kind != 0 ? ", false morning " + WakingClient.kind : ""));
    }

    static void step(String name, Consumer<MinecraftClient> act, BooleanSupplier until, int most, int wait, String shot) {
        STEPS.add(new Step(name, act, until, most, wait, shot));
    }

    /** Something is done on the side of the server, and so many ticks go by. */
    static void server(String name, int wait, Consumer<ServerPlayerEntity> act) {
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

    static void shot(String name, int wait) {
        step(name, c -> { }, null, 0, wait, name);
    }

    static ServerPlayerEntity player(MinecraftClient c) {
        return c.getServer().getPlayerManager().getPlayer(c.player.getUuid());
    }

    static Dreamer d(ServerPlayerEntity p) {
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

    static void place(ServerPlayerEntity p, Vec3d eye, Vec3d at) {
        Vec3d to = at.subtract(eye);
        float yaw = (float)(MathHelper.atan2(to.z, to.x) * 180.0 / Math.PI) - 90.0F, pitch = (float)(-MathHelper.atan2(to.y, Math.sqrt(to.x * to.x + to.z * to.z)) * 180.0 / Math.PI);
        p.getAbilities().allowFlying = true;
        p.getAbilities().flying = true;
        p.sendAbilitiesUpdate();
        p.teleport(p.getServerWorld(), eye.x, eye.y - 1.62, eye.z, yaw, pitch);
        p.setVelocity(Vec3d.ZERO);
    }

    static void time(long at) {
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

    static void settled(int wait) {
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
        server("under the pillow", 6, p -> {
            WakingData.coin(d(p), WakingData.UNDER, home.head, "minecraft:overworld");
            p.getInventory().clear();
        });
        see(3.4, 1.6, 3.4, 2.5, 0.6, 2.4, 25, "coin_under_pillow");
        Morning.forcedOdd = List.of("torch_over", "chest_mirror", "shadow_sun");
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
        double want = MathHelper.clamp(1.5 + size * 1.25, 2.6, 9.0);
        if (o.what.id.equals("shadow_sun")) {
            place(p, new Vec3d(home.o.getX() + 20.0 + m.shot.shift, home.o.getY() + 5.0, home.o.getZ() + 10.5), new Vec3d(home.o.getX() + 26.5 + m.shot.shift, home.o.getY(), home.o.getZ() + 4.5));
            return;
        }
        List<BlockPos> spots = new ArrayList<>(m.home.floor);
        spots.addAll(m.home.open);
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
