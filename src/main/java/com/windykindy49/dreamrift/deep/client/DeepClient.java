package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.BellPanel;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepConfig;
import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Memory;
import com.windykindy49.dreamrift.deep.client.model.AnchormanModel;
import com.windykindy49.dreamrift.deep.client.model.AnglerModel;
import com.windykindy49.dreamrift.deep.client.model.BellModel;
import com.windykindy49.dreamrift.deep.client.model.BundleModel;
import com.windykindy49.dreamrift.deep.client.model.DiverModel;
import com.windykindy49.dreamrift.deep.client.model.FallenWhaleModel;
import com.windykindy49.dreamrift.deep.client.model.FerrywomanModel;
import com.windykindy49.dreamrift.deep.client.model.GoldfishModel;
import com.windykindy49.dreamrift.deep.client.model.InsomniaModel;
import com.windykindy49.dreamrift.deep.client.model.LampJellyModel;
import com.windykindy49.dreamrift.deep.client.model.PassingModel;
import com.windykindy49.dreamrift.deep.client.model.SmallModels;
import com.windykindy49.dreamrift.deep.client.model.StatueModels;
import com.windykindy49.dreamrift.deep.client.model.SuitModel;
import com.windykindy49.dreamrift.deep.client.model.SwingModel;
import com.windykindy49.dreamrift.deep.client.model.TailorFishModel;
import com.windykindy49.dreamrift.deep.client.model.ThrownModels;
import com.windykindy49.dreamrift.deep.client.model.TrainModel;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.item.DeepItems;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import com.windykindy49.dreamrift.deep.wakeful.Named;
import com.windykindy49.dreamrift.deep.wakeful.Wake;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

/** What the game of a diver knows of the deep, as its server last told: how much is remembered, what has been forgotten, whose ocean it is. All that is shown of it goes by this. */
public final class DeepClient {
    public static int memory = 100, most = 100, bits, deeds, parts, stolen = -1, oceanX;
    /** The name of what one holds has just gone, or come back. */
    public static boolean renamed;
    public static boolean wayUsed;
    public static long seed;
    public static final int[] BUOYS = new int[Deep.LAYERS];
    /** Which chapters of the log have holes in them, and how big. */
    public static final Map<String, Integer> HOLES = new HashMap<>();
    /** How far each thing has gone, 0 to 1: names, numbers, colours, faces, oneself, the way. They go slowly and come back a little faster. */
    private static final float[] GONE = new float[6], BEFORE = new float[6];
    /** Ticks since the last of it went, 0 while there is some: the view turns over. */
    public static int turning;
    /** The haze one goes over into and comes out of: counts down. */
    public static int veil;
    public static final int VEIL_CLOSES = 14, VEIL_HELD = 58, VEIL_OPENS = 36;
    public static boolean veilWater;
    /** How deep the eye is, in blocks under the surface; and how deep the light about it is of, which follows slowly after a leap. */
    public static float depth;
    public static int age;
    public static KeyBinding wayKey;
    /** For pictures: shows what is forgotten as if these bits had gone, whatever the server says; -1 for not at all. */
    public static int pretend = -1;

    private DeepClient() {
    }

    // ---- what others ask
    public static boolean here() {
        return Deep.is(MinecraftClient.getInstance().world);
    }

    public static float delta() {
        return MinecraftClient.getInstance().getTickDelta();
    }

    /** How far one of the things of memory has gone from the screen: 0 not at all, 1 altogether. {@code what} is one of the bits of {@link Memory}. */
    public static float gone(int what) {
        int i = Integer.numberOfTrailingZeros(what);
        return MathHelper.lerp(delta(), BEFORE[i], GONE[i]);
    }

    private static boolean allowed(int i) {
        return switch (i) {
            case 0 -> DeepConfig.names;
            case 1 -> DeepConfig.numbers;
            case 2 -> DeepConfig.colours;
            case 3 -> DeepConfig.faces;
            case 4 -> DeepConfig.self;
            default -> DeepConfig.turning;
        };
    }

    public static boolean gift(int layer) {
        return (deeds >> layer & 1) != 0;
    }

    /** Whether the gift of the Twilight is at work where one is: in every dream, and only there. In the deep itself it is reckoned with elsewhere. */
    public static boolean sharp() {
        net.minecraft.client.world.ClientWorld world = MinecraftClient.getInstance().world;
        return gift(0) && world != null && world.getRegistryKey().getValue().getNamespace().equals(Dreamrift.ID) && !Deep.is(world);
    }

    public static BellEntity bell() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player != null && client.player.getVehicle() instanceof BellEntity bell ? bell : null;
    }

    /** Whether the eye is out in the water: not over it, nor in a bell or under a dome. */
    public static boolean inWater() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || !here() || bell() != null) {
            return false;
        }
        BlockPos at = client.gameRenderer.getCamera().getBlockPos();
        return at.getY() < Deep.SURFACE && !com.windykindy49.dreamrift.deep.White.airy(client.gameRenderer.getCamera().getPos().y) && client.world.getBlockState(at).isOf(Blocks.AIR);
    }

    /** Whether this is the thing whose name the letters have eaten. */
    public static boolean stolen(ItemStack stack) {
        MinecraftClient client = MinecraftClient.getInstance();
        return stolen >= 0 && here() && client.player != null && !stack.isEmpty() && stolen < client.player.getInventory().size() && client.player.getInventory().getStack(stolen) == stack;
    }

    // ---- the start
    public static void init() {
        DeepConfig.load();
        // (whoever is carried off behind the haze sees the haze, not the last picture)
        com.windykindy49.dreamrift.client.seam.Seam.covers(() -> veil > 0);
        EntityModelLayerRegistry.registerModelLayer(BellModel.LAYER, BellModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(FerrywomanModel.LAYER, FerrywomanModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(LampJellyModel.LAYER, LampJellyModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(TailorFishModel.LAYER, TailorFishModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(DiverModel.LAYER, DiverModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(BundleModel.LAYER, BundleModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(SuitModel.LAYER, SuitModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(FallenWhaleModel.LAYER, FallenWhaleModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(FallenWhaleModel.GARDEN, FallenWhaleModel::garden);
        EntityModelLayerRegistry.registerModelLayer(AnchormanModel.LAYER, AnchormanModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(ThrownModels.HOOK, ThrownModels.Hook::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(ThrownModels.HARPOON, ThrownModels.Harpoon::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(AnglerModel.LAYER, AnglerModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(PassingModel.LAYER, PassingModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(GoldfishModel.LAYER, GoldfishModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(SwingModel.LAYER, SwingModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(InsomniaModel.LAYER, InsomniaModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(TrainModel.LAYER, TrainModel::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(SmallModels.THOUGHT, SmallModels.Thought::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(SmallModels.TEAR, SmallModels.Tear::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(StatueModels.GIRL, StatueModels.Girl::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(StatueModels.FISHER, StatueModels.Fisher::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(StatueModels.WOMAN, StatueModels.Woman::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(StatueModels.LAMPLIGHTER, StatueModels.Lamplighter::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(StatueModels.POSTMAN, StatueModels.Postman::texturedModelData);
        EntityModelLayerRegistry.registerModelLayer(StatueModels.KITE, StatueModels.Kite::texturedModelData);
        EntityRendererRegistry.register(DeepThings.STATUE, BottomRenderers.Statue::new);
        EntityRendererRegistry.register(DeepThings.TRAIN, BottomRenderers.Train::new);
        EntityRendererRegistry.register(DeepThings.THOUGHT, BottomRenderers.Thought::new);
        EntityRendererRegistry.register(DeepThings.TEAR, BottomRenderers.Tear::new);
        EntityRendererRegistry.register(DeepThings.INSOMNIA, InsomniaRenderer::new);
        EntityRendererRegistry.register(DeepThings.LID, LidRenderer::new);
        EntityRendererRegistry.register(DeepThings.WITHIN, WithinRenderer::new);
        EntityRendererRegistry.register(DeepThings.ANGLER, SilenceRenderers.Angler::new);
        EntityRendererRegistry.register(DeepThings.PASSING, SilenceRenderers.Passing::new);
        EntityRendererRegistry.register(DeepThings.SPARK, SilenceRenderers.Spark::new);
        EntityRendererRegistry.register(DeepThings.GOLDFISH, SilenceRenderers.Goldfish::new);
        EntityRendererRegistry.register(DeepThings.SILENCE, net.minecraft.client.render.entity.FlyingItemEntityRenderer::new);
        EntityRendererRegistry.register(DeepThings.ANCHORMAN, AnchorRenderers.Crab::new);
        EntityRendererRegistry.register(DeepThings.HOOK, AnchorRenderers::hook);
        EntityRendererRegistry.register(DeepThings.HARPOON, AnchorRenderers::harpoon);
        EntityRendererRegistry.register(DeepThings.LOOSE_DREAM, AnchorRenderers.Loose::new);
        EntityRendererRegistry.register(DeepThings.BELL, BellRenderer::new);
        EntityRendererRegistry.register(DeepThings.FERRYWOMAN, DeepRenderers.Ferrywoman::new);
        EntityRendererRegistry.register(DeepThings.LAMP_JELLY, DeepRenderers.Jelly::new);
        EntityRendererRegistry.register(DeepThings.LETTERS, LettersRenderer::new);
        EntityRendererRegistry.register(DeepThings.DIVER, DeepRenderers.Diver::new);
        EntityRendererRegistry.register(DeepThings.TAILOR_FISH, DeepRenderers.Tailor::new);
        EntityRendererRegistry.register(DeepThings.WHALE, DeepRenderers.Whale::new);
        EntityRendererRegistry.register(DeepThings.BUNDLE, DeepRenderers.Bundle::new);
        net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(DeepThings.HOLDER, PhotoRenderers.Held::new);
        net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(DeepThings.RUNG, BottomRenderers.Rung::new);
        PhotoRenderers.init();
        DeepRenderers.suit();
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getTranslucent(), DeepThings.FILM, DeepThings.GLASS, DeepThings.PORTHOLE, DeepThings.WINDOW, DeepThings.DREAM);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getTranslucent(), DeepThings.PAPER_ICE);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutoutMipped(), DeepThings.PAPER_LEAVES);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), DeepThings.ENVELOPE, DeepThings.MAILBOX, DeepThings.LULLABY_BELL, DeepThings.FOLDED);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), DeepThings.TETHER, DeepThings.ANCHOR, DeepThings.LEDGER, DeepThings.PHONE);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), DeepThings.GRASS, DeepThings.RIBBON, DeepThings.CLAM, DeepThings.LOST, DeepThings.PIPE, DeepThings.CHAIN, DeepThings.HATCH, DeepThings.LAMP, DeepThings.SETTING,
            DeepThings.BUOY, DeepThings.DOME_HEART, DeepThings.PHOTO_TABLE, DeepThings.FRAME, DeepThings.FIGUREHEAD, DeepThings.SHIP_BELL, DeepThings.TALL_CLOCK, DeepThings.SHIP_WHEEL, DeepThings.PIANO);
        HandledScreens.register(BellPanel.TYPE, BellScreen::new);
        HandledScreens.register(com.windykindy49.dreamrift.deep.wakeful.PearlPanel.TYPE, PearlScreen::new);
        net.minecraft.client.render.block.entity.BlockEntityRendererFactories.register(DeepThings.SHELL_ON_FOOT, PearlOnTable::new);
        DeepSky.init();
        DeepParticles.init();
        DeepHud.init();
        HeldModels.init();
        PearlScreen.register();
        Forgetting.init();
        com.windykindy49.dreamrift.deep.block.DeepBlocks.Piano.near = Shifting::piano;
        com.windykindy49.dreamrift.client.sound.DreamAir.GUESTS.add(DeepPlaces::here);
        wayKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.dreamrift.deep_way", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_J, "key.categories.dreamrift"));
        receive();
        ClientTickEvents.END_CLIENT_TICK.register(DeepClient::tick);
    }

    private static void receive() {
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.VEIL, (client, handler, buf, sender) -> {
            boolean water = buf.readBoolean();
            client.execute(() -> veil(water));
        });
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.STATE, (client, handler, buf, sender) -> {
            buf.readBoolean();
            int m = buf.readVarInt(), all = buf.readVarInt(), b = buf.readVarInt(), d = buf.readVarInt(), p = buf.readVarInt(), s = buf.readVarInt() - 1;
            boolean used = buf.readBoolean();
            int[] at = new int[Deep.LAYERS];
            for (int i = 0; i < at.length; i++) {
                at[i] = buf.readVarInt();
            }
            Map<String, Integer> holes = new HashMap<>();
            for (int n = buf.readVarInt(); n > 0; n--) {
                holes.put(buf.readString(), buf.readVarInt());
            }
            int x = buf.readVarInt();
            long from = buf.readLong();
            client.execute(() -> {
                memory = m;
                most = Math.max(1, all);
                bits = b;
                deeds = d;
                parts = p;
                renamed |= s != stolen && client.player != null && (s < 0 ? stolen : s) == client.player.getInventory().selectedSlot;
                stolen = s;
                wayUsed = used;
                System.arraycopy(at, 0, BUOYS, 0, at.length);
                HOLES.clear();
                HOLES.putAll(holes);
                oceanX = x;
                seed = from;
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.LEDGER, (client, handler, buf, sender) -> {
            String owner = buf.readString();
            boolean moored = buf.readBoolean();
            client.execute(() -> client.setScreen(new LedgerScreen(owner, moored)));
        });
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.THINGS, (client, handler, buf, sender) -> PearlScreen.told(buf));
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.STIR, (client, handler, buf, sender) -> {
            Hand hand = buf.readBoolean() ? Hand.MAIN_HAND : Hand.OFF_HAND;
            client.execute(() -> {
                // as if it had just been taken in hand: it dips, comes up again, and says what it is called
                client.gameRenderer.firstPersonRenderer.resetEquipProgress(hand);
                renamed |= hand == Hand.MAIN_HAND;
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.HUSH, (client, handler, buf, sender) -> {
            Vec3d at = new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble());
            int reach = buf.readVarInt(), ticks = buf.readVarInt();
            client.execute(() -> Hush.broken(at, reach, ticks));
        });
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.GOLDFISH, (client, handler, buf, sender) -> {
            int id = buf.readVarInt(), left = buf.readVarInt();
            client.execute(() -> client.setScreen(new GoldfishScreen(id, left)));
        });
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.SLEEPERS, (client, handler, buf, sender) -> {
            java.util.List<WithinRenderer.Asleep> all = new java.util.ArrayList<>();
            for (int n = buf.readVarInt(); n > 0; n--) {
                all.add(new WithinRenderer.Asleep(buf.readUuid(), buf.readString()));
            }
            client.execute(() -> WithinRenderer.asleep = all);
        });
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.WARM, (client, handler, buf, sender) -> {
            int ticks = buf.readVarInt();
            client.execute(() -> Warm.blows(ticks));
        });
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.MOON, (client, handler, buf, sender) -> {
            int phase = buf.readVarInt();
            long until = buf.readVarLong();
            client.execute(() -> {
                com.windykindy49.dreamrift.deep.vigil.Murmur.shownPhase = phase;
                com.windykindy49.dreamrift.deep.vigil.Murmur.shownUntil = until;
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.TIN, (client, handler, buf, sender) -> client.execute(() -> client.setScreen(new TinScreen())));
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.KEPT, (client, handler, buf, sender) -> {
            java.util.List<ItemStack> among = new java.util.ArrayList<>();
            for (int n = buf.readVarInt(); n > 0; n--) {
                among.add(buf.readItemStack());
            }
            client.execute(() -> KeptScreen.ask(among));
        });
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.TURN, (client, handler, buf, sender) -> client.execute(() -> turning = 1));
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.FERRY, (client, handler, buf, sender) -> {
            int id = buf.readVarInt(), p = buf.readVarInt(), d = buf.readVarInt();
            client.execute(() -> {
                parts = p;
                deeds = d;
                if (client.currentScreen instanceof FerryScreen screen) {
                    screen.told();
                } else {
                    client.setScreen(new FerryScreen(id));
                }
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.EXPOSE, (client, handler, buf, sender) -> {
            int number = buf.readVarInt();
            Vec3d who = buf.readBoolean() ? new Vec3d(buf.readDouble(), buf.readDouble(), buf.readDouble()) : null;
            client.execute(() -> PhotoLab.expose(number, who));
        });
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.PICTURE, (client, handler, buf, sender) -> {
            int id = buf.readVarInt();
            byte[] picture = buf.readByteArray(com.windykindy49.dreamrift.deep.Photos.BYTES);
            client.execute(() -> PhotoLab.come(id, picture));
        });
        ClientPlayNetworking.registerGlobalReceiver(DeepNet.OPEN, (client, handler, buf, sender) -> {
            int what = buf.readVarInt();
            Hand hand = buf.readBoolean() ? Hand.MAIN_HAND : Hand.OFF_HAND;
            client.execute(() -> {
                if (client.player == null) {
                    return;
                }
                ItemStack stack = client.player.getStackInHand(hand);
                switch (what) {
                    case DeepItems.OPEN_PHOTO -> client.setScreen(new PaperScreens.Picture(stack));
                    case DeepItems.OPEN_ALBUM -> client.setScreen(new PaperScreens.Album(hand));
                    case DeepItems.OPEN_LETTER -> client.setScreen(new PaperScreens.Letter(stack));
                    case DeepItems.OPEN_ADDRESSED -> client.setScreen(new AddressedScreen(stack));
                    default -> client.setScreen(new PaperScreens.Name(hand, stack));
                }
            });
        });
    }

    /** The haze closes, and opens again once there is something behind it. */
    public static void veil(boolean water) {
        if (veil <= VEIL_OPENS) {
            MinecraftClient.getInstance().getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.ambient(DeepSounds.VEIL, 1.0F, 0.6F));
        }
        veil = veil > VEIL_OPENS ? Math.max(veil, VEIL_HELD) : VEIL_HELD + VEIL_CLOSES;
        veilWater = water;
        turning = 0;
    }

    /** One press of what is at hand in the bell. */
    public static void use() {
        inBell(DeepNet.USE);
    }

    static void inBell(int what) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeVarInt(what);
        ClientPlayNetworking.send(DeepNet.BELL, buf);
    }

    private static boolean pressed, fired, leapt, again, wasGround;

    private static void tick(MinecraftClient client) {
        PhotoLab.tick(client);
        DeepTint.tick(client);
        boolean here = client.player != null && here();
        KeptScreen.tick(client);
        if (client.player == null || client.world == null) {
            com.windykindy49.dreamrift.deep.vigil.Murmur.shownPhase = -1;
            veil = 0;
            turning = 0;
            bits = 0;
            stolen = -1;
            Hush.leave();
        }
        if (client.isPaused()) {
            return;
        }
        age++;
        if (client.player != null && client.world != null) {
            DeepSky.tick(client, here);
            Hush.tick(client);
            Warm.tick(client);
            Sight.tick(client);
        }
        // the haze waits for the world on the other side of it: it does not open on a place that is not there yet
        if (veil > 0) {
            boolean loading = client.currentScreen instanceof net.minecraft.client.gui.screen.DownloadingTerrainScreen;
            veil = loading ? VEIL_OPENS + 2 : veil - 1;
        }
        for (int i = 0; i < GONE.length; i++) {
            BEFORE[i] = GONE[i];
            boolean lost = here && allowed(i) && ((pretend >= 0 ? pretend : bits) >> i & 1) != 0;
            GONE[i] = MathHelper.clamp(GONE[i] + (lost ? 0.011F : -0.03F), 0.0F, 1.0F);
        }
        // whoever flies on wings that remember beats them with the key one jumps with
        boolean leaps = client.options.jumpKey.isPressed() && client.currentScreen == null;
        if (leaps && !leapt && client.player != null && client.player.isFallFlying()
            && com.windykindy49.dreamrift.deep.wakeful.Wake.has(client.player, client.player.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST), "wingbeat")) {
            ClientPlayNetworking.send(DeepNet.WINGS, PacketByteBufs.create());
        }
        if (client.player != null && client.world != null) {
            ClientPlayerEntity p = client.player;
            boolean ground = p.isOnGround() || p.isTouchingWater() || p.isInLava() || p.isClimbing() || p.hasVehicle();
            if (leaps && !leapt && p.isOnGround() && p.isSneaking() && Named.is(p, p.getEquippedStack(net.minecraft.entity.EquipmentSlot.CHEST), Wake.Kind.ELYTRA)) {
                ClientPlayNetworking.send(DeepNet.WINGS, PacketByteBufs.create());
            } else if (leaps && !leapt && !ground && !again && !wasGround && !p.isFallFlying() && !p.getAbilities().allowFlying && !p.isSpectator() && Named.is(p, p.getEquippedStack(net.minecraft.entity.EquipmentSlot.LEGS), Wake.Kind.LEGS)) {
                // once more, from nothing: as high as from the ground, and a little farther the way one goes
                again = true;
                Vec3d v = p.getVelocity(), look = Vec3d.fromPolar(0.0F, p.getYaw());
                double on = p.isSprinting() ? 0.16 : 0.0;
                p.setVelocity(v.x + look.x * on, 0.46 + p.getJumpBoostVelocityModifier(), v.z + look.z * on);
                p.fallDistance = 0.0F;
                ClientPlayNetworking.send(DeepNet.LEAP, PacketByteBufs.create());
            }
            again &= !ground;
            wasGround = ground;
        }
        leapt = leaps;
        // the way out can be called to mind in any dream, not only down here
        while (wayKey.wasPressed()) {
            if (gift(1)) {
                ClientPlayNetworking.send(DeepNet.WAY, PacketByteBufs.create());
            }
        }
        if (!here) {
            turning = 0;
            Shifting.forget();
            Sparks.leave();
            Glows.leave();
            DeepLoops.stop();
            return;
        }
        if (turning > 0 && ++turning == 58) {
            // the last of it: one wakes out of the haze
            veil = VEIL_HELD;
            veilWater = true;
        }
        float now = (float)(Deep.SURFACE - client.gameRenderer.getCamera().getPos().y);
        Bottom.tick(client);
        depth = Math.abs(now - depth) > 24.0F ? now : depth + (now - depth) * 0.2F;
        DeepLoops.tick(client);
        Shifting.tick(client);
        Sparks.tick(client);
        Glows.tick(client);
        DeepParticles.tick(client);
        // in the bell the button that uses things uses what the bell has
        BellEntity bell = bell();
        boolean down = client.options.useKey.isPressed() && client.currentScreen == null;
        if (bell != null && down && !pressed) {
            ItemStack held = client.player.getMainHandStack();
            if (!(held.getItem() instanceof DeepItems.Camera) && !(held.getItem() instanceof DeepItems.Photo) && !(held.getItem() instanceof DeepItems.Album) && !(held.getItem() instanceof DeepItems.Letter)
                && !held.isFood()) {
                use();
                client.player.swingHand(Hand.MAIN_HAND);
            }
        }
        pressed = down;
        boolean fires = client.options.attackKey.isPressed() && client.currentScreen == null;
        if (bell != null && fires && !fired && bell.has(com.windykindy49.dreamrift.deep.Diver.HARPOON)) {
            inBell(DeepNet.FIRE);
            client.player.swingHand(Hand.MAIN_HAND);
        }
        fired = fires;
    }

    /** How the haze stands: 0 open, 1 shut. */
    public static float veiled(float delta) {
        float v = veil - delta;
        if (veil <= 0 || v <= 0.0F) {
            return 0.0F;
        }
        float t = v > VEIL_HELD ? 1.0F - (v - VEIL_HELD) / VEIL_CLOSES : v > VEIL_OPENS ? 1.0F : v / VEIL_OPENS;
        t = MathHelper.clamp(t, 0.0F, 1.0F);
        return t * t * (3.0F - 2.0F * t);
    }

    /** How far the view has turned over, in degrees. */
    public static float turned(float delta) {
        if (turning <= 0 || !DeepConfig.turning) {
            return 0.0F;
        }
        float t = MathHelper.clamp((turning + delta) / 58.0F, 0.0F, 1.0F);
        return 180.0F * t * t * (3.0F - 2.0F * t);
    }

    /** He turns his head, and with it all there is leans over, before the haze closes on it; in degrees. */
    public static float leans(float delta) {
        com.windykindy49.dreamrift.deep.entity.InsomniaEntity she = DeepHud.she();
        if (she == null || !DeepConfig.turning || she.state() != com.windykindy49.dreamrift.deep.vigil.Rig.STARTLED || she.getX() - oceanX > 520.0) {
            return 0.0F;
        }
        float t = MathHelper.clamp((she.since() + delta - 14.0F) / 50.0F, 0.0F, 1.0F);
        return 42.0F * t * t;
    }

    public static net.minecraft.util.Identifier picture(String name) {
        return Dreamrift.id("textures/" + name + ".png");
    }

    /** The entity one looks after with one's eyes, if there is one. */
    static Entity eye() {
        return MinecraftClient.getInstance().getCameraEntity();
    }
}
