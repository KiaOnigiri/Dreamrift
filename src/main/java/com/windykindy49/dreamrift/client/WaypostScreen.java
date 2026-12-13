package com.windykindy49.dreamrift.client;

import com.windykindy49.dreamrift.net.Net;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

/** Asks whoever has just set up a waypost what it is to be called; or whoever puts chalk to the floor of a ruin what they would write there. */
public class WaypostScreen extends Screen {
    private final BlockPos pos;
    private final String was;
    private TextFieldWidget field;

    private final net.minecraft.util.Identifier packet;
    private final int length;

    public WaypostScreen(BlockPos pos, String was) {
        this(pos, was, "screen.dreamrift.waypost", Net.WAYPOST, 24);
    }

    public WaypostScreen(BlockPos pos, String was, String title, net.minecraft.util.Identifier packet, int length) {
        super(Text.translatable(title));
        this.pos = pos;
        this.was = was;
        this.packet = packet;
        this.length = length;
    }

    @Override
    protected void init() {
        this.field = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, this.height / 2 - 10, 200, 20, this.title);
        this.field.setMaxLength(this.length);
        this.field.setText(this.was);
        this.addDrawableChild(this.field);
        this.setInitialFocus(this.field);
        this.addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, b -> this.done()).dimensions(this.width / 2 - 100, this.height / 2 + 18, 200, 20).build());
    }

    private void done() {
        String name = this.field.getText().strip();
        if (!name.isEmpty() && !name.equals(this.was)) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeBlockPos(this.pos);
            buf.writeString(name);
            ClientPlayNetworking.send(this.packet, buf);
        }
        this.close();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            this.done();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 30, 0xFFE08A);
        super.render(context, mouseX, mouseY, delta);
    }
}
