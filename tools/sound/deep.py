"""Deep Sleep: water without an end, brass and chain, an old woman who hums, a street where the lamps are lit, a whale that has forgotten its song. What is heard out in the water has
lost most of its heights already here; the places of the chapter (client DeepPlaces) take the rest and answer. The tune is the one tune of the mod, the lullaby."""
from .foley import *
from .speech import *
from .made import *
from .life import L, dust, foot, heart, song, copper
from .things import shimmer, clink, click, cork
from .dread import plate, helm, bone
from .air import both, gale, bed_, hold, bowls, glitter, strewn, spread, HOW, S
from .blocks import step, dig
from .kit import _saw, beast
from .music import Page, T1, T2, T3, pno, far_pno, box, cel, gls, bwl, hrp, bow, sing, SONG, _glide

def wet(x, cut=2600, w=0.30, tail=1.6): return inside(lp(x, cut, 1), 'deep', w, tail)
def links(name, d=1.2, n=10, f=620, thin=1.0):
    """Links as thick as a wrist, each falling on the one before: a dull blow, a short ring."""
    return scatter(name, n, d, lambda k: add(bell(f * 3.1 * float(seed((k, 'f')).uniform(0.7, 1.5)), 0.32, 'anvil', 0.13, 0.8, name=k) * 0.5, burst(k, (240, 0.8, 0.08, 1.0), (960, 0.9, 0.05, 0.7), (3100, 0.9, 0.03, 0.3)) * 0.7), thin=thin)
def running(name, d, k=20, f=1900):
    """The same chain when it runs: link after link, almost evenly."""
    return mix(*[(add(bell(f * float(seed((name, q)).uniform(0.7, 1.5)), 0.32, 'anvil', 0.13, 0.8, name=(name, q)) * 0.5, burst((name, q), (240, 0.8, 0.08, 1.0), (960, 0.9, 0.05, 0.7), (3100, 0.9, 0.03, 0.3)) * 0.7), q / k * (1 + 0.004 * float(seed((name, q, 't')).uniform(-1, 1))) + 0.006 * float(seed((name, q, 'u')).uniform(-1, 1)) + 0.006, float(seed((name, q, 'a')).uniform(0.5, 1.0))) for q in range(int(d * k))])
def ratchet(name, d, rate=15, f=1500, end=True):
    """A wheel with teeth, and what holds it."""
    r = seed((name, 'rat')); p = [(add(tick((name, k), 900, 5200, 0.003), knock((name, k), f * float(r.uniform(0.94, 1.06)), 0.8, 0.02, 'wood', 0.2) * 0.6), k / rate * float(r.uniform(0.96, 1.04)), float(r.uniform(0.6, 1.0))) for k in range(int(d * rate))]
    return mix(*p, *([(plate((name, 'e'), 760, 0.8, 0.10), d, 1.3)] if end else []))
def rising(name, d, f0, f1, env, width=0.8, air=0.2):
    """Water on the move: a wide low rush whose middle climbs or sinks."""
    return paint(d, lambda t, f: (hum(f, f0 * (f1 / f0) ** (t / d), width) + air * hum(f, f1 * 2.4, 0.9)) * np.interp(t, *zip(*env)) ** 1.2, (name, 'rush'), 1024) * 4
RING = dict(loop=S, q=1, low=6.0)                                                          # (what lies below is taken off after the ring is closed: only the very lowest, or its beginning would no longer meet its end)
DARK = dict(q=1)                                                                          # nothing high in them: fewer bits are not heard
def tune(line_, beat=0.5, up=0): return [(hz(w.split(':')[0]) * 2 ** (up / 12), float(w.split(':')[1]) * beat) for w in line_.split()]

# ------------------------------------------------------------------------------------------------------------------ the chain, and the bell on it

@sound('deep_rise', 1, CALL - 2, fade=0.8)
def _(n, i):
    """One wakes: far up somebody takes in the slack, and the whole sea goes down past one's ears."""
    return inside(mix((lev(links(n, 1.0, 11, 520), -25), 0), (lev(rising(n, 3.2, 170, 1500, ((0, 0), (0.5, 0.35), (2.5, 1), (3.2, 0))), -21), 0.25), (lev(bubbles(n, 3.0, 34, 240, 1500, lambda t: float(np.interp(t, [0, 2.2, 3.0], [0.2, 1, 0]))), -27), 0.3), (shimmer(n, ('A5', 'C6', 'E6', 'A6'), -28, 2.4, 0.17), 2.35)), 'sky', 0.3, 1.8)
@sound('deep_chain_run', 3, WORK, fade=0.3)
def _(n, i): d = 1.7 + 0.15 * i; return inside(lp(add(lev(running(n, d, 20 - 2 * i, 1880 + 230 * i), -23), lev(rising(n, d, 150, 170, ((0, 0), (0.2, 1), (d - 0.3, 0.9), (d, 0)), 0.7, 0.05), -33)), 4900, 1), 'deep', 0.17, 1.0)
def _(n, i): d = 1.5 + 0.2 * i; return wet(add(lev(links(n, d, 22 + 4 * i, 640 + 50 * i), -23), lev(rising(n, d, 150, 170, ((0, 0), (0.2, 1), (d - 0.3, 0.9), (d, 0)), 0.7, 0.05), -30)), 4200, 0.22, 1.0)
@sound('deep_chain_far', 4, SMALL - 3, fade=1.2, **DARK)
def _(n, i): return inside(lp(add(lev(links(n, 1.6 + 0.4 * i, 6 + 2 * i, 330 + 40 * i, 1.3), -22), lev(creak(n, 1.4, 7, 11, ((120, 12), (260, 12), (520, 10)), 0.4), -28)), 620, 1), 'deep', 1.0, 3.4)
@sound('deep_hull_groan', 5, CALL - 2, fade=0.7, **DARK)
def _(n, i):
    """The hull says what it bears: a sheet of brass as large as a room that gives by a hair, and a rivet or two."""
    d = (2.6, 3.1, 2.2, 2.9, 3.5)[i]; f0, f1 = ((25, 47), (44, 22), (22, 46), (36, 26), (18, 40))[i]; b = (320, 280, 300, 255, 290)[i]; a = creak(n, d, f0, f1, tuple((b * 2.2 ** k, 18) for k in range(5)), 0.46); x = line(d, (0, 74 - 3 * i), (d * 0.45, 63 - 2 * i), (d, 52)); m = sum(np.sin(TAU * h * np.cumsum(x) / SR) / h for h in (1, 2, 3)) * swell(d, d * 0.3, d * 0.4) * (0.6 + 0.4 * wander(d, 0.09, (n, 'sh')))
    return inside(mix((lev(a, -20), 0), (lev(m, -31), 0.05), *[(lev(plate((n, k_), 480 + 90 * k_, 0.7, 0.09), -31), d * (0.35 + 0.22 * k_)) for k_ in range(i % 3)]), 'well', 0.55, 1.6)
def _(n, i):
    """The hull says what it bears: a sheet of brass as large as a room that gives by a hair, and a rivet or two."""
    d = (2.6, 3.3, 2.2, 3.0, 3.7)[i]; k = 1 + 0.06 * (i % 3); a = creak(n, d, (7, 5, 9, 6, 4)[i], (13, 9, 6, 14, 10)[i], ((84 * k, 14), (171 * k, 16), (333 * k, 14), (610 * k, 12), (1050 * k, 10)), 0.5); x = T(d); g = line(d, (0, 78 - 3 * i), (d * 0.45, 66 - 2 * i), (d, 57)); m = sum(np.sin(TAU * h * np.cumsum(g) / SR) / h for h in (1, 2, 3)) * swell(d, d * 0.3, d * 0.4) * (0.6 + 0.4 * wander(d, 0.09, (n, 'sh')))
    return inside(mix((lev(a, -19), 0), (lev(m, -25), 0.05), *[(lev(plate((n, k_), 480 + 90 * k_, 0.7, 0.09), -30), d * (0.35 + 0.22 * k_)) for k_ in range(i % 3)]), 'well', 0.45, 1.4)
@sound('deep_bell_clang', 4, BIG - 6, fade=1.0, **DARK)
def _(n, i): f = hz(('D2', 'E2', 'C2', 'F2')[i]); return inside(lp(mix((lev(bell(f, 4.5, 'gong', 3.4, 0.75, 0.003, 0.002, n), -18), 0), (lev(bell(f * 2.02, 3.0, 'church', 2.2, 0.6, name=(n, 2)), -25), 0), (lev(burst(n, (72, 0.7, 0.35, 1.0), (270, 0.8, 0.16, 0.7), (950, 0.9, 0.07, 0.3)), -20), 0), (lev(links(n, 0.8, 5, 700), -29), 0.12)), 3400, 1), 'deep', 0.3, 2.4)
@sound('deep_bell_creak', 4, THING - 1, fade=0.3)
def _(n, i): d = 0.85 + 0.15 * i; f0, f1 = ((47, 31), (36, 12), (58, 32), (24, 44))[i]; b = (249, 257, 371, 215)[i]; return inside(lev(creak(n, d, f0, f1, tuple((b * 2.35 ** k, 11.5) for k in range(5)), 0.34), -22), 'well', 0.48, 1.0)
def _(n, i): d = 0.9 + 0.2 * i; return inside(add(lev(creak(n, d, 13 + 3 * i, 26 - 3 * i, ((205, 14), (468, 14), (965, 12), (1900, 10)), 0.4), -22), lev(creak((n, 2), d * 0.8, 8, 12, ((96, 10), (210, 10)), 0.4), -29)), 'well', 0.35, 0.9)
@sound('deep_bell_move', 1, AIR + 1, loop=2.0, q=2)
def _(n, i):
    """It goes: link after link through the gland, and the water along the hull."""
    d = 12.6 + 2.0; r = seed(n); g = mix(*[(add(bell(1950 * float(r.uniform(0.86, 1.16)), 0.32, 'anvil', 0.13, 0.8, name=(n, k)) * 0.45, burst((n, k), (170, 0.8, 0.10, 1.0), (760, 0.9, 0.05, 0.6), (2700, 0.9, 0.03, 0.25)) * 0.7), 0.21 * k + 0.012 * float(r.uniform(0, 1)), float(r.uniform(0.7, 1.0)) * (1.0 if k % 2 == 0 else 0.55)) for k in range(int(d / 0.21))], d=d)
    return mix((lev(spread(inside(lp(g, 2400, 1), 'well', 0.4)[:int(SR * d)]), -26), 0), (lev(gale(n, d, 240, 0.35, 0.9, 2.1), -27), 0), (lev(both(lambda s: bubbles((n, s), d, 7, 180, 700)), -36), 0), d=d)
@sound('deep_bell_lever', 3, THING - 1)
def _(n, i): return inside(mix((lev(creak(n, 0.16, 70, 34, ((520, 12), (1320, 12))), -29), 0), (lev(plate(n, 410 + 40 * i, 1.0, 0.14), -22), 0.13), (lev(knock(n, 170, 0.5, 0.16, 'wood', 1.0), -25), 0.13), (click(n, 1500 + 120 * i, -29), 0.21)), 'close', 0.45)
@sound('deep_bell_lamp', 2, SMALL + 1, fade=0.2)
def _(n, i): return inside(mix((click(n, 1250, -26), 0), (click((n, 2), 1900, -31), 0.05), (lev(paint(0.8, lambda t, f: (hum(f, 118, 0.10) + 0.6 * hum(f, 236, 0.08)) * np.interp(t, [0, 0.06, 0.25, 0.8], [0, 1, 0.45, 0]), n), -30), 0.06), (clink(n, hz(('E6', 'B5')[i]), -35, 0.5), 0.09)), 'close', 0.4)
@sound('deep_bell_arm', 2, THING, fade=0.2)
def _(n, i): return wet(mix((lev(ratchet(n, 1.5, 17 - 2 * i, 1300), -23), 0), (lev(creak(n, 1.4, 18, 34, ((330, 12), (760, 13), (1500, 12)), 0.35), -28), 0), (lev(links(n, 1.3, 9, 900), -29), 0.1), (lev(rising(n, 1.5, 240, 420, ((0, 0), (0.7, 1), (1.5, 0))), -31), 0)), 4600, 0.18, 0.9)

# ------------------------------------------------------------------------------------------------------------------ what a diver has in hand

@sound('deep_breath', 5, SMALL - 3, fade=0.2, **DARK)
def _(n, i):
    """One's own breath, and it is water."""
    a = 1.1 + 0.12 * i; return lp(mix((lev(breath(n, a, 'in', 480 + 30 * i, 1.1), -28), 0), (lev(breath((n, 2), 1.5, 'out', 400 + 25 * i, 1.1), -27), a + 0.15), (lev(bubbles(n, 1.5, 15 + 2 * i, 170, 640, lambda t: float(np.interp(t, [0, 0.3, 1.0, 1.5], [0, 1, 0.5, 0]))), -29), a + 0.25)), 2600, 1)
@sound('deep_film', 4, SMALL, fade=0.1)
def _(n, i): return inside(lp(mix((lev(squelch(n, 0.24, 380 + 50 * i), -27), 0), (lev(drop(n, 240 + 40 * i, 0.16, 0.9), -26), 0.03), (lev(rising(n, 0.5, 900, 260, ((0, 0), (0.05, 1), (0.5, 0))), -28), 0), (lev(bubbles(n, 0.5, 16, 500, 1700), -33), 0.1)), 5000, 1), 'glass', 0.12, 0.8)
@sound('deep_pick', 4, SMALL, fade=0.2)
def _(n, i): return halo(lp(mix((lev(sand(n, 0.35, 0.05, 0.3), -29), 0), (lev(drop(n, 420 + 70 * i, 0.10, 0.6), -28), 0.05), (lev(cloth(n, 0.25, 0.5), -31), 0.04), (lev(bell(hz(('A5', 'C6', 'D6', 'E6')[i]), 1.0, 'kalimba', 0.8, 0.6, name=n), -29), 0.09)), 4200, 1), 0.3, 'dream', 1.0)
@sound('deep_grass', 5, TINY + 2)
def _(n, i): d = 0.26 + 0.09 * (i % 3); return inside(lp(mix((lev(leaves(n, d, 0.55), -26), 0), (lev(leaves((n, 2), d * 0.8, 0.35), -29), d * 0.45), (lev(rising(n, d * 1.6, 260, 480, ((0, 0), (d * 0.6, 1), (d * 1.6, 0)), 0.8, 0.05), -27), 0)), 5000, 1), 'deep', 0.015, 0.4)
def _(n, i): return wet(mix((lev(leaves(n, 0.30 + 0.04 * i, 0.15), -26), 0), (lev(leaves((n, 2), 0.24, 0.1), -30), 0.12), (lev(dust(n, L(('E6', 'A6', 'G6', 'D6', 'C6')[i]), 0.9, 0.4), -37), 0.05)), 3000, 0.16, 0.6)
@sound('deep_clam_open', 3, SMALL, fade=0.2, **DARK)
def _(n, i): return wet(mix((lev(creak(n, 0.5 + 0.08 * i, 20, 38, ((330, 9), (810, 10), (1650, 9)), 0.4), -25), 0), (lev(knock(n, 420, 0.3, 0.06, 'wood', 0.5), -30), 0.02), (lev(bubbles(n, 0.7, 13, 420, 1400), -31), 0.3)), 4200, 0.2, 0.8)
@sound('deep_clam_shut', 3, THING - 2)
def _(n, i): return wet(mix((lev(knock(n, 235 - 15 * i, 0.6, 0.14, 'wood', 1.0), -21), 0), (lev(burst(n, (110, 0.7, 0.14, 1.0), (640, 0.9, 0.06, 0.6), (2300, 0.9, 0.03, 0.3)), -23), 0), (lev(crumbs(n, 7, 0.2, 900, 3600), -31), 0.02), (lev(bubbles(n, 0.5, 20, 300, 1200, lambda t: 1 - t / 0.5), -29), 0.04)), 4600, 0.2, 0.8)
@sound('deep_pearl', 2, THING - 2, fade=0.5)
def _(n, i): return halo(mix((lev(crumbs(n, 12, 0.18, 1800, 7000, 0.004), -29), 0), (lev(burst(n, (620, 0.8, 0.04, 1.0), (2600, 0.8, 0.03, 0.6)), -28), 0), (lev(reverse(bell(hz('B5'), 0.5, 'glass', 0.6, 0.7, name=n)), -31), 0.02), (lev(bell(hz(('B5', 'A5')[i]), 2.6, 'glass', 2.2, 0.6, 0.002, 0.004, n), -26), 0.5), (lev(bell(hz(('E6', 'D6')[i]), 2.4, 'glass', 2.0, 0.6, 0.002, 0.004, (n, 2)), -28), 0.66)), 0.4, 'dream', 1.8)
@sound('deep_buoy', 4, THING - 2, fade=0.6)
def _(n, i):
    """A bell that the water rings when it likes."""
    f = 617 * (1, 0.994, 1.006, 1.0)[i]; r = seed(n); h = lambda k, db: lev(add(bell(f, 4.4, 'church', 3.0, 0.62, 0.0016, 0.0008, (n, k)), bell(f * 1.004, 3.2, 'chime', 2.4, 0.62, name=(n, k, 2)) * 0.25, burst((n, k), (900, 0.8, 0.03, 1.0), (2600, 0.9, 0.02, 0.6)) * 0.15), db)
    return inside(lp(mix((h(0, -22 - 2 * (i % 2)), 0), (h(1, -26), float(r.uniform(0.8, 1.2))), (lev(rising(n, 1.6, 320, 260, ((0, 0), (0.7, 1), (1.6, 0)), 0.9), -37), 0.1), (lev(creak(n, 0.4, 14, 20, ((420, 11), (930, 11))), -38), 0.3)), 6500, 1), 'far', 0.16, 1.2)
def _(n, i):
    """A bell that the water rings when it likes."""
    f = hz('F#4') * (1, 0.994, 1.006, 1.0)[i]; r = seed(n); return inside(mix((lev(bell(f, 3.0, 'church', 2.2, 0.75, 0.002, 0.0012, n), -23 - 2 * (i % 2)), 0), (lev(bell(f, 2.6, 'church', 2.0, 0.7, 0.002, 0.0012, (n, 2)), -28), float(r.uniform(0.7, 1.2))), (lev(rising(n, 1.6, 320, 260, ((0, 0), (0.7, 1), (1.6, 0)), 0.9), -34), 0.1), (lev(creak(n, 0.4, 14, 20, ((420, 11), (930, 11))), -36), 0.3)), 'far', 0.18, 1.2)
@sound('deep_tray', 2, SMALL)
def _(n, i): return inside(mix((lev(paper(n, 0.22, 0.45), -28), 0), (lev(splash(n, 0.35, 0.05), -29), 0.14), (clink(n, 1700 + 160 * i, -35, 0.2), 0.16), (lev(rising(n, 0.6, 700, 500, ((0, 0), (0.15, 1), (0.6, 0)), 0.7), -34), 0.2)), 'room', 0.3)
@sound('deep_develop', 2, SMALL + 1, fade=0.4)
def _(n, i): return halo(mix((lev(pour(n, 0.7, 520, 900), -28), 0), (lev(bubbles(n, 1.4, 9, 380, 1100), -33), 0.3), (lev(reverse(dust(n, L(*(('E6', 'C6', 'A5'), ('D6', 'B5', 'G5'))[i]), 1.2, 0.4, 0.9, gap=0.2)), -30), 0.5)), 0.28, 'dream', 1.0)
@sound('deep_shutter', 2, THING - 2)
def _(n, i): return inside(mix((lev(knock((n, 1), 900 + 300 * i, 0.9, 0.022, 'wood', 0.2), -24), 0), (lev(burst(n, (640, 0.7, 0.03, 1.0), (2300, 0.8, 0.02, 0.7)), -28), 0.05), (lev(knock((n, 2), 1150, 0.9, 0.024, 'wood', 0.2), -25), 0.105 + 0.02 * i), (lev(ratchet((n, 3), 0.42, 52, 2600, False), -33), 0.24)), 'close', 0.35)
def _(n, i): return inside(mix((click(n, 2300, -27), 0), (lev(ratchet(n, 0.08, 60, 2600, False), -33), 0.02), (lev(burst(n, (420, 0.7, 0.03, 1.0), (1500, 0.8, 0.02, 0.7)), -26), 0.09), (click((n, 2), 1500, -26), 0.13 + 0.03 * i), (lev(creak(n, 0.35, 120, 60, ((2600, 16), (4300, 16)), 0.15), -39), 0.16)), 'close', 0.4)
@sound('deep_shell', 2, CALL - 1, fade=0.8, **DARK)
def _(n, i):
    """A song that has stayed in a shell, and one's own breath behind it."""
    d = 3.0; g = line(d, (0, hz('C3')), (0.35, hz('D3')), (1.7, hz('D3') * 1.004), (2.3, hz(('A3', 'G3')[i])), (d, hz(('G3', 'E3')[i]))); y = pipe(g, d, 0.5, 0.22, 0.7, 0.004, n) + 0.5 * throat(cords(g, d, 0.012, 0.10, 0, 0.3, n), [(0, 'u'), (1.6, 'o'), (d, 'u')], 1.6) * swell(d, 0.4, 0.7)
    return mix((lev(inside(y, 'deep', 0.35, 2.4), -20), 0), (lev(breath(n, 0.5, 'out', 900), -31), 0), (lev(song((n, 'far'), ((0, hz('D2')), (1.6, hz('A2')), (3.0, hz('G2')), (4.2, hz('D2'))), 4.2, 0.2, 0, 0.9), -28), 1.6))
@sound('deep_umbrella', 2, THING - 3)
def _(n, i): d = 0.20 + 0.02 * i; return inside(mix((lev(knock(n, 1700, 0.85, 0.022, 'wood', 0.1), -36), 0), (lev(whoosh(n, d, 430, 1120, 0.7, 0.95), -25), 0.02), (lev(cloth(n, 0.20, 0.27, 0.02), -18), d * 0.75), (lev(burst(n, (170, 0.8, 0.09, 1.0), (620, 0.9, 0.05, 0.7), (2200, 0.9, 0.03, 0.3)), -29), d * 0.78), *[(lev(knock((n, k), 2300 + 180 * k, 0.85, 0.02, 'wood', 0.1), -39), d * 0.6 + 0.02 * k) for k in range(6)]), 'close', 0.3)
def _(n, i): return inside(mix((click(n, 1700, -30), 0), (lev(whoosh(n, 0.24, 300, 1100, 0.6, 0.9), -25), 0.02), (lev(cloth(n, 0.16, 0.4, 0.02), -23), 0.17), *[(click((n, k), 2300 + 180 * k, -34), 0.15 + 0.022 * k) for k in range(5)]), 'close', 0.3)
@sound('deep_toy', 3, SMALL + 2, fade=0.5)
def _(n, i):
    """A tin fish wound up: it knows a bar of the tune and no more."""
    q = ((('E5', 0), ('G5', 1), ('E5', 2), ('D5', 3)), (('C5', 0), ('A4', 1), ('C5', 2), ('D5', 3), ('E5', 4)), (('E5', 0), ('G5', 1), ('A5', 2), ('G5', 3)))[i]; return inside(mix((lev(ratchet(n, 0.5, 26, 2100, False), -32), 0), *[(lev(bell(hz(a) * 2 * (1 + 0.004 * k), 1.6, 'musicbox', 1.0, 0.9, 0.002, name=(n, k)), -26 - 0.7 * k), 0.62 + b * 0.27 * (1 + 0.05 * k)) for k, (a, b) in enumerate(q)], (lev(ratchet((n, 2), 1.3, 11, 2900, False), -41), 0.6)), 'close', 0.4)
@sound('deep_dome_up', 1, BIG - 6, fade=1.0)
def _(n, i):
    """It unfolds: rib after rib knocks into its place, the air comes roaring in, and the glass stands and rings."""
    return inside(mix((lev(links(n, 0.9, 9, 760), -29), 0), *[(lev(plate((n, k), 300 * 2 ** (k * 2 / 12), 1.0, 0.18), -27), 0.25 + 0.21 * k) for k in range(7)], (lev(rising(n, 2.5, 420, 900, ((0, 0), (1.9, 1), (2.25, 0.5), (2.5, 0)), 0.9, 0.3), -20), 0.1), (lev(bubbles(n, 2.3, 52, 230, 1500, lambda t: float(np.interp(t, [0, 1.5, 2.3], [0.3, 1, 0]))), -18), 0.2), (lev(bell(hz('E4'), 3.6, 'bowl', 3.2, 0.7, 0.002, 0.02, n), -28), 2.0), (lev(bell(hz('B4'), 3.0, 'glass', 2.6, 0.6, 0.002, 0.01, n), -31), 2.08)), 'hall', 0.13, 1.4)
def _(n, i):
    """It unfolds: rib after rib knocks into its place, the air comes roaring in, and the glass stands and rings."""
    return inside(mix((lev(links(n, 0.9, 9, 760), -27), 0), *[(lev(plate((n, k), 300 * 2 ** (k * 2 / 12), 1.0, 0.18), -23), 0.25 + 0.21 * k) for k in range(7)], (lev(rising(n, 2.6, 240, 1500, ((0, 0), (1.9, 1), (2.3, 0.5), (2.6, 0)), 0.9, 0.3), -20), 0.1), (lev(bubbles(n, 2.2, 45, 260, 1600, lambda t: float(np.interp(t, [0, 1.6, 2.2], [0.3, 1, 0]))), -27), 0.2), (lev(bell(hz('E4'), 3.6, 'bowl', 3.2, 0.7, 0.002, 0.02, n), -24), 2.1), (lev(bell(hz('B4'), 3.0, 'glass', 2.6, 0.6, 0.002, 0.01, n), -27), 2.18)), 'hall', 0.25, 1.4)
@sound('deep_dome_down', 1, BIG - 8, fade=0.6)
def _(n, i): return inside(mix((lev(rising(n, 1.9, 1100, 220, ((0, 0), (0.15, 1), (1.4, 0.7), (1.9, 0)), 0.9, 0.3), -21), 0), (lev(bubbles(n, 1.9, 52, 200, 1300, lambda t: 1 - t / 2), -20), 0), *[(lev(plate((n, k), 520 * 2 ** (-k * 2 / 12), 0.9, 0.12), -27), 0.35 + 0.17 * k) for k in range(6)], (lev(cloth(n, 0.4, 0.3), -29), 1.2), (lev(knock(n, 150, 0.5, 0.2, 'wood', 1.0), -24), 1.5)), 'deep', 0.14, 1.2)
def _(n, i): return inside(mix((lev(rising(n, 1.9, 1300, 180, ((0, 0), (0.15, 1), (1.4, 0.7), (1.9, 0)), 0.9, 0.3), -22), 0), (lev(bubbles(n, 1.8, 40, 200, 1300, lambda t: 1 - t / 1.9), -27), 0), *[(lev(plate((n, k), 520 * 2 ** (-k * 2 / 12), 0.9, 0.12), -25), 0.35 + 0.17 * k) for k in range(6)], (lev(cloth(n, 0.4, 0.3), -29), 1.2), (lev(knock(n, 150, 0.5, 0.2, 'wood', 1.0), -23), 1.5)), 'deep', 0.2, 1.4)
@sound('deep_passage', 1, BIG - 7, fade=0.7)
def _(n, i): return inside(mix(*[(lev(add(plate((n, k), 380 + 22 * k, 1.0, 0.22), bell(hz('A3') * (1 + 0.004 * k), 1.0, 'anvil', 0.7, 0.6, name=(n, k)) * 0.3), -21 - 1.6 * k), 0.27 * k) for k in range(6)], (lev(rising(n, 1.9, 320, 700, ((0, 0), (1.2, 1), (1.9, 0)), 0.8), -27), 0.1), (lev(bubbles(n, 1.7, 26, 300, 1200), -31), 0.2)), 'well', 0.4, 1.0)
@sound('deep_net_swing', 3, SMALL)
def _(n, i): return wet(add(lev(whoosh(n, 0.42 + 0.04 * i, 170, 760, 0.5, 1.0, 0.05), -24), lev(cloth(n, 0.35, 0.4), -31)), 2400, 0.14, 0.6)
@sound('deep_net_catch', 3, SMALL + 2, fade=0.2)
def _(n, i): return wet(mix((lev(whoosh(n, 0.26, 240, 900, 0.7, 0.9, 0.05), -26), 0), (lev(paper(n, 0.3, 0.7), -25), 0.18), (lev(leaves(n, 0.3, 0.2), -29), 0.2), (lev(bubbles(n, 0.5, 22, 400, 1500), -30), 0.18), (shimmer(n, (('E6', 'A6'), ('D6', 'G6'), ('C6', 'E6'))[i], -32, 1.0, 0.1), 0.3)), 5200, 0.16, 0.8)
@sound('deep_bundle', 3, SMALL, fade=0.6, **DARK)
def _(n, i):
    """As one would whistle for somebody through the dark, and wait."""
    a, b = (('E5', 'D5'), ('D5', 'E5'), ('E5', 'A4'))[i]; return inside(mix((lev(cloth(n, 0.4, 0.7), -34), 0), (lev(pipe(hz(a), 0.55, 0.6, 0.10, 0.22, 0.008, n), -26), 0.25), (lev(pipe(hz(b), 0.95, 0.6, 0.10, 0.5, 0.008, (n, 2)), -27), 0.85)), 'deep', 0.6, 2.4)
@sound('deep_tick', 4, TINY)
def _(n, i): return inside(mix((lev(knock(n, (980, 760)[i % 2], 0.7, 0.028, 'wood', 0.35), -26), 0), (lev(thud(n, 120, 0.06), -34), 0), (clink(n, 3100, -45, 0.12), 0.004)), 'wood', 0.5)
@sound('deep_flaps', 3, WORK - 1, fade=0.1)
def _(n, i):
    """The board of a station turning its leaves over, till each has found its word."""
    r = seed(n); t = 0.0; p = []; d = 1.5 + 0.25 * i
    while t < d: p.append((add(tick((n, round(t, 4)), 700, 3800, 0.003), burst((n, round(t, 4)), (520, 0.8, 0.02, 0.8), (1500, 0.8, 0.012, 0.5)) * 0.8), t, float(r.uniform(0.4, 1.0)) * (1 - 0.5 * t / d))); t += float(r.exponential(0.016)) * (1 + 4 * max(0, t / d - 0.6)) + 0.004
    return inside(mix(*p, (lev(knock(n, 340, 0.5, 0.07, 'wood', 0.8), -30), d + 0.02)), 'hall', 0.35, 1.0)

# ------------------------------------------------------------------------------------------------------------------ hands, and what they are laid on

@sound('deep_stroke', 6, TINY + 1)
def _(n, i):
    """An arm goes through the water, and the water closes after it."""
    d = 0.55 + 0.05 * (i % 3); return wet(mix((lev(rising(n, d, 210 + 25 * i, 520 - 30 * i, ((0, 0), (d * 0.35, 1), (d * 0.6, 0.5), (d, 0)), 0.8, 0.06), -25), 0), (lev(bubbles(n, d, 7 + 2 * (i % 3), 170, 700, lambda t: float(np.interp(t, [0, d * 0.4, d], [0.1, 1, 0.2]))), -33), 0.05)), 2200, 0.12, 0.6)
@sound('deep_under', 2, SMALL, fade=0.3)
def _(n, i):
    """The water shuts over one's ears."""
    return lp(mix((lev(splash(n, 0.7, 0.94 - 0.3 * i), -27), 0), (lev(rising(n, 1.3, 2250 - 900 * i, 360, ((0, 0), (0.06, 1), (0.5, 0.5), (1.3, 0))), -27), 0.02), (lev(bubbles(n, 1.3, 56 - 12 * i, 150, 900, lambda t: 1 - t / 1.3), -27), 0.08), (lev(thud(n, 58, 0.4, 0.5), -36), 0.05)), 3800, 1)
def _(n, i):
    """The water shuts over one's ears."""
    return lp(mix((lev(splash(n, 0.5, 0.3), -29), 0), (lev(rising(n, 1.1, 1500, 170, ((0, 0), (0.06, 1), (0.5, 0.5), (1.1, 0))), -25), 0.02), (lev(bubbles(n, 1.0, 26, 190, 900, lambda t: 1 - t), -28), 0.08), (lev(thud(n, 58, 0.4, 0.5), -29), 0.05)), 1500 + 200 * i, 1)
@sound('deep_out', 2, SMALL, fade=0.2)
def _(n, i): return mix((lev(rising(n, 0.55, 190, 1700, ((0, 0), (0.3, 1), (0.55, 0)), 0.8, 0.3), -27), 0), (lev(splash(n, 0.4, 0.15), -28), 0.24), (lev(scatter(n, 7, 0.7, lambda k: drop(k, float(seed(k).uniform(700, 2100)), 0.045), thin=0.9), -33), 0.35))
@sound('deep_hatch_open', 2, WORK, fade=0.3)
def _(n, i): return inside(mix((lev(ratchet(n, 0.42, 21 + 2 * i, 1200, False), -28), 0), (lev(plate(n, 390 + 30 * i, 0.8, 0.12), -24), 0.46), (lev(puff(n, 0.4, 330, 0.5), -27), 0.48), (lev(creak(n, 0.75, 27, 53, tuple((207 * 2.49 ** k, 15.5) for k in range(4)), 0.35), -24), 0.5)), 'well', 0.45, 0.9)
def _(n, i): return inside(mix((lev(ratchet(n, 0.42, 21 + 2 * i, 1200, False), -26), 0), (lev(creak(n, 0.5, 22, 40, ((240, 13), (560, 14), (1240, 12)), 0.35), -27), 0.05), (lev(plate(n, 390 + 30 * i, 0.8, 0.12), -24), 0.46), (lev(puff(n, 0.4, 330, 0.5), -26), 0.48), (lev(creak((n, 2), 0.6, 12, 26, ((170, 12), (410, 13), (900, 11)), 0.35), -27), 0.52)), 'well', 0.3, 0.8)
@sound('deep_hatch_shut', 2, WORK + 1, fade=0.3)
def _(n, i): return inside(mix((lev(creak(n, 0.55, 53, 27, tuple(((207 + 18 * i) * 2.49 ** k, 15.5) for k in range(4)), 0.35), -26), 0), (lev(plate(n, 353 + 40 * i, 1.0, 0.18), -22), 0.5), (lev(burst(n, (126, 0.7, 0.2, 1.0), (440, 0.8, 0.10, 0.6), (1500, 0.9, 0.04, 0.25)), -21), 0.5), (lev(ratchet(n, 0.3, 24, 1150, False), -31), 0.66), (lev(plate((n, 2), 740, 0.7, 0.05), -28), 0.96)), 'well', 0.45, 0.9)
def _(n, i): return inside(mix((lev(creak(n, 0.35, 28, 14, ((170, 12), (410, 13), (900, 11)), 0.35), -28), 0), (lev(plate(n, 250 + 20 * i, 1.0, 0.22), -21), 0.32), (lev(burst(n, (95, 0.7, 0.2, 1.0), (340, 0.8, 0.10, 0.6)), -21), 0.32), (lev(ratchet(n, 0.32, 24, 1150, False), -28), 0.52), (lev(plate((n, 2), 540, 0.7, 0.05), -29), 0.86)), 'well', 0.3, 0.8)
@sound('deep_suit_on', 2, WORK)
def _(n, i): return inside(mix((lev(cloth(n, 0.45, 0.35), -24), 0), (lev(plate(n, 520 + 60 * i, 0.7, 0.10), -26), 0.26), (lev(burst(n, (110, 0.8, 0.10, 1.0), (420, 0.9, 0.05, 0.5)), -26), 0.26), *[(clink((n, k), 1900 + 260 * k, -34, 0.09), 0.42 + 0.075 * k) for k in range(3)]), 'close', 0.35)
@sound('deep_scratch', 3, SMALL)
def _(n, i):
    """A name, one letter after another, into brass."""
    r = seed(n); t = 0.0; p = []
    for k in range(5 + i): d = 0.2 * float(r.uniform(0.6, 1.3)); f = 190 - 40 * (k % 3); p.append((add(lev(noise(d, (n, k), 2800, 10000) * swell(d, 0.01, 0.03), -25), lev(creak((n, k), d, f, f * 1.4, ((3300, 7), (5300, 7)), 0.08), -22)), t, float(r.uniform(0.5, 1.0)))); t += d + 0.03 * float(r.uniform(0.6, 1.6))
    return inside(mix((lev(mix(*p), -25), 0), (lev(cloth(n, t, 0.7), -40), 0)), 'close', 0.35)
def _(n, i):
    """A name, one letter after another, into brass."""
    r = seed(n); t = 0.0; p = []
    for k in range(6 + i): d = float(r.uniform(0.05, 0.12)); p.append((mix((noise(d, (n, k), 2300, 6800) * swell(d, 0.01, 0.03), 0, 0.5), (creak((n, k), d, 330, 480, ((2700, 22), (4300, 20)), 0.08), 0, 0.5)), t, float(r.uniform(0.5, 1.0)))); t += d + float(r.uniform(0.02, 0.07))
    return inside(mix((lev(mix(*p), -25), 0), (lev(cloth(n, t, 0.7), -36), 0)), 'close', 0.35)
@sound('deep_letter', 3, SMALL)
def _(n, i): return inside(mix((lev(paper(n, 0.34 + 0.05 * i, 0.35), -26), 0), (lev(drop(n, 640 + 90 * i, 0.05), -38), 0.2), (lev(paper((n, 2), 0.22, 0.25), -31), 0.24)), 'close', 0.3)
@sound('deep_rap', 3, SMALL)
def _(n, i):
    """Knuckles on a shell as large as a table, and it is not empty."""
    return wet(mix(*[(lev(add(knock((n, k), 470 + 30 * i, 0.6, 0.05, 'wood', 0.8), burst((n, k), (180, 0.7, 0.09, 1.0), (900, 0.8, 0.04, 0.4)) * 0.7), -23 - k), 0.17 * k) for k in range(2 + i % 2)], (lev(bubbles(n, 0.4, 9, 300, 900), -34), 0.4)), 4200, 0.2, 0.7)
@sound('deep_cups', 4, SMALL - 1)
def _(n, i):
    """China that is set a little aside."""
    r = seed(n); return inside(mix(*[(lev(add(bell(float(r.uniform(1450, 5000)), 0.85, 'glass', 0.30, 0.7, 0.003, 0.0006, (n, k)), burst((n, k), (540, 0.8, 0.04, 1.0), (1830, 0.8, 0.03, 0.6)) * 0.95), -26 - 2 * k), (0.052 + 0.012 * i) * k * float(r.uniform(0.7, 1.4))) for k in range(3 + i % 3)]), 'close', 0.35)
def _(n, i):
    """China that is set a little aside."""
    r = seed(n); return inside(mix(*[(lev(add(bell(float(r.uniform(1300, 2700)), 0.4, 'chime', 0.14, 0.6, name=(n, k)), burst((n, k), (420, 0.8, 0.04, 1.0), (1500, 0.8, 0.03, 0.6)) * 0.9), -26 - 2 * k), 0.0 if k == 0 else 0.05 + 0.09 * k * float(r.uniform(0.7, 1.2))) for k in range(2 + i % 3)], (lev(knock(n, 300, 0.4, 0.06, 'wood', 0.9), -31), 0.03)), 'close', 0.4)
@sound('deep_wheel', 2, THING - 1, fade=0.2)
def _(n, i): d = 1.1 + 0.25 * i; b = 253 + 60 * i; return inside(mix((lev(creak(n, d, 61 + 9 * i, 80, ((b, 13.5), (b * 2.35, 14.5), (b * 5, 13.5)), 0.17), -24), 0), *[(lev(knock((n, k), 520 - 20 * k, 0.5, 0.05, 'wood', 0.5), -30), 0.1 + 0.15 * k * (1 + 0.05 * k)) for k in range(7)]), 'wood', 0.4)
def _(n, i): d = 1.1 + 0.2 * i; return inside(mix((lev(creak(n, d, 17, 9, ((260, 10), (610, 11), (1300, 10)), 0.4), -24), 0), *[(lev(knock((n, k), 520 - 30 * k, 0.5, 0.05, 'wood', 0.5), -29 - k), 0.12 + 0.15 * k * (1 + 0.12 * k)) for k in range(5)]), 'wood', 0.4)

# ------------------------------------------------------------------------------------------------------------------ memory

@sound('deep_memory_fade', 3, SMALL + 1, fade=0.5, **DARK)
def _(n, i): return inside(lp(mix((lev(reverse(dust(n, L(*(('A5', 'C6', 'D6', 'E6'), ('G5', 'A5', 'C6', 'E6'), ('E5', 'A5', 'B5', 'D6'))[i]), 1.7, 0.4, 1.1, gap=0.24)), -27), 0), (lev(breath(n, 1.4, 'in', 620), -32), 0.2), (lev(drop(n, 300, 0.14, -0.4), -29), 1.72)), 2600, 1), 'deep', 0.35, 1.8)
@sound('deep_memory_back', 3, SMALL + 2, fade=0.6)
def _(n, i): return halo(mix((lev(dust(n, L(*(('E5', 'A5', 'C6', 'E6'), ('D5', 'G5', 'A5', 'D6'), ('C5', 'E5', 'G5', 'C6'))[i]), 1.8, 0.4, 1.2, gap=0.13), -26), 0.1), (lev(rising(n, 0.9, 260, 700, ((0, 0), (0.6, 1), (0.9, 0)), 0.7), -34), 0), (lev(bubbles(n, 0.8, 9, 500, 1300), -36), 0)), 0.35, 'dream', 1.6)
@sound('deep_memory_gone', 1, BIG - 6, fade=1.6, **DARK)
def _(n, i):
    """The tune is still there for a bar, and runs down; what was up falls past one."""
    a = mix(*[(piano(hz(q), 2.6, 0.3, None, 0.9, (n, k)), t * 0.42) for k, (q, t) in enumerate((('E4', 0), ('G4', 1), ('E4', 2), ('D4', 3), ('C4', 5), ('A3', 6)))], d=5.2); a = faster(a, line(5.2, (0, 1.0), (1.6, 0.96), (4.2, 0.42), (5.2, 0.30))); a = lp(fit(a, int(SR * 6.0)), 1500, 1) * line(6.0, (0, 1), (4.0, 0.8), (6.0, 0))
    return inside(mix((lev(a, -20), 0), (lev(rising(n, 4.4, 1300, 90, ((0, 0), (1.4, 0.4), (3.0, 1), (4.4, 0)), 0.9), -20), 0.8), (lev(bubbles(n, 3.2, 34, 160, 900, lambda t: float(np.interp(t, [0, 2.0, 3.2], [0.1, 1, 0]))), -25), 1.6), (lev(heart(n, 0, 50, 0.34), -21), 3.2), (lev(heart((n, 2), 0, 46, 0.42), -25), 4.6)), 'deep', 0.35, 2.0)
@sound('deep_way', 1, THING, fade=0.8)
def _(n, i): return halo(mix(*[(lev(bell(hz(q), 2.2, 'celesta', 1.8, 0.7, name=(n, k)), -25 - 1.1 * k), 0.13 * k) for k, q in enumerate(('E5', 'G5', 'E5', 'D5', 'C5', 'A4', 'C5', 'D5', 'E5'))], (lev(whoosh(n, 1.4, 420, 1700, 0.35, 0.8), -31), 0.05)), 0.4, 'dream', 2.0)
@sound('deep_gift', 1, CALL - 2, fade=1.4)
def _(n, i):
    """Something is known from now on."""
    return inside(mix((lev(add(*[choir(hz(q), 4.2, 'o', 5, 1.4, 2.0, 0.07, (n, q)).mean(axis=0) for q in ('A2', 'E3', 'C4')]), -24), 0), (lev(bell(hz('A3'), 4.6, 'bowl', 4.2, 0.6, 0.002, 0.08, n), -24), 0.9), *[(lev(bell(hz(q), 3.0, 'glass', 2.6, 0.6, 0.002, 0.01, (n, k)), -25 - k), 1.3 + 0.32 * k) for k, q in enumerate(('C5', 'D5', 'C5'))], (lev(rising(n, 2.0, 180, 520, ((0, 0), (1.4, 1), (2.0, 0))), -31), 0)), 'dream', 0.45, 2.2)
@sound('deep_stream_fall', 1, CALL - 3, fade=0.9)
def _(n, i): return inside(mix((lev(rising(n, 3.4, 1500, 170, ((0, 0), (0.5, 1), (2.6, 0.9), (3.4, 0)), 0.8, 0.3), -21), 0), (lev(bubbles(n, 3.0, 26, 260, 1500), -28), 0.2), (lev(reverse(dust(n, L('A4', 'C5', 'E5', 'A5', 'C6', 'E6'), 2.4, 0.4, 1.0, gap=0.3)), -29), 0.3), (lev(choir(hz('A3'), 3.0, 'u', 4, 1.0, 1.4, 0.2, n).mean(axis=0), -31), 0.2)), 'dream', 0.4, 2.0)
@sound('deep_veil', 2, THING - 3, fade=0.8, **DARK)
def _(n, i): return lp(mix((lev(rising(n, 2.6, 900, 200, ((0, 0), (1.0, 1), (2.6, 0)), 1.0, 0.1), -25), 0), (lev(reverse(breath(n, 1.6, 'out', 500, 1.4)), -30), 0.1), (lev(thud(n, 52, 0.6, 0.6), -30), 1.0)), 3000, 1)

# ------------------------------------------------------------------------------------------------------------------ the ferrywoman: old, and in no hurry

@sound('deep_ferry_hum', 3, VOICE - 5, fade=0.4)
def _(n, i): return inside(lp(hummed(tune((T1, T2, T3)[i], 0.52, -12), 'she', n, 0.05), 3200, 1), 'room', 0.25)
@sound('deep_ferry_talk', 7, VOICE - 1)
def _(n, i): return inside(babble(n, 5 + (i * 3) % 5, 'old', 'she', 1.13 + 0.02 * (i % 3), 1.10, 0.3), 'room', 0.22)
@sound('deep_ferry_cross', 3, VOICE)
def _(n, i): return inside(mix(*[(lev(burst((n, k), (1500, 0.35, 0.018, 1.0), (3300, 0.5, 0.012, 0.6), (520, 0.5, 0.02, 0.3)), -23), 0.24 * k) for k in range(2 + i % 2)], (babble(n, 1, 'old', 'she', 1.14, 1.2, shut=(0.8, 0.3, 0.7)[i], ipa=('mˈʊm.', 'nˈɑː.', 'hˈʊm.')[i]), 0.62 + 0.24 * (i % 2), 0.9)), 'room', 0.2)
@sound('deep_ferry_work', 4, WORK + 2, fade=0.2)
def _(n, i): f = 640 + 35 * i; h = lambda k, db: mix((lev(bell(f, 1.0, 'anvil', 0.5, 0.8, 0.002, 0.0006, (n, k)), db - 3), 0), (lev(burst((n, k), (170, 0.8, 0.12, 1.0), (760, 0.9, 0.06, 0.7), (3000, 0.9, 0.03, 0.3)), db), 0)); return inside(mix((h(0, -20), 0), (h(1, -22), 0.34 + 0.05 * i), *([(h(2, -21), 0.78)] if i % 2 else [(lev(ratchet(n, 0.3, 22, 1700), -30), 0.75)])), 'well', 0.3, 0.8)
@sound('deep_needles', 5, TINY + 2)
def _(n, i):
    r = seed(n); t = np.cumsum(r.uniform(0.09, 0.19, 5 + i % 3)); return inside(mix(*[(lev(add(knock((n, k), float(r.uniform(1700, 2500)), 0.8, 0.016, 'wood', 0.05), tick((n, k), 2000, 8000, 0.002) * 0.3), -27 - float(r.uniform(0, 5))), float(q)) for k, q in enumerate(t)], (lev(cloth(n, 0.6, 0.8), -38), 0.1)), 'close', 0.35)

# ------------------------------------------------------------------------------------------------------------------ the lamplighter: a jellyfish with a flame in it

@sound('deep_jelly_ambient', 4, SMALL - 1, fade=0.8, **DARK)
def _(n, i): a = hz(('E6', 'F6', 'D6', 'G6')[i]); t = 2.6 - 0.15 * i; return inside(lp(mix((lev(bell(a, t, 'glass', t * 0.85, 0.4, 0.004, 0.21, n), -26), 0), (lev(bell(a * 1.7818, t * 0.9, 'glass', t * 0.7, 0.3, 0.004, 0.27, (n, 2)), -31), 0.45), (lev(rising(n, 1.6, 190, 330, ((0, 0), (0.9, 1), (1.6, 0)), 0.6, 0), -34), 0)), 3600, 1), 'deep', 0.75, 2.0)
def _(n, i): a, b = (('E5', 'B5'), ('G5', 'D6'), ('A5', 'E6'), ('D5', 'A5'))[i]; return inside(lp(mix((lev(bell(hz(a), 2.8, 'glass', 2.4, 0.4, 0.004, 0.14, n), -26), 0), (lev(bell(hz(b), 2.4, 'glass', 2.0, 0.3, 0.004, 0.18, (n, 2)), -31), 0.45), (lev(rising(n, 1.6, 190, 330, ((0, 0), (0.9, 1), (1.6, 0)), 0.6, 0), -31), 0)), 3600, 1), 'deep', 0.5, 2.0)
@sound('deep_jelly_sting', 3, HURT - 1, fade=0.1)
def _(n, i): return wet(mix((lev(grains(0.30, lambda t: 260 * (1 - t / 0.3), lambda r, t: ring(noise(0.004, (n, round(t, 5)), 900, 10000), float(r.uniform(1500, 5200)), 3.0) * die(0.004, 0.003), (n, 'zap')), -21), 0), (lev(thud(n, 90, 0.12), -25), 0), (lev(bell(hz(('F6', 'E6', 'F#6')[i]), 0.8, 'glass', 0.5, 0.9, 0.006, name=n), -28), 0.01), (lev(bell(hz(('F#6', 'F6', 'G6')[i]), 0.8, 'glass', 0.5, 0.9, 0.006, name=(n, 2)), -29), 0.02)), 6500, 0.2, 0.8)
@sound('deep_jelly_hurt', 3, HURT - 4, fade=0.2)
def _(n, i): f = hz(('E6', 'D6', 'C6')[i]); return wet(mix((lev(bell(f, 0.7, 'glass', 0.45, 0.8, 0.008, 0.004, n), -24), 0), (lev(bell(f * 0.89, 0.8, 'glass', 0.5, 0.7, 0.008, 0.004, (n, 2)), -26), 0.09), (lev(puff(n, 0.2, 520, 0.2), -27), 0), (lev(bubbles(n, 0.4, 18, 500, 1500), -32), 0.03)), 5200, 0.25, 0.9)
@sound('deep_jelly_death', 1, HURT - 4, fade=0.8)
def _(n, i): return inside(lp(mix(*[(lev(bell(hz(q), 1.8, 'glass', 1.4, 0.5, 0.006, 0.01, (n, k)), -25 - k), 0.16 * k) for k, q in enumerate(('E6', 'B5', 'G5', 'E5'))], (lev(breath(n, 1.2, 'out', 800), -29), 0.3), (lev(bubbles(n, 1.4, 14, 300, 1200, lambda t: 1 - t / 1.4), -31), 0.2)), 4200, 1), 'deep', 0.45, 1.8)

# ------------------------------------------------------------------------------------------------------------------ letter fish: a shoal of what somebody wanted to say

@sound('deep_letters_rustle', 5, TINY + 4, fade=0.2)
def _(n, i): d = 0.34 + 0.04 * i; return inside(lp(mix((lev(paper(n, d, 0.59), -27), 0), (lev(leaves(n, d * 1.2, 0.25), -30), 0.08), (lev(whispered(babble(n, 3 + i % 3, 'sly' if i % 2 else 'soft', 'she' if i % 2 else 'he', 0.9, 0.8)), -23), 0.10)), 7800, 1), 'deep', 0.04, 0.8)
def _(n, i): return wet(mix((lev(paper(n, 0.35 + 0.05 * i, 0.4), -27), 0), (lev(leaves(n, 0.45, 0.25), -30), 0.08), (lev(whispered(babble(n, 3 + i % 3, 'sly' if i % 2 else 'soft', 'she' if i % 2 else 'he', 0.9, 0.8)), -31), 0.12)), 4400, 0.25, 1.0)
@sound('deep_letters_bite', 3, HURT - 3)
def _(n, i): d = 0.09 + 0.02 * i; return inside(lp(mix((lev(tear(n, d, 0.2), -24), 0), (lev(paper(n, 0.16, 0.7), -25), 0.05), (lev(knock(n, 900, 0.8, 0.03, 'wood', 0.3), -30), d), (lev(crumbs(n, 8, 0.16, 1200, 5200), -33), d + 0.01), (lev(whispered(babble(n, 1, 'sly', 'she', 0.8, 0.6, ipa=('sˈɪp.', 'tsˈɪk.', 'sˈɑp.')[i])), -29), 0.12)), 12000, 1), 'deep', 0.024, 0.5)
def _(n, i): return wet(mix((lev(tear(n, 0.14, 0.2), -24), 0), (lev(paper(n, 0.16, 0.9), -25), 0.05), (lev(knock(n, 900, 0.8, 0.03, 'wood', 0.3), -27), 0.13), (lev(whispered(babble(n, 1, 'sly', 'she', 0.8, 0.6, ipa=('sˈɪp.', 'tsˈɪk.', 'sˈɑp.')[i])), -28), 0.12)), 6000, 0.15, 0.7)
@sound('deep_letters_word', 3, THING - 3, fade=0.5, **DARK)
def _(n, i): return inside(lp(mix((lev(whispered(babble(n, 3, 'soft', 'she', 1.0, 1.4)), -24), 0.1), (lev(whispered(babble((n, 2), 3, 'soft', 'he', 1.05, 1.4)), -27), 0.16), (lev(leaves(n, 0.5, 0.2), -30), 0), (shimmer(n, (('A5', 'E6'), ('G5', 'D6'), ('C6', 'E6'))[i], -31, 1.4, 0.2), 0.4)), 5200, 1), 'deep', 0.45, 1.8)
@sound('deep_letters_caught', 2, THING - 3, fade=0.2)
def _(n, i): return wet(mix((lev(paper(n, 0.3, 0.9), -24), 0), (lev(bubbles(n, 0.5, 24, 400, 1600), -29), 0.08), (lev(whispered(babble(n, 2, 'small', 'she', 0.75, 0.7)), -29), 0.1), (shimmer(n, ('E6', 'C6', 'A6') if i else ('A5', 'E6', 'G6'), -29, 1.2, 0.07), 0.25)), 5600, 0.18, 0.9)
@sound('deep_letters_hurt', 3, HURT - 5)
def _(n, i): return wet(add(lev(paper(n, 0.2, 1.0), -23), lev(tear(n, 0.12, 0.6), -28), lev(whispered(babble(n, 1, 'small', 'she', 0.7, 0.6, ipa=('ˈɪh!', 'ˈʌh!', 'hˈɪ!')[i])), -27)), 6000, 0.15, 0.6)

# ------------------------------------------------------------------------------------------------------------------ the diver without a name: a suit, water, and a small flame

@sound('deep_diver_breath', 4, SMALL + 1, fade=0.2, **DARK)
def _(n, i): a = 1.0 + 0.1 * i; return inside(mix((lev(helm(breath(n, a, 'in', 700, 1.3)), -26), 0), (click(n, 900, -36), a + 0.05), (lev(helm(breath((n, 2), 1.4, 'out', 560, 1.3)), -25), a + 0.15), (lev(bubbles(n, 1.2, 12, 200, 760), -32), a + 0.35)), 'well', 0.4, 0.8)
@sound('deep_diver_step', 6, STEP + 5)
def _(n, i): return wet(mix((foot(n, (60, 0.7, 0.20, 1.2), (230, 0.8, 0.10, 0.6), (900, 0.9, 0.04, 0.18), 0.12, 0.14), 0), (lev(plate(n, 620 + 40 * i, 0.4, 0.05), -44), 0.03)), 3000, 0.10, 0.5)
@sound('deep_diver_named', 1, CALL - 2, fade=0.8)
def _(n, i): return inside(mix((lev(helm(breath(n, 1.0, 'in', 600, 1.3)), -26), 0), (lev(helm(babble(n, 2, 'old', 'he', 1.2, 1.8, shut=0.25, ipa='ˈɑːː, mˈɑː.')), -21), 0.9), (lev(bell(hz('A4'), 3.0, 'bowl', 2.6, 0.6, 0.002, 0.02, n), -25), 1.9), (lev(bell(hz('E5'), 2.6, 'glass', 2.2, 0.5, name=n), -29), 2.1), (lev(bubbles(n, 1.8, 13, 220, 900), -31), 1.0)), 'deep', 0.3, 2.0)
@sound('deep_diver_hurt', 3, HURT)
def _(n, i): return wet(mix((lev(plate(n, 330 + 30 * i, 1.0, 0.26), -20), 0), (lev(bell(280 + 22 * i, 1.0, 'gong', 0.8, 0.8, name=n), -25), 0), (lev(helm(babble(n, 1, 'old', 'he', 1.2, 0.8, ipa=('hˈʊm!', 'ˈʊf!', 'hˈʌ!')[i])), -23), 0.05), (lev(bubbles(n, 0.5, 20, 260, 900), -30), 0.05)), 4200, 0.2, 0.9)
@sound('deep_diver_death', 1, HURT, fade=0.6)
def _(n, i): return wet(mix((lev(helm(breath(n, 2.4, 'out', 460, 1.4)), -23), 0), (lev(bubbles(n, 2.6, 34, 160, 900, lambda t: float(np.interp(t, [0, 0.4, 2.6], [0.4, 1, 0]))), -26), 0.1), (lev(cloth(n, 0.8, 0.6), -26), 1.2), (lev(plate(n, 300, 1.0, 0.3), -22), 1.8), (lev(burst(n, (64, 0.7, 0.3, 1.0), (240, 0.8, 0.12, 0.5)), -22), 1.82), (lev(plate((n, 2), 520, 0.7, 0.14), -29), 2.1)), 3600, 0.25, 1.4)

# ------------------------------------------------------------------------------------------------------------------ scissorfish

def blades(name, f=3100, d=0.10):
    """Two edges run along one another and meet."""
    return mix((lev(paint(d, lambda t, q: (hum(q, f * 0.89 * (1 + 0.7 * t / d), 0.35) + 0.5 * hum(q, f * 1.87, 0.4)) * np.interp(t, [0, d * 0.8, d], [0.15, 1, 0.2]), (name, 'edge'), 256), -26), 0), (lev(bell(f, 0.3, 'anvil', 0.11, 0.9, name=name), -26), d * 0.9), (lev(knock(name, 1500, 0.9, 0.02, 'wood', 0.2), -31), d * 0.9), (lev(noise(0.02, (name, 'c'), 1200, 9000) * die(0.02, 0.012), -32), d * 0.88))
@sound('deep_tailor_snip', 5, HURT - 3)
def _(n, i): f = (3130, 5600, 3600, 4700, 5800)[i]; d = 0.11 - 0.012 * i; return wet(mix((blades(n, f, d), 0), *([(blades((n, 2), f * 1.05, d * 0.9), 0.33 - 0.02 * i, 0.85)] if i % 2 == 0 else [])), 11000, 0.10, 0.5)
@sound('deep_tailor_swim', 4, TINY + 3)
def _(n, i): return wet(add(lev(whoosh(n, 0.26 + 0.03 * i, 260, 900, 0.4, 0.6, 0.1), -25), lev(cloth(n, 0.22, 0.4), -29)), 3000, 0.10, 0.4)
@sound('deep_tailor_hurt', 3, HURT - 2)
def _(n, i): return wet(mix((lev(creak(n, 0.20, 150 + 20 * i, 250, ((2200, 20), (3700, 20), (5100, 18)), 0.15), -22), 0), (lev(cloth(n, 0.2, 0.3), -27), 0), (lev(bell(2900, 0.3, 'anvil', 0.12, 0.9, name=n), -30), 0.02)), 7000, 0.15, 0.6)
@sound('deep_tailor_death', 1, HURT - 2, fade=0.3)
def _(n, i): return wet(mix((lev(creak(n, 0.35, 240, 110, ((2200, 20), (3700, 20)), 0.25), -24), 0), (lev(tear(n, 0.35, 0.3), -25), 0.1), *[(lev(bell(2300 - 200 * k, 0.5, 'anvil', 0.25, 0.9, name=(n, k)), -25 - 2 * k), 0.4 + 0.13 * k) for k in range(3)], (lev(bubbles(n, 0.6, 14, 300, 1000), -31), 0.3)), 6500, 0.2, 0.9)

# ------------------------------------------------------------------------------------------------------------------ the fallen whale

@sound('deep_whale_sigh', 3, CALL - 1, fade=1.0, **DARK)
def _(n, i):
    d = 4.7 - 0.2 * i; r0, r1 = ((555, 231), (358, 250), (436, 209))[i]; f0, f1, f2 = ((127, 171, 58), (110, 190, 59), (125, 158, 48))[i]
    return inside(mix((lev(paint(d, lambda t, f: hum(f, r0 * (r1 / r0) ** (t / d), 0.95) * np.interp(t, [0, 0.4, d * 0.5, d], [0, 1, 0.45, 0]) ** 1.3, n) * 5, -22), 0), (lev(song((n, 'v'), ((0, f0), (d * 0.3, f1), (d, f2)), d, 0.74, 0.3, 0.5), -16), 0.15), (lev(creak(n, 2.2, 5, 9, ((150, 10), (340, 10), (700, 9)), 0.5), -34), 0.8)), 'deep', 0.22, 2.6)
def _(n, i): d = 3.8 + 0.3 * i; return inside(mix((lev(rising(n, d, 420, 130, ((0, 0), (0.7, 1), (2.0, 0.5), (d, 0)), 0.9, 0.05), -21), 0), (lev(song((n, 'v'), ((0, 62 + 4 * i), (1.2, 74), (d, 40)), d, 0.1, 0.4, 0.5), -25), 0.2), (lev(creak(n, 2.2, 5, 9, ((150, 10), (340, 10), (700, 9)), 0.5), -32), 0.8)), 'deep', 0.4, 2.6)
@sound('deep_whale_song', 3, CALL + 1, fade=1.6, **DARK)
def _(n, i):
    """The lullaby, as something very large remembers it: a line to a breath, and the far end of the sea after it."""
    q = (T1, T2, T3)[i].split(); beat = 1.12; p = []; t = 0.0; path = []
    for w in q: f = hz(w.split(':')[0]) / 4; b = float(w.split(':')[1]) * beat; path += [(t + 0.10 * b, f), (t + 0.72 * b, f * 0.996)]; t += b
    d = t + 0.6; path = [(0, path[0][1] * 0.9)] + path + [(d, path[-1][1] * 0.72)]; half = [k for k, (a, _) in enumerate(path) if a <= d * 0.52][-1]; m = path[half][0]; a = path[:half + 1] + [(m + 0.7, path[half][1] * 0.8)]; b = [(0, path[half + 1][1] * 0.88)] + [(x - m, y) for x, y in path[half + 1:]]
    one, two_ = song((n, 'a'), a, m + 0.7, 0.55, 0.05, 0.6), song((n, 'b'), b, d - m, 0.55, 0.05, 0.6)
    return mix((lev(one, -19), 0), (lev(two_, -19), m + 0.5), (lev(lp(octave(one, 1.5, (n, 'fifth')), 900, 1), -33), 0.35), *[(lev(scatter((n, 'click', k), 10, 0.7, lambda z: tick(z, 500, 2600, 0.004), thin=0.8), -37), x_) for k, x_ in enumerate((m * 0.55, m + 0.2, d - 1.5))])
@sound('deep_whale_plant', 3, SMALL + 2, fade=0.4, **DARK)
def _(n, i): return inside(lp(mix((lev(sand(n, 0.4, 0.08, 0.3), -28), 0), (lev(leaves(n, 0.4, 0.2), -28), 0.1), (lev(bell(hz(('A4', 'C5', 'E5')[i]), 1.8, 'kalimba', 1.4, 0.6, name=n), -26), 0.2), (lev(song((n, 's'), ((0, 82 + 10 * i), (1.0, 110 + 10 * i), (1.6, 98)), 1.6, 0.2, 0, 0.5), -29), 0.35)), 3600, 1), 'deep', 0.3, 1.6)

# ------------------------------------------------------------------------------------------------------------------ what the arm of the bell brings up

@sound('deep_ship_bell', 2, CALL - 2, fade=0.7)
def _(n, i): f = hz('C5') * (1, 1.003)[i]; h = lambda k, db: lev(add(bell(f, 3.6, 'church', 2.6, 0.95, 0.0016, 0.0006, (n, k)), bell(f * 1.002, 3.0, 'chime', 2.2, 0.9, name=(n, k, 2)) * 0.4), db); return inside(mix((h(0, -20), 0), (h(1, -21), 0.27 + 0.03 * i), (lev(tick(n, 1500, 7000, 0.005), -33), 0)), 'room', 0.2)
@sound('deep_tall_clock', 1, CALL - 4, fade=0.8)
def _(n, i):
    """It has kept the time of a house that is not there, and strikes four."""
    return inside(mix((lev(ratchet(n, 0.6, 24, 1500, False), -33), 0), *[(lev(add(bell(hz(q) * 0.999 ** k, 4.2, 'church', 3.4, 0.7, 0.0016, 0.001, (n, k)), bell(hz(q) * 2.68, 2.0, 'chime', 1.2, 0.7, 0.002, 0.001, (n, k, 2)) * 0.35, knock((n, k), 260, 0.4, 0.09, 'wood', 0.8) * 0.25), -22), 0.85 + 1.18 * k) for k, q in enumerate(('E4', 'C4', 'D4', 'G3'))]), 'hall', 0.24, 1.2)
def _(n, i): return inside(mix((lev(ratchet(n, 0.6, 24, 1500), -31), 0), *[(lev(bell(hz(q), 3.0, 'church', 2.4, 0.7, 0.002, 0.001, (n, k)), -22), 0.85 + 0.66 * k) for k, q in enumerate(('E4', 'C4', 'D4', 'G3'))], *[(lev(knock((n, k), 260, 0.4, 0.09, 'wood', 0.8), -31), 0.85 + 0.66 * k) for k in range(4)]), 'wood', 0.5, 0.5)
@sound('deep_piano_note', 1, THING - 2, fade=0.3)
def _(n, i): return inside(piano(hz('D4'), 4.6, 0.55, 5.2, 0.55, n), 'room', 0.28)                                                       # (one take, at the pitch the keys are reckoned from: DeepBlocks.Piano)
@sound('deep_piano_strings', 2, THING - 2, fade=0.6)
def _(n, i): q = ('E2', 'A2', 'C3', 'E3', 'G3', 'A3', 'C4', 'D4', 'E4', 'G4', 'A4', 'C5'); q = q if i == 0 else q[::-1]; return inside(mix(*[(lev(piano(hz(a), 3.2, 0.3, None, 0.9, (n, k)), -27), 0.055 * k) for k, a in enumerate(q)], (lev(cloth(n, 0.6, 0.6), -39), 0)), 'wood', 0.5, 0.6)

# ------------------------------------------------------------------------------------------------------------------ the ground down there

MUD = {
    'silt': dict(mass=((82, 0.7, 0.15, 1.0), (250, 0.8, 0.10, 0.55), (700, 0.9, 0.05, 0.12)), soft=(sand, 0.26, 0.35, 0.07, 0.15), grit=(3, 0.14, 300, 1200, 0.10), after=(bubbles, 0.35, 0.16, 12, 180, 620), fall=(9, 0.32, 280, 1200, 0.22)),
    'sod': dict(mass=((95, 0.7, 0.13, 1.0), (300, 0.8, 0.08, 0.45)), soft=(leaves, 0.24, 0.55, 0.15), after=(leaves, 0.28, 0.30, 0.2), fall=(6, 0.28, 300, 1300, 0.16)),
    'shell': dict(mass=((235, 0.7, 0.09, 1.0), (820, 0.6, 0.07, 0.7), (2300, 0.8, 0.04, 0.26)), tick=(1300, 6000, 0.003, 0.26), grit=(7, 0.14, 1500, 5600, 0.30), fall=(18, 0.36, 1300, 5200, 0.34)),
    'links': dict(mass=((140, 0.7, 0.13, 1.0), (600, 0.7, 0.06, 0.6)), body=((395, 0.20, 0.16), (910, 0.16, 0.12), (2050, 0.10, 0.08)), tick=(1200, 6500, 0.003, 0.3), fall=(5, 0.22, 700, 2600, 0.3)),
}
MUD['china'] = dict(mass=((520, 0.8, 0.05, 1.0), (1700, 0.7, 0.04, 0.8)), body=((1450, 0.10, 0.20), (2600, 0.08, 0.14)), tick=(1800, 8000, 0.003, 0.3), grit=(4, 0.10, 1800, 6500, 0.25), fall=(14, 0.32, 1700, 7000, 0.45))
for _k, _m in MUD.items():
    sound('deep_' + _k + '_step', 6, STEP)(lambda n, i, m=_m: step(n, i, m))
    sound('deep_' + _k + '_dig', 4, DIG)(lambda n, i, m=_m: dig(n, i, m))

# ------------------------------------------------------------------------------------------------------------------ the air of the places

@sound('air_deep_pier', 1, AIR - 3, **RING)
def _(n, i):
    """Boards over water that nobody has ever seen the end of; far overhead the streams burn without a sound."""
    d = 36 + S; lap = both(lambda s: paint(d, lambda t, f: hum(f, 330, 0.7) + 0.4 * hum(f, 1100, 0.6), (n, s), 1024) * (0.35 + 0.65 * np.sin(TAU * T(d) / 5.0 + (0 if s == 'l' else 1.1)) ** 2) ** 2 * (0.6 + 0.4 * wander(d, 2.4, (n, 'lap'))))
    return mix((lev(lap, -31), 0), (lev(gale(n, d, 210, 0.45, 0.9, 6.0), -31), 0), (lev(both(lambda s: bubbles((n, s), d, 1.4, 260, 800)), -41), 0), (lev(hold(hz('A2'), d, (n, 1), 'u', 5, 0.08, 18, 0.8), -35), 0), (lev(hold(hz('E3'), d, (n, 2), 'u', 4, 0.08, 12, 0.9, 0.4), -38), 0), d=d)
@sound('air_deep_twilight', 1, AIR - 2, **RING)
def _(n, i):
    """The first of the water: it still has light in it, and carries what is far off."""
    d = 40 + S; return mix((lev(gale(n, d, 150, 0.35, 1.0, 6.0), -28), 0), (lev(gale((n, 2), d, 520, 0.7, 0.5, 5.0), -37), 0), (lev(inside(both(lambda s: bubbles((n, s), d, 2.2, 220, 1100)), 'deep', 0.6)[:, :int(SR * d)], -37), 0), (lev(hold(hz('A2'), d, (n, 1), 'o', 6, 0.08, 20, 0.6), -33), 0), (lev(hold(hz('E3'), d, (n, 2), 'u', 5, 0.08, 13.3, 0.9, 0.5), -36), 0), (lev(inside(bowls(n, d, ('A4', 'E5', 'G5', 'C5'), 11), 'deep', 0.8)[:, :int(SR * d)], -37), 0), d=d)
@sound('air_deep_street', 1, AIR - 2, **RING)
def _(n, i):
    """Lower. The lamps hum, and between the houses the water stands."""
    d = 40 + S; x = T(d); lamp = sum(np.sin(TAU * 50 * h * x + p) * a for h, a, p in ((2, 1.0, 0), (4, 0.45, 1), (6, 0.2, 2), (3, 0.12, 0.5))) * (0.75 + 0.25 * wander(d, 1.3, (n, 'lamp'))); lamp = np.stack([lamp, np.roll(lamp, 91)])
    return mix((lev(gale(n, d, 105, 0.35, 0.9, 7.0), -27), 0), (lev(lamp, -40), 0), (lev(gale((n, 2), d, 310, 0.7, 0.22, 5.0, 0.12), -37), 0), (lev(hold(hz('F2'), d, (n, 1), 'o', 6, 0.10, 20, 0.7), -33), 0), (lev(hold(hz('C3'), d, (n, 2), 'u', 5, 0.10, 13.3, 0.9, 0.3), -36), 0), (lev(hold(hz('E4'), d, (n, 3), 'u', 3, 0.12, 40, 1.0, 0.6), -43), 0), d=d)
@sound('air_deep_graves', 1, AIR - 1, **RING)
def _(n, i):
    """The third layer: only what is too low to be a note, and somebody's bones settling into the silt."""
    d = 44 + S; return mix((lev(gale(n, d, 62, 0.3, 0.8, 8.0), -26), 0), (lev(gale((n, 2), d, 170, 0.6, 0.5, 7.0), -34), 0), (lev(hold(hz('D2'), d, (n, 1), 'o', 7, 0.10, 22, 0.7), -31), 0), (lev(hold(hz('A2'), d, (n, 2), 'u', 5, 0.12, 14.6, 1.0, 0.5), -37), 0), (lev(inside(bowls(n, d, ('D3', 'A3', 'F3', 'E4'), 13, 'gong'), 'deep', 0.9)[:, :int(SR * d)], -36), 0), d=d)
@sound('air_deep_bell', 1, AIR - 2, **RING)
def _(n, i):
    """In the bell: brass on every side, and the sea on the brass."""
    d = 30 + S; w = gale(n, d, 170, 0.4, 0.8, 4.0); b = np.stack([ring(c, 196, 14) + 0.7 * ring(c, 293, 16) + 0.4 * ring(c, 588, 18) for c in gale((n, 2), d, 320, 0.5, 1.2, 3.0)]); return mix((lev(w, -29), 0), (lev(b, -33), 0), (lev(bed_(n, d, (300, -20), (900, -6), (2200, -3), (4500, -10), (9000, -24)), -43), 0), (lev(strewn(n, d, 0.35, lambda k, r: drop(k, float(r.uniform(700, 1300)), 0.05)), -44), 0), d=d)
@sound('air_deep_room', 1, AIR - 4, **RING)
def _(n, i): d = 28 + S; return mix((lev(gale(n, d, 120, 0.35, 0.8, 6.0), -31), 0), (lev(bed_(n, d, (60, 0), (150, -4), (400, -12), (1200, -22), (5000, -44)), -39), 0), (lev(hold(hz('A2'), d, n, 'm', 4, 0.05, 16, 0.9), -39), 0), (lev(strewn(n, d, 0.25, lambda k, r: drop(k, float(r.uniform(500, 1100)), 0.06)), -43), 0), d=d)

# ------------------------------------------------------------------------------------------------------------------ what is heard now and then, and never found

@sound('deep_pier_far', 6, SMALL - 3, fade=0.8, **DARK)
def _(n, i):
    if i == 0: x = mix(*[(creak((n, k), 1.1, 12, 22, ((210, 9), (520, 9), (1080, 8)), 0.35), 1.7 * k) for k in range(2)])                                                             # a rope, a pile
    elif i == 1: x = mix(*[(knock((n, k), 150, 0.35, 0.2, 'wood', 1.0), t) for k, t in enumerate((0, 0.5, 1.9))])                                                                       # a boat that is not there touches the pier
    elif i == 2: x = add(*[pipe(hz(q), 3.4, 0.4, 0.7, 1.1, 0.002, (n, q)) for q in ('A2', 'E3')])                                                                                       # a horn
    elif i == 3: x = bell(hz('E4'), 4.0, 'church', 3.6, 0.7, name=n)
    elif i == 4: x = babble(n, 2, 'soft', 'he', 1.0, 1.6, ipa='ˈoʊ, hˈoʊː.')                                                                                                            # somebody calls across the water
    else: x = mix((splash(n, 0.8, 0.8), 0), (bubbles(n, 1.2, 10, 200, 700), 0.5, 0.6))
    return inside(lp(x, 1800, 1), 'far', 0.7)
@sound('deep_twilight_far', 9, SMALL - 3, fade=1.0, **DARK)
def _(n, i):
    r = seed(n)
    if i < 3: x = song(n, (((0, 190), (1.0, 260), (2.0, 230), (3.0, 130)), ((0, 120), (0.8, 160), (1.9, 250), (3.2, 210)), ((0, 280), (1.4, 200), (2.6, 170)))[i], (3.0, 3.2, 2.6)[i], 0.5, 0, 0.8)     # whales, passing
    elif i == 3: x = bubbles(n, 2.4, 24, 140, 700, lambda t: math.sin(math.pi * t / 2.4))                                                                                                 # something breathes out
    elif i == 4: x = links(n, 1.8, 8, 380, 1.3)
    elif i == 5: x = mix(*[(bell(hz(q) * 0.97, 1.6, 'musicbox', 1.1, 0.8, 0.003, name=(n, k)), 0.5 * k) for k, q in enumerate(('E5', 'G5', 'E5'))])                                       # a toy somebody has wound up
    elif i == 6: x = faster(babble(n, 3, 'small', 'she', 0.78, 1.1), 0.9)                                                                                                                # a child laughs in the next room
    elif i == 7: x = mix((paper(n, 0.4, 0.4), 0), (whispered(babble(n, 6, 'soft', 'he', 1.0, 1.1)), 0.4))                                                                                # a letter read under one's breath
    else: x = creak(n, 2.0, 6, 11, ((140, 10), (320, 10), (690, 9)), 0.45)                                                                                                              # the wreck
    return inside(lp(x, 1500, 1), 'deep', 0.9, 3.0)
@sound('deep_street_far', 10, SMALL - 3, fade=0.8, **DARK)
def _(n, i):
    if i == 0: x = mix((creak(n, 0.8, 20, 36, ((330, 10), (760, 11), (1700, 10)), 0.3), 0), (knock(n, 130, 0.45, 0.2, 'wood', 1.0), 0.95, 1.3))                                           # a door is shut
    elif i == 1: x = mix(*[(bell(hz('B5'), 1.0, 'chime', 0.8, 0.9, name=(n, k)), 0.22 * k) for k in range(2)], (rising(n, 2.2, 160, 240, ((0, 0), (1.0, 1), (2.2, 0)), 0.6), 0.3, 1.0))   # the tram
    elif i == 2: x = mix(*[(foot((n, k), (120, 0.8, 0.10, 1.0), (640, 0.9, 0.05, 0.5)), 0.58 * k, 0.6 + 0.08 * k) for k in range(6)])                                                     # steps that stop
    elif i == 3: x = mix(*[(clink((n, k), float(seed((n, k)).uniform(1500, 2900)), -24, 0.25), 0.2 * k * float(seed((n, k, 't')).uniform(0.6, 1.4))) for k in range(7)])                  # a table is laid
    elif i == 4: x = eq(hp(babble(n, 9, 'trade', 'she', 1.02, 1.0, 0.35), 380), ('peak', 1100, 9, 0.8))                                                                                  # the station names a town
    elif i == 5: x = mix(*[(bell(hz(q), 3.0, 'church', 2.4, 0.7, name=(n, k)), 0.7 * k) for k, q in enumerate(('E4', 'C4', 'D4', 'G3'))])                                                 # a clock in somebody's hall
    elif i == 6: x = mix((babble(n, 3, 'soft', 'she', 0.94, 0.8, ipa='hˈɑ hɑ, hˈɑ.'), 0), (babble((n, 2), 2, 'soft', 'he', 1.02, 0.8, ipa='hˈʌ hʌ.'), 0.5, 0.8))
    elif i == 7: x = mix((knock(n, 420, 0.5, 0.06, 'wood', 0.6), 0), (creak(n, 0.5, 40, 66, ((700, 10), (1500, 10))), 0.1, 0.6), (knock((n, 2), 380, 0.5, 0.06, 'wood', 0.6), 0.6))       # shutters
    elif i == 8: x = mix(*[(box(hz(q), 1, 0.7, (n, k)), 0.36 * t) for k, (q, t) in enumerate((('A4', 0), ('C5', 1), ('E5', 2), ('D5', 3), ('B4', 5)))])                                   # a music box behind a window
    else: x = mix((pour(n, 1.1, 480, 1000), 0), (clink(n, 2100, -28), 1.2))                                                                                                              # tea
    return inside(lp(x, 1600, 1), 'far', 0.75)
@sound('deep_graves_far', 7, SMALL - 2, fade=1.2, **DARK)
def _(n, i):
    if i < 3: x = song(n, (((0, 66), (2.0, 88), (4.0, 60)), ((0, 98), (1.4, 74), (3.2, 110), (4.6, 82)), ((0, 58), (3.0, 52), (5.0, 78)))[i], (4.0, 4.6, 5.0)[i], 0.2, 0.2, 0.9)
    elif i == 3: x = scatter(n, 9, 1.8, lambda k: bone(k, float(seed(k).uniform(180, 620)), 0.7), thin=1.0)
    elif i == 4: x = creak(n, 2.6, 4, 7, ((74, 12), (150, 13), (300, 12)), 0.5)
    elif i == 5: x = mix(*[(heart((n, k), 0, 40, 0.5), 2.0 * k) for k in range(3)])                                                                                                      # it is still beating, whatever it is
    else: x = mix((rising(n, 3.0, 110, 190, ((0, 0), (2.2, 1), (3.0, 0)), 0.8), 0), (rising((n, 2), 3.6, 190, 90, ((0, 0), (0.6, 1), (3.6, 0)), 0.8), 3.2))                               # the sea draws breath
    return inside(lp(x, 900, 1), 'deep', 1.0, 4.0)

# ------------------------------------------------------------------------------------------------------------------ music

def reed(f, s, v, n):
    """A small organ one pumps with one's elbow: two reeds that do not agree, and the breath of the bellows."""
    d = s + 0.22; x = T(d); y = sum(_saw(np.cumsum(np.full(len(x), f * k)) / SR + p, int(min(18, 5200 / f))) for k, p in ((1.0, 0.0), (1.0042, 0.3))); y = lp(y, 1500 + 900 * v, 1) * (0.93 + 0.07 * np.sin(TAU * 4.6 * x)); return (y * 0.5 + noise(d, (n, 'bellows'), 300, 2600) * 0.05) * swell(d, 0.09, 0.2) * (0.45 + 0.55 * v)
@sound('mus_deep_pier', 1, TUNE - 1, **SONG)
def _(n, i):
    """The Ferrywoman. She has nobody to play for, and all the time there is."""
    p = Page(n, 54, 0.07, 0.03).ease(12, 24, 36, 48, 60, 72); up = -12; low = lambda c, m: f'{c}:1.5:0.6 {m}:1.5:0.4'
    bass = ' '.join([low('A2', 'E3+A3'), low('G2', 'D3+B3'), low('F2', 'C3+A3'), low('E2', 'B2+G#3')]); p.play('low', reed, ' '.join([bass] * 6), 0, spreadn=0.3)
    p.play('reed', reed, T1, 12, up, 1.0, -0.1).play('reed', reed, T2, 24, up, 1.0, -0.1).play('reed', reed, T3, 48, up, 1.0, -0.1).play('hum', sing('m', 0.6, 1.0, 1, 0.05), T1, 36, -12, 0.7, 0.35).play('hum', sing('m', 0.6, 1.0, 1, 0.05), T3, 48, -12, 0.5, 0.35).play('box', far_pno, 'E5:3:0.5 -:3 C5:3:0.5 B4:3:0.5', 60, 0, 0.8, 0.3)
    p.put('creak', mix(*[(creak((n, k), 1.0, 12, 20, ((230, 9), (560, 9)), 0.4), p.sec(9 + 17 * k)) for k in range(4)]), 0.0, 1.0, -0.5)
    return p.done(dict(low=(-24, 'room', 0.35), reed=(-20, 'far', 0.35), hum=(-26, 'room', 0.35), box=(-29, 'sky', 0.6), creak=(-38, 'far', 0.5)), 73, 6.0, 0.8, 0.8)
@sound('mus_deep_twilight', 1, TUNE - 2, **SONG)
def _(n, i):
    """The Meadows. What was dropped and never looked for."""
    p = Page(n, 44, 0.04, 0.03); p.play('deep', bow(0.35, 2.8, 3.2, 5), 'A2+E3:8 F2+C3:8 D3+A3:8 E2+B2:8 A2+E3:8 F2+C3:8 G2+D3:8 A2+E3:10', 0, spreadn=0.4)
    p.play('glass', gls, 'E5:2:0.7 G5:2:0.6 E5:2:0.6 D5:4:0.6 C5:2:0.5 A4:2:0.6 C5:2:0.5 D5:2:0.5 E5:6:0.6 -:4 E5:2:0.6 G5:2:0.6 A5:3:0.7 G5:4:0.6 E5:2:0.5 D5:2:0.5 C5:2:0.5 D5:2:0.5 C5:6:0.5', 6, pan=0.15, spreadn=0.5).play('bowl', bwl, 'A4:5:0.6 E4:5:0.6 F4:5:0.5 C5:5:0.6 D4:5:0.6 A4:5:0.5 B4:5:0.6 E4:5:0.6 A4:5:0.6 F4:5:0.5 D5:5:0.5 A4:6:0.6', 2, pan=-0.35, spreadn=0.4)
    p.play('hum', sing('u', 2.4, 3.0, 4, 0.12), 'C4+E4:8 A3+C4:8 F3+A3:8 G#3+B3:8 C4+E4:8 A3+C4:8', 14, g=0.8, spreadn=0.6)
    for t, path, s in ((20, ((0, 'E3'), (0.4, 'A3'), (1, 'E3')), 7.0), (46, ((0, 'A3'), (0.5, 'C4'), (1, 'G3')), 7.0)): p.put('song', _glide(path, s, (n, t)), p.sec(t), 1.0, -0.5 if t < 30 else 0.5)
    return p.done(dict(deep=(-23, 'deep', 0.4), glass=(-24, 'deep', 0.5), bowl=(-27, 'deep', 0.5), hum=(-29, 'deep', 0.6), song=(-30, 'deep', 0.8)), 68, 8.0, 0.4, 0.8)
@sound('mus_deep_street', 1, TUNE - 2, **SONG)
def _(n, i):
    """The Street. A record that goes on turning in a room nobody has come back to."""
    p = Page(n, 96, 0.03, 0.012).ease(24, 48, 72, 96, 120); w = lambda b, c: f'{b}:1:0.7 {c}:1:0.4 {c}:1:0.4'; Am, Dm, E, F, C, G = w('A2', 'C4+E4'), w('D3', 'A3+F4'), w('E3', 'G#3+D4'), w('F2', 'A3+C4'), w('C3', 'G3+E4'), w('G2', 'B3+F4')
    a = [Am, Am, Dm, E, Am, F, E, Am]; b = [C, G, Am, E, F, C, E, Am]; p.play('left', pno, ' '.join((a + a + b + b + a) * 1), 6, spreadn=0.2)
    q = 'E5:2 G5:1 E5:3 D5:2 C5:1 A4:3 C5:2 D5:1 E5:3 D5:2 B4:1 A4:3'; r_ = 'G5:2 E5:1 D5:3 C5:2 E5:1 B4:3 A4:2 C5:1 E5:3 D5:2 B4:1 A4:3'; p.play('right', pno, q, 6, g=1.1).play('right', pno, q, 30, g=1.1).play('bows', bow(0.7, 0.35, 0.5, 4), r_, 54, spreadn=0.3).play('bows', bow(0.7, 0.35, 0.5, 4), r_, 78, 0, 0.9, spreadn=0.3).play('right', pno, 'E5:2 G5:1 E5:3 D5:2 C5:1 A4:3 C5:2 D5:1 E5:3 D5:2 B4:1', 102, g=1.0)
    x = p.done(dict(left=(-24, 'room', 0.3), right=(-21, 'room', 0.3), bows=(-24, 'hall', 0.35)), 128, 6.0, 2.2, 0.8); m = x.shape[-1] / SR; crackle = grains(m, 9, lambda r, t: tick((n, round(t, 4)), 900, 6000, 0.0015) * float(r.exponential(0.5)), (n, 'dust')); y = np.stack([eq(hp(c, 150), ('peak', 900, 5, 0.7), ('high', 3200, -10)) for c in x]); return inside(y + fit(crackle, x.shape[-1]) * np.max(np.abs(y)) * 0.05, 'far', 0.35, 2.0)
@sound('mus_deep_graves', 1, TUNE - 1, **SONG)
def _(n, i):
    """The Graveyard. They came down one after another, and none of them is quite asleep."""
    p = Page(n, 34, 0.03, 0.03); p.play('deep', sing('o', 2.8, 3.6, 6, 0.10), 'D2+A2:8 Bb1+F2:8 F2+C3:8 A1+E2:8 D2+A2:8 G2+D3:8 A1+E2:8 D2+A2:10', 0, spreadn=0.4).play('bow', bow(0.3, 3.0, 3.4, 4), 'F3+A3:8 D3+F3:8 A3+C4:8 E3+C#4:8 F3+A3:8 Bb3+D4:8 E3+A3:8', 8, g=0.8, spreadn=0.6).play('gong', lambda f, s, v, m: bell(f, 7.0, 'gong', 6.0, 0.5, 0.002, 0.05, m) * v, 'D2:16:0.8 A1:16:0.6 G1:16:0.7 D2:12:0.8', 1)
    for k, (t, path, s) in enumerate(((6, ((0, 'D3'), (0.35, 'F3'), (0.6, 'D3'), (1, 'C3')), 9.0), (20, ((0, 'A2'), (0.5, 'D3'), (1, 'A2')), 9.0), (34, ((0, 'D3'), (0.3, 'G3'), (0.7, 'F3'), (1, 'D3')), 9.0), (48, ((0, 'C3'), (0.4, 'E3'), (1, 'A2')), 9.0))): p.put('song', _glide(path, s, (n, k)), p.sec(t), 1.0, -0.45 if k % 2 else 0.4)
    p.play('high', bwl, 'A4:8:0.5 F4:8:0.5 E4:8:0.5 D5:8:0.5 A4:8:0.5 G4:8:0.5', 12, pan=0.2); return p.done(dict(deep=(-21, 'deep', 0.5), bow=(-26, 'deep', 0.5), gong=(-27, 'deep', 0.4), song=(-23, 'deep', 0.7), high=(-32, 'deep', 0.7)), 67, 9.0, 0.3, 0.7)
