"""Pictures of a number of one's own: the window, the plaster behind the wallpaper, the key and its likeness, the plate and its digits, the sheet on the desk.
    python3 tools/own_tex.py"""
import math, os, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from hotel_kit import *
from hotel_kit import _hash
from px import save

MADE = {}
def pic(path):
    def f(make):
        MADE[path] = make
        return make
    return f

# ------------------------------------------------------------------------------------------------ blocks
@pic('block/own_window.png')
def window():
    """Clear glass in thin brass: one bar to a block, above and to the left, so that a wall of it is a net of single lines; and a breath of light aslant."""
    img = new()
    for j in range(16):
        for i in range(16):
            k = (i + j) % 32
            put(img, i, j, (222, 232, 250, 26 if k in (9, 10, 11, 14) else 9))
    for i in range(16):
        put(img, i, 0, tone(BRASS, 7.5 if 2 < i < 9 else 6.5)); put(img, 0, i, tone(BRASS, 7 if i < 8 else 6))
        if i:
            put(img, i, 1, (40, 22, 10, 70)); put(img, 1, i, (40, 22, 10, 70))
    for x, y, t in ((0, 0, 9), (1, 0, 8), (0, 1, 8)):
        put(img, x, y, tone(BRASS, t))
    return img

@pic('block/own_window_top.png')
def window_top():
    img = new()
    for j in range(16):
        for i in range(16):
            put(img, i, j, tone(BRASS, {7: 7, 8: 4.5}.get(i, 5.5) - (1 if j % 8 == 7 else 0)))
    return img

@pic('block/own_shell.png')
def shell():
    """Rough plaster with the laths showing through where it is thin: what is behind any wallpaper in the house."""
    img = new()
    R_ = tones('6e6252', '86796a', '9c8f7e', 'b0a390', 'c1b5a1', 'd0c5b2', 'ddd4c3', n=11)
    for j in range(16):
        for i in range(16):
            n = nz(i, j, 5, 4, 4, 16, 16) + 0.5 * nz(i, j, 9, 2, 2, 16, 16)
            t = 5.6 + (n - 0.75) * 2.2
            if j % 5 == 4:
                t -= 0.9 if _hash(i // 3, j, 3) > 0.25 else 0.0              # a lath's edge
            if j % 5 == 0 and _hash(i // 4, j, 8) > 0.5:
                t += 0.5
            put(img, i, j, tone(R_, round(t * 2) / 2))
    for pts in (((3, 2), (4, 3), (4, 4), (5, 5)), ((11, 9), (12, 10), (12, 11), (13, 12), (13, 13))):   # cracks
        for x, y in pts:
            put(img, x, y, tone(R_, 2.5)); put(img, x + 1, y, tone(R_, 7.5))
    return img

if __name__ == '__main__':
    for path, make in MADE.items():
        save(make(), path)
    print(len(MADE), 'pictures of a number of one\'s own')
