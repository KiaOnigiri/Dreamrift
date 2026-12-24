"""The voices of the deep, made like the rest of the mod's sounds from nothing but arithmetic: water, brass, chain, breath, and a whale. python3 tools/deep_sounds.py [names]"""
import math, os, sys
import numpy as np
from numpy.fft import rfft, irfft

if 'SR' not in globals():
    # the kit (t, env, decay, noise, band, bell, glide, place, voice, save, hz) is that of gen_sounds.py, up to where its own sounds begin
    _kit = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'gen_sounds.py'), encoding='utf-8').read()
    exec(_kit[:_kit.index('# ---------------------------------------------------------------- the lullaby')])
RNG = np.random.default_rng(480150)
os.makedirs(os.path.join(OUT, 'deep'), exist_ok=True)
_ONLY = [a for a in sys.argv[1:] if not a.startswith('-')] if __name__ == '__main__' and os.path.basename(sys.argv[0]) == 'deep_sounds.py' else []
_VOICES = []


def sound(f):
    _VOICES.append(f)
    return f


def put(name, x, peak=0.6, loops=False):
    # nothing begins or ends in the middle of a wave: a hair's breadth of a rise, a little more of a fall
    x = np.array(x, dtype=np.float64)
    if not loops:
        a, b = int(SR * 0.0015), int(SR * 0.012)
        x[:a] *= np.linspace(0, 1, a)
        x[-b:] *= np.linspace(1, 0, b)
    save('deep/' + name, x, peak)


def zeros(sec):
    return np.zeros(int(SR * sec))


def hall(x, sec=1.6, mix=0.35, dark=1800.0, pre=0.012):
    """What a large body of water does to a sound: a long soft tail with the top taken off."""
    n = int(SR * sec)
    r = band(RNG.standard_normal(n), 60, dark) * np.exp(-np.arange(n) / SR * 5.2 / sec)
    r = r / math.sqrt(np.sum(r * r))
    m = len(x) + n + int(SR * pre)
    y = irfft(rfft(x, m) * rfft(np.concatenate([np.zeros(int(SR * pre)), r]), m), m)
    out = np.concatenate([x * (1 - mix * 0.4), np.zeros(m - len(x))])
    return out + y * mix


def low(x, hi):
    return band(x, 0, hi)


def loop(x, sec, cross=1.5):
    """Cuts sec seconds that run into their own beginning."""
    n, m = int(SR * sec), int(SR * cross)
    assert len(x) >= n + m
    out = x[:n].copy()
    r = np.linspace(0, 1, m)
    out[:m] = x[:m] * np.sqrt(r) + x[n:n + m] * np.sqrt(1 - r)
    return out


def bubble(f, dur=0.09):
    return glide(f, f * 1.9, dur, 1.6) * env(int(SR * dur), 0.004, dur * 0.9, 1.4)


def bubbles(buf, count, a, b, f0=300, f1=1100, gain=0.12):
    for _ in range(count):
        place(buf, bubble(RNG.uniform(f0, f1), RNG.uniform(0.04, 0.11)), RNG.uniform(a, b), gain * RNG.uniform(0.4, 1.0))


def brass(f, dur, half=0.5, hard=1.0):
    """Sheet metal struck: partials that belong to no chord."""
    x = t(dur)
    out = np.zeros_like(x)
    for k, (r, a) in enumerate(((1.0, 1.0), (1.51, 0.7), (2.13, 0.62), (2.74, 0.45), (3.42, 0.38), (4.37, 0.30), (5.81, 0.2), (7.6, 0.12))):
        out += a * hard ** k * np.sin(2 * math.pi * f * r * x + k * 1.7) * decay(len(x), half / (1 + 0.55 * k))
    m = int(SR * 0.003)
    out[:m] *= np.linspace(0, 1, m)
    return out


def creak(f, dur, rough=17.0, seed=0):
    """Metal that slips and holds, slips and holds."""
    x = t(dur)
    r = np.random.default_rng(900 + seed)
    walk = np.cumsum(r.standard_normal(len(x))) / math.sqrt(SR) * 0.5
    ph = np.cumsum(f * (1 + 0.25 * np.sin(2 * math.pi * 0.7 * x + seed) + 0.18 * walk)) / SR
    saw = 2 * (ph % 1.0) - 1
    grip = np.clip(np.sin(2 * math.pi * np.cumsum(rough * (1 + 0.5 * np.sin(2 * math.pi * 0.45 * x))) / SR), 0, 1) ** 0.6
    y = np.zeros_like(x)
    for fc, w, g in ((f * 3.1, f * 0.7, 1.0), (f * 5.3, f * 1.0, 0.7), (f * 9.2, f * 1.4, 0.35)):
        y += g * band(saw, max(40, fc - w), fc + w)
    return y * (0.35 + 0.65 * grip)


def links(dur, rate, hi=5200.0, seed=1):
    """A chain running: each link falls on the one before."""
    r = np.random.default_rng(700 + seed)
    buf = np.zeros(int(SR * (dur + 0.5)))
    at = 0.0
    while at < dur:
        f = r.uniform(900, 2100)
        c = brass(f, 0.22, 0.035, 0.9) * r.uniform(0.5, 1.0) + band(r.standard_normal(int(SR * 0.22)), 700, hi) * decay(int(SR * 0.22), 0.012) * 0.7
        place(buf, c, at, 0.5)
        place(buf, np.sin(2 * math.pi * r.uniform(120, 190) * t(0.08)) * decay(int(SR * 0.08), 0.02), at, 0.35)
        at += r.uniform(0.6, 1.4) / rate
    return buf


def swell(notes, dur, attack=0.5, bright=0.5):
    """Glass that is rubbed and not struck."""
    x = t(dur)
    out = np.zeros_like(x)
    for i, n in enumerate(notes):
        f = hz(n) if isinstance(n, str) else n
        for d in (-0.0025, 0.0, 0.003):
            out += np.sin(2 * math.pi * f * (1 + d) * x + i) + bright * 0.4 * np.sin(4 * math.pi * f * (1 + d) * x + i * 2)
    return out / (3 * len(notes)) * env(len(x), attack, dur - attack - 0.05, 1.6)


def whale(path, dur, seed=0, harm=(1.0, 0.45, 0.28, 0.12, 0.07)):
    """One line of a whale's song: a tone led from height to height, [(time 0..1, hertz, loudness)]."""
    x = t(dur) / dur
    f = np.exp(np.interp(x, [p[0] for p in path], [math.log(p[1]) for p in path]))
    k = int(SR * 0.09) | 1
    f = np.convolve(np.pad(f, k // 2, mode='edge'), np.hanning(k) / np.hanning(k).sum(), mode='valid')
    a = np.interp(x, [p[0] for p in path], [p[2] for p in path])
    r = np.random.default_rng(300 + seed)
    f = f * (1 + 0.007 * np.sin(2 * math.pi * 4.6 * x * dur + seed) * np.clip(x * 3, 0, 1))
    ph = 2 * math.pi * np.cumsum(f) / SR
    y = sum(g * np.sin(ph * (n + 1) + n * 0.7) for n, g in enumerate(harm))
    breath = band(r.standard_normal(len(x)), 300, 1500) * 0.06
    e = np.minimum(1, np.minimum(x * dur / 0.25, (1 - x) * dur / 0.5))
    return (y * (0.88 + 0.12 * np.sin(2 * math.pi * 7.3 * x * dur)) + breath) * a * np.clip(e, 0, 1)


def mumble(f0, dur, seed):
    """An old woman telling something: one hears how it goes and not what it is."""
    r = np.random.default_rng(500 + seed)
    buf = zeros(dur + 0.3)
    at = 0.0
    k = 0
    while at < dur - 0.15:
        d = r.uniform(0.11, 0.24)
        f = f0 * 2 ** ((math.sin(k * 0.9 + seed) * 2.2 - at / dur * 2.5 + r.uniform(-0.8, 0.8)) / 12)
        fo = [((620, 90, 1.0), (1150, 120, 0.6), (2500, 200, 0.16)), ((420, 80, 1.0), (1950, 160, 0.42), (2700, 200, 0.16)), ((480, 80, 1.0), (880, 110, 0.7), (2400, 200, 0.12)), ((330, 70, 1.0), (2150, 170, 0.32), (2900, 200, 0.12))][int(r.integers(4))]
        s = voice(f, d, fo, 0.02)
        place(buf, s * env(len(s), 0.025, d * 0.55, 1.2), at, r.uniform(0.7, 1.0))
        if r.random() < 0.5:
            place(buf, band(r.standard_normal(int(SR * 0.05)), 2500, 6500) * env(int(SR * 0.05), 0.012, 0.035), at + d * 0.8, 0.05)
        at += d * r.uniform(0.85, 1.05) + (0.14 if r.random() < 0.14 else 0.0)
        k += 1
    return buf


# ------------------------------------------------------------------ what one does
@sound
def rise():
    buf = zeros(3.0)
    place(buf, links(1.6, 22, seed=3), 0.0, 0.5)
    place(buf, glide(90, 340, 2.2, 1.5) * env(int(SR * 2.2), 0.6, 1.0), 0.1, 0.35)
    for i, n in enumerate(('D4', 'A4', 'D5', 'F#5')):
        place(buf, bell(hz(n), 1.8, 0.6, 0.6), 0.5 + i * 0.22, 0.35)
    bubbles(buf, 26, 0.1, 2.2)
    put('rise', hall(buf, 1.8, 0.3), 0.6)


@sound
def gift():
    buf = zeros(4.2)
    place(buf, swell(('D4', 'A4', 'E5', 'F#5'), 3.6, 1.2), 0.0, 0.9)
    for i, n in enumerate(('A4', 'D5', 'E5', 'A5', 'F#5', 'D6')):
        place(buf, bell(hz(n), 2.0, 0.7, 0.6), 0.55 + i * 0.27, 0.26)
    place(buf, whale([(0, 98, 0), (0.4, 147, 0.8), (1, 110, 0)], 3.4, 5), 0.4, 0.18)
    put('gift', hall(buf, 2.4, 0.42, 2600), 0.62)


@sound
def pick():
    for k in range(3):
        buf = zeros(0.5)
        place(buf, bubble(420 + k * 90, 0.08), 0.0, 0.7)
        place(buf, band(noise(0.12), 500, 2600) * env(int(SR * 0.12), 0.02, 0.09), 0.0, 0.35)
        place(buf, bell(hz(('E5', 'F#5', 'A5')[k]), 0.4, 0.4, 0.10), 0.03, 0.22)
        put('pick_%d' % k, hall(buf, 0.7, 0.25), 0.42)


@sound
def grass():
    for k in range(3):
        buf = zeros(0.6)
        for i in range(5):
            place(buf, band(noise(0.09), 900, 4200) * env(int(SR * 0.09), 0.02, 0.06), i * 0.055 + RNG.uniform(0, 0.02), 0.4)
        place(buf, bell(hz(('B5', 'D6', 'F#6')[k]), 0.4, 0.3, 0.09), 0.08, 0.14)
        put('grass_%d' % k, hall(low(buf, 3600), 0.8, 0.22), 0.36)


@sound
def clam_open():
    buf = zeros(1.1)
    place(buf, creak(120, 0.6, 26, 4) * env(int(SR * 0.6), 0.1, 0.3), 0.0, 0.35)
    bubbles(buf, 9, 0.2, 0.8, 380, 1200, 0.3)
    place(buf, swell(('D6', 'A6'), 0.8, 0.2), 0.25, 0.14)
    put('clam_open', hall(buf, 0.9, 0.25), 0.42)


@sound
def clam_shut():
    buf = zeros(0.7)
    place(buf, band(noise(0.05), 200, 2600) * decay(int(SR * 0.05), 0.010), 0.0, 1.0)
    place(buf, np.sin(2 * math.pi * 130 * t(0.2)) * decay(int(SR * 0.2), 0.035), 0.0, 0.9)
    place(buf, band(noise(0.04), 400, 3000) * decay(int(SR * 0.04), 0.008), 0.06, 0.5)
    bubbles(buf, 7, 0.05, 0.4, 500, 1300, 0.25)
    put('clam_shut', hall(buf, 0.8, 0.25), 0.55)


@sound
def pearl():
    buf = zeros(1.8)
    for i in range(7):
        place(buf, bell(RNG.uniform(2400, 5200), 0.3, 0.6, 0.03), i * 0.018, 0.4)
    for i, n in enumerate(('E5', 'G5', 'E5', 'D5')):                          # the tune begins to come back
        place(buf, bell(hz(n) * 2, 1.0, 0.5, 0.22), 0.16 + i * 0.16, 0.28)
    place(buf, swell(('A4', 'E5'), 1.5, 0.5), 0.1, 0.5)
    put('pearl', hall(buf, 1.6, 0.35, 3200), 0.5)


@sound
def film():
    for k in range(2):
        buf = zeros(0.7)
        place(buf, glide(150 + k * 30, 420 + k * 40, 0.22, 0.6) * env(int(SR * 0.22), 0.02, 0.18), 0.0, 0.8)
        place(buf, low(noise(0.4), 900) * env(int(SR * 0.4), 0.04, 0.34), 0.0, 0.7)
        bubbles(buf, 8, 0.05, 0.4, 300, 900, 0.3)
        put('film_%d' % k, hall(buf, 0.8, 0.2), 0.42)


@sound
def buoy():
    buf = zeros(2.8)
    for at, g in ((0.0, 0.9), (0.42, 0.55), (1.25, 0.3)):
        place(buf, brass(392, 1.5, 0.42, 0.7), at, g)
        place(buf, bell(784, 1.4, 0.5, 0.35), at, g * 0.4)
    place(buf, links(0.5, 16, seed=8), 0.02, 0.18)
    put('buoy', hall(buf, 1.8, 0.35), 0.5)


@sound
def tray():
    buf = zeros(0.55)
    place(buf, band(noise(0.26), 700, 4200) * env(int(SR * 0.26), 0.05, 0.18), 0.0, 0.5)
    place(buf, band(noise(0.03), 900, 5000) * decay(int(SR * 0.03), 0.006), 0.21, 0.7)
    place(buf, bubble(520, 0.07), 0.24, 0.25)
    put('tray', buf, 0.36)


@sound
def develop():
    buf = zeros(2.2)
    for i in range(3):
        d = 0.5
        place(buf, low(noise(d), 1100) * env(int(SR * d), 0.2, 0.28), i * 0.42, 0.55)
        place(buf, bubble(260 + 60 * i, 0.12), i * 0.42 + 0.2, 0.35)
    for i, n in enumerate(('A5', 'C#6', 'E6')):
        place(buf, bell(hz(n), 1.0, 0.5, 0.25), 0.95 + i * 0.13, 0.2)
    put('develop', hall(buf, 1.0, 0.22, 3000), 0.45)


@sound
def shutter():
    buf = zeros(0.9)
    for at, f, g in ((0.0, 1500, 0.9), (0.055, 1050, 1.0), (0.10, 2100, 0.4)):
        place(buf, band(noise(0.03), f * 0.7, f * 3.2) * decay(int(SR * 0.03), 0.005), at, g)
        place(buf, brass(f, 0.08, 0.010, 0.8), at, g * 0.35)
    place(buf, np.sin(2 * math.pi * 210 * t(0.05)) * decay(int(SR * 0.05), 0.012), 0.055, 0.6)
    x = t(0.6)
    place(buf, np.sin(2 * math.pi * (2300 + 900 * x) * x) * env(len(x), 0.15, 0.4) * 0.05, 0.16, 1.0)
    for i in range(5):
        place(buf, band(noise(0.012), 1800, 6000) * decay(int(SR * 0.012), 0.003), 0.34 + i * 0.045, 0.25)
    put('shutter', buf, 0.7)


@sound
def shell():
    buf = zeros(3.6)
    place(buf, whale([(0, 110, 0), (0.12, 147, 0.7), (0.45, 220, 1.0), (0.7, 196, 0.8), (1, 147, 0)], 2.9, 11, (1.0, 0.6, 0.42, 0.2, 0.12, 0.06)), 0.0, 0.8)
    place(buf, band(noise(2.6), 250, 1400) * env(int(SR * 2.6), 0.3, 1.2), 0.0, 0.16)
    place(buf, whale([(0, 294, 0), (0.5, 330, 0.6), (1, 294, 0)], 2.0, 12), 1.0, 0.25)
    put('shell', hall(buf, 2.6, 0.45, 2400), 0.62)


@sound
def umbrella():
    buf = zeros(0.7)
    place(buf, low(noise(0.09), 1400) * decay(int(SR * 0.09), 0.02), 0.0, 1.0)
    for i in range(3):
        place(buf, band(noise(0.12), 200, 2400) * env(int(SR * 0.12), 0.03, 0.08), 0.08 + i * 0.12, 0.4 - i * 0.1)
    put('umbrella', buf, 0.42)


@sound
def toy():
    buf = zeros(2.2)
    for i in range(9):
        place(buf, band(noise(0.012), 1500, 5000) * decay(int(SR * 0.012), 0.003), i * 0.032, 0.5)
    for i, (n, at) in enumerate((('E5', 0), ('G5', 1), ('E5', 2), ('D5', 3), ('C5', 5), ('A4', 6))):
        place(buf, bell(hz(n) * 2, 0.7, 1.3, 0.09), 0.36 + at * 0.19 + i * i * 0.004, 0.55)
        place(buf, band(noise(0.01), 1200, 4000) * decay(int(SR * 0.01), 0.003), 0.36 + at * 0.19, 0.2)
    put('toy', buf, 0.42)


@sound
def domes():
    buf = zeros(2.6)
    place(buf, low(noise(1.7), 900) * env(int(SR * 1.7), 0.5, 1.0), 0.0, 0.7)
    place(buf, glide(70, 210, 1.5, 0.8) * env(int(SR * 1.5), 0.2, 0.9), 0.0, 0.5)
    bubbles(buf, 30, 0.1, 1.6, 200, 900, 0.22)
    place(buf, swell(('D5', 'A5', 'D6'), 1.7, 0.5), 0.8, 0.45)
    place(buf, brass(520, 1.0, 0.16, 0.7), 1.18, 0.22)
    y = hall(buf, 1.4, 0.3)
    put('dome_up', y, 0.6)
    buf = zeros(1.8)
    place(buf, glide(230, 60, 1.2, 0.7) * env(int(SR * 1.2), 0.05, 1.0), 0.0, 0.6)
    place(buf, low(noise(1.1), 1100) * env(int(SR * 1.1), 0.05, 1.0), 0.0, 0.7)
    bubbles(buf, 24, 0.0, 1.0, 250, 1000, 0.25)
    place(buf, brass(330, 0.6, 0.08, 0.8), 1.0, 0.35)
    put('dome_down', hall(buf, 1.2, 0.28), 0.55)
    buf = zeros(1.7)
    for i in range(5):
        place(buf, brass(300 + i * 42, 0.5, 0.07, 0.75), 0.1 + i * 0.17, 0.35)
        place(buf, low(noise(0.2), 1200) * env(int(SR * 0.2), 0.04, 0.14), 0.08 + i * 0.17, 0.4)
    put('passage', hall(buf, 1.2, 0.3), 0.52)


# ------------------------------------------------------------------ the bell
@sound
def bell_():
    for k, f in enumerate((174, 196)):
        buf = zeros(2.6)
        place(buf, brass(f, 2.4, 0.62, 0.82), 0.0, 1.0)
        place(buf, low(noise(0.05), 1600) * decay(int(SR * 0.05), 0.010), 0.0, 0.8)
        put('bell_clang_%d' % k, hall(buf, 2.0, 0.32, 1500), 0.6)
    for k in range(3):
        d = (1.1, 1.5, 0.9)[k]
        put('bell_creak_%d' % k, hall(creak((92, 74, 118)[k], d, (15, 11, 21)[k], k) * env(int(SR * d), 0.18, 0.5), 1.2, 0.3, 1500), 0.42)
    x = zeros(8.0)
    x += low(RNG.standard_normal(len(x)), 180) * 1.6 + band(RNG.standard_normal(len(x)), 200, 700) * 0.24
    x += 0.10 * np.sin(2 * math.pi * 55 * t(8.0)) * (1 + 0.3 * np.sin(2 * math.pi * 0.5 * t(8.0)))
    c = low(links(7.4, 5.0, seed=21), 1300)
    x[:len(c)] += c[:len(x)] * 0.34
    put('bell_move', loop(x, 6.0, 1.2), 0.42, True)
    buf = zeros(0.8)
    for i, g in enumerate((0.5, 0.7, 1.0)):
        place(buf, brass(640 - i * 90, 0.2, 0.02, 0.8), i * 0.07, g * 0.6)
        place(buf, low(noise(0.03), 2400) * decay(int(SR * 0.03), 0.006), i * 0.07, g)
    put('bell_lever', hall(buf, 0.7, 0.2), 0.5)
    buf = zeros(1.2)
    place(buf, band(noise(0.02), 800, 5000) * decay(int(SR * 0.02), 0.004), 0.0, 1.0)
    place(buf, np.sin(2 * math.pi * 100 * t(1.0)) * env(int(SR * 1.0), 0.05, 0.8) + 0.4 * np.sin(2 * math.pi * 300 * t(1.0)) * env(int(SR * 1.0), 0.05, 0.6), 0.03, 0.25)
    put('bell_lamp', buf, 0.42)
    buf = zeros(1.9)
    for i in range(12):
        place(buf, brass(900 + 40 * (i % 3), 0.1, 0.012, 0.8), i * 0.055, 0.28)
    place(buf, creak(210, 0.7, 30, 7) * env(int(SR * 0.7), 0.08, 0.25), 0.0, 0.35)
    place(buf, low(noise(0.6), 800) * env(int(SR * 0.6), 0.2, 0.3), 0.0, 0.4)
    place(buf, brass(420, 0.3, 0.04, 0.8), 0.72, 0.6)
    for i in range(10):
        place(buf, brass(860 - 30 * (i % 3), 0.1, 0.012, 0.8), 0.95 + i * 0.06, 0.2)
    put('bell_arm', hall(buf, 0.8, 0.22), 0.5)


@sound
def chain():
    for k in range(2):
        put('chain_run_%d' % k, hall(links(1.2, 24, seed=30 + k), 0.9, 0.2, 3000), 0.5)
        put('chain_far_%d' % k, hall(low(links(1.9, 6.5, seed=40 + k), 900), 3.0, 0.75, 800), 0.4)


@sound
def groan():
    for k in range(3):
        d = (2.6, 3.2, 2.1)[k]
        y = creak((44, 38, 52)[k], d, (6, 4.5, 8)[k], 20 + k) + whale([(0, 70, 0), (0.3, 62 - 4 * k, 0.8), (0.7, 48, 0.9), (1, 44, 0)], d, 30 + k, (1.0, 0.7, 0.5, 0.35, 0.2)) * 0.5
        put('hull_groan_%d' % k, hall(low(y, 1300) * env(int(SR * d), 0.5, 1.0), 2.2, 0.45, 900), 0.6)


# ------------------------------------------------------------------ the ferrywoman
@sound
def ferry():
    x = zeros(4.6)
    at = 0.0
    for n, b in (('E4', 1), ('G4', 1), ('E4', 1), ('D4', 2), ('C4', 1), ('A3', 2)):
        d = b * 0.46
        s = voice(hz(n) * 0.98, d + 0.12, ((300, 60, 1.0), (620, 90, 0.22), (2300, 200, 0.03)), 0.012)
        place(x, s * env(len(s), 0.07, 0.16), at, 0.8)
        at += d
    put('ferry_hum', x, 0.3)
    for k in range(4):
        put('ferry_talk_%d' % k, mumble((178, 186, 170, 181)[k], (1.5, 1.8, 1.3, 2.0)[k], k), 0.42)
    x = zeros(1.6)
    for i in range(3):
        place(x, band(noise(0.018), 1300, 4200) * decay(int(SR * 0.018), 0.004), i * 0.17, 0.8)
        place(x, bubble(1700, 0.02), i * 0.17, 0.4)
    place(x, mumble(165, 0.8, 9), 0.62, 0.8)
    put('ferry_cross', x, 0.42)
    x = zeros(2.3)
    for i, at in enumerate((0.0, 0.42, 0.80, 1.35)):
        place(x, brass(510 + 14 * (i % 2), 0.9, 0.12, 0.85), at, 0.8)
        place(x, band(noise(0.02), 1500, 7000) * decay(int(SR * 0.02), 0.004), at, 0.8)
    put('ferry_work', hall(x, 1.0, 0.18, 3500), 0.52)
    for k in range(3):
        x = zeros(0.8)
        at = 0.0
        for i in range(4 + k):
            place(x, brass(RNG.uniform(2100, 2700), 0.06, 0.008, 0.7), at, RNG.uniform(0.4, 0.8))
            at += RNG.uniform(0.07, 0.16)
        put('needles_%d' % k, x, 0.36)


# ------------------------------------------------------------------ those who live there
@sound
def jelly():
    for k, ns in enumerate((('D5', 'A5'), ('E5', 'B5'), ('F#5', 'C#6'))):
        y = swell(ns, 2.0, 0.7) * (1 + 0.35 * np.sin(2 * math.pi * 3.1 * t(2.0)))
        put('jelly_ambient_%d' % k, hall(y, 1.6, 0.4), 0.3)
    buf = zeros(0.6)
    x = t(0.25)
    place(buf, band(np.sign(np.sin(2 * math.pi * 118 * x)) * RNG.standard_normal(len(x)), 900, 5200) * decay(len(x), 0.05), 0.0, 0.6)
    place(buf, bell(hz('A6'), 0.5, 1.2, 0.07), 0.0, 0.4)
    put('jelly_sting', hall(buf, 0.6, 0.2), 0.45)


@sound
def letters():
    for k in range(3):
        buf = zeros(1.0)
        for i in range(11):
            place(buf, band(noise(0.05), 1100, 4600) * env(int(SR * 0.05), 0.012, 0.032), RNG.uniform(0, 0.75), RNG.uniform(0.2, 0.6))
        put('letters_rustle_%d' % k, hall(buf, 0.7, 0.25, 3000), 0.3)
    buf = zeros(0.7)
    place(buf, band(noise(0.03), 700, 5200) * decay(int(SR * 0.03), 0.006), 0.0, 1.0)
    place(buf, band(noise(0.22), 1400, 6000) * env(int(SR * 0.22), 0.01, 0.2) * (np.sin(2 * math.pi * 46 * t(0.22)) > 0), 0.05, 0.6)
    place(buf, glide(620, 300, 0.2) * env(int(SR * 0.2), 0.01, 0.17), 0.06, 0.25)
    put('letters_bite', hall(buf, 0.6, 0.2), 0.5)
    buf = zeros(1.6)
    for i in range(7):
        place(buf, band(noise(0.015), 1000, 5200) * decay(int(SR * 0.015), 0.004), 0.05 + i * 0.075 + RNG.uniform(0, 0.012), 0.6)
        place(buf, bell(hz('A4') * 2 ** (i / 12), 0.5, 0.4, 0.09), 0.05 + i * 0.075, 0.16)
    place(buf, band(noise(0.9), 1800, 5200) * env(int(SR * 0.9), 0.35, 0.5) * (0.6 + 0.4 * np.sin(2 * math.pi * 6 * t(0.9))), 0.45, 0.12)
    put('letters_word', hall(buf, 1.0, 0.28), 0.42)
    buf = zeros(0.6)
    place(buf, band(noise(0.16), 500, 3200) * env(int(SR * 0.16), 0.05, 0.1), 0.0, 0.6)
    place(buf, glide(900, 1700, 0.12, 0.7) * env(int(SR * 0.12), 0.01, 0.1), 0.12, 0.35)
    place(buf, glide(1100, 1900, 0.10, 0.7) * env(int(SR * 0.10), 0.01, 0.08), 0.25, 0.25)
    put('letters_caught', buf, 0.42)


@sound
def diver():
    for k in range(2):
        buf = zeros(3.0)
        i_, o_ = 0.9 + 0.1 * k, 1.3
        place(buf, band(noise(i_), 500, 2600) * env(int(SR * i_), 0.35, 0.2) * (1 + 0.3 * np.sin(2 * math.pi * 31 * t(i_))), 0.0, 0.5)
        place(buf, band(noise(o_), 180, 1100) * env(int(SR * o_), 0.12, 0.9), 1.15, 0.6)
        bubbles(buf, 22, 1.2, 2.5, 180, 620, 0.4)
        put('diver_breath_%d' % k, low(buf, 2400), 0.42)
    for k in range(3):
        buf = zeros(0.8)
        place(buf, np.sin(2 * math.pi * (66 + 6 * k) * t(0.25)) * decay(int(SR * 0.25), 0.05), 0.0, 1.0)
        place(buf, low(noise(0.12), 700) * decay(int(SR * 0.12), 0.03), 0.0, 0.7)
        place(buf, brass(700 + 60 * k, 0.2, 0.03, 0.7), 0.04, 0.34)
        place(buf, band(noise(0.10), 300, 1500) * decay(int(SR * 0.10), 0.022), 0.0, 0.5)
        put('diver_step_%d' % k, hall(buf, 0.9, 0.3, 1300), 0.5)
    buf = zeros(3.4)
    place(buf, brass(220, 2.6, 0.7, 0.55), 0.0, 0.5)
    place(buf, swell(('D4', 'A4', 'F#5'), 2.8, 0.9), 0.2, 0.7)
    place(buf, band(noise(1.4), 200, 1200) * env(int(SR * 1.4), 0.1, 1.1), 0.9, 0.25)
    bubbles(buf, 26, 0.9, 2.4, 200, 700, 0.2)
    put('diver_named', hall(buf, 2.0, 0.4), 0.55)
    buf = zeros(1.0)
    place(buf, brass(260, 0.8, 0.11, 0.8), 0.0, 1.0)
    bubbles(buf, 14, 0.03, 0.6, 220, 760, 0.35)
    put('diver_hurt', hall(buf, 0.8, 0.25, 1400), 0.5)


@sound
def tailor():
    for k in range(3):
        buf = zeros(0.45)
        s = band(noise(0.10), 2600, 9500) * np.linspace(0.2, 1.0, int(SR * 0.10))
        place(buf, s, 0.0, 0.5)
        place(buf, brass(2350 + 130 * k, 0.3, 0.035, 0.8), 0.095, 0.6)
        place(buf, band(noise(0.012), 2000, 9000) * decay(int(SR * 0.012), 0.003), 0.095, 1.0)
        put('tailor_snip_%d' % k, buf, 0.62)
    for k in range(2):
        put('tailor_swim_%d' % k, low(noise(0.35), 1100) * env(int(SR * 0.35), 0.12, 0.2), 0.26)
    buf = zeros(0.5)
    place(buf, glide(2300, 1500, 0.22, 0.6) * env(int(SR * 0.22), 0.008, 0.2) + 0.5 * glide(3500, 2300, 0.22, 0.6) * env(int(SR * 0.22), 0.008, 0.2), 0.0, 0.5)
    place(buf, brass(1500, 0.3, 0.03, 0.8), 0.0, 0.5)
    put('tailor_hurt', buf, 0.42)


@sound
def whales():
    for k in range(2):
        buf = zeros(5.4)
        place(buf, whale([(0, 92, 0), (0.15, 104 - 6 * k, 0.7), (0.5, 78, 1.0), (1, 41, 0)], 4.8, 50 + k, (1.0, 0.6, 0.34, 0.2, 0.1)), 0.0, 0.9)
        place(buf, band(noise(4.2), 90, 520) * env(int(SR * 4.2), 0.9, 2.6), 0.2, 0.28)
        put('whale_sigh_%d' % k, hall(buf, 3.4, 0.5, 900), 0.62)
    # the song: it is the mod's own lullaby, as something very large remembers it
    buf = zeros(17.0)
    line = [(('E3', 'G3', 'E3', 'D3'), 0.0, 5.2), (('C3', 'A2', 'C3', 'D3', 'E3'), 4.6, 6.2), (('G3', 'A3', 'G3', 'E3', 'D3', 'C3'), 10.0, 6.4)]
    for i, (ns, at, d) in enumerate(line):
        p = [(0.0, hz(ns[0]) * 0.94, 0.0)]
        for j, n in enumerate(ns):
            a, b = (j + 0.10) / len(ns), (j + 0.72) / len(ns)
            p += [(a, hz(n), 0.95), (b, hz(n) * 0.995, 0.85)]
        p.append((1.0, hz(ns[-1]) * 0.82, 0.0))
        place(buf, whale(p, d, 60 + i, (1.0, 0.5, 0.34, 0.16, 0.10, 0.05)), at, 0.75)
        q = [(x, f * (1.5 if i != 1 else 2.0), g * 0.7) for x, f, g in p]
        place(buf, whale(q, d, 70 + i, (1.0, 0.25, 0.08)), at + 0.35, 0.22)
    for at, f in ((2.4, 1900), (7.7, 1500), (13.2, 2100)):                    # clicks run through it like a hand along a fence
        for i in range(12):
            place(buf, low(noise(0.012), 3200) * decay(int(SR * 0.012), 0.003), at + i * (0.055 - i * 0.0018), 0.10)
    put('whale_song', hall(buf, 4.2, 0.55, 1900), 0.72)
    buf = zeros(1.6)
    place(buf, np.sin(2 * math.pi * 74 * t(0.4)) * decay(int(SR * 0.4), 0.09), 0.0, 0.7)
    place(buf, low(noise(0.25), 900) * decay(int(SR * 0.25), 0.05), 0.0, 0.5)
    for i, n in enumerate(('D5', 'F#5', 'A5', 'D6')):
        place(buf, bell(hz(n), 0.9, 0.4, 0.2), 0.12 + i * 0.09, 0.2)
    put('whale_plant', hall(buf, 1.5, 0.35), 0.5)


# ------------------------------------------------------------------ memory
@sound
def memory():
    buf = zeros(2.6)
    for i, n in enumerate(('E5', 'G5', 'E5', 'D5')):
        f = hz(n) * 2 ** (-0.14 * i * i / 12)
        place(buf, bell(f, 1.6, 0.5, 0.40), 0.03 + i * 0.27, 0.55 * 0.72 ** i)
    place(buf, low(noise(2.2), 700) * env(int(SR * 2.2), 0.9, 1.2), 0.0, 0.35)
    put('memory_fade', hall(low(buf, 2200), 1.9, 0.45, 1500), 0.46)
    buf = zeros(2.0)
    for i, n in enumerate(('D5', 'E5', 'G5', 'E5')):
        place(buf, bell(hz(n), 1.4, 0.7, 0.4), 0.02 + i * 0.13, 0.3 + 0.12 * i)
    place(buf, swell(('C5', 'G5'), 1.6, 0.5), 0.1, 0.4)
    put('memory_back', hall(buf, 1.6, 0.36, 3000), 0.46)
    buf = zeros(4.2)
    y = np.zeros(int(SR * 2.6))
    for i, n in enumerate(('E5', 'G5', 'A5', 'G5', 'E5', 'D5', 'C5')):
        place(y, bell(hz(n), 1.6, 0.8, 0.5), i * 0.2, 0.5)
    place(buf, y[::-1] * np.linspace(0.1, 1.0, len(y)), 0.0, 0.8)
    place(buf, glide(420, 34, 2.8, 0.7) * env(int(SR * 2.8), 0.5, 1.4), 0.5, 0.7)
    place(buf, low(noise(3.2), 900) * env(int(SR * 3.2), 1.8, 1.2), 0.0, 0.7)
    put('memory_gone', hall(buf, 2.8, 0.45, 1300), 0.66)


@sound
def ways():
    x = zeros(4.8)
    n = RNG.standard_normal(len(x))
    x += band(n, 300, 2400) * 0.5 + low(RNG.standard_normal(len(x)), 300) * 0.7
    for i in range(34):
        place(x, bell(hz(('A5', 'C#6', 'E6', 'A6', 'B5')[int(RNG.integers(5))]), 0.7, 0.4, 0.12), RNG.uniform(0, 4.0), 0.10)
    put('stream_fall', x * env(len(x), 0.8, 1.6), 0.5)
    buf = zeros(3.0)
    for i, n in enumerate(('A4', 'E5', 'A5', 'C#6', 'E6', 'A6')):
        place(buf, bell(hz(n), 1.4, 0.5, 0.34), i * 0.24, 0.5 * 0.82 ** i)
    put('way', hall(buf, 2.4, 0.5, 3200), 0.5)


@sound
def nets():
    put('net_swing', band(noise(0.32), 300, 2600) * env(int(SR * 0.32), 0.13, 0.16), 0.36)
    buf = zeros(0.6)
    place(buf, band(noise(0.22), 300, 2600) * env(int(SR * 0.22), 0.1, 0.1), 0.0, 0.7)
    for i in range(4):
        place(buf, band(noise(0.03), 900, 4200) * decay(int(SR * 0.03), 0.007), 0.16 + i * 0.045, 0.5)
    bubbles(buf, 6, 0.15, 0.4, 400, 1100, 0.3)
    put('net_catch', buf, 0.42)


@sound
def finds():
    buf = zeros(3.4)
    for at in (0.0, 0.26):
        for r, a, h in ((1.0, 1.0, 0.9), (2.0, 0.55, 0.6), (2.41, 0.5, 0.45), (3.01, 0.3, 0.3), (4.5, 0.2, 0.16), (5.9, 0.12, 0.09)):
            place(buf, np.sin(2 * math.pi * 587 * r * t(2.8)) * decay(int(SR * 2.8), h), at, a * 0.4)
    put('ship_bell', hall(buf, 1.6, 0.22, 4200), 0.5)
    buf = zeros(4.6)
    for i, n in enumerate(('E4', 'C4', 'D4', 'G3')):
        for r, a, h in ((1.0, 1.0, 0.8), (2.0, 0.4, 0.5), (2.76, 0.35, 0.35), (5.4, 0.12, 0.12)):
            place(buf, np.sin(2 * math.pi * hz(n) * r * t(2.2)) * decay(int(SR * 2.2), h), 0.25 + i * 0.62, a * 0.4)
    for i in range(2):
        place(buf, band(noise(0.02), 700, 3200) * decay(int(SR * 0.02), 0.005), i * 0.1, 0.4)
    put('tall_clock', hall(buf, 1.4, 0.24, 3000), 0.55)


def string(f, dur, hard=1.0, seed=0):
    """A string struck by felt, and its two neighbours of the same note that have not been tuned for years."""
    x = t(dur)
    r = np.random.default_rng(300 + seed)
    out = np.zeros_like(x)
    for cents, g in ((-5.0, 0.8), (0.0, 1.0), (4.0, 0.7)):
        for k in range(1, 9):
            fk = f * 2 ** (cents / 1200.0) * k * math.sqrt(1 + 0.0006 * k * k)
            if fk > SR * 0.42:
                break
            out += g * hard ** (k - 1) * (1.0, 0.62, 0.40, 0.24, 0.17, 0.10, 0.07, 0.04)[k - 1] * np.sin(2 * math.pi * fk * x + r.uniform(0, 6.28)) * (0.75 * decay(len(x), dur * 0.16 / (1 + 0.5 * k)) + 0.25 * decay(len(x), dur * 0.42 / (1 + 0.3 * k)))
    m = int(SR * 0.004)
    out[:m] *= np.linspace(0, 1, m)
    place(out, low(r.standard_normal(int(SR * 0.05)), 700) * decay(int(SR * 0.05), 0.010), 0.0, 0.35)          # the hammer, and the key coming down on its bed
    return out


@sound
def piano():
    buf = zeros(3.4)
    place(buf, string(hz('D4'), 3.2, 0.92, 1), 0.0, 0.5)
    put('piano_note', hall(buf, 1.8, 0.26, 2600), 0.46)
    buf = zeros(4.0)
    for i, n in enumerate(('C3', 'E3', 'G3', 'A3', 'C4', 'D4', 'E4', 'G4', 'A4', 'C5')):
        place(buf, string(hz(n), 2.8, 0.55, 10 + i), 0.055 * i + 0.004 * (i % 3), 0.16 + 0.012 * i)
    put('piano_strings', hall(buf, 2.2, 0.34, 2200), 0.34)


# ------------------------------------------------------------------ what one hears all the time
def _sea(sec, hi, slow):
    x = t(sec)
    n = low(RNG.standard_normal(len(x)), hi)
    return n * (0.6 + 0.4 * np.sin(2 * math.pi * slow * x + 1.0)) / np.std(n)


def _stir(sec, lo, hi, much, slow):
    """Water that moves past one's ear, now nearer and now farther."""
    x = t(sec)
    n = band(RNG.standard_normal(len(x)), lo, hi)
    return much * n / np.std(n) * (0.45 + 0.55 * np.sin(2 * math.pi * slow * x + 2.0) ** 2)


@sound
def ambient_pier():
    sec, c = 20.0, 2.0
    x = t(sec + c)
    y = 0.30 * _sea(sec + c, 500, 0.15) + 0.10 * band(RNG.standard_normal(len(x)), 600, 2200) * (0.5 + 0.5 * np.sin(2 * math.pi * 0.10 * x)) ** 2 / 0.35
    y += 0.05 * np.sin(2 * math.pi * 110 * x) + 0.04 * np.sin(2 * math.pi * 165 * x + 1)
    for _ in range(90):                                                       # the streams burn: small dry sparks, far up
        place(y, band(noise(0.02), 1400, 6000) * decay(int(SR * 0.02), 0.004), RNG.uniform(0, sec + c - 0.1), RNG.uniform(0.02, 0.09))
    for at in (3.0, 9.5, 15.0):                                               # and water under the boards
        for i in range(3):
            place(y, bubble(RNG.uniform(180, 330), 0.12), at + i * RNG.uniform(0.1, 0.3), 0.22)
    put('ambient_pier', loop(y, sec, c), 0.42, True)


@sound
def ambient_twilight():
    sec, c = 24.0, 2.5
    x = t(sec + c)
    y = 0.34 * _sea(sec + c, 240, 0.08) + _stir(sec + c, 260, 900, 0.10, 0.07)
    for f, a, s in ((73.4, 0.22, 0.05), (110.0, 0.16, 0.07), (146.8, 0.10, 0.04), (220.0, 0.05, 0.09), (329.6, 0.025, 0.06)):
        y += a * np.sin(2 * math.pi * f * x + a * 30) * (0.6 + 0.4 * np.sin(2 * math.pi * s * x + f))
    for _ in range(26):
        at = RNG.uniform(0, sec)
        for i in range(int(RNG.integers(2, 6))):
            place(y, bubble(RNG.uniform(260, 700), 0.09), at + i * 0.08, 0.05)
    for at, n in ((4.0, 'A5'), (10.5, 'E5'), (17.0, 'D5'), (21.0, 'F#5')):
        place(y, hall(bell(hz(n), 2.0, 0.3, 0.6), 2.4, 0.7, 1500), at, 0.07)
    put('ambient_twilight', loop(y, sec, c), 0.46, True)


@sound
def ambient_street():
    sec, c = 26.0, 2.5
    x = t(sec + c)
    y = 0.40 * _sea(sec + c, 170, 0.06) + _stir(sec + c, 220, 700, 0.09, 0.05)
    for f, a, s in ((55.0, 0.24, 0.05), (82.4, 0.15, 0.08), (130.8, 0.07, 0.05)):
        y += a * np.sin(2 * math.pi * f * x + a * 40) * (0.6 + 0.4 * np.sin(2 * math.pi * s * x + f))
    # behind one of the windows a music box has gone on playing, and nobody has come to stop it
    m = zeros(13.0)
    at = 0.0
    for i, (n, b) in enumerate((('E5', 1), ('G5', 1), ('E5', 1), ('D5', 2), ('C5', 1), ('A4', 1), ('C5', 1), ('D5', 1), ('E5', 3))):
        place(m, bell(hz(n) * 2 ** (-0.25 / 12), 1.6, 0.6, 0.34), at, 0.5)
        at += b * 0.78
    place(y, hall(low(m, 1900), 2.6, 0.62, 1300), 5.0, 0.21)
    for at, k in ((1.5, 60), (20.0, 61)):
        place(y, hall(low(creak(66, 1.6, 7, k), 700) * env(int(SR * 1.6), 0.4, 0.7), 2.4, 0.7, 600), at, 0.10)
    place(y, hall(low(brass(196, 1.6, 0.4, 0.6), 700), 2.6, 0.7, 500), 23.0, 0.08)
    put('ambient_street', loop(y, sec, c), 0.46, True)


@sound
def ambient_whales():
    sec, c = 30.0, 3.0
    x = t(sec + c)
    y = 0.5 * _sea(sec + c, 110, 0.05) + _stir(sec + c, 160, 480, 0.10, 0.04)
    for f, a, s in ((36.7, 0.34, 0.04), (55.0, 0.18, 0.06), (73.4, 0.08, 0.05)):
        y += a * np.sin(2 * math.pi * f * x + a * 40) * (0.6 + 0.4 * np.sin(2 * math.pi * s * x + f))
    for i, (at, p) in enumerate(((3.0, [(0, 147, 0), (0.3, 196, 0.9), (0.7, 175, 0.8), (1, 110, 0)]), (13.5, [(0, 110, 0), (0.25, 131, 0.9), (0.55, 98, 0.9), (1, 87, 0)]), (22.0, [(0, 220, 0), (0.4, 262, 0.7), (1, 147, 0)]))):
        place(y, hall(low(whale(p, 4.6, 90 + i), 900), 4.0, 0.85, 600), at, 0.12)
    put('ambient_whales', loop(y, sec, c), 0.5, True)


@sound
def ambient_air():
    """A dry room with the whole sea on its roof: under a dome, in a house of the Street, in the stern of a wreck, in the bell."""
    sec, c = 22.0, 2.5
    x = t(sec + c)
    y = 0.16 * _sea(sec + c, 130, 0.05) + _stir(sec + c, 180, 420, 0.06, 0.06)
    for f, a, s in ((98.0, 0.05, 0.05), (196.0, 0.022, 0.09)):                # the lamps
        y += a * np.sin(2 * math.pi * f * x + f) * (0.7 + 0.3 * np.sin(2 * math.pi * s * x + f))
    for at, k in ((2.0, 70), (12.6, 71)):                                     # timber and brass that bear a weight
        d = 1.3
        place(y, hall(low(creak(84 - 14 * (k - 70), d, 9, k), 900) * env(int(SR * d), 0.35, 0.6), 1.6, 0.6, 800), at, 0.15)
    for at in (5.2, 8.9, 17.1, 19.4):                                         # and somewhere a drop falls into a pail
        place(y, hall(bubble(RNG.uniform(900, 1300), 0.05), 1.4, 0.6, 2400), at, 0.16)
    put('ambient_air', loop(y, sec, c), 0.4, True)


@sound
def breaths():
    for k in range(3):
        i_, o_ = (1.1, 1.25, 1.0)[k], (1.5, 1.35, 1.7)[k]
        buf = zeros(i_ + o_ + 0.9)
        place(buf, band(noise(i_), 480, 2100) * env(int(SR * i_), 0.45, 0.35), 0.0, 0.34)
        place(buf, band(noise(o_), 220, 1200) * env(int(SR * o_), 0.18, 1.0), i_ + 0.2, 0.46)
        bubbles(buf, 15, i_ + 0.25, i_ + o_, 240, 760, 0.30)
        put('breath_%d' % k, hall(low(buf, 2300), 0.9, 0.2, 1500), 0.34)


@sound
def veils():
    d = 2.4
    x = t(d)
    buf = zeros(d + 0.6)
    n = RNG.standard_normal(len(x))
    shut = np.clip(x / 0.75, 0, 1) ** 1.6
    place(buf, (low(n, 420) * 1.6 + band(n, 420, 1500) * 0.7 * shut) * env(len(x), 0.7, 1.5), 0.0, 0.7)
    place(buf, glide(92, 184, 0.9, 1.4) * env(int(SR * 0.9), 0.5, 0.35), 0.0, 0.4)
    place(buf, swell(('D4', 'A4', 'E5'), 2.2, 0.8), 0.2, 0.55)
    bubbles(buf, 16, 0.4, 1.6, 260, 820, 0.16)
    put('veil', hall(buf, 1.9, 0.42, 1900), 0.46)


@sound
def flaps():
    """The board of a station turning over its leaves."""
    buf = zeros(1.9)
    at, i = 0.0, 0
    while at < 1.45:
        k = 0.6 + 0.4 * math.sin(math.pi * at / 1.5)
        place(buf, band(noise(0.018), 900, 4200) * decay(int(SR * 0.018), 0.004), at, k * RNG.uniform(0.6, 1.0))
        place(buf, np.sin(2 * math.pi * RNG.uniform(430, 620) * t(0.03)) * decay(int(SR * 0.03), 0.007), at, 0.5 * k)
        at += 0.026 + 0.05 * (at / 1.5) ** 2 + RNG.uniform(0, 0.012)
        i += 1
    put('flaps', hall(buf, 1.5, 0.3, 2600), 0.5)


@sound
def ticks():
    for k in range(2):
        buf = zeros(0.4)
        place(buf, band(noise(0.012), 1400, 5200) * decay(int(SR * 0.012), 0.0025), 0.0, 0.8)
        place(buf, np.sin(2 * math.pi * (1180, 890)[k] * t(0.12)) * decay(int(SR * 0.12), 0.016), 0.0, 0.7)
        place(buf, np.sin(2 * math.pi * (310, 250)[k] * t(0.12)) * decay(int(SR * 0.12), 0.022), 0.001, 0.6)
        put('tick_%d' % k, hall(buf, 0.6, 0.18, 2600), 0.4)


@sound
def bundles():
    buf = zeros(2.4)
    for i in range(3):
        place(buf, band(noise(0.10), 500, 2200) * env(int(SR * 0.10), 0.03, 0.06), i * 0.09, 0.22)
    for n, a, g in (('E5', 0.28, 0.6), ('D5', 0.86, 0.5)):                    # as one would whistle for somebody
        d = 0.9
        place(buf, np.sin(2 * math.pi * hz(n) * t(d) + 0.5 * np.sin(2 * math.pi * 5.2 * t(d))) * env(int(SR * d), 0.12, 0.6), a, g * 0.5)
        place(buf, swell((n,), 1.1, 0.25), a, g * 0.4)
    put('bundle', hall(buf, 1.7, 0.45, 2300), 0.26)


for _f in _VOICES:
    if not _ONLY or _f.__name__ in _ONLY:
        _f()
print('voices of the deep:', len(_ONLY or _VOICES))
