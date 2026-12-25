"""The sounds of false mornings: the thread that rings when something wrong is found, the picture that comes apart at its seams, a cock that crows for nobody, the coin, the one who
lives instead of you, and the halls made of one's own house. What is one's own there (steps, doors, beasts) is the game's own and is not made here: it is only played at the wrong time."""
from .foley import *
from .speech import *
from .made import *
from .life import L, dust, heart, foot
from .things import shimmer, click, clink
from .dreams import notes, chord, under, out_of, far
from .air import S, both, gale, bed_, hold, strewn, spread

METAL = [(1, 1.0, 1.0), (1.73, 0.55, 0.7), (2.61, 0.6, 0.5), (3.94, 0.35, 0.35), (5.4, 0.22, 0.25), (7.3, 0.12, 0.16)]            # a small thick disc of silver: nothing in it agrees with anything

def coin(name, f=2750, d=0.9, t60=0.7, bright=1.0):
    r = seed((name, 'coin')); return modes(d, [(f * k * r.uniform(0.992, 1.008), a * bright ** i * r.uniform(0.8, 1.2), t60 * l) for i, (k, a, l) in enumerate(METAL)], 0.0005, name)
def turning(x, rate, deep=0.6):
    """A disc that turns: twice in every turn its face is towards the ear. rate, turns a second (a number or a line)."""
    n = len(x); g = np.broadcast_to(np.asarray(rate, float), (n,)) if np.ndim(rate) == 0 else fit(np.asarray(rate, float), n); return x * (1 - deep + deep * np.abs(np.cos(math.pi * np.cumsum(g) / SR)) ** 1.5)
def board(name, f=300, db=-28, t60=0.07): return lev(knock((name, 'board'), f, 0.5, t60, 'wood', 0.7), db)

# ------------------------------------------------------------------------------------------------------------------ what tells one that one is asleep

@sound('waking_stitch', 4, THING - 2, fade=0.4)
def _(n, i):
    """A needle goes through cloth, and the thread is drawn after it until it is tight and rings. Always the same note: how high it is played says how many have been found."""
    f = hz('E4'); return halo(mix((lev(add(tick(n, 2300, 9000, 0.003), cloth(n, 0.15, 0.5) * 0.7), -33), 0), (lev(paint(0.24, lambda t, q: hum(q, 1700 + 5600 * t, 0.4) * np.sin(math.pi * np.clip(t / 0.22, 0, 1)) ** 1.5, (n, 'draw'), 256), -33), 0.02),
        (lev(pluck(f, 2.4, 0.5 + 0.06 * i, 2.2, n), -23), 0.21), (lev(bell(f * 2, 2.2, 'musicbox', 1.7, 0.5, name=n), -31), 0.21), (lev(pluck(f * (1.5, 2.0, 1.5, 3.0)[i], 1.8, 0.35, 1.3, (n, 'by')), -34), 0.25)), 0.28, 'dream', 1.6)
@sound('waking_check', 2, THING - 1, fade=0.5)
def _(n, i):
    """So it is that. A breath caught, two notes that answer the first of the tune, and the cloth of the dream gives a little."""
    return halo(mix((lev(breath(n, 0.42, 'in', 1250), -31), 0), (lev(notes(n, (('A4', 0), ('E5', 0.17, 0.9), (('B5', 'A5')[i], 0.40, 0.7)), 'kalimba', 1.7), -23), 0.3), (lev(pluck(hz('A3'), 2.2, 0.4, 2.0, n), -28), 0.3), (lev(cloth(n, 0.7, 0.8), -35), 0.55)), 0.32, 'dream', 1.8)
@sound('waking_seams', 1, BIG - 1, fade=0.7)
def _(n, i):
    """The picture lets go: first one thread, then many, then the whole cloth, and behind it there is a room with the window open."""
    r = seed(n); d = 3.0; snaps = [(lev(add(pluck(hz(q), 0.7, 0.8, 0.5, (n, k)), tick((n, k), 1800, 9000, 0.004) * 0.8), -26 - 0.4 * k), 0.03 + t) for k, (q, t) in enumerate((('E5', 0), ('B4', 0.42), ('D5', 0.70), ('A4', 0.92), ('E4', 1.08), ('G4', 1.20), ('B3', 1.31), ('D4', 1.40), ('A3', 1.50)))]
    rip = tear(n, d, 0.55) * line(d, (0, 0.05), (0.8, 0.35), (1.6, 1), (2.4, 0.8), (d, 0)); deep = faster(tear((n, 2), 1.6, 0.9), 0.5)
    fall = mix(*[(cloth((n, 'fall', k), 0.7 + 0.1 * k, 0.6), 1.5 + 0.27 * k + float(r.uniform(0, 0.1)), 0.6 + 0.1 * k) for k in range(5)])
    return inside(mix(*snaps, (lev(rip, -19), 0.0), (lev(deep, -24), 0.7), (lev(fall, -23), 0), (lev(whoosh(n, 2.2, 170, 760, 0.65, 1.0), -24), 1.0), (lev(low(n, 1.1, 46), -24), 1.55), (lev(wind(n, 2.4, 620, 0.4, 0.8) * swell(2.4, 1.0, 1.2), -33), 1.9), (lev(breath(n, 1.0, 'in', 900), -31), 2.5)), 'room', 0.2)
def low(name, t60=0.9, f=48, g=0.6): return thud((name, 'low'), f, t60, 0.8) * g

@sound('waking_lucid', 1, CALL - 1, fade=0.9)
def _(n, i):
    """All of it stops: the clock is heard to slow down and stand, one's heart gives one blow, and what is left is one long thin note with nothing moving under it."""
    d = 3.5; t = [0.0, 0.10, 0.22, 0.37, 0.57, 0.86]; f = hz('E6'); x = T(d)
    glass = sum(a * np.sin(TAU * f * k * (1 + b) * x + p) for k, a, b, p in ((1, 1, 0, 0), (1, 0.7, 0.0011, 1), (0.5, 0.8, 0.0004, 2), (1.5, 0.35, -0.0006, 0.5), (2.76, 0.10, 0.0009, 1.5))) * line(d, (0, 0), (0.5, 0.05), (1.3, 1), (2.4, 0.8), (d, 0))
    return halo(mix((lev(reverse(whoosh(n, 1.1, 260, 1900, 0.25, 0.9)), -23), 0), *[(lev(knock((n, k), 2100 - 130 * k, 0.85, 0.018, 'wood', 0.05), -30 + k), q) for k, q in enumerate(t)], (lev(heart(n, 0, 50, 0.32), -19), 0.98), (lev(glass, -27), 0.5), (lev(chord(('A2', 'E3'), 2.8, 'u', 4, 1.0, 1.5, n), -30), 0.9)), 0.25, 'dream', 0.6)
@sound('waking_lucid_end', 1, CALL - 2, fade=0.4)
def _(n, i):
    """And goes on from where it stood: everything that was about to move moves at once."""
    t = [0.42, 0.62, 0.78, 0.91, 1.02, 1.12]; return inside(mix((lev(reverse(bell(hz('E6'), 0.7, 'glass', 0.7, 0.6, name=n)), -30), 0), (lev(whoosh(n, 1.0, 300, 2000, 0.45, 0.9), -22), 0.2), (lev(heart(n, 0, 58, 0.24), -21), 0.55), *[(lev(knock((n, k), 1700 + 110 * k, 0.85, 0.018, 'wood', 0.05), -31), q) for k, q in enumerate(t)], (lev(breath(n, 0.8, 'out', 950), -29), 0.75)), 'room', 0.22)

def crow(name, f=684.0, long=0.78, beats=26.1):
    """A cock: two short calls, one that climbs, and a long one that breaks as it comes down. The throat is a small one of horn, open wide, and nearly half of what comes out of it is torn air."""
    r = seed(name); p = []; t = 0.0; form = ((1752, 163, 0), (2986, 260, -7.5), (5319, 420, -6.4), (7184, 600, -16.4)); g = lambda o: [(q * (0.62 + 0.38 * o), w * (1.35 - 0.35 * o), a - 10 * (1 - o)) for q, w, a in form]
    for k, (d, shape, (a, b, c), loud, rest) in enumerate(((0.17, ((0, 0.62), (0.03, 0.95), (0.11, 1.02), (0.17, 0.80)), (0.3, 0.8, 0.3), 0.55, 0.07), (0.12, ((0, 0.90), (0.03, 1.15), (0.12, 0.95)), (0.4, 0.8, 0.4), 0.65, 0.05),
            (0.36, ((0, 0.90), (0.05, 1.25), (0.22, 1.50), (0.36, 1.32)), (0.4, 1.0, 0.8), 1.0, 0.02), (long, ((0, 1.28), (0.06, 1.46), (long * 0.35, 1.36), (long * 0.7, 1.05), (long, 0.60)), (0.8, 1.0, 0.25), 0.95, 0.0))):
        v = cords(f * line(d, *shape) * (1 + 0.02 * wander(d, 0.04, (name, k, 'q'), -1, 1)), d, 0.189, 0.38 * (1.0 if k < 3 else 1.3), 0.298, 0.762, (name, k)); torn = noise(d, (name, k, 'torn'), 700, 8000, 0.3) * (0.3 + 1.4 * wander(d, 0.012, (name, k, 't')) ** 2) * 0.30
        m = 0.307 * (0.5 if k < 2 else 1.0) * (line(d, (0, 0.3), (d * 0.6, 0.7), (d, 1)) if k == 3 else 1.0); beat = 1 - m * (0.5 + 0.5 * np.sin(TAU * np.cumsum(beats * (1 + 0.15 * wander(d, 0.1, (name, k, 'b'), -1, 1))) / SR)) ** 1.5
        y = throat((v + torn) * beat, [(0, g(a)), (d * 0.35, g(b)), (d, g(c))], 1.0, 0.97) * line(d, (0, 0), (0.010, 1), (d * (0.75 if k < 3 else 0.55), 0.9), (d, 0))
        p.append((warm(eq(y, ('peak', 1500, 4, 0.8), ('peak', 3000, 5, 0.9), ('low', 600, -14)), 2.435, 0.05), t, loud)); t += d + rest * float(r.uniform(0.8, 1.3))
    return mix(*p)
@sound('waking_rooster', 3, CALL, fade=0.25)
def _(n, i): return inside(crow(n, (684, 660, 704)[i], (0.78, 0.88, 0.72)[i], (26.1, 24.6, 27.4)[i]), 'sky', 0.26)

# ------------------------------------------------------------------------------------------------------------------ the coin

@sound('waking_coin_toss', 3, SMALL + 1, fade=0.2)
def _(n, i): d = 1.0; return inside(mix((lev(add(tick(n, 1500, 7000, 0.004), burst(n, (380, 0.9, 0.03, 1.0))), -31), 0), (lev(turning(coin(n, 2650 + 90 * i, d, 0.95, 0.9), line(d, (0, 13), (d, 9))), -25), 0.004), (lev(whoosh(n, 0.45, 900, 2600, 0.4, 0.4), -38), 0.02)), 'close', 0.3)
@sound('waking_coin_fall', 4, SMALL + 1, fade=0.15)
def _(n, i):
    """It strikes, leaps, strikes again sooner, and rattles down flat."""
    r = seed(n); t = 0.0; gap = float(r.uniform(0.19, 0.25)); p = []; k = 0; keep = float(r.uniform(0.60, 0.68))
    while gap > 0.028: p += [(lev(coin((n, k), 2500 + 110 * i + 60 * (k % 3), 0.5, 0.30 * 0.86 ** k + 0.05), -23 - 1.5 * k), t), (board((n, k), 330 + 40 * i, -27 - 1.7 * k, 0.05), t)]; t += gap; gap *= keep; k += 1
    d = 0.34; roll = turning(coin((n, 'flat'), 2300 + 90 * i, d, 0.5, 0.8), line(d, (0, 17), (d, 34)), 0.9) * line(d, (0, 1), (d, 0)); return inside(mix(*p, (lev(roll, -30), t), (lev(grains(d, lambda q: 40 + 90 * q, lambda a, q: tick((n, round(q, 4)), 1200, 5200, 0.003), (n, 'rat')) * line(d, (0, 1), (d, 0)), -34), t)), 'room', 0.16)
@sound('waking_coin_edge', 2, SMALL + 2, fade=0.7)
def _(n, i):
    """It strikes, leaps once, and does not fall: it turns on its edge, and the turning does not slow."""
    d = 2.9; e = line(d, (0, 0), (0.12, 1), (1.7, 0.85), (d, 0)); rub = ring(noise(d, (n, 'rub'), 900, 9000), 2650, 14) + ring(noise(d, (n, 'rub2'), 900, 9000), 4620, 12) * 0.5 + paint(d, lambda t, f: hum(f, 420, 0.8), (n, 'wood'), 512) * 0.8; spin = 5.6 + 0.4 * i
    return halo(mix((lev(coin(n, 2700, 0.6, 0.35), -24), 0), (board(n, 340, -28), 0), (lev(coin((n, 2), 2600, 0.7, 0.4), -26), 0.21), (lev(turning(rub, spin, 0.85) * e, -28), 0.24), (lev(turning(coin((n, 3), 2560, d, 4.0, 0.7), spin, 0.7) * e, -29), 0.24), (lev(bell(hz('B5'), 3.0, 'bowl', 2.8, 0.4, 0.0016, 0.5, n), -33), 0.7)), 0.35, 'dream', 1.6)
@sound('waking_coin_pillow', 3, SMALL, fade=0.12)
def _(n, i): return inside(mix((lev(cloth(n, 0.34, 0.85), -26), 0), (lev(puff(n, 0.24, 300, 0.12), -29), 0.05), (lev(lp(coin(n, 2350 + 120 * i, 0.4, 0.16, 0.5), 3800, 1), -33), 0.15), (board(n, 190, -34, 0.06), 0.16)), 'close', 0.3)

# ------------------------------------------------------------------------------------------------------------------ the one who lives instead of you

def me(name, ipa, deeper=1.0, slow=1.0, shut=0.0): return babble(name, 1, 'soft', 'he', deeper, slow, shut=shut, ipa=ipa)                            # (he has no voice of his own; what is heard of him is a throat, half a tone too low)

@sound('waking_wary', 3, THING - 1, fade=0.2)
def _(n, i):
    """Somebody stops in the middle of what they were doing, and listens."""
    return inside(mix((lev(cloth(n, 0.16, 0.5, 0.03), -29), 0), (lev(foot(n), -31), 0.02), (lev(breath(n, 0.34, 'in', 1500), -25), 0.10), (lev(reverse(pluck(hz(('D3', 'Eb3', 'C#3')[i]), 0.9, 0.35, 0.9, n)), -30), 0.0), (lev(strings(hz(('D3', 'Eb3', 'C#3')[i]), 1.3, 3, 0.5, 0.4, 0.8, n).mean(axis=0), -34), 0.45)), 'room', 0.2)
@sound('waking_seen', 2, CALL - 2, fade=0.5)
def _(n, i):
    """Your eyes have met. It is as if a stair were missing."""
    return inside(mix((lev(reverse(whispered(me(n, ('ˈɑː.', 'ˈʌː.')[i], 1.06))), -28), 0), (lev(thud(n, 47, 0.7, 0.8), -18), 0.36), (lev(burst(n, (240, 0.9, 0.14, 1.0), (900, 0.9, 0.05, 0.3)), -26), 0.36), (lev(notes(n, (('E5', 0), ('Eb5', 0.0, 0.8), ('Bb4', 0.02, 0.5)), 'glass', 1.6), -30), 0.37), (lev(whoosh(n, 1.1, 900, 170, 0.2, 1.0), -25), 0.45), (lev(heart(n, 0, 60, 0.24), -26), 1.0)), 'room', 0.22)
@sound('waking_apart', 3, THING, fade=0.5)
def _(n, i):
    """He was sewn, and the thread runs out of him: all of it, from the top down."""
    r = seed(n); q = ('E5', 'D5', 'B4', 'A4', 'G4', 'E4', 'D4', 'A3'); p = [(lev(pluck(hz(a), 0.6, 0.6, 0.45, (n, a)), -29 + 0.5 * k), 0.05 + 0.075 * k * float(r.uniform(0.85, 1.15))) for k, a in enumerate(q)]
    return halo(mix(*p, (lev(tear(n, 0.75, 0.15), -29), 0), (lev(cloth(n, 0.8, 0.7), -26), 0.35), (lev(breath(n, 0.9, 'out', 760), -31), 0.3)), 0.25, 'dream', 1.4)
@sound('waking_held', 4, SMALL + 1)
def _(n, i):
    """A door that is not locked, and does not open: the handle goes down, the leaf knocks in its frame, and that is all."""
    r = seed(n); f = (125, 138, 118, 131)[i]; c = 2 + i % 2; g = float(r.uniform(0.092, 0.112)); latch = lambda k, h, t, db: lev(knock((n, 'latch', k), h, 0.8, t, 'wood', 0.1), db)
    leaf = [x for k in range(c) for x in ((lev(knock((n, 'leaf', k), f, 0.4, 0.13, 'wood', 1.0), -24 - 2 * k), 0.09 + g * k), (lev(burst((n, 'b', k), (156, 0.9, 0.06, 1.0), (470, 0.9, 0.03, 0.5)), -20 - 2 * k), 0.09 + g * k))]
    return inside(mix((latch(1, 1926, 0.02, -28.5), 0), (latch(2, 1540, 0.025, -28.5), 0.035), *leaf, (lev(creak(n, 0.16, 82, 122, ((520, 10), (1250, 11), (2300, 10))), -32.7), 0.10), (latch(3, 1350, 0.03, -29.5), 0.12 + g * c)), 'room', 0.16)

# ------------------------------------------------------------------------------------------------------------------ the second face

@sound('waking_face_throw', 2, SMALL + 1)
def _(n, i): return inside(mix((lev(whoosh(n, 0.42, 420, 1500, 0.45, 0.6), -25), 0), (lev(cloth(n, 0.3, 0.4), -30), 0.05), *[(lev(whoosh((n, k), 0.10, 700, 1500, 0.5, 0.45), -31 - k), 0.14 + 0.085 * k) for k in range(3)]), 'close', 0.25)
@sound('waking_face_stand', 2, THING - 1, fade=0.3)
def _(n, i):
    """Wood comes down on the ground, clothes fill out from within, and somebody draws your breath."""
    return inside(mix((lev(knock(n, 540, 0.5, 0.07, 'wood', 0.5), -26), 0), (lev(knock((n, 2), 610, 0.4, 0.05, 'wood', 0.3), -32), 0.10), (lev(reverse(cloth(n, 0.55, 0.6)), -25), 0.12), (lev(puff(n, 0.3, 360, 0.2), -28), 0.55), (lev(breath(n, 0.5, 'in', 1050), -28), 0.62), (lev(hummed([((98, 104)[i], 0.20), ((92, 97)[i], 0.16)], 'he', n), -29), 1.08)), 'close', 0.3)

# ------------------------------------------------------------------------------------------------------------------ the halls: one's own walls to the horizon

@sound('air_waking_hall', 1, AIR - 4, loop=S, q=1)
def _(n, i):
    """A house without an end. All its rooms are empty, and it is very large: one hears how large. It rains, but not here."""
    d = 40 + S; rain = np.stack([lp(sand((n, s), d, 0.5, 0.4)[:int(SR * d)], 820, 2) for s in 'lr'])
    return mix((lev(bed_(n, d, (45, -14), (75, -5), (130, 0), (260, -9), (500, -21), (1500, -37), (6000, -56), slow=7.0, sway=0.25), -30), 0), (lev(gale(n, d, 120, 0.35, 0.7, 7.0), -32), 0), (lev(rain * (0.6 + 0.4 * wander(d, 6.0, (n, 'rain'))), -41), 0), (lev(hold(hz('D2'), d, n, 'm', 5, 0.05, 20, 0.8), -39), 0), (lev(hold(hz('A2'), d, (n, 2), 'm', 4, 0.05, 14.7, 0.95, 0.4), -44), 0), d=d)
@sound('waking_hall_far', 8, VOICE, fade=0.6)
def _(n, i):
    """What a house does when nobody is in it, somewhere else in it."""
    r = seed(n)
    if i == 0:                                                                            # a door is shut
        x = mix((lev(creak(n, 0.55, 60, 120, ((420, 10), (980, 11), (2100, 10)), 0.15), -29), 0), (lev(knock(n, 130, 0.4, 0.15, 'wood', 1.0), -21), 0.55), (lev(burst(n, (170, 0.9, 0.09, 1.0), (560, 0.9, 0.05, 0.5)), -19), 0.55), (lev(knock((n, 2), 1700, 0.8, 0.02, 'wood', 0.1), -28), 0.60))
    elif i == 1:                                                                          # five steps on boards, as long as one's own, and then none
        x = mix(*[(mix((lev(foot((n, k), (150, 0.8, 0.10, 1.0), (520, 0.9, 0.06, 0.6), (1900, 0.9, 0.02, 0.15)), -22), 0), (lev(knock((n, k), 240 * (1.0 + 0.08 * (k % 2)), 0.35, 0.06, 'wood', 0.8), -26), 0.004), (lev(creak((n, k), 0.16, 55, 80, ((420, 9), (980, 10))), -34), 0.05)), 0.54 * k * float(r.uniform(0.97, 1.04))) for k in range(5)])
    elif i == 2:                                                                          # a chair is drawn up to a table
        x = mix((lev(creak(n, 0.55, 90, 118, ((210, 7), (480, 8), (1050, 8), (2100, 8)), 0.35), -21), 0), (lev(knock(n, 210, 0.4, 0.09, 'wood', 0.9), -24), 0.62), (lev(knock((n, 2), 260, 0.4, 0.06, 'wood', 0.6), -30), 0.70))
    elif i == 3: x = mix(*[(lev(knock((n, k), 620, 0.5, 0.05, 'wood', 0.3), -23 - 2.2 * k), 0.17 * k * 1.12 ** k) for k in range(5)])              # a picture swings against the wall
    elif i == 4: x = lev(hummed([(hz('E3'), 0.62), (hz('D3'), 0.62), (hz('C3'), 0.62), (hz('A2'), 1.4)], 'he', n, 0.05), -20)                       # somebody hums the tune you hum
    elif i == 5:                                                                          # a spoon goes round in a cup, and is laid on the saucer
        cup = lambda k, f, l, db: lev(add(modes(l * 1.6, [(f, 1.0, l), (f * 1.46, 0.6, l * 0.8), (f * 2.34, 0.5, l * 0.6), (f * 3.3, 0.3, l * 0.4)], 0.0006, (n, k)), tick((n, k), 2500, 9000, 0.002) * 0.5), db); t = np.cumsum(np.r_[0.0, r.uniform(0.13, 0.19, 9)])
        x = mix(*[(cup(k, 2350 * (1.0, 1.06, 0.97)[k % 3], 0.10, -23 - 2 * (k % 3 == 1)), float(q)) for k, q in enumerate(t)], (cup('down', 1750, 0.28, -21), float(t[-1]) + 0.42), (cup('down2', 1900, 0.18, -27), float(t[-1]) + 0.50))
    elif i == 6:                                                                          # the lid of a chest
        x = mix((lev(creak(n, 0.40, 75, 48, ((300, 9), (700, 10), (1500, 10)), 0.2), -26), 0), (lev(knock(n, 170, 0.4, 0.13, 'wood', 0.9), -21), 0.46), (lev(burst(n, (210, 0.9, 0.07, 1.0), (800, 0.9, 0.03, 0.4)), -22), 0.46), (lev(knock((n, 2), 900, 0.7, 0.03, 'wood', 0.2), -29), 0.52))
    else: x = mix((lev(creak(n, 1.3, 24, 41, ((150, 8), (360, 9), (820, 9)), 0.4), -23), 0), (lev(creak((n, 2), 0.5, 38, 22, ((210, 8), (520, 9)), 0.4), -28), 1.5))        # the beams
    return inside(lp(x, 2400, 1), 'hall', 0.16 if i == 4 else 0.5)
