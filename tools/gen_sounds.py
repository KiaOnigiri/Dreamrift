#!/usr/bin/env python3
"""Makes every sound of the mod from nothing but arithmetic: bells, breath, hum and noise, written as ogg files."""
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
save('lullaby', lullaby(False), 0.7)
save('lullaby_broken', lullaby(True), 0.7)

# ---------------------------------------------------------------- the air of a dream, made to loop
def ambient():
    dur, fade = 16.0, 3.0
    x = t(dur + fade)
    out = np.zeros_like(x)
    for f, g, lfo, ph in [(hz('D3'), 0.5, 0.11, 0.0), (hz('A3'), 0.4, 0.07, 1.0), (hz('E4'), 0.26, 0.13, 2.1), (hz('F#4'), 0.2, 0.05, 0.7), (hz('A4'), 0.12, 0.09, 4.0)]:
        out += g * np.sin(2 * math.pi * f * x + 0.6 * np.sin(2 * math.pi * 0.21 * x + ph)) * (0.6 + 0.4 * np.sin(2 * math.pi * lfo * x + ph))
    breath = band(noise(dur + fade), 300, 1400) * (0.5 + 0.5 * np.sin(2 * math.pi * 0.09 * x)) * 0.12
    out += breath
    for k in range(7):                                   # far little bells
        place(out, bell(hz(['A5', 'E6', 'D6', 'F#5', 'A6', 'E5', 'B5'][k]), 2.5, 0.6, 0.6), 1.3 + k * 2.3, 0.05)
    n, m = int(SR * dur), int(SR * fade)
    loop = out[:n].copy()
    ramp = np.linspace(0, 1, m)
    loop[:m] = loop[:m] * ramp + out[n:n + m] * (1 - ramp)
    return loop
save('dream_ambient', ambient(), 0.5)

# ---------------------------------------------------------------- sleeping and waking
x = glide(hz('A4'), hz('D3'), 2.4, 0.6) * 0.5 + glide(hz('E5'), hz('A3'), 2.4, 0.7) * 0.3
x += band(noise(2.4), 200, 1800) * np.linspace(1, 0, len(x)) ** 1.5 * 0.5
save('fall_asleep', x * env(len(x), 0.15, 1.6), 0.7)
buf = np.zeros(int(SR * 2.4))
for i, n in enumerate(['A4', 'C#5', 'E5', 'A5']):
    place(buf, bell(hz(n), 2.0, 0.9, 0.45), i * 0.11, 0.6)
place(buf, band(noise(0.7), 600, 3000) * env(int(SR * 0.7), 0.35, 0.3), 0.0, 0.25)
save('wake_up', buf, 0.7)
buf = np.zeros(int(SR * 1.2))
place(buf, band(noise(0.35), 900, 5000) * env(int(SR * 0.35), 0.03, 0.3, 1.2), 0.0, 0.9)
place(buf, glide(140, 50, 0.3) * decay(int(SR * 0.3), 0.06), 0.02, 1.0)
place(buf, bell(hz('A5') * 1.06, 1.0, 1.4, 0.2), 0.03, 0.3)
place(buf, bell(hz('D#5'), 1.0, 1.4, 0.2), 0.03, 0.3)
save('wake_shock', buf, 0.85)
for i, (a, b) in enumerate([('A5', 'E6'), ('C#6', 'E6'), ('E5', 'A5')]):
    buf = np.zeros(int(SR * 0.9))
    place(buf, bell(hz(a), 0.8, 1.0, 0.18), 0.0, 0.7)
    place(buf, bell(hz(b), 0.8, 1.0, 0.22), 0.07, 0.6)
    save(f'collect{i + 1}', buf, 0.6)
x = glide(90, 240, 1.4, 2.0) * 0.6 + glide(1400, 5200, 1.4, 1.5) * 0.1
x += band(noise(1.4), 2000, 9000) * 0.15
save('edge_hum', x * env(len(x), 0.05, 1.0) * (0.7 + 0.3 * np.sin(2 * math.pi * 17 * t(1.4))), 0.75)

# ---------------------------------------------------------------- things in the hand
def blips(freqs, gap, dur=0.12):
    buf = np.zeros(int(SR * (gap * len(freqs) + 0.5)))
    for i, (f0, f1) in enumerate(freqs):
        place(buf, glide(f0, f1, dur) * decay(int(SR * dur), 0.03), i * gap, 0.8)
    return band(buf, 200, 6000)
save('vial_fill', blips([(500 + i * 90, 900 + i * 130) for i in range(7)], 0.07), 0.6)
save('vial_pour', blips([(1500 - i * 110, 900 - i * 80) for i in range(7)], 0.08), 0.6)
x = band(noise(0.35), 500, 4000) * env(int(SR * 0.35), 0.08, 0.25) * (0.5 + 0.5 * np.linspace(0, 1, int(SR * 0.35)))
save('sand_throw', x, 0.6)
buf = np.zeros(int(SR * 1.1))
place(buf, band(noise(0.9), 250, 2600) * env(int(SR * 0.9), 0.02, 0.85, 1.5), 0.0, 1.0)
place(buf, band(noise(0.5), 5000, 12000) * env(int(SR * 0.5), 0.01, 0.48, 3.0), 0.02, 0.2)
save('sand_burst', buf, 0.7)
buf = np.zeros(int(SR * 2.0))
place(buf, bell(1320, 1.8, 1.3, 0.4), 0.0, 0.8)
place(buf, bell(1320, 1.6, 1.3, 0.4), 0.26, 0.6)
place(buf, bell(1985, 1.6, 1.0, 0.3), 0.0, 0.25)
save('bell_ring', buf, 0.75)
x = t(1.5)
ring = (np.sin(2 * math.pi * 2350 * x) + 0.6 * np.sin(2 * math.pi * 3140 * x) + 0.3 * np.sin(2 * math.pi * 5210 * x))
ring *= (0.55 + 0.45 * np.sign(np.sin(2 * math.pi * 23 * x))) * env(len(x), 0.005, 0.35)
save('alarm_ring', ring + band(noise(1.5), 3000, 9000) * 0.05 * env(len(x), 0.01, 0.3), 0.8)
x = band(noise(0.28), 700, 6000) * env(int(SR * 0.28), 0.1, 0.16)
save('net_swing', x, 0.5)
buf = np.zeros(int(SR * 0.7))
place(buf, band(noise(0.2), 700, 6000) * env(int(SR * 0.2), 0.06, 0.12), 0.0, 0.8)
place(buf, band(noise(0.25), 1500, 8000) * (0.5 + 0.5 * np.sign(np.sin(2 * math.pi * 30 * t(0.25)))) * env(int(SR * 0.25), 0.01, 0.2), 0.12, 0.5)
place(buf, bell(hz('E6'), 0.5, 0.8, 0.12), 0.2, 0.3)
save('net_catch', buf, 0.55)
for i, seed in enumerate([0.0, 0.07]):
    n = int(SR * 0.45)
    x = band(noise(0.45), 1800, 11000)
    shape = np.zeros(n)
    for at, w in [(0.02 + seed, 0.06), (0.12, 0.1), (0.26 + seed, 0.12)]:
        a, b = int(SR * at), int(SR * (at + w))
        shape[a:b] += np.hanning(b - a)
    save(f'page{i + 1}', x * shape, 0.45)
x = t(1.6)
hum = np.sin(2 * math.pi * 147 * x) + 0.5 * np.sin(2 * math.pi * 294 * x + 0.3) + 0.25 * np.sin(2 * math.pi * 441 * x) + 0.12 * np.sin(2 * math.pi * 588 * x)
save('headboard_hum', hum * env(len(x), 0.5, 0.9) * (0.85 + 0.15 * np.sin(2 * math.pi * 3.1 * x)), 0.5)
buf = np.zeros(int(SR * 1.3))
place(buf, glide(180, 70, 0.14) * decay(int(SR * 0.14), 0.03), 0.0, 1.0)
place(buf, band(noise(0.06), 800, 3000) * decay(int(SR * 0.06), 0.01), 0.0, 0.5)
place(buf, band(noise(1.0), 3500, 10000) * env(int(SR * 1.0), 0.2, 0.7), 0.15, 0.25)
save('hourglass_turn', buf, 0.6)

# ---------------------------------------------------------------- creatures
for i, rate in enumerate([27.0, 33.0]):
    x = t(0.45)
    flut = band(noise(0.45), 1200, 7000) * (0.5 + 0.5 * np.sin(2 * math.pi * rate * x)) ** 3 * env(len(x), 0.05, 0.25)
    save(f'moth_flutter{i + 1}', flut, 0.35)
save('moth_hurt', glide(3400, 2100, 0.16, 0.6) * env(int(SR * 0.16), 0.005, 0.12), 0.4)
for i, (f0, f1) in enumerate([(420, 260), (360, 300)]):
    dur = 1.6 + i * 0.3
    x = band(noise(dur), 250, 1500) * env(int(SR * dur), 0.5, 0.9) * 0.9
    x += glide(f0, f1, dur, 0.7) * env(int(SR * dur), 0.4, 1.0) * 0.18
    place(x, bell(hz('E6') if i else hz('A5'), 1.0, 0.5, 0.3), 0.6, 0.08)
    save(f'drowser_ambient{i + 1}', x, 0.5)
x = band(noise(0.4), 200, 1800) * env(int(SR * 0.4), 0.01, 0.35, 1.5) + glide(520, 240, 0.4) * env(int(SR * 0.4), 0.01, 0.3) * 0.4
save('drowser_hurt', x, 0.6)
MUTTER = [(430, 120, 1.0), (1100, 200, 0.5), (2500, 300, 0.2)]
for i, (f0, syll) in enumerate([(92, [0.0, 0.22, 0.4, 0.75, 0.95, 1.3]), (84, [0.0, 0.3, 0.52, 0.7, 1.15])]):
    dur = 1.9
    x = voice(f0, dur, MUTTER, 0.03)
    shape = np.zeros(len(x))
    for at in syll:
        a = int(SR * at)
        w = int(SR * (0.14 + 0.05 * math.sin(at * 9)))
        shape[a:a + w] += np.hanning(w)
    x = x * shape + band(noise(dur), 2000, 6000) * shape * 0.15
    save(f'sleepless_ambient{i + 1}', x, 0.6)
x = voice(120, 0.45, [(600, 200, 1.0), (1500, 400, 0.7), (3000, 600, 0.3)], 0.08) * env(int(SR * 0.45), 0.01, 0.35)
save('sleepless_hurt', x + band(noise(0.45), 1500, 5000) * env(int(SR * 0.45), 0.005, 0.3) * 0.2, 0.7)
dur = 1.8
x = voice(110, dur, [(500, 180, 1.0), (1000, 300, 0.5)], 0.05)
x *= np.interp(t(dur), [0, 0.1, dur], [0, 1, 0]) ** 1.3
x = x * 0.8 + glide(220, 60, dur, 0.5) * env(int(SR * dur), 0.05, 1.5) * 0.3
save('sleepless_death', x, 0.7)
buf = np.zeros(int(SR * 1.3))
for at, f in [(0.0, 880), (0.09, 1320), (0.2, 880), (0.31, 1320)]:
    place(buf, bell(f, 0.5, 2.2, 0.07), at, 0.8)
    place(buf, band(noise(0.03), 2000, 9000), at, 0.3)
place(buf, voice(150, 0.7, [(700, 250, 1.0), (1800, 400, 0.6)], 0.06) * env(int(SR * 0.7), 0.08, 0.4), 0.4, 0.6)
save('sleepless_wake', buf, 0.8)
for i, f in enumerate([70, 58]):
    dur = 2.2
    x = band(noise(dur), 80, 700)[::-1] * env(int(SR * dur), 1.4, 0.3) * 1.0
    x += glide(f * 1.6, f, dur, 0.5) * env(int(SR * dur), 1.2, 0.5) * 0.5
    save(f'shade_ambient{i + 1}', x, 0.6)
x = glide(110, 55, 0.3) * decay(int(SR * 0.3), 0.07) + band(noise(0.3), 1500, 7000) * env(int(SR * 0.3), 0.005, 0.28) * 0.35
save('shade_hurt', x, 0.7)
dur = 1.6
x = band(noise(dur), 400, 9000) * np.linspace(1, 0, int(SR * dur)) ** 2 * 0.8
X = glide(400, 60, dur, 0.4) * env(int(SR * dur), 0.01, 1.4) * 0.4
save('shade_death', x * (0.6 + 0.4 * np.sin(2 * math.pi * 11 * t(dur))) + X, 0.7)

# ---------------------------------------------------------------- the third stage: stations, lulling, nightmares
# the spinning wheel: a soft whirr with a wooden tick on every turn
dur = 1.0
x = band(noise(dur), 300, 1400) * (0.5 + 0.5 * np.sin(2 * math.pi * 9 * t(dur))) * 0.5
for at in (0.05, 0.38, 0.71):
    place(x, band(noise(0.03), 900, 3500) * decay(int(SR * 0.03), 0.008), at, 1.2)
save('wheel_spin', x * env(len(x), 0.05, 0.2), 0.45)
for i, seed in enumerate((0.0, 0.17)):
    dur = 0.9
    buf = np.zeros(int(SR * dur))
    for k in range(7):
        at = (k * 0.127 + seed + 0.03 * math.sin(k * 5 + i)) % (dur - 0.15)
        f = 260 + 190 * ((k * 7 + i * 3) % 5)
        place(buf, glide(f, f * 1.9, 0.07) * decay(int(SR * 0.07), 0.02), at, 0.7)
    save(f'still_bubble{i + 1}', buf + band(noise(dur), 200, 900) * 0.05, 0.45)
buf = np.zeros(int(SR * 1.6))
for at, n in [(0.0, 'A5'), (0.12, 'C6'), (0.24, 'E6')]:
    place(buf, bell(hz(n), 1.2, 1.0, 0.3), at, 0.6)
save('station_done', buf, 0.6)
buf = np.zeros(int(SR * 1.8))
place(buf, glide(900, 420, 0.12) * decay(int(SR * 0.12), 0.03), 0.0, 0.8)
place(buf, glide(1200, 520, 0.1) * decay(int(SR * 0.1), 0.025), 0.16, 0.5)
for at, n in [(0.25, 'E6'), (0.4, 'B6'), (0.6, 'G6')]:
    place(buf, bell(hz(n), 1.1, 1.6, 0.22), at, 0.35)
save('basin_fill', buf, 0.55)

# the music box plays the one lullaby of the mod, thin and high, a comb of steel
def music_box():
    beat = 0.5
    total = 16.0
    buf = np.zeros(int(SR * total))
    at = 0.2
    for n, b in TUNE:
        place(buf, bell(hz(n) * 2, 1.4, bright=2.0, half=0.16), at, 0.5)
        place(buf, band(noise(0.012), 3000, 9000), at, 0.08)
        at += b * beat
        if at > total - 1.5:
            break
    return buf * env(len(buf), 0.01, 0.8)
save('music_box', music_box(), 0.6)
for i, notes in enumerate([('E6', 'A6', 'C7', 'D7', 'G6'), ('D6', 'G6', 'B6', 'E7', 'A6')]):
    buf = np.zeros(int(SR * 3.2))
    for k, n in enumerate(notes):
        place(buf, bell(hz(n), 2.6, bright=1.3, half=0.55), 0.03 + k * 0.17 + 0.05 * math.sin(k * 3 + i), 0.5 - k * 0.05)
    save(f'wind_chimes{i + 1}', buf, 0.6)

# the flute: a breathy pipe that plays the first bar of the lullaby
def flute():
    dur = 3.0
    buf = np.zeros(int(SR * dur))
    at = 0.05
    for n, b in TUNE[:5]:
        d = b * 0.46
        x = t(d)
        f = hz(n) * (1 + 0.006 * np.sin(2 * math.pi * 5.2 * x))
        tone = np.sin(2 * math.pi * np.cumsum(f) / SR) + 0.25 * np.sin(4 * math.pi * np.cumsum(f) / SR)
        breath = band(noise(d), hz(n) * 0.8, hz(n) * 3.0) * 0.25
        place(buf, (tone + breath) * env(len(x), 0.06, 0.12), at, 0.6)
        at += d
    return buf
save('flute', flute(), 0.6)
x = glide(140, 40, 0.9, 0.5) * env(int(SR * 0.9), 0.02, 0.7) + band(noise(0.9), 100, 600)[::-1] * env(int(SR * 0.9), 0.5, 0.1) * 0.6
save('seed_plant', x, 0.6)

# the nightmare: a breath drawn the wrong way, with something speaking under it
DREAD = [(300, 120, 1.0), (760, 200, 0.6), (2300, 500, 0.25)]
for i, f0 in enumerate((52, 44)):
    dur = 2.8
    x = voice(f0, dur, DREAD, 0.06) * np.interp(t(dur), [0, 1.9, 2.4, dur], [0, 1, 0.9, 0]) ** 1.5
    x += band(noise(dur), 150, 1200)[::-1] * env(int(SR * dur), 1.8, 0.4) * 0.5
    x += glide(f0 * 6, f0 * 5.2, dur) * env(int(SR * dur), 1.0, 1.2) * 0.06
    save(f'nightmare_ambient{i + 1}', x, 0.65)
x = voice(70, 0.55, DREAD, 0.1) * env(int(SR * 0.55), 0.01, 0.45) + band(noise(0.55), 800, 5000) * env(int(SR * 0.55), 0.004, 0.4) * 0.3
save('nightmare_hurt', x + glide(300, 90, 0.55, 0.4) * env(int(SR * 0.55), 0.01, 0.4) * 0.3, 0.75)
dur = 2.6
x = voice(60, dur, DREAD, 0.12) * np.linspace(1, 0, int(SR * dur)) ** 1.5
x += band(noise(dur), 300, 8000) * np.linspace(1, 0, int(SR * dur)) ** 2.5 * 0.7
x += glide(500, 30, dur, 0.35) * env(int(SR * dur), 0.01, 2.2) * 0.4
save('nightmare_death', x * (0.7 + 0.3 * np.sin(2 * math.pi * 7 * t(dur))), 0.75)
x = glide(220, 60, 0.28, 0.5) * decay(int(SR * 0.28), 0.06) + band(noise(0.28), 500, 6000) * decay(int(SR * 0.28), 0.03) * 0.8
save('nightmare_strike', x, 0.8)
dur = 0.9
x = band(noise(dur), 200, 5000) * np.interp(t(dur), [0, 0.55, 0.62, dur], [0, 1, 0.5, 0]) ** 2
x += glide(60, 420, dur, 2.0) * np.interp(t(dur), [0, 0.6, dur], [0, 1, 0]) * 0.6
place(x, band(noise(0.2), 100, 1500) * decay(int(SR * 0.2), 0.05), 0.6, 1.0)
save('nightmare_lunge', x, 0.8)
dur = 1.4
x = np.zeros(int(SR * dur))
for k, n in enumerate(('A4', 'E5', 'A5')):
    place(x, bell(hz(n), 1.2, 0.5, 0.4), k * 0.05, 0.4)
x += band(noise(dur), 2500, 9000) * env(int(SR * dur), 0.5, 0.6) * 0.1
save('nightmare_fade', x, 0.5)
# a rule is beaten: the lullaby comes back whole, the last four notes of it, in the open
buf = np.zeros(int(SR * 4.2))
at = 0.0
for n, b in [('C5', 1), ('E5', 1), ('G5', 1), ('C6', 3)]:
    place(buf, bell(hz(n), 3.0, 1.0, 0.6), at, 0.6)
    place(buf, bell(hz(n) / 2, 3.0, 0.4, 0.8), at, 0.25)
    at += b * 0.3
place(buf, band(noise(2.5), 3000, 10000) * env(int(SR * 2.5), 0.3, 2.0) * 0.08, 0.2)
save('nightmare_solved', buf, 0.7)
# the clock of the nightmare of lateness: a big bell with a dull hammer
x = bell(98, 3.2, 1.8, 1.1) + 0.5 * bell(147, 3.2, 1.2, 0.8) + 0.25 * bell(233, 3.2, 1.0, 0.4)
place(x, band(noise(0.05), 80, 800) * decay(int(SR * 0.05), 0.012), 0.0, 1.5)
save('clock_strike', x, 0.8)
# the air of a nightmare, made to loop: a low beat like a heart, wind, and a tone that will not settle
def nightmare_loop():
    dur = 12.0
    n = int(SR * dur)
    x = t(dur)
    out = band(noise(dur), 40, 260) * (0.5 + 0.5 * np.sin(2 * math.pi * x / dur * 2)) * 0.5
    for k in range(10):
        at = k * 1.2
        place(out, glide(58, 38, 0.22) * decay(int(SR * 0.22), 0.06), at, 0.8)
        place(out, glide(52, 34, 0.2) * decay(int(SR * 0.2), 0.05), at + 0.28, 0.55)
    wob = 1 + 0.012 * np.sin(2 * math.pi * x * 3 / dur)
    out += np.sin(2 * math.pi * np.cumsum(hz('A2') * wob) / SR) * 0.12 + np.sin(2 * math.pi * np.cumsum(hz('Bb2') * wob) / SR) * 0.1
    out += band(noise(dur), 1800, 5000) * (0.5 + 0.5 * np.sin(2 * math.pi * x * 5 / dur)) ** 3 * 0.05
    # the two ends are folded into each other so the loop has no seam
    f = int(SR * 1.0)
    out[:f] = out[:f] * np.linspace(0, 1, f) + out[-f:] * np.linspace(1, 0, f)
    return out[:n - f]
save('nightmare_loop', nightmare_loop(), 0.6)


# ---------------------------------------------------------------- the Black Crypt and the Night Terror
# the seal of the crypt: stone dragged over stone, then the door gives
dur = 2.2
x = band(noise(dur), 60, 700) * np.interp(t(dur), [0, 0.2, 1.3, 1.5, dur], [0, 0.9, 0.7, 0.2, 0]) * (0.7 + 0.3 * np.sin(2 * math.pi * 11 * t(dur)))
place(x, glide(70, 32, 0.8) * decay(int(SR * 0.8), 0.16), 1.3, 1.2)
place(x, band(noise(0.5), 300, 3000) * decay(int(SR * 0.5), 0.07), 1.3, 0.6)
place(x, bell(hz('D4'), 1.0, 0.5, 0.4), 1.35, 0.25)
save('seal_open', x, 0.8)
# a light dies: the breath that puts it out, and the hiss after
for i, (f0, f1) in enumerate(((900, 120), (700, 90))):
    dur = 0.7
    x = glide(f0, f1, dur, 0.5) * decay(int(SR * dur), 0.1) * 0.5 + band(noise(dur), 1500, 9000) * np.interp(t(dur), [0, 0.05, 0.25, dur], [0, 1, 0.4, 0]) * 0.6
    x += band(noise(dur), 100, 500) * decay(int(SR * dur), 0.12) * 0.5
    save(f'light_dies{i + 1}', x, 0.65)
TERROR = [(260, 110, 1.0), (640, 180, 0.7), (1900, 420, 0.3), (3100, 600, 0.12)]
# it wakes under the altar: a breath drawn in for a long time, a blow, and the hall ringing
dur = 4.0
x = voice(38, dur, TERROR, 0.05) * np.interp(t(dur), [0, 2.6, 2.9, dur], [0, 1, 0.6, 0]) ** 1.3
x += band(noise(dur), 120, 1500)[::-1] * np.interp(t(dur), [0, 2.7, 2.8, dur], [0, 1, 0, 0]) * 0.7
place(x, glide(90, 28, 1.1) * decay(int(SR * 1.1), 0.2), 2.75, 1.4)
place(x, bell(hz('C3'), 1.2, 1.5, 0.7) + 0.6 * bell(hz('F#3'), 1.2, 1.0, 0.5), 2.78, 0.5)
save('terror_summon', x, 0.85)
for i, f0 in enumerate((46, 39)):
    dur = 3.2
    x = voice(f0, dur, TERROR, 0.07) * np.interp(t(dur), [0, 1.4, 2.4, dur], [0, 1, 0.8, 0]) ** 1.4
    x += band(noise(dur), 200, 1600)[::-1] * env(int(SR * dur), 2.0, 0.5) * 0.45
    x += glide(f0 * 7.03, f0 * 6.4, dur) * env(int(SR * dur), 1.2, 1.4) * 0.05
    save(f'terror_ambient{i + 1}', x, 0.7)
dur = 0.8
x = voice(92, dur, TERROR, 0.14) * env(int(SR * dur), 0.01, 0.6) + glide(1400, 500, dur, 0.5) * env(int(SR * dur), 0.01, 0.6) * 0.25
x += band(noise(dur), 900, 6000) * env(int(SR * dur), 0.004, 0.5) * 0.35
save('terror_hurt', x, 0.8)
dur = 4.5
x = voice(70, dur, TERROR, 0.15) * np.linspace(1, 0, int(SR * dur)) ** 1.3 * (0.6 + 0.4 * np.sin(2 * math.pi * 5.5 * t(dur)))
x += glide(700, 24, dur, 0.4) * env(int(SR * dur), 0.01, 3.8) * 0.4 + band(noise(dur), 200, 9000) * np.linspace(1, 0, int(SR * dur)) ** 3 * 0.6
for k, n in enumerate(('C5', 'E5', 'G5', 'C6')):
    place(x, bell(hz(n), 1.6, 0.8, 0.5), 2.6 + k * 0.32, 0.3)
save('terror_death', x, 0.85)
# its lullaby: the tune of the mod, too slow and not in tune, breaking off before the end
dur = 3.2
x = np.zeros(int(SR * dur))
for k, (n, cents) in enumerate((('C4', -35), ('E4', 22), ('G4', -48), ('E4', 40), ('C4', -60))):
    place(x, bell(hz(n) * 2 ** (cents / 1200), 1.4, 0.6, 0.5), k * 0.5, 0.5)
    place(x, voice(hz(n) / 4 * 2 ** (cents / 1200), 0.6, TERROR, 0.05) * env(int(SR * 0.6), 0.1, 0.3), k * 0.5, 0.25)
x[int(SR * 2.75):] = 0.0
save('terror_lull', x, 0.7)
dur = 0.5
x = glide(160, 50, dur, 0.6) * decay(int(SR * dur), 0.07) + band(noise(dur), 200, 1200) * decay(int(SR * dur), 0.05) * 0.7 + band(noise(dur), 3000, 9000)[::-1] * env(int(SR * dur), 0.4, 0.05) * 0.15
save('terror_veil', x, 0.7)
# the guard turns: plate on plate, and a sword leaving its rest
dur = 0.9
x = np.zeros(int(SR * dur))
for at, f in ((0.0, 1900), (0.12, 2600), (0.3, 1500)):
    place(x, bell(f, 0.4, 2.0, 0.08), at, 0.36)
    place(x, band(noise(0.12), 1200, 7000) * decay(int(SR * 0.12), 0.02), at, 0.6)
place(x, glide(2200, 3800, 0.45, 2.0) * env(int(SR * 0.45), 0.05, 0.3) * 0.2 + band(noise(0.45), 4000, 11000) * env(int(SR * 0.45), 0.1, 0.3) * 0.3, 0.4, 1.0)
save('guard_alert', x, 0.7)
# the Sandman: sand running out of a sack, and two small bells on his hat
for i, notes in enumerate((('E6', 'B5'), ('G6', 'D6'))):
    dur = 1.8
    x = band(noise(dur), 2500, 9000) * np.interp(t(dur), [0, 0.3, 1.2, dur], [0, 0.7, 0.5, 0]) * (0.75 + 0.25 * np.sin(2 * math.pi * 17 * t(dur))) * 0.5
    for k, n in enumerate(notes):
        place(x, bell(hz(n), 1.0, 0.7, 0.3), 0.25 + k * 0.33, 0.45)
    save(f'sandman_ambient{i + 1}', x, 0.5)
dur = 1.4
x = band(noise(dur), 1800, 9000) * np.interp(t(dur), [0, 0.1, dur], [0, 1, 0]) ** 1.5 * 0.7
for k, n in enumerate(('B5', 'E6', 'B6')):
    place(x, bell(hz(n), 0.9, 0.6, 0.25), k * 0.09, 0.4)
save('sandman_leave', x, 0.55)


# ---------------------------------------------------------------- the common plane
# the edge of a dream tearing: cloth, and glass under it
for i, f in enumerate((1.0, 0.82)):
    dur = 1.1
    x = band(noise(dur), 900 * f, 7000 * f) * np.interp(t(dur), [0, 0.08, 0.5, dur], [0, 1, 0.5, 0]) * (0.6 + 0.4 * np.sign(np.sin(2 * math.pi * 43 * f * t(dur))))
    x += glide(240 * f, 90 * f, dur, 0.6) * env(int(SR * dur), 0.02, 0.8) * 0.35
    for k in range(4):
        place(x, bell(hz('E6') * f * (1 + 0.07 * k), 0.5, 1.4, 0.12), 0.12 + k * 0.17, 0.22)
    save(f'edge_tear{i + 1}', x, 0.7)
# through a rift: the air folds, a short fall, a soft landing
dur = 1.6
x = glide(180, 720, 0.5, 2.0) * env(int(SR * 0.5), 0.2, 0.1) * 0.4
x = np.concatenate([x, np.zeros(int(SR * (dur - 0.5)))])
place(x, band(noise(0.7), 300, 2500)[::-1] * env(int(SR * 0.7), 0.5, 0.05) * 0.5, 0.0, 1.0)
place(x, glide(520, 110, 0.6, 0.5) * env(int(SR * 0.6), 0.01, 0.5) * 0.4, 0.5, 1.0)
for k, n in enumerate(('G5', 'C6', 'E6')):
    place(x, bell(hz(n), 0.9, 0.6, 0.35), 0.95 + k * 0.07, 0.3)
save('rift_pass', x, 0.65)
# a rift hums: a breath, and a heart far inside it
dur = 4.0
x = voice(64, dur, [(380, 140, 1.0), (900, 260, 0.4)], 0.03) * (0.5 + 0.5 * np.sin(2 * math.pi * t(dur) / dur * 2) ** 2) * env(int(SR * dur), 0.6, 0.8) * 0.5
for k in range(4):
    place(x, glide(60, 40, 0.2) * decay(int(SR * 0.2), 0.05), 0.3 + k * 0.95, 0.5)
    place(x, glide(54, 36, 0.18) * decay(int(SR * 0.18), 0.045), 0.56 + k * 0.95, 0.35)
save('rift_hum', x, 0.5)

# a ragged rift: a heart that runs from something, and cold air drawn in through teeth
dur = 3.0
x = band(noise(dur), 1800, 7000) * (0.5 + 0.5 * np.sin(2 * math.pi * 0.66 * t(dur) - 1.2)) ** 3 * 0.22
x += voice(52, dur, [(300, 120, 1.0), (1250, 300, 0.25)], 0.06) * env(int(SR * dur), 0.4, 0.6) * 0.25
for k in range(7):
    at = 0.12 + k * 0.4 + (0.03 if k % 3 == 1 else 0.0)        # fast, and not quite even
    place(x, glide(70, 42, 0.16) * decay(int(SR * 0.16), 0.04), at, 0.7)
    place(x, glide(62, 38, 0.14) * decay(int(SR * 0.14), 0.035), at + 0.15, 0.45)
save('rift_ragged', x * env(len(x), 0.05, 0.5), 0.5)

# the air of the common plane, made to loop: a deep slow chord under everything, wind over glass, and bells that sound before they are struck
def plane_ambient():
    dur, fade = 24.0, 4.0
    x = t(dur + fade)
    out = np.zeros_like(x)
    for f, g, lfo, ph in [(hz('A2'), 0.55, 0.05, 0.3), (hz('E3'), 0.4, 0.035, 1.7), (hz('C4'), 0.2, 0.08, 2.9), (hz('G4'), 0.12, 0.06, 0.2), (hz('B4'), 0.07, 0.11, 4.4)]:
        out += g * np.sin(2 * math.pi * f * x + 0.9 * np.sin(2 * math.pi * 0.13 * x + ph)) * (0.55 + 0.45 * np.sin(2 * math.pi * lfo * x + ph))
    out += band(noise(dur + fade), 500, 2600) * (0.5 + 0.5 * np.sin(2 * math.pi * 0.045 * x + 1.0)) ** 2 * 0.07       # wind over glass
    out += band(noise(dur + fade), 60, 180) * 0.25                                                                    # the depth under the streams
    for k, n in enumerate(['E5', 'A5', 'C6', 'G5', 'E6', 'B5']):
        b = bell(hz(n), 3.2, 0.5, 0.8)
        place(out, b[::-1] * 0.8, 1.0 + k * 3.9, 0.045)          # a note turned inside out: it swells towards its own beginning
        place(out, b, 1.0 + k * 3.9 + 3.2, 0.03)
    n, m = int(SR * dur), int(SR * fade)
    loop = out[:n].copy()
    ramp = np.linspace(0, 1, m)
    loop[:m] = loop[:m] * ramp + out[n:n + m] * (1 - ramp)
    return loop
save('plane_ambient', plane_ambient(), 0.5)

# the music of the plane: phrases of the one lullaby, at half speed, each second note played backwards
def plane_bells(start, count, shift):
    beat = 1.3
    notes = TUNE[start:start + count]
    buf = np.zeros(int(SR * (sum(b for _, b in notes) * beat + 6.0)))
    at = 0.6
    for i, (n, b) in enumerate(notes):
        f = hz(n) * 2 ** (shift / 12)
        note = bell(f, 4.0, 0.55, 1.1)
        if i % 2 == 1:
            rev = note[:int(SR * 1.6)][::-1]
            place(buf, rev * env(len(rev), 0.02, 0.02), max(0.0, at - 1.6), 0.4)
            place(buf, note, at, 0.25)
        else:
            place(buf, note, at, 0.5)
        place(buf, bell(f / 2, 4.5, 0.25, 1.4), at, 0.18)
        at += b * beat
    return buf * env(len(buf), 0.01, 2.5)
save('plane_bells1', plane_bells(0, 5, 0), 0.6)
save('plane_bells2', plane_bells(9, 5, -5), 0.6)
save('plane_bells3', plane_bells(18, 5, -3), 0.6)

# ---------------------------------------------------------------- those who live on the plane
# a firefly: one tiny high bell, hardly there
for i, n in enumerate(('E7', 'A6')):
    buf = np.zeros(int(SR * 1.2))
    place(buf, bell(hz(n), 1.1, 0.4, 0.3), 0.0, 0.6)
    place(buf, bell(hz(n) * 1.5, 0.8, 0.3, 0.2), 0.09, 0.25)
    save(f'firefly_chime{i + 1}', buf, 0.35)
# a passer-by melts: a breath let out, and it is not there
dur = 1.4
x = band(noise(dur), 500, 3200) * np.interp(t(dur), [0, 0.25, dur], [0, 1, 0]) ** 1.3 * 0.6
x += glide(520, 260, dur, 0.6) * env(int(SR * dur), 0.2, 1.0) * 0.12
place(x, bell(hz('B5'), 1.0, 0.4, 0.5), 0.3, 0.12)
save('passerby_melt', x, 0.5)
# a wandering nightmare: a throat far down, with gravel in it
def growl(f0, dur, rough, fall=0.0):
    x = t(dur)
    f = f0 * (1.0 - fall * x / dur) * (1 + 0.05 * np.sin(2 * math.pi * 7.0 * x))
    ph = np.cumsum(f) / SR
    buzz = 2 * (ph % 1.0) - 1.0
    out = band(buzz, 70, 420) + 0.5 * band(buzz, 600, 1500)
    out *= 0.6 + 0.4 * np.sign(np.sin(2 * math.pi * rough * x)) * (0.5 + 0.5 * np.sin(2 * math.pi * rough * 0.37 * x))
    return out + band(noise(dur), 150, 900) * 0.25
for i, (f0, dur, rough) in enumerate(((58, 1.8, 23), (49, 2.2, 19))):
    save(f'wanderer_ambient{i + 1}', growl(f0, dur, rough) * env(int(SR * dur), 0.3, 0.8), 0.6)
x = growl(120, 0.5, 41, 0.4) * env(int(SR * 0.5), 0.01, 0.35, 1.4)
place(x, band(noise(0.15), 1500, 6000) * decay(int(SR * 0.15), 0.03), 0.0, 0.6)
save('wanderer_hurt', x, 0.7)
x = growl(95, 2.4, 17, 0.65) * env(int(SR * 2.4), 0.02, 1.8)
place(x, band(noise(0.9), 200, 1800)[::-1] * env(int(SR * 0.9), 0.7, 0.05), 1.4, 0.4)
save('wanderer_death', x, 0.7)
x = np.zeros(int(SR * 0.5))
place(x, band(noise(0.06), 1800, 8000) * decay(int(SR * 0.06), 0.012), 0.0, 1.0)
place(x, glide(160, 60, 0.2) * decay(int(SR * 0.2), 0.04), 0.01, 0.9)
place(x, growl(140, 0.35, 47, 0.5) * env(int(SR * 0.35), 0.01, 0.3), 0.03, 0.5)
save('wanderer_bite', x, 0.75)
# the song of a sky whale: one long call that climbs and falls, and its own echo coming back from far off
def whale_song():
    dur = 6.5
    x = t(dur)
    f = np.interp(x, [0, 1.2, 2.6, 4.2, dur], [96, 132, 188, 150, 82]) * (1 + 0.012 * np.sin(2 * math.pi * 3.1 * x))
    ph = 2 * math.pi * np.cumsum(f) / SR
    call = np.sin(ph) + 0.45 * np.sin(2 * ph + 0.4) + 0.2 * np.sin(3 * ph) + 0.08 * np.sin(5 * ph)
    call *= env(len(x), 0.9, 2.2) * (0.8 + 0.2 * np.sin(2 * math.pi * 0.6 * x))
    out = np.zeros(int(SR * 9.0))
    place(out, call, 0.0, 1.0)
    place(out, band(call, 60, 500), 0.9, 0.3)
    place(out, band(call, 60, 350), 2.0, 0.15)
    place(out, band(noise(9.0), 80, 300) * 0.05, 0.0, 1.0)
    return out * env(len(out), 0.05, 2.0)
save('whale_song', whale_song(), 0.7)
# a lost dream: two soft notes that do not know where they belong; then it follows; then it is home
buf = np.zeros(int(SR * 2.4))
place(buf, bell(hz('G5'), 2.0, 0.5, 0.7), 0.0, 0.4)
place(buf, bell(hz('C#6'), 1.8, 0.5, 0.7), 0.55, 0.3)
save('lost_dream_ambient', buf, 0.4)
buf = np.zeros(int(SR * 1.6))
for k, n in enumerate(('E5', 'A5')):
    place(buf, bell(hz(n), 1.3, 0.7, 0.4), k * 0.16, 0.55)
save('lost_dream_follow', buf, 0.55)
buf = np.zeros(int(SR * 3.2))
for k, (n, b) in enumerate(TUNE[-4:]):
    place(buf, bell(hz(n), 2.2, 0.9, 0.55), k * 0.3, 0.6)
    place(buf, bell(hz(n) / 2, 2.4, 0.3, 0.9), k * 0.3, 0.2)
save('lost_dream_home', buf, 0.65)
# an order paid: paper, and three small coins of light
buf = np.zeros(int(SR * 1.5))
place(buf, band(noise(0.25), 2500, 9000) * env(int(SR * 0.25), 0.02, 0.2) * (0.5 + 0.5 * np.sign(np.sin(2 * math.pi * 31 * t(0.25)))), 0.0, 0.3)
for k, n in enumerate(('C6', 'E6', 'G6')):
    place(buf, bell(hz(n), 1.0, 1.0, 0.25), 0.18 + k * 0.1, 0.5)
save('order_done', buf, 0.6)

# ---------------------------------------------------------------- the dreams of players
# someone has come into the dream unasked: two low notes that do not sit well together
buf = np.zeros(int(SR * 2.2))
place(buf, bell(hz('D3'), 2.0, 0.5, 0.8), 0.0, 0.7)
place(buf, bell(hz('G#3'), 1.8, 0.6, 0.7), 0.22, 0.6)
place(buf, band(noise(1.2), 150, 600) * env(int(SR * 1.2), 0.5, 0.6) * 0.3, 0.1, 1.0)
save('stranger', buf, 0.6)
# a shard of memory rings: glass touched with a wet finger
for i, n in enumerate(('B5', 'F#6')):
    dur = 2.2
    x = np.sin(2 * math.pi * hz(n) * t(dur) + 0.4 * np.sin(2 * math.pi * 5.0 * t(dur))) * env(int(SR * dur), 0.5, 1.4)
    x += 0.3 * np.sin(2 * math.pi * hz(n) * 2.01 * t(dur)) * env(int(SR * dur), 0.8, 1.2)
    save(f'shard_ring{i + 1}', x, 0.3)
buf = np.zeros(int(SR * 1.6))
for k, n in enumerate(('F#6', 'B6', 'D#7')):
    place(buf, bell(hz(n), 1.2, 1.0, 0.3), k * 0.05, 0.5)
place(buf, band(noise(0.5), 2000, 9000)[::-1] * env(int(SR * 0.5), 0.4, 0.05) * 0.3, 0.0, 1.0)
save('shard_take', buf, 0.6)
# a thread is tied: a string drawn tight and plucked
x = glide(180, 520, 0.35, 2.0) * env(int(SR * 0.35), 0.05, 0.05) * 0.4
x = np.concatenate([x, np.zeros(int(SR * 1.2))])
for k in range(1, 6):
    place(x, np.sin(2 * math.pi * 392.0 * k * t(1.1)) * decay(int(SR * 1.1), 0.25 / k) / k, 0.35, 0.6)
save('thread_tie', x, 0.6)
# being watched: whispering with no words in it
for i, seed in enumerate((3, 8)):
    dur = 2.4
    rr = np.random.default_rng(seed)
    x = band(rr.standard_normal(int(SR * dur)), 900, 5200)
    syll = np.zeros(int(SR * dur))
    at = 0.05
    while at < dur - 0.3:
        n = int(SR * rr.uniform(0.09, 0.2))
        place(syll, np.hanning(n), at, rr.uniform(0.4, 1.0))
        at += rr.uniform(0.12, 0.3)
    x = x * syll + band(rr.standard_normal(int(SR * dur)), 200, 500) * syll * 0.3
    save(f'watched{i + 1}', x * env(len(x), 0.2, 0.6), 0.4)
# the dream catcher trembles: beads knocking, and the string of it humming
buf = np.zeros(int(SR * 1.6))
rr = np.random.default_rng(5)
for k in range(11):
    place(buf, band(noise(0.03), 1500, 6000) * decay(int(SR * 0.03), 0.006), 0.05 + k * 0.11 + rr.uniform(-0.02, 0.02), rr.uniform(0.4, 0.9))
place(buf, np.sin(2 * math.pi * 147 * t(1.4)) * (0.5 + 0.5 * np.sin(2 * math.pi * 13 * t(1.4))) * env(int(SR * 1.4), 0.1, 0.8), 0.05, 0.35)
save('catcher_tremble', buf, 0.55)
# the bell sewn into the rag guardian
for i, n in enumerate(('C7', 'E7')):
    buf = np.zeros(int(SR * 0.7))
    for k in range(3):
        place(buf, bell(hz(n) * (1 + 0.01 * k), 0.45, 1.3, 0.09), k * 0.085, 0.6 - k * 0.12)
    save(f'rag_jingle{i + 1}', buf, 0.6)
# a letter dropped into the post
buf = np.zeros(int(SR * 0.9))
place(buf, band(noise(0.18), 2500, 8000) * env(int(SR * 0.18), 0.02, 0.14), 0.0, 0.4)
place(buf, glide(210, 120, 0.12) * decay(int(SR * 0.12), 0.03), 0.2, 0.9)
place(buf, band(noise(0.06), 300, 1500) * decay(int(SR * 0.06), 0.015), 0.2, 0.6)
place(buf, bell(hz('A5'), 0.6, 0.5, 0.3), 0.3, 0.2)
save('mail_drop', buf, 0.6)

# ---------------------------------------------------------------- the workbench and the things for the plane
# the workbench at work: a small mallet on wood, and the wood answering
for i, f in enumerate((310, 270)):
    buf = np.zeros(int(SR * 0.6))
    for k, at in enumerate((0.0, 0.17, 0.31)):
        place(buf, glide(f * (1 + 0.06 * k), f * 0.7, 0.07) * decay(int(SR * 0.07), 0.018), at, 0.9 - 0.2 * k)
        place(buf, band(noise(0.03), 1200, 5000) * decay(int(SR * 0.03), 0.006), at, 0.5)
    place(buf, bell(hz('E6'), 0.4, 0.6, 0.12), 0.33, 0.18)
    save(f'workbench_tap{i + 1}', buf, 0.5)
# chalk drawn over stone
for i, seed in enumerate((11, 12)):
    rr = np.random.default_rng(seed)
    dur = 0.55
    x = band(rr.standard_normal(int(SR * dur)), 2200, 7500) * (0.55 + 0.45 * np.sin(2 * math.pi * rr.uniform(38, 52) * t(dur))) * env(int(SR * dur), 0.04, 0.2)
    x += band(rr.standard_normal(int(SR * dur)), 600, 1400) * env(int(SR * dur), 0.02, 0.4) * 0.25
    save(f'chalk_draw{i + 1}', x, 0.4)
# the monocle: a little hinge, and a glass note
buf = np.zeros(int(SR * 0.8))
place(buf, band(noise(0.02), 2500, 9000) * decay(int(SR * 0.02), 0.004), 0.0, 0.8)
place(buf, band(noise(0.02), 1800, 7000) * decay(int(SR * 0.02), 0.004), 0.07, 0.6)
place(buf, bell(hz('B6'), 0.6, 0.8, 0.2), 0.1, 0.4)
save('monocle_look', buf, 0.45)
# the lantern shows something: light running along a thread
buf = np.zeros(int(SR * 1.8))
for k, n in enumerate(('D6', 'F#6', 'A6', 'D7', 'F#7')):
    place(buf, bell(hz(n), 1.2, 0.9, 0.3), k * 0.07, 0.5 - 0.06 * k)
place(buf, band(noise(1.0), 3000, 10000) * env(int(SR * 1.0), 0.3, 0.6) * 0.15, 0.0, 1.0)
save('lantern_reveal', buf, 0.5)
# a bridge woven: a shuttle thrown again and again, rising
buf = np.zeros(int(SR * 1.6))
for k in range(9):
    place(buf, band(noise(0.09), 1500 + k * 250, 5000 + k * 500) * env(int(SR * 0.09), 0.02, 0.06), k * 0.12, 0.5)
    place(buf, bell(hz('A5') * 2 ** (k / 12.0), 0.5, 0.7, 0.12), k * 0.12 + 0.03, 0.3)
save('spool_weave', buf, 0.5)
# the rod: the cast, the bite, the catch
x = band(noise(0.45), 900, 6000) * env(int(SR * 0.45), 0.15, 0.25) * glide(1.0, 3.0, 0.45, 1.0) ** 0 * (0.4 + 0.6 * np.linspace(0, 1, int(SR * 0.45)))
buf = np.zeros(int(SR * 1.1))
place(buf, x, 0.0, 0.6)
place(buf, bell(hz('E6'), 0.5, 0.6, 0.15), 0.5, 0.35)
place(buf, band(noise(0.05), 500, 2500) * decay(int(SR * 0.05), 0.012), 0.5, 0.5)
save('rod_cast', buf, 0.45)
buf = np.zeros(int(SR * 0.9))
for k, at in enumerate((0.0, 0.11, 0.22)):
    place(buf, bell(hz('C7'), 0.5, 1.2, 0.1), at, 0.7 - 0.15 * k)
    place(buf, glide(520, 300, 0.06) * decay(int(SR * 0.06), 0.015), at, 0.35)
save('rod_bite', buf, 0.6)
buf = np.zeros(int(SR * 1.3))
place(buf, band(noise(0.3), 800, 5000)[::-1] * env(int(SR * 0.3), 0.2, 0.05), 0.0, 0.5)
for k, n in enumerate(('G5', 'C6', 'E6', 'G6')):
    place(buf, bell(hz(n), 0.8, 0.9, 0.2), 0.25 + k * 0.07, 0.5)
save('rod_catch', buf, 0.55)
# a cache opens: stone sliding, then what was shut in it
buf = np.zeros(int(SR * 1.6))
place(buf, band(noise(0.5), 150, 900) * env(int(SR * 0.5), 0.1, 0.3) * (0.6 + 0.4 * np.sin(2 * math.pi * 23 * t(0.5))), 0.0, 0.8)
for k, n in enumerate(('E5', 'B5', 'E6', 'G#6')):
    place(buf, bell(hz(n), 1.0, 0.8, 0.3), 0.4 + k * 0.08, 0.5)
save('cache_open', buf, 0.55)
# a waypost set up: driven in with two knocks, and its lamp lit
buf = np.zeros(int(SR * 1.5))
for at in (0.0, 0.2):
    place(buf, glide(240, 140, 0.09) * decay(int(SR * 0.09), 0.022), at, 0.9)
    place(buf, band(noise(0.03), 900, 4000) * decay(int(SR * 0.03), 0.007), at, 0.4)
place(buf, bell(hz('A5'), 1.0, 0.8, 0.35), 0.42, 0.5)
place(buf, bell(hz('E6'), 1.0, 0.8, 0.35), 0.5, 0.35)
save('waypost_set', buf, 0.55)
# the rapids: the clock starts, and the clock stops
buf = np.zeros(int(SR * 1.2))
for k, n in enumerate(('E5', 'E5', 'B5')):
    place(buf, bell(hz(n), 0.7 if k == 2 else 0.25, 1.0, 0.2 if k == 2 else 0.06), k * 0.2, 0.6 if k == 2 else 0.4)
place(buf, band(noise(0.6), 400, 3000) * env(int(SR * 0.6), 0.3, 0.3) * 0.25, 0.3, 1.0)
save('rapids_start', buf, 0.55)
buf = np.zeros(int(SR * 2.2))
for k, n in enumerate(('E5', 'G#5', 'B5', 'E6', 'G#6', 'B6')):
    place(buf, bell(hz(n), 1.4, 0.9, 0.4), k * 0.08, 0.5)
place(buf, bell(hz('E4'), 1.8, 0.4, 0.8), 0.0, 0.3)
place(buf, band(noise(0.8), 500, 4000)[::-1] * env(int(SR * 0.8), 0.6, 0.1) * 0.2, 0.0, 1.0)
save('rapids_finish', buf, 0.6)
# the twin chest: a lid, and the same lid heard again from far away
buf = np.zeros(int(SR * 1.3))
lid = glide(190, 120, 0.12) * decay(int(SR * 0.12), 0.03) + band(noise(0.12), 600, 2500) * decay(int(SR * 0.12), 0.02) * 0.5
place(buf, lid, 0.0, 0.8)
place(buf, band(np.concatenate([lid, np.zeros(2000)]), 300, 1500), 0.28, 0.3)
place(buf, bell(hz('D6'), 0.9, 0.6, 0.3), 0.1, 0.25)
place(buf, bell(hz('D6') * 1.005, 0.9, 0.6, 0.3), 0.38, 0.14)
save('twin_open', buf, 0.5)
# a fastener driven in: one clean blow, and the place ringing after it
buf = np.zeros(int(SR * 1.8))
place(buf, glide(900, 300, 0.05) * decay(int(SR * 0.05), 0.012), 0.0, 0.9)
place(buf, band(noise(0.03), 2500, 9000) * decay(int(SR * 0.03), 0.006), 0.0, 0.6)
place(buf, bell(hz('C#6'), 1.6, 0.7, 0.6), 0.02, 0.5)
place(buf, bell(hz('G#6'), 1.4, 0.6, 0.5), 0.02, 0.25)
save('fastener_set', buf, 0.55)
# the globe takes in a dream: everything near drawn in to one point
dur = 1.4
x = band(noise(dur), 500, 7000)[::-1] * env(int(SR * dur), 1.0, 0.05) * 0.5
x += np.sin(2 * math.pi * np.cumsum(np.linspace(300, 1500, int(SR * dur))) / SR) * env(int(SR * dur), 1.0, 0.05) * 0.3
buf = np.zeros(int(SR * 2.4))
place(buf, x, 0.0, 0.8)
for k, n in enumerate(('A6', 'E7')):
    place(buf, bell(hz(n), 1.0, 1.0, 0.3), 1.38 + k * 0.05, 0.5)
save('globe_capture', buf, 0.55)

# ---------------------------------------------------------------- the oniric forge
# a notch is cut: one hard blow on a die, and the socket ringing open
buf = np.zeros(int(SR * 1.3))
place(buf, glide(1400, 500, 0.04) * decay(int(SR * 0.04), 0.01), 0.0, 1.0)
place(buf, band(noise(0.05), 1500, 9000) * decay(int(SR * 0.05), 0.01), 0.0, 0.7)
place(buf, bell(hz('E6'), 1.1, 1.2, 0.35), 0.01, 0.5)
place(buf, bell(hz('B6'), 0.9, 1.0, 0.3), 0.05, 0.3)
save('forge_notch', buf, 0.6)
# the work is done in the morning: a low bell with a bright one over it, three times, each quieter
buf = np.zeros(int(SR * 3.0))
for k in range(3):
    place(buf, bell(hz('A3'), 2.0, 0.6, 0.8), k * 0.45, 0.6 - k * 0.15)
    place(buf, bell(hz('E6'), 1.4, 1.0, 0.4), k * 0.45 + 0.04, 0.4 - k * 0.1)
place(buf, bell(hz('C#7'), 1.6, 1.0, 0.5), 1.4, 0.3)
save('forge_done', buf, 0.6)
# a property is taken out: the ring of it drawn backwards, and a crack
x = bell(hz('E6'), 0.9, 1.1, 0.3)[::-1]
buf = np.zeros(int(SR * 1.4))
place(buf, x, 0.0, 0.5)
place(buf, band(noise(0.08), 800, 6000) * decay(int(SR * 0.08), 0.015), 0.88, 0.9)
place(buf, glide(300, 120, 0.15) * decay(int(SR * 0.15), 0.04), 0.88, 0.6)
save('forge_remove', buf, 0.55)
# fear: a gasp and a falling whine
buf = np.zeros(int(SR * 1.0))
place(buf, band(noise(0.25), 900, 4000) * env(int(SR * 0.25), 0.03, 0.2), 0.0, 0.5)
place(buf, glide(880, 300, 0.6, 0.6) * env(int(SR * 0.6), 0.02, 0.5) * (0.6 + 0.4 * np.sin(2 * math.pi * 17 * t(0.6))), 0.08, 0.4)
save('forge_fear', buf, 0.45)
# the moon lode gives twice: ore falling, then the same again brighter
buf = np.zeros(int(SR * 1.1))
for k, (at, f) in enumerate(((0.0, 1.0), (0.22, 1.5))):
    place(buf, band(noise(0.06), 600 * f, 4000 * f) * decay(int(SR * 0.06), 0.014), at, 0.7)
    place(buf, bell(hz('G5') * f, 0.7, 1.0, 0.2), at + 0.02, 0.45)
save('forge_lode', buf, 0.55)
# death turns to sleep: a heart stopping short, then the lullaby's last notes very slow
buf = np.zeros(int(SR * 3.4))
for at in (0.0, 0.28):
    place(buf, glide(70, 45, 0.16) * decay(int(SR * 0.16), 0.05), at, 1.0)
for k, (n, b) in enumerate(TUNE[-3:]):
    place(buf, bell(hz(n) / 2, 2.2, 0.6, 0.9), 0.7 + k * 0.6, 0.45)
save('forge_saved', buf, 0.6)
# the dash out of sleep: breath snatched in, and a rush
buf = np.zeros(int(SR * 0.9))
place(buf, band(noise(0.3), 1200, 7000)[::-1] * env(int(SR * 0.3), 0.25, 0.03), 0.0, 0.6)
place(buf, band(noise(0.5), 300, 2500) * env(int(SR * 0.5), 0.03, 0.45), 0.28, 0.6)
place(buf, bell(hz('D6'), 0.5, 1.0, 0.15), 0.28, 0.3)
save('forge_dash', buf, 0.5)
# a step on air: a soft puff with a small rising note
buf = np.zeros(int(SR * 0.6))
place(buf, band(noise(0.2), 400, 3000) * env(int(SR * 0.2), 0.02, 0.17), 0.0, 0.6)
place(buf, glide(500, 900, 0.18) * env(int(SR * 0.18), 0.02, 0.14), 0.02, 0.3)
save('forge_air_step', buf, 0.45)

# ---- the places of the plane and its nights
# a lighthouse is lit: a breath drawn in, a low bell, and a high one that hangs a long time
buf = np.zeros(int(SR * 3.4))
place(buf, band(noise(0.7), 300, 2400) * env(int(SR * 0.7), 0.5, 0.2), 0.0, 0.5)
place(buf, bell(hz('D3'), 2.4, 0.5, 0.9), 0.6, 0.7)
place(buf, bell(hz('A5'), 2.6, 1.0, 0.8), 0.68, 0.45)
place(buf, bell(hz('F#6'), 2.2, 1.0, 0.7), 0.95, 0.25)
save('lighthouse_light', buf, 0.6)
# the whispering shelf: breathy voices over one another, and a page turned
buf = np.zeros(int(SR * 2.4))
for k, f in enumerate((210, 260, 330)):
    x = voice(f, 1.2, [(700 + k * 150, 90, 1.0), (1400 + k * 200, 120, 0.6), (2600, 160, 0.3)], 0.02)
    hush = band(noise(1.2), 1500, 6000) * env(int(SR * 1.2), 0.3, 0.6)
    place(buf, (x * 0.25 + hush[:len(x)] * 0.6) * env(len(x), 0.25, 0.7), k * 0.35, 0.5)
place(buf, band(noise(0.16), 2000, 8000) * env(int(SR * 0.16), 0.02, 0.13), 1.9, 0.5)
save('shelf_whisper', buf, 0.45)
# a heap of the lost is gone through: cloth, a knock of wood, something small that rolls
buf = np.zeros(int(SR * 1.1))
for k, at in enumerate((0.0, 0.16, 0.33)):
    place(buf, band(noise(0.14), 500 + k * 200, 3500) * env(int(SR * 0.14), 0.03, 0.1), at, 0.6)
place(buf, glide(260, 170, 0.07) * decay(int(SR * 0.07), 0.02), 0.5, 0.7)
for k in range(5):
    place(buf, bell(1900 + k * 130, 0.08, 1.0, 0.02), 0.62 + k * 0.06, 0.25 - k * 0.04)
save('heap_rummage', buf, 0.5)
# one looks into the mirror lake: a drop, and the ring of it going out wide
buf = np.zeros(int(SR * 2.6))
place(buf, glide(1500, 700, 0.09) * decay(int(SR * 0.09), 0.025), 0.0, 0.7)
for k in range(4):
    place(buf, bell(hz('E5') * (1 + k * 0.004), 1.8, 0.7, 0.6), 0.08 + k * 0.22, 0.4 / (k + 1))
place(buf, band(noise(1.6), 200, 1200) * env(int(SR * 1.6), 0.6, 0.9) * 0.3, 0.2, 1.0)
save('mirror_look', buf, 0.5)
# a star comes down: a thin fall of pitch and a soft glassy landing
buf = np.zeros(int(SR * 1.8))
x = glide(3200, 900, 1.0, 1.6) * env(int(SR * 1.0), 0.2, 0.3) * 0.5
place(buf, x, 0.0, 0.6)
place(buf, band(noise(1.0), 3000, 9000) * env(int(SR * 1.0), 0.4, 0.4) * 0.3, 0.0, 1.0)
place(buf, bell(hz('B6'), 0.8, 1.0, 0.2), 0.98, 0.5)
place(buf, bell(hz('E6'), 0.7, 1.0, 0.25), 1.02, 0.35)
save('star_fall', buf, 0.5)
# the fair rises over the plane: four bells going up, and the hum of many
buf = np.zeros(int(SR * 4.0))
for k, n in enumerate(('D4', 'A4', 'D5', 'F#5', 'A5')):
    place(buf, bell(hz(n), 2.2, 0.9, 0.6), k * 0.3, 0.5)
hum = sum(voice(f, 2.6, [(600, 100, 1.0), (1100, 140, 0.5)], 0.03) for f in (146, 220, 293))
place(buf, hum * env(len(hum), 0.9, 1.2) * 0.12, 1.0, 1.0)
save('fair_rise', buf, 0.55)
# a whale's garden is picked: a stem snaps softly, leaves, a low pleased note from below
buf = np.zeros(int(SR * 1.3))
place(buf, band(noise(0.05), 1200, 6000) * decay(int(SR * 0.05), 0.012), 0.0, 0.8)
place(buf, band(noise(0.25), 2500, 8000) * env(int(SR * 0.25), 0.05, 0.2), 0.04, 0.35)
place(buf, glide(110, 150, 0.9, 0.7) * env(int(SR * 0.9), 0.3, 0.5), 0.2, 0.5)
save('garden_pick', buf, 0.5)
# the night turns to something: one wide chord, as if the sky drew breath
buf = np.zeros(int(SR * 3.2))
for k, n in enumerate(('A3', 'E4', 'B4', 'C#5')):
    place(buf, bell(hz(n), 2.8, 0.6, 1.0), k * 0.07, 0.4)
place(buf, band(noise(2.0), 500, 3000) * env(int(SR * 2.0), 0.9, 1.0) * 0.25, 0.0, 1.0)
save('night_turn', buf, 0.5)

# ---- ruins, riddles, the garden
# one steps into a ruin: a long breath through empty rooms, and one low note far off
buf = np.zeros(int(SR * 3.0))
place(buf, band(noise(2.6), 180, 900) * env(int(SR * 2.6), 1.0, 1.4) * 0.6, 0.0, 1.0)
place(buf, bell(hz('C3'), 2.4, 0.4, 1.2), 0.5, 0.45)
place(buf, bell(hz('G4'), 1.6, 0.8, 0.9), 1.1, 0.12)
save('ruin_enter', buf, 0.5)
# a door of a riddle passed rightly: one clear glass note (pitched up by the game for each door)
buf = np.zeros(int(SR * 1.4))
place(buf, bell(hz('E5'), 1.3, 1.0, 0.5), 0.0, 0.6)
place(buf, bell(hz('B5'), 1.0, 1.0, 0.4), 0.02, 0.25)
save('riddle_step', buf, 0.5)
# the wrong door: the note bends down and is gone
buf = np.zeros(int(SR * 1.0))
place(buf, glide(hz('E5'), hz('A#3'), 0.6, 0.7) * env(int(SR * 0.6), 0.02, 0.5) * 0.5, 0.0, 0.7)
place(buf, band(noise(0.5), 300, 1500) * env(int(SR * 0.5), 0.05, 0.4) * 0.3, 0.1, 1.0)
save('riddle_wrong', buf, 0.45)
# the riddle opens: the four notes of the doors together, and a fifth over them
buf = np.zeros(int(SR * 3.2))
for k, n in enumerate(('E5', 'G#5', 'B5', 'E6')):
    place(buf, bell(hz(n), 2.4, 1.0, 0.7), k * 0.11, 0.4)
place(buf, bell(hz('G#6'), 2.2, 1.0, 0.8), 0.6, 0.3)
save('riddle_solved', buf, 0.55)
# something grows in the garden: a soft creak upward and leaves opening
buf = np.zeros(int(SR * 1.5))
place(buf, glide(140, 260, 0.7, 1.3) * env(int(SR * 0.7), 0.2, 0.4) * 0.5, 0.0, 0.6)
for k in range(4):
    place(buf, band(noise(0.12), 2500, 7000) * env(int(SR * 0.12), 0.03, 0.09), 0.45 + k * 0.17, 0.3)
place(buf, bell(hz('A5'), 0.7, 1.0, 0.3), 0.9, 0.2)
save('garden_grow', buf, 0.45)

# ---- another's memory, and the story of the First Dreamer
# one steps into another's memory: a room tone that is not this room's, three voices-not-voices under it
buf = np.zeros(int(SR * 3.4))
place(buf, band(noise(3.0), 120, 700) * env(int(SR * 3.0), 1.2, 1.5) * 0.5, 0.0, 1.0)
for k, (f, at) in enumerate(((150, 0.3), (190, 0.9), (126, 1.5))):
    place(buf, voice(f, 1.4, [(600, 140, 1.0), (1100, 200, 0.5), (2500, 300, 0.2)], 0.012) * env(int(SR * 1.4), 0.5, 0.8), at, 0.16)
place(buf, bell(hz('D#4'), 2.0, 0.6, 1.0), 0.8, 0.14)
save('maze_enter', buf, 0.5)
# the memory mutters: three takes, each a few syllables of no language, behind a wall
for take, (f0, shape) in enumerate(((140, (0.0, 0.24, 0.47, 0.8)), (176, (0.0, 0.3, 0.5)), (118, (0.0, 0.2, 0.42, 0.62, 0.95)))):
    buf = np.zeros(int(SR * 1.8))
    for k, at in enumerate(shape):
        vowel = [(700, 130, 1.0), (1150, 180, 0.6)] if k % 2 == 0 else [(400, 110, 1.0), (1900, 220, 0.4)]
        dur = 0.2 + 0.05 * (k % 3)
        place(buf, voice(f0 * (1.0 + 0.06 * ((k * 5) % 3 - 1)), dur, vowel, 0.02) * env(int(SR * dur), 0.05, 0.12), 0.1 + at, 0.5)
    buf = band(buf, 150, 1400)
    place(buf, band(noise(1.6), 2000, 6000) * env(int(SR * 1.6), 0.6, 0.8) * 0.04, 0.0, 1.0)
    save(f'maze_whisper{take + 1}', buf, 0.35)
# the seams stir before they change: thread drawn slowly through cloth, and a low creak
buf = np.zeros(int(SR * 2.6))
for k in range(5):
    place(buf, band(noise(0.5), 1800 + k * 300, 5200 + k * 300) * env(int(SR * 0.5), 0.3, 0.2), k * 0.42, 0.22)
place(buf, glide(70, 96, 2.2, 1.4) * env(int(SR * 2.2), 0.8, 0.9) * (1.0 + 0.5 * np.sin(2 * math.pi * 11 * t(2.2))), 0.1, 0.4)
save('maze_stir', buf, 0.45)
# the maze turns: cloth pulled tight all round, a thud of walls that were not there, one bell left hanging
buf = np.zeros(int(SR * 3.0))
place(buf, band(noise(0.7), 600, 4500) * env(int(SR * 0.7), 0.5, 0.15, 1.0), 0.0, 0.5)
place(buf, glide(120, 42, 0.5, 0.6) * env(int(SR * 0.5), 0.005, 0.45), 0.62, 0.9)
place(buf, band(noise(0.25), 80, 500) * env(int(SR * 0.25), 0.005, 0.22), 0.62, 0.8)
place(buf, glide(100, 38, 0.45, 0.6) * env(int(SR * 0.45), 0.005, 0.4), 0.86, 0.5)
place(buf, bell(hz('F#4'), 2.0, 0.7, 0.9), 0.7, 0.22)
place(buf, bell(hz('C5'), 1.6, 0.7, 0.7), 0.95, 0.12)
save('maze_shift', buf, 0.6)
# the knot gives what it holds: threads let go one after another, and a chord that is nobody's
buf = np.zeros(int(SR * 3.6))
for k in range(7):
    place(buf, glide(300 + k * 90, 900 + k * 140, 0.18, 0.6) * env(int(SR * 0.18), 0.01, 0.15), k * 0.09, 0.22)
for k, n in enumerate(('D4', 'A4', 'F5', 'C6', 'E6')):
    place(buf, bell(hz(n), 2.6, 0.9, 0.9), 0.5 + k * 0.13, 0.36)
place(buf, band(noise(2.0), 900, 5000) * env(int(SR * 2.0), 0.8, 1.1) * 0.15, 0.4, 1.0)
save('maze_heart', buf, 0.55)
# a page of the old story writes itself into the book: a pen on paper, a leaf turned, two notes
buf = np.zeros(int(SR * 2.2))
for k in range(9):
    place(buf, band(noise(0.07), 3000, 9000) * env(int(SR * 0.07), 0.01, 0.05), 0.05 + k * 0.085 + 0.02 * ((k * 3) % 2), 0.25)
place(buf, band(noise(0.3), 1200, 6000) * env(int(SR * 0.3), 0.12, 0.15), 0.9, 0.3)
place(buf, bell(hz('G4'), 1.2, 0.8, 0.6), 1.0, 0.4)
place(buf, bell(hz('D5'), 1.1, 0.8, 0.6), 1.16, 0.34)
save('page_found', buf, 0.5)
# the twelfth page: the story is whole. The same two notes, answered, and the answer held
buf = np.zeros(int(SR * 5.0))
for k, n in enumerate(('G4', 'D5', 'B4', 'G5')):
    place(buf, bell(hz(n), 3.0, 0.8, 1.1), k * 0.34, 0.4)
for k, n in enumerate(('G3', 'D4', 'B4', 'D5', 'G5')):
    place(buf, bell(hz(n), 3.2, 0.5, 1.5), 1.6 + k * 0.05, 0.3)
place(buf, band(noise(3.5), 300, 2500) * env(int(SR * 3.5), 1.5, 1.8) * 0.12, 1.2, 1.0)
save('story_whole', buf, 0.55)
# the island turns one back: a breath drawn the wrong way, and one is elsewhere
buf = np.zeros(int(SR * 1.5))
rev = (band(noise(0.9), 400, 3500) * env(int(SR * 0.9), 0.02, 0.85, 1.5))[::-1]
place(buf, rev, 0.0, 0.6)
place(buf, glide(520, 180, 0.35, 0.8) * env(int(SR * 0.35), 0.01, 0.3), 0.85, 0.4)
place(buf, bell(hz('A3'), 0.6, 0.4, 0.3), 0.9, 0.3)
save('veil_turn', buf, 0.45)
# the bridge is woven from what was read: twelve notes, one for each page, running out over the void
buf = np.zeros(int(SR * 4.2))
for k, n in enumerate(('G4', 'A4', 'B4', 'D5', 'E5', 'G5', 'A5', 'B5', 'D6', 'E6', 'G6', 'B6')):
    place(buf, bell(hz(n), 1.6, 1.0, 0.5), k * 0.17, 0.3)
    place(buf, band(noise(0.1), 2500, 8000) * env(int(SR * 0.1), 0.02, 0.07), k * 0.17, 0.07)
place(buf, bell(hz('G3'), 2.4, 0.4, 1.2), 2.0, 0.3)
save('first_bridge', buf, 0.5)
# he speaks: a breath, and a few slow words in an old voice, too low to be made out. Two takes
for take, (f0, at) in enumerate(((92, (0.9, 1.25, 1.75)), (84, (1.0, 1.5)))):
    buf = np.zeros(int(SR * 3.2))
    place(buf, band(noise(1.1), 300, 1800) * env(int(SR * 1.1), 0.7, 0.35), 0.0, 0.35)
    for k, a in enumerate(at):
        dur = 0.32 + 0.1 * (k % 2)
        place(buf, voice(f0 * (1.0 - 0.05 * k), dur, [(520, 120, 1.0), (980, 160, 0.5)], 0.015) * env(int(SR * dur), 0.1, 0.2), a, 0.5)
    place(buf, band(noise(1.2), 250, 1200) * env(int(SR * 1.2), 0.2, 0.9), 2.0, 0.3)
    save(f'dreamer_speak{take + 1}', band(buf, 60, 2200), 0.4)
# he opens his hand: the first dream, a very small old tune of five notes
buf = np.zeros(int(SR * 4.0))
for k, (n, at) in enumerate((('E5', 0.0), ('G5', 0.45), ('A5', 0.9), ('G5', 1.5), ('C6', 1.95))):
    place(buf, bell(hz(n), 2.2, 0.7, 0.9), 0.15 + at, 0.45)
    place(buf, bell(hz(n) * 2.0, 1.2, 0.5, 0.4), 0.15 + at, 0.1)
place(buf, band(noise(2.6), 1500, 6000) * env(int(SR * 2.6), 1.0, 1.4) * 0.07, 0.3, 1.0)
save('first_gift', buf, 0.5)


# ---- the constellations
# a star is earned: one falls, small and bright, and rings where it lands
buf = np.zeros(int(SR * 2.2))
place(buf, glide(hz('E7'), hz('B5'), 0.45, 0.6) * env(int(SR * 0.45), 0.01, 0.3), 0.0, 0.25)
place(buf, band(noise(0.4), 5000, 11000) * env(int(SR * 0.4), 0.02, 0.35), 0.05, 0.1)
place(buf, bell(hz('B5'), 1.6, 1.0, 0.6), 0.42, 0.45)
place(buf, bell(hz('F#6'), 1.3, 1.0, 0.5), 0.5, 0.25)
save('star_earned', buf, 0.5)
# a star is lit in the book: a struck glass, and its fifth opening over it (pitched up by the game for each star of a constellation)
buf = np.zeros(int(SR * 2.6))
place(buf, bell(hz('A4'), 2.2, 0.9, 0.9), 0.0, 0.5)
place(buf, bell(hz('E5'), 2.0, 0.9, 0.8), 0.12, 0.4)
place(buf, bell(hz('A5'), 1.8, 1.0, 0.7), 0.24, 0.3)
place(buf, band(noise(1.2), 3000, 9000) * env(int(SR * 1.2), 0.3, 0.8) * 0.06, 0.1, 1.0)
save('star_lit', buf, 0.5)

# ---- companions
# a wild one takes a dream from the hand: two small notes going up, and something like a purr under them (pitched up by the game for each night)
buf = np.zeros(int(SR * 1.3))
place(buf, glide(hz('C5'), hz('E5'), 0.14, 0.7) * env(int(SR * 0.14), 0.01, 0.1), 0.0, 0.5)
place(buf, glide(hz('E5'), hz('A5'), 0.18, 0.7) * env(int(SR * 0.18), 0.01, 0.14), 0.17, 0.5)
place(buf, band(noise(0.8), 90, 260) * env(int(SR * 0.8), 0.2, 0.5) * (0.6 + 0.4 * np.sin(2 * math.pi * 24 * t(0.8))), 0.2, 0.5)
place(buf, bell(hz('A6'), 0.6, 1.0, 0.25), 0.36, 0.15)
save('companion_fed', buf, 0.45)
# it binds itself: a small warm phrase that comes to rest
buf = np.zeros(int(SR * 3.0))
for k, (n, at) in enumerate((('G4', 0.0), ('C5', 0.22), ('E5', 0.44), ('G5', 0.72))):
    place(buf, bell(hz(n), 1.8, 0.8, 0.8), at, 0.42)
place(buf, bell(hz('C6'), 1.6, 1.0, 0.7), 0.95, 0.2)
place(buf, band(noise(1.5), 2500, 8000) * env(int(SR * 1.5), 0.5, 0.9) * 0.05, 0.5, 1.0)
save('companion_bound', buf, 0.5)
# struck, it scatters: a puff, and its note running away downward
buf = np.zeros(int(SR * 1.1))
place(buf, band(noise(0.35), 500, 5000) * env(int(SR * 0.35), 0.005, 0.3), 0.0, 0.6)
place(buf, glide(hz('G5'), hz('C4'), 0.6, 0.5) * env(int(SR * 0.6), 0.01, 0.5), 0.03, 0.4)
save('companion_scatter', buf, 0.45)
# the collar goes on: a clasp, and the crystal rings once
buf = np.zeros(int(SR * 1.8))
place(buf, band(noise(0.03), 1500, 7000) * env(int(SR * 0.03), 0.001, 0.025), 0.0, 0.8)
place(buf, band(noise(0.025), 2500, 9000) * env(int(SR * 0.025), 0.001, 0.02), 0.09, 0.7)
place(buf, bell(hz('D6'), 1.5, 1.0, 0.6), 0.12, 0.4)
place(buf, bell(hz('A6'), 1.2, 1.0, 0.4), 0.14, 0.2)
save('collar_on', buf, 0.45)
# the nightmareling has smelt something out: a run of dry clicks, a hiss, a low purr
buf = np.zeros(int(SR * 1.6))
for k, at in enumerate((0.0, 0.07, 0.12, 0.2, 0.25, 0.36)):
    place(buf, band(noise(0.02), 1800 + (k * 700) % 2600, 6000) * env(int(SR * 0.02), 0.001, 0.018), at, 0.8)
place(buf, band(noise(0.5), 3500, 9000) * env(int(SR * 0.5), 0.15, 0.3), 0.45, 0.25)
place(buf, band(noise(0.9), 70, 220) * env(int(SR * 0.9), 0.2, 0.6) * (0.5 + 0.5 * np.sin(2 * math.pi * 19 * t(0.9))), 0.5, 0.6)
save('nightmareling_chitter', buf, 0.4)
# the calf gets under its falling owner: a rush of air, and a small whale's voice sliding up
buf = np.zeros(int(SR * 1.8))
place(buf, band(noise(0.6), 300, 2500) * env(int(SR * 0.6), 0.25, 0.3), 0.0, 0.5)
place(buf, glide(260, 520, 0.9, 0.6) * env(int(SR * 0.9), 0.15, 0.5) * (1.0 + 0.15 * np.sin(2 * math.pi * 6 * t(0.9))), 0.3, 0.5)
place(buf, glide(520, 780, 0.5, 0.8) * env(int(SR * 0.5), 0.1, 0.35), 0.75, 0.2)
save('calf_catch', buf, 0.45)

# ---- the night guests
# the Uninvited puts out his hand: cloth moving, a held breath, and under it one low note that should not be there
buf = np.zeros(int(SR * 1.6))
place(buf, band(noise(0.5), 900, 5000) * env(int(SR * 0.5), 0.3, 0.4) * (0.5 + 0.5 * np.sin(2 * math.pi * 9 * t(0.5)) ** 2), 0.0, 0.35)
place(buf, band(noise(0.9), 200, 900) * env(int(SR * 0.9), 0.6, 0.3), 0.3, 0.3)
place(buf, glide(hz('D3'), hz('C#3'), 1.2, 1.0) * env(int(SR * 1.2), 0.4, 0.6), 0.2, 0.3)
save('uninvited_reach', buf, 0.4)
# found out: a gasp, feet, and the air closing where he was
buf = np.zeros(int(SR * 1.2))
place(buf, voice(260, 0.22, [(700, 200, 1.0), (1500, 300, 0.5)], 0.02) * env(int(SR * 0.22), 0.02, 0.15) + band(noise(0.22), 1500, 6000) * env(int(SR * 0.22), 0.01, 0.2) * 0.6, 0.0, 0.5)
for k in range(4):
    place(buf, band(noise(0.05), 150, 900) * env(int(SR * 0.05), 0.002, 0.045), 0.2 + k * 0.11, 0.5 - k * 0.08)
place(buf, band(noise(0.5), 400, 3000) * env(int(SR * 0.5), 0.5, 0.2) ** 2, 0.55, 0.6)
place(buf, glide(900, 180, 0.3, 0.5) * env(int(SR * 0.3), 0.05, 0.25), 0.85, 0.25)
save('uninvited_flee', buf, 0.45)
# he says something, low, to himself more than to you: two different mutterings
for n, (f0, pattern) in enumerate(((112, (0.16, 0.1, 0.22, 0.14, 0.3)), (98, (0.2, 0.12, 0.12, 0.26))), 1):
    buf = np.zeros(int(SR * 1.7))
    at = 0.0
    for k, d in enumerate(pattern):
        f = f0 * (1.0 + 0.06 * ((k * 5) % 3 - 1))
        form = [(420 + 130 * (k % 3), 140, 1.0), (1150 + 260 * ((k * 2) % 3), 220, 0.45), (2400, 300, 0.12)]
        place(buf, voice(f, d, form, 0.015) * env(int(SR * d), 0.03, d * 0.6), at, 0.6)
        place(buf, band(noise(0.04), 2000, 6000) * env(int(SR * 0.04), 0.004, 0.03), at + d, 0.12)
        at += d + 0.05
    save(f'uninvited_speak_{n}', buf, 0.4)
# a hand on a figure out of memory: glass touched, and the same note coming back from further off
buf = np.zeros(int(SR * 2.4))
place(buf, bell(hz('E5'), 1.6, 0.7, 0.5), 0.0, 0.5)
place(buf, bell(hz('B5'), 1.4, 0.9, 0.45), 0.08, 0.25)
place(buf, bell(hz('E5'), 1.6, 0.4, 0.6), 0.55, 0.18)
place(buf, bell(hz('E5'), 1.4, 0.3, 0.6), 1.0, 0.08)
place(buf, band(noise(1.2), 3000, 9000) * env(int(SR * 1.2), 0.3, 0.8) * 0.04, 0.0, 1.0)
save('figure_touch', buf, 0.42)

# ---- the invasion of nightmares
# the Great Nightmare roars: the wanderer's growl an octave and more down, long, with the air of the plane shaking after it
for n, (f0, dur, fall) in enumerate(((46, 2.6, 0.35), (52, 2.2, 0.5)), 1):
    buf = np.zeros(int(SR * (dur + 1.2)))
    place(buf, growl(f0, dur, 13, fall), 0.0, 0.9)
    place(buf, growl(f0 * 1.5, dur * 0.8, 9, fall) * env(int(SR * dur * 0.8), 0.2, dur * 0.4), 0.15, 0.4)
    place(buf, band(noise(dur), 60, 400) * env(int(SR * dur), 0.3, dur * 0.6), 0.0, 0.5)
    place(buf, band(noise(1.4), 1500, 5000) * env(int(SR * 1.4), 0.05, 1.2) ** 2 * 0.25, dur * 0.4, 1.0)
    place(buf, glide(f0 * 2, f0 * 0.9, 1.0, 0.6) * env(int(SR * 1.0), 0.3, 0.7), dur * 0.75, 0.3)
    save(f'great_roar_{n}', buf, 0.6)
# it wakes: far off, a bell struck wrong, and something very large drawing breath under it
buf = np.zeros(int(SR * 5.0))
place(buf, bell(hz('C3'), 3.5, 0.5, 1.2), 0.0, 0.5)
place(buf, bell(hz('F#3'), 3.2, 0.4, 1.1), 0.05, 0.4)
place(buf, band(noise(3.5), 50, 300) * env(int(SR * 3.5), 2.2, 1.2), 0.6, 0.6)
place(buf, growl(40, 2.4, 7, 0.1) * env(int(SR * 2.4), 1.2, 1.0), 1.8, 0.6)
place(buf, bell(hz('C2'), 2.5, 0.3, 1.0), 2.6, 0.45)
save('invasion_begins', buf, 0.5)
# it falls: the low note lets go, and the bells of the plane come back one by one, in tune
buf = np.zeros(int(SR * 5.5))
place(buf, growl(44, 1.6, 11, 0.7) * env(int(SR * 1.6), 0.02, 1.5), 0.0, 0.7)
place(buf, band(noise(1.8), 200, 3000) * env(int(SR * 1.8), 0.02, 1.7) ** 2 * 0.4, 0.0, 1.0)
for k, note in enumerate(('C4', 'G4', 'E5', 'C5', 'G5')):
    place(buf, bell(hz(note), 2.6, 0.8, 0.7), 1.1 + k * 0.42, 0.34 - k * 0.03)
save('invasion_ends', buf, 0.5)

# ---- letters in bottles
# a letter is written: a quill on rough paper, four strokes and a dot
buf = np.zeros(int(SR * 1.5))
for k, (at, d) in enumerate(((0.0, 0.22), (0.3, 0.16), (0.52, 0.28), (0.88, 0.2))):
    stroke = band(noise(d), 2500, 8000) * env(int(SR * d), 0.03, d * 0.5) * (0.6 + 0.4 * np.sin(2 * math.pi * (17 + k * 3) * t(d)) ** 2)
    place(buf, stroke, at, 0.5)
place(buf, band(noise(0.03), 1500, 6000) * env(int(SR * 0.03), 0.002, 0.025), 1.2, 0.6)
save('bottle_write', buf, 0.3)
# the bottle is let go: glass set down on something that gives, and the stream ringing once as it takes it
buf = np.zeros(int(SR * 1.8))
place(buf, band(noise(0.12), 300, 2500) * env(int(SR * 0.12), 0.004, 0.11), 0.0, 0.6)
place(buf, bell(hz('A5'), 0.5, 1.2, 0.12), 0.01, 0.35)
place(buf, glide(700, 320, 0.25, 0.5) * env(int(SR * 0.25), 0.01, 0.22), 0.03, 0.3)
place(buf, bell(hz('E5'), 1.5, 0.7, 0.5), 0.25, 0.3)
place(buf, bell(hz('B5'), 1.3, 0.6, 0.45), 0.4, 0.15)
save('bottle_cast', buf, 0.4)
# a bottle is uncorked: the cork, a breath of old air, paper unrolled
buf = np.zeros(int(SR * 1.5))
place(buf, glide(380, 900, 0.05, 0.6) * env(int(SR * 0.05), 0.002, 0.045), 0.0, 0.8)
place(buf, band(noise(0.06), 200, 1800) * env(int(SR * 0.06), 0.002, 0.055), 0.0, 0.7)
place(buf, bell(hz('D6'), 0.4, 1.0, 0.1), 0.02, 0.2)
place(buf, band(noise(0.5), 500, 3000) * env(int(SR * 0.5), 0.1, 0.4) * 0.3, 0.1, 1.0)
place(buf, band(noise(0.6), 3000, 9000) * env(int(SR * 0.6), 0.15, 0.3) * (0.5 + 0.5 * np.sin(2 * math.pi * 11 * t(0.6)) ** 2), 0.5, 0.35)
save('bottle_open', buf, 0.35)

# ---- the double
# it sets off: one's own footsteps, a beat late and a tone low, going away
buf = np.zeros(int(SR * 1.8))
for k in range(7):
    place(buf, band(noise(0.05), 120, 700) * env(int(SR * 0.05), 0.002, 0.045), 0.05 + k * 0.2, 0.7 - k * 0.07)
    place(buf, band(noise(0.03), 1500, 4000) * env(int(SR * 0.03), 0.002, 0.025), 0.06 + k * 0.2, 0.2 - k * 0.02)
place(buf, glide(hz('A3'), hz('E3'), 1.4, 0.8) * env(int(SR * 1.4), 0.1, 1.2), 0.0, 0.25)
save('double_runs', buf, 0.4)
# outrun: the low tone breaks into the bright one it was the shadow of
buf = np.zeros(int(SR * 2.4))
place(buf, glide(hz('E3'), hz('A3'), 0.4, 1.0) * env(int(SR * 0.4), 0.05, 0.3), 0.0, 0.3)
for k, note in enumerate(('A4', 'C#5', 'E5', 'A5')):
    place(buf, bell(hz(note), 1.6, 0.9, 0.45), 0.25 + k * 0.13, 0.32)
place(buf, band(noise(0.8), 3000, 9000) * env(int(SR * 0.8), 0.05, 0.7) * 0.08, 0.25, 1.0)
save('double_won', buf, 0.42)
# it was there first: a breath out, and the tone sinking away under it
buf = np.zeros(int(SR * 2.0))
place(buf, band(noise(1.2), 300, 2000) * env(int(SR * 1.2), 0.2, 0.9) ** 2, 0.0, 0.5)
place(buf, glide(hz('A3'), hz('D3'), 1.6, 0.7) * env(int(SR * 1.6), 0.1, 1.4), 0.1, 0.3)
save('double_lost', buf, 0.38)

# ---- a dream within a dream
# weight turns over: a note that falls, stops, and is the same note rising
buf = np.zeros(int(SR * 2.6))
place(buf, glide(hz('E5'), hz('E3'), 0.9, 1.6) * env(int(SR * 0.9), 0.05, 0.4), 0.0, 0.4)
place(buf, band(noise(0.25), 100, 600) * env(int(SR * 0.25), 0.01, 0.22), 0.85, 0.7)
place(buf, glide(hz('E3'), hz('E5'), 1.1, 0.6) * env(int(SR * 1.1), 0.1, 0.8), 0.95, 0.35)
place(buf, bell(hz('B5'), 1.2, 0.8, 0.4), 1.7, 0.25)
place(buf, bell(hz('E6'), 1.0, 0.7, 0.35), 1.85, 0.15)
save('inner_enter', buf, 0.42)
# and rights itself: the same, the other way about, shorter
buf = np.zeros(int(SR * 1.8))
place(buf, glide(hz('E3'), hz('E5'), 0.6, 1.4) * env(int(SR * 0.6), 0.05, 0.3), 0.0, 0.35)
place(buf, glide(hz('E5'), hz('A3'), 0.7, 0.7) * env(int(SR * 0.7), 0.05, 0.5), 0.5, 0.35)
place(buf, band(noise(0.2), 100, 600) * env(int(SR * 0.2), 0.01, 0.18), 1.1, 0.6)
save('inner_leave', buf, 0.4)

# ---- the nest of the Eater
# the bowl takes what it is given: something wet closing, and a low note of thanks nobody asked for
buf = np.zeros(int(SR * 1.6))
place(buf, band(noise(0.18), 200, 1600) * env(int(SR * 0.18), 0.01, 0.16), 0.0, 0.6)
place(buf, glide(300, 90, 0.35, 0.6) * env(int(SR * 0.35), 0.02, 0.3), 0.05, 0.45)
place(buf, bell(hz('D3'), 1.2, 0.4, 0.5), 0.3, 0.35)
save('offering_taken', buf, 0.42)
# the maw opens: bone on bone, slowly, and breath out of the dark behind
buf = np.zeros(int(SR * 3.2))
for k in range(9):
    place(buf, band(noise(0.06), 900, 3500) * env(int(SR * 0.06), 0.003, 0.05), 0.1 + k * 0.17 + 0.03 * (k % 2), 0.5)
    place(buf, bell(hz('F2') * (1.0 + 0.03 * k), 0.3, 0.6, 0.08), 0.1 + k * 0.17, 0.25)
place(buf, band(noise(1.8), 120, 900) * env(int(SR * 1.8), 0.9, 0.8), 1.2, 0.5)
place(buf, growl(38, 1.6, 6, 0.2) * env(int(SR * 1.6), 0.8, 0.7), 1.4, 0.4)
save('maw_opens', buf, 0.45)
# the way falls into the void: stone letting go, twice over
for n, shift in enumerate((1.0, 0.8), 1):
    buf = np.zeros(int(SR * 1.4))
    for k in range(6):
        place(buf, band(noise(0.09), 150 * shift, 1400 * shift) * env(int(SR * 0.09), 0.004, 0.08), 0.02 + k * 0.11 * shift + 0.02 * ((k * 7) % 3), 0.7 - k * 0.08)
    place(buf, band(noise(0.9), 60, 300) * env(int(SR * 0.9), 0.05, 0.8) ** 2, 0.1, 0.5)
    save(f'nest_crumbles_{n}', buf, 0.4)
# a seam tears: thread going, stitch by stitch, and light getting in
buf = np.zeros(int(SR * 1.1))
for k in range(8):
    place(buf, band(noise(0.03), 2500, 8000) * env(int(SR * 0.03), 0.002, 0.025), k * 0.06, 0.5)
place(buf, band(noise(0.5), 600, 3000) * env(int(SR * 0.5), 0.3, 0.15), 0.0, 0.35)
place(buf, bell(hz('A5'), 0.8, 0.9, 0.3), 0.45, 0.3)
save('seam_tears', buf, 0.4)

# ---- the Eater of Dreams
# asleep: breath in and breath out, very far down
buf = np.zeros(int(SR * 4.4))
place(buf, band(noise(1.8), 60, 420) * env(int(SR * 1.8), 1.1, 0.6), 0.0, 0.6)
place(buf, growl(31, 1.6, 4, -0.1) * env(int(SR * 1.6), 0.9, 0.6), 0.1, 0.3)
place(buf, band(noise(2.0), 50, 320) * env(int(SR * 2.0), 0.4, 1.5), 2.1, 0.5)
place(buf, growl(29, 1.8, 3, 0.15) * env(int(SR * 1.8), 0.3, 1.4), 2.2, 0.25)
save('eater_sleeps', buf, 0.4)
# awake and idle: a stomach the size of a room
for n, (f0, dur) in enumerate(((36, 2.2), (42, 1.8)), 1):
    buf = np.zeros(int(SR * (dur + 0.6)))
    place(buf, growl(f0, dur, 9, 0.2) * env(int(SR * dur), 0.4, dur * 0.5), 0.0, 0.7)
    place(buf, band(noise(dur), 80, 500) * env(int(SR * dur), 0.5, dur * 0.4) * (0.6 + 0.4 * np.sin(2 * math.pi * 5 * t(dur))), 0.0, 0.4)
    for k in range(3):
        place(buf, glide(180 + 60 * k, 90, 0.2, 0.5) * env(int(SR * 0.2), 0.02, 0.17), dur * 0.5 + k * 0.18, 0.18)
    save(f'eater_ambient_{n}', buf, 0.45)
# it roars: everything it has eaten, at once
buf = np.zeros(int(SR * 3.6))
place(buf, growl(44, 2.8, 15, 0.3), 0.0, 0.9)
place(buf, growl(66, 2.4, 11, 0.4) * env(int(SR * 2.4), 0.15, 1.6), 0.1, 0.5)
place(buf, voice(150, 1.8, [(600, 200, 1.0), (1300, 300, 0.5), (2600, 400, 0.2)], 0.05) * env(int(SR * 1.8), 0.2, 1.2), 0.2, 0.3)
place(buf, band(noise(2.6), 70, 600) * env(int(SR * 2.6), 0.2, 2.0), 0.0, 0.6)
place(buf, band(noise(1.5), 2000, 7000) * env(int(SR * 1.5), 0.05, 1.3) ** 2 * 0.3, 0.3, 1.0)
save('eater_roars', buf, 0.62)
# it bites: jaws meeting through something that was a floor
buf = np.zeros(int(SR * 0.9))
place(buf, band(noise(0.05), 1500, 7000) * decay(int(SR * 0.05), 0.012), 0.0, 1.0)
place(buf, glide(220, 50, 0.22) * decay(int(SR * 0.22), 0.05), 0.005, 0.9)
for k in range(4):
    place(buf, band(noise(0.06), 300, 2500) * env(int(SR * 0.06), 0.003, 0.05), 0.08 + k * 0.07, 0.5 - k * 0.1)
place(buf, band(noise(0.5), 80, 400) * env(int(SR * 0.5), 0.02, 0.45) ** 2, 0.02, 0.5)
save('eater_bites', buf, 0.6)
# it feeds on dreams: the sound of dreams, drawn thin and going down
buf = np.zeros(int(SR * 1.8))
for k, note in enumerate(('E6', 'C6', 'A5', 'F5', 'D5', 'B4')):
    place(buf, bell(hz(note), 0.5, 0.9, 0.12), k * 0.13, 0.3 - k * 0.03)
place(buf, band(noise(1.2), 400, 2500) * env(int(SR * 1.2), 0.7, 0.3) * (0.5 + 0.5 * np.sin(2 * math.pi * 13 * t(1.2)) ** 2), 0.0, 0.35)
place(buf, glide(400, 110, 0.5, 0.7) * env(int(SR * 0.5), 0.05, 0.4), 1.0, 0.3)
save('eater_sips', buf, 0.4)
# it draws breath to swallow: the air going one way
buf = np.zeros(int(SR * 2.0))
place(buf, band(noise(1.6), 200, 2400) * env(int(SR * 1.6), 1.4, 0.15) ** 1.5, 0.0, 0.8)
place(buf, glide(60, 150, 1.6, 1.8) * env(int(SR * 1.6), 1.3, 0.2), 0.0, 0.35)
place(buf, band(noise(1.6), 3000, 9000) * env(int(SR * 1.6), 1.4, 0.1) ** 2 * 0.25, 0.0, 1.0)
save('eater_inhales', buf, 0.5)
# and swallows
buf = np.zeros(int(SR * 1.3))
place(buf, glide(260, 70, 0.3, 0.6) * env(int(SR * 0.3), 0.02, 0.26), 0.0, 0.7)
place(buf, band(noise(0.25), 150, 1200) * env(int(SR * 0.25), 0.01, 0.22), 0.02, 0.6)
place(buf, glide(120, 45, 0.5, 0.8) * env(int(SR * 0.5), 0.05, 0.4), 0.35, 0.6)
place(buf, band(noise(0.6), 50, 250) * env(int(SR * 0.6), 0.1, 0.45), 0.4, 0.5)
save('eater_swallows', buf, 0.5)
# it is torn open from inside: the same roar with no breath behind it, and dreams coming out
buf = np.zeros(int(SR * 2.6))
place(buf, band(noise(0.12), 400, 5000) * env(int(SR * 0.12), 0.003, 0.11), 0.0, 0.9)
place(buf, growl(80, 1.4, 21, 0.6) * env(int(SR * 1.4), 0.02, 1.2), 0.03, 0.7)
place(buf, voice(240, 0.9, [(800, 250, 1.0), (1700, 350, 0.5)], 0.08) * env(int(SR * 0.9), 0.03, 0.8), 0.05, 0.3)
for k, note in enumerate(('C5', 'E5', 'G5', 'C6', 'E6')):
    place(buf, bell(hz(note), 1.3, 0.9, 0.4), 0.5 + k * 0.1, 0.22)
save('eater_bursts', buf, 0.55)
# it chokes: a great throat closing on something that will not go down
buf = np.zeros(int(SR * 2.2))
for k in range(4):
    place(buf, growl(70 - k * 6, 0.3, 27, 0.5) * env(int(SR * 0.3), 0.01, 0.26), k * 0.38, 0.7 - k * 0.1)
    place(buf, band(noise(0.1), 500, 3000) * env(int(SR * 0.1), 0.005, 0.09), k * 0.38 + 0.02, 0.4)
place(buf, band(noise(0.8), 100, 700) * env(int(SR * 0.8), 0.1, 0.65), 1.4, 0.4)
save('eater_stunned', buf, 0.5)
x = growl(90, 0.7, 33, 0.45) * env(int(SR * 0.7), 0.01, 0.55, 1.4)
place(x, band(noise(0.2), 1200, 5000) * decay(int(SR * 0.2), 0.04), 0.0, 0.5)
save('eater_hurt', x, 0.6)
# it comes apart: the roar falling, and after it every dream it had in it, let go
buf = np.zeros(int(SR * 6.0))
place(buf, growl(60, 3.2, 13, 0.75) * env(int(SR * 3.2), 0.02, 2.6), 0.0, 0.8)
place(buf, band(noise(3.0), 80, 900) * env(int(SR * 3.0), 0.1, 2.6) ** 1.5, 0.0, 0.5)
for k in range(14):
    note = ('C4', 'E4', 'G4', 'B4', 'D5', 'E5', 'G5', 'B5', 'D6', 'E6')[(k * 3) % 10]
    place(buf, bell(hz(note), 1.8, 0.8, 0.5), 1.6 + k * 0.22, 0.2)
place(buf, band(noise(3.0), 3000, 9000) * env(int(SR * 3.0), 1.0, 1.8) * 0.06, 1.6, 1.0)
save('eater_dies', buf, 0.55)
# the mantle catches its wearer: cloth filling with air, and the ground given back
buf = np.zeros(int(SR * 1.6))
place(buf, band(noise(0.5), 300, 2500) * env(int(SR * 0.5), 0.35, 0.12), 0.0, 0.6)
place(buf, glide(hz('E4'), hz('E5'), 0.5, 0.6) * env(int(SR * 0.5), 0.1, 0.35), 0.1, 0.3)
place(buf, bell(hz('B5'), 1.0, 0.8, 0.35), 0.55, 0.3)
place(buf, bell(hz('E6'), 0.9, 0.7, 0.3), 0.68, 0.18)
save('mantle_catches', buf, 0.4)

# ---------------------------------------------------------------- the seventh stage: the Weaver, the anchor, the Source
# the anchor is set down: stone on the stream, a low note that takes hold, and a thread of light going up from it
buf = np.zeros(int(SR * 2.4))
place(buf, band(noise(0.12), 80, 700) * decay(int(SR * 0.12), 0.03), 0.0, 0.9)
place(buf, np.sin(2 * math.pi * hz('E2') * t(1.8)) * env(int(SR * 1.8), 0.02, 1.6) ** 1.5, 0.02, 0.6)
place(buf, bell(hz('E4'), 1.6, 0.7, 0.5), 0.12, 0.3)
place(buf, glide(hz('B4'), hz('B6'), 1.2, 1.6) * env(int(SR * 1.2), 0.3, 0.7) * 0.5, 0.5, 0.2)
place(buf, bell(hz('B6'), 0.9, 0.8, 0.3), 1.45, 0.12)
save('anchor_set', buf, 0.5)
# the anchor draws its dreamer to it: the thread taken up fast, and the stop at the end of it
buf = np.zeros(int(SR * 1.8))
place(buf, glide(hz('B6'), hz('E3'), 0.7, 0.5) * env(int(SR * 0.7), 0.05, 0.3), 0.0, 0.3)
place(buf, band(noise(0.7), 600, 5000) * env(int(SR * 0.7), 0.5, 0.12), 0.0, 0.35)
place(buf, np.sin(2 * math.pi * hz('E2') * t(0.9)) * decay(int(SR * 0.9), 0.18), 0.68, 0.7)
place(buf, bell(hz('E5'), 1.0, 0.8, 0.35), 0.7, 0.3)
place(buf, bell(hz('B5'), 0.9, 0.7, 0.3), 0.82, 0.18)
save('anchor_pull', buf, 0.5)
# one becomes a Weaver: a loom worked once, slowly, and a chord opening over it
buf = np.zeros(int(SR * 5.0))
for k in range(6):
    place(buf, band(noise(0.09), 200, 1800) * decay(int(SR * 0.09), 0.02), k * 0.28, 0.35)
    place(buf, band(noise(0.05), 1500, 6000) * decay(int(SR * 0.05), 0.012), k * 0.28 + 0.14, 0.25)
for k, note in enumerate(('E3', 'B3', 'E4', 'G#4', 'B4', 'E5', 'G#5', 'B5')):
    place(buf, bell(hz(note), 3.2, 0.7, 0.9), 0.5 + k * 0.24, 0.24)
place(buf, band(noise(3.5), 2500, 9000) * env(int(SR * 3.5), 1.5, 1.8) * 0.05, 1.2, 1.0)
save('weaver_rank', buf, 0.5)
# the veil of the Source turns one back: a sheet of glass struck soft, and the breath pushed out of one
buf = np.zeros(int(SR * 1.8))
place(buf, bell(hz('C6'), 1.4, 1.2, 0.3), 0.0, 0.3)
place(buf, bell(hz('F#6'), 1.2, 1.2, 0.25), 0.03, 0.22)
place(buf, bell(hz('B6'), 1.0, 1.0, 0.2), 0.07, 0.14)
place(buf, band(noise(0.5), 200, 1400) * env(int(SR * 0.5), 0.03, 0.42) ** 2, 0.02, 0.5)
place(buf, glide(hz('A3'), hz('D3'), 0.5, 0.7) * env(int(SR * 0.5), 0.02, 0.4), 0.02, 0.3)
save('source_veil', buf, 0.45)
# deeper into the Source than ever: water somewhere under everything, and three notes that go down and do not come back up
buf = np.zeros(int(SR * 4.0))
place(buf, band(noise(3.8), 150, 900) * env(int(SR * 3.8), 1.0, 2.2) * 0.25, 0.0, 1.0)
for k, note in enumerate(('B5', 'F#5', 'D5')):
    place(buf, bell(hz(note), 2.4, 0.6, 0.8), 0.3 + k * 0.55, 0.3)
place(buf, np.sin(2 * math.pi * hz('D2') * t(2.6)) * env(int(SR * 2.6), 0.8, 1.6), 1.2, 0.4)
save('source_deeper', buf, 0.45)
# a seed is told its rule: a husk turned between the fingers, and something inside it answering
buf = np.zeros(int(SR * 0.9))
place(buf, band(noise(0.06), 900, 4000) * decay(int(SR * 0.06), 0.015), 0.0, 0.5)
place(buf, band(noise(0.05), 700, 3000) * decay(int(SR * 0.05), 0.012), 0.11, 0.4)
place(buf, growl(140, 0.45, 23, 0.3) * env(int(SR * 0.45), 0.05, 0.35) * 0.5, 0.2, 0.5)
place(buf, bell(hz('D#4'), 0.5, 0.5, 0.2), 0.22, 0.15)
save('seed_rule', buf, 0.4)

# ---------------------------------------------------------------- the loom of dreams and what comes off it
# the loom at work: the shed opens, the shuttle goes through, the beater comes home
for k, (thud, pitch) in enumerate(((0.9, 1.0), (0.75, 1.12))):
    buf = np.zeros(int(SR * 0.7))
    place(buf, band(noise(0.05), 1500, 6000) * decay(int(SR * 0.05), 0.012), 0.0, 0.3)
    place(buf, band(noise(0.22), 2500, 8000) * env(int(SR * 0.22), 0.02, 0.18) * 0.5, 0.06, 0.35)
    place(buf, band(noise(0.1), 150, 1200) * decay(int(SR * 0.1), 0.025), 0.3, thud)
    place(buf, np.sin(2 * math.pi * 180 * pitch * t(0.12)) * decay(int(SR * 0.12), 0.03), 0.3, 0.4)
    place(buf, bell(hz('E5') * pitch, 0.3, 0.5, 0.12), 0.31, 0.08)
    save(f'loom_work_{k + 1}', buf, 0.4)
# the loom is set up in a dream: wood settling, and a heart taking up its beat inside it
buf = np.zeros(int(SR * 3.0))
place(buf, band(noise(0.15), 120, 900) * decay(int(SR * 0.15), 0.04), 0.0, 0.8)
for k in range(4):
    place(buf, np.sin(2 * math.pi * 62 * t(0.22)) * decay(int(SR * 0.22), 0.05), 0.45 + k * 0.55, 0.7)
    place(buf, np.sin(2 * math.pi * 54 * t(0.2)) * decay(int(SR * 0.2), 0.05), 0.62 + k * 0.55, 0.45)
place(buf, bell(hz('E4'), 2.0, 0.6, 0.7), 0.4, 0.22)
place(buf, bell(hz('B4'), 1.8, 0.6, 0.6), 0.9, 0.16)
save('loom_set', buf, 0.5)
# an island is given to the dream: a bolt of cloth shaken out, and ground answering somewhere out in the dark
buf = np.zeros(int(SR * 2.6))
place(buf, band(noise(0.6), 400, 4000) * env(int(SR * 0.6), 0.08, 0.5), 0.0, 0.45)
place(buf, band(noise(0.3), 800, 6000) * env(int(SR * 0.3), 0.02, 0.26), 0.25, 0.3)
place(buf, np.sin(2 * math.pi * hz('A1') * t(1.6)) * env(int(SR * 1.6), 0.3, 1.2), 0.7, 0.6)
for k, note in enumerate(('A4', 'C#5', 'E5', 'A5')):
    place(buf, bell(hz(note), 1.2, 0.7, 0.45), 0.8 + k * 0.16, 0.2)
save('isle_woven', buf, 0.45)
# a snare closes: threads drawn tight all at once
buf = np.zeros(int(SR * 0.8))
place(buf, glide(300, 2400, 0.09, 0.5) * env(int(SR * 0.09), 0.005, 0.07), 0.0, 0.5)
place(buf, band(noise(0.06), 2000, 9000) * decay(int(SR * 0.06), 0.012), 0.08, 0.7)
place(buf, np.sin(2 * math.pi * 1900 * t(0.5)) * decay(int(SR * 0.5), 0.07) * (1 + 0.5 * np.sin(2 * math.pi * 31 * t(0.5))), 0.09, 0.3)
place(buf, bell(hz('G#6'), 0.5, 1.0, 0.15), 0.1, 0.15)
save('snare_snaps', buf, 0.45)
# a loop turns someone back: the same three notes up, and then the same three again from the start
buf = np.zeros(int(SR * 1.5))
for r in range(2):
    for k, note in enumerate(('D5', 'F#5', 'A5')):
        place(buf, bell(hz(note), 0.5, 0.8, 0.16), r * 0.5 + k * 0.11, 0.3 if r == 0 else 0.2)
place(buf, band(noise(0.5), 500, 3000) * env(int(SR * 0.5), 0.2, 0.25) * 0.4, 0.0, 0.5)
save('loop_turns', buf, 0.4)
# a false floor gives way: the stone was never stone
buf = np.zeros(int(SR * 1.2))
place(buf, band(noise(0.08), 100, 800) * decay(int(SR * 0.08), 0.02), 0.0, 0.8)
place(buf, band(noise(0.7), 300, 3500) * env(int(SR * 0.7), 0.02, 0.65) ** 2, 0.02, 0.5)
place(buf, glide(420, 90, 0.6, 0.7) * env(int(SR * 0.6), 0.01, 0.55) * 0.5, 0.03, 0.5)
save('floor_gives', buf, 0.5)
# a woven guardian is roused: a thread pulled through cloth, long, and the figure drawing itself up
buf = np.zeros(int(SR * 1.4))
place(buf, band(noise(0.7), 1200, 7000) * env(int(SR * 0.7), 0.5, 0.15) * 0.6, 0.0, 0.5)
place(buf, glide(hz('E3'), hz('B3'), 0.7, 1.4) * env(int(SR * 0.7), 0.3, 0.3), 0.1, 0.35)
place(buf, bell(hz('B4'), 0.8, 0.6, 0.3), 0.7, 0.25)
save('guardian_wakes', buf, 0.45)
# it strikes: a wet rope swung
buf = np.zeros(int(SR * 0.5))
place(buf, band(noise(0.18), 300, 3000) * env(int(SR * 0.18), 0.12, 0.05), 0.0, 0.6)
place(buf, band(noise(0.07), 100, 1200) * decay(int(SR * 0.07), 0.018), 0.17, 0.9)
place(buf, np.sin(2 * math.pi * 110 * t(0.15)) * decay(int(SR * 0.15), 0.035), 0.17, 0.5)
save('guardian_strikes', buf, 0.5)
# it is cut: threads parting
buf = np.zeros(int(SR * 0.45))
for k in range(4):
    place(buf, band(noise(0.03), 2500, 9000) * decay(int(SR * 0.03), 0.008), k * 0.045, 0.6 - k * 0.1)
place(buf, glide(700, 500, 0.3, 1.0) * env(int(SR * 0.3), 0.01, 0.28) * 0.4, 0.02, 0.4)
save('guardian_hurt', buf, 0.4)
# it comes apart: the whole figure unwinding onto the ground
buf = np.zeros(int(SR * 1.8))
place(buf, band(noise(1.4), 900, 7000) * env(int(SR * 1.4), 0.05, 1.3) ** 1.5, 0.0, 0.6)
place(buf, glide(hz('B3'), hz('E2'), 1.2, 0.6) * env(int(SR * 1.2), 0.02, 1.1) * 0.5, 0.0, 0.45)
for k in range(6):
    place(buf, band(noise(0.03), 2000, 8000) * decay(int(SR * 0.03), 0.008), 0.1 + k * 0.17, 0.35)
save('guardian_falls', buf, 0.45)

# ---------------------------------------------------------------- the hotel has a book of sounds of its own
exec(compile(open(os.path.join(HERE, 'hotel_sounds.py'), encoding='utf-8').read(), 'hotel_sounds.py', 'exec'))

want = set(open(os.path.join(HERE, 'sound_files.txt')).read().split())
if want - MADE:
    sys.exit('sounds not made: ' + ', '.join(sorted(want - MADE)))
if MADE - want:
    sys.exit('sounds made but not used: ' + ', '.join(sorted(MADE - want)))
print('sounds written:', len(MADE))
