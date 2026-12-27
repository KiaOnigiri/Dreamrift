"""Things that need a quiet night, and whoever comes for them: the Chill, whose teeth never stand still; the moth at table; the snail with its cottage; an egg with somebody in it; a candle; and the chick that crows as well as it can."""
from .foley import *
from .speech import *
from .made import *
from .bed import small, groan, spring, tin, ratchet, kid, whine, woolly, fluff
from .life import wings, dust, heart, L
from .music import Page, box, cel
from .quiet import low, hush_, env_

# ---------------------------------------------------------------- the Chill
@sound('quiet_teeth', 4, VOICE - 5, fade=0.3)
def _(n, i):
    """Box on box, twelve to the second, with a gasp at the end of it: nobody can do that on purpose for long."""
    r = seed(n); t = 0.0; p = []
    for k in range(9 + 3 * (i % 3)):
        p.append((lev(knock((n, k), 1650 + 140 * (k % 3) + 60 * i, 0.9, 0.014, 'wood', 0.12), -24 - 0.35 * k + 1.5 * (k % 4 == 0)), t)); t += float(r.uniform(0.060, 0.085)) * (1.0 + 0.03 * k)
    return small(mix(*p, (lev(breath(n, 0.5, 'in', 1500, 0.8), -36), t * 0.6)), 0.25)
@sound('quiet_shivers', 3, VOICE - 4, fade=0.35)
def _(n, i):
    """A breath drawn in through the teeth, and let go in pieces."""
    d = 1.3; x = T(d); return small(mix((lev(breath(n, 0.6, 'in', 1900, 0.9), -31), 0), (lev(breath(n, d, 'out', 620, 1.2) * (0.35 + 0.65 * np.abs(np.sin(TAU * 5.6 * x))), -27), 0.55), (lev(kid(n, 1, 'small', 1.5, 1.9, 0.6, ('hˈuːuː.', 'bˈɹɹʌ.', 'hˈʌːʌ.')[i]) , -29), 0.55)), 0.28)
@sound('quiet_icy_step', 4, STEP, fade=0.3)
def _(n, i): return small(mix((lev(sand(n, 0.16, 0.05, 0.9), -30), 0), (lev(crumbs(n, 5, 0.12, 3200, 8000, 0.004), -34), 0.01), (lev(thud(n, 110, 0.07), -34), 0)), 0.22)
@sound('quiet_chill_hurt', 3, THING, fade=0.35)
def _(n, i): return small(mix((lev(knock(n, 2300 + 180 * i, 1.0, 0.04, 'glass', 0.2), -24), 0), (lev(crumbs(n, 9, 0.3, 2600, 8000, 0.006), -28), 0.02), (lev(kid(n, 1, 'small', 1.5, 0.8, 0.3, ('ˈuːh!', 'ˈʌh!', 'ˈoʊh!')[i]), -26), 0.01)), 0.28)
@sound('quiet_shatters', 2, HURT, fade=0.6)
def _(n, i):
    """A sheet of ice let fall on stone, and the last pieces that spin."""
    r = seed(n); return small(mix((lev(burst(n, (240, 0.8, 0.10, 0.7), (2600, 0.9, 0.06, 1.0)), -21), 0), (lev(scatter((n, 'g'), 26, 0.9, lambda q: bell(float(seed((q, 'f')).uniform(2200, 6400)), 0.3, 'glass', 0.14, 0.8, name=q), 0.0, 1.8), -23), 0.01), (lev(crumbs(n, 26, 0.7, 2800, 9000, 0.006), -28), 0.02),
        (lev(breath(n, 0.9, 'out', 700, 1.2), -31), 0.12)), 0.35)
@sound('quiet_sighs', 2, VOICE - 3, fade=0.5)
def _(n, i): return small(mix((lev(breath(n, 0.7, 'in', 640, 1.1), -31), 0), (lev(kid(n, 1, 'sleepy', 1.45, 2.4, 0.4, ('ˈɑːhʌː.', 'mˈɑːʌ.')[i]), -25), 0.65), (lev(breath(n, 1.4, 'out', 460, 1.2), -30), 0.7)), 0.3)
@sound('quiet_thaws', 1, SMALL + 3, fade=1.0)
def _(n, i): return halo(mix((lev(dust(n, L('E5', 'A5', 'C6', 'E6', 'A6'), 2.0, 0.4, 1.0, 'celesta', 0.13), -25), 0), (lev(scatter((n, 'd'), 6, 1.1, lambda q: drop(q, float(seed((q, 'f')).uniform(700, 1500)), 0.06, 0.4), 0.05, 1.0), -31), 0.1), (lev(puff(n, 1.0, 420, 0.5, 0.3), -33), 0)), 0.35, 'dream', 1.4)

# ---------------------------------------------------------------- the moth
@sound('quiet_flutters', 4, SMALL + 1, fade=0.35)
def _(n, i): return small(mix((lev(wings(n, 0.75 + 0.1 * i, 15 + 1.5 * i, 900, 0.7), -26), 0), (lev(paper(n, 0.6, 0.15), -37), 0.05)), 0.25)
@sound('quiet_munches', 5, SMALL + 2, fade=0.25)
def _(n, i):
    """Crisp, wet, and with a good appetite."""
    return small(mix((lev(leaves(n, 0.16, 0.2), -25), 0), (lev(crumbs(n, 7, 0.14, 900 + 90 * i, 3200, 0.007), -27), 0.01), (lev(squelch(n, 0.14, 520 + 40 * i), -31), 0.05), *([(lev(leaves((n, 2), 0.12, 0.3), -29), 0.17), (lev(crumbs((n, 2), 5, 0.1, 1100, 3600, 0.006), -31), 0.18)] if i % 2 else [])), 0.2)
@sound('quiet_moth_hurt', 3, THING, fade=0.35)
def _(n, i): return small(mix((lev(woolly(whine(n, 0.26, (0, 620 + 40 * i), (0.06, 780), (0.26, 430)), 2400), -24), 0), (lev(wings(n, 0.3, 30, 1300, 0.6), -27), 0.02), (lev(fluff(n, 0.16, 260), -28), 0)), 0.28)
@sound('quiet_moth_dust', 2, THING, fade=0.5)
def _(n, i): return small(mix((lev(puff(n, 0.45, 420, 0.7), -23), 0), (lev(sand(n, 0.8, 0.03, 0.9), -30), 0.02), (lev(wings(n, 0.6, 16, 900, 0.8, 3.0), -30), 0.02), (lev(woolly(whine(n, 0.5, (0, 520), (0.5, 210)), 1800), -29), 0)), 0.3)

# ---------------------------------------------------------------- the snail
@sound('quiet_slides', 4, SMALL - 1, fade=0.4)
def _(n, i): d = 0.9 + 0.1 * i; return small(mix((lev(squelch(n, d, 240 + 20 * i) * line(d, (0, 0.2), (d * 0.4, 1), (d, 0.1)), -29), 0), (lev(bubbles(n, d, 11, 300, 900), -34), 0.05), (lev(creak(n, 0.5, 34, 48, ((420, 9), (1100, 10))), -38), 0.25)), 0.2)
@sound('quiet_snail_hides', 3, THING, fade=0.4)
def _(n, i):
    """In, and the door to, and the shutters: one, two."""
    return small(mix((lev(squelch(n, 0.24, 420 + 40 * i), -25), 0), (lev(drop(n, 340, 0.10, -0.5), -27), 0.10), (lev(knock(n, 360 + 20 * i, 0.7, 0.07, 'wood', 0.7), -22), 0.20), (lev(knock((n, 2), 760, 0.8, 0.035, 'wood', 0.3), -26), 0.34), (lev(knock((n, 3), 820, 0.8, 0.035, 'wood', 0.3), -27), 0.44)), 0.28)
@sound('quiet_snail_knock', 3, THING, fade=0.35)
def _(n, i): return small(mix((lev(knock(n, 250 + 26 * i, 0.7, 0.10, 'wood', 1.0), -21), 0), (lev(tin(n, 1500, 0.05, 0.4, 0.1), -32), 0.01), (lev(scatter((n, 'c'), 4, 0.25, lambda q: knock(q, float(seed((q, 'f')).uniform(900, 1600)), 0.8, 0.02, 'wood', 0.2), 0.03, 1.0), -29), 0.03)), 0.3)
@sound('quiet_snail_plop', 2, THING, fade=0.35)
def _(n, i): return small(mix((lev(squelch(n, 0.32, 300 + 50 * i), -23), 0), (lev(drop(n, 520 + 60 * i, 0.09, 1.1), -24), 0.24), (lev(knock(n, 380, 0.4, 0.05, 'wood', 0.6), -30), 0.28)), 0.25)
@sound('quiet_snail_hurt', 3, THING, fade=0.35)
def _(n, i): return small(mix((lev(woolly(whine(n, 0.42, (0, 240 + 20 * i), (0.12, 300), (0.42, 170)), 1300), -23), 0), (lev(squelch(n, 0.26, 330), -27), 0)), 0.28)
@sound('quiet_snail_falls_in', 2, HURT, fade=0.6)
def _(n, i):
    """A small house comes down: the chimney first, then tiles, one after another, and a shutter that swings."""
    r = seed(n); return small(mix((lev(burst(n, (170, 0.8, 0.14, 1.0), (620, 0.9, 0.07, 0.6)), -21), 0), (lev(scatter((n, 't'), 17, 0.85, lambda q: knock(q, float(seed((q, 'f')).uniform(520, 1500)), 0.85, 0.045, 'wood', 0.4), 0.0, 1.5), -23), 0.02), (lev(squelch(n, 0.5, 240), -27), 0.05),
        (lev(creak(n, 0.5, 60, 92, ((760, 11), (1700, 12))), -34), 0.7), (lev(sand(n, 0.9, 0.1, 0.4), -33), 0.05)), 0.32)

# ---------------------------------------------------------------- the egg, and who is in it
def peep(name, f=2900.0, d=0.09, bend=0.35, k=0):
    """One peep of a very small bird: up, and over."""
    x = T(d); g = f * (1 + bend * np.sin(np.pi * np.minimum(1.0, x / d)) * (0.6 if k % 2 else 1.0)); y = np.sin(TAU * np.cumsum(g) / SR) + 0.22 * np.sin(TAU * np.cumsum(g * 2.01) / SR)
    return y * np.sin(np.pi * np.minimum(1.0, x / d)) ** 0.7
def shell(x): return lp(eq(x, ('peak', 1500, 4, 1.2)), 2300, 2)                                  # heard through it
@sound('quiet_egg_peeps', 3, SMALL, fade=0.35)
def _(n, i): r = seed(n); return small(mix(*[(lev(shell(peep((n, k), 2500 + 160 * i + float(r.uniform(-120, 120)), 0.10, 0.3, k)), -26 - k), 0.17 * k + float(r.uniform(0, 0.03))) for k in range(2 + i % 2)]), 0.2)
@sound('quiet_egg_taps', 4, SMALL, fade=0.3)
def _(n, i): r = seed(n); t = np.cumsum(np.r_[0.0, r.uniform(0.09, 0.2, 2 + i % 3)]); return small(mix(*[(lev(knock((n, k), 1250 + 60 * i, 0.8, 0.02, 'wood', 0.3), -26 - 1.0 * (k % 2)), float(q)) for k, q in enumerate(t)]), 0.25)
@sound('quiet_egg_cracks', 3, THING, fade=0.35)
def _(n, i): return small(mix((lev(knock(n, 1500 + 90 * i, 1.0, 0.03, 'wood', 0.4), -22), 0), (lev(crumbs(n, 8, 0.22, 2200, 7000, 0.004), -26), 0.01), (lev(shell(peep(n, 3000, 0.16, 0.5)), -27), 0.08)), 0.25)
@sound('quiet_egg_beats', 1, SMALL - 2, fade=0.4)
def _(n, i): return small(lev(lp(heart(n, 0, 74, 0.16), 420, 1), -24), 0.15)
@sound('quiet_hatches', 1, THING + 1, fade=0.8)
def _(n, i):
    """Tap, tap, a crack that runs round, half a shell on the floor; and somebody says that they are there."""
    p = [(lev(knock((n, k), 1300, 0.9, 0.02, 'wood', 0.3), -24), t) for k, t in enumerate((0.0, 0.16, 0.42))] + [(lev(crumbs(n, 22, 0.5, 2000, 7000, 0.004), -23), 0.60), (lev(knock((n, 9), 900, 1.0, 0.05, 'wood', 0.6), -20), 0.74), (lev(scatter((n, 's'), 7, 0.4, lambda q: knock(q, float(seed((q, 'f')).uniform(1400, 2600)), 0.8, 0.02, 'wood', 0.1), 0.0, 1.0), -27), 0.82)]
    return halo(mix(*p, *[(lev(peep((n, 'p', k), 2900 + 200 * k, 0.12, 0.45, k), -22), 1.25 + 0.19 * k) for k in range(3)], (lev(dust(n, L('B5', 'E6', 'G#6', 'B6'), 1.6, 0.4, 0.8, gap=0.10), -27), 1.2)), 0.25, 'dream', 1.2)
@sound('quiet_chick_peeps', 5, SMALL + 1, fade=0.3)
def _(n, i): r = seed(n); return small(mix(*[(lev(peep((n, k), 2850 + 130 * (i % 3) + float(r.uniform(-160, 160)), 0.085, 0.38, k), -24 - 1.2 * k), 0.15 * k + float(r.uniform(0, 0.04))) for k in range(1 + (i + 1) % 3)]), 0.22)
@sound('quiet_chick_happy', 3, SMALL + 1, fade=0.35)
def _(n, i):
    """A trill, soft and long, as they do under a wing."""
    d = 0.62 + 0.08 * i; x = T(d); f = line(x, (0, 2300 + 90 * i), (d * 0.4, 2750), (d, 2200)) * (1 + 0.05 * np.sin(TAU * 27 * x)); return small(lev(np.sin(TAU * np.cumsum(f) / SR) * (0.55 + 0.45 * np.sin(TAU * 27 * x + 0.6)) * line(x, (0, 0), (0.05, 1), (d * 0.7, 0.8), (d, 0)), -25), 0.25)
@sound('quiet_chick_warns', 3, CALL - 2, fade=0.3)
def _(n, i): return small(mix(*[(lev(peep((n, k), 3500 + 120 * i, 0.055, -0.22, k), -20), 0.085 * k) for k in range(5 + i % 2)]), 0.28)
@sound('quiet_chick_hurt', 2, SMALL + 3, fade=0.3)
def _(n, i): return small(mix((lev(peep(n, 3300 + 200 * i, 0.20, 0.5), -21), 0), (lev(wings(n, 0.24, 34, 2400, 0.6), -29), 0.03)), 0.25)
@sound('quiet_chick_crows', 2, CALL, fade=0.5)
def _(n, i):
    """He knows how it goes, he has it from his father. The third note is a good deal too high, and there it breaks."""
    p = []; t = 0.0
    for k, (a, b, d) in enumerate(((1150, 1300, 0.13), (1300, 1500, 0.14), (1500, 2350 + 90 * i, 0.46), (2350, 1250, 0.34))):
        x = T(d); f = line(x, (0, a), (d * 0.35, b), (d, b * (0.93 if k == 2 else 0.8))) * (1 + 0.02 * np.sin(TAU * 13 * x) + (0.05 * np.sin(TAU * 41 * x) if k == 2 else 0)); y = np.tanh(1.6 * (np.sin(TAU * np.cumsum(f) / SR) + 0.35 * np.sin(TAU * np.cumsum(f * 2) / SR) + 0.15 * np.sin(TAU * np.cumsum(f * 3) / SR)))
        p.append((lev(y * line(x, (0, 0), (0.02, 1), (d * 0.75, 0.85), (d, 0)), -19), t)); t += d + 0.035
    return inside(mix(*p, (lev(breath(n, 0.3, 'out', 2100, 0.5), -36), t)), 'sky', 0.3)

# ---------------------------------------------------------------- a candle; and a bed of plants in the morning
@sound('quiet_sputters', 4, SMALL, fade=0.3)
def _(n, i): return small(mix((lev(fire(n, 0.7, 26, 0.15, 0.3) * line(0.7, (0, 1), (0.7, 0)), -27), 0), (lev(whoosh(n, 0.28, 500, 240, 0.2, 0.8), -31), 0)), 0.22)
@sound('quiet_hisses', 3, SMALL + 2, fade=0.3)
def _(n, i): d = 0.5 + 0.07 * i; return small(mix((lev(paint(d, lambda t, f: hum(f, 5200 - 2300 * t / d, 0.8) * np.interp(t, [0, 0.015, d * 0.4, d], [0, 1, 0.35, 0]), n, 512), -24), 0), (lev(drop(n, 700, 0.05, -0.4), -30), 0)), 0.22)
@sound('quiet_trims', 2, SMALL + 1, fade=0.35)
def _(n, i): return small(mix((lev(tin(n, 2300, 0.05, 0.5, 0.0), -27), 0), (lev(tin((n, 2), 2700, 0.06, 0.6, 0.0), -25), 0.17), (lev(fire(n, 0.4, 20, 0.1, 0.4), -31), 0.2), (lev(crumbs(n, 3, 0.1, 1500, 4000, 0.004), -36), 0.3)), 0.22)
@sound('quiet_steadies', 1, SMALL + 3, fade=1.0)
def _(n, i): return halo(mix((lev(puff(n, 0.6, 520, 0.5, 0.2), -29), 0), *[(lev(bell(hz(q), 2.4, 'crystal', 1.9, 0.6, name=(n, q)), -25 - k), 0.12 + 0.2 * k) for k, q in enumerate(('E5', 'B5', 'E6'))]), 0.35, 'dream', 1.6)
@sound('quiet_grows', 1, SMALL + 3, fade=0.9)
def _(n, i):
    """All of them at once, with creaks and pops, like corn on a warm night."""
    r = seed(n); return small(mix((lev(leaves(n, 1.6, 0.25), -28), 0), *[(lev(drop((n, k), float(r.uniform(300, 900)), 0.07, 0.8), -25), float(r.uniform(0.05, 1.4))) for k in range(13)], *[(lev(creak((n, 'c', k), 0.3, 90 + 20 * k, 150 + 30 * k, ((900, 11), (2100, 12))), -33), 0.25 * k) for k in range(5)],
        (lev(dust(n, L('G5', 'B5', 'D6', 'G6'), 1.8, 0.4, 0.8, 'kalimba', 0.16), -29), 0.5)), 0.28)
