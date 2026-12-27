"""The small solid things of the fourth and the fifth layer, in the hand of deep_props.py, which reads this file: the dreams in their balls of glass, the anchors, the book of the office, the telephone."""
import math
from deep_prop import Prop, Stuff
from deep_props import (prop, PROPS, BRASS, COPPER, IRON, DARK, WOOD, OLD_WOOD, SHELL, PEARL, LIGHT, COLD, PAPER, RED, WHITE, NAVY, PLUM)

RUST = Stuff('15151b', '24242c', '353640', '494c57', '626772', '7e8691', 'a4adb5', look='metal', base=0.54, step=0.11)
MEADOW = Stuff('1d4a3e', '2c6a4e', '43885a', '66a566', '93c07a', 'c0d898', look='rough', base=0.52, step=0.11)
LEAF = Stuff('173f3a', '265c4a', '3b7c56', '5d9c62', '8abb74', 'bcd792', look='leaves', base=0.50, step=0.11)
SNOW = Stuff('8fa2c0', 'b2c1d8', 'd0dbea', 'e8eef6', 'ffffff', base=0.66, step=0.13)
ROCK = Stuff('2c3448', '424c62', '5c687e', '7b889b', '9fabb8', 'c4ced6', look='rough', base=0.44, step=0.105)
SEA_ = Stuff('153f5c', '20607e', '3486a0', '58adba', '92d2d0', 'd4f2e8', look='rough', base=0.60, step=0.10)
WALL = Stuff('8c7a66', 'b09c80', 'cdbb9c', 'e4d6b8', 'f4ead2', base=0.58)
CLOUD = Stuff('4e5a74', '6e7b94', '939fb4', 'b9c3d0', 'dde4ea', look='rough', base=0.60, step=0.13)
SMOKE = CLOUD.but('8a92a6', 'aab2c2', 'ccd2dc', 'eaeef2', alpha=170)
BEAM = Stuff('ffe6a0', 'fff0c4', 'fffbe8', look='flat', alpha=88)
RAIN = Stuff('7fc4e0', 'a8dcee', 'd6f2fa', look='flat', alpha=190)
SKIN = Stuff('a8704e', 'c88f68', 'e2b28a', 'f2d2ae', look='smooth', base=0.58)
CLOTH = Stuff('10204a', '1c3270', '2e4a98', '4a6cba', '7a9ad6', 'b4c8ec', look='cloth', base=0.52, step=0.11)
BAKELITE = Stuff('22050b', '45090f', '6c1218', '922024', 'b63632', 'd4594a', 'f09c84', look='smooth', base=0.56, step=0.12)
GLASSY = Stuff('9fd0e6', 'c0e4f2', 'e2f6fc', 'ffffff', look='flat', alpha=60)

DREAMS = ('house', 'tree', 'boat', 'bed', 'lighthouse', 'cat', 'train', 'mountain', 'hers')


# ------------------------------------------------------------------ the ball of glass they all lie in
GLINT = {(3, 5), (3, 6), (3, 7), (4, 4), (4, 5), (4, 6), (5, 3), (5, 4), (6, 3), (3, 9)}          # where the light lies on it, up on the left, and where what went through it comes out
LOW = {(14, 16), (15, 15), (15, 16), (16, 14), (16, 15)}


@prop
def dream_glass():
    """Three boxes that go through one another, only what is outermost of them: a ball in steps. The light lies on it as on a bubble."""
    p = Prop('dream_glass')
    p.box('up', (-2, 26, -2), (18, 30, 18), GLASSY, sides='n s w e u')
    p.box('low', (-2, 2, -2), (18, 6, 18), GLASSY, sides='n s w e d')
    p.box('west', (-6, 6, -2), (-2, 26, 18), GLASSY, sides='w u d n s')
    p.box('east', (18, 6, -2), (22, 26, 18), GLASSY, sides='e u d n s')
    p.box('north', (-2, 6, -6), (18, 26, -2), GLASSY, sides='n u d w e')
    p.box('south', (-2, 6, 18), (18, 26, 22), GLASSY, sides='s u d w e')

    def film(t):
        if min(t.w, t.h) < 20:
            # the steps between: the edge of the ball
            return (206, 232, 246, 120) if t.h == 4 and t.j in (0, 3) or t.w == 4 and t.i in (0, 3) else (196, 226, 242, 84)
        e = min(t.i, t.w - 1 - t.i, t.j, t.h - 1 - t.j)
        if t.side in 'nswe' and (t.i, t.j) in GLINT or t.side == 'u' and (t.i, t.j) in ((3, 3), (4, 3), (5, 3), (3, 4), (3, 5)):
            return (255, 255, 255, 190)
        if t.side in 'nswe' and (t.i, t.j) in LOW:
            return (255, 236, 196, 100)
        corner = (t.i in (1, t.w - 2)) and (t.j in (1, t.h - 2))
        return (206, 232, 246, 104) if e == 0 or corner else (214, 238, 248, 40)
    p.over(film)
    return p


def _disc(p, name, stuff, y0, y1, r=8.0, cut=3.0):
    """A round of ground in two crossed boxes."""
    p.box(name, (8 - r, y0, 8 - r + cut), (8 + r, y1, 8 + r - cut), stuff)
    p.box(name + '2', (8 - r + cut, y0 + 0.01, 8 - r), (8 + r - cut, y1 + 0.01, 8 + r), stuff)


def _hull(p, stuff, trim, y=10.0, half=5.0, name='hull'):
    p.box(name, (8 - half, y, 5), (8 + half, y + 2.5, 11), stuff)
    p.box(name + '_bow', (8 + half - 0.01, y + 0.8, 6), (8 + half + 2.5, y + 3.5, 10), stuff)
    p.box(name + '_stern', (8 - half - 2, y + 0.8, 6), (8 - half + 0.01, y + 3.2, 10), stuff)
    p.box(name + '_rim', (8 - half, y + 2.5, 4.6), (8 + half, y + 3.2, 5.6), trim)
    p.box(name + '_rim2', (8 - half, y + 2.5, 10.4), (8 + half, y + 3.2, 11.4), trim, like=name + '_rim')


# ------------------------------------------------------------------ what is dreamt
@prop
def dream_house():
    # a house on a hill, a lit window, rain that falls on this house only
    p = Prop('dream_house')
    _disc(p, 'hill', MEADOW, 7, 9, 9.0, 3.5)
    p.box('mound', (2, 9, 3), (14, 10, 13), MEADOW)
    p.box('walls', (4, 10, 5), (12, 15, 11), WALL)
    p.box('roof', (3, 15, 4), (13, 17, 12), RED)
    p.box('roof2', (4, 17, 5.5), (12, 18.6, 10.5), RED)
    p.box('ridge', (5, 18.6, 7), (11, 19.6, 9), RED)
    p.box('chimney', (10, 17, 6), (12, 21, 8), COPPER)
    p.box('cloud', (1, 22.5, 4), (12, 25.5, 12), CLOUD)
    p.box('cloud2', (5, 24, 3), (15, 27, 10), CLOUD)
    for i, (x, y, z) in enumerate(((2.2, 18, 5), (14.2, 17, 7), (3.4, 19.6, 11.6), (12.6, 19.5, 12), (1.2, 13, 9.4), (14.6, 12, 10.6), (6.4, 19.6, 3.2), (13.4, 13.5, 3.6), (8.0, 12.0, 13.2))):
        p.box('drop%d' % i, (x, y, z), (x + 0.4, y + 3, z + 0.4), RAIN, shade=False, sides='n s w e', like='drop0' if i else None)
    lit = {'y': (255, 214, 118, 255), 'Y': (255, 243, 196, 255), 'k': (92, 58, 42, 255), 'd': (110, 64, 44, 255), 'b': (240, 200, 120, 255)}
    for s in 'ns':
        p.mark('walls', s, 0, 0, '........\n.kkk....\n.kYk.dd.\n.kyk.db.\n.....dd.', lit)
    for s in 'we':
        p.mark('walls', s, 0, 0, '......\n.kkkk.\n.kYyk.\n.kyyk.\n......', lit)
    return p


@prop
def dream_tree():
    # an old tree, and the swing that was hung on it
    p = Prop('dream_tree')
    _disc(p, 'lawn', MEADOW, 7, 9, 9.0, 3.5)
    p.box('trunk', (4, 9, 7), (7, 18, 10), OLD_WOOD)
    p.box('root', (3, 9, 6), (8, 10.4, 11), OLD_WOOD)
    p.box('bough', (6, 16, 7.5), (14, 17.6, 9.5), OLD_WOOD)
    p.box('crown', (-1, 18, 2), (13, 23, 14), LEAF)
    p.box('crown2', (1, 23, 4), (11, 26.6, 12), LEAF)
    p.box('crown3', (9, 17, 4), (16, 21, 12), LEAF)
    for i, z in enumerate((6.6, 10.2)):
        p.box('rope%d' % i, (12, 11.4, z), (12.4, 17, z + 0.4), PAPER, sides='n s w e', like='rope0' if i else None)
    p.box('seat', (11, 10.8, 6.2), (13.4, 11.6, 11), RED)
    p.box('flowers', (1, 9, 12), (3, 10.6, 13), PLUM)
    p.box('flowers2', (12, 9, 1), (14, 10.4, 2), RED)
    spark = {'r': (246, 170, 130, 255), 'p': (248, 214, 226, 255)}
    p.mark('crown', 'n', 0, 0, '..............\n...r..........\n..........r...\n.....r........', spark); p.mark('crown', 's', 0, 0, '..............\n.........r....\n...r..........\n.......r......', spark)
    return p


@prop
def dream_boat():
    # a small boat on still water with its sail up and a lamp at the stern
    p = Prop('dream_boat')
    _disc(p, 'water', SEA_, 7, 10, 9.0, 3.5)
    _hull(p, WOOD, WHITE, 9.4)
    p.box('mast', (7.5, 11, 7.5), (8.5, 26, 8.5), OLD_WOOD)
    p.box('sail', (8.5, 14, 7.7), (14, 21, 8.3), WHITE)
    p.box('sail2', (8.5, 21, 7.7), (11.5, 24.6, 8.3), WHITE)
    p.box('jib', (3.6, 14, 7.7), (7.5, 19, 8.3), WHITE)
    p.box('pennant', (4.5, 25, 7.8), (7.5, 26.6, 8.2), RED)
    p.box('stern_lamp', (1.4, 13.0, 7), (3.4, 15.6, 9), LIGHT, shade=False)
    lines = {'w': (232, 250, 246, 255)}
    p.mark('water', 'u', 0, 0, '..................\n..ww..............\n..........www.....\n..................\n..................\n..................\n..................\n.............ww...\n....www...........\n..................', lines)
    return p


@prop
def dream_bed():
    # a bed that is made, a lamp over it, a piece of the moon in the corner
    p = Prop('dream_bed')
    _disc(p, 'floor', OLD_WOOD, 7, 8.6, 9.0, 3.5)
    p.box('rug', (2, 8.6, 2), (14, 9.2, 14), PLUM)
    p.box('frame', (2.5, 9.2, 4), (13.5, 11, 12), WOOD)
    p.box('head', (1.5, 9.2, 3.6), (3, 16, 12.4), WOOD)
    p.box('foot', (13, 9.2, 3.6), (14.4, 12.6, 12.4), WOOD)
    p.box('sheet', (3, 11, 4.4), (13, 12.6, 11.6), WHITE)
    p.box('blanket', (6.4, 11.2, 4), (13.1, 13.2, 12), CLOTH)
    p.box('pillow', (3.2, 12.4, 5.6), (6, 14, 10.4), WHITE)
    p.box('cord', (7.8, 22, 7.8), (8.2, 28, 8.2), DARK, sides='n s w e')
    p.box('shade', (5.5, 20, 5.5), (10.5, 22.4, 10.5), COPPER)
    p.box('bulb', (7, 18.8, 7), (9, 20.2, 9), LIGHT, shade=False)
    p.box('moon', (12.6, 20.5, 12), (14.6, 25.5, 13.5), LIGHT, shade=False)
    p.box('moon2', (10.8, 24, 12.2), (13, 26, 13.3), LIGHT, shade=False)
    dots = {'w': (222, 232, 250, 255)}
    p.mark('blanket', 'u', 0, 0, '.......\n.w...w.\n...w...\n.......\nw...w..\n..w...w\n.......', dots)
    return p


@prop
def dream_lighthouse():
    # a tower on a rock, its light goes out over the glass on both sides
    p = Prop('dream_lighthouse')
    _disc(p, 'sea', SEA_, 6, 8, 9.0, 3.5)
    p.box('rock', (2, 8, 3), (14, 10.4, 13), ROCK)
    p.box('rock2', (4, 10.4, 4), (12, 12, 12), ROCK)
    p.box('tower', (5.5, 12, 5.5), (10.5, 17, 10.5), WHITE)
    p.box('tower2', (6, 17, 6), (10, 21.4, 10), WHITE)
    p.box('gallery', (4.8, 21.4, 4.8), (11.2, 22.4, 11.2), DARK)
    p.box('lamp', (6.4, 22.4, 6.4), (9.6, 25, 9.6), LIGHT, shade=False)
    p.box('cap', (5.6, 25, 5.6), (10.4, 26.2, 10.4), RED)
    p.box('knob', (7.2, 26.2, 7.2), (8.8, 27.6, 8.8), RED)
    p.box('beam', (-1.6, 22.8, 7), (6.4, 24.6, 9), BEAM, shade=False, sides='n s u d')
    p.box('beam2', (9.6, 22.8, 7), (17.6, 24.6, 9), BEAM, shade=False, sides='n s u d', like='beam')
    red = {'r': (196, 66, 56, 255), 'R': (160, 44, 46, 255), 'y': (255, 220, 130, 255), 'k': (40, 48, 66, 255)}
    for s in 'nswe':
        p.mark('tower', s, 0, 0, '.....\n.....\nrrrrR\nrrrrR\n.....', red); p.mark('tower2', s, 0, 0, 'rrrR\n....\n.ky.\n....', red)
    return p


@prop
def dream_cat():
    # a window at night, and on its sill a cat that looks out
    p = Prop('dream_cat')
    p.box('sill', (-1, 8, 4), (17, 10, 13), WOOD)
    p.box('pane', (1, 10, 10), (15, 24, 10.6), NAVY)
    p.both('jamb', (-0.5, 10, 9), (1.5, 24, 11.6), WHITE)
    p.box('lintel', (-1, 24, 8.6), (17, 26, 12), WHITE)
    p.box('cross', (7.4, 10, 9.4), (8.6, 24, 11.2), WHITE)
    p.box('bar', (1.5, 16.6, 9.4), (14.5, 17.8, 11.2), WHITE)
    p.box('cat', (9.2, 10, 5.4), (13, 14.8, 8.8), DARK)
    p.box('cat_head', (9.6, 14.2, 5), (12.8, 17.2, 8), DARK)
    p.box('ear', (9.7, 17.2, 6), (10.7, 18.4, 7), DARK); p.box('ear2', (11.7, 17.2, 6), (12.7, 18.4, 7), DARK, like='ear')
    p.box('tail', (8.0, 4.6, 5.2), (9.0, 11, 6.2), DARK)
    p.box('pot', (3, 10, 5.6), (6.4, 13, 9), COPPER)
    p.box('stalk', (4.4, 13, 7), (5, 16.4, 7.6), LEAF, sides='n s w e')
    p.box('bloom', (3.6, 16, 6.2), (5.8, 17.8, 8.4), RED)
    p.box('leaf', (3, 13.6, 6.6), (6.6, 14.4, 8), LEAF)
    stars = {'w': (240, 246, 255, 255), 's': (150, 178, 226, 255), 'm': (255, 238, 180, 255)}
    for s in 'ns':
        p.mark('pane', s, 0, 0, '..............\n..s......mm...\n.........m....\n....w....mm...\n..............\n.s........s...\n..............\n..............\n..w.........w.\n......s.......', stars)
    p.mark('cat_head', 'n', 0, 0, '...\ng.g\n.p.', {'g': (240, 214, 90, 255), 'p': (214, 130, 134, 255)})
    return p


@prop
def dream_train():
    # a night train on a bank: the engine, one carriage that is lit, smoke
    p = Prop('dream_train')
    _disc(p, 'bank', MEADOW, 6, 8.4, 9.0, 3.5)
    p.box('bed', (-1, 8.4, 5), (17, 9.4, 11), ROCK)
    p.box('rail', (-1, 9.4, 5.8), (17, 10, 6.4), IRON); p.box('rail2', (-1, 9.4, 9.6), (17, 10, 10.2), IRON, like='rail')
    p.box('boiler', (0, 11.6, 6.4), (5.4, 15.4, 9.6), DARK)
    p.box('cab', (5, 11, 5.8), (8, 17.4, 10.2), RED)
    p.box('cab_roof', (4.6, 17.4, 5.4), (8.4, 18.4, 10.6), DARK)
    p.box('stack', (0.8, 15.4, 7), (2.8, 18.6, 9), DARK)
    p.box('buffer', (-0.6, 10.4, 6), (0.6, 11.8, 10), RED)
    for i, x in enumerate((0.6, 3.2, 5.8)):
        p.box('wheel%d' % i, (x, 10, 5.6), (x + 1.8, 11.8, 10.4), IRON, like='wheel0' if i else None)
    p.box('coach', (9, 11, 5.8), (17, 16.6, 10.2), CLOTH)
    p.box('coach_roof', (8.7, 16.6, 5.4), (17.3, 17.6, 10.6), DARK)
    for i, x in enumerate((10, 14)):
        p.box('coach_wheel%d' % i, (x, 10, 5.6), (x + 1.8, 11.4, 10.4), IRON, like='coach_wheel0' if i else None)
    p.box('eye', (-0.6, 13, 7.2), (0.1, 14.6, 8.8), LIGHT, shade=False)
    p.box('smoke', (1.4, 19.4, 6.6), (4.6, 22, 9.4), SMOKE)
    p.box('smoke2', (4, 21.6, 6.2), (8.6, 24.8, 9.8), SMOKE)
    p.box('smoke3', (8.4, 23.8, 6.6), (13.4, 27, 10), SMOKE)
    lit = {'y': (255, 218, 126, 255), 'Y': (255, 246, 206, 255), 'g': (226, 186, 100, 255)}
    for s in 'ns':
        p.mark('coach', s, 0, 0, '........\n.Yy.yY..\n.yy.yy.y\n........\ngggggggg', lit); p.mark('cab', s, 0, 0, '...\n...\nyY.\nyy.', lit)
    return p


@prop
def dream_mountain():
    # a mountain that is all snow, a tent at its foot with somebody's light in it
    p = Prop('dream_mountain')
    _disc(p, 'snow', SNOW, 6, 8.4, 9.0, 3.5)
    p.box('foot', (1, 8.4, 4), (12, 13, 15), ROCK)
    p.box('slope', (2.6, 13, 5.6), (10.6, 18, 13.4), ROCK)
    p.box('high', (4, 18, 7), (9.2, 22.6, 12), ROCK)
    p.box('top', (5.2, 22.6, 8), (8, 25.6, 10.8), SNOW)
    p.box('shoulder', (11, 8.4, 8), (15.4, 10.8, 14), SNOW)
    p.box('tent', (10, 8.4, 1), (15, 10.4, 5), COPPER)
    p.box('tent2', (10.6, 10.4, 1.9), (14.4, 12, 4.1), COPPER)
    for i, (x, y, z) in enumerate(((1, 20, 3), (13, 18, 4), (14, 23, 9), (3, 25, 5), (0, 14.6, 12), (12, 14, 14.6), (9, 21, 2), (10.6, 26, 13))):
        p.box('flake%d' % i, (x, y, z), (x + 0.7, y + 0.7, z + 0.7), SNOW, shade=False, like='flake0' if i else None)

    def snowed(t):
        # every step is white on top, and it hangs over the edge
        if t.part in ('foot', 'slope', 'high'):
            if t.side == 'u':
                return (236, 241, 250, 255)
            if t.side in 'nswe' and t.fy < 1 + (t.fx * 5 + len(t.part) + 'nswe'.index(t.side)) % 3:
                return (216, 226, 241, 255) if t.fy else (236, 241, 250, 255)
        return None
    p.over(snowed)
    p.mark('tent', 'n', 0, 0, '.....\n.yYy.', {'y': (255, 206, 104, 255), 'Y': (255, 244, 200, 255)})
    p.mark('tent', 'w', 0, 0, '....\n.yy.', {'y': (255, 206, 104, 255)})
    return p


@prop
def dream_hers():
    # the ferrywoman's: a boat, and in it two under one umbrella, blue with white spots
    p = Prop('dream_hers')
    _disc(p, 'water', SEA_, 7, 10, 9.0, 3.5)
    _hull(p, COPPER, PAPER, 9.4, 5.6)
    p.box('she', (4.4, 11, 6.4), (7, 15.4, 9.6), PLUM)
    p.box('she_head', (4.6, 15.4, 6.9), (6.8, 17.6, 9.1), SKIN)
    p.box('she_hair', (4.3, 16.6, 6.6), (6.4, 18.2, 9.4), OLD_WOOD)
    p.box('he', (9, 11, 6.4), (11.6, 15.6, 9.6), DARK)
    p.box('he_head', (9.2, 15.6, 6.9), (11.4, 17.8, 9.1), SKIN)
    p.box('he_cap', (9, 17.4, 6.6), (11.8, 18.4, 9.4), IRON)
    p.box('stick', (7.7, 12, 7.7), (8.3, 22, 8.3), WOOD, sides='n s w e')
    p.box('brim', (1, 21, 1), (15, 22.6, 15), CLOTH)
    p.box('canopy', (3, 22.6, 3), (13, 24.4, 13), CLOTH)
    p.box('canopy2', (5.4, 24.4, 5.4), (10.6, 25.6, 10.6), CLOTH)
    p.box('tip', (7.5, 25.6, 7.5), (8.5, 27.4, 8.5), WOOD)
    p.box('oar', (12.4, 12, 11), (13, 12.6, 16.4), WOOD)
    dot = {'w': (240, 244, 252, 255)}
    p.mark('brim', 'u', 0, 0, '..w....w....w.\n..............\nw.............\n.............w\n..............\n..............\nw.............\n.............w\n..............\n..............\nw............w\n..............\n..............\n...w....w...w.', dot)
    p.mark('canopy', 'u', 0, 0, '..........\n.w......w.\n..........\n..........\n..........\n..........\n..........\n..........\n.w......w.\n..........', dot)
    for s in 'nswe':
        p.mark('brim', s, 0, 0, '.w...w...w...w', dot); p.mark('canopy', s, 0, 0, '..w....w..', dot)
    ripple = {'w': (232, 250, 246, 255)}
    p.mark('water', 'u', 0, 0, '..................\n.....www..........\n..................\n.............ww...\n..................\n..................\n..................\n..ww..............\n.........www......', ripple)
    return p


# ------------------------------------------------------------------ anchors
def _rusty(t):
    # rust sits low and in the corners, in patches a few texels wide; round it the iron stays dark
    import skin
    n = skin._hash(int(t.x // 2) + 31, int(t.y // 2) * 7 + int(t.z // 2), 5)
    if n > 0.80 or t.y < 2.0 and n > 0.55:
        return (126, 70, 46, 255) if n > 0.66 else (104, 56, 40, 255)
    return None


@prop
def anchor():
    p = Prop('anchor')
    p.box('shank', (6.8, 1, 6.8), (9.2, 14, 9.2), RUST)
    p.box('crown', (4, -0.4, 6.6), (12, 2.6, 9.4), RUST)
    p.both('arm', (0.6, 0.6, 6.6), (4.2, 4.2, 9.4), RUST)
    p.both('palm', (-1.4, 3.4, 5.6), (1.8, 7.4, 10.4), RUST)
    p.box('stock', (7.1, 10.6, 0), (8.9, 12.4, 16), OLD_WOOD)
    p.box('band', (6.8, 10.3, 3), (9.2, 12.7, 4.6), RUST); p.box('band2', (6.8, 10.3, 11.4), (9.2, 12.7, 13), RUST, like='band')
    p.box('ring', (5.4, 14, 7.5), (6.6, 17, 8.5), IRON); p.box('ring2', (9.4, 14, 7.5), (10.6, 17, 8.5), IRON, like='ring')
    p.box('ring_top', (5.4, 16.4, 7.4), (10.6, 17.6, 8.6), IRON)
    p.over(_rusty, ['shank', 'crown', 'arm', 'palm'])
    return p


@prop
def anchor_lies():
    p = Prop('anchor_lies')
    p.box('shank', (6.8, 1.2, -2), (9.2, 3.6, 13), RUST)
    p.box('crown', (4, 0.8, 12.4), (12, 3.8, 15.4), RUST)
    p.both('arm', (0.6, 0.8, 10.4), (4.2, 3.8, 14.2), RUST)
    p.both('palm', (-1.6, 0.4, 6.6), (1.8, 4.6, 11), RUST)
    p.box('stock', (7.1, -1.6, 0.6), (8.9, 14, 2.4), OLD_WOOD)
    p.box('band', (6.8, 9.6, 0.3), (9.2, 11.2, 2.7), RUST)
    p.box('ring', (5.4, 1.9, -5), (6.6, 2.9, -2), IRON); p.box('ring2', (9.4, 1.9, -5), (10.6, 2.9, -2), IRON, like='ring')
    p.box('ring_top', (5.4, 1.8, -5.6), (10.6, 3.0, -4.4), IRON)
    p.over(_rusty, ['shank', 'crown', 'arm', 'palm'])
    return p


# ------------------------------------------------------------------ the book of the office
@prop
def ledger():
    p = Prop('ledger')
    p.box('foot', (3, 0, 3), (13, 1.6, 13), WOOD)
    p.box('foot2', (4.6, 1.6, 4.6), (11.4, 3, 11.4), WOOD)
    p.box('post', (6.4, 3, 6.4), (9.6, 11, 9.6), WOOD)
    p.box('neck', (5.4, 10, 5.4), (10.6, 12, 10.6), BRASS)
    t = ('x', -22.5, (8, 12, 8))
    p.box('desk', (-1, 11.4, 1.6), (17, 13, 14.4), WOOD, turn=t)
    p.box('lip', (-1, 13, 1.6), (17, 14, 2.6), WOOD, turn=t)
    p.box('cover', (0, 13, 2.8), (16, 13.8, 13.8), PLUM, turn=t)
    p.box('leaf', (0.6, 13.8, 3.2), (7.8, 15, 13.4), PAPER, turn=t)
    p.box('leaf2', (8.2, 13.8, 3.2), (15.4, 15, 13.4), PAPER, turn=t)
    p.box('spine', (7.6, 13.8, 3.2), (8.4, 14.6, 13.4), PAPER, turn=t)
    p.box('ribbon', (7.7, 14.9, 1.2), (8.3, 15.1, 9), RED, turn=t)
    ink = {'i': (96, 70, 56, 255), 'n': (150, 60, 48, 255), 'x': (120, 92, 70, 255)}
    # one reads it from the front: rows of ink, and on the right page a line that is not there any more
    p.mark('leaf', 'u', 0, 0, '.......\n.n.iii.\n.......\n.n.ii..\n.......\n.n.iii.\n.......\n.n.i...\n.......\n.......', ink)
    p.mark('leaf2', 'u', 0, 0, '.......\n.nxxxx.\n.......\n.n.iii.\n.......\n.n.ii..\n.......\n.n.iii.\n.......\n.......', ink)
    return p


# ------------------------------------------------------------------ the telephone
def _phone(pose):
    p = Prop('phone' + ('', '_1', '_2', '_lifted')[pose])
    p.box('foot', (4, 0, 7), (12, 1, 9), WOOD); p.box('foot2', (7, 0.02, 4), (9, 1.02, 12), WOOD)
    p.box('post', (7, 1, 7), (9, 10, 9), WOOD)
    p.box('collar', (6, 8.6, 6), (10, 10, 10), WOOD)
    p.box('top', (1, 10, 3), (15, 11.6, 13), WOOD); p.box('top2', (3, 10.01, 1), (13, 11.61, 15), WOOD)
    p.box('lace', (3.4, 11.6, 3.4), (12.6, 12, 12.6), WHITE)
    p.box('body', (4, 12, 4.6), (12, 14.4, 11.6), BAKELITE)
    p.box('back', (4.8, 14.4, 7.2), (11.2, 16.4, 11.4), BAKELITE)
    p.box('dial', (6, 14.4, 4.9), (10, 15.2, 7.3), BRASS)
    p.box('fork', (4.6, 16.4, 8.4), (6, 17.8, 10.2), BRASS); p.box('fork2', (10, 16.4, 8.4), (11.4, 17.8, 10.2), BRASS, like='fork')
    p.box('cord', (12, 12.4, 9), (12.8, 13, 13.4), DARK); p.box('cord2', (12, 4, 13), (12.6, 13, 13.6), DARK)
    if pose < 3:
        dx, dy = ((0, 0), (-0.7, 1.1), (0.7, 0.6))[pose]
        p.box('bar', (4 + dx, 17.4 + dy, 8.3), (12 + dx, 19 + dy, 10.3), BAKELITE)
        p.box('ear', (2.6 + dx, 15.8 + dy, 7.9), (5.4 + dx, 18.6 + dy, 10.7), BAKELITE); p.box('mouth', (10.6 + dx, 15.8 + dy, 7.9), (13.4 + dx, 18.6 + dy, 10.7), BAKELITE, like='ear')
    p.mark('dial', 'u', 0, 0, 'k.kk\n.kk.', {'k': (74, 48, 20, 255)})
    p.mark('body', 'n', 0, 0, '........\n..wwww..', {'w': (236, 226, 204, 255)})
    return p


@prop
def phone(): return _phone(0)
@prop
def phone_1(): return _phone(1)
@prop
def phone_2(): return _phone(2)
@prop
def phone_lifted(): return _phone(3)


# ------------------------------------------------------------------ the pearl table
NACRE = Stuff('8a86a8', 'b0a8c6', 'd2c8de', 'ece2ec', 'fbf6f4', 'ffffff', base=0.70, step=0.13)
VALVE = Stuff('54405e', '765a76', '9c7a8a', 'c29ea0', 'dfc0b8', 'f4dfd2', base=0.60, step=0.115)


@prop
def pearl_table():
    """A shell that stands open on a foot of shellstone: the under valve is a bowl, the upper one leans back behind it like the back of a chair; what one lays in it lies in the hollow of a hand."""
    p = Prop('pearl_table')
    p.box('foot', (3, 0, 3), (13, 2, 13), SHELL).box('foot2', (5, 2, 5), (11, 3, 11), SHELL)
    p.box('stem', (6, 3, 6), (10, 8, 10), SHELL).box('collar', (5, 7, 5), (11, 8, 11), BRASS)
    p.box('bowl', (3, 8, 3), (13, 10, 13), VALVE).box('floor', (2, 10, 2), (14, 11, 14), NACRE, sides='u')
    p.box('front', (1, 10, 1), (15, 12, 2), VALVE).box('back', (1, 10, 14), (15, 12, 15), VALVE, like='front')
    p.both('side', (1, 10, 2), (2, 12, 14), VALVE)
    p.box('under', (1, 9.99, 1), (15, 10, 15), VALVE, sides='d')
    t = ('x', -22.5, (8, 11, 14))
    p.box('up', (3, 11, 14), (13, 25, 15), VALVE, turn=t).both('up_e', (1, 13, 14), (3, 22, 15), VALVE, turn=t).box('crest', (5, 25, 14), (11, 26, 15), VALVE, turn=t)

    def ribs(q):
        # the ribs of a scallop spread from the hinge; inside it is nacre
        if q.part in ('up', 'up_e', 'crest') and q.side in 'ns':
            groove = q.i in {10: (1, 3, 6, 8), 6: (1, 4), 2: (1,)}[q.w]
            edge = q.part == 'crest' or q.part == 'up_e' and q.j == 0
            if q.side == 'n' and not edge:
                return NACRE.tone(-1 if groove else 1 if q.j < 2 and q.part == 'up' else 0)
            return [-1 if groove else 1]
        if q.part in ('front', 'side') and q.side in 'nswe':
            return [-1 if q.i % 3 == 2 else 1 if q.j == 0 else 0]
        if q.part == 'stem' and q.side in 'nswe':
            return [-1 if q.i in (1, 3) else 0]
        return None
    p.over(ribs)
    # three dents along the front edge, for the pearls it takes
    p.mark('floor', 'u', 2, 0, 'kk.kk.kk', {'k': (150, 140, 176, 255)})
    return p
