package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.entity.BogeyEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** The Bogey, who is as large as the child is afraid. Between one size and the next he is neither: he grows, or there is less of him, before one's eyes. */
final class Creatures5 {
    private Creatures5() {
    }

    static final class Bogey extends Creatures.Body<BogeyEntity> {
        private static final Identifier SKIN = Look.skin("bogey");
        /** Below this size he is drawn small: so high the one is just then as the other. */
        private static final float LESS = 0.135F;
        private final BogeyLook look;
        private final BogeyLook.Pose pose = new BogeyLook.Pose();

        Bogey(EntityRendererFactory.Context ctx) {
            super(ctx, "bogle", 1.0F);
            this.look = new BogeyLook(ctx);
        }

        @Override
        float large(BogeyEntity e) {
            return e.seen < LESS ? 0.5F : MathHelper.clamp(e.seen * 4.0F, 0.6F, 5.0F);
        }

        @Override
        void draw(BogeyEntity e, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
            BogeyLook.Pose p = this.pose;
            float seen = MathHelper.lerp(delta, e.seenWas, e.seen);
            p.age = e.age + delta + e.getId() * 13;
            p.into = MathHelper.lerp(delta, e.intoWas, e.into);
            p.gone = MathHelper.lerp(delta, e.goneWas, e.gone);
            p.yaw = MathHelper.lerp(delta, e.looksWas, e.looks);
            p.pitch = MathHelper.lerp(delta, e.downWas, e.down);
            p.leans = Look.ease(MathHelper.lerp(delta, e.leansWas, e.leans));
            p.how = e.does();
            p.dark = e.stage() == BogeyEntity.VAST;
            if (seen < LESS) {
                boolean whole = e.stage() < BogeyEntity.LUMP;
                p.drawn = whole ? 1 : 0;
                this.look.small(p, 1.0F, whole, m, to, light, overlay);
            } else {
                p.drawn = e.drawn();
                this.look.large(p, seen * BogeyLook.COARSE, m, to, light, overlay);
            }
        }

        @Override
        public Identifier getTexture(BogeyEntity e) {
            return SKIN;
        }
    }
}
