#!/usr/bin/env python3
"""Makes the sounds of the mod: every one that is named, every one of a chapter of tools/sound (blocks, life, …), or all of them. Nothing is recorded: see sound/kit.py."""
import os, sys, time, importlib, glob
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
from sound import made
CHAPTERS = [os.path.basename(f)[:-3] for f in sorted(glob.glob(HERE + '/sound/*.py')) if os.path.basename(f)[:-3] not in ('__init__', 'kit', 'foley', 'made', 'events')]
of = {}
for c in CHAPTERS: importlib.import_module('sound.' + c)
for n, m in made.MADE.items(): of.setdefault(m[0].__module__.split('.')[-1], []).append(n)
if __name__ == '__main__':
    t = time.time(); a = sys.argv[1:]; names = [n for x in a for n in of.get(x, [x])] if a else list(made.MADE); r = made.run(names); slow = sorted(r, key=lambda x: -x[1])[:3]
    print(f'{len(r)} sounds in {time.time() - t:.0f} s; the slowest: ' + ', '.join(f'{n} {s:.1f} s' for n, s in slow))
    if not a:
        for f in glob.glob(made.OUT + '/*.ogg'):
            if os.path.basename(f)[:-4] not in made.MADE and not os.path.basename(f).startswith(('hotel_', 'bed_', 'deep_', 'waking_', 'own_', 'wing_')): print('no maker:', os.path.basename(f))
