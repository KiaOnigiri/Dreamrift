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

