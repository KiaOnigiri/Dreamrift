package com.windykindy49.dreamrift.bed.room;

/** What everything in the room is painted with: the materials by their names, laid on one sheet. */
abstract class Brush {
    final Sheet s;

    Brush(Sheet s) {
        this.s = s;
    }

    final int m(String state) {
        return this.s.of(state);
    }

    final int wood(String tone, char axis) {
        return this.m("bed_wood[tone=" + tone + ",axis=" + axis + "]");
    }

    final int paint(String color) {
        return this.m("bed_paint[color=" + color + ",cut=false]");
    }

    final int groove(String color) {
        return this.m("bed_paint[color=" + color + ",cut=true]");
    }

    final int cloth(String color) {
        return this.m("bed_cloth[color=" + color + "]");
    }

    final int knit(String color) {
        return this.m("bed_knit[color=" + color + "]");
    }

    final int plush(String color) {
        return this.m("bed_plush[color=" + color + "]");
    }

    final int tin(String color) {
        return this.m("bed_tin[color=" + color + "]");
    }

    final int rubber(String color) {
        return this.m("bed_rubber[color=" + color + "]");
    }

    final int glow(String kind) {
        return this.m("bed_glow[kind=" + kind + "]");
    }

    final int metal(String kind) {
        return this.m("bed_metal[kind=" + kind + "]");
    }

    final int card() {
        return this.m("bed_card");
    }

    final int pages(char axis) {
        return this.m("bed_pages[axis=" + axis + "]");
    }

    static double chance(int a, int b, int c, int seed) {
        return Sheet.chance(a, b, c, seed);
    }
}
