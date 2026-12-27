"""The Night Watchman, his clapper and his cart; what is paid for a watch; a rattle; and the two guards that are made after his plans."""
from .foley import *
from .speech import *
from .made import *
from .bed import room, small, paint_, groan, spring, tin, ratchet, kid
from .life import foot
from .music import Page, T1, T2, T3, box, cel
from .quiet import low, hush_, env_

@sound('quiet_clapper', 3, CALL - 2, fade=0.35)
def _(n, i):
    """A ball of box on a board of maple: tok. All is well, it says, and somebody is up who sees to that."""
    f = (880, 905, 862)[i]; return inside(mix((lev(knock(n, f, 0.95, 0.10, 'wood', 0.5), -17), 0), (lev(knock((n, 2), f * 1.92, 0.9, 0.05, 'wood', 0.2), -25), 0.001), (lev(tick(n, 1800, 7000, 0.004), -29), 0)), 'sky', 0.34)
@sound('quiet_cart', 3, SMALL + 1, fade=0.4)
def _(n, i):
    """One of the wheels has been wanting grease since autumn, and forty small drawers have something to say about every stone."""
    r = seed(n); d = 0.95; return small(mix((lev(groan(n, d, (0, 330 + 25 * i), (d * 0.45, 470), (d, 350), body=((820, 11), (1650, 12), (2900, 12)), rough=0.10, dry=0.6), -31), 0), (lev(low(n, 0.5, 74), -31), 0), (lev(sand(n, d, 0.3, 0.3), -33), 0),
        *[(lev(knock((n, k), float(r.uniform(700, 1500)), 0.6, 0.025, 'wood', 0.2), -34 - 0.5 * k), float(r.uniform(0.0, 0.8))) for k in range(6)], (lev(tin((n, 'c'), 1900, 0.05, 0.4, 0.0), -39), 0.4)), 0.22)
@sound('quiet_man_says', 4, VOICE - 3, fade=0.3)
def _(n, i):
    """An old man who has talked to nobody but himself since midnight."""
    return small(mix((lev(eq(babble(n, 4 + i % 3, 'old', 'he', (1.10, 1.06, 1.14, 1.08)[i], 1.05, 0.25, 0.12), ('peak', 240, 3, 1.0)), -21), 0.02), (lev(breath(n, 0.4, 'out', 520, 1.1), -34), 1.4)), 0.16)
@sound('quiet_man_yes', 2, VOICE - 4, fade=0.3)
def _(n, i): return small(mix((lev(babble(n, 2, 'old', 'he', 1.10, 1.0, ipa=('m hˈʌm! ˈaɪ.', 'ˈaɪ ˈaɪ, ɡˈʊd.')[i]), -21), 0), (lev(coin_(n, 2), -31), 0.45)), 0.16)
@sound('quiet_man_no', 2, VOICE - 4, fade=0.3)
def _(n, i): return small(lev(babble(n, 2, 'old', 'he', 1.12, 1.15, ipa=('m, nˈeɪ.', 'ˈɛː, nˈoʊ noʊ.')[i]), -21), 0.16)
def coin_(name, k=3):
    r = seed((name, 'coin')); return mix(*[(bell(float(r.uniform(2300, 3900)), 0.5, 'anvil', 0.30, 0.9, name=(name, j)) * float(r.uniform(0.5, 1.0)), 0.07 * j + float(r.uniform(0, 0.03))) for j in range(k)])
@sound('quiet_coins', 3, SMALL, fade=0.4)
def _(n, i): return small(mix((lev(coin_(n, 3 + i), -25), 0), (lev(bell(hz('E7'), 0.5, 'glass', 0.4, 0.5, name=n), -36), 0.05)), 0.25)
@sound('quiet_rattling', 3, THING, fade=0.3)
def _(n, i):
    """Peas in a wooden ball, and a small fist that means it."""
    r = seed(n); t = 0.0; p = []
    for k in range(7 + i % 2):
        d = float(r.uniform(0.10, 0.14)); p.append((lev(grains(d, 190, lambda q, a: knock((n, k, round(a, 3)), float(seed((n, k, round(a, 3))).uniform(1100, 2300)), 0.8, 0.012, 'wood', 0.15), (n, k)), -20 - 1.6 * (k % 2)), t)); t += d + float(r.uniform(0.015, 0.045))
    return small(mix(*p, (lev(knock(n, 540, 0.4, 0.05, 'wood', 0.5), -31), 0)), 0.2)
@sound('quiet_twang', 3, THING + 1, fade=0.4)
def _(n, i):
    """The braces of somebody's grandfather, let go; the spoon knocks, and off it is."""
    f = (96, 104, 90)[i]; d = 0.6; x = T(d); y = sum(a * np.sin(TAU * np.cumsum(line(x, (0, f * k * 1.35), (0.06, f * k), (d, f * k * 0.96))) / SR) for k, a in ((1, 1.0), (2, 0.7), (3, 0.45), (4, 0.25), (5, 0.15))) * die(d, 0.45) * (1 + 0.4 * np.sin(TAU * 23 * x) * die(d, 0.3))
    return small(mix((lev(y, -20), 0.02), (lev(knock(n, 300, 0.6, 0.09, 'wood', 1.0), -21), 0.06), (lev(whoosh(n, 0.36, 260, 900, 0.4, 0.8), -25), 0.04), (lev(cloth(n, 0.25, 0.8), -30), 0.03)), 0.2)
@sound('quiet_winds', 3, THING - 1, fade=0.3)
def _(n, i): return small(mix((lev(ratchet(n, 7, 0.062, 1650 + 70 * i, 0.18, 0.7), -23), 0), (lev(spring(n, 520, 640, 0.6, 9, 0.4), -35), 0.05), (lev(creak(n, 0.45, 70, 110, ((900, 12), (2100, 13)), 0.2), -34), 0)), 0.25)
@sound('quiet_wound', 1, SMALL, fade=0.3)
def _(n, i): return small(mix((lev(ratchet(n, 1, 0.05, 1500), -26), 0), (lev(knock(n, 420, 0.7, 0.05, 'wood', 0.5), -29), 0.04), (lev(spring(n, 660, 640, 0.35, 14, 0.4), -34), 0.05)), 0.25)
@sound('quiet_sings', 3, TUNE - 3, fade=1.2, q=2)
def _(n, i):
    """A line of the lullaby out of a box one could hold in one hand. Each tooth of the comb is a little out, and one hears the drum go round."""
    p = Page(n, 60, 0.012, 0.010); p.play('box', box, (T1, T2, T3)[i], 0.0, 12).play('low', box, ('A3:3 F3:3 D4:3 C4:3', 'C4:3 E4:3 F4:3 C4:3', 'A3:3 G3:3 F3:3 A3:3')[i], 0.0, 12, g=0.55)
    for k in range(48): p.put('teeth', tick((n, k % 7), 2200, 7000, 0.002), p.sec(0.25 * k), 0.6 if k % 4 else 1.0)
    return p.done(dict(box=(-21, 'wood', 0.35), low=(-27, 'wood', 0.35), teeth=(-46, 'wood', 0.2)), 12, 1.2, 0.0, 0.3)
@sound('quiet_sung', 1, SMALL + 1, fade=0.8)
def _(n, i):
    """The last three teeth, each with a longer thought before it."""
    return small(mix(*[(lev(bell(hz(q), 1.4, 'celesta', 1.0, 0.8, name=(n, k)), -26 - 2 * k), t) for k, (q, t) in enumerate((('E6', 0.0), ('D6', 0.55), ('B5', 1.45)))], (lev(ratchet(n, 2, 0.5, 1300), -35), 0.2)), 0.3)
