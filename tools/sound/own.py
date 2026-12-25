"""A number of one's own. It is the same house, but nothing in it is anybody else's: the lock is heavier and better oiled than those of the corridor, and what answers in it is the first
line of the lullaby, very low; the leaf opens on a breath of warm air instead of a cold one. When it is over the clock is not wound down: a hand lies in one's back, politely, and the door is shut."""
from .hotel import *

def tumblers(name, k, gap, f=1100, db=-27):
    """The pins of a heavy lock fall one after another, each a little lower than the last."""
    return mix(*[(latch((name, j), f * 0.93 ** j, db + 0.8 * j), gap * j * (1 + 0.15 * (j % 2))) for j in range(k)])
def hearth(name, d, db):
    """What a warm room breathes out when one opens it."""
    return mix((lev(paint(d, lambda t, f: (hum(f, 210, 1.0) + 0.4 * hum(f, 560, 0.8)) * np.interp(t, [0, d * 0.35, d], [0, 1, 0]) ** 1.3, (name, 'warm')), db), 0), (lev(fire((name, 'far'), d, 7, 0.5, 0.06) * swell(d, d * 0.3, d * 0.5), db - 9), 0))

@sound('own_gives', 3, THING, fade=0.8)
def _(n, i):
    """The key goes in, five pins fall, and then the whole door gives: it has been waiting."""
    return halo(mix((lev(brass(n, 2100 + 90 * i, 0.10, 0.8), -31), 0), (tumblers(n, 5, 0.055, 1240 + 40 * i, -30), 0.10), (lev(knock((n, 'bolt'), 176, 0.5, 0.16, 'wood', 1.0), -21), 0.46), (lev(brass((n, 'bolt'), 640, 0.22, 0.6), -29), 0.47),
        *[(lev(bell(hz(q), 2.6, 'bowl', 2.2, 0.5, 0.004, 0.0012, (n, k)), -29 - k), 0.56 + 0.16 * k) for k, q in enumerate((('A3', 'C4', 'E4'), ('A3', 'E4', 'C4'), ('E3', 'A3', 'C4'))[i])], (hearth(n, 1.6, -30), 0.5)), 0.24, 'room', 1.6)
@sound('own_stuck', 3, SMALL)
def _(n, i): return inside(mix((lev(brass(n, 1900 + 70 * i, 0.09, 0.8), -29), 0), (latch(n, 980 - 40 * i, -27), 0.09), (latch((n, 2), 930 - 40 * i, -28), 0.21), (lev(creak(n, 0.16, 70, 58, ((900, 11), (1900, 11)), 0.3), -34), 0.12)), 'room', 0.18)
@sound('own_opens', 3, THING - 1, fade=0.5)
def _(n, i):
    """A heavy leaf on good hinges, and warm air."""
    return inside(mix((latch(n, 1180, -29), 0), (lev(creak(n, 0.55, 14 + 2 * i, 25, ((210, 9), (480, 10), (1050, 9)), 0.3), -31), 0.06), (lev(whoosh(n, 1.0, 150, 380, 0.4, 0.9, 0.1), -24), 0.05), (hearth(n, 1.7, -25), 0.12)), 'room', 0.24)
@sound('own_shuts', 3, THING, fade=0.3)
def _(n, i): return inside(mix((lev(whoosh(n, 0.34, 330, 170, 0.7, 0.8), -29), 0), (leaf(n, 104 + 5 * i, -20, 0.35), 0.27), (latch(n, 1050, -26), 0.33), (lev(brass(n, 1300, 0.12, 0.6), -33), 0.34)), 'room', 0.24)
@sound('own_settles', 2, THING, fade=0.7)
def _(n, i):
    """At dawn the second screw turns home by itself; the wood takes hold of the brass, and there is a clear note from it for the first time."""
    return halo(mix(*[(lev(creak((n, k), 0.17, 60 + 12 * k, 90 + 12 * k, ((760, 12), (1720, 12), (3100, 11)), 0.2), -31 + k), 0.23 * k) for k in range(3)], (lev(knock(n, 330, 0.5, 0.09, 'wood', 0.9), -25), 0.70), (lev(bell(hz(('E5', 'A5')[i]), 2.6, 'chime', 1.9, 0.6, 0.001, 0.0012, n), -25), 0.71), (lev(bell(hz(('A5', 'E6')[i]), 2.2, 'celesta', 1.5, 0.6, name=(n, 2)), -31), 0.85)), 0.26, 'room', 1.4)
@sound('own_hangs', 3, SMALL)
def _(n, i): return inside(mix(*[(mix((lev(brass((n, k), 1250 + 60 * i, 0.16 / (k + 1), 0.8), -26 - 4 * k), 0), (lev(knock((n, k), 470, 0.4, 0.05, 'wood', 0.7), -27 - 4 * k), 0)), t) for k, t in enumerate((0, 0.15, 0.25, 0.31))]), 'room', 0.2)
@sound('own_furniture', 3, THING - 2, fade=0.5)
def _(n, i):
    """Behind a wall two people who know their trade move a wardrobe: a run over the boards, a halt, and it is set down."""
    d = 2.6; run = lambda k, t: lev(paint(t, lambda s, f: (hum(f, 130, 0.9) + 0.5 * hum(f, 420, 0.9)) * np.interp(s, [0, 0.08, t - 0.1, t], [0, 1, 0.9, 0]), (n, 'run', k), 512) * (0.6 + 0.4 * wander(t, 0.05, (n, k))), -21)
    return behind(mix((run(0, 0.9), 0), (boards((n, 1), -27, 34, 52, 0.5), 0.2), (run(1, 0.6), 1.15 + 0.1 * i), (boards((n, 2), -28, 40, 30, 0.4), 1.3), (lev(knock((n, 'down'), 118, 0.4, 0.2, 'wood', 1.0), -19), 1.95 + 0.1 * i), (lev(knock((n, 'down2'), 131, 0.4, 0.17, 'wood', 1.0), -22), 2.08 + 0.1 * i)), d, 900, 0.10)
@sound('own_thrown', 2, CALL - 2, fade=0.5)
def _(n, i):
    """The wood has burst, and one is out on the step: a breath torn off, the threshold under one's shoulder, and glass that has not finished ringing."""
    return halo(mix((lev(reverse(whoosh(n, 0.5, 200, 1500, 0.3, 0.8, 0.3)), -20), 0), (lev(burst(n, (96, 0.8, 0.22, 1.0), (420, 0.9, 0.10, 0.7), (1500, 0.9, 0.04, 0.3)), -16), 0.42), (lev(crumbs(n, 18, 0.6, 500, 2600, 0.006), -28), 0.46), (lev(cloth(n, 0.4, 0.4), -26), 0.44), (lev(bell(hz(('F#5', 'E5')[i]), 2.2, 'glass', 1.7, 0.8, 0.002, 0.01, n), -30), 0.45), (lev(breath(n, 0.5, 'out', 700), -30), 0.6)), 0.22, 'room', 1.2)
