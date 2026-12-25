# The nest of the Eater of Dreams (1.2.2): stone with bites out of it in five ways, wattle, the ends of its withies, matted fleece, teeth that grow thicker towards their root.
# Pictures: tex18.py. Run from gen_data.py after the data of everything else, before the names are written.
_N = f'{M}:block/'
def _add_tag(kind, ns, name, values):
    p = f'{D}/{ns}/tags/{kind}/{name}.json'
    had = json.load(open(p, encoding='utf-8'))['values'] if os.path.exists(p) else []
    tag(kind, ns, name, had + [v for v in values if v not in had])
_add_tag('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:nest_fang'])
_add_tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:nest_wattle', f'{M}:nest_twigs'])
_add_tag('blocks', 'minecraft', 'mineable/hoe', [f'{M}:matted_dream'])
_add_tag('blocks', 'minecraft', 'dampens_vibrations', [f'{M}:matted_dream'])
for _b in ('nest_wattle', 'nest_twigs', 'matted_dream', 'nest_fang'):
    block_self(_b)

for _k in range(1, 5):
    w(f'{A}/models/block/gnawed_dreamstone_{_k}.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{_N}gnawed_dreamstone_{_k}'}})
w(f'{A}/blockstates/gnawed_dreamstone.json', {'variants': {'': [{'model': f'{_N}gnawed_dreamstone', 'weight': 3}, {'model': f'{_N}gnawed_dreamstone_1', 'weight': 3}, {'model': f'{_N}gnawed_dreamstone_2', 'weight': 3},
                                                              {'model': f'{_N}gnawed_dreamstone_3', 'weight': 4}, {'model': f'{_N}gnawed_dreamstone_4', 'weight': 6}]}})
for _k in range(4):
    _s = f'_{_k}' if _k else ''
    w(f'{A}/models/block/matted_dream{_s}.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{_N}matted_dream{_s}'}})
w(f'{A}/blockstates/matted_dream.json', {'variants': {'': [{'model': f'{_N}matted_dream' + (f'_{_k}' if _k else '')} for _k in range(4)]}})
w(f'{A}/models/item/matted_dream.json', {'parent': f'{_N}matted_dream'})
for _k in range(3):
    _s = f'_{_k}' if _k else ''
    w(f'{A}/models/block/nest_wattle{_s}.json', {'parent': 'minecraft:block/cube_column', 'textures': {'side': f'{_N}nest_wattle{_s}', 'end': f'{_N}nest_wattle_top'}})
w(f'{A}/blockstates/nest_wattle.json', {'variants': {'': [{'model': f'{_N}nest_wattle', 'weight': 6}, {'model': f'{_N}nest_wattle_1'}, {'model': f'{_N}nest_wattle_2', 'weight': 5}]}})
w(f'{A}/models/item/nest_wattle.json', {'parent': f'{_N}nest_wattle'})

# which way a thing that points up is turned to point another way
_POINT = {'up': [{'y': _y} for _y in (0, 90, 180, 270)], 'down': [{'x': 180, 'y': _y} for _y in (0, 90, 180, 270)], 'north': [{'x': 90}], 'south': [{'x': 90, 'y': 180}], 'east': [{'x': 90, 'y': 90}], 'west': [{'x': 90, 'y': 270}]}

# a tooth: every length of it is two or more boxes, the upper ones leaning a little
def _length(steps, first, last):
    """steps: from, to, how wide, how far it leans. The faces between two steps are seen from above."""
    out = []
    for i, (y0, y1, wide, lean) in enumerate(steps):
        a, b = [8 - wide / 2 + lean, y0, 8 - wide / 2], [8 + wide / 2 + lean, y1, 8 + wide / 2]
        f = {d: face('#side', seen(d, [max(0, a[0]), a[1], a[2]], [min(16, b[0]), b[1], b[2]])) for d in ('north', 'south', 'east', 'west')}
        f['up'] = face('#side' if not (last and i == len(steps) - 1) else '#end', [a[0], 16 - y1, b[0], min(16, 16 - y1 + wide)] if not (last and i == len(steps) - 1) else [a[0], a[2], b[0], b[2]])
        if i == 0 and first:
            f['down'] = face('#end', [a[0], a[2], b[0], b[2]])
        out.append(box(a, b, f))
    return out
_FANG = {'root': [(0, 16, 16, 0)], 'base': [(0, 9, 14, 0), (9, 16, 12, 0)], 'middle': [(0, 9, 10, 0), (9, 16, 8, 0)], 'tip': [(0, 5, 7, 0), (5, 9, 5, 0.5), (9, 12, 4, 1), (12, 15, 2, 1.5), (15, 16, 1, 2)]}
_states = {}
for _t, _steps in _FANG.items():
    w(f'{A}/models/block/nest_fang_{_t}.json', {'parent': 'minecraft:block/block', 'textures': {'side': f'{_N}nest_fang_{_t}', 'end': f'{_N}nest_fang_end', 'particle': f'{_N}nest_fang_{_t}'}, 'elements': _length(_steps, True, _t != 'tip')})
    for _d, _turns in _POINT.items():
        _states[f'facing={_d},thick={_t}'] = [dict({'model': f'{_N}nest_fang_{_t}'}, **{k: v for k, v in q.items() if v}) for q in (_turns if _t == 'tip' else _turns[:1])]
w(f'{A}/blockstates/nest_fang.json', {'variants': _states})
# in the hand: a whole one
_whole = []
for _y0, _y1, _wide, _lean, _tex in ((0, 4, 9, 0, 'b'), (4, 8, 7, 0, 'm'), (8, 11, 5, 0.5, 'm'), (11, 14, 3, 1, 't'), (14, 16, 1.5, 1.5, 't')):
    _a, _b = [8 - _wide / 2 + _lean, _y0, 8 - _wide / 2], [8 + _wide / 2 + _lean, _y1, 8 + _wide / 2]
    _f = {d: face('#' + _tex, seen(d, _a, _b)) for d in ('north', 'south', 'east', 'west')}
    _f['up'] = face('#' + _tex, [_a[0], 2, _b[0], 2 + _wide])
    if _y0 == 0:
        _f['down'] = face('#end', [_a[0], _a[2], _b[0], _b[2]])
    _whole.append(box(_a, _b, _f))
w(f'{A}/models/item/nest_fang.json', {'parent': 'minecraft:block/block', 'textures': {'b': f'{_N}nest_fang_base', 'm': f'{_N}nest_fang_middle', 't': f'{_N}nest_fang_tip', 'end': f'{_N}nest_fang_end', 'particle': f'{_N}nest_fang_base'}, 'elements': _whole})

# ends of withies: each a stick with a joint in it, leaning out from a common foot
def _twig(x, z, long, thick, axis, angle, strip, bend=0.0):
    out = []
    a, b = [x - thick / 2, 0, z - thick / 2], [x + thick / 2, long, z + thick / 2]
    f = {d: face('#twig', [strip * 2, max(0, 16 - long), strip * 2 + thick, 16]) for d in ('north', 'south', 'east', 'west')}
    f['up'] = face('#twig', [strip * 2, 0, strip * 2 + thick, thick])
    e = box(a, b, f)
    e['rotation'] = {'origin': [x, 0, z], 'axis': axis, 'angle': angle}
    out.append(e)
    return out
_TWIGS = [
    [(6, 7, 15, 1.6, 'x', 18, 0), (10, 9, 12, 1.4, 'z', -26, 1), (8, 11, 14, 1.2, 'x', -30, 2), (5, 10, 10, 1.4, 'z', 34, 3), (11, 6, 9, 1.2, 'z', -44, 4), (8, 5, 8, 1.2, 'x', 42, 5)],
    [(8, 8, 16, 1.8, 'z', -9, 1), (6, 6, 11, 1.4, 'z', 30, 0), (10, 11, 12, 1.4, 'x', -24, 4), (11, 8, 8, 1.2, 'z', -40, 2), (7, 11, 9, 1.2, 'x', -44, 6)],
    [(7, 9, 13, 1.6, 'z', 22, 2), (9, 7, 15, 1.4, 'x', 14, 3), (10, 10, 10, 1.4, 'z', -34, 0), (6, 6, 9, 1.2, 'x', 38, 5), (9, 12, 8, 1.2, 'x', -40, 1), (5, 8, 7, 1.0, 'z', 46, 7)]]
_v = {_d: [] for _d in _POINT}
for _k, _sticks in enumerate(_TWIGS):
    _n = 'nest_twigs' + (f'_{_k}' if _k else '')
    w(f'{A}/models/block/{_n}.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': {'twig': f'{_N}nest_twigs', 'particle': f'{_N}nest_twigs'}, 'elements': [e for s in _sticks for e in _twig(*s)]})
    for _d, _turns in _POINT.items():
        _v[_d] += [dict({'model': _N + _n}, **{k: v for k, v in q.items() if v}) for q in _turns]
w(f'{A}/blockstates/nest_twigs.json', {'variants': {f'facing={_d}': _l for _d, _l in _v.items()}})
w(f'{A}/models/item/nest_twigs.json', {'parent': f'{_N}nest_twigs'})

_NEST_NAMES = {'nest_wattle': ('Nest Wattle', 'Плетень гнезда'), 'nest_twigs': ('Nest Twigs', 'Прутья гнезда'), 'matted_dream': ('Matted Dream', 'Лежалый сон'), 'nest_fang': ('Nest Fang', 'Зуб гнезда')}
