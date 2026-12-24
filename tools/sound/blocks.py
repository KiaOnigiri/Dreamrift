"""What the blocks of the mod sound like underfoot, under a pick and in the hand. A matter is described once; its steps and its breaking are drawn from that."""
from .foley import *
from .made import sound, STEP, DIG

SCALE = [hz(n) for n in ('A5', 'C6', 'D6', 'E6', 'G6', 'A6', 'C7', 'D7')]        # the notes of the lullaby: whatever rings in a dream rings with one of them

def touch(name, m, force=1.0, i=0):
    """One contact with a matter."""
    r = seed((name, 'touch')); parts = []; k = r.uniform(0.9, 1.12)
    if 'mass' in m: parts.append((burst(name, *[(h * k * r.uniform(0.92, 1.08), w, l * r.uniform(0.8, 1.25), a * r.uniform(0.75, 1.2) * (force ** (0.5 + 0.35 * n))) for n, (h, w, l, a) in enumerate(m['mass'])]), 0, 0.5 + 0.5 * force))
    for f, a, l in m.get('body', ()): parts.append((modes(l * 1.5 + 0.02, [(f * k * r.uniform(0.96, 1.04), a * r.uniform(0.6, 1.2), l * r.uniform(0.8, 1.2))], 0.0012, (name, f)), 0, force))
    if 'tick' in m: lo, hi, t, g = m['tick']; parts.append((tick(name, lo, hi, t), 0, g * force ** 1.5))
    if 'soft' in m: what, d, g = m['soft'][:3]; parts.append((what((name, 's'), d * r.uniform(0.85, 1.15), *m['soft'][3:]), 0, g * (0.5 + 0.5 * force)))
    if 'grit' in m: n, d, lo, hi, g = m['grit']; parts.append((crumbs((name, 'g'), max(1, int(n * (0.5 + force))), d, lo, hi, 0.004), 0.004, g * force))
    if 'ring' in m:
        body, l, g, high = m['ring']; f = SCALE[(i * 3 + int(r.integers(0, 2))) % len(SCALE)] * high; parts.append((bell(f, l * 1.3, body, l, 0.7, 0.002, m.get('gentle', 0.004), name), 0.003, g * (0.6 + 0.4 * force)))
    return mix(*parts)

def step(name, i, m):
    """The heel, the rest of the foot, and what shifts under it."""
    r = seed((name, 'step')); mute = {k: v for k, v in m.items() if k != 'ring'}; a = r.uniform(0.05, 0.075); parts = [(touch((name, 'heel'), m, r.uniform(0.75, 0.95), i), 0), (touch((name, 'toe'), m if m.get('both') else mute, r.uniform(0.35, 0.55), i + 1), a, 0.75)]
    if r.uniform() < 0.75: parts.append((touch((name, 'edge'), mute, r.uniform(0.12, 0.25), i + 2), a + r.uniform(0.04, 0.08), 0.6))
    return inside(mix(*parts), 'close', 0.30)

def dig(name, i, m):
    r = seed((name, 'dig')); parts = [(touch((name, 0), m, 1.2, i), 0), (touch((name, 1), m, 0.6, i + 2), r.uniform(0.028, 0.045), 0.7), (touch((name, 2), m, 0.4, i + 5), r.uniform(0.08, 0.12), 0.6), (touch((name, 3), {k: v for k, v in m.items() if k != 'ring'}, 0.2), r.uniform(0.15, 0.2), 0.5)]
    if 'fall' in m: n, d, lo, hi, g = m['fall']; parts.append((crumbs((name, 'fall'), n, d, lo, hi, 0.005), 0.03, g))
    if 'after' in m: what, d, g = m['after'][:3]; parts.append((what((name, 'after'), d, *m['after'][3:]), 0.02, g))
    return inside(mix(*parts), 'close', 0.40)

MATTER = {
    # stone that somebody dreamt: softer than stone, and a note in it that one is not sure of
    'dreamstone': dict(mass=((190, 0.75, 0.11, 1.0), (560, 0.7, 0.075, 0.75), (1700, 0.9, 0.045, 0.30), (4200, 0.8, 0.025, 0.10)), tick=(900, 5200, 0.003, 0.30), grit=(4, 0.10, 1300, 4600, 0.16), fall=(14, 0.30, 900, 4200, 0.28), ring=('crystal', 0.42, 0.035, 1.0)),
    # the wood of a tree that grows asleep: hollow, light, dry
    'dreamwood': dict(mass=((230, 0.45, 0.13, 1.0), (520, 0.5, 0.09, 0.7), (1150, 0.7, 0.05, 0.28), (3000, 0.9, 0.025, 0.08)), body=((285, 0.10, 0.09), (690, 0.05, 0.06)), tick=(600, 3600, 0.003, 0.22), fall=(6, 0.22, 1100, 3300, 0.18), after=(creak, 0.16, 0.12, 70, 120)),
    # cloud: it gives, and sighs
    'cloud': dict(soft=(puff, 0.26, 0.9, 430, 0.30), mass=((85, 0.6, 0.09, 0.5),), after=(breath, 0.5, 0.10, 'out', 1400)),
    # light that has set: warm glass, and every step on it a note
    'light': dict(mass=((170, 0.7, 0.10, 1.0), (640, 0.8, 0.05, 0.35), (2600, 0.9, 0.03, 0.10)), tick=(1800, 6800, 0.003, 0.10), ring=('kalimba', 0.9, 0.30, 0.5), gentle=0.006, fall=(12, 0.34, 2600, 8200, 0.16)),
    # crystals: onirite, the glass of the moon, a shard of memory
    'crystal': dict(mass=((240, 0.8, 0.07, 0.6), (1300, 0.9, 0.05, 0.5), (4200, 0.9, 0.04, 0.35)), tick=(2500, 11000, 0.003, 0.35), grit=(4, 0.08, 3200, 8000, 0.14), fall=(18, 0.4, 2600, 9000, 0.3), ring=('crystal', 0.8, 0.16, 1.0), both=True),
    # woven stuff: the walls of a memory, heaps of the lost, a catcher of dreams
    'weave': dict(mass=((150, 0.8, 0.12, 1.0), (480, 0.9, 0.09, 0.5)), soft=(cloth, 0.20, 0.35, 0.6), after=(tear, 0.24, 0.06, 0.6)),
    # the inside of the Eater
    'belly': dict(mass=((95, 0.7, 0.16, 1.0), (300, 0.7, 0.10, 0.4)), soft=(squelch, 0.24, 1.6, 330), after=(bubbles, 0.4, 0.5, 16, 200, 700)),
    # its nest: bone and gnawed stone
    'bone': dict(mass=((260, 0.7, 0.09, 0.9), (840, 0.45, 0.075, 0.9), (1750, 0.5, 0.05, 0.4), (4000, 0.8, 0.025, 0.12)), body=((830, 0.08, 0.06), (1640, 0.05, 0.05)), tick=(1400, 6500, 0.003, 0.25), grit=(3, 0.12, 900, 3000, 0.2), fall=(9, 0.3, 700, 2600, 0.32)),
    # leaves and grass that only grow where someone sleeps
    'foliage': dict(soft=(leaves, 0.24, 0.8, 0.35), mass=((130, 0.7, 0.08, 0.3), (900, 1.0, 0.06, 0.25)), ring=('chime', 0.35, 0.012, 2.0), after=(leaves, 0.3, 0.4, 0.5)),
    # brass and copper small enough to carry: lamps, clocks, bowls
    'brass': dict(mass=((230, 0.7, 0.09, 1.0), (900, 0.7, 0.06, 0.6), (3200, 0.9, 0.035, 0.22)), body=((1120, 0.10, 0.20), (2460, 0.08, 0.16), (4130, 0.05, 0.11), (5900, 0.025, 0.07)), tick=(1800, 8000, 0.003, 0.28), fall=(3, 0.16, 2400, 6000, 0.18)),
    # ground a dream has left: ash, dry earth
    'ash': dict(soft=(sand, 0.2, 0.22, 0.03, 0.1), mass=((140, 0.8, 0.12, 1.0), (430, 0.9, 0.08, 0.6)), grit=(6, 0.12, 500, 2100, 0.2), fall=(16, 0.3, 450, 1900, 0.26)),
}

for _k, _m in MATTER.items():
    sound(_k + '_step', 8 if _k == 'light' else 6, STEP + (3 if _k in ('light', 'dreamwood') else 0))(lambda n, i, m=_m: step(n, i, m))
    sound(_k + '_dig', 4, DIG)(lambda n, i, m=_m: dig(n, i, m))
