"""The guards of a stranger kind: the door to nowhere, the hungry rug, the scarecrow. Skins are painted on the models themselves (form.py reads them out of guard/strange/client), so that grain, weave and light
run on from one box into the next.
    python3 tools/guard_strange_tex.py [name ...]"""
import math, sys
from PIL import Image
from form import Form, Stuff, noise3
from px import save, rgb
from tone import tones, blend

J = 'guard/strange/client/'
MADE = {}
def made(f):
    MADE[f.__name__] = f
    return f
CLEAR = (0, 0, 0, 0)

# ------------------------------------------------------------------------------------------------ the door
LACQUER = ('120b22', '20163a', '322554', '473672', '604c92', '7f69b2', 'a18cce', 'c9b9e6')
WALNUT = ('100a12', '1d131d', '2e1f2b', '43303c', '5a434b', '765c5f', '97807c', 'bda79c')
BRASS = ('3a2310', '69431a', '9a6826', 'c7923a', 'e8bf66', 'fbe5a2', 'fffbe2')
LEAF = Stuff(LACQUER, n=24, round=0.10, contrast=0.9, grain=(3.0, 0.03), rise=0.10, shade=0.30, lift=-0.04, rim=0.05)
FRAME = Stuff(WALNUT, n=24, round=0.25, contrast=1.0, grain=(3.0, 0.03), rise=0.12, shade=0.30, lift=-0.05, rim=0.07)
METAL = Stuff(BRASS, n=18, round=0.9, contrast=1.5, grain=(2.0, 0.02), rise=0.0, shade=0.15, lift=0.02, rim=0.0)

def streaks(across, along, seed, by):
    """The grain of wood: long streaks, each a little lighter or darker than its neighbour, that break off and begin again."""
    k = int(math.floor(across)); h = (k * 7349 + seed * 911) & 1023; y = along + (h % 17)
    a = ((k * 31 + int(y // 9) * 57 + seed) * 1103515245 >> 8) & 255
    return (a / 255.0 - 0.5) * by

@made
def nowhere_door():
    f = Form.read(J + 'NowhereDoorModel.java')
    f.lay('frame.*', FRAME)
    f.lay(['frame.4'], METAL.but(round=0.2, contrast=1.0, lift=-0.10))
    f.lay('leaf.*', LEAF)
    f.lay(['leaf.1', 'leaf.2'], LEAF.but(lift=0.02))
    f.lay(['leaf.3'], METAL)
    f.paint()

    def finish(t):
        side = t.face in ('front', 'back')
        if t.part == 'leaf' and side:
            e = min(t.fx, t.fw - 1 - t.fx, t.fy, t.fh - 1 - t.fy)
            edge = 0.10 if t.fy == 0 or t.fx == 0 else -0.10 if t.fy == t.fh - 1 or t.fx == t.fw - 1 else 0.0
            return edge + streaks(t.fx, t.fy, 3, 0.10)
        if t.part in ('leaf.1', 'leaf.2') and side:
            x, y, w, h = t.fx, t.fy, t.fw, t.fh
            if x == 0 or y == 0:                                                      # the moulding: light on its upper and left edge, and in the dark on the others
                return 0.16 if (x, y) != (0, 0) else 0.22
            if x == w - 1 or y == h - 1:
                return -0.16
            if x == 1 or y == 1:
                return -0.13
            if x == w - 2 or y == h - 2:
                return 0.09
            v = streaks(x, y, 11 if t.part == 'leaf.1' else 23, 0.09) - 0.02
            if t.part == 'leaf.1':
                # where a number has been: the lacquer under it has not faded, and the four small nails have left their holes
                dx, dy = x - (w - 1) / 2.0, y - 4.0
                d = (dx / 2.9) ** 2 + (dy / 1.75) ** 2
                if abs(dy) < 0.1 and abs(abs(dx) - 2.0) < 0.1:
                    return -0.34
                if d < 1.0:
                    return 0.17 + v * 0.3
            return v
        if t.part == 'leaf.3':
            return None
        if t.part in ('frame', 'frame.1'):
            if t.face in ('front', 'back'):
                return streaks(t.fx, t.fy, 5, 0.10) + (0.07 if t.fx == 0 else 0.0)
            return streaks(t.fx, t.fy, 9, 0.08)
        if t.part in ('frame.2', 'frame.3') and side:
            return streaks(t.fy, t.fx, 7, 0.10) + (0.08 if t.fy == 0 else 0.0)
        return None
    f.over(finish)
    # (a corner of plain white: what is behind the door is drawn with it, in colours of its own)
    for x in range(124, 128):
        for y in range(60, 64):
            f.img.putpixel((x, y), (255, 255, 255, 255))
    f.save('entity/nowhere_door.png')
    return None

@made
def nowhere_door_item():
    """The same door as small as it goes: the pale spot where its number was, and light under it."""
    W, L, B = tones(*WALNUT, n=8), tones(*LACQUER, n=8), tones(*BRASS, n=7)
    img = Image.new('RGBA', (16, 16), CLEAR)
    def box(x0, y0, x1, y1, c):
        for x in range(x0, x1 + 1):
            for y in range(y0, y1 + 1):
                img.putpixel((x, y), c)
    box(3, 0, 12, 0, W[6]); box(3, 1, 12, 1, W[2])
    box(3, 1, 3, 14, W[4]); box(12, 1, 12, 14, W[3]); img.putpixel((3, 14), W[2]); img.putpixel((12, 14), W[1])
    box(4, 1, 11, 13, L[3]); box(4, 1, 11, 1, L[1]); box(4, 2, 4, 13, L[4]); box(11, 2, 11, 13, L[2])
    for x0, y0, x1, y1 in ((5, 2, 10, 7), (5, 9, 9, 12)):
        box(x0, y0, x1, y1, L[2]); box(x0, y0, x1, y0, L[5]); box(x0, y0, x0, y1, L[5]); box(x0 + 1, y1, x1, y1, L[1]); box(x1, y0 + 1, x1, y1, L[1])
    box(6, 4, 9, 4, L[6]); img.putpixel((6, 4), L[0]); img.putpixel((9, 4), L[0]); box(6, 5, 9, 5, L[4])
    box(10, 9, 10, 10, B[4]); img.putpixel((10, 9), B[6]); img.putpixel((10, 11), B[1])
    box(4, 14, 11, 14, rgb('ffe9a8') + (255,) if len(rgb('ffe9a8')) == 3 else rgb('ffe9a8')); box(6, 14, 9, 14, rgb('fffbe2') + (255,) if len(rgb('fffbe2')) == 3 else rgb('fffbe2'))
    for x, a in zip(range(2, 14), (60, 110, 170, 210, 230, 240, 240, 230, 210, 170, 110, 60)):
        img.putpixel((x, 15), rgb('f0b45a')[:3] + (a,))
    save(img, 'item/nowhere_door.png')

if __name__ == '__main__':
    for n in sys.argv[1:] or list(MADE):
        img = MADE[n]()
        if img:
            save(img, 'item/%s.png' % n)
