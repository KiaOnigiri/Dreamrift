package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.BedNet;
import com.windykindy49.dreamrift.bed.block.BedBlocks;
import com.windykindy49.dreamrift.bed.block.BedThings;
import com.windykindy49.dreamrift.bed.block.Fort;
import com.windykindy49.dreamrift.bed.draw.DrawNet;
import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.item.BedItems;
import com.windykindy49.dreamrift.bed.item.Toys;
import com.windykindy49.dreamrift.bed.item.Toys3;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;

/** The chapter «Under the bed» on the client's side: everything that is to be seen of it is joined to the game here. */
public final class BedClient {
    private BedClient() {
    }

    public static void init() {
        // (whoever creeps under the edge of the blanket has it over their eyes, not the last picture)
        com.windykindy49.dreamrift.client.seam.Seam.covers(Crawl::hides);
        BedBlocks.CUTOUT.forEach(b -> BlockRenderLayerMap.INSTANCE.putBlock(b, RenderLayer.getCutout()));
        // (a whole side of the quilt is sewn with them: from afar they have to run into one another, and not to swarm)
        BlockRenderLayerMap.INSTANCE.putBlock(BedBlocks.LOOPS, RenderLayer.getCutoutMipped());
        for (Block b : BedBlocks.GLASS) {
            BlockRenderLayerMap.INSTANCE.putBlock(b, RenderLayer.getTranslucent());
        }
        BlockRenderLayerMap.INSTANCE.putBlock(com.windykindy49.dreamrift.bed.Doors.DOOR, RenderLayer.getCutout());
        Look.init();
        RoomSky.init();
        BedPlaces.init();
        RoomLook.init();
        entities();
        BlockEntityRendererFactories.register(BedThings.HOLDER, Fixtures.Holder::new);
        BlockEntityRendererFactories.register(BedThings.MUSIC, Fixtures.Music::new);
        BlockEntityRendererFactories.register(BedThings.MENDER, Fixtures.Mender::new);
        BlockEntityRendererFactories.register(BedThings.HANDS, Fixtures.Clock::new);
        BlockEntityRendererFactories.register(Fort.TENT, Fixtures.Blanket::new);
        BlockEntityRendererFactories.register(com.windykindy49.dreamrift.bed.block.StarLamp.STARS, Fixtures.Stars::new);
        things();
        hear();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Night.tick(client);
            Abroad.tick(client);
            Shadows.tick(client);
            Crawl.tick(client);
            RoomLook.pushOff(client);
            Tremor.tick();
        });
        HudRenderCallback.EVENT.register(Crawl::draw);
    }

    private static void entities() {
        EntityRendererRegistry.register(BedEntities.UNDERLIGHT, Sleeper.Underlight::new);
        EntityRendererRegistry.register(BedEntities.CHILD, Sleeper.Child::new);
        EntityRendererRegistry.register(BedEntities.FIGURE, Sleeper.Figure::new);
        EntityRendererRegistry.register(BedEntities.FOUND, Playthings.Found::new);
        EntityRendererRegistry.register(BedEntities.BUNDLE, Playthings.Bundle::new);
        EntityRendererRegistry.register(BedEntities.PICTURE, Papers.Picture::new);
        EntityRendererRegistry.register(BedEntities.YOYO, Playthings.Yoyo::new);
        EntityRendererRegistry.register(BedEntities.SHOT, Playthings.Shot::new);
        EntityRendererRegistry.register(BedEntities.TOP, Playthings.Spinner::new);
        EntityRendererRegistry.register(BedEntities.CAR, Playthings.Car::new);
        EntityRendererRegistry.register(BedEntities.PLANE, Playthings.Plane::new);
        EntityRendererRegistry.register(BedEntities.TRAIN, Playthings.Train::new);
        EntityRendererRegistry.register(BedEntities.DUST, Creatures.Dust::new);
        EntityRendererRegistry.register(BedEntities.SOCK, Creatures.Sock::new);
        EntityRendererRegistry.register(BedEntities.BROKEN, Creatures.Broken::new);
        EntityRendererRegistry.register(BedEntities.BRANCH, Creatures.Branch::new);
        EntityRendererRegistry.register(BedEntities.SOLDIER, Creatures.Tin::new);
        EntityRendererRegistry.register(BedEntities.CAPTAIN, Creatures.Captain::new);
        EntityRendererRegistry.register(BedEntities.BEAR, Creatures.Bear::new);
        EntityRendererRegistry.register(BedEntities.FRIEND, Papers.Friend::new);
        EntityRendererRegistry.register(BedEntities.DOLL, Creatures2.Doll::new);
        EntityRendererRegistry.register(BedEntities.SEAMSTRESS, Creatures2.Seamstress::new);
        EntityRendererRegistry.register(BedEntities.MOTH, Creatures3.Moth::new);
        EntityRendererRegistry.register(BedEntities.HAMSTER, Creatures3.Hamster::new);
        EntityRendererRegistry.register(BedEntities.HOOK, Creatures3.Hook::new);
        EntityRendererRegistry.register(BedEntities.SITTER, Creatures4.Sitter::new);
        EntityRendererRegistry.register(BedEntities.HAND, Creatures4.Fist::new);
        EntityRendererRegistry.register(BedEntities.BOGEY, Creatures5.Bogey::new);
        EntityRendererRegistry.register(BedEntities.WAY, Things5.Way::new);
        EntityRendererRegistry.register(BedEntities.GADGET, Gadgets::new);
        EntityRendererRegistry.register(BedEntities.HOST, Hosts::new);
        EntityRendererRegistry.register(BedEntities.DREAD, Dreads::new);
        EntityRendererRegistry.register(BedEntities.FLOAT, Gadgets.Floats::new);
        EntityRendererRegistry.register(BedEntities.PAPER, PaperFolk::new);
        EntityRendererRegistry.register(BedEntities.STICKER, Things5.Stuck::new);
        EntityRendererRegistry.register(BedEntities.SHIP, Things5.Ship::new);
        EntityRendererRegistry.register(BedEntities.PLOUGH, Things5.Plough::new);
        ArmorRenderer.register(new Creatures3.Slippers(), BedItems.SLIPPERS);
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, ctx) -> {
            if (renderer instanceof PlayerEntityRenderer p) {
                helper.register(new Creatures3.Parachute(p, ctx));
            }
            // (stickers on what is worn: on everybody who wears it as people do)
            if (renderer.getModel() instanceof net.minecraft.client.render.entity.model.BipedEntityModel<?>) {
                worn(renderer, helper);
            }
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void worn(net.minecraft.client.render.entity.LivingEntityRenderer renderer, LivingEntityFeatureRendererRegistrationCallback.RegistrationHelper helper) {
        helper.register(new Things5.Worn(renderer));
    }

    /** How a thing in the hand or in a slot shows the state it is in. */
    private static void things() {
        ModelPredicateProviderRegistry.register(BedItems.TORCH, Dreamrift.id("on"), (stack, world, who, seed) -> Toys.Torch.on(stack) ? 1.0F : 0.0F);
        ModelPredicateProviderRegistry.register(BedItems.YOYO, Dreamrift.id("out"), (stack, world, who, seed) -> who instanceof PlayerEntity p && p.getItemCooldownManager().isCoolingDown(BedItems.YOYO) ? 1.0F : 0.0F);
        ModelPredicateProviderRegistry.register(BedItems.PISTOL, Dreamrift.id("water"), (stack, world, who, seed) -> Toys.Pistol.water(stack) / (float)Toys.Pistol.HOLDS);
        ModelPredicateProviderRegistry.register(BedItems.SOCK, Dreamrift.id("pattern"), (stack, world, who, seed) -> Toys.Sock.pattern(stack) / 10.0F);
        ModelPredicateProviderRegistry.register(BedItems.SLINGSHOT, new Identifier("pulling"), (stack, world, who, seed) -> who != null && who.isUsingItem() && who.getActiveItem() == stack ? 1.0F : 0.0F);
        ModelPredicateProviderRegistry.register(BedItems.SLINGSHOT, new Identifier("pull"), (stack, world, who, seed) -> who == null || who.getActiveItem() != stack ? 0.0F : (stack.getMaxUseTime() - who.getItemUseTimeLeft()) / 16.0F);
        ModelPredicateProviderRegistry.register(BedItems.GRAPPLE, Dreamrift.id("out"), (stack, world, who, seed) -> who != null && (who.getMainHandStack() == stack || who.getOffHandStack() == stack) && Toys3.Grapple.out(who) ? 1.0F : 0.0F);
        ModelPredicateProviderRegistry.register(BedItems.PARACHUTE, Dreamrift.id("open"), (stack, world, who, seed) -> who != null && (who.getMainHandStack() == stack || who.getOffHandStack() == stack) && Toys3.Parachute.open(who) ? 1.0F : 0.0F);
        BuiltinItemRendererRegistry.INSTANCE.register(BedItems.DRAWING, Papers::item);
        ModelPredicateProviderRegistry.register(BedItems.STICKER, Dreamrift.id("sticker"), (stack, world, who, seed) -> com.windykindy49.dreamrift.bed.other.Stickers.which(stack) / 100.0F);
        ModelPredicateProviderRegistry.register(BedItems.SHIELD, new Identifier("blocking"), (stack, world, who, seed) -> who != null && who.isUsingItem() && who.getActiveItem() == stack ? 1.0F : 0.0F);
        ModelPredicateProviderRegistry.register(BedItems.JAM, Dreamrift.id("eaten"), (stack, world, who, seed) -> stack.getDamage() / (float)Math.max(1, stack.getMaxDamage()));
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, lines) -> com.windykindy49.dreamrift.bed.other.Stickers.words(stack, lines));
    }

    private static void hear() {
        ClientPlayNetworking.registerGlobalReceiver(BedNet.NIGHT, (client, handler, buf, sender) -> {
            buf.retain();
            client.execute(() -> {
                Night.read(buf);
                buf.release();
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(BedNet.CRAWL, (client, handler, buf, sender) -> {
            int how = buf.readByte(), of = buf.readByte();
            client.execute(() -> Crawl.hear(how, of));
        });
        ClientPlayNetworking.registerGlobalReceiver(BedNet.EVENT, (client, handler, buf, sender) -> {
            buf.retain();
            client.execute(() -> {
                Abroad.event(buf);
                buf.release();
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(BedNet.OUT, (client, handler, buf, sender) -> client.execute(Crawl::forget));
        ClientPlayNetworking.registerGlobalReceiver(BedNet.CAR, (client, handler, buf, sender) -> client.execute(() -> Night.car = 0));
        ClientPlayNetworking.registerGlobalReceiver(BedNet.SHAKES, (client, handler, buf, sender) -> {
            float hard = buf.readFloat();
            client.execute(() -> Tremor.hear(hard));
        });
        ClientPlayNetworking.registerGlobalReceiver(BedNet.CHOICE, (client, handler, buf, sender) -> {
            int known = buf.readByte();
            boolean plays = buf.readBoolean();
            client.execute(() -> client.setScreen(new ChoiceScreen(known, plays)));
        });
        ClientPlayNetworking.registerGlobalReceiver(DrawNet.OPEN, (client, handler, buf, sender) -> {
            Hand hand = buf.readBoolean() ? Hand.MAIN_HAND : Hand.OFF_HAND;
            int has = buf.readVarInt(), stickers = buf.readVarInt();
            client.execute(() -> client.setScreen(new AlbumScreen(hand, has, stickers)));
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(BedClient::forget));
    }

    private static void forget() {
        Night.forget();
        Tremor.forget();
        Crawl.forget();
        Sleeper.Child.forget();
    }

    static MinecraftClient game() {
        return MinecraftClient.getInstance();
    }
}
