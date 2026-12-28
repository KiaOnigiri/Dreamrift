package com.windykindy49.dreamrift.client.book;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.client.ClientDream;
import com.windykindy49.dreamrift.core.Stars;
import com.windykindy49.dreamrift.net.Net;
import com.windykindy49.dreamrift.registry.ModSounds;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.registry.Registries;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * The dream book, open. It is a guide to everything in the mod, in sections and chapters; a chapter is there to be read once its
 * reader has met what it is about, and until then stands in the list as a riddle with a hint. Chapters have pages of words, of recipes,
 * of things and of creatures. Ways lead from one chapter to another; a reader can keep ribbons in a few, and look a chapter up by name.
 */
public class BookScreen extends Screen {
    private static final Identifier BOOK = Dreamrift.id("textures/gui/book.png");
    private static final Identifier STARS = Dreamrift.id("textures/gui/stars.png");
    private static final int W = 310, H = 200, LX = 18, RX = 164, PW = 128, TOP = 16, BODY = 165, HEAD = 22, BETWEEN = 9, ROW = 11, ROWS = 14;
    /**
     * A creature hangs in the middle of its place, over a line and not on it: how much air it has above and below, how high and how wide it may come
     * out at most, how high at least when there is little room, and how far the words keep from the line.
     */
    private static final int AIR = 7, HIGH = 66, WIDE = 112, LOW = 36, UNDER = 7;
    private static final int INK = 0x3B2A4A, FAINT = 0x9A8AA8, GOLD = 0x8A5A12, LINK = 0x2D5C8F, LINK_HOT = 0xB0701A;
    private static final int HOME = 0, CATEGORY = 1, CHAPTER = 2, SEARCH = 3, SKY = 4;
    private static final java.util.regex.Pattern WAITS = java.util.regex.Pattern.compile("\\?(!?)([a-z_0-9]+) (.*)");

    private record View(int kind, String id, int spread) {
    }

    /**
     * What stands on a side: a recipe, a thing or a creature (or none) and how much room it has, the lines under it, how far down the side it begins, and
     * whether it is the book's own note on its reader.
     */
    private record Piece(BookData.Block widget, int tall, List<BookText.Line> lines, int y, boolean own) {
    }

    /** One side of the open book while a chapter is read; the first of a chapter bears its name. */
    private record Sheet(List<Piece> pieces, boolean first) {
    }

    private record Spot(int x, int y, int w, int h, String chapter, ItemStack stack) {
    }

    private final int rank, sleeps, dreams;
    private final Set<String> known, read;
    private final List<String> marks;
    private final Map<String, Text> notes;
    private static final java.util.Set<String> NEWS = java.util.Set.of("guests", "hotel_out", "deep_memory", "deep_things");
    private BookData data;
    private View view = new View(HOME, "", 0);
    private final Deque<View> history = new ArrayDeque<>();
    private List<Sheet> sheets = List.of();
    private final Map<BookData.Block, Entity> mobs = new HashMap<>();
    private final Map<BookData.Block, Likeness[]> looks = new HashMap<>();
    private final List<Spot> spots = new ArrayList<>();
    private TextFieldWidget search;
    /** A star the page is held open at, as if pointed at: constellation * 5 + n, or -1. Only the one who stages pictures sets it. */
    private int held = -1;

    public BookScreen(int rank, int sleeps, int dreams, List<String> known, Map<String, Text> notes, List<String> read, List<String> marks) {
        super(Text.translatable("item.dreamrift.sonnik"));
        this.rank = rank;
        this.sleeps = sleeps;
        this.dreams = dreams;
        this.known = new HashSet<>(known);
        this.notes = notes;
        this.read = new HashSet<>(read);
        this.marks = new ArrayList<>(marks);
    }

    @Override
    protected void init() {
        if (this.data == null) {
            this.data = BookData.load();
            this.data.quiet(this.known);
            this.client.getSoundManager().play(PositionedSoundInstance.master(ModSounds.SONNIK_OPEN, 1.0F, 0.5F));
        }
        this.search = new Line(this.left() + LX + 3, this.top() + H - 34, PW - 6, 10, Text.translatable("screen.dreamrift.book.search"));
        this.search.setMaxLength(32);
        this.search.setDrawsBackground(false);
        this.search.setEditableColor(INK);
        this.search.setChangedListener(text -> {
            if (text.isBlank() && this.view.kind == SEARCH) {
                this.view = new View(HOME, "", 0);
            } else if (!text.isBlank() && (this.view.kind == HOME || this.view.kind == SEARCH)) {
                this.view = new View(SEARCH, text, 0);
            }
        });
        this.addSelectableChild(this.search);
    }

    @Override
    public void tick() {
        if (this.search != null) {
            this.search.tick();
        }
        // whoever is drawn on a page breathes there
        for (Entity e : this.mobs.values()) {
            if (e != null) {
                e.age++;
            }
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private int left() {
        return (this.width - W) / 2;
    }

    private int top() {
        return (this.height - H) / 2;
    }

    /** A line on the page to write on: ink on paper, so nothing on it casts a shadow, as it does in the fields of the game. */
    private final class Line extends TextFieldWidget {
        private int blink;

        private Line(int x, int y, int w, int h, Text name) {
            super(BookScreen.this.textRenderer, x, y, w, h, name);
        }

        @Override
        public void tick() {
            super.tick();
            this.blink++;
        }

        @Override
        public void renderButton(DrawContext context, int mouseX, int mouseY, float delta) {
            String all = this.getText();
            if (all.isEmpty() && !this.isFocused()) {
                context.drawText(BookScreen.this.textRenderer, this.getMessage(), this.getX(), this.getY(), FAINT, false);
                return;
            }
            // of what is longer than the line one sees the part about the pen
            int end = Math.max(this.getCursor(), Math.min(all.length(), BookScreen.this.textRenderer.trimToWidth(all, this.width - 2).length()));
            String shown = BookScreen.this.textRenderer.trimToWidth(all.substring(0, end), this.width - 2, true);
            int from = end - shown.length();
            String picked = this.getSelectedText();
            if (!picked.isEmpty() && shown.contains(picked)) {
                int at = this.getX() + BookScreen.this.textRenderer.getWidth(shown.substring(0, shown.indexOf(picked)));
                context.fill(at, this.getY() - 1, at + BookScreen.this.textRenderer.getWidth(picked), this.getY() + 9, 0x50B8862C);
            }
            context.drawText(BookScreen.this.textRenderer, shown, this.getX(), this.getY(), INK, false);
            if (this.isFocused() && this.blink / 6 % 2 == 0) {
                int pen = this.getX() + BookScreen.this.textRenderer.getWidth(shown.substring(0, Math.max(0, Math.min(shown.length(), this.getCursor() - from))));
                context.fill(pen, this.getY() - 1, pen + 1, this.getY() + 9, 0xFF000000 | GOLD);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ what is known

    private boolean has(BookData.Chapter c) {
        return c.always() || this.known.contains(c.id());
    }

    private boolean fresh(BookData.Chapter c) {
        return this.has(c) && (!this.read.contains(c.id()) || c.grows().stream().anyMatch(g -> this.known.contains(g) && !this.read.contains(c.id() + "+" + g)));
    }

    /**
     * The words of a page as this reader is to have them. A paragraph headed {@code ?chapter} waits till that chapter is open, one headed {@code ?!chapter}
     * stands only till then: so the book goes on being written behind its reader and never runs ahead of them.
     */
    private String told(String raw) {
        if (raw.indexOf('?') < 0) {
            return raw;
        }
        StringBuilder out = new StringBuilder();
        for (String para : raw.split("\n", -1)) {
            java.util.regex.Matcher m = WAITS.matcher(para);
            if (!m.matches()) {
                out.append(para).append('\n');
            } else if (this.known.contains(m.group(2)) == m.group(1).isEmpty()) {
                out.append(m.group(3)).append('\n');
            }
        }
        return out.toString();
    }

    private String titleOf(String chapter) {
        BookData.Chapter c = this.data.chapters.get(chapter);
        return c == null ? chapter : this.has(c) ? I18n.translate(c.titleKey()) : "???";
    }

    private int[] count(String category) {
        int have = 0, all = 0, fresh = 0;
        for (BookData.Chapter c : this.data.chapters.values()) {
            if (category == null || c.category().equals(category)) {
                all++;
                have += this.has(c) ? 1 : 0;
                fresh += this.fresh(c) ? 1 : 0;
            }
        }
        return new int[]{have, all, fresh};
    }

    private List<BookData.Chapter> listed() {
        if (this.view.kind == CATEGORY) {
            return this.data.in(this.view.id);
        }
        List<BookData.Chapter> found = new ArrayList<>();
        String q = this.view.id.toLowerCase(Locale.ROOT).trim();
        // (whoever wants more of a thing knows what the thing is called, and not what its chapter is)
        Set<String> tell = new HashSet<>();
        for (Map.Entry<Item, String> thing : this.data.byItem.entrySet()) {
            if (I18n.translate(thing.getKey().getTranslationKey()).toLowerCase(Locale.ROOT).contains(q)) {
                tell.add(thing.getValue());
            }
        }
        for (BookData.Chapter c : this.data.chapters.values()) {
            if (this.has(c) && (tell.contains(c.id()) || I18n.translate(c.titleKey()).toLowerCase(Locale.ROOT).contains(q))) {
                found.add(c);
            }
        }
        return found;
    }

    // ------------------------------------------------------------------------------------------------ going about the book

    private void go(View next) {
        if (!next.equals(this.view)) {
            // from what was looked up the way back leads to the first page, where the looking up is done
            this.history.push(this.view.kind == SEARCH ? new View(HOME, "", 0) : this.view);
            this.view = next;
            this.entered();
            this.turn();
        }
    }

    private void back() {
        if (!this.history.isEmpty()) {
            this.view = this.history.pop();
            this.entered();
            this.turn();
        }
    }

    private void entered() {
        this.search.setFocused(false);
        if (this.view.kind != SEARCH && !this.search.getText().isEmpty()) {
            View v = this.view;
            this.search.setText("");
            this.view = v;
        }
        if (this.view.kind == CHAPTER) {
            BookData.Chapter c = this.data.chapters.get(this.view.id);
            this.sheets = c == null ? List.of() : this.sheets(c);
            if (c != null) {
                this.read(c.id());
                for (String g : c.grows()) {
                    if (this.known.contains(g)) {
                        this.read(c.id() + "+" + g);
                    }
                }
            }
        }
    }

    private void read(String what) {
        if (this.read.add(what)) {
            PacketByteBuf buf = PacketByteBufs.create();
            buf.writeString(what);
            ClientPlayNetworking.send(Net.BOOK_READ, buf);
        }
    }

    /** Opens a chapter, if its reader has it. */
    public boolean open(String chapter) {
        BookData.Chapter c = this.data == null ? null : this.data.chapters.get(chapter);
        if (c == null || !this.has(c)) {
            return false;
        }
        this.go(new View(CHAPTER, chapter, 0));
        return true;
    }

    /** For the one who stages pictures: the book lies open at this chapter, at this turn of its pages. */
    public void show(String chapter, int spread) {
        if (this.data == null) {
            this.data = BookData.load();
        }
        if (this.data.chapters.containsKey(chapter) && !(this.view.kind == CHAPTER && this.view.id.equals(chapter) && this.view.spread == spread)) {
            this.sheets = this.sheets(this.data.chapters.get(chapter));
            this.view = new View(CHAPTER, chapter, Math.min(spread, Math.max(0, (this.sheets.size() + 1) / 2 - 1)));
            this.read.add(chapter);
        }
    }

    /** Clicks the first way to another chapter that was drawn on the open pages; says where it led, or null if there was none. */
    public String followFirstLink() {
        for (Spot spot : new ArrayList<>(this.spots)) {
            if (spot.chapter != null && !spot.chapter.startsWith("#") && !spot.chapter.startsWith("!") && spot.stack.isEmpty() && spot.w < 120 && this.view.kind == CHAPTER && !spot.chapter.equals(this.view.id)) {
                this.mouseClicked(spot.x + 1, spot.y + 1, 0);
                return spot.chapter;
            }
        }
        return null;
    }

    /** Clicks the first thing drawn in a recipe on the open pages that has a chapter of its own other than this one; says which chapter, or null. */
    public String followFirstThing() {
        for (Spot spot : new ArrayList<>(this.spots)) {
            if (spot.chapter != null && !spot.stack.isEmpty() && !(this.view.kind == CHAPTER && spot.chapter.equals(this.view.id))) {
                this.mouseClicked(spot.x + 1, spot.y + 1, 0);
                return spot.chapter;
            }
        }
        return null;
    }

    /** What stands under a chapter has changed: if it is the one that is open, it is set anew, and the reader stays where they are. */
    public void note(String chapter, Text text) {
        this.notes.put(chapter, text);
        if (this.view.kind == CHAPTER && this.view.id.equals(chapter)) {
            this.sheets = this.sheets(this.data.chapters.get(chapter));
        }
    }

    /** Where the book lies open, in a word: for whoever tries its buttons without a hand. */
    public String state() {
        return this.view.kind + ":" + this.view.id + ":" + this.view.spread + " marks=" + this.marks + " back=" + this.history.size();
    }

    /** For the one who stages pictures: the book lies open at a section, or at its first page. */
    public void showSection(String category) {
        this.view = category == null ? new View(HOME, "", 0) : new View(CATEGORY, category, 0);
    }

    /** For the one who stages pictures: how the chapters lie on their sides, and which of them are nearly empty, how much of them is used being named. */
    public String survey() {
        int chapters = 0, sides = 0;
        StringBuilder bare = new StringBuilder();
        for (BookData.Chapter c : this.data.chapters.values()) {
            List<Sheet> all = this.sheets(c);
            chapters++;
            sides += all.size();
            for (int i = 0; i < all.size(); i++) {
                int used = used(all.get(i));
                if (used < (i == 0 ? 95 : i == all.size() - 1 ? 40 : 70) && all.size() > 1) {
                    bare.append(' ').append(c.id()).append('#').append(i + 1).append('/').append(all.size()).append('(').append(used).append(')');
                }
            }
        }
        return chapters + " chapters on " + sides + " sides; nearly empty:" + bare;
    }

    /** The newest chapter the reader has, by the order of the book. */
    public String newest(List<String> order) {
        return order.isEmpty() ? null : order.get(order.size() - 1);
    }

    /** Turns the book to the constellations, and holds one star as if pointed at. */
    public void showSky(int star) {
        this.view = new View(SKY, "", 0);
        this.held = star;
    }

    private int spreads() {
        return switch (this.view.kind) {
            case CHAPTER -> Math.max(1, (this.sheets.size() + 1) / 2);
            case CATEGORY, SEARCH -> {
                int n = this.listed().size();
                yield n <= ROWS ? 1 : 1 + (n - ROWS + ROWS * 2 - 1) / (ROWS * 2);
            }
            default -> 1;
        };
    }

    private void flip(int by) {
        int next = Math.max(0, Math.min(this.spreads() - 1, this.view.spread + by));
        if (next != this.view.spread) {
            this.view = new View(this.view.kind, this.view.id, next);
            this.turn();
        }
    }

    @Override
    public void removed() {
        super.removed();
        if (this.client != null) {
            this.client.getSoundManager().play(PositionedSoundInstance.master(ModSounds.SONNIK_CLOSE, 1.0F, 0.5F));
        }
    }

    private void turn() {
        if (this.client != null) {
            this.client.getSoundManager().play(PositionedSoundInstance.master(ModSounds.PAGE_TURN, 1.0F, 0.5F));
        }
    }

    // ------------------------------------------------------------------------------------------------ setting a chapter on its pages

    private int tall(BookData.Block b) {
        return switch (b.type()) {
            case "craft" -> b.wide() == 2 ? 48 : 66;
            case "station" -> 50;
            case "item" -> 37;
            case "mob" -> Math.round(this.size(b) * this.look(b).tall()) + AIR * 2 + UNDER;
            case "draw" -> b.high() + 5;
            default -> 0;
        };
    }

    /** How large a creature comes out on its page before its size is thought of: by light and in the dark, for one that has two looks; else but one. */
    private Likeness[] looks(BookData.Block b) {
        return this.looks.computeIfAbsent(b, k -> {
            Entity e = this.mob(k);
            // (one that is asleep lies in a bed that is no part of it, seen from above)
            return e instanceof com.windykindy49.dreamrift.hotel.entity.SleeperEntity ? new Likeness[]{new Likeness(-1.3F, 1.3F, 0.0F, 2.1F, 0.0F, 0.0F)}
                : e instanceof com.windykindy49.dreamrift.bed.entity.Foe foe ? Likeness.both(foe) : new Likeness[]{e == null ? new Likeness(-0.5F, 0.5F, 0.0F, 1.0F, 0.0F, 0.0F) : Likeness.of(e)};
        });
    }

    private Likeness look(BookData.Block b) {
        Likeness[] all = this.looks(b);
        return all[all.length - 1];
    }

    /** How many dots a block of this creature is on its page, if there is room: what the page asks for, unless it would come out too high or too wide. */
    private float size(BookData.Block b) {
        Likeness look = this.look(b);
        return Math.min(b.scale(), Math.min(HIGH / look.tall(), WIDE / look.wide()));
    }

    private List<Sheet> sheets(BookData.Chapter c) {
        List<Piece> flow = new ArrayList<>();
        // the log of the deep has holes in it where its writer was forgetting already
        int holes = com.windykindy49.dreamrift.deep.client.DeepLog.holes(c.id());
        // what the last night has added to a chapter stands at its head: that is what the ribbon calls one to; what the book has counted stands at its end
        Text note = this.notes.get(c.id());
        if (note != null && NEWS.contains(c.id())) {
            flow.add(new Piece(null, 0, BookText.lay(this.textRenderer, note.getString(), PW, this::titleOf), 0, true));
            note = null;
        }
        for (BookData.Block b : c.blocks()) {
            if (!b.waits().isEmpty() && !this.known.contains(b.waits())) {
                continue;
            }
            String raw = b.key().isEmpty() || !I18n.hasTranslation(b.key()) ? "" : com.windykindy49.dreamrift.deep.client.DeepLog.washed(this.told(I18n.translate(b.key())), b.key(), holes);
            flow.add(new Piece(b.type().equals("text") ? null : b, tall(b), BookText.lay(this.textRenderer, raw, PW, this::titleOf), 0, false));
        }
        if (holes > 0) {
            flow.add(new Piece(null, 0, BookText.lay(this.textRenderer, I18n.translate("screen.dreamrift.book.deep_holes"), PW, this::titleOf), 0, true));
        }
        if (note != null) {
            flow.add(new Piece(null, 0, BookText.lay(this.textRenderer, note.getString(), PW, this::titleOf), 0, true));
        }
        long creatures = flow.stream().filter(part -> part.widget != null && part.widget.type().equals("mob")).count();
        List<Sheet> out = set(flow, creatures);
        // two or three lines are not worth a side of their own: what stands before them moves closer together, if that makes room for them
        for (int snug = 1; snug <= 2 && out.size() > 1 && used(out.get(out.size() - 1)) <= BookText.LINE * 3 + BookText.GAP; snug++) {
            int by = snug;
            List<Sheet> closer = set(flow.stream().map(part -> closer(part, by)).toList(), creatures);
            if (closer.size() < out.size()) {
                return closer;
            }
        }
        return out;
    }

    /** How far down its side the last thing on it goes. */
    private static int used(Sheet side) {
        int used = 0;
        for (Piece p : side.pieces) {
            used = p.y + p.tall;
            for (BookText.Line line : p.lines) {
                used += line.height();
            }
        }
        return used;
    }

    /** The same piece with less air in it: between its paragraphs, and about a creature, which comes out a little smaller. */
    private static Piece closer(Piece part, int by) {
        int tall = part.widget != null && part.widget.type().equals("mob") ? Math.max(Math.min(part.tall, LOW + AIR * 2), part.tall - by * 6) : part.tall;
        return new Piece(part.widget, tall, part.lines.stream().map(line -> line.gap() ? new BookText.Line(List.of(), BookText.GAP - by, BookText.Kind.WORDS) : line).toList(), part.y, part.own);
    }

    private static List<Sheet> set(List<Piece> flow, long creatures) {
        List<Sheet> out = new ArrayList<>();
        List<Piece> side = new ArrayList<>();
        int y = HEAD;
        for (Piece part : flow) {
            if (part.widget == null && part.lines.isEmpty()) {
                continue;
            }
            BookData.Block widget = part.widget;
            int tall = part.tall, whole = tall, lead = side.isEmpty() ? 0 : widget == null ? BookText.GAP : BETWEEN;
            for (BookText.Line line : part.lines) {
                whole += line.height();
            }
            boolean creature = widget != null && widget.type().equals("mob"), runs = false;
            if (widget != null && !side.isEmpty() && y + lead + whole > BODY) {
                // the one creature of a chapter stands at the foot of the side its name is on, a little smaller if it must be, with what is
                // said of it on the next
                if (creature && creatures == 1 && out.isEmpty() && part.lines.size() > 2 && y + lead + Math.min(tall, LOW + AIR * 2) <= BODY) {
                    // (and nothing comes after it there: it has all the room that is left, to hang in the middle of it)
                    tall = BODY - y - lead + UNDER - 3;
                    runs = true;
                } else {
                    // a recipe, a thing or a creature is kept together with its words; one that has no room here goes to the next side, unless
                    // this one would be left nearly empty by it, or its words are too many for any side: then they run on over the turn
                    runs = (y < 60 || whole > BODY) && y + lead + tall + BookText.LINE * 4 <= BODY;
                }
            }
            if (!side.isEmpty() && (widget != null ? y + lead + whole > BODY && !runs : y + lead + need(part.lines, 0, 0) > BODY)) {
                out.add(new Sheet(side, out.isEmpty()));
                side = new ArrayList<>();
                y = 0;
                lead = 0;
            }
            y += lead;
            int from = y;
            y += tall;
            List<BookText.Line> lines = new ArrayList<>();
            // how many lines of the paragraph that is being set stand on this side already
            int stand = 0;
            for (int i = 0; i < part.lines.size(); i++) {
                BookText.Line line = part.lines.get(i);
                if (y + need(part.lines, i, stand) > BODY) {
                    // the last line of a paragraph does not go over alone: it takes the one before it along
                    if (stand > 2 && line.height() == BookText.LINE && ends(part.lines, i)) {
                        lines.remove(lines.size() - 1);
                        i--;
                        line = part.lines.get(i);
                    }
                    while (!lines.isEmpty() && lines.get(lines.size() - 1).gap()) {
                        lines.remove(lines.size() - 1);
                    }
                    if (widget != null || !lines.isEmpty()) {
                        side.add(new Piece(widget, widget == null ? 0 : tall, lines, from, part.own));
                    }
                    out.add(new Sheet(side, out.isEmpty()));
                    side = new ArrayList<>();
                    lines = new ArrayList<>();
                    widget = null;
                    from = 0;
                    y = 0;
                    stand = 0;
                    if (line.gap()) {
                        continue;
                    }
                }
                lines.add(line);
                y += line.height();
                stand = line.kind() == BookText.Kind.WORDS && line.height() == BookText.LINE ? stand + 1 : 0;
            }
            if (widget != null || !lines.isEmpty()) {
                side.add(new Piece(widget, widget == null ? 0 : tall, lines, from, part.own));
            }
        }
        if (!side.isEmpty() || out.isEmpty()) {
            out.add(new Sheet(side, out.isEmpty()));
        }
        return out;
    }

    /** Whether a paragraph ends with this line. */
    private static boolean ends(List<BookText.Line> lines, int i) {
        return i + 1 >= lines.size() || lines.get(i + 1).height() != BookText.LINE || lines.get(i + 1).kind() != BookText.Kind.WORDS;
    }

    /** How much room there must be on a side for this line to be set there: a heading is not left alone at its foot, nor the first line of a paragraph. */
    private static int need(List<BookText.Line> lines, int i, int stand) {
        if (lines.isEmpty()) {
            return BookText.LINE;
        }
        int need = 0;
        while (lines.get(i).heading() && i + 1 < lines.size()) {
            need += lines.get(i++).height();
            stand = 0;
        }
        need += lines.get(i).height();
        if (stand == 0 && lines.get(i).kind() == BookText.Kind.WORDS && lines.get(i).height() == BookText.LINE) {
            int n = 1;
            while (n < 4 && !ends(lines, i + n - 1)) {
                n++;
            }
            // two of them at least; and three are not torn at all
            need += (n == 3 ? 2 : Math.min(n, 2) - 1) * BookText.LINE;
        }
        return need;
    }

    // ------------------------------------------------------------------------------------------------ drawing

    private void sprite(DrawContext context, int x, int y, int u, int v, int w, int h) {
        context.drawTexture(BOOK, x, y, (float)u, (float)v, w, h, 512, 256);
    }

    private void small(DrawContext context, ItemStack stack, int x, int y) {
        context.getMatrices().push();
        context.getMatrices().translate(x, y, 0.0F);
        context.getMatrices().scale(0.5F, 0.5F, 1.0F);
        context.drawItem(stack, 0, 0);
        context.getMatrices().pop();
    }

    private void hand(DrawContext context, String text, int x, int y, int color, boolean bold) {
        context.drawText(this.textRenderer, BookText.styled(text, bold), x, y, color, false);
    }

    private String fit(String text, int width) {
        return this.fit(text, width, false);
    }

    private String fit(String text, int width, boolean bold) {
        if (BookText.width(this.textRenderer, text, bold) <= width) {
            return text;
        }
        while (text.length() > 1 && BookText.width(this.textRenderer, text + "…", bold) > width) {
            text = text.substring(0, text.length() - 1);
        }
        return text + "…";
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        int x = this.left(), y = this.top();
        this.spots.clear();
        // the ribbons stick out from under the cover
        for (int i = 0; i < this.marks.size(); i++) {
            BookData.Chapter c = this.data.chapters.get(this.marks.get(i));
            int ty = y + 14 + i * 20;
            boolean here = this.view.kind == CHAPTER && this.view.id.equals(this.marks.get(i));
            this.sprite(context, x + W - 6, ty, here ? 208 : 186, 208, 22, 18);
            if (c != null) {
                context.drawItem(c.icon(), x + W - 2, ty + 1);
                this.spots.add(new Spot(x + W - 6, ty, 22, 18, c.id(), ItemStack.EMPTY));
            }
        }
        // the marker of the constellations stands over the top of the book
        Text tab = this.tab();
        int tabWide = this.textRenderer.getWidth(tab) + 22, tabX = x + W - 24 - tabWide;
        boolean overStars = this.overStars(mouseX, mouseY);
        boolean sky = this.view.kind == SKY;
        context.fill(tabX, y - 13, tabX + tabWide, y + 3, 0xFF4B3A78);
        context.fill(tabX + 1, y - 12, tabX + tabWide - 1, y + 3, sky ? 0xFFF4ECD6 : overStars ? 0xFFEFE4C6 : 0xFFE4D8B8);
        context.drawTexture(STARS, tabX + 4, y - 11, sky || overStars ? 0.0F : 11.0F, 0.0F, 11, 11, 64, 16);
        context.drawText(this.textRenderer, tab, tabX + 17, y - 9, sky || overStars ? GOLD : INK, false);
        this.sprite(context, x, y, 0, 0, W, H);
        ItemStack tip = ItemStack.EMPTY;
        String hint = null;
        switch (this.view.kind) {
            case HOME -> {
                this.renderHome(context, mouseX, mouseY, x, y);
                hint = this.renderList(context, mouseX, mouseY, x + RX, y + TOP, null, 0, ROWS);
            }
            case CATEGORY, SEARCH -> {
                List<BookData.Chapter> list = this.listed();
                if (this.view.spread == 0) {
                    this.renderLead(context, x, y, list.size());
                    hint = this.renderList(context, mouseX, mouseY, x + RX, y + TOP, list, 0, ROWS);
                } else {
                    int from = ROWS + (this.view.spread - 1) * ROWS * 2;
                    hint = this.renderList(context, mouseX, mouseY, x + LX, y + TOP, list, from, ROWS);
                    String more = this.renderList(context, mouseX, mouseY, x + RX, y + TOP, list, from + ROWS, ROWS);
                    hint = hint != null ? hint : more;
                }
            }
            case CHAPTER -> {
                for (int side = 0; side < 2; side++) {
                    int index = this.view.spread * 2 + side;
                    if (index < this.sheets.size()) {
                        ItemStack over = this.renderSheet(context, mouseX, mouseY, x + (side == 0 ? LX : RX), y + TOP, this.sheets.get(index), delta);
                        tip = over.isEmpty() ? tip : over;
                        this.hand(context, String.valueOf(index + 1), x + (side == 0 ? LX : RX) + PW / 2 - 3, y + H - 17, FAINT, false);
                    }
                }
                // the ribbon: laid in this chapter or not
                boolean marked = this.marks.contains(this.view.id);
                this.sprite(context, x + W - 34, y - 1, marked ? 130 : 118, 208, 10, 14);
            }
            default -> this.renderSky(context, mouseX, mouseY, x, y);
        }
        if (this.view.kind == HOME || this.view.kind == SEARCH) {
            // a line to write on, at the foot of the left-hand page
            int sx = x + LX, sy = y + H - 37;
            context.fill(sx, sy, sx + PW, sy + 14, 0x30806A9A);
            context.fill(sx, sy + 13, sx + PW, sy + 14, this.search.isFocused() ? 0xFFB8862C : 0xFF806A9A);
            this.search.render(context, mouseX, mouseY, delta);
        }
        // turning, and going back
        int spreads = this.spreads();
        if (this.view.spread > 0) {
            boolean over = mouseX >= x + 12 && mouseX < x + 32 && mouseY >= y + H - 20 && mouseY < y + H - 8;
            this.sprite(context, x + 14, y + H - 19, over ? 36 : 0, 208, 18, 10);
        }
        if (this.view.spread < spreads - 1) {
            boolean over = mouseX >= x + W - 32 && mouseX < x + W - 12 && mouseY >= y + H - 20 && mouseY < y + H - 8;
            this.sprite(context, x + W - 32, y + H - 19, over ? 54 : 18, 208, 18, 10);
        }
        if (!this.history.isEmpty()) {
            boolean over = mouseX >= x + 6 && mouseX < x + 20 && mouseY >= y + 3 && mouseY < y + 15;
            this.sprite(context, x + 7, y + 4, over ? 86 : 72, 208, 12, 10);
        }
        super.render(context, mouseX, mouseY, delta);
        if (!tip.isEmpty()) {
            context.drawItemTooltip(this.textRenderer, tip, mouseX, mouseY);
        } else if (hint != null) {
            List<OrderedText> lines = new ArrayList<>(this.textRenderer.wrapLines(Text.translatable("screen.dreamrift.book.locked").styled(s -> s.withColor(0xE6C36A)), 190));
            lines.addAll(this.textRenderer.wrapLines(Text.literal(hint), 190));
            context.drawOrderedTooltip(this.textRenderer, lines, mouseX, mouseY);
        } else if (this.view.kind == CHAPTER && mouseX >= x + W - 36 && mouseX < x + W - 22 && mouseY >= y - 2 && mouseY < y + 14) {
            context.drawTooltip(this.textRenderer, Text.translatable(this.marks.contains(this.view.id) ? "screen.dreamrift.book.unmark"
                : this.marks.size() >= com.windykindy49.dreamrift.core.Sonnik.MARKS ? "screen.dreamrift.book.marks_full" : "screen.dreamrift.book.mark"), mouseX, mouseY);
        }
    }

    /** With more than seventeen sections both pages of the contents begin a little higher, so that the last of them does not stand on the edge. */
    private int raised() {
        return this.data.categories.stream().filter(c -> !c.apart()).count() > 17 ? 3 : 0;
    }

    private void renderHome(DrawContext context, int mouseX, int mouseY, int x, int y) {
        int lx = x + LX, ly = y + TOP - this.raised();
        this.title(context, this.title, lx, ly, GOLD);
        context.fill(lx, ly + 11, lx + PW, ly + 12, 0x60806A9A);
        this.hand(context, I18n.translate("sonnik.dreamrift.rank." + this.rank), lx, ly + 16, INK, true);
        this.hand(context, I18n.translate("sonnik.dreamrift.stats", this.sleeps, this.dreams), lx, ly + 26, FAINT, false);
        int[] n = this.count(null);
        this.hand(context, I18n.translate("screen.dreamrift.book.progress", n[0], n[1]), lx, ly + 36, FAINT, false);
        // how full the book is
        context.fill(lx, ly + 47, lx + PW, ly + 50, 0x40806A9A);
        context.fill(lx, ly + 47, lx + PW * n[0] / Math.max(1, n[1]), ly + 50, 0xFFB8862C);
        int ty = ly + 56;
        List<BookData.Category> apart = this.data.categories.stream().filter(BookData.Category::apart).toList();
        if (!apart.isEmpty()) {
            // whoever has come upon a chapter beside the way knows by now how the book fills: such chapters stand here instead of being told that
            this.title(context, Text.translatable("screen.dreamrift.book.apart"), lx, ty + 4, GOLD);
            context.fill(lx, ty + 15, lx + PW, ty + 16, 0x60806A9A);
            this.sections(context, mouseX, mouseY, lx, ty + 20, apart, 11);
            return;
        }
        for (BookText.Line line : BookText.lay(this.textRenderer, I18n.translate("screen.dreamrift.book.intro"), PW, this::titleOf)) {
            if (ty + line.height() > y + H - 40) {
                break;
            }
            this.renderLine(context, -1, -1, lx, ty, line, INK);
            ty += line.height();
        }
    }

    /** The left-hand page of a section, or of what has been looked for. */
    private void renderLead(DrawContext context, int x, int y, int found) {
        int lx = x + LX, ly = y + TOP;
        if (this.view.kind == SEARCH) {
            this.title(context, Text.translatable("screen.dreamrift.book.search"), lx, ly, GOLD);
            context.fill(lx, ly + 11, lx + PW, ly + 12, 0x60806A9A);
            this.hand(context, I18n.translate("screen.dreamrift.book.found", found), lx, ly + 16, FAINT, false);
            return;
        }
        BookData.Category cat = null;
        for (BookData.Category c : this.data.categories) {
            cat = c.id().equals(this.view.id) ? c : cat;
        }
        if (cat == null) {
            return;
        }
        context.drawItem(cat.icon(), lx, ly - 3);
        this.title(context, Text.translatable("book.dreamrift.cat." + cat.id()), lx + 20, ly + 1, GOLD);
        context.fill(lx, ly + 15, lx + PW, ly + 16, 0x60806A9A);
        int[] n = this.count(cat.id());
        this.hand(context, I18n.translate("screen.dreamrift.book.progress", n[0], n[1]), lx, ly + 20, FAINT, false);
        int ty = ly + 34;
        for (BookText.Line line : BookText.lay(this.textRenderer, I18n.translate("book.dreamrift.cat." + cat.id() + ".desc"), PW, this::titleOf)) {
            if (ty + line.height() > y + H - 22) {
                break;
            }
            this.renderLine(context, -1, -1, lx, ty, line, INK);
            ty += line.height();
        }
    }

    /** Sections one under another, each with how much of it is open. */
    private void sections(DrawContext context, int mouseX, int mouseY, int px, int py, List<BookData.Category> all, int pitch) {
        for (int i = 0; i < all.size(); i++) {
            BookData.Category cat = all.get(i);
            int ry = py + i * pitch;
            int[] n = this.count(cat.id());
            if (n[0] == 0) {
                // a section of which nothing is open yet does not say what it is
                this.sprite(context, px, ry - 1, 100, 208, 8, 10);
                this.hand(context, "? ? ?", px + 11, ry, FAINT, false);
                continue;
            }
            boolean over = mouseX >= px && mouseX < px + PW && mouseY >= ry - 1 && mouseY < ry + pitch - 1;
            this.small(context, cat.icon(), px, ry - 1);
            String tally = n[0] + "/" + n[1];
            int tw = BookText.width(this.textRenderer, tally, false);
            this.hand(context, this.fit(I18n.translate("book.dreamrift.cat." + cat.id()), PW - 14 - tw - (n[2] > 0 ? 8 : 2)), px + 11, ry, over ? GOLD : INK, false);
            this.hand(context, tally, px + PW - tw, ry, n[0] == n[1] ? GOLD : FAINT, false);
            if (n[2] > 0) {
                this.sprite(context, px + PW - tw - 7, ry + 2, 110, 208, 5, 5);
            }
            this.spots.add(new Spot(px, ry - 1, PW, pitch, "#" + cat.id(), ItemStack.EMPTY));
        }
    }

    /** A list down one page: the sections (when {@code list} is null) or chapters. Returns the hint of a locked chapter the pointer is on. */
    private String renderList(DrawContext context, int mouseX, int mouseY, int px, int py, List<BookData.Chapter> list, int from, int rows) {
        String hint = null;
        if (list == null) {
            py -= this.raised();
            this.title(context, Text.translatable("screen.dreamrift.book.sections"), px, py, GOLD);
            context.fill(px, py + 11, px + PW, py + 12, 0x60806A9A);
            // with more sections than sixteen the rows stand a little closer, so that the last is still on the page
            List<BookData.Category> all = this.data.categories.stream().filter(c -> !c.apart()).toList();
            this.sections(context, mouseX, mouseY, px, py + (all.size() > 17 ? 14 : 16), all, all.size() > 16 ? 9 : 10);
            return null;
        }
        for (int i = 0; i < rows && from + i < list.size(); i++) {
            BookData.Chapter c = list.get(from + i);
            int ry = py + i * ROW + 2;
            boolean has = this.has(c);
            boolean over = mouseX >= px && mouseX < px + PW && mouseY >= ry - 1 && mouseY < ry + ROW - 1;
            if (has) {
                this.small(context, c.icon(), px, ry - 1);
                // what has not been read yet stands in bold where the line has room for it, and has a mark in the margin
                String title = I18n.translate(c.titleKey());
                boolean bold = this.fresh(c) && BookText.width(this.textRenderer, title, true) <= PW - 11;
                this.hand(context, this.fit(title, PW - 11, bold), px + 11, ry, over ? GOLD : INK, bold);
                if (this.fresh(c)) {
                    this.sprite(context, px - 7, ry + 2, 110, 208, 5, 5);
                }
                this.spots.add(new Spot(px, ry - 1, PW, ROW, c.id(), ItemStack.EMPTY));
            } else {
                this.sprite(context, px, ry - 1, 100, 208, 8, 10);
                this.hand(context, "? ? ?", px + 11, ry, FAINT, false);
                if (over) {
                    hint = I18n.translate(c.hintKey());
                }
            }
        }
        return hint;
    }

    /** How far the other hand leans, and which way: against the way one writes oneself. Its ink is that of the thread. */
    private static final org.joml.Matrix4f LEANS = new org.joml.Matrix4f().m10(0.2F);
    private static final int OTHER = 0x74293B;
    /** The ink of an omen. */
    private static final int OMEN = 0x6A4C86;

    /** The first letter of a chapter: a field of night with a golden edge and a few stars, and the letter in it. */
    private void initial(DrawContext context, String letter, int x, int y) {
        int w = BookText.field(this.textRenderer, letter), h = BookText.FIELD - 1;
        context.fill(x, y, x + w, y + h, 0xFFB8862C);
        context.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF2C2149, 0xFF4E3A78);
        java.util.Random random = new java.util.Random(letter.codePointAt(0) * 7919L);
        for (int k = 0; k < 5; k++) {
            int sx = x + 2 + random.nextInt(w - 4), sy = y + 2 + random.nextInt(h - 4);
            context.fill(sx, sy, sx + 1, sy + 1, k < 2 ? 0xFFC9B6E8 : 0xFF7F68AE);
        }
        Text text = Text.literal(letter).setStyle(BookText.INITIAL);
        context.drawText(this.textRenderer, text, x + (w - this.textRenderer.getWidth(text) + 1) / 2, y, 0xF6EACB, false);
    }

    /** A title in the face of titles, or, where the page has no room for that, in the bold one. */
    private void title(DrawContext context, Text text, int x, int y, int color) {
        context.drawText(this.textRenderer, text.copy().setStyle(BookText.TITLE), x, y, color, false);
    }

    private void renderLine(DrawContext context, int mouseX, int mouseY, int px, int py, BookText.Line line, int color) {
        if (line.other()) {
            context.getMatrices().push();
            context.getMatrices().translate(px, py + 7.0F, 0.0F);
            context.getMatrices().multiplyPositionMatrix(LEANS);
            context.getMatrices().translate(-px, -py - 7.0F, 0.0F);
            this.renderLine(context, mouseX, mouseY, px, py, new BookText.Line(line.segs(), line.height(), BookText.Kind.WORDS), OTHER);
            context.getMatrices().pop();
            return;
        }
        if (line.kind() == BookText.Kind.OMEN) {
            for (BookText.Seg seg : line.segs()) {
                context.drawText(this.textRenderer, Text.literal(seg.text()).setStyle(BookText.LEAN), px + seg.x(), py, OMEN, false);
            }
            return;
        }
        if (line.kind() == BookText.Kind.FLOURISH) {
            // a star between two threads that run out
            int mx = px + PW / 2, my = py + 5;
            for (int k = 0; k < 24; k++) {
                int ink = (0xC0 - k * 7) << 24 | 0xB8862C;
                context.fill(mx + 6 + k, my, mx + 7 + k, my + 1, ink);
                context.fill(mx - 6 - k, my, mx - 5 - k, my + 1, ink);
            }
            this.sprite(context, mx - 2, my - 2, 110, 208, 5, 5);
            return;
        }
        if (line.initial() != null) {
            this.initial(context, line.initial(), px, py);
        }
        for (BookText.Seg seg : line.segs()) {
            int sx = px + seg.x();
            if (seg.link() != null) {
                int sw = BookText.width(this.textRenderer, seg.text(), seg.bold());
                boolean over = mouseX >= sx && mouseX < sx + sw && mouseY >= py && mouseY < py + BookText.LINE;
                BookData.Chapter c = this.data.chapters.get(seg.link());
                // (some words are no way to another chapter, but ask for something to be done)
                boolean open = seg.link().startsWith("!") || c != null && this.has(c);
                this.hand(context, seg.text(), sx, py, !open ? FAINT : over ? LINK_HOT : LINK, seg.bold());
                // (one line under all the words of a way, the spaces between them too)
                int next = line.segs().indexOf(seg) + 1, to = next < line.segs().size() && seg.link().equals(line.segs().get(next).link()) ? px + line.segs().get(next).x() : sx + sw;
                context.fill(sx, py + 8, to, py + 9, (open ? over ? LINK_HOT : LINK : FAINT) | 0x70000000);
                if (open && mouseX >= 0) {
                    this.spots.add(new Spot(sx, py, sw, BookText.LINE, seg.link(), ItemStack.EMPTY));
                }
            } else {
                this.hand(context, seg.text(), sx, py + (line.heading() ? 2 : 0), line.heading() ? GOLD : color, seg.bold());
            }
        }
    }

    private ItemStack slot(DrawContext context, int mouseX, int mouseY, int sx, int sy, BookData.Part part) {
        this.sprite(context, sx, sy, 142, 208, 18, 18);
        if (part.any().isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = part.any().get((int)(System.currentTimeMillis() / 1200L % part.any().size()));
        context.drawItem(stack, sx + 1, sy + 1);
        context.drawItemInSlot(this.textRenderer, stack, sx + 1, sy + 1);
        this.spots.add(new Spot(sx, sy, 18, 18, this.data.byItem.get(stack.getItem()), stack));
        return mouseX >= sx && mouseX < sx + 18 && mouseY >= sy && mouseY < sy + 18 ? stack : ItemStack.EMPTY;
    }

    private Entity mob(BookData.Block b) {
        return this.mobs.computeIfAbsent(b, k -> {
            if (this.client == null || this.client.world == null || k.entity() == null || !Registries.ENTITY_TYPE.containsId(k.entity())) {
                return null;
            }
            Entity e = Registries.ENTITY_TYPE.get(k.entity()).create(this.client.world);
            if (e instanceof com.windykindy49.dreamrift.entity.CompanionEntity companion && k.variant() >= 0) {
                companion.setKind(k.variant());
            }
            if (e instanceof com.windykindy49.dreamrift.entity.WanderingNightmareEntity beast && k.variant() == 1) {
                beast.enlarge(com.windykindy49.dreamrift.core.Invasion.HEALTH);
                beast.setCustomName(null);
            }
            if (e instanceof com.windykindy49.dreamrift.guard.watch.HollowGuardEntity guard) {
                guard.pictured();
            }
            if (e instanceof com.windykindy49.dreamrift.guard.shade.PinnedShadowEntity shadow) {
                shadow.pictured(this.client.player);
            }
            if (e instanceof com.windykindy49.dreamrift.entity.UninvitedEntity uninvited && k.variant() >= 0) {
                uninvited.setMode(k.variant());
            }
            return e;
        });
    }

    private ItemStack renderSheet(DrawContext context, int mouseX, int mouseY, int px, int py, Sheet sheet, float delta) {
        ItemStack tip = ItemStack.EMPTY;
        if (sheet.first) {
            BookData.Chapter c = this.data.chapters.get(this.view.id);
            context.drawItem(c.icon(), px, py - 3);
            String title = I18n.translate(c.titleKey());
            if (this.textRenderer.getWidth(Text.literal(title).setStyle(BookText.TITLE)) <= PW - 19) {
                this.title(context, Text.literal(title), px + 20, py + 1, GOLD);
            } else {
                // a long title goes on two lines, in the hand of the page
                List<BookText.Line> two = BookText.lay(this.textRenderer, "**" + title + "**", PW - 20, this::titleOf);
                for (int i = 0; i < Math.min(2, two.size()); i++) {
                    this.renderLine(context, -1, -1, px + 20, py + (two.size() == 1 ? 2 : -4 + i * BookText.LINE), two.get(i), GOLD);
                }
            }
            context.fill(px, py + 15, px + PW, py + 16, 0x60806A9A);
        }
        for (Piece piece : sheet.pieces) {
            ItemStack over = this.renderPiece(context, mouseX, mouseY, px, py, piece, piece != sheet.pieces.get(0));
            tip = over.isEmpty() ? tip : over;
        }
        return tip;
    }

    /**
     * A creature, the middle of it at this place, turning after the pointer as the game's own pictures do, but about its middle, so that it stays where it
     * hangs; and one that is long from nose to tail nods less, or its paws would be on the words. Also one that by the game's reckoning is not alive.
     */
    private void picture(DrawContext context, float x, float y, float scale, int mouseX, int mouseY, Entity e, Likeness edges) {
        float delta = this.client.getTickDelta(), right = (float)(180.0 / Math.PI), most = (float)Math.asin(Math.min(0.5F, (AIR - 1.0F) / (edges.deep() * 0.5F * scale))) * right;
        float turned = (float)Math.atan((x - mouseX) / 40.0F) * 20.0F, nod = net.minecraft.util.math.MathHelper.clamp((float)Math.atan((y - edges.tall() * 0.25F * scale - mouseY) / 40.0F) * 20.0F, -most, most);
        org.joml.Quaternionf look = new org.joml.Quaternionf().rotateZ((float)Math.PI), tilt = new org.joml.Quaternionf().rotateX(nod / right);
        look.mul(tilt);
        Likeness.face(e, turned, nod);
        org.joml.Vector3f middle = edges.middle(turned);
        context.getMatrices().push();
        context.getMatrices().translate(x, y, 50.0F);
        context.getMatrices().multiplyPositionMatrix(new org.joml.Matrix4f().scaling(scale, scale, -scale));
        context.getMatrices().multiply(look);
        context.getMatrices().translate(-middle.x, -middle.y, -middle.z);
        net.minecraft.client.render.DiffuseLighting.method_34742();
        net.minecraft.client.render.entity.EntityRenderDispatcher all = this.client.getEntityRenderDispatcher();
        tilt.conjugate();
        all.setRotation(tilt);
        all.setRenderShadows(false);
        com.mojang.blaze3d.systems.RenderSystem.runAsFancy(() -> all.render(e, 0.0, 0.0, 0.0, e.getYaw(), delta, context.getMatrices(), context.getVertexConsumers(), 0xF000F0));
        context.draw();
        all.setRenderShadows(true);
        context.getMatrices().pop();
        net.minecraft.client.render.DiffuseLighting.enableGuiDepthLighting();
    }

    private ItemStack renderPiece(DrawContext context, int mouseX, int mouseY, int px, int py, Piece piece, boolean after) {
        ItemStack tip = ItemStack.EMPTY;
        int ty = py + piece.y;
        BookData.Block b = piece.widget;
        if (b != null) {
            if (after) {
                // a short line between it and what stands over it
                context.fill(px + 34, ty - 5, px + PW - 34, ty - 4, 0x40806A9A);
            }
            switch (b.type()) {
                case "craft" -> {
                    int n = b.wide(), gw = n * 18, total = gw + 8 + 22 + 8 + 18, gx = px + (PW - total) / 2, gy = ty + 2;
                    for (int i = 0; i < n * n; i++) {
                        BookData.Part part = i < b.grid().size() ? b.grid().get(i) : new BookData.Part(List.of(), 0);
                        ItemStack over = this.slot(context, mouseX, mouseY, gx + i % n * 18, gy + i / n * 18, part);
                        tip = over.isEmpty() ? tip : over;
                    }
                    this.sprite(context, gx + gw + 8, gy + n * 9 - 8, 162, 208, 22, 15);
                    ItemStack over = this.slot(context, mouseX, mouseY, gx + gw + 38, gy + n * 9 - 9, new BookData.Part(List.of(b.out()), b.out().getCount()));
                    tip = over.isEmpty() ? tip : over;
                    if (b.shapeless()) {
                        String any = I18n.translate("screen.dreamrift.book.shapeless");
                        this.hand(context, any, px + (PW - BookText.width(this.textRenderer, any, false)) / 2, gy + n * 18 + 1, FAINT, false);
                    }
                }
                case "station" -> {
                    ItemStack station = new ItemStack(Registries.ITEM.get(new Identifier(b.station())));
                    this.small(context, station, px, ty + 1);
                    this.hand(context, this.fit(station.getName().getString(), PW - 44), px + 11, ty + 2, INK, true);
                    String time = I18n.translate("screen.dreamrift.book.seconds", String.format(Locale.ROOT, "%.0f", b.ticks() / 20.0));
                    this.hand(context, time, px + PW - BookText.width(this.textRenderer, time, false), ty + 2, FAINT, false);
                    int n = b.grid().size(), total = n * 18 + 6 + 22 + 6 + 18, gx = px + Math.max(0, (PW - total) / 2), gy = ty + 16;
                    for (int i = 0; i < n; i++) {
                        ItemStack over = this.slot(context, mouseX, mouseY, gx + i * 18, gy, b.grid().get(i));
                        tip = over.isEmpty() ? tip : over;
                    }
                    this.sprite(context, gx + n * 18 + 6, gy + 1, 162, 208, 22, 15);
                    ItemStack over = this.slot(context, mouseX, mouseY, gx + n * 18 + 34, gy, new BookData.Part(List.of(b.out()), b.out().getCount()));
                    tip = over.isEmpty() ? tip : over;
                }
                case "item" -> {
                    int n = b.items().size(), gx = px + (PW - n * 36) / 2;
                    for (int i = 0; i < n; i++) {
                        ItemStack stack = b.items().get(i);
                        context.getMatrices().push();
                        context.getMatrices().translate(gx + i * 36 + 2, ty + 1, 0.0F);
                        context.getMatrices().scale(2.0F, 2.0F, 1.0F);
                        context.drawItem(stack, 0, 0);
                        context.getMatrices().pop();
                        this.spots.add(new Spot(gx + i * 36 + 2, ty + 1, 32, 32, this.data.byItem.get(stack.getItem()), stack));
                        if (mouseX >= gx + i * 36 + 2 && mouseX < gx + i * 36 + 34 && mouseY >= ty + 1 && mouseY < ty + 33) {
                            tip = stack;
                        }
                    }
                }
                case "mob" -> {
                    Entity e = this.mob(b);
                    // it hangs in the middle of its place, over the line and not on it
                    int room = piece.tall - UNDER, line = ty + room;
                    Likeness look = this.look(b);
                    float scale = Math.min(this.size(b), (room - AIR * 2) / look.tall());
                    if (e instanceof com.windykindy49.dreamrift.bed.entity.Foe foe) {
                        // on this page the pointer is a torch: whatever it falls on is the thing it is by light
                        foe.pictured(mouseX >= px + 14 && mouseX < px + PW - 14 && mouseY >= ty && mouseY <= line);
                        look = this.looks(b)[0].towards(look, foe.up);
                    }
                    context.fill(px + 14, line, px + PW - 14, line + 1, 0x40806A9A);
                    if (e instanceof com.windykindy49.dreamrift.hotel.entity.SleeperEntity sleeper) {
                        com.windykindy49.dreamrift.hotel.client.HotelGui.asleep(context, px + PW / 2, ty + room / 2, scale, sleeper);
                    } else if (e != null) {
                        this.picture(context, px + PW / 2.0F, ty + room / 2.0F, scale, mouseX, mouseY, e, look);
                    }
                }
                case "draw" -> {
                    if (b.picture() != null) {
                        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
                        context.drawTexture(b.picture(), px, ty + 1, 0.0F, 0.0F, PW, b.high(), PW, b.high());
                    }
                }
                default -> {
                }
            }
            ty += piece.tall;
        }
        for (BookText.Line line : piece.lines) {
            this.renderLine(context, mouseX, mouseY, px, ty, line, piece.own ? GOLD : INK);
            ty += line.height();
        }
        return tip;
    }

    // ------------------------------------------------------------------------------------------------ the constellations

    /** What stands on the marker of the constellations. */
    private Text tab() {
        return Text.translatable("screen.dreamrift.constellations").append(" · " + ClientDream.stars).setStyle(BookText.TITLE);
    }

    private boolean overStars(double mouseX, double mouseY) {
        int x = this.left(), y = this.top();
        int tabWide = this.textRenderer.getWidth(this.tab()) + 22, tabX = x + W - 24 - tabWide;
        return mouseX >= tabX && mouseX < tabX + tabWide && mouseY >= y - 13 && mouseY < y + 3;
    }

    private static int lit(int constellation) {
        int n = 0;
        while (n < Stars.EACH && (Stars.clientMask >> constellation * Stars.EACH + n & 1) != 0) {
            n++;
        }
        return n;
    }

    /** Where the n-th star (from 0) of a constellation is drawn: {x, y} of its corner. */
    private int[] starAt(int constellation, int n) {
        // a constellation is not a ruled line: each star stands a little off it
        int[] lift = {0, -3, 2, -2, 1};
        return new int[]{this.left() + RX + 4 + n * 25, this.top() + 43 + constellation * 27 + lift[(n + constellation * 2) % 5]};
    }

    private void renderSky(DrawContext context, int mouseX, int mouseY, int x, int y) {
        int rx = x + RX, lx = x + LX;
        // on the left, what the stars are and where they come from
        this.title(context, Text.translatable("screen.dreamrift.constellations"), lx, y + TOP, GOLD);
        context.fill(lx, y + TOP + 11, lx + PW, y + TOP + 12, 0x60806A9A);
        int ty = y + TOP + 16;
        for (BookText.Line line : BookText.lay(this.textRenderer, I18n.translate("screen.dreamrift.book.sky", ClientDream.stars), PW, this::titleOf)) {
            if (ty + line.height() > y + H - 22) {
                break;
            }
            this.renderLine(context, mouseX, mouseY, lx, ty, line, INK);
            ty += line.height();
        }
        int hoverC = -1, hoverN = -1;
        for (int c = 0; c < Stars.CONSTELLATIONS.length; c++) {
            int lit = lit(c);
            context.drawText(this.textRenderer, Text.translatable("constellation.dreamrift." + Stars.CONSTELLATIONS[c]), rx, y + 30 + c * 27, lit == Stars.EACH ? GOLD : INK, false);
            for (int n = 1; n < Stars.EACH; n++) {
                // the thread between two stars: a few dots, gold where both ends burn
                int[] at = this.starAt(c, n), from = this.starAt(c, n - 1);
                for (int k = 1; k <= 3; k++) {
                    int px = from[0] + 5 + (at[0] - from[0]) * k / 4, py = from[1] + 5 + (at[1] - from[1]) * k / 4;
                    context.fill(px, py, px + 1, py + 1, n < lit ? 0xFFB8862C : 0xFFB9ADC6);
                }
            }
            for (int n = 0; n < Stars.EACH; n++) {
                int[] at = this.starAt(c, n);
                boolean over = mouseX >= at[0] - 2 && mouseX < at[0] + 13 && mouseY >= at[1] - 2 && mouseY < at[1] + 13;
                boolean can = n == lit && ClientDream.stars >= Stars.cost(n + 1);
                float u = n < lit ? 0.0F : n == lit ? (can && (System.currentTimeMillis() / 400L & 1L) == 0L ? 33.0F : 22.0F) : 44.0F;
                context.drawTexture(STARS, at[0], at[1], u, 0.0F, 11, 11, 64, 16);
                if (over) {
                    hoverC = c;
                    hoverN = n;
                }
            }
        }
        if (hoverC < 0 && this.held >= 0) {
            hoverC = this.held / Stars.EACH;
            hoverN = this.held % Stars.EACH;
        }
        int ly = y + 116;
        if (hoverC >= 0) {
            String key = "star.dreamrift." + Stars.CONSTELLATIONS[hoverC] + "." + (hoverN + 1);
            int lit = lit(hoverC);
            context.drawText(this.textRenderer, Text.translatable(key), rx, ly, GOLD, false);
            ly += 11;
            for (BookText.Line line : BookText.lay(this.textRenderer, I18n.translate(key + ".text"), PW, this::titleOf)) {
                this.renderLine(context, -1, -1, rx, ly, line, INK);
                ly += line.height();
            }
            String state = hoverN < lit ? I18n.translate("screen.dreamrift.star.lit") : hoverN > lit ? I18n.translate("screen.dreamrift.star.later")
                : I18n.translate("screen.dreamrift.star.cost", Stars.cost(hoverN + 1));
            this.hand(context, state, rx, y + H - 28, hoverN == lit && ClientDream.stars >= Stars.cost(hoverN + 1) ? GOLD : FAINT, false);
        } else {
            for (BookText.Line line : BookText.lay(this.textRenderer, I18n.translate("screen.dreamrift.constellations.hint", ClientDream.stars), PW, this::titleOf)) {
                this.renderLine(context, -1, -1, rx, ly, line, FAINT);
                ly += line.height();
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the hand on the book

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = this.left(), y = this.top();
        if (button == 1) {
            this.back();
            return true;
        }
        if (this.overStars(mouseX, mouseY)) {
            if (this.view.kind == SKY) {
                this.back();
            } else {
                this.go(new View(SKY, "", 0));
            }
            return true;
        }
        if (!this.history.isEmpty() && mouseX >= x + 6 && mouseX < x + 20 && mouseY >= y + 3 && mouseY < y + 15) {
            this.back();
            return true;
        }
        if (mouseY >= y + H - 20 && mouseY < y + H - 8) {
            if (mouseX >= x + 12 && mouseX < x + 32 && this.view.spread > 0) {
                this.flip(-1);
                return true;
            }
            if (mouseX >= x + W - 32 && mouseX < x + W - 12 && this.view.spread < this.spreads() - 1) {
                this.flip(1);
                return true;
            }
        }
        if (this.view.kind == CHAPTER && mouseX >= x + W - 36 && mouseX < x + W - 22 && mouseY >= y - 2 && mouseY < y + 14) {
            String id = this.view.id;
            if (this.marks.remove(id) || this.marks.size() < com.windykindy49.dreamrift.core.Sonnik.MARKS && this.marks.add(id)) {
                PacketByteBuf buf = PacketByteBufs.create();
                buf.writeString(id);
                ClientPlayNetworking.send(Net.BOOK_MARK, buf);
                this.turn();
            }
            return true;
        }
        if (this.view.kind == SKY) {
            for (int c = 0; c < Stars.CONSTELLATIONS.length; c++) {
                int n = lit(c);
                if (n >= Stars.EACH) {
                    continue;
                }
                int[] at = this.starAt(c, n);
                if (mouseX >= at[0] - 2 && mouseX < at[0] + 13 && mouseY >= at[1] - 2 && mouseY < at[1] + 13 && ClientDream.stars >= Stars.cost(n + 1)) {
                    PacketByteBuf buf = PacketByteBufs.create();
                    buf.writeVarInt(c);
                    ClientPlayNetworking.send(Net.STAR_LIGHT, buf);
                    return true;
                }
            }
        }
        for (Spot spot : this.spots) {
            if (spot.chapter != null && mouseX >= spot.x && mouseX < spot.x + spot.w && mouseY >= spot.y && mouseY < spot.y + spot.h) {
                if (spot.chapter.startsWith("#")) {
                    this.go(new View(CATEGORY, spot.chapter.substring(1), 0));
                    return true;
                }
                if (spot.chapter.startsWith("!")) {
                    PacketByteBuf buf = PacketByteBufs.create();
                    buf.writeString(spot.chapter.substring(1));
                    ClientPlayNetworking.send(Net.BOOK_ASK, buf);
                    this.client.getSoundManager().play(PositionedSoundInstance.master(ModSounds.PAGE_TURN, 1.3F, 0.35F));
                    return true;
                }
                if (!(this.view.kind == CHAPTER && this.view.id.equals(spot.chapter)) && this.open(spot.chapter)) {
                    return true;
                }
            }
        }
        if ((this.view.kind == HOME || this.view.kind == SEARCH) && this.search.mouseClicked(mouseX, mouseY, button)) {
            this.search.setFocused(true);
            this.setFocused(this.search);
            return true;
        }
        this.search.setFocused(false);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** The wheel turns the pages. */
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        int before = this.view.spread;
        this.flip(-(int)Math.signum(amount));
        return before != this.view.spread || super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.search.isFocused() && (this.view.kind == HOME || this.view.kind == SEARCH)) {
            if (keyCode == 256) {
                this.search.setText("");
                this.search.setFocused(false);
                return true;
            }
            return this.search.keyPressed(keyCode, scanCode, modifiers) || keyCode != 256;
        }
        if (keyCode == 259) {
            this.back();
            return true;
        }
        if (keyCode == 263 || keyCode == 266) {
            this.flip(-1);
            return true;
        }
        if (keyCode == 262 || keyCode == 267) {
            this.flip(1);
            return true;
        }
        if (this.client != null && this.client.options.inventoryKey.matchesKey(keyCode, scanCode)) {
            this.close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (this.search.isFocused() && (this.view.kind == HOME || this.view.kind == SEARCH)) {
            return this.search.charTyped(chr, modifiers);
        }
        return super.charTyped(chr, modifiers);
    }
}
