package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Ferry;
import com.windykindy49.dreamrift.deep.entity.FerrywomanEntity;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** What the ferrywoman has laid out on her bench: on the left what she can rivet to the bell, on the right what she gives for what. One press is one bargain. */
public final class FerryScreen extends Screen {
    static final Identifier SHEET = DeepClient.picture("gui/deep_ferry");
    private static final int WIDE = 280, HIGH = 220, ROW = 20, ROWS = 9, TOP = 34, LEFT = 8, RIGHT = 128, PART = 114, DEAL = 71;
    private final int her;
    private int blink;

    public FerryScreen(int her) {
        super(Text.translatable("screen.dreamrift.deep_ferry"));
        this.her = her;
    }

    /** She has given or made something: what is shown is as it is now. */
    void told() {
        this.blink = 8;
    }

    private int x() {
        return (this.width - WIDE) / 2;
    }

    private int y() {
        return (this.height - HIGH) / 2;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void tick() {
        if (this.blink > 0) {
            this.blink--;
        }
        if (this.client == null || this.client.player == null || this.client.world == null || !(this.client.world.getEntityById(this.her) instanceof FerrywomanEntity f) || f.squaredDistanceTo(this.client.player) > 100.0) {
            this.close();
        }
    }

    private int has(ItemStack what) {
        int n = 0;
        if (this.client != null && this.client.player != null) {
            for (int i = 0; i < this.client.player.getInventory().size(); i++) {
                ItemStack s = this.client.player.getInventory().getStack(i);
                n += s.isOf(what.getItem()) ? s.getCount() : 0;
            }
        }
        return n;
    }

    private boolean pays(ItemStack[] cost) {
        for (ItemStack s : cost) {
            if (this.has(s) < s.getCount()) {
                return false;
            }
        }
        return true;
    }

    /** 0 it is there already, 1 it can be made now, 2 one has not what it is made of, 3 it is not time for it yet. */
    private int stands(Ferry.Part p) {
        if ((DeepClient.parts & p.bit()) != 0) {
            return 0;
        }
        if (p.after() >= 0 && !DeepClient.gift(p.after()) || p.needs() != 0 && (DeepClient.parts & p.needs()) == 0) {
            return 3;
        }
        return this.pays(p.cost()) ? 1 : 2;
    }

    private boolean over(double mx, double my, int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + ROW - 1;
    }

    private int partX() {
        return this.x() + LEFT;
    }

    private int dealX(int i) {
        return this.x() + RIGHT + i / ROWS * (DEAL + 2);
    }

    private int rowY(int i) {
        return this.y() + TOP + i * ROW;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int x = this.x(), y = this.y();
        context.drawTexture(SHEET, x, y, 0, 0.0F, 0.0F, WIDE, HIGH, 512, 256);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, x + WIDE / 2, y + 7, 0xF2DFA8);
        context.drawText(this.textRenderer, Text.translatable("screen.dreamrift.deep_ferry.parts"), x + LEFT + 2, y + 23, 0xC8B48C, false);
        context.drawText(this.textRenderer, Text.translatable("screen.dreamrift.deep_ferry.deals"), x + RIGHT + 2, y + 23, 0xC8B48C, false);
        List<Text> tip = null;
        for (int i = 0; i < Ferry.PARTS.length; i++) {
            Ferry.Part p = Ferry.PARTS[i];
            int px = this.partX(), py = this.rowY(i), s = this.stands(p);
            boolean hot = this.over(mouseX, mouseY, px, py, PART);
            context.drawTexture(SHEET, px, py, 0, 284.0F, s == 1 ? hot ? 40.0F : 20.0F : 0.0F, PART, ROW - 1, 512, 256);
            context.drawTexture(SHEET, px + 2, py + 1, 0, 284.0F + i * 16, 64.0F, 16, 16, 512, 256);
            Text name = Text.translatable("part.dreamrift.deep." + p.id());
            context.drawText(this.textRenderer, this.textRenderer.trimToWidth(name.getString(), PART - 24), px + 21, py + 1, s == 0 ? 0x8FD8C0 : s == 3 ? 0x7A6E60 : 0xEAD9B4, false);
            if (s == 0) {
                context.drawText(this.textRenderer, Text.translatable("screen.dreamrift.deep_ferry.there"), px + 21, py + 10, 0x5F9C88, false);
            } else if (s == 3) {
                context.drawText(this.textRenderer, Text.translatable("screen.dreamrift.deep_ferry.later"), px + 21, py + 10, 0x5E554A, false);
            } else {
                int cx = px + 20;
                for (ItemStack c : p.cost()) {
                    this.little(context, c, cx, py + 9, this.has(c) >= c.getCount());
                    cx += 26;
                }
            }
            if (hot) {
                tip = new ArrayList<>();
                tip.add(name);
                for (net.minecraft.text.StringVisitable line : this.textRenderer.getTextHandler().wrapLines(Text.translatable("part.dreamrift.deep." + p.id() + ".tip").getString(), 180, net.minecraft.text.Style.EMPTY)) {
                    tip.add(Text.literal(line.getString()).formatted(Formatting.GRAY));
                }
                if (s == 3) {
                    boolean deed = p.after() >= 0 && !DeepClient.gift(p.after());
                    tip.add((deed ? Text.translatable("screen.dreamrift.deep_ferry.after." + p.after()) : Text.translatable("screen.dreamrift.deep_ferry.after_part", Text.translatable("part.dreamrift.deep." + Ferry.part(p.needs()).id()))).formatted(Formatting.RED));
                } else if (s != 0) {
                    this.costs(tip, p.cost());
                }
            }
        }
        for (int i = 0; i < Ferry.TRADES.length; i++) {
            Ferry.Trade t = Ferry.TRADES[i];
            int px = this.dealX(i), py = this.rowY(i % ROWS);
            boolean can = this.pays(t.in()), hot = this.over(mouseX, mouseY, px, py, DEAL);
            context.drawTexture(SHEET, px, py, 0, 400.0F, can ? hot ? 40.0F : 20.0F : 0.0F, DEAL, ROW - 1, 512, 256);
            int cx = px + 2 + (t.in().length == 1 ? 9 : 0);
            for (ItemStack c : t.in()) {
                context.drawItem(c, cx, py + 1);
                context.drawItemInSlot(this.textRenderer, c, cx, py + 1);
                cx += 17;
            }
            context.drawTexture(SHEET, px + 38, py + 6, 0, 480.0F, can ? 72.0F : 64.0F, 12, 8, 512, 256);
            context.drawItem(t.out(), px + 52, py + 1);
            context.drawItemInSlot(this.textRenderer, t.out(), px + 52, py + 1);
            if (!can) {
                context.getMatrices().push();
                context.getMatrices().translate(0.0F, 0.0F, 260.0F);
                context.fill(px + 1, py + 1, px + DEAL - 1, py + ROW - 2, 0x88181210);
                context.getMatrices().pop();
            }
            if (hot) {
                tip = new ArrayList<>(this.client == null ? List.of() : getTooltipFromItem(this.client, t.out()));
                this.costs(tip, t.in());
            }
        }
        super.render(context, mouseX, mouseY, delta);
        if (tip != null) {
            context.drawTooltip(this.textRenderer, tip, mouseX, mouseY);
        }
    }

    private void costs(List<Text> tip, ItemStack[] cost) {
        for (ItemStack c : cost) {
            int has = this.has(c);
            tip.add(Text.translatable("screen.dreamrift.deep_ferry.cost", c.getName(), Math.min(has, c.getCount()), c.getCount()).formatted(has >= c.getCount() ? Formatting.GRAY : Formatting.RED));
        }
    }

    /** What something costs, small: the thing at half its size and how many of it. */
    private void little(DrawContext context, ItemStack stack, int x, int y, boolean enough) {
        context.getMatrices().push();
        context.getMatrices().translate(x, y, 0.0F);
        context.getMatrices().scale(0.5F, 0.5F, 1.0F);
        context.drawItem(stack, 0, 0);
        context.getMatrices().pop();
        context.drawText(this.textRenderer, Integer.toString(stack.getCount()), x + 10, y + 1, enough ? 0x9FE0A0 : 0xD8785C, false);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < Ferry.PARTS.length; i++) {
            if (this.over(mx, my, this.partX(), this.rowY(i), PART) && this.stands(Ferry.PARTS[i]) == 1) {
                this.deal(true, i);
                return true;
            }
        }
        for (int i = 0; i < Ferry.TRADES.length; i++) {
            if (this.over(mx, my, this.dealX(i), this.rowY(i % ROWS), DEAL) && this.pays(Ferry.TRADES[i].in())) {
                this.deal(false, i);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    private void deal(boolean part, int index) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(part);
        buf.writeVarInt(index);
        ClientPlayNetworking.send(DeepNet.DEAL, buf);
        if (this.client != null) {
            this.client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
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
