# «Under the bed»: the models of what stands in the doll's house, and in the other places that come open later. Run from bed_data.py. The pictures: bed_doll.py; the classes: bed/block/Doll.java.
def bed_house():
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    B = f'{M}:block/'
    D = 'bed_doll_'
    F4 = ('north', 'south', 'east', 'west')
    F6 = F4 + ('up', 'down')
    TURN = {'north': 0, 'east': 90, 'south': 180, 'west': 270}

    def mod(name, obj):
        w(f'{A}/models/block/{D}{name}.json', obj)

    def states(name, variants):
        w(f'{A}/blockstates/{D}{name}.json', {'variants': {k: (v if isinstance(v, (list, dict)) else {'model': B + D + v}) for k, v in variants.items()}})

    def four(name, extra=None):
        """The four ways a thing may look; extra: {'half=lower': model, ...} for what has other properties too."""
        v = {}
        for d in TURN:
            for k, m in (extra or {'': name}).items():
                key = ','.join(sorted([f'facing={d}'] + [q for q in k.split(',') if q]))
                v[key] = {'model': B + D + m, 'y': TURN[d]}
        states(name, v)

    def T(t):
        return t if ':' in t else B + (t if t.startswith('bed_') else D + t)

    def parts(name, els, cutout=False, particle='ivory', **tx):
        used = {}
        for e in els:
            for f in e['faces'].values():
                used[f['texture'][1:]] = T(tx.get(f['texture'][1:], f['texture'][1:]))
        used['particle'] = T(particle)
        o = {'parent': 'minecraft:block/block', 'textures': used, 'elements': els}
        if cutout:
            o['render_type'] = 'minecraft:cutout'
        mod(name, o)

    def el(a, b, tex, sides=F6, uv=None, rot=None, shade=None):
        """A box; one texel is one unit on every side, counted from the upper left of its picture unless told where to begin."""
        faces = {}
        dx, dy, dz = (b[i] - a[i] for i in range(3))
        for s in sides:
            t = tex.get(s, tex.get('*')) if isinstance(tex, dict) else tex
            if t is None:
                continue
            u, v = (uv or {}).get(s, (uv or {}).get('*', (0, 0)))
            ww, hh = (dx, dz) if s in ('up', 'down') else (dx, dy) if s in ('north', 'south') else (dz, dy)
            ww, hh = min(16, ww), min(16, hh)
            u, v = min(u, max(0, 16 - ww)), min(v, max(0, 16 - hh))
            f = {'texture': '#' + t, 'uv': [u, v, min(16, u + ww), min(16, v + hh)]}
            edge = {'down': a[1] == 0, 'up': b[1] == 16, 'north': a[2] == 0, 'south': b[2] == 16, 'west': a[0] == 0, 'east': b[0] == 16}[s]
            if edge and not rot:
                f['cullface'] = s
            faces[s] = f
        o = {'from': list(a), 'to': list(b), 'faces': faces}
        if rot:
            o['rotation'] = {'origin': rot[2] if len(rot) > 2 else [(a[i] + b[i]) / 2 for i in range(3)], 'axis': rot[0], 'angle': rot[1]}
        if shade is not None:
            o['shade'] = shade
        return o

    def cross(y0, y1, tex, x=8, z=8, wide=16):
        """Two sheets across one another."""
        k = wide / 2
        return [el([x - k, y0, z], [x + k, y1, z], tex, ('north', 'south'), rot=('y', 45, [x, y0, z]), shade=False), el([x, y0, z - k], [x, y1, z + k], tex, ('east', 'west'), rot=('y', 45, [x, y0, z]), shade=False)]

    wood, gold, cherry = 'ivory', 'bed_metal_brass', 'bed_wood_cherry'

    # ---------------------------------------------------------------- walls, floors, carpets
    v = {}
    for p in ('tiles', 'stripes', 'lattice', 'damask', 'roses', 'sprigs', 'stars'):
        for part in ('low', 'mid', 'top'):
            for shell in ('true', 'false'):
                n, o = f'paper_{p}_{part}' + ('_shell' if shell == 'true' else ''), 'bed_paint_pink' if shell == 'true' else 'bed_paint_white'
                mod(n, {'parent': 'minecraft:block/cube', 'textures': {**{s: T(o) for s in F6}, 'north': T(f'paper_{p}_{part}'), 'particle': T(f'paper_{p}_mid')}})
                for d in TURN:
                    v[f'facing={d},part={part},print={p},shell={shell}'] = {'model': B + D + n, 'y': TURN[d]}
    states('paper', v)
    # (the carpets are part of the floor: so whatever stands on one stands on it, and not in a hole of it)
    floors = {p: 'floor_' + p for p in ('parquet', 'tiles', 'boards')} | {f'{c}_{i}': f'rug_{c}_{i}' for c in ('red', 'blue', 'green') for i in range(9)}
    for p, t in floors.items():
        mod('floor_' + p, {'parent': 'minecraft:block/cube', 'textures': {**{s: T('bed_paint_white') for s in F4}, 'up': T(t), 'down': T('ceiling'), 'particle': T(t)}})
    states('floor', {f'print={p}': 'floor_' + p for p in floors})
    parts('rail', [el([0, 0, 1], [16, 16, 1], 'rail', ('north', 'south')), el([0, 14, 0], [16, 15.5, 2], wood, uv={'*': (0, 3)}), el([0, 0, 0], [16, 1.5, 2], wood)], True)
    four('rail')
    parts('ladder', [el([0, 0, 15], [16, 16, 15], 'ladder', ('north', 'south'))], True, 'ladder')
    four('ladder')
    # a stair: it rises towards where it faces
    parts('step', [el([0, 0, 8], [16, 8, 16], {'up': 'step', '*': wood}, uv={'up': (0, 8)}), el([0, 0, 0], [16, 16, 8], {'up': 'step', '*': wood}), el([3, 8, 8], [13, 16, 8.05], {'south': 'step'}, ('south',), uv={'south': (3, 0)}), el([3, 0, 16], [13, 8, 16.05], {'south': 'step'}, ('south',), uv={'south': (3, 4)})])
    four('step')
    parts('knob', [el([1, 4, 14], [4, 7, 16], 'g')], particle=gold, g=gold)
    four('knob')
    # a window box: a white trough on the sill, and what grows in it
    for k in range(3):
        parts(f'flowers_{k}', [el([0, 0, 10], [16, 6, 16], 'garland', uv={'*': (0, 1), 'up': (0, 0)}), el([0.5, 5, 13], [15.5, 16, 13], 'f', ('north', 'south'), shade=False), el([0.5, 4, 11.5], [15.5, 13, 11.5], 'f', ('north', 'south'), uv={'*': (1, 1)}, shade=False)], True, f=f'flowers_{k}')
    four('flowers', {f'kind={k}': f'flowers_{k}' for k in range(3)})

    # ---------------------------------------------------------------- to sit, to eat, to lie down
    leg = lambda x, z, h, t=wood, k=2: el([x, 0, z], [x + k, h, z + k], t)
    foot = lambda x, z: el([x, 0, z], [x + 2, 2, z + 2], 'g')
    parts('chair', [leg(3, 3, 7), leg(11, 3, 7), leg(3, 11, 7), leg(11, 11, 7), el([2.5, 7, 2.5], [13.5, 8.5, 13.5], wood), el([3, 8.5, 3], [13, 10, 12], 'velvet'), el([3, 8.5, 12], [5, 19, 13.5], wood), el([11, 8.5, 12], [13, 19, 13.5], wood),
                    el([2.5, 19, 11.8], [13.5, 22, 13.7], 'garland', uv={'*': (0, 1)}), el([6, 10, 12.4], [10, 19, 13.1], 'velvet', uv={'*': (4, 4)})])
    four('chair')
    parts('stool', [leg(3, 3, 7), leg(11, 3, 7), leg(3, 11, 7), leg(11, 11, 7), el([2, 7, 2], [14, 9, 14], wood), el([2.5, 9, 2.5], [13.5, 11, 13.5], 'velvet')])
    four('stool')
    arm = [el([1, 2, 2], [15, 7, 15], 'velvet'), el([3, 7, 1.5], [13, 10, 12], 'velvet', uv={'*': (2, 3)}), el([1.5, 7, 11.5], [14.5, 21, 15.5], {'north': 'velvet_tufts', '*': 'velvet'}), el([3, 21, 12], [13, 23, 15], 'garland', uv={'*': (1, 1)}),
           foot(1, 2), foot(13, 2), foot(1, 13), foot(13, 13)]
    parts('armchair', arm + [el([-0.5, 5, 2], [3, 13, 13], 'velvet'), el([13, 5, 2], [16.5, 13, 13], 'velvet'), el([-0.7, 12, 1.5], [3.2, 13.6, 6], wood), el([12.8, 12, 1.5], [16.7, 13.6, 6], wood)], particle='velvet', g=gold)
    four('armchair')
    half = lambda left: [el([0, 2, 2], [16, 7, 15], 'velvet'), el([0, 7, 1.5], [16, 10, 12], 'velvet', uv={'*': (0, 3)}), el([0, 7, 11.5], [16, 19, 15.5], {'north': 'velvet_tufts', '*': 'velvet'}), el([0, 19, 12], [16, 20.5, 15], 'garland', uv={'*': (0, 1)}),
                         *([el([13, 5, 2], [16.5, 13, 13], 'velvet'), el([12.8, 12, 1.5], [16.7, 13.6, 6], wood), foot(13, 2), foot(13, 13)] if left else [el([-0.5, 5, 2], [3, 13, 13], 'velvet'), el([-0.7, 12, 1.5], [3.2, 13.6, 6], wood), foot(1, 2), foot(1, 13)])]
    # (looking north, what is on one's left is the west side)
    parts('sofa_left', half(False), particle='velvet', g=gold); parts('sofa_right', half(True), particle='velvet', g=gold)
    four('sofa', {'side=left': 'sofa_left', 'side=right': 'sofa_right'})
    v = {}
    for i in range(16):
        n, e, s_, w_ = (bool(i & k) for k in (1, 2, 4, 8))
        x0, x1, z0, z1 = 0 if w_ else 2, 16 if e else 14, 0 if n else 2, 16 if s_ else 14
        base = []
        for a, b, x, z in ((n, w_, 1, 1), (n, e, 12, 1), (s_, w_, 1, 12), (s_, e, 12, 12)):
            if not a and not b:
                base += [el([x, 0, z], [x + 3, 14, z + 3], wood), el([x - 0.4, 10, z - 0.4], [x + 3.4, 11, z + 3.4], 'g')]
        if not n: base.append(el([x0, 11.5, 2], [x1, 14, 3], wood))
        if not s_: base.append(el([x0, 11.5, 13], [x1, 14, 14], wood))
        if not w_: base.append(el([2, 11.5, z0], [3, 14, z1], wood))
        if not e: base.append(el([13, 11.5, z0], [14, 14, z1], wood))
        plain = base + [el([0, 14, 0], [16, 16, 16], {**{s: 'garland' for s in F4}, 'up': wood, 'down': wood}, uv={'*': (0, 0)})]
        dressed = base + [el([0, 14, 0], [16, 16, 16], 'linen')]
        for on, side, a, b in ((n, 'north', [0, 7, -0.15], [16, 16, -0.15]), (s_, 'south', [0, 7, 16.15], [16, 16, 16.15]), (w_, 'west', [-0.15, 7, 0], [-0.15, 16, 16]), (e, 'east', [16.15, 7, 0], [16.15, 16, 16])):
            if not on:
                dressed.append(el(a, b, 'lace', ('north', 'south') if side in ('north', 'south') else ('east', 'west')))
        for c, els in (('false', plain), ('true', dressed)):
            parts(f'table_{i}' + ('_cloth' if c == 'true' else ''), els, c == 'true', g=gold)
            v[f'cloth={c},east={str(e).lower()},north={str(n).lower()},south={str(s_).lower()},west={str(w_).lower()}'] = f'table_{i}' + ('_cloth' if c == 'true' else '')
    states('table', v)
    parts('stand', [el([6, 0, 6], [10, 1.5, 10], 'g'), el([3, 0, 7], [13, 1, 9], wood), el([7, 0, 3], [9, 1, 13], wood), el([7, 1.5, 7], [9, 14, 9], wood), el([1, 14, 3], [15, 16, 13], 'garland', uv={'up': (1, 8), 'down': (1, 8)}), el([3, 14.02, 1], [13, 15.98, 15], 'garland', uv={'up': (3, 8), 'down': (3, 8)})], g=gold)
    four('stand')
    # a bed of three pieces and two halves; its head is where one's own would be
    for side, x0, x1 in (('left', 1, 16), ('right', 0, 15)):
        ex = 1 if side == 'left' else 15
        rail_ = [el([0.4 if side == 'left' else 14.6, 4, 0], [1.4 if side == 'left' else 15.6, 9, 16], 'garland', uv={'*': (0, 1)})]
        parts('bed_mid_' + side, [el([x0, 4, 0], [x1, 8, 16], 'linen'), el([x0, 8, 0], [x1, 11, 16], 'quilt'), *rail_])
        parts('bed_foot_' + side, [el([x0, 4, 2], [x1, 8, 16], 'linen'), el([x0, 8, 2], [x1, 11, 16], 'quilt'), *rail_, el([0 if side == 'right' else 0.4, 2, 0.5], [16 if side == 'left' else 15.6, 15, 2.5], {'north': 'garland', 'south': 'garland', '*': wood}, uv={'*': (0, 0)}), el([ex - 1, 0, 0.5], [ex + 1, 3, 2.5], 'g')], g=gold)
        parts('bed_head_' + side, [el([x0, 4, 0], [x1, 8, 14], 'linen'), el([x0, 8, 0], [x1, 10.5, 14], 'linen'), el([x0, 8, 0], [x1, 11, 4], 'quilt'), el([x0 + (1.5 if side == 'left' else 0.5), 10.4, 6], [x1 - (0.5 if side == 'left' else 1.5), 13, 13], 'linen', uv={'*': (1, 5)}), *rail_,
                                    el([0 if side == 'right' else 0.4, 2, 13.5], [16 if side == 'left' else 15.6, 20, 15.5], {'north': 'garland', 'south': 'garland', '*': wood}, uv={'*': (0, 0)}), el([ex - 1, 0, 13.5], [ex + 1, 3, 15.5], 'g')], g=gold)
    four('bed', {f'part={p},side={s}': f'bed_{p}_{s}' for p in ('foot', 'mid', 'head') for s in ('left', 'right')})
    parts('post', [el([6.5, 0, 6.5], [9.5, 16, 9.5], wood), el([6, 3, 6], [10, 4, 10], 'g'), el([6, 11, 6], [10, 12, 10], 'g')], g=gold)
    states('post', {'': 'post'})
    parts('cradle', [el([1, 0, 1], [3, 2, 15], cherry), el([13, 0, 1], [15, 2, 15], cherry), el([2, 2, 2], [14, 4, 14], wood), el([1.5, 3, 2], [3, 10, 14], 'garland', uv={'*': (0, 0)}), el([13, 3, 2], [14.5, 10, 14], 'garland', uv={'*': (0, 0)}), el([2, 3, 1], [14, 8, 2.5], 'garland'), el([2, 3, 13], [14, 17, 14.5], 'garland'),
                     el([3, 4, 2.5], [13, 8, 13], 'linen'), el([3, 8, 2.5], [13, 9.5, 9], 'quilt'), el([4, 8, 10], [12, 10, 13], 'linen'), el([2, 15, 7], [14, 16.5, 13.5], 'linen'), el([1.9, 9, 12.4], [3.2, 16, 14], 'linen'), el([12.8, 9, 12.4], [14.1, 16, 14], 'linen')])
    four('cradle')

    # ---------------------------------------------------------------- cupboards, the kitchen, the bath
    box = lambda front, top=wood, h=14: [el([0, 1, 2], [16, h, 16], {'north': front, '*': wood}, uv={'north': (0, 1)}), el([0.5, 0, 3], [15.5, 1, 15.5], 'ivory_dark'), el([0, h, 1], [16, h + 2, 16], {'up': top, 'down': wood, '*': 'garland'})]
    parts('counter', box('door', 'marble'), g=gold)
    four('counter')
    parts('sink', box('door', 'basin') + [el([7, 16, 12.5], [9, 21, 14.5], 'g'), el([7.3, 19.5, 8], [8.7, 21, 12.5], 'g'), el([7.3, 18, 8], [8.7, 19.5, 9.4], 'g'), el([4.6, 16, 12.8], [6, 18.5, 14.2], 'g'), el([10, 16, 12.8], [11.4, 18.5, 14.2], 'g')], g=gold)
    four('sink')
    for lit in ('', '_lit'):
        parts('stove' + lit, [el([1, 2, 2], [15, 14, 16], {'north': 'f', '*': 'tin_black'}, uv={'north': (1, 2)}), el([0.5, 14, 1.5], [15.5, 16, 16], {'up': 'stove_top', '*': 'tin_black'}), el([2, 0, 3], [4, 2, 5], 'g'), el([12, 0, 3], [14, 2, 5], 'g'), el([2, 0, 13], [4, 2, 15], 'g'), el([12, 0, 13], [14, 2, 15], 'g'),
                               el([1, 11.5, 0.8], [15, 12.3, 1.6], 'g'), el([2, 11.5, 1.6], [2.8, 12.3, 2], 'g'), el([13.2, 11.5, 1.6], [14, 12.3, 2], 'g')], particle='tin_black', f='stove' + lit, g=gold)
    four('stove', {'lit=false': 'stove', 'lit=true': 'stove_lit'})
    parts('dresser_low', [el([0, 1, 2], [16, 14, 16], {'north': 'drawers', '*': wood}, uv={'north': (0, 1)}), el([0.5, 0, 3], [15.5, 1, 15.5], 'ivory_dark'), el([0, 14, 1], [16, 16, 16], {'up': wood, 'down': wood, '*': 'garland'})])
    plates = lambda y: [el([1, y, 13.4], [11, y + 10, 13.4], 'plate', ('north',), uv={'*': (0, 0)}, rot=('x', -8 if False else 0, [8, y, 14]))]
    disc = lambda x, y, u, vv, s, z=13.6: el([x, y, z], [x + s, y + s, z], 'plate', ('north', 'south'), uv={'*': (u, vv)})
    cup = lambda x, y, z: [el([x, y, z], [x + 3, y + 3, z + 3], 'china', uv={'*': (4, 0)}), el([x + 3, y + 0.8, z + 1], [x + 4, y + 2.4, z + 2], 'china', uv={'*': (4, 1)})]
    parts('dresser_high', [el([0, 0, 14.5], [16, 16, 16], wood), el([0, 0, 9], [1.5, 16, 14.5], wood), el([14.5, 0, 9], [16, 16, 14.5], wood), el([1.5, 7, 9.5], [14.5, 8.2, 14.5], wood), el([-0.4, 14.5, 8], [16.4, 17, 16.2], 'garland', uv={'*': (0, 0)}),
                             disc(2, 8.2, 11, 0, 5), disc(8.5, 8.2, 2, 10, 5), disc(3, 0.2, 2, 10, 5), *cup(9.5, 0, 10.5), *cup(5.4, 8.2, 10)], True)
    four('dresser', {'half=lower': 'dresser_low', 'half=upper': 'dresser_high'})
    tub_side = {'*': 'tub', 'down': 'tub'}
    for end, z0, z1 in (('foot', 1.5, 16), ('head', 0, 14.5)):
        e = [el([1, 3, z0], [3, 13, z1], tub_side), el([13, 3, z0], [15, 13, z1], tub_side), el([3, 3, z0], [13, 5, z1], tub_side), el([0.4, 13, z0 - (1 if end == 'foot' else 0)], [3.4, 14.4, z1 + (0 if end == 'foot' else 1)], tub_side), el([12.6, 13, z0 - (1 if end == 'foot' else 0)], [15.6, 14.4, z1 + (0 if end == 'foot' else 1)], tub_side),
             el([3, 9.8, z0], [13, 10, z1], {'up': 'w'}, ('up',))]
        if end == 'foot':
            e += [el([3, 3, 1.5], [13, 13, 3.5], tub_side), el([3.4, 13, 0.5], [12.6, 14.4, 3.5], tub_side), el([7.2, 14.4, 1], [8.8, 18, 2.6], 'g'), el([7.2, 16.4, 2.6], [8.8, 18, 6], 'g'), el([1, 0, 3], [3, 3, 5], 'g'), el([13, 0, 3], [15, 3, 5], 'g')]
        else:
            e += [el([3, 3, 12.5], [13, 15, 14.5], tub_side), el([3.4, 15, 12.5], [12.6, 16.4, 15.5], tub_side), el([1, 0, 11], [3, 3, 13], 'g'), el([13, 0, 11], [15, 3, 13], 'g')]
        parts('tub_' + end, e, particle='tub', g=gold, w='mirror')
    four('tub', {'part=foot': 'tub_foot', 'part=head': 'tub_head'})
    parts('vanity_low', [leg(1, 3, 9), leg(13, 3, 9), leg(1, 13, 9), leg(13, 13, 9), el([0.5, 9, 2.5], [15.5, 14, 15.5], {'north': 'drawers', '*': wood}, uv={'north': (0, 1)}), el([0, 14, 2], [16, 16, 16], {'up': 'marble', 'down': wood, '*': 'garland'})])
    parts('vanity_high', [el([3, 1.5, 13.5], [13, 14.5, 14], {'north': 'mirror', '*': 'g'}, uv={'north': (3, 1)}), el([2, 0.5, 13.2], [3, 14.5, 14.6], 'g'), el([13, 0.5, 13.2], [14, 14.5, 14.6], 'g'), el([2, 14.5, 13.2], [14, 15.5, 14.6], 'g'), el([2, 0.5, 13.2], [14, 1.5, 14.6], 'g'), el([1, 0, 12.6], [15, 0.5, 15.4], wood),
                            el([1, 0, 6], [3.5, 3, 8.5], 'jars', uv={'*': (0, 0)}), el([12, 0, 7], [14, 4, 9], 'jars', uv={'*': (8, 0)}), el([1.6, 3, 6.6], [2.9, 4.4, 7.9], 'g')], g=gold)
    four('vanity', {'half=lower': 'vanity_low', 'half=upper': 'vanity_high'})
    parts('press_low', [el([0, 2, 3], [16, 16, 16], {'north': 'door', '*': wood}, uv={'north': (0, 2)}), el([0.3, 0, 3.3], [15.7, 2, 15.7], 'ivory_dark')])
    parts('press_high', [el([0, 0, 3], [16, 13, 16], {'north': 'door', '*': wood}, uv={'north': (0, 0)}), el([-0.4, 13, 2.4], [16.4, 16, 16.2], 'garland', uv={'*': (0, 0)}), el([4, 16, 3], [12, 18, 5], 'garland', uv={'*': (4, 1)})])
    four('press', {'half=lower': 'press_low', 'half=upper': 'press_high'})
    parts('bookcase', [el([0, 0, 3], [16, 16, 16], {'north': 'books', '*': cherry})], particle=cherry)
    four('bookcase')
    parts('trunk', [el([1, 0, 2], [15, 7, 14], {'up': None, '*': 'trunk'}, uv={'*': (1, 5)}), el([0.6, 7, 1.6], [15.4, 11, 14.4], 'trunk', uv={'*': (0, 0)}), el([1.4, 11, 3], [14.6, 12.4, 13], 'trunk', uv={'*': (1, 0)})], particle='trunk')
    four('trunk')
    parts('hatbox', [el([2, 0, 4], [14, 8, 12], 'hatbox', uv={'*': (2, 5)}), el([4, 0.02, 2], [12, 7.98, 14], 'hatbox', uv={'*': (4, 5)}), el([1.5, 8, 3.5], [14.5, 11, 12.5], 'hatbox', uv={'*': (0, 0), 'up': (0, 5)}), el([3.5, 8.02, 1.5], [12.5, 11.02, 14.5], 'hatbox', uv={'*': (0, 0), 'up': (2, 5)}), el([6, 11, 7], [10, 12.4, 9], 'bed_cloth_pink'), el([7, 11, 6], [9, 12.2, 10], 'bed_cloth_pink')], particle='hatbox')
    four('hatbox')
    parts('rolls', [el([0, 0, 4], [16, 16, 16], {'north': 'rolls', '*': cherry}), el([0, 0, 3], [1, 16, 4], cherry), el([15, 0, 3], [16, 16, 4], cherry)], particle=cherry)
    four('rolls')
    shelf = [el([0, 6, 9], [16, 7.5, 16], wood), el([1.5, 3, 13], [3, 6, 16], 'g'), el([13, 3, 13], [14.5, 6, 16], 'g')]
    jar = lambda x, i, h=5: [el([x, 7.5, 11], [x + 3, 7.5 + h, 14], 'jars', uv={'*': (i * 4, 1), 'up': (i * 4, 0)}), el([x + 0.5, 7.5 + h, 11.5], [x + 2.5, 8.6 + h, 13.5], 'jars', uv={'*': (i * 4, 0)})]
    parts('shelf_jars', shelf + jar(1, 0) + jar(4.7, 2, 6) + jar(8.4, 1) + jar(12, 3, 4), g=gold)
    parts('shelf_plates', shelf + [disc(0.5, 7.5, 0, 0, 10, 15.4), disc(10, 7.5, 11, 0, 5, 15)] + cup(10.6, 7.5, 10.4) + cup(5.4, 7.5, 9.6), True, g=gold)
    spool = lambda x, i, vv=0: [el([x, 7.5, 11], [x + 3, 8.3, 14], wood), el([x + 0.4, 8.3, 11.4], [x + 2.6, 12, 13.6], 'spools', uv={'*': (i * 4, 1 + vv)}), el([x, 12, 11], [x + 3, 12.8, 14], wood)]
    parts('shelf_spools', shelf + spool(0.8, 0) + spool(4.6, 1) + spool(8.4, 2) + spool(12.2, 3) + [el([2.4, 12.8, 11], [5.4, 13.6, 14], wood), el([2.8, 13.6, 11.4], [5, 17.3, 13.6], 'spools', uv={'*': (4, 9)}), el([2.4, 17.3, 11], [5.4, 18.1, 14], wood), el([10.2, 12.8, 11], [13.2, 13.6, 14], wood), el([10.6, 13.6, 11.4], [12.8, 17.3, 13.6], 'spools', uv={'*': (12, 9)}), el([10.2, 17.3, 11], [13.2, 18.1, 14], wood)], g=gold)
    four('shelf', {f'kind={k}': 'shelf_' + k for k in ('jars', 'plates', 'spools')})
    for k in range(4):
        parts(f'picture_{k}', [el([0, 0, 15], [16, 16, 16], {'north': f'picture_{k}', '*': 'g'})], particle=gold, g=gold)
    four('picture', {f'kind={k}': f'picture_{k}' for k in range(4)})
    parts('buttons', [el([0.5, 0.5, 15.4], [15.5, 15.5, 16], {'north': 'buttons', '*': 'bed_card'})], particle='bed_card')
    four('buttons')

    # ---------------------------------------------------------------- what stands on a table
    parts('plates', [el([1, 0, 1], [11, 1, 11], {'up': 'plate', '*': None}, ('up',)), el([2, 0, 2], [10, 0.9, 10], 'china', F4, uv={'*': (0, 0)}), el([10, 0, 10], [15, 0.8, 15], {'up': 'plate'}, ('up',), uv={'up': (2, 10)}), *cup(11, 0.8, 11), el([12.4, 0, 2], [13.2, 0.4, 9], 'bed_metal_steel'), el([14, 0, 2], [14.8, 0.4, 9], 'bed_metal_steel')], True, 'china')
    four('plates')
    parts('teaset', [el([5, 0, 5], [11, 6, 11], 'china', uv={'*': (0, 0), 'up': (0, 1)}), el([4, 1, 6], [12, 5, 10], 'china', uv={'*': (0, 2)}), el([6.5, 6, 6.5], [9.5, 7, 9.5], 'china', uv={'*': (0, 0)}), el([7.4, 7, 7.4], [8.6, 8, 8.6], 'g'), el([12, 2.6, 7.3], [15, 4, 8.7], 'china', uv={'*': (0, 1)}), el([14, 4, 7.3], [15, 6, 8.7], 'china', uv={'*': (0, 1)}), el([2, 1.6, 7.4], [4, 2.6, 8.6], 'china', uv={'*': (0, 1)}), el([2, 2.6, 7.4], [3, 4.8, 8.6], 'china', uv={'*': (0, 1)}), el([2, 4.4, 7.4], [4, 5.4, 8.6], 'china', uv={'*': (0, 1)}),
                     *cup(1, 0, 1), *cup(11, 0, 2), *cup(2, 0, 12)], particle='china', g=gold)
    four('teaset')
    parts('cake', [el([1, 0, 1], [15, 1, 15], 'china', uv={'*': (0, 0), 'up': (0, 1)}), el([6.5, 0, 6.5], [9.5, 0.1, 9.5], 'china'), el([3, 1, 3], [13, 8, 13], 'cake', uv={**{s: (0, 8) for s in F4}, 'up': (0, 0)}), el([5, 8, 5], [11, 12, 11], 'cake', uv={**{s: (2, 8) for s in F4}, 'up': (0, 0)}), el([7.2, 12, 7.2], [8.8, 13.6, 8.8], 'bed_rubber_red')], particle='cake')
    four('cake')
    parts('roast', [el([0, 0, 2], [16, 1, 14], 'china', uv={'*': (0, 0), 'up': (0, 1)}), el([4, 1, 4], [12, 7, 12], 'roast'), el([3, 2, 5], [13, 6, 11], 'roast', uv={'*': (2, 4)}), el([5, 7, 5], [11, 8, 11], 'roast', uv={'*': (4, 0)}), el([1.5, 2, 4.5], [4, 4.6, 7], 'roast', uv={'*': (6, 6)}, rot=('y', 22.5)), el([0.4, 2.8, 5.2], [2, 3.8, 6.2], 'linen', rot=('y', 22.5, [2.75, 3.3, 5.75])), el([12, 2, 4.5], [14.5, 4.6, 7], 'roast', uv={'*': (2, 6)}, rot=('y', -22.5)),
                    el([14, 2.8, 5.2], [15.6, 3.8, 6.2], 'linen', rot=('y', -22.5, [13.25, 3.3, 5.75])), el([2, 1, 11], [4, 2.6, 13], 'bed_plush_green'), el([12, 1, 11], [14, 2.6, 13], 'bed_plush_green'), el([6, 1, 12], [8, 3, 14], 'bed_rubber_red'), el([9, 1, 12], [11, 3, 14], 'bed_rubber_orange')], particle='roast')
    four('roast')
    parts('plant', [el([5, 0, 5], [11, 5, 11], 'china', uv={'*': (0, 0)}), el([4.5, 5, 4.5], [11.5, 6.5, 11.5], 'china', uv={'*': (0, 0), 'up': (2, 2)}), *cross(6, 20, 'plant', wide=14)], True, 'china')
    four('plant')
    stick = lambda x, z, h, t: [el([x, 1, z], [x + 1, h, z + 1], 'g'), el([x - 0.7, h, z - 0.7], [x + 1.7, h + 0.7, z + 1.7], 'g'), el([x - 0.3, h + 0.7, z - 0.3], [x + 1.3, h + 5, z + 1.3], t, uv={'*': (0, 9)}),
                                el([x - 0.5, h + 4.6, z + 0.5], [x + 1.5, h + 10.6, z + 0.5], t, ('north', 'south'), uv={'*': (8, 0)}, shade=False), el([x + 0.5, h + 4.6, z - 0.5], [x + 0.5, h + 10.6, z + 1.5], t, ('east', 'west'), uv={'*': (8, 0)}, shade=False)]
    for lit in ('', '_lit'):
        t = 'candle' + lit
        parts('candles' + lit, [el([5, 0, 6], [11, 1, 10], 'g'), *stick(7.5, 7.5, 7, t), el([3, 4, 7.5], [13, 5, 8.5], 'g'), *[el([x, 5, 7.5], [x + 1, 6, 8.5], 'g') for x in (3, 12)], *stick(3, 7.5, 5.4, t)[1:], *stick(12, 7.5, 5.4, t)[1:]], True, gold, g=gold)
        # a candle on the wall, a mirror of brass behind it
        parts('sconce' + lit, [el([5, 3, 15], [11, 13, 16], 'g'), el([7.3, 4, 11], [8.7, 5.2, 15], 'g'), *stick(7.5, 11, 5.2, t)[1:]], True, gold, g=gold)
        shade_ = 'glass_shade' + lit
        parts('lamp' + lit, [el([7.4, 12, 7.4], [8.6, 16, 8.6], 'g'), el([6, 15, 6], [10, 16, 10], 'g'), el([5, 10, 5], [11, 12, 11], shade_, uv={'*': (0, 0)}), el([3, 5, 3], [13, 10, 13], shade_, uv={'*': (0, 1)}), el([2.4, 4, 2.4], [13.6, 5, 13.6], 'g'), el([6.6, 2, 6.6], [9.4, 5, 9.4], shade_, uv={'*': (4, 8)})], particle=gold, g=gold)
    four('candles', {'lit=false': 'candles', 'lit=true': 'candles_lit'})
    four('sconce', {'lit=false': 'sconce', 'lit=true': 'sconce_lit'})
    states('lamp', {'lit=false': 'lamp', 'lit=true': 'lamp_lit'})
    for lit in ('', '_lit'):
        parts('hearth' + lit, [el([0, 0, 5], [16, 16, 16], {'north': 'f', '*': 'bed_paint_white'}), el([0, 0, 0], [16, 1, 5], 'marble'), el([0, 14, 0], [16, 16, 5], 'garland')], particle='marble', f='hearth' + lit)
    four('hearth', {'lit=false': 'hearth', 'lit=true': 'hearth_lit'})

    # ---------------------------------------------------------------- the clock, the rack, the piano, the sewing room, the nursery
    parts('clock_low', [el([2, 0, 5], [14, 3, 15.5], cherry), el([3, 3, 6], [13, 16, 15], {'north': 'pendulum', '*': cherry}, uv={'north': (3, 0)})], particle=cherry)
    parts('clock_high', [el([2.4, 0, 5.4], [13.6, 12, 15.4], {'north': 'dial', '*': cherry}, uv={'north': (2.4, 2)}), el([1.6, 12, 4.6], [14.4, 14, 16], cherry), el([5, 14, 6], [11, 16, 14], cherry), el([7, 16, 8], [9, 19, 10], 'g'), el([2, 14, 5.4], [3.6, 16.4, 7], 'g'), el([12.4, 14, 5.4], [14, 16.4, 7], 'g')], particle=cherry, g=gold)
    four('clock', {'half=lower': 'clock_low', 'half=upper': 'clock_high'})
    parts('rack_low', [el([7, 1, 7], [9, 16, 9], cherry), el([3, 0, 7], [13, 1.4, 9], cherry), el([7, 0, 3], [9, 1.4, 13], cherry), el([10, 1, 4], [12, 13, 6], 'umbrella', rot=('z', -8 if False else 0)), el([10.6, 13, 4.6], [11.4, 16, 5.4], cherry)], particle=cherry)
    parts('rack_high', [el([7, 0, 7], [9, 13, 9], cherry), el([3, 9, 7.4], [13, 10, 8.6], cherry), el([7.4, 9, 3], [8.6, 10, 13], cherry), el([3, 10, 7.4], [4, 12, 8.6], cherry), el([12, 10, 7.4], [13, 12, 8.6], cherry), el([6.6, 13, 6.6], [9.4, 15, 9.4], 'g'),
                         el([0, 10.6, 4.6], [7, 11.6, 11.4], 'velvet'), el([1.4, 11.6, 6], [5.6, 14.6, 10], 'velvet'), el([1.3, 11.6, 5.9], [5.7, 12.6, 10.1], 'g'), el([9.6, -6, 7], [12.6, 9.5, 9], 'bed_cloth_brown'), el([9, -7, 6.6], [13.2, 2, 9.4], 'bed_cloth_brown')], particle=cherry, g=gold)
    four('rack', {'half=lower': 'rack_low', 'half=upper': 'rack_high'})
    pn = lambda left: [el([0, 0, 7], [16, 16, 16], cherry), el([0, 7, 1], [16, 9, 7], {'up': 'k', '*': cherry}, uv={'up': (0, 9)}), el([0, 9, 6.4], [16, 16, 7], {'north': 'k', '*': cherry}, uv={'north': (0, 0)}), el([0, 16, 7.6], [16, 21, 16], {'north': 'garland', '*': cherry}, uv={'north': (0, 1)}), el([0, 21, 6.4], [16, 22.4, 16], cherry), el([14.6 if left else 0, 0, 1.4], [16 if left else 1.4, 10, 7], cherry), el([14 if left else 0, 9, 1], [16 if left else 2, 10.2, 7], cherry)]
    parts('piano_left', pn(False), particle=cherry, k='keys'); parts('piano_right', pn(True), particle=cherry, k='keys')
    four('piano', {'side=left': 'piano_left', 'side=right': 'piano_right'})
    parts('sewing', [el([0, 12, 2], [16, 14, 15], cherry), el([1, 0, 4], [2.4, 12, 5.4], 'tin_black'), el([1, 0, 11.6], [2.4, 12, 13], 'tin_black'), el([13.6, 0, 4], [15, 12, 5.4], 'tin_black'), el([13.6, 0, 11.6], [15, 12, 13], 'tin_black'), el([1, 0.6, 3], [2.4, 2, 14], 'tin_black'), el([13.6, 0.6, 3], [15, 2, 14], 'tin_black'), el([2.4, 1, 6], [13.6, 1.8, 11], 'sew', uv={'up': (2, 9)}), el([12.4, 3, 5.6], [13.4, 10, 11.6], 'g', uv={'*': (3, 3)}),
                     el([2, 14, 6], [14, 15, 11], 'tin_black'), el([10, 15, 7], [13, 21, 10], 'sew', uv={'*': (1, 1)}), el([3, 19, 7], [10, 22, 10], 'sew', uv={'*': (1, 1)}), el([3, 16.4, 7.4], [5, 19, 9.6], 'sew'), el([3.7, 15, 8.2], [4.3, 16.4, 8.8], 'bed_metal_steel'), el([13, 16.6, 6.4], [14.4, 21.4, 10.6], 'g'), el([7, 22, 8], [8.4, 24.6, 9.4], 'spools'), el([2, 15, 3], [8, 15.4, 13], 'bed_cloth_pink')], particle=cherry, g=gold)
    four('sewing')
    parts('cutting', [el([-2, 0, 1], [14, 0.6, 14], 'bed_cloth_light_blue'), el([3, 0.6, 3], [12, 1.1, 11], 'bed_cloth_yellow'), el([10, 0.9, 5], [11, 1.5, 13], 'bed_metal_steel', rot=('y', 22.5)), el([10.6, 1, 5], [11.6, 1.6, 13], 'bed_metal_steel', rot=('y', -22.5)), el([12.6, 0.9, 11.4], [15, 1.7, 13.4], 'bed_rubber_red'), el([8, 0.9, 12.4], [10.2, 1.7, 14.4], 'bed_rubber_red')], particle='bed_cloth_light_blue')
    four('cutting')
    head = lambda x, z, c, h=7: [el([x, 5, z], [x + 0.4, h, z + 0.4], 'bed_metal_steel'), el([x - 0.4, h, z - 0.4], [x + 0.8, h + 1.2, z + 0.8], c)]
    parts('pins', [el([4, 0, 5], [12, 5, 11], 'bed_rubber_red', uv={'*': (4, 5)}), el([5, 0.02, 4], [11, 5.02, 12], 'bed_rubber_red', uv={'*': (5, 5)}), el([6, 5, 7.4], [10, 5.6, 8.6], 'bed_cloth_green'), el([7.4, 5, 6], [8.6, 5.5, 10], 'bed_cloth_green'), *head(5, 6, 'bed_rubber_blue'), *head(10, 5.4, 'bed_rubber_white', 8), *head(10.4, 9.6, 'bed_rubber_yellow'), *head(6, 10, 'bed_rubber_lime', 8)], particle='bed_rubber_red')
    four('pins')
    parts('form_low', [el([3, 0, 7], [13, 1.4, 9], cherry), el([7, 0, 3], [9, 1.4, 13], cherry), el([7.2, 1.4, 7.2], [8.8, 11, 8.8], cherry), el([4, 11, 5], [12, 16, 11], 'form', uv={'*': (2, 6)}), el([3, 12.5, 5.6], [13, 16, 10.4], 'form', uv={'*': (1, 6)})], particle='form')
    parts('form_high', [el([4.6, 0, 5.6], [11.4, 4, 10.4], 'form', uv={'*': (2, 2)}), el([3.6, 4, 4.8], [12.4, 10, 10.8], 'form', uv={'*': (2, 0)}), el([4.4, 5, 3.8], [11.6, 8.6, 5], 'form', uv={'*': (4, 0)}), el([3, 9, 5.4], [13, 11.4, 10.2], 'form', uv={'*': (2, 0)}), el([6.4, 11.4, 6.4], [9.6, 14, 9.6], 'form', uv={'*': (4, 0)}), el([6, 14, 6], [10, 15, 10], cherry), el([7.2, 15, 7.2], [8.8, 16.6, 8.8], 'g'),
                         el([3.5, 2.6, 5.4], [12.5, 3.8, 10.9], 'bed_tape_wound', uv={'*': (0, 1)}), el([2.8, 10.9, 4.6], [5.4, 11.8, 11], 'bed_cloth_pink'), el([10.6, 10.9, 4.6], [13.2, 11.8, 11], 'bed_cloth_pink')], particle='form', g=gold)
    four('form', {'half=lower': 'form_low', 'half=upper': 'form_high'})
    parts('mirror_low', [el([1, 0, 4], [3, 1.6, 13], wood), el([13, 0, 4], [15, 1.6, 13], wood), el([1.4, 1.6, 7.6], [2.8, 16, 9], wood), el([13.2, 1.6, 7.6], [14.6, 16, 9], wood), el([4, 4, 7.6], [12, 16, 8.6], {'north': 'mirror', '*': wood}, uv={'north': (4, 2)}), el([3, 3, 7.3], [4, 16, 9], 'g'), el([12, 3, 7.3], [13, 16, 9], 'g'), el([3, 3, 7.3], [13, 4, 9], 'g')], g=gold)
    parts('mirror_high', [el([1.4, 0, 7.6], [2.8, 6, 9], wood), el([13.2, 0, 7.6], [14.6, 6, 9], wood), el([4, 0, 7.6], [12, 12, 8.6], {'north': 'mirror', '*': wood}, uv={'north': (4, 0)}), el([3, 0, 7.3], [4, 12, 9], 'g'), el([12, 0, 7.3], [13, 12, 9], 'g'), el([3, 12, 7.3], [13, 13, 9], 'g'), el([5, 13, 7.4], [11, 15, 8.8], 'garland', uv={'*': (0, 1)}), el([1.2, 5, 7.4], [3.2, 7, 9.2], 'g'), el([12.8, 5, 7.4], [14.8, 7, 9.2], 'g')], g=gold)
    four('mirror', {'half=lower': 'mirror_low', 'half=upper': 'mirror_high'})
    for lit in ('', '_lit'):
        pink = 'bed_paint_pink'
        parts('tiny' + lit, [el([1, 0, 4], [15, 1, 15], 'bed_plush_lime'), el([2, 1, 6], [14, 10, 14], {'north': 'f', '*': pink}, uv={'north': (2, 0)}), el([1, 10, 5], [15, 11.4, 15], 'bed_paint_purple'), el([3, 11.4, 5.4], [13, 13, 14.6], 'bed_paint_purple'), el([5, 13, 5.6], [11, 14.6, 14.4], 'bed_paint_purple'), el([7, 14.6, 6], [9, 15.6, 14], 'bed_paint_purple'), el([11, 12, 9], [12.6, 16, 10.6], 'bed_paint_red')], particle=pink, f='tiny' + lit)
    four('tiny', {'lit=false': 'tiny', 'lit=true': 'tiny_lit'})
    parts('blocks', [el([1, 0, 3], [9, 8, 11], 'toy_blocks', uv={'north': (0, 0), 'south': (8, 0), 'east': (0, 8), 'west': (8, 8), 'up': (0, 0)}, rot=('y', 22.5)), el([9, 0, 8], [15, 6, 14], 'toy_blocks', uv={'*': (8, 0), 'up': (8, 8)}, rot=('y', -22.5)), el([3, 8, 4], [9, 14, 10], 'toy_blocks', uv={'*': (0, 8), 'up': (8, 0)})], particle='toy_blocks')
    four('blocks')
    parts('glass', [el([5, 0, 6], [11, 1, 10], 'g'), el([7.4, 1, 7.4], [8.6, 7, 8.6], 'g'), el([4, 7, 7.4], [12, 8, 8.6], 'g'), el([4, 14, 7.4], [12, 15, 8.6], 'g'), el([4, 8, 7.4], [5, 14, 8.6], 'g'), el([11, 8, 7.4], [12, 14, 8.6], 'g'), el([5, 8, 8], [11, 14, 8], 'bed_pane', ('north', 'south')), el([1, 0, 11], [3, 0.8, 13], 'bed_rubber_blue'), el([12.4, 0, 3], [14.4, 0.8, 5], 'bed_rubber_yellow'), el([12, 0, 11], [14, 0.8, 13], 'bed_rubber_red')], True, gold, g=gold)
    four('glass')


bed_house()


def bed_later():
    """What is held in the later nights, and the blocks of them that are not furniture. The pictures: bed_tex4.py."""
    B, I = f'{M}:block/', f'{M}:item/'
    TURN = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    HAND, FLAT = 'minecraft:item/handheld', 'minecraft:item/generated'

    def flat(name, parent=FLAT, tex=None, **more):
        w(f'{A}/models/item/bed_{name}.json', {'parent': parent, 'textures': {'layer0': f'{I}bed_{tex or name}'}, **more})
    for n in ('vial', *('wear_' + k for k in 'hat scarf robe jumper shirt belt trousers'.split())):
        flat(n)
    for n in 'black_button cup cocoa scrap fur silk hook seed lavender badge_4 badge_5 badge_6 badge_7'.split():
        flat(n)
    for n in ('needle', 'rapier'):
        flat(n, HAND)
    flat('slippers')
    flat('grapple', HAND, overrides=[{'predicate': {f'{M}:out': 1}, 'model': I + 'bed_grapple_out'}])
    flat('grapple_out', HAND)
    # a handkerchief: folded in the hand; and open, as whoever holds it sees it from below: four threads, and the edge of it (to others it is drawn over one's head: Creatures3.Parachute)
    flat('parachute', overrides=[{'predicate': {f'{M}:open': 1}, 'model': I + 'bed_parachute_open'}])
    red, white, line_ = f'{B}bed_cloth_red', f'{B}bed_cloth_white', f'{B}bed_paint_white'
    string = lambda x, z, ax, a: {'from': [x, 2, z], 'to': [x + 0.35, 17, z + 0.35], 'rotation': {'origin': [8, 2, 8], 'axis': ax, 'angle': a}, 'faces': {s: {'texture': '#l', 'uv': [0, 0, 1, 15]} for s in ('north', 'south', 'east', 'west')}}
    slab = lambda a, b, t: {'from': a, 'to': b, 'faces': {s: {'texture': t, 'uv': [0, 0, 16, 16] if s in ('up', 'down') else [0, 0, 16, 1]} for s in ('north', 'south', 'east', 'west', 'up', 'down')}}
    gone = {'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [0.001, 0.001, 0.001]}
    w(f'{A}/models/item/bed_parachute_open.json', {'textures': {'r': red, 'w': white, 'l': line_, 'particle': red}, 'elements': [string(8, 8, 'z', 22.5), string(8, 8, 'z', -22.5), string(8, 8, 'x', 22.5), string(8, 8, 'x', -22.5),
        slab([1, 16, 1], [15, 16.6, 15], '#r'), slab([0, 15.4, 0], [16, 16.2, 1], '#w'), slab([0, 15.4, 15], [16, 16.2, 16], '#w'), slab([0, 15.4, 1], [1, 16.2, 15], '#w'), slab([15, 15.4, 1], [16, 16.2, 15], '#w'), slab([7, 1, 7], [9, 3, 9], '#w')],
        'display': {'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [-4, 5, 2], 'scale': [0.9, 0.9, 0.9]}, 'firstperson_lefthand': {'rotation': [0, 45, 0], 'translation': [-4, 5, 2], 'scale': [0.9, 0.9, 0.9]},
                    'thirdperson_righthand': gone, 'thirdperson_lefthand': gone}})
    # a button that hangs by one thread, seen from before
    w(f'{A}/models/block/bed_sewn_button.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {'t': f'{B}bed_sewn_button', 'e': f'{B}bed_rubber_black', 'particle': f'{B}bed_rubber_black'}, 'elements': [
        {'from': [0, 0, 14.4], 'to': [16, 16, 14.4], 'faces': {'north': {'texture': '#t', 'uv': [0, 0, 16, 16]}, 'south': {'texture': '#t', 'uv': [16, 0, 0, 16]}}},
        {'from': [3, 3, 14.5], 'to': [13, 13, 15.8], 'faces': {s: {'texture': '#e', 'uv': [3, 3, 13, 4]} for s in ('up', 'down', 'east', 'west')}}]})
    # out of the wardrobe: camphor, whole and lying like snow; a looking glass; the stub of a candle, on a button for a saucer
    cube = lambda n: w(f'{A}/models/block/bed_{n}.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{B}bed_{n}'}})
    for n in ('camphor', 'looking_glass', 'looking_glass_glint'):
        cube(n)
    w(f'{A}/blockstates/bed_camphor.json', {'variants': {'': {'model': B + 'bed_camphor'}}})
    w(f'{A}/blockstates/bed_looking_glass.json', {'variants': {'glint=false': {'model': B + 'bed_looking_glass'}, 'glint=true': {'model': B + 'bed_looking_glass_glint'}}})
    for k, h in ((1, 1), (2, 2), (3, 4)):
        w(f'{A}/models/block/bed_camphor_snow_{k}.json', {'parent': 'minecraft:block/block', 'textures': {'t': f'{B}bed_camphor', 'particle': f'{B}bed_camphor'}, 'elements': [{'from': [0, 0, 0], 'to': [16, h, 16], 'faces': {
            'up': {'texture': '#t'}, 'down': {'texture': '#t', 'cullface': 'down'}, **{s: {'texture': '#t', 'uv': [0, 16 - h, 16, 16], 'cullface': s} for s in ('north', 'south', 'east', 'west')}}}]})
    w(f'{A}/blockstates/bed_camphor_snow.json', {'variants': {f'deep={k}': {'model': B + f'bed_camphor_snow_{k}'} for k in (1, 2, 3)}})
    for k in (1, 2, 3, 4):
        h = 2 + k * 2
        side = lambda x0, z0, x1, z1, y0, y1, t, v=0: {'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': {**{s: {'texture': t, 'uv': [x0 if s in ('north', 'south') else z0, v, (x1 if s in ('north', 'south') else z1), v + y1 - y0]} for s in ('north', 'south', 'east', 'west')},
            'up': {'texture': t, 'uv': [x0, z0, x1, z1]}, 'down': {'texture': t, 'uv': [x0, z0, x1, z1]}}}
        fl = [{'from': [2, h - 1, 8], 'to': [18, h + 15, 8], 'shade': False, 'rotation': {'origin': [8, h, 8], 'axis': 'y', 'angle': a}, 'faces': {'north': {'texture': '#f', 'uv': [0, 0, 16, 16]}, 'south': {'texture': '#f', 'uv': [16, 0, 0, 16]}}} for a in (45, -45)]
        w(f'{A}/models/block/bed_candle_{k}.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {'w': f'{B}bed_candle_wax', 'f': f'{B}bed_candle_flame', 'b': f'{B}bed_rubber_blue', 'particle': f'{B}bed_candle_wax'}, 'elements': [
            side(2, 4, 14, 12, 0, 1.5, '#b', 4), side(4, 2, 12, 14, 0.02, 1.48, '#b', 4), side(5, 5, 11, 11, 1.4, h, '#w'), side(4.4, 7, 5.6, 9, 1.4, h - 2, '#w', 3), side(10.4, 6, 11.6, 8, 1.4, max(2.4, h - 3.4), '#w', 3), *fl]})
    w(f'{A}/blockstates/bed_candle.json', {'variants': {f'wax={k}': {'model': B + f'bed_candle_{k}'} for k in (1, 2, 3, 4)}})
    flat('candle')
    # what is to be switched on, from the seventh night on; the coloured lights; the night light with stars
    F4 = ('north', 'south', 'east', 'west')
    F6 = F4 + ('up', 'down')

    def box(a, b, t, uv=(0, 0), sides=F6, rot=None, shade=None, side=None):
        dx, dy, dz = (b[i] - a[i] for i in range(3))
        f = {}
        for s in sides:
            ww, hh = (dx, dz) if s in ('up', 'down') else (dx, dy) if s in ('north', 'south') else (dz, dy)
            u, v = (side or {}).get(s, uv)
            f[s] = {'texture': '#' + t, 'uv': [u, v, min(16, u + ww), min(16, v + hh)]}
        o = {'from': list(a), 'to': list(b), 'faces': f}
        if rot:
            o['rotation'] = rot
        if shade is not None:
            o['shade'] = shade
        return o
    # (the switches: pictures of forty-eight texels a side, three blocks; a texel is a sixteenth of a block, as everywhere)
    def big(a, b, t, at):
        """{@code at}: for each side that shows, where on the sheet its upper left corner is, in texels."""
        dx, dy, dz = (b[i] - a[i] for i in range(3))
        f = {}
        for s, (u, v) in at.items():
            ww, hh = (dx, dz) if s in ('up', 'down') else (dx, dy) if s in ('north', 'south') else (dz, dy)
            f[s] = {'texture': '#' + t, 'uv': [round(q / 3.0, 4) for q in (u, v, u + ww, v + hh)]}
        return {'from': list(a), 'to': list(b), 'faces': f}
    plug = {'p': f'{B}bed_switch_plate', 'k': f'{B}bed_switch_key', 'l': f'{B}bed_switch_key_lit', 'b': f'{B}bed_switch_button', 'c': f'{B}bed_switch_button_lit', 'g': f'{B}bed_switch_brass', 'x': f'{B}bed_switch_box', 't': f'{B}bed_switch_tassel', 'r': f'{B}bed_wire_gold', 'd': f'{B}bed_wire_green'}
    parts = []
    for lit in ('false', 'true'):
        on, q = lit == 'true', '_lit' if lit == 'true' else ''
        key, dome, y, press = 'l' if on else 'k', 'c' if on else 'b', -2 if on else 0, 5.5 if on else 4
        # (the key in four steps: pressed in below while the light burns, above while it does not)
        steps = (10.6, 11.4, 12.2, 13.0) if on else (13.0, 12.2, 11.4, 10.6)
        kinds = {
            # (its corners are cut: two boxes, one wide and one high)
            'rocker': [big([-13 + c, -14 + d, 14], [29 - c, 30 - d, 16], 'p', {'north': (c, d), 'up': (0, 45), 'down': (0, 45), 'east': (0, d), 'west': (40, d)}) for c, d in ((2, 0), (0, 2))]
            + [big([-4, 15 - 7 * i, z], [20, 22 - 7 * i, 14], key, {'north': (0, 7 * i), 'up': (0, 29), 'down': (0, 30), 'east': (0, 7 * i), 'west': (20, 7 * i)}) for i, z in enumerate(steps)],
            'button': [big([-6 + c, d, 8], [22 - c, 26 - d, 16], 'g', {'north': (c, d), 'south': (c, d), 'up': (c, 28), 'down': (c, 28), 'east': (30, d), 'west': (30, d)}) for c, d in ((2, 0), (0, 2))]
            + [big([x0, 13 - h, press], [x1, 13 + h, 8], dome, {'north': (16 - x1 + 1, 9 - h), 'up': (x0 + 1, 19), 'down': (x0 + 1, 19), 'east': (18, 9 - h), 'west': (18, 9 - h)}) for x0, x1, h in ((3, 13, 9), (1, 15, 7), (-1, 17, 5))],
            'box': [big([-12, 0, 1], [16, 13, 15], 'x', {'up': (0, 0), 'down': (0, 0), 'north': (0, 15), 'south': (0, 15), 'east': (29, 15), 'west': (29, 15)}),
                    big([2 if on else -5, 13, 5], [9 if on else 2, 15.6, 11], 'x', {'up': (36, 0), 'north': (36, 8), 'south': (36, 8), 'east': (36, 8), 'west': (36, 8)}),
                    big([11, 13, 6], [15, 13.6, 9], 'x', {s: (30, 2 if on else 7) for s in F4 + ('up',)})],
            'tassel': [big([1, y - 12, 1], [15, y + 12, 15], 't', {**{s: (1 if s in ('north', 'south') else 2, 0) for s in F4}, 'up': (18, 26)}), big([3, y - 9, 3], [13, y + 11, 13], 't', {**{s: (4, 2) for s in F4}, 'down': (18, 26)}),
                       big([2, y + 12, 2], [14, y + 18, 14], 't', {**{s: (1, 25) for s in F4}, 'up': (18, 12), 'down': (18, 12)}),
                       big([3, y + 18, 3], [13, y + 27, 13], 't', {**{s: (19, 0) for s in F4}, 'up': (18, 12)}), big([2, y + 20, 2], [14, y + 25, 14], 't', {**{s: (18, 2) for s in F4}, 'up': (18, 12), 'down': (18, 12)}),
                       box([6.5, y + 27, 6.5], [9.5, 32, 9.5], 'r', (0, 0), F4)]}
        for kind, els in kinds.items():
            n = f'bed_switch_{kind}{q}'
            used = {e['texture'][1:] for x in els for e in x['faces'].values()}
            w(f'{A}/models/block/{n}.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {**{k: t for k, t in plug.items() if k in used}, 'particle': plug['r']}, 'elements': els})
            for d in TURN:
                parts.append({'when': {'facing': d, 'kind': kind, 'lit': lit, 'part': '4'}, 'apply': {'model': B + n, 'y': TURN[d]}})
    w(f'{A}/blockstates/bed_switch.json', {'multipart': parts})
    # the cords: two texels thick, the rope of the curtain three
    v = {}
    runs = {'down': [box([7, 0, 13], [9, 16, 15], 'd', (3, 0))], 'start': [box([7, 0, 13], [9, 15, 15], 'd', (3, 0)), box([0, 13, 13], [7, 15, 15], 'd', (0, 5))],
            'foot': [box([7, 0, 13], [9, 16, 15], 'd', (3, 0)), box([7, 0, 0], [9, 2, 13], 'd', (3, 0))], 'floor': [box([7, 0, 0], [9, 2, 16], 'd', (3, 0))],
            'turn': [box([7, 0, 7], [9, 2, 16], 'd', (3, 0)), box([9, 0, 7], [16, 2, 9], 'd', (0, 5))], 'hang': [box([6.5, 0, 6.5], [9.5, 16, 9.5], 'd', (3, 0))]}
    for tone in ('green', 'white', 'gold'):
        for run, els in runs.items():
            n = f'bed_wire_{tone}_{run}'
            w(f'{A}/models/block/{n}.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {'d': f'{B}bed_wire_{tone}', 'particle': f'{B}bed_wire_{tone}'}, 'elements': els})
            for d in TURN:
                v[f'facing={d},run={run},tone={tone}'] = {'model': B + n, 'y': TURN[d]}
    w(f'{A}/blockstates/bed_wire.json', {'variants': v})
    v = {}
    cord = [box([1, 13, 0], [3, 15, 16], 'd', (0, 2)), box([0.6, 12.6, 5], [3.4, 15.4, 6], 'd', (3, 3)), box([0.6, 12.6, 11], [3.4, 15.4, 12], 'd', (3, 3))]
    w(f'{A}/models/block/bed_fairy_cord.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {'d': plug['d'], 'particle': plug['d']}, 'elements': cord})
    for h in range(6):
        for lit in ('false', 'true'):
            t, glows = f'{B}bed_fairy_' + ('lit' if lit == 'true' else 'dull') + f'_{h}', lit != 'true'
            bulb = [box([0.4, 11, 6.2], [4.0, 14, 9.8], 'd', (5, 5)), box([0.0, 10, 5.6], [4.8, 11.4, 10.4], 'd', (3, 9)),
                    box([-1.0, 3, 4], [6.0, 10.4, 12], 'b', (0, 1), shade=glows), box([0.2, 0.4, 5.2], [4.8, 3, 10.8], 'b', (1, 8), shade=glows), box([1.4, -1.0, 6.8], [3.6, 0.4, 9.2], 'b', (2, 10), shade=glows)]
            n = f'bed_fairy_{h}' + ('_lit' if lit == 'true' else '')
            w(f'{A}/models/block/{n}.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {'d': plug['d'], 'b': t, 'particle': t}, 'elements': cord + bulb})
            for b in ('false', 'true'):
                v[f'bulb={b},hue={h},lit={lit}'] = {'model': B + (n if b == 'true' else 'bed_fairy_cord')}
    w(f'{A}/blockstates/bed_fairy.json', {'variants': v})
    for lit in ('false', 'true'):
        n = 'bed_star_lamp' + ('' if lit == 'true' else '_off')
        s = None if lit == 'false' else False
        w(f'{A}/models/block/{n}.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {'d': f'{B}bed_star_lamp_dome' + ('' if lit == 'true' else '_off'), 'f': f'{B}bed_star_lamp_foot', 'g': f'{B}bed_metal_brass', 'particle': f'{B}bed_star_lamp_foot'}, 'elements': [
            box([3, 0, 4], [13, 3, 12], 'f'), box([4, 0, 3], [12, 3, 13], 'f', (2, 0)), box([3.6, 3, 4.6], [12.4, 3.8, 11.4], 'g', (2, 4)), box([4.6, 3, 3.6], [11.4, 3.8, 12.4], 'g', (2, 4)),
            box([4, 3.8, 4], [12, 7.4, 12], 'd', (0, 0), side={'north': (0, 0), 'south': (8, 2), 'east': (3, 8), 'west': (7, 9)}), box([3.4, 3.8, 5], [12.6, 6.6, 11], 'd', (0, 1), F4 + ('up',)), box([5, 3.8, 3.4], [11, 6.6, 12.6], 'd', (9, 1), F4 + ('up',)),
            box([5, 7.4, 5], [11, 9.2, 11], 'd', (2, 5)), box([6.4, 9.2, 6.4], [9.6, 10, 9.6], 'g', (3, 3))]})
    w(f'{A}/blockstates/bed_star_lamp.json', {'variants': {'lit=true': {'model': B + 'bed_star_lamp'}, 'lit=false': {'model': B + 'bed_star_lamp_off'}}})
    flat('star_lamp')
    block_self('bed_star_lamp')
    w(f'{A}/blockstates/bed_sewn_button.json', {'variants': {f'facing={d}': {'model': B + 'bed_sewn_button', 'y': TURN[d]} for d in TURN}})


bed_later()
