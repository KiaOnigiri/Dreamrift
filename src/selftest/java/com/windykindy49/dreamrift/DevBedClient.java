package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.bed.client.AlbumScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.util.Hand;

/** The client's part of {@link DevBedShots}: takes the pictures it is asked for, once all that is to be seen has been laid. Never shipped. */
final class DevBedClient {
    private static int ready, since, trace;
    private static long drawn, frames, counted;
    /** What is being measured: how long a frame takes here, and what lies in memory for it. */
    private static String cost;
    private static long costFrom, costFrames;

    private DevBedClient() {
    }

    /** Whether the one who looks is where they were put, and all that is to be seen from there has come over. */
    private static boolean there(MinecraftClient client) {
        net.minecraft.util.math.Vec3d at = DevBedShots.stands;
        if (at == null || !client.player.isSpectator() || !com.windykindy49.dreamrift.bed.Rooms.is(client.world)) {
            return true;
        }
        if (client.player.squaredDistanceTo(at) > 4.0) {
            return false;
        }
        net.minecraft.util.math.ChunkPos c = client.player.getChunkPos();
        int r = Math.min(8, client.options.getClampedViewDistance() - 1);
        // (the rooms of other children and the books lie beside one's own, and are less)
        int strip = com.windykindy49.dreamrift.bed.Rooms.strip(client.player.getZ());
        net.minecraft.util.math.BlockPos a = com.windykindy49.dreamrift.bed.Rooms.pos(0, strip, 0, 0, strip == 0 ? 0 : 122),
            b = strip == 0 ? com.windykindy49.dreamrift.bed.Rooms.pos(0, com.windykindy49.dreamrift.bed.room.Wardrobe.X1, 0, com.windykindy49.dreamrift.bed.room.Room.L) : com.windykindy49.dreamrift.bed.Rooms.pos(0, strip, strip == 1 ? 119 : 160, 0, strip == 1 ? 249 : 240);
        for (int x = Math.max(c.x - r, a.getX() >> 4); x <= Math.min(c.x + r, b.getX() >> 4); x++) {
            for (int z = Math.max(c.z - r, a.getZ() >> 4); z <= Math.min(c.z + r, b.getZ() >> 4); z++) {
                // (a server sends what lies in a round about one, not in a square)
                if ((x - c.x) * (x - c.x) + (z - c.z) * (z - c.z) <= (r - 1) * (r - 1) && client.world.getChunkManager().getChunk(x, z, net.minecraft.world.chunk.ChunkStatus.FULL, false) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    static void init() {
        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.END.register(c -> frames++);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) {
                return;
            }
            net.minecraft.util.math.Vec3d l = com.windykindy49.dreamrift.bed.Rooms.is(client.world) ? com.windykindy49.dreamrift.bed.Rooms.local(client.player.getPos()) : client.player.getPos();
            DevBedShots.seen = String.format(java.util.Locale.ROOT, "%.2f %.2f %.2f high %.2f rides %s climbs %s fps %d", l.x, l.y, l.z, client.player.getHeight(), client.player.getVehicle() != null, client.player.isClimbing(), client.getCurrentFps());
            if (trace > 0 && --trace % 2 == 0) {
                net.minecraft.util.math.Vec3d v = client.player.getVelocity();
                Dreamrift.LOG.info(String.format(java.util.Locale.ROOT, "TRACE %s v %.2f %.2f %.2f ground %s wall %s key %s input %.2f screen %s", DevBedShots.seen, v.x, v.y, v.z, client.player.isOnGround(), client.player.horizontalCollision, client.options.forwardKey.isPressed(),
                    client.player.input.movementForward, client.currentScreen));
            }
            String[] ask = DevBedShots.asked;
            if (ask != null) {
                try {
                    does(client, ask);
                } catch (RuntimeException e) {
                    Dreamrift.LOG.error("GALLERY client failed", e);
                }
                DevBedShots.asked = null;
            }
            if (flash >= 0) {
                try {
                    java.lang.reflect.Field f = Class.forName("com.windykindy49.dreamrift.bed.client.Abroad").getDeclaredField("flash");
                    f.setAccessible(true);
                    f.setInt(null, flash);
                } catch (ReflectiveOperationException e) {
                    Dreamrift.LOG.error("GALLERY no flash", e);
                    flash = -1;
                }
            }
            if (cost != null && frames - costFrames >= 40) {
                double ms = (System.nanoTime() - costFrom) / 1.0e6 / (frames - costFrames);
                System.gc();
                long heap = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory(), direct = 0L;
                for (java.lang.management.BufferPoolMXBean b : java.lang.management.ManagementFactory.getPlatformMXBeans(java.lang.management.BufferPoolMXBean.class)) {
                    direct += b.getMemoryUsed();
                }
                int all = 0;
                for (net.minecraft.entity.Entity e : client.world.getEntities()) {
                    all++;
                }
                Dreamrift.LOG.info(String.format(java.util.Locale.ROOT, "GALLERY cost %s: %.1f ms a frame, heap %d MB, buffers %d MB, %d entities, %s", cost, ms, heap >> 20, direct >> 20, all, client.worldRenderer.getChunksDebugString()));
                cost = null;
            }
            String want = DevBedShots.want;
            if (want == null) {
                ready = 0;
                since = 0;
                return;
            }
            // when there is nothing left to be laid out, and it has been so for a few frames (a machine that is slow has many ticks in one)
            // (a screen is looked at for itself: what lies behind it need not be done)
            if (frames == counted) {
                return;
            }
            counted = frames;
            if (!there(client) && drawn % 900 != 899) {
                ready = 0;
                since = 0;
                drawn++;
                return;
            }
            since++;
            ready = client.worldRenderer.isTerrainRenderComplete() || client.currentScreen != null ? ready + 1 : Math.max(0, ready - 1);
            // (where something changes all the time it never quite is; then so many frames have to do)
            if (ready >= 6 || since >= 30 || ++drawn % 900 == 0) {
                ScreenshotRecorder.saveScreenshot(client.runDirectory, want + ".png", client.getFramebuffer(), text -> { });
                Dreamrift.LOG.info("GALLERY shot " + want + " fps " + client.getCurrentFps());
                ready = 0;
                since = 0;
                DevBedShots.want = null;
            }
        });
    }

    private static void tab(net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen screen, net.minecraft.item.ItemGroup group) {
        try {
            for (java.lang.reflect.Method m : net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen.class.getDeclaredMethods()) {
                if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == net.minecraft.item.ItemGroup.class && m.getReturnType() == void.class) {
                    m.setAccessible(true);
                    m.invoke(screen, group);
                    return;
                }
            }
        } catch (ReflectiveOperationException e) {
            Dreamrift.LOG.error("GALLERY no tab", e);
        }
    }

    private static boolean open(net.minecraft.item.ItemGroup group) {
        for (java.lang.reflect.Field f : net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen.class.getDeclaredFields()) {
            if (f.getType() == net.minecraft.item.ItemGroup.class && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                try {
                    f.setAccessible(true);
                    return f.get(null) == group;
                } catch (ReflectiveOperationException e) {
                    return true;
                }
            }
        }
        return true;
    }

    /** Says which blocks of the mod have a hole in the picture on one of their faces and are drawn as if they had none: there one sees black. */
    private static void layers(MinecraftClient client) {
        net.minecraft.util.math.random.Random r = net.minecraft.util.math.random.Random.create(7L);
        int n = 0;
        for (net.minecraft.block.Block b : net.minecraft.registry.Registries.BLOCK) {
            net.minecraft.util.Identifier id = net.minecraft.registry.Registries.BLOCK.getId(b);
            if (!id.getNamespace().equals(Dreamrift.ID)) {
                continue;
            }
            n++;
            java.util.Set<String> found = new java.util.TreeSet<>();
            java.util.List<net.minecraft.block.BlockState> all = b.getStateManager().getStates();
            for (int i = 0; i < all.size(); i += Math.max(1, all.size() / 300)) {
                net.minecraft.block.BlockState s = all.get(i);
                if (s.getRenderType() != net.minecraft.block.BlockRenderType.MODEL || net.minecraft.client.render.RenderLayers.getBlockLayer(s) != net.minecraft.client.render.RenderLayer.getSolid()) {
                    continue;
                }
                net.minecraft.client.render.model.BakedModel m = client.getBlockRenderManager().getModel(s);
                java.util.List<net.minecraft.client.render.model.BakedQuad> quads = new java.util.ArrayList<>(m.getQuads(s, null, r));
                for (net.minecraft.util.math.Direction d : net.minecraft.util.math.Direction.values()) {
                    quads.addAll(m.getQuads(s, d, r));
                }
                for (net.minecraft.client.render.model.BakedQuad q : quads) {
                    net.minecraft.client.texture.Sprite p = q.getSprite();
                    int wide = p.getContents().getWidth(), high = p.getContents().getHeight();
                    float u0 = 9.0F, u1 = -9.0F, v0 = 9.0F, v1 = -9.0F;
                    for (int k = 0; k < 4; k++) {
                        float u = (Float.intBitsToFloat(q.getVertexData()[k * 8 + 4]) - p.getMinU()) / (p.getMaxU() - p.getMinU()), v = (Float.intBitsToFloat(q.getVertexData()[k * 8 + 5]) - p.getMinV()) / (p.getMaxV() - p.getMinV());
                        u0 = Math.min(u0, u);
                        u1 = Math.max(u1, u);
                        v0 = Math.min(v0, v);
                        v1 = Math.max(v1, v);
                    }
                    for (int x = Math.max(0, (int)(u0 * wide + 0.3F)); x < Math.min(wide, (int)Math.ceil(u1 * wide - 0.3F)); x++) {
                        for (int y = Math.max(0, (int)(v0 * high + 0.3F)); y < Math.min(high, (int)Math.ceil(v1 * high - 0.3F)); y++) {
                            if (p.getContents().isPixelTransparent(0, x, y)) {
                                found.add(p.getContents().getId().getPath());
                            }
                        }
                    }
                }
            }
            if (!found.isEmpty()) {
                Dreamrift.LOG.info("LAYERS " + id.getPath() + " " + found);
            }
        }
        Dreamrift.LOG.info("LAYERS looked at " + n + " blocks");
    }

    private static int flash = -1;

    private static void does(MinecraftClient client, String[] w) {
        switch (w[0]) {
            case "first" -> client.options.setPerspective(Perspective.FIRST_PERSON);
            case "back" -> client.options.setPerspective(Perspective.THIRD_PERSON_BACK);
            case "front" -> client.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
            case "hud" -> client.options.hudHidden = !Boolean.parseBoolean(w[1]);
            case "fov" -> client.options.getFov().setValue(Integer.parseInt(w[1]));
            case "sneak" -> client.options.sneakKey.setPressed(Boolean.parseBoolean(w[1]));
            case "use" -> client.options.useKey.setPressed(Boolean.parseBoolean(w[1]));
            case "forward" -> client.options.forwardKey.setPressed(Boolean.parseBoolean(w[1]));
            case "jump" -> client.options.jumpKey.setPressed(Boolean.parseBoolean(w[1]));
            case "left" -> client.options.leftKey.setPressed(Boolean.parseBoolean(w[1]));
            // one click, as a finger makes it
            case "click" -> net.minecraft.client.option.KeyBinding.onKeyPressed(net.minecraft.client.util.InputUtil.fromTranslationKey(client.options.useKey.getBoundKeyTranslationKey()));
            case "trace" -> trace = Integer.parseInt(w[1]);
            // the flash of a storm, held at that tick of it; -1: no more
            case "flash" -> flash = Integer.parseInt(w[1]);
            case "layers" -> layers(client);
            case "look" -> {
                client.player.setYaw(Float.parseFloat(w[1]));
                client.player.setPitch(Float.parseFloat(w[2]));
            }
            case "scale" -> {
                client.options.getGuiScale().setValue(Integer.parseInt(w[1]));
                client.onResolutionChanged();
            }
            case "lang" -> {
                client.options.language = w[1];
                client.getLanguageManager().setLanguage(w[1]);
                client.reloadResources();
            }
            case "album" -> {
                AlbumScreen s = new AlbumScreen(Hand.MAIN_HAND, Integer.parseInt(w[1]), w.length > 3 ? Integer.parseInt(w[3]) : 0);
                client.setScreen(s);
                s.show(w.length > 2 && w[2].equals("somebody") ? DevBedScenes.somebody(5) : DevBedScenes.landscape(), 5, 1);
                if (w.length > 3) {
                    s.open(com.windykindy49.dreamrift.bed.draw.AlbumItem.LEAVES);
                }
            }
            case "inventory" -> client.setScreen(new net.minecraft.client.gui.screen.ingame.InventoryScreen(client.player));
            case "close" -> client.setScreen(null);
            case "chat" -> client.setScreen(new net.minecraft.client.gui.screen.ChatScreen(""));
            case "quiet" -> client.inGameHud.getChatHud().clear(false);
            // the book, which the server has opened: a chapter and which two pages of it; or the list of a section
            case "page" -> {
                if (client.currentScreen instanceof com.windykindy49.dreamrift.client.book.BookScreen b) {
                    b.show(w[1], Integer.parseInt(w[2]));
                    Dreamrift.LOG.info("GALLERY book " + b.state());
                }
            }
            case "section" -> {
                if (client.currentScreen instanceof com.windykindy49.dreamrift.client.book.BookScreen b) {
                    b.showSection(w.length > 1 ? w[1] : null);
                }
            }
            case "creative" -> {
                client.setScreen(new net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen(client.player, client.player.networkHandler.getEnabledFeatures(), true));
                if (client.currentScreen instanceof net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen c) {
                    // (the tabs of mods lie on further pages, and a tab that is not on the page that shows cannot be opened)
                    for (int page = 0; page < 9 && !open(com.windykindy49.dreamrift.bed.item.BedItems.GROUP); page++) {
                        tab(c, com.windykindy49.dreamrift.bed.item.BedItems.GROUP);
                        if (!open(com.windykindy49.dreamrift.bed.item.BedItems.GROUP)) {
                            try {
                                c.getClass().getMethod("fabric_nextPage").invoke(c);
                            } catch (ReflectiveOperationException e) {
                                Dreamrift.LOG.error("GALLERY no further page", e);
                            }
                        }
                    }
                }
            }
            // the tab of the chapter, rolled down so far, 0 to 1
            case "scroll" -> {
                if (client.currentScreen instanceof net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen c) {
                    c.getScreenHandler().scrollItems(Float.parseFloat(w[1]));
                }
            }
            // client cost <what one calls it>
            case "cost" -> {
                cost = w[1];
                costFrom = System.nanoTime();
                costFrames = frames;
            }
            case "gamma" -> client.options.getGamma().setValue(Double.parseDouble(w[1]));
            default -> throw new IllegalArgumentException(w[0]);
        }
    }
}
