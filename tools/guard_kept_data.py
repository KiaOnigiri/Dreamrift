# Two things of the waking world that have to be kept for one night (1.5.0): a star that has fallen and a flower that opens once. Run from gen_data.py after guard_strange_data.py.
for _i in ('fallen_star', 'one_night_seed', 'one_night_nectar'):
    imodel(_i)
for _i in ('sack_thief', 'dusk_hare'):
    w(f'{A}/models/item/{_i}_spawn_egg.json', {'parent': 'minecraft:item/template_spawn_egg'})
w(f'{A}/particles/star_spark.json', {'textures': [f'{M}:star_spark_{_k}' for _k in range(3)]})
w(f'{A}/particles/one_night_pollen.json', {'textures': [f'{M}:one_night_pollen_{_k}' for _k in range(2)]})

# ---------------------------------------------------------------- the splinters of the star: they grow out of whatever they are set on, as the amethyst does
w(f'{A}/models/block/star_splinter.json', {'parent': 'minecraft:block/cross', 'textures': {'cross': f'{M}:block/star_splinter'}})
w(f'{A}/models/item/star_splinter.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:block/star_splinter'}})
w(f'{A}/blockstates/star_splinter.json', {'variants': {f'facing={_d}': dict({'model': f'{M}:block/star_splinter'}, **_r) for _d, _r in (
    ('up', {}), ('down', {'x': 180}), ('north', {'x': 90}), ('south', {'x': 90, 'y': 180}), ('west', {'x': 90, 'y': 270}), ('east', {'x': 90, 'y': 90}))}})
block_self('star_splinter')
_add_tag('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:star_splinter'])

# ---------------------------------------------------------------- the flower: how it is drawn while it is open is told in guard_kept_tex.py
from guard_kept_tex import bloom as _bloom
for _k in (0, 1, 2, 3, 7):
    w(f'{A}/models/block/one_night_flower_{_k}.json', {'parent': 'minecraft:block/cross', 'textures': {'cross': f'{M}:block/one_night_flower_{_k}'}})
for _k, _n in ((4, 'poor'), (5, 'half'), (6, 'full')):
    w(f'{A}/models/block/one_night_flower_{_k}.json', _bloom(_n))
w(f'{A}/blockstates/one_night_flower.json', {'variants': {f'stage={_k}': {'model': f'{M}:block/one_night_flower_{_k}'} for _k in range(8)}})
tag('blocks', M, 'one_night_soil', ['#minecraft:dirt', 'minecraft:farmland'])
tag('blocks', M, 'hides_one_night_seed', ['minecraft:grass', 'minecraft:tall_grass', 'minecraft:fern', 'minecraft:large_fern'])
_add_tag('blocks', 'minecraft', 'sword_efficient', [f'{M}:one_night_flower'])
# (what is had of it depends on how well it has been kept: the block itself says; this is for whoever asks the table)
w(f'{D}/{M}/loot_tables/blocks/one_night_flower.json', {'type': 'minecraft:block', 'pools': [pool([item(f'{M}:one_night_seed')], conditions=[{'condition': 'minecraft:survives_explosion'}])]})

# ---------------------------------------------------------------- where a star may come down: on ground nobody has made, a long way from anything somebody has
tag('blocks', M, 'crater_ground', ['#minecraft:dirt', '#minecraft:sand', '#minecraft:terracotta', '#minecraft:base_stone_overworld', '#minecraft:nylium'] + [mc(_i) for _i in ('gravel', 'sandstone', 'red_sandstone', 'snow_block', 'clay', 'moss_block', 'calcite')])
tag('blocks', M, 'somebody_built', [f'#minecraft:{_i}' for _i in ('planks', 'stairs', 'slabs', 'walls', 'fences', 'fence_gates', 'doors', 'trapdoors', 'beds', 'wool', 'wool_carpets', 'rails', 'crops', 'stone_bricks', 'candles', 'all_signs', 'banners', 'buttons',
    'pressure_plates', 'campfires', 'anvil', 'cauldrons', 'shulker_boxes', 'flower_pots', 'impermeable')] + [mc(_i) for _i in ('cobblestone', 'mossy_cobblestone', 'torch', 'wall_torch', 'soul_torch', 'soul_wall_torch', 'lantern', 'soul_lantern', 'glass_pane',
    'farmland', 'dirt_path', 'bricks', 'crafting_table', 'furnace', 'smoker', 'blast_furnace', 'chest', 'barrel', 'scaffolding', 'ladder', 'hay_block', 'bookshelf', 'composter', 'smooth_stone', 'polished_andesite', 'polished_diorite', 'polished_granite', 'iron_bars', 'chain',
    'cut_sandstone', 'smooth_sandstone', 'redstone_wire', 'redstone_lamp', 'glowstone', 'sea_lantern', 'iron_block', 'gold_block', 'tnt')] + [f'minecraft:{_c}_concrete' for _c in ('white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray',
    'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black')] + [f'#{M}:guards'])

# ---------------------------------------------------------------- those who come. (What they carry goes back by itself; what they have about them besides is not much.)
entity_loot('sack_thief', [pool([item('minecraft:string', weight=4), item('minecraft:leather', weight=3), item('minecraft:gold_nugget', [count(1, 3)], 3), item('minecraft:glowstone_dust', weight=1)], conditions=[{'condition': 'minecraft:killed_by_player'}, chance(0.35)])])
entity_loot('dusk_hare', [])
entity_loot('hungry_phantom', [pool([item('minecraft:phantom_membrane')], conditions=[{'condition': 'minecraft:killed_by_player'}, chance(0.5)])])

_events.NEW.update({
    'entity.fallen_star.falls': ('star_falls', 'Падает звезда', 'Star falls'),
    'entity.fallen_star.lands': ('star_lands', 'Звезда ударяется о землю', 'Star strikes the ground'),
    'entity.fallen_star.hums': ('star_hums', 'Гудит звезда', 'Star hums'),
    'entity.fallen_star.chips': ('star_chips', 'Откалывают кусок звезды', 'Star is chipped at'),
    'entity.fallen_star.taken': ('star_taken', 'Откалывается кусок звезды', 'Piece of a star breaks off'),
    'entity.fallen_star.back': ('star_back', 'Возвращается кусок звезды', 'Piece of a star returns'),
    'entity.fallen_star.cools': ('star_cools', 'Остывает звезда', 'Star cools'),
    'entity.fallen_star.gone': ('star_gone', 'Гаснет звезда', 'Star goes out'),
    'entity.fallen_star.hot': ('star_hot', 'Шипит звезда', 'Star sizzles'),
    'entity.fallen_star.picked_up': ('star_picked', 'Поднята звезда', 'Star is picked up'),
    'entity.fallen_star.they_come': ('star_they_come', 'Кто-то крадётся', 'Somebody sneaks up'),
    'entity.fallen_star.sips': ('star_sips', 'Мотыль пьёт свет', 'Moth sips light'),
    'item.fallen_star.use': ('star_given', 'Звезда улетает', 'Star flies away'),
    'entity.sack_thief.ambient': ('thief_mutters', 'Воришка бормочет', 'Sack Thief mutters'),
    'entity.sack_thief.hurt': ('thief_hurt', 'Воришка ранен', 'Sack Thief hurts'),
    'entity.sack_thief.death': ('thief_dies', 'Воришка погибает', 'Sack Thief dies'),
    'entity.sack_thief.step': ('thief_steps', None, None),
    'block.one_night_flower.grow': ('flower_grows', 'Растёт цветок', 'Flower grows'),
    'block.one_night_flower.open': ('flower_opens', 'Раскрывается цветок', 'Flower opens'),
    'block.one_night_flower.hum': ('flower_hums', 'Дышит цветок', 'Flower breathes'),
    'block.one_night_flower.scent': ('flower_scent', 'Кто-то принюхивается', 'Somebody sniffs the air'),
    'block.one_night_flower.nibble': ('flower_nibbled', 'Обгрызают цветок', 'Flower is nibbled at'),
    'block.one_night_flower.taken': ('flower_taken', 'Пропала капля нектара', 'Drop of nectar is gone'),
    'block.one_night_flower.back': ('flower_back', 'Возвращается капля нектара', 'Drop of nectar returns'),
    'block.one_night_flower.shut': ('flower_shuts', 'Вянет цветок', 'Flower withers'),
    'block.one_night_flower.pick': ('flower_picked', 'Сорван цветок', 'Flower is picked'),
    'entity.dusk_hare.ambient': ('hare_sniffs', 'Заяц принюхивается', 'Dusk Hare sniffs'),
    'entity.dusk_hare.death': ('hare_gone', 'Заяц рассыпается', 'Dusk Hare scatters'),
    'entity.dusk_hare.step': ('hare_hops', None, None),
})
