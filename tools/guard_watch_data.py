# Two who stand watch (1.4.0): the stone owl, the hollow guard and the candle that raises it. Pictures: guard_watch_tex.py; sounds: sound/guard_watch.py. Run from gen_data.py after night_data.py.
# the owl is drawn by its own model wherever it is (guard/watch/client/StoneOwlRenderer): what stands here is only what its splinters are, and how it lies in a hand
w(f'{A}/models/block/stone_owl.json', {'textures': {'particle': f'{M}:block/dreamstone'}})
w(f'{A}/blockstates/stone_owl.json', {'variants': {'': {'model': f'{M}:block/stone_owl'}}})
def _held(rotation, translation, scale):
    return {'rotation': rotation, 'translation': translation, 'scale': [scale] * 3}
w(f'{A}/models/item/stone_owl.json', {'parent': 'minecraft:builtin/entity', 'gui_light': 'side', 'textures': {'particle': f'{M}:block/dreamstone'}, 'display': {
    'gui': _held([18, 205, 0], [0, -1.6, 0], 0.80), 'ground': _held([0, 0, 0], [0, 3, 0], 0.5), 'fixed': _held([0, 0, 0], [0, -1.5, 0], 0.9), 'head': _held([0, 180, 0], [0, 14, 0], 1.0),
    'thirdperson_righthand': _held([75, 135, 0], [0, 2.5, 0], 0.5), 'thirdperson_lefthand': _held([75, 135, 0], [0, 2.5, 0], 0.5),
    'firstperson_righthand': _held([0, 150, 0], [0, 2.2, 0], 0.33), 'firstperson_lefthand': _held([0, 150, 0], [0, 2.2, 0], 0.33)}})
# (one that has been burning before is shorter: guard/watch/client/WatchClient says by how much)
for _n in ('watch_candle', 'watch_candle_worn', 'watch_candle_stub'):
    imodel(_n, parent='minecraft:item/handheld')
w(f'{A}/models/item/watch_candle.json', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': f'{M}:item/watch_candle'}, 'overrides': [
    {'predicate': {f'{M}:burnt': 0.3}, 'model': f'{M}:item/watch_candle_worn'}, {'predicate': {f'{M}:burnt': 0.64}, 'model': f'{M}:item/watch_candle_stub'}]})
block_self('stone_owl')
tag_add('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:stone_owl'])
tag_add('entity_types', 'minecraft', 'arrows', [f'{M}:guard_arrow'])
tag_add('blocks', M, 'guards', [f'{M}:stone_owl'])                                       # (the blocks that are on the roll: guard/Muster.java)
shaped('stone_owl', ['G G', 'DFD', 'DDD'], {'G': f'{M}:moon_glass', 'D': f'{M}:dreamstone', 'F': 'minecraft:feather'}, 'stone_owl')
shaped('watch_candle', ['T', 'H', 'P'], {'T': f'{M}:dream_thread', 'H': 'minecraft:honeycomb', 'P': f'{M}:dream_pollen'}, 'watch_candle', 2)

for _e, _f in {'block.stone_owl.hoot': 'owl_hoot', 'block.stone_owl.hoot_dream': 'owl_dream', 'block.stone_owl.turn': 'owl_turn', 'block.stone_owl.ruffle': 'owl_ruffle',
               'entity.hollow_guard.rise': 'rise', 'entity.hollow_guard.sink': 'sink', 'entity.hollow_guard.step': 'step', 'entity.hollow_guard.stir': 'stir', 'entity.hollow_guard.hurt': 'hurt',
               'entity.hollow_guard.fall': 'fall', 'entity.hollow_guard.push': 'push', 'entity.hollow_guard.far': 'far', 'item.watch_candle.light': 'candle_on', 'item.watch_candle.snuff': 'candle_off'}.items():
    SOUNDS[_e] = (['watch_' + _f], False)
