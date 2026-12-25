"""The Thirteenth Hour above its twentieth number: sheets on lines, water that stands under a ceiling, rooms that have been turned over, a winter garden. The Matron is keys and wet linen and a
lullaby hummed through cloth; the Neighbour is one fist and a great deal of plaster; those who have overslept are springs, horsehair and slippers. Nothing that is only heard far away in these
rooms may be taken for one of them: keys, three or more knocks through a wall, and a snore are signs, and are made nowhere else."""
from .hotel import *
from .hotel import behind, HUSH, asleep, lamps, panes

def lullaby(t):
    """A line of the lullaby as (note, beats); 'E5:1 G5:1' in music.py."""
    return [(q.split(':')[0], float(q.split(':')[1])) for q in t.split() if not q.startswith(('-', '|', 'r', '.'))]

def shell(name, f=190, db=-22, t60=0.2, dull=0.25):
    """A fist on a wall of lath and plaster with paper over it: the hollow behind it speaks."""
    return mix((lev(knock((name, 'fist'), f, dull, t60, 'wood', 1.0), db), 0), (lev(burst((name, 'fist'), (f * 0.52, 0.8, t60 * 0.9, 1.0), (f * 1.9, 0.9, 0.06, 0.5)), db + 1), 0), (lev(crumbs((name, 'lath'), 7, 0.25, 700, 2600, 0.005), db - 15), 0.03))
def linen(name, d, db, wet=0.4):
    """A sheet as large as a wall: more air than cloth, and heavier the wetter it is."""
    return mix((lev(cloth((name, 'sheet'), d, 0.55 + 0.3 * wet), db), 0), (lev(whoosh((name, 'air'), d, 190 - 60 * wet, 620 - 240 * wet, 0.45, 1.0, 0.12), db - 5), 0))
def bunch(name, k, d, db, f0=1500, f1=3300):
    """A great many keys on one ring, and every one of them another length."""
    return lev(add(scatter((name, 'keys'), k, d, lambda q: brass(q, float(seed((q, 'f')).uniform(f0, f1)), 0.16, 0.85), thin=1.0), 0.45 * scatter((name, 'long'), max(2, k // 3), d, lambda q: brass(q, float(seed((q, 'f')).uniform(620, 1150)), 0.30, 0.7), thin=1.0)), db)
def springs(name, k, d, db):
    """The inside of an armchair gives notice."""
    r = seed((name, 'springs')); out = []
    for j in range(k):
        f = float(r.uniform(210, 520)); x = T(0.5); out.append((lev(np.sin(TAU * f * np.cumsum(1 + 0.05 * np.sin(TAU * (19 + 5 * j) * x) * np.exp(-6 * x)) / SR) * np.exp(-9 * x) + modes(0.5, [(f * 2.76, 0.4, 0.2), (f * 5.4, 0.2, 0.12)], 0.001, (name, j)), db - 2 * j), float(r.uniform(0, d))))
    return mix(*out)

def rasp(name, d, f=26, size=1.35):
    """A snore that means it: the palate slaps on the breath going in, some five and twenty times a second, and the whole of a large nose rings with it."""
    x = T(d); e = line(d, (0, 0), (d * 0.55, 0.9), (d * 0.86, 1.0), (d, 0), curve=1.3); r = f * (0.86 + 0.24 * x / d) * (1 + 0.08 * wander(d, 0.12, (name, 'r'), -1, 1)); p = np.cumsum(r) / SR; slap = np.exp(-(p % 1.0) * 5.5) * (0.75 + 0.25 * wander(d, 0.05, (name, 's')))
    y = throat(noise(d, (name, 'air'), 90, 3600, 0.75) * slap, [(0, 'o'), (d * 0.6, 'a'), (d, 'o')], size) + 0.5 * throat(slap - np.mean(slap), [(0, 'o'), (d, 'u')], size)
    return y * e + 0.10 * breath((name, 'b'), d, 'in', 700, size) * np.max(np.abs(y)) * e

# ------------------------------------------------------------------------------------------------------------------ the linen floor

@sound('hotel_sheet_part', 4, SMALL, fade=0.12)
def _(n, i):
    """A clean sheet is pushed aside, and swings to behind whoever has gone through."""
    d = (0.55, 0.7, 0.48, 0.62)[i]; return inside(mix((linen(n, d, -24, 0.2), 0), (lev(cloth((n, 2), d * 0.7, 0.45), -32), d * 0.6), (lev(knock((n, 'peg'), 1050 + 90 * i, 0.5, 0.03, 'wood', 0.1), -38), 0.05), (rings(n, 3, d * 0.6, -41), 0.04)), 'close', 0.3)
@sound('hotel_behind_linen', 2, SMALL, **HUSH)
def _(n, i): d = 2.9; return behind(mix(*[(linen((n, k), 0.8, -24 - 3 * (k % 2), 0.3), 0.1 + 0.75 * k + 0.1 * i) for k in range(4)], (lev(drop(n, 700, 0.08), -34), 1.6), (lev(drop((n, 2), 640, 0.08), -36), 2.3)), d, 1200)
@sound('hotel_walls_in', 2, CALL, fade=0.5)
def _(n, i):
    """A room draws breath: lath and plaster lean in, the paper stretches over them, and the air goes out by the keyhole."""
    d = 2.3; g = lambda t, f: (hum(f, 95 + 40 * t, 0.9) + 0.6 * hum(f, 300 + 160 * t, 0.9) + 0.18 * hum(f, 1500, 0.8)) * np.interp(t, [0, 0.5, d * 0.85, d], [0, 0.6, 1, 0]) ** 1.2
    return inside(mix((lev(breath(n, d, 'in', 260 + 30 * i, 2.2), -22), 0), (lev(paint(d, g, n), -21), 0), (lev(creak(n, d * 0.9, 9, 21 + 4 * i, ((150, 8), (340, 9), (760, 9), (1500, 8)), 0.45), -27), 0.2), (lev(paper((n, 2), 0.8, 0.4), -33), 1.0), (lev(crumbs(n, 26, 1.8, 500, 2400, 0.006), -36), 0.4), (lev(thud(n, 46, 0.9, 0.8), -27), d - 0.25)), 'room', 0.2)
@sound('hotel_walls_out', 2, CALL - 1, fade=0.6)
def _(n, i):
    """And lets it go."""
    d = 2.1; return inside(mix((lev(breath(n, d, 'out', 330 + 40 * i, 2.2), -22), 0), (lev(paint(d, lambda t, f: (hum(f, 170 - 40 * t, 0.9) + 0.4 * hum(f, 700 - 200 * t, 0.9)) * np.interp(t, [0, 0.3, d], [0, 1, 0]) ** 1.3, n), -22), 0), (lev(creak(n, d * 0.7, 26, 9, ((160, 8), (370, 9), (820, 9)), 0.45), -29), 0.1), (lev(paper(n, 0.6, 0.35), -34), 0.7), (lev(knock(n, 120, 0.2, 0.3, 'wood', 1.0), -28), 0.02)), 'room', 0.22)
@sound('hotel_behind_breath', 2, SMALL, **HUSH)
def _(n, i): d = 2.9; return behind(mix((lev(breath(n, 1.4, 'in', 230 + 20 * i, 2.2), -22), 0), (lev(breath((n, 2), 1.4, 'out', 210, 2.2), -22), 1.45), (lev(creak(n, 1.2, 10, 18, ((160, 8), (380, 9), (800, 9)), 0.4), -29), 0.5)), d, 700)
@sound('hotel_mirror', 3, THING, fade=0.8)
def _(n, i):
    """A finger round the rim of a very large glass; whoever is in it has looked up."""
    f = hz(('E5', 'B4', 'F#5')[i]); return halo(mix((lev(reverse(bell(f, 0.8, 'glass', 0.9, 0.5, 0.003, 0.05, n)), -30), 0), (lev(bell(f, 2.4, 'glass', 2.2, 0.6, 0.004, 0.09, (n, 1)), -24), 0.7), (lev(bell(f * 1.498, 2.0, 'crystal', 1.8, 0.5, 0.005, 0.12, (n, 2)), -31), 0.76), (lev(breath(n, 0.6, 'in', 1500), -40), 0.5)), 0.32, 'glass', 1.6)

# ---- the Matron: she is heard two rooms away, then one, then at the door
@sound('hotel_matron_keys_far', 3, CALL - 2, fade=0.5)
def _(n, i):
    """All the keys of the house, a long way along the carpet. Three steps, and each time she sets them down on her hip."""
    t = ((0, 0.62, 1.22), (0, 0.55, 1.16, 1.70), (0, 0.70, 1.36))[i]; return inside(mix(*[(bunch((n, k), 9 - k % 3, 0.34, -21 - 1.5 * (k % 2)), q) for k, q in enumerate(t)], (lev(cloth(n, t[-1] + 0.3, 0.9), -39), 0)), 'far', 0.85)
@sound('hotel_matron_keys', 3, CALL - 1, fade=0.3)
def _(n, i):
    """And now before this very door."""
    t = ((0, 0.58, 1.10), (0, 0.50, 1.04), (0, 0.66))[i]; return inside(mix(*[(bunch((n, k), 13, 0.36, -20 - (k % 2)), q) for k, q in enumerate(t)], *[(linen((n, 'skirt', k), 0.45, -30, 0.8), q + 0.08) for k, q in enumerate(t)], (latch(n, 1500, -29), t[-1] + 0.50)), 'room', 0.3)
@sound('hotel_matron_step', 4, SMALL + 1, fade=0.1)
def _(n, i):
    """She has no feet. A wet hem is drawn over the pile of a carpet."""
    d = (0.50, 0.58, 0.46, 0.54)[i]; return inside(mix((linen(n, d, -25, 0.95), 0), (rug(n, d * 0.9, -30, 330), 0.04), (bunch(n, 3, 0.3, -39), 0.10), (lev(drop(n, 520 + 60 * i, 0.08), -40), d * 0.8)), 'room', 0.16)
@sound('hotel_matron_hum', 3, VOICE, fade=0.6)
def _(n, i):
    """The lullaby through a pillowcase, as low as she goes: she has forgotten the words, or never had any."""
    x = hummed([(hz(q) * 0.5, b * 0.62) for q, b in lullaby((T1, T2, T3)[i])], 'she', n, 0.05); x = x + 0.35 * whispered(x, name=(n, 'air'))
    return inside(mix((lev(lp(x, 1900, 1), -21), 0.35), (lev(breath(n, 0.7, 'in', 700, 1.2), -33), 0), (lev(cloth(n, 1.5, 0.8), -40), 1.0)), 'room', 0.3)
@sound('hotel_matron_find', 2, CALL, fade=0.3)
def _(n, i):
    """Somebody is not asleep. The pillowcase is drawn in all at once."""
    return inside(mix((lev(breath(n, 0.55, 'in', 1050 + 120 * i, 1.7), -20), 0), (lev(whoosh(n, 0.5, 240, 1100, 0.75, 1.0), -23), 0.03), (linen(n, 0.6, -22, 0.7), 0.25), (bunch(n, 20, 0.4, -21), 0.38), (lev(burst(n, (92, 0.8, 0.2, 1.0), (260, 0.9, 0.09, 0.6)), -22), 0.40), (lev(whispered(babble(n, 1, 'harsh', 'she', 1.05, 1.5, ipa=('nˈɑːt slˈiːpɪŋ.', 'ʃˈiːː.')[i])), -25), 0.55)), 'room', 0.22)
@sound('hotel_matron_tuck', 2, CALL - 1, fade=0.3)
def _(n, i):
    """Round and round, and under the feet, and up to the chin, as tight as it will go."""
    return inside(mix(*[(linen((n, k), 0.36, -21 - k, 0.8), 0.27 * k) for k in range(4 + i)], (lev(cloth((n, 'pull'), 0.7, 0.9), -22), 0.27 * (4 + i)), (lev(creak(n, 0.6, 60, 95, ((420, 9), (980, 10), (2000, 9)), 0.3), -30), 0.27 * (4 + i)), (lev(breath(n, 0.7, 'out', 620, 1.3), -30), 0.27 * (4 + i) + 0.2), (bunch(n, 5, 0.8, -35), 0.1)), 'room', 0.15)
@sound('hotel_sits_down', 2, THING, fade=0.3)
def _(n, i):
    """The mattress goes down on one side."""
    return inside(mix((lev(cloth(n, 0.6, 0.9), -25), 0), (springs(n, 4, 0.35, -31), 0.12), (lev(creak(n, 0.7, 32, 17, ((210, 9), (480, 10), (1050, 9)), 0.4), -26), 0.05), (lev(breath(n, 0.9, 'out', 480, 1.2), -34), 0.8)), 'close', 0.35)

# ------------------------------------------------------------------------------------------------------------------ the flooded floor

@sound('hotel_behind_drips', 2, SMALL, **HUSH)
def _(n, i):
    d = 2.9; r = seed(n); return behind(mix((lev(paint(d, lambda t, f: hum(f, 210, 0.9), n) * (0.6 + 0.4 * wander(d, 0.7, n)), -27), 0), *[(lev(drop((n, k), float(r.uniform(420, 1100)), 0.10, float(r.uniform(0.2, 0.6))), -24 - float(r.uniform(0, 7))), float(r.uniform(0, 2.6))) for k in range(9)], (lev(bubbles(n, 1.2, 7, 200, 600), -31), 1.0 + 0.4 * i)), d, 1500, 0.12)
@sound('hotel_rain_runs', 2, CALL, fade=0.7)
def _(n, i):
    """What has hung in the air since that evening comes down after all: five seconds of a cloudburst on water and stone."""
    d = 5.3; w = np.interp(T(d), [0, 0.25, 4.6, d], [0, 1, 1, 0.1]); x = both(lambda s: paint(d, lambda t, f: curve(f, (60, -14), (180, -4), (420, 0), (1100, -2), (2600, -3), (6000, -9), (12000, -20)), (n, s), 1024))
    return mix((lev(x * w, -20), 0), (lev(both(lambda s: grains(d, 46, lambda r, t: drop((n, s, round(t, 4)), float(r.uniform(380, 1500)), 0.05, 0.4) * float(r.exponential(0.6)), (n, s, 'drops'))) * w, -27), 0), (lev(both(lambda s: pour((n, s), d, 180, 260)) * w, -28), 0), (lev(spread(thud(n, 48, 2.4, 0.9), n), -26), 0.3 + i), d=d)
@sound('hotel_rain_stops', 2, CALL - 1, fade=1.2)
def _(n, i):
    """All of it stops at once, in the air, and one hears how large the yard is."""
    d = 0.5; x = paint(d, lambda t, f: curve(f, (60, -14), (180, -4), (420, 0), (1100, -2), (2600, -3), (6000, -9)) * np.where(t < 0.34, 1.0, 0.0), n, 512); g = [hz(q) for q in (('E6', 'B5', 'F#6', 'D6'), ('D6', 'A5', 'E6', 'B6'))[i]]
    return halo(mix((lev(x * line(d, (0, 0.3), (0.3, 1.0), (0.36, 0)), -21), 0), (lev(knock(n, 300, 0.2, 0.1, 'wood', 0.6), -34), 0.33), *[(lev(bell(f, 2.6, 'glass', 2.3, 0.45, 0.004, 0.02, (n, k)), -27 - 2 * k), 0.34 + 0.05 * k) for k, f in enumerate(g)], (lev(reverse(drop(n, 900, 0.12)), -33), 0.55)), 0.45, 'hall', 2.2)
@sound('hotel_clock_wind', 2, THING, fade=0.4)
def _(n, i):
    """A key in the face of a clock: it is wound, tooth by tooth, and the thirteen hours go on."""
    k = 9 + 2 * i; return inside(mix(*[(mix((lev(brass((n, j), 1750 + 26 * j, 0.05, 0.8), -27), 0), (lev(knock((n, j), 640, 0.6, 0.03, 'wood', 0.3), -28), 0)), 0.115 * j + 0.05 * (j // 4)) for j in range(k)], (lev(creak(n, 1.0, 40, 85, ((900, 11), (2100, 12)), 0.3), -36), 0), (lev(bell(hz('A4'), 1.8, 'gong', 1.6, 0.6, name=n), -27), 0.115 * k + 0.35), *[(lev(tick((n, 't', j), 1500, 6000, 0.004), -30), 0.115 * k + 0.65 + 0.42 * j) for j in range(3)]), 'room', 0.25)

# ---- those who have overslept
@sound('hotel_oversleeper_snore', 4, VOICE, fade=0.3)
def _(n, i):
    """Eighty years without turning over. The springs in his back go up and down with it."""
    d = (1.7, 1.45, 1.9, 1.55)[i]; f = (47, 52, 43, 56)[i]; return inside(mix((lev(rasp(n, d, (24, 27, 21, 29)[i], 1.35), -21), 0), (springs(n, 2, d * 0.6, -36), d * 0.2), (lev(breath(n, 1.5, 'out', 430 + 40 * i, 1.5), -28), d + 0.12), (lev(crumbs(n, 6, 0.8, 900, 2600, 0.004), -44), d)), 'room', 0.28)
@sound('hotel_oversleeper_mutter', 4, VOICE - 1, fade=0.3)
def _(n, i): return inside(mix((lev(babble(n, 3 + i % 2, 'sleepy', 'he', (1.18, 1.26, 1.12, 1.22)[i], 1.5, 0.4, 0.55), -22), 0.3), (lev(breath(n, 0.7, 'in', 620, 1.3), -32), 0), (lev(cloth(n, 0.6, 0.85), -34), 0.6), (springs(n, 1, 0.3, -38), 1.0)), 'room', 0.25)
@sound('hotel_oversleeper_wake', 2, CALL - 1, fade=0.3)
def _(n, i):
    """He gets up. A good part of the armchair gets up with him."""
    return inside(mix((lev(snore(n, 0.6, 58, 1.4), -23), 0), (lev(tear(n, 0.9, 0.7), -23), 0.45), (springs(n, 6, 0.9, -26), 0.5), (lev(creak(n, 1.1, 14, 40, ((190, 9), (430, 10), (960, 10), (1900, 8)), 0.45), -23), 0.4), (lev(babble(n, 1, 'sleepy', 'he', 1.25, 2.4, shut=0.2, ipa=('hˈɑːʊ?', 'mˈɔːːɹ?')[i]), -21), 0.9), (lev(burst(n, (110, 0.9, 0.14, 1.0), (380, 0.9, 0.07, 0.6)), -23), 1.35), (lev(crumbs(n, 22, 0.9, 700, 2600, 0.006), -33), 0.8)), 'room', 0.22)
@sound('hotel_oversleeper_step', 5, SMALL + 1, fade=0.08)
def _(n, i):
    """Slippers that are not lifted, and the back of a chair that knocks against his heels."""
    d = (0.34, 0.40, 0.31, 0.37, 0.42)[i]; return inside(mix((rug(n, d, -25, 380), 0), (lev(burst(n, (120, 0.9, 0.09, 1.0), (330, 0.9, 0.05, 0.6)), -25), d * 0.75), (springs(n, 1, 0.05, -38), d * 0.6), (lev(knock(n, 260 + 30 * i, 0.3, 0.06, 'wood', 0.6), -34), d * 0.9), (lev(cloth(n, d, 0.8), -33), 0)), 'room', 0.15)
@sound('hotel_oversleeper_touch', 2, CALL - 1, fade=0.6)
def _(n, i):
    """A hand like a warm pillow, over the eyes."""
    g = (('C5', 'A4', 'E4'), ('B4', 'G4', 'E4'))[i]; return halo(mix((lev(burst(n, (150, 0.9, 0.12, 1.0), (420, 0.9, 0.06, 0.5)), -24), 0), (lev(puff(n, 0.6, 330, 0.3), -23), 0), (lev(breath(n, 1.6, 'out', 380, 1.6), -25), 0.1), *[(lev(bell(hz(q), 2.4, 'celesta', 1.8, 0.5, 0.002, 0.004, (n, k)), -27 - k), 0.15 + 0.32 * k) for k, q in enumerate(g)]), 0.3, 'dream', 1.6)
@sound('hotel_oversleeper_yawn', 2, VOICE, fade=0.4)
def _(n, i): return inside(mix((lev(breath(n, 1.1, 'in', 640, 1.5), -26), 0), (lev(babble(n, 1, 'sleepy', 'he', (1.25, 1.16)[i], 3.0, shut=0.25, ipa=('hˈɑːɔːʊm.', 'hˈɔːɑːm.')[i]), -21), 0.9), (lev(cloth(n, 0.8, 0.85), -33), 1.4), (springs(n, 2, 0.4, -36), 1.6)), 'room', 0.25)
@sound('hotel_oversleeper_hurt', 3, HURT, fade=0.15)
def _(n, i): return inside(mix((lev(babble(n, 1, 'sleepy', 'he', (1.2, 1.28, 1.12)[i], 0.7, shut=0.2, ipa=('hˈʌ, mˈʌh?', 'ˈʊːf.', 'nˈʌm!')[i]), -21), 0), (lev(burst(n, (170, 0.9, 0.09, 1.0), (520, 0.9, 0.05, 0.5)), -23), 0), (lev(puff(n, 0.4, 700, 0.4), -29), 0.02), (springs(n, 2, 0.15, -32), 0.03)), 'room', 0.18)
@sound('hotel_oversleeper_death', 2, CALL - 1, fade=0.8)
def _(n, i):
    """At last he is let sleep. There is nothing in the nightshirt but feathers and springs."""
    return inside(mix((lev(babble(n, 1, 'sleepy', 'he', 1.24, 2.6, shut=0.35, ipa=('ɡˈʊd nˈaɪt.', 'hˈɑː, mˈʊm.')[i]), -21), 0), (lev(cloth(n, 0.8, 0.8), -25), 0.9), (springs(n, 8, 0.8, -26), 1.05), (lev(burst(n, (95, 0.9, 0.16, 1.0), (300, 0.9, 0.09, 0.6)), -22), 1.15), (lev(knock(n, 210, 0.3, 0.12, 'wood', 0.9), -26), 1.3), (lev(puff(n, 1.4, 900, 0.7, 0.1), -29), 1.2), (lev(breath(n, 1.8, 'out', 520, 1.4), -30), 1.3)), 'room', 0.28)

# ------------------------------------------------------------------------------------------------------------------ the floor that has been turned over

@sound('hotel_turns_over', 2, CALL, fade=0.6)
def _(n, i):
    """The room goes round one, with all the furniture nailed to it, and settles the other way up."""
    d = 0.9; return inside(mix((lev(whoosh(n, d, 120, 620, 0.55, 1.1, 0.1), -21), 0), (lev(paint(d, lambda t, f: hum(f, 70 + 120 * t, 0.9) * np.interp(t, [0, 0.4, d], [0, 1, 0]), n), -23), 0), (lev(creak(n, 0.7, 18, 44, ((170, 8), (390, 9), (880, 9)), 0.4), -28), 0.1), *[(lev(bell(float(seed((n, k)).uniform(2600, 4600)), 0.6, 'glass', 0.4, 0.5, name=(n, k)), -34), 0.5 + 0.05 * k) for k in range(6)], (lev(burst(n, (74, 0.8, 0.22, 1.0), (210, 0.9, 0.1, 0.7)), -21), 0.78), (lev(bell(hz(('A3', 'G3')[i]), 1.8, 'bowl', 1.6, 0.6, 0.004, 0.02, n), -30), 0.8)), 'room', 0.25)
@sound('hotel_paint', 4, SMALL, fade=0.1)
def _(n, i):
    """A shoe comes away from a floor that has not dried."""
    return inside(mix((lev(squelch(n, 0.26 + 0.03 * i, 260 + 40 * i), -24), 0), (lev(paint(0.3, lambda t, f: hum(f, 900 + 500 * t, 0.8) * np.interp(t, [0, 0.1, 0.3], [0, 1, 0]), (n, 'peel'), 512), -33), 0.05), (lev(burst(n, (150, 0.9, 0.07, 1.0), (380, 0.9, 0.04, 0.5)), -28), 0.14)), 'close', 0.25)
@sound('hotel_into_picture', 2, THING + 1, fade=0.5)
def _(n, i):
    """Through the canvas: it gives, it is stretched, and the varnish closes behind one."""
    return halo(mix((lev(knock(n, 130, 0.2, 0.25, 'wood', 1.0), -24), 0), (lev(cloth(n, 0.5, 0.4), -25), 0.02), (lev(creak(n, 0.4, 70, 130, ((700, 10), (1500, 11), (2900, 9)), 0.3), -29), 0.08), (lev(squelch(n, 0.5, 230), -25), 0.3), *[(lev(pluck(hz(q), 1.6, 0.35, 1.3, (n, k)), -29), 0.45 + 0.07 * k) for k, q in enumerate((('A3', 'E4', 'B4'), ('G3', 'D4', 'A4'))[i])]), 0.25, 'dream', 1.2)
# ---- the Neighbour
@sound('hotel_neighbour_knock', 4, CALL - 1, fade=0.15)
def _(n, i):
    """One fist, on the other side of the paper. It means one to be counted."""
    return inside(shell(n, (176, 184, 170, 180)[i], -20, 0.20, 0.22), 'room', 0.2)
@sound('hotel_neighbour_press', 3, THING, fade=0.3)
def _(n, i):
    """Somebody large leans on a wall and listens."""
    d = (1.3, 1.1, 1.5)[i]; return inside(mix((lev(creak(n, d, 12, 24 + 3 * i, ((150, 8), (330, 9), (740, 9), (1500, 7)), 0.4), -25), 0), (lev(paper(n, 0.7, 0.35), -31), 0.2), (lev(crumbs(n, 14, d, 600, 2400, 0.005), -35), 0.1), (lev(breath(n, 1.2, 'in' if i % 2 else 'out', 330, 1.7), -32), d * 0.4)), 'room', 0.18)
@sound('hotel_neighbour_break', 2, BIG, fade=0.6)
def _(n, i):
    """Lath, plaster, paste and four sorts of wallpaper."""
    return inside(mix((shell(n, 118, -18, 0.3, 0.5), 0), (lev(burst(n, (82, 0.8, 0.28, 1.0), (240, 0.9, 0.16, 0.9), (900, 0.9, 0.09, 0.7), (2600, 0.9, 0.05, 0.3)), -17), 0), *[(lev(knock((n, k), float(seed((n, k)).uniform(240, 900)), 0.9, 0.05, 'wood', 0.4), -24 - k), 0.01 + 0.035 * k) for k in range(8)], (lev(tear(n, 0.6, 0.9), -21), 0.04), (lev(crumbs(n, 60, 1.6, 300, 2400, 0.008), -25), 0.1), (lev(puff(n, 1.4, 600, 0.6, 0.05), -28), 0.12), (lev(babble(n, 1, 'harsh', 'he', 1.4, 1.0, ipa=('hˈʌːh!', 'ɹˈɑːh!')[i]), -26), 0.25)), 'room', 0.28)
@sound('hotel_neighbour_reach', 2, THING, fade=0.3)
def _(n, i): return inside(mix((lev(tear(n, 0.4, 0.3), -27), 0), (lev(crumbs(n, 20, 0.6, 500, 2200, 0.006), -31), 0.05), (lev(cloth(n, 0.8, 0.6), -25), 0.15), (rug(n, 0.6, -33, 700), 0.2), (lev(knock(n, 640, 0.4, 0.05, 'wood', 0.3), -34), 0.75)), 'room', 0.16)
@sound('hotel_neighbour_pleased', 2, VOICE, fade=0.3)
def _(n, i): return inside(mix((lev(lp(babble(n, 2, 'old', 'he', 1.35, 1.1, ipa=('hˈʌ, hˈʌ.', 'mhˈm.')[i]), 1100, 2), -21), 0), (shell((n, 2), 190, -30, 0.12, 0.2), 0.75), (shell((n, 3), 196, -31, 0.12, 0.2), 0.95)), 'room', 0.3)

# ------------------------------------------------------------------------------------------------------------------ the winter garden

@sound('hotel_behind_garden', 2, SMALL, **HUSH)
def _(n, i):
    d = 2.9; r = seed(n); return behind(mix((lev(leaves(n, d * 0.95, 0.25), -25), 0), (lev(wind(n, d, 420, 0.5, 0.6, 1.2), -26), 0), *[(lev(bell(float(r.uniform(2300, 3300)), 0.2, 'chime', 0.10, 0.7, name=(n, k)), -34), 0.4 + 0.13 * k + (0.9 if k > 2 else 0)) for k in range(6)], (lev(drop(n, 800, 0.08), -33), 1.9)), d, 1700, 0.12)
@sound('hotel_watering', 3, SMALL + 1, fade=0.3)
def _(n, i): d = 0.9; return inside(mix((lev(pour(n, d, 520 + 40 * i, 640), -25), 0), (lev(paint(d, lambda t, f: hum(f, 4200, 0.9) * np.interp(t, [0, 0.12, d * 0.8, d], [0, 1, 0.8, 0]), n, 512), -31), 0.03), (lev(leaves(n, 0.7, 0.2), -31), 0.15), (lev(brass(n, 720, 0.25, 0.6), -36), 0)), 'close', 0.25)
@sound('hotel_bud_grow', 2, THING, fade=0.5)
def _(n, i):
    """It drinks, it stretches, and a hinge that was not there a moment ago says something."""
    return halo(mix((lev(creak(n, 1.0, 16, 52, ((420, 9), (980, 10), (2100, 9)), 0.4), -27), 0), (lev(leaves(n, 0.9, 0.3), -28), 0.1), (lev(brass(n, 1650, 0.2, 0.8), -32), 0.95), *[(lev(pluck(hz(q), 1.6, 0.4, 1.3, (n, k)), -28), 0.25 + 0.16 * k) for k, q in enumerate((('A3', 'C4', 'E4', 'A4'), ('G3', 'B3', 'D4', 'G4'))[i])]), 0.25, 'dream', 1.3)
@sound('hotel_bud_fall', 2, THING + 2, fade=0.4)
def _(n, i): return inside(mix((lev(knock(n, 1200, 0.8, 0.03, 'wood', 0.1), -28), 0), (lev(leaves(n, 0.6, 0.4), -25), 0.02), (lev(whoosh(n, 0.4, 200, 600, 0.8, 1.0), -29), 0.1), (leaf(n, 96, -20, 0.6), 0.48), (lev(brass(n, 1300, 0.3, 0.9), -28), 0.49), (leaf((n, 2), 128, -27, 0.4), 0.68)), 'room', 0.2)
@sound('hotel_behind_giant', 2, SMALL + 1, **HUSH)
def _(n, i): return behind(mix((lev(faster(rasp(n, 0.95, 25, 1.3), 0.5), -20), 0.05), (lev(breath(n, 1.0, 'out', 240, 2.4), -26), 1.95)), 2.9, 420)
@sound('hotel_giant_snore', 3, BIG, fade=0.8)
def _(n, i):
    """A snore with a room in it. The lamp on the nightstand answers."""
    d = (1.6, 1.8, 1.5)[i]; x = faster(rasp(n, d, 25 - 2 * i, 1.3), 0.5); return inside(mix((lev(lp(x, 1100, 1), -18), 0), (lev(thud(n, 38, 2.0, 0.9), -25), 0.4), (lev(creak(n, 1.6, 7, 13, ((120, 8), (270, 9), (600, 9)), 0.4), -31), 0.8), (lev(bell(2100, 1.4, 'glass', 0.9, 0.5, name=n), -42), 1.0), (lev(breath(n, 2.6, 'out', 210, 2.6), -23), d * 2.05)), 'hall', 0.4)
@sound('hotel_giant_stir', 2, BIG, fade=1.0)
def _(n, i):
    """An acre of blanket is pulled the other way."""
    return inside(mix((lev(faster(cloth(n, 1.6, 0.9), 0.5), -19), 0), (lev(creak(n, 2.4, 6, 14, ((90, 8), (210, 9), (480, 10), (1050, 8)), 0.45), -20), 0.3), (lev(faster(babble(n, 1, 'sleepy', 'he', 1.2, 1.6, shut=0.4, ipa=('mˈʊːm.', 'hˈɔːm.')[i]), 0.52), -21), 0.9), (lev(crumbs(n, 40, 2.0, 600, 2600, 0.006), -34), 0.8), (lev(thud(n, 34, 1.6, 0.9), -22), 0.5)), 'hall', 0.35)
@sound('hotel_giant_wake', 1, BIG + 1, fade=1.0)
def _(n, i): return inside(mix((lev(breath(n, 1.6, 'in', 230, 2.8), -20), 0), (lev(faster(babble(n, 1, 'harsh', 'he', 1.2, 1.4, ipa='hˈɑːʊ ˈɪz ðˈɛə?'), 0.48), -18), 1.2), (lev(burst(n, (46, 0.8, 0.5, 1.0), (120, 0.9, 0.2, 0.7)), -18), 1.9), (lev(faster(cloth(n, 1.2, 0.8), 0.5), -22), 1.0), (lev(creak(n, 1.6, 8, 20, ((100, 8), (230, 9), (520, 9)), 0.45), -23), 1.6)), 'hall', 0.35)

# ------------------------------------------------------------------------------------------------------------------ small things, and what is taken home

@sound('hotel_blinks', 2, SMALL, fade=0.1)
def _(n, i):
    """A lid, very near, behind a very small glass."""
    return inside(mix((lev(squelch(n, 0.10, 900), -30), 0), (lev(tick(n, 1300, 4200, 0.004), -34), 0.01), (lev(squelch((n, 2), 0.09, 1050), -33), 0.17 + 0.04 * i), (lev(brass(n, 2400, 0.08, 0.6), -42), 0.02)), 'close', 0.4)
@sound('hotel_through_pass', 2, THING - 1, fade=0.5)
def _(n, i):
    """One door is left and the other entered, and there is no time between them."""
    g = (('E5', 'B5'), ('D5', 'A5'))[i]; return halo(mix((lev(whoosh(n, 0.32, 260, 1200, 0.6, 0.9), -27), 0), (lev(reverse(bell(hz(g[0]), 0.4, 'glass', 0.5, 0.6, name=n)), -30), 0), (lev(bell(hz(g[1]), 1.6, 'glass', 1.4, 0.5, 0.003, 0.004, n), -27), 0.30), (rug(n, 0.2, -33), 0.32)), 0.3, 'hall', 1.2)
@sound('hotel_phone_pick', 2, THING - 1, fade=0.3)
def _(n, i): return inside(mix((lev(knock(n, 780, 0.6, 0.04, 'wood', 0.4), -26), 0), (lev(brass(n, 1900, 0.1, 0.8), -30), 0.02), (lev(knock((n, 2), 1150, 0.7, 0.02, 'wood', 0.2), -29), 0.09), (lev(filament(n, 0.9, 425, 0.25) * swell(0.9, 0.05, 0.3), -36), 0.22)), 'close', 0.25)
@sound('hotel_phone_dial', 3, THING - 2, fade=0.1)
def _(n, i):
    """The disc is drawn round, let go, and counts itself back."""
    k = (3, 5, 7)[i]; a = 0.12 + 0.03 * k; return inside(mix((lev(paint(a, lambda t, f: hum(f, 1500, 0.8) * np.interp(t, [0, 0.03, a], [0, 1, 0.8]), n, 512), -30), 0), (lev(knock(n, 900, 0.6, 0.025, 'wood', 0.2), -28), a), *[(lev(knock((n, j), 1500, 0.8, 0.012, 'wood', 0.1), -29), a + 0.06 + 0.052 * j) for j in range(k)], (lev(brass(n, 2300, 0.07, 0.7), -32), a + 0.08 + 0.052 * k)), 'close', 0.22)
def tone(d, f=425, rise=0.02):
    """The note of the exchange, as an earpiece gives it: never quite clean, and gone as if cut."""
    x = T(d); return telephone(np.sin(TAU * f * x) + 0.22 * np.sin(TAU * 2 * f * x + 0.4) + 0.12 * np.sin(TAU * 3 * f * x) + 0.05 * np.sin(TAU * 50 * x)) * swell(d, rise, rise)
def earpiece(name, d, db=-44):
    """A line that is open: a little of the sea, and the wire."""
    return lev(telephone(noise(d, (name, 'line'), 300, 3600, 0.7) * (0.6 + 0.4 * wander(d, 0.6, (name, 'w')))) * swell(d, 0.05, 0.2), db)
@sound('hotel_phone_tone', 1, THING - 4, fade=0.15)
def _(n, i):
    """It rings, but elsewhere."""
    return inside(mix((lev(tone(1.0), -27), 0.12), (earpiece(n, 1.4), 0)), 'close', 0.12)
@sound('hotel_phone_engaged', 1, THING - 4, fade=0.15)
def _(n, i): return inside(mix(*[(lev(tone(0.30), -27), 0.10 + 0.58 * k) for k in range(5)], (earpiece(n, 3.0), 0)), 'close', 0.12)
@sound('hotel_phone_dead', 1, THING - 3, fade=0.3)
def _(n, i):
    """The note runs down like a gramophone nobody has wound, and there is only the wire left."""
    d = 1.5; x = T(d); f = 425 * np.exp(-1.5 * np.clip(x - 0.25, 0, 9)) * (1 + 0.02 * np.sin(TAU * 5 * x)); p = np.cumsum(f) / SR
    y = telephone(np.sin(TAU * p) + 0.3 * np.sin(TAU * 2 * p) + 0.2 * np.sin(TAU * 3 * p)) * line(d, (0, 0), (0.02, 1), (0.9, 0.8), (d, 0))
    return inside(mix((lev(y, -26), 0.05), (lev(knock(n, 700, 0.5, 0.03, 'wood', 0.3), -33), 1.42), (earpiece(n, 2.3, -40), 0)), 'close', 0.14)

# ------------------------------------------------------------------------------------------------------------------ the air of these floors

@sound('air_hotel_linen', 1, AIR - 5, **HOW)
def _(n, i):
    """Behind so much washing one hears oneself. The sheets move, a little, one after the other, and somewhere a mangle has been left running."""
    d = 40 + S; m = both(lambda s: paint(d, lambda t, f: hum(f, 330, 0.7) + 0.3 * hum(f, 900, 0.7), (n, s, 'mangle'), 1024) * (0.55 + 0.45 * np.sin(TAU * T(d) * 26 / d)) ** 2)
    return mix((lev(both(lambda s: paint(d, lambda t, f: hum(f, 520, 0.95) + 0.3 * hum(f, 1900, 0.8), (n, s, 'cloth'), 1024) * wander(d, 1.1, (n, s, 'stir')) ** 2.2), -34), 0), (lev(bed_(n, d, (45, -10), (90, -1), (190, 0), (420, -11), (1200, -28), (5000, -50), slow=6.0, sway=0.2), -33), 0), (lev(np.stack([lp(c, 600, 1) for c in m]), -42), 0), (lev(lamps(n, d), -44), 0), (lev(hold(hz('C3'), d, n, 'm', 5, 0.05, 20, 0.8), -42), 0), d=d)
@sound('air_hotel_flood', 1, AIR - 3, **HOW)
def _(n, i):
    """A lake lies under the ceiling. It rocks, it laps at the lustres, and it lets go of a drop now and then, upwards."""
    d = 44 + S; lap = both(lambda s: grains(d, 1.1, lambda r, t: add(splash((n, s, round(t, 3)), 0.5, 0.12) * 0.5, bubbles((n, s, round(t, 3), 'b'), 0.4, 8, 240, 700) * 0.4) * float(r.uniform(0.3, 1.0)), (n, s, 'lap')))
    drips = strewn(n, d, 0.7, lambda k, r: reverse(drop(k, float(r.uniform(480, 1300)), 0.10, float(r.uniform(0.2, 0.6)))) * float(r.uniform(0.3, 1.0)))
    return mix((lev(both(lambda s: paint(d, lambda t, f: curve(f, (40, -10), (90, 0), (200, -2), (460, -8), (1100, -18), (4000, -36)), (n, s, 'lake'), 2048) * (0.6 + 0.4 * wander(d, 2.6, (n, s, 'swell')))), -31), 0), (lev(np.stack([lp(c, 1400, 1) for c in lap]), -37), 0), (lev(inside(drips, 'hall', 0.7)[:, :int(SR * d)], -40), 0), (lev(hold(hz('D2'), d, n, 'u', 5, 0.08, 17, 0.8), -38), 0), (lev(inside(bowls(n, d, ('D5', 'A4', 'E5', 'B4'), 9), 'hall', 0.8)[:, :int(SR * d)], -43), 0), d=d)
@sound('air_hotel_upside', 1, AIR - 4, **HOW)
def _(n, i):
    """The furniture hangs by its feet and creaks. Whatever fell out of the drawers has fallen upwards."""
    d = 42 + S; hang = strewn((n, 'hang'), d, 0.35, lambda k, r: creak(k, float(r.uniform(0.5, 1.1)), float(r.uniform(9, 18)), float(r.uniform(14, 30)), ((210, 9), (480, 10), (1050, 9)), 0.4) * float(r.uniform(0.3, 1.0)))
    g = both(lambda s: reverse(gale((n, s), d, 180, 0.5, 0.6, 5.0)[0])); return mix((lev(bed_(n, d, (42, -10), (78, 0), (150, -2), (330, -10), (900, -24), (4000, -46), slow=7.0, sway=0.3), -31), 0), (lev(g, -36), 0), (lev(inside(hang, 'hall', 0.5)[:, :int(SR * d)], -42), 0), (lev(lamps(n, d, 98.0), -42), 0), (lev(hold(hz('B2'), d, n, 'o', 5, 0.07, 13, 0.8), -40), 0), (lev(hold(hz('F#3'), d, (n, 2), 'o', 4, 0.07, 19, 0.9, 0.4), -44), 0), (lev(strewn((n, 'glass'), d, 0.3, lambda k, r: bell(float(r.uniform(2600, 4400)), 0.8, 'glass', 0.6, 0.5, name=k) * float(r.uniform(0.2, 1.0))), -47), 0), d=d)
@sound('air_hotel_garden', 1, AIR - 4, **HOW)
def _(n, i):
    """Leaves that grow, water that is on its way to them, crickets, and a night that is not ours over the glass."""
    d = 46 + S; r = seed(n); cr = np.zeros((2, int(SR * d)))
    for j in range(4):
        f, rate, q = float(r.uniform(3300, 4600)), float(r.uniform(1.6, 2.6)), float(r.uniform(0.1, 0.9)) * math.pi / 2; x = T(d); k = round(rate * d) / d; pulse = np.clip(np.sin(TAU * k * x + j), 0, 1) ** 6 * (0.5 + 0.5 * np.sign(np.sin(TAU * round(24 * d) / d * x)))
        y = np.sin(TAU * f * x) * np.convolve(pulse, np.hanning(180) / 90, 'same') * (0.4 + 0.6 * wander(d, 5.0, (n, j))); cr += np.stack([y * math.cos(q), y * math.sin(q)])
    drips = strewn(n, d, 0.5, lambda k, r_: drop(k, float(r_.uniform(700, 1500)), 0.07, 0.4) * float(r_.uniform(0.3, 1.0)))
    return mix((lev(both(lambda s: paint(d, lambda t, f: hum(f, 1500, 1.0) + 0.6 * hum(f, 4200, 0.8), (n, s, 'leaves'), 1024) * wander(d, 1.4, (n, s, 'move')) ** 2.4), -37), 0), (lev(gale(n, d, 320, 0.45, 0.7, 5.5, 0.1), -36), 0), (lev(bed_(n, d, (50, -9), (110, 0), (260, -5), (700, -17), (2500, -34), (8000, -56), slow=6.0, sway=0.25), -34), 0), (lev(inside(cr, 'hall', 0.4)[:, :int(SR * d)], -46), 0), (lev(inside(drips, 'glass', 0.5)[:, :int(SR * d)], -44), 0), (lev(hold(hz('G2'), d, n, 'm', 5, 0.05, 21, 0.8), -40), 0), (lev(hold(hz('D3'), d, (n, 2), 'm', 4, 0.05, 15, 0.9, 0.3), -43), 0), d=d)
