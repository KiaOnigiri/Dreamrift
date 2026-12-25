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
    states('bed_awning', {f'color={c}': f'bed_cloth_{c}' for c in DYES})
    states('bed_glow', {f'kind={k}': cube(f'bed_glow_{k}') for k in ('corridor', 'bulb', 'moon', 'window', 'moon_off', 'bulb_off', 'ember', 'lava', 'amber', 'flame', 'crystal')})
    cube('bed_back', 'bed_dark')
    states('bed_back', {'': 'bed_back'})
    # the books: printed paper, what is only drawn, the pages that lie open on the shelf and the marks that hang from them
    from bed_tex5 import PRINT
    F4 = ('north', 'south', 'east', 'west')
    states('bed_print', {f'ink={k}': cube(f'bed_print_{k}') for k in PRINT})
    states('bed_cloud', {f'part={k}': cube(f'bed_cloud_{k}') for k in ('mid', 'rim')})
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


    # ------------------------------------------------------------------ what is held
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    from bed_stick import STICKERS
    FLAT, HAND = 'minecraft:item/generated', 'minecraft:item/handheld'

    def flat(name, parent=FLAT, tex=None, **more):
        w(f'{A}/models/item/bed_{name}.json', {'parent': parent, 'textures': {'layer0': f'{I}bed_{tex or name}'}, **more})

    for n in ('lost_pirates', 'lost_space', 'lost_castle', 'lost_dinos', 'lost_dacha', 'pillow', 'page', 'mark', 'ship_bottle', 'plough', 'glow_star', 'jam_1', 'jam_2'):
        flat(n)
    flat('book_wax', HAND)
    flat('jam', overrides=[{'predicate': {f'{M}:eaten': q}, 'model': f'{I}bed_jam_{i + 1}'} for i, q in enumerate((0.3, 0.7))])
    for n in STICKERS:
        flat('sticker_' + n)
    flat('sticker', tex='sticker_' + STICKERS[0], overrides=[{'predicate': {f'{M}:sticker': round(i / 100, 2)}, 'model': f'{I}bed_sticker_{n}'} for i, n in enumerate(STICKERS) if i])
    # the shield: a sheet of cardboard with its lower corners cut round, and a loop of the same to hold it by. It is held as the game holds its own; to one's own eyes a little lower, for it is wider, and one wants to look over it
    els = []
    rows = [(0, 16, 0, 16), (16, 18, 1, 15), (18, 20, 2, 14), (20, 21, 3, 13), (21, 22, 4, 12), (22, 23, 5, 11), (23, 24, 6, 10)]
    q = lambda *v: [x / 2 for x in v]
    for i, (r0, r1, c0, c1) in enumerate(rows):
        f = {'south': {'texture': '#s', 'uv': q(c0, r0, c1, r1)}, 'north': {'texture': '#s', 'uv': q(32 - c1, r0, 32 - c0, r1)},
             'east': {'texture': '#s', 'uv': q(r0, 24, r1, 25), 'rotation': 90}, 'west': {'texture': '#s', 'uv': q(r0, 24, r1, 25), 'rotation': 90}}
        if i == 0:
            f['up'] = {'texture': '#s', 'uv': q(c0, 24, c1, 25)}
        els.append({'from': [c0 - 8, 12 - r1, 1], 'to': [c1 - 8, 12 - r0, 2], 'faces': f})
        after = rows[i + 1] if i + 1 < len(rows) else None
        for x0, x1 in ([(c0, after[2]), (after[3], c1)] if after else [(c0, c1)]):
            if x1 > x0:
                els.append({'from': [x0 - 8, 12 - r1, 1], 'to': [x1 - 8, 12 - r1, 2], 'faces': {'down': {'texture': '#s', 'uv': q(x0, 26, x1, 27)}}})
    for a_, b_ in (([-1, 2, -3], [1, 3, 1]), ([-1, -3, -3], [1, -2, 1]), ([-1, -2, -3], [1, 2, -2])):
        els.append({'from': a_, 'to': b_, 'faces': {s_: {'texture': '#s', 'uv': q(17, 20, 17 + (b_[0] - a_[0] if s_ in ('north', 'south', 'up', 'down') else b_[2] - a_[2]), 20 + (b_[1] - a_[1] if s_ in F4 else b_[2] - a_[2]))} for s_ in F4 + ('up', 'down')}})
    turn = lambda r, t_, s_: {'rotation': r, 'translation': t_, 'scale': [s_] * 3}
    show = {'gui': turn([15, -25, -5], [1.4, 0.6, 0], 0.6), 'fixed': turn([0, 180, 0], [0, 0, -1], 0.55), 'ground': turn([0, 0, 0], [0, 4, 0], 0.3), 'head': turn([0, 180, 0], [0, 0, 0], 0.6)}
    held = {'thirdperson_righthand': turn([0, 90, 0], [10, 6, -4], 1), 'thirdperson_lefthand': turn([0, 90, 0], [10, 6, 12], 1), 'firstperson_righthand': turn([0, 180, 5], [-6.4, 0.6, -10], 1.0), 'firstperson_lefthand': turn([0, 180, 5], [9.6, 0.6, -10], 1.0)}
    up = {'thirdperson_righthand': turn([45, 135, 0], [3.51, 11, -2], 1), 'thirdperson_lefthand': turn([45, 135, 0], [13.51, 3, 5], 1), 'firstperson_righthand': turn([0, 180, -5], [-13.8, 2.2, -11], 1.1), 'firstperson_lefthand': turn([0, 180, -5], [3.8, 2.2, -11], 1.1)}
    tex = {'s': f'{I}bed_shield', 'particle': f'{I}bed_shield'}
    w(f'{A}/models/item/bed_shield.json', {'gui_light': 'front', 'textures': tex, 'elements': els, 'display': {**show, **held}, 'overrides': [{'predicate': {'blocking': 1}, 'model': f'{I}bed_shield_blocking'}]})
    w(f'{A}/models/item/bed_shield_blocking.json', {'gui_light': 'front', 'textures': tex, 'elements': els, 'display': {**show, **up}})

    # ------------------------------------------------------------------ what is set down
    TURN = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
    for i in range(3):
        mod(f'bed_glow_star_{i}', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'ambientocclusion': False, 'textures': {'t': f'{B}bed_glow_star_{i}', 'particle': f'{B}bed_glow_star_{i}'},
                                   'elements': [{'from': [0, 0.3, 0], 'to': [16, 0.3, 16], 'shade': False, 'faces': {'up': {'texture': '#t', 'uv': [0, 0, 16, 16]}, 'down': {'texture': '#t', 'uv': [0, 16, 16, 0]}}}]})
    side = {'up': {}, 'down': {'x': 180}, 'north': {'x': 90}, 'south': {'x': 90, 'y': 180}, 'west': {'x': 90, 'y': 270}, 'east': {'x': 90, 'y': 90}}
    w(f'{A}/blockstates/bed_glow_star.json', {'variants': {f'facing={d}': [{'model': f'{B}bed_glow_star_{i}', **r} for i in range(3)] for d, r in side.items()}})
    mod('bed_mark', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {'t': f'{B}bed_mark', 'm': f'{B}bed_metal_brass', 'particle': f'{B}bed_mark'}, 'elements': [
        {'from': [0, 0.3, 0], 'to': [16, 0.3, 16], 'faces': {'up': {'texture': '#t', 'uv': [0, 0, 16, 16]}, 'down': {'texture': '#t', 'uv': [0, 16, 16, 0]}}},
        {'from': [7, 0.3, 3], 'to': [9, 1.7, 5], 'faces': {s_: {'texture': '#m', 'uv': [6, 6, 8, 8 if s_ == 'up' else 7.4]} for s_ in F4 + ('up',)}},
        {'from': [7.5, 1.7, 3.5], 'to': [8.5, 2.6, 4.5], 'faces': {s_: {'texture': '#m', 'uv': [9, 3, 10, 4]} for s_ in F4 + ('up',)}}]})
    states('bed_mark', {f'facing={d}': {'model': B + 'bed_mark', 'y': TURN[d]} for d in TURN})
    block_self('bed_glow_star')
    block_self('bed_mark')


bed_others()
