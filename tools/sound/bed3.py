"""Under the bed, beyond the back of the wardrobe: the rooms of other children, what comes there in the dark and what helps against it; the books on the shelf; what one brings home. Written with the helpers of bed.py."""
from .bed2 import *
from .kit import _saw
from .music import pno

# ------------------------------------------------------------------------------------------------------------------ the way there, and the four fears

@sound('bed_little_door', 3, THING - 1, fade=0.25)
def _(n, i):
    """A door for somebody no larger than oneself: a hook out of its eye, thin wood, a hinge that has been drawn on and turns all the same."""
    d = 0.62 + 0.08 * i; return small(mix((lev(clink(n) if i == 1 else tin(n, 2300, 0.05, 0.4, 0.05), -31), 0), (lev(knock(n, 520 + 40 * i, 0.5, 0.05, 'wood', 0.5), -28), 0.03), (lev(groan(n, d, (0, 150 + 14 * i), (d * 0.5, 232), (d, 176), body=((420, 6), (910, 7), (1720, 7), (3000, 6))), -26), 0.08), (lev(cloth(n, 0.5, 0.95), -36), 0.3), (lev(knock((n, 2), 400, 0.35, 0.05, 'wood', 0.6), -33), d + 0.06)), 0.35)

@sound('bed_tile_falls', 4, THING, fade=0.9)
def _(n, i):
    """A piece of the floor lets go. One waits to hear it strike the ground, and it does not."""
    d = 1.9; f = (1.0, 1.12, 0.92, 1.06)[i]; return mix((lev(small(tower(n, 0.32, 26, 44, 0.75), 0.3), -25), 0), (lev(small(knock(n, 210 * f, 0.6, 0.10, 'wood', 1.0), 0.3), -23), 0.26), (lev(small(crumbs(n, 6, 0.3, 700, 2600, 0.008), 0.3), -32), 0.28),
        (lev(inside(whoosh(n, d, 520 * f, 90, 0.12, 0.8, 0.1) * line(d, (0, 0), (0.12, 1), (d, 0)), 'deep', 0.55), -28), 0.34), *[(lev(inside(knock((n, k), 150 * f * (1 - 0.1 * k), 0.4, 0.1, 'wood', 0.8), 'deep', 0.8), -33 - 5 * k), 0.75 + 0.55 * k) for k in range(2)])
@sound('bed_falling', 2, CALL - 2, fade=1.0)
def _(n, i):
    """In dreams one falls through the middle of oneself: the stomach stays above, the air goes by, and then it is only a ceiling."""
    d = 2.2; return mix((lev(whoosh(n, d, 180, 760 + 80 * i, 0.55, 0.9, 0.3), -22), 0), (lev(hp(wind(n, d, 420, 0.9, 0.5, 0.7), 120) * line(d, (0, 0), (0.9, 1), (d, 0)), -26), 0), (lev(cloth(n, 1.6, 0.6), -31), 0.2), (lev(breath(n, 0.45, 'in', 1300, 1.0), -27), 0.02), (lev(inside(drop(n, 96, 0.4, -0.6), 'deep', 0.5), -25), 0.1))

def bill(name, f=1.0):
    """Two long boards of horn that strike each other."""
    return mix((knock(name, 620 * f, 0.9, 0.05, 'wood', 0.5), 0), (knock((name, 2), 1130 * f, 0.9, 0.03, 'wood', 0.2), 0.004, 0.6), (tick((name, 't'), 1500, 6500, 0.004), 0, 0.5))
def croak(name, d=0.5, f=74.0, size=2.2):
    """A voice that has to come up a very long neck."""
    return beast(name, d, f, size, 0.62, 0.25, [(0, 'm'), (d * 0.2, 'o'), (d * 0.75, 'a'), (d, 'm')], 0.12, 0.3, 0.5)
@sound('bed_heron_rises', 3, CALL, fade=0.8)
def _(n, i): return room(mix((lev(flutter(n, 1.1, (9, 8, 10)[i], 420, 1.6) * swell(1.1, 0.3, 0.5), -26), 0), (lev(croak(n, 0.62, (74, 68, 80)[i]), -23), 0.45), (lev(creak(n, 0.9, 22, 34, ((260, 8), (610, 9), (1300, 9))), -33), 0.05), (lev(rag(n, 0.9), -30), 0.1), (lev(bill(n, 0.9), -31), 1.14)), 0.45)
@sound('bed_heron_steps', 4, CALL - 3, fade=1.0)
def _(n, i):
    """Down there somebody sets down a foot, and the leg to it is as high as a house."""
    f = (1.0, 0.92, 1.06, 0.96)[i]; return inside(mix((lev(burst(n, (62 * f, 0.7, 0.40, 1.0), (190 * f, 0.9, 0.12, 0.45)), -22), 0.25), (lev(tower(n, 0.55, 12, 21, 1.1), -30), 0), (lev(knock(n, 170 * f, 0.4, 0.14, 'wood', 0.9), -29), 0.25), (lev(sand(n, 0.7, 0.05, 0.5), -37), 0.3)), 'deep', 0.5)
@sound('bed_heron_snaps', 3, CALL, fade=0.5)
def _(n, i): return room(mix((lev(whoosh(n, 0.26, 300, 1500, 0.8, 0.8), -24), 0), (lev(bill(n, 0.78 + 0.05 * i), -19), 0.24), (lev(knock((n, 't'), 240, 0.7, 0.13, 'wood', 1.0), -23), 0.26), (lev(crumbs(n, 9, 0.4, 700, 3000, 0.008), -30), 0.28), (lev(bill((n, 2), 0.84), -28), 0.46), (lev(croak(n, 0.34, 88, 2.0), -28), 0.5)), 0.35)

@sound('bed_tap_drips', 5, SMALL - 1, fade=0.5)
def _(n, i): return inside(mix((lev(drop(n, (760, 820, 700, 790, 860)[i], 0.10, 0.6), -25), 0), (lev(ring(tick(n, 700, 5200, 0.003), 1450 + 90 * i, 10), -30), 0.0), (lev(drop((n, 2), 1240 + 70 * i, 0.05, 0.4), -34), 0.09 + 0.02 * (i % 3))), 'well', 0.55)
@sound('bed_tap_runs', 4, THING - 3, fade=0.8)
def _(n, i):
    """An old tap that has been turned on and cannot be turned off: it coughs, and what falls falls into what is there already."""
    d = 2.7; run = add(sand(n, d, 0.2, 0.35) * 0.7, bubbles(n, d, 34, 260, 900) * 1.0, noise(d, (n, 'low'), 90, 520, 0.6) * 0.35 * (0.6 + 0.4 * wander(d, 0.08, (n, 'w')))) * swell(d, 0.4, 0.7)
    return inside(mix((lev(run, -25), 0), (lev(groan(n, 0.5, (0, 88 + 6 * i), (0.5, 96), body=((330, 9), (680, 9), (1250, 9)), dry=0.8), -36), 0.5 + 0.3 * i), (lev(bubbles((n, 2), 0.8, 9, 110, 260), -29), 0.9)), 'well', 0.3)
@sound('bed_pike_comes', 3, CALL - 1, fade=0.9)
def _(n, i):
    """Something as long as a carpet turns over under the water."""
    d = 1.8; return inside(mix((lev(lp(whoosh(n, d, 70, 260 + 30 * i, 0.45, 1.0), 900, 1), -21), 0), (lev(bubbles(n, 1.4, 20, 70, 330, lambda t: min(1, t / 0.5)), -25), 0.2), (lev(beast(n, 1.1, 34 + 3 * i, 4.0, 0.7, 0.8, None, 0.1, 0.5, 0.0), -27), 0.35), (lev(splash(n, 0.5, 0.05), -33), 1.0)), 'well', 0.45)
@sound('bed_pike_bites', 3, CALL + 1, fade=0.6)
def _(n, i): return room(mix((lev(splash(n, 0.9, 0.9), -20), 0), (lev(bill(n, 0.6 + 0.04 * i), -21), 0.05), (lev(crumbs(n, 7, 0.05, 900, 3400, 0.004), -26), 0.05), (lev(burst(n, (80, 0.8, 0.22, 1.0), (260, 0.9, 0.09, 0.5)), -21), 0.04), (lev(bubbles(n, 0.8, 30, 300, 1300), -29), 0.15), (lev(squelch(n, 0.3, 240), -30), 0.1)), 0.3)
@sound('bed_pike_bumps', 3, CALL, fade=0.9)
def _(n, i): return room(mix((lev(burst(n, (68, 0.7, 0.34, 1.0), (210, 0.9, 0.12, 0.5)), -20), 0), (lev(tower(n, 0.9, 13 + i, 24, 1.0), -27), 0.04), (lev(splash(n, 0.8, 0.3), -28), 0.1), (lev(bubbles(n, 0.7, 14, 120, 420), -30), 0.2), (lev(spring(n, 140, 96, 0.9, 5, 0.4), -34), 0.05)), 0.4)
@sound('bed_plug_tug', 4, THING - 1, fade=0.15)
def _(n, i): return small(mix((lev(chain(n, 0.30 + 0.04 * i, 7, 3000 + 160 * i), -27), 0), (lev(groan(n, 0.26, (0, 210 + 18 * i), (0.18, 330), (0.26, 280), body=((560, 6), (1200, 6), (2300, 6)), rough=0.2), -28), 0.06), (lev(knock(n, 300, 0.4, 0.05, 'wood', 0.5), -33), 0.28)), 0.3)
@sound('bed_plug_out', 2, CALL - 2, fade=0.9)
def _(n, i):
    """It is out; and all of the water has somewhere to go."""
    d = 2.6; x = T(d); gulp = sum(fit(np.concatenate([silence(0.32 + 0.30 * k * (1 - 0.03 * k)), drop((n, k), 190 + 22 * (k % 3) + 6 * i, 0.16, 1.1) * (1 - 0.09 * k)]), len(x)) for k in range(7))
    return inside(mix((lev(drop(n, 240, 0.12, 1.8), -20), 0), (lev(chain(n, 0.4, 8, 2700), -31), 0.03), (lev(burst(n, (110, 0.8, 0.12, 1.0), (420, 0.9, 0.06, 0.5)), -23), 0), (lev(gulp, -23), 0), (lev(bubbles(n, d - 0.4, 30, 160, 700) * line(d - 0.4, (0, 0), (0.5, 1), (d - 0.4, 0)), -27), 0.3), (lev(lp(whoosh(n, d - 0.3, 160, 90, 0.4, 0.8), 700, 1), -30), 0.2)), 'well', 0.4)

@sound('bed_thunder', 4, BIG - 1, fade=1.6)
def _(n, i):
    """It is over the roof. First it tears, then it is dropped, and then it rolls away over other people's houses."""
    r = seed(n); d = (4.2, 3.6, 4.8, 4.0)[i]; roll = noise(d, (n, 'roll'), 28, 210, 0.7) * (0.25 + 0.75 * wander(d, 0.17, (n, 'r')) ** 1.6) * line(d, (0, 0), (0.12, 1), (d * 0.35, 0.8), (d, 0)); mid = noise(d, (n, 'mid'), 160, 900, 0.6) * wander(d, 0.09, (n, 'm')) ** 2.5 * line(d, (0, 0.6), (0.4, 0.7), (d * 0.6, 0.15), (d, 0))
    p = [(lev(burst((n, k), (46 + 5 * k, 0.8, 0.7, 1.0), (130, 0.9, 0.26, 0.5), (420, 0.9, 0.08, 0.2)), -17 - 2 * k), 0.10 + float(q)) for k, q in enumerate(np.cumsum(np.r_[0.0, r.uniform(0.18, 0.5, 3)]))]
    crack = tear(n, 0.30, 0.9) * line(0.30, (0, 0.3), (0.1, 1), (0.30, 0.2)); return inside(mix((lev(lp(crack, 4200, 1), -24 if i % 2 == 0 else -30), 0), *p, (lev(roll, -18), 0.12), (lev(mid, -26), 0.1)), 'far', 0.45)
@sound('bed_lug_pushes', 3, THING + 1, fade=0.3)
def _(n, i): return small(mix((lev(whoosh(n, 0.2, 160, 420, 0.6, 0.9), -26), 0), (lev(fluff(n, 0.32, 120), -22), 0.10), (lev(thud(n, 74, 0.18), -23), 0.10), (lev(woolly(babble(n, 1, 'old', 'he', 1.45, 1.2, ipa=('hˈʌm.', 'hˈm.', 'ˈʊh.')[i]), 1100), -26), 0.14), (lev(rag(n, 0.5), -31), 0.12)), 0.35)

def reed(f, d, name, press=1.0):
    """A tongue of brass in a wind of one's own making; there are two of them, and they do not quite agree."""
    x = T(d); y = sum(_saw(np.cumsum(f * q * (1 + 0.002 * np.sin(TAU * 5.3 * x))) / SR, min(18, int(9000 / f))) * a for q, a in ((1.0, 1.0), (1.0065, 0.7), (2.003, 0.25))); return lp(eq(y, ('peak', 1100, 5, 1.0), ('peak', 420, -3, 1.0)), 3600, 1) * swell(d, 0.05, 0.10) * (0.8 + 0.2 * wander(d, 0.2, (name, 'air'))) * press
def line_of(voice, seq, t0=0.0, gap=1.0):
    """Notes one after another: ((note, seconds), ...)."""
    p, t = [], t0
    for q, d in seq:
        if q != '-': p.append((voice(hz(q), d, (q, t)), t))
        t += d * gap
    return mix(*p)
@sound('bed_box_sings', 3, THING - 1, fade=0.5)
def _(n, i):
    """The box she likes best: the comb is long, and the drum in it turns slower than one breathes."""
    q = ((('A5', 0.55), ('E5', 0.45), ('C6', 0.9)), (('B5', 0.5), ('G5', 0.5), ('A5', 0.9)), (('E6', 0.5), ('C6', 0.45), ('G5', 1.0)))[i]; return small(mix((lev(line_of(lambda f, d, k: box(f, d * 1.8, 0.7, (n, k)), q), -23), 0), (lev(line_of(lambda f, d, k: box(f / 2, d * 2.0, 0.5, (n, k, 'low')), q[:1] + (('-', 0.45),) + q[2:]), -30), 0.02), (lev(ratchet(n, 11, 0.17, 1500, 0, 0.2), -42), 0)), 0.45)
@sound('bed_box_shuts', 2, CALL - 2, fade=1.4)
def _(n, i):
    """The lid is down. Somebody in there sighs, and it is not a bad sigh."""
    return small(mix((lev(knock(n, 300 + 30 * i, 0.7, 0.10, 'wood', 1.0), -21), 0), (lev(tin(n, 2100, 0.07, 0.6, 0.1), -28), 0.05), (lev(box(hz('A5'), 1.4, 0.4, n), -31), 0.0), (lev(inside(lp(breath(n, 1.5, 'out', 520, 1.2), 900, 1), 'wood', 0.6), -27), 0.35), (lev(inside(lp(kid(n, 1, 'sleepy', 0.8, 1.6, 0.8), 800, 1), 'wood', 0.6), -31), 0.5), (lev(cloth(n, 0.7, 0.95), -36), 0.3)), 0.4)

# ------------------------------------------------------------------------------------------------------------------ what is loud, what sings, and who lives there

@sound('bed_rings_pirates', 3, CALL - 1, fade=1.2)
def _(n, i):
    """A ship's bell: two strokes, as on watch."""
    f = 830 * (1 + 0.01 * (i - 1)); one = lambda k, g: add(modes(2.6, [(f * 0.5, 0.35, 2.2), (f, 1.0, 1.9), (f * 1.19, 0.5, 1.4), (f * 1.52, 0.45, 1.2), (f * 2.0, 0.6, 1.1), (f * 2.74, 0.4, 0.6), (f * 3.76, 0.25, 0.4)], 0.0006, (n, k)), fit(tick((n, k), 1800, 8000, 0.003) * 0.4, int(SR * 2.6))) * g
    return room(mix((one(0, 1.0), 0), (one(1, 0.8), 0.30 + 0.02 * i)), 0.3)
@sound('bed_rings_space', 3, CALL - 1, fade=1.0)
def _(n, i):
    """A beater goes over seven bars, up or down."""
    q = ['C5', 'D5', 'E5', 'F5', 'G5', 'A5', 'B5']; q = q if i != 1 else q[::-1]; return room(mix(*[(add(bell(hz(a), 1.5, 'celesta', 1.1, 1.3, 0.001, 0.0006, (n, k)), fit(tick((n, k), 2200, 9000, 0.002) * 0.25, int(SR * 1.5))) * (0.8 + 0.05 * k), 0.055 * k * (1 + 0.1 * (i == 2))) for k, a in enumerate(q)]), 0.3)
@sound('bed_rings_castle', 3, CALL, fade=2.0)
def _(n, i):
    """A gong as large as a tray: it says its word, and afterwards goes on thinking about it."""
    f = 148 * (1 + 0.02 * (i - 1)); d = 3.6; slow = modes(d, [(f, 1.0, 3.2), (f * 1.004, 0.6, 2.9)], 0.004, n); high = modes(d, [(f * q, a, l) for q, a, l in ((1.48, 0.7, 2.8), (2.02, 0.7, 2.4), (2.71, 0.6, 2.0), (3.36, 0.5, 1.6), (4.12, 0.45, 1.3), (5.31, 0.35, 1.0), (6.9, 0.3, 0.8), (9.2, 0.2, 0.5))], 0.012, (n, 2))
    swellup = line(d, (0, 0.55), (0.25, 1.0), (d, 0)); return room(mix((lev(slow, -21), 0), (lev(high * swellup, -22), 0), (lev(burst(n, (120, 0.8, 0.12, 1.0), (360, 0.9, 0.06, 0.4)), -26), 0)), 0.25)
@sound('bed_rings_dinos', 3, CALL, fade=0.5)
def _(n, i):
    """A drum with a real skin; two sticks."""
    hit = lambda k, g: add(modes(0.6, [(92 + 4 * i, 1.0, 0.34), (147, 0.6, 0.22), (198, 0.5, 0.16), (262, 0.3, 0.12)], 0.0015, (n, k)), fit(knock((n, k), 520, 0.7, 0.03, 'wood', 0.2) * 0.3, int(SR * 0.6)), fit(noise(0.08, (n, k, 's'), 300, 2600) * die(0.08, 0.05) * 0.25, int(SR * 0.6))) * g
    return room(mix(*[(hit(k, g), t) for k, (t, g) in enumerate((((0, 1.0), (0.17, 0.6), (0.30, 0.95)), ((0, 0.8), (0.12, 0.7), (0.24, 0.8), (0.40, 1.0)), ((0, 1.0), (0.22, 1.0)))[i])]), 0.3)
@sound('bed_rings_dacha', 3, CALL, fade=0.9)
def _(n, i):
    """Two lids. One is of enamel, and does not ring as long as the other."""
    r = seed(n); return room(mix((lev(plate(n, 640 + 40 * i, 1.0, 0.6), -21), 0), (lev(plate((n, 2), 910 + 50 * i, 0.8, 0.34), -23), 0.004), (lev(tin(n, 760, 0.3, 1.0, 0.5), -24), 0), *[(lev(tin((n, k), 700 + 60 * k, 0.10, 0.7, 0.2), -30 - 2 * k), 0.10 + 0.07 * k * float(r.uniform(0.8, 1.2))) for k in range(4)]), 0.3)

@sound('bed_sings_pirates', 3, THING, fade=0.5)
def _(n, i):
    """A squeeze-box that knows three bars of a shanty."""
    q = ((('G4', 0.3), ('C5', 0.3), ('E5', 0.3), ('D5', 0.3), ('C5', 0.7)), (('E5', 0.3), ('E5', 0.3), ('F5', 0.3), ('E5', 0.3), ('D5', 0.7)), (('D5', 0.3), ('B4', 0.3), ('G4', 0.3), ('A4', 0.3), ('G4', 0.7)))[i]
    return small(mix((lev(line_of(lambda f, d, k: reed(f, d * 0.96, (n, k)), q), -24), 0.05), (lev(mix(*[(add(reed(hz(a), 0.24, (n, a, k)), reed(hz(b), 0.24, (n, b, k))), 0.3 * k) for k, (a, b) in enumerate((('C3', 'G3'), ('E3', 'C4'), ('C3', 'G3'), ('E3', 'C4'), ('C3', 'G3')))]), -31), 0.05), (lev(breath(n, 1.9, 'in', 420, 1.0), -36), 0), *[(lev(plastic((n, k), 1500, 0.02, 0.2), -38), 0.05 + 0.3 * k) for k in range(5)]), 0.35)
@sound('bed_sings_space', 3, THING - 1, fade=0.4)
def _(n, i):
    """Out of a speaker the size of a thumbnail: a voice made of three wires, that counts, and is proud of it."""
    q = ((660, 0.12), (880, 0.12), (0, 0.08), (660, 0.12), (990, 0.2), (0, 0.1), (1320, 0.12), (880, 0.3)), ((990, 0.1), (0, 0.06), (990, 0.1), (0, 0.06), (740, 0.16), (1110, 0.16), (880, 0.34)), ((520, 0.2), (780, 0.1), (1040, 0.1), (0, 0.1), (780, 0.12), (1170, 0.12), (1560, 0.26)); p, t = [], 0.03
    for k, (f, d) in enumerate(q[i]):
        if f: x = T(d); p.append(((np.sign(np.sin(TAU * f * x)) * 0.5 + 0.5 * np.sin(TAU * f * x + 2.2 * np.sin(TAU * f * 1.5 * x))) * swell(d, 0.004, 0.02), t))
        t += d
    return small(mix((lev(eq(hp(lp(mix(*p), 3800, 2), 420), ('peak', 1700, 7, 1.4)), -25), 0), (lev(lp(ratchet(n, 9, 0.16, 900, 0, 0.6), 2600, 1), -36), 0)), 0.3)
@sound('bed_sings_castle', 3, THING - 1, fade=0.6)
def _(n, i):
    """A round box on whose lid somebody turns on one toe: a waltz, and there is one tooth missing in its comb."""
    q = ((('E6', 0.3), ('C6', 0.3), ('G5', 0.3), ('A5', 0.6)), (('F6', 0.3), ('-', 0.3), ('A5', 0.3), ('G5', 0.6)), (('D6', 0.3), ('E6', 0.3), ('F6', 0.3), ('E6', 0.6)))[i]; return small(mix((lev(line_of(lambda f, d, k: box(f, d * 2.2, 0.75, (n, k)), q), -24), 0), (lev(line_of(lambda f, d, k: box(f, d * 2.4, 0.5, (n, k, 'b')), (('C5', 0.3), ('G5', 0.3), ('E5', 0.9))), -31), 0), (lev(ratchet(n, 14, 0.11, 1800, 0, 0.15), -43), 0)), 0.4)
@sound('bed_sings_dinos', 3, THING + 1, fade=0.4)
def _(n, i):
    """A bellows, a card with teeth, a jaw of rubber. What comes out of it is quite a good roar."""
    d = (1.25, 0.95, 1.4)[i]; return small(mix((lev(eq(lp(beast(n, d, (72, 84, 66)[i], 1.6, 0.55, 0.1, [(0, 'm'), (d * 0.25, 'a'), (d * 0.7, 'o'), (d, 'm')], 0.25, 0.3, 0.4), 2600, 1), ('peak', 640, 5, 1.2)), -23), 0.10), (lev(ratchet(n, 8, 0.05, 1300, 0.2), -32), 0), (lev(plastic(n, 700, 0.05, 0.6), -30), d + 0.08), (lev(breath(n, d, 'out', 700, 1.2), -34), 0.1)), 0.35)
@sound('bed_sings_dacha', 3, THING - 2, fade=0.4)
def _(n, i):
    """The clock off the wall: a pendulum, a bird that puts its head out, and a bellows for each of its two notes."""
    t = [(add(knock((n, k), 880 if k % 2 else 760, 0.7, 0.03, 'wood', 0.3), tin((n, k), 1700, 0.03, 0.3, 0.05) * 0.4), 0.5 * k) for k in range(4)]; x = [(lev(a, -29), b) for a, b in t]
    if i != 1: x += [(lev(pipe(hz(q) * 1.0, 0.24, 0.5, 0.03, 0.07, 0.002, (n, q)), -25), s) for q, s in (('E5', 0.62), ('C5', 0.92))] + [(lev(knock(n, 1250, 0.6, 0.02, 'wood', 0.1), -31), 0.55)]
    else: x += [(lev(ratchet(n, 6, 0.045, 1500, 0.1), -33), 0.7)]
    return small(mix(*x), 0.35)

@sound('bed_host_pirates', 5, VOICE - 1, fade=0.15)
def _(n, i):
    """A parrot: he has heard people talk all his life, and does it through a nose of horn."""
    k = (2, 3, 1, 4, 2)[i]; v = kid(n, k, 'harsh', 0.66, 0.82); v = eq(hp(v, 420), ('peak', 1500, 7, 1.3), ('peak', 3100, 6, 1.6)); v = v * (0.6 + 0.4 * np.sign(np.sin(TAU * 71 * T(len(v) / SR)))[:len(v)]); d = 0.26; sq = line(d, (0, 1150), (0.08, 1900 + 120 * i), (d, 900)); s = (np.sin(TAU * np.cumsum(sq) / SR) + 0.5 * np.sin(TAU * np.cumsum(sq * 2.02) / SR)) * swell(d, 0.02, 0.08) * (0.6 + 0.4 * np.sin(TAU * 63 * T(d)))
    return small(mix((lev(v, -23), 0), *([(lev(s, -26), len(v) / SR + 0.03)] if i % 2 == 0 else []), (lev(tick(n, 1800, 6000, 0.004), -33), 0)), 0.3)
@sound('bed_host_space', 5, VOICE - 2, fade=0.15)
def _(n, i):
    """A robot of tin: a voice that has been through a pipe, and a relay that closes after each word."""
    k = (3, 2, 4, 2, 3)[i]; v = babble(n, k, 'trade', 'he', 0.98, 1.0, 0.1); d = len(v) / SR; x = T(d)[:len(v)]; c = np.sign(np.sin(TAU * 108 * x)) * 0.5 + 0.5 * np.sin(TAU * 216 * x); v = add(v * c, v * 0.25); v = eq(hp(lp(v, 3400, 1), 260), ('peak', 900, 5, 2.0), ('peak', 2100, 6, 2.5))
    return small(mix((lev(add(v, ring(v, 1340, 14) * 0.5), -24), 0.03), (lev(tin(n, 1900, 0.03, 0.5, 0.05), -31), 0), (lev(tin((n, 2), 1500, 0.03, 0.5, 0.05), -32), d + 0.05), (lev(np.sin(TAU * (1320 if i % 2 else 990) * T(0.09)) * swell(0.09, 0.005, 0.03), -31), d + 0.10)), 0.3)
@sound('bed_host_castle', 5, VOICE - 1, fade=0.15)
def _(n, i):
    """A knight. There is a helmet round every word, and he means each of them."""
    v = babble(n, (3, 4, 2, 5, 3)[i], 'old', 'he', 1.02, 1.12, 0.2); v = add(lp(v, 1500, 1), ring(v, 420, 7) * 0.9, ring(v, 960, 9) * 0.5); return small(mix((lev(v, -23), 0.02), (lev(tin(n, 1250, 0.09, 0.5, 0.2), -33), 0), (lev(tin((n, 2), 1050, 0.08, 0.4, 0.2), -35), len(v) / SR)), 0.4)
@sound('bed_host_dinos', 5, VOICE - 1, fade=0.2)
def _(n, i):
    """One with three horns, or two: low, through the nose, and very polite."""
    d = (0.95, 0.7, 1.15, 0.6, 0.85)[i]; return small(mix((lev(eq(beast(n, d, (92, 104, 84, 112, 97)[i], 2.0, 0.22, 0.15, [(0, 'm'), (d * 0.3, 'u'), (d * 0.6, 'o'), (d, 'm')], (0.3, 0.45, 0.2, -0.2, 0.35)[i], 0.2, 0.0), ('peak', 300, 4, 1.0)), -23), 0), (lev(breath(n, 0.4, 'out', 700, 1.2), -31), d - 0.05), (lev(thud(n, 105, 0.07), -33), d * 0.5)), 0.35)
@sound('bed_host_dacha', 5, VOICE - 2, fade=0.2)
def _(n, i):
    """The cat on the stove: she says little, and says it with her mouth nearly shut."""
    d = (0.7, 0.5, 0.85, 0.42, 0.75)[i]; f = ((0, 430), (0.25, 610), (1, 380)), ((0, 520), (0.4, 640), (1, 500)), ((0, 380), (0.35, 560), (1, 330)), ((0, 590), (0.3, 690), (1, 560)), ((0, 460), (0.5, 520), (1, 600)); m = throat(cords(line(d, *[(a * d, b) for a, b in f[i]]) * (1 + 0.02 * np.sin(TAU * 6 * T(d))), d, 0.03, 0.08, 0.05, 0.55, n), [(0, 'm'), (d * 0.2, 'i'), (d * 0.55, 'a'), (d * 0.85, 'u'), (d, 'm')], 0.62)
    g = 0.9; purr = noise(g, (n, 'p'), 60, 900, 0.5) * (0.5 + 0.5 * np.sign(np.sin(TAU * 25 * T(g)))) * swell(g, 0.2, 0.3); return small(mix((lev(eq(m, ('peak', 1300, 4, 1.0)), -24), 0), (lev(lp(purr, 700, 1), -28), d * 0.7)), 0.3)

# ------------------------------------------------------------------------------------------------------------------ the books

@sound('bed_page_turns', 4, THING - 1, fade=0.25)
def _(n, i):
    """A leaf as large as a sail."""
    d = 0.95 + 0.08 * i; return small(mix((lev(whoosh(n, d, 180, 620 + 50 * i, 0.5, 1.0), -26), 0), (lev(paper(n, d, 0.35), -25), 0.02), (lev(paper((n, 2), 0.3, 0.7), -29), d * 0.75), (lev(burst(n, (170, 0.8, 0.10, 1.0), (700, 0.9, 0.05, 0.5)), -28), d * 0.9)), 0.35)
@sound('bed_pops_up', 5, THING - 1, fade=0.2)
def _(n, i):
    """What was flat stands up: card slides in card, and stops where the glue is."""
    d = 0.34 + 0.05 * (i % 3); return small(mix((lev(paint_(n, d, ((0, 0), (0.05, 0.7), (d, 1)), (((0, 420), (d, 1050 + 90 * i)), 0.7, 1.0), (((0, 1500), (d, 2900)), 0.5, 0.35)), -27), 0), (lev(paper(n, d, 0.6), -29), 0), (lev(knock(n, 470 + 45 * i, 0.6, 0.04, 'wood', 0.3), -25), d), (lev(paper((n, 2), 0.16, 0.8), -29), d + 0.01)), 0.3)
@sound('bed_wolf_rides', 5, THING - 3, fade=0.12)
def _(n, i):
    """Card in a slot, pulled by somebody one does not see. In between he pants, and that is done with paper too."""
    d = 0.52; return small(mix((lev(paint_(n, d, ((0, 0), (0.08, 1), (d * 0.7, 0.8), (d, 0)), (((0, 620 + 40 * i), (d, 760)), 0.5, 1.0), (1900, 0.6, 0.3)) * (0.6 + 0.4 * np.abs(np.sin(TAU * 9 * T(d)))), -27), 0), (lev(crumbs(n, 4, 0.4, 700, 2200, 0.004), -35), 0.05), *[(lev(whispered(babble((n, k), 1, 'harsh', 'he', 1.2, 0.5)), -36), 0.12 + 0.24 * k) for k in range(2)]), 0.25)
@sound('bed_wolf_snaps', 3, CALL - 1, fade=0.4)
def _(n, i): return small(mix((lev(paper(n, 0.12, 1.0), -25), 0), (lev(knock(n, 760 + 50 * i, 0.9, 0.04, 'wood', 0.4), -20), 0.08), (lev(knock((n, 2), 520, 0.8, 0.06, 'wood', 0.8), -23), 0.085), (lev(beast(n, 0.55, 82 + 6 * i, 1.7, 0.75, 0.2, [(0, 'a'), (0.3, 'o'), (0.55, 'm')], 0.1, 0.3, 0.6), -25), 0.02), (lev(tear(n, 0.2, 0.5), -31), 0.1)), 0.35)
@sound('bed_tab_pulled', 3, THING, fade=0.2)
def _(n, i): d = 0.42 + 0.05 * i; return small(mix((lev(paint_(n, d, ((0, 0), (0.04, 1), (d, 0.7)), (((0, 900), (d, 1700)), 0.5, 1.0), (3300, 0.6, 0.35)), -26), 0), (lev(groan(n, d, (0, 90), (d, 150), body=((700, 6), (1500, 6), (2900, 6)), rough=0.25), -33), 0), (lev(knock(n, 390 + 30 * i, 0.6, 0.05, 'wood', 0.5), -24), d)), 0.3)
@sound('bed_flap', 4, THING - 1, fade=0.2)
def _(n, i): return small(mix((lev(paper(n, 0.26, 0.75), -26), 0), (lev(creak(n, 0.24, 90, 150, ((820, 8), (1700, 9), (3200, 9))), -34), 0.02), (lev(whoosh(n, 0.3, 300, 760, 0.6, 0.8), -31), 0.02), (lev(knock(n, 340 + 30 * i, 0.4, 0.05, 'wood', 0.6), -28), 0.27)), 0.3)
@sound('bed_flap_scratches', 4, THING - 1, fade=0.2)
def _(n, i):
    """Behind the flap. It is not a hand that knocks."""
    r = seed(n); p = []; t = 0.0
    for k in range((4, 3, 5, 4)[i]): p.append((lev(paint_((n, k), 0.10, ((0, 0), (0.015, 1), (0.06, 0.5), (0.10, 0)), (((0, 1700), (0.10, 2700)), 0.4, 1.0), (520, 0.6, 0.7)) * (0.4 + 0.6 * wander(0.10, 0.006, (n, k, 'w'))), -24 - k), t)); t += 0.10 * float(r.uniform(0.85, 1.25))
    return small(lp(mix(*p, (lev(paper(n, 0.4, 0.3), -36), 0), (lev(breath(n, 0.5, 'in', 900, 0.8), -36), t)), 4600, 1), 0.35)
@sound('bed_found_one', 5, THING, fade=0.35)
def _(n, i):
    """Found! Somebody laughs, and is not cross about it at all."""
    q = (('E5', 'G5', 'C6'), ('D5', 'G5', 'B5'), ('F5', 'A5', 'C6'), ('E5', 'A5', 'C6'), ('G5', 'C6', 'E6'))[i]; return small(mix((lev(titter(n, i, 1.05), -24), 0.06), (lev(paper(n, 0.2, 0.7), -29), 0), *[(lev(toy(hz(a), 0.7, 0.8, (n, k)), -27), 0.02 + 0.10 * k) for k, a in enumerate(q)]), 0.35)
@sound('bed_paw', 3, CALL, fade=0.4)
def _(n, i): return small(mix((lev(whoosh(n, 0.18, 260, 1100, 0.8, 0.9), -24), 0), (lev(fluff(n, 0.2, 140), -21), 0.15), (lev(thud(n, 84, 0.14), -21), 0.15), (lev(tear(n, 0.22, 0.4), -26), 0.16), (lev(beast(n, 0.5, 70 + 8 * i, 1.9, 0.7, 0.3, [(0, 'o'), (0.25, 'a'), (0.5, 'm')], 0.15, 0.3, 0.5), -25), 0.10)), 0.35)
@sound('bed_tale_ends', 1, CALL, fade=2.0)
def _(n, i):
    """And they lived. The last leaf; somebody closes the book with both hands."""
    q = (('C4', 'G4', 'E5'), ('F4', 'C5', 'A5'), ('G4', 'D5', 'B5'), ('C5', 'G5', 'E6')); return room(mix(*[(lev(toy(hz(a), 2.4, 0.8, (n, k, j)), -26), 0.34 * k + 0.05 * j) for k, c in enumerate(q) for j, a in enumerate(c)], *[(lev(pno(hz(a), 3.0, 0.5, (n, 'p', a)), -29), 1.02) for a in ('C3', 'G3', 'C4')], (lev(paper(n, 1.2, 0.35), -31), 1.6), (lev(burst(n, (120, 0.8, 0.22, 1.0), (380, 0.9, 0.10, 0.5)), -25), 2.75), (lev(paper((n, 2), 0.3, 0.6), -30), 2.74)), 0.4)

# ------------------------------------------------------------------------------------------------------------------ what one brings home

@sound('bed_sticker_on', 3, THING - 3, fade=0.12)
def _(n, i): return small(mix((lev(paper(n, 0.12, 0.9), -29), 0), (lev(plastic(n, 900 + 90 * i, 0.03, 0.4), -28), 0.09), (lev(paint_(n, 0.16, ((0, 0), (0.03, 1), (0.16, 0)), (((0, 1500), (0.16, 900)), 0.6, 1.0)), -31), 0.10)), 0.2)
@sound('bed_sticker_off', 3, THING - 2, fade=0.12)
def _(n, i): d = 0.30 + 0.05 * i; return small(mix((lev(tear(n, d, 0.12) * line(d, (0, 0.2), (d * 0.8, 1), (d, 0)), -27), 0), (lev(ratchet(n, 12, d / 13, 2500, 0.3, 0.2), -34), 0), (lev(drop(n, 700, 0.05, 0.8), -33), d)), 0.2)
@sound('bed_cork', 2, THING, fade=0.4)
def _(n, i): return small(mix((lev(groan(n, 0.22, (0, 260), (0.22, 420), body=((900, 5), (1900, 6)), rough=0.2), -31), 0), (lev(cork(n), -21), 0.20), (lev(splash(n, 0.5, 0.3), -28), 0.42), (lev(cloth(n, 0.4, 0.6), -31), 0.34), (lev(modes(0.6, [(2300 + 100 * i, 1.0, 0.3), (3650, 0.5, 0.2)], 0.001, n), -34), 0.2)), 0.35)
@sound('bed_plough', 4, SMALL + 1, fade=0.15)
def _(n, i): return small(mix((lev(ratchet(n, 7, 0.052, 1250 + 60 * i, 0.1, 0.8), -29), 0), (lev(sand(n, 0.45, 0.05, 0.45), -28), 0.02), (lev(crumbs(n, 7, 0.4, 500, 2200, 0.008), -30), 0.03), (lev(tin(n, 640, 0.05, 0.4, 0.3), -34), 0.1)), 0.2)
@sound('bed_reads', 6, VOICE - 4, fade=0.12)
def _(n, i):
    """One reads aloud by a bed, and as low as one does there."""
    v = babble(n, (3, 4, 3, 2, 4, 3)[i], 'soft', ('she', 'he')[i % 2], (0.98, 1.04)[i % 2], 1.0, 0.0); return small(mix((lev(v * 0.5, -27), 0), (lev(whispered(v, 0.0, n), -27), 0)), 0.25)

# ------------------------------------------------------------------------------------------------------------------ the air there, and the music

@sound('air_bed_other', 1, AIR - 5, **RING)
def _(n, i):
    """Somebody else's room. The same night, but another house: other pipes, another street, a clock that is not one's own."""
    d = 42 + S; k_ = strewn(n, d, 0.20, lambda k, r: lp(knock(k, float(r.uniform(240, 620)), 0.4, 0.07, 'wood', 0.5), 1000, 1) * float(r.uniform(0.2, 1.0)))
    tick_ = sum(fit(np.concatenate([silence(0.3 + 1.0 * k), knock((n, 'c', k % 2), 1350 if k % 2 else 1180, 0.6, 0.02, 'wood', 0.1)]), int(SR * d)) for k in range(int(d) - 1))
    return mix((lev(still(n, d, (42, -2), (85, 0), (190, -9), (520, -28), (1500, -50), slow=7.0, sway=0.35), -33), 0), (lev(gale(n, d, 260, 0.5, 0.7, 6.0, 0.05), -36), 0), (lev(inside(k_, 'hall', 0.6)[:, :int(SR * d)], -43), 0), (lev(inside(tick_, 'far', 0.7, two=True)[:, :int(SR * d)], -50), 0), (lev(hold(hz('G2'), d, n, 'm', 4, 0.05, 21, 0.75), -42), 0), d=d)
@sound('air_bed_height', 1, AIR - 1, **RING)
def _(n, i):
    """There is no floor. It draws at one's feet, and what one hears down there is how far it goes."""
    d = 44 + S; return mix((lev(gale(n, d, 95, 0.7, 0.7, 5.0), -27), 0), (lev(gale((n, 2), d, 300, 0.9, 0.35, 3.0, 0.25), -36), 0), (lev(inside(strewn(n, d, 0.12, lambda k, r: tower(k, 1.0, 8, 14, 1.2, 0.4) * float(r.uniform(0.3, 1.0))), 'deep', 0.8)[:, :int(SR * d)], -40), 0), (lev(hold(hz('C2'), d, n, 'o', 5, 0.16, 11, 0.9), -35), 0), (lev(hold(hz('F#2'), d, (n, 2), 'u', 4, 0.18, 14.667, 1.0, 0.4), -41), 0), (lev(still(n, d, (34, 0), (58, -3), (130, -18), (400, -46), slow=4.0, sway=0.6), -32), 0), d=d)
@sound('air_bed_water', 1, AIR - 2, **RING)
def _(n, i):
    """A room with water in it: it laps at the furniture, and somewhere it goes on running."""
    d = 40 + S; lap = strewn(n, d, 0.55, lambda k, r: [lambda: splash(k, 0.7, 0.05) * 0.5, lambda: bubbles(k, 0.8, 9, 160, 520), lambda: drop(k, float(r.uniform(300, 760)), 0.09, 0.6), lambda: lp(whoosh(k, 1.4, 160, 300, 0.5, 0.9), 900, 1)][int(r.integers(0, 4))]() * float(r.uniform(0.25, 1.0)))
    run = both(lambda s: noise(d, (n, s, 'run'), 140, 1500, 0.8) * (0.55 + 0.45 * wander(d, 0.35, (n, s, 'w')))); return mix((lev(inside(lap, 'well', 0.5)[:, :int(SR * d)], -31), 0), (lev(run, -39), 0), (lev(gale(n, d, 120, 0.4, 0.7, 5.0), -34), 0), (lev(hold(hz('D2'), d, n, 'u', 5, 0.10, 20, 0.8), -40), 0), (lev(still(n, d, (45, 0), (90, -4), (220, -16), (600, -40), slow=5.0, sway=0.4), -34), 0), d=d)
@sound('air_bed_rain', 1, AIR - 2, **RING)
def _(n, i):
    """Rain on a pane as large as a house front, and in the gutter; and the wind that brings it."""
    d = 42 + S; pane = grains(d, 46, lambda r, t: add(tick((n, round(t, 4)), 900, 5200, 0.004), drop((n, round(t, 4)), float(r.uniform(900, 2100)), 0.03, 0.4) * 0.5) * float(r.uniform(0.1, 1.0)) ** 1.6, (n, 'pane')); far = both(lambda s: noise(d, (n, s, 'far'), 350, 5200, 0.7) * (0.6 + 0.4 * wander(d, 1.9, (n, s, 'w'))))
    return mix((lev(inside(pane, 'room', 0.4, two=True)[:, :int(SR * d)], -34), 0), (lev(far, -37), 0), (lev(gale(n, d, 210, 0.8, 0.6, 3.5, 0.10), -32), 0), (lev(strewn(n, d, 1.1, lambda k, r: drop(k, float(r.uniform(260, 520)), 0.10, 0.7) * float(r.uniform(0.2, 1.0))), -41), 0), (lev(still(n, d, (36, 0), (64, -4), (150, -18), (420, -44), slow=6.0, sway=0.5), -33), 0), d=d)

@sound('mus_bed_other', 1, TUNE - 3, **SONG)
def _(n, i):
    """Somebody Else's Pillow. The song from one's own room, a tone lower, and it goes on another way: one knows it, and it is not one's own."""
    p = Page(n, 66, 0.05, 0.025); B, g, E, F, c, d = 'Bb1:1:.5 F2:1:.35 D3:1:.35', 'G2:1:.5 D3:1:.35 Bb3:1:.35', 'Eb2:1:.5 Bb2:1:.35 G3:1:.35', 'F2:1:.5 C3:1:.35 A3:1:.35', 'C2:1:.5 G2:1:.35 Eb3:1:.35', 'D2:1:.5 A2:1:.35 F3:1:.35'
    p.play('far', far_pno, ' '.join((B, g, E, F, B, d, g, c, E, B, c, F, g, E, F, B)), 0, spreadn=0.3)
    p.play('toy', toy, '-:3 D5:1:.8 F5:1:.7 D5:1:.8 C5:2:.7 Bb4:1:.7 D5:1:.8 C5:1:.7 G4:4:.7 F5:1:.7 G5:1:.7 F5:1:.6 Eb5:2:.7 D5:1:.6 C5:3:.7 D5:1:.7 F5:1:.7 A5:1:.6 G5:2:.7 D5:1:.6 Eb5:2:.6 D5:1:.6 C5:3:.7 Bb4:3:.7', 6, 12, 0.8, 0.25)
    p.play('hum', sing('m', 1.0, 1.6, 4, 0.12), 'Bb3:6 G3:3 A3:3 Bb3:6 G3:6 Eb4:3 D4:3 C4:6 D4:3 C4:3 Bb3:6', 0, g=0.8, pan=-0.3).play('back', back, 'F6:9:.4 D6:9:.4 G6:9:.35 F6:9:.4', 15, ends=True, pan=0.5)
    return p.done(dict(far=(-24, 'hall', 0.5), toy=(-25, 'hall', 0.5), hum=(-31, 'hall', 0.6), back=(-35, 'far', 0.6)), 52, 6.0, 1.1)
@sound('mus_bed_book', 1, TUNE - 1, **SONG)
def _(n, i):
    """The Way It Was Drawn. Plucked, small, a little too tidy; somebody turns the handle, and now and then a leaf."""
    p = Page(n, 92, 0.03, 0.015); C, G, a, F, D, E = 'C3:.5:.5 G3:.5:.4 E3:.5:.4 G3:.5:.4', 'B2:.5:.5 G3:.5:.4 D3:.5:.4 G3:.5:.4', 'A2:.5:.5 E3:.5:.4 C3:.5:.4 E3:.5:.4', 'F2:.5:.5 C3:.5:.4 A2:.5:.4 C3:.5:.4', 'D3:.5:.5 A3:.5:.4 F#3:.5:.4 A3:.5:.4', 'E3:.5:.5 B3:.5:.4 G#3:.5:.4 B3:.5:.4'
    p.play('hrp', hrp, ' '.join((C, G, a, F, C, D, G, G, C, G, a, E, F, C, G, C, a, E, F, C, D, D, G, G, C, G, a, F, C, G, C, C)), 0, spreadn=0.25)
    p.play('kal', kal, 'E5:1:.7 G5:.5:.6 E5:.5:.6 D5:1:.7 B4:1:.6 C5:1:.7 E5:.5:.6 C5:.5:.6 A4:2:.6 G4:1:.6 C5:.5:.6 E5:.5:.6 F#5:1:.7 A5:1:.6 G5:3:.6 -:1 E5:1:.7 G5:.5:.6 E5:.5:.6 D5:1:.7 G5:1:.6 C5:1:.7 A4:1:.6 B4:2:.6 A4:.5:.6 C5:.5:.6 F5:1:.7 E5:1:.6 C5:1:.6 D5:1:.6 B4:1:.6 C5:2:.7', 0, 12, 0.9, 0.2)
    p.play('pipe', lambda f, s, v, k: pipe(f, s * 0.95, 0.35, 0.06, 0.12, 0.004, k) * v, 'C5:2:.6 B4:2:.6 A4:2:.6 G4:2:.6 F#4:2:.6 A4:2:.6 B4:4:.6 E5:2:.6 D5:2:.6 C5:2:.6 A4:2:.6 G4:2:.6 B4:2:.6 C5:4:.6', 32, 12, 0.7, -0.35)
    for k, t in enumerate((15.5, 31.5, 47.5)): p.put('leaf', paper((n, k), 0.7, 0.4), p.sec(t), 1.0, (0.3, -0.3, 0.2)[k])
    return p.done(dict(hrp=(-24, 'room', 0.4), kal=(-24, 'room', 0.4), pipe=(-29, 'hall', 0.45), leaf=(-37, 'room', 0.4)), 64, 5.0, 1.0)
