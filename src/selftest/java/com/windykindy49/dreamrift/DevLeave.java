package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepCommands;
import com.windykindy49.dreamrift.entity.SleepingBodyEntity;
import com.windykindy49.dreamrift.hotel.DevHotelTour;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.waking.DevCoinDoor;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.BackupPromptScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * A game for one is left by the button of its menu while one sleeps, and entered again (-Ddreamrift.leave=awake,dream,hotel,bed,plane,deep,waking: each of these places, one after another). How long the
 * closing takes, how the game has written the sleeper down, where they stand when they come back, and what they have on them, is in the log. Never shipped.
 */
final class DevLeave {
    /** One thing that is done on the server's side, how long it may take, and when it is through before that (null: when the time is up). */
    private record Step(String name, int most, Consumer<ServerPlayerEntity> act, Predicate<ServerPlayerEntity> till) {
    }

    private static final int MENU = 20, TITLE = 30, BACK = 60;
    private static final List<String> PLACES = new ArrayList<>();
    private static List<Step> steps;
    private static int place = -1, step, ticks, phase, ok, fail;
    private static NbtList waking;
    private static Vec3d bed;
    private static float health;

    private DevLeave() {
    }

    static void init() {
        PLACES.addAll(List.of(System.getProperty("dreamrift.leave").split(",")));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            try {
                tick(client);
            } catch (Exception e) {
                Dreamrift.LOG.error("LEAVE threw", e);
                end(client);
            }
        });
    }

    private static void say(String words) {
        Dreamrift.LOG.info("LEAVE " + (place < 0 || place >= PLACES.size() ? "" : PLACES.get(place) + ": ") + words);
    }

    private static void check(String what, BooleanSupplier is) {
        boolean good;
        try {
            good = is.getAsBoolean();
        } catch (RuntimeException e) {
            Dreamrift.LOG.error("LEAVE threw", e);
            good = false;
        }
        if (good) {
            ok++;
        } else {
            fail++;
        }
        say((good ? "ok " : "FAIL ") + what);
    }

    private static void end(MinecraftClient client) {
        phase = -1;
        place = PLACES.size();
        say("DONE " + ok + " ok, " + fail + " fail");
        client.scheduleStop();
    }

    private static <T> T server(MinecraftClient client, java.util.function.Function<ServerPlayerEntity, T> what) {
        MinecraftServer server = client.getServer();
        return server.submit(() -> what.apply(server.getPlayerManager().getPlayer(client.player.getUuid()))).join();
    }

    private static boolean press(Screen on, String key) {
        for (Element e : on.children()) {
            if (e instanceof ButtonWidget b && b.getMessage().getContent() instanceof TranslatableTextContent t && t.getKey().equals(key)) {
                b.onPress();
                return true;
            }
        }
        return false;
    }

    private static void tick(MinecraftClient client) {
        if (phase < 0) {
            return;
        }
        if (client.world == null || client.player == null) {
            if (client.currentScreen instanceof BackupPromptScreen ask) {
                press(ask, "selectWorld.backupJoinSkipButton");
            } else if (phase == 2 && ++ticks >= TITLE) {
                say("goes in again");
                phase = 3;
                ticks = 0;
                client.createIntegratedServerLoader().start(new TitleScreen(), "gallery");
            }
            return;
        }
        ticks++;
        if (phase == 0) {
            // in the world: to the place, step by step
            if (place < 0) {
                if (ticks < BACK) {
                    return;
                }
                say("comes in: " + server(client, p -> p.getWorld().getRegistryKey().getValue() + " at " + p.getPos() + ", asleep " + SleepManager.isAsleep(p) + ", has " + p.getInventory().writeNbt(new NbtList()) + ", in the dream " + DreamerState.of(p).dreamInventory));
                next(client);
                return;
            }
            Step s = steps.get(step);
            boolean through = ticks >= s.most;
            if (!through && s.till != null && ticks % 5 == 0) {
                through = server(client, s.till::test);
            } else if (through && s.till != null && !server(client, s.till::test)) {
                check(s.name + " has not come about in " + ticks + " ticks: " + server(client, p -> p.getWorld().getRegistryKey().getValue() + " " + p.getPos()), () -> false);
            }
            if (through) {
                if (++step < steps.size()) {
                    act(client);
                } else {
                    say("stands in " + server(client, p -> p.getWorld().getRegistryKey().getValue() + " at " + p.getPos() + ", asleep " + SleepManager.isAsleep(p)));
                    client.setScreen(new GameMenuScreen(true));
                    phase = 1;
                    ticks = 0;
                }
            }
        } else if (phase == 1 && ticks >= MENU) {
            // the menu has stood there for a second, and the game with it: out by its button
            say("leaves");
            long t = System.nanoTime();
            Screen menu = client.currentScreen;
            Thread watch = new Thread(DevLeave::watch, "leaving");
            watch.setDaemon(true);
            watch.start();
            boolean pressed = menu instanceof GameMenuScreen && press(menu, "menu.returnToMenu");
            long ms = (System.nanoTime() - t) / 1000000L;
            watch.interrupt();
            say("closed in " + ms + " ms");
            check("the button of the menu leads out of the game", () -> pressed && client.world == null && client.currentScreen instanceof TitleScreen);
            check("and within ten seconds", () -> ms < 10000L);
            written(client);
            phase = 2;
            ticks = 0;
        } else if (phase == 3 && ticks >= BACK) {
            back(client);
            phase = 0;
            next(client);
        }
    }

    /** The game does not come back from its menu for so many seconds: what it waits for is written down, and that is the end of it. */
    private static void watch() {
        int most = Integer.getInteger("dreamrift.leave.patience", 150);
        try {
            Thread.sleep(most * 1000L);
        } catch (InterruptedException e) {
            return;
        }
        say("NOT CLOSED after " + most + " s");
        Thread.getAllStackTraces().forEach((who, at) -> {
            if (java.util.Arrays.stream(at).anyMatch(s -> s.getClassName().contains("windykindy49")) || who.getName().equals("Server thread")) {
                say(who.getName() + ": " + java.util.Arrays.stream(at).limit(24).map(s -> s.getClassName().replaceAll(".*\\.", "") + "." + s.getMethodName() + ":" + s.getLineNumber()).toList());
            }
        });
        Runtime.getRuntime().halt(3);
    }

    private static void next(MinecraftClient client) {
        if (++place >= PLACES.size()) {
            end(client);
            return;
        }
        steps = way(PLACES.get(place));
        step = 0;
        act(client);
    }

    private static void act(MinecraftClient client) {
        ticks = 0;
        Step s = steps.get(step);
        say(s.name);
        server(client, p -> {
            s.act.accept(p);
            return null;
        });
    }

    // ---- the ways there

    private static List<Step> way(String to) {
        List<Step> way = new ArrayList<>();
        way.add(new Step("home", 60, p -> {
            if (place == 0) {
                DevHome.home(p);
            }
            net.minecraft.server.world.ServerWorld over = p.getServer().getOverworld();
            over.setTimeOfDay(over.getTimeOfDay() / 24000L * 24000L + 14500L);
            Dreamer d = DreamerState.of(p);
            d.awakened = true;
            d.rank = Math.max(d.rank, Dreamer.RANK_WALKER);
            p.teleport(p.getServer().getOverworld(), DevHome.HOME.getX() + 1.5, DevHome.HOME.getY(), DevHome.HOME.getZ() + 0.5, 0.0F, 0.0F);
            things(p, to);
        }, null));
        if (to.equals("awake")) {
            return way;
        }
        way.add(new Step("lies down", 700, p -> {
            p.removeStatusEffect(com.windykindy49.dreamrift.registry.ModEffects.WEARINESS);
            p.trySleep(DevHome.HOME).ifLeft(why -> say("does not lie down: " + why));
        }, SleepManager::isDreaming));
        way.add(new Step("has something in the dream", 40, p -> p.getInventory().setStack(5, new ItemStack(Items.EMERALD, 7)), null));
        switch (to) {
            case "hotel" -> way.add(new Step("is a guest", 700, p -> { }, DevHotelTour::in));
            case "bed" -> {
                way.add(new Step("stands before the bed of the dream", 60, DevBedSeam::before, null));
                way.add(new Step("creeps under it", 400, DevBedSeam::crawl, p -> Rooms.run(p) != null));
            }
            case "plane" -> way.add(new Step("goes out to the plane", 300, p -> Plane.enter(p, DreamerState.of(p)), p -> Plane.is(p.getWorld())));
            case "deep" -> {
                way.add(new Step("is on the pier", 200, p -> DeepCommands.set(p, -1), p -> Deep.is(p.getWorld())));
                way.add(new Step("is in the third layer", 200, p -> DeepCommands.set(p, 2), null));
            }
            case "waking" -> {
                way.add(new Step("a morning is made ready", 1200, p -> { }, DevCoinDoor::ready));
                way.add(new Step("wakes, or thinks so", 400, p -> {
                    // (the first half minute of a sleep is too deep to wake from)
                    DreamerState.of(p).sleepStart = 0L;
                    SleepManager.tryWake(p);
                }, DevCoinDoor::in));
            }
            default -> {
            }
        }
        way.add(new Step("is there for a while", 100, p -> { }, null));
        return way;
    }

    /** What lies beside the bed: things of every kind, worn, enchanted, in the hand and at the bottom of the bag. */
    private static void things(ServerPlayerEntity p, String to) {
        PlayerInventory inv = p.getInventory();
        inv.clear();
        if (to.equals("hotel")) {
            // (the card goes under the pillow, and the vial that pays for the room into the bag)
            say("the card lies under the pillow: " + DevHotelTour.card(p, DevHome.HOME));
        }
        if (to.equals("waking")) {
            DevCoinDoor.lay(p, DevHome.HOME);
            DevCoinDoor.stage(p, 0);
        }
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.addEnchantment(Enchantments.SHARPNESS, 3);
        sword.setDamage(17);
        ItemStack boots = new ItemStack(Items.IRON_BOOTS);
        boots.setDamage(40);
        inv.setStack(2, sword);
        inv.setStack(3, new ItemStack(Items.BREAD, 11));
        inv.setStack(20, new ItemStack(Items.DIAMOND, 5));
        inv.setStack(35, new ItemStack(Items.ENDER_PEARL, 16));
        inv.setStack(PlayerInventory.OFF_HAND_SLOT, new ItemStack(Items.SHIELD));
        p.equipStack(net.minecraft.entity.EquipmentSlot.FEET, boots);
        p.setHealth(17.0F);
        health = 17.0F;
        waking = known(inv.writeNbt(new NbtList()));
        bed = Vec3d.ofBottomCenter(DevHome.HOME);
    }

    /** The flask of the hotel's fee, and the card that comes back from under the pillow, are the only things a night may change: they are left out. */
    private static NbtList known(NbtList all) {
        NbtList some = new NbtList();
        for (NbtElement e : all) {
            if (!List.of("dreamrift:dream_vial", "dreamrift:hotel_card").contains(((NbtCompound)e).getString("id"))) {
                some.add(e);
            }
        }
        return some;
    }

    private static int times(String in, String what) {
        int n = 0;
        for (int i = in.indexOf(what); i >= 0; i = in.indexOf(what, i + 1)) {
            n++;
        }
        return n;
    }

    // ---- what the game has written down

    private static void written(MinecraftClient client) {
        Path world = client.getLevelStorage().getSavesDirectory().resolve("gallery");
        try {
            NbtCompound level = NbtIo.readCompressed(world.resolve("level.dat").toFile()).getCompound("Data").getCompound("Player");
            java.io.File file = world.resolve("playerdata").resolve(client.getSession().getUuidOrNull() + ".dat").toFile();
            for (int i = 0; i < 2; i++) {
                if (i == 1 && !file.exists()) {
                    say("(no file of their own: " + file.getName() + ")");
                    continue;
                }
                NbtCompound n = i == 0 ? level : NbtIo.readCompressed(file);
                String where = i == 0 ? "with the world" : "in a file of their own";
                check("written down awake " + where + ", in the waking world", () -> n.getString("Dimension").equals("minecraft:overworld") && !n.getBoolean("Sleeping"));
                check("written down " + where + " with what lay beside the bed", () -> same(known(n.getList("Inventory", NbtElement.COMPOUND_TYPE))));
            }
        } catch (IOException e) {
            Dreamrift.LOG.error("LEAVE threw", e);
            fail++;
        }
    }

    private static boolean same(NbtList now) {
        boolean same = now.size() == waking.size() && waking.stream().allMatch(now::contains);
        if (!same) {
            say("(was " + waking + ", is " + now + ")");
        }
        return same;
    }

    // ---- and how they find themselves when they come back

    private static void back(MinecraftClient client) {
        boolean slept = !PLACES.get(place).equals("awake");
        server(client, p -> {
            Dreamer d = DreamerState.of(p);
            say("is back in " + p.getWorld().getRegistryKey().getValue() + " at " + p.getPos() + ", the bed is at " + bed + "; health " + p.getHealth());
            check("awake, in the waking world", () -> !SleepManager.isAsleep(p) && !p.isSleeping() && p.getWorld() == p.getServer().getOverworld());
            check("beside the bed", () -> p.getPos().distanceTo(bed) < 3.5);
            check("on their feet, and not in a wall", () -> p.isOnGround() && p.getServerWorld().isSpaceEmpty(p));
            check("everything that lay beside the bed is in its place", () -> same(known(p.getInventory().writeNbt(new NbtList()))));
            check("and there is one flask at most, and one card of the hotel", () -> p.getInventory().count(com.windykindy49.dreamrift.hotel.HotelItems.CARD) <= 1 && p.getInventory().count(com.windykindy49.dreamrift.registry.ModItems.DREAM_VIAL) <= 1);
            check("as well as they were", () -> p.getHealth() >= health - 0.01F);
            check("no body of theirs lies about", () -> SleepManager.body(p.getUuid()) == null && p.getServerWorld().getEntitiesByClass(SleepingBodyEntity.class, new Box(DevHome.HOME).expand(40.0), b -> true).isEmpty());
            check("nothing has been dropped", () -> p.getServerWorld().getEntitiesByClass(ItemEntity.class, new Box(DevHome.HOME).expand(40.0), b -> true).isEmpty());
            String all = d.write().toString();
            String pockets = d.dreamInventory.toString();
            check("nothing of the waking world is left with the dreamer", () -> d.realInventory.isEmpty() && !all.contains("minecraft:diamond_sword") && !all.contains("minecraft:ender_pearl"));
            if (slept) {
                check("what one had in the dream is in the pockets of the dream, and nowhere else", () -> times(pockets, "minecraft:emerald") == 1 && pockets.contains("7b") && times(all, "minecraft:emerald") == 1);
            }
            check("no place of a dream holds them", () -> !DreamWorld.isDreamWorld(p.getWorld()) && Rooms.run(p) == null && !DevHotelTour.in(p) && !DevCoinDoor.in(p) && !d.onPlane);
            return null;
        });
        check("and the one who plays sees the same", () -> client.world.getRegistryKey() == net.minecraft.world.World.OVERWORLD && client.player.getInventory().getStack(20).isOf(Items.DIAMOND) && client.player.getInventory().getStack(20).getCount() == 5
            && !client.player.getInventory().containsAny(java.util.Set.of(Items.EMERALD)));
    }
}
