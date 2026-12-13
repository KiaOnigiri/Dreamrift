# The data of the dreams that are bottled to be run: the chest of a trial, the board of a quiet backwater, the flask. Run from gen_data.py after data9.py.
B10 = f'{M}:block/'
tag('items', M, 'crosses_layers', [f'{M}:dream_vial', f'{M}:nightmare_seed', f'{M}:dream_spindle', f'{M}:dreamer_needle', f'{M}:raw_onirite', f'{M}:mature_onirite', f'{M}:reinforced_onirite',
                                   f'{M}:dream_key', f'{M}:dreamer_amulet', f'{M}:sleep_thread', f'{M}:viewing_mirror', f'{M}:moon_compass', f'{M}:memory_fastener', f'{M}:dream_globe',
                                   f'{M}:companion_collar', f'{M}:eater_fang', f'{M}:dream_anchor', f'{M}:dream_loom', f'{M}:dream_flask'])
tag('items', M, 'stays_in_dreams', [f'{M}:dream', f'{M}:dreamer_workbench', f'{M}:dreamstone_pickaxe', f'{M}:dreamer_chalk', f'{M}:interpreter_monocle', f'{M}:moon_lantern', f'{M}:moon_spool',
                                    f'{M}:cloud_boots', f'{M}:waypost', f'{M}:raft', f'{M}:dreamer_rod', f'{M}:garden_bed', f'{M}:lighthouse_fire', f'{M}:first_dream', f'{M}:letter_bottle',
                                    f'{M}:woven_island', f'{M}:dream_snare', f'{M}:false_floor', f'{M}:dream_loop', f'{M}:guardian_post', f'{M}:trial_chest'])
tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:dreamer_headboard', f'{M}:spinning_wheel', f'{M}:interpreter_table', f'{M}:music_box', f'{M}:sleep_log', f'{M}:sleep_planks', f'{M}:sleep_bed',
                                           f'{M}:order_board', f'{M}:dream_mail', f'{M}:dreamer_workbench', f'{M}:waypost', f'{M}:twin_chest', f'{M}:dream_loom', f'{M}:guardian_post',
                                           f'{M}:trial_chest'])
block_self('trial_chest')
w(f'{D}/{M}/loot_tables/blocks/trial_board.json', {'type': 'minecraft:block', 'pools': []})

# the flask is made awake, round a ripe crystal: that is why it goes between the layers of itself. The chest comes off the loom
shapeless('dream_flask', [f'{M}:dream_vial', f'#{M}:dreams', f'#{M}:dreams', f'{M}:mature_onirite'], 'dream_flask')
station('trial_chest', 'loom', [(f'{M}:sleep_planks', 4), (f'{M}:moon_glass', 1), (f'{M}:dream', 12)], 'trial_chest', 1, 160)

casket('trial_chest', 'trial_chest_side', 'trial_chest_front', 'trial_chest_top', h=10)
w(f'{A}/blockstates/trial_chest.json', {'variants': {f'facing={d}': {'model': B10 + 'trial_chest', 'y': ROT[d]} for d in ROT}})
w(f'{A}/models/item/trial_chest.json', {'parent': f'{M}:block/trial_chest'})
# the board: the post of the order board, taller, and the slips on both faces of it, for it is read from all round the pool
BT10 = {'post': f'{M}:block/sleep_log', 'front': B10 + 'trial_board_front', 'back': f'{M}:block/order_board_back', 'particle': f'{M}:block/sleep_planks'}
w(f'{A}/models/block/trial_board.json', {'parent': 'minecraft:block/block', 'textures': BT10, 'elements': [
    box([7, 0, 7], [9, 6, 9], {d: face('#post', [7, 0, 9, 6]) for d in ('north', 'south', 'east', 'west')}),
    box([1, 6, 6.5], [15, 16, 9.5], {'north': face('#front', [1, 0, 15, 10]), 'south': face('#front', [1, 0, 15, 10]), 'east': face('#back', [7, 0, 10, 10]), 'west': face('#back', [7, 0, 10, 10]),
                                     'up': face('#back', [1, 7, 15, 10]), 'down': face('#back', [1, 7, 15, 10])})],
    'display': {'gui': {'rotation': [30, 200, 0], 'translation': [0, 0, 0], 'scale': [0.7, 0.7, 0.7]}}})
w(f'{A}/blockstates/trial_board.json', {'variants': {'': {'model': B10 + 'trial_board'}}})
w(f'{A}/models/item/trial_board.json', {'parent': f'{M}:block/trial_board'})
imodel('dream_flask', overrides=[{'predicate': {f'{M}:full': 1.0}, 'model': f'{M}:item/dream_flask_full'}])
imodel('dream_flask_full')
