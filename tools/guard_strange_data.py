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

for _e, _f in {'block.hungry_rug.roll': 'rug_roll', 'block.hungry_rug.smack': 'rug_smack', 'block.hungry_rug.squeeze': 'rug_squeeze', 'block.hungry_rug.let_go': 'rug_let_go', 'block.hungry_rug.sigh': 'rug_sigh',
               'block.hungry_rug.stir': 'rug_stir'}.items():
    SOUNDS[_e] = (['strange_' + _f], False)

for _e, _f in {'block.nowhere_door.knock': 'door_knock', 'block.nowhere_door.open': 'door_open', 'block.nowhere_door.shut': 'door_shut', 'block.nowhere_door.far': 'door_far', 'block.nowhere_door.lock': 'door_lock',
               'block.nowhere_door.unlock': 'door_unlock'}.items():
    SOUNDS[_e] = (['strange_' + _f], False)
