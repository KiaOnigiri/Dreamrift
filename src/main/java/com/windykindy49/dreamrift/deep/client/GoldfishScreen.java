package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.Ferry;
import com.windykindy49.dreamrift.deep.entity.GoldfishEntity;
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

/** What the goldfish has to sell. It is shown for as long as the fish knows whom it is showing it to: bubbles rise at the side of the bowl, and with the last of them it has forgotten. */
public final class GoldfishScreen extends Screen {
    static final Identifier SHEET = DeepClient.picture("gui/deep_goldfish");
    private static final int WIDE = 176, HIGH = 92, CARD = 50, TALL = 54, LEFT = 9, TOP = 24, GAP = 4, BUBBLES = 12;
    private final int fish, lasts;
    private int age;

    public GoldfishScreen(int fish, int left) {
        super(Text.translatable("entity.dreamrift.deep_goldfish"));
        this.fish = fish;
        this.lasts = Math.max(1, left);
    }

    private int x() {
        return (this.width - WIDE) / 2;
    }

    private int y() {
        return (this.height - HIGH) / 2 + 24;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void tick() {
        if (++this.age >= this.lasts || this.client == null || this.client.world == null || !(this.client.world.getEntityById(this.fish) instanceof GoldfishEntity)) {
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

    private boolean pays(Ferry.Trade t) {
        for (ItemStack s : t.in()) {
            if (this.has(s) < s.getCount()) {
                return false;
            }
        }
        return true;
    }

    private int cardX(int i) {
        return this.x() + LEFT + i * (CARD + GAP);
    }

    private int cardY() {
        return this.y() + TOP;
    }

    private boolean over(double mx, double my, int i) {
        return mx >= this.cardX(i) && mx < this.cardX(i) + CARD && my >= this.cardY() && my < this.cardY() + TALL;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = this.x(), y = this.y();
        context.drawTexture(SHEET, x, y, 0, 0.0F, 0.0F, WIDE, HIGH, 256, 256);
        context.drawText(this.textRenderer, this.title, x + 9, y + 8, 0xF6D9A0, false);
        // its memory, bubble by bubble
        float left = 1.0F - (this.age + delta) / this.lasts;
        for (int i = 0; i < BUBBLES; i++) {
            float k = left * BUBBLES - i;
            int frame = k >= 1.0F ? 0 : k > 0.0F ? 1 : 2;
            context.drawTexture(SHEET, x + WIDE - 9 - (BUBBLES - i) * 6, y + 8 + (i % 2), 0, 180.0F + frame * 8, 0.0F, 7, 7, 256, 256);
        }
        List<Text> tip = null;
        for (int i = 0; i < GoldfishEntity.SELLS.length; i++) {
            Ferry.Trade t = GoldfishEntity.SELLS[i];
            boolean can = this.pays(t), hot = this.over(mouseX, mouseY, i);
            int cx = this.cardX(i), cy = this.cardY();
            context.drawTexture(SHEET, cx, cy, 0, (can ? hot ? 2 : 1 : 0) * 52.0F, 96.0F, CARD, TALL, 256, 256);
            context.getMatrices().push();
            context.getMatrices().translate(cx + 9, cy + 1, 0.0F);
            context.getMatrices().scale(2.0F, 2.0F, 1.0F);
            context.drawItem(t.out(), 0, 0);
            context.getMatrices().pop();
            if (t.out().getCount() > 1) {
                context.getMatrices().push();
                context.getMatrices().translate(0.0F, 0.0F, 300.0F);
                String many = Integer.toString(t.out().getCount());
                context.drawTextWithShadow(this.textRenderer, many, cx + 43 - this.textRenderer.getWidth(many), cy + 25, 0xFFFFFF);
                context.getMatrices().pop();
            }
            int px = cx + (CARD - t.in().length * 18) / 2 + 1;
            for (ItemStack c : t.in()) {
                context.drawItem(c, px, cy + 35);
                context.drawItemInSlot(this.textRenderer, c, px, cy + 35);
                px += 18;
            }
            if (hot) {
                tip = new ArrayList<>(this.client == null ? List.of() : getTooltipFromItem(this.client, t.out()));
                for (ItemStack c : t.in()) {
                    int has = this.has(c);
                    tip.add(Text.translatable("screen.dreamrift.deep_ferry.cost", c.getName(), Math.min(has, c.getCount()), c.getCount()).formatted(has >= c.getCount() ? Formatting.GRAY : Formatting.RED));
                }
            }
        }
        super.render(context, mouseX, mouseY, delta);
        if (tip != null) {
            context.drawTooltip(this.textRenderer, tip, mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < GoldfishEntity.SELLS.length; i++) {
            if (this.over(mx, my, i) && this.pays(GoldfishEntity.SELLS[i])) {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeVarInt(this.fish);
                buf.writeVarInt(i);
                ClientPlayNetworking.send(DeepNet.ASK_FISH, buf);
                if (this.client != null) {
                    this.client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                }
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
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
