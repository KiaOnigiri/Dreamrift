# «Under the bed»: what does something. Run from bed_data.py. The blocks that are used, the bricks, what is drawn in wax, the things that are held;
# the place itself (its dimension, its air); what drops, what is made of what, what can be climbed.
def bed_things():
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    from bed_tex import DYES
    B, I = f'{M}:block/', f'{M}:item/'
    F4 = ('north', 'south', 'east', 'west')
    F6 = F4 + ('up', 'down')
    TURN = {'north': 0, 'east': 90, 'south': 180, 'west': 270}

    def mod(name, obj):
        w(f'{A}/models/block/{name}.json', obj)

    def states(name, variants):
        w(f'{A}/blockstates/{name}.json', {'variants': {k: (v if isinstance(v, (list, dict)) else {'model': B + v}) for k, v in variants.items()}})

    def four(name, model=None):
        states(name, {f'facing={d}': {'model': B + (model or name), 'y': TURN[d]} for d in TURN})

    def parts(name, tx, els, cutout=False, parent='minecraft:block/block', extra=None):
        o = {'parent': parent, 'textures': {k: (v if ':' in v else B + v) for k, v in tx.items()}, 'elements': els}
        if cutout:
            o['render_type'] = 'minecraft:cutout'
        o.update(extra or {})
        mod(name, o)

    def el(a, b, tex, sides=F6, uv=None, rot=None, shade=None, glow=False, cull=False):
        """A box; its uv is its own size, counted from the upper left of the picture unless told where to begin: one texel is one unit on every side."""
        faces = {}
        dx, dy, dz = (b[i] - a[i] for i in range(3))
        for s in sides:
            t = tex.get(s) if isinstance(tex, dict) else tex
            if t is None:
                continue
            u, v = (uv or {}).get(s, (uv or {}).get('*', (0, 0)))
            ww, hh = (dx, dz) if s in ('up', 'down') else (dx, dy) if s in ('north', 'south') else (dz, dy)
            u, v = min(u, max(0, 16 - ww)), min(v, max(0, 16 - hh))
            f = {'texture': t, 'uv': [u, v, min(16, u + ww), min(16, v + hh)]}
            if cull:
                edge = {'down': a[1] == 0, 'up': b[1] == 16, 'north': a[2] == 0, 'south': b[2] == 16, 'west': a[0] == 0, 'east': b[0] == 16}[s]
                if edge:
                    f['cullface'] = s
            faces[s] = f
        o = {'from': list(a), 'to': list(b), 'faces': faces}
        if rot:
            o['rotation'] = {'origin': rot[2] if len(rot) > 2 else [(a[i] + b[i]) / 2 for i in range(3)], 'axis': rot[0], 'angle': rot[1]}
        if shade is not None:
            o['shade'] = shade
        return o

    def held(name, model=None):
        w(f'{A}/models/item/{name}.json', {'parent': B + (model or name)})

    def flat(name, tex=None, parent='minecraft:item/generated', overrides=None, layers=None, display=None):
        o = {'parent': parent, 'textures': {f'layer{i}': I + l for i, l in enumerate(layers or [tex or name])}}
        if display:
            o['display'] = display
        if overrides:
            o['overrides'] = overrides
        w(f'{A}/models/item/{name}.json', o)

    # what is not seen as a block: the client draws it whole (a music box, a clock's hand, a blanket)
    for n, p in (('bed_music_box', 'bed_wood_cherry'), ('bed_clock', 'bed_metal_brass'), ('bed_fort', 'bed_quilt'), ('bed_travel_fort', 'bed_quilt')):
        mod(n + '_unseen', {'textures': {'particle': B + p}})
    four('bed_music_box', 'bed_music_box_unseen')
    four('bed_clock', 'bed_clock_unseen')
    states('bed_fort', {'': 'bed_fort_unseen'}); states('bed_travel_fort', {'': 'bed_travel_fort_unseen'})
    states('bed_fort_cloth', {f'level={i}': 'bed_fort_unseen' for i in range(9)})

    # a hollow in the tissue paper of the shoe box
    n = {'c': 'bed_nest', 'r': 'bed_crumple', 'particle': 'bed_crumple'}
    parts('bed_shoebox', n, [el([0, 0, 0], [16, 2, 16], {'up': '#c', 'down': '#r', **{s: '#r' for s in F4}}), el([0, 2, 0], [16, 5, 2], '#r'), el([0, 2, 14], [16, 5, 16], '#r', uv={'*': (0, 6)}),
                             el([0, 2, 2], [2, 4, 14], '#r', uv={'*': (3, 3)}), el([14, 2, 2], [16, 4.5, 14], '#r', uv={'*': (6, 2)}),
                             el([2, 2, 2], [5, 3.4, 4], '#r', uv={'*': (8, 8)}), el([11, 2, 11.5], [14, 3.6, 14], '#r', uv={'*': (2, 9)})])
    states('bed_shoebox', {'': 'bed_shoebox'})

    # the pincushion: a velvet pumpkin with a leaf on it, pins with heads of glass
    pc = {'s': 'bed_pincushion', 't': 'bed_pincushion_top', 'l': 'bed_cloth_green', 'm': 'bed_metal_steel', 'p': 'bed_pincushion_top', 'r': 'bed_glow_bulb', 'b': 'bed_tin_blue', 'w': 'bed_tin_white', 'y': 'bed_tin_yellow', 'g': 'bed_tin_green', 'particle': 'bed_pincushion'}
    pin = lambda x, z, top, head, tilt: [el([x, 8, z], [x + 0.5, top, z + 0.5], '#m', F4, rot=(tilt[0], tilt[1], [x, 8, z])), el([x - 0.75, top, z - 0.75], [x + 1.25, top + 2, z + 1.25], head, rot=(tilt[0], tilt[1], [x, 8, z]))]
    els = [el([1, 1, 3], [15, 7, 13], {**{s: '#s' for s in F4}, 'up': '#t', 'down': '#t'}, uv={'up': (1, 3), '*': (1, 5)}), el([3, 1.02, 1], [13, 7.02, 15], {**{s: '#s' for s in F4}, 'up': '#t', 'down': '#t'}, uv={'up': (3, 1), '*': (3, 5)}),
           el([2, 0.5, 2], [14, 7.6, 14], {**{s: '#s' for s in F4}, 'up': '#t', 'down': '#t'}, uv={'up': (2, 2), '*': (2, 4)}), el([4, 7.6, 4], [12, 8.6, 12], {**{s: '#s' for s in F4}, 'up': '#t'}, F4 + ('up',), uv={'up': (4, 4), '*': (4, 2)}),
           el([5, 8.65, 7], [11, 9.1, 9], '#l', uv={'*': (3, 3)}), el([7, 8.7, 5], [9, 9.15, 11], '#l', uv={'*': (7, 3)}), el([7.4, 9, 7.4], [8.6, 10.4, 8.6], '#l', uv={'*': (1, 9)})]
    for a in ((3.5, 4, 13, '#b', ('x', 22.5)), (11.5, 3.5, 12, '#w', ('z', -22.5)), (12.5, 11, 14, '#y', ('z', -22.5)), (4.5, 12, 12.5, '#g', ('x', -22.5)), (9.5, 12.5, 11, '#w', ('x', -22.5))):
        els += pin(*a)
    parts('bed_pincushion', pc, els, True)
    states('bed_pincushion', {'': 'bed_pincushion'})

    # the bucket of bricks: eight-sided, a rim, a handle that has fallen to one side; bricks heaped in it
    bk = {'b': 'bed_rubber_blue', 'd': 'bed_rubber_blue', 'w': 'bed_rubber_white', 'r': 'bed_brick_red', 'y': 'bed_brick_yellow', 'g': 'bed_brick_green', 'l': 'bed_brick_light_blue', 'o': 'bed_brick_white', 'particle': 'bed_rubber_blue'}
    ring = []
    for y0, y1, out, t in ((0, 13, 0, '#b'), (13, 15.5, 1, '#w')):
        r = 15 + out
        ring += [el([-1, y0, 8 - r - 1], [17, y1, 8 - r + 1], t), el([-1, y0, 8 + r - 1], [17, y1, 8 + r + 1], t), el([8 - r - 1, y0, -1], [8 - r + 1, y1, 17], t), el([8 + r - 1, y0, -1], [8 + r + 1, y1, 17], t)]
        for sx in (-1, 1):
            for sz in (-1, 1):
                for a, b in ((9.0, 13.4), (11.2, 11.2), (13.4, 9.0)):
                    cx, cz = 8 + sx * (a + out * 0.7), 8 + sz * (b + out * 0.7)
                    ring.append(el([cx - 1.4, y0, cz - 1.4], [cx + 1.4, y1 - 0.02, cz + 1.4], t))
    ring.append(el([-4, 0, -4], [20, 1, 20], '#d'))
    heap = [([-3, 6, -2], [5, 14, 6], '#r', ('y', 22.5)), ([6, 5, -4], [16, 13, 4], '#y', ('y', -22.5)), ([10, 5, 6], [18, 14.5, 14], '#g', ('y', 45)), ([-4, 5, 8], [6, 12, 18], '#l', ('y', -22.5)), ([4, 6, 11], [12, 15, 19], '#o', ('y', 22.5)), ([3, 8, 2], [11, 17, 10], '#r', ('x', 22.5))]
    for a, b, t, rot in heap:
        ring.append(el(a, b, t, rot=rot))
        ring.append(el([a[0] + 2, b[1], a[2] + 2], [a[0] + 6, b[1] + 1.4, a[2] + 6], t, rot=(rot[0], rot[1], [(a[i] + b[i]) / 2 for i in range(3)]), uv={'*': (5, 5)}))
    ring += [el([-9.5, 11, 6.5], [-7.5, 14, 9.5], '#w'), el([23.5, 11, 6.5], [25.5, 14, 9.5], '#w')]
    parts('bed_bucket', bk, ring)
    states('bed_bucket', {'': 'bed_bucket'})

    # four little books laid one on another, none of them straight
    bp = {'r': 'bed_cover_red', 'g': 'bed_cover_green_gilt', 'b': 'bed_cover_blue', 'y': 'bed_cover_orange_gilt', 'p': 'bed_pages', 'particle': 'bed_cover_red'}
    def book(y, h, x0, x1, z0, z1, c, spine):
        inner = [x0 + (1 if spine != 'west' else 0.6), y + 0.8, z0 + (1 if spine != 'north' else 0.6)], [x1 - (1 if spine != 'east' else 0.6), y + h - 0.8, z1 - (1 if spine != 'south' else 0.6)]
        out = [el([x0, y, z0], [x1, y + 0.8, z1], c), el([x0, y + h - 0.8, z0], [x1, y + h, z1], c, uv={'*': (0, 2)}), el(inner[0], inner[1], '#p', F4)]
        s = {'west': ([x0, y + 0.8, z0], [x0 + 1, y + h - 0.8, z1]), 'east': ([x1 - 1, y + 0.8, z0], [x1, y + h - 0.8, z1]), 'north': ([x0, y + 0.8, z0], [x1, y + h - 0.8, z0 + 1]), 'south': ([x0, y + 0.8, z1 - 1], [x1, y + h - 0.8, z1])}[spine]
        return out + [el(s[0], s[1], c, uv={'*': (0, 5)})]
    parts('bed_book_pile', bp, book(0, 4, 0, 16, 1, 16, '#r', 'north') + book(4, 5, 1, 15.5, 0, 15, '#g', 'west') + book(9, 3, 0.5, 16, 1.5, 15, '#b', 'south') + book(12, 4, 0, 14.5, 0.5, 16, '#y', 'east'))
    states('bed_book_pile', {'': [{'model': B + 'bed_book_pile', 'y': y} for y in (0, 90, 180, 270)]})

    # bricks underfoot
    ct = {'r': 'bed_brick_red', 'y': 'bed_brick_yellow', 'b': 'bed_brick_blue', 'g': 'bed_brick_lime', 'w': 'bed_brick_white', 'particle': 'bed_brick_red'}
    els = []
    for (x, z, sx, sz, t, a) in ((1.5, 2, 4, 2.4, '#r', 22.5), (9, 1.5, 2.4, 4, '#y', -22.5), (6, 6.5, 4, 2.4, '#b', 45), (12, 7.5, 2.4, 2.4, '#w', 22.5), (2, 10.5, 2.4, 4, '#g', -22.5), (9.5, 11, 4, 2.4, '#r', -22.5), (6, 12.5, 2.4, 2.4, '#y', 45)):
        o = [x + sx / 2, 0, z + sz / 2]
        els.append(el([x, 0, z], [x + sx, 1.8, z + sz], t, ('north', 'south', 'east', 'west', 'up'), rot=('y', a, o), uv={'*': (4, 1)}))
        for i in range(2 if max(sx, sz) > 3 else 1):
            px, pz = (x + 0.5 + i * 2, z + 0.7) if sx >= sz else (x + 0.7, z + 0.5 + i * 2)
            els.append(el([px, 1.8, pz], [px + 1, 2.4, pz + 1], t, ('north', 'south', 'east', 'west', 'up'), rot=('y', a, o), uv={'*': (6, 6)}))
    parts('bed_caltrops', ct, els, True)
    states('bed_caltrops', {'': [{'model': B + 'bed_caltrops', 'y': y} for y in (0, 90, 180, 270)]})

    # a string of lamps, which sags between two nails
    els = [el([0, 8, 15], [16, 16, 15], '#w', ('north', 'south'), uv={'*': (0, 0)}, shade=False)]
    for i, (x, y, c) in enumerate(((1, 11.4, 'r'), (4.3, 9.6, 'y'), (7.2, 9.0, 'g'), (10.1, 9.6, 'b'), (13.2, 11.4, 'p'))):
        els += [el([x + 0.4, y + 2.4, 13.9], [x + 1.6, y + 3.4, 15.1], '#k', shade=False), el([x, y, 13.5], [x + 2, y + 2.4, 15.5], '#' + c, shade=False, uv={'*': (3, 3)})]
    parts('bed_garland', {'w': 'bed_garland', 'k': 'bed_rubber_green', 'r': 'bed_bulb_red', 'y': 'bed_bulb_yellow', 'g': 'bed_bulb_green', 'b': 'bed_bulb_blue', 'p': 'bed_bulb_pink', 'particle': 'bed_bulb_yellow'}, els, True, extra={'ambientocclusion': False})
    four('bed_garland')

    # a spool for a table
    sp = {'e': 'bed_wood_pine_end', 's': 'bed_wood_pine', 'y': 'bed_spool_thread', 'particle': 'bed_wood_pine'}
    disc = lambda y0, y1, out: [el([1 - out, y0, 4 - out], [15 + out, y1, 12 + out], {**{s: '#s' for s in F4}, 'up': '#e', 'down': '#e'}, uv={'up': (1, 4), 'down': (1, 4)}),
                                el([4 - out, y0 + 0.01, 1 - out], [12 + out, y1 - 0.01, 15 + out], {**{s: '#s' for s in F4}, 'up': '#e', 'down': '#e'}, uv={'up': (4, 1), 'down': (4, 1)}),
                                el([2.2 - out, y0 + 0.02, 2.2 - out], [13.8 + out, y1 - 0.02, 13.8 + out], {**{s: '#s' for s in F4}, 'up': '#e', 'down': '#e'}, uv={'up': (2.2, 2.2), 'down': (2.2, 2.2)})]
    parts('bed_spool_table', sp, disc(0, 2, 0) + disc(11, 13, 0.9) + [el([4, 2, 5], [12, 11, 11], '#y', F4, uv={'*': (4, 0)}), el([5, 2, 4], [11, 11, 12], '#y', F4, uv={'*': (5, 0)})])
    states('bed_spool_table', {'': 'bed_spool_table'})

    # a matchbox for a bed: the drawer of it, cotton wool to lie on, a patched blanket turned down, a pillow
    mb = {'c': 'bed_card', 'm': 'bed_matchbox', 'f': 'bed_cotton', 'q': 'bed_quilt', 'p': 'bed_cloth_white', 'k': 'bed_match', 'particle': 'bed_card'}
    parts('bed_matchbox_bed', mb, [el([2, 0, -8], [14, 1, 24], '#c'), el([2, 1, -8], [3, 6, 24], '#m', uv={'*': (0, 0)}), el([13, 1, -8], [14, 6, 24], '#m'), el([3, 1, -8], [13, 7.5, -7], '#c'), el([3, 1, 23], [13, 5.5, 24], '#c'),
                                   el([3, 1, -7], [13, 3.4, 23], '#f'), el([4, 3.4, -6.4], [12, 5, -2.2], '#p', uv={'*': (2, 2)}), el([2.9, 3.4, 1], [13.1, 4.6, 22.5], '#q', uv={'up': (3, 0)}), el([2.8, 4.6, 1], [13.2, 5.1, 4], '#p', uv={'*': (1, 5)})])
    four('bed_matchbox_bed')

    # the pencil case, of tin, with a picture on its lid
    ps = {'t': 'bed_pencil_case', 'l': 'bed_pencil_case_top', 'm': 'bed_metal_steel', 'particle': 'bed_tin_light_blue'}
    parts('bed_pencil_case', ps, [el([0, 0, 3], [16, 9, 13], {**{s: '#t' for s in F4}, 'up': '#l', 'down': '#t'}, uv={'up': (0, 3), 'north': (0, 7), 'south': (0, 7), 'east': (3, 7), 'west': (3, 7)}), el([-0.2, 5, 2.8], [16.2, 6, 13.2], '#m', F4), el([6.5, 4.4, 2.2], [9.5, 6.6, 3], '#m')])
    four('bed_pencil_case')

    # a clothes-peg set on end, three blocks of it: the jaws below, the spring, the grips above
    pg = {'w': 'bed_wood_pine_x', 'e': 'bed_wood_pine_end', 's': 'bed_metal_steel', 'particle': 'bed_wood_pine'}
    pg['w'] = 'bed_peg'
    parts('bed_peg_0', pg, [el([5, 0, 5], [11, 16, 7.8], '#w', uv={'*': (5, 0)}, cull=True), el([5, 0, 8.2], [11, 16, 11], '#w', uv={'*': (5, 0)}, cull=True)])
    parts('bed_peg_1', pg, [el([5, 0, 5], [11, 16, 7.4], '#w', uv={'*': (5, 0)}, cull=True), el([5, 0, 8.6], [11, 16, 11], '#w', uv={'*': (5, 0)}, cull=True), el([4, 5, 4.2], [12, 7, 11.8], '#s'), el([4.4, 8, 4.4], [11.6, 9.5, 11.6], '#s', uv={'*': (0, 4)}),
                            el([5.5, 5.5, 7], [10.5, 10.5, 9], '#s', uv={'*': (4, 2)}), el([4, 10.5, 4.2], [12, 11.5, 11.8], '#s', uv={'*': (0, 8)})])
    parts('bed_peg_2', pg, [el([5, 0, 4.6], [11, 15, 6.8], '#w', uv={'*': (5, 0)}, cull=True), el([5, 0, 9.2], [11, 15, 11.4], '#w', uv={'*': (5, 0)}, cull=True), el([5.6, 15, 4.9], [10.4, 16, 6.4], '#w', uv={'*': (5, 0)}), el([5.6, 15, 9.6], [10.4, 16, 11.1], '#w', uv={'*': (5, 0)})])
    states('bed_peg', {f'facing={d},part={i}': {'model': f'{B}bed_peg_{i}', 'y': TURN[d]} for d in TURN for i in range(3)})

    # ---------------------------------------------------------------- the bricks
    def stud(x, z, y, t='#t'):
        return el([x, y, z], [x + 5, y + 2, z + 5], t, F4 + ('up',), uv={'up': (x, z), '*': (x, 3)})
    STUD4 = [(1.5, 1.5), (9.5, 1.5), (1.5, 9.5), (9.5, 9.5)]
    ibase = {}
    for c in DYES:
        tx = {'s': f'bed_brick_{c}', 't': f'bed_brick_{c}_top', 'particle': f'bed_brick_{c}'}
        side = {**{s: '#s' for s in F4}, 'up': '#t', 'down': '#t'}
        for on in ('', '_studs'):
            st = lambda y: [stud(x, z, y) for x, z in STUD4] if on else []
            parts(f'bed_brick_cube_{c}{on}', tx, [el([0, 0, 0], [16, 16, 16], side, cull=True)] + st(16))
            parts(f'bed_brick_plate_{c}{on}', tx, [el([0, 0, 0], [16, 5, 16], side, cull=True)] + st(5))
            parts(f'bed_brick_half_{c}{on}', tx, [el([0, 0, 0], [16, 8, 16], side, cull=True)] + st(8))
            parts(f'bed_brick_half_{c}_high{on}', tx, [el([0, 8, 0], [16, 16, 16], side, cull=True)] + st(16))
            parts(f'bed_brick_pillar_{c}{on}', tx, [el([3, 0, 4], [13, 16, 12], side, uv={'*': (3, 0), 'up': (3, 4), 'down': (3, 4)}, cull=True), el([4, 0, 3], [12, 16, 13], side, uv={'*': (4, 0), 'up': (4, 3), 'down': (4, 3)}, cull=True)] + ([stud(5.5, 5.5, 16)] if on else []))
            cx = {'s': f'bed_brick_{c}_clear', 't': f'bed_brick_{c}_clear', 'particle': f'bed_brick_{c}_clear'}
            o = {'parent': 'minecraft:block/block', 'render_type': 'minecraft:translucent', 'textures': {k: B + v for k, v in cx.items()}, 'elements': [el([0, 0, 0], [16, 16, 16], '#s', cull=True)] + st(16)}
            mod(f'bed_brick_clear_{c}{on}', o)
        states(f'bed_brick_cube_{c}', {'studs=false': f'bed_brick_cube_{c}', 'studs=true': f'bed_brick_cube_{c}_studs'})
        states(f'bed_brick_plate_{c}', {'studs=false': f'bed_brick_plate_{c}', 'studs=true': f'bed_brick_plate_{c}_studs'})
        states(f'bed_brick_clear_{c}', {'studs=false': f'bed_brick_clear_{c}', 'studs=true': f'bed_brick_clear_{c}_studs'})
        states(f'bed_brick_half_{c}', {f'half={h},studs={"true" if on else "false"}': f'bed_brick_half_{c}' + ('_high' if h == 'top' else '') + on for h in ('bottom', 'top') for on in ('', '_studs')})
        v = {}
        for on in ('', '_studs'):
            s = 'true' if on else 'false'
            v[f'axis=y,studs={s}'] = f'bed_brick_pillar_{c}{on}'
            v[f'axis=x,studs={s}'] = {'model': f'{B}bed_brick_pillar_{c}', 'x': 90, 'y': 90}
            v[f'axis=z,studs={s}'] = {'model': f'{B}bed_brick_pillar_{c}', 'x': 90}
        states(f'bed_brick_pillar_{c}', v)
        # a slope: it goes up from the side it looks to; its sides are cut along the slope
        sl = {'s': f'bed_brick_{c}', 't': f'bed_brick_{c}_top', 'c': f'bed_brick_{c}_cut', 'particle': f'bed_brick_{c}'}
        parts(f'bed_brick_slope_{c}', sl, [
            {'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {'south': {'texture': '#s', 'uv': [0, 0, 16, 16], 'cullface': 'south'}, 'down': {'texture': '#t', 'uv': [0, 0, 16, 16], 'cullface': 'down'},
                                                               'west': {'texture': '#c', 'uv': [0, 0, 16, 16], 'cullface': 'west'}, 'east': {'texture': '#c', 'uv': [16, 0, 0, 16], 'cullface': 'east'}}},
            {'from': [0, 8, 0], 'to': [16, 8, 16], 'faces': {'up': {'texture': '#s', 'uv': [0, 0, 16, 16]}, 'down': {'texture': '#s', 'uv': [0, 0, 16, 16]}},
             'rotation': {'origin': [8, 8, 8], 'axis': 'x', 'angle': -45, 'rescale': True}},
            {'from': [0, 0, 0], 'to': [16, 2, 2], 'faces': {'north': {'texture': '#s', 'uv': [0, 14, 16, 16], 'cullface': 'north'}, 'up': {'texture': '#t', 'uv': [0, 0, 16, 2]}}}], True)
        four(f'bed_brick_slope_{c}')
        for form in ('cube', 'plate', 'half', 'pillar', 'clear'):
            held(f'bed_brick_{form}_{c}', f'bed_brick_{form}_{c}_studs')
        held(f'bed_brick_slope_{c}')
        for form in ('cube', 'plate', 'slope', 'half', 'pillar', 'clear'):
            block_self(f'bed_brick_{form}_{c}')

    # ---------------------------------------------------------------- what is drawn
    v = {}
    AT = {'up': {}, 'down': {'x': 180}, 'north': {'x': 90}, 'south': {'x': 90, 'y': 180}, 'east': {'x': 90, 'y': 90}, 'west': {'x': 90, 'y': 270}}
    for c in ('yellow', 'blue', 'green', 'red', 'pink'):
        for k in (0, 1):
            for r in range(4):
                o = [0, 0, 16, 16]
                parts(f'bed_scribble_{c}_{k}{r}', {'t': f'bed_scribble_{c}_{k}', 'particle': f'bed_scribble_{c}_0'},
                      [{'from': [0, 0.15, 0], 'to': [16, 0.15, 16], 'shade': False, 'faces': {'up': {'texture': '#t', 'uv': o, 'rotation': r * 90}, 'down': {'texture': '#t', 'uv': o, 'rotation': (4 - r) % 4 * 90}}}], True)
        for d, turn in AT.items():
            # a smile and a red line have a way up; the others are laid as the hand fell
            some = [(0, 0), (1, 0)] if c in ('pink',) else [(k, r) for k in (0, 1) for r in range(4)] if c != 'red' else [(k, r) for k in (0, 1) for r in (0, 2)]
            v[f'facing={d},wax={c}'] = [{'model': f'{B}bed_scribble_{c}_{k}{r}', **turn} for k, r in some]
    states('bed_scribble', v)
    parts('bed_drawn_board', {'t': 'bed_drawn_board', 'e': 'bed_drawn_board_edge', 'particle': 'bed_drawn_board'}, [el([0, 13.4, 0], [16, 15.9, 16], {'up': '#t', 'down': '#t', **{s: '#e' for s in F4}})], True)
    states('bed_drawn_board', {f'facing={d}': {'model': B + 'bed_drawn_board', 'y': TURN[d]} for d in TURN})
    parts('bed_drawn_rung', {'t': 'bed_drawn_rung', 'particle': 'bed_drawn_board'}, [el([0, 0, 15.2], [16, 16, 15.2], '#t', ('north', 'south')), el([0, 0, 14.4], [16, 16, 14.4], '#t', ('north', 'south'))], True)
    four('bed_drawn_rung')
    # a hole: black strokes round what has been taken away, on the sides of it that something still stands on
    parts('bed_hole', {'t': 'bed_hole', 'particle': 'bed_dark'}, [{'from': [0, 0, 0], 'to': [16, 16, 16], 'shade': False, 'faces': {s: {'texture': '#t', 'uv': [0, 0, 16, 16], 'cullface': s} for s in F6}},
        {'from': [0.02, 0.02, 0.02], 'to': [15.98, 15.98, 15.98], 'shade': False, 'faces': {s: {'texture': '#t', 'uv': [16, 0, 0, 16], 'cullface': {'north': 'south', 'south': 'north', 'east': 'west', 'west': 'east', 'up': 'down', 'down': 'up'}[s]} for s in F6}}], True)
    states('bed_hole', {f'axis={a}': 'bed_hole' for a in 'xyz'})
    for p in ('low', 'high'):
        parts(f'bed_drawn_door_{p}', {'t': f'bed_drawn_door_{p}', 'particle': 'bed_dark'}, [{'from': [0, 0, 15.8], 'to': [16, 16, 15.8], 'shade': False, 'faces': {'north': {'texture': '#t', 'uv': [0, 0, 16, 16]}, 'south': {'texture': '#t', 'uv': [16, 0, 0, 16]}}}], True)
    states('bed_drawn_door', {f'facing={d},part={p}': {'model': f'{B}bed_drawn_door_{p}', 'y': TURN[d]} for d in TURN for p in ('low', 'high')})
    mod('bed_crack', {'parent': 'minecraft:block/cube_all', 'textures': {'all': B + 'bed_dark'}})
    states('bed_crack', {'': 'bed_crack'})

    # ---------------------------------------------------------------- what is held
    for n in ('button thread spring cog rubber_band cotton bead marble coin clip paper matchbox spool key blanket peg travel_fort garland caltrops album drawing door_wax badge_1 badge_2 badge_3 '
              'broken_yoyo broken_slingshot broken_water_pistol broken_top broken_car broken_bear broken_soldier paper_plane car bear soldier top').split():
        flat('bed_' + n)
    HAND = 'minecraft:item/handheld'

    def points(back, third, first, size):
        # how a thing that points somewhere lies in the hand: forward. On its picture it points to the left; back: its picture is seen from behind when it is held at one's side
        y = 90 if back else -90
        r3, r1 = [0, y, third], [0, -90, first]
        t3, t1 = [0, 3.2, 0.6], [1.13, 3.6, 1.13]
        return {'thirdperson_righthand': {'rotation': r3, 'translation': t3, 'scale': [size] * 3}, 'thirdperson_lefthand': {'rotation': [0, -y, -third], 'translation': t3, 'scale': [size] * 3},
                'firstperson_righthand': {'rotation': r1, 'translation': t1, 'scale': [0.62] * 3}, 'firstperson_lefthand': {'rotation': [0, 90, -first], 'translation': t1, 'scale': [0.62] * 3}}
    LAMP = points(True, -45, 28, 0.62)
    flat('bed_flashlight', 'bed_flashlight', HAND, [{'predicate': {f'{M}:on': 1.0}, 'model': f'{I}bed_flashlight_on'}], display=LAMP); flat('bed_flashlight_on', 'bed_flashlight_on', HAND, display=LAMP)
    flat('bed_yoyo', overrides=[{'predicate': {f'{M}:out': 1.0}, 'model': f'{I}bed_yoyo_out'}]); flat('bed_yoyo_out')
    BOW = 'minecraft:item/bow'
    pulls = [{'predicate': {'pulling': 1}, 'model': f'{I}bed_slingshot_0'}, {'predicate': {'pulling': 1, 'pull': 0.55}, 'model': f'{I}bed_slingshot_1'}, {'predicate': {'pulling': 1, 'pull': 0.95}, 'model': f'{I}bed_slingshot_2'}]
    flat('bed_slingshot', parent=BOW, overrides=pulls)
    for i in range(3):
        flat(f'bed_slingshot_{i}', parent=BOW)
    GUN = points(False, -90, 0, 0.62)
    flat('bed_water_pistol', 'bed_water_pistol', HAND, [{'predicate': {f'{M}:water': q}, 'model': f'{I}bed_water_pistol_{i + 1}'} for i, q in enumerate((0.05, 0.4, 0.75))], display=GUN)
    for i in range(1, 4):
        flat(f'bed_water_pistol_{i}', parent=HAND, display=GUN)
    flat('bed_sock', 'bed_sock_0', overrides=[{'predicate': {f'{M}:pattern': i / 10}, 'model': f'{I}bed_sock_{i}'} for i in range(1, 6)])   # (the game knows no number above one here)
    for i in range(1, 6):
        flat(f'bed_sock_{i}')
    for c in ('yellow', 'brown', 'blue', 'green', 'red', 'black', 'pink', 'white'):
        flat(f'bed_crayon_{c}', parent=HAND)
    for n in ('bed_spool_table', 'bed_pencil_case', 'bed_book_pile'):
        held(n)
    held('bed_domino', 'bed_domino_5')
    # the bed is two blocks long: it is shown smaller where it is held and where it lies in a slot
    o = {'parent': B + 'bed_matchbox_bed', 'display': {'gui': {'rotation': [30, 225, 0], 'translation': [0, 1.5, 0], 'scale': [0.42, 0.42, 0.42]}, 'ground': {'translation': [0, 2, 0], 'scale': [0.18, 0.18, 0.18]},
                                                      'fixed': {'rotation': [0, 90, 0], 'scale': [0.42, 0.42, 0.42]}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2, 0], 'scale': [0.28, 0.28, 0.28]},
                                                      'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.3, 0.3, 0.3]}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.3, 0.3, 0.3]}}}
    w(f'{A}/models/item/bed_matchbox_bed.json', o)

    # ---------------------------------------------------------------- what is left of them when they are taken up
    for n in ('bed_domino', 'bed_book_pile', 'bed_caltrops', 'bed_garland', 'bed_spool_table', 'bed_matchbox_bed', 'bed_pencil_case'):
        block_self(n)
    w(f'{D}/{M}/loot_tables/blocks/bed_peg.json', {'type': 'minecraft:block', 'pools': [pool([item(f'{M}:bed_peg')], conditions=[{'condition': 'minecraft:block_state_property', 'block': f'{M}:bed_peg', 'properties': {'part': '0'}}])]})


def bed_place():
    """The room as a world of its own: nothing in it but what its generator lays down, no weather, always the same hour."""
    w(f'{D}/{M}/dimension_type/bed_room.json', {'ultrawarm': False, 'natural': False, 'coordinate_scale': 1.0, 'has_skylight': True, 'has_ceiling': False, 'ambient_light': 0.0, 'fixed_time': 18000,
        'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0, 'piglin_safe': True, 'bed_works': False, 'respawn_anchor_works': False, 'has_raids': False, 'logical_height': 160, 'min_y': 0, 'height': 160,
        'infiniburn': '#minecraft:infiniburn_overworld', 'effects': f'{M}:bed_room'})
    w(f'{D}/{M}/dimension/bed_room.json', {'type': f'{M}:bed_room', 'generator': {'type': f'{M}:bed_room', 'biome_source': {'type': 'minecraft:fixed', 'biome': f'{M}:bed_room'}}})
    w(f'{D}/{M}/worldgen/biome/bed_room.json', {'has_precipitation': False, 'temperature': 0.7, 'downfall': 0.0, 'effects': {'fog_color': 0x1c1a2c, 'sky_color': 0x141830, 'water_color': 0x7fc8e0, 'water_fog_color': 0x16344a},
        'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': []})
    # what one climbs by
    tag('blocks', 'minecraft', 'climbable', [f'{M}:{n}' for n in ('bed_loops', 'bed_ribbon', 'bed_tape', 'bed_drawn_rung', 'bed_doll_ladder', 'bed_bookmark')])
    tag('blocks', M, 'bed_bricks', [f'{M}:bed_brick_{f}_{c}' for f in ('cube', 'plate', 'slope', 'half', 'pillar', 'clear') for c in EN_DYES])
    tag('items', M, 'bed_bricks', [f'{M}:bed_brick_{f}_{c}' for f in ('cube', 'plate', 'slope', 'half', 'pillar', 'clear') for c in EN_DYES])


EN_DYES = ('white', 'light_gray', 'gray', 'black', 'red', 'orange', 'yellow', 'lime', 'green', 'cyan', 'light_blue', 'blue', 'purple', 'magenta', 'pink', 'brown')


def bed_recipes():
    """What is made at an ordinary table, in the room or out of it. Small things of the room are the parts; in the waking world bricks are of clay and dye."""
    P = lambda n: f'{M}:bed_{n}'
    shapeless('bed_paper_plane', [P('paper'), P('paper')], 'bed_paper_plane')
    shapeless('bed_paper_plane_awake', ['minecraft:paper', 'minecraft:paper', 'minecraft:paper'], 'bed_paper_plane')
    shapeless('bed_matchbox_bed', [P('matchbox'), P('cotton'), P('thread')], 'bed_matchbox_bed')
    shapeless('bed_spool_table', [P('spool'), P('coin')], 'bed_spool_table')
    shapeless('bed_garland', [P('thread'), P('bead'), P('bead'), P('bead')], 'bed_garland', 3)
    shapeless('bed_pencil_case', [P('matchbox'), P('clip'), P('clip'), P('button')], 'bed_pencil_case')
    shaped('bed_book_pile', ['PP', 'PP'], {'P': P('paper')}, 'bed_book_pile', 2)
    shapeless('bed_caltrops', ['#' + f'{M}:bed_bricks', '#' + f'{M}:bed_bricks'], 'bed_caltrops', 4)
    # what one has used up or lost can be had again, in the room and out of it
    shaped('bed_peg', ['P', 'N', 'P'], {'P': '#minecraft:planks', 'N': 'minecraft:iron_nugget'}, 'bed_peg', 4)
    shapeless('bed_blanket', [P('cotton')] * 4 + [P('thread')] * 4, 'bed_blanket')
    shapeless('bed_blanket_scraps', [P('scrap')] * 6 + [P('thread')] * 2, 'bed_blanket')
    shaped('bed_blanket_awake', ['WWW', 'SSS'], {'W': '#minecraft:wool', 'S': 'minecraft:string'}, 'bed_blanket')
    shapeless('bed_travel_fort', [P('blanket'), P('peg'), P('peg'), P('peg'), P('peg')], 'bed_travel_fort')
    for c in EN_DYES:
        shaped(f'bed_brick_cube_{c}', ['CCC', 'CDC', 'CCC'], {'C': 'minecraft:clay_ball', 'D': f'minecraft:{c}_dye'}, f'bed_brick_cube_{c}', 16)
        shaped(f'bed_brick_clear_{c}', ['CCC', 'CDC', 'CCC'], {'C': 'minecraft:glass', 'D': f'minecraft:{c}_dye'}, f'bed_brick_clear_{c}', 8)
        for form, n in (('plate', 3), ('slope', 1), ('half', 2), ('pillar', 1)):
            w(f'{D}/{M}/recipes/bed_brick_{form}_{c}.json', {'type': 'minecraft:stonecutting', 'ingredient': {'item': f'{M}:bed_brick_cube_{c}'}, 'result': f'{M}:bed_brick_{form}_{c}', 'count': n})
        w(f'{D}/{M}/recipes/bed_brick_cube_{c}_dyed.json', {'type': 'minecraft:crafting_shaped', 'category': 'building', 'group': 'bed_brick_dyed', 'pattern': ['BBB', 'BDB', 'BBB'],
            'key': {'B': [{'item': f'{M}:bed_brick_cube_{q}'} for q in EN_DYES if q != c], 'D': {'item': f'minecraft:{c}_dye'}}, 'result': {'item': f'{M}:bed_brick_cube_{c}', 'count': 8}})


bed_things()
bed_place()
bed_recipes()
