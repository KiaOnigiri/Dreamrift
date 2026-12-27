"""Borrowed night: a bottle held up to the sky, and the nail the moon hangs by. The thread is as long as from here to the moon, and sounds like it: the high of a blow comes at once,
the low long after."""
from .foley import *
from .made import *
from .life import L
from .things import shimmer, clink, click, cork
from .dread import plate, low
from .deep2 import wire


def stars(name, notes, db=-30, gap=0.09, t60=1.3): return shimmer(name, notes, db, 2.4, gap, 0.02, t60)


@sound('night_scoop', 2, THING, fade=0.6)
def _(n, i):
    """The air above goes into the bottle, more and more of it, until it is full; then for a moment there are fewer stars."""
    inward = reverse(whoosh(n, 1.15, 300 + 40 * i, 1500, 0.35, 0.5, 0.35)); neck = paint(1.2, lambda t, f: hum(f, 210 * (1 + 0.9 * (t / 1.2) ** 2), 0.05) * (t / 1.2) ** 1.6, (n, 'neck'), 1024)
    return halo(mix((lev(inward, -25), 0), (lev(neck, -28), 0), (clink((n, 'lip'), 2100 + 160 * i, -31, 0.3), 0.03), (cork((n, 'in'), 520), 1.18), (stars((n, 'st'), ('A6', 'E6', 'C6') if i else ('B6', 'F#6', 'D6'), -33), 0.55)), 0.28, 'sky', 1.6)

@sound('night_pour', 2, THING, fade=1.0)
def _(n, i):
    """The cork, and somebody else's night goes past one's ears and settles in the corners. Far off a clock thinks again."""
    return halo(mix((cork(n, 640), 0), (lev(whoosh((n, 'out'), 1.5, 900, 220, 0.22, 0.6, 0.3), -25), 0.05), (lev(low((n, 'l'), 1.3, 62), -28), 0.12), (stars((n, 'st'), ('D6', 'F#6', 'A6', 'D7') if i else ('C6', 'E6', 'G6', 'C7'), -31, 0.13), 0.30),
        (lev(reverse(bell(196.0, 1.3, 'church', 1.1, 0.35, name=(n, 'clock'))), -33), 0.9)), 0.35, 'sky', 2.2)

@sound('nail_blow', 3, CALL, fade=2.2)
def _(n, i):
    """Iron on iron, the ground under it, and then, when one has stopped listening, the answer from very high up."""
    f = (392.0, 415.3, 370.0)[i]
    return inside(mix((lev(bell(f, 2.6, 'anvil', 1.5, 0.9, name=(n, 'nail')), -17), 0), (lev(burst(n, (190, 0.8, 0.10, 1.0), (900, 1.0, 0.03, 0.6), (4200, 1.0, 0.012, 0.4)), -18), 0), (lev(low((n, 'g'), 0.5, 54), -20), 0.004), (lev(crumbs(n, 9, 0.35, 700, 3600), -32), 0.05),
        (lev(wire((n, 'far'), 98 + 6 * i, 2.6, 0.7, 1.4), -28), 0.42), (lev(bell(f * 1.5, 3.0, 'bowl', 2.4, 0.4, name=(n, 'moon')), -30), 0.75)), 'sky', 0.45, 2.6)

@sound('nail_dull', 2, THING)
def _(n, i): return inside(mix((lev(plate(n, 300 + 40 * i, 0.6, 0.05), -23), 0), (lev(burst(n, (240, 0.8, 0.06, 1.0), (1300, 1.0, 0.02, 0.4)), -23), 0), (lev(crumbs(n, 6, 0.25, 800, 3000), -33), 0.05)), 'close', 0.14)

@sound('nail_holds', 1, BIG + 1, fade=2.4)
def _(n, i):
    """The thread runs out upwards, thinner and thinner, and there it catches. The whole sky gives a little, and stops."""
    d = 1.9; run = paint(d, lambda t, f: hum(f, 180 * 2 ** (4.6 * (t / d) ** 1.25), 0.045) * np.interp(t, [0, 0.05, 1.5, d], [0, 1, 0.55, 0.12]) + 0.5 * hum(f, 360 * 2 ** (4.4 * (t / d) ** 1.25), 0.05) * np.interp(t, [0, 0.05, 1.2, d], [0, 0.8, 0.3, 0.02]), (n, 'run'), 1024)
    caught = mix((lev(wire((n, 'c'), 73.4, 4.4, 1.0, 1.8), -19), 0), (lev(bell(146.8, 5.0, 'gong', 3.6, 0.45, 0.002, 0.02, name=(n, 'sky')), -21), 0.02), (lev(low((n, 'deep'), 2.2, 41), -19), 0.0), (lev(bell(587.3, 4.0, 'bowl', 3.2, 0.5, 0.0012, 0.03, name=(n, 'moon')), -27), 0.25), (stars((n, 'fall'), ('A6', 'D6', 'F#6', 'A5', 'D5'), -33, 0.16), 0.5))
    return inside(mix((lev(run, -22), 0), (caught, d - 0.05)), 'sky', 0.5, 3.0)

@sound('nail_hum', 3, SMALL - 4, fade=1.2)
def _(n, i):
    """The thread while it holds: a string bowed by nobody. It swells and goes down again, and now and then a higher part of it takes over."""
    d = 5.2; f0 = (73.4, 73.4, 82.4)[i]; r = seed((n, 'parts')); x = T(d); out = np.zeros(len(x))
    for k in (1, 2, 3, 4, 6, 8):
        out += np.sin(TAU * f0 * k * x * (1 + 0.0004 * k) + float(r.uniform(0, 6))) * (0.9 / k ** 0.9) * (0.35 + 0.65 * np.sin(math.pi * np.clip((x / d) * float(r.uniform(0.85, 1.2)) + float(r.uniform(-0.12, 0.12)), 0, 1)) ** 2) * (1 + 0.25 * np.sin(TAU * float(r.uniform(2.0, 4.6)) * x))
    return inside(add(lev(shaped(out, 1.4, 1.9), -30), lev(shaped(noise(d, (n, 'air'), 900, 4200), 1.8, 2.2), -44)), 'sky', 0.35, 1.8)

@sound('nail_creak', 4, WORK + 3, fade=0.5)
def _(n, i):
    """It gives: iron drawn through earth against its will, and the thread over it a hair slacker."""
    return inside(mix((lev(creak(n, 0.62, 30 + 5 * i, 62 + 4 * i, ((210, 9), (540, 11), (1240, 12), (2600, 10)), 0.35), -22), 0), (lev(crumbs((n, 'earth'), 10, 0.5, 400, 2400), -31), 0.08), (lev(faster(wire((n, 'slack'), 110 - 7 * i, 1.3, 0.35, 0.8), line(1.3, (0, 1.0), (1.3, 0.86))), -27), 0.30)), 'sky', 0.25, 1.2)

@sound('nail_torn', 1, BIG + 2, fade=2.0)
def _(n, i):
    """The nail comes out; the thread, let go of, flies up; and all that was held back goes by at once."""
    d = 3.4; up = paint(0.7, lambda t, f: hum(f, 240 * 2 ** (5.0 * t / 0.7), 0.06) * np.exp(-t * 4.5), (n, 'up'), 512)
    rush = paint(d, lambda t, f: (hum(f, 1500 * 2 ** (-3.4 * t / d), 0.5) + 0.8 * hum(f, 420 * 2 ** (-2.6 * t / d), 0.45)) * np.sin(math.pi * np.clip(t / d, 0, 1)) ** 1.4, (n, 'rush'), 1024)
    ticks = mix(*[(click((n, k), 1700 + 90 * (k % 3), -29 + 4 * math.sin(math.pi * k / 26)), 0.35 + 2.6 * (k / 26) ** 0.8) for k in range(26)])
    return inside(mix((lev(burst(n, (170, 0.8, 0.12, 1.0), (760, 0.9, 0.05, 0.8)), -17), 0), (lev(bell(466.2, 1.8, 'anvil', 0.9, 1.0, name=(n, 'off')), -21), 0.02), (lev(up, -19), 0.03), (lev(wire((n, 's'), 146.8, 1.4, 1.0, 0.5), -21), 0.03), (lev(rush, -20), 0.30), (ticks, 0.0), (lev(low((n, 'end'), 1.4, 46), -21), 0.30 + d * 0.86)), 'sky', 0.45, 2.4)

@sound('nail_worn', 1, CALL, fade=2.6)
def _(n, i):
    """The thread has worn through, high up. It comes down for a long time and weighs nothing; and the moon goes on."""
    return halo(mix((clink((n, 'gives'), 2960, -27, 0.8), 0), (lev(wire((n, 'w'), 110.0, 2.4, 0.3, 1.0), -27), 0.02), *[(lev(bell(hz(q), 2.6, 'celesta', 2.0, 0.6, name=(n, k)), -27 - 0.5 * k), 0.35 + 0.17 * k + 0.012 * k * k) for k, q in enumerate(('A6', 'F#6', 'E6', 'D6', 'B5', 'A5', 'F#5', 'E5', 'D5'))],
        (lev(breath((n, 'b'), 2.0, 'out', 520), -33), 1.6), (lev(bell(146.8, 4.2, 'bowl', 3.4, 0.35, 0.001, 0.05, name=(n, 'm')), -26), 2.1)), 0.4, 'sky', 2.8)

@sound('nail_tug', 2, CALL, fade=2.2)
def _(n, i):
    """Somebody takes the thread by its other end, up there, and pulls: once to try it, and once in earnest. It has a long way to come down, and is not small when it is here."""
    f = (73.4, 69.3)[i]
    tug = lambda k, much: faster(wire((n, 'tug', k), f, 2.6, 0.95, 1.2), line(2.6, (0, 1.0), (0.20, 1 + much), (0.75, 1 + much * 0.3), (2.6, 1.0)))
    return inside(mix((lev(whoosh((n, 'down'), 0.95, 1900, 420, 0.7, 0.6, 0.25), -34), 0.0), (lev(tug(0, 0.05), -26), 0.35), (lev(tug(1, 0.12), -20), 1.25), (lev(low((n, 'd'), 1.2, 44), -22), 1.27),
        (lev(creak(n, 0.5, 34, 60, ((210, 9), (540, 11), (1240, 12), (2600, 10)), 0.3), -28), 1.36), (lev(crumbs((n, 'earth'), 6, 0.4, 400, 2200), -34), 1.45)), 'sky', 0.5, 2.8)

@sound('guard_home', 1, THING, fade=0.8)
def _(n, i):
    """It has come by itself in the night: four small steps over the floor, and it is set down; and a grain of light that came along with it rolls away."""
    from .life import foot, dust
    steps = [(lev(foot((n, k), (150, 0.8, 0.07, 1.0), (820, 0.8, 0.04, 0.4), (3000, 0.9, 0.015, 0.12)), -30 + 1.6 * k), 0.17 * k + 0.012 * (k % 2)) for k in range(4)]
    return inside(mix(*steps, (lev(knock((n, 'set'), 260, 0.35, 0.12, 'wood', 0.8), -24), 0.78), (lev(dust((n, 'd'), L('E6', 'B6', 'G6'), 1.1, 0.12, 0.6, 'celesta', 0.11), -33), 0.86)), 'room', 0.22, 1.0)

@sound('nail_false', 2, THING, fade=1.4)
def _(n, i):
    """A nail made of nothing but looking-glass: it goes to pieces, and for a moment the pieces have a voice of their own, a little late."""
    r = seed((n, 'bits')); bits = [(clink((n, k), 1500 + 260 * k + float(r.uniform(-60, 60)), -27 - 1.3 * k, 0.35), 0.02 + 0.055 * k + 0.03 * float(r.uniform())) for k in range(9)]
    crack = mix((lev(burst((n, 'c'), (900, 1.0, 0.03, 0.7), (4200, 1.1, 0.02, 0.8)), -20), 0), (lev(plate((n, 'pl'), 1240 + 90 * i, 0.5, 0.06), -25), 0.004), *bits)
    return halo(mix((crack, 0), (lev(crack, -34), 0.31)), 0.28, 'glass', 1.4)

@sound('nail_again', 1, BIG, fade=1.6)
def _(n, i):
    """The nail comes out, and thinks better of it: everything of the last moments is heard backwards, a spring is wound, and it is home with one blow."""
    torn = mix((lev(burst((n, 'o'), (170, 0.8, 0.12, 1.0), (760, 0.9, 0.05, 0.8)), -20), 0), (lev(bell(466.2, 1.6, 'anvil', 0.9, 1.0, name=(n, 'off')), -22), 0.02), (lev(whoosh((n, 'w'), 1.3, 420, 2400, 0.2, 0.6, 0.35), -24), 0.05))
    wound = mix(*[(click((n, 'z', k), 1300 + 70 * k, -30 + 0.5 * k), 1.35 * (1 - (1 - k / 15) ** 1.7)) for k in range(16)])
    home = mix((lev(bell(392.0, 2.4, 'anvil', 1.4, 0.9, name=(n, 'in')), -17), 0), (lev(burst((n, 'b'), (190, 0.8, 0.10, 1.0), (900, 1.0, 0.03, 0.6)), -17), 0), (lev(low((n, 'g'), 0.6, 54), -20), 0.0), (lev(wire((n, 's'), 98.0, 2.6, 0.6, 1.2), -26), 0.05))
    return inside(mix((torn, 0), (reverse(torn), 0.50), (wound, 0.55), (home, 1.98)), 'sky', 0.38, 2.2)

@sound('nail_crow', 1, CALL + 2, fade=2.6)
def _(n, i):
    """It has all but come out, and crows: iron, from under the ground, with the whole length of the shaft for a throat; and the sky has to hear it. Whoever is not of the day lets go."""
    from .waking import crow
    c = crow(n, 588, 0.98, 22.0); iron = sum(ring(c, f, 26) * a for f, a in ((392, 0.8), (930, 0.7), (1760, 0.5), (2790, 0.35)))
    return inside(mix((lev(creak((n, 'c'), 0.4, 60, 120, ((620, 12), (1480, 13), (3100, 13)), 0.25), -29), 0), (lev(bell(294.0, 2.6, 'anvil', 1.4, 0.8, name=(n, 'b')), -25), 0.22), (lev(c, -17), 0.24), (lev(iron, -22), 0.25), (lev(wire((n, 's'), 98.0, 2.8, 0.5, 1.2), -28), 0.3),
        (lev(whoosh((n, 'w'), 1.7, 900, 240, 0.2, 0.7, 0.3), -28), 1.05)), 'sky', 0.42, 2.8)

@sound('sleepless_shrinks', 2, THING, fade=0.5)
def _(n, i):
    """All of it goes together at once, cloth and bones, with the sound a rubber toy makes when it is let go."""
    d = 0.34; squeak = paint(d, lambda t, f: hum(f, 420 * 2 ** (1.5 * (t / d) ** 0.7), 0.06) * np.sin(math.pi * np.clip(t / d, 0, 1)) ** 0.8 + 0.5 * hum(f, 840 * 2 ** (1.5 * (t / d) ** 0.7), 0.07) * np.sin(math.pi * np.clip(t / d, 0, 1)), (n, 'sq'), 256)
    return inside(mix((lev(cloth((n, 'c'), 0.3, 0.7), -28), 0), (lev(squeak, -25), 0.02), (lev(knock((n, 'k'), 900 + 80 * i, 0.4, 0.04, 'wood', 0.1), -29), 0.33)), 'close', 0.25)

@sound('sleepless_seeps', 3, THING - 1, fade=0.6)
def _(n, i):
    """Heavy cloth goes into something that has no hole in it: it is heard to thin out, the high of it first, and what comes out on the other side is only low."""
    d = 0.9; mist = paint(d, lambda t, f: hum(f, 1500 * 2 ** (-2.6 * (t / d) ** 0.6), 0.8) * np.sin(math.pi * np.clip(t / d, 0, 1)) ** 1.4 + 0.6 * hum(f, 190, 0.7) * np.clip(t / d, 0, 1) * np.clip((d - t) / 0.3, 0, 1), (n, 'mist'), 512)
    return inside(mix((lev(cloth((n, 'c'), 0.5, 0.9), -27), 0), (lev(mist, -25), 0.05), (lev(low((n, 'g'), 0.5, 62 + 5 * i), -28), 0.30)), 'close', 0.3)
