package com.windykindy49.dreamrift.hotel.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.Hotel;
import com.windykindy49.dreamrift.hotel.HotelBlocks;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelNet;
import com.windykindy49.dreamrift.hotel.HotelScreens;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.Things;
import com.windykindy49.dreamrift.hotel.block.Furniture;
import java.util.List;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.item.Item;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** The hotel on the side of the one who looks: what the house says is heard here, and everything that is drawn or sounds is set up. */
public final class HotelClient {
    private static Rain rain;

    private HotelClient() {
    }

    public static void init() {
        ears();
        HandledScreens.register(HotelScreens.DESK, HotelGui.DeskScreen::new);
        HandledScreens.register(HotelScreens.MACHINE, HotelGui.MachineScreen::new);
        HandledScreens.register(HotelScreens.LIFT, HotelGui.LiftScreen::new);
        HandledScreens.register(HotelScreens.CALL, HotelGui.CallScreen::new);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), HotelBlocks.CURTAIN, HotelBlocks.CHANDELIER, HotelBlocks.COAT_RACK, HotelBlocks.PLANT, HotelBlocks.CLOCK, HotelBlocks.LIFT_DIAL, HotelBlocks.HEARTH);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), HotelBlocks.DOORS.toArray(new Block[0]));
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getTranslucent(), HotelBlocks.RAIN_PANE, HotelBlocks.VOID_FLOOR, HotelBlocks.DROP, HotelBlocks.DRIZZLE);
        // and what is of the upper floors: leaves and panes, and everything that hangs there head down
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), HotelBlocks.SHEET, HotelBlocks.GARDEN_GLASS, HotelBlocks.IVY, HotelBlocks.BUD, HotelBlocks.FLAT, HotelBlocks.THROUGH_DOOR);
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), HotelBlocks.TURNED.values().toArray(new Block[0]));
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), HotelBlocks.FLOATING.values().toArray(new Block[0]));
        // of the floors above the sixtieth: coats, tassels, marble rails, glass, whatever lies about
        BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), HotelBlocks.COATS, HotelBlocks.CORD, HotelBlocks.RUBBLE, HotelBlocks.CRYSTAL, HotelBlocks.BALUSTRADE, HotelBlocks.GRAND_CLOCK);
        BlockEntityRendererFactories.register(HotelBlocks.DOOR_ENTITY, HotelBlockRenderers.Doors::new);
        BlockEntityRendererFactories.register(HotelBlocks.NUMBERED, HotelBlockRenderers.Plates::new);
        BlockEntityRendererFactories.register(HotelBlocks.HOOKS, HotelBlockRenderers.Hooks::new);
        BlockEntityRendererFactories.register(HotelBlocks.FACE, HotelBlockRenderers.Faces::new);
        HotelBlockRenderers.register();
        HotelRenderers.register();
        UpperRenderers.register();
        LateRenderers.register();
        LateParticles.register();
        HotelWorn.register();
        HotelSky.init();
        com.windykindy49.dreamrift.hotel.own.client.OwnClient.init();
        com.windykindy49.dreamrift.hotel.wing.client.WingClient.init();
        // the cloth of a thing in the pocket is that of the thing set down
        HotelItems.BLOCKS.forEach((block, item) -> {
            if (block.getDefaultState().contains(Furniture.COLOR)) {
                ModelPredicateProviderRegistry.register(item, Dreamrift.id("color"), (stack, world, entity, seed) -> Furniture.Coloured.color(stack).getId() / 16.0F);
            }
        });
        predicate(HotelItems.SIGN, "tidy", stack -> Things.Sign.tidy(stack) ? 1.0F : 0.0F);
        predicate(HotelItems.GUEST_CARD, "step", stack -> Things.GuestCard.step(stack) / 10.0F);
        // (how far a watch has been wound again is written on it, and only by the time of the world it is in)
        Things.PocketWatch.CLOCK = () -> MinecraftClient.getInstance().world;
        HudRenderCallback.EVENT.register(HotelEyes::render);
        com.windykindy49.dreamrift.client.seam.Seam.covers(HotelEyes::covers);
        com.windykindy49.dreamrift.client.sound.DreamAir.GUESTS.add(HotelPlaces::here);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            HotelEyes.tick(client);
            HotelSky.tick(client);
            rain(client);
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            HotelEyes.forget();
            UpperEyes.forget();
            LateEyes.forget();
        }));
        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return Dreamrift.id("hotel_papers");
            }

            @Override
            public void reload(ResourceManager manager) {
                Papers.forget();
            }
        });
    }

    private static void predicate(Item item, String name, java.util.function.ToDoubleFunction<net.minecraft.item.ItemStack> f) {
        ModelPredicateProviderRegistry.register(item, Dreamrift.id(name), (stack, world, entity, seed) -> (float)f.applyAsDouble(stack));
    }

    /** What the house tells its guests. */
    private static void ears() {
        ClientPlayNetworking.registerGlobalReceiver(HotelNet.WIPE, (client, handler, buf, sender) -> {
            int how = buf.readByte();
            boolean close = buf.readBoolean();
            client.execute(() -> HotelEyes.wipe(how, close));
        });
        ClientPlayNetworking.registerGlobalReceiver(HotelNet.TREMBLE, (client, handler, buf, sender) -> {
            int how = buf.readByte();
            client.execute(() -> HotelEyes.tremble(how));
        });
        ClientPlayNetworking.registerGlobalReceiver(HotelNet.STRUGGLE, (client, handler, buf, sender) -> {
            int done = buf.readByte();
            client.execute(() -> HotelEyes.struggle(done));
        });
        ClientPlayNetworking.registerGlobalReceiver(HotelNet.SKY, (client, handler, buf, sender) -> {
            int what = buf.readByte();
            client.execute(() -> HotelSky.tell(what));
        });
        ClientPlayNetworking.registerGlobalReceiver(HotelNet.PLACE, (client, handler, buf, sender) -> {
            String name = buf.readString();
            client.execute(() -> HotelPlaces.tell(name));
        });
        ClientPlayNetworking.registerGlobalReceiver(HotelNet.NUMBER, (client, handler, buf, sender) -> {
            BlockPos pos = buf.readBlockPos();
            String now = buf.readString();
            client.execute(() -> client.setScreen(new HotelGui.NumberScreen(pos, now)));
        });
        ClientPlayNetworking.registerGlobalReceiver(HotelNet.RULES, (client, handler, buf, sender) -> {
            List<String> rules = buf.readList(PacketByteBuf::readString);
            client.execute(() -> client.setScreen(new HotelGui.RulesScreen(rules)));
        });
        ClientPlayNetworking.registerGlobalReceiver(HotelNet.BOOK, (client, handler, buf, sender) -> {
            String own = buf.readString();
            List<HotelGui.Far> ever = buf.readList(HotelClient::far), night = buf.readList(HotelClient::far);
            List<HotelGui.Entry> entries = buf.readList(b -> new HotelGui.Entry(b.readString(), b.readVarInt(), b.readByte(), b.readVarLong(), b.readString()));
            client.execute(() -> client.setScreen(new HotelGui.LedgerScreen(own, ever, night, entries)));
        });
        ClientPlayNetworking.registerGlobalReceiver(HotelNet.FLIP, (client, handler, buf, sender) -> {
            boolean east = buf.readBoolean();
            float rise = buf.readFloat();
            client.execute(() -> UpperEyes.turn(east, rise));
        });
        ClientPlayNetworking.registerGlobalReceiver(HotelNet.TIME, (client, handler, buf, sender) -> {
            boolean back = buf.readBoolean();
            client.execute(() -> LateEyes.turns(back));
        });
        ClientPlayNetworking.registerGlobalReceiver(HotelNet.NOTE, (client, handler, buf, sender) -> {
            int words = buf.readByte();
            client.execute(() -> client.setScreen(new HotelGui.NoteScreen(words)));
        });
        ClientPlayNetworking.registerGlobalReceiver(HotelNet.FLOORS, (client, handler, buf, sender) -> {
            BlockPos panel = buf.readBlockPos();
            List<String> names = buf.readList(PacketByteBuf::readString);
            int here = buf.readVarInt();
            client.execute(() -> client.setScreen(new HotelGui.FloorsScreen(panel, names, here)));
        });
        ClientPlayNetworking.registerGlobalReceiver(HotelNet.WHOM, (client, handler, buf, sender) -> {
            BlockPos set = buf.readBlockPos();
            client.execute(() -> client.setScreen(HotelGui.NumberScreen.dial(set)));
        });
        ClientPlayNetworking.registerGlobalReceiver(HotelNet.BUTTONS, (client, handler, buf, sender) -> {
            String wanted = buf.readString();
            client.execute(() -> client.setScreen(new HotelGui.ButtonsScreen(wanted)));
        });
    }

    private static HotelGui.Far far(PacketByteBuf buf) {
        return new HotelGui.Far(buf.readVarInt(), buf.readString(), buf.readVarInt(), buf.readByte());
    }

    // ------------------------------------------------------------------------------------------------ rain on the panes

    /** Rain is heard at a window, and the nearer the window the more of it. */
    private static void rain(MinecraftClient client) {
        if (client.world == null || client.player == null || !Hotel.is(client.world) && !com.windykindy49.dreamrift.hotel.own.Own.is(client.world)) {
            return;
        }
        if (client.player.age % 10 != 0) {
            return;
        }
        boolean falls = HotelSky.kind() == HotelNet.RAIN || HotelSky.kind() == HotelNet.RISING;
        Vec3d at = falls ? pane(client) : null;
        if (at != null && (rain == null || rain.isDone())) {
            rain = new Rain(HotelSounds.RAIN);
            client.getSoundManager().play(rain);
        }
        if (rain != null) {
            rain.pane(at);
        }
    }

    /** The nearest pane of a window, or null if there is none about. */
    private static Vec3d pane(MinecraftClient client) {
        BlockPos here = client.player.getBlockPos();
        Vec3d best = null;
        double d = 1.0E9;
        for (BlockPos p : BlockPos.iterate(here.add(-9, -1, -9), here.add(9, 4, 9))) {
            if (client.world.getBlockState(p).isOf(HotelBlocks.RAIN_PANE)) {
                double q = p.getSquaredDistance(client.player.getPos());
                if (q < d) {
                    d = q;
                    best = p.toCenterPos();
                }
            }
        }
        return best;
    }

    private static final class Rain extends MovingSoundInstance {
        private Vec3d pane;
        private float want;

        Rain(SoundEvent sound) {
            super(sound, SoundCategory.AMBIENT, SoundInstance.createRandom());
            this.repeat = true;
            this.repeatDelay = 0;
            this.volume = 0.01F;
        }

        void pane(Vec3d at) {
            if (at != null) {
                this.pane = at;
            }
            this.want = at == null ? 0.0F : HotelSky.kind() == HotelNet.RISING ? 0.35F : 0.62F;
            this.pitch = HotelSky.kind() == HotelNet.RISING ? 0.72F : 1.0F;
        }

        @Override
        public boolean shouldAlwaysPlay() {
            return true;
        }

        @Override
        public void tick() {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.world == null || !Hotel.is(client.world) && !com.windykindy49.dreamrift.hotel.own.Own.is(client.world)) {
                this.want = 0.0F;
            }
            if (this.pane != null) {
                this.x = MathHelper.lerp(0.15, this.x == 0.0 ? this.pane.x : this.x, this.pane.x);
                this.y = MathHelper.lerp(0.15, this.y == 0.0 ? this.pane.y : this.y, this.pane.y);
                this.z = MathHelper.lerp(0.15, this.z == 0.0 ? this.pane.z : this.z, this.pane.z);
            }
            this.volume += (this.want - this.volume) * 0.06F;
            if (this.want <= 0.0F && this.volume < 0.02F) {
                this.setDone();
            }
        }
    }
}
