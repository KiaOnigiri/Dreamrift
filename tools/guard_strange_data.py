# Three guards of a stranger kind (1.5.0): the door to nowhere, the hungry rug, the scarecrow. They are found and not made, so there are no recipes. Pictures: guard_strange_tex.py; sounds: sound/guard_strange.py.
# Run from gen_data.py after guard_watch_data.py.
# ---- the door: drawn by its own model (guard/strange/client/NowhereDoorRenderer); what stands here is only what its splinters are
w(f'{A}/models/block/nowhere_door.json', {'textures': {'particle': 'minecraft:block/dark_oak_planks'}})
w(f'{A}/blockstates/nowhere_door.json', {'variants': {'': {'model': f'{M}:block/nowhere_door'}}})
imodel('nowhere_door')
w(f'{D}/{M}/loot_tables/blocks/nowhere_door.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'bonus_rolls': 0, 'entries': [{'type': 'minecraft:item', 'name': f'{M}:nowhere_door'}], 'conditions': [
    {'condition': 'minecraft:survives_explosion'}, {'condition': 'minecraft:block_state_property', 'block': f'{M}:nowhere_door', 'properties': {'half': 'lower'}}]}]})
tag_add('blocks', 'minecraft', 'mineable/axe', [f'{M}:nowhere_door'])
tag_add('blocks', M, 'guards', [f'{M}:nowhere_door'])

# ---- the rug: a carpet with a fringe at two of its ends. Rolled up it is drawn by its own hand (guard/strange/client/HungryRugRenderer)
_top, _edge, _ends = {'texture': '#t'}, {'texture': '#side', 'uv': [0, 15, 16, 16]}, {'texture': '#side', 'uv': [0, 13, 16, 14]}
w(f'{A}/models/block/hungry_rug.json', {'parent': 'minecraft:block/thin_block', 'textures': {'t': f'{M}:block/hungry_rug', 'side': f'{M}:block/hungry_rug_side', 'back': f'{M}:block/hungry_rug_back', 'particle': f'{M}:block/hungry_rug'}, 'elements': [
    {'from': [0, 0, 1], 'to': [16, 1, 15], 'faces': {'up': dict(_top, uv=[0, 1, 16, 15]), 'down': {'texture': '#back', 'uv': [0, 1, 16, 15], 'cullface': 'down'}, 'west': dict(_edge, uv=[1, 15, 15, 16]), 'east': dict(_edge, uv=[1, 15, 15, 16]), 'north': _edge, 'south': _edge}},
    {'from': [0, 0, 0], 'to': [16, 1, 1], 'faces': {'up': dict(_top, uv=[0, 0, 16, 1]), 'north': dict(_ends, cullface='north')}},
    {'from': [0, 0, 15], 'to': [16, 1, 16], 'faces': {'up': dict(_top, uv=[0, 15, 16, 16]), 'south': dict(_ends, cullface='south')}}]})
w(f'{A}/models/block/hungry_rug_rolled.json', {'textures': {'particle': f'{M}:block/hungry_rug'}})
w(f'{A}/blockstates/hungry_rug.json', {'variants': {f'facing={_f},mood={_m}': {'model': f'{M}:block/hungry_rug_rolled'} if _m == 'holds' else {'model': f'{M}:block/hungry_rug', **({'y': _y} if _y else {})}
    for _f, _y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)) for _m in ('hungry', 'holds', 'full')}})
w(f'{A}/models/item/hungry_rug.json', {'parent': f'{M}:block/hungry_rug'})
w(f'{D}/{M}/loot_tables/blocks/hungry_rug.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'bonus_rolls': 0, 'entries': [{'type': 'minecraft:item', 'name': f'{M}:hungry_rug'}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
tag_add('blocks', M, 'guards', [f'{M}:hungry_rug'])
w(f'{D}/{M}/damage_type/hungry_rug.json', {'message_id': f'{M}.hungry_rug', 'exhaustion': 0.0, 'scaling': 'never'})
for _t in ('bypasses_armor', 'no_impact', 'no_anger'):
    tag_add('damage_type', 'minecraft', _t, [f'{M}:hungry_rug'])

# ---- the scarecrow: two poles, one across the other. Whoever hangs on them is drawn by a hand of their own (guard/strange/client/ScarecrowRenderer)
def _pole(x0, y0, z0, x1, y1, z1, **no):
    _uv = {'up': [x0, z0, x1, z1], 'down': [x0, 16 - z1, x1, 16 - z0], 'north': [16 - x1, 16 - y1, 16 - x0, 16 - y0], 'south': [x0, 16 - y1, x1, 16 - y0], 'west': [z0, 16 - y1, z1, 16 - y0], 'east': [16 - z1, 16 - y1, 16 - z0, 16 - y0]}
    # (what reaches out of the block takes its piece of the board from the other end of it)
    _in = lambda q: [v - (min(q[0], q[2]) // 16) * 16 if k % 2 == 0 else v for k, v in enumerate(q)] if min(q[0], q[2]) < 0 or max(q[0], q[2]) > 16 else q
    return {'from': [x0, y0, z0], 'to': [x1, y1, z1], 'faces': {k: {'texture': '#t', 'uv': _in(v), **({'cullface': k} if no.get(k) == 'cull' else {})} for k, v in _uv.items() if no.get(k) != 'none'}}
_wood = {'t': 'minecraft:block/spruce_planks', 'particle': 'minecraft:block/spruce_planks'}
w(f'{A}/models/block/scarecrow_lower.json', {'parent': 'minecraft:block/block', 'textures': _wood, 'elements': [_pole(6, 0, 6, 10, 16, 10, up='none', down='cull')]})
w(f'{A}/models/block/scarecrow_upper.json', {'parent': 'minecraft:block/block', 'textures': _wood, 'elements': [_pole(6, 0, 6, 10, 14, 10, down='none'), _pole(-4, 8, 7, 6, 10, 9, east='none'), _pole(10, 8, 7, 20, 10, 9, west='none')]})
w(f'{A}/blockstates/scarecrow.json', {'variants': {f'facing={_f},half={_h}': {'model': f'{M}:block/scarecrow_{_h}', **({'y': _y} if _y else {})} for _f, _y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)) for _h in ('lower', 'upper')}})
imodel('scarecrow')
w(f'{D}/{M}/loot_tables/blocks/scarecrow.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'bonus_rolls': 0, 'entries': [{'type': 'minecraft:item', 'name': f'{M}:scarecrow',
    'conditions': [{'condition': 'minecraft:block_state_property', 'block': f'{M}:scarecrow', 'properties': {'half': 'lower'}}]}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
tag_add('blocks', 'minecraft', 'mineable/axe', [f'{M}:scarecrow'])
tag_add('blocks', M, 'guards', [f'{M}:scarecrow'])
w(f'{D}/{M}/damage_type/scarecrow.json', {'message_id': f'{M}.scarecrow', 'exhaustion': 0.1, 'scaling': 'never'})
for _e, _f in {'block.scarecrow.rustle': 'straw_rustle', 'block.scarecrow.creak': 'straw_creak', 'block.scarecrow.take': 'straw_take'}.items():
    SOUNDS[_e] = (['strange_' + _f], False)

for _e, _f in {'block.hungry_rug.roll': 'rug_roll', 'block.hungry_rug.smack': 'rug_smack', 'block.hungry_rug.squeeze': 'rug_squeeze', 'block.hungry_rug.let_go': 'rug_let_go', 'block.hungry_rug.sigh': 'rug_sigh',
               'block.hungry_rug.stir': 'rug_stir'}.items():
    SOUNDS[_e] = (['strange_' + _f], False)

for _e, _f in {'block.nowhere_door.knock': 'door_knock', 'block.nowhere_door.open': 'door_open', 'block.nowhere_door.shut': 'door_shut', 'block.nowhere_door.far': 'door_far', 'block.nowhere_door.lock': 'door_lock',
               'block.nowhere_door.unlock': 'door_unlock'}.items():
    SOUNDS[_e] = (['strange_' + _f], False)
