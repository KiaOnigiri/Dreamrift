# The data of the third stage: stations, sleep blocks, potions, nightmares. Run from gen_data.py, which gives it w, tag, shaped, shapeless, pool, item, count, chance and the rest.

# ---------------------------------------------------------------- tags
tag('items', M, 'crosses_layers', [f'{M}:dream_vial', f'{M}:nightmare_seed'])
tag('items', M, 'passes_to_waking', [f'{M}:dream_fragment', f'{M}:villager_token', f'{M}:nightmare_scrap', f'{M}:dream_essence', f'{M}:story_page'])
tag('items', 'minecraft', 'arrows', [f'{M}:sleepy_dart'])
tag('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:stone_bed', f'{M}:dreamstone', f'{M}:alarm_clock', f'{M}:moth_lantern', f'{M}:dream_lode',
    f'{M}:moon_basin', f'{M}:dream_still', f'{M}:bed_leash', f'{M}:night_light', f'{M}:sleep_trap'])
tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:dreamer_headboard', f'{M}:spinning_wheel', f'{M}:interpreter_table', f'{M}:music_box'])
tag('worldgen/structure', M, 'on_dream_maps', [f'{M}:sleep_shrine'])

# ---------------------------------------------------------------- loot
entity_loot('shade', [pool([item(f'{M}:dream', [count(1, 3)])]), pool([item(f'{M}:nightmare_scrap')], conditions=[chance(0.15)])])
for b in ['spinning_wheel', 'dream_still', 'moon_basin', 'interpreter_table', 'dream_mobile', 'sleep_incense', 'sleep_trap', 'music_box', 'night_light', 'wind_chimes', 'bed_leash', 'sleep_grass']:
    block_self(b)

# ---------------------------------------------------------------- recipes
def station(name, kind, parts, result, n=1, time=100):
    w(f'{D}/{M}/recipes/{name}.json', {'type': f'{M}:station', 'station': kind,
        'parts': [{'ingredient': ({'tag': p[1:]} if p.startswith('#') else {'item': p}), 'count': c} for p, c in parts],
        'result': {'item': f'{M}:{result}', 'count': n}, 'time': time})

shaped('spinning_wheel', ['S S', 'SCS', 'PPP'], {'S': 'minecraft:stick', 'C': f'{M}:sleep_core', 'P': '#minecraft:planks'}, 'spinning_wheel')
shaped('moon_basin', ['A A', 'ACA', ' K '], {'A': 'minecraft:amethyst_shard', 'C': f'{M}:sleep_core', 'K': 'minecraft:cauldron'}, 'moon_basin')
shaped('interpreter_table', [' F ', ' D ', ' L '], {'F': 'minecraft:feather', 'D': f'{M}:dream_fragment', 'L': 'minecraft:lectern'}, 'interpreter_table')
shaped('dream_still', ['GCG', 'CBC', 'C C'], {'G': 'minecraft:glass', 'C': 'minecraft:copper_ingot', 'B': 'minecraft:brewing_stand'}, 'dream_still')
shaped('night_light', [' D ', 'DLD', ' D '], {'D': f'#{M}:dreams', 'L': 'minecraft:lantern'}, 'night_light')
shaped('music_box', [' D ', 'GNG', ' G '], {'D': f'#{M}:dreams', 'G': 'minecraft:gold_ingot', 'N': 'minecraft:note_block'}, 'music_box')
shaped('sleepy_dart', [' A ', 'ASA', ' A '], {'A': 'minecraft:arrow', 'S': f'{M}:sleepy_sand'}, 'sleepy_dart', 4)
shaped('lullaby_flute', [' BS', ' B ', 'D  '], {'B': 'minecraft:bamboo', 'S': 'minecraft:string', 'D': f'#{M}:dreams'}, 'lullaby_flute')
shaped('wind_chimes', [' S ', 'TTT', 'NNN'], {'S': 'minecraft:stick', 'T': 'minecraft:string', 'N': 'minecraft:gold_nugget'}, 'wind_chimes')
shapeless('nightmare_seed', [f'#{M}:dreams', f'#{M}:dreams', f'#{M}:dreams', f'#{M}:dreams', 'minecraft:fermented_spider_eye'], 'nightmare_seed')
shapeless('sleep_incense', ['#minecraft:candles', f'{M}:sleep_grass'], 'sleep_incense')
shapeless('sleepy_tea', ['minecraft:potion', f'{M}:sleep_grass', 'minecraft:sugar'], 'sleepy_tea')
shapeless('sleep_trap', ['minecraft:stone_pressure_plate', f'{M}:sleepy_sand'], 'sleep_trap')
shapeless('bed_leash', ['minecraft:lead', 'minecraft:iron_ingot'], 'bed_leash')
station('dream_thread', 'spinning_wheel', [(f'{M}:tangled_thread', 1), (f'#{M}:dreams', 4)], 'dream_thread', 2, 120)
station('dream_mobile', 'spinning_wheel', [('minecraft:stick', 2), (f'{M}:dream_thread', 2), (f'{M}:dream_essence', 1)], 'dream_mobile', 1, 200)

# ---------------------------------------------------------------- item models
for n in ['dream_thread', 'moon_water', 'dream_essence', 'nightmare_scrap', 'nightmare_seed', 'potion_page', 'sleepy_tea', 'sleepy_dart', 'night_light', 'wind_chimes', 'dream_mobile', 'sleep_incense']:
    imodel(n)
imodel('lullaby_flute', parent='minecraft:item/handheld')
imodel('nightmare_blade', parent='minecraft:item/handheld')
w(f'{A}/models/item/sleep_grass.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:block/sleep_grass'}})
for b, m in [('spinning_wheel', 'spinning_wheel'), ('dream_still', 'dream_still'), ('moon_basin', 'moon_basin_0'), ('interpreter_table', 'interpreter_table'), ('music_box', 'music_box'),
             ('sleep_trap', 'sleep_trap'), ('bed_leash', 'bed_leash')]:
    w(f'{A}/models/item/{b}.json', {'parent': f'{M}:block/{m}'})

# ---------------------------------------------------------------- block models
def auto(tex, sides=('north', 'south', 'east', 'west', 'up', 'down')):
    return {d: face(tex) for d in sides}
def model(name, textures, elements, cutout=True, extra=None):
    m = {'parent': 'minecraft:block/block', 'textures': textures, 'elements': elements}
    if cutout:
        m['render_type'] = 'minecraft:cutout'
    if extra:
        m.update(extra)
    w(f'{A}/models/block/{name}.json', m)
def facing_states(name, variants):
    """variants: {'working=false': 'model', ...} -> all four facings of each."""
    out = {}
    for key, mdl in variants.items():
        for d in ROT:
            out[(f'facing={d},' + key) if key else f'facing={d}'] = {'model': f'{M}:block/{mdl}', 'y': ROT[d]}
    w(f'{A}/blockstates/{name}.json', {'variants': out})
V = 'minecraft:block/'

# spinning wheel: a bench, two posts, the wheel between them, and a distaff with a tuft of wool
def spinning_wheel(name, wheel):
    els = [box([1, 0, 4], [15, 2, 12], auto('#wood')),
           box([2, 2, 7], [4, 10, 9], auto('#wood', ('north', 'south', 'east', 'west', 'up'))), box([9, 2, 7], [11, 10, 9], auto('#wood', ('north', 'south', 'east', 'west', 'up'))),
           box([0, 2, 7.9], [13, 15, 8.1], {'north': face('#wheel', [16, 0, 0, 16]), 'south': face('#wheel', [0, 0, 16, 16])}),
           box([13, 2, 7.5], [14, 14, 8.5], auto('#wood', ('north', 'south', 'east', 'west', 'up'))),
           box([12, 11, 6.5], [15, 15, 9.5], auto('#wool'))]
    model(name, {'wood': V + 'spruce_planks', 'wheel': f'{M}:block/{wheel}', 'wool': V + 'white_wool', 'particle': V + 'spruce_planks'}, els)
spinning_wheel('spinning_wheel', 'spinning_wheel_wheel'); spinning_wheel('spinning_wheel_on', 'spinning_wheel_wheel_spin')
facing_states('spinning_wheel', {'working=false': 'spinning_wheel', 'working=true': 'spinning_wheel_on'})

# dream still: a copper pot, a glass bulb over it, a pipe bending down to a small flask
def dream_still(name, glass):
    els = [box([3, 0, 3], [12, 8, 12], auto('#copper')), box([5.5, 8, 5.5], [9.5, 10, 9.5], auto('#copper', ('north', 'south', 'east', 'west'))),
           box([4, 10, 4], [11, 16, 11], auto('#glass')),
           box([11, 13, 7], [15, 14, 8], auto('#copper', ('north', 'south', 'up', 'down'))), box([14, 6, 7], [15, 13, 8], auto('#copper', ('north', 'south', 'east', 'west'))),
           box([13, 0, 6], [16, 6, 9], auto('#flask'))]
    model(name, {'copper': V + 'cut_copper', 'glass': f'{M}:block/{glass}', 'flask': f'{M}:block/still_flask', 'particle': V + 'cut_copper'}, els)
dream_still('dream_still', 'still_glass'); dream_still('dream_still_on', 'still_glass_on')
facing_states('dream_still', {'working=false': 'dream_still', 'working=true': 'dream_still_on'})

# moon basin: a stone foot, a stem, a wide bowl, and the water in it
def moon_basin(level):
    s = '#stone'
    els = [box([5, 0, 5], [11, 3, 11], auto(s)), box([6, 3, 6], [10, 6, 10], auto(s, ('north', 'south', 'east', 'west'))),
           box([1, 6, 1], [15, 7, 15], auto(s)),
           box([1, 7, 1], [15, 11, 2], auto(s)), box([1, 7, 14], [15, 11, 15], auto(s)), box([1, 7, 2], [2, 11, 14], auto(s)), box([14, 7, 2], [15, 11, 14], auto(s))]
    if level:
        els.append(box([2, 7, 2], [14, 7 + level, 14], {'up': face('#water')}))
    model(f'moon_basin_{level}', {'stone': V + 'polished_andesite', 'water': f'{M}:block/moon_water', 'particle': V + 'polished_andesite'}, els)
for lv in range(4):
    moon_basin(lv)
w(f'{A}/blockstates/moon_basin.json', {'variants': {f'water={i}': {'model': f'{M}:block/moon_basin_{min(i, 3)}'} for i in range(7)}})

# interpreter's table: a broad foot, a post, a carved top; with the Sonnik on it, the book lies open
def interpreter(name, book):
    els = [box([0, 0, 0], [16, 2, 16], auto('#side')), box([4, 2, 4], [12, 12, 12], auto('#side', ('north', 'south', 'east', 'west'))),
           box([0, 12, 0], [16, 15, 16], {'north': face('#side'), 'south': face('#side'), 'east': face('#side'), 'west': face('#side'), 'up': face('#top'), 'down': face('#side')})]
    if book:
        els.append(box([2, 15, 4], [14, 16, 12], {'north': face('#pages', [0, 0, 12, 1]), 'south': face('#pages', [0, 0, 12, 1]), 'east': face('#pages', [0, 0, 8, 1]), 'west': face('#pages', [0, 0, 8, 1]),
                                                  'up': face('#book', [2, 4, 14, 12])}))
    model(name, {'side': V + 'dark_oak_planks', 'top': f'{M}:block/interpreter_top', 'book': f'{M}:block/interpreter_book', 'pages': V + 'birch_planks', 'particle': V + 'dark_oak_planks'}, els)
interpreter('interpreter_table', False); interpreter('interpreter_table_book', True)
facing_states('interpreter_table', {'book=false': 'interpreter_table', 'book=true': 'interpreter_table_book'})

# dream mobile: a hoop on a string, with threads and charms hanging under it
def mobile(name, charms):
    els = [box([7.5, 12, 7.5], [8.5, 16, 8.5], auto('#string', ('north', 'south', 'east', 'west'))),
           box([3, 11.9, 3], [13, 12, 13], {'up': face('#ring'), 'down': face('#ring')}),
           box([3, 3, 7.95], [13, 12, 8.05], {'north': face('#charms', [3, 4, 13, 13]), 'south': face('#charms', [3, 4, 13, 13])}),
           box([7.95, 3, 3], [8.05, 12, 13], {'east': face('#charms', [3, 4, 13, 13]), 'west': face('#charms', [3, 4, 13, 13])})]
    model(name, {'string': V + 'white_wool', 'ring': f'{M}:block/mobile_ring', 'charms': f'{M}:block/{charms}', 'particle': f'{M}:block/mobile_ring'}, els, extra={'ambientocclusion': False})
mobile('dream_mobile', 'mobile_charms'); mobile('dream_mobile_filled', 'mobile_charms_lit')
w(f'{A}/blockstates/dream_mobile.json', {'variants': {'filled=false': {'model': f'{M}:block/dream_mobile'}, 'filled=true': {'model': f'{M}:block/dream_mobile_filled'}}})

# sleepy incense: a clay dish and a cone on it
def incense(name, tex):
    els = [box([5, 0, 5], [11, 1, 11], auto('#dish')), box([6.5, 1, 6.5], [9.5, 3, 9.5], auto('#cone', ('north', 'south', 'east', 'west'))),
           box([7, 3, 7], [9, 5, 9], auto('#cone', ('north', 'south', 'east', 'west', 'up')))]
    model(name, {'dish': V + 'terracotta', 'cone': f'{M}:block/{tex}', 'particle': V + 'terracotta'}, els)
incense('sleep_incense', 'incense'); incense('sleep_incense_lit', 'incense_lit')
w(f'{A}/blockstates/sleep_incense.json', {'variants': {'lit=false': {'model': f'{M}:block/sleep_incense'}, 'lit=true': {'model': f'{M}:block/sleep_incense_lit'}}})

model('sleep_trap', {'top': f'{M}:block/sleep_trap', 'particle': f'{M}:block/sleep_trap'},
      [box([1, 0, 1], [15, 1, 15], {'up': face('#top'), 'down': face('#top'), 'north': face('#top', [1, 0, 15, 1]), 'south': face('#top', [1, 0, 15, 1]), 'east': face('#top', [1, 0, 15, 1]), 'west': face('#top', [1, 0, 15, 1])})])
w(f'{A}/blockstates/sleep_trap.json', {'variants': {'': {'model': f'{M}:block/sleep_trap'}}})

# music box: a little chest; open, its lid stands up and the drum and a dancer show
def music_box(name, playing):
    els = [box([3, 0, 4], [13, 5, 12], {'north': face('#side'), 'south': face('#side'), 'east': face('#side'), 'west': face('#side'), 'up': face('#inside'), 'down': face('#side')})]
    if playing:
        els += [box([3, 5, 11], [13, 11, 12], {'north': face('#lid'), 'south': face('#lid'), 'east': face('#side'), 'west': face('#side'), 'up': face('#side')}),
                box([5, 5, 6], [11, 6.5, 8], auto('#gold')), box([7.5, 5, 8.5], [8.5, 9, 9.5], auto('#dancer', ('north', 'south', 'east', 'west', 'up')))]
    else:
        els.append(box([3, 5, 4], [13, 7, 12], {'north': face('#side'), 'south': face('#side'), 'east': face('#side'), 'west': face('#side'), 'up': face('#lid')}))
    model(name, {'side': f'{M}:block/music_box_side', 'lid': f'{M}:block/music_box_lid', 'inside': f'{M}:block/music_box_inside', 'gold': V + 'gold_block', 'dancer': V + 'white_wool',
                 'particle': f'{M}:block/music_box_side'}, els)
music_box('music_box', False); music_box('music_box_playing', True)
w(f'{A}/blockstates/music_box.json', {'variants': {'playing=false': {'model': f'{M}:block/music_box'}, 'playing=true': {'model': f'{M}:block/music_box_playing'}}})

w(f'{A}/models/block/night_light.json', {'parent': 'minecraft:block/template_lantern', 'render_type': 'minecraft:cutout', 'textures': {'lantern': f'{M}:block/night_light'}})
w(f'{A}/blockstates/night_light.json', {'variants': {'': {'model': f'{M}:block/night_light'}}})

# wind chimes: a small disc under the ceiling, tubes of different length, a clapper
tubes = [(5, 4, 5), (10, 6, 5), (5, 5, 10), (10, 3, 10)]
els = [box([7.5, 15, 7.5], [8.5, 16, 8.5], auto('#string', ('north', 'south', 'east', 'west'))), box([4.5, 14, 4.5], [11.5, 15, 11.5], auto('#wood'))]
for x, y, z in tubes:
    els.append(box([x, y, z], [x + 1, 14, z + 1], auto('#gold', ('north', 'south', 'east', 'west', 'down'))))
els += [box([7.75, 6, 7.75], [8.25, 14, 8.25], auto('#string', ('north', 'south', 'east', 'west'))), box([7, 5, 7], [9, 6, 9], auto('#wood'))]
model('wind_chimes', {'string': V + 'white_wool', 'wood': V + 'spruce_planks', 'gold': V + 'gold_block', 'particle': V + 'gold_block'}, els)
w(f'{A}/blockstates/wind_chimes.json', {'variants': {'': {'model': f'{M}:block/wind_chimes'}}})

model('bed_leash', {'iron': V + 'iron_block', 'rope': V + 'brown_wool', 'particle': V + 'iron_block'},
      [box([7, 0, 7], [9, 11, 9], auto('#iron', ('north', 'south', 'east', 'west'))), box([6, 11, 6], [10, 12, 10], auto('#iron')), box([6, 0, 6], [10, 1, 10], auto('#iron')),
       box([6.5, 5, 6.5], [9.5, 8, 9.5], auto('#rope', ('north', 'south', 'east', 'west', 'up', 'down')))])
w(f'{A}/blockstates/bed_leash.json', {'variants': {'': {'model': f'{M}:block/bed_leash'}}})

w(f'{A}/models/block/sleep_grass.json', {'parent': 'minecraft:block/cross', 'render_type': 'minecraft:cutout', 'textures': {'cross': f'{M}:block/sleep_grass'}})
w(f'{A}/blockstates/sleep_grass.json', {'variants': {'': {'model': f'{M}:block/sleep_grass'}}})

for kind, tex in ((0, 'trace_footprints'), (1, 'trace_shadow')):
    model(f'nightmare_trace_{kind}', {'mark': f'{M}:block/{tex}', 'particle': f'{M}:block/{tex}'}, [box([0, 0.1, 0], [16, 0.1, 16], {'up': face('#mark'), 'down': face('#mark')})],
          extra={'ambientocclusion': False, 'render_type': 'minecraft:translucent'})
w(f'{A}/blockstates/nightmare_trace.json', {'variants': {f'facing={d},kind={k}': {'model': f'{M}:block/nightmare_trace_{k}', 'y': ROT[d]} for d in ROT for k in (0, 1)}})

def flame(name, tex):
    els = [box([6, 0, 6], [10, 2, 10], auto('#bowl')),
           {'from': [4, 2, 8], 'to': [12, 12, 8], 'rotation': {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}, 'shade': False, 'faces': {'north': face('#fire', [4, 4, 12, 14]), 'south': face('#fire', [4, 4, 12, 14])}},
           {'from': [8, 2, 4], 'to': [8, 12, 12], 'rotation': {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45}, 'shade': False, 'faces': {'east': face('#fire', [4, 4, 12, 14]), 'west': face('#fire', [4, 4, 12, 14])}}]
    model(name, {'bowl': V + 'polished_blackstone', 'fire': f'{M}:block/{tex}', 'particle': V + 'polished_blackstone'}, els, extra={'ambientocclusion': False})
flame('dream_flame', 'dream_flame'); flame('dream_flame_out', 'dream_flame_out')
w(f'{A}/blockstates/dream_flame.json', {'variants': {'lit=true': {'model': f'{M}:block/dream_flame'}, 'lit=false': {'model': f'{M}:block/dream_flame_out'}}})

# ---------------------------------------------------------------- sounds
SOUNDS.update({
    'block.spinning_wheel.spin': (['wheel_spin'], False), 'block.dream_still.bubble': (['still_bubble1', 'still_bubble2'], False), 'block.station.done': (['station_done'], False),
    'block.moon_basin.fill': (['basin_fill'], False), 'block.music_box.play': (['music_box'], True), 'block.wind_chimes.ring': (['wind_chimes1', 'wind_chimes2'], False),
    'item.lullaby_flute.play': (['flute'], False), 'item.nightmare_seed.plant': (['seed_plant'], False),
    'entity.nightmare.ambient': (['nightmare_ambient1', 'nightmare_ambient2'], False), 'entity.nightmare.hurt': (['nightmare_hurt'], False), 'entity.nightmare.death': (['nightmare_death'], False),
    'entity.nightmare.strike': (['nightmare_strike'], False), 'entity.nightmare.lunge': (['nightmare_lunge'], False), 'entity.nightmare.fade': (['nightmare_fade'], False),
    'dream.nightmare_solved': (['nightmare_solved'], False), 'dream.clock_strike': (['clock_strike'], False), 'ambient.nightmare': (['nightmare_loop'], True),
})

# ================================================================ the rest of the third stage: places, the abode, dreams of places and of the great
MC = 'minecraft:'
STRUCTS = {
    'moon_glade': (28, 10, 518230071, ['forest', 'birch_forest', 'old_growth_birch_forest', 'flower_forest', 'dark_forest', 'cherry_grove', 'meadow']),
    'sleepy_well': (34, 12, 904411289, ['plains', 'sunflower_plains', 'savanna', 'taiga', 'forest', 'meadow', 'birch_forest']),
    'dreamers_circle': (40, 14, 230955417, ['plains', 'meadow', 'snowy_plains', 'windswept_hills', 'taiga', 'savanna_plateau', 'sunflower_plains']),
    'thin_place': (72, 30, 771030442, ['plains', 'forest', 'taiga', 'savanna', 'desert', 'swamp', 'snowy_plains', 'badlands', 'jungle', 'meadow', 'dark_forest', 'birch_forest']),
    'abode': (36, 14, 660127733, ['taiga', 'old_growth_pine_taiga', 'old_growth_spruce_taiga', 'snowy_taiga', 'windswept_hills', 'windswept_forest', 'dark_forest', 'meadow', 'forest']),
}
for kind, (spacing, separation, salt, biomes) in STRUCTS.items():
    w(f'{D}/{M}/worldgen/structure/{kind}.json', {'type': f'{M}:built', 'kind': kind, 'biomes': f'#{M}:has_structure/{kind}', 'spawn_overrides': {}, 'step': 'surface_structures',
                                                 'terrain_adaptation': 'beard_thin'})
    w(f'{D}/{M}/worldgen/structure_set/{kind}.json', {'structures': [{'structure': f'{M}:{kind}', 'weight': 1}],
                                                     'placement': {'type': 'minecraft:random_spread', 'spacing': spacing, 'separation': separation, 'salt': salt}})
    tag('worldgen/biome', M, f'has_structure/{kind}', [MC + b for b in biomes])
tag('worldgen/structure', M, 'on_dream_maps', [f'{M}:sleep_shrine', f'{M}:abode', f'{M}:moon_glade', f'{M}:sleepy_well', f'{M}:dreamers_circle'])
tag('worldgen/structure', M, 'omen/village', ['#minecraft:village'])
tag('worldgen/structure', M, 'omen/temple', [MC + 'desert_pyramid', MC + 'jungle_pyramid'])
tag('worldgen/structure', M, 'omen/mine', ['#minecraft:mineshaft'])
tag('worldgen/structure', M, 'omen/ship', ['#minecraft:shipwreck'])
tag('worldgen/structure', M, 'omen/abode', [f'{M}:abode'])
tag('worldgen/structure', M, 'omen/place', [f'{M}:moon_glade', f'{M}:sleepy_well', f'{M}:dreamers_circle'])

w(f'{D}/{M}/loot_tables/chests/abode.json', {'type': 'minecraft:chest', 'pools': [
    pool([item(f'{M}:night_candle')]), pool([item(f'{M}:tangled_thread', [count(2, 4)])]),
    pool([item(f'{M}:potion_page')], conditions=[chance(0.6)]),
    pool([item('minecraft:paper', [count(1, 4)], 3), item('minecraft:candle', [count(1, 2)], 3), item('minecraft:bone', [count(1, 3)], 2), item('minecraft:book', None, 2),
          item('minecraft:string', [count(1, 3)], 2), item(f'{M}:sleepy_sand', [count(1, 2)], 1)], rolls={'type': 'minecraft:uniform', 'min': 3, 'max': 5})]})
entity_loot('sleepwalker', [pool([item(f'{M}:tangled_thread')], conditions=[chance(0.5)]), pool([item(f'{M}:potion_page')], conditions=[chance(0.1)])])
block_self('night_candle')

dream('cloister', entities=[f'{M}:sleepwalker'], radius=10, ground=mc('stone_bricks'), soil=mc('cobblestone'), pillar=mc('stone_brick_wall'), pillars=8, pillar_height=4,
      scatter=[{'block': mc('soul_lantern'), 'chance': 0.02}, {'block': mc('candle'), 'chance': 0.03}, {'block': mc('cobweb'), 'chance': 0.02}], motes=12, shades=1, shade=f'{M}:sleepless', dark=True)
dream('place_village', group='place', radius=11, ground=mc('grass_block'), soil=mc('dirt'), scatter=[{'block': mc('hay_block'), 'chance': 0.02}, {'block': mc('lantern'), 'chance': 0.02},
      {'block': mc('poppy'), 'chance': 0.05}, {'block': mc('cornflower'), 'chance': 0.04}], log=mc('oak_log'), leaves=mc('oak_leaves'), trees=2, motes=8)
dream('place_mine', group='place', radius=10, ground=mc('stone'), soil=mc('deepslate'), pillar=mc('oak_fence'), pillars=10, pillar_height=3,
      scatter=[{'block': mc('rail'), 'chance': 0.06}, {'block': mc('torch'), 'chance': 0.03}, {'block': mc('cobweb'), 'chance': 0.02}, {'block': mc('raw_iron_block'), 'chance': 0.01}], motes=8)
dream('place_ship', group='place', radius=10, ground=mc('spruce_planks'), soil=mc('oak_planks'), pool=mc('water'), pillar=mc('spruce_log'), pillars=3, pillar_height=5,
      scatter=[{'block': mc('barrel'), 'chance': 0.03}, {'block': mc('chest'), 'chance': 0.0}, {'block': mc('white_wool'), 'chance': 0.02}], motes=8)
dream('place_temple', group='place', radius=10, ground=mc('sandstone'), soil=mc('sand'), pillar=mc('chiseled_sandstone'), pillars=8, pillar_height=4,
      scatter=[{'block': mc('orange_terracotta'), 'chance': 0.04}, {'block': mc('dead_bush'), 'chance': 0.03}, {'block': mc('torch'), 'chance': 0.02}], motes=8)
dream('place_stronghold', group='place', radius=10, ground=mc('stone_bricks'), soil=mc('cobblestone'), pillar=mc('bookshelf'), pillars=10, pillar_height=3,
      scatter=[{'block': mc('lantern'), 'chance': 0.02}, {'block': mc('mossy_stone_bricks'), 'chance': 0.0}, {'block': mc('lectern'), 'chance': 0.01}], motes=8)
dream('place_city', group='place', radius=12, ground=mc('deepslate_tiles'), soil=mc('deepslate'), pillar=mc('polished_deepslate'), pillars=10, pillar_height=5,
      scatter=[{'block': mc('gray_wool'), 'chance': 0.05}, {'block': mc('candle'), 'chance': 0.03}], motes=10, dark=True)
dream('place_nether', group='place', radius=10, ground=mc('netherrack'), soil=mc('netherrack'), pillar=mc('basalt'), pillars=8, pillar_height=5,
      scatter=[{'block': mc('soul_sand'), 'chance': 0.06}, {'block': mc('crimson_roots'), 'chance': 0.05}, {'block': mc('magma_block'), 'chance': 0.02}], motes=14, dark=True)
dream('place_end', group='place', radius=12, ground=mc('end_stone_bricks'), soil=mc('end_stone'), pillar=mc('purpur_pillar'), pillars=8, pillar_height=6,
      scatter=[{'block': mc('end_rod'), 'chance': 0.02}, {'block': mc('purpur_block'), 'chance': 0.04}], motes=14)
dream('great_guardian', group='great', radius=12, ground=mc('prismarine_bricks'), soil=mc('dark_prismarine'), pool=mc('water'), pillar=mc('prismarine'), pillars=10, pillar_height=5,
      scatter=[{'block': mc('sea_lantern'), 'chance': 0.03}, {'block': mc('wet_sponge'), 'chance': 0.01}, {'block': mc('water'), 'chance': 0.06}], motes=16)
dream('great_warden', group='great', radius=12, ground=mc('sculk'), soil=mc('deepslate'), pillar=mc('deepslate_tiles'), pillars=9, pillar_height=5,
      scatter=[{'block': mc('sculk_catalyst'), 'chance': 0.01}, {'block': mc('gray_wool'), 'chance': 0.04}], motes=16, dark=True)
dream('great_egg', group='great', radius=12, ground=mc('end_stone'), soil=mc('end_stone'), pillar=mc('obsidian'), pillars=8, pillar_height=7,
      scatter=[{'block': mc('end_rod'), 'chance': 0.02}, {'block': mc('chorus_flower'), 'chance': 0.02}], motes=18)

def place(name, template, reward, structures='', dimension='', rule=''):
    o = {'template': template, 'reward': reward}
    if structures: o['structures'] = structures
    if dimension: o['dimension'] = dimension
    if rule: o['rule'] = rule
    w(f'{D}/{M}/dreamrift_places/{name}.json', o)
place('village', 'place_village', 'village', '#minecraft:village')
place('mineshaft', 'place_mine', 'mine', '#minecraft:mineshaft')
place('shipwreck', 'place_ship', 'ship', '#minecraft:shipwreck', rule='mire')
place('temple', 'place_temple', 'temple', 'minecraft:desert_pyramid,minecraft:jungle_pyramid')
place('stronghold', 'place_stronghold', 'stronghold', 'minecraft:stronghold')
place('ancient_city', 'place_city', 'ancient_city', 'minecraft:ancient_city', rule='silence')
place('end_city', 'place_end', 'end_city', 'minecraft:end_city')
place('nether', 'place_nether', 'nether', dimension='minecraft:the_nether', rule='darkness')

for n in ['night_candle', 'story_page', 'villager_keepsake']:
    imodel(n)
w(f'{A}/models/item/sleepwalker_spawn_egg.json', {'parent': 'minecraft:item/template_spawn_egg'})
def candle(name, tex):
    model(name, {'wax': f'{M}:block/{tex}', 'particle': f'{M}:block/{tex}'},
          [box([7, 0, 7], [9, 7, 9], {'north': face('#wax', [0, 0, 2, 7]), 'south': face('#wax', [2, 0, 4, 7]), 'east': face('#wax', [4, 0, 6, 7]), 'west': face('#wax', [6, 0, 8, 7]),
                                      'up': face('#wax', [8, 0, 10, 2]), 'down': face('#wax', [8, 2, 10, 4])}),
           box([7.75, 7, 7.75], [8.25, 8.5, 8.25], {d: face('#wax', [10, 0, 11, 2]) for d in ('north', 'south', 'east', 'west', 'up')})])
candle('night_candle', 'night_candle'); candle('night_candle_lit', 'night_candle_lit')
w(f'{A}/blockstates/night_candle.json', {'variants': {'lit=false': {'model': f'{M}:block/night_candle'}, 'lit=true': {'model': f'{M}:block/night_candle_lit'}}})
w(f'{A}/models/block/dream_gap.json', {'parent': 'minecraft:block/cube_all', 'render_type': 'minecraft:translucent', 'textures': {'all': f'{M}:block/dream_gap'}})
w(f'{A}/blockstates/dream_gap.json', {'variants': {'': {'model': f'{M}:block/dream_gap'}}})
