package com.windykindy49.dreamrift.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.plane.Bottles;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/** A scrap of paper for a letter that is to go into a bottle: what is typed stands on it as it will be read. */
public class LetterScreen extends Screen {
    private static final Identifier PAPER = Dreamrift.id("textures/gui/letter.png");
    public static final int W = 196, H = 104;
    private final Hand hand;
    private final String was;
    private TextFieldWidget field;

    public LetterScreen(Hand hand, String was) {
        super(Text.translatable("screen.dreamrift.letter"));
        this.hand = hand;
        this.was = was;
    }

    @Override
    protected void init() {
        int left = (this.width - W) / 2, top = (this.height - H) / 2 - 24;
        this.field = new TextFieldWidget(this.textRenderer, left, top + H + 6, W, 18, this.title);
        this.field.setMaxLength(Bottles.LENGTH);
        this.field.setText(this.was);
        this.addDrawableChild(this.field);
        this.setInitialFocus(this.field);
        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, b -> this.done()).dimensions(left, top + H + 30, W / 2 - 2, 20).build());
        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.CANCEL, b -> this.close()).dimensions(left + W / 2 + 2, top + H + 30, W / 2 - 2, 20).build());
    }

    /** What stands in the field now: for the pictures of the mod. */
    public String text() {
        return this.field == null ? this.was : this.field.getText();
    }

    private void done() {
        String text = this.field.getText().strip();
        if (!text.equals(this.was)) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeBoolean(this.hand == Hand.MAIN_HAND);
            buf.writeString(text, Bottles.LENGTH);
            ClientPlayNetworking.send(Net.LETTER_WRITE, buf);
        }
        this.close();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            this.done();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int left = (this.width - W) / 2, top = (this.height - H) / 2 - 24;
        context.drawTexture(PAPER, left, top, 0.0F, 0.0F, W, H, 256, 128);
        String text = this.field.getText();
        Style hand = Style.EMPTY.withFont(new Identifier("minecraft", "uniform"));
        if (text.isEmpty()) {
            List<OrderedText> hint = this.textRenderer.wrapLines(Text.translatable("screen.dreamrift.letter.hint").setStyle(hand), W - 44);
            for (int n = 0; n < hint.size(); n++) {
                context.drawText(this.textRenderer, hint.get(n), left + 22, top + 20 + n * 11, 0x9A8C74, false);
            }
        } else {
            List<OrderedText> lines = this.textRenderer.wrapLines(Text.literal(text).setStyle(hand), W - 44);
            for (int n = 0; n < lines.size() && n < 6; n++) {
                context.drawText(this.textRenderer, lines.get(n), left + 22, top + 20 + n * 11, 0x3A2E22, false);
            }
        }
        String left_ = (Bottles.LENGTH - text.length()) + "";
        context.drawText(this.textRenderer, Text.literal(left_).setStyle(hand), left + W - 22 - this.textRenderer.getWidth(Text.literal(left_).setStyle(hand)), top + H - 20, 0x9A8C74, false);
        super.render(context, mouseX, mouseY, delta);
    }
}
