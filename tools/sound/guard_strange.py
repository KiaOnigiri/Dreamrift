"""The guards that are found and not made. A door with nothing behind it but more doors: it knocks from inside, it creaks as one in an empty corridor does, and what slams when somebody has gone through it is
never this door but one a long way off."""
from .foley import *
from .made import *
from .hotel import brass, latch, leaf, rap


@sound('strange_door_knock', 3, VOICE + 1, fade=0.8)
def _(n, i):
    """Three knocks from inside, by somebody in no hurry; and each of them goes on for a while in the corridor behind."""
    g = (0.30, 0.34, 0.28)[i]; one = lambda k: rap((n, k), (172, 160, 184)[i] * (1.0, 0.97, 1.02)[k], 0.35, -21 - (0, 1.5, 0.5)[k])
    dry = mix(*[(one(k), g * k) for k in range(3)])
    return mix((inside(dry, 'close', 0.15), 0), (lev(inside(lp(dry, 900, 1), 'crypt', 0.9, 2.2), -33), 0.05))

@sound('strange_door_open', 3, THING - 1, fade=0.9)
def _(n, i):
    """The latch, one long word of the hinges, and the cold air of a long corridor."""
    d = (0.98, 1.10, 0.90)[i]; f0, f1 = ((196, 236), (178, 214), (212, 262))[i]
    air = paint(1.5, lambda t, h: (hum(h, 210, 0.9) + 0.35 * hum(h, 640, 0.8)) * np.interp(t, [0, 0.35, 1.0, 1.5], [0, 1, 0.6, 0]), (n, 'air'), 1024)
    return inside(mix((latch(n, 1500 + 60 * i, -29), 0), (lev(knock((n, 'gives'), 150, 0.25, 0.10, 'wood', 0.8), -33), 0.05), (lev(creak(n, d, f0, f1, ((880, 10), (2200, 10), (5500, 10)), 0.36), -21), 0.08), (lev(air, -31), 0.12)), 'room', 0.4)

@sound('strange_door_shut', 3, WORK + 2, fade=0.7)
def _(n, i):
    """It falls to, and the frame shivers after it, for there is no wall to hold it."""
    return inside(mix((leaf(n, (92, 100, 86)[i], -18, 0.5), 0), (lev(burst((n, 'slam'), (120, 0.8, 0.12, 1.0), (430, 0.9, 0.07, 0.7), (1500, 0.9, 0.03, 0.3)), -20), 0), (latch(n, 1010 + 50 * i, -30), 0.02), (lev(brass((n, 'knob'), 1260, 0.16, 0.7), -36), 0.03),
        *[(lev(knock((n, 'frame', k), 240 + 30 * k, 0.4, 0.07, 'wood', 0.7), -31 - 4 * k), 0.09 + 0.055 * k) for k in range(3)]), 'room', 0.35)

@sound('strange_door_far', 3, THING, fade=1.6)
def _(n, i):
    """The same at the other end of a corridor that is longer than any house."""
    x = mix((leaf(n, (84, 78, 92)[i], -18, 0.4), 0), (lev(burst((n, 'slam'), (95, 0.8, 0.18, 1.0), (330, 0.9, 0.09, 0.6)), -19), 0), (lev(knock((n, 'frame'), 190, 0.4, 0.09, 'wood', 0.8), -27), 0.12))
    return halo(mix((lev(lp(x, 1250, 1), -22), 0.10), (lev(lp(x, 620, 2), -28), 0.42), (lev(lp(x, 340, 2), -35), 0.80)), 0.6, 'crypt', 2.8)

@sound('strange_door_lock', 3, SMALL + 2)
def _(n, i):
    """Somebody tries the handle. The bolt is out."""
    g = 0.105 + 0.012 * i; return inside(mix((latch(n, 1650 + 50 * i, -29), 0), *[x for k in range(2 + i % 2) for x in ((lev(knock((n, 'bolt', k), 198 - 9 * i, 0.55, 0.09, 'wood', 0.9), -23 - 2 * k), 0.06 + g * k), (lev(brass((n, 'bolt', k), 620 + 40 * i, 0.10, 0.8), -31 - 2 * k), 0.06 + g * k))]), 'room', 0.25)

@sound('strange_door_unlock', 2, SMALL + 1, fade=0.4)
def _(n, i):
    """A key that nobody has turned."""
    bolt = lambda k, f, db: mix((lev(knock((n, 'bolt', k), f, 0.6, 0.06, 'wood', 0.8), db), 0), (lev(brass((n, 'bolt', k), f * 3.1, 0.09, 0.9), db - 5), 0.002))
    return inside(mix((lev(brass((n, 'key'), 2100 - 150 * i, 0.05, 0.8), -33), 0), (bolt(0, 330, -28), 0.11), (bolt(1, 214 + 14 * i, -22), 0.25), (latch(n, 1500, -34), 0.31)), 'room', 0.3)
