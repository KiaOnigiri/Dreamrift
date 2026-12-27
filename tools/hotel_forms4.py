"""The hotel, told as in hotel_forms.py, which runs this file: what a guest puts on, the livery of the staff, the quilt over somebody asleep and the card on a door."""
from hotel_form import *
from skin import _hash
from hotel_forms2 import GOLD, BLACK, RED, LIVERY, STARCH, FACE, HIDE
from hotel_forms3 import fringe

TERRY = T('a8a0a8', 'c8c2c4', 'e4e0dc', 'f8f5ee')
WINE = T('4a121e', '6e1f2c', '92303e', 'b24a56')


def worn(name, w, h, *has):
    """Something for a body to put on: every limb is there, whether there is anything on it or not."""
    m = Model(name, w, h)
    for n, at in (('head', (0, 0, 0)), ('hat', (0, 0, 0)), ('body', (0, 0, 0)), ('right_arm', (-5, 2, 0)), ('left_arm', (5, 2, 0)), ('right_leg', (-1.9, 12, 0)), ('left_leg', (1.9, 12, 0))):
        m.part(n, None, at)
    return m


def limbs(m, limb, name, at, size, grow, less=0.02):
    """The same on both sides; on the left it is mirrored, and lies a hair closer, for they stand side by side."""
    x, y, z = at; w, h, d = size
    m.box('right_' + limb, name, at, size, grow=grow)
    m.box('left_' + limb, name + '_', (-x - w, y, z), size, grow=round(grow - (less if limb == 'leg' else 0), 3), like=name, mirror=True)


open_ = lambda t: 'clear' if not side(t) else None

# ================================================================== the robe: it hangs to the knee, and its skirts go with the legs
m = worn('robe', 64, 64)
m.box('body', 'robe', (-4, 0, -2), (8, 12, 4), grow=0.42)
m.box('body', 'collar', (-4, -1, -2), (8, 3, 4), grow=0.72)
m.box('body', 'belt', (-4, 9, -2), (8, 2, 4), grow=0.66)
m.part('tie', 'body', (0, 9, -2.4))
m.box('tie', 'knot', (-1, 0, -1), (3, 2, 1)); m.box('tie', 'end', (0, 2, -1), (2, 5, 1))
limbs(m, 'arm', 'arm', (-3, -2, -2), (4, 11, 4), 0.46)
limbs(m, 'arm', 'cuff', (-3, 7, -2), (4, 2, 4), 0.72)
limbs(m, 'leg', 'skirt', (-2, -1, -2), (4, 9, 4), 0.52)


@m.body
def _(f, g, v):
    for n in ('robe', 'arm', 'skirt'):
        f.over(patches(n, TERRY, 2, 2, 2, up=0.16, down=0.14, edge=0), [n]); f.over(open_, [n])
    for n in ('collar', 'belt', 'cuff', 'knot', 'end'):
        f.over(patches(n, WINE, 2, 2, 1, up=0.12, down=0.14, edge=1, foot=-1), [n])
    f.over(open_, ['collar', 'belt', 'cuff'])
    # a shawl collar that runs down to the belt; on the breast the bell of the house
    f.over(card(('........', '........', '.r....r.', '.r....r.', '..r..r..', '..rrrr..', '...rr...', '...rr...', '...rr...'), {'r': WINE[2]}), ['robe']); f.over(card(('.y.', 'yyy'), {'y': GOLD[2]}, 'front', 5, 4), ['robe'])
    f.over(lambda t: 'clear' if t.face == 'front' and 2 <= t.fx <= 5 and t.fy < 2 else None, ['collar'])
    f.over(lambda t: WINE[2 if t.fx % 3 else 1] if side(t) and t.fy == 8 else None, ['skirt'])


# ================================================================== the slippers: a sole, a cap over the toes, the heel bare
m = worn('slippers', 32, 32)
limbs(m, 'leg', 'sole', (-2, 11, -3.4), (4, 1, 6), 0.22)
limbs(m, 'leg', 'toe', (-2, 9, -3.4), (4, 2, 4), 0.30)


@m.body
def _(f, g, v):
    f.over(lambda t: WINE[0] if t.face == 'top' else HIDE[2 if side(t) and t.fx % 4 else 1], ['sole'])
    f.over(patches('toe', TERRY, 2, 2, 1, up=0.15, down=0.15), ['toe'])
    f.over(lambda t: 'clear' if t.face in ('back', 'bottom') else WINE[2] if t.face == 'top' and t.fy == 3 or t.face == 'left' and t.fx == 3 or t.face == 'right' and t.fx == 0 else GOLD[3 if t.fx == 1 else 2] if t.face == 'top' and t.fy == 1 and t.fx in (1, 2) else None, ['toe'])


# ================================================================== the livery: a cap with a peak and a badge
m = worn('livery_cap', 64, 32)
m.box('head', 'band', (-4, -9, -4), (8, 3, 8), grow=0.62)
m.box('head', 'crown', (-5, -11, -5), (10, 2, 10), grow=0.30)
m.part('peak', 'head', (0, -6.7, -4.4), (20, 0, 0))
m.box('peak', 'peak', (-4, 0, -3), (8, 1, 3))


@m.body
def _(f, g, v):
    f.over(patches('crown', RED, 2, 2, 2, up=0.12, down=0.14), ['crown']); f.over(lambda t: GOLD[3 if t.fx % 5 else 2] if side(t) and t.fy == 1 else None, ['crown'])
    f.over(lambda t: (GOLD[2 if t.fx % 4 else 3] if t.fy == 2 else BLACK[2 if t.fy == 0 else 1]) if side(t) else 'clear' if t.face == 'bottom' else BLACK[1], ['band'])
    f.over(card(('GY', 'gG'), {'G': GOLD[3], 'Y': GOLD[4], 'g': GOLD[1]}, 'front', 4, 0), ['crown'])
    f.over(lambda t: BLACK[3 if t.face == 'top' and t.fy == 2 else 2 if t.face == 'top' else 1], ['peak'])


# ------------------------------------------------------------------ the coat: two rows of buttons, epaulettes, cuffs with braid, and tails that go with the legs
m = worn('livery_coat', 64, 64)
m.box('body', 'coat', (-4, 0, -2), (8, 12, 4), grow=0.44)
m.box('body', 'collar', (-3, -1, -2), (6, 2, 4), grow=0.60)
m.box('body', 'belt', (-4, 10, -2), (8, 2, 4), grow=0.66)
for n, x in (('right', -2), ('left', 2)):
    m.part(n + '_tail', 'body', (x, 12, 2.2))
    m.box(n + '_tail', 'tail' + ('' if x < 0 else '_'), (-2, 0, -0.5), (4, 9, 1), **({} if x < 0 else {'like': 'tail', 'mirror': True}))
limbs(m, 'arm', 'arm', (-3, -2, -2), (4, 11, 4), 0.48)
limbs(m, 'arm', 'cuff', (-3, 6, -2), (4, 2, 4), 0.74)
limbs(m, 'arm', 'epaulette', (-4, -3, -3), (5, 2, 6), 0.0)


@m.body
def _(f, g, v):
    f.over(folds('jacket', RED, 1, dark=0.16, pale=0.14, long=8), ['coat']); f.over(folds('sleeve', RED, 1, dark=0.14, pale=0.14, long=5), ['arm']); f.over(folds('tail', RED, 1, dark=0.2, pale=0.1, long=8, foot=0, edge=0), ['tail'])
    f.over(card(('...kk...', '...kk...', '.G.rr.G.', '...rr...', '.G.rr.G.', '...rr...', '.G.rr.G.', '...rr...', '..Grr...', '...rr...', '...rr...', '...rr...'), {'k': BLACK[2], 'G': GOLD[3], 'r': RED[0]}), ['coat'])
    f.over(lambda t: GOLD[2] if t.fy == 0 else RED[1], ['collar']); f.over(open_, ['coat', 'collar', 'belt', 'cuff']); f.over(lambda t: 'clear' if t.face == 'bottom' else None, ['arm'])
    f.over(lambda t: HIDE[1 if t.fy == 0 else 0] if side(t) else None, ['belt']); f.over(lambda t: GOLD[3 if t.fx == 3 else 1] if t.face == 'front' and t.fx in (3, 4) else None, ['belt'])
    f.over(lambda t: GOLD[2 if t.fx % 3 else 3] if side(t) and t.fy == 0 else RED[1] if side(t) else None, ['cuff'])
    f.over(lambda t: RED[0] if t.face == 'front' else GOLD[2] if side(t) and t.fy == 8 else GOLD[3] if t.face == 'back' and (t.fx, t.fy) == (1, 1) else None, ['tail'])
    f.over(fringe, ['epaulette'])


# ------------------------------------------------------------------ the trousers: a stripe down the outside of each leg. They lie closer than the coat, which falls over their waist
m = worn('livery_trousers', 32, 32)
m.box('body', 'waist', (-4, 8, -2), (8, 4, 4), grow=0.30)
limbs(m, 'leg', 'leg', (-2, 0, -2), (4, 11, 4), 0.28)


@m.body
def _(f, g, v):
    f.over(folds('waist', LIVERY, 1, dark=0.15, pale=0.12, long=5), ['waist']); f.over(folds('leg', LIVERY, 1, dark=0.12, pale=0.14, long=6, foot=0, edge=0), ['leg'])
    f.over(lambda t: GOLD[1 if t.fx % 4 else 2] if t.fy == 0 else None, ['waist']); f.over(lambda t: GOLD[2 if t.fy % 5 else 3] if t.face == 'right' and t.fx == 1 else LIVERY[3] if t.fy == 10 and side(t) else None, ['leg']); f.over(open_, ['waist', 'leg'])


# ------------------------------------------------------------------ the shoes: black, under white spats with a button
m = worn('livery_shoes', 32, 32)
limbs(m, 'leg', 'shoe', (-2, 10, -3), (4, 2, 6), 0.34)
limbs(m, 'leg', 'spat', (-2, 8, -2), (4, 3, 4), 0.52)


@m.body
def _(f, g, v):
    f.over(lambda t: BLACK[3 if t.face == 'top' or side(t) and t.fy == 0 else 1], ['shoe']); f.over(lambda t: STARCH[1] if t.face == 'top' and (t.fx, t.fy) == (1, 4) else None, ['shoe'])
    f.over(patches('spat', STARCH, 2, 2, 2, up=0.1, down=0.1, foot=-1), ['spat']); f.over(lambda t: BLACK[2] if t.face == 'right' and t.fx == 1 and t.fy in (0, 2) else None, ['spat']); f.over(open_, ['spat'])


# ================================================================== the quilt over somebody who sleeps. It takes the colour of the bed in the game: here it is only light and shade
QUILT = T('9a9aa2', 'bcbcc2', 'dadade', 'f2f2f4')
m = Model('cover', 128, 64)
m.part('cover')
m.box('cover', 'quilt', (-7.5, -3, 0), (15, 3, 22))
m.box('cover', 'heap', (-5, -5, 1), (10, 2, 19))
m.box('cover', 'feet', (-3, -6, 15), (6, 1, 4))
m.part('sheet')
m.box('sheet', 'fold', (-7.5, -4, -2), (15, 4, 2))
m.box('sheet', 'fold_b', (-5, -5, -1), (10, 1, 2))


@m.body
def _(f, g, v):
    for n in ('quilt', 'heap', 'feet'):
        f.over(patches(n, QUILT, 2, 3, 3, up=0.16, down=0.12, edge=0, foot=-1), [n])
    # quilted in squares of six
    f.over(lambda t: QUILT[1] if t.face == 'top' and (int(t.lx + 60) % 6 == 0 or int(t.lz) % 6 == 5) else None, ['quilt', 'heap'])
    f.over(patches('fold', TERRY, 2, 3, 2, up=0.16, down=0.1, foot=-1), ['fold', 'fold_b'])


# ================================================================== the card on a door: the moon on red begs for quiet, the broom on green for a tidy room. The side that hangs outward is the front
GREEN = T('12301e', '1e4a2e', '2f6a42', '4a8c5c')
m = Model('sign', 32, 16)
m.variants = 2
m.part('card')
m.box('card', 'card', (-2.5, 2, -0.5), (5, 8, 1), grow=-0.05)
m.part('cord')
m.box('cord', 'cord', (-1.5, 0, 0), (3, 2, 0))


@m.body
def _(f, g, v):
    moon, broom = ('GrrrG', 'r.G.r', 'rG..r', 'rG..r', 'rGG.r', 'r.GGr', 'r...r', 'GrrrG'), ('GgggG', 'g.h.g', 'g.h.g', 'g.h.g', 'gGGGg', 'gGGGg', 'gG.Gg', 'GgggG')
    ink = {'G': GOLD[3], 'r': RED[1], 'g': GREEN[1], 'h': rgb('b98a5a')}
    for face, quiet in (('front', v == 0), ('back', v == 1)):
        f.over(lambda t, face=face, quiet=quiet: (RED if quiet else GREEN)[2] if t.face == face else None, ['card']); f.over(card(moon if quiet else broom, ink, face), ['card'])
    f.over(lambda t: GOLD[1] if t.face not in ('front', 'back') else None, ['card'])
    f.over(lambda t: 'clear' if t.face != 'front' or (t.fx, t.fy) == (1, 1) or (t.fx, t.fy) in ((0, 0), (2, 0)) else WINE[2], ['cord'])
