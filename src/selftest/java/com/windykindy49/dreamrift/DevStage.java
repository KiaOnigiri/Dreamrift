package com.windykindy49.dreamrift;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;

/**
 * A stage that is not taken down between one look and the next. The client stays where it is and waits for a play: a class called Stage in -Ddreamrift.stage=<folder>/classes,
 * loaded anew every time (and every other class that lies there before the mod's own of the same name), whose run(Board) builds what is to be looked at and says from where.
 * <folder>/go starts it, its text is <name of the play> [textures]: with the second word the pictures and models are read anew first. The photographs come to <folder>/out/<name>,
 * and <folder>/done says that they are there, and what went wrong. <folder>/quit closes the game. Never shipped.
 */
public final class DevStage {
    /** What a play may ask for. All of it is done in the order it was asked. */
    public interface Board {
        ServerPlayerEntity viewer();

        /** A photograph from a spot of the world the viewer is in then, looking at another one. */
        void shot(String name, Vec3d eye, Vec3d at, int settle);

        /** Something done on the server, and after it so many ticks for it to come about. */
        void act(Runnable what, int ticks);

        /** Something done on the client. */
        void client(Runnable what, int ticks);

        /** Whether a screen that opens stays open, and what the game draws over the world stays drawn. */
        void screens(boolean stay);

        /** A photograph of the whole window as it is after so many ticks, screen and all, from wherever the viewer is. */
        void snap(String name, int after);

        void say(String line);
    }

    private record Step(String name, Vec3d eye, Vec3d at, int settle, Runnable act, boolean onClient) {
    }

    private static final Path DIR = Path.of(System.getProperty("dreamrift.stage", "/tmp/stage"));
    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static final StringBuilder SAID = new StringBuilder();
    private static final int PATIENCE = 700;
    private static String play;
    private static CompletableFuture<Void> reading;
    private static volatile boolean built, moved, acted;
    private static boolean screens;
    private static Step step;
    private static int idle, settled, waited, inWorld;
    private static long since;

    private DevStage() {
    }

    static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            try {
                tick(client);
            } catch (Throwable e) {
                trouble(e);
                finish();
            }
        });
    }

    private static void trouble(Throwable e) {
        StringWriter w = new StringWriter();
        e.printStackTrace(new PrintWriter(w));
        SAID.append("TROUBLE ").append(w);
        Dreamrift.LOG.error("STAGE", e);
    }

    private static void finish() {
        STEPS.clear();
        step = null;
        reading = null;
        SAID.append("the play took ").append((System.currentTimeMillis() - since) / 1000L).append(" s\n");
        try {
            Files.writeString(DIR.resolve("done"), play + "\n" + SAID);
        } catch (IOException e) {
            Dreamrift.LOG.error("STAGE", e);
        }
        SAID.setLength(0);
        play = null;
        built = false;
        screens = false;
        MinecraftClient.getInstance().options.hudHidden = true;
    }

    private static final class Loader extends ClassLoader {
        Loader() {
            super(DevStage.class.getClassLoader());
        }

        @Override
        protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            synchronized (this.getClassLoadingLock(name)) {
                Class<?> c = this.findLoadedClass(name);
                Path file = DIR.resolve("classes").resolve(name.replace('.', '/') + ".class");
                if (c == null && Files.exists(file)) {
                    try {
                        byte[] b = Files.readAllBytes(file);
                        c = this.defineClass(name, b, 0, b.length);
                    } catch (IOException e) {
                        throw new ClassNotFoundException(name, e);
                    }
                }
                return c == null ? super.loadClass(name, resolve) : c;
            }
        }
    }

    private static final Board BOARD = new Board() {
        @Override
        public ServerPlayerEntity viewer() {
            return MinecraftClient.getInstance().getServer().getPlayerManager().getPlayerList().get(0);
        }

        @Override
        public void shot(String name, Vec3d eye, Vec3d at, int settle) {
            STEPS.add(new Step(name, eye, at, settle, null, false));
        }

        @Override
        public void act(Runnable what, int ticks) {
            STEPS.add(new Step(null, null, null, ticks, what, false));
        }

        @Override
        public void client(Runnable what, int ticks) {
            STEPS.add(new Step(null, null, null, ticks, what, true));
        }

        @Override
        public void screens(boolean stay) {
            this.client(() -> {
                screens = stay;
                MinecraftClient.getInstance().options.hudHidden = !stay;
            }, 1);
        }

        @Override
        public void snap(String name, int after) {
            STEPS.add(new Step(name, null, null, after, null, false));
        }

        @Override
        public void say(String line) {
            SAID.append(line).append('\n');
        }
    };

    private static void tick(MinecraftClient client) throws IOException {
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
        MinecraftServer server = client.getServer();
        if (++inWorld == 20) {
            client.options.hudHidden = true;
            server.execute(() -> {
                ServerPlayerEntity v = BOARD.viewer();
                v.changeGameMode(GameMode.CREATIVE);
                server.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(false, server);
                server.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
                server.getGameRules().get(GameRules.DO_WEATHER_CYCLE).set(false, server);
            });
            Files.createDirectories(DIR.resolve("out"));
            Files.writeString(DIR.resolve("ready"), "ready\n");
        }
        if (inWorld < 40) {
            return;
        }
        if (play == null) {
            idle++;
            if (Files.exists(DIR.resolve("quit")) || idle > 20 * 60 * Integer.getInteger("dreamrift.stage.patience", 20)) {
                Files.deleteIfExists(DIR.resolve("quit"));
                Files.deleteIfExists(DIR.resolve("ready"));
                client.scheduleStop();
                return;
            }
            Path go = DIR.resolve("go");
            if (idle % 4 == 0 && Files.exists(go)) {
                String[] words = Files.readString(go).trim().split("\\s+");
                Files.delete(go);
                Files.deleteIfExists(DIR.resolve("done"));
                play = words[0];
                idle = 0;
                since = System.currentTimeMillis();
                built = false;
                if (words.length > 1 && words[1].startsWith("t")) {
                    reading = client.reloadResources();
                } else {
                    begin(server);
                }
            }
            return;
        }
        if (reading != null) {
            if (reading.isDone() && client.getOverlay() == null) {
                reading = null;
                begin(server);
            }
            return;
        }
        if (!built) {
            return;
        }
        if (!screens && client.currentScreen != null && !(client.currentScreen instanceof net.minecraft.client.gui.screen.DownloadingTerrainScreen)) {
            client.setScreen(null);
        }
        if (step == null) {
            step = STEPS.poll();
            if (step == null) {
                finish();
                return;
            }
            settled = 0;
            waited = 0;
            moved = false;
            acted = false;
            Step s = step;
            if (s.eye == null && s.act == null) {
                moved = true;
            } else if (s.act != null) {
                Runnable run = () -> {
                    try {
                        s.act.run();
                    } catch (Throwable e) {
                        trouble(e);
                    }
                    acted = true;
                };
                if (s.onClient) {
                    run.run();
                } else {
                    server.execute(run);
                }
            } else {
                server.execute(() -> {
                    ServerPlayerEntity v = BOARD.viewer();
                    look(v, v.getServerWorld(), s.eye, s.at);
                    moved = true;
                });
            }
            return;
        }
        if (step.act != null) {
            if (acted && ++settled >= step.settle) {
                step = null;
            }
            return;
        }
        if (!moved) {
            return;
        }
        waited++;
        if (step.eye == null) {
            if (waited >= step.settle) {
                photograph(client);
            }
            return;
        }
        Vec3d eye = client.gameRenderer.getCamera().getPos();
        boolean there = eye.squaredDistanceTo(step.eye) < 0.04 && client.currentScreen == null && client.world.getChunkManager().isChunkLoaded(MathHelper.floor(step.at.x) >> 4, MathHelper.floor(step.at.z) >> 4);
        settled = there && client.worldRenderer.isTerrainRenderComplete() ? settled + 1 : Math.max(0, settled - 1);
        if (settled < step.settle && waited < PATIENCE) {
            return;
        }
        if (waited >= PATIENCE) {
            SAID.append(step.name).append(" was not waited for to the end: the eye is at ").append(eye).append(", wanted ").append(step.eye).append('\n');
        }
        photograph(client);
    }

    private static void photograph(MinecraftClient client) throws IOException {
        Path out = DIR.resolve("out").resolve(play);
        Files.createDirectories(out);
        try (NativeImage image = ScreenshotRecorder.takeScreenshot(client.getFramebuffer())) {
            image.writeTo(out.resolve(step.name + ".png"));
        }
        step = null;
    }

    private static void begin(MinecraftServer server) {
        server.execute(() -> {
            try {
                new Loader().loadClass("Stage").getMethod("run", Board.class).invoke(null, BOARD);
            } catch (Throwable e) {
                trouble(e instanceof java.lang.reflect.InvocationTargetException ? e.getCause() : e);
            }
            built = true;
        });
    }

    /** The viewer hangs at a spot and looks at another. */
    public static void look(ServerPlayerEntity v, ServerWorld world, Vec3d eye, Vec3d at) {
        double dx = at.x - eye.x, dy = at.y - eye.y, dz = at.z - eye.z;
        if (com.windykindy49.dreamrift.core.SleepManager.isDreaming(v)) {
            com.windykindy49.dreamrift.core.DreamerState.of(v).freeFlight = true;
        }
        v.getAbilities().allowFlying = true;
        v.getAbilities().flying = true;
        v.sendAbilitiesUpdate();
        v.setVelocity(Vec3d.ZERO);
        v.teleport(world, eye.x, eye.y - 1.62, eye.z, (float)(MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F, (float)(-MathHelper.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * 180.0 / Math.PI));
    }

    /** Whatever is not the viewer, in a box of the world, is gone. */
    public static void clear(ServerWorld world, BlockPos a, BlockPos b) {
        for (BlockPos p : BlockPos.iterate(a, b)) {
            if (!world.getBlockState(p).isAir()) {
                world.setBlockState(p, net.minecraft.block.Blocks.AIR.getDefaultState(), net.minecraft.block.Block.NOTIFY_LISTENERS | net.minecraft.block.Block.FORCE_STATE);
            }
        }
        for (Entity e : world.getOtherEntities(null, new net.minecraft.util.math.Box(a, b), e -> !(e instanceof ServerPlayerEntity))) {
            e.discard();
        }
    }
}
