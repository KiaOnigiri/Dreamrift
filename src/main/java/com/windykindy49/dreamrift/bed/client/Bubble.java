package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.entity.Speech;
import java.util.List;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

/** What is said in the room, over the head of whoever says it. */
final class Bubble {
    private static final int WIDE = 150;
    private static final double HEARD = 20.0 * 20.0;

    private Bubble() {
    }

    static void draw(LivingEntity who, float delta, MatrixStack m, VertexConsumerProvider to, EntityRenderDispatcher seen, TextRenderer font) {
        Speech speech = ((Speech.Speaks)who).speech();
        Text what = speech.now();
        double q = seen.getSquaredDistanceToCamera(who);
        if (what == null || q > HEARD) {
            return;
        }
        String all = what.getString();
        int said = MathHelper.clamp((int)((who.age - speech.since + delta) * 1.6F), 0, all.length());
        // laid out whole, so that no word leaps from one line to the next while it comes
        List<OrderedText> lines = font.wrapLines(what, WIDE);
        m.push();
        // from near by it is smaller and hangs lower, or it would not be within one's sight
        float far = (float)Math.sqrt(q);
        m.translate(0.0F, who.getHeight() + 0.14F + 0.34F * MathHelper.clamp((far - 2.0F) / 4.0F, 0.0F, 1.0F), 0.0F);
        m.multiply(seen.getRotation());
        float size = 0.019F * MathHelper.clamp(far / 4.0F, 0.42F, 1.3F);
        m.scale(-size, -size, size);
        int left = said, y = -lines.size() * 10;
        for (OrderedText line : lines) {
            int[] n = {left}, count = {0};
            line.accept((i, style, c) -> ++count[0] > 0);
            OrderedText shown = v -> line.accept((i, style, c) -> n[0]-- <= 0 || v.accept(i, style, c));
            if (left > 0) {
                font.draw(shown, -font.getWidth(line) / 2.0F, y, 0xFFFFFFFF, false, m.peek().getPositionMatrix(), to, TextRenderer.TextLayerType.NORMAL, 0x70101018, 0xF000F0);
            }
            left -= count[0] + 1;
            y += 10;
        }
        m.pop();
    }
}
