"""The pictures of the two stranger guards: the pin that keeps a shadow where it is, and the teller of tales. Run from paint.py, or by itself: python3 tools/guard_strange_tex.py [name ...]"""
import math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from px import rgb, save
from skin import _hash
from tone import step, M as MADE
from guard_night_tex import art, CLEAR

INK = {'B': '0b0816', 'C': '1a1330', 'v': 'c9b2ff', 'V': '6d4fc0', 'W': '3b2a78', 'K': '100c20', 'k': '4a3690', 'L': '1c1536', 's': 'e2e6f0', 'g': '8f96ab', 'G': '565c74'}


def shadow_pin():
    """A long pin with a black head, and through it a scrap of somebody's shadow."""
    img = art("""
................
...........CCC..
..........CWVvC.
..........CBWVC.
..........CBBWC.
..........sCCC..
.........sG.....
........sG......
.......sG.......
..kk..sGk..k....
.kKKkkgKKkkKk...
.kKLKgGKKKKKLk..
..kKgKKLKKKKk...
.kKgKLKKKkKKKk..
..kkkKKkkkkkk...
.....kk.........
""", INK)
    save(img, 'item/shadow_pin.png')
    # and as it sticks in the floor: a needle, a collar, a head
    e = Image.new('RGBA', (16, 16), CLEAR)
    for x in range(4):
        for y in range(10):
            e.putpixel((x, y), step(MADE['steel'], (0.86, 0.62, 0.42, 0.70)[x] - 0.03 * y + 0.05 * (_hash(x, y, 3) - 0.5)))
    for x in range(12):
        for y in range(6):
            t = (0.10, 0.18, 0.12, 0.06)[x // 3] + 0.05 * (_hash(x, y, 7) - 0.5) + (0.10 if y == 3 else 0.0)
            e.putpixel((4 + x, y), step(MADE['night'], t))
    for x, y in ((7, 1), (8, 0), (7, 3), (10, 4)):
        e.putpixel((x, y), rgb('b79cf5' if (x, y) in ((7, 1), (7, 3)) else '6d4fc0'))
    for x in range(8):
        for y in range(3):
            e.putpixel((4 + x, 6 + y), step(MADE['brass'], 0.45 + 0.25 * (y == 2) - 0.12 * (x % 4 == 3)))
    save(e, 'entity/guard/shadow_pin.png')
    return img


ALL = {'shadow_pin': shadow_pin}
if __name__ == '__main__':
    for n in sys.argv[1:] or ALL:
        ALL[n]()
        print('painted', n)
