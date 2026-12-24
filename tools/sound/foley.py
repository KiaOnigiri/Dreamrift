"""Things that touch things: knocks, steps, cloth, paper, sand, water, doors, whips of air. Each returns one line, about as loud as its force says; `name` is its chance."""
import math
import numpy as np
from .kit import *

# ------------------------------------------------------------------------------------------------------------------ one touch

def tick(name, lo=1500, hi=7000, t=0.006):
    """The dry click at the very start of a blow."""
    d = t * 4; return noise(d, (name, 'tick'), lo, hi) * die(d, t * 2.2)

def thud(name, f=90, t60=0.12, drop=0.6, d=None):
    """The weight of a blow: a low note that sinks as it dies."""
    d = d or t60 * 1.4; x = T(d); g = f * (1 - drop * 0.5 * (1 - np.exp(-x / (t60 * 0.25)))); return np.sin(TAU * np.cumsum(g) / SR) * np.exp(-6.908 * x / t60) * line(d, (0, 0), (0.002, 1), (d, 1))

def burst(name, *parts, d=None):
    """A blow on something that does not ring: noise that is deepest at last. Parts are (hertz, octaves wide, seconds to die, how strong)."""
    d = d or max(p[2] for p in parts) * 1.3 + 0.02
    def g(t, f): return sum(a * hum(f, h, w) * np.exp(-6.908 * np.maximum(0, t - 0.003) / (l * (1 + 0.35 * np.log2(h / f).clip(-1.2, 1.5)))) for h, w, l, a in parts)
    x = paint(d, g, (name, 'burst'), 256) * 6; k = int(SR * 0.0015); x[:k] *= np.linspace(0, 1, k); return x

def knock(name, f=320, hard=0.5, t60=0.11, body='wood', low=0.7):
    """Something solid struck: the click, the ring of the body, the dull part of the blow, the weight."""
    r = seed((name, 'knock')); f = f * r.uniform(0.94, 1.06); d = max(0.12, t60 * 1.6)
    p = [(f * k * r.uniform(0.985, 1.015), a * (0.45 + hard * 0.75) ** i * r.uniform(0.7, 1.25), t60 * l * r.uniform(0.85, 1.2)) for i, (k, a, l) in enumerate(BODY[body])]
    return mix((modes(d, p, 0.0022 - 0.0016 * hard, name), 0), (burst(name, (min(f, 900), 1.1, t60 * 0.6, 0.8), (min(f * 3, 3200), 1.0, t60 * 0.35, 0.4 * hard)), 0, 0.5), (tick(name, 700 + 1500 * hard, 2600 + 6000 * hard, 0.004), 0, 0.4 + 0.7 * hard), (thud(name, max(60, min(f, 700) * 0.33), 0.09), 0, low), d=d)

def scatter(name, n, d, make, first=0.0, thin=1.6):
    """What falls after: n small touches, closer together at first."""
    r = seed((name, 'scatter')); return mix(*[(make((name, i)), first + d * r.uniform(0, 1) ** thin, r.uniform(0.25, 1.0) * (1 - 0.5 * i / max(n, 1))) for i in range(n)])

def crumbs(name, n=10, d=0.25, lo=1200, hi=5200, t=0.008):
    """Grit: little stones and splinters."""
    r = seed((name, 'crumb')); f = r.uniform(lo, hi, n); return scatter(name, n, d, lambda k: ring(noise(t * 4, k, 300, 9000), float(f[k[1]]), 4) * die(t * 4, t * 2) * 3)

# ------------------------------------------------------------------------------------------------------------------ what gives way

def cloth(name, d=0.3, soft=0.5, d1=None):
    """Woven stuff moving over itself: most of it is low, a wing of heavy air, and only a little of it is the rubbing."""
    a = d1 or d * 0.35; m = lambda x, y: x + (y - x) * soft
    g = lambda t, f: curve(f, (45, -9), (90, m(-6, -4)), (180, m(-1, 0)), (400, m(0, -1)), (1000, m(-5, -9)), (2000, m(-10, -17)), (4000, m(-16, -24)), (9000, m(-26, -36))) * np.interp(t, [0, a, d], [0, 1, 0]) ** 1.3
    x = paint(d, g, (name, 'cloth'), 512); return x * (0.35 + 0.65 * wander(d, 0.028, (name, 'fold')) ** 1.4) * (0.7 + 0.3 * wander(d, 0.009, (name, 'rub'))) * 5

def paper(name, d=0.35, crisp=0.6):
    """A sheet handled: the flap of it is low and dull, its edge flicks, and the crackle lies thinly over that."""
    r = seed((name, 'pp')); k = d * r.uniform(0.5, 0.68)
    g = lambda t, f: curve(f, (50, -5), (110, -5), (250, -9), (500, -7), (1000, -3), (2000, -7 + 4 * crisp), (3500, -13 + 6 * crisp), (6500, -19 + 8 * crisp), (12000, -32 + 8 * crisp)) * np.interp(t, [0, d * 0.28, k, d], [0, 1, 0.65, 0]) ** 1.2
    x = paint(d, g, (name, 'paper'), 512) * (0.2 + 0.8 * wander(d, 0.022, (name, 'bend')) ** 1.6) * (0.6 + 0.4 * wander(d, 0.008, (name, 'grain'))) * 4
    c = lp(grains(d, lambda t: 110 * crisp * math.sin(math.pi * min(1, t / d)), lambda r, t: noise(0.006, (name, 'c', round(t, 4)), 900, 7000) * die(0.006, 0.005) * r.exponential(0.7), (name, 'crackle')), 6000, 1)
    return mix((x, 0), (c, 0, crisp * 0.7), (burst((name, 'flick'), (650, 0.9, 0.035, 0.9), (1900, 0.9, 0.025, 0.5), (130, 0.8, 0.05, 0.7)), k, 0.9), d=d + 0.05)

def leaves(name, d=0.35, dry=0.4):
    """Leaves and grass brushed."""
    g = lambda t, f: curve(f, (50, -16), (120, -7), (300, -7), (600, -6), (1100, -1), (2200, -3), (4500, -5 + 3 * dry), (7000, -8 + 4 * dry), (13000, -17)) * np.interp(t, [0, d * 0.25, d], [0, 1, 0]) ** 1.4; x = paint(d, g, (name, 'leaf'), 512) * (0.3 + 0.7 * wander(d, 0.016, (name, 'b')) ** 1.6) * 3
    return x + grains(d, lambda t: 90 * (1 - t / d), lambda r, t: ring(noise(0.01, (name, t), 600, 9000), r.uniform(1200, 5200), 2.5) * die(0.01, 0.007) * r.exponential(1.0) * (0.8 + dry * 2), (name, 'snap')) * 0.8

def sand(name, d=0.5, attack=0.1, fine=0.6):
    """Very many grains running: a heap of it is as wide as the sea (fine near 0.3), a pinch of it only hisses (fine near 1)."""
    low = -30 * max(0.0, fine - 0.3); g = lambda t, f: curve(f, (50, -14 + low), (125, -7 + low), (300, -4 + low * 0.8), (700, -3 + low * 0.5), (1500, -3 + low * 0.2), (3000, -3), (5500, -1), (8000, -4), (14000, -13)) * np.interp(t, [0, attack, d], [0, 1, 0]) ** 1.5; x = paint(d, g, (name, 'sand'), 256)
    return x * 2.4 * (0.7 + 0.3 * wander(d, 0.006, (name, 'g'))) + grains(d, lambda t: 380 * np.interp(t, [0, attack, d], [0.2, 1, 0]), lambda r, t: ring(noise(0.004, (name, t), 1200, 11000), r.uniform(2000, 7500), 2.5) * die(0.004, 0.003) * r.exponential(0.6), (name, 'grain'))

def puff(name, d=0.28, f=420, air=0.35, attack=0.02):
    """Something without weight gives: a cloud, a pillow."""
    g = lambda t, q: (hum(q, f * np.interp(t, [0, d], [1.25, 0.7]), 0.75) + air * hum(q, 3400, 1.0) * np.interp(t, [0, d], [1, 0.2])) * np.interp(t, [0, attack, d], [0, 1, 0]) ** 1.8; return paint(d, g, (name, 'puff'), 512) * 5 + thud(name, 74, 0.09, d=d) * 0.35

def squelch(name, d=0.3, f=300):
    """Wet flesh: the dull push, the mouth it makes, the spit of it."""
    x = T(d); g = f * np.interp(x, [0, d * 0.3, d], [0.6, 1.7, 0.8]) * (1 + 0.25 * wander(d, 0.02, (name, 'w'), -1, 1)); at = lambda t: np.interp(t, x[::200], g[::200])
    k = lambda t, q: (hum(q, at(t), 0.32) + 0.55 * hum(q, 2.7 * at(t), 0.35) + curve(q, (45, -5), (110, -5), (300, -9), (1000, -15), (3000, -17), (7000, -20), (13000, -28))) * np.interp(t, [0, d * 0.2, d], [0, 1, 0])
    return paint(d, k, (name, 'wet'), 512) * 5 * (0.4 + 0.6 * wander(d, 0.014, (name, 'm')) ** 1.5) + bubbles((name, 'b'), d, 26, 200, 800) * 0.45 + thud((name, 'push'), 78, min(0.14, d * 0.6), d=d) * 0.5

# ------------------------------------------------------------------------------------------------------------------ water and what is poured

def drop(name, f=900, t60=0.07, rise=0.35):
    """One bubble closing under water."""
    d = t60 * 1.5; x = T(d); g = f * (1 + rise * x / t60); return np.sin(TAU * np.cumsum(g) / SR) * np.exp(-6.908 * x / t60) * line(d, (0, 0), (0.0012, 1), (d, 1))

def bubbles(name, d=0.8, rate=18, lo=350, hi=1500, env=None):
    """Many of them, large and small."""
    e = env or (lambda t: 1.0); return grains(d, lambda t: rate * e(t), lambda r, t: drop(name, float(np.exp(r.uniform(math.log(lo), math.log(hi)))), r.uniform(0.03, 0.09), r.uniform(0.1, 0.8)) * r.uniform(0.25, 1.0), (name, 'bubble'))

def splash(name, d=0.7, size=0.5):
    """Something falls into water: the blow is deep, what flies up is wide, and drops come after."""
    g = lambda t, f: (hum(f, 130 - 50 * size, 0.9) * 1.6 * np.exp(-t * 16) + (hum(f, 1100 - 600 * size, 1.4) + 0.45 * hum(f, 4200, 1.0))) * np.interp(t, [0, 0.012, 0.12, d], [0, 1, 0.35, 0]) ** 1.3; return paint(d, g, (name, 'splash'), 512) * 5 + bubbles((name, 'after'), d, 45, 400 - 200 * size, 1900, lambda t: np.interp(t, [0, 0.06, d], [0, 1, 0])) * 0.5

def pour(name, d=1.0, f0=420, f1=1100):
    """A vessel filling: the note of the air left in it climbs."""
    x = T(d); g = np.interp(x, [0, d], [f0, f1]); k = lambda t, f: (hum(f, np.interp(t, [0, d], [f0, f1]), 0.12) * 2 + 0.25 * hum(f, 2600, 1.0)) * np.interp(t, [0, 0.08, d * 0.85, d], [0, 1, 0.9, 0]); return paint(d, k, (name, 'pour'), 1024) * 6 + bubbles((name, 'in'), d, 38, min(f0, f1) * 0.9, max(f0, f1) * 1.6, lambda t: np.interp(t, [0, 0.1, d * 0.8, d], [0, 1, 1, 0])) * 0.55

# ------------------------------------------------------------------------------------------------------------------ rubbing, tearing, air

def creak(name, d=0.8, f0=45, f1=85, body=((420, 9), (980, 10), (1750, 8), (2900, 7)), uneven=0.25):
    """Wood or a hinge under strain: it holds and lets go, holds and lets go, and the body answers each time."""
    r = seed((name, 'creak')); out = silence(d + 0.2); t = 0.02
    while t < d - 0.02:
        u = t / d; f = f0 + (f1 - f0) * u; a = math.sin(math.pi * u) ** 0.6 * r.uniform(0.5, 1.0); i = int(SR * t); c = noise(0.004, (name, round(t, 5)), 200, 9000) * die(0.004, 0.004) * a; out[i:i + len(c)] += c; t += (1 / f) * (1 + uneven * r.uniform(-1, 1))
    return sum(ring(out, f * r.uniform(0.95, 1.05), q) * (1.0 / (i + 1) ** 0.5) for i, (f, q) in enumerate(body)) * 3

def tear(name, d=0.5, coarse=0.5):
    """Cloth going thread by thread."""
    e = lambda t: np.interp(t, [0, 0.05, d * 0.7, d], [0.2, 1, 0.9, 0]); a = grains(d, lambda t: (230 - 120 * coarse) * e(t), lambda r, t: ring(noise(0.007, (name, t), 400, 9000), r.uniform(700, 4800), 1.6) * die(0.007, 0.006) * r.exponential(1.0), (name, 'thread'))
    return a * 2 + paint(d, lambda t, f: curve(f / (1 + 0.6 * t / d), (60, -16), (150, -9), (400, -5), (900, -1), (1800, 0), (3500, -4), (7000, -11), (13000, -22)) * np.interp(t, [0, 0.06, d * 0.8, d], [0, 0.7, 1, 0]), (name, 'rip'), 256) * 1.8

def whoosh(name, d=0.5, f0=400, f1=1400, peak=0.5, width=0.55, air=0.2):
    """Something passes through the air: a wide low wind with one place in it that whistles by. width near 1 is a cloak, near 0.3 a blade."""
    p = d * peak; k = width / 0.55
    def g(t, f):
        q = np.log2(f / (np.interp(t, [0, p, d], [f0, f1, f0 * 0.8]) * 0.8)); y = np.interp(q, [-5, -3, -2, -1, 0, 1, 2, 3, 4], [-22, -12, -7.5, -3, 0, -5 / k, -17 / k, -24 / k, -32 / k])
        return (10 ** (y / 20) + air * 0.22 * hum(f, 5000, 0.8)) * np.interp(t, [0, p, d], [0, 1, 0]) ** 2.2
    return paint(d, g, (name, 'whoosh'), 512) * 4

def breath(name, d=1.2, way='out', f=900, size=1.0, voice=0.0):
    """Air through a throat; `in` grows towards its end, `out` starts and sinks."""
    e = [(0, 0), (d * 0.75, 1), (d * 0.9, 0.7), (d, 0)] if way == 'in' else [(0, 0), (d * 0.18, 1), (d * 0.5, 0.55), (d, 0)]; ts, vs = [p[0] for p in e], [p[1] for p in e]; k = f / size
    g = lambda t, q: (hum(q, k * (np.interp(t, [0, d], [0.8, 1.25]) if way == 'in' else np.interp(t, [0, d], [1.15, 0.75])), 0.42) + 0.42 * hum(q, k * 2.6, 0.35) + 0.13 * hum(q, k * 5.5, 0.6) + 0.34 * hum(q, k * 0.42, 0.7) + 0.16 * hum(q, 130 / size, 0.9)) * np.interp(t, ts, vs) ** 1.4
    return paint(d, g, (name, 'breath'), 1024) * 7 * (0.85 + 0.15 * wander(d, 0.05, (name, 'b')))

def wind(name, d=8.0, f=500, gust=0.6, width=0.5, slow=2.2, whistle=0.0, side=''):
    """Moving air that never repeats. The same gusts come to both ears, but not the same grains: side tells them apart."""
    a, b = wander(d + 0.2, slow, (name, 'a')), wander(d + 0.2, slow * 0.7, (name, 'b')); at = lambda t, y: np.interp(t, np.arange(len(y))[::400] / SR, y[::400])
    g = lambda t, q: (hum(q, f * 2 ** ((at(t, a) - 0.5) * 1.6 * gust), width) + 0.35 * hum(q, f * 0.3, 0.9) + whistle * hum(q, f * 3.2 * 2 ** ((at(t, b) - 0.5) * 0.7), 0.05) * 1.5) * (1 - gust + gust * at(t, a) ** 1.3 * 1.4); return paint(d, g, (name, 'wind', side) if side else (name, 'wind'), 2048) * 5

def fire(name, d=2.0, rate=14, low=0.4, hiss=0.15):
    c = grains(d, rate, lambda r, t: ring(noise(0.02, (name, t), 300, 12000), float(np.exp(r.uniform(math.log(700), math.log(5200)))), 2.5) * die(0.02, r.uniform(0.004, 0.018)) * r.exponential(0.8), (name, 'crack')) * 3
    return c + paint(d, lambda t, f: hum(f, 130, 0.8) * low + hum(f, 4800, 0.9) * hiss, (name, 'flame'), 1024) * 3 * (0.6 + 0.4 * wander(d, 0.12, (name, 'f')))

def chain(name, d=0.6, links=9, f=3200):
    """Links falling into one another: each a dull knock and a short ring."""
    return scatter(name, links, d, lambda k: add(bell(f * float(seed((k, 'f')).uniform(0.6, 1.3)), 0.14, 'anvil', 0.08, 0.7, name=k) * 0.35, burst(k, (240, 1.0, 0.03, 1.0), (1300, 1.0, 0.03, 0.7), (4600, 0.8, 0.02, 0.5)) * 0.7), thin=1.0)

def whisper(name, d=1.6, rate=6.0, size=1.0):
    """Words with no voice in them."""
    r = seed((name, 'wh')); t = 0.04; pts = []; out = []
    while t < d - 0.15:
        l = r.uniform(0.07, 0.2); s = r.uniform() < 0.35; f1, f2 = (r.uniform(4200, 6500), r.uniform(6500, 9000)) if s else (r.uniform(500, 1200), r.uniform(1400, 2800))
        g = (lambda f1, f2, l, s: lambda q, f: (hum(f, f1 / size, 0.22) + (0.7 if s else 0.55) * hum(f, f2 / size, 0.2)) * np.sin(math.pi * np.clip(q / l, 0, 1)) ** 1.3)(f1, f2, l, s); out.append((paint(l + 0.03, g, (name, round(t, 3)), 512) * 5, t, r.uniform(0.4, 1.0))); t += l * r.uniform(0.75, 1.0) + (r.uniform(0.1, 0.35) if r.uniform() < 0.22 else 0) + 0.6 / rate * r.uniform(0.0, 0.5)
    return mix(*out, d=d)

def reverse(x): return x[..., ::-1].copy()

def two(make, gap=0.075, second=0.55):
    """A step: the heel, and then the rest of the foot."""
    return mix((make('heel'), 0), (make('toe'), gap, second))
