package com.windykindy49.dreamrift.quiet.client;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.quiet.Logbook;
import com.windykindy49.dreamrift.quiet.QuietGear;
import com.windykindy49.dreamrift.quiet.QuietThings;
import com.windykindy49.dreamrift.quiet.entity.WardEntity;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Language;
import org.lwjgl.glfw.GLFW;

/**
 * The book of watches, opened: four nights on every page, the newest first. To each: whose sleep it was, a moon for every hour of it, an eye for every time they all but woke, and who sat there. On its last leaf stand those who have
 * watched the longest over themselves.
 */
final class LogbookScreen extends Screen {
    private static final Identifier SHEET = Dreamrift.id("textures/gui/quiet_logbook.png");
    private static final int WIDE = 292, HIGH = 184, SW = 512, SH = 256, EACH = 39, OF = 4, INK = 0xFF2A2438, PALE = 0xFF8C7C5C, GILT = 0xFF9A6A14;
    /** Where the two pages begin, from the left edge; and how wide each is. */
    private static final int[] PAGES = {15, 152};
    private static final int BROAD = 125;
    private final List<Logbook.Night> nights, longest;
    private int left, top, leaf;
    private boolean best;

    private LogbookScreen(List<Logbook.Night> nights, List<Logbook.Night> longest) {
        super(Text.translatable("item.dreamrift.quiet_logbook"));
        this.nights = nights;
        this.longest = longest;
    }

    static void listen() {
        ClientPlayNetworking.registerGlobalReceiver(Logbook.READ, (client, handler, buf, sender) -> {
            List<Logbook.Night> nights = buf.readCollection(ArrayList::new, Logbook.Night::read), longest = buf.readCollection(ArrayList::new, Logbook.Night::read);
            client.execute(() -> client.setScreen(new LogbookScreen(nights, longest)));
        });
    }

    @Override
    protected void init() {
        this.left = (this.width - WIDE) / 2;
        this.top = (this.height - HIGH) / 2;
    }

    private int leaves() {
        return Math.max(1, (this.nights.size() + OF * 2 - 1) / (OF * 2));
    }

    // ------------------------------------------------------------------------------------------------ what stands in it

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        context.drawTexture(SHEET, this.left, this.top, 0, 0, WIDE, HIGH, SW, SH);
        // two ribbons hang out of it: the nights, and the longest
        for (int k = 0; k < 2; k++) {
            boolean on = this.best == (k == 1);
            context.drawTexture(SHEET, this.ribbon(k), this.top + HIGH - 6, 296 + k * 16, on ? 0 : 6, 12, on ? 24 : 18, SW, SH);
        }
        if (this.best) {
            this.longest(context);
        } else {
            for (int n = 0; n < OF * 2; n++) {
                int i = this.leaf * OF * 2 + n;
                if (i < this.nights.size()) {
                    this.night(context, this.nights.get(i), this.left + PAGES[n / OF], this.top + 13 + n % OF * EACH);
                }
            }
            if (this.nights.isEmpty()) {
                int y = this.top + 60;
                for (OrderedText line : this.textRenderer.wrapLines(Text.translatable("gui.dreamrift.quiet_logbook.empty"), BROAD - 10)) {
                    context.drawText(this.textRenderer, line, this.left + PAGES[0] + (BROAD - this.textRenderer.getWidth(line)) / 2, y, PALE, false);
                    y += 10;
                }
            }
            for (int way = 0; way < 2; way++) {
                if (this.turns(way == 0 ? -1 : 1)) {
                    context.drawTexture(SHEET, this.arrow(way), this.top + HIGH - 17, 296 + (this.over(way, mouseX, mouseY) ? 20 : 0), 40 + way * 12, 18, 10, SW, SH);
                }
            }
        }
        super.render(context, mouseX, mouseY, delta);
        int ribbon = this.at(mouseX, mouseY);
        if (ribbon >= 0) {
            context.drawTooltip(this.textRenderer, Text.translatable("gui.dreamrift.quiet_logbook." + (ribbon == 0 ? "nights" : "longest")), mouseX, mouseY);
        }
    }

    private OrderedText fits(Text words, int wide) {
        if (this.textRenderer.getWidth(words) <= wide) {
            return words.asOrderedText();
        }
        StringVisitable cut = this.textRenderer.trimToWidth(words, wide - this.textRenderer.getWidth("…"));
        return Language.getInstance().reorder(StringVisitable.concat(cut, StringVisitable.plain("…")));
    }

    private void night(DrawContext context, Logbook.Night n, int x, int y) {
        context.drawItem(like(n.kind()), x, y + 1);
        context.drawText(this.textRenderer, this.fits(n.whose(), BROAD - 21), x + 21, y, INK, false);
        // a moon for every hour there was in it: silver for those that were stood
        int of = n.kind() == WardEntity.BABY ? 5 : Math.max(8, n.hours()), step = Math.min(8, (BROAD - 21 - 7) / Math.max(1, of - 1));
        for (int h = 0; h < of; h++) {
            context.drawTexture(SHEET, x + 21 + h * step, y + 11, 296 + (h < n.hours() ? 0 : 8), 68, 7, 7, SW, SH);
        }
        int along = x + 21;
        for (int e = 0; e < Math.min(5, n.eyes()); e++) {
            context.drawTexture(SHEET, along, y + 21, 296, 78, 9, 6, SW, SH);
            along += 10;
        }
        if (!n.won()) {
            context.drawTexture(SHEET, x + 3, y + 20, 308, 78, 11, 8, SW, SH);
        }
        if (n.more() > 0) {
            Text more = Text.translatable("gui.dreamrift.quiet_logbook.more", n.more());
            context.drawText(this.textRenderer, more, along + (n.eyes() > 0 ? 3 : 0), y + 20, GILT, false);
        }
        Text day = Text.translatable("gui.dreamrift.quiet_logbook.day", n.day());
        int wide = this.textRenderer.getWidth(day);
        context.drawText(this.textRenderer, day, x + BROAD - wide, y + 29, PALE, false);
        context.drawText(this.textRenderer, this.fits(Text.literal(String.join(", ", n.who())), BROAD - wide - 6), x, y + 29, PALE, false);
    }

    private void longest(DrawContext context) {
        int x = this.left + PAGES[0], y = this.top + 14;
        for (OrderedText line : this.textRenderer.wrapLines(Text.translatable("gui.dreamrift.quiet_logbook.longest.title"), BROAD)) {
            context.drawText(this.textRenderer, line, x, y, INK, false);
            y += 10;
        }
        y += 4;
        if (this.longest.isEmpty()) {
            for (OrderedText line : this.textRenderer.wrapLines(Text.translatable("gui.dreamrift.quiet_logbook.longest.empty"), BROAD)) {
                context.drawText(this.textRenderer, line, x, y, PALE, false);
                y += 10;
            }
        }
        x = this.left + PAGES[1];
        y = this.top + 14;
        for (int i = 0; i < this.longest.size(); i++) {
            Logbook.Night n = this.longest.get(i);
            Text hours = Text.translatable("gui.dreamrift.quiet_logbook.hours", n.hours());
            int wide = this.textRenderer.getWidth(hours), ink = i == 0 ? GILT : INK;
            context.drawText(this.textRenderer, this.fits(Text.literal(i + 1 + ". ").append(n.whose()), BROAD - wide - 6), x, y, ink, false);
            context.drawText(this.textRenderer, hours, x + BROAD - wide, y, ink, false);
            y += 15;
        }
    }

    /** By what one knows at a glance whose night it was. */
    static ItemStack like(int kind) {
        return new ItemStack(switch (kind) {
            case WardEntity.BABY -> QuietGear.RATTLE;
            case WardEntity.SMITH -> Items.ANVIL;
            case WardEntity.CAT -> Items.COD;
            case WardEntity.CANDLE -> Items.CANDLE;
            case WardEntity.EGG -> QuietThings.EGG_ITEM;
            case WardEntity.GARDEN -> Items.WHEAT;
            case WardEntity.GOLEM -> Items.IRON_INGOT;
            case WardEntity.WARDEN -> Items.SCULK_SHRIEKER;
            case WardEntity.SELF -> Items.PLAYER_HEAD;
            case WardEntity.FRIEND -> Items.WHITE_BED;
            case WardEntity.SACK -> ModItems.SLEEPY_SAND;
            case WardEntity.FORGE -> com.windykindy49.dreamrift.registry.ModBlocks.ONIRIC_FORGE.asItem();
            case WardEntity.COCOON -> com.windykindy49.dreamrift.quiet.QuietMore.COCOON_ITEM;
            default -> Items.RED_BED;
        });
    }

    // ------------------------------------------------------------------------------------------------ how its leaves are turned

    private int ribbon(int k) {
        return this.left + WIDE - 58 + k * 20;
    }

    private int arrow(int way) {
        return way == 0 ? this.left + PAGES[0] - 2 : this.left + PAGES[1] + BROAD - 16;
    }

    private boolean over(int way, double x, double y) {
        return x >= this.arrow(way) && x < this.arrow(way) + 18 && y >= this.top + HIGH - 18 && y < this.top + HIGH - 7;
    }

    /** Which of the ribbons is there; -1 if none. */
    private int at(double x, double y) {
        for (int k = 0; k < 2; k++) {
            if (x >= this.ribbon(k) && x < this.ribbon(k) + 12 && y >= this.top + HIGH - 2 && y < this.top + HIGH + 18) {
                return k;
            }
        }
        return -1;
    }

    private boolean turns(int by) {
        return !this.best && this.leaf + by >= 0 && this.leaf + by < this.leaves();
    }

    private boolean turn(int by) {
        if (!this.turns(by)) {
            return false;
        }
        this.leaf += by;
        this.rustles();
        return true;
    }

    private void rustles() {
        this.client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ITEM_BOOK_PAGE_TURN, 1.0F));
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        int ribbon = this.at(x, y);
        if (ribbon >= 0) {
            if (this.best != (ribbon == 1)) {
                this.best = ribbon == 1;
                this.rustles();
            }
            return true;
        }
        return this.over(0, x, y) && this.turn(-1) || this.over(1, x, y) && this.turn(1) || super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double amount) {
        return this.turn(amount > 0.0 ? -1 : 1);
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_PAGE_UP) {
            return this.turn(-1);
        }
        if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_PAGE_DOWN) {
            return this.turn(1);
        }
        if (this.client != null && this.client.options.inventoryKey.matchesKey(key, scan)) {
            this.close();
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    protected void addElementNarrations(NarrationMessageBuilder builder) {
        super.addElementNarrations(builder);
        if (!this.best && this.leaf * OF * 2 < this.nights.size()) {
            Logbook.Night n = this.nights.get(this.leaf * OF * 2);
            builder.put(NarrationPart.HINT, Text.literal(n.whose().getString() + ", ").append(Text.translatable("gui.dreamrift.quiet_logbook.hours", n.hours())));
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
