# «Under the bed»: other children's rooms, the books one goes into, stickers: blocks and things. Run from bed_data.py. The pictures: bed_tex5.py.
def bed_others():
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    from bed_tex import DYES
    B, I = f'{M}:block/', f'{M}:item/'

    def mod(name, obj):
        w(f'{A}/models/block/{name}.json', obj)

    def cube(name, tex=None):
        mod(name, {'parent': 'minecraft:block/cube_all', 'textures': {'all': B + (tex or name)}})
        return name

    def states(name, variants):
        w(f'{A}/blockstates/{name}.json', {'variants': {k: (v if isinstance(v, (list, dict)) else {'model': B + v}) for k, v in variants.items()}})

    states('bed_ceiling', {f'color={c}': f'bed_paint_{c}' for c in DYES})
    states('bed_glow', {f'kind={k}': cube(f'bed_glow_{k}') for k in ('corridor', 'bulb', 'moon', 'window', 'moon_off', 'bulb_off', 'ember', 'lava', 'amber', 'flame', 'crystal')})
    cube('bed_back', 'bed_dark')
    states('bed_back', {'': 'bed_back'})
    # the books: printed paper, what is only drawn, the pages that lie open on the shelf and the marks that hang from them
    from bed_tex5 import PRINT
    F4 = ('north', 'south', 'east', 'west')
    states('bed_print', {f'ink={k}': cube(f'bed_print_{k}') for k in PRINT})
    # what is only drawn: a line runs where two sides meet that nothing of the same thing lies against (true: something does)
    v = {}
    for i in range(64):
        on = {d: bool(i >> k & 1) for k, d in enumerate(('down', 'east', 'north', 'south', 'up', 'west'))}
        els = []
        t = 1.6
        lo, hi = {'y': 'down', 'x': 'west', 'z': 'north'}, {'y': 'up', 'x': 'east', 'z': 'south'}
        for axis, p_, q_ in (('x', 'y', 'z'), ('y', 'x', 'z'), ('z', 'x', 'y')):
            for ps in (0, 1):
                for qs in (0, 1):
                    if on[(hi if ps else lo)[p_]] or on[(hi if qs else lo)[q_]]:
                        continue
                    a_, b_ = {axis: 0}, {axis: 16}
                    a_[p_], b_[p_] = (16 - t, 16) if ps else (0, t)
                    a_[q_], b_[q_] = (16 - t, 16) if qs else (0, t)
                    els.append({'from': [a_[c] for c in 'xyz'], 'to': [b_[c] for c in 'xyz'], 'faces': {s_: {'texture': '#t', 'uv': [0, 0, 16, 2]} for s_ in F4 + ('up', 'down')}, 'shade': False})
        mod(f'bed_outline_{i}', {'parent': 'minecraft:block/block', 'textures': {'t': B + 'bed_outline', 'particle': B + 'bed_outline'}, 'elements': els})
        v[','.join(f'{d}={str(on[d]).lower()}' for d in sorted(on))] = f'bed_outline_{i}'
    states('bed_outline', v)
    for n in (1, 2, 3):
        mod(f'bed_open_page_{n}', {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': f'{B}bed_open_page_{n}', 'side': B + 'bed_pages', 'bottom': B + 'bed_sheet_white'}})
        mod(f'bed_bookmark_{n}', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {'t': f'{B}bed_bookmark_{n}', 'particle': f'{B}bed_bookmark_{n}'},
                                  'elements': [{'from': [0, 0, 15.2], 'to': [16, 16, 15.2], 'faces': {s_: {'texture': '#t'} for s_ in ('north', 'south')}}]})
    states('bed_open_page', {f'which={n}': f'bed_open_page_{n}' for n in (1, 2, 3)})
    states('bed_bookmark', {f'facing={d},which={n}': {'model': f'{B}bed_bookmark_{n}', 'y': {'north': 0, 'east': 90, 'south': 180, 'west': 270}[d]} for d in F4 for n in (1, 2, 3)})
    # the water of a dream: only what it breaks into has a picture; the water itself is the game's
    mod('bed_tide', {'textures': {'particle': 'minecraft:block/water_still'}})
    states('bed_tide', {'': 'bed_tide'})


bed_others()
