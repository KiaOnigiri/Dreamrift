"""Deep Sleep, the bottom of it: a white plain where nothing has been said aloud for a long time, a train that breathes; under that somebody as large as a town, asleep; and what does
not let him sleep. In the hand of deep.py. The tune comes to its end here, for the first time."""
from .foley import *
from .speech import *
from .made import *
from .life import L, dust, foot, heart, song, wings
from .things import shimmer, clink, click, cork
from .dread import plate, helm, bone, gurgle, low
from .air import both, gale, bed_, hold, bowls, glitter, strewn, spread, S
from .music import Page, T1, T2, T3, TUNE_, read, far_pno, pno, box, cel, kal, gls, bwl, hrp, tol, back, bow, stab, sing, organ, low_, SONG, _glide, drum, sour
from .deep import links, running, ratchet, rising, wet, tune, RING, DARK
from .deep2 import wire, horn, dreamt, rain

# ------------------------------------------------------------------------------------------------------------------ what one treads on there

@sound('deep_paper_dig', 4, DIG)
def _(n, i): return inside(mix((lev(paper(n, 0.30 + 0.03 * i, 0.35), -23), 0), (lev(puff(n, 0.22, 360, 0.4), -26), 0), (lev(paper((n, 2), 0.18, 0.7), -30), 0.10 + 0.02 * i)), 'close', 0.12)
@sound('deep_paper_step', 5, STEP + 1)
def _(n, i): return inside(mix((lev(sand(n, 0.20, 0.05, 0.42), -29), 0), (lev(puff(n, 0.16, 300, 0.3), -28), 0), (lev(paper((n, 's'), 0.16 + 0.02 * i, 0.45), -30), 0.03 + 0.012 * i)), 'close', 0.10)
@sound('deep_velvet_dig', 3, DIG - 1)
def _(n, i): return inside(mix((lev(cloth(n, 0.28, 0.25), -23), 0), (lev(puff(n, 0.24, 210, 0.2), -23), 0), (lev(thud(n, 82 - 6 * i, 0.12), -26), 0)), 'close', 0.14)
@sound('deep_velvet_step', 5, STEP)
def _(n, i): return inside(mix((lev(puff(n, 0.20, 190 + 14 * i, 0.15), -26), 0), (lev(cloth(n, 0.17, 0.22), -30), 0.02), (lev(thud(n, 70 + 4 * i, 0.09), -28), 0)), 'close', 0.12)

# ------------------------------------------------------------------------------------------------------------------ the sea under the sea

@sound('air_deep_white', 1, AIR - 6, **RING)
def _(n, i):
    """It snows, and nothing that falls weighs anything. All round there is only the size of the place; from under the ground something very slow."""
    d = 42 + S; return mix((lev(bed_(n, d, (120, -14), (400, -5), (1200, -7), (3000, -16), (7000, -30), slow=6.0, sway=0.6), -39), 0), (lev(strewn(n, d, 2.6, lambda k, r: paper(k, float(r.uniform(0.10, 0.22)), 0.25) * float(r.uniform(0.1, 0.7))), -41), 0),
        (lev(gale(n, d, 170, 0.5, 0.9, 8.0), -36), 0), (lev(hold(hz('F3'), d, (n, 1), 'u', 5, 0.10, 21, 0.9), -39), 0), (lev(hold(hz('C4'), d, (n, 2), 'u', 4, 0.12, 14, 1.0, 0.4), -42), 0), (lev(inside(bowls(n, d, ('C5', 'F5', 'A4', 'E5'), 15), 'sky', 0.8)[:, :int(SR * d)], -42), 0), d=d)
@sound('deep_white_far', 7, SMALL - 3, fade=1.4)
def _(n, i):
    if i == 0: x = mix(*[(lev(foot((n, k), (110, 0.8, 0.10, 1.0), (520, 0.9, 0.05, 0.3), (2200, 0.9, 0.02, 0.05), 0.10, 0.10), -26 - k), 0.62 * k) for k in range(5)])                                            # somebody walks there, and stops
    elif i == 1: x = mix((lev(paper(n, 0.5, 0.5), -27), 0), (lev(paper((n, 2), 0.35, 0.4), -29), 0.7), (lev(breath(n, 1.4, 'out', 520), -31), 1.2))                                                           # somebody unfolds a letter, and reads
    elif i == 2: x = mix((lev(creak(n, 0.9, 18, 30, ((240, 11), (560, 11), (1200, 9)), 0.3), -27), 0), (lev(knock(n, 190, 0.4, 0.13, 'wood', 0.9), -25), 0.95))                                                  # the door of the house at the halt
    elif i == 3: x = mix(*[(lev(bell(hz(q), 3.4, 'church', 2.6, 0.5, name=(n, k)), -24 - k), 1.6 * k) for k, q in enumerate(('A4', 'A4', 'E4'))])                                                              # a clock strikes over there, and thinks better of it
    elif i == 4: x = lev(harpstring(n, 4.0, 'E4'), -25)                                                                                                                                                         # the string of a kite, and no wind
    elif i == 5: x = mix((lev(babble(n, 3, 'small', 'she', 0.9, 1.2, shut=0.2), -26), 0), (lev(babble((n, 2), 2, 'soft', 'he', 1.1, 1.3, shut=0.35), -27), 1.3))                                                   # two of them talk, a long way off
    else: x = mix(*[(bell(hz(q), 2.4, 'musicbox', 1.7, 0.6, 0.002, name=(n, k)), 0.5 * t) for k, (q, t) in enumerate((('C5', 0), ('E5', 1), ('D5', 2), ('B4', 3.5), ('A4', 4)))])
    return inside(lp(x, 2400, 1), 'far', 0.9, 3.4)
def harpstring(name, d, note): return paint(d, lambda t, f: (hum(f, hz(note), 0.05) + 0.4 * hum(f, 2 * hz(note), 0.05) + 0.25 * hum(f, 3 * hz(note), 0.06)) * (0.3 + 0.7 * np.sin(math.pi * np.clip(t / d, 0, 1)) ** 2), (name, 'string'), 2048)
@sound('mus_deep_white', 1, TUNE - 2, **SONG)
def _(n, i):
    """The Sea under the Sea. A piano in a waiting room; whoever plays it has taken off only one glove. In the middle wheels begin to turn, and do not go."""
    p = Page(n, 54, 0.06, 0.025).ease(12, 24, 36, 48, 60, 72, 84); b = lambda a, c, e: f'{a}:1:0.55 {c}:1:0.4 {e}:1:0.42'
    F, C, G, Am, Dm, Em, E = b('F2', 'C3', 'A3+E4'), b('C3', 'G3', 'E4+B4'), b('G2', 'D3', 'B3+D4'), b('A2', 'E3', 'C4+G4'), b('D3', 'A3', 'F4+C5'), b('E2', 'B2', 'G3+D4'), b('E2', 'B2', 'G#3+D4')
    p.play('piano', pno, ' '.join((F, F, C, C, F, G, Am, Am, Dm, F, C, Em, F, C, Dm, E, Am, F, C, G, Dm, Em, F, Am, F, C, Dm, E, F, F)), 0, spreadn=0.2)
    p.play('piano', pno, '- - - A4:2:0.5 C5:1:0.45 E5:3:0.55 D5:2:0.45 B4:1:0.4 A4:3:0.5 - - C5:1:0.45 D5:2:0.5 B4:1:0.4 C5:3:0.5', 0, g=1.15, pan=0.15).play('piano', pno, T2, 24, g=1.15, pan=0.15).play('cel', cel, T3, 48, 0, 0.8, 0.35)
    p.play('hum', sing('u', 1.6, 2.4, 4, 0.14), 'A3+C4:6 G3+E4:6 A3+D4:6 G#3+D4:6 A3+C4:6 G3+C4:6 A3+D4:6 A3+C4:12', 36, g=0.8, spreadn=0.5).play('back', back, 'E6:6:0.5 C6:6:0.5 D6:6:0.5 B5:6:0.5 A5:6:0.5 G5:6:0.5', 27, ends=True, pan=-0.5).play('low', bow(0.3, 2.4, 3.0, 4), 'F2+C3:12 C3+G3:12 A2+E3:12 D2+A2:12 F2+C3:12', 24, g=0.7, spreadn=0.4)
    for k in range(16): t = p.sec(48) + 1.1 * k; p.put('wheels', add(knock((n, k % 3), 150, 0.5, 0.10, 'wood', 1.0), lev(plate((n, k % 3), 540, 0.5, 0.05), -31)), t, math.exp(-((k - 8) / 5.0) ** 2), 0.4); p.put('wheels', knock((n, k % 3, 2), 175, 0.5, 0.09, 'wood', 1.0), t + 0.17, 0.7 * math.exp(-((k - 8) / 5.0) ** 2), 0.4)
    return p.done(dict(piano=(-20, 'hall', 0.45), cel=(-28, 'sky', 0.6), hum=(-27, 'sky', 0.7), back=(-31, 'sky', 0.6), low=(-27, 'hall', 0.5), wheels=(-33, 'far', 0.8)), 92, 7.0, 0.9)

@sound('deep_mailbox', 2, THING - 2)
def _(n, i): return inside(mix((lev(creak(n, 0.22, 90, 140, ((880, 13), (1900, 13), (3300, 11))), -28), 0), (lev(plate(n, 720 + 60 * i, 0.5, 0.09), -25), 0.24), (lev(paper(n, 0.24, 0.5), -28), 0.34)), 'close', 0.22)
@sound('deep_statue_step', 5, STEP + 4)
def _(n, i): return inside(mix((lev(sand(n, 0.34, 0.08, 0.36), -25), 0), (lev(paper(n, 0.20, 0.35), -29), 0.05), (lev(thud(n, 74 + 5 * i, 0.12), -27), 0.02)), 'close', 0.18)
@sound('deep_statue_no', 2, VOICE - 5, fade=0.4)
def _(n, i): return inside(mix((lev(paper(n, 0.3, 0.3), -29), 0), (lev(breath(n, 0.9, 'out', 560), -28), 0.10), (lev(babble(n, 1, 'soft', 'she' if i else 'he', 1.05, 1.3, shut=0.65, ipa=('m, ˈm.', 'n, nˈʌ.')[i]), -25), 0.12)), 'room', 0.35)
@sound('deep_statue_takes', 1, CALL - 3, fade=0.8)
def _(n, i):
    """A cold breath on the neck, words that are one's own, and they go in and not out."""
    x = reverse(whispered(babble(n, 6, 'soft', 'she', 1.0, 1.0))); return inside(mix((lev(breath(n, 1.5, 'in', 760, 1.2), -23), 0), (lev(x, -24), 0.15), (lev(reverse(bell(hz('B4'), 1.6, 'glass', 1.4, 0.5, name=n)), -27), 0.0), (lev(low(n, 0.8, 46), -23), 1.55)), 'hall', 0.35, 1.8)
@sound('deep_statue_wakes', 1, THING + 1, fade=1.0)
def _(n, i):
    """The snow runs off; somebody draws the first breath in a long while and laughs a little, because now it comes back what it was called."""
    return halo(mix((lev(sand(n, 1.5, 0.25, 0.5), -28), 0), (lev(breath(n, 1.1, 'in', 820), -27), 0.55), (lev(babble(n, 1, 'soft', 'she', 1.0, 1.0, ipa='hˈɑ!'), -27), 1.65), *[(lev(bell(hz(q), 2.4, 'celesta', 1.9, 0.6, name=(n, k)), -24 - 0.6 * k), 0.8 + 0.22 * k) for k, q in enumerate(('A4', 'C5', 'E5', 'G5', 'A5'))]), 0.4, 'dream', 2.4)
def steam(name, d, rise, open_=1.0):
    """What a cylinder lets go: a push at the bottom, the hollow of a chimney over it, and a hiss that outlives them both."""
    return paint(d, lambda t, f: hum(f, 240, 0.8) * np.interp(t, [0, rise, d * 0.35, d * 0.7, d], [0, 1, 0.42, 0.10, 0]) + 0.75 * hum(f, 760, 0.6) * np.interp(t, [0, rise * 1.2, d * 0.4, d], [0, 1, 0.35, 0])
        + open_ * (0.55 * hum(f, 2300, 0.9) + 0.42 * hum(f, 5200, 0.7)) * np.interp(t, [0, rise * 1.6, d * 0.5, d], [0, 1, 0.45, 0]), (name, 'steam'), 1024)
@sound('deep_train_breath', 3, WORK + 1, fade=0.5)
def _(n, i): return inside(mix((lev(steam(n, 2.4, 0.16), -22), 0), (lev(steam((n, 2), 1.9, 0.5, 1.6) * 0.8, -29), 0.45), (lev(low(n, 0.9, 50), -30), 0.03)), 'far', 0.22, 1.4)
@sound('deep_train_door', 2, THING + 1)
def _(n, i): return inside(mix((lev(ratchet(n, 0.18, 22, 900, False), -28), 0), (lev(creak(n, 0.32, 40, 64, ((330, 11), (760, 12), (1500, 10))), -27), 0.12), (lev(knock(n, 130, 0.7, 0.16, 'wood', 1.0), -20), 0.52), (lev(plate(n, 420 + 40 * i, 0.8, 0.12), -25), 0.525)), 'far', 0.28)
@sound('deep_train_goes', 1, CALL, fade=3.0)
def _(n, i):
    """It draws together, link after link; then a stroke, and another, closer and closer; and it grows small. It does not whistle: nobody there is left to be warned."""
    d = 17.0; x = [(lev(steam((n, 0), 1.6, 0.35, 1.8), -27), 0.0), (lev(links(n, 1.1, 8, 480), -34), 0.35)]; t = 1.5; k = 0
    while t < d - 1.2:
        gap = float(np.interp(k, [0, 6, 16, 30], [0.98, 0.70, 0.40, 0.27])); far = float(np.interp(t, [0, 5, d], [1.0, 0.9, 0.08])) * (1.0, 0.78, 0.9, 0.72)[k % 4]
        x.append((lev(steam((n, k % 5), min(0.75, gap * 1.15), 0.05, 0.8), -21) * far, t)); x.append((lev(low((n, k % 4), 0.3, 58), -31) * far, t + 0.02)); k += 1; t += gap
    rails = paint(d, lambda t, f: (hum(f, 95, 0.8) + 0.4 * hum(f, 420, 0.7)) * np.interp(t, [0, 2.5, 7, d], [0, 0.4, 1, 0.05]), (n, 'rails'), 1024); y = mix(*x, (lev(rails, -26), 0), d=d); a = lp(y, 900, 1); w = np.interp(T(d), [0, 6, d], [0, 0.15, 1.0]); m = min(y.shape[-1], len(w)); return inside(y[..., :m] * (1 - w[:m]) + a[..., :m] * w[:m] * 1.4, 'far', 0.4, 3.0)

# ------------------------------------------------------------------------------------------------------------------ the one who sleeps

@sound('air_deep_bed', 1, AIR - 3, **RING)
def _(n, i):
    """Warm water by somebody asleep. It is as dark and as safe as under a quilt; now and then light goes through it."""
    d = 48 + S; return mix((lev(gale(n, d, 118, 0.35, 0.9, 8.0), -28), 0), (lev(hold(hz('F2'), d, (n, 1), 'o', 6, 0.10, 24, 0.7), -32), 0), (lev(hold(hz('C3'), d, (n, 2), 'u', 5, 0.10, 16, 0.8, 0.3), -34), 0), (lev(hold(hz('A3'), d, (n, 3), 'u', 4, 0.12, 24, 1.0, 0.5), -39), 0),
        (lev(inside(bowls(n, d, ('F4', 'C5', 'A4', 'G4'), 12), 'deep', 0.8)[:, :int(SR * d)], -37), 0), (lev(inside(glitter(n, d, 0.35, ('C6', 'E6', 'G6', 'A6')), 'deep', 0.8)[:, :int(SR * d)], -42), 0), d=d)
@sound('deep_bed_far', 6, SMALL - 1, fade=1.4)
def _(n, i):
    if i == 0: x = mix((lev(cloth(n, 1.3, 0.35), -24), 0), (lev(cloth((n, 2), 0.9, 0.3), -26), 1.1))                                                                                                            # linen, as large as a square
    elif i == 1: x = mix((lev(huge(babble(n, 3, 'sleepy', 'he', 1.5, 1.5, shut=0.5), 1.3), -22), 0))                                                                                                             # he says something
    elif i == 2: x = mix((lev(heart(n, 0, 44, 0.34), -21), 0), (lev(heart((n, 2), 0, 43, 0.35), -23), 1.5), (lev(heart((n, 3), 0, 42, 0.36), -25), 3.05))
    elif i == 3: x = creak(n, 2.6, 5, 8, ((88, 10), (190, 11), (410, 10)), 0.4)                                                                                                                                  # a bed on which somebody has turned
    elif i == 4: x = mix((lev(huge(breath(n, 1.6, 'in', 700, 1.6), 1.5), -24), 0), (lev(huge(babble(n, 1, 'sleepy', 'he', 1.6, 1.4, shut=0.7, ipa='mˈm.'), 1.2), -24), 1.9))
    else: x = mix(*[(bell(hz(q), 2.6, 'bowl', 2.4, 0.4, 0.002, 0.05, (n, k)), 0.7 * t) for k, (q, t) in enumerate((('E4', 0), ('G4', 1), ('E4', 2), ('D4', 3), ('C4', 5), ('A3', 6)))])
    return inside(lp(x, 1500, 1), 'deep', 0.9, 3.6)
def huge(x, k): return octave(lp(faster(np.mean(np.atleast_2d(x), axis=0), 1 / k), 1800, 1), 0.72)
@sound('mus_deep_bed', 1, TUNE - 1, **SONG)
def _(n, i):
    """The One who Sleeps. The whole of the lullaby, as slow as he breathes; and it goes to its last note."""
    p = Page(n, 60, 0.04, 0.03).ease(12, 24, 36, 48, 60, 72, 84, 96); up = lambda *q: ' '.join(f'{a}:.5:{0.40 + 0.04 * (k % 4):.2f}' for k, a in enumerate(q)); am, f, dm, c, g, em, e = up('A2', 'E3', 'A3', 'C4', 'E4', 'C4'), up('F2', 'C3', 'F3', 'A3', 'C4', 'A3'), up('D2', 'A2', 'F3', 'A3', 'D4', 'A3'), up('C3', 'G3', 'C4', 'E4', 'G4', 'E4'), up('G2', 'D3', 'G3', 'B3', 'D4', 'B3'), up('E2', 'B2', 'G3', 'B3', 'E4', 'B3'), up('E2', 'B2', 'G#3', 'B3', 'D4', 'B3')
    p.play('harp', hrp, ' '.join((f, am, f, am, am, f, dm, c, c, em, f, c, am, g, up('F2', 'C3', 'A3') + ' ' + up('E2', 'B2', 'G#3'), am, f, c, f, am)), 0, spreadn=0.4).play('hum', sing('u', 0.5, 1.2, 6, 0.12), TUNE_, 12, -12, 1.0, spreadn=0.3).play('glass', gls, TUNE_, 60, 0, 0.8, 0.2)
    p.play('deep', bow(0.3, 2.0, 3.0, 5), 'F2+C3:6 F2+C3:6 A2+E3:6 D2+A2:6 C3+G3:6 F2+C3:6 A2+E3:6 F2+C3:6 F2+C3:6 F2+C3:6 A2+E3:6 D2+A2:6 C3+G3:6 F2+C3:6 A2+E3:12', 0, g=0.8, spreadn=0.4)
    p.play('harp', hrp, ' '.join((am, f, dm, c, c, em, f, c, am, g, up('F2', 'C3', 'A3') + ' ' + up('E2', 'B2', 'G#3'), am)), 60, g=0.9, spreadn=0.4).play('bow', bow(0.6, 1.0, 1.8, 5), 'A3+C4+E4:3 A3+C4+F4:3 A3+D4+F4:3 G3+C4+E4:3 G3+C4+E4:3 G3+B3+E4:3 A3+C4+F4:3 G3+C4+E4:3 A3+C4+E4:3 G3+B3+D4:3 A3+C4:1.5 G#3+D4:1.5 A3+C4+E4:9', 60, g=0.8, spreadn=0.6)
    for k in range(7): t = 16.0 * k; p.put('breath', huge(breath((n, k % 2), 3.4, 'in', 620, 1.6), 1.7), t + 0.4, 0.8); p.put('breath', huge(breath((n, k % 2, 2), 3.8, 'out', 460, 1.6), 1.9), t + 7.2, 1.0)
    return p.done(dict(harp=(-23, 'deep', 0.35), hum=(-22, 'deep', 0.5), glass=(-25, 'deep', 0.5), deep=(-25, 'deep', 0.45), bow=(-26, 'deep', 0.5), breath=(-31, 'deep', 0.5)), 104, 8.0, 0.5, 0.8)

@sound('deep_sleeper_in', 2, BIG - 7, fade=1.6, **DARK)
def _(n, i):
    """All the water there is goes a little way towards him."""
    d = 6.6; x = paint(d, lambda t, f: (hum(f, 150 * (1 + 0.5 * t / d), 0.7) + 0.55 * hum(f, 430 * (1 + 0.5 * t / d), 0.6) + 0.12 * hum(f, 1500, 0.8)) * np.interp(t, [0, 0.8, 4.6, 5.6, d], [0, 0.35, 1, 0.5, 0]) ** 1.4, (n, 'in'), 2048)
    return inside(mix((lev(x, -21), 0), (lev(add(cords_deep(n, 5.4, 31 + 2 * i) * swell(5.4, 2.0, 1.2)), -31), 0.6), (lev(cloth((n, 'q'), 1.4, 0.2), -36), 2.0)), 'deep', 0.35, 2.4)
def cords_deep(name, d, f0): x = T(d); return lp(np.maximum(0, np.sin(TAU * np.cumsum(f0 * (1 + 0.05 * wander(d + 0.1, 0.4, (name, 'v'))[:len(x)])) / SR)) ** 3, 420, 2)
@sound('deep_sleeper_out', 2, BIG - 6, fade=2.0, **DARK)
def _(n, i):
    """And it comes back, warm."""
    d = 8.2; x = paint(d, lambda t, f: (hum(f, 210 * (1 - 0.45 * t / d), 0.8) + 0.45 * hum(f, 620 * (1 - 0.4 * t / d), 0.7) + 0.10 * hum(f, 2100, 0.8)) * np.interp(t, [0, 0.35, 1.2, 4.0, d], [0, 0.8, 1, 0.45, 0]) ** 1.3, (n, 'out'), 2048)
    return inside(mix((lev(x, -20), 0), (lev(bubbles(n, 6.0, 9, 110, 420, lambda t: 1 - t / 6.0), -36), 0.3), (lev(puff((n, 'lip'), 0.5, 150, 0.2, 0.06), -33), 6.2)), 'deep', 0.35, 2.6)
@sound('deep_sleeper_sigh', 1, BIG, fade=3.0, q=2)
def _(n, i):
    """He breathes in farther than he has for a long time, holds it, and lets everything go; and the note at the end of the tune is in it."""
    out = paint(9.0, lambda t, f: (hum(f, 190 * (1 - 0.4 * t / 9), 0.8) + 0.5 * hum(f, 560 * (1 - 0.4 * t / 9), 0.7) + 0.14 * hum(f, 2300, 0.8)) * np.interp(t, [0, 0.5, 1.6, 5.0, 9.0], [0, 0.85, 1, 0.4, 0]) ** 1.2, (n, 'out'), 2048); in_ = paint(3.6, lambda t, f: (hum(f, 170 + 60 * t, 0.7) + 0.4 * hum(f, 520, 0.6)) * np.interp(t, [0, 2.9, 3.6], [0, 1, 0]) ** 1.4, (n, 'in'), 2048)
    v = np.sum([choir(hz(q), 7.0, 'o', 6, 1.2, 4.2, 0.16, (n, q)) for q in ('A2', 'E3', 'A3', 'C4')], axis=0); return inside(mix((lev(in_, -24), 0), (lev(out, -18), 4.0), (lev(v, -25), 4.1), (lev(bubbles(n, 7.0, 22, 120, 700, lambda t: 1 - t / 7.0), -33), 4.2)), 'deep', 0.45, 3.6)
@sound('deep_sleeper_turns', 1, HUGE - 1, fade=1.6, q=2)
def _(n, i):
    """A town turns over on its other side."""
    d = 5.6; roar = paint(d, lambda t, f: (hum(f, 62, 0.9) + 0.6 * hum(f, 180, 0.8) + 0.12 * hum(f, 900, 0.9)) * np.interp(t, [0, 0.9, 2.8, 4.2, d], [0, 0.6, 1, 0.5, 0]) ** 1.2, (n, 'roar'), 1024)
    return inside(mix((lev(roar, -16), 0), (lev(huge(cloth(n, 2.6, 0.4), 1.8), -20), 0.3), (lev(huge(cloth((n, 2), 2.2, 0.35), 1.6), -22), 2.2), (lev(creak(n, 3.2, 6, 11, ((70, 10), (150, 11), (330, 11), (700, 10)), 0.4), -23), 0.8), (lev(huge(babble(n, 2, 'sleepy', 'he', 1.6, 1.2, shut=0.45), 1.4), -21), 2.6), (lev(bubbles(n, 4.5, 40, 90, 700), -28), 0.5), (lev(burst(n, (38, 0.6, 0.7, 1.0), (110, 0.8, 0.3, 0.5)), -17), 3.6)), 'deep', 0.4, 3.0)
@sound('deep_sleeper_mutter', 4, CALL - 1, fade=0.8, **DARK)
def _(n, i): return inside(mix((lev(huge(babble(n, (3, 4, 2, 5)[i], 'sleepy', 'he', 1.45 + 0.05 * i, 1.15, shut=0.30), 1.35), -18), 0), (lev(huge(breath(n, 0.9, 'out', 520, 1.6), 1.4), -28), 0.05)), 'deep', 0.4, 2.4)
@sound('deep_lid_lift', 3, WORK + 3, fade=0.6)
def _(n, i): return inside(mix((lev(creak(n, 0.9, 9 + 2 * i, 17, ((92, 11), (205, 12), (450, 11), (980, 10)), 0.35), -22), 0), (lev(huge(cloth(n, 0.6, 0.3), 1.4), -27), 0.05), (lev(whoosh(n, 0.8, 90, 260, 0.6, 0.9), -27), 0), (lev(bell(hz(('E5', 'F5', 'F#5')[i]), 1.4, 'glass', 1.1, 0.5, 0.003, 0.2, n), -34), 0.35)), 'deep', 0.3, 1.6)
@sound('deep_lid_open', 1, HUGE, fade=1.4, q=2)
def _(n, i):
    """All of it is open. There is so much light that it is heard."""
    d = 4.2; glare = np.sum([np.sin(TAU * hz(q) * T(d) * (1 + 0.0007 * k) + k) / (1 + 0.4 * k) for k, q in enumerate(('E4', 'F4', 'B4', 'E5', 'F5', 'B5', 'E6'))], axis=0) * line(d, (0, 0), (0.25, 1), (2.4, 0.8), (d, 0))
    v = np.sum([choir(hz(q), 3.8, 'a', 6, 0.10, 1.4, 0.10, (n, q)) for q in ('E3', 'F3', 'B3', 'E4')], axis=0); return inside(mix((lev(reverse(whoosh(n, 1.0, 200, 1800, 0.2, 0.9)), -20), 0), (lev(glare, -21), 0.9), (lev(v, -17), 0.92), (lev(burst(n, (44, 0.6, 0.8, 1.0), (130, 0.8, 0.35, 0.7), (900, 0.9, 0.15, 0.3)), -14), 0.95), (lev(huge(breath(n, 1.4, 'in', 800, 1.8), 1.3), -20), 0.3)), 'deep', 0.35, 2.8)
@sound('deep_tear_drink', 2, THING + 1, fade=0.8)
def _(n, i): return halo(mix((lev(splash(n, 0.7, 0.4), -24), 0), (lev(drop(n, 420, 0.12, 0.8), -22), 0.02), (lev(bubbles(n, 1.0, 24, 300, 1300), -30), 0.05), *[(lev(bell(hz(q), 2.2, 'bowl', 1.9, 0.5, 0.002, 0.04, (n, k)), -25 - k), 0.12 + 0.16 * k) for k, q in enumerate((('A4', 'C5', 'E5'), ('F4', 'A4', 'C5'))[i])]), 0.4, 'dream', 2.0)

# ------------------------------------------------------------------------------------------------------------------ the one who does not
def trill(name, d, f=2600, rate=41):
    """What such moths say when one takes them up: a dry small creak, forty times a second, with something like a mouse in it."""
    x = T(d); k = f * (1 + 0.10 * np.sin(TAU * 1.7 * x)); y = (np.sin(TAU * np.cumsum(k) / SR) + 0.5 * np.sin(TAU * np.cumsum(k * 1.52) / SR)) * np.clip(np.sin(TAU * np.cumsum(rate * (1 + 0.12 * wander(d + 0.1, 0.12, (name, 'r'))[:len(x)])) / SR), 0, 1) ** 1.6; return y * swell(d, 0.04, 0.12)
def flaps(name, n, d, f=130, hard=0.7):
    """Wings as large as sails, and soft."""
    return mix(*[(add(lev(whoosh((name, k), d * 1.25, f, f * 3.2, 0.42, 0.95, 0.12), -20), lev(huge(cloth((name, k), d * 0.9, 0.35), 1.25), -24), lev(thud((name, k), 52, 0.16, 0.7), -25)), k * d * 1.05, 1.0 - 0.1 * (k % 2)) for k in range(n)])
def clockwork(name, k, gap=0.25, f=1500): return mix(*[(lev(add(tick((name, q), 1200, 6200, 0.004), knock((name, q), f if q % 2 else f * 0.8, 0.8, 0.02, 'wood', 0.1) * 0.7), -28), gap * q) for q in range(k)])
@sound('deep_insomnia_ambient', 4, VOICE + 1, fade=0.6)
def _(n, i):
    v = whispered(babble(n, (5, 3, 6, 4)[i], 'sly', 'she', (0.92, 0.86, 0.98, 0.9)[i], 1.05), 0.2); return inside(mix((lev(v, -21), 0.05), (lev(trill(n, 0.7 + 0.12 * i, (2300, 2600, 2050, 2800)[i]), -30), 0.0), (lev(clockwork(n, 6, 0.25), -30), 0.1), (lev(huge(cloth(n, 0.9, 0.3), 1.2), -28), 0.2)), 'deep', 0.32, 1.8)
@sound('deep_insomnia_wing', 4, WORK + 2, fade=0.3)
def _(n, i): return inside(flaps(n, 1, 0.62 + 0.05 * i, 105 + 12 * i), 'deep', 0.25, 1.2)
@sound('deep_insomnia_hurt', 3, HURT + 1, fade=0.4)
def _(n, i): return inside(mix((lev(trill(n, 0.42 + 0.05 * i, 3200 - 260 * i, 63), -22), 0), (lev(babble(n, 1, 'harsh', 'she', (0.98, 0.9, 1.05)[i], 0.8, ipa=('hˈiː!', 'ˈɪh!', 'kˈiːh!')[i]), -22), 0.01), (lev(huge(cloth(n, 0.4, 0.5), 1.1), -24), 0), (lev(crumbs(n, 12, 0.4, 1800, 6000), -32), 0.05)), 'deep', 0.25, 1.2)
@sound('deep_insomnia_shut', 3, THING + 1, fade=0.7)
def _(n, i):
    """An eye goes to: a soft lid, a small breath of relief, a note of the lullaby that was kept from sounding."""
    return halo(mix((lev(puff(n, 0.16, 520, 0.4), -25), 0), (lev(tick(n, 900, 3800, 0.008), -29), 0.02), (lev(bell(hz(('E5', 'G5', 'A5')[i]), 1.8, 'celesta', 1.4, 0.5, 0.0015, 0.006, n), -23), 0.05), (lev(breath(n, 0.7, 'out', 700), -32), 0.08)), 0.34, 'dream', 1.7)
@sound('deep_insomnia_startled', 2, BIG, fade=1.0)
def _(n, i):
    """Every eye she has opens at once."""
    v = np.sum([babble((n, k), 1, 'harsh', 'she', 0.86 + 0.09 * k, 1.7, ipa=('hˈiːɪː!', 'ˈiːə!', 'hˈɪːiː!')[k]) [:int(SR * 1.0)] if len(babble((n, k), 1, 'harsh', 'she', 0.86 + 0.09 * k, 1.7, ipa=('hˈiːɪː!', 'ˈiːə!', 'hˈɪːiː!')[k])) >= int(SR * 1.0) else fit(babble((n, k), 1, 'harsh', 'she', 0.86 + 0.09 * k, 1.7, ipa=('hˈiːɪː!', 'ˈiːə!', 'hˈɪːiː!')[k]), int(SR * 1.0)) for k in range(3)], axis=0)
    return inside(mix((lev(reverse(whoosh(n, 0.5, 300, 2400, 0.2, 0.8)), -22), 0), (lev(v, -18), 0.42), (lev(trill(n, 1.3, 2500 + 300 * i, 57), -21), 0.45), (lev(strings(hz(('E5', 'F5')[i]), 1.6, 5, 1.2, 0.02, 0.8, n), -23), 0.44), (lev(strings(hz(('F5', 'Gb5')[i]), 1.6, 5, 1.2, 0.02, 0.8, (n, 2)), -23), 0.44), (lev(burst(n, (58, 0.6, 0.4, 1.0), (300, 0.8, 0.12, 0.6)), -17), 0.42), (flaps(n, 2, 0.5, 120), 0.6)), 'deep', 0.35, 2.2)
@sound('deep_insomnia_gust', 2, BIG - 1, fade=0.8)
def _(n, i): return inside(mix((lev(whoosh(n, 1.3, 70, 520, 0.28, 1.0, 0.2), -15), 0), (lev(huge(cloth(n, 0.7, 0.5), 1.4), -20), 0), (lev(thud(n, 44, 0.5, 0.8), -17), 0.05), (lev(wind((n, 'w'), 1.6, 420, 0.8, 0.6, 0.6) * line(1.6, (0, 0), (0.2, 1), (1.6, 0)), -23), 0.15)), 'deep', 0.28, 1.6)
@sound('deep_insomnia_dust', 2, WORK + 3, fade=1.0)
def _(n, i): return inside(mix((flaps(n, 4, 0.34, 150), 0), (lev(sand(n, 2.4, 0.5, 0.95), -28), 0.3), (shimmer(n, ('F6', 'E6', 'B5', 'Bb5', 'F5'), -31, 2.4, 0.22), 0.3)), 'deep', 0.32, 1.8)
@sound('deep_insomnia_gaze', 2, CALL + 1, fade=0.2)
def _(n, i):
    """All the eyes of one wing look at one spot, and one can hear them doing it: it climbs, and there is less and less room in it."""
    d = 2.0; x = T(d); f = np.interp(x, [0, d], [310, 1240 + 80 * i]); y = sum(np.sin(TAU * np.cumsum(f * k * (1 + 0.004 * np.sin(TAU * (5 + k) * x))) / SR + k) / k for k in (1, 1.5, 2.02, 3.03)) * np.interp(x, [0, 0.3, d - 0.06, d], [0, 0.35, 1, 0]); return inside(mix((lev(lp(y, 4200, 1), -20), 0), (lev(trill(n, d, 1900, 29) * np.interp(x, [0, d], [0.2, 1]), -26), 0), (lev(clockwork(n, 12, 0.16, 1700), -27), 0)), 'deep', 0.25, 0.8)
@sound('deep_insomnia_flash', 2, BIG, fade=0.6)
def _(n, i): return inside(mix((lev(burst(n, (2600, 0.9, 0.05, 1.0), (820, 0.8, 0.10, 0.9), (150, 0.7, 0.25, 0.9)), -15), 0), (lev(bell(hz(('B6', 'C7')[i]), 1.4, 'glass', 1.0, 1.0, 0.004, 0.0006, n), -23), 0), (lev(paint(0.9, lambda t, f: hum(f, 5200 - 3000 * t, 0.7) * np.exp(-5 * t), (n, 'hiss'), 512), -24), 0.01)), 'deep', 0.3, 1.6)
@sound('deep_insomnia_sleeps', 2, WORK + 1, fade=0.8)
def _(n, i): return inside(mix((lev(breath(n, 1.3, 'in', 900, 1.1), -26), 0), (lev(trill(n, 0.9, 1500, 17) * 0.8, -33), 0.1), (lev(breath((n, 2), 1.6, 'out', 640, 1.1), -25), 1.35), (lev(babble(n, 1, 'sleepy', 'she', 0.95, 1.3, shut=0.6, ipa='mˈm.'), -28), 1.7)), 'deep', 0.35, 1.8)
@sound('deep_insomnia_folds', 1, CALL + 2, fade=2.4, q=2)
def _(n, i):
    """She lays one wing over the other. A clock that has been going all this time is heard only now, because it stops."""
    return inside(mix((lev(huge(cloth(n, 1.7, 0.4), 1.5), -21), 0), (lev(huge(cloth((n, 2), 1.4, 0.35), 1.5), -22), 1.2), (lev(clockwork(n, 7, 0.36, 1300), -25), 0.4), (lev(knock(n, 700, 0.6, 0.05, 'wood', 0.3), -26), 3.05), (lev(breath(n, 2.4, 'out', 560, 1.3), -23), 3.3), *[(lev(bell(hz(q), 4.0, 'bowl', 3.6, 0.45, 0.002, 0.05, (n, k)), -23 - k), 3.7 + 0.5 * k) for k, q in enumerate(('E4', 'D4', 'C4', 'A3'))]), 'deep', 0.4, 3.4)
@sound('deep_thought', 6, VOICE - 4)
def _(n, i): return inside(mix((lev(bp(babble(n, (3, 4, 2, 5, 3, 4)[i], ('small', 'sly', 'soft')[i % 3], 'she' if i % 2 else 'he', (0.70, 0.66, 0.74, 0.68, 0.72, 0.64)[i], 0.72), 300, 4200), -21), 0), (lev(wings(n, 0.7, 34 + 3 * i, 1900), -32), 0)), 'glass', 0.18, 0.7)

# ------------------------------------------------------------------------------------------------------------------ the seven bells
def handbell(f, d, name, g=1.0): return add(lev(bell(f, d, 'church', d * 0.8, 0.55, 0.0016, 0.002, name), -21), lev(bell(f * 2, d * 0.8, 'chime', d * 0.6, 0.5, 0.0016, 0.001, (name, 2)), -28), lev(tick(name, 1400, 5200, 0.006), -30)) * g
@sound('deep_lullaby_ring', 1, THING + 3, fade=1.6)
def _(n, i): return inside(handbell(hz('D5'), 4.6, n), 'deep', 0.35, 2.4)
@sound('deep_lullaby_right', 1, SMALL, fade=1.0)
def _(n, i): return halo(mix((shimmer(n, ('A5', 'E6'), -26, 1.8, 0.10), 0), (lev(choir(hz('A3'), 1.6, 'u', 4, 0.4, 0.9, 0.12, n), -31), 0)), 0.4, 'dream', 1.8)
@sound('deep_lullaby_wrong', 2, THING - 1, fade=0.6)
def _(n, i): return inside(mix((lev(bell(hz(('Bb4', 'F#4')[i]), 1.6, 'church', 0.9, 0.9, 0.012, 0.001, n), -23), 0), (lev(bell(hz(('B4', 'G4')[i]), 1.4, 'church', 0.8, 0.9, 0.012, 0.001, (n, 2)), -25), 0.02), (lev(trill(n, 0.5, 2700, 47), -31), 0.12)), 'deep', 0.3, 1.4)
@sound('deep_lullaby_whole', 1, CALL + 1, fade=2.6, q=2)
def _(n, i):
    """All seven, one after another, and then the notes that were always wanting."""
    p = Page(n, 96, 0.04, 0.012); q = read(T1, 0.0); hb = lambda f, s, v, m: handbell(f, max(3.4, s + 2.4), m, 0.5 + 0.5 * v); p.play('bells', hb, q, spreadn=0.6).play('hum', sing('u', 0.3, 1.4, 6, 0.12), T1, 0, -12, 1.0, spreadn=0.4).play('low', bow(0.4, 0.8, 2.6, 5), 'A2+E3:6 F2+C3+A3:3 A2+E3+C4:5', 0, spreadn=0.4)
    return p.done(dict(bells=(-19, 'deep', 0.35), hum=(-23, 'deep', 0.5), low=(-25, 'deep', 0.5)), 13, 5.0, 0.0, 0.3)

# ------------------------------------------------------------------------------------------------------------------ how one meets her: three pieces that go round
def tock(name, k): return add(tick((name, k % 4), 1400, 7000, 0.004), knock((name, k % 4), 1500 if k % 2 else 1180, 0.8, 0.022, 'wood', 0.1) * 0.7)
@sound('mus_deep_insomnia_lid', 1, BIG + 1, top=0.7, **SONG)
def _(n, i):
    """Awake. A clock that has seven to the bar: whoever counts along is never done. Over it, very slow, somebody low down goes on humming the tune, and never gets past the fifth note."""
    p = Page(n, 132, 0.0, 0.005, loop=126); o = lambda a, b, c: f'{a}:.5:1.0 {a}:.5:.55 {b}:.5:.8 {a}:.5:.6 {c}:.5:.9 {b}:.5:.65 {a}:.5:.6'; am, f, dm, e, bb, g = o('A2', 'E3', 'C3'), o('F2', 'C3', 'A2'), o('D2', 'A2', 'F2'), o('E2', 'B2', 'G#2'), o('Bb2', 'F3', 'D3'), o('G2', 'D3', 'Bb2')
    bars = [am, am, f, e, am, am, bb, e, dm, dm, am, am, bb, bb, e, e, f, g, am, am, f, g, e, e, am, am, f, f, dm, dm, bb, bb, e, e, e, e]
    p.play('ost', stab(0.9), ' '.join(bars), 0, spreadn=0.2).play('ost', stab(0.7), ' '.join(bars[8:20]), 28, 12, 0.45, 0.25).play('bass', hrp, ' '.join(bars), 0, 0, 0.8)
    ring_ = lambda *q: ' '.join(f'{x}:.5:{0.7 if k % 7 in (0, 2, 4) else 0.45}' for k, x in enumerate(q)); a1, a2 = ring_('E4', 'A4', 'B4', 'C5', 'B4', 'A4', 'G#4'), ring_('F4', 'A4', 'Bb4', 'D5', 'Bb4', 'A4', 'F4'); a3 = ring_('E4', 'G#4', 'B4', 'D5', 'B4', 'G#4', 'F4')
    p.play('circle', kal, ' '.join((a1, a1, a2, a3) * 2), 14, g=0.8, spreadn=0.5).play('circle', kal, ' '.join((a2, a2, a1, a1, a2, a3, a3, a3)), 84, 0, 0.8, spreadn=0.5)
    p.play('choir', sing('o', 0.4, 0.9, 6, 0.06), 'E3+A3:7 G3+B3:3.5 E3+A3:3.5 D3+A3:7 C3+A3:7', 28, g=1.0, spreadn=0.4).play('choir', sing('a', 0.12, 0.5, 6, 0.05), 'A3+C4+E4:7 Bb3+D4+F4:7 A3+C4+E4:7 G#3+B3+E4:7', 56, g=1.0, spreadn=0.5).play('choir', sing('a', 0.10, 0.5, 6, 0.05), 'E4:3.5 G4:3.5 E4:3.5 D4:7 C4:3.5 F4+A4:7 E4+G#4:7 D4+G#4:7', 84, g=1.1, pan=-0.1)
    p.play('trem', bow(1.1, 0.5, 0.7, 5), 'E5:7 F5:7 E5+F5:7 E5+G#5:7 A5:7 A5+Bb5:7 G#5+B5:14', 56, g=0.8, spreadn=0.5)
    for b in range(252):                                                                 # by quavers
        k = b % 7; bar = b // 7; t = p.sec(b * 0.5)
        p.put('clock', tock(n, b), t, 1.0 if k in (0, 2, 4) else 0.45, 0.35 * (-1) ** b)
        if k in (0, 4) or bar >= 8 and k == 2: p.put('drum', drum((n, k), 54, (1.0, 0, 0.55, 0, 0.75)[k]), t)
        if bar % 2 == 0 and k == 0: p.put('wing', flaps((n, bar % 6), 1, 0.7, 115), t - 0.1, 0.9 if bar >= 8 else 0.55, 0.3 if bar % 4 else -0.3)
        if bar >= 24 and k in (1, 3, 5, 6): p.put('bone', knock((n, k, 'b'), 1250, 0.8, 0.03, 'wood', 0.1), t, 0.5, 0.5 * (-1) ** k)
        if bar % 8 == 7 and k >= 4: p.put('drum', drum((n, 'r', k), 74 + 5 * k, 0.6, 0.25), t); p.put('drum', drum((n, 'r2', k), 78 + 5 * k, 0.5, 0.2), t + 0.11)
    for k, t in enumerate((7, 42, 77, 112)): p.put('says', whispered(babble((n, k), 5, 'sly', 'she', 0.9, 1.0), 0.2), p.sec(t), 1.0, -0.5 if k % 2 else 0.5)
    return p.done(dict(ost=(-19, 'hall', 0.2), bass=(-23, 'room', 0.2), circle=(-23, 'hall', 0.35), choir=(-19, 'deep', 0.35), trem=(-26, 'hall', 0.4), clock=(-27, 'room', 0.2), drum=(-18, 'hall', 0.22), wing=(-24, 'deep', 0.3), bone=(-31, 'hall', 0.25), says=(-28, 'deep', 0.4)), 126, 5.0, 0.0, 0.45)
@sound('mus_deep_insomnia_lashes', 1, BIG + 1, top=0.7, **SONG)
def _(n, i):
    """On Its Side. Everything runs downwards, harps and basses, and is up again at the next bar; there is nothing under one but dark. The tune goes against it, upwards, in the horns."""
    p = Page(n, 156, 0.0, 0.005, loop=156); dn = lambda *q: ' '.join(f'{x}:.5:{0.95 - 0.07 * k:.2f}' for k, x in enumerate(q)); am, f, dm, e, c, bb = dn('E5', 'C5', 'A4', 'E4', 'C4', 'A3', 'E3', 'C3', 'A2', 'E2', 'A2', 'C3'), dn('F5', 'C5', 'A4', 'F4', 'C4', 'A3', 'F3', 'C3', 'A2', 'F2', 'A2', 'C3'), dn('F5', 'D5', 'A4', 'F4', 'D4', 'A3', 'F3', 'D3', 'A2', 'D2', 'A2', 'D3'), dn('E5', 'D5', 'B4', 'G#4', 'E4', 'D4', 'B3', 'G#3', 'E3', 'B2', 'E2', 'G#2'), dn('G5', 'E5', 'C5', 'G4', 'E4', 'C4', 'G3', 'E3', 'C3', 'G2', 'C3', 'E3'), dn('F5', 'D5', 'Bb4', 'F4', 'D4', 'Bb3', 'F3', 'D3', 'Bb2', 'F2', 'Bb2', 'D3')
    bars = [am, am, f, f, dm, dm, e, e, am, c, f, dm, bb, bb, e, e, am, f, c, dm, bb, e, am, e, e, e]
    p.play('harp', hrp, ' '.join(bars), 0, spreadn=0.7).play('low', stab(1.0), ' '.join(f'{q}:1:1.0 {q}:.5:.5 {q}:1:.8 {q}:.5:.6 {q}:1.5:.7 {q}:1.5:.6' for q in ('A1', 'A1', 'F1', 'F1', 'D2', 'D2', 'E1', 'E1', 'A1', 'C2', 'F1', 'D2', 'Bb1', 'Bb1', 'E1', 'E1', 'A1', 'F1', 'C2', 'D2', 'Bb1', 'E1', 'A1', 'E1', 'E1', 'E1')), 0, 12, 1.0)
    p.play('horns', organ, 'A3:3 C4:3 E4:6 D4:3 F4:3 E4:6 A3+E4:3 C4+G4:3 C4+A4:6 A3+F4:6 Bb3+D4:3 D4+F4:3 F4+Bb4:6 E4+G#4:6 D4+B4:6', 24, g=0.8, spreadn=0.3).play('choir', sing('a', 0.10, 0.5, 6, 0.05), 'E4+A4:3 G4+C5:3 E4+A4:3 D4+A4:3 C4+G4:6 A3+F4:3 C4+A4:3 D4+Bb4:6 E4+G#4:6 E4+A4+C5:6 E4+B4:6 G#3+D4+E4:12', 96, g=1.1, pan=-0.1)
    p.play('trem', bow(1.1, 0.4, 0.6, 5), 'E5:12 F5:12 F5+A5:12 E5+G#5:12', 0, g=0.7, spreadn=0.5).play('trem', bow(1.1, 0.4, 0.6, 5), 'E5+A5:12 E5+G5:12 F5+Bb5:6 E5+G#5:6 A5+E5:6 B5+E5:18', 96, g=0.8, spreadn=0.5).play('bell', tol, 'A2:24:1.0 A2:24:0.9 A2:24:1.0 E2:24:0.9 A2:24:1.0 A2:12:0.9 E2:24:1.0', 0)
    for k, (t, path, s) in enumerate(((22, ((0, 'E5'), (1, 'E3')), 2.6), (46, ((0, 'F5'), (1, 'D3')), 2.6), (94, ((0, 'E5'), (1, 'A2')), 3.0), (140, ((0, 'B5'), (1, 'E3')), 4.0))): p.put('slide', _glide(path, s, (n, k)), p.sec(t), 1.0, 0.5 if k % 2 else -0.5)
    for b in range(156):
        k = b % 6; bar = b // 6; t = p.sec(b)
        if k in (0, 3) or bar >= 8 and k == 4 or bar >= 16 and k == 1: p.put('drum', drum((n, k), 50, (1.0, 0.5, 0, 0.75, 0.5)[k]), t)
        if bar >= 4: p.put('clock', tock(n, 2 * b), t, 0.8, 0.4); p.put('clock', tock(n, 2 * b + 1), t + p.sec(b + 0.5) - p.sec(b), 0.45, -0.4)
        if k == 0 and bar % 2: p.put('wing', flaps((n, bar % 6), 1, 0.6, 130), t - 0.08, 0.8, 0.4 if bar % 4 == 1 else -0.4)
        if bar in (7, 15, 25) and k >= 3: [p.put('drum', drum((n, 'r', k, j), 66 + 7 * k + 3 * j, 0.55, 0.22), t + j * (p.sec(b + 0.5) - t)) for j in range(2)]
    return p.done(dict(harp=(-20, 'hall', 0.3), low=(-19, 'hall', 0.2), horns=(-20, 'deep', 0.35), choir=(-18, 'deep', 0.35), trem=(-26, 'hall', 0.4), bell=(-23, 'deep', 0.35), slide=(-26, 'deep', 0.6), drum=(-17, 'hall', 0.22), clock=(-30, 'room', 0.2), wing=(-25, 'deep', 0.3)), 156, 5.0, 0.0, 0.45)
@sound('mus_deep_insomnia_within', 1, BIG - 1, top=0.7, **SONG)
def _(n, i):
    """In the Eye. Hardly anything is left of it but a heart, a clock and glass. All who sleep breathe round about one; and the lullaby has got so far that she has to sing against it."""
    p = Page(n, 92, 0.0, 0.006, loop=96); o = lambda a, b: f'{a}:.5:1.0 {a}:.5:.5 {b}:.5:.7 {a}:.5:.5 {a}:.5:.8 {b}:.5:.55 {a}:.5:.7 {b}:.5:.5'; am, f, dm, e, c, g = o('A2', 'E3'), o('F2', 'C3'), o('D2', 'A2'), o('E2', 'B2'), o('C3', 'G3'), o('G2', 'D3')
    bars = [am, am, f, f, dm, dm, e, e, am, f, dm, c, c, e, f, c, am, g, f, e, am, dm, e, e]; p.play('ost', stab(0.7), ' '.join(bars), 0, g=0.9, spreadn=0.2)
    p.play('glass', gls, 'E6:2:0.6 F6:2:0.6 E6:2:0.6 B5:2:0.6 C6:2:0.6 B5:2:0.6 G#5:4:0.6 F6:2:0.6 E6:2:0.6 D6:2:0.6 C6:2:0.6 B5:4:0.6 G#5:4:0.6', 0, pan=0.3, spreadn=0.4).play('box', box, sour(T1, 3), 8, 0, 0.9, 0.35)
    p.play('hum', sing('u', 0.3, 0.9, 6, 0.10), 'E4:2 G4:2 E4:2 D4:4 C4:2 A3:2 C4:2 D4:2 E4:6 C4:2 E4:2 D4:4', 32, g=1.0, spreadn=0.3).play('choir', sing('o', 0.3, 0.9, 6, 0.06), 'A2+E3:4 F2+C3:4 D3+A3:4 C3+G3:4 C3+G3:4 E3+B3:4 F3+A3:4 C3+G3:4 A2+E3:4 G2+D3:4 F2+C3:4 E3+G#3:4', 32, g=0.8, spreadn=0.5)
    p.play('she', bow(1.2, 0.15, 0.4, 3), 'Bb5:2 B5:2 Bb5:1 A5:1 G#5:2 A5:2 Bb5:2 B5:4 C6:2 B5:2 Bb5:2 A5:2 G#5:4 F5:2 E5:2', 64, g=0.9, pan=0.4).play('choir', sing('a', 0.15, 0.6, 6, 0.05), 'E4+A4:4 D4+G4:4 C4+F4:4 B3+E4:4 E4+A4:4 F4+A4:4 E4+G#4:8', 64, g=1.0, pan=-0.1)
    for b in range(96):
        k = b % 4; bar = b // 4; t = p.sec(b)
        if k in (0, 2): p.put('drum', thud((n, 'h', b % 8), 52, 0.32, 0.7), t, 1.0 if k == 0 else 0.7); p.put('drum', thud((n, 'h2', b % 8), 47, 0.24, 0.7), t + 0.24, 0.55)
        if bar >= 16 and k in (0, 3): p.put('drum', drum((n, k), 54, 0.8), t)
        for j in range(2): p.put('clock', tock(n, 2 * b + j), p.sec(b + 0.5 * j), 0.8 if j == 0 else 0.4, 0.4 * (-1) ** j)
        if b % 8 == 0: p.put('sleep', np.mean(np.atleast_2d(breath((n, b % 24), 2.2, 'in' if b % 16 else 'out', 620, 1.1)), axis=0), t, 0.9, -0.6 if b % 16 else 0.6)
    return p.done(dict(ost=(-21, 'hall', 0.25), glass=(-24, 'glass', 0.5), box=(-25, 'glass', 0.5), hum=(-20, 'deep', 0.45), choir=(-20, 'deep', 0.4), she=(-24, 'hall', 0.4), drum=(-18, 'hall', 0.2), clock=(-28, 'glass', 0.3), sleep=(-29, 'deep', 0.5)), 96, 5.0, 0.0, 0.5)

# ------------------------------------------------------------------------------------------------------------------ what comes of it up there

@sound('air_deep_warm_wind', 1, AIR + 4, fade=6.0, q=2)
def _(n, i):
    """A wind that has been under somebody's quilt. It comes over all the world once, goes through every tree there is, and is gone."""
    d = 27.0; e = line(d, (0, 0), (5.0, 0.8), (11.0, 1.0), (18.0, 0.75), (d, 0)); v = np.sum([hold(hz(q), d, (n, q), 'u', 5, 0.14, 13.0, 0.6, 0.2 * k) for k, q in enumerate(('A3', 'C4', 'E4'))], axis=0)
    return mix((lev(gale(n, d, 330, 0.7, 0.8, 3.0) * e, -22), 0), (lev(both(lambda s: np.resize(leaves((n, s), 2.6, 0.3), int(SR * d)) * wander(d, 0.9, (n, s, 'l'))) * e, -31), 0), (lev(inside(v, 'sky', 0.6)[..., :int(SR * d)] * e, -33), 0), (lev(inside(mix(*[(bell(hz(q), 4.0, 'bowl', 3.4, 0.4, 0.002, 0.08, (n, k)), 8.0 + 1.1 * t) for k, (q, t) in enumerate((('E5', 0), ('G5', 1), ('E5', 2), ('D5', 3), ('C5', 5), ('A4', 6), ('C5', 7), ('D5', 8), ('E5', 9)))], d=d), 'sky', 0.8)[..., :int(SR * d)], -32), 0), d=d)
@sound('deep_tin_speak', 1, VOICE - 4, fade=0.8)
def _(n, i): v = whispered(babble(n, 5, 'soft', 'she', 1.0, 1.0), 0.1); return inside(mix((lev(v, -23), 0), (lev(eq(bp(np.mean(np.atleast_2d(inside(v, 'glass', 0.8)), axis=0), 500, 2600), ('peak', 1100, 10, 2.0)), -26), 0.10), (lev(harpstring(n, 2.4, 'A4'), -34), 0.3)), 'close', 0.25)
@sound('deep_tin_answer', 2, VOICE - 2, fade=1.2)
def _(n, i): v = huge(babble(n, (2, 3)[i], 'sleepy', 'he', 1.5, 1.2, shut=0.35), 1.25); return inside(mix((lev(eq(bp(v, 220, 2600), ('peak', 900, 9, 1.6)), -21), 0.9), (lev(harpstring((n, 2), 3.0, 'A3'), -33), 0), (lev(eq(bp(breath(n, 1.4, 'out', 560, 1.5), 260, 2600), ('peak', 900, 8, 1.6)), -29), 2.4)), 'close', 0.3)

# ------------------------------------------------------------------------------------------------------------------ names
@sound('deep_thing_named', 1, THING + 2, fade=1.6)
def _(n, i): return halo(mix((lev(breath(n, 1.0, 'in', 760), -31), 0), *[(lev(bell(hz(q), 3.2, 'celesta', 2.6, 0.6, name=(n, k)), -22 - 0.7 * k), 0.7 + t) for k, (q, t) in enumerate((('A4', 0), ('E5', 0.24), ('A5', 0.48), ('B5', 0.72), ('E6', 1.1)))], (lev(choir(hz('A3'), 3.4, 'u', 5, 0.6, 2.0, 0.10, n), -27), 0.7), (lev(choir(hz('E4'), 3.4, 'u', 5, 0.8, 2.0, 0.10, (n, 2)), -29), 0.9)), 0.45, 'dream', 3.0)
@sound('deep_named_holds', 2, THING, fade=0.5)
def _(n, i): return halo(mix((lev(bell(hz(('E6', 'F#6')[i]), 1.4, 'glass', 1.1, 0.5, 0.0012, 0.002, n), -24), 0), (lev(reverse(whoosh(n, 0.45, 500, 2000, 0.2, 0.6)), -27), 0), (lev(burst(n, (1500, 0.8, 0.04, 1.0), (420, 0.8, 0.06, 0.6)), -25), 0)), 0.3, 'dream', 1.2)
@sound('deep_named_shoves', 2, THING + 5, fade=0.3)
def _(n, i): return inside(mix((lev(plate(n, 210 + 24 * i, 1.0, 0.24), -19), 0), (lev(burst(n, (72, 0.7, 0.24, 1.0), (260, 0.8, 0.10, 0.8)), -16), 0), (lev(whoosh(n, 0.5, 240, 900, 0.18, 0.9, 0.2), -21), 0.01)), 'far', 0.22)
@sound('deep_named_saves', 1, CALL, fade=1.4)
def _(n, i): return halo(mix((lev(heart(n, 0, 52, 0.26), -17), 0), (lev(heart((n, 2), 0, 54, 0.26), -18), 0.9), (lev(breath(n, 1.0, 'in', 820, 1.1), -23), 0.35), (lev(bell(hz('A3'), 3.4, 'bowl', 3.0, 0.5, 0.002, 0.03, n), -21), 0.02), (lev(bell(hz('E4'), 3.0, 'bowl', 2.6, 0.5, 0.002, 0.03, (n, 2)), -24), 0.45)), 0.35, 'dream', 2.2)
@sound('deep_named_leaps', 2, SMALL + 2)
def _(n, i): return inside(mix((lev(puff(n, 0.30, 300 + 40 * i, 0.45, 0.01), -22), 0), (lev(whoosh(n, 0.32, 500, 1700, 0.3, 0.6, 0.2), -25), 0.01), (lev(cloth(n, 0.2, 0.4), -30), 0)), 'close', 0.2)
