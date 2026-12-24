"""The music of the mod. There is one tune in it, the lullaby, and everything else is that tune asleep: slowed, turned over, heard through a wall, sung by the wrong throat.

A piece is a Page: lines written as `note:beats` (a chord with +, a rest with -, loudness after a second colon), given to an instrument, and put into rooms. The last touch
sets the balance of a page over pitch the way the soft music of the game itself is balanced: dark, with little above two thousand hertz.
"""
from .kit import *
from .foley import wind, breath, thud, burst, creak, tick, bubbles, paper, whoosh
from .speech import babble, whispered, hummed
from .made import *

T1 = 'E5:1 G5:1 E5:1 D5:2 C5:1 A4:1 C5:1 D5:1 E5:3'
T2 = 'E5:1 G5:1 A5:1 G5:2 E5:1 D5:1 C5:1 D5:1 C5:3'
T3 = 'A4:1 C5:1 E5:1 D5:2 B4:1 C5:1 D5:1 B4:1 A4:3'
TUNE_ = T1 + ' ' + T2 + ' ' + T3

def read(text, at=0.0, up=0):
    """A line of notes: [(names, beat, beats, how loud)]. up moves it by semitones."""
    out = []
    for w in text.replace('|', ' ').split():
        p = w.split(':'); n = float(p[1]) if len(p) > 1 else 1.0; v = float(p[2]) if len(p) > 2 else 1.0
        if p[0] != '-': out.append(([hz(q) * 2 ** (up / 12) for q in p[0].split('+')], at, n, v))
        at += n
    return out
def beats(text): return sum(float(w.split(':')[1]) if ':' in w else 1.0 for w in text.replace('|', ' ').split())

# ------------------------------------------------------------------------------------------------------------------ those who play: (hertz, seconds, how loud 0 to 1, name) -> one line or two

def pno(f, s, v, n): return piano(f, max(2.4, s + 1.8), 0.16 + 0.42 * v, None, 0.75, n) * (0.35 + 0.65 * v)
def far_pno(f, s, v, n): return lp(piano(f, max(3.0, s + 2.4), 0.12 + 0.25 * v, None, 1.0, n), 900, 1) * (0.35 + 0.65 * v)
def box(f, s, v, n): return bell(f, 2.4, 'musicbox', 1.7, 0.8 + 0.3 * v, 0.0012, 0.0008, n) * (0.4 + 0.6 * v)
def cel(f, s, v, n): return bell(f, 3.0, 'celesta', 2.3, 0.7, 0.001, 0.002, n) * (0.4 + 0.6 * v)
def kal(f, s, v, n): return bell(f, 2.4, 'kalimba', 1.8, 0.6 + 0.3 * v, 0.001, 0.002, n) * (0.4 + 0.6 * v)
def gls(f, s, v, n): return bell(f, max(3.5, s + 2.0), 'glass', max(3.0, s + 1.5), 0.45, 0.0016, 0.06, n) * (0.4 + 0.6 * v)
def bwl(f, s, v, n): return bell(f, max(5.0, s + 3.0), 'bowl', max(4.5, s + 2.5), 0.45, 0.0014, 0.12, n) * (0.4 + 0.6 * v)
def hrp(f, s, v, n): return pluck(f, max(2.2, min(4.0, s + 1.6)), 0.25 + 0.25 * v, 2.6, n) * (0.4 + 0.6 * v)
def tol(f, s, v, n): return bell(f, 6.5, 'church', 5.5, 0.75, 0.0014, 0.003, n) * (0.4 + 0.6 * v)
def flt(f, s, v, n): return pipe(f, s + 0.12, 0.30, 0.10, 0.20, 0.006, n) * (0.5 + 0.5 * v)
def back(f, s, v, n): x = bell(f, 2.2, 'celesta', 1.7, 0.7, 0.001, 0.002, n)[::-1] * (0.4 + 0.6 * v); return x                                  # (put so that it ends on its beat: see Page.play)
def low_(f, s, v, n): x = T(s + 0.6); return np.sin(TAU * f * x) * swell(s + 0.6, min(0.5, s / 3), 0.6) * v
def bow(bright=0.7, attack=0.7, release=1.4, voices=4): return lambda f, s, v, n: strings(f, s + release, voices, bright * (0.6 + 0.4 * v), min(attack, s * 0.6), release, n) * (0.35 + 0.65 * v)
def stab(bright=1.0): return lambda f, s, v, n: strings(f, s + 0.10, 3, bright * (0.6 + 0.5 * v), 0.012, 0.09, n) * (0.35 + 0.65 * v)
def sing(vowel='u', attack=0.8, release=1.4, voices=4, air=0.08): return lambda f, s, v, n: choir(f, s + release, vowel, voices, min(attack, s * 0.6), release, air, n) * (0.35 + 0.65 * v)
def organ(f, s, v, n): return add(*[pipe(f * k, s + 0.15, 0.18, 0.05, 0.14, 0.003, (n, k)) * a for k, a in ((1, 1.0), (2, 0.55), (4, 0.22), (0.5, 0.5))]) * (0.5 + 0.5 * v)

# ------------------------------------------------------------------------------------------------------------------ the page

BEFORE = 8                                                                             # seconds kept free before the first beat, for what ends upon it

class Page:
    def __init__(self, name, bpm, sway=0.03, human=0.014, loop=0.0):
        self.name, self.bpm, self.sway, self.human, self.loop = name, bpm, sway, human, loop; self.bus = {}; self.memory = {}; self.slow = []
        r = seed((name, 'tempo')); self.w = r.uniform(-1, 1, 400)
    def ease(self, *bars): self.slow += list(bars); return self                          # beats before which the hand holds back a little
    def sec(self, b):
        """When a beat falls: the hand hurries and lingers a little, and holds back before the end of a phrase."""
        k = 0.25; n = int(b / k); t = 0.0
        def rate(j): u = j * k / 6.0; i = int(u); f = u - i; q = self.w[i % 400] * (1 - f) + self.w[(i + 1) % 400] * f; h = sum(0.22 * math.exp(-((j * k - e + 0.6) / 0.8) ** 2) for e in self.slow); return 60.0 / self.bpm * (1 + self.sway * q + h)
        if not hasattr(self, 'cum'): self.cum = [0.0]
        while len(self.cum) <= n + 1: self.cum.append(self.cum[-1] + rate(len(self.cum) - 1) * k)
        f = b / k - n; return self.cum[n] * (1 - f) + self.cum[n + 1] * f
    def play(self, to, who, text, at=0.0, up=0, g=1.0, pan=0.0, spreadn=0.0, swellto=None, ends=False, cut=None):
        """Gives a line to somebody. to: the room it goes to; pan -1..1; ends: a note is over (not begun) when its beat comes; swellto: loudness at the end of the line."""
        notes = read(text, at, up) if isinstance(text, str) else [([f * 2 ** (up / 12) for f in fs], b + at, n, v) for fs, b, n, v in text]; r = seed((self.name, to, at, str(text)[:40])); last = max((b + n for _, b, n, _ in notes), default=at)
        for i, (fs, b, n, v) in enumerate(notes):
            if swellto is not None: v = v * (1 + (swellto - 1) * (b - at) / max(1e-6, last - at))
            t = self.sec(b) + self.human * float(r.normal()); s = self.sec(b + n) - self.sec(b); v = float(np.clip(v * r.uniform(0.9, 1.08), 0.05, 1.15))
            for j, f in enumerate(fs):
                key = (id(who), round(f, 2), round(s, 1), round(v * 8)); x = self.memory.get(key)
                if x is None: x = who(f, s, v, (self.name, to, round(f, 1), i % 5)); self.memory[key] = x
                if cut: x = x[..., :int(SR * cut)] * line(min(cut, x.shape[-1] / SR), (0, 1), (cut * 0.8, 1), (cut, 0))[:x.shape[-1]] if x.shape[-1] > int(SR * cut) else x
                q = pan + spreadn * (0 if len(fs) == 1 else 2 * j / (len(fs) - 1) - 1) + spreadn * 0.5 * (r.uniform(-1, 1)); self.put(to, x, t + j * 0.012 * (0 if self.sway == 0 else 1) - (x.shape[-1] / SR if ends else 0), g, q)
        return self
    def put(self, to, x, t, g=1.0, pan=0.0):
        """Anything at all, at a second."""
        a = (float(np.clip(pan, -1, 1)) + 1) * math.pi / 4
        if x.ndim == 1: x = np.stack([x * math.cos(a), x * math.sin(a)]) * 1.4142
        elif pan: x = np.stack([x[0] * min(1.0, 1 - pan * 0.7), x[1] * min(1.0, 1 + pan * 0.7)])
        i = int(SR * (t + BEFORE)); n = x.shape[-1]; y = self.bus.get(to)
        if i < 0: x = x[:, -i:]; n = x.shape[-1]; i = 0
        if y is None or y.shape[-1] < i + n: z = np.zeros((2, i + n + SR * 30), np.float32); self.first = min(getattr(self, 'first', 1e9), t); z[:, :0 if y is None else y.shape[-1]] = 0 if y is None else y; y = self.bus[to] = z
        self.first = min(self.first, t); y[:, i:i + n] += (x * g).astype(np.float32); return self
    def done(self, mixdown, beats_, tail=6.0, tape=0.0, dark=1.0, wet_loop=True):
        """mixdown: room -> (loudness, space, how wet). A page that goes round (loop beats) has its tail laid over its own beginning."""
        off = max(0.0, -self.first); d = self.sec(beats_) + tail + off; m = int(SR * d); a = int(SR * (BEFORE - off)); out = np.zeros((2, m)); self.memory.clear()
        for to in list(self.bus):
            db, kind, wet = mixdown[to]; y = fit(self.bus.pop(to)[:, a:], m).astype(float)
            out += lev(inside(y, kind, wet)[:, :m] if wet else y, db)
        if tape: out = worn(out, tape, self.name)
        out = balance(out, dark)
        if self.loop:
            n = int(SR * self.sec(self.loop)); t = out[:, n:]; out = out[:, :n].copy(); k = min(n, t.shape[-1]); out[:, :k] += t[:, :k] * np.interp(np.arange(k), [0, k * 0.8, k], [1, 1, 0]); return out
        k = int(SR * min(4.0, tail)); out[:, -k:] *= 0.5 + 0.5 * np.cos(np.linspace(0, math.pi, k)); return out[:, int(SR * max(0, off - 0.05)):] if off > 0.1 else out

def worn(x, how, name):
    """An old tape: it runs a little unevenly, and has rubbed off its own heights."""
    n = x.shape[-1]; d = n / SR; r = 1 + how * (0.0035 * wander(d + 0.3, 1.9, (name, 'wow'), -1, 1)[:n] + 0.0012 * wander(d + 0.3, 0.21, (name, 'flutter'), -1, 1)[:n]); y = faster(x, r); y = lp(fit(y, n), 9000 - 3000 * how, 1); return y + np.stack([noise(d + 0.1, (name, 'hiss', s), 200, 6000, 0.6)[:n] for s in 'lr']) * np.max(np.abs(y)) * 0.0011 * how

CALM = ((40, -8), (63, -4), (125, -1), (250, 0), (500, -5), (1000, -14), (2000, -26), (3000, -34), (4500, -42), (6500, -50), (9000, -57), (15000, -70))         # the middle of a dozen pieces of the game's own soft music
def balance(x, how=1.0, most=9.0):
    """Leans the whole towards that line, gently: what is too bright is dimmed, what is thin is given weight, and never by more than `most` decibels."""
    n = 1 << 15; m = x.mean(axis=0); s = x[0] - x[1]; k = max(1, (len(m) - n) // (n // 2)); w = np.hanning(n); P = np.mean([np.abs(np.fft.rfft(m[i * n // 2:i * n // 2 + n] * w)) ** 2 + 0.25 * np.abs(np.fft.rfft(s[i * n // 2:i * n // 2 + n] * w)) ** 2 for i in range(k)], axis=0); f = np.fft.rfftfreq(n, 1 / SR)
    c = np.array([45, 63, 90, 125, 180, 250, 355, 500, 710, 1000, 1400, 2000, 3000, 4500, 6500, 9000, 13000]); have = np.array([10 * np.log10(np.mean(P[(f >= q / 1.3) & (f < q * 1.3)]) + 1e-15) for q in c]); want = np.interp(np.log2(c), [math.log2(q[0]) for q in CALM], [q[1] for q in CALM])
    core = (c >= 90) & (c <= 1100); g = want - have; g = g - np.average(g[core], weights=10 ** ((have[core] - have[core].max()) / 20)); g = np.clip(g * how * 0.75, -most * 1.6, most * 0.6); g = np.convolve(np.r_[g[0], g, g[-1]], [0.25, 0.5, 0.25], 'valid')
    h = np.fft.irfft(10 ** (np.interp(np.log2(np.maximum(f, 20)), np.log2(c), g) / 20)); h = np.roll(h, 2048)[:4096] * np.hanning(4096); y = np.stack([fit(signal.fftconvolve(q, h), len(q) + 2048)[2048:] for q in x]); return fit(y, x.shape[-1])

SONG = dict(q=2, fade=0.5, low=28.0)

# ------------------------------------------------------------------------------------------------------------------ the tune itself

@sound('lullaby', 1, TUNE + 1, **SONG)
def _(n, i):
    """The lullaby as it is: a music box, and by the third line everybody hums."""
    p = Page(n, 82, 0.03).ease(12, 24, 36); p.play('box', box, TUNE_, 0.5, g=1.0, pan=0.1).play('harp', hrp, 'A2:1 E3:1 C4:1 F2:1 C3:1 A3:1 D3:1 A3:1 F3:1 C3:1 G3:1 E4:1 C3:1 G3:1 E4:1 E3:1 B3:1 G3:1 F3:1 A3:1 G3:1 C3:1 G3:1 E4:1 A2:1 E3:1 C4:1 G2:1 D3:1 B3:1 F3:1 A3:1 E3:1 A2:1 E3:1 A3:1', 0.5, spreadn=0.4)
    p.play('hum', sing('u', 0.5, 0.9, 4), 'A3+E4:3 G3+D4:3 F3+C4:1.5 E3+B3:1.5 A3+C4:3', 24.5).play('cel', cel, '- - - - - - - - - - E6:1 B5:1 - - - - - - - - - - G6:1 E6:1', 0.5, g=0.8, pan=-0.4).play('cel', cel, 'A5:0.75 E6:0.75 A6:2', 34.5, pan=-0.4)
    return p.done(dict(box=(-20, 'dream', 0.35), harp=(-25, 'dream', 0.35), hum=(-27, 'hall', 0.5), cel=(-31, 'sky', 0.6)), 37, 5.0, 0.6)
@sound('lullaby_broken', 1, TUNE, **SONG)
def _(n, i):
    """The same, near a nightmare: too slow, out of tune, and it stops before the word is said."""
    p = Page(n, 58, 0.10, 0.03); q = read(T1 + ' E5:1 G5:1 A5:1 G5:2', 0.5); r = seed(n); sour = [([f * 2 ** ((-0.5 if k % 4 == 2 else 0.0) / 12) for f in fs], b, l, v * (1 - 0.03 * k)) for k, (fs, b, l, v) in enumerate(q)]
    p.play('box', box, sour, pan=0.1).play('low', bow(0.5, 1.5, 1.5, 3), 'A2+Bb2:6 F2+Gb2:6 E2+F2:6', 0.5).play('back', back, 'Eb6:3 D6:3 Bb5:3 E6:3 F6:3', 3.5, ends=True, pan=-0.5); p.put('box', bell(hz('G4') * 0.97, 1.0, 'musicbox', 0.5, 1.4, 0.01, name=n), p.sec(18.2), 0.8); p.put('back', breath(n, 2.0, 'in', 600) * 0.4, p.sec(16.0))
    return p.done(dict(box=(-20, 'dream', 0.3), low=(-26, 'far', 0.5), back=(-29, 'far', 0.6)), 19, 4.0, 1.6)
@sound('music_box', 1, TUNE + 1, **SONG)
def _(n, i):
    """The box on the shelf: a steel comb, a spring, little teeth."""
    p = Page(n, 104, 0.02, 0.008).ease(36); p.play('comb', box, TUNE_, 0.5, 12, pan=0.0).play('comb', box, 'A4:3:0.6 F4:3:0.6 D4:3:0.6 E4:3:0.6 C4:3:0.6 E4:3:0.6 F4:3:0.6 C4:3:0.6 A4:3:0.6 G4:3:0.6 E4:3:0.6 A4:3:0.6', 0.5)
    for k in range(76): p.put('teeth', tick((n, k % 9), 1800, 7000, 0.003), p.sec(0.5 * k), 0.5 if k % 2 else 0.9)
    return p.done(dict(comb=(-20, 'wood', 0.35), teeth=(-40, 'wood', 0.2)), 38, 2.0, 0.5, 0.35)
@sound('flute', 3, THING + 1, fade=0.3)
def _(n, i):
    t = ('E5:1 G5:1 E5:1 D5:2 C5:1', 'A4:1 C5:1 D5:1 E5:3', 'C5:1 E5:1 D5:1.5 B4:0.5 A4:2')[i]; p = Page(n, 122, 0.03, 0.01); p.play('fl', flt, t, 0.1); return p.done(dict(fl=(-20, 'dream', 0.35)), 6.2, 2.0, 0, 0.0).mean(axis=0)
@sound('plane_bells', 6, SMALL + 1, q=2, fade=0.6)
def _(n, i):
    """A few notes of the tune at half speed, every second one the wrong way round."""
    t = ('E5:1 G5:1 E5:1 D5:2 C5:1', 'E5:1 G5:1 A5:1 G5:2 E5:1', 'A4:1 C5:1 E5:1 D5:2 B4:1', 'D5:1 C5:1 D5:1 C5:3', 'C5:1 D5:1 B4:1 A4:3', 'A4:1 C5:1 D5:1 E5:3')[i]; q = read(t, 1.5); p = Page(n, 44, 0.05, 0.03)
    p.play('b', gls, q[::2], pan=0.3).play('b', back, q[1::2], ends=True, pan=-0.3).play('l', bwl, 'A3:3:0.7 E3:3:0.6', 1.5); return p.done(dict(b=(-22, 'sky', 0.7), l=(-28, 'sky', 0.6)), 7.5, 6.0, 0.8)

# ------------------------------------------------------------------------------------------------------------------ in one's own dream

@sound('mus_pillow', 1, TUNE, **SONG)
def _(n, i):
    """The Pillow. An old piano with felt over its strings, in the next room; the tune comes, is lost, and comes back sung."""
    p = Page(n, 61, 0.045, 0.02).ease(12, 24, 36, 48, 60, 72, 84, 96, 105); am, f, dm, ce, c, em, fg, g, fe = 'A2:1:0.6 E3:1:0.5 B3+C4:1:0.5', 'F2:1:0.6 C3:1:0.5 A3+E4:1:0.5', 'D3:1:0.6 A3:1:0.5 C4+F4:1:0.5', 'E3:1:0.6 G3:1:0.5 C4:1:0.5', 'C3:1:0.6 G3:1:0.5 E4:1:0.5', 'E3:1:0.6 B3:1:0.5 G3+D4:1:0.5', 'F3:1:0.6 A3:1:0.5 G3+B3:1:0.5', 'G2:1:0.6 D3:1:0.5 B3+D4:1:0.5', 'F3:1:0.6 A3+C4:1:0.5 E3+G#3:1:0.55'
    p.play('piano', pno, ' '.join((am, f, am, f)), 0).play('piano', pno, '- - - - - E5:1:0.5 B4:3:0.5 - - A4:1:0.4', 0)
    p.play('piano', pno, ' '.join((am, f, dm, ce, c, em, fg, c, am, g, fe, am)), 12).play('piano', pno, TUNE_, 12, g=1.25, pan=0.12)
    p.play('piano', pno, ' '.join((f, ce, dm, am, f, em, dm, 'E3:1:0.6 G#3:1:0.5 D4:1:0.5')), 48).play('cel', cel, 'A5:1:0.7 G5:1:0.6 E5:1:0.7 G5:3:0.6 F5:1:0.7 E5:1:0.6 C5:1:0.7 E5:3:0.6 A5:1:0.7 B5:1:0.6 C6:1:0.8 B5:3:0.6 A5:1:0.6 F5:1:0.6 D5:1:0.6 E5:3:0.6', 48, pan=-0.35)
    p.play('piano', pno, ' '.join((f, g, am, c, f, ce, dm, c, f, g, fe, am)), 72, g=0.9).play('sung', sing('u', 0.35, 0.8, 5, 0.1), TUNE_, 72, -12, pan=-0.1).play('bow', bow(0.55, 1.0, 1.6), 'A3+C4:3 B3+D4:3 C4+E4:3 G3+C4:3 A3+C4:3 G3+C4:3 A3+D4:3 G3+C4:3 A3+C4:3 G3+B3:3 A3+C4:2 G#3+B3:1 A3+C4:3', 72, spreadn=0.4)
    p.play('piano', pno, f + ' ' + am + ' F2+C3+A3:3:0.5 A2+E3+B3+E4:4:0.5', 108).play('cel', cel, 'C6:1:0.6 B5:1:0.5 A5:4:0.5 - E6:3:0.4', 108, pan=-0.35)
    return p.done(dict(piano=(-20, 'room', 0.45), cel=(-28, 'sky', 0.6), sung=(-25, 'hall', 0.55), bow=(-28, 'hall', 0.5)), 121, 6.0, 1.0)
@sound('mus_window', 1, TUNE, **SONG)
def _(n, i):
    """The Window. Something small and wooden goes round and round; behind the glass it is always the same evening."""
    p = Page(n, 57, 0.03, 0.012).ease(32, 64, 96); a, f, c, g, d, e = 'A3:.5 E4:.5 G4:.5 B4:.5 E4:.5 C5:.5 B4:.5 G4:.5', 'F3:.5 E4:.5 A4:.5 B4:.5 E4:.5 C5:.5 A4:.5 E4:.5', 'C4:.5 G4:.5 B4:.5 D5:.5 G4:.5 E5:.5 D5:.5 B4:.5', 'G3:.5 D4:.5 A4:.5 B4:.5 D4:.5 E4:.5 B4:.5 A4:.5', 'D4:.5 A4:.5 C5:.5 E5:.5 A4:.5 F5:.5 E5:.5 C5:.5', 'E3:.5 B3:.5 G4:.5 A4:.5 B3:.5 D4:.5 G4:.5 B4:.5'
    order = (a, a, f, f, c, c, g, g, a, a, f, f, d, d, e, e, f, f, c, c, d, d, e, e, a, f); p.play('wood', kal, ' '.join(order), 0, g=0.8, spreadn=0.7, swellto=0.9)
    p.play('low', bwl, 'A2:8:0.8 F2:8:0.7 C3:8:0.8 G2:8:0.7 A2:8:0.8 F2:8:0.7 D3:8:0.8 E2:8:0.7 F2:8:0.8 C3:8:0.7 D3:8:0.8 E2:8:0.7 A2:4:0.8 F2:4:0.7', 0).play('pad', sing('u', 2.0, 2.4, 4, 0.12), 'E3+B3:8 E3+C4:8 F3+C4:8 D3+B3:8 F3+C4:8 E3+C4:8 F3+A3:8 E3+B3:8 E3+B3+G4:4 A3+E4:4', 32, spreadn=0.5)
    p.play('glass', gls, '- - - - E6:4:0.7 - - B5:6:0.6 - - - C6:3:0.7 A5:5:0.6 - - - - G5:3:0.6 A5:5:0.6', 12, pan=0.35).play('glass', gls, 'E6:3:0.8 D6:1:0.6 C6:4:0.7 B5:3:0.7 A5:1:0.6 G5:4:0.7 A5:3:0.7 C6:1:0.6 E6:4:0.8 D6:3:0.7 B5:5:0.6 E6:8:0.6', 64, pan=0.35).play('back', back, 'E6:8:0.6 C6:8:0.5 D6:8:0.6 B5:8:0.5 E6:8:0.6 A5:8:0.5 F6:8:0.6 E6:8:0.5 C6:8:0.6 G6:8:0.5', 16, ends=True, pan=-0.5)
    return p.done(dict(wood=(-22, 'dream', 0.4), low=(-25, 'dream', 0.4), pad=(-26, 'hall', 0.6), glass=(-26, 'sky', 0.6), back=(-31, 'sky', 0.6)), 106, 6.0, 1.0)
@sound('mus_stair', 1, TUNE, **SONG)
def _(n, i):
    """The Stair. It goes up for as long as one climbs, and one is not tired."""
    p = Page(n, 148, 0.03, 0.012).ease(48, 96, 144, 192); up = lambda *q: ' '.join(f'{x}:1:{0.55 + 0.07 * k}' for k, x in enumerate(q)); dm, g, am, c, f, e = up('D3', 'A3', 'D4', 'E4', 'F4', 'A4'), up('G2', 'D3', 'B3', 'D4', 'G4', 'A4'), up('A2', 'E3', 'C4', 'E4', 'G4', 'B4'), up('C3', 'G3', 'E4', 'G4', 'B4', 'D5'), up('F2', 'C3', 'A3', 'C4', 'E4', 'G4'), up('E3', 'B3', 'D4', 'E4', 'G#4', 'B4')
    line_ = (dm, g, am, c, dm, g, c, c, f, g, am, am, dm, g, am, am, f, g, c, am, dm, e, am, am, f, g, am, c, dm, e, am, am, dm, g, am, am); p.play('harp', hrp, ' '.join(line_), 0, spreadn=0.6)
    p.play('pipe', flt, 'A4:4 D5:2 B4:6 C5:4 E5:2 D5:6 F5:4 E5:2 D5:3 B4:3 C5:6 -:6', 48).play('pipe', flt, 'E5:2 G5:2 E5:2 D5:4 C5:2 A4:2 C5:2 D5:2 E5:6 F5:2 E5:2 D5:2 E5:3 D5:3 C5:6 -:6', 144, g=0.9)
    p.play('bow', bow(0.6, 1.2, 1.8), 'F3+C4:6 G3+D4:6 E3+C4:6 E3+C4:6 F3+A3:6 E3+G#3:6 A3+C4:12 F3+C4:6 G3+D4:6 A3+E4:6 G3+E4:6 F3+D4:6 E3+D4:6 A3+C4:12 F3+A3:6 G3+B3:6 A3+C4+E4:12', 96, spreadn=0.5, swellto=0.7).play('cel', cel, 'E6:12:0.6 D6:12:0.5 B5:12:0.6 E6:12:0.5 A5:12:0.6 G6:12:0.5 E6:12:0.6 A6:12:0.5', 102, pan=0.4)
    return p.done(dict(harp=(-21, 'hall', 0.4), pipe=(-24, 'hall', 0.55), bow=(-26, 'hall', 0.5), cel=(-32, 'sky', 0.7)), 217, 6.0, 0.7)

# ------------------------------------------------------------------------------------------------------------------ on the common plane

@sound('mus_currents', 1, TUNE - 1, **SONG)
def _(n, i):
    """The Currents. The whole tune at a third of its pace; every second note begins at its end."""
    p = Page(n, 41, 0.05, 0.03).ease(12, 24, 36); q = read(TUNE_, 1.0); p.play('bell', gls, q[::2], pan=0.3).play('back', back, q[1::2], ends=True, pan=-0.35).play('bell', bwl, q[1::2], up=-12, g=0.5, pan=-0.2)
    p.play('deep', bow(0.35, 2.4, 3.0, 5), 'A2+E3:3 F2+C3:3 D2+A2:3 A2+E3:3 C3+G3:3 E2+B2:3 F2+C3:3 C3+E3:3 A2+E3:3 G2+D3:3 F2+C3:1.5 E2+B2:1.5 A2+E3:4', 1.0, spreadn=0.5).play('hum', sing('u', 2.0, 2.6, 5, 0.12), 'C4+E4:6 A3+D4:6 G3+C4:3 G3+B3:3 A3+C4:6 E4:6 A3+C4:1.5 G#3+D4:1.5 A3+E4:4', 1.0, g=0.8, spreadn=0.6)
    return p.done(dict(bell=(-22, 'sky', 0.7), back=(-26, 'sky', 0.6), deep=(-24, 'hall', 0.5), hum=(-28, 'sky', 0.8)), 38.5, 7.0, 1.2)
@sound('mus_pier', 1, TUNE - 1, **SONG)
def _(n, i):
    """The Pier. A piano somebody left at the edge of everything."""
    p = Page(n, 50, 0.06, 0.025).ease(16, 32, 48, 64, 80); chords = ('E2:0.6 B2:0.5 F#3+G3:0.5', 'C2:0.6 G2:0.5 E3+B3:0.5', 'G2:0.6 D3:0.5 B3:0.5', 'D2:0.6 A2:0.5 F#3+A3:0.5'); bar = lambda c, a=(1, 1, 2): ' '.join(f"{q.split(':')[0]}:{b}:{q.split(':')[1]}" for q, b in zip(c.split(), a)); e, c, g, d = [bar(x) for x in chords]; am, b7 = bar('A2:0.6 E3:0.5 C4+B3:0.5'), bar('B2:0.6 F#3:0.5 A3+D#4:0.5')
    p.play('piano', pno, ' '.join((e, c, g, d, e, c, g, d, am, e, c, d, am, e, c, b7, e, c, g, d, e)), 0).play('piano', pno, '- - - - B4:2:0.7 E5:1:0.6 F#5:1:0.7 G5:3:0.8 D5:1:0.6 A5:2:0.7 F#5:2:0.6 E5:4:0.7 - - B4:1:0.5 E5:1:0.6 D5:3:0.7 B4:1:0.5 A4:4:0.6', 0, g=1.2, pan=0.15).play('piano', pno, 'E5:1:0.7 G5:1:0.7 E5:1:0.7 D5:1:0.6 B4:4:0.7 C5:1:0.6 D5:1:0.7 E5:2:0.8 F#5:4:0.7 E5:1:0.7 G5:1:0.7 A5:1:0.8 G5:1:0.7 G5:2:0.7 E5:2:0.6 D5:1:0.6 C5:1:0.6 B4:2:0.6 D#5:4:0.7', 32, g=1.25, pan=0.15)
    p.play('piano', pno, '- - B5:2:0.6 G5:4:0.6 D5:2:0.5 F#5:2:0.5 E5:2:0.5 A5:2:0.5 B5:6:0.45', 64, pan=0.15).play('hum', sing('u', 1.8, 2.6, 4, 0.14), 'G3+B3:4 G3+B3:4 G3+C4:4 F#3+A3:4 A3+C4:4 G3+B3:4 G3+C4:4 F#3+A3:4 G3+B3:4 E3+C4:4 D3+B3:4 D3+A3:4 E3+B3:6', 32, spreadn=0.6).play('wrong', far_pno, 'B4:6:0.7 E5:6:0.6 G5:6:0.7 D5:6:0.6', 34.3, 0, 0.9, -0.6)
    return p.done(dict(piano=(-20, 'sky', 0.45), hum=(-26, 'sky', 0.7), wrong=(-34, 'far', 0.8)), 85, 7.0, 1.2)
@sound('mus_whale', 1, TUNE - 1, **SONG)
def _(n, i):
    """The Whale under the Island. Long bows, one of which has learnt it from a whale."""
    p = Page(n, 40, 0.03, 0.03); gl = lambda path, s, name: _glide(path, s, name)
    p.play('deep', bow(0.3, 3.0, 3.4, 5), 'D2+A2:8 F2+C3:8 A2+E3:8 G2+D3:8 D2+A2:8 Bb2+F3:8 A2+E3:8 D2+A2:8', 0, spreadn=0.4)
    for t, path, s in ((5, ((0, 'A3'), (0.5, 'D4'), (0.8, 'C4'), (1, 'A3')), 7.0), (19, ((0, 'E3'), (0.4, 'A3'), (0.7, 'G3'), (1, 'E3')), 8.0), (31, ((0, 'D4'), (0.3, 'F4'), (0.8, 'D4'), (1, 'A3')), 8.0), (45, ((0, 'C4'), (0.5, 'E4'), (1, 'A3')), 9.0), (56, ((0, 'A3'), (0.5, 'D4'), (1, 'D3')), 9.0)): p.put('song', gl(path, s, (n, t)), p.sec(t), 1.0, -0.3 if t % 2 else 0.35)
    p.play('bowl', bwl, 'D4:4:0.7 A4:4:0.6 C5:4:0.6 A4:4:0.6 E4:4:0.7 B4:4:0.6 D5:4:0.6 G4:4:0.6 F4:4:0.7 A4:4:0.6 D5:4:0.7 F5:4:0.6 E5:4:0.6 C#5:4:0.6 A4:4:0.6 D4:6:0.7', 2, spreadn=0.6).play('hum', sing('o', 2.4, 3.0, 5, 0.12), 'F3+A3:8 E3+C4:8 D3+B3:8 F3+A3:8 F3+D4:8 E3+C#4:8 F3+A3:8', 8, g=0.8, spreadn=0.6)
    return p.done(dict(deep=(-22, 'hall', 0.5), song=(-23, 'deep', 0.6), bowl=(-27, 'sky', 0.7), hum=(-28, 'sky', 0.8)), 65, 7.0, 0.8)
def _glide(path, s, name):
    d = s; x = T(d); f = np.exp(np.interp(x / d, [q[0] for q in path], [math.log(hz(q[1])) for q in path])); k = int(SR * 0.5); f = np.convolve(np.pad(f, k, 'edge'), np.hanning(2 * k + 1) / np.sum(np.hanning(2 * k + 1)), 'valid')[:len(x)]; f = f * (1 + 0.004 * np.sin(TAU * 4.8 * x) * np.minimum(1, x / 1.5)); ph = np.cumsum(f) / SR; y = sum(np.sin(TAU * h * ph) / h ** 1.6 for h in range(1, 9)); return y * swell(d, d * 0.3, d * 0.4)
@sound('mus_upper', 1, TUNE - 2, **SONG)
def _(n, i):
    """The Torn Edge. High up there is less of everything."""
    p = Page(n, 46, 0.05, 0.03); p.play('high', bow(0.8, 2.6, 3.0, 4), 'E5:6 E5+F#5:6 D5+E5:6 B4+E5:6 C5+E5:6 B4+D#5:6 E5+F#5:6 E5:6', 0, spreadn=0.7).play('hit', far_pno, 'E1+B1:8:0.9 C2+G2:8:0.8 A1+E2:8:0.9 B1+F#2:8:0.8 E1+B1:8:0.9 C2+G2:8:0.8', 2).play('glass', gls, 'B5:3:0.6 F#5:3:0.5 G5:2:0.6 E5:4:0.6 -:2 A5:3:0.6 F#5:3:0.5 D#6:2:0.5 E6:6:0.5 B5:3:0.6 G5:3:0.5 F#5:2:0.6 E5:8:0.5', 5, pan=0.3)
    p.play('hum', sing('u', 2.4, 3.0, 4, 0.22), 'E3+B3:8 E3+G3:8 E3+A3:8 D#3+B3:8 E3+B3:10', 8, spreadn=0.6); p.put('wind', np.stack([wind(n, p.sec(50), 620, 0.8, 0.5, 3.0, 0.3, s) for s in 'lr']), 0.0); return p.done(dict(high=(-27, 'sky', 0.7), hit=(-22, 'sky', 0.5), glass=(-26, 'sky', 0.7), hum=(-29, 'sky', 0.8), wind=(-37, 'sky', 0.0)), 51, 7.0, 1.0, 0.8)
@sound('mus_source', 1, TUNE - 1, **SONG)
def _(n, i):
    """The Source. Nobody has been here, and somebody is singing."""
    p = Page(n, 38, 0.04, 0.03); p.play('deep', sing('o', 2.6, 3.4, 6, 0.08), 'D2+A2:8 F2+C3:8 G2+D3:8 D2+A2:8 Bb1+F2:8 C2+G2:8 D2+A2:10', 0, spreadn=0.4).play('mid', sing('u', 2.6, 3.4, 4, 0.12), 'F3+A3:8 Bb3+D4:8 A3+F4:8 D4+F4:8 E4+G4:8 F#4+A4:8', 8, g=0.8, spreadn=0.6).play('bowl', bwl, 'A4:5:0.7 D5:5:0.6 F5:5:0.6 D5:5:0.7 C5:5:0.6 A4:5:0.6 D5:5:0.7 G5:5:0.6 E5:5:0.6 E5:5:0.6 A5:8:0.6', 4, spreadn=0.7).play('drop', far_pno, 'D2:8:0.8 F2:8:0.7 G2:8:0.8 D2:8:0.7 Bb1:8:0.8 C2:8:0.7 D2:8:0.8', 0)
    p.play('tune', gls, 'E5:2:0.6 G5:2:0.6 E5:2:0.6 D5:4:0.6 C5:2:0.5 A4:2:0.5 C5:2:0.5 D5:2:0.5 E5:4:0.6', 24, pan=0.2); return p.done(dict(deep=(-21, 'deep', 0.5), mid=(-25, 'deep', 0.6), bowl=(-27, 'deep', 0.5), drop=(-26, 'deep', 0.4), tune=(-29, 'deep', 0.7)), 58, 8.0, 0.8)

# ------------------------------------------------------------------------------------------------------------------ places with somebody in them

@sound('mus_fair', 1, TUNE + 2, top=0.7, **SONG)
def _(n, i):
    """The Fair. A barrel organ that knows one tune and is glad of it."""
    p = Page(n, 138, 0.012, 0.008, loop=192); pah = lambda b, c: f'{b}:1:0.9 {c}:1:0.5 {c}:1:0.45'; C, F, G, A, D, E = pah('C3', 'E4+G4'), pah('F2', 'F4+A4'), pah('G2', 'F4+B4'), pah('A2', 'E4+A4'), pah('D3', 'F4+A4'), pah('E3', 'D4+G#4'); C2, A2_ = pah('G2', 'E4+G4'), pah('E2', 'E4+C5')
    acc = ' '.join([C, C2, F, F, G, G, C, C2, C, C2, F, F, G, G, C, G] * 1 + [A, A2_, D, D, G, G, C, C2, F, F, C, A, D, G, C, C2] + [C, C2, F, F, G, G, C, C2, A, A2_, D, D, G, G, C, G] + [F, F, C, C2, G, G, A, A, F, F, C, A, D, G, C, C]); p.play('bass', hrp, acc, 0, spreadn=0.3)
    a = 'E5:2 G5:1 E5:2 G5:1 A5:2 G5:1 F5:3 D5:2 F5:1 D5:2 F5:1 E5:2 D5:1 C5:3 E5:2 G5:1 E5:2 G5:1 A5:1 B5:1 C6:1 A5:3 B5:2 A5:1 G5:2 F5:1 E5:3 G5:3'; b = 'C6:3 B5:2 A5:1 A5:3 F5:3 B5:3 A5:2 G5:1 G5:3 E5:3 A5:2 C6:1 A5:2 F5:1 G5:2 E5:1 C5:3 D5:1 E5:1 F5:1 B4:2 D5:1 C5:3 -:3'
    t = 'E5:1 G5:1 E5:1 D5:2 C5:1 A4:1 C5:1 F5:1 A5:3 G5:1 B5:1 G5:1 F5:2 D5:1 E5:1 D5:1 E5:1 C5:3 A5:1 C6:1 A5:1 G5:2 E5:1 F5:1 E5:1 F5:1 D5:3 G5:1 A5:1 B5:1 D6:2 B5:1 C6:3 -:3'; c = 'A5:3 C6:3 G5:3 E5:3 B5:2 A5:1 G5:2 F5:1 E5:3 C5:3 A5:2 F5:1 A5:2 C6:1 G5:2 E5:1 A5:2 G5:1 F5:1 E5:1 D5:1 B4:1 C5:1 D5:1 C5:3 -:3'
    p.play('organ', organ, a, 0, g=0.9, pan=-0.15).play('organ', organ, b, 48, g=0.9, pan=-0.15).play('organ', organ, t, 96, g=0.9, pan=-0.15).play('organ', organ, c, 144, g=0.9, pan=-0.15).play('cel', cel, b, 48, 12, 0.7, 0.35).play('cel', cel, t, 96, 12, 0.7, 0.35)
    for k in range(64): p.put('shake', tick((n, k % 7), 3000, 9000, 0.012), p.sec(3 * k + 1), 0.5, 0.4); p.put('shake', tick((n, k % 7, 2), 3000, 9000, 0.010), p.sec(3 * k + 2), 0.4, 0.4); p.put('drum', burst((n, k % 5), (95, 0.7, 0.16, 1.0), (300, 0.8, 0.06, 0.3)), p.sec(3 * k), 1.0 if k % 2 == 0 else 0.7)
    return p.done(dict(bass=(-23, 'room', 0.3), organ=(-20, 'hall', 0.3), cel=(-29, 'hall', 0.4), shake=(-37, 'room', 0.2), drum=(-27, 'room', 0.2)), 192, 5.0, 0.9, 0.6)
@sound('mus_first', 1, TUNE + 1, **SONG)
def _(n, i):
    """The First Dream. The tune as it was before anybody was afraid."""
    p = Page(n, 60, 0.05, 0.02).ease(12, 24, 36, 48, 60, 72, 84); up = lambda *q: ' '.join(f'{x}:.5:{0.45 + 0.05 * (k % 6)}' for k, x in enumerate(q)); am, f, dm, c, g, em, e, a = up('A2', 'E3', 'C4', 'E4', 'C4', 'E3'), up('F2', 'C3', 'A3', 'C4', 'A3', 'C3'), up('D3', 'A3', 'F4', 'A4', 'F4', 'A3'), up('C3', 'G3', 'E4', 'G4', 'E4', 'G3'), up('G2', 'D3', 'B3', 'D4', 'B3', 'D3'), up('E2', 'B2', 'G3', 'B3', 'G3', 'B2'), up('E2', 'B2', 'G#3', 'B3', 'D4', 'B3'), up('A2', 'E3', 'C#4', 'E4', 'C#4', 'E3')
    p.play('piano', pno, ' '.join((am, f, dm, c, c, em, f, c, am, g, up('F2', 'C3', 'A3') + ' ' + up('E2', 'B2', 'G#3'), am)), 0, g=0.8, spreadn=0.2).play('piano', pno, TUNE_, 0, g=1.3, pan=0.1).play('piano', pno, ' '.join((f, g, am, c, f, c, dm, c, f, g, e, a)), 36, g=0.85, spreadn=0.2)
    p.play('bow', bow(0.75, 0.5, 1.0, 5), TUNE_, 36, g=1.0, pan=-0.15).play('low', bow(0.5, 1.0, 1.6, 4), 'F3+A3+C4:3 G3+B3+D4:3 A3+C4+E4:3 G3+C4+E4:3 F3+A3+C4:3 G3+C4+E4:3 F3+A3+D4:3 G3+C4+E4:3 A3+C4+F4:3 B3+D4+G4:3 G#3+B3+E4:3 A3+C#4+E4:3', 36, g=0.8, spreadn=0.6).play('hum', sing('a', 0.9, 1.6, 5, 0.06), 'A3+C4:3 B3+D4:3 C4+E4:3 C4+E4:3 A3+C4:3 G3+E4:3 A3+D4:3 C4+E4:3 C4+F4:3 D4+G4:3 D4+E4:3 C#4+E4:3', 48 - 12, g=0.7, spreadn=0.6, swellto=1.2)
    p.play('piano', pno, ' '.join((f, a, dm, a)) + ' A2+E3+C#4+E4:4:0.5', 72, g=0.75, spreadn=0.2).play('cel', cel, 'A5:1:0.7 C6:1:0.7 A5:1:0.7 E6:3:0.7 F5:1:0.6 A5:1:0.6 D6:1:0.7 C#6:3:0.7 -:1 A6:3:0.5', 72, pan=0.35).play('hum', sing('u', 1.2, 2.4, 5, 0.08), 'F3+C4:3 E3+C#4:3 F3+D4:3 E3+C#4:7', 72, spreadn=0.6)
    return p.done(dict(piano=(-20, 'hall', 0.35), bow=(-22, 'hall', 0.45), low=(-26, 'hall', 0.45), hum=(-25, 'sky', 0.6), cel=(-28, 'sky', 0.6)), 88, 7.0, 0.5)
@sound('mus_crypt', 1, TUNE - 1, **SONG)
def _(n, i):
    """The Black Crypt. An organ that breathes, and nobody at it."""
    p = Page(n, 54, 0.03, 0.02); p.play('organ', organ, 'D3+A3:4 D3+A3+D4:4 Eb3+Bb3+D4:4 D3+A3:4 C3+G3+Eb4:4 Bb2+F3+D4:4 A2+E3+C#4:4 D3+A3+D4:4 G2+D3+Bb3:4 Eb3+Bb3+G4:4 D3+A3+F4:4 A2+E3+C#4:4 D3+A3:6', 4, g=0.8, spreadn=0.3).play('bell', tol, 'D2:16:0.9 D2:16:0.8 D2:16:0.9 D2:10:0.8', 0).play('high', sing('u', 1.8, 2.6, 4, 0.16), 'F4:4 D4:4 Eb4:4 F4:4 G4:4 F4:4 E4:4 D4:4 D4:4 Eb4:4 D4:4 C#4:4 D4:6', 4, g=0.8, spreadn=0.5).play('low', low_, 'D2:20:0.8 C2:4:0.8 Bb1:4:0.8 A1:4:0.8 D2:4:0.8 G1:4:0.8 Eb2:4:0.8 D2:4:0.8 A1:4:0.8 D2:6:0.8', 0)
    for k in range(5): p.put('pray', inside(whispered(babble((n, k), 9, 'old', 'he', 1.4, 1.1, 0.3)), 'crypt', 0.5), p.sec(6 + 11 * k), 1.0, -0.5 if k % 2 else 0.5)
    return p.done(dict(organ=(-22, 'crypt', 0.5), bell=(-23, 'crypt', 0.4), high=(-27, 'crypt', 0.6), low=(-26, 'crypt', 0.0), pray=(-32, 'crypt', 0.4)), 60, 7.0, 0.6)
@sound('mus_nightmare', 1, TUNE - 2, **SONG)
def _(n, i):
    """Do Not Look Round."""
    p = Page(n, 52, 0.10, 0.03); p.play('bow', bow(0.7, 2.6, 0.6, 4), 'E3+F3:6 Bb2+B2:6 D3+Eb3:6 E3+F3+B3:6 A2+Bb2:6 E3+F3:8', 2, spreadn=0.6, swellto=1.2).play('box', box, sour(T1, 7), 8, -12, 0.9, 0.3).play('box', box, sour('E5:1 G5:1 A5:1 G5:2 Eb5:1 D5:1', 5), 26, -12, 0.8, -0.4).play('hit', far_pno, 'E1+F1:12:0.9 Bb0+B1:12:0.9 A1+Bb1:12:0.9', 1).play('back', back, 'Bb5:6:0.6 E6:6:0.6 F5:6:0.6 B5:6:0.6 Eb6:6:0.6', 8, ends=True, pan=-0.5)
    for k, t in enumerate((5, 15, 24, 33)): p.put('hand', inside(creak((n, k), 1.2, 12, 26, ((260, 9), (600, 10), (1300, 9)), 0.4), 'far', 0.6), p.sec(t), 1.0, 0.6 if k % 2 else -0.6)
    return p.done(dict(bow=(-24, 'far', 0.5), box=(-25, 'far', 0.5), hit=(-21, 'crypt', 0.4), back=(-29, 'far', 0.6), hand=(-32, 'far', 0.3)), 41, 6.0, 1.6)
def sour(text, k0): return [([f * 2 ** ((-0.55 if (k * k0) % 4 == 1 else 0.12) / 12) for f in fs], b, l, v) for k, (fs, b, l, v) in enumerate(read(text, 0.0))]
@sound('mus_nest', 1, TUNE - 1, **SONG)
def _(n, i):
    """The Nest. It is built of what was eaten."""
    from .dread import bone
    p = Page(n, 56, 0.02, 0.015); p.play('low', sing('o', 1.6, 2.4, 6, 0.14), 'C2+G2:8 Gb2+C3:8 Eb2+Bb2:8 D2+Ab2:8 C2+G2:8 Gb2+C3:8 C2+G2:8', 0, spreadn=0.4).play('bow', bow(0.5, 2.2, 2.4, 4), 'Eb3+G3:8 C3+Gb3:8 Bb2+G3:8 Ab2+F3:8 G2+Eb3:8 Gb2+C3:8 C3+Eb3:8', 4, g=0.8, spreadn=0.6).play('hit', far_pno, 'C1+C2:8:1.0 Gb1:8:0.9 Eb1:8:1.0 D1:8:0.9 C1+C2:8:1.0 Gb1:8:0.9 C1:8:1.0', 0).play('tune', kal, 'E4:2:0.7 G4:2:0.7 E4:2:0.6 D4:4:0.6 C4:2:0.5', 24, -1, 0.8, 0.4)
    r = seed(n); t = 2.0
    while t < 54: k = int(r.integers(2, 6)); [p.put('bones', bone((n, round(t, 2), j), float(r.uniform(320, 1100)), 0.8), p.sec(t + 0.25 * j), float(r.uniform(0.4, 1.0)), float(r.uniform(-0.7, 0.7))) for j in range(k)]; t += float(r.uniform(2.5, 5.0))
    return p.done(dict(low=(-21, 'hall', 0.5), bow=(-26, 'hall', 0.5), hit=(-22, 'hall', 0.4), tune=(-30, 'far', 0.7), bones=(-29, 'hall', 0.5)), 56, 6.0, 0.8)

# ------------------------------------------------------------------------------------------------------------------ two fights: these go round

def drum(name, f=58, db=1.0, long=0.5): return add(thud((name, 'd'), f, long, 0.8), burst((name, 'skin'), (f * 1.6, 0.8, long * 0.5, 0.9), (380, 0.9, 0.06, 0.35), (1500, 1.0, 0.02, 0.12))) * db
@sound('mus_terror', 1, BIG + 1, top=0.7, **SONG)
def _(n, i):
    """The Prayer: the Night Terror. The guests stand, the bell is rung, and it says grace."""
    p = Page(n, 104, 0.0, 0.005, loop=128); o = lambda a, b, c: f'{a}:.5:1.0 {a}:.5:.6 {a}:.5:.7 {b}:.5:.9 {a}:.5:.7 {a}:.5:.6 {c}:.5:.9 {a}:.5:.7'; am, bb, e, dm, f, g = o('A2', 'Bb2', 'E3'), o('Bb2', 'A2', 'F3'), o('E2', 'F2', 'G#2'), o('D2', 'E2', 'A2'), o('F2', 'E2', 'C3'), o('G2', 'F2', 'D3')
    bars = [am, am, bb, am, am, am, bb, e, am, am, dm, dm, bb, bb, e, e, am, f, g, am, dm, bb, e, e]; p.play('ost', stab(0.9), ' '.join(bars), 0, spreadn=0.2).play('ost', stab(0.7), ' '.join(bars), 0, -12, 0.9)
    p.play('choir', sing('a', 0.10, 0.5, 5, 0.05), 'A3+C4+E4:8 Bb3+D4+F4:4 A3+C4+E4:4 A3+C4+E4:8 Bb3+D4+F4:4 G#3+B3+E4:4', 0, g=0.8, spreadn=0.6).play('choir', sing('o', 0.08, 0.35, 6, 0.05), 'E4:2 G4:2 E4:2 D4:4 C4:2 A3:2 C4:2 D4:2 F4:6 E4:2 F4:2 E4:2 D4:2', 32, g=1.2, pan=-0.1).play('choir', sing('a', 0.08, 0.35, 6, 0.05), 'A4:3 C5:1 E5:4 D5:3 C5:1 B4:4 A4:2 F4:2 D4:4 E4:4 G#4:4', 64, g=1.2, pan=-0.1).play('low', sing('o', 0.10, 0.5, 5, 0.06), 'A2+E3:8 D3+A3:8 Bb2+F3:8 E3+B3:8 A2+E3:4 F2+C3:4 G2+D3:4 A2+E3:4 D3+A3:4 Bb2+F3:4 E3+B3:8', 32, g=0.9, spreadn=0.5)
    p.play('trem', bow(1.1, 0.4, 0.6, 5), 'E5:8 F5:8 E5+F5:8 E5+G#5:8', 64, g=0.9, spreadn=0.5).play('bell', tol, 'A2:16:1.0 A2:16:0.9 A2:16:1.0 E2:16:0.9 A2:16:1.0 D3:8:0.8 E2:8:0.9 A1:8:1.0 A1:8:0.9 A1:8:1.0 A1:8:0.9', 0)
    p.play('choir', sing('u', 0.8, 1.4, 5, 0.12), 'A3+E4:8 Bb3+F4:8 A3+E4:8 G#3+E4:8', 96, g=0.7, spreadn=0.6).play('box', box, 'E5:2 G5:2 E5:2 D5:4 C5:2 A4:2 C5:2 D5:2 E5:6 -:2 Bb4:3 A4:3', 96, g=0.9, pan=0.3)
    for b in range(96):
        k = b % 8; bar = b // 4
        if k in (0, 3, 6) or (bar >= 16 and k in (5, 7)): p.put('drum', drum((n, k), 56, 1.0 if k == 0 else 0.65), p.sec(b))
        if bar >= 8: [p.put('bone', knock_((n, b % 5, j)), p.sec(b + 0.25 * j), (0.9, 0.35, 0.6, 0.4)[j], 0.45 * (-1) ** j) for j in range(4) if not (j == 1 and b % 2)]
        if b % 32 == 31: [p.put('drum', drum((n, 'r', j), 70 + 6 * j, 0.5 + 0.12 * j, 0.25), p.sec(b + 0.25 * j)) for j in range(4)]
    for b in range(96, 128, 2): p.put('drum', thud((n, 'h', b % 4), 50, 0.3, 0.7) * 0.8, p.sec(b)); p.put('drum', thud((n, 'h2', b % 4), 46, 0.24, 0.7) * 0.5, p.sec(b + 0.45))
    for k in range(3): p.put('pray', whispered(babble((n, k), 11, 'old', 'he', 1.4, 1.0, 0.2)), p.sec(98 + 10 * k), 1.0, -0.4 if k % 2 else 0.4)
    return p.done(dict(ost=(-19, 'hall', 0.2), choir=(-18, 'crypt', 0.35), low=(-21, 'crypt', 0.35), trem=(-26, 'hall', 0.4), bell=(-21, 'crypt', 0.3), drum=(-18, 'hall', 0.22), bone=(-29, 'hall', 0.25), box=(-26, 'crypt', 0.5), pray=(-27, 'crypt', 0.4)), 128, 5.0, 0.0, 0.45)
def knock_(name): from .foley import knock; return knock(name, 1250, 0.85, 0.035, 'wood', 0.1)
@sound('mus_eater', 1, BIG + 1, top=0.7, **SONG)
def _(n, i):
    """The Hunger: the Eater of Dreams. Five to the bar, because it swallows one."""
    from .dread import gurgle
    p = Page(n, 116, 0.0, 0.005, loop=120); o = lambda a, b, c: f'{a}:1:1.0 {a}:.5:.7 {b}:.5:.9 {a}:1:.8 {c}:1:.9 {b}:1:.8'; c_, gb, eb, d_, ab = o('C2', 'Eb2', 'Gb2'), o('Gb2', 'F2', 'C3'), o('Eb2', 'D2', 'Bb2'), o('D2', 'Eb2', 'Ab2'), o('Ab1', 'G1', 'Eb2')
    bars = [c_, c_, gb, c_, c_, eb, d_, c_, c_, c_, ab, ab, gb, gb, d_, d_, c_, eb, gb, ab, d_, d_, c_, c_]; p.play('ost', stab(1.0), ' '.join(bars), 0, spreadn=0.2).play('ost', stab(0.7), ' '.join(bars), 0, 12, 0.5, 0.2).play('bass', hrp, ' '.join(bars), 0, 0, 0.9)
    p.play('pipes', organ, 'C4+Gb4:10 Db4+G4:10 D4+Ab4:10 Eb4+A4:10', 40, g=0.8, spreadn=0.4, swellto=1.3).play('choir', sing('o', 0.12, 0.5, 6, 0.08), 'C3+Gb3:10 Eb3+Bb3:5 D3+Ab3:5 C3+G3:10 Ab2+Eb3:10 Gb2+C3:10 D3+Ab3:10 C3+G3:5 Eb3+Bb3:5 Gb3+C4:5 Ab3+Eb4:5 D3+Ab3:10 C3+G3:10', 20, g=0.9, spreadn=0.5).play('choir', sing('a', 0.10, 0.4, 5, 0.06), 'G4:3 Gb4:2 Eb4:5 C4:3 D4:2 Eb4:5 Gb4:3 F4:2 D4:5 Ab4:5 G4:5', 80, g=1.1, pan=-0.1)
    for k, (t, m) in enumerate(((0, 4), (10, 3), (20, 5), (50, 3), (70, 4), (110, 2))): p.play('eaten', kal, read(T1, t + 1.0)[:m], up=0 if k % 2 else -1, g=0.9, pan=0.4 if k % 2 else -0.4); p.put('gulp', gurgle((n, k), 0.9, 1.5), p.sec(t + 1.0 + m), 1.0)
    for b in range(120):
        k = b % 5; bar = b // 5
        if k in (0, 2) or (k == 3 and bar % 2) or (bar >= 16 and k == 4): p.put('drum', drum((n, k), 48, (1.0, 0, 0.7, 0.55, 0.6)[k], 0.6), p.sec(b))
        if k == 1: p.put('drum', drum((n, 'x'), 66, 0.45, 0.25), p.sec(b + 0.5))
        if bar >= 8 and k in (1, 3, 4): p.put('bone', knock_((n, k)), p.sec(b), 0.8, 0.4); p.put('bone', knock_((n, k, 2)), p.sec(b + 0.5), 0.45, -0.4)
    return p.done(dict(ost=(-19, 'hall', 0.2), bass=(-23, 'room', 0.2), pipes=(-22, 'hall', 0.35), choir=(-19, 'hall', 0.4), eaten=(-25, 'far', 0.6), gulp=(-25, 'well', 0.4), drum=(-17, 'hall', 0.22), bone=(-29, 'hall', 0.25)), 120, 5.0, 0.0, 0.45)
