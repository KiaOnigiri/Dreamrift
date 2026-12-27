package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.BedNet;
import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.night.Bogeyman;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Two drawings by the child: the Bogey goes with somebody by the hand, or he lies under the bed and watches. Whichever one takes, it is so. Nothing is chosen by going away from it. Whoever knows him
 * already finds a third with them: he is as large as he was, and both are laughing.
 */
public class ChoiceScreen extends Screen {
    private static final int W = 128, H = 84, GAP = 12, PAPER = 7, WIDE = W + PAPER * 2, HIGH = H + PAPER * 2 + 14;
    private static final String[] NAMES = {"guards", "with", "again"};
    private final int known;
    private final boolean plays;

    /** {@code known}: what became of him till now; {@code plays}: whether he may be asked to be large once more. */
    public ChoiceScreen(int known, boolean plays) {
        super(Text.translatable("entity.dreamrift.bed_bogey"));
        this.known = known;
        this.plays = plays;
    }

    @Override
    protected void init() {
        int x = this.width / 2, row = this.plays && this.width >= WIDE * 3 + GAP * 4 ? 3 : 2, y = Math.max(8, this.height / 2 - HIGH / 2);
        if (this.plays && row == 2) {
            // (where the window has no room for three beside each other the third lies under the two)
            y = Math.max(4, this.height / 2 - HIGH - 3);
            this.addDrawableChild(new Drawing(x - WIDE / 2, Math.min(y + HIGH + 6, this.height - HIGH - 2), Bogeyman.PLAYS));
        }
        int left = x - (WIDE * row + GAP * (row - 1)) / 2;
        this.addDrawableChild(new Drawing(left, y, Bogeyman.COMES_ALONG));
        this.addDrawableChild(new Drawing(left + WIDE + GAP, y, Bogeyman.STAYS));
        if (row == 3) {
            this.addDrawableChild(new Drawing(left + (WIDE + GAP) * 2, y, Bogeyman.PLAYS));
        }
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        this.renderBackground(c);
        super.render(c, mx, my, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private void choose(int what) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(what);
        ClientPlayNetworking.send(BedNet.CHOSEN, buf);
        this.close();
    }

    private final class Drawing extends ClickableWidget {
        private final int what;
        private final Identifier picture;

        Drawing(int x, int y, int what) {
            super(x, y, WIDE, HIGH, Text.translatable("screen.dreamrift.bed.bogey." + NAMES[what]));
            this.what = what;
            this.picture = Dreamrift.id("textures/gui/bed/bogey_" + NAMES[what] + ".png");
        }

        @Override
        protected void renderButton(DrawContext c, int mx, int my, float delta) {
            int x = this.getX(), y = this.getY() - (this.isSelected() ? 2 : 0);
            boolean is = this.what != Bogeyman.PLAYS && ChoiceScreen.this.known == (this.what == Bogeyman.COMES_ALONG ? Bogeyman.WITH : Bogeyman.GUARDS);
            // a leaf out of the album, with a shadow under it
            c.fill(x + 2, this.getY() + 3, x + this.width + 2, this.getY() + this.height + 3, 0x60000000);
            c.fill(x, y, x + this.width, y + this.height, this.isSelected() ? 0xFFFFFDF2 : 0xFFF1EBDA);
            c.drawTexture(this.picture, x + PAPER, y + PAPER, 0.0F, 0.0F, W, H, W, H);
            if (this.isSelected()) {
                c.drawBorder(x - 1, y - 1, this.width + 2, this.height + 2, 0xFFF0B030);
            }
            c.drawText(ChoiceScreen.this.textRenderer, this.getMessage(), x + (this.width - ChoiceScreen.this.textRenderer.getWidth(this.getMessage())) / 2, y + PAPER + H + 5, is ? 0xFF3E7A3A : 0xFF4A3A2A, false);
        }

        @Override
        public void onClick(double mx, double my) {
            ChoiceScreen.this.choose(this.what);
        }

        @Override
        public boolean keyPressed(int key, int scan, int mods) {
            if (this.isFocused() && (key == 257 || key == 32 || key == 335)) {
                this.playDownSound(ChoiceScreen.this.client.getSoundManager());
                ChoiceScreen.this.choose(this.what);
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
