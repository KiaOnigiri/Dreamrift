"""What every sound of the mod is made with: noise painted in time and pitch, bodies that ring, throats, spaces, and the last touch that sets how loud a thing is.

A sound is a function that returns a line of samples (or two lines, left and right, for what has no place in the world). Nothing is recorded; everything is computed,
the same every time: the chance in a sound comes from its own name.
"""
import math, zlib
import numpy as np
from scipy import signal

SR = 44100
TAU = 2 * math.pi

# ------------------------------------------------------------------------------------------------------------------ time, chance, putting together

def seed(name):
    """The chance that belongs to a name."""
    return np.random.default_rng(zlib.crc32(str(name).encode()))

def T(d):
    return np.arange(int(SR * d)) / SR

def silence(d):
    return np.zeros(int(SR * d))

def line(d, *points, curve=1.0):
    """A line through (time, value) points; curve bends each stretch of it (above 1: slow to rise, quick to fall)."""
    x = T(d) if not isinstance(d, np.ndarray) else d
    ts, vs = [p[0] for p in points], [p[1] for p in points]
    if curve == 1.0:
        return np.interp(x, ts, vs)
    out = np.full(len(x), float(vs[0]))
    for (a, va), (b, vb) in zip(points, points[1:]):
        m = (x >= a) & (x < b)
        k = (x[m] - a) / max(b - a, 1e-9)
        out[m] = va + (vb - va) * (k ** curve if vb >= va else 1 - (1 - k) ** curve)
    out[x >= ts[-1]] = vs[-1]
    return out

def die(d, t60):
    """Falls away: sixty decibels in t60 seconds."""
    return np.exp(-6.908 * T(d) / t60)

def swell(d, attack, release, hold=1.0):
    """Rises softly, stands, sinks softly."""
    n = int(SR * d); a, r = max(1, min(n, int(SR * attack))), max(1, min(n, int(SR * release)))
    e = np.full(n, hold); e[:a] *= 0.5 - 0.5 * np.cos(np.linspace(0, math.pi, a)); e[-r:] *= 0.5 + 0.5 * np.cos(np.linspace(0, math.pi, r))
    return e

def shaped(x, attack, release):
    """x itself, rising softly and sinking softly."""
    n = x.shape[-1]; a, r = max(1, min(n, int(SR * attack))), max(1, min(n, int(SR * release))); e = np.ones(n); e[:a] *= 0.5 - 0.5 * np.cos(np.linspace(0, math.pi, a)); e[-r:] *= 0.5 + 0.5 * np.cos(np.linspace(0, math.pi, r)); return x * e

def fit(x, n):
    return x[..., :n] if x.shape[-1] >= n else np.concatenate([x, np.zeros(x.shape[:-1] + (n - x.shape[-1],))], axis=-1)

def mix(*parts, d=None):
    """Lays things over one another: each is (what, when) or (what, when, how loud) or (what, when, how loud, where from left -1 to right +1)."""
    wide = any(p[0].ndim == 2 or len(p) > 3 for p in parts)
    n = max(int(SR * p[1]) + p[0].shape[-1] for p in parts) if d is None else int(SR * d)
    out = np.zeros((2, n)) if wide else np.zeros(n)
    for p in parts:
        x, at, g = p[0], int(SR * p[1]), p[2] if len(p) > 2 else 1.0
        if at >= n: continue
        if wide and x.ndim == 1:
            a = (p[3] if len(p) > 3 else 0.0) * math.pi / 4 + math.pi / 4
            x = np.stack([x * math.cos(a), x * math.sin(a)]) * 1.4142
        x = x[..., :n - at]; out[..., at:at + x.shape[-1]] += x * g
    return out

def add(*xs):
    """Together from the start, whatever their lengths."""
    return mix(*[(x, 0) for x in xs])

def wide(x, seconds=0.012, depth=0.5, name='wide'):
    """One line made into two that differ a little, so that it stands around the head."""
    if x.ndim == 2: return x
    r = seed(name); n = int(SR * seconds)
    def ap(y, k, g): return signal.lfilter(np.r_[-g, np.zeros(k - 1), 1.0], np.r_[1.0, np.zeros(k - 1), -g], y)
    l, q = x, x
    for i in range(3):
        l = ap(l, max(3, int(n * r.uniform(0.2, 1.0))), depth); q = ap(q, max(3, int(n * r.uniform(0.2, 1.0))), -depth)
    return np.stack([l, q])

def faster(x, ratio):
    """Played faster (and higher) or slower (and lower); ratio may change along the way."""
    n = x.shape[-1]
    if np.isscalar(ratio): at = np.arange(int(n / ratio)) * ratio
    else: at = np.cumsum(ratio); at = at[at < n - 1]
    f = lambda y: np.interp(at, np.arange(n), y)
    return f(x) if x.ndim == 1 else np.stack([f(y) for y in x])

def stretch(x, k, grain=0.09, name='stretch'):
    """Made longer (k above 1) at the same pitch, in soft overlapping grains."""
    r = seed(name); g = int(SR * grain); hop = g // 4; w = np.hanning(g); n = int(len(x) * k); out = np.zeros(n + g)
    x = fit(x, max(len(x), g + 1))
    for i in range(0, n, hop):
        a = int(np.clip(i / k + r.uniform(-0.2, 0.2) * g, 0, len(x) - g)); out[i:i + g] += x[a:a + g] * w
    return out[:n] * 0.5

def octave(x, ratio=2.0, name='octave'):
    """The same line higher (or lower) at the same speed."""
    return fit(stretch(faster(x, ratio), ratio, name=name), len(x))

# ------------------------------------------------------------------------------------------------------------------ filters

def lp(x, f, order=2): return signal.sosfilt(signal.butter(order, min(f, SR * 0.49), 'low', fs=SR, output='sos'), x)
def hp(x, f, order=2): return signal.sosfilt(signal.butter(order, f, 'high', fs=SR, output='sos'), x)
def bp(x, lo, hi, order=2): return hp(lp(x, hi, order), lo, order)

def _biquad(kind, f, q, gain=0.0):
    a = 10 ** (gain / 40); w = TAU * min(f, SR * 0.48) / SR; al = math.sin(w) / (2 * q); c = math.cos(w)
    if kind == 'peak': b, d = [1 + al * a, -2 * c, 1 - al * a], [1 + al / a, -2 * c, 1 - al / a]
    elif kind == 'res': b, d = [al, 0, -al], [1 + al, -2 * c, 1 - al]
    elif kind == 'low':
        s = 2 * math.sqrt(a) * al; b = [a * ((a + 1) - (a - 1) * c + s), 2 * a * ((a - 1) - (a + 1) * c), a * ((a + 1) - (a - 1) * c - s)]
        d = [(a + 1) + (a - 1) * c + s, -2 * ((a - 1) + (a + 1) * c), (a + 1) + (a - 1) * c - s]
    else:
        s = 2 * math.sqrt(a) * al; b = [a * ((a + 1) + (a - 1) * c + s), -2 * a * ((a - 1) + (a + 1) * c), a * ((a + 1) + (a - 1) * c - s)]
        d = [(a + 1) - (a - 1) * c + s, 2 * ((a - 1) - (a + 1) * c), (a + 1) - (a - 1) * c - s]
    return np.array(b) / d[0], np.array(d) / d[0]

def eq(x, *bands):
    """Bands: ('peak'|'low'|'high', hertz, decibels[, q])."""
    for b in bands:
        n, d = _biquad(b[0], b[1], b[3] if len(b) > 3 else 0.8, b[2]); x = signal.lfilter(n, d, x)
    return x

def ring(x, f, q):
    """One resonance: what of x a body with that note answers to."""
    b, a = _biquad('res', f, q); return signal.lfilter(b, a, x)

def warm(x, drive=1.5, bias=0.0):
    """Pushed until it rounds: thicker, with overtones of its own."""
    m = np.max(np.abs(x)) + 1e-9; y = np.tanh((x / m + bias) * drive) - math.tanh(bias * drive); return y / (np.max(np.abs(y)) + 1e-9) * m

# ------------------------------------------------------------------------------------------------------------------ noise, painted

def lay(frames, hop):
    """Frames laid over one another, each a hop later than the last."""
    k, win = frames.shape; m = -(-win // hop); out = np.zeros((k + m) * hop + win)
    for j in range(m):
        q = frames[j::m]
        if len(q) == 0: continue
        z = np.zeros((len(q), m * hop)); z[:, :win] = q; z = z.ravel(); out[j * hop:j * hop + len(z)] += z[:len(out) - j * hop]
    return out[:(k - 1) * hop + win]

def paint(d, shape, name='paint', win=1024, steps=4):
    """Noise painted in time and pitch: shape(t, f) says how strong it is at every moment (t, a column of seconds) and hertz (f, a row)."""
    r = seed(name); n = int(SR * d); hop = win // steps; k = n // hop + steps + 1; w = np.hanning(win + 1)[:-1]
    f = np.fft.rfftfreq(win, 1 / SR)[None]; t = (np.arange(k) * hop / SR)[:, None]; g = np.broadcast_to(shape(t, np.maximum(f, 1.0)), (k, win // 2 + 1))
    s = np.fft.rfft(r.standard_normal((k, win)) * w, axis=1) * g; return lay(np.fft.irfft(s, win, axis=1) * w, hop)[:n] * 0.5

def hum(f, at, octaves):
    """A soft hill of pitch around at hertz, so many octaves wide."""
    return np.exp(-0.5 * (np.log2(f / at) / octaves) ** 2)

def shelf(f, lo=0.0, hi=1e9, steep=2.0):
    """Lets through what lies between lo and hi."""
    g = 1.0
    if np.any(np.asarray(lo) > 0): g = g / (1 + (np.asarray(lo) / f) ** (2 * steep)) ** 0.5
    return g / (1 + (f / hi) ** (2 * steep)) ** 0.5

def curve(f, *points):
    """How strong noise is over pitch, as measured on real things: (hertz, decibels), and a straight line between them."""
    return 10 ** (np.interp(np.log2(f), [math.log2(p[0]) for p in points], [p[1] for p in points]) / 20)

def pink(f, tilt=0.5): return (f / 1000.0) ** -tilt

def noise(d, name='noise', lo=40.0, hi=16000.0, tilt=0.0):
    r = seed(name); n = int(SR * d); x = np.fft.rfft(r.standard_normal(n)); f = np.maximum(np.fft.rfftfreq(n, 1 / SR), 1.0)
    return np.fft.irfft(x * shelf(f, lo, hi) * pink(f, tilt), n)

def wander(d, slow, name='wander', low=0.0, high=1.0):
    """A value that drifts without a pattern between low and high, about `slow` seconds from turn to turn."""
    r = seed(name); k = int(d / slow) + 4; p = r.uniform(0, 1, k); x = T(d) / slow; i = x.astype(int); u = x - i; u = u * u * (3 - 2 * u)
    return low + (high - low) * (p[i] * (1 - u) + p[i + 1] * u)

def grains(d, rate, make, name='grains', at=None):
    """Many small things one after another by chance: rate (a number, or a function of time) of them in a second; make(rng, time) returns each."""
    r = seed(name); out = silence(d); f = rate if callable(rate) else (lambda t: rate); top = max(f(t) for t in np.linspace(0, d, 64)) + 1e-9; t = 0.0
    while True:
        t += r.exponential(1.0 / top)
        if t >= d: return out
        if r.uniform() * top > f(t): continue
        x = make(r, t); i = int(SR * t); n = min(len(x), len(out) - i); out[i:i + n] += x[:n]

# ------------------------------------------------------------------------------------------------------------------ bodies that ring

def modes(d, parts, soft=0.0008, name='modes'):
    """A struck body: parts are (hertz, how strong, seconds to die by sixty decibels). Soft is how long the blow touches it."""
    x = T(d); r = seed(name); out = np.zeros(len(x))
    for f, a, t60 in parts:
        if f >= SR * 0.46 or a == 0: continue
        n = min(len(x), int(SR * t60 * 1.3) + 8); q = math.exp(-6.908 / (t60 * SR)); w = TAU * f / SR; p = r.uniform(0, 0.4); hit = np.zeros(n); hit[0] = a * math.sin(p)
        if n > 1: hit[1] = a * q * math.sin(w - p)
        out[:n] += signal.lfilter([1.0], [1.0, -2 * q * math.cos(w), q * q], hit)              # (a sine that dies, reckoned from its two last values: far quicker than by sines)
    k = max(2, int(SR * soft)); out[:k] *= 0.5 - 0.5 * np.cos(np.linspace(0, math.pi, k)); return out

BODY = {   # how the overtones of a thing stand to its note, how strong they are and how long they last beside it
    'chime':    [(1, 1.0, 1.0), (2.756, 0.45, 0.55), (5.404, 0.22, 0.28), (8.933, 0.10, 0.15), (13.34, 0.04, 0.08)],
    'glass':    [(1, 1.0, 1.0), (2.32, 0.38, 0.7), (4.25, 0.20, 0.45), (6.63, 0.11, 0.3), (9.38, 0.05, 0.2)],
    'crystal':  [(1, 0.8, 0.8), (1.52, 0.5, 0.9), (2.61, 0.6, 0.6), (3.77, 0.4, 0.45), (5.19, 0.3, 0.35), (7.12, 0.2, 0.22), (9.6, 0.1, 0.15)],
    'musicbox': [(1, 1.0, 1.0), (2.0, 0.10, 0.5), (3.01, 0.16, 0.35), (6.27, 0.22, 0.16), (11.9, 0.06, 0.07)],
    'celesta':  [(1, 1.0, 1.0), (2.0, 0.05, 0.8), (3.99, 0.16, 0.3), (9.2, 0.05, 0.1)],
    'kalimba':  [(1, 1.0, 1.0), (2.0, 0.08, 0.6), (5.42, 0.22, 0.14), (13.9, 0.08, 0.05)],
    'bowl':     [(1, 1.0, 1.0), (2.83, 0.55, 0.75), (5.42, 0.28, 0.5), (8.77, 0.14, 0.32), (12.9, 0.05, 0.2)],
    'church':   [(0.5, 0.55, 1.6), (1, 0.8, 1.0), (1.19, 0.55, 0.9), (1.5, 0.35, 0.7), (2.0, 1.0, 0.65), (2.51, 0.25, 0.4), (2.67, 0.25, 0.4), (3.01, 0.35, 0.35), (4.17, 0.25, 0.25), (5.43, 0.14, 0.18), (6.8, 0.08, 0.12)],
    'gong':     [(1, 1.0, 1.0), (1.33, 0.7, 0.9), (1.71, 0.6, 0.8), (2.12, 0.55, 0.75), (2.68, 0.5, 0.6), (3.24, 0.4, 0.55), (4.03, 0.35, 0.45), (5.2, 0.25, 0.35), (6.7, 0.18, 0.28), (8.9, 0.1, 0.2)],
    'wood':     [(1, 1.0, 1.0), (2.57, 0.5, 0.6), (4.62, 0.3, 0.4), (6.9, 0.18, 0.3), (9.8, 0.08, 0.2)],
    'anvil':    [(1, 0.5, 0.6), (1.58, 0.7, 0.9), (2.24, 0.8, 1.0), (3.47, 0.7, 0.8), (4.91, 0.55, 0.6), (6.82, 0.35, 0.42), (9.17, 0.2, 0.3)],
}

def bell(f, d, body='chime', t60=2.0, bright=1.0, beat=0.0012, soft=0.0008, name='bell'):
    """One struck note of a body. Each overtone is a pair that do not quite agree, as in every real bell, and so it lives while it dies."""
    r = seed((name, body, round(f, 2))); p = []
    for i, (k, a, l) in enumerate(BODY[body]):
        a = a * bright ** i * r.uniform(0.85, 1.15); s = beat * r.uniform(0.5, 1.5)
        p += [(f * k * (1 - s), a * 0.6, t60 * l), (f * k * (1 + s), a * 0.4, t60 * l * r.uniform(0.8, 1.1))]
    return modes(d, p, soft, name)

def pluck(f, d, bright=0.5, t60=2.5, name='pluck', body=True):
    """A string plucked: harp, lute, a thread drawn tight."""
    r = seed((name, round(f, 2))); n = int(SR * d); period = SR / f - 0.5; k = int(period); fr = period - k; g = 10 ** (-3.0 / (f * t60)); s = 0.5 + 0.48 * (1 - bright) * 0.5
    x = np.zeros(n); b = r.uniform(-1, 1, k + 1); b = lp(np.tile(b, 3), 1200 + 9000 * bright)[k + 1:2 * (k + 1)]; p = max(1, int((k + 1) * 0.18)); b = b - np.roll(b, p); x[:len(b)] = b - np.mean(b)
    a = np.zeros(k + 3); a[0] = 1.0; c = g * np.convolve([1 - fr, fr], [s, 1 - s]); a[k:k + 3] -= c
    y = signal.lfilter([1.0], a, x)
    if body: y = y + 0.35 * ring(y, 210, 2.5) + 0.25 * ring(y, 430, 3)
    return y * line(d, (0, 0), (0.0015, 1), (max(d - 0.03, 0.002), 1), (d, 0))

def piano(f, d, force=0.5, t60=None, felt=0.6, name='piano'):
    """A soft old piano: strings that are a little sharp in their overtones, a hammer of felt, the wood behind it."""
    r = seed((name, round(f, 2), round(force, 2))); t60 = t60 or np.interp(math.log2(f / 440), [-4, -2, 0, 2, 4], [14, 11, 7, 3.2, 1.2]); B = 0.0004 * (f / 262) ** 0.9 + 0.00008; p = []
    top = 900 + 5200 * force * (1.2 - felt)
    for k in range(1, 40):
        fk = f * k * math.sqrt(1 + B * k * k)
        if fk > 11000: break
        a = (abs(math.sin(math.pi * k * 0.122)) + 0.05) / k ** 0.75 * math.exp(-fk / top) * r.uniform(0.7, 1.2); l = t60 / (1 + 0.22 * (k - 1) + (fk / 3800) ** 1.6)
        p += [(fk * (1 - 0.00035), a * 0.7, l * 0.42), (fk * (1 + 0.0004), a * 0.3, l)]
    x = modes(d, p, 0.0035 - 0.002 * force, name); knock = lp(noise(0.09, (name, 'k', round(f, 1)), 60, 700), 420) * die(0.09, 0.07) * 0.06 * (0.4 + force)
    return mix((x, 0.0), (knock, 0.0), d=d) * line(d, (0, 1), (max(0.01, d - 0.15), 1), (d, 0))

def _saw(phase, top):
    """A saw of so many overtones only, that nothing folds back."""
    a, b, c = np.zeros(len(phase)), np.sin(TAU * phase), 2 * np.cos(TAU * phase); out = b.copy()
    for k in range(2, top + 1): a, b = b, c * b - a; out += b / k                              # (each overtone from the two below it)
    return out

def strings(f, d, voices=5, bright=1.0, attack=0.6, release=1.0, name='strings'):
    """Several bows on one note, none quite with the others. Two lines."""
    out = np.zeros((2, int(SR * d))); x = T(d)
    for v in range(voices):
        r = seed((name, round(f, 2), v)); det = r.uniform(-7, 7) / 1200; vib = r.uniform(4.6, 5.8); g = f * 2 ** (det + 0.0035 * np.sin(TAU * vib * x + r.uniform(0, 6)) * np.minimum(1, x / 0.8) + 0.002 * wander(d, 0.5, (name, v, 'd'), -1, 1))
        y = _saw(np.cumsum(g) / SR + r.uniform(), int(min(28, 9000 / f))); y += noise(d, (name, v, 'bow'), f * 1.5, 5000) * 0.05
        a = r.uniform(0.15, 0.85) * math.pi / 2; y *= 0.8 + 0.2 * wander(d, 0.35, (name, v, 'a')); out += np.stack([y * math.cos(a), y * math.sin(a)])
    out = lp(out, 700 + 2600 * bright, 1); out = eq(out, ('peak', 300, 2.5, 1.2), ('peak', 1100, -2, 1.0), ('peak', 2600, 2 * bright, 1.5)); return out / voices * swell(d, attack, release)

VOWEL = {   # (hertz, width, decibels) of the first five resonances of a throat
    'a': [(730, 90, 0), (1090, 110, -5), (2440, 160, -18), (3400, 220, -24), (4300, 300, -32)], 'o': [(450, 70, 0), (800, 90, -7), (2620, 150, -26), (3300, 220, -30), (4200, 300, -36)],
    'u': [(310, 60, 0), (720, 80, -12), (2300, 150, -32), (3200, 220, -36), (4100, 300, -42)], 'e': [(530, 70, 0), (1840, 110, -10), (2480, 160, -16), (3500, 220, -24), (4400, 300, -32)],
    'i': [(290, 60, 0), (2250, 110, -16), (2950, 160, -18), (3600, 220, -24), (4500, 300, -34)], 'y': [(500, 70, 0), (1450, 110, -10), (2450, 160, -20), (3400, 220, -28), (4300, 300, -34)],
    'm': [(260, 60, 0), (1000, 200, -26), (2200, 250, -32), (3000, 300, -38), (4000, 400, -44)], 'n': [(280, 60, 0), (1500, 250, -28), (2500, 250, -32), (3300, 300, -38), (4200, 400, -44)],
}

def throat(x, path, size=1.0, wet=1.0):
    """A buzz led through a throat: path is (time, vowel) or (time, list of resonances), and the throat goes from one to the next. Size above 1 is a larger beast."""
    n = len(x); win = 1024; hop = 256; w = np.hanning(win + 1)[:-1]; k = n // hop + 5; pad = np.concatenate([np.zeros(win), x, np.zeros(win * 2)]); f = np.fft.rfftfreq(win, 1 / SR)[None]
    pts = [(t, VOWEL[v] if isinstance(v, str) else v) for t, v in path]; tm = np.arange(k) * hop / SR - win / 2 / SR; g = np.zeros((k, win // 2 + 1))
    for j in range(min(len(p) for _, p in pts)):
        c = np.interp(tm, [t for t, _ in pts], [p[j][0] for _, p in pts])[:, None] / size; b = np.interp(tm, [t for t, _ in pts], [p[j][1] for _, p in pts])[:, None] / size ** 0.5; a = 10 ** (np.interp(tm, [t for t, _ in pts], [p[j][2] for _, p in pts])[:, None] / 20)
        g += a / np.sqrt(1 + ((f - c) / b) ** 2 * (1 + (f - c) / c * 0.3).clip(0.5, 2))
    i = np.arange(k)[:, None] * hop + win // 2 + np.arange(win)[None]; pad = fit(pad, i[-1, -1] + 1); y = lay(np.fft.irfft(np.fft.rfft(pad[i] * w, axis=1) * (g * wet + (1 - wet)), win, axis=1) * w, hop)
    return fit(y[win // 2:], n) / 1.5

def cords(f, d, rough=0.02, breath=0.05, sub=0.0, tense=0.5, name='cords'):
    """What the throat is given: a buzz that is never twice the same. f, hertz (a number or a line); rough, how uneven; sub, how much every second beat is stronger: gravel."""
    r = seed((name, 'cords')); n = int(SR * d); f = np.broadcast_to(np.asarray(f, float), (n,)) if np.ndim(f) == 0 else fit(np.asarray(f, float), n)
    slow = 1 + rough * (wander(d, 0.011, (name, 'j'), -1, 1) * 0.8 + wander(d, 0.07, (name, 'k'), -1, 1)); ph = np.cumsum(f * slow) / SR; c = ph.astype(int); u = ph - c
    amp = 1 + rough * 5 * r.uniform(-1, 1, c[-1] + 2)[c]
    if sub: amp = amp * (1 - sub * (c % 2)) * (1 - sub * 0.35 * (c % 3 == 0))
    # the folds open slowly and shut at once: the harder they shut, the brighter the voice
    op, cl = 0.46 - 0.10 * tense, 0.20 - 0.13 * tense; g = np.where(u < op, 0.5 - 0.5 * np.cos(math.pi * u / op), np.where(u < op + cl, np.cos(math.pi * (u - op) / (2 * cl)), 0.0)); y = np.diff(g, prepend=0.0) * SR / np.maximum(f, 20) * 0.22 * amp
    return lp(y, 10000) + noise(d, (name, 'b'), 300, 9000) * breath * (0.35 + np.where(u < op + cl, 1.0, 0.0))

def mumble(name, words, f0=110, size=1.0, tempo=1.0, breath=0.05, rough=0.015, tense=0.6, slide=0.35, tune=0.12, lips='m', air=0.5, nose=0.7, forward=6.0):
    """Speech in no language. Words are strings of vowels; each word leans on its first sound and slides down (or up, where slide is below 0), as the game's own folk do."""
    r = seed((name, 'mumble')); t = 0.02; parts = []; n = len(words)
    for k, w in enumerate(words):
        d = (0.16 + 0.11 * len(w)) * r.uniform(0.9, 1.15) / tempo; x = T(d); u = x / d; top = f0 * (1 + tune * r.uniform(-1, 1)) * (1.10 - 0.16 * k / max(1, n - 1)); s = slide * r.uniform(0.7, 1.2) * (-1 if r.uniform() < 0.18 else 1)
        f = top * (1 + 0.5 * s * np.exp(-u * 4.0) - 0.35 * s * u) * (1 + 0.012 * np.sin(TAU * 5.4 * x)); path = [(0, lips)] + [(0.04 + (d - 0.10) * j / max(1, len(w) - 1) if len(w) > 1 else 0.05, v) for j, v in enumerate(w)] + [(d - 0.05, w[-1]), (d, lips)]
        y = throat(cords(f, d, rough, breath, 0, tense, (name, k)), sorted(path, key=lambda q: q[0]), size); y = eq(y, ('peak', 330, -20 * nose, 1.1), ('peak', 1100, forward + 4 * nose, 0.9), ('high', 1900, forward), ('low', 170, 6 * nose)) * line(d, (0, 0), (0.025, 1), (d * 0.45, 0.8), (d - 0.06, 0.45), (d, 0)) * (1 + 0.12 * wander(d, 0.03, (name, k, 'a'), -1, 1)); parts.append((y, t, r.uniform(0.75, 1.0)))
        if r.uniform() < 0.5 * air + 0.2: q = 0.05 + 0.04 * r.uniform(); parts.append((paint(q, lambda a, b, h=float(r.uniform(2600, 6200)): hum(b, h, 0.35) * np.sin(math.pi * np.clip(a / q, 0, 1)), (name, k, 's'), 256) * 3 * air, max(0, t - q * 0.7), 0.35))
        t += d * r.uniform(0.86, 1.0) + (r.uniform(0.02, 0.12) if r.uniform() < 0.6 else 0.0) / tempo
    return mix(*parts)

def beast(name, d, f0=40, size=2.9, gravel=0.42, wet=0.5, path=None, bend=0.0, open_=0.4, edge=0.2):
    """A throat that was never made for speech: half voice and half torn air, and it shudders without a beat."""
    x = T(d); f = f0 * (1 + bend * np.sin(math.pi * np.clip(x / d, 0, 1) ** 0.8)) * (1 + 0.07 * wander(d, 0.10, (name, 'p'), -1, 1)); path = path or [(0, 'm'), (d * 0.3, 'u'), (d * 0.7, 'o'), (d, 'm')]
    v = cords(f, d, 0.10 + 0.10 * gravel, 0.10, 0.35 + 0.4 * gravel, 0.8, name); torn = noise(d, (name, 'torn'), 60, 7000, 0.35) * (0.25 + 1.5 * wander(d, 0.022, (name, 't'), 0, 1) ** 2.2) * 0.9
    shake = 1 - gravel * 0.75 * wander(d, 1.0 / 31, (name, 'sh')) ** 1.4; low = noise(d, (name, 'low'), 40, 240, 0.2) * (0.3 + 1.2 * wander(d, 0.03, (name, 'l')) ** 1.5) * 0.7
    y = throat((v * (1 - 0.45 * gravel) + torn * (0.35 + gravel * 0.8)) * shake, path, size, 0.93) + low * 0.55 * open_; y = eq(y, ('peak', 900 / size ** 0.4, 5 * edge, 0.9), ('high', 2400, 5 * edge), ('low', 90, 3))
    if wet: y = y + ring(noise(d, (name, 'w'), 300, 5000) * (wander(d, 0.012, (name, 'ww')) ** 5) * 5, 1300, 1.2) * wet * 0.6
    return warm(y, 2.0, 0.08)

def choir(f, d, vowel='u', voices=7, attack=0.9, release=1.4, breath=0.05, name='choir'):
    """Several people on one note, far from one another. Two lines."""
    out = np.zeros((2, int(SR * d))); x = T(d)
    for v in range(voices):
        r = seed((name, round(f, 2), v)); g = f * 2 ** (r.uniform(-9, 9) / 1200 + 0.004 * np.sin(TAU * r.uniform(4.4, 5.9) * x + r.uniform(0, 6)) * np.minimum(1, x / 1.2) + 0.0035 * wander(d, 0.6, (name, v, 'd'), -1, 1))
        y = throat(cords(g, d, 0.008, breath, 0, 0.25, (name, v)), [(0, vowel), (d, vowel)], r.uniform(0.92, 1.1)); a = r.uniform(0.1, 0.9) * math.pi / 2; late = r.uniform(0, 0.12)
        y = y * swell(d, attack * r.uniform(0.8, 1.3), release) * (0.85 + 0.15 * wander(d, 0.7, (name, v, 'a'))); y = np.concatenate([np.zeros(int(SR * late)), y])[:len(x)]; out += np.stack([y * math.cos(a), y * math.sin(a)])
    return out / voices

def pipe(f, d, air=0.25, attack=0.06, release=0.12, vibrato=0.006, name='pipe'):
    """A wooden flute: near a pure tone, the breath over it, a chuff where it begins. f may be a line."""
    x = T(d); n = len(x); g = np.broadcast_to(np.asarray(f, float), (n,)) if np.ndim(f) == 0 else fit(np.asarray(f, float), n); m = float(np.mean(g))
    g = g * (1 + vibrato * np.sin(TAU * 5.1 * x) * np.minimum(1, np.maximum(0, x - 0.18) / 0.35) + 0.003 * wander(d, 0.2, (name, 'w'), -1, 1)); ph = TAU * np.cumsum(g) / SR; e = swell(d, attack, release); b = 0.9 + 0.1 * wander(d, 0.15, (name, 'a'))
    y = (np.sin(ph) + 0.22 * np.sin(2 * ph + 0.5) * e + 0.11 * np.sin(3 * ph + 1.0) * e + 0.03 * np.sin(4 * ph)) * b; w = noise(d, (name, 'air'), 300, 7000); w = ring(w, m, 6) * 2.2 + ring(w, m * 2, 6) * 1.1 + hp(w, 2500) * 0.12
    puff = fit(ring(noise(0.09, (name, 'puff'), 300, 6000), m * 1.5, 2) * die(0.09, 0.07), n) * 0.5; return (y + w * air) * e + puff * air * 2

# ------------------------------------------------------------------------------------------------------------------ spaces

_IR = {}
SPACE = {   # seconds for the middle to die, how much longer the depths and how much shorter the heights live, seconds before it answers, how slowly it fills
    'close': (0.16, 1.0, 0.5, 0.001, 0.002), 'room': (0.45, 1.1, 0.5, 0.004, 0.006), 'wood': (0.30, 1.2, 0.35, 0.002, 0.004), 'hall': (1.7, 1.25, 0.4, 0.016, 0.03), 'crypt': (2.6, 1.4, 0.25, 0.025, 0.02),
    'sky': (3.2, 1.0, 0.45, 0.03, 0.12), 'dream': (2.4, 1.0, 0.5, 0.012, 0.06), 'deep': (5.0, 1.5, 0.16, 0.05, 0.2), 'glass': (2.0, 0.7, 0.9, 0.006, 0.02), 'well': (1.1, 1.6, 0.2, 0.01, 0.01), 'far': (2.2, 1.2, 0.12, 0.09, 0.15),
}

def space(kind, side=0):
    """The answer of a place to one clap."""
    if (kind, side) not in _IR:
        t60, low, high, wait, fill = SPACE[kind]; d = t60 * max(low, 1.0) * 1.05 + wait
        def g(t, f):
            life = t60 * np.interp(np.log2(f), [6, 8, 9.5, 11, 12.5, 14], [low, (1 + low) / 2, 1.0, (1 + high) / 2, high, high * 0.6]); u = np.maximum(0, t - wait); return np.where(t < wait, 0.0, np.exp(-6.908 * u / life) * (1 - np.exp(-u / max(fill, 1e-4) * 3))) * shelf(f, 60, 14000)
        x = paint(d, g, ('space', kind, side), 512); r = seed(('taps', kind, side))
        for _ in range(9):
            i = int(SR * (wait * 0.4 + r.exponential(max(fill, 0.004) * 1.5)))
            if i < len(x): x[i] += r.choice([-1, 1]) * r.uniform(0.3, 1.0) * np.std(x[:SR // 4] if len(x) > SR // 4 else x) * 5
        _IR[kind, side] = x / math.sqrt(np.sum(x * x))
    return _IR[kind, side]

CUT = {'close': 130, 'room': 170, 'wood': 130, 'hall': 170, 'crypt': 190, 'sky': 130, 'dream': 200, 'deep': 60, 'glass': 300, 'well': 110, 'far': 190}   # below this a place does not answer: the weight of a blow stays where it fell

def inside(x, kind='dream', wet=0.3, tail=None, two=False):
    """The sound where it is heard: x and the answer of the place, which goes on after it. Two lines if two, or if x has two."""
    t = SPACE[kind][0] if tail is None else tail; n = x.shape[-1] + int(SR * t); c = CUT[kind]
    if x.ndim == 1 and not two: return fit(x, n) + fit(signal.fftconvolve(hp(x, c), space(kind)), n) * wet
    a, b = (x, x) if x.ndim == 1 else x
    return np.stack([fit(a, n) + fit(signal.fftconvolve(hp(a, c), space(kind, 0)), n) * wet, fit(b, n) + fit(signal.fftconvolve(hp(b, c), space(kind, 1)), n) * wet])

def halo(x, wet=0.35, kind='dream', tail=2.0):
    """A place that answers an octave higher: light round a sound."""
    m = x if x.ndim == 1 else x.mean(axis=0); n = x.shape[-1] + int(SR * tail); u = octave(fit(signal.fftconvolve(m, space(kind)), n), 2.0, 'halo'); u = hp(u, 400)
    if x.ndim == 1: return fit(x, n) + fit(signal.fftconvolve(u, space(kind)), n) * wet
    return fit(x, n) + np.stack([fit(signal.fftconvolve(u, space(kind, s)), n) for s in (0, 1)]) * wet

# ------------------------------------------------------------------------------------------------------------------ the last touch

def _kweight(x):
    x = signal.lfilter([1.53090959966, -2.65097999515, 1.16907559410], [1.0, -1.66365523, 0.71259520], x)       # (the two filters of ITU-R BS.1770, for 44100)
    return signal.lfilter([1.0, -2.0, 1.0], [1.0, -1.98916967, 0.98919159], x)

def loudness(x):
    """How loud it is at its loudest: the strongest four tenths of a second, as an ear weighs them (decibels, LUFS momentary)."""
    y = np.atleast_2d(x); n = int(SR * 0.4); p = sum(np.convolve(_kweight(fit(c, max(len(c), n))) ** 2, np.ones(1), 'same') for c in y); c = np.cumsum(np.r_[0.0, p]); m = (c[n:] - c[:-n]) / n
    return -0.691 + 10 * math.log10(max(np.max(m), 1e-12))

def lev(x, db):
    """x, made as loud as db says (LUFS): layers are put together by ear and not by chance."""
    return x * 10 ** ((db - loudness(x)) / 20)

def limit(x, top=0.89, ahead=0.002, back=0.06):
    """Nothing goes over the top; what would is held down softly beforehand."""
    y = np.max(np.abs(np.atleast_2d(x)), axis=0); need = np.minimum(1.0, top / np.maximum(y, 1e-9)); k = max(1, int(SR * ahead))
    if np.all(need >= 1.0): return x
    from scipy.ndimage import minimum_filter1d
    g = minimum_filter1d(need, 2 * k + 1); a = math.exp(-1.0 / (SR * back)); rel = np.empty_like(g); v = 1.0
    for i in range(0, len(g), 16):                                              # (the way back is slow, so sixteen samples at a time are enough)
        m = np.min(g[i:i + 16]); v = min(m, 1 - (1 - v) * a ** 16); rel[i:i + 16] = v
    g = np.convolve(np.minimum(g, rel), np.hanning(2 * k + 3)[1:-1] / np.sum(np.hanning(2 * k + 3)[1:-1]), 'same'); g[:k] = g[k] if len(g) > k else 1; return np.clip(x * np.minimum(g, 1.0), -top, top)

def finish(x, loud=-20.0, top=0.89, keep=False, low=35.0, fade=0.004):
    """Trimmed of silence, freed of what no ear hears, set to its loudness, and never over the top."""
    x = hp(np.asarray(x, float), low); y = np.max(np.abs(np.atleast_2d(x)), axis=0); m = np.max(y)
    if m <= 0: return x
    if not keep:
        on = np.flatnonzero(y > m * 0.0022)
        a, b = max(0, on[0] - int(SR * 0.002)), min(len(y), on[-1] + int(SR * 0.01)); x = x[..., a:b]; n = x.shape[-1]; k = max(2, int(SR * 0.0012)); r = max(2, min(n // 3, int(SR * max(fade, 0.012))))
        x = x.copy(); x[..., :k] *= np.linspace(0, 1, k); x[..., -r:] *= 0.5 + 0.5 * np.cos(np.linspace(0, math.pi, r))
    g = 10 ** ((loud - loudness(x)) / 20); return limit(x * g, top)

def seamless(x, fade):
    """The end of a line laid over its beginning, so that it may go round for ever. x is longer than the loop by fade seconds."""
    m = int(SR * fade); n = x.shape[-1] - m; out = x[..., :n].copy(); u = np.linspace(0, math.pi / 2, m); out[..., :m] = out[..., :m] * np.sin(u) + x[..., n:] * np.cos(u); return out

NOTE = {'C': 0, 'D': 2, 'E': 4, 'F': 5, 'G': 7, 'A': 9, 'B': 11}
def hz(note):
    """'A4', 'F#3', 'Bb2'."""
    name, o = note.rstrip('0123456789-'), int(note[len(note.rstrip('0123456789-')):]); return 440.0 * 2 ** ((NOTE[name[0]] + name.count('#') - name[1:].count('b') - 9) / 12 + o - 4)
