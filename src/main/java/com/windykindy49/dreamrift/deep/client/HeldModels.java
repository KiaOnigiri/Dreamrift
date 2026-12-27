package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.item.DeepItems;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

/** Things that lie flat in the pockets and are whole in the hand: the camera, and umbrellas, shut or open. */
public final class HeldModels {
    private static final Identifier CAMERA = Dreamrift.id("item/deep_camera_held"), SHUT = Dreamrift.id("item/deep_umbrella_shut"), OPEN = Dreamrift.id("item/deep_umbrella_open"),
        HER_SHUT = Dreamrift.id("item/deep_her_umbrella_shut"), HER_OPEN = Dreamrift.id("item/deep_her_umbrella_open");
    /** Whose hand is being drawn just now. */
    public static LivingEntity holder;

    private HeldModels() {
    }

    static void init() {
        ModelLoadingPlugin.register(context -> {
            context.addModels(CAMERA, SHUT, OPEN, HER_SHUT, HER_OPEN);
            context.addModels(BottomRenderers.RUNGS);
        });
        ModelPredicateProviderRegistry.register(DeepThings.SHELL, new Identifier("tooting"), (stack, world, entity, seed) -> entity != null && entity.isUsingItem() && entity.getActiveItem() == stack ? 1.0F : 0.0F);
    }

    /** The model to draw this thing with, seen this way. */
    public static BakedModel of(BakedModel model, ItemStack stack, ModelTransformationMode mode) {
        boolean hand = mode == ModelTransformationMode.FIRST_PERSON_LEFT_HAND || mode == ModelTransformationMode.FIRST_PERSON_RIGHT_HAND || mode == ModelTransformationMode.THIRD_PERSON_LEFT_HAND || mode == ModelTransformationMode.THIRD_PERSON_RIGHT_HAND;
        if (!hand || stack.isEmpty()) {
            return model;
        }
        Identifier id = null;
        if (stack.isOf(DeepThings.CAMERA)) {
            id = CAMERA;
        } else if (stack.getItem() instanceof DeepItems.Umbrella) {
            boolean open = holder != null && DeepItems.Umbrella.open(holder);
            id = stack.isOf(DeepThings.HER_UMBRELLA) ? open ? HER_OPEN : HER_SHUT : open ? OPEN : SHUT;
        }
        if (id == null) {
            return model;
        }
        BakedModel held = MinecraftClient.getInstance().getBakedModelManager().getModel(id);
        return held == null ? model : held;
    }

    /** Whether the hand and what is in it are not to be seen: one looks through the camera. */
    public static boolean hidden() {
        MinecraftClient client = MinecraftClient.getInstance();
        return client.player != null && client.player.isUsingItem() && client.player.getActiveItem().isOf(DeepThings.CAMERA);
    }
}
