"""Those who stand watch while one sleeps. An owl of stone: its call is blown over the mouth of something hollow, it turns its head like a lid on a jar, and its feathers are pebbles. And a suit of armour with
nobody in it: every piece of it sounds, for there is nothing inside to keep it quiet; and all its courage is a candle."""
from .foley import *
from .made import *
from .life import foot, wings
from .dread import plate


def hoo(name, f=318, d=0.68, air=0.10, up=0.21, down=0.24):
    """One call. It is pushed up into its note from well below, bows over it and sinks away again, as an owl's does; and the hollow it comes out of answers a hair later."""
    x = T(d); r = seed((name, 'hoo')); g = f * (1 + np.interp(x, [0, 0.06, d * 0.34, d * 0.62, d], [-up, -up * 0.2, 0.065, 0.0, -down])) * (1 + 0.014 * np.sin(TAU * 6.2 * x + float(r.uniform(0, 6))) * np.clip((x - 0.1) / d, 0, 1))
    p = TAU * np.cumsum(g) / SR; e = np.interp(x, [0, 0.04, 0.10, d * 0.55, d * 0.85, d], [0, 0.5, 1.0, 0.9, 0.4, 0]) ** 1.4
    tone = (np.sin(p) + 0.34 * np.sin(2 * p + 0.5) + 0.27 * np.sin(3 * p + 1.0) + 0.03 * np.sin(4 * p)) * e
    blown = paint(d, lambda t, h: hum(h, f * 1.02, 0.10) + 0.10 * hum(h, 1200, 1.0), (name, 'air'), 1024) * e
    jar = mix((ring(tone, f * 0.985, 7) * 0.5, 0.011), (ring(tone, f * 1.52, 9) * 0.12, 0.017))
    return mix((lev(tone, -20), 0), (lev(blown, -20 + 20 * math.log10(air)), 0), (lev(jar, -25), 0), (lev(thud((name, 'chest'), f * 0.30, 0.16, 0.5), -34), 0.02))

def grind(name, d=0.3, f=230, rough=0.013):
    """Stone goes round on stone, and is there."""
    e = lambda t: np.interp(t, [0, 0.03, d * 0.7, d], [0, 1, 0.75, 0.15])
    x = paint(d, lambda t, h: (hum(h, f, 0.5) + 0.62 * hum(h, f * 3.7, 0.45) + 0.24 * hum(h, f * 11, 0.6)) * e(t), (name, 'grind'), 512)
    return mix((lev(x * (0.30 + 0.70 * wander(d, rough, (name, 'teeth')) ** 1.5), -25), 0), (lev(crumbs((name, 'grit'), 6, d, 900, 3400), -37), 0.01), (lev(knock((name, 'there'), f * 1.9, 0.35, 0.05, 'wood', 0.9), -28), d - 0.015))

def pieces(name, n, d, db, lo=430, hi=1050, thin=1.0, up=0.0):
    """So many pieces of armour touch one another; up: how many decibels louder the last is than the first."""
    r = seed((name, 'pieces')); ts = np.sort(r.uniform(0, 1, n) ** thin) * d
    return mix(*[(lev(plate((name, k), float(r.uniform(lo, hi)), 0.6, float(r.uniform(0.07, 0.16))), db + up * (k / max(1, n - 1) - 1.0) - float(r.uniform(0, 5))), float(t)) for k, t in enumerate(ts)])

def groan_(name, d, a, b, db): return lev(creak((name, 'iron'), d, a, b, ((520, 15), (1240, 17), (2350, 15), (3900, 13)), 0.3), db)
def bucket(name, f=392, db=-22, t60=0.5): return mix((lev(bell(f, t60 * 1.5, 'gong', t60, 0.9, 0.003, 0.0006, (name, 'helmet')), db), 0), (lev(plate((name, 'rim'), f * 2.1, 0.7, 0.09), db - 1), 0))


@sound('watch_owl_hoot', 4, CALL, fade=1.4)
def _(n, i): return inside(hoo(n, (318, 312, 326, 315)[i], (0.67, 0.71, 0.64, 0.69)[i]), 'sky', 0.18, 1.6)

@sound('watch_owl_dream', 3, CALL - 2, fade=2.2)
def _(n, i):
    """The same as it comes through a sleep: slower, lower, from the other side of something thick, and it is not quite over when it is over."""
    x = lp(faster(hoo((n, 'far'), (318, 312, 326)[i], 0.7, 0.2), 0.84), 900, 2)
    return halo(mix((lev(x, -21), 0), (lev(lp(x, 420, 1), -30), 0.46), (lev(lp(x, 360, 1), -36), 0.93)), 0.32, 'dream', 2.6)

@sound('watch_owl_turn', 5, SMALL - 1, fade=0.15)
def _(n, i): return inside(grind(n, 0.20 + 0.035 * i, 218 + 13 * i), 'close', 0.2)

@sound('watch_owl_ruffle', 3, SMALL, fade=0.3)
def _(n, i):
    """All its feathers at once, and each of them a pebble."""
    r = seed((n, 'f')); d = 0.54; ts = np.sort(r.uniform(0, 1, 40)) * d
    peb = [(lev(burst((n, k), (float(r.uniform(900, 2600)), 0.5, 0.02, 1.0), (float(r.uniform(300, 700)), 0.8, 0.026, 0.6)), -30 - 12 * abs(t / d - 0.45) - float(r.uniform(0, 5))), float(t) + 0.02) for k, t in enumerate(ts)]
    return inside(mix((lev(wings((n, 'w'), 0.5, 20 + 2 * i, 1500, 0.7), -27), 0), *peb, (lev(grind((n, 'back'), 0.16, 260), -34), d)), 'close', 0.2)

@sound('watch_rise', 2, WORK + 4, fade=0.9)
def _(n, i):
    """It shivers; the wood goes down from under it; it draws itself up to its height with a clank, stretches, and looks to one side and to the other."""
    return inside(mix((pieces(n, 17, 0.86, -27, up=13), 0.28), (lev(creak((n, 'wood'), 0.72, 24, 58, ((240, 9), (610, 10), (1300, 9))), -29), 0.50), (lev(burst((n, 'gone'), (120, 0.8, 0.11, 1.0), (520, 0.9, 0.05, 0.4)), -27), 1.24),
        (lev(plate((n, 'up'), 415 + 25 * i, 0.9, 0.30), -20), 0.98), (lev(plate((n, 'up2'), 610 + 20 * i, 0.8, 0.22), -23), 1.03), (groan_(n, 0.62, 34, 62, -29), 1.10), (bucket((n, 'l'), 372, -31, 0.35), 1.62), (groan_((n, 'l'), 0.18, 70, 96, -34), 1.60), (bucket((n, 'r'), 396, -33, 0.35), 1.90),
        (lev(plate((n, 'still'), 530, 0.7, 0.14), -26), 2.10), (lev(thud((n, 'feet'), 84, 0.14), -26), 2.10)), 'room', 0.3)

@sound('watch_sink', 2, WORK + 2, fade=0.8)
def _(n, i):
    """The wood comes up again and takes it on its shoulders."""
    return inside(mix((groan_(n, 0.40, 58, 32, -31), 0), (lev(creak((n, 'wood'), 0.55, 52, 28, ((250, 9), (640, 10), (1350, 9))), -28), 0.12), (lev(plate((n, 'down'), 450 + 20 * i, 0.9, 0.24), -21), 0.72), (lev(knock((n, 'peg'), 300, 0.4, 0.09, 'wood', 0.9), -23), 0.715), (pieces(n, 8, 0.55, -28, up=-9), 0.76),
        (bucket((n, 'h'), 384, -30, 0.4), 0.86)), 'room', 0.3)

@sound('watch_step', 6, STEP + 3, fade=0.12)
def _(n, i): return mix((lev(foot(n, (118, 0.8, 0.10, 1.0), (520, 0.9, 0.05, 0.4), (2400, 0.9, 0.02, 0.08), 0.05), -27), 0), (lev(plate(n, 640 + 45 * (i % 4), 0.5, 0.08), -29), 0.008), (lev(plate((n, 2), 930 - 40 * (i % 3), 0.4, 0.06), -34), 0.055 + 0.01 * (i % 3)))

@sound('watch_stir', 5, SMALL, fade=0.35)
def _(n, i): return inside(mix((pieces(n, 3 + i % 3, 0.24, -27, 520, 1150), 0), (groan_(n, 0.16, 80, 60, -35), 0.05)), 'close', 0.25)

@sound('watch_hurt', 4, HURT, fade=0.5)
def _(n, i): return inside(mix((lev(bell((512, 468, 548, 490)[i], 0.8, 'anvil', 0.42, 0.9, 0.003, 0.0004, (n, 'blow')), -21), 0), (lev(plate(n, 520 + 40 * i, 1.0, 0.2), -19), 0), (lev(thud((n, 'hollow'), 128, 0.16, 0.5), -22), 0), (pieces(n, 5, 0.32, -28, up=-6), 0.06)), 'close', 0.3)

@sound('watch_fall', 2, BIG - 2, fade=1.0)
def _(n, i):
    """Whatever held it together lets go. The helmet comes down last, and takes its time about lying still."""
    r = [0.62, 0.84, 1.00, 1.12, 1.21, 1.275, 1.32, 1.355, 1.38]
    return inside(mix((lev(burst(n, (140, 0.8, 0.16, 1.0), (620, 0.9, 0.07, 0.7), (2300, 0.9, 0.03, 0.3)), -20), 0), (lev(plate((n, 'breast'), 400 + 20 * i, 1.0, 0.36), -18), 0.01), (pieces(n, 15, 0.70, -21, 420, 1200, 1.5, -10), 0.04), (lev(breath((n, 'out'), 0.5, 'out', 700), -31), 0.10),
        *[(bucket((n, 'roll', k), 352 + 7 * k + 12 * i, -21 - 1.7 * k, 0.34), t) for k, t in enumerate(r)], (lev(knock((n, 'peg'), 280, 0.4, 0.10, 'wood', 0.9), -24), 0.30)), 'room', 0.35)

@sound('watch_push', 3, WORK + 3, fade=0.4)
def _(n, i): return inside(mix((lev(whoosh(n, 0.24, 260, 900, 0.7, 0.6, 0.2), -27), 0), (lev(thud(n, 96, 0.16), -19), 0.15), (lev(burst((n, 'palm'), (260, 0.8, 0.06, 1.0), (900, 0.9, 0.03, 0.4)), -21), 0.15), (lev(plate(n, 700 + 60 * i, 0.8, 0.14), -21), 0.155), (pieces(n, 3, 0.18, -30), 0.20)), 'close', 0.25)

def lick(name, d, f, wide, open_, hi): return paint(d, lambda t, h: (hum(h, f * (0.7 + 1.4 * np.exp(-9 * t)), wide) + 0.35 * hum(h, 260, 0.9) + hi * hum(h, 3800, 0.9) * np.exp(-7 * t)) * np.interp(t, [0, 0.035, 0.12, 0.35, d], [0, 1, open_, 0.4 * open_, 0]), (name, 'lick'), 512) * (0.55 + 0.45 * wander(d, 0.018, (name, 'gust')))

@sound('watch_candle_on', 2, THING, fade=0.9)
def _(n, i):
    """It catches: the flame leaps, thinks better of it, and goes on burning in a small way."""
    r = seed((n, 'spit')); tail = 1.36
    spit = [(lev(ring(noise(0.012, (n, k), 900, 9000), float(r.uniform(1800, 5200)), 2) * die(0.012, 0.009), -33 - float(r.uniform(0, 7))), 0.05 + float(r.uniform(0, 1) ** 1.4 * 0.5)) for k in range(9)]
    return halo(mix((lev(lick(n, 0.5, (1180, 930)[i], 1.3, 0.2, 0.68), -24), 0), (lev(fire(n, tail, 20, 0.45, 0.5) * line(tail, (0, 0), (0.1, 1), (tail, 0)), -26), 0.1), *spit), 0.2, 'room', 1.0)

@sound('watch_candle_off', 2, THING - 1, fade=0.9)
def _(n, i):
    """A breath that nobody has breathed, and the wick is out: it hisses a little."""
    d = 0.40; w = paint(d, lambda t, h: (hum(h, (6400, 5400)[i] - 300 * t / d, 0.8) + 0.35 * hum(h, 900, 1.2)) * np.interp(t, [0, 0.03, d], [0.2, 1, 0]) * np.exp(-2.4 * t), (n, 'wick')) * (0.7 + 0.3 * wander(d, 0.02, (n, 'curl')))
    return halo(mix((lev(burst((n, 'pinch'), (290, 0.8, 0.058, 0.8), (1500, 0.9, 0.035, 0.4)), -37), 0), (lev(w, -25), 0.012), (lev(breath(n, 0.24, 'out', 900), -24), 0)), 0.19, 'room', 1.0)

@sound('watch_far', 4, CALL - 4, fade=2.0)
def _(n, i):
    """A fight in the waking world, as it reaches one who sleeps: two or three blows of iron, all their edges gone, and the room they fell in left behind."""
    r = seed((n, 'blows')); x = mix(*[(add(lev(bell(float(r.uniform(300, 380)), 0.8, 'anvil', 0.45, 0.8, 0.003, 0.0006, (n, 'b', k)), -20), lev(thud((n, 'b', k), 92, 0.2, 0.5), -20)), t, g) for k, (t, g) in enumerate(((0.0, 1.0), (0.34 + 0.05 * i, 0.7), (0.92 - 0.06 * i, 0.85))[:2 + i % 2])])
    x = lp(faster(x, 0.82), 620, 2); return halo(mix((lev(x, -22), 0), (lev(lp(x, 330, 1), -30), 0.4)), 0.28, 'dream', 2.4)
