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
# the rag guardian, sitting: every box of its own model, cut from its own sheet, with the legs stretched out before it. Where on the sheet a box lies is read
# from the model, so that the two never part
RG = {'t': f'{M}:block/rag_guardian', 'particle': f'{M}:block/rag_guardian'}
def doll():
    import re
    text = open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift', 'client', 'render', 'DreamersRenderers.java'), encoding='utf-8').read()
    text = text[text.index('class Doll'):]
    text = text[:text.index('TexturedModelData.of(') + 60]
    wide, high = [int(x) for x in re.search(r'TexturedModelData\.of\(data, (\d+), (\d+)\)', text).groups()]
    where = {}
    for name, chain in re.findall(r'addChild\("(\w+)", ModelPartBuilder\.create\(\)(.*?), ModelTransform', text, re.S):
        for k, (u, v, size) in enumerate(re.findall(r'\.uv\((\d+), (\d+)\)(?:\.mirrored\(\))?\.cuboid\(([^)]*)\)', chain)):
            n = [float(x.strip().rstrip('F')) for x in size.split(',')]
            where[name if k == 0 else f'{name}.{k}'] = (int(u), int(v), int(n[3]), int(n[4]), int(n[5]))
    neck, mid = 6.2, 8.6                                                                 # the height of its neck, and the middle of it from north to south
    def part(name, x, y, z, turn=None, mirrored=False, lying=False):
        """x, y, z: the least corner of the box as in the model, counted from the neck, y down. It looks north, so its left is to the west."""
        u, v, wx, hy, dz = where[name]
        U = lambda *a: [a[0] * 16.0 / wide, a[1] * 16.0 / high, a[2] * 16.0 / wide, a[3] * 16.0 / high]
        r, f, l, bk = (u, u + dz), (u + dz, u + dz + wx), (u + dz + wx, u + 2 * dz + wx), (u + 2 * dz + wx, u + 2 * dz + 2 * wx)
        if mirrored:
            r, l = (l[1], l[0]), (r[1], r[0]); f, bk = (f[1], f[0]), (bk[1], bk[0])
        top, bot = (u + dz, u + dz + wx), (u + dz + wx, u + dz + 2 * wx)
        if mirrored:
            top, bot = top[::-1], bot[::-1]
        a, b = v + dz, v + dz + hy
        if not lying:
            lo, hi = [8 - x - wx, neck - y - hy, mid + z], [8 - x, neck - y, mid + z + dz]
            faces = {'up': face('#t', U(top[1], a, top[0], v)), 'down': face('#t', U(bot[1], v, bot[0], a)), 'east': face('#t', U(r[0], a, r[1], b)), 'north': face('#t', U(f[0], a, f[1], b)),
                     'west': face('#t', U(l[0], a, l[1], b)), 'south': face('#t', U(bk[0], a, bk[1], b))}
        else:                                                                            # what hung down points north: its fore side is up, its sole is before
            lo, hi = [8 - x - wx, neck - y - dz, mid + z - hy], [8 - x, neck - y, mid + z]
            faces = {'up': face('#t', U(f[1], b, f[0], a)), 'down': face('#t', U(bk[0], b, bk[1], a)), 'north': face('#t', U(bot[0], v, bot[1], a)), 'south': face('#t', U(top[0], v, top[1], a)),
                     'east': dict(face('#t', U(r[0], a, r[1], b)), rotation=270), 'west': dict(face('#t', U(l[0], a, l[1], b)), rotation=90)}
        e = box([round(q, 3) for q in lo], [round(q, 3) for q in hi], faces)
        if turn:
            e['rotation'] = {'origin': [round(8 - turn[0], 3), round(neck - turn[1], 3), round(mid + turn[2], 3)], 'axis': 'z', 'angle': turn[3]}
        return e
    return [part('root', -2.5, 0, -1.5), part('skirt', -3.5, 3.2, -2.5), part('bell', -1.5, 0.3, -2.8),
            part('head', -3.5, -6.6, -3), part('head.1', -3, -4.6, -3.6), part('head.2', 1, -4.6, -3.6), part('mop', -4, -7.6, -3.5), part('mop.1', -3.7, -5.2, 0.6),
            part('bunch_left', 3.3, -5.8, -0.6, (3.8, -4.8, 0.4, -22.5)), part('bunch_left', -5.3, -5.8, -0.6, (-3.8, -4.8, 0.4, 22.5), True),
            part('arm_left', 2.3, 0.2, -1), part('arm_left', -4.3, 0.2, -1, None, True),
            part('leg_left', 0.5, 4.0, -1.2, None, False, True), part('leg_left', -2.5, 4.0, -1.2, None, True, True)]
w(f'{A}/models/block/rag_guardian.json', {'parent': 'minecraft:block/block', 'textures': RG, 'elements': doll(),
    'display': {'gui': {'rotation': [30, 200, 0], 'translation': [0, 0.6, 0], 'scale': [0.86, 0.86, 0.86]}}})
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
