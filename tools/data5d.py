# The data of the fifth stage, third part: the dreams of players. Run from gen_data.py after data5c.py.
tag('items', M, 'crosses_layers', [f'{M}:dream_vial', f'{M}:nightmare_seed', f'{M}:dream_spindle', f'{M}:dreamer_needle', f'{M}:raw_onirite', f'{M}:mature_onirite', f'{M}:reinforced_onirite',
                                   f'{M}:dream_key', f'{M}:dreamer_amulet', f'{M}:sleep_thread', f'{M}:viewing_mirror', f'{M}:moon_compass'])
tag('items', M, 'passes_to_waking', [f'{M}:dream_fragment', f'{M}:villager_token', f'{M}:nightmare_scrap', f'{M}:dream_essence', f'{M}:story_page', f'{M}:night_candle', f'{M}:crypt_key',
                                     f'{M}:memory_shard'])
tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:dreamer_headboard', f'{M}:spinning_wheel', f'{M}:interpreter_table', f'{M}:music_box', f'{M}:sleep_log', f'{M}:sleep_planks', f'{M}:sleep_bed',
                                           f'{M}:order_board', f'{M}:dream_mail'])
for b in ['dream_catcher', 'rag_guardian', 'watch_mirror', 'dream_mail']:
    block_self(b)
# old chests sometimes hold a dream catcher as well
w(f'{D}/{M}/loot_tables/inject/old_chest.json', {'type': 'minecraft:chest', 'pools': [
    pool([item(f'{M}:sonnik_page')], conditions=[chance(0.25)]), pool([item(f'{M}:dream_vial')], conditions=[chance(0.2)]), pool([item(f'{M}:dream_catcher')], conditions=[chance(0.15)])]})

# what is made by hand, and what is woven on the spinning wheel of thread of dreams
shaped('dream_catcher', ['SFS', 'TAT', 'SFS'], {'S': 'minecraft:stick', 'T': 'minecraft:string', 'F': 'minecraft:feather', 'A': 'minecraft:amethyst_shard'}, 'dream_catcher')
shapeless('dreamer_amulet', [f'{M}:dream_catcher', 'minecraft:gold_ingot', f'#{M}:dreams'], 'dreamer_amulet')
shapeless('sleep_thread', [f'{M}:tangled_thread', f'#{M}:dreams'], 'sleep_thread')
shaped('viewing_mirror', [' G ', 'GPG', ' D '], {'G': 'minecraft:gold_ingot', 'P': 'minecraft:glass_pane', 'D': f'#{M}:dreams'}, 'viewing_mirror')
shaped('moon_compass', [' A ', 'DCD', ' D '], {'A': 'minecraft:amethyst_shard', 'C': 'minecraft:compass', 'D': f'#{M}:dreams'}, 'moon_compass')
station('dream_key', 'spinning_wheel', [('minecraft:gold_ingot', 1), (f'{M}:dream_thread', 1)], 'dream_key', 1, 100)
station('watch_mirror', 'spinning_wheel', [('minecraft:glass_pane', 1), ('minecraft:gold_ingot', 2), (f'{M}:dream_thread', 1)], 'watch_mirror', 1, 160)
station('dream_mail', 'spinning_wheel', [('minecraft:barrel', 1), ('minecraft:feather', 1), (f'{M}:dream_thread', 2)], 'dream_mail', 1, 160)
station('rag_guardian', 'spinning_wheel', [('#minecraft:wool', 2), (f'{M}:dream_thread', 2), (f'{M}:dream_essence', 1)], 'rag_guardian', 1, 200)

SOUNDS.update({
    'dream.stranger': (['stranger'], False), 'ambient.memory_shard': (['shard_ring1', 'shard_ring2'], False), 'dream.shard_take': (['shard_take'], False),
    'dream.thread_tie': (['thread_tie'], False), 'dream.watched': (['watched1', 'watched2'], False), 'block.dream_catcher.tremble': (['catcher_tremble'], False),
    'entity.rag_guardian.jingle': (['rag_jingle1', 'rag_jingle2'], False), 'block.dream_mail.drop': (['mail_drop'], False)})

# ---------------------------------------------------------------- models
for n in ['dream_key', 'dreamer_amulet', 'sleep_thread', 'viewing_mirror', 'memory_shard', 'dream_catcher']:
    imodel(n)
# the moon compass: sixteen needles, chosen by the angle like any compass
over = []
for j in range(1, 16):
    over.append({'predicate': {'angle': (2 * j - 1) / 32.0}, 'model': f'{M}:item/moon_compass_{(8 + j) % 16:02d}'})
over.append({'predicate': {'angle': 31 / 32.0}, 'model': f'{M}:item/moon_compass_08'})
imodel('moon_compass', 'moon_compass_08', overrides=over)
for k in range(16):
    imodel(f'moon_compass_{k:02d}')

def plate(name, front, back='minecraft:block/gold_block', thick=1.0, cut=False):
    """A flat thing that hangs on a wall: it faces north, its back is at the south side of its block."""
    z0 = 16 - thick
    els = [box([2, 1, z0], [14, 16, 16] if not cut else [14, 16, z0 + 0.02],
               {'north': face('#front', [2, 0, 14, 15]), 'south': face('#front' if cut else '#back', [14, 0, 2, 15] if cut else [2, 0, 14, 15]),
                **({} if cut else {'east': face('#back', [0, 0, thick, 15]), 'west': face('#back', [0, 0, thick, 15]), 'up': face('#back', [2, 0, 14, thick]), 'down': face('#back', [2, 0, 14, thick])})})]
    w(f'{A}/models/block/{name}.json', {'parent': 'minecraft:block/block', 'textures': {'front': f'{M}:block/{front}', 'back': back, 'particle': f'{M}:block/{front}'}, 'elements': els})
plate('dream_catcher', 'dream_catcher', cut=True)
plate('dream_catcher_disturbed', 'dream_catcher_disturbed', cut=True)
w(f'{A}/blockstates/dream_catcher.json', {'variants': {f'facing={d},disturbed={s}': {'model': f'{M}:block/dream_catcher' + ('_disturbed' if s == 'true' else ''), 'y': ROT[d]}
                                                        for d in ROT for s in ('true', 'false')}})
plate('watch_mirror', 'watch_mirror', thick=1.5)
plate('watch_mirror_dream', 'watch_mirror_dream', thick=1.5)
w(f'{A}/blockstates/watch_mirror.json', {'variants': {f'facing={d},reflects={r}': {'model': f'{M}:block/watch_mirror' + ('_dream' if r else ''), 'y': ROT[d]} for d in ROT for r in range(4)}})
w(f'{A}/models/item/watch_mirror.json', {'parent': f'{M}:block/watch_mirror', 'display': {'gui': {'rotation': [0, 180, 0], 'translation': [0, 0, 0], 'scale': [1, 1, 1]},
    'firstperson_righthand': {'rotation': [0, 180, 0], 'translation': [0, 4, -4], 'scale': [0.5, 0.5, 0.5]}, 'thirdperson_righthand': {'rotation': [75, 180, 0], 'translation': [0, 2, 1], 'scale': [0.375, 0.375, 0.375]},
    'ground': {'translation': [0, 3, 6], 'scale': [0.4, 0.4, 0.4]}}})
# the rag guardian, sitting: a body, a big head, arms hanging, legs out in front
RG = {'t': f'{M}:block/rag_guardian', 'particle': f'{M}:block/rag_guardian'}
def rg(a, b, u, v):
    """A box of the doll, all its faces cut from the sheet at (u, v) like the faces of a model cuboid."""
    wx, hy, dz = b[0] - a[0], b[1] - a[1], b[2] - a[2]
    return box(a, b, {'up': face('#t', [u + dz, v, u + dz + wx, v + dz]), 'down': face('#t', [u + dz + wx, v, u + dz + 2 * wx, v + dz]),
                      'west': face('#t', [u + dz + wx, v + dz, u + 2 * dz + wx, v + dz + hy]), 'north': face('#t', [u + dz, v + dz, u + dz + wx, v + dz + hy]),
                      'east': face('#t', [u, v + dz, u + dz, v + dz + hy]), 'south': face('#t', [u + 2 * dz + wx, v + dz, u + 2 * dz + 2 * wx, v + dz + hy])})
def half(elements):
    """The sheet is 32 wide and tall; block models count their texture in sixteenths."""
    for e in elements:
        for f in e['faces'].values():
            f['uv'] = [x / 2.0 for x in f['uv']]
    return elements
w(f'{A}/models/block/rag_guardian.json', {'parent': 'minecraft:block/block', 'textures': RG, 'elements': half([
    rg([5.5, 0, 6.5], [10.5, 6, 9.5], 0, 12), rg([5, 6, 5], [11, 12, 11], 0, 0), rg([10.5, 1, 7], [12.5, 6, 9], 16, 12), rg([3.5, 1, 7], [5.5, 6, 9], 16, 12),
    rg([6, 0, 2.5], [8, 2, 6.5], 16, 21), rg([8.2, 0, 2.5], [10.2, 2, 6.5], 16, 21)]),
    'display': {'gui': {'rotation': [30, 200, 0], 'translation': [0, 1.5, 0], 'scale': [0.9, 0.9, 0.9]}}})
w(f'{A}/blockstates/rag_guardian.json', {'variants': {f'facing={d}': {'model': f'{M}:block/rag_guardian', 'y': ROT[d]} for d in ROT}})
w(f'{A}/models/item/rag_guardian.json', {'parent': f'{M}:block/rag_guardian'})
# the post: a small barrel on a post, with a slot and a roof of sleep-coloured cloth
MT = {'side': f'{M}:block/dream_mail_side', 'front': f'{M}:block/dream_mail_front', 'top': f'{M}:block/dream_mail_top', 'post': 'minecraft:block/oak_log', 'particle': f'{M}:block/dream_mail_side'}
w(f'{A}/models/block/dream_mail.json', {'parent': 'minecraft:block/block', 'textures': MT, 'elements': [
    box([6.5, 0, 6.5], [9.5, 6, 9.5], {d: face('#post', [6, 0, 9, 6]) for d in ('north', 'south', 'east', 'west')}),
    box([3, 6, 3], [13, 14, 13], {'north': face('#front', [3, 2, 13, 10]), 'south': face('#side', [3, 2, 13, 10]), 'east': face('#side', [3, 2, 13, 10]), 'west': face('#side', [3, 2, 13, 10]),
                                  'down': face('#side', [3, 3, 13, 13])}),
    box([2, 14, 2], [14, 16, 14], {'up': face('#top', [2, 2, 14, 14]), 'down': face('#top', [2, 2, 14, 14]), 'north': face('#top', [2, 0, 14, 2]), 'south': face('#top', [2, 0, 14, 2]),
                                   'east': face('#top', [2, 0, 14, 2]), 'west': face('#top', [2, 0, 14, 2])})]})
w(f'{A}/blockstates/dream_mail.json', {'variants': {f'facing={d}': {'model': f'{M}:block/dream_mail', 'y': ROT[d]} for d in ROT}})
w(f'{A}/models/item/dream_mail.json', {'parent': f'{M}:block/dream_mail'})
