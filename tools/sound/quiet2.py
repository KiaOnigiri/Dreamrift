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

# ------------------------------------------------------------------------------------------------------------------ he under the sculk, and a heart like his

def crackle(name, d, much=26, f=(1400, 5200)):
    """What grows there settles: dry little clicks, as of roots that are bent."""
    r = seed((name, 'k')); return grains(d, much, lambda q, t: tick((name, round(t, 3)), float(q.uniform(*f)), 7000, 0.003) * float(q.uniform(0.15, 1.0)) ** 2, (name, 'k'))
@sound('quiet_warden_breath', 3, THING, fade=0.8)
def _(n, i):
    """In, and it goes on for a long while; and out, and all that has grown over him rises and falls with it."""
    a, b = 1.55 + 0.1 * i, 2.1; v = hush_(throat(cords(line(b, (0, 47 + 2 * i), (b, 34)), b, 0.05, 0.6, 0.35, 0.15, n), [(0, 'o'), (b * 0.5, 'u'), (b, 'm')], 2.3), 380)
    return room(mix((lev(breath((n, 'i'), a, 'in', 210, 2.0), -27), 0.0), (lev(breath((n, 'o'), b, 'out', 180, 2.2), -23), a + 0.12), (lev(v * line(b, (0, 0), (0.25, 1), (b * 0.6, 0.6), (b, 0)), -25), a + 0.12), (lev(crackle((n, 1), a, 20), -37), 0.1), (lev(crackle((n, 2), b, 26), -35), a + 0.2)), 0.26)
@sound('quiet_warden_turns', 3, CALL, fade=0.8)
def _(n, i):
    """He has heard something, and is not sure of it: he shifts his weight, and a sound comes out of him that is not yet a growl."""
    d = 1.3 + 0.12 * i; v = hush_(throat(cords(line(d, (0, 52), (d * 0.4, 61 + 3 * i), (d, 40)), d, 0.10, 0.4, 0.5, 0.3, n), [(0, 'm'), (d * 0.45, 'o'), (d, 'm')], 2.2), 620)
    return room(mix((lev(v * line(d, (0, 0), (0.18, 1), (d * 0.7, 0.7), (d, 0)), -19), 0.18), (lev(low(n, 0.9, 38), -22), 0.05), (lev(crackle(n, d, 44), -31), 0.0), (lev(cloth((n, 'c'), 0.7, 1.0), -33), 0.0)), 0.26)
@sound('quiet_warden_purrs', 3, THING + 1, fade=0.8)
def _(n, i):
    """Whoever scratches him there does right. It is felt in the floor rather than heard."""
    d = 1.9; f = 23 + i; x = T(d); beat = 0.5 + 0.5 * np.sin(TAU * np.cumsum(np.full(len(x), f)) / SR) ** 3; v = hush_(throat(cords(line(d, (0, 44), (d * 0.5, 47), (d, 42)), d, 0.03, 0.5, 0.4, 0.2, n), [(0, 'u'), (d, 'o')], 2.3), 420)
    return small(mix((lev(v * beat * line(d, (0, 0), (0.3, 1), (d * 0.7, 0.9), (d, 0)), -20), 0), (lev(crackle(n, d, 9), -40), 0)), 0.22)
@sound('quiet_warden_sinks', 1, BIG, fade=1.6)
def _(n, i):
    """His head comes up. Then the ground takes him in, all at once, and closes; and nothing at all is to be heard any more but the end of it."""
    v = hush_(throat(cords(line(0.9, (0, 40), (0.3, 74), (0.9, 58)), 0.9, 0.12, 0.3, 0.6, 0.5, n), [(0, 'm'), (0.3, 'a'), (0.9, 'o')], 2.0), 1100)
    p = [(lev(v * line(0.9, (0, 0), (0.12, 1), (0.9, 0)), -16), 0.0), (lev(low((n, 1), 1.4, 33, 1.0), -14), 0.62), (lev(crackle((n, 1), 0.7, 150), -24), 0.55), (lev(whoosh((n, 'w'), 0.8, 520, 90, 0.35, 0.9, 0.3), -21), 0.5), (lev(burst((n, 'b'), (170, 1.0, 0.16, 1.0), (700, 1.0, 0.07, 0.5)), -20), 0.62)]
    return room(mix(*p, (lev(crackle((n, 2), 1.3, 22), -36), 1.3), (lev(low((n, 2), 1.6, 28, 1.0), -25), 1.35)), 0.34)
@sound('quiet_heart_beats', 2, STEP + 1, fade=0.3)
def _(n, i):
    """Twice, close after one another, soft and large, as if through a pillow."""
    return small(mix((lev(add(thud((n, 1), 52, 0.16, 0.7), puff((n, 1), 0.12, 160, 0.2, 0.01) * 0.3), -24), 0.0), (lev(add(thud((n, 2), 44 + i, 0.22, 0.6), puff((n, 2), 0.16, 130, 0.2, 0.01) * 0.3), -27), 0.21)), 0.18)
@sound('quiet_heart_sleeps', 1, THING, fade=1.4)
def _(n, i):
    """All that is to be heard thereabouts is drawn together, and goes in, and the lid is shut on it."""
    return small(mix((lev(whoosh((n, 'w'), 0.9, 1500, 180, 0.6, 0.8, 0.2)[::-1], -25), 0.0), (lev(crackle(n, 0.8, 60), -33), 0.05), (lev(thud((n, 1), 50, 0.3, 0.7), -20), 0.86), (lev(thud((n, 2), 42, 0.34, 0.6), -24), 1.12), (lev(hush_(bell(hz('A2'), 1.6, 'bowl', 1.4, 0.2, 0.002, 0.05, n), 500), -31), 0.9)), 0.26)
@sound('quiet_heart_wakes', 1, THING, fade=0.8)
def _(n, i):
    """It starts up; and all at once one hears everything again."""
    return small(mix((lev(thud((n, 1), 56, 0.14, 0.8), -20), 0.0), (lev(thud((n, 2), 52, 0.14, 0.8), -21), 0.16), (lev(thud((n, 3), 60, 0.14, 0.8), -20), 0.38), (lev(thud((n, 4), 54, 0.14, 0.8), -21), 0.53), (lev(crackle(n, 0.5, 110, (2000, 7000)), -29), 0.10), (lev(whoosh((n, 'w'), 0.6, 240, 2100, 0.7, 0.8, 0.3), -28), 0.05)), 0.22)

# ------------------------------------------------------------------------------------------------------------------ the thieves; the forge and the sack they come for

def snigger(name, much, f, d=0.105, size=0.62, sink=0.0):
    """Through the nose, and with a hand before the mouth: he cannot help it."""
    r = seed((name, 'hee')); p = []; t = 0.0
    for k in range(much):
        g = f * (1 + 0.10 * math.sin(k * 1.9)) * (1 - sink * k); q = d * float(r.uniform(0.85, 1.1))
        p.append((lev(throat(cords(line(q, (0, g * 1.10), (q, g * 0.92)), q, 0.03, 0.25, 0, 0.55, (name, k)), [(0, 'i'), (q, 'e')], size) * line(q, (0, 0), (0.012, 1), (q * 0.6, 0.7), (q, 0)), -22 - 0.9 * k), t)); p.append((lev(breath((name, k, 'b'), q, 'out', 1500, 0.8), -40), t + q * 0.4)); t += q * float(r.uniform(1.18, 1.35))
    return mix(*p)
@sound('quiet_thief_steps', 4, STEP, fade=0.2)
def _(n, i): return small(mix((lev(puff(n, 0.10, 420 + 40 * i, 0.3, 0.006), -34), 0), (lev(cloth(n, 0.14, 0.8), -40), 0.02), (lev(tick(n, 500, 1800, 0.004), -42), 0.01)), 0.16)
@sound('quiet_thief_laughs', 3, THING, fade=0.3)
def _(n, i): return small(snigger(n, 4 + i, (330, 372, 296)[i]), 0.24)
@sound('quiet_thief_squeaks', 3, SMALL + 1, fade=0.3)
def _(n, i): d = 0.24 + 0.03 * i; f = 390 + 45 * i; return small(mix((lev(throat(cords(line(d, (0, f), (0.05, f * 1.7), (d, f * 0.9)), d, 0.06, 0.2, 0, 0.7, n), [(0, 'i'), (d, 'e')], 0.62) * line(d, (0, 0), (0.01, 1), (d * 0.6, 0.6), (d, 0)), -21), 0), (lev(cloth(n, 0.2, 0.8), -34), 0)), 0.2)
@sound('quiet_thief_gone', 2, THING, fade=0.5)
def _(n, i): d = 0.42; f = 420 - 40 * i; return small(mix((lev(throat(cords(line(d, (0, f * 1.4), (0.1, f), (d, f * 0.45)), d, 0.05, 0.3, 0, 0.6, n), [(0, 'i'), (d * 0.5, 'e'), (d, 'o')], 0.64) * line(d, (0, 0), (0.01, 1), (d * 0.5, 0.6), (d, 0)), -22), 0), (lev(puff(n, 0.5, 520, 0.6, 0.05), -28), 0.16), (lev(clink(n, 1700 + 300 * i, 0.2), -30), 0.30), (lev(clink((n, 2), 1450 + 260 * i, 0.16), -34), 0.41)), 0.24)
@sound('quiet_ember_taken', 2, THING, fade=0.5)
def _(n, i): return small(mix((lev(clink(n, 2100 + 200 * i, 0.16), -25), 0.0), (lev(tin(n, 1500, 0.08), -29), 0.03), (lev(crackle(n, 0.55, 70, (900, 4200)), -28), 0.08), (lev(noise(0.6, (n, 'h'), 2200, 9000, 0.5) * line(0.6, (0, 0), (0.05, 1), (0.6, 0)) ** 2, -36), 0.08)), 0.2)
@sound('quiet_ember_back', 2, THING, fade=0.6)
def _(n, i): return small(mix((lev(knock(n, 420 + 50 * i, 0.35, 0.05, 'wood', 0.6), -24), 0.0), (lev(crackle(n, 0.8, 90, (700, 3600)), -26), 0.05), (lev(whoosh(n, 0.6, 160, 420, 0.3, 0.9, 0.4), -25), 0.06), (lev(low(n, 0.4, 60), -28), 0.05)), 0.22)
@sound('quiet_bellows', 3, THING, fade=0.5)
def _(n, i):
    """Leather and air: out with a sigh, and in again with a wheeze."""
    return small(mix((lev(creak(n, 0.35, 60 + 6 * i, 88, ((420, 8), (980, 8)), 0.25), -32), 0.0), (lev(puff((n, 1), 0.62, 380, 0.7, 0.10), -23), 0.05), (lev(noise(0.55, (n, 'r'), 160, 900, 0.5) * swell(0.55, 0.16, 0.3), -29), 0.12), (lev(breath((n, 2), 0.42, 'in', 1500, 0.8), -36), 0.78), (lev(crackle(n, 0.7, 26, (900, 3600)), -37), 0.2)), 0.2)
@sound('quiet_forge_flares', 2, THING + 1, fade=0.7)
def _(n, i): return small(mix((lev(whoosh(n, 0.95, 150, 520 + 60 * i, 0.35, 1.0, 0.5), -20), 0), (lev(low(n, 0.6, 48), -25), 0.12), (lev(crackle(n, 0.9, 60, (700, 4200)), -29), 0.15)), 0.24)

def pours(name, d, much=1.0, f=5200):
    """Dry sand that runs: a hiss with a grain in it, thinning out."""
    return mix((lev(noise(d, (name, 'hiss'), 1700, f * 1.6, 0.4) * line(d, (0, 0), (0.05, 1), (d * 0.5, 0.55), (d, 0)), -29 + 3 * (much - 1)), 0), (lev(grains(d, 190 * much, lambda q, t: tick((name, round(t, 3)), float(q.uniform(2200, f)), 9500, 0.002) * float(q.uniform(0.1, 1.0)), (name, 'g')) * line(d, (0, 0.3), (0.05, 1), (d, 0.05)), -31), 0))
@sound('quiet_sand_scooped', 3, THING, fade=0.4)
def _(n, i): return small(mix((lev(whoosh(n, 0.34, 900, 2600, 0.5, 0.8, 0.8), -31), 0.0), (pours(n, 0.62, 1.3), 0.04), (lev(cloth(n, 0.26, 0.9), -34), 0.0)), 0.18)
@sound('quiet_sand_back', 3, THING, fade=0.5)
def _(n, i): return small(mix((pours(n, 0.95 + 0.08 * i, 0.9, 4600), 0.0), (lev(stuffed(n, 72, 0.12), -31), 0.06)), 0.18)

# ------------------------------------------------------------------------------------------------------------------ the magpie, the cocoon, and who comes out of it

@sound('quiet_magpie_chatters', 4, THING, fade=0.3)
def _(n, i):
    """A box of matches that somebody shakes: chack-chack-chack-chack, and what it thinks of one."""
    r = seed(n); p = []; t = 0.0
    for k in range((6, 8, 5, 7)[i]):
        d = 0.052; f = (1350 + 90 * i) * (1 + 0.06 * math.sin(k * 2.1)); v = throat(cords(line(d, (0, f), (d, f * 0.72)), d, 0.30, 0.5, 0, 0.9, (n, k)), [(0, 'a'), (d, 'e')], 0.42)
        p.append((lev(add(v, burst((n, k, 'c'), (2300, 1.0, 0.016, 1.0), (4100, 1.0, 0.010, 0.6)) * 0.8) * 1.0, -21 - 0.4 * k), t)); t += float(r.uniform(0.082, 0.098)) * (1.35 if k == 2 else 1.0)
    return small(mix(*p), 0.2)
@sound('quiet_magpie_pecks', 4, SMALL, fade=0.2)
def _(n, i): return small(mix((lev(knock(n, 640 + 70 * i, 0.6, 0.05, 'wood', 0.5), -25), 0), (lev(tick(n, 1500, 5200, 0.003), -29), 0), (lev(tear(n, 0.09, 0.2), -33), 0.012)), 0.14)
@sound('quiet_magpie_hurt', 2, THING, fade=0.3)
def _(n, i): d = 0.30; f = 1250 - 90 * i; return small(mix((lev(throat(cords(line(d, (0, f), (0.05, f * 1.35), (d, f * 0.6)), d, 0.35, 0.4, 0.2, 0.9, n), [(0, 'a'), (d, 'e')], 0.42) * line(d, (0, 0), (0.008, 1), (d * 0.6, 0.6), (d, 0)), -19), 0), (lev(whoosh(n, 0.2, 700, 1900, 0.5, 0.9, 0.5), -30), 0.08), (lev(whoosh((n, 2), 0.2, 700, 1900, 0.5, 0.9, 0.5), -31), 0.24)), 0.2)
@sound('quiet_cocoon_stirs', 3, SMALL, fade=0.4)
def _(n, i): return small(mix((lev(cloth(n, 0.5, 0.95), -31), 0.0), (lev(crackle(n, 0.45, 30, (1500, 5200)), -36), 0.05), (lev(cloth((n, 2), 0.35, 0.95), -34), 0.42)), 0.18)
@sound('quiet_cocoon_tears', 3, THING, fade=0.3)
def _(n, i): return small(mix((lev(tear(n, 0.30 + 0.05 * i, 0.15), -24), 0.0), (lev(tick(n, 1200, 5200, 0.004), -32), 0.0)), 0.18)
@sound('quiet_cocoon_spun', 3, SMALL, fade=0.4)
def _(n, i): d = 0.72; return small(mix((lev(whoosh(n, d, 1500, 2700 + 150 * i, 0.5, 0.5, 0.1), -32), 0), (lev(grains(d, 34, lambda q, t: tick((n, round(t, 3)), 2600, 8000, 0.002) * float(q.uniform(0.3, 1.0)), n), -35), 0), (lev(cloth(n, 0.6, 1.0), -37), 0.02)), 0.16)
@sound('quiet_cocoon_opens', 1, CALL, fade=1.6)
def _(n, i):
    """It gives along one side, thread after thread; something damp unfolds, and is much larger than what it was in; and one single note stands over it."""
    p = [(lev(tear((n, k), 0.36 + 0.10 * k, 0.12), -27 + 1.5 * k), (0.0, 0.52, 1.10)[k]) for k in range(3)]
    q = [(lev(bell(hz(m_), 2.6, 'celesta', 2.2, 0.5, 0.002, 0.004, (n, m_)), -30 - k), 1.85 + 0.17 * k) for k, m_ in enumerate(('E5', 'B5', 'F#6'))]
    return room(mix(*p, *q, (lev(cloth(n, 1.3, 1.0), -27), 1.35), (lev(whoosh((n, 'w'), 1.2, 130, 380, 0.5, 1.0, 0.4), -26), 1.7)), 0.28)
@sound('quiet_moon_moth_wings', 4, THING, fade=0.4)
def _(n, i):
    """Large, soft and slow: a sheet that is shaken out in the next room."""
    return small(mix((lev(whoosh(n, 0.55, 110 + 8 * i, 330, 0.4, 1.1, 0.2), -20), 0), (lev(cloth(n, 0.4, 0.8), -31), 0.08), (lev(low(n, 0.25, 58), -30), 0.16)), 0.2)
@sound('quiet_moon_moth_rustles', 3, SMALL + 1, fade=0.5)
def _(n, i): return small(mix(*[(lev(cloth((n, k), 0.16, 1.0), -31 - 1.2 * k), 0.13 * k + 0.02 * i) for k in range(3 + i)], (lev(hush_(pipe(line(0.5, (0, hz('B5')), (0.5, hz('F#5'))), 0.5, 0.4, 0.1, 0.25, 0.01, n), 3000), -37), 0.1)), 0.2)
@sound('quiet_moon_moth_hurt', 2, THING, fade=0.4)
def _(n, i): d = 0.42; f = hz('F#6') * (1 - 0.06 * i); return small(mix((lev(pipe(line(d, (0, f), (0.08, f * 1.12), (d, f * 0.7)), d, 0.4, 0.01, 0.2, 0.03, n), -25), 0), (lev(cloth(n, 0.4, 1.0), -27), 0), (lev(whoosh(n, 0.3, 160, 520, 0.4, 1.0, 0.3), -27), 0.05)), 0.22)
@sound('quiet_moon_moth_sips', 2, SMALL + 1, fade=0.4)
def _(n, i): return small(mix(*[(lev(bubbles((n, k), 0.10, 60, 900, 2200, lambda t: 1.0), -31), 0.14 * k) for k in range(3)], (lev(hush_(pipe(line(0.4, (0, hz('B5')), (0.4, hz('E6'))), 0.4, 0.4, 0.08, 0.2, 0.01, n), 3400), -34), 0.44)), 0.18)
@sound('quiet_moon_moth_tires', 1, CALL, fade=0.8)
def _(n, i):
    """Its wings will not bear anybody much longer: three beats that hurry, and a note that sinks."""
    p = [(lev(whoosh((n, k), 0.36, 140, 460, 0.4, 1.1, 0.3), -22), 0.27 * k) for k in range(3)]; d = 1.1; return small(mix(*p, (lev(hush_(pipe(line(d, (0, hz('B5')), (d, hz('E5'))), d, 0.35, 0.08, 0.5, 0.012, n), 3000), -26), 0.62)), 0.26)

@sound('quiet_stripe', 1, THING, fade=1.2)
def _(n, i):
    """A stripe is sewn on: a needle through cloth, a thread drawn tight, and two small notes that are pleased with it."""
    return small(mix((lev(tear(n, 0.10, 0.1), -30), 0.0), (lev(whoosh(n, 0.34, 1800, 3000, 0.5, 0.5, 0.1), -33), 0.08), (lev(tick(n, 900, 3600, 0.004), -29), 0.40), (lev(bell(hz('E5'), 1.3, 'musicbox', 1.1, 0.4, 0.002, 0.002, (n, 1)), -23), 0.42), (lev(bell(hz('B5'), 1.5, 'musicbox', 1.3, 0.4, 0.002, 0.002, (n, 2)), -23), 0.60)), 0.26)
