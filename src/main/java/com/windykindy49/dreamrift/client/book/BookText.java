package com.windykindy49.dreamrift.client.book;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * The words of the dream book, set on the page. They are written with a little marking: {@code **bold**}, {@code [[chapter]]} or
 * {@code [[chapter|words]]} for a way to another chapter, a line beginning {@code ## } for a heading, an empty line between paragraphs. A line that
 * begins {@code > } is an omen, as old dream books have them: it stands in the middle of the page with a little ornament under it, and the paragraph
 * after it begins with an initial. A line that begins {@code ~ } is in another hand: somebody has written in this book who writes as you do, only leaning
 * the other way.
 */
public final class BookText {
    /** What the book is set in: its words, those that are to be seen, those that lean, its titles, and its initials. */
    public static final Style HAND = face("book"), BOLD = face("book_bold"), LEAN = face("book_italic"), TITLE = face("book_title"), INITIAL = face("book_initial");
    public static final int LINE = 9, GAP = 4, HEAD = 12;
    /** How high the ornament under an omen is, how high the field of an initial, and how far the words keep from it. */
    public static final int FLOURISH = 13, FIELD = 18, ASIDE = 3;

    /** What a line is. */
    public enum Kind { WORDS, HEADING, OTHER, OMEN, FLOURISH }

    public record Seg(String text, int x, boolean bold, String link) {
    }

    /** A line as it is set: its pieces, how tall it is, what it is, and the initial that stands before it, if one does. */
    public record Line(List<Seg> segs, int height, Kind kind, String initial) {
        public Line(List<Seg> segs, int height, Kind kind) {
            this(segs, height, kind, null);
        }

        public boolean heading() {
            return this.kind == Kind.HEADING;
        }

        public boolean other() {
            return this.kind == Kind.OTHER;
        }

        /** Whether it is no line at all, but the air between two paragraphs. */
        public boolean gap() {
            return this.segs.isEmpty() && this.initial == null && this.height < LINE;
        }
    }

    private record Word(String text, boolean bold, String link, boolean glue) {
    }

    private BookText() {
    }

    private static Style face(String name) {
        return Style.EMPTY.withFont(new Identifier("dreamrift", name));
    }

    public static Text styled(String text, boolean bold) {
        return Text.literal(text).setStyle(bold ? BOLD : HAND);
    }

    public static int width(TextRenderer tr, String text, boolean bold) {
        return tr.getWidth(styled(text, bold));
    }

    /** How wide the field of an initial is: a square, unless the letter is a broad one. */
    public static int field(TextRenderer tr, String initial) {
        return Math.max(FIELD, tr.getWidth(Text.literal(initial).setStyle(INITIAL)) + 3);
    }

    /** Sets a text into lines no wider than this. A way to a chapter that is not named in words bears the chapter's title. */
    public static List<Line> lay(TextRenderer tr, String raw, int width, Function<String, String> titleOf) {
        List<Line> lines = new ArrayList<>();
        boolean omen = false;
        for (String para : raw.split("\n", -1)) {
            if (para.isBlank()) {
                if (!lines.isEmpty() && lines.get(lines.size() - 1).height != GAP && lines.get(lines.size() - 1).kind != Kind.FLOURISH) {
                    lines.add(new Line(List.of(), GAP, Kind.WORDS));
                }
                continue;
            }
            Kind kind = para.startsWith("> ") ? Kind.OMEN : para.startsWith("~ ") ? Kind.OTHER : para.startsWith("## ") ? Kind.HEADING : Kind.WORDS;
            para = para.substring(kind == Kind.WORDS ? 0 : kind == Kind.HEADING ? 3 : 2);
            // (the other one writes headings too: they are of his hand, and as thick as he can make them)
            boolean thick = kind == Kind.HEADING || kind == Kind.OTHER && para.startsWith("## ");
            List<Word> words = words(thick && kind == Kind.OTHER ? para.substring(3) : para, thick, titleOf);
            // the first paragraph after an omen begins with an initial, two lines deep
            String initial = null;
            int field = 0, first = lines.size();
            if (omen && kind == Kind.WORDS && !words.isEmpty() && Character.isLetter(words.get(0).text.codePointAt(0))) {
                Word w = words.get(0);
                int cut = Character.charCount(w.text.codePointAt(0));
                initial = w.text.substring(0, cut).toUpperCase(java.util.Locale.ROOT);
                field = field(tr, initial) + ASIDE;
                if (w.text.length() > cut) {
                    words.set(0, new Word(w.text.substring(cut), w.bold, w.link, false));
                } else {
                    words.remove(0);
                }
            }
            omen = kind == Kind.OMEN;
            List<Seg> segs = new ArrayList<>();
            int x = field;
            int space = wide(tr, " ", false, kind);
            // words stuck to one another (a bracket before a way to a chapter, a comma after it) go to the next line together
            for (int i = 0; i < words.size();) {
                int end = i + 1;
                while (end < words.size() && words.get(end).glue) {
                    end++;
                }
                int wide = 0;
                for (int k = i; k < end; k++) {
                    wide += wide(tr, words.get(k).text, words.get(k).bold, kind);
                }
                int lead = segs.isEmpty() ? 0 : space;
                if (!segs.isEmpty() && x + lead + wide > width) {
                    lines.add(done(segs, x, width, kind, lines.size() == first ? initial : null));
                    segs = new ArrayList<>();
                    x = lines.size() - first < 2 ? field : 0;
                    lead = 0;
                }
                x += lead;
                for (int k = i; k < end; k++) {
                    Word w = words.get(k);
                    segs.add(new Seg(w.text, x, w.bold, w.link));
                    x += wide(tr, w.text, w.bold, kind);
                }
                i = end;
            }
            if (!segs.isEmpty() || initial != null && lines.size() == first) {
                lines.add(done(segs, x, width, kind, lines.size() == first ? initial : null));
            }
            if (initial != null && lines.size() == first + 1) {
                lines.add(new Line(List.of(), LINE, Kind.WORDS));
            }
            if (omen) {
                lines.add(new Line(List.of(), FLOURISH, Kind.FLOURISH));
            }
        }
        while (!lines.isEmpty() && lines.get(lines.size() - 1).height == GAP) {
            lines.remove(lines.size() - 1);
        }
        return lines;
    }

    private static int wide(TextRenderer tr, String text, boolean bold, Kind kind) {
        return kind == Kind.OMEN ? tr.getWidth(Text.literal(text).setStyle(LEAN)) : width(tr, text, bold);
    }

    /** A line that is full. An omen stands in the middle of the page. */
    private static Line done(List<Seg> segs, int x, int width, Kind kind, String initial) {
        if (kind == Kind.OMEN) {
            int in = Math.max(0, (width - x) / 2);
            segs = new ArrayList<>(segs.stream().map(s -> new Seg(s.text, s.x + in, s.bold, s.link)).toList());
        }
        return new Line(segs, kind == Kind.HEADING ? HEAD : LINE, kind, initial);
    }

    private static void split(List<Word> out, String text, boolean bold, String link, boolean glueFirst) {
        boolean first = true;
        for (String w : text.split(" ")) {
            if (w.isEmpty()) {
                first = false;
                continue;
            }
            out.add(new Word(w, bold, link, first && glueFirst));
            first = false;
        }
    }

    private static List<Word> words(String para, boolean heading, Function<String, String> titleOf) {
        List<Word> out = new ArrayList<>();
        boolean bold = heading;
        int i = 0;
        StringBuilder run = new StringBuilder();
        // whether what comes next is stuck to what came before, with no space between: a comma after a link, the end of a bold word
        boolean glue = false;
        while (i < para.length()) {
            if (para.startsWith("**", i)) {
                split(out, run.toString(), bold, null, glue);
                glue = run.length() > 0 ? run.charAt(run.length() - 1) != ' ' : glue;
                run.setLength(0);
                bold = !bold;
                i += 2;
                continue;
            }
            if (para.startsWith("[[", i)) {
                int end = para.indexOf("]]", i);
                if (end > 0) {
                    split(out, run.toString(), bold, null, glue);
                    glue = run.length() > 0 ? run.charAt(run.length() - 1) != ' ' : glue;
                    run.setLength(0);
                    String inner = para.substring(i + 2, end);
                    int bar = inner.indexOf('|');
                    String id = bar < 0 ? inner : inner.substring(0, bar);
                    String shown = bar < 0 ? titleOf.apply(id) : inner.substring(bar + 1);
                    split(out, shown, bold, id, glue);
                    glue = true;
                    i = end + 2;
                    continue;
                }
            }
            char c = para.charAt(i++);
            if (run.length() == 0 && c == ' ') {
                glue = false;
                continue;
            }
            run.append(c);
        }
        split(out, run.toString(), bold, null, glue);
        return out;
    }
}
