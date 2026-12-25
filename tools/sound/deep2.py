"""Deep Sleep, lower down: a forest of chains drawn tight, each humming by itself; other people's dreams heard through glass; and under that a floor on which nothing is heard but
one's own heart and one telephone. In the hand of deep.py."""
from .foley import *
from .speech import *
from .made import *
from .life import L, dust, foot, heart, song, wings
from .things import shimmer, clink, click, cork
from .dread import plate, helm, bone, gurgle, low
from .air import both, gale, bed_, hold, bowls, strewn, spread, S
from .music import Page, T1, T2, T3, far_pno, box, gls, bwl, hrp, bow, sing, SONG, _glide
from .deep import links, running, ratchet, rising, wet, tune, RING, DARK

def wire(name, f, d, hit=0.5, fall=0.9):
    """A long chain drawn tight and struck far off: the high of it arrives before the low, and what is left hums."""
    chirp = paint(d, lambda t, q: hum(q, f * (1.5 + 9 * hit * np.exp(-t * 9)), 0.10) * np.exp(-t * 7) + 0.5 * hum(q, f * (2.7 + 14 * hit * np.exp(-t * 11)), 0.08) * np.exp(-t * 9), (name, 'chirp'), 1024)
    x = T(d); tone = sum(np.sin(TAU * f * k * (1 + 0.0008 * k * k) * x + k) * a * die(d, fall * 3.2 / k ** 0.7) for k, a in ((1, 1.0), (2, 0.5), (3, 0.32), (5, 0.12))) * (0.85 + 0.15 * np.sin(TAU * 2.3 * x)); return add(lev(chirp, -22), lev(tone, -25))
def harp_of_wind(name, d, notes, q=130, slow=5.0):
    """What the water does to a wire: every string sounds by itself, comes and goes."""
    return both(lambda s: sum(ring(noise(d, (name, s, f), 60, 5000), f, q) * (0.15 + 0.85 * wander(d, slow, (name, s, f, 'w')) ** 2) * (220.0 / f) ** 0.4 for f in L(*notes)))
def dreamt(x, d, wet_=0.22):
    """Heard through the glass of somebody's dream: it comes up and goes under again."""
    x = np.mean(np.atleast_2d(x), axis=0); return inside(lp(fit(x, int(SR * d)) * swell(d, 0.35, 1.3), 5200, 1), 'glass', wet_, 1.4)                 # (one ear: it lies somewhere, and is heard from there)

# ------------------------------------------------------------------------------------------------------------------ the Forest of Anchors

@sound('air_deep_anchors', 1, AIR - 2, **RING)
def _(n, i):
    """Thousands of chains go up, all of them tight. Nobody has touched them, and they sound."""
    d = 42 + S; return mix((lev(gale(n, d, 128, 0.35, 0.9, 7.0), -28), 0), (lev(harp_of_wind(n, d, ('A2', 'E3', 'A3', 'B3', 'E4', 'G4', 'B4')), -31), 0), (lev(hold(hz('A2'), d, (n, 1), 'u', 6, 0.08, 21, 0.7), -35), 0), (lev(hold(hz('B3'), d, (n, 2), 'u', 4, 0.10, 14, 1.0, 0.4), -41), 0),
        (lev(inside(bowls(n, d, ('E5', 'B4', 'G5', 'A4'), 13), 'deep', 0.9)[:, :int(SR * d)], -38), 0), d=d)
@sound('deep_anchors_far', 9, SMALL - 2, fade=1.2)
def _(n, i):
    if i < 3: x = mix(*[(wire((n, k), hz(('A2', 'E3', 'D3')[i]) * (1, 1.5, 0.75)[k], 3.4, 0.6 - 0.12 * k), t, g) for k, (t, g) in enumerate(((0, 1), (0.42 + 0.2 * i, 0.55), (1.9, 0.4)))])            # one is plucked, and its neighbours after it
    elif i == 3: x = links(n, 2.0, 9, 420, 1.3)
    elif i == 4: x = mix((creak(n, 2.4, 5, 9, ((96, 11), (210, 12), (430, 11)), 0.45), 0), (lev(sand(n, 2.2, 0.5, 0.25), -27), 0.2))                                                                  # somebody drags an anchor over the bottom
    elif i == 5: x = mix((lev(breath(n, 2.2, 'in', 520, 1.2), -26), 0), (lev(breath((n, 2), 2.6, 'out', 430, 1.2), -25), 2.5))                                                                          # they are all asleep
    elif i == 6: x = mix(*[(bell(hz(q), 2.2, 'musicbox', 1.6, 0.7, 0.002, name=(n, k)), 0.46 * t) for k, (q, t) in enumerate((('E5', 0), ('G5', 2), ('E5', 3), ('D5', 5)))])
    elif i == 7: x = creak(n, 2.2, 7, 12, ((150, 10), (340, 10), (720, 9)), 0.4)                                                                                                                       # the ship leans on her chains
    else: x = mix((babble(n, 2, 'sleepy', 'she', 1.0, 1.7, shut=0.35), 0), (lev(cloth(n, 0.7, 0.6), -31), 1.1))                                                                                         # says something in their sleep
    return inside(lp(x, 2100, 1), 'deep', 0.95, 3.6)
@sound('mus_deep_anchors', 1, TUNE - 2, **SONG)
def _(n, i):
    """The Forest. Harps that go up and up, and at the top of each a small light with somebody in it."""
    p = Page(n, 58, 0.05, 0.025).ease(24, 48, 72, 96); up = lambda *q: ' '.join(f'{a}:1:{0.62 - 0.05 * k:.2f}' for k, a in enumerate(q)) + ' -:1'
    Am, F, C, G, Dm, E = up('A2', 'E3', 'B3', 'C4', 'E4'), up('F2', 'C3', 'A3', 'C4', 'E4'), up('C3', 'G3', 'D4', 'E4', 'G4'), up('G2', 'D3', 'B3', 'D4', 'G4'), up('D3', 'A3', 'E4', 'F4', 'A4'), up('E2', 'B2', 'E3', 'G#3', 'D4')
    p.play('harp', hrp, ' '.join((Am, F, C, G, Am, Dm, E, Am, F, C, G, Am, Dm, F, E, Am)), 0, spreadn=0.4); p.play('deep', bow(0.35, 2.4, 3.0, 5), 'A2+E3:12 C3+G3:12 A2+E3:12 E2+B2:12 F2+C3:12 G2+D3:12 D3+A3:12 A2+E3:12', 0, g=0.8, spreadn=0.4)
    p.play('glass', gls, T1, 18, pan=0.15, spreadn=0.4).play('glass', gls, T2, 54, pan=0.15, spreadn=0.4).play('hum', sing('u', 1.6, 2.2, 4, 0.12), T1, 78, -12, 0.8, spreadn=0.5).play('high', bwl, 'E5:6:0.5 B4:6:0.5 G5:6:0.5 D5:6:0.5 E5:6:0.5 A4:6:0.5 B4:6:0.5 E5:6:0.5', 42, pan=-0.3, spreadn=0.5)
    for k, t in enumerate((10, 37, 66, 91)): p.put('wire', wire((n, k), hz(('A2', 'E3', 'A2', 'D3')[k]), 3.6, 0.45), p.sec(t), 1.0, -0.6 if k % 2 else 0.6)
    return p.done(dict(harp=(-23, 'deep', 0.35), deep=(-25, 'deep', 0.45), glass=(-24, 'deep', 0.5), hum=(-27, 'deep', 0.6), high=(-31, 'deep', 0.6), wire=(-31, 'deep', 0.9)), 98, 8.0, 0.4, 0.8)

@sound('deep_ledger', 2, THING - 1, fade=0.2)
def _(n, i): return inside(mix((lev(cloth(n, 0.3, 0.5), -28), 0), (lev(knock(n, 210 - 20 * i, 0.45, 0.10, 'wood', 0.9), -24), 0.24), (lev(paper(n, 0.42, 0.5), -25), 0.36), (lev(paper((n, 2), 0.3, 0.35), -28), 0.78)), 'wood', 0.3)

# ------------------------------------------------------------------------------------------------------------------ what is dreamt on the chains, each once

def rain(name, d, roof=0.6): return add(paint(d, lambda t, f: curve(f, (150, -26), (500, -13), (1300, -5), (3200, 0), (7000, -5), (12000, -14)), (name, 'rain'), 1024) * (0.8 + 0.2 * wander(d, 1.1, (name, 'g'))), roof * 4 * grains(d, 26, lambda r, t: drop((name, round(t, 4)), float(r.uniform(700, 2300)), 0.03, 0.2) * float(r.uniform(0.1, 0.7)), (name, 'roof')))
@sound('deep_dream_house', 1, WORK - 1, fade=0.6)
def _(n, i): d = 6.5; thunder = lp(noise(2.8, (n, 'far'), 30, 300, 0.4), 130, 2) * line(2.8, (0, 0), (0.25, 1), (0.9, 0.5), (1.3, 0.7), (2.8, 0)); return dreamt(mix((lev(both(lambda s: rain((n, s), d)), -25), 0), (lev(thunder, -26), 2.1), (lev(pour(n, 3.6, 500, 760), -36), 1.0), d=d), d, 0.15)
@sound('deep_dream_tree', 1, WORK - 2, fade=0.6)
def _(n, i):
    d = 6.8; return dreamt(mix((lev(gale(n, d, 900, 0.6, 1.1, 2.4), -34), 0), (lev(both(lambda s: np.resize(leaves((n, s), 2.4, 0.4), int(SR * d)) * wander(d, 1.0, (n, s, 'l'))), -34), 0), *[(lev(creak((n, k), 0.62, 26, 40, ((520, 10), (1150, 11), (2300, 9)), 0.3), -25 - (k % 2) * 3), 0.35 + 0.98 * k) for k in range(6)],
        (lev(faster(babble(n, 3, 'small', 'she', 0.8, 1.0, ipa='hˈɪ hɪ hˈɪ!'), 0.94), -30), 2.6), (lev(bell(hz('E7'), 0.3, 'chime', 0.12, 0.7, name=n), -40), 4.4), (lev(bell(hz('G7'), 0.3, 'chime', 0.12, 0.7, name=(n, 2)), -41), 4.55), d=d), d)
@sound('deep_dream_boat', 1, WORK - 2, fade=0.6)
def _(n, i): d = 6.6; return dreamt(mix((lev(both(lambda s: paint(d, lambda t, f: hum(f, 420, 0.8) + 0.4 * hum(f, 1500, 0.7), (n, s), 1024) * (0.25 + 0.75 * np.sin(TAU * T(d) / 3.3 + (0 if s == 'l' else 0.8)) ** 2) ** 2), -28), 0), *[(lev(splash((n, k), 0.6, 0.18), -31), 0.6 + 1.62 * k) for k in range(4)], *[(lev(creak((n, k), 0.8, 11, 19, ((240, 10), (560, 10), (1100, 9)), 0.35), -29), 1.2 + 2.4 * k) for k in range(2)], (lev(both(lambda s: bubbles((n, s), d, 2.4, 380, 1100)), -36), 0), d=d), d)
@sound('deep_dream_bed', 1, WORK - 3, fade=0.6)
def _(n, i): d = 7.2; return dreamt(mix(*[(lev(tick((n, k), 1300, 5200, 0.004), -33 - (k % 2) * 3), 0.25 + 0.5 * k) for k in range(14)], (lev(breath(n, 1.5, 'in', 760, 1.0), -27), 0.4), (lev(breath((n, 2), 1.9, 'out', 560, 1.0), -25), 2.0), (lev(breath((n, 3), 1.5, 'in', 760, 1.0), -27), 4.1), (lev(breath((n, 4), 1.8, 'out', 560, 1.0), -26), 5.6), (lev(cloth(n, 0.9, 0.6), -31), 3.5), d=d), d, 0.16)
@sound('deep_dream_lighthouse', 1, WORK - 1, fade=0.8)
def _(n, i): d = 7.4; horn = lambda k: add(*[pipe(hz(q), 1.9, 0.35, 0.25, 0.7, 0.002, (n, q, k)) * a for q, a in (('D2', 1.0), ('A2', 0.8), ('D3', 0.4))]); return dreamt(mix((lev(inside(horn(0), 'far', 0.7), -21), 0.5), (lev(inside(horn(1), 'far', 0.9), -27), 3.9), (lev(rising(n, 3.2, 700, 260, ((0, 0), (1.4, 1), (3.2, 0)), 1.1), -28), 1.6), (lev(rising((n, 2), 3.0, 640, 240, ((0, 0), (1.3, 1), (3.0, 0)), 1.1), -30), 4.4), (lev(gale(n, d, 420, 0.7, 0.7, 2.0), -34), 0), d=d), d)
@sound('deep_dream_cat', 1, WORK - 2, fade=0.6)
def _(n, i):
    d = 6.4; x = T(d); pull = np.interp(x % 1.7, [0, 0.12, 0.72, 0.86, 1.6, 1.7], [0.2, 1.0, 0.9, 0.35, 0.75, 0.2]); beat = 24.5 + 2.2 * (x % 1.7 < 0.8); r = np.clip(np.sin(TAU * np.cumsum(beat) / SR), 0, 1) ** 2.2
    purr = paint(d, lambda t, f: hum(f, 95, 0.6) + 0.55 * hum(f, 240, 0.6) + 0.22 * hum(f, 760, 0.8), (n, 'purr'), 512) * r * pull; return dreamt(mix((lev(purr, -22), 0), (lev(rain((n, 'pane'), d, 0.9), -39), 0), (lev(babble((n, 'mrr'), 1, 'small', 'she', 0.66, 0.8, ipa='mˈʌɹ?'), -32), 4.0), d=d), d, 0.14)
@sound('deep_dream_train', 1, WORK, fade=0.7)
def _(n, i):
    d = 7.0; near = lambda t: np.exp(-((t - 3.2) / 1.9) ** 2); hits = [(add(knock((n, k, q), 150 + 30 * q, 0.6, 0.10, 'wood', 1.0), lev(plate((n, k, q), 520 + 60 * q, 0.5, 0.05), -30)), 0.3 + 0.62 * k + 0.13 * q, near(0.3 + 0.62 * k) * (1.0 if q == 0 else 0.75)) for k in range(11) for q in range(2)]
    steam = paint(d, lambda t, f: (hum(f, 480, 0.9) + 0.5 * hum(f, 1900, 0.8)) * near(t) * (0.5 + 0.5 * np.maximum(0.0, np.sin(TAU * 3.2 * t))) , (n, 'steam'), 512); return dreamt(mix((lev(mix(*hits), -21), 0), (lev(steam, -27), 0), (lev(inside(add(*[pipe(hz(q), 1.3, 0.3, 0.08, 0.5, 0.004, (n, q)) for q in ('A4', 'C#5', 'E5')]), 'far', 0.8), -31), 0.6), (lev(rising(n, d, 90, 70, ((0, 0), (3.2, 1), (d, 0)), 0.8), -26), 0), d=d), d)
@sound('deep_dream_mountain', 1, WORK - 1, fade=0.8)
def _(n, i): d = 7.0; return dreamt(mix((lev(gale(n, d, 620, 0.85, 0.5, 1.6, 0.5), -23), 0), (lev(both(lambda s: np.resize(sand((n, s), 2.2, 0.6, 0.95), int(SR * d)) * wander(d, 0.9, (n, s, 'snow')) ** 2), -32), 0), (lev(fire(n, 4.6, 9, 0.5, 0.1), -36), 1.6), d=d), d, 0.12)
@sound('deep_dream_hers', 1, WORK, fade=0.8)
def _(n, i):
    d = 9.0; dabs = grains(d, 5, lambda r, t: burst((n, round(t, 4)), (420, 0.8, 0.03, 1.0), (1500, 0.9, 0.012, 0.35)) * float(r.uniform(0.2, 0.9)), (n, 'silk'))                                                              # what drips on the umbrella
    return dreamt(mix((lev(dabs, -31), 0), *[(lev(creak((n, k), 0.7, 14, 23, ((330, 10), (760, 11), (1600, 9)), 0.3), -29), 0.5 + 2.1 * k) for k in range(4)], *[(lev(splash((n, k), 0.8, 0.22), -30), 1.1 + 2.1 * k) for k in range(4)],
        (lev(babble(n, 3, 'soft', 'she', 0.94, 0.95, ipa='hˈɑ hɑ hˈɑ.'), -25), 2.0), (lev(babble((n, 2), 2, 'soft', 'he', 1.0, 0.9, ipa='hˈʌ hʌ.'), -27), 2.7), (lev(hummed(tune(T1, 0.44, -12), 'she', n, 0.04), -25), 4.2), d=d), d, 0.2)

# ------------------------------------------------------------------------------------------------------------------ the telephone

def wired(x): return eq(lp(hp(x, 260), 3100, 2), ('peak', 1350, 7, 0.9), ('peak', 2500, 4, 1.2))
@sound('deep_phone_voice', 1, VOICE - 3, fade=0.6)
def _(n, i):
    """The receiver is lifted: a click, the line, and somebody very large breathes at the other end. He has all the time there is. After a while a tune, and he does not know the end of it."""
    line_ = np.sin(TAU * 50 * T(11.0)) * 0.6 + np.sin(TAU * 150 * T(11.0)) * 0.3 + noise(11.0, (n, 'line'), 400, 3000) * 0.10; b = lambda k, d, way, f: add(breath((n, k), d, way, f, 1.6), 0.5 * breath((n, k, 'low'), d, way, f * 0.45, 1.9))
    x = mix((lev(b(0, 2.0, 'in', 520), -26), 0.7), (lev(b(1, 2.6, 'out', 400), -24), 2.9), (lev(b(2, 1.9, 'in', 520), -27), 5.7), (lev(hummed(tune(' '.join(T1.split()[:7]), 0.46, -24), 'he', n, 0.06), -23), 7.5), d=11.0); return add(fit(wired(x), int(SR * 11.0)) * line(11.0, (0, 1), (10.4, 1), (11, 0)), lev(lp(x, 220, 1), -36), lev(line_ * line(11.0, (0, 0), (0.1, 1), (10.8, 1), (11, 0)), -45), fit(mix((click(n, 1700, -25), 0.02), (click((n, 2), 1200, -28), 0.11)), int(SR * 11.0)))
@sound('deep_phone_down', 2, THING - 2)
def _(n, i): return inside(mix((lev(knock(n, 520 - 40 * i, 0.7, 0.05, 'wood', 0.5), -23), 0), (click(n, 1500, -28), 0.05), (lev(bell(1240 + 50 * i, 0.9, 'chime', 0.5, 0.7, name=n), -34), 0.06), (lev(cloth(n, 0.2, 0.3), -34), 0)), 'close', 0.25)

# ------------------------------------------------------------------------------------------------------------------ the crab with the anchor, its chain, and the harpoons

def horn(name, f=760, hard=0.7): return add(knock(name, f, hard, 0.045, 'wood', 0.5), lev(burst(name, (f * 2.3, 0.7, 0.012, 1.0), (f * 0.45, 0.8, 0.05, 0.8)), -26))
def clacks(name, k, d, f=700, late=0.0):
    """Claws that open and shut, a few times, unevenly."""
    r = seed((name, 'cl')); return mix(*[(horn((name, q), f * float(r.uniform(0.82, 1.2)), 0.7), late + max(0.0, d * (q + 0.35 * float(r.uniform(-1, 1))) / k), float(r.uniform(0.5, 1.0))) for q in range(k)])
def iron(name, f=196, t=1.8, bright=0.6): return mix((lev(bell(f, t * 1.2, 'anvil', t, bright, 0.003, 0.0006, name), -21), 0), (lev(bell(f * 2.71, t * 0.7, 'gong', t * 0.5, bright, 0.003, 0.0006, (name, 2)), -27), 0), (lev(burst(name, (92, 0.7, 0.24, 1.0), (330, 0.8, 0.12, 0.8), (1300, 0.9, 0.05, 0.3)), -19), 0))

def cords_low(name, d):
    """Something large under a load lets its breath go."""
    x = T(d); return lp(warm(np.sin(TAU * np.cumsum(line(d, (0, 62), (0.4, 78), (d, 54))) / SR) * (0.6 + 0.4 * np.sign(np.sin(TAU * 23 * x))), 2.0), 620, 2) * swell(d, 0.12, 0.3)
@sound('deep_tether_take', 2, SMALL + 1)
def _(n, i): return wet(mix((lev(running(n, 0.3, 26, 3300 + 300 * i), -26), 0), (lev(bell(hz(('E5', 'B5')[i]), 1.6, 'chime', 1.2, 0.6, name=n), -33), 0.05)), 6500, 0.2, 0.9)
@sound('deep_tether_tie', 1, THING, fade=0.4)
def _(n, i): return halo(mix((lev(running(n, 1.5, 17, 2700), -25), 0), (lev(plate(n, 480, 1.0, 0.16), -22), 1.5), (lev(wire(n, hz('A3'), 2.6, 0.3), -24), 1.55), *[(lev(bell(hz(q), 2.6, 'musicbox', 2.0, 0.7, name=(n, k)), -27), 1.8 + 0.3 * k) for k, q in enumerate(('E5', 'G5', 'A5'))]), 0.3, 'dream', 1.8)
@sound('deep_anchorman_ambient', 4, VOICE - 5, fade=0.3)
def _(n, i): return inside(lp(mix((lev(clacks(n, (3, 5, 4, 2)[i], (0.7, 0.9, 1.1, 0.4)[i], 620 + 60 * i), -22), 0.1), (lev(bubbles(n, 1.1, 16, 130, 460), -27), 0), (lev(add(creak(n, 1.0, 13, 21, ((170, 11), (390, 11), (820, 10)), 0.4)), -27), 0.15), (lev(links(n, 0.7, 4, 520, 1.2), -30), 0.5)), 4600, 1), 'deep', 0.15, 0.9)
@sound('deep_anchorman_step', 6, STEP + 2)
def _(n, i): r = seed(n); return wet(mix(*[(horn((n, k), 480 * float(r.uniform(0.8, 1.2)), 0.45), 0.055 * k + 0.02 * float(r.uniform(0, 1)), float(r.uniform(0.5, 1.0))) for k in range(2 + i % 2)], (lev(sand(n, 0.2, 0.06, 0.2), -30), 0), (lev(thud(n, 78, 0.10), -28), 0)), 3400, 0.12, 0.5)
@sound('deep_anchorman_aim', 2, WORK + 1, fade=0.1)
def _(n, i): return wet(mix(*[(lev(add(whoosh((n, k), 0.26 - 0.02 * k, 190 + 30 * k, 620 + 130 * k, 0.5, 0.8), lev(links((n, k), 0.2, 3, 700 + 60 * k), -30)), -25 + 1.5 * k), 0.21 * k) for k in range(4)], (lev(clacks(n, 2, 0.3, 700), -28), 0)), 4200, 0.14, 0.6)
@sound('deep_anchorman_pinch', 2, THING + 1, fade=0.15)
def _(n, i): return wet(mix((lev(creak(n, 0.16, 90, 160, ((520, 14), (1300, 14))), -27), 0), (lev(horn(n, 520 + 60 * i, 0.9), -19), 0.13), (lev(bone(n, 420 + 80 * i, 0.5), -23), 0.135), (lev(bubbles(n, 0.4, 24, 260, 900), -31), 0.16)), 5200, 0.12, 0.6)
@sound('deep_anchorman_heave', 2, THING, fade=0.2)
def _(n, i): return wet(mix((lev(creak(n, 0.95, 19 + 4 * i, 33, ((210, 13), (505, 14), (1190, 13), (2300, 12)), 0.35), -23), 0), (lev(links(n, 0.8, 6, 560), -27), 0.1), (lev(add(cords_low(n, 0.9)), -26), 0.05), (lev(whoosh(n, 0.7, 120, 420, 0.7, 0.9), -27), 0.3)), 4200, 0.18, 0.9)
@sound('deep_anchorman_shell', 4, THING - 1)
def _(n, i): return wet(mix((lev(horn(n, 330 + 45 * i, 0.85), -20), 0), (lev(plate(n, 260 + 34 * i, 0.8, 0.10), -26), 0.003), (lev(crumbs(n, 6, 0.18, 1200, 4200), -33), 0.02)), 4600, 0.12, 0.6)
@sound('deep_anchorman_hurt', 3, HURT - 1)
def _(n, i): return wet(mix((lev(bone(n, (300, 370, 260)[i], 0.8), -20), 0), (lev(cords_low((n, 'h'), 0.36 + 0.06 * i), -23), 0.02), (lev(bubbles(n, 0.45, 30, 200, 760), -28), 0.04), (lev(clacks(n, 2, 0.22, 780), -26), 0.12)), 4600, 0.15, 0.7)
@sound('deep_anchorman_death', 1, HURT + 1, fade=0.4)
def _(n, i): return wet(mix((lev(bone(n, 240, 0.9), -20), 0), (lev(faster(cords_low((n, 'd'), 1.7), 0.86), -23), 0.05), (lev(bubbles(n, 2.4, 40, 150, 800, lambda t: 1 - t / 2.4), -26), 0.2), *[(lev(horn((n, k), 520 - 60 * k, 0.6), -25 - k), 0.75 + 0.2 * k * (1 + 0.1 * k)) for k in range(5)], (lev(iron(n, 131, 1.6), -23), 1.9), (lev(sand(n, 0.8, 0.05, 0.3), -29), 1.95)), 3600, 0.25, 1.6)
@sound('deep_anchor_fall', 2, BIG - 3, fade=0.6)
def _(n, i): return inside(lp(mix((iron(n, (98, 110)[i], 2.6, 0.7), 0), (lev(burst(n, (46, 0.6, 0.45, 1.0), (120, 0.8, 0.2, 0.7)), -15), 0), (lev(sand(n, 0.9, 0.03, 0.3), -25), 0.02), (lev(links(n, 0.9, 7, 460), -27), 0.12), (lev(crumbs(n, 14, 0.5, 300, 1500, 0.02), -29), 0.05)), 5200, 1), 'deep', 0.22, 1.8)
@sound('deep_hook_throw', 2, THING)
def _(n, i): return wet(mix((lev(whoosh(n, 0.36, 260, 1500, 0.35, 0.8, 0.2), -23), 0), (lev(running(n, 0.75, 30 - 3 * i, 2500 + 200 * i), -25), 0.05)), 6200, 0.15, 0.8)
@sound('deep_hook_catch', 2, THING + 2)
def _(n, i): return wet(mix((lev(plate(n, 420 + 50 * i, 1.0, 0.20), -20), 0), (lev(burst(n, (150, 0.7, 0.10, 1.0), (620, 0.8, 0.05, 0.6)), -20), 0), (lev(wire(n, hz(('D3', 'E3')[i]), 1.8, 0.7), -23), 0.05), (lev(links(n, 0.4, 4, 760), -28), 0.05)), 6000, 0.18, 1.0)
@sound('deep_hook_clang', 3, THING)
def _(n, i): return wet(mix((lev(plate(n, 560 + 90 * i, 1.0, 0.16), -20), 0), (lev(plate((n, 2), 820 + 70 * i, 0.8, 0.09), -26), 0.09), (lev(links(n, 0.5, 5, 820), -28), 0.12)), 7000, 0.15, 0.9)
@sound('deep_hook_wind', 3, WORK - 2)
def _(n, i): return wet(mix((lev(ratchet(n, 0.62, 11 + i, 900 + 60 * i, False), -25), 0), (lev(running(n, 0.66, 12 + i, 1900), -28), 0), (lev(creak(n, 0.6, 12, 17, ((230, 12), (540, 12)), 0.3), -29), 0)), 4600, 0.14, 0.7)
@sound('deep_link_hit', 3, THING + 1)
def _(n, i): f = 880 + 70 * i; return wet(mix((lev(bell(f, 0.9, 'anvil', 0.5, 0.95, 0.003, 0.0006, n), -20), 0), (lev(burst(n, (210, 0.8, 0.07, 1.0), (1100, 0.8, 0.03, 0.8), (3600, 0.9, 0.015, 0.4)), -20), 0), (lev(creak(n, 0.22, 130, 210, ((1300, 18), (2700, 18)), 0.2), -30), 0.06)), 9000, 0.14, 0.7)
@sound('deep_link_snap', 1, CALL)
def _(n, i): return wet(mix((lev(burst(n, (900, 0.7, 0.03, 1.0), (3000, 0.8, 0.02, 0.8), (260, 0.8, 0.08, 0.9)), -15), 0), (lev(bell(1480, 1.3, 'anvil', 0.9, 1.0, 0.004, 0.0004, n), -20), 0.004), (lev(wire(n, hz('A3'), 2.2, 1.0, 0.7), -20), 0.01), (lev(whoosh(n, 0.5, 700, 180, 0.2, 0.9), -24), 0.05), (lev(links(n, 1.2, 9, 700), -25), 0.3)), 9000, 0.2, 1.4)
@sound('deep_harpoon_shot', 2, THING + 3)
def _(n, i): return wet(mix((lev(puff(n, 0.22, 300, 0.6, 0.004), -19), 0), (lev(burst(n, (120, 0.6, 0.10, 1.0), (520, 0.8, 0.04, 0.7)), -18), 0), (lev(plate(n, 700 + 60 * i, 0.6, 0.07), -28), 0.01), (lev(whoosh(n, 0.55, 1300, 340, 0.12, 0.7, 0.2), -24), 0.03), (lev(paint(0.9, lambda t, f: hum(f, 640 - 240 * t, 0.18) * np.interp(t, [0, 0.08, 0.6, 0.9], [0, 1, 0.5, 0]), (n, 'line'), 512) * (0.7 + 0.3 * np.sin(TAU * 34 * T(0.9))), -27), 0.08)), 7000, 0.18, 1.0)
@sound('deep_harpoon_throw', 2, THING - 1)
def _(n, i): return wet(mix((lev(whoosh(n, 0.30, 420, 1500, 0.45, 0.6, 0.2), -23), 0), (lev(cloth(n, 0.2, 0.4), -30), 0), (lev(paint(0.6, lambda t, f: hum(f, 720 - 300 * t, 0.2) * np.interp(t, [0, 0.06, 0.4, 0.6], [0, 1, 0.5, 0]), (n, 'line'), 512), -29), 0.10)), 7500, 0.08, 0.5)
@sound('deep_harpoon_hit', 2, THING + 1)
def _(n, i): return wet(mix((lev(knock(n, 260 + 40 * i, 0.6, 0.07, 'wood', 0.8), -20), 0), (lev(squelch(n, 0.18, 420), -26), 0.005), (lev(burst(n, (880, 0.8, 0.03, 1.0), (2600, 0.9, 0.015, 0.5)), -25), 0), (lev(wire(n, hz('E3'), 1.0, 0.4, 0.4), -28), 0.03)), 7000, 0.08, 0.5)
@sound('deep_harpoon_wall', 2, THING)
def _(n, i): return wet(mix((lev(knock(n, 380 + 60 * i, 0.8, 0.06, 'wood', 0.7), -20), 0), (lev(plate(n, 1150 + 120 * i, 0.6, 0.10), -26), 0.002), (lev(crumbs(n, 9, 0.3, 700, 3600), -30), 0.02), (lev(wire(n, hz('G3'), 1.0, 0.5, 0.35), -27), 0.02)), 8000, 0.08, 0.5)
@sound('deep_harpoon_back', 2, SMALL + 1)
def _(n, i): return wet(mix((lev(ratchet(n, 0.55, 34 + 4 * i, 2300, True), -25), 0), (lev(whoosh(n, 0.5, 500, 1100, 0.7, 0.6), -30), 0)), 7000, 0.08, 0.4)
@sound('deep_bell_sonar', 1, SMALL + 2, fade=1.0)
def _(n, i): p = lambda k, db: lev(add(bell(hz('E6'), 1.6, 'glass', 1.1, 0.25, 0.0008, 0.012, (n, k)), 0.35 * bell(hz('E5'), 1.6, 'glass', 1.2, 0.2, 0.0008, 0.015, (n, k, 2))), db); return inside(mix((p(0, -23), 0), (lp(p(1, -34), 1500, 1), 0.9), (lp(p(2, -40), 1100, 1), 1.7)), 'deep', 0.55, 3.2)

# ------------------------------------------------------------------------------------------------------------------ the Silence
@sound('deep_heart', 3, THING)
def _(n, i): return lp(mix((lev(heart(n, 0.0, (54, 57, 51)[i], 0.25), -18), 0), (lev(puff((n, 'blood'), 0.36, 130, 0.25, 0.05), -34), 0.03), (lev(puff((n, 'back'), 0.30, 105, 0.2, 0.05), -37), 0.29)), 760, 1)
@sound('deep_silence_fill', 2, SMALL + 3, fade=0.03)
def _(n, i):
    """It runs in and its note climbs; and as the bottle is full, everything that rang stops, as if a hand had been laid on it. Then the cork."""
    x = inside(mix((lev(pour(n, 0.74, 360 + 50 * i, 1650), -23), 0), (lev(bubbles(n, 0.6, 20, 500, 1900), -29), 0.08), (lev(bell(hz(('B5', 'A5')[i]), 0.8, 'glass', 0.9, 0.5, 0.001, 0.05, n), -32), 0.05)), 'close', 0.35)
    return mix((x[..., :int(0.76 * SR)] * line(0.76, (0, 1), (0.735, 1), (0.76, 0)), 0), (cork((n, 'k'), 520), 0.92))
@sound('deep_silence_break', 2, THING + 3, fade=0.02)
def _(n, i):
    """Glass, and then less than nothing: the ring of it is drawn back into the place it broke on, and cut off."""
    r = seed(n); shards = mix(*[(clink((n, k), float(r.uniform(2100, 5200)), -25 - k * 0.7, 0.22), 0.012 * k + float(r.uniform(0, 0.02))) for k in range(9)])
    x = mix((lev(burst(n, (1800, 0.7, 0.05, 1.0), (4200, 0.9, 0.03, 0.8), (420, 0.7, 0.06, 0.5)), -19), 0), (shards, 0.004), (lev(crumbs(n, 14, 0.3, 2600, 7600, 0.006), -28), 0.03))
    back = reverse(inside(x, 'hall', 0.9)[..., :int(0.5 * SR)]); return mix((x, 0), (lev(back * line(0.5, (0, 0), (0.46, 1), (0.5, 0)), -23), 0.22))
@sound('deep_sounder', 2, SMALL + 3, fade=0.4)
def _(n, i): p = lambda k, db: lev(bell(hz(('B6', 'A6')[i]), 0.9, 'glass', 0.55, 0.3, 0.0008, 0.010, (n, k)), db); return inside(mix((click(n, 1700, -28), 0), (p(0, -20), 0.05), (lp(p(1, -30), 2600, 1), 0.38), (lp(p(2, -37), 1500, 1), 0.70)), 'close', 0.35)
@sound('deep_goldfish_talk', 4, VOICE - 6)
def _(n, i):
    """A very small voice with its mouth full of water. It is always pleased."""
    v = babble(n, (5, 4, 6, 3)[i], 'soft', 'she', (0.62, 0.66, 0.60, 0.68)[i], 0.72); v = np.mean(np.atleast_2d(v), axis=0); d = len(v) / SR
    w = 0.62 + 0.38 * np.sin(TAU * 11.0 * T(d + 0.01))[:len(v)]; return inside(mix((lev(bp(v * w[:len(v)], 420, 3600), -21), 0), (lev(bubbles(n, d + 0.2, 13, 700, 2300), -29), 0), (lev(drop(n, 1250, 0.06, 0.5), -29), d + 0.05)), 'glass', 0.22, 0.8)
@sound('deep_bowl_put', 2, THING)
def _(n, i): return inside(mix((lev(knock(n, 250 + 20 * i, 0.5, 0.08, 'wood', 0.8), -21), 0), (clink(n, 1500, -27, 0.3), 0.09), (lev(splash(n, 0.5, 0.12), -30), 0.10)), 'room', 0.25)
@sound('deep_bowl_take', 1, THING - 1)
def _(n, i): return inside(mix((clink(n, 1700, -27, 0.25), 0), (lev(splash(n, 0.5, 0.16), -28), 0.05), (lev(knock(n, 300, 0.4, 0.07, 'wood', 0.6), -27), 0.16)), 'room', 0.25)
@sound('deep_angler_snap', 2, CALL)
def _(n, i): return wet(mix((lev(whoosh(n, 0.26, 180, 760, 0.8, 0.8, 0.1), -24), 0), (lev(burst(n, (64, 0.6, 0.30, 1.0), (170, 0.7, 0.12, 0.8), (820, 0.8, 0.04, 0.5)), -16), 0.20), (lev(clacks(n, 7, 0.09, 1250 - 120 * i), -23), 0.20), (lev(bone(n, 240, 0.9), -20), 0.21), (lev(bubbles(n, 0.8, 24, 200, 900), -28), 0.30)), 3400, 0.4, 1.8)
@sound('deep_angler_hurt', 3, HURT)
def _(n, i): return wet(mix((lev(beast(n, (0.9, 0.75, 1.05)[i], (72, 84, 64)[i], 2.3, 0.38, 0.45, bend=-0.35), -18), 0), (lev(squelch(n, 0.3, 240), -31), 0), (lev(bubbles(n, 0.6, 18, 160, 700), -31), 0.2)), 3000, 0.3, 1.4)
@sound('deep_angler_death', 1, HURT + 1, fade=0.6)
def _(n, i): return wet(mix((lev(beast(n, 2.4, 38, 3.3, 0.55, 0.6, bend=-0.6), -19), 0), (lev(gurgle(n, 2.2, 1.4), -25), 0.5), (lev(clacks(n, 5, 0.7, 700), -28), 1.2), (lev(low(n, 1.2, 40), -22), 1.7)), 2000, 0.5, 2.4)
@sound('deep_ferry_doze', 2, VOICE - 9, fade=0.3)
def _(n, i): return inside(mix((lev(breath(n, 1.3, 'in', 620 + 60 * i), -31), 0), (lev(breath((n, 2), 1.4, 'out', 480, 1.0, 0.1), -33), 1.35), (lev(puff((n, 'lip'), 0.16, 330, 0.5, 0.03), -36), 2.5)), 'close', 0.25)

# ------------------------------------------------------------------------------------------------------------------ what things remember
@sound('deep_thing_wakes', 1, THING, fade=0.8)
def _(n, i):
    """A breath is drawn, and what was a thing rings very softly, from within, like a glass somebody has breathed on."""
    return halo(mix((lev(breath(n, 1.1, 'in', 900), -30), 0), (lev(bell(hz('E5'), 2.6, 'bowl', 2.2, 0.35, 0.002, 0.30, n), -23), 0.75), (lev(bell(hz('B5'), 2.2, 'glass', 1.8, 0.3, 0.002, 0.22, (n, 2)), -29), 1.05), (shimmer(n, ('E7', 'B6', 'G#6'), -33, 1.8, 0.14), 1.2)), 0.40, 'dream', 2.2)
@sound('deep_thing_remembers', 1, THING, fade=0.8)
def _(n, i): return halo(mix(*[(lev(bell(hz(q), 1.8, 'celesta', 1.4, 0.55, 0.0015, 0.006, (n, k)), -23 - k), 0.17 * k) for k, q in enumerate(('B5', 'E6', 'G#6', 'F#6'))], (lev(reverse(whoosh(n, 0.7, 700, 2400, 0.3, 0.5)), -33), 0)), 0.40, 'dream', 2.0)
@sound('deep_thing_sleeps', 1, THING - 2, fade=0.8)
def _(n, i): return halo(mix((lev(bell(hz('B5'), 1.6, 'celesta', 1.2, 0.4, 0.002, 0.01, n), -24), 0), (lev(bell(hz('E5'), 2.2, 'bowl', 1.8, 0.25, 0.002, 0.06, (n, 2)), -25), 0.24), (lev(breath(n, 1.4, 'out', 620), -31), 0.3)), 0.35, 'dream', 1.8)
@sound('deep_thing_ready', 2, THING - 2, fade=0.6)
def _(n, i):
    """It gives a start in the hand: two knocks as of a heart, a breath held, and the first two notes of what it remembers with; the rest does not come."""
    beat = lambda k, db: lev(bell(hz('E2'), 0.32, 'bowl', 0.16, 0.2, 0.002, 0.02, (n, 'b', k)), db)
    return halo(mix((beat(0, -23), 0), (beat(1, -26), 0.17), (lev(breath(n, 0.7, 'in', 980), -34), 0.10), (lev(bell(hz('B5'), 1.5, 'celesta', 1.1, 0.5, 0.0015, 0.006, n), -24), 0.40 + 0.04 * i),
                    (lev(bell(hz('E6'), 1.7, 'celesta', 1.3, 0.5, 0.0015, 0.006, (n, 2)), -25), 0.62 + 0.05 * i)), 0.36, 'dream', 1.7)
@sound('deep_thing_lost', 1, THING, fade=0.9)
def _(n, i):
    """A long way off something goes into deep water, and goes on down in it, ringing less and less."""
    down = [(lp(lev(bell(hz(q) * 2 ** (-k / 40), 1.5, 'glass', 1.0, 0.4, 0.002, 0.02, (n, k)), -25 - 2.6 * k), 3200 / (1 + 0.55 * k), 1), 0.42 + 0.34 * k) for k, q in enumerate(('B5', 'G#5', 'E5', 'C#5', 'B4'))]
    return halo(mix((lev(lp(splash(n, 0.7, 0.35), 1500, 1), -26), 0), (lev(bubbles(n, 1.9, 26, 190, 900), -31), 0.25), *down, (lev(low(n, 0.7, 52), -27), 2.15)), 0.45, 'dream', 2.6)
@sound('deep_thing_washed', 1, THING - 1, fade=0.7)
def _(n, i):
    """Water runs off it, and what it knew goes with the water."""
    return halo(mix((lev(pour(n, 1.1, 520), -27), 0), *[(lev(drop((n, k), 900 + 170 * k, 0.05, 0.5), -28 - k), 0.75 + 0.21 * k + 0.05 * k * k) for k in range(4)],
                    *[(lev(bell(hz(q), 1.1, 'celesta', 0.8, 0.35, 0.002, 0.02, (n, q)), -27 - 2 * k), 0.10 + 0.21 * k) for k, q in enumerate(('G#6', 'E6', 'B5'))]), 0.34, 'dream', 1.7)
@sound('deep_whisper', 4, VOICE - 8)
def _(n, i): return inside(mix((lev(hp(whispered(babble(n, (3, 2, 4, 3)[i], 'soft', 'he', 1.0, 0.95), 0.1), 500), -26), 0), (lev(bell(hz(('E6', 'D6', 'G6', 'B5')[i]), 0.8, 'glass', 0.5, 0.2, 0.001, 0.05, n), -38), 0.05)), 'close', 0.30)
@sound('deep_arrow_back', 2, SMALL)
def _(n, i): return inside(mix((lev(reverse(whoosh(n, 0.34, 900, 3000, 0.3, 0.5, 0.2)), -27), 0), (lev(knock(n, 900 + 120 * i, 0.7, 0.03, 'wood', 0.2), -25), 0.32), (lev(cloth(n, 0.12, 0.8), -31), 0.33)), 'close', 0.25)
@sound('deep_wingbeat', 2, THING + 1)
def _(n, i): return inside(mix((lev(cloth(n, 0.42, 0.75), -21), 0), (lev(whoosh(n, 0.62, 150, 720, 0.35, 0.8, 0.3), -20), 0.02), (lev(puff(n, 0.4, 210, 0.5, 0.03), -24), 0.06)), 'far', 0.25)
