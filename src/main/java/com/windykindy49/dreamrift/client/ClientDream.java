package com.windykindy49.dreamrift.client;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModParticles;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.random.Random;
import org.lwjgl.glfw.GLFW;

/** What the client knows about the dream it is in: the packets from the server, the key to wake, the sounds and the small things in the air. */
public final class ClientDream {
    /** The last chapter in the list the book was opened with. */
    public static String lastKnown;
    public static boolean dreaming;
    public static boolean stormy;
    /** Time of day in the waking world, as last told. */
    public static int timeOfDay = 18000;
    public static boolean held;
    public static int sleepless;
    public static boolean stranger;
    public static int slept;
    /** One's sight is out in the waking world, looking from a dream. */
    public static boolean gazing;
    /** What kind of night it is on the plane, as {@link com.windykindy49.dreamrift.plane.Nights} reckons it. */
    public static int night;
    /** How many stars the one playing has to spend. Which are lit is kept where the game on both sides looks for it. */
    public static int stars;
    /** Where onirite lies near, for one who sees it through stone, and till what time of the world that is to be believed. */
    public static List<net.minecraft.util.math.BlockPos> ores = List.of();
    public static long oresUntil;
    /** Counts down from the last word that someone looks out of one's eyes; and their name, for whoever wears the amulet. */
    public static int watched;
    public static float watchedShown;
    public static String watchedBy = "";
    /** Counts down after a rift is passed: the sight folds shut to a crack, then opens on the other side. */
    public static int fold;
    public static final int FOLD = 26;
    /** Counts down after falling asleep or waking; drives the fade on the screen. */
    public static int fade;
    public static int fadeMax = 1;
    public static SleepManager.Wake lastWake = SleepManager.Wake.SELF;
    public static boolean fadeIn;
    public static int hint;
    public static KeyBinding wakeKey;
    /** The dream one is in is a nightmare; {@link #dread} follows it slowly, so the dark comes on and lifts like ink in water. */
    public static boolean nightmare;
    public static float dread;
    /** How deep in the Black Crypt one is, as the server says, and how dark the screen has grown for it so far. */
    public static int gloom;
    public static float gloomShown;
    /** The room about the body as the window of the dream last showed it: colours from above, who is in it, and how fresh the sight is. */
    public static int[] windowGrid;
    public static int[][] windowDots = new int[0][];
    public static boolean windowNight;
    public static int windowFresh;
    private static final java.util.Map<Integer, int[]> OUTLINED = new java.util.HashMap<>();
    private static int whisperIn = 400;
    private static Loop loop;
    private static int lullabyIn = 600;

    private ClientDream() {
    }

    public static void init() {
        wakeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.dreamrift.wake", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "key.categories.dreamrift"));
        ClientPlayNetworking.registerGlobalReceiver(Net.DREAM_STATE, (client, handler, buf, sender) -> {
            boolean entered = buf.readBoolean();
            boolean storm = buf.readBoolean();
            int reason = buf.readByte();
            client.execute(() -> {
                dreaming = entered;
                stormy = entered && storm;
                lastWake = SleepManager.Wake.values()[Math.max(0, Math.min(reason, SleepManager.Wake.values().length - 1))];
                fadeIn = entered;
                fadeMax = entered ? 60 : lastWake.own ? 40 : 24;
                fade = fadeMax;
                hint = entered ? 160 : 0;
                slept = 0;
                held = false;
                sleepless = 0;
                stranger = false;
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.MOON, (client, handler, buf, sender) -> {
            int tod = buf.readVarInt();
            boolean h = buf.readBoolean();
            int n = buf.readVarInt();
            boolean s = buf.readBoolean();
            int sl = buf.readVarInt();
            client.execute(() -> {
                timeOfDay = tod;
                held = h;
                sleepless = n;
                stranger = s;
                slept = sl;
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.PAIRINGS, (client, handler, buf, sender) -> {
            java.util.List<com.windykindy49.dreamrift.forge.Forge.Combo> all = new java.util.ArrayList<>();
            for (int n = buf.readVarInt(); n > 0; n--) {
                net.minecraft.util.Identifier id = buf.readIdentifier();
                String property = buf.readString();
                boolean big = buf.readBoolean();
                com.windykindy49.dreamrift.forge.Forge.Target target = com.windykindy49.dreamrift.forge.Forge.target(buf.readVarInt());
                java.util.List<net.minecraft.recipe.Ingredient> catalysts = new java.util.ArrayList<>();
                for (int k = buf.readVarInt(); k > 0; k--) {
                    catalysts.add(net.minecraft.recipe.Ingredient.fromPacket(buf));
                }
                java.util.List<String> essence = new java.util.ArrayList<>();
                for (int k = buf.readVarInt(); k > 0; k--) {
                    essence.add(buf.readString());
                }
                all.add(new com.windykindy49.dreamrift.forge.Forge.Combo(id, property, big, target, catalysts, essence, buf.readVarInt()));
            }
            // (on one's own world the server is this same game and has them already; and they are taken at once, not on the game's
            // next turn, so that they are there before the recipes that come next are)
            if (!client.isIntegratedServerRunning()) {
                com.windykindy49.dreamrift.forge.Forge.fromServer(all);
            }
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.NUMBERS, (client, handler, buf, sender) -> {
            java.util.Map<String, Double> changed = new java.util.LinkedHashMap<>();
            for (int n = buf.readVarInt(); n > 0; n--) {
                changed.put(buf.readString(), buf.readDouble());
            }
            // (on one's own world the server is this same game: its numbers stand already)
            client.execute(() -> {
                if (!client.isIntegratedServerRunning()) {
                    com.windykindy49.dreamrift.core.Numbers.fromServer(changed);
                }
            });
        });
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            // back to one's own numbers
            if (!client.isIntegratedServerRunning()) {
                com.windykindy49.dreamrift.core.Numbers.load();
            }
        }));
        ClientPlayNetworking.registerGlobalReceiver(Net.PLANE_SALT, (client, handler, buf, sender) -> {
            long salt = buf.readLong();
            boolean relief = buf.readBoolean();
            boolean torn = buf.readBoolean();
            client.execute(() -> {
                com.windykindy49.dreamrift.plane.PlaneField.salt = salt;
                com.windykindy49.dreamrift.plane.PlaneField.relief = relief;
                com.windykindy49.dreamrift.plane.PlaneField.torn = torn;
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.STORM, (client, handler, buf, sender) -> {
            boolean storm = buf.readBoolean();
            client.execute(() -> {
                dreaming = true;
                stormy = storm;
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.GAZE, (client, handler, buf, sender) -> {
            boolean on = buf.readBoolean();
            client.execute(() -> gazing = on);
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.FORGED, (client, handler, buf, sender) -> {
            List<String> properties = new ArrayList<>();
            for (int i = buf.readVarInt(); i > 0; i--) {
                properties.add(buf.readString());
            }
            client.execute(() -> com.windykindy49.dreamrift.forge.Forge.clientAsleep = properties);
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.NIGHT, (client, handler, buf, sender) -> {
            int flags = buf.readVarInt();
            client.execute(() -> {
                night = flags;
                com.windykindy49.dreamrift.plane.PlaneField.fast = (flags & com.windykindy49.dreamrift.plane.Nights.FULL_MOON) != 0;
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.NOTE, (client, handler, buf, sender) -> {
            net.minecraft.util.math.BlockPos pos = buf.readBlockPos();
            client.execute(() -> client.setScreen(new WaypostScreen(pos, "", "screen.dreamrift.note", Net.NOTE, com.windykindy49.dreamrift.plane.Ruins.NOTE_LENGTH)));
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.LETTER, (client, handler, buf, sender) -> {
            boolean main = buf.readBoolean();
            String text = buf.readString();
            client.execute(() -> client.setScreen(new LetterScreen(main ? net.minecraft.util.Hand.MAIN_HAND : net.minecraft.util.Hand.OFF_HAND, text)));
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.WAYPOST, (client, handler, buf, sender) -> {
            net.minecraft.util.math.BlockPos pos = buf.readBlockPos();
            String name = buf.readString();
            client.execute(() -> client.setScreen(new WaypostScreen(pos, name)));
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.WATCHED, (client, handler, buf, sender) -> {
            boolean on = buf.readBoolean();
            String by = buf.readString();
            client.execute(() -> {
                watched = on ? 60 : 0;
                watchedBy = by;
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.FOLD, (client, handler, buf, sender) -> client.execute(() -> fold = FOLD));
        ClientPlayNetworking.registerGlobalReceiver(Net.GLOOM, (client, handler, buf, sender) -> {
            int level = buf.readVarInt();
            client.execute(() -> gloom = level);
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.EDGE, (client, handler, buf, sender) -> client.execute(() -> {
            if (client.player != null && client.world != null) {
                Random r = client.world.random;
                for (int i = 0; i < 24; i++) {
                    client.world.addParticle(ModParticles.EDGE_SHARD, client.player.getX() + (r.nextDouble() - 0.5) * 3.0, client.player.getY() + r.nextDouble() * 2.4,
                        client.player.getZ() + (r.nextDouble() - 0.5) * 3.0, 0.0, 0.0, 0.0);
                }
            }
        }));
        ClientPlayNetworking.registerGlobalReceiver(Net.SONNIK, (client, handler, buf, sender) -> {
            int rank = buf.readVarInt();
            int sleeps = buf.readVarInt();
            int dreams = buf.readVarInt();
            int n = buf.readVarInt();
            List<String> known = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                known.add(buf.readString());
            }
            java.util.Map<String, net.minecraft.text.Text> notes = new java.util.HashMap<>();
            for (int i = buf.readVarInt(); i > 0; i--) {
                notes.put(buf.readString(), buf.readText());
            }
            List<String> read = new ArrayList<>(), marks = new ArrayList<>();
            for (int i = buf.readVarInt(); i > 0; i--) {
                read.add(buf.readString());
            }
            for (int i = buf.readVarInt(); i > 0; i--) {
                marks.add(buf.readString());
            }
            // the newest chapter the reader has, for whoever stages pictures of the book
            lastKnown = known.isEmpty() ? null : known.get(known.size() - 1);
            client.execute(() -> client.setScreen(new com.windykindy49.dreamrift.client.book.BookScreen(rank, sleeps, dreams, known, notes, read, marks)));
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.STARS, (client, handler, buf, sender) -> {
            int have = buf.readVarInt(), mask = buf.readVarInt();
            client.execute(() -> {
                stars = have;
                com.windykindy49.dreamrift.core.Stars.clientMask = mask;
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.ORES, (client, handler, buf, sender) -> {
            List<net.minecraft.util.math.BlockPos> at = new ArrayList<>();
            for (int i = buf.readVarInt(); i > 0; i--) {
                at.add(buf.readBlockPos());
            }
            client.execute(() -> {
                ores = at;
                oresUntil = client.world == null ? 0L : client.world.getTime() + 140L;
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.NIGHTMARE, (client, handler, buf, sender) -> {
            boolean on = buf.readBoolean();
            client.execute(() -> nightmare = on);
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.OUTLINE, (client, handler, buf, sender) -> {
            int n = buf.readVarInt();
            int[] ids = new int[n], colors = new int[n];
            for (int i = 0; i < n; i++) {
                ids[i] = buf.readVarInt();
                colors[i] = buf.readInt();
            }
            client.execute(() -> {
                OUTLINED.clear();
                for (int i = 0; i < n; i++) {
                    OUTLINED.put(ids[i], new int[]{colors[i], 45});
                }
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(Net.WINDOW, (client, handler, buf, sender) -> {
            boolean night = buf.readBoolean();
            int[] grid = null;
            if (buf.readBoolean()) {
                grid = new int[17 * 17];
                for (int i = 0; i < grid.length; i++) {
                    grid[i] = buf.readMedium() & 0xFFFFFF;
                }
            }
            int n = buf.readVarInt();
            int[][] dots = new int[n][];
            for (int i = 0; i < n; i++) {
                dots[i] = new int[]{buf.readByte(), buf.readByte(), buf.readByte()};
            }
            int[] g = grid;
            client.execute(() -> {
                if (g != null) {
                    windowGrid = g;
                }
                windowDots = dots;
                windowNight = night;
                windowFresh = 30;
            });
        });
        ClientTickEvents.END_CLIENT_TICK.register(ClientDream::tick);
    }

    /** The colour this entity is outlined in for this player, or null. */
    public static Integer outlined(int id) {
        int[] v = OUTLINED.get(id);
        return v == null ? null : v[0];
    }

    private static boolean stride;
    private static float strideBefore;

    private static void tick(MinecraftClient client) {
        DreamTint.tick(client);
        if (client.player == null || client.world == null) {
            dreaming = false;
            nightmare = false;
            dread = 0.0F;
            gloom = 0;
            gloomShown = 0.0F;
            fold = 0;
            planeLoop = null;
            gazing = false;
            watched = 0;
            watchedShown = 0.0F;
            OUTLINED.clear();
            loop = null;
            return;
        }
        if (client.isPaused()) {
            return;
        }
        if (fade > 0) {
            fade--;
        }
        if (fold > 0) {
            fold--;
        }
        if (watched > 0) {
            watched--;
        }
        watchedShown += ((watched > 0 ? 1.0F : 0.0F) - watchedShown) * 0.1F;
        if (hint > 0) {
            hint--;
        }
        boolean inDream = DreamWorld.isDreamWorld(client.world);
        boolean onPlane = com.windykindy49.dreamrift.plane.Plane.is(client.world);
        // where the plane rises and falls its streams have steps a block high in them: there one walks up a step as up a stair.
        // What the stride was before is put back on leaving, so nothing else that sets it is trodden on
        if (onPlane && com.windykindy49.dreamrift.plane.PlaneField.relief) {
            if (!stride) {
                strideBefore = client.player.getStepHeight();
                stride = true;
            }
            if (client.player.getStepHeight() < 1.0F) {
                client.player.setStepHeight(1.0F);
            }
        } else if (stride) {
            client.player.setStepHeight(strideBefore);
            stride = false;
        }
        if (onPlane) {
            // the plane has its own air: slow bells and notes turned inside out
            if (planeLoop == null || planeLoop.isDone()) {
                planeLoop = new Loop(ModSounds.PLANE_AMBIENT, false);
                client.getSoundManager().play(planeLoop);
            }
            if (--bellIn <= 0) {
                bellIn = 500 + client.world.random.nextInt(700);
                client.player.playSound(ModSounds.PLANE_BELLS, SoundCategory.MUSIC, 0.55F, 0.9F + client.world.random.nextFloat() * 0.2F);
            }
        } else {
            if (planeLoop != null) {
                planeLoop.fadeOut();
                planeLoop = null;
            }
            bellIn = 200;
        }
        if (!inDream) {
            dreaming = false;
            nightmare = false;
        }
        dread += ((nightmare ? 1.0F : 0.0F) - dread) * (nightmare ? 0.012F : 0.03F);
        gloomShown += (gloom - gloomShown) * 0.03F;
        if (windowFresh > 0 && --windowFresh == 0) {
            windowGrid = null;
        }
        OUTLINED.values().removeIf(v -> --v[1] <= 0);
        if (!inDream && client.player.hasStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.BAD_DREAM) && !client.world.isDay() && --whisperIn <= 0) {
            // a bad dream waits: at night it whispers
            whisperIn = 500 + client.world.random.nextInt(700);
            Random r = client.world.random;
            client.world.playSound(client.player.getX() + (r.nextDouble() - 0.5) * 10.0, client.player.getY() + 1.0, client.player.getZ() + (r.nextDouble() - 0.5) * 10.0,
                ModSounds.NIGHTMARE_AMBIENT, SoundCategory.AMBIENT, 0.35F, 0.7F + r.nextFloat() * 0.2F, false);
        }
        while (wakeKey.wasPressed()) {
            if (inDream && dreaming || com.windykindy49.dreamrift.deep.Deep.is(client.world)) {
                ClientPlayNetworking.send(Net.WAKE, PacketByteBufs.create());
            }
        }
        if (inDream) {
            if (loop != null && loop.dark != nightmare) {
                loop.fadeOut();
                loop = null;
            }
            if (loop == null || loop.isDone()) {
                loop = new Loop(nightmare ? ModSounds.NIGHTMARE_LOOP : ModSounds.DREAM_AMBIENT, nightmare);
                client.getSoundManager().play(loop);
            }
            if (--lullabyIn <= 0) {
                lullabyIn = 2400 + client.world.random.nextInt(1800);
                client.player.playSound(sleepless > 0 || stranger || nightmare ? ModSounds.LULLABY_BROKEN : ModSounds.LULLABY, SoundCategory.MUSIC, 0.6F, nightmare ? 0.8F : 1.0F);
            }
            if (stormy) {
                Random r = client.world.random;
                for (int i = 0; i < 6; i++) {
                    client.world.addParticle(ModParticles.RISING_RAIN, client.player.getX() + (r.nextDouble() - 0.5) * 24.0, client.player.getY() - 4.0 + r.nextDouble() * 6.0,
                        client.player.getZ() + (r.nextDouble() - 0.5) * 24.0, 0.0, 0.0, 0.0);
                }
            }
        } else {
            lullabyIn = 600;
        }
    }

    private static Loop planeLoop;
    private static int bellIn = 200;

    /** Whether the sounds of the world reach the listener dulled: on the common plane everything does. */
    public static boolean muffled() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.world != null && (com.windykindy49.dreamrift.plane.Plane.is(client.world) || gazing);
    }

    /** The low hum of a dream, for as long as one is in it. */
    private static final class Loop extends MovingSoundInstance {
        final boolean dark;
        private boolean fading;

        void fadeOut() {
            this.fading = true;
        }

        Loop(SoundEvent sound, boolean dark) {
            super(sound, SoundCategory.AMBIENT, SoundInstance.createRandom());
            this.dark = dark;
            this.repeat = true;
            this.repeatDelay = 0;
            this.volume = 0.01F;
            this.relative = true;
        }

        @Override
        public void tick() {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || !DreamWorld.isDreamWorld(client.world)) {
                this.setDone();
            } else if (this.fading) {
                this.volume -= 0.02F;
                if (this.volume <= 0.0F) {
                    this.setDone();
                }
            } else if (this.volume < 0.55F) {
                this.volume += 0.01F;
            }
        }
    }
}
