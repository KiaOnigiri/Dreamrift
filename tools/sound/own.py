"""A number of one's own. It is the same house, but nothing in it is anybody else's: the lock is heavier and better oiled than those of the corridor, and what answers in it is the first
line of the lullaby, very low; the leaf opens on a breath of warm air instead of a cold one. When it is over the clock is not wound down: a hand lies in one's back, politely, and the door is shut."""
from .hotel import *

def tumblers(name, k, gap, f=1100, db=-27):
    """The pins of a heavy lock fall one after another, each a little lower than the last."""
    return mix(*[(latch((name, j), f * 0.93 ** j, db + 0.8 * j), gap * j * (1 + 0.15 * (j % 2))) for j in range(k)])
def hearth(name, d, db):
    """What a warm room breathes out when one opens it."""
    return mix((lev(paint(d, lambda t, f: (hum(f, 210, 1.0) + 0.4 * hum(f, 560, 0.8)) * np.interp(t, [0, d * 0.35, d], [0, 1, 0]) ** 1.3, (name, 'warm')), db), 0), (lev(fire((name, 'far'), d, 7, 0.5, 0.06) * swell(d, d * 0.3, d * 0.5), db - 9), 0))

@sound('own_gives', 3, THING, fade=0.8)
def _(n, i):
    """The key goes in, five pins fall, and then the whole door gives: it has been waiting."""
    return halo(mix((lev(brass(n, 2100 + 90 * i, 0.10, 0.8), -31), 0), (tumblers(n, 5, 0.055, 1240 + 40 * i, -30), 0.10), (lev(knock((n, 'bolt'), 176, 0.5, 0.16, 'wood', 1.0), -21), 0.46), (lev(brass((n, 'bolt'), 640, 0.22, 0.6), -29), 0.47),
        *[(lev(bell(hz(q), 2.6, 'bowl', 2.2, 0.5, 0.004, 0.0012, (n, k)), -29 - k), 0.56 + 0.16 * k) for k, q in enumerate((('A3', 'C4', 'E4'), ('A3', 'E4', 'C4'), ('E3', 'A3', 'C4'))[i])], (hearth(n, 1.6, -30), 0.5)), 0.24, 'room', 1.6)
@sound('own_stuck', 3, SMALL)
def _(n, i): return inside(mix((lev(brass(n, 1900 + 70 * i, 0.09, 0.8), -29), 0), (latch(n, 980 - 40 * i, -27), 0.09), (latch((n, 2), 930 - 40 * i, -28), 0.21), (lev(creak(n, 0.16, 70, 58, ((900, 11), (1900, 11)), 0.3), -34), 0.12)), 'room', 0.18)
@sound('own_opens', 3, THING - 1, fade=0.5)
def _(n, i):
    """A heavy leaf on good hinges, and warm air."""
    return inside(mix((latch(n, 1180, -29), 0), (lev(creak(n, 0.55, 14 + 2 * i, 25, ((210, 9), (480, 10), (1050, 9)), 0.3), -31), 0.06), (lev(whoosh(n, 1.0, 150, 380, 0.4, 0.9, 0.1), -24), 0.05), (hearth(n, 1.7, -25), 0.12)), 'room', 0.24)
@sound('own_shuts', 3, THING, fade=0.3)
def _(n, i): return inside(mix((lev(whoosh(n, 0.34, 330, 170, 0.7, 0.8), -29), 0), (leaf(n, 104 + 5 * i, -20, 0.35), 0.27), (latch(n, 1050, -26), 0.33), (lev(brass(n, 1300, 0.12, 0.6), -33), 0.34)), 'room', 0.24)
@sound('own_settles', 2, THING, fade=0.7)
def _(n, i):
    """At dawn the second screw turns home by itself; the wood takes hold of the brass, and there is a clear note from it for the first time."""
    return halo(mix(*[(lev(creak((n, k), 0.17, 60 + 12 * k, 90 + 12 * k, ((760, 12), (1720, 12), (3100, 11)), 0.2), -31 + k), 0.23 * k) for k in range(3)], (lev(knock(n, 330, 0.5, 0.09, 'wood', 0.9), -25), 0.70), (lev(bell(hz(('E5', 'A5')[i]), 2.6, 'chime', 1.9, 0.6, 0.001, 0.0012, n), -25), 0.71), (lev(bell(hz(('A5', 'E6')[i]), 2.2, 'celesta', 1.5, 0.6, name=(n, 2)), -31), 0.85)), 0.26, 'room', 1.4)
@sound('own_hangs', 3, SMALL)
def _(n, i): return inside(mix(*[(mix((lev(brass((n, k), 1250 + 60 * i, 0.16 / (k + 1), 0.8), -26 - 4 * k), 0), (lev(knock((n, k), 470, 0.4, 0.05, 'wood', 0.7), -27 - 4 * k), 0)), t) for k, t in enumerate((0, 0.15, 0.25, 0.31))]), 'room', 0.2)
@sound('own_furniture', 3, THING - 2, fade=0.5)
def _(n, i):
    """Behind a wall two people who know their trade move a wardrobe: a run over the boards, a halt, and it is set down."""
    d = 2.6; run = lambda k, t: lev(paint(t, lambda s, f: (hum(f, 130, 0.9) + 0.5 * hum(f, 420, 0.9)) * np.interp(s, [0, 0.08, t - 0.1, t], [0, 1, 0.9, 0]), (n, 'run', k), 512) * (0.6 + 0.4 * wander(t, 0.05, (n, k))), -21)
    return behind(mix((run(0, 0.9), 0), (boards((n, 1), -27, 34, 52, 0.5), 0.2), (run(1, 0.6), 1.15 + 0.1 * i), (boards((n, 2), -28, 40, 30, 0.4), 1.3), (lev(knock((n, 'down'), 118, 0.4, 0.2, 'wood', 1.0), -19), 1.95 + 0.1 * i), (lev(knock((n, 'down2'), 131, 0.4, 0.17, 'wood', 1.0), -22), 2.08 + 0.1 * i)), d, 900, 0.10)
@sound('own_thrown', 2, CALL - 2, fade=0.5)
def _(n, i):
    """The wood has burst, and one is out on the step: a breath torn off, the threshold under one's shoulder, and glass that has not finished ringing."""
    return halo(mix((lev(reverse(whoosh(n, 0.5, 200, 1500, 0.3, 0.8, 0.3)), -20), 0), (lev(burst(n, (96, 0.8, 0.22, 1.0), (420, 0.9, 0.10, 0.7), (1500, 0.9, 0.04, 0.3)), -16), 0.42), (lev(crumbs(n, 18, 0.6, 500, 2600, 0.006), -28), 0.46), (lev(cloth(n, 0.4, 0.4), -26), 0.44), (lev(bell(hz(('F#5', 'E5')[i]), 2.2, 'glass', 1.7, 0.8, 0.002, 0.01, n), -30), 0.45), (lev(breath(n, 0.5, 'out', 700), -30), 0.6)), 0.22, 'room', 1.2)

# ------------------------------------------------------------------------------------------------------------------ beyond the hundredth number

@sound('wing_step_behind', 5, THING - 3)
def _(n, i):
    """A step on a carpet that is not one's own: the heel, the board under it, and a sole that drags a little. It comes from very near and there is no breath to it."""
    return inside(mix((lev(burst(n, (92 + 6 * i, 0.8, 0.13, 1.0), (260, 0.9, 0.07, 0.6)), -20), 0), (rug(n, 0.26, -30, 390 + 25 * i), 0.03), (boards(n, -31, 38 + 3 * i, 52, 0.18), 0.05), (lev(cloth(n, 0.2, 0.35), -36), 0.08)), 'close', 0.3)
@sound('wing_turned', 2, CALL - 1, fade=0.7)
def _(n, i):
    """One looks round, and there is nobody; somebody draws in their breath, and all the lamps go at once."""
    return inside(mix((lev(breath(n, 0.55, 'in', 1250 - 180 * i, 1.1), -20), 0), (lev(breath((n, 2), 0.4, 'in', 620, 1.7), -25), 0.05), (lev(knock(n, 1700, 0.9, 0.025, 'wood', 0.2), -24), 0.50), (lev(crumbs(n, 12, 0.3, 2600, 7600, 0.004), -30), 0.51), (lev(thud(n, 41, 0.9, 0.9), -17), 0.52), (lev(reverse(bell(hz('Eb3'), 0.5, 'gong', 0.6, 0.7, name=n)), -27), 0.02)), 'room', 0.3)
@sound('wing_vacated', 2, CALL, fade=0.9)
def _(n, i):
    """The thirteenth stroke, and every lock in the corridor after it."""
    return inside(mix((lev(stroke((n, 13)), -18), 0), *[(latch((n, k), 1300 - 60 * k, -27 - 0.8 * k), 0.34 + 0.085 * k) for k in range(6)], (leaf(n, 96 + 6 * i, -20, 0.5), 0.9), (lev(knock((n, 'bolt'), 160, 0.5, 0.2, 'wood', 1.0), -23), 0.98)), 'hall', 0.28)
@sound('wing_gift', 2, THING, fade=0.9)
def _(n, i):
    """A ribbon is drawn off, the lid comes up out of its paper; and a small box under it knows the first notes of the lullaby."""
    return halo(mix((lev(whoosh(n, 0.3, 900, 3000, 0.5, 0.5, 0.3), -31), 0), (lev(cloth(n, 0.3, 0.7), -30), 0.02), (lev(knock(n, 380, 0.3, 0.05, 'wood', 0.6), -29), 0.36), (lev(paper(n, 0.6, 0.55), -27), 0.42), *[(lev(bell(hz(q), 2.4, 'celesta', 1.7, 0.7, name=(n, k)), -25 - (k % 2)), 0.72 + 0.19 * k) for k, q in enumerate((('E5', 'G5', 'E5', 'A5', 'C6'), ('E5', 'G5', 'A5', 'C6', 'E6'))[i])]), 0.28, 'room', 1.6)
def links_(name, k, d, db, f=3000): return lev(chain((name, 'links'), d, k, f), db)
@sound('wing_chain_holds', 3, THING - 1)
def _(n, i): return inside(mix((links_(n, 5, 0.12, -28), 0), (lev(brass(n, 1050 + 60 * i, 0.16, 0.9), -22), 0.07), (lev(knock(n, 210, 0.6, 0.11, 'wood', 1.0), -21), 0.075), (links_((n, 2), 4, 0.25, -33), 0.12)), 'room', 0.2)
@sound('wing_chain_slide', 2, SMALL)
def _(n, i): return inside(mix((lev(paint(0.34, lambda t, f: (hum(f, 2500 + 1500 * t, 0.5) + 0.4 * hum(f, 5200, 0.5)) * np.interp(t, [0, 0.04, 0.3, 0.34], [0, 1, 0.8, 0]), n, 256) * (0.5 + 0.5 * wander(0.34, 0.012, n)), -30), 0), (lev(brass(n, 1500 + 90 * i, 0.12, 0.9), -27), 0.34), (links_(n, 7, 0.4, -32), 0.36)), 'close', 0.25)
@sound('wing_card', 3, TINY)
def _(n, i): return inside(mix((lev(paper(n, 0.12, 0.75), -28), 0), (lev(knock(n, 1300 + 120 * i, 0.4, 0.02, 'wood', 0.2), -33), 0.13), (lev(paper((n, 2), 0.08, 0.5), -34), 0.15)), 'close', 0.2)
@sound('wing_tag', 2, THING, fade=0.8)
def _(n, i):
    """Brass on brass: a ring is bent shut, and a tag swings against it with a note one would know again."""
    return halo(mix((lev(creak(n, 0.14, 120, 170, ((2300, 13), (4100, 13)), 0.2), -34), 0), *[(lev(bell(hz('E6') * (1, 1.003, 0.998)[k], 1.9, 'chime', 1.3 / (1 + 0.4 * k), 0.8, 0.0008, 0.001, (n, k)), -23 - 4 * k), 0.16 + (0, 0.14, 0.25)[k]) for k in range(3)], (lev(brass(n, 2500, 0.07, 0.9), -32), 0.16)), 0.2, 'room', 1.2)
@sound('wing_view', 2, THING - 1, fade=0.9)
def _(n, i):
    """A pane is wiped with a sleeve, and the wind of some other place is behind it."""
    return halo(mix((lev(paint(0.7, lambda t, f: hum(f, 1500 + 700 * math.sin(9 * float(np.mean(t))), 0.3) * np.interp(t, [0, 0.1, 0.6, 0.7], [0, 1, 0.7, 0]), n, 512), -33), 0), (lev(wind(n, 2.2, 620, 0.6, 0.5, 0.9, 0.35) * swell(2.2, 0.8, 0.9), -27), 0.3), (lev(bell(hz(('A5', 'E5')[i]), 2.6, 'glass', 2.2, 0.6, 0.003, 0.02, n), -26), 0.62), (lev(bell(hz(('E6', 'B5')[i]), 2.2, 'glass', 1.8, 0.6, 0.003, 0.02, (n, 2)), -31), 0.8)), 0.3, 'glass', 1.8)
@sound('wing_door_rise', 1, CALL, fade=1.2)
def _(n, i):
    """Something large and round comes up out of the light: it runs off its sides in drops, brass takes breath, and it begins to turn."""
    return halo(mix((lev(whoosh(n, 2.0, 90, 340, 0.6, 1.0, 0.1), -19), 0), (lev(bubbles(n, 1.8, 14, 240, 900), -25), 0.1), (lev(pour(n, 1.6, 900, 360), -29), 1.1), (shimmer(n, ('A5', 'C6', 'E6', 'A6', 'C7'), -29, 2.4, 0.16), 1.0), (lev(creak(n, 0.9, 9, 20, ((180, 8), (420, 9), (960, 9)), 0.3), -29), 1.7), (rug(n, 1.4, -27, 300), 2.1)), 0.32, 'sky', 2.4)
@sound('wing_door_turn', 4, SMALL + 1, fade=0.3)
def _(n, i):
    """One wing goes by: felt along the drum, the glass in its frame, and a breath of the hall behind it with a bar of the waltz in it."""
    d = 1.3; hall = fit(comb((n, 'far'), 2, 150), int(SR * d)) * line(d, (0, 0), (0.45, 1), (0.9, 0.4), (d, 0))
    return inside(mix((lev(paint(d, lambda t, f: (hum(f, 330, 0.8) + 0.3 * hum(f, 1500, 0.7)) * np.interp(t, [0, 0.35, 0.7, d], [0, 1, 0.5, 0]) ** 1.4, n), -25), 0), (lev(knock(n, 720 + 40 * i, 0.3, 0.05, 'wood', 0.4), -35), 0.42), (lev(lp(hall, 1500), -33), 0), (lev(creak(n, 0.3, 14, 19, ((240, 9), (700, 9)), 0.3), -37), 0.5)), 'room', 0.2)
@sound('wing_door_sink', 1, CALL - 1, fade=1.2)
def _(n, i): return halo(mix((lev(whoosh(n, 1.7, 330, 80, 0.35, 1.0, 0.1), -20), 0), (lev(bubbles(n, 2.2, 18, 200, 760), -24), 0.5), (shimmer(n, ('E6', 'C6', 'A5', 'E5'), -31, 2.0, 0.2), 0.3), (lev(drop(n, 420, 0.12), -28), 2.0), (lev(thud(n, 50, 0.7, 0.6), -25), 1.5)), 0.32, 'sky', 2.4)
