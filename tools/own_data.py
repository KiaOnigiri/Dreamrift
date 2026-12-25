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

# ================================================================================================ what there is beyond the hundredth number
tag_add('items', M, 'crosses_layers', _ours('wing_postcard', 'wing_tag'))
tag_add('blocks', 'minecraft', 'mineable/pickaxe', _ours('wing_exit'))
w(f'{D}/{M}/loot_tables/blocks/wing_exit.json', {'type': 'minecraft:block', 'pools': [pool([item(f'{M}:wing_exit')], conditions=[{'condition': 'minecraft:survives_explosion'}])]})
# (a landing has one parcel, and nobody takes that along)
w(f'{D}/{M}/loot_tables/blocks/wing_gift.json', {'type': 'minecraft:block', 'pools': []})

# ---- the parcel: a box ten wide and seven high with a lid that is a little wider, and a bow on it; opened, the lid leans against its side
_T_ = lambda n: f'{M}:block/{n}'
def _box(a, b, faces):
    return {'from': list(a), 'to': list(b), 'faces': {s_: {'uv': uv, 'texture': '#' + t_} for s_, (uv, t_) in faces.items()}}
def _walls(a, b, v0, v1, t_='side'):
    return {s_: ([a, v0, b, v1], t_) for s_ in ('north', 'south', 'west', 'east')}
_BODY = _box((3, 0, 3), (13, 7, 13), {**_walls(3, 13, 8, 15), 'down': ([3, 3, 13, 13], 'top')})
_LID = _box((2.5, 6, 2.5), (13.5, 8.5, 13.5), {**_walls(2.5, 13.5, 0, 2.5), 'up': ([2.5, 2.5, 13.5, 13.5], 'top'), 'down': ([2.5, 2.5, 13.5, 13.5], 'top')})
_BOW = [{'from': [0, 8.5, 8], 'to': [16, 16.5, 8], 'rotation': {'origin': [8, 8.5, 8], 'axis': 'y', 'angle': a_}, 'shade': False, 'faces': {'north': {'uv': [0, 8, 16, 16], 'texture': '#bow'}, 'south': {'uv': [0, 8, 16, 16], 'texture': '#bow'}}} for a_ in (45, -45)]
_GTEX = {'side': _T_('wing_gift_side'), 'top': _T_('wing_gift_top'), 'bow': _T_('wing_gift_bow'), 'in': _T_('wing_gift_in'), 'particle': _T_('wing_gift_side')}
w(f'{A}/models/block/wing_gift.json', {'textures': _GTEX, 'elements': [_BODY, _LID] + _BOW})
w(f'{A}/models/block/wing_gift_open.json', {'textures': _GTEX, 'elements': [_BODY, _box((4, 5.5, 4), (12, 5.6, 12), {'up': ([4, 4, 12, 12], 'in')}),
    {'from': [13, 0, 2.5], 'to': [15.5, 11, 13.5], 'rotation': {'origin': [13, 0, 8], 'axis': 'z', 'angle': 22.5}, 'faces': {'east': {'uv': [2.5, 2.5, 13.5, 13.5], 'texture': '#top'}, 'west': {'uv': [2.5, 2.5, 13.5, 13.5], 'texture': '#in'}, 'up': {'uv': [2.5, 0, 13.5, 2.5], 'texture': '#side', 'rotation': 90},
        'north': {'uv': [0, 2.5, 2.5, 13.5], 'texture': '#side'}, 'south': {'uv': [0, 2.5, 2.5, 13.5], 'texture': '#side'}}}]})
w(f'{A}/blockstates/wing_gift.json', {'variants': {'open=false': {'model': f'{M}:block/wing_gift'}, 'open=true': {'model': f'{M}:block/wing_gift_open'}}})

# ---- the sign over the way out: a flat case of brass on the wall with a lit face
_EX = lambda faces: {s_: {'uv': uv, 'texture': '#t'} for s_, uv in faces.items()}
w(f'{A}/models/block/wing_exit.json', {'textures': {'t': _T_('wing_exit'), 'particle': _T_('wing_exit')}, 'elements': [
    {'from': [0, 4, 14.5], 'to': [16, 12, 16], 'faces': _EX({'up': [0, 8, 16, 9], 'down': [0, 14, 16, 15], 'west': [0, 8, 1.5, 16], 'east': [0, 8, 1.5, 16], 'south': [0, 8, 16, 16]})},
    {'from': [0, 4, 14.5], 'to': [16, 12, 14.5], 'shade': False, 'faces': _EX({'north': [0, 0, 16, 8]})}]})
w(f'{A}/blockstates/wing_exit.json', {'variants': {f'facing={d_}': dict({'model': f'{M}:block/wing_exit'}, **({'y': y_} if y_ else {})) for d_, y_ in (('north', 0), ('east', 90), ('south', 180), ('west', 270))}})

for _n in ('wing_case', 'wing_view', 'wing_chain', 'wing_exit', 'wing_tag'):
    w(f'{A}/models/item/{_n}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:item/{_n}'}})
for _k in range(1, 12):
    w(f'{A}/models/item/wing_postcard_{_k}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:item/wing_postcard_{_k}'}})
w(f'{A}/models/item/wing_postcard.json', {'parent': f'{M}:item/wing_postcard_1', 'overrides': [{'predicate': {f'{M}:card': _k / 16.0}, 'model': f'{M}:item/wing_postcard_{_k}'} for _k in range(1, 12)]})

for _e, _f in {'ambient.wing.step_behind': 'step_behind', 'ambient.wing.turned': 'turned', 'ambient.wing.vacated': 'vacated', 'block.wing_gift.open': 'gift', 'block.wing_chain.holds': 'chain_holds', 'block.wing_chain.slide': 'chain_slide',
        'item.wing_postcard.turn': 'card', 'item.wing_tag.clink': 'tag', 'block.wing_view.wake': 'view', 'entity.wing_door.rise': 'door_rise', 'entity.wing_door.turn': 'door_turn', 'entity.wing_door.sink': 'door_sink'}.items():
    SOUNDS[_e] = (['wing_' + _f], False)
