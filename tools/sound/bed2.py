"""Under the bed, the later nights: the doll's house, the wardrobe, the chair, and what is under the bed itself. Written with the helpers of bed.py."""
from .bed import *

# ------------------------------------------------------------------------------------------------------------------ the doll's house

def china(name, f=1900.0, t60=0.07, weight=0.35):
    """Porcelain, glazed and hollow, thicker than a cup: it has a hard bright edge and hardly any ring."""
    r = seed((name, 'china')); f = f * float(r.uniform(0.94, 1.07)); p = [(f * k * float(r.uniform(0.985, 1.015)), a * float(r.uniform(0.75, 1.2)), t60 * l) for k, a, l in ((0.43, 0.6, 1.2), (1, 1.0, 1.0), (1.62, 0.75, 0.8), (2.47, 0.5, 0.6), (3.55, 0.25, 0.4))]
    return mix((modes(t60 * 2 + 0.02, p, 0.0004, name), 0), (tick((name, 't'), 2600, 9000, 0.002), 0, 0.35), (burst((name, 'b'), (520, 0.8, 0.03, 1.0), (1500, 0.9, 0.012, 0.4)), 0, weight))
def patter(name, k, gap=0.06, f=2100.0):
    """Fingers of porcelain that go over something, one after another."""
    r = seed((name, 'patter')); t = np.cumsum(np.r_[0.0, gap * r.uniform(0.6, 1.5, k)]); return mix(*[(add(china((name, j), f * float(r.uniform(0.85, 1.2)), 0.03, 0.5), knock((name, j), 700, 0.5, 0.02, 'wood', 0.4) * 0.6), float(t[j]), float(r.uniform(0.5, 1.0))) for j in range(k)])

@sound('bed_doll_idle', 4, SMALL + 1, fade=0.4)
def _(n, i):
    """She hums, behind lips that are only painted: the first notes of a song, and one of them is always wrong."""
    q = ((('E4', 0.5), ('G4', 0.5), ('E4', 0.5), ('Eb4', 0.9)), (('A4', 0.45), ('G4', 0.45), ('E4', 0.5), ('F4', 1.0)), (('E4', 0.4), ('D4', 0.4), ('C4', 0.45), ('Db4', 1.0)), (('G4', 0.6), ('E4', 0.6), ('Bb3', 1.1)))[i]
    return small(mix((lev(lp(hummed([(hz(a) * 1.5, d) for a, d in q], 'she', n, 0.05), 2600, 1), -26), 0.05), (lev(china(n, 1500, 0.05), -38), 0.0), (lev(china((n, 2), 1750, 0.05), -39), sum(d for _, d in q) + 0.05)), 0.4)
@sound('bed_doll_step', 6, STEP + 3)
def _(n, i): return small(mix((lev(china(n, (1450, 1620, 1380, 1550, 1490, 1680)[i], 0.05, 0.8), -30), 0), (lev(knock(n, 330, 0.55, 0.06, 'wood', 0.8), -29), 0), (lev(cloth(n, 0.22, 0.9), -39), 0.03)), 0.3)
@sound('bed_doll_up', 2, THING, fade=0.3)
def _(n, i):
    """Her joints are balls in sockets, on a cord that has dried. They turn one after another."""
    return small(mix(*[(lev(china((n, k), 1250 + 170 * k, 0.05, 0.7), -26 - 0.6 * (k % 3)), t) for k, t in enumerate((0.0, 0.09, 0.42, 0.50, 0.86, 0.93, 1.30))], (lev(creak(n, 0.5, 90, 150, ((1300, 12), (2400, 12), (3600, 10)), 0.3), -34), 0.10), (lev(creak((n, 2), 0.42, 120, 190, ((1500, 12), (2700, 12), (3900, 10)), 0.3), -35), 0.52), (lev(cloth(n, 1.2, 0.9), -30), 0.25)), 0.4)
@sound('bed_doll_feels', 4, SMALL + 1, fade=0.15)
def _(n, i): return small(mix((lev(patter(n, 5 + i % 3, 0.07), -28), 0), (lev(patter((n, 2), 4, 0.06, 1900), -31), 0.55 + 0.06 * i), (lev(cloth(n, 0.7, 0.95), -36), 0.1), (lev(breath(n, 0.6, 'in', 1500, 0.7), -38), 0.35)), 0.35)
@sound('bed_doll_grab', 3, CALL - 3, fade=0.3)
def _(n, i): return small(mix((lev(whoosh(n, 0.22, 500, 1500, 0.75, 0.8), -26), 0), (lev(add(china(n, 1300, 0.07, 1.0), china((n, 2), 1850, 0.05)), -21), 0.18), (lev(thud(n, 120, 0.1), -26), 0.18), (lev(kid(n, 1, 'small', 0.86, 0.9, 0.0, ('hˈɑː!', 'ˈɑːh!', 'hˈʌː!')[i]), -25), 0.20), (lev(patter(n, 5, 0.035), -30), 0.34)), 0.4)
@sound('bed_doll_no', 3, THING - 2, fade=0.2)
def _(n, i): return small(mix((lev(kid(n, 1, 'sleepy', 0.88, 1.15, 0.75, ('mˈʌm mˈʌm.', 'ˈmː mˌː.', 'nˈuː nˈuː.')[i]), -25), 0), (lev(china(n, 1500, 0.05), -34), 0.02), (lev(breath(n, 0.7, 'out', 1100, 0.8), -35), 0.45)), 0.4)
@sound('bed_doll_hurt', 3, HURT - 3)
def _(n, i): return small(mix((lev(add(china(n, 1150 + 90 * i, 0.10, 1.0), china((n, 2), 1720, 0.06)), -21), 0), (lev(crumbs(n, 8, 0.3, 2500, 6500, 0.006), -33), 0.03), (lev(tick(n, 1200, 6000, 0.012), -27), 0.0), (lev(kid(n, 1, 'small', 0.84, 0.75, 0.0, ('ˈɑː!', 'ˈiː!', 'ˈoʊ!')[i]), -28), 0.03)), 0.35)
@sound('bed_doll_falls', 2, THING + 2, fade=0.5)
def _(n, i):
    r = seed(n); t = np.cumsum(np.r_[0.0, 0.05, 0.04, r.uniform(0.02, 0.12, 14)])
    return small(mix(*[(lev(china((n, k), float(r.uniform(900, 3200)), 0.10, 0.7), -20 - 0.9 * k), float(q)) for k, q in enumerate(t)], (lev(crumbs(n, 26, 0.9, 2500, 7500, 0.008), -29), 0.05), (lev(cloth(n, 0.9, 0.95), -28), 0.05), (lev(thud(n, 105, 0.14), -25), 0.0), (lev(china((n, 'last'), 1500, 0.08), -31), 1.25), (lev(china((n, 'last2'), 1400, 0.06), -34), 1.42)), 0.4)
@sound('bed_seamstress', 5, VOICE - 1, fade=0.12)
def _(n, i): return small(mix((lev(kid(n, (3, 4, 2, 5, 3)[i], 'soft', 0.90, 1.0, 0.45), -24), 0.0), (lev(china(n, 1700, 0.04), -38), 0.0)), 0.35)
@sound('bed_sews', 3, SMALL, fade=0.15)
def _(n, i):
    """A treadle, a wheel, a needle: it gets up speed, runs along the seam, and stops at the end of it."""
    r = seed(n); t = 0.0; p = []; k = 0; m = (17, 22, 13)[i]
    while k < m: p += [(lev(add(tin((n, k), 1500, 0.025, 0.5, 0.3), knock((n, k), 420, 0.5, 0.03, 'wood', 0.6)), -29 - (k % 2)), t)]; t += (0.16 if k < 2 else 0.10 if k < 5 else 0.068 if k < m - 3 else 0.13) * float(r.uniform(0.95, 1.05)); k += 1
    return small(mix(*p, (lev(paint_(n, t, ((0, 0), (0.3, 1), (t - 0.2, 1), (t, 0)), (240, 0.8, 1.0), (900, 0.7, 0.3)), -37), 0)), 0.35)
@sound('bed_thread_snaps', 2, THING - 1, fade=0.15)
def _(n, i): return small(mix((lev(pluck(620 + 90 * i, 0.25, 0.8, 0.16, n), -24), 0), (lev(tick(n, 1500, 7000, 0.006), -26), 0), (lev(whoosh(n, 0.3, 900, 300, 0.2, 0.7), -34), 0.02), (lev(plastic(n, 900, 0.03), -30), 0.34), (lev(plastic((n, 2), 1000, 0.03), -34), 0.45)), 0.35)
@sound('bed_pour', 2, SMALL + 1, fade=0.2)
def _(n, i): return small(mix((lev(pour(n, 1.1, 460, 1250), -26), 0.05), (lev(china(n, 1900, 0.06), -31), 0), (lev(china((n, 2), 2050, 0.06), -33), 1.18), (lev(bubbles(n, 0.6, 14, 500, 1300), -34), 0.5)), 0.3)
@sound('bed_toy_piano', 3, THING, fade=0.4)
def _(n, i): return small(lev(toy(hz('F5') * (1 + 0.0015 * (i - 1)), 1.0, 0.8 + 0.1 * i, n), -24), 0.3)
@sound('bed_knock', 2, THING, fade=0.2)
def _(n, i): return small(mix(*[(lev(knock((n, k), 300 + 12 * k, 0.6, 0.09, 'wood', 0.9), -24 + (0, -1.5, 0.5)[k]), t) for k, t in enumerate(((0, 0.24, 0.47), (0, 0.21, 0.50))[i])]), 0.4)
@sound('bed_rapier', 3, THING - 1, fade=0.2)
def _(n, i): return small(mix((lev(whoosh(n, 0.24, 900, 3200, 0.45, 0.5, 0.35), -25), 0), (lev(modes(0.5, [(2350 + 160 * i, 1.0, 0.35), (3890, 0.6, 0.25), (6120, 0.3, 0.15)], 0.004, n), -33), 0.05), (lev(cloth(n, 0.2, 0.7), -34), 0)), 0.3)

# ------------------------------------------------------------------------------------------------------------------ the wardrobe

def flutter(name, d, rate=19, f=1300, big=1.0):
    """Wings as large as sheets, and as light as paper: each beat is a puff with dust in it."""
    return add(wings(name, d, rate, f, 0.7), wings((name, 'low'), d, rate, f * 0.22 / big, 0.9) * 1.6, sand((name, 'scales'), d, d * 0.4, 0.8) * 0.10)
@sound('bed_moth_flies', 6, SMALL - 1, fade=0.12)
def _(n, i): d = 0.62 + 0.05 * (i % 3); return mix((lev(flutter(n, d, (18, 20, 17, 21, 19, 18)[i], 1150 + 60 * i) * swell(d, 0.10, 0.16), -26), 0), (lev(cloth(n, 0.3, 0.95), -41), 0.1))
@sound('bed_moth_eats', 4, SMALL + 1, fade=0.1)
def _(n, i):
    """It eats wool, and one hears each thread."""
    r = seed(n); k_ = 6 + i; t = np.cumsum(np.r_[0.0, r.uniform(0.06, 0.13, k_)]); return small(mix(*[(lev(add(tear((n, k), 0.05, 0.25), tick((n, k), 900, 4200, 0.004) * 0.6), -27 - (k % 3)), float(q)) for k, q in enumerate(t)], (lev(cloth(n, 0.7, 0.8), -34), 0)), 0.25)
@sound('bed_moth_hurt', 3, HURT - 4)
def _(n, i): return small(mix((lev(flutter(n, 0.34, 34, 1700), -25), 0), (lev(puff(n, 0.22, 380, 0.5), -25), 0), (lev(sand(n, 0.5, 0.02, 0.8), -31), 0.02), (lev(creak(n, 0.16, 300 + 40 * i, 520, ((2400, 12), (4100, 11))), -34), 0.01)), 0.3)
@sound('bed_moth_falls', 2, THING, fade=0.4)
def _(n, i): return small(mix((lev(flutter(n, 1.0, 26, 1300) * line(1.0, (0, 1), (0.6, 0.8), (1.0, 0)), -25), 0), (lev(sand(n, 1.4, 0.05, 0.85), -29), 0.2), (lev(fluff(n, 0.4, 170), -26), 0.95), (lev(cloth(n, 0.6, 0.95), -32), 0.9)), 0.35)
@sound('bed_moth_burns', 2, THING + 2, fade=0.6)
def _(n, i):
    """It has what it came for."""
    d = 1.5; hiss = paint_(n, d, ((0, 0), (0.03, 1), (0.35, 0.55), (d, 0)), (((0, 5200), (d, 2300)), 0.6, 1.0), (900, 0.7, 0.4)); return small(mix((lev(whoosh(n, 0.5, 300, 1900, 0.25, 0.9), -21), 0), (lev(hiss, -25), 0.04), (lev(fire(n, 1.4, 26, 0.6, 0.2) * line(1.4, (0, 1), (1.4, 0)), -25), 0.05), (lev(flutter(n, 0.4, 40, 2100), -28), 0), (lev(sand(n, 1.0, 0.3, 0.9), -35), 0.5)), 0.4)
@sound('bed_scratches', 5, CALL - 2, fade=0.4)
def _(n, i):
    """From inside the wardrobe. Somebody has claws, and is at the wood with them; and stops, and listens whether one has heard."""
    r = seed(n); p = []; t = 0.0
    for g in range((2, 3, 2, 1, 3)[i]):
        for k in range(int(r.integers(4, 8))):
            u = 0.085 * float(r.uniform(0.85, 1.2)); e = paint_((n, g, k), 0.09, ((0, 0), (0.012, 1), (0.05, 0.6), (0.09, 0)), (((0, 1500), (0.09, 2500 + 200 * (k % 2))), 0.35, 1.0), (430, 0.6, 0.8), (4200, 0.4, 0.25)); p.append((lev(e * (0.35 + 0.65 * wander(0.09, 0.006, (n, g, k, 'w'))), -21 - 1.5 * g), t)); p.append((lev(knock((n, g, k), 190, 0.3, 0.07, 'wood', 1.0), -30), t)); t += u
        t += float(r.uniform(0.35, 0.6))
    return room(lp(mix(*p, (lev(tin((n, 'hanger'), 1500, 0.4, 0.3, 0.0), -40), max(0.2, t - 0.6))), 5200, 1), 0.3)
def squeak(name, k=1, f=1500.0, up=1.35, d=0.11):
    """A small animal with a good deal of body behind its small voice."""
    r = seed((name, 'squeak')); p = []; t = 0.0
    for j in range(k):
        q = d * float(r.uniform(0.8, 1.25)); g = f * float(r.uniform(0.94, 1.07)); x = T(q); path = line(q, (0, g), (q * 0.45, g * up), (q, g * 0.92)); y = (np.sin(TAU * np.cumsum(path) / SR) + 0.35 * np.sin(TAU * np.cumsum(path * 2.01) / SR) + 0.12 * np.sin(TAU * np.cumsum(path * 3.02) / SR)) * swell(q, 0.015, 0.04)
        p.append((add(y, noise(q, (name, j), 2500, 7000) * 0.06 * swell(q, 0.01, 0.04)), t, 1.0 - 0.12 * j)); t += q + float(r.uniform(0.03, 0.08))
    return mix(*p)
@sound('bed_hamster_squeaks', 4, THING - 2, fade=0.1)
def _(n, i): return small(mix((lev(squeak(n, (2, 3, 1, 4)[i], (1380, 1520, 1290, 1600)[i], (1.35, 1.22, 1.5, 1.3)[i], 0.10), -25), 0), (lev(breath(n, 0.12, 'out', 1500), -36), 0)), 0.3)
@sound('bed_hamster_sniffs', 5, SMALL - 1, fade=0.1)
def _(n, i): k_ = 4 + i % 3; r = seed(n); return small(mix(*[(lev(paint_((n, k), 0.055, ((0, 0), (0.02, 1), (0.055, 0)), (((0, 1900), (0.055, 2900)), 0.4, 1.0), (640, 0.6, 0.4)), -28 - k * 0.6), 0.088 * k * float(r.uniform(0.95, 1.05))) for k in range(k_)], *([(lev(squeak(n, 1, 1250, 1.15, 0.07), -36), 0.45)] if i % 2 else [])), 0.25)
@sound('bed_hamster_eats', 3, SMALL + 1, fade=0.12)
def _(n, i):
    """The shell cracks; then very fast teeth."""
    r = seed(n); t = np.cumsum(np.r_[0.42, r.uniform(0.05, 0.075, 15)]); return small(mix((lev(crumbs(n, 3, 0.06, 900, 3200, 0.006), -24), 0), (lev(knock(n, 900, 0.6, 0.03, 'wood', 0.2), -26), 0.0), (lev(tear(n, 0.12, 0.6), -30), 0.14), *[(lev(add(crumbs((n, k), 2, 0.03, 1100, 3600, 0.004), tick((n, k), 900, 3500, 0.003)), -28 - (k % 4)), float(q)) for k, q in enumerate(t)], (lev(squeak(n, 1, 1200, 1.1, 0.08), -34), 1.35)), 0.25)
@sound('bed_hamster_step', 6, STEP)
def _(n, i): return small(mix((lev(fluff(n, 0.10, (190, 210, 180, 205, 195, 220)[i]), -30), 0), (lev(tick(n, 1400, 5000, 0.004), -37), 0.004), (lev(tick((n, 2), 1700, 5600, 0.003), -39), 0.012)), 0.2)
@sound('bed_hamster_cheeks', 3, SMALL + 1, fade=0.1)
def _(n, i): return small(mix((lev(squelch(n, 0.22, 360 + 40 * i), -29), 0), (lev(drop(n, 260 + 30 * i, 0.10, 0.8), -27), 0.10), (lev(cloth(n, 0.2, 0.85), -34), 0.05)), 0.25)
@sound('bed_hook_flies', 3, THING - 2, fade=0.12)
def _(n, i): return small(mix((lev(whoosh(n, 0.34, 700, 2400, 0.25, 0.5), -26), 0), (lev(ratchet(n, 16, 0.019, 1700 + 80 * i, -0.3, 0.7), -31), 0.03), (lev(tin(n, 2600, 0.05, 0.3, 0.05), -38), 0)), 0.3)
@sound('bed_hook_holds', 4, THING - 1, fade=0.15)
def _(n, i): return small(mix((lev(modes(0.4, [(2900 + 130 * i, 1.0, 0.16), (4710, 0.6, 0.12), (7300, 0.3, 0.07)], 0.001, n), -29), 0), (lev(knock(n, 420 + 30 * i, 0.7, 0.05, 'wood', 0.7), -24), 0), (lev(pluck(196 + 12 * i, 0.35, 0.6, 0.18, n), -29), 0.05)), 0.3)
@sound('bed_reel', 4, SMALL, fade=0.12)
def _(n, i): return small(mix((lev(ratchet(n, 9, 0.034, 1250 + 70 * i, 0.12, 0.8), -28), 0), (lev(creak(n, 0.32, 110, 170, ((760, 9), (1650, 10))), -37), 0)), 0.25)

@sound('air_bed_wood', 1, AIR - 4, **RING)
def _(n, i):
    """A wood of coats. No wind has ever been in it. What moves is the hangers, very high up; and now and then a sleeve lets go of what it held."""
    d = 44 + S
    h = strewn(n, d, 0.30, lambda k, r: add(plate(k, float(r.uniform(1500, 2600)), 0.9, 0.25), creak(k, 0.5, 26, 40, ((1200, 13), (2600, 13))) * 0.4) * float(r.uniform(0.15, 1.0)))
    c = strewn((n, 2), d, 0.38, lambda k, r: [lambda: cloth(k, float(r.uniform(0.6, 1.3)), 0.95), lambda: fluff(k, 0.4, 170), lambda: tower(k, 0.8, 9, 15, 0.9, 0.4) * 0.35][int(r.integers(0, 3))]() * float(r.uniform(0.25, 1.0)))
    return mix((lev(still(n, d, (45, -4), (90, 0), (190, -7), (420, -22), (1500, -44), slow=7.0, sway=0.35), -33), 0), (lev(inside(h, 'far', 0.75)[:, :int(SR * d)], -43), 0), (lev(inside(lp(c, 1500, 1), 'hall', 0.55)[:, :int(SR * d)], -40), 0), (lev(hold(hz('F2'), d, n, 'm', 5, 0.07, 22, 0.8), -40), 0), (lev(hold(hz('C3'), d, (n, 2), 'u', 4, 0.10, 14.667, 0.9, 0.4), -44), 0), (lev(gale(n, d, 210, 0.3, 0.6, 6.0), -42), 0), d=d)
@sound('bed_wood_far', 7, SMALL, fade=0.7)
def _(n, i):
    """What there is in a wardrobe that has no end."""
    r = seed(n)
    if i == 0: x = mix(*[(plate((n, k), 1700 + 60 * k, 0.7, 0.3), 0.21 * k * float(r.uniform(0.9, 1.1)), 1.0 - 0.13 * k) for k in range(6)])                                                             # one hanger strikes the next, and so on down the rail
    elif i == 1: x = mix(*[(foot((n, k), (120, 0.8, 0.16, 1.0), (330, 0.9, 0.07, 0.4), (1500, 0.9, 0.03, 0.08), 0.3, 0.12), 0.72 * k, 1.0 - 0.16 * k) for k in range(5)])                                  # somebody goes over the camphor, and it is as if over snow
    elif i == 2: x = mix((cloth(n, 1.6, 0.9), 0), (fluff(n, 0.5, 130), 1.3, 1.2), (plate(n, 2100, 0.6, 0.3), 0.1, 0.5))                                                                                  # a coat has slid down
    elif i == 3: x = mix(*[(modes(0.5, [(3300 * q, 1.0, 0.3), (5200 * q, 0.5, 0.2)], 0.001, (n, q)), t, a) for q, t, a in ((1.0, 0, 1.0), (1.12, 0.24, 0.6), (0.94, 0.61, 0.4), (1.05, 1.5, 0.3))])      # buttons, somewhere in a pocket
    elif i == 4: x = hummed([(hz(q) / 2, b * 0.75) for q, b in (('C5', 1), ('A4', 1), ('F4', 2), ('G4', 1), ('A4', 1), ('F4', 2.6))], 'she', n, 0.06)                                                     # behind the last wall somebody else is being sung to sleep
    elif i == 5: x = mix((groan(n, 1.3, (0, 48), (0.6, 71), (1.3, 55)), 0), (knock(n, 220, 0.5, 0.12, 'wood', 0.9), 1.4, 0.6))                                                                            # the wardrobe, which is made of a wood of its own
    else: x = mix((flutter(n, 1.3, 16, 900) * swell(1.3, 0.4, 0.6), 0))                                                                                                                                   # wings, that go by overhead
    return inside(lp(x, (2600, 700, 900, 3400, 700, 800, 1100)[i], 1), 'far', 0.75)
@sound('mus_bed_wood', 1, TUNE - 3, **SONG)
def _(n, i):
    """Further In. A celesta that walks between the coats and does not find the wall. In three, very slowly; what it plays comes back a little later from the other side."""
    p = Page(n, 58, 0.05, 0.025); F, d, B, C, g, a = 'F2:1:.5 C3:1:.35 A3:1:.35', 'D2:1:.5 A2:1:.35 F3:1:.35', 'Bb1:1:.5 F2:1:.35 D3:1:.35', 'C2:1:.5 G2:1:.35 E3:1:.35', 'G2:1:.5 D3:1:.35 Bb3:1:.35', 'A1:1:.5 E2:1:.35 C#3:1:.35'
    p.play('walk', far_pno, ' '.join((F, d, B, C, F, d, g, a, d, B, F, C, d, B, C, F)), 0, spreadn=0.35)
    line_ = 'A5:2:.7 C6:1:.6 F5:3:.6 D5:2:.6 F5:1:.6 G5:3:.6 A5:2:.7 C6:1:.6 D6:3:.6 Bb5:2:.6 G5:1:.5 A5:3:.6 F5:2:.7 E5:1:.5 D5:3:.6 C5:2:.6 D5:1:.5 E5:3:.6 F5:2:.6 A5:1:.6 G5:3:.6'
    p.play('cel', cel, line_, 6, pan=0.35).play('echo', gls, line_, 6.75, 0, g=0.45, pan=-0.6)
    p.play('air', sing('u', 1.6, 2.4, 4, 0.14), 'F4:6 F4+D4:6 D4:6 E4:6 A4:6 F4:6 G4:6 E4:3 C#4:3', 6, g=0.7, pan=-0.2).play('back', back, 'C7:7:.5 A6:9:.4 F6:12:.5 D6:12:.4', 12, ends=True, pan=0.5)
    return p.done(dict(walk=(-25, 'hall', 0.5), cel=(-25, 'hall', 0.55), echo=(-34, 'far', 0.7), air=(-31, 'far', 0.6), back=(-35, 'far', 0.6)), 56, 6.0, 1.2)

# ------------------------------------------------------------------------------------------------------------------ the chair, and the edge of the bed

def hanger(name, f=1.0, long=0.5):
    """Wire on wire, wood on a rail: it swings, and strikes its neighbour."""
    r = seed((name, 'hanger')); return mix((modes(long * 1.6, [(1480 * f, 1.0, long), (2630 * f, 0.7, long * 0.8), (4180 * f, 0.4, long * 0.5), (6350 * f, 0.2, long * 0.35)], 0.0012, name), 0), (knock((name, 'w'), 610 * f, 0.6, 0.05, 'wood', 0.4), float(r.uniform(0.004, 0.02)), 0.6))
def rag(name, d=0.5, g=1.0): return add(cloth((name, 'rag'), d, 0.92), fluff((name, 'rag2'), d * 0.8, 130)) * g
def hollow(x, wet=0.5): return inside(lp(eq(x, ('peak', 240, 5, 0.8)), 2600, 1), 'well', wet)      # a voice from inside a coat with nobody in it
@sound('bed_sitter_idle', 5, CALL - 3, fade=0.6)
def _(n, i):
    """There is no throat there. It is the draught in his sleeves; but it has learnt a few words."""
    d = (1.9, 1.5, 2.3, 1.7, 2.0)[i]; w = whispered(babble(n, (4, 3, 5, 2, 4)[i], 'harsh', 'he', 0.62, 1.5)); return room(mix((lev(hollow(breath(n, d, 'out', 300, 1.6)), -24), 0), (lev(hollow(w), -25), 0.25), (lev(hanger(n, 0.8 + 0.05 * i, 0.6), -36), 0.1), (lev(hanger((n, 2), 1.1, 0.4), -39), d * 0.7), (lev(rag(n, d * 0.6), -36), 0.2)), 0.3)
@sound('bed_sitter_up', 2, BIG - 4, fade=0.9)
def _(n, i):
    """The heap draws a breath. Then the seat creaks, as it does when a weight is taken off it."""
    return room(mix((lev(hollow(breath(n, 1.6, 'in', 260, 1.9)), -20), 0), (lev(rag(n, 1.7), -22), 0.5), (lev(groan(n, 1.4, (0, 40), (0.7, 66), (1.4, 51)), -22), 0.7), *[(lev(hanger((n, k), 0.78 + 0.09 * k, 0.7), -30 - k), 0.9 + 0.23 * k) for k in range(5)], (lev(thud(n, 41, 0.6, 0.8), -19), 2.1), (lev(rag((n, 2), 0.8), -24), 2.05), (lev(thud((n, 3), 45, 0.6, 0.8), -20), 2.75), (lev(hollow(breath((n, 4), 1.3, 'out', 230, 1.8)), -23), 2.6)), 0.32, 1.8)
@sound('bed_sitter_step', 5, THING + 3, fade=0.5)
def _(n, i): return room(mix((lev(thud(n, (44, 47, 42, 49, 45)[i], 0.5, 0.8), -19), 0.02), (lev(burst(n, (150, 0.7, 0.14, 1.0), (420, 0.9, 0.06, 0.35)), -25), 0.02), (lev(rag(n, 0.55), -25), 0), (lev(hanger(n, 0.85 + 0.06 * i, 0.4), -36), 0.12)), 0.3)
@sound('bed_sitter_drags', 4, THING + 2, fade=0.5)
def _(n, i): return room(mix((lev(rag(n, 1.0), -21), 0), (lev(paint_(n, 0.9, ((0, 0), (0.4, 1), (0.9, 0)), (190, 0.8, 1.0), (620, 0.8, 0.4)), -25), 0), *[(lev(tin((n, k), 1900 + 200 * k, 0.05, 0.6, 0.1), -32 - k), 0.02 + 0.03 * k) for k in range(3)], (lev(thud(n, 60, 0.3, 0.8), -25), 0.75)), 0.28)
@sound('bed_sitter_grabs', 3, CALL, fade=0.5)
def _(n, i): return room(mix((lev(whoosh(n, 0.36, 240, 900, 0.75, 1.0), -21), 0), *[(lev(modes(0.4, [(2300 + 260 * k, 1.0, 0.2), (3900 + 300 * k, 0.6, 0.14)], 0.001, (n, k)), -28), 0.30 + 0.018 * k) for k in range(3)], (lev(rag(n, 0.4), -23), 0.28), (lev(hollow(breath(n, 0.7, 'in', 340, 1.7)), -23), 0.36)), 0.3)
@sound('bed_sitter_throws', 2, CALL - 1, fade=0.5)
def _(n, i): return room(mix((lev(whoosh(n, 0.7, 180, 760, 0.35, 1.1), -20), 0), (lev(hollow(breath(n, 0.8, 'out', 380, 1.7)), -22), 0.02), (lev(rag(n, 0.6), -24), 0)), 0.3)
@sound('bed_sitter_torn', 3, THING, fade=0.3)
def _(n, i): return small(mix((lev(tear(n, 0.6, 0.35), -22), 0), (lev(rag(n, 0.5), -25), 0.1), *[(lev(plastic((n, k), 900 + 120 * k, 0.03), -31 - 2 * k), 0.5 + 0.11 * k) for k in range(3)]), 0.3)
@sound('bed_sitter_hurt', 3, HURT, fade=0.3)
def _(n, i): return room(mix((lev(rag(n, 0.4), -20), 0), (lev(thud(n, 88, 0.14), -23), 0), (lev(hanger(n, 0.9 + 0.1 * i, 0.35), -29), 0.01), (lev(hollow(whispered(babble((n, 'h'), 1, 'harsh', 'he', 0.6, 1.0))), -26), 0.03)), 0.25)
@sound('bed_sitter_falls', 2, BIG - 5, fade=0.8)
def _(n, i): return room(mix((lev(hollow(breath(n, 1.1, 'out', 280, 1.9)), -23), 0), (lev(rag(n, 1.0), -19), 0.1), *[(lev(hanger((n, k), 0.75 + 0.12 * k, 0.5), -24 - 1.2 * k), 0.35 + 0.09 * k * (1 + 0.2 * k)) for k in range(6)], (lev(rag((n, 2), 0.9), -21), 0.55), (lev(thud(n, 62, 0.3), -23), 0.6), (lev(knock(n, 260, 0.6, 0.12, 'wood', 0.8), -26), 0.95)), 0.3)
@sound('bed_hand_step', 6, SMALL, fade=0.12)
def _(n, i): return small(mix((lev(knock(n, (380, 420, 350, 405, 440, 365)[i], 0.75, 0.05, 'wood', 0.7), -27), 0), (lev(tick(n, 1800, 6500, 0.004), -32), 0), (lev(cloth(n, 0.1, 0.9), -37), 0.01)), 0.3)
@sound('bed_hand_grabs', 3, CALL - 1, fade=0.4)
def _(n, i): return small(mix((lev(whoosh(n, 0.2, 320, 1100, 0.8, 0.9), -23), 0), (lev(thud(n, 90, 0.16), -20), 0.17), (lev(cloth(n, 0.3, 0.8), -23), 0.15), (lev(paint_(n, 0.75, ((0, 0), (0.12, 1), (0.6, 0.8), (0.75, 0)), (((0, 420), (0.75, 240)), 0.7, 1.0), (1300, 0.7, 0.3)), -23), 0.26), (lev(creak(n, 0.6, 50, 90, ((480, 8), (1100, 9))), -31), 0.3)), 0.4)
@sound('bed_hand_shrinks', 3, THING + 1, fade=0.4)
def _(n, i): return small(mix((lev(reverse(whoosh(n, 0.5, 900, 220, 0.2, 0.9)), -23), 0), (lev(cloth(n, 0.6, 0.9), -25), 0), *[(lev(knock((n, k), 420 - 20 * k, 0.7, 0.04, 'wood', 0.6), -28 - k), 0.05 * k * (1 + 0.1 * k)) for k in range(7)], (lev(lp(breath(n, 0.5, 'in', 520, 1.5), 1200, 1), -28), 0.05)), 0.35)
@sound('bed_shrinks', 2, THING - 1, fade=0.4)
def _(n, i):
    """One is poured into something smaller."""
    d = 1.0; r = line(d, (0, 0.55), (d, 2.1)); x = faster(mix((bell(hz('A4'), 2.0, 'glass', 1.6, 0.7, name=n), 0), (bell(hz('E5'), 2.0, 'glass', 1.4, 0.5, name=(n, 2)), 0.05)), r); return halo(mix((lev(x, -25), 0), (lev(bubbles(n, 0.7, 24, 500, 1900), -31), 0), (lev(reverse(puff(n, 0.5, 500, 0.4)), -29), 0.1), (lev(drop(n, 900, 0.08, 0.9), -28), 0.72)), 0.25, 'wood', 0.8)

# ------------------------------------------------------------------------------------------------------------------ him
# He has no voice of his own. It is the child's, so slow that it is as deep as a cellar; the smaller he is, the more one hears whose it is.

def his(x, deep=0.42, dark=2400): return warm(eq(lp(faster(x, deep), dark, 1), ('low', 120, 4)), 1.8, 0.05)
def pelt(name, d=0.8, rate=0.0):
    """Hair, a great deal of it, that goes against itself."""
    y = add(cloth((name, 'pelt'), d, 0.95), paint_((name, 'hair'), d, ((0, 0), (d * 0.3, 1), (d, 0)), (240, 0.9, 1.0), (900, 0.9, 0.35)) * 0.6); return y * (0.35 + 0.65 * np.abs(np.sin(math.pi * rate * T(len(y) / SR)[:len(y)]))) if rate else y
def lost(name, k=6, d=0.6, first=0.0):
    """What has been lost, and is in there: a button, a spoon, a key, a coin; it knocks together."""
    r = seed((name, 'lost')); return mix(*[((lambda j: tin((name, j), 1500 + 220 * (j % 5), 0.10, 0.6, 0.3) if j % 3 == 0 else plastic((name, j), 800 + 90 * j, 0.04) if j % 3 == 1 else china((name, j), 1700 + 60 * j, 0.06))(j), first + float(r.uniform(0, d)), float(r.uniform(0.35, 1.0))) for j in range(k)])
def shelf_(name, k=5, d=0.5):
    """Whatever stands on the shelves of the room, when the floor jumps."""
    r = seed((name, 'shelf')); return mix(*[(add(china((name, 's', j), float(r.uniform(1100, 2300)), 0.09, 0.5), knock((name, 's', j), float(r.uniform(300, 700)), 0.5, 0.05, 'wood', 0.3) * 0.7), 0.05 + float(r.uniform(0, d)) ** 1.3, float(r.uniform(0.3, 1.0))) for j in range(k)])
@sound('bed_bogey_comes', 1, HUGE, fade=1.2)
def _(n, i):
    """The house stops. Then somebody under the bed breathes in, and goes on breathing in, for much longer than there is room for."""
    up = 3.4; b = breath(n, up, 'in', 210, 2.2); b = b * line(len(b) / SR, (0, 0.1), (up * 0.8, 1), (len(b) / SR, 0), curve=1.5)
    v = his(kid(n, 1, 'sleepy', 0.80, 3.2, 0.0, 'ˈɑːːː.'), 0.26, 1900); return room(mix((lev(b, -22), 0.2), (lev(groan(n, 2.2, (0, 26), (1.4, 44), (2.2, 33)), -23), 0.7), *[(lev(tower((n, k), 0.9, 9 + 3 * k, 20, 1.0, 0.4), -28), 0.5 + 0.8 * k) for k in range(3)], (lev(lost(n, 7, 1.6), -33), 1.6), (lev(thud(n, 31, 1.6, 0.8), -14), 3.75), (lev(burst(n, (62, 0.6, 0.6, 1.0), (190, 0.8, 0.25, 0.5)), -19), 3.75), (lev(shelf_(n, 11, 1.3), -26), 3.85), (lev(v, -17), 4.0), (lev(beast(n, 2.6, 29, 3.4, 0.34, 0.2, None, 0.1) * swell(2.6, 0.3, 1.4), -20), 4.0)), 0.36, 2.4)
@sound('bed_bogey_breath', 4, CALL + 1, fade=0.9)
def _(n, i): d = (2.3, 2.6, 2.1, 2.4)[i]; w = 'in' if i % 2 == 0 else 'out'; return room(mix((lev(breath(n, d, w, 190 + 25 * i, 2.2), -21), 0), (lev(beast(n, d, 27 + 2 * i, 3.4, 0.30, 0.1) * swell(d, d * 0.4, d * 0.5), -25), 0), (lev(tower(n, 0.7, 10, 22, 0.9, 0.4), -34), d * 0.55), (lev(pelt(n, d * 0.8), -34), 0.1)), 0.36, 1.8)
@sound('bed_bogey_step', 5, BIG - 3, fade=0.9)
def _(n, i): return room(mix((lev(groan(n, 0.5, (0, 60), (0.5, 42)), -30), 0), (lev(thud(n, (35, 38, 33, 37, 36)[i], 1.1, 0.8), -13), 0.10), (lev(burst(n, (74, 0.6, 0.42, 1.0), (210, 0.8, 0.16, 0.6), (640, 0.9, 0.05, 0.2)), -18), 0.10), (lev(pelt(n, 0.7), -28), 0.05), (lev(shelf_(n, 6, 0.55), -30), 0.16), (lev(lost(n, 4, 0.4), -34), 0.14)), 0.34, 1.6)
@sound('bed_bogey_growls', 4, BIG - 2, fade=0.7)
def _(n, i):
    d = (1.5, 1.9, 1.3, 1.7)[i]; v = his(kid(n, 1, 'harsh', 0.80, 1.5, 0.0, ('ɡɹˈɑːː!', 'hˈɔːː!', 'ˈʌːɹː!', 'mˈɑːː!')[i]), 0.36 + 0.02 * i, 2600); return room(mix((lev(v, -17), 0), (lev(beast(n, d, 41 + 3 * i, 2.8, 0.52, 0.4, [(0, 'm'), (0.3, 'o'), (d * 0.7, 'a'), (d, 'm')], 0.15, 0.4, 0.4) * swell(d, 0.10, 0.8), -20), 0.02), (lev(pelt(n, 0.8), -30), 0.1)), 0.30, 1.5)
@sound('bed_bogey_idle', 5, CALL - 1, fade=0.6)
def _(n, i):
    """He mutters: whatever the child has said of him before it fell asleep."""
    k = (3, 2, 4, 3, 2)[i]; v = his(kid(n, k, 'soft', 0.84, 0.95, 0.35), 0.44 + 0.02 * i, 2100); return room(mix((lev(v, -21), 0.1), (lev(pelt(n, 1.0), -31), 0), (lev(lost(n, 3, 0.8), -36), 0.3), (lev(breath(n, 0.9, 'out', 300, 1.8), -29), 0.2 + len(v) / SR)), 0.28, 1.2)
@sound('bed_bogey_claps', 3, HUGE - 4, fade=0.9)
def _(n, i): return room(mix((lev(whoosh(n, 0.42, 160, 620, 0.85, 1.2), -19), 0), (lev(burst(n, (96, 0.6, 0.30, 1.0), (260, 0.9, 0.14, 0.9), (880, 1.0, 0.05, 0.6), (2300, 1.0, 0.018, 0.3)), -11), 0.38), (lev(burst((n, 2), (120, 0.7, 0.2, 1.0), (520, 0.9, 0.08, 0.6)), -16), 0.395), (lev(fluff(n, 0.4, 150), -20), 0.38), (lev(puff(n, 0.7, 260, 0.6), -20), 0.44), (lev(whoosh((n, 3), 0.9, 700, 140, 0.12, 1.0, 0.5), -22), 0.42), (lev(shelf_(n, 5, 0.5), -30), 0.5)), 0.38, 1.9)
@sound('bed_bogey_shakes', 3, CALL + 1, fade=0.5)
def _(n, i): d = 1.5; e = line(d, (0, 0), (0.25, 1), (1.05, 0.9), (d, 0)); return room(mix((lev(fit(pelt(n, d, 8.4 + 0.6 * i), int(d * SR)) * e, -19), 0), (lev(fit(flutter(n, d, 9, 480, 1.4), int(d * SR)) * e, -24), 0), (lev(lost(n, 16, 1.15), -24), 0.15), (lev(his(kid(n, 1, 'soft', 0.84, 1.3, 0.5, 'bɹɹˈʌː.'), 0.5), -22), 0.2), (lev(thud(n, 48, 0.4), -23), 1.25)), 0.26, 1.1)
@sound('bed_bogey_laughs', 4, BIG - 3, fade=0.6)
def _(n, i):
    """The child's own giggle, from the bottom of a well; and he is ticklish."""
    v = his(titter(n, i, 1.0), (0.42, 0.46, 0.40, 0.44)[i], 2700); d = len(v) / SR; return room(mix((lev(v, -17), 0), (lev(fit(beast(n, d, 52, 2.4, 0.5, 0.2, [(0, 'a'), (d, 'o')], 0.2, 0.4, 0.2), len(v)) * lp(np.abs(v), 9, 1) / max(1e-6, float(np.max(lp(np.abs(v), 9, 1)))), -24), 0), (lev(pelt(n, d, 5.0), -31), 0), (lev(lost(n, 5, d * 0.8), -33), 0.1)), 0.28, 1.3)
def slide_(x, *path): return faster(x, line(len(x) / SR, *path))
@sound('bed_bogey_grows', 2, HUGE - 1, fade=0.9)
def _(n, i): v = kid(n, 1, 'soft', 0.84, 3.4, 0.0, ('ˈɑːːː.', 'ˈɔːːː.')[i]); d = len(v) / SR; y = warm(lp(slide_(v, (0, 0.95), (d * 0.7, 0.42), (d, 0.32)), 2600, 1), 2.0); return room(mix((lev(y, -17), 0.1), (lev(whoosh(n, 1.7, 120, 520, 0.7, 1.2), -20), 0), (lev(groan(n, 1.8, (0, 84), (1.0, 40), (1.8, 28)), -21), 0.2), (lev(pelt(n, 1.8), -25), 0.2), (lev(thud(n, 34, 1.3, 0.8), -16), 1.7), (lev(shelf_(n, 8, 0.9), -28), 1.75)), 0.34, 1.9)
@sound('bed_bogey_shrinks', 2, BIG - 2, fade=0.7)
def _(n, i): v = kid(n, 1, 'soft', 0.84, 2.6, 0.0, ('ˈoʊːː.', 'ˈuːːː.')[i]); d = len(v) / SR; y = lp(slide_(v, (0, 0.34), (d * 0.5, 0.55), (d, 1.15)), 3800, 1); return room(mix((lev(y, -19), 0.05), (lev(whoosh(n, 1.3, 700, 180, 0.15, 0.9, 0.5), -21), 0), (lev(paint_(n, 1.2, ((0, 0), (0.1, 1), (1.2, 0)), (((0, 300), (1.2, 1300)), 0.35, 1.0), (2600, 0.8, 0.25)), -26), 0.05), (lev(pelt(n, 0.9), -26), 0.1), (lev(lost(n, 9, 0.9), -27), 0.35), (lev(fluff(n, 0.3, 180), -24), 1.2)), 0.28, 1.2)
@sound('bed_bogey_sulks', 4, THING, fade=0.2)
def _(n, i): v = lp(faster(kid(n, 1, 'small', 0.80, (0.8, 1.0, 0.7, 1.1)[i], (0.9, 0.2, 0.9, 0.5)[i], ('hˈʌmf.', 'nˈɑː!', 'hˈm.', 'ˈuːf.')[i]), 0.74), 3000, 1); return small(mix((lev(v, -22), 0.12), (lev(paint_(n, 0.16, ((0, 0), (0.05, 1), (0.16, 0)), (((0, 1500), (0.16, 2100)), 0.5, 1.0)), -31), 0), (lev(pelt(n, 0.4), -30), 0.05)), 0.3)
@sound('bed_bogey_small', 5, SMALL + 2, fade=0.2)
def _(n, i): v = lp(faster(kid(n, (1, 2, 1, 3, 2)[i], 'sleepy', 0.82, 0.85, 0.6), 0.80), 2800, 1); return small(mix((lev(v, -24), 0.05), (lev(pelt(n, 0.5), -33), 0), (lev(breath(n, 0.5, 'in', 1200, 0.8), -36), 0.05 + len(v) / SR)), 0.3)
@sound('bed_star_lamp', 2, THING - 2, fade=0.8)
def _(n, i):
    """A click; and the stars go up one after another."""
    q = (('E5', 'G5', 'E6', 'D6', 'G6', 'C7'), ('C5', 'E5', 'A5', 'G5', 'D6', 'E6'))[i]; return small(mix((lev(plastic(n, 1300, 0.03), -26), 0), (lev(ratchet(n, 5, 0.045, 1900, 0.2, 0.4), -36), 0.05), *[(lev(bell(hz(a), 1.8, 'celesta', 1.3, 0.6, name=(n, k)), -31 - 0.8 * k), 0.10 + 0.085 * k) for k, a in enumerate(q)]), 0.4)

from .music import stab, drum, sour, flt as pip
def tread(name, f=40, g=1.0): return add(thud((name, 't'), f, 0.8, 0.8), burst((name, 'tb'), (f * 2, 0.7, 0.30, 0.8), (240, 0.9, 0.09, 0.35), (900, 1.0, 0.03, 0.10)), shelf_(name, 3, 0.18) * 0.05) * g
@sound('mus_bed_bogey', 1, BIG - 1, top=0.75, **SONG)
def _(n, i):
    """He Is as Large as You Are Afraid. Three to the bar, and on the first of them he sets down a foot. The tune is the lullaby, sung from the cellar."""
    from .music import tol, organ, low_
    p = Page(n, 66, 0.0, 0.006, loop=96); a, f, d, e, bb = 'A1:1.5:1.0 A1:.5:.5 E2:1:.7', 'F1:1.5:1.0 F1:.5:.5 C2:1:.7', 'D2:1.5:1.0 D2:.5:.5 A1:1:.7', 'E1:1.5:1.0 E1:.5:.5 G#1:1:.7', 'Bb1:1.5:1.0 Bb1:.5:.5 F2:1:.7'
    bars = [a, a, bb, a, a, f, bb, e, a, a, d, a, f, d, e, e, d, d, a, a, bb, bb, e, e, a, f, d, bb, a, f, e, e]; p.play('ost', bow(0.9, 0.05, 0.3, 4), ' '.join(bars), 0, 12, spreadn=0.2).play('sub', low_, ' '.join(f'{b.split(":")[0]}:3' for b in bars), 0)
    p.play('voice', sing('o', 0.25, 0.9, 7, 0.10), 'E3:3 G3:3 E3:3 D3:6 C3:3 A2:3 C3:3', 24, g=1.2, pan=-0.1).play('voice', sing('a', 0.25, 0.9, 6, 0.10), 'D3:3 E3:9 F3:3 E3:3 D3:3 C3:3', 48, g=1.2, pan=0.1).play('voice', sing('o', 0.25, 0.9, 7, 0.10), 'E3+A3:3 D3+F3:3 D3+F3:3 Bb2+D3:3 E3+A3:3 C3+F3:3 B2+E3:6', 72, g=1.0, spreadn=0.5)
    p.play('high', bow(0.5, 1.6, 1.8, 4), 'E5:6 F5:3 E5:3 E5:6 F5:3 G#4:3', 0, g=0.7, spreadn=0.5).play('high', bow(0.7, 0.9, 1.2, 5), 'D5+F5:6 C5+E5:6 Bb4+D5:6 G#4+D5:6', 48, g=0.8, spreadn=0.6, swellto=1.3)
    p.play('box', box, sour(T1, 7), 12, 0, 0.8, 0.45).play('box', box, sour('E5:1 G5:1 E5:1 D5:2 -:1 Eb5:1 D5:1 B4:4', 5), 72, 0, 0.9, -0.4).play('bell', tol, 'A1:12:1.0 A1:12:.8 A1:12:1.0 F1:6:.8 E1:6:.9 D2:12:.9 Bb1:6:.8 E1:6:.9 A1:12:1.0 A1:6:.8 E1:6:1.0', 0)
    for b in range(32): p.put('foot', tread((n, b % 4), (41, 38)[b % 2], 1.0 if b % 2 == 0 else 0.8), p.sec(3 * b)); (p.put('foot', drum((n, 'x', b % 3), 62, 0.35, 0.3), p.sec(3 * b + 2)) if b >= 8 else None)
    for b in range(28, 32): [p.put('foot', drum((n, 'r', j), 58 + 5 * j, 0.25 + 0.05 * (b - 28) + 0.05 * j, 0.25), p.sec(3 * b + 1 + 0.5 * j)) for j in range(4)]
    for k, t in enumerate((8, 31, 55, 79)): p.put('house', inside(lp(groan((n, k), 1.6, (0, 40), (1.0, 62), (1.6, 45)), 1200, 1), 'far', 0.6), p.sec(t), 1.0, (0.6, -0.6)[k % 2])
    return p.done(dict(ost=(-20, 'hall', 0.3), sub=(-24, 'hall', 0.0), voice=(-19, 'crypt', 0.4), high=(-27, 'hall', 0.5), box=(-27, 'far', 0.5), bell=(-23, 'crypt', 0.35), foot=(-17, 'hall', 0.3), house=(-32, 'far', 0.3)), 96, 6.0, 0.3, 0.6)
@sound('mus_bed_bogey_large', 1, BIG - 1, top=0.72, **SONG)
def _(n, i):
    """Lights Out, Lights On. The same steps twice as fast, and somebody has let the toys play along: he does not like it, it makes him look a fool."""
    from .music import organ
    p = Page(n, 132, 0.0, 0.005, loop=144); o = lambda a, b, c: f'{a}:1:1.0 {b}:1:.55 {c}:1:.6'; a, e, d, f, g, c, q = o('A2', 'C4+E4', 'C4+E4'), o('E2', 'G#3+D4', 'B3+E4'), o('D3', 'F4+A4', 'F4+A4'), o('F2', 'A3+C4', 'C4+F4'), o('G2', 'B3+D4', 'D4+G4'), o('C3', 'E4+G4', 'E4+G4'), o('Bb2', 'D4+F4', 'D4+F4')
    bars = [a, a, d, a, a, f, q, e] + [a, a, d, a, f, d, e, a] + [c, g, c, f, c, d, e, e] + [f, c, d, a, q, q, e, e] + [a, a, d, a, f, d, e, a] + [d, a, q, a, d, f, e, e]; p.play('pah', stab(0.8), ' '.join(bars), 0, spreadn=0.3).play('tuba', organ, ' '.join(f'{b.split(":")[0]}:1.4:1.0 -:1.6' for b in bars), 0, -12, 0.9)
    p.play('low', bow(0.9, 0.03, 0.2, 4), 'E3:1 G3:1 E3:1 D3:2 C3:1 A2:1 C3:1 D3:1 E3:3 E3:1 G3:1 A3:1 G3:2 E3:1 F3:1 E3:1 D3:1 E3:3', 24, g=1.2).play('toy', toy, 'E5:1 G5:1 E5:1 D5:2 C5:1 E5:1 D5:1 C5:1 D5:3 E5:1 G5:1 A5:1 G5:2 E5:1 D5:1 C5:1 B4:1 G#4:3', 48, 12, pan=0.35).play('kal', kal, 'A4:2 C5:1 G4:3 F4:2 A4:1 E4:3 D4:1 F4:1 Bb4:1 A4:2 F4:1 E4:1 G#4:1 B4:1 E5:3', 72, 12, pan=-0.35)
    p.play('low', bow(0.9, 0.03, 0.2, 4), 'E3:1 G3:1 E3:1 D3:2 C3:1 A2:1 C3:1 D3:1 E3:3 F3:1 A3:1 F3:1 D3:2 F3:1 E3:1 D3:1 B2:1 A2:3', 96, g=1.2).play('toy', toy, 'E5:1 G5:1 E5:1 D5:2 C5:1 A4:1 C5:1 D5:1 E5:3 F5:1 A5:1 F5:1 D5:2 F5:1 E5:1 D5:1 B4:1 A4:3', 96, 12, 0.8, 0.35).play('whistle', pip, 'D6:3 C6:3 Bb5:3 A5:3 D6:1 E6:1 F6:1 E6:2 D6:1 B5:3 G#5:3', 120, g=0.8, pan=0.2)
    for b in range(144):
        k, bar = b % 3, b // 3
        if k == 0: p.put('drum', drum((n, bar % 4), 52 if bar % 2 == 0 else 47, 1.0, 0.35), p.sec(b))
        elif bar >= 8: p.put('snare', add(tin((n, b % 5), 620, 0.05, 0.6, 0.4), burst((n, 'sn', b % 5), (420, 0.9, 0.05, 0.6), (2600, 1.2, 0.03, 0.35))), p.sec(b), 0.8 if k == 2 else 0.55, 0.3)
        if bar % 8 == 7: [p.put('snare', burst((n, 'roll', j), (420, 0.9, 0.04, 0.6), (2600, 1.2, 0.025, 0.4)), p.sec(b + 0.25 * j), 0.35 + 0.05 * j, 0.3) for j in range(4)]
    for k, t in enumerate((23, 47, 71, 119)): p.put('snare', ratchet((n, k), 14, 0.022, 1500, 0.25, 0.6), p.sec(t), 0.8, -0.4)
    return p.done(dict(pah=(-22, 'room', 0.25), tuba=(-21, 'hall', 0.25), low=(-18, 'hall', 0.25), toy=(-21, 'room', 0.3), kal=(-22, 'room', 0.3), whistle=(-25, 'hall', 0.35), drum=(-18, 'hall', 0.2), snare=(-26, 'room', 0.25)), 144, 5.0, 0.0, 0.5)
@sound('mus_bed_bogey_small', 1, TUNE + 1, top=0.75, **SONG)
def _(n, i):
    """Who Is Under the Bed. On tiptoe; whoever is looked for has his hands before his eyes, and thinks that nobody sees him."""
    p = Page(n, 112, 0.03, 0.012, loop=96); w = lambda a, b, c: f'{a}:1:.9 -:.5 {b}:.5:.5 {c}:1:.6'; a, d, e, f, c, g = w('A2', 'E3', 'C4'), w('D3', 'A3', 'F4'), w('E2', 'B2', 'G#3'), w('F2', 'C3', 'A3'), w('C3', 'G3', 'E4'), w('G2', 'D3', 'B3')
    p.play('tip', hrp, ' '.join([a, a, d, a, f, d, e, e, a, a, d, a, f, d, e, a, c, g, c, f, d, a, e, e, f, c, d, a, f, d, e, a]), 0, spreadn=0.3)
    p.play('kal', kal, 'E5:1 G5:1 E5:1 D5:2 C5:1 A4:1 -:1 D5:1 E5:3 F5:1 A5:1 F5:1 D5:2 F5:1 E5:1 D5:1 B4:1 A4:3', 24, pan=0.3).play('pipe', pip, 'E5:1 G5:1 C6:1 B5:2 G5:1 E5:1 G5:1 C6:1 A5:3 F5:1 A5:1 D6:1 C6:2 A5:1 G#5:1 B5:1 D6:1 E5:3', 48, g=0.8, pan=-0.2).play('kal', kal, 'A5:2 F5:1 G5:2 E5:1 F5:2 D5:1 E5:3 F5:1 E5:1 D5:1 F5:2 D5:1 B4:1 C5:1 B4:1 A4:3', 72, pan=0.3)
    for b in range(32): p.put('peep', tick((n, b % 6), 2500, 7000, 0.008), p.sec(3 * b + 1.5), 0.6, 0.4 * (-1) ** b); (p.put('peep', plastic((n, b % 5), 1000 + 90 * (b % 5), 0.03), p.sec(3 * b + 2.5), 0.7, -0.3) if b % 4 == 3 else None)
    return p.done(dict(tip=(-20, 'room', 0.35), kal=(-20, 'room', 0.4), pipe=(-24, 'hall', 0.4), peep=(-33, 'room', 0.3)), 96, 5.0, 0.2, 0.8)
