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
