"""Two things that have to be kept for one night. A star: a lump of something between glass and iron that has come a long way and is still hot; whoever is at it with a hammer strikes sparks and notes out of it.
Those who come for it go on tiptoe and talk under their breath. And a flower: all of it is petals, breath and a drop falling somewhere; and hares, who are hardly there at all."""
from .foley import *
from .made import *
from .life import L, dust, foot
from .speech import babble, whispered
from .things import shimmer, clink, click
from .guard_night import petals, light

def ore(name, f, db=-24, t60=1.1):
    """A blow on the star: iron below, glass above, and the two a hair apart."""
    return lev(add(bell(f, t60 * 1.4, 'anvil', t60 * 0.6, 0.7, 0.004, 0.0008, (name, 'iron')), bell(f * 2.01, t60 * 1.4, 'glass', t60, 0.8, 0.005, 0.0006, (name, 'glass')) * 0.8), db)

def embers(name, d, much=1.0):
    """It glows: a low breath without beginning or end, and now and then something in it cracks."""
    e = lambda t: np.interp(t, [0, d * 0.25, d * 0.75, d], [0, 1, 1, 0])
    return add(paint(d, lambda t, f: (hum(f, 98, 0.35) + 0.5 * hum(f, 196, 0.10) + 0.32 * hum(f, 293.7, 0.05) + 0.10 * hum(f, 3100, 0.9)) * e(t), (name, 'glow'), 2048),
        grains(d, lambda t: 7 * much * float(e(t)), lambda r, t: ring(noise(0.016, (name, t), 400, 11000), float(np.exp(r.uniform(math.log(1200), math.log(5600)))), 3) * die(0.016, 0.010) * r.exponential(0.5), (name, 'cracks')) * 0.6)


# ------------------------------------------------------------------ the star
@sound('star_falls', 1, BIG, fade=0.25)
def _(n, i):
    """It is far off, and then it is not: air torn open from one end of the sky to the other, and in it something that sings."""
    d = 3.35; g = lambda t: np.interp(t, [0, 0.4, 2.0, 3.0, 3.18, d], [0, 0.06, 0.34, 1.0, 0.85, 0.0]) ** 1.3
    air = paint(d, lambda t, f: (hum(f, 380 + 620 * np.clip(t / 3.0, 0, 1) ** 2, 1.1) + 0.45 * hum(f, 3000 - 1800 * np.clip(t / 3.1, 0, 1), 0.45)) * g(t), (n, 'air'), 1024)
    low = paint(d, lambda t, f: hum(f, 66, 0.7) * np.interp(t, [0, 1.4, 3.1, d], [0, 0.12, 1, 0]) ** 1.5, (n, 'low'), 2048)
    sings = paint(d, lambda t, f: sum(hum(f, q * (1.0 - 0.24 * np.clip(t / 3.1, 0, 1) ** 1.6), 0.018) for q in (1319, 1976, 2489)) * g(t) ** 0.75, (n, 'sings'), 2048)
    return halo(mix((lev(air, -15), 0), (lev(low, -18), 0), (lev(sings, -25), 0)), 0.22, 'sky', 1.0)

@sound('star_lands', 1, HUGE, fade=1.4)
def _(n, i):
    """The blow, the ground that gives, what is thrown up and comes down again; and the star, that has been struck like a bell and does not know how to stop."""
    rain = scatter((n, 'rain'), 34, 2.3, lambda k: add(crumbs(k, 3, 0.07, 500, 2600, 0.012), burst((k, 'b'), (260, 0.9, 0.05, 1.0), (900, 0.9, 0.03, 0.5)) * 0.6), 0.30, 1.3)
    roll = paint(3.4, lambda t, f: (hum(f, 58, 0.7) + 0.35 * hum(f, 240, 0.9)) * np.interp(t, [0, 0.03, 0.5, 3.4], [0, 1, 0.45, 0]) ** 1.5, (n, 'roll'), 2048)
    return halo(mix((lev(warm(add(thud(n, 58, 0.55, 0.7), thud((n, 2), 96, 0.26, 0.6) * 0.8), 2.6), -14), 0), (lev(warm(burst(n, (150, 0.9, 0.42, 1.0), (460, 1.0, 0.28, 1.0), (1500, 1.1, 0.12, 0.6), (4200, 1.0, 0.06, 0.3)) * 0.5, 2.2), -13), 0), (lev(roll, -17), 0.01), (lev(rain, -25), 0),
        (ore(n, hz('E3'), -24, 2.6), 0.02), (ore((n, 'b'), hz('B3'), -29, 2.2), 0.05), (lev(sand((n, 'slides'), 1.8, 0.2, 0.3), -30), 0.5)), 0.22, 'far', 2.2)

@sound('star_hums', 2, SMALL - 6)
def _(n, i): return halo(mix((lev(embers(n, 4.2), -30), 0), (lev(dust((n, 'd'), L(*(('E6', 'B6'), ('F#6', 'E6'))[i]), 2.0, 0.4, 1.4, 'glass', 1.1), -41), 0.9)), 0.2, 'sky', 1.2)

@sound('star_chips', 4, SMALL + 1)
def _(n, i):
    """Something small and hard is struck against it, by somebody who does not want to be heard."""
    f = hz(('E5', 'F#5', 'D5', 'G5')[i])
    return inside(mix((ore(n, f, -26, 0.5), 0), (lev(knock(n, 1500 + 150 * i, 0.8, 0.03, 'wood', 0.3), -29), 0), (lev(crumbs((n, 'c'), 5, 0.14, 2200, 7000, 0.006), -33), 0.02)), 'sky', 0.2, 0.7)

@sound('star_taken', 3, THING, fade=0.6)
def _(n, i):
    """It gives: a crack, and a piece of it is in somebody's sack."""
    q = (('E5', 'B5', 'F#6'), ('D5', 'A5', 'E6'), ('F#5', 'C#6', 'E6'))[i]
    return inside(mix((lev(burst(n, (520, 0.8, 0.05, 1.0), (2400, 0.9, 0.03, 0.7), (6000, 0.8, 0.015, 0.4)), -22), 0), (ore(n, hz(q[0]), -25, 1.0), 0), (ore((n, 1), hz(q[1]), -28, 0.9), 0.035), (lev(bell(hz(q[2]), 1.4, 'glass', 1.0, 0.7, 0.004, 0.0008, n), -30), 0.07),
        (lev(crumbs((n, 'c'), 9, 0.3, 1800, 7000, 0.007), -31), 0.03), (lev(cloth((n, 'sack'), 0.34, 0.45), -29), 0.24)), 'sky', 0.24, 1.0)

@sound('star_back', 2, THING - 1, fade=0.8)
def _(n, i):
    """What had been broken off comes home of itself, and rings as it takes its place."""
    q = (('B4', 'E5', 'F#5', 'B5', 'E6'), ('A4', 'D5', 'E5', 'A5', 'D6'))[i]
    return halo(mix((lev(whoosh(n, 0.62, 500, 2600, 0.8, 0.5, 0.35), -28), 0), *[(lev(bell(hz(x), 1.5, 'celesta', 1.0, 0.6, 0.004, 0.002, (n, k)), -31 + k), 0.06 + 0.10 * k) for k, x in enumerate(q)], (ore(n, hz(q[1]), -26, 1.3), 0.58)), 0.3, 'sky', 1.6)

@sound('star_cools', 1, THING + 3, fade=1.6)
def _(n, i):
    """Morning: a long hiss, small cracks farther and farther apart, and then it has a voice like any other stone."""
    d = 3.0; hiss = paint(d, lambda t, f: (shelf(f, 1500, 9000, 1.2) + 0.5 * hum(f, 700, 0.9)) * np.interp(t, [0, 0.12, 0.8, d], [0, 1, 0.4, 0]) ** 1.5, (n, 'hiss'), 512)
    cracks = grains(d, lambda t: 26 * math.exp(-t * 1.3), lambda r, t: ring(noise(0.02, (n, t), 400, 11000), float(np.exp(r.uniform(math.log(900), math.log(4800)))), 5) * die(0.02, 0.014) * r.exponential(0.7), (n, 'cracks'))
    return halo(mix((lev(hiss, -24), 0), (lev(cracks, -28), 0.1), *[(ore((n, k), hz(x), -27 - k, 2.0), 0.55 + 0.34 * k) for k, x in enumerate(('E4', 'B4', 'E5'))]), 0.26, 'sky', 2.0)

@sound('star_gone', 1, THING, fade=1.2)
def _(n, i):
    """The last of it is gone, and the hole is dark."""
    return halo(mix((ore(n, hz('B4'), -25, 0.8), 0), *[(lev(bell(hz(x), 1.6, 'glass', 1.0, 0.5, 0.005, 0.002, (n, k)), -28 - 1.5 * k), 0.14 + 0.17 * k) for k, x in enumerate(('B5', 'F#5', 'E5', 'B4'))], (lev(breath((n, 'out'), 1.4, 'out', 520, 1.0), -33), 0.4)), 0.3, 'sky', 1.8)

@sound('star_hot', 2, SMALL)
def _(n, i):
    d = 0.55; return inside(mix((lev(paint(d, lambda t, f: shelf(f, 1800, 10000, 1.1) * np.interp(t, [0, 0.03, 0.2, d], [0, 1, 0.45, 0]) ** 1.4, (n, 'fizz'), 256), -26), 0), (lev(crumbs(n, 7, 0.3, 1800, 6000, 0.006), -33), 0.02)), 'close', 0.25)

@sound('star_picked', 2, THING, fade=0.8)
def _(n, i):
    """It lets go of the ground, and is lighter than one thought."""
    q = (('E5', 'G#5', 'B5', 'E6'), ('D5', 'F#5', 'A5', 'D6'))[i]
    return halo(mix((lev(sand((n, 'earth'), 0.4, 0.05, 0.3), -29), 0), (lev(crumbs(n, 8, 0.3, 700, 2800), -31), 0.03), *[(lev(bell(hz(x), 1.8, 'celesta', 1.3, 0.6, 0.004, 0.002, (n, k)), -26 - 0.5 * k), 0.08 + 0.075 * k) for k, x in enumerate(q)]), 0.28, 'sky', 1.6)

@sound('star_they_come', 3, THING, fade=0.6)
def _(n, i):
    """Somewhere in the dark: many small feet that try to be quiet, and somebody who hushes them."""
    r = seed((n, 'feet')); feet = mix(*[(foot((n, k)) * float(r.uniform(0.4, 1.0)), 0.05 + float(r.uniform(0, 1.5))) for k in range(9)])
    hush = whispered(babble((n, 'v'), 2, 'soft', 'he', 0.80, 0.9, ipa=('ʃˈʃʃ! kˈʌm.', 'pst! hˈiːɹ.', 'ʃˈʃʃ. ðˈɛɹ.')[i])); chat = whispered(babble((n, 'w'), 5, 'harsh', 'he', 0.78, 0.8))
    return inside(mix((lev(feet, -28), 0), (lev(hush, -25), 0.35), (lev(chat, -30), 0.95), (lev(cloth((n, 'sacks'), 0.9, 0.5), -33), 0.4)), 'far', 0.5)

@sound('star_sips', 3, TINY)
def _(n, i): return inside(mix((lev(drop(n, 1500 + 260 * i, 0.05, 0.6), -33), 0), (lev(dust(n, L(*(('E7', 'B6'), ('F#7', 'D7'), ('B6', 'E7'))[i]), 0.8, 0.5, 0.5, 'glass', 0.05), -32), 0.03)), 'close', 0.3)

@sound('star_given', 1, THING + 1, fade=1.6)
def _(n, i):
    """It is let go, and goes home: up and up, till one does not know whether one still hears it."""
    notes = ('E4', 'B4', 'E5', 'F#5', 'B5', 'E6', 'F#6', 'B6', 'E7')
    return halo(mix((lev(whoosh(n, 1.3, 300, 3800, 0.35, 0.6, 0.4), -26), 0), *[(lev(bell(hz(x), 2.0, 'celesta', 1.6, 0.6, 0.004, 0.003, (n, k)), -25 - 0.9 * k), 0.05 + 0.13 * k - 0.004 * k * k) for k, x in enumerate(notes)], (ore(n, hz('E4'), -29, 1.8), 0)), 0.4, 'sky', 2.6)


# ------------------------------------------------------------------ the one with the sack
@sound('thief_mutters', 5, VOICE - 1)
def _(n, i):
    """He counts under his breath, and does not get far."""
    x = babble(n, (4, 6, 3, 5, 4)[i], 'harsh', 'he', (0.70, 0.74, 0.68, 0.76, 0.72)[i], 0.85, 0.15)
    return inside(mix((add(lp(x, 3000) * 0.7, whispered(x) * 0.8), 0), (lev(cloth(n, 0.4, 0.5), -34), 0.1)), 'close', 0.3)

@sound('thief_hurt', 3, HURT)
def _(n, i):
    x = babble(n, 1, 'harsh', 'he', (0.70, 0.66, 0.74)[i], 0.6, ipa=('ˈaɪ!', 'ˈɪp!', 'ˈoʊ!')[i]); return inside(mix((lev(x, -18), 0), (lev(cloth(n, 0.2, 0.5), -27), 0), (lev(knock(n, 300, 0.4, 0.05, 'wood', 0.6), -28), 0)), 'close', 0.3)

@sound('thief_dies', 2, HURT)
def _(n, i):
    x = babble(n, 1, 'harsh', 'he', 0.72, 1.5, ipa=('ɔːˈoʊːʌ.', 'aɪˈaɪːʌ.')[i]); return inside(mix((lev(x, -19), 0), (lev(cloth(n, 0.7, 0.7), -24), 0.45), (lev(thud(n, 92, 0.14, 0.6), -23), 0.74), (lev(cloth((n, 'sack'), 0.5, 0.8), -28), 0.86)), 'close', 0.32)

@sound('thief_steps', 5, STEP + 1)
def _(n, i): return foot(n, (170, 0.8, 0.07, 0.8), (900, 0.9, 0.04, 0.4), (3200, 0.9, 0.02, 0.12), 0.05, 0.14, 0.05)


# ------------------------------------------------------------------ the flower
@sound('flower_grows', 2, SMALL, fade=0.6)
def _(n, i):
    return halo(mix((lev(creak(n, 0.6, 20, 58, ((380, 8), (980, 9), (2000, 8)), 0.3), -30), 0), (lev(leaves(n, 0.5, 0.2), -29), 0.10), *[(lev(bell(hz(x), 1.6, 'kalimba', 1.1, 0.5, name=(n, k)), -30), 0.25 + 0.14 * k) for k, x in enumerate((('G#4', 'B4'), ('F#4', 'A#4'))[i])]), 0.26, 'sky', 1.3)

@sound('flower_opens', 1, THING + 3, fade=2.0)
def _(n, i):
    """A month of nothing, and then all of it at once: petals over petals, a breath let go, and a chord that has been waiting underneath."""
    q = ('E4', 'B4', 'G#5', 'B5', 'D#6', 'F#6')
    return halo(mix((lev(creak((n, 'stalk'), 0.8, 14, 26, ((300, 7), (760, 8), (1500, 7)), 0.4), -35), 0), (petals(n, 14, 1.9, -28), 0.10), (lev(breath((n, 'sigh'), 1.8, 'out', 620, 1.1), -30), 0.5), (lev(light(n, 1.5, 165, 330, 0.7), -32), 0.35),
        *[(lev(bell(hz(x), 3.2, 'celesta', 2.6, 0.5, 0.004, 0.02, (n, k)), -26 - 0.5 * k), 0.55 + 0.20 * k + 0.012 * k * k) for k, x in enumerate(q)], (lev(choir(hz('E4'), 3.2, 'u', 5, 1.2, 1.4, 0.05, n)[0], -33), 0.5)), 0.38, 'sky', 2.6)

@sound('flower_hums', 2, SMALL - 6)
def _(n, i):
    """It breathes."""
    d = 3.4; e = lambda t: np.sin(math.pi * np.clip(t / d, 0, 1)) ** 1.4
    return halo(mix((lev(paint(d, lambda t, f: (hum(f, 246.9, 0.05) + 0.6 * hum(f, 370, 0.04) + 0.25 * hum(f, 830, 0.8)) * e(t), (n, 'air'), 2048), -32), 0), (lev(dust((n, 'd'), L(*(('B5', 'D#6', 'F#6'), ('G#5', 'D#6', 'B5'))[i]), 2.4, 0.4, 1.2, gap=0.6), -39), 0.5)), 0.3, 'sky', 1.4)

@sound('flower_scent', 3, THING - 1, fade=0.5)
def _(n, i):
    """Noses, somewhere in the dark: one, and another, and then they are on their way."""
    r = seed((n, 'noses')); sniff = lambda k, f: mix(*[(breath((n, k, j), 0.13, 'in', f, 0.7), 0.17 * j) for j in range(2 + int(r.integers(0, 2)))])
    return inside(mix(*[(lev(sniff(k, 1300 + 500 * float(r.uniform(-1, 1))), -26 - 2 * k), 0.05 + 0.42 * k + float(r.uniform(0, 0.12))) for k in range(3)], (lev(leaves((n, 'grass'), 0.7, 0.3), -29), 0.85), *[(foot((n, 'f', k)) * 0.5, 1.0 + 0.13 * k) for k in range(4)]), 'far', 0.45)

@sound('flower_nibbled', 4, SMALL - 1)
def _(n, i):
    """Quick small teeth in something juicy."""
    r = seed((n, 'teeth')); k = 5 + i % 2; return inside(mix(*[(lev(add(leaves((n, j), 0.05, 0.5), burst((n, j), (1500, 0.8, 0.02, 1.0), (420, 0.9, 0.025, 0.6))), -27 - 2.0 * float(r.uniform(0, 1))), 0.01 + 0.075 * j + 0.012 * float(r.uniform(0, 1))) for j in range(k)]), 'close', 0.24)

@sound('flower_taken', 3, SMALL + 1, fade=0.4)
def _(n, i):
    """One drop less."""
    f = (740, 830, 660)[i]; return halo(mix((lev(petals((n, 'p'), 2, 0.12), -31), 0), (lev(drop(n, f, 0.10, 0.5), -25), 0.04), (lev(bell(hz(('G#5', 'B5', 'F#5')[i]), 1.3, 'celesta', 0.9, 0.5, 0.004, 0.004, n), -28), 0.07)), 0.26, 'sky', 1.2)

@sound('flower_back', 2, THING - 2, fade=0.7)
def _(n, i):
    q = (('F#5', 'G#5', 'B5', 'D#6'), ('E5', 'G#5', 'A#5', 'C#6'))[i]
    return halo(mix((lev(whoosh(n, 0.55, 400, 1900, 0.8, 0.6, 0.3), -30), 0), *[(lev(bell(hz(x), 1.4, 'celesta', 1.0, 0.5, 0.004, 0.004, (n, k)), -30 + k), 0.06 + 0.11 * k) for k, x in enumerate(q)], (lev(drop(n, 700, 0.11, -0.3), -25), 0.52), (petals((n, 'p'), 3, 0.3, -32), 0.45)), 0.3, 'sky', 1.5)

@sound('flower_shuts', 1, THING, fade=1.4)
def _(n, i):
    """The first light: it has said what it had to say."""
    return halo(mix((petals(n, 12, 2.0, -29, -1), 0), *[(lev(bell(hz(x), 2.0, 'celesta', 1.5, 0.4, 0.004, 0.01, (n, k)), -28 - 0.8 * k), 0.15 + 0.32 * k) for k, x in enumerate(('F#6', 'D#6', 'B5', 'G#5', 'E5'))], (lev(creak((n, 'stalk'), 0.9, 26, 12, ((300, 7), (760, 8)), 0.4), -35), 1.3), (lev(breath((n, 'out'), 1.4, 'out', 540, 1.0), -34), 1.5)), 0.3, 'sky', 2.0)

@sound('flower_picked', 2, SMALL + 1, fade=0.4)
def _(n, i):
    return inside(mix((lev(burst(n, (900, 0.8, 0.03, 1.0), (2600, 0.8, 0.02, 0.5)), -25), 0), (lev(leaves(n, 0.32, 0.6), -26), 0.01), (lev(crumbs((n, 'dry'), 8, 0.35, 1200, 4600, 0.006), -32), 0.05), (lev(bell(hz(('B5', 'G#5')[i]), 1.4, 'celesta', 1.0, 0.5, 0.004, 0.004, n), -30), 0.12)), 'close', 0.26)


# ------------------------------------------------------------------ hares
@sound('hare_sniffs', 4, SMALL - 2)
def _(n, i):
    r = seed((n, 'nose')); return inside(mix(*[(lev(breath((n, j), 0.075 + 0.02 * float(r.uniform(0, 1)), 'in', 1700 + 240 * i, 0.6), -27 - 2 * float(r.uniform(0, 1))), 0.105 * j) for j in range(3 + i % 3)]), 'close', 0.26)

@sound('hare_gone', 3, THING)
def _(n, i):
    """There was a hare there, and now there is dusk."""
    x = babble(n, 1, 'soft', 'she', (0.62, 0.58, 0.66)[i], 0.5, ipa='ˈiːp!')
    return inside(mix((lev(x, -25), 0), (lev(puff(n, 0.32, 520, 0.6, 0.01), -22), 0.03), (lev(sand((n, 'dust'), 0.5, 0.04, 0.9), -29), 0.05), (lev(dust((n, 'd'), L(*(('B5', 'F#5'), ('A5', 'E5'), ('G#5', 'D#5'))[i]), 0.9, 0.5, 0.6), -33), 0.08)), 'sky', 0.24, 0.8)

@sound('hare_hops', 5, STEP - 1)
def _(n, i): return inside(mix((lev(burst(n, (210, 0.8, 0.05, 1.0), (700, 0.9, 0.03, 0.4)), -30), 0), (lev(leaves((n, 'g'), 0.12, 0.2), -34), 0.01), (lev(burst((n, 2), (180, 0.8, 0.05, 1.0), (600, 0.9, 0.03, 0.4)), -33), 0.07)), 'close', 0.25)
