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


if __name__ == '__main__':
    names = [n for n in PICS if len(sys.argv) < 2 or any(a in n for a in sys.argv[1:])]
    for n in names: save(PICS[n](), n + '.png')
    print(len(names), 'pictures of the second part of the quiet hour')
