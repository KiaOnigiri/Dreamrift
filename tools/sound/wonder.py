"""The wonders of a dream: what is great and far off, and the small things that are not as they should be. All of it is heard from where it is, so every one of these is a single line."""
from .foley import *
from .speech import *
from .made import *
from .life import L, dust, song, wings, foot
from .things import shimmer, click, clink
from .dread import low
from .dreams import chord, notes, crowd
from .music import T1, T2, T3, read

def one(name, d, rate, make):
    """Small sounds by chance, one after another, in a single line."""
    r = seed((name, 'one')); out = np.zeros(int(SR * (d + 8))); t = 0.0; k = 0
    while True:
        t += float(r.exponential(1.0 / rate)); k += 1
        if t >= d: return out[:int(SR * d)]
        y = make((name, k), r); i = int(SR * t); n = min(len(y), len(out) - i); out[i:i + n] += y[:n]
def still(name, d, *points, slow=4.0, sway=0.5): return paint(d, lambda t, f: curve(f, *points), (name, 'still'), 2048) * (1 - sway + sway * wander(d + 0.2, slow, (name, 'sway'))[:int(SR * d)])
def sung(f, d, name, vowel='u', k=5, period=8.0, deep=0.5, at=0.0): x = T(d); return choir(f, d, vowel, k, 0.02, 0.02, 0.07, name).mean(axis=0) * (1 - deep + deep * (0.5 - 0.5 * np.cos(TAU * (x / period + at))))
S = 2.5
GOES = dict(loop=S, q=2)

# ------------------------------------------------------------------------------------------------------------------ noticed

@sound('wonder_met', 2, SMALL, fade=0.6)
def _(n, i):
    """Something has been seen that cannot be: three soft notes, the last of them left open."""
    a = (('E5', 0), ('A5', 0.24), ('B5', 0.52)) if i == 0 else (('D5', 0), ('A5', 0.24), ('E6', 0.52)); return halo(mix((lev(notes(n, a, 'celesta', 2.4), -24), 0.05), (lev(notes((n, 2), a, 'kalimba', 1.6), -28), 0.05), (lev(reverse(bell(hz('A4'), 0.5, 'glass', 0.6, 0.6, name=n)), -34), 0), (lev(chord(('A3', 'E4'), 2.6, 'u', 3, 0.8, 1.4, n), -33), 0.2)), 0.45, 'sky', 2.6)
@sound('wonder_door', 3, THING, fade=0.4)
def _(n, i):
    """Through a door that stands nowhere: the latch, and the room on the other side is another one."""
    return inside(mix((lev(click(n, 1500), -28), 0), (lev(creak(n, 0.5, 26 + 4 * i, 50, ((360, 9), (820, 9), (1700, 8))), -29), 0.03), (lev(whoosh(n, 1.0, 260, 1100, 0.45, 0.8), -25), 0.10), (lev(reverse(chord(('A3', 'E4', 'B4'), 0.7, 'u', 3, 0.1, 0.5, n)), -30), 0.05), (lev(chord((('E3', 'B3'), ('D3', 'A3'), ('G3', 'D4'))[i], 1.6, 'o', 3, 0.1, 1.3, n), -29), 0.72), (lev(thud(n, 74, 0.3), -26), 0.70), (shimmer(n, (('E6', 'B5'), ('A5', 'D6'), ('B5', 'G5'))[i], -33, 1.4, 0.16), 0.8)), 'deep', 0.25)
@sound('wonder_thread', 1, CALL, fade=0.8)
def _(n, i): return halo(mix(*[(lev(pluck(hz(q), 2.6, 0.5, 2.4, (n, k)), -25), 0.15 * k) for k, q in enumerate(('A3', 'C4', 'E4', 'A4', 'B4', 'E5'))], (lev(cloth(n, 0.8, 0.5), -33), 0), (lev(notes(n, (('A5', 0), ('B5', 0.3), ('E6', 0.62)), 'celesta', 2.6), -26), 0.95), (lev(chord(('A3', 'E4'), 2.8, 'a', 4, 0.9, 1.6, n), -30), 0.7)), 0.35, 'sky', 2.6)

# ------------------------------------------------------------------------------------------------------------------ great and far off

@sound('wonder_whale', 2, CALL + 1, fade=0.8)
def _(n, i):
    """The same creature as those of the plane, and a hill of it: the call takes as long as a breath of the sea."""
    a = song(n, ((0, 44), (3.0, 58), (5.6, 92), (8.0, 76), (12.0, 40)) if i == 0 else ((0, 60), (2.6, 52), (4.0, 70), (6.2, 106), (8.4, 98), (12.0, 46)), 12.0, 0.4, 0.1, 0.9); b = octave(a, 2.0, n); return inside(mix((lev(a, -20), 0), (lev(lp(b, 900, 1), -30), 0.2), (lev(low(n, 9.0, 34), -30), 1.0), (lev(still(n, 12.0, (60, -4), (180, 0), (500, -8), (2000, -26)) * swell(12.0, 4.0, 5.0), -33), 0)), 'sky', 0.4)
@sound('wonder_sleeper', 3, THING, fade=1.0)
def _(n, i):
    """One's own breath, and as large as weather: in, and a while after, out."""
    a = breath(n, 2.9, 'in', 300 + 20 * i, 2.0); b = breath((n, 2), 3.7, 'out', 250 + 15 * i, 2.1); return inside(mix((lev(a, -26), 0), (lev(b, -23), 3.1), (lev(wind(n, 6.8, 180, 0.4, 0.8) * swell(6.8, 2.4, 2.8), -30), 0), (lev(cloth(n, 1.6, 0.9, 0.4), -34), 2.2)), 'sky', 0.35)
@sound('wonder_hand', 2, CALL, fade=0.8)
def _(n, i): d = 4.6; return inside(mix((lev(whoosh(n, d, 90, 330, 0.7, 1.0), -21), 0), (lev(low(n, d, 38), -26), 0), (lev(cloth(n, 2.6, 0.9, 1.0), -30), 0.8), (lev(chord(('A2', 'E3'), d, 'u', 4, 2.0, 2.0, n), -29), 0)), 'sky', 0.35)
@sound('wonder_hand_sets', 2, BIG - 2, fade=0.6)
def _(n, i): return inside(mix((lev(thud(n, 42, 1.1, 0.8), -18), 0), (lev(burst(n, (120, 0.8, 0.22, 1.0), (380, 0.9, 0.12, 0.4)), -21), 0), (lev(creak(n, 1.0, 18, 34, ((260, 9), (610, 9), (1300, 8))), -28), 0.08), (lev(crumbs(n, 16, 0.9, 700, 3200), -32), 0.05), *[(clink((n, k), 1900 + 260 * k, -35), 0.12 + 0.13 * k) for k in range(3)], (shimmer(n, ('E5', 'A5', 'C6'), -32, 2.0, 0.2), 0.7)), 'sky', 0.35)
@sound('wonder_giant_door', 3, CALL, fade=0.8)
def _(n, i):
    """A hinge as large as a house."""
    d = 3.6 + 0.5 * i; return inside(mix((lev(creak(n, d, 5.5 + i, 11 - i, ((74, 7), (168, 8), (390, 9), (840, 8)), 0.5), -20), 0), (lev(creak((n, 2), d * 0.7, 9, 6, ((110, 8), (250, 8), (560, 8)), 0.6), -27), 0.6), (lev(low(n, d, 33), -26), 0), (lev(chord(('A3', 'C#4', 'E4'), d, 'a', 4, 1.8, 1.4, n), -32), 0.8)), 'sky', 0.5)
@sound('wonder_walk', 1, AIR, **GOES)
def _(n, i):
    """A great many people going softly, and the small bells they have with them."""
    d = 18 + S; a = one(n, d, 9.0, lambda k, r: foot(k, (110, 0.8, 0.12, 0.8), (520, 0.9, 0.05, 0.3), (2400, 0.9, 0.02, 0.06), 0.06, 0.10) * float(r.uniform(0.2, 1.0))); b = one((n, 2), d, 1.1, lambda k, r: bell(float(hz(('A5', 'E6', 'B5', 'D6', 'G5')[int(r.integers(0, 5))])), 1.5, 'chime', 1.1, 0.5, 0.0015, 0.004, k) * float(r.uniform(0.1, 0.6)))
    c = one((n, 3), d, 0.28, lambda k, r: hummed([(hz(q), 0.7) for q in (('E3', 'G3', 'A3'), ('A3', 'G3', 'E3'), ('D3', 'E3'))[int(r.integers(0, 3))]], 'he', k) * 0.6); return mix((lev(inside(lp(a, 1400, 1), 'far', 0.5)[:int(SR * d)], -27), 0), (lev(inside(b, 'sky', 0.6)[:int(SR * d)], -33), 0), (lev(inside(lp(c, 900, 1), 'far', 0.7)[:int(SR * d)], -33), 0), (lev(wind(n, d, 300, 0.5, 0.6), -36), 0), d=d)
@sound('wonder_walk_answers', 1, CALL, fade=0.8)
def _(n, i): return halo(mix(*[(lev(bell(hz(q), 2.6, 'chime', 2.0, 0.6, 0.0015, 0.003, (n, k)), -24 - 0.4 * k), 0.17 * k) for k, q in enumerate(('E5', 'G5', 'A5', 'B5', 'D6', 'E6', 'G6', 'A6'))], (lev(chord(('A3', 'E4', 'A4'), 3.4, 'a', 5, 1.0, 1.8, n), -28), 0.3)), 0.45, 'sky', 3.0)
@sound('wonder_ship', 3, CALL, fade=0.8)
def _(n, i): f = hz(('C5', 'B4', 'C5')[i]); return inside(mix((lev(bell(f, 4.2, 'church', 3.4, 0.7, 0.002, 0.002, n), -21), 0), (lev(bell(f, 4.2, 'church', 3.4, 0.7, 0.002, 0.002, (n, 2)), -23), 0.62 if i != 1 else 0.9), (lev(creak(n, 2.2, 9, 15, ((150, 8), (340, 9), (760, 8)), 0.4), -29), 1.2), (lev(creak((n, 3), 1.6, 13, 8, ((210, 8), (480, 9)), 0.4), -31), 2.8), (lev(paint(4.4, lambda t, q: hum(q, 420, 0.8), n) * swell(4.4, 1.4, 1.8), -32), 0.4)), 'sky', 0.55)
@sound('wonder_tree', 4, THING, fade=0.8)
def _(n, i): q = (('E6', 'B5', 'E5'), ('A6', 'E6', 'A5'), ('D6', 'A5', 'D5'), ('G6', 'D6', 'G5'))[i]; return halo(mix((lev(bell(hz(q[0]), 2.6, 'glass', 2.2, 0.7, 0.002, 0.006, n), -26), 0), *[(lev(bell(hz(p) * (1 - 0.003 * k), 2.2, 'celesta', 1.8, 0.6, name=(n, k)), -30 - k), 0.75 + 0.18 * k) for k, p in enumerate(q)], (lev(whoosh(n, 1.6, 1500, 420, 0.7, 0.8), -35), 0.1)), 0.5, 'sky', 3.0)
@sound('wonder_tide', 1, AIR + 2, **GOES)
def _(n, i):
    """A sea that weighs nothing: it comes up over the roots of the islands and draws back."""
    d = 21 + S; x = T(d); goes = lambda p, q: (0.5 - 0.5 * np.cos(TAU * (x / p + q))) ** 2.2
    a = paint(d, lambda t, f: hum(f, 460, 0.9) + 0.35 * hum(f, 1500, 0.8), (n, 1), 1024) * goes(7.0, 0.0); b = paint(d, lambda t, f: hum(f, 230, 0.8) + 0.2 * hum(f, 2600, 0.8), (n, 2), 1024) * goes(5.25, 0.4); return mix((lev(a, -27), 0), (lev(b, -28), 0), (lev(sung(hz('A2'), d, n, 'u', 5, 11.75, 0.6), -36), 0), (lev(bubbles(n, d, 3.0, 220, 900), -40), 0), d=d)
@sound('wonder_moon', 1, AIR, **GOES)
def _(n, i): d = 16 + S; return mix((lev(sung(hz('A1') * 2, d, (n, 1), 'o', 6, 8.0, 0.5), -27), 0), (lev(sung(hz('E3'), d, (n, 2), 'u', 5, 5.33, 0.7, 0.3), -31), 0), (lev(sung(hz('B3'), d, (n, 3), 'u', 4, 16.0, 0.95, 0.5), -35), 0), (lev(still(n, d, (40, 0), (80, -2), (160, -12), (500, -34)), -31), 0), d=d)

# ------------------------------------------------------------------------------------------------------------------ the small ones

@sound('wonder_star_lands', 1, BIG, fade=0.8)
def _(n, i): return halo(mix((lev(whoosh(n, 1.4, 2600, 300, 0.9, 0.6), -24), 0), (lev(thud(n, 48, 0.9, 0.8), -18), 1.36), (lev(burst(n, (160, 0.8, 0.2, 1.0), (700, 0.9, 0.1, 0.4)), -21), 1.36), (lev(crumbs(n, 18, 1.0, 900, 4200), -30), 1.4), (shimmer(n, ('E5', 'B5', 'E6', 'G6', 'B6', 'E7'), -23, 3.4, 0.10, t60=1.8), 1.40)), 0.4, 'sky', 2.8)
@sound('wonder_swing', 4, TINY + 2)
def _(n, i): return inside(mix((lev(creak(n, 0.75 + 0.08 * i, 20 + 3 * i, 32 - 2 * i, ((420, 10), (980, 10), (2100, 9)), 0.3), -27), 0), (lev(creak((n, 2), 0.4, 34, 26, ((640, 10), (1500, 10))), -34), 0.32)), 'close', 0.25)
@sound('wonder_rain_up', 1, AIR - 1, **GOES)
def _(n, i): d = 12 + S; return mix((lev(one(n, d, 46, lambda k, r: reverse(drop(k, float(r.uniform(700, 2600)), 0.09, 0.4)) * float(r.exponential(0.5))), -27), 0), (lev(one((n, 2), d, 5, lambda k, r: reverse(bell(float(hz(('A5', 'D6', 'E6', 'B5')[int(r.integers(0, 4))])), 0.9, 'glass', 0.7, 0.5, 0.002, 0.004, k)) * float(r.uniform(0.1, 0.5))), -36), 0), (lev(still(n, d, (100, -10), (400, -2), (1200, 0), (4000, -8), (9000, -20)), -37), 0), d=d)
@sound('wonder_rain_about', 1, AIR, **GOES)
def _(n, i):
    """Rain on a roof that is not there, heard from the dry side."""
    d = 16 + S; a = paint(d, lambda t, f: curve(f, (80, -14), (250, -4), (700, 0), (2200, -4), (5000, -12), (11000, -26)), (n, 1), 1024) * (0.82 + 0.18 * wander(d, 1.8, (n, 'w'))); return mix((lev(lp(a, 3800, 1), -27), 0), (lev(one(n, d, 14, lambda k, r: knock(k, float(r.uniform(420, 1300)), 0.7, 0.03, 'wood', 0.2) * float(r.exponential(0.4))), -33), 0), (lev(one((n, 2), d, 1.6, lambda k, r: drop(k, float(r.uniform(480, 900)), 0.09, 0.5)), -36), 0), (lev(still((n, 3), d, (40, 0), (90, -4), (220, -16), (900, -40)), -37), 0), d=d)
@sound('wonder_wings', 4, TINY + 2, fade=0.1)
def _(n, i): return inside(mix((lev(wings(n, 0.6 + 0.1 * i, 13 + 2 * i, 1500, 0.4), -28), 0), (lev(paper(n, 0.4, 0.7), -31), 0), (lev(paper((n, 2), 0.3, 0.8), -33), 0.24 + 0.04 * i)), 'dream', 0.25)
@sound('wonder_lantern', 3, SMALL - 2, fade=0.4)
def _(n, i): return inside(mix((lev(puff(n, 0.7, 260 + 30 * i, 0.5, 0.16), -26), 0), (lev(paper(n, 0.3, 0.4), -34), 0.05), (lev(fire(n, 1.2, 9, 0.4, 0.1) * swell(1.2, 0.3, 0.7), -34), 0.1), (lev(bell(hz(('A4', 'E5', 'D5')[i]), 1.6, 'bowl', 1.4, 0.4, 0.003, 0.05, n), -35), 0.12)), 'sky', 0.4)
@sound('wonder_ripple', 4, SMALL - 2, fade=0.4)
def _(n, i): return inside(mix((lev(drop(n, (300, 260, 340, 290)[i], 0.16, 0.5), -25), 0), (lev(bell(hz(('A3', 'E3', 'D4', 'G3')[i]), 1.8, 'bowl', 1.6, 0.4, 0.002, 0.04, n), -31), 0.02), (lev(bubbles(n, 0.5, 12, 300, 900), -35), 0.05)), 'deep', 0.35)
@sound('wonder_bloom', 5, TINY, fade=0.2)
def _(n, i): return inside(mix((lev(knock(n, 1200 + 130 * i, 0.7, 0.02, 'wood', 0.1), -33), 0), (lev(leaves(n, 0.22, 0.3), -32), 0.01), (lev(bell(hz(('A5', 'C6', 'D6', 'E6', 'G6')[i]), 0.8, 'kalimba', 0.6, 0.5, name=n), -33), 0.03)), 'close', 0.3)
@sound('wonder_column', 1, AIR - 1, **GOES)
def _(n, i): d = 12 + S; return mix((lev(sung(hz('E4'), d, (n, 1), 'a', 5, 6.0, 0.4), -30), 0), (lev(sung(hz('B4'), d, (n, 2), 'u', 4, 4.0, 0.7, 0.4), -34), 0), (lev(one(n, d, 2.4, lambda k, r: bell(float(hz(('E6', 'B6', 'G#6', 'F#6')[int(r.integers(0, 4))])), 1.6, 'celesta', 1.2, 0.5, 0.002, 0.004, k) * float(r.uniform(0.1, 0.7))), -34), 0), (lev(still(n, d, (300, -12), (900, -3), (2400, 0), (6000, -8)), -38), 0), d=d)
@sound('wonder_crowd', 1, AIR - 1, **GOES)
def _(n, i): d = 16 + S; x = np.resize(shaped(lp(crowd((n, 1), 9.0, 7), 620, 2), 1.5, 1.5), int(SR * d)); return mix((lev(inside(x, 'far', 0.5)[:int(SR * d)], -28), 0), (lev(one(n, d, 0.5, lambda k, r: whispered(babble(k, 4, 'soft', 'she' if r.uniform() < 0.5 else 'he', 1.0, 1.1)) * float(r.uniform(0.3, 1.0))), -37), 0), (lev(one((n, 2), d, 0.4, lambda k, r: cloth(k, 0.5, 0.5)), -38), 0), d=d)
@sound('wonder_music', 1, TUNE - 1, q=2, fade=1.0)
def _(n, i):
    """The one tune of the dream, on a comb with teeth missing, from another island."""
    r = seed(n); step = 0.40; out = [(lev(bell(f[0] * (1 + float(r.uniform(-0.004, 0.004))), 2.4, 'musicbox', 1.7, 0.9, 0.0012, 0.0008, (n, k)), -22 - float(r.uniform(0, 3))), b * step * (1 + 0.012 * math.sin(k))) for k, (f, b, l, v) in enumerate(read(T1 + ' -:1 ' + T2 + ' -:1 ' + T3)) if r.uniform() > 0.05]
    bass = [(lev(bell(hz(q), 3.0, 'musicbox', 2.2, 0.6, 0.0012, 0.0008, (n, 'b', k)), -28), k * 6 * step) for k, q in enumerate(('A3', 'C4', 'A3', 'F3', 'C4', 'G3', 'A3'))]; return inside(mix(*out, *bass, (lev(grains(16.0, 9, lambda q, t: tick((n, round(t, 3)), 2200, 6000, 0.003), (n, 'gear')), -41), 0)), 'sky', 0.35)
@sound('wonder_pet', 3, SMALL, fade=0.2)
def _(n, i): x = babble(n, (3, 4, 2)[i], 'small', 'she', (0.80, 0.86, 0.76)[i], 1.15); return inside(mix((lev(lp(x, 3000, 1), -22), 0.08), (lev(whispered(x), -30), 0.08), (lev(breath(n, 0.3, 'in', 1400, 0.6), -36), 0), (lev(bell(hz(('E6', 'A6', 'D6')[i]), 1.0, 'celesta', 0.8, 0.5, name=n), -35), 0.02)), 'dream', 0.3)
@sound('wonder_breath', 3, TINY, fade=0.3)
def _(n, i): return inside(mix((lev(breath(n, 1.3 + 0.1 * i, 'out', 760 + 60 * i, 1.0), -29), 0), (lev(dust(n, L(*(('E6', 'A5'), ('D6', 'G5'), ('B5', 'E5'))[i]), 1.6, 0.12, 1.2, gap=0.3), -37), 0.5)), 'dream', 0.3)
@sound('wonder_dawn', 1, CALL, fade=1.5)
def _(n, i):
    """A morning that is taken back."""
    d = 13.0; birds = one(n, d - 3.0, 2.6, lambda k, r: mix(*[(pipe(float(hz(('E6', 'G6', 'A6', 'B6', 'D7')[int(r.integers(0, 5))])) * float(r.uniform(0.98, 1.02)), 0.08, 0.2, 0.01, 0.03, 0, (k, j)), 0.12 * j, 1.0 - 0.15 * j) for j in range(int(r.integers(2, 6)))]) * float(r.uniform(0.2, 1.0))); birds = birds * line(len(birds) / SR, (0, 0.0), (3.0, 0.7), (7.0, 1.0), (10.0, 0.0))
    return inside(mix((lev(chord(('A2', 'E3', 'A3', 'C#4', 'E4'), d, 'a', 4, 5.0, 5.0, n), -25), 0), (lev(birds, -29), 0.5), (lev(wind(n, d, 700, 0.4, 0.6) * swell(d, 5.0, 5.0), -33), 0), (lev(reverse(notes(n, (('E5', 0), ('C#5', 0.5), ('A4', 1.0)), 'celesta', 2.0)), -31), 9.0)), 'sky', 0.4)
@sound('wonder_letters', 3, TINY + 2, fade=0.4)
def _(n, i): return halo(mix((lev(grains(0.9, 26, lambda r, t: bell(float(r.uniform(2400, 5200)), 0.12, 'glass', 0.08, 0.6, name=(n, round(t, 3))) * float(r.uniform(0.2, 1.0)), (n, 'g')), -32), 0), (shimmer(n, (('A6', 'E6'), ('B6', 'D6'), ('E7', 'G6'))[i], -32, 1.4, 0.2), 0.5)), 0.4, 'dream', 1.6)
@sound('wonder_snow', 1, AIR - 5, **GOES)
def _(n, i): d = 14 + S; return mix((lev(still(n, d, (120, -14), (500, -4), (1600, 0), (5000, -9), (11000, -22), slow=3.0, sway=0.7), -32), 0), (lev(wind(n, d, 620, 0.5, 0.35, 3.0, 0.3), -36), 0), (lev(one(n, d, 6, lambda k, r: tick(k, 2600, 9000, 0.003) * float(r.exponential(0.4))), -43), 0), (lev(one((n, 2), d, 0.35, lambda k, r: bell(float(hz(('E6', 'B6', 'A6')[int(r.integers(0, 3))])), 2.0, 'glass', 1.7, 0.4, 0.002, 0.01, k) * 0.4), -40), 0), d=d)
