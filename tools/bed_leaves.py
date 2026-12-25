#!/usr/bin/env python3
"""«Under the bed»: what the child has drawn before it fell asleep: a leaf for each of the seven nights, thirty-two dots by thirty-two, in the eight waxes of the album. It hangs by the crack
where one comes in, and tells what this night is afraid of. Drawn large with the hand of bed_draw.py and laid down in dots; writes bed/draw/Fears.java."""
import math, os
import numpy as np
from bed_draw import Page, Y, N, U, G, R, K, P

W_ = 'FFFFFF'
INK = {Y: 1, N: 2, U: 3, G: 4, R: 5, K: 6, P: 7, W_: 8}
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift', 'bed', 'draw', 'Fears.java')
LEAVES = []


def leaf(name):
    def go(f):
        p = Page(128, sum(ord(c) * (i + 5) for i, c in enumerate(name)))
        p.tooth[:] = 0.2                                                     # (large dots have no grain in them)
        f(p)
        cols = np.array([[int(c[i:i + 2], 16) for i in (0, 2, 4)] for c in INK], float)
        idx = list(INK.values())
        out = []
        for y in range(32):
            for x in range(32):
                a = p.a[y * 4:y * 4 + 4, x * 4:x * 4 + 4]
                c = p.c[y * 4:y * 4 + 4, x * 4:x * 4 + 4]
                if a.mean() < 0.42:
                    out.append('0')
                    continue
                # the wax there is the most of in this dot, and not a mixture of two
                near = np.argmin(((c[..., None, :] - cols) ** 2).sum(-1), axis=-1)
                n = np.bincount(near.ravel(), a.ravel(), len(idx))
                out.append(str(idx[int(np.argmax(n))]))
        LEAVES.append((name, ''.join(out)))
    return go


def solid(p, poly, c):
    """Coloured in without leaving anything out."""
    return p.fill(poly, c, 20, 3.0, 5.0, 1.3)


def blob(p, x, y, rx, ry, c):
    p.lay(np.clip(1.5 - np.hypot((p.xx - x) / rx, (p.yy - y) / ry) * 1.0, 0, 1) > 0.5, c, 1.4)
    return p


def patch(p, x0, y0, x1, y1, c):
    p.lay(((p.xx >= x0) & (p.xx < x1) & (p.yy >= y0) & (p.yy < y1)).astype(float), c, 1.4)
    return p


@leaf('dust')
def _(p):
    # three of them under a bed, with ears
    patch(p, 0, 0, 128, 20, N)
    for x, y, r in ((44, 84, 26), (96, 100, 15), (100, 60, 11)):
        blob(p, x, y, r, r * 0.92, K)
        for q in (-1, 1):
            p.line([(x + q * r * 0.4, y - r * 0.7), (x + q * r * 0.75, y - r * 1.6)], K, 7 if r > 20 else 5, 1.4, 0.2)
        e = 4 if r < 20 else 6
        for q in (-1, 1):
            patch(p, x + q * r * 0.4 - e / 2 - 1, y - r * 0.3, x + q * r * 0.4 + e / 2 + 1, y - r * 0.3 + e + 2, Y)
    for i in range(9):
        a = i / 9 * 6.28
        p.line([(44 + math.cos(a) * 24, 84 + math.sin(a) * 22), (44 + math.cos(a) * 32, 84 + math.sin(a) * 30)], K, 4, 1.4, 0.2)
    p.line([(0, 120), (128, 120)], N, 5, 1.4, 0.3)


@leaf('soldier')
def _(p):
    # a key in his back, and he is no friend any more
    patch(p, 46, 6, 82, 30, R).line([(42, 30), (86, 30)], K, 5, 1.4, 0.2)
    blob(p, 64, 42, 15, 13, P)
    for q in (-1, 1):
        p.line([(64 + q * 11, 34), (64 + q * 4, 40)], K, 5, 1.4, 0.2)
    p.line([(56, 50), (62, 46), (66, 50), (72, 46)], K, 4, 1.4, 0.1, False)
    patch(p, 46, 56, 82, 90, U).line([(46, 58), (82, 88)], W_, 5, 1.4, 0.2).line([(82, 58), (46, 88)], W_, 5, 1.4, 0.2)
    p.line([(54, 90), (50, 120)], K, 9, 1.4, 0.2).line([(74, 90), (80, 118)], K, 9, 1.4, 0.2)
    p.line([(46, 62), (24, 72), (18, 50)], U, 8, 1.4, 0.3).line([(18, 60), (18, 14)], K, 5, 1.4, 0.2)
    p.line([(82, 70), (98, 70)], Y, 6, 1.4, 0.2).ring(108, 62, 8, 8, Y, 6).ring(108, 80, 8, 8, Y, 6)
    p.line([(0, 124), (128, 124)], N, 5, 1.4, 0.3)


@leaf('branch')
def _(p):
    # a hand over somebody who sleeps
    p.line([(0, 14), (40, 26), (74, 40)], K, 15, 1.4, 0.8)
    for x1, y1, w in ((116, 34, 6), (112, 58, 7), (92, 78, 7), (66, 74, 6)):
        p.line([(74, 40), ((74 + x1) / 2 + 5, (40 + y1) / 2 - 3), (x1, y1)], K, w, 1.4, 0.4).line([(x1, y1), (x1 + 4, y1 + 9)], K, 4, 1.4, 0.2)
    p.line([(30, 22), (44, 6)], K, 6, 1.4, 0.3).line([(46, 28), (40, 48)], K, 5, 1.4, 0.3)
    p.line([(8, 84), (8, 122)], N, 7, 1.4, 0.2).line([(120, 92), (120, 122)], N, 7, 1.4, 0.2)
    patch(p, 12, 94, 116, 104, W_)
    for i, c in enumerate((R, Y, U, G)):
        patch(p, 48 + i * 17, 90, 65 + i * 17, 112, c)
    blob(p, 30, 88, 11, 10, P).line([(24, 88), (28, 88)], K, 4, 1.4, 0.1).line([(33, 88), (37, 88)], K, 4, 1.4, 0.1)


@leaf('doll')
def _(p):
    blob(p, 64, 42, 36, 38, N)
    blob(p, 64, 46, 27, 29, W_)
    blob(p, 53, 44, 7, 7, K)
    p.line([(70, 38), (82, 50)], R, 5, 1.4, 0.1, False).line([(82, 38), (70, 50)], R, 5, 1.4, 0.1, False).line([(76, 50), (77, 66)], R, 4, 1.4, 0.2)
    p.line([(57, 63), (64, 60), (71, 63)], R, 4, 1.4, 0.1)
    patch(p, 44, 58, 50, 63, P)
    solid(p, [(50, 78), (78, 78), (104, 124), (24, 124)], P)
    p.line([(52, 84), (24, 92), (8, 84)], P, 8, 1.4, 0.2)
    blob(p, 108, 92, 13, 13, K)
    for x, y in ((103, 87), (113, 87), (103, 97), (113, 97)):
        patch(p, x - 2, y - 2, x + 2, y + 2, W_)


@leaf('moth')
def _(p):
    # a door that is open a little; who looks out, and what flies there
    patch(p, 6, 8, 74, 122, N)
    patch(p, 30, 16, 60, 116, K)
    patch(p, 38, 56, 44, 63, Y); patch(p, 49, 56, 55, 63, Y)
    for i in range(3):
        patch(p, 8 + i * 8, 76 + i * 4, 12 + i * 8, 96 + i * 4, K)
    for q in (-1, 1):
        solid(p, [(98, 40), (98 + q * 22, 20), (98 + q * 28, 36), (98 + q * 18, 50)], Y)
        solid(p, [(98, 44), (98 + q * 18, 52), (98 + q * 12, 66)], R)
        patch(p, 98 + q * 18 - 3, 32, 98 + q * 18 + 3, 38, K)
        p.line([(98, 30), (98 + q * 9, 16)], K, 4, 1.4, 0.2)
    p.line([(98, 28), (98, 62)], K, 8, 1.4, 0.2)
    p.line([(0, 124), (128, 124)], N, 5, 1.4, 0.3)


@leaf('sitter')
def _(p):
    # so tall that his hat touches the edge of the leaf
    p.line([(98, 122), (98, 74), (124, 74), (124, 122)], N, 6, 1.4, 0.3, False).line([(124, 76), (124, 34)], N, 6, 1.4, 0.3)
    p.line([(46, 74), (42, 120)], U, 12, 1.4, 0.4).line([(68, 74), (74, 120)], U, 12, 1.4, 0.4)
    solid(p, [(34, 38), (80, 38), (84, 80), (30, 80)], G)
    p.line([(36, 42), (14, 62), (8, 92)], G, 9, 1.4, 0.4).line([(78, 42), (98, 58), (92, 88)], G, 9, 1.4, 0.4)
    p.line([(36, 39), (56, 46), (78, 39)], R, 8, 1.4, 0.3)
    blob(p, 57, 24, 17, 14, K)
    patch(p, 46, 20, 53, 27, Y); patch(p, 61, 20, 68, 27, Y)
    p.line([(48, 33), (53, 30), (57, 34), (62, 30), (67, 33)], W_, 4, 1.5, 0.1, False)
    patch(p, 42, 0, 72, 12, N).line([(32, 13), (82, 13)], N, 5, 1.4, 0.2)
    blob(p, 22, 110, 6, 6, P); p.line([(22, 116), (22, 124)], R, 6, 1.4, 0.1)


@leaf('bogey')
def _(p):
    # there is no room for him on it
    patch(p, 0, 0, 128, 12, N)
    p.line([(40, 20), (24, 2)], R, 7, 1.4, 0.2).line([(88, 20), (104, 2)], Y, 7, 1.4, 0.2)
    solid(p, [(28, 20), (100, 20), (122, 60), (126, 128), (2, 128), (6, 60)], K)
    blob(p, 64, 70, 54, 56, K)
    for q in (-1, 1):
        blob(p, 64 + q * 24, 52, 14, 14, Y); blob(p, 64 + q * 23, 53, 4, 6, K)
    n = 7
    p.line([(22 + 84 * i / (2 * n), 84 if i % 2 == 0 else 102) for i in range(2 * n + 1)], W_, 6, 1.6, 0.1, False)


def main():
    rows = []
    for name, s in LEAVES:
        parts = [s[i:i + 128] for i in range(0, 1024, 128)]
        rows.append(f'        // {name}\n        ' + '\n            + '.join(f'"{q}"' for q in parts))
    src = '''package com.windykindy49.dreamrift.bed.draw;

/** What the child drew before it fell asleep: a leaf for each night, of what it is afraid of in that one. Written by tools/bed_leaves.py. */
final class Fears {
    private static final String[] LEAVES = {
%s
    };

    private Fears() {
    }

    static int count() {
        return LEAVES.length;
    }

    /** The leaf of this night, the first being nought. */
    static byte[] leaf(int night) {
        String s = LEAVES[Math.floorMod(night, LEAVES.length)];
        byte[] b = new byte[Leaf.DOTS];
        for (int i = 0; i < b.length; i++) {
            b[i] = (byte)(s.charAt(i) - '0');
        }
        return b;
    }
}
''' % ',\n'.join(rows)
    if not os.path.exists(OUT) or open(OUT).read() != src:
        open(OUT, 'w').write(src)
    print(len(LEAVES), 'leaves by the crack')


if __name__ == '__main__':
    main()
