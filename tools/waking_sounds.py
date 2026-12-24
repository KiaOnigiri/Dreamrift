# The sounds of the chapter of false awakenings. Run from gen_sounds.py after the sounds of the mod itself: it uses the same few tools.
# By itself (python3 tools/waking_sounds.py) it makes only these, and leaves the others as they lie.
if __name__ == '__main__' and 'MADE' not in globals():
    import os
    _here = os.path.dirname(os.path.abspath(__file__))
    exec(open(os.path.join(_here, 'gen_sounds.py'), encoding='utf-8').read().split('# ---------------------------------------------------------------- the lullaby')[0])
RNG = np.random.default_rng(20261224)
os.makedirs(os.path.join(OUT, 'waking'), exist_ok=True)
def pluck(freq, dur, soft=0.5, half=0.5):
    """A thread drawn tight and let go: a short burst of noise going round and round in a loop as long as the note, losing its edge."""
    n = int(SR * dur)
    p = SR / freq
    k = int(p)
    x = band(RNG.standard_normal(k), 60, 9000 * soft + 900)
    x -= x.mean()
    out = np.zeros(n)
    buf = x.copy()
    frac = p - k
    damp = 0.5 ** (1.0 / (freq * half))
    last = 0.0
    for i in range(n):
        a = buf[i % k]
        out[i] = a
        b = buf[(i + 1) % k]
        v = damp * ((0.5 + 0.5 * frac * 0.5) * a + (0.5 - 0.5 * frac * 0.5) * b)
        buf[i % k] = v
    return out

def ting(freq, dur, half=0.25, thin=1.0):
    """A small coin struck: its partials lie wide apart and do not agree."""
    x = t(dur)
    out = np.zeros_like(x)
    for ratio, amp, h in [(1.0, 1.0, half), (1.52, 0.55, half * 0.8), (2.31, 0.5 * thin, half * 0.6), (3.47, 0.35 * thin, half * 0.4), (5.11, 0.18 * thin, half * 0.25)]:
        out += amp * np.sin(2 * math.pi * freq * ratio * x) * decay(len(x), h)
    out[:int(SR * 0.0015)] *= np.linspace(0, 1, int(SR * 0.0015))
    return out

for k, f in ((1, hz('A4')), (2, hz('A4') * 1.003)):
    buf = np.zeros(int(SR * 1.5))
    place(buf, band(noise(0.05), 1800, 7000) * decay(int(SR * 0.05), 0.012), 0.0, 0.16)
    place(buf, pluck(f, 1.4, 0.45, 0.42), 0.012, 0.9)
    place(buf, pluck(f * 2, 1.2, 0.4, 0.3), 0.014, 0.25)
    place(buf, np.sin(2 * math.pi * f * t(1.3)) * decay(int(SR * 1.3), 0.3), 0.012, 0.25)
    save(f'waking/stitch{k}', buf * env(len(buf), 0.0, 0.3), 0.42)

# the cloth of a dream comes apart: a long slow tearing that runs, stitch after stitch lets go, and air comes through
buf = np.zeros(int(SR * 3.4))
rip = band(noise(2.4), 700, 5200)
x = t(2.4)
grain = np.interp(x, np.linspace(0, 2.4, 170), np.abs(RNG.standard_normal(170)) ** 1.6)
place(buf, rip * grain * env(int(SR * 2.4), 0.25, 1.1), 0.0, 0.5)
at = 0.12
gap = 0.2
for k in range(17):
    place(buf, pluck(hz('A4') * 2 ** (RNG.integers(-7, 8) / 12), 0.35, 0.5, 0.09), at, 0.42 * (1 - k / 26))
    place(buf, band(noise(0.02), 2200, 9000) * decay(int(SR * 0.02), 0.005), at, 0.5)
    at += gap
    gap = max(0.045, gap * 0.87)
wind = band(noise(3.0), 180, 1500) * env(int(SR * 3.0), 1.4, 1.5)
place(buf, wind, 0.4, 0.34)
for note, when in (('A3', 0.9), ('E4', 1.15), ('A4', 1.4), ('C#5', 1.7)):
    place(buf, np.sin(2 * math.pi * hz(note) * t(1.7)) * env(int(SR * 1.7), 0.35, 1.2), when, 0.13)
save('waking/seams', buf, 0.6)

def crow(base, rough, last):
    """A rooster from across the yard: four cries, the third the highest, the last long and falling, through a narrow throat."""
    buf = np.zeros(int(SR * 2.7))
    at = 0.05
    for f0, f1, f2, dur, amp in [(0.78, 0.95, 0.9, 0.17, 0.7), (0.9, 1.02, 0.98, 0.14, 0.65), (1.02, 1.26, 1.2, 0.3, 0.95), (1.18, 1.24, 0.86, last, 1.0)]:
        n = int(SR * dur)
        u = np.linspace(0, 1, n)
        f = base * np.where(u < 0.3, f0 + (f1 - f0) * (u / 0.3), f1 + (f2 - f1) * (np.clip(u - 0.3, 0, 1) / 0.7) ** 1.7)
        f *= 1 + 0.012 * np.sin(2 * math.pi * 23 * u * dur) + 0.006 * np.interp(u, np.linspace(0, 1, 60), RNG.standard_normal(60))
        ph = 2 * math.pi * np.cumsum(f) / SR
        s = np.zeros(n)
        for h, g in ((1, 0.55), (2, 1.0), (3, 0.8), (4, 0.42), (5, 0.25), (6, 0.12), (7, 0.07)):
            s += g * np.sin(ph * h + 0.3 * h * h)
        s = s * (1 + rough * band(RNG.standard_normal(n), 30, 160) * 1.5)
        s = band(s, 650, 4300) + 0.12 * band(RNG.standard_normal(n), 1500, 5200)
        e = np.minimum(1, u / 0.12) * np.minimum(1, (1 - u) / (0.22 if dur < 0.5 else 0.45)) ** 1.2
        place(buf, s * e, at, amp)
        at += dur * 0.93
    # the yard answers a little
    out = buf.copy()
    for d, g in ((0.09, 0.22), (0.17, 0.14), (0.29, 0.08)):
        i = int(SR * d)
        out[i:] += band(buf, 300, 2200)[:-i] * g
    return out
save('waking/rooster1', crow(440.0, 0.35, 0.95), 0.62)
save('waking/rooster2', crow(452.0, 0.45, 1.08), 0.62)

# something is not right: two notes that almost agree, and the thread under them
buf = np.zeros(int(SR * 1.9))
place(buf, bell(hz('E5'), 1.4, 0.35, 0.4), 0.0, 0.5)
place(buf, bell(hz('E5') * 1.028, 1.5, 0.35, 0.45), 0.16, 0.45)
place(buf, pluck(hz('A4'), 1.4, 0.4, 0.4), 0.16, 0.5)
save('waking/check', buf * env(len(buf), 0.0, 0.4), 0.42)

# the dream stands still: all sound is drawn in, then one deep soft stroke, and a ring of glass that does not end
buf = np.zeros(int(SR * 3.2))
n = int(SR * 0.7)
place(buf, band(noise(0.7), 300, 5000) * np.linspace(0, 1, n) ** 3, 0.0, 0.42)
place(buf, glide(hz('A5'), hz('A2'), 0.7, 2.0) * np.linspace(0, 1, n) ** 2.2, 0.0, 0.3)
place(buf, np.sin(2 * math.pi * (46 + 26 * np.exp(-t(1.4) * 9)) * t(1.4)) * decay(int(SR * 1.4), 0.24), 0.7, 0.95)
for f, g in ((hz('E5'), 0.2), (hz('B5'), 0.13), (hz('F#6'), 0.07)):
    x = t(2.3)
    place(buf, np.sin(2 * math.pi * f * x + 1.2 * np.sin(2 * math.pi * 0.7 * x)) * env(len(x), 0.5, 1.5), 0.74, g)
save('waking/lucid', buf, 0.55)
# and moves on: let out like a breath
buf = np.zeros(int(SR * 1.5))
place(buf, band(noise(1.1), 250, 3600) * env(int(SR * 1.1), 0.06, 1.0), 0.0, 0.5)
place(buf, glide(hz('A3'), hz('E4'), 0.9, 0.5) * env(int(SR * 0.9), 0.05, 0.8), 0.0, 0.3)
place(buf, bell(hz('E5'), 1.0, 0.3, 0.22), 0.05, 0.2)
save('waking/lucid_end', buf, 0.45)

# the coin: flicked off a nail and singing as it turns
buf = np.zeros(int(SR * 1.3))
place(buf, band(noise(0.012), 2500, 12000) * decay(int(SR * 0.012), 0.003), 0.0, 0.5)
x = t(1.1)
place(buf, ting(3150, 1.1, 0.28) * (0.62 + 0.38 * np.sin(2 * math.pi * (17 + 5 * x) * x)), 0.004, 0.8)
save('waking/coin_toss', buf, 0.36)
def falls(seed, steps):
    buf = np.zeros(int(SR * 1.5))
    at, gap, g = 0.0, 0.2, 1.0
    for k in range(steps):
        place(buf, ting(2700 * (1 + 0.05 * RNG.standard_normal()), 0.5, 0.1), at, g)
        place(buf, band(noise(0.03), 200, 1600) * decay(int(SR * 0.03), 0.008), at, g * 0.7)
        at += gap
        gap *= 0.62
        g *= 0.66
    return buf
save('waking/coin_fall1', falls(1, 7), 0.4)
save('waking/coin_fall2', falls(2, 8), 0.4)
# on its edge: it rolls round on one spot, faster and fainter, and never lies down
buf = np.zeros(int(SR * 2.7))
place(buf, ting(2700, 0.5, 0.1), 0.0, 0.8)
x = t(2.4)
rate = 7 + 3.2 * x
roll = 0.5 + 0.5 * np.cos(2 * math.pi * np.cumsum(rate) / SR)
ring = sum(g * np.sin(2 * math.pi * f * x) for f, g in ((2380, 0.6), (3620, 0.34), (5490, 0.16)))
place(buf, (ring * 0.55 + band(RNG.standard_normal(len(x)), 1500, 6000) * 0.16) * roll ** 2.2 * env(len(x), 0.05, 1.7), 0.12, 0.62)
for f, g in ((hz('A5'), 0.12), (hz('E6'), 0.07)):
    place(buf, np.sin(2 * math.pi * f * x) * env(len(x), 1.0, 1.2), 0.25, g)
save('waking/coin_edge', buf, 0.4)
buf = np.zeros(int(SR * 0.8))
place(buf, band(noise(0.4), 500, 3800) * env(int(SR * 0.4), 0.09, 0.28), 0.0, 0.5)
place(buf, band(ting(2500, 0.4, 0.07), 0, 3200), 0.2, 0.55)
place(buf, band(noise(0.22), 300, 2400) * env(int(SR * 0.22), 0.05, 0.16), 0.34, 0.35)
save('waking/coin_pillow', buf, 0.34)
