package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.waking.WakingNet;
import com.windykindy49.dreamrift.waking.WakingSeatEntity;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

/**
 * The talk at the kitchen table. One goes on seeing him over it; below, on a strip of linen, stands what he says, in his hand and his ink, and under it what can be said to that. Along
 * the hem there is a stitch for each of his questions: gold where it was so, torn where it was not.
 */
public final class TalkScreen extends Screen {
    private static final Identifier LINEN = Dreamrift.id("textures/gui/waking_talk.png");
    private static final Matrix4f LEANS = new Matrix4f().m10(0.2F);
    static final int HIS = 0x74293B;
    private static final int OWN = 0x3B2A4A, PALE = 0x8C7A6A;
    private static final int LINE = 10, WIDE = 316;

    private Text says;
    private List<Text> replies;
    private List<Boolean> marks;
    private int of;
    private boolean voice;
    private List<String> lines = List.of();
    private int letters, shown, ticks, left, top, high, wide;
    private boolean answered;

    private TalkScreen(Text says, List<Text> replies, List<Boolean> marks, int of, boolean voice) {
        super(Text.translatable("entity.dreamrift.waking_double"));
        this.take(says, replies, marks, of, voice);
    }

    private void take(Text says, List<Text> replies, List<Boolean> marks, int of, boolean voice) {
        this.says = says;
        this.replies = replies;
        this.marks = marks;
        this.of = of;
        this.voice = voice;
        this.shown = this.ticks = 0;
        this.answered = false;
    }

    // ------------------------------------------------------------------------------------------------ what comes from him

    static void listen() {
        ClientPlayNetworking.registerGlobalReceiver(WakingNet.TALK, (client, handler, buf, sender) -> {
            Text says = buf.readText();
            List<Text> replies = buf.readCollection(ArrayList::new, PacketByteBuf::readText);
            List<Boolean> marks = buf.readCollection(ArrayList::new, PacketByteBuf::readBoolean);
            int of = buf.readVarInt();
            boolean voice = buf.readBoolean();
            client.execute(() -> {
                passing = null;
                if (client.currentScreen instanceof TalkScreen talk) {
                    talk.take(says, replies, marks, of, voice);
                    talk.clearAndInit();
                } else {
                    client.setScreen(new TalkScreen(says, replies, marks, of, voice));
                }
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(WakingNet.HUSH, (client, handler, buf, sender) -> client.execute(() -> {
            if (client.currentScreen instanceof TalkScreen) {
                client.setScreen(null);
            }
        }));
        ClientPlayNetworking.registerGlobalReceiver(WakingNet.SAYS, (client, handler, buf, sender) -> {
            Text what = buf.readText();
            client.execute(() -> {
                passing = what;
                passingFor = 60 + what.getString().length() * 2;
                passingAge = 0;
            });
        });
        HudRenderCallback.EVENT.register(TalkScreen::hud);
    }

    /** Something he says in passing: it stands there for a while, and one goes on. */
    private static Text passing;
    private static int passingFor, passingAge;

    static void tick(MinecraftClient client) {
        if (passing != null && ++passingAge > passingFor) {
            passing = null;
        }
    }

    static void drop() {
        passing = null;
    }

    private static void hud(DrawContext context, float delta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (passing == null || client.currentScreen instanceof TalkScreen || client.options.hudHidden) {
            return;
        }
        TextRenderer tr = client.textRenderer;
        List<String> lines = wrapped(tr, passing, 230);
        int wide = 0, shown = (int)((passingAge + delta) * 1.6F);
        for (String l : lines) {
            wide = Math.max(wide, tr.getWidth(l));
        }
        float a = MathHelper.clamp(Math.min((passingAge + delta) / 6.0F, (passingFor - passingAge - delta) / 10.0F), 0.0F, 1.0F);
        int w = wide + 28, h = lines.size() * LINE + 15, x = (context.getScaledWindowWidth() - w) / 2, y = context.getScaledWindowHeight() - 62 - h;
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        context.setShaderColor(1.0F, 1.0F, 1.0F, a);
        context.drawNineSlicedTexture(LINEN, x, y, w, h, 12, 12, 48, 48, 0, 0);
        context.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        if (a > 0.1F) {
            his(context, tr, lines, x + 14, y + 8, shown, HIS | (int)(a * 255.0F) << 24);
        }
    }

    static List<String> wrapped(TextRenderer tr, Text text, int width) {
        return tr.getTextHandler().wrapLines(text, width, Style.EMPTY).stream().map(v -> v.getString()).toList();
    }

    /** In his hand, which leans the other way; so many letters of it as he has said by now. */
    static void his(DrawContext context, TextRenderer tr, List<String> lines, int x, int y, int letters, int ink) {
        for (String l : lines) {
            if (letters <= 0) {
                return;
            }
            context.getMatrices().push();
            context.getMatrices().translate(x, y + 7.0F, 0.0F);
            context.getMatrices().multiplyPositionMatrix(LEANS);
            context.getMatrices().translate(-x, -y - 7.0F, 0.0F);
            context.drawText(tr, l.substring(0, Math.min(l.length(), letters)), x, y, ink, false);
            context.getMatrices().pop();
            letters -= l.length();
            y += LINE;
        }
    }

    // ------------------------------------------------------------------------------------------------ the strip of linen

    @Override
    protected void init() {
        this.wide = Math.min(WIDE, this.width - 12);
        this.lines = wrapped(this.textRenderer, this.says, this.wide - 34);
        this.letters = this.lines.stream().mapToInt(String::length).sum();
        boolean two = this.replies.size() > 1;
        int each = two ? (this.wide - 34) / 2 : Math.min(this.wide - 34, 40 + this.replies.stream().mapToInt(t -> this.textRenderer.getWidth(t)).max().orElse(0));
        // a long answer takes two lines, and then all of them do
        int rows = 1;
        for (Text t : this.replies) {
            rows = Math.max(rows, Math.min(3, this.textRenderer.wrapLines(t, each - (two ? 27 : 20)).size()));
        }
        int tall = 9 + rows * 9;
        this.high = 25 + Math.max(two ? 2 : 1, this.lines.size()) * LINE + (this.replies.isEmpty() ? 4 : two ? 2 * (tall + 3) + 6 : tall + 8);
        this.left = (this.width - this.wide) / 2;
        this.top = this.height - this.high - 5;
        int y = this.top + 23 + Math.max(two ? 2 : 1, this.lines.size()) * LINE;
        for (int i = 0; i < this.replies.size(); i++) {
            int x = two ? this.left + 15 + i % 2 * (each + 4) : this.left + (this.wide - each) / 2;
            this.addDrawableChild(new Reply(x, y + i / 2 * (tall + 3), each, tall, i, this.replies.get(i), two));
        }
    }

    @Override
    public void tick() {
        this.ticks++;
        if (this.client.player != null && this.client.player.getVehicle() instanceof WakingSeatEntity) {
            // how one gets up from a chair is said over the hotbar, and that shines through between the cup and the linen
            this.client.inGameHud.setOverlayMessage(Text.empty(), false);
        }
        // without a voice there is nothing to wait for: it stands there at once
        this.shown = this.voice ? Math.min(this.letters, this.ticks * 2) : this.letters;
    }

    private boolean said() {
        return this.shown >= this.letters && this.ticks > 3;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.drawNineSlicedTexture(LINEN, this.left, this.top, this.wide, this.high, 12, 12, 48, 48, 0, 0);
        int y = this.top + 14 + (this.of > 0 && !this.marks.isEmpty() || this.replies.size() > 1 ? 4 : 0);
        his(context, this.textRenderer, this.lines, this.left + 17, y, this.voice ? Math.min(this.letters, (int)((this.ticks + delta) * 2.0F)) : this.letters, 0xFF000000 | (this.voice ? HIS : PALE));
        if (this.of > 0 && (this.replies.size() > 1 || !this.marks.isEmpty())) {
            // on the upper hem, a stitch for each question
            int x = this.left + this.wide / 2 - this.of * 11 / 2;
            for (int i = 0; i < this.of; i++) {
                int k = i >= this.marks.size() ? 0 : this.marks.get(i) ? 1 : 2;
                context.drawTexture(LINEN, x + i * 11, this.top + 3, 48 + k * 9, 0, 9, 9);
            }
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void renderBackground(DrawContext context) {
    }

    private void answer(int which) {
        if (this.answered || which >= this.replies.size()) {
            return;
        }
        if (!this.said()) {
            this.ticks = Math.max(this.ticks, this.letters / 2 + 1);
            return;
        }
        this.answered = true;
        if (ClientPlayNetworking.canSend(WakingNet.ANSWER)) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeVarInt(which);
            ClientPlayNetworking.send(WakingNet.ANSWER, buf);
        }
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        int n = key >= GLFW.GLFW_KEY_1 && key <= GLFW.GLFW_KEY_4 ? key - GLFW.GLFW_KEY_1 : key >= GLFW.GLFW_KEY_KP_1 && key <= GLFW.GLFW_KEY_KP_4 ? key - GLFW.GLFW_KEY_KP_1 : -1;
        if (n >= 0 && n < this.replies.size()) {
            this.press(n);
            return true;
        }
        if (this.replies.size() == 1 && (key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_ENTER)) {
            this.press(0);
            return true;
        }
        if (this.client.player != null && this.client.player.hasVehicle() && this.client.options.sneakKey.matchesKey(key, scan)) {
            // one gets up from this chair as from anything else one sits on, and need not leave off talking first
            this.client.player.networkHandler.sendPacket(new net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket(0.0F, 0.0F, false, true));
            this.close();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    private void press(int n) {
        this.client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.1F, 0.6F));
        this.answer(n);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    /** For whoever stages pictures: all of it is said. */
    public void hurry() {
        this.ticks = this.letters + 4;
        this.shown = this.letters;
    }

    /** One thing that can be said: a tag of linen, sewn on with a running stitch. */
    private final class Reply extends PressableWidget {
        private final int which;
        private final boolean numbered;

        Reply(int x, int y, int w, int h, int which, Text text, boolean numbered) {
            super(x, y, w, h, text);
            this.which = which;
            this.numbered = numbered;
        }

        @Override
        public void onPress() {
            TalkScreen.this.answer(this.which);
        }

        @Override
        public void playDownSound(net.minecraft.client.sound.SoundManager sounds) {
            sounds.play(net.minecraft.client.sound.PositionedSoundInstance.master(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.1F, 0.6F));
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            this.appendDefaultNarrations(builder);
        }

        @Override
        public void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
            if (!TalkScreen.this.said()) {
                return;
            }
            boolean hot = this.isSelected() && !TalkScreen.this.answered;
            context.drawNineSlicedTexture(LINEN, this.getX(), this.getY(), this.getWidth(), this.getHeight(), 6, 6, 24, 18, hot ? 24 : 0, 48);
            TextRenderer tr = TalkScreen.this.textRenderer;
            int x = this.getX() + (this.numbered ? 18 : 10), room = this.getWidth() - (this.numbered ? 27 : 20);
            var lines = tr.wrapLines(this.getMessage(), room);
            int n = Math.min(3, lines.size()), y = this.getY() + (this.getHeight() - n * 9) / 2 + 1;
            if (this.numbered) {
                context.drawText(tr, Integer.toString(this.which + 1), this.getX() + 7, this.getY() + (this.getHeight() - 8) / 2, 0xFF000000 | (hot ? HIS : PALE), false);
            }
            for (int i = 0; i < n; i++) {
                int at = this.numbered ? x : x + (room - tr.getWidth(lines.get(i))) / 2;
                context.drawText(tr, lines.get(i), at, y + i * 9, 0xFF000000 | OWN, false);
            }
        }
    }
}
