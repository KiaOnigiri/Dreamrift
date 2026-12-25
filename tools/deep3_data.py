# Deep sleep, the last stage: the sea under the sea, and the one who sleeps. Run at the end of deep2_data.py, whose names it has. The words are in deep3_lang.py.
_BED = 'skin linen flannel hair stitch piping'.split()

# ---------------------------------------------------------------- tags
more('blocks', M, 'deep_digs', _ids('drift drift_layer'))
more('blocks', 'minecraft', 'mineable/shovel', _ids('drift drift_layer'))
more('blocks', 'minecraft', 'mineable/hoe', _ids('paper_leaves'))
more('blocks', 'minecraft', 'mineable/pickaxe', _ids('lullaby_bell mailbox'))
more('blocks', 'minecraft', 'leaves', _ids('paper_leaves'))
more('items', M, 'deep_found', _ids('drift drift_layer'))
more('items', M, 'passes_to_waking', _ids('drift drift_layer paper_ice paper_leaves mailbox lullaby_bell folded ' + ' '.join(_BED)))

# ---------------------------------------------------------------- what is left, what lies in chests
for _b in ['drift', 'mailbox', 'lullaby_bell', 'folded', 'paper_ice', 'paper_leaves'] + _BED:
    _drops(_b, pool([item(P_ + _b)], conditions=_LIVES))
_drops('drift_layer', *[pool([item(P_ + 'drift_layer', [count(n, n)] if n > 1 else None)], conditions=[_LIVES[0], {'condition': 'minecraft:block_state_property', 'block': P_ + 'drift_layer', 'properties': {'layers': str(n)}}]) for n in range(1, 9)])
# under the counter of the halt
_chest('deep_halt', pool([item(P_ + 'pearl', [count(2, 4)])]), pool([item(P_ + 'letter', [count(2, 4)])]),
       pool([item(_mc('paper'), [count(4, 12)], 4), item(_mc('ink_sac'), [count(1, 3)], 3), item(_mc('clock'), None, 2), item(_mc('rail'), [count(6, 16)], 3), item(_mc('minecart'), None, 1), item(_mc('red_dye'), [count(1, 3)], 2),
             item(_mc('lantern'), None, 2), item(_mc('emerald'), [count(2, 6)], 2), item(_mc('diamond'), [count(1, 2)], 1), item(P_ + 'brass', [count(2, 4)], 3), item(_mc('spruce_sapling'), [count(1, 2)], 2)], rolls=_some(3, 5)))

# ---------------------------------------------------------------- what can be made
_made('drift', ['LL', 'LL'], {'L': '@drift_layer'}, 1)
_made('drift_layer', ['DDD'], {'D': '@drift'}, 6)
_made('mailbox', ['III', 'IRI', ' I '], {'I': _mc('iron_ingot'), 'R': _mc('red_dye')})

# ---------------------------------------------------------------- how it all looks
_turns = lambda m, w=None: [dict({'model': _T + m}, **dict(({'y': y} if y else {}), **({'weight': w} if w else {}))) for y in (0, 90, 180, 270)]
_cube = lambda n: _model(n, {'parent': 'minecraft:block/cube_all', 'textures': {'all': _T + n}})
for _i in ('', '_1', '_2'):
    _cube('drift' + _i)
_states('drift', {'': _turns('drift', 2) + _turns('drift_1', 4) + _turns('drift_2', 3)}); _as_block('drift')
for _k in range(1, 8):
    _h = _k * 2
    _model(f'drift_layer_{_k}', {'parent': 'minecraft:block/thin_block', 'textures': {'particle': _T + 'drift_1', 't': _T + 'drift_1', 's': _T + 'drift_2'}, 'elements': [{'from': [0, 0, 0], 'to': [16, _h, 16], 'faces': dict(
        {'up': {'uv': [0, 0, 16, 16], 'texture': '#t'}, 'down': {'uv': [0, 0, 16, 16], 'texture': '#t', 'cullface': 'down'}}, **{f: {'uv': [0, 16 - _h, 16, 16], 'texture': '#s', 'cullface': f} for f in ('north', 'south', 'west', 'east')})}]})
_states('drift_layer', {f'layers={k}': _turns(f'drift_layer_{k}' if k < 8 else 'drift_1') for k in range(1, 9)}); _as_block('drift_layer', 'drift_layer_1')
for _n, _r in (('paper_ice', 'translucent'), ('paper_leaves', 'cutout_mipped')):
    _model(_n, {'parent': 'minecraft:block/cube_all', 'render_type': 'minecraft:' + _r, 'textures': {'all': _T + _n}}); _states(_n, {'': _turns(_n)}); _as_block(_n)
_states('envelope', {f'facing={d},who={w}': _y(f'envelope_{w}', d) for d in ROT for w in range(6)})
_states('mailbox', {f'facing={d},full={f}': _y('mailbox_full' if f == 'true' else 'mailbox', d) for d in ROT for f in ('false', 'true')}); _as_block('mailbox', gui=([20, 30, 0], [0, -1.6, 0], 0.62))
# him: each tone is a block model of its own, laid this way and that so that no spot of it comes back
for _h in range(3):
    for _t in range(8):
        _cube(f'skin_{_h}_{_t}')
_states('skin', {f'hue={h},tone={t}': _turns(f'skin_{h}_{t}') for h in range(3) for t in range(8)}); _as_block('skin', 'skin_0_5')
for _n, _k, _d in (('linen', 8, 6), ('flannel', 3, 1)):
    for _t in range(_k):
        _cube(f'{_n}_{_t}')
    _states(_n, {f'tone={t}': [{'model': _T + f'{_n}_{t}'}, {'model': _T + f'{_n}_{t}', 'y': 180}] for t in range(_k)}); _as_block(_n, f'{_n}_{_d}')
for _t in range(7):
    _model(f'hair_{_t}', {'parent': 'minecraft:block/block', 'textures': {'s': _T + f'hair_{_t}', 'e': _T + 'hair_end', 'particle': _T + f'hair_{_t}'}, 'elements': [{'from': [0, 0, 0], 'to': [16, 16, 16], 'faces': {
        'up': {'texture': '#s', 'cullface': 'up'}, 'down': {'texture': '#s', 'cullface': 'down'}, 'west': {'texture': '#s', 'rotation': 90, 'cullface': 'west'}, 'east': {'texture': '#s', 'rotation': 90, 'cullface': 'east'},
        'north': {'texture': '#e', 'cullface': 'north'}, 'south': {'texture': '#e', 'cullface': 'south'}}}]})
_states('hair', {f'axis={a},tone={t}': [dict({'model': _T + f'hair_{t}'}, **({'y': y} if y else {})) for y in ((90, 270) if a == 'x' else (0, 180))] for a in 'xz' for t in range(7)}); _as_block('hair', 'hair_4')
for _k in range(16):
    _cube(f'stitch_{_k}')
_states('stitch', {f'patch={k}': [{'model': _T + f'stitch_{k}'}, {'model': _T + f'stitch_{k}', 'y': 180}] for k in range(16)}); _as_block('stitch', 'stitch_0')
_cube('piping'); _states('piping', {'': [{'model': _T + 'piping'}, {'model': _T + 'piping', 'y': 90}]}); _as_block('piping')
_model('bears', {'textures': {'particle': _T + 'skin_0_5'}}); _states('bears', {'': {'model': _T + 'bears'}})
# the bells are drawn as they swing; what stands there of itself is only what they hang in
_states('lullaby_bell', {f'sign={i}': {'model': _T + 'lullaby_yoke'} for i in range(7)}); _as_block('lullaby_bell', 'lullaby_whole', gui=([20, 30, 0], [0, -0.6, 0], 0.62))
_states('folded', {f'facing={d}': _y('folded', d) for d in ROT}); _as_block('folded', gui=([0, 180, 0], [0, 0, 0], 0.92))
_flat_item('tin'); _flat_item('addressed')
