package com.windykindy49.dreamrift.bed.room;

/**
 * The shelf of books, and the three on it that somebody has left lying open. The mark of each hangs down over the edge of its board to the board below: by the marks one gets from one to the next.
 */
public final class Shelves extends Brush {
    /** Where each lies: the board it lies on, its two sides from north to south, and where its fold and its mark are. */
    public static final int[][] BOOKS = {{41, 17, 36, 26}, {59, 14, 29, 21}, {77, 15, 36, 25}};
    /** The depth of the shelf: its edge is there. */
    static final int EDGE = 13;

    Shelves(Sheet s) {
        super(s);
    }

    void open(int which) {
        int y = BOOKS[which][0], z0 = BOOKS[which][1], z1 = BOOKS[which][2], fold = BOOKS[which][3];
        String[] cover = {"red", "blue", "yellow"}, mark = {"red", "blue", "green"};
        // what stood there has been pushed aside, up to the board above
        this.s.box(1, y, z0 - 1, EDGE, y + 15, z1 + 1, 0);
        for (int z = z0; z <= z1; z++) {
            double off = Math.abs(z + 0.5 - fold - 0.5);
            this.s.box(2, y, z, EDGE, y, z, this.m("bed_cover[color=" + cover[which] + ",gilt=" + (z == z0 || z == z1) + "]"));
            int thick = off < 1.0 ? 1 : off < 3.0 ? 2 : z == z0 || z == z1 ? 2 : 3;
            for (int x = 3; x <= EDGE; x++) {
                this.s.box(x, y + 1, z, x, y + thick - 1, z, this.pages('y'));
                boolean rim = x == 3 || x == EDGE || z == z0 || z == z1;
                this.s.set(x, y + thick, z, rim || off < 1.0 ? this.pages('y') : this.m("bed_open_page[which=" + (which + 1) + "]"));
            }
        }
        // the mark: a ribbon down to the board below
        for (int k = 3; k <= EDGE; k++) {
            this.s.set(k, y + 1, fold, this.cloth(mark[which]));
        }
        for (int k = y + 1; k >= y - (which == 0 ? 19 : 14); k--) {
            this.s.set(EDGE + 1, k, fold, this.m("bed_bookmark[facing=east,which=" + (which + 1) + "]"));
        }
        // and what stands on the open pages, so that one sees what sort of book it is
        switch (which) {
            case 0 -> {
                // folded paper that has stood up: three firs and a wolf
                int leaf = this.m("bed_print[ink=leaf]"), gray = this.m("bed_print[ink=gray]"), red = this.m("bed_print[ink=red]");
                for (int[] t : new int[][]{{4, z0 + 3, 9}, {6, z0 + 7, 7}, {4, z1 - 3, 8}}) {
                    for (int k = 0; k < t[2]; k++) {
                        int w = (t[2] - k) / 3;
                        this.s.box(t[0], y + 4 + k, t[1] - w, t[0], y + 4 + k, t[1] + w, k == 0 ? this.m("bed_print[ink=bark]") : leaf);
                    }
                }
                this.s.box(8, y + 5, z1 - 8, 8, y + 7, z1 - 4, gray);
                this.s.box(8, y + 7, z1 - 9, 8, y + 9, z1 - 8, gray);
                this.s.set(8, y + 4, z1 - 8, gray);
                this.s.set(8, y + 4, z1 - 4, gray);
                this.s.set(8, y + 8, z1 - 9, red);
            }
            case 1 -> {
                // the front of a house, with a flap for every window
                int wall = this.m("bed_print[ink=rose]"), roof = this.m("bed_print[ink=red]");
                this.s.box(4, y + 3, z0 + 3, 4, y + 9, z1 - 3, wall);
                for (int k = 0; k < 4; k++) {
                    this.s.box(4, y + 10 + k, z0 + 3 + k, 4, y + 10 + k, z1 - 3 - k, roof);
                }
                for (int k = 0; k < 3; k++) {
                    this.s.box(4, y + 7, z0 + 4 + k * 3, 4, y + 8, z0 + 4 + k * 3, this.m("bed_print[ink=" + (k == 1 ? "gold" : "sky") + "]"));
                    this.s.box(4, y + 4, z0 + 4 + k * 3, 4, y + 5, z0 + 4 + k * 3, this.m("bed_print[ink=" + (k == 1 ? "bark" : "sky") + "]"));
                }
            }
            default -> {
                // nothing yet but lines; and the wax lies beside it
                for (int k = 0; k < 5; k++) {
                    this.s.set(5 + k, y + 4, z0 + 5, this.m("bed_wax[axis=x,color=red,part=" + (k == 4 ? "tip" : k == 0 ? "end" : "body") + "]"));
                    this.s.set(6 + k, y + 4, z1 - 4, this.m("bed_wax[axis=x,color=blue,part=" + (k == 4 ? "tip" : k == 0 ? "end" : "body") + "]"));
                }
            }
        }
    }
}
