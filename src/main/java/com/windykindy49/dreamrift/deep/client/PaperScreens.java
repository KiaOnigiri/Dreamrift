package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.item.DeepItems;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/** What is made of paper and opens in the hand: a photograph, an album, a letter; and the tag one scratches a name into. */
public final class PaperScreens {
    static final Identifier SHEET = DeepClient.picture("gui/deep_album"), LETTER = DeepClient.picture("gui/deep_letter"), TAG = DeepClient.picture("gui/deep_tag");

    private PaperScreens() {
    }

    /** Draws the picture of a photograph dot for dot, faded as it is. */
    static void picture(DrawContext context, ItemStack photo, int x, int y) {
        int w = PhotoLab.W, h = PhotoLab.H;
        Identifier id = PhotoLab.texture(PhotoLab.id(photo));
        if (id == null) {
            context.fill(x, y, x + w, y + h, 0xFF4C5A60);
            float wave = 0.5F + 0.5F * net.minecraft.util.math.MathHelper.sin(System.currentTimeMillis() % 100000L / 400.0F);
            context.fill(x, y, x + w, y + h, (int)(wave * 40.0F) << 24 | 0xC8DCE0);
            return;
        }
        context.drawTexture(id, x, y, 0.0F, 0.0F, w, h, w, h);
        float faded = PhotoLab.faded(photo);
        if (faded > 0.01F) {
            context.fill(x, y, x + w, y + h, (int)(faded * 250.0F) << 24 | 0xE6E0D0);
        }
        context.draw();
    }

    /** What there is to say of it, without its name. */
    static List<Text> about(ItemStack photo) {
        List<Text> lines = photo.getTooltip(MinecraftClient.getInstance().player, TooltipContext.Default.BASIC);
        return lines.size() <= 1 ? List.of() : lines.subList(1, lines.size());
    }

    private static void turn() {
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(com.windykindy49.dreamrift.registry.ModSounds.PAGE_TURN, 1.0F));
    }

    // ---- one photograph
    public static final class Picture extends Screen {
        private final ItemStack photo;

        public Picture(ItemStack photo) {
            super(photo.getName());
            this.photo = photo.copy();
        }

        @Override
        public boolean shouldPause() {
            return false;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            this.renderBackground(context);
            List<Text> lines = about(this.photo);
            // every dot of it takes as many dots of the window as any other: up to twice what a dot of the game's own pictures takes, or as many as there is room for
            double own = this.client == null ? 1.0 : this.client.getWindow().getScaleFactor();
            int n = Math.max(1, (int)(2.0 * own)), room = this.height - 42 - lines.size() * 11;
            while (n > 1 && (PhotoLab.H * n / own > room || PhotoLab.W * n / own > this.width - 60)) {
                n--;
            }
            float k = (float)(n / own);
            int w = net.minecraft.util.math.MathHelper.ceil(PhotoLab.W * k), h = net.minecraft.util.math.MathHelper.ceil(PhotoLab.H * k);
            int all = h + 34 + lines.size() * 11, x = (this.width - w) / 2, y = (this.height - all) / 2 + 8;
            // the card: white, a little uneven, its shadow under it
            context.fill(x - 7, y - 6, x + w + 11, y + h + 26, 0x50000000);
            context.fill(x - 9, y - 9, x + w + 9, y + h + 23, 0xFFE9E3D2);
            context.fill(x - 9, y - 9, x + w + 9, y - 8, 0xFFF7F3E6);
            context.fill(x - 9, y + h + 22, x + w + 9, y + h + 23, 0xFFB9B09A);
            context.fill(x + w + 8, y - 8, x + w + 9, y + h + 23, 0xFFCDC5AF);
            context.getMatrices().push();
            context.getMatrices().translate(x, y, 0.0F);
            context.getMatrices().scale(k, k, 1.0F);
            context.fill(-1, -1, PhotoLab.W + 1, PhotoLab.H + 1, 0xFFA79F8A);
            picture(context, this.photo, 0, 0);
            context.getMatrices().pop();
            int line = y + h + 29;
            for (Text t : lines) {
                context.drawCenteredTextWithShadow(this.textRenderer, t, this.width / 2, line, 0xFFFFFF);
                line += 11;
            }
            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean mouseClicked(double x, double y, int button) {
            this.close();
            return true;
        }

        @Override
        public boolean keyPressed(int key, int scan, int mods) {
            if (this.client != null && this.client.options.inventoryKey.matchesKey(key, scan)) {
                this.close();
                return true;
            }
            return super.keyPressed(key, scan, mods);
        }
    }

    // ---- an album
    public static final class Album extends Screen {
        private static final int WIDE = 292, HIGH = 180, PAGE = 130;
        private final Hand hand;
        private int spread;
        private ButtonWidget back, on, takeLeft, takeRight;

        public Album(Hand hand) {
            super(Text.translatable("item.dreamrift.deep_album"));
            this.hand = hand;
        }

        private List<ItemStack> photos() {
            ItemStack album = this.client == null || this.client.player == null ? ItemStack.EMPTY : this.client.player.getStackInHand(this.hand);
            return album.isOf(DeepThings.ALBUM) ? DeepItems.Album.photos(album) : List.of();
        }

        private int x() {
            return (this.width - WIDE) / 2;
        }

        private int y() {
            return Math.max(4, (this.height - HIGH) / 2 - 10);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }

        @Override
        protected void init() {
            int y = this.y() + HIGH + 4, x = this.x();
            this.back = this.addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> this.leaf(-1)).dimensions(x, y, 20, 20).build());
            this.on = this.addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> this.leaf(1)).dimensions(x + WIDE - 20, y, 20, 20).build());
            Text take = Text.translatable("screen.dreamrift.deep_album.take");
            this.takeLeft = this.addDrawableChild(ButtonWidget.builder(take, b -> this.take(0)).dimensions(x + 28, y, 110, 20).build());
            this.takeRight = this.addDrawableChild(ButtonWidget.builder(take, b -> this.take(1)).dimensions(x + WIDE - 138, y, 110, 20).build());
            this.told();
        }

        private void leaf(int by) {
            this.spread = net.minecraft.util.math.MathHelper.clamp(this.spread + by, 0, Math.max(0, (this.photos().size() - 1) / 2));
            turn();
            this.told();
        }

        private void take(int side) {
            int i = this.spread * 2 + side;
            if (i < this.photos().size()) {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeBoolean(this.hand == Hand.MAIN_HAND);
                buf.writeVarInt(i);
                ClientPlayNetworking.send(DeepNet.PAGE, buf);
            }
        }

        private void told() {
            int n = this.photos().size();
            if (this.spread * 2 >= n && this.spread > 0) {
                this.spread = Math.max(0, (n - 1) / 2);
            }
            this.back.active = this.spread > 0;
            this.on.active = (this.spread + 1) * 2 < n;
            this.takeLeft.visible = this.spread * 2 < n;
            this.takeRight.visible = this.spread * 2 + 1 < n;
        }

        @Override
        public void tick() {
            this.told();
            if (this.client != null && this.client.player != null && !this.client.player.getStackInHand(this.hand).isOf(DeepThings.ALBUM)) {
                this.close();
            }
        }

        @Override
        public boolean mouseScrolled(double x, double y, double by) {
            int was = this.spread;
            this.spread = net.minecraft.util.math.MathHelper.clamp(this.spread - (int)Math.signum(by), 0, Math.max(0, (this.photos().size() - 1) / 2));
            if (was != this.spread) {
                turn();
                this.told();
            }
            return true;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            this.renderBackground(context);
            int x = this.x(), y = this.y();
            context.drawTexture(SHEET, x, y, 0, 0.0F, 0.0F, WIDE, HIGH, 512, 256);
            List<ItemStack> all = this.photos();
            for (int side = 0; side < 2; side++) {
                int i = this.spread * 2 + side, px = x + (side == 0 ? 11 : WIDE - 11 - PAGE);
                if (i < all.size()) {
                    ItemStack photo = all.get(i);
                    int w = PhotoLab.W, h = PhotoLab.H, ax = px + (PAGE - w) / 2, ay = y + 14;
                    context.fill(ax - 2, ay - 2, ax + w + 2, ay + h + 2, 0xFFEFE9D8);
                    context.fill(ax - 2, ay + h + 1, ax + w + 2, ay + h + 2, 0xFFC2B89E);
                    context.fill(ax + w + 1, ay - 2, ax + w + 2, ay + h + 2, 0xFFD2C9B2);
                    picture(context, photo, ax, ay);
                    // four corners of dark paper hold it
                    for (int c = 0; c < 4; c++) {
                        context.drawTexture(SHEET, c % 2 == 0 ? ax - 4 : ax + w - 6, c < 2 ? ay - 4 : ay + h - 6, 0, 300.0F + c % 2 * 10.0F, c / 2 * 10.0F, 10, 10, 512, 256);
                    }
                    int line = ay + h + 6;
                    List<Text> says = new java.util.ArrayList<>(about(photo));
                    if (!says.isEmpty() && photo.hasNbt() && photo.getNbt().contains("By")) {
                        says.set(0, Text.translatable("item.dreamrift.deep_photo.by.short", photo.getNbt().getString("By"), photo.getNbt().getInt("Day")));
                    }
                    for (Text t : says) {
                        for (OrderedText part : this.textRenderer.wrapLines(Text.literal(t.getString()), PAGE - 8)) {
                            if (line < y + HIGH - 14) {
                                context.drawText(this.textRenderer, part, px + (PAGE - this.textRenderer.getWidth(part)) / 2, line, 0x4A3A2C, false);
                                line += 9;
                            }
                        }
                    }
                } else if (side == 0 && all.isEmpty()) {
                    List<OrderedText> lines = this.textRenderer.wrapLines(Text.translatable("screen.dreamrift.deep_album.empty"), PAGE - 12);
                    int line = y + 62;
                    for (OrderedText part : lines) {
                        context.drawText(this.textRenderer, part, px + (PAGE - this.textRenderer.getWidth(part)) / 2, line, 0x6A5A48, false);
                        line += 10;
                    }
                }
                if (i < Math.max(all.size(), 1)) {
                    String page = Integer.toString(i + 1);
                    context.drawText(this.textRenderer, page, px + (PAGE - this.textRenderer.getWidth(page)) / 2, y + HIGH - 13, 0x8A7A62, false);
                }
            }
            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean keyPressed(int key, int scan, int mods) {
            if (key == GLFW.GLFW_KEY_LEFT && this.back.active) {
                this.leaf(-1);
                return true;
            }
            if (key == GLFW.GLFW_KEY_RIGHT && this.on.active) {
                this.leaf(1);
                return true;
            }
            if (this.client != null && this.client.options.inventoryKey.matchesKey(key, scan)) {
                this.close();
                return true;
            }
            return super.keyPressed(key, scan, mods);
        }
    }

    // ---- a letter
    public static final class Letter extends Screen {
        private final int line;

        public Letter(ItemStack letter) {
            super(letter.getName());
            this.line = DeepItems.Letter.line(letter);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            this.renderBackground(context);
            int w = 180, h = 200, x = (this.width - w) / 2, y = Math.max(2, (this.height - h) / 2);
            context.drawTexture(LETTER, x, y, 0, 0.0F, 0.0F, w, h, 256, 256);
            // the ink has run, and more of it runs for one who has forgotten what words are called
            String text = Forgetting.blur(Text.translatable("letter.dreamrift.deep." + this.line).getString(), Forgetting.signs(), Forgetting.numbers(), this.line);
            int at = y + 34;
            for (String part : text.split("\n")) {
                for (OrderedText o : this.textRenderer.wrapLines(Text.literal(part), w - 44)) {
                    if (at < y + h - 24) {
                        context.drawText(this.textRenderer, o, x + 22, at, 0x3A3A52, false);
                    }
                    at += 11;
                }
                at += 4;
            }
            super.render(context, mouseX, mouseY, delta);
        }

        @Override
        public boolean mouseClicked(double x, double y, int button) {
            this.close();
            return true;
        }

        @Override
        public boolean keyPressed(int key, int scan, int mods) {
            if (this.client != null && this.client.options.inventoryKey.matchesKey(key, scan)) {
                this.close();
                return true;
            }
            return super.keyPressed(key, scan, mods);
        }
    }

    // ---- a tag
    public static final class Name extends Screen {
        private final Hand hand;
        private final String was;
        private TextFieldWidget field;

        public Name(Hand hand, ItemStack tag) {
            super(Text.translatable("screen.dreamrift.deep_tag"));
            this.hand = hand;
            this.was = DeepItems.Tag.name(tag);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }

        @Override
        protected void init() {
            int x = this.width / 2, y = this.height / 2;
            this.field = new TextFieldWidget(this.textRenderer, x - 62, y - 8, 132, 14, this.title);
            this.field.setMaxLength(DeepItems.Tag.LONG);
            this.field.setDrawsBackground(false);
            this.field.setEditableColor(0xF2DFA8);
            this.field.setText(this.was);
            this.addSelectableChild(this.field);
            this.setInitialFocus(this.field);
            this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, b -> this.done()).dimensions(x - 50, y + 34, 100, 20).build());
        }

        private void done() {
            String name = this.field.getText().strip();
            if (!name.isEmpty() && !name.equals(this.was)) {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeBoolean(this.hand == Hand.MAIN_HAND);
                buf.writeString(name, DeepItems.Tag.LONG);
                ClientPlayNetworking.send(DeepNet.NAME, buf);
            }
            this.close();
        }

        @Override
        public void tick() {
            this.field.tick();
        }

        @Override
        public boolean keyPressed(int key, int scan, int mods) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                this.done();
                return true;
            }
            return super.keyPressed(key, scan, mods);
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            this.renderBackground(context);
            int x = this.width / 2 - 88, y = this.height / 2 - 26;
            context.drawTexture(TAG, x, y, 0, 0.0F, 0.0F, 176, 52, 256, 64);
            context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, y - 16, 0xF2E6C0);
            this.field.render(context, mouseX, mouseY, delta);
            super.render(context, mouseX, mouseY, delta);
        }
    }
}
