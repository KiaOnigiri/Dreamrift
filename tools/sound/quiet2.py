"""The sounds of the second part of the quiet hour: a clock that is put back, somebody of iron who sleeps for the first time in his life, somebody under the sculk who hears everything."""
from .foley import *
from .speech import *
from .made import *
from .bed import kid, room, small, paint_, groan, spring, tin
from .life import dust, heart
from .things import shimmer, click, clink
from .dreams import notes, chord, out_of
from .air import S, both, gale, bed_ as still, strewn, spread
from .music import box, cel, hrp, bow, sing, bwl, gls, flt
from .quiet import low, hush_, env_

# ------------------------------------------------------------------------------------------------------------------ five minutes more

@sound('quiet_ticks_back', 1, THING, fade=1.0)
def _(n, i):
    """A long way up somebody lays a finger on the great hand and pushes it back: five teeth of the wheel, each a little lower, the works groan, and it stands."""
    parts = [(lev(add(tick((n, k), 620 - 34 * k, 2600, 0.006), knock((n, k, 'w'), 190 - 8 * k, 0.12, 0.10, 'wood', 0.7) * 0.8), -24), 0.10 + 0.19 * k + 0.012 * k * k) for k in range(5)]
    f = hz('E3'); hum_ = bell(f * 0.9994, 2.6, 'church', 2.2, 0.35, 0.0016, 0.03, (n, 'b'))
    return inside(mix(*parts, (lev(creak(n, 1.05, 46, 30, ((230, 9), (540, 8), (1180, 7)), 0.2), -31), 0.05), (lev(low((n, 'l'), 0.7, 52), -30), 1.18), (lev(hum_, -30), 1.16)), 'sky', 0.34)

# ------------------------------------------------------------------------------------------------------------------ somebody of iron

IRONS = ((146, 14), (233, 13), (391, 12), (612, 11), (987, 10), (1540, 9))
@sound('quiet_iron_nods', 1, CALL, fade=1.2)
def _(n, i):
    """He has never done it before: his knees give, one after another, all of him comes down like a drawbridge, two hands find the ground; and then he breathes out for the first time in his life."""
    p = [(lev(groan((n, 1), 1.5, (0, 62), (0.9, 48), (1.5, 30), body=IRONS, rough=0.14), -20), 0.0), (lev(groan((n, 2), 0.9, (0, 74), (0.9, 40), body=IRONS, rough=0.16), -24), 0.55)]
    for k, (t, db) in enumerate(((1.35, -17), (1.95, -21), (2.18, -22))): p += [(lev(add(low((n, k), 0.8, 46 - 3 * k), burst((n, k, 'c'), (310, 0.9, 0.05, 1.0), (1500, 1.0, 0.03, 0.4)) * 0.5), db), t), (lev(bell(118 - 9 * k, 1.3, 'gong', 1.0, 0.25, 0.002, 0.004, (n, k, 'g')), db - 9), t)]
    return room(mix(*p, (lev(breath((n, 'o'), 2.0, 'out', 240, 1.9), -27), 2.5), (lev(hush_(throat(cords(line(1.7, (0, 58), (1.7, 40)), 1.7, 0.05, 0.6, 0.1, 0.2, n), [(0, 'o'), (1.7, 'm')], 1.9), 500) * line(1.7, (0, 0), (0.2, 1), (1.7, 0)), -30), 2.6)), 0.24)
@sound('quiet_iron_groans', 3, CALL + 1, fade=0.4)
def _(n, i):
    """All of him is drawn up like a spring; it goes higher and higher, and stops."""
    d = 1.62; return room(mix((lev(groan((n, 1), d, (0, 34 + 2 * i), (d * 0.6, 60), (d, 96 + 5 * i), body=IRONS, rough=0.13) * line(d, (0, 0.2), (d * 0.8, 1), (d, 0.7)), -18), 0), (lev(groan((n, 2), d * 0.8, (0, 52), (d * 0.8, 120), body=((310, 12), (690, 11), (1380, 10), (2300, 8)), rough=0.18) * line(d * 0.8, (0, 0), (d * 0.8, 1)), -26), d * 0.2),
        *[(lev(tick((n, k), 900 + 130 * k, 3600, 0.005), -33 + 1.4 * k), 0.25 + 0.21 * k) for k in range(6)]), 0.24)
@sound('quiet_iron_turns', 3, BIG, fade=1.0)
def _(n, i):
    """Over he goes, and the whole house with him: the floor jumps, and everything on the shelves after it."""
    r = seed(n); p = [(lev(add(low((n, 'a'), 1.5, 34, 1.0), burst((n, 'a'), (140, 1.0, 0.14, 1.0), (620, 1.1, 0.06, 0.5), (2200, 1.0, 0.03, 0.2))), -12), 0.0), (lev(low((n, 'b'), 1.0, 41, 0.8), -20), 0.34 + 0.03 * i), (lev(groan((n, 'g'), 0.7, (0, 88), (0.7, 38), body=IRONS, rough=0.2), -23), 0.0)]
    for k in range(11):
        t = 0.10 + float(r.uniform(0.0, 0.75)) ** 1.3
        p.append((lev(clink((n, k), float(r.uniform(1500, 3900)), 0.16) if k % 3 else tin((n, k), float(r.uniform(700, 1300)), 0.14), -31 - 7 * t - float(r.uniform(0, 4))), t))
    return room(mix(*p, (lev(grains(1.5, 60, lambda r, t: tick((n, 's', round(t, 3)), float(r.uniform(900, 2600)), 6000, 0.004) * float(r.uniform(0.2, 1.0)), (n, 's')) * line(1.5, (0, 0), (0.15, 1), (1.5, 0)) ** 1.6, -34), 0.2)), 0.26)
@sound('quiet_rusts', 3, SMALL + 1, fade=0.3)
def _(n, i): return small(mix((lev(noise(0.7, (n, 'h'), 900, 7000, 0.4) * line(0.7, (0, 0), (0.03, 1), (0.7, 0)) ** 2, -31), 0), (lev(grains(0.8, 46, lambda r, t: tick((n, round(t, 3)), 700, 2600, 0.004), (n, 'c')) * line(0.8, (0, 1), (0.8, 0.1)), -29), 0.05), (lev(groan(n, 0.6, (0, 44 + 6 * i), (0.6, 60), body=IRONS, rough=0.2), -33), 0.1)), 0.2)
@sound('quiet_polishes', 3, SMALL, fade=0.3)
def _(n, i):
    """To and fro with a sleeve, and at the last of it he squeaks for cleanness."""
    p = [(lev(cloth((n, k), 0.30, 0.6), -27 - (k % 2)), 0.27 * k) for k in range(4)]; d = 0.24; f = line(d, (0, 820 + 90 * i), (d * 0.7, 1500), (d, 1350)); return small(mix(*p, (lev(hush_(pipe(f, d, 0.35, 0.02, 0.05, 0.02, n), 4200), -31), 1.02)), 0.2)

# ------------------------------------------------------------------------------------------------------------------ and one of plush

def stuffed(name, f=74, t60=0.16): return add(thud((name, 'p'), f, t60, 0.8), puff((name, 'q'), 0.22, 240, 0.2, 0.008) * 0.5)
@sound('quiet_plush_sighs', 4, SMALL + 1, fade=0.5)
def _(n, i): d = 1.35 + 0.1 * i; return small(mix((lev(stuffed(n, 58), -24), 0.0), (lev(cloth(n, 0.8, 0.95), -29), 0.02), (lev(breath(n, d, 'out', 300 + 14 * i, 1.7), -27), 0.22), (lev(hush_(throat(cords(line(d, (0, 96), (d, 70)), d, 0.02, 0.5, 0, 0.15, n), [(0, 'o'), (d, 'm')], 1.6), 600) * line(d, (0, 0), (0.15, 1), (d * 0.6, 0.4), (d, 0)), -34), 0.24)), 0.2)
@sound('quiet_plush_seams', 4, SMALL - 2, fade=0.3)
def _(n, i): d = 0.55 + 0.06 * i; return small(mix((lev(creak(n, d, 70 + 9 * i, 118, ((520, 6), (1150, 6), (2100, 5)), 0.35), -33), 0), (lev(cloth(n, d + 0.1, 0.9), -29), 0), *[(lev(tick((n, k), 1400, 5200, 0.003), -40), 0.12 + 0.11 * k) for k in range(3)]), 0.2)
@sound('quiet_plush_hugs', 3, THING, fade=0.4)
def _(n, i): return small(mix((lev(stuffed(n, 66 + 4 * i, 0.22), -20), 0.05), (lev(cloth(n, 0.7, 0.9), -26), 0.0), (lev(stuffed((n, 2), 84), -27), 0.22), (lev(puff((n, 3), 0.4, 360, 0.5, 0.05), -31), 0.16)), 0.2)
@sound('quiet_plush_steps', 4, STEP, fade=0.2)
def _(n, i): return small(mix((lev(stuffed(n, 62 + 5 * i, 0.10), -28), 0), (lev(cloth(n, 0.22, 0.95), -36), 0.03)), 0.14)
