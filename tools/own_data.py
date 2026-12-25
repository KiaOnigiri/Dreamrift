# A number of one's own, and the wing beyond the hundredth: its world, plans, tags, loot, recipes, models and sounds. Run from gen_data.py after the data of the hotel, in its names.
_OWN_TOOLS = os.path.dirname(os.path.abspath(__file__))
_on = {'__name__': 'own_rooms', '__file__': os.path.join(_OWN_TOOLS, 'own_rooms.py')}
exec(open(os.path.join(_OWN_TOOLS, 'own_rooms.py'), encoding='utf-8').read(), _on)

# ---------------------------------------------------------------- the world the numbers lie in: nothing, and no sky over it. One can sleep there, and things grow
w(f'{D}/{M}/dimension/own_room.json', {'type': f'{M}:own_room', 'generator': {'type': 'minecraft:flat', 'settings': {'biome': f'{M}:own_room', 'layers': [], 'lakes': False, 'features': False, 'structure_overrides': []}}})
w(f'{D}/{M}/dimension_type/own_room.json', {'ultrawarm': False, 'natural': True, 'coordinate_scale': 1.0, 'has_skylight': False, 'has_ceiling': False, 'ambient_light': 0.06, 'fixed_time': 18000,
    'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0, 'piglin_safe': False, 'bed_works': True, 'respawn_anchor_works': False, 'has_raids': False,
    'logical_height': 64, 'min_y': 0, 'height': 64, 'infiniburn': '#minecraft:infiniburn_overworld', 'effects': f'{M}:own_room'})
w(f'{D}/{M}/worldgen/biome/own_room.json', {'has_precipitation': False, 'temperature': 0.7, 'downfall': 0.4,
    'effects': {'sky_color': 0x0A0B18, 'fog_color': 0x0B0A14, 'water_color': 0x4B6B8F, 'water_fog_color': 0x141C2E, 'grass_color': 0x5F8A4A, 'foliage_color': 0x4F7C42}, 'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': []})

# ---------------------------------------------------------------- the three plans and what they are hung with
for _n, _r in _on['OWN'].items():
    _packed(f'{D}/{M}/dreamrift_hotel_rooms/{_n}.json', _r.data())
for _n, _v in _on['DECORS'].items():
    w(f'{D}/{M}/dreamrift_hotel_decor/{_n}.json', _v)

# ---------------------------------------------------------------- and what stands beyond the hundredth number
_wi = {'__name__': 'own_wing', '__file__': os.path.join(_OWN_TOOLS, 'own_wing.py')}
exec(open(os.path.join(_OWN_TOOLS, 'own_wing.py'), encoding='utf-8').read(), _wi)
for _n, _r in _wi['WING'].items():
    _packed(f'{D}/{M}/dreamrift_hotel_rooms/{_n}.json', _r.data())
for _n, _v in _wi['DECORS'].items():
    w(f'{D}/{M}/dreamrift_hotel_decor/{_n}.json', _v)
for _n, _v in _wi['FLOORS'].items():
    w(f'{D}/{M}/dreamrift_hotel_floors/{_n}.json', _v)

# ---------------------------------------------------------------- tags
_ours = lambda *names: [f'{M}:{n}' for n in names]
# (the keys and the plate go through every sleep: they belong to whoever has them, wherever that one is)
tag_add('items', M, 'crosses_layers', _ours('own_key', 'own_key_second', 'own_plate'))
for _t in ('wither_immune', 'dragon_immune', 'features_cannot_replace'):
    tag_add('blocks', 'minecraft', _t, _ours('own_shell', 'own_door'))
tag_add('blocks', 'minecraft', 'impermeable', _ours('own_window'))

# ---------------------------------------------------------------- the window
w(f'{D}/{M}/loot_tables/blocks/own_window.json', {'type': 'minecraft:block', 'pools': [pool([item(f'{M}:own_window')], conditions=[{'condition': 'minecraft:survives_explosion'}])]})
shaped('own_window', ['GNG', 'GDG', 'GNG'], {'G': 'minecraft:glass', 'N': 'minecraft:gold_nugget', 'D': _plan('walls')}, 'own_window', 16)
_PANE = {'pane': f'{M}:block/own_window', 'edge': f'{M}:block/own_window_top'}
for _k in ('post', 'side', 'side_alt', 'noside', 'noside_alt'):
    w(f'{A}/models/block/own_window_{_k}.json', {'parent': f'minecraft:block/template_glass_pane_{_k}', 'textures': _PANE})
w(f'{A}/blockstates/own_window.json', {'multipart': [{'apply': {'model': f'{M}:block/own_window_post'}}] + [
    {'when': {_d: _v}, 'apply': dict({'model': f'{M}:block/own_window_{_p}'}, **({'y': _y} if _y else {}))} for _d, _v, _p, _y in (
        ('north', 'true', 'side', 0), ('east', 'true', 'side', 90), ('south', 'true', 'side_alt', 0), ('west', 'true', 'side_alt', 90),
        ('north', 'false', 'noside', 0), ('east', 'false', 'noside_alt', 0), ('south', 'false', 'noside_alt', 90), ('west', 'false', 'noside', 270))]})
w(f'{A}/models/item/own_window.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:block/own_window'}})

# ---------------------------------------------------------------- plaster, and the door on its inner side (which is drawn by its block entity: here are only the crumbs of it)
w(f'{A}/models/block/own_shell.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{M}:block/own_shell'}})
w(f'{A}/blockstates/own_shell.json', {'variants': {'': {'model': f'{M}:block/own_shell'}}})
w(f'{A}/models/block/own_door.json', {'textures': {'particle': 'minecraft:block/dark_oak_planks'}})
w(f'{A}/blockstates/own_door.json', {'variants': {'': {'model': f'{M}:block/own_door'}}})
for _n in ('own_key', 'own_key_second', 'own_plate'):
    w(f'{A}/models/item/{_n}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:item/{_n}'}})

# ---------------------------------------------------------------- sounds: event -> its family in tools/sound/own.py
for _e, _f in {
        'block.own_door.gives': 'gives', 'block.own_door.stuck': 'stuck', 'block.own_door.open': 'opens', 'block.own_door.shut': 'shuts', 'block.own_plate.settle': 'settles', 'block.own_plate.hang': 'hangs',
        'ambient.own.furniture': 'furniture', 'ambient.own.thrown': 'thrown'}.items():
    SOUNDS[_e] = (['own_' + _f], False)
