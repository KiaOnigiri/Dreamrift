package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.waking.WakingNet;
import com.windykindy49.dreamrift.waking.WakingThings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

/** What the game of a dreamer knows of a false morning: what is wrong with it, as far as it is this game that has to show it, and nothing it would say aloud. */
public final class WakingClient {
    /** One thing that is wrong, as it was told: with places in the coordinates of the dream, and whom it is about. */
    public static final class Shown {
        public final String id;
        public final NbtCompound told;
        public final List<BlockPos> at = new ArrayList<>();
        public final Set<Integer> whom = new HashSet<>();
        public boolean noticed;

        Shown(String id, NbtCompound told, int shift, int[] whom) {
            this.id = id;
            this.told = told;
            for (long p : told.getLongArray("at")) {
                this.at.add(BlockPos.fromLong(p).add(shift, 0, 0));
            }
            for (int w : whom) {
                this.whom.add(w);
            }
        }
    }

    private static Map<String, Shown> odd = Map.of();
    /** Which of the false mornings one is in, 0 for none; and what else is known of it. */
    public static int kind;
    public static int shift;
    public static NbtCompound scene = new NbtCompound();
    /** What the clouds had come to when it began: there they stay. */
    public static int cloudsAt;
    /** Whether the chapter is open to the one who plays, whether they sleep, what they have learnt, how many moments they have left. */
    public static boolean open, asleep;
    public static Set<String> learnt = Set.of();
    public static int left;
    /** For whoever stages pictures: this is wrong, wherever one is. */
    public static KeyBinding lucidKey;

    private WakingClient() {
    }

    /** What is wrong in this way, or null. */
    public static Shown odd(String id) {
        return kind == 0 ? null : odd.get(id);
    }

    public static boolean has(String id) {
        return odd(id) != null;
    }

    public static boolean isAbout(String id, Entity e) {
        Shown s = odd(id);
        return s != null && s.whom.contains(e.getId());
    }

    /** One is in a dream, awake enough to know of the chapter: the five checks tell the truth. */
    public static boolean dreamt() {
        return open && asleep;
    }

    public static void init() {
        lucidKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.dreamrift.lucid", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.dreamrift"));
        WakingOptions.load();
        ClientPlayNetworking.registerGlobalReceiver(WakingNet.SEAMS, (client, handler, buf, sender) -> client.execute(() -> HeldFrame.take(true)));
        ClientPlayNetworking.registerGlobalReceiver(WakingNet.SCENE, (client, handler, buf, sender) -> {
            NbtCompound more = buf.readNbt();
            client.execute(() -> scene(more == null ? new NbtCompound() : more));
        });
        ClientPlayNetworking.registerGlobalReceiver(WakingNet.BLINK, (client, handler, buf, sender) -> {
            int shut = buf.readVarInt();
            client.execute(() -> Blink.begin(shut));
        });
        ClientPlayNetworking.registerGlobalReceiver(WakingNet.OVER, (client, handler, buf, sender) -> client.execute(WakingClient::over));
        ClientPlayNetworking.registerGlobalReceiver(WakingNet.MORNING, (client, handler, buf, sender) -> {
            int k = buf.readVarInt(), by = buf.readInt();
            Map<String, Shown> all = new HashMap<>();
            for (int n = buf.readVarInt(); n > 0; n--) {
                String id = buf.readString();
                NbtCompound told = buf.readNbt();
                all.put(id, new Shown(id, told == null ? new NbtCompound() : told, by, buf.readIntArray()));
            }
            NbtCompound more = buf.readNbt();
            client.execute(() -> begin(client, k, by, all, more == null ? new NbtCompound() : more));
        });
        ClientPlayNetworking.registerGlobalReceiver(WakingNet.STITCH, (client, handler, buf, sender) -> {
            int n = buf.readVarInt();
            List<Box> boxes = new ArrayList<>();
            for (int i = buf.readVarInt(); i > 0; i--) {
                boxes.add(new Box(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readDouble()));
            }
            int[] ids = buf.readIntArray();
            Vec3d sky = buf.readBoolean() ? new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble()) : null;
            client.execute(() -> Stitches.show(client, n, boxes, ids, sky));
        });
        ClientPlayNetworking.registerGlobalReceiver(WakingNet.STATE, (client, handler, buf, sender) -> {
            boolean o = buf.readBoolean(), a = buf.readBoolean();
            Set<String> known = new HashSet<>(buf.readCollection(ArrayList::new, PacketByteBuf::readString));
            int l = buf.readVarInt();
            boolean s = buf.readBoolean();
            client.execute(() -> {
                com.windykindy49.dreamrift.waking.Waking.stands = s;
                open = o;
                asleep = a;
                learnt = known;
                left = l;
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(WakingNet.LUCID, LucidView::receive);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            over();
            com.windykindy49.dreamrift.waking.Waking.stands = false;
            open = false;
            asleep = false;
            HeldFrame.drop();
            HeldFrame.opens();
            Blink.drop();
            LucidView.drop();
            BeastView.drop();
            TalkScreen.drop();
        }));
        ClientTickEvents.END_CLIENT_TICK.register(WakingClient::tick);
        com.windykindy49.dreamrift.client.sound.DreamAir.GUESTS.add(WakingPlaces::of);
        ParticleFactoryRegistry.getInstance().register(WakingThings.STITCH_PARTICLE, sprites -> new Stitches.Factory(sprites));
        ParticleFactoryRegistry.getInstance().register(WakingThings.LEAF_PARTICLE, sprites -> new RisingLeaf.Factory(sprites));
        ParticleFactoryRegistry.getInstance().register(WakingThings.STEAM_PARTICLE, sprites -> new Steam.Factory(sprites));
        EntityRendererRegistry.register(WakingThings.COIN_ENTITY, CoinRenderer::new);
        EntityRendererRegistry.register(WakingThings.SEAT, net.minecraft.client.render.entity.EmptyEntityRenderer::new);
        EntityRendererRegistry.register(WakingThings.DOUBLE, DoubleRenderer::new);
        EntityRendererRegistry.register(WakingThings.FACE_ENTITY, net.minecraft.client.render.entity.FlyingItemEntityRenderer::new);
        net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry.registerDimensionEffects(com.windykindy49.dreamrift.Dreamrift.id("waking"), new WakingEffects());
        BeastView.init();
        NoteScreen.listen();
        TalkScreen.listen();
        Blink.init();
        Decals.init();
        LucidView.init();
        DreamClock.init();
    }

    private static void begin(MinecraftClient client, int k, int by, Map<String, Shown> all, NbtCompound more) {
        if (k != 0 && kind == k && shift == by) {
            // told once more of the same morning: some of those it is about had not come yet
            all.forEach((id, s) -> s.noticed = odd.containsKey(id) && odd.get(id).noticed);
            odd = all;
            scene(more);
            return;
        }
        kind = k;
        shift = by;
        odd = all;
        scene(more);
        cloudsAt = client.world == null ? 0 : (int)(client.world.getTime() % 100000L);
        asleep = true;
        Senses.begin();
        Reading.forget();
    }

    private static void scene(NbtCompound more) {
        scene = more;
        Set<BlockPos> held = new HashSet<>();
        for (long p : more.getLongArray("held")) {
            held.add(BlockPos.fromLong(p));
        }
        com.windykindy49.dreamrift.waking.Waking.held = held;
        Canvases.scene(more);
    }

    private static void over() {
        kind = 0;
        odd = Map.of();
        scene(new NbtCompound());
        asleep = false;
        Senses.begin();
        Reading.forget();
    }

    /** For whoever stages pictures without a server's word: so much is wrong now. */
    public static void stage(MinecraftClient client, int k, Map<String, NbtCompound> what, Map<String, int[]> whom) {
        Map<String, Shown> all = new HashMap<>();
        what.forEach((id, told) -> all.put(id, new Shown(id, told, 0, whom.getOrDefault(id, new int[0]))));
        begin(client, k, 0, all, new NbtCompound());
    }

    /** One has noticed something that only one's own game could know of. */
    static void saw(String id) {
        Shown s = odd(id);
        if (s != null && !s.noticed) {
            s.noticed = true;
            send(WakingNet.SAW, id);
        }
    }

    /** One has made one of the five checks on purpose. */
    static void checked(String id) {
        if (dreamt() && !learnt.contains(id)) {
            send(WakingNet.CHECK, id);
        }
    }

    private static void send(Identifier packet, String word) {
        if (ClientPlayNetworking.canSend(packet)) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeString(word);
            ClientPlayNetworking.send(packet, buf);
        }
    }

    private static void tick(MinecraftClient client) {
        HeldFrame.tick(client);
        Blink.tick(client);
        if (client.world == null || client.player == null) {
            return;
        }
        if (HeldFrame.opens() && ClientPlayNetworking.canSend(WakingNet.OPENS)) {
            ClientPlayNetworking.send(WakingNet.OPENS, PacketByteBufs.empty());
        }
        while (lucidKey.wasPressed()) {
            if (open && ClientPlayNetworking.canSend(WakingNet.ASK_LUCID)) {
                ClientPlayNetworking.send(WakingNet.ASK_LUCID, PacketByteBufs.empty());
            }
        }
        LucidView.tick(client);
        if (client.isPaused()) {
            return;
        }
        BeastView.tick(client);
        TalkScreen.tick(client);
        Senses.tick(client);
        Hands.tick(client);
        Reading.tick(client);
        DreamClock.tick(client);
        Decals.tick(client);
        WakingEffects.tick(client);
    }

    static void sound(net.minecraft.sound.SoundEvent sound, float volume, float pitch) {
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(sound, pitch, volume));
    }
}
