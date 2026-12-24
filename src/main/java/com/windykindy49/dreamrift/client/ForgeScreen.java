package com.windykindy49.dreamrift.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.forge.Forge;
import com.windykindy49.dreamrift.forge.ForgeBlock;
import com.windykindy49.dreamrift.net.Net;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** The screen of the oniric forge: the thing, the crystal, two places for catalysts, the thing as it will be, and a line that says how matters stand. */
public class ForgeScreen extends HandledScreen<ForgeBlock.Handler> {
    private static final Identifier TEXTURE = Dreamrift.id("textures/gui/oniric_forge.png");
    private ButtonWidget strike;

    public ForgeScreen(ForgeBlock.Handler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundHeight = 166;
        // the line that says how matters stand takes the place of the word over the pockets
        this.playerInventoryTitleY = 10000;
    }

    @Override
    protected void init() {
        super.init();
        this.strike = this.addDrawableChild(ButtonWidget.builder(Text.empty(), b -> {
            if (this.client != null && this.client.interactionManager != null) {
                this.client.interactionManager.clickButton(this.handler.syncId, 0);
            }
        }).dimensions(this.x + 114, this.y + 56, 56, 16).build());
        this.strike.visible = false;
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.drawTexture(TEXTURE, this.x, this.y, 0, 0, this.backgroundWidth, this.backgroundHeight);
        if (this.handler.status() == ForgeBlock.READY || this.handler.status() == ForgeBlock.READY_OTHERS) {
            // the arrow glows while the work waits for its owner's sleep
            context.drawTexture(TEXTURE, this.x + 98, this.y + 26, 176, 0, 24, 17);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        int status = this.handler.status();
        this.strike.visible = status == ForgeBlock.NOTCH || status == ForgeBlock.REMOVE;
        this.strike.setMessage(Text.translatable(status == ForgeBlock.REMOVE ? "forge.dreamrift.button.remove" : "forge.dreamrift.button.notch"));
        this.renderBackground(context);
        super.render(context, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        super.drawForeground(context, mouseX, mouseY);
        int status = this.handler.status();
        Text line = status == ForgeBlock.READY_OTHERS ? Text.translatable("forge.dreamrift.status." + status, this.handler.ownerName) : Text.translatable("forge.dreamrift.status." + status);
        int y = 56, colour = status == ForgeBlock.READY || status == ForgeBlock.NOTCH ? 0x2A7A7C : status == ForgeBlock.EMPTY || status == ForgeBlock.REMOVE ? 0x5A5470 : 0x8A4A5A;
        // beside the button the line has less room than under it
        int wide = this.strike.visible ? 104 : 160;
        String left = line.getString();
        while (!left.isEmpty()) {
            int end = this.textRenderer.getWidth(left) <= wide ? left.length() : this.textRenderer.getTextHandler().getTrimmedLength(left, wide, net.minecraft.text.Style.EMPTY);
            int gap = end >= left.length() ? end : left.lastIndexOf(' ', end);
            end = gap > 0 ? gap : Math.max(1, end);
            context.drawText(this.textRenderer, left.substring(0, end), 8, y, colour, false);
            left = left.substring(end).stripLeading();
            y += 9;
            wide = y >= 73 ? 160 : wide;
        }
    }

    // ------------------------------------------------------------------------------------------------ what a forged thing says of itself

    private static Text name(Forge.Prop prop) {
        MutableText name = Text.translatable("forge.dreamrift.property." + prop.id());
        if (prop.mob() != null) {
            EntityType<?> type = Registries.ENTITY_TYPE.getOrEmpty(new Identifier(prop.mob())).orElse(null);
            name = Text.translatable("forge.dreamrift.property." + prop.id() + ".of", type == null ? Text.literal(prop.mob()) : type.getName());
        }
        return name.formatted(prop.big() ? Formatting.GOLD : Formatting.AQUA);
    }

    /** Adds to the tooltip of a thing its sockets, the properties in them, and how far it is from opening the next socket by doing. */
    public static void tooltip(ItemStack stack, List<Text> lines) {
        if (!stack.hasNbt() || !stack.getNbt().contains(Forge.TAG)) {
            return;
        }
        int sockets = Forge.sockets(stack), used = Forge.used(stack);
        List<Forge.Prop> props = Forge.props(stack);
        int at = Math.min(lines.size(), 1);
        if (sockets > 0 || !props.isEmpty()) {
            StringBuilder row = new StringBuilder();
            for (int i = 0; i < Forge.MOST; i++) {
                row.append(i < used ? "◆" : i < sockets ? "◇" : "·").append(i < Forge.MOST - 1 ? " " : "");
            }
            lines.add(at++, Text.translatable("forge.dreamrift.sockets", row.toString()).formatted(Formatting.DARK_AQUA));
        }
        for (Forge.Prop prop : props) {
            lines.add(at++, Text.literal(" ").append(name(prop)));
            lines.add(at++, Text.literal("  ").append(Text.translatable("forge.dreamrift.property." + prop.id() + ".does")).formatted(Formatting.GRAY));
        }
        if (Forge.count(stack, "spent") > 0) {
            lines.add(at++, Text.translatable("forge.dreamrift.spent").formatted(Formatting.DARK_GRAY));
        }
        if (sockets < Forge.MOST && Forge.forgeable(stack)) {
            Text next = null;
            if (sockets == 0 && Forge.count(stack, "sleeps") > 0) {
                next = Text.translatable("forge.dreamrift.deed.sleeps", Forge.count(stack, "sleeps"), Forge.SLEEPS);
            } else if (sockets == 1) {
                Forge.Deed deed = Forge.deedOf(stack);
                next = Text.translatable("forge.dreamrift.deed." + deed.key, Forge.count(stack, deed.key), deed.need());
            } else if (sockets == 2) {
                next = Text.translatable("forge.dreamrift.deed.boss");
            }
            if (next != null) {
                lines.add(at, Text.translatable("forge.dreamrift.deed", sockets + 1, next).formatted(Formatting.DARK_GRAY));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the step on air

    private static boolean jumpWas;
    private static int rest;

    /** A second press of the jump key while in the air, in boots that can step on it, asks the server for the step. */
    public static void airStep(MinecraftClient client) {
        if (rest > 0) {
            rest--;
        }
        if (client.player == null) {
            jumpWas = false;
            return;
        }
        boolean jump = client.options.jumpKey.isPressed();
        if (jump && !jumpWas && rest == 0 && !client.player.isOnGround() && !client.player.getAbilities().flying && !client.player.isTouchingWater() && !client.player.hasVehicle()
            && client.currentScreen == null && Forge.has(client.player, "air_step")) {
            ClientPlayNetworking.send(Net.AIR_STEP, PacketByteBufs.create());
            rest = 20;
        }
        jumpWas = jump;
    }
}
