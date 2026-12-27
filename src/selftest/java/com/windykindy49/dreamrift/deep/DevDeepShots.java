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
    private static boolean ended, listening;
    private static String air = "";
    private static BlockPos dome = BlockPos.ORIGIN;
    private static final List<String> BARS = List.of("way.used", "way.none", "no_waking", "find", "hull", "dome.where", "dome.near", "dome.many", "dome.room", "dome.not_yours", "dome.empty",
        "passage.where", "passage.none", "passage.blocked", "passage.whole", "diver.blank", "shell.silent");
    private static final java.util.Map<net.minecraft.client.option.KeyBinding, Integer> PRESSED = new java.util.HashMap<>();

    private DevDeepShots() {
    }

    public static void init() {
        script = Path.of(System.getProperty("dreamrift.deep.shots"));
        DeepChunkGenerator.bare = Boolean.getBoolean("dreamrift.deep.bare");
        ClientTickEvents.END_CLIENT_TICK.register(DevDeepShots::tick);
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(DevDeepLast::tick);
    }

    /** What stands in the chat, line by line. */
    private static List<String> chat(net.minecraft.client.MinecraftClient client) {
        List<String> all = new java.util.ArrayList<>();
        try {
            for (java.lang.reflect.Field f : net.minecraft.client.gui.hud.ChatHud.class.getDeclaredFields()) {
                f.setAccessible(true);
                if (f.get(client.inGameHud.getChatHud()) instanceof List<?> l && !l.isEmpty() && l.get(0) instanceof net.minecraft.client.gui.hud.ChatHudLine) {
                    l.forEach(o -> all.add(((net.minecraft.client.gui.hud.ChatHudLine)o).content().getString()));
                }
            }
        } catch (ReflectiveOperationException e) {
            all.add(e.toString());
        }
        return all;
    }

    static void say(String words) {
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
        hear(client);
        PRESSED.replaceAll((key, left) -> {
            key.setPressed(left > 0);
            return left - 1;
        });
        PRESSED.values().removeIf(left -> left < 0);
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

    /** What is heard is written down: where the listener is taken to be, what is played there, and every sound that begins. */
    private static void hear(MinecraftClient client) {
        if (!listening) {
            listening = true;
            client.getSoundManager().registerListener((sound, set) -> Dreamrift.LOG.info("HEARD {} {} at {} {} {}{}", line, sound.getId(), (int)sound.getX(), (int)sound.getY(), (int)sound.getZ(), sound.isRelative() ? " (at the ear)" : ""));
        }
        String now = com.windykindy49.dreamrift.client.sound.DreamAir.ground() + " " + (com.windykindy49.dreamrift.client.sound.DreamScore.playing() == null ? "rest" : com.windykindy49.dreamrift.client.sound.DreamScore.playing().getId().getPath())
            + " echo " + com.windykindy49.dreamrift.client.sound.DreamEcho.works();
        if (!now.equals(air)) {
            air = now;
            Dreamrift.LOG.info("AIR {} {}", line, now);
        }
    }

    static void server(MinecraftClient client, java.util.function.BiConsumer<MinecraftServer, ServerPlayerEntity> what) {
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
            // press <forward|back|jump|sneak|sprint|use|attack> <ticks>
            case "press" -> PRESSED.put(switch (a[1]) {
                case "back" -> client.options.backKey;
                case "jump" -> client.options.jumpKey;
                case "sneak" -> client.options.sneakKey;
                case "sprint" -> client.options.sprintKey;
                case "use" -> client.options.useKey;
                case "attack" -> client.options.attackKey;
                default -> client.options.forwardKey;
            }, Integer.parseInt(a[2]));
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
            // the cursor stands there, and a click there, told from the middle of the screen in its own dots
            case "cursor", "click" -> {
                double x = client.getWindow().getScaledWidth() / 2 + Double.parseDouble(a[1]), z = client.getWindow().getScaledHeight() / 2 + Double.parseDouble(a[2]);
                try {
                    // (the first two numbers a mouse has are where it is; their names are others in the game as it is played)
                    java.util.List<java.lang.reflect.Field> at = java.util.Arrays.stream(net.minecraft.client.Mouse.class.getDeclaredFields()).filter(f -> f.getType() == double.class).limit(2).toList();
                    for (java.lang.reflect.Field f : at) {
                        f.setAccessible(true);
                        f.setDouble(client.mouse, (f == at.get(0) ? x : z) * client.getWindow().getScaleFactor());
                    }
                } catch (ReflectiveOperationException e) {
                    say("no cursor: " + e);
                }
                if (a[0].equals("click") && client.currentScreen != null) {
                    say("clicked: " + client.currentScreen.mouseClicked(x, z, 0));
                }
            }
            // awake <table|hand|lost> <item> <deeds> <undead=40,night=120|-> [memories]: a woken thing with so much behind it; table: what lies there (nothing, or a thing asleep) and its screen
            case "awake" -> server(client, (s, p) -> {
                ItemStack thing = com.windykindy49.dreamrift.deep.wakeful.DevDeep8.show(p, Registries.ITEM.get(new Identifier(a[2])), Integer.parseInt(a[3]), a[4], java.util.Arrays.asList(a).subList(5, a.length));
                if (a[1].equals("table")) {
                    com.windykindy49.dreamrift.deep.wakeful.DevDeep8.lay(p, thing, 5);
                } else if (a[1].equals("lost")) {
                    say("so many wait: " + com.windykindy49.dreamrift.deep.wakeful.DevDeep8.waits(p, thing) + ", the first at " + com.windykindy49.dreamrift.deep.wakeful.DevDeep8.first(ocean(p)));
                } else {
                    p.getInventory().setStack(p.getInventory().selectedSlot, thing);
                }
            });
            // stir: the woken thing in the hand has lived through one thing more
            case "stir" -> server(client, (s, p) -> com.windykindy49.dreamrift.deep.wakeful.DevDeep8.stir(p));
            case "lay" -> server(client, (s, p) -> com.windykindy49.dreamrift.deep.wakeful.DevDeep8.lay(p, a[1].equals("-") ? ItemStack.EMPTY : new ItemStack(Registries.ITEM.get(new Identifier(a[1]))), Integer.parseInt(a[2])));
            // table: a pearl table two blocks before one, and it is open
            case "table" -> server(client, (s, p) -> {
                BlockPos at = p.getBlockPos().offset(p.getHorizontalFacing(), 2);
                if (!p.getWorld().getBlockState(at).isOf(DeepThings.PEARL_TABLE)) {
                    p.getWorld().setBlockState(at, DeepThings.PEARL_TABLE.getDefaultState().with(net.minecraft.state.property.Properties.HORIZONTAL_FACING, p.getHorizontalFacing().getOpposite()), 3);
                }
                if (a.length < 2) {
                    com.windykindy49.dreamrift.deep.wakeful.PearlPanel.open(p, at);
                }
            });
            // fish: the goldfish near by is greeted, and shows what it has
            case "fish" -> server(client, (s, p) -> {
                com.windykindy49.dreamrift.deep.entity.GoldfishEntity e = near(p, com.windykindy49.dreamrift.deep.entity.GoldfishEntity.class, 40.0);
                say(e == null ? "no goldfish about" : "the goldfish is asked: " + e.interact(p, Hand.MAIN_HAND));
            });
            // passes <hundredths of a block a tick>: how fast the Passing One goes; pass <dx> <y> <dz> <yaw>: it is there now
            case "passes" -> com.windykindy49.dreamrift.deep.entity.PassingEntity.GOES = Integer.parseInt(a[1]);
            case "hush" -> server(client, (s, p) -> com.windykindy49.dreamrift.deep.Quiet.broken(p.getServerWorld(), p.getPos().add(Double.parseDouble(a[1]), 0.0, Double.parseDouble(a[2]))));
            // home: a cottage in the waking world, and one has lived in it (before the ocean is laid)
            case "home" -> server(client, (s, p) -> {
                ServerWorld w = s.getOverworld();
                BlockPos at = w.getTopPosition(net.minecraft.world.Heightmap.Type.WORLD_SURFACE, new BlockPos(40, 0, 40)).up();
                net.minecraft.block.BlockState plank = net.minecraft.block.Blocks.OAK_PLANKS.getDefaultState(), log = net.minecraft.block.Blocks.OAK_LOG.getDefaultState(), air = net.minecraft.block.Blocks.AIR.getDefaultState();
                for (BlockPos b : BlockPos.iterate(at.add(-7, -1, -7), at.add(7, 7, 7))) {
                    int dx = b.getX() - at.getX(), dy = b.getY() - at.getY(), dz = b.getZ() - at.getZ();
                    boolean in = Math.abs(dx) <= 4 && Math.abs(dz) <= 3, wall = in && (Math.abs(dx) == 4 || Math.abs(dz) == 3), corner = Math.abs(dx) == 4 && Math.abs(dz) == 3;
                    w.setBlockState(b, dy == -1 ? in ? plank : net.minecraft.block.Blocks.GRASS_BLOCK.getDefaultState() : dy < 3 && corner ? log : dy < 3 && wall ? dy == 1 && (dx == 0 || dz == 0) ? net.minecraft.block.Blocks.GLASS.getDefaultState() : plank
                        : dy >= 3 && dy < 7 && Math.abs(dx) <= 5 && Math.abs(dz) == 6 - dy + 1 ? net.minecraft.block.Blocks.SPRUCE_PLANKS.getDefaultState() : dy >= 3 && dy < 6 && Math.abs(dx) == 4 && Math.abs(dz) < 6 - dy + 1 ? plank : air, 2);
                }
                w.setBlockState(at.add(0, 0, 3), air, 2);
                w.setBlockState(at.add(0, 1, 3), air, 2);
                w.setBlockState(at.add(-3, 0, -2), net.minecraft.block.Blocks.CRAFTING_TABLE.getDefaultState(), 2);
                w.setBlockState(at.add(-3, 0, -1), net.minecraft.block.Blocks.BOOKSHELF.getDefaultState(), 2);
                w.setBlockState(at.add(-3, 1, -1), net.minecraft.block.Blocks.BOOKSHELF.getDefaultState(), 2);
                w.setBlockState(at.add(3, 0, -2), net.minecraft.block.Blocks.RED_BED.getDefaultState().with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.HEAD).with(net.minecraft.block.BedBlock.FACING, net.minecraft.util.math.Direction.NORTH), 18);
                w.setBlockState(at.add(3, 0, -1), net.minecraft.block.Blocks.RED_BED.getDefaultState().with(net.minecraft.block.BedBlock.PART, net.minecraft.block.enums.BedPart.FOOT).with(net.minecraft.block.BedBlock.FACING, net.minecraft.util.math.Direction.NORTH), 18);
                w.setBlockState(at.add(0, 2, 0), net.minecraft.block.Blocks.LANTERN.getDefaultState(), 2);
                w.setBlockState(at.add(-3, 0, 1), net.minecraft.block.Blocks.HAY_BLOCK.getDefaultState(), 2);
                w.setBlockState(at.add(2, 0, 5), net.minecraft.block.Blocks.POPPY.getDefaultState(), 2);
                w.setBlockState(at.add(-2, 0, 5), net.minecraft.block.Blocks.DANDELION.getDefaultState(), 2);
                w.setBlockState(at.add(5, 0, 1), net.minecraft.block.Blocks.OAK_FENCE.getDefaultState(), 2);
                w.setBlockState(at.add(5, 1, 1), net.minecraft.block.Blocks.TORCH.getDefaultState(), 2);
                p.teleport(w, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0.0F, 0.0F);
                p.setOnGround(true);
                for (int i = 0; i < 80; i++) {
                    p.setOnGround(true);
                    com.windykindy49.dreamrift.core.Visits.mark(p, DreamerState.of(p), 0L);
                }
                say("lived in: " + com.windykindy49.dreamrift.core.Visits.top(DreamerState.of(p), 3).stream().map(v -> v.x + " " + v.z + " " + (v.snapshot != null)).toList());
            });
            // place: where the places of one's own stand in the Street
            case "places" -> server(client, (s, p) -> ocean(p).pieces().stream().filter(x -> x.name().equals("place") || x.name().equals("wreck") || x.name().equals("find")).forEach(x -> say("piece " + x.name() + " " + x.x0() + ".." + x.x1() + ", " + x.z0() + ".." + x.z1())));
            case "gui" -> {
                client.options.getGuiScale().setValue(Integer.parseInt(a[1]));
                client.onResolutionChanged();
            }
            case "inv" -> client.setScreen(new net.minecraft.client.gui.screen.ingame.InventoryScreen(client.player));
            // things <page>: all that the chapter has, as it lies in a chest
            case "things" -> server(client, (s, p) -> {
                net.minecraft.inventory.SimpleInventory chest = new net.minecraft.inventory.SimpleInventory(54);
                int skip = Integer.parseInt(a[1]) * 54, n = 0;
                for (net.minecraft.item.Item item : Registries.ITEM) {
                    if (Registries.ITEM.getId(item).getPath().startsWith("deep_") && Registries.ITEM.getId(item).getNamespace().equals("dreamrift") && n++ >= skip && n - skip <= 54) {
                        chest.setStack(n - skip - 1, item == DeepThings.PHOTO ? photo(new ItemStack(item), 1) : new ItemStack(item));
                    }
                }
                p.openHandledScreen(new net.minecraft.screen.SimpleNamedScreenHandlerFactory((id, pockets, player) -> net.minecraft.screen.GenericContainerScreenHandler.createGeneric9x6(id, pockets, chest), net.minecraft.text.Text.literal("Deep Sleep")));
            });
            case "wear" -> server(client, (s, p) -> {
                boolean on = a[1].equals("1");
                p.equipStack(net.minecraft.entity.EquipmentSlot.HEAD, on ? new ItemStack(DeepThings.SUIT_HELMET) : ItemStack.EMPTY);
                p.equipStack(net.minecraft.entity.EquipmentSlot.CHEST, on ? new ItemStack(DeepThings.SUIT_JACKET) : ItemStack.EMPTY);
                p.equipStack(net.minecraft.entity.EquipmentSlot.LEGS, on ? new ItemStack(DeepThings.SUIT_TROUSERS) : ItemStack.EMPTY);
                p.equipStack(net.minecraft.entity.EquipmentSlot.FEET, on ? new ItemStack(DeepThings.SUIT_BOOTS) : ItemStack.EMPTY);
            });
            case "openhand" -> server(client, (s, p) -> com.windykindy49.dreamrift.deep.net.DeepNet.open(p, Integer.parseInt(a[1]), Hand.MAIN_HAND));
            case "named" -> server(client, (s, p) -> DeepItems.Tag.write(p, Hand.MAIN_HAND, whole.substring(6)));
            // book <chapter> <spread>
            case "book" -> server(client, (s, p) -> {
                for (String entry : com.windykindy49.dreamrift.core.Sonnik.ENTRIES) {
                    DreamerState.of(p).known.add("entry." + entry);
                }
                com.windykindy49.dreamrift.core.Sonnik.open(p);
            });
            case "page" -> {
                if (client.currentScreen instanceof com.windykindy49.dreamrift.client.book.BookScreen b) {
                    if (a[1].startsWith("#")) {
                        b.showSection(a[1].substring(1));
                    } else {
                        b.show(a[1], Integer.parseInt(a[2]));
                    }
                }
            }
            // mob <type> dx y dz yaw [ai]: told from the chain
            case "mob" -> server(client, (s, p) -> {
                Entity e = Registries.ENTITY_TYPE.get(new Identifier(a[1].contains(":") ? a[1] : "dreamrift:deep_" + a[1])).create(p.getWorld());
                e.refreshPositionAndAngles(ocean(p).x() + Double.parseDouble(a[2]), Double.parseDouble(a[3]), ocean(p).z() + Double.parseDouble(a[4]), Float.parseFloat(a[5]), 0.0F);
                e.setHeadYaw(Float.parseFloat(a[5]));
                e.setBodyYaw(Float.parseFloat(a[5]));
                if (e instanceof net.minecraft.entity.mob.MobEntity m && a.length < 7) {
                    m.setAiDisabled(true);
                }
                p.getWorld().spawnEntity(e);
            });
            // gc <name>: how much memory the game (and the server in it) holds here, when what nobody needs has been thrown away
            case "gc" -> {
                System.gc();
                Runtime r = Runtime.getRuntime();
                say("MEMORY " + a[1] + ": " + (r.totalMemory() - r.freeMemory() >> 20) + " MB");
            }
            // adv: the tab of the deep's own advancements
            case "adv" -> {
                net.minecraft.client.network.ClientAdvancementManager all = client.player.networkHandler.getAdvancementHandler();
                net.minecraft.advancement.Advancement root = all.getManager().get(Dreamrift.id("deep/root"));
                client.setScreen(new net.minecraft.client.gui.screen.advancement.AdvancementsScreen(all));
                all.selectTab(root, true);
                say("the root of the deep: " + root);
            }
            // bars: how wide each thing said over the hotbar is, in the language that is on; bar <key> [...]: one of them; gifts <layer>: the gift of a layer is given (once more)
            case "bars" -> {
                int widest = 0;
                for (String key : BARS) {
                    int wide = client.textRenderer.getWidth(net.minecraft.text.Text.translatable("message.dreamrift.deep." + key, "750", "3"));
                    widest = Math.max(widest, wide);
                    if (wide > 310) {
                        say("TOO WIDE for a window of 320: " + key + " " + wide);
                    }
                }
                say("the widest over the hotbar: " + widest);
            }
            case "bar" -> server(client, (s, p) -> p.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.deep." + a[1], (Object[])java.util.Arrays.copyOfRange(a, 2, a.length)), true));
            case "gifts" -> server(client, (s, p) -> {
                Diver d = Diver.of(p);
                d.deeds &= ~7;
                d.done(p, a.length > 1 ? Integer.parseInt(a[1]) : 0);
            });
            // words: everything that stands in the chat now, for the log
            case "words" -> {
                java.util.List<String> all = client.inGameHud.getChatHud().getMessageHistory();
                say("typed: " + all + "; in the chat: " + chat(client));
            }
            // stolen: a school of letters eats the name of what is in the hand; caught: it is had back
            case "stolen" -> server(client, (s, p) -> {
                Diver d = Diver.of(p);
                d.stolenSlot = d.stolenSlot < 0 ? p.getInventory().selectedSlot : -1;
                d.stolenUntil = s.getTicks() + 2400;
                com.windykindy49.dreamrift.deep.net.DeepNet.state(p, d);
            });
            // sunk: what was gathered is left on the ground here
            case "sunk" -> server(client, (s, p) -> {
                p.getInventory().offerOrDrop(new ItemStack(DeepThings.UMBRELLA));
                com.windykindy49.dreamrift.deep.entity.BundleEntity b = Lost.sink(p);
                Lost.tell(p, b);
                say("a bundle: " + b);
            });
            // inside <name of a piece> <which> [yaw] [pitch]: in the air under the roof of a house of the Street, as near to its middle as one can stand
            case "inside" -> server(client, (s, p) -> {
                Ocean o = ocean(p);
                List<DeepBuild.Piece> all = o.pieces().stream().filter(x -> x.name().equals(a[1])).toList();
                DeepBuild.Piece in = all.get(Math.min(all.size() - 1, Integer.parseInt(a[2])));
                ServerWorld deep = Deep.world(s);
                BlockPos mid = new BlockPos(o.x() + (in.x0() + in.x1()) / 2, DeepField.GROUND[Math.max(0, in.layer())], o.z() + (in.z0() + in.z1()) / 2), best = null;
                for (int y = -4; y <= 9; y++) {
                    for (int x = in.x0(); x <= in.x1(); x++) {
                        for (int z = in.z0(); z <= in.z1(); z++) {
                            BlockPos b = new BlockPos(o.x() + x, mid.getY() + y, o.z() + z);
                            deep.getChunk(b);
                            if (deep.getBlockState(b).isOf(net.minecraft.block.Blocks.CAVE_AIR) && deep.getBlockState(b.up()).isOf(net.minecraft.block.Blocks.CAVE_AIR) && deep.getBlockState(b.down()).isSolidBlock(deep, b.down())
                                && (best == null || b.getSquaredDistance(mid) < best.getSquaredDistance(mid))) {
                                best = b;
                            }
                        }
                    }
                }
                if (best == null) {
                    say("no air in " + in.name() + " " + a[2]);
                    return;
                }
                p.stopRiding();
                p.getAbilities().flying = false;
                p.sendAbilitiesUpdate();
                p.teleport(deep, best.getX() + 0.5, best.getY(), best.getZ() + 0.5, a.length > 3 ? Float.parseFloat(a[3]) : 0.0F, a.length > 4 ? Float.parseFloat(a[4]) : 0.0F);
                say("in " + in.name() + " " + a[2] + " at " + best.toShortString());
            });
            // raise <dx> <y> <dz>: a dome begins to unfold, and is left to it; touch <block>: a hand is laid on the nearest of that kind
            case "raise" -> server(client, (s, p) -> say("a dome begins: " + Domes.raise(p, BlockPos.ofFloored(ocean(p).x() + Double.parseDouble(a[1]), Double.parseDouble(a[2]), ocean(p).z() + Double.parseDouble(a[3])))));
            case "touch" -> server(client, (s, p) -> {
                BlockPos best = null;
                for (BlockPos b : BlockPos.iterate(p.getBlockPos().add(-28, -14, -28), p.getBlockPos().add(28, 14, 28))) {
                    if (Registries.BLOCK.getId(p.getWorld().getBlockState(b).getBlock()).getPath().equals(a[1]) && (best == null || b.getSquaredDistance(p.getPos()) < best.getSquaredDistance(p.getPos()))) {
                        best = b.toImmutable();
                    }
                }
                say(best == null ? "no " + a[1] + " about" : a[1] + " at " + best.toShortString() + " answers " + p.getWorld().getBlockState(best).onUse(p.getWorld(), p, Hand.MAIN_HAND,
                    new net.minecraft.util.hit.BlockHitResult(net.minecraft.util.math.Vec3d.ofCenter(best), net.minecraft.util.math.Direction.UP, best, false)));
            });
            case "gone" -> server(client, (s, p) -> p.getWorld().getOtherEntities(p, new Box(p.getPos(), p.getPos()).expand(120.0), e -> Registries.ENTITY_TYPE.getId(e.getType()).getPath().equals("deep_" + a[1])).forEach(Entity::discard));
            // face <type> <how far> [from the side, in degrees] [higher by] [turned to look aside by]
            case "face" -> server(client, (s, p) -> {
                List<Entity> all = new java.util.ArrayList<>(p.getWorld().getOtherEntities(p, new Box(p.getPos(), p.getPos()).expand(200.0), e -> Registries.ENTITY_TYPE.getId(e.getType()).getPath().equals("deep_" + a[1])));
                all.sort((x, y) -> Double.compare(x.squaredDistanceTo(p), y.squaredDistanceTo(p)));
                if (all.isEmpty()) {
                    say("nobody of that kind: " + a[1]);
                    return;
                }
                Entity e = all.get(0);
                double far = Double.parseDouble(a[2]), side = a.length > 3 ? Double.parseDouble(a[3]) : 0.0, up = a.length > 4 ? Double.parseDouble(a[4]) : 0.0, r = Math.toRadians(e.getHeadYaw() + side);
                double x = e.getX() - Math.sin(r) * far, z = e.getZ() + Math.cos(r) * far, y = e.getEyeY() + up;
                float yaw = (float)(e.getHeadYaw() + side + 180.0), pitch = (float)Math.toDegrees(Math.atan2(up, far));
                p.stopRiding();
                p.getAbilities().flying = true;
                p.sendAbilitiesUpdate();
                p.teleport((ServerWorld)p.getWorld(), x, y - 1.62, z, yaw, pitch);
            });
            // dome x y z: a dome there, or as near to there as there is room for one
            case "dome" -> server(client, (s, p) -> {
                Domes.finish();
                for (int r = 0; r < 40; r++) {
                    for (int dx = -r; dx <= r; dx++) {
                        for (int dz = -r; dz <= r; dz++) {
                            if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                                continue;
                            }
                            int[] g = DeepField.nearGround(ocean(p).seed, Integer.parseInt(a[1]), (int)Double.parseDouble(a[2]) + dx, (int)Double.parseDouble(a[3]) + dz);
                            BlockPos at = new BlockPos(ocean(p).x() + (int)Double.parseDouble(a[2]) + dx, g[2] + 1, ocean(p).z() + (int)Double.parseDouble(a[3]) + dz);
                            if (Domes.raise(p, at) == null) {
                                Domes.finish();
                                dome = at;
                                say("a dome at " + (at.getX() - ocean(p).x()) + " " + at.getY() + " " + (at.getZ() - ocean(p).z()));
                                return;
                            }
                        }
                    }
                }
                say("no room for a dome");
            });
            // by dx dy dz yaw pitch: to a place told from the middle of the last dome
            case "by" -> server(client, (s, p) -> {
                p.stopRiding();
                p.getAbilities().flying = false;
                p.sendAbilitiesUpdate();
                p.teleport(Deep.world(s), dome.getX() + 0.5 + Double.parseDouble(a[1]), dome.getY() + Double.parseDouble(a[2]), dome.getZ() + 0.5 + Double.parseDouble(a[3]), Float.parseFloat(a[4]), Float.parseFloat(a[5]));
                Memory.sync(p);
            });
            // notice: the one who goes by has noticed one
            case "notice" -> server(client, (s, p) -> {
                com.windykindy49.dreamrift.deep.entity.PassingEntity e = near(p, com.windykindy49.dreamrift.deep.entity.PassingEntity.class, 90.0);
                if (e != null) {
                    e.sees(p);
                }
            });
            // two: two domes with a passage between them, wherever there is room for that, and one looks at them from aside
            case "two" -> server(client, (s, p) -> {
                Ocean o = ocean(p);
                ServerWorld deep = Deep.world(s);
                o.domes.clear();
                for (int r = 40; r < 110; r += 4) {
                    for (int k = 0; k < 24; k++) {
                        int[] g = DeepField.ground(o.seed, 0, (int)(Math.cos(k * Math.PI / 12.0) * r), (int)(Math.sin(k * Math.PI / 12.0) * r));
                        if (g == null) {
                            continue;
                        }
                        BlockPos b = new BlockPos(o.x() + (int)(Math.cos(k * Math.PI / 12.0) * r), g[0] + 1, o.z() + (int)(Math.sin(k * Math.PI / 12.0) * r));
                        deep.getChunk(b);
                        p.setPosition(b.getX() + 7.5, b.getY(), b.getZ() + 0.5);
                        if (Domes.raise(p, b) != null) {
                            continue;
                        }
                        Domes.finish();
                        for (int far = 15; far < 25; far += 2) {
                            for (int q = 0; q < 24; q++) {
                                int dx = b.getX() - o.x() + (int)Math.round(Math.cos(q * Math.PI / 12.0) * far), dz = b.getZ() - o.z() + (int)Math.round(Math.sin(q * Math.PI / 12.0) * far);
                                int[] h = DeepField.ground(o.seed, 0, dx, dz);
                                if (h == null || Math.abs(h[0] - g[0]) > 2) {
                                    continue;
                                }
                                BlockPos c = new BlockPos(o.x() + dx, h[0] + 1, o.z() + dz);
                                deep.getChunk(c);
                                p.setPosition(c.getX() + 0.5, c.getY(), c.getZ() + 7.5);
                                if (Domes.raise(p, c) != null) {
                                    continue;
                                }
                                Domes.finish();
                                net.minecraft.util.math.Vec3d way = net.minecraft.util.math.Vec3d.of(c.subtract(b)).normalize();
                                p.refreshPositionAndAngles(b.getX() + 0.5, b.getY(), b.getZ() + 0.5, (float)Math.toDegrees(Math.atan2(-way.x, way.z)), 0.0F);
                                p.setHeadYaw(p.getYaw());
                                String no = Domes.lead(p, b.up(3));
                                double mx = (b.getX() + c.getX()) / 2.0, mz = (b.getZ() + c.getZ()) / 2.0;
                                p.getAbilities().flying = true;
                                p.sendAbilitiesUpdate();
                                double ex = mx - way.z * 17.0, ez = mz + way.x * 17.0;
                                p.teleport(deep, ex, b.getY() + 7.0, ez, (float)Math.toDegrees(Math.atan2(-(mx - ex), mz - ez)), 18.0F);
                                say("two domes at " + b.subtract(new BlockPos(o.x(), 0, o.z())).toShortString() + " and " + c.subtract(new BlockPos(o.x(), 0, o.z())).toShortString() + ", a passage: " + no);
                                return;
                            }
                        }
                        p.setSneaking(true);
                        Domes.touch(p, b.up(3));
                        p.setSneaking(false);
                    }
                }
                say("no room for two domes");
            });
            // piano <before> <up> <to the treble side>: by the piano behind the houses, looking at it
            case "piano" -> server(client, (s, p) -> {
                Ocean o = ocean(p);
                int[] f = DeepBuild.find(o.seed, 1, 0);
                BlockPos at = new BlockPos(o.x() + f[0], f[2] + 1, o.z() + f[1]);
                p.getServerWorld().getChunk(at);
                net.minecraft.block.BlockState state = p.getServerWorld().getBlockState(at);
                if (!state.isOf(DeepThings.PIANO)) {
                    say("no piano at " + at + " but " + state);
                    return;
                }
                net.minecraft.util.math.Direction front = state.get(net.minecraft.state.property.Properties.HORIZONTAL_FACING), treble = front.rotateYCounterclockwise();
                double a1 = Double.parseDouble(a[1]), up = Double.parseDouble(a[2]), side = Double.parseDouble(a[3]);
                double x = at.getX() + 0.5 + front.getOffsetX() * a1 + treble.getOffsetX() * side, z = at.getZ() + 0.5 + front.getOffsetZ() * a1 + treble.getOffsetZ() * side, y = at.getY() + up;
                double dx = at.getX() + 0.5 - front.getOffsetX() * 0.5 - x, dy = at.getY() + 0.8 - y - p.getStandingEyeHeight(), dz = at.getZ() + 0.5 - front.getOffsetZ() * 0.5 - z;
                p.stopRiding();
                p.setNoGravity(true);
                p.teleport(p.getServerWorld(), x, y, z, (float)Math.toDegrees(Math.atan2(-dx, dz)), (float)-Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz))));
                say("piano at " + at + " facing " + front);
            });
            case "heard" -> say("notes heard " + com.windykindy49.dreamrift.deep.client.Shifting.played);
            case "lead" -> server(client, (s, p) -> {
                net.minecraft.util.hit.HitResult hit = p.raycast(12.0, 1.0F, false);
                say("a passage: " + (hit instanceof net.minecraft.util.hit.BlockHitResult b ? Domes.lead(p, b.getBlockPos()) : "nothing there"));
            });
            // ground <layer> <dx> <dz> <up> <yaw> <pitch>: to stand over the ground of a layer
            // dream <kind> <far> <side> <up>: before one of the dreams of the Forest, so far off, turned so much round it, and so much over it
            case "dream" -> server(client, (s, p) -> {
                Ocean o = ocean(p);
                ServerWorld deep = Deep.world(s);
                int kind = Integer.parseInt(a[1]);
                for (int r = 4; r < 24; r++) {
                    for (int cx = -r; cx <= r; cx++) {
                        for (int cz = -r; cz <= r; cz++) {
                            Anchorage.Chain c = Math.max(Math.abs(cx), Math.abs(cz)) == r ? Anchorage.chain(o.seed, cx, cz) : null;
                            if (c == null || c.kind() != kind || c.tall() < 40) {
                                continue;
                            }
                            BlockPos b = new BlockPos(o.x() + c.dx(), Anchorage.Y + c.tall() + 12, o.z() + c.dz());
                            deep.getChunk(b);
                            while (b.getY() > Anchorage.Y && !deep.getBlockState(b).isOf(DeepThings.DREAM)) {
                                b = b.down();
                            }
                            double far = Double.parseDouble(a[2]), turn = Math.toRadians(Double.parseDouble(a[3])), up = Double.parseDouble(a[4]);
                            double x = b.getX() + 0.5 - Math.sin(turn) * far, z = b.getZ() + 0.5 + Math.cos(turn) * far;
                            p.stopRiding();
                            p.getAbilities().flying = true;
                            p.sendAbilitiesUpdate();
                            p.teleport(deep, x, b.getY() + 0.5 + up - 1.62, z, (float)Math.toDegrees(turn) + 180.0F, (float)Math.toDegrees(Math.atan2(up, far)));
                            Memory.sync(p);
                            say("a dream of kind " + kind + " at " + (b.getX() - o.x()) + " " + b.getY() + " " + (b.getZ() - o.z()));
                            return;
                        }
                    }
                }
                say("no dream of that kind");
            });
            case "ground" -> server(client, (s, p) -> {
                int[] g = DeepField.nearGround(ocean(p).seed, Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
                p.stopRiding();
                p.getAbilities().flying = p.getAbilities().allowFlying;
                p.sendAbilitiesUpdate();
                p.teleport(Deep.world(s), ocean(p).x() + g[0] + 0.5, g[2] + 1 + Double.parseDouble(a[4]), ocean(p).z() + g[1] + 0.5, Float.parseFloat(a[5]), Float.parseFloat(a[6]));
                Memory.sync(p);
                say("the ground there is at " + java.util.Arrays.toString(g));
            });
            case "cmd" -> server(client, (s, p) -> {
                String c = whole.substring(4).replace("~X", String.valueOf(ocean(p).x())).replace("~Z", String.valueOf(ocean(p).z()));
                s.getCommandManager().executeWithPrefix(p.getCommandSource().withLevel(4), c);
            });
            case "where" -> server(client, (s, p) -> say("at " + p.getPos() + " ocean " + ocean(p).x() + " " + ocean(p).z() + " seed " + ocean(p).seed + " umbrella " + java.util.Arrays.toString(DeepBuild.umbrella(ocean(p).seed)) + " divers " + java.util.Arrays.deepToString(DeepBuild.divers())));
            default -> {
                if (!DevDeepLast.act(client, a, whole) && !com.windykindy49.dreamrift.guard.night.DevGuardShots.act(client, a, whole)) {
                    say("no such thing: " + a[0]);
                }
            }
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
