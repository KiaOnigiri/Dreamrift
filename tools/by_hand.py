"""Things put together of boxes, every side of which is painted by hand: one texel is a sixteenth of a block, a side is painted as whoever looks at it sees it, and the light comes from above and from the left.

  t = Thing('storyteller')
  t.box((2, 5, 3), (14, 6, 13), lambda b, side: ...)     b is a Board of the size of that side, side one of n s w e u d
  t.box(..., turn=('x', -22.5, (8, 6, 11)), sides='n s u')
  t.save()                                                textures/block/<name>.png and models/block/<name>.json"""
import json, math, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
from guard_strange_tex import Board, CLEAR, ramp
from px import save, rgb

NAME = {'n': 'north', 's': 'south', 'w': 'west', 'e': 'east', 'u': 'up', 'd': 'down'}
ASSETS = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'assets', 'dreamrift')


class Thing:
    def __init__(self, name, size=64, particle=None):
        self.name, self.size, self.boxes, self.particle = name, size, [], particle

    def box(self, a, b, paint, turn=None, sides='n s w e u d', shade=True, of=''):
        """of: which part of the whole it is, for a thing that is drawn in parts."""
        self.boxes.append((a, b, paint, turn, sides.split(), shade, of)); return self

    def make(self):
        """The sheet and the elements. Sides of whole texels are laid on it from the highest to the lowest; what is not whole is painted a texel larger and seen in part."""
        parts = []
        for n, (a, b, paint, turn, sides, shade, of) in enumerate(self.boxes):
            d = [b[i] - a[i] for i in range(3)]
            for s in sides:
                w, h = {'n': (0, 1), 's': (0, 1), 'w': (2, 1), 'e': (2, 1), 'u': (0, 2), 'd': (0, 2)}[s]
                board = Board(max(1, math.ceil(d[w] - 1e-6)), max(1, math.ceil(d[h] - 1e-6))); paint(board, s)
                parts.append((n, s, board, d[w], d[h]))
        sheet, at, seen = Image.new('RGBA', (self.size, self.size), CLEAR), {}, {}
        x = y = row = 0
        for n, s, b, w, h in sorted(parts, key=lambda p: (-p[2].h, -p[2].w, p[0], p[1])):
            key = (b.w, b.h, b.img.tobytes())
            if key not in seen:
                if x + b.w > self.size:
                    x, y, row = 0, y + row, 0
                assert y + b.h <= self.size, (self.name, 'the sheet is full')
                sheet.paste(b.img, (x, y)); seen[key] = (x, y); x += b.w; row = max(row, b.h)
            at[n, s] = (*seen[key], w, h)
        k, out = 16.0 / self.size, []
        for n, (a, b, paint, turn, sides, shade, of) in enumerate(self.boxes):
            e = {'from': list(a), 'to': list(b), 'faces': {}}
            if turn:
                e['rotation'] = {'axis': turn[0], 'angle': turn[1], 'origin': list(turn[2])}
            if not shade:
                e['shade'] = False
            for s in sides:
                u, v, w, h = at[n, s]
                e['faces'][NAME[s]] = {'uv': [round(q * k, 4) for q in (u, v, u + w, v + h)], 'texture': '#p'}
                if s == 'd' and a[1] == 0 and not turn:
                    e['faces'][NAME[s]]['cullface'] = 'down'
            out.append(e)
        return sheet, out

    def save(self, parts=None):
        """parts: {name of a model: which parts are in it}; without that there is one model, and all is in it. The sheet is one for all of them."""
        from deep_prop import apart
        sheet, out = self.make(); t = 'dreamrift:block/' + self.name
        save(sheet, 'block/%s.png' % self.name)
        for name, of in (parts or {self.name: None}).items():
            mine = [e for e, b in zip(out, self.boxes) if of is None or b[6] in of]
            with open(os.path.join(ASSETS, 'models', 'block', name + '.json'), 'w') as f:
                json.dump({'parent': 'minecraft:block/block', 'textures': {'p': t, 'particle': self.particle or t}, 'elements': apart([dict(e) for e in mine])}, f, indent=1)
        return sheet
