package com.windykindy49.dreamrift.hotel.own.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundManager;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.HotelItems;
import com.windykindy49.dreamrift.hotel.HotelSounds;
import com.windykindy49.dreamrift.hotel.own.OwnDesk;
import com.windykindy49.dreamrift.hotel.own.OwnNet;
import com.windykindy49.dreamrift.hotel.own.OwnThings;
import com.windykindy49.dreamrift.hotel.own.Suite;
import com.windykindy49.dreamrift.registry.ModItems;

/** What lies on the desk about a number of one's own: the board on which it is named, and the sheet with its plan, its doors and its keys. */
public final class OwnGui {
    private static final Identifier DESK = Dreamrift.id("textures/gui/hotel_desk.png"), BOARD = Dreamrift.id("textures/gui/hotel_number.png"), DIGITS = Dreamrift.id("textures/gui/hotel_digits.png"), SHEET = Dreamrift.id("textures/gui/own_sheet.png");
    private static final int INK = 0x4A2C1C, PALE = 0x9A7E62, GILT = 0xF4DDA6, RED = 0x8E2230, GREEN = 0x2F6B3A, SHORT = 0xF0705C, CHALK = 0xDCE8F6;
    /** The number of one's own, as far as the desk knows; 0 for none. */
    private static int known;

    private OwnGui() {
    }

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(OwnDesk.KNOWN, (client, handler, buf, sender) -> {
            int n = buf.readVarInt();
            client.execute(() -> known = n);
        });
        ClientPlayNetworking.registerGlobalReceiver(OwnDesk.ASK, (client, handler, buf, sender) -> {
            String now = buf.readString();
            int price = buf.readVarInt();
            client.execute(() -> client.setScreen(new NumberScreen(now, price)));
        });
        ClientPlayNetworking.registerGlobalReceiver(OwnDesk.ANSWER, (client, handler, buf, sender) -> {
            int number = buf.readVarInt(), how = buf.readByte();
            boolean taken = buf.readBoolean();
            client.execute(() -> {
                if (client.currentScreen instanceof NumberScreen s) {
                    s.answered(number, how, taken);
                }
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(OwnDesk.SHEET, (client, handler, buf, sender) -> {
            Sheet s = Sheet.read(buf);
            client.execute(() -> {
                if (client.currentScreen instanceof SheetScreen open) {
                    open.now(s);
                } else {
                    client.setScreen(new SheetScreen(s));
                }
            });
        });
        ClientPlayNetworking.registerGlobalReceiver(OwnNet.DOORS, (client, handler, buf, sender) -> {
            List<Way> ways = new ArrayList<>();
            for (int i = buf.readVarInt(); i > 0; i--) {
                ways.add(new Way(new Hung(buf.readString(), buf.readBlockPos(), buf.readBoolean()), buf.readBoolean()));
            }
            client.execute(() -> client.setScreen(new DoorsScreen(ways)));
        });
    }

    /** The key to one's own number lies in the book of the desk: a word of it, and the Porter turns the page. */
    public static void atDesk(int x, int y, int high, int rows, Consumer<ButtonWidget> to) {
        if (known == 0) {
            return;
        }
        ItemStack key = new ItemStack(OwnThings.KEY);
        boolean low = rows < 2;
        Key k = new Key(360, 0, 50, 24, low ? x + 5 : x + 82 + 176 + 4, low ? y + high - 25 : y + high - 58, low ? 72 : 50, 24, Text.empty(), HotelSounds.KEYS, () -> ClientPlayNetworking.send(OwnDesk.LOOK, PacketByteBufs.empty()));
        k.stack = key;
        k.setTooltip(Tooltip.of(Text.translatable("screen.dreamrift.own")));
        to.accept(k);
    }

    /** Writes a line so that it fits into so much room: what is too long is written smaller. align: -1 from the left, 0 about the middle, 1 up to the right. */
    private static void fit(DrawContext c, TextRenderer font, Text text, float x, float y, int room, int align, int color, boolean shadow) {
        int w = font.getWidth(text);
        float k = w > room ? room / (float)w : 1.0F;
        c.getMatrices().push();
        c.getMatrices().translate(x, y + (1.0F - k) * 4.0F, 0.0F);
        c.getMatrices().scale(k, k, 1.0F);
        c.drawText(font, text, align < 0 ? 0 : align == 0 ? -w / 2 : -w, 0, color, shadow);
        c.getMatrices().pop();
    }

    /** A key of the desk: at rest, under the hand, not to be had, one below another in its picture. */
    private static class Key extends ButtonWidget {
        private final int u, v, wide, high;
        private final SoundEvent sound;
        ItemStack stack = ItemStack.EMPTY;
        /** What it costs, "" for nothing. */
        String price = "";

        Key(int u, int v, int wide, int high, int x, int y, int width, int height, Text says, SoundEvent sound, Runnable does) {
            super(x, y, width, height, says, b -> does.run(), DEFAULT_NARRATION_SUPPLIER);
            this.u = u;
            this.v = v;
            this.wide = wide;
            this.high = high;
            this.sound = sound;
        }

        @Override
        protected void renderButton(DrawContext c, int mouseX, int mouseY, float delta) {
            int v = this.v + this.high * (!this.active ? 2 : this.isSelected() ? 1 : 0), side = Math.min(6, this.wide / 2), x = this.getX(), y = this.getY();
            c.drawTexture(DESK, x, y, this.u, v, side, this.height, 512, 256);
            for (int i = side; i < this.width - side; i += this.wide - 2 * side) {
                c.drawTexture(DESK, x + i, y, this.u + side, v, Math.min(this.wide - 2 * side, this.width - side - i), this.height, 512, 256);
            }
            c.drawTexture(DESK, x + this.width - side, y, this.u + this.wide - side, v, side, this.height, 512, 256);
            TextRenderer font = MinecraftClient.getInstance().textRenderer;
            int ink = this.active ? GILT : 0x8A7560;
            boolean words = !this.getMessage().getString().isEmpty();
            if (!this.stack.isEmpty()) {
                c.drawItem(this.stack, words || !this.price.isEmpty() ? x + 3 : x + (this.width - 16) / 2, y + (this.height - 16) / 2);
            }
            int from = this.stack.isEmpty() ? 4 : 21, to = this.width - 5;
            if (!this.price.isEmpty()) {
                fit(c, font, Text.literal(this.price), x + to, y + (this.height - 8) / 2.0F, 24, 1, ink, true);
                to -= Math.min(24, font.getWidth(this.price)) + 3;
            }
            if (words) {
                fit(c, font, this.getMessage(), this.stack.isEmpty() && this.price.isEmpty() ? x + this.width / 2.0F : x + from, y + (this.height - 8) / 2.0F, to - from, this.stack.isEmpty() && this.price.isEmpty() ? 0 : -1, ink, true);
            }
        }

        @Override
        public void playDownSound(SoundManager sounds) {
            sounds.play(PositionedSoundInstance.master(this.sound, 1.0F, 0.6F));
        }
    }

    // ------------------------------------------------------------------------------------------------ which number is it to be?

    /** The board on which the number is made up out of digits of brass; the Porter has a word to say to each. */
    static class NumberScreen extends Screen {
        private static final int W = 176, H = 150;
        private final int price;
        private String number;
        /** What he has said, and to which number; -1 while he looks it up. */
        private int said = -1;
        private int left, top, age;
        private Key take;

        NumberScreen(String now, int price) {
            super(Text.translatable("screen.dreamrift.own.ask"));
            this.number = now;
            this.price = price;
        }

        @Override
        protected void init() {
            this.left = (this.width - W) / 2;
            this.top = (this.height - H) / 2;
            this.take = this.addDrawableChild(new Key(360, 0, 50, 24, this.left, this.top + 126, 87, 24, Text.translatable("screen.dreamrift.own.ask.take"), HotelSounds.KEYS, this::take));
            if (this.price > 0) {
                this.take.stack = new ItemStack(HotelItems.TIP);
                this.take.price = Integer.toString(this.price);
            }
            this.addDrawableChild(new Key(360, 0, 50, 24, this.left + 89, this.top + 126, 87, 24, Text.translatable("screen.dreamrift.own.ask.later"), HotelSounds.KEYS, this::close));
            this.changed();
        }

        private void send(boolean take) {
            if (this.number.isEmpty()) {
                return;
            }
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeVarInt(Integer.parseInt(this.number));
            buf.writeBoolean(take);
            ClientPlayNetworking.send(OwnDesk.NUMBER, buf);
        }

        private void take() {
            if (this.take.active) {
                this.send(true);
            }
        }

        private void changed() {
            this.said = -1;
            this.take.active = false;
            this.send(false);
        }

        void answered(int number, int how, boolean taken) {
            if (taken && how == OwnDesk.YOURS) {
                this.close();
                return;
            }
            if (!this.number.isEmpty() && Integer.parseInt(this.number) == number) {
                this.said = how;
                this.take.active = how == OwnDesk.FREE;
            }
        }

        private void add(char c) {
            if (c >= '0' && c <= '9' && this.number.length() < 4 && !(this.number.isEmpty() && c == '0')) {
                this.number += c;
                this.client.getSoundManager().play(PositionedSoundInstance.master(HotelSounds.TIPS, 1.2F, 0.4F));
                this.changed();
            }
        }

        private void back() {
            if (!this.number.isEmpty()) {
                this.number = this.number.substring(0, this.number.length() - 1);
                this.changed();
            }
        }

        @Override
        public void tick() {
            this.age++;
        }

        @Override
        public boolean charTyped(char c, int modifiers) {
            this.add(c);
            return true;
        }

        @Override
        public boolean keyPressed(int key, int scan, int modifiers) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                this.take();
                return true;
            }
            if (key == GLFW.GLFW_KEY_BACKSPACE) {
                this.back();
                return true;
            }
            return super.keyPressed(key, scan, modifiers);
        }

        private int tray(double x, double y) {
            int i = MathHelper.floor((x - this.left - 13) / 15.0);
            return y >= this.top + 74 && y < this.top + 94 && i >= 0 && i < 10 ? i : -1;
        }

        @Override
        public boolean mouseClicked(double x, double y, int button) {
            int d = this.tray(x, y);
            if (d >= 0) {
                this.add((char)('0' + d));
                return true;
            }
            if (x >= this.left + 30 && x < this.left + 146 && y >= this.top + 26 && y < this.top + 64) {
                this.back();                                                 // (a digit on the plate comes off when it is touched)
                return true;
            }
            return super.mouseClicked(x, y, button);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }

        private static void digits(DrawContext c, String number, int row, int x, int y) {
            for (int i = 0; i < number.length(); i++) {
                c.drawTexture(DIGITS, x + i * 6, y, (number.charAt(i) - '0') * 8 + 1, row * 10, 5, 8, 128, 32);
            }
        }

        @Override
        public void render(DrawContext c, int mouseX, int mouseY, float delta) {
            this.renderBackground(c);
            c.drawTexture(BOARD, this.left, this.top, 0.0F, 0.0F, 176, 104, 256, 128);
            fit(c, this.textRenderer, this.title, this.left + 88, this.top + 11, 150, 0, GILT, true);
            RenderSystem.enableBlend();
            int n = this.number.length(), shown = Math.min(4, n + (n < 4 ? 1 : 0));
            c.getMatrices().push();
            c.getMatrices().translate(this.left + 88, this.top + 33, 0.0F);
            c.getMatrices().scale(3.0F, 3.0F, 1.0F);
            int x0 = -(shown * 6 - 1) / 2;
            c.setShaderColor(0.25F, 0.12F, 0.02F, 0.45F);
            c.getMatrices().push();
            c.getMatrices().translate(0.4F, 0.4F, 0.0F);
            digits(c, this.number, 2, x0, 0);
            c.getMatrices().pop();
            c.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            digits(c, this.number, 0, x0, 0);
            if (n < 4 && this.age / 8 % 2 == 0) {
                c.fill(x0 + n * 6, 7, x0 + n * 6 + 5, 8, 0xB0301A08);
            }
            c.getMatrices().pop();
            int over = this.tray(mouseX, mouseY);
            for (int i = 0; i < 10; i++) {
                c.getMatrices().push();
                c.getMatrices().translate(this.left + 13 + i * 15 + 2, this.top + 76 - (over == i ? 1 : 0), 0.0F);
                c.getMatrices().scale(2.0F, 2.0F, 1.0F);
                digits(c, Integer.toString(i), 0, 0, 0);
                c.getMatrices().pop();
            }
            // his answer, on a slip under the board
            c.drawTexture(SHEET, this.left + 4, this.top + 105, 0.0F, 200.0F, 168, 19, 512, 256);
            Text says = n == 0 ? Text.translatable("screen.dreamrift.own.ask.any") : this.said < 0 ? Text.literal("…")
                : Text.translatable("screen.dreamrift.own.ask." + switch (this.said) {
                    case OwnDesk.FREE -> "free";
                    case OwnDesk.TAKEN -> "taken";
                    case OwnDesk.YOURS -> "yours";
                    default -> "none";
                }, this.number);
            fit(c, this.textRenderer, says, this.left + 88, this.top + 110, 154, 0, n == 0 || this.said < 0 ? PALE : this.said == OwnDesk.FREE ? GREEN : this.said == OwnDesk.YOURS ? INK : RED, false);
            super.render(c, mouseX, mouseY, delta);
        }
    }

    // ------------------------------------------------------------------------------------------------ the sheet

    /** What the world is called a door stands in. */
    private static Text world(String id) {
        Identifier i = Identifier.tryParse(id);
        if (i == null) {
            return Text.literal(id);
        }
        for (String key : new String[]{"screen.dreamrift.own.world." + i.getPath(), "dimension." + i.getNamespace() + "." + i.getPath()}) {
            if (net.minecraft.client.resource.language.I18n.hasTranslation(key)) {
                return Text.translatable(key);
            }
        }
        return Text.literal(i.getPath().replace('_', ' '));
    }

    record Hung(String world, BlockPos pos, boolean settled) {
    }

    /** What the house knows of a number, and what it takes for this and that. */
    record Sheet(int number, int size, int nextTips, int nextDreams, int tips, int dreams, int plate, int second, int key, int renumber, int doorsMost, int keysMost, List<Hung> doors, List<String> keys) {
        static Sheet read(PacketByteBuf buf) {
            int[] n = new int[12];
            n[0] = buf.readVarInt();
            n[1] = buf.readByte();
            for (int i = 2; i < 12; i++) {
                n[i] = buf.readVarInt();
            }
            List<Hung> doors = new ArrayList<>();
            for (int i = buf.readVarInt(); i > 0; i--) {
                doors.add(new Hung(buf.readString(), buf.readBlockPos(), buf.readBoolean()));
            }
            List<String> keys = new ArrayList<>();
            for (int i = buf.readVarInt(); i > 0; i--) {
                keys.add(buf.readString());
            }
            return new Sheet(n[0], n[1], n[2], n[3], n[4], n[5], n[6], n[7], n[8], n[9], n[10], n[11], doors, keys);
        }
    }

    /** The plan of one's number with what it can grow to, its doors in the waking world, and the keys that fit it. */
    static final class SheetScreen extends Screen {
        private static final int W = 304, H = 190, PLAN = 114;
        private Sheet sheet;
        private int left, top;
        /** What a second touch does that a first one only asks about, and how long that holds. */
        private int asked = -1, askedFor;

        SheetScreen(Sheet s) {
            super(Text.translatable("screen.dreamrift.own"));
            this.sheet = s;
        }

        void now(Sheet s) {
            this.sheet = s;
            this.asked = -1;
            this.clearAndInit();
        }

        private void order(int what, int which) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeByte(what);
            buf.writeVarInt(which);
            ClientPlayNetworking.send(OwnDesk.ORDER, buf);
        }

        @Override
        protected void init() {
            this.left = (this.width - W) / 2;
            this.top = Math.max(1, (this.height - H) / 2);
            Sheet s = this.sheet;
            if (s.size < 2) {
                Key k = this.addDrawableChild(new Key(360, 0, 50, 24, this.left + 8, this.top + H - 31, PLAN, 24, Text.translatable("screen.dreamrift.own.larger"), OwnThings.MOVED, () -> this.order(OwnDesk.LARGER, s.size + 1)));
                k.active = s.tips >= s.nextTips && s.dreams >= s.nextDreams;
                k.setTooltip(Tooltip.of(Text.translatable("screen.dreamrift.own.larger.to", Text.translatable("screen.dreamrift.own.size." + Suite.SIZE[s.size + 1]), measure(s.size + 1), s.nextTips, s.nextDreams)));
            }
            int x = this.left + 8 + PLAN + 8, w = (W - 16 - PLAN - 8 - 3) / 2, y = this.top + H - 53;
            this.offer(x, y, w, new ItemStack(OwnThings.PLATE), "plate", s.plate, true, () -> this.order(OwnDesk.PLATE, 0));
            this.offer(x + w + 3, y, w, new ItemStack(OwnThings.SECOND_KEY), "second", s.second, s.keys.size() < s.keysMost, () -> this.order(OwnDesk.SECOND, 0));
            this.offer(x, y + 23, w, new ItemStack(OwnThings.KEY), "key", s.key, true, () -> this.order(OwnDesk.KEY, 0));
            this.offer(x + w + 3, y + 23, w, new ItemStack(HotelItems.DIGIT), "renumber", s.renumber, true, () -> this.order(OwnDesk.RENUMBER, 0));
        }

        private void offer(int x, int y, int w, ItemStack stack, String name, int price, boolean may, Runnable does) {
            Key k = new Key(320, 0, 35, 20, x, y, w, 20, Text.translatable("screen.dreamrift.own." + name), HotelSounds.TIPS, does);
            k.stack = stack;
            k.price = Integer.toString(price);
            k.active = may && this.sheet.tips >= price;
            k.setTooltip(Tooltip.of(Text.translatable("screen.dreamrift.own." + name + ".about")));
            this.addDrawableChild(k);
        }

        private static String measure(int size) {
            return Suite.WIDE[size] + "×" + Suite.DEEP[size] + "×" + Suite.HIGH[size];
        }

        /** Where the lines about the doors begin, and those about the keys. */
        private int doorsAt() {
            return this.top + 38;
        }

        private int keysAt() {
            return this.top + 88;
        }

        /** Which line has the little cross under this point: doors from 0, keys from 10; -1 for none. */
        private int cross(double x, double y) {
            int right = this.left + W - 24;
            if (x < right || x >= right + 11) {
                return -1;
            }
            for (int i = 0; i < this.sheet.doors.size(); i++) {
                if (y >= this.doorsAt() + i * 12 - 1 && y < this.doorsAt() + i * 12 + 10) {
                    return i;
                }
            }
            for (int i = 0; i < this.sheet.keys.size(); i++) {
                if (y >= this.keysAt() + i * 12 - 1 && y < this.keysAt() + i * 12 + 10) {
                    return 10 + i;
                }
            }
            return -1;
        }

        @Override
        public void tick() {
            if (this.askedFor > 0 && --this.askedFor == 0) {
                this.asked = -1;
            }
        }

        @Override
        public boolean mouseClicked(double x, double y, int button) {
            int at = this.cross(x, y);
            if (at >= 0) {
                this.client.getSoundManager().play(PositionedSoundInstance.master(HotelSounds.LAMP_CLICK, this.asked == at ? 0.8F : 1.2F, 0.5F));
                if (this.asked == at) {
                    // (taken back: a plate comes off its door, a key turns no more. So it is asked twice)
                    this.asked = -1;
                    this.order(at >= 10 ? OwnDesk.REVOKE : OwnDesk.UNHANG, at % 10);
                } else {
                    this.asked = at;
                    this.askedFor = 60;
                }
                return true;
            }
            return super.mouseClicked(x, y, button);
        }

        @Override
        public boolean keyPressed(int key, int scan, int modifiers) {
            if (this.client.options.inventoryKey.matchesKey(key, scan)) {
                this.close();
                return true;
            }
            return super.keyPressed(key, scan, modifiers);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }

        @Override
        public void render(DrawContext c, int mouseX, int mouseY, float delta) {
            this.renderBackground(c);
            Sheet s = this.sheet;
            c.drawTexture(SHEET, this.left, this.top, 0.0F, 0.0F, W, H, 512, 256);
            fit(c, this.textRenderer, Text.translatable("screen.dreamrift.own.title", Integer.toString(s.number), Text.translatable("screen.dreamrift.own.size." + Suite.SIZE[s.size])), this.left + 9, this.top + 6, 170, -1, GILT, true);
            this.count(c, new ItemStack(HotelItems.TIP), s.tips, this.left + W - 92, this.top + 2);
            this.count(c, new ItemStack(ModItems.DREAM), s.dreams, this.left + W - 48, this.top + 2);
            this.plan(c);
            if (s.size < 2) {
                this.takes(c, s);
            }
            // (in line with the red rules of the paper)
            int x = this.left + 8 + PLAN + 14, right = this.left + W - 14, over = this.cross(mouseX, mouseY);
            fit(c, this.textRenderer, Text.translatable("screen.dreamrift.own.doors"), x, this.top + 25, 110, -1, RED, false);
            fit(c, this.textRenderer, Text.translatable("screen.dreamrift.own.of", s.doors.size(), s.doorsMost), right, this.top + 25, 40, 1, PALE, false);
            for (int i = 0; i < Math.max(s.doorsMost, s.doors.size()) && i < 4; i++) {
                int y = this.doorsAt() + i * 12;
                if (i >= s.doors.size()) {
                    c.fill(x, y + 5, right - 14, y + 6, 0x30604028);
                    continue;
                }
                Hung h = s.doors.get(i);
                Text where = Text.translatable("screen.dreamrift.own.where", world(h.world), h.pos.getX(), h.pos.getY(), h.pos.getZ());
                fit(c, this.textRenderer, this.asked == i ? Text.translatable("screen.dreamrift.own.unhang") : where, x, y, right - 16 - x, -1, this.asked == i ? RED : h.settled ? INK : PALE, false);
                this.cross(c, right - 10, y - 1, over == i, this.asked == i);
            }
            fit(c, this.textRenderer, Text.translatable("screen.dreamrift.own.keys"), x, this.top + 75, 110, -1, RED, false);
            fit(c, this.textRenderer, Text.translatable("screen.dreamrift.own.of", s.keys.size(), s.keysMost), right, this.top + 75, 40, 1, PALE, false);
            for (int i = 0; i < Math.max(s.keysMost, s.keys.size()) && i < 4; i++) {
                int y = this.keysAt() + i * 12;
                if (i >= s.keys.size()) {
                    c.fill(x, y + 5, right - 14, y + 6, 0x30604028);
                    continue;
                }
                String who = s.keys.get(i);
                fit(c, this.textRenderer, this.asked == 10 + i ? Text.translatable("screen.dreamrift.own.revoke") : who.isEmpty() ? Text.translatable("screen.dreamrift.own.unused") : Text.literal(who), x, y, right - 16 - x, -1,
                    this.asked == 10 + i ? RED : who.isEmpty() ? PALE : INK, false);
                this.cross(c, right - 10, y - 1, over == 10 + i, this.asked == 10 + i);
            }
            super.render(c, mouseX, mouseY, delta);
            if (over >= 0 && over < 10 && over < s.doors.size() && !s.doors.get(over).settled && this.asked != over) {
                c.drawTooltip(this.textRenderer, Text.translatable("screen.dreamrift.own.fresh"), mouseX, mouseY);
            }
        }

        private void cross(DrawContext c, int x, int y, boolean over, boolean asked) {
            c.drawTexture(SHEET, x, y, 312.0F + (asked ? 24.0F : over ? 12.0F : 0.0F), 0.0F, 11, 11, 512, 256);
        }

        private void count(DrawContext c, ItemStack stack, int n, int x, int y) {
            c.drawItem(stack, x, y);
            fit(c, this.textRenderer, Text.literal(Integer.toString(n)), x + 18, y + 5, 26, -1, GILT, true);
        }

        /** What the next size takes, on the wood between the plan and the button; red is what one has too little of. */
        private void takes(DrawContext c, Sheet s) {
            String tips = Integer.toString(s.nextTips), dreams = Integer.toString(s.nextDreams);
            int a = s.nextTips > 0 ? 18 + this.textRenderer.getWidth(tips) : 0, b = s.nextDreams > 0 ? 18 + this.textRenderer.getWidth(dreams) : 0, gap = a > 0 && b > 0 ? 12 : 0;
            int x = this.left + 8 + (PLAN - a - b - gap) / 2, y = this.top + 24 + PLAN + 2;
            if (a > 0) {
                c.drawItem(new ItemStack(HotelItems.TIP), x, y);
                c.drawTextWithShadow(this.textRenderer, tips, x + 18, y + 5, s.tips >= s.nextTips ? GILT : SHORT);
            }
            if (b > 0) {
                c.drawItem(new ItemStack(ModItems.DREAM), x + a + gap, y);
                c.drawTextWithShadow(this.textRenderer, dreams, x + a + gap + 18, y + 5, s.dreams >= s.nextDreams ? GILT : SHORT);
            }
        }

        /** The three sizes one within another, as an architect draws them: the door is in the same place in all, and each grows away from it. */
        private void plan(DrawContext c) {
            int x = this.left + 8 + PLAN / 2, y = this.top + 24 + PLAN - 7;
            for (int size = 2; size >= 0; size--) {
                int w = Suite.WIDE[size] * 3 + 2, x0 = x - w / 2, y0 = y - w;
                boolean have = size <= this.sheet.size;
                if (size == this.sheet.size) {
                    c.fill(x0, y0, x0 + w, y, 0x38DCE8F6);
                }
                int color = 0xFF000000 | (have ? CHALK : 0x7E9CC4);
                for (int i = 0; i < w; i++) {
                    if (have || i % 5 < 3) {
                        c.fill(x0 + i, y0, x0 + i + 1, y0 + 1, color);
                        c.fill(x0, y0 + i, x0 + 1, y0 + i + 1, color);
                        c.fill(x0 + w - 1, y0 + i, x0 + w, y0 + i + 1, color);
                    }
                }
                Text says = Text.literal(measure(size));
                c.getMatrices().push();
                c.getMatrices().translate(x0 + 4, y0 + 4, 0.0F);
                float k = size == 0 ? 0.5F : 0.75F;
                c.getMatrices().scale(k, k, 1.0F);
                c.drawText(this.textRenderer, says, 0, 0, have ? CHALK : 0x9AB4D8, false);
                c.getMatrices().pop();
            }
            // the wall with the door in it
            int w = Suite.WIDE[Math.max(0, this.sheet.size)] * 3 + 2;
            c.fill(x - w / 2, y - 1, x - 2, y + 1, 0xFF000000 | CHALK);
            c.fill(x + 3, y - 1, x + (w + 1) / 2, y + 1, 0xFF000000 | CHALK);
            c.fill(x - 2, y - 6, x - 1, y, 0xFFF4DDA6);
            for (int i = 0; i < 5; i++) {
                c.fill(x - 1 + i, y - 6 + (int)Math.round(Math.sqrt(25 - (4 - i) * (4 - i)) * -1 + 5), x + i, y - 5 + (int)Math.round(Math.sqrt(25 - (4 - i) * (4 - i)) * -1 + 5), 0xFFF4DDA6);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ which door is it to be?

    record Way(Hung door, boolean here) {
    }

    /** The board beside the inner door for those who may use the ways of the staff: every door of theirs hangs on it, and the one they came by is marked. */
    static final class DoorsScreen extends Screen {
        private static final int W = 160;
        private final List<Way> ways;
        private int left, top, high;

        DoorsScreen(List<Way> ways) {
            super(Text.translatable("screen.dreamrift.own.staff"));
            this.ways = ways;
        }

        @Override
        protected void init() {
            this.high = 28 + 23 * this.ways.size();
            this.left = (this.width - W) / 2;
            this.top = (this.height - this.high) / 2;
            for (int i = 0; i < this.ways.size(); i++) {
                Way w = this.ways.get(i);
                int which = i;
                BlockPos at = w.door.pos;
                Key k = new Key(320, 0, 35, 20, this.left + 6, this.top + 22 + 23 * i, W - 12, 20, Text.translatable("screen.dreamrift.own.where", world(w.door.world), at.getX(), at.getY(), at.getZ()), HotelSounds.KEYS, () -> {
                    PacketByteBuf buf = PacketByteBufs.create();
                    buf.writeVarInt(which);
                    ClientPlayNetworking.send(OwnNet.LEAVE, buf);
                    this.close();
                });
                k.stack = new ItemStack(w.here ? OwnThings.KEY : OwnThings.PLATE);
                k.active = w.door.settled;
                if (w.here || !w.door.settled) {
                    k.setTooltip(Tooltip.of(Text.translatable(w.here ? "screen.dreamrift.own.staff.here" : "screen.dreamrift.own.fresh")));
                }
                this.addDrawableChild(k);
            }
        }

        @Override
        public boolean keyPressed(int key, int scan, int modifiers) {
            if (this.client.options.inventoryKey.matchesKey(key, scan)) {
                this.close();
                return true;
            }
            return super.keyPressed(key, scan, modifiers);
        }

        @Override
        public boolean shouldPause() {
            return false;
        }

        @Override
        public void render(DrawContext c, int mouseX, int mouseY, float delta) {
            this.renderBackground(c);
            // its head, as many rows as there are doors, and its foot
            c.drawTexture(SHEET, this.left, this.top, 352.0F, 0.0F, W, 21, 512, 256);
            for (int i = 0; i < this.ways.size(); i++) {
                c.drawTexture(SHEET, this.left, this.top + 21 + 23 * i, 352.0F, 21.0F, W, 23, 512, 256);
            }
            c.drawTexture(SHEET, this.left, this.top + this.high - 7, 352.0F, 44.0F, W, 7, 512, 256);
            fit(c, this.textRenderer, this.title, this.left + W / 2.0F, this.top + 7, W - 24, 0, GILT, true);
            super.render(c, mouseX, mouseY, delta);
        }
    }

    public static Screen ways() {
        return new DoorsScreen(List.of(new Way(new Hung("minecraft:overworld", new BlockPos(128, 71, -342), true), true), new Way(new Hung("minecraft:the_nether", new BlockPos(16, 40, -44), true), false),
            new Way(new Hung("minecraft:the_end", new BlockPos(-812, 64, 1290), false), false)));
    }

    /** For whoever takes pictures. */
    public static Screen shown(int number, int size) {
        return new SheetScreen(new Sheet(number, size, 40, 64, 57, 71, 4, 6, 10, 13, 3, 3, List.of(new Hung("minecraft:overworld", new BlockPos(128, 71, -342), true), new Hung("minecraft:the_nether", new BlockPos(16, 40, -44), false)),
            List.of("Alex", "")));
    }

    public static Screen asked(String number, int said) {
        return new NumberScreen(number, 0) {
            @Override
            protected void init() {
                super.init();
                if (!number.isEmpty()) {
                    this.answered(Integer.parseInt(number), said, false);
                }
            }
        };
    }
}
