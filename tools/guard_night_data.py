# Two that stand guard by night (1.4.0): the moonflower and the sentinel spindle. Run from gen_data.py after night_data.py. The pictures are painted by guard_night_tex.py.
_G = f'{M}:block/'

# ---------------------------------------------------------------- how they look
# (the plant is made as the game makes its own: two planes that cross, a half to each block; the one flat flower on it is drawn by guard/night/client/FlowerRenderer.java, for it turns)
for _n in ('stage0', 'stage1', 'bottom', 'bottom_tub', 'top_young', 'top'):
    w(f'{A}/models/block/moonflower_{_n}.json', {'parent': 'minecraft:block/cross', 'textures': {'cross': f'{_G}moonflower_{_n}'}})
for _n in ('stage0', 'stage1'):
    # the same, on the earth of a tub
    _turn, _faces = {'origin': [8, 8, 8], 'axis': 'y', 'angle': 45, 'rescale': True}, lambda *f: {k: {'uv': [0, 0, 16, 16], 'texture': '#cross'} for k in f}
    w(f'{A}/models/block/moonflower_{_n}_tub.json', {'ambientocclusion': False, 'textures': {'cross': f'{_G}moonflower_{_n}', 'particle': '#cross'}, 'elements': [
        {'from': [0.8, 7, 8], 'to': [15.2, 23, 8], 'rotation': _turn, 'shade': False, 'faces': _faces('north', 'south')},
        {'from': [8, 7, 0.8], 'to': [8, 23, 15.2], 'rotation': _turn, 'shade': False, 'faces': _faces('west', 'east')}]})
_box = lambda a, b, faces, **up: {'from': a, 'to': b, 'faces': dict({k: {'texture': '#side'} for k in faces.split()}, **up)}
w(f'{A}/models/block/moon_tub.json', {'parent': 'minecraft:block/block', 'textures': {'side': f'{_G}moon_tub_side', 'top': f'{_G}moon_tub_top', 'particle': f'{_G}moon_tub_side'}, 'elements': [
    _box([2, 0, 2], [14, 4, 14], 'north south east west', down={'texture': '#top', 'uv': [2, 0, 14, 2], 'cullface': 'down'}),
    _box([1, 4, 1], [15, 8, 3], 'north south', up={'texture': '#top'}, down={'texture': '#top'}, east={'texture': '#side'}, west={'texture': '#side'}),
    _box([1, 4, 13], [15, 8, 15], 'north south', up={'texture': '#top'}, down={'texture': '#top'}, east={'texture': '#side'}, west={'texture': '#side'}),
    _box([1, 4, 3], [3, 8, 13], 'east west', up={'texture': '#top'}, down={'texture': '#top'}),
    _box([13, 4, 3], [15, 8, 13], 'east west', up={'texture': '#top'}, down={'texture': '#top'}),
    _box([3, 6, 3], [13, 7, 13], '', up={'texture': '#top'})]})
_part = lambda when, model: {'when': when, 'apply': {'model': _G + model}}
_ages = ('stage0', 'stage1', 'bottom', 'bottom')
w(f'{A}/blockstates/moonflower.json', {'multipart': [_part({'half': 'lower', 'tub': 'true'}, 'moon_tub')]
    + [_part({'half': 'lower', 'age': str(i), 'tub': t}, f'moonflower_{n}' + ('_tub' if t == 'true' else '')) for i, n in enumerate(_ages) for t in ('false', 'true')]
    + [_part({'half': 'upper', 'age': '2'}, 'moonflower_top_young'), _part({'half': 'upper', 'age': '3'}, 'moonflower_top')]})
w(f'{A}/blockstates/moon_tub.json', {'variants': {'': {'model': _G + 'moon_tub'}}})
w(f'{A}/models/item/moon_tub.json', {'parent': _G + 'moon_tub'})
# (the spindle is drawn by guard/night/client/SpindleRenderer.java; what flies off it when it is broken is copper)
w(f'{A}/models/block/sentinel_spindle.json', {'textures': {'particle': 'minecraft:block/copper_block'}})
w(f'{A}/blockstates/sentinel_spindle.json', {'variants': {'': {'model': _G + 'sentinel_spindle'}}})
_at = lambda r, t, s: {'rotation': r, 'translation': t, 'scale': [s, s, s]}
w(f'{A}/models/item/sentinel_spindle.json', {'parent': 'builtin/entity', 'gui_light': 'side', 'textures': {'particle': 'minecraft:block/copper_block'}, 'display': {
    'gui': _at([22, 205, 0], [0, -2.6, 0], 0.60), 'ground': _at([0, 0, 0], [0, 2, 0], 0.32), 'fixed': _at([0, 180, 0], [0, -2.6, 0], 0.62), 'head': _at([0, 180, 0], [0, 14, 0], 0.8),
    'thirdperson_righthand': _at([70, 45, 0], [0, 2.0, 1.4], 0.36), 'thirdperson_lefthand': _at([70, 225, 0], [0, 2.0, 1.4], 0.36),
    'firstperson_righthand': _at([0, 45, 0], [0, -0.4, 0], 0.42), 'firstperson_lefthand': _at([0, 225, 0], [0, -0.4, 0], 0.42)}})
for _i in ('moon_bulb', 'moon_petal', 'moon_tea'):
    imodel(_i)
w(f'{A}/models/item/moonflower.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{_G}moonflower_front'}})
for _i, _n in (('moon_mote', 2), ('moon_drop', 2), ('moon_petal', 2)):
    w(f'{A}/particles/{_i}.json', {'textures': [f'{M}:{_i}_{k}' for k in range(_n)]})

# ---------------------------------------------------------------- where they grow and what they are had for
tag('blocks', M, 'moonflower_soil', ['#minecraft:dirt', 'minecraft:farmland'])
tag('items', M, 'bulb_flowers', [mc(_i) for _i in ('red_tulip', 'orange_tulip', 'white_tulip', 'pink_tulip', 'allium', 'lily_of_the_valley')])
_add_tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:moon_tub'])
_add_tag('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:sentinel_spindle'])
_add_tag('blocks', 'minecraft', 'sword_efficient', [f'{M}:moonflower'])
# (whoever stands guard, for the roll of them: guard/Muster.java)
_add_tag('blocks', M, 'guards', [f'{M}:moonflower', f'{M}:sentinel_spindle'])
_LASTS = [{'condition': 'minecraft:survives_explosion'}]
_is = lambda b, **p: {'condition': 'minecraft:block_state_property', 'block': f'{M}:{b}', 'properties': p}
w(f'{D}/{M}/loot_tables/blocks/moonflower.json', {'type': 'minecraft:block', 'pools': [
    pool([item(f'{M}:moonflower')], conditions=_LASTS + [_is('moonflower', half='lower', age='3')]),
    pool([item(f'{M}:moon_bulb')], conditions=_LASTS + [_is('moonflower', half='lower'), {'condition': 'minecraft:inverted', 'term': _is('moonflower', age='3')}]),
    pool([item(f'{M}:moon_tub')], conditions=_LASTS + [_is('moonflower', half='lower', tub='true')])]})
block_self('moon_tub')
# (whether anything of what is on it goes with it, the spindle itself says)
block_self('sentinel_spindle')

shapeless('moon_bulb', [f'#{M}:bulb_flowers', f'{M}:dream_pollen', f'{M}:dream_pollen', f'{M}:dream_pollen', f'{M}:moon_water'], 'moon_bulb')
shapeless('moon_bulb_from_petals', [f'{M}:moon_petal'] * 4 + [f'{M}:dream_pollen'], 'moon_bulb')
shapeless('moon_tea', ['minecraft:potion', f'{M}:moon_petal', f'{M}:moon_petal', 'minecraft:sugar'], 'moon_tea')
w(f'{D}/{M}/recipes/light_blue_dye_from_moon_petal.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc', 'group': 'light_blue_dye', 'ingredients': [{'item': f'{M}:moon_petal'}], 'result': {'item': 'minecraft:light_blue_dye', 'count': 2}})
shaped('moon_tub', ['PDP', 'PCP', ' P '], {'P': '#minecraft:planks', 'D': 'minecraft:dirt', 'C': 'minecraft:copper_ingot'}, 'moon_tub')
shaped('sentinel_spindle', [' S ', 'CGC', 'C C'], {'S': f'{M}:dream_spindle', 'C': 'minecraft:copper_ingot', 'G': 'minecraft:gold_ingot'}, 'sentinel_spindle')

w(f'{D}/{M}/damage_type/moon_seed.json', {'message_id': f'{M}.moon_seed', 'exhaustion': 0.1, 'scaling': 'never'})
for _k in ('is_projectile', 'bypasses_cooldown'):
    _add_tag('damage_type', 'minecraft', _k, [f'{M}:moon_seed'])

# ---------------------------------------------------------------- how they sound
from sound import events as _events
_events.NEW.update({
    'block.moonflower.open': ('moonflower_open', 'Раскрывается луноцвет', 'Moonflower opens'),
    'block.moonflower.shut': ('moonflower_shut', 'Закрывается луноцвет', 'Moonflower closes'),
    'block.moonflower.aim': ('moonflower_aim', 'Луноцвет набирает свет', 'Moonflower gathers light'),
    'block.moonflower.shoot': ('moonflower_shoot', 'Луноцвет стреляет', 'Moonflower shoots'),
    'block.moonflower.cut': ('moonflower_cut', 'Срезан лепесток', 'Petal is cut'),
    'block.moonflower.drink': ('moonflower_drink', 'Луноцвет пьёт', 'Moonflower drinks'),
    'block.moonflower.grow': ('moonflower_grow', 'Растёт луноцвет', 'Moonflower grows'),
    'entity.moon_seed.hit': ('moon_seed_hit', 'Лопается лунное семечко', 'Moon seed bursts'),
    'block.sentinel_spindle.wind': ('spindle_wind', 'Раскручивается веретено', 'Spindle winds up'),
    'block.sentinel_spindle.throw': ('spindle_throw', 'Летит игла', 'Needle flies'),
    'block.sentinel_spindle.catch': ('spindle_catch', 'Затягивается петля', 'Loop is drawn tight'),
    'block.sentinel_spindle.taut': ('spindle_taut', 'Дрожит нить', 'Thread quivers'),
    'block.sentinel_spindle.reel': ('spindle_reel', 'Веретено мотает нить', 'Spindle reels in'),
    'block.sentinel_spindle.load': ('spindle_load', 'Наматывается нить', 'Thread is wound on'),
    'block.sentinel_spindle.set': ('spindle_set', 'Щёлкает бусина', 'Bead clicks'),
})
