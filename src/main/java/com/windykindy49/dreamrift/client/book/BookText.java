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
 * begins {@code ~ } is in another hand: somebody has written in this book who writes as you do, only leaning the other way.
 */
public final class BookText {
    /** The small hand the book is written in. */
    public static final Style HAND = Style.EMPTY.withFont(new Identifier("minecraft", "uniform"));
    public static final int LINE = 9, GAP = 4, HEAD = 12;

    public record Seg(String text, int x, boolean bold, String link) {
    }

    /** A line as it is set: its pieces, how tall it is, whether it is a heading, and whether it is in the other hand. */
    public record Line(List<Seg> segs, int height, boolean heading, boolean other) {
        public Line(List<Seg> segs, int height, boolean heading) {
            this(segs, height, heading, false);
        }
    }

    private record Word(String text, boolean bold, String link, boolean glue) {
    }

    private BookText() {
    }

    public static Text styled(String text, boolean bold) {
        return Text.literal(text).setStyle(bold ? HAND.withBold(true) : HAND);
    }

    public static int width(TextRenderer tr, String text, boolean bold) {
        return tr.getWidth(styled(text, bold));
    }

    /** Sets a text into lines no wider than this. A way to a chapter that is not named in words bears the chapter's title. */
    public static List<Line> lay(TextRenderer tr, String raw, int width, Function<String, String> titleOf) {
        List<Line> lines = new ArrayList<>();
        for (String para : raw.split("\n", -1)) {
            if (para.isBlank()) {
                if (!lines.isEmpty() && lines.get(lines.size() - 1).height != GAP) {
                    lines.add(new Line(List.of(), GAP, false));
                }
                continue;
            }
            boolean other = para.startsWith("~ ");
            if (other) {
                para = para.substring(2);
            }
            boolean heading = para.startsWith("## ");
            if (heading) {
                para = para.substring(3);
            }
            List<Word> words = words(para, heading, titleOf);
            List<Seg> segs = new ArrayList<>();
            int x = 0;
            int space = width(tr, " ", false);
            // words stuck to one another (a bracket before a way to a chapter, a comma after it) go to the next line together
            for (int i = 0; i < words.size();) {
                int end = i + 1;
                while (end < words.size() && words.get(end).glue) {
                    end++;
                }
                int wide = 0;
                for (int k = i; k < end; k++) {
                    wide += width(tr, words.get(k).text, words.get(k).bold);
                }
                int lead = segs.isEmpty() ? 0 : space;
                if (!segs.isEmpty() && x + lead + wide > width) {
                    lines.add(new Line(segs, heading ? HEAD : LINE, heading, other));
                    segs = new ArrayList<>();
                    x = 0;
                    lead = 0;
                }
                x += lead;
                for (int k = i; k < end; k++) {
                    Word w = words.get(k);
                    segs.add(new Seg(w.text, x, w.bold, w.link));
                    x += width(tr, w.text, w.bold);
                }
                i = end;
            }
            if (!segs.isEmpty()) {
                lines.add(new Line(segs, heading ? HEAD : LINE, heading, other));
            }
        }
        while (!lines.isEmpty() && lines.get(lines.size() - 1).height == GAP) {
            lines.remove(lines.size() - 1);
        }
        return lines;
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
