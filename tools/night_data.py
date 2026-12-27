# Borrowed night (1.4.0): the bottle, the four nails with their trophies. Pictures: night_tex.py. Run from gen_data.py after the data of everything else, before the names are written.
_N = f'{M}:block/'
_NAILS = ('bad', 'midnight', 'eater', 'sleepless')
_HEADS = (13, 9.5, 6, 2.5)                                                                # how high the head is over the ground, by how far the nail is in

def _nail_model(grade, depth, holds):
    """The shaft in three steps, thin at its point; the head on it; if the moon hangs by it, the thread wound under the head and light in the cracks of the ground."""
    top = _HEADS[depth]
    els = []
    for a, b, wide in ((0, 4, 4), (4, 8, 3), (8, 13, 2)):                                 # from the head down: from, to, how wide
        if top - a <= 0:
            continue
        lo, hi, w0, w1 = max(0, top - b), top - a, 8 - wide / 2, 8 + wide / 2
        side = lambda u: [u + 2 - wide / 2, a, u + 2 + wide / 2, a + hi - lo]
        f = {'north': face('#nail', side(0)), 'south': face('#nail', side(0)), 'east': face('#nail', side(4)), 'west': face('#nail', side(4))}
        els.append(box([w0, lo, w0], [w1, hi, w1], f))
    els.append(box([4, top, 4], [12, top + 2.5, 12], {**{d: face('#nail', [8, 0, 16, 2.5]) for d in ('north', 'south', 'east', 'west')}, 'up': face('#crown', [8, 3, 16, 11]), 'down': face('#nail', [8, 11, 16, 16])}))
    if holds:
        band = box([5.6, top - 2.0, 5.6], [10.4, top - 0.4, 10.4], {d: face('#thread', [0, 0, 5, 2]) for d in ('north', 'south', 'east', 'west', 'up', 'down')})
        band['shade'] = False
        ground = box([0, 0.02, 0], [16, 0.02, 16], {'up': face('#cracks', [0, 0, 16, 16])})
        ground['shade'] = False
        els += [band, ground]
    if depth == 0:
        for e in els:                                                                     # only set down: it leans
            e['rotation'] = {'origin': [8, 0, 8], 'axis': 'z', 'angle': 22.5}
    tex = {'nail': f'{_N}nail_{grade}', 'crown': f'{_N}nail_{grade}' + ('_eye' if grade == 'sleepless' and holds else ''), 'thread': f'{_N}nail_thread', 'cracks': f'{_N}nail_cracks', 'particle': f'{_N}nail_{grade}'}
    if not holds:
        del tex['thread'], tex['cracks']
    return {'parent': 'minecraft:block/block', 'textures': tex, 'elements': els}

for _g in _NAILS:
    _states = {}
    for _d in range(4):
        for _h in (False, True):
            _name = f'nail_{_g}_{_d}' + ('_holds' if _h else '')
            if not (_h and _d == 0):
                w(f'{A}/models/block/{_name}.json', _nail_model(_g, _d, _h))
            else:
                _name = f'nail_{_g}_{_d}'
            _states[f'driven={_d},holds={str(_h).lower()}'] = [dict({'model': _N + _name}, **({'y': _y} if _y else {})) for _y in (0, 90, 180, 270)]
    w(f'{A}/blockstates/{_g}_nail.json', {'variants': _states})
    imodel(f'{_g}_nail', parent='minecraft:item/handheld')
    # it can be taken up again as long as nothing hangs by it
    w(f'{D}/{M}/loot_tables/blocks/{_g}_nail.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': f'{M}:{_g}_nail'}], 'conditions': [
        {'condition': 'minecraft:survives_explosion'}, {'condition': 'minecraft:block_state_property', 'block': f'{M}:{_g}_nail', 'properties': {'holds': 'false'}}]}]})
imodel('night_vial')

def _add_tag(kind, ns, name, values):
    p = f'{D}/{ns}/tags/{kind}/{name}.json'
    had = json.load(open(p, encoding='utf-8'))['values'] if os.path.exists(p) else []
    tag(kind, ns, name, had + [v for v in values if v not in had])
_add_tag('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:{_g}_nail' for _g in _NAILS])
_add_tag('items', M, 'crosses_layers', [f'{M}:night_vial'])

# whom one has to stand up to in person: near one of them no guard stirs (guard/Foes.java). A wandering nightmare counts once it has grown great, a double while he is fought
tag('entity_types', M, 'bosses', [f'{M}:{_b}' for _b in ('night_terror', 'dream_eater', 'hotel_manager', 'deep_insomnia', 'bed_bogey')])

# what each is made after; the trophy stays with its owner (item/KeepsTrophyRecipe)
_AFTER = {'bad': ['nightmare_trophy'], 'midnight': ['terror_trophy'], 'eater': ['eater_trophy', 'hotel_watch'], 'sleepless': ['deep_folded']}
for _g in _NAILS:
    tag('items', M, f'trophies/{_g}', [f'{M}:{_i}' for _i in _AFTER[_g]])
tag('items', M, 'trophies', [f'#{M}:trophies/{_g}' for _g in _NAILS])
def _after(grade, pattern, key):
    shaped(f'{grade}_nail', pattern, dict(key, T=f'#{M}:trophies/{grade}', V=f'{M}:night_vial'), f'{grade}_nail')
    p = f'{D}/{M}/recipes/{grade}_nail.json'
    r = json.load(open(p, encoding='utf-8'))
    r['type'] = f'{M}:keeps_trophy'
    w(p, r)
_after('bad', [' T ', 'VIO'], {'I': 'minecraft:iron_ingot', 'O': f'{M}:mature_onirite'})
_after('midnight', ['VTV', ' B ', ' O '], {'B': 'minecraft:iron_block', 'O': f'{M}:reinforced_onirite'})
_after('eater', ['VTV', 'OBO', ' V '], {'B': 'minecraft:iron_block', 'O': f'{M}:reinforced_onirite'})
_after('sleepless', ['VTV', 'ODO', 'V V'], {'D': 'minecraft:diamond', 'O': f'{M}:reinforced_onirite'})
