"""Two that stand guard by night. A flower: everything it does is done by something without weight, petals over petals and a grain of glass; only where its seed strikes is there a small blow. And a spindle of brass
and walnut: a well made thing that ticks, whirrs and lets go, and a thread that answers like a string whenever somebody pulls at it."""
from .foley import *
from .made import *
from .life import L, dust
from .things import shimmer, clink, click
from .deep2 import wire


def petals(name, n, d, db=-31, rise=1):
    """So many petals come away from one another (or, falling, are laid together): each a breath of cloth and leaf."""
    r = seed((name, 'petals')); gaps = np.exp(r.normal(0.0, 0.55, n)); ts = np.concatenate([[0.0], np.cumsum(gaps)[:-1]]) / gaps[:-1].sum() * d if n > 1 else [0.0]
    one = lambda k: hp(add(leaves((name, k), 0.20 + 0.16 * float(r.uniform(0, 1)), 0.15) * 0.9, puff((name, k, 'p'), 0.16 + 0.12 * float(r.uniform(0, 1)), 760 + 420 * float(r.uniform(0, 1)), 0.4, 0.06) * 0.7), 320)
    return mix(*[(lev(one(k), db - 5.0 * float(r.uniform(0, 1)) + rise * (k / n - 0.5) * 3), max(0.0, float(t))) for k, t in enumerate(ts)])

def light(name, d, a, b, hold=0.0):
    """Light that is drawn together: a hum that climbs and grows, with a hair of glass in it."""
    e = lambda t: np.interp(t, [0, d * 0.85, d + hold, d + hold + 0.10], [0, 0.85, 1, 0]) ** 1.5
    return paint(d + hold + 0.12, lambda t, f: (hum(f, a * (b / a) ** np.clip(t / d, 0, 1) ** 1.2, 0.035) + 0.42 * hum(f, 2.01 * a * (b / a) ** np.clip(t / d, 0, 1) ** 1.2, 0.03) + 0.20 * hum(f, 5200, 0.5)) * e(t), (name, 'light'), 512)

def ratchet(name, times, f=2300, db=-30, body='wood'):
    r = seed((name, 'pawl')); return mix(*[(lev(knock((name, k), f * float(r.uniform(0.94, 1.07)), 0.85, 0.018, body, 0.12), db - 2.5 * float(r.uniform(0, 1))), float(t)) for k, t in enumerate(times)])

def spun(name, d, turns, wood=0.6):
    """A spindle going round, turns(t) times in a second: the air about it, a dry bearing, and the seam of the thread that comes by once a turn."""
    return paint(d, lambda t, f: (hum(f, 7.0 * turns(t) + 60, 0.35) + 0.5 * hum(f, 21.0 * turns(t) + 140, 0.25) + 0.16 * hum(f, 3400, 0.6)) * np.clip(turns(t) / 30.0, 0, 1) ** 0.7, (name, 'spun'), 512) * (1 - 0.35 * wood * (0.5 + 0.5 * np.sin(TAU * np.cumsum([turns(q) for q in T(d)]) / SR)))


# ------------------------------------------------------------------ the flower
@sound('moonflower_open', 2, SMALL, fade=1.2)
def _(n, i):
    """The bud lifts its head, and the petals come away one after another, the outer ones first. The last of them lets the light out."""
    q = (('E5', 'B5', 'E6', 'F#6', 'B6'), ('D5', 'A5', 'D6', 'F#6', 'A6'))[i]
    return halo(mix((lev(creak((n, 'stalk'), 0.9, 14, 24, ((300, 7), (760, 8), (1500, 7)), 0.4), -37), 0), (petals(n, 11, 2.3), 0.15), *[(lev(bell(hz(x), 2.4, 'celesta', 1.9, 0.5, 0.004, 0.02, (n, k)), -31 + 0.4 * k), 0.45 + 0.42 * k + 0.02 * k * k) for k, x in enumerate(q)],
        (lev(light(n, 1.6, 210, 330, 0.5), -36), 0.9)), 0.35, 'sky', 2.2)

@sound('moonflower_shut', 2, SMALL - 1, fade=1.0)
def _(n, i):
    q = (('B6', 'F#6', 'E6', 'B5', 'E5'), ('A6', 'F#6', 'D6', 'A5', 'D5'))[i]
    return halo(mix((petals(n, 10, 1.9, -31, -1), 0), *[(lev(bell(hz(x), 1.8, 'celesta', 1.3, 0.4, 0.004, 0.02, (n, k)), -33 - 0.7 * k), 0.12 + 0.30 * k + 0.03 * k * k) for k, x in enumerate(q)], (lev(creak((n, 'stalk'), 0.8, 24, 13, ((300, 7), (760, 8)), 0.4), -38), 1.5),
        (lev(breath((n, 'sigh'), 1.1, 'out', 760, 0.8), -38), 1.6)), 0.3, 'sky', 1.8)

@sound('moonflower_aim', 3, SMALL - 2)
def _(n, i):
    """It leans back a little, and what light there is about it comes in."""
    return inside(mix((lev(light(n, 0.56, 330 + 24 * i, 720 + 40 * i, 0.03), -27), 0), (lev(petals((n, 'back'), 3, 0.18), -34), 0), (lev(reverse(dust((n, 'in'), L('B6', 'F#6', 'D7'), 0.6, 0.4, 0.5, gap=0.12)), -33), 0.02)), 'sky', 0.22, 0.9)

@sound('moonflower_shoot', 4, THING, fade=0.5)
def _(n, i):
    """It is let go: a breath, a string of glass, and something very small is on its way."""
    f = hz(('B4', 'C#5', 'A4', 'B4')[i]) * (1, 1, 1, 1.02)[i]
    return inside(mix((lev(puff(n, 0.17, 430 + 30 * i, 0.45, 0.004), -21), 0), (lev(pluck(f, 0.9, 0.55, 0.9, n), -24), 0), (lev(bell(f * 2, 1.0, 'glass', 0.7, 0.9, 0.002, 0.0008, (n, 'g')), -26), 0.004), (lev(whoosh((n, 'off'), 0.34, 1200, 3400, 0.25, 0.45, 0.25), -30), 0.02),
        (lev(faster(bell(f * 4, 0.6, 'crystal', 0.4, 0.6, 0.001, 0.0006, (n, 'c')), line(0.6, (0, 1.0), (0.6, 1.10))), -33), 0.015)), 'sky', 0.24, 1.0)

@sound('moon_seed_hit', 4, THING - 1, fade=0.4)
def _(n, i):
    """A small blow, and the seed is dust."""
    q = (('E6', 'B6', 'F#7'), ('F#6', 'D7', 'A6'), ('D6', 'A6', 'E7'), ('G6', 'B6', 'E7'))[i]
    return inside(mix((lev(burst(n, (330, 0.8, 0.05, 1.0), (1500, 0.9, 0.025, 0.5), (5200, 0.9, 0.012, 0.3)), -21), 0), (lev(thud(n, 120 - 6 * i, 0.09, 0.5), -25), 0), (lev(bell(hz(q[0]), 0.7, 'glass', 0.5, 0.9, 0.0015, 0.0006, n), -25), 0.002),
        (lev(dust((n, 'd'), L(*q), 0.7, 0.6, 0.5, 'glass', 0.045), -28), 0.02), (lev(crumbs(n, 9, 0.22, 3000, 9000, 0.005), -33), 0.01)), 'sky', 0.2, 0.8)

@sound('moonflower_cut', 2, SMALL + 1)
def _(n, i):
    """Two blades meet; a petal hangs for a moment before it comes down."""
    return inside(mix((lev(creak((n, 'open'), 0.09, 150, 260, ((2600, 13), (4300, 14))), -34), 0), (lev(burst(n, (3100, 0.7, 0.020, 1.0), (6400, 0.7, 0.014, 0.6), (900, 0.7, 0.015, 0.4)), -24), 0.10), (clink((n, 'steel'), 3350 + 170 * i, -34, 0.18), 0.10), (lev(leaves(n, 0.20, 0.35), -31), 0.11),
        (lev(bell(hz(('F#6', 'E6')[i]), 1.4, 'celesta', 1.0, 0.5, 0.003, 0.01, n), -31), 0.14), (lev(puff((n, 'down'), 0.30, 520, 0.3, 0.12), -36), 0.42)), 'close', 0.26)

@sound('moonflower_drink', 2, SMALL + 1, fade=0.6)
def _(n, i):
    """Water goes into the ground, and something down there is glad of it."""
    return halo(mix((lev(pour(n, 0.75, 720, 330 - 20 * i), -26), 0), (lev(sand((n, 'soil'), 0.6, 0.15, 0.4), -34), 0.2), *[(lev(drop((n, k), 520 + 140 * k, 0.06, 0.5), -29 - k), 0.70 + 0.13 * k) for k in range(3)], (shimmer(n, (('E6', 'B6', 'F#6', 'E7'), ('D6', 'A6', 'F#6', 'D7'))[i], -31, 1.9, 0.14), 0.55)), 0.3, 'sky', 1.6)

@sound('moonflower_grow', 2, SMALL, fade=0.6)
def _(n, i):
    return halo(mix((lev(creak(n, 0.7, 18, 52, ((360, 8), (900, 9), (1900, 8)), 0.3), -30), 0), (lev(leaves(n, 0.45, 0.25), -30), 0.12), (lev(light(n, 0.6, 260, 520), -33), 0.05), *[(lev(bell(hz(x), 1.6, 'kalimba', 1.1, 0.5, name=(n, k)), -30), 0.22 + 0.13 * k) for k, x in enumerate((('B4', 'E5', 'F#5'), ('A4', 'D5', 'E5'))[i])]), 0.28, 'sky', 1.4)


# ------------------------------------------------------------------ the spindle
@sound('spindle_wind', 2, THING - 1)
def _(n, i):
    """It has noticed somebody: a click, and it is up to its speed before one has turned round."""
    d = 0.86; turns = lambda t: np.interp(t, [0, 0.08, 0.66, 0.74, d], [2, 6, 44 + 4 * i, 46 + 4 * i, 30]); ts = np.cumsum([0.10 * 0.80 ** k + 0.012 for k in range(17)])
    return inside(mix((click(n, 1650, -25), 0), (lev(spun(n, d, turns), -23), 0.02), (ratchet(n, ts, 2500, -31), 0.03), (lev(bell(hz(('E5', 'F#5')[i]), 0.9, 'anvil', 0.35, 0.5, name=(n, 'b')), -35), 0.0)), 'close', 0.30)

@sound('spindle_throw', 3, THING + 1)
def _(n, i):
    """The needle goes, and the thread goes after it."""
    ts = np.cumsum([0.010 + 0.0012 * k for k in range(24)])
    return inside(mix((lev(knock((n, 'let'), 900 + 70 * i, 0.9, 0.04, 'wood', 0.5), -23), 0), (clink((n, 'eye'), 2650 + 120 * i, -29, 0.4), 0.003), (lev(whoosh(n, 0.36, 700, 4200 + 300 * i, 0.22, 0.32, 0.35), -20), 0.004), (ratchet((n, 'run'), ts, 3300, -35), 0.02),
        (lev(paint(0.42, lambda t, f: hum(f, 1500 - 1500 * t, 0.22) * np.interp(t, [0, 0.03, 0.42], [0, 1, 0]) ** 1.3, (n, 'thread'), 512), -29), 0.02)), 'sky', 0.22, 0.8)

@sound('spindle_catch', 3, THING + 1)
def _(n, i):
    """It goes round twice, is drawn tight with a creak, and the point is in the ground."""
    return inside(mix((lev(whoosh((n, 'r1'), 0.16, 900, 2100, 0.5, 0.4, 0.2), -28), 0), (lev(whoosh((n, 'r2'), 0.13, 1100, 2600, 0.5, 0.4, 0.2), -28), 0.09), (lev(burst((n, 'in'), (210, 0.8, 0.07, 1.0), (1100, 0.8, 0.03, 0.5)), -23), 0.17), (lev(crumbs((n, 'soil'), 6, 0.2, 700, 2600), -33), 0.18),
        (lev(creak(n, 0.34, 120 + 12 * i, 300, ((640, 9), (1500, 11), (3000, 11)), 0.3), -26), 0.17), (lev(pluck(hz(('E3', 'F#3', 'D3')[i]), 1.4, 0.75, 1.2, n), -23), 0.36), (lev(cloth(n, 0.2, 0.5), -31), 0.10)), 'close', 0.30)

@sound('spindle_taut', 5, SMALL + 1)
def _(n, i):
    """Somebody pulls. The thread says how hard."""
    f = hz(('E3', 'G3', 'D3', 'F#3', 'A3')[i])
    return inside(mix((lev(pluck(f, 1.2, 0.8, 0.8, n), -23), 0), (lev(wire((n, 'w'), f * 1.5, 0.8, 0.25, 0.35), -31), 0.004), (lev(creak((n, 'c'), 0.22, 160, 240, ((900, 11), (2100, 12)), 0.4), -32), 0.0)), 'close', 0.26)

@sound('spindle_reel', 2, WORK, fade=0.3)
def _(n, i):
    """Three seconds of work: the pawl counts, the thread runs in, the needle drags and hops, comes home and swings once."""
    d = 2.75; r = seed((n, 'way')); turns = lambda t: np.interp(t, [0, 0.25, 2.1, d], [4, 24 + 2 * i, 20, 3]); ts = []
    t = 0.05
    while t < 2.45: ts.append(t); t += float(np.interp(t, [0, 0.3, 1.9, 2.45], [0.13, 0.062, 0.070, 0.16])) * float(r.uniform(0.94, 1.06))
    return inside(mix((lev(spun(n, d, turns), -27), 0), (ratchet(n, ts, 2050 + 120 * i, -28), 0), *[(lev(add(crumbs((n, k), 4, 0.09, 1400, 5200), lp(knock((n, k), 700, 0.5, 0.03, 'wood', 0.4), 2400) * 0.5), -33), 0.15 + 0.27 * k + float(r.uniform(0, 0.10))) for k in range(5)],
        (clink((n, 'home'), 2550 + 140 * i, -27, 0.45), 2.46), (click((n, 'stop'), 1500, -26), 2.52), (clink((n, 'swing'), 2550 + 140 * i, -36, 0.3), 2.78)), 'close', 0.28)

@sound('spindle_load', 2, SMALL + 1)
def _(n, i):
    d = 0.95; turns = lambda t: np.interp(t, [0, 0.15, 0.75, d], [6, 26 + 3 * i, 24, 2])
    return inside(mix((lev(cloth(n, 0.3, 0.45), -31), 0), (lev(spun(n, d, turns, 0.9), -27), 0.08), (lev(paint(0.8, lambda t, f: hum(f, 1900 + 300 * np.sin(TAU * 9 * t), 0.30) * np.interp(t, [0, 0.1, 0.7, 0.8], [0, 1, 0.8, 0]), (n, 'runs'), 512), -33), 0.10), (click(n, 1350, -25), 0.96),
        (lev(pluck(hz(('A3', 'B3')[i]), 1.0, 0.5, 0.7, n), -29), 0.97)), 'close', 0.28)

@sound('spindle_set', 2, SMALL)
def _(n, i): return inside(mix((click(n, 1900 + 140 * i, -25), 0), (lev(creak(n, 0.10, 110, 190, ((1700, 12), (3300, 13))), -34), 0.02), (clink(n, hz(('E6', 'F#6')[i]), -28, 0.5), 0.10), (click((n, 2), 1300, -28), 0.10)), 'close', 0.28)
