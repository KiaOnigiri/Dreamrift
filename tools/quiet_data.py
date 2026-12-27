# The quiet hour: the world of its islands, the watchman's chair, the pillow, the moonlight, its sounds. Pictures: quiet_tex.py. Run from gen_data.py after the data of everything else.
w(f'{D}/{M}/dimension_type/quiet.json', {'ultrawarm': False, 'natural': True, 'coordinate_scale': 1.0, 'has_skylight': True, 'has_ceiling': False, 'ambient_light': 0.06,
    'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0, 'piglin_safe': False, 'bed_works': True, 'respawn_anchor_works': False, 'has_raids': False,
    'logical_height': 384, 'min_y': -64, 'height': 384, 'infiniburn': '#minecraft:infiniburn_overworld', 'effects': f'{M}:quiet'})
w(f'{D}/{M}/dimension/quiet.json', {'type': f'{M}:quiet', 'generator': {'type': f'{M}:quiet', 'biome_source': {'type': 'minecraft:fixed', 'biome': 'minecraft:the_void'}}})

# ---------------------------------------------------------------- what stands guard: whoever makes one names it here; what is not there yet is passed over
_may = lambda *names: [{'id': n if ':' in n else f'{M}:{n}', 'required': False} for n in names]
tag('items', M, 'guards', [f'{M}:quiet_pillow_thrower', f'{M}:quiet_lullaby_box', f'{M}:quiet_cat_cushion'] + _may('stone_owl', 'moonflower', 'sentinel_spindle', 'hollow_guard'))
_add_tag('blocks', M, 'guards', [f'{M}:quiet_pillow_thrower', f'{M}:quiet_lullaby_box', f'{M}:quiet_cat_cushion'])
tag('entity_types', M, 'guards', [f'{M}:quiet_watch_cat'] + _may('stone_owl', 'moonflower', 'sentinel_spindle', 'hollow_guard'))
tag('items', M, 'quiet_brings', _may('watch_candle', 'moon_bulb', 'moon_tub', 'moon_petal', 'moon_tea') + [f'{M}:sonnik', f'{M}:dream_thread', f'{M}:quiet_rattle', f'{M}:quiet_felt_soles', f'{M}:quiet_night_light', f'{M}:quiet_earplugs', f'{M}:quiet_nightcap', f'{M}:quiet_moon_feed'])
# what one throws about the neck of the First Cockerel, and what over his head
tag('items', M, 'quiet_nooses', [f'{M}:dream_thread', 'minecraft:string', 'minecraft:lead'])
tag('items', M, 'quiet_cloths', ['#minecraft:wool_carpets'])
tag('blocks', M, 'quiet_works', [f'{M}:quiet_chair', f'{M}:quiet_pillow_thrower', f'{M}:quiet_lullaby_box', f'{M}:quiet_cat_cushion', f'{M}:quiet_night_light'] + _may('stone_owl', 'moonflower', 'sentinel_spindle', 'hollow_guard'))
_add_tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:quiet_chair'])
# what burns with a flame, and can be blown out; and what flies about and stirs the air so that a draught is scattered by it
tag('blocks', M, 'quiet_flames', ['minecraft:torch', 'minecraft:wall_torch', 'minecraft:soul_torch', 'minecraft:soul_wall_torch', 'minecraft:lantern', 'minecraft:soul_lantern', 'minecraft:campfire', 'minecraft:soul_campfire',
    'minecraft:jack_o_lantern', '#minecraft:candles', '#minecraft:candle_cakes'] + _may('night_candle', 'sleep_incense'))
tag('entity_types', M, 'quiet_stirs_air', _may('quiet_feathers'))
# what one can set down on an island and take up again: what stands guard, or holds something that does; and, before the clock has struck ten, carpets and lamps. Nothing else gives way there
tag('blocks', M, 'quiet_posts', [f'#{M}:guards'] + _may('moon_tub'))
# (cloth that hangs in a window or a doorway: no draught comes through)
tag('blocks', M, 'quiet_drapes', ['#minecraft:banners'] + _may('hotel_curtain', 'hotel_portiere'))
tag('blocks', M, 'quiet_sets', [f'#{M}:quiet_posts', '#minecraft:wool_carpets', f'#{M}:quiet_flames', 'minecraft:end_rod', 'minecraft:moss_carpet', f'{M}:quiet_night_light', f'{M}:quiet_unfading_candle', f'{M}:quiet_spent_light'] + _may('moth_lantern'))
# none of those who come is cold in the snow
_add_tag('entity_types', 'minecraft', 'freeze_immune_entity_types', [f'{M}:quiet_{_c}' for _c in ('sleepless', 'mosquito', 'drop', 'creak', 'draught', 'shadow', 'thought', 'alarm', 'cat', 'chill', 'moth', 'snail', 'cockerel')])
# a light that has been blown out: what it was is drawn from what it was, but for a torch, which has a black head now
w(f'{A}/models/block/quiet_spent_light.json', {'textures': {'particle': f'{M}:block/quiet_torch_spent'}, 'elements': []})
w(f'{A}/models/block/quiet_torch_spent.json', {'parent': 'minecraft:block/template_torch', 'textures': {'torch': f'{M}:block/quiet_torch_spent'}})
w(f'{A}/models/block/quiet_torch_spent_wall.json', {'parent': 'minecraft:block/template_torch_wall', 'textures': {'torch': f'{M}:block/quiet_torch_spent'}})
w(f'{A}/blockstates/quiet_spent_light.json', {'variants': {f'facing={_d},looks={_l}': dict({'model': f'{M}:block/' + {'as_it_was': 'quiet_spent_light', 'torch': 'quiet_torch_spent', 'wall': 'quiet_torch_spent_wall'}[_l]},
    **({'y': _y} if _l == 'wall' and _y else {})) for _d, _y in (('east', 0), ('south', 90), ('west', 180), ('north', 270)) for _l in ('as_it_was', 'torch', 'wall')}})

# ---------------------------------------------------------------- the watchman's chair: a high back with a moon let into it, and the pillow on it
_CH = {'wood': f'{M}:block/quiet_chair', 'back': f'{M}:block/quiet_chair_back', 'pillow': f'{M}:block/quiet_pillow', 'particle': f'{M}:block/quiet_chair'}
def _wood(a, b, skip=(), **own):
    """A piece of the frame, cut from the plank where it lies; what is higher than the block goes on from its foot."""
    x0, y0, z0, x1, y1, z1 = *a, *b
    q = lambda v: v % 16 if v % 16 or v == 0 else 16
    up = lambda lo, hi: (16 - (hi - lo) - (lo % 16) if lo % 16 + hi - lo <= 16 else 0)
    v0 = up(y0, y1); v1 = min(16, v0 + y1 - y0)
    uv = {'north': [16 - x1, v0, 16 - x0, v1], 'south': [x0, v0, x1, v1], 'west': [z0, v0, z1, v1], 'east': [16 - z1, v0, 16 - z0, v1], 'up': [x0, z0, x1, z1], 'down': [x0, z0, x1, z1]}
    return dict({'from': list(a), 'to': list(b), 'faces': {s: {'uv': uv[s], 'texture': '#wood'} for s in uv if s not in skip}}, **own)
def _chair(pillow):
    els = [
        _wood((2, 6, 2), (14, 8, 14)),                                                                # the seat
        _wood((2, 0, 2), (4, 6, 4), ('up',)), _wood((12, 0, 2), (14, 6, 4), ('up',)),                 # its feet in front
        _wood((2, 0, 12), (4, 6, 14), ('up',)), _wood((12, 0, 12), (14, 6, 14), ('up',)),
        _wood((2, 8, 12), (4, 24, 14), ('down',)), _wood((12, 8, 12), (14, 24, 14), ('down',)),       # and the posts of its back
        _wood((3, 2, 4), (4, 3, 12), ('north', 'south')), _wood((12, 2, 4), (13, 3, 12), ('north', 'south')),
        _wood((4, 3, 12), (12, 4, 13), ('west', 'east')),
        # the back itself is one board, sawn through: a moon above, three bars below
        {'from': [4, 10, 12], 'to': [12, 22, 13], 'faces': {'north': {'uv': [4, 2, 12, 14], 'texture': '#back'}, 'south': {'uv': [12, 2, 4, 14], 'texture': '#back'}, 'up': {'uv': [4, 2, 12, 3], 'texture': '#back'}, 'down': {'uv': [4, 13, 12, 14], 'texture': '#back'}}},
    ]
    if pillow:
        side = {'uv': [3, 13, 13, 15], 'texture': '#pillow'}
        els.append({'from': [3, 8, 3], 'to': [13, 10, 12], 'faces': {'up': {'uv': [3, 2, 13, 11], 'texture': '#pillow'}, 'north': side, 'south': side, 'west': dict(side, uv=[3, 13, 12, 15]), 'east': dict(side, uv=[3, 13, 12, 15])}})
    return {'parent': 'minecraft:block/block', 'textures': _CH, 'elements': els, 'display': {
        'gui': {'rotation': [28, 215, 0], 'translation': [0, -2.6, 0], 'scale': [0.56] * 3}, 'ground': {'rotation': [0, 0, 0], 'translation': [0, 2, 0], 'scale': [0.28] * 3},
        'fixed': {'rotation': [0, 180, 0], 'translation': [0, -2.5, 0], 'scale': [0.52] * 3}, 'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 1.5, 0], 'scale': [0.34] * 3},
        'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, -1.5, 0], 'scale': [0.36] * 3}, 'firstperson_lefthand': {'rotation': [0, 225, 0], 'translation': [0, -1.5, 0], 'scale': [0.36] * 3}}}
w(f'{A}/models/block/quiet_chair.json', _chair(True))
w(f'{A}/models/block/quiet_chair_bare.json', _chair(False))
w(f'{A}/models/item/quiet_chair.json', {'parent': f'{M}:block/quiet_chair'})
w(f'{A}/blockstates/quiet_chair.json', {'variants': {f'facing={d},pillow={p}': dict({'model': f'{M}:block/quiet_chair' + ('' if p == 'true' else '_bare')}, **({'y': y} if y else {}))
    for d, y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)) for p in ('true', 'false')}})
w(f'{A}/models/block/quiet_bed.json', {'textures': {'particle': 'minecraft:block/oak_planks'}, 'elements': []})
w(f'{A}/blockstates/quiet_bed.json', {'variants': {'': {'model': f'{M}:block/quiet_bed'}}})
block_self('quiet_chair')
# planks, wool, a bottle of night and two threads of dream: nobody gets round a first night by a headboard
shaped('quiet_chair', ['P V', 'TWT', 'P P'], {'P': '#minecraft:planks', 'W': '#minecraft:wool', 'V': f'{M}:night_vial', 'T': f'{M}:dream_thread'}, 'quiet_chair')

# ---------------------------------------------------------------- what is kept of the First Cockerel: a weathervane. The foot is a block like any other; what turns is drawn by itself, from the second model
def _vane(foot):
    f = lambda uv, t='#v': {'uv': uv, 'texture': t}
    els = []
    if foot:
        els += [{'from': [5, 0, 5], 'to': [11, 1, 11], 'faces': {'up': f([0, 0, 6, 6]), 'down': f([0, 0, 6, 6]), **{_s: f([0, 6, 6, 7]) for _s in ('north', 'south', 'west', 'east')}}},
                {'from': [6, 1, 6], 'to': [10, 2, 10], 'faces': {'up': f([1, 1, 5, 5]), **{_s: f([0, 7, 4, 8]) for _s in ('north', 'south', 'west', 'east')}}},
                {'from': [7, 2, 7], 'to': [9, 9, 9], 'faces': {_s: f([6, 0, 8, 7]) for _s in ('north', 'south', 'west', 'east')}},
                {'from': [6, 4, 6], 'to': [10, 6, 10], 'faces': {'up': f([8, 0, 12, 4]), 'down': f([8, 0, 12, 4]), **{_s: f([8, 4, 12, 6]) for _s in ('north', 'south', 'west', 'east')}}}]
    if foot != 'only':
        # the arrow lies along the way it points, which is north; on it he stands
        els += [{'from': [7.5, 9, 0.5], 'to': [8.5, 10, 15.5], 'faces': {'up': f([15, 0, 16, 15]), 'down': f([15, 0, 16, 15]), 'west': f([0, 8, 15, 9]), 'east': f([15, 8, 0, 9]), 'north': f([15, 0, 16, 1]), 'south': f([15, 14, 16, 15])}},
                {'from': [8, 7, 0], 'to': [8, 12, 4], 'faces': {'west': f([0, 9, 4, 14]), 'east': f([4, 9, 0, 14])}},
                {'from': [8, 7, 12], 'to': [8, 12, 16], 'faces': {'west': f([4, 9, 8, 14]), 'east': f([8, 9, 4, 14])}},
                {'from': [7.5, 10, 2], 'to': [8.5, 22, 14], 'faces': {'west': f([0, 0, 12, 12], '#c'), 'east': f([12, 0, 0, 12], '#c')}}]
    return {'parent': 'minecraft:block/block', 'textures': {'v': f'{M}:block/cockerel_vane', 'c': f'{M}:block/cockerel_vane_bird', 'particle': f'{M}:block/cockerel_vane'}, 'elements': els, 'display': {
        'gui': {'rotation': [20, 60, 0], 'translation': [0, -2.2, 0], 'scale': [0.62] * 3}, 'ground': {'translation': [0, 2, 0], 'scale': [0.32] * 3}, 'fixed': {'rotation': [0, 90, 0], 'translation': [0, -3, 0], 'scale': [0.7] * 3},
        'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2, 0], 'scale': [0.375] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 0, 0], 'scale': [0.4] * 3}}}
w(f'{A}/models/block/cockerel_trophy.json', _vane('only'))
w(f'{A}/models/block/cockerel_vane_turns.json', _vane(False))
w(f'{A}/models/item/cockerel_trophy.json', _vane(True))
w(f'{A}/blockstates/cockerel_trophy.json', {'variants': {'': {'model': f'{M}:block/cockerel_trophy'}}})
block_self('cockerel_trophy')

imodel('quiet_moonlight')
# the pillow in one's hand and in one's pocket is a picture, as all things are; as it flies, and where it sticks, it is linen over down: a box, and at its corners what sticks out
def _pillow():
    p = lambda x, y, w_, h: {'uv': [x / 2, y / 2, (x + w_) / 2, (y + h) / 2], 'texture': '#p'}
    corner = {s: p(12, 10, 2, 2) for s in ('north', 'south', 'west', 'east', 'up', 'down')}
    return {'textures': {'p': f'{M}:item/quiet_pillow_soft', 'particle': f'{M}:item/quiet_pillow_soft'}, 'elements': [
        {'from': [1, 3, 5], 'to': [15, 13, 11], 'faces': {'north': p(0, 0, 14, 10), 'south': p(14, 0, 14, 10), 'west': p(0, 10, 6, 10), 'east': p(6, 10, 6, 10), 'up': p(0, 20, 14, 6), 'down': p(14, 20, 14, 6)}}]
        + [{'from': [x, y, 7], 'to': [x + 2, y + 2, 9], 'faces': corner} for x in (0, 14) for y in (2, 12)]}
w(f'{A}/models/item/quiet_pillow_soft.json', _pillow())
# (a picture that fills its square is a wall before one's eyes: in one's own hand it is a little smaller and lower than a sword is)
w(f'{A}/models/item/quiet_pillow.json', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': f'{M}:item/quiet_pillow'}, 'display': {
    'firstperson_righthand': {'rotation': [0, -90, 25], 'translation': [1.13, 2.2, 1.13], 'scale': [0.5, 0.5, 0.5]}, 'firstperson_lefthand': {'rotation': [0, 90, -25], 'translation': [1.13, 2.2, 1.13], 'scale': [0.5, 0.5, 0.5]},
    'thirdperson_righthand': {'rotation': [0, -90, 55], 'translation': [0, 4.0, 0.5], 'scale': [0.7, 0.7, 0.7]}, 'thirdperson_lefthand': {'rotation': [0, 90, -55], 'translation': [0, 4.0, 0.5], 'scale': [0.7, 0.7, 0.7]}},
    'overrides': [{'predicate': {f'{M}:soft': 1}, 'model': f'{M}:item/quiet_pillow_soft'}]})

# ---------------------------------------------------------------- what is paid for a watch, and what one can have for it
for _n in ('quiet_silver_hour', 'quiet_felt_soles', 'quiet_owl_lens', 'quiet_moon_feed', 'quiet_plan_thrower', 'quiet_plan_box', 'quiet_earplugs', 'quiet_rattle', 'quiet_folding_chair'):
    imodel(_n)
# the night light: a brass foot, a shade of oiled paper, and the holes in it are stars, or moons, or fish
def _light(k):
    sh = {'uv': [(8, 0, 8)[k], (0, 8, 8)[k], (16, 8, 16)[k], (8, 16, 16)[k]], 'texture': '#t'}; br = lambda uv: {'uv': uv, 'texture': '#t'}
    return {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': {'t': f'{M}:block/quiet_night_light', 'particle': f'{M}:block/quiet_night_light'}, 'elements': [
        {'from': [5, 0, 5], 'to': [11, 1, 11], 'faces': {_s: br([0, 0, 6, 6 if _s in ('up', 'down') else 1]) for _s in ('up', 'down', 'north', 'south', 'west', 'east')}},
        {'from': [7, 1, 7], 'to': [9, 2, 9], 'faces': {_s: br([2, 2, 4, 3]) for _s in ('north', 'south', 'west', 'east')}},
        {'from': [4, 2, 4], 'to': [12, 10, 12], 'shade': False, 'faces': {_s: sh for _s in ('north', 'south', 'west', 'east', 'up', 'down')}},
        {'from': [7.5, 10, 7.5], 'to': [8.5, 11, 8.5], 'faces': {_s: br([1, 1, 2, 2]) for _s in ('up', 'north', 'south', 'west', 'east')}}],
        'display': {'gui': {'rotation': [30, 225, 0], 'translation': [0, 1.5, 0], 'scale': [0.95] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.4] * 3}, 'fixed': {'translation': [0, 2, 0], 'scale': [0.8] * 3},
            'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 3, 0], 'scale': [0.5] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 3, 0], 'scale': [0.5] * 3}}}
for _k in range(3):
    w(f'{A}/models/block/quiet_night_light_{_k}.json', _light(_k))
w(f'{A}/models/item/quiet_night_light.json', {'parent': f'{M}:block/quiet_night_light_0'})
w(f'{A}/blockstates/quiet_night_light.json', {'variants': {f'shade={_k}': {'model': f'{M}:block/quiet_night_light_{_k}'} for _k in range(3)}})
block_self('quiet_night_light')
# the cushion of a cat that is on duty: it gives in the middle
w(f'{A}/models/block/quiet_cat_cushion.json', {'parent': 'minecraft:block/block', 'textures': {'t': f'{M}:block/quiet_cat_cushion', 'particle': f'{M}:block/quiet_cat_cushion'}, 'elements': [
    {'from': [2, 0, 2], 'to': [14, 3, 14], 'faces': {'up': {'uv': [0, 0, 12, 12], 'texture': '#t'}, 'down': {'uv': [0, 0, 12, 12], 'texture': '#t'}, **{_s: {'uv': [0, 12, 12, 15], 'texture': '#t'} for _s in ('north', 'south', 'west', 'east')}}}]
    + [{'from': list(_a), 'to': list(_b), 'faces': {'up': {'uv': [_a[0] - 2, _a[2] - 2, _b[0] - 2, _b[2] - 2], 'texture': '#t'}, **{_s: {'uv': [0, 12, (_b[0] - _a[0]) if _s in ('north', 'south') else (_b[2] - _a[2]), 13], 'texture': '#t'} for _s in ('north', 'south', 'west', 'east')}}}
       for _a, _b in (((2, 3, 2), (14, 4, 4)), ((2, 3, 12), (14, 4, 14)), ((2, 3, 4), (4, 4, 12)), ((12, 3, 4), (14, 4, 12)))],
    'display': {'gui': {'rotation': [32, 225, 0], 'translation': [0, 3, 0], 'scale': [0.72] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.3] * 3}, 'fixed': {'rotation': [-90, 0, 0], 'translation': [0, 0, -6], 'scale': [0.8] * 3},
        'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 3, 0], 'scale': [0.4] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 4, 0], 'scale': [0.42] * 3}}})
w(f'{A}/models/item/quiet_cat_cushion.json', {'parent': f'{M}:block/quiet_cat_cushion'})
w(f'{A}/blockstates/quiet_cat_cushion.json', {'variants': {f'facing={_d}': dict({'model': f'{M}:block/quiet_cat_cushion'}, **({'y': _y} if _y else {})) for _d, _y in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})
block_self('quiet_cat_cushion')
# two that are drawn by the game's own hand (quiet/client/GuardRenderers): here is only how they are held
_HELD = {'gui': {'rotation': [25, 205, 0], 'translation': [0, -1.5, 0], 'scale': [0.62] * 3}, 'ground': {'translation': [0, 3, 0], 'scale': [0.34] * 3}, 'fixed': {'rotation': [0, 180, 0], 'translation': [0, -2, 0], 'scale': [0.6] * 3},
    'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.38] * 3}, 'firstperson_righthand': {'rotation': [0, 135, 0], 'translation': [0, 1, 0], 'scale': [0.42] * 3}, 'firstperson_lefthand': {'rotation': [0, 135, 0], 'translation': [0, 1, 0], 'scale': [0.42] * 3}}
for _n, _t in (('quiet_pillow_thrower', 'minecraft:block/spruce_planks'), ('quiet_lullaby_box', 'minecraft:block/blue_terracotta')):
    w(f'{A}/models/block/{_n}.json', {'textures': {'particle': _t}, 'elements': []})
    w(f'{A}/blockstates/{_n}.json', {'variants': {'': {'model': f'{M}:block/{_n}'}}})
    w(f'{A}/models/item/{_n}.json', {'parent': 'minecraft:builtin/entity', 'textures': {'particle': _t}, 'display': dict(_HELD, **({'gui': {'rotation': [25, 205, 0], 'translation': [0, 0.8, 0], 'scale': [0.86] * 3}} if _n.endswith('box') else {}))})
    block_self(_n)
_add_tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:quiet_pillow_thrower', f'{M}:quiet_lullaby_box'])
# what is worn on the head: a cap that falls over to one side, with a tassel; a mask of silk, with somebody else's shut eyes on it
def _cap():
    f = lambda uv, t='#c': {'uv': uv, 'texture': t}; all_ = lambda uv: {_s: f(uv) for _s in ('north', 'south', 'west', 'east', 'up', 'down')}
    return {'textures': {'c': f'{M}:block/quiet_cap', 'particle': f'{M}:block/quiet_cap'}, 'elements': [
        {'from': [3.6, 6, 3.6], 'to': [12.4, 8.4, 12.4], 'faces': all_([0, 0, 9, 2])},
        {'from': [4.2, 8.4, 4.2], 'to': [11.8, 11.4, 11.8], 'faces': all_([0, 2, 8, 6])},
        {'from': [5, 11, 5], 'to': [11, 14, 11], 'rotation': {'angle': -22.5, 'axis': 'z', 'origin': [8, 11.2, 8]}, 'faces': all_([1, 0, 7, 4])},
        {'from': [10.2, 11.6, 6], 'to': [15.2, 14.6, 10], 'rotation': {'angle': -22.5, 'axis': 'z', 'origin': [10.6, 13, 8]}, 'faces': all_([2, 2, 7, 6])},
        {'from': [14, 8.4, 6.7], 'to': [16.6, 11.8, 9.3], 'rotation': {'angle': 0, 'axis': 'z', 'origin': [14.5, 11, 8]}, 'faces': all_([4, 0, 7, 2])}],
        'display': {'head': {'translation': [0, 6.4, 0], 'scale': [1.02, 1.02, 1.02]}, 'gui': {'rotation': [22, 200, 0], 'translation': [1.2, -1.6, 0], 'scale': [0.98] * 3}, 'ground': {'translation': [0, 1, 0], 'scale': [0.5] * 3}, 'fixed': {'rotation': [0, 180, 0], 'translation': [0, -1.5, 0], 'scale': [0.9] * 3},
            'thirdperson_righthand': {'rotation': [0, 0, 0], 'translation': [0, 0, 1], 'scale': [0.55] * 3}, 'firstperson_righthand': {'rotation': [0, 160, 0], 'translation': [1, 1.5, 0], 'scale': [0.6] * 3}}}
def _mask():
    f = lambda uv: {'uv': uv, 'texture': '#c'}
    return {'textures': {'c': f'{M}:block/quiet_cap', 'particle': f'{M}:block/quiet_cap'}, 'elements': [
        {'from': [3.6, 6.4, 3.3], 'to': [12.4, 10.4, 4.3], 'faces': {'north': f([0, 9, 16, 16]), 'south': f([0, 8, 16, 11]), 'up': f([0, 8, 16, 9]), 'down': f([0, 15, 16, 16]), 'west': f([0, 8, 1, 12]), 'east': f([0, 8, 1, 12])}},
        {'from': [3.4, 7.6, 3.8], 'to': [12.6, 9.2, 12.6], 'faces': {'west': f([0, 8, 9, 10]), 'east': f([0, 8, 9, 10]), 'south': f([0, 8, 9, 10])}}],
        'display': {'head': {'translation': [0, 6.4, 0], 'scale': [1.04, 1.04, 1.04]}, 'gui': {'rotation': [14, 196, 0], 'translation': [0, -0.6, 0], 'scale': [1.4] * 3}, 'ground': {'translation': [0, 1, 0], 'scale': [0.6] * 3}, 'fixed': {'rotation': [0, 180, 0], 'scale': [1.2] * 3},
            'thirdperson_righthand': {'rotation': [0, 0, 0], 'translation': [0, 0, 1], 'scale': [0.6] * 3}, 'firstperson_righthand': {'rotation': [0, 170, 0], 'translation': [1, 2.5, 0], 'scale': [0.7] * 3}}}
w(f'{A}/models/item/quiet_nightcap.json', _cap())
w(f'{A}/models/item/quiet_sleep_mask.json', _mask())
# two guards after his plans; the plan is used up, for he does not want it lying about
shaped('quiet_pillow_thrower', ['F F', 'SWS', 'PXP'], {'F': '#minecraft:wooden_fences', 'S': 'minecraft:string', 'W': '#minecraft:wool', 'P': '#minecraft:planks', 'X': f'{M}:quiet_plan_thrower'}, 'quiet_pillow_thrower')
shaped('quiet_lullaby_box', [' G ', 'PJP', 'BXB'], {'G': 'minecraft:gold_ingot', 'J': 'minecraft:note_block', 'P': '#minecraft:planks', 'B': 'minecraft:copper_ingot', 'X': f'{M}:quiet_plan_box'}, 'quiet_lullaby_box')
# what a cat on duty sees to by itself
tag('entity_types', M, 'quiet_cat_prey', [f'{M}:quiet_mosquito', 'minecraft:silverfish', 'minecraft:endermite', 'minecraft:phantom', 'minecraft:vex'] + _may('dream_mote'))

# ---------------------------------------------------------------- things that need a quiet night, and what becomes of them
w(f'{A}/models/block/quiet_vigil.json', {'textures': {'particle': 'minecraft:block/candle'}, 'elements': []})
w(f'{A}/blockstates/quiet_vigil.json', {'variants': {'': {'model': f'{M}:block/quiet_vigil'}}})
w(f'{A}/models/block/quiet_giant_crop.json', {'textures': {'particle': 'minecraft:block/wheat_stage7'}, 'elements': []})
w(f'{A}/blockstates/quiet_giant_crop.json', {'variants': {'': {'model': f'{M}:block/quiet_giant_crop'}}})
# the egg, laid of six slabs; what lies over it, frost or the light from within, is of the same slabs
def _eggs(side, top, tint=None, **more):
    els = []
    for y0, y1, a in ((0, 1, 5), (1, 3, 4), (3, 8, 3), (8, 10, 4), (10, 12, 5), (12, 13, 6)):
        b = 16 - a; f = lambda uv, t: dict({'uv': uv, 'texture': t}, **({} if tint is None else {'tintindex': tint}))
        els.append({'from': [a, y0, a], 'to': [b, y1, b], **more, 'faces': {**{_s: f([a, 16 - y1, b, 16 - y0], '#side') for _s in ('north', 'south', 'west', 'east')}, 'up': f([a, a, b, b], '#top'), 'down': f([a, a, b, b], '#top')}})
    return {'parent': 'minecraft:block/block', 'textures': {'side': f'{M}:block/{side}', 'top': f'{M}:block/{top}', 'particle': f'{M}:block/{side}'}, 'elements': els}
w(f'{A}/models/block/quiet_egg.json', dict(_eggs('quiet_egg', 'quiet_egg_top'), display={'gui': {'rotation': [22, 225, 0], 'translation': [0, 0.6, 0], 'scale': [0.86] * 3}, 'ground': {'translation': [0, 2, 0], 'scale': [0.4] * 3}, 'fixed': {'scale': [0.8] * 3},
    'thirdperson_righthand': {'rotation': [75, 45, 0], 'translation': [0, 2.5, 0], 'scale': [0.42] * 3}, 'firstperson_righthand': {'rotation': [0, 45, 0], 'translation': [0, 2, 0], 'scale': [0.46] * 3}}))
w(f'{A}/models/block/quiet_egg_shine.json', _eggs('quiet_egg_shine', 'quiet_egg_shine_top', 0, shade=False))
for _k in range(3):
    w(f'{A}/models/block/quiet_egg_frost_{_k + 1}.json', _eggs(f'quiet_egg_frost_{_k}', f'quiet_egg_frost_top_{_k}'))
w(f'{A}/models/item/quiet_egg.json', {'parent': f'{M}:block/quiet_egg'})
w(f'{A}/blockstates/quiet_egg.json', {'variants': {'': {'model': f'{M}:block/quiet_egg'}}})
block_self('quiet_egg')
# the candle that does not go out: where one, two, three or four of them stand, they stand as candles do; about each is wound a thread of silver, and its flame is a thing that stands still
def _unfading(which):
    els = []
    for x, z, h in which:
        wax = lambda uv: {'uv': uv, 'texture': '#wax', 'tintindex': 0}; sil = {'uv': [0, 14 - h + 2, 2, 16], 'texture': '#silver'}
        els.append({'from': [x, 0, z], 'to': [x + 2, h, z + 2], 'faces': {**{_s: wax([0, 8, 2, 8 + h]) for _s in ('north', 'south', 'west', 'east')}, 'up': wax([0, 6, 2, 8]), 'down': wax([0, 14, 2, 16])}})
        els.append({'from': [x - 0.06, 0, z - 0.06], 'to': [x + 2.06, h, z + 2.06], 'faces': {_s: sil for _s in ('north', 'south', 'west', 'east')}})
        for angle in (45, -45):
            turn = {'angle': angle, 'axis': 'y', 'origin': [x + 1, h, z + 1]}
            els.append({'from': [x + 0.5, h, z + 1], 'to': [x + 1.5, h + 1, z + 1], 'rotation': turn, 'faces': {_s: {'uv': [0, 5, 1, 6], 'texture': '#silver'} for _s in ('north', 'south')}})
            els.append({'from': [x - 1.5, h + 0.6, z + 1], 'to': [x + 3.5, h + 6.35, z + 1], 'rotation': turn, 'shade': False, 'faces': {_s: {'uv': [0, 0, 7, 8], 'texture': '#flame'} for _s in ('north', 'south')}})
    return {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': {'wax': f'{M}:block/quiet_unfading_wax', 'silver': f'{M}:block/quiet_unfading_silver', 'flame': f'{M}:block/quiet_still_flame', 'particle': f'{M}:block/quiet_unfading_wax'}, 'elements': els}
for _k, _w in enumerate((((7, 7, 6),), ((5, 7, 5), (9, 6, 6)), ((7, 9, 3), (5, 7, 5), (8, 6, 6)), ((6, 8, 3), (9, 8, 5), (5, 5, 5), (8, 5, 6)))):
    w(f'{A}/models/block/quiet_unfading_candle_{_k + 1}.json', _unfading(_w))
w(f'{A}/blockstates/quiet_unfading_candle.json', {'variants': {f'candles={_k}': {'model': f'{M}:block/quiet_unfading_candle_{_k}'} for _k in range(1, 5)}})
w(f'{A}/models/item/quiet_unfading_candle.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:item/quiet_unfading_candle', 'layer1': f'{M}:item/quiet_unfading_candle_flame'}})
# what does not come near its light: nightmares, and what flies by night because somebody has not slept. What one can put about the shoulders of the Chill
tag('entity_types', M, 'quiet_shuns_light', ['minecraft:phantom', 'minecraft:vex'] + _may('sleepless', 'nightmare', 'wandering_nightmare', 'omen', 'dream_mote', 'crypt_guard', 'quiet_sleepless', 'quiet_shadow'))
tag('items', M, 'quiet_covers', ['#minecraft:wool', '#minecraft:wool_carpets'])

# ---------------------------------------------------------------- what is seen in the air
for _n, _k in (('quiet_letter', 4), ('quiet_mist', 4), ('quiet_moon', 3), ('quiet_feather', 3), ('quiet_wet', 2), ('quiet_streak', 4), ('quiet_fluff', 3), ('quiet_scrap', 6), ('quiet_plume', 4), ('quiet_spot', 3), ('quiet_ripple', 5)):
    w(f'{A}/particles/{_n}.json', {'textures': [f'{M}:{_n}_{_i}' for _i in range(_k)]})

# ---------------------------------------------------------------- sounds (one file of a family is named: tools/sound/quiet.py says how many takes there are)
_Q = {'quiet.nods_off': 'quiet_nods_off1', 'quiet.stroke': 'quiet_stroke1', 'quiet.gate': 'quiet_gate1', 'quiet.stirs': 'quiet_stirs1', 'quiet.mumbles': 'quiet_mumbles1', 'quiet.tuck': 'quiet_tuck1', 'quiet.rock': 'quiet_rock1',
    'quiet.whimper': 'quiet_whimper1', 'quiet.wakes': 'quiet_wakes', 'quiet.morning': 'quiet_morning', 'quiet.breath': 'quiet_breath1', 'quiet.breath_out': 'quiet_breath_out1', 'quiet.whistle': 'quiet_whistle1', 'quiet.snore': 'quiet_snore1', 'quiet.melt': 'quiet_melt1', 'quiet.seep': 'quiet_seep1', 'quiet.firm': 'quiet_firm1',
    'quiet.lit': 'quiet_lit1', 'quiet.dim': 'quiet_dim1', 'quiet.light': 'quiet_light1', 'item.quiet_pillow.puff': 'quiet_puff1', 'block.quiet_chair.sit': 'quiet_sit1',
    'entity.quiet_sleepless.whisper': 'quiet_whisper1', 'entity.quiet_mosquito.whine': 'quiet_whine', 'entity.quiet_mosquito.bite': 'quiet_bite1', 'entity.quiet_mosquito.death': 'quiet_squashed1',
    'entity.quiet_drop.plip': 'quiet_plip1', 'entity.quiet_drop.death': 'quiet_burst1',
    'entity.quiet_creak.step': 'quiet_creak_step1', 'entity.quiet_creak.hurt': 'quiet_creak_hurt1', 'entity.quiet_draught.sough': 'quiet_sough1', 'entity.quiet_draught.whistle': 'quiet_chink1',
    'entity.quiet_draught.blow': 'quiet_blow1', 'entity.quiet_draught.slam': 'quiet_slam1', 'entity.quiet_draught.rattle': 'quiet_rattle1', 'entity.quiet_shadow.sit': 'quiet_weighs1',
    'entity.quiet_shadow.breath': 'quiet_heavy1', 'entity.quiet_shadow.shrink': 'quiet_shrink1', 'entity.quiet_shadow.through': 'quiet_through1', 'entity.quiet_thought.mutter': 'quiet_mutter1',
    'entity.quiet_thought.unravel': 'quiet_unravel1', 'entity.quiet_thought.undone': 'quiet_undone1', 'entity.quiet_thought.break': 'quiet_breaks1', 'entity.quiet_alarm.tick': 'quiet_tick1',
    'entity.quiet_alarm.tock': 'quiet_tock1', 'entity.quiet_alarm.ring': 'quiet_ring1', 'entity.quiet_alarm.spring': 'quiet_spring1', 'entity.quiet_alarm.clatter': 'quiet_clatter1',
    'entity.quiet_alarm.smother': 'quiet_smother1', 'entity.quiet_cat.gallop': 'quiet_gallop1',
    'item.quiet_rattle.shake': 'quiet_rattling1', 'item.quiet_silver_hour.clink': 'quiet_coins1', 'entity.quiet_watchman.clapper': 'quiet_clapper1', 'entity.quiet_watchman.cart': 'quiet_cart1',
    'entity.quiet_watchman.yes': 'quiet_man_yes1', 'entity.quiet_watchman.no': 'quiet_man_no1', 'entity.quiet_watchman.ambient': 'quiet_man_says1', 'block.quiet_pillow_thrower.shoot': 'quiet_twang1',
    'block.quiet_lullaby_box.wind': 'quiet_winds1', 'block.quiet_lullaby_box.full': 'quiet_wound', 'block.quiet_lullaby_box.sing': 'quiet_sings1', 'block.quiet_lullaby_box.end': 'quiet_sung',
    'entity.quiet_pillow_shot.burst': 'quiet_bursts1', 'entity.quiet_pillow_shot.throw': 'quiet_throw1', 'entity.quiet_pillow_shot.catch': 'quiet_catch1',
    'entity.quiet_chill.teeth': 'quiet_teeth1', 'entity.quiet_chill.ambient': 'quiet_shivers1', 'entity.quiet_chill.step': 'quiet_icy_step1', 'entity.quiet_chill.hurt': 'quiet_chill_hurt1', 'entity.quiet_chill.death': 'quiet_shatters1',
    'entity.quiet_chill.sigh': 'quiet_sighs1', 'entity.quiet_chill.thaw': 'quiet_thaws', 'entity.quiet_moth.flutter': 'quiet_flutters1', 'entity.quiet_moth.eat': 'quiet_munches1', 'entity.quiet_moth.hurt': 'quiet_moth_hurt1', 'entity.quiet_moth.death': 'quiet_moth_dust1',
    'entity.quiet_snail.slide': 'quiet_slides1', 'entity.quiet_snail.hide': 'quiet_snail_hides1', 'entity.quiet_snail.knock': 'quiet_snail_knock1', 'entity.quiet_snail.pick_up': 'quiet_snail_plop1', 'entity.quiet_snail.hurt': 'quiet_snail_hurt1',
    'entity.quiet_snail.death': 'quiet_snail_falls_in1', 'entity.quiet_dawn_chick.ambient': 'quiet_chick_peeps1', 'entity.quiet_dawn_chick.happy': 'quiet_chick_happy1', 'entity.quiet_dawn_chick.warn': 'quiet_chick_warns1',
    'entity.quiet_dawn_chick.crow': 'quiet_chick_crows1', 'entity.quiet_dawn_chick.hurt': 'quiet_chick_hurt1', 'block.quiet_egg.hatch': 'quiet_hatches', 'block.quiet_egg.peep': 'quiet_egg_peeps1', 'block.quiet_egg.tap': 'quiet_egg_taps1',
    'block.quiet_egg.crack': 'quiet_egg_cracks1', 'block.quiet_egg.beat': 'quiet_egg_beats', 'quiet.candle.sputter': 'quiet_sputters1', 'quiet.candle.hiss': 'quiet_hisses1', 'quiet.candle.trim': 'quiet_trims1',
    'block.quiet_unfading_candle.steady': 'quiet_steadies', 'block.quiet_giant_crop.grow': 'quiet_grows',
    **{f'entity.quiet_cockerel.{_v}': f'cock_{_f}' for _v, _f in (('wings', 'wings1'), ('breath', 'breath'), ('crow', 'crow'), ('land', 'land1'), ('fall', 'fall1'), ('ambient', 'cluck1'), ('step', 'step1'), ('aim', 'aim1'), ('peck', 'peck1'),
        ('choke', 'choke1'), ('drowse', 'drowse'), ('spit', 'spit1'), ('noose', 'noose'), ('ruffle', 'ruffle1'), ('hurt', 'hurt1'), ('death', 'beaten'), ('sun', 'sun'), ('own', 'own'))},
    'block.cockerel_trophy.crow': 'cock_vane', 'block.cockerel_trophy.turn': 'cock_turn1',
    **{f'quiet.lullaby.{_v}': f'quiet_lull_{_v}' for _v in ('box', 'harp', 'bow', 'hum', 'bells', 'clock', 'drum')}}
SOUNDS.update({k: ([v], False) for k, v in _Q.items()})
SOUNDS['quiet.air'] = (['air_quiet'], True)
