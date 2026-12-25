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
