package com.windykindy49.dreamrift.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.station.StationBlockEntity;
import com.windykindy49.dreamrift.station.StationScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** The screen every station shares: three places for things, the work going on, the result, and a line that says why the station stands idle when it does. */
public class StationScreen extends HandledScreen<StationScreenHandler> {
    private final Identifier texture;

    public StationScreen(StationScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.texture = Dreamrift.id("textures/gui/station_" + handler.kind.id + ".png");
        this.backgroundHeight = 166;
        this.playerInventoryTitleY = this.backgroundHeight - 94;
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int x = (this.width - this.backgroundWidth) / 2, y = (this.height - this.backgroundHeight) / 2;
        context.drawTexture(this.texture, x, y, 0, 0, this.backgroundWidth, this.backgroundHeight);
        int done = this.handler.progress() * 24 / this.handler.total();
        if (done > 0) {
            context.drawTexture(this.texture, x + 91, y + 35, 176, 0, Math.min(done, 24), 17);
        }
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        super.drawForeground(context, mouseX, mouseY);
        int status = this.handler.status();
        if (status == StationBlockEntity.BLOCKED || status == StationBlockEntity.SPENT || status == StationBlockEntity.FULL) {
            String key = status == StationBlockEntity.FULL ? "station.dreamrift.full" : "station.dreamrift." + this.handler.kind.id + (status == StationBlockEntity.SPENT ? ".spent" : ".blocked");
            Text line = Text.translatable(key);
            context.drawText(this.textRenderer, line, (this.backgroundWidth - this.textRenderer.getWidth(line)) / 2, 60, 0x8A4A5A, false);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        super.render(context, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
    }
}
