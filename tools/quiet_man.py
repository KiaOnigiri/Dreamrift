"""«The quiet hour»: the Night Watchman, an old man in a greatcoat with a lantern on a pole, and the cart he pulls along: drawers for what is small, an awning, carpets on top, and on the carpets a cat.
Told as the others are (bed_form.py); quiet_mobs.py writes his form and his skin along with theirs."""
import math
from bed_form import Model, SCALE, POSES, wheel, on_wheel
from px import rgb
from tone import tones, blend
from skin import Skin, cols, plain, soft, cloth, fur, _hash, _smooth

CLEAR = (0, 0, 0, 0)
SIDES = ('right', 'front', 'left', 'back', 'top', 'bottom')
COAT = tones('0c1a1e', '15302f', '224a45', '34675c', '4f8876', '7bb09a', n=9)
FELT = cols('3a3a42', '55565f', '74757e', '96979e', 'b8b9bd')
SKIN = cols('7a4c3c', '9c6850', 'be8a6a', 'd8a884', 'eec6a2')
HAIR = cols('6c6a72', '8f8d95', 'b4b2b8', 'd6d4d8', 'f0eff2')
CAP = cols('2c3a5c', '43588a', '6680b0', '93acd0')
CREAM = cols('a8977c', 'cbbd9e', 'e6dcc2', 'f7f1e0')
SCARF = cols('5a1e1a', '842f24', 'b04a34', 'd06c4c')
BRASS = tones('3e2206', '6a420e', '96691a', 'bf9128', 'dfb948', 'f3dd82', 'fff6cc', n=9)
WOOD = tones('22140c', '3a2416', '553621', '724b2e', '8f623e', 'aa7e54', 'c59e74', n=9)
POLE = tones('2a1c12', '47301e', '654530', '846046', n=5)

m = Model('watchman', 128, 128)
# ---- he himself
m.part('hips', None, (0, 13, 0))
m.part('body', 'hips', (0, 0, 0), (4, 0, 0))
m.box('body', 'body', (-4, -13, -2.5), (8, 14, 5), COAT, cloth(5, 0.10), round=0.10)
m.box('body', 'cape', (-5, -13.5, -3.5), (10, 6, 7), COAT, cloth(4, 0.12), light=0.05)
m.box('body', 'scarf', (-3.5, -14.6, -3), (7, 3, 6), SCARF, cloth(3, 0.12), round=0.10)
m.part('tails', 'body', (0, 0.5, 0))
m.box('tails', 'tails', (-4.5, 0, -3), (9, 9, 6), COAT, cloth(5, 0.12), light=-0.03)
m.part('scarf_end', 'body', (2.2, -12.4, -3.0), (4, 0, -4))
m.box('scarf_end', 'scarf_end', (-1, 0, -0.5), (2, 8, 1), SCARF, cloth(3, 0.12), light=0.04)
m.part('head', 'body', (0, -14, -0.6))
m.box('head', 'head', (-3.5, -7, -3.5), (7, 7, 7), SKIN, plain, round=0.10)
m.box('head', 'hair', (-4, -5, -2.5), (8, 5, 7), HAIR, fur(3, 0.16), light=-0.04)
m.part('nose', 'head', (0, -3.4, -3.4))
m.box('nose', 'nose', (-1, -1, -2), (2, 3, 2), SKIN, plain, light=0.06)
m.part('whiskers', 'head', (0, -1.9, -3.7))
m.box('whiskers', 'whiskers', (-4, -0.6, -0.8), (8, 4, 1), HAIR, plain)
m.part('cap', 'head', (0, -6.4, 0.2), (-8, 0, 3))
m.box('cap', 'cap', (-4, -2, -4), (8, 3, 8), CREAM, cloth(3, 0.10))
m.box('cap', 'cap_a', (-3.5, -5, -3.5), (7, 3, 7), CAP, cloth(3, 0.10), light=0.03)
m.part('cap_b', 'cap', (0.6, -4.8, 0.6), (-28, 0, 24))
m.box('cap_b', 'cap_b', (-2.5, -4, -2.5), (5, 4, 5), CAP, cloth(3, 0.10), light=0.05)
m.part('cap_c', 'cap_b', (0.3, -3.6, 0.4), (-44, 0, 34))
m.box('cap_c', 'cap_c', (-1.5, -5, -1.5), (3, 5, 3), CAP, cloth(3, 0.10), light=0.02)
m.part('tassel', 'cap_c', (0, -4.8, 0))
m.box('tassel', 'tassel', (-1.5, -2.6, -1.5), (3, 3, 3), CREAM, fur(2, 0.16), light=0.06)
for s_, side in ((1, 'l'), (-1, 'r')):
    first = s_ == 1
    def bar(part, name, at, size, ramp=COAT, grain=plain, **kw):
        if first: m.box(part, name, at, size, ramp, grain, **kw)
        else: m.box(part, name + '_', (-at[0] - size[0], at[1], at[2]), size, like=name, mirror=True, grow=kw.get('grow', 0.0))
    m.part(f'arm_{side}', 'body', (4.6 * s_, -11.4, 0), (-10, 0, -6 * s_))
    bar(f'arm_{side}', 'arm', (-1.4, -1, -1.5), (3, 8, 3), grain=cloth(4, 0.10), light=0.02)
    m.part(f'fore_{side}', f'arm_{side}', (0.1 * s_, 6.6, 0), (-24, 0, 0))
    bar(f'fore_{side}', 'fore', (-1.4, 0, -1.5), (3, 6, 3), grain=cloth(4, 0.10), grow=0.1)
    bar(f'fore_{side}', 'cuff', (-1.9, 4, -2), (4, 2, 4), light=0.08)
    bar(f'fore_{side}', 'hand', (-0.9, 5.8, -1), (2, 3, 2), SKIN, light=0.02)
    m.part(f'leg_{side}', 'hips', (2.0 * s_, 0.5, 0))
    bar(f'leg_{side}', 'leg', (-1.5, 0, -1.5), (3, 6, 3), COAT, light=-0.12)
    m.part(f'boot_{side}', f'leg_{side}', (0, 5.0, 0))
    bar(f'boot_{side}', 'shaft', (-2, 0, -2), (4, 4, 4), FELT, fur(3, 0.12), light=0.02)
    bar(f'boot_{side}', 'boot', (-2, 3.5, -4), (4, 2, 6), FELT, fur(3, 0.12), round=0.10)
    bar(f'boot_{side}', 'sole', (-2, 4.6, -4), (4, 1, 6), WOOD, light=-0.12, grow=0.08)
# what he has in his left hand: a pole as tall as himself, and at the top of it a lantern on a hook
m.part('pole', 'fore_l', (0.2, 7.2, 0), (34, 0, 6))
m.box('pole', 'pole', (-0.5, -26, -0.5), (1, 40, 1), POLE, plain)
m.box('pole', 'crook', (-0.5, -27, -4.5), (1, 1, 5), BRASS, plain, light=-0.05)
m.part('lantern', 'pole', (0, -26, -4.0), (-28, 0, 0))
m.box('lantern', 'ring', (-1, 0, 0), (2, 2, 0), BRASS, plain)
m.box('lantern', 'roof', (-2, 1.6, -2), (4, 1, 4), BRASS, plain, light=0.05)
m.box('lantern', 'glass', (-1.5, 2.6, -1.5), (3, 5, 3), BRASS, plain)
m.box('lantern', 'floor', (-2, 7.4, -2), (4, 1, 4), BRASS, plain, light=-0.05)
# and at his belt a clapper: a board, and a ball on a string that strikes it
m.part('clapper', 'body', (-4.6, -1.0, -1.2), (6, 0, 8))
m.box('clapper', 'paddle', (-0.5, 0, -1.5), (1, 6, 3), WOOD, plain, light=0.10)
m.part('ball', 'clapper', (-0.9, 1.4, 0))
m.box('ball', 'ball', (-0.5, 0, -0.5), (1, 2, 1), BRASS, plain)

# ---- and the cart, which goes after him by itself: it stands with its axle over nought, and looks the way he does
m.part('cart', None, (0, 24, 0))
m.part('box', 'cart', (0, -8, 0), (-3, 0, 0))
m.box('box', 'chest', (-7, -9, -6), (14, 10, 13), WOOD, plain)
m.box('box', 'rim', (-8, -10, -7), (16, 1, 15), WOOD, plain, light=0.08)
m.box('box', 'floor_', (-8, 1, -7), (16, 1, 15), WOOD, plain, light=-0.08)
for s_, side in ((1, 'l'), (-1, 'r')):
    m.part(f'shaft_{side}', 'box', (5.5 * s_, 0.5, -6), (9, -5 * s_, 0))
    if s_ == 1: m.box('shaft_l', 'shaft_', (-0.5, -0.5, -17), (1, 1, 17), WOOD, plain, light=0.04)
    else: m.box('shaft_r', 'shaft_r', (-0.5, -0.5, -17), (1, 1, 17), like='shaft_')
    m.part(f'wheel_{side}', 'cart', (8.8 * s_, -7, 0))
    for i, (h, d) in enumerate(((14, 6), (10, 10), (6, 14))):
        if s_ == 1: m.box('wheel_l', f'wheel{i}', (-0.5, -h / 2, -d / 2), (1, h, d), WOOD, plain, grow=0.012 * i)
        else: m.box('wheel_r', f'wheel{i}_', (-0.5, -h / 2, -d / 2), (1, h, d), like=f'wheel{i}', grow=0.012 * i)
    for z in (-6.2, 6.2):
        n = f'post_{side}{"f" if z < 0 else "b"}'
        m.part(n, 'box', (7.0 * s_, -10, z))
        if s_ == 1 and z < 0: m.box(n, 'post', (-0.5, -13, -0.5), (1, 13, 1), POLE, plain, light=0.05)
        else: m.box(n, n, (-0.5, -13, -0.5), (1, 13, 1), like='post')
m.part('bar', 'box', (0, 0, -21.4), (0, 0, 0))
m.box('bar', 'bar_', (-5, 1.8, -0.5), (10, 1, 1), WOOD, plain, light=0.06)
m.part('awning', 'box', (0, -23, 0))
m.box('awning', 'ridge', (-8.5, -2, -2.5), (17, 1, 5), CREAM, plain)
m.part('slope_f', 'awning', (0, -2, -2.4), (22, 0, 0))
m.box('slope_f', 'slope', (-8.5, 0, -7), (17, 1, 7), CREAM, plain)
m.box('slope_f', 'hem', (-8.5, 1, -7), (17, 3, 0), CREAM, plain)
m.part('slope_b', 'awning', (0, -2, 2.4), (22, 180, 0))
m.box('slope_b', 'slope_', (-8.5, 0, -7), (17, 1, 7), like='slope')
m.box('slope_b', 'hem_', (-8.5, 1, -7), (17, 3, 0), like='hem')
# wares: three carpets in rolls, a clock on a nail, a night light, and bundles
for k, (x, y, z, roll) in enumerate(((-4.6, -10, 1.0, 0), (0.0, -10, 0.4, 0), (-2.4, -13, 0.8, 0))):
    m.part(f'roll{k}', 'box', (x, y, z), (0, (6, -4, 3)[k], 0))
    m.box(f'roll{k}', f'roll{k}', (-2, -4, -5.5), (4, 4, 11), (SCARF, CAP, COAT)[k], cloth(3, 0.12), round=0.14)
m.part('light', 'box', (4.6, -10, -3.4))
m.box('light', 'stand', (-1.5, -1, -1.5), (3, 1, 3), BRASS, plain)
m.box('light', 'shade', (-2, -5, -2), (4, 4, 4), CREAM, plain)
m.part('clock', 'box', (-7.6, -20.5, -6.4), (0, 0, 0))
m.box('clock', 'clock', (-2, 0, -0.5), (4, 5, 1), BRASS, plain, round=0.1)
m.part('sack', 'box', (4.4, -10, 3.4), (0, 22, 0))
m.box('sack', 'sack', (-2.5, -5, -2.5), (5, 5, 5), CREAM, cloth(4, 0.14), light=-0.12, round=0.2)
m.box('sack', 'knot', (-1, -6.4, -1), (2, 2, 2), CREAM, cloth(3, 0.14), light=-0.08)
# and on the awning a cat, who does not care where he is pulled to
m.part('cat', 'awning', (2.6, -2, 0.2), (0, 28, 0))
FUR = cols('8a4a1c', 'b06a2a', 'd08c44', 'e8b06c', 'f8d8a8')
m.box('cat', 'curl', (-3.5, -3, -2.5), (7, 3, 5), FUR, fur(3, 0.12), round=0.18)
m.part('cat_head', 'cat', (-2.6, -1.4, -2.0), (0, 24, 0))
m.box('cat_head', 'cat_head', (-2, -2, -2.4), (4, 3, 3), FUR, fur(2, 0.10), light=0.05)
m.box('cat_head', 'ears', (-2, -3, -1.0), (4, 1, 1), FUR, plain, light=-0.05)
m.part('cat_tail', 'cat', (3.2, -1.0, -2.2), (0, 90, 0))
m.box('cat_tail', 'cat_tail', (-0.5, 0, 0), (1, 1, 7), FUR, fur(2, 0.12))


@m.paint
def _(s, v):
    ink = rgb('07060a')
    # his face: eyes that have seen many nights, with bags under them; and they smile
    for x in (1, 5):
        s.put('head', 'front', x, 3, ink); s.put('head', 'front', x, 4, SKIN[1])
    for x in range(7):
        s.put('head', 'front', x, 1, SKIN[2])
    for x in (0, 1, 5, 6):
        s.put('head', 'front', x, 2, HAIR[3])
    s.put('head', 'front', 0, 4, SKIN[2]); s.put('head', 'front', 6, 4, SKIN[2])
    s.put('nose', 'front', 0, 1, cols('c8745c')[0]); s.put('nose', 'front', 1, 1, cols('b8604c')[0]); s.put('nose', 'front', 0, 0, SKIN[4])
    # hair only behind and at the sides
    for f in ('front', 'top', 'bottom'):
        s.clear('hair', f)
    fx, fy, fw, fh = s.faces('hair')['left']
    # the moustache: two brushes, parted under the nose, that come down past his chin
    for f in ('front', 'back'):
        fx, fy, fw, fh = s.faces('whiskers')[f]
        for y in range(fh):
            for x in range(fw):
                d = abs(x - 3.5)
                on = y == 0 and d < 2.6 or y == 1 and d < 3.8 or y == 2 and 0.8 < d or y == 3 and 2.2 < d < 3.8
                s.px[fx + x, fy + y] = HAIR[4 if y == 0 and d < 1.6 else 3 if x % 2 == 0 else 2] if on else CLEAR
    for f in ('left', 'right', 'top', 'bottom'):
        s.clear('whiskers', f)
    # the coat: a double row of buttons, a belt, a hem that is wet; the cape has a rim
    for y in (6, 8, 10, 12):
        for x in (2, 5):
            s.put('body', 'front', x, y, BRASS[7]); s.put('body', 'front', x, y + 1 if y < 12 else y, COAT[1] if y < 12 else BRASS[5])
    for f in ('front', 'left', 'back', 'right'):
        fx, fy, fw, fh = s.faces('body')[f]
        for x in range(fw):
            s.px[fx + x, fy + 11] = cols('3c2616', '5a3a22')[1 if x % 5 else 0]
        fx, fy, fw, fh = s.faces('cape')[f]
        for x in range(fw):
            s.px[fx + x, fy + fh - 1] = COAT[7 if x % 2 else 6]; s.px[fx + x, fy + fh - 2] = COAT[2]
        fx, fy, fw, fh = s.faces('tails')[f]
        for x in range(fw):
            for y in range(fh):
                if f == 'front' and x in (4,):
                    s.px[fx + x, fy + y] = COAT[1]
                if f == 'back' and x in (4,) and y > 2:
                    s.px[fx + x, fy + y] = COAT[0]
                if y == fh - 1:
                    s.px[fx + x, fy + y] = COAT[1] if (x + ord(f[0])) % 3 else CLEAR
    s.put('body', 'front', 3, 11, BRASS[6]); s.put('body', 'front', 4, 11, BRASS[7])
    # the scarf: stripes, a fringe
    for n in ('scarf', 'scarf_end'):
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    if n == 'scarf_end' and y in (4, 5) or n == 'scarf' and x % 5 == 3 and f not in ('top', 'bottom'):
                        s.px[fx + x, fy + y] = CREAM[2 if y % 2 else 1]
                    if n == 'scarf_end' and y == fh - 1 and x % 2 and f in ('front', 'back'):
                        s.px[fx + x, fy + y] = CLEAR
    # the cap: cream and blue by turns, round and round
    for n in ('cap_a', 'cap_b', 'cap_c'):
        for f in ('front', 'left', 'back', 'right'):
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                if (y + (0 if n == 'cap_b' else 1)) % 3 == 0:
                    for x in range(fw):
                        s.px[fx + x, fy + y] = CREAM[2 if (x + y) % 4 else 1]
    # the lantern: four panes with a flame behind them
    for f in ('front', 'left', 'back', 'right'):
        fx, fy, fw, fh = s.faces('glass')[f]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = rgb('fff2b0') if x == 1 and y in (2, 3) else rgb('ffc85c') if x == 1 or y in (2, 3) else rgb('e8923a')
    for f in ('front', 'back'):
        fx, fy, fw, fh = s.faces('ring')[f]
        s.px[fx, fy + 1] = BRASS[5]; s.px[fx + 1, fy + 1] = BRASS[4]; s.px[fx, fy] = BRASS[6]; s.px[fx + 1, fy] = BRASS[5]
    # ---- the cart: boards, drawers with a knob to each and a label that nobody can read any more
    for n in ('chest', 'rim', 'floor_', 'shaft_', 'bar_', 'paddle'):
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    g = (_smooth(x * 0.4, y * 1.7, ord(n[0]) + 5, 2.0) - 0.5) * 2.4
                    base = 4.2 + {'top': 1.4, 'bottom': -2.2, 'back': -0.4}.get(f, 0) + (0.9 if y == 0 else -1.0 if y == fh - 1 and fh > 1 else 0)
                    s.px[fx + x, fy + y] = WOOD[max(0, min(8, int(round(base + g))))]
    for f in ('front', 'left', 'back', 'right'):
        fx, fy, fw, fh = s.faces('chest')[f]
        step = 7 if f in ('front', 'back') else 6
        for y in range(fh):
            for x in range(fw):
                i, j = x % step, y % 5
                if j == 0 or i == 0:
                    s.px[fx + x, fy + y] = WOOD[1]
                elif j == 1 or i == 1:
                    s.px[fx + x, fy + y] = WOOD[6]
                if j == 3 and i == step // 2 and x < fw - 1:
                    s.px[fx + x, fy + y] = BRASS[7]
                if j == 2 and i in (step // 2, step // 2 + 1):
                    s.px[fx + x, fy + y] = CREAM[2 if i % 2 else 1]
    # wheels: a tyre, a hub, six spokes, and between them one sees through
    for i, (h, d) in enumerate(((14, 6), (10, 10), (6, 14))):
        for f in SIDES:
            fx, fy, fw, fh = s.faces(f'wheel{i}')[f]
            for y in range(fh):
                for x in range(fw):
                    if f in ('left', 'right'):
                        dx, dy = x - (fw - 1) / 2, y - (fh - 1) / 2
                        r = math.hypot(dx, dy); a = math.degrees(math.atan2(dy, dx)) % 60
                        if r > 7.4: c = CLEAR
                        elif r > 6.2: c = cols('2c2a30', '45434c')[1 if dy < 0 else 0]
                        elif r > 5.3: c = WOOD[6 if dy < 0 else 4]
                        elif r < 1.9: c = BRASS[6 if dy < 0 else 4]
                        elif min(a, 60 - a) * r / 57.3 < 0.50: c = WOOD[6 if dy < 0 else 5]
                        else: c = CLEAR
                    else:
                        c = cols('2c2a30', '3a3840')[(x + y) % 2]
                    s.px[fx + x, fy + y] = c
    # the awning: stripes; its hem hangs in scallops
    for n in ('ridge', 'slope', 'hem'):
        for f in SIDES:
            fx, fy, fw, fh = s.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    wide = f in ('front', 'back', 'top', 'bottom')
                    k = (x if wide else 0) // 3 % 2
                    t = (2 if k else 3) + (-1 if f == 'bottom' or n == 'hem' and y == 0 else 0)
                    c = (CAP if k else CREAM)[max(0, min(3, t - (1 if _smooth(x, y, 61, 2.5) > 0.66 else 0)))]
                    if n == 'hem' and y == fh - 1 and x % 3 != 1:
                        c = CLEAR
                    s.px[fx + x, fy + y] = c
    # rolled carpets: at the ends one sees how they are rolled
    for k, pal in ((0, SCARF), (1, CAP), (2, COAT)):
        for f in ('front', 'back'):
            fx, fy, fw, fh = s.faces(f'roll{k}')[f]
            for y in range(fh):
                for x in range(fw):
                    d = max(abs(x - 1.5), abs(y - 1.5))
                    s.px[fx + x, fy + y] = CREAM[2] if d < 1 else pal[1] if (x, y) in ((0, 0), (3, 0), (0, 3), (3, 3)) else pal[3 if k < 2 else 5]
        for f in ('left', 'right', 'top'):
            fx, fy, fw, fh = s.faces(f'roll{k}')[f]
            for y in range(fh):
                for x in range(fw):
                    q = x if f != 'top' else y
                    if q in (2, (fw if f != 'top' else fh) - 3):
                        s.px[fx + x, fy + y] = CREAM[1]
    # the night light: a paper shade with stars pricked in it
    for f in SIDES:
        fx, fy, fw, fh = s.faces('shade')[f]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = rgb('ffe7a4' if (x * 3 + y * 5 + ord(f[0])) % 7 == 0 else 'e8b868' if y < 3 else 'c98f48')
    for f in ('front', 'back'):
        fx, fy, fw, fh = s.faces('clock')[f]
        for y in range(fh):
            for x in range(fw):
                s.px[fx + x, fy + y] = CLEAR if (x in (0, 3) and y in (0, 4)) else CREAM[3] if 0 < x < 3 and 0 < y < 4 else BRASS[6]
        s.px[fx + 1, fy + 2] = ink; s.px[fx + 2, fy + 1] = ink
    # the cat: stripes, and his eyes are shut
    for f in SIDES:
        fx, fy, fw, fh = s.faces('curl')[f]
        for y in range(fh):
            for x in range(fw):
                if (x if f != 'left' and f != 'right' else x) % 3 == 1 and f != 'bottom' and (y < 2 or f == 'top'):
                    s.px[fx + x, fy + y] = FUR[1 if (x + y) % 2 else 0]
    for x in (0, 1, 2, 3):
        s.put('cat_head', 'front', x, 1, FUR[0] if x in (0, 3) else FUR[4])
    s.put('cat_head', 'front', 1, 2, cols('d07a6a')[0]); s.put('cat_head', 'front', 2, 2, FUR[4])
    for f in ('front', 'back'):
        fx, fy, fw, fh = s.faces('ears')[f]
        s.px[fx + 1, fy] = CLEAR; s.px[fx + 2, fy] = CLEAR
    fx, fy, fw, fh = s.faces('ears')['top']
    s.px[fx + 1, fy] = CLEAR; s.px[fx + 2, fy] = CLEAR
    for f in ('left', 'right', 'top', 'bottom'):
        fx, fy, fw, fh = s.faces('cat_tail')[f]
        for x in range(fw):
            for y in range(fh):
                k = x if fw > fh else y
                if k % 2: s.px[fx + x, fy + y] = FUR[1]


def glow(sk):
    """Two lights he has about him."""
    g = Skin(sk.w, sk.h); g.boxes = dict(sk.boxes)
    for n in ('glass', 'shade'):
        for f in ('front', 'left', 'back', 'right') + (('top',) if n == 'shade' else ()):
            fx, fy, fw, fh = g.faces(n)[f]
            for y in range(fh):
                for x in range(fw):
                    g.px[fx + x, fy + y] = sk.px[fx + x, fy + y]
    return g


m.glow = glow
SCALE['watchman'] = 8
POSES['watchman'] = [{'cart': {'move': (0, 0, 24)}}]
