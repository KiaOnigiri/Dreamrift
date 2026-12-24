"""Those who live in dreams and on the plane and mean no harm, or not much of it: moths, the Drowser, those who do not sleep, the Sandman, whales, the lost."""
from .foley import *
from .speech import *
from .made import *
from .kit import _saw

L = lambda *n: [hz(x) for x in n]                                                       # notes by name

def wings(name, d, rate=28, f=2200, soft=0.5, fall=0.0):
    """Beat after beat of something very light."""
    r = seed((name, 'wings')); t = 0.0; p = []
    while t < d - 0.03:
        u = t / d; q = 0.6 / rate; k = float(f * r.uniform(0.85, 1.2)); a = math.sin(math.pi * min(1, u * 1.05)) ** 0.7 * r.uniform(0.6, 1.0)
        p.append((paint(q + 0.012, lambda x, y, k=k, q=q: (hum(y, k, 0.7) + 0.35 * hum(y, k * 0.3, 0.6)) * np.sin(math.pi * np.clip(x / q, 0, 1)) ** 1.5, (name, round(t, 4)), 256) * 4, t, a)); t += (1.0 + fall * u) / rate * r.uniform(0.9, 1.1)
    return mix(*p, d=d)

def dust(name, notes, d=1.4, gain=0.12, t60=0.7, body='celesta', gap=0.07, late=0.0):
    """A few grains of light: very small notes."""
    r = seed((name, 'dust')); return mix(*[(bell(f, t60 * 1.3, body, t60 * r.uniform(0.7, 1.1), 0.7, 0.002, 0.002, (name, i)), late + i * gap * r.uniform(0.7, 1.4), gain * r.uniform(0.6, 1.0)) for i, f in enumerate(notes)], d=d)

def foot(name, soft=(120, 0.8, 0.11, 1.0), hard=(620, 0.8, 0.05, 0.35), edge=(2600, 0.9, 0.02, 0.10), drag=0.0, cloth_=0.0, gap=0.07):
    """One step of a creature: weight, sole, edge; what it drags; what it wears."""
    r = seed((name, 'foot')); k = r.uniform(0.88, 1.12); hit = lambda n, g: burst((name, n), *[(h * k, w, l * r.uniform(0.85, 1.2), a) for h, w, l, a in (soft, hard, edge)]) * g; p = [(hit('h', 1.0), 0), (hit('t', 0.45), gap * r.uniform(0.8, 1.2))]
    if drag: p.append((sand((name, 'drag'), 0.22, 0.08, 0.2), 0.02, drag))
    if cloth_: p.append((cloth((name, 'cl'), 0.26, 0.6), 0.0, cloth_))
    return inside(mix(*p), 'close', 0.3)

# ------------------------------------------------------------------------------------------------------------------ the dream moth

@sound('moth_flutter', 4, TINY)
def _(n, i): return inside(add(wings(n, 0.5 + 0.09 * i, 26 + 3 * i, 2100), dust(n, L('E7', 'A7'), 0.9, 0.03)), 'close', 0.4)
@sound('moth_hurt', 2, SMALL)
def _(n, i):
    x = T(0.12); return inside(mix((np.sin(TAU * np.cumsum(line(x, (0, 3300 + 400 * i), (0.12, 2000))) / SR) * swell(0.12, 0.008, 0.09) * 0.35, 0), (wings(n, 0.32, 44, 2600), 0.02, 0.9), (puff(n, 0.16, 1500, 0.8), 0, 0.3)), 'close', 0.5)
@sound('moth_death', 1, SMALL)
def _(n, i): return inside(mix((wings(n, 0.9, 34, 2300, fall=2.2), 0), (dust(n, L('A6', 'E6', 'C6', 'A5'), 2.0, 0.22, 0.9, gap=0.16), 0.25)), 'dream', 0.35)

# ------------------------------------------------------------------------------------------------------------------ the Drowser: a cloud that sleeps

def snore(name, d=1.0, f=62, size=1.0, wet=0.5):
    """Breath drawn in over a loose palate."""
    x = T(d); e = line(d, (0, 0), (d * 0.7, 1), (d * 0.92, 0.7), (d, 0), curve=1.4); fl = 0.5 + 0.5 * np.sin(TAU * np.cumsum(f * 0.45 * (1 + 0.10 * wander(d, 0.1, (name, 'fl'), -1, 1))) / SR); y = noise(d, (name, 'air'), 120, 5000, 0.4)
    return throat(y * (0.25 + 0.9 * fl ** 2.5), [(0, 'u'), (d * 0.6, 'o'), (d, 'u')], size) * e * 1.6 + breath((name, 'b'), d, 'in', 950, size) * 0.12

@sound('drowser_ambient', 5, VOICE - 3)
def _(n, i):
    if i < 2: return inside(mix((snore(n, 0.9 + 0.2 * i, 58 + 8 * i, 0.9), 0), (breath(n, 1.1, 'out', 620), 1.05 + 0.2 * i, 0.16), (babble(n, 1, 'sleepy', 'she', 0.92, 1.5, shut=0.8, ipa='mˈʊm.'), 1.15 + 0.2 * i, 0.5)), 'room', 0.25)
    if i == 2: return inside(mix((babble(n, 4, 'sleepy', 'she', 0.9, 1.35, shut=0.6), 0.1), (puff(n, 0.5, 380, 0.3, 0.1), 0, 0.12)), 'room', 0.3)
    if i == 3: return inside(mix((breath(n, 1.0, 'in', 800), 0, 0.14), (babble(n, 1, 'sleepy', 'she', 0.95, 2.0, shut=0.45, ipa='hˈɑːʊ.'), 0.8, 0.9), (drop(n, 700, 0.05), 2.0, 0.12), (drop((n, 2), 620, 0.05), 2.13, 0.10)), 'room', 0.3)
    return inside(mix((snore(n, 1.3, 50, 1.0), 0), (breath(n, 0.7, 'out', 1500), 1.35, 0.10), (dust(n, L('E5', 'A5'), 1.4, 0.10, 1.1), 1.4)), 'dream', 0.25)
@sound('drowser_hurt', 3, HURT - 2)
def _(n, i): return inside(mix((babble(n, 1, 'soft', 'she', (0.86, 0.80, 0.9)[i], 0.8, ipa=('hˈʌm!', 'ˈoʊ!', 'mˈɪh!')[i]), 0.0, 1.0), (puff(n, 0.32, 520, 0.5), 0, 0.35)), 'room', 0.2)
@sound('drowser_death', 1, HURT - 2)
def _(n, i): return inside(mix((breath(n, 0.8, 'in', 700), 0, 0.2), (babble(n, 1, 'sleepy', 'she', 1.05, 2.6, shut=0.3, ipa='hˈɑːɔːʊm.'), 0.6, 1.0), (puff(n, 1.2, 420, 0.5, 0.5), 1.1, 0.25), (dust(n, L('A5', 'E5', 'C5', 'A4'), 2.4, 0.12, 1.3, gap=0.22), 1.4)), 'dream', 0.35)
@sound('drowser_sand', 2, THING - 2)
def _(n, i): return inside(mix((whoosh(n, 0.42, 380, 1300, 0.55), 0, 0.5), (sand(n, 0.75, 0.18), 0.12, 0.42)), 'close', 0.3)

# ------------------------------------------------------------------------------------------------------------------ those who do not sleep

@sound('sleepless_ambient', 5, VOICE)
def _(n, i):
    x = babble(n, 6 + i, 'harsh', 'he', (1.02, 1.12, 0.96, 1.08, 1.0)[i], 0.72, 0.2); y = add(whispered(x) * 1.6, lp(x, 2600) * 0.32); return inside(mix((y, 0.05), (creak(n, 0.35, 60, 95), 0.0 if i % 2 else 0.9, 0.16), (cloth(n, 0.5, 0.6), 0, 0.10)), 'room', 0.3)
@sound('sleepless_hurt', 3, HURT)
def _(n, i): x = babble(n, 1, 'harsh', 'he', (1.05, 0.98, 1.12)[i], 0.6, ipa=('hˈæɹ!', 'kˈɑh!', 'ɹˈʌh!')[i]); return inside(add(warm(x / np.max(np.abs(x)), 2.5), whispered(x) * 1.2, burst(n, (260, 0.8, 0.12, 0.8), (1800, 1.0, 0.05, 0.3)) * 0.4), 'close', 0.4)
@sound('sleepless_death', 1, HURT)
def _(n, i): x = babble(n, 1, 'harsh', 'he', 1.15, 2.2, ipa='hˈɑːɔːh.'); return inside(mix((add(x, whispered(x) * 1.4), 0), (cloth(n, 0.8, 0.7), 0.7, 0.35), (foot(n), 1.25, 0.6), (paint(0.9, lambda t, f: hum(f, 5200, 0.8) * np.exp(-t * 5), (n, 'out')) * 2.5, 1.35, 0.25)), 'room', 0.35)
@sound('sleepless_wake', 1, CALL + 1)
def _(n, i):
    x = babble(n, 1, 'harsh', 'he', 0.92, 0.9, ipa='hˈɛɪ!'); p = [(breath(n, 0.45, 'in', 1900), 0, 0.35), (add(warm(x / np.max(np.abs(x)), 3.0), whispered(x)), 0.42, 0.8), (whoosh(n, 0.5, 500, 2600, 0.3, 0.7), 0.40, 0.35)]
    return inside(mix(*p, *[(bell(f, 0.9, 'anvil', 0.5, 0.8, name=(n, k)), 0.42 + 0.11 * k, 0.20) for k, f in enumerate((880, 932, 880, 1245))]), 'room', 0.35)
@sound('sleepless_step', 5, STEP + 2)
def _(n, i): return foot(n, (130, 0.8, 0.10, 0.8), (700, 0.9, 0.06, 0.45), (3000, 0.9, 0.03, 0.12), 0.10, 0.18)

# ------------------------------------------------------------------------------------------------------------------ a shade

@sound('shade_ambient', 4, VOICE - 2)
def _(n, i):
    d = 1.9 + 0.25 * i; x = whispered(babble(n, 5, 'soft', 'she' if i % 2 else 'he', 1.0 + 0.1 * i, 1.0)); return mix((reverse(inside(fit(x, int(SR * 1.1)), 'far', 0.9))[:int(SR * d)], 0, 0.8), (reverse(breath(n, 1.4, 'out', 640, 1.3)), 0.1, 0.22), (shaped(thud(n, 48, 1.2, 0.2), 0.25, 0.5), d * 0.45, 0.14))
@sound('shade_hurt', 3, HURT - 2)
def _(n, i): return inside(mix((tear(n, 0.26, 0.2), 0, 0.5), (breath(n, 0.45, 'out', 2100), 0.02, 0.32), (thud(n, 90, 0.2), 0, 0.5)), 'far', 0.5)
@sound('shade_death', 2, HURT - 2)
def _(n, i): return inside(mix((breath(n, 1.5, 'out', 1500 - 300 * i), 0, 0.34), (wind(n, 1.6, 900, 0.4, 0.4, 0.3) * line(1.6, (0, 1), (1.6, 0)), 0.05, 0.4), (thud(n, 70, 0.8, 0.9), 0, 0.5), (dust(n, L('B5', 'F#5', 'D5'), 1.8, 0.10, 1.2, gap=0.2), 0.7)), 'far', 0.5)

# ------------------------------------------------------------------------------------------------------------------ the Sandman, and the trader who lost his way

def hat(name, notes=('E6', 'B5'), late=0.0): return dust((name, 'hat'), L(*notes), 1.2 + late, 0.30, 0.55, 'chime', 0.16, late)
def trickle(name, d=1.2): return sand((name, 'sack'), d, d * 0.4, 0.8) * 0.16

@sound('sandman_ambient', 6, VOICE)
def _(n, i):
    if i < 2: return inside(mix((hummed([(hz(q), b) for q, b in ((('E3', 0.42), ('G3', 0.42), ('E3', 0.42), ('D3', 0.8)), (('D3', 0.42), ('C3', 0.42), ('D3', 0.42), ('E3', 0.9)))[i]], 'he', n), 0.1, 1.0), (hat(n), 1.4, 0.5), (trickle(n, 1.6), 0.3)), 'room', 0.35)
    if i == 2: return inside(mix((babble(n, 3, 'soft', 'he', 1.04, 0.95, ipa='hˈʌ hˈʌ hˈʌ hʌ.'), 0.05), (hat(n, ('G6', 'D6')), 0.2, 0.5)), 'room', 0.3)
    return inside(mix((babble(n, 5 + i % 3, 'old', 'he', 1.05, 1.05), 0.05), (hat(n, (('E6', 'A5'), ('G6', 'E6'), ('D6', 'B5'))[i - 3], 0.6 + 0.3 * (i - 3)), 0, 0.4), (trickle(n), 0.5)), 'room', 0.3)
@sound('sandman_yes', 2, VOICE)
def _(n, i): return inside(mix((babble(n, 2, 'old', 'he', 1.02, 0.95, ipa=('m hˈʌm!', 'hˈɑ hɑ, jˈɑː.')[i]), 0), (hat(n, ('E6', 'A6')), 0.25, 0.6)), 'room', 0.3)
@sound('sandman_no', 2, VOICE)
def _(n, i): return inside(mix((babble(n, 2, 'old', 'he', 1.10, 1.1, ipa=('m, ˈm.', 'nˈoʊ noʊ.')[i]), 0), (hat(n, ('B5', 'E5')), 0.3, 0.5)), 'room', 0.3)
@sound('sandman_hurt', 2, HURT)
def _(n, i): return inside(mix((babble(n, 1, 'old', 'he', 1.0, 0.7, ipa=('ˈoʊ!', 'ˈʌf!')[i]), 0), (sand(n, 0.5, 0.02), 0, 0.25), (hat(n, ('F6', 'B5')), 0.02, 0.6)), 'room', 0.25)
@sound('sandman_leave', 1, THING)
def _(n, i): return inside(mix((sand(n, 1.5, 0.12, 0.8), 0, 0.4), (whoosh(n, 1.2, 300, 1700, 0.35), 0, 0.4), (dust(n, L('B5', 'E6', 'G6', 'B6', 'E7'), 2.2, 0.34, 0.8, gap=0.09), 0.1)), 'dream', 0.4)
@sound('sandman_step', 4, STEP + 2)
def _(n, i): return add(foot(n, (120, 0.8, 0.11, 0.8), (520, 0.9, 0.06, 0.3), (3600, 0.9, 0.04, 0.10), 0.16, 0.14), trickle(n, 0.3))
def copper(name, k=5): return scatter((name, 'copper'), k, 0.45, lambda q: bell(float(seed((q, 'f')).uniform(1700, 3600)), 0.3, 'anvil', 0.18, 0.7, name=q) * 0.25, thin=1.0)
@sound('trader_ambient', 4, VOICE)
def _(n, i): return inside(mix((babble(n, 5 + i, 'trade', 'he', 0.98 + 0.05 * i, 0.9), 0.1), (copper(n), 0.0 if i % 2 else 0.8, 0.35)), 'room', 0.3)
@sound('trader_yes', 2, VOICE)
def _(n, i): return inside(mix((babble(n, 1, 'trade', 'he', 0.94, 0.9, ipa=('ˈɑ hˈɑː!', 'dˈʌn!')[i]), 0), (copper(n, 7), 0.15, 0.5)), 'room', 0.3)
@sound('trader_no', 2, VOICE)
def _(n, i): return inside(mix((babble(n, 1, 'trade', 'he', 1.06, 1.1, ipa=('ˈɛː, nˈʌ.', 'mˈɛː.')[i]), 0), (copper(n, 2), 0.3, 0.3)), 'room', 0.3)

# ------------------------------------------------------------------------------------------------------------------ passers-by, sleepwalkers, the one nobody asked in

@sound('passerby_ambient', 4, VOICE - 4)
def _(n, i): x = babble(n, 7, 'soft', 'she' if i % 2 else 'he', 1.0 + 0.04 * i, 1.0); y = inside(lp(x, 1500, 1) * 0.6 + whispered(x) * 0.5, 'far', 1.1); return mix((y, 0.3), (shaped(reverse(y[:int(SR * 0.9)]), 0.5, 0.2), 0.0, 0.35))
@sound('passerby_melt', 2, SMALL)
def _(n, i): return inside(mix((breath(n, 1.3, 'out', 900 + 300 * i), 0, 0.26), (whispered(babble(n, 3, 'soft', 'she' if i else 'he')), 0.05, 0.6), (dust(n, L('B5', 'E6'), 1.6, 0.14, 1.3, gap=0.25), 0.3)), 'far', 0.7)
@sound('sleepwalker_ambient', 5, VOICE - 1)
def _(n, i): return inside(mix((breath(n, 0.9, 'in', 800), 0, 0.10), (babble(n, 4 + i % 3, 'sleepy', 'he', 0.98 + 0.05 * i, 1.35, 0.45, 0.62), 0.7, 1.0), (breath((n, 2), 1.0, 'out', 650), 1.9 + 0.2 * i, 0.10)), 'room', 0.35)
@sound('sleepwalker_hurt', 2, HURT - 1)
def _(n, i): return inside(babble(n, 1, 'sleepy', 'he', 1.0 + 0.08 * i, 0.9, shut=0.2, ipa=('hˈʌ, mˈʌh?', 'ˈʌɹ!')[i]), 'room', 0.3)
@sound('sleepwalker_death', 1, HURT - 1)
def _(n, i): return inside(mix((babble(n, 1, 'sleepy', 'he', 1.05, 2.0, shut=0.3, ipa='hˈɑː, ˈoʊm.'), 0), (cloth(n, 0.7, 0.7), 1.2, 0.35), (foot(n), 1.5, 0.7)), 'room', 0.35)
@sound('sleepwalker_step', 5, STEP + 2)
def _(n, i): return foot(n, (125, 0.8, 0.10, 0.9), (460, 0.9, 0.07, 0.35), (2200, 0.9, 0.03, 0.07), 0.14, 0.12, 0.10)
@sound('uninvited_speak', 5, VOICE - 2)
def _(n, i): x = babble(n, 5 + i % 3, 'sly', 'he', (0.96, 1.04, 0.92, 1.0, 1.08)[i], 0.85); return inside(add(lp(x, 2400, 1) * 0.75, whispered(x) * 0.8), 'close', 0.6)
@sound('uninvited_reach', 2, SMALL)
def _(n, i): return inside(mix((cloth(n, 0.8, 0.5), 0, 0.5), (breath(n, 1.0, 'in', 1300), 0.2, 0.20), (creak(n, 0.6, 40, 62), 0.35, 0.14), (bell(hz('C#3'), 1.6, 'bowl', 1.6, 0.3, 0.004, 0.2, n), 0.5, 0.10)), 'room', 0.35)
@sound('uninvited_flee', 2, THING)
def _(n, i): return inside(mix((babble(n, 1, 'sly', 'he', 0.9, 0.7, ipa=('hˈɪh!', 'tʃˈɛ!')[i]), 0, 0.8), *[(foot((n, k), (150, 0.8, 0.08, 1.0), (900, 0.9, 0.05, 0.4)), 0.16 + 0.10 * k, 0.55 - 0.08 * k) for k in range(5)], (whoosh(n, 0.55, 400, 2400, 0.8), 0.45, 0.45), (thud(n, 80, 0.3), 0.98, 0.5)), 'room', 0.3)
@sound('uninvited_hurt', 2, HURT)
def _(n, i): return inside(add(babble(n, 1, 'sly', 'he', 0.95, 0.7, ipa=('ˈɑh!', 'sˈɪh!')[i]), cloth(n, 0.25) * 0.4), 'close', 0.4)

# ------------------------------------------------------------------------------------------------------------------ small lights and lost dreams

@sound('firefly_chime', 6, TINY - 1)
def _(n, i): f = L('E7', 'A6', 'G6', 'C7', 'D7', 'B6')[i]; return halo(mix((bell(f, 1.0, 'celesta', 0.8, 0.8, 0.0015, 0.004, n), 0, 0.6), (bell(f * 1.5, 0.8, 'celesta', 0.5, 0.6, 0.0015, 0.004, (n, 2)), 0.07 + 0.02 * i, 0.22)), 0.35, 'dream', 1.2)
@sound('firefly_hurt', 2, SMALL - 2)
def _(n, i): return inside(mix((bell(hz('D#7') * (1 - 0.06 * i), 0.3, 'glass', 0.16, 1.2, name=n), 0, 0.6), (wings(n, 0.2, 60, 3600), 0, 0.4)), 'close', 0.4)
@sound('firefly_death', 1, SMALL - 2)
def _(n, i): return halo(dust(n, L('E7', 'C7', 'A6', 'E6'), 1.6, 0.5, 0.7, gap=0.12), 0.4, 'dream', 1.6)
@sound('lost_dream_ambient', 4, TINY + 2)
def _(n, i): a, b = (('G5', 'C#6'), ('E5', 'A#5'), ('A5', 'D#6'), ('F5', 'B5'))[i]; return halo(mix((bell(hz(a), 2.0, 'glass', 1.7, 0.5, 0.003, 0.02, n), 0, 0.5), (bell(hz(b), 1.8, 'glass', 1.6, 0.5, 0.003, 0.02, (n, 2)), 0.5, 0.36), (breath(n, 1.0, 'out', 1500), 0.1, 0.05)), 0.4, 'dream', 2.2)
@sound('lost_dream_follow', 1, SMALL)
def _(n, i): return halo(mix(*[(bell(f, 1.4, 'kalimba', 1.0, 0.7, name=(n, k)), k * 0.15, 0.55) for k, f in enumerate(L('E5', 'A5', 'B5'))]), 0.35, 'dream', 1.6)
@sound('lost_dream_home', 1, THING)
def _(n, i): return halo(mix(*[(pluck(f, 2.6, 0.45, 2.4, (n, k)), k * 0.26, 0.5) for k, f in enumerate(L('C5', 'D5', 'B4', 'A4'))], *[(bell(f * 2, 2.0, 'celesta', 1.5, 0.6, name=(n, k, 'c')), k * 0.26, 0.22) for k, f in enumerate(L('C5', 'D5', 'B4', 'A4'))], (pluck(hz('A2'), 3.0, 0.3, 3.0, (n, 'b')), 0.78, 0.5)), 0.35, 'dream', 2.6)
@sound('shard_ring', 3, TINY + 1)
def _(n, i): d = 2.4; f = L('B5', 'F#6', 'D6')[i]; x = T(d); g = f * (1 + 0.002 * np.sin(TAU * 4.6 * x)); y = (np.sin(TAU * np.cumsum(g) / SR) + 0.25 * np.sin(TAU * np.cumsum(g * 2.004) / SR) + 0.12 * np.sin(TAU * np.cumsum(g * 3.01) / SR)) * swell(d, 0.7, 1.4) * (0.8 + 0.2 * np.sin(TAU * 6.1 * x)); return halo(y * 0.4 + ring(noise(d, (n, 'rub'), 800, 9000), f, 30) * swell(d, 0.5, 1.2) * 0.5, 0.4, 'glass', 1.8)

# ------------------------------------------------------------------------------------------------------------------ whales

def song(name, path, d, bright=0.5, grit=0.0, wet=0.7, place_='deep'):
    """A call that carries across a sky: a very large throat, moving slowly, and the far side of the sky answering."""
    x = T(d); f = np.interp(x, [p[0] for p in path], [p[1] for p in path]); f = np.convolve(f, np.hanning(8820) / np.sum(np.hanning(8820)), 'same') if len(f) > 8820 else f; f = np.maximum(f, 30) * (1 + 0.010 * np.sin(TAU * 3.0 * x + 1) * np.minimum(1, x) + 0.012 * wander(d, 0.5, (name, 'v'), -1, 1))
    v = cords(f, d, 0.006 + 0.03 * grit, 0.03, grit * 0.6, 0.35, name); q = [(0, 'm'), (d * 0.2, 'u'), (d * 0.45, 'o'), (d * 0.7, 'u'), (d, 'm')]; y = throat(v, q, 2.2) * 0.8 + lp(v, 420) * 0.5 + bright * throat(v, [(0, 'i'), (d / 2, 'e'), (d, 'i')], 2.6) * 0.18
    y = y * line(d, (0, 0), (d * 0.18, 1), (d * 0.55, 0.85), (d, 0), curve=1.3) * (0.85 + 0.15 * wander(d, 0.4, (name, 'a'))); e = inside(y, place_, wet); return mix((e, 0), (lp(e, 500, 1), 1.3, 0.28), (lp(e, 300, 1), 2.9, 0.14))
@sound('whale_song', 4, CALL, fade=0.4)
def _(n, i): return song(n, (((0, 92), (1.4, 128), (3.2, 190), (4.6, 150), (6.5, 84)), ((0, 150), (1.2, 110), (2.2, 116), (3.4, 220), (4.3, 214), (5.8, 98)), ((0, 74), (2.2, 82), (3.0, 164), (4.0, 158), (5.0, 122), (7.0, 70)), ((0, 128), (0.9, 196), (1.8, 130), (2.8, 192), (3.6, 246), (5.4, 122)))[i], (6.5, 5.8, 7.0, 5.4)[i])
@sound('whale_breath', 2, CALL - 2, fade=0.2)
def _(n, i): return inside(mix((paint(1.9, lambda t, f: (hum(f, 520, 0.9) + 0.5 * hum(f, 2600, 0.9)) * np.interp(t, [0, 0.08, 0.5, 1.9], [0, 1, 0.45, 0]) ** 1.3, n) * 5, 0), (thud(n, 46, 0.6), 0, 0.7), (paint(1.6, lambda t, f: hum(f, 380, 0.7) * np.interp(t, [0, 1.1, 1.6], [0, 1, 0]) ** 1.5, (n, 'in')) * 3, 2.0, 0.6)), 'sky', 0.35)
@sound('calf_song', 4, VOICE, fade=0.2)
def _(n, i): return song(n, (((0, 260), (0.6, 380), (1.3, 520), (1.8, 410)), ((0, 420), (0.5, 300), (1.0, 470), (1.7, 330)), ((0, 330), (0.9, 350), (1.2, 560), (1.6, 540)), ((0, 500), (0.7, 380), (1.4, 260)))[i], (1.8, 1.7, 1.6, 1.4)[i], 0.7, 0.0, 0.45, 'sky')
@sound('calf_catch', 1, THING)
def _(n, i): return mix((inside(whoosh(n, 0.8, 260, 1500, 0.5), 'sky', 0.25), 0, 0.6), (song(n, ((0, 260), (0.5, 420), (1.1, 560)), 1.1, 0.7, 0, 0.45, 'sky'), 0.35, 0.9))
@sound('withered_song', 3, CALL - 1, fade=0.4)
def _(n, i): return mix((song(n, (((0, 88), (2.0, 120), (2.6, 104), (4.6, 58)), ((0, 64), (1.6, 70), (2.4, 132), (3.0, 96), (5.0, 52)), ((0, 110), (1.0, 84), (3.8, 60)))[i], (4.6, 5.0, 3.8)[i], 0.3, 0.8, 0.8), 0), (inside(creak(n, 1.6, 9, 16, ((180, 8), (420, 9), (900, 8)), 0.5), 'deep', 0.5), 0.9, 0.35))
@sound('garden_pick', 2, SMALL)
def _(n, i): return inside(mix((knock(n, 900, 0.3, 0.03, 'wood', 0.1), 0, 0.5), (leaves(n, 0.4, 0.5), 0.02, 0.5), (song(n, ((0, 88), (0.8, 116)), 1.1, 0.2, 0, 0.4), 0.3, 0.5)), 'close', 0.3)

# ------------------------------------------------------------------------------------------------------------------ the rag guardian, companions

@sound('rag_jingle', 4, SMALL)
def _(n, i): r = seed(n); return inside(mix(*[(bell(hz(('C7', 'E7', 'D7', 'C7')[i]) * r.uniform(0.99, 1.01), 0.4, 'chime', 0.22, 0.9, name=(n, k)), k * 0.075 * r.uniform(0.8, 1.3), 0.5 - 0.1 * k) for k in range(3)], (cloth(n, 0.25), 0, 0.12)), 'close', 0.35)
@sound('rag_purr', 3, SMALL - 1)
def _(n, i):
    """Rags that purr: a slack low rattle, thirty strokes a second, stronger on every breath."""
    d = 2.1; x = T(d); r = 27.6 + 1.2 * i; e = (0.5 + 0.5 * np.sin(TAU * r * x)) ** 3 * (0.55 + 0.45 * np.sin(TAU * x / (0.86 + 0.1 * i) - 1.2)); y = paint(d, lambda t, f: hum(f, 62, 0.68) + 0.4 * hum(f, 185, 0.68) + 0.10 * hum(f, 620, 0.7), n, 256) * e * swell(d, 0.3, 0.5)
    return inside(mix((lev(y, -22), 0), (lev(cloth(n, 0.4, 0.8), -36), 0.1), (lev(bell(hz('C7'), 0.3, 'chime', 0.2, name=n), -38), 1.1)), 'close', 0.3)
@sound('rag_step', 5, STEP)
def _(n, i): return add(inside(add(puff(n, 0.13, 300, 0.2) * 0.5, cloth(n, 0.16, 0.8) * 0.4), 'close', 0.3), bell(hz('C7'), 0.2, 'chime', 0.12, 0.6, name=n) * (0.05 if i % 2 else 0.02))
def bleat(name, d=0.8, f=204, trem=11.2, open_=0.9, soft=0.35):
    """What makes a bleat is not its note but its shiver, and that it goes through the nose: four bright places above a low voice."""
    x = T(d); t = np.sin(TAU * trem * x + 0.4) * line(d, (0, 0.2), (0.2, 1), (d, 1)); g = f * (1 + 0.045 * t) * line(d, (0, 0.92), (0.12, 1.0), (d, 0.95)) * (1 + 0.012 * wander(d, 0.02, (name, 'v'), -1, 1)); s = _saw(np.cumsum(g) / SR, 28) + 0.16 * noise(d, (name, 'air'), 500, 6000)
    y = ring(s, 700 * open_, 3.5) + 0.75 * ring(s, 1430 * open_, 9) + 1.7 * ring(s, 2080, 9) + 1.25 * ring(s, 2800, 9) + 0.12 * lp(s, 400, 1); y = lp(y, 4200, 2) * (1 - soft * 0.5 + soft * 0.5 * t) * line(d, (0, 0), (0.05, 0.8), (0.15, 1), (d * 0.75, 0.75), (d, 0)); return y / np.max(np.abs(y))
@sound('sheep_baa', 4, VOICE - 2)
def _(n, i): d = 0.72 + 0.09 * i; return inside(mix((lev(lp(bleat(n, d, (206, 190, 222, 198)[i], 10.4 + 0.5 * i, 0.88 + 0.04 * i), 3400, 1), -20), 0), (lev(puff(n, 0.5, 420, 0.4, 0.1), -30), 0.02)), 'dream', 0.25)
@sound('sheep_hurt', 2, HURT - 2)
def _(n, i): return inside(mix((lev(lp(bleat(n, 0.42, 268 - 20 * i, 12.5, 0.98, 0.25), 3600, 1), -19), 0), (lev(puff(n, 0.3, 420, 0.4), -28), 0)), 'close', 0.35)
@sound('sheep_shear', 1, THING - 2)
def _(n, i): return inside(mix(*[(tick((n, k), 2600, 10000, 0.004), 0.13 * k, 0.8) for k in range(4)], *[(tick((n, k, 2), 1800, 7000, 0.005), 0.13 * k + 0.05, 0.6) for k in range(4)], *[(puff((n, k), 0.2, 500, 0.4), 0.13 * k + 0.02, 0.18) for k in range(4)]), 'close', 0.4)
@sound('nightmareling_chitter', 4, SMALL)
def _(n, i): r = seed(n); t = np.cumsum(r.uniform(0.028, 0.085, 7 + i)); return inside(mix(*[(knock((n, k), float(r.uniform(1500, 2600)), 0.9, 0.02, 'wood', 0.05), float(q), float(r.uniform(0.3, 0.8))) for k, q in enumerate(t)], (beast(n, 0.7, 150, 0.8, 0.7, 0.3) * swell(0.7, 0.2, 0.3), float(t[-1]) * 0.7, 0.10)), 'close', 0.4)
@sound('companion_fed', 2, SMALL)
def _(n, i): return halo(mix((paper(n, 0.12, 0.8), 0, 0.10), *[(bell(f, 0.9, 'kalimba', 0.7, 0.6, name=(n, k)), 0.12 + 0.13 * k, 0.45) for k, f in enumerate(L('C5', 'E5', 'A5'))], (throat(noise(0.9, n, 60, 1500, 0.5) * (0.5 - 0.5 * np.cos(TAU * 24 * T(0.9))) ** 2, [(0, 'u'), (0.9, 'o')], 0.8) * swell(0.9, 0.3, 0.4), 0.35, 0.6)), 0.25, 'dream', 1.2)
@sound('companion_bound', 1, THING)
def _(n, i): return halo(mix(*[(pluck(f, 2.4, 0.5, 2.2, (n, k)), t, 0.5) for k, (f, t) in enumerate(zip(L('G4', 'C5', 'E5', 'G5', 'C6'), (0, 0.2, 0.4, 0.66, 0.92)))], (bell(hz('C6'), 1.8, 'celesta', 1.4, name=n), 0.94, 0.35), (choir(hz('C4'), 2.4, 'u', 4, 0.5, 1.2, name=n).mean(axis=0), 0.5, 0.35)), 0.35, 'dream', 2.2)
@sound('companion_scatter', 1, THING - 2)
def _(n, i): return inside(mix((puff(n, 0.5, 620, 0.6), 0, 0.6), (dust(n, L('G6', 'E6', 'C6', 'A5', 'F5'), 1.6, 0.4, 0.7, gap=0.055), 0.03), (whoosh(n, 0.6, 1400, 400, 0.2), 0.02, 0.25)), 'dream', 0.4)
@sound('collar_on', 1, SMALL)
def _(n, i): return halo(mix((knock(n, 1500, 0.8, 0.02, 'wood', 0.1), 0, 0.5), (knock((n, 2), 2100, 0.9, 0.02, 'wood', 0.1), 0.09, 0.4), (bell(hz('D6'), 1.8, 'crystal', 1.4, 0.8, name=n), 0.13, 0.35)), 0.3, 'dream', 1.4)

# ------------------------------------------------------------------------------------------------------------------ the First Dreamer

def ancient(name, k, slow=1.15, ipa=None):
    x = babble(name, k, 'old', 'he', 1.30, slow, 0.35, ipa=ipa); return add(x, whispered(x) * 0.7, octave(x, 0.5, name) * 0.35)
@sound('dreamer_speak', 5, VOICE + 1, fade=0.3)
def _(n, i): return inside(mix((breath(n, 1.2, 'in', 620, 1.3), 0, 0.12), (ancient(n, 4 + i % 3), 1.0, 1.0)), 'hall', 0.55)
@sound('dreamer_breath', 2, SMALL - 2, fade=0.2)
def _(n, i): return inside(mix((breath(n, 2.0, 'in', 480, 1.3), 0, 0.5), (breath((n, 2), 2.4, 'out', 420, 1.3), 2.3, 0.5)), 'hall', 0.4)
@sound('first_gift', 1, THING, fade=0.5)
def _(n, i): return halo(mix(*[(bell(hz(q), 2.6, 'celesta', 2.0, 0.7, name=(n, k)), 0.15 + t, 0.5) for k, (q, t) in enumerate((('E5', 0), ('G5', 0.45), ('A5', 0.9), ('G5', 1.5), ('C6', 1.95)))], *[(pluck(hz(q), 3.2, 0.35, 3, (n, k, 'l')), 0.15 + t, 0.4) for k, (q, t) in enumerate((('A2', 0), ('E3', 0.9), ('C3', 1.95)))], (choir(hz('A3'), 4.2, 'u', 6, 1.4, 1.8, name=n).mean(axis=0), 0.4, 0.5)), 0.4, 'sky', 3.0)

# ------------------------------------------------------------------------------------------------------------------ the raft, the rifts

@sound('raft_creak', 4, SMALL - 1)
def _(n, i): return inside(mix((creak(n, 0.7 + 0.1 * i, 26 + 4 * i, 44 + 3 * i, ((260, 9), (610, 10), (1180, 8))), 0, 0.8), (knock(n, 190, 0.2, 0.12, 'wood', 0.6), 0.35, 0.35), (drop(n, 520, 0.08), 0.6, 0.12)), 'close', 0.4)
@sound('raft_dip', 5, SMALL - 1)
def _(n, i):
    """An oar goes into light as into water: the blade pushes, the light closes over it with a hundred bubbles, large before small, and a little of it rings."""
    d = 0.95; e = lambda t: float(np.interp(t, [0, 0.06, 0.2, 0.45, 0.8], [0.2, 1, 0.8, 0.35, 0])); push = paint(d, lambda t, f: (hum(f, 95 + 9 * i, 0.9) + 0.42 * hum(f, 330, 0.8) + 0.07 * hum(f, 1300, 1.1)) * np.interp(t, [0, 0.09, 0.2, 0.45, d], [0, 1, 0.7, 0.25, 0]), (n, 'push'), 512)
    return inside(mix((lev(push, -23), 0), (lev(bubbles((n, 'big'), 0.6, 34, 190, 620, e), -23.5), 0.03), (lev(bubbles((n, 'small'), 0.85, 62, 520, 2700, e), -27), 0.07), (lev(dust(n, L('E5', 'G5', 'A5', 'B5', 'D6')[i:i + 1] + L('E6'), 1.0, 0.10, 0.7), -40), 0.15)), 'dream', 0.22)
def heart(name, t=0.0, f=58, gap=0.26, g=1.0): return mix((thud((name, 'lub'), f, 0.26, 0.7), t, g), (thud((name, 'dub'), f * 0.9, 0.20, 0.7), t + gap, g * 0.62))
@sound('rift_hum', 2, SMALL)
def _(n, i): d = 4.4; return mix((wind(n, d, 260, 0.5, 0.35, 0.9, 0.12) * swell(d, 0.9, 1.2), 0, 0.5), *[(heart((n, k)), 0.3 + 0.98 * k, 0.55) for k in range(4)], (inside(choir(hz('D3') * (1 - 0.02 * i), 3.2, 'o', 4, 1.0, 1.4, 0.12, n).mean(axis=0), 'far', 0.6), 0.4, 0.28), d=d)
@sound('rift_ragged', 2, SMALL + 1)
def _(n, i): d = 3.4; return mix((paint(d, lambda t, f: hum(f, 2600, 0.7) * (0.5 + 0.5 * np.sin(TAU * 0.6 * t - 1.2)) ** 3, n) * 3, 0, 0.4), *[(heart((n, k), 0, 70, 0.15), 0.1 + 0.41 * k + (0.03 if k % 3 == 1 else 0), 0.7) for k in range(7)], (inside(tear(n, 0.4, 0.9), 'far', 0.4), 1.3, 0.12), (beast(n, 2.2, 44, 2.2, 0.9) * swell(2.2, 0.7, 0.9), 0.6, 0.12), d=d)
