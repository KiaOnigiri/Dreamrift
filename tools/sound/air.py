"""The air of places: long lines that go round without a seam, for both ears. Nothing happens in them, so that one does not hear them come round; what happens is heard now and then over them (dreams.py, and below)."""
from .foley import *
from .speech import *
from .made import *
from .life import L, dust, heart, foot, snore
from .things import shimmer, clink, click, quill
from .dread import low, bone, prayer, plate, gurgle
from .kit import beast
from .dreams import crowd, far

S = 4.0                                                                                  # seconds laid over the seam
HOW = dict(loop=S, q=1)

def both(make): return np.stack([make('l'), make('r')])
def gale(name, d, f, gust=0.5, width=0.7, slow=3.0, whistle=0.0): return both(lambda s: wind(name, d, f, gust, width, slow, whistle, s))
def bed_(name, d, *points, slow=5.0, sway=0.35):
    """Still noise of a given colour that breathes a little."""
    w = wander(d + 0.2, slow, (name, 'sway')); return both(lambda s: paint(d, lambda t, f: curve(f, *points), (name, 'bed', s), 2048)) * (1 - sway + sway * w[:int(SR * d)])
def hold(f, d, name, vowel='u', k=5, breath_=0.06, period=8.0, deep=0.5, at=0.0):
    """One note sung for ever, coming nearer and going, in `period` seconds; at is where in that it starts (0 to 1)."""
    x = T(d); e = 1 - deep + deep * (0.5 - 0.5 * np.cos(TAU * (x / period + at))); return choir(f, d, vowel, k, 0.02, 0.02, breath_, name) * e
def bowls(name, d, names, period=9.0, body='bowl'):
    """Singing bowls rubbed one after another, none struck."""
    r = seed((name, 'bowls')); out = np.zeros((2, int(SR * d))); x = T(d); k = 0; t = -3.0
    while t < d:
        f = hz(names[int(r.integers(0, len(names)))]); l = float(r.uniform(4.0, 7.5)); n0 = max(0, int(SR * t)); u = (x[n0:min(len(x), int(SR * (t + l)))] - t) / l; a = float(r.uniform(0.15, 0.85)) * math.pi / 2; e = np.sin(math.pi * np.clip(u, 0, 1)) ** 2 * float(r.uniform(0.4, 1.0))
        y = sum(q * np.sin(TAU * f * h * (1 + 0.0009 * b) * u * l + p) for h, q in ((1, 1.0), (2.76, 0.18), (5.4, 0.05)) for b, p in ((-1, 0.0), (1, 1.3))) * e; m = len(y); out[0, n0:n0 + m] += y * math.cos(a); out[1, n0:n0 + m] += y * math.sin(a); t += period * float(r.uniform(0.25, 0.6)); k += 1
    return out
def glitter(name, d, rate, names, body='celesta', t60=1.6):
    """Light that settles: very small notes by chance, near and far, left and right."""
    r = seed((name, 'glitter')); out = np.zeros((2, int(SR * (d + 4)))); t = 0.0
    while True:
        t += float(r.exponential(1.0 / rate))
        if t >= d: return out[:, :int(SR * d)]
        y = bell(hz(names[int(r.integers(0, len(names)))]), t60 * 1.4, body, t60 * float(r.uniform(0.6, 1.2)), 0.6, 0.002, 0.004, (name, round(t, 3))) * float(r.uniform(0.15, 1.0)) ** 1.5; a = float(r.uniform(0.1, 0.9)) * math.pi / 2; i = int(SR * t); out[0, i:i + len(y)] += y * math.cos(a); out[1, i:i + len(y)] += y * math.sin(a)
def spread(x, name='spread'): return wide(x, 0.018, 0.55, name)
def strewn(name, d, rate, make):
    """Small sounds by chance, each from its own side."""
    r = seed((name, 'strewn')); out = np.zeros((2, int(SR * (d + 6)))); t = 0.0; k = 0
    while True:
        t += float(r.exponential(1.0 / rate)); k += 1
        if t >= d: return out[:, :int(SR * d)]
        y = make((name, k), r); a = float(r.uniform(0.08, 0.92)) * math.pi / 2; i = int(SR * t); n = min(len(y), out.shape[1] - i); out[0, i:i + n] += y[:n] * math.cos(a); out[1, i:i + n] += y[:n] * math.sin(a)

# ------------------------------------------------------------------------------------------------------------------ dreams

@sound('air_dream', 1, AIR - 3, **HOW)
def _(n, i):
    """One's own dream: nobody is here, and the dark is warm. A fifth that somebody hums far under the floor, air that breathes, light that settles."""
    d = 44 + S; return mix((lev(gale(n, d, 330, 0.45, 0.9, 5.0), -31), 0), (lev(hold(hz('A2'), d, (n, 1), 'u', 6, 0.08, 11, 0.55), -31), 0), (lev(hold(hz('E3'), d, (n, 2), 'u', 5, 0.08, 14.7, 0.7, 0.4), -34), 0), (lev(hold(hz('A3'), d, (n, 3), 'm', 4, 0.05, 22, 0.9, 0.2), -38), 0), (lev(inside(bowls(n, d, ('E5', 'A5', 'B5', 'E6'), 8), 'dream', 0.5)[:, :int(SR * d)], -39), 0), (lev(inside(glitter(n, d, 0.55, ('A6', 'E6', 'B6', 'D7', 'G6')), 'sky', 0.6)[:, :int(SR * d)], -42), 0), (lev(bed_(n, d, (40, 0), (70, -2), (120, -14), (300, -40), (2000, -70)), -44), 0), d=d)
@sound('air_dream_storm', 1, AIR, **HOW)
def _(n, i):
    """Rain that falls upwards: each drop starts loud and is taken away."""
    d = 32 + S; rain = both(lambda s: grains(d, 210, lambda r, t: reverse(ring(noise(0.05, (n, s, round(t, 4)), 500, 9000), float(r.uniform(900, 4200)), 2.0) * die(0.05, 0.04)) * float(r.exponential(0.6)), (n, s, 'rain')))
    return mix((lev(gale(n, d, 420, 0.75, 0.9, 2.6, 0.10), -27), 0), (lev(rain, -29), 0), (lev(gale((n, 2), d, 130, 0.6, 0.8, 4.0), -30), 0), (lev(hold(hz('A2'), d, n, 'o', 5, 0.10, 9, 0.7), -34), 0), (lev(hold(hz('F3'), d, (n, 2), 'u', 4, 0.10, 12, 0.9, 0.5), -38), 0), d=d)
@sound('air_inner', 1, AIR - 1, **HOW)
def _(n, i):
    """A dream within a dream: the same air, from inside a shell."""
    d = 32 + S; x = gale(n, d, 210, 0.4, 0.45, 5.0); y = np.stack([ring(c, 196, 9) + ring(c, 294, 11) * 0.7 + ring(c, 441, 12) * 0.4 for c in gale((n, 2), d, 320, 0.5, 1.2, 4.0)]); return mix((lev(x, -28), 0), (lev(y, -30), 0), (lev(hold(hz('G2'), d, n, 'o', 5, 0.1, 13, 0.7), -33), 0), (lev(reverse(inside(glitter(n, d, 0.5, ('D6', 'G5', 'A5', 'C6'), 'glass', 1.6), 'deep', 0.7)[:, :int(SR * d)]), -39), 0), (lev(bed_(n, d, (38, 0), (60, -3), (110, -18), (300, -50)), -44), 0), d=d)
@sound('air_nightmare', 1, AIR, **HOW)
def _(n, i):
    """Two notes too near one another, a floor that shivers, and breath that is not one's own."""
    d = 40 + S; x = T(d); dr = hold(hz('E2'), d, (n, 1), 'o', 6, 0.12, 10, 0.5) + 0.8 * hold(hz('F2'), d, (n, 2), 'o', 5, 0.12, 13.3, 0.7, 0.3) + 0.35 * hold(hz('Bb2'), d, (n, 3), 'u', 4, 0.12, 20, 0.95, 0.6)
    br = both(lambda s: sum(fit(np.concatenate([silence(2.2 + 7.1 * k), reverse(breath((n, k, s), 3.2, 'out', 480, 1.3)), breath((n, k, s, 2), 2.6, 'in', 560, 1.3) * 0.6]), len(x)) for k in range(int(d / 7.1) + 1)))
    scrape = both(lambda s: ring(noise(d, (n, s, 'sc'), 300, 6000), 1480 * (1 if s == 'l' else 1.03), 26) * (wander(d, 1.7, (n, 'scr')) ** 4))
    return mix((lev(dr, -28), 0), (lev(gale(n, d, 170, 0.6, 0.6, 3.4), -29), 0), (lev(br, -35), 0), (lev(inside(scrape, 'far', 0.5)[:, :int(SR * d)], -41), 0), (lev(bed_(n, d, (36, 0), (60, -1), (110, -12), (300, -46), slow=0.13, sway=0.5), -40), 0), d=d)
@sound('air_crypt', 1, AIR - 1, **HOW)
def _(n, i):
    """Stone, cold, and candles; under the altar something keeps its breath."""
    d = 36 + S; c = strewn(n, d, 3.2, lambda k, r: ring(noise(0.02, k, 300, 8000), float(r.uniform(900, 4200)), 2.5) * die(0.02, 0.01) * float(r.exponential(0.7)) * 3)
    return mix((lev(gale(n, d, 240, 0.55, 0.5, 4.2, 0.12), -29), 0), (lev(bed_(n, d, (45, 0), (90, -2), (200, -10), (600, -24), (3000, -50)), -36), 0), (lev(c, -44), 0), (lev(inside(hold(hz('D2'), d, n, 'o', 6, 0.12, 15, 0.8), 'crypt', 0.5)[:, :int(SR * d)], -33), 0), (lev(inside(hold(hz('Eb3'), d, (n, 2), 'u', 4, 0.15, 21, 1.0, 0.3), 'crypt', 0.7)[:, :int(SR * d)], -40), 0), d=d)

# ------------------------------------------------------------------------------------------------------------------ the plane, from below upwards

@sound('air_plane', 1, AIR - 3, **HOW)
def _(n, i):
    """The common plane: every sleeper's breath together, very far, and cold light."""
    d = 48 + S; return mix((lev(gale(n, d, 260, 0.5, 1.0, 6.0), -30), 0), (lev(gale((n, 2), d, 900, 0.8, 0.5, 4.0, 0.05), -38), 0), (lev(hold(hz('A2'), d, (n, 1), 'o', 6, 0.10, 16, 0.6), -34), 0), (lev(hold(hz('D3'), d, (n, 2), 'u', 5, 0.10, 21, 0.9, 0.5), -36), 0), (lev(hold(hz('E4'), d, (n, 3), 'u', 4, 0.14, 26, 1.0, 0.7), -41), 0), (lev(inside(bowls(n, d, ('A4', 'D5', 'E5', 'G5', 'A5'), 7.5, 'bowl'), 'sky', 0.7)[:, :int(SR * d)], -38), 0), (lev(inside(glitter(n, d, 0.4, ('D7', 'A6', 'E7', 'G6')), 'sky', 0.8)[:, :int(SR * d)], -43), 0), d=d)
@sound('air_upper', 1, AIR - 2, **HOW)
def _(n, i):
    """The upper reaches: thin, high, and torn; the wind goes through holes."""
    d = 40 + S; return mix((lev(gale(n, d, 700, 0.85, 0.45, 3.0, 0.45), -29), 0), (lev(gale((n, 2), d, 150, 0.7, 0.7, 5.0), -30), 0), (lev(hold(hz('E3'), d, (n, 1), 'u', 5, 0.18, 14, 0.9), -36), 0), (lev(hold(hz('F#4'), d, (n, 2), 'u', 4, 0.2, 19, 1.0, 0.5), -40), 0), (lev(inside(bowls(n, d, ('E5', 'F#5', 'B5', 'C#6'), 8, 'glass'), 'sky', 0.8)[:, :int(SR * d)], -39), 0), (lev(inside(strewn(n, d, 0.35, lambda k, r: tear(k, 0.3, 0.9) * 0.4), 'sky', 0.9)[:, :int(SR * d)], -44), 0), d=d)
@sound('air_source', 1, AIR - 1, **HOW)
def _(n, i):
    """Past the last pier: somewhere below runs the water that all dreams are made of."""
    d = 40 + S; w = both(lambda s: bubbles((n, s), d, 7, 130, 520) + 0.4 * bubbles((n, s, 2), d, 5, 500, 1300)); return mix((lev(gale(n, d, 180, 0.4, 0.8, 6.0), -29), 0), (lev(inside(w, 'deep', 0.6)[:, :int(SR * d)], -34), 0), (lev(hold(hz('D2'), d, (n, 1), 'o', 6, 0.08, 17, 0.6), -31), 0), (lev(hold(hz('A2'), d, (n, 2), 'u', 5, 0.08, 23, 0.8, 0.4), -34), 0), (lev(inside(hold(hz('F4'), d, (n, 3), 'u', 4, 0.12, 29, 1.0, 0.2), 'deep', 0.7)[:, :int(SR * d)], -40), 0), (lev(inside(bowls(n, d, ('D4', 'A4', 'C5', 'F5'), 9), 'deep', 0.6)[:, :int(SR * d)], -37), 0), d=d)
@sound('air_storm', 1, AIR + 1, **HOW)
def _(n, i): d = 32 + S; return mix((lev(gale(n, d, 380, 0.85, 0.7, 2.2, 0.25), -25), 0), (lev(gale((n, 2), d, 95, 0.7, 0.8, 3.4), -26), 0), (lev(gale((n, 3), d, 1500, 0.9, 0.5, 1.6), -33), 0), (lev(inside(hold(hz('E3'), d, n, 'a', 6, 0.2, 8, 1.0), 'sky', 0.8)[:, :int(SR * d)], -35), 0), (lev(inside(hold(hz('Bb3'), d, (n, 2), 'o', 5, 0.2, 11, 1.0, 0.5), 'sky', 0.8)[:, :int(SR * d)], -38), 0), d=d)
@sound('air_stream', 1, AIR - 2, **HOW)
def _(n, i):
    """A stream of dreams: it runs like water, and is made of light and of what people murmur."""
    d = 24 + S; f = both(lambda s: paint(d, lambda t, q: hum(q, 620, 0.6) + 0.5 * hum(q, 1700, 0.5) + 0.5 * hum(q, 210, 0.7), (n, s), 1024) * (0.6 + 0.4 * wander(d, 0.11, (n, s, 'r'))) * (0.7 + 0.3 * wander(d, 1.3, (n, 'slow')))); b = both(lambda s: bubbles((n, s), d, 9, 420, 1500)); return mix((lev(f, -28), 0), (lev(b, -36), 0), (lev(inside(glitter(n, d, 1.6, ('E6', 'A6', 'D6', 'G6', 'B6'), 'glass', 0.9), 'dream', 0.5)[:, :int(SR * d)], -38), 0), (lev(both(lambda s: fit(lp(crowd((n, s), 7.0, 4), 700, 1), int(SR * d)) * 0 + np.resize(lp(crowd((n, s), 7.0, 4), 700, 1) * swell(7.0, 1.5, 1.5), int(SR * d))), -40), 0), d=d)

# ------------------------------------------------------------------------------------------------------------------ islands

@sound('air_grove', 1, AIR - 3, **HOW)
def _(n, i): d = 32 + S; lv = both(lambda s: paint(d, lambda t, f: curve(f, (100, -22), (400, -12), (1200, -3), (3000, 0), (6000, -4), (12000, -15)), (n, s), 1024)) * (0.15 + 0.85 * wander(d, 1.6, (n, 'gust')) ** 2.0); return mix((lev(lv, -30), 0), (lev(gale(n, d, 380, 0.6, 0.8, 4.0), -34), 0), (lev(strewn(n, d, 0.9, lambda k, r: mix(*[(pipe(float(hz(('E6', 'G6', 'A6', 'B6')[int(r.integers(0, 4))])), 0.07, 0.2, 0.01, 0.03, 0, (k, j)), 0.11 * j, 1.0 - 0.2 * j) for j in range(int(r.integers(2, 5)))]) * float(r.uniform(0.2, 1.0))), -42), 0), (lev(strewn((n, 2), d, 0.25, lambda k, r: creak(k, 0.7, 14, 24, ((260, 9), (620, 9)), 0.4)), -44), 0), d=d)
@sound('air_ruin', 1, AIR - 2, **HOW)
def _(n, i): d = 32 + S; w = both(lambda s: np.resize(lp(whispered(babble((n, s, 'w'), 20, 'old', 'she' if s == 'l' else 'he', 1.0, 1.1, 0.5)), 2600, 1), int(SR * d)) * wander(d, 2.4, (n, s, 'gate')) ** 3); return mix((lev(gale(n, d, 420, 0.8, 0.35, 3.2, 0.5), -29), 0), (lev(inside(w, 'far', 0.8)[:, :int(SR * d)], -39), 0), (lev(inside(strewn(n, d, 0.5, lambda k, r: crumbs(k, int(r.integers(2, 7)), 0.5, 700, 2600, 0.006)), 'hall', 0.5)[:, :int(SR * d)], -42), 0), (lev(hold(hz('D3'), d, n, 'u', 4, 0.2, 18, 1.0), -40), 0), d=d)
@sound('air_lake', 1, AIR - 2, **HOW)
def _(n, i): d = 28 + S; lap = both(lambda s: paint(d, lambda t, f: hum(f, 380, 0.7) + 0.5 * hum(f, 1300, 0.6), (n, s), 1024) * (0.5 + 0.5 * np.sin(TAU * T(d) / 3.7 + (0 if s == 'l' else 0.9))) ** 3); return mix((lev(lap, -31), 0), (lev(both(lambda s: bubbles((n, s), d, 2.6, 300, 1100)), -39), 0), (lev(inside(bowls(n, d, ('B4', 'F#5', 'D5', 'A5'), 6, 'glass'), 'glass', 0.7)[:, :int(SR * d)], -35), 0), (lev(gale(n, d, 300, 0.5, 0.8, 5.0), -36), 0), d=d)
@sound('air_reading', 1, AIR - 4, **HOW)
def _(n, i): d = 32 + S; return mix((lev(bed_(n, d, (60, 0), (150, -4), (400, -12), (1200, -24), (5000, -44)), -40), 0), (lev(strewn(n, d, 0.4, lambda k, r: paper(k, float(r.uniform(0.2, 0.5)), 0.5)), -39), 0), (lev(strewn((n, 2), d, 0.22, lambda k, r: quill(k, int(r.integers(4, 10)))), -43), 0), (lev(both(lambda s: np.resize(whispered(babble((n, s), 22, 'soft', 'she' if s == 'l' else 'he', 1.0, 1.0, 0.5)), int(SR * d)) * wander(d, 2.0, (n, s, 'gate')) ** 2.5), -41), 0), (lev(strewn((n, 3), d, 0.1, lambda k, r: creak(k, 0.6, 18, 30)), -44), 0), d=d)
@sound('air_maze', 1, AIR - 2, **HOW)
def _(n, i): d = 32 + S; m = both(lambda s: np.resize(lp(babble((n, s), 24, 'soft', 'she' if s == 'l' else 'he', 1.05, 1.1, 0.45), 520, 2), int(SR * d)) * wander(d, 1.9, (n, s, 'gate')) ** 2); return mix((lev(bed_(n, d, (45, 0), (100, -3), (260, -10), (800, -26), (4000, -52)), -34), 0), (lev(inside(m, 'far', 0.6)[:, :int(SR * d)], -35), 0), (lev(strewn(n, d, 0.45, lambda k, r: cloth(k, float(r.uniform(0.4, 1.1)), 0.8)), -37), 0), (lev(strewn((n, 2), d, 0.2, lambda k, r: creak(k, 0.8, 12, 22, ((220, 9), (520, 9)), 0.4)), -42), 0), (lev(hold(hz('B2'), d, n, 'm', 5, 0.08, 14, 0.9), -36), 0), d=d)
@sound('air_lighthouse', 1, AIR - 3, **HOW)
def _(n, i): d = 28 + S; return mix((lev(both(lambda s: fire((n, s), d, 7, 0.5, 0.12)), -33), 0), (lev(gale(n, d, 330, 0.6, 0.8, 4.0, 0.1), -32), 0), (lev(hold(hz('A2'), d, n, 'u', 5, 0.08, 9.3, 0.9), -34), 0), (lev(hold(hz('E3'), d, (n, 2), 'u', 4, 0.08, 9.3, 0.9), -37), 0), d=d)
@sound('air_shop', 1, AIR - 4, **HOW)
def _(n, i): d = 28 + S; return mix((lev(both(lambda s: sand((n, s), d, 0.5, 0.95)[:int(SR * d)] * (0.4 + 0.6 * wander(d, 1.8, (n, 'pour'))) ** 2), -40), 0), (lev(both(lambda s: fire((n, s), d, 4, 0.5, 0.08)), -39), 0), (lev(strewn(n, d, 0.5, lambda k, r: bell(float(hz(('E6', 'A6', 'B6', 'D6')[int(r.integers(0, 4))])), 1.6, 'chime', 1.2, 0.6, 0.0015, 0.002, k) * float(r.uniform(0.2, 0.8))), -40), 0), d=d)
@sound('air_fair', 1, AIR + 1, **HOW)
def _(n, i): d = 28 + S; c = both(lambda s: np.resize(crowd((n, s), 11.0, 8), int(SR * d))); return mix((lev(c, -27), 0), (lev(both(lambda s: fire((n, s), d, 6, 0.4, 0.1)), -37), 0), (lev(strewn(n, d, 1.1, lambda k, r: [lambda: clink(k, float(r.uniform(1500, 3200)), -30), lambda: bell(float(hz(('C6', 'E6', 'G6', 'A6')[int(r.integers(0, 4))])), 0.9, 'chime', 0.7, 0.8, name=k) * 0.4, lambda: lp(babble(k, 2, 'small', 'she', 0.8, 0.7, ipa='hˈɪ hɪ.'), 2600, 1) * 0.6, lambda: knock(k, float(r.uniform(300, 900)), 0.5, 0.07) * 0.5][int(r.integers(0, 4))]()), -35), 0), d=d)
@sound('air_first', 1, AIR - 3, **HOW)
def _(n, i):
    """The island of the first dream: a tree over a sleeper as old as the world, and it is all right."""
    d = 40 + S; lv = both(lambda s: paint(d, lambda t, f: curve(f, (150, -18), (600, -8), (1800, 0), (4000, -3), (9000, -14)), (n, s), 1024)) * (0.2 + 0.8 * wander(d, 2.2, (n, 'gust')) ** 1.8); br = both(lambda s: np.resize(mix((breath((n, 'in'), 2.6, 'in', 420, 1.5), 0.0), (breath((n, 'out'), 3.4, 'out', 380, 1.5), 3.0), d=8.8), int(SR * d)))
    return mix((lev(lv, -33), 0), (lev(br, -37), 0), (lev(hold(hz('A2'), d, (n, 1), 'u', 6, 0.06, 17.6, 0.5), -32), 0), (lev(hold(hz('E3'), d, (n, 2), 'u', 5, 0.06, 22, 0.7, 0.3), -35), 0), (lev(hold(hz('C#4'), d, (n, 3), 'u', 4, 0.08, 29, 1.0, 0.6), -39), 0), (lev(inside(glitter(n, d, 0.5, ('E6', 'A6', 'C#7', 'B6')), 'sky', 0.7)[:, :int(SR * d)], -41), 0), d=d)
@sound('air_nest', 1, AIR, **HOW)
def _(n, i): d = 36 + S; return mix((lev(gale(n, d, 150, 0.6, 0.7, 4.0), -27), 0), (lev(inside(strewn(n, d, 0.5, lambda k, r: scatter(k, int(r.integers(2, 6)), 0.6, lambda q: bone(q, float(seed(q).uniform(300, 1100)), 0.6), thin=1.2)), 'hall', 0.5)[:, :int(SR * d)], -38), 0), (lev(hold(hz('C2'), d, n, 'o', 6, 0.15, 9, 0.8), -30), 0), (lev(hold(hz('Gb2'), d, (n, 2), 'o', 5, 0.15, 13, 1.0, 0.4), -34), 0), (lev(spread(np.resize(mix((breath(n, 3.6, 'in', 240, 1.9), 0), (breath((n, 2), 4.2, 'out', 200, 1.9), 4.2), d=9.0), int(SR * d))), -33), 0), d=d)
@sound('air_belly', 1, AIR + 1, **HOW)
def _(n, i):
    """Inside: a heart larger than a house, and everything runs."""
    d = 24 + S; p = 1.5; h = np.resize(lp(mix((thud((n, 'a'), 46, 0.5, 0.8), 0.05), (thud((n, 'b'), 40, 0.42, 0.8), 0.47, 0.7), d=p), 200, 2), int(SR * d)); g = both(lambda s: bubbles((n, s), d, 13, 110, 520) + 0.6 * squelch_long((n, s), d)); return mix((lev(spread(h), -25), 0), (lev(inside(g, 'well', 0.4)[:, :int(SR * d)], -29), 0), (lev(bed_(n, d, (50, 0), (120, -3), (320, -12), (900, -28), (4000, -54), slow=0.75, sway=0.5), -33), 0), d=d)
def squelch_long(name, d): return paint(d, lambda t, f: hum(f, 230, 0.6) + 0.4 * hum(f, 700, 0.5), (name, 'run'), 1024) * wander(d, 0.35, (name, 'g')) ** 2 * 3

# ------------------------------------------------------------------------------------------------------------------ what is heard now and then: nobody is there

@sound('nightmare_far', 10, SMALL - 2, fade=0.4)
def _(n, i):
    r = seed(n)
    if i == 0: x = mix(*[(foot((n, k), (120, 0.8, 0.12, 1.0), (520, 0.9, 0.06, 0.45)), 0.66 * k, 0.5 + 0.12 * k) for k in range(5)]); x = lp(x, 1500, 1)                                              # steps behind one, that stop
    elif i == 1: x = mix((creak(n, 1.3, 16, 34, ((330, 10), (760, 11), (1700, 10)), 0.35), 0), (knock(n, 130, 0.4, 0.2, 'wood', 1.0), 1.5, 1.4))                                                     # a door
    elif i == 2: x = mix(*[(paint(0.45, lambda t, f, k=k: (hum(f, 2300 + 200 * k, 0.4) + 0.5 * hum(f, 900, 0.5)) * np.interp(t, [0, 0.05, 0.4, 0.45], [0, 1, 0.7, 0]), (n, k), 256) * 4, 0.62 * k * float(r.uniform(0.9, 1.1))) for k in range(4)])   # nails along a wall
    elif i == 3: x = mix((breath(n, 1.3, 'in', 700, 1.1), 0), (breath((n, 2), 1.5, 'out', 620, 1.1), 1.4))                                                                                           # breath at one's ear
    elif i == 4: x = reverse(mix(*[(bell(hz(q) * 0.94, 1.6, 'musicbox', 1.2, 0.8, 0.004, name=(n, k)), 0.8 * k) for k, q in enumerate(('C5', 'D5', 'E5', 'G5', 'E5'))]))                               # the tune, the wrong way round
    elif i == 5: x = whispered(babble(n, 5, 'sly', 'she', 1.05, 1.2))                                                                                                                                 # a voice
    elif i == 6: x = mix(*[(knock(n, 170, 0.35, 0.14, 'wood', 1.0), t) for t in (0, 0.42, 0.84)])                                                                                                     # three knocks
    elif i == 7: x = mix((bell(1850, 0.8, 'anvil', 0.5, 0.8, name=n), 0), (bell(1850, 0.5, 'anvil', 0.4, 0.8, name=n), 0.33, 0.5), (bell(1850, 0.4, 'anvil', 0.3, 0.8, name=n), 0.5, 0.3), (bell(1850, 0.3, 'anvil', 0.2, 0.8, name=n), 0.6, 0.2))   # something metal has been dropped
    elif i == 8: x = faster(babble(n, 5, 'small', 'she', 0.75, 0.9), 0.8)                                                                                                                            # a child who talks in the next room
    else: x = lev(beast(n, 2.4, 46, 2.6, 0.4, 0.5) * swell(2.4, 0.8, 1.0), -20)                                                                                                                       # it
    return inside(x, 'close' if i == 3 else 'far', 0.3 if i == 3 else 0.55)
@sound('crypt_far', 6, SMALL - 2, fade=0.4)
def _(n, i):
    if i == 0: x = crumbs(n, 9, 0.9, 500, 2200, 0.008)
    elif i == 1: x = chain(n, 1.0, 10, 2100)
    elif i == 2: x = mix(*[(plate((n, k), 520 + 40 * k, 0.6, 0.12), 0.7 * k) for k in range(3)])
    elif i == 3: x = lev(prayer(n, 5), -20)
    elif i == 4: x = creak(n, 1.4, 9, 15, ((150, 8), (340, 9), (800, 8)), 0.45)
    else: x = mix((drop(n, 900, 0.08), 0), (drop((n, 2), 760, 0.08), 0.9, 0.7))
    return inside(lp(x, 2600, 1), 'crypt', 0.8)
@sound('plane_far', 10, SMALL - 3, fade=0.5)
def _(n, i):
    r = seed(n)
    if i == 0: x = bell(hz('A3'), 4.0, 'church', 4.0, 0.8, name=n)                                                                                                                                     # a bell nobody rings
    elif i == 1: x = hummed([(hz(q), b) for q, b in (('E3', 0.6), ('G3', 0.6), ('E3', 0.6), ('D3', 1.2))], 'she' if False else 'he', n)                                                                  # somebody hums on another island
    elif i == 2: x = mix(*[(creak((n, k), 1.0, 14, 26, ((230, 9), (540, 9), (1100, 8)), 0.35), 1.6 * k) for k in range(2)])                                                                             # a rope, a pier
    elif i == 3: x = add(*[pipe(hz(q), 3.0, 0.4, 0.6, 1.0, 0.002, (n, q)) for q in ('D3', 'A3')])                                                                                                       # a horn in the fog
    elif i == 4: x = mix(*[(snore((n, k), 1.4, 52, 1.1), 2.6 * k, 0.8) for k in range(2)])                                                                                                             # who sleeps up here
    elif i == 5: x = notes_(n, ('B5', 'A5', 'F#5', 'E5', 'B4'), 0.34)                                                                                                                                  # light running down
    elif i == 6: x = reverse(notes_((n, 2), ('E5', 'G5', 'A5', 'D6'), 0.42))
    elif i == 7: x = whispered(babble(n, 7, 'soft', 'she', 1.0, 1.2))
    elif i == 8: x = mix((whoosh(n, 2.2, 160, 520, 0.5, 1.0), 0), (cloth(n, 0.7, 0.3, 0.1), 0.9, 0.5))                                                                                                 # something large passes over
    else: x = mix(*[(piano(hz(q), 3.0, 0.25, name=(n, k)), 0.55 * k) for k, q in enumerate(('E5', 'G5', 'E5', 'D5'))])
    return inside(lp(x, 2200, 1), 'sky', 0.9)
def notes_(name, names, gap): return mix(*[(bell(hz(q), 2.4, 'celesta', 2.0, 0.7, name=(name, k)), gap * k) for k, q in enumerate(names)])
@sound('nest_far', 5, SMALL - 1, fade=0.4)
def _(n, i):
    if i == 0: x = scatter(n, 14, 1.6, lambda k: bone(k, float(seed(k).uniform(260, 1200)), 0.7), thin=1.0)
    elif i == 1: x = gurgle(n, 2.2, 1.4)
    elif i == 2: x = mix((creak(n, 1.6, 7, 13, ((100, 7), (240, 8), (560, 8)), 0.5), 0), (squelch(n, 0.7, 170), 1.2, 0.6))
    elif i == 3: x = mix((breath(n, 2.4, 'in', 300, 1.8), 0), (breath((n, 2), 2.8, 'out', 260, 1.8), 2.6))
    else: x = faster(babble(n, 4, 'soft', 'she', 1.0, 1.6), 0.85)                                                                                                                                      # someone it has eaten
    return inside(lp(x, 2000, 1), 'hall', 0.7)
@sound('heart_near', 3, SMALL + 3)
def _(n, i): return heart(n, 0, 56 - 2 * i, 0.25 + 0.02 * i)
