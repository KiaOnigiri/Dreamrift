package com.windykindy49.dreamrift.bed.room;

/**
 * What is drawn on the two leaves of paper in somebody else's nursery. On the one is what this child is afraid of; on the other what it has thought of against it.
 * It has not told anybody. A letter is a crayon, a dot the paper.
 */
public final class Drawings {
    private Drawings() {
    }

    static String ink(char c) {
        return switch (c) {
            case 'k' -> "black";
            case 'g' -> "gray";
            case 'r' -> "red";
            case 'o' -> "orange";
            case 'y' -> "yellow";
            case 'l' -> "lime";
            case 'e' -> "green";
            case 'c' -> "light_blue";
            case 'b' -> "blue";
            case 'p' -> "purple";
            case 'n' -> "brown";
            case 'i' -> "pink";
            default -> "white";
        };
    }

    // she stands in a hole in the floor on legs that have no end, and somebody quite small stands at the edge of it
    private static final String[][] HEIGHT = {{
        "........gggggg........",
        "........gkggyyyyyy....",
        "........gggggg........",
        "..........ggg.........",
        "..........ggg....r....",
        "...........ggg..iii...",
        "............ggg.iii...",
        "............ggg..r....",
        "nnnnnnn....gggg.rrr...",
        "nnnnnnn...ggggg.rrr...",
        "nnnnnnnkkkgkkgknnnnnnn",
        "kkkkkkkkkkgkkgkkkkkkkk",
        "kkkkkkkkkkgkkgkkkkkkkk",
        "kkkkkkkkkkgkkgkkkkkkkk",
        "kkkkkkkkkkgkkgkkkkkkkk",
        "kkkkkkkkkkgkkgkkkkkkkk"}, {
        "......................",
        "..rr..............rr..",
        ".iiii............iiii.",
        ".iiii............iiii.",
        "..rr......bb......rr..",
        ".rrrr....bbbb....rrrr.",
        "..rr......bb......rr..",
        "nnnnnnn...kk...nnnnnnn",
        "nnnnnnn...kk...nnnnnnn",
        "kkkkkkk..kkkk..kkkkkkk",
        "kkkkkkkk.kkkk.kkkkkkkk",
        "kkkkk...kkkkkk..ckkkkk",
        "kkkk.ii..kkkk..ccckkkk",
        "kkk.iiii.yyyy.ccccckkk",
        "kkkiiiiiyyyyyycccccckk",
        "kkkkkkkkkkkkkkkkkkkkkk"}};
    // he is as long as the carpet, and he comes out where the water goes in
    private static final String[][] WATER = {{
        "......................",
        "....................gg",
        "...........iii.....ggg",
        "...........iii......g.",
        "............r.......c.",
        "bbbbbbbbbbb.r.bbbbbb.b",
        "ccccccccccccccccccccbc",
        "cccceeeeeeecccccccccbc",
        "ccceeeeeeeeeeeccccccec",
        "ceeyeeeeeeeeeeeecccece",
        "eeeeeeeeeeeeeeeeeeeeee",
        "ek.k.k.keeeeeeeeeeeece",
        "ccceeeeeeeeeeeeecccecc",
        "cccceeeceeeecccccccccc",
        "cccccccccccccccccccccc",
        "nnnnnnnnnnnnnnnnnnnnnn"}, {
        "......................",
        "......yyyy............",
        ".....yykyyoo..........",
        "......yyyy...iii......",
        "..yyyyyyyyyy.iii......",
        "bbbyyyyyyyyyyrrrbbbbbb",
        "cccccyyyyyycccrccccccc",
        "ccccccccccccccrccccccc",
        "ccccccccccccccgccccccc",
        "ccccccccccccccgccccccc",
        "ccccccccccccccgccccccc",
        "cccccccccccccrrrcccccc",
        "nnnnnnnnnnn.kkkkk.nnnn",
        "nnnnnnnnnnnn.kbk.nnnnn",
        "nnnnnnnnnnnnnkbknnnnnn",
        "nnnnnnnnnnnnnkbknnnnnn"}};
    // a cloud has got into the room, and it has arms
    private static final String[][] STORM = {{
        "...ggggggg......ggg...",
        "..gggggggggggggggggg..",
        ".gggyygggggggyygggggg.",
        ".gggyygggggggyygggggg.",
        "..ggggggggggggggggggg.",
        "...ggggggggggggggggg..",
        "..ggg..ggggggggg..ggg.",
        "..ggg...ggggggg...ggg.",
        ".ggg....yyggggg....ggg",
        ".ggg...yyyggggg....ggg",
        "ggg...yyyy.gggg.....gg",
        "g.g....yyy.gg.gg...g.g",
        "......yyy..gg..gg.....",
        ".....yy...ggg..ggg....",
        "....y....gggg..gggg...",
        "nnnnnnnnnnnnnnnnnnnnnn"}, {
        "..yy..................",
        "...yy........r........",
        "....yyy.....r.........",
        "...yy...oo.r.......g..",
        "..yy..oooooo......ggg.",
        ".y...oooooooo.....gyg.",
        ".....oooooooo......gg.",
        "..r..oooooooo.r....gg.",
        "...r..oooooo.r....ggg.",
        "........oo.......g.g..",
        "...iii..nn........g...",
        "...iii.nn........gg...",
        "...rrrnn..............",
        "...rrr................",
        "...r.r................",
        "nnnnnnnnnnnnnnnnnnnnnn"}};
    // she is white and soft, and has no mouth; and where she lies there are no notes
    private static final String[][] SILENCE = {{
        "......................",
        "......gggggg..........",
        ".....g......g.........",
        "....g........g....k...",
        "....g.k....k.g....kk..",
        "....g........g....k.k.",
        "....g...ii...g..kkk...",
        "....g...ii...g..kkk...",
        "...g....ii....g.......",
        "...g....ii.....g......",
        "..g............g......",
        "..g.............gg....",
        ".g................ggg.",
        ".g...................g",
        "g....................g",
        "gggggggggggggggggggggg"}, {
        "...k..................",
        "...kk........k........",
        "...k.k.......kk.......",
        ".kkk.........k.k......",
        ".kkk.......kkk........",
        "...........kkk........",
        "....rrrrrrrrrrrr......",
        "...rrrrrrrrrrrrrr..y..",
        "...ryyyyyyyyyyyyr.yy..",
        "...rr..k....k..rrnn...",
        "...rr..........rr.....",
        "...rrrrrrrrrrrrrr.....",
        "...rrrrryyrrrrrrr.....",
        "...rrrrryyrrrrrrr.....",
        "...rrrrrrrrrrrrrr.....",
        "nnnnnnnnnnnnnnnnnnnnnn"}};

    /** {@code which}: 0 the fear, 1 what helps. The rows from the highest down. */
    public static String[] of(Dread d, int which) {
        return switch (d) {
            case HEIGHT -> HEIGHT[which];
            case WATER -> WATER[which];
            case STORM -> STORM[which];
            case SILENCE -> SILENCE[which];
        };
    }
}
