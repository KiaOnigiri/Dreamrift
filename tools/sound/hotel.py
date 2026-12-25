"""The Thirteenth Hour: a hotel where everything is oiled, padded and polished. Oak doors with brass on them, velvet, carpets over old boards, lamps that hum, and a staff that is heard before
it is seen: the Porter speaks out of a desk bell, the Bellhop is all leather and locks, the Cart has one bad wheel, the Paperer rustles inside the walls. Behind every wall somebody is asleep,
and somewhere there is always dancing to which nobody has asked you. The tune is the one tune of the mod, the lullaby; here it is played for dancing."""
from .foley import *
from .speech import *
from .made import *
from .kit import _saw, beast
from .life import L, dust, foot, heart, snore, song
from .things import shimmer, clink, click
from .dreams import notes, chord, under, out_of
from .dread import low
from .air import S, HOW, both, gale, bed_, hold, bowls, glitter, strewn, spread
from .music import Page, T1, T2, T3, TUNE_, pno, far_pno, box, cel, gls, bwl, hrp, kal, flt, bow, sing, back, read, worn, SONG

CHOSEN = dict(hotel_bellhop_locks1=4, hotel_bellhop_locks2=11, hotel_bellhop_locks3=8, hotel_bellhop_locks4=3, hotel_bellhop_locks5=6, hotel_cart_roll1=9, hotel_cart_roll2=1, hotel_cart_roll3=3,
    hotel_cart_roll4=2, hotel_cart_squeak1=3, hotel_cart_squeak2=11, hotel_cart_squeak3=1, hotel_cart_squeak4=12, hotel_clock_tick1=5, hotel_clock_tick2=6, hotel_creak1=12, hotel_creak2=13,
    hotel_creak3=2, hotel_creak4=4, hotel_creak5=4, hotel_curtain1=13, hotel_curtain2=7, hotel_curtain3=12, hotel_curtain4=4, hotel_door_close1=2, hotel_door_close2=10, hotel_door_close3=4,
    hotel_door_close4=3, hotel_door_key1=10, hotel_door_key2=9, hotel_door_locked1=12, hotel_door_locked2=11, hotel_door_locked3=12, hotel_door_open1=9, hotel_door_open2=13, hotel_door_open3=12,
    hotel_door_open4=2, hotel_drawer_close1=4, hotel_drawer_open1=4, hotel_drawer_open2=13, hotel_keys1=11, hotel_keys2=1, hotel_keys3=1, hotel_keys4=13, hotel_keys5=3, hotel_lamp_click1=7,
    hotel_lamp_click2=13, hotel_lift_doors1=12, hotel_lift_doors2=11, hotel_lighter1=7, hotel_lighter2=9, hotel_paperer_ripple1=6, hotel_paperer_ripple2=8, hotel_paperer_ripple3=13,
    hotel_paperer_ripple4=3, hotel_sign1=8, hotel_sign2=5, hotel_sign3=2, hotel_steps_above1=4, hotel_steps_above2=7, hotel_steps_above3=9, hotel_steps_above4=5, hotel_steps_above6=4,
    hotel_suitcase_close1=12, hotel_suitcase_close2=9, hotel_suitcase_open1=6, hotel_suitcase_open2=13, hotel_tips1=13, hotel_tips2=6, hotel_tips3=10, hotel_tips4=2, hotel_tips5=3,
    hotel_umbrella1=7, hotel_umbrella2=1, hotel_vending1=7, hotel_vending2=12, hotel_wardrobe1=6, hotel_wardrobe2=4, hotel_wardrobe3=1)
def pick(n):
    """Chance is the same every time, but it may be a poor one. Of a dozen for each of these the best was taken, after all had been listened to."""
    return (n, CHOSEN[n]) if CHOSEN.get(n) else n

# ------------------------------------------------------------------------------------------------------------------ what the house is made of

BRASS = ((1, 1.0, 1.0), (1.53, 0.6, 0.75), (2.34, 0.5, 0.6), (3.51, 0.3, 0.42), (4.86, 0.18, 0.3), (6.7, 0.1, 0.2))
DESK = ((1, 1.0, 1.0), (2.37, 0.40, 0.55), (4.18, 0.17, 0.33), (6.4, 0.07, 0.2), (8.9, 0.03, 0.12))                        # a half ball of brass on a screw: the bell of the desk

def brass(name, f=1900, t60=0.2, bright=1.0):
    """A small thing of brass, struck: a key, a handle, the number on a door."""
    r = seed((name, 'brass')); return add(modes(t60 * 1.5, [(f * k * float(r.uniform(0.985, 1.015)), a * bright ** i * float(r.uniform(0.8, 1.2)), t60 * l) for i, (k, a, l) in enumerate(BRASS)], 0.0006, name), tick((name, 'br'), 1600, 8000, 0.002) * 0.4)
def latch(name, f=1600, db=-28):
    """The tongue of a lock goes in or comes out."""
    return mix((lev(knock((name, 'latch'), f, 0.8, 0.022, 'wood', 0.2), db), 0), (lev(brass((name, 'latch'), f * 1.3, 0.09, 0.8), db - 7), 0.001))
def leaf(name, f=122, db=-21, hard=0.4):
    """A leaf of oak as thick as a hand comes to rest in its frame."""
    return mix((lev(knock((name, 'leaf'), f, hard, 0.17, 'wood', 1.0), db), 0), (lev(burst((name, 'leaf'), (160, 0.9, 0.09, 1.0), (520, 0.9, 0.05, 0.5)), db + 1), 0))
def rug(name, d, db, f=430):
    """Something goes over the pile of a carpet."""
    return lev(paint(d, lambda t, q: (hum(q, f, 0.95) + 0.25 * hum(q, f * 4.5, 0.9)) * np.interp(t, [0, d * 0.25, d * 0.7, d], [0, 1, 0.7, 0]), (name, 'rug'), 512), db)
def rings(name, k, d, db):
    """Brass rings along a brass rod."""
    return lev(scatter((name, 'rings'), k, d, lambda q: brass(q, float(seed((q, 'f')).uniform(1500, 2900)), 0.07, 0.7), thin=1.0), db)
def hide(name, d, f0, f1, db):
    """Old leather bends."""
    return lev(creak((name, 'hide'), d, f0, f1, ((290, 5), (640, 6), (1350, 6), (2400, 6)), 0.5), db)
def snap(name, f=2100, db=-26):
    """A sprung lock on a suitcase: a dull little blow on a box, brass on the top of it, and a spring that shivers."""
    return mix((lev(knock((name, 'a'), f * 0.42, 0.8, 0.045, 'wood', 0.45), db), 0), (lev(knock((name, 'box'), 430, 0.4, 0.07, 'wood', 0.8), db - 3), 0), (lev(brass((name, 'b'), f * 0.72, 0.055, 0.9), db - 8), 0.006), (lev(modes(0.16, [(f * 0.41, 1.0, 0.12), (f * 0.66, 0.6, 0.09)], 0.001, (name, 'c')) * (0.6 + 0.4 * np.sin(TAU * 31 * T(0.16))), db - 11), 0.010))
def desk_bell(name, f=None, d=2.8, t60=2.4, db=-20, soft=0.0006):
    """One finger, one note, as clear as a glass of water."""
    f = f or hz('A6'); p = [q for k, a, l in DESK for q in ((f * k * 0.9994, a * 0.62, t60 * l), (f * k * 1.0007, a * 0.38, t60 * l * 0.9))]
    return mix((lev(modes(d, p, soft, (name, 'desk')), db), 0), (lev(knock((name, 'button'), 820, 0.7, 0.03, 'wood', 0.3), db - 11), 0))
def boards(name, db, f0=48, f1=70, d=0.3): return lev(creak((name, 'boards'), d, f0, f1, ((240, 9), (560, 10), (1220, 9)), 0.4), db)

# ------------------------------------------------------------------------------------------------------------------ doors

@sound('hotel_door_open', 4, THING - 2, fade=0.2)
def _(n, i):
    """A tall door on four hinges: the handle goes down, the leaf comes out of its frame, a hinge says one word, and the edge brushes the carpet."""
    n = pick(n)
    d = (0.46, 0.56, 0.42, 0.52)[i]; f0, f1 = ((48, 21), (57, 26), (40, 30), (26, 52))[i]; b = (285, 258, 320, 272)[i]
    return inside(mix((latch(n, 1960 + 40 * i, -32), 0), (latch((n, 2), 1530 + 40 * i, -26.5), 0.05), (lev(knock((n, 'gives'), 158, 0.25, 0.10, 'wood', 0.8), -28), 0.085), (lev(burst((n, 'gives'), (210, 0.9, 0.08, 1.0), (640, 0.9, 0.05, 0.7), (1700, 0.9, 0.03, 0.3)), -19.5), 0.085),
        (lev(whoosh(n, d, 130, 420, 0.30, 1.1, 0.05), -38), 0.07), (rug(n, d, -28), 0.10), (lev(creak(n, d * 0.70, f0, f1, ((b, 12), (b * 2.2, 13), (b * 4.4, 13), (b * 7.4, 12)), 0.22), (-24, -23, -26, -24)[i]), 0.13), (lev(knock((n, 'frame'), 330, 0.4, 0.05, 'wood', 0.5), -31), (0.13, 0.20, 0.16, 0.24)[i])), 'room', 0.34)
@sound('hotel_door_close', 4, THING - 1, fade=0.2)
def _(n, i):
    """It comes to by itself, as doors do where somebody has seen to them: wood into wood, the tongue of the lock, and the brass number shivers."""
    n = pick(n)
    a = (0.10, 0.07, 0.12, 0.08)[i]; return inside(mix((lev(whoosh(n, a + 0.12, 150, 420, 0.75, 1.1, 0.05), -38), 0), (rug(n, a, -36), 0), (leaf(n, (102, 92, 114, 97)[i], -20.5, (0.15, 0.45, 0.2, 0.35)[i]), a), (lev(burst((n, 'mid'), (620, 0.9, 0.05, 1.0), (1500, 0.9, 0.03, 0.5)), (-26, -23, -27, -24)[i]), a), (latch(n, 1040 + 50 * i, -29), a + 0.022 + 0.006 * (i % 3)), (lev(brass((n, 'number'), 2350 + 130 * i, 0.16, 0.7), -39), a + 0.012), (lev(knock((n, 'frame'), (500, 370, 460, 330)[i], 0.4, 0.06, 'wood', 0.6), -29), a + 0.07)), 'room', 0.32)
@sound('hotel_door_locked', 3, THING - 1)
def _(n, i):
    """The handle goes down, and the bolt says no, twice."""
    n = pick(n)
    g = (0.13, 0.115, 0.145)[i]; c = 2 + (i == 2); r = seed(n)
    return inside(mix((latch(n, 1720, -31), 0), *[x for k in range(c) for x in ((lev(knock((n, 'bolt', k), 205 - 12 * i, 0.55, 0.10, 'wood', 0.9), -23 - 2 * k), 0.07 + g * k), (lev(brass((n, 'bolt', k), 640 + 40 * i, 0.10, 0.8), -31 - 2 * k), 0.07 + g * k), (lev(brass((n, 'number', k), 2300, 0.10, 0.7), -39), 0.08 + g * k + 0.01 * float(r.uniform(0, 1))))], (latch((n, 'up'), 1330, -31), 0.13 + g * c)), 'room', 0.16)
@sound('hotel_door_key', 2, THING - 1, fade=0.1)
def _(n, i):
    """A key as long as a finger: it feels its way in, it turns, and two bolts go over, one after the other."""
    n = pick(n)
    feel = lev(grains(0.22, lambda t: 70 * math.sin(math.pi * min(1, t / 0.22)), lambda r, t: brass((n, 'feel', round(t, 4)), float(r.uniform(1900, 3600)), 0.03, 0.8) * float(r.uniform(0.3, 1.0)), (n, 'feel')), -33)
    bolt = lambda k, f, db: mix((lev(knock((n, 'bolt', k), f, 0.6, 0.06, 'wood', 0.8), db), 0), (lev(brass((n, 'bolt', k), f * 3.1, 0.09, 0.9), db - 5), 0.002)); t = (0.0, 0.05)[i]
    return inside(mix((feel, 0), (lev(brass((n, 'home'), 1450, 0.07, 0.8), -31), 0.21), (lev(creak(n, 0.16, 60, 95, ((880, 9), (2100, 9))), -36), 0.33 + t), (bolt(1, 330, -23), 0.46 + t), (bolt(2, 290, -21), 0.63 + t), (lev(brass((n, 'tag'), 2700, 0.14, 0.7), -36), 0.70 + t)), 'room', 0.18)
def rap(name, f=214, db=-20, glove=0.3):
    """One knuckle, once, on a panel of oak."""
    return mix((lev(knock((name, 'rap'), f, 0.55 - 0.3 * glove, 0.085, 'wood', 0.9), db), 0), (lev(burst((name, 'rap'), (190, 0.8, 0.055, 1.0), (680, 0.9, 0.030, 0.75 - 0.5 * glove)), db + 1), 0), (lev(brass((name, 'number'), 2380, 0.09, 0.6), db - 19), 0.004))
@sound('hotel_knock', 4, VOICE + 1)
def _(n, i): return inside(rap(n, (214, 222, 207, 218)[i], -20, 0.3 + 0.1 * (i % 2)), 'room', 0.22)
@sound('hotel_knocks', 4, VOICE + 1)
def _(n, i):
    """Somebody wishes to be let out, or in, and asks as one asks at a stranger's door."""
    t = ((0, 0.27, 0.54), (0, 0.24, 0.50, 0.72), (0, 0.33, 0.62), (0, 0.17, 0.52))[i]; return inside(mix(*[(rap((n, k), 212 + 6 * (k % 2), -20 - (1.5 if k % 2 else 0) - 0.4 * k, 0.35), q) for k, q in enumerate(t)]), 'room', 0.22)

# ------------------------------------------------------------------------------------------------------------------ what stands and hangs in the rooms

@sound('hotel_curtain', 4, SMALL + 1, fade=0.1)
def _(n, i):
    """A velvet as heavy as a coat, and the rings it hangs on."""
    n = pick(n)
    d = (0.62, 0.5, 0.75, 0.55)[i]; return inside(mix((lev(cloth(n, d, 0.75), -25), 0), (lev(cloth((n, 2), d * 0.7, 0.4), -31), d * 0.2), (rings(n, 6 + 2 * (i % 3), d * 0.75, -33), 0.03), (lev(whoosh(n, d, 170, 460, 0.45, 1.1, 0.05), -31), 0)), 'room', 0.14)
@sound('hotel_paper_tear', 3, THING - 1, fade=0.2)
def _(n, i):
    """A strip of wallpaper comes away from a wall it has been on for a hundred years, and the old paste with it."""
    d = (0.85, 0.66, 1.05)[i]; return inside(mix((lev(tear(n, d, 0.35), -23), 0), (lev(faster(tear((n, 2), d * 0.55, 0.8), 0.6), -27), 0), (lev(paper(n, 0.42, 0.7), -27), d * 0.72), (lev(crumbs(n, 24, d, 900, 3800, 0.005), -33), 0.12)), 'room', 0.16)
@sound('hotel_lamp_click', 2, SMALL - 2)
def _(n, i):
    n = pick(n); return inside(mix((lev(knock(n, 1150 - 90 * i, 0.75, 0.022, 'wood', 0.35), -27), 0), (lev(brass(n, 2500 + 200 * i, 0.06, 0.8), -34), 0.018), (lev(bell(3900 - 250 * i, 0.4, 'glass', 0.25, 0.6, name=n), -40), 0.02)), 'close', 0.3)
def filament(name, d, hertz=100.0, bright=0.5):
    """The note a lamp has of its own: a hundred beats a second, and a thin wire that sings to them."""
    x = T(d); y = sum(np.sin(TAU * hertz * k * x + 0.7 * k) * (0.9 if k == 1 else bright ** (0.45 * k)) for k in (1, 2, 3, 4, 6, 8, 12, 16)); return y * (0.9 + 0.1 * wander(d, 0.06, (name, 'fil')))
@sound('hotel_lamp_blink', 3, SMALL - 2, fade=0.05)
def _(n, i):
    """The current thinks better of it, and then better again."""
    d = 0.85; r = seed(n); t = 0.0; g = np.zeros(int(SR * d)); on = True; p = []
    while t < d - 0.05:
        l = float(r.uniform(0.03, 0.13)); a, b = int(SR * t), int(SR * min(d, t + l)); g[a:b] = float(r.uniform(0.6, 1.0)) if on else 0.05; p.append((lev(tick((n, len(p)), 1500, 6500, 0.0025), -38 - 4 * float(r.uniform())), t)); on = not on; t += l
    g = np.convolve(g, np.hanning(260) / np.sum(np.hanning(260)), 'same'); return inside(mix((lev(filament(n, d, 100, 0.62) * g * line(d, (0, 1), (d - 0.08, 0.8), (d, 0)), -27), 0), *p, (lev(bell(3600 + 200 * i, 0.4, 'glass', 0.2, 0.6, name=n), -43), 0.01)), 'close', 0.25)
@sound('hotel_drawer_open', 2, THING - 3, fade=0.06)
def _(n, i):
    """Wood drawn over wood, and what lies in it slides forward."""
    n = pick(n)
    d = 0.36 + 0.05 * i; return inside(mix((lev(brass(n, 1500 + 120 * i, 0.08, 0.7), -31), 0), (lev(paint(d, lambda t, f: (hum(f, 330 + 260 * t, 0.7) + 0.35 * hum(f, 1250, 0.7)) * np.interp(t, [0, 0.05, d * 0.8, d], [0, 1, 0.9, 0]), n, 512), -25), 0.05), (lev(creak(n, d * 0.8, 95, 140, ((310, 8), (720, 9), (1500, 8)), 0.35), -30), 0.06), (lev(knock((n, 'stop'), 235, 0.35, 0.07, 'wood', 0.8), -26), 0.05 + d), (lev(knock((n, 'in'), 900, 0.6, 0.025, 'wood', 0.2), -33), 0.09 + d)), 'room', 0.13)
@sound('hotel_drawer_close', 2, THING - 3, fade=0.06)
def _(n, i):
    n = pick(n); d = 0.24 + 0.04 * i; return inside(mix((lev(paint(d, lambda t, f: (hum(f, 420 - 300 * t, 0.7) + 0.35 * hum(f, 1200, 0.7)) * np.interp(t, [0, 0.04, d * 0.9, d], [0, 0.8, 1, 0]), n, 512), -27), 0), (lev(knock(n, 178 + 12 * i, 0.4, 0.11, 'wood', 1.0), -23), d), (lev(brass(n, 1420, 0.12, 0.7), -31), d + 0.02), (lev(brass((n, 2), 1390, 0.08, 0.7), -36), d + 0.09)), 'room', 0.15)
@sound('hotel_suitcase_open', 2, THING - 2, fade=0.1)
def _(n, i):
    n = pick(n); return inside(mix((snap(n, 2050 + 120 * i, -25), 0), (snap((n, 2), 1920 + 120 * i, -25), 0.15 + 0.05 * i), (hide(n, 0.42, 34, 58, -27), 0.27), (lev(cloth(n, 0.42, 0.6), -30), 0.27), (lev(puff(n, 0.22, 230, 0.1), -29), 0.30)), 'room', 0.13)
@sound('hotel_suitcase_close', 2, THING - 2, fade=0.08)
def _(n, i):
    n = pick(n); return inside(mix((hide(n, 0.2, 60, 36, -30), 0), (lev(burst(n, (150, 0.9, 0.10, 1.0), (430, 0.9, 0.05, 0.6)), -22), 0.17), (lev(puff(n, 0.2, 260, 0.2), -28), 0.17), (snap(n, 1880 + 90 * i, -26), 0.36), (snap((n, 2), 1990 + 90 * i, -26), 0.51 - 0.04 * i)), 'room', 0.13)
@sound('hotel_wardrobe', 3, THING - 2, fade=0.12)
def _(n, i):
    """A cupboard as large as a room: a thin tall door, the smell of mothballs, and the hangers touch one another."""
    n = pick(n)
    d = (0.85, 1.05, 0.72)[i]; f0, f1 = ((27, 52), (40, 23), (31, 64))[i]; r = seed(n)
    return inside(mix((lev(knock(n, 310, 0.5, 0.05, 'wood', 0.5), -27), 0), (lev(creak(n, d, f0, f1, ((230, 9), (540, 10), (1180, 10), (2100, 8)), 0.3), -24), 0.05), (lev(whoosh(n, d, 110, 300, 0.4, 1.1, 0.03), -30), 0.05), *[(lev(knock((n, 'hanger', k), float(r.uniform(900, 1500)), 0.5, 0.045, 'wood', 0.1), -36 - 2 * k), d * 0.45 + 0.13 * k * float(r.uniform(0.7, 1.4))) for k in range(3 + i)]), 'room', 0.2)
@sound('hotel_radiator', 3, SMALL - 2, fade=0.2)
def _(n, i):
    """Hot water comes round, and the iron takes a deep breath of it."""
    r = seed(n); f = (410, 465, 380)[i]; t = np.cumsum(np.r_[0.02, r.uniform(0.09, 0.42, 4 + i)]); return inside(mix(*[(lev(bell(f * float(r.uniform(0.985, 1.015)) * (1.0, 1.5)[int(r.uniform() < 0.25)], 0.5, 'anvil', 0.30, 0.55, name=(n, k)), -27 - float(r.uniform(0, 6))), float(q)) for k, q in enumerate(t)], (lev(paint(1.4, lambda q, h: hum(h, 5200, 0.8) * np.interp(q, [0, 0.4, 1.4], [0, 1, 0]), (n, 'steam')), -43), 0.1), (lev(bubbles(n, 1.3, 9, 220, 700), -38), 0.1)), 'room', 0.25)

# ------------------------------------------------------------------------------------------------------------------ service

@sound('hotel_bell', 3, THING + 1, fade=0.8)
def _(n, i): return inside(desk_bell(n, hz('A6') * (1, 0.996, 1.003)[i], 3.0, (2.5, 2.3, 2.6)[i]), 'room', 0.14)
@sound('hotel_piano_note', 1, THING, fade=0.5, q=4)
def _(n, i):
    """One key of the piano in the lobby. It is the C in the middle; the hand does the rest."""
    return inside(piano(hz('C4'), 3.4, 0.5, name=n), 'room', 0.12)
def wireless(x): return warm(eq(bp(x, 240, 3100, 2), ('peak', 820, 5, 0.8), ('peak', 1850, 4, 1.2)), 2.2)
@sound('hotel_radio', 3, THING - 1, fade=0.5)
def _(n, i):
    """The set warms up, the needle goes past somebody who whistles, and then there is a voice that reads out the weather of a coast nobody has been to."""
    d = 6.8; x = T(d); f = np.exp(np.interp(x, [0, 0.5, 1.1, 1.6, d], [math.log(q) for q in ((2600, 900, 240, 1400, 1500), (700, 1900, 2900, 420, 400), (1500, 300, 1100, 2300, 2350))[i]])); w = np.sin(TAU * np.cumsum(f) / SR) * np.interp(x, [0, 0.2, 1.2, 1.9, d], [0, 1, 0.7, 0.05, 0.03]) * (0.8 + 0.2 * wander(d, 0.05, (n, 'fl')))
    hiss = noise(d, (n, 'hiss'), 250, 5200, 0.4) * (0.35 + 0.65 * wander(d, 0.7, (n, 'fade'))) * np.interp(x, [0, 0.3, 1.8, d], [0, 1, 0.45, 0.5]); pops = grains(d, 5, lambda r, t: noise(0.004, (n, 'pop', round(t, 3)), 400, 5000) * die(0.004, 0.003) * float(r.exponential(1.0)), (n, 'pops'))
    a = babble((n, 'v'), 12, ('old', 'soft', 'old')[i], ('he', 'she', 'he')[i], (1.0, 0.98, 1.06)[i], 1.0, 0.4); v = fit(a, int(SR * 5.0)) * line(5.0, (0, 0), (0.6, 1), (4.2, 1), (5.0, 0.1)) * (0.6 + 0.4 * wander(5.0, 0.8, (n, 'drift')))
    behind_ = mix(*[(box(hz(q), 1.0, 0.8, (n, q, k)), 1.2 + 0.36 * k) for k, q in enumerate(('E4', 'G4', 'E4', 'D4', 'D4', 'C4', 'A3', 'C4', 'D4', 'E4', 'E4', 'E4', 'E4'))], d=d)
    return inside(mix((click(n, 900, -29), 0), (lev(wireless(mix((lev(w, -30), 0), (lev(hiss, -31), 0), (lev(pops, -35), 0), (lev(v, -20), 1.6), (lev(behind_, -30), 0), d=d)) * line(d, (0, 0), (0.25, 1), (d - 0.8, 1), (d, 0)), -21), 0.05)), 'close', 0.22)
def ringing(name, d, rate=22.0, pair=(1390, 1745), tail=1.3):
    """Two bells and a clapper that cannot make up its mind between them."""
    r = seed((name, 'ringing')); p = []; k = 0; t = 0.0
    while t < d: f = pair[k % 2]; p += [(modes(0.75, [(f * h * 0.9992, a, l) for h, a, l in ((1, 1.0, 0.72), (2.71, 0.42, 0.42), (4.9, 0.18, 0.24), (7.3, 0.07, 0.14))], 0.0006, (name, k)), t, float(r.uniform(0.75, 1.0))), (tick((name, k), 1100, 5200, 0.002), t, 0.18)]; k += 1; t += 1 / rate * float(r.uniform(0.97, 1.03))
    return mix(*p, d=d + tail)
@sound('hotel_phone_ring', 2, CALL - 2, fade=0.4)
def _(n, i): return inside(mix((lev(ringing(n, 1.05, 21.5 + i, (1390 + 12 * i, 1745 + 9 * i), 1.1), -20), 0), (lev(knock(n, 240, 0.3, 0.08, 'wood', 0.7), -34), 0)), 'room', 0.2)
def telephone(x): return warm(eq(bp(x, 330, 3100, 3), ('peak', 1100, 4, 0.9), ('peak', 2300, 5, 1.2)), 2.0)
@sound('hotel_phone_voice', 3, VOICE - 1, fade=0.3)
def _(n, i):
    """The receiver is lifted, there is the sea in it, and a very obliging voice."""
    d = 3.2; v = fit(babble(n, (7, 8, 7)[i], ('old', 'soft', 'old')[i], ('he', 'she', 'she')[i], (1.0, 0.96, 1.05)[i], 0.95, 0.35), int(SR * 2.7)) * line(2.7, (0, 1), (2.4, 1), (2.7, 0)); s = noise(d, (n, 'sea'), 300, 4000, 0.6) * (0.5 + 0.5 * wander(d, 0.8, (n, 'waves')))
    return inside(mix((lev(knock(n, 620, 0.6, 0.04, 'wood', 0.4), -30), 0), (lev(brass(n, 1700, 0.10, 0.6), -38), 0.02), (lev(telephone(v), -21), 0.32), (lev(telephone(s) * line(d, (0, 0), (0.2, 1), (d - 0.3, 1), (d, 0)), -36), 0.05)), 'close', 0.2)
def coin(name, f=2900, t60=0.35, bright=0.9):
    """A tip: a token of brass with a hole in it."""
    r = seed((name, 'coin')); return add(modes(t60 * 1.4, [(f * k * float(r.uniform(0.992, 1.008)), a * bright ** j * float(r.uniform(0.8, 1.2)), t60 * l) for j, (k, a, l) in enumerate(((1, 1.0, 1.0), (1.41, 0.55, 0.7), (2.17, 0.6, 0.55), (3.1, 0.3, 0.35), (4.3, 0.16, 0.2)))], 0.0005, name), tick((name, 'c'), 1800, 8000, 0.002) * 0.35)
@sound('hotel_vending', 2, THING - 1, fade=0.15)
def _(n, i):
    """It takes the coin, thinks, turns its screw, and lets fall what was asked for."""
    n = pick(n)
    d = 1.15; e = line(d, (0, 0), (0.10, 1), (d - 0.12, 1), (d, 0)); m = filament((n, 'motor'), d, 58, 0.7) * e; gear = paint(d, lambda t, f: hum(f, 640, 0.7) + 0.5 * hum(f, 2100, 0.7), (n, 'gear'), 256) * (0.35 + 0.65 * np.maximum(0, np.sin(TAU * 14.5 * T(d))) ** 2) * e
    return inside(mix((lev(coin(n, 2700, 0.16), -30), 0), *[(lev(add(coin((n, k), 2500 + 170 * k, 0.06) * 0.5, burst((n, k), (700, 0.9, 0.02, 1.0), (2300, 0.9, 0.015, 0.6))), -30 - k), 0.09 + 0.075 * k) for k in range(4)], (lev(knock(n, 330, 0.6, 0.05, 'wood', 0.7), -24), 0.52), (lev(m, -25), 0.62), (lev(gear, -26), 0.62), (lev(creak(n, d - 0.2, 21, 25, ((420, 8), (980, 9), (1900, 8)), 0.12), -31), 0.72), (lev(burst(n, (112, 0.8, 0.15, 1.0), (380, 0.9, 0.08, 0.8), (1300, 0.9, 0.03, 0.3)), -19), 1.86), (lev(burst((n, 'flap'), (520, 0.9, 0.05, 1.0), (1700, 0.9, 0.03, 0.7), (190, 0.8, 0.07, 0.8)), -25), 1.99), (lev(brass((n, 'flap'), 480, 0.14, 0.7), -33), 1.99), (lev(burst((n, 'flap', 2), (560, 0.9, 0.04, 1.0), (1800, 0.9, 0.02, 0.6)), -31), 2.12)), 'room', 0.16)
@sound('hotel_keys', 5, SMALL, fade=0.08)
def _(n, i):
    """Nine keys on one ring, and each wants to be first."""
    n = pick(n)
    r = seed(n); k = (24, 17, 30, 20, 11)[i]; d = (0.62, 0.45, 0.78, 0.54, 0.28)[i]; one = lambda j: add(brass((n, j), float(np.exp(r.uniform(math.log(2300), math.log(9500)))), float(r.uniform(0.12, 0.36)), 1.15), tick((n, j, 't'), 2500, 12000, 0.002) * 0.1)
    wash = paint(d + 0.1, lambda t, f: (hum(f, 3900, 0.6) + 0.5 * hum(f, 1950, 0.5)) * np.interp(t, [0, 0.02, d * 0.6, d + 0.1], [0, 1, 0.6, 0]), (n, 'wash'), 256) * (0.25 + 0.75 * wander(d + 0.1, 0.02, (n, 'w')) ** 2)
    return inside(mix((lev(mix(*[(one(j), d * (j / k) ** 1.1 * float(r.uniform(0.85, 1.15)), float(r.uniform(0.25, 1.0)) * (1 - 0.35 * j / k)) for j in range(k)]), -24), 0), (lev(wash, -27), 0), (lev(cloth(n, 0.2, 0.7), -40), 0)), 'close', 0.3)
def rod(name, f, d=4.4, t60=3.1): return bell(f, d, 'chime', t60, 0.47, 0.0003, 0.0022, name)
def stroke(name, db=-20):
    """One blow of the tall clock: two long rods a sixth apart, and the case they hang in."""
    return mix((lev(add(rod((name, 1), hz('E4')), rod((name, 2), hz('G3'), 5.0, 3.6) * 0.85, rod((name, 3), hz('B4'), 3.0, 2.0) * 0.25), db), 0), (lev(knock((name, 'hammer'), 172, 0.35, 0.09, 'wood', 0.8), db - 5), 0))
@sound('hotel_clock_strike', 1, THING + 2, fade=1.5, q=2)
def _(n, i):
    """The tall clock of the lobby gathers itself, and strikes. One does not count along: it is always one more than one thought."""
    whirr = lev(grains(0.55, 30, lambda r, t: tick((n, round(t, 3)), 900, 3400, 0.004), (n, 'train')), -35); return inside(mix((whirr, 0), *[(stroke((n, k)), 0.55 + 1.5 * k) for k in range(3)]), 'hall', 0.45)
@sound('hotel_clock_tick', 2, SMALL - 3)
def _(n, i):
    """There, and back again."""
    n = pick(n)
    t = lambda k, f, db: mix((lev(tick((n, k), f, 15500, 0.003), db), 0), (lev(brass((n, k), f, 0.023, 0.8), db - 6), 0.0), (lev(tick((n, k, 2), f * 0.9, 12000, 0.003), db - 14), 0.05), (lev(knock((n, k, 'case'), 860, 0.4, 0.07, 'wood', 0.4), db - 13), 0.001)); return inside(mix((t('tick', 3050 + 30 * i, -26), 0), (t('tock', 2240 + 30 * i, -27), 0.5)), 'room', 0.36)
@sound('hotel_lift_ding', 2, THING + 1, fade=0.6)
def _(n, i): return inside(mix((lev(bell(hz('D6') * (1 + 0.002 * i), 2.6, 'chime', 2.0, 0.55, 0.0012, 0.0014, n), -20), 0), (lev(bell(hz('D5'), 1.8, 'chime', 1.2, 0.3, 0.001, 0.002, (n, 2)), -29), 0)), 'room', 0.2)
def hoist(name, d, hum0=62.0, go=0.45, stop=0.6):
    """The motor on the roof, the ropes, the cage in its rails: it takes hold, it runs, it lets go."""
    x = T(d); s = line(d, (0, 0.25), (go, 1.0), (d - stop, 1.0), (d, 0.3)); e = line(d, (0, 0), (go * 0.5, 1), (d - stop, 0.95), (d, 0)); m = _saw(np.cumsum(hum0 * s * (1 + 0.004 * wander(d, 0.08, (name, 'm'), -1, 1))) / SR, 18); g = np.cumsum(hum0 * 9.5 * s) / SR; whine = (np.sin(TAU * g) + 0.4 * np.sin(TAU * 2 * g + 1)) * (0.75 + 0.25 * np.sin(TAU * 13 * x))
    rope = paint(d, lambda t, f: hum(f, 210, 0.8) + 0.3 * hum(f, 1400, 0.7), (name, 'rope'), 512) * (0.6 + 0.4 * wander(d, 0.05, (name, 'r'))); cage = grains(d, lambda t: 20 * float(np.interp(t, [0, go, d - stop, d], [0.3, 1, 1, 0.2])), lambda r, t: brass((name, round(t, 3)), float(r.uniform(740, 1950)), 0.05, 0.8) * float(r.exponential(0.5)), (name, 'cage'))
    return mix((lev(lp(ring(m, 118, 1.6) + 0.5 * m, 800, 1) * e, -24), 0), (lev(whine * e, -27), 0), (lev(rope * e, -22), 0), (lev(cage, -28), 0))
@sound('hotel_lift_move', 1, THING, fade=0.12)
def _(n, i):
    d = 2.75; floors = [(lev(knock((n, 'rail', k), 260 + 20 * (k % 2), 0.5, 0.06, 'wood', 0.8), -29), 0.55 + 0.46 * k) for k in range(4)]; return inside(mix((lev(knock((n, 'relay'), 420, 0.8, 0.04, 'wood', 0.6), -26), 0), (lev(burst((n, 'takes'), (70, 0.7, 0.22, 1.0), (240, 0.9, 0.08, 0.5)), -23), 0.05), (hoist(n, d), 0.03), *floors, (lev(burst((n, 'stops'), (88, 0.7, 0.16, 1.0), (300, 0.9, 0.07, 0.6)), -23), d - 0.12), (lev(brass((n, 'stops'), 620, 0.14, 0.7), -34), d - 0.11)), 'well', 0.42)
@sound('hotel_lift_doors', 2, THING - 1, fade=0.15)
def _(n, i):
    """A gate of brass lattice: every joint of it has something to say, and then it meets the post."""
    n = pick(n)
    r = seed(n); d = (0.52, 0.58)[i]; k = 14 + 2 * i; p = [(add(burst((n, j), (float(r.uniform(430, 860)), 0.8, 0.035, 1.0), (float(r.uniform(2100, 3900)), 0.8, 0.022, 0.7), (4600, 0.8, 0.010, 0.25)), brass((n, j), float(r.uniform(770, 1550)), 0.20, 0.7) * 0.6), d * (j / k) ** (0.9 if i else 1.1) * float(r.uniform(0.98, 1.02)), float(r.uniform(0.35, 1.0))) for j in range(k)]
    return inside(mix((lev(mix(*p), -23), 0), (lev(paint(d, lambda t, f: (hum(f, 260, 0.8) + 0.35 * hum(f, 1500, 0.7)) * np.interp(t, [0, 0.1, d - 0.06, d], [0, 1, 1, 0]), n, 512), -21), 0), (lev(brass((n, 'post'), (534, 556)[i], 0.40, 0.8), -20), d), (lev(burst((n, 'post'), (150, 0.8, 0.11, 1.0), (480, 0.9, 0.07, 0.8), (1900, 0.9, 0.03, 0.4)), -20), d), (lev(burst((n, 'post', 2), (520, 0.9, 0.05, 1.0), (1700, 0.9, 0.03, 0.6)), -30), d + 0.08)), 'room', 0.31)

# ------------------------------------------------------------------------------------------------------------------ what one carries

@sound('hotel_tips', 5, SMALL + 1, fade=0.08)
def _(n, i):
    """Two or three of them into a palm."""
    n = pick(n)
    r = seed(n); k = (3, 2, 4, 3, 2)[i]; return inside(mix(*[(lev(coin((n, j), float(r.uniform(2550, 3300)), float(r.uniform(0.2, 0.34))), -25 - 2 * j), 0.075 * j * float(r.uniform(0.8, 1.4))) for j in range(k)], (lev(burst((n, 'palm'), (300, 0.9, 0.03, 1.0)), -33), 0)), 'close', 0.25)
@sound('hotel_found', 2, SMALL + 1, fade=0.4)
def _(n, i):
    """There was something in it after all."""
    a, b = (('E5', 'A5'), ('G5', 'C6'))[i]; return halo(mix((lev(cloth(n, 0.24, 0.6), -33), 0), (lev(notes(n, ((a, 0), (b, 0.13, 0.9)), 'kalimba', 1.3, 0.7), -26), 0.06), (lev(bell(hz(b) * 2, 1.4, 'celesta', 1.0, 0.6, name=n), -35), 0.20)), 0.28, 'dream', 1.0)
@sound('hotel_sign', 3, SMALL + 1, fade=0.06)
def _(n, i):
    """A card on a cord: the loop goes over the handle, and the card taps against the door until it has settled."""
    n = pick(n)
    r = seed(n); g = 0.15; tap = lambda k, db: lev(add(knock((n, 'tap', k), 540 + 30 * i, 0.55, 0.035, 'wood', 0.3), burst((n, 'tap', k), (850, 0.9, 0.022, 1.0), (240, 0.8, 0.03, 0.8)) * 0.9), db)
    return inside(mix((lev(cloth(n, 0.14, 0.3), -34), 0), (lev(brass(n, 1650, 0.09, 0.7), -32), 0.07), *[(tap(k, -25 - 3 * k), 0.12 + g * k * (1 - 0.09 * k) + 0.01 * float(r.uniform(-1, 1))) for k in range(4 + i % 2)]), 'room', 0.13)
@sound('hotel_lighter', 2, SMALL + 1, fade=0.15)
def _(n, i):
    n = pick(n); return inside(mix((lev(brass(n, 1850, 0.07, 0.8), -30), 0), (lev(paint(0.09, lambda t, f: (hum(f, 3100, 0.7) + 0.4 * hum(f, 1300, 0.6)) * np.interp(t, [0, 0.01, 0.07, 0.09], [0, 1, 0.8, 0]), n, 256), -25), 0.15), (lev(crumbs(n, 7, 0.06, 2500, 7000, 0.003), -33), 0.17), (lev(whoosh(n, 0.34, 260, 720, 0.25, 0.9, 0.1), -26), 0.20 + 0.02 * i), (lev(fire(n, 0.5, 9, 0.6, 0.08) * line(0.5, (0, 0), (0.1, 1), (0.5, 0)), -36), 0.25)), 'close', 0.25)
@sound('hotel_hairpin', 2, THING - 2)
def _(n, i):
    """The pin feels for the little men inside the lock, and one after another they sit down."""
    r = seed(n); p = [(lev(brass((n, k), float(r.uniform(2600, 4200)), 0.035, 0.8), -33), 0.10 * k * float(r.uniform(0.7, 1.4))) for k in range(5)]; sit = [(lev(knock((n, 'sit', k), 1500 + 90 * k, 0.85, 0.02, 'wood', 0.2), -29), 0.36 + 0.14 * k) for k in range(3)]; t = 0.88
    return inside(mix(*p, *sit, (lev(creak(n, 0.14, 120, 180, ((2100, 12), (3600, 12))), -37), 0.70), (lev(knock((n, 'bolt'), 310, 0.6, 0.06, 'wood', 0.8), -22), t), (lev(brass((n, 'bolt'), 1020, 0.10, 0.9), -28), t)), 'close', 0.25)
@sound('hotel_umbrella', 2, THING - 2, fade=0.1)
def _(n, i):
    n = pick(n); return inside(mix((lev(click(n, 1300, -28), -29), 0), (lev(paint(0.13, lambda t, f: (hum(f, 1500 + 3000 * t, 0.5) + 0.4 * hum(f, 420, 0.7)) * np.interp(t, [0, 0.1, 0.13], [0.3, 1, 0]), (n, 'slide'), 256), -31), 0.03), (lev(whoosh(n, 0.26, 240, 950, 0.55, 1.0), -24), 0.06), (lev(burst(n, (170, 0.9, 0.11, 1.0), (620, 0.9, 0.05, 0.8), (2100, 0.9, 0.02, 0.3)), -21), 0.19), (lev(cloth(n, 0.3, 0.3), -28), 0.19), (lev(knock(n, 700, 0.6, 0.03, 'wood', 0.3), -31), 0.21)), 'close', 0.25)

# ------------------------------------------------------------------------------------------------------------------ the place itself

@sound('hotel_rain', 1, AIR - 3, loop=1.5, q=3)
def _(n, i):
    """Rain on the other side of a tall window: the glass is touched all over, and something runs down it."""
    d = 9.0 + 1.5; tap = grains(d, 60, lambda r, t: ring(noise(0.02, (n, round(t, 4)), 300, 7000), float(np.exp(r.uniform(math.log(650), math.log(2900)))), 2.2) * die(0.02, float(r.uniform(0.006, 0.016))) * float(r.exponential(0.7)), (n, 'tap'))
    return mix((lev(paint(d, lambda t, f: curve(f, (60, -20), (150, -8), (400, -1), (900, 0), (2000, -5), (4500, -13), (9000, -26)), n, 1024) * (0.8 + 0.2 * wander(d, 1.1, (n, 'sway'))), -27), 0), (lev(tap, -31), 0), (lev(bubbles(n, d, 5, 420, 1200), -41), 0), d=d)
@sound('hotel_steps_above', 6, SMALL - 1, fade=0.15)
def _(n, i):
    """One step on the floor above, where there is no floor: heel and sole on boards, the beams take it, and the lustre under them trembles."""
    n = pick(n)
    r = seed(n); k = (1.0, 1.1, 0.93, 1.05, 0.97, 1.14)[i]; x = mix((lev(burst(n, (84 * k, 0.8, 0.10, 1.0), (266 * k, 0.9, 0.06, 0.8), (820 * k, 0.9, 0.03, 0.85)), -21), 0), (lev(burst((n, 2), (118 * k, 0.9, 0.09, 1.0), (650 * k, 0.9, 0.045, 0.5)), -26 - (i % 2)), 0.165 + 0.008 * (i % 3)), (boards(n, -37 + 2 * (i % 3), 28 + 3 * (i % 3), 27, 0.32), 0.05))
    glass = mix(*[(bell(float(r.uniform(3100, 5200)), 0.5, 'glass', 0.35, 0.5, name=(n, k_)), 0.03 + 0.06 * k_ * float(r.uniform(0.6, 1.5)), float(r.uniform(0.3, 1.0))) for k_ in range(2 + i % 3)]); return inside(mix((lp(x, 1000, 1), 0), (lev(glass, -48), 0)), 'room', 0.18)
@sound('hotel_whisper', 6, VOICE - 4, fade=0.2)
def _(n, i):
    """The room number, said by nobody, close enough to feel it on one's neck."""
    x = whispered(babble(n, 3 + i % 3, ('sly', 'soft', 'old')[i % 3], 'she' if i % 2 else 'he', (1.0, 1.06, 1.14)[i % 3], 1.15, 0.2)); return inside(mix((lev(x, -23), 0.10), (lev(breath(n, 0.5, 'in', 1250), -35), 0), (lev(cloth(n, 0.5, 0.8), -40), 0.05)), 'close', 0.4)
@sound('hotel_creak', 5, SMALL, fade=0.3)
def _(n, i):
    """An old house turns over in its sleep."""
    n = pick(n)
    d = (1.1, 0.8, 1.5, 0.95, 1.25)[i]; f0, f1 = ((14, 33), (38, 22), (11, 24), (46, 60), (26, 12))[i]; b = ((190, 440, 960, 1900), (260, 610, 1300, 2500), (150, 350, 800, 1650), (330, 760, 1600, 2900), (210, 500, 1080, 2100))[i]
    return inside(mix((lev(creak(n, d, f0, f1, tuple((q, 10) for q in b), 0.4), -24), 0), (lev(knock(n, b[0] * 0.8, 0.3, 0.09, 'wood', 0.8), -30), (0.0, d * 0.9, 0.2, d * 0.5, d)[i]), (lev(thud(n, 58, 0.3), -36), 0.05)), 'hall', 0.28)
@sound('hotel_shiver', 3, SMALL, fade=0.2)
def _(n, i):
    """One's own breath, drawn in little pieces."""
    d = (0.95, 0.8, 1.1)[i]; x = breath(n, d, 'in', (1150, 1300, 1040)[i], 1.0); x = x * (0.45 + 0.55 * (0.5 + 0.5 * np.sin(TAU * np.cumsum(line(len(x) / SR, (0, 9), (len(x) / SR, 14))[:len(x)]) / SR)) ** 1.5)
    return inside(mix((lev(x, -25), 0), (lev(thud(n, 52, 0.4, 0.5), -28), 0.03), (lev(cloth(n, 0.4, 0.8), -35), 0.1), (lev(breath((n, 2), 0.6, 'out', 820), -34), d + 0.05)), 'close', 0.25)
@sound('hotel_heart', 3, THING - 2, fade=0.05)
def _(n, i): return inside(mix((heart(n, 0, 56 + 1.5 * i, 0.235), 0), (lev(burst(n, (130, 0.8, 0.07, 1.0)), -33), 0), (lev(cloth(n, 0.2, 0.9), -44), 0.02)), 'close', 0.12)
@sound('hotel_unfolds', 5, THING - 1, fade=0.1)
def _(n, i):
    """A piece of floor is put where there was none, as a page stands up in a book for children."""
    a = (0.10, 0.12, 0.09, 0.13, 0.11)[i]; f = (205, 230, 185, 250, 215)[i]; return inside(mix((lev(paper(n, 0.22, 0.6), -28), 0), (lev(whoosh(n, 0.22, 260, 900, 0.6, 0.9), -29), 0), (lev(knock(n, f, 0.45, 0.085, 'wood', 0.8), -23), a), (lev(burst(n, (260, 0.9, 0.06, 1.0), (1100, 0.9, 0.03, 0.5)), -25), a), (lev(knock((n, 2), f * 1.34, 0.4, 0.06, 'wood', 0.5), -29), a + 0.055)), 'room', 0.2)
@sound('hotel_right', 2, THING, fade=0.7)
def _(n, i):
    """So it is meant: the lamp over the door comes on, and somebody behind the desk nods."""
    a, b, c = (('C5', 'E5', 'A5'), ('D5', 'G5', 'B5'))[i]; return halo(mix((lev(reverse(shaped(noise(0.35, n, 400, 3000), 0.2, 0.02)), -40), 0), (lev(notes(n, ((a, 0), (b, 0.11, 0.9), (c, 0.24, 0.85)), 'celesta', 2.0, 0.7), -23), 0.05), (lev(shaped(mix(*[(piano(hz(q), 3.2, 0.35, name=(n, q)), 0.012 * k) for k, q in enumerate((('A2', 'E3', 'C4'), ('G2', 'D3', 'B3'))[i])]), 0.002, 2.2), -26), 0.05), (lev(click(n, 1100, -30), -34), 0.0)), 0.25, 'dream', 1.6)
@sound('hotel_wrong', 2, THING + 1, fade=0.6)
def _(n, i):
    """And so it is not. A key that does not belong to this chord, a floor a hand's breadth lower than it was."""
    a = (('E3', 'F3', 'B3'), ('D3', 'Eb3', 'A3'))[i]; d = 1.8; return inside(mix((lev(shaped(mix(*[(faster(piano(hz(q), 3.0, 0.55, name=(n, q)), line(3.0, (0, 1.0), (0.5, 1.0), (3.0, 0.92))), 0.0) for q in a]), 0.002, 2.0), -22), 0), (lev(thud(n, 48, 0.7, 0.8), -21), 0), (lev(whoosh(n, 1.1, 520, 140, 0.15, 1.1), -26), 0.03), (lev(brass((n, 'far'), 1180, 0.5, 0.6), -36), 0.02), (lev(creak(n, 0.7, 34, 17, ((210, 9), (480, 10), (1010, 9)), 0.4), -32), 0.25)), 'hall', 0.3)
@sound('hotel_whale', 1, CALL - 2, fade=1.5, q=2)
def _(n, i):
    """Behind the rain, behind the window that is as high as a tree, something passes that has never been told how large it is."""
    a = song(n, ((0, 84), (1.8, 118), (3.6, 172), (5.0, 141), (7.2, 79)), 7.2, 0.35); b = song((n, 2), ((0, 150), (1.4, 176), (2.6, 128), (4.0, 112)), 4.0, 0.3); return lp(mix((lev(a, -20), 0), (lev(b, -25), 6.6), (lev(shaped(thud(n, 33, 6.0, 0.2), 1.6, 2.4), -31), 0.6)), 1500, 1)

# ------------------------------------------------------------------------------------------------------------------ the dancing. How long each lasts is known to the room (PartyRoom.LONG), and must be exact

def tooth(f):
    """The steel comb is as old as the house, and more than one of its teeth has gone flat. It is always the same ones."""
    r = seed(('tooth', round(12 * math.log2(f / 440)))); return f * 2 ** ((float(r.uniform(-32, -13)) if r.uniform() < 0.3 else float(r.uniform(-4, 4))) / 1200)
def steel(f, s, v, n): return box(tooth(f), s, v, n)
def comb(name, bars, bpm=172):
    """The box on the table by the wall, the same as stands on so many shelves; only that this one has been taught to waltz, and that somewhere under its steel one hears those it was taught by. One line; so many bars of three."""
    p = Page(name, bpm, 0.0, 0.004); a = [('A2', 'C4+E4'), ('E2', 'B3+E4'), ('F2', 'A3+C4'), ('C3', 'G3+C4'), ('C3', 'G3+E4'), ('G2', 'B3+D4'), ('F2', 'A3+D4'), ('C3', 'E3+C4'), ('F2', 'A3+C4'), ('E2', 'G#3+D4'), ('A2', 'C4+E4'), ('E2', 'G#3+D4')]; a = (a * 3)[:bars]; n = [q for q in read(' '.join([TUNE_] * 3)) if q[1] < bars * 3]
    p.play('low', steel, ' '.join(f'{b}:3:0.9' for b, _ in a), 0, 12).play('low', steel, ' '.join(f'-:1 {c}:1:0.5 {c}:1:0.45' for _, c in a), 0, 12).play('comb', steel, n, 0, 12).play('comb', steel, n, 0, 0, 0.45).play('bow', bow(0.7, 0.12, 0.25, 3), [(f, b, l, v * 0.8) for f, b, l, v in n], 0, -12).play('bow', hrp, ' '.join(f'{b}:3:0.8' for b, _ in a), 0, 0, 0.8)
    for k in range(bars * 6): p.put('teeth', tick((name, 'teeth', k % 9), 1800, 7000, 0.003), p.sec(0.5 * k), 0.5 if k % 2 else 0.9)
    return p.done(dict(low=(-24, 'wood', 0.35), comb=(-20, 'wood', 0.35), bow=(-29, 'room', 0.4), teeth=(-40, 'wood', 0.2)), bars * 3, 1.0, 0.0, 0.2).mean(axis=0)
def dance(name, d, down, trips=()):
    """It plays, and then its spring gives out: slower, lower, and nothing. trips: moments at which it stumbles and catches itself."""
    x = T(d); r = np.ones(len(x)); u = np.clip((x - (d - down)) / down, 0, 1); r = r * (1 - 0.86 * u ** 1.7)
    for t in trips: r = r * (1 - 0.62 * np.exp(-((x - t) / 0.085) ** 2))
    y = comb(name, int(d * 172 / 180) + 3); y = fit(faster(y, r), len(x)); y = eq(hp(y, 110), ('peak', 1300, 2, 0.8)); whirr = noise(d, (name, 'spring'), 1800, 6500, 0.3) * r * (0.6 + 0.4 * wander(d, 0.05, (name, 'w')))
    return mix((lev(y, -22), 0), (lev(whirr, -46), 0), (lev(knock((name, 'pin'), 1300, 0.7, 0.02, 'wood', 0.2), -34), 0), d=d) * line(d, (0, 0), (0.004, 1), (d - down, 1), (d - 0.12, 0.5), (d - 0.01, 0), (d, 0))
EXACT = dict(keep=True, q=3)
@sound('hotel_waltz_long', 1, THING, **EXACT)
def _(n, i): return dance(n, 7.5, 1.9)
@sound('hotel_waltz_short', 1, THING, **EXACT)
def _(n, i): return dance(n, 5.2, 1.7)
@sound('hotel_waltz_false', 1, THING, **EXACT)
def _(n, i): return dance(n, 3.6, 1.3, (0.72, 1.62))

# ------------------------------------------------------------------------------------------------------------------ what is heard through a door before it is opened

def behind(x, d=2.9, cut=560, leak=0.06):
    """Two fingers of oak: what is left of a thing is its lower half, and a very little that comes in under the door."""
    y = inside(x, 'room', 0.4); return fit(lp(y, cut, 2) + bp(y, 1500, 5000, 1) * leak, int(SR * d)) * swell(d, 0.35, 0.45)
HUSH = dict(fade=0.2, q=2)
@sound('hotel_behind_water', 2, SMALL, **HUSH)
def _(n, i): d = 2.9; return behind(mix((lev(pour(n, d, (240, 330)[i], (270, 300)[i]), -22), 0), (lev(paint(d, lambda t, f: hum(f, 900, 0.9) + 0.5 * hum(f, 2600, 0.8), n, 512), -26), 0), (lev(bubbles(n, d, 14, 260, 900), -27), 0)), d, 700)
@sound('hotel_behind_snore', 2, SMALL, **HUSH)
def _(n, i): return behind(mix((lev(snore(n, 1.25, 58 + 6 * i, 1.25), -21), 0.1), (lev(breath(n, 1.1, 'out', 520, 1.3), -27), 1.5)), 2.9, 620)
@sound('hotel_behind_music', 2, SMALL, **HUSH)
def _(n, i): y = comb((n, 'r'), 5, 150)[int(SR * (0.0, 2.4)[i]):]; return behind(fit(y, int(SR * 2.9)), 2.9, 640)
@sound('hotel_behind_fire', 2, SMALL, **HUSH)
def _(n, i): d = 2.9; return behind(mix((lev(fire(n, d, 13, 0.7, 0.1), -22), 0), (lev(paint(d, lambda t, f: hum(f, 105, 0.8), (n, 'draught'), 1024) * (0.6 + 0.4 * wander(d, 0.4, n)), -24), 0), (lev(knock(n, 260, 0.4, 0.06, 'wood', 0.6), -29), 1.1 + 0.6 * i)), d, 1300, 0.12)
@sound('hotel_behind_wind', 2, SMALL, **HUSH)
def _(n, i): d = 2.9; return behind(mix((lev(wind(n, d, 300, 0.7, 0.45, 1.0, 0.7), -21), 0), (lev(wind((n, 2), d, 130, 0.5, 0.8, 1.4), -24), 0)), d, 1100, 0.10)
@sound('hotel_behind_steps', 2, SMALL, **HUSH)
def _(n, i): return behind(mix(*[(mix((lev(foot((n, k), (120, 0.8, 0.11, 1.0), (420, 0.9, 0.06, 0.6), (1500, 0.9, 0.02, 0.12)), -21), 0), (boards((n, k), -30, 40, 58, 0.2), 0.05)), 0.12 + (0.62, 0.55)[i] * k) for k in range(4 + i)]), 2.9, 620)
@sound('hotel_behind_phone', 2, SMALL, **HUSH)
def _(n, i): return behind(lev(ringing(n, 1.25, 21.5 + i, tail=1.0), -20), 2.9, 1900, 0.10)
@sound('hotel_behind_clock', 2, SMALL, **HUSH)
def _(n, i): return behind(mix(*[(lev(add(knock((n, k), (1500, 1220)[k % 2], 0.7, 0.03, 'wood', 0.3), knock((n, k, 2), 270, 0.3, 0.07, 'wood', 0.8)), -21), 0.12 + 0.5 * k) for k in range(6)]), 2.9, 1500, 0.16)
@sound('hotel_behind_lift', 2, SMALL, **HUSH)
def _(n, i): return behind(hoist(n, 2.9, 58 + 6 * i, 0.5, 0.3), 2.9, 900)

# ------------------------------------------------------------------------------------------------------------------ the staff

def brazen(x, name, db=-22):
    """A voice inside a bell of brass: every word of it rings on a little after it has been said."""
    y = add(eq(x, ('low', 220, -5), ('peak', 1500, 3, 0.8)) * 0.75, ring(x, hz('A4'), 9) * 0.35, ring(x, hz('A5'), 16) * 0.55, ring(x, hz('A6'), 26) * 0.9, ring(x, hz('A6') * 2.37, 24) * 0.45); return lev(inside(y, 'glass', 0.10, 0.9), db)
@sound('hotel_porter_speak', 5, VOICE, fade=0.3)
def _(n, i):
    """Mister Five-To bids one good evening. He has no mouth; he has never needed one."""
    k = (5, 7, 6, 4, 8)[i]; return inside(mix((lev(cloth(n, 0.45, 0.6), -36), 0), (desk_bell(n, hz('A6'), 1.2, 0.8, -37), 0.05) if i % 2 == 0 else (lev(brass(n, 1700, 0.08, 0.5), -40), 0), (brazen(babble(n, k, 'old', 'he', (1.04, 1.08, 1.02, 1.06, 1.05)[i], 1.02, 0.3), n), 0.14)), 'room', 0.18)
@sound('hotel_porter_angry', 2, VOICE + 3, fade=0.5)
def _(n, i):
    """A cough, and his own bell, struck from within."""
    return inside(mix((desk_bell(n, hz('A6') * 0.97, 1.6, 1.1, -22, 0.0003), 0), (desk_bell((n, 2), hz('A6') * 0.955, 1.4, 1.0, -25, 0.0003), 0.13), (desk_bell((n, 3), hz('A6') * 0.94, 2.0, 1.4, -23, 0.0003), 0.27), (brazen(babble(n, 2, 'old', 'he', 1.16, 0.9, ipa=('hˈʌm, ˈɛhəm!', 'ˈɑ, nˈoʊ noʊ.')[i]), n, -20), 0.36)), 'room', 0.2)
@sound('hotel_porter_hurt', 2, HURT - 1, fade=0.5)
def _(n, i): return inside(mix((desk_bell(n, hz('A6') * (0.93, 0.90)[i], 1.8, 1.3, -20, 0.0003), 0), (lev(burst(n, (210, 0.9, 0.07, 1.0), (900, 0.9, 0.04, 0.6)), -24), 0), (brazen(babble(n, 1, 'old', 'he', 1.05, 0.8, ipa=('ˈoʊ!', 'hˈɑː!')[i]), n, -23), 0.05), (lev(cloth(n, 0.3, 0.5), -32), 0.05)), 'room', 0.2)

def case_(x): return lp(x, 2100, 1) * 0.55 + ring(x, 205, 3.5) * 0.8 + ring(x, 470, 5) * 0.55 + ring(x, 1050, 6) * 0.25                                     # what is said inside a suitcase
def hinged(name, k, db=-26, gap=0.085):
    """What he says he says with his locks."""
    r = seed((name, 'hinged')); t = 0.0; p = []
    for j in range(k): p.append((snap((name, j), float(r.choice([1750, 1980, 2240])) * float(r.uniform(0.97, 1.03)), db - 1.5 * (j % 2)), t)); t += gap * float(r.choice([1, 1, 1.7])) * float(r.uniform(0.92, 1.08))
    return mix(*p)
@sound('hotel_bellhop_step', 6, STEP + 4)
def _(n, i):
    """Thin legs, small hard shoes, and three suitcases on top of them; the carpet takes most of it."""
    return inside(mix((lev(burst(n, (150, 0.8, 0.06, 1.0), (520, 0.9, 0.035, 0.7), (1900, 0.9, 0.015, 0.25)), -25), 0), (hide(n, 0.10, 46 + 5 * i, 70 + 3 * i, -33), 0.03), (lev(brass(n, 2050 + 90 * i, 0.05, 0.7), -41), 0.045)), 'close', 0.25)
@sound('hotel_bellhop_locks', 5, SMALL + 3)
def _(n, i):
    """Click, clack-clack: is there anything one may do for you?"""
    n = pick(n)
    return inside(mix((hinged(n, (3, 2, 4, 3, 5)[i], -25, (0.105, 0.12, 0.085, 0.095, 0.07)[i]), 0.04), (hide(n, 0.22, 38, 56, -32), 0), (lev(knock(n, 240, 0.3, 0.07, 'wood', 0.7), -32), 0.04)), 'room', 0.15)
@sound('hotel_bellhop_grab', 2, THING + 2, fade=0.12)
def _(n, i):
    """The lid flies up, what was yours goes in, the lid comes down."""
    return inside(mix((snap(n, 2300, -26), 0), (hide(n, 0.16, 50, 105, -28), 0.02), (lev(whoosh(n, 0.24, 380, 1500, 0.6, 0.8), -24), 0.05), (lev(burst(n, (145, 0.8, 0.12, 1.0), (450, 0.9, 0.06, 0.8), (1500, 0.9, 0.02, 0.3)), -19), 0.27), (snap((n, 2), 1900, -23), 0.30), (snap((n, 3), 2050, -25), 0.38), (lev(case_(babble(n, 1, 'small', 'he', 0.92, 0.6, ipa=('hˈiː!', 'hˈɪ hɪ!')[i])), -25), 0.46)), 'room', 0.15)
@sound('hotel_bellhop_pleased', 3, SMALL + 4, fade=0.12)
def _(n, i):
    """A lid lifted as others lift a hat."""
    t = ((0, 0.12, 0.24, 0.42), (0, 0.16, 0.24, 0.40), (0, 0.10, 0.20, 0.30, 0.46))[i]; return inside(mix(*[(snap((n, k), (1800, 2020, 2270, 2550, 2400)[k], -26), q) for k, q in enumerate(t)], (hide(n, 0.3, 44, 66, -31), 0.08), (lev(case_(babble(n, 1, 'soft', 'he', 0.9, 1.0, shut=0.55, ipa=('m hˈʌm!', 'mˈʌm.', 'ˈʌ hˈʌm!')[i])), -24), t[-1] + 0.04)), 'room', 0.15)
@sound('hotel_bellhop_hurt', 3, HURT - 1, fade=0.1)
def _(n, i): return inside(mix((lev(burst(n, (165, 0.9, 0.11, 1.0), (520, 0.9, 0.06, 0.8), (1700, 0.9, 0.02, 0.3)), -20), 0), (hide(n, 0.24, 90, 52, -26), 0.02), (hinged(n, 2 + i % 2, -27, 0.06), 0.06), (lev(case_(babble(n, 1, 'small', 'he', 0.9, 0.7, ipa=('ˈʌf!', 'ˈoʊ!', 'hˈʌ!')[i])), -22), 0.03)), 'room', 0.14)

def squeal(name, d, f0, f1, grit=0.2):
    """Dry iron on dry iron, once round: a note that is rubbed and not struck."""
    x = T(d); f = line(d, (0, f0), (d * 0.55, f1), (d, f0 * 0.94)) * (1 + 0.036 * wander(d, 0.010, (name, 'j'), -1, 1)); ph = np.cumsum(f) / SR; y = sum(np.sin(TAU * h * ph + 0.6 * h) / h ** 1.2 for h in range(1, 7)); y = y * (1 - grit + grit * wander(d, 0.007, (name, 'g')) ** 1.5 * 1.8)
    return (y * 0.6 + ring(y, f0 * 2.1, 4) * 0.5 + ring(noise(d, (name, 'n'), 600, 9000), f1, 6) * 0.65) * swell(d, d * 0.3, d * 0.45)
@sound('hotel_cart_squeak', 4, THING, fade=0.05)
def _(n, i):
    """The bad wheel, once round. One hears it two corridors before one sees the lantern."""
    n = pick(n)
    d = (0.25, 0.22, 0.28, 0.24)[i]; f = (1780, 1850, 1700, 1820)[i]; r_ = d + 0.35; return inside(mix((lev(squeal(n, d, f, f * (1.06, 1.02, 1.10, 1.04)[i]), -23), 0), (lev(squeal((n, 2), 0.12, f * 0.82, f * 0.80), -33), d + 0.05), (lev(paint(r_, lambda t, h: (hum(h, 90, 0.7) + 0.6 * hum(h, 220, 0.8) + 0.2 * hum(h, 700, 0.9)) * np.interp(t, [0, 0.08, r_ * 0.6, r_], [0, 1, 0.6, 0]), n, 512), -29), 0)), 'hall', 0.5)
@sound('hotel_cart_roll', 4, THING - 1, fade=0.05)
def _(n, i):
    """Four wheels, one of them bad, forty suitcases and a lantern, coming down a carpet at a run."""
    n = pick(n)
    d = 0.86; w = lambda t: 0.72 + 0.28 * np.sin(TAU * 5.8 * t + i); x = paint(d, lambda t, f: (hum(f, 78, 0.7) + 0.7 * hum(f, 190, 0.8) + 0.25 * hum(f, 640, 0.9)) * w(t) * np.sin(math.pi * np.clip(t / d, 0, 1)) ** 0.8, n, 512); r = seed(n)
    rattle = mix(*[(add(brass((n, k), float(r.uniform(650, 1900)), 0.08, 0.8) * 0.6, burst((n, k), (420, 0.9, 0.03, 1.0), (1500, 0.9, 0.02, 0.4)) * 0.8), d * (0.12 + 0.76 * k / 6) + 0.02 * float(r.uniform(-1, 1)), float(r.uniform(0.3, 1.0))) for k in range(6)], d=d); return inside(mix((lev(x, -21), 0), (lev(rattle, -29), 0), (lev(squeal((n, 'w'), 0.20, 1780, 1860), -35), 0.12 * i)), 'hall', 0.2)
@sound('hotel_cart_take', 2, BIG - 2, fade=0.5)
def _(n, i):
    """The knees go, the velvet comes over one's head, and then it is only wheels, for a long way."""
    d = 1.9; roll = paint(d, lambda t, f: (hum(f, 84, 0.7) + 0.7 * hum(f, 200, 0.8) + 0.3 * hum(f, 700, 0.9)) * (0.7 + 0.3 * np.sin(TAU * 6.2 * t)) * np.interp(t, [0, 0.15, 1.0, d], [0, 1, 0.6, 0]), (n, 'away'), 512); r = seed(n)
    fall = scatter((n, 'bags'), 7, 0.55, lambda k: burst(k, (170, 0.9, 0.10, 1.0), (560, 0.9, 0.05, 0.7)), thin=1.2)
    return inside(mix((lev(whoosh(n, 0.35, 200, 1000, 0.8, 1.0), -20), 0), (lev(burst(n, (68, 0.7, 0.30, 1.0), (240, 0.8, 0.12, 0.8), (1200, 1.0, 0.04, 0.35)), -14), 0.26), (lev(brass(n, 520, 0.5, 0.9), -22), 0.27), (lev(fall, -20), 0.30), (lev(cloth(n, 0.8, 0.7), -20), 0.34), (lev(roll, -19), 0.55), *[(lev(squeal((n, k), 0.25, 1780, 1840 - 40 * k), -29 - 2 * k), 0.75 + 0.42 * k) for k in range(3)], (lev(breath(n, 0.35, 'in', 1300), -27), 0.30)), 'hall', 0.3)

@sound('hotel_paperer_ripple', 4, THING - 2, fade=0.2)
def _(n, i):
    """The pattern on the wall lifts, goes along, and lies down again, and the paste under it cracks."""
    n = pick(n)
    d = (0.95, 0.75, 1.15, 0.85)[i]; a, b = ((480, 1350), (1400, 520), (420, 980), (1150, 600))[i]; g = lambda t, f: (hum(f, a * (b / a) ** (t / d), 0.75) + 0.45 * hum(f, 3400, 0.7) + 0.4 * hum(f, 170, 0.8)) * np.interp(t, [0, d * 0.35, d * 0.7, d], [0, 1, 0.7, 0]) ** 1.2
    x = paint(d, g, (n, 'slide'), 512) * (0.35 + 0.65 * wander(d, 0.03, (n, 'folds')) ** 1.3); c = grains(d, lambda t: 46 * math.sin(math.pi * min(1, t / d)), lambda r, t: ring(noise(0.008, (n, 'c', round(t, 4)), 500, 8000), float(r.uniform(900, 3600)), 3) * die(0.008, 0.006) * float(r.exponential(0.8)), (n, 'paste')); return inside(mix((lev(x, -23), 0), (lev(c, -31), 0), (lev(paper((n, 2), 0.4, 0.4), -31), d * 0.45), (lev(knock(n, 150, 0.2, 0.10, 'wood', 0.9), -33), d * 0.3)), 'room', 0.2)
@sound('hotel_paperer_grab', 2, CALL - 1, fade=0.2)
def _(n, i):
    """Flat hands, a great many of them, all of the same flower."""
    return inside(mix((lev(tear(n, 0.38, 0.4), -22), 0), (lev(whoosh(n, 0.3, 300, 1500, 0.7, 0.9), -23), 0), *[(lev(burst((n, k), (240, 0.9, 0.07, 1.0), (850, 0.9, 0.035, 0.8), (2600, 0.9, 0.015, 0.3)), -20 - 1.5 * k), 0.21 + 0.065 * k) for k in range(4)], (lev(paper((n, 2), 0.7, 0.8), -22), 0.30), (lev(creak(n, 0.5, 30, 52, ((260, 9), (600, 10), (1250, 9)), 0.4), -29), 0.45), (lev(breath(n, 0.3, 'in', 1400), -30), 0.18)), 'room', 0.18)
@sound('hotel_paperer_let_go', 2, THING, fade=0.3)
def _(n, i): return inside(mix((lev(reverse(paper(n, 0.5, 0.7)), -25), 0), (lev(tear(n, 0.6, 0.6) * line(0.6, (0, 1), (0.6, 0.2)), -26), 0.05), (lev(cloth(n, 0.5, 0.4), -28), 0.3), (lev(whoosh(n, 0.8, 900, 260, 0.2, 0.9), -27), 0.35), (lev(crumbs(n, 18, 0.7, 700, 3000, 0.005), -33), 0.3)), 'room', 0.2)

@sound('hotel_liftman_speak', 4, VOICE - 1, fade=0.15)
def _(n, i):
    """Behind a white glove, where a mouth would be: ahem. Which floor?"""
    v = babble(n, (1, 1, 3, 4)[i], 'old', 'he', (1.12, 1.18, 1.10, 1.14)[i], 0.9, 0.2, ipa=('ˈɛhəm.', 'hˈʌm hˈʌm.', None, None)[i]); return inside(mix((lev(cloth(n, 0.25, 0.5), -35), 0), (lev(eq(v, ('low', 260, -6), ('peak', 620, 4, 1.2)), -22), 0.10), (lev(burst(n, (420, 0.9, 0.05, 1.0), (1500, 0.9, 0.03, 0.6)), -31), 0.10)), 'well', 0.28)

CAT = dict(i=[(820, 190, 0), (2900, 320, -7), (4300, 500, -17), (6600, 800, -25)], a=[(1560, 270, 0), (2650, 320, -8), (4300, 520, -17), (6400, 800, -24)], e=[(1250, 240, 0), (2850, 320, -7), (4300, 520, -17), (6500, 800, -25)],
    u=[(620, 150, 0), (1300, 260, -13), (3000, 420, -28), (4600, 600, -34)], m=[(480, 120, 0), (1500, 320, -24), (3000, 420, -31), (4600, 600, -38)])                                      # where a throat as long as a finger answers
def mew(name, d, tune, path, breath_=0.05, rough=0.012, db=-22):
    """A small throat that means one thing."""
    f = line(d, *tune) * (1 + 0.008 * np.sin(TAU * 6.2 * T(d)) + 0.012 * wander(d, 0.07, (name, 'w'), -1, 1)); y = throat(cords(f, d, rough, breath_, 0, 0.80, name), [(t, CAT[v]) for t, v in path]); return lev(eq(y, ('low', 330, -4)) * line(d, (0, 0), (0.05, 0.7), (d * 0.35, 1), (d * 0.72, 0.5), (d, 0)), db)
@sound('hotel_cat_mew', 5, VOICE - 3, fade=0.12)
def _(n, i):
    """The Cat with no Number would like something to be opened."""
    a = (dict(d=0.72, tune=((0, 450), (0.16, 560), (0.40, 535), (0.72, 420)), path=[(0, 'm'), (0.10, 'i'), (0.24, 'a'), (0.46, 'a'), (0.66, 'u'), (0.72, 'm')]), dict(d=0.48, tune=((0, 340), (0.26, 555), (0.48, 410)), path=[(0, 'm'), (0.17, 'e'), (0.36, 'e'), (0.48, 'm')]), dict(d=0.98, tune=((0, 470), (0.22, 545), (0.62, 520), (0.98, 380)), path=[(0, 'm'), (0.12, 'i'), (0.30, 'a'), (0.64, 'a'), (0.90, 'u'), (0.98, 'm')]),
        dict(d=0.52, tune=((0, 520), (0.14, 610), (0.52, 480)), path=[(0, 'i'), (0.13, 'a'), (0.30, 'a'), (0.48, 'u'), (0.52, 'm')]), dict(d=0.56, tune=((0, 350), (0.32, 575), (0.56, 500)), path=[(0, 'm'), (0.18, 'e'), (0.42, 'a'), (0.56, 'm')]))[i]
    x = mew(n, **a)
    if i in (1, 4): q = T(a['d'])[:len(x)]; x = x * (1 - 0.30 * np.interp(q, [0, a['d'] * 0.5, a['d'] * 0.8], [1, 0.8, 0]) * (0.5 + 0.5 * np.sin(TAU * 23 * q)) ** 0.7)                    # (a greeting: the first half of it is rolled)
    return inside(mix((x, 0), (lev(breath(n, 0.2, 'out', 2200, 0.7), -40), a['d'])), 'room', 0.18)
def purring(name, d, rate=27.0):
    """In, and out, and in: a little motor with fur on it. Twenty-seven soft blows a second, strong on the breath in, and hardly there on the breath out."""
    x = T(d); r = seed((name, 'purr')); u = (x / 1.5 + 0.04) % 1.0; a = np.interp(u, [0, 0.04, 0.10, 0.28, 0.38, 0.44, 1], [0, 0.7, 1, 0.75, 0.2, 0, 0]); b = np.interp(u, [0, 0.48, 0.58, 0.74, 0.92, 1.0], [0, 0, 0.7, 1, 0.55, 0])
    f = rate * (1 + 0.06 * a - 0.03 * b + 0.03 * wander(d, 0.10, (name, 'r'), -1, 1)); ph = np.cumsum(f) / SR; beat = ph.astype(int); amp = r.uniform(0.7, 1.3, beat[-1] + 2)[beat]; turn = r.uniform(-0.15, 0.15, 40); puffs = (0.5 + 0.5 * np.sin(TAU * ph)) ** 5
    buzz = lambda *hills: sum(sum(g * math.exp(-0.5 * (math.log2(rate * k / h) / w) ** 2) for h, w, g in hills) * np.sin(TAU * k * ph + turn[k]) for k in range(2, 36))
    fur = paint(d, lambda t, q: curve(q, (45, -10), (90, -2), (180, 0), (270, -2), (410, -24), (1000, -32), (3000, -36), (9000, -44)), (name, 'fur'), 256); air = paint(d, lambda t, q: curve(q, (600, -30), (1100, -6), (2200, -2), (4500, -4), (7500, -5), (12000, -18)), (name, 'air'), 256)
    return lev(buzz((130, 0.55, 0.85), (280, 0.45, 0.8)) * amp * (a + 0.02), -20) + lev(buzz((150, 0.35, 1.0), (320, 0.35, 0.4)) * amp * (b + 0.02), -30) + lev(fur * (0.1 + 0.9 * puffs) * amp * (a + 0.35 * b), -29) + lev(air * (0.3 + 0.7 * puffs) * (0.7 * a + b), -39)
@sound('hotel_cat_purr', 2, SMALL - 1, fade=0.4)
def _(n, i): d = 6.4; return purring(n, d, 27.0 + 1.2 * i) * swell(d, 0.4, 0.5)
@sound('hotel_cat_hiss', 2, VOICE, fade=0.1)
def _(n, i):
    """The mouth is opened wide, and closes over it."""
    d = (0.88, 0.70)[i]; g = lambda t, f: (0.12 * curve(f, (250, -30), (400, -20), (900, -8), (1900, -1), (3800, 0), (7600, -13), (12500, -16)) + hum(f, 1500 * (1 - 0.40 * t / d), 0.35) + 0.7 * hum(f, 3850 * (1 - 0.20 * t / d), 0.3) + 0.4 * hum(f, 7500, 0.4)) * np.interp(t, [0, 0.022, d * 0.35, d], [0, 1, 0.75, 0])
    return inside(mix((lev(burst(n, (900, 0.9, 0.03, 1.0), (3200, 0.9, 0.02, 0.8)), -28), 0), (lev(paint(d, g, n, 256), -21), 0.01)), 'room', 0.12)

@sound('hotel_dancers_swish', 5, SMALL - 1, fade=0.15)
def _(n, i):
    """Silk goes round, and there is nobody in it."""
    d = (0.95, 0.80, 1.10, 0.90, 1.0)[i]; return inside(mix((lev(whoosh(n, d, 260, (760, 900, 690, 820, 740)[i], (0.45, 0.6, 0.5, 0.35, 0.55)[i], 1.0, 0.5), -25), 0), (lev(cloth(n, d, 0.35), -28), 0), (lev(foot((n, 'heel'), (170, 0.8, 0.05, 0.8), (900, 0.9, 0.03, 0.6), (2600, 0.9, 0.012, 0.3)), -36), d * 0.3), (lev(foot((n, 'heel', 2), (170, 0.8, 0.05, 0.8), (980, 0.9, 0.03, 0.6), (2600, 0.9, 0.012, 0.3)), -38), d * 0.66)), 'hall', 0.35)
@sound('hotel_dancers_turn', 2, THING, fade=0.5)
def _(n, i):
    """All of them stop at once, and have no faces, and have turned them to you."""
    r = seed(n); return inside(mix(*[(lev(cloth((n, k), 0.36, 0.4, 0.08), -27 - k), 0.02 * k + 0.02 * float(r.uniform(0, 1))) for k in range(5)], (lev(mix(*[(foot((n, 'f', k), (150, 0.8, 0.06, 1.0), (760, 0.9, 0.035, 0.6), (2300, 0.9, 0.012, 0.25)), 0.015 * k * float(r.uniform(0.6, 1.4))) for k in range(7)]), -24), 0.05), (lev(reverse(whispered(babble(n, 3, 'sly', 'she'))), -33), 0.05), (lev(strings(hz(('B4', 'C5')[i]), 1.3, 4, 0.5, 0.03, 1.1, n).mean(axis=0) + strings(hz(('C5', 'Db5')[i]), 1.3, 4, 0.5, 0.03, 1.1, (n, 2)).mean(axis=0), -33), 0.12)), 'hall', 0.4)

@sound('hotel_sleeper_snore', 3, SMALL, fade=0.2)
def _(n, i):
    """It is you who are asleep there. You had no idea."""
    d = (1.35, 1.15, 1.5)[i]; return inside(mix((lev(snore(n, d, 54 + 6 * i, 1.1), -24), 0), (lev(breath(n, 1.2, 'out', 600 + 80 * i, 1.1), -31), d + 0.1), (lev(cloth(n, 0.4, 0.85), -40), 0.2)), 'close', 0.3)
@sound('hotel_sleeper_stir', 3, THING - 1, fade=0.2)
def _(n, i): return inside(mix((lev(cloth(n, 0.9, 0.75), -24), 0), (lev(creak(n, 0.5, 24, 44, ((280, 9), (640, 10), (1350, 9)), 0.4), -30), 0.15), (lev(cloth((n, 2), 0.6, 0.6), -27), 0.55), (lev(babble(n, 2, 'sleepy', 'he', (1.05, 0.98, 1.1)[i], 1.3, shut=0.6, ipa=('mˈʊm, hˈʌm.', 'nˈʌɪ, ˈm.', 'hˈʊə, mˈʌm.')[i]), -26), 0.5), (lev(snore(n, 0.7, 60, 1.0), -31), 1.5)), 'close', 0.25)

# ------------------------------------------------------------------------------------------------------------------ the air of its rooms

def asleep(name, d, k=5, cut=620):
    """Behind every door somebody breathes, each at their own pace, and none of them knows about the others."""
    r = seed((name, 'asleep')); out = np.zeros((2, int(SR * d)))
    for j in range(k):
        a, b = float(r.uniform(1.5, 2.1)), float(r.uniform(2.0, 2.8)); one = mix((breath((name, j, 'in'), a, 'in', float(r.uniform(420, 640)), 1.3), 0.0), (breath((name, j, 'out'), b, 'out', float(r.uniform(380, 560)), 1.3), a + 0.15), d=a + b + float(r.uniform(0.5, 1.3)))
        y = np.roll(np.resize(one, int(SR * d)), int(r.uniform(0, 4) * SR)); q = float(r.uniform(0.1, 0.9)) * math.pi / 2; out += np.stack([y * math.cos(q), y * math.sin(q)]) * float(r.uniform(0.4, 1.0))
    return inside(np.stack([lp(c, cut, 1) for c in out]), 'far', 0.5)[:, :int(SR * d)]
def lamps(name, d, hertz=100.0, bright=0.42): return spread(filament(name, d, hertz, bright) * (0.75 + 0.25 * wander(d, 3.0, (name, 'load'))), (name, 'lamps'))
def panes(name, d, cut=1500):
    """Rain, and a wall with a window in it between."""
    return both(lambda s: lp(paint(d, lambda t, f: curve(f, (50, -18), (125, -9), (300, -3), (700, 0), (1500, -2), (3000, -6), (6000, -12), (12000, -26)), (name, s, 'rain'), 1024), cut, 1)) * (0.6 + 0.4 * wander(d + 0.2, 5.0, (name, 'gust')))[:int(SR * d)]

@sound('air_hotel_lobby', 1, AIR - 3, **HOW)
def _(n, i):
    """A hall as high as three floors, with a fire in it, and rain behind the curtains. It is a few minutes to something."""
    d = 40 + S; return mix((lev(bed_(n, d, (42, -12), (80, -2), (165, 0), (420, -11), (1300, -27), (5000, -48), slow=6.0, sway=0.25), -31), 0), (lev(panes(n, d), -36), 0), (lev(both(lambda s: fire((n, s), d, 5, 0.5, 0.06)), -39), 0), (lev(hold(hz('A2'), d, n, 'm', 5, 0.05, 20, 0.7), -38), 0), (lev(hold(hz('E3'), d, (n, 2), 'm', 4, 0.05, 14.7, 0.9, 0.4), -42), 0), (lev(asleep(n, d, 3), -45), 0), d=d)
@sound('air_hotel_corridor', 1, AIR - 4, loop=S, q=2)
def _(n, i):
    """A corridor with doors on both sides. The lamps hum, the air comes from very far along the carpet, and behind the doors they sleep."""
    d = 44 + S; return mix((lev(bed_(n, d, (40, -14), (72, -4), (125, 0), (250, -8), (520, -20), (1500, -36), (6000, -56), slow=7.0, sway=0.3), -31), 0), (lev(gale(n, d, 210, 0.45, 0.55, 5.5, 0.10), -37), 0), (lev(asleep(n, d, 6), -37), 0), (lev(lamps(n, d), -40), 0), (lev(hold(hz('E2'), d, n, 'm', 5, 0.05, 22, 0.9), -40), 0), d=d)
@sound('air_hotel_room', 1, AIR - 6, **HOW)
def _(n, i):
    """A room made up for one. The rain is behind the curtain, and the neighbour behind the wall."""
    d = 36 + S; return mix((lev(bed_(n, d, (50, -8), (105, 0), (230, -7), (600, -21), (2000, -40), (7000, -60), slow=6.0, sway=0.2), -34), 0), (lev(panes(n, d, 900), -37), 0), (lev(asleep(n, d, 2, 480), -42), 0), (lev(both(lambda s: paint(d, lambda t, f: hum(f, 5200, 0.7), (n, s, 'radiator'), 1024)) * (0.5 + 0.5 * wander(d, 4.0, (n, 'steam'))), -53), 0), d=d)
@sound('air_hotel_dread', 1, AIR - 2, **HOW)
def _(n, i):
    """The same corridor, and it is awake. Its lamps are not quite in tune with one another, and the walls draw breath."""
    d = 42 + S; b = np.resize(mix((breath((n, 'in'), 3.4, 'in', 230, 1.9), 0), (breath((n, 'out'), 4.0, 'out', 200, 1.9), 3.9), d=9.1), int(SR * d))
    return mix((lev(hold(hz('E2'), d, (n, 1), 'o', 6, 0.10, 11, 0.6), -31), 0), (lev(hold(hz('F2'), d, (n, 2), 'o', 5, 0.10, 14.7, 0.9, 0.4), -35), 0), (lev(hold(hz('B3'), d, (n, 3), 'u', 4, 0.16, 21, 1.0, 0.6), -43), 0), (lev(gale(n, d, 130, 0.6, 0.6, 4.0), -31), 0), (lev(spread(b), -36), 0), (lev(lamps(n, d, 100.0) + lamps((n, 2), d, 105.6), -42), 0),
        (lev(both(lambda s: paint(d, lambda t, f: hum(f, 1100, 0.8) + 0.4 * hum(f, 3200, 0.6), (n, s, 'paper'), 512) * wander(d, 0.05, (n, s, 'fold')) ** 2 * wander(d, 3.1, (n, s, 'gate')) ** 3), -44), 0), d=d)
@sound('air_hotel_cosy', 1, AIR - 4, **HOW)
def _(n, i):
    """Somebody has lit the fire, and put the kettle by. It rains on everybody else."""
    d = 36 + S; k = both(lambda s: paint(d, lambda t, f: hum(f, 330, 0.25) + 0.4 * hum(f, 3600, 0.8), (n, s, 'kettle'), 1024) * (0.7 + 0.3 * wander(d, 0.09, (n, s, 'simmer')))); return mix((lev(both(lambda s: fire((n, s), d, 9, 0.55, 0.07)), -32), 0), (lev(panes(n, d, 1200), -36), 0), (lev(k, -44), 0), (lev(bed_(n, d, (50, -4), (110, 0), (260, -9), (700, -24), (3000, -46), slow=6.0, sway=0.2), -36), 0), (lev(hold(hz('F2'), d, n, 'm', 5, 0.05, 18, 0.8), -41), 0), (lev(hold(hz('C3'), d, (n, 2), 'm', 4, 0.05, 12, 0.9, 0.3), -43), 0), d=d)
@sound('air_hotel_void', 1, AIR - 3, **HOW)
def _(n, i):
    """There is a door here, and another there, and no house. A rain goes up past them."""
    d = 48 + S; up = both(lambda s: grains(d, 38, lambda r, t: reverse(ring(noise(0.06, (n, s, round(t, 4)), 500, 8000), float(r.uniform(900, 3600)), 2.2) * die(0.06, 0.05)) * float(r.exponential(0.6)), (n, s, 'up')))
    return mix((lev(gale(n, d, 300, 0.5, 1.0, 6.5), -31), 0), (lev(gale((n, 2), d, 95, 0.4, 0.8, 7.0), -32), 0), (lev(up, -41), 0), (lev(hold(hz('A2'), d, (n, 1), 'u', 5, 0.10, 18, 0.8), -36), 0), (lev(hold(hz('E3'), d, (n, 2), 'u', 4, 0.12, 24, 1.0, 0.5), -40), 0), (lev(inside(bowls(n, d, ('E5', 'B4', 'F#5', 'B5'), 8), 'sky', 0.7)[:, :int(SR * d)], -39), 0), (lev(inside(glitter(n, d, 0.4, ('B6', 'E7', 'F#6', 'D7')), 'sky', 0.8)[:, :int(SR * d)], -44), 0), d=d)
@sound('air_hotel_tiles', 1, AIR - 5, **HOW)
def _(n, i):
    """White tiles, and pipes that know everything about everybody."""
    d = 32 + S; pipes = both(lambda s: ring(noise(d, (n, s, 'pipe'), 80, 3000, 0.3), 196, 9) + 0.6 * ring(noise(d, (n, s, 'pipe', 2), 80, 3000, 0.3), 392 * (1 if s == 'l' else 1.01), 11) + 0.25 * ring(noise(d, (n, s, 'pipe', 3), 80, 3000), 1175, 14)) * (0.4 + 0.6 * wander(d, 3.0, (n, 'flow')))
    drips = strewn(n, d, 0.8, lambda k, r: drop(k, float(r.uniform(700, 1600)), 0.07, float(r.uniform(0.2, 0.6))) * float(r.uniform(0.3, 1.0))); return mix((lev(pipes, -34), 0), (lev(bed_(n, d, (60, -6), (140, 0), (330, -6), (900, -20), (4000, -44), slow=5.0, sway=0.2), -34), 0), (lev(inside(drips, 'glass', 0.5)[:, :int(SR * d)], -41), 0), (lev(panes(n, d, 800), -40), 0), d=d)

# ------------------------------------------------------------------------------------------------------------------ what is heard now and then, behind so many doors

from .dreams import crowd
FAR = dict(fade=0.5, q=2)
@sound('hotel_far', 12, SMALL - 2, **FAR)
def _(n, i):
    """A large house at night, with people in it whom one will never meet."""
    r = seed(n); step = lambda k: mix((lev(foot((n, k), (125, 0.8, 0.10, 1.0), (430, 0.9, 0.06, 0.55), (1500, 0.9, 0.02, 0.1)), -23), 0), (boards((n, k), -33, 42, 60, 0.18), 0.05))
    if i == 0: x = mix((lev(whoosh(n, 0.4, 150, 400, 0.7, 1.1, 0.05), -28), 0), (leaf(n, 118, -20), 0.28), (latch(n, 1450, -28), 0.32), (lev(knock((n, 'bolt'), 330, 0.6, 0.06, 'wood', 0.8), -25), 1.15), (lev(knock((n, 'bolt', 2), 300, 0.6, 0.06, 'wood', 0.8), -24), 1.33))                        # somebody has come home
    elif i == 1: x = mix(*[(step(k), 0.58 * k * float(r.uniform(0.97, 1.04))) for k in range(6)], (lev(creak((n, 'door'), 0.45, 56, 28, ((285, 12), (627, 13), (1254, 13))), -28), 4.0), (leaf((n, 'door'), 110, -23), 4.75))                                   # and this one goes down for a glass of water
    elif i == 2: x = mix((hoist(n, 3.6, 60, 0.6, 0.6), 0), (lev(bell(hz('D6'), 2.2, 'chime', 1.7, 0.5, name=n), -24), 3.7), (lev(burst((n, 'gate'), (480, 0.9, 0.05, 1.0), (1600, 0.9, 0.03, 0.6)), -26), 4.4))                                      # the lift goes by with nobody in it
    elif i == 3: x = mix((lev(shaped(crowd(n, 4.2, 6), 0.8, 1.2), -24), 0), (lev(fit(comb((n, 'r'), 7, 150), int(SR * 4.2)) * swell(4.2, 1.0, 1.4), -26), 0), (clink(n, 2100, -30, 0.5), 1.6), (clink((n, 2), 2350, -32, 0.5), 1.72))                                   # the party
    elif i == 4: x = mix((lev(ringing(n, 1.0, 21.5, tail=0.8), -23), 0), (lev(ringing((n, 2), 1.0, 21.5, tail=0.3), -23), 2.6), (lev(knock(n, 600, 0.6, 0.04, 'wood', 0.4), -28), 3.95), (lev(lp(babble(n, 2, 'old', 'he', 1.0, 1.0, ipa='ˈɑː, jˈɛ.'), 900, 1), -27), 4.3))        # it is answered
    elif i == 5: x = mix(*[(piano(hz(q), 2.8, 0.34, name=(n, k)), 0.46 * t, 0.9) for k, (q, t) in enumerate((('E4', 0), ('G4', 1), ('A4', 2), ('G4', 3), ('E4', 5), ('D4', 6), ('C4', 7), ('C3', 0), ('E3', 3.02), ('G2', 6.0)))])                       # in the lobby somebody has sat down at the piano
    elif i == 6: x = mix((lev(wireless(babble(n, 13, 'old', 'he', 1.0, 0.95, 0.35)), -22), 0.2), (lev(wireless(noise(5.0, (n, 'hiss'), 300, 5000, 0.4)) * swell(5.0, 0.2, 0.4), -36), 0))                              # the news, of whatever day it is in there
    elif i == 7: d = 3.4; x = mix((lev(add(ring(noise(d, (n, 'p'), 80, 3000, 0.3), 262, 8), bubbles(n, d, 12, 180, 620) * 0.4) * swell(d, 0.4, 1.0), -23), 0), *[(lev(bell(410 * float(r.uniform(0.98, 1.02)), 0.5, 'anvil', 0.3, 0.6, name=(n, k)), -26 - 2 * k), 2.4 + 0.23 * k) for k in range(4)])                       # a bath is let out
    elif i == 8: shoe = lambda k: mix((lev(burst((n, k), (112, 0.8, 0.13, 1.0), (380, 0.9, 0.07, 0.8), (1300, 0.9, 0.02, 0.3)), -21), 0), (lev(burst((n, k, 2), (150, 0.8, 0.09, 1.0), (460, 0.9, 0.05, 0.6)), -27), 0.13)); x = mix((shoe(1), 0), (shoe(2), 3.3))                                                                    # one shoe. And everybody waits for the other
    elif i == 9: x = stroke(n, -22)                                                                # one
    elif i == 10: x = mix((lev(knock(n, 240, 0.35, 0.07, 'wood', 0.7), -26), 0), *[(clink((n, k), float(r.uniform(1700, 2900)), -28 - k, 0.4), 0.05 + 0.09 * k * float(r.uniform(0.6, 1.5))) for k in range(5)], (lev(cloth(n, 0.5, 0.6), -32), 0.7), (clink((n, 'spoon'), 3100, -33, 0.3), 1.5), (clink((n, 'spoon', 2), 2950, -35, 0.3), 1.78))                 # a tray is put down on a carpet
    else: x = mix((lev(hummed([(hz('E4'), 0.55), (hz('G4'), 0.55), (hz('E4'), 0.55), (hz('D4'), 1.1), (hz('C4'), 0.55), (hz('A3'), 1.3)], 'she', n, 0.03), -22), 0.3), (lev(bubbles(n, 4.8, 4, 300, 900), -35), 0))                                      # and she sings in it
    return inside(lp(x, (1700, 1300, 1300, 1000, 1700, 1500, 900, 1100, 1600, 1800, 1900, 1500)[i], 1), 'hall', (0.55, 0.5, 0.55, 0.8, 0.6, 0.6, 0.6, 0.55, 0.7, 0.5, 0.6, 0.7)[i])
@sound('hotel_far_dread', 9, SMALL - 1, **FAR)
def _(n, i):
    """The same house, when it has noticed one."""
    r = seed(n)
    if i == 0: x = mix((latch(n, 1500, -28), 0), (lev(knock((n, 'b'), 190, 0.4, 0.09, 'wood', 0.9), -27), 0.25), (lev(creak(n, 0.5, 60, 84, ((900, 12), (2100, 12))), -35), 0.45), (latch((n, 2), 1250, -28), 1.35))                                  # a handle is tried, and let go very slowly
    elif i == 1:                                                                          # a child's ball comes down the stairs by itself
        t, g, k, x = 0.0, 0.52, 0, []
        while g > 0.10: x.append((lev(add(thud((n, k), 128 + 5 * (k % 3), 0.10, 0.5), burst((n, k), (330, 0.8, 0.05, 1.0), (1100, 0.9, 0.02, 0.4))), -22 - 0.7 * k), t)); t += g; g *= 0.93 if k < 7 else 0.72; k += 1
        x = mix(*x)
    elif i == 2: x = mix(*[(lev(burst((n, k), (100, 0.8, 0.12, 1.0), (380, 0.9, 0.06, 0.5)), -22 + 0.8 * k), 0.95 * k * (1 - 0.015 * k)) for k in range(5)], (boards(n, -30, 24, 16, 0.7), 4.4))                            # steps, and they stop where one is
    elif i == 3: x = mix((lev(breath(n, 1.6, 'in', 640, 1.2), -26), 0), (lev(breath((n, 2), 1.9, 'out', 560, 1.2), -27), 1.75), (lev(brass(n, 2300, 0.06, 0.6), -40), 1.65))                                       # through the keyhole
    elif i == 4: d = 2.8; x = mix((lev(paint(d, lambda t, f: (hum(f, 130, 0.8) + 0.5 * hum(f, 420, 0.8)) * np.interp(t, [0, 0.3, d - 0.2, d], [0, 1, 1, 0]), n, 512) * (0.3 + 0.7 * wander(d, 0.16, n)), -23), 0), (boards(n, -30, 20, 30, 1.0), 0.6), (lev(thud(n, 60, 0.4), -26), d))      # something heavy is moved, overhead
    elif i == 5: x = reverse(mix(*[(bell(hz(q) * 0.96, 1.6, 'musicbox', 1.2, 0.8, 0.004, name=(n, k)), 0.62 * k) for k, q in enumerate(('A4', 'B4', 'D5', 'C5', 'B4', 'D5', 'E5'))]))                                  # the dance, from the other end
    elif i == 6: x = mix(*[(mix((lev(creak((n, k), 0.42, 26 if k % 2 else 34, 34 if k % 2 else 26, ((205, 9), (470, 10), (1010, 9)), 0.35), -24 - k), 0), (lev(burst((n, k), (140, 0.8, 0.06, 1.0)), -31 - k), 0.40)), 0.72 * k * (1 + 0.012 * k)) for k in range(7)])                             # a rocking chair, and the one who got up from it
    elif i == 7: x = lev(whispered(babble(n, 7, 'sly', 'she', 1.05, 1.25)), -24)
    else: x = lev(faster(babble(n, 3, 'soft', 'he', 1.25, 1.9, ipa='hˈɑː hɑ hɑː.'), line(6.0, (0, 1.0), (6.0, 0.8))), -23)                                                                     # somebody laughs, much too slowly
    return inside(lp(x, (1900, 2400, 700, 2300, 520, 1700, 800, 2600, 2300)[i], 1), 'far', (0.5, 0.45, 0.4, 0.3, 0.4, 0.8, 0.45, 0.6, 0.5)[i])

# ------------------------------------------------------------------------------------------------------------------ music. There is an orchestra in the house, and it knows one tune

def oom(*bars, a=0.62, b=0.42): return ' '.join(f'{q}:1:{a} {c}:1:{b} {c}:1:{b - 0.05:.2f}' for q, c in bars)                                              # a bass note, and twice the chord
@sound('mus_hotel_lobby', 1, TUNE + 2, **SONG)
def _(n, i):
    """Five To. The box on the table plays the tune in its Sunday clothes, not quite in tune; and as it is a dream, those who once played for it sit down one after another: a piano, two bows, somebody with a celesta. They have been told that there will be dancing.
    One line: all of it comes from where the box stands."""
    p = Page(n, 93, 0.045, 0.016).ease(12, 24, 36, 48, 60, 72, 84, 96)
    one = [('C3', 'E3+G3+B3'), ('Bb2', 'D3+Ab3+C4'), ('A2', 'E3+G3+C4'), ('A2', 'G3+C#4+E4'), ('D3', 'F3+C4+E4'), ('G2', 'F3+B3+E4'), ('G2', 'F3+A3+C4'), ('C3', 'E3+G3+A3'), ('F2', 'E3+A3+C4'), ('E2', 'D3+G#3+B3'), ('A2', 'E3+G3+C4'), ('A2', 'E3+G3+C4')]
    two = [('F2', 'E3+A3+C4'), ('F2', 'D3+Ab3+C4'), ('E2', 'D3+G3+B3'), ('A2', 'G3+C#4+E4'), ('D3', 'F3+A3+C4'), ('G2', 'F3+B3+D4'), ('C3', 'E3+G3+B3'), ('C3', 'E3+Bb3+D4'), ('F2', 'E3+A3+C4'), ('F#2', 'Eb3+A3+C4'), ('G2', 'E3+G3+C4'), ('G2', 'F3+B3+D4')]
    p.play('box', steel, oom(('C4', 'E4+G4+B4'), ('A3', 'G4+C#5+E5'), ('D4', 'F4+C5+E5'), ('G3', 'F4+B4+E5'), a=0.7, b=0.45), 0).play('box', steel, 'E6:2:0.6 D6:1:0.5 C#6:2:0.55 A5:1:0.5 C6:2:0.6 A5:1:0.5 B5:3:0.55', 0)
    p.play('box', steel, TUNE_, 12, 12, 1.0).play('box', steel, ' '.join(f'{b}:3:0.55' for b, _ in one), 12, 0, 0.7).play('piano', pno, oom(*one, a=0.52, b=0.34), 12)
    p.play('piano', pno, oom(*two, a=0.55, b=0.36), 48).play('bows', bow(0.75, 0.25, 0.6, 4), 'A4:2 G4:1 F4:2 D4:1 G4:2 B3:1 C#4:1 E4:1 G4:1 F4:1 A4:1 C5:1 B4:2 G4:1 G4:2 E4:1 E4:1 G4:1 Bb4:1 A4:2 C5:1 C5:2 A4:1 G4:2 E4:1 D4:2 B3:1', 48).play('cel', cel, '- - - - - - B5:1:0.5 D6:1:0.5 - - - - - - - D6:1:0.5 B5:1:0.5 - - - - - - - - - E6:1:0.5 - - - - - - B5:1:0.5 A5:1:0.5 -', 48)
    end = one[:10] + [('A2', 'E3+G3+C4'), ('G2', 'F3+B3+D4')]; last = T1 + ' ' + T2 + ' A4:1 C5:1 E5:1 D5:2 B4:1 C5:1 D5:1 B4:1 A4:2 B4:1'; p.play('piano', pno, oom(*end), 84).play('piano', pno, last, 84, g=1.3).play('box', steel, last, 84, 12, 0.6)
    p.play('bows', bow(0.55, 0.6, 0.9, 4), 'E4+G4:3 D4+Ab4:3 C4+G4:3 C#4+G4:3 A3+C4:3 B3+D4:3 C4+F4:3 E4+A4:3 C4+E4:3 B3+D4:3 C4+G4:3 B3+F4:3', 84, g=0.7).play('piano', pno, 'C3+G3+E4+A4:3:0.6 -:1 G5:1:0.4 C6:4:0.35', 120).play('bows', bow(0.5, 0.8, 2.0, 4), 'E4+A4:6:0.7', 120, g=0.7).play('box', steel, '-:2 E6:1:0.5 G6:1:0.45 A6:4:0.5', 120)
    for k in range(248): p.put('teeth', tick((n, k % 9), 1800, 7000, 0.003), p.sec(0.5 * k), 0.5 if k % 2 else 0.9)
    return p.done(dict(box=(-20, 'wood', 0.35), piano=(-22, 'room', 0.4), bows=(-24, 'hall', 0.4), cel=(-29, 'hall', 0.5), teeth=(-42, 'wood', 0.2)), 128, 4.0, 0.7, 0.9).mean(axis=0)

@sound('mus_hotel_runner', 1, TUNE - 2, **SONG)
def _(n, i):
    """The Red Runner. One walks, and the pattern in the carpet walks the other way. The tune never gets beyond its first line."""
    p = Page(n, 55, 0.05, 0.022).ease(12, 28, 48, 72, 96); b = lambda x, y, z: f'{x}:1:0.6 {y}:1:0.42 {z}:1:0.42'; am, f, dm, es, bb, c = b('A2', 'E3', 'B3+C4'), b('F2', 'C3', 'G3+A3'), b('D3', 'A3', 'C4+E4'), b('E2', 'B2', 'A3+D4'), b('Bb2', 'F3', 'A3+D4'), b('C3', 'G3', 'D4+E4')
    p.play('piano', pno, ' '.join((am, f, am, f, am, dm, f, es, am, f, am, es, c, bb, am, es, am, f, am, f, dm, bb, f, es, am, f, dm, es, am, dm, f, es, am, f, am, f)), 0)
    p.play('cel', cel, T1, 12, g=1.0, pan=0.3).play('glass', gls, '- - - - - E6:4:0.6 - - B5:3:0.5', 24, pan=-0.45).play('cel', cel, 'E5:1 G5:1 E5:1 D5:2 C5:1 A4:1 C5:3:0.8', 36, pan=0.3).play('hum', sing('m', 1.4, 2.2, 5, 0.08), 'E4:3 C4:3 E4:3 A3+C4:3', 48, g=0.9, spreadn=0.5)
    p.play('bows', bow(0.45, 0.9, 1.4, 4), T1, 60, -12, 1.0, -0.15).play('back', back, 'E6:6:0.6 D6:6:0.5 B5:6:0.6 E6:6:0.5', 60, ends=True, pan=0.5).play('hum', sing('m', 1.4, 2.4, 5, 0.08), 'A3+C4:3 A3+C4:3 A3+D4:3 A3+B3:3', 72, g=0.8, spreadn=0.5).play('cel', cel, 'E5:1:0.8 G5:1:0.7 E5:4:0.6 -:3 E5:1:0.5 G5:5:0.4', 84, pan=0.3).play('glass', gls, 'E6:6:0.5 B5:6:0.45', 97, pan=-0.45)
    for k in range(26):                                                                    # somebody walks in time with one, over the carpet; and once does not stop when one stops
        if 48 <= 36 + 2 * k < 88: p.put('steps', lp(foot((n, k % 6), (115, 0.8, 0.12, 1.0), (380, 0.9, 0.06, 0.4), (1200, 0.9, 0.02, 0.08)), 700, 1), p.sec(36 + 2 * k) + 0.02 * (k % 3), 1.0, -0.6 + 0.045 * k)
    return p.done(dict(piano=(-20, 'room', 0.5), cel=(-27, 'hall', 0.6), glass=(-31, 'sky', 0.7), hum=(-29, 'hall', 0.6), bows=(-27, 'far', 0.6), back=(-33, 'sky', 0.7), steps=(-36, 'hall', 0.5)), 108, 6.0, 1.0)

@sound('mus_hotel_thirteen', 1, TUNE - 2, **SONG)
def _(n, i):
    """Thirteen to the Bar. A clock with one stroke too many, and the tune, which takes it for granted."""
    p = Page(n, 150, 0.015, 0.008).ease(52, 104, 156, 208, 260, 299); row = lambda *q: ' '.join(f'{a}:{l}:{v}' for a, l, v in zip(q, (2, 1, 2, 1, 2, 1, 2, 2), (0.75, 0.5, 0.62, 0.5, 0.66, 0.5, 0.55, 0.42)))
    am, f, c, dm, g, e = row('A2', 'E3', 'B3', 'C4', 'E4', 'B3', 'G3', 'E3'), row('F2', 'C3', 'G3', 'A3', 'C4', 'G3', 'E3', 'C3'), row('C3', 'G3', 'D4', 'E4', 'G4', 'E4', 'D4', 'G3'), row('D2', 'A2', 'E3', 'F3', 'A3', 'E3', 'C3', 'A2'), row('G2', 'D3', 'A3', 'B3', 'D4', 'A3', 'F3', 'D3'), row('E2', 'B2', 'D3', 'G3', 'A3', 'G3', 'D3', 'B2')
    bars = (am, f, am, f, am, f, e, e, am, c, dm, e, f, g, am, am, dm, dm, f, e, f, g, am, am, f, am); p.play('pluck', hrp, ' '.join(bars), 0, spreadn=0.3)
    slow = lambda t, k=3.25: ' '.join(f"{w.split(':')[0]}:{float(w.split(':')[1]) * k}:0.8" for w in t.split()); p.play('glass', gls, slow(T1), 52, pan=0.25).play('glass', gls, slow(T2), 104, pan=0.25).play('glass', gls, slow(T3), 156, pan=0.25).play('glass', gls, slow(T3), 260, 12, 0.6, -0.3)
    p.play('bows', bow(0.4, 1.6, 2.4, 4), 'C4+E4:26 A3+C4:26', 104, g=0.8, spreadn=0.5).play('bows', bow(0.45, 1.6, 2.4, 4), 'A3+C4:13 A3+D4:13 C4+E4:26 F3+A3:26 A3+C4:13 G3+D4:13 A3+C4:13 A3+D4:13 C4+E4:26 A3+C4:13 B3+E4:13', 156, g=0.9, spreadn=0.5).play('hum', sing('u', 1.8, 2.6, 4, 0.12), 'C5:13 A4:13 A4:13 G4:13', 208, g=0.8, pan=-0.2)
    for b in range(26 * 13):
        k = b % 13
        if k in (0, 3, 6, 9): p.put('clock', add(tick((n, 't', k), 2600, 11000, 0.0028), knock((n, 'c', k), 780 if k % 2 else 900, 0.6, 0.03, 'wood', 0.2) * 0.25), p.sec(b), (1.0, 0.7, 0.85, 0.7)[k // 3], 0.35 if k % 2 else -0.35)
        elif k == 12 and b > 26: p.put('one', bell(hz('B6'), 1.6, 'celesta', 1.2, 0.6, name=(n, 'one')), p.sec(b), 0.8, 0.55)
    return p.done(dict(pluck=(-20, 'room', 0.4), glass=(-24, 'hall', 0.6), bows=(-27, 'hall', 0.55), hum=(-30, 'sky', 0.7), clock=(-36, 'room', 0.4), one=(-37, 'hall', 0.6)), 338, 6.0, 0.7)

@sound('mus_hotel_wall', 1, TUNE - 3, **SONG)
def _(n, i):
    """Dancing behind the Wall. It is always the next room but one. Once somebody opens the door there, and for eight bars one is nearly invited."""
    p = Page(n, 108, 0.02, 0.012).ease(36, 72, 108, 144); a = [('A2', 'C4+E4'), ('E2', 'B3+E4'), ('F2', 'A3+C4'), ('C3', 'G3+C4'), ('C3', 'G3+E4'), ('G2', 'B3+D4'), ('F2', 'A3+D4'), ('C3', 'E3+C4'), ('F2', 'A3+C4'), ('E2', 'G#3+D4'), ('A2', 'C4+E4'), ('E2', 'G#3+D4')]; w = oom(*a, a=0.9, b=0.5)
    cut = lambda text, lo, hi, at: [(f, b + at, l, v) for f, b, l, v in read(text) if lo <= b < hi]; full = ' '.join((w, w, w, w)); tune_ = ' '.join((TUNE_, TUNE_, TUNE_, TUNE_)); d0, d1 = 60, 84
    for lo, hi, to in ((0, d0, 'wall'), (d0, d1, 'open'), (d1, 144, 'wall')): p.play(to, hrp, cut(full, lo, hi, 0), 0, spreadn=0.2).play(to, box, cut(tune_, lo, hi, 0), 0, pan=0.1).play(to, bow(0.8, 0.15, 0.3, 4), cut(tune_, lo, hi, 0), 0, -12, 0.8, -0.2)
    p.put('door', mix((creak((n, 'd'), 0.6, 44, 62, ((310, 9), (690, 10), (1350, 10))), 0), (whoosh((n, 'd'), 0.7, 130, 420, 0.4, 1.1), 0, 0.5)), p.sec(d0) - 0.35, 1.0, 0.4).put('door', leaf((n, 'd'), 116, -20), p.sec(d1) - 0.03, 1.0, 0.4).put('talk', shaped(crowd(n, 9.0, 5), 0.5, 0.25), p.sec(d0), 1.0, 0.4)
    p.play('near', far_pno, 'A1:12:0.8 C2:12:0.7 A1:12:0.8 A1:12:0.7 C2:12:0.8', 0).play('near', far_pno, 'A1:12:0.8 A1:12:0.7 C2:12:0.8 A1:12:0.7', 96).play('breath', sing('m', 2.2, 3.0, 4, 0.12), 'E4:12:0.7 -:12 G4:12:0.7 E4:12:0.6', 96)
    for to in ('wall',): x = p.bus[to]; p.bus[to] = np.stack([lp(lp(c.astype(float), 520, 2), 900, 1) for c in x]).astype(np.float32)
    return p.done(dict(wall=(-22, 'far', 0.45), open=(-20, 'hall', 0.4), door=(-30, 'hall', 0.4), talk=(-31, 'hall', 0.4), near=(-26, 'hall', 0.5), breath=(-31, 'hall', 0.6)), 146, 6.0, 1.2, 0.7)

@sound('mus_hotel_tea', 1, TUNE - 1, **SONG)
def _(n, i):
    """The Tea Room. The kettle is on, the plaid is dry, and nobody will come in before one has finished."""
    p = Page(n, 72, 0.05, 0.02).ease(12, 24, 36, 48, 60, 72, 84); up = lambda *q: ' '.join(f'{x}:.5:{0.46 - 0.03 * (k % 3) + (0.12 if k == 0 else 0)}' for k, x in enumerate(q)); f, c, g, dm, am, em, bb = up('F2', 'C3', 'A3', 'E4', 'A3', 'C3'), up('C3', 'G3', 'E4', 'G4', 'E4', 'G3'), up('G2', 'D3', 'B3', 'E4', 'B3', 'D3'), up('D3', 'A3', 'F4', 'C5', 'F4', 'A3'), up('A2', 'E3', 'C4', 'G4', 'C4', 'E3'), up('E2', 'B2', 'G3', 'D4', 'G3', 'B2'), up('Bb2', 'F3', 'D4', 'A4', 'D4', 'F3')
    p.play('piano', pno, ' '.join((f, c, f, c, c, em, dm, f, f, g, am, f)), 0, spreadn=0.15).play('piano', pno, T2 + ' ' + T3, 12, g=1.3, pan=0.1).play('cel', cel, '- - - - - - - - - - E6:1:0.5 A5:1:0.5', 0, pan=-0.35)
    p.play('piano', pno, ' '.join((dm, em, f, c, dm, g, f, f)), 36, g=0.9, spreadn=0.15).play('bows', bow(0.6, 0.6, 1.0, 5), 'F4:2 A4:1 G4:2 E4:1 A4:2 C5:1 G4:3 F4:1 A4:1 C5:1 B4:2 D5:1 C5:3 A4:3', 36, g=1.0, pan=-0.1).play('cel', cel, '- - - B5:1:0.5 D6:1:0.5 - - - - E6:3:0.5 - - - - - - C6:1:0.5 E6:1:0.5 A6:3:0.5', 36, pan=0.4)
    p.play('piano', pno, ' '.join((c, bb, f, c, c, em, dm, f)), 60, g=0.9, spreadn=0.15).play('piano', pno, T1 + ' ' + T2, 60, g=1.25, pan=0.1).play('bows', bow(0.45, 0.9, 1.4, 5), 'E3+G3:3 D3+F3:3 E3+A3:3 E3+G3:3 G3+E4:3 G3+D4:3 F3+C4:3 F3+A3:3', 60, g=0.8, spreadn=0.5).play('hum', sing('m', 0.6, 1.0, 4, 0.06), T2, 72, -12, 0.8).play('piano', pno, f + ' ' + g + ' C3+G3+E4:1.5:0.5 G4:1.5:0.4 C5+E5:4:0.4', 84, g=0.85, spreadn=0.2).play('cel', cel, 'A5:1:0.5 C6:1:0.5 E6:1:0.5 D6:2:0.5 B5:1:0.45 C6:2:0.5 G6:5:0.4', 84, pan=0.4)
    return p.done(dict(piano=(-20, 'room', 0.4), cel=(-29, 'hall', 0.55), bows=(-25, 'hall', 0.45), hum=(-29, 'hall', 0.5)), 98, 6.0, 0.9)
@sound('mus_hotel_cat', 1, TUNE - 1, **SONG)
def _(n, i):
    """The Cat with no Number goes the length of the corridor along the exact middle of the carpet, and sits down before the one door that is true."""
    p = Page(n, 100, 0.03, 0.012).ease(32, 64, 96, 124); sw = lambda *q: ' '.join(q); dm, g, c, a, f, em = sw('D2:1:0.9', 'A2:1:0.6', 'C3:1:0.7', 'A2:1:0.55'), sw('G2:1:0.9', 'D3:1:0.6', 'F3:1:0.7', 'D3:1:0.55'), sw('C3:1:0.9', 'G2:1:0.6', 'E3:1:0.7', 'G2:1:0.55'), sw('A2:1:0.9', 'E3:1:0.6', 'G3:1:0.7', 'C#3:1:0.6'), sw('F2:1:0.9', 'C3:1:0.6', 'E3:1:0.7', 'C3:1:0.55'), sw('E2:1:0.9', 'B2:1:0.6', 'D3:1:0.7', 'B2:1:0.55')
    s = [dm, g, c, a]; t = [f, em, dm, a]; p.play('bass', hrp, ' '.join(s + s + [dm, g, c, c] + t + [f, em, dm, g] + s + [dm, g, c, c]), 0)
    m1 = 'D5:.67:0.7 F5:.33:0.6 A5:1:0.8 -:.67 C6:.33:0.6 A5:1:0.7 B5:1:0.75 G5:.67:0.6 F5:.33:0.55 D5:2:0.7 E5:.67:0.7 G5:.33:0.6 B5:1:0.8 -:.67 D6:.33:0.6 B5:1:0.7 A5:.67:0.7 G5:.33:0.6 E5:1:0.7 C#5:2:0.7'; m2 = 'F5:1:0.75 D5:.67:0.6 F5:.33:0.6 A5:1.67:0.8 G5:.33:0.6 F5:1:0.7 D5:1:0.6 B4:2:0.7 E5:1:0.75 C5:.67:0.6 E5:.33:0.6 G5:1.67:0.8 E5:.33:0.6 D5:1:0.7 E5:.67:0.6 D5:.33:0.6 C5:2:0.7'
    p.play('box', kal, m1, 16, pan=0.15).play('box', kal, m2, 32, pan=0.15).play('pipe', flt, 'A4:1.67:0.8 G4:.33:0.6 E4:2:0.7 G4:1.67:0.8 E4:.33:0.6 D4:2:0.7 F4:1:0.7 A4:1:0.75 D5:1.67:0.8 C5:.33:0.6 C#5:3:0.75 -:1 A4:1.67:0.8 G4:.33:0.6 E4:2:0.7 G4:1.67:0.8 B4:.33:0.6 D5:2:0.75 F4:1:0.7 A4:1:0.75 C5:1.67:0.8 A4:.33:0.6 B4:3:0.75 -:1', 48, 12, 0.8, -0.2)
    p.play('box', kal, m1, 80, pan=0.15).play('pipe', flt, '- - - - - - F5:1:0.5 A5:1:0.5 - - - - - - E5:1:0.5 G5:1:0.5', 80, 0, 0.6, -0.2).play('box', kal, m2.rsplit(' ', 4)[0] + ' D5:1:0.7 E5:1:0.6 G5:2:0.5 C6:3:0.4', 96, pan=0.15).play('pad', bow(0.35, 1.2, 1.8, 4), 'F3+C4:4 F3+B3:4 E3+B3:4 E3+C#4:4 F3+A3:4 F3+B3:4 E3+G3:4 E3+G3:4 E3+A3:4 D3+G3:4 F3+A3:4 G3+C#4:4 E3+A3:4 D3+G3:4 F3+A3:4 F3+B3:4 F3+C4:4 F3+B3:4 E3+B3:4 E3+C#4:4 F3+A3:4 F3+B3:4 E3+G3:8', 16, g=0.8, spreadn=0.5)
    for b in range(112):
        k = b % 4
        if k in (1, 3): p.put('paw', burst((n, 'paw', b % 7), (420, 0.9, 0.035, 1.0), (1500, 0.9, 0.02, 0.5), (3800, 0.9, 0.015, 0.25)), p.sec(b), 0.8 if k == 3 else 1.0, 0.3)
        if b % 8 == 6: p.put('paw', burst((n, 'paw', 'x'), (3800, 0.9, 0.02, 1.0)), p.sec(b + 0.67), 0.35, 0.3)
    return p.done(dict(bass=(-20, 'room', 0.3), box=(-22, 'room', 0.4), pipe=(-25, 'hall', 0.45), pad=(-29, 'hall', 0.5), paw=(-34, 'room', 0.3)), 114, 5.0, 0.8, 0.9)
