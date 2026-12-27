"""The pictures of the second part of the quiet hour: things in one's pocket, what is laid over somebody of iron, a heart that sleeps. Run after quiet_tex.py: python3 tools/quiet2_tex.py [names]"""
import sys, os, math
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from px import rgb, save
from skin import Skin, _hash, _smooth
from quiet_tex import rows, new
from quiet_skin import pal, clump, flat, art, clean, CLEAR, SIDES, ROUND

PICS = {}


def pic(path):
    def keep(f):
        PICS[path] = f
        return f
    return keep


# ------------------------------------------------------------------------------------------------ somebody of iron: his own skin is the game's; this is what is laid over it

def _iron():
    s = Skin(128, 128)
    s.boxes = {'head': (0, 0, 8, 10, 8), 'nose': (24, 0, 2, 4, 2), 'body': (0, 40, 18, 12, 11), 'waist': (0, 70, 9, 5, 6), 'arm_r': (60, 21, 4, 30, 6), 'arm_l': (60, 58, 4, 30, 6), 'leg_r': (37, 0, 6, 16, 5), 'leg_l': (60, 0, 6, 16, 5)}
    return s


@pic('entity/quiet/lids_golem')
def lids_golem():
    """He has never shut them before."""
    s = _iron()
    art(s, 'head', 'front', ['.aa..aa.', '.bb..bb.'], {'a': rgb('cfb198'), 'b': rgb('6b4f40')}, at=(0, 5))
    return s.img


def _rust(much):
    """Where water has got at him: in clumps, more of them every time, and downwards from every one of them a run."""
    s = _iron(); tones = pal('6f3a1c', '99501f', 'c06f2c', 'd98f45')
    for k, (n, box) in enumerate(s.boxes.items()):
        if n == 'nose' and much < 3: continue
        for f in SIDES:
            fw, fh = s.faces(n)[f][2:]
            grid = [[None] * fw for _ in range(fh)]
            for y in range(fh):
                for x in range(fw):
                    h = _smooth(x, y * 0.6, 400 + k * 7 + ord(f[0]) + len(f), 3.1)
                    if h > (0.80, 0.70, 0.60)[much - 1]: grid[y][x] = 1 + (1 if h > (0.88, 0.80, 0.74)[much - 1] else 0) + (1 if _hash(x, y, 71 + k) > 0.9 else 0)
                    elif y > 1 and grid[y - 1][x] is not None and _hash(x, y, 31 + k) < 0.55 and f in ROUND: grid[y][x] = 0
            clean(grid, fw, fh, 1)
            for y in range(fh):
                for x in range(fw):
                    if grid[y][x] is not None: s.put(n, f, x, y, tones[min(3, grid[y][x])])
    # (his eyes and his brow are left as they are)
    for y in (4, 5, 6):
        for x in range(8): s.put('head', 'front', x, y, CLEAR)
    return s.img


for _n in (1, 2, 3):
    pic(f'entity/quiet/rust_{_n}')(lambda n=_n: _rust(n))


@pic('item/quiet_plush_giant')
def plush():
    """Folded together: the brow, two buttons, a long nose, and a patch."""
    return rows("""
................
....oooooooo....
...oWWWwwwwso...
...oWwwwwwwso...
...oBBBBBBBBo...
...okkwwwkkwo...
...okknnnkkso...
..oowwnNnwwsoo..
.oWWownnnwwoWWo.
.oWwsotttttosWo.
.oWwsowrrwwosWo.
.owwsorRrrwoswo.
.ossoowrrwwooso.
..ooowwooowwso..
...osssoossso...
....ooo..ooo....""", dict(o=rgb('4d4237'), W=rgb('dfd9ca'), w=rgb('cec6b4'), s=rgb('a59b89'), B=rgb('5f4736'), k=rgb('0b0a12'), n=rgb('c79580'), N=rgb('dab09c'), t=rgb('4d4237'), r=rgb('ad473f'), R=rgb('c9685c')))


# ------------------------------------------------------------------------------------------------ a heart that sleeps: in the tones of the sculk and of its bones, and no others

BONES = dict(b=rgb('d1d6b6'), a=rgb('bbc39b'), e=rgb('a2af86'), d=rgb('819988'), g=rgb('40576c'))


@pic('block/quiet_heart_ribs')
def heart_ribs():
    """The four ribs it lies between: each side of the post on the left, its bend beside it, and what one sees of the bend from above and from below."""
    return rows("""
aabaaabaaabbaaba
abaabaababbabbab
abaaabaabaabaabb
aaeaaeaaaeaaaaea
eaaeaaeaeabbabaa
aeeaeeaaabaabbab
eeaeeaeeaabaabba
deeedeedbabbaaba
edeeedeeabaababa
ddeeddeeaaeaaeae
gddegdededdeedde
ggddggdddeddeded
kgdgkgdg........
kkgkkkgk........
................
................""", dict(BONES, k=rgb('111b21')))


@pic('item/quiet_sleeping_heart')
def heart():
    return rows("""
................
.....kk...k.....
..bb.ks..ks.bb..
.bae.kskkks.eab.
.ba.ksssvssSk.ab
.be.kSsvVssSk.eb
.ae.kvsvCvsvk.ea
.ae.kSvvVvsSk.ea
.ed.kSsvsvSSk.de
.ed..kSsvsvk..de
..ed.kSsvSSk.de.
..edg.kSsSk.gde.
...ddg.kvk.gdd..
....ddg.k.gdd...
......ddddd.....
................""", dict(BONES, k=rgb('0d1217'), S=rgb('111b21'), s=rgb('052a32'), v=rgb('05625d'), V=rgb('009295'), C=rgb('29dfeb')))


# ------------------------------------------------------------------------------------------------ what the thieves have in their hands, and what they carry off

IRON = dict(k=rgb('1c1b20'), i=rgb('3f3d45'), I=rgb('66636d'), H=rgb('8d8a94'))
WOOD = dict(k=rgb('3a2614'), w=rgb('6b4a26'), W=rgb('93693a'), H=rgb('b98d55'), d=rgb('4d3319'))
GLOW = dict(r=rgb('1b625f'), o=rgb('2fa596'), y=rgb('8fecd8'), Y=rgb('ffe79a'))                                      # (the fire of that forge is of the colour of onirite, and yellow at heart)
SANDS = dict(s=rgb('a78a4c'), S=rgb('cbb06c'), t=rgb('e8d796'), T=rgb('fbf3c8'))
_TONGS = """
...........kk...
..........kIHk..
.........kIk.kk.
.........kik.kIk
.........kik.kIk
..........kikIik
.........kkIHik.
........kIkHIk..
.......kIkkkIk..
......kIk..kIk..
.....kIk..kIk...
....kIk..kIk....
...kIk..kIk.....
..kik..kik......
..kk...kk.......
................"""
_SPOON = """
................
..........kkkk..
.........kHHWWk.
........kHddddwk
........kWddddwk
........kWddddwk
........kWwddwk.
........kkwwwk..
.......kHwkkk...
......kHwk......
.....kHwk.......
....kHwk........
...kHwk.........
..kHwk..........
..kkk...........
................"""


def _full(art_, at, what, key):
    """The same with something in it."""
    r = [list(l) for l in art_.strip('\n').split('\n')]
    for y, line in enumerate(what):
        for x, c in enumerate(line):
            if c != '.': r[at[1] + y][at[0] + x] = c
    return rows('\n' + '\n'.join(''.join(l) for l in r), key)


@pic('item/quiet_tongs')
def tongs(): return rows(_TONGS, IRON)


@pic('item/quiet_tongs_full')
def tongs_full(): return _full(_TONGS, (9, 0), ['..royr..', '.royYor.', '..oYyo..', '..ryor..', '...rr...'], {**IRON, **GLOW})


@pic('item/quiet_spoon')
def spoon(): return rows(_SPOON, WOOD)


@pic('item/quiet_spoon_full')
def spoon_full(): return _full(_SPOON, (8, 0), ['...tT...', '..tTSt..', '.tSSttS.', '.SttSSs.', '.sSStSs.', '..sSSs..'], {**WOOD, **SANDS})


@pic('item/quiet_ember')
def ember():
    """A coal out of the forge, alight to the heart."""
    return rows("""
................
................
......kkkk......
....kkiiiikk....
...kiiyoiiiik...
...kiyYyoiiiik..
..kiioyYoriiik..
..kiirooyorIIk..
..kiiirioyYoik..
..kIoriiroyyok..
..kIYoriiroork..
...kyyoriirrik..
...kkooriiiikk..
.....kkrrikk....
.......kkk......
................""", {**IRON, **GLOW})


@pic('item/quiet_spoonful')
def spoonful():
    """A handful of what makes everybody sleep."""
    return rows("""
................
................
................
................
.......tT.......
......tTSt......
.....tSTttS.....
.....SttSTs.....
....tSTSttSs....
...tTSttSSTts...
...SttSTSttSs...
..tSSTttSSttSs..
..sStsSSttSsSs..
...ssSssSSsss...
.....ssssss.....
................""", SANDS)


# ------------------------------------------------------------------------------------------------ a cocoon: thread wound slantwise, and what of it is torn

def _silk(holes=()):
    tones = pal('a39c86', 'c2bca6', 'dcd7c4', 'efecdf'); im = new(16, 16)
    for y in range(16):
        for x in range(16): im.putpixel((x, y), tones[(1, 2, 3, 2)[(y + x // 3) % 4]])
    key = {'o': rgb('8a8470'), 'k': rgb('2a2430'), 'g': rgb('6fae86'), 'G': rgb('afe0b6')}
    for (x0, y0), rows_ in holes:
        for y, r in enumerate(rows_):
            for x, c in enumerate(r):
                if c != '.': im.putpixel((x0 + x, y0 + y), key[c])
    return im


_HOLES = [((8, 7), ['oo.', 'kgo', 'okk', '.oo']), ((4, 9), ['.oo.', 'okko', 'kGgk', 'okko', '.oo.']), ((9, 4), ['ooo.', 'kkko', 'kGGk', 'gGgk', 'okko', '.oo.'])]
pic('block/quiet_cocoon')(lambda: _silk())
for _n in (1, 2, 3):
    pic(f'block/quiet_cocoon_torn_{_n}')(lambda n=_n: _silk(_HOLES[:n]))


if __name__ == '__main__':
    names = [n for n in PICS if len(sys.argv) < 2 or any(a in n for a in sys.argv[1:])]
    for n in names: save(PICS[n](), n + '.png')
    print(len(names), 'pictures of the second part of the quiet hour')
