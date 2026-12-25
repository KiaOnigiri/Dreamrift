"""The Thirteenth Hour above its sixtieth number. The lamps are out, and every sound is nearer for it. Then leather, coats and locks; then a floor on which everything has sounded once before; then one's
own rooms, put together from memory. The echo is one's own step with its end before its beginning. And in the hundredth number the Manager: he is all clockwork, oak and brass, he moves on the beat of a
hundred and twenty to the minute, which is the beat of his pendulum, and his music has thirteen beats to the line, one more than the lullaby has."""
from .hotel2 import *
from .hotel2 import lullaby, bunch, linen, springs, shell
from .hotel import behind, HUSH, asleep, lamps, panes, squeal, tooth, steel, oom, stroke
from .music import organ, stab, low_, tol, drum, knock_
from .dreams import crowd

def cog(name, f=900, db=-30):
    """One tooth of a wheel falls to on the next."""
    return mix((lev(tick((name, 'cog'), 1400, 6500, 0.004), db), 0), (lev(knock((name, 'cog'), f, 0.7, 0.03, 'wood', 0.3), db + 1), 0), (lev(brass((name, 'cog'), f * 2.1, 0.05, 0.6), db - 7), 0.001))
def works(name, d, rate=12.0, f=900, db=-28, to=None):
    """A train of wheels runs, or runs down. rate: teeth a second; to: at its end."""
    r = seed((name, 'works')); out = []; t = 0.0; k = 0
    while t < d:
        out.append((cog((name, k % 9), f * (1.0, 1.22, 0.86)[k % 3] * float(r.uniform(0.97, 1.03)), db - (0, 3, 5)[k % 3]), t)); q = rate + ((to if to is not None else rate) - rate) * t / d; t += 1.0 / max(0.6, q); k += 1
    return mix(*out)
def strike_(name, f=73.42, d=6.0, db=-18, hard=0.8):
    """A great clock strikes: a hammer of felt on a rod as long as a man, and the case it hangs in."""
    return mix((lev(bell(f, d, 'church', d * 0.62, 0.75, 0.0011, 0.003, (name, 'rod')), db), 0), (lev(bell(f * 2.003, d * 0.7, 'gong', d * 0.4, 0.5, 0.0014, 0.004, (name, 'rod2')), db - 9), 0), (lev(thud((name, 'case'), f * 0.8, 0.5, 0.8), db - 4), 0), (lev(knock((name, 'hammer'), 420, hard * 0.5, 0.06, 'wood', 0.8), db - 11), 0))
def hour(name, f, d, db, up=2.0):
    """The same clock with its case open: what is to be heard of so low a rod is what rings along with it, an octave over it and higher."""
    rod = lambda k, long, kind, at, q: lev(bell(f * k, d * long, kind, d * long * 0.6, q, 0.0013, 0.003, (name, 'rod', k)), db + at)
    return mix((rod(1.0, 1.0, 'church', 0, 0.75), 0), (rod(2.0, 0.9, 'church', up - 3, 0.8), 0), (rod(3.01, 0.6, 'gong', up - 8, 0.7), 0), (rod(5.43, 0.35, 'church', up - 13, 0.8), 0), (lev(thud((name, 'case'), f * 0.8, 0.5, 0.8), db - 9), 0), (lev(knock((name, 'hammer'), 420, 0.4, 0.06, 'wood', 0.8), db - 13), 0))
def oak(name, f=96, db=-20, long=0.22):
    """Two hundredweight of clock case are set down on a floor."""
    return mix((lev(thud((name, 'oak'), f * 0.55, long * 1.3, 0.8), db), 0), (lev(knock((name, 'oak'), f * 1.5, 0.35, long, 'wood', 1.0), db - 1), 0.002), (lev(burst((name, 'oak'), (f * 2.4, 0.9, long * 0.6, 1.0), (640, 0.9, 0.05, 0.4)), db - 5), 0.004))
def spring_(name, f=180, d=0.9, db=-26):
    """A mainspring lets go of a turn."""
    x = T(d); g = f * (1 + 0.35 * np.exp(-6 * x)) * (1 + 0.03 * np.sin(TAU * 23 * x)); return lev(np.sin(TAU * np.cumsum(g) / SR) * np.exp(-4.5 * x) + 0.5 * np.sin(TAU * np.cumsum(g * 2.76) / SR) * np.exp(-7 * x) + 0.2 * np.sin(TAU * np.cumsum(g * 5.4) / SR) * np.exp(-11 * x), db)
def drops(name, k, d, db, lo=2200, hi=5200):
    """Cut glass on wires, against more of it."""
    return lev(scatter((name, 'drops'), k, d, lambda q: bell(float(seed((q, 'f')).uniform(lo, hi)), 0.7, 'crystal', 0.5, 0.6, name=q), thin=1.0), db)

# ------------------------------------------------------------------------------------------------------------------ oneself, ten seconds ago

@sound('hotel_echo_step', 5, SMALL + 1, fade=0.12)
def _(n, i):
    """One's own step on a carpet; but it comes to an end first, and then it begins."""
    a = foot(n, (118, 0.8, 0.12, 1.0), (460, 0.9, 0.06, 0.5), (1700, 0.9, 0.02, 0.1)); d = (0.16, 0.19, 0.14, 0.18, 0.15)[i]
    return inside(mix((lev(reverse(hp(a, 160)), -29), 0), (lev(a, -23), d), (lev(bell(hz(('A4', 'E5', 'B4', 'C5', 'G4')[i]), 0.9, 'glass', 0.7, 0.4, 0.004, 0.05, n), -41), d)), 'glass', 0.45)
@sound('hotel_echo_come', 2, CALL - 4, fade=0.6)
def _(n, i):
    """Somebody steps out of the place where one has just been standing."""
    return halo(mix((lev(reverse(breath(n, 1.0, 'out', 760, 1.0)), -27), 0), (lev(reverse(bell(hz(('E5', 'D5')[i]), 1.3, 'glass', 1.1, 0.5, 0.004, 0.03, n)), -29), 0.05), (lev(cloth(n, 0.45, 0.6), -31), 0.95), (lev(foot(n, (118, 0.8, 0.12, 1.0), (460, 0.9, 0.06, 0.5)), -25), 1.18), (lev(bell(hz(('B4', 'A4')[i]), 1.6, 'glass', 1.3, 0.4, 0.004, 0.05, (n, 2)), -34), 1.2)), 0.3, 'glass', 1.6)
@sound('hotel_echo_return', 2, THING, fade=0.9)
def _(n, i):
    """It is let in, and one is all there again."""
    g = (('A4', 'C5', 'E5'), ('G4', 'B4', 'E5'))[i]; return halo(mix((lev(breath(n, 0.8, 'in', 820, 1.0), -25), 0), (lev(whoosh(n, 0.7, 900, 260, 0.3, 0.9), -29), 0.1), (heart(n, 0, 58, 0.24), 0.75), *[(lev(bell(hz(q), 2.4, 'celesta', 1.9, 0.5, 0.002, 0.004, (n, k)), -26 - k), 0.72 + 0.10 * k) for k, q in enumerate(g)], (lev(breath((n, 2), 1.1, 'out', 560, 1.0), -31), 1.1)), 0.3, 'dream', 1.6)
@sound('hotel_echo_strike', 2, CALL, fade=0.4)
def _(n, i):
    """One knows that blow: it is one's own."""
    return inside(mix((lev(reverse(whoosh(n, 0.35, 300, 1600, 0.8, 0.9)), -25), 0), (lev(whoosh((n, 2), 0.3, 420, 1700, 0.45, 0.9), -22), 0.26), (lev(burst(n, (150, 0.9, 0.12, 1.0), (560, 0.9, 0.06, 0.7), (2100, 0.9, 0.02, 0.2)), -18), 0.40), (lev(bell(hz(('F5', 'Eb5')[i]), 1.2, 'glass', 0.9, 0.7, 0.004, 0.001, n), -25), 0.40), (lev(bell(hz(('B4', 'A4')[i]), 1.4, 'glass', 1.0, 0.6, 0.006, 0.001, (n, 3)), -28), 0.42), (lev(reverse(burst((n, 4), (150, 0.9, 0.12, 1.0), (560, 0.9, 0.06, 0.7))), -28), 0.62)), 'glass', 0.4)
@sound('hotel_calls', 3, CALL - 3, fade=0.4)
def _(n, i):
    """Somebody behind a door that is never opened. It is a voice one knows; and whoever it belongs to is standing next to one."""
    x = babble(n, (2, 1, 2)[i], 'soft', ('she', 'he', 'she')[i], (1.0, 1.08, 0.96)[i], (1.35, 1.6, 1.45)[i], 0.35, 0.1, ipa=('hˈeɪ, hˈeɪː!', 'hˈaloːː?', 'ˈaɪm hˈɪəː.')[i])
    return mix((lev(inside(ring(lp(lp(x, 620, 2), 1300, 1), 240, 1.4) + 0.30 * lp(x, 700, 2), 'hall', 0.55), -21), 0.35), (lev(knock((n, 'k'), 230, 0.3, 0.10, 'wood', 0.9), -30), 0.05), (lev(cloth(n, 0.5, 0.9), -42), 0.2))

# ------------------------------------------------------------------------------------------------------------------ left luggage

@sound('hotel_coats', 3, SMALL, fade=0.15)
def _(n, i):
    """Somebody goes in among winter coats. There are always more of them."""
    d = (0.62, 0.78, 0.55)[i]; return inside(mix((lev(cloth((n, 'wool'), d, 0.92), -23), 0), (lev(cloth((n, 'lining'), d * 0.7, 0.35), -31), d * 0.25), (rings(n, 3 + i, d * 0.7, -37), 0.03), (lev(whoosh(n, d, 150, 380, 0.45, 1.0, 0.06), -28), 0), (lev(knock((n, 'hanger'), 780 + 70 * i, 0.5, 0.05, 'wood', 0.3), -36), d * 0.6)), 'close', 0.35)
@sound('hotel_cord', 2, THING - 1, fade=0.3)
def _(n, i):
    """A tassel, a long wire over many little wheels, and at the end of it something that will ring."""
    return inside(mix((lev(cloth(n, 0.25, 0.7), -28), 0), (lev(creak(n, 0.35, 60, 110, ((520, 10), (1150, 11), (2300, 9)), 0.3), -30), 0.03), (lev(knock(n, 640, 0.6, 0.05, 'wood', 0.5), -24), 0.30), (spring_(n, 230 + 20 * i, 0.7, -33), 0.31), (lev(scatter((n, 'pulleys'), 5, 0.3, lambda q: tick(q, 1200, 4200, 0.005), thin=1.0), -37), 0.05), (lev(cloth((n, 2), 0.3, 0.8), -33), 0.55)), 'room', 0.25)

# ------------------------------------------------------------------------------------------------------------------ Mr Thirteen

@sound('hotel_manager_wake', 2, BIG - 1, fade=1.0)
def _(n, i):
    """He is wound up, tooth by tooth; something in him takes hold; he clears a throat of brass, and it is late."""
    k = 11 + i; return inside(mix(*[(cog((n, j), 760 + 34 * j, -27 + 0.4 * j), 0.085 * j + 0.03 * (j // 4)) for j in range(k)], (lev(creak(n, 1.2, 14, 36, ((130, 8), (290, 9), (640, 10), (1300, 8)), 0.4), -24), 0.7), (works(n, 1.6, 5.0, 620, -30, 14.0), 1.0), (oak(n, 88, -21), 1.55), (lev(brazen(babble(n, 1, 'old', 'he', 1.5, 1.3, ipa=('hˈɜːm, hˈɜːːm.', 'ˈɜːhɜːːm.')[i]), n, -22), -24), 1.75), (strike_(n, hz('D2'), 5.0, -18), 2.75), (drops(n, 14, 1.8, -36), 2.8)), 'hall', 0.3)
def brazen(x, name, db=-22):
    from .hotel import brazen as b; return b(x, name, db)
@sound('hotel_manager_step', 4, CALL - 1, fade=0.3)
def _(n, i):
    """One step of a clock as high as a door, on patent leather. Everything in him that hangs swings a little after it."""
    return inside(mix((oak(n, (92, 86, 96, 89)[i], -19, 0.2), 0), (cog((n, 'a'), 700, -29), 0.02), (lev(knock((n, 'heel'), 1150, 0.8, 0.025, 'wood', 0.2), -28), 0.0), (lev(bell(hz(('A3', 'G3', 'A3', 'E3')[i]), 1.1, 'gong', 0.9, 0.4, 0.002, 0.004, n), -33), 0.05), (lev(brass((n, 'weights'), 980 + 90 * i, 0.12, 0.6), -35), 0.12), (cog((n, 'b'), 560, -31), 0.25)), 'hall', 0.2)
@sound('hotel_manager_raise', 3, THING + 1, fade=0.25)
def _(n, i):
    """The long hand goes back, and is held: there is time to see it."""
    return inside(mix((works(n, 0.42, 16, 820 + 60 * i, -26, 30), 0), (lev(whoosh(n, 0.55, 240, 760, 0.7, 0.9), -26), 0), (lev(squeal(n, 0.35, 820, 1240, 0.1), -36), 0.12), (cog((n, 'stop'), 520, -24), 0.47), (lev(bell(hz(('E5', 'D5', 'F5')[i]), 0.8, 'anvil', 0.6, 0.4, 0.002, 0.002, n), -34), 0.48)), 'hall', 0.2)
@sound('hotel_manager_sweep', 3, CALL + 1, fade=0.3)
def _(n, i):
    """An hour goes by at the height of the head."""
    d = (0.52, 0.58, 0.48)[i]; return inside(mix((lev(whoosh(n, d, 150, 620, 0.5, 0.75, 0.1), -18), 0), (lev(whoosh((n, 2), d * 0.8, 500, 2100, 0.55, 0.6, 0.2), -25), 0.05), (lev(bell(hz(('A4', 'G4', 'B4')[i]), 1.4, 'anvil', 1.0, 0.45, 0.003, 0.02, n), -29), d * 0.45), (cog((n, 'end'), 600, -26), d), (oak((n, 'foot'), 100, -28, 0.12), d * 0.9)), 'hall', 0.25)
@sound('hotel_manager_stamp', 2, BIG, fade=0.7)
def _(n, i):
    """Both feet and the cane at once. One hears it go out through the floor to the walls, and all the glass in the hall has something to say to it."""
    return inside(mix((oak(n, 78 - 4 * i, -15, 0.34), 0), (lev(thud((n, 'floor'), 41, 0.9, 0.85), -17), 0.005), (lev(paint(1.3, lambda t, f: (hum(f, 95 + 130 * t, 0.9) + 0.35 * hum(f, 420, 0.9)) * np.exp(-2.6 * t), n, 512), -23), 0.03), (lev(burst(n, (260, 0.9, 0.14, 1.0), (900, 0.9, 0.05, 0.4), (2600, 0.9, 0.02, 0.15)), -20), 0), (strike_(n, hz('A1'), 2.6, -26, 0.4), 0.0), (lev(crumbs(n, 26, 0.8, 500, 2300, 0.006), -33), 0.12), (drops(n, 18, 1.1, -33), 0.22)), 'hall', 0.3)
@sound('hotel_manager_ring', 3, CALL - 2, fade=0.5)
def _(n, i):
    """A little table bell between two fingers of a white glove. It is not for you."""
    f = hz(('E6', 'F6', 'E6')[i]); return inside(mix(*[(desk_bell((n, k), f * (1 + 0.002 * (k % 3)), 1.3, 0.9, -20 - 1.2 * k, 0.0003), 0.095 * k * (1 + 0.04 * (k % 2))) for k in range(5 + i % 2)], (lev(cloth(n, 0.3, 0.5), -38), 0)), 'hall', 0.3)
@sound('hotel_manager_wind', 2, CALL, fade=0.25)
def _(n, i):
    """He winds his watch: small teeth, quicker and quicker, and under them every other clock in the hall begins to doubt."""
    d = 1.42; a = works(n, d, 9, 1500 + 90 * i, -23, 34); x = T(d + 0.1); low_e = np.sin(TAU * np.cumsum(np.interp(x, [0, d], [58, 92])) / SR) * np.interp(x, [0, d * 0.9, d + 0.1], [0, 1, 0.6])
    return inside(mix((a, 0), (works((n, 2), d, 5, 640, -31, 20), 0.03), (lev(low_e, -25), 0), (lev(reverse(bell(hz(('D5', 'C#5')[i]), 1.4, 'gong', 1.2, 0.5, 0.004, 0.02, n)), -26), 0.05), (lev(paint(d, lambda t, f: (hum(f, 300 + 900 * t, 0.7)) * (t / d) ** 2, n, 512), -28), 0)), 'hall', 0.2)
@sound('hotel_manager_turn_back', 2, BIG, fade=0.9)
def _(n, i):
    """Five seconds are taken out of the air again: strokes that end before they begin, steps that go backwards, a breath that is drawn in from all sides; and a tick."""
    s = strike_(n, hz(('D2', 'C2')[i]), 1.7, -18); st = mix(*[(foot((n, k), (118, 0.8, 0.12, 1.0), (460, 0.9, 0.06, 0.5), (1700, 0.9, 0.02, 0.1)), 0.16 * k) for k in range(6)])
    return halo(mix((lev(reverse(s), -18), 0), (lev(reverse(works(n, 1.5, 26, 900, -28, 9)), -25), 0.05), (lev(reverse(st), -29), 0.4), (lev(whoosh(n, 1.6, 1500, 180, 0.85, 1.0, 0.2), -20), 0), (lev(breath(n, 1.4, 'in', 480, 1.8), -26), 0.15), (cog((n, 'tick'), 1000, -17), 1.72), (lev(thud(n, 52, 0.7, 0.8), -20), 1.72), (lev(bell(hz(('A4', 'G4')[i]), 1.8, 'glass', 1.4, 0.5, 0.004, 0.02, n), -28), 1.74)), 0.25, 'hall', 1.6)
@sound('hotel_manager_knock', 4, THING + 2, fade=0.35)
def _(n, i):
    """Knuckles on the case. It is hollow, and what hangs in it answers."""
    f = (176, 168, 184, 172)[i]; return inside(mix((lev(knock(n, f, 0.45, 0.17, 'wood', 1.0), -18), 0), (lev(burst(n, (f * 0.6, 0.8, 0.18, 1.0), (f * 2.3, 0.9, 0.06, 0.5)), -20), 0), (lev(bell(hz('D3') * (1 + 0.004 * i), 1.5, 'gong', 1.2, 0.45, 0.003, 0.008, n), -26), 0.01), (cog((n, 'c'), 900, -31), 0.09), (lev(brass(n, 1500 + 80 * i, 0.09, 0.6), -33), 0.02)), 'hall', 0.18)
@sound('hotel_manager_open', 2, CALL + 2, fade=0.6)
def _(n, i):
    """The lock gives, the little door flies round and hits the case, and all at once one hears his heart."""
    b = [(mix((cog((n, 'heart', k), (640, 520)[k % 2], -23 - k), 0), (lev(bell(hz('D3'), 1.0, 'gong', 0.8, 0.4, 0.003, 0.01, (n, k)), -27 - k), 0.01)), 0.62 + 0.25 * k) for k in range(5)]
    return inside(mix((snap(n, 1800, -19), 0), (lev(brass(n, 1250, 0.3, 0.9), -22), 0.02), (lev(squeal(n, 0.22, 700, 1150, 0.2), -31), 0.04), (lev(knock(n, 240, 0.7, 0.14, 'wood', 1.0), -18), 0.24), (lev(scatter((n, 'pane'), 9, 0.3, lambda q: bell(float(seed(q).uniform(2400, 4300)), 0.4, 'glass', 0.3, 0.6, name=q), thin=1.0), -27), 0.24), (spring_(n, 150, 1.1, -24), 0.20), (spring_((n, 2), 214, 0.9, -28), 0.34), *b, (lev(brass((n, 'tips'), 3100, 0.2, 0.8), -31), 0.5)), 'hall', 0.25)
@sound('hotel_manager_shut', 2, CALL + 1, fade=0.4)
def _(n, i):
    """And slams it, with his own hand."""
    return inside(mix((lev(squeal(n, 0.2, 1100, 720, 0.2), -31), 0), (leaf(n, 150, -17, 0.6), 0.2), (lev(scatter((n, 'pane'), 7, 0.22, lambda q: bell(float(seed(q).uniform(2400, 4300)), 0.35, 'glass', 0.25, 0.6, name=q), thin=1.0), -28), 0.2), (latch(n, 1500, -22), 0.25), (works(n, 0.7, 18, 700, -30, 8), 0.3), (lev(bell(hz('A2'), 1.4, 'gong', 1.1, 0.4, name=n), -28), 0.21)), 'hall', 0.22)
@sound('hotel_manager_hurt', 3, HURT, fade=0.5)
def _(n, i):
    """Right on the pendulum. He goes quite out of tune, and a wheel somewhere turns without meeting another."""
    f = hz(('D3', 'C3', 'E3')[i]); return inside(mix((lev(bell(f, 1.8, 'gong', 1.2, 0.9, 0.012, 0.0008, n), -17), 0), (lev(bell(f * 1.06, 1.4, 'gong', 0.9, 0.8, 0.018, 0.0008, (n, 2)), -21), 0.01), (lev(burst(n, (230, 0.9, 0.08, 1.0), (980, 0.9, 0.04, 0.6), (2900, 0.9, 0.02, 0.2)), -19), 0), (works(n, 0.5, 34, 1000, -26, 12), 0.05), (spring_(n, 190 + 30 * i, 0.7, -25), 0.04), (lev(brazen(babble(n, 1, 'old', 'he', 1.45, 0.8, ipa=('ˈʌh!', 'hˈɔː!', 'ˈɜːh!')[i]), n, -24), -25), 0.05)), 'hall', 0.22)
@sound('hotel_manager_strike', 2, HUGE - 1, fade=1.5)
def _(n, i):
    """The great clock over the hall. It is always the same hour."""
    return inside(mix((cog((n, 'warn'), 420, -28), 0), (works(n, 0.3, 20, 520, -33, 10), 0.02), (hour(n, hz('D3') * (1, 0.9995)[i], 7.0, -14), 0.34), (strike_((n, 'low'), hz('D2') * (1, 0.9995)[i], 7.0, -22, 0.6), 0.34), (drops(n, 12, 1.6, -39), 0.45)), 'hall', 0.35)
@sound('hotel_manager_count', 2, BIG, fade=1.0)
def _(n, i):
    """One hour less. Two hammers, one of which was once a judge's."""
    return inside(mix((lev(knock((n, 'gavel'), 330, 0.7, 0.12, 'wood', 1.0), -22), 0), (hour(n, hz('G3') * (1, 0.9995)[i], 3.4, -15, 3.0), 0.01), (strike_((n, 'low'), hz('G2') * (1, 0.9995)[i], 3.2, -23, 0.6), 0.01), (cog((n, 'c'), 520, -26), 0.25), (cog((n, 'd'), 640, -27), 0.5)), 'hall', 0.3)
@sound('hotel_manager_stop', 1, BIG + 1, fade=1.6)
def _(n, i):
    """The spring has run down. He ticks slower, and slower, and considers it; one more; and then there is no clock going in the whole of the house."""
    t = [0.0, 0.42, 0.88, 1.40, 2.00, 2.72, 3.62, 4.85]; return inside(mix((strike_(n, hz('D2'), 5.5, -16), 0), (works((n, 'run'), 1.6, 40, 1000, -25, 3), 0.1), (spring_(n, 130, 2.0, -22), 0.15), (spring_((n, 2), 96, 2.4, -24), 0.6), *[(mix((cog((n, k), (620, 520)[k % 2], -20 - 0.7 * k), 0), (lev(bell(hz('D3') * (1 - 0.012 * k), 1.4, 'gong', 1.0, 0.4, 0.004 + 0.002 * k, 0.01, (n, k)), -25 - 0.5 * k), 0.01)), 0.9 + q) for k, q in enumerate(t)], (lev(creak(n, 1.6, 22, 8, ((110, 8), (250, 9), (560, 10), (1150, 8)), 0.45), -26), 3.6), (lev(breath(n, 1.8, 'out', 380, 1.9), -27), 6.1), (oak(n, 80, -23, 0.3), 6.3), (lev(bell(hz('A4'), 3.0, 'celesta', 2.4, 0.5, 0.002, 0.004, n), -31), 7.4)), 'hall', 0.35)
@sound('hotel_manager_bill', 3, THING, fade=0.12)
def _(n, i): return inside(mix((lev(paper(n, 0.22, 0.9), -21), 0), (lev(whoosh(n, 0.32, 700, 2400, 0.35, 0.6, 0.3), -23), 0.04), (lev(cloth(n, 0.2, 0.3), -33), 0), (lev(paper((n, 2), 0.16, 0.8), -27), 0.12)), 'hall', 0.15)
@sound('hotel_manager_bill_cut', 3, SMALL + 2, fade=0.1)
def _(n, i): return inside(mix((lev(tear(n, 0.14, 0.4), -22), 0), (lev(whoosh(n, 0.2, 1500, 3600, 0.3, 0.5, 0.4), -25), 0), (lev(burst(n, (700, 0.9, 0.03, 1.0), (3000, 0.9, 0.012, 0.4)), -24), 0.02)), 'close', 0.25)

# ------------------------------------------------------------------------------------------------------------------ the hall, before it changes and when it does

@sound('hotel_hall_sway', 2, CALL, fade=0.6)
def _(n, i):
    """All the chandeliers lean the same way. Then the other."""
    return inside(spread(mix(*[(mix((lev(creak((n, k), 0.7, 16 + 3 * k, 26, ((230, 9), (520, 10), (1150, 9)), 0.4), -24 - k), 0), (lev(chain((n, k), 0.6, 8, 2100), -27 - k), 0.05), (drops((n, k), 14, 0.8, -26 - k), 0.12), (lev(whoosh((n, k), 0.8, 110, 260, 0.5, 1.0, 0.05), -24), 0)), 0.72 * k) for k in range(3)]), n), 'hall', 0.4)
@sound('hotel_hall_turn', 2, BIG + 1, fade=1.0)
def _(n, i):
    """Floor and ceiling change places, with everybody who is between them."""
    d = 1.9; return inside(spread(mix((lev(paint(d, lambda t, f: (hum(f, 70 + 60 * np.sin(math.pi * t / d), 1.0) + 0.5 * hum(f, 260 + 380 * np.sin(math.pi * t / d), 0.9)) * np.sin(math.pi * np.clip(t / d, 0, 1)) ** 0.7, n, 1024), -16), 0), (lev(whoosh(n, d, 130, 720, 0.55, 1.0), -19), 0), (lev(creak(n, 1.4, 11, 30, ((95, 8), (210, 9), (480, 9), (1050, 8)), 0.45), -23), 0.2), (drops(n, 40, 1.4, -27), 0.5), (lev(thud(n, 40, 1.2, 0.85), -17), d - 0.25), (oak(n, 70, -22, 0.3), d - 0.2), (lev(crumbs(n, 24, 0.8, 500, 2300, 0.006), -33), d - 0.1)), n), 'hall', 0.35)
@sound('hotel_hall_flicker', 2, THING + 2, fade=0.4)
def _(n, i):
    """A hundred lamps think of something else at once."""
    d = 1.7; g = np.where(wander(d, 0.045, (n, 'gate')) > 0.46, 1.0, 0.12) * line(d, (0, 0.3), (0.3, 1), (d, 0.6)); x = np.stack([fit(q, int(SR * d)) for q in lamps(n, d, 100.0, 0.8) + 0.7 * lamps((n, 2), d, 105.6, 0.7)])
    return inside(mix((lev(x * g, -21), 0), (lev(spread(scatter((n, 'c'), 12, d, lambda q: tick(q, 1500, 7500, 0.004), thin=1.0), n), -28), 0), (lev(spread(reverse(bell(hz('E5'), 1.0, 'glass', 0.8, 0.4, name=n)), n), -34), 0.6)), 'hall', 0.3)
@sound('hotel_hall_pipes', 2, CALL, fade=0.6)
def _(n, i):
    """Somewhere under the floor somebody has opened a main."""
    d = 1.8; g = ring(noise(d, n, 60, 2600, 0.5), 98 + 6 * i, 14) + 0.7 * ring(noise(d, (n, 2), 60, 2600, 0.5), 164, 16) + 0.3 * ring(noise(d, (n, 3), 60, 2600), 392, 18); x = T(d)
    return inside(mix((lev(g * np.interp(x, [0, 0.5, d], [0.2, 1, 0.5]) * (1 + 0.5 * np.sin(TAU * 7 * x)), -20), 0), (lev(squeal(n, 0.9, 190, 142, 0.35), -25), 0.2), *[(mix((lev(knock((n, k), 205 - 18 * k, 0.7, 0.16, 'wood', 0.8), -21), 0), (lev(bell(330 - 30 * k, 0.8, 'anvil', 0.5, 0.4, name=(n, k)), -26), 0)), 0.15 + 0.34 * k) for k in range(4)], (lev(bubbles(n, 1.2, 16, 180, 640), -27), 0.6)), 'hall', 0.35)
@sound('hotel_hall_fill', 1, CALL + 1, fade=0.8)
def _(n, i):
    """And here it comes, over all of the floor at once."""
    d = 3.0; w = line(d, (0, 0), (0.35, 1.0), (1.6, 0.8), (d, 0.15)); return inside(mix((lev(both(lambda s: paint(d, lambda t, f: curve(f, (60, -10), (150, -2), (380, 0), (900, -4), (2200, -10), (6000, -20)), (n, s), 1024)) * w, -18), 0), (lev(both(lambda s: pour((n, s), d, 210, 520)) * w, -23), 0), (lev(spread(splash(n, 1.1, 0.8), n), -21), 0.05), (lev(spread(bubbles(n, 2.2, 22, 200, 900), n), -28), 0.5), (lev(both(lambda s: wind((n, s), d, 240, 0.4, 0.6)) * w, -28), 0)), 'hall', 0.3)
@sound('hotel_hall_glass', 2, CALL, fade=0.8)
def _(n, i):
    """A wet finger goes round the rim of the whole hall."""
    f = (('A4', 'E5', 'Bb5'), ('G4', 'D5', 'G#5'))[i]; return halo(spread(mix(*[(lev(reverse(bell(hz(q), 1.7, 'glass', 1.6, 0.5, 0.004, 0.1, (n, k))), -23 - 2 * k), 0.10 * k) for k, q in enumerate(f)], *[(lev(bell(hz(q) * 1.003, 1.6, 'glass', 1.3, 0.5, 0.006, 0.02, (n, 'b', k)), -28 - 2 * k), 1.62) for k, q in enumerate(f)], (drops(n, 10, 1.5, -36), 0.2)), n), 0.25, 'glass', 1.4)
@sound('hotel_hall_crack', 2, CALL, fade=0.4)
def _(n, i):
    """Marble has a voice, and uses it once."""
    r = seed(n); return inside(mix(*[(lev(burst((n, k), (240, 0.9, 0.06, 0.8), (900, 0.9, 0.035, 1.0), (2600, 0.9, 0.015, 0.7), (6000, 0.9, 0.006, 0.3)), -18 - float(r.uniform(0, 7))), float(np.sort(r.uniform(0, 1.0, 9))[k])) for k in range(9)], (lev(creak(n, 1.1, 22, 50, ((180, 9), (420, 10), (980, 10), (2100, 9)), 0.45), -22), 0), (lev(crumbs(n, 30, 1.1, 600, 3400, 0.007), -29), 0.1), (lev(thud(n, 54, 0.5, 0.8), -22), 0.05)), 'hall', 0.25)
@sound('hotel_hall_fall', 2, BIG, fade=1.2)
def _(n, i):
    """A thirteenth of the floor goes. One hears it for a while, and then not any more."""
    r = seed(n); return inside(mix((lev(paint(2.2, lambda t, f: (hum(f, 85, 1.0) + 0.6 * hum(f, 320, 1.0) + 0.25 * hum(f, 1300, 0.9)) * np.exp(-1.5 * t), n, 1024), -17), 0), (lev(thud(n, 44, 1.0, 0.85), -17), 0), *[(lev(knock((n, k), float(r.uniform(150, 520)), 0.6, 0.12, 'wood', 1.0), -21 - 0.5 * k), float(r.uniform(0, 1.3)) + 0.03 * k) for k in range(16)], (lev(crumbs(n, 70, 2.0, 400, 3000, 0.008), -24), 0.05), (lev(whoosh(n, 2.2, 420, 70, 0.3, 1.0), -24), 0.5), (lev(lp(splash((n, 'far'), 1.0, 0.6), 420, 1), -36), 2.9)), 'hall', 0.35)
@sound('hotel_hall_return', 2, CALL - 2, fade=0.5)
def _(n, i):
    """And comes up again out of the dark, tile by tile, each into its own place."""
    r = seed(n); a = mix((lev(crumbs(n, 60, 1.5, 400, 2800, 0.008), -25), 0), (lev(paint(1.6, lambda t, f: (hum(f, 95, 1.0) + 0.5 * hum(f, 360, 1.0)) * np.exp(-2.2 * t), n, 1024), -22), 0)); return inside(mix((reverse(a), 0), *[(lev(knock((n, k), float(r.uniform(420, 900)), 0.6, 0.05, 'wood', 0.6), -25), 0.4 + 0.095 * k) for k in range(13)], (lev(bell(hz(('D5', 'E5')[i]), 1.6, 'celesta', 1.3, 0.5, 0.002, 0.004, n), -28), 1.65)), 'hall', 0.3)
@sound('hotel_hall_applause', 1, CALL + 1, fade=2.5)
def _(n, i):
    """They have waited for this for a very long time. Those by the floor are heard hand by hand, and those in the gallery all at once."""
    d = 7.0; w = line(d, (0, 0), (0.7, 0.85), (1.6, 1.0), (3.6, 1.0), (5.4, 0.5), (d, 0.0))
    near = both(lambda s: grains(d, 260, lambda r, t: burst((n, s, round(t, 3)), (float(r.uniform(900, 1700)), 0.6, 0.012, 1.0), (float(r.uniform(2100, 3300)), 0.7, 0.008, 0.8), (5200, 0.9, 0.004, 0.32)) * float(0.15 + r.exponential(0.45)), (n, s, 'claps')))
    far = both(lambda s: grains(d, 390, lambda r, t: burst((n, s, 'far', round(t, 3)), (float(r.uniform(700, 1300)), 0.7, 0.02, 1.0)) * float(0.2 + r.exponential(0.3)), (n, s, 'far')))
    return inside(mix((lev(near * w, -19), 0), (lev(far * w, -25), 0)), 'hall', 0.25)

# ------------------------------------------------------------------------------------------------------------------ the airs

@sound('air_hotel_night', 1, AIR - 6, **HOW)
def _(n, i):
    """After lights out. No lamp hums. A pipe ticks as it cools, a clock goes in another room, and everybody breathes."""
    d = 44 + S; pipe_ = strewn((n, 'pipe'), d, 0.28, lambda k, r: brass(k, float(r.uniform(420, 900)), 0.12, 0.5) * float(r.uniform(0.2, 1.0))); clock = np.zeros((2, int(SR * d))); step_ = 1.0
    for k in range(int(d / step_)):
        x = lp(knock((n, 'c', k % 2), (980, 860)[k % 2], 0.5, 0.03, 'wood', 0.3), 1100, 1); a = int(SR * k * step_); m = min(len(x), clock.shape[1] - a); clock[0, a:a + m] += x[:m] * 0.6; clock[1, a:a + m] += x[:m]
    return mix((lev(bed_(n, d, (38, -8), (70, 0), (130, -2), (280, -12), (620, -26), (2000, -46), slow=8.0, sway=0.3), -31), 0), (lev(asleep(n, d, 5, 520), -39), 0), (lev(clock, -46), 0), (lev(inside(pipe_, 'hall', 0.5)[:, :int(SR * d)], -45), 0), (lev(gale(n, d, 150, 0.4, 0.6, 7.0, 0.05), -39), 0), (lev(hold(hz('D2'), d, n, 'm', 5, 0.05, 22, 0.9), -39), 0), d=d)
@sound('air_hotel_luggage', 1, AIR - 6, **HOW)
def _(n, i):
    """Leather on all sides. It gives, now and then, as it does overnight; and in one of the cases something is still going."""
    d = 40 + S; give = strewn((n, 'give'), d, 0.32, lambda k, r: creak((k, 'hide'), float(r.uniform(0.3, 0.8)), float(r.uniform(16, 34)), float(r.uniform(22, 48)), ((290, 5), (640, 6), (1350, 6)), 0.5) * float(r.uniform(0.3, 1.0))); case = np.zeros((2, int(SR * d)))
    for k in range(int(d / 0.4)):
        x = lp(tick((n, 'alarm', k % 4), 900, 2600, 0.006), 1500, 1); a = int(SR * 0.4 * k); m = min(len(x), case.shape[1] - a); case[0, a:a + m] += x[:m]; case[1, a:a + m] += 0.4 * x[:m]
    return mix((lev(bed_(n, d, (45, -6), (90, 0), (190, -2), (420, -14), (900, -30), (3000, -52), slow=7.0, sway=0.2), -33), 0), (lev(give, -41), 0), (lev(case * (0.4 + 0.6 * wander(d, 6.0, (n, 'near'))), -48), 0), (lev(both(lambda s: paint(d, lambda t, f: hum(f, 420, 0.9), (n, s, 'wool'), 1024) * wander(d, 1.6, (n, s, 'stir')) ** 2.4), -41), 0), (lev(hold(hz('C2'), d, n, 'm', 5, 0.05, 20, 0.9), -41), 0), d=d)
@sound('air_hotel_yesterday', 1, AIR - 4, **HOW)
def _(n, i):
    """The corridor of last night, played backwards. Whoever coughed is about to."""
    d = 42 + S; m = int(SR * d); a = fit(asleep(n, d, 6), m); g = both(lambda s: reverse(wind((n, s), d, 210, 0.45, 0.55, 5.5, 0.10, s))); steps = strewn((n, 'was'), d, 0.35, lambda k, r: reverse(foot(k, (118, 0.8, 0.12, 1.0), (460, 0.9, 0.06, 0.5))) * float(r.uniform(0.2, 1.0)))
    return mix((lev(bed_(n, d, (40, -12), (74, -3), (130, 0), (260, -7), (560, -19), (1600, -36), (6000, -56), slow=7.0, sway=0.35), -32), 0), (lev(g, -36), 0), (lev(a[..., ::-1], -37), 0), (lev(inside(steps, 'far', 0.7)[:, :m], -42), 0), (lev(inside(bowls(n, d, ('E5', 'B4', 'D5', 'A4'), 9, 'glass'), 'sky', 0.7)[:, :m][..., ::-1], -42), 0), (lev(hold(hz('E2'), d, n, 'u', 5, 0.08, 21, 0.9), -39), 0), (lev(hold(hz('B2'), d, (n, 2), 'u', 4, 0.08, 14, 0.9, 0.5), -43), 0), d=d)
@sound('air_hotel_home', 1, AIR - 5, **HOW)
def _(n, i):
    """The house has listened at one's own door. There is the stove, there the rain on one's own roof, there the board by the bed; and all of it is a very little too slow."""
    d = 40 + S; m = int(SR * d); fire_ = both(lambda s: stretch(fire((n, s), d * 0.8, 6, 0.6, 0.05), 1.25, name=(n, s))); fire_ = np.stack([fit(c, m) for c in fire_]); roof = both(lambda s: paint(d, lambda t, f: curve(f, (90, -8), (260, 0), (700, -4), (1700, -14), (5000, -30)), (n, s, 'roof'), 1024) * (0.7 + 0.3 * wander(d, 2.4, (n, s, 'squall'))))
    board = strewn((n, 'board'), d, 0.10, lambda k, r: creak(k, 0.5, 30, 44, ((240, 9), (560, 10), (1220, 9)), 0.4) * float(r.uniform(0.4, 1.0)))
    return mix((lev(fire_, -36), 0), (lev(roof, -38), 0), (lev(bed_(n, d, (48, -4), (100, 0), (220, -6), (600, -22), (2500, -44), slow=6.0, sway=0.2), -34), 0), (lev(inside(board, 'room', 0.4)[:, :m], -43), 0), (lev(hold(hz('F2'), d, n, 'm', 5, 0.05, 18, 0.8), -41), 0), (lev(hold(hz('B2'), d, (n, 2), 'm', 4, 0.05, 23, 1.0, 0.4), -45), 0), d=d)
@sound('air_hotel_hall', 1, AIR - 3, **HOW)
def _(n, i):
    """A hall as round as a dial, with its lamps lit. Under the floor the works go, slowly, and overhead the glass is never quite still."""
    d = 44 + S; m = int(SR * d); w = np.zeros((2, m))
    for k in range(int(d / 0.5)):
        x = mix((thud((n, 'beat', k % 2), (58, 50)[k % 2], 0.3, 0.8), 0), (0.5 * knock((n, 'beat', k % 2), (250, 210)[k % 2], 0.3, 0.12, 'wood', 0.9), 0.01)); a = int(SR * 0.5 * k); q = min(len(x), m - a); w[0, a:a + q] += x[:q] * (1, 0.5)[k % 2]; w[1, a:a + q] += x[:q] * (0.5, 1)[k % 2]
    return mix((lev(bed_(n, d, (40, -10), (76, -1), (160, 0), (380, -10), (1100, -25), (4500, -46), slow=7.0, sway=0.25), -31), 0), (lev(np.stack([lp(c, 320, 1) for c in w]), -37), 0), (lev(inside(strewn((n, 'glass'), d, 0.8, lambda k, r: bell(float(r.uniform(2300, 4800)), 0.8, 'crystal', 0.6, 0.5, name=k) * float(r.uniform(0.1, 1.0))), 'hall', 0.6)[:, :m], -46), 0), (lev(lamps(n, d, 100.0, 0.35), -43), 0), (lev(hold(hz('D2'), d, n, 'o', 6, 0.05, 22, 0.8), -36), 0), (lev(hold(hz('A2'), d, (n, 2), 'o', 5, 0.05, 14.7, 0.9, 0.3), -40), 0), d=d)

# ------------------------------------------------------------------------------------------------------------------ what is played

TICK = 0.5                                                                                # seconds: a beat of the pendulum, ten ticks of the game
def clockwork(p, n, a, b, g=1.0, half=False):
    """Tick and tock, one to a beat, and lighter ones between them."""
    for k in range(a, b):
        q = k % 13; p.put('clock', add(tick((n, 't', k % 2), 2200, 9000, 0.003), knock((n, 'k', k % 2), (980, 820)[k % 2], 0.6, 0.03, 'wood', 0.2) * 0.35), p.sec(k), g * (1.0 if q == 0 else 0.8 if k % 2 == 0 else 0.6), 0.3 if k % 2 else -0.3)
        if half: p.put('clock', tick((n, 'h', k % 3), 3000, 10000, 0.0025), p.sec(k + 0.5), g * 0.4, 0.5 if k % 2 else -0.5)
def thirteen(*q, a=0.95, b=0.55, end=None):
    """A line of thirteen: three bars of a waltz, and one with a beat too many. q: four pairs of a bass note and the chord over it; end: what the beat too many falls to, if it is not that chord once more."""
    out = []
    for k, (x, y) in enumerate(q):
        out += [f'{x}:1:{a}', f'{y}:1:{b}', f'{y}:1:{b - 0.08:.2f}'] + ([f'{end or y}:1:{b + 0.12:.2f}'] if k == 3 else [])
    return ' '.join(out)
def late(t, last):
    """A line of the lullaby, and one beat over: that is the clock's."""
    return t + ' ' + last

@sound('mus_hotel_manager_reception', 1, BIG - 1, top=0.75, **SONG)
def _(n, i):
    """Mr Thirteen Receives. A waltz, as one ought to begin; but every fourth bar has a beat over, and it is always he who comes down on it."""
    p = Page(n, 120, 0.0, 0.005, loop=104); am = thirteen(('A2', 'C4+E4'), ('E2', 'C4+E4'), ('A2', 'C4+E4'), ('E2', 'B3+E4')); f = thirteen(('F2', 'A3+C4'), ('C3', 'A3+C4'), ('D3', 'A3+F4'), ('E2', 'A3+D4'), end='G#3+D4'); dm = thirteen(('D3', 'A3+F4'), ('A2', 'A3+F4'), ('Bb2', 'F3+D4'), ('E2', 'A3+D4'), end='G#3+D4'); e = thirteen(('E2', 'G#3+D4'), ('B2', 'G#3+D4'), ('E2', 'G#3+E4'), ('E2', 'G#3+E4'))
    b = [am, am, f, dm, am, f, dm, e]; p.play('bass', stab(0.8), ' '.join(b), 0, spreadn=0.2).play('bass', hrp, ' '.join(b), 0, g=0.9)
    p.play('box', box, late(T1, 'E5:1:0.5'), 13, 12, 0.9, 0.25).play('box', box, late(T2, '-:1'), 26, 12, 0.9, 0.25).play('bows', stab(1.1), late(T3, 'B4:1'), 39, g=1.0, pan=-0.2).play('bows', bow(1.0, 0.05, 0.25, 5), late(T1, 'E5:1') + ' ' + late(T2, 'C5:1'), 52, g=1.1, pan=-0.1, spreadn=0.4).play('bows', bow(0.9, 0.05, 0.25, 5), late(T3, 'B4:1') + ' ' + late('E5:1 D5:1 B4:1 G#4:2 B4:1 D5:1 E5:1 F5:1 E5:3', 'E5:1'), 78, g=1.1, pan=-0.1)
    p.play('low', bow(0.8, 0.08, 0.3, 5), 'A3:6 G3:3 E3:4 F3:6 A3:3 A3:3 G#3:1 D3:6 F3:3 E3:4 E3:6 G#3:3 B3:4', 52, g=0.9, pan=0.25).play('box', cel, '- - - - - - - - - - - - E6:1:0.7 - - - - - - - - - - - - C6:1:0.7 - - - - - - - - - - - - B5:1:0.7 - - - - - - - - - - - - E6:1:0.8', 52, pan=0.4)
    for k in range(8):
        p.put('bell', tol(hz('A2') if k != 7 else hz('E2'), 3.0, 0.8, (n, k % 4)), p.sec(13 * k + 12), 1.0, 0.0)
        for q, g in ((0, 1.0), (3, 0.5), (6, 0.6), (9, 0.6), (12, 1.1)) if k >= 2 else ((0, 0.8), (12, 1.0)): p.put('drum', drum((n, q), 55, g, 0.4), p.sec(13 * k + q))
    clockwork(p, n, 0, 104, 1.0); return p.done(dict(bass=(-19, 'hall', 0.2), bows=(-18, 'hall', 0.3), low=(-22, 'hall', 0.3), box=(-23, 'hall', 0.35), bell=(-21, 'hall', 0.35), drum=(-19, 'hall', 0.2), clock=(-28, 'hall', 0.2)), 104, 5.0, 0.0, 0.5)

@sound('mus_hotel_manager_reckoning', 1, BIG, top=0.72, **SONG)
def _(n, i):
    """The Reckoning. The tune stands on its head, a choir reads out the items, and every second line is played from its end to its beginning."""
    p = Page(n, 120, 0.0, 0.005, loop=104); o = lambda a, b, c: f'{a}:.5:1.0 {a}:.5:.55 {b}:.5:.8 {a}:.5:.55 {c}:.5:.85 {a}:.5:.55'; row = lambda a, b, c, d: ' '.join((o(a, b, c), o(a, b, c), o(a, c, b), o(a, b, c), f'{d}:.5:1.0 {a}:.5:.9'))
    dm, bb, gm, a7 = row('D2', 'F2', 'A2', 'C#3'), row('Bb1', 'D2', 'F2', 'A2'), row('G2', 'Bb2', 'D3', 'F3'), row('A1', 'C#2', 'E2', 'G2'); b = [dm, dm, bb, a7, dm, gm, bb, a7]; p.play('ost', stab(0.95), ' '.join(b), 0, spreadn=0.2).play('ost', stab(0.8), ' '.join(b), 0, 12, 0.55, 0.2)
    turned = 'A4:1 F4:1 A4:1 Bb4:2 D5:1 F5:1 D5:1 C5:1 A4:3 A4:1'; turned2 = 'A4:1 F4:1 E4:1 F4:2 A4:1 Bb4:1 C#5:1 Bb4:1 C#5:3 C#5:1'; p.play('choir', sing('o', 0.08, 0.35, 6, 0.05), turned + ' ' + turned2, 26, g=1.1, pan=-0.1).play('choir', sing('a', 0.08, 0.35, 6, 0.05), turned + ' D5:2 Bb4:1 G4:2 D5:1 Bb4:2 A4:1 G4:3 D5:1 ' + turned2 + ' E5:2 C#5:1 A4:2 E5:1 G5:2 F5:1 E5:3 C#5:1', 52, g=1.2, pan=-0.1)
    p.play('low', sing('o', 0.1, 0.5, 5, 0.06), 'D3+A3:12 -:1 Bb2+F3:12 -:1 D3+A3:12 -:1 G2+D3:12 -:1 Bb2+F3:12 -:1 A2+E3:12 -:1', 26, g=0.9, spreadn=0.5).play('back', back, 'D6:3:0.9 A5:3:0.9 F6:3:0.9 E6:4:0.9', 13, ends=True, pan=0.4).play('back', back, 'D6:3:0.9 A5:3:0.9 F6:3:0.9 E6:4:0.9 Bb5:3:0.9 D6:3:0.9 F6:3:0.9 E6:4:0.9', 65, ends=True, pan=0.4).play('trem', bow(1.1, 0.4, 0.6, 5), 'A5:12 -:1 Bb5:12 -:1 A5+D6:12 -:1 A5+C#6:12 -:1', 52, g=0.9, spreadn=0.5)
    for k in range(8):
        p.put('bell', tol(hz(('D2', 'D2', 'Bb1', 'A1', 'D2', 'G2', 'Bb1', 'A1')[k]) * 2, 3.0, 0.9, (n, k % 4)), p.sec(13 * k), 1.0, 0.0)
        for q in range(13): p.put('drum', drum((n, q % 4), 54, (1.0, 0.35, 0.55, 0.8, 0.35, 0.55, 0.8, 0.35, 0.55, 0.8, 0.4, 0.6, 1.1)[q], 0.35), p.sec(13 * k + q))
        if k % 2: s = reverse(drum((n, 'rev'), 60, 1.0, 0.8)); p.put('rev', s, p.sec(13 * k + 13) - len(s) / SR, 1.0); w = whoosh((n, k), 1.4, 1400, 240, 0.85, 1.0, 0.2); p.put('rev', w, p.sec(13 * k + 13) - 1.4, 0.7, 0.4)
    clockwork(p, n, 0, 104, 1.0, True); return p.done(dict(ost=(-18, 'hall', 0.2), choir=(-18, 'crypt', 0.35), low=(-22, 'crypt', 0.35), trem=(-26, 'hall', 0.4), back=(-25, 'hall', 0.5), bell=(-22, 'crypt', 0.3), drum=(-18, 'hall', 0.22), rev=(-26, 'hall', 0.3), clock=(-27, 'hall', 0.2)), 104, 5.0, 0.0, 0.45)

@sound('mus_hotel_manager_checkout', 1, BIG + 1, top=0.7, **SONG)
def _(n, i):
    """Check-out Time. There are thirteen steps down from D to D, one to a beat, and then one is at the bottom and it begins again."""
    p = Page(n, 120, 0.0, 0.004, loop=104); names_ = ['D3', 'C#3', 'C3', 'B2', 'Bb2', 'A2', 'G#2', 'G2', 'F#2', 'F2', 'E2', 'Eb2', 'D2']; down = ' '.join(f'{q}:1:{1.0 if k in (0, 3, 6, 9, 12) else 0.75}' for k, q in enumerate(names_)); p.play('steps', stab(1.1), ' '.join([down] * 8), 0, spreadn=0.1).play('steps', stab(0.9), ' '.join([down] * 8), 0, -12, 0.9).play('steps', organ, ' '.join([down] * 6), 26, g=0.35)
    run = ' '.join(f'{a}:.5:0.9 {b}:.5:0.6' for a, b in (('D4', 'A4'), ('D4', 'A4'), ('D4', 'A4'), ('D4', 'G#4'), ('D4', 'G4'), ('C#4', 'G4'), ('D4', 'F4'), ('D4', 'G4'), ('D4', 'A4'), ('D4', 'A4'), ('E4', 'G#4'), ('Eb4', 'A4'), ('D4', 'A4'))); p.play('ost', stab(1.0), ' '.join([run] * 7), 13, 12, 0.8, 0.2)
    p.play('choir', sing('a', 0.07, 0.3, 6, 0.05), 'D5:1 F5:1 D5:1 C5:2 Bb4:1 G4:1 Bb4:1 C5:1 D5:3 D5:1 D5:1 F5:1 G5:1 F5:2 D5:1 C5:1 Bb4:1 C5:1 Bb4:3 A4:1', 26, g=1.2, pan=-0.1).play('choir', sing('a', 0.07, 0.3, 7, 0.05), 'D5+A5:3 D5+G#5:3 D5+G5:3 C#5+G5:3 C#5+E5:1 D5+F5:3 D5+G5:3 D5+Bb5:3 C#5+A5:3 A5:1', 52, g=1.1, spreadn=0.4).play('choir', sing('a', 0.07, 0.3, 7, 0.05), 'D5:1 F5:1 D5:1 C5:2 Bb4:1 G4:1 Bb4:1 C5:1 D5:3 F5:1 G5:1 Bb5:1 A5:1 G5:2 F5:1 E5:1 D5:1 E5:1 C#5:3 A5:1', 78, g=1.25, pan=-0.1)
    p.play('trem', bow(1.2, 0.3, 0.5, 6), 'D5+A5:12 -:1 Eb5+A5:12 -:1 D5+G#5:12 -:1 E5+Bb5:12 -:1', 52, g=0.9, spreadn=0.5)
    for k in range(8):
        p.put('bell', tol(hz('D3'), 2.6, 1.0, (n, k % 2)), p.sec(13 * k), 1.0, 0.0); p.put('bell', tol(hz('Eb3'), 2.0, 0.7, (n, 'b')), p.sec(13 * k + 12), 0.7, 0.3)
        for q in range(13): p.put('drum', drum((n, q % 4), 50 + (12 - q) * 1.5, (1.0, 0.6, 0.6, 0.9, 0.6, 0.6, 0.9, 0.6, 0.6, 0.9, 0.7, 0.8, 1.15)[q], 0.32), p.sec(13 * k + q))
        for q in range(4) if k >= 2 else (): p.put('drum', drum((n, 'r', q), 72 + 5 * q, 0.4 + 0.12 * q, 0.2), p.sec(13 * k + 12 + 0.25 * q))
        for q in range(13): p.put('gavel', knock_((n, q % 3)), p.sec(13 * k + q + 0.5), 0.9 if q % 3 == 0 else 0.5, 0.4 if q % 2 else -0.4)
    clockwork(p, n, 0, 104, 1.2, True); return p.done(dict(steps=(-17, 'hall', 0.2), ost=(-23, 'hall', 0.25), choir=(-18, 'crypt', 0.35), trem=(-25, 'hall', 0.4), bell=(-21, 'crypt', 0.3), drum=(-17, 'hall', 0.22), gavel=(-29, 'hall', 0.2), clock=(-26, 'hall', 0.2)), 104, 5.0, 0.0, 0.45)

@sound('mus_hotel_waltz_hall', 1, TUNE + 5, **SONG)
def _(n, i):
    """The Thirteenth Hour. The whole of the lullaby in its best clothes, for as many as there are columns: a carpet of plucked strings, bows, a celesta in the chandeliers, voices from the gallery. It lasts for as long as a dance does; and everybody in the hall would rather it did not end."""
    p = Page(n, 138.4, 0.02, 0.012).ease(48, 96, 138)
    one = [('A2', 'C4+E4'), ('E2', 'B3+E4'), ('F2', 'A3+C4'), ('C3', 'G3+C4'), ('C3', 'G3+E4'), ('G2', 'B3+D4'), ('F2', 'A3+D4'), ('C3', 'E3+C4'), ('F2', 'A3+C4'), ('E2', 'G#3+D4'), ('A2', 'C4+E4'), ('E2', 'A3+D4')]
    two = [('F2', 'A3+C4'), ('F2', 'Ab3+C4'), ('E2', 'G3+C4'), ('A2', 'G3+C#4'), ('D3', 'F3+A3'), ('G2', 'F3+B3'), ('C3', 'E3+G3'), ('C3', 'E3+Bb3'), ('F2', 'A3+C4'), ('F#2', 'A3+C4'), ('G2', 'C4+E4'), ('G#2', 'B3+D4')]
    w = lambda *q: oom(*q, a=0.85, b=0.45); p.play('pizz', hrp, ' '.join((w(*one), w(*one), w(*two), w(*one))), 0, spreadn=0.25).play('pizz', stab(0.4), ' '.join((w(*one), w(*one), w(*two), w(*one))), 0, g=0.6, spreadn=0.25)
    p.play('bows', bow(0.85, 0.12, 0.5, 6), TUNE_, 0, g=0.9, pan=-0.1, spreadn=0.4).play('cel', cel, '- - - E6:1:0.5 G6:1:0.45 - - - - B5:1:0.5 D6:1:0.45 - - - - G5:1:0.5 C6:1:0.5 E6:1:0.45 - - - - - - - - - C6:1:0.5 E6:1:0.5 A6:1:0.45 - - - E6:1:0.5 D6:1:0.5 B5:1:0.45', 0, pan=0.35)
    p.play('bows', bow(1.0, 0.10, 0.5, 6), TUNE_, 36, 12, 0.75, -0.1, 0.4).play('bows', bow(0.8, 0.12, 0.5, 6), TUNE_, 36, 0, 0.8, 0.15, 0.3).play('hum', sing('o', 0.4, 0.9, 6, 0.06), 'C4+E4:3 B3+E4:3 A3+C4:3 G3+C4:3 G3+E4:3 G3+D4:3 A3+D4:3 G3+C4:3 A3+C4:3 G#3+D4:3 C4+E4:3 A3+D4:3', 36, g=0.8, spreadn=0.6)
    p.play('cello', bow(0.8, 0.15, 0.6, 5), 'A4:2 G4:1 F4:2 D4:1 G4:2 E4:1 C#4:1 E4:1 G4:1 F4:1 A4:1 C5:1 B4:2 G4:1 G4:2 E4:1 E4:1 G4:1 Bb4:1 A4:2 C5:1 C5:2 A4:1 G4:2 E4:1 D4:2 E4:1', 72, g=1.0, pan=0.2).play('hum', sing('u', 0.5, 1.0, 6, 0.08), 'C5:3 C5:3 C5:3 C#5:3 D5:3 B4:3 G4:3 Bb4:3 A4:3 C5:3 C5:3 B4:3', 72, g=0.8, spreadn=0.6).play('cel', cel, '- - - - - - B5:1:0.5 D6:1:0.5 - - - - - - - D6:1:0.5 B5:1:0.5 - - - - - - - - - E6:1:0.5 - - - - - - B5:1:0.5 D6:1:0.5 E6:1:0.5', 72, pan=0.35)
    end = T1 + ' ' + T2 + ' A4:1 C5:1 E5:1 D5:2 B4:1 A4:6'; p.play('bows', bow(1.05, 0.08, 0.6, 7), end, 108, 12, 0.8, -0.1, 0.4).play('bows', bow(0.9, 0.08, 0.6, 7), end, 108, 0, 0.9, 0.1, 0.4).play('hum', sing('a', 0.3, 0.8, 7, 0.05), 'C4+E4:3 B3+E4:3 A3+C4:3 G3+C4:3 G3+E4:3 G3+D4:3 A3+D4:3 G3+C4:3 A3+C4:3 G#3+D4:3 C4+E4+A4:6', 108, g=0.9, spreadn=0.6).play('cel', cel, 'E6:1:0.5 -:2 B5:1:0.5 -:2 C6:1:0.5 -:2 G5:1:0.5 -:2 E6:1:0.5 -:2 D6:1:0.5 -:2 D6:1:0.5 -:2 C6:1:0.5 -:2 C6:1:0.5 -:2 B5:1:0.5 -:2 A5:1:0.5 C6:1:0.5 E6:1:0.5 A6:3:0.5', 108, pan=0.35)
    for k in range(47): p.put('drum', drum((n, k % 4), 58, 0.8 if k % 4 == 0 else 0.5, 0.3), p.sec(3 * k), 0.8)
    for k in (0, 36, 72, 108): p.put('sway', shimmer((n, k), 2.0) if False else lp(whoosh((n, k), 1.6, 900, 2400, 0.6, 0.8, 0.3), 5000, 1), p.sec(k) - 1.0 if k else 0.0, 0.8, 0.0)
    return p.done(dict(pizz=(-21, 'hall', 0.35), bows=(-19, 'hall', 0.45), cello=(-21, 'hall', 0.45), hum=(-26, 'hall', 0.6), cel=(-28, 'hall', 0.55), drum=(-25, 'hall', 0.3), sway=(-38, 'hall', 0.4)), 144, 3.0, 0.0, 0.7)

@sound('mus_hotel_yesterday', 1, TUNE - 3, **SONG)
def _(n, i):
    """Yesterday Evening. Somebody sat at the piano here last night, and now it is played again, from the last note to the first. Once, in the middle, it goes the right way round, and one very nearly remembers."""
    p = Page(n, 60, 0.05, 0.02).ease(12, 24, 36, 48, 60, 72); rev = lambda f, s, v, q: reverse(pno(f, min(s, 2.2), v, q)) * line(max(2.4, min(s, 2.2) + 1.8), (0, 0), (0.3, 1), (max(2.4, min(s, 2.2) + 1.8), 1)); turn = lambda t: ' '.join(reversed(t.split()))
    p.play('was', rev, turn(T2), 4, g=1.0, ends=True, pan=0.15).play('was', rev, turn(T1), 16, g=1.0, ends=True, pan=-0.15).play('bass', far_pno, 'A1:6:0.8 F1:6:0.8 C2:6:0.8 E1:6:0.8', 4).play('pad', sing('u', 1.6, 2.4, 5, 0.10), 'C4+E4:6 A3+C4:6 G3+C4:6 G3+B3:6', 4, g=0.8, spreadn=0.5)
    p.play('is', pno, T1 + ' ' + T3, 30, g=1.2, pan=0.1).play('is', pno, 'A2:1:0.5 E3:1:0.4 C4:1:0.4 E2:1:0.5 B2:1:0.4 G3:1:0.4 F2:1:0.5 C3:1:0.4 A3:1:0.4 C3:1:0.5 G3:1:0.4 E4:1:0.4 F2:1:0.5 C3:1:0.4 A3:1:0.4 E2:1:0.5 B2:1:0.4 D4:1:0.4 A2:1:0.5 E3:1:0.4 C4:1:0.4 A2:1:0.5 E3:2:0.4', 30, spreadn=0.1).play('glass', gls, '-:3 E6:3:0.5 -:3 B5:3:0.5 -:3 D6:3:0.5 -:3 A5:3:0.5', 30, pan=-0.45)
    p.play('was', rev, turn(T3), 56, g=0.9, ends=True, pan=0.15).play('was', rev, turn('E5:1 G5:1 E5:1 D5:2 C5:1 A4:3'), 68, g=0.8, ends=True, pan=-0.15).play('bass', far_pno, 'F1:6:0.8 E1:6:0.8 A1:9:0.8', 56).play('pad', sing('u', 1.6, 2.4, 5, 0.10), 'A3+C4:6 G#3+B3:6 A3+C4:9', 56, g=0.8, spreadn=0.5)
    for k in range(9): p.put('steps', reverse(lp(foot((n, k % 4), (118, 0.8, 0.12, 1.0), (460, 0.9, 0.06, 0.5)), 800, 1)), p.sec(6 + 2 * k + (34 if k > 4 else 0)), 1.0, 0.6 - 0.14 * k)
    return p.done(dict(was=(-21, 'hall', 0.55), bass=(-24, 'hall', 0.4), pad=(-29, 'sky', 0.6), glass=(-31, 'sky', 0.7), steps=(-37, 'hall', 0.6), **{'is': (-20, 'room', 0.45)}), 78, 6.0, 1.3, 0.9)

@sound('mus_hotel_home', 1, TUNE - 2, **SONG)
def _(n, i):
    """Almost Home. One's own lullaby on one's own piano. They have got everything right but one key, and it is always the same one."""
    p = Page(n, 66, 0.06, 0.024).ease(12, 24, 36, 48, 60, 72); up = lambda *q: ' '.join(f'{x}:.5:{0.44 - 0.03 * (k % 3) + (0.12 if k == 0 else 0):.2f}' for k, x in enumerate(q)); a, f, c, g, dm, em = up('A2', 'E3', 'C4', 'E4', 'C4', 'E3'), up('F2', 'C3', 'A3', 'C4', 'A3', 'C3'), up('C3', 'G3', 'E4', 'G4', 'E4', 'G3'), up('G2', 'D3', 'B3', 'D4', 'B3', 'D3'), up('D3', 'A3', 'D4', 'F4', 'D4', 'A3'), up('E2', 'B2', 'G3', 'B3', 'G3', 'B2')
    wrong = lambda t: t.replace('C5:', 'Db5:', 1); p.play('piano', pno, ' '.join((c, em, f, c, a, em, dm, g, f, em, a, a)), 0, spreadn=0.12).play('piano', pno, wrong(T1) + ' ' + T2, 12, g=1.3, pan=0.1).play('bows', bow(0.4, 1.0, 1.6, 5), 'E3+A3:3 D3+G3:3 F3+A3:3 G3+B3:3 A3+C4:3 B3+D4:3 A3+C4:3 A3+C4:3', 12, g=0.8, spreadn=0.5)
    p.play('piano', pno, ' '.join((f, em, dm, a, f, c, g, em)), 36, g=0.9, spreadn=0.12).play('box', box, wrong(T3), 36, 12, 0.7, -0.3).play('piano', pno, T3.replace('C5:', 'Db5:', 1), 48, g=1.2, pan=0.1).play('hum', sing('m', 1.2, 2.0, 5, 0.08), 'A3+C4:3 G3+B3:3 A3+D4:3 A3+C4:3 A3+C4:3 G3+C4:3 G3+B3:3 G3+B3:3', 36, g=0.8, spreadn=0.5)
    p.play('piano', pno, 'A2+E3+C4:3:0.5 F2+C3+A3:3:0.45 C3+G3+E4:4:0.45', 60, g=0.9, spreadn=0.15).play('piano', pno, 'E5:1:0.5 G5:1:0.45 E5:4:0.4 -:1 Db5:3:0.32', 61, g=1.1, pan=0.1)
    return p.done(dict(piano=(-20, 'room', 0.45), bows=(-28, 'hall', 0.55), box=(-29, 'hall', 0.6), hum=(-30, 'hall', 0.6)), 72, 6.0, 1.0)
