# The streams of the plane (1.1.0): every block of dream glaze shows its own sixteenth of a picture four blocks wide and four long (tex15.py), turned the way its light runs.
def _turned(y, x, z):
    """Which piece of the picture lies at (x, z) when the picture is turned y degrees with the sun."""
    return {0: (x, z), 90: (z, 3 - x), 180: (3 - x, 3 - z), 270: (3 - z, x)}[y]
def _uv(i, j):
    return [i * 4, j * 4, i * 4 + 4, j * 4 + 4]
def _strip(i):
    return [i * 4, 0, i * 4 + 4, 16]
_G = f'{M}:block/dream_glaze'
_BOX = {'from': [0, 0, 0], 'to': [16, 16, 16]}
for _i in range(4):
    for _j in range(4):
        for _kind in ('still', 'run', 'slant'):
            w(f'{A}/models/block/glaze/{_kind}_{_i}{_j}.json', {'parent': 'minecraft:block/block', 'textures': {'top': f'{_G}_{_kind}', 'particle': _G},
              'elements': [dict(_BOX, faces={'up': {'uv': _uv(_i, _j), 'texture': '#top', 'cullface': 'up'}})]})
        # (its sides and its underside do not turn: _i counts eastwards, _j southwards)
        for _kind in ('side', 'fall'):
            w(f'{A}/models/block/glaze/{_kind}_{_i}{_j}.json', {'parent': 'minecraft:block/block', 'textures': {'side': f'{_G}_{_kind}', 'end': f'{_G}_still', 'particle': _G},
              'elements': [dict(_BOX, faces={'north': {'uv': _strip(3 - _i), 'texture': '#side', 'cullface': 'north'}, 'south': {'uv': _strip(_i), 'texture': '#side', 'cullface': 'south'},
                                             'west': {'uv': _strip(_j), 'texture': '#side', 'cullface': 'west'}, 'east': {'uv': _strip(3 - _j), 'texture': '#side', 'cullface': 'east'},
                                             'down': {'uv': _uv(_i, 3 - _j), 'texture': '#end', 'cullface': 'down'}})]})
_WAYS = {1: ('run', 270), 2: ('slant', 0), 3: ('run', 0), 4: ('slant', 90), 5: ('run', 90), 6: ('slant', 180), 7: ('run', 180), 8: ('slant', 270)}   # from the east by the south
_parts = []
for _p in range(16):
    _x, _z = _p & 3, _p >> 2
    _parts.append({'when': {'part': str(_p), 'runs': '0|1|2|3|4|5|6|7|8'}, 'apply': {'model': f'{M}:block/glaze/side_{_x}{_z}'}})
    _parts.append({'when': {'part': str(_p), 'runs': '9'}, 'apply': {'model': f'{M}:block/glaze/fall_{_x}{_z}'}})
    _parts.append({'when': {'part': str(_p), 'runs': '0|9'}, 'apply': {'model': f'{M}:block/glaze/still_{_x}{_z}'}})
    for _r, (_kind, _y) in _WAYS.items():
        _i, _j = _turned(_y, _x, _z)
        _parts.append({'when': {'part': str(_p), 'runs': str(_r)}, 'apply': dict({'model': f'{M}:block/glaze/{_kind}_{_i}{_j}'}, **({'y': _y} if _y else {}))})
w(f'{A}/blockstates/dream_glaze.json', {'multipart': _parts})
# the hidden ways are the same light of the moon, and lie still
_H = f'{M}:block/hidden_glaze'
for _i in range(4):
    for _j in range(4):
        w(f'{A}/models/block/glaze/hidden_{_i}{_j}.json', {'parent': 'minecraft:block/block', 'textures': {'all': _H + '_still', 'particle': _H}, 'render_type': 'minecraft:translucent',
          'elements': [dict(_BOX, faces={f: {'uv': _uv(*at), 'texture': '#all', 'cullface': f} for f, at in
                                         {'up': (_i, _j), 'down': (_i, 3 - _j), 'north': (3 - _i, _j), 'south': (_i, _j), 'west': (_j, _i), 'east': (3 - _j, _i)}.items()})]})
w(f'{A}/blockstates/hidden_glaze.json', {'variants': {f'part={_p}': {'model': f'{M}:block/glaze/hidden_{_p & 3}{_p >> 2}'} for _p in range(16)}})
