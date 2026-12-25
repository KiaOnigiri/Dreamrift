"""What the hotel sounds like: brass, old wood, paper, carpets, bells, one tune that is the lullaby of the mod played by a lounge that has run down a little.
Everything is reckoned, nothing is recorded:
    python3 tools/hotel_sounds.py [name ...]"""
import math, os, subprocess, sys, tempfile, wave, zlib
import numpy as np

SR = 44100
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, '..', 'src', 'main', 'resources', 'assets', 'dreamrift', 'sounds')
RNG = np.random.default_rng(20261122)

def t(dur):
    return np.arange(int(SR * dur)) / SR

def env(n, attack, release, curve=2.0):
    """Rises over attack seconds, falls away over release seconds; n samples in all."""
    e = np.ones(n)
    a = min(int(SR * attack), n)
    r = min(int(SR * release), n)
    if a > 0:
        e[:a] = np.linspace(0, 1, a) ** 0.7
    if r > 0:
        e[-r:] *= np.linspace(1, 0, r) ** curve
    return e

def decay(n, half):
    return np.exp(-np.arange(n) / SR * math.log(2) / half)

def noise(dur):
    return RNG.standard_normal(int(SR * dur))

def band(x, lo, hi):
    """Keeps what lies between lo and hi hertz, with soft shoulders."""
    X = np.fft.rfft(x)
    f = np.fft.rfftfreq(len(x), 1 / SR)
    g = 1 / (1 + (lo / np.maximum(f, 1e-6)) ** 6) if lo > 0 else np.ones_like(f)
    g = g / (1 + (f / hi) ** 6)
    return np.fft.irfft(X * g, len(x))

def bell(freq, dur, bright=1.0, half=0.35):
    """A music-box note: a few partials that do not quite agree, each dying at its own speed."""
    x = t(dur)
    out = np.zeros_like(x)
    for k, (ratio, amp, h) in enumerate([(1.0, 1.0, half), (2.76, 0.42 * bright, half * 0.45), (5.4, 0.2 * bright, half * 0.22), (8.93, 0.08 * bright, half * 0.12)]):
        out += amp * np.sin(2 * math.pi * freq * ratio * x) * decay(len(x), h)
    out[:int(SR * 0.004)] *= np.linspace(0, 1, int(SR * 0.004))
    return out

def glide(f0, f1, dur, shape=1.0):
    x = t(dur)
    f = f0 + (f1 - f0) * (x / dur) ** shape
    return np.sin(2 * math.pi * np.cumsum(f) / SR)

def place(buf, x, at, gain=1.0):
    i = int(SR * at)
    if i >= len(buf):
        return
    n = min(len(x), len(buf) - i)
    buf[i:i + n] += x[:n] * gain

def save(name, x, peak=0.8):
    x = np.asarray(x, dtype=np.float64)
    m = np.max(np.abs(x))
    if m > 0:
        x = x / m * peak
    os.makedirs(OUT, exist_ok=True)
    with tempfile.NamedTemporaryFile(suffix='.wav', delete=False) as f:
        path = f.name
    with wave.open(path, 'wb') as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR)
        w.writeframes((x * 32767).astype('<i2').tobytes())
    r = subprocess.run(['ffmpeg', '-loglevel', 'error', '-y', '-i', path, '-ac', '1', '-c:a', 'libvorbis', '-q:a', '4', os.path.join(OUT, name + '.ogg')])
    os.unlink(path)
    if r.returncode != 0:
        sys.exit('ffmpeg failed on ' + name)

def hz(note):
    name, octave = note[:-1], int(note[-1])
    semi = NOTE[name[0]] + (1 if '#' in name else -1 if 'b' in name else 0)
    return 440.0 * 2 ** ((semi - 9) / 12 + octave - 4)

NOTE = {'C': 0, 'D': 2, 'E': 4, 'F': 5, 'G': 7, 'A': 9, 'B': 11}
# the lullaby of the mod: three-four time, slow; the tune rocks between two notes and comes home
TUNE = [('E5', 1), ('G5', 1), ('E5', 1), ('D5', 2), ('C5', 1), ('A4', 1), ('C5', 1), ('D5', 1), ('E5', 3),
        ('E5', 1), ('G5', 1), ('A5', 1), ('G5', 2), ('E5', 1), ('D5', 1), ('C5', 1), ('D5', 1), ('C5', 3),
        ('A4', 1), ('C5', 1), ('E5', 1), ('D5', 2), ('B4', 1), ('C5', 1), ('D5', 1), ('B4', 1), ('A4', 3)]

HOTEL = {}
def snd(name, peak=0.6):
    def add(f):
        HOTEL[name] = (f, peak)
        return f
    return add

# ------------------------------------------------------------------------------------------------ the kit of this chapter
def N(sec):
    return int(SR * sec)
def void(sec):
    return np.zeros(N(sec))
def _sieve(x, gain):
    """What gain(hertz) leaves of a sound; nothing runs round from its beginning to its end."""
    p = N(0.06); y = np.concatenate([np.zeros(p), x, np.zeros(p)])
    return np.fft.irfft(np.fft.rfft(y) * gain(np.maximum(np.fft.rfftfreq(len(y), 1 / SR), 1e-3)), len(y))[p:p + len(x)]
def lp(x, fc, k=2):
    return _sieve(x, lambda f: 1 / np.sqrt(1 + (f / fc) ** (2 * k)))
def hp(x, fc, k=2):
    return _sieve(x, lambda f: 1 / np.sqrt(1 + (fc / f) ** (2 * k)))
def conv(x, ir):
    n = len(x) + len(ir) - 1; m = 1 << (n - 1).bit_length()
    return np.fft.irfft(np.fft.rfft(x, m) * np.fft.rfft(ir, m), m)[:n]
def modes(parts, dur, jitter=0.0):
    """The ringing of a struck thing: (hertz, loudness, seconds till half) for each of its notes."""
    x = t(dur); out = np.zeros(len(x))
    for f, a, h in parts:
        f *= 1 + jitter * RNG.uniform(-1, 1)
        out += a * np.sin(2 * math.pi * f * x + RNG.uniform(0, 0.6)) * decay(len(x), h)
    return out
def hit(parts, dur, hard=0.0015, noise_=0.35, jitter=0.02):
    """A thing struck by another: a knock as short as the two are hard, and a little grit, sent through its notes."""
    k = max(5, N(hard * 0.4)); push = np.hanning(k + 2)[1:-1]; push = push / push.sum()
    g = N(max(0.0012, hard * 1.5)); grit = RNG.standard_normal(g) * np.hanning(g) / math.sqrt(g) * noise_ * 0.5
    n = max(len(push), g); both = np.zeros(n); both[:len(push)] += push; both[:g] += grit
    return conv(both, modes(parts, dur, jitter))[:N(dur)]
def hall(x, sec=1.2, wet=0.3, dark=2600, pre=0.018, tail=None):
    """The same in a room: thin, dark, and gone after some seconds (till a thousandth)."""
    n = N(sec)
    ir = RNG.standard_normal(n) * np.exp(-np.arange(n) / SR * 6.9 / sec)
    high = RNG.standard_normal(n) * np.exp(-np.arange(n) / SR * 6.9 / (sec * 0.35))
    ir = hp(lp(ir, dark * 0.45, 1) + 0.5 * lp(high, dark * 2.2, 1), 110, 1)
    ir[:N(0.004)] *= np.linspace(0, 1, N(0.004))
    ir /= np.sqrt(np.sum(ir ** 2))
    w = conv(x, ir)
    out = np.zeros(N(pre) + len(w)); out[:len(x)] += x; out[N(pre):] += w * wet
    return out[:N(tail) + len(x)] if tail is not None else out
def soft(x, k=1.5):
    m = np.max(np.abs(x)) + 1e-9
    return np.tanh(x / m * k)
def shape(dur, pts):
    """A line through points (second, height)."""
    a, b = zip(*pts)
    return np.interp(t(dur), a, b)
def ends(x, a=0.004, b=0.03):
    n, m = min(N(a), len(x)), min(N(b), len(x))
    x = x.copy(); x[:n] *= np.linspace(0, 1, n); x[-m:] *= np.linspace(1, 0, m)
    return x
def wander(dur, rate, lo, hi):
    """A slow line that goes nowhere in particular."""
    k = max(3, int(dur * rate) + 3)
    p = RNG.uniform(lo, hi, k)
    x = np.linspace(0, k - 1.001, N(dur)); i = x.astype(int); u = x - i; u = u * u * (3 - 2 * u)
    return p[i] * (1 - u) + p[np.minimum(i + 1, k - 1)] * u
def ring_noise(dur, gain):
    """Noise that ends where it begins: gain(f) says how loud each hertz is."""
    n = N(dur); f = np.fft.rfftfreq(n, 1 / SR)
    X = (RNG.standard_normal(len(f)) + 1j * RNG.standard_normal(len(f))) * gain(np.maximum(f, 1.0)); X[0] = 0
    x = np.fft.irfft(X, n)
    return x / np.std(x)
def wrap(buf, x, at, gain=1.0):
    """Puts a sound into a loop: what runs over its end goes on at its beginning."""
    i = N(at) % len(buf)
    for k in range(0, len(x), len(buf)):
        p = x[k:k + len(buf)]
        a = min(len(p), len(buf) - i)
        buf[i:i + a] += p[:a] * gain; buf[:len(p) - a] += p[a:] * gain

WOOD = [(96, 1.0, .050), (151, .75, .042), (218, .50, .034), (341, .34, .024), (533, .22, .016), (905, .12, .010), (1560, .05, .006)]
PLANK = [(238, .9, .022), (412, 1.0, .018), (655, .55, .013), (1090, .35, .009), (1830, .18, .006)]
LATCH = [(1240, .5, .010), (1860, 1.0, .009), (2930, .75, .007), (4380, .5, .005), (6350, .28, .003)]
CLASP = [(880, .5, .014), (1630, 1.0, .013), (2540, .8, .010), (3870, .55, .008), (5600, .30, .005)]
COIN = [(4180, .8, .045), (6120, 1.0, .060), (7850, .55, .035), (9900, .28, .020)]
LEATHER_K = [(128, 1.0, .030), (205, .7, .024), (330, .40, .016), (610, .16, .008)]

def click(parts=LATCH, dur=0.09, **k):
    return hit(parts, dur, hard=0.0006, noise_=0.6, jitter=0.03, **k)
def thud(dur=0.35, low=1.0):
    return hit([(f * low, a, h) for f, a, h in WOOD], dur, hard=0.004, noise_=0.5)

def creak(dur, rate, loud, body=((318, 1.0, .012), (640, .85, .010), (1130, .95, .008), (1870, .6, .006), (2720, .33, .004)), rough=0.16):
    """Two dry boards that stick and let go: so many little knocks a second (rate: a line over the time), sent through the wood."""
    n = N(dur); r = np.asarray(rate) * (1 + rough * wander(dur, 24, -1, 1))
    ph = np.cumsum(r) / SR
    at = np.flatnonzero(np.diff(np.floor(ph)) > 0)
    push = np.zeros(n)
    for i in at:
        push[i] = RNG.uniform(0.5, 1.0) * loud[i]
    y = conv(push, modes(list(body), 0.12, 0.03))[:n]
    return y + conv(push, band(noise(0.006), 800, 6000) * np.hanning(N(0.006)))[:n] * 0.12

def rustle(dur, lo, hi, loud, grain=130.0, sharp=1.6):
    """Cloth or paper: a hiss made of grains."""
    n = N(dur); base = band(noise(dur), lo, hi)
    g = np.abs(lp(RNG.standard_normal(n), grain, 1)); g /= np.mean(g)
    return base * g ** sharp * loud

def crackle(dur, per_second, lo, hi, loud, half=0.0016):
    """Many small sharp grains: paper that breaks, fire, a worn record."""
    n = N(dur); push = np.zeros(n)
    k = RNG.poisson(per_second * dur)
    at = RNG.integers(0, n, k)
    push[at] = RNG.uniform(0.15, 1.0, k) ** 2 * RNG.choice((-1, 1), k)
    g = band(noise(0.012), lo, hi) * decay(N(0.012), half)
    return conv(push * loud, g)[:n]

def formants(x, at):
    """Lets through only what a mouth in this position would: at is ((hertz, width, loudness), ...)."""
    X = np.fft.rfft(x); f = np.fft.rfftfreq(len(x), 1 / SR); g = np.zeros_like(f)
    for fc, bw, a in at:
        g += a / np.sqrt(1 + ((f - fc) / (bw * 0.5)) ** 2) ** 2
    return np.fft.irfft(X * g, len(x))
VOWELS = {'a': ((760, 130, 1.0), (1250, 160, .6), (2600, 260, .25)), 'o': ((480, 100, 1.0), (880, 130, .5), (2500, 260, .12)), 'u': ((330, 80, 1.0), (760, 120, .3), (2300, 260, .08)),
          'i': ((300, 80, .8), (2200, 200, .7), (3000, 280, .4)), 'e': ((520, 110, 1.0), (1800, 200, .6), (2600, 260, .3)), 'm': ((250, 80, 1.0), (1050, 200, .10), (2200, 260, .05)), 'y': ((400, 100, .9), (1500, 180, .5), (2350, 260, .2))}

def glottis(f, breath=0.05):
    """The buzz of a throat, by a line of hertz."""
    ph = np.cumsum(f) / SR; p = ph % 1.0
    b = np.where(p < 0.62, np.sin(math.pi * p / 0.62) ** 2, 0.0)
    b = np.diff(b, prepend=b[0]) * 60
    return b + RNG.standard_normal(len(f)) * breath

def whisper(words, loud=1.0, pace=1.0, air=(500, 7500)):
    """Words with no voice in them, and no meaning: letters given as strings of vowels and s, t, h."""
    out = void(sum(len(w) for w in words) * 0.16 / pace + len(words) * 0.12 / pace + 0.4); at = 0.05
    for w in words:
        for c in w:
            if c in VOWELS:
                d = RNG.uniform(0.10, 0.17) / pace
                y = formants(band(noise(d), *air), VOWELS[c]) * np.hanning(N(d)) ** 0.8
                y = y / (np.std(y) + 1e-9)
            else:
                d = {'s': 0.12, 'h': 0.10, 't': 0.03}[c] / pace
                y = band(noise(d), *{'s': (4200, 9500), 'h': (900, 4000), 't': (2500, 8000)}[c]) * (np.hanning(N(d)) if c != 't' else decay(N(d), 0.006))
                y = y / (np.std(y) + 1e-9) * {'s': 0.55, 'h': 0.4, 't': 0.8}[c]
            place(out, y, at, RNG.uniform(0.7, 1.0) * loud)
            at += d * 0.82
        at += RNG.uniform(0.06, 0.16) / pace
    return out[:min(len(out), N(at + 0.25))]

def bow(f, dur, bright=1.0, attack=0.05, rel=0.15, vib=0.004):
    """A string under a bow, far away."""
    x = t(dur); fr = f * (1 + vib * np.sin(2 * math.pi * 5.1 * x + RNG.uniform(0, 6)))
    ph = 2 * math.pi * np.cumsum(fr) / SR
    y = sum(np.sin(k * ph + k) / k ** (1.35 / bright) for k in range(1, 9))
    return y * env(N(dur), attack, rel)

def pluck(f, dur, half=0.35):
    """A thick string of a double bass, plucked."""
    x = t(dur); ph = 2 * math.pi * np.cumsum(f * (1 + 0.012 * np.exp(-x / 0.03))) / SR
    y = sum(a * np.sin(k * ph) * decay(N(dur), half / k ** 0.8) for k, a in ((1, 1.0), (2, .55), (3, .26), (4, .12), (5, .06)))
    y[:N(0.006)] *= np.linspace(0, 1, N(0.006))
    place(y, band(noise(0.02), 300, 1800) * decay(N(0.02), 0.004), 0.0, 0.10)
    return y

def vibes(f, dur, half=0.9, trem=4.6):
    """Bars of metal over turning lids."""
    x = t(dur)
    y = np.sin(2 * math.pi * f * x) * decay(N(dur), half) + 0.18 * np.sin(2 * math.pi * f * 3.99 * x) * decay(N(dur), half * 0.18) + 0.05 * np.sin(2 * math.pi * f * 9.2 * x) * decay(N(dur), 0.03)
    y[:N(0.004)] *= np.linspace(0, 1, N(0.004))
    return y * (0.78 + 0.22 * np.sin(2 * math.pi * trem * x))

def comb(f, dur, sour=0.0, half=0.55, bright=0.8):
    """A tooth of a musical box, and the tick of the pin that lets it go."""
    y = bell(f * 2 ** (sour / 12), dur, bright, half)
    place(y, band(noise(0.006), 3000, 9000) * decay(N(0.006), 0.0012), 0.0, 0.05)
    return y

def piano(f, dur, hard=0.6, sour=0.6, half=None):
    """A string of an old upright: three wires that no longer agree, a hammer with worn felt."""
    x = t(dur); out = np.zeros(len(x)); b = 0.00042 * (f / 261.6) ** 1.2
    half = half or 0.95 * (261.6 / f) ** 0.55
    for wire in (-1.0, 0.15, 1.0):
        fw = f + wire * sour * RNG.uniform(0.7, 1.1)
        for k in range(1, 15):
            fk = k * fw * math.sqrt(1 + b * k * k)
            if fk > 9000:
                break
            a = abs(math.sin(math.pi * k / 8.3)) / k ** (1.75 - hard * 0.55)
            out += a * np.sin(2 * math.pi * fk * x + RNG.uniform(0, 0.4)) * (0.65 * decay(len(x), half / (1 + 0.33 * k)) + 0.35 * decay(len(x), half * 2.6 / (1 + 0.25 * k)))
    out[:N(0.002)] *= np.linspace(0, 1, N(0.002))
    knock = band(noise(0.05), 90, 900) * decay(N(0.05), 0.010)
    place(out, knock, 0.0, 0.55 * np.max(np.abs(out)) / (np.max(np.abs(knock)) + 1e-9) * 0.35)
    return ends(out, 0.001, 0.12)

# ------------------------------------------------------------------------------------------------ doors
def _door_open(a, b, c):
    out = void(0.95)
    place(out, click(), 0.0, 0.5); place(out, click(), 0.075, 0.35); place(out, thud(0.2, 1.5), 0.075, 0.22)
    d = 0.62
    place(out, creak(d, shape(d, [(0, a), (d * .55, b), (d, c)]), shape(d, [(0, 0), (.08, .5), (.3, 1), (.5, .55), (d, 0)])), 0.13, 0.42)
    place(out, band(noise(0.6), 150, 1400) * shape(0.6, [(0, 0), (.2, 1), (.6, 0)]), 0.12, 0.05)
    return hall(out, 0.7, 0.22, tail=0.25)
@snd('door_open1', 0.55)
def _(): return _door_open(26, 58, 44)
@snd('door_open2', 0.55)
def _(): return _door_open(52, 88, 131)
def _door_close(low, gap):
    out = void(0.75)
    place(out, band(noise(0.18), 120, 1100) * shape(0.18, [(0, 0), (.14, 1), (.18, .2)]), 0.0, 0.10)
    place(out, thud(0.5, low), 0.16, 0.8); place(out, hit([(f * low, a, h * 1.4) for f, a, h in PLANK], 0.25, hard=0.003), 0.162, 0.75); place(out, band(noise(0.07), 250, 2600) * decay(N(0.07), 0.012), 0.16, 0.30)
    place(out, click(), 0.16 + gap, 0.55); place(out, click(CLASP), 0.172 + gap, 0.45)
    return hall(out, 0.9, 0.30, tail=0.35)
@snd('door_close1', 0.7)
def _(): return _door_close(0.92, 0.030)
@snd('door_close2', 0.7)
def _(): return _door_close(1.06, 0.045)
def _locked(at):
    out = void(0.62)
    for k, a in enumerate(at):
        place(out, click(CLASP, 0.12), a, (0.75, 0.6, 0.9, 0.55, 0.4)[k]); place(out, thud(0.16, 1.7), a + 0.004, 0.32)
    return hall(out, 0.5, 0.2, tail=0.15)
@snd('door_locked1', 0.6)
def _(): return _locked((0.0, 0.085, 0.21, 0.285))
@snd('door_locked2', 0.6)
def _(): return _locked((0.0, 0.11, 0.185, 0.33, 0.39))
@snd('key_turns', 0.55)
def _():
    out = void(0.85)
    for k in range(5):
        place(out, click(LATCH, 0.05), 0.02 + k * 0.034 + RNG.uniform(0, 0.008), 0.22 + 0.05 * k)               # over the pins
    place(out, rustle(0.16, 2500, 8000, shape(0.16, [(0, 0), (.08, 1), (.16, 0)])), 0.02, 0.05)
    place(out, creak(0.14, shape(0.14, [(0, 90), (.14, 150)]), shape(0.14, [(0, 0), (.07, 1), (.14, 0)]), body=LATCH), 0.27, 0.25)
    place(out, click(CLASP, 0.14), 0.40, 0.9); place(out, hit([(410, 1, .02), (760, .8, .015), (1310, .5, .01)], 0.15), 0.405, 0.7); place(out, thud(0.2, 1.5), 0.41, 0.35)
    return hall(out, 0.6, 0.2, tail=0.2)
def _knocks(at, low):
    out = void(at[-1][0] + 0.35)
    for a, g in at:
        place(out, hit([(f * low, l, h) for f, l, h in PLANK], 0.2, hard=0.0022), a, 0.8 * g); place(out, thud(0.3, 1.25 * low), a, 0.75 * g)
    return hall(out, 1.1, 0.34, tail=0.6)
@snd('knock1', 0.7)
def _(): return _knocks([(0.0, .9), (0.19, .8), (0.40, 1.0)], 1.0)
@snd('knock2', 0.7)
def _(): return _knocks([(0.0, .8), (0.46, 1.0)], 0.86)

# ------------------------------------------------------------------------------------------------ cloth and paper
def _curtain(dur, back):
    s = shape(dur, [(0, 0), (.08, .8), (dur * .5, 1), (dur, 0)])
    out = rustle(dur, 500, 5200, s, 60) + 0.5 * rustle(dur, 200, 1200, s, 25)
    for k in range(9):
        a = (k / 9.0) ** (0.8 if back else 1.25) * dur * 0.72 + RNG.uniform(0, 0.012)
        place(out, hit([(2900, .8, .014), (4300, 1, .018), (6100, .5, .010)], 0.08, hard=0.0006, jitter=0.10), a, 0.35 * RNG.uniform(0.5, 1))             # rings on the rod
    return ends(out, 0.01, 0.08)
@snd('curtain1', 0.42)
def _(): return _curtain(0.62, False)
@snd('curtain2', 0.42)
def _(): return _curtain(0.75, True)
def _tear(dur, up):
    n = N(dur); out = np.zeros(n); at = 0.0
    while at < dur - 0.02:
        u = at / dur; f = (1400 + 2600 * u) if up else (3600 - 1500 * u)
        d = RNG.uniform(0.006, 0.014)
        place(out, band(noise(d), f * 0.6, f * 2.6) * decay(N(d), 0.0025), at, RNG.uniform(0.4, 1.0))
        at += RNG.uniform(0.0035, 0.011) * (1.35 - u * 0.8)
    out = out * shape(dur, [(0, 0), (.03, .8), (dur * .7, 1), (dur, .1)]) + rustle(dur, 900, 7000, shape(dur, [(0, 0), (.05, 1), (dur, 0)]), 200) * 0.25
    return ends(out, 0.003, 0.05)
@snd('tear1', 0.5)
def _(): return _tear(0.58, True)
@snd('tear2', 0.5)
def _(): return _tear(0.44, False)
@snd('sign', 0.4)
def _():
    out = void(0.75)
    for a, g in ((0.0, 1), (0.12, .7), (0.215, .5), (0.285, .34), (0.335, .22), (0.375, .14)):
        place(out, hit([(620, 1, .010), (1180, .8, .008), (2100, .4, .005)], 0.08, hard=0.001), a, g)
    place(out, rustle(0.4, 1800, 7000, shape(0.4, [(0, .4), (.1, 1), (.4, 0)]), 80), 0.0, 0.05)
    return out
@snd('umbrella', 0.6)
def _():
    out = void(0.7)
    place(out, band(noise(0.26), 90, 1300) * shape(0.26, [(0, 0), (.05, 1), (.11, .55), (.26, 0)]), 0.05, 1.0)
    place(out, rustle(0.3, 900, 6000, shape(0.3, [(0, 0), (.05, 1), (.3, 0)]), 90), 0.05, 0.22)
    for k in range(7):
        place(out, click(CLASP, 0.07), 0.055 + k * 0.011 + RNG.uniform(0, 0.006), 0.16)
    place(out, click(CLASP, 0.1), 0.0, 0.3); place(out, click(CLASP, 0.1), 0.17, 0.55)
    return out

# ------------------------------------------------------------------------------------------------ furniture
@snd('lamp_click', 0.4)
def _():
    out = void(0.16)
    place(out, hit([(1450, 1, .006), (2600, .7, .005), (4700, .4, .003)], 0.06, hard=0.0005), 0.0, 1.0); place(out, hit([(1700, 1, .005), (3100, .6, .004)], 0.05, hard=0.0005), 0.028, 0.5)
    return out
def _blink(at):
    dur = 0.55; x = t(dur); buzz = sum(np.sin(2 * math.pi * 100 * k * x + k) / k ** 0.6 for k in (1, 2, 3, 5, 7, 11, 17, 23)); g = np.zeros(len(x))
    for a, b in at:
        g[N(a):N(b)] = 1
    out = hp(buzz, 300) * lp(g, 160, 1) * 0.5
    for a, b in at:
        place(out, hit([(3650, 1, .010), (5230, .7, .008), (7400, .3, .004)], 0.08, hard=0.0004), a, 0.9)
    return ends(out, 0.002, 0.05)
@snd('lamp_blink1', 0.34)
def _(): return _blink(((0.0, .05), (.11, .14), (.2, .38)))
@snd('lamp_blink2', 0.34)
def _(): return _blink(((0.0, .11), (.17, .19), (.24, .27), (.36, .46)))
def _slide(dur, k):
    s = shape(dur, [(0, 0), (.04, 1), (dur * .6, .7), (dur, .15)])
    return band(noise(dur), 160, 1700) * s * (0.75 + 0.25 * wander(dur, 30, -1, 1)) + creak(dur, shape(dur, [(0, k), (dur, k * 1.4)]), s, body=PLANK) * 0.35
@snd('drawer_open', 0.5)
def _():
    out = void(0.62); place(out, _slide(0.36, 70), 0.0, 0.45); place(out, thud(0.22, 1.6), 0.345, 0.42); place(out, hit(PLANK, 0.15), 0.35, 0.3)
    return out
@snd('drawer_close', 0.55)
def _():
    out = void(0.5); place(out, _slide(0.2, 90), 0.0, 0.4); place(out, thud(0.28, 1.35), 0.185, 0.95); place(out, hit(PLANK, 0.18), 0.187, 0.5); place(out, click(CLASP, 0.05), 0.2, 0.10)
    return out
@snd('suitcase_open', 0.6)
def _():
    out = void(0.85)
    for a, g in ((0.0, .9), (0.145, 1.0)):
        place(out, click(CLASP, 0.14), a, g); place(out, glide(620, 1050, 0.05, 1.0) * decay(N(0.05), 0.012), a + 0.012, 0.12); place(out, hit(LEATHER_K, 0.16), a, 0.4)
    place(out, creak(0.36, shape(0.36, [(0, 30), (.2, 52), (.36, 40)]), shape(0.36, [(0, 0), (.12, 1), (.36, 0)]), body=LEATHER_K + [(980, .4, .008)]), 0.3, 0.35)
    return hall(out, 0.4, 0.12, tail=0.1)
@snd('suitcase_close', 0.62)
def _():
    out = void(0.7)
    place(out, hit(LEATHER_K, 0.3, hard=0.005, noise_=0.7), 0.05, 1.0); place(out, band(noise(0.08), 200, 1500) * shape(0.08, [(0, 0), (.05, 1), (.08, 0)]), 0.0, 0.12)
    place(out, click(CLASP, 0.14), 0.22, 0.65); place(out, click(CLASP, 0.14), 0.335, 0.75)
    return hall(out, 0.4, 0.12, tail=0.1)
def _wardrobe(dur, line, low):
    s = shape(dur, [(0, 0), (.1, .7), (dur * .45, 1), (dur * .8, .6), (dur, 0)])
    out = creak(dur, line, s, body=((210 * low, 1, .018), (388 * low, .95, .014), (720 * low, .8, .010), (1210, .55, .007), (2050, .25, .005)), rough=0.22)
    place(out, thud(0.2, 1.4), 0.0, 0.12)
    return hall(out, 0.6, 0.22, tail=0.25)
@snd('wardrobe1', 0.55)
def _(): return _wardrobe(1.15, shape(1.15, [(0, 16), (.4, 38), (.8, 30), (1.15, 52)]), 1.0)
@snd('wardrobe2', 0.55)
def _(): return _wardrobe(0.95, shape(0.95, [(0, 44), (.3, 25), (.95, 14)]), 0.9)
RECEPTION = [(2052, 1.0, .50), (2059, .75, .46), (4142, .45, .22), (4170, .30, .20), (5580, .30, .15), (8230, .18, .08), (1026, .10, .25)]
@snd('desk_bell', 0.75)
def _():
    out = hit(RECEPTION, 1.9, hard=0.0005, noise_=0.2, jitter=0.0); place(out, click(LATCH, 0.04), 0.0, 0.25); place(out, thud(0.1, 2.0), 0.0, 0.10)
    return hall(out, 1.3, 0.22, 4200, tail=0.4) * env(N(1.9) + N(0.4), 0.0, 0.8)
@snd('piano_note', 0.75)
def _(): return hall(piano(261.63, 2.8, 0.65, 0.55), 0.5, 0.10, tail=0.05)
def _coins(at):
    out = void(at[-1][0] + 0.4)
    for a, g in at:
        place(out, hit(COIN, 0.3, hard=0.0004, noise_=0.2, jitter=0.07), a, g)
    return out
@snd('tips1', 0.42)
def _(): return _coins(((0.0, .9), (0.07, .7), (0.16, .5)))
@snd('tips2', 0.42)
def _(): return _coins(((0.0, .7), (0.045, .9), (0.12, .45), (0.19, .3)))
@snd('vending', 0.6)
def _():
    out = void(2.75)
    place(out, _coins(((0.0, .8), (0.09, .5))), 0.0, 0.5); place(out, click(CLASP, 0.2), 0.3, 0.8); place(out, thud(0.35, 1.1), 0.31, 0.8)
    d = 1.0; x = t(d); place(out, sum(np.sin(2 * math.pi * 98 * k * x + k) / k for k in range(1, 9)) * shape(d, [(0, 0), (.08, 1), (.85, 1), (d, 0)]) * (0.8 + 0.2 * np.sin(2 * math.pi * 12.5 * x)), 0.45, 0.12)
    place(out, thud(0.3, 1.3), 1.0, 0.45); place(out, hit([(1900, 1, .03), (3300, .6, .02)], 0.2), 1.01, 0.18)                                                   # the cup
    d = 1.05; pour = band(noise(d), 500, 5200) * shape(d, [(0, 0), (.06, 1), (.85, .8), (d, 0)]) * (0.7 + 0.3 * wander(d, 22, -1, 1)); place(out, pour, 1.35, 0.13)
    for k in range(26):                                                                                                                                       # a cup that fills sounds higher and higher
        a = k / 26.0; f = 480 + 620 * a + RNG.uniform(-40, 60); d = 0.05; place(out, glide(f, f * 1.5, d) * np.hanning(N(d)), 1.38 + a * 0.98, 0.13 * RNG.uniform(0.4, 1))
    return hall(out, 0.4, 0.12, tail=0.1)
def _jingle(n, dur):
    out = void(dur + 0.35)
    for k in range(n):
        f = RNG.uniform(3000, 6200)
        place(out, hit([(f, 1, .035), (f * 1.47, .7, .028), (f * 2.09, .4, .018)], 0.25, hard=0.0004, noise_=0.2), (k / n) ** 1.3 * dur + RNG.uniform(0, 0.02), RNG.uniform(0.3, 1.0) * (1 - 0.6 * k / n))
    return out
@snd('keys1', 0.42)
def _(): return _jingle(11, 0.42)
@snd('keys2', 0.42)
def _(): return _jingle(15, 0.62)
@snd('clock_strike', 0.7)
def _():
    out = void(4.2)
    d = 0.3; place(out, creak(d, shape(d, [(0, 60), (d, 120)]), shape(d, [(0, .3), (.2, 1), (d, 0)]), body=CLASP), 0.0, 0.05)                                 # the works draw breath
    place(out, hit([(172.6, 1, 1.15), (174.1, .7, 1.0), (346, .75, .75), (463, .55, .60), (617, .40, .45), (925, .22, .28), (1382, .12, .16)], 3.8, hard=0.004, noise_=0.3, jitter=0.0), 0.32, 1.0)
    return hall(out, 1.6, 0.22, tail=0.0) * env(len(out), 0.0, 1.5)
@snd('clock_tick', 0.5)
def _():
    out = void(0.8)
    for a, k, g in ((0.0, 1.0, 1.0), (0.5, 0.84, .85)):
        place(out, hit([(840 * k, 1, .012), (1450 * k, .8, .009), (2950 * k, .45, .005), (4900 * k, .2, .003)], 0.1, hard=0.0006), a, g); place(out, thud(0.18, 1.8 * k), a, 0.25)
    return hall(out, 0.35, 0.18, tail=0.0)

# ------------------------------------------------------------------------------------------------ the lift
@snd('lift_ding', 0.6)
def _():
    out = hit([(1174.7, 1, .55), (1177.0, .5, .50), (2362, .40, .22), (3180, .18, .12), (4710, .10, .06)], 1.7, hard=0.0012, noise_=0.15, jitter=0.0)
    return hall(out, 1.1, 0.25, 3600, tail=0.3) * env(N(2.0), 0.0, 0.7)
@snd('lift_move', 0.5)
def _():
    d = 2.9; x = t(d); f = shape(d, [(0, 18), (.5, 49), (2.3, 49), (2.8, 15), (d, 14)]); ph = 2 * math.pi * np.cumsum(f) / SR
    g = shape(d, [(0, 0), (.25, .8), (.6, 1), (2.2, .9), (2.75, .15), (d, 0)])
    out = (np.sin(ph) + .6 * np.sin(2 * ph + 1) + .35 * np.sin(3 * ph) + .22 * np.sin(5 * ph + 2) + .12 * np.sin(8 * ph)) * g * 0.42
    out += band(noise(d), 120, 900) * g * (0.7 + 0.3 * wander(d, 9, -1, 1)) * 0.12
    out += np.sin(2 * math.pi * np.cumsum(f * 13.0) / SR) * g * 0.05                                                                                     # the cable sings
    for k in range(5):
        a = 0.55 + k * 0.42; place(out, click(CLASP, 0.12), a, 0.22); place(out, thud(0.2, 1.4), a, 0.16)                                                         # floors go by behind the lattice
    place(out, thud(0.4, 0.8), 0.02, 0.5); place(out, click(CLASP, 0.15), 0.02, 0.3); place(out, thud(0.4, 0.75), 2.62, 0.6)
    return ends(out, 0.005, 0.1)
@snd('lift_doors', 0.5)
def _():
    d = 0.72; s = shape(d, [(0, 0), (.06, 1), (.55, .8), (d, .1)])
    out = void(1.05); place(out, band(noise(d), 500, 3800) * s * (0.6 + 0.4 * wander(d, 34, -1, 1)), 0.0, 0.16)
    a = 0.02
    while a < 0.64:
        place(out, click(CLASP, 0.09), a, 0.28 * RNG.uniform(0.6, 1)); a += 0.05 + 0.012 * RNG.uniform(0, 1)                                                      # a lattice that folds
    place(out, thud(0.3, 1.2), 0.68, 0.6); place(out, click(CLASP, 0.15), 0.685, 0.55)
    return hall(out, 0.6, 0.18, tail=0.1)

# ------------------------------------------------------------------------------------------------ what is found, and what is in the hand
@snd('found', 0.5)
def _():
    out = void(1.5)
    for k, n in enumerate(('A5', 'C#6', 'E6', 'B6')):
        place(out, comb(hz(n), 1.1, 0, 0.35, 0.6), k * 0.085, 0.5 - k * 0.05)
    return hall(out, 0.9, 0.2, tail=0.0)
@snd('lighter', 0.5)
def _():
    out = void(0.75)
    place(out, click(CLASP, 0.12), 0.0, 0.7)
    d = 0.07; place(out, band(noise(d), 2200, 9500) * shape(d, [(0, 0), (.01, 1), (d, .1)]) * (0.6 + 0.4 * np.sign(np.sin(2 * math.pi * 190 * t(d)))), 0.10, 0.45)
    d = 0.5; place(out, band(noise(d), 120, 900) * shape(d, [(0, 0), (.03, 1), (.12, .4), (d, 0)]) * (0.75 + 0.25 * wander(d, 18, -1, 1)), 0.16, 0.55)
    return out
@snd('hairpin', 0.8)
def _():
    out = void(1.0)
    for a in (0.02, 0.09, 0.13, 0.22, 0.27, 0.36, 0.44):
        place(out, hit([(3400, 1, .012), (5200, .8, .010), (7600, .4, .006)], 0.06, hard=0.0004, jitter=0.08), a, 0.18 * RNG.uniform(0.6, 1))
    d = 0.4; place(out, creak(d, shape(d, [(0, 80), (d, 190)]), shape(d, [(0, .2), (d, 1)]), body=LATCH), 0.05, 0.10)
    place(out, click(CLASP, 0.25), 0.52, 1.6); place(out, hit([(390, 1, .03), (742, .8, .022), (1290, .6, .014), (2210, .4, .01)], 0.3), 0.52, 1.6); place(out, thud(0.4, 1.1), 0.525, 0.9)
    return hall(out, 1.9, 0.6, 3200, tail=1.2)

# ------------------------------------------------------------------------------------------------ the air of the place
@snd('hum', 0.42)
def _():
    d = 26.0; x = t(d); w = 2 * math.pi / d                                                              # every wave goes round a whole number of times, so the loop has no seam
    k = lambda f: round(f * d) * w
    out = 0.55 * np.sin(k(54.6) * x) * (0.8 + 0.2 * np.sin(3 * w * x)) + 0.30 * np.sin(k(54.9) * x + 1) + 0.26 * np.sin(k(109.4) * x + 0.4 * np.sin(5 * w * x)) * (0.7 + 0.3 * np.sin(4 * w * x + 1)) \
        + 0.10 * np.sin(k(163.9) * x + 2) * (0.6 + 0.4 * np.sin(7 * w * x)) + 0.05 * np.sin(k(218.5) * x) * (0.5 + 0.5 * np.sin(6 * w * x + 2))
    air = ring_noise(d, lambda f: 1 / (1 + (f / 170) ** 2) * (f / (f + 40))); vent = ring_noise(d, lambda f: 1 / (1 + ((f - 620) / 260) ** 2) / (1 + (f / 2500) ** 4))
    out += 0.30 * air + 0.030 * vent * (0.6 + 0.4 * np.sin(2 * w * x + 0.7))
    lamp = sum(np.sin(k(100 * m) * x + m) / m for m in (2, 4, 6, 10, 14)); out += 0.012 * lamp * (0.5 + 0.5 * np.sin(9 * w * x)) ** 2
    return out
@snd('rain', 0.5)
def _():
    d = 14.0; out = ring_noise(d, lambda f: 1 / (1 + (420 / f) ** 2) / (1 + (f / 3400) ** 2.2)) * 0.10
    out += ring_noise(d, lambda f: 1 / (1 + (f / 240) ** 3) * (f / (f + 60))) * 0.05
    for _ in range(1500):                                                                                # on the pane
        f = RNG.uniform(1700, 5600); q = RNG.uniform(0.10, 1.0) ** 2.6
        y = np.sin(2 * math.pi * f * t(0.018)) * decay(N(0.018), RNG.uniform(0.0012, 0.0035)); wrap(out, y, RNG.uniform(0, d), 0.6 * q)
    for _ in range(46):                                                                                  # and now and then on the sill, of tin
        f = RNG.uniform(620, 1050); wrap(out, hit([(f, 1, .016), (f * 2.3, .6, .010), (f * 3.9, .3, .006)], 0.09, hard=0.0008), RNG.uniform(0, d), 0.35 * RNG.uniform(0.3, 1))
    return out
def _above(low, k):
    out = void(0.75)
    place(out, hit([(47 * low, 1, .06), (76 * low, .8, .05), (118 * low, .5, .03), (190, .22, .02)], 0.4, hard=0.006, noise_=0.6), 0.0, 1.0)
    place(out, hit([(60 * low, .6, .04), (140, .3, .02)], 0.3, hard=0.004), 0.085, 0.45)
    d = 0.3; place(out, creak(d, shape(d, [(0, 20 + k * 7), (d, 34 + k * 5)]), shape(d, [(0, 0), (.12, 1), (d, 0)])), 0.12, 0.05)
    return hall(lp(out, 420, 2), 0.7, 0.3, 700, tail=0.2)
for _i, (_l, _k) in enumerate(((1.0, 0), (1.12, 1), (0.92, 2))):
    snd(f'steps_above{_i + 1}', 0.62)(lambda l=_l, k=_k: _above(l, k))
@snd('whisper1', 0.42)
def _(): return hall(whisper(['hai', 'sytu', 'eoh'], pace=0.95), 0.8, 0.30, tail=0.5)
@snd('whisper2', 0.42)
def _(): return hall(whisper(['tosi', 'a', 'hesyt'], pace=1.05), 0.8, 0.30, tail=0.5)
@snd('whisper3', 0.42)
def _(): return hall(whisper(['uha', 'stei', 'ho'], pace=0.85), 0.8, 0.30, tail=0.5)
@snd('creak1', 0.5)
def _(): return hall(creak(0.85, shape(.85, [(0, 11), (.4, 24), (.85, 15)]), shape(.85, [(0, 0), (.2, 1), (.6, .7), (.85, 0)])), 0.9, 0.35, 1800, tail=0.5)
@snd('creak2', 0.5)
def _(): return hall(creak(0.5, shape(.5, [(0, 19), (.5, 46)]), shape(.5, [(0, 0), (.1, .8), (.4, 1), (.5, 0)])), 0.9, 0.35, 1800, tail=0.5)
@snd('creak3', 0.5)
def _():
    out = void(1.1); place(out, creak(0.3, shape(.3, [(0, 13), (.3, 18)]), shape(.3, [(0, 0), (.1, 1), (.3, 0)])), 0.0, 0.7); place(out, creak(0.42, shape(.42, [(0, 22), (.42, 12)]), shape(.42, [(0, 0), (.1, 1), (.42, 0)])), 0.52, 1.0)
    return hall(out, 0.9, 0.35, 1800, tail=0.5)
@snd('shiver', 0.36)
def _():
    d = 1.3; x = t(d); s = shape(d, [(0, 0), (.25, 1), (.7, .8), (d, 0)])
    out = formants(noise(d), ((700, 400, 1.0), (1700, 700, .6), (3200, 900, .4))) * s * (0.55 + 0.45 * np.sin(2 * math.pi * 11.5 * x)); out *= 0.16 / np.max(np.abs(out))
    a = 0.12
    while a < 1.0:
        place(out, hit([(2650, 1, .012), (4120, .8, .010), (6900, .4, .006)], 0.06, hard=0.0004, jitter=0.05), a, 0.28 * RNG.uniform(0.3, 1)); a += RNG.uniform(0.045, 0.09)           # a cup on its saucer
    return out
@snd('heart', 0.8)
def _():
    out = void(0.75)
    for a, f0, f1, g in ((0.0, 74, 42, 1.0), (0.235, 88, 50, .62)):
        d = 0.2; place(out, glide(f0, f1, d, 0.6) * np.hanning(N(d) * 2)[N(d) // 2:N(d) // 2 + N(d)] * decay(N(d), 0.055), a, g); place(out, lp(noise(0.06), 160) * np.hanning(N(0.06)), a, 0.8 * g); place(out, hit([(128, 1, .030), (176, .6, .022)], 0.2, hard=0.006), a + 0.006, 0.40 * g)
    return ends(lp(out, 210, 2), 0.004, 0.1)
def _unfold(n):
    out = void(0.8); d = 0.16
    place(out, rustle(d, 1500, 8000, shape(d, [(0, 0), (.06, 1), (d, 0)]), 150), 0.0, 0.10); place(out, hit(PLANK, 0.15), 0.10, 0.5)
    place(out, bell(hz(n), 0.7, 0.5, 0.16), 0.09, 0.4); place(out, bell(hz(n) * 1.5, 0.6, 0.4, 0.12), 0.12, 0.16)
    return out
@snd('unfolds1', 0.45)
def _(): return _unfold('A5')
@snd('unfolds2', 0.45)
def _(): return _unfold('B5')
@snd('right', 0.55)
def _():
    out = void(2.0)
    for n, a, g in (('D5', 0.0, .5), ('A5', 0.14, .55), ('D6', 0.28, .5), ('F#6', 0.28, .22)):
        place(out, comb(hz(n), 1.6, 0, 0.5, 0.5), a, g)
    return hall(out, 1.2, 0.25, tail=0.0)
@snd('wrong', 0.6)
def _():
    out = void(1.9)
    for n, a, g, s in (('E5', 0.0, .5, 0), ('A#4', 0.2, .6, -.35), ('E4', 0.2, .3, .2)):
        place(out, comb(hz(n), 1.5, s, 0.45, 0.9), a, g)
    place(out, thud(0.5, 0.6), 0.2, 0.6)
    return hall(out, 1.2, 0.25, tail=0.0)
@snd('whale', 0.75)
def _():
    d = 7.0; x = t(d)
    f = np.interp(x, [0, 1.4, 2.8, 3.6, 5.2, d], [58, 71, 104, 98, 66, 43]) * (1 + 0.010 * np.sin(2 * math.pi * 2.3 * x)); ph = 2 * math.pi * np.cumsum(f) / SR
    y = np.sin(ph) + .55 * np.sin(2 * ph + .4) + .32 * np.sin(3 * ph + 1) + .18 * np.sin(4 * ph) + .10 * np.sin(6 * ph + 2)
    y *= shape(d, [(0, 0), (1.1, .9), (2.8, 1), (4.6, .8), (d, 0)]) * (0.85 + 0.15 * np.sin(2 * math.pi * 0.55 * x))
    y += band(noise(d), 60, 260) * shape(d, [(0, 0), (2.5, .5), (d, 0)]) * 0.35                                                                         # the water it pushes before it
    return hall(lp(y, 520, 2), 3.6, 0.75, 700, 0.12, tail=3.2) * env(N(d) + N(3.2), 0.0, 2.0)

# ------------------------------------------------------------------------------------------------ what is behind a door: heard through two inches of wood, every two and a half seconds
def behind(x, lo=70, hi=760, boom=170):
    y = band(x, lo, hi); y = y + 0.5 * band(x, boom * 0.8, boom * 1.3) + 0.04 * band(x, 1200, 3200)
    y = hall(y, 0.5, 0.35, 700, tail=0.0)[:N(2.9)]
    y = np.concatenate([y, np.zeros(max(0, N(2.9) - len(y)))])
    return ends(y, 0.4, 0.4)
@snd('behind_water', 0.55)
def _():
    d = 2.9; out = band(noise(d), 200, 4200) * (0.8 + 0.2 * wander(d, 6, -1, 1)) * 0.5
    for _ in range(70):
        f = RNG.uniform(260, 760); q = RNG.uniform(0.03, 0.08); place(out, glide(f, f * RNG.uniform(1.2, 1.7), q) * np.hanning(N(q)), RNG.uniform(0, d - 0.1), 0.6 * RNG.uniform(0.3, 1))
    return behind(out, 120, 1050)
def _snore(dur_in, gap, dur_out, rate, deep):
    total = dur_in + gap + dur_out + 0.15; out = void(total)
    s = shape(dur_in, [(0, 0), (.25, .5), (dur_in * .7, 1), (dur_in, 0)])
    f = rate * (1 + 0.12 * wander(dur_in, 9, -1, 1)) * shape(dur_in, [(0, .8), (dur_in * .6, 1.05), (dur_in, .9)])
    push = glottis(f, 0.0) + RNG.standard_normal(N(dur_in)) * 0.9 * (0.5 + 0.5 * np.sin(2 * math.pi * np.cumsum(f) / SR)) ** 3
    place(out, formants(push, ((230 * deep, 160, 1.0), (620 * deep, 260, .6), (1350, 420, .28), (2500, 700, .10))) * s, 0.0, 1.0)
    s = shape(dur_out, [(0, 0), (.2, 1), (dur_out * .5, .6), (dur_out, 0)])
    y = formants(noise(dur_out), ((420, 200, .8), (1100, 300, .5), (2700, 700, .25))) * s; place(out, y / (np.max(np.abs(y)) + 1e-9) * np.max(np.abs(out)) * 0.30, dur_in + gap, 1.0)
    return out
@snd('sleeper_snore1', 0.5)
def _(): return ends(_snore(1.35, 0.22, 1.35, 31, 1.0), 0.02, 0.2)
@snd('sleeper_snore2', 0.5)
def _(): return ends(_snore(1.2, 0.3, 1.5, 27, 0.93), 0.02, 0.2)
@snd('behind_snore', 0.6)
def _(): return behind(_snore(1.2, 0.15, 1.2, 30, 0.95), 60, 700)
@snd('behind_music', 0.55)
def _():
    out = void(3.4)
    for k, n in enumerate(('E5', 'G5', 'E5', 'D5', 'C5')):
        place(out, comb(hz(n), 1.6, (0, -.12, .06, -.3, 0)[k], 0.4), 0.12 + (0, 1, 2, 3, 5)[k] * 0.42, 0.8)
    for k, n in enumerate(('A3', 'F3')):
        place(out, comb(hz(n), 1.8, 0, 0.7, 0.3), 0.12 + k * 1.26, 0.6)
    return behind(out, 90, 1300, 260)
@snd('behind_fire', 0.5)
def _():
    d = 2.9; out = band(noise(d), 60, 420) * (0.7 + 0.3 * wander(d, 7, -1, 1)) * 0.35 + crackle(d, 26, 300, 3500, np.ones(N(d)), 0.003) * 1.6
    for a in (0.5, 1.35, 2.2):
        place(out, hit(PLANK, 0.12), a + RNG.uniform(-0.15, 0.15), 0.9)
    return behind(out, 60, 1300)
@snd('behind_wind', 0.5)
def _():
    d = 2.9; x = t(d); out = np.zeros(N(d)); base = noise(d)
    for k in range(3):
        fc = 330 + 170 * k + 90 * np.sin(2 * math.pi * (0.35 + 0.1 * k) * x + k * 2); ph = 2 * math.pi * np.cumsum(fc) / SR
        out += np.sin(ph) * lp(RNG.standard_normal(N(d)), 14, 1) * 12 * (0.9 - 0.2 * k)                                                                    # a hiss as narrow as a whistle
    return behind(out + band(base, 80, 420) * 0.35 * (0.7 + 0.3 * np.sin(2 * math.pi * 0.35 * x)), 80, 950, 300)
@snd('behind_steps', 0.6)
def _():
    out = void(2.9)
    for k, a in enumerate((0.42, 0.98, 1.55, 2.11)):
        g = (.6, .85, 1.0, .75)[k]; place(out, hit([(70, 1, .05), (112, .8, .04), (190, .5, .025), (420, .2, .012)], 0.3, hard=0.005, noise_=0.6), a, g); place(out, hit(PLANK, 0.12), a + 0.05, 0.16 * g)
    return behind(out, 45, 620)
def _ring(sec, gap=0.5):
    out = void(sec + gap); a = 0.0; k = 0
    while a < sec:
        f = 1048 if k % 2 else 1322
        place(out, hit([(f, 1, .10), (f * 2.41, .6, .06), (f * 4.12, .3, .03), (f * 0.5, .12, .05)], 0.35, hard=0.0006, noise_=0.2, jitter=0.0), a, RNG.uniform(0.85, 1.0)); a += 0.0245; k += 1
    return out
@snd('phone_ring', 0.75)
def _():
    out = void(1.95); place(out, _ring(0.42, 0.3), 0.0, 1.0); place(out, _ring(0.62, 0.45), 0.62, 1.0)
    return hall(out, 1.0, 0.16, 4000, tail=0.2) * env(len(out) + N(0.2), 0.0, 0.3)
@snd('behind_phone', 0.5)
def _():
    out = void(2.9); place(out, _ring(0.42, 0.3), 0.42, 1.0); place(out, _ring(0.62, 0.4), 1.04, 1.0)
    return behind(out, 300, 1700, 600)
@snd('behind_clock', 0.55)
def _():
    out = void(2.9)
    for k in range(5):
        q = 1.0 if k % 2 == 0 else 0.84; a = 0.38 + k * 0.5; place(out, hit([(640 * q, 1, .014), (1240 * q, .7, .010), (2300 * q, .3, .005)], 0.1, hard=0.0008), a, 1.0); place(out, thud(0.18, 1.7 * q), a, 0.5)
    return behind(out, 90, 1500, 240)
@snd('behind_lift', 0.55)
def _():
    d = 2.9; x = t(d); ph = 2 * math.pi * 49 * x; out = (np.sin(ph) + .6 * np.sin(2 * ph + 1) + .4 * np.sin(3 * ph) + .2 * np.sin(5 * ph)) * 0.6 + band(noise(d), 100, 700) * 0.15
    for a in (0.7, 1.45, 2.2):
        place(out, thud(0.25, 1.2), a, 0.5)
    return behind(out, 40, 560, 98)

# ------------------------------------------------------------------------------------------------ the Porter: a bell for a head, and the best of manners
def _ding(f, dur=0.5, half=0.12, g=1.0):
    return hit([(f, 1, half), (f * 1.004, .6, half), (f * 2.02, .45, half * .45), (f * 2.74, .3, half * .3), (f * 4.1, .15, half * .15)], dur, hard=0.0008, noise_=0.15, jitter=0.0) * g
def _porter(notes, hum):
    """Little strikes in the rhythm of speech, and under them somebody who says it with his mouth shut."""
    out = void(notes[-1][0] + 0.9)
    for a, f, g in notes:
        y = _ding(f, 0.6, 0.10 + 0.05 * g); out_ = shape(0.6, [(0, .4), (.05, 1), (.6, 1)]); place(out, y * out_, a, g)
    d = notes[-1][0] + 0.28; s = np.zeros(N(d))
    for a, f, g in notes:
        w = N(0.15); i = N(a); m = min(w, len(s) - i); s[i:i + m] += (np.hanning(w) * g)[:m]
    y = formants(glottis(shape(d, hum), 0.04), VOWELS['m']) * s; place(out, y / (np.max(np.abs(y)) + 1e-9) * np.max(np.abs(out)) * 0.30, 0.01, 1.0)
    return hall(out, 0.7, 0.18, 3800, tail=0.1)
@snd('porter1', 0.5)
def _(): return _porter([(0.0, 1568, .7), (0.13, 1760, .6), (0.33, 1568, .9), (0.47, 1318, .7)], [(0, 118), (.3, 132), (.75, 98)])
@snd('porter2', 0.5)
def _(): return _porter([(0.0, 1318, .8), (0.17, 1568, .6), (0.28, 1568, .5), (0.40, 1976, .8)], [(0, 104), (.4, 128), (.7, 142)])
@snd('porter3', 0.5)
def _(): return _porter([(0.0, 1760, .8), (0.22, 1568, .7), (0.35, 1175, .9)], [(0, 126), (.35, 100), (.65, 92)])
@snd('porter_angry', 0.75)
def _():
    out = void(1.9)
    for k in range(9):
        a = k * 0.093; place(out, _ding(1244 if k % 2 else 1320, 0.9, 0.20, 0.8 + 0.2 * (k % 2)), a, 1.0); place(out, click(CLASP, 0.05), a, 0.4)
    place(out, _ding(932, 1.0, 0.30), 0.86, 1.2)
    return hall(soft(out, 1.4), 1.2, 0.28, 3800, tail=0.0) * env(len(out), 0.0, 0.6)
@snd('porter_hurt', 0.6)
def _():
    out = void(0.8)
    place(out, hit([(1130, 1, .05), (1497, .8, .04), (2210, .7, .03), (3390, .4, .02)], 0.4, hard=0.0008), 0.0, 1.0)
    for k in range(6):
        place(out, hit([(1497, .7, .02), (2650, .8, .016), (4300, .4, .010)], 0.1, hard=0.0005, jitter=0.05), 0.05 + k * 0.045 + RNG.uniform(0, .01), 0.5 * (1 - k / 7))
    return out

# ------------------------------------------------------------------------------------------------ the bellhop: suitcases on legs
def _case_step(low):
    out = void(0.3); place(out, hit([(f * low, a, h) for f, a, h in LEATHER_K], 0.2, hard=0.0028, noise_=0.6), 0.0, 1.0)
    for a in (0.012, 0.055):
        place(out, hit([(3100 * low, 1, .010), (4700, .7, .008)], 0.05, hard=0.0004, jitter=0.1), a, 0.10)
    return out
for _i, _l in enumerate((1.0, 1.13, 0.88)):
    snd(f'bellhop_step{_i + 1}', 0.42)(lambda l=_l: _case_step(l))
@snd('bellhop_locks', 0.5)
def _():
    out = void(0.6)
    for a, g in ((0.0, .8), (0.085, 1.0), (0.27, .7)):
        place(out, click(CLASP, 0.12), a, g); place(out, hit(LEATHER_K, 0.12), a, 0.35 * g)
    return out
@snd('bellhop_grab', 0.62)
def _():
    out = void(0.65); d = 0.14; place(out, band(noise(d), 400, 4200) * shape(d, [(0, 0), (.09, 1), (d, .1)]), 0.0, 0.45)
    place(out, hit(LEATHER_K, 0.25, hard=0.004, noise_=0.7), 0.12, 1.0); place(out, click(CLASP, 0.14), 0.17, 0.9); place(out, click(CLASP, 0.14), 0.24, 0.7)
    return out
LEATHERY = ((390, 1, .014), (760, .8, .011), (1240, .6, .008), (2100, .3, .005))
@snd('bellhop_pleased', 0.5)
def _():
    out = void(0.95)
    place(out, creak(0.2, shape(.2, [(0, 70), (.2, 105)]), shape(.2, [(0, 0), (.08, 1), (.2, 0)]), body=LEATHERY, rough=0.05), 0.0, 0.8); place(out, creak(0.32, shape(.32, [(0, 90), (.15, 150), (.32, 128)]), shape(.32, [(0, 0), (.1, 1), (.32, 0)]), body=LEATHERY, rough=0.05), 0.24, 1.0)
    place(out, click(CLASP, 0.1), 0.60, 0.5); place(out, click(CLASP, 0.1), 0.67, 0.6)
    return out
@snd('bellhop_hurt', 0.6)
def _():
    out = void(0.6); place(out, hit(LEATHER_K, 0.25, hard=0.004, noise_=0.8), 0.0, 1.0); place(out, creak(0.26, shape(.26, [(0, 130), (.26, 48)]), shape(.26, [(0, 1), (.26, 0)]), body=LEATHERY), 0.02, 0.7); place(out, click(CLASP, 0.1), 0.05, 0.5)
    return out

# ------------------------------------------------------------------------------------------------ the cart
def _squeak(f, dur, up):
    x = t(dur); fr = f * shape(dur, [(0, .82), (dur * .35, 1.12 if up else 1.0), (dur * .7, 1.06), (dur, .9)]) * (1 + 0.006 * wander(dur, 60, -1, 1)); ph = 2 * math.pi * np.cumsum(fr) / SR
    y = np.sin(ph) + .5 * np.sin(2 * ph + 1) + .33 * np.sin(3 * ph + 2) + .12 * np.sin(5 * ph)
    return y * shape(dur, [(0, 0), (dur * .15, .8), (dur * .5, 1), (dur, 0)]) * (0.7 + 0.3 * np.sign(np.sin(2 * math.pi * 74 * x + 3 * np.sin(2 * math.pi * 7 * x))) * 0.6)
def _squeaks(f1, f2):
    out = void(1.15); place(out, _squeak(f1, 0.24, True), 0.02, 0.8); place(out, _squeak(f2, 0.33, False), 0.42, 1.0)
    d = 1.1; place(out, lp(noise(d), 170) * shape(d, [(0, 0), (.2, 1), (.9, 1), (d, 0)]), 0.0, 0.5)
    return hall(out, 1.4, 0.40, 3000, tail=0.5)
@snd('cart_squeak1', 0.6)
def _(): return _squeaks(1480, 1310)
@snd('cart_squeak2', 0.6)
def _(): return _squeaks(1560, 1240)
def _roll(seed):
    d = 0.72; s = shape(d, [(0, 0), (.14, 1), (.5, 1), (d, 0)])
    out = lp(noise(d), 130, 2) * s * 2.6 + band(noise(d), 120, 700) * s * (0.6 + 0.4 * wander(d, 26, -1, 1)) * 0.55
    for _ in range(9):
        f = RNG.uniform(640, 1500); place(out, hit([(f, 1, .030), (f * 2.7, .6, .018), (f * 5.1, .25, .008)], 0.15, hard=0.0007), RNG.uniform(0.05, 0.55), 0.22 * RNG.uniform(0.3, 1))              # brass tubes in their sockets
    return out
@snd('cart_roll1', 0.6)
def _(): return _roll(1)
@snd('cart_roll2', 0.6)
def _(): return _roll(2)
@snd('cart_take', 0.8)
def _():
    out = void(1.6); d = 0.3; place(out, band(noise(d), 90, 1300) * shape(d, [(0, 0), (.2, 1), (d, .2)]), 0.0, 0.8)
    place(out, thud(0.5, 0.7), 0.22, 1.2); place(out, hit(LEATHER_K, 0.3, hard=0.005, noise_=0.8), 0.24, 1.0)
    for k in range(14):
        f = RNG.uniform(520, 1900); place(out, hit([(f, 1, .07), (f * 2.76, .6, .04), (f * 5.4, .3, .02)], 0.4, hard=0.0007), 0.22 + (k / 14) ** 1.6 * 0.7 + RNG.uniform(0, .02), 0.5 * (1 - k / 18))
    place(out, _ding(2052, 0.9, 0.3), 0.5, 0.35); d = 0.9; place(out, lp(noise(d), 160) * shape(d, [(0, 0), (.1, 1), (d, 0)]), 0.35, 1.4)
    return hall(out, 1.3, 0.3, 3000, tail=0.4)

# ------------------------------------------------------------------------------------------------ the Paperer: a pattern that moves
def _ripple(dur, fast):
    s = shape(dur, [(0, 0), (.15, .7), (dur * .5, 1), (dur, 0)]); y = np.zeros(N(dur)); base = noise(dur); x = t(dur)
    for k, (lo, hi) in enumerate(((700, 1900), (1700, 4200), (3800, 8000))):
        y += band(base, lo, hi) * (0.5 + 0.5 * np.sin(2 * math.pi * fast * x - k * 1.1)) ** 2 * (1.0, .8, .5)[k]                                       # it goes along the wall in waves, the low before the high
    y = y * s + crackle(dur, 150, 1500, 7500, s) * 1.6 + band(base, 90, 260) * s * 0.7
    return ends(y, 0.02, 0.1)
@snd('paper_ripple1', 0.45)
def _(): return _ripple(1.35, 3.1)
@snd('paper_ripple2', 0.45)
def _(): return _ripple(1.15, 4.0)
@snd('paper_grab', 0.75)
def _():
    d = 0.8; s = shape(d, [(0, 0), (.02, 1), (.2, .55), (.45, .35), (d, 0)]); out = void(1.0)
    place(out, _tear(0.22, True), 0.0, 0.8); place(out, thud(0.45, 0.85), 0.05, 1.2); place(out, rustle(d, 700, 7000, s, 90, 1.9), 0.05, 0.55); place(out, crackle(d, 420, 1200, 7000, s), 0.05, 1.6)
    d = 0.5; place(out, formants(noise(d), VOWELS['a']) * shape(d, [(0, 0), (.1, 1), (d, 0)]), 0.12, 0.008)
    return out
@snd('paper_let_go', 0.55)
def _():
    d = 0.95; s = shape(d, [(0, 0), (.04, 1), (.4, .35), (d, 0)]); out = rustle(d, 700, 6500, s, 70, 1.7) * 0.5 + crackle(d, 260, 1300, 7000, s) * 1.6
    y = formants(noise(d), VOWELS['o']) * shape(d, [(0, 0), (.25, 1), (d, 0)]); return out + y / np.max(np.abs(y)) * np.max(np.abs(out)) * 0.35

# ------------------------------------------------------------------------------------------------ the liftman, the cat, the dancers, and yourself asleep
def _voiced(dur, f, vow, loud, breath=0.06):
    y = formants(glottis(shape(dur, f), breath), VOWELS[vow]) * shape(dur, loud)
    return y / (np.max(np.abs(y)) + 1e-9)
def _ahem(f, slow):
    out = void(1.05 * slow)
    place(out, band(noise(0.05), 500, 3500) * decay(N(0.05), 0.012), 0.0, 0.25); d = 0.17 * slow; place(out, _voiced(d, [(0, f * 1.1), (d, f)], 'e', [(0, 0), (.02, 1), (d, 0)], 0.35), 0.01, 0.8)
    d = 0.42 * slow; place(out, _voiced(d, [(0, f * 1.18), (d * .4, f * 1.05), (d, f * .82)], 'm', [(0, 0), (.05, 1), (d * .5, .8), (d, 0)], 0.10), 0.30 * slow, 1.0); place(out, band(noise(0.09), 700, 3500) * np.hanning(N(0.09)), 0.27 * slow, 0.16)
    return hall(out, 0.5, 0.2, tail=0.1)
@snd('liftman1', 0.55)
def _(): return _ahem(96, 1.0)
@snd('liftman2', 0.55)
def _(): return _ahem(88, 1.2)
@snd('cat_purr', 0.42)
def _():
    d = 6.4; x = t(d); breath = np.sin(2 * math.pi * x / 1.6 - math.pi / 2); f = 24.5 + 1.8 * np.sign(breath); ph = np.cumsum(f) / SR; p = ph % 1.0
    y = np.exp(-p * 9.0) * (0.55 + 0.45 * np.abs(breath)); push = np.diff(y, prepend=0) * 3 + RNG.standard_normal(len(x)) * y * 0.30
    out = formants(push, ((92, 70, 1.0), (210, 140, .8), (480, 300, .35), (1100, 700, .12)))
    return ends(out * (0.35 + 0.65 * np.abs(breath) ** 0.6), 0.35, 0.5)
def _mew(dur, f, path, g):
    n = N(dur); src = np.diff(glottis(shape(dur, f), 0.02), prepend=0.0); out = np.zeros(n); w = N(0.06); k = 0
    while k * w // 2 + w < n:                                                                                 # the mouth opens and shuts
        a = k * w // 2; u = a / n; i = min(int(u * (len(path) - 1)), len(path) - 2); v = u * (len(path) - 1) - i
        A, B = VOWELS[path[i]], VOWELS[path[i + 1]]; now = tuple((p[0] * (1 - v) + q[0] * v, p[1] * 1.6, p[2] * (1 - v) + q[2] * v) for p, q in zip(A, B)); now = tuple((c * 1.45, b, l) for c, b, l in now)
        out[a:a + w] += formants(src[a:a + w], now) * np.hanning(w); k += 1
    return ends(out * shape(dur, g), 0.02, 0.06)
@snd('cat_mew1', 0.5)
def _(): return hall(_mew(0.72, [(0, 480), (.18, 640), (.4, 600), (.72, 430)], 'miaou', [(0, 0), (.08, .7), (.3, 1), (.72, 0)]), 0.4, 0.15, tail=0.1)
@snd('cat_mew2', 0.5)
def _(): return hall(_mew(0.5, [(0, 560), (.2, 720), (.5, 640)], 'mie', [(0, 0), (.08, .8), (.25, 1), (.5, 0)]), 0.4, 0.15, tail=0.1)
@snd('cat_hiss', 0.55)
def _():
    d = 0.95; y = formants(noise(d), ((1500, 900, .5), (3600, 1800, 1.0), (7200, 2600, .7))); return y * shape(d, [(0, 0), (.03, 1), (.35, .8), (d, 0)]) * (0.85 + 0.15 * wander(d, 45, -1, 1))
@snd('dancers_swish', 0.34)
def _():
    d = 1.0; x = t(d); s = shape(d, [(0, 0), (.3, 1), (.6, .7), (d, 0)]); return ends(rustle(d, 700, 3600, s, 28, 1.2) + rustle(d, 2600, 8000, s * (0.5 + 0.5 * np.sin(2 * math.pi * 2.4 * x)) ** 2, 70) * 0.5, 0.02, 0.1)
@snd('dancers_turn', 0.7)
def _():
    out = void(1.7); d = 0.42; y = sum(np.sin(2 * math.pi * f * t(d)) for f in (1661, 2217, 2489, 3322)) * (np.linspace(0, 1, N(d)) ** 3); place(out, y, 0.0, 0.10)                     # it breaks off
    place(out, hit([(41, 1, .20), (62, .7, .16), (93, .4, .10)], 1.0, hard=0.008), 0.42, 1.0)
    for k in range(5):                                                                                        # and heads turn
        e = 0.16; place(out, creak(e, shape(e, [(0, 40 + k * 9), (e, 70 + k * 8)]), shape(e, [(0, 0), (.06, 1), (e, 0)])), 0.5 + k * 0.045, 0.16)
    return hall(out, 1.4, 0.3, 1600, tail=0.4)
@snd('sleeper_stir', 0.5)
def _():
    d = 1.1; s = shape(d, [(0, 0), (.2, 1), (.45, .5), (.65, .9), (d, 0)]); out = rustle(d, 250, 3800, s, 24, 1.3) * 0.6
    place(out, creak(0.4, shape(.4, [(0, 26), (.4, 15)]), shape(.4, [(0, 0), (.15, 1), (.4, 0)]), body=((420, 1, .02), (870, .7, .016), (1700, .4, .01))), 0.15, 0.35)                         # springs
    place(out, _voiced(0.5, [(0, 108), (.2, 122), (.5, 90)], 'm', [(0, 0), (.12, 1), (.5, 0)], 0.10), 0.42, 0.35 * np.max(np.abs(out)))
    return out

# ------------------------------------------------------------------------------------------------ voices in things
def _wire(x, lo=330, hi=2900):
    """As it comes out of an old receiver."""
    y = band(x, lo, hi); y = soft(y, 2.0); return band(y, lo * 0.9, hi * 1.1)
@snd('phone_voice', 0.55)
def _():
    d = 3.2; out = void(d); a = 0.35
    while a < 2.7:                                                                                             # somebody speaks quickly, and backwards
        e = RNG.uniform(0.09, 0.2); f = RNG.uniform(110, 165); y = _voiced(e, [(0, f), (e, f * RNG.uniform(0.85, 1.2))], RNG.choice(list('aeiouy')), [(0, 0), (e * .75, 1), (e, 0)], 0.15); place(out, y, a, RNG.uniform(0.5, 1.0)); a += e * RNG.uniform(0.9, 1.5) + (0.18 if RNG.uniform() < 0.16 else 0)
    out = _wire(out) + crackle(d, 40, 800, 4000, np.ones(N(d))) * 0.25 + band(noise(d), 400, 2800) * 0.018
    place(out, click(CLASP, 0.1), 0.05, 0.5); place(out, click(CLASP, 0.1), 2.95, 0.7)
    return ends(out, 0.005, 0.05)
def _radio(words, notes, whistle):
    d = 3.4; x = t(d); out = band(noise(d), 500, 3600) * (0.5 + 0.5 * wander(d, 3, 0, 1)) * 0.10 + crackle(d, 55, 900, 5000, np.ones(N(d))) * 0.35
    y = whisper(words, pace=0.9); place(out, y / np.max(np.abs(y)), 0.55, 0.55)
    for k, n in enumerate(notes):
        place(out, comb(hz(n), 1.2, 0.25 * math.sin(k * 2.1), 0.35), 0.15 + k * 0.52, 0.20)
    f = shape(d, whistle); out += np.sin(2 * math.pi * np.cumsum(f) / SR) * shape(d, [(0, 0), (.3, .6), (1.0, .15), (2.4, .2), (3.0, .7), (d, 0)]) * 0.08                                  # another station, that slides away
    return ends(_wire(out, 280, 3400), 0.12, 0.25)
@snd('radio1', 0.5)
def _(): return _radio(['toihe', 'syta', 'hou'], ('E5', 'G5', 'E5', 'D5', 'C5'), [(0, 2100), (.8, 950), (2.4, 700), (3.4, 1700)])
@snd('radio2', 0.5)
def _(): return _radio(['hei', 'tasuo', 'yhte'], ('A4', 'C5', 'E5', 'D5', 'B4'), [(0, 800), (1.2, 620), (2.6, 1300), (3.4, 2400)])

# ------------------------------------------------------------------------------------------------ music
CHORD = {'Am7': ('C4', 'E4', 'G4', 'A4'), 'F': ('C4', 'E4', 'F4', 'A4'), 'Dm7': ('C4', 'D4', 'F4', 'A4'), 'C': ('C4', 'E4', 'G4', 'B4'), 'C6': ('C4', 'E4', 'G4', 'A4'), 'Em7': ('B3', 'D4', 'E4', 'G4'), 'F6': ('C4', 'D4', 'F4', 'A4'),
         'G7': ('B3', 'D4', 'F4', 'G4'), 'G6': ('B3', 'D4', 'E4', 'G4'), 'E7': ('B3', 'D4', 'E4', 'G#4'), 'Am6': ('C4', 'E4', 'F#4', 'A4')}
BARS = [('Am7', 'A2', 'E2'), ('F', 'F2', 'C3'), ('Dm7', 'D3', 'A2'), ('C', 'E2', 'G2'), ('C6', 'C3', 'G2'), ('Em7', 'E2', 'B2'), ('F6', 'F2', 'D3'), ('G7', 'G2', 'D3'), ('Am7', 'A2', 'E2'), ('G6', 'G2', 'D3'), ('E7', 'E2', 'B2'), ('Am6', 'A2', 'E2')]
def melody():
    """(beat, note, beats) of the lullaby."""
    at = 0.0
    for n, b in TUNE:
        yield at, n, b
        at += b
def worn(x, depth=0.004, hiss=0.010, ticks=9.0, top=5200):
    """Played from a record that has been on for years: it swims a little, hisses, and ticks once in every turn."""
    n = len(x); d = n / SR
    drift = depth * (np.sin(2 * math.pi * 0.555 * t(d)[:n]) + 0.6 * np.sin(2 * math.pi * 0.21 * t(d)[:n] + 1)); pos = np.arange(n) + np.cumsum(drift); pos = np.clip(pos, 0, n - 1)
    y = np.interp(pos, np.arange(n), x); y = band(soft(y, 1.1), 70, top); y /= np.max(np.abs(y)) + 1e-9
    y += band(noise(d)[:n], 900, 7000) * hiss + crackle(d, ticks, 700, 6000, np.ones(N(d)))[:n] * 0.16
    a = 0.4
    while a < d - 0.1:
        place(y, band(noise(0.004), 600, 5000) * np.hanning(N(0.004)), a, 0.035); a += 1.8
    return y
@snd('lobby_music', 0.62)
def _():
    beat = 0.60; bar = 3 * beat; total = 95.4; out = void(total); at = 1.0
    for turn in range(4):
        slow = 1.0 if turn < 3 else 1.06; b = beat * slow
        for i, (c, lo, hi) in enumerate(BARS):
            s = at + i * 3 * b; last = turn == 3 and i > 8
            if turn > 0:
                place(out, pluck(hz(lo), 1.6, 0.42), s, 0.33); place(out, pluck(hz(hi), 1.1, 0.3), s + 2 * b, 0.17)
            else:
                place(out, comb(hz(lo) * 2, 2.6, 0, 0.8, 0.25), s, 0.24)
            if turn in (1, 2) or turn == 3 and i < 9:
                for k, n in enumerate(CHORD[c]):
                    place(out, vibes(hz(n), 1.9, 0.6), s + b + k * 0.012, 0.085); place(out, vibes(hz(n), 1.3, 0.5), s + 2 * b + k * 0.012, 0.055)
            if turn in (1, 2, 3) and not last:                                                                   # a brush on a drum
                for k in range(3):
                    d = 0.22; place(out, band(noise(d), 1800, 8500) * shape(d, [(0, 0), (.05, 1), (d, 0)]), s + k * b, 0.018 if k else 0.030)
        for k, (q, n, e) in enumerate(melody()):
            s = at + q * b; sour = -0.38 if (k * 7 + turn * 3) % 13 == 4 else 0.10 * math.sin(k * 1.7 + turn)
            if turn == 3 and q >= 33:
                s += (q - 32) * 0.16                                                                             # the spring runs down
            if turn in (0, 1, 3):
                place(out, comb(hz(n), 2.4, sour, 0.55, 0.8), s, 0.34 if turn != 1 else 0.28)
                if turn == 1 and e > 1:
                    place(out, comb(hz(n) * 1.4983, 1.6, 0, 0.35, 0.5), s + b, 0.10)
            if turn == 2:                                                                                         # a muted violin takes the tune
                place(out, bow(hz(n) / 2, e * b * 1.02 + 0.06, 0.75, 0.07, 0.12, 0.006), s, 0.17)
                place(out, comb(hz(n) * 2, 1.2, sour, 0.3, 0.5), s + b * 0.5, 0.07)
        at += 36 * b
    return ends(worn(hall(out, 1.5, 0.22, 2600, tail=0.0)[:len(out)]), 0.8, 1.2)
@snd('corridor_music', 0.5)
def _():
    """A piano somewhere, some floors away: a bar of the lullaby, a long nothing, the next bar, and one wrong key."""
    total = 78.0; out = void(total); at = 2.0
    say = [(('E4', 0), ('G4', 1), ('E4', 2), ('D4', 3), ('C4', 5), ('A2', 0), ('E3', 3)), (('A3', 0), ('C4', 1), ('D4', 2), ('E4', 3), ('F2', 0), ('A2', 3)), (('E4', 0), ('G4', 1), ('A4', 2), ('G4', 3), ('C3', 0), ('E3', 3)),
           (('D4', 0), ('C4', 1), ('D4', 2), ('C4', 3), ('F2', 0), ('G2', 3)), (('A3', 0), ('C4', 1), ('E4', 2), ('D#4', 3), ('A2', 0)), (('D4', 0), ('B3', 2), ('G2', 0)), (('C4', 0), ('D4', 1.2), ('B3', 2.6), ('A3', 4.4), ('E2', 0), ('A2', 4.4))]
    for k, bar in enumerate(say):
        for n, q in bar:
            f = hz(n); low = f < 170; place(out, piano(f, 4.5, 0.25 if not low else 0.15, 0.45 if not low else 0.2, 1.5), at + q * 0.98 + RNG.uniform(-0.05, 0.05), (0.36 if not low else 0.28) * RNG.uniform(0.75, 1.0))
        at += (8.8, 10.2, 9.4, 11.6, 9.0, 8.2, 0)[k]
    y = hall(lp(out, 1500, 1), 4.2, 1.0, 1100, 0.05, tail=0.0)[:len(out)]
    x = t(total); y += band(noise(total), 90, 340) * 0.010 * (0.6 + 0.4 * np.sin(2 * math.pi * 0.05 * x)) * np.max(np.abs(y)) * 4
    return ends(y, 1.5, 5.0)
def _waltz(sec, down, stumble=None):
    """The box at the party. It plays, and at the end it runs down: slower, lower, and then nothing at all."""
    out = void(sec); beat0 = 0.262; end = sec - 0.05; tm, q = 0.02, 0.0; clock = []
    while tm < end:                                                                                              # when each eighth comes, and how far the pitch has sunk by then
        u = max(0.0, (tm - (sec - down)) / down); clock.append((q, tm, u)); tm += beat0 / 2 * (1 + 2.6 * u ** 1.6)
        if stumble and any(abs(q - s) < 0.01 for s in stumble):
            tm += beat0 * 0.55
        q += 0.5
    when = {round(a * 2): (b, u) for a, b, u in clock}
    def put(y, q, g):
        k = when.get(round(q * 2))
        if k:
            fade = np.clip((N(sec - 0.004 - k[0]) - np.arange(len(y))) / N(0.09), 0, 1); place(out, y * fade, k[0], g * (1 - 0.35 * k[1]))
    def sunk(q):
        k = when.get(round(q * 2)); return 2 ** (-2.4 * (k[1] if k else 0) ** 1.5 / 12)
    for q, n, e in melody():
        put(comb(hz(n) * sunk(q), 1.4, 0.06 * math.sin(q * 3), 0.30, 0.9), q, 0.42); put(comb(hz(n) * 2 * sunk(q), 0.9, 0, 0.18, 0.7), q, 0.10)
        if e > 1:
            put(comb(hz(n) * 1.26 * sunk(q + 1), 0.9, 0, 0.2, 0.6), q + 1, 0.12)
    for i in range(12):
        c, lo, hi = BARS[i]; put(pluck(hz(lo) * 2 * sunk(i * 3), 0.5, 0.16), i * 3, 0.30)
        for k in (1, 2):
            for n in CHORD[c][:3]:
                put(comb(hz(n) * 2 * sunk(i * 3 + k), 0.45, 0, 0.09, 0.5), i * 3 + k, 0.085)
    return hall(out, 0.8, 0.16, 3000, tail=0.0)[:N(sec)] * shape(sec, [(0, 1), (sec - 0.05, 1), (sec, 0)])
@snd('waltz_long', 0.72)
def _(): return _waltz(7.5, 1.7)
@snd('waltz_short', 0.72)
def _(): return _waltz(5.2, 1.5)
@snd('waltz_false', 0.72)
def _(): return _waltz(3.6, 1.3, stumble=(2.5, 5.5))

# ------------------------------------------------------------------------------------------------
_only = sys.argv[1:]
for _name, (_f, _peak) in HOTEL.items():
    if not _only or _name in _only:
        RNG = np.random.default_rng(zlib.crc32(_name.encode()))
        _y = _f()
        if _name not in ('hum', 'rain'):                                                                   # (these two go round and round, and have no ends)
            _y = ends(hp(_y, 34, 2), 0.001, 0.01)
        save('hotel/' + _name, _y, _peak)
print('sounds of the hotel written:', len([n for n in HOTEL if not _only or n in _only]))
