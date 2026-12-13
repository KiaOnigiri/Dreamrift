# The second look of things: stone and wool of the dream are not laid all alike. Like the stone of the waking world, a block is one of a
# few pictures, chosen by where it stands. A false floor chooses among the same pictures as the stone it pretends to be.
STONES = ['dreamstone', 'dreamstone_1', 'dreamstone_2']
for m in STONES[1:]:
    w(f'{A}/models/block/{m}.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{M}:block/{m}'}})
w(f'{A}/models/block/cloud_wool_1.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{M}:block/cloud_wool_1'}})
w(f'{A}/blockstates/dreamstone.json', {'variants': {'': [{'model': f'{M}:block/{m}'} for m in STONES]}})
w(f'{A}/blockstates/cloud_wool.json', {'variants': {'': [{'model': f'{M}:block/cloud_wool'}, {'model': f'{M}:block/cloud_wool_1'}]}})
w(f'{A}/blockstates/false_floor.json', {'variants': {'open=false': [{'model': f'{M}:block/{m}'} for m in STONES], 'open=true': {'model': f'{M}:block/false_floor_open'}}})
