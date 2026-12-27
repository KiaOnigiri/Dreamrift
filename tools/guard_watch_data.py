# Two who stand watch (1.4.0): the stone owl, the hollow guard and the candle that raises it. Pictures: guard_watch_tex.py; sounds: sound/guard_watch.py. Run from gen_data.py after night_data.py.
# the owl is drawn by its own model wherever it is (guard/watch/client/StoneOwlRenderer): what stands here is only what its splinters are, and how it lies in a hand
w(f'{A}/models/block/stone_owl.json', {'textures': {'particle': f'{M}:block/dreamstone'}})
w(f'{A}/blockstates/stone_owl.json', {'variants': {'': {'model': f'{M}:block/stone_owl'}}})
def _held(rotation, translation, scale):
    return {'rotation': rotation, 'translation': translation, 'scale': [scale] * 3}
w(f'{A}/models/item/stone_owl.json', {'parent': 'minecraft:builtin/entity', 'gui_light': 'side', 'textures': {'particle': f'{M}:block/dreamstone'}, 'display': {
    'gui': _held([18, 205, 0], [0, -1.6, 0], 0.80), 'ground': _held([0, 0, 0], [0, 3, 0], 0.5), 'fixed': _held([0, 0, 0], [0, -1.5, 0], 0.9), 'head': _held([0, 180, 0], [0, 14, 0], 1.0),
    'thirdperson_righthand': _held([75, 135, 0], [0, 2.5, 0], 0.5), 'thirdperson_lefthand': _held([75, 135, 0], [0, 2.5, 0], 0.5),
    'firstperson_righthand': _held([0, 150, 0], [0, 2, 0], 0.55), 'firstperson_lefthand': _held([0, 150, 0], [0, 2, 0], 0.55)}})
imodel('watch_candle', parent='minecraft:item/handheld')
block_self('stone_owl')
tag_add('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:stone_owl'])
# whom one has to meet oneself: no guard goes for them, and none is set down near them (the Great Nightmare is told apart in guard/Foes.java)
tag('entity_types', M, 'bosses', ['minecraft:ender_dragon', 'minecraft:wither', f'{M}:night_terror', f'{M}:terror_shadow', f'{M}:dream_eater'])

shaped('stone_owl', ['G G', 'DFD', 'DDD'], {'G': f'{M}:moon_glass', 'D': f'{M}:dreamstone', 'F': 'minecraft:feather'}, 'stone_owl')
shaped('watch_candle', ['T', 'H', 'P'], {'T': f'{M}:dream_thread', 'H': 'minecraft:honeycomb', 'P': f'{M}:dream_pollen'}, 'watch_candle', 2)

for _e, _f in {'block.stone_owl.hoot': 'owl_hoot', 'block.stone_owl.hoot_dream': 'owl_dream', 'block.stone_owl.turn': 'owl_turn', 'block.stone_owl.ruffle': 'owl_ruffle',
               'entity.hollow_guard.rise': 'rise', 'entity.hollow_guard.sink': 'sink', 'entity.hollow_guard.step': 'step', 'entity.hollow_guard.stir': 'stir', 'entity.hollow_guard.hurt': 'hurt',
               'entity.hollow_guard.fall': 'fall', 'entity.hollow_guard.push': 'push', 'entity.hollow_guard.far': 'far', 'item.watch_candle.light': 'candle_on', 'item.watch_candle.snuff': 'candle_off'}.items():
    SOUNDS[_e] = (['watch_' + _f], False)
