# Borrowed night (1.4.0): the bottle, the nails with their trophies, and what is kept of the last ones of the chapters beside the way (trophies.py). Pictures: night_tex.py. Run from gen_data.py after the data of everything else, before the names are written.
_N = f'{M}:block/'
_NAILS = ('bad', 'midnight', 'pin', 'eater', 'double', 'thirteenth', 'sleepless', 'cockerel')
_HEADS = (13, 9.5, 6, 2.5)                                                                # how high the head is over the ground, by how far the nail is in
_FLAT = (11.5, 7.5, 3.5, 0)                                                               # the same of the drawing pin's plate (block/MoonNailBlock.java)

def _leans(els):
    for e in els:                                                                         # only set down: it leans
        e['rotation'] = {'origin': [8, 0, 8], 'axis': 'z', 'angle': 22.5}

def _held(x0, x1, y0, y1):
    """What there is about a nail the moon hangs by: the thread wound about its neck, and light in the cracks of the ground."""
    band = box([x0, y0, x0], [x1, y1, x1], {d: face('#thread', [0, 0, 5, 2]) for d in ('north', 'south', 'east', 'west', 'up', 'down')})
    ground = box([0, 0.02, 0], [16, 0.02, 16], {'up': face('#cracks', [0, 0, 16, 16])})
    band['shade'] = ground['shade'] = False
    return [band, ground]

def _pin_model(depth, holds):
    """A needle, a plate twelve wide on it, and a boss on that; its sheet is one of 32, so that a pixel of it is half a unit of these."""
    y = _FLAT[depth]
    q = lambda x, z, w, h: [x / 2, z / 2, (x + w) / 2, (z + h) / 2]
    four = ('north', 'south', 'east', 'west')
    els = []
    if y > 0:
        els.append(box([7, 0, 7], [9, y, 9], {d: face('#nail', q(0, 16 - y, 2, y)) for d in four}))
    els.append(box([2, y, 2], [14, y + 1.5, 14], {**{d: face('#nail', q(4, 22, 12, 1.5)) for d in four}, 'up': face('#nail', q(4, 0, 12, 12)), 'down': face('#nail', q(16, 0, 12, 12))}))
    els.append(box([4, y + 1.5, 4], [12, y + 3, 12], {**{d: face('#nail', q(4, 25, 8, 1.5)) for d in four}, 'up': face('#nail', q(4, 13, 8, 8))}))
    if holds:
        els += _held(6.4, 9.6, max(0.1, y - 1.6), y) if y > 0 else _held(3.6, 12.4, 1.5, 2.3)
    if depth == 0:
        _leans(els)
    tex = {'nail': f'{_N}nail_pin', 'particle': f'{_N}nail_pin'}
    return {'parent': 'minecraft:block/block', 'textures': {**tex, 'thread': f'{_N}nail_thread', 'cracks': f'{_N}nail_cracks'} if holds else tex, 'elements': els}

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
    if grade == 'double':
        # its other head, a little way under the first; when it is all the way in, that one lies on the ground
        low = max(0.0, top - 3.6)
        els.append(box([3.5, low, 3.5], [12.5, low + 1.6, 12.5], {**{d: face('#nail', [8, 0, 16, 1.6]) for d in ('north', 'south', 'east', 'west')}, 'up': face('#nail', [8, 3, 16, 11]), 'down': face('#nail', [8, 11, 16, 16])}))
    if grade == 'cockerel':
        # what a cock has on its head, and in the middle of its face
        # (its sheet has the front of it on the left; and there are its eyes, which are open as long as the moon hangs by it)
        comb = lambda u, v, w_, h_: face('#comb', [u, v, u + w_, v + h_])
        eye = 8 if holds else 0
        els[-1]['faces'].update(west=comb(eye, 12, 8, 2.5), east=face('#comb', [eye + 8, 12, eye, 14.5]))
        els.append(box([7.5, top + 2.5, 4.5], [8.5, top + 5.5, 11.5], {'west': comb(0, 0, 7, 3), 'east': face('#comb', [7, 0, 0, 3]), 'up': comb(0, 4, 1, 7), 'north': comb(2, 4, 1, 3), 'south': comb(4, 4, 1, 3)}))
        els.append(box([7, top + 0.2, 2.5], [9, top + 1.7, 4], {'north': comb(8, 0, 2, 1.5), 'up': comb(8, 2, 2, 1.5), 'down': comb(8, 4, 2, 1.5), 'east': comb(11, 0, 1.5, 1.5), 'west': comb(11, 0, 1.5, 1.5)}))
    if holds:
        els += _held(5.6, 10.4, top - 2.0, top - 0.4) if grade != 'double' else _held(5.6, 10.4, max(1.7, top - 1.9), top - 0.1)
    if depth == 0:
        _leans(els)
    tex = {'nail': f'{_N}nail_{grade}', 'crown': f'{_N}nail_{grade}' + ('_eye' if grade == 'sleepless' and holds else ''), 'thread': f'{_N}nail_thread', 'cracks': f'{_N}nail_cracks', 'particle': f'{_N}nail_{grade}'}
    if grade == 'cockerel':
        tex['comb'] = f'{_N}nail_comb'
    if not holds:
        del tex['thread'], tex['cracks']
    return {'parent': 'minecraft:block/block', 'textures': tex, 'elements': els}

for _g in _NAILS:
    _states = {}
    for _d in range(4):
        for _h in (False, True):
            _name = f'nail_{_g}_{_d}' + ('_holds' if _h else '')
            if not (_h and _d == 0):
                w(f'{A}/models/block/{_name}.json', _pin_model(_d, _h) if _g == 'pin' else _nail_model(_g, _d, _h))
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
tag('entity_types', M, 'bosses', [f'{M}:{_b}' for _b in ('night_terror', 'dream_eater', 'hotel_manager', 'deep_insomnia', 'bed_bogey', 'quiet_cockerel')])

# what each is made after; the trophy stays with its owner (item/KeepsTrophyRecipe)
_AFTER = {'bad': 'nightmare_trophy', 'midnight': 'terror_trophy', 'pin': 'bogey_trophy', 'eater': 'eater_trophy', 'double': 'double_trophy', 'thirteenth': 'manager_trophy', 'sleepless': 'deep_folded', 'cockerel': 'cockerel_trophy'}
for _g in _NAILS:
    tag('items', M, f'trophies/{_g}', [f'{M}:{_AFTER[_g]}'])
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
_after('pin', ['VTV', 'RIR', ' O '], {'R': 'minecraft:red_dye', 'I': 'minecraft:iron_block', 'O': f'{M}:reinforced_onirite'})
_after('double', ['VTV', 'IOI', ' V '], {'I': 'minecraft:iron_block', 'O': f'{M}:reinforced_onirite'})
_after('thirteenth', ['VTV', 'OGO', ' V '], {'G': 'minecraft:gold_block', 'O': f'{M}:reinforced_onirite'})
_after('cockerel', ['VTV', 'OCO', ' V '], {'C': 'minecraft:copper_block', 'O': f'{M}:reinforced_onirite'})
_after('sleepless', ['VTV', 'ODO', 'V V'], {'D': 'minecraft:diamond', 'O': f'{M}:reinforced_onirite'})

# what is kept of the last ones of the chapters beside the way: each is a block that looks at whoever has set it down, and a thing one can keep in one's own dream
from trophies import KEPT as _KEPT, kept as _kept
for _n in _KEPT:
    _p, _item, _more = _kept(_n)
    _tex = {'t': f'{_N}{_n}', 'particle': f'{_N}{_n}'}
    w(f'{A}/models/block/{_n}.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': _tex, 'elements': _p})
    for _m, _els in _more.items():
        w(f'{A}/models/block/{_n}_{_m}.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': _tex, 'elements': _els})
    w(f'{A}/models/item/{_n}.json', dict({'parent': 'minecraft:block/block', 'textures': _tex, 'elements': _item[0]}, display=_item[1]))
    _keys = {'manager_trophy': ['still=true', 'still=false'], 'bogey_trophy': ['ready=true', 'ready=false']}.get(_n, [''])
    _model = lambda k: _N + _n + ('_tired' if k == 'ready=false' else '')
    w(f'{A}/blockstates/{_n}.json', {'variants': {f'facing={_d}' + (',' + _k if _k else ''): dict({'model': _model(_k)}, **({'y': _y} if _y else {})) for _k in _keys for _d, _y in ROT.items()}})
    block_self(_n)
_add_tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:manager_trophy', f'{M}:bogey_trophy'])
