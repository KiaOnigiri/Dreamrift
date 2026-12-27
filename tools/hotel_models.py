"""Writes models and block states of the hotel's blocks. Run by hotel_data.py (w, A, M in its names), or alone: python3 tools/hotel_models.py"""
import json, os, sys
_here = os.path.dirname(os.path.abspath(__file__)) if '__file__' in globals() else _HOTEL_TOOLS
sys.path.insert(0, _here)
import importlib
import hotel_pieces as HP
if 'w' not in globals():
    M = 'dreamrift'
    A = os.path.join(_here, '..', 'src', 'main', 'resources', 'assets', M)
    def w(path, obj):
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, 'w', encoding='utf-8') as f:
            json.dump(obj, f, ensure_ascii=False, indent=1); f.write('\n')
HD = HP.DYES
HROT = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
_T = lambda n: f'{M}:block/hotel_{n}'

def hmodel(name, obj):
    # (the game throws a model away whole when one of its boxes reaches further than a block beyond its own)
    assert all(-16 <= v <= 32 for e in obj.get('elements', ()) for v in e['from'] + e['to']), name
    w(f'{A}/models/block/hotel_{name}.json', obj)
def hitem(name, obj):
    w(f'{A}/models/item/hotel_{name}.json', obj)
def hstate(name, obj):
    w(f'{A}/blockstates/hotel_{name}.json', obj)
def variant(m, y=0, **kw):
    v = {'model': _T(m)}
    if y:
        v['y'] = y
    v.update(kw)
    return v

# how a thing is held and shown in the pockets
DISPLAY = {
    'gui': {'rotation': [30, 225, 0], 'translation': [0, 0, 0], 'scale': [0.625, 0.625, 0.625]},
    'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': [0.25, 0.25, 0.25]},
    'fixed': {'rotation': [0, 180, 0], 'translation': [0, 0, 0], 'scale': [0.5, 0.5, 0.5]},
    'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.375, 0.375, 0.375]},
    'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 0, 0], 'scale': [0.40, 0.40, 0.40]},
    'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [0, 0, 0], 'scale': [0.40, 0.40, 0.40]},
}
PIECES = {}
def pieces():
    """One model for every piece; for those that come in every dye, a model without a picture and sixteen that name one."""
    for n, (f, kw, dyed) in HP.ALL.items():
        p = HP.make(n, 'red' if dyed else None)
        PIECES[n] = p
        o = {'parent': 'minecraft:block/block', 'elements': p.els}
        if p.cutout:
            o['render_type'] = 'minecraft:cutout'
        if dyed:
            hmodel(n, o)
            for c in HD:
                hmodel(f'{n}_{c}', {'parent': _T(n), 'textures': {'t': _T(f'{n}_{c}'), 'particle': _T(f'{n}_{c}')}})
        else:
            hmodel(n, {**o, 'textures': {'t': _T(n), 'particle': _T(n)}})

def facings(make):
    """make(facing) is not asked for: the same model turned to the four sides. make: list of (key, model)."""
    out = {}
    for key, m in make:
        for d, y in HROT.items():
            out[f'facing={d}' + (',' + key if key else '')] = variant(m, y)
    return {'variants': out}

pieces()
hstate('nightstand', facings([('open=false', 'nightstand_closed'), ('open=true', 'nightstand_open')]))
hstate('dresser', facings([('open=false', 'dresser_closed'), ('open=true', 'dresser_open')]))
hstate('wardrobe', facings([(f'half={h},open={o}', f'wardrobe_{h}' + ('_open' if o == 'true' else '')) for h in ('lower', 'upper') for o in ('true', 'false')]))
hstate('table', facings([('', 'table')]))
hstate('armchair', facings([(f'color={c},plaid={p}', f'armchair_{"plaid" if p == "true" else "plain"}_{c}') for c in HD for p in ('true', 'false')]))
hstate('banquette', facings([(f'color={c},part={p}', f'banquette_{p}_{c}') for c in HD for p in ('single', 'left', 'middle', 'right')]))
hstate('bed', facings([(f'color={c},part={p},occupied={o}', f'bed_{p}' + ('_slept' if o == 'true' and p == 'head' else '') + f'_{c}') for c in HD for p in ('head', 'foot') for o in ('true', 'false')]))

# ---- cloth
def multi(name, parts):
    """parts: (conditions, model); turned to the four sides."""
    out = []
    for when, m in parts:
        for d, y in HROT.items():
            out.append({'when': {'facing': d, **when}, 'apply': variant(m, y)})
    hstate(name, {'multipart': out})
multi('curtain', [(dict(color=c, **q), f'curtain_{k}_{c}') for c in HD for q, k in (
    ({'open': 'false', 'height': 'top|middle'}, 'shut'), ({'open': 'false', 'height': 'bottom|single'}, 'shut_hem'),
    ({'open': 'true', 'part': 'left|single', 'height': 'top|middle'}, 'left'), ({'open': 'true', 'part': 'left|single', 'height': 'bottom|single'}, 'left_hem'),
    ({'open': 'true', 'part': 'right|single', 'height': 'top|middle'}, 'right'), ({'open': 'true', 'part': 'right|single', 'height': 'bottom|single'}, 'right_hem'),
    ({'height': 'top|single'}, 'pelmet'))])
hstate('portiere', facings([(f'color={c},half={h}', f'portiere_{h}_{c}') for c in HD for h in ('lower', 'upper')]))
# ---- light
lit = lambda n: facings([('lit=true', n + '_lit'), ('lit=false', n + '_unlit')])
hstate('table_lamp', facings([(f'color={c},lit={l}', f'table_lamp_{"lit" if l == "true" else "unlit"}_{c}') for c in HD for l in ('true', 'false')]))
hstate('sconce', lit('sconce')); hstate('door_lamp', lit('door_lamp'))
hstate('chandelier', {'variants': {'lit=true': variant('chandelier_lit'), 'lit=false': variant('chandelier_unlit')}})
# the flames in the grate are those of the campfire
_h = PIECES['hearth_lit']
def flame(a, b, sides):
    return {'from': a, 'to': b, 'shade': False, 'faces': {s: {'texture': '#fire', 'uv': [0, 0, 16, 16] if i == 0 else [16, 0, 0, 16]} for i, s in enumerate(sides)}}
hmodel('hearth_lit', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {'t': _T('hearth_lit'), 'particle': _T('hearth_lit'), 'fire': 'minecraft:block/campfire_fire'},
    'elements': _h.els + [flame([0.5, 5, 7.5], [15.5, 20, 7.5], ('north', 'south')), flame([0.5, 5, 11.4], [15.5, 20, 11.4], ('north', 'south')), flame([8, 5, 2.5], [8, 20, 15.5], ('west', 'east'))]})
hstate('hearth', lit('hearth'))
# ---- on and by the walls
for n in ('radiator', 'mirror', 'umbrella_stand'):
    hstate(n, facings([('', n)]))
for n in ('coat_rack', 'plant'):
    hstate(n, facings([('half=lower', n + '_lower'), ('half=upper', n + '_upper')]))

# ---- walls and floors
def cube(name, tex=None):
    hmodel(name, {'parent': 'minecraft:block/cube_all', 'textures': {'all': _T(tex or name)}})
def one(name, m=None):
    hstate(name, {'variants': {'': variant(m or name)}})
WOODS_ = ['mahogany', 'walnut', 'cream', 'navy']
for p in ('damask', 'stripe', 'sprig', 'lozenge', 'fan', 'moth'):
    for c in HD:
        n = f'wallpaper_{p}_{c}'
        cube(n); cube(n + '_torn')
        hstate(n, {'variants': {'torn=false': variant(n), 'torn=true': variant(n + '_torn')}})
for x in WOODS_:
    hmodel('panel_' + x, {'parent': 'minecraft:block/cube_column', 'textures': {'side': _T('panel_' + x), 'end': _T('wood_' + x)}}); one('panel_' + x)
for n in ('parquet_light', 'parquet_dark', 'parquet_star', 'tiles', 'tiles_green', 'plaster', 'ceiling', 'velvet'):
    cube(n); one(n)
hmodel('column', {'parent': 'minecraft:block/cube_column', 'textures': {'side': _T('column'), 'end': _T('column_end')}})
hmodel('column_flat', {'parent': 'minecraft:block/cube_column_horizontal', 'textures': {'side': _T('column'), 'end': _T('column_end')}})
hstate('column', {'variants': {'axis=y': variant('column'), 'axis=z': {'model': _T('column_flat'), 'x': 90}, 'axis=x': {'model': _T('column_flat'), 'x': 90, 'y': 90}}})

# ---- doors: the game's own frames of a door, in the hotel's woods. The leaf itself is drawn by hand while it swings (client), from the same models
for x in WOODS_:
    for part in ('bottom', 'top'):
        for side in ('left', 'right'):
            for o in ('', '_open'):
                hmodel(f'door_{x}_{part}_{side}{o}', {'parent': f'minecraft:block/door_{part}_{side}{o}', 'render_type': 'minecraft:cutout', 'textures': {'bottom': _T(f'door_{x}_bottom'), 'top': _T(f'door_{x}_top')}})
    var = {}
    turn = {'east': 0, 'south': 90, 'west': 180, 'north': 270}
    for d, y in turn.items():
        for half, part in (('lower', 'bottom'), ('upper', 'top')):
            for hinge in ('left', 'right'):
                for o in (False, True):
                    yy = y if not o else (y + (90 if hinge == 'left' else 270)) % 360
                    var[f'facing={d},half={half},hinge={hinge},open={str(o).lower()}'] = variant(f'door_{x}_{part}_{hinge}' + ('_open' if o else ''), yy)
    hstate('door_' + x, {'variants': var})

# ---- carpets: a middle, four sides, four corners, each by what lies beside it
_RUN = {
    'middle': ([4, 0, 4], [12, 1, 12], 'f', ()), 'side_open': ([4, 0, 0], [12, 1, 4], 'e', ('north',)), 'side_joined': ([4, 0, 0], [12, 1, 4], 'f', ()),
    'corner_out': ([0, 0, 0], [4, 1, 4], 'e', ('north', 'west')), 'corner_along': ([0, 0, 0], [4, 1, 4], 'along', ('north',)), 'corner_down': ([0, 0, 0], [4, 1, 4], 'down', ('west',)),
    'corner_in': ([0, 0, 0], [4, 1, 4], 'i', ()), 'corner_joined': ([0, 0, 0], [4, 1, 4], 'f', ())}
def _raised(n, a, b, up, open_):
    """The same piece of carpet, over the floor block that carries it: a hair lower, for the foot of a table is as thick as a carpet,
    and its open sides a hair inside, for there the light is taken from the block itself."""
    lo, hi = [a[0], 16, a[2]], [b[0], 16.95, b[2]]
    for s_ in open_:
        lo[2 if s_ == 'north' else 0] = 0.02
    return {'from': lo, 'to': hi, 'faces': {'up': up, **{s_: {'texture': '#e', 'uv': [4, 0, 4 + (b[0] - a[0] if s_ == 'north' else b[2] - a[2]), 1]} for s_ in open_}}}
for n, (a, b, k, open_) in _RUN.items():
    tex = {'f': '#f', 'e': '#e', 'i': '#i', 'along': '#e', 'down': '#e'}[k]
    uv = [a[0], a[2], b[0], b[2]]
    if k == 'along':
        uv = [4, 0, 8, 4]
    if k == 'down':
        uv = [0, 4, 4, 8]
    f = {'up': {'texture': tex, 'uv': uv}, 'down': {'texture': '#f', 'uv': [a[0], 16 - b[2], b[0], 16 - a[2]], 'cullface': 'down'}}
    for s_ in open_:
        f[s_] = {'texture': '#e', 'uv': [4, 0, 4 + (b[0] - a[0] if s_ == 'north' else b[2] - a[2]), 1]}
    hmodel('runner_' + n, {'parent': 'minecraft:block/thin_block', 'elements': [{'from': a, 'to': b, 'faces': f}]})
    hmodel('laid_' + n, {'parent': 'minecraft:block/block', 'elements': [_raised(n, a, b, f['up'], open_)]})
    for c in HD:
        for kind in ('runner', 'laid'):
            hmodel(f'{kind}_{n}_{c}', {'parent': _T(f'{kind}_{n}'), 'textures': {'particle': _T('runner_' + c), 'f': _T('runner_' + c), 'e': _T(f'runner_{c}_edge'), 'i': _T(f'runner_{c}_in')}})
_D, _C = ['north', 'east', 'south', 'west'], ['nw', 'ne', 'se', 'sw']
# (the floor that goes under a thing on a carpet: its boards, seen from the side at most; what is on top of it is the carpet)
hmodel('laid', {'parent': 'minecraft:block/block', 'textures': {'t': _T('parquet_dark'), 'particle': _T('parquet_dark')},
                'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {d: {'texture': '#t', 'uv': [0, 0, 16, 16], 'cullface': d} for d in ('down', 'north', 'south', 'east', 'west')}}]})
for kind, c in [(k, c) for k in ('runner', 'laid') for c in HD]:
    parts = [{'apply': variant(f'{kind}_middle_{c}')}] + ([{'apply': variant('laid')}] if kind == 'laid' else [])
    for r in range(4):
        n, w_, nw = _D[r], _D[(r + 3) % 4], _C[r]
        kw = {'uvlock': True} if r else {}
        ap = lambda m: variant(f'{kind}_{m}_{c}', r * 90, **kw)
        parts += [{'when': {n: 'false'}, 'apply': ap('side_open')}, {'when': {n: 'true'}, 'apply': ap('side_joined')},
                  {'when': {n: 'false', w_: 'false'}, 'apply': ap('corner_out')}, {'when': {n: 'false', w_: 'true'}, 'apply': ap('corner_along')}, {'when': {n: 'true', w_: 'false'}, 'apply': ap('corner_down')},
                  {'when': {n: 'true', w_: 'true', nw: 'false'}, 'apply': ap('corner_in')}, {'when': {n: 'true', w_: 'true', nw: 'true'}, 'apply': ap('corner_joined')}]
    hstate(f'{kind}_{c}', {'multipart': parts})
for c in HD:
    # a piece of it to hold: the whole tile with its border
    hmodel(f'runner_{c}', {'parent': 'minecraft:block/carpet', 'textures': {'wool': _T(f'runner_{c}_edge')}})

# ---- the pane with the rain on it: the game's own frames of a pane
_P = {'pane': _T('rain_pane'), 'edge': _T('rain_pane_top')}
for k in ('post', 'side', 'side_alt', 'noside', 'noside_alt'):
    hmodel('rain_pane_' + k, {'parent': f'minecraft:block/template_glass_pane_{k}', 'render_type': 'minecraft:translucent', 'textures': _P})
    # at night, in a wall with another room behind it: glass one does not see through, in four pictures that take turns
    for n in range(4):
        hmodel(f'rain_pane_night_{n}_{k}', {'parent': f'minecraft:block/template_glass_pane_{k}', 'textures': {'pane': _T(f'rain_pane_night_{n}'), 'edge': _T('rain_pane_top')}})
_v = lambda k, y=0: variant('rain_pane_' + k, y)
_n = lambda k, y=0: [variant(f'rain_pane_night_{n}_{k}', y) for n in range(4)]
_parts = []
for night, ap in (('false', _v), ('true', _n)):
    for side, on, part, y in ((None, None, 'post', 0), ('north', 'true', 'side', 0), ('east', 'true', 'side', 90), ('south', 'true', 'side_alt', 0), ('west', 'true', 'side_alt', 90),
                              ('north', 'false', 'noside', 0), ('east', 'false', 'noside_alt', 0), ('south', 'false', 'noside_alt', 90), ('west', 'false', 'noside', 270)):
        _parts.append({'when': {'night': night, **({side: on} if side else {})}, 'apply': ap(part, y)})
hstate('rain_pane', {'multipart': _parts})
for n in ['rain_pane'] + [f'rain_pane_night_{k}' for k in range(4)]:
    w(f'{A}/textures/block/hotel_{n}.png.mcmeta', {'animation': {'frametime': 2, 'interpolate': False}})
hmodel('void_floor', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:translucent', 'textures': {'t': _T('void_floor'), 'particle': _T('void_floor')}, 'elements': [
    {'from': [0, 14, 0], 'to': [16, 16, 16], 'shade': False, 'faces': {'up': {'texture': '#t', 'uv': [0, 0, 16, 16]}, 'down': {'texture': '#t', 'uv': [0, 0, 16, 16]},
     **{d: {'texture': '#t', 'uv': [0, 0, 16, 2], 'cullface': d} for d in ('north', 'south', 'east', 'west')}}}]})
one('void_floor')

# ---- mouldings along the foot and the head of a wall, and the mantelpiece. A profile is a stack of strips: (from, to, how deep, its row on the picture)
def strip(side, y0, y1, deep, v, lo, hi, tex='#t', plain=6, flat=None):
    """One strip along a wall; side: where the wall is. What is seen of it from above and from below is taken from the plain rows of its picture, or from one of its own (flat)."""
    h_ = y1 - y0
    plain = 0 if flat else plain
    end = lambda: {'texture': tex, 'uv': [0, v, deep, v + h_]}
    if side == 'south':
        a, b = [lo, y0, 16 - deep], [hi, y1, 16]
        f = {'north': {'texture': tex, 'uv': [16 - hi, v, 16 - lo, v + h_]}, 'up': {'texture': tex, 'uv': [lo, plain, hi, plain + deep]}, 'down': {'texture': tex, 'uv': [lo, plain, hi, plain + deep]}, 'east': end(), 'west': end()}
    elif side == 'east':
        a, b = [16 - deep, y0, lo], [16, y1, hi]
        f = {'west': {'texture': tex, 'uv': [lo, v, hi, v + h_]}, 'up': {'texture': tex, 'uv': [lo, plain, hi, plain + deep], 'rotation': 90}, 'down': {'texture': tex, 'uv': [lo, plain, hi, plain + deep], 'rotation': 90}, 'north': end(), 'south': end()}
    else:
        a, b = [0, y0, lo], [deep, y1, hi]
        f = {'east': {'texture': tex, 'uv': [16 - hi, v, 16 - lo, v + h_]}, 'up': {'texture': tex, 'uv': [lo, plain, hi, plain + deep], 'rotation': 90}, 'down': {'texture': tex, 'uv': [lo, plain, hi, plain + deep], 'rotation': 90}, 'north': end(), 'south': end()}
    f[side] = {'texture': tex, 'uv': [lo, v, hi, v + h_], 'cullface': side}                       # (its back, for when there is no wall)
    if flat:
        f['up']['texture'] = f['down']['texture'] = flat
    if y0 == 0:
        f['down']['cullface'] = 'down'
    if y1 == 16:
        f['up']['cullface'] = 'up'
    return {'from': a, 'to': b, 'faces': f}
PROFILE = {
    'skirting': [(0, 3, 2, 13), (3, 4, 1, 12)],
    'cornice': [(14, 16, 4, 0), (12, 14, 3, 2), (11, 12, 2, 4)],
    'mantel': [(14, 16, 13, 0), (12, 14, 11, 2), (10, 12, 9, 4), (8, 10, 7, 6)],          # (as deep as a lamp is wide, and as high as the block: things stand on it)
}
def trims(name, tex, flat=None):
    prof = PROFILE[name]
    more = {'p': _T(flat)} if flat else {}
    def run(side, lo, hi):                                               # (from where to where along the wall; it may hang on how deep the step is)
        return [strip(side, a, b, d, v, lo(d), hi(d), flat='#p' if flat else None) for a, b, d, v in prof]
    none, whole, short, deep = (lambda d: 0), (lambda d: 16), (lambda d: 16 - d), (lambda d: d)
    shapes = {
        'straight': run('south', none, whole),
        'inner_left': run('south', none, whole) + run('east', none, short),
        'inner_right': run('south', none, whole) + run('west', none, short),
        'outer_left': run('south', short, whole),
        'outer_right': run('south', none, deep),
    }
    for k, els in shapes.items():
        hmodel(f'{name}_{k}', {'parent': 'minecraft:block/block', 'elements': els})
    for t, label in tex:
        for k in shapes:
            hmodel(f'{name}{label}_{k}', {'parent': _T(f'{name}_{k}'), 'textures': {'t': _T(t), 'particle': _T(t)}}) if label else \
                hmodel(f'{name}_{k}', {'parent': 'minecraft:block/block', 'elements': shapes[k], 'textures': {'t': _T(t), 'particle': _T(t), **more}})
        hstate(name + label, facings([(f'shape={k}', f'{name}{label}_{k}') for k in shapes]))
trims('skirting', [(f'trim_{x}', f'_{x}') for x in WOODS_])
trims('cornice', [(f'trim_{x}', f'_{x}') for x in WOODS_])
trims('mantel', [('mantel', '')], flat='mantel_top')

# ---- the desk
def _f(tex, uv, cull=None, rot=None):
    o = {'texture': tex, 'uv': uv}
    if cull:
        o['cullface'] = cull
    if rot:
        o['rotation'] = rot
    return o
def counter(shape):
    sides = {'east': _f('#w', [0, 2, 14, 16]), 'west': _f('#w', [0, 2, 14, 16]), 'south': _f('#w', [0, 2, 16, 16]), 'down': _f('#w', [0, 0, 16, 14], 'down')}
    top = {d: _f('#top', [0, 14, 16, 16]) for d in ('north', 'south', 'east', 'west')}
    top['up'] = _f('#top', [0, 0, 16, 16], None, 180); top['down'] = _f('#w', [0, 0, 16, 16])
    t = {'from': [0, 14, 0], 'to': [16, 16, 16], 'faces': top}
    if shape == 'straight':
        return [{'from': [0, 0, 2], 'to': [16, 14, 16], 'faces': {'north': _f('#front', [0, 2, 16, 16]), **sides}}, t]
    if shape.startswith('outer'):
        left = shape == 'outer_left'                                     # the solid corner is south-east, the faces look north and west
        top['up'] = _f('#outer', [0, 0, 16, 16], None, None if left else 90)
        a, b = ([2, 0, 2], [16, 14, 16]) if left else ([0, 0, 2], [14, 14, 16])
        fr = {'north': _f('#front', [0, 2, 14, 16]) if left else _f('#front', [2, 2, 16, 16]), ('west' if left else 'east'): _f('#front', [2, 2, 16, 16]) if left else _f('#front', [0, 2, 14, 16]),
              ('east' if left else 'west'): _f('#w', [0, 2, 14, 16]), 'south': _f('#w', [0, 2, 14, 16]), 'down': _f('#w', [0, 0, 14, 14], 'down')}
        return [{'from': a, 'to': b, 'faces': fr}, t]
    left = shape == 'inner_left'
    top['up'] = _f('#inner', [0, 0, 16, 16], None, None if left else 90)
    return [{'from': [0, 0, 2], 'to': [16, 14, 16], 'faces': {'north': _f('#front', [0, 2, 16, 16]), **sides}},
            {'from': [2, 0, 0] if left else [0, 0, 0], 'to': [16, 14, 2] if left else [14, 14, 2], 'faces': {('west' if left else 'east'): _f('#front', [0, 2, 2, 16]), 'down': _f('#w', [0, 0, 14, 2], 'down'), 'north': _f('#w', [0, 2, 14, 16], 'north')}}, t]
SHAPES5 = ('straight', 'inner_left', 'inner_right', 'outer_left', 'outer_right')
for k in SHAPES5:
    hmodel('counter_' + k, {'parent': 'minecraft:block/block', 'elements': counter(k)})
    for x in WOODS_:
        hmodel(f'counter_{x}_{k}', {'parent': _T('counter_' + k), 'textures': {'front': _T('counter_' + x), 'top': _T('counter_top_' + x), 'outer': _T('counter_top_outer_' + x), 'inner': _T('counter_top_inner_' + x), 'w': _T('wood_' + x), 'particle': _T('wood_' + x)}})
for x in WOODS_:
    hstate('counter_' + x, facings([(f'shape={k}', f'counter_{x}_{k}') for k in SHAPES5]))

# ---- the rest of the furniture
for n in ('basin', 'key_rack', 'guest_book', 'booklets', 'clock', 'phone', 'dollhouse', 'lift_panel', 'lift_dial', 'plate'):
    hstate(n, facings([('', n)]))
for n in ('bath', 'piano'):
    # (a thing two blocks wide is never one block nor three; the states are there all the same, and look like its left piece)
    hstate(n, facings([(f'part={p}', n + ('_right' if p == 'right' else '_left')) for p in ('left', 'right', 'single', 'middle')]))
hstate('tea_set', facings([('full=true', 'tea_set_full'), ('full=false', 'tea_set_empty')]))
for n in ('small', 'medium', 'large'):
    hstate('suitcase_' + n, facings([('open=false', f'suitcase_{n}_closed'), ('open=true', f'suitcase_{n}_open')]))
hstate('bell', {'variants': {'powered=false': variant('bell_up'), 'powered=true': variant('bell_down')}})
hstate('vending', facings([(f'half={h},lit={l}', f'vending_{h}_{"lit" if l == "true" else "unlit"}') for h in ('lower', 'upper') for l in ('true', 'false')]))
hstate('radio', lit('radio'))
hstate('lift_door', facings([(f'half={h},open={o},part={p}', f'lift_door_{h}_{p if p in ("left", "right") else "left"}' + ('_open' if o == 'true' else '')) for h in ('lower', 'upper') for o in ('true', 'false') for p in ('left', 'right', 'single', 'middle')]))
hstate('picture', facings([(f'picture={n}', f'picture_{n}') for n in range(12)]))
