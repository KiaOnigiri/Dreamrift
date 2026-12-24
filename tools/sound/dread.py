"""Nightmares, and those one fights: the nightmare of a dream, the wanderer and the great one, the Night Terror, the guard of the crypt, the Eater of Dreams, the woven guardian."""
from .foley import *
from .speech import *
from .made import *
from .life import L, dust, foot, heart, ancient

ROAR = lambda d, a=0.09: line(d, (0, 0), (a, 1), (d * 0.55, 0.85), (d, 0))
def low(name, t60=0.9, f=48, g=0.6): return thud((name, 'low'), f, t60, 0.8) * g
def claws(name, n=3, f=2100): r = seed((name, 'claws')); return mix(*[(knock((name, k), float(f * r.uniform(0.8, 1.25)), 0.9, 0.018, 'wood', 0.05), 0.012 * k * r.uniform(0.6, 1.6), float(r.uniform(0.4, 0.9))) for k in range(n)])
def bone(name, f=780, g=0.6): return knock((name, 'bone'), f, 0.7, 0.06, 'wood', 0.3) * g

# ------------------------------------------------------------------------------------------------------------------ the nightmare of a dream: a stag's skull over a cloak, that breathes the wrong way

@sound('nightmare_ambient', 5, VOICE + 1, fade=0.15)
def _(n, i):
    d = 2.3 + 0.2 * i; x = whispered(babble(n, 6, 'sly', 'he', 1.35, 1.1)); y = beast(n, d, 44 + 5 * i, 2.2, 0.35, 0.6, [(0, 'm'), (d * 0.4, 'u'), (d * 0.8, 'o'), (d, 'a')]) * line(d, (0, 0), (d * 0.75, 1), (d * 0.92, 0.7), (d, 0), curve=1.6)
    return inside(mix((lev(y, -21), 0), (lev(reverse(breath(n, d, 'out', 820, 1.2)), -23), 0), (lev(reverse(fit(x, int(SR * 1.7))), -24), 0.35), (lev(bone(n, 640), -27), d * 0.94)), 'far', 0.35)
@sound('nightmare_hurt', 3, HURT)
def _(n, i): return inside(mix((lev(beast(n, 0.6, 78, 1.8, 0.6, 0.5, [(0, 'e'), (0.2, 'a'), (0.6, 'o')], 0.4, 0.3, 1.2) * ROAR(0.6, 0.02), -19), 0), (lev(bone(n, 700 + 90 * i), -21), 0), (lev(reverse(breath(n, 0.5, 'out', 1500)), -25), 0.05)), 'far', 0.22)
@sound('nightmare_death', 2, HURT + 1, fade=0.2)
def _(n, i): return inside(mix((lev(beast(n, 2.4, 70, 2.1, 0.6, 0.5, [(0, 'a'), (1.0, 'o'), (2.4, 'u')], -0.35, 0.3, 0.9) * ROAR(2.4, 0.05), -19), 0), (lev(breath(n, 2.2, 'out', 1100, 1.4), -24), 0.4), (lev(scatter(n, 9, 0.9, lambda k: bone(k, float(seed(k).uniform(500, 1200)), 0.5), thin=1.0), -23), 1.1), (lev(low(n), -24), 1.2)), 'far', 0.35)
@sound('nightmare_strike', 3, HURT)
def _(n, i): return inside(mix((whoosh(n, 0.22, 500, 2600, 0.7, 0.6), 0, 0.45), (burst(n, (130, 0.7, 0.18, 1.0), (620, 0.8, 0.08, 0.6), (2600, 1.0, 0.04, 0.35)), 0.15, 1.0), (bone(n, 560), 0.15, 0.6), (tear(n, 0.2, 0.7), 0.16, 0.25)), 'room', 0.25)
@sound('nightmare_lunge', 2, CALL)
def _(n, i): return inside(mix((lev(beast(n, 0.75, 72, 1.9, 0.5, 0.4, [(0, 'u'), (0.5, 'a'), (0.75, 'e')], 0.6, 0.3, 1.0) * line(0.75, (0, 0), (0.55, 1), (0.75, 0.2), curve=1.8), -18), 0), (lev(whoosh(n, 0.8, 260, 1900, 0.75, 0.7), -22), 0.05), (lev(cloth(n, 0.6, 0.6), -27), 0.1)), 'far', 0.2)
@sound('nightmare_fade', 1, THING - 2)
def _(n, i): return inside(mix((breath(n, 1.6, 'out', 1300, 1.2), 0, 0.35), (dust(n, L('A4', 'E5', 'A5'), 2.0, 0.35, 1.4, gap=0.12), 0.25)), 'dream', 0.6)
@sound('nightmare_step', 5, STEP + 3)
def _(n, i): return inside(mix((bone(n, 420 + 40 * i, 0.8), 0), (burst(n, (110, 0.7, 0.13, 1.0), (520, 0.8, 0.06, 0.4)), 0, 0.7), (cloth(n, 0.3, 0.7), 0.02, 0.18)), 'far', 0.25)

# ------------------------------------------------------------------------------------------------------------------ the wandering nightmare, and the great one it grows into

@sound('wanderer_ambient', 5, VOICE + 1)
def _(n, i): d = 1.7 + 0.2 * (i % 3); return inside(mix((beast(n, d, 40 + 6 * i, 2.5 - 0.12 * i, 0.5, 0.6) * swell(d, 0.35, 0.8), 0), (fire(n, d, 9, 0.25, 0.1) * swell(d, 0.3, 0.6), 0, 0.10)), 'well', 0.25)
@sound('wanderer_sniff', 3, SMALL)
def _(n, i): r = seed(n); return inside(mix(*[(paint(0.13, lambda t, f, k=k: (hum(f, 1500 + 250 * k, 0.4) + 0.5 * hum(f, 4200, 0.4)) * np.sin(math.pi * np.clip(t / 0.12, 0, 1)) ** 1.5, (n, k), 256) * 4, 0.21 * k * r.uniform(0.85, 1.15), 0.5 + 0.12 * k) for k in range(3 + i % 2)], (beast(n, 0.8, 48, 2.2, 0.4) * swell(0.8, 0.3, 0.4), 0.7, 0.35)), 'well', 0.25)
@sound('wanderer_hurt', 3, HURT)
def _(n, i): return inside(mix((beast(n, 0.5, 88 + 8 * i, 1.7, 0.6, 0.6, [(0, 'e'), (0.15, 'a'), (0.5, 'o')], 0.5, 0.3, 0.9) * ROAR(0.5, 0.015), 0), (burst(n, (200, 0.8, 0.12, 1.0), (900, 0.9, 0.05, 0.4)), 0, 0.5)), 'well', 0.25)
@sound('wanderer_death', 2, HURT + 1)
def _(n, i): return inside(mix((beast(n, 2.1, 62, 2.2, 0.55, 0.7, [(0, 'a'), (0.8, 'o'), (2.1, 'm')], -0.45) * ROAR(2.1, 0.04), 0), (burst(n, (70, 0.7, 0.4, 1.0), (300, 0.9, 0.15, 0.5)), 1.35, 0.8), (paint(1.3, lambda t, f: (hum(f, 3800, 0.9) + 0.5 * hum(f, 600, 0.8)) * np.exp(-3 * t), (n, 'out')) * 3, 1.5, 0.4)), 'well', 0.3)
@sound('wanderer_bite', 3, HURT)
def _(n, i): return inside(mix((beast(n, 0.35, 95, 1.7, 0.6, 0.5, [(0, 'a'), (0.35, 'i')], 0.4) * line(0.35, (0, 0), (0.12, 1), (0.35, 0)), 0, 0.6), (claws(n, 4, 1700), 0.10, 1.0), (burst(n, (150, 0.7, 0.13, 1.0), (1100, 0.9, 0.04, 0.5)), 0.10, 0.9), (squelch(n, 0.18, 420), 0.12, 0.4)), 'close', 0.4)
@sound('wanderer_step', 6, STEP + 3)
def _(n, i): return inside(mix((burst(n, (120, 0.7, 0.10, 1.0), (480, 0.8, 0.05, 0.35)), 0, 0.8), (claws(n, 3, 2300), 0.005, 0.4)), 'close', 0.35)
@sound('great_roar', 3, HUGE, fade=0.5)
def _(n, i): d = (3.0, 2.6, 3.3)[i]; return inside(mix((lev(beast(n, d, 36 + 3 * i, 2.8, 0.38, 0.5, [(0, 'u'), (0.3, 'a'), (d * 0.6, 'a'), (d, 'u')], 0.15, 0.4, 0.5) * ROAR(d, 0.14), -12), 0), (lev(beast((n, 2), d * 0.85, 78, 1.9, 0.7, 0.4, [(0, 'o'), (d * 0.4, 'a'), (d * 0.85, 'o')], 0.3, 0.2, 1.0) * ROAR(d * 0.85, 0.2), -16), 0.08), (lev(low(n, 1.6, 40), -20), 0.1), (lev(fire(n, d, 20, 0.6, 0.2) * swell(d, 0.4, 1.4), -26), 0.1)), 'hall', 0.3)
@sound('great_ambient', 3, CALL - 1, fade=0.2)
def _(n, i): d = 2.6; return inside(beast(n, d, 34 + 3 * i, 3.0, 0.45, 0.6) * swell(d, 0.6, 1.1), 'crypt', 0.35)
@sound('great_step', 5, SMALL + 1)
def _(n, i): return inside(mix((burst(n, (52, 0.6, 0.42, 1.0), (150, 0.8, 0.2, 0.6), (700, 0.9, 0.07, 0.25)), 0), (crumbs(n, 14, 0.35, 500, 2600), 0.04, 0.35), (claws(n, 4, 1500), 0.0, 0.3)), 'hall', 0.3)
@sound('great_hurt', 2, HURT + 2)
def _(n, i): return inside(beast(n, 0.8, 58 + 6 * i, 2.5, 0.6, 0.5, [(0, 'a'), (0.3, 'e'), (0.8, 'o')], 0.35, 0.4, 0.6) * ROAR(0.8, 0.03), 'hall', 0.35)

# ------------------------------------------------------------------------------------------------------------------ the Night Terror: a king of bone that prays

def prayer(name, k=9, deep=1.5):
    """What it says over its folded hands: many mouths that whisper, and far below them one that has a voice."""
    x = babble(name, k, 'old', 'he', deep, 1.0, 0.25); y = babble((name, 2), k, 'soft', 'she', 1.15, 1.1, 0.25)
    return mix((lev(whispered(x), -20), 0), (lev(whispered(y), -25), 0.14), (lev(lp(x, 1500, 1), -25), 0), (lev(octave(x, 0.5, name), -29), 0))
@sound('terror_ambient', 5, VOICE + 2, fade=0.3)
def _(n, i): return inside(mix((lev(prayer(n, 7 + i), -20), 0.12), (lev(bone(n, 900, 0.3), -30), 0.0), (lev(fire(n, 2.4, 6, 0.1, 0.08), -40), 0)), 'crypt', 0.35)
@sound('terror_summon', 1, BIG + 1, fade=0.8)
def _(n, i):
    d = 3.0; return inside(mix((reverse(breath(n, d, 'out', 620, 1.6)), 0, 0.5), (beast(n, d, 34, 3.0, 0.3, 0.4) * line(d, (0, 0), (d * 0.93, 1), (d, 0), curve=2.2), 0, 0.7), *[(paint(0.4, lambda t, f: hum(f, 1800, 0.9) * np.exp(-9 * t), (n, 'c', k)) * 3, 0.4 + 0.45 * k, 0.12) for k in range(5)],
        (burst(n, (44, 0.6, 1.0, 1.0), (130, 0.8, 0.5, 0.6), (900, 1.0, 0.15, 0.3)), 3.0, 1.5), (bell(hz('C2'), 5.0, 'church', 4.5, 1.0, 0.003, 0.002, n), 3.0, 0.35), (bell(hz('F#2'), 4.0, 'church', 3.6, 0.9, 0.003, 0.002, (n, 2)), 3.03, 0.22), (choir(hz('C3'), 3.6, 'a', 8, 0.05, 2.6, name=n).mean(axis=0), 3.0, 0.7), (choir(hz('Gb3'), 3.6, 'o', 6, 0.05, 2.6, name=(n, 2)).mean(axis=0), 3.05, 0.45)), 'crypt', 0.35)
@sound('terror_hurt', 4, HURT + 2)
def _(n, i): x = babble(n, 1, 'old', 'he', 1.3, 0.8, ipa=('hˈɑː!', 'ˈɛː!', 'hˈʌː!', 'ˈɔː!')[i]); return inside(mix((lev(add(warm(x, 3.0), whispered(x) * 0.8), -17), 0), (lev(beast(n, 0.7, 74, 2.0, 0.5, 0.5, [(0, 'a'), (0.7, 'o')], 0.0, 0.3, 0.8) * ROAR(0.7, 0.02), -21), 0), (lev(bone(n, 1100), -21), 0), (lev(bone((n, 2), 820), -25), 0.06), (lev(paint(0.6, lambda t, f: hum(f, 4200, 0.8) * np.exp(-7 * t), (n, 'fl')), -30), 0)), 'crypt', 0.22)
@sound('terror_death', 1, BIG, fade=1.0)
def _(n, i):
    return inside(mix((beast(n, 3.0, 56, 2.6, 0.5, 0.5, [(0, 'a'), (1.4, 'o'), (3.0, 'u')], -0.4) * ROAR(3.0, 0.06), 0, 0.9), (warm(babble(n, 1, 'old', 'he', 1.6, 2.6, ipa='hˈɑːɔːuː.'), 2.0), 0.05, 0.6), (scatter(n, 22, 1.8, lambda k: bone(k, float(seed(k).uniform(400, 1500)), 0.6), thin=0.9), 1.6, 0.8), *[(paint(0.5, lambda t, f: hum(f, 3000, 0.9) * np.exp(-8 * t), (n, 'c', k)) * 3, 2.0 + 0.4 * k, 0.16) for k in range(5)],
        *[(bell(hz(q), 3.0, 'celesta', 2.4, 0.8, name=(n, k)), 3.6 + 0.36 * k, 0.34) for k, q in enumerate(('C5', 'E5', 'G5', 'C6'))], (choir(hz('C4'), 3.4, 'u', 7, 1.0, 1.8, name=n).mean(axis=0), 3.5, 0.5)), 'crypt', 0.35)
@sound('terror_lull', 1, CALL, fade=0.4)
def _(n, i):                                                                             # the lullaby of the mod, too slow, by a mouth without lips; it stops before the end
    t = [('E3', 0.62, -30), ('G3', 0.62, 20), ('E3', 0.62, -45), ('D3', 1.1, 35), ('C3', 0.7, -60)]; y = hummed([(hz(q) * 2 ** (c / 1200), d) for q, d, c in t], 'he', n); y = y + octave(y, 0.5, n) * 0.6; a = 0.0; p = [(y, 0.0, 1.0), (whispered(y), 0, 0.8)]
    for k, (q, d, c) in enumerate(t): p.append((bell(hz(q) * 4 * 2 ** (-c / 1200), 1.6, 'musicbox', 1.1, 0.8, name=(n, k)), a, 0.16)); a += d
    return inside(mix(*p), 'crypt', 0.55)
@sound('terror_veil', 2, THING)
def _(n, i): return inside(mix((cloth(n, 0.7, 0.7), 0, 0.9), (reverse(whoosh(n, 0.6, 300, 1300, 0.3)), 0, 0.5), (low(n, 0.7, 56), 0.35), (paint(0.8, lambda t, f: hum(f, 2400, 0.9) * np.exp(-5 * t), (n, 'fl')) * 2.5, 0.3, 0.2)), 'crypt', 0.4)
@sound('terror_calls', 1, BIG - 1, fade=0.5)
def _(n, i): d = 2.6; return inside(mix((lev(beast(n, d, 50, 2.4, 0.4, 0.3, [(0, 'u'), (0.5, 'a'), (d, 'a')], 0.3, 0.3, 0.6) * line(d, (0, 0), (0.6, 1), (1.9, 0.9), (d, 0)), -18), 0), (lev(choir(hz('E3'), d, 'a', 8, 0.5, 0.9, name=n).mean(axis=0), -17), 0.05), (lev(choir(hz('F3'), d, 'a', 6, 0.7, 0.9, name=(n, 2)).mean(axis=0), -20), 0.05), (lev(choir(hz('B3'), d, 'a', 4, 0.9, 0.9, name=(n, 3)).mean(axis=0), -24), 0.3), (lev(whoosh(n, d, 300, 2400, 0.8, 0.8), -25), 0)), 'crypt', 0.4)
@sound('terror_feeds', 1, CALL, fade=0.3)
def _(n, i): d = 2.0; return inside(mix((lev(breath(n, d, 'in', 760, 1.4), -19), 0), (lev(reverse(paint(d, lambda t, f: hum(f, 3600, 0.8) * np.exp(-2 * t), (n, 'l'))), -27), 0), (lev(reverse(dust(n, L('C6', 'G5', 'E5', 'A5'), d, 0.3, 0.9, gap=0.3)), -26), 0), (lev(beast(n, d, 40, 2.6, 0.3) * line(d, (0, 0), (d * 0.8, 1), (d, 0)), -21), 0)), 'crypt', 0.3)
@sound('terror_stunned', 1, CALL)
def _(n, i): x = babble(n, 1, 'old', 'he', 1.45, 1.5, ipa='ˈɔːʊh.'); return inside(mix((lev(add(warm(x, 2.0), whispered(x) * 0.8), -18), 0), (lev(scatter(n, 8, 0.7, lambda k: bone(k, float(seed(k).uniform(500, 1300)), 0.7), thin=1.0), -21), 0.1), *[(paint(0.4, lambda t, f: hum(f, 3000, 0.9) * np.exp(-9 * t), (n, 'c', k)) * 0.8, 0.1 + 0.12 * k) for k in range(5)], (lev(low(n, 0.8), -24), 0.25)), 'crypt', 0.3)
@sound('terror_shadow_ambient', 3, VOICE)
def _(n, i): return reverse(inside(reverse(lev(whispered(babble(n, 6, 'old', 'he', 1.35, 1.0)), -20) if i == 0 else prayer(n, 6, 1.4)), 'far', 0.5))

# ------------------------------------------------------------------------------------------------------------------ the guard of the crypt: old armour with a voice in it

def plate(name, f=620, g=0.7, t60=0.16): r = seed((name, 'plate')); return add(modes(t60 * 1.6, [(f * k * r.uniform(0.97, 1.03), a, t60 * l) for k, a, l in ((1, 0.5, 1), (1.58, 0.7, 0.9), (2.41, 0.6, 0.8), (3.9, 0.4, 0.6), (5.7, 0.25, 0.4), (8.1, 0.12, 0.3))], 0.0008, name) * 0.45, burst(name, (320, 0.8, 0.09, 1.0), (1700, 1.0, 0.05, 0.6))) * g
def helm(x): return add(x * 0.5, ring(x, 430, 6) * 1.2, ring(x, 1130, 8) * 0.8, ring(x, 2050, 8) * 0.5)
@sound('guard_alert', 2, CALL)
def _(n, i): return inside(mix((plate(n, 560), 0), (plate((n, 2), 740), 0.10, 0.7), (creak(n, 0.4, 55, 90, ((900, 14), (1900, 16), (3300, 14))), 0.06, 0.35), (helm(babble(n, 1, 'harsh', 'he', 1.35, 0.9, ipa=('hˈʌː!', 'hˈɔː!')[i])), 0.2, 0.7), (paint(0.55, lambda t, f: hum(f, 3400 + 5200 * t, 0.25) * np.sin(math.pi * np.clip(t / 0.5, 0, 1)), (n, 'sword'), 256) * 3, 0.38, 0.35), (bell(2650, 0.9, 'anvil', 0.6, 0.8, name=n), 0.82, 0.10)), 'crypt', 0.35)
@sound('guard_ambient', 3, VOICE - 1)
def _(n, i): return inside(mix((lev(helm(babble(n, 5, 'sleepy', 'he', 1.35, 1.1, shut=0.35)), -21), 0.05), (lev(plate(n, 480, 0.3), -30), 0.0 if i % 2 else 1.3), (lev(creak(n, 0.5, 40, 70, ((900, 14), (1900, 16))), -34), 0.7)), 'crypt', 0.22)
@sound('guard_hurt', 3, HURT)
def _(n, i): return inside(mix((lev(plate(n, 690 + 80 * i, 1.0, 0.26), -20), 0), (lev(helm(babble(n, 1, 'harsh', 'he', 1.3, 0.8, ipa=('ˈʌh!', 'hˈɑɹ!', 'ˈɔh!')[i])), -21), 0.02)), 'crypt', 0.14)
@sound('guard_death', 1, HURT + 2)
def _(n, i): return inside(mix((helm(babble(n, 1, 'harsh', 'he', 1.4, 2.0, ipa='hˈɑːɔː.')), 0, 0.6), *[(plate((n, k), float(seed((n, k)).uniform(420, 900)), 0.9 - 0.08 * k, 0.24), 0.55 + 0.14 * k * float(seed((n, k, 't')).uniform(0.7, 1.3))) for k in range(7)], (burst(n, (70, 0.7, 0.4, 1.0), (260, 0.9, 0.2, 0.6)), 0.95, 0.9), (bell(1900, 1.4, 'anvil', 0.9, 0.7, name=n), 1.7, 0.10)), 'crypt', 0.4)
@sound('guard_step', 5, STEP + 4)
def _(n, i): return inside(mix((burst(n, (100, 0.7, 0.14, 1.0), (460, 0.8, 0.07, 0.6), (2100, 0.9, 0.03, 0.2)), 0), (plate(n, 520 + 60 * i, 0.32, 0.10), 0.015), (plate((n, 2), 830, 0.16, 0.07), 0.09)), 'crypt', 0.18)
@sound('guard_swing', 3, THING)
def _(n, i): return inside(mix((whoosh(n, 0.45, 340, 1500, 0.55, 0.5, 0.35), 0, 0.8), (plate(n, 600, 0.35), 0.0), (paint(0.3, lambda t, f: hum(f, 4200, 0.18) * np.sin(math.pi * np.clip(t / 0.28, 0, 1)), (n, 'edge'), 256) * 2, 0.12, 0.25)), 'crypt', 0.25)

# ------------------------------------------------------------------------------------------------------------------ the Eater of Dreams: mostly mouth and belly

def gurgle(name, d=1.6, deep=1.0): return add(bubbles((name, 'g'), d, 11, 90 / deep, 420 / deep) * 0.9, paint(d, lambda t, f: hum(f, 160 / deep, 0.6) * (0.4 + 0.6 * np.sin(TAU * 1.7 * t + 1) ** 2), (name, 'gg'), 1024) * 2.0) * swell(d, d * 0.25, d * 0.4)
@sound('eater_sleeps', 2, CALL - 2, fade=0.3)
def _(n, i): return inside(mix((beast(n, 2.0, 32, 3.2, 0.35, 0.5) * line(2.0, (0, 0), (1.4, 1), (2.0, 0)), 0, 0.7), (breath(n, 2.0, 'in', 360, 1.8), 0, 0.35), (breath((n, 2), 2.4, 'out', 300, 1.8), 2.2, 0.45), (gurgle(n, 1.4), 2.6, 0.35)), 'well', 0.35)
@sound('eater_ambient', 5, CALL - 1)
def _(n, i): d = 2.0 + 0.2 * (i % 3); return inside(mix((lev(beast(n, d, 34 + 3 * i, 2.9, 0.45, 0.7, [(0, 'm'), (d * 0.4, 'o'), (d * 0.7, 'a' if i % 2 else 'u'), (d, 'm')], 0.1, 0.4, 0.4) * swell(d, 0.4, 0.9), -20), 0), (lev(gurgle(n, 1.5, 1.2), -21), 0.4 if i % 2 else 0.9)), 'well', 0.3)
@sound('eater_roars', 2, HUGE, fade=0.6)
def _(n, i):
    d = 3.2; return inside(mix((lev(beast(n, d, 35, 3.0, 0.36, 0.5, [(0, 'o'), (0.25, 'a'), (d * 0.6, 'a'), (d, 'o')], 0.2, 0.4, 0.6) * ROAR(d, 0.12), -12), 0), (lev(beast((n, 2), d * 0.9, 88, 1.7, 0.6, 0.4, [(0, 'o'), (0.5, 'a'), (d * 0.9, 'e')], 0.4, 0.2, 1.0) * ROAR(d * 0.9, 0.2), -17), 0.1), *[(lev(babble((n, k), 1, 'soft', 'she' if k % 2 else 'he', 0.9 + 0.2 * k, 2.2, ipa=('ˈɑːː.', 'ˈɔːː.', 'ˈɛːː.', 'ˈuːː.')[k]), -22), 0.2 + 0.14 * k) for k in range(4)], (lev(gurgle(n, 2.6, 1.3), -19), 0.2), (lev(low(n, 1.8, 38), -20), 0.05)), 'hall', 0.35)
@sound('eater_bites', 3, HURT + 3)
def _(n, i): return inside(mix((burst(n, (62, 0.6, 0.4, 1.0), (240, 0.8, 0.18, 0.8), (1300, 1.0, 0.06, 0.5)), 0.08, 1.2), (claws(n, 6, 1200), 0.07, 0.9), (bone(n, 380), 0.08, 0.9), (squelch(n, 0.35, 260), 0.10, 0.6), (whoosh(n, 0.2, 260, 900, 0.8), 0, 0.4)), 'hall', 0.25)
@sound('eater_sips', 2, CALL)
def _(n, i): d = 1.9; return inside(mix((breath(n, d, 'in', 880, 1.5), 0, 0.4), (reverse(dust(n, L('A5', 'E6', 'C6', 'G5', 'D6'), d, 0.3, 0.8, gap=0.25)), 0, 0.9), (bubbles(n, d, 20, 260, 900, lambda t: t / d), 0, 0.5)), 'well', 0.4)
@sound('eater_inhales', 1, BIG)
def _(n, i): d = 3.4; return inside(mix((paint(d, lambda t, f: (hum(f, 300 + 900 * (t / d) ** 2, 0.7) + 0.4 * hum(f, 2600, 0.8)) * np.interp(t, [0, d * 0.88, d], [0.05, 1, 0]) ** 1.5, n, 1024) * 5, 0, 0.8), (beast(n, d, 30, 3.2, 0.3) * line(d, (0, 0), (d * 0.88, 1), (d, 0), curve=1.6), 0, 0.6), (wind(n, d, 700, 0.6, 0.35, 0.8, 0.3) * line(d, (0, 0), (d * 0.9, 1), (d, 0)), 0, 0.4)), 'hall', 0.35)
@sound('eater_swallows', 2, CALL)
def _(n, i): return inside(mix((squelch(n, 0.45, 210), 0, 1.0), (thud(n, 74, 0.35, 0.8), 0.22, 0.9), (drop(n, 210, 0.18, 0.8), 0.24, 0.6), (gurgle(n, 1.4, 1.4), 0.5, 0.9)), 'well', 0.4)
@sound('eater_bursts', 1, BIG)
def _(n, i): return inside(mix((burst(n, (56, 0.7, 0.8, 1.0), (300, 0.9, 0.3, 0.8), (2200, 1.1, 0.12, 0.6)), 0, 1.3), (tear(n, 0.6, 0.5), 0.02, 0.6), (splash(n, 0.9, 0.8), 0.05, 0.4), (dust(n, L('C6', 'E6', 'A6', 'G6', 'D6', 'B5'), 2.6, 0.5, 1.2, gap=0.07), 0.12), (beast(n, 1.3, 60, 2.4, 0.6) * ROAR(1.3, 0.03), 0.02, 0.5)), 'hall', 0.4)
@sound('eater_stunned', 1, CALL)
def _(n, i): return inside(mix((beast(n, 1.8, 46, 2.9, 0.4, 0.6, [(0, 'a'), (0.6, 'o'), (1.8, 'm')], -0.3) * ROAR(1.8, 0.05), 0, 0.9), (burst(n, (50, 0.6, 0.7, 1.0), (170, 0.8, 0.35, 0.6)), 0.75, 1.0), (gurgle(n, 1.4, 1.2), 0.9, 0.8)), 'hall', 0.3)
@sound('eater_hurt', 4, HURT + 2)
def _(n, i): return inside(mix((beast(n, 0.8, 58 + 6 * i, 2.7, 0.5, 0.6, [(0, 'e'), (0.2, 'a'), (0.8, 'o')], 0.3, 0.4, 0.5) * ROAR(0.8, 0.025), 0), (squelch(n, 0.25, 330), 0, 0.6), (gurgle(n, 0.8), 0.2, 0.4)), 'well', 0.3)
@sound('eater_dies', 1, HUGE + 1, fade=1.2)
def _(n, i):
    d = 4.2; return inside(mix((beast(n, d, 44, 3.2, 0.45, 0.6, [(0, 'a'), (1.6, 'o'), (d, 'm')], -0.45) * ROAR(d, 0.08), 0), (gurgle(n, 2.4, 1.3), 1.0, 0.8), (burst(n, (42, 0.6, 1.2, 1.0), (140, 0.8, 0.6, 0.7), (700, 1.0, 0.2, 0.3)), 3.1, 1.5), *[(halo(bell(f, 2.6, 'celesta', 2.0, 0.7, name=(n, k)), 0.3, 'dream', 1.0), 3.6 + 0.16 * k, 0.24) for k, f in enumerate(L('A4', 'C5', 'E5', 'G5', 'A5', 'C6', 'E6', 'G6', 'A6'))], (choir(hz('A3'), 4.0, 'o', 9, 1.2, 2.2, name=n).mean(axis=0), 3.6, 0.7), (choir(hz('E4'), 3.6, 'u', 7, 1.4, 2.0, name=(n, 2)).mean(axis=0), 4.0, 0.5)), 'hall', 0.5)
@sound('eater_step', 5, SMALL + 2)
def _(n, i): return inside(mix((burst(n, (46, 0.6, 0.5, 1.0), (130, 0.8, 0.25, 0.6), (600, 0.9, 0.08, 0.2)), 0, 1.2), (squelch(n, 0.25, 180), 0.02, 0.35), (crumbs(n, 10, 0.3, 500, 2400), 0.05, 0.25)), 'hall', 0.25)

# ------------------------------------------------------------------------------------------------------------------ the woven guardian: a spool with a needle for a spear

def reel(name, d=0.5, rate=34): return grains(d, rate, lambda r, t: knock((name, round(t, 4)), 900, 0.5, 0.02, 'wood', 0.1) * 0.5, (name, 'reel'))
@sound('guardian_wakes', 1, CALL - 1)
def _(n, i): return inside(mix((creak(n, 0.9, 24, 70, ((300, 9), (760, 10), (1500, 9))), 0, 0.8), (reel(n, 0.8), 0.5, 0.7), (tear(n, 0.4, 0.2), 0.7, 0.2), (bell(hz('E6'), 1.6, 'anvil', 1.0, 0.6, name=n), 1.15, 0.16), (pluck(hz('E3'), 1.6, 0.7, 1.4, n), 1.12, 0.5)), 'hall', 0.3)
@sound('guardian_idle', 3, VOICE - 3)
def _(n, i): return inside(mix((creak(n, 0.6, 28, 44, ((300, 9), (760, 10))), 0, 0.6), (pluck(hz(('E3', 'B3', 'G3')[i]), 1.4, 0.4, 1.2, n), 0.5, 0.25), (reel(n, 0.3, 20), 0.35, 0.4)), 'room', 0.3)
@sound('guardian_strikes', 3, HURT)
def _(n, i): return inside(mix((whoosh(n, 0.22, 700, 3600, 0.7, 0.5), 0, 0.5), (bell(3100 - 200 * i, 0.6, 'anvil', 0.4, 0.9, name=n), 0.14, 0.2), (burst(n, (180, 0.8, 0.12, 1.0), (1100, 0.9, 0.05, 0.6)), 0.14, 0.8), (pluck(hz('E3'), 0.8, 0.8, 0.6, n), 0.14, 0.4)), 'room', 0.25)
@sound('guardian_hurt', 3, HURT)
def _(n, i): return inside(mix((knock(n, 330 + 40 * i, 0.6, 0.12), 0, 1.0), (tear(n, 0.22, 0.3), 0.01, 0.5), (pluck(hz(('B2', 'D3', 'A2')[i]), 0.8, 0.8, 0.6, n), 0, 0.5)), 'room', 0.25)
@sound('guardian_falls', 1, HURT + 1)
def _(n, i): return inside(mix((reel(n, 1.5, 46) * line(1.5, (0, 0.3), (1.0, 1), (1.5, 0)), 0, 0.9), (tear(n, 1.2, 0.3), 0.1, 0.4), *[(pluck(hz(q), 1.0, 0.8, 0.7, (n, k)), 0.15 + 0.19 * k, 0.4) for k, q in enumerate(('E3', 'D3', 'B2', 'G2', 'E2'))], *[(knock((n, k), 260 + 50 * k, 0.5, 0.12), 1.1 + 0.13 * k, 0.8 - 0.12 * k) for k in range(4)]), 'hall', 0.3)
@sound('guardian_step', 5, STEP + 2)
def _(n, i): return inside(mix((knock(n, 250 + 20 * i, 0.4, 0.09), 0, 0.8), (cloth(n, 0.2, 0.6), 0.01, 0.3), (creak(n, 0.12, 60, 90), 0.05, 0.2)), 'close', 0.35)
