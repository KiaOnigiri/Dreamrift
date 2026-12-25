package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.BedNet;
import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.core.Companions;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** Two drawings by the child: the Bogey goes with somebody by the hand, or he lies under the bed and watches. Whichever one takes, it is so. Nothing is chosen by going away from it. */
public class ChoiceScreen extends Screen {
    private static final int W = 128, H = 84, GAP = 26, PAPER = 7;
    private final int known, with;

    /** {@code known}: what became of him till now; {@code with}: who goes with one now, or -1. */
    public ChoiceScreen(int known, int with) {
        super(Text.translatable("screen.dreamrift.bed.bogey"));
        this.known = known;
        this.with = with;
    }

    @Override
    protected void init() {
        int y = Math.max(34, this.height / 2 - 74), x = this.width / 2;
        this.addDrawableChild(new Drawing(x - GAP / 2 - W - PAPER, y, true));
        this.addDrawableChild(new Drawing(x + GAP / 2 - PAPER, y, false));
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        this.renderBackground(c);
        c.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, Math.max(34, this.height / 2 - 74) - 18, 0xFFFFFF);
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private void choose(boolean with) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(with);
        ClientPlayNetworking.send(BedNet.CHOSEN, buf);
        this.close();
    }

    private final class Drawing extends ClickableWidget {
        private final boolean with;
        private final Identifier picture;

        Drawing(int x, int y, boolean with) {
            super(x, y, W + PAPER * 2, H + PAPER * 2 + 14, Text.translatable("screen.dreamrift.bed.bogey." + (with ? "with" : "guards")));
            this.with = with;
            this.picture = Dreamrift.id("textures/gui/bed/bogey_" + (with ? "with" : "guards") + ".png");
        }

        /** What comes of it, in a line or two under the drawing. */
        private Text why() {
            int now = ChoiceScreen.this.with;
            if (this.with && now >= 0 && now < Companions.KINDS.length - 1) {
                return Text.translatable("screen.dreamrift.bed.bogey.with.instead", Companions.name(now));
            }
            return Text.translatable("screen.dreamrift.bed.bogey." + (this.with ? "with" : "guards") + ".what");
        }

        @Override
        protected void renderButton(DrawContext c, int mx, int my, float delta) {
            int x = this.getX(), y = this.getY() - (this.isSelected() ? 2 : 0);
            boolean is = ChoiceScreen.this.known == (this.with ? 1 : 2);
            // a leaf out of the album, with a shadow under it
            c.fill(x + 2, this.getY() + 3, x + this.width + 2, this.getY() + this.height + 3, 0x60000000);
            c.fill(x, y, x + this.width, y + this.height, this.isSelected() ? 0xFFFFFDF2 : 0xFFF1EBDA);
            c.drawTexture(this.picture, x + PAPER, y + PAPER, 0.0F, 0.0F, W, H, W, H);
            if (this.isSelected()) {
                c.drawBorder(x - 1, y - 1, this.width + 2, this.height + 2, 0xFFF0B030);
            }
            c.drawText(ChoiceScreen.this.textRenderer, this.getMessage(), x + (this.width - ChoiceScreen.this.textRenderer.getWidth(this.getMessage())) / 2, y + PAPER + H + 5, is ? 0xFF3E7A3A : 0xFF4A3A2A, false);
            int line = this.getY() + this.height + 8;
            List<OrderedText> why = ChoiceScreen.this.textRenderer.wrapLines(this.why(), this.width + GAP - 10);
            for (OrderedText t : why) {
                c.drawCenteredTextWithShadow(ChoiceScreen.this.textRenderer, t, x + this.width / 2, line, 0xB8B8B8);
                line += 10;
            }
        }

        @Override
        public void onClick(double mx, double my) {
            ChoiceScreen.this.choose(this.with);
        }

        @Override
        public boolean keyPressed(int key, int scan, int mods) {
            if (this.isFocused() && (key == 257 || key == 32 || key == 335)) {
                this.playDownSound(ChoiceScreen.this.client.getSoundManager());
                ChoiceScreen.this.choose(this.with);
                return true;
            }
            return false;
        }

        @Override
        public void playDownSound(SoundManager sounds) {
            sounds.play(PositionedSoundInstance.master(BedSounds.PAPER, 1.0F));
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder b) {
            this.appendDefaultNarrations(b);
        }
    }
}
