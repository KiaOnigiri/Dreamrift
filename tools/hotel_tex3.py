"""Pictures of the floors above the sixtieth number that are not pieces of furniture: leather and its lining, the marble of the ballroom, the dial in its floor. Read by hotel_tex.py
at its end, in its names."""
from hotel_pieces import DYES, HIDE, STRAP, SEAM, BALL, NIGHT, hide_at

def leather(c, seed):
    """One hide of a large suitcase. Three of each take turns, so that a wall of it does not repeat; here and there a crease runs out, or a label has been and gone."""
    r = HIDE[c]
    img = new()
    for y in range(16):
        for x in range(16):
            put(img, x, y, tone(r, hide_at(x, y, seed)))
    if seed == 1:                                                                  # a scuff: a lighter stroke with a dark lip
        for k in range(6):
            put(img, 4 + k, 10 - k // 2, tone(r, 7.0 - k * 0.2)); put(img, 4 + k, 11 - k // 2, tone(r, 3.4))
    if seed == 2:                                                                  # a crease
        for k in range(9):
            x, y = 3 + k, 4 + int(round(math.sin(k * 0.7) * 0.8 + k * 0.35))
            put(img, x, y, tone(r, 3.2)); put(img, x, y + 1, tone(r, 6.6))
    return img

LINING = tones('4a2440', '743c58', '9e5c70', 'c4868a', 'deb0a6', 'f0d4c4', 'fcf0e4', n=11)
def lining():
    """Quilted satin, the colour of the inside of a shell: lozenges of eight, a button of brass where their seams cross."""
    img = new()
    for y in range(16):
        for x in range(16):
            u, v = (x + y) % 8, (x - y) % 8
            a, b = min(u, 8 - u) / 4.0, min(v, 8 - v) / 4.0
            lift = min(a, b)
            t = 4.6 + lift * 2.4 + (0.9 if (u < 4) and (v < 4) and lift > 0.3 else -0.5 if u > 4 and v > 4 else 0.0)
            if u == 0 or v == 0:
                t = 3.4
            put(img, x, y, tone(LINING, round(t * 2) / 2))
    for x, y in ((0, 0), (8, 0), (0, 8), (8, 8), (4, 4), (12, 4), (4, 12), (12, 12)):
        put(img, x, y, tone(BRASS, 8.0)); put(img, (x + 1) % 16, (y + 1) % 16, tone(LINING, 2.4))
    return img

def marble(r, vein, seed, base=7.0, edge=1.0):
    """A slab of polished stone: clouds in it, one vein with its branches, the light lying along its upper and left edge."""
    img = new()
    for y in range(16):
        for x in range(16):
            cloud = nz(x, y, 701 + seed, 7, 7)
            t = base + (cloud - 0.5) * 2.2 + (nz(x, y, 707 + seed, 3, 3) - 0.5) * 0.8
            put(img, x, y, tone(r, max(0.0, min(10.0, round(t * 2) / 2))))
    # the vein walks from one side to the other, turning a little; a thinner one leaves it on the way
    def walk(x, y, a, n, w, s):
        for k in range(n):
            q = int(round(x)), int(round(y))
            if 0 <= q[0] < 16 and 0 <= q[1] < 16:
                put(img, q[0], q[1], blend(img.getpixel(q), tone(vein[0], vein[1]), 0.72 if w > 0.8 else 0.5))
                if w > 0.8 and _hash(k, s, 713 + seed) > 0.45 and q[1] + 1 < 16:
                    c = img.getpixel((q[0], q[1] + 1)); put(img, q[0], q[1] + 1, blend(c, tone(vein[0], vein[1]), 0.4))
            a += (_hash(k, s, 719 + seed) - 0.5) * 0.9
            x += math.cos(a); y += math.sin(a)
            if w > 0.8 and k in (5, 11):
                walk(x, y, a + (0.9 if k == 5 else -0.8), 6 + k // 3, 0.5, s + k)
    st = ((0, 3.0 + seed * 2.6 % 9, 0.5), (0, 12.0 - seed, -0.5), (3 + seed * 3 % 9, 0, 1.2), (15, 2 + seed * 2, 2.6))[seed % 4]
    if seed % 4 != 3:                                                              # (one of the four is quiet)
        walk(st[0], st[1], st[2], 22, 1.0, 1)
    for i in range(16):                                                            # the joint
        for x, y, d in ((i, 0, 1.0), (0, i, 0.6), (i, 15, -1.2), (15, i, -1.0)):
            c = img.getpixel((x, y))
            put(img, x, y, blend(c, tone(r, 9.8 if d > 0 else max(0.0, base - 4.0)), min(0.7, abs(d) * 0.42) * edge))
    return img

def shaft():
    """The side of a column of the ballroom: flutes, round, light on its left; the stone keeps its clouds."""
    img = new()
    for x in range(16):
        d = (x + 0.5 - 8) / 8
        t = 8.0 - d * 2.0 - (abs(d) ** 3) * 2.4
        k = x % 4
        for y in range(16):
            put(img, x, y, tone(BALL, max(0.0, min(10.0, round((t + (-2.4 if k == 3 else 0.9 if k == 0 and x else 0.0) + (nz(x, y, 731, 6, 9) - 0.5) * 1.2) * 2) / 2))))
    return img

def shaft_end():
    img = new()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            t = 8.6 if d > 7 and (x == 0 or y == 0) else 5.0 if d > 7 else 6.6 if d > 6 else 7.8 + (0.5 if x + y < 14 else 0.0)
            put(img, x, y, tone(BALL, t) if d > 6 or math.hypot(x - 7.5, y - 7.5) > 4.6 else tone(BRASS, 7.0 - (x + y - 15) * 0.16 - (2.0 if math.hypot(x - 7.5, y - 7.5) > 3.8 else 0.0)))
    return img

# ---- the dial in the floor: thirteen divisions, by turns of walnut and of the violet wood of the house; the thirteenth is laid in brass
ROMAN = ('I', 'II', 'III', 'IV', 'V', 'VI', 'VII', 'VIII', 'IX', 'X', 'XI', 'XII', 'XIII')
_LETTER = {'I': ('#', '#', '#', '#', '#'), 'V': ('#.#', '#.#', '#.#', '#.#', '.#.'), 'X': ('#.#', '#.#', '.#.', '#.#', '#.#')}
GLOW = tones('7a4a10', 'a86c1c', 'd09a34', 'f0c45c', 'fce69a', 'fff8d4', 'fffff4', n=11)
def hour(kind, lit, numeral=None):
    """A square of the dial. A star of eight points let into the wood; lit, its lines shine from within. numeral: a round of light wood with the hour on it in the middle."""
    img = new()
    wood_ = {'a': WOOD['walnut'], 'b': tones('0e0a1e', '1c1434', '2e2250', '443470', '604c90', '846eb0', 'b0a0d2', n=11), 'c': WOOD['mahogany']}[kind]
    line = GLOW if lit else BRASS
    dull = 0.0 if lit else -1.4
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            ax, ay = abs(dx), abs(dy)
            hi, lo = max(ax, ay), min(ax, ay)
            quarter = (dx > 0) != (dy > 0)
            t = 4.2 + dull + grain_at(x, y, 741, 'x' if quarter else 'y', 4, 0.6)
            r = wood_
            if hi > 7:                                                            # its rim is a thread of brass, shared with the next
                r, t = line, (6.6 if x == 0 or y == 0 else 5.0) if lit else (4.6 if x == 0 or y == 0 else 2.6)
            elif lo * 2.4 + hi < 7.2:                                             # the long points
                up = (dx * dy > 0) == (ax > ay)
                r, t = (WOOD['cream'] if kind != 'c' else BRASS), (7.0 if up else 5.0) + dull * 1.2
                if abs(lo * 2.4 + hi - 6.8) < 0.7:
                    r, t = line, 8.0 if lit else 4.0
            elif abs(ax - ay) * 1.6 + hi < 6.4:                                   # the short ones
                up = (dx * dy > 0) == (ax > ay)
                t = (6.4 if up else 5.2) + dull
            put(img, x, y, tone(r, max(0.0, min(10.0, round(t * 2) / 2))))
    if numeral:
        for y in range(16):
            for x in range(16):
                d = math.hypot(x - 7.5, y - 7.5)
                if d < 6.9:
                    put(img, x, y, tone(line, (8.0 if x + y < 15 else 5.4) if lit else (5.0 if x + y < 15 else 3.0)) if d > 5.9 else tone(WOOD['cream'] if kind != 'c' else WARM, (8.0 if lit else 5.0) - (x + y - 15) * 0.06))
        letters = ROMAN[numeral - 1]
        w = sum(len(_LETTER[c][0]) for c in letters) + len(letters) - 1
        x0 = 8 - (w + 1) // 2
        for c in letters:
            for j, row in enumerate(_LETTER[c]):
                for i, ch in enumerate(row):
                    if ch == '#':
                        put(img, x0 + i, 5 + j, tone(DYE['red'] if numeral == 13 else IRON, 5.0 if numeral == 13 else 1.5))
            x0 += len(_LETTER[c][0]) + 1
    return img

def quilted(r, seed):
    """Cloth sewn down over wadding in lozenges, eight pixels to one: each is a small cushion with the light on its upper left, and where the seams cross there is a covered button."""
    img = new()
    for y in range(16):
        for x in range(16):
            u, v = (x + y) % 8, (x - y) % 8
            puff = math.sin(math.pi * u / 8) * math.sin(math.pi * v / 8)
            down, right = ((u - 4) - (v - 4)) / 2, ((u - 4) + (v - 4)) / 2
            t = 4.2 + puff * 1.9 - down * 0.42 - right * 0.2
            if u == 0 and v == 0:
                t = 7.0
            elif u == 0 or v == 0:
                t = 2.2 if (x + (0 if u == 0 else 1)) % 2 else 3.2                 # the seam, stitch by stitch
            elif (x - 1) % 8 == (y - 1) % 8 == 0:
                t -= 1.2                                                           # what the button throws its shade on
            t += (_hash(x, y, seed + 31) - 0.5) * 0.5
            put(img, x, y, tone(r, max(0.0, min(10.0, round(t * 2) / 2))))
    return img

def brass_side():
    """Brass, turned and polished: the light runs down it in two lines, and what is round it lies in it as a dim band."""
    img = new()
    for y in range(16):
        for x in range(16):
            u = (x + 0.5) / 16
            t = 5.6 + 2.6 * math.exp(-((u - 0.3) / 0.13) ** 2) + 1.1 * math.exp(-((u - 0.74) / 0.07) ** 2) - 1.5 * math.exp(-((u - 0.54) / 0.1) ** 2) - max(0.0, u - 0.84) * 9.0 - max(0.0, 0.08 - u) * 10.0
            t += (nz(x, y, 751, 2, 9) - 0.5) * 0.9 + (0.35 if y % 8 == 0 else -0.35 if y % 8 == 7 else 0.0)
            put(img, x, y, tone(BRASS, max(0.0, min(10.0, round(t * 2) / 2))))
    return img

def brass_end():
    """The end of it: turned in rings about the middle, a glint across them."""
    img = new()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            a, d = math.atan2(dy, dx), max(abs(dx), abs(dy)) * 0.5 + math.hypot(dx, dy) * 0.5
            t = 5.8 + 1.9 * math.cos(2 * (a + 2.36)) * min(1.0, d / 3) + (0.35 if int(d) % 2 else -0.35) + (1.2 if x == 0 or y == 0 else -1.6 if x == 15 or y == 15 else 0.0)
            put(img, x, y, tone(BRASS, max(0.0, min(10.0, round(t * 2) / 2))))
    return img

def late():
    for n, c in enumerate(DYES):
        block(quilted(DYE[c], n), f'quilted_{c}')
    block(brass_side(), 'brass'); block(brass_end(), 'brass_end')
    for c in HIDE:
        for n, k in enumerate('abc'):
            block(leather(c, n), f'leather_{c}_{k}')
    block(lining(), 'lining')
    for n, k in enumerate('abcd'):
        block(marble(BALL, (tones('5a4a78', '8070a0', 'a898c0', 'cabcd8', n=11), 5.0), n), f'marble_{k}'); block(marble(NIGHT, (BRASS, 5.0), n + 4, 4.2, 0.8), f'marble_dark_{k}')
    block(shaft(), 'marble_column'); block(shaft_end(), 'marble_column_end')
    for on_, label in ((True, 'lit'), (False, 'out')):
        for kind in 'abc':
            block(hour(kind, on_), f'hour_{kind}_{label}')
        for n in range(1, 14):
            block(hour('c' if n == 13 else 'ab'[n % 2], on_, n), f'hour_no_{n}_{label}')
PARTS['late'] = late
