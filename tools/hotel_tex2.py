"""Pictures of the floors above the twentieth number that are not pieces of furniture: the glass of the winter garden, gilded moulding, the painting one can walk into and what it is
like inside. Read by hotel_tex.py at its end, in its names."""

def garden_glass():
    """A pane of a roof: white iron round it, a bar across, and next to nothing between."""
    img = new()
    for y in range(16):
        for x in range(16):
            e = min(x, y, 15 - x, 15 - y)
            if e == 0:
                put(img, x, y, tone(MARBLE, 8.6 if x == 0 or y == 0 else 5.6))
            elif x in (7, 8) and False:
                put(img, x, y, tone(MARBLE, 7.0))
            elif e == 1 and (x in (1, 14) and y in (1, 14)):
                put(img, x, y, tone(MARBLE, 6.4))
            elif (x + y) in (9, 10) and 2 < x < 8 or (x + y) in (21, 22) and 9 < x < 13:
                put(img, x, y, (214, 232, 244, 255))
    return img

def gilt_side():
    """Gilded moulding, seen along: a bead, a hollow with leaves in it, a round."""
    img = new()
    for y in range(16):
        for x in range(16):
            t = (3.0, 6.5, 8.5, 6.0, 3.4, 4.4, 5.4, 6.2, 6.2, 5.0, 3.6, 6.4, 8.8, 9.4, 7.2, 3.2)[x]
            if 4 < x < 11:                                                 # the leaves, one over another
                u, v = x - 7.5, (y % 8) - 3.5
                d = abs(u) * 0.9 + abs(v + abs(u) * 0.8) * 0.8
                t = 8.4 - d * 1.5 if d < 2.8 else 3.2 - (0.6 if d < 3.6 else 0.0)
                if abs(u) < 0.6 and v < 2:
                    t -= 1.4
            put(img, x, y, tone(BRASS, max(0.0, min(10.0, round((t + (0.5 if _hash(x, y, 401) > 0.9 else 0.0)) * 2) / 2))))
    return img

def gilt_end():
    img = new()
    for y in range(16):
        for x in range(16):
            e = min(x, y, 15 - x, 15 - y)
            lit = 1.0 if min(x, y) == e and (x == e or y == e) and x + y < 15 else -0.8
            put(img, x, y, tone(BRASS, max(0.0, min(10.0, (4.0, 8.0, 6.0, 3.4, 5.4, 7.0, 6.2, 5.6)[e] + lit * 0.8))))
    return img

# ================================================================================================ the picture the corridor ends in
INDIGO = tones('0c0a26', '1a1644', '2c2766', '443e8a', '6660aa', '948fc8', 'c8c4e4', n=11)
def corridor(x, y, w=80.0, h=64.0):
    """What a ray through this place of the picture meets: a corridor five wide and four high that goes on for twenty steps to a lit door. Gives a ramp and a tone."""
    X, Y = (x / w - 0.5) * 5.0, (0.5 - y / h) * 4.0                        # on the picture itself, which stands four steps before the eye
    D, up = 4.0, 0.15
    dx, dy = X / D, (Y - up) / D
    ts = []
    if dx:
        ts.append(((2.5 if dx > 0 else -2.5) / dx, 'wall'))
    if dy:
        ts.append((((2.0 if dy > 0 else -2.0) - up) / dy, 'ceiling' if dy > 0 else 'floor'))
    t, what = min((a for a in ts if a[0] > 0), key=lambda a: a[0])
    END = 24.0
    if t > END:
        t, what = END, 'end'
    px, py = dx * t, up + dy * t
    z = t - D
    lamp = max(0.0, 1.0 - abs((z % 6.0) - 3.0) / 3.0)                       # every sixth step a lamp
    far = max(0.0, min(1.0, z / 20.0))
    if what == 'end':
        if abs(px) < 0.75 and py < 0.5:
            f = abs(px) > 0.6 or py > 0.36
            return (WOOD['cream'], 8.5) if f else (WARM, 9.2 - abs(px) * 1.6)
        return INDIGO, 3.0 + (1.6 if py < 0.9 else 0.4)
    if what == 'floor':
        k = abs(px)
        if k < 1.25:
            return (BRASS, 6.4 + lamp * 1.6) if 1.0 < k < 1.12 else (DYE['red'], 4.2 + lamp * 2.0 - far * 1.4)
        return WOOD['mahogany'], 3.4 + lamp * 2.0 - far * 1.2 + (0.8 if int(px * 3 + 30) % 2 else 0.0)
    if what == 'ceiling':
        return PLASTER, 5.0 + lamp * 3.0 - far * 2.4 - (1.6 if z % 6.0 < 0.4 else 0.0)
    q = z % 6.0
    if 1.1 < q < 2.5 and py < 0.35:                                        # doors on both sides, with a number each
        rim = q < 1.25 or q > 2.35 or py > 0.2
        if abs(q - 1.8) < 0.2 and -0.25 < py < -0.05:
            return BRASS, 8.0
        return WOOD['mahogany'], (6.6 if rim else 4.4) + lamp * 1.0 - far * 1.0
    if abs(q - 3.0) < 0.22 and 0.3 < py < 0.85:                            # a sconce
        return WARM, 9.6
    if py < -1.0:
        return WOOD['mahogany'], 4.4 + lamp * 1.6 - far * 1.4 + (1.4 if py > -1.12 else 0.0)
    if py > 1.75:
        return WOOD['mahogany'], 6.0 + lamp - far
    glow_ = max(0.0, 1.0 - math.hypot((q - 3.0) * 0.6, py - 0.7) / 1.5)
    return INDIGO, 4.0 + glow_ * 3.4 - far * 1.4 + (0.9 if int(z * 2.0 + 40) % 2 else 0.0)

def canvas_all():
    """Eighty by sixty-four, painted with a brush three pixels wide: a stroke has the colour of the place it began at; along the walls the strokes run away from the eye."""
    big = new(80, 64)
    for y in range(64):
        for x in range(80):
            cx, cy = x - 39.5, y - 34.0
            ln = max(1.0, math.hypot(cx, cy))
            ux, uy = cx / ln, cy / ln
            along, across = int(ln // 3), int(math.atan2(cy, cx) * max(6.0, ln) // 2)
            k = _hash(along + across * 7, across, 411)
            back = k * 2.6
            r, t = corridor(max(0.5, min(79.5, x + 0.5 - ux * back)), max(0.5, min(63.5, y + 0.5 - uy * back)))
            t += 1.0 if k > 0.88 else -0.9 if k < 0.12 else 0.0
            put(big, x, y, tone(r, max(0.0, min(10.0, round(t * 2) / 2))))
    # where the paint is thick it catches the light: a few ridges, and one drop that has run
    for q in range(26):
        x, y = int(_hash(q, 1, 417) * 76) + 1, int(_hash(q, 2, 417) * 60) + 1
        for i in range(2 + q % 3):
            c = big.getpixel((min(79, x + i), y)); put(big, min(79, x + i), y, tuple(min(255, int(v * 1.16 + 14)) for v in c[:3]) + (255,))
    for x, y0, y1 in ((17, 30, 39), (62, 22, 34), (44, 50, 59)):
        c = big.getpixel((x, y0))
        for y in range(y0, y1):
            put(big, x, y, c)
        put(big, x, y1, tuple(min(255, int(v * 1.3 + 20)) for v in c[:3]) + (255,)); put(big, x + 1, y1, c); put(big, x - 1, y1, c)
    return big

def daub(r, base, seed, along='x', spread=1.0, motif=None):
    """A block of nothing but paint: strokes four or five long, side by side, wet enough to shine here and there."""
    img = new()
    for y in range(16):
        for x in range(16):
            a, b = (x, y) if along == 'x' else (y, x)
            row = b // 2
            off = int(_hash(row, 5, seed) * 9)
            k = _hash(((a + off) % 16) // 5, row, seed)
            t = base + (k - 0.5) * 3.0 * spread + (0.7 if b % 2 == 0 else -0.5)
            if motif:
                m = motif(x, y)
                if m is not None:
                    put(img, x, y, tone(m[0], max(0.0, min(10.0, round((m[1] + (k - 0.5) * 1.6) * 2) / 2))))
                    continue
            if _hash(x, y, seed + 3) > 0.965:
                t += 2.2
            put(img, x, y, tone(r, max(0.0, min(10.0, round(t * 2) / 2))))
    return img

# ================================================================================================ the door that has a fellow: a door in it, and a door in that, and at the end of them all a light
def through_door():
    big = new(16, 32)
    for half in (0, 16):
        img = new()
        wood_piece(img, 0, 0, 16, 16, FELLOW, 5.0, 'y', 57 + half, (0, 0.9, 0, -1.0))
        big.paste(img, (0, half))
    for x in range(16):
        put(big, x, 0, tone(FELLOW, 7.0 - (1.8 if x == 15 else 0)))
    for y in range(3, 28):                                                         # one field from the head to the plate at the foot: there is room for a number in it
        for x in range(3, 13):
            t = 2.0 if x == 3 or y == 3 else 7.2 if x == 12 or y == 27 else 4.0 + grain_at(x, y, 91, 'y', amount=0.8)
            put(big, x, y, tone(FELLOW, t))
    # in it stands a doorway, and in that another, on the same threshold; each deeper than the one before
    for x0, x1, y0, t, k in ((5, 10, 12, 1.6, 7.6), (6, 9, 15, 0.6, 5.6)):
        for y in range(y0, 27):
            for x in range(x0, x1 + 1):
                if x in (x0, x1) or y == y0:
                    put(big, x, y, tone(BRASS, k + (1.0 if y == y0 else 0.0) - (2.4 if x == x1 else 0.0) - (y - y0) * 0.10))
                else:
                    put(big, x, y, tone(FELLOW, t))
    for y in range(17, 27):                                                        # and what stands in the last of them is light
        for x in (7, 8):
            d = abs(y - 22) / 5.0 + (0.12 if x == 8 else 0.0)
            put(big, x, y, blend(tone(WARM, 9.0), tone(DYE['purple'], 3.0), min(1.0, d * 1.05)))
    for x in range(1, 15):
        k = 7.5 if x < 5 else 6.5 if x < 10 else 5.5
        put(big, x, 29, tone(BRASS, k + 1.0)); put(big, x, 30, tone(BRASS, k - 0.5)); put(big, x, 31, tone(BRASS, k - 2.0))
    put(big, 1, 29, tone(BRASS, 3)); put(big, 14, 29, tone(BRASS, 3))
    top, low = big.crop((0, 0, 16, 16)), big.crop((0, 16, 16, 32))
    handle(low, 11, 0)
    return top, low

def upper():
    a, b = through_door(); block(a, 'door_through_top'); block(b, 'door_through_bottom')
    block(garden_glass(), 'garden_glass'); block(gilt_side(), 'gilt'); block(gilt_end(), 'gilt_end')
    big = canvas_all()
    for n in range(20):
        x, y = n % 5, 3 - n // 5
        block(big.crop((x * 16, y * 16, x * 16 + 16, y * 16 + 16)), f'canvas_{n}')
    block(daub(INDIGO, 4.6, 421, 'y', 1.0, lambda x, y: (INDIGO, 6.4) if x % 8 in (2, 3) else None), 'paint_wall')
    block(daub(WOOD['mahogany'], 4.4, 423, 'y', 1.0, lambda x, y: (WOOD['mahogany'], 7.4) if y in (0, 1) else (WOOD['mahogany'], 2.4) if y == 2 or x % 8 == 0 and y > 2 else None), 'paint_panel')
    block(daub(WOOD['mahogany'], 4.0, 427, 'x', 1.2), 'paint_floor')
    block(daub(DYE['red'], 5.0, 431, 'x', 1.0), 'paint_carpet')
    block(daub(PLASTER, 6.4, 433, 'x', 0.8), 'paint_ceiling')
PARTS['upper'] = upper
