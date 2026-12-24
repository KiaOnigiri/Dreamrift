"""What one does things with: stations, vials, bells, books, letters, rods, chests, the forge and what it gives, lamps."""
from .foley import *
from .speech import *
from .made import *
from .life import L, dust, heart, trickle, copper

def cork(name, f=620): return mix((lev(drop(name, f, 0.05, 0.6), -24), 0), (lev(burst(name, (900, 0.7, 0.03, 1.0), (260, 0.8, 0.04, 0.6)), -25), 0))
def clink(name, f=2300, db=-30, t60=0.35): return lev(bell(f, t60 * 1.4, 'glass', t60, 0.8, 0.002, 0.0008, name), db)
def click(name, f=2100, db=-28): return lev(knock((name, 'click'), f, 0.85, 0.022, 'wood', 0.1), db)
def shimmer(name, notes, db=-28, d=2.0, gap=0.06, late=0.0, t60=0.9, body='celesta'): return lev(dust((name, 'sh'), L(*notes), d, 0.5, t60, body, gap, late), db)

# ------------------------------------------------------------------------------------------------------------------ the stations at work: a sound a second

@sound('wheel_spin', 4, WORK)
def _(n, i):
    """One turn: the spokes go by, the treadle comes down, the thread runs."""
    d = 1.15; r = seed(n); x = T(d); g = lambda t, f: (hum(f, 240, 0.7) + 0.5 * hum(f, 720, 0.6)) * (0.55 + 0.45 * np.cos(TAU * 9 * t)) ** 2 * np.interp(t, [0, 0.15, d - 0.2, d], [0, 1, 1, 0])
    return inside(mix((lev(paint(d, g, n, 512), -26), 0), (lev(creak(n, 0.30, 30, 52, ((360, 10), (840, 11), (1500, 9))), -30), 0.12 + 0.04 * i), (lev(knock(n, 170, 0.2, 0.10, 'wood', 0.8), -28), 0.52), (lev(paint(d, lambda t, f: hum(f, 3300 + 500 * np.sin(TAU * 1.7 * t), 0.35) * np.interp(t, [0, 0.3, d - 0.3, d], [0, 1, 1, 0]), (n, 'thread'), 512), -36), 0)), 'close', 0.35)
@sound('still_bubble', 6, WORK)
def _(n, i):
    d = 1.1; b = bubbles(n, d, 9 + 2 * (i % 3), 300, 1100, lambda t: np.interp(t, [0, 0.2, d - 0.3, d], [0.4, 1, 1, 0])); y = b + ring(b, 1480 + 90 * i, 18) * 0.5 + ring(b, 2650, 20) * 0.3
    return inside(mix((lev(y, -24), 0), (lev(paint(d, lambda t, f: hum(f, 5200, 0.7) * swell_(t, d), (n, 'steam'), 512), -38), 0)), 'glass', 0.10)
def swell_(t, d): return np.sin(math.pi * np.clip(t / d, 0, 1)) ** 1.3
@sound('workbench_tap', 6, WORK)
def _(n, i):
    r = seed(n)
    if i % 3 == 0: p = [(lev(knock((n, k), 720 * float(r.uniform(0.95, 1.05)), 0.6, 0.05, 'wood', 0.5), -24 - 3 * (k % 2)), 0.05 + t) for k, t in enumerate((0, 0.24, 0.48, 0.60)[:3 + (i > 0)])]                       # a small mallet
    elif i == 1: p = [(lev(paint(0.17, lambda t, f: (hum(f, 2700, 0.5) + 0.5 * hum(f, 900, 0.5)) * np.sin(math.pi * np.clip(t / 0.16, 0, 1)), (n, k), 256), -26), 0.05 + 0.27 * k) for k in range(3)]                       # a file
    elif i == 2: p = [(lev(add(tick((n, k), 2400, 9000, 0.004), paint(0.09, lambda t, f: hum(f, 5200, 0.5) * np.sin(math.pi * np.clip(t / 0.08, 0, 1)), (n, k, 's'), 256) * 2), -26), 0.06 + 0.22 * k) for k in range(3)]   # scissors
    elif i == 4: p = [(lev(paint(0.42, lambda t, f: (hum(f, 1900 + 900 * t, 0.7) + 0.4 * hum(f, 480, 0.6)) * np.interp(t, [0, 0.08, 0.34, 0.42], [0, 1, 0.8, 0]), (n, k), 256), -25), 0.04 + 0.5 * k) for k in range(2)]            # a plane
    else: p = [(lev(creak((n, k), 0.22, 60, 110, ((1300, 12), (2700, 14))), -28), 0.05 + 0.34 * k) for k in range(2)] + [(click((n, 9), 1700, -27), 0.72)]                                                                          # a screw
    return inside(mix(*p), 'room', 0.18)
@sound('loom_work', 5, WORK)
def _(n, i):
    r = seed(n); return inside(mix((lev(whoosh(n, 0.24, 900, 2200, 0.5, 0.5, 0.3), -30), 0.0), (lev(knock(n, 540, 0.7, 0.05, 'wood', 0.3), -26), 0.19), (lev(knock((n, 'reed'), 150, 0.3, 0.13, 'wood', 1.0), -25), 0.50), (lev(burst((n, 'reed'), (1500, 0.8, 0.05, 1.0)), -31), 0.50), (lev(creak(n, 0.3, 34, 60, ((420, 9), (980, 10))), -34), 0.62),
        (lev(pluck(hz(('E4', 'A3', 'D4', 'G3', 'B3')[i]), 0.8, 0.4, 0.7, n), -36), 0.51)), 'room', 0.2)
@sound('loom_set', 1, THING)
def _(n, i): return inside(mix((lev(knock(n, 140, 0.4, 0.18, 'wood', 1.0), -21), 0), (lev(knock((n, 2), 210, 0.4, 0.14, 'wood', 0.8), -24), 0.13), (lev(creak(n, 0.5, 26, 44), -29), 0.2), *[(lev(pluck(hz(q), 1.8, 0.45, 1.6, (n, q)), -28), 0.5 + 0.09 * k) for k, q in enumerate(('A3', 'C4', 'E4', 'A4'))]), 'room', 0.25)
@sound('station_done', 2, SMALL)
def _(n, i): return halo(mix((lev(knock(n, 420, 0.4, 0.07, 'wood', 0.5), -28), 0), (lev(bell(hz('E5'), 1.5, 'kalimba', 1.1, 0.7, name=n), -27), 0.02), (lev(bell(hz(('A5', 'G5')[i]), 1.7, 'kalimba', 1.3, 0.7, name=(n, 2)), -26), 0.16), (lev(bell(hz('E6'), 1.4, 'celesta', 1.0, 0.7, name=n), -34), 0.32)), 0.28, 'dream', 1.2)

# ------------------------------------------------------------------------------------------------------------------ the forge of onirite

def hammer(name, f=1180, db=-20): return mix((lev(bell(f, 1.6, 'anvil', 1.0, 0.85, 0.002, 0.0006, name), db - 3), 0), (lev(burst(name, (210, 0.7, 0.08, 1.0), (900, 0.8, 0.05, 0.6), (4200, 0.9, 0.03, 0.3)), db), 0))
@sound('forge_notch', 3, THING + 2)
def _(n, i): return halo(mix((hammer(n, 1180 + 60 * i, -20), 0), (hammer((n, 2), 1250 + 60 * i, -26), 0.21), (lev(bell(hz(('A5', 'C6', 'E6')[i]), 2.0, 'crystal', 1.6, 0.8, name=n), -25), 0.01), (lev(paint(0.7, lambda t, f: hum(f, 6200, 0.7) * np.exp(-6 * t), (n, 'hiss')), -34), 0.03)), 0.25, 'hall', 1.4)
@sound('forge_work', 4, WORK - 1)
def _(n, i): d = 1.5; return inside(mix((lev(fire(n, d, 10, 0.7, 0.10) * swell(d, 0.3, 0.5), -26), 0), (lev(breath(n, d, 'in' if i % 2 else 'out', 420, 1.6), -31), 0), (shimmer(n, (('A6',), ('E6',), ('C7',), ('G6',))[i], -36, 1.4), 0.4 + 0.1 * i)), 'room', 0.2)
@sound('forge_done', 1, THING + 3, fade=0.4)
def _(n, i): return halo(mix((lev(reverse(bell(hz('A4'), 0.9, 'gong', 0.8, 0.8, name=n)), -27), 0), (hammer(n, 980, -19), 0.86), *[(lev(bell(hz(q), 2.8, 'crystal', 2.4, 0.8, name=(n, k)), -24 - k), 0.88 + 0.07 * k) for k, q in enumerate(('A4', 'E5', 'A5', 'C6', 'E6'))], (lev(paint(1.2, lambda t, f: hum(f, 4800, 0.9) * np.exp(-3 * t), (n, 'steam')), -30), 0.9), (lev(heart(n, 0, 62, 0.28), -26), 1.3)), 0.35, 'hall', 2.4)
@sound('forge_remove', 1, THING)
def _(n, i): return inside(mix((lev(reverse(bell(hz('E5'), 0.7, 'crystal', 0.7, 0.8, name=n)), -26), 0), (lev(burst(n, (1900, 0.9, 0.05, 1.0), (5200, 0.8, 0.03, 0.6)), -23), 0.68), (lev(crumbs(n, 16, 0.5, 2600, 9000, 0.004), -29), 0.69), (lev(bell(hz('D#5'), 1.4, 'crystal', 1.0, 0.6, name=n), -30), 0.7)), 'hall', 0.25)
@sound('forge_fear', 1, THING)
def _(n, i): return inside(mix((lev(whispered(babble(n, 3, 'harsh', 'he', 1.2, 0.7)), -25), 0), (lev(reverse(bell(hz('F#3'), 0.8, 'gong', 0.8, 0.7, name=n)), -28), 0), (lev(thud(n, 52, 0.5, 0.8), -21), 0.5), (lev(whoosh(n, 0.6, 1600, 380, 0.25), -27), 0.45)), 'far', 0.4)
@sound('forge_lode', 2, THING)
def _(n, i): return halo(mix((lev(burst(n, (520, 0.8, 0.06, 1.0), (1900, 0.8, 0.04, 0.6)), -24), 0), (lev(burst((n, 2), (560, 0.8, 0.06, 1.0), (2100, 0.8, 0.04, 0.6)), -27), 0.09), (shimmer(n, ('B5', 'E6', 'G#6', 'B6') if i else ('A5', 'D6', 'F#6', 'A6'), -26, 1.8, 0.05), 0.03)), 0.35, 'dream', 1.4)
@sound('forge_saved', 1, CALL, fade=0.5)
def _(n, i): return halo(mix((lev(heart(n, 0, 56, 0.28), -20), 0), (lev(heart((n, 2), 0, 54, 0.34), -24), 1.0), (lev(reverse(breath(n, 1.4, 'out', 900)), -28), 0.5), *[(lev(bell(hz(q), 3.0, 'celesta', 2.4, 0.7, name=(n, k)), -24), 1.9 + 0.5 * k) for k, q in enumerate(('D5', 'B4', 'A4'))], (lev(choir(hz('A3'), 3.4, 'u', 5, 1.0, 1.6, name=n).mean(axis=0), -26), 1.6)), 0.35, 'sky', 2.6)
@sound('forge_dash', 2, THING)
def _(n, i): return inside(mix((lev(reverse(bell(hz('E6'), 0.25, 'glass', 0.3, 0.9, name=n)), -30), 0), (lev(whoosh(n, 0.42, 420, 3200, 0.3, 0.7, 0.4), -22), 0.05), (lev(thud(n, 70, 0.16), -25), 0.12), (shimmer(n, ('E6', 'B6'), -33, 1.0), 0.15)), 'dream', 0.25)
@sound('forge_air_step', 4, SMALL)
def _(n, i): return halo(mix((lev(puff(n, 0.18, 620, 0.5), -28), 0), (lev(bell(hz(('A5', 'C6', 'D6', 'E6')[i]), 0.9, 'kalimba', 0.7, 0.6, name=n), -28), 0.01)), 0.35, 'dream', 1.0)

# ------------------------------------------------------------------------------------------------------------------ vials, sand, bells, nets

@sound('vial_fill', 3, THING - 1)
def _(n, i): return inside(mix((cork(n, 560), 0), (lev(pour(n, 0.85, 300 + 25 * i, 860), -25), 0.12), (shimmer(n, ('C6', 'E6', 'A6'), -32, 1.5, 0.16), 0.3), (clink(n, 2400 + 130 * i, -30), 1.0)), 'close', 0.35)
@sound('vial_pour', 3, THING - 1)
def _(n, i): return inside(mix((cork(n, 700), 0), (lev(pour(n, 0.8, 780, 290 - 15 * i), -25), 0.10), (shimmer(n, ('A6', 'E6', 'C6', 'A5'), -32, 1.5, 0.14), 0.2)), 'close', 0.35)
@sound('vial_drink', 2, THING - 1)
def _(n, i): return inside(mix((cork(n, 640), 0), *[(lev(add(drop((n, k), 330 - 30 * k, 0.09, 0.7), squelch((n, k), 0.12, 520) * 0.3), -25), 0.2 + 0.27 * k) for k in range(3)], (shimmer(n, ('E6', 'B5', 'E5'), -33, 1.4, 0.2), 0.6), (lev(breath(n, 0.6, 'out', 1200), -34), 1.05)), 'close', 0.35)
@sound('sand_throw', 3, THING - 2)
def _(n, i): return inside(mix((lev(whoosh(n, 0.30, 480, 1700, 0.55), -25), 0), (lev(sand(n, 0.45, 0.06), -28), 0.12)), 'close', 0.3)
@sound('sand_burst', 3, THING)
def _(n, i): return inside(mix((lev(puff(n, 0.3, 480, 0.5), -25), 0), (lev(sand(n, 0.9, 0.03), -24), 0), (shimmer(n, (('E6', 'C6', 'A5'), ('D6', 'B5', 'G5'), ('G6', 'E6', 'C6'))[i], -30, 1.8, 0.13), 0.05), (lev(breath(n, 0.9, 'out', 720), -35), 0.35)), 'dream', 0.3)
@sound('bell_ring', 3, THING + 2)
def _(n, i): r = seed(n); f = 1396 * (1, 0.985, 1.012)[i]; return inside(mix(*[(lev(bell(f, 2.2, 'chime', 1.7, 1.1, 0.0016, 0.0006, (n, k)), -20 - 2.5 * k), 0.17 * k * float(r.uniform(0.9, 1.15))) for k in range(3)], (lev(tick(n, 2500, 9000, 0.003), -34), 0)), 'room', 0.22)
@sound('net_swing', 3, SMALL + 1)
def _(n, i): return inside(mix((lev(whoosh(n, 0.34, 520, 1500, 0.55, 0.6, 0.35), -25), 0), (lev(cloth(n, 0.26, 0.3), -31), 0.08)), 'close', 0.25)
@sound('net_catch', 2, THING - 2)
def _(n, i):
    from .life import wings
    return inside(mix((lev(cloth(n, 0.26, 0.4), -26), 0), (lev(wings(n, 0.55, 38, 2300), -30), 0.10), (shimmer(n, ('E6', 'A6'), -28, 1.2, 0.09), 0.05)), 'close', 0.35)
@sound('hourglass_turn', 2, THING - 1)
def _(n, i): return inside(mix((lev(creak(n, 0.28, 45, 80, ((620, 10), (1500, 11))), -28), 0), (lev(knock(n, 480, 0.5, 0.06, 'wood', 0.6), -25), 0.30), (clink(n, 1900, -33, 0.25), 0.31), (lev(sand(n, 1.7, 0.25, 0.9) * line(1.7, (0, 0), (0.2, 1), (1.7, 0)), -31), 0.32)), 'close', 0.3)
@sound('basin_fill', 2, THING - 1)
def _(n, i): return halo(mix((lev(pour(n, 1.0, 210, 430), -26), 0), (lev(splash(n, 0.5, 0.2), -31), 0.8), (lev(bell(hz(('E5', 'D5')[i]), 2.4, 'bowl', 2.2, 0.6, 0.002, 0.05, n), -28), 0.5), (shimmer(n, ('B6', 'G6', 'E6'), -33, 1.6, 0.15), 0.6)), 0.3, 'glass', 1.6)

# ------------------------------------------------------------------------------------------------------------------ the bed and what stands by it

@sound('headboard_hum', 2, SMALL, fade=0.4)
def _(n, i): f = hz(('A2', 'E3')[i]); return halo(mix((lev(bell(f, 3.6, 'bowl', 3.4, 0.5, 0.003, 0.25, n), -27), 0), (lev(choir(f * 2, 3.0, 'u', 4, 1.0, 1.6, 0.10, n).mean(axis=0), -30), 0.1), (lev(creak(n, 0.5, 18, 26, ((240, 9), (560, 10))), -38), 0.4)), 0.3, 'dream', 2.0)
@sound('alarm_ring', 2, CALL + 2)
def _(n, i):
    """Two small bells and a hammer that cannot choose between them."""
    r = seed(n); d = 1.7; p = []; t = 0.0; k = 0
    while t < d: p.append((bell((2093, 2489)[k % 2] * (1 + 0.004 * i), 0.5, 'chime', 0.42, 1.2, 0.002, 0.0004, (n, k % 6)) * float(r.uniform(0.8, 1.0)), t)); t += 1 / 23 * float(r.uniform(0.92, 1.08)); k += 1
    return inside(mix((lev(mix(*p), -17), 0), (lev(grains(d, 46, lambda q, a: knock((n, round(a, 3)), 640, 0.7, 0.03, 'wood', 0.3), (n, 'rattle')), -27), 0)), 'room', 0.2)
@sound('clock_tick', 4, TINY - 1)
def _(n, i): return inside(mix(*[(lev(knock((n, k), 2300 if (k + i) % 2 else 1850, 0.9, 0.016, 'wood', 0.05), -32), 0.5 * k) for k in range(4)]), 'close', 0.35)
@sound('music_box_wind', 2, SMALL)
def _(n, i): return inside(mix(*[(lev(tick((n, k), 1800, 7000, 0.004), -29 + (k % 3)), 0.055 * k) for k in range(9 + 3 * i)], (click(n, 1500, -27), 0.055 * (10 + 3 * i))), 'close', 0.35)
@sound('wind_chimes', 6, SMALL)
def _(n, i): r = seed(n); f = L('D5', 'E5', 'G5', 'A5', 'C6', 'D6', 'E6'); k = 3 + i % 4; t = np.cumsum(r.uniform(0.06, 0.34, k)); return inside(mix(*[(bell(float(f[r.integers(0, len(f))]) * 1.003, 3.0, 'chime', 2.6, 0.75, 0.0012, 0.0012, (n, j)) * float(r.uniform(0.3, 1.0)), float(t[j]) - float(t[0])) for j in range(k)]), 'dream', 0.3)
@sound('mobile_ring', 5, SMALL - 1)
def _(n, i): r = seed(n); f = L('A5', 'C6', 'D6', 'E6', 'G6', 'A6'); return halo(mix(*[(bell(float(f[(i + j * 2) % 6]), 1.8, 'crystal', 1.3, 0.6, 0.0015, 0.002, (n, j)) * (0.8 - 0.2 * j), 0.13 * j * float(r.uniform(0.8, 1.4))) for j in range(3)]), 0.3, 'dream', 1.4)
@sound('catcher_tremble', 3, THING - 2)
def _(n, i): return inside(mix((lev(tear(n, 0.5, 0.2) * 0.5 + cloth(n, 0.5, 0.4), -30), 0), *[(lev(pluck(hz(q) * (1 + 0.01 * k), 1.2, 0.5, 0.9, (n, k)), -27 - 2 * k), 0.07 * k) for k, q in enumerate((('E4', 'F4', 'B3'), ('D4', 'Eb4', 'A3'), ('G4', 'Ab4', 'D4'))[i])], (lev(knock(n, 1500, 0.7, 0.03, 'wood', 0.1), -32), 0.12)), 'far', 0.35)
@sound('mail_drop', 2, THING - 2)
def _(n, i): return inside(mix((lev(creak(n, 0.16, 90, 150, ((1500, 12), (2900, 13))), -31), 0), (lev(paper(n, 0.28, 0.6), -28), 0.12), (lev(knock(n, 640, 0.6, 0.08, 'wood', 0.7), -25), 0.42), (lev(bell(hz('E6'), 1.2, 'celesta', 1.0, name=n), -33), 0.44)), 'close', 0.4)
@sound('candle_dream', 2, SMALL)
def _(n, i): return inside(mix((lev(tick(n, 1500, 6000, 0.01), -30), 0), (lev(paint(0.6, lambda t, f: hum(f, 900 + 600 * t, 0.7) * np.interp(t, [0, 0.05, 0.6], [0, 1, 0]), n), -28), 0.01), (shimmer(n, ('E6',), -34, 1.2), 0.15)), 'close', 0.3)
@sound('snuff', 2, SMALL)
def _(n, i): return inside(mix((lev(breath(n, 0.22, 'out', 1700), -29), 0), (lev(paint(0.5, lambda t, f: hum(f, 5200, 0.7) * np.exp(-9 * t), n), -31), 0.12)), 'close', 0.3)

# ------------------------------------------------------------------------------------------------------------------ paper, chalk, thread, glass

@sound('page', 6, SMALL + 1)
def _(n, i): r = seed(n); return inside(mix((lev(paper(n, float(r.uniform(0.28, 0.42)), 0.6), -25), 0), (lev(paper((n, 2), 0.14, 0.9), -29), float(r.uniform(0.24, 0.34)))), 'close', 0.3)
@sound('book_open', 2, SMALL + 1)
def _(n, i): return inside(mix((lev(creak(n, 0.14, 70, 120, ((520, 8), (1200, 9))), -33), 0), (lev(burst(n, (240, 0.8, 0.08, 1.0), (900, 0.9, 0.05, 0.4)), -27), 0.08), (lev(paper(n, 0.4, 0.5), -27), 0.10), (shimmer(n, ('A5', 'E6'), -36, 1.4, 0.1), 0.18)), 'close', 0.35)
@sound('book_close', 2, SMALL + 1)
def _(n, i): return inside(mix((lev(paper(n, 0.18, 0.5), -29), 0), (lev(burst(n, (190, 0.8, 0.12, 1.0), (640, 0.9, 0.06, 0.4)), -25), 0.15)), 'close', 0.4)
def quill(name, k=6):
    """A nib that hurries."""
    r = seed((name, 'quill')); p = []
    for j in range(k):
        q, h = float(r.uniform(0.05, 0.11)), float(r.uniform(2600, 5200)); p.append((paint(q + 0.02, lambda a, f, q=q, h=h: hum(f, h, 0.35) * np.sin(math.pi * np.clip(a / q, 0, 1)) ** 0.7, (name, j), 256) * float(r.uniform(0.5, 1.0)), j * 0.115 * float(r.uniform(0.9, 1.1))))
    return mix(*p)
@sound('page_found', 2, THING - 1)
def _(n, i): return halo(mix((lev(paper(n, 0.35, 0.6), -28), 0), (lev(quill(n, 11), -29), 0.3), (shimmer(n, ('E5', 'A5', 'C6'), -28, 2.2, 0.3), 0.55)), 0.28, 'dream', 1.6)
@sound('story_whole', 1, THING + 1, fade=0.5)
def _(n, i): return halo(mix(*[(lev(paper((n, k), 0.25, 0.6), -29), 0.13 * k) for k in range(5)], *[(lev(piano(hz(q), 4.0, 0.4, name=(n, k)), -25), 0.55 + t) for k, (q, t) in enumerate((('A2', 0), ('E4', 0), ('A4', 0.05), ('C5', 0.35), ('D5', 0.7), ('B4', 1.05), ('A4', 1.55), ('E3', 1.55)))], (lev(choir(hz('A3'), 4.0, 'u', 5, 1.4, 1.8, name=n).mean(axis=0), -29), 1.0)), 0.3, 'hall', 2.6)
@sound('chalk_draw', 5, SMALL + 1)
def _(n, i): r = seed(n); d = float(r.uniform(0.18, 0.34)); return inside(mix((lev(paint(d, lambda t, f: (hum(f, 2700 + 500 * i, 0.35) + 0.6 * hum(f, 5400, 0.5)) * np.interp(t, [0, 0.03, d - 0.05, d], [0, 1, 0.8, 0]), n, 256) * (0.3 + 0.7 * wander(d, 0.007, (n, 'ch')) ** 1.6), -26), 0.01), (lev(tick(n, 1200, 5000, 0.004), -29), 0), (lev(crumbs(n, 6, 0.2, 2500, 6000, 0.003), -36), 0.1)), 'close', 0.35)
@sound('monocle_look', 2, SMALL)
def _(n, i): return inside(mix((click(n, 2500, -27), 0), (lev(creak(n, 0.12, 140, 190, ((2400, 14), (4200, 14))), -34), 0.03), (clink(n, hz('E7') * (1 - 0.05 * i), -31, 0.5), 0.14), (lev(whoosh(n, 0.4, 900, 2600, 0.6, 0.4), -36), 0.1)), 'close', 0.35)
@sound('lantern_reveal', 2, THING - 1, fade=0.3)
def _(n, i): return halo(mix((click(n, 1700, -31), 0), (lev(reverse(dust(n, L('B6', 'G6', 'E6', 'B5'), 1.3, 0.4, 0.9, gap=0.2)), -30), 0.05), (lev(bell(hz(('B4', 'A4')[i]), 2.8, 'bowl', 2.6, 0.7, 0.002, 0.12, n), -26), 1.0), (shimmer(n, ('F#6', 'B6'), -34, 1.4, 0.14), 1.1)), 0.35, 'dream', 2.0)
@sound('spool_weave', 5, SMALL)
def _(n, i): return inside(mix((lev(grains(0.35, 60, lambda r, t: tick((n, round(t, 4)), 1200, 4200, 0.003), (n, 'sp')), -32), 0), (lev(pluck(hz(('A3', 'C4', 'D4', 'E4', 'G4')[i]), 1.3, 0.55, 1.0, n), -26), 0.16), (shimmer(n, (('A6',), ('C7',), ('D7',), ('E7',), ('G6',))[i], -36, 1.0), 0.18)), 'dream', 0.25)
@sound('thread_tie', 2, SMALL + 1)
def _(n, i): return inside(mix((lev(cloth(n, 0.2, 0.5), -31), 0), (lev(creak(n, 0.16, 120, 190, ((900, 8), (2100, 9))), -31), 0.12), (lev(pluck(hz(('E4', 'A3')[i]), 1.6, 0.6, 1.3, n), -25), 0.30), (lev(pluck(hz(('B4', 'E4')[i]), 1.4, 0.6, 1.1, (n, 2)), -29), 0.36)), 'dream', 0.22)
@sound('collect', 5, SMALL)
def _(n, i): a = (('A5', 'E6'), ('C6', 'G6'), ('D6', 'A6'), ('E6', 'B6'), ('G5', 'D6'))[i]; return halo(mix((lev(bell(hz(a[0]), 1.0, 'kalimba', 0.8, 0.7, name=n), -28), 0), (lev(bell(hz(a[1]), 1.2, 'celesta', 1.0, 0.7, name=n), -28), 0.07), (lev(whoosh(n, 0.24, 700, 2400, 0.8, 0.5), -36), 0)), 0.32, 'dream', 1.0)
@sound('shard_take', 2, THING)
def _(n, i): return halo(mix((lev(reverse(bell(hz('B5'), 0.5, 'glass', 0.6, 0.8, name=n)), -29), 0), (lev(bell(hz(('B5', 'F#5')[i]), 2.4, 'glass', 2.0, 0.8, 0.002, 0.004, n), -25), 0.48), (lev(bell(hz(('F#6', 'D6')[i]), 2.0, 'glass', 1.6, 0.8, 0.002, 0.004, (n, 2)), -29), 0.60), (lev(whispered(babble(n, 3, 'soft', 'she')), -35), 0.6)), 0.4, 'dream', 2.0)
@sound('fastener_set', 2, THING - 2)
def _(n, i): return halo(mix((click(n, 1300, -26), 0), (lev(creak(n, 0.14, 90, 170, ((1300, 12), (2600, 12))), -31), 0.08), (click((n, 2), 1900, -25), 0.24), (lev(bell(hz(('D6', 'A5')[i]), 1.6, 'crystal', 1.2, 0.8, name=n), -29), 0.25)), 0.25, 'dream', 1.2)
@sound('globe_capture', 1, THING + 1, fade=0.4)
def _(n, i): return halo(mix((lev(paint(1.3, lambda t, f: (hum(f, 500 + 2200 * (t / 1.3) ** 2, 0.4) + 0.3 * hum(f, 5000, 0.6)) * np.interp(t, [0, 1.15, 1.3], [0, 1, 0]) ** 1.6, n), -25), 0), (lev(reverse(dust(n, L('E6', 'B5', 'G5', 'D5'), 1.3, 0.4, 0.8, gap=0.25)), -28), 0), (clink(n, hz('A6'), -24, 1.2), 1.28), (lev(bell(hz('A5'), 2.4, 'glass', 2.0, 0.7, name=n), -28), 1.30), (lev(bubbles(n, 0.8, 9, 500, 1300), -36), 1.35)), 0.4, 'glass', 2.0)

# ------------------------------------------------------------------------------------------------------------------ rods, caches, posts, bottles

@sound('rod_cast', 3, THING - 2)
def _(n, i): return inside(mix((lev(whoosh(n, 0.36, 620, 2300, 0.6, 0.45), -25), 0), (lev(grains(0.7, lambda t: 70 - 60 * t, lambda r, t: tick((n, round(t, 4)), 1500, 5000, 0.002), (n, 'reel')), -33), 0.18), (lev(drop(n, 760, 0.06), -34), 0.95), (shimmer(n, ('E6',), -37, 0.9), 0.96)), 'sky', 0.15)
@sound('rod_bite', 2, THING - 2)
def _(n, i): return inside(mix((lev(bell(hz('C7'), 0.5, 'chime', 0.35, 0.9, name=n), -26), 0), (lev(bell(hz('C7'), 0.5, 'chime', 0.35, 0.9, name=(n, 2)), -27), 0.11), (lev(drop(n, 480, 0.09), -28), 0.02), (lev(pluck(hz('A3'), 0.8, 0.7, 0.6, n), -29), 0.05)), 'dream', 0.2)
@sound('rod_catch', 2, THING - 1)
def _(n, i): return halo(mix((lev(whoosh(n, 0.45, 420, 1900, 0.7), -27), 0), (lev(bubbles(n, 0.4, 24, 500, 1600), -32), 0), (lev(pluck(hz('E4'), 1.2, 0.6, 0.9, n), -28), 0.05), (shimmer(n, ('A5', 'D6', 'E6'), -27, 1.6, 0.09), 0.32)), 0.3, 'dream', 1.2)
@sound('cache_open', 2, THING)
def _(n, i): return halo(mix((lev(creak(n, 0.5, 30, 66, ((380, 9), (900, 10), (1700, 9))), -27), 0), (lev(knock(n, 260, 0.4, 0.12, 'wood', 0.8), -26), 0.02), (lev(whoosh(n, 0.7, 500, 1500, 0.4), -33), 0.3), (shimmer(n, ('G5', 'C6', 'E6', 'G6'), -29, 1.8, 0.1), 0.42)), 0.28, 'dream', 1.4)
@sound('waypost_set', 2, THING - 1)
def _(n, i): return halo(mix((lev(knock(n, 190, 0.5, 0.14, 'wood', 1.0), -23), 0), (lev(knock((n, 2), 200, 0.5, 0.13, 'wood', 1.0), -25), 0.22), (lev(bell(hz(('G5', 'A5')[i]), 1.8, 'kalimba', 1.4, name=n), -28), 0.34)), 0.25, 'dream', 1.2)
@sound('twin_open', 2, THING - 1)
def _(n, i): return halo(mix((lev(creak(n, 0.4, 36, 74, ((430, 9), (1020, 10), (1900, 9))), -28), 0), (lev(creak((n, 'far'), 0.4, 36, 74, ((430, 9), (1020, 10))), -34), 0.32), (lev(bell(hz('D5'), 1.8, 'crystal', 1.5, 0.6, name=n), -30), 0.2), (lev(bell(hz('D5') * 1.006, 1.8, 'crystal', 1.5, 0.6, name=(n, 2)), -33), 0.52)), 0.3, 'dream', 1.4)
@sound('twin_close', 2, THING - 1)
def _(n, i): return halo(mix((lev(knock(n, 230, 0.4, 0.13, 'wood', 0.9), -25), 0), (lev(knock((n, 2), 230, 0.3, 0.13, 'wood', 0.9), -32), 0.30)), 0.25, 'dream', 1.0)
@sound('bottle_write', 1, THING - 3)
def _(n, i): return inside(mix((lev(paper(n, 0.25, 0.5), -30), 0), (lev(quill(n, 14), -27), 0.2), (lev(paper((n, 2), 0.3, 0.7), -29), 1.9), (cork(n, 500), 2.15)), 'close', 0.35)
@sound('bottle_cast', 1, THING - 1)
def _(n, i): return inside(mix((lev(whoosh(n, 0.4, 420, 1300, 0.6), -28), 0), (lev(splash(n, 0.6, 0.35), -27), 0.42), (clink(n, 1500, -32), 0.43), (lev(bubbles(n, 0.9, 9, 260, 700), -31), 0.55), (shimmer(n, ('E5', 'A5'), -35, 1.6, 0.25), 0.7)), 'dream', 0.3)
@sound('bottle_open', 1, THING - 1)
def _(n, i): return inside(mix((lev(creak(n, 0.22, 110, 190, ((1500, 11), (2700, 12))), -31), 0), (cork(n, 420), 0.24), (lev(paper(n, 0.4, 0.7), -27), 0.42), (lev(whispered(babble(n, 5, 'soft', 'she', 1.0)), -35), 0.6)), 'close', 0.4)

# ------------------------------------------------------------------------------------------------------------------ what grows, what is set, what is given

@sound('seed_plant', 2, THING)
def _(n, i): return inside(mix((lev(burst(n, (130, 0.8, 0.12, 1.0), (480, 0.9, 0.07, 0.6)), -25), 0), (lev(crumbs(n, 9, 0.25, 500, 1900), -33), 0.03), (lev(creak(n, 0.7, 12, 24, ((240, 9), (610, 10), (1300, 9)), 0.4), -29), 0.25), (lev(heart(n, 0, 58, 0.27), -24), 0.65), (lev(reverse(breath(n, 0.6, 'out', 800)), -34), 0.2)), 'far', 0.3)
@sound('seed_rule', 1, THING)
def _(n, i): x = babble(n, 4, 'old', 'he', 1.2, 1.0); return inside(mix((lev(whispered(x), -24), 0), (lev(lp(x, 900, 1), -30), 0), (lev(knock(n, 1300, 0.9, 0.03, 'wood', 0.2), -26), 1.2), (lev(heart(n, 0, 58), -27), 1.25)), 'far', 0.4)
@sound('garden_grow', 3, SMALL)
def _(n, i): return halo(mix((lev(creak(n, 0.8, 16, 40, ((520, 9), (1200, 9), (2300, 8)), 0.45), -31), 0), (lev(leaves(n, 0.7, 0.4), -30), 0.15), (shimmer(n, (('C6', 'E6', 'G6'), ('D6', 'G6', 'A6'), ('A5', 'C6', 'E6'))[i], -30, 1.7, 0.16), 0.2)), 0.3, 'dream', 1.4)
@sound('offering_taken', 1, CALL - 1)
def _(n, i): return inside(mix((lev(bell(hz('E3'), 2.6, 'bowl', 2.4, 0.7, 0.003, 0.002, n), -23), 0), (lev(squelch(n, 0.5, 240), -25), 0.45), (lev(breath(n, 1.1, 'in', 420, 1.6), -26), 0.35), (lev(thud(n, 48, 0.5, 0.8), -22), 1.35)), 'well', 0.4)
@sound('lighthouse_light', 1, THING + 1, fade=0.5)
def _(n, i): return halo(mix((lev(paint(0.8, lambda t, f: hum(f, 260 + 500 * t, 0.9) * np.interp(t, [0, 0.12, 0.8], [0, 1, 0.1]), n), -24), 0), (lev(fire(n, 1.8, 14, 0.5, 0.2) * swell(1.8, 0.1, 0.8), -31), 0.1), *[(lev(bell(hz(q), 3.0, 'church', 2.8, 0.7, name=(n, k)), -25 - 2 * k), 0.35 + 0.5 * k) for k, q in enumerate(('A3', 'E4'))], (lev(choir(hz('A3'), 3.2, 'o', 5, 0.9, 1.6, name=n).mean(axis=0), -29), 0.3)), 0.3, 'sky', 2.6)
@sound('shelf_whisper', 5, SMALL - 1)
def _(n, i): return inside(mix((lev(whispered(babble(n, 5 + i % 3, ('soft', 'sly')[i % 2], ('she', 'he')[i % 2], 1.0)), -28), 0.05), (lev(paper(n, 0.3, 0.3), -36), 0.2)), 'close', 0.8)
@sound('heap_rummage', 3, THING - 1)
def _(n, i): return inside(mix((lev(cloth(n, 0.4, 0.6), -26), 0), *[(lev(knock((n, k), float(seed((n, k)).uniform(260, 1300)), 0.5, 0.06, 'wood', 0.5), -29), 0.08 + 0.13 * k * float(seed((n, k, 't')).uniform(0.7, 1.3))) for k in range(4)], (clink(n, 2100 + 200 * i, -34, 0.2), 0.4), (lev(cloth((n, 2), 0.3, 0.6), -29), 0.42)), 'close', 0.35)
@sound('mirror_look', 2, THING - 1, fade=0.4)
def _(n, i): return halo(mix((lev(drop(n, 620, 0.1), -28), 0), (lev(bell(hz(('F#5', 'B4')[i]), 2.8, 'glass', 2.6, 0.6, 0.004, 0.1, n), -26), 0.05), (lev(reverse(bell(hz(('F#5', 'B4')[i]) * 1.01, 1.4, 'glass', 1.4, 0.6, 0.004, 0.02, (n, 2))), -29), 0.6)), 0.4, 'glass', 2.2)
@sound('mantle_catches', 2, THING)
def _(n, i): return inside(mix((lev(cloth(n, 0.5, 0.3, 0.05), -22), 0), (lev(whoosh(n, 0.7, 900, 360, 0.15, 0.7), -25), 0), (lev(thud(n, 84, 0.2), -27), 0.02), (shimmer(n, ('A5', 'E5'), -32, 1.4, 0.15), 0.1)), 'sky', 0.2)
@sound('anchor_set', 1, THING + 1)
def _(n, i): return inside(mix((lev(chain(n, 0.7, 12, 2300), -26), 0), (lev(burst(n, (88, 0.7, 0.3, 1.0), (380, 0.8, 0.1, 0.6)), -21), 0.62), (lev(bell(hz('A2'), 3.0, 'church', 2.6, 0.7, name=n), -25), 0.64), (lev(choir(hz('E3'), 2.4, 'u', 4, 0.8, 1.2, name=n).mean(axis=0), -31), 0.8)), 'deep', 0.25)
@sound('anchor_pull', 1, THING + 1)
def _(n, i): return inside(mix((lev(chain(n, 0.9, 16, 2300), -26), 0), (lev(whoosh(n, 1.0, 1700, 260, 0.6, 0.7), -22), 0.05), (lev(bell(hz('A2'), 2.6, 'church', 2.2, 0.7, name=n), -26), 0.85), (lev(thud(n, 52, 0.4), -22), 0.86)), 'deep', 0.25)
@sound('isle_woven', 1, THING + 1, fade=0.5)
def _(n, i): return halo(mix(*[(lev(pluck(hz(q), 2.6, 0.5, 2.2, (n, k)), -26), 0.085 * k) for k, q in enumerate(('A2', 'E3', 'A3', 'C4', 'E4', 'G4', 'A4', 'C5', 'E5'))], (lev(tear(n, 0.8, 0.2), -36), 0), (lev(burst(n, (62, 0.7, 0.5, 1.0), (260, 0.8, 0.2, 0.4)), -23), 0.86), (lev(choir(hz('A3'), 3.2, 'o', 6, 0.9, 1.6, name=n).mean(axis=0), -27), 0.7)), 0.3, 'sky', 2.4)
@sound('snare_snaps', 2, THING + 1)
def _(n, i): return inside(mix((lev(pluck(hz('E2'), 1.2, 0.9, 0.8, n), -22), 0.01), (lev(knock(n, 900, 0.9, 0.04, 'wood', 0.4), -21), 0), (lev(whoosh(n, 0.25, 900, 3200, 0.3), -26), 0), (lev(creak(n, 0.4, 90, 60, ((700, 9), (1500, 9))), -30), 0.12)), 'room', 0.25)
@sound('loop_turns', 1, THING)
def _(n, i): a = mix((lev(pluck(hz('A3'), 1.2, 0.5, 1.0, n), -26), 0), (lev(bell(hz('E5'), 1.0, 'celesta', 0.9, name=n), -29), 0.18)); return inside(mix((a, 0), (reverse(a), 0.35), (a, 1.5), (lev(whoosh(n, 1.5, 300, 1500, 0.8), -31), 0.2)), 'dream', 0.35)
@sound('floor_gives', 1, THING + 1)
def _(n, i): return inside(mix((lev(knock(n, 210, 0.6, 0.14, 'wood', 1.0), -21), 0), (lev(creak(n, 0.25, 70, 30, ((300, 8), (800, 9))), -26), 0.02), (lev(whoosh(n, 0.9, 1300, 240, 0.35, 0.7), -22), 0.12)), 'well', 0.4)
@sound('order_done', 1, THING - 1)
def _(n, i): return halo(mix((lev(knock(n, 520, 0.5, 0.06, 'wood', 0.6), -26), 0), (lev(copper(n, 9), -27), 0.08), (lev(sand(n, 0.5, 0.1, 0.8), -33), 0.12), (shimmer(n, ('C6', 'E6', 'A6'), -27, 1.8, 0.11), 0.35)), 0.26, 'dream', 1.2)
@sound('star_earned', 1, THING, fade=0.4)
def _(n, i): return halo(mix((lev(whoosh(n, 0.9, 2600, 600, 0.6, 0.4), -31), 0), *[(lev(bell(hz(q), 2.6, 'celesta', 2.0, 0.8, name=(n, k)), -25), 0.75 + 0.12 * k) for k, q in enumerate(('E6', 'A6', 'C7'))], (lev(bell(hz('A4'), 2.6, 'kalimba', 2.0, name=n), -27), 0.76)), 0.4, 'dream', 2.0)
@sound('star_lit', 1, THING + 1, fade=0.5)
def _(n, i): return halo(mix((lev(reverse(bell(hz('A5'), 0.8, 'crystal', 0.9, 0.8, name=n)), -28), 0), *[(lev(bell(hz(q), 3.0, 'crystal', 2.6, 0.7, name=(n, k)), -24 - k), 0.78 + 0.03 * k) for k, q in enumerate(('A4', 'E5', 'A5', 'C#6', 'E6'))], (lev(choir(hz('A3'), 3.0, 'a', 5, 0.7, 1.6, name=n).mean(axis=0), -29), 0.7)), 0.4, 'sky', 2.6)
