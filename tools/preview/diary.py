"""Writes the islet an event of the day described by data puts into a dream, as core/DiaryEvents lays it, for tools/preview/blocks.py. Not part of the mod.
    python3 tools/preview/diary.py data/.../dreamrift_diary/name.json out.json"""
import json, sys
j = json.load(open(sys.argv[1]))
p = j['puts']
r = max(3, min(6, p.get('radius', 4)))
blocks = []
def pad(y, rr, state):
    for dz in range(-rr, rr + 1):
        for dx in range(-rr, rr + 1):
            if dx * dx + dz * dz <= rr * rr + 1:
                blocks.append([dx, y, dz, state])
pad(-1, r, p.get('floor', 'dreamrift:dreamstone'))
pad(-2, r - 1, 'dreamrift:dreamstone')
pad(-3, max(1, r - 3), 'dreamrift:dreamstone')
b = p.get('build')
if b:
    for y, rows in enumerate(b['layers']):
        for z, row in enumerate(rows):
            for x, c in enumerate(row):
                if c != ' ':
                    blocks.append([x - len(row) // 2, y, z - len(rows) // 2, b['key'][c]])
for e in p.get('blocks', []):
    blocks.append(e['at'] + [e['block']])
json.dump({'name': sys.argv[1], 'blocks': blocks}, open(sys.argv[2], 'w'))
