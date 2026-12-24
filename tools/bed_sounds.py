# «Under the bed»: the sounds of the child's room. Run by itself: python3 tools/bed_sounds.py. A toy is small and near, and sounds of tin, wood,
# paper and cloth; what belongs to the house and to the one who sleeps is far larger than whoever hears it, and rings in a large room.
import math, os, subprocess, sys, wave, tempfile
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

def voice(f0, dur, formants, wobble=0.0):
    """Something like a throat: a buzz through a few resonances."""
    x = t(dur)
    f = f0 * (1 + wobble * np.sin(2 * math.pi * 5.3 * x) + wobble * 0.5 * np.sin(2 * math.pi * 0.9 * x))
    ph = np.cumsum(f) / SR
    buzz = 2 * (ph % 1.0) - 1.0
    out = np.zeros_like(x)
    for fc, bw, g in formants:
        out += g * band(buzz, max(fc - bw, 30), fc + bw)
    return out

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
    MADE.add(name)

MADE = set()
NOTE = {'C': 0, 'D': 2, 'E': 4, 'F': 5, 'G': 7, 'A': 9, 'B': 11}
def hz(note):
    name, octave = note[:-1], int(note[-1])
    semi = NOTE[name[0]] + (1 if '#' in name else -1 if 'b' in name else 0)
    return 440.0 * 2 ** ((semi - 9) / 12 + octave - 4)

# ---------------------------------------------------------------- the lullaby: one tune for the whole mod
# three-four time, slow; the tune rocks between two notes and comes home
TUNE = [('E5', 1), ('G5', 1), ('E5', 1), ('D5', 2), ('C5', 1), ('A4', 1), ('C5', 1), ('D5', 1), ('E5', 3),
        ('E5', 1), ('G5', 1), ('A5', 1), ('G5', 2), ('E5', 1), ('D5', 1), ('C5', 1), ('D5', 1), ('C5', 3),
        ('A4', 1), ('C5', 1), ('E5', 1), ('D5', 2), ('B4', 1), ('C5', 1), ('D5', 1), ('B4', 1), ('A4', 3)]
BASS = ['A3', 'F3', 'D3', 'A3', 'A3', 'E3', 'F3', 'G3', 'A3', 'G3', 'E3', 'A3']
def lullaby(broken):
    beat = 0.62 if not broken else 0.78
    total = sum(b for _, b in TUNE) * beat + 4.0
    buf = np.zeros(int(SR * total))
    at = 0.0
    for i, (n, b) in enumerate(TUNE):
        f = hz(n)
        g = 0.55
        if broken:
            if i > 15:
                break                                   # it breaks off in the middle of a word
            if i % 4 == 2:
                f *= 2 ** (-0.45 / 12)                  # a note gone sour
            at_now = at + (0.05 if i % 3 == 1 else 0.0)  # and a hand that hesitates
            g *= 1.0 - i * 0.03
        else:
            at_now = at
        place(buf, bell(f, 2.2, bright=0.8, half=0.5), at_now, g)
        at += b * beat
    at = 0.0
    for i, n in enumerate(BASS):
        if broken and i > 4:
            break
        place(buf, bell(hz(n), 3.0, bright=0.3, half=0.9), at, 0.32)
        at += 3 * beat
    if broken:
        end = int(SR * (at + 1.2))
        tail = buf[max(0, end - int(SR * 1.5)):end][::-1] * 0.35      # the last second, backwards
        place(buf, tail, at + 1.4)
        buf = buf[:int(SR * (at + 3.4))]
    return buf * env(len(buf), 0.01, 1.5)

def blips(freqs, gap, dur=0.12):
    buf = np.zeros(int(SR * (gap * len(freqs) + 0.5)))
    for i, (f0, f1) in enumerate(freqs):
        place(buf, glide(f0, f1, dur) * decay(int(SR * dur), 0.03), i * gap, 0.8)
    return band(buf, 200, 6000)


# ================================================================ the room
RNG = np.random.default_rng(20261224)
_bed_rest = decay


def decay(n, half):
    """As the common one, but whatever dies away is silent where it is cut off: no click at the end of it."""
    f = max(1, min(n, int(n * 0.22)))
    d = _bed_rest(n, half)
    d[-f:] *= np.linspace(1, 0, f)
    return d


def _n(sec):
    return int(SR * sec)


def _buf(sec):
    return np.zeros(_n(sec))


def _room(x, dur=1.1, wet=0.28, lo=120, hi=3200, half=0.22):
    """The same in a large room: the walls give it back, late and dull."""
    tail = band(noise(dur), lo, hi) * decay(_n(dur), half)
    tail[:_n(0.012)] = 0.0
    n = len(x) + len(tail)
    size = 1 << (n - 1).bit_length()
    out = np.fft.irfft(np.fft.rfft(x, size) * np.fft.rfft(tail, size), size)[:n]
    m = np.max(np.abs(out))
    dry = np.zeros(n)
    dry[:len(x)] = x
    return dry + (out / m * np.max(np.abs(x)) * wet if m > 0 else 0.0)


def _struck(modes, dur, hit=0.4, lo=1500, hi=9000):
    """Something hard that is struck: a few tones that die at once, and the knock itself. modes: (hertz, how loud, how soon half of it is gone)."""
    x = t(dur)
    out = np.zeros_like(x)
    for f, g, h in modes:
        out += g * np.sin(2 * math.pi * f * x + f) * decay(len(x), h)
    k = band(noise(0.012), lo, hi) * decay(_n(0.012), 0.002)
    place(out, k / max(1e-9, np.max(np.abs(k))), 0.0, hit)
    return out


def _creak(dur, r0, r1, res, wander=0.25, seed=0):
    """Wood that sticks and slips: a row of small blows, now quicker, now slower, through a few resonances."""
    out = _buf(dur + 0.1)
    at, k = 0.0, 0
    while at < dur:
        p = at / dur
        rate = r0 + (r1 - r0) * p + wander * r0 * math.sin(p * 9.0 + seed) + wander * 0.5 * r0 * math.sin(p * 23.0 + seed * 2)
        rate = max(8.0, rate)
        g = math.sin(math.pi * min(1.0, p * 1.02)) ** 0.7 * (0.75 + 0.25 * math.sin(k * 1.7))
        place(out, _struck([(f * (1 + 0.04 * math.sin(p * 5 + seed)), a, h) for f, a, h in res], 0.045, 0.15), at, g)
        at += 1.0 / rate
        k += 1
    return out


def _rustle(dur, lo, hi, grains, soft=0.03, seed=0):
    """Cloth or paper: many short brushes laid over one another."""
    out = _buf(dur)
    for k in range(grains):
        at = (k * 0.6180339 + seed * 0.37) % 1.0 * max(0.01, dur - soft * 4)
        w = soft * (1.0 + 2.0 * ((k * 0.7548 + seed) % 1.0))
        place(out, band(noise(w * 2), lo * (0.8 + 0.5 * ((k * 0.31) % 1.0)), hi) * np.hanning(_n(w * 2)), at, 0.4 + 0.6 * ((k * 0.417) % 1.0))
    return out * env(len(out), 0.02, min(0.2, dur * 0.4))


# ---------------------------------------------------------------- coming and going
x = _rustle(1.25, 250, 2600, 26, 0.09)
place(x, _creak(0.5, 42, 26, [(310, 1.0, 0.02), (720, 0.5, 0.012), (1500, 0.2, 0.006)], 0.2, 1), 0.35, 0.35)
place(x, glide(120, 62, 0.8, 0.8) * env(_n(0.8), 0.3, 0.45), 0.3, 0.22)
save('bed_crawl', x, 0.6)
x = _rustle(1.7, 180, 1700, 34, 0.12, 2)
place(x, _creak(0.9, 24, 34, [(190, 1.0, 0.03), (430, 0.6, 0.02), (1100, 0.2, 0.008)], 0.3, 3), 0.3, 0.5)
place(x, voice(205, 0.7, [(420, 160, 1.0), (1100, 260, 0.25)], 0.03) * env(_n(0.7), 0.25, 0.4), 0.55, 0.16)
save('bed_stir', _room(x, 1.2, 0.35), 0.6)
# morning: the air opens, two birds far off, and the first four notes of the lullaby, an octave up
buf = _buf(5.2)
for k, n in enumerate(('A3', 'E4', 'A4', 'C#5', 'E5')):
    x = t(4.6)
    place(buf, np.sin(2 * math.pi * hz(n) * x + 0.4 * np.sin(2 * math.pi * 0.3 * x + k)) * env(len(x), 1.6 + k * 0.15, 2.2), 0.0, 0.20 / (1 + k * 0.25))
place(buf, band(noise(4.0), 900, 5200) * env(_n(4.0), 1.8, 2.0), 0.0, 0.05)
for at, f in ((1.0, 3300), (1.16, 3700), (1.3, 3400), (2.5, 2900), (2.62, 3250), (2.74, 2900), (2.86, 3400), (3.7, 3500), (3.84, 3900)):
    place(buf, glide(f, f * 1.12, 0.08, 1.0) * np.hanning(_n(0.08)), at, 0.055)
for k, n in enumerate(('E6', 'G6', 'E6', 'D6')):
    place(buf, bell(hz(n), 1.8, 0.7, 0.5), 1.4 + k * 0.42, 0.13)
save('bed_dawn', buf, 0.6)
x = _buf(1.4)
place(x, _struck([(1900, 1.0, 0.006), (3100, 0.7, 0.004), (900, 0.5, 0.012)], 0.08, 0.8), 0.0, 1.0)
place(x, _struck([(1500, 1.0, 0.007), (2600, 0.7, 0.004)], 0.08, 0.6), 0.05, 0.5)
hum = np.sin(2 * math.pi * 100 * t(1.25)) + 0.5 * np.sin(2 * math.pi * 200 * t(1.25)) + 0.25 * np.sin(2 * math.pi * 300 * t(1.25))
place(x, hum * env(_n(1.25), 0.08, 0.8), 0.12, 0.10)
save('bed_lamp_on', _room(x, 1.0, 0.3), 0.7)


def _cry():
    """Three sobs and the breath between them. The voice slides up into each and breaks on its way down."""
    out = _buf(4.6)
    at = 0.0
    for dur, f0, f1, g in ((1.15, 330, 455, 0.9), (0.95, 350, 480, 1.0), (1.5, 340, 440, 0.85)):
        x = t(dur)
        p = x / dur
        f = f0 + (f1 - f0) * np.sin(np.pi * np.minimum(1.0, p * 1.15)) ** 0.8
        f = f * (1 + 0.022 * np.sin(2 * math.pi * 6.1 * x) + 0.05 * np.sin(2 * math.pi * 11 * x) * (p > 0.72))
        ph = np.cumsum(f) / SR
        buzz = 2 * (ph % 1.0) - 1.0
        s = sum(k * band(buzz, max(fc - bw, 60), fc + bw) for fc, bw, k in ((900, 260, 1.0), (1500, 300, 0.7), (2900, 420, 0.28), (420, 150, 0.4)))
        s += band(noise(dur), 1800, 5200) * 0.06
        place(out, s * env(len(x), 0.09, 0.32), at, g)
        # the breath drawn in, in catches
        for k in range(3):
            place(out, band(noise(0.09), 700, 3600) * np.hanning(_n(0.09)), at + dur + 0.04 + k * 0.10, 0.20 + 0.05 * k)
        at += dur + 0.42
    return out


save('bed_child_cries', _room(_cry(), 1.8, 0.45, 150, 2800, 0.4), 0.85)

# ---------------------------------------------------------------- the house: a door as high as a tower, a floor that somebody walks on
LATCH = [(1300, 1.0, 0.010), (2250, 0.6, 0.007), (640, 0.6, 0.018)]
HINGE = [(520, 1.0, 0.020), (1130, 0.6, 0.012), (1980, 0.35, 0.008), (3100, 0.12, 0.005)]
x = _buf(2.4)
place(x, _struck(LATCH, 0.2, 0.6), 0.0, 0.7)
place(x, _struck([(150, 1.0, 0.05), (90, 0.8, 0.07)], 0.4, 0.1, 100, 800), 0.03, 0.5)
place(x, _creak(1.5, 30, 62, HINGE, 0.25, 1), 0.35, 0.5)
save('bed_door_opens', _room(x, 1.6, 0.5, 90, 2400, 0.35), 0.7)
x = _creak(2.2, 46, 21, HINGE, 0.35, 4)
save('bed_door_creaks', _room(x, 1.6, 0.5, 90, 2400, 0.35), 0.6)
x = _buf(1.6)
place(x, _creak(0.5, 34, 58, HINGE, 0.2, 2), 0.0, 0.35)
place(x, glide(105, 44, 0.5, 0.5) * decay(_n(0.5), 0.09), 0.55, 1.2)
place(x, band(noise(0.25), 90, 1100) * decay(_n(0.25), 0.03), 0.55, 0.9)
place(x, _struck(LATCH, 0.2, 0.7), 0.66, 0.6)
save('bed_door_shuts', _room(x, 1.9, 0.6, 70, 1800, 0.42), 0.8)
for i in range(2):
    x = band(noise(1.55), 170, 1000 + i * 120) * np.interp(t(1.55), [0, 0.95, 1.25, 1.55], [0, 1, 0.6, 0]) ** 1.4
    x += band(noise(1.55), 1400, 3000) * np.interp(t(1.55), [0, 1.0, 1.4, 1.55], [0, 1, 0.3, 0]) ** 2 * 0.10
    save(f'bed_breath_in{i + 1}', _room(x, 1.0, 0.25, 90, 1500), 0.5)
    x = band(noise(1.9), 110, 720 - i * 60) * np.interp(t(1.9), [0, 0.22, 0.6, 1.9], [0, 1, 0.8, 0]) ** 1.3
    x += band(noise(1.9), 900, 2200) * np.interp(t(1.9), [0, 0.2, 0.5, 1.9], [0, 1, 0.5, 0]) ** 2 * 0.12
    save(f'bed_breath_out{i + 1}', _room(x, 1.0, 0.25, 90, 1500), 0.5)
x = band(noise(2.6), 120, 850) * np.interp(t(2.6), [0, 0.18, 0.7, 2.6], [0, 1, 0.7, 0]) ** 1.2
x += voice(185, 2.6, [(480, 160, 1.0), (980, 240, 0.35)], 0.02) * np.interp(t(2.6), [0, 0.25, 0.9, 1.6, 2.6], [0, 0.22, 0.12, 0, 0])
save('bed_sigh', _room(x, 1.2, 0.3, 90, 1500), 0.55)
for i in range(2):
    x = _buf(1.5)
    place(x, glide(82, 46, 0.35, 0.6) * decay(_n(0.35), 0.07), 0.0, 0.9)
    place(x, _creak(0.75 - i * 0.2, 28 + i * 16, 44 - i * 14, [(260, 1.0, 0.03), (610, 0.6, 0.016), (1370, 0.25, 0.008)], 0.3, 6 + i), 0.12, 0.55)
    place(x, glide(78, 44, 0.3, 0.6) * decay(_n(0.3), 0.06), 0.95, 0.5)
    save(f'bed_floorboard{i + 1}', band(_room(x, 1.4, 0.55, 70, 1300, 0.3), 40, 1500), 0.7)


def _car():
    """It comes from one side, is loudest, and goes, and its voice falls as it passes."""
    dur = 6.0
    x = t(dur)
    near = np.exp(-((x - 2.7) / 1.15) ** 2)
    pitch = 1.0 - 0.075 * np.tanh((x - 2.7) * 1.8)
    out = band(noise(dur), 70, 900) * near * 0.9
    out += band(noise(dur), 900, 3800) * near ** 2 * 0.22
    for k, (f, g) in enumerate(((58, 0.8), (87, 0.45), (116, 0.5), (174, 0.25), (232, 0.12))):
        out += np.sin(2 * math.pi * np.cumsum(f * pitch) / SR + k) * near ** 0.7 * g * 0.45
    return band(out, 40, 1500) + band(out, 1500, 4000) * 0.2


save('bed_car', _car() * env(_n(6.0), 0.4, 0.8), 0.7)
for i, f in enumerate((1750, 1420)):
    x = _struck([(f, 1.0, 0.012), (f * 1.62, 0.5, 0.007), (f * 0.52, 0.45, 0.02)], 0.18, 0.5)
    save(f'bed_clock{i + 1}', x, 0.45)


def _seam(x, sec):
    """Folds the end into the beginning, so that it goes round without a seam."""
    f = _n(sec)
    out = x.copy()
    out[:f] = out[:f] * np.linspace(0, 1, f) ** 0.5 + out[-f:] * np.linspace(1, 0, f) ** 0.5
    return out[:-f]


def _evening():
    """What comes through a door that stands ajar: two people talking low, a cup, a tap; no word of it can be made out."""
    dur = 18.0
    out = band(noise(dur), 90, 420) * 0.05
    r = np.random.default_rng(7)
    for who, (f0, at, end) in enumerate(((112, 0.6, 5.2), (196, 5.8, 9.4), (112, 10.0, 12.2), (196, 12.6, 16.4))):
        while at < end:
            d = 0.11 + 0.13 * r.random()
            f = f0 * (0.92 + 0.22 * r.random())
            s = voice(f, d, [(430 + 260 * r.random(), 130, 1.0), (1000 + 500 * r.random(), 200, 0.35)], 0.02)
            place(out, s * np.hanning(len(s)), at, 0.55 + 0.35 * r.random())
            at += d * (0.85 + 0.3 * r.random()) + (0.35 if r.random() < 0.13 else 0.0)
    out = band(out, 70, 620)
    for at, f in ((3.4, 2100), (3.62, 2350), (11.3, 1900), (14.9, 2500)):
        place(out, bell(f, 0.5, 0.5, 0.05), at, 0.035)
    place(out, band(noise(2.6), 500, 2600) * env(_n(2.6), 0.25, 0.3), 7.9, 0.018)
    return _seam(out, 1.5)


save('bed_air_evening', _evening(), 0.4)


def _night():
    """A hum so low that one is not certain of it, the refrigerator behind three walls, and a ticking in the wood."""
    dur = 18.0
    x = t(dur)
    out = band(noise(dur), 35, 170) * (0.55 + 0.45 * np.sin(2 * math.pi * x * 2 / 16.5)) * 0.9
    out += np.sin(2 * math.pi * 49 * x + 0.8 * np.sin(2 * math.pi * x / 16.5 * 3)) * 0.12 + np.sin(2 * math.pi * 73.8 * x) * 0.05 * (0.5 + 0.5 * np.sin(2 * math.pi * x / 16.5))
    out += band(noise(dur), 2500, 7000) * 0.006 * (0.5 + 0.5 * np.sin(2 * math.pi * x * 5 / 16.5)) ** 2
    for at, f in ((2.1, 640), (6.7, 820), (6.95, 700), (12.4, 560), (15.1, 900)):
        place(out, _struck([(f, 1.0, 0.012), (f * 2.3, 0.4, 0.006)], 0.12, 0.2), at, 0.10)
    return _seam(out, 1.5)


save('bed_air_night', _night(), 0.5)


def _box(sour):
    """The lullaby on a comb of steel with a hand's breadth of teeth. When the child is afraid the spring runs unevenly and two teeth are bent."""
    beat = 0.60
    buf = _buf(23.6)
    at = 0.15
    for i, (n, b) in enumerate(TUNE):
        f = hz(n) * 2
        if sour:
            f *= 2 ** ((-0.55 if n[0] == 'E' else 0.35 if n[0] == 'D' else -0.08) / 12)
            place(buf, bell(f * 1.013, 1.6, 1.4, 0.22), at + 0.01, 0.16)
        place(buf, bell(f, 1.9, bright=1.5, half=0.26), at, 0.5)
        place(buf, bell(f / 2, 1.6, bright=0.3, half=0.4), at, 0.16)
        place(buf, _struck([(2600, 1.0, 0.004)], 0.03, 0.5, 2500, 9000), at - 0.012, 0.05)
        at += b * beat * (1.0 + (0.16 * math.sin(i * 1.9) if sour else 0.0))
    at = 0.15
    for n in BASS:
        place(buf, bell(hz(n) * 2, 2.2, bright=0.6, half=0.5), at, 0.15)
        at += 3 * beat
    # the works: a wheel that ticks under it all
    for k in range(int(22.5 / 0.15)):
        place(buf, _struck([(1900 + 200 * (k % 2), 1.0, 0.004)], 0.02, 0.2), 0.1 + k * 0.15, 0.012)
    return buf * env(len(buf), 0.01, 1.0)


save('bed_lullaby', _box(False), 0.6)
save('bed_lullaby_sour', _box(True), 0.6)


def _ratchet(n, gap, f, dur, rise=0.0):
    out = _buf(dur)
    for k in range(n):
        place(out, _struck([(f * (1 + rise * k / n), 1.0, 0.008), (f * 1.9, 0.5, 0.005), (f * 0.5, 0.5, 0.014)], 0.08, 0.6), k * gap * (1.0 + 0.12 * math.sin(k * 2.1)), 0.6 + 0.4 * ((k * 0.37) % 1.0))
    return out


save('bed_wind_up', _ratchet(7, 0.052, 1500, 0.55, 0.25), 0.55)

# ---------------------------------------------------------------- small things
x = _buf(0.3)
place(x, glide(520, 980, 0.07, 0.7) * decay(_n(0.07), 0.02), 0.0, 0.8)
place(x, band(noise(0.05), 1500, 6000) * decay(_n(0.05), 0.012), 0.0, 0.3)
save('bed_pick', x, 0.45)
x = _struck([(210, 1.0, 0.03), (430, 0.6, 0.018), (980, 0.25, 0.008)], 0.25, 0.4, 500, 4000)
save('bed_put', x, 0.5)
x = _buf(0.55)
place(x, band(noise(0.05), 2000, 7000) * decay(_n(0.05), 0.010), 0.0, 0.5)
place(x, glide(700, 1500, 0.28, 1.2) * env(_n(0.28), 0.05, 0.1) * 0.25 + band(noise(0.28), 2200, 8000) * env(_n(0.28), 0.12, 0.06), 0.06, 0.6)
place(x, _struck([(900, 1.0, 0.01)], 0.06, 0.4), 0.36, 0.35)
save('bed_mend', x, 0.45)
x = _buf(1.6)
place(x, _ratchet(3, 0.05, 1700, 0.3), 0.0, 0.5)
for k, n in enumerate(('C6', 'E6', 'G6', 'C7')):
    place(x, bell(hz(n), 1.1, 1.0, 0.25), 0.16 + k * 0.085, 0.45)
save('bed_mended', x, 0.55)
for i in range(2):
    x = _buf(0.2)
    place(x, _struck([(1150 + 130 * i, 1.0, 0.008), (2700, 0.7, 0.005), (4300, 0.3, 0.003), (520, 0.5, 0.012)], 0.12, 0.8, 1500, 8000), 0.0, 0.55)
    place(x, _struck([(1500 + 160 * i, 1.0, 0.007), (3300, 0.7, 0.004), (690, 0.5, 0.012)], 0.12, 0.8, 1500, 8000), 0.028, 1.0)
    save(f'bed_brick_on{i + 1}', x, 0.55)
    x = _buf(0.22)
    place(x, _struck([(1700 + 150 * i, 1.0, 0.007), (3600, 0.6, 0.004)], 0.1, 0.7, 1800, 9000), 0.0, 1.0)
    place(x, glide(380, 900, 0.05, 0.8) * decay(_n(0.05), 0.014), 0.012, 0.55)
    save(f'bed_brick_off{i + 1}', x, 0.5)
for i, f in enumerate((1250, 1380, 1120)):
    x = _struck([(f, 1.0, 0.012), (f * 1.83, 0.6, 0.008), (f * 2.9, 0.25, 0.004), (f * 0.45, 0.4, 0.02)], 0.2, 0.7, 1200, 7000)
    save(f'bed_domino{i + 1}', x, 0.55)
for i in range(2):
    x = _rustle(0.5 + i * 0.15, 1800, 11000, 26 + i * 8, 0.012, i)
    place(x, band(noise(0.05), 900, 5000) * decay(_n(0.05), 0.010), 0.02, 0.5)
    save(f'bed_paper{i + 1}', x, 0.45)
    x = _rustle(0.75 + i * 0.2, 260, 2800, 20 + i * 6, 0.055, 3 + i)
    place(x, glide(160, 80, 0.3) * env(_n(0.3), 0.05, 0.22), 0.05, 0.15)
    save(f'bed_cloth{i + 1}', x, 0.5)
x = _buf(1.5)
place(x, _rustle(0.5, 300, 3200, 18, 0.05, 5), 0.0, 0.8)
for k, n in enumerate(('G5', 'C6', 'E6')):
    place(x, bell(hz(n), 1.0, 0.8, 0.22), 0.32 + k * 0.07, 0.32)
save('bed_bundle', x, 0.5)
x = _buf(2.4)
place(x, _rustle(0.8, 1500, 9000, 44, 0.014, 6), 0.0, 0.7)
for k, (n, at) in enumerate((('E5', 0.55), ('G5', 0.68), ('C6', 0.81), ('E6', 0.94), ('G6', 1.15))):
    place(x, bell(hz(n), 1.4, 0.9, 0.32), at, 0.36)
save('bed_gift', x, 0.55)
x = _buf(2.8)
for n, at, g in (('C5', 0.0, 0.5), ('E5', 0.13, 0.5), ('G5', 0.26, 0.5), ('C6', 0.42, 0.6), ('E6', 0.42, 0.35), ('G6', 0.72, 0.45), ('C7', 0.86, 0.4)):
    place(x, bell(hz(n), 2.0, 1.0, 0.45), at, g)
place(x, band(noise(1.2), 4000, 11000) * env(_n(1.2), 0.1, 1.0), 0.42, 0.05)
save('bed_badge', x, 0.6)

# ---------------------------------------------------------------- toys
x = _buf(0.2)
place(x, _struck([(1400, 1.0, 0.005), (2900, 0.8, 0.004), (4700, 0.3, 0.002)], 0.06, 0.9), 0.0, 0.7)
place(x, _struck([(2100, 1.0, 0.005), (3500, 0.7, 0.003)], 0.06, 0.8), 0.035, 1.0)
save('bed_torch_on', x, 0.5)
x = _buf(0.2)
place(x, _struck([(1900, 1.0, 0.005), (3200, 0.7, 0.003)], 0.06, 0.8), 0.0, 0.9)
place(x, _struck([(1050, 1.0, 0.007), (2300, 0.6, 0.004)], 0.06, 0.7), 0.035, 0.8)
save('bed_torch_off', x, 0.5)
x = t(0.55)
gate = (np.sin(2 * math.pi * 13 * x) + 0.6 * np.sin(2 * math.pi * 31 * x) > 0.25).astype(float)
gate = np.convolve(gate, np.ones(_n(0.003)) / _n(0.003), 'same')
x = (np.sign(np.sin(2 * math.pi * 120 * x)) * 0.35 + band(noise(0.55), 1500, 6000) * 0.6) * gate * env(_n(0.55), 0.01, 0.3)
save('bed_torch_dying', band(x, 300, 6000), 0.35)
x = t(0.85)
spin = 230 + 260 * np.sin(np.pi * x / 0.85)
x = np.sin(2 * math.pi * np.cumsum(spin) / SR) * 0.35 + band(noise(0.85), 700, 4200) * (0.55 + 0.45 * np.sin(2 * math.pi * np.cumsum(spin / 9) / SR))
x = x * np.interp(t(0.85), [0, 0.08, 0.4, 0.75, 0.85], [0, 0.8, 0.55, 0.9, 0])
place(x, _struck([(620, 1.0, 0.015), (1400, 0.5, 0.008)], 0.08, 0.4), 0.76, 0.6)
save('bed_yoyo', x, 0.45)
x = _creak(0.42, 60, 130, [(480, 1.0, 0.010), (900, 0.6, 0.007)], 0.15, 2) * 0.8 + 0
place(x, glide(170, 330, 0.42, 1.0) * env(_n(0.42), 0.1, 0.12), 0.0, 0.25)
save('bed_sling_pull', x, 0.4)
x = _buf(0.45)
place(x, band(noise(0.03), 900, 7000) * decay(_n(0.03), 0.006), 0.0, 1.0)
place(x, glide(620, 170, 0.16, 0.5) * decay(_n(0.16), 0.035), 0.0, 0.8)
place(x, band(noise(0.25), 900, 5000) * env(_n(0.25), 0.02, 0.22), 0.02, 0.25)
save('bed_sling_shot', x, 0.6)
for i, f in enumerate((2350, 2700, 2050)):
    x = _struck([(f, 1.0, 0.020), (f * 1.52, 0.6, 0.014), (f * 2.41, 0.35, 0.008), (f * 0.31, 0.25, 0.012)], 0.25, 0.7, 2500, 10000)
    if i == 2:
        place(x, _struck([(f * 1.1, 1.0, 0.014), (f * 1.7, 0.5, 0.01)], 0.15, 0.5, 2500, 10000), 0.075, 0.35)
    save(f'bed_marble{i + 1}', x, 0.5)
for i in range(2):
    x = band(noise(0.20), 1300 + 200 * i, 7500) * env(_n(0.20), 0.015, 0.16) * 0.8
    place(x, glide(900 + 150 * i, 480, 0.09, 0.7) * decay(_n(0.09), 0.03), 0.0, 0.3)
    save(f'bed_squirt{i + 1}', x, 0.4)
x = blips([(700 + (k * 370) % 900, 1200 + (k * 530) % 1100) for k in range(6)], 0.035, 0.06)[:_n(0.45)]
place(x, band(noise(0.3), 1200, 6500) * decay(_n(0.3), 0.05), 0.0, 0.7)
save('bed_splash', x, 0.4)
x = t(0.95)
wob = 1.0 + 0.02 * np.sin(2 * math.pi * 7 * x)
x = np.sin(2 * math.pi * np.cumsum(196 * wob) / SR) + 0.6 * np.sin(2 * math.pi * np.cumsum(294.5 * wob) / SR) + 0.35 * np.sin(2 * math.pi * np.cumsum(392.7 * wob) / SR) + 0.12 * np.sin(2 * math.pi * np.cumsum(589 * wob) / SR)
save('bed_top_spin', x * env(len(x), 0.25, 0.35) * (0.8 + 0.2 * np.sin(2 * math.pi * 13 * t(0.95))), 0.4)
x = _buf(1.1)
at = 0.0
for k in range(11):
    place(x, _struck([(780 + 70 * (k % 3), 1.0, 0.018), (1720, 0.5, 0.01), (330, 0.4, 0.02)], 0.15, 0.4), at, 0.9 - k * 0.07)
    at += 0.15 * 0.84 ** k
save('bed_top_fall', x, 0.5)
x = band(noise(1.1), 350, 3800) * np.interp(t(1.1), [0, 0.18, 0.45, 1.1], [0, 1, 0.55, 0]) ** 1.2
place(x, _rustle(0.3, 2000, 9000, 14, 0.012, 9), 0.0, 0.7)
save('bed_plane', x, 0.45)
save('bed_car_wind', _ratchet(12, 0.045, 1050, 0.75, 0.35), 0.55)
x = _buf(0.62)
for k in range(28):
    place(x, _struck([(1300 + 260 * (k % 3), 1.0, 0.004), (2900, 0.5, 0.003)], 0.03, 0.4), k * 0.0215, 0.35 + 0.15 * ((k * 0.618) % 1.0))
x += band(np.sign(np.sin(2 * math.pi * 92 * t(0.62))), 90, 700) * 0.18
save('bed_car_go', x * env(len(x), 0.04, 0.12), 0.4)
x = voice(74, 0.95, [(260, 110, 1.0), (620, 170, 0.6), (1500, 320, 0.15)], 0.05) * np.interp(t(0.95), [0, 0.15, 0.5, 0.95], [0, 1, 0.8, 0])
x += band(noise(0.95), 200, 1100) * env(_n(0.95), 0.1, 0.6) * 0.15
save('bed_bear', x, 0.55)
TIN = lambda f, h=0.03: [(f, 1.0, h), (f * 1.47, 0.7, h * 0.8), (f * 2.09, 0.5, h * 0.6), (f * 2.56, 0.35, h * 0.5), (f * 3.9, 0.15, h * 0.3)]
for i, f in enumerate((1180, 1320, 1090)):
    x = _buf(0.24)
    place(x, _struck(TIN(f, 0.014), 0.2, 0.4), 0.0, 0.8)
    place(x, _struck([(240, 1.0, 0.02)], 0.1, 0.1, 300, 2000), 0.0, 0.4)
    save(f'bed_soldier_step{i + 1}', x, 0.4)
for i in range(2):
    x = _buf(0.4)
    place(x, glide(900 + 120 * i, 210, 0.06, 0.5) * decay(_n(0.06), 0.018), 0.0, 1.0)
    place(x, band(noise(0.05), 700, 6000) * decay(_n(0.05), 0.010), 0.0, 0.9)
    place(x, _struck(TIN(1700, 0.02), 0.2, 0.0), 0.02, 0.22)
    save(f'bed_soldier_shot{i + 1}', x, 0.6)
x = _buf(1.0)
for k, (at, f) in enumerate(((0.0, 980), (0.11, 1250), (0.17, 860), (0.29, 1420), (0.36, 1080), (0.47, 1300), (0.52, 1180))):
    place(x, _struck(TIN(f, 0.035), 0.4, 0.5), at, 0.9 - k * 0.09)
save('bed_soldier_down', x, 0.6)


def _horn(notes):
    """A horn of tin, as long as a finger: thin, a little flat, and very much in earnest."""
    out = _buf(sum(d for _, d in notes) + 0.25)
    at = 0.0
    for n, d in notes:
        x = t(d)
        f = hz(n) * (1 + 0.012 * np.exp(-x * 26)) * (1 + 0.004 * np.sin(2 * math.pi * 6 * x))
        ph = np.cumsum(f) / SR
        s = sum(g * np.sin(2 * math.pi * k * ph) for k, g in ((1, 0.5), (2, 0.8), (3, 1.0), (4, 0.7), (5, 0.55), (6, 0.35), (7, 0.25), (9, 0.12)))
        place(out, s * env(len(x), 0.012, 0.05), at, 0.6)
        at += d
    return band(out, 500, 5200)


save('bed_captain', _horn([('G4', 0.10), ('G4', 0.10), ('C5', 0.16), ('E5', 0.30)]), 0.4)
x = _buf(0.86)
for at, g in ((0.0, 1.0), (0.10, 0.75), (0.43, 0.9), (0.53, 0.7)):
    place(x, _struck([(410, 1.0, 0.022), (930, 0.6, 0.014), (2100, 0.35, 0.007)], 0.12, 0.6, 700, 6000), at, g)
x += band(noise(0.86), 300, 1600) * (0.5 + 0.5 * np.sin(2 * math.pi * 7.0 * t(0.86))) * 0.12
save('bed_train_go', x * env(len(x), 0.005, 0.06), 0.45)
x = t(1.25)
wh = sum(np.sin(2 * math.pi * f * (1 - 0.03 * np.exp(-x * 14)) * x + p) * g for f, g, p in ((988, 1.0, 0.0), (1245, 0.8, 1.0), (1480, 0.6, 2.0)))
wh = wh * np.interp(x, [0, 0.04, 0.30, 0.36, 0.42, 1.05, 1.25], [0, 1, 1, 0.12, 1, 0.9, 0]) + band(noise(1.25), 900, 5200) * np.interp(x, [0, 0.04, 0.3, 0.36, 0.42, 1.1, 1.25], [0, 1, 0.8, 0.1, 0.9, 0.7, 0]) * 0.35
save('bed_train_whistle', _room(wh, 0.9, 0.2), 0.55)

# ---------------------------------------------------------------- wax
for i in range(4):
    d = 0.20 + 0.04 * (i % 3)
    x = band(noise(d), 1100 + 160 * i, 5200) * (0.6 + 0.4 * np.sin(2 * math.pi * (46 + 9 * i) * t(d))) * env(_n(d), 0.03, 0.07)
    x += band(noise(d), 350, 900) * env(_n(d), 0.03, 0.08) * 0.35
    save(f'bed_crayon{i + 1}', x, 0.4)
x = _buf(0.5)
for k in range(3):
    place(x, band(noise(0.13), 500, 2600) * np.hanning(_n(0.13)), k * 0.14, 0.7)
    place(x, glide(520, 680, 0.1) * np.hanning(_n(0.1)), k * 0.14 + 0.01, 0.10)
save('bed_rub', x, 0.4)
for i, base in enumerate((520, 610)):
    x = _buf(1.0)
    at = 0.0
    for k in range(5 + i):
        d = 0.095
        y = t(d)
        f = base * (1.22 - 0.07 * k) * (1 + 0.16 * np.sin(np.pi * y / d))
        ph = np.cumsum(f) / SR
        buzz = 2 * (ph % 1.0) - 1.0
        s = band(buzz, 600, 1500) + 0.5 * band(buzz, 2300, 3300) + band(noise(d), 2500, 7000) * 0.10
        place(x, s * np.hanning(len(s)), at, 0.9 - 0.10 * k)
        at += 0.125 - 0.004 * k
    save(f'bed_giggle{i + 1}', x, 0.45)
x = _buf(1.1)
place(x, glide(420, 70, 0.7, 0.55) * env(_n(0.7), 0.02, 0.4), 0.0, 0.7)
place(x, band(noise(0.8), 120, 1500)[::-1] * np.interp(t(0.8), [0, 0.5, 0.62, 0.8], [0, 1, 0.3, 0]) ** 1.5, 0.0, 0.7)
place(x, glide(95, 48, 0.4) * decay(_n(0.4), 0.10), 0.5, 0.8)
save('bed_hole_opens', x, 0.6)
x = _buf(0.9)
place(x, glide(75, 360, 0.45, 1.7) * env(_n(0.45), 0.05, 0.06), 0.0, 0.6)
place(x, band(noise(0.45), 150, 2200) * np.interp(t(0.45), [0, 0.38, 0.45], [0, 1, 0]) ** 1.6, 0.0, 0.6)
place(x, _struck([(190, 1.0, 0.04), (420, 0.5, 0.02)], 0.3, 0.3, 300, 2500), 0.44, 1.0)
save('bed_hole_shuts', x, 0.6)
x = _buf(1.6)
for k in range(4):
    place(x, _rustle(0.16, 1600, 9500, 9, 0.012, k), k * 0.17, 0.75)
    place(x, _struck([(700 + 160 * k, 1.0, 0.01)], 0.06, 0.4), k * 0.17 + 0.10, 0.25)
place(x, glide(330, 880, 0.16, 0.8) * env(_n(0.16), 0.02, 0.08), 0.70, 0.45)
for k, n in enumerate(('G5', 'C6')):
    place(x, bell(hz(n), 0.8, 0.8, 0.2), 0.80 + k * 0.09, 0.32)
save('bed_friend_rises', x, 0.5)
x = _buf(1.2)
place(x, blips([(620 - k * 55, 420 - k * 38) for k in range(7)], 0.085, 0.10)[:_n(0.95)], 0.0, 0.8)
place(x, band(noise(0.9), 400, 3600) * env(_n(0.9), 0.02, 0.8), 0.0, 0.35)
place(x, glide(520, 210, 0.7, 0.8) * env(_n(0.7), 0.05, 0.5), 0.1, 0.22)
save('bed_friend_wet', x, 0.5)

# ---------------------------------------------------------------- what gets up in the dark: each to be known by its voice
for i in range(3):
    x = _buf(0.3)
    place(x, band(noise(0.16), 220 + 40 * i, 1500) * env(_n(0.16), 0.012, 0.14) ** 1.5, 0.0, 1.0)
    place(x, glide(190 + 30 * i, 110, 0.10) * decay(_n(0.10), 0.03), 0.0, 0.45)
    save(f'bed_dust_hop{i + 1}', x, 0.4)
for i in range(2):
    # it sneezes: a breath, and out with it
    x = _buf(0.5)
    place(x, band(noise(0.14), 900, 4200)[::-1] * np.linspace(0, 1, _n(0.14)) ** 2, 0.0, 0.35)
    place(x, voice(520 + 90 * i, 0.07, [(1300, 350, 1.0), (2700, 500, 0.5)], 0.0) * env(_n(0.07), 0.005, 0.05), 0.14, 0.6)
    place(x, band(noise(0.22), 1700, 9000) * env(_n(0.22), 0.004, 0.2) ** 2, 0.17, 0.9)
    save(f'bed_dust_hurt{i + 1}', x, 0.5)
x = band(noise(0.75), 260, 4200) * env(_n(0.75), 0.006, 0.7) ** 2.4
for k in range(5):
    place(x, glide(760 - k * 90, 620 - k * 90, 0.06) * np.hanning(_n(0.06)), 0.05 + k * 0.075, 0.18)
save('bed_dust_gone', x, 0.55)
x = _buf(0.6)
place(x, glide(150, 330, 0.18, 1.2) * env(_n(0.18), 0.03, 0.08), 0.0, 0.7)
place(x, glide(330, 120, 0.22, 0.7) * env(_n(0.22), 0.01, 0.18), 0.16, 0.9)
place(x, band(noise(0.35), 200, 1300) * env(_n(0.35), 0.05, 0.25), 0.05, 0.4)
save('bed_dust_merge', x, 0.5)
for i in range(2):
    x = band(noise(0.8), 300, 1900) * (0.45 + 0.55 * np.abs(np.sin(2 * math.pi * (3.1 + 0.6 * i) * t(0.8)))) * env(_n(0.8), 0.18, 0.3)
    x += band(noise(0.8), 3000, 6000) * env(_n(0.8), 0.2, 0.3) * 0.08 * (0.5 + 0.5 * np.sin(2 * math.pi * 24 * t(0.8)))
    save(f'bed_sock_slide{i + 1}', x, 0.4)
x = _buf(0.55)
place(x, band(noise(0.09), 1500, 6500)[::-1] * np.linspace(0, 1, _n(0.09)), 0.0, 0.5)
place(x, _struck([(330, 1.0, 0.03), (690, 0.6, 0.016)], 0.2, 0.5, 300, 3000), 0.09, 1.0)
place(x, _rustle(0.3, 300, 2600, 12, 0.03, 4), 0.12, 0.7)
save('bed_sock_bite', x, 0.6)
x = _buf(2.8)
y = t(1.35)
f = 210 + 150 * np.sin(np.pi * np.minimum(1.0, y / 1.2)) ** 1.2 - 60 * y
ph = np.cumsum(f) / SR
buzz = 2 * (ph % 1.0) - 1.0
place(x, (band(buzz, 260, 900) + 0.3 * band(buzz, 1000, 1700) + band(noise(1.35), 500, 2600) * 0.12) * np.interp(y, [0, 0.3, 0.8, 1.35], [0, 0.8, 1, 0]), 0.0, 0.7)
for k, n in enumerate(('E5', 'D5', 'C5')):
    place(x, bell(hz(n), 1.3, 0.6, 0.4), 1.25 + k * 0.34, 0.32)
save('bed_sock_sleep', x, 0.55)
x = _buf(0.7)
for k, (f0, f1) in enumerate(((560, 420), (500, 350))):
    y = t(0.22)
    ph = np.cumsum(np.linspace(f0, f1, len(y)) * (1 + 0.03 * np.sin(2 * math.pi * 17 * y))) / SR
    buzz = 2 * (ph % 1.0) - 1.0
    place(x, (band(buzz, 420, 1200) + 0.25 * band(buzz, 1700, 2600)) * env(len(y), 0.03, 0.12), k * 0.26, 0.8 - 0.2 * k)
save('bed_sock_hurt', x, 0.5)


def _spring(f0, f1, dur, wob=17):
    """A spring that has slipped off its hook."""
    x = t(dur)
    f = np.linspace(f0, f1, len(x)) * (1 + 0.20 * np.sin(2 * math.pi * wob * x) * np.exp(-x * 3))
    ph = np.cumsum(f) / SR
    return (np.sin(2 * math.pi * ph) + 0.5 * np.sin(4.03 * math.pi * ph) + 0.25 * np.sin(6.1 * math.pi * ph)) * decay(len(x), dur * 0.22)


for i in range(2):
    x = _buf(0.5)
    place(x, _struck(TIN(760 + 90 * i, 0.03), 0.3, 0.6), 0.0, 1.0)
    place(x, _struck([(140, 1.0, 0.05), (290, 0.5, 0.03)], 0.2, 0.1, 100, 900), 0.0, 0.9)
    place(x, _spring(310 + 60 * i, 260, 0.35, 21), 0.09, 0.28)
    save(f'bed_broken_step{i + 1}', x, 0.5)
x = _buf(0.6)
place(x, band(noise(0.13), 1800, 9000) * np.interp(t(0.13), [0, 0.09, 0.13], [0, 1, 0]), 0.0, 0.7)
place(x, _struck(TIN(1650, 0.06), 0.4, 0.8), 0.10, 0.9)
place(x, _spring(420, 380, 0.3, 26), 0.10, 0.2)
save('bed_broken_stab', x, 0.55)
x = _buf(1.5)
place(x, _spring(180, 720, 0.5, 11), 0.0, 0.7)
for k, (at, f) in enumerate(((0.10, 820), (0.22, 1130), (0.30, 700), (0.45, 1280), (0.55, 930), (0.71, 1190), (0.80, 1040), (0.98, 1330))):
    place(x, _struck(TIN(f, 0.05), 0.5, 0.6), at, 0.95 - k * 0.09)
place(x, _spring(640, 420, 0.5, 15), 0.6, 0.22)
save('bed_broken_falls', x, 0.65)
for i in range(3):
    d = 1.1 + 0.2 * i
    x = _buf(d + 0.2)
    for k in range(4 + i):
        # twigs on a pane: thin, dry, each on its own way down
        w = 0.24 + 0.10 * ((k * 0.618 + i * 0.3) % 1.0)
        s = _creak(w, 85 + 22 * ((k * 3 + i) % 4), 60, [(2300 + 420 * ((k + i) % 3), 1.0, 0.006), (3700, 0.5, 0.004), (5200, 0.2, 0.003)], 0.3, k + i)
        place(x, s, (k * 0.23) % max(0.1, d - w), 0.7)
    place(x, _struck([(1150, 1.0, 0.03), (2500, 0.4, 0.015)], 0.2, 0.3), 0.05, 0.35)
    save(f'bed_branch_scratch{i + 1}', _room(x, 0.9, 0.3, 400, 4000, 0.18), 0.5)
x = _buf(1.3)
place(x, band(noise(0.5), 120, 1500)[::-1] * np.linspace(0, 1, _n(0.5)) ** 2.2, 0.0, 0.9)
place(x, glide(150, 46, 0.6, 0.5) * decay(_n(0.6), 0.12), 0.48, 1.1)
place(x, _creak(0.6, 70, 30, [(420, 1.0, 0.018), (980, 0.5, 0.01), (2100, 0.2, 0.006)], 0.3, 5), 0.46, 0.55)
save('bed_branch_grab', x, 0.7)
x = band(noise(0.85), 2200, 10000) * np.interp(t(0.85), [0, 0.05, 0.3, 0.85], [0, 1, 0.5, 0]) * (0.75 + 0.25 * np.sin(2 * math.pi * 37 * t(0.85)))
place(x, _creak(0.5, 95, 50, [(1500, 1.0, 0.007), (2900, 0.4, 0.004)], 0.4, 8), 0.05, 0.5)
place(x, glide(340, 150, 0.6, 0.7) * env(_n(0.6), 0.02, 0.5), 0.0, 0.18)
save('bed_branch_burns', x, 0.5)

decay = _bed_rest        # (the parts of other chapters have the common one again)

if __name__ == '__main__':
    print('sounds of the chapter:', len(MADE))
