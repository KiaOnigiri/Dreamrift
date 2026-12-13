# The data of the fifth stage, fourth part: the dreamer's workbench and what is made on it, the rapids, the hidden ways, and the things of ripe onirite.
# Run from gen_data.py after data5d.py.
tag('items', M, 'crosses_layers', [f'{M}:dream_vial', f'{M}:nightmare_seed', f'{M}:dream_spindle', f'{M}:dreamer_needle', f'{M}:raw_onirite', f'{M}:mature_onirite', f'{M}:reinforced_onirite',
                                   f'{M}:dream_key', f'{M}:dreamer_amulet', f'{M}:sleep_thread', f'{M}:viewing_mirror', f'{M}:moon_compass', f'{M}:memory_fastener', f'{M}:dream_globe'])
tag('items', M, 'passes_to_waking', [f'{M}:dream_fragment', f'{M}:villager_token', f'{M}:nightmare_scrap', f'{M}:dream_essence', f'{M}:story_page', f'{M}:night_candle', f'{M}:crypt_key',
                                     f'{M}:memory_shard', f'{M}:sleep_fish'])
tag('items', M, 'stays_in_dreams', [f'{M}:dream', f'{M}:dreamer_workbench', f'{M}:dreamstone_pickaxe', f'{M}:dreamer_chalk', f'{M}:interpreter_monocle', f'{M}:moon_lantern', f'{M}:moon_spool',
                                    f'{M}:cloud_boots', f'{M}:waypost', f'{M}:raft', f'{M}:dreamer_rod'])
tag('blocks', M, 'plane_placeable', [f'{M}:dreamer_workbench', f'{M}:waypost'])
tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:dreamer_headboard', f'{M}:spinning_wheel', f'{M}:interpreter_table', f'{M}:music_box', f'{M}:sleep_log', f'{M}:sleep_planks', f'{M}:sleep_bed',
                                           f'{M}:order_board', f'{M}:dream_mail', f'{M}:dreamer_workbench', f'{M}:waypost', f'{M}:twin_chest'])
tag('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:stone_bed', f'{M}:dreamstone', f'{M}:alarm_clock', f'{M}:moth_lantern', f'{M}:dream_lode',
    f'{M}:moon_basin', f'{M}:dream_still', f'{M}:bed_leash', f'{M}:night_light', f'{M}:sleep_trap', f'{M}:terror_trophy', f'{M}:shifting_brick', f'{M}:onirite_ore', f'{M}:rain_well',
    f'{M}:plane_cache'])
tag('items', 'minecraft', 'pickaxes', [f'{M}:dreamstone_pickaxe'])
tag('items', 'minecraft', 'fishes', [f'{M}:sleep_fish'])
for b in ['dreamer_workbench', 'waypost', 'twin_chest']:
    block_self(b)

# ---------------------------------------------------------------- loot
def nbt(tagstr):
    return {'function': 'minecraft:set_nbt', 'tag': tagstr}
def gift(name, pools):
    w(f'{D}/{M}/loot_tables/gameplay/{name}.json', {'type': 'minecraft:gift', 'pools': pools})
# the float of the dreamer's rod: six in ten a sleep fish, three in ten someone's lost dreams, now and then a page, rarely a scrap of a rare dream
gift('dream_fishing', [pool([
    item(f'{M}:sleep_fish', None, 600), item(f'{M}:dream', [count(2, 5)], 300), item(f'{M}:sonnik_page', None, 80),
    item(f'{M}:dream_fragment', [nbt('{Mob:"minecraft:axolotl"}')], 7), item(f'{M}:dream_fragment', [nbt('{Mob:"minecraft:dolphin"}')], 7), item(f'{M}:dream_fragment', [nbt('{Mob:"minecraft:turtle"}')], 6)])])
gift('plane_cache', [pool([item(f'{M}:dream', [count(6, 12)])]), pool([
    item(f'{M}:moon_glass', [count(2, 4)], 4), item(f'{M}:raw_onirite', None, 3), item(f'{M}:sonnik_page', None, 3), item(f'{M}:sleep_sapling', None, 2), item(f'{M}:cloud_wool', [count(3, 6)], 2),
    item(f'{M}:potion_page', None, 1)])])
gift('rapids_bronze', [pool([item(f'{M}:dream', [count(6, 10)])])])
gift('rapids_silver', [pool([item(f'{M}:dream', [count(12, 18)])]), pool([
    item(f'{M}:moon_glass', [count(2, 3)], 3), item(f'{M}:cloud_wool', [count(3, 5)], 3), item(f'{M}:sleep_fish', [count(1, 2)], 2)])])
gift('rapids_gold', [pool([item(f'{M}:dream', [count(20, 28)])]), pool([item(f'{M}:sonnik_page')], conditions=[chance(0.5)]), pool([
    item(f'{M}:raw_onirite', None, 3), item(f'{M}:moon_glass', [count(3, 5)], 3), item(f'{M}:sleep_sapling', None, 2)])])

# ---------------------------------------------------------------- recipes
# the workbench is put together in the hand, out of what the plane gives; everything else for the plane is made on it
shaped('dreamer_workbench', ['PP', 'DD'], {'P': f'{M}:sleep_planks', 'D': f'#{M}:dreams'}, 'dreamer_workbench')
station('dreamstone_pickaxe', 'workbench', [(f'{M}:dreamstone', 3), (f'{M}:sleep_planks', 1)], 'dreamstone_pickaxe', 1, 80)
station('dreamer_chalk', 'workbench', [(f'{M}:dreamstone', 1), (f'#{M}:dreams', 2)], 'dreamer_chalk', 1, 60)
station('interpreter_monocle', 'workbench', [(f'{M}:moon_glass', 1), (f'#{M}:dreams', 4)], 'interpreter_monocle', 1, 100)
station('moon_lantern', 'workbench', [(f'{M}:moon_glass', 2), (f'{M}:sleep_planks', 1)], 'moon_lantern', 1, 100)
station('moon_spool', 'workbench', [(f'{M}:cloud_wool', 4), (f'#{M}:dreams', 4)], 'moon_spool', 1, 100)
station('cloud_boots', 'workbench', [(f'{M}:cloud_wool', 4), (f'{M}:sleep_planks', 2)], 'cloud_boots', 1, 120)
station('waypost', 'workbench', [(f'{M}:sleep_log', 1), (f'{M}:moon_glass', 1)], 'waypost', 1, 80)
station('raft', 'workbench', [(f'{M}:sleep_log', 4), (f'{M}:cloud_wool', 1)], 'raft', 1, 120)
station('dreamer_rod', 'workbench', [(f'{M}:sleep_planks', 2), (f'{M}:cloud_wool', 1), (f'#{M}:dreams', 2)], 'dreamer_rod', 1, 100)
# of ripe onirite, in the waking world
shaped('twin_chest', ['ODO', 'OCO', ' D '], {'O': f'{M}:mature_onirite', 'D': f'#{M}:dreams', 'C': 'minecraft:chest'}, 'twin_chest')
shapeless('memory_fastener', [f'{M}:mature_onirite', f'#{M}:dreams', f'#{M}:dreams', f'#{M}:dreams', f'#{M}:dreams'], 'memory_fastener')
shaped('dream_globe', ['GGG', 'GOG', 'DDD'], {'G': 'minecraft:glass', 'O': f'{M}:mature_onirite', 'D': f'#{M}:dreams'}, 'dream_globe')
w(f'{D}/{M}/recipes/oniric_setting.json', {'type': f'{M}:setting'})

SOUNDS.update({
    'block.dreamer_workbench.work': (['workbench_tap1', 'workbench_tap2'], False), 'item.dreamer_chalk.draw': (['chalk_draw1', 'chalk_draw2'], False),
    'item.interpreter_monocle.look': (['monocle_look'], False), 'item.moon_lantern.reveal': (['lantern_reveal'], False), 'item.moon_spool.weave': (['spool_weave'], False),
    'item.dreamer_rod.cast': (['rod_cast'], False), 'item.dreamer_rod.bite': (['rod_bite'], False), 'item.dreamer_rod.catch': (['rod_catch'], False),
    'block.plane_cache.open': (['cache_open'], False), 'block.waypost.set': (['waypost_set'], False), 'dream.rapids_start': (['rapids_start'], False),
    'dream.rapids_finish': (['rapids_finish'], False), 'block.twin_chest.open': (['twin_open'], False), 'item.memory_fastener.set': (['fastener_set'], False),
    'item.dream_globe.capture': (['globe_capture'], False)})

# ---------------------------------------------------------------- models
for n in ['dreamer_chalk', 'interpreter_monocle', 'moon_lantern', 'moon_spool', 'cloud_boots', 'raft', 'sleep_fish', 'memory_fastener', 'waypost']:
    imodel(n)
imodel('dreamstone_pickaxe', parent='minecraft:item/handheld')
imodel('dreamer_rod', parent='minecraft:item/handheld_rod')
B = f'{M}:block/'
NSEW = ('north', 'south', 'east', 'west')
def sides(tex, uv=None):
    return {d: face(tex, uv) for d in NSEW}
# the workbench: a thick top of sleep wood on four legs, a shelf between them, the tools lying on top
def workbench(name, top):
    els = [box([0, 10, 0], [16, 14, 16], {**sides('#side', [0, 0, 16, 4]), 'up': face('#top'), 'down': face('#under')}),
           box([2, 3, 2], [14, 4, 14], {**sides('#side', [2, 12, 14, 13]), 'up': face('#under', [2, 2, 14, 14]), 'down': face('#under', [2, 2, 14, 14])})]
    for x in (1, 12):
        for z in (1, 12):
            els.append(box([x, 0, z], [x + 3, 10, z + 3], {**sides('#leg', [x, 6, x + 3, 16]), 'down': face('#leg', [0, 0, 3, 3])}))
    model(name, {'side': B + 'workbench_side', 'top': B + top, 'under': B + 'sleep_planks', 'leg': B + 'sleep_log', 'particle': B + 'sleep_planks'}, els)
workbench('dreamer_workbench', 'workbench_top'); workbench('dreamer_workbench_on', 'workbench_top_on')
facing_states('dreamer_workbench', {'working=false': 'dreamer_workbench', 'working=true': 'dreamer_workbench_on'})
w(f'{A}/models/item/dreamer_workbench.json', {'parent': f'{M}:block/dreamer_workbench'})
# what the plane hides
w(f'{A}/models/block/hidden_glaze.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': B + 'hidden_glaze'}, 'render_type': 'minecraft:translucent'})
w(f'{A}/blockstates/hidden_glaze.json', {'variants': {'revealed=false': {'model': B + 'hidden_glaze'}, 'revealed=true': {'model': B + 'hidden_glaze'}}})
w(f'{A}/models/block/plane_cache.json', {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': B + 'plane_cache_top', 'side': B + 'plane_cache_side', 'bottom': B + 'dreamstone'}})
w(f'{A}/blockstates/plane_cache.json', {'variants': {'revealed=false': {'model': B + 'dreamstone'}, 'revealed=true': {'model': B + 'plane_cache'}}})
# a bridge of moon thread: a thin weave at the top of its block
w(f'{A}/models/block/moon_bridge.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:translucent', 'textures': {'t': B + 'moon_bridge', 'particle': B + 'moon_bridge'},
    'elements': [box([0, 13, 0], [16, 16, 16], {**sides('#t', [0, 0, 16, 3]), 'up': face('#t'), 'down': face('#t')})]})
w(f'{A}/blockstates/moon_bridge.json', {'variants': {'': {'model': B + 'moon_bridge'}}})
# a waypost: a post of sleep wood, a board with the name, a lamp of moon glass on top
model('waypost', {'post': B + 'sleep_log', 'board': B + 'waypost_board', 'lamp': B + 'waypost_lamp', 'particle': B + 'sleep_log'}, [
    box([7, 0, 7], [9, 11, 9], sides('#post', [7, 5, 9, 16])),
    box([3, 5, 6.5], [13, 9, 7.5], {'north': face('#board', [3, 6, 13, 10]), 'south': face('#board', [3, 6, 13, 10]), 'up': face('#board', [3, 5, 13, 6]), 'down': face('#board', [3, 5, 13, 6]),
                                  'east': face('#board', [3, 6, 4, 10]), 'west': face('#board', [12, 6, 13, 10])}),
    box([5.5, 11, 5.5], [10.5, 16, 10.5], {**sides('#lamp', [5, 5, 10, 10]), 'up': face('#lamp', [5, 0, 10, 5]), 'down': face('#lamp', [5, 0, 10, 5])})])
w(f'{A}/blockstates/waypost.json', {'variants': {'': {'model': B + 'waypost'}}})
# the gates of the rapids: a post with a pennant, pale at the head of the course, gold at its foot
def gate(name, flag):
    model(name, {'post': B + 'sleep_log', 'flag': B + flag, 'lamp': B + 'waypost_lamp', 'particle': B + 'sleep_log'}, [
        box([6, 0, 6], [10, 16, 10], {**sides('#post', [6, 0, 10, 16]), 'up': face('#lamp', [5, 0, 10, 5])}),
        box([10, 8, 7.5], [16, 15, 8.5], {'north': face('#flag', [0, 1, 6, 8]), 'south': face('#flag', [6, 1, 0, 8]), 'up': face('#flag', [0, 0, 6, 1]), 'down': face('#flag', [0, 0, 6, 1]),
                                         'east': face('#flag', [5, 1, 6, 8])})])
gate('rapids_gate', 'rapids_flag_start'); gate('rapids_gate_finish', 'rapids_flag_finish')
w(f'{A}/blockstates/rapids_gate.json', {'variants': {'finish=false': {'model': B + 'rapids_gate'}, 'finish=true': {'model': B + 'rapids_gate_finish'}}})
def casket(name, side, front, top, h=9, lid=3):
    model(name, {'side': B + side, 'front': B + front, 'top': B + top, 'particle': B + side}, [
        box([1, 0, 1], [15, h, 15], {'north': face('#front', [1, 16 - h, 15, 16]), 'south': face('#side', [1, 16 - h, 15, 16]), 'east': face('#side', [1, 16 - h, 15, 16]),
                                     'west': face('#side', [1, 16 - h, 15, 16]), 'down': face('#top', [1, 1, 15, 15])}),
        box([0.5, h, 0.5], [15.5, h + lid, 15.5], {'north': face('#front', [0, 16 - h - lid, 16, 16 - h]), 'south': face('#side', [0, 16 - h - lid, 16, 16 - h]),
                                                   'east': face('#side', [0, 16 - h - lid, 16, 16 - h]), 'west': face('#side', [0, 16 - h - lid, 16, 16 - h]),
                                                   'up': face('#top'), 'down': face('#top')}),
        box([7, h - 3, 0.3], [9, h + 1, 1], {'north': face('#front', [7, 0, 9, 4]), 'east': face('#front', [7, 0, 8, 4]), 'west': face('#front', [8, 0, 9, 4]), 'up': face('#front', [7, 0, 9, 1]),
                                             'down': face('#front', [7, 3, 9, 4])})])
casket('rapids_chest', 'rapids_chest_side', 'rapids_chest_front', 'rapids_chest_top', h=10)
w(f'{A}/blockstates/rapids_chest.json', {'variants': {'': {'model': B + 'rapids_chest'}}})
casket('twin_chest', 'twin_chest_side', 'twin_chest_front', 'twin_chest_top')
w(f'{A}/blockstates/twin_chest.json', {'variants': {f'facing={d}': {'model': B + 'twin_chest', 'y': ROT[d]} for d in ROT}})
w(f'{A}/models/item/twin_chest.json', {'parent': f'{M}:block/twin_chest'})
# the head of a fastener: a pin of onirite standing in the ground
model('memory_pin', {'t': B + 'memory_pin', 'particle': B + 'memory_pin'}, [
    box([7.5, 0, 7.5], [8.5, 8, 8.5], sides('#t', [7, 8, 8, 16])),
    box([6, 8, 6], [10, 11, 10], {**sides('#t', [0, 0, 4, 3]), 'up': face('#t', [4, 0, 8, 4]), 'down': face('#t', [4, 0, 8, 4])})])
w(f'{A}/blockstates/memory_pin.json', {'variants': {'': {'model': B + 'memory_pin'}}})
# the globe: a foot of sleep wood and gold, and the glass over it
w(f'{A}/models/block/dream_globe.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:translucent',
    'textures': {'base': B + 'dream_globe_base', 'glass': B + 'dream_globe_glass', 'particle': B + 'dream_globe_base'}, 'elements': [
        box([3, 0, 3], [13, 2.5, 13], {**sides('#base', [3, 13, 13, 16]), 'up': face('#base', [3, 3, 13, 13]), 'down': face('#base', [3, 3, 13, 13])}),
        box([2.5, 2.5, 2.5], [13.5, 13.5, 13.5], {**sides('#glass', [2.5, 2.5, 13.5, 13.5]), 'up': face('#glass', [2.5, 2.5, 13.5, 13.5])})],
    'display': {'gui': {'rotation': [30, 225, 0], 'translation': [0, 1.2, 0], 'scale': [0.8, 0.8, 0.8]}, 'ground': {'translation': [0, 3, 0], 'scale': [0.35, 0.35, 0.35]},
                'fixed': {'scale': [0.6, 0.6, 0.6]}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.375, 0.375, 0.375]},
                'firstperson_righthand': {'rotation': [0, 45, 0], 'scale': [0.4, 0.4, 0.4]}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'scale': [0.4, 0.4, 0.4]}}})
w(f'{A}/blockstates/dream_globe.json', {'variants': {'': {'model': B + 'dream_globe'}}})
w(f'{A}/models/item/dream_globe.json', {'parent': f'{M}:block/dream_globe'})
