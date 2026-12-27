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

# ---- the rug: heavy wool on a wooden floor. It has no throat, so whatever it says it says with its folds; only its sigh is a breath, and that is kept under the wool
def wool(name, d=0.3, soft=0.9, d1=None): return add(cloth((name, 'wool'), d, soft, d1), puff((name, 'wool'), d * 0.8, 170, 0.06) * 0.35)

def slap(name, f=96, t60=0.13, wide=0.8):
    """A corner of it comes down flat."""
    return mix((lev(burst((name, 'slap'), (f * 1.5, 0.8, t60, 1.0), (430, 0.9, t60 * 0.55, 0.7), (1500, wide, 0.022, 0.32)), -20), 0), (lev(thud((name, 'slap'), f, t60, 0.6), -22), 0.002), (lev(cloth((name, 'dust'), 0.24, 0.85, 0.02), -30), 0.01))

@sound('strange_rug_roll', 3, WORK + 2, fade=0.5)
def _(n, i):
    """Up it comes, round and round: every turn of it is shorter than the last, and then its end claps to."""
    g = (0.115, 0.105, 0.122)[i]; at = [g * k * (1 - 0.055 * k) for k in range(4)]
    turns = [(lev(add(wool((n, k), 0.17, 0.75, 0.05), whoosh((n, k), 0.17, 210 + 55 * k, 520 + 120 * k, 0.6, 0.95) * 0.8), -26 + 0.9 * k), t) for k, t in enumerate(at)]
    return inside(mix((lev(whoosh(n, 0.5, 150, 560, 0.7, 1.1), -25), 0), *turns, (slap(n, (104, 96, 112)[i], 0.12), at[-1] + 0.13), (lev(wool((n, 'end'), 0.3, 0.9, 0.03), -31), at[-1] + 0.16)), 'room', 0.3)

def munch(name, d, f):
    """One bite with the mouth open: the lips come apart, something like a word in a throat full of wool, and they close again."""
    v = throat(cords(line(d, (0, f), (d * 0.4, f * 1.22), (d, f * 0.8)), d, 0.05, 0.16, 0.25, 0.45, name), [(0, 'm'), (d * 0.38, 'a'), (d * 0.62, 'o'), (d, 'm')], 1.12) * swell(d, d * 0.2, d * 0.3)
    return mix((lev(lp(v, 1700, 1), -24), 0.02), (lev(squelch((name, 'wet'), 0.11, 520), -27), 0), (lev(drop((name, 'lips'), 540, 0.045, 1.1), -29), 0.01), (lev(squelch((name, 'shut'), 0.09, 340), -28), d * 0.82), (lev(wool(name, d, 0.8, 0.03), -34), 0))

@sound('strange_rug_smack', 3, VOICE, fade=0.4)
def _(n, i):
    """Twice, as somebody eats who has not been told how to."""
    f = (118, 106, 129)[i]; return inside(mix((munch((n, 0), 0.19, f), 0), (munch((n, 1), 0.23, f * 0.9), 0.27 + 0.015 * i)), 'close', 0.2)

@sound('strange_rug_squeeze', 3, THING - 2, fade=0.5)
def _(n, i):
    """Its threads are drawn tight, and whoever is in it loses their breath."""
    d = (0.44, 0.50, 0.40)[i]; pull = tear(n, d, 0.9) * swell(d, d * 0.55, d * 0.4)
    return inside(mix((lev(lp(pull, 1900, 1), -33), 0), (lev(creak(n, d, 34 + 4 * i, 58 + 5 * i, ((330, 5), (760, 6), (1450, 6)), 0.35), -24), 0), (lev(wool(n, d + 0.1, 0.85, d * 0.5), -28), 0), (lev(breath((n, 'out'), 0.22, 'out', 520, 1.0), -29), d * 0.8)), 'room', 0.2)

@sound('strange_rug_let_go', 3, WORK + 1, fade=0.6)
def _(n, i):
    """All at once it is flat again."""
    return inside(mix((lev(whoosh(n, 0.30, 620, 190, 0.35, 1.05), -23), 0), (lev(wool(n, 0.34, 0.75, 0.06), -25), 0), (slap(n, (84, 92, 78)[i], 0.16, 1.0), 0.23), (slap((n, 2), 132, 0.07), 0.31 + 0.01 * i, 0.4), (lev(puff((n, 'dust'), 0.5, 330, 0.25), -33), 0.27)), 'room', 0.32)

@sound('strange_rug_sigh', 3, THING - 3, fade=0.8)
def _(n, i):
    """It has had enough."""
    d = (1.15, 1.30, 1.02)[i]; return inside(mix((lev(lp(breath(n, d, 'out', (330, 300, 360)[i], 1.25), 1300, 1), -25), 0.05), (lev(wool(n, 0.5, 0.95, 0.12), -31), 0), (lev(wool((n, 2), 0.6, 0.97, 0.1), -33), d * 0.6), (lev(thud(n, 58, 0.22, 0.5), -31), d * 0.72)), 'room', 0.3)

@sound('strange_rug_stir', 3, SMALL + 1, fade=0.3)
def _(n, i):
    """Its fringe, one thread after another."""
    r = seed(n); t = np.cumsum(np.r_[0.0, r.uniform(0.035, 0.075, 5 + i)]); return inside(mix((lev(wool(n, 0.34 + 0.03 * i, 0.9), -30), 0), *[(lev(add(tear((n, k), 0.045, 0.4), cloth((n, k), 0.07, 0.4, 0.02)), -29 - k % 3), float(q)) for k, q in enumerate(t)]), 'close', 0.2)

# ---- the scarecrow. It is never heard to walk: straw behind one's back, a pole that creaks, and a short breath when there is somebody less
def stalks(name, d=0.5, many=7):
    """Straw, dry: one handful of it after another gives way, and a stalk breaks here and there."""
    r = seed((name, 'stalks')); t = np.cumsum(r.uniform(0.6, 1.4, many)); t = (t - t[0]) / t[-1] * d
    return mix(*[(lev(add(leaves((name, k), float(r.uniform(0.08, 0.15)), 1.0), crumbs((name, k), 5, 0.08, 1500, 5200, 0.006) * 0.5), -25 - float(r.uniform(0, 6))), float(q)) for k, q in enumerate(t)])

@sound('strange_straw_rustle', 3, SMALL + 3, fade=0.6)
def _(n, i):
    """Quick, and over before one has turned round."""
    d = (0.46, 0.52, 0.40)[i]; return inside(mix((stalks(n, d, 8), 0), (stalks((n, 3), 0.12, 2), d + 0.17 + 0.02 * i, 0.5)), 'close', 0.12)

@sound('strange_straw_creak', 3, SMALL + 1, fade=0.5)
def _(n, i):
    """The pole it hangs on."""
    d = (0.72, 0.84, 0.64)[i]; f0, f1 = ((24, 42), (21, 36), (28, 47))[i]
    return inside(mix((lev(creak(n, d, f0, f1, uneven=0.5), -23), 0), (stalks(n, 0.2, 2), 0.1 + d * 0.5, 0.18)), 'close', 0.2)

@sound('strange_straw_take', 3, WORK + 2, fade=0.9)
def _(n, i):
    """The coat comes down over somebody; what there is of a voice goes inwards, and then there is only straw."""
    f = (300, 272, 326)[i]; gasp = lp(breath((n, 'in'), 0.34, 'in', f * 1.6, 1.2, 0.0), 2600, 1)
    return inside(mix((lev(whoosh(n, 0.3, 240, 760, 0.75, 1.0), -24), 0), (lev(gasp, -25), 0.05), (slap(n, (88, 80, 96)[i], 0.15), 0.27), (lev(knock((n, 'pole'), 210, 0.35, 0.09, 'wood', 0.8), -27), 0.28), (stalks(n, 0.5, 8), 0.30, 0.9), (stalks((n, 3), 0.25, 3), 0.95, 0.4)), 'room', 0.28)
