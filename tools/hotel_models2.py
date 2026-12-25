"""Models and states of the blocks of the floors above the twentieth number. Run by hotel_data.py after hotel_models.py, in its names: what is turned over is made out of what that one has written."""

# ================================================================================================ turned over: the same thing about the way it looks, so that it stands on the ceiling
from hotel_kit import TURNED, FLOATING
_FLIP = {'east': 'west', 'west': 'east', 'ne': 'nw', 'nw': 'ne', 'se': 'sw', 'sw': 'se'}

def _over(v):
    """One way of laying a model, turned half a turn about the axis that runs from north to south."""
    if isinstance(v, list):
        return [_over(q) for q in v]
    o = dict(v)
    assert not o.get('x'), v
    y = (180 - o.pop('y', 0)) % 360
    o['x'] = 180
    if y:
        o['y'] = y
    return o

def _other(k, val):
    return (_FLIP.get(k, k), _FLIP.get(val, val) if k == 'facing' else val)

def turned(name, to=None, model=None):
    s = json.load(open(f'{A}/blockstates/hotel_{name}.json', encoding='utf-8'))
    def lay(v):
        v = _over(v)
        if model:
            for q in v if isinstance(v, list) else [v]:
                q['model'] = model(q['model'])
        return v
    if 'variants' in s:
        out = {}
        for key, v in s['variants'].items():
            ps = dict(kv.split('=') for kv in key.split(',')) if key else {}
            out[','.join('='.join(_other(k, q)) for k, q in ps.items())] = lay(v)
        hstate(to or f'turned_{name}', {'variants': out})
    else:
        parts = []
        for p in s['multipart']:
            q = {'apply': lay(p['apply'])}
            if 'when' in p:
                q['when'] = dict(_other(k, v) for k, v in p['when'].items())
            parts.append(q)
        hstate(to or f'turned_{name}', {'multipart': parts})

for _n in TURNED:
    turned(_n)
for c in HD:
    turned(f'runner_{c}', f'turned_runner_{c}'); turned(f'laid_{c}', f'turned_laid_{c}')

# ---- what floats under the high water: its head hangs out of it, half a block lower than what stands on a ceiling. (Turned over, up is down: so its boxes go half a block up.)
def _raise(model):
    """The same model with its boxes half a block higher; written once, and named after the first."""
    n = model.split('/hotel_')[1]
    path = f'{A}/models/block/hotel_{n}.json'
    m = json.load(open(path, encoding='utf-8'))
    if 'elements' in m:
        m['elements'] = _moved2(m['elements'], 8)
    elif m.get('parent', '').startswith(f'{M}:'):
        m['parent'] = _raise(m['parent'])
    hmodel('float_' + n, m)
    return _T('float_' + n)
def _moved2(els, by):
    out = []
    for e in els:
        o = json.loads(json.dumps(e))
        o['from'][1] += by; o['to'][1] += by
        if 'rotation' in o:
            o['rotation']['origin'][1] += by
        for f in o['faces'].values():
            f.pop('cullface', None)
        out.append(o)
    return out
for _n in FLOATING:
    # either its head hangs out of the water, or it has sunk, and stands on the ceiling
    turned(_n, f'float_{_n}', _raise)
    _up = json.load(open(f'{A}/blockstates/hotel_float_{_n}.json', encoding='utf-8'))['variants']
    _down = json.load(open(f'{A}/blockstates/hotel_turned_{_n}.json', encoding='utf-8'))['variants']
    hstate(f'float_{_n}', {'variants': {**{k + ',deep=false': v for k, v in _up.items()}, **{k + ',deep=true': v for k, v in _down.items()}}})

# ================================================================================================ the carpet that goes on up a wall. Facing: where the wall is; to the north of the block when it is not turned
_CL = {
    'field': [([4, 0, 0], [12, 16, 1], 'f', [4, 0, 12, 16])],
    'left_open': [([0, 0, 0], [4, 8, 1], 'e', [0, 4, 4, 12]), ([0, 8, 0], [4, 16, 1], 'e', [0, 4, 4, 12])], 'left_joined': [([0, 0, 0], [4, 16, 1], 'f', [0, 0, 4, 16])],
    'right_open': [([12, 0, 0], [16, 8, 1], 'e', [12, 4, 16, 12]), ([12, 8, 0], [16, 16, 1], 'e', [12, 4, 16, 12])], 'right_joined': [([12, 0, 0], [16, 16, 1], 'f', [12, 0, 16, 16])],
}
def _climb(k, els, foot=0):
    """foot: 1 the piece on the floor that leads to the wall, 2 the one on the ceiling that leads away from it."""
    out = []
    for a, b, tex, uv in els:
        if not foot:
            f = {'south': {'texture': '#' + tex, 'uv': uv}, 'north': {'texture': '#f', 'uv': [16 - b[0], 0, 16 - a[0], b[1] - a[1]]}}
            if k.startswith('left_open'):
                f['west'] = {'texture': '#e', 'uv': [0, 4, 1, 12]}
            if k.startswith('right_open'):
                f['east'] = {'texture': '#e', 'uv': [0, 4, 1, 12]}
            out.append({'from': a, 'to': b, 'faces': f})
        else:
            y0, y1 = (0, 1) if foot == 1 else (15, 16)
            side = 'up' if foot == 1 else 'down'
            f = {side: {'texture': '#' + tex, 'uv': uv}}
            if k.startswith('left_open'):
                f['west'] = {'texture': '#e', 'uv': [4, 0, 12, 1]}
            if k.startswith('right_open'):
                f['east'] = {'texture': '#e', 'uv': [4, 0, 12, 1]}
            out.append({'from': [a[0], y0, a[1]], 'to': [b[0], y1, b[1]], 'faces': f})
    return out
for k, els in _CL.items():
    for foot, label in ((0, ''), (1, '_foot'), (2, '_head')):
        hmodel(f'climb_{k}{label}', {'parent': 'minecraft:block/block', 'elements': _climb(k, els, foot)})
        for c in HD:
            hmodel(f'climb_{k}{label}_{c}', {'parent': _T(f'climb_{k}{label}'), 'textures': {'particle': _T('runner_' + c), 'f': _T('runner_' + c), 'e': _T(f'runner_{c}_edge')}})
for c in HD:
    parts = []
    for d, y in HROT.items():
        for label, when in (('', {}), ('_foot', {'bend': 'foot'}), ('_head', {'bend': 'head'})):
            parts.append({'when': {'facing': d, **when}, 'apply': variant(f'climb_field{label}_{c}', y)})
            for side in ('left', 'right'):
                for on, look in (('true', 'joined'), ('false', 'open')):
                    parts.append({'when': {'facing': d, side: on, **when}, 'apply': variant(f'climb_{side}_{look}{label}_{c}', y)})
    hstate(f'climb_{c}', {'multipart': parts})

# ================================================================================================ the door that has a fellow: like the other doors, in its own wood
_leaves = {}
for _part in ('bottom', 'top'):
    for _side in ('left', 'right'):
        for _o in ('', '_open'):
            hmodel(f'door_through_{_part}_{_side}{_o}', {'parent': f'minecraft:block/door_{_part}_{_side}{_o}', 'render_type': 'minecraft:cutout', 'textures': {'bottom': _T('door_through_bottom'), 'top': _T('door_through_top')}})
for _d, _y in {'east': 0, 'south': 90, 'west': 180, 'north': 270}.items():
    for _half, _part in (('lower', 'bottom'), ('upper', 'top')):
        for _hinge in ('left', 'right'):
            for _o in (False, True):
                _leaves[f'facing={_d},half={_half},hinge={_hinge},open={str(_o).lower()}'] = variant(f'door_through_{_part}_{_hinge}' + ('_open' if _o else ''), _y if not _o else (_y + (90 if _hinge == 'left' else 270)) % 360)
hstate('through_door', {'variants': _leaves})

# ================================================================================================ sheets, water, drops
multi('sheet', [({'height': 'top|single'}, 'sheet_line')] + [(dict(color=c, **q), f'sheet_{k}_{c}') for c in HD for q, k in (
    ({'parted': 'false', 'height': 'top|middle'}, 'whole'), ({'parted': 'false', 'height': 'bottom|single'}, 'hem'), ({'parted': 'true', 'height': 'top|middle'}, 'apart'), ({'parted': 'true', 'height': 'bottom|single'}, 'apart_hem'))])
hstate('linen', {'variants': {f'facing={d},color={c}': [variant(f'linen_{k}_{c}', y) for k in 'abc'] for c in HD for d, y in HROT.items()}})
hmodel('high_water', {'textures': {'particle': 'minecraft:block/water_still'}}); hstate('high_water', {'variants': {'rod=0': variant('high_water'), 'rod=1': variant('water_rod'), 'rod=2': variant('water_rod_end')}})
one('drop')
hstate('drizzle', {'variants': {'': [variant(f'drizzle_{k}', y) for k in 'abc' for y in (0, 90, 180, 270)]}})

# ================================================================================================ the garden
cube('garden_glass'); one('garden_glass')
hstate('ivy', {'variants': {f'facing={d},bloom={b}': [variant(f'ivy_{k}', y) for k in ks] for d, y in HROT.items() for b, ks in (('false', ('thick', 'thick', 'thin')), ('true', ('bloom', 'bloom', 'thick')))}})
hstate('bud', facings([(f'size={n}', f'bud_{k}') for n, k in enumerate(('small', 'middle', 'large'))]))

# ================================================================================================ the picture and what is in it
hmodel('gilt', {'parent': 'minecraft:block/cube_column', 'textures': {'side': _T('gilt'), 'end': _T('gilt_end')}})
hmodel('gilt_flat', {'parent': 'minecraft:block/cube_column_horizontal', 'textures': {'side': _T('gilt'), 'end': _T('gilt_end')}})
hstate('gilt', {'variants': {'axis=y': variant('gilt'), 'axis=z': {'model': _T('gilt_flat'), 'x': 90}, 'axis=x': {'model': _T('gilt_flat'), 'x': 90, 'y': 90}}})
for n in range(20):
    # only its face to the north is painted on; behind it is raw cloth
    hmodel(f'canvas_{n}', {'parent': 'minecraft:block/block', 'textures': {'t': _T(f'canvas_{n}'), 'b': _T('paint_ceiling'), 'particle': _T(f'canvas_{n}')}, 'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {
        d: {'texture': '#t' if d in ('north', 'south') else '#b', 'uv': [0, 0, 16, 16], 'cullface': d} for d in ('north', 'south', 'east', 'west', 'up', 'down')}}]})
hstate('canvas', {'variants': {f'at={n}': variant(f'canvas_{n}') for n in range(20)}})
for n in ('paint_wall', 'paint_panel', 'paint_floor', 'paint_carpet', 'paint_ceiling'):
    cube(n); one(n)
hstate('flat', facings([(f'what={n}', f'flat_{n}') for n in range(6)]))
