package com.windykindy49.dreamrift.hotel.wing.client;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.wing.Postcards;
import com.windykindy49.dreamrift.hotel.wing.WingThings;

/** A postcard held up: the picture first, and what is written on the back when it is turned over. */
public final class PostcardScreen extends Screen {
    private static final Identifier PICTURES = Dreamrift.id("textures/gui/wing_postcards.png"), CARD = Dreamrift.id("textures/gui/wing_postcard.png");
    /** The card, the picture on it (drawn at twice its size), and how much room the stamp takes at the head of the writing. */
    private static final int W = 208, H = 146, PW = 96, PH = 60, EDGE = 12, STAMP = 44, STAMP_HIGH = 34;
    /** The ink of him who has written ten of them, and of her who has written the last. */
    private static final int HIS = 0x2E3454, HERS = 0x6A2348, PALE = 0x8A745A;
    private final int card;
    private boolean back;
    /** How far it is turned: 1 the picture, -1 the back. */
    private float turned = 1.0F, before = 1.0F;
    private List<Text> lines = List.of();
    private int line = 10;

    public PostcardScreen(int card) {
        super(Text.translatable("postcard.dreamrift." + card + ".front"));
        this.card = MathHelper.clamp(card, 1, Postcards.ALL);
    }

    /** For whoever takes pictures: with its back up. */
    public static PostcardScreen over(int card) {
        PostcardScreen s = new PostcardScreen(card);
        s.back = true;
        s.turned = s.before = -1.0F;
        return s;
    }

    @Override
    protected void init() {
        Style hand = Style.EMPTY.withItalic(this.card == Postcards.LAST);
        String all = Text.translatable("postcard.dreamrift." + this.card + ".back").getString();
        // (what does not go on it at ten to the line is written closer, as people do who come to the end of a card)
        for (this.line = 10; this.line >= 8; this.line--) {
            this.lines = this.lay(all, hand);
            if (this.lines.size() * this.line <= H - EDGE * 2 - 2) {
                break;
            }
        }
    }

    /** Breaks the writing into lines: the first of them leave room for the stamp. */
    private List<Text> lay(String all, Style hand) {
        List<Text> out = new ArrayList<>();
        StringBuilder now = new StringBuilder();
        for (String word : all.split(" ")) {
            int room = W - EDGE * 2 - (out.size() * this.line < STAMP_HIGH ? STAMP : 0);
            String next = now.isEmpty() ? word : now + " " + word;
            if (!now.isEmpty() && this.textRenderer.getWidth(Text.literal(next).setStyle(hand)) > room) {
                out.add(Text.literal(now.toString()).setStyle(hand));
                now = new StringBuilder(word);
            } else {
                now = new StringBuilder(next);
            }
        }
        out.add(Text.literal(now.toString()).setStyle(hand));
        return out;
    }

    @Override
    public void tick() {
        this.before = this.turned;
        this.turned = MathHelper.clamp(this.turned + (this.back ? -0.25F : 0.25F), -1.0F, 1.0F);
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        this.renderBackground(c);
        float t = MathHelper.lerp(delta, this.before, this.turned), wide = Math.max(0.02F, Math.abs(MathHelper.sin(t * MathHelper.HALF_PI)));
        c.getMatrices().push();
        c.getMatrices().translate(this.width / 2.0F, this.height / 2.0F, 0.0F);
        c.getMatrices().scale(wide, 1.0F, 1.0F);
        c.getMatrices().translate(-W / 2.0F, -H / 2.0F, 0.0F);
        RenderSystem.enableBlend();
        if (t >= 0.0F) {
            c.drawTexture(CARD, 0, 0, 0.0F, 0.0F, W, H, 256, 384);
            c.getMatrices().push();
            c.getMatrices().translate(8.0F, 8.0F, 0.0F);
            c.getMatrices().scale(2.0F, 2.0F, 1.0F);
            int i = this.card - 1;
            c.drawTexture(PICTURES, 0, 0, i % 4 * PW, i / 4 * PH, PW, PH, 384, 192);
            c.getMatrices().pop();
            Text says = this.title;
            float k = Math.min(1.0F, 184.0F / this.textRenderer.getWidth(says));
            c.getMatrices().push();
            c.getMatrices().translate(W / 2.0F, 132.0F + (1.0F - k) * 4.0F, 0.0F);
            c.getMatrices().scale(k, k, 1.0F);
            c.drawText(this.textRenderer, says, -this.textRenderer.getWidth(says) / 2, 0, PALE, false);
            c.getMatrices().pop();
        } else {
            c.drawTexture(CARD, 0, 0, 0.0F, 146.0F, W, H, 256, 384);
            // the stamp of the house, and the date it was never franked with
            c.drawTexture(CARD, W - EDGE - 32, EDGE - 2, 208.0F, 0.0F, 32, 36, 256, 384);
            int y = EDGE;
            for (Text l : this.lines) {
                c.drawText(this.textRenderer, l, EDGE, y, this.card == Postcards.LAST ? HERS : HIS, false);
                y += this.line;
            }
        }
        c.getMatrices().pop();
        super.render(c, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (Math.abs(x - this.width / 2.0) < W / 2.0 && Math.abs(y - this.height / 2.0) < H / 2.0) {
            this.back = !this.back;
            if (this.client != null) {
                this.client.getSoundManager().play(PositionedSoundInstance.master(WingThings.CARD_TURNS, this.back ? 1.0F : 1.1F, 0.8F));
            }
        } else {
            this.close();
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (this.client != null && this.client.options.inventoryKey.matchesKey(key, scan)) {
            this.close();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    protected void addElementNarrations(NarrationMessageBuilder builder) {
        super.addElementNarrations(builder);
        builder.put(NarrationPart.HINT, Text.translatable("postcard.dreamrift." + this.card + ".back"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
