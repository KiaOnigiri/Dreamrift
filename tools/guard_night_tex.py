"""The pictures of the two that stand guard by night: the moonflower and the sentinel spindle, and what belongs to them. Run from paint.py, or by itself: python3 tools/guard_night_tex.py [name ...]"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, save, sprite, PAL
from skin import _hash
from tone import tones, step, at, blend, M as MADE

CLEAR = (0, 0, 0, 0)
# what the flower is made of
PETAL = tones('3f4f92', '6076b8', '8ea6da', 'bccff0', 'dfeafb', 'f5faff', 'ffffff', n=9)
INNER = tones('5a5ab0', '8a86d4', 'b4b4ec', 'd6dcfa', 'edf4ff', 'fbfeff', 'ffffff', n=9)
SEPAL = tones('1c2440', '2e3a5e', '46587e', '64809a', '8aa8b4', 'b4ccd0', n=8)
GREEN = tones('0c2430', '153c42', '21584f', '33755f', '50946f', '7cb58a', 'b0d8ae', n=9)
HEART = tones('b98a3e', 'dcb45a', 'f3d98a', 'fdf2c0', 'fffbe6', n=7)


def _blade(img, u, v, w, l, ramp, foot, waist, tip, lo, hi, vein, seed, edge=0.22):
    """A petal, its tip up: how wide it is of all its width at the foot, where it is widest, at the tip; how light at the foot and at the tip."""
    for y in range(l):
        s = 1.0 - (y + 0.5) / l                                                        # 0 at the foot, 1 at the tip
        k = foot + (1 - foot) * math.sin(min(1.0, s / waist) * math.pi / 2) if s < waist else tip + (1 - tip) * math.cos((s - waist) / (1 - waist) * math.pi / 2) ** 0.85
        half = max(0.5, w / 2.0 * k)
        for x in range(w):
            d = abs(x + 0.5 - w / 2.0)
            if d > half + 0.05:
                continue
            t = lo + (hi - lo) * s ** 0.75
            t -= vein * (1.0 if d < 0.6 else 0.0) * max(0.0, 1 - s * 1.5)              # a vein that runs out half way
            t -= edge * (1.0 if d > half - 0.8 and w > 3 else 0.0) * (1.15 - 0.9 * s)     # its rim is a shade bluer, so that one petal stands off from the next
            t += (_hash(x // 2 + u, y // 2 + v, seed) - 0.5) * 0.05
            img.putpixel((u + x, v + y), step(ramp, t))


def _moon(img, u, v, phase):
    """The heart of it: a small moon, as full as the one in the sky is tonight."""
    lit = (1.0, 0.55, 0.0, -0.6, -1.0, -0.6, 0.0, 0.55)[phase]
    for y in range(8):
        for x in range(8):
            a, b = (x - 3.5) / 3.9, (y - 3.5) / 3.9
            r = math.hypot(a, b)
            if r > 1.04:
                continue
            edge = math.sqrt(max(0.0, 1 - b * b))
            # where the light ends: a line that bows with the round of it
            side = a if phase < 4 else -a
            on = side > -edge * lit if phase else True
            if phase == 4:
                on = False
            t = 0.95 - 0.35 * r + (_hash(x, y, 5) - 0.5) * 0.10
            c = step(HEART, t) if on else step(PETAL, 0.10 + 0.12 * (1 - r) + (0.18 if r > 0.86 else 0.0))
            if on and (x, y) in ((2, 3), (5, 2), (4, 5), (3, 5)):
                c = step(HEART, t - 0.30)
            img.putpixel((u + x, v + y), c)


def flower_head():
    img = Image.new('RGBA', (64, 64), CLEAR)
    _blade(img, 0, 0, 4, 7, SEPAL, 0.7, 0.35, 0.2, 0.15, 0.85, 0.10, 3)
    _blade(img, 8, 0, 5, 10, PETAL, 0.55, 0.50, 0.15, 0.16, 0.95, 0.16, 5)
    _blade(img, 24, 0, 5, 9, PETAL, 0.55, 0.52, 0.15, 0.30, 1.04, 0.16, 7)
    _blade(img, 40, 0, 4, 6, INNER, 0.6, 0.55, 0.25, 0.35, 1.04, 0.10, 9)
    # the cup it sits in: sides and top
    for y in range(8):
        for x in range(12):
            img.putpixel((x, 14 + y), step(GREEN, 0.62 - 0.09 * y - 0.10 * abs((x % 3) - 1) + (_hash(x, y, 2) - 0.5) * 0.12))
    # what the moon in the middle rests on
    for y in range(8):
        for x in range(20):
            img.putpixel((12 + x, 18 + y), step(HEART, 0.55 - 0.05 * y + (0.10 if x % 2 else 0.0)))
    # the bent stalk
    for y in range(10):
        for x in range(8):
            img.putpixel((x, 20 + y), step(GREEN, 0.44 + 0.10 * (x % 2) + 0.05 * (y % 3 == 0) + (_hash(x // 2, y // 2, 8) - 0.5) * 0.14))
    # a thread with a grain of light at its end
    for y in range(5):
        img.putpixel((56, 14 + y), step(HEART, (1.0, 0.8, 0.45, 0.35, 0.3)[y]))
    for p in range(8):
        _moon(img, p * 8, 32, p)
    save(img, 'entity/guard/moonflower.png')
    return img


ALL = {'flower_head': flower_head}
if __name__ == '__main__':
    for n in sys.argv[1:] or ALL:
        ALL[n]()
        print('painted', n)
