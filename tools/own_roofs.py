"""What stands under the stars outside of the windows of a number: the roofs of the house, one behind the other, with chimneys and lit windows, and on one of them its sign.
    python3 tools/own_roofs.py"""
import os, sys, random
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hotel_kit import *
from px import save

W = 512
def hexa(c): return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) + (255,)
class Row:
    """One row of houses, from left to right all the way round. {@code c}: wall, wall in the shade, roof, roof's edge in the moonlight, dark window, and the lit ones."""
    def __init__(s, h, seed, c, foot, high, wide, panes):
        s.h, s.r, s.c, s.foot, s.high, s.wide, s.panes = h, random.Random(seed), {k: hexa(v) for k, v in c.items()}, foot, high, wide, panes
        s.img = new(W, h); s.lit = [new(W, h), new(W, h)]; s.tops = []
    def px(s, x, y, c):
        if 0 <= y < s.h: s.img.putpixel((x % W, y), s.c[c] if isinstance(c, str) else c)
    def box(s, x0, y0, w, h, c):
        for j in range(max(0, y0), min(s.h, y0 + h)):
            for i in range(w): s.px(x0 + i, j, c)
    def chimney(s, x, y, h):
        s.box(x, y - h, 3, h + 2, 'shade'); s.box(x, y - h, 1, h + 2, 'wall'); s.box(x - 1, y - h - 1, 5, 1, 'edge')
        s.px(x + 1, y - h - 2, 'shade')
    def window(s, x, y, kind):
        """Two by three, or a dormer's two by two."""
        h = 2 if kind == 'dormer' else 3
        r = s.r.random(); warm = (hexa('ffd890'), hexa('f0a850'), hexa('c87838')) if r < 0.75 else (hexa('ffb0a0'), hexa('d86858'), hexa('98404c')) if r < 0.88 else (hexa('d8e8c0'), hexa('90b890'), hexa('587c70'))
        which = s.r.random()
        for j in range(h):
            for i in range(2):
                s.px(x + i, y + j, 'pane')
                if which < 0.17: s.px(x + i, y + j, warm[0 if j == 0 else 1] if i == 0 else warm[1 if j == 0 else 2])      # somebody is always up
                elif which < 0.34 and 0 <= y + j < s.h: s.lit[int(which * 100) % 2].putpixel(((x + i) % W, y + j), warm[0 if j == 0 else 1] if i == 0 else warm[1 if j == 0 else 2])
    def house(s, x, w, top, last):
        kind = s.r.choice(('flat', 'gable', 'mansard', 'mansard', 'flat', 'gable', 'tower') if w < 22 else ('flat', 'mansard', 'mansard', 'gable'))
        eaves = top
        if kind == 'flat':
            s.box(x, top, w, s.h - top, 'wall'); s.box(x, top, w, 1, 'edge'); s.box(x, top + 1, w, 1, 'shade')
            if w > 12 and s.r.random() < 0.6: s.chimney(x + s.r.randrange(3, w - 5), top, s.r.randrange(3, 6))
            if s.r.random() < 0.45:
                a = x + s.r.randrange(2, w - 2); n = s.r.randrange(5, 9); s.box(a, top - n, 1, n, 'shade'); s.box(a - 1, top - n + 1, 3, 1, 'shade'); s.box(a - 2, top - n + 3, 5, 1, 'shade')
        elif kind == 'gable':
            n = min(w // 2, 9 if s.panes else 6); step = w / 2.0 / n; eaves = top + n
            for j in range(n):
                a = int(round(w / 2.0 - (j + 1) * step)); b = w - a
                for i in range(a, b): s.px(x + i, top + j, 'roof' if (j + (i // 3)) % 3 else 'tile')
                s.px(x + a, top + j, 'edge')
                if step > 1: s.px(x + a + 1, top + j, 'edge')
            s.box(x, eaves, w, s.h - eaves, 'wall'); s.box(x - 1, eaves, w + 2, 1, 'shade')
            if s.panes and w > 13: s.window(x + w // 2 - 1, top + n - 4, 'dormer')
            if s.r.random() < 0.7: s.chimney(x + (w * 3) // 4 - 1, top + n // 2 + 1, n // 2 + 2)
        elif kind == 'mansard':
            n = 7 if s.panes else 5; eaves = top + n
            for j in range(n):
                a = (n - 1 - j) // 2
                for i in range(a, w - a): s.px(x + i, top + j, 'roof' if (j * 2 + i) % 5 else 'tile')
                s.px(x + a, top + j, 'edge')
            s.box(x + (n - 1) // 2, top, w - (n - 1) // 2 * 2, 1, 'edge')
            s.box(x, eaves, w, s.h - eaves, 'wall'); s.box(x, eaves, w, 1, 'edge')
            for a in range(4, w - 5, 6):
                if s.panes:
                    s.box(x + a - 1, top + 2, 4, 1, 'edge'); s.box(x + a - 1, top + 3, 4, 4, 'shade'); s.window(x + a, top + 4, 'dormer')
            if s.r.random() < 0.8: s.chimney(x + s.r.randrange(4, max(5, w - 6)), top, s.r.randrange(2, 5))
        else:
            n = 10 if s.panes else 7; m = w // 2; eaves = top + n
            for j in range(n):
                a = int((n - 1 - j) * (m - 1) / n + 0.5)
                for i in range(a, w - a): s.px(x + i, top + j, 'roof' if (j + i) % 4 else 'tile')
                s.px(x + a, top + j, 'edge')
            s.box(x + m, top - 4, 1, 4, 'edge'); s.box(x + m, top - 5, 1, 1, hexa('d8b060'))
            s.box(x, eaves, w, s.h - eaves, 'wall'); s.box(x - 1, eaves, w + 2, 1, 'edge')
        for j in range(eaves + 1, s.h): s.px(x + w - 1, j, 'shade'); s.px(x + w - 2, j, 'shade')                      # the side the moon does not see
        s.box(x, eaves + 1, 1, s.h - eaves - 1, 'edge')
        if s.panes:
            for y in range(eaves + 3, s.h - 3, 6):
                for a in range(3, w - 4, 5): s.window(x + a, y, 'pane')
        else:
            for y in range(eaves + 2, s.h - 1, 3):
                for a in range(2, w - 2, 3):
                    q = s.r.random()
                    if q < 0.10: s.px(x + a, y, hexa(s.r.choice(('e0a858', 'c88848', 'f0c880'))))
                    elif q < 0.15 and y < s.h: s.lit[int(q * 1000) % 2].putpixel(((x + a) % W, y), hexa('e0a858'))
        s.tops.append((x, w, top, kind))
    def build(s):
        x, level = 0, s.high * 0.5
        while x < W:
            w = s.r.randrange(*s.wide)
            if W - x - w < s.wide[0]: w = W - x
            level = max(0.0, min(s.high, level + s.r.uniform(-0.62, 0.62) * s.high))
            s.house(x, w, int(s.foot - level), False)
            x += w
        return s

FAR = {'wall': '15183a', 'shade': '101230', 'roof': '1a1c44', 'tile': '161838', 'edge': '2c3066', 'pane': '0e1028'}
NEAR = {'wall': '0d0e26', 'shade': '080918', 'roof': '12122e', 'tile': '0e0e26', 'edge': '262a58', 'pane': '05060f'}

def sign(row):
    """The bell of the house in tubes of light, on a frame on the roof of the widest of the flat ones."""
    x, w, top, _ = max((t for t in row.tops if t[3] == 'flat'), key=lambda t: t[1])
    x0, y0 = x + w // 2 - 6, top - 15
    for i in (1, 10):
        row.box(x0 + i, y0 + 9, 1, 6, 'edge')
    row.box(x0, y0 + 11, 12, 1, 'edge')
    glow = {'a': hexa('ffe6a8'), 'b': hexa('f0b050'), 'c': hexa('a86030')}
    for j, line in enumerate('''
.....ab.....
....abbc....
...ab..bc...
..ab....bc..
..ab....bc..
..ab....bc..
.ab......bc.
.abbbbbbbbc.
............
.....bc.....
'''.strip('\n').split('\n')):
        for i, ch in enumerate(line):
            if ch != '.': row.px(x0 + i, y0 + j, glow[ch])

if __name__ == '__main__':
    far = Row(40, 1313, FAR, 24, 13, (9, 24), False).build()
    near = Row(72, 417, NEAR, 34, 15, (15, 44), True).build(); sign(near)
    for name, row in (('far', far), ('near', near)):
        both = new(W, row.h * 3); both.paste(row.img, (0, 0)); both.paste(row.lit[0], (0, row.h)); both.paste(row.lit[1], (0, row.h * 2))
        save(both, f'environment/own_roofs_{name}.png')
    print('the roofs outside of a number')
