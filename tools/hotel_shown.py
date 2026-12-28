"""How the things of the hotel are shown in the hand, in a pocket and on the ground: the models of all its items. Run by hotel_data.py after hotel_models.py.
A piece of furniture is measured from the side the pocket shows it from, and made as large as its place allows, so that none is a crumb and none is cut."""
import math

def _rm(rx, ry, rz):
    a, b, c = (math.radians(v) for v in (rx, ry, rz))
    X = [[1, 0, 0], [0, math.cos(a), -math.sin(a)], [0, math.sin(a), math.cos(a)]]
    Y = [[math.cos(b), 0, math.sin(b)], [0, 1, 0], [-math.sin(b), 0, math.cos(b)]]
    Z = [[math.cos(c), -math.sin(c), 0], [math.sin(c), math.cos(c), 0], [0, 0, 1]]
    mul = lambda p, q: [[sum(p[i][k] * q[k][j] for k in range(3)) for j in range(3)] for i in range(3)]
    return mul(mul(X, Y), Z)

def _corners(els):
    out = []
    for e in els:
        a, b = e['from'], e['to']
        pts = [(x, y, z) for x in (a[0], b[0]) for y in (a[1], b[1]) for z in (a[2], b[2])]
        r = e.get('rotation')
        if r:
            t = math.radians(r['angle']); o = r['origin']; k = {'x': 0, 'y': 1, 'z': 2}[r['axis']]
            i, j = (k + 1) % 3, (k + 2) % 3
            q = []
            for p in pts:
                d = [p[n] - o[n] for n in range(3)]
                u, v = d[i] * math.cos(t) - d[j] * math.sin(t), d[i] * math.sin(t) + d[j] * math.cos(t)
                d[i], d[j] = u, v
                q.append(tuple(d[n] + o[n] for n in range(3)))
            pts = q
        out += pts
    return out

def shown(els, view=(30, 225, 0), most=1.35, room=15.0, wall=False):
    """The display of a model of these elements. wall: a thing that hangs on a wall is looked at from the front."""
    pts = _corners(els)
    if wall:
        view = (12, 205, 0)
    R = _rm(*view)
    q = [[sum(R[i][k] * (p[k] - 8.0) for k in range(3)) for i in range(3)] for p in pts]
    lo, hi = [min(v[i] for v in q) for i in range(3)], [max(v[i] for v in q) for i in range(3)]
    s = min(most, room / max(1e-3, hi[0] - lo[0]), room / max(1e-3, hi[1] - lo[1]))
    s = round(s, 4)
    mid = [round(-(lo[i] + hi[i]) / 2.0 * s, 3) for i in range(2)]
    size = max(max(p[i] for p in pts) - min(p[i] for p in pts) for i in range(3))
    low, mx, mz = min(p[1] for p in pts), sum((min(p[0] for p in pts), max(p[0] for p in pts))) / 2 - 8, sum((min(p[2] for p in pts), max(p[2] for p in pts))) / 2 - 8
    # in the hand a small thing is held as large as a block is, a large one no larger than two
    k = min(1.0, max(0.5, 11.0 / size)) if size > 11 else min(1.6, 11.0 / size)
    g = 0.25 * min(2.0, 16.0 / size) if size < 16 else 0.25 * 16.0 / size * 1.3
    h, f = round(0.375 * k * 1.15, 4), round(0.40 * k * 1.1, 4)
    # in a frame it is seen as in a pocket: the frame looks at a thing from the other side, and the whole of it stands before the leather
    s_f = round(min(1.2, s * 0.82), 4)
    up = lambda sc: round((8.0 - (low + min(size, 16) / 2.0)) * sc, 3)
    return {
        'gui': {'rotation': list(view), 'translation': [mid[0], mid[1], 0], 'scale': [s, s, s]},
        'ground': {'rotation': [0, 0, 0], 'translation': [0, round(3 + (8 - low) * g - 2, 3), 0], 'scale': [round(g, 4)] * 3},
        'fixed': {'rotation': [-view[0], (view[1] + 180) % 360, 0], 'translation': [round(-mid[0] / s * s_f, 3), round(mid[1] / s * s_f, 3), round(lo[2] * s_f * 0.95, 3)], 'scale': [s_f] * 3},
        'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [h] * 3},
        'thirdperson_lefthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [h] * 3},
        'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, up(f), 0], 'scale': [f] * 3},
        'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [0, up(f), 0], 'scale': [f] * 3},
        'head': {'rotation': [0, 0, 0], 'translation': [0, 14, 0], 'scale': [round(0.6 * k, 4)] * 3},
    }

def _moved(els, by, tex):
    """The same elements elsewhere, their picture under another name."""
    out = []
    for e in els:
        o = {'from': [round(e['from'][i] + by[i], 4) for i in range(3)], 'to': [round(e['to'][i] + by[i], 4) for i in range(3)],
             'faces': {s_: {**{k: v for k, v in f.items() if k != 'cullface'}, 'texture': tex if f['texture'] == '#t' else f['texture']} for s_, f in e['faces'].items()}}
        if 'rotation' in e:
            o['rotation'] = {**e['rotation'], 'origin': [e['rotation']['origin'][i] + by[i] for i in range(3)]}
        if 'shade' in e:
            o['shade'] = e['shade']
        out.append(o)
    return out

def whole(parts, squeeze=None):
    """One model out of several pieces, each at a place of its own: (piece, offset, dye). Elements may lie between -16 and 32."""
    els, tex = [], {}
    for i, (n, by, d) in enumerate(parts):
        k = 'abcde'[i]
        els += _moved(PIECES[n].els, by, '#' + k)
        tex[k] = _T(n + (f'_{d}' if d else ''))
    tex['particle'] = tex['a']
    return els, tex

def shows(name, parts, **kw):
    els, tex = whole(parts)
    hitem(name, {'gui_light': 'side', 'textures': tex, 'display': shown(els, **kw), 'elements': els})

def as_block(name, model=None, els=None, **kw):
    """An item that looks like its block. els: measured by, when it is not a full cube."""
    o = {'parent': _T(model or name)}
    if els is not None:
        o['display'] = shown(els, **kw)
    hitem(name, o)

COLOUR = f'{M}:color'
def dyed(name, make):
    """An item with a cloth: a model for every dye, and one that picks among them by the colour the stack has."""
    for i, d in enumerate(HD):
        make(f'{name}_{d}', d)
    hitem(name, {'parent': f'{M}:item/hotel_{name}_red', 'overrides': [{'predicate': {COLOUR: round(i / 16.0, 4)}, 'model': f'{M}:item/hotel_{name}_{d}'} for i, d in enumerate(HD)]})

# ---- full blocks
for _b in PAPERS + [f'hotel_panel_{x}' for x in WOODS_] + ['hotel_parquet_light', 'hotel_parquet_dark', 'hotel_parquet_star', 'hotel_tiles', 'hotel_tiles_green', 'hotel_plaster', 'hotel_ceiling', 'hotel_column', 'hotel_velvet']:
    as_block(_b[6:])
for _b in RUNNERS:
    as_block(_b[6:], els=[{'from': [0, 0, 0], 'to': [16, 1, 16]}], most=0.66)
hitem('rain_pane', {'parent': 'minecraft:item/generated', 'textures': {'layer0': _T('rain_pane')}})

# ---- what runs along a wall: a length of it, turned so that its face is seen
for _fam in ('skirting', 'cornice'):
    _els = [strip('south', a, b, d, v, 0, 16) for a, b, d, v in PROFILE[_fam]]
    for x in WOODS_:
        as_block(f'{_fam}_{x}', f'{_fam}_{x}_straight', _els, most=1.0, view=(20, 210, 0))
as_block('mantel', 'mantel_straight', [strip('south', a, b, d, v, 0, 16, flat='#p') for a, b, d, v in PROFILE['mantel']], most=1.0, view=(20, 210, 0))
for x in WOODS_:
    as_block(f'counter_{x}', f'counter_{x}_straight', counter('straight'), most=0.64)

# ---- furniture of one block
for _n, _m, _kw in (('nightstand', 'nightstand_closed', {}), ('dresser', 'dresser_closed', {}), ('table', 'table', {}), ('basin', 'basin', {}), ('umbrella_stand', 'umbrella_stand', {}), ('tea_set', 'tea_set_full', {}),
                    ('suitcase_small', 'suitcase_small_closed', {}), ('suitcase_medium', 'suitcase_medium_closed', {}), ('suitcase_large', 'suitcase_large_closed', {}), ('bell', 'bell_up', {'most': 1.6}), ('guest_book', 'guest_book', {'view': (45, 205, 0)}),
                    ('booklets', 'booklets', {'most': 1.5}), ('radio', 'radio_lit', {}), ('chandelier', 'chandelier_lit', {'view': (15, 225, 0)}),
                    ('radiator', 'radiator', {'wall': True}), ('mirror', 'mirror', {'wall': True}), ('key_rack', 'key_rack', {'wall': True}), ('plate', 'plate', {'wall': True}), ('picture', 'picture_0', {'wall': True}),
                    ('sconce', 'sconce_lit', {'wall': True}), ('door_lamp', 'door_lamp_lit', {'wall': True})):
    as_block(_n, _m, PIECES[_m].els, **_kw)
shows('hearth', [('hearth_lit', (0, 0, 0), None)])
# (five to thirteen: the hands are pieces of their own)
def tells(els, hand, middle):
    """Turns the hand of the minutes to where it always is."""
    for e in els:
        if any(f['texture'] == '#' + hand for f in e['faces'].values()):
            e['rotation'] = {'origin': middle, 'axis': 'z', 'angle': -22.5}
    return els
_els, _tex = whole([('clock', (0, 0, 0), None), ('hand_hour', (0, 0, 0), None), ('hand_minute', (0, 0, 0), None), ('hand_second', (0, 0, 0), None)])
hitem('clock', {'gui_light': 'side', 'textures': _tex, 'display': shown(PIECES['clock'].els, wall=True), 'elements': tells(_els, 'c', [8, 8, 14])})
dyed('armchair', lambda n, d: as_block(n, f'armchair_plain_{d}', PIECES['armchair_plain'].els))
dyed('banquette', lambda n, d: as_block(n, f'banquette_single_{d}', PIECES['banquette_single'].els))
dyed('table_lamp', lambda n, d: as_block(n, f'table_lamp_lit_{d}', PIECES['table_lamp_lit'].els))

# ---- what stands on more blocks than one is shown whole
dyed('bed', lambda n, d: shows(n, [('bed_head', (0, 0, -8), d), ('bed_foot', (0, 0, 8), d)], view=(30, 30, 0)))
dyed('curtain', lambda n, d: shows(n, [('curtain_left', (0, 0, 0), d), ('curtain_right', (0, 0, 0), d), ('curtain_pelmet', (0, 0, 0), d)], wall=True))
dyed('portiere', lambda n, d: shows(n, [('portiere_lower', (0, -8, 0), d), ('portiere_upper', (0, 8, 0), d)], wall=True))
shows('wardrobe', [('wardrobe_lower', (0, -8, 0), None), ('wardrobe_upper', (0, 8, 0), None)])
shows('plant', [('plant_lower', (0, -8, 0), None), ('plant_upper', (0, 8, 0), None)])
shows('coat_rack', [('coat_rack_lower', (0, -8, 0), None), ('coat_rack_upper', (0, 8, 0), None)])
shows('vending', [('vending_lower_lit', (0, -8, 0), None), ('vending_upper_lit', (0, 8, 0), None)])
# (seen from the front, the left piece is on the side the front turned clockwise looks to: for a front to the north, east)
shows('bath', [('bath_left', (8, 0, 0), None), ('bath_right', (-8, 0, 0), None)])
shows('piano', [('piano_left', (8, 0, 0), None), ('piano_right', (-8, 0, 0), None)])

# ---- of the floors above the twentieth, and what has only been set down by the house till now
as_block('garden_glass'); as_block('gilt')
dyed('sheet', lambda n, d: shows(n, [('sheet_hem', (0, -8, 0), d), ('sheet_whole', (0, 8, 0), d), ('sheet_line', (0, 8, 0), None)], wall=True))
dyed('linen', lambda n, d: as_block(n, f'linen_a_{d}', PIECES['linen_a'].els))
as_block('phone', 'phone', PIECES['phone'].els); as_block('lift_panel', 'lift_panel', PIECES['lift_panel'].els, wall=True)
shows('lift_door', [('lift_door_lower_left', (0, -8, 0), None), ('lift_door_upper_left', (0, 8, 0), None)], wall=True)
shows('lift_dial', [('lift_dial', (0, 0, 0), None), ('hand_lift', (0, 0, 0), None)], wall=True)

# ---- of the floors above the sixtieth
for _c in _LEATHERS:
    as_block(f'leather_{_c}', f'leather_{_c}_whole', PIECES[f'leather_{_c}_whole'].els)
as_block('lining'); as_block('marble', 'marble_a'); as_block('marble_dark', 'marble_dark_a'); as_block('marble_column')
as_block('luggage', 'luggage_0', PIECES['luggage_0'].els)
shows('coats', [('coats_lower_a', (0, -8, 0), None), ('coats_upper_a', (0, 8, 0), None)])
as_block('latch', 'latch', PIECES['latch'].els, wall=True); as_block('shelf', 'shelf', PIECES['shelf'].els); as_block('cord', 'cord_up', PIECES['cord_up'].els, wall=True); as_block('rubble', 'rubble_a', PIECES['rubble_a'].els)
dyed('quilted', lambda n, d: as_block(n, f'quilted_{d}')); as_block('brass')
shows('wire', [('wire_west', (0, 0, 0), None), ('wire_hold', (0, 0, 0), None), ('wire_crank', (0, 0, 0), None), ('wire_down', (0, 0, 0), None)], wall=True)
shows('boards', [('boards_lower', (0, -8, 0), None), ('boards_upper', (0, 8, 0), None)], wall=True)
_els, _tex = whole([('grand_clock_lower', (0, -8, 0), None), ('grand_clock_upper', (0, 8, 0), None), ('pendulum', (0, 1, 1), None), ('hand_hour_small', (0, 7.8, -10.36), None), ('hand_minute_small', (0, 7.8, -10.36), None)])
hitem('grand_clock', {'gui_light': 'side', 'textures': _tex, 'display': shown(_els), 'elements': tells(_els, 'e', [8, 15.8, 3.64])})
_bel, _btx = whole([('balustrade_side', (0, 0, 0), None)])
hitem('balustrade', {'gui_light': 'side', 'textures': _btx, 'display': shown(PIECES['balustrade_post'].els), 'elements': _bel + [
    {**e, 'faces': {('south' if k == 'north' else 'north' if k == 'south' else k): f for k, f in e['faces'].items()}, 'from': [e['from'][0], e['from'][1], 16 - e['to'][2]], 'to': [e['to'][0], e['to'][1], 16 - e['from'][2]]} for e in _bel]})
as_block('crystal', 'crystal_a', PIECES['crystal_a'].els)

# ------------------------------------------------------------------------------------------------ things
def flat(name, tex=None, **kw):
    hitem(name, {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:item/hotel_{tex or name}'}, **kw})
for _n in ('card', 'booklet', 'tip', 'key', 'robe', 'slippers', 'tea', 'cocoa', 'supper', 'digit', 'lighter', 'hairpin') + tuple('plan_' + k for k in ('doors', 'walls', 'lights', 'furniture', 'service')):
    flat(_n)
for x in WOODS_:
    flat('door_' + x)
flat('sign', 'sign_quiet', overrides=[{'predicate': {f'{M}:tidy': 1}, 'model': f'{M}:item/hotel_sign_tidy'}])
flat('sign_tidy')
flat('guest_card', 'guest_card_1', overrides=[{'predicate': {f'{M}:step': k / 10.0}, 'model': f'{M}:item/hotel_guest_card_{k}'} for k in range(2, 6)])
for k in range(2, 6):
    flat(f'guest_card_{k}')
for _n in ('mint', 'livery_cap', 'livery_coat', 'watering_can', 'plan_lift', 'through_door', 'ivy'):
    flat(_n)
for _n in ('livery_trousers', 'livery_shoes', 'luggage_cart', 'strange_key', 'watch'):
    flat(_n)
hitem('cane', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': f'{M}:item/hotel_cane'}})
for _n in ('porter', 'bellhop', 'paperer', 'cat', 'matron', 'oversleeper', 'manager'):
    hitem(_n + '_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})

# the umbrella is rolled up in a pocket and open in the hand: the game asks a drawer of ours which it is (client: HotelWorn)
flat('umbrella_rolled', 'umbrella')
hitem('umbrella', {'parent': 'minecraft:builtin/entity', 'gui_light': 'front', 'display': {k: {'rotation': [0, 0, 0], 'translation': [0, 0, 0], 'scale': [1, 1, 1]} for k in ('gui', 'ground', 'fixed', 'head', 'thirdperson_righthand', 'thirdperson_lefthand',
      'firstperson_righthand', 'firstperson_lefthand')}})
hitem('umbrella_open', {'parent': _T('umbrella_open'), 'display': {
    'thirdperson_righthand': {'rotation': [72, 0, 0], 'translation': [0, 3.2, 3.4], 'scale': [0.9, 0.9, 0.9]}, 'thirdperson_lefthand': {'rotation': [72, 0, 0], 'translation': [0, 3.2, 3.4], 'scale': [0.9, 0.9, 0.9]},
    'firstperson_righthand': {'rotation': [-6, 20, 8], 'translation': [0, 2.6, 0], 'scale': [0.72, 0.72, 0.72]}, 'firstperson_lefthand': {'rotation': [-6, -20, -8], 'translation': [0, 2.6, 0], 'scale': [0.72, 0.72, 0.72]}}})
