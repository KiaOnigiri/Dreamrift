"""The sounds of the quiet hour: the clock that strikes in the sky, somebody who sleeps and is not to wake, those who come for them, a pillow; and the lullaby in six voices, all of them played at once,
of which one hears as many as the sleep is deep."""
from .foley import *
from .speech import *
from .made import *
from .bed import kid, room, small, paint_, groan, spring, tin
from .life import dust, heart
from .things import shimmer, click, clink
from .dreams import notes, chord, out_of
from .air import S, both, gale, bed_ as still, strewn, spread
from .music import Page, T1, T2, T3, TUNE_, box, cel, hrp, bow, sing, bwl, gls, flt
from .waking import crow

def low(name, t60=0.9, f=48, g=0.6): return thud((name, 'low'), f, t60, 0.8) * g
def hush_(x, f=1400): return lp(x, f, 1)
def env_(x, *at):
    """x under a line through these points; the last of them holds to its end."""
    return x * np.interp(np.arange(x.shape[-1]) / SR, *zip(*at))

# ------------------------------------------------------------------------------------------------------------------ the clock

@sound('quiet_stroke', 3, CALL - 1, fade=1.6, q=2)
def _(n, i):
    """A great old clock, a long way up: the hammer is lifted, falls, and the whole night hums after it."""
    f = hz('E3'); r = seed(n); b = bell(f * (1 + 0.0006 * i), 5.2, 'church', 5.0, 0.62, 0.0016, 0.006, (n, 'b')); under = bell(f / 2, 5.0, 'gong', 3.8, 0.35, 0.002, 0.02, (n, 'g'))
    return inside(mix((lev(add(creak(n, 0.16, 90, 130, ((310, 9), (720, 8), (1500, 7))), tick(n, 700, 3000, 0.004) * 0.6), -38), 0.0), (lev(b, -19), 0.17), (lev(under, -27), 0.17), (lev(burst(n, (180, 0.9, 0.08, 1.0), (900, 1.0, 0.03, 0.35)), -28), 0.165)), 'sky', 0.34)

# ------------------------------------------------------------------------------------------------------------------ whoever sleeps

def yawn(name, f=118, size=1.12, d=1.9):
    """The mouth goes wide open, and shuts again over nothing in particular."""
    x = T(d); g = line(x, (0, f * 1.05), (d * 0.30, f * 1.42), (d * 0.62, f * 1.05), (d, f * 0.62)); y = throat(cords(g, d, 0.012, 0.35, 0, 0.3, name), [(0, 'u'), (d * 0.25, 'a'), (d * 0.6, 'o'), (d * 0.85, 'u'), (d, 'm')], size)
    return y * line(d, (0, 0), (0.25, 0.35), (d * 0.42, 1.0), (d * 0.75, 0.45), (d, 0))
@sound('quiet_nods_off', 2, THING - 1, fade=0.6)
def _(n, i):
    """One's own head grows heavy: a breath that turns into a yawn, the chair gives a little, the chin sinks into the collar."""
    return small(mix((lev(breath(n, 0.95, 'in', 620, 1.1), -31), 0), (lev(hush_(yawn(n, (112, 104)[i]), 2200), -25), 0.62), (lev(breath((n, 2), 1.5, 'out', 460, 1.2), -31), 1.35), (lev(creak(n, 0.5, 34, 52), -35), 1.9), (lev(cloth(n, 0.6, 0.9), -34), 2.05)), 0.2)
@sound('quiet_breath', 5, TINY + 1, fade=0.3)
def _(n, i): d = 1.12 + 0.07 * i; return small(mix((lev(breath(n, d, 'in', 610 + 24 * i, 1.05), -29), 0), (lev(paint_(n, d, ((0, 0), (d * 0.7, 1), (d, 0)), (1750, 0.4, 1.0)), -43), 0)), 0.16)
@sound('quiet_breath_out', 5, TINY + 1, fade=0.4)
def _(n, i): d = 1.38 + 0.08 * i; return small(mix((lev(breath(n, d, 'out', 470 + 18 * i, 1.12), -29), 0), *([(lev(hush_(throat(cords(line(d, (0, 104), (d, 82)), d, 0.03, 0.5, 0, 0.2, n), [(0, 'm'), (d, 'm')], 1.1), 700) * line(d, (0, 0), (0.12, 1), (d * 0.5, 0.3), (d, 0)), -40), 0.05)] if i in (1, 4) else [])), 0.16)
@sound('quiet_snore', 4, SMALL + 1, fade=0.2)
def _(n, i):
    """In: the whole forge of him rattles."""
    d = 1.25 + 0.08 * i; x = T(d); f = line(x, (0, 38), (d * 0.7, 47 + 2 * i), (d, 40)); fl = cords(f, d, 0.10, 0.25, 0.45, 0.9, n) + noise(d, (n, 'air'), 200, 3800, 0.3) * 0.7 * (0.3 + 0.7 * (0.5 + 0.5 * np.sin(TAU * np.cumsum(f) / SR)) ** 3)
    y = throat(fl, [(0, 'm'), (d * 0.35, 'o'), (d * 0.8, 'y'), (d, 'm')], 1.35, 0.95) * line(d, (0, 0), (0.18, 0.5), (d * 0.75, 1), (d * 0.93, 0.8), (d, 0)); return small(mix((lev(eq(y, ('peak', 210, 5, 1.0), ('peak', 520, 4, 1.2), ('high', 2600, -8)), -24), 0), (lev(breath(n, d, 'in', 520, 1.3), -33), 0)), 0.2)
@sound('quiet_whistle', 3, TINY + 2, fade=0.4)
def _(n, i):
    """And out: it comes through his moustache."""
    d = 1.35 + 0.1 * i; x = T(d); f = line(x, (0, 980 - 40 * i), (0.25, 1240 - 50 * i), (d, 820)) * (1 + 0.012 * wander(d, 0.07, n, -1, 1)); return small(mix((lev(pipe(f, d, 0.9, 0.22, 0.5, 0.0, n), -35), 0.05), (lev(breath(n, d, 'out', 620, 1.2), -30), 0), (lev(puff(n, 0.16, 300, 0.4), -34), d - 0.1)), 0.18)
@sound('quiet_stirs', 5, SMALL + 1, fade=0.4)
def _(n, i):
    """They turn over: the quilt, the slats, half a sound."""
    r = seed(n); return small(mix((lev(cloth(n, 0.75 + 0.08 * i, 0.8), -26), 0), (lev(creak(n, 0.42, 30 + 4 * i, 58, ((230, 8), (560, 8), (1240, 7))), -31), 0.16), (lev(cloth((n, 2), 0.4, 0.9), -30), 0.5), *([(lev(hush_(throat(cords(line(0.42, (0, 150), (0.42, 112)), 0.42, 0.02, 0.2, 0, 0.35, n), [(0, 'm'), (0.42, 'm')], 1.0), 1300) * swell(0.42, 0.08, 0.25), -33), 0.24)] if i % 2 == 0 else [])), 0.2)
@sound('quiet_mumbles', 4, VOICE - 3, fade=0.3)
def _(n, i):
    """Words out of a dream one is not in: the tongue is as heavy as the head."""
    w = (('uo', 'm', 'oau'), ('m', 'oa', 'uo', 'm'), ('aou', 'm', 'uu'), ('ou', 'uoa', 'm'))[i]; return small(mix((lev(hush_(mumble(n, w, 96, 1.08, 0.62, 0.22, 0.03, 0.35, 0.5, 0.08, 'm', 0.2, 0.9, 3.0), 1500), -23), 0.1), (lev(breath(n, 0.8, 'out', 480, 1.15), -32), 0.9 + 0.1 * i), (lev(cloth(n, 0.5, 0.9), -34), 0.0)), 0.2)
@sound('quiet_whimper', 4, SMALL + 2, fade=0.2)
def _(n, i):
    """Three small sobs, and the breath between them catches."""
    r = seed(n); p = []; t = 0.0
    for k in range(3 if i % 2 == 0 else 2):
        d = float(r.uniform(0.24, 0.36)); x = T(d); f0 = float(r.uniform(430, 500)); f = line(x, (0, f0 * 0.86), (d * 0.3, f0 * 1.10), (d, f0 * 0.72)) * (1 + 0.03 * np.sin(TAU * 11 * x)); y = throat(cords(f, d, 0.03, 0.30, 0.10, 0.45, (n, k)), [(0, 'm'), (d * 0.3, 'e'), (d * 0.75, 'y'), (d, 'm')], 0.62) * line(d, (0, 0), (0.05, 1), (d * 0.6, 0.6), (d, 0))
        p += [(lev(breath((n, k), 0.16, 'in', 1500, 0.7), -35), t), (lev(eq(y, ('peak', 1000, 4, 0.8), ('high', 4000, -6)), -23 - 1.5 * k), t + 0.13)]; t += 0.16 + d * 0.95 + float(r.uniform(0.02, 0.10))
    return small(mix(*p, (lev(breath((n, 'o'), 0.6, 'out', 1100, 0.75), -36), t)), 0.18)
@sound('quiet_tuck', 3, SMALL, fade=0.4)
def _(n, i): return small(mix((lev(cloth(n, 1.0, 0.9, 0.55), -26), 0), (lev(cloth((n, 2), 0.5, 0.7), -30), 0.55), *[(lev(puff((n, k), 0.18, 210, 0.15, 0.01), -29 - k), 1.05 + 0.2 * k) for k in range(2)]), 0.2)
@sound('quiet_rock', 4, SMALL - 1, fade=0.3)
def _(n, i): d = 0.85; return small(mix((lev(creak(n, d, *((26, 44), (44, 27))[i % 2], ((180, 9), (410, 9), (930, 8), (1900, 7)), 0.18), -27), 0), (lev(knock(n, 170, 0.15, 0.09, 'wood', 0.8), -34), d - 0.12), (lev(cloth(n, 0.6, 0.9), -36), 0.1)), 0.24)
@sound('quiet_wakes', 1, CALL + 1, fade=0.8)
def _(n, i):
    """A start; the air that is drawn in; the string of the lamp is pulled, and everything that was not there flies apart."""
    gasp = add(breath(n, 0.55, 'in', 1050, 1.0), throat(cords(line(0.55, (0, 170), (0.55, 290)), 0.55, 0.03, 0.8, 0, 0.5, n), [(0, 'u'), (0.55, 'a')], 1.0) * line(0.55, (0, 0), (0.4, 0.25), (0.55, 0)))
    snaps = [(lev(pluck(hz(q), 0.8, 0.8, 0.5, (n, k)), -29), 0.62 + 0.055 * k) for k, q in enumerate(('E5', 'C5', 'A4', 'G4', 'E4', 'D4', 'C4', 'A3', 'E3', 'A2'))]
    return inside(mix((lev(creak(n, 0.25, 60, 120), -29), 0), (lev(gasp, -22), 0.05), (lev(cloth(n, 0.5, 0.5), -25), 0.2), (lev(add(click((n, 'l'), 1900), tick(n, 1200, 6000, 0.004) * 0.2), -24), 0.60), *snaps, (lev(reverse(whoosh(n, 0.9, 200, 1500, 0.3, 1.0)), -24), 0.5), (lev(tear(n, 0.8, 0.8), -28), 0.7), (lev(low(n, 1.4, 44), -20), 0.62), (lev(whoosh((n, 2), 1.6, 900, 160, 0.15, 1.1), -27), 0.9)), 'room', 0.22)
@sound('quiet_morning', 1, CALL - 1, fade=1.8, q=2)
def _(n, i):
    """It is light. The last word of the tune, which the box could never quite get to, and outside somebody small begins to sing."""
    p = Page(n, 80, 0.03, 0.012); p.play('box', box, 'C5:1 E5:1 G5:1 C6:3', 0.5).play('harp', hrp, 'F3+C4:1 G3+D4:1 B3+F4:1 C3+G3+E4+C5:4', 0.5, spreadn=0.4).play('warm', bow(0.7, 0.8, 2.2, 5), 'F3+A3+C4:1.5 G3+B3+D4:1.5 C3+G3+C4+E4:5', 0.5, spreadn=0.5).play('hum', sing('a', 0.6, 2.0, 5, 0.06), 'A3+C4:1.5 B3+D4:1.5 C4+E4+G4:5', 0.5, g=0.8, spreadn=0.5).play('cel', cel, '- - - E6:0.5 G6:0.5 C7:3', 0.5, g=0.6, pan=0.4)
    m = p.done(dict(box=(-22, 'dream', 0.35), harp=(-24, 'dream', 0.3), warm=(-23, 'hall', 0.45), hum=(-26, 'hall', 0.5), cel=(-30, 'sky', 0.6)), 8, 3.0); r = seed(n); birds = []
    for k in range(9):
        t = 1.9 + 0.42 * k + float(r.uniform(0, 0.25)); f = float(r.uniform(2600, 4200)); d = float(r.uniform(0.07, 0.15)); x = T(d); birds += [(lev(np.sin(TAU * np.cumsum(f * line(x, (0, 1), (d * 0.4, float(r.uniform(1.1, 1.35))), (d, float(r.uniform(0.8, 1.0))))) / SR) * swell(d, 0.02, 0.05), -37 + 2 * float(r.uniform(-1, 1))), t + j * d * 1.25, 1.0, float(r.uniform(-0.9, 0.9))) for j in range(int(r.integers(1, 4)))]
    return mix((m, 0), (inside(mix(*birds), 'sky', 0.4), 0))

# ------------------------------------------------------------------------------------------------------------------ where they come from, and what becomes of them

@sound('quiet_gate', 5, SMALL + 1, fade=0.7)
def _(n, i):
    """The dark stands up from the ground: a cellar that is opened somewhere, and it breathes in."""
    d = 2.0 + 0.15 * i; g = lambda t, f: (hum(f, 92 + 60 * np.sin(math.pi * t / d), 0.35) + 0.45 * hum(f, 240 + 30 * i, 0.3) + 0.12 * hum(f, 900, 0.5)) * np.sin(math.pi * np.clip(t / d, 0, 1)) ** 1.5
    return inside(mix((lev(paint(d, g, n, 2048), -24), 0), (lev(reverse(whispered(babble((n, 'w'), 3, 'sly', 'he', 1.5, 1.2)))[:int(SR * 1.4)], -38), 0.35), (lev(low(n, 1.0, 40), -28), d * 0.45)), 'well', 0.4)
@sound('quiet_melt', 4, SMALL, fade=0.6)
def _(n, i):
    """Nothing was ever there: it goes up like steam from a wet stone."""
    d = 1.1; g = lambda t, f: (hum(f, 420 * 2 ** (1.6 * t / d), 0.5) + 0.4 * hum(f, 2600 * 2 ** (0.5 * t / d), 0.7)) * np.interp(t, [0, 0.03, 0.3, d], [0, 1, 0.55, 0]) ** 1.4
    return small(mix((lev(paint(d, g, n, 512), -26), 0), (lev(whispered(babble((n, 's'), 1, 'old', 'he', 1.4, 1.6, ipa='hˈɑːʊh.')), -31), 0.02), (lev(low(n, 0.4, 60), -30), 0)), 0.3)
@sound('quiet_seep', 4, SMALL + 1, fade=0.5)
def _(n, i):
    """Into the wall, as damp goes into it: grit, a wet push, and stone that lets it."""
    return inside(mix((lev(hush_(squelch(n, 0.7, 150 + 14 * i), 900), -26), 0), (lev(sand(n, 1.2, 0.4, 0.35), -32), 0.1), (lev(creak(n, 0.9, 22, 34, ((120, 7), (310, 7), (700, 6)), 0.4), -29), 0.2), (lev(low(n, 0.7, 46), -28), 0.05)), 'crypt', 0.12)
@sound('quiet_firm', 4, SMALL - 1, fade=0.3)
def _(n, i):
    """A knock at a wall that is only dreamt: it gives a little, as a mattress does, and a ring runs out over it."""
    return small(mix((lev(puff(n, 0.22, 128 + 12 * i, 0.25, 0.01), -26), 0), (lev(knock(n, 150 + 14 * i, 0.25, 0.08, 'wood', 0.9), -33), 0.004), (lev(drop((n, 'r'), 330 + 30 * i, 0.16, 0.35), -36), 0.03)), 0.2)
@sound('quiet_lit', 2, THING - 1, fade=0.8)
def _(n, i):
    """Light takes hold of something and it stands up."""
    return halo(mix((lev(notes(n, (('A4', 0), ('E5', 0.09, 0.9), ('B5', 0.18, 0.8), ('E6', 0.29, 0.7)) if i == 0 else (('C5', 0), ('G5', 0.09, 0.9), ('D6', 0.18, 0.8), ('G6', 0.29, 0.6)), 'glass', 1.6), -24), 0), (shimmer(n, ('E6', 'A6', 'B6', 'E7'), -34, 1.0), 0.1), (lev(puff(n, 0.35, 260, 0.2, 0.06), -31), 0)), 0.3, 'dream', 1.4)
@sound('quiet_dim', 2, SMALL, fade=0.4)
def _(n, i): return small(mix((lev(notes(n, (('E5', 0), ('C5', 0.13, 0.8)) if i == 0 else (('D5', 0), ('B4', 0.13, 0.8)), 'kalimba', 0.5), -27), 0), (lev(puff(n, 0.25, 700, 0.3), -34), 0.02)), 0.25)
@sound('quiet_light', 5, SMALL, fade=0.4)
def _(n, i): q = ('A5', 'C6', 'D6', 'E6', 'G6')[i]; return halo(mix((lev(bell(hz(q), 0.9, 'glass', 0.7, 0.45, name=n), -27), 0), (lev(bell(hz(q) * 1.5, 0.7, 'celesta', 0.5, 0.4, name=(n, 2)), -33), 0.05)), 0.25, 'dream', 0.8)

# ------------------------------------------------------------------------------------------------------------------ the pillow, and the chair

@sound('quiet_puff', 6, THING - 1, fade=0.2)
def _(n, i):
    """Down and linen, with all one's strength; and it gives."""
    r = seed(n); f = float(r.uniform(170, 230)); return mix((lev(whoosh(n, 0.16, 300, 700, 0.8, 1.0), -31), 0), (lev(puff(n, 0.30, f, 0.22, 0.004), -21), 0.10), (lev(burst(n, (110, 0.8, 0.08, 1.0), (420, 1.0, 0.05, 0.5)), -24), 0.10), (lev(cloth(n, 0.32, 0.7), -29), 0.13), (lev(paint_(n, 0.5, ((0, 0), (0.08, 1), (0.5, 0)), (3800, 0.7, 1.0)), -41), 0.16))
@sound('quiet_sit', 3, SMALL, fade=0.3)
def _(n, i): return small(mix((lev(creak(n, 0.36, 70 - 8 * i, 40), -28), 0.05), (lev(puff(n, 0.32, 190, 0.2, 0.05), -27), 0), (lev(knock(n, 210, 0.2, 0.07, 'wood', 0.7), -34), 0.10), (lev(cloth(n, 0.4, 0.8), -32), 0.05)), 0.18)

# ------------------------------------------------------------------------------------------------------------------ those who come

@sound('quiet_whisper', 6, SMALL + 1, fade=0.4)
def _(n, i):
    """Right into the ear, and it does not leave off: what one has not done, and what one will have to do tomorrow."""
    a = babble(n, 7 + i % 3, 'sly' if i % 2 else 'old', 'he', 1.28, 0.92, 0.12); return small(mix((lev(whispered(a), -24), 0), (lev(whispered(babble((n, 2), 5, 'old', 'he', 1.6, 1.0, 0.2)), -32), 0.2), (lev(breath(n, 0.4, 'in', 1500, 1.1), -34), min(2.0, len(a) / SR))), 0.14)
@sound('quiet_whine', 1, SMALL + 1, loop=0.25, q=3)
def _(n, i):
    """A mosquito: six hundred beats of a wing in a second, and not two of them alike."""
    d = 2.6 + 0.25; x = T(d); f = 588 * (1 + 0.012 * np.sin(TAU * x * 4 / 2.6) + 0.008 * np.sin(TAU * x * 11 / 2.6 + 1.0)); ph = np.cumsum(f) / SR; am = 0.80 + 0.20 * np.sin(TAU * x * 17 / 2.6) * (0.6 + 0.4 * np.sin(TAU * x * 3 / 2.6))
    y = sum(a * np.sin(TAU * k * ph + p) for k, a, p in ((1, 1.0, 0), (2, 0.72, 0.6), (3, 0.42, 1.9), (4, 0.30, 0.2), (5, 0.16, 2.2), (6, 0.12, 1.1), (7, 0.06, 0.4))) * am; return y + noise(d, n, 900, 5200) * 0.035
@sound('quiet_bite', 3, SMALL, fade=0.2)
def _(n, i): d = 0.34; x = T(d); return small(mix((lev(tick(n, 1800, 6000, 0.003), -33), 0), (lev(np.sin(TAU * np.cumsum(line(x, (0, 420), (d * 0.5, 980 + 60 * i), (d, 700))) / SR) * swell(d, 0.05, 0.12) + noise(d, n, 900, 4200) * 0.25 * swell(d, 0.05, 0.12), -28), 0.02), (lev(drop(n, 620, 0.06, 0.8), -29), d - 0.02)), 0.15)
@sound('quiet_squashed', 4, THING - 2, fade=0.2)
def _(n, i): d = 0.22; x = T(d); return mix((lev(burst(n, (900, 1.0, 0.035, 1.0), (320, 0.9, 0.05, 0.7), (2600, 0.9, 0.02, 0.5)), -23), 0), (lev(np.sign(np.sin(TAU * np.cumsum(line(x, (0, 560 - 30 * i), (d, 190))) / SR)) * die(d, 0.18), -34), 0.015), (lev(cloth(n, 0.2, 0.4), -33), 0.03))
@sound('quiet_plip', 6, SMALL + 1, fade=0.2)
def _(n, i):
    """A tap that is not shut: the drop, the round hole it makes, the ring that goes out."""
    f = (690, 735, 660, 710, 760, 675)[i]; return room(mix((lev(drop(n, f, 0.085, 0.55), -24), 0.012), (lev(drop((n, 2), f * 1.62, 0.05, 0.4), -31), 0.045), (lev(burst(n, (240, 0.9, 0.06, 1.0), (1500, 1.0, 0.02, 0.35)), -29), 0), (lev(bubbles(n, 0.18, 26, 700, 1900, lambda t: 1 - t / 0.18), -38), 0.05)), 0.16, 0.8)
@sound('quiet_burst', 4, THING - 1, fade=0.4)
def _(n, i): return small(mix((lev(splash(n, 0.75, 0.35), -23), 0.01), (lev(drop(n, 420, 0.12, -0.35), -26), 0), (lev(scatter(n, 7, 0.6, lambda k: drop(k, float(seed(k).uniform(700, 1500)), 0.05, 0.4), 0.12), -30), 0)), 0.22)

# ---- the creak: nobody, and the boards know it

@sound('quiet_creak_step', 7, SMALL + 2, fade=0.35)
def _(n, i):
    """A board takes a weight, thinks about it, and lets it go again. Some of them groan, some of them only tick."""
    f = (52, 38, 64, 45, 71, 41, 58)[i]; up = (1.7, 0.72, 1.45, 1.9, 0.68, 1.5, 0.8)[i]; d = 0.62 + 0.09 * (i % 4); body = ((205 + 22 * i, 8), (520 + 35 * i, 9), (1180 + 60 * i, 9), (2300, 8))
    first = groan(n, d, (0, f * 2.1), (d * 0.35, f * 2.1 * up), (d, f * 1.7), body=body, rough=0.16, dry=0.7) if i % 2 == 0 else creak(n, d, f, f * up, body, 0.34)
    return room(mix((lev(low(n, 0.16, 62), -30), 0), (lev(first, -23), 0.03), (lev(creak((n, 2), 0.3, 84, 62, body, 0.4), -32), d * 0.86), (lev(knock((n, 'k'), 240, 0.2, 0.07, 'wood', 0.7), -36), d * 0.97)), 0.22, 0.9)
@sound('quiet_creak_hurt', 3, THING - 1, fade=0.3)
def _(n, i):
    """A board that splits; and the nails in it."""
    return small(mix((lev(burst(n, (420, 0.9, 0.05, 1.0), (1700, 1.0, 0.03, 0.7)), -22), 0), (lev(tear(n, 0.22, 0.7), -27), 0.004), (lev(knock(n, 330 + 40 * i, 0.8, 0.10, 'wood', 0.9), -23), 0), (lev(crumbs(n, 8, 0.4, 900, 3600, 0.007), -33), 0.05),
        (lev(tin((n, 't'), 2300 + 200 * i, 0.10, 0.4, 0.0), -38), 0.06), (lev(creak((n, 2), 0.4, 70, 40), -32), 0.12)), 0.25)

# ---- the draught

def blow_(name, d, f0, f1, air=0.35, thin=0.35):
    """Air out of a round mouth: a note in it, but hardly."""
    return add(paint_(name, d, ((0, 0), (d * 0.14, 1), (d * 0.55, 0.8), (d, 0)), (((0, f0), (d, f1)), thin, 1.0), (((0, f0 * 2.7), (d, f1 * 2.5)), 0.4, 0.4 * air), (5200, 0.8, 0.22 * air)), paint_((name, 'low'), d, ((0, 0), (d * 0.1, 1), (d, 0)), (170, 0.9, 0.5)))
@sound('quiet_sough', 5, SMALL + 1, fade=0.6)
def _(n, i):
    """It goes by at the height of one's neck, and takes the warm air with it."""
    d = 1.5 + 0.13 * i; return small(mix((lev(whoosh(n, d, 260 + 30 * i, 760 + 50 * i, 0.55, 0.75, 0.25), -24), 0), (lev(wind(n, d, 330, 0.7, 0.35, 0.5, 0.9) * line(d, (0, 0), (d * 0.5, 1), (d, 0)), -27), 0), (lev(cloth(n, 0.6, 0.9), -39), 0.4)), 0.24)
@sound('quiet_chink', 3, SMALL + 2, fade=0.5)
def _(n, i):
    """Everything is shut, and it whistles through the keyhole: two notes, and neither of them quite."""
    d = 1.9 + 0.2 * i; x = T(d); f = line(x, (0, 640 - 30 * i), (d * 0.3, 905 - 40 * i), (d * 0.62, 760), (d, 560)) * (1 + 0.030 * wander(d, 0.16, n, -1, 1)); e = line(d, (0, 0), (d * 0.22, 1), (d * 0.4, 0.55), (d * 0.66, 0.95), (d, 0))
    return room(mix((lev(pipe(f, d, 0.85, 0.3, 0.6, 0.004, n) * e, -25), 0), (lev(pipe(f * 1.503, d, 0.7, 0.4, 0.6, 0.004, (n, 2)) * e, -35), 0.02), (lev(wind(n, d, 480, 0.5, 0.4, 0.4, 0.8) * e, -29), 0)), 0.3, 1.1)
@sound('quiet_blow', 4, THING - 1, fade=0.5)
def _(n, i):
    """Hhhoo: and the light is out. One hears the wick."""
    d = 0.52 + 0.05 * i; return small(mix((lev(breath(n, 0.32, 'in', 900, 1.2), -36), 0), (lev(blow_(n, d, 820 + 50 * i, 430), -21), 0.24), (lev(puff(n, 0.16, 330, 0.3, 0.004), -29), 0.30), (lev(paint_((n, 'w'), 0.8, ((0, 0), (0.02, 1), (0.8, 0)), (4600, 0.5, 1.0), (7400, 0.4, 0.5)), -43), 0.44)), 0.22)
@sound('quiet_slam', 3, CALL - 1, fade=0.8)
def _(n, i):
    """The door, all of it, and the glasses in the cupboard after it."""
    return inside(mix((lev(creak(n, 0.26, 90, 210, ((420, 8), (1000, 9), (2100, 8))), -31), 0), (lev(thud(n, 74 - 4 * i, 0.32, 0.8), -17), 0.24), (lev(burst(n, (190, 0.9, 0.10, 1.0), (640, 1.0, 0.05, 0.6), (1900, 1.0, 0.02, 0.3)), -18), 0.24), (lev(tin((n, 'l'), 1250, 0.09, 0.8, 0.2), -29), 0.25),
        *[(lev(bell(float(seed((n, k)).uniform(2300, 4300)), 0.4, 'glass', 0.22, 0.6, name=(n, k)), -41 - k), 0.30 + 0.05 * k) for k in range(5)], (lev(whoosh(n, 0.5, 700, 160, 0.1, 0.8), -30), 0.26)), 'hall', 0.35)
@sound('quiet_rattle', 3, SMALL + 1, fade=0.3)
def _(n, i):
    """It tries the latch."""
    r = seed(n); t = np.cumsum(np.r_[0.0, r.uniform(0.045, 0.12, 6 + i)]); return room(mix(*[(lev(add(knock((n, k), 230 + 20 * (k % 3), 0.3, 0.06, 'wood', 0.8), tin((n, k), 1500, 0.03, 0.5, 0.0) * 0.25), -25 - float(r.uniform(0, 5))), float(q)) for k, q in enumerate(t)], (lev(wind(n, 1.1, 420, 0.4, 0.4, 0.3, 0.6) * line(1.1, (0, 0), (0.3, 1), (1.1, 0)), -32), 0)), 0.25, 0.8)

# ---- the shadow

@sound('quiet_weighs', 2, CALL - 2, fade=0.9)
def _(n, i):
    """It sits down. The slats, the air that goes out of whoever lies there, and something so low that one only feels it."""
    d = 1.7; sub_ = np.sin(TAU * np.cumsum(line(T(d), (0, 58), (0.5, 41), (d, 34))) / SR) * swell(d, 0.10, 1.0); return inside(mix((lev(sub_, -21), 0.10), (lev(groan(n, 1.1, (0, 96), (0.5, 60), (1.1, 48), rough=0.14), -27), 0.08), (lev(cloth(n, 0.8, 0.95), -29), 0),
        (lev(hush_(throat(cords(line(0.7, (0, 128), (0.7, 84)), 0.7, 0.05, 0.75, 0.1, 0.3, n), [(0, 'o'), (0.7, 'm')], 1.1) * line(0.7, (0, 0), (0.08, 1), (0.7, 0)), 1100), -30), 0.22)), 'close', 0.25)
@sound('quiet_heavy', 4, SMALL + 1, fade=0.5)
def _(n, i):
    """A breath with somebody sitting on it: in is short, and catches; out is long, and there is a little voice in it."""
    f = 92 + 5 * i; return small(mix((lev(breath(n, 0.62, 'in', 760, 1.0), -28), 0), (lev(tick((n, 'c'), 500, 2200, 0.010), -37), 0.52), (lev(breath((n, 2), 1.45, 'out', 430, 1.15), -27), 0.80),
        (lev(hush_(throat(cords(line(1.3, (0, f * 1.12), (1.3, f * 0.72)), 1.3, 0.06, 0.65, 0.25, 0.25, n), [(0, 'o'), (0.6, 'u'), (1.3, 'm')], 1.12) * line(1.3, (0, 0), (0.16, 1), (0.8, 0.5), (1.3, 0)), 900), -29), 0.84)), 0.2)
@sound('quiet_shrink', 4, SMALL + 1, fade=0.4)
def _(n, i):
    """Light falls on it: it draws itself together, as a snail does, and hisses."""
    d = 0.7; return small(mix((lev(paint_(n, d, ((0, 0), (0.05, 1), (d, 0)), (((0, 3200), (d, 900)), 0.7, 1.0), (((0, 520), (d, 190)), 0.5, 0.8)), -25), 0), (lev(reverse(whispered(babble((n, 's'), 1, 'sly', 'he', 1.4, 0.9, ipa='hˈɪsː.')))[:int(SR * 0.6)], -30), 0.02),
        (lev(np.sin(TAU * np.cumsum(line(T(0.45), (0, 240 + 20 * i), (0.45, 88))) / SR) * die(0.45, 0.35), -31), 0)), 0.25)
@sound('quiet_through', 4, THING - 3, fade=0.2)
def _(n, i): return small(mix((lev(whoosh(n, 0.26, 420, 1500 + 90 * i, 0.55, 0.6, 0.3), -25), 0), (lev(paint_((n, 2), 0.35, ((0, 0), (0.12, 1), (0.35, 0)), (240, 0.8, 1.0)), -31), 0.06)), 0.18)

# ---- the thought

def scratch(name, d=0.5, f=2300):
    """A pen that goes round and round in the same place."""
    x = T(d); turn = 0.5 + 0.5 * np.sin(TAU * 7.5 * x + float(seed(name).uniform(0, 6))); return paint_((name, 'pen'), d, ((0, 0), (0.03, 1), (d * 0.8, 0.9), (d, 0)), (f, 0.45, 1.0), (f * 2.2, 0.5, 0.6), (420, 0.7, 0.35)) * (0.15 + 0.85 * turn) * (0.3 + 0.7 * wander(d, 0.008, (name, 'grain')) ** 1.5)
@sound('quiet_mutter', 8, SMALL + 1, fade=0.3)
def _(n, i):
    """One's own voice, inside one's own head, going on and on; it has no mouth of its own, and so one cannot make out a word."""
    x = babble(n, 5 + i % 3, 'soft' if i % 2 else 'sly', 'he', 1.05, 0.62, 0.06, 0.35); y = add(eq(lp(x, 1900, 1), ('peak', 480, 5, 1.0)) * 0.9, whispered(x, name=n) * 0.45); d = len(y) / SR
    return small(mix((lev(env_(y, (0, 0), (0.05, 1), (d - 0.12, 1), (d - 0.002, 0)), -24), 0), (lev(scratch(n, min(0.9, d)), -36), 0.02)), 0.12)
@sound('quiet_unravel', 5, SMALL + 1, fade=0.25)
def _(n, i):
    """The end of it runs out through one's fingers."""
    d = 0.42; f = 900 + 130 * i; return small(mix((lev(paint_(n, d, ((0, 0), (0.06, 1), (d, 0)), (((0, f), (d, f * 1.6)), 0.4, 1.0), (4200, 0.7, 0.5)), -26), 0), *[(lev(pluck(hz(q), 0.22, 0.4, 0.12, (n, k)), -33), 0.05 + 0.10 * k) for k, q in enumerate((('A4', 'C5', 'D5'), ('C5', 'D5', 'E5'), ('D5', 'E5', 'G5'), ('E5', 'G5', 'A5'), ('G5', 'A5', 'C6'))[i])]), 0.2)
@sound('quiet_undone', 2, THING, fade=0.7)
def _(n, i):
    """And there was nothing to it at all."""
    return halo(mix((lev(notes(n, (('G5', 0), ('E5', 0.10, 0.85), ('C5', 0.20, 0.8), ('C6', 0.36, 0.7)) if i == 0 else (('A5', 0), ('E5', 0.10, 0.85), ('D5', 0.20, 0.8), ('A5', 0.36, 0.7)), 'kalimba', 0.8), -24), 0), (lev(breath(n, 0.9, 'out', 700, 1.0), -31), 0.12), (lev(puff(n, 0.22, 520, 0.4), -31), 0)), 0.22, 'dream', 0.9)
@sound('quiet_breaks', 4, THING - 1, fade=0.3)
def _(n, i):
    """It is struck, and out of the one there come three, all of them talking at once."""
    three = mix(*[(lev(whispered(babble((n, k), 3, 'sly', 'he', 0.8 + 0.18 * k, 0.6), name=(n, k)), -29), 0.05 + 0.05 * k) for k in range(3)]); return small(mix((lev(scratch(n, 0.3), -23), 0), (lev(burst(n, (300, 0.9, 0.05, 1.0), (1300, 1.0, 0.03, 0.5)), -25), 0), (env_(three[..., :int(SR * 0.85)], (0, 1), (0.6, 0.6), (0.84, 0)), 0)), 0.2)

# ---- the alarm clock

@sound('quiet_tick', 3, TINY + 3, fade=0.1)
def _(n, i): return small(mix((lev(knock(n, 2250 + 60 * i, 0.9, 0.018, 'wood', 0.08), -24), 0), (lev(tin((n, 't'), 3100, 0.05, 0.6, 0.1), -31), 0.001), (lev(tick(n, 2400, 8000, 0.003), -32), 0)), 0.16)
@sound('quiet_tock', 3, TINY + 3, fade=0.1)
def _(n, i): return small(mix((lev(knock(n, 1700 + 50 * i, 0.9, 0.022, 'wood', 0.12), -24), 0), (lev(tin((n, 't'), 2450, 0.05, 0.6, 0.1), -31), 0.001), (lev(tick(n, 1800, 7000, 0.003), -32), 0)), 0.16)
@sound('quiet_ring', 2, CALL + 3, fade=0.5)
def _(n, i):
    """It has been waiting for this the whole night. Two bells of brass, a hammer between them, and the whole of it jumps on the boards."""
    r = seed(n); d = 2.15; p = []; t = 0.0; k = 0
    while t < d:
        p.append((bell((1864, 2349)[k % 2] * (1 + 0.004 * i), 0.55, 'chime', 0.46, 1.35, 0.0022, 0.0004, (n, k % 6)) * float(r.uniform(0.78, 1.0)), t)); t += 1 / 21 * float(r.uniform(0.9, 1.1)); k += 1
    legs = mix(*[(knock((n, 'f', k), 300, 0.5, 0.05, 'wood', 0.6) * float(r.uniform(0.5, 1.0)), 0.30 * k + float(r.uniform(0, 0.05))) for k in range(7)])
    return inside(mix((lev(mix(*p), -16), 0.03), (lev(grains(d, 42, lambda q, a: tin((n, round(a, 3)), 1300, 0.03, 0.8, 0.1), (n, 'rattle')), -28), 0), (lev(legs, -26), 0), (lev(warm(mix(*p), 3.0), -27), 0.03)), 'room', 0.18)
@sound('quiet_spring', 2, THING, fade=0.4)
def _(n, i):
    """That was all there was in it: the spring comes out, and a cog goes off somewhere by itself."""
    return small(mix((lev(spring(n, 420 - 40 * i, 190, 0.9, 11.0, 0.7), -22), 0), (lev(tin(n, 900, 0.12, 0.9, 0.5), -24), 0), *[(lev(tin((n, k), 2300 + 300 * k, 0.05, 0.7, 0.0), -31 - 2 * k), 0.16 + 0.15 * k * (1 - 0.09 * k)) for k in range(5)]), 0.25)
@sound('quiet_clatter', 4, THING - 1, fade=0.3)
def _(n, i):
    """Head over heels: tin, two bells that did not mean to, and boards."""
    r = seed(n); t = (0.0, 0.13, 0.22, 0.29); return small(mix(*[(lev(tin((n, k), float(r.uniform(760, 1250)), 0.13, 0.8, 0.6), -22 - 3 * k), q) for k, q in enumerate(t)], (lev(bell(1864, 0.5, 'chime', 0.30, 0.9, name=n), -32), 0.01), (lev(bell(2349, 0.5, 'chime', 0.26, 0.9, name=(n, 2)), -34), 0.14), (lev(knock(n, 210, 0.4, 0.09, 'wood', 0.9), -27), 0)), 0.22)
@sound('quiet_smother', 2, THING - 1, fade=0.7)
def _(n, i):
    """The pillow goes down on it; and one hears it ringing on under there, crossly, until it leaves off."""
    r = seed(n); p = [(bell((1864, 2349)[k % 2], 0.4, 'chime', 0.3, 1.0, name=(n, k % 6)), k / 21) for k in range(24)]; muffled = lp(mix(*p), 520, 3); d = muffled.shape[-1] / SR
    return small(mix((lev(puff(n, 0.34, 190, 0.25, 0.004), -21), 0), (lev(cloth(n, 0.5, 0.8), -27), 0.02), (lev(low(n, 0.2, 70), -28), 0), (lev(env_(muffled, (0, 1), (d * 0.5, 0.7), (d - 0.01, 0)), -29), 0.10)), 0.15)

# ---- four in the morning

@sound('quiet_gallop', 5, SMALL + 1, fade=0.15)
def _(n, i):
    """Four feet, on boards, and all of them in a hurry."""
    r = seed(n); t = np.cumsum(np.r_[0.0, (0.055, 0.075, 0.060)]) * float(r.uniform(0.92, 1.08)); return room(mix(*[(lev(add(burst((n, k), (170, 0.8, 0.06, 1.0), (720, 0.9, 0.03, 0.35)), crumbs((n, k), 3, 0.05, 2600, 6000, 0.002) * 0.12), -23 - 1.5 * (k % 2)), float(q)) for k, q in enumerate(t)]), 0.16, 0.7)

# ------------------------------------------------------------------------------------------------------------------ the night itself

@sound('air_quiet', 1, AIR - 6, loop=S, q=2, fade=0.0)
def _(n, i):
    """Outside it is night: hardly any wind, two crickets far away who do not agree, and once in a while a board."""
    d = 30 + S
    def cricket(name, f, every, d):
        out = np.zeros(int(SR * d)); r = seed(name); t = float(r.uniform(0, every))
        while t < d - 0.4:
            for k in range(3):
                l = 0.034; y = np.sin(TAU * f * T(l) * (1 + 0.004 * r.uniform(-1, 1))) * swell(l, 0.008, 0.016); i = int(SR * (t + 0.050 * k)); out[i:i + len(y)] += y * (0.7 + 0.15 * k)
            t += every * float(r.uniform(0.94, 1.08))
        return out * (0.35 + 0.65 * wander(d, 6.0, (name, 'far')))
    return mix((lev(gale(n, d, 210, 0.5, 0.9, 6.0), -34), 0), (lev(still((n, 'b'), d, (60, 0), (160, -5), (500, -16), (1500, -30), (5000, -48)), -37), 0), (lev(inside(cricket((n, 1), 4150, 0.92, d), 'sky', 0.5)[:int(SR * d)], -50), 0, 1.0, -0.8), (lev(inside(cricket((n, 2), 3780, 1.17, d), 'sky', 0.6)[:int(SR * d)], -53), 0, 1.0, 0.85),
        (lev(inside(strewn(n, d, 0.10, lambda k, r: creak(k, 0.5, 30, 48)), 'room', 0.5)[:, :int(SR * d)], -47), 0), d=d)

# ------------------------------------------------------------------------------------------------------------------ the lullaby

BARS = 72                                                                              # twice through the tune: first the box has it, and then whoever hums
LULL = dict(q=2, keep=True, rate=32000, low=1.5)
def _page():
    """One and the same page for all six, so that they fall together to the hair: only one of them writes on it each time."""
    return Page('quiet_lull', 76, 0.022, 0.009, loop=BARS).ease(13, 25, 37, 49, 61, 73)
def _whole(x):
    """All of them are cut at the same place, a little before the first beat, and to the same length; what goes round for ever must not be a hair too long."""
    x = np.atleast_2d(x).mean(axis=0) if np.ndim(x) == 2 else x; n = len(x); m = n - n % 441; x = np.interp(np.arange(m) * (n / m), np.arange(n + 1), np.append(x, x[0]))
    f = np.maximum(np.fft.rfftfreq(m, 1 / SR), 1e-3); x = np.fft.irfft(np.fft.rfft(x) / np.sqrt(1 + (32.0 / f) ** 4), m); return np.roll(x, -int(SR * 0.42))          # (what no ear hears is taken out in a round, so that the seam is not to be heard either)
def _score(name, who, text, at=1.0, space='dream', wet=0.32, dark=0.6, **how):
    p = _page(); p.play(name, who, text, at, **how); return _whole(p.done({name: (-22, space, wet)}, BARS + 1, 6.0, 0.0, dark))

A1 = 'A2:1 E3:1 C4:1 F2:1 C3:1 A3:1 D3:1 A3:1 F3:1 C3:1 G3:1 E4:1 C3:1 G3:1 E4:1 E3:1 B3:1 G3:1 F3:1 A3:1 G3:1 C3:1 G3:1 E4:1 A2:1 E3:1 C4:1 G2:1 D3:1 B3:1 F3:1 A3:1 E3:1 A2:1 E3:1 A3:1'
A2_ = ('A2:.5 E3:.5 A3:.5 C4:.5 E4:.5 C4:.5 F2:.5 C3:.5 F3:.5 A3:.5 C4:.5 A3:.5 D3:.5 A3:.5 D4:.5 F4:.5 D4:.5 A3:.5 C3:.5 G3:.5 C4:.5 E4:.5 G4:.5 E4:.5 C3:.5 G3:.5 C4:.5 E4:.5 G4:.5 E4:.5 E3:.5 B3:.5 E4:.5 G4:.5 E4:.5 B3:.5 '
       'F3:.5 A3:.5 C4:.5 G3:.5 B3:.5 D4:.5 C3:.5 G3:.5 C4:.5 E4:.5 G4:.5 E4:.5 A2:.5 E3:.5 A3:.5 C4:.5 E4:.5 C4:.5 G2:.5 D3:.5 G3:.5 B3:.5 D4:.5 B3:.5 F3:.5 A3:.5 C4:.5 E3:.5 G#3:.5 B3:.5 A2:.5 E3:.5 A3:.5 E3:.5 A3:.5 C4:.5')

@sound('quiet_lull_box', 1, TUNE - 1, **LULL)
def _(n, i):
    """The music box: the last of them to leave off. The tune, and the second time round only what is left between its notes."""
    over = 'E6:1:0.6 -:2 D6:1:0.6 -:2 C6:1:0.5 -:1 A5:1:0.5 B5:1:0.6 -:2 E6:1:0.6 -:1 G6:1:0.5 B5:1:0.6 -:2 A5:1:0.5 -:1 B5:1:0.5 G5:1:0.6 -:2 C6:1:0.6 -:2 B5:1:0.6 -:2 A5:1:0.5 G#5:1:0.5 -:1 A5:3:0.6'
    p = _page(); p.play('box', box, TUNE_, 1.0, 0, 1.0).play('box', box, 'A3:3:0.5 F3:3:0.45 D4:3:0.45 E4:3:0.45 C4:3:0.45 E4:3:0.45 F4:3:0.45 C4:3:0.45 A3:3:0.5 G3:3:0.45 F3:3:0.45 A3:3:0.5', 1.0).play('box', box, over, 37.0).play('box', box, 'A3:3:0.45 F3:3:0.4 D4:3:0.4 E4:3:0.4 C4:3:0.4 E4:3:0.4 F4:3:0.4 C4:3:0.4 A3:3:0.45 G3:3:0.4 F3:3:0.4 A3:3:0.45', 37.0)
    for k in range(BARS * 2): p.put('teeth', tick((n, k % 11), 1800, 6000, 0.0022), p.sec(1.0 + 0.5 * k), 0.4 if k % 2 else 0.7)
    return _whole(p.done(dict(box=(-21, 'dream', 0.30), teeth=(-47, 'wood', 0.2)), BARS + 1, 6.0, 0.0, 0.35))
@sound('quiet_lull_harp', 1, TUNE - 4, **LULL)
def _(n, i): p = _page(); p.play('harp', hrp, A1, 1.0).play('harp', hrp, A2_, 37.0, g=0.82); return _whole(p.done(dict(harp=(-22, 'dream', 0.32)), BARS + 1, 6.0, 0.0, 0.6))
@sound('quiet_lull_bow', 1, TUNE - 5, **LULL)
def _(n, i):
    """A cello and somebody beside it: long notes under the tune, and the second time round a voice of their own."""
    p = _page(); p.play('low', bow(0.42, 0.9, 1.5, 4), 'A2+E3:3 F2+C3:3 D3+A3:3 C3+G3:3 C3+G3:3 E3+B3:3 F3+A3:1.5 G3+B3:1.5 C3+G3:3 A2+E3:3 G2+D3:3 F3+A3:1.5 E3+G#3:1.5 A2+E3:3 ' * 2, 1.0).play('own', bow(0.6, 0.5, 1.1, 3), 'C4:3:0.8 A3:2:0.8 C4:1:0.7 F4:3:0.8 E4:2:0.8 D4:1:0.7 E4:3:0.8 D4:3:0.8 C4:1.5:0.8 B3:1.5:0.8 C4:2:0.8 D4:1:0.7 E4:3:0.9 D4:3:0.8 C4:1.5:0.8 B3:1.5:0.8 A3:3:0.8', 37.0)
    return _whole(p.done(dict(low=(-24, 'hall', 0.42), own=(-24, 'hall', 0.42)), BARS + 1, 6.0, 0.0, 0.6))
@sound('quiet_lull_hum', 1, TUNE - 4, **LULL)
def _(n, i):
    """Whoever sits by the bed. First only a third under the box; and then it is they who have the tune."""
    p = _page(); p.play('soft', sing('m', 0.8, 1.2, 3, 0.10), 'C4:3:0.6 A3:3:0.55 A3:3:0.55 G3:3:0.55 G3:3:0.6 G3:3:0.55 A3:1.5:0.55 B3:1.5:0.55 G3:3:0.55 C4:3:0.6 B3:3:0.55 A3:1.5:0.55 G#3:1.5:0.55 A3:3:0.6', 1.0).play('tune', sing('u', 0.16, 0.45, 3, 0.09), TUNE_, 37.0, -12)
    return _whole(p.done(dict(soft=(-28, 'hall', 0.45), tune=(-22, 'hall', 0.40)), BARS + 1, 6.0, 0.0, 0.5))
@sound('quiet_lull_bells', 1, TUNE - 6, **LULL)
def _(n, i):
    """And over a really deep sleep there are stars."""
    p = _page(); p.play('cel', cel, '- - - - - - - - - - E6:1:0.7 B5:1:0.6 - - - - - - - - - - G6:1:0.7 E6:1:0.6 - - - - - - - - - - E6:.5:0.6 A6:1.5:0.7', 1.0).play('cel', cel, 'A5:.5:0.6 E6:.5:0.6 A6:2:0.6 -:3 F6:.5:0.5 E6:.5:0.5 D6:2:0.6 -:3 G5:.5:0.6 C6:.5:0.6 E6:2:0.6 -:3 A5:.5:0.5 C6:.5:0.5 F6:.5:0.6 B6:1.5:0.5 -:3 E6:.5:0.6 C6:.5:0.5 A5:2:0.6 -:3 A5:.5:0.5 G#5:.5:0.5 E6:2:0.5 A6:3:0.6', 37.0).play('glass', gls, 'E5:6:0.4 -:6 C6:6:0.4 -:6 A5:6:0.4 -:6 ' * 2, 4.0)
    return _whole(p.done(dict(cel=(-24, 'sky', 0.55), glass=(-31, 'sky', 0.6)), BARS + 1, 6.0, 0.0, 0.3))
@sound('quiet_lull_clock', 1, TUNE - 9, **LULL)
def _(n, i):
    """Only the clock. It goes on whatever happens, and when one hears nothing but this, one had better be quick."""
    p = _page()
    for k in range(BARS): p.put('tick', add(knock((n, k % 2, k % 5), 1450 if k % 2 == 0 else 1120, 0.75, 0.030, 'wood', 0.12), lp(knock((n, 'b', k % 2), 260 if k % 2 == 0 else 215, 0.2, 0.06, 'wood', 0.5), 700) * 0.7), p.sec(1.0 + k), 1.0 if k % 2 == 0 else 0.8)
    return _whole(p.done(dict(tick=(-26, 'wood', 0.35)), BARS + 1, 4.0, 0.0, 0.0))
