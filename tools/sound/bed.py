"""Under the bed: a child's room as it is heard by one the size of a thumb. What belongs to the house and to the one who sleeps is far larger than the listener: it is slow and deep, and the room
answers it. A toy is as large as oneself, and near: tin, wood, paper, cloth, wax. And what gets up in the dark is made of what it is by day, so each is heard to be wool, or dust, or a spring."""
from .foley import *
from .speech import *
from .made import *
from .life import L, foot, heart, wings
from .life import dust as sparks
from .things import click, clink, shimmer, cork
from .dreams import notes, chord, bark, crowd
from .dread import plate
from .air import S, both, gale, bed_ as still, hold, strewn, spread
from .blocks import step, dig
from .kit import _saw, beast
from .music import Page, T1, T2, T3, TUNE_, read, pno, far_pno, box, cel, gls, bwl, kal, hrp, bow, sing, back, SONG

# ------------------------------------------------------------------------------------------------------------------ what the room is made of

def tower(name, d, f0, f1, big=1.0, uneven=0.3):
    """Wood as large as a house: it holds and lets go so slowly that one could count."""
    return creak(name, d, f0, f1, tuple((b / big, q) for b, q in ((148, 9), (331, 10), (742, 10), (1610, 9))), uneven)
def groan(name, d, *path, body=((215, 5), (460, 6), (930, 7), (1750, 7), (3100, 6)), rough=0.10, dry=0.5):
    """Wood on wood, or a hinge, when it holds and lets go so quickly that it has a note, and the note wanders. path: (when, hertz)."""
    x = T(d); f = line(d, *path) * (1 + rough * wander(d, 0.10, (name, 'a'), -1, 1) + 0.4 * rough * wander(d, 0.021, (name, 'b'), -1, 1)); n = len(x); ph = np.cumsum(f) / SR; c = ph.astype(int); r = seed((name, 'groan'))
    at = np.flatnonzero(np.diff(c, prepend=-1)); hit = np.zeros(n); hit[at] = r.uniform(0.35, 1.0, len(at)) ** 1.4; y = signal.fftconvolve(hit, burst((name, 'slip'), (1300, 1.6, 0.012, 1.0), (260, 1.0, 0.02, 0.7))[:int(SR * 0.05)])[:n]
    lean = 1 + 0.10 * wander(d, 0.35, (name, 'lean'), -1, 1); out = sum(ring(y, h * float(r.uniform(0.93, 1.07)), q) / (k + 1) ** 0.35 for k, (h, q) in enumerate(body)); out = faster(np.concatenate([out, np.zeros(SR // 2)]), lean)[:n]
    return fit(out, n) * (1 - dry + dry * 2.2 * wander(d, 0.13, (name, 'grip')) ** 2) * swell(d, min(0.12, d * 0.2), min(0.3, d * 0.3))
def spring(name, f0, f1, d, wob=17.0, bright=0.5):
    """A steel spring that has slipped off its hook: it sings while it shakes, and its overtones do not agree."""
    x = T(d); f = np.linspace(f0, f1, len(x)) * (1 + 0.16 * np.sin(TAU * wob * x) * np.exp(-3.0 * x / d)); ph = np.cumsum(f) / SR; p = seed((name, 'spring')).uniform(0, 6, 5)
    return sum(a * np.sin(TAU * k * ph + p[j]) * np.exp(-6.908 * x / (d * l)) for j, (k, a, l) in enumerate(((1, 1.0, 1.0), (2.76, 0.9 * bright, 0.65), (5.4, 0.6 * bright, 0.4), (8.93, 0.3 * bright, 0.25), (13.3, 0.15 * bright, 0.15)))) * line(d, (0, 0), (0.002, 1), (d * 0.85, 1), (d, 0))
def tin(name, f=900.0, t60=0.12, hard=0.7, weight=0.4):
    """A sheet of tin no thicker than a nail, folded into something hollow."""
    r = seed((name, 'tin')); f = f * float(r.uniform(0.95, 1.06)); p = [(f * k * float(r.uniform(0.985, 1.015)), a * float(r.uniform(0.7, 1.2)), t60 * l) for k, a, l in ((1, 1.0, 0.9), (1.47, 0.8, 1.0), (2.09, 0.7, 0.8), (2.56, 0.5, 0.7), (3.41, 0.4, 0.55), (4.6, 0.28, 0.4), (6.3, 0.15, 0.3))]
    return mix((modes(t60 * 1.5 + 0.03, p, 0.0008, name), 0), (burst((name, 'b'), (min(700, f * 0.6), 0.8, 0.045, 1.0), (2600, 0.9, 0.018, 0.35)), 0, 0.5), (tick((name, 't'), 2200, 9000, 0.003), 0, 0.5 * hard), (thud((name, 'w'), max(70, f * 0.16), 0.07), 0, weight))
def plastic(name, f=1100.0, t60=0.035, weight=0.35):
    """A hollow brick: it has a note, and nothing of it lasts."""
    r = seed((name, 'plastic')); f = f * float(r.uniform(0.96, 1.05)); p = [(f * k * float(r.uniform(0.98, 1.02)), a * float(r.uniform(0.75, 1.2)), t60 * l) for k, a, l in ((0.52, 0.7, 1.3), (1, 1.0, 1.0), (1.83, 0.7, 0.8), (2.71, 0.45, 0.6), (4.2, 0.2, 0.4))]
    return mix((modes(t60 * 2 + 0.03, p, 0.0006, name), 0), (burst((name, 'b'), (430, 0.8, 0.035, 1.0), (1900, 0.8, 0.016, 0.45)), 0, 0.6), (tick((name, 't'), 2500, 9500, 0.002), 0, 0.45), (thud((name, 'w'), 125, 0.05), 0, weight))
def ratchet(name, n, gap, f=1500.0, rise=0.0, body=0.5):
    """A wheel with teeth, and the tongue that falls into them."""
    r = seed((name, 'ratchet')); t = np.cumsum(np.r_[0.0, gap * r.uniform(0.88, 1.12, n)]); return mix(*[(add(tick((name, k), 1400, 6500, 0.003), knock((name, k), f * (1 + rise * k / max(1, n - 1)) * float(r.uniform(0.96, 1.04)), 0.85, 0.02, 'wood', 0.15) * body), float(t[k]), float(r.uniform(0.6, 1.0))) for k in range(n)])
def fluff(name, d=0.2, f=300.0, g=1.0): return add(puff((name, 'fluff'), d, f, 0.12), cloth((name, 'fluff'), d, 0.95) * 0.35) * g
def paint_(name, d, env, *hills): return paint(d, lambda t, f: sum(a * hum(f, np.interp(t, *zip(*at)) if isinstance(at, tuple) else at, w) for at, w, a in hills) * np.interp(t, *zip(*env)), name, 512)
def room(x, wet=0.35, tail=1.3): return inside(x, 'hall', wet, tail)                      # (the place itself, in the game, answers to everything; here only what is as large as the room is given its size)
def small(x, wet=0.28): return inside(x, 'close', wet)
def kid(name, n=1, kind='small', deeper=0.72, slow=1.0, shut=0.0, ipa=None): return babble(name, n, kind, 'she', deeper, slow, 0.25, shut, ipa)      # a throat five years old

MATTER = {
    # boards of a floor on which one is as large as a thumb: broad, varnished, with a hollow under them
    'board': dict(mass=((165, 0.45, 0.14, 1.0), (355, 0.5, 0.09, 0.7), (880, 0.8, 0.04, 0.25)), body=((128, 0.14, 0.16), (274, 0.08, 0.10)), tick=(600, 2800, 0.003, 0.14), fall=(4, 0.2, 700, 2400, 0.12), after=(creak, 0.14, 0.07, 46, 80)),
    # a carpet whose pile is as high as grass, a blanket, a bear
    'wool': dict(soft=(cloth, 0.15, 0.55, 0.85, 0.02), mass=((112, 0.7, 0.075, 1.0), (300, 0.8, 0.05, 0.5), (900, 0.9, 0.025, 0.12)), after=(cloth, 0.26, 0.3, 0.9, 0.05)),
    # cardboard and the backs of books
    'card': dict(mass=((180, 0.5, 0.10, 1.0), (470, 0.5, 0.07, 0.75), (1350, 0.8, 0.03, 0.28)), body=((410, 0.06, 0.05),), soft=(paper, 0.18, 0.20, 0.3), tick=(700, 3400, 0.003, 0.14), after=(paper, 0.26, 0.45, 0.5)),
    # plastic, which rings for no longer than it is touched
    'plastic': dict(mass=((430, 0.7, 0.045, 0.8), (1250, 0.7, 0.025, 0.55)), body=((610, 0.12, 0.05), (1130, 0.09, 0.04), (2060, 0.05, 0.03), (3300, 0.025, 0.02)), tick=(1800, 8000, 0.002, 0.26), fall=(3, 0.12, 1500, 5000, 0.2)),
    # tin and thin brass
    'tin': dict(mass=((260, 0.7, 0.06, 0.8), (1100, 0.8, 0.04, 0.5)), body=((640, 0.10, 0.12), (940, 0.08, 0.13), (1350, 0.07, 0.10), (2180, 0.05, 0.08), (3300, 0.03, 0.06)), tick=(1800, 8000, 0.003, 0.26), fall=(3, 0.16, 2400, 6000, 0.16)),
    # dust that has lain so long that it bears one
    'fluff': dict(soft=(puff, 0.24, 0.9, 260, 0.12), mass=((80, 0.6, 0.09, 0.5),), after=(breath, 0.4, 0.07, 'out', 900)),
}
for _k, _m in MATTER.items():
    sound(f'bed_{_k}_step', 6, STEP + (1 if _k in ('wool', 'fluff') else 0))(lambda n, i, m=_m: step(n, i, m))
    sound(f'bed_{_k}_dig', 4, DIG)(lambda n, i, m=_m: dig(n, i, m))

# ------------------------------------------------------------------------------------------------------------------ in, and out again

@sound('bed_crawl', 2, THING, fade=0.6)
def _(n, i):
    """The blanket goes over one's back, and while it does it grows: what was a hem is a curtain, and what was a creak is a tree."""
    d = 1.7; r = line(d, (0, 1.0), (0.3, 1.0), (1.2, 0.42), (d, 0.38)); c = faster(mix((cloth(n, 1.0, 0.7), 0), (cloth((n, 2), 1.0, 0.85), 0.45)), r); k = faster(creak(n, 1.5, 70, 52, ((620, 9), (1460, 10), (3000, 9))), r); m = faster(bell(hz('E6'), 1.6, 'musicbox', 1.6, 0.8, name=n), r)
    return small(mix((lev(c, -23), 0), (lev(k, -31), 0.25), (lev(m, -35), 0.3), (lev(whoosh(n, 1.5, 620, 130, 0.35, 1.0), -27), 0.2), (lev(thud(n, 58, 0.7, 0.9), -29), 1.15)), 0.4)
@sound('bed_stir', 3, CALL - 2, fade=0.7)
def _(n, i):
    """Somebody as large as a hill turns over above one's head: the springs of the mattress first, the blanket like a sail, and a word that is not one."""
    r = seed(n); sp = [(lev(spring((n, k), 150 - 12 * k + 9 * i, 118 - 10 * k, 0.9, 5.0 + k, 0.55), -27 - k), 0.10 + 0.23 * k * float(r.uniform(0.8, 1.25))) for k in range(4)]
    word = kid(n, 2, 'sleepy', 0.86, 1.7, 0.45, ('mˈʌmə nˈoʊ.', 'hˈʌ mˈɔʊm.', 'nˈʌmə mˈɪ.')[i])
    return room(mix(*sp, (lev(tower(n, 1.1, 13, 24), -28), 0.05), (lev(cloth(n, 1.6, 0.9), -21), 0.15), (lev(cloth((n, 2), 0.9, 0.8), -25), 1.0), (lev(thud(n, 44, 0.8, 0.7), -23), 0.62), (lev(word, -25), 1.15 + 0.1 * i)), 0.32)
@sound('bed_dawn', 1, BIG - 3, fade=1.6)
def _(n, i):
    """Grey in the window, then rose. Two birds that disagree, somebody draws a curtain, and what was standing about the bed is chairs and shirts."""
    d = 6.4; air = chord(('A3', 'E4', 'A4', 'C#5'), d, 'u', 4, 2.4, 2.6, n) + strings(hz('A3'), d, 4, 0.35, 2.0, 2.6, n).mean(axis=0) * 0.6; r = seed(n); p = []
    for k, (t, f, m) in enumerate(((1.2, 3150, 4), (2.35, 3900, 3), (2.95, 3150, 5), (4.0, 3900, 2), (4.55, 3200, 3))):
        for j in range(m): q = 0.075; x = T(q); g = f * (1 + (0.16 if k % 2 else -0.12) * np.sin(math.pi * x / q)) * float(r.uniform(0.97, 1.03)); p.append((np.sin(TAU * np.cumsum(g) / SR) * swell(q, 0.015, 0.035), t + 0.125 * j * (1.0 if k % 2 else 0.8), 1.0 - 0.12 * j))
    birds = inside(mix(*p), 'sky', 0.7)
    return room(mix((lev(air, -21), 0), (lev(birds, -23.5), 0), (lev(whoosh(n, 1.4, 500, 1500, 0.6, 0.9), -31), 0.5), (lev(cloth(n, 0.9, 0.6), -29), 0.7), (lev(notes(n, (('E6', 0), ('G6', 0.52), ('E6', 1.04), ('D6', 1.56), ('C#6', 2.6, 0.8), ('A5', 2.6, 0.7)), 'celesta', 2.2), -25), 1.9)), 0.3)
@sound('bed_lamp_on', 1, CALL - 1, fade=0.8)
def _(n, i):
    """A switch as large as a cupboard door, and a sun comes on under the ceiling."""
    d = 2.2; buzz = sum(np.sin(TAU * 100 * k * T(d) + k) * a for k, a in ((1, 1.0), (2, 0.6), (3, 0.35), (5, 0.16), (7, 0.08))) * line(d, (0, 0), (0.02, 1), (0.4, 0.35), (d, 0))
    return room(mix((lev(knock(n, 300, 0.95, 0.09, 'wood', 0.9), -19), 0), (lev(plate(n, 900, 0.8, 0.1), -28), 0), (lev(knock((n, 2), 410, 0.9, 0.06, 'wood', 0.6), -23), 0.075), (lev(buzz, -28), 0.08), (lev(bell(hz('B6'), 1.4, 'glass', 0.9, 0.7, name=n), -34), 0.09), (lev(reverse(whoosh(n, 0.7, 240, 1500, 0.2, 1.0)), -26), 0.0)), 0.4)

_LONG = {}
def held(ipa, slow=2.6):
    """One long sound of the voice, and the note it has by itself."""
    if ipa not in _LONG:
        x = utter(ipa, 'she', slow, 0.4, ('held', ipa)); a, b = max(parted(x, 0.12), key=lambda z: z[1] - z[0]); x = x[a:b]; f = np.abs(np.fft.rfft((x - x.mean()) * np.hanning(len(x)), 1 << 17)); w = np.fft.rfftfreq(1 << 17, 1 / SR); k = (w > 110) & (w < 340); _LONG[ipa] = x, float(w[k][np.argmax(f[k])])
    return _LONG[ipa]
def wail(name, d, a, top, c, ipa='nˈæːː.'):
    """The voice is thrown up, holds, and slides off, and at the end it shakes."""
    x, base = held(ipa); t = T(d); u = t / d; g = np.interp(u, [0, 0.12, 0.5, 0.8, 1], [a, top, top * 0.97, c, c * 0.86]) * (1 + 0.02 * np.sin(TAU * 6.1 * t) * np.minimum(1, u * 3) + 0.035 * wander(d, 0.05, (name, 'w'), -1, 1) * np.clip(u * 2 - 0.8, 0, 1)) / base
    need = int(np.sum(g)) + SR // 4; y = fit(faster(stretch(x, max(1.0, need / len(x)), 0.06, name) if len(x) < need else x, g), len(t)); return warm(eq(y, ('peak', 1300, 9, 0.8), ('peak', 3300, 9, 0.9), ('low', 260, -5)), 2.9) * line(d, (0, 0), (0.06, 1), (d * 0.65, 0.9), (d * 0.88, 0.4), (d, 0))
@sound('bed_child_cries', 2, BIG, fade=1.0)
def _(n, i):
    """It has woken, and saw. Three sobs, and between them the breath that will not come."""
    r = seed(n); t = 0.35; p = [(lev(breath(n, 0.36, 'in', 1500, 0.8), -29), 0.0)]
    for k, (d, a, b, g) in enumerate(((1.65, 378, 520, -16), (1.3, 385, 548, -15.5), (1.95, 370, 500, -16.5)) if i == 0 else ((1.3, 372, 505, -16), (1.75, 385, 535, -15.5), (1.7, 360, 480, -17))):
        p.append((lev(wail((n, k), d, a * float(r.uniform(0.97, 1.03)), b, a * 1.08), g), t)); t += d + 0.02
        for j in range(3): p.append((lev(breath((n, k, j), 0.11, 'in', 1650, 0.8), -29 + j), t + 0.12 * j))
        t += 0.50
    return room(mix(*p), 0.3, 1.7)

# ------------------------------------------------------------------------------------------------------------------ the house round it

@sound('bed_door_opens', 2, BIG - 4, fade=0.9)
def _(n, i):
    """The door is as high as a tower. Its latch falls like a hammer, and then it takes its time."""
    return room(mix((lev(knock((n, 0), 420, 0.8, 0.07, 'wood', 0.5), -26), 0), (lev(plate(n, 760, 0.7, 0.12), -31), 0.01), (lev(knock(n, 205, 0.8, 0.17, 'wood', 1.0), -20), 0.17), (lev(burst(n, (62, 0.7, 0.30, 1.0), (240, 0.8, 0.10, 0.5)), -21), 0.18), (lev(plate((n, 2), 430, 0.8, 0.2), -29), 0.19),
        (lev(groan(n, 2.3, (0, 46 + 6 * i), (0.7, 74), (1.5, 58 + 9 * i), (2.3, 88)), -21), 0.55), (lev(tower(n, 1.9, 10, 17, 1.0, 0.4), -28), 0.6), (lev(whoosh(n, 2.4, 110, 330, 0.6, 1.1), -26), 0.35)), 0.24, 1.7)
@sound('bed_door_creaks', 2, CALL - 1, fade=0.8)
def _(n, i): d = 2.5 + 0.3 * i; return room(mix((lev(groan(n, d, (0, 92 - 18 * i), (d * 0.35, 61 + 12 * i), (d * 0.7, 78), (d, 43)), -20), 0), (lev(tower(n, d * 0.8, 16, 9, 1.0, 0.4), -29), 0.2), (lev(whoosh(n, d, 260, 110, 0.4, 1.1), -28), 0.2)), 0.26, 1.7)
@sound('bed_door_shuts', 2, CALL + 1, fade=0.9)
def _(n, i):
    """The last of the light is drawn in, and the whole wall takes the blow."""
    return room(mix((lev(groan(n, 0.8, (0, 58 + 8 * i), (0.8, 112)), -25), 0), (lev(whoosh(n, 0.9, 420, 120, 0.7, 1.1), -24), 0.05), (lev(burst(n, (48, 0.6, 0.55, 1.0), (126, 0.8, 0.25, 0.8), (520, 0.9, 0.08, 0.4)), -15), 0.80), (lev(knock(n, 150, 0.5, 0.22, 'wood', 1.0), -20), 0.80), (lev(knock((n, 2), 215, 0.85, 0.12, 'wood', 0.7), -24), 0.93), (lev(plate(n, 380, 0.7, 0.2), -30), 0.94), (lev(knock((n, 3), 390, 0.7, 0.06, 'wood', 0.4), -28), 1.05)), 0.32, 2.0)
@sound('bed_breath_in', 4, SMALL, fade=0.4)
def _(n, i): d = 1.45 + 0.09 * i; return room(mix((lev(breath(n, d, 'in', 440 + 26 * i, 1.15), -25), 0), (lev(wind(n, d, 190, 0.2, 0.8) * line(d, (0, 0), (d * 0.75, 1), (d, 0)), -29), 0), (lev(paint_(n, d, ((0, 0), (d * 0.6, 1), (d, 0)), (2300, 0.35, 1.0)), -42), 0)), 0.2)
@sound('bed_breath_out', 4, SMALL, fade=0.5)
def _(n, i): d = 1.85 + 0.1 * i; return room(mix((lev(breath(n, d, 'out', 390 + 20 * i, 1.15), -25), 0), (lev(wind(n, d, 160, 0.2, 0.8) * line(d, (0, 0), (0.3, 1), (d, 0)), -28), 0), *([(lev(kid(n, 1, 'sleepy', 0.9, 2.2, 0.8, 'mˈm.'), -38), 0.15)] if i == 3 else [])), 0.2)
@sound('bed_sigh', 3, SMALL + 2, fade=0.6)
def _(n, i): d = 2.4; return room(mix((lev(breath((n, 0), 0.9, 'in', 520, 1.1), -29), 0), (lev(breath(n, d, 'out', 420, 1.2), -25), 0.95), (lev(kid(n, 1, 'sleepy', 0.88, 2.4, 0.55, ('hˈɑːʊm.', 'mˈɔːm.', 'hˈoʊ.')[i]), -28), 1.0), (lev(cloth(n, 0.8, 0.9), -32), 1.7)), 0.25)
@sound('bed_floorboard', 4, THING, fade=0.5)
def _(n, i):
    """Somebody stands behind the door, and shifts their weight."""
    r = seed(n); s = lambda k, t, g: (lev(burst((n, k), (64, 0.6, 0.30, 1.0), (170, 0.8, 0.12, 0.6)), -23 + g), t); b = tuple((q * (1.0, 0.86, 1.14, 0.93)[i], 7) for q in (206, 455, 990, 1700))
    return room(lp(mix(s(0, 0, 0), (lev(groan(n, 0.8 + 0.15 * (i % 2), (0, (52, 84, 66, 95)[i]), (0.4, (88, 60, 97, 71)[i]), (0.95, (64, 49, 83, 52)[i]), body=b), -21), 0.08), *([s(1, 1.05 + 0.1 * float(r.uniform()), -3)] if i % 2 else []), *([(lev(groan((n, 2), 0.42, (0, 70), (0.42, 92), body=b), -27), 1.2)] if i > 1 else [])), 1150, 1), 0.45)
@sound('bed_car', 3, THING - 1, fade=1.0)
def _(n, i):
    """It comes from one side, wet tyres and a tired engine, is before the window, and goes, and its voice falls as it passes."""
    d = 6.0; x = T(d); at = 2.75; u = (x - at) / (0.95, 1.15, 0.85)[i]; near = 1 / (1 + u * u); pitch = 1 - 0.055 * np.tanh(u * 1.4); f = (47, 39, 54)[i] * pitch * (1 + 0.01 * wander(d, 0.2, n, -1, 1)); eng = lp(_saw(np.cumsum(f) / SR, 16) + 0.5 * _saw(np.cumsum(f * 1.503) / SR, 10), 420, 2) * near ** 0.8
    env = lambda t: np.interp(t, x[::400], near[::400]); road = paint(d, lambda t, q: (hum(q, 480, 1.1) + 0.55 * hum(q, 1700, 0.8) * env(t) + 0.22 * hum(q, 4200, 0.7) * env(t) ** 2) * env(t) ** 1.3, (n, 'road'), 1024)
    return room(lp(mix((lev(eng, -24), 0), (lev(road, -22), 0), (lev(splash(n, 0.5, 0.3), -33), at - 0.1)), 1900, 1) * swell(d, 0.5, 0.9), 0.25)
@sound('bed_clock', 4, TINY - 1)
def _(n, i): f = (1730, 1690, 1770, 1710)[i]; return small(mix((lev(knock(n, f, 0.85, 0.02, 'wood', 0.12), -31), 0), (lev(tin(n, f * 0.62, 0.05, 0.4, 0.1), -38), 0.004), (lev(tick(n, 2600, 8000, 0.003), -40), 0.018)), 0.4)
@sound('bed_wind_up', 3, SMALL + 1, fade=0.1)
def _(n, i): return small(mix((lev(ratchet(n, 7 + i, 0.055, 1420 + 90 * i, 0.22), -25), 0), (lev(creak(n, 0.42, 60, 95, ((880, 12), (1900, 13), (3400, 12)), 0.2), -35), 0), (lev(spring(n, 210 + 20 * i, 260, 0.4, 8, 0.4), -38), 0.05)), 0.35)

def comb(n, sour_):
    """The lullaby on a comb of steel a hand long. When the child is afraid the spring runs unevenly and three of its teeth are bent."""
    p = Page(n, 102, 0.12 if sour_ else 0.012, 0.03 if sour_ else 0.006).ease(36); bent = {'E': -0.62, 'D': 0.38, 'G': -0.2}
    def bend(text, at, up):
        out = []
        for w in text.split():
            q = w.split(':'); out.append((q[0], at, float(q[1]), float(q[2]) if len(q) > 2 else 1.0)); at += float(q[1])
        return [([hz(a) * 2 ** ((up + (bent.get(a[0], 0.06) if sour_ else 0.0)) / 12)], t, l, v) for a, t, l, v in out if a != '-' and not (sour_ and t in (10.5, 22.5))]
    tooth = (lambda f, s, v, m: add(box(f, s, v, m), box(f * 1.012, s, v, (m, 'b')) * 0.55, tick((m, 'z'), 1800, 6000, 0.01) * 0.05)) if sour_ else box
    p.play('comb', tooth, bend(TUNE_, 0.5, 12)).play('low', box, bend('A4:1:.5 E5:1:.4 C5:1:.4 F4:1:.5 C5:1:.4 A4:1:.4 D4:1:.5 A4:1:.4 F4:1:.4 C4:1:.5 G4:1:.4 E4:1:.4 C4:1:.5 G4:1:.4 E4:1:.4 E4:1:.5 B4:1:.4 G4:1:.4 F4:1:.5 A4:1:.4 G4:1:.4 C4:1:.5 G4:1:.4 E4:1:.4 '
        'A4:1:.5 E5:1:.4 C5:1:.4 G4:1:.5 D5:1:.4 B4:1:.4 F4:1:.5 A4:1:.4 E4:1:.4 A4:3:.5', 0.5, 0), g=0.8)
    for k in range(75): p.put('works', add(tick((n, k % 7), 1800, 6500, 0.003), knock((n, k % 7), 1500, 0.8, 0.014, 'wood', 0.05) * 0.4), p.sec(0.5 * k), 0.5 if k % 2 else 0.85)
    return p.done(dict(comb=(-20, 'wood', 0.3), low=(-27, 'wood', 0.3), works=(-41, 'wood', 0.2)), 37.4, 1.9, 0.9 if sour_ else 0.25, 0.25).mean(axis=0)[:int(SR * 23.9)]
@sound('mus_bed_box', 1, TUNE, **SONG)
def _(n, i): return comb(n, False)
@sound('mus_bed_box_sour', 1, TUNE, **SONG)
def _(n, i): return comb(n, True)

# ------------------------------------------------------------------------------------------------------------------ what one finds, and what one does with it

@sound('bed_pick', 5, SMALL - 1)
def _(n, i): return small(mix((lev(cloth(n, 0.16, 0.7, 0.04), -29), 0), (lev(drop(n, 430 + 60 * i, 0.06, 0.9), -29), 0.02), (lev(knock(n, 520 + 70 * i, 0.4, 0.04, 'wood', 0.4), -31), 0.01)))
@sound('bed_put', 5, SMALL)
def _(n, i): return small(mix((lev(knock(n, 235 + 22 * i, 0.35, 0.09, 'wood', 0.9), -27), 0), (lev(knock((n, 2), 340 + 25 * i, 0.4, 0.05, 'wood', 0.4), -33), 0.05 + 0.01 * i), (lev(fluff(n, 0.16, 240), -33), 0)))
@sound('bed_mend', 5, SMALL)
def _(n, i):
    """A needle as long as a sword, a thread like a rope."""
    return small(mix((lev(add(tick(n, 2300, 9000, 0.003), cloth(n, 0.13, 0.5) * 0.8), -29), 0), (lev(paint_((n, 'draw'), 0.30, ((0, 0), (0.12, 1), (0.30, 0)), (((0, 900), (0.3, 2700)), 0.45, 1.0), (380, 0.7, 0.6)), -27), 0.05), (lev(pluck(hz(('E3', 'G3', 'A3', 'D3', 'B2')[i]), 0.5, 0.3, 0.3, n), -32), 0.33), *([(lev(tick((n, 's'), 2600, 9500, 0.005), -30), 0.46), (lev(tick((n, 's2'), 2000, 8000, 0.004), -33), 0.53)] if i % 2 else [])))
@sound('bed_mended', 2, THING, fade=0.4)
def _(n, i):
    """It is wound, it is whole, and it knows whose it is."""
    return halo(mix((lev(ratchet(n, 4, 0.06, 1500, 0.2), -28), 0), (lev(spring(n, 330, 520, 0.35, 15, 0.4), -32), 0.22), *[(lev(bell(hz(q), 1.5, 'musicbox', 1.2, 0.9, name=(n, k)), -24), 0.30 + 0.11 * k) for k, q in enumerate((('C6', 'E6', 'G6', 'C7'), ('A5', 'C6', 'E6', 'A6'))[i])], (lev(knock(n, 700, 0.6, 0.04, 'wood', 0.3), -31), 0.3)), 0.22, 'wood', 0.8)
@sound('bed_brick_on', 6, SMALL + 1)
def _(n, i): return small(mix((lev(plastic((n, 1), 980 + 55 * i, 0.03), -29), 0), (lev(plastic(n, 1240 + 60 * (i * 5 % 6), 0.04), -25), 0.030 + 0.004 * (i % 3)), (lev(knock(n, 330, 0.5, 0.045, 'wood', 0.6), -31), 0.03)), 0.3)
@sound('bed_brick_off', 5, SMALL)
def _(n, i): return small(mix((lev(creak(n, 0.05, 160, 260, ((1500, 8), (3000, 9))), -33), 0), (lev(plastic(n, 1420 + 70 * i, 0.03), -26), 0.035), (lev(drop(n, 520 + 40 * i, 0.05, 0.9), -29), 0.038)), 0.3)
@sound('bed_domino', 6, SMALL)
def _(n, i): f = (1080, 1190, 1010, 1130, 1240, 960)[i]; return small(mix((lev(knock(n, f, 0.75, 0.05, 'wood', 0.45), -26), 0), (lev(knock((n, 2), f * 1.27, 0.7, 0.03, 'wood', 0.2), -32), 0.021 + 0.004 * i), (lev(burst(n, (420, 0.8, 0.04, 1.0)), -31), 0)), 0.3)
@sound('bed_paper', 6, SMALL)
def _(n, i): r = seed(n); d = float(r.uniform(0.34, 0.6)); return small(mix((lev(paper(n, d, 0.45), -26), 0), *([(lev(paper((n, 2), d * 0.6, 0.65), -30), d * 0.55)] if i % 2 else []), (lev(whoosh(n, d, 240, 620, 0.4, 0.9), -34), 0)), 0.3)
@sound('bed_cloth', 6, THING - 2, fade=0.3)
def _(n, i):
    """A blanket as large as a sail is thrown, falls, and lies."""
    d = 0.75 + 0.1 * (i % 3); return small(mix((lev(cloth(n, d, 0.85), -23), 0), (lev(cloth((n, 2), 0.32, 0.4, 0.03), -28), 0.05 + 0.03 * i), (lev(whoosh(n, d, 170, 480, 0.4, 1.1), -27), 0), (lev(fluff(n, 0.35, 190), -28), d * 0.75)), 0.3)
@sound('bed_bundle', 2, THING - 1, fade=0.4)
def _(n, i): return halo(mix((lev(cloth(n, 0.4, 0.6), -26), 0), (lev(creak(n, 0.12, 120, 170, ((900, 8), (2100, 9))), -33), 0.12), *[(lev(knock((n, k), 700 + 180 * k, 0.5, 0.06) if k % 2 else tin((n, k), 900 + 120 * k, 0.07, 0.5, 0.2), -31), 0.30 + 0.07 * k) for k in range(4)], *[(lev(bell(hz(q), 1.2, 'musicbox', 1.0, 0.8, name=(n, q)), -28), 0.42 + 0.09 * k) for k, q in enumerate((('G5', 'C6', 'E6'), ('E5', 'A5', 'C6'))[i])]), 0.2, 'wood', 0.8)
@sound('bed_gift', 2, THING, fade=0.5)
def _(n, i):
    """String, paper, a lid: and what one put into the box in a dream is lying in it."""
    return halo(mix((lev(pluck(hz('D4'), 0.3, 0.6, 0.2, n), -31), 0), (lev(paper(n, 0.55, 0.7), -26), 0.08), (lev(paper((n, 2), 0.4, 0.8), -29), 0.42), (lev(knock(n, 310, 0.3, 0.07, 'wood', 0.6), -29), 0.72), *[(lev(bell(hz(q), 1.7, 'celesta', 1.4, 0.8, name=(n, q)), -26), 0.78 + 0.12 * k) for k, q in enumerate((('E5', 'G5', 'C6', 'E6', 'G6'), ('C5', 'E5', 'A5', 'C6', 'E6'))[i])]), 0.28, 'dream', 1.4)
@sound('bed_badge', 1, CALL - 1, fade=0.8)
def _(n, i):
    """A star of gold paper for having been brave. All the toys stand up."""
    p = [(lev(bell(hz(q), 2.4, 'musicbox', 2.0, 0.9, name=(n, k)), -23), t) for k, (q, t) in enumerate((('E5', 0), ('G5', 0.18), ('E5', 0.36), ('C6', 0.56), ('E6', 0.56), ('G6', 1.02), ('C7', 1.20)))]
    return halo(mix((lev(paper(n, 0.3, 0.8), -31), 0), *p, (lev(horn(n, (('C5', 0.16), ('E5', 0.16), ('G5', 0.5))), -28), 0.56), *[(lev(tin((n, k), 900 + 140 * k, 0.08, 0.6, 0.3), -33), 1.02 + 0.05 * k) for k in range(5)], (lev(chord(('C4', 'G4', 'E5'), 2.2, 'a', 4, 0.5, 1.3, n), -30), 0.56)), 0.3, 'dream', 1.8)

# ------------------------------------------------------------------------------------------------------------------ toys

def horn(name, seq):
    """A horn of tin as long as a finger: thin, a little flat, and very much in earnest."""
    out = []; t = 0.0
    for k, (q, d) in enumerate(seq):
        x = T(d + 0.05); f = hz(q) * 0.992 * (1 - 0.045 * np.exp(-x * 34)) * (1 + 0.004 * np.sin(TAU * 6.1 * x)); y = _saw(np.cumsum(f) / SR, 12); e = swell(d + 0.05, 0.012, 0.05); y = warm(eq(lp(y, 4600, 1), ('peak', 820, 8, 1.3), ('peak', 1900, 7, 1.6), ('low', 300, -8)), 1.8) * e * (1 - 0.18 * np.sin(TAU * 27 * x) ** 2)
        out.append((hp(y, 300) + noise(d + 0.05, (name, k), 900, 6000) * 0.05 * e, t)); t += d
    return mix(*out)
@sound('bed_torch_on', 2, SMALL)
def _(n, i): return small(mix((lev(plastic(n, 1500 + 90 * i, 0.02, 0.2), -28), 0), (lev(plastic((n, 2), 2050, 0.022, 0.3), -26), 0.034), (lev(bell(hz('E7'), 0.4, 'glass', 0.25, 0.6, name=n), -41), 0.05)))
@sound('bed_torch_off', 2, SMALL)
def _(n, i): return small(mix((lev(plastic(n, 1900 + 90 * i, 0.02, 0.2), -28), 0), (lev(plastic((n, 2), 1240, 0.026, 0.4), -26), 0.034)))
@sound('bed_torch_dying', 2, SMALL - 1, fade=0.15)
def _(n, i):
    """What is left of the battery comes in crumbs."""
    d = 0.7; g = np.clip(wander(d, 0.013, n) * 2.8 - 1.2, 0, 1) * line(d, (0, 1), (0.35, 0.8), (d, 0)); y = (sum(np.sin(TAU * 118 * k * T(d)) / k for k in (1, 2, 3, 5, 8)) + noise(d, (n, 'h'), 1500, 6000) * 0.5) * g; return small(mix((lev(lp(y, 4200, 1), -28), 0), (lev(grains(d, 26, lambda r, t: tick((n, round(t, 4)), 1800, 7000, 0.003), n), -33), 0)))
@sound('bed_yoyo', 4, SMALL + 1, fade=0.1)
def _(n, i):
    """Down the string, a moment asleep at the end of it, and home into the hand."""
    d = 0.86 + 0.05 * (i % 2); x = T(d); s = 210 + 290 * np.sin(math.pi * x / d) ** 0.8 + 12 * i; ph = np.cumsum(s) / SR; whirr = (np.sin(TAU * ph) + 0.5 * np.sin(TAU * 2.02 * ph) + 0.22 * np.sin(TAU * 3.1 * ph)) * (0.7 + 0.3 * np.sin(TAU * ph / 7)); at = lambda t: np.interp(t, x[::200], s[::200])
    air = paint(d, lambda t, f: hum(f, at(t) * 2.4, 0.5) + 0.35 * hum(f, 2600, 0.7), n, 512); e = line(d, (0, 0), (0.06, 0.8), (d * 0.48, 0.5), (d * 0.9, 1), (d, 0)); return small(mix((lev(whirr * e, -33), 0), (lev(air * e, -26.5), 0), (lev(knock(n, 540, 0.5, 0.05, 'wood', 0.5), -29), 0), (lev(knock((n, 2), 430, 0.5, 0.07, 'wood', 0.8), -26), d * 0.93), (lev(cloth(n, 0.1, 0.6), -34), d * 0.93)))
@sound('bed_sling_pull', 3, SMALL - 1)
def _(n, i): d = 0.45; return small(mix((lev(creak(n, d, 62 + 6 * i, 138, ((430, 8), (860, 9), (1700, 8)), 0.15), -28), 0), (lev(paint_(n, d, ((0, 0), (0.3, 1), (d, 0)), (((0, 240), (d, 520)), 0.25, 1.0), (1500, 0.6, 0.2)), -30), 0)))
@sound('bed_sling_shot', 4, THING - 1)
def _(n, i): return small(mix((lev(burst(n, (330, 0.8, 0.04, 1.0), (1500, 0.9, 0.02, 0.6)), -24), 0), (lev(pluck(148 + 11 * i, 0.32, 0.8, 0.16, n), -27), 0.002), (lev(whoosh(n, 0.24, 900, 2600, 0.25, 0.45), -27), 0.01), (lev(cloth(n, 0.09, 0.4), -31), 0)))
@sound('bed_marble', 8, SMALL)
def _(n, i):
    """Glass on a floor."""
    r = seed(n); f = (2380, 2710, 2140, 2520, 2900, 2260, 2620, 2060)[i]; t = 0.0; gap = float(r.uniform(0.07, 0.13)); p = []
    for k in range((1, 2, 1, 3, 1, 2, 4, 1)[i]): p += [(lev(bell(f * (1 + 0.004 * k), 0.22, 'glass', 0.13, 0.8, 0.002, 0.0005, (n, k)), -28 - 3 * k), t), (lev(knock((n, k), 620, 0.6, 0.04, 'wood', 0.5), -29 - 3 * k), t)]; t += gap; gap *= 0.62
    return small(mix(*p))
@sound('bed_squirt', 5, SMALL - 1)
def _(n, i): d = 0.24 + 0.03 * (i % 3); return small(mix((lev(paint_(n, d, ((0, 0), (0.02, 1), (d * 0.7, 0.8), (d, 0)), (((0, 1500), (0.06, 2700 + 150 * i), (d, 1900)), 0.55, 1.0), (620, 0.7, 0.4)), -27), 0), (lev(plastic(n, 820, 0.025), -32), 0), (lev(bubbles(n, d, 60, 700, 2200), -33), 0.02)))
@sound('bed_splash', 5, SMALL - 1)
def _(n, i): return small(mix((lev(splash(n, 0.34, 0.04), -27), 0), (lev(bubbles(n, 0.4, 26, 600, 2100, lambda t: max(0, 1 - t / 0.4)), -31), 0.02), (lev(burst(n, (260, 0.8, 0.05, 1.0)), -31), 0)))
@sound('bed_top_spin', 3, SMALL - 1, fade=0.2)
def _(n, i):
    """A tin top hums a chord that it was given at the factory."""
    d = 1.02; x = T(d); w = 1 + 0.012 * np.sin(TAU * 6.8 * x + i); b = 198; y = sum(a * np.sin(TAU * np.cumsum(b * k * w) / SR + p) for k, a, p in ((1, 1.0, 0), (1.004, 0.6, 1), (1.503, 0.7, 2), (2.002, 0.5, 0.4), (3.01, 0.22, 1.4), (4.52, 0.08, 0.7))); r = paint_(n, d, ((0, 1), (d, 1)), (1450, 0.7, 1.0), (420, 0.7, 0.7))
    return mix((lev(y * swell(d, 0.26, 0.36) * (0.82 + 0.18 * np.sin(TAU * 12.7 * x)), -27), 0), (lev(r * swell(d, 0.26, 0.36), -34), 0))
@sound('bed_top_fall', 3, SMALL + 1, fade=0.2)
def _(n, i):
    r = seed(n); t = 0.0; gap = 0.17; p = []; k = 0
    while gap > 0.022: p.append((lev(tin((n, k), 640 + 60 * (k % 3) + 30 * i, 0.07, 0.5, 0.5), -25 - 0.8 * k), t)); t += gap; gap *= float(r.uniform(0.80, 0.88)); k += 1
    return small(mix(*p, (lev(paint_(n, 0.4, ((0, 0), (0.1, 1), (0.4, 0)), (700, 0.6, 1.0), (2100, 0.6, 0.4)), -32), t - 0.1)))
@sound('bed_plane', 3, SMALL + 1, fade=0.4)
def _(n, i): d = 1.2; return small(mix((lev(paper(n, 0.22, 0.8), -28), 0), (lev(whoosh(n, d, 260, 980 + 60 * i, 0.3, 0.9), -25), 0.05), (lev(paper((n, 2), 0.9, 0.35) * (0.5 + 0.5 * np.sin(TAU * 17 * T(0.95))), -33), 0.15)), 0.3)
@sound('bed_car_wind', 3, SMALL + 1)
def _(n, i): return small(mix((lev(ratchet(n, 12, 0.044, 1020 + 60 * i, 0.4, 0.8), -25), 0), (lev(tin(n, 520, 0.09, 0.3, 0.4), -33), 0), (lev(creak(n, 0.5, 80, 120, ((640, 10), (1500, 11))), -36), 0)), 0.3)
@sound('bed_car_go', 4, SMALL - 1, fade=0.16)
def _(n, i):
    """Wheels of cogs under a bonnet of tin, going as fast as they can."""
    d = 0.72; r = seed(n); g = mix(*[(add(tick((n, k), 1500, 6500, 0.002), knock((n, k % 6), 1250 + 170 * (k % 3), 0.8, 0.012, 'wood', 0.1) * 0.6), k * 0.0205 * float(r.uniform(0.98, 1.02)), float(r.uniform(0.5, 1.0))) for k in range(34)]); x = T(d); b = np.sin(TAU * 92 * x) + 0.6 * np.sin(TAU * 184.6 * x) + 0.3 * np.sin(TAU * 277 * x)
    return mix((lev(fit(ring(g, 1450, 4) + g * 0.7, len(x)) * swell(d, 0.05, 0.16), -27), 0), (lev(b * swell(d, 0.05, 0.16), -36), 0), (lev(paint_(n, d, ((0, 0), (0.06, 1), (d - 0.15, 1), (d, 0)), (330, 0.8, 1.0), (1500, 0.8, 0.35)), -31), 0))
def growler(name, d=1.2, f=119.0, size=1.85):
    """The box in the belly of an old bear, which growls when he is tipped."""
    x = T(d); g = f * line(d, (0, 1.12), (d * 0.3, 1.0), (d, 0.80)) * (1 + 0.076 * wander(d, 0.06, (name, 'p'), -1, 1)); y = throat(cords(g, d, 0.12, 0.05, 0.19, 0.535, name), [(0, 'm'), (d * 0.22, 'o'), (d * 0.65, 'a'), (d, 'm')], size)
    beat = (0.5 + 0.5 * np.sin(TAU * np.cumsum(25 * (1 + 0.12 * wander(d, 0.12, (name, 'beat'), -1, 1))) / SR)) ** 1.6; air = paint_((name, 'air'), d, ((0, 1), (d, 1)), (240, 0.8, 1.0), (620, 0.7, 0.7), (1500, 0.6, 0.15)); air = fit(air, len(x))
    return add(lev(lp(warm(y, 3.0), 2450, 1) * (0.7 + 0.3 * beat), -22), lev(air * (0.15 + 0.85 * beat), -25)) * line(d, (0, 0), (0.09, 1), (d * 0.7, 0.8), (d, 0))
@sound('bed_bear', 4, THING - 1, fade=0.1)
def _(n, i): d = (1.2, 0.85, 1.35, 0.7)[i]; return small(mix((lev(growler(n, d, (119, 124, 112, 128)[i], (1.86, 1.72, 1.84, 1.69)[i]), -22), 0.03), (lev(fluff(n, 0.25, 210), -30), 0), (lev(cloth(n, 0.3, 0.9), -32), 0.05)), 0.3)
@sound('bed_bear_hurt', 3, HURT - 3)
def _(n, i): return small(mix((lev(fluff(n, 0.2, 180), -23), 0), (lev(thud(n, 92, 0.14), -25), 0), (lev(growler(n, 0.42, 158 + 11 * i, 1.7), -22), 0.02), (lev(tear(n, 0.14, 0.4), -35), 0.01)), 0.3)
@sound('bed_bear_gone', 2, THING, fade=0.5)
def _(n, i): return small(mix((lev(growler(n, 1.4, 106, 1.9) * line(1.4, (0, 1), (1.4, 0.2)), -24), 0), (lev(tear(n, 0.4, 0.3), -31), 0.15), (lev(fluff(n, 0.5, 170), -23), 0.8), (lev(cloth(n, 0.9, 0.95), -26), 0.6), (lev(breath(n, 1.0, 'out', 520), -32), 1.0)), 0.35)
@sound('bed_soldier_step', 6, STEP + 2)
def _(n, i): return small(mix((lev(tin(n, (1180, 1290, 1090, 1240, 1140, 1330)[i], 0.045, 0.4, 0.3), -30), 0), (lev(knock(n, 260, 0.4, 0.06, 'wood', 0.8), -30), 0), (lev(tin((n, 2), 1900, 0.03, 0.3, 0.1), -39), 0.06)), 0.3)
@sound('bed_soldier_shot', 4, THING + 1)
def _(n, i):
    """A gun as long as a match, and it is not a small matter to it."""
    return small(mix((lev(cork(n, 520 + 40 * i), -24), 0), (lev(burst(n, (170, 0.8, 0.09, 1.0), (900, 0.9, 0.035, 0.7), (3400, 0.9, 0.02, 0.4)), -21), 0.002), (lev(tin(n, 1650, 0.08, 0.5, 0.1), -32), 0.01), (lev(paint_(n, 0.25, ((0, 1), (0.25, 0)), (2600, 0.7, 1.0)), -34), 0.02)), 0.45)
@sound('bed_soldier_hurt', 3, THING - 1)
def _(n, i): return small(mix((lev(tin(n, 760 + 70 * i, 0.16, 0.9, 0.5), -23), 0), (lev(tin((n, 2), 1240, 0.09, 0.5, 0.1), -31), 0.05), (lev(spring(n, 380, 300, 0.3, 22, 0.4), -34), 0.03)), 0.3)
@sound('bed_soldier_down', 2, THING + 1, fade=0.3)
def _(n, i): r = seed(n); t = np.cumsum(np.r_[0.0, r.uniform(0.05, 0.15, 7)]); return small(mix(*[(lev(tin((n, k), float(r.uniform(700, 1500)), 0.13, 0.7, 0.4), -23 - 1.2 * k), float(q)) for k, q in enumerate(t)], (lev(knock(n, 300, 0.4, 0.08, 'wood', 0.9), -27), 0.02), (lev(ratchet(n, 4, 0.11, 1200), -34), 0.7)), 0.35)
@sound('bed_captain', 4, THING - 2, fade=0.12)
def _(n, i): return small(lev(horn(n, ((('G4', 0.10), ('G4', 0.10), ('C5', 0.17), ('E5', 0.32)), (('C5', 0.13), ('E5', 0.13), ('G5', 0.36)), (('E5', 0.12), ('C5', 0.12), ('G4', 0.12), ('C5', 0.34)), (('G4', 0.09), ('C5', 0.09), ('E5', 0.09), ('C5', 0.09), ('G5', 0.32)))[i]), -22), 0.4)
@sound('bed_train_go', 4, SMALL, fade=0.12)
def _(n, i):
    """Over the joints of the rails, two and two, and steam that is only a whistle of breath."""
    d = 0.9; k_ = lambda t, g, f: (lev(add(tin((n, t), f, 0.06, 0.4, 0.5), knock((n, t), 330, 0.5, 0.06, 'wood', 0.8)), -26 + g), t); return mix(k_(0.0, 0, 860), k_(0.10, -3, 940), k_(0.42, -1, 830), k_(0.52, -4, 910), (lev(paint(d, lambda t, f: hum(f, 620 + 60 * i, 0.9) * (0.5 + 0.5 * np.sin(TAU * t / 0.42 - 1.2)) ** 2 * np.interp(t, [0, 0.05, 0.75, d], [0, 1, 1, 0]), n, 512), -29), 0), d=d)
@sound('bed_train_whistle', 2, THING, fade=0.4)
def _(n, i): a = lambda d, k: add(*[pipe(hz(q) * (1 - 0.02 * np.exp(-T(d) * 14)), d, 0.45, 0.03, 0.10, 0.004, (n, q, k)) for q in (('B5', 'D#6', 'F#6'), ('A5', 'C#6', 'E6'))[i]]); return small(mix((lev(a(0.30, 1), -23), 0), (lev(a(0.80, 2), -22), 0.42), (lev(paint_(n, 1.3, ((0, 0), (0.05, 1), (1.0, 0.8), (1.3, 0)), (3100, 0.8, 1.0)), -33), 0)), 0.5)

# ------------------------------------------------------------------------------------------------------------------ wax and paper

@sound('bed_crayon', 8, SMALL - 1)
def _(n, i):
    """Wax on whatever there is: it drags, and it catches on the grain."""
    r = seed(n); d = float(r.uniform(0.18, 0.32)); e = ((0, 0), (0.03, 1), (d * 0.7, 0.85), (d, 0)); y = paint_(n, d, e, (((0, 760), (d * 0.5, 1180 + 90 * (i % 4)), (d, 820)), 0.5, 1.0), (230, 0.8, 0.5), (((0, 2300), (d * 0.5, 3300 + 120 * (i % 4)), (d, 2500)), 0.45, 0.62), (5600, 0.5, 0.2)) * (0.25 + 0.75 * wander(d, 0.009, (n, 'grain')) ** 1.6)
    return small(mix((lev(y, -26), 0), (lev(knock(n, 620, 0.4, 0.02, 'wood', 0.2), -37), 0)))
@sound('bed_rub', 4, SMALL - 1)
def _(n, i): k_ = 3 + i % 2; return small(mix(*[(lev(paint_((n, k), 0.15, ((0, 0), (0.05, 1), (0.15, 0)), (((0, 520), (0.15, 760 if k % 2 else 430)), 0.5, 1.0), (190, 0.7, 0.5), (1700, 0.6, 0.4)), -27 - k * 0.5), 0.125 * k) for k in range(k_)], (lev(crumbs(n, 5, 0.3, 900, 2600, 0.004), -38), 0.3)))
def titter(name, k=0, high=1.0):
    """A drawing laughs: it has a very small throat, and somebody has tickled it."""
    n, step_, deeper, slow, up = ((6, 0.115, 0.600, 1.0, 0.345), (7, 0.153, 0.694, 0.56, 0.17), (5, 0.125, 0.578, 1.0, 0.35), (6, 0.145, 0.58, 0.71, 0.33), (4, 0.135, 0.62, 0.8, 0.25))[k % 5]; r = seed((name, 'titter')); p = []; t = 0.04
    for j in range(n):
        x = kid((name, 'ha', j), 1, 'small', deeper / high / (1 + up * math.sin(math.pi * j / max(1, n - 1))), slow, 0.0, 'hˈɛ.' if k != 1 else 'hˈiː.'); d = min(len(x) / SR, step_ * 0.85); m = int(SR * d); x = x[:m] * line(d, (0, 1), (d * 0.55, 0.9), (d, 0))[:m]
        p += [(lev(x, -22 - 0.5 * j), t), (lev(breath((name, j, 'h'), 0.07, 'out', 1700), -34), t - 0.04)]; t += step_ * float(r.uniform(0.93, 1.07))
    return mix(*p)
@sound('bed_giggle', 5, SMALL + 1, fade=0.1)
def _(n, i): return small(mix((lev(titter(n, i), -25), 0), (lev(paper(n, 0.3, 0.5), -36), 0)), 0.35)
@sound('bed_hole_opens', 2, THING + 1, fade=0.5)
def _(n, i):
    """The black circle is scribbled full, gives, and there is a draught in it."""
    return inside(mix((lev(reverse(paint_(n, 0.45, ((0, 1), (0.45, 0)), (520, 0.8, 1.0), (1700, 0.7, 0.3))), -26), 0), (lev(drop(n, 170, 0.22, -0.5), -23), 0.40), (lev(burst(n, (90, 0.7, 0.28, 1.0), (380, 0.9, 0.08, 0.5)), -23), 0.40), (lev(breath(n, 1.3, 'in', 420, 1.6), -25), 0.45), (lev(paper(n, 0.4, 0.6), -31), 0.35)), 'well', 0.4)
@sound('bed_hole_shuts', 2, THING, fade=0.3)
def _(n, i): return inside(mix((lev(reverse(breath(n, 0.55, 'out', 460, 1.5)), -26), 0), (lev(reverse(whoosh(n, 0.5, 300, 90, 0.2, 1.0)), -26), 0), (lev(drop(n, 210, 0.14, 0.9), -24), 0.50), (lev(knock(n, 190, 0.4, 0.13, 'wood', 1.0), -22), 0.52), (lev(paper(n, 0.2, 0.5), -31), 0.54)), 'well', 0.25)
@sound('bed_friend_rises', 3, THING, fade=0.4)
def _(n, i):
    """A sheet is folded along its lines, four times; and then it stands, and finds that it has legs."""
    return small(mix(*[(lev(mix((paper((n, k), 0.16, 0.8), 0), (knock((n, k), 900 + 130 * k, 0.6, 0.02, 'wood', 0.2), 0.10, 0.12)), -27), 0.17 * k) for k in range(4)], (lev(pipe(line(0.2, (0, hz('E5')), (0.2, hz('B5'))), 0.2, 0.4, 0.02, 0.06, 0, n), -30), 0.72), *[(lev(bell(hz(q), 0.9, 'kalimba', 0.7, 0.8, name=(n, q)), -27), 0.86 + 0.09 * k) for k, q in enumerate((('G5', 'C6'), ('A5', 'E6'), ('E5', 'B5'))[i])], (lev(titter(n, i), -28), 1.05)), 0.35)
@sound('bed_friend_wet', 2, THING - 1, fade=0.5)
def _(n, i): return small(mix((lev(splash(n, 0.5, 0.1), -26), 0), (lev(squelch(n, 0.5, 420), -28), 0.05), (lev(paper(n, 0.8, 0.1), -28), 0.1), (lev(kid(n, 1, 'small', 0.62, 1.6, 0.0, 'ˈoʊ ˈoʊ.') * 1.0, -29), 0.12), *[(lev(drop((n, k), 900 - 90 * k, 0.07, 0.5), -31 - k), 0.55 + 0.13 * k) for k in range(5)]), 0.35)
@sound('bed_friend_hurt', 3, SMALL + 2)
def _(n, i): return small(mix((lev(paper(n, 0.18, 1.0), -25), 0), (lev(tear(n, 0.10, 0.2), -31), 0.02), (lev(kid(n, 1, 'small', 0.60 + 0.02 * i, 0.7, 0.0, ('ˈaʊ!', 'ˈoʊ!', 'ˈiː!')[i]), -26), 0.02)), 0.3)
@sound('bed_friend_gone', 2, THING - 1, fade=0.4)
def _(n, i): return small(mix((lev(kid(n, 1, 'small', 0.62, 1.4, 0.0, ('ˈoʊʌ.', 'ˈɑːʊ.')[i]), -28), 0), *[(lev(paper((n, k), 0.24, 0.8 - 0.15 * k), -27 - 2 * k), 0.12 + 0.2 * k) for k in range(4)], (lev(whoosh(n, 0.9, 500, 200, 0.3, 0.9), -32), 0.3)), 0.35)
@sound('bed_friend_step', 6, STEP)
def _(n, i): return small(mix((lev(paper(n, 0.09, 0.4), -31), 0), (lev(knock(n, 480 + 40 * i, 0.35, 0.025, 'wood', 0.4), -35), 0.01)), 0.25)

# ------------------------------------------------------------------------------------------------------------------ what gets up in the dark: each is to be known by its voice

def snuffle(name, k=2, f=1900.0):
    """Somebody with fluff in the nose."""
    r = seed((name, 'snuffle')); return mix(*[(paint_((name, j), 0.12, ((0, 0), (0.07, 1), (0.12, 0)), (((0, f * 0.8), (0.12, f * float(r.uniform(1.05, 1.3)))), 0.4, 1.0), (f * 2.3, 0.4, 0.4), (420, 0.6, 0.3)), 0.155 * j * float(r.uniform(0.9, 1.15)), 1.0 - 0.2 * j) for j in range(k)])
@sound('bed_dust_idle', 5, SMALL - 1)
def _(n, i):
    """A clod of dust sniffs about; it has a cold, and always had."""
    return small(mix((lev(snuffle(n, 2 + i % 2, 1700 + 140 * i), -29), 0), (lev(fluff(n, 0.3, 260), -33), 0.1), (lev(kid(n, 2, 'small', 0.66, 0.9, 0.7, ('mˈʌ mə.', 'nˈʌ.', 'mˈɪ nɪ.', 'mˈm.', 'nˈɪ mɪ.')[i]), -29), 0.34)), 0.35)
@sound('bed_dust_hop', 6, SMALL - 2)
def _(n, i): return small(mix((lev(fluff(n, 0.19, (270, 240, 310, 255, 290, 230)[i]), -28), 0), (lev(thud(n, 132, 0.08), -32), 0.005), (lev(crumbs(n, 4, 0.12, 1500, 4000, 0.003), -42), 0.03)), 0.25)
@sound('bed_dust_hurt', 4, THING - 2)
def _(n, i):
    """It sneezes, and that costs it some of itself."""
    x = kid(n, 1, 'small', (0.80, 0.85, 0.77, 0.83)[i], (0.64, 0.60, 0.70, 0.66)[i], 0.0, ('ˈʌptʃoʊ!', 'ˈʌptʃoʊ!', 'hˈɛptʃuː!', 'hˈɛptʃuː!')[i])
    return small(mix((lev(breath(n, 0.16, 'in', 1500, 0.8), -32), 0), (lev(add(x, whispered(x) * 1.3), -23), 0.10), (lev(paint_(n, 0.26, ((0, 1), (0.05, 0.9), (0.26, 0)), (3860, 0.8, 1.0), (700, 0.8, 0.6)), -27), 0.10 + min(0.24, len(x) / SR * 0.5)), (lev(fluff(n, 0.24, 330), -29), 0.12)), 0.3)
@sound('bed_dust_gone', 2, THING - 1, fade=0.4)
def _(n, i): return small(mix((lev(puff(n, 0.5, 360, 0.6), -23), 0), (lev(sand(n, 0.9, 0.05, 0.7), -29), 0.05), (lev(kid(n, 1, 'small', 0.66, 1.7, 0.2, ('ˈɑːʊʌ.', 'ˈoʊʌ.')[i]), -29), 0.06), (lev(breath(n, 0.9, 'out', 1100), -33), 0.4)), 0.35)
@sound('bed_dust_merge', 3, SMALL + 2, fade=0.2)
def _(n, i): return small(mix((lev(reverse(fluff(n, 0.25, 260)), -27), 0), (lev(drop(n, 150, 0.16, 1.2), -25), 0.20), (lev(fluff((n, 2), 0.35, 170), -25), 0.24), (lev(kid(n, 1, 'sleepy', 0.95 + 0.06 * i, 0.9, 0.6, 'mˈoʊm.'), -28), 0.34)), 0.35)
def woolly(x, cut=1500): return eq(lp(x, cut, 1), ('peak', 300, 4, 0.9))                 # a voice that comes through wool
def whine(name, d, *path): return throat(cords(line(d, *path) * (1 + 0.025 * np.sin(TAU * 7.3 * T(d))), d, 0.03, 0.12, 0.05, 0.5, name), [(0, 'm'), (d * 0.3, 'u'), (d * 0.75, 'o'), (d, 'm')], 0.95) * line(d, (0, 0), (d * 0.15, 1), (d * 0.7, 0.9), (d, 0))
@sound('bed_sock_idle', 5, SMALL)
def _(n, i):
    """A snake of lost socks. It would hiss, but it is wool."""
    d = 0.95 + 0.1 * (i % 3); h = cloth(n, d, 0.35, d * 0.5) * (0.55 + 0.45 * np.sin(TAU * (9 + i) * T(d))); return small(mix((lev(h, -27), 0), (lev(woolly(babble(n, 2, 'sleepy', 'he', 1.05, 1.1, 0.5, 0.75, ('mˈʊm mʊ.', 'ˈoʊm.', 'mˈɔ mʊm.', 'hˈʊm.', 'mˈʊʊ.')[i]), 700), -29), 0.15)), 0.3)
@sound('bed_sock_slide', 5, SMALL - 1, fade=0.15)
def _(n, i): d = 0.82; return small(mix((lev(cloth(n, d, 0.95, d * 0.4) * (0.4 + 0.6 * np.abs(np.sin(TAU * (2.4 + 0.3 * i) * T(d)))), -27), 0), (lev(fluff(n, 0.4, 170), -31), 0.2 + 0.05 * i)), 0.25)
@sound('bed_sock_bite', 4, THING)
def _(n, i): return small(mix((lev(whoosh(n, 0.16, 500, 1900, 0.8, 0.7), -26), 0), (lev(cloth(n, 0.14, 0.25, 0.01), -22), 0.12), (lev(burst(n, (190, 0.8, 0.10, 1.0), (640, 0.9, 0.05, 0.6)), -23), 0.125), (lev(woolly(babble(n, 1, 'harsh', 'he', 1.05, 0.6, ipa=('hˈʌm!', 'ɡˈʌm!', 'hˈoʊm!', 'ˈʌm!')[i]), 1100), -26), 0.10)), 0.3)
@sound('bed_sock_no', 3, SMALL + 1, fade=0.2)
def _(n, i): d = 0.8 + 0.1 * i; return small(mix((lev(woolly(whine(n, d, (0, 330 + 20 * i), (d * 0.3, 430), (d, 270)), 1700), -26), 0), (lev(cloth(n, 0.6, 0.9), -32), 0.1)), 0.35)
@sound('bed_sock_sleep', 2, THING - 1, fade=0.8)
def _(n, i):
    """The other one of the pair. It is not lost any more, and yawns."""
    d = 1.6; y = whine(n, d, (0, 230), (0.55, 390 - 20 * i), (1.0, 330), (d, 170)); return small(mix((lev(breath(n, 0.6, 'in', 600), -31), 0), (lev(woolly(y, 1500), -25), 0.35), (lev(cloth(n, 0.9, 0.95), -29), 1.0), *[(lev(bell(hz(q), 1.6, 'musicbox', 1.4, 0.7, name=(n, q)), -28 - k), 1.75 + 0.42 * k) for k, q in enumerate(('E5', 'D5', 'C5'))]), 0.35)
@sound('bed_sock_hurt', 4, THING - 1)
def _(n, i): return small(mix((lev(woolly(whine(n, 0.34, (0, 520 + 30 * i), (0.08, 640), (0.34, 360)), 1900), -23), 0), (lev(cloth(n, 0.2, 0.6, 0.02), -26), 0), (lev(fluff(n, 0.15, 220), -29), 0)), 0.3)
@sound('bed_sock_gone', 2, THING - 1, fade=0.5)
def _(n, i): return small(mix((lev(woolly(whine(n, 1.0, (0, 420), (0.2, 480), (1.0, 190)), 1500), -26), 0), (lev(tear(n, 1.0, 0.1), -30), 0.1), *[(lev(pluck(hz(q), 0.4, 0.4, 0.25, (n, q)), -33), 0.2 + 0.16 * k) for k, q in enumerate(('E4', 'C4', 'A3', 'F3'))], (lev(cloth(n, 0.8, 0.95), -26), 0.8)), 0.35)
@sound('bed_broken_idle', 4, SMALL)
def _(n, i):
    """The key is gone, and something in it still turns, and catches."""
    return small(mix((lev(ratchet(n, 3 + i % 2, 0.13, 760 + 60 * i, 0.0, 0.8), -29), 0), (lev(spring(n, 170 + 24 * i, 150, 0.7, 9, 0.5), -29), 0.14), (lev(creak(n, 0.4, 34, 58, ((1100, 13), (2300, 14), (3900, 12)), 0.4), -35), 0.3)), 0.35)
@sound('bed_broken_step', 6, SMALL)
def _(n, i): f = (690, 760, 640, 720, 800, 660)[i]; return small(mix((lev(tin(n, f, 0.10, 0.8, 0.7), -26), 0), (lev(knock(n, 170, 0.4, 0.10, 'wood', 1.0), -28), 0), (lev(spring(n, 300 + 20 * i, 250, 0.32, 21, 0.4), -34), 0.09), *([(lev(paint_(n, 0.16, ((0, 0), (0.05, 1), (0.16, 0)), (1200, 0.6, 1.0)), -34), 0.14)] if i % 2 else [])), 0.3)
@sound('bed_broken_stab', 3, THING + 1)
def _(n, i): return small(mix((lev(whoosh(n, 0.16, 900, 3200, 0.75, 0.35, 0.4), -26), 0), (lev(tin(n, 1580 + 90 * i, 0.17, 1.0, 0.4), -22), 0.12), (lev(burst(n, (240, 0.8, 0.07, 1.0), (1100, 0.9, 0.03, 0.6)), -25), 0.12), (lev(spring(n, 420, 380, 0.3, 26, 0.3), -34), 0.13)), 0.3)
@sound('bed_broken_hurt', 3, THING)
def _(n, i): return small(mix((lev(tin(n, 560 + 50 * i, 0.2, 0.9, 0.7), -22), 0), (lev(spring(n, 260, 420, 0.45, 13, 0.6), -28), 0.03), (lev(ratchet(n, 3, 0.05, 1300), -32), 0.1)), 0.35)
@sound('bed_broken_falls', 2, THING + 2, fade=0.4)
def _(n, i):
    """The spring has it, and lets it go."""
    r = seed(n); t = np.cumsum(np.r_[0.12, r.uniform(0.06, 0.16, 9)]); return small(mix((lev(spring(n, 160, 760, 0.6, 11, 0.7), -25), 0), *[(lev(tin((n, k), float(r.uniform(560, 1500)), 0.15, 0.7, 0.5), -23 - k), float(q)) for k, q in enumerate(t)], (lev(spring((n, 2), 640, 380, 0.7, 15, 0.6), -31), 0.75), (lev(ratchet(n, 6, 0.09, 1500, -0.3), -33), 0.9)), 0.35)
@sound('bed_branch_scratch', 5, THING - 2, fade=0.4)
def _(n, i):
    """Twigs on a pane, and then not on the pane."""
    r = seed(n); p = []; t = 0.05
    for k in range(4 + i % 3): d = float(r.uniform(0.22, 0.42)); f = float(r.uniform(1900, 3000)); p.append((lev(creak((n, k), d, float(r.uniform(80, 150)), float(r.uniform(50, 90)), ((f, 16), (f * 1.62, 16), (f * 2.4, 13), (620, 6)), 0.35), -27 - float(r.uniform(0, 4))), t)); t += d * float(r.uniform(0.5, 1.1))
    return room(mix(*p, *[(lev(knock((n, 'k', k), 900 + 200 * k, 0.8, 0.03, 'glass' if k % 2 else 'wood', 0.2), -30), 0.02 + 0.5 * k) for k in range(2 + i % 2)], (lev(whoosh(n, t, 200, 420, 0.5, 1.0), -33), 0)), 0.25)
@sound('bed_branch_grab', 2, CALL - 1, fade=0.4)
def _(n, i): return room(mix((lev(reverse(whoosh(n, 0.6, 180, 900, 0.15, 1.0)), -23), 0), *[(lev(creak((n, k), 0.24, 60 + 14 * k, 110 + 20 * k, ((520 + 90 * k, 9), (1300 + 160 * k, 10), (2700, 10)), 0.3), -26), 0.36 + 0.055 * k) for k in range(5)], (lev(burst(n, (70, 0.7, 0.35, 1.0), (300, 0.9, 0.10, 0.5)), -20), 0.60), (lev(whispered(babble(n, 2, 'sly', 'he', 1.35, 1.2)), -31), 0.6)), 0.3)
@sound('bed_branch_burns', 3, THING - 1, fade=0.4)
def _(n, i): return room(mix((lev(paint(0.95, lambda t, f: (hum(f, 3900 - 1300 * t, 0.7) + 0.5 * hum(f, 1200, 0.8)) * np.interp(t, [0, 0.03, 0.3, 0.95], [0, 1, 0.5, 0]), n, 512) * (0.5 + 0.5 * wander(0.95, 0.02, n)), -26), 0), (lev(leaves(n, 0.7, 0.8), -29), 0.05), *[(lev(creak((n, k), 0.2, 130 - 20 * k, 60, ((1500, 11), (3100, 12)), 0.4), -31 - k), 0.12 * k) for k in range(4)], (lev(whoosh(n, 0.8, 700, 200, 0.2, 0.9), -30), 0)), 0.22)

# ------------------------------------------------------------------------------------------------------------------ the air of it, and what is heard behind the wall

RING = dict(loop=S, q=1)
def wall(x, cut=480): return lp(x, cut, 2) + lp(x, cut * 3, 1) * 0.05                      # through a door that stands ajar, along a corridor
@sound('air_bed_evening', 1, AIR - 5, **RING)
def _(n, i):
    """A lamp in the corridor, and two who talk low so as not to wake one. No word of it is to be made out, and all of it is well."""
    d = 40 + S; r = seed(n); talk = np.zeros((2, int(SR * d))); t = 0.6; k = 0
    while t < d - 6: x = wall(babble((n, k), int(r.integers(7, 15)), 'soft', ('he', 'she')[k % 2], (1.05, 0.98)[k % 2], 1.05, 0.35)); a = int(SR * t); m = min(len(x), talk.shape[1] - a); pan = 0.62 if k % 2 else 0.70; talk[0, a:a + m] += lev(x, -24)[:m] * (1 - pan) * 1.6; talk[1, a:a + m] += lev(x, -24)[:m] * pan * 1.6; t += len(x) / SR + float(r.uniform(0.3, 2.2)); k += 1
    return mix((lev(still(n, d, (45, -8), (90, 0), (200, -6), (500, -20), (1500, -38), (6000, -58), slow=6.0, sway=0.2), -33), 0), (lev(inside(talk, 'room', 0.35)[:, :int(SR * d)], -31), 0), (lev(hold(hz('A2'), d, n, 'm', 4, 0.04, 20, 0.7), -41), 0), (lev(gale(n, d, 240, 0.3, 0.8, 6.0), -40), 0), d=d)
@sound('air_bed_night', 1, AIR - 5, **RING)
def _(n, i):
    """They have gone to bed. A refrigerator behind three walls, the window, and wood that remembers the day."""
    d = 44 + S; x = T(d); fr = sum(a * np.sin(TAU * 50 * h * x + p) for h, a, p in ((1, 1.0, 0), (2, 0.55, 1), (3, 0.2, 2), (4, 0.12, 0.4), (6, 0.05, 1.1))) * (0.75 + 0.25 * np.sin(TAU * x / 14.667))
    c = strewn(n, d, 0.22, lambda k, r: lp(knock(k, float(r.uniform(320, 900)), 0.4, 0.05, 'wood', 0.3), 1300, 1) * float(r.uniform(0.2, 1.0)))
    return mix((lev(np.stack([fr, fr * 0.8]), -39), 0), (lev(gale(n, d, 170, 0.45, 0.8, 5.5), -31), 0), (lev(gale((n, 2), d, 620, 0.8, 0.4, 4.0, 0.12), -42), 0), (lev(inside(c, 'hall', 0.6)[:, :int(SR * d)], -44), 0), (lev(still(n, d, (40, 0), (80, -3), (170, -14), (500, -34), slow=8.0, sway=0.4), -34), 0), d=d)
@sound('air_bed_fear', 1, AIR - 2, **RING)
def _(n, i):
    """The same night, listened to by somebody who dares not move: the dark is nearer, it has a pulse, and it rubs along the wall."""
    d = 40 + S; x = T(d); beat = (0.5 + 0.5 * np.sin(TAU * x / 1.25)) ** 3; rub = both(lambda s: ring(noise(d, (n, s, 'rub'), 200, 3000), 330 * (1 if s == 'l' else 1.04), 7) * wander(d, 1.4, (n, 'on')) ** 5 * (0.5 + 0.5 * wander(d, 0.03, (n, s, 'g'))))
    br = both(lambda s: sum(fit(np.concatenate([silence(1.4 + 6.6667 * k + (0.02 if s == 'r' else 0)), breath((n, k, s), 2.3, 'in', 380, 1.5), silence(0.25), breath((n, k, s, 2), 2.6, 'out', 330, 1.5)]), len(x)) for k in range(6)))
    return mix((lev(gale(n, d, 120, 0.4, 0.7, 4.0) * (0.55 + 0.45 * beat), -28), 0), (lev(hold(hz('D2'), d, n, 'o', 5, 0.12, 10, 0.7), -34), 0), (lev(hold(hz('Eb3'), d, (n, 2), 'u', 4, 0.16, 13.333, 0.95, 0.4), -41), 0), (lev(br, -36), 0), (lev(inside(rub, 'hall', 0.5)[:, :int(SR * d)], -39), 0), (lev(still(n, d, (36, 0), (60, -2), (120, -16), (400, -44), slow=2.5, sway=0.5), -33), 0), d=d)
@sound('air_bed_blanket', 1, AIR - 6, **RING)
def _(n, i):
    """Under a blanket: one's own breath, one's own warmth, and the rest is on the other side of the wool."""
    d = 32 + S; br = both(lambda s: sum(fit(np.concatenate([silence(0.5 + 4.0 * k), breath((n, k, s), 1.5, 'in', 620, 1.0) * 0.8, silence(0.2), breath((n, k, s, 2), 1.9, 'out', 520, 1.0)]), int(SR * d)) for k in range(9)))
    return mix((lev(lp(br, 900, 1), -35), 0), (lev(still(n, d, (50, -6), (100, 0), (220, -5), (480, -18), (1200, -36), slow=5.0, sway=0.3), -33), 0), (lev(strewn(n, d, 0.35, lambda k, r: cloth(k, float(r.uniform(0.3, 0.8)), 0.95) * float(r.uniform(0.3, 1.0))), -40), 0), (lev(hold(hz('A2'), d, n, 'm', 4, 0.05, 16, 0.6), -40), 0), d=d)
@sound('air_bed_under', 1, AIR - 3, **RING)
def _(n, i):
    """Under the great bed there is a wind that comes from no window, dust that shifts, and above it all the springs."""
    d = 40 + S; g = strewn(n, d, 0.5, lambda k, r: [lambda: sand(k, 0.7, 0.2, 0.7) * 0.5, lambda: fluff(k, 0.35, 200), lambda: spring(k, float(r.uniform(90, 170)), 88, 1.1, 3.5, 0.35) * 0.35, lambda: crumbs(k, 3, 0.4, 500, 1800, 0.005) * 0.6][int(r.integers(0, 4))]() * float(r.uniform(0.2, 1.0)))
    return mix((lev(gale(n, d, 140, 0.6, 0.6, 5.0, 0.08), -28), 0), (lev(gale((n, 2), d, 330, 0.8, 0.45, 3.5), -36), 0), (lev(inside(lp(g, 1600, 1), 'well', 0.6)[:, :int(SR * d)], -39), 0), (lev(hold(hz('C2'), d, n, 'o', 5, 0.14, 20, 0.8), -37), 0), d=d)

@sound('bed_evening_far', 9, SMALL - 1, fade=0.6)
def _(n, i):
    """Behind the door, on the other side of the light: all that grown people do when one has been put to bed."""
    r = seed(n); cup = lambda k, f, l: add(modes(l * 1.6, [(f, 1.0, l), (f * 1.46, 0.6, l * 0.8), (f * 2.34, 0.5, l * 0.6)], 0.0006, (n, k)), tick((n, k), 2500, 9000, 0.002) * 0.4)
    if i == 0: x = mix((cup(0, 2150, 0.16), 0), (cup(1, 1820, 0.24), 0.42), (cup(2, 2420, 0.09), 0.50, 0.6), (knock(n, 420, 0.4, 0.05, 'wood', 0.6), 0.43, 0.5))                                             # a cup and its saucer
    elif i == 1: x = babble(n, 5, 'soft', 'he', 1.05, 0.72, ipa='hˈʌ hʌ hʌ hˈɑː.')                                                                                                                      # he laughs, and is hushed
    elif i == 2: x = mix(*[(mix((foot((n, k), (110, 0.8, 0.11, 1.0), (380, 0.9, 0.06, 0.4), (1900, 0.9, 0.02, 0.1), 0.12, 0.15), 0), (lev(creak((n, k), 0.18, 30, 48, ((320, 9), (760, 9))), -38), 0.05)), 0.56 * k * float(r.uniform(0.96, 1.05)), 1.0 - 0.13 * k) for k in range(6)])   # slippers, going away
    elif i == 3: x = mix((sand(n, 2.2, 0.15, 0.45) * line(2.2, (0, 0), (0.1, 1), (2.0, 0.9), (2.2, 0)), 0, 0.6), (bubbles(n, 2.0, 22, 300, 1100), 0.1, 0.4), (creak(n, 0.2, 60, 90, ((900, 12), (2000, 12))), 2.1, 0.4), (drop(n, 620, 0.08), 2.75, 0.5))  # the tap is let run
    elif i == 4: x = hummed([(hz(q) / 2, b * 0.60) for q, b in (('E5', 1), ('G5', 1), ('E5', 1), ('D5', 2), ('C5', 1), ('A4', 1), ('C5', 1), ('D5', 1), ('E5', 2.6))], 'she', n, 0.04)                    # she hums it over the washing-up
    elif i == 5: x = hp(lp(mix((crowd(n, 3.4, 5), 0, 1.0), (chord(('F4', 'A4', 'C5'), 1.6, 'a', 3, 0.1, 0.8, n), 1.5, 0.5), (babble(n, 9, 'trade', 'he', 0.92, 0.95), 0.2, 0.6)), 2300, 1), 260)                              # the television, turned down
    elif i == 6: x = mix((plate(n, 520, 0.3, 0.12), 0), (creak(n, 0.3, 40, 60, ((340, 9), (800, 9))), 0.05, 0.3), *[(cup(k, float(r.uniform(1500, 2600)), 0.07), 0.25 + 0.06 * k, 0.4) for k in range(5)], (burst(n, (120, 0.7, 0.15, 1.0), (420, 0.9, 0.07, 0.5)), 1.5, 0.9))   # the refrigerator, and the bottles in its door
    elif i == 7: x = mix(*[(paper((n, k), 0.4, 0.5), 1.4 * k, 1.0) for k in range(2)], (babble(n, 3, 'soft', 'she', 1.0, 1.1), 0.7, 0.35))                                                                # a page of the newspaper
    else: x = mix((creak(n, 0.5, 60, 95, ((230, 7), (520, 8), (1100, 8)), 0.35), 0), (knock(n, 230, 0.4, 0.08, 'wood', 0.8), 0.6, 0.7), (breath(n, 1.0, 'out', 620), 0.7, 0.3))                            # somebody sits down at last
    return inside(wall(x, 760) * 1.0, 'far' if i in (2, 3) else 'room', 0.5)
@sound('bed_night_far', 10, SMALL - 1, fade=0.7)
def _(n, i):
    """And when they sleep as well, the house goes on by itself."""
    r = seed(n)
    if i == 0: d = 2.2; q = T(d); x = mix((sum(np.sin(TAU * 50 * h * q) * a for h, a in ((1, 1.0), (2, 0.7), (3, 0.4), (5, 0.2))) * line(d, (0, 0), (0.3, 1), (1.7, 1), (d, 0)), 0, 0.5), *[(tin((n, k), 300 + 30 * k, 0.12, 0.3, 0.9), 1.75 + 0.09 * k, 0.5 - 0.1 * k) for k in range(4)])   # the refrigerator shudders, and stops
    elif i == 1: x = mix(*[(bell(float(r.uniform(300, 340)), 0.7, 'anvil', 0.4, 0.6, name=(n, k)), t, 1.0 - 0.15 * k) for k, t in enumerate((0, 0.31, 0.62, 1.4))])                                        # the pipes
    elif i == 2: x = mix(*[(add(drop((n, k), 820 - 30 * k, 0.09, 0.5), ring(tick((n, k), 600, 5000, 0.003), 1500, 9) * 0.6), 1.15 * k) for k in range(4)])                                                # a tap that nobody shut
    elif i == 3: x = mix(*[(bark((n, k), 540 + 20 * (k % 2)), t) for k, t in enumerate((0, 0.38, 1.5, 1.92))])                                                                                               # a dog, streets away
    elif i == 4: x = wind(n, 3.6, 760, 0.8, 0.22, 0.8, 0.8) * swell(3.6, 1.2, 1.4)                                                                                                                         # the window frame
    elif i == 5: x = mix((knock(n, 260, 0.6, 0.16, 'wood', 1.0), 0), (tower(n, 0.7, 14, 22, 0.8), 0.05, 0.5), (knock((n, 2), 340, 0.5, 0.1, 'wood', 0.6), 1.3, 0.4))                                    # the wood lets go of the day
    elif i == 6: x = mix((plate(n, 1250, 0.5, 0.3), 0), *[(plate((n, k), 1500 + 90 * k, 0.3, 0.2), 0.12 + 0.17 * k, 0.6 - 0.12 * k) for k in range(4)], (cloth(n, 0.6, 0.9), 0.05, 0.8))                  # a hanger, in the wardrobe
    elif i == 7: x = mix((add(*[pipe(hz(q), 2.4, 0.3, 0.4, 0.8, 0.002, (n, q)) for q in ('D4', 'F4', 'Ab4')]), 0, 0.5), (sum(burst((n, k), (90, 0.8, 0.12, 1.0)) for k in range(1)), 2.6, 0.3))              # a night train
    elif i == 8: x = mix(*[(spring((n, k), 180 - 14 * k, 150, 0.8, 5, 0.5), 0.2 * k, 0.8 - 0.15 * k) for k in range(4)], (breath(n, 1.4, 'out', 480, 1.2), 0.9, 0.5))                                       # somebody turns over in the next room
    else: x = mix(*[(foot((n, k), (150, 0.7, 0.05, 1.0), (520, 0.9, 0.03, 0.4)), 0.105 * k * float(r.uniform(0.9, 1.1)), 1.0 - 0.06 * k) for k in range(9)])                                               # a cat, overhead, in a hurry
    return inside(lp(x, (420, 1100, 1900, 1200, 1500, 900, 2100, 900, 800, 700)[i], 1), 'far', 0.75)

# ------------------------------------------------------------------------------------------------------------------ music

def toy(f, s, v, n): return add(bell(f, 1.5, 'celesta', 0.9, 1.0, 0.0022, 0.0012, n), knock((n, 'h'), 900, 0.6, 0.02, 'wood', 0.1) * 0.05) * (0.4 + 0.6 * v)       # a piano with eight keys: rods of steel, hammers of wood
@sound('mus_bed_evening', 1, TUNE - 1, **SONG)
def _(n, i):
    """Five More Minutes. A toy piano on the carpet, and in the next room a real one that plays along without knowing it."""
    p = Page(n, 74, 0.04, 0.02).ease(12, 24, 36, 48, 60, 72); C, F, G, a, d, e = 'C3:1:.5 G3:1:.4 E4:1:.4', 'F2:1:.5 C3:1:.4 A3:1:.4', 'G2:1:.5 D3:1:.4 B3:1:.4', 'A2:1:.5 E3:1:.4 C4:1:.4', 'D3:1:.5 A3:1:.4 F4:1:.4', 'E3:1:.5 B3:1:.4 G3:1:.4'
    p.play('far', far_pno, ' '.join((C, a, F, G, C, a, d, G, a, e, F, C, d, a, F, G, C, a, F, G, C, F, C, C)), 0, spreadn=0.3)
    p.play('toy', toy, '-:6 E5:1 G5:1 E5:1 D5:2 C5:1 E5:1 D5:1 C5:1 D5:3', 6, 12, pan=0.2).play('toy', toy, 'A5:1:.8 G5:1:.7 E5:1:.8 G5:3:.7 A5:1:.8 C6:1:.8 A5:1:.7 G5:3:.7 F5:1:.8 E5:1:.7 D5:1:.8 E5:1:.7 C5:2:.7 A4:1:.7 C5:1:.7 D5:1:.8 B4:3:.7', 24, 12, pan=0.2)
    p.play('toy', toy, 'E5:1 G5:1 E5:1 D5:2 C5:1 A4:1 C5:1 D5:1 E5:3 E5:1 G5:1 A5:1 G5:2 E5:1 D5:1:.8 C5:1:.7 D5:1:.7 C5:3:.8', 48, 12, pan=0.2).play('hum', sing('u', 0.5, 1.2, 4, 0.10), 'E4:3 D4:2 C4:1 A3:3 E4:3 E4:3 G4:2 E4:1 D4:3 C4:3', 48, g=0.8, pan=-0.25).play('kal', kal, '- - - G4+B4:3:.5 - - - G4+C5:3:.5 - - - A4+C5:3:.5', 24, pan=-0.35)
    return p.done(dict(far=(-23, 'room', 0.5), toy=(-22, 'room', 0.4), hum=(-28, 'hall', 0.5), kal=(-29, 'room', 0.4)), 73, 5.0, 0.9)
@sound('mus_bed_dark', 1, TUNE - 3, **SONG)
def _(n, i):
    """Do Not Put Your Foot Out. Very little, a long way apart: a note under the bed, a note at the window."""
    p = Page(n, 44, 0.07, 0.03); p.play('deep', bow(0.3, 2.8, 3.2, 4), 'D2+A2:8 D2+Bb2:8 C2+G2:8 D2+A2:8 Bb1+F2:8 A1+E2:8 D2+A2:8', 0, spreadn=0.4).play('hit', far_pno, 'D2:8:.9 -:8 C2:8:.8 -:8 Bb1:6:.9 -:2 A1:7:.8 -:1 D2:7:.7', 1)
    p.play('box', box, '-:5 E5:2:.7 G5:2:.6 E5:2:.6 D5:3:.6', 6, 12, 0.8, 0.45).play('box', box, 'A5:2:.6 Eb5:3:.5 -:6 E5:2:.6 F5:2:.5', 32, 0, 0.8, 0.45).play('glass', gls, 'A4:6:.6 Bb4:6:.5 G4:6:.6 A4:6:.5 F4:6:.6 E4:8:.5', 12, pan=-0.4).play('back', back, 'D6:7:.6 Bb5:9:.5 A5:9:.6 Eb6:9:.5', 14, ends=True, pan=-0.2)
    for k, t in enumerate((9, 23, 37, 49)): p.put('house', inside(lp(tower((n, k), 1.2, 9 + 3 * k, 20, 0.8, 0.4), 900, 1), 'far', 0.7), p.sec(t), 1.0, (0.6, -0.6)[k % 2])
    return p.done(dict(deep=(-24, 'hall', 0.5), hit=(-23, 'hall', 0.5), box=(-29, 'far', 0.6), glass=(-29, 'hall', 0.6), back=(-33, 'far', 0.6), house=(-35, 'far', 0.2)), 57, 6.0, 1.3)
