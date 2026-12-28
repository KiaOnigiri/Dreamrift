"""The moonflower, drawn pixel by pixel: eight petals in seven tones with the light from above and the left, a cup of lilac inside them, and in the heart of it a small moon that
is as full as the one in the sky. A texel of it is a sixteenth of a block, as of everything else: the open flower is 24 of them wide, so its pictures are sheets of 32 which are
hung up two blocks wide (guard/night/client/FlowerRenderer.java). The plant under it is two planes that cross, as the plants of the game are. Painted by guard_night_tex.py."""
import os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image, ImageOps
from px import rgb, save
from skin import _hash

# the petals, the cup, the small moon, the green of what grows by night, what has withered, the skins of a bulb
PETAL = 'WwlnmdkKD'
P = dict(W='ffffff', w='eaf3ff', l='cfe0f8', n='b6cdf2', m='9bb6e8', d='7793d6', k='5a72bb', K='43558f', D='2f3b6b',
         V='f7f5ff', v='dcd9fa', a='bdb7ef', b='9a91dd', c='776dc4', C='574fa3', x='3d3a7d', X='2c2a5e',
         Y='fffbe0', y='fdeb9c', o='f6cf62', O='e0a83a', Q='b9791f',
         g='8f8b98', h='b5b2bd', G='6c6878', p='f0d6cc', q='d8aeac', r='b8868e', s='94626f', t='6c4256', u='472a40')
P.update({'0': '0f2f2a', '1': '16453a', '2': '1f6148', '3': '2f8059', '4': '4f9f72', '5': '86c896', '6': 'b9e6b8'})
_rgb = lambda h: tuple(int(h[i:i + 2], 16) for i in (0, 2, 4))


def art(rows, pal=P):
    rows = rows.strip('\n').split('\n')
    w = max(map(len, rows))
    img = Image.new('RGBA', (w, len(rows)))
    for y, r in enumerate(rows):
        for x, c in enumerate(r):
            if c not in '. ':
                img.putpixel((x, y), rgb(pal[c]))
    return img


def new(w=16, h=16):
    return Image.new('RGBA', (w, h))


def on(img, a, x, y):
    img.alpha_composite(a, (x, y))
    return img


mir, flp = ImageOps.mirror, ImageOps.flip


def shade(img, by):
    """Every blue a step or two darker: what is seen from behind."""
    t = {_rgb(P[c]): _rgb(P[PETAL[min(len(PETAL) - 1, k + by)]]) for k, c in enumerate(PETAL)}
    o = img.copy()
    for y in range(o.height):
        for x in range(o.width):
            r, g, b, a = o.getpixel((x, y))
            if a and (r, g, b) in t:
                o.putpixel((x, y), t[r, g, b] + (a,))
    return o


# ------------------------------------------------------------------ the open flower
UP = art("""
..wWWl..
.wWWwln.
.WWWwlnm
wWWwwlnm
wWWwlnmm
lWwnlnmd
lwwnlmmd
.lwnlmdd
.nlmnmdk
.nnmmdk.
..mddkk.
..dkkK..
""")
SIDE = art("""
..wWWl...
.wWWWwln.
wWWWwwlnm
WWWwwllnm
lWwwllnmm
llwllnnmd
.nnlnnmmd
.mnnmmmdk
..mmdddkk
....dkkKK
""")
CUP = art("""
......VV......
..VV.VVva.Vv..
.VvvaVvab.vva.
.VvabvvabVvab.
..vabcvabvab..
.VVvbcCcbabVv.
VVvvacCCCbabva
VvvabcCCcbabb.
.aabbcCCcbbbc.
..vabbcbcvab..
.VvabVvabvabb.
.vabbvvabbabc.
..bb.vabb.bc..
......bc......
""")
STAR = art("""
......45......
......54......
..4...44...4..
..354.34.453..
...34433443...
....443334....
.54433223444..
4544322123334.
..3343223332..
....332233....
...33233233...
..332.33.332..
..3...23...3..
......22......
""")
MOON = """
.oyyo.
oyYYyo
yYYyyO
yYyyoO
oyyoOQ
.oOOQ.
"""
# where the moon ends that is seen in it, night by night (it wanes from the right, and comes again from there)
PHASE = (9.0, 1.4, 0.0, -1.4, None, 1.4, 0.0, -1.4)


def head(cut=False, back=False):
    """cut: two of its petals are gone, that to the right and that above it."""
    s, u = (shade(SIDE, 2), shade(UP, 1)) if back else (SIDE, UP)
    f = on(new(32, 32), s, 6, 6)
    if not cut:
        on(f, mir(s), 17, 6)
    on(on(f, flp(s), 6, 16), flp(mir(s)), 17, 16)
    r = u.transpose(Image.ROTATE_270)
    if not cut:
        on(f, r, 16, 12)
    on(on(on(f, u, 12, 4), flp(u), 12, 16), mir(r), 4, 12)
    return on(mir(f), STAR, 9, 9) if back else f


def cup():
    """The cup, and in it the moon where it is dark."""
    f = on(new(32, 32), CUP, 9, 9)
    m = art(MOON)
    for y in range(6):
        for x in range(6):
            if m.getpixel((x, y))[3]:
                f.putpixel((13 + x, 13 + y), _rgb(P['C' if x + y < 3 else 'x' if x + y < 8 else 'X']) + (255,))
    return f


def moon(phase):
    m, end = art(MOON), PHASE[phase]
    for y in range(6):
        for x in range(6):
            a = x - 2.5 if phase < 5 else 2.5 - x
            if end is None or a > end * (1.0 if abs(y - 2.5) < 2 else 0.6):
                m.putpixel((x, y), (0, 0, 0, 0))
    return on(new(), m, 5, 5)


def tips(cut=False):
    """What shines of its petals when it has gathered light: their ends, warm as a lamp."""
    f, t = head(cut), {_rgb(P['W']): 'fffdf0', _rgb(P['w']): 'fff3bf', _rgb(P['l']): 'fde191'}
    for y in range(32):
        for x in range(32):
            q = f.getpixel((x, y))
            far = (x - 15.5) ** 2 + (y - 15.5) ** 2 > 8.6 ** 2
            f.putpixel((x, y), rgb(t[q[:3]]) if q[3] and far and q[:3] in t else (0, 0, 0, 0))
    return f


HALF = art("""
......wW......
..wW.wWWl.wl..
.wWwlWWwn.Wwl.
.WwlnWwlnWwln.
..lnmwlnmwlnm.
.wWwnmnmmnlnl.
wWwlmkKKdnWwln
Wwlnmkoydnwlnm
.lnnmkyokmlnmd
..nmdmKKdmnmd.
.wWlnmlnmlwnm.
.wwlnwWlnmwnd.
..nm.lwln.md..
......nd......
""")


def half(back=False):
    f = on(new(32, 32), shade(HALF, 2) if back else HALF, 9, 9)
    return on(f, STAR, 9, 9) if back else f


# ------------------------------------------------------------------ by day: the end of the stalk hangs over, and at it a bud
NECK = """
................
.........4455...
.......3454344..
.......453..234.
.......44....33.
.......34....23.
.......33.......
.......43.......
"""
BUD = """
...33...
..3443..
.344332.
.45d3k2.
.4nm3d1.
.3lnmdk.
mlwlndmk
nwWlnmdk
nwWwlnmk
mwWWlnmk
.lwWwnd.
.nwWlnd.
..lwlm..
...nm...
"""
WILT = """
...33...
..3443..
.344332.
.3g2g21.
.gh1hg..
..hg.hg.
..gh..g.
.G.hG.G.
...g....
...G....
"""
# ------------------------------------------------------------------ what is green: a stalk with leaves, a bulb that looks out of the earth
LEAF = art("""
..4556..
.4565444
35544343
34333222
.2322.1.
..21....
""")
LONG = art("""
....4455..
..44556544
.455443343
3454333222
343322.21.
.2221.....
..1.......
""")
SMALL = art("""
.455.
45443
34322
.221.
""")
BULB = art("""
..qppr..
.qprqrst
qprrrsst
.rsrsttu
""")


def stalk(img, y0, y1, x=7):
    for y in range(y0, y1):
        img.putpixel((x, y), rgb(P['4' if y % 5 != 3 else '3']))
        img.putpixel((x + 1, y), rgb(P['2' if y % 5 not in (1, 2) else '1']))
    return img


def bottom(tub=False):
    i = stalk(new(), 0, 14)
    on(on(on(on(i, LONG, 6, 0), LONG, 0, 4), LEAF, 8, 7), SMALL, 3, 10)
    # (in a tub only what is over the earth is to be seen)
    return on(new(), i.crop((0, 0, 16, 9)), 0, 0) if tub else on(i, BULB, 4, 12)


def top():
    return on(on(stalk(new(), 8, 16), LEAF, 0, 9), SMALL, 9, 11)


def top_young():
    i = on(on(stalk(new(), 7, 16), LEAF, 8, 8), SMALL, 2, 11)
    return on(i, art("""
...45...
..3454..
..45443.
.345443.
.354432.
.344332.
..33322.
...322..
"""), 4, 0)


def stage0():
    return on(on(new(), art("""
...45...
..3554..
.4.44.4.
45434454
"""), 4, 8), BULB, 4, 12)


def stage1():
    i = on(stalk(new(), 4, 13), art("""
..455...
.4544...
.44..4..
.43.44..
"""), 6, 1)
    return on(on(on(i, LEAF, 8, 5), LEAF, 0, 7), BULB, 4, 12)


def flower():
    for n, i in (('front', head()), ('back', head(back=True)), ('front_cut', head(True)), ('back_cut', head(True, True)), ('cup', cup()), ('tips', tips()), ('tips_cut', tips(True)),
                 ('half_front', half()), ('half_back', half(True)), ('neck', on(new(), art(NECK), 0, 0)), ('bud', on(new(), art(BUD), 4, 1)), ('wilted', on(new(), art(WILT), 4, 1)),
                 ('bottom', bottom()), ('bottom_tub', bottom(True)), ('top', top()), ('top_young', top_young()), ('stage0', stage0()), ('stage1', stage1()), *((f'moon_{k}', moon(k)) for k in range(8))):
        save(i, f'block/moonflower_{n}.png')
    save(item(), 'item/moonflower.png')


# ------------------------------------------------------------------ what one has in one's pockets
def item():
    f = on(new(), HALF, 1, 1)
    return on(f, art("""
..Vv..
.vabb.
Vayoac
vboObC
.bacC.
..cC..
"""), 5, 5)


def petal():
    save(art("""
................
..........wWl...
........wWWWwl..
.......wWWWwwln.
......wWWwwwlnm.
.....wWWwwlwnmd.
....wWWwwlwlnm..
....WWwwlwlnnm..
...wWwwlwllnmd..
...wwwlwllnmd...
...lwlwllnnmd...
...nllllnnmd....
...bnllnmmd.....
..bcbnnmdd......
..cCcbkk........
...CC...........
"""), 'item/moon_petal.png')


# ------------------------------------------------------------------ the tub: lilac staves, two hoops of brass, and dark earth
TUB = dict(a='32284b', b='4a3d6a', c='67588e', d='8577ae', e='9f92c8', f='b9aedb', g='d6cfec', A='66430f', B='906624', C='aa7f32', D='c39945', E='dab55f', F='f8e6ab')
EARTH = {'1': '2a180d', '2': '3e260e', '3': '593914', '4': '74501f', '5': '4f9f72', '6': '2f8059'}


def tub():
    pal = {**TUB, **EARTH}
    # as it lies round the sides: the rim above, what stands on the ground below
    save(on(new(), art("""
gffeggfegffeggfe
fedcfeddfedcfedd
DEDCDFDCDEDCDFDC
BCBABBBABCBABBBA
bcbabbbabcbabbba
edcbeddbedcbeddb
eddbfdcbedcbfdcb
dcbadcbadccadcba
""", pal), 0, 8), 'block/moon_tub_side.png')
    save(art("""
................
.gfgffgfgffgfge.
.fedeededeededc.
.gd2221222122dc.
.fe2343233243ed.
.fd1323543132dc.
.ge2336233423ec.
.fd1242332312dd.
.fe2323124336ec.
.gd1332332524dc.
.fe2453231332ed.
.fd1233342321dc.
.ge2322133223ec.
.fdedeedeedeedc.
.eccdccdccdccdb.
................
""", pal), 'block/moon_tub_top.png')
