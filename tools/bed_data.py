# «Under the bed»: the JSON of the chapter. Run from gen_data.py (it uses its helpers); everything stands in functions, so that no name of it is
# left lying about for the parts that come after.
def bed_materials():
    """The materials of the child's room: blocks with a colour or a grain, no items. Their pictures: bed_tex.py. Their classes: bed/BedBlocks.java."""
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    from bed_tex import DYES, YARN, WOODS, INKS, METALS, WAX
    B = f'{M}:block/'
    F4 = ('north', 'south', 'east', 'west')
    F6 = F4 + ('up', 'down')

    def mod(name, obj):
        w(f'{A}/models/block/{name}.json', obj)

    def cube(name, tex=None, **sides):
        """A whole block: one picture, or other ones for some sides."""
        t = B + (tex or name)
        if sides:
            tx = {s: B + sides.get(s, tex or name) for s in F6}
            tx['particle'] = t
            mod(name, {'parent': 'minecraft:block/cube', 'textures': tx})
        else:
            mod(name, {'parent': 'minecraft:block/cube_all', 'textures': {'all': t}})
        return name

    def states(name, variants):
        w(f'{A}/blockstates/{name}.json', {'variants': {k: (v if isinstance(v, (list, dict)) else {'model': B + v}) for k, v in variants.items()}})

    def parts(name, textures, elements, cutout=False, extra=None):
        o = {'parent': 'minecraft:block/block', 'textures': {k: (v if ':' in v else B + v) for k, v in textures.items()}, 'elements': elements}
        if cutout:
            o['render_type'] = 'minecraft:cutout'
        o.update(extra or {})
        mod(name, o)
        return name

    def el(a, b, tex, sides=F6, uv=None, cull=True, shade=None, rot=None):
        """A box with one picture (or a dict of them), its uv where it stands; sides that lie on the edge of the block are hidden by what is beside it."""
        faces = {}
        at = {'down': (1, 0), 'up': (1, 16), 'north': (2, 0), 'south': (2, 16), 'west': (0, 0), 'east': (0, 16)}
        for s in sides:
            t = tex[s] if isinstance(tex, dict) else tex
            if t is None:
                continue
            f = {'texture': t}
            if uv and s in uv:
                f['uv'] = uv[s]
            i, edge = at[s]
            if cull and (a if edge == 0 else b)[i] == edge:
                f['cullface'] = s
            faces[s] = f
        o = {'from': list(a), 'to': list(b), 'faces': faces}
        if shade is not None:
            o['shade'] = shade
        if rot:
            o['rotation'] = rot
        return o

    # the floor: the seam of a board, its tone, and whether the light from the door lies on it. Whole pieces have three grains by turns
    v = {}
    for lit in ('false', 'true'):
        l = '_lit' if lit == 'true' else ''
        for tone in range(3):
            for seam in ('none', 'side', 'end', 'both'):
                n = cube(f'bed_boards_{tone}_{seam}{l}')
                v[f'lit={lit},seam={seam},tone={tone}'] = {'model': B + n}
            v[f'lit={lit},seam=none,tone={tone}'] = [{'model': B + cube(f'bed_boards_{tone}_none{k}{l}')} for k in ('', 1, 2)]
    states('bed_boards', v)
    states('bed_wallpaper', {f'ink={k}': cube(f'bed_wallpaper_{k}') for k in INKS})
    states('bed_plaster', {'star=false': cube('bed_plaster'), 'star=true': cube('bed_plaster_star')})
    states('bed_paint', {f'color={c},cut={k}': cube(f'bed_paint_cut_{c}' if k == 'true' else f'bed_paint_{c}') if k == 'false' else
                         cube(f'bed_paint_cut_{c}', f'bed_paint_{c}', **{s: f'bed_paint_cut_{c}' for s in F4}) for c in DYES for k in ('false', 'true')})
    v = {}
    for t in WOODS:
        side, end = f'bed_wood_{t}', f'bed_wood_{t}_end'
        # lying along x: the grain runs across the picture; the other two are the same block turned
        parts(f'bed_wood_{t}_x', {'s': side, 'e': end, 'particle': side}, [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {
            'up': {'texture': '#s', 'cullface': 'up'}, 'down': {'texture': '#s', 'cullface': 'down'}, 'north': {'texture': '#s', 'cullface': 'north'}, 'south': {'texture': '#s', 'cullface': 'south'},
            'east': {'texture': '#e', 'cullface': 'east'}, 'west': {'texture': '#e', 'cullface': 'west'}}}])
        parts(f'bed_wood_{t}_y', {'s': side, 'e': end, 'particle': side}, [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {
            'up': {'texture': '#e', 'cullface': 'up'}, 'down': {'texture': '#e', 'cullface': 'down'}, **{s: {'texture': '#s', 'cullface': s, 'rotation': 90} for s in F4}}}])
        v[f'axis=x,tone={t}'] = {'model': f'{B}bed_wood_{t}_x'}
        v[f'axis=z,tone={t}'] = {'model': f'{B}bed_wood_{t}_x', 'y': 90}
        v[f'axis=y,tone={t}'] = {'model': f'{B}bed_wood_{t}_y'}
    states('bed_wood', v)
    for kind in ('cloth', 'knit', 'plush', 'rubber', 'tin'):
        states(f'bed_{kind}', {f'color={c}': cube(f'bed_{kind}_{c}') for c in DYES})
    states('bed_cover', {f'color={c},gilt={g}': cube(f'bed_cover_{c}' + ('_gilt' if g == 'true' else '')) for c in DYES for g in ('false', 'true')})
    states('bed_metal', {f'kind={k}': cube(f'bed_metal_{k}') for k in METALS})
    states('bed_glow', {f'kind={k}': cube(f'bed_glow_{k}') for k in ('corridor', 'bulb', 'moon', 'window', 'moon_off', 'bulb_off')})
    states('bed_shade', {f'lit={l}': cube('bed_shade' + ('_lit' if l == 'true' else '')) for l in ('false', 'true')})
    for n in ('bed_card', 'bed_crumple', 'bed_wicker', 'bed_dark'):
        states(n, {'': cube(n)})
    # leaves of paper lie one on another: their edges are lines
    pg = {'s': 'bed_pages', 't': 'bed_sheet_white', 'particle': 'bed_sheet_white'}
    parts('bed_pages_y', pg, [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {**{s: {'texture': '#s', 'cullface': s} for s in F4}, 'up': {'texture': '#t', 'cullface': 'up'}, 'down': {'texture': '#t', 'cullface': 'down'}}}])
    parts('bed_pages_x', pg, [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {'east': {'texture': '#t', 'cullface': 'east'}, 'west': {'texture': '#t', 'cullface': 'west'},
        **{s: {'texture': '#s', 'cullface': s, 'rotation': 90} for s in ('up', 'down', 'north', 'south')}}}])
    states('bed_pages', {'axis=y': 'bed_pages_y', 'axis=x': 'bed_pages_x', 'axis=z': {'model': B + 'bed_pages_x', 'y': 90}})
    mod('bed_pane', {'parent': 'minecraft:block/cube_all', 'render_type': 'minecraft:translucent', 'textures': {'all': B + 'bed_pane'}})
    states('bed_pane', {'': 'bed_pane'})

    # the carpet and its pile: a thick strand, and at its end a tuft that opens a little
    v, pv = {}, {}
    for c in YARN:
        for lit in ('false', 'true'):
            l = '_lit' if lit == 'true' else ''
            v[f'color={c},lit={lit}'] = cube(f'bed_carpet_{c}{l}')
            for p in ('low', 'mid', 'top'):
                n = f'bed_pile_{c}_{p}{l}'
                tx = {'s': n, 't': f'bed_pile_{c}_tuft{l}', 'particle': n}
                if p == 'top':
                    els = [el([2, 0, 2], [14, 9, 14], {**{s: '#s' for s in F4}, 'up': '#t'}, F4 + ('up',)), el([4, 9, 4], [12, 13, 12], {**{s: '#s' for s in F4}, 'up': '#t'}, F4 + ('up',))]
                else:
                    els = [el([3, 0, 3], [13, 16, 13], '#s', F4)]
                parts(n, tx, els)
                pv[f'color={c},lit={lit},part={p}'] = n
    states('bed_carpet', v)
    states('bed_pile', pv)
    parts('bed_fringe', {'t': 'bed_fringe', 'particle': 'bed_fringe'}, [el([0, 1, 0], [16, 1, 16], '#t', ('up', 'down'))], True)
    states('bed_fringe', {'flip=false': 'bed_fringe', 'flip=true': {'model': B + 'bed_fringe', 'y': 180}})

    # dust in three depths; sheets of paper; a thread along the floor and one that hangs
    for k, h in ((1, 1), (2, 2), (3, 5)):
        parts(f'bed_dust_{k}', {'t': 'bed_dust', 'particle': 'bed_dust'}, [el([0, 0, 0], [16, h, 16], '#t', uv={s: [0, 16 - h, 16, 16] for s in F4})])
    states('bed_dust', {f'deep={k}': f'bed_dust_{k}' for k in (1, 2, 3)})
    prints = ['white', 'fold', 'red'] + [f'house{i}' for i in range(9)]
    for k in prints:
        parts(f'bed_sheet_{k}', {'t': f'bed_sheet_{k}', 'e': 'bed_sheet_white' if k != 'red' else 'bed_sheet_red', 'particle': f'bed_sheet_{k}'},
              [el([0, 0, 0], [16, 1, 16], {'up': '#t', 'down': '#t', **{s: '#e' for s in F4}}, uv={s: [0, 6, 16, 7] for s in F4})] if k != 'red' else [el([0, 0.5, 4], [16, 0.5, 12], '#t', ('up', 'down'), uv={'up': [0, 4, 16, 12], 'down': [0, 4, 16, 12]})], k == 'red')
    states('bed_sheet', {f'print={k}': f'bed_sheet_{k}' for k in prints})
    for c in ('white', 'yellow', 'red'):
        parts(f'bed_yarn_{c}', {'t': f'bed_yarn_{c}', 'particle': f'bed_yarn_{c}'}, [el([0, 0, 5], [16, 3, 8], '#t'), el([6, 0, 8], [9, 3, 16], '#t')])
        parts(f'bed_yarn_up_{c}', {'t': f'bed_yarn_{c}', 'particle': f'bed_yarn_{c}'}, [el([7, 0, 7], [9, 16, 9], '#t', F4)])
    states('bed_yarn', {f'color={c}': f'bed_yarn_{c}' for c in ('white', 'yellow', 'red')})
    states('bed_yarn_up', {f'color={c}': f'bed_yarn_up_{c}' for c in ('white', 'yellow', 'red')})

    # a pencil and a stick of wax, six- and eight-sided as near as boxes come to it; the same lying and standing
    def stick(name, tex, boxes, end):
        def lying():
            out = []
            for (y0, y1, z0, z1) in boxes:
                out.append({'from': [0, y0, z0], 'to': [16, y1, z1], 'faces': {
                    'up': {'texture': '#t', 'uv': [0, 16 - y1, 16, min(16, 16 - y1 + 3)]}, 'down': {'texture': '#t', 'uv': [0, 13, 16, 16]},
                    'north': {'texture': '#t', 'uv': [16, 16 - y1, 0, 16 - y0]}, 'south': {'texture': '#t', 'uv': [0, 16 - y1, 16, 16 - y0]},
                    'east': {'texture': '#e', 'uv': [z0, 16 - y1, z1, 16 - y0], 'cullface': 'east'}, 'west': {'texture': '#e', 'uv': [z0, 16 - y1, z1, 16 - y0], 'cullface': 'west'}}})
            return out
        def standing():
            out = []
            for (y0, y1, z0, z1) in boxes:
                a, b = y0 + 1, y1 + 1
                f = {'up': {'texture': '#e', 'uv': [a, z0, b, z1], 'cullface': 'up'}, 'down': {'texture': '#e', 'uv': [a, z0, b, z1], 'cullface': 'down'}}
                for s, u in (('north', [0, 3]), ('west', [2, 6]), ('south', [7, 11]), ('east', [11, 15])):
                    f[s] = {'texture': '#t', 'uv': [0, u[0], 16, u[1]], 'rotation': 270}
                out.append({'from': [a, 0, z0], 'to': [b, 16, z1], 'faces': f})
            return out
        tx = {'t': tex, 'e': end, 'particle': tex}
        parts(name, tx, lying())
        parts(name + '_up', tx, standing())
    v = {}
    for c in DYES:
        for p in ('body', 'end', 'cone', 'tip'):
            n = f'bed_pencil_{c}_{p}'
            b = {'tip': [(5, 9, 6, 10), (6, 8, 5, 11)], 'cone': [(2, 12, 4, 12), (4, 10, 2, 14)]}.get(p, [(0, 14, 4, 12), (3, 11, 1, 15)])
            stick(n, n, b, 'bed_pencil_cut')
            v[f'axis=x,color={c},part={p}'] = n
            v[f'axis=z,color={c},part={p}'] = {'model': B + n, 'y': 90}
            v[f'axis=y,color={c},part={p}'] = n + '_up'
    states('bed_pencil', v)
    v = {}
    for c in WAX:
        for p in ('body', 'end', 'tip'):
            n = f'bed_wax_{c}_{p}'
            b = [(2, 10, 5, 11), (4, 8, 3, 13)] if p == 'tip' else [(0, 12, 4, 12), (2, 10, 2, 14)]
            stick(n, n, b, f'bed_wax_{c}_end')
            v[f'axis=x,color={c},part={p}'] = n
            v[f'axis=z,color={c},part={p}'] = {'model': B + n, 'y': 90}
            v[f'axis=y,color={c},part={p}'] = n + '_up'
    states('bed_wax', v)

    # a toy block of wood, two by two by two: each of its eight pieces shows a quarter of the picture on the three sides that look out
    v = {}
    for pic in range(8):
        for cx in range(2):
            for cy in range(2):
                for cz in range(2):
                    n = f'bed_cube_{pic}_{cx}{cy}{cz}'
                    side, turn, top = pic, (pic + 1) % 8, (pic + 3) % 8
                    q = lambda p, col, row: f'{B}bed_cube_{p}_{row * 2 + col}'
                    tx = {'north': q(side, 1 - cx, 1 - cy), 'south': q(side, cx, 1 - cy), 'west': q(turn, cz, 1 - cy), 'east': q(turn, 1 - cz, 1 - cy), 'up': q(top, cx, cz), 'down': q(top, cx, 1 - cz)}
                    tx['particle'] = tx['up']
                    mod(n, {'parent': 'minecraft:block/cube', 'textures': tx})
                    v[f'cx={cx},cy={cy},cz={cz},pic={pic}'] = n
    states('bed_cube', v)

    # what one climbs by: stitches, a ribbon, the tailor's tape. They hang a hair's breadth before what is behind them
    for n in ('bed_loops', 'bed_ribbon', 'bed_tape'):
        z = 14 if n == 'bed_loops' else 15.2
        parts(n, {'t': n, 'particle': n}, [el([0, 0, z], [16, 16, z], '#t', ('north', 'south'))], True)
        states(n, {f'facing={d}': {'model': B + n, 'y': ROT[d]} for d in ROT})
    cube('bed_tape_roll', 'bed_tape_wound', up='bed_tape_roll', down='bed_tape_roll')
    states('bed_tape_roll', {'': 'bed_tape_roll'})
    parts('bed_tape_flat', {'t': 'bed_tape', 'particle': 'bed_tape'}, [el([0, 0, 0], [16, 0.8, 16], '#t', ('up', 'down', 'south'), uv={'up': [0, 0, 16, 16], 'down': [0, 0, 16, 16], 'south': [0, 15, 16, 16]})], True)
    states('bed_tape_flat', {'': 'bed_tape_flat'})

    # dominoes: standing, or lying on their faces
    for i in range(7):
        t = {'f': f'bed_domino_{i}', 's': 'bed_domino', 'particle': 'bed_domino'}
        faces = {'north': '#f', 'south': '#f', 'east': '#s', 'west': '#s', 'up': '#s', 'down': '#s'}
        parts(f'bed_domino_{i}', t, [el([4, 0, 6], [12, 16, 10], faces, uv={'north': [2, 0, 14, 16], 'south': [2, 0, 14, 16]})])
        parts(f'bed_domino_{i}_down', t, [el([4, 0, 0], [12, 4, 16], {**faces, 'up': '#f', 'down': '#f', 'north': '#s', 'south': '#s'}, uv={'up': [2, 0, 14, 16], 'down': [2, 0, 14, 16]})])
    states('bed_domino', {f'facing={d},fallen={f},pips={i}': {'model': f'{B}bed_domino_{i}' + ('_down' if f == 'true' else ''), 'y': ROT[d]} for d in ROT for f in ('false', 'true') for i in range(7)})
    # a lamp of the toy town: a bead of glass on a pin
    parts('bed_street_lamp', {'g': 'bed_glow_window', 'm': 'bed_metal_brass', 'particle': 'bed_metal_brass'},
          [el([5, 0, 5], [11, 1, 11], '#m'), el([5.5, 1, 5.5], [10.5, 7, 10.5], '#g'), el([4, 7, 4], [12, 9, 12], '#m'), el([6, 9, 6], [10, 11, 10], '#m')])
    states('bed_street_lamp', {'': 'bed_street_lamp'})
    parts('bed_pin', {'m': 'bed_metal_brass', 'particle': 'bed_metal_brass'}, [el([7, 0, 7], [9, 16, 9], '#m')])
    states('bed_pin', {'': 'bed_pin'})


def bed_data():
    bed_materials()


bed_data()
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'bed_data2.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'bed_data3.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'bed_data4.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'bed_data5.py'), encoding='utf-8').read())
