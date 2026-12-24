package com.windykindy49.dreamrift.deep;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.client.DeepClient;
import com.windykindy49.dreamrift.deep.client.PhotoLab;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.entity.FallenWhaleEntity;
import com.windykindy49.dreamrift.deep.entity.FerrywomanEntity;
import com.windykindy49.dreamrift.deep.entity.LettersEntity;
import com.windykindy49.dreamrift.deep.item.DeepItems;
import com.windykindy49.dreamrift.plane.Nest;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.GameMode;

/** Pictures of the deep out of the real game. What is to be shown is read, line after line, from a file that may go on being written while the game runs. Never shipped. */
public final class DevDeepShots {
    private static Path script;
    private static int line, wait, inWorld, held;
    private static boolean ended;

    private DevDeepShots() {
    }

    public static void init() {
        script = Path.of(System.getProperty("dreamrift.deep.shots"));
        ClientTickEvents.END_CLIENT_TICK.register(DevDeepShots::tick);
    }

    private static void say(String words) {
        Dreamrift.LOG.info("DEEPSHOT " + words);
    }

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
        if (++inWorld < 40) {
            return;
        }
        if (held > 0 && --held == 0) {
            client.options.useKey.setPressed(false);
        }
        if (wait > 0) {
            wait--;
            return;
        }
        try {
            List<String> all = Files.readAllLines(script);
            if (line < all.size()) {
                String now = all.get(line++).strip();
                if (!now.isEmpty() && !now.startsWith("#")) {
                    say(line + ": " + now);
                    act(client, now.split("\\s+"), now);
                }
            }
        } catch (IOException | RuntimeException e) {
            Dreamrift.LOG.error("DEEPSHOT line " + line + " threw", e);
        }
    }

    private static void server(MinecraftClient client, java.util.function.BiConsumer<MinecraftServer, ServerPlayerEntity> what) {
        MinecraftServer server = client.getServer();
        server.execute(() -> {
            try {
                what.accept(server, server.getPlayerManager().getPlayer(client.player.getUuid()));
            } catch (RuntimeException e) {
                Dreamrift.LOG.error("DEEPSHOT threw on the server", e);
            }
        });
    }

    private static Ocean ocean(ServerPlayerEntity p) {
        return Ocean.of(p);
    }

    private static <T extends Entity> T near(ServerPlayerEntity p, Class<T> kind, double r) {
        List<T> all = p.getWorld().getEntitiesByClass(kind, new Box(p.getPos(), p.getPos()).expand(r), e -> !e.isRemoved());
        all.sort((a, b) -> Double.compare(a.squaredDistanceTo(p), b.squaredDistanceTo(p)));
        return all.isEmpty() ? null : all.get(0);
    }

    private static void act(MinecraftClient client, String[] a, String whole) {
        switch (a[0]) {
            case "wait" -> wait = Integer.parseInt(a[1]);
            case "end" -> {
                ended = true;
                say("DONE");
                client.scheduleStop();
            }
            case "shot" -> {
                ScreenshotRecorder.saveScreenshot(client.runDirectory, a[1] + ".png", client.getFramebuffer(), text -> { });
                say("SHOT " + a[1] + " depth=" + DeepClient.depth + " fps=" + client.getCurrentFps());
            }
            case "open" -> server(client, (s, p) -> {
                Dreamer d = DreamerState.of(p);
                if (d.count(Nest.WINS) == 0) {
                    d.bump(Nest.WINS, 1);
                }
                if (!SleepManager.isAsleep(p)) {
                    p.clearStatusEffects();
                    SleepManager.fallAsleep(p, false);
                }
            });
            // go dx y dz yaw pitch: told from the chain of one's own ocean
            case "go" -> server(client, (s, p) -> {
                Ocean o = ocean(p);
                ServerWorld deep = Deep.world(s);
                double x = o.x() + Double.parseDouble(a[1]), y = Double.parseDouble(a[2]), z = o.z() + Double.parseDouble(a[3]);
                p.stopRiding();
                p.teleport(deep, x, y, z, Float.parseFloat(a[4]), Float.parseFloat(a[5]));
                p.getAbilities().flying = p.getAbilities().allowFlying;
                p.sendAbilitiesUpdate();
                Memory.sync(p);
            });
            case "look" -> server(client, (s, p) -> p.networkHandler.requestTeleport(p.getX(), p.getY(), p.getZ(), Float.parseFloat(a[1]), Float.parseFloat(a[2])));
            case "turn" -> {
                client.player.setYaw(Float.parseFloat(a[1]));
                client.player.setPitch(Float.parseFloat(a[2]));
                client.player.prevYaw = client.player.getYaw();
                client.player.prevPitch = client.player.getPitch();
            }
            case "arrive" -> server(client, (s, p) -> Deep.arrive(p));
            case "mode" -> server(client, (s, p) -> p.changeGameMode(GameMode.byName(a[1])));
            case "hud" -> client.options.hudHidden = a[1].equals("off");
            case "bits" -> DeepClient.pretend = Integer.parseInt(a[1]);
            case "mem" -> server(client, (s, p) -> {
                Diver.of(p).memory = Float.parseFloat(a[1]);
                Memory.sync(p);
            });
            case "deeds" -> server(client, (s, p) -> {
                Diver.of(p).deeds = Integer.parseInt(a[1]);
                Memory.sync(p);
            });
            case "met" -> server(client, (s, p) -> Diver.of(p).met = true);
            case "ride" -> server(client, (s, p) -> {
                BellEntity bell = near(p, BellEntity.class, 400);
                if (bell != null) {
                    p.startRiding(bell, true);
                }
            });
            case "off" -> server(client, (s, p) -> p.stopRiding());
            case "bell" -> server(client, (s, p) -> {
                BellEntity bell = near(p, BellEntity.class, 500);
                if (bell != null) {
                    bell.hangAt(Double.parseDouble(a[1]));
                }
            });
            case "parts" -> server(client, (s, p) -> {
                Diver.of(p).parts = Integer.parseInt(a[1]);
                BellEntity bell = near(p, BellEntity.class, 500);
                if (bell != null) {
                    bell.show(Integer.parseInt(a[1]), a.length < 3 || a[2].equals("1"));
                }
                Memory.sync(p);
            });
            case "arm" -> server(client, (s, p) -> {
                BellEntity bell = near(p, BellEntity.class, 500);
                if (bell != null) {
                    bell.reachFor(BlockPos.ofFloored(ocean(p).x() + Double.parseDouble(a[1]), Double.parseDouble(a[2]), ocean(p).z() + Double.parseDouble(a[3])));
                }
            });
            case "speak" -> server(client, (s, p) -> {
                FerrywomanEntity her = near(p, FerrywomanEntity.class, 40);
                if (her != null) {
                    her.say(a[1], Ferry.lines(a[1]), p);
                }
            });
            case "ferry" -> server(client, (s, p) -> {
                FerrywomanEntity her = near(p, FerrywomanEntity.class, 40);
                if (her != null) {
                    com.windykindy49.dreamrift.deep.net.DeepNet.ferry(p, her, Diver.of(p));
                }
            });
            case "panel" -> server(client, (s, p) -> {
                if (p.getVehicle() instanceof BellEntity bell) {
                    BellPanel.open(p, bell);
                }
            });
            case "buoys" -> server(client, (s, p) -> {
                for (int i = 0; i < 3; i++) {
                    Diver.of(p).buoys[i] = Integer.parseInt(a[1 + i]);
                }
                Memory.sync(p);
            });
            case "word" -> server(client, (s, p) -> {
                LettersEntity e = near(p, LettersEntity.class, 60);
                if (e != null) {
                    e.form(Integer.parseInt(a[1]), 400);
                }
            });
            case "whale" -> server(client, (s, p) -> {
                FallenWhaleEntity e = near(p, FallenWhaleEntity.class, 200);
                Ocean o = ocean(p);
                o.tufts = Integer.parseInt(a[1]);
                o.sang = a[2].equals("1");
                if (e != null) {
                    e.show(o.tufts, o.sang);
                }
            });
            // give <what> [slot] [main|off|head|chest|legs|feet]
            case "give" -> server(client, (s, p) -> {
                ItemStack stack = new ItemStack(Registries.ITEM.get(new Identifier(a[1].contains(":") ? a[1] : "dreamrift:deep_" + a[1])), a.length > 3 ? Integer.parseInt(a[3]) : 1);
                if (stack.isOf(DeepThings.PHOTO)) {
                    photo(stack, 1);
                }
                p.getInventory().setStack(Integer.parseInt(a[2]), stack);
            });
            case "shelf" -> server(client, (s, p) -> {
                Diver d = Diver.of(p);
                for (int i = 0; i < Integer.parseInt(a[1]); i++) {
                    d.shelf[i] = photo(new ItemStack(DeepThings.PHOTO), i + 1);
                    d.faded[i] = i * 1600;
                }
            });
            case "albumful" -> server(client, (s, p) -> {
                ItemStack album = new ItemStack(DeepThings.ALBUM);
                for (int i = 0; i < Integer.parseInt(a[1]); i++) {
                    DeepItems.Album.add(album, photo(new ItemStack(DeepThings.PHOTO), i + 1), p);
                }
                p.getInventory().setStack(p.getInventory().selectedSlot, album);
            });
            // snap <number>: what is on the screen now is the picture of that photograph
            case "snap" -> PhotoLab.lay(Integer.parseInt(a[1]), ScreenshotRecorder.takeScreenshot(client.getFramebuffer()));
            case "slot" -> client.player.getInventory().selectedSlot = Integer.parseInt(a[1]);
            case "use" -> {
                held = Integer.parseInt(a[1]);
                client.options.useKey.setPressed(true);
                if (client.interactionManager != null && held > 0) {
                    client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
                }
            }
            case "expose" -> server(client, (s, p) -> com.windykindy49.dreamrift.deep.net.DeepNet.expose(p, 1, new net.minecraft.util.math.Vec3d(ocean(p).x() + Double.parseDouble(a[1]), Double.parseDouble(a[2]), ocean(p).z() + Double.parseDouble(a[3]))));
            case "close" -> client.setScreen(null);
            case "third" -> client.options.setPerspective(Perspective.values()[Integer.parseInt(a[1])]);
            case "veil" -> DeepClient.veil(true);
            case "turnover" -> DeepClient.turning = 1;
            case "fov" -> client.options.getFov().setValue(Integer.parseInt(a[1]));
            case "lang" -> {
                client.getLanguageManager().setLanguage(a[1]);
                client.options.language = a[1];
                client.reloadResources();
                wait = 200;
            }
            case "reload" -> {
                client.reloadResources();
                wait = 200;
            }
            case "key" -> client.execute(() -> {
                if (client.currentScreen != null) {
                    client.currentScreen.keyPressed(Integer.parseInt(a[1]), 0, 0);
                }
            });
            case "mouse" -> say("no mouse");
            case "cmd" -> server(client, (s, p) -> {
                String c = whole.substring(4).replace("~X", String.valueOf(ocean(p).x())).replace("~Z", String.valueOf(ocean(p).z()));
                s.getCommandManager().executeWithPrefix(p.getCommandSource().withLevel(4), c);
            });
            case "where" -> server(client, (s, p) -> say("at " + p.getPos() + " ocean " + ocean(p).x() + " " + ocean(p).z() + " seed " + ocean(p).seed + " umbrella " + java.util.Arrays.toString(DeepBuild.umbrella(ocean(p).seed)) + " divers " + java.util.Arrays.deepToString(DeepBuild.divers())));
            default -> say("no such thing: " + a[0]);
        }
    }

    private static ItemStack photo(ItemStack stack, int id) {
        stack.getOrCreateNbt().putInt("Photo", id);
        stack.getNbt().putString("By", "Dreamer");
        stack.getNbt().putInt("Day", 41 + id);
        stack.getNbt().putInt("Holds", 1 << (id - 1) % 4);
        stack.getNbt().putString("Where", id % 2 == 0 ? "layer0" : "waking");
        if (id % 3 == 0) {
            stack.getNbt().putInt("Faded", Diver.PHOTO_HOLDS * 2 / 5);
        }
        return stack;
    }
}
