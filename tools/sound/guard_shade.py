"""Two that stand guard and have hardly a body. A shadow: whatever it does is what its owner does, heard through a blanket, with the air going in where it should go out. And a book that tells itself."""
from .foley import *
from .made import *
from .life import L, dust
from .speech import babble
from .things import shimmer, clink, click


def through(x, f=900): return lp(x, f, 2)                                                 # as if there were a door between

def drawn(name, d, f=420, air=0.5):
    """Air that is drawn in: a breath, the wrong way round."""
    return reverse(puff((name, 'in'), d, f, air, 0.03))


# ------------------------------------------------------------------ one's own shadow
@sound('shadow_pin', 2, THING, fade=0.5)
def _(n, i):
    """A pin goes through something that is not there, and into the floor. Then one takes a step, and something stays behind."""
    return inside(mix((clink((n, 'tip'), 3900 + 240 * i, -33, 0.35), 0), (lev(knock(n, 640 - 40 * i, 0.85, 0.05, 'wood', 0.7), -22), 0.012), (lev(burst((n, 'in'), (190, 0.8, 0.06, 1.0), (900, 0.8, 0.02, 0.4)), -26), 0.015),
        (lev(tear((n, 'off'), 0.55, 0.3), -29), 0.20), (lev(through(cloth((n, 'off'), 0.5, 0.8), 1500), -25), 0.18), (lev(drawn(n, 0.8, 330), -27), 0.10), (lev(lp(bell(hz(('E3', 'D3')[i]), 1.8, 'chime', 1.4, 0.3, 0.006, 0.01, n), 700), -30), 0.72)), 'close', 0.30)

@sound('shadow_strike', 4, THING - 1)
def _(n, i):
    """The blow of somebody in the next room."""
    return inside(mix((lev(drawn(n, 0.16, 520 + 40 * i), -29), 0), (lev(through(whoosh(n, 0.24, 300, 900 + 90 * i, 0.45, 0.4, 0.3), 1200), -20), 0.07), (lev(through(thud((n, 't'), 84 - 5 * i, 0.12, 0.6), 500), -21), 0.19), (lev(through(cloth((n, 'c'), 0.2, 0.6), 1100), -27), 0.17)), 'close', 0.34)

@sound('shadow_shoot', 3, THING - 1)
def _(n, i):
    return inside(mix((lev(drawn(n, 0.12, 460), -31), 0), (lev(through(pluck(hz(('E2', 'F#2', 'D2')[i]), 0.7, 0.35, 0.5, n), 800), -21), 0.05), (lev(through(whoosh(n, 0.4, 900, 260, 0.2, 0.4, 0.4), 1400), -24), 0.06)), 'close', 0.32)

@sound('shadow_press', 2, SMALL)
def _(n, i):
    """A finger that weighs nothing."""
    return inside(mix((lev(drawn(n, 0.2, 380), -33), 0), (lev(through(knock(n, 420 + 60 * i, 0.4, 0.04, 'wood', 0.5), 1300), -25), 0.15), (lev(through(cloth(n, 0.14, 0.7), 1400), -31), 0.12)), 'close', 0.3)

@sound('shadow_fade', 2, THING, fade=1.0)
def _(n, i):
    """Light runs over it, and it goes like paper in a candle, but without a flame."""
    q = (('E5', 'B5', 'E6', 'G#6'), ('D5', 'A5', 'D6', 'F#6'))[i]; d = 1.15
    fizz = paint(d, lambda t, f: shelf(f, 1800, 9000, 1.0) * np.interp(t, [0, 0.06, 0.4, d], [0, 1, 0.45, 0]) ** 1.4, (n, 'fizz'), 512)
    return halo(mix((lev(fizz, -26), 0), (lev(paper((n, 'curl'), 0.7, 0.35), -30), 0.05), (lev(through(breath((n, 'out'), 0.9, 'out', 420, 1.0), 900), -25), 0.05), *[(lev(bell(hz(x), 1.6, 'glass', 1.2, 0.5, 0.004, 0.01, (n, k)), -31 - k), 0.04 + 0.09 * k) for k, x in enumerate(q)], (clink((n, 'falls'), 3500, -30, 0.5), 0.86), (clink((n, 'hops'), 3700, -36, 0.4), 1.02)), 0.28, 'sky', 1.6)

@sound('shadow_back', 2, THING - 1, fade=0.5)
def _(n, i):
    """It comes over the floor, and is under one's heels as if it had never been anywhere."""
    return inside(mix((clink((n, 'out'), 3300 + 200 * i, -32, 0.4), 0), (lev(through(cloth((n, "slides"), 0.8, 0.85), 1300), -26), 0.05), (lev(sand((n, 'floor'), 0.7, 0.5, 0.5), -33), 0.06),
        (lev(through(thud((n, 'heel'), 96, 0.10, 0.5), 600), -23), 0.74), (lev(through(thud((n, 'heel2'), 88, 0.10, 0.5), 600), -25), 0.86), (lev(breath((n, 'rest'), 0.8, 'out', 520, 0.8), -33), 0.80)), 'close', 0.28)


# ------------------------------------------------------------------ the teller of tales
def old_voice(name, n, pitch=0.92, slow=1.0, **how):
    """It is a book that speaks: an old voice, a little muffled, with paper in it."""
    x = lp(babble(name, n, 'old', 'he', pitch, slow, **how), 2600, 1)
    return add(x, lev(paper((name, 'in'), len(x) / SR, 0.15), -38))

@sound('story_put', 2, SMALL)
def _(n, i):
    """A book laid on a cushion."""
    return inside(mix((lev(thud(n, 110 - 12 * i, 0.10, 0.5), -23), 0), (lev(cloth(n, 0.24, 0.75), -25), 0.01), (lev(paper(n, 0.16, 0.35), -31), 0.03)), 'room', 0.2)

@sound('story_open', 2, THING, fade=0.4)
def _(n, i):
    """Its cover goes back, the pages fall into place, and it clears its throat."""
    return inside(mix((lev(creak(n, 0.34, 60, 96), -31), 0), (lev(paper(n, 0.42, 0.5), -23), 0.12), (lev(knock(n, 300, 0.4, 0.05, 'wood', 0.6), -28), 0.46),
        (lev(old_voice((n, 'ahem'), 2, 0.95, 0.8, ipa=('ʌhˈʌm! ˈʌm.', 'hˈʌm hˈʌm.')[i]), -21), 0.72)), 'room', 0.25)

@sound('story_voice', 7, VOICE - 3, fade=0.3)
def _(n, i):
    """What it says one does not make out; only that it is a story."""
    return inside(lev(old_voice(n, (6, 7, 5, 8, 6, 7, 5)[i], (0.90, 0.95, 0.88, 0.93, 0.98, 0.86, 0.92)[i], (1.0, 0.95, 1.1, 0.9, 1.0, 0.95, 1.12)[i]), -20), 'room', 0.28)

@sound('story_page', 4, SMALL)
def _(n, i):
    return inside(mix((lev(paper(n, 0.34 + 0.05 * i, 0.6), -22), 0), (lev(whoosh(n, 0.24, 700, 1700, 0.5, 0.4, 0.1), -32), 0.05)), 'room', 0.2)

@sound('story_shut', 2, THING, fade=0.5)
def _(n, i):
    """The end: it shuts softly, and is content with itself."""
    return inside(mix((lev(old_voice((n, 'so'), 1, 0.9, 1.5, ipa=('mˈm̩m.', 'hˈɑːm.')[i]), -23), 0), (lev(paper(n, 0.24, 0.4), -26), 0.66), (lev(thud(n, 120, 0.12, 0.6), -22), 0.84), (lev(bell(hz(('B4', 'G4')[i]), 1.6, 'kalimba', 1.2, 0.4, 0.004, 0.004, n), -31), 0.9)), 'room', 0.28)

@sound('story_broken', 2, THING + 1)
def _(n, i):
    """Somebody has struck a listener: it shuts with a bang."""
    return inside(mix((lev(old_voice((n, 'oh'), 1, 1.12, 0.7, ipa=('ˈoʊ!', 'ˈʌh!')[i]), -21), 0), (lev(paper(n, 0.12, 0.8), -22), 0.16), (lev(knock(n, 210, 0.85, 0.09, 'wood', 0.9), -17), 0.24), (lev(thud((n, 't'), 84, 0.16, 0.6), -19), 0.24)), 'room', 0.3)

@sound('story_sit', 4, SMALL - 2)
def _(n, i):
    """Somebody lets themselves down on the ground."""
    return inside(mix((lev(cloth(n, 0.32, 0.6), -25), 0), (lev(thud(n, 92 - 6 * i, 0.12, 0.6), -24), 0.16), (lev(breath(n, 0.5, 'out', 620, 1.1), -35), 0.12)), 'close', 0.25)

@sound('story_gone', 3, SMALL - 2, fade=0.8)
def _(n, i):
    """They have gone home."""
    return halo(mix((lev(sand(n, 0.7, 0.1, 0.7), -30), 0), (lev(breath(n, 0.9, 'out', 760, 1.0), -32), 0.05), *[(lev(bell(hz(x), 1.2, 'celesta', 0.9, 0.5, 0.004, 0.006, (n, k)), -33), 0.08 * k) for k, x in enumerate((('A5', 'E5'), ('G5', 'D5'), ('B5', 'F#5'))[i])]), 0.3)
