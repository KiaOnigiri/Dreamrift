package com.windykindy49.dreamrift.bed.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.bed.BedSounds;
import com.windykindy49.dreamrift.bed.draw.AlbumItem;
import com.windykindy49.dreamrift.bed.draw.DrawNet;
import com.windykindy49.dreamrift.bed.draw.Leaf;
import com.windykindy49.dreamrift.bed.item.BedItems;
import java.util.ArrayDeque;
import java.util.Arrays;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/** The album, open: a leaf to draw on, the waxes one has beside it, and what one does with a drawing. The right button of the mouse rubs out. */
public class AlbumScreen extends Screen {
    private static final Identifier PICTURE = Dreamrift.id("textures/gui/bed_album.png"), WAXES = Dreamrift.id("textures/gui/bed_waxes.png");
    private static final int W = 240, H = 176, PX = 58, PY = 26, DOT = 4;
    /** The buttons on the right, from above: which picture, and the word for it. */
    private static final String[] DOES = {"thin", "middle", "thick", "fill", "undo", "clear", "tear"};
    private static final int[] ICON = {0, 1, 2, 3, 4, 5, 8};
    private final Hand hand;
    private final int has;
    private int page, wax = 6, wide = 1;
    private boolean fill;
    private byte[] leaf, sent;
    private final ArrayDeque<byte[]> before = new ArrayDeque<>();
    private int lastX = -1, lastY = -1, stroke = -1;
    private long scratched;

    /** Which stickers one has ever had: a bit for each. They have a page of their own after the last leaf. */
    private final int stickers;

    public AlbumScreen(Hand hand, int has, int stickers) {
        super(Text.translatable("item.dreamrift.bed_album"));
        this.hand = hand;
        this.has = has;
        this.stickers = stickers;
        if ((has >> this.wax & 1) == 0) {
            for (int i = 1; i <= 8; i++) {
                if ((has >> i & 1) != 0) {
                    this.wax = i;
                    break;
                }
            }
        }
        if ((has >> this.wax & 1) == 0) {
            this.wax = 0;
        }
    }

    private int left() {
        return (this.width - W) / 2;
    }

    private int top() {
        return (this.height - H) / 2;
    }

    @Override
    protected void init() {
        if (this.leaf == null) {
            this.turn(0);
        }
    }

    private ItemStack album() {
        ItemStack s = this.client.player.getStackInHand(this.hand);
        return s.isOf(BedItems.ALBUM) ? s : ItemStack.EMPTY;
    }

    /** Shows another leaf; what was drawn on this one is kept first. */
    private void turn(int to) {
        this.keep(false);
        this.page = Math.floorMod(to, AlbumItem.LEAVES + 1);
        this.leaf = this.album().isEmpty() || this.stuck() ? Leaf.blank() : AlbumItem.leaf(this.album(), this.page).clone();
        this.sent = this.leaf.clone();
        this.before.clear();
    }

    /** The last page is not for drawing on: the stickers are there. */
    private boolean stuck() {
        return this.page >= AlbumItem.LEAVES;
    }

    /** Which of them is under the mouse, or -1. */
    private int stickerAt(double mx, double my) {
        int x = (int)Math.floor((mx - this.left() - PX - 1) / 21.0), y = (int)Math.floor((my - this.top() - PY) / 32.0);
        // (a column for each of the rooms and one for the books and the friend; a row for each fear)
        return !this.stuck() || x < 0 || y < 0 || x > 5 || y > 3 ? -1 : x * 4 + y;
    }

    /** For tests and pictures of the mod: opened at once at such a page. */
    public void open(int page) {
        this.turn(page);
    }

    private void keep(boolean tear) {
        if (this.leaf == null || this.stuck() || !tear && Arrays.equals(this.leaf, this.sent)) {
            return;
        }
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(this.hand == Hand.MAIN_HAND);
        buf.writeVarInt(this.page);
        buf.writeBoolean(tear);
        buf.writeByteArray(this.leaf);
        ClientPlayNetworking.send(DrawNet.LEAF, buf);
        if (!this.album().isEmpty()) {
            // (the server says so too, but one may turn back to it sooner)
            AlbumItem.leaf(this.album(), this.page, tear ? Leaf.blank() : this.leaf);
        }
        this.sent = this.leaf.clone();
    }

    @Override
    public void removed() {
        this.keep(false);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    /** What lies on the leaf now, and what one draws with: for tests and pictures of the mod. */
    public byte[] leaf() {
        return this.leaf;
    }

    public void show(byte[] leaf, int wax, int wide) {
        this.leaf = leaf.clone();
        this.wax = wax;
        this.wide = wide;
    }

    // ------------------------------------------------------------------ drawing
    private void remember() {
        this.before.push(this.leaf.clone());
        while (this.before.size() > 40) {
            this.before.removeLast();
        }
    }

    private void dot(int x, int y, int with) {
        int r = this.wide == 0 ? 0 : this.wide == 1 ? 1 : 2;
        for (int j = -r; j <= r; j++) {
            for (int i = -r; i <= r; i++) {
                if (this.wide == 1 ? (i > 0 || j > 0) : i * i + j * j > r * r + 0.5) {
                    continue;
                }
                int px = x + i, py = y + j;
                if (px >= 0 && py >= 0 && px < Leaf.SIDE && py < Leaf.SIDE) {
                    this.leaf[py * Leaf.SIDE + px] = (byte)with;
                }
            }
        }
    }

    private void line(int x0, int y0, int x1, int y1, int with) {
        int n = Math.max(1, Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)));
        for (int k = 0; k <= n; k++) {
            this.dot(Math.round(x0 + (x1 - x0) * k / (float)n), Math.round(y0 + (y1 - y0) * k / (float)n), with);
        }
    }

    private void pour(int x, int y, int with) {
        int from = this.leaf[y * Leaf.SIDE + x];
        if (from == with) {
            return;
        }
        ArrayDeque<int[]> todo = new ArrayDeque<>();
        todo.add(new int[]{x, y});
        while (!todo.isEmpty()) {
            int[] p = todo.poll();
            if (p[0] < 0 || p[1] < 0 || p[0] >= Leaf.SIDE || p[1] >= Leaf.SIDE || this.leaf[p[1] * Leaf.SIDE + p[0]] != from) {
                continue;
            }
            this.leaf[p[1] * Leaf.SIDE + p[0]] = (byte)with;
            todo.add(new int[]{p[0] + 1, p[1]});
            todo.add(new int[]{p[0] - 1, p[1]});
            todo.add(new int[]{p[0], p[1] + 1});
            todo.add(new int[]{p[0], p[1] - 1});
        }
    }

    private void scratch() {
        long now = net.minecraft.util.Util.getMeasuringTimeMs();
        if (now - this.scratched > 130L) {
            this.scratched = now;
            this.client.getSoundManager().play(PositionedSoundInstance.master(BedSounds.CRAYON, 0.9F + (float)Math.random() * 0.3F, 0.22F));
        }
    }

    private int[] at(double mx, double my) {
        int x = (int)Math.floor((mx - this.left() - PX) / DOT), y = (int)Math.floor((my - this.top() - PY) / DOT);
        return new int[]{x, y};
    }

    private int button(double mx, double my) {
        double x = mx - this.left() - 206, y = my - this.top() - 22;
        int i = (int)Math.floor(y / 20.0);
        return x >= 0 && x < 20 && i >= 0 && i < DOES.length && y - i * 20 < 19 ? i : -1;
    }

    private int waxAt(double mx, double my) {
        double x = mx - this.left() - 10, y = my - this.top() - 24;
        int i = (int)Math.floor(y / 17.0);
        return x >= 0 && x < 34 && i >= 0 && i < 8 && y - i * 17 < 14 ? i + 1 : -1;
    }

    /** -1 for the arrow that turns back, 1 for the one that turns on, 0 for neither. */
    private int arrow(double mx, double my) {
        double x = mx - this.left(), y = my - this.top();
        return y < 160 || y >= 173 ? 0 : x >= 84 && x < 98 ? -1 : x >= 146 && x < 160 ? 1 : 0;
    }

    private void does(int i) {
        switch (i) {
            case 0, 1, 2 -> {
                this.wide = i;
                this.fill = false;
            }
            case 3 -> this.fill = !this.fill;
            case 4 -> {
                if (!this.before.isEmpty()) {
                    this.leaf = this.before.pop();
                }
            }
            case 5 -> {
                this.remember();
                this.leaf = Leaf.blank();
            }
            default -> {
                if (!Leaf.empty(this.leaf)) {
                    this.keep(true);
                    this.leaf = Leaf.blank();
                    this.sent = this.leaf.clone();
                    this.before.clear();
                }
            }
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int key) {
        int[] p = this.at(mx, my);
        if (!this.stuck() && p[0] >= 0 && p[1] >= 0 && p[0] < Leaf.SIDE && p[1] < Leaf.SIDE && key <= 1) {
            this.remember();
            this.stroke = key;
            int with = key == 1 ? 0 : this.wax;
            if (this.fill && key == 0) {
                this.pour(p[0], p[1], with);
                this.stroke = -1;
            } else {
                this.dot(p[0], p[1], with);
                this.lastX = p[0];
                this.lastY = p[1];
            }
            this.scratch();
            return true;
        }
        int b = this.button(mx, my), w = this.waxAt(mx, my), a = this.arrow(mx, my);
        if (b >= 0 && key == 0 && !this.stuck()) {
            this.does(b);
            this.click();
            return true;
        }
        if (w > 0 && key == 0 && (this.has >> w & 1) != 0) {
            this.wax = w;
            this.click();
            return true;
        }
        if (a != 0 && key == 0) {
            this.turn(this.page + a);
            this.client.getSoundManager().play(PositionedSoundInstance.master(BedSounds.PAPER, 1.1F, 0.5F));
            return true;
        }
        return super.mouseClicked(mx, my, key);
    }

    private void click() {
        this.client.getSoundManager().play(PositionedSoundInstance.master(BedSounds.PICK, 1.2F, 0.4F));
    }

    @Override
    public boolean mouseDragged(double mx, double my, int key, double dx, double dy) {
        if (this.stroke >= 0) {
            int[] p = this.at(mx, my);
            this.line(this.lastX, this.lastY, p[0], p[1], this.stroke == 1 ? 0 : this.wax);
            if (p[0] != this.lastX || p[1] != this.lastY) {
                this.scratch();
            }
            this.lastX = p[0];
            this.lastY = p[1];
            return true;
        }
        return super.mouseDragged(mx, my, key, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int key) {
        this.stroke = -1;
        return super.mouseReleased(mx, my, key);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double by) {
        this.turn(this.page + (by < 0.0 ? 1 : -1));
        return true;
    }

    @Override
    public boolean keyPressed(int code, int scan, int mods) {
        if (code == GLFW.GLFW_KEY_Z) {
            this.does(4);
            return true;
        }
        if (code == GLFW.GLFW_KEY_LEFT || code == GLFW.GLFW_KEY_RIGHT) {
            this.turn(this.page + (code == GLFW.GLFW_KEY_LEFT ? -1 : 1));
            return true;
        }
        if (this.client.options.inventoryKey.matchesKey(code, scan)) {
            this.close();
            return true;
        }
        return super.keyPressed(code, scan, mods);
    }

    // ------------------------------------------------------------------ what is seen
    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        this.renderBackground(c);
        int left = this.left(), top = this.top();
        c.drawTexture(PICTURE, left, top, 0, 0, W, H);
        for (int y = 0; y < Leaf.SIDE; y++) {
            for (int x = 0; x < Leaf.SIDE; x++) {
                if (this.leaf[y * Leaf.SIDE + x] != 0) {
                    int sx = left + PX + x * DOT, sy = top + PY + y * DOT;
                    c.fill(sx, sy, sx + DOT, sy + DOT, 0xFF000000 | Leaf.colour(this.leaf, x, y));
                }
            }
        }
        if (this.stuck()) {
            for (int n = 0; n < com.windykindy49.dreamrift.bed.other.Stickers.MANY; n++) {
                int sx = left + PX + 3 + n / 4 * 21, sy = top + PY + 8 + n % 4 * 32;
                boolean got = (this.stickers >> n & 1) != 0;
                if (got) {
                    c.drawTexture(Things5.sticker(n), sx, sy + (n * 5 % 3 - 1), 0, 0, 16, 16, 16, 16);
                } else {
                    // a place for one: four corners, as in every album
                    for (int k = 0; k < 4; k++) {
                        int cx = sx + (k & 1) * 13, cy = sy + (k >> 1) * 13;
                        c.fill(cx, cy + ((k >> 1) == 0 ? 0 : 2), cx + 3, cy + ((k >> 1) == 0 ? 1 : 3), 0x70806850);
                        c.fill(cx + ((k & 1) == 0 ? 0 : 2), cy, cx + ((k & 1) == 0 ? 1 : 3), cy + 3, 0x70806850);
                    }
                }
            }
        }
        // the waxes: the one in hand is drawn out of the tray
        RenderSystem.enableBlend();
        int over = this.waxAt(mx, my), b = this.button(mx, my), a = this.arrow(mx, my);
        for (int i = 1; i <= 8; i++) {
            boolean has = (this.has >> i & 1) != 0;
            int out = i == this.wax ? 8 : i == over && has ? 3 : 0;
            c.drawTexture(WAXES, left + 9 + out, top + 23 + (i - 1) * 17, has ? 0 : 32, (i - 1) * 16, 32, 16, 64, 256);
        }
        for (int i = 0; i < DOES.length; i++) {
            boolean down = i < 3 ? this.wide == i && !this.fill : i == 3 && this.fill;
            int x = left + 206, y = top + 22 + i * 20;
            c.drawTexture(PICTURE, x, y, 4 + (down ? 2 : i == b ? 1 : 0) * 24, 204, 20, 20);
            boolean may = !this.stuck() && (i == 4 ? !this.before.isEmpty() : i < 5 || !Leaf.empty(this.leaf));
            c.setShaderColor(1.0F, 1.0F, 1.0F, may ? 1.0F : 0.35F);
            RenderSystem.enableBlend();
            c.drawTexture(PICTURE, x + 4, y + 4 + (down ? 1 : 0), 4 + ICON[i] * 18, 184, 12, 13);
            c.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        c.drawTexture(PICTURE, left + 85, top + 161 + (a == -1 ? 1 : 0), 4 + 6 * 18, 184, 12, 13);
        c.drawTexture(PICTURE, left + 147, top + 161 + (a == 1 ? 1 : 0), 4 + 7 * 18, 184, 12, 13);
        String n = this.stuck() ? Integer.bitCount(this.stickers) + " / " + com.windykindy49.dreamrift.bed.other.Stickers.MANY : (this.page + 1) + " / " + AlbumItem.LEAVES;
        c.drawText(this.textRenderer, n, left + 122 - this.textRenderer.getWidth(n) / 2, top + 163, 0xFFF4ECD8, true);
        // where the wax would touch
        int[] p = this.at(mx, my);
        if (!this.stuck() && p[0] >= 0 && p[1] >= 0 && p[0] < Leaf.SIDE && p[1] < Leaf.SIDE) {
            int x = left + PX + p[0] * DOT, y = top + PY + p[1] * DOT;
            c.drawBorder(x - 1, y - 1, DOT + 2, DOT + 2, 0x90302840);
        }
        super.render(c, mx, my, delta);
        int on = this.stickerAt(mx, my);
        if (on >= 0) {
            if ((this.stickers >> on & 1) != 0) {
                c.drawTooltip(this.textRenderer, Text.translatable("bed.sticker." + com.windykindy49.dreamrift.bed.other.Stickers.id(on)), mx, my);
            }
        } else if (over > 0) {
            c.drawTooltip(this.textRenderer, new ItemStack(BedItems.CRAYONS[over - 1]).getName(), mx, my);
        } else if (b >= 0) {
            c.drawTooltip(this.textRenderer, Text.translatable("screen.dreamrift.bed_album." + DOES[b]), mx, my);
        }
    }
}
