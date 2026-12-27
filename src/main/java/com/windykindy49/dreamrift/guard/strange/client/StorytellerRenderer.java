package com.windykindy49.dreamrift.guard.strange.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.guard.strange.Storyteller;
import com.windykindy49.dreamrift.guard.strange.StorytellerEntity;
import com.windykindy49.dreamrift.guard.strange.StorytellerMotion;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.entity.model.BookModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

/** The book on the cushion, as the game has it on a lectern: shut it lies flat, and while it reads itself aloud its pages go over; and the letters that come off them. */
final class StorytellerRenderer implements BlockEntityRenderer<StorytellerEntity> {
    private static final Identifier BOOK = Dreamrift.id("textures/entity/guard/storybook.png");
    private static final int FULL = 0xF000F0;
    /** The ink a letter is of while it lies on the page, and what it is once it is in the air. */
    private static final int INK = 0x4A3A86, LIGHT = 0xFFE9A8;
    private final BookModel book;
    private final TextRenderer words;

    StorytellerRenderer(BlockEntityRendererFactory.Context context) {
        this.book = new BookModel(context.getLayerModelPart(EntityModelLayers.BOOK));
        this.words = context.getTextRenderer();
    }

    @Override
    public boolean rendersOutsideBoundingBox(StorytellerEntity e) {
        return e.telling();
    }

    @Override
    public void render(StorytellerEntity e, float delta, MatrixStack m, VertexConsumerProvider to, int light, int overlay) {
        BlockState state = e.getCachedState();
        StorytellerMotion t = e.motion;
        if (e.pages() > 0 && state.getBlock() instanceof Storyteller) {
            float open = t == null ? e.telling() ? 1.0F : 0.0F : MathHelper.lerp(delta, t.wasOpen, t.open), flip = t == null ? 1.0F : MathHelper.lerp(delta, t.wasFlip, t.flip);
            open = open * open * (3.0F - 2.0F * open);
            m.push();
            // (where the middle of the cushion is, and as steep as that)
            m.translate(0.5, 0.995, 0.5);
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-state.get(Storyteller.FACING).rotateYClockwise().asRotation()));
            m.translate(0.072, 0.0, 0.0);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(67.5F));
            m.translate(0.05 * (1.0F - open), 0.0, -0.19 * (1.0F - open));
            m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-90.0F * (1.0F - open)));
            this.book.setPageAngles(0.0F, 0.1F, 0.9F - 0.8F * flip * (flip < 1.0F ? 1.0F : 0.0F), 1.2F * open);
            this.book.renderBook(m, to.getBuffer(RenderLayer.getEntitySolid(BOOK)), e.telling() ? Math.max(light & 0xFFFF, 0xC0) | light & 0xFFFF0000 : light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
            m.pop();
        }
        if (t == null || t.letters.isEmpty()) {
            return;
        }
        var camera = MinecraftClient.getInstance().getEntityRenderDispatcher().getRotation();
        for (StorytellerMotion.Letter l : t.letters) {
            float shown = l.shown(delta), out = MathHelper.clamp((l.age + delta) / 12.0F, 0.0F, 1.0F);
            int alpha = Math.round(shown * 255.0F);
            if (alpha < 12) {
                continue;
            }
            m.push();
            m.translate(MathHelper.lerp(delta, l.wasX, l.x) - e.getPos().getX(), MathHelper.lerp(delta, l.wasY, l.y) - e.getPos().getY(), MathHelper.lerp(delta, l.wasZ, l.z) - e.getPos().getZ());
            m.multiply(camera);
            m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(l.turns * (1.0F - out * 0.6F)));
            float s = 0.017F + 0.007F * out;
            m.scale(-s, -s, s);
            int c = MathHelper.lerp(out, INK >> 16 & 255, LIGHT >> 16 & 255) << 16 | MathHelper.lerp(out, INK >> 8 & 255, LIGHT >> 8 & 255) << 8 | MathHelper.lerp(out, INK & 255, LIGHT & 255);
            this.words.draw(l.what, -this.words.getWidth(l.what) / 2.0F, -4.0F, alpha << 24 | c, false, m.peek().getPositionMatrix(), to, TextRenderer.TextLayerType.NORMAL, 0, FULL);
            m.pop();
        }
    }
}
