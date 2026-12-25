package com.windykindy49.dreamrift.hotel.client;

import com.windykindy49.dreamrift.Dreamrift;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.block.BlockModels;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.Baker;
import net.minecraft.client.render.model.ModelBakeSettings;
import net.minecraft.client.render.model.MultipartBakedModel;
import net.minecraft.client.render.model.MultipartUnbakedModel;
import net.minecraft.client.render.model.UnbakedModel;
import net.minecraft.client.render.model.json.MultipartModelComponent;
import net.minecraft.client.render.model.json.WeightedUnbakedModel;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.ModelIdentifier;
import net.minecraft.client.util.SpriteIdentifier;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

/**
 * Blocks that are put together from parts. The game keeps for every state of such a block the whole list of its parts, each with the conditions it is there on: a curtain has fifteen hundred states
 * and four hundred and fifty parts, and took half a gigabyte of a player's memory. Of the mod's own blocks every state keeps the parts it is made of, and nothing else.
 */
final class Assembled implements ModelModifier.OnLoad {
    private static final Predicate<BlockState> ALWAYS = s -> true, NEVER = s -> false;
    private final Map<UnbakedModel, Parts> known = new IdentityHashMap<>();

    private Assembled() {
    }

    static void register() {
        // (one for every time the models are read)
        ModelLoadingPlugin.register(context -> context.modifyModelOnLoad().register(new Assembled()));
    }

    @Override
    public UnbakedModel modifyModelOnLoad(UnbakedModel model, Context context) {
        if (!(model instanceof MultipartUnbakedModel whole) || !(context.id() instanceof ModelIdentifier id) || !id.getNamespace().equals(Dreamrift.ID)) {
            return model;
        }
        Parts parts = this.known.computeIfAbsent(whole, k -> new Parts(whole, Registries.BLOCK.get(new Identifier(id.getNamespace(), id.getPath()))));
        BlockState state = parts.states.get(id);
        return state == null ? model : new Made(parts.of(state), parts.models.get(0));
    }

    /** All parts of a block, the conditions of each worked out once. */
    private static final class Parts {
        final Map<ModelIdentifier, BlockState> states = new HashMap<>();
        private final List<WeightedUnbakedModel> models = new ArrayList<>();
        private final List<Predicate<BlockState>> when = new ArrayList<>();

        Parts(MultipartUnbakedModel whole, Block block) {
            for (BlockState st : block.getStateManager().getStates()) {
                this.states.put(BlockModels.getModelId(st), st);
            }
            for (MultipartModelComponent c : whole.getComponents()) {
                this.models.add(c.getModel());
                this.when.add(c.getPredicate(block.getStateManager()));
            }
        }

        List<WeightedUnbakedModel> of(BlockState state) {
            List<WeightedUnbakedModel> out = new ArrayList<>(6);
            for (int i = 0; i < this.models.size(); i++) {
                if (this.when.get(i).test(state)) {
                    out.add(this.models.get(i));
                }
            }
            return out;
        }
    }

    /** One state of a block, made of these. If of none, nothing is to be seen of it, but it still has a colour to crumble in: that of any of its parts. */
    private record Made(List<WeightedUnbakedModel> of, WeightedUnbakedModel any) implements UnbakedModel {
        @Override
        public Collection<Identifier> getModelDependencies() {
            Set<Identifier> all = new LinkedHashSet<>();
            this.of.forEach(m -> all.addAll(m.getModelDependencies()));
            all.addAll(this.any.getModelDependencies());
            return all;
        }

        @Override
        public void setParents(Function<Identifier, UnbakedModel> models) {
            this.of.forEach(m -> m.setParents(models));
            this.any.setParents(models);
        }

        @Override
        public BakedModel bake(Baker baker, Function<SpriteIdentifier, Sprite> sprites, ModelBakeSettings turned, Identifier id) {
            MultipartBakedModel.Builder out = new MultipartBakedModel.Builder();
            BakedModel last = null;
            int n = 0;
            for (WeightedUnbakedModel m : this.of) {
                BakedModel b = m.bake(baker, sprites, turned, id);
                if (b != null) {
                    out.addComponent(ALWAYS, b);
                    last = b;
                    n++;
                }
            }
            if (n == 0) {
                last = this.any.bake(baker, sprites, turned, id);
                out.addComponent(NEVER, last);
            }
            return n == 1 || last == null ? last : out.build();
        }
    }
}
