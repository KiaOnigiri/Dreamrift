"""The First Cockerel: one voice for all of him, and it is that of any cock (waking.py), out of a throat ten times as large, with a bell in it and the sun behind; and a pillow in the air."""
from .foley import *
from .speech import *
from .made import *
from .bed import room, small, paint_, groan, spring, tin, tower
from .life import foot
from .things import shimmer, click
from .dreams import notes, chord
from .music import Page, box, cel, hrp, bow, sing, bwl, gls, flt
from .waking import crow
from .quiet import low, hush_, env_, BARS, LULL, _page, _whole


def vast(x, k=0.5):
    """The same out of something very large: slower, and deeper by as much."""
    return faster(x, k)
def cluck(name, f=190.0, d=0.16, up=1.25, size=2.0, rough=0.10):
    """Ko. A throat that is shut, opened by a push, and shut again."""
    x = T(d); g = line(x, (0, f * 0.8), (d * 0.35, f * up), (d, f * 0.7)); y = cords(g, d, rough, 0.30, 0.35, 0.7, name) + noise(d, (name, 'air'), 300, 4200, 0.3) * 0.25
    return throat(y, [(0, 'u'), (d * 0.3, 'o'), (d, 'u')], size, 0.95) * line(d, (0, 0), (0.012, 1), (d * 0.5, 0.75), (d, 0))
def squawk(name, d=0.5, f=330.0, size=1.7, rough=0.22):
    """And when something hurts him."""
    x = T(d); g = line(x, (0, f * 0.8), (d * 0.18, f * 1.5), (d * 0.5, f * 1.25), (d, f * 0.62)) * (1 + 0.05 * np.sin(TAU * 27 * x)); y = cords(g, d, rough, 0.40, 0.45, 0.9, name) + noise(d, (name, 'torn'), 600, 7000, 0.3) * 0.45
    return warm(throat(y, [(0, 'o'), (d * 0.2, 'a'), (d * 0.6, 'a'), (d, 'o')], size, 0.97), 2.4) * line(d, (0, 0), (0.015, 1), (d * 0.6, 0.8), (d, 0))
def beat(name, d=0.55, f=95.0):
    """One stroke of a wing as large as a barn door."""
    return add(whoosh(name, d, f, f * 3.2, 0.42, 0.8, 0.12), paint_((name, 'low'), d, ((0, 0), (d * 0.38, 1), (d, 0)), (58, 0.7, 1.4)), cloth((name, 'f'), d * 0.8, 0.6) * 0.12)

@sound('cock_wings', 4, CALL - 2, fade=0.4)
def _(n, i): return inside(mix((lev(beat(n, 0.60 + 0.03 * i, 88 + 6 * i), -21), 0), (lev(leaves(n, 0.3, 0.7), -36), 0.12)), 'sky', 0.16)
@sound('cock_breath', 1, CALL, fade=0.12)
def _(n, i):
    """He draws breath, and there is no end to it. With it something hot comes up his throat, and hums, and the higher it comes the brighter."""
    d = 5.0; x = T(d); air = breath(n, d, 'in', 420, 1.9); storm = wind(n, d, 260, 0.5, 0.6, 0.6, 0.2) * line(d, (0, 0.1), (d * 0.9, 1), (d, 0.9)); up = line(x, (0, hz('A2')), (d, hz('A3')))
    glow_ = sum(np.sin(TAU * np.cumsum(up * k * (1 + 0.002 * np.sin(TAU * (3 + k) * x))) / SR) / k ** 1.2 for k in (1, 1.5, 2, 3, 4, 5.02)) * line(d, (0, 0), (d * 0.3, 0.25), (d, 1)) ** 1.6
    rattle = grains(d, lambda t: 6 + 26 * (t / d) ** 2, lambda q, a: knock((n, round(a, 3)), 260, 0.3, 0.04, 'wood', 0.5) * (0.2 + 0.8 * a / d), (n, 'tiles'))
    return inside(mix((lev(air, -24), 0), (lev(storm, -25), 0), (lev(warm(glow_, 1.6), -23), 0), (lev(creak(n, 2.4, 20, 54, ((160, 8), (400, 9), (900, 8))), -33), 2.3), (lev(rattle, -33), 0)), 'sky', 0.14)
@sound('cock_crow', 1, CALL + 5, fade=1.4, q=4)
def _(n, i):
    """Everybody in the world wakes up. Three short ones, and the long one with a bell in it and brass under it, that bends at last and breaks."""
    c = vast(crow(n, 640, 1.02, 21.0), 0.53); d = len(c) / SR; t0 = 0.79 / 0.53
    brass = lambda k, q, dd: warm(sum(np.sign(np.sin(TAU * np.cumsum(line(T(dd), (0, hz(q) * k * 0.97), (0.08, hz(q) * k), (dd * 0.7, hz(q) * k), (dd, hz(q) * k * 0.80))) / SR)) for k in (1.0,)), 1.2)
    horn = add(*[lp(brass(1.0, q, 1.75), 1150, 2) * line(1.75, (0, 0), (0.09, 1), (1.2, 0.8), (1.75, 0)) for q in ('A2', 'E3', 'A3', 'C#4')])
    ring_ = add(bell(hz('A3'), 4.2, 'church', 3.4, 0.9, 0.0016, 0.004, n), bell(hz('E4'), 3.6, 'church', 2.6, 0.9, 0.0016, 0.004, (n, 2)) * 0.6)
    sub_ = np.sin(TAU * np.cumsum(line(T(1.7), (0, 62), (0.2, 55), (1.7, 33))) / SR) * swell(1.7, 0.03, 0.9)
    return inside(mix((lev(warm(c, 2.6), -14), 0), (lev(horn, -20), t0), (lev(ring_, -23), t0), (lev(sub_, -18), t0), (lev(whoosh(n, 1.6, 200, 2600, 0.15, 1.0, 0.4), -27), t0), (lev(thud(n, 46, 0.5, 0.8), -21), t0)), 'sky', 0.42)
@sound('cock_land', 2, CALL, fade=0.7)
def _(n, i):
    """A cart-load of him comes down on the rafters, and every tile has something to say to that."""
    r = seed(n); return inside(mix((lev(thud(n, 52 - 4 * i, 0.42, 0.85), -17), 0), (lev(burst(n, (150, 0.9, 0.10, 1.0), (520, 1.0, 0.06, 0.6), (1700, 1.0, 0.03, 0.25)), -20), 0), (lev(tower(n, 0.9, 60, 24, 1.2), -26), 0.05), (lev(beat((n, 'w'), 0.5, 90), -27), -0.0),
        *[(lev(knock((n, k), float(r.uniform(420, 900)), 0.7, 0.05, 'wood', 0.3), -30 - 0.8 * k), 0.06 + float(r.uniform(0.03, 0.09)) * k) for k in range(9)]), 'hall', 0.22)
@sound('cock_fall', 2, CALL + 1, fade=0.9)
def _(n, i):
    """Head over heels off the roof, and the ground is there sooner than he thought."""
    r = seed(n); return inside(mix((lev(squawk(n, 0.35, 260 - 20 * i, 2.0), -23), 0), (lev(thud(n, 44, 0.55, 0.9), -15), 0.05), (lev(burst(n, (120, 0.9, 0.16, 1.0), (380, 1.0, 0.09, 0.7), (1300, 1.0, 0.05, 0.3)), -18), 0.05), (lev(sand(n, 1.0, 0.03, 0.4), -25), 0.07),
        *[(lev(thud((n, k), 70 + 8 * k, 0.16, 0.6), -24 - 3 * k), 0.24 + 0.13 * k) for k in range(3)], (lev(leaves(n, 1.2, 0.5), -31), 0.2), (lev(cluck((n, 'c'), 170, 0.22, 0.9, 2.1), -28), 0.72)), 'hall', 0.2)
@sound('cock_cluck', 5, SMALL + 3, fade=0.3)
def _(n, i):
    """Ko, ko, ko: he talks to himself, and one hopes that it is not about oneself."""
    r = seed(n); k_ = 2 + i % 3; p = []; t = 0.0
    for k in range(k_):
        last = k == k_ - 1; d = float(r.uniform(0.11, 0.15)) * (2.2 if last and i % 2 else 1.0); p.append((lev(cluck((n, k), (158, 172, 148, 166, 180)[i] * (1.12 if last else 1.0), d, 1.5 if last and i % 2 else 1.2, 2.1), -22 - (0 if last else 2)), t)); t += d + float(r.uniform(0.06, 0.13))
    return small(mix(*p, (lev(low(n, 0.3, 60), -34), 0)), 0.25)
@sound('cock_step', 4, SMALL + 1, fade=0.2)
def _(n, i): return small(mix((lev(thud(n, 74 + 5 * i, 0.14, 0.7), -23), 0), (lev(crumbs(n, 7, 0.14, 1400, 5200, 0.005), -30), 0.01), (lev(sand(n, 0.22, 0.05, 0.4), -31), 0.03), *[(lev(tick((n, k), 1500, 6500, 0.004), -33), 0.012 * k) for k in range(3)]), 0.2)
@sound('cock_aim', 2, THING - 1, fade=0.2)
def _(n, i):
    """His neck goes back: a rattle in it, that climbs."""
    d = 0.62; x = T(d); g = line(x, (0, 26), (d, 58)); y = cords(line(x, (0, 120), (d, 210)), d, 0.12, 0.5, 0.6, 0.8, n) * (0.35 + 0.65 * (0.5 + 0.5 * np.sin(TAU * np.cumsum(g) / SR)) ** 2); return small(mix((lev(throat(y, [(0, 'u'), (d, 'e')], 1.8) * line(d, (0, 0.2), (d * 0.85, 1), (d, 0)), -22), 0), (lev(breath(n, d, 'in', 700, 1.5), -29), 0)), 0.2)
@sound('cock_peck', 3, CALL - 1, fade=0.3)
def _(n, i): return small(mix((lev(whoosh(n, 0.12, 400, 1800, 0.85, 0.5), -26), 0), (lev(knock(n, 210 + 26 * i, 0.85, 0.16, 'wood', 1.0), -16), 0.09), (lev(burst(n, (260, 0.9, 0.06, 1.0), (1900, 1.0, 0.025, 0.6)), -19), 0.09), (lev(crumbs(n, 14, 0.5, 700, 3600, 0.008), -28), 0.10), (lev(thud(n, 60, 0.2), -23), 0.09)), 0.24)
@sound('cock_choke', 2, CALL + 1, fade=0.4)
def _(n, i):
    """The crow has set out, and does not get out: it goes to and fro in his throat, and swells."""
    c = vast(crow(n, 600, 0.5, 24), 0.6); a = c[:int(SR * 0.42)]; d = 1.05; x = T(d); g = line(x, (0, 230), (0.2, 420), (0.45, 260), (0.7, 470), (d, 170)) * (1 + 0.06 * np.sin(TAU * 19 * x)); m = throat(cords(g, d, 0.2, 0.35, 0.5, 0.9, n), [(0, 'm'), (d * 0.5, 'u'), (d, 'm')], 1.9)
    return small(mix((lev(env_(a, (0, 1), (0.34, 1), (0.41, 0)), -18), 0), (lev(puff(n, 0.25, 240, 0.3, 0.004), -21), 0.36), (lev(hush_(m, 900) * line(d, (0, 0), (0.05, 1), (d * 0.8, 0.9), (d, 0)), -19), 0.40), (lev(leaves(n, 0.9, 0.5), -29), 0.45), (lev(cluck((n, 'g'), 150, 0.2, 0.7, 2.2), -24), 1.40)), 0.2)
@sound('cock_drowse', 1, CALL - 1, fade=1.0)
def _(n, i):
    """It is night again. Oh, well."""
    p = [(lev(cluck((n, k), (178, 160, 142, 120)[k], (0.22, 0.28, 0.38, 0.7)[k], (1.15, 1.05, 0.95, 0.7)[k], 2.2, 0.06), -21 - 1.5 * k), (0, 0.42, 0.95, 1.6)[k]) for k in range(4)]; return room(mix(*p, (lev(breath(n, 1.6, 'out', 330, 1.8), -27), 2.2), (lev(cloth(n, 0.9, 0.95), -30), 0)), 0.25)
@sound('cock_spit', 2, THING, fade=0.3)
def _(n, i): d = 0.26; return small(mix((lev(squawk(n, 0.2, 300, 1.8), -25), 0), (lev(paint_(n, d, ((0, 0), (0.015, 1), (d, 0)), (((0, 900), (d, 2600)), 0.7, 1.0), (260, 0.7, 0.8)), -20), 0.12), (lev(puff(n, 0.2, 300, 0.3, 0.003), -22), 0.13), (lev(cluck((n, 2), 190, 0.12, 1.3, 2.0), -25), 0.42)), 0.22)
@sound('cock_noose', 1, THING + 1, fade=0.5)
def _(n, i): return small(mix((lev(whoosh(n, 0.35, 500, 2400, 0.7, 0.4), -25), 0), (lev(pluck(hz('E3'), 1.0, 0.9, 0.7, n), -20), 0.30), (lev(pluck(hz('B3'), 0.8, 0.9, 0.5, (n, 2)), -25), 0.32), (lev(creak(n, 0.8, 60, 150, ((700, 12), (1600, 13), (3100, 12)), 0.2), -28), 0.36)), 0.3)
@sound('cock_ruffle', 3, SMALL + 2, fade=0.3)
def _(n, i): return small(mix((lev(leaves(n, 0.5 + 0.06 * i, 0.4), -25), 0), (lev(cloth(n, 0.45, 0.7), -27), 0.02), (lev(cluck(n, 185, 0.09, 1.2, 2.0), -32), 0.1)), 0.2)
@sound('cock_hurt', 4, CALL - 2, fade=0.25)
def _(n, i): return small(mix((lev(squawk(n, 0.42 + 0.05 * i, (300, 330, 280, 350)[i], 1.8), -18), 0), (lev(leaves(n, 0.5, 0.4), -30), 0.03), (lev(thud(n, 90, 0.12), -27), 0)), 0.22)
@sound('cock_beaten', 1, CALL + 1, fade=0.4)
def _(n, i):
    """Hic. And again, and it is hot in there; and once more."""
    p = []
    for k in range(3):
        d = 0.24 + 0.05 * k; x = T(d); g = line(x, (0, 150 + 30 * k), (d * 0.6, 420 + 110 * k), (d, 300)); y = throat(cords(g, d, 0.08, 0.35, 0.3, 0.8, (n, k)), [(0, 'u'), (d * 0.5, 'i'), (d, 'i')], 1.8)
        p += [(lev(warm(y, 2.0) * line(d, (0, 0), (d * 0.5, 1), (d, 0)), -18), 0.85 * k), (lev(low((n, k), 0.25, 70), -23), 0.85 * k + 0.1), (lev(bell(hz(('E4', 'A4', 'C#5')[k]), 1.0, 'glass', 0.8, 0.5, name=(n, k)), -29), 0.85 * k + 0.1)]
    return room(mix(*p), 0.25)
@sound('cock_sun', 1, CALL + 2, fade=2.6, q=3)
def _(n, i):
    """It leaves him. What was a crow all night long is a chord, and goes up; and somewhere the box plays the last three notes."""
    d = 5.5; x = T(d); p = [(lev(add(*[np.sin(TAU * np.cumsum(line(x, (0, hz(q) * 0.5), (2.2, hz(q)), (d, hz(q)))) / SR) * (1 + 0.15 * np.sin(TAU * 5 * x)) for q in ('A3', 'C#4', 'E4', 'A4', 'B4')]) * line(d, (0, 0), (0.6, 0.6), (2.4, 1), (d, 0)), -22), 0)]
    choir_ = Page(n, 60, 0.02, 0.01); choir_.play('v', sing('a', 0.7, 1.4, 4, 0.10), 'A3+C#4+E4+A4:5', 0.0, spreadn=0.4); m = choir_.done(dict(v=(-23, 'sky', 0.6)), 6, 3.0)
    run_ = [(lev(bell(hz(q), 1.6, 'celesta', 1.2, 0.6, name=(n, k)), -29), 0.5 + 0.13 * k) for k, q in enumerate(('A4', 'C#5', 'E5', 'A5', 'B5', 'C#6', 'E6', 'A6'))]
    return mix((inside(mix(*p, *run_, (lev(whoosh(n, 2.6, 200, 1800, 0.5, 1.0, 0.3), -29), 0), (lev(bell(hz('A2'), 4.0, 'gong', 3.4, 0.5, name=n), -25), 0)), 'sky', 0.4), 0), (m, 0.2))
@sound('cock_own', 1, CALL - 1, fade=0.4)
def _(n, i):
    """And now, in a voice of his own, for the first time in all his life."""
    return inside(mix((lev(cluck(n, 520, 0.10, 1.3, 0.8), -27), 0), (lev(cluck((n, 2), 560, 0.09, 1.3, 0.8), -27), 0.22), (lev(crow(n, 742, 0.62, 29.0), -18), 0.62)), 'sky', 0.24)
@sound('cock_vane', 1, CALL - 1, fade=0.5)
def _(n, i):
    """The same out of a copper sheet: thin, bent, and rather proud."""
    c = crow(n, 720, 0.70, 27.0); x = np.arange(len(c)) / SR; y = c * (0.6 + 0.4 * np.sign(np.sin(TAU * 172 * x))) + sum(ring(c, f, 22) * a for f, a in ((1240, 0.7), (2130, 0.6), (3370, 0.5))) * 0.5
    return inside(mix((lev(creak(n, 0.3, 90, 170, ((1900, 14), (3300, 15), (5200, 14)), 0.2), -30), 0), (lev(eq(y, ('low', 700, -9)), -19), 0.24)), 'sky', 0.22)
@sound('cock_turn', 3, SMALL, fade=0.3)
def _(n, i): d = 0.7 + 0.1 * i; return small(mix((lev(groan(n, d, (0, 520 + 60 * i), (d * 0.5, 830), (d, 610), body=((1450, 13), (2600, 14), (4100, 13)), rough=0.08, dry=0.6), -27), 0), (lev(tin(n, 700, 0.1, 0.4, 0.3), -36), d * 0.9)), 0.25)

# ------------------------------------------------------------------------------------------------------------------ a pillow in the air

@sound('quiet_throw', 3, SMALL + 1, fade=0.2)
def _(n, i): return small(mix((lev(whoosh(n, 0.34, 220, 620 + 40 * i, 0.5, 0.8), -25), 0), (lev(cloth(n, 0.26, 0.85), -29), 0)), 0.15)
@sound('quiet_catch', 2, SMALL, fade=0.2)
def _(n, i): return small(mix((lev(puff(n, 0.2, 230, 0.2, 0.004), -26), 0), (lev(cloth(n, 0.2, 0.8), -30), 0.01)), 0.15)
@sound('quiet_bursts', 3, THING + 1, fade=0.7)
def _(n, i):
    """A seam gives all at once, and then for a long time nothing but down."""
    return small(mix((lev(tear(n, 0.12, 0.3), -23), 0), (lev(puff(n, 0.42, 170 + 15 * i, 0.35, 0.004), -19), 0.02), (lev(burst(n, (105, 0.8, 0.10, 1.0), (380, 1.0, 0.06, 0.5)), -23), 0.02), (lev(leaves(n, 1.5, 0.1), -35), 0.15), (lev(paint_(n, 1.4, ((0, 0), (0.1, 1), (1.4, 0)), (2600, 0.9, 1.0)), -38), 0.1)), 0.2)

# ------------------------------------------------------------------------------------------------------------------ under the lullaby, while he is there

@sound('quiet_lull_drum', 1, TUNE - 1, **LULL)
def _(n, i):
    """The same page, and one more on it: a great drum on every one, a small one that runs before it, and somebody who strikes the rim. It is a cradle song still; only one marches to it now."""
    p = _page()
    def big(k, v=1.0): return add(thud((n, k % 7), 58, 0.42, 0.5) * 1.0, burst((n, 'skin', k % 5), (118, 0.7, 0.12, 0.8), (420, 0.9, 0.04, 0.25)) * 0.5) * v
    def mid(k, v=1.0): return add(thud((n, 'm', k % 5), 104, 0.2, 0.4), burst((n, 'ms', k % 5), (240, 0.7, 0.07, 0.8), (900, 0.9, 0.03, 0.3)) * 0.6) * v
    def rim(k, v=1.0): return knock((n, 'r', k % 4), 1250, 0.8, 0.02, 'wood', 0.15) * v
    for b in range(BARS // 3):
        at = 1.0 + 3 * b
        p.put('big', big(b), p.sec(at), 1.0); p.put('big', big(b + 3), p.sec(at + 1.5), 0.45)
        for o, v in ((1.0, 0.5), (2.0, 0.62), (2.5, 0.4)): p.put('mid', mid(b + int(o * 2)), p.sec(at + o), v)
        if b % 4 == 3:
            for k in range(6): p.put('mid', mid(b * 7 + k), p.sec(at + 2.0 + k / 6.0), 0.22 + 0.10 * k)
        for k in range(6): p.put('rim', rim(b + k), p.sec(at + 0.5 * k), 0.5 if k % 2 else 0.85)
    return _whole(p.done(dict(big=(-19, 'hall', 0.30), mid=(-24, 'hall', 0.28), rim=(-33, 'wood', 0.3)), BARS + 1, 6.0, 0.0, 0.2))
