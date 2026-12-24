"""What happens to a dreamer: falling asleep, waking, the edge of a dream, riddles and mazes, stars, invasions, the nest; and the far things one hears in a dream and never finds."""
from .foley import *
from .speech import *
from .made import *
from .life import L, dust, heart, trickle, song, foot, ancient
from .things import shimmer, click, clink, cork, quill
from .dread import low, bone, prayer

def under(x, a=0.2, b=0.8, deep=380):
    """The sound goes under water: the heights are gone by b, and it stays far."""
    n = len(x); t = np.arange(n) / SR; m = np.interp(t, [a, b], [0, 1]) ** 0.7; return x * (1 - m) + lp(x, deep, 3) * m * 1.5
def out_of(x, a=0.0, b=0.6, deep=380): return under(x[::-1], len(x) / SR - b, len(x) / SR - a, deep)[::-1]
def chord(names, d=3.0, voice='u', k=5, a=1.0, r=1.5, name='chord', breath_=0.06): return add(*[choir(hz(q), d, voice, k, a, r, breath_, (name, q)).mean(axis=0) for q in names])
def notes(name, seq, body='celesta', t60=2.0, bright=0.7): return mix(*[(bell(hz(q), t60 * 1.35, body, t60, bright, name=(name, k)) * (g[0] if g else 1.0), t) for k, (q, t, *g) in enumerate(seq)])

# ------------------------------------------------------------------------------------------------------------------ over the edge and back

@sound('fall_asleep', 2, THING, fade=0.8)
def _(n, i):
    """A breath out, the cloth of the pillow, and then the room goes under."""
    a = mix((lev(cloth(n, 0.7, 0.8), -25), 0), (lev(breath(n, 1.5, 'in', 640), -31), 0.1), (lev(breath((n, 2), 2.2, 'out', 560), -28), 1.7), (lev(creak(n, 0.4, 20, 30, ((240, 9), (560, 9))), -34), 0.35)); a = under(a, 1.2, 3.2, 420)
    return inside(mix((a, 0), (lev(notes(n, (('E5', 0), ('D5', 0.55, 0.8), ('C5', 1.15, 0.7), ('A4', 1.9, 0.6))), -29), 1.5), (lev(chord(('A2', 'E3', 'A3'), 4.0, 'u', 4, 1.8, 1.8, n), -28), 1.0), (lev(shaped(thud(n, 40, 2.4, 0.4), 0.6, 0.8), -26), 1.9)), 'dream', 0.4)
@sound('wake_up', 2, THING, fade=0.3)
def _(n, i): a = mix((lev(breath(n, 1.0, 'in', 900), -26), 0.35), (lev(cloth(n, 0.5, 0.6), -28), 1.1), (lev(creak(n, 0.3, 26, 40, ((280, 9), (640, 9))), -33), 1.2), (lev(notes(n, (('A4', 0), ('C5', 0.16), ('E5', 0.32), ('A5', 0.52)), 'kalimba', 1.4), -27), 0.15)); return inside(mix((out_of(a, 0.0, 0.7), 0), (lev(reverse(chord(('A3', 'E4'), 1.0, 'a', 4, 0.1, 0.8, n)), -29), 0)), 'room', 0.2)
@sound('wake_shock', 2, HURT)
def _(n, i): a = mix((lev(whoosh(n, 0.6, 260, 2100, 0.85, 0.8), -21), 0), (lev(breath(n, 0.42, 'in', 1500), -20), 0.42), (lev(cloth(n, 0.4, 0.4, 0.04), -24), 0.55), (lev(heart(n, 0, 62, 0.22), -19), 0.75), (lev(heart((n, 2), 0, 62, 0.21), -21), 1.35), (lev(heart((n, 3), 0, 60, 0.22), -24), 2.0), (lev(breath((n, 2), 0.7, 'out', 1100), -26), 1.0)); return inside(out_of(a, 0.0, 0.5), 'room', 0.18)
@sound('edge_hum', 3, SMALL, fade=0.3)
def _(n, i): d = 1.8; f = hz(('E3', 'F3', 'D3')[i]); return halo(mix((lev(ring(noise(d, (n, 'rub'), 200, 6000), f * 4, 40) * swell(d, 0.5, 0.8), -30), 0), (lev(chord((('E3', 'B3'), ('F3', 'C4'), ('D3', 'A3'))[i], d, 'u', 3, 0.5, 0.9, n), -27), 0), (lev(wind(n, d, 420, 0.3, 0.5) * swell(d, 0.4, 0.8), -32), 0)), 0.35, 'dream', 1.4)
@sound('edge_tear', 4, CALL - 1, fade=0.3)
def _(n, i): d = 1.0; return inside(mix((lev(tear(n, d, 0.9), -20), 0), (lev(faster(tear((n, 2), d, 0.8), 0.45), -23), 0.05), (lev(creak(n, 0.9, 14, 34, ((210, 8), (520, 9), (1100, 8)), 0.5), -25), 0), (lev(whoosh(n, 1.5, 180, 900, 0.7, 1.0), -24), 0.3), (lev(low(n, 1.4, 44), -23), 0.75)), 'sky', 0.35)
@sound('rift_pass', 2, CALL, fade=0.4)
def _(n, i):
    a = lev(whoosh(n, 1.7, 160, 1500, 0.5, 1.0), -19); return inside(mix((a, 0), (lev(reverse(chord(('D3', 'A3', 'E4'), 1.1, 'o', 4, 0.1, 0.9, n)), -24), 0), (lev(chord(('E3', 'B3', 'F#4'), 1.8, 'u', 4, 0.1, 1.5, n), -25), 0.95), (lev(thud(n, 46, 0.7, 0.8), -20), 0.86), (lev(heart(n, 0, 58), -25), 0.25), (shimmer(n, ('E6', 'B5', 'F#6'), -31, 1.8, 0.12), 1.0)), 'deep', 0.25)
@sound('nightmare_solved', 1, CALL, fade=0.8)
def _(n, i):
    """What was wrong is put right: the last notes of the tune, whole and in the open."""
    return halo(mix((lev(reverse(breath(n, 1.2, 'out', 700)), -26), 0), (lev(low(n, 1.2, 50), -23), 0.95), (lev(notes(n, (('C5', 0), ('D5', 0.42), ('B4', 0.84), ('A4', 1.3)), 'celesta', 2.6), -21), 1.1), (lev(mix(*[(piano(hz(q), 4.4, 0.45, name=(n, q)), t) for q, t in (('A2', 0), ('E3', 0.02), ('E3', 0.84), ('G#3', 0.86), ('A2', 1.3), ('E3', 1.32), ('A3', 1.34), ('C#4', 1.36))]), -23), 1.1), (lev(chord(('A3', 'C#4', 'E4'), 4.0, 'a', 4, 1.4, 1.8, n), -27), 2.2), (lev(wind(n, 3.0, 700, 0.3, 0.6) * swell(3.0, 0.3, 1.5), -32), 1.0)), 0.35, 'sky', 2.8)
@sound('stranger', 2, THING)
def _(n, i): return inside(mix((lev(knock(n, 190, 0.3, 0.12, 'wood', 0.9), -26), 0), (lev(creak(n, 1.1, 18, 34, ((330, 10), (760, 11), (1600, 10)), 0.35), -27), 0.12), (lev(breath(n, 1.0, 'in', 760), -33), 0.7), (lev(notes(n, (('E5', 0), ('Eb5', 0.35, 0.8)), 'glass', 1.8), -32), 0.8)), 'far', 0.45)
@sound('watched', 6, SMALL - 1, fade=0.2)
def _(n, i): x = whispered(babble(n, 4 + i % 3, ('sly', 'soft', 'old')[i % 3], 'she' if i % 2 else 'he', 1.0 + 0.08 * (i % 3), 1.1)); return mix((lev(inside(x, 'far', 0.45), -27), 0.5), (lev(reverse(inside(fit(x, int(SR * 0.8)), 'far', 0.8)), -33), 0), (lev(shaped(thud(n, 44, 1.4, 0.3), 0.4, 0.6), -33), 0.4))
@sound('clock_strike', 2, BIG - 1, fade=0.6)
def _(n, i): f = hz('E3') * (1 - 0.015 * i); return inside(mix((lev(grains(0.5, 26, lambda r, t: tick((n, round(t, 3)), 900, 3600, 0.004), (n, 'gear')), -34), 0), (lev(knock(n, 210, 0.6, 0.08, 'wood', 0.6), -26), 0.48), (lev(bell(f, 6.0, 'church', 5.0, 0.95, 0.002, 0.002, n), -15), 0.5), (lev(bell(f * 0.5, 6.0, 'gong', 4.0, 0.5, 0.002, 0.004, n), -21), 0.5)), 'hall', 0.35)
@sound('figure_touch', 3, SMALL + 1, fade=0.3)
def _(n, i): return halo(mix((lev(cloth(n, 0.4, 0.7), -31), 0), (lev(whispered(babble(n, 4, 'soft', 'she' if i % 2 else 'he')), -30), 0.15), (lev(notes(n, ((('E5', 0), ('G5', 0.4)), (('A4', 0), ('C5', 0.4)), (('D5', 0), ('B4', 0.4)))[i], 'glass', 1.9), -28), 0.1)), 0.35, 'dream', 1.8)
@sound('inner_enter', 1, CALL, fade=0.8)
def _(n, i): return inside(mix((lev(whoosh(n, 2.4, 900, 160, 0.4, 1.0), -21), 0), (lev(shaped(thud(n, 34, 3.4, 0.7), 0.3, 1.0), -20), 0.4), (lev(chord(('C3', 'G3', 'D4'), 3.4, 'o', 4, 1.0, 1.8, n), -24), 0.5), (lev(faster(notes(n, (('A5', 0), ('E5', 0.3), ('C5', 0.6), ('G4', 0.9))), 1.0), -29), 0.6), (lev(heart(n, 0, 50, 0.34), -23), 2.0)), 'deep', 0.4)
@sound('inner_leave', 1, CALL, fade=0.6)
def _(n, i): return inside(mix((lev(whoosh(n, 2.0, 180, 1100, 0.6, 1.0), -21), 0), (lev(notes(n, (('G4', 0), ('C5', 0.3), ('E5', 0.6), ('A5', 0.9))), -28), 0.5), (lev(chord(('C3', 'G3', 'E4'), 2.8, 'a', 4, 0.8, 1.6, n), -25), 0.6), (lev(thud(n, 58, 0.5), -23), 1.35)), 'sky', 0.35)
@sound('weaver_rank', 1, CALL, fade=0.6)
def _(n, i): return halo(mix(*[(lev(knock((n, k), 150, 0.3, 0.13, 'wood', 1.0), -25), 0.42 * k) for k in range(3)], *[(lev(whoosh((n, k), 0.24, 700, 1800), -31), 0.42 * k + 0.2) for k in range(3)], *[(lev(pluck(hz(q), 2.8, 0.5, 2.4, (n, q)), -24), t) for q, t in (('A2', 0.0), ('E3', 0.42), ('A3', 0.84), ('C4', 1.26), ('E4', 1.33), ('A4', 1.40), ('C5', 1.47), ('E5', 1.54))], (lev(chord(('A3', 'E4'), 3.2, 'a', 4, 0.9, 1.6, n), -28), 1.2)), 0.3, 'sky', 2.6)

# ------------------------------------------------------------------------------------------------------------------ on the plane

@sound('rapids_start', 1, CALL, fade=0.5)
def _(n, i): return inside(mix((lev(pipe(hz('A2'), 1.6, 0.5, 0.18, 0.5, 0.002, n) + 0.6 * pipe(hz('E3'), 1.6, 0.5, 0.2, 0.5, 0.002, (n, 2)), -20), 0), (lev(whoosh(n, 2.2, 300, 1500, 0.75, 0.9), -23), 0.5), (lev(bubbles(n, 1.6, 40, 260, 1200, lambda t: t / 1.6), -30), 0.7), (shimmer(n, ('A5', 'E6', 'A6'), -30, 1.4, 0.1), 1.8)), 'sky', 0.3)
@sound('rapids_finish', 1, CALL, fade=0.6)
def _(n, i): return halo(mix((lev(splash(n, 0.8, 0.6), -24), 0), *[(lev(bell(hz(q), 2.4, 'kalimba', 1.9, 0.8, name=(n, k)), -23), 0.1 + t) for k, (q, t) in enumerate((('A4', 0), ('C5', 0.13), ('E5', 0.26), ('A5', 0.45), ('G5', 0.72), ('A5', 0.92)))], *[(lev(pluck(hz(q), 2.6, 0.5, 2.4, (n, q)), -25), 0.55) for q in ('A2', 'E3', 'C4')], (lev(chord(('A3', 'C4', 'E4'), 2.8, 'a', 4, 0.6, 1.6, n), -28), 0.6)), 0.3, 'sky', 2.4)
@sound('star_fall', 2, THING + 1, fade=0.6)
def _(n, i): d = 1.7; x = T(d); f = np.exp(np.interp(x, [0, d], [math.log(3300 + 300 * i), math.log(900)])); y = np.sin(TAU * np.cumsum(f) / SR) * line(d, (0, 0), (0.25, 1), (d, 0.15)) * (0.7 + 0.3 * wander(d, 0.03, (n, 'tw'))); return halo(mix((lev(y, -29), 0), (lev(whoosh(n, d, 1700, 420, 0.75, 0.7), -26), 0), (lev(burst(n, (90, 0.8, 0.4, 1.0), (420, 1.0, 0.15, 0.4)), -23), d), (shimmer(n, ('E6', 'C6', 'A5', 'E5'), -26, 2.4, 0.16), d + 0.03)), 0.4, 'sky', 2.6)
@sound('fair_rise', 1, BIG - 2, fade=1.0)
def _(n, i):
    """Lamps one after another, a bell, and a crowd that is suddenly there."""
    return halo(mix((lev(whoosh(n, 2.4, 180, 900, 0.6, 1.0), -24), 0), *[(lev(bell(hz(q), 1.6, 'chime', 1.2, 0.8, name=(n, k)), -26), 0.3 + 0.17 * k) for k, q in enumerate(('A5', 'C6', 'D6', 'E6', 'G6', 'A6'))], *[(lev(pluck(hz(q), 2.0, 0.6, 1.7, (n, q, t)), -22), t) for q, t in (('A2', 1.4), ('E4', 1.4), ('A4', 1.6), ('C5', 1.8), ('E5', 2.0), ('D3', 2.2), ('D5', 2.2), ('F5', 2.4), ('A2', 3.0), ('E5', 3.0), ('A5', 3.0))], (lev(bell(hz('A4'), 3.4, 'church', 3.0, 0.8, name=n), -22), 1.4), (lev(crowd(n, 3.2) * swell(3.2, 1.0, 1.4), -28), 1.2)), 0.25, 'sky', 2.6)
def crowd(name, d=4.0, k=7):
    """Many who talk at once, and not a word to be made out."""
    r = seed((name, 'crowd')); p = []
    for j in range(k):
        x = babble((name, 'cr', j), 12, ('soft', 'trade', 'old', 'small')[j % 4], 'she' if j % 2 else 'he', float(r.uniform(0.85, 1.15)), float(r.uniform(0.85, 1.1)), 0.3); x = np.concatenate([x, x[::-1], x, x])[:int(SR * d)]; p.append((lev(x, -24), 0.0, float(r.uniform(0.5, 1.0))))
    return lp(inside(mix(*p, d=d), 'hall', 0.8)[:int(SR * d)], 1500, 1)
@sound('night_turn', 1, THING, fade=0.8)
def _(n, i): return halo(mix((lev(bell(hz('D3'), 4.6, 'bowl', 4.2, 0.6, 0.002, 0.1, n), -24), 0), (lev(wind(n, 3.6, 360, 0.6, 0.6) * swell(3.6, 1.2, 1.6), -26), 0), (shimmer(n, ('D6', 'A5', 'F5', 'E5'), -31, 2.8, 0.4), 0.6)), 0.35, 'sky', 2.8)
@sound('ruin_enter', 2, THING, fade=0.5)
def _(n, i): return inside(mix((lev(breath(n, 2.6, 'out', 300, 1.5), -25), 0), (lev(crumbs(n, 18, 1.4, 500, 2600, 0.006), -32), 0.2), (lev(chord((('D3', 'Ab3'), ('E3', 'Bb3'))[i], 2.8, 'u', 3, 1.0, 1.4, n, 0.12), -29), 0.3)), 'crypt', 0.45)
@sound('riddle_step', 5, THING - 1)
def _(n, i): return halo(mix((lev(knock(n, 300, 0.4, 0.1, 'wood', 0.8), -29), 0), (lev(bell(hz(('A4', 'C5', 'D5', 'E5', 'G5')[i]), 2.4, 'kalimba', 1.9, 0.8, name=n), -24), 0.01), (lev(bell(hz(('A5', 'C6', 'D6', 'E6', 'G6')[i]), 1.8, 'glass', 1.4, 0.6, name=n), -33), 0.05)), 0.3, 'hall', 1.8)
@sound('riddle_wrong', 2, THING)
def _(n, i): return inside(mix((lev(knock(n, 150, 0.3, 0.16, 'wood', 1.0), -23), 0), (lev(bell(hz('Eb4'), 1.4, 'kalimba', 0.9, 0.5, 0.01, name=n), -27), 0.01), (lev(bell(hz('D4'), 1.4, 'kalimba', 0.9, 0.5, 0.01, name=(n, 2)), -28), 0.10), (lev(creak(n, 0.5, 34, 18, ((260, 9), (600, 9))), -29), 0.2)), 'hall', 0.3)
@sound('riddle_solved', 1, CALL, fade=0.6)
def _(n, i): return halo(mix(*[(lev(bell(hz(q), 2.4, 'kalimba', 1.9, 0.8, name=(n, k)), -23), 0.12 * k) for k, q in enumerate(('A4', 'C5', 'D5', 'E5', 'G5', 'A5'))], (lev(burst(n, (90, 0.8, 0.5, 1.0), (380, 0.9, 0.2, 0.5)), -23), 0.85), (lev(creak(n, 1.4, 12, 22, ((170, 8), (380, 9), (800, 9)), 0.4), -25), 0.7), (lev(whoosh(n, 1.6, 240, 700, 0.5, 0.9), -27), 0.8), (lev(chord(('A3', 'E4'), 2.6, 'a', 4, 0.7, 1.4, n), -28), 0.7)), 0.28, 'hall', 2.2)
@sound('maze_enter', 1, CALL - 1, fade=0.6)
def _(n, i): return inside(mix((lev(cloth(n, 1.6, 0.6), -24), 0), (lev(creak(n, 1.6, 11, 20, ((200, 9), (470, 9), (1000, 8)), 0.5), -25), 0.1), (lev(whispered(babble(n, 9, 'soft', 'she', 1.0, 1.0)), -28), 0.5), (lev(reverse(whispered(babble((n, 2), 9, 'soft', 'he', 1.0, 1.0))), -30), 0.7), (lev(chord(('B2', 'F3'), 3.0, 'o', 3, 1.2, 1.4, n), -28), 0.4)), 'far', 0.4)
@sound('maze_whisper', 6, SMALL, fade=0.2)
def _(n, i): x = babble(n, 6 + i % 3, ('soft', 'small', 'old')[i % 3], 'she' if i % 2 else 'he', (1.0, 0.8, 1.15)[i % 3], 1.0); return inside(lp(add(lev(x, -30), lev(whispered(x), -27)), (900, 1500, 700)[i % 3], 1), 'far', 0.6)
@sound('maze_stir', 3, THING - 1)
def _(n, i): return inside(mix((lev(creak(n, 0.9, 16, 30, ((240, 9), (560, 9), (1250, 9)), 0.45), -26), 0), (lev(cloth(n, 0.8, 0.7), -26), 0.1), (lev(tear(n, 0.4, 0.8), -34), 0.4)), 'far', 0.3)
@sound('maze_shift', 2, CALL)
def _(n, i): return inside(mix((lev(cloth(n, 1.5, 0.7), -22), 0), (lev(creak(n, 1.5, 9, 17, ((150, 8), (340, 9), (760, 8)), 0.5), -22), 0), (lev(burst(n, (70, 0.8, 0.5, 1.0), (280, 0.9, 0.2, 0.5)), -20), 1.3), (lev(whoosh(n, 1.2, 200, 700, 0.8, 1.0), -25), 0.2), *[(lev(tear((n, k), 0.16, 0.6), -32), 0.2 + 0.36 * k) for k in range(3)]), 'far', 0.35)
@sound('maze_heart', 1, CALL, fade=0.7)
def _(n, i): return halo(mix(*[(lev(pluck(hz(q), 2.6, 0.45, 2.2, (n, q, t)), -25), t) for q, t in (('E4', 0), ('D4', 0.3), ('C4', 0.6), ('A3', 0.95), ('E3', 1.3), ('A2', 1.7))], (lev(tear(n, 1.5, 0.3), -34), 0), (lev(breath(n, 1.6, 'out', 700), -30), 1.2), (lev(chord(('A3', 'C4', 'E4'), 3.4, 'u', 4, 1.0, 1.8, n), -26), 1.5), (lev(heart(n, 0, 56, 0.3), -26), 1.9)), 0.35, 'dream', 2.6)
@sound('veil_turn', 2, THING, fade=0.5)
def _(n, i): return halo(mix((lev(whoosh(n, 1.3, 1000, 320, 0.4, 0.9), -26), 0), (lev(cloth(n, 1.0, 0.5), -28), 0), (lev(notes(n, (('B4', 0), ('A4', 0.25), ('E4', 0.5)), 'glass', 2.0), -28), 0.1)), 0.35, 'sky', 2.0)
@sound('first_bridge', 1, CALL, fade=0.8)
def _(n, i): return halo(mix(*[(lev(pluck(hz(q), 2.8, 0.5, 2.4, (n, k)), -25), 0.17 * k) for k, q in enumerate(('A2', 'E3', 'A3', 'B3', 'C4', 'E4', 'G4', 'A4', 'B4', 'C5', 'E5', 'A5'))], (lev(tear(n, 1.6, 0.1), -36), 0), (lev(chord(('A3', 'E4', 'C5'), 4.4, 'a', 4, 1.6, 2.0, n), -25), 0.8), (lev(low(n, 1.6, 48), -26), 2.0)), 0.35, 'sky', 3.0)
@sound('invasion_begins', 1, BIG, fade=0.8)
def _(n, i):
    from .kit import beast
    return inside(mix((lev(shaped(thud(n, 36, 3.6, 0.6), 0.4, 1.0), -18), 0), (lev(beast(n, 3.0, 38, 3.0, 0.4, 0.4) * swell(3.0, 1.0, 1.0), -19), 0.6), (lev(add(*[pipe(hz(q) * (1 + 0.004 * k), 3.4, 0.35, 0.5, 0.9, 0.002, (n, q)) for k, q in enumerate(('E2', 'Bb2', 'E3'))]), -19), 0.8), (lev(bell(hz('E2'), 6.0, 'church', 5.0, 0.9, 0.003, 0.002, n), -20), 2.6), (lev(heart(n, 0, 48, 0.32), -22), 2.7), (lev(tear(n, 0.9, 1.0), -27), 2.5)), 'deep', 0.35)
@sound('invasion_ends', 1, CALL + 1, fade=1.0)
def _(n, i): return halo(mix((lev(breath(n, 2.6, 'out', 420, 1.4), -25), 0), (lev(chord(('C3', 'G3', 'E4'), 4.4, 'a', 5, 1.2, 2.0, n), -22), 0.3), (lev(notes(n, (('E5', 0), ('G5', 0.4), ('C6', 0.8), ('B5', 1.3), ('G5', 1.8)), 'celesta', 2.4), -24), 0.7), *[(lev(piano(hz(q), 4.4, 0.4, name=(n, q)), -26), 0.6) for q in ('C2', 'G2', 'E3')]), 0.35, 'sky', 3.0)
@sound('double_runs', 1, THING)
def _(n, i): return inside(mix((lev(whoosh(n, 0.6, 400, 1700, 0.4), -23), 0), *[(lev(foot((n, k)), -25 - 1.5 * k), 0.08 + 0.17 * k) for k in range(6)], (lev(reverse(whispered(babble(n, 2, 'sly', 'he'))), -30), 0)), 'far', 0.3)
@sound('double_won', 1, THING + 1, fade=0.4)
def _(n, i): return halo(mix(*[(lev(bell(hz(q), 1.8, 'kalimba', 1.4, 0.8, name=(n, k)), -23), 0.11 * k) for k, q in enumerate(('E5', 'G5', 'A5', 'C6', 'E6'))], (lev(breath(n, 0.9, 'out', 1300), -30), 0.2)), 0.35, 'dream', 1.8)
@sound('double_lost', 1, THING, fade=0.4)
def _(n, i): return halo(mix(*[(lev(bell(hz(q), 2.2, 'glass', 1.8, 0.7, 0.004, name=(n, k)), -26), 0.24 * k) for k, q in enumerate(('C6', 'A5', 'F5', 'E5'))], (lev(whispered(babble(n, 3, 'sly', 'he', 1.0, 1.2)), -28), 0.2), (lev(breath(n, 1.4, 'out', 800), -29), 0.4)), 0.35, 'far', 1.8)
@sound('source_veil', 1, THING, fade=0.5)
def _(n, i): return inside(mix((lev(splash(n, 0.7, 0.9), -25), 0), (lev(bubbles(n, 1.6, 16, 160, 520), -27), 0.1), (lev(whoosh(n, 1.4, 700, 220, 0.3, 1.0), -25), 0), (lev(chord(('D3', 'A3'), 2.4, 'u', 4, 0.6, 1.4, n), -28), 0.2)), 'deep', 0.35)
@sound('source_deeper', 2, THING, fade=0.8)
def _(n, i): return inside(mix((lev(wind(n, 3.4, 300, 0.4, 0.8) * swell(3.4, 1.0, 1.4), -28), 0), (lev(bubbles(n, 3.0, 12, 200, 900), -28), 0.2), (lev(bell(hz(('D4', 'A3')[i]), 3.2, 'bowl', 3.0, 0.5, 0.003, 0.15, n), -27), 0.4)), 'well', 0.5)

# ------------------------------------------------------------------------------------------------------------------ in the nest

@sound('maw_opens', 1, BIG, fade=0.5)
def _(n, i):
    from .kit import beast
    return inside(mix((lev(creak(n, 1.8, 7, 14, ((90, 6), (210, 7), (480, 8)), 0.5), -19), 0), (lev(squelch(n, 1.2, 160), -21), 0.3), (lev(beast(n, 2.2, 34, 3.1, 0.4, 0.6) * swell(2.2, 0.8, 0.8), -18), 0.7), (lev(breath(n, 2.4, 'out', 260, 1.8), -22), 1.0), (lev(low(n, 1.6, 38), -20), 0.9)), 'hall', 0.35)
@sound('nest_crumbles', 4, CALL)
def _(n, i): return inside(mix((lev(burst(n, (80, 0.8, 0.45, 1.0), (300, 0.9, 0.2, 0.7), (1100, 1.0, 0.1, 0.35)), -19), 0), (lev(crumbs(n, 34, 1.0, 400, 2400, 0.01), -24), 0.05), (lev(scatter(n, 6, 0.9, lambda k: bone(k, float(seed(k).uniform(260, 800)), 0.7), thin=1.2), -25), 0.1), (lev(whoosh(n, 1.2, 700, 200, 0.3, 1.0), -27), 0.4)), 'sky', 0.25)
@sound('seam_tears', 3, CALL + 1)
def _(n, i): return inside(mix((lev(tear(n, 0.55, 1.0), -20), 0), (lev(squelch(n, 0.5, 220), -20), 0.05), *[(lev(pluck(hz(q), 0.7, 0.9, 0.5, (n, q)), -25), 0.12 * k) for k, q in enumerate(('E2', 'D2', 'B1'))], (lev(low(n, 0.9, 46), -21), 0.4)), 'well', 0.3)

# ------------------------------------------------------------------------------------------------------------------ what one hears in a dream, far off, and never finds: each of them something everybody knows

def bark(name, f=580): x = T(0.16); g = line(0.16, (0, f), (0.04, f * 1.25), (0.16, f * 0.67)); return throat(cords(g, 0.16, 0.127, 0.79, 0.3, 0.64, name), [(0, 'o'), (0.05, 'a'), (0.16, 'u')], 1.14) * line(0.16, (0, 0), (0.012, 1), (0.08, 0.7), (0.16, 0))
def far(x, wet=0.8, cut=1700, kind='far'): return inside(lp(x, cut, 1), kind, wet)
@sound('far_things', 14, TINY + 2, fade=0.5)
def _(n, i):
    r = seed(n)
    if i == 0: x = mix(*[(mix(*[(bell((1174, 1396)[k % 2], 0.25, 'chime', 0.3, 1.0, name=(n, k % 2)), k * 0.045) for k in range(22)]), 2.3 * j) for j in range(2)])                               # a telephone two rooms away
    elif i == 1: x = mix(*[(creak((n, k), 0.66, 88 if k % 2 else 66, 66 if k % 2 else 88, ((1247, 34), (2867, 34), (3097, 34)), 0.3), 1.25 * k, 1.0 - 0.10 * k) for k in range(5)])                             # a swing
    elif i == 2: x = mix((lev(add(*[pipe(hz(q), 2.6, 0.3, 0.3, 0.6, 0.002, (n, q)) for q in ('C4', 'Eb4', 'Gb4', 'A4')]), -20), 0), (lev(add(*[pipe(hz(q), 1.0, 0.3, 0.2, 0.5, 0.002, (n, q, 2)) for q in ('C4', 'Eb4', 'Gb4', 'A4')]), -22), 3.0))   # a train that calls at night
    elif i == 3: x = mix(*[(foot((n, k), (110, 0.8, 0.14, 1.0), (300, 0.9, 0.08, 0.4)), 0.62 * k * float(r.uniform(0.95, 1.05)), 1.0) for k in range(6)]); x = lp(x, 420, 2)                         # someone walks overhead
    elif i == 4: x = add(faster(babble(n, 2, 'small', 'she', 0.95, 1.7, ipa='ˈɑːniː!'), 1.0))                                                                                                     # someone is called in from the yard
    elif i == 5: x = mix(*[(piano(hz(q), 2.6, 0.3, name=(n, k)), 0.42 * t, 0.9) for k, (q, t) in enumerate((('E5', 0), ('G5', 1), ('E5', 2), ('D5', 3), ('C5', 5), ('A4', 6), ('C5', 7), ('D5', 8)))])   # somebody practises the tune
    elif i == 6: x = mix(*[(bark((n, k), 580 + 20 * (k % 2)), t, 1.0) for k, t in enumerate((0, 0.42, 1.75, 2.15, 2.6))])                                                       # a dog
    elif i == 7: x = mix(*[(bell(hz('C4'), 3.0, 'church', 3.0, 0.8, name=n), 1.6 * k, 1.0 - 0.1 * k) for k in range(3)])                                                                            # a bell tower
    elif i == 8: x = mix((creak(n, 1.0, 26, 48, ((420, 10), (980, 11), (2100, 10))), 0), (knock(n, 140, 0.4, 0.16, 'wood', 1.0), 1.25, 1.6))                                                         # a door
    elif i == 9: x = lp(hp(mix((noise(4.0, n, 300, 5000) * 0.05, 0), (babble(n, 14, 'trade', 'he', 0.95, 1.0), 0.3, 1.0), d=4.0), 420), 2600, 1)                                                      # a wireless in an empty kitchen
    elif i == 10: x = mix(*[(babble((n, k), 6, 'small', 'she', 0.55 + 0.05 * k, 0.76, ipa='hˈɛ hɛ hɛ.'), t, 0.8) for k, t in enumerate((0, 0.8, 1.2))], (foot((n, 9)), 1.8, 0.4), (foot((n, 10)), 2.05, 0.4))     # children, running away
    elif i == 11: x = mix(*[(pour((n, k), 0.8, 300, 520), 0.0, 0.8) for k in range(1)], (clink(n, 1900, -24), 1.2), (clink((n, 2), 2300, -26), 1.5), (knock(n, 500, 0.4, 0.06, 'wood', 0.5), 2.1, 0.7))   # someone is at the sink
    elif i == 12: x = mix((lev(add(*[strings(hz(q), 3.8, 3, 0.5, 0.9, 1.4, (n, q)).mean(axis=0) for q in ('A3', 'C4', 'E4')]), -22), 0), (lev(crowd(n, 3.6), -28), 0.2))                                 # music from a lit window
    else: x = mix(*[(whoosh((n, k), 1.9, 160, 420, 0.5, 1.0), 1.7 * k) for k in range(3)])                                                                                                          # the sea
    return far(x, 0.9, (1500, 1900, 1500, 600, 1900, 1700, 1300, 1700, 1400, 1900, 1900, 1500, 1300, 800)[i])

# ------------------------------------------------------------------------------------------------------------------ the crypt, and lights that go out

@sound('seal_open', 1, BIG - 1, fade=0.8)
def _(n, i):
    """Stone that has not moved for as long as there has been stone: it grinds, the chains run out, and what is under it breathes in."""
    from .dread import plate
    d = 3.4; g = paint(d, lambda t, f: (hum(f, 312, 0.43) + 0.23 * hum(f, 1060, 0.43) + 0.12 * hum(f, 3120, 0.43) + 0.5 * hum(f, 120, 0.6)) * np.interp(t, [0, 0.3, 2.7, 3.0, d], [0, 1, 0.9, 0.2, 0]), (n, 'grind'), 512) * (0.2 + 0.8 * wander(d, 0.010, (n, 'catch'))) * (0.5 + 0.5 * wander(d, 0.21, (n, 'stick')))
    return inside(mix((lev(g, -17), 0), (lev(creak(n, 2.6, 7, 11, ((95, 7), (210, 8), (480, 8)), 0.5), -22), 0.2), (lev(chain(n, 2.0, 22, 1900), -25), 0.7), (lev(burst(n, (46, 0.6, 1.1, 1.0), (150, 0.8, 0.5, 0.7), (800, 1.0, 0.12, 0.3)), -15), 2.9), (lev(crumbs((n, 'on'), 50, 2.8, 400, 2600, 0.008), -24), 0.2), (lev(crumbs(n, 30, 1.4, 400, 2600, 0.01), -28), 2.95), (lev(breath(n, 2.6, 'in', 300, 1.7), -23), 3.3), (lev(prayer(n, 5), -30), 4.4)), 'crypt', 0.4)
@sound('light_dies', 3, THING, fade=0.3)
def _(n, i): return inside(mix((lev(breath(n, 0.22, 'out', 1500), -25), 0), (lev(paint(0.7, lambda t, f: hum(f, 4600 - 2600 * t, 0.6) * np.exp(-6 * t), (n, 'hiss')), -29), 0.08), (lev(reverse(bell(hz(('E5', 'D5', 'B4')[i]), 0.6, 'glass', 0.7, 0.7, name=n)), -29), 0), (lev(thud(n, 52, 0.45, 0.8), -23), 0.55), (lev(whispered(babble(n, 2, 'sly', 'he', 1.2, 0.8)), -34), 0.6)), 'far', 0.4)
