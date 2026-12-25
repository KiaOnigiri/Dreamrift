# The chapter of false awakenings: its world, its things, its sounds. Run from gen_data.py after the data of the mod itself.
# ---------------------------------------------------------------- the world of false mornings: the upper world to the last figure, and nothing in it
w(f'{D}/{M}/dimension_type/waking.json', {'ultrawarm': False, 'natural': True, 'coordinate_scale': 1.0, 'has_skylight': True, 'has_ceiling': False, 'ambient_light': 0.0,
    'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0, 'piglin_safe': False, 'bed_works': True, 'respawn_anchor_works': False, 'has_raids': False,
    'logical_height': 384, 'min_y': -64, 'height': 384, 'infiniburn': '#minecraft:infiniburn_overworld', 'effects': f'{M}:waking'})
w(f'{D}/{M}/dimension/waking.json', {'type': f'{M}:waking', 'generator': {'type': f'{M}:waking', 'biome_source': {'type': 'minecraft:fixed', 'biome': 'minecraft:the_void'}}})
# whom one mind cannot hold still, however lucid
tag('entity_types', M, 'waking_not_held', [f'{M}:night_terror', f'{M}:dream_eater', f'{M}:sky_whale', f'{M}:sleeping_body', f'{M}:waking_coin'])

# ---------------------------------------------------------------- things
def _held(name, first, third, ground):
    """A flat thing that is held as what it is, by its own size, and shows its face to whoever holds it: a coin is not as large as a shield."""
    show = lambda turn, move, size: {'rotation': turn, 'translation': move, 'scale': [size] * 3}
    left = lambda turn, move, size: show([turn[0], -turn[1], -turn[2]], move, size)
    w(f'{A}/models/item/{name}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:item/{name}'}, 'display': {
        'firstperson_righthand': show(*first), 'firstperson_lefthand': left(*first), 'thirdperson_righthand': show(*third), 'thirdperson_lefthand': left(*third), 'ground': show(*ground)}})


_held('waking_coin', ([0, -28, 8], [-0.5, 3.4, -0.6], 0.32), ([0, 0, 0], [0, 2.4, 0.8], 0.3), ([0, 0, 0], [0, 2, 0], 0.34))
_held('waking_key', ([0, -28, 8], [-0.5, 3.4, -0.6], 0.5), ([0, 0, 0], [0, 2.4, 0.8], 0.45), ([0, 0, 0], [0, 2, 0], 0.5))
_held('waking_face', ([0, -24, 6], [-0.8, 3.9, -0.4], 0.56), ([0, 0, 0], [0, 3, 1], 0.5), ([0, 0, 0], [0, 2, 0], 0.5))

# ---------------------------------------------------------------- sounds
# (one file of a family is named: the family in tools/sound/waking.py says how many takes there are)
SOUNDS.update({
    'waking.stitch': (['waking_stitch1'], False), 'waking.seams': (['waking_seams'], False), 'waking.rooster': (['waking_rooster1'], False), 'waking.check': (['waking_check1'], False),
    'waking.lucid': (['waking_lucid'], False), 'waking.lucid_end': (['waking_lucid_end'], False),
    'item.waking_coin.toss': (['waking_coin_toss1'], False), 'item.waking_coin.fall': (['waking_coin_fall1'], False),
    'item.waking_coin.edge': (['waking_coin_edge1'], False), 'item.waking_coin.pillow': (['waking_coin_pillow1'], False),
    'waking.wary': (['waking_wary1'], False), 'waking.seen': (['waking_seen1'], False), 'waking.held': (['waking_held1'], False), 'waking.apart': (['waking_apart1'], False), 'waking.far_fight': (['waking_far_fight1'], False),
    'waking.hall': (['air_waking_hall'], True), 'waking.hall_far': (['waking_hall_far1'], False),
    'waking.sew': (['waking_sew1'], False), 'waking.unsew': (['waking_unsew1'], False), 'waking.rooster_cut': (['waking_rooster_cut'], False), 'waking.behind': (['waking_behind1'], False),
    'waking.key_jingle': (['waking_key_jingle1'], False), 'waking.key_taken': (['waking_key_taken1'], False), 'waking.key_turns': (['waking_key_turns1'], False), 'waking.hums': (['waking_hums1'], False),
    'waking.squeak': (['waking_squeak1'], False),
    'waking.touch': (['waking_touch1'], False), 'waking.white': (['air_waking_white'], True),
    **{f'block.waking_blank.{k}': (['waking_blank_step1'], False) for k in ('break', 'step', 'place', 'hit', 'fall')},
    'item.waking_face.throw': (['waking_face_throw1'], False), 'item.waking_face.stand': (['waking_face_stand1'], False),
})

# ---------------------------------------------------------------- what is seen in the air
for name, n in (('waking_stitch', 2), ('waking_leaf', 3)):
    w(f'{A}/particles/{name}.json', {'textures': [f'{M}:{name}_{k}' for k in range(n)]})

# ---------------------------------------------------------------- what is there where nobody looks: bare canvas, and the shape of a bed on it. It has a light of its own and no shade
_SIDES = ('down', 'up', 'north', 'south', 'west', 'east')


def _bare(name, texture, *boxes):
    w(f'{A}/models/block/{name}.json', {'ambientocclusion': False, 'textures': {'particle': f'{M}:block/{texture}', 'all': f'{M}:block/{texture}'}, 'elements': [
        {'from': list(b[0]), 'to': list(b[1]), 'shade': False, 'faces': {s: dict({'texture': '#all'}, **({'cullface': s} if boxes[0] == ((0, 0, 0), (16, 16, 16)) else {})) for s in _SIDES}} for b in boxes]})


_bare('waking_blank', 'waking_blank', ((0, 0, 0), (16, 16, 16)))
_bare('waking_blank_drawn', 'waking_blank_drawn', ((0, 0, 0), (16, 16, 16)))
w(f'{A}/blockstates/waking_blank.json', {'variants': {'drawn=false': {'model': f'{M}:block/waking_blank'}, 'drawn=true': {'model': f'{M}:block/waking_blank_drawn'}}})
# (the head of it lies to the north; the pillow is a little higher, or one would not know it for a bed)
_bare('waking_blank_bed_head', 'waking_blank_bed', ((0, 3, 0), (16, 8, 16)), ((0, 0, 0), (3, 3, 3)), ((13, 0, 0), (16, 3, 3)), ((1, 8, 1), (15, 10, 8)))
_bare('waking_blank_bed_foot', 'waking_blank_bed', ((0, 3, 0), (16, 8, 16)), ((0, 0, 13), (3, 3, 16)), ((13, 0, 13), (16, 3, 16)))
w(f'{A}/blockstates/waking_blank_bed.json', {'variants': {f'facing={d},part={p}': dict({'model': f'{M}:block/waking_blank_bed_{p}'}, **({'y': y} if y else {}))
    for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)) for p in ('head', 'foot')}})

# ---------------------------------------------------------------- the kitchen table and its chairs, of every wood there is
WOODS = ('oak', 'spruce', 'birch', 'jungle', 'acacia', 'dark_oak', 'mangrove', 'cherry', 'bamboo', 'crimson', 'warped')


def _board(x0, y0, z0, x1, y1, z1, only=None):
    """A piece of wood, cut from the plank as it lies there."""
    uv = {'up': [x0, z0, x1, z1], 'down': [x0, z0, x1, z1], 'north': [16 - x1, 16 - (y1 % 16 or 16), 16 - x0, 16 - (y1 % 16 or 16) + (y1 - y0)], 'south': [x0, 16 - (y1 % 16 or 16), x1, 16 - (y1 % 16 or 16) + (y1 - y0)],
        'west': [z0, 16 - (y1 % 16 or 16), z1, 16 - (y1 % 16 or 16) + (y1 - y0)], 'east': [16 - z1, 16 - (y1 % 16 or 16), 16 - z0, 16 - (y1 % 16 or 16) + (y1 - y0)]}
    return {'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': {s: {'uv': [max(0, min(16, v)) for v in uv[s]], 'texture': '#wood'} for s in (only or _SIDES)}}


def _cup(x, z, handle):
    side = {'uv': [0, 0, 4, 3.5], 'texture': '#cup'}
    ear = {s: {'uv': [4, 8, 5, 10], 'texture': '#cup'} for s in _SIDES}
    return [{'from': [x - 3, 13, z - 3], 'to': [x + 3, 13.5, z + 3], 'faces': dict({'up': {'uv': [8, 0, 14, 6], 'texture': '#cup'}}, **{s: {'uv': [8, 5, 14, 5.5], 'texture': '#cup'} for s in ('north', 'south', 'west', 'east')})},
        {'from': [x - 2, 13.5, z - 2], 'to': [x + 2, 17, z + 2], 'faces': dict({'up': {'uv': [0, 8, 4, 12], 'texture': '#cup'}}, **{s: side for s in ('north', 'south', 'west', 'east')})},
        {'from': [x + (2 if handle > 0 else -3), 14.25, z - 0.5], 'to': [x + (3 if handle > 0 else -2), 16.25, z + 0.5], 'faces': ear}]


w(f'{A}/models/block/waking_table.json', {'textures': {'particle': '#wood', 'cup': f'{M}:block/waking_cup'}, 'elements': [
    _board(0, 11, 0, 16, 13, 16), _board(1, 9, 1, 15, 11, 2, ('north', 'south', 'down')), _board(1, 9, 14, 15, 11, 15, ('north', 'south', 'down')), _board(1, 9, 2, 2, 11, 14, ('west', 'east', 'down')), _board(14, 9, 2, 15, 11, 14, ('west', 'east', 'down')),
    *[_board(x, 0, z, x + 2, 11, z + 2, ('north', 'south', 'west', 'east', 'down')) for x in (1, 13) for z in (1, 13)], *_cup(4.5, 9.5, 1), *_cup(11.5, 6.5, -1)]})
# (it looks to the north: its back is behind whoever sits on it)
w(f'{A}/models/block/waking_chair.json', {'textures': {'particle': '#wood'}, 'elements': [
    _board(2, 7, 2, 14, 9, 14), *[_board(x, 0, z, x + 2, 7, z + 2, ('north', 'south', 'west', 'east', 'down')) for x in (2, 12) for z in (2, 12)], _board(2, 9, 12, 4, 20, 14), _board(12, 9, 12, 14, 20, 14),
    _board(4, 16, 12.5, 12, 19, 13.5, ('north', 'south', 'up', 'down')), _board(4, 11.5, 12.5, 12, 13.5, 13.5, ('north', 'south', 'up', 'down')), _board(3, 4, 3, 4, 5, 12, ('west', 'east', 'up', 'down')), _board(12, 4, 3, 13, 5, 12, ('west', 'east', 'up', 'down'))]})
for wood in WOODS:
    for thing in ('table', 'chair'):
        w(f'{A}/models/block/waking_{thing}_{wood}.json', {'parent': f'{M}:block/waking_{thing}', 'textures': {'wood': f'minecraft:block/{wood}_planks'}})
w(f'{A}/blockstates/waking_table.json', {'variants': {f'axis={a},wood={wood}': dict({'model': f'{M}:block/waking_table_{wood}'}, **({'y': 90} if a == 'z' else {})) for a in ('x', 'z') for wood in WOODS}})
w(f'{A}/blockstates/waking_chair.json', {'variants': {f'facing={d},wood={wood}': dict({'model': f'{M}:block/waking_chair_{wood}'}, **({'y': y} if y else {}))
    for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)) for wood in WOODS}})
w(f'{A}/particles/waking_steam.json', {'textures': [f'{M}:waking_steam_{k}' for k in range(2)]})
SOUNDS.update({
    'waking.says': (['waking_says1'], False), 'waking.says_much': (['waking_says_much1'], False), 'waking.unpicked': (['waking_unpicked1'], False), 'waking.taken_away': (['waking_taken_away1'], False),
    'waking.cry': (['waking_cry1'], False), 'waking.agreed': (['waking_agreed'], False),
})
