"""What is seen out of the windows of the hotel: the house opposite, which is the same hotel, its windows, and the people in them.
    python3 tools/hotel_sky.py"""
import math, os, sys
from PIL import Image
from hotel_kit import *
from hotel_kit import _hash
from px import save

STONE = tones('070810', '0c0e1a', '131627', '1b2036', '262c46', '343c58', '46506e', n=11)
GLASS = tones('030409', '070a14', '0d1322', '162036', '223250', n=9)
LAMP = tones('5a2408', '92470e', 'c87a1e', 'ecae48', 'fcd684', 'fff0bc', n=9)
SHADE = (22, 10, 14, 255)

def facade():
    """Two windows by two, each in a cell of 32: a front that goes on without end in every direction."""
    img = new(64, 64)
    for y in range(64):
        for x in range(64):
            cx, cy = x % 32, y % 32
            t = 5.0 + (nz(x, y, 3, 9, 7, 64, 64) - 0.5) * 1.6
            if cy % 8 == 7 or (cx + (4 if (cy // 8) % 2 else 0)) % 16 == 15:        # courses of stone
                t -= 1.0
            if cx < 3 or cx > 28:                                                # a flat pillar between the windows
                t += 1.4 - (0.9 if cx in (2, 29) else 0.0)
            c = tone(STONE, t)
            if cy >= 28:                                                         # the ledge under every floor
                c = tone(STONE, {28: 9.0, 29: 7.0, 30: 5.0, 31: 1.5}[cy])
            if 8 <= cx <= 23 and 4 <= cy <= 26:                                   # the frame of the window
                c = tone(STONE, 8.5 if cx == 8 or cy == 4 else 3.0 if cx == 23 else 7.5 if cy == 26 else 6.5)
                if 10 <= cx <= 21 and 6 <= cy <= 24:
                    c = tone(GLASS, 5.5 - (cx + cy) * 0.12 + (1.4 if (cx + cy) in (20, 21) else 0.0))
                    if cx in (15, 16) or cy == 12:
                        c = tone(STONE, 5.0 if cx == 15 or cy == 12 else 3.0)
            if cy in (2, 3) and 7 <= cx <= 24:                                    # a gable over it
                c = tone(STONE, 9.0 if cy == 2 else 6.0)
            put(img, x, y, c)
    return img

def windows():
    """Lit panes that are laid over the dark ones, in cells of 32: 0 a lamp somewhere inside, 1 curtains half drawn, 2 a lamp with a shade, 3 a palm, 4 somebody, 5 the same with an arm raised,
    6 a cat on the sill, 7 a candle."""
    img = new(128, 64)
    for k in range(8):
        x0, y0 = k % 4 * 32, k // 4 * 32
        def p(x, y, c):
            if 10 <= x <= 21 and 6 <= y <= 24 and x not in (15, 16) and y != 12:
                put(img, x0 + x, y0 + y, c)
        for y in range(6, 25):
            for x in range(10, 22):
                d = math.hypot((x - 15.5) / 9.0, (y - (14 if k != 7 else 22)) / 12.0)
                t = 8.0 - d * 3.4 if k != 7 else 5.5 - d * 5.0
                p(x, y, tone(LAMP, round(max(0.0, t) * 2) / 2))
        s = SHADE
        if k in (1, 4, 5):                                                       # curtains
            for y in range(6, 25):
                w = 3 if k == 1 else 2
                for x in list(range(10, 10 + w)) + list(range(22 - w, 22)):
                    p(x, y, tone(DYE['red'], 5.5 - (x % 2) * 1.5 - y * 0.05))
        if k == 2:
            for x, y, w in ((17, 16, 5), (17, 17, 5), (18, 15, 3), (19, 18, 1), (19, 19, 1), (19, 20, 1), (18, 21, 3), (17, 22, 5), (17, 23, 5), (17, 24, 5)):
                for i in range(w):
                    p(x + i, y, tone(LAMP, 8.5) if y in (16, 17, 15) else s)
        if k == 3:
            for x, y in ((12, 24), (13, 24), (14, 24), (12, 23), (13, 23), (14, 23), (13, 22), (13, 21), (13, 20), (12, 19), (11, 18), (10, 18), (14, 19), (14, 18), (17, 17) if False else (14, 17), (12, 17), (11, 16), (13, 16), (13, 15), (10, 20), (11, 20), (12, 21), (14, 20)):
                p(x, y, s)
        if k in (4, 5):
            for y in range(13, 25):
                half = 1.6 if y < 16 else 2.6 if y < 18 else 3.2 if y < 22 else 2.8
                for x in range(10, 22):
                    if abs(x - 15.6) <= half:
                        p(x, y, s)
            for x, y in ((14, 11), (17, 11), (14, 10), (17, 10), (14, 13), (17, 13)):
                p(x, y, s)
            if k == 5:
                for x, y in ((19, 17), (19, 16), (20, 15), (20, 14), (20, 13), (20, 11), (20, 10), (21, 9), (20, 9), (21, 10)):
                    p(x, y, s)
        if k == 6:
            for x, y in ((12, 24), (13, 24), (14, 24), (12, 23), (13, 23), (14, 23), (12, 22), (13, 22), (14, 22), (12, 21), (13, 21), (12, 20), (13, 20), (14, 20), (11, 20), (11, 19), (12, 19), (13, 19), (14, 19), (11, 18), (14, 18), (17, 24), (18, 23), (18, 22), (17, 24)):
                p(x, y, s)
        if k == 7:
            p(17, 24, (240, 230, 210, 255)); p(17, 23, (240, 230, 210, 255)); p(17, 22, (240, 230, 210, 255)); p(17, 21, tone(LAMP, 8)); p(17, 20, tone(LAMP, 8))
    return img

def far_door():
    """A door among the stars, ajar, the light of a room behind it: 16 by 24."""
    img = new(16, 24)
    for y in range(1, 23):
        for x in range(3, 13):
            edge = x in (3, 12) or y == 1
            put(img, x, y, tone(WOOD['mahogany'], 6) if edge else tone(LAMP, 7.5 - abs(x - 8) * 0.4 - (22 - y) * 0.10) if x > 7 else tone(WOOD['mahogany'], 4.5 if (x + y) % 5 else 3.5))
    put(img, 6, 12, tone(BRASS, 9))
    for x in range(4, 15):
        put(img, x, 23, (*tone(LAMP, 6)[:3], 150 - abs(x - 9) * 18))
    return img

def drops():
    """One drop hanging in the air, for the rain that has thought better of it: 8 by 8."""
    img = new(8, 8)
    for x, y, a in ((3, 1, 110), (3, 2, 170), (3, 3, 220), (4, 3, 190), (2, 4, 200), (3, 4, 255), (4, 4, 230), (2, 5, 190), (3, 5, 230), (4, 5, 200), (3, 6, 130)):
        put(img, x, y, (206, 224, 248, a))
    return img

MADE = {'hotel_facade': facade, 'hotel_windows': windows, 'hotel_far_door': far_door}
if __name__ == '__main__':
    for n, f in MADE.items():
        save(f(), f'environment/{n}.png')
