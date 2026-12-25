package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.entity.PaperEntity;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** Whoever is in a book: pictures cut out along the outline. From the side there is nothing of them, and that is not a manner of speaking. */
final class PaperFolk extends EntityRenderer<PaperEntity> {
    private static final Identifier FOLK = Look.skin("paper_folk"), FLAPS = Look.skin("paper_flaps"), BEHIND = Look.skin("paper_behind"), DOOR = Look.skin("paper_door");

    PaperFolk(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Override
    public void render(PaperEntity e, float yaw, float delta, MatrixStack m, VertexConsumerProvider to, int light) {
        float age = e.age + delta, gone = MathHelper.lerp(delta, e.goneWas, e.gone), open = MathHelper.lerp(delta, e.openWas, e.open), turned = MathHelper.lerpAngleDegrees(delta, e.prevYaw, e.getYaw());
        m.push();
        switch (e.kind()) {
            case HARE, WOLF -> {
                // they lie in the plane they ride in: along the slot. Folded up they lie on the page
                boolean west = turned > 0.0F;
                boolean wolf = e.kind() == PaperEntity.Kind.WOLF;
                float w = wolf ? 8.0F : 4.0F, h = wolf ? 7.0F : 5.0F, down = e.state() == 2 ? Math.min(1.0F, (age - e.since) / 12.0F) * 88.0F : 0.0F;
                if (wolf && e.look() == 1) {
                    // that one has stepped off the page, and turns to whom he is after
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(MathHelper.sin(age * 0.2F) * 6.0F));
                }
                m.translate(0.0, 0.02 + Math.abs(MathHelper.sin(gone * 0.8F)) * (wolf ? 0.18 : 0.5), 0.0);
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(down));
                if (west) {
                    m.scale(-1.0F, 1.0F, 1.0F);
                }
                // two pictures by turns, and it runs. (the picture looks to the east)
                boolean other = (int)(gone * 0.9F) % 2 == 1;
                float u = wolf ? other ? 0.25F : 0.0F : other ? 0.625F : 0.5F, v = 0.0F;
                card(m, to, FOLK, -w * 0.5F, 0.0F, w, h, u, v, wolf ? 0.25F : 0.125F, wolf ? 0.4375F : 0.3125F, light, west);
                m.push();
                // the stick by which it is moved goes down into the slot
                Kit k = new Kit(m, light);
                k.box("print_cream", -0.2, -1.4, -0.06, 0.2, 0.1, 0.06);
                k.draw(to);
                m.pop();
            }
            case TAB -> {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0F));
                m.translate(0.0, e.state() > 0 ? 1.4 : MathHelper.sin(age * 0.08F) * 0.10, 0.0);
                card(m, to, FOLK, -1.5F, 0.0F, 3.0F, 5.0F, 0.75F + e.look() * 0.09375F, 0.0F, 0.09375F, 0.3125F, light, false);
            }
            case FLAP -> flap(m, to, light, e.look(), open, e.state(), age);
            case DOOR -> {
                // two leaves: they open outwards
                for (int s = -1; s <= 1; s += 2) {
                    m.push();
                    m.translate(-0.03, 0.0, s * 6.5);
                    m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0F + s * open * 104.0F));
                    // (from the hinge towards the middle)
                    float u = s < 0 ? 0.0F : 0.5F;
                    card(m, to, DOOR, s < 0 ? 0.0F : -6.5F, 0.0F, 6.5F, 12.0F, u, 0.0F, 0.5F, 1.0F, light, false);
                    m.pop();
                }
            }
            case FOUND -> {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0F + MathHelper.sin(age * 0.11F + e.look()) * 14.0F));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(MathHelper.sin(age * 0.28F + e.look() * 1.3F) * 7.0F));
                card(m, to, FOLK, -2.0F, 0.0F, 4.0F, 6.0F, e.look() * 0.125F, 0.4375F, 0.125F, 0.375F, light, false);
            }
            case WAX -> {
                Kit k = new Kit(m, light);
                String[] c = {"wax_red", "wax_yellow", "wax_blue"};
                for (int i = 0; i < 3; i++) {
                    k.push().move((i - 1) * 0.9, 0.35, (i - 1) * 0.2).turn('z', 90.0F).turn('y', i * 40.0F);
                    k.box("wax_" + new String[]{"red", "yellow", "blue"}[i], -0.36, -1.6, -0.36, 0.36, 1.2, 0.36).box("wax_" + new String[]{"red", "yellow", "blue"}[i], -0.22, 1.2, -0.22, 0.22, 1.7, 0.22).box("print_cream", -0.38, -0.9, -0.38, 0.38, 0.6, 0.38).box("print_night", -0.385, -0.6, -0.385, 0.385, -0.45, 0.385).pop();
                }
                k.draw(to);
            }
            case ERASER -> {
                // a rubber: one end of it for wax, the other for ink; worn round where it has been used
                float rub = e.state() == 3 ? MathHelper.sin(age * 1.1F) * 0.7F : 0.0F, hop = e.state() == 1 ? Math.abs(MathHelper.sin(age * 0.22F)) : 0.0F;
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-turned));
                Kit k = new Kit(m, light);
                k.push().move(rub, 0.1 + hop * 0.5, 0.0).turn('x', e.state() == 3 ? 26.0F : hop * 8.0F).turn('z', rub * 8.0F);
                k.box("rubber_pink", -1.5, 0.0, -0.4, 1.5, 2.6, 3.0).box("rubber_pink", -1.3, 0.2, 2.9, 1.3, 2.3, 3.6).box("rubber_blue", -1.5, 0.0, -3.0, 1.5, 2.6, -0.4).box("print_white", -1.56, -0.05, -1.6, 1.56, 2.66, 0.8).box("print_red", -1.57, 0.4, -1.61, 1.57, 0.8, 0.81).box("print_red", -1.57, 1.8, -1.61, 1.57, 2.2, 0.81);
                // it has a face, because somebody has drawn one on it
                for (int s = -1; s <= 1; s += 2) {
                    k.box("paint_black", s * 0.62 - 0.17, 1.4, 3.56, s * 0.62 + 0.17, e.state() == 0 ? 1.5 : 1.9, 3.64).push().move(s * 0.62, 2.1, 3.6).turn('z', s * (e.state() == 0 ? 0.0F : -20.0F)).box("paint_black", -0.32, -0.05, -0.03, 0.32, 0.06, 0.04).pop();
                }
                k.box("paint_black", -0.5, 0.86, 3.57, 0.5, 0.98, 3.63);
                k.pop();
                if (e.state() == 3) {
                    // crumbs
                    for (int i = 0; i < 8; i++) {
                        float t = (age * 0.05F + i * 0.13F) % 1.0F;
                        k.push().move(Math.sin(i * 2.4) * (1.0 + t * 2.0), Math.sin(t * 3.14) * 1.2, 2.6 + Math.cos(i * 2.4) * (0.6 + t * 1.6)).turn('y', i * 50.0F + age * 9.0F).box("rubber_pink", -0.16, 0.0, -0.05, 0.16, 0.1, 0.05).pop();
                    }
                }
                k.draw(to);
            }
        }
        m.pop();
        super.render(e, yaw, delta, m, to, light);
    }

    /** One of the windows. What is painted on it is one thing in eight; what is behind it: 1 to 5 one of those who hide, 7 nobody any more, 9 a paw, 0 something else to look at. */
    private static void flap(MatrixStack m, VertexConsumerProvider to, int light, int look, float open, int state, float age) {
        int paint = look % 8, who = look / 8;
        // it looks to the west: its left is the north
        m.push();
        m.translate(0.0, 0.0, 0.0);
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0F));
        if (open > 0.02F) {
            int k = who >= 1 && who <= 5 ? 7 : who == 9 ? 6 : who == 7 ? 7 : paint % 6;
            m.push();
            m.translate(0.0, 0.0, -1.6);
            card(m, to, BEHIND, -4.5F, 0.0F, 9.0F, 9.0F, k % 4 * 0.25F, k / 4 * 0.5F, 0.25F, 0.5F, light, false);
            m.pop();
            if (who == 9) {
                // the paw, out as far as it goes, and in again
                float out = MathHelper.sin(MathHelper.clamp(open, 0.0F, 1.0F) * 3.14F);
                Kit p = new Kit(m, light);
                p.push().move(0.0, 4.4, -1.4 + out * 4.2).box("print_night", -1.1, -1.0, -3.4, 1.1, 1.0, 0.6).box("print_night", -1.7, -1.3, 0.4, 1.7, 1.3, 1.6);
                for (int i = -1; i <= 1; i++) {
                    p.push().move(i * 1.1, -0.6, 1.5).turn('x', 28.0F).box("print_cream", -0.24, -0.24, 0.0, 0.24, 0.24, 1.3).box("print_cream", -0.12, -0.14, 1.2, 0.12, 0.14, 1.9).pop();
                }
                p.pop().draw(to);
            }
        }
        // the flap itself: it is hinged at one side, by turns
        boolean left = paint % 2 == 0;
        m.translate(left ? -4.5 : 4.5, 0.0, 0.02);
        float rattle = 0.0F;
        m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((left ? -1.0F : 1.0F) * (open * 118.0F + rattle)));
        card(m, to, FLAPS, left ? 0.0F : -9.0F, 0.0F, 9.0F, 9.0F, paint % 4 * 0.25F, paint / 4 * 0.5F, 0.25F, 0.5F, light, false);
        m.pop();
    }

    /** A card: its picture in front, plain paper behind. From the lower left corner; it looks to the south. */
    private static void card(MatrixStack m, VertexConsumerProvider to, Identifier picture, float x, float y, float w, float h, float u, float v, float du, float dv, int light, boolean mirrored) {
        MatrixStack.Entry p = m.peek();
        VertexConsumer c = to.getBuffer(RenderLayer.getEntityCutoutNoCull(picture));
        float[][] k = {{x, y + h, u, v}, {x, y, u, v + dv}, {x + w, y, u + du, v + dv}, {x + w, y + h, u + du, v}};
        for (float[] q : k) {
            Look.corner(c, p.getPositionMatrix(), p.getNormalMatrix(), q[0], q[1], 0.0F, q[2], q[3], 0xFFFFFFFF, light, OverlayTexture.DEFAULT_UV, 0, 0.6F, mirrored ? -0.8F : 0.8F);
        }
    }

    @Override
    public Identifier getTexture(PaperEntity e) {
        return FOLK;
    }
}
