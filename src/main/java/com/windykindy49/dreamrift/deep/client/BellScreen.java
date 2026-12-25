package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.BellPanel;
import com.windykindy49.dreamrift.deep.Deep;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.Diver;
import com.windykindy49.dreamrift.deep.Photos;
import com.windykindy49.dreamrift.deep.entity.BellEntity;
import com.windykindy49.dreamrift.deep.item.DeepItems;
import com.windykindy49.dreamrift.deep.net.DeepNet;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** The board in the bell: the shelf with photographs and what they keep, and the buoys one may begin from while it hangs at the pier. */
final class BellScreen extends HandledScreen<BellPanel> {
    static final Identifier SHEET = DeepClient.picture("gui/deep_bell");
    /** The switch of the sounder: where it stands on the board, and how large it is. */
    private static final int SWITCH_X = 145, SWITCH_Y = 7, SWITCH_W = 24, SWITCH_H = 14;
    private final List<ButtonWidget> buoys = new ArrayList<>();
    private ButtonWidget listens;

    BellScreen(BellPanel panel, PlayerInventory pockets, Text title) {
        super(panel, pockets, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 190;
        this.playerInventoryTitleY = 99;
        this.titleX = 34;
        this.titleY = 9;
    }

    private BellEntity bell() {
        return this.client != null && this.client.world != null && this.client.world.getEntityById(this.handler.bell) instanceof BellEntity b ? b : null;
    }

    @Override
    protected void init() {
        super.init();
        this.buoys.clear();
        for (int i = 0; i < Deep.LAYERS; i++) {
            int layer = i, at = i < this.handler.buoys.length ? this.handler.buoys[i] : 0;
            Text says = at > 0 ? Text.literal(Integer.toString(Deep.depth(at))) : Text.translatable("screen.dreamrift.deep_bell.none");
            ButtonWidget b = ButtonWidget.builder(says, w -> {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeVarInt(DeepNet.FROM + layer);
                ClientPlayNetworking.send(DeepNet.BELL, buf);
                this.close();
            }).dimensions(this.x + 33 + i * 27, this.y + 83, 26, 13).build();
            this.buoys.add(this.addDrawableChild(b));
        }
        this.listens = this.addDrawableChild(new ButtonWidget(this.x + SWITCH_X, this.y + SWITCH_Y, SWITCH_W, SWITCH_H, Text.translatable("part.dreamrift.deep.sonar"), w -> {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeVarInt(DeepNet.LISTEN);
            ClientPlayNetworking.send(DeepNet.BELL, buf);
        }, say -> say.get()) {
            @Override
            protected void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
                BellEntity bell = BellScreen.this.bell();
                context.drawTexture(SHEET, this.getX(), this.getY(), 176, bell != null && bell.listens() ? 32 : 48, SWITCH_W, SWITCH_H);
                if (this.isSelected()) {
                    context.drawBorder(this.getX(), this.getY(), SWITCH_W, SWITCH_H, 0xFFFFFFFF);
                }
            }
        });
        this.told();
    }

    private void told() {
        BellEntity bell = this.bell();
        for (int i = 0; i < this.buoys.size(); i++) {
            int at = i < this.handler.buoys.length ? this.handler.buoys[i] : 0;
            this.buoys.get(i).active = at > 0 && bell != null && bell.docked() && bell.at(0) == this.client.player && Deep.depth(at) <= bell.bottom();
        }
        this.listens.visible = bell != null && bell.has(Diver.SONAR);
    }

    @Override
    protected void handledScreenTick() {
        super.handledScreenTick();
        this.told();
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.drawTexture(SHEET, this.x, this.y, 0, 0, this.backgroundWidth, this.backgroundHeight);
        // places on the shelf there are no boards for yet
        for (int i = this.handler.open; i < Diver.SLOTS; i++) {
            context.drawTexture(SHEET, this.x + BellPanel.SHELF_X - 1 + i * BellPanel.STEP, this.y + BellPanel.SHELF_Y - 1, 176, 0, 18, 18);
        }
        for (int i = 0; i < this.handler.open; i++) {
            int faded = this.handler.photo(i).isEmpty() ? 0 : this.handler.faded(i);
            int x = this.x + BellPanel.SHELF_X + i * BellPanel.STEP, y = this.y + BellPanel.SHELF_Y + 19;
            if (!this.handler.photo(i).isEmpty()) {
                // how much of it there still is
                context.fill(x, y, x + 16, y + 2, 0xFF241A12);
                context.fill(x, y, x + Math.max(0, 16 * (100 - faded) / 100), y + 2, faded > 75 ? 0xFFC0593B : 0xFF7DC4B4);
            }
        }
        // the glass at the side: how deep, and how deep one may
        BellEntity bell = this.bell();
        if (bell != null) {
            int deepest = Deep.LAYER * Deep.LAYERS, top = this.y + 16, high = 74, x = this.x + 12;
            int limit = high * bell.bottom() / deepest, now = (int)(high * Math.min(deepest, Math.max(0.0, Deep.SURFACE - bell.getY())) / deepest);
            context.fill(x, top + limit, x + 8, top + high, 0xB0080A12);
            context.fill(x - 1, top + limit, x + 9, top + limit + 1, 0xFFC0392B);
            context.drawTexture(SHEET, x - 2, top + now - 3, 176, 18, 12, 7);
        }
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        context.drawText(this.textRenderer, this.title, this.titleX, this.titleY, 0xF2DFA8, false);
        context.drawText(this.textRenderer, this.playerInventoryTitle, this.playerInventoryTitleX, this.playerInventoryTitleY, 0xC8B48C, false);
        int holds = 0;
        for (int i = 0; i < this.handler.open; i++) {
            ItemStack photo = this.handler.photo(i);
            if (photo.isOf(DeepThings.PHOTO) && this.handler.faded(i) < 100) {
                holds |= Photos.holds(photo);
            }
        }
        Text keeps = DeepItems.keeps(holds);
        Text line = keeps == null ? Text.translatable("screen.dreamrift.deep_bell.nothing") : Text.translatable("screen.dreamrift.deep_bell.keeps", keeps);
        int y = 53;
        for (net.minecraft.text.OrderedText part : this.textRenderer.wrapLines(line, 134)) {
            if (y < 80) {
                context.drawText(this.textRenderer, part, 34, y, keeps == null ? 0x8C7C64 : 0xA8E0D4, false);
                y += 9;
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        super.render(context, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
        if (this.listens.visible && this.listens.isMouseOver(mouseX, mouseY)) {
            BellEntity bell = this.bell();
            context.drawTooltip(this.textRenderer, ScreenTexts.composeGenericOptionText(this.listens.getMessage(), bell != null && bell.listens() ? ScreenTexts.ON : ScreenTexts.OFF), mouseX, mouseY);
        }
        for (int i = 0; i < this.buoys.size(); i++) {
            int at = i < this.handler.buoys.length ? this.handler.buoys[i] : 0;
            if (this.buoys.get(i).isMouseOver(mouseX, mouseY)) {
                context.drawTooltip(this.textRenderer, at > 0 ? Text.translatable("screen.dreamrift.deep_bell.from.tip", i + 1, Deep.depth(at)) : Text.translatable("screen.dreamrift.deep_bell.none.tip", i + 1), mouseX, mouseY);
            }
        }
    }
}
