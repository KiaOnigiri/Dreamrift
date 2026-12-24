# The data of the fifth stage, first part: the common plane, what it is made of, the needle, onirite. Run from gen_data.py after data4.py.

# ---------------------------------------------------------------- the plane itself
w(f'{D}/{M}/dimension_type/plane.json', {
    'ultrawarm': False, 'natural': False, 'coordinate_scale': 1.0, 'has_skylight': True, 'has_ceiling': False, 'ambient_light': 0.34, 'fixed_time': 18000,
    'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0, 'piglin_safe': True, 'bed_works': False, 'respawn_anchor_works': False, 'has_raids': False,
    'logical_height': 256, 'min_y': 0, 'height': 256, 'infiniburn': '#minecraft:infiniburn_overworld', 'effects': f'{M}:plane'})
w(f'{D}/{M}/dimension/plane.json', {'type': f'{M}:plane', 'generator': {'type': f'{M}:plane', 'biome_source': {'type': 'minecraft:fixed', 'biome': f'{M}:plane'}}})
w(f'{D}/{M}/worldgen/biome/plane.json', {
    'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.0,
    'effects': {'sky_color': 0x10164A, 'fog_color': 0x241A5C, 'water_color': 0x8F6EE3, 'water_fog_color': 0x3C31BF, 'grass_color': 0x8FCAFF, 'foliage_color': 0x9CCFD2,
                'particle': {'options': {'type': f'{M}:dream_dust'}, 'probability': 0.0012}},
    'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': []})

# ---------------------------------------------------------------- tags
tag('items', M, 'crosses_layers', [f'{M}:dream_vial', f'{M}:nightmare_seed', f'{M}:dream_spindle', f'{M}:dreamer_needle', f'{M}:raw_onirite', f'{M}:mature_onirite', f'{M}:reinforced_onirite'])
tag('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:stone_bed', f'{M}:dreamstone', f'{M}:alarm_clock', f'{M}:moth_lantern', f'{M}:dream_lode',
    f'{M}:moon_basin', f'{M}:dream_still', f'{M}:bed_leash', f'{M}:night_light', f'{M}:sleep_trap', f'{M}:terror_trophy', f'{M}:shifting_brick', f'{M}:onirite_ore', f'{M}:rain_well'])
tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:dreamer_headboard', f'{M}:spinning_wheel', f'{M}:interpreter_table', f'{M}:music_box', f'{M}:sleep_log', f'{M}:sleep_planks', f'{M}:sleep_bed'])
tag('blocks', 'minecraft', 'mineable/hoe', [f'{M}:sleep_leaves'])
for kind in ('blocks', 'items'):
    tag(kind, 'minecraft', 'logs_that_burn', [f'{M}:sleep_log'])
    tag(kind, 'minecraft', 'planks', [f'{M}:sleep_planks'])
    tag(kind, 'minecraft', 'leaves', [f'{M}:sleep_leaves'])
    tag(kind, 'minecraft', 'saplings', [f'{M}:sleep_sapling'])

# ---------------------------------------------------------------- loot and recipes
for b in ['sleep_log', 'sleep_planks', 'sleep_sapling', 'moon_glass', 'shifting_brick', 'rain_well']:
    block_self(b)
w(f'{D}/{M}/loot_tables/blocks/onirite_ore.json', {'type': 'minecraft:block', 'pools': [pool([item(f'{M}:raw_onirite')])]})
w(f'{D}/{M}/loot_tables/blocks/sleep_leaves.json', {'type': 'minecraft:block', 'pools': [pool([item(f'{M}:sleep_sapling')], conditions=[chance(0.07)])]})
shapeless('sleep_planks', [f'{M}:sleep_log'], 'sleep_planks', 4)
shapeless('unfinished_needle', ['minecraft:gold_ingot', f'{M}:tangled_thread', f'{M}:nightmare_sting'], 'unfinished_needle')
w(f'{D}/{M}/recipes/needle_threading.json', {'type': f'{M}:needle_threading', 'category': 'misc'})

# ---------------------------------------------------------------- sounds
SOUNDS.update({'dream.edge_tear': (['edge_tear1', 'edge_tear2'], False), 'dream.rift_pass': (['rift_pass'], False), 'ambient.rift': (['rift_hum'], False)})

# ---------------------------------------------------------------- models
for n in ['raw_onirite', 'mature_onirite', 'reinforced_onirite', 'unfinished_needle']:
    imodel(n)
imodel('dreamer_needle', parent='minecraft:item/handheld')
w(f'{A}/models/item/sleep_sapling.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:block/sleep_sapling'}})
for b, m in [('sleep_log', 'sleep_log'), ('sleep_planks', 'sleep_planks'), ('sleep_leaves', 'sleep_leaves'), ('moon_glass', 'moon_glass'), ('shifting_brick', 'shifting_brick'),
             ('onirite_ore', 'onirite_ore'), ('rain_well', 'rain_well')]:
    w(f'{A}/models/item/{b}.json', {'parent': f'{M}:block/{m}'})
w(f'{A}/models/block/sleep_log.json', {'parent': 'minecraft:block/cube_column', 'textures': {'end': f'{M}:block/sleep_log_top', 'side': f'{M}:block/sleep_log'}})
w(f'{A}/models/block/sleep_log_horizontal.json', {'parent': 'minecraft:block/cube_column_horizontal', 'textures': {'end': f'{M}:block/sleep_log_top', 'side': f'{M}:block/sleep_log'}})
w(f'{A}/blockstates/sleep_log.json', {'variants': {'axis=y': {'model': f'{M}:block/sleep_log'}, 'axis=z': {'model': f'{M}:block/sleep_log_horizontal', 'x': 90},
                                                   'axis=x': {'model': f'{M}:block/sleep_log_horizontal', 'x': 90, 'y': 90}}})
cube_all('sleep_planks'); cube_all('onirite_ore')
w(f'{A}/models/block/sleep_leaves.json', {'parent': 'minecraft:block/leaves', 'textures': {'all': f'{M}:block/sleep_leaves'}})
w(f'{A}/blockstates/sleep_leaves.json', {'variants': {'': {'model': f'{M}:block/sleep_leaves'}}})
w(f'{A}/models/block/sleep_sapling.json', {'parent': 'minecraft:block/cross', 'textures': {'cross': f'{M}:block/sleep_sapling'}})
w(f'{A}/blockstates/sleep_sapling.json', {'variants': {'': {'model': f'{M}:block/sleep_sapling'}}})
for name, tex in [('moon_glass', 'moon_glass'), ('moon_glass_dark', 'moon_glass_dark'), ('shifting_brick', 'shifting_brick'), ('shifting_brick_open', 'shifting_brick_open')]:
    w(f'{A}/models/block/{name}.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{M}:block/{tex}'}})
w(f'{A}/blockstates/moon_glass.json', {'variants': {'lit=true': {'model': f'{M}:block/moon_glass'}, 'lit=false': {'model': f'{M}:block/moon_glass_dark'}}})
w(f'{A}/blockstates/shifting_brick.json', {'variants': {'solid=true': {'model': f'{M}:block/shifting_brick'}, 'solid=false': {'model': f'{M}:block/shifting_brick_open'}}})
# the well: a step, four low walls round it, and the water standing between them
T = {'m': f'{M}:block/rain_well', 't': f'{M}:block/rain_well_top', 'particle': f'{M}:block/rain_well'}
_in = {'north': ('#m', [4, 4, 12, 8]), 'south': ('#m', [4, 4, 12, 8]), 'west': ('#m', [4, 4, 12, 8]), 'east': ('#m', [4, 4, 12, 8])}       # the wet inner side
_wt = {'north': '#m', 'south': '#m', 'west': '#m', 'east': '#m', 'up': '#t', 'down': '#m'}
model('rain_well', T, [solid([2, 0, 2], [14, 2, 14], _wt),
                       solid([2, 2, 2], [14, 6, 4], _wt, 'north west east up', south=('#m', [2, 4, 14, 8])), solid([2, 2, 12], [14, 6, 14], _wt, 'south west east up', north=('#m', [2, 4, 14, 8])),
                       solid([2, 2, 4], [4, 6, 12], _wt, 'west up', east=_in['east']), solid([12, 2, 4], [14, 6, 12], _wt, 'east up', west=_in['west']),
                       box([4, 4.5, 4], [12, 4.5, 12], {'up': face('#t', [4, 4, 12, 12])})])
w(f'{A}/blockstates/rain_well.json', {'variants': {'': {'model': f'{M}:block/rain_well'}}})
