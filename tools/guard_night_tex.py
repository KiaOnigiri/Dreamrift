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


# ------------------------------------------------------------------ the spindle
def _stuffs():
    from form import Stuff
    brass = Stuff(('3a240c', '664314', '936a25', 'bb9038', 'dab65e', 'f1d78f', 'fdf3ca'), n=11, round=0.6, contrast=1.0, grain=(3.0, 0.04), rise=0.08, shade=0.30, lift=0.03)
    return dict(
        brass=brass,
        walnut=Stuff(('24130a', '3c2212', '5c3b20', '805830', 'a37a49', 'c69e68'), n=9, round=0.55, contrast=0.95, grain=(2.0, 0.06), rise=0.06, shade=0.26, lift=0.04),
        steel=Stuff(('3c4668', '64709a', '96a4c8', 'c6d2e8', 'eef4fc', 'ffffff'), n=9, round=0.5, contrast=1.0, grain=None, rise=0.0, shade=0.10, lift=0.10),
        # what is tinted in the game: only how light it is
        glass=Stuff(('5a5a5a', '8c8c8c', 'b4b4b4', 'd8d8d8', 'f4f4f4', 'ffffff'), n=9, round=0.8, contrast=1.0, grain=None, rise=0.0, shade=0.0, lift=0.18),
        card=Stuff(('8a7458', 'b49a74', 'd6be94', 'ecdab4', 'f8eccc'), n=8, round=0.15, contrast=0.5, grain=(2.0, 0.06), rise=0.0, shade=0.12, lift=0.10))


# what each of the four tags shows: a skull, a cow's head, somebody, an eye that is open
SIGNS = [(('.###.', '#.#.#', '#####', '.###.', '.#.#.'), 'b3343c', 'd8606a'), (('#...#', '#####', '.#.#.', '.###.', '..#..'), '2f7d43', '5aa868'),
         (('.###.', '.###.', '..#..', '#####', '#####'), '2c58b0', '5b88d8'), (('.....', '.###.', '##.##', '.###.', '.....'), '6a3fa8', '9470d0')]


def spindle():
    from form import Form
    f = Form.read('guard/night/client/SpindleModel.java')
    m = _stuffs()
    f.lay('.*', m['brass']); f.lay('whorl', m['walnut']); f.lay('needle', m['steel']); f.lay('bead', m['glass']); f.lay('sign', m['card'])
    f.paint()
    gold, dark = rgb('f1d78f'), rgb('664314')

    def g(t):
        n = t.part
        if n.startswith('sign'):
            rows, c, light = SIGNS[int(n[4])]
            x = t.fx if t.face != 'back' else 4 - t.fx
            if t.face in ('front', 'back'):
                if t.fy == 0: return 'clear' if x in (0, 4) else rgb('8a7458') if x == 2 else None
                return rgb(c) if rows[t.fy - 1][x] == '#' else None
            if t.face == 'top': return 'clear' if x in (0, 4) else None
            return 'clear' if t.face in ('left', 'right') and t.fy == 0 else -0.05
        if n in ('whorl', 'whorl.1', 'whorl.2'):
            r = math.hypot(t.x, t.z)
            if t.face in ('top', 'bottom'):
                # a ring let into the wood, and a mark by which one sees it turn
                if 2.4 < r < 3.3: return rgb('dab65e') if (round(math.degrees(math.atan2(t.z, t.x)) / 45.0)) % 2 else rgb('936a25')
                return -0.06 if int(r * 1.3) % 2 else 0.03
            a = math.degrees(math.atan2(t.z, t.x)) % 90
            return rgb('dab65e') if a < 12 else None
        if n == 'whorl.3': return 0.06 if t.fy % 3 == 0 else None
        if n.endswith('_shin') and t.face == 'front': return 0.08
        if n.endswith('_thigh'): return 0.03 if t.fx == 0 and t.face in ('front', 'back') else None
        if n == 'hub' and t.face not in ('top', 'bottom'): return -0.10 if t.fy == 1 and t.fx in (0, 3) else rgb('fdf3ca') if t.fy == 0 and t.fx == 1 else None
        if n == 'hub.1' and t.face not in ('top', 'bottom'): return 0.05 if t.fx % 2 else -0.05
        if n == 'collar' and t.face not in ('top', 'bottom'): return 0.06 if t.fx % 2 else None
        if n == 'boss' and t.face not in ('top', 'bottom'): return -0.12 if t.fy == 1 else 0.05
        if n == 'arm.1':
            if t.face in ('front', 'back'): return 'clear' if t.fx == 1 and t.fy == 1 else 0.06 if t.fy == 0 or t.fx == 0 else -0.04
        if n == 'back.1' and t.face not in ('top', 'bottom'): return -0.10 if t.fy == 1 else 0.06 if t.fy == 0 else None
        if n == 'needle.2': return 'clear' if t.face in ('top', 'bottom') and False else None
        if n == 'tag': return rgb('e8dcc0')
        if n == 'bead' and t.face not in ('top', 'bottom'): return rgb('ffffff') if t.fx == 0 and t.fy == 0 else None
    f.over(g)
    f.save(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'textures', 'entity', 'guard', 'spindle.png'))
    # what flies off it when it is broken: bits of brass
    chips = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            chips.putpixel((x, y), step(m['brass'].ramp, 0.55 + 0.22 * (_hash(x // 4, y // 4, 3) - 0.5) + 0.20 * (_hash(x, y, 5) - 0.5)))
    save(chips, 'block/sentinel_spindle.png')
    return f.img


# the two threads: violet with a strand of gold in it, and pale as the moon
DREAM = tones('422c81', '5c3fa5', '7956c3', '9470db', 'b28dec', 'd2abf3', 'f1ccee', n=9)
MOON = tones('4265b5', '5c82cd', '7ca1df', '9ec0ee', 'c4dff9', 'e2f0ff', 'ffffff', n=9)
GOLD = tones('ae6713', 'e09e21', 'f2be3a', 'fce069', 'fff0a8', n=6)


def thread():
    """A sheet of 64: how both lie on the spindle (24 texels round it, 8 up: dream at (0, 0), moon at (0, 8)), and both as they are stretched (two strands wound about each other, 16 long: at (0, 16) and (0, 20))."""
    img = Image.new('RGBA', (64, 64), CLEAR)
    for kind, ramp in ((0, DREAM), (1, MOON)):
        for y in range(8):
            for x in range(24):
                # one turn lies over the next: a light edge, a dark one, and all of it a little askew
                t = (0.74 if (y + x // 6) % 2 == 0 else 0.46) + (_hash(x // 3, y, 4 + kind) - 0.5) * 0.16
                c = step(ramp, t)
                if kind == 0 and (x + y * 5) % 24 in (3, 4, 5):
                    c = step(GOLD, 0.72 if (x + y * 5) % 24 != 5 else 0.35)
                if kind == 1 and (x * 7 + y * 11) % 29 == 0:
                    c = step(ramp, 1.0)
                img.putpixel((x, kind * 8 + y), c)
        # stretched: two strands that go round each other
        for x in range(16):
            for y in range(2):
                over = ((x // 2) + y) % 2 == 0
                c = step(GOLD, 0.75) if kind == 0 and over and (x // 2) % 4 == 1 else step(ramp, 0.86 if over else 0.42)
                img.putpixel((x, 16 + kind * 4 + y), c)
    save(img, 'entity/guard/thread.png')
    return img


# ------------------------------------------------------------------ what one has in one's pockets, what is seen in the air
def art(rows, pal):
    rows = rows.strip('\n').split('\n')
    if len({len(r) for r in rows}) != 1:
        raise SystemExit('rows of unlike length: ' + str([len(r) for r in rows]))
    img = Image.new('RGBA', (len(rows[0]), len(rows)), CLEAR)
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c != '.':
                img.putpixel((x, y), rgb(pal[c]) if isinstance(pal[c], str) else pal[c])
    return img


BLUE = {'a': 'ffffff', 'b': 'f0f7ff', 'c': 'd3e2f8', 'd': 'a9c2ec', 'e': '7f9cd8', 'f': '5872b8', 'g': '3a4c90', 'h': '26346c'}
GLOW = {'w': 'fffbe6', 'x': 'fdf2c0', 'y': 'f3d98a', 'z': 'dcb45a', 'Z': 'a87c34'}
LEAFY = {'l': '9cd0a4', 'm': '5fa57c', 'n': '3c7e66', 'o': '21584f', 'p': '143a40'}
SKINS = {'P': 'f0d6cc', 'Q': 'd8aeac', 'R': 'b8868e', 'S': '94626f', 'T': '6c4256', 'U': '472a40'}


def bulb():
    img = art("""
................
.......m........
......lmo.......
......lmo.......
.....m.mo.n.....
.....lnmono.....
......TSST......
.....TPQQRU.....
....TPQQRQRU....
...TPQRcQRQSU...
...TQQccQRQSU...
...TQRcbQRRSU...
...TRQRcbcRSU...
....URQRQRSU....
.....UUSSTU.....
......T.U.T.....
""", {**BLUE, **LEAFY, **SKINS})
    save(img, 'item/moon_bulb.png'); return img


def petal():
    img = art("""
................
..........hh....
........hhcbh...
.......hcbbabh..
......hcbbabbh..
.....hdcbabbch..
.....hdbabbcg...
....hedabbcdh...
....hdcabcdg....
...hedbbcdeh....
...hedbcdeh.....
...hfecdeg......
..hyfedegh......
..hzyfegh.......
...hhhhh........
................
""", {**BLUE, **GLOW})
    save(img, 'item/moon_petal.png'); return img


def tea():
    img = art("""
......A..B......
.......C..A.....
......B..D......
......EEEF......
......EGHF......
.....IIIIJK.....
......KLLM......
.....KLLLLN.....
....KLLLLLON....
...KPQPPPPPPN...
..KRSTcbTUUUUN..
..KTSdbbcUUUUM..
..NTTTedbcUUYM..
...NTUUUdUYYM...
....MMMMMMMM....
................
""", {'A': 'cdd7ef', 'B': 'b7c4e3', 'C': 'e5ebf9', 'D': 'a2b0d7', 'E': '653a18', 'F': '47270e', 'G': 'ce9a5f', 'H': 'b77f44', 'I': rgb('dbecf9', 235), 'J': rgb('bcd7ee', 235), 'K': rgb('a0c2e2', 235), 'L': rgb('dbecf9', 64),
        'M': rgb('486ea3', 235), 'N': rgb('6d98c7', 235), 'O': rgb('bcd7ee', 64), 'P': 'fdf3c6', 'Q': 'ffffff', 'R': 'f3dfa0', 'S': 'ffffff', 'T': 'ecd48c', 'U': 'd3b062', 'Y': 'a67f3c', **{k: v for k, v in BLUE.items()}})
    save(img, 'item/moon_tea.png'); return img


def flower_item():
    """The whole of it, as it is dug up: the open head, the stalk, two leaves and the bulb."""
    img = art("""
......hh..hh....
.....hcbhhcbh...
...hhhdbcdbchhh.
..hcbdebcdbedcbh
..hdbbdcbbcdbbdh
...hhdbyxwycdhh.
..hcbcbxwwyzcbch
..hdcddzyyzdddch
...hhedbzzbdehh.
....hdbdfedbdh..
....hdcghohdch..
.....hh.nmhhh...
...pnnpnm.......
..pnmmnmp.......
...ppTQRU.......
.....UTSU.......
""", {**BLUE, **GLOW, **LEAFY, **SKINS})
    save(img, 'item/moonflower.png'); return img


def effects():
    a = art("""
..................
......gggg........
....ggdccg........
...gdccbg.........
..gdcbbg......y...
..gcbbg...........
.gdcbg....gggg....
.gcbbg..ggcbbcgg..
.gcbbg.gcbegfebcg.
.gcbbggcbbgxhfbbcg
.gcbbbggcbehhebcg.
.gdcbbbgggcbbcgg..
..gcbbbbcbggggg...
..gdcbbbbbbcdcg...
...gdccbbbccdg....
....ggdccccgg.....
......ggggg.......
..................
""", {**BLUE, **GLOW})
    b = art("""
..................
.....VVVVVV.......
...VVvuvuvvVV.....
..VvuVVVVVVuvV....
..VuV......VvuV...
.VvuV.......VvV...
.VuvV.......VuV...
.VvyV.......VyV...
.VuzyV.....VyvV...
..VvzyVVVVVyvV....
...VuvyyyyvuV.....
....VVVuzuVVV.....
......VvyvV.......
.....VvVVuvV......
....VuV..VvuVff...
...VvV....VVcbef..
...VV......fdcbef.
............ffff..
""", {'V': '3b2c62', 'v': 'b28dec', 'u': 'd8bdf6', 'y': 'fce069', 'z': 'e09e21', **BLUE})
    save(a, 'mob_effect/moonsight.png'); save(b, 'mob_effect/tied.png')
    return a


def bits():
    """What is seen in the air: two grains of light, two drops, two petals."""
    pal = {**BLUE, **GLOW}
    soft = lambda h, a: rgb(h, a)
    q = {'1': soft('ffffff', 255), '2': soft('eef6ff', 230), '3': soft('cfe0ff', 130), '4': soft('b4ccff', 60)}
    for n, rows in enumerate(("""
...44...
..4334..
.432234.
43211234
43211234
.432234.
..4334..
...44...
""", """
........
...4....
...34...
.4321...
...1234.
...43...
....4...
........
""")):
        save(art(rows, q), 'particle/moon_mote_%d.png' % n)
    for n, rows in enumerate(("""
........
...e....
...ee...
..edde..
..ebce..
..ecde..
...ee...
........
""", """
........
........
...e....
..ede...
..ebe...
...e....
........
........
""")):
        save(art(rows, pal), 'particle/moon_drop_%d.png' % n)
    for n, rows in enumerate(("""
........
....ff..
...fbcf.
..fbacf.
.fcabdf.
.fdbdf..
.fzef...
..ff....
""", """
........
.fff....
fcbbff..
fdbabbf.
.fdcbbcf
..ffddzf
....fff.
........
""")):
        save(art(rows, pal), 'particle/moon_petal_%d.png' % n)


def seed():
    """The seed in flight, its tuft to the left and its grain to the right: 12 by 7. And the soft light that lies about it, about the heart of the flower and wherever else light is gathered."""
    img = Image.new('RGBA', (16, 16), CLEAR)
    a = art("""
c...d.......
.cb..de.....
c.bbd.dxyy..
bbbbbbbxwwyz
c.bbd.dxyy..
.cb..de.....
c...d.......
""", {**BLUE, **GLOW})
    img.paste(a, (0, 0))
    save(img, 'entity/guard/moon_seed.png')
    s = Image.new('RGBA', (32, 32), CLEAR)
    for y in range(32):
        for x in range(32):
            r = math.hypot(x - 15.5, y - 15.5) / 15.5
            v = max(0.0, 1.0 - r) ** 1.9
            v = round(v * 22) / 22.0
            if v > 0:
                k = int(255 * v)
                s.putpixel((x, y), (k, k, k, 255))
    save(s, 'entity/guard/shine.png')


ALL = {'flower_head': flower_head, 'spindle': spindle, 'thread': thread, 'bulb': bulb, 'petal': petal, 'tea': tea, 'flower_item': flower_item, 'effects': effects, 'bits': bits, 'seed': seed}
if __name__ == '__main__':
    for n in sys.argv[1:] or ALL:
        ALL[n]()
        print('painted', n)
