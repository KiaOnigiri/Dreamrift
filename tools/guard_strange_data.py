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

for _e, _f in {'block.nowhere_door.knock': 'door_knock', 'block.nowhere_door.open': 'door_open', 'block.nowhere_door.shut': 'door_shut', 'block.nowhere_door.far': 'door_far', 'block.nowhere_door.lock': 'door_lock',
               'block.nowhere_door.unlock': 'door_unlock'}.items():
    SOUNDS[_e] = (['strange_' + _f], False)
