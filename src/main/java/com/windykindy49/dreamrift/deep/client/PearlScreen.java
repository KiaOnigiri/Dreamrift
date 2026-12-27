package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.wakeful.Memories;
import com.windykindy49.dreamrift.deep.wakeful.Named;
import com.windykindy49.dreamrift.deep.wakeful.PearlPanel;
import com.windykindy49.dreamrift.deep.wakeful.Wake;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** The pearl table: on the left the shell with the thing in it and the pearls beside it; on the right what it has lived through, what it remembers, and what it may remember next. */
final class PearlScreen extends HandledScreen<PearlPanel> {
    static final Identifier SHEET = DeepClient.picture("gui/deep_pearl_table");
    private static final int WIDE = 286, HIGH = 218, SIDE = 102, RIGHT = 172, CARD = 32, CARDS = 33, ROW = 19, BUTTON_X = 14, BUTTON_Y = 94, BUTTON_W = 74, BUTTON_H = 15;

    /** What the server last told of one's things. */
    static ItemStack lies = ItemStack.EMPTY;
    static boolean works, awake;
    static int deeds, next;
    static final List<int[]> OFFERS = new ArrayList<>();
    static final List<Object[]> ALL = new ArrayList<>();
    /** One has asked to let it sleep, and is asked whether one means it; and which of those in the list, or -1 for the one that lies here. */
    private int sure, sureOf = -1;

    PearlScreen(PearlPanel panel, PlayerInventory pockets, Text title) {
        super(panel, pockets, title);
        this.backgroundWidth = WIDE;
        this.backgroundHeight = HIGH;
        this.titleX = 9;
        this.titleY = 8;
    }

    @Override
    protected void handledScreenTick() {
        super.handledScreenTick();
        if (this.sure > 0) {
            this.sure--;
        }
    }

    private static Text say(String key, Object... with) {
        return Text.translatable("screen.dreamrift.deep_pearl." + key, with);
    }

    /** 0 nothing to be done, 1 it can be woken, 2 it is awake and could be let sleep. */
    private int asks() {
        ItemStack thing = this.handler.thing();
        return thing.isEmpty() ? 0 : awake ? 2 : works && Wake.can(thing) && !Wake.awake(thing) && ALL.size() < Wake.MOST && this.handler.pearls() >= Wake.PEARLS ? 1 : 0;
    }

    private boolean overButton(double mx, double my) {
        return mx >= this.x + BUTTON_X && mx < this.x + BUTTON_X + BUTTON_W && my >= this.y + BUTTON_Y && my < this.y + BUTTON_Y + BUTTON_H;
    }

    private int cardY(int i) {
        return this.y + CARDS + i * CARD;
    }

    private int card(double mx, double my) {
        for (int i = 0; i < OFFERS.size(); i++) {
            if (mx >= this.x + SIDE && mx < this.x + SIDE + RIGHT && my >= this.cardY(i) && my < this.cardY(i) + CARD - 1) {
                return i;
            }
        }
        return -1;
    }

    /** Why what lies here is not to be woken, or null. */
    private Text why() {
        ItemStack thing = this.handler.thing();
        return thing.isEmpty() ? null : Wake.awake(thing) ? say("strange") : ALL.size() < Wake.MOST && !works ? say("below") : null;
    }

    /** Where the list of those that are awake begins. */
    private int listY() {
        Text why = this.why();
        return why == null ? 28 : 34 + 9 * Math.min(4, this.textRenderer.wrapLines(why, RIGHT - 4).size());
    }

    /** Which of those in the list one points at, or -1. There is a list as long as none of them lies here. */
    private int row(double mx, double my) {
        if (awake && !this.handler.thing().isEmpty() || mx < this.x + SIDE || mx >= this.x + SIDE + RIGHT) {
            return -1;
        }
        int i = MathHelper.floor((my - this.y - this.listY() + 1.0) / ROW);
        return i >= 0 && i < ALL.size() ? i : -1;
    }

    private boolean chooses() {
        return awake && works && !OFFERS.isEmpty() && !this.handler.thing().isEmpty();
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.drawTexture(SHEET, this.x, this.y, 0, 0.0F, 0.0F, WIDE, HIGH, 512, 512);
        for (int i = 0; i < Wake.PEARLS; i++) {
            // a dent for each pearl it takes, filled as they lie there
            context.drawTexture(SHEET, this.x + 36 + i * 11, this.y + 82, 0, this.handler.pearls() > i ? 9.0F : 0.0F, 220.0F, 8, 8, 512, 512);
        }
        int asks = this.asks();
        boolean hot = asks != 0 && this.overButton(mouseX, mouseY);
        context.drawTexture(SHEET, this.x + BUTTON_X, this.y + BUTTON_Y, 0, 0.0F, 230.0F + (asks == 0 ? 0 : hot ? 32 : 16), BUTTON_W, BUTTON_H, 512, 512);
        if (awake && !this.handler.thing().isEmpty()) {
            int w = next > 0 ? MathHelper.clamp(RIGHT * deeds / next, 0, RIGHT) : RIGHT;
            context.drawTexture(SHEET, this.x + SIDE, this.y + 25, 0, 0.0F, 280.0F, RIGHT, 5, 512, 512);
            context.drawTexture(SHEET, this.x + SIDE, this.y + 25, 0, 0.0F, 286.0F, w, 5, 512, 512);
            if (this.chooses()) {
                int over = this.card(mouseX, mouseY);
                for (int i = 0; i < OFFERS.size(); i++) {
                    context.drawTexture(SHEET, this.x + SIDE, this.cardY(i), 0, 0.0F, i == over ? 324.0F : 292.0F, RIGHT, CARD - 1, 512, 512);
                }
            }
        }
    }

    private String fit(Text text, int wide) {
        String s = text.getString();
        return this.textRenderer.getWidth(s) <= wide ? s : this.textRenderer.trimToWidth(s, wide - this.textRenderer.getWidth("...")) + "...";
    }

    private int lines(DrawContext context, Text text, int x, int y, int wide, int colour, int most) {
        for (OrderedText line : this.textRenderer.wrapLines(text, wide)) {
            if (most-- <= 0) {
                break;
            }
            context.drawText(this.textRenderer, line, x, y, colour, false);
            y += 9;
        }
        return y;
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        ItemStack thing = this.handler.thing();
        context.drawText(this.textRenderer, this.fit(this.title, 88), this.titleX, this.titleY, 0x3A4A56, false);
        int asks = this.asks();
        Text button = asks == 2 ? say(this.sure > 0 && this.sureOf < 0 ? "sure" : "sleep") : say("wake");
        context.drawText(this.textRenderer, this.fit(button, BUTTON_W - 4), BUTTON_X + (BUTTON_W - Math.min(BUTTON_W - 4, this.textRenderer.getWidth(button))) / 2, BUTTON_Y + 4, asks == 0 ? 0x8A969A : asks == 2 ? 0x7A2E34 : 0x1E4A46, false);
        int x = SIDE + 1;
        if (thing.isEmpty() || !awake) {
            this.others(context, x, this.row(mouseX, mouseY));
            return;
        }
        context.drawText(this.textRenderer, this.fit(thing.getName(), RIGHT - 60), x, 14, 0x2A3A48, false);
        Text lived = next > 0 ? Text.literal(deeds + "/" + next) : Text.literal(Integer.toString(deeds));
        context.drawText(this.textRenderer, lived, SIDE + RIGHT - this.textRenderer.getWidth(lived), 14, 0x4A7A78, false);
        List<String> has = Wake.memories(thing);
        if (this.chooses()) {
            for (int i = 0; i < OFFERS.size(); i++) {
                Memories m = Memories.values()[OFFERS.get(i)[0]];
                int y = this.cardY(i) - this.y;
                Text comes = m.comes(OFFERS.get(i)[1]);
                int w = Math.min(100, this.textRenderer.getWidth(comes));
                context.drawText(this.textRenderer, this.fit(m.title(), RIGHT - 10 - w), x + 3, y + 3, 0x24405A, false);
                context.drawText(this.textRenderer, this.fit(comes, 100), SIDE + RIGHT - 4 - w, y + 3, 0x6E8A8C, false);
                this.lines(context, m.tells(), x + 3, y + 12, RIGHT - 8, 0x3E5A60, 2);
            }
            return;
        }
        int y = 36;
        for (String id : has) {
            Memories m = Memories.of(id);
            if (m != null) {
                context.drawText(this.textRenderer, this.fit(m.title(), RIGHT - 4), x, y, 0x24405A, false);
                y = this.lines(context, m.tells(), x, y + 9, RIGHT - 4, 0x4E6A6E, 2) + 3;
            }
        }
        Text more = has.size() >= 3 ? null : !works && next > 0 && deeds >= next ? say("below") : next > 0 && deeds >= next ? say("nothing") : null;
        if (more != null && y < 118) {
            this.lines(context, more, x, y, RIGHT - 4, 0x6E7E82, (127 - y) / 9);
        }
    }

    /** Nothing lies there, or something that is not awake: who is awake already, and why this one is not to be. The one that is pointed at can be let sleep from here, wherever it is. */
    private void others(DrawContext context, int x, int over) {
        Text why = this.why();
        if (why != null) {
            this.lines(context, why, x, 16, RIGHT - 4, 0x3E4E58, 4);
        }
        int y = this.listY();
        context.drawText(this.textRenderer, say("awake", ALL.size(), Wake.MOST), x, y - 12, 0x4A7A78, false);
        for (int i = 0; i < ALL.size(); i++, y += ROW) {
            Object[] one = ALL.get(i);
            Text go = i == over ? say(this.sure > 0 && this.sureOf == i ? "sure" : "sleep") : null;
            int w = go == null ? 0 : this.textRenderer.getWidth(go) + 7;
            if (go != null) {
                context.fill(x - 2, y - 1, SIDE + RIGHT, y + ROW - 2, 0x2A4A7A78);
                context.drawText(this.textRenderer, go, SIDE + RIGHT - w + 3, y + 4, 0x7A2E34, false);
            }
            ItemStack like = new ItemStack(Registries.ITEM.get(new Identifier((String)one[0])));
            context.drawItem(like, x, y);
            context.drawText(this.textRenderer, this.fit(like.getName(), RIGHT - 26 - w), x + 20, y, 0x2A3A48, false);
            context.drawText(this.textRenderer, this.fit(say("one", one[1], one[2]), RIGHT - 26 - w), x + 20, y + 9, 0x6E8A8C, false);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        super.render(context, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
        int over = this.chooses() ? this.card(mouseX, mouseY) : -1;
        if (over >= 0) {
            Memories m = Memories.values()[OFFERS.get(over)[0]];
            List<OrderedText> tip = new ArrayList<>();
            tip.add(m.title().asOrderedText());
            tip.addAll(this.textRenderer.wrapLines(m.tells().copy().formatted(Formatting.GRAY), 190));
            tip.addAll(this.textRenderer.wrapLines(m.comes(OFFERS.get(over)[1]).copy().formatted(Formatting.DARK_AQUA), 190));
            context.drawOrderedTooltip(this.textRenderer, tip, mouseX, mouseY);
        }
    }

    private void press(int id) {
        if (this.client != null && this.client.interactionManager != null) {
            this.client.interactionManager.clickButton(this.handler.syncId, id);
            this.client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.master(net.minecraft.sound.SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (this.overButton(mx, my) && this.asks() != 0) {
            if (this.asks() == 1) {
                this.press(PearlPanel.WAKE);
            } else if (this.sure > 0 && this.sureOf < 0) {
                this.sure = 0;
                this.press(PearlPanel.SLEEP);
            } else {
                this.sure = 60;
                this.sureOf = -1;
            }
            return true;
        }
        int row = this.row(mx, my);
        if (row >= 0) {
            if (this.sure > 0 && this.sureOf == row) {
                this.sure = 0;
                this.press(PearlPanel.LET_GO + row);
            } else {
                this.sure = 60;
                this.sureOf = row;
            }
            return true;
        }
        int over = this.chooses() ? this.card(mx, my) : -1;
        if (over >= 0) {
            this.press(PearlPanel.CHOOSE + OFFERS.get(over)[0]);
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    /** On a woken thing stands what it remembers, a line for each, as with enchantments; and whom it knows. */
    static void register() {
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, context, lines) -> {
            if (!Wake.awake(stack)) {
                return;
            }
            List<Text> own = new ArrayList<>();
            List<String> has = Wake.memories(stack);
            if (has.isEmpty()) {
                own.add(Text.translatable("tooltip.dreamrift.deep_wake.awake").formatted(Formatting.GRAY));
            }
            for (String id : has) {
                Memories m = Memories.of(id);
                if (m != null) {
                    own.add(Text.translatable("tooltip.dreamrift.deep_wake.line", m.title(), m.tells()).formatted(Formatting.GRAY));
                }
            }
            Memories name = Wake.name(stack) == null ? null : Memories.of(Wake.name(stack));
            if (name != null) {
                own.add(0, Text.translatable("tooltip.dreamrift.deep_wake.name", name.named()).formatted(Formatting.GRAY));
                Wake.Kind kind = Wake.Kind.of(stack);
                if (kind != null) {
                    own.add(Text.translatable("tooltip.dreamrift.deep_wake.can", Named.tells(kind)).formatted(Formatting.GRAY));
                }
            }
            if (has.size() >= 2) {
                own.add(Text.translatable("tooltip.dreamrift.deep_wake.knows", Wake.ownerName(stack)).formatted(Formatting.GRAY));
            }
            lines.addAll(Math.min(1, lines.size()), own);
        });
    }

    /** The server has told how things stand. */
    static void told(net.minecraft.network.PacketByteBuf buf) {
        ItemStack thing = buf.readItemStack();
        boolean here = buf.readBoolean(), up = buf.readBoolean();
        int much = up ? buf.readVarInt() : 0, more = up ? buf.readVarInt() : 0;
        List<int[]> offers = new ArrayList<>();
        for (int i = up ? buf.readVarInt() : 0; i > 0; i--) {
            offers.add(new int[]{buf.readVarInt(), buf.readVarInt()});
        }
        List<Object[]> all = new ArrayList<>();
        for (int i = buf.readVarInt(); i > 0; i--) {
            all.add(new Object[]{buf.readString(), buf.readVarInt(), buf.readVarInt()});
        }
        MinecraftClient.getInstance().execute(() -> {
            lies = thing;
            works = here;
            awake = up;
            deeds = much;
            next = more;
            OFFERS.clear();
            OFFERS.addAll(offers);
            ALL.clear();
            ALL.addAll(all);
        });
    }
}
