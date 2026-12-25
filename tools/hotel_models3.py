"""Models and states of the blocks of the floors above the sixtieth number. Run by hotel_data.py after hotel_models2.py, in its names."""

# ================================================================================================ leather: a body, and where it ends its straps and its corners of brass
_LEATHERS = ('tan', 'oxblood', 'green', 'navy', 'black')
for c in _LEATHERS:
    for k in 'abc':
        cube(f'leather_{c}_{k}')
    parts = [{'apply': [variant(f'leather_{c}_a', weight=4), variant(f'leather_{c}_b'), variant(f'leather_{c}_c')]}]
    _RING = ['north', 'east', 'south', 'west']
    for r in range(4):
        n, w_ = _RING[r], _RING[(r + 3) % 4]
        parts.append({'when': {n: 'false', 'up': 'false'}, 'apply': variant(f'leather_{c}_edge', r * 90)})
        # (turned over, what lay to the north lies to the south)
        parts.append({'when': {n: 'false', 'down': 'false'}, 'apply': {'model': _T(f'leather_{c}_edge'), 'x': 180, 'y': (r * 90 + 180) % 360}})
        parts.append({'when': {n: 'false', w_: 'false'}, 'apply': variant(f'leather_{c}_post', r * 90)})
        parts.append({'when': {n: 'false', w_: 'false', 'up': 'false'}, 'apply': variant('leather_corner', r * 90)})
        # (the corner to the north-west below: turned over it comes to lie to the south-west, and is brought round from there)
        parts.append({'when': {n: 'false', w_: 'false', 'down': 'false'}, 'apply': {'model': _T('leather_corner'), 'x': 180, 'y': (r * 90 + 90) % 360}})
    hstate(f'leather_{c}', {'multipart': parts})
cube('lining'); one('lining')
hstate('coats', facings([(f'half={h}', f'coats_{h}_a') for h in ('lower', 'upper')]))
_v3 = {}
for d, y in HROT.items():
    for h in ('lower', 'upper'):
        # (either side of a rail is as good as the other: six looks out of three)
        _v3[f'facing={d},half={h}'] = [variant(f'coats_{h}_{k}', yy % 360) for k in 'abc' for yy in (y, y + 180)]
hstate('coats', {'variants': _v3})
hstate('luggage', facings([(f'look={n},open={o}', f'luggage_{n}' + ('_open' if o == 'true' else '')) for n in range(6) for o in ('false', 'true')]))
for n in ('latch', 'shelf'):
    hstate(n, facings([('', n)]))
hstate('small_door', facings([('half_size=false', 'small_door_mouse'), ('half_size=true', 'small_door_half')]))

# ================================================================================================ yesterday, and everywhere
hstate('cord', facings([('pulled=false', 'cord_up'), ('pulled=true', 'cord_down')]))
hstate('boards', facings([('half=lower', 'boards_lower'), ('half=upper', 'boards_upper')]))
hstate('rubble', {'variants': {f'facing={d},heap={h}': [variant(f'rubble_{"heap_" if h == "true" else ""}{k}', y) for k in 'abc'] for d, y in HROT.items() for h in ('false', 'true')}})
_wire = []
for d, y in HROT.items():
    _wire.append({'when': {'facing': d}, 'apply': variant('wire_hold', y)})
    # (to whoever looks at the wall its left is where the front, turned clockwise, looks to: for a front to the north, the east)
    for _k, _v, _p in (('up', 'true', 'up'), ('down', 'edge', 'down'), ('down', 'further', 'lamp'), ('left', 'edge', 'east'), ('left', 'further', 'round_east'), ('right', 'edge', 'west'), ('right', 'further', 'round_west')):
        _wire.append({'when': {'facing': d, _k: _v}, 'apply': variant(f'wire_{_p}', y)})
    _wire.append({'when': {'AND': [{'facing': d}, {'OR': [{'up': 'true'}, {'down': 'edge|further'}]}, {'OR': [{'left': 'edge|further'}, {'right': 'edge|further'}]}]}, 'apply': variant('wire_crank', y)})
hstate('wire', {'multipart': _wire})
# cloth sewn down in lozenges, and plain brass
for c in HD:
    cube(f'quilted_{c}')
hstate('quilted', facings([(f'color={c}', f'quilted_{c}') for c in HD]))
hmodel('brass', {'parent': 'minecraft:block/cube_column', 'textures': {'side': _T('brass'), 'end': _T('brass_end')}})
hmodel('brass_flat', {'parent': 'minecraft:block/cube_column_horizontal', 'textures': {'side': _T('brass'), 'end': _T('brass_end')}})
hstate('brass', {'variants': {'axis=y': variant('brass'), 'axis=z': {'model': _T('brass_flat'), 'x': 90}, 'axis=x': {'model': _T('brass_flat'), 'x': 90, 'y': 90}}})
hstate('note', facings([(f'words={n}', 'note') for n in range(12)]))
hstate('grand_clock', facings([('half=lower', 'grand_clock_lower'), ('half=upper', 'grand_clock_upper')]))

# ================================================================================================ the ballroom
for n in ('marble', 'marble_dark'):
    for k in 'abcd':
        cube(f'{n}_{k}')
    hstate(n, {'variants': {'': [variant(f'{n}_{k}', y) for k in 'abcd' for y in (0, 90, 180, 270)]}})
hmodel('marble_column', {'parent': 'minecraft:block/cube_column', 'textures': {'side': _T('marble_column'), 'end': _T('marble_column_end')}})
hmodel('marble_column_flat', {'parent': 'minecraft:block/cube_column_horizontal', 'textures': {'side': _T('marble_column'), 'end': _T('marble_column_end')}})
hstate('marble_column', {'variants': {'axis=y': variant('marble_column'), 'axis=z': {'model': _T('marble_column_flat'), 'x': 90}, 'axis=x': {'model': _T('marble_column_flat'), 'x': 90, 'y': 90}}})
# a row that goes straight on has no post; where it turns, ends or parts it has one
_corner = [{'north': 'true', 'east': 'true'}, {'east': 'true', 'south': 'true'}, {'south': 'true', 'west': 'true'}, {'west': 'true', 'north': 'true'},
           {'north': 'true', 'south': 'false'}, {'south': 'true', 'north': 'false'}, {'east': 'true', 'west': 'false'}, {'west': 'true', 'east': 'false'},
           {'north': 'false', 'east': 'false', 'south': 'false', 'west': 'false'}]
_bal = [{'when': {d: 'true', 'over': 'false'}, 'apply': variant('balustrade_side', y)} for d, y in HROT.items()]
# (turned over, what lay to the north lies to the south)
_bal += [{'when': {d: 'true', 'over': 'true'}, 'apply': {'model': _T('balustrade_side'), 'x': 180, 'y': (y + 180) % 360}} for d, y in HROT.items()]
_bal += [{'when': {'OR': [{**c_, 'over': 'false'} for c_ in _corner]}, 'apply': variant('balustrade_post')}, {'when': {'OR': [{**c_, 'over': 'true'} for c_ in _corner]}, 'apply': {'model': _T('balustrade_post'), 'x': 180}}]
hstate('balustrade', {'multipart': _bal})
hstate('crystal', {'variants': {'over=false': [variant(f'crystal_{k}', y) for k in 'abc' for y in (0, 90, 180, 270)], 'over=true': [{'model': _T(f'crystal_{k}'), 'x': 180, 'y': y} for k in 'abc' for y in (0, 90, 180, 270)]}})
_hours = {}
for on_, label in ((True, 'lit'), (False, 'out')):
    for k in 'abc':
        hmodel(f'hour_{k}_{label}', {'parent': 'minecraft:block/cube_all', 'textures': {'all': _T(f'hour_{k}_{label}')}})
    for n in range(1, 14):
        hmodel(f'hour_no_{n}_{label}', {'parent': 'minecraft:block/cube_all', 'textures': {'all': _T(f'hour_no_{n}_{label}')}})
        k = 'c' if n == 13 else 'ab'[n % 2]
        _hours[f'hour={n},lit={str(on_).lower()}'] = [variant(f'hour_{k}_{label}', weight=5), variant(f'hour_no_{n}_{label}')]
hstate('hour', {'variants': _hours})
hstate('great_clock', {'variants': {'over=false': {'model': _T('great_boss'), 'x': 180}, 'over=true': variant('great_boss')}})

# ================================================================================================ in the hand
