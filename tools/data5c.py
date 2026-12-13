# The data of the fifth stage, second part: those who live on the plane, the Sandman's stall. Run from gen_data.py after data5b.py.
tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:dreamer_headboard', f'{M}:spinning_wheel', f'{M}:interpreter_table', f'{M}:music_box', f'{M}:sleep_log', f'{M}:sleep_planks', f'{M}:sleep_bed',
                                           f'{M}:order_board'])
block_self('order_board')
shaped('order_board', [' P ', 'PNP', ' L '], {'P': f'{M}:sleep_planks', 'N': 'minecraft:paper', 'L': f'{M}:sleep_log'}, 'order_board')

# what falls from a wandering nightmare: dreams always, a trophy sometimes, a scrap now and then. Under a new moon the trophy is certain.
def wanderer_loot(trophy):
    pools = [pool([item(f'{M}:dream', [count(4, 8)])]),
             pool([item(f'{M}:nightmare_trophy')], conditions=None if trophy >= 1.0 else [chance(trophy)]),
             pool([item(f'{M}:nightmare_scrap')], conditions=[chance(0.2)])]
    for p in pools[1:]:
        p.setdefault('conditions', []).append({'condition': 'minecraft:killed_by_player'})
    return pools
entity_loot('wandering_nightmare', wanderer_loot(0.35))
entity_loot('wandering_nightmare_new_moon', wanderer_loot(1.0))

SOUNDS.update({
    'entity.dream_firefly.ambient': (['firefly_chime1', 'firefly_chime2'], False), 'entity.passerby.melt': (['passerby_melt'], False),
    'entity.wandering_nightmare.ambient': (['wanderer_ambient1', 'wanderer_ambient2'], False), 'entity.wandering_nightmare.hurt': (['wanderer_hurt'], False),
    'entity.wandering_nightmare.death': (['wanderer_death'], False), 'entity.wandering_nightmare.bite': (['wanderer_bite'], False),
    'entity.sky_whale.song': (['whale_song'], False), 'entity.lost_dream.ambient': (['lost_dream_ambient'], False), 'entity.lost_dream.follow': (['lost_dream_follow'], False),
    'entity.lost_dream.home': (['lost_dream_home'], False), 'dream.order_done': (['order_done'], False)})

for egg in ['dream_firefly_spawn_egg', 'passerby_spawn_egg', 'wandering_nightmare_spawn_egg']:
    w(f'{A}/models/item/{egg}.json', {'parent': 'minecraft:item/template_spawn_egg'})

# the board: a post of sleep wood with a panel on it; the notes are on the side it faces
BT = {'post': f'{M}:block/sleep_log', 'front': f'{M}:block/order_board_front', 'back': f'{M}:block/order_board_back', 'particle': f'{M}:block/sleep_planks'}
w(f'{A}/models/block/order_board.json', {'parent': 'minecraft:block/block', 'textures': BT, 'elements': [
    box([7, 0, 7], [9, 5, 9], {d: face('#post', [7, 0, 9, 5]) for d in ('north', 'south', 'east', 'west')}),
    box([1, 5, 7], [15, 16, 9], {'north': face('#front', [1, 0, 15, 11]), 'south': face('#back', [1, 0, 15, 11]), 'east': face('#back', [7, 0, 9, 11]), 'west': face('#back', [7, 0, 9, 11]),
                                 'up': face('#back', [1, 7, 15, 9]), 'down': face('#back', [1, 7, 15, 9])})],
    'display': {'gui': {'rotation': [30, 200, 0], 'translation': [0, 0, 0], 'scale': [0.7, 0.7, 0.7]}}})
w(f'{A}/blockstates/order_board.json', {'variants': {f'facing={d}': {'model': f'{M}:block/order_board', 'y': ROT[d]} for d in ROT}})
w(f'{A}/models/item/order_board.json', {'parent': f'{M}:block/order_board'})
