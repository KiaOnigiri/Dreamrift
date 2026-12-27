# The hotel "The Thirteenth Hour": its world, tags, loot, recipes, models, blockstates and sounds. Run from gen_data.py.
_HOTEL_TOOLS = os.path.dirname(os.path.abspath(__file__))
_ns = {'__name__': 'hotel_rooms'}
exec(open(os.path.join(_HOTEL_TOOLS, 'hotel_rooms.py'), encoding='utf-8').read(), _ns)
_bad = _ns['problems']()
if _bad:
    sys.exit('hotel: ' + '; '.join(_bad))
for _d in ('dreamrift_hotel_rooms', 'dreamrift_hotel_decor', 'dreamrift_hotel_floors'):          # nothing stays behind of a room that is no more
    _dd = f'{D}/{M}/{_d}'
    if os.path.isdir(_dd):
        for _f in os.listdir(_dd):
            os.remove(os.path.join(_dd, _f))
def _packed(path, obj):
    """Rooms are written one row to a line, so that they can be read as plans."""
    os.makedirs(os.path.dirname(path), exist_ok=True)
    o = dict(obj)
    layers = o.pop('layers', None)
    s = json.dumps(o, ensure_ascii=False, indent=1)
    if layers is not None:
        s = s[:-2] + ',\n "layers": [\n' + ',\n'.join('  [\n' + ',\n'.join('   ' + json.dumps(r, ensure_ascii=False) for r in l) + '\n  ]' for l in layers) + '\n ]\n}'
    with open(path, 'w', encoding='utf-8') as f:
        f.write(s + '\n')
_ns['write'](_packed, f'{D}/{M}')

# ---------------------------------------------------------------- the world it stands in: nothing, and no sky over it
w(f'{D}/{M}/dimension/hotel.json', {'type': f'{M}:hotel', 'generator': {'type': 'minecraft:flat', 'settings': {'biome': f'{M}:hotel', 'layers': [], 'lakes': False, 'features': False, 'structure_overrides': []}}})
w(f'{D}/{M}/dimension_type/hotel.json', {'ultrawarm': False, 'natural': False, 'coordinate_scale': 1.0, 'has_skylight': False, 'has_ceiling': False, 'ambient_light': 0.06, 'fixed_time': 18000,
    'monster_spawn_light_level': 0, 'monster_spawn_block_light_limit': 0, 'piglin_safe': True, 'bed_works': False, 'respawn_anchor_works': False, 'has_raids': False,
    'logical_height': 256, 'min_y': 0, 'height': 256, 'infiniburn': '#minecraft:infiniburn_overworld', 'effects': f'{M}:hotel'})
w(f'{D}/{M}/worldgen/biome/hotel.json', {'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.0,
    'effects': {'sky_color': 0x0A0B18, 'fog_color': 0x0B0A14, 'water_color': 0x4B6B8F, 'water_fog_color': 0x141C2E}, 'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': []})

# ---------------------------------------------------------------- names used over and over
WOODS = ['mahogany', 'walnut', 'cream', 'navy']
PATTERNS = ['damask', 'stripe', 'sprig', 'lozenge', 'fan', 'moth']
DYES = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black']
DOORS = [f'hotel_door_{x}' for x in WOODS]
PAPERS = [f'hotel_wallpaper_{p}_{c}' for p in PATTERNS for c in DYES]
RUNNERS = [f'hotel_runner_{c}' for c in DYES]
COLOURED = ['hotel_armchair', 'hotel_banquette', 'hotel_bed', 'hotel_curtain', 'hotel_portiere', 'hotel_table_lamp', 'hotel_sheet', 'hotel_linen', 'hotel_quilted']
TALL = ['hotel_wardrobe', 'hotel_plant', 'hotel_coat_rack', 'hotel_vending', 'hotel_lift_door', 'hotel_coats', 'hotel_boards', 'hotel_grand_clock']
HIDES = [f'hotel_leather_{c}' for c in ('tan', 'oxblood', 'green', 'navy', 'black')]
WIDE = ['hotel_bath', 'hotel_piano']
WOODEN = [f'hotel_{k}_{x}' for k in ('panel', 'skirting', 'cornice', 'counter') for x in WOODS] + ['hotel_parquet_light', 'hotel_parquet_dark', 'hotel_parquet_star', 'hotel_nightstand', 'hotel_dresser',
    'hotel_wardrobe', 'hotel_table', 'hotel_coat_rack', 'hotel_piano', 'hotel_key_rack', 'hotel_radio', 'hotel_bed', *HIDES, 'hotel_luggage', 'hotel_shelf', 'hotel_boards', 'hotel_grand_clock']
STONE = ['hotel_tiles', 'hotel_tiles_green', 'hotel_plaster', 'hotel_ceiling', 'hotel_column', 'hotel_mantel', 'hotel_basin', 'hotel_bath', 'hotel_radiator', 'hotel_hearth', 'hotel_vending',
         'hotel_gilt', 'hotel_phone', 'hotel_lift_door', 'hotel_lift_panel', 'hotel_lift_dial', 'hotel_marble', 'hotel_marble_dark', 'hotel_marble_column', 'hotel_balustrade', 'hotel_rubble', 'hotel_latch', 'hotel_wire', 'hotel_brass']
SMALL = ['hotel_plate', 'hotel_door_lamp', 'hotel_sconce', 'hotel_chandelier', 'hotel_bell', 'hotel_mirror', 'hotel_picture', 'hotel_clock', 'hotel_umbrella_stand', 'hotel_tea_set', 'hotel_guest_book', 'hotel_booklets',
         'hotel_suitcase_small', 'hotel_suitcase_medium', 'hotel_suitcase_large', 'hotel_velvet', 'hotel_rain_pane', 'hotel_garden_glass', 'hotel_ivy', 'hotel_through_door', 'hotel_lining', 'hotel_coats', 'hotel_cord', 'hotel_crystal']
HELD = DOORS + PAPERS + RUNNERS + COLOURED + TALL + WIDE + WOODEN + STONE + SMALL
HELD = list(dict.fromkeys(HELD))

def tag_add(kind, ns, name, values):
    p = f'{D}/{ns}/tags/{kind}/{name}.json'
    have = json.load(open(p, encoding='utf-8'))['values'] if os.path.exists(p) else []
    tag(kind, ns, name, have + [v for v in values if v not in have])
def _m(*names):
    return [n if ':' in n or n.startswith('#') else f'{M}:{n}' for n in names]

# ---------------------------------------------------------------- tags
tag_add('items', M, 'crosses_layers', _m('hotel_bell', 'hotel_sign', 'hotel_robe', 'hotel_slippers', 'hotel_booklet', 'hotel_guest_card', 'hotel_umbrella', 'hotel_lighter', 'hotel_hairpin', 'hotel_watch', 'hotel_strange_key', 'hotel_livery_cap', 'hotel_livery_coat', 'hotel_livery_trousers', 'hotel_livery_shoes'))
tag('items', M, 'hotel_stays', _m('hotel_tip', 'hotel_key'))
tag('items', M, 'hotel_denied', ['#minecraft:boats', 'minecraft:bucket', 'minecraft:water_bucket', 'minecraft:lava_bucket', 'minecraft:powder_snow_bucket', 'minecraft:elytra', 'minecraft:firework_rocket', 'minecraft:end_crystal'])
for _k in ('blocks', 'items'):
    tag_add(_k, 'minecraft', 'wooden_doors', _m(*DOORS, 'hotel_through_door'))
    tag_add(_k, 'minecraft', 'beds', _m('hotel_bed'))
tag_add('blocks', 'minecraft', 'mineable/hoe', _m('hotel_ivy'))
tag_add('blocks', 'minecraft', 'mineable/axe', _m(*DOORS, 'hotel_through_door', *PAPERS, *WOODEN, 'hotel_suitcase_small', 'hotel_suitcase_medium', 'hotel_suitcase_large', 'hotel_armchair', 'hotel_banquette'))
tag_add('blocks', 'minecraft', 'mineable/pickaxe', _m(*STONE, 'hotel_plate', 'hotel_door_lamp', 'hotel_sconce', 'hotel_chandelier', 'hotel_bell', 'hotel_clock', 'hotel_umbrella_stand', 'hotel_table_lamp'))
tag_add('blocks', 'minecraft', 'dampens_vibrations', _m(*RUNNERS))
tag_add('blocks', 'minecraft', 'occludes_vibration_signals', _m('hotel_velvet'))
tag_add('blocks', 'minecraft', 'combination_step_sound_blocks', _m(*RUNNERS))

# ---------------------------------------------------------------- loot
def _state_copy(name, *props):
    return {'function': 'minecraft:copy_state', 'block': f'{M}:{name}', 'properties': list(props)}
def _when(name, **props):
    return {'condition': 'minecraft:block_state_property', 'block': f'{M}:{name}', 'properties': props}
for b in HELD:
    fn, cond = None, [{'condition': 'minecraft:survives_explosion'}]
    if b in COLOURED:
        # a thing in the colour it is made in keeps no mark of it, and so lies in one heap with new ones
        fn = [_state_copy(b, 'color') | {'conditions': [{'condition': 'minecraft:inverted', 'term': _when(b, color='white' if b in ('hotel_table_lamp', 'hotel_sheet', 'hotel_linen') else 'red')}]}]
    if b in DOORS:
        fn = [{'function': 'minecraft:copy_nbt', 'source': 'block_entity', 'ops': [{'source': 'Number', 'target': 'BlockEntityTag.Number', 'op': 'replace'}]}]
    if b == 'hotel_through_door':
        # it remembers which one it belongs to
        fn = [{'function': 'minecraft:copy_nbt', 'source': 'block_entity', 'ops': [{'source': 'Number', 'target': 'BlockEntityTag.Number', 'op': 'replace'}, {'source': 'Pair', 'target': 'Pair', 'op': 'replace'}]}]
    if b == 'hotel_luggage':
        # (the stack as it stood there; the commonest of them keeps no mark of it)
        fn = [_state_copy(b, 'look') | {'conditions': [{'condition': 'minecraft:inverted', 'term': _when(b, look='0')}]}]
    if b == 'hotel_rubble':
        fn = [count(2, 2) | {'conditions': [_when(b, heap='true')]}]
    if b == 'hotel_phone':
        fn = [{'function': 'minecraft:copy_nbt', 'source': 'block_entity', 'ops': [{'source': 'Number', 'target': 'BlockEntityTag.Number', 'op': 'replace'}]}]
    if b in DOORS + TALL + ['hotel_portiere', 'hotel_through_door']:
        cond.append(_when(b, half='lower'))
    if b in WIDE:
        cond.append(_when(b, part='left'))
    if b == 'hotel_bed':
        cond.append(_when(b, part='head'))
    pools = [pool([item(f'{M}:{b}', fn)], conditions=cond)]
    if b == 'hotel_armchair':
        pools.append(pool([item('minecraft:red_carpet')], conditions=[{'condition': 'minecraft:survives_explosion'}, _when(b, plaid='true')]))            # and the blanket that lay on it
    w(f'{D}/{M}/loot_tables/blocks/{b}.json', {'type': 'minecraft:block', 'pools': pools})
PLANS = ['hotel_plan_doors', 'hotel_plan_walls', 'hotel_plan_lights', 'hotel_plan_furniture', 'hotel_plan_service']
# How likely a hiding place of a floor holds what is only found there, in percent (hotel_book.py says them): two doors that lead to each other, the four pieces of the livery, the drawing of a lift, the watering can,
# a luggage cart to keep, the key to another's number
FINDS = {'through': 4, 'cap': 14, 'coat': 14, 'trousers': 14, 'shoes': 14, 'lift': 5, 'can': 6, 'cart': 4, 'strange': 5}
def _stash(name, rolls, entries):
    w(f'{D}/{M}/loot_tables/hotel/{name}.json', {'type': 'minecraft:chest', 'pools': [pool([item(i if ':' in i else f'{M}:{i}', [count(lo, hi)] if hi > 1 else None, wt) for i, lo, hi, wt in entries],
        rolls={'type': 'minecraft:uniform', 'min': rolls[0], 'max': rolls[1]} if rolls[0] != rolls[1] else rolls[0])]})
_stash('drawer', (1, 2), [('hotel_tip', 1, 2, 32), ('hotel_digit', 1, 2, 9), ('dream', 1, 3, 10), ('hotel_tea', 1, 1, 6), ('minecraft:candle', 1, 2, 7), ('minecraft:paper', 1, 4, 6), ('minecraft:cookie', 1, 3, 6),
    ('minecraft:feather', 1, 2, 4), ('minecraft:gold_nugget', 2, 5, 5), ('minecraft:amethyst_shard', 1, 2, 4), ('minecraft:glow_ink_sac', 1, 1, 2), ('hotel_sign', 1, 1, 3), ('minecraft:clock', 1, 1, 1)] + [(p, 1, 1, 1) for p in PLANS])
_stash('suitcase', (1, 3), [('hotel_tip', 1, 3, 24), ('hotel_digit', 1, 3, 8), ('dream', 2, 4, 9), ('minecraft:leather', 1, 3, 7), ('minecraft:white_wool', 1, 3, 5), ('minecraft:string', 1, 4, 5), ('hotel_slippers', 1, 1, 4),
    ('hotel_robe', 1, 1, 3), ('dream_pollen', 1, 3, 6), ('minecraft:book', 1, 2, 5), ('minecraft:iron_ingot', 1, 4, 4), ('minecraft:gold_ingot', 1, 2, 3), ('minecraft:emerald', 1, 2, 3), ('minecraft:compass', 1, 1, 2),
    ('minecraft:music_disc_wait', 1, 1, 1), ('hotel_cocoa', 1, 1, 5)] + [(p, 1, 1, 2) for p in PLANS])
_stash('wardrobe', (1, 2), [('hotel_tip', 1, 2, 22), ('hotel_robe', 1, 1, 12), ('hotel_slippers', 1, 1, 12), ('minecraft:white_wool', 1, 3, 8), ('minecraft:string', 1, 3, 8), ('minecraft:leather', 1, 2, 6), ('hotel_sign', 1, 1, 5),
    ('dream', 1, 3, 8), ('minecraft:feather', 1, 3, 5), ('hotel_plan_furniture', 1, 1, 2), ('hotel_plan_walls', 1, 1, 2)])
_stash('oversleeper', (2, 3), [('hotel_tip', 1, 3, 14), ('dream', 2, 5, 14), ('minecraft:string', 1, 4, 8), ('minecraft:feather', 2, 5, 8), ('minecraft:iron_nugget', 3, 8, 6), ('hotel_slippers', 1, 1, 4), ('minecraft:clock', 1, 1, 3), ('hotel_digit', 1, 2, 5),
    ('minecraft:amethyst_shard', 1, 3, 5)])
_stash('neighbour', (1, 1), [('hotel_tip', 2, 4, 20), ('dream', 3, 6, 14), ('hotel_digit', 2, 4, 10), ('minecraft:amethyst_shard', 2, 4, 8), ('minecraft:golden_apple', 1, 1, 4), ('minecraft:emerald', 1, 3, 8), ('hotel_cocoa', 1, 1, 8),
    ('minecraft:book', 1, 3, 4), ('minecraft:ender_pearl', 1, 2, 6), ('hotel_plan_lift', 1, 1, 4)])
def _find(name, pools):
    w(f'{D}/{M}/loot_tables/hotel/{name}.json', {'type': 'minecraft:chest', 'pools': [pool([item(f'{M}:{i}')], conditions=[{'condition': 'minecraft:random_chance', 'chance': FINDS[k] / 100.0}]) for i, k in pools]})
# (a table of its own for every floor and every kind of hiding place, asked beside the common one: Stash.fill)
for _floor in (11, 21, 31, 41, 51, 61, 71, 81, 91):
    for _kind in ('drawer', 'suitcase', 'wardrobe'):
        _p = []
        if _kind != 'drawer' and _floor in (11, 21, 31):
            _p.append(('hotel_through_door', 'through'))
        if _kind == 'wardrobe' and _floor == 21:
            _p.append(('hotel_livery_cap', 'cap'))
        if _kind == 'wardrobe' and _floor == 41:
            _p.append(('hotel_livery_coat', 'coat'))
        if _floor > 11:
            _p.append(('hotel_plan_lift', 'lift'))
        if _kind != 'drawer' and _floor == 51:
            _p.append(('hotel_watering_can', 'can'))
        if _kind == 'wardrobe' and _floor == 61:
            _p.append(('hotel_livery_trousers', 'trousers'))
        if _kind == 'wardrobe' and _floor == 81:
            _p.append(('hotel_livery_shoes', 'shoes'))
        if _kind != 'drawer' and _floor in (61, 71):
            _p.append(('hotel_luggage_cart', 'cart'))
        if _floor in (71, 81):
            _p.append(('hotel_strange_key', 'strange'))
        if _p:
            _find(f'{_kind}_{_floor}', _p)
_stash('tip', (1, 1), [('hotel_tip', 1, 2, 3), ('dream', 1, 2, 2), ('hotel_tea', 1, 1, 1)])

# ---------------------------------------------------------------- recipes: the drawing lies in the middle of the grid and stays there
PLANK = {'mahogany': 'minecraft:mangrove_planks', 'walnut': 'minecraft:spruce_planks', 'cream': 'minecraft:birch_planks', 'navy': 'minecraft:warped_planks'}
def _plan(kind):
    return f'{M}:hotel_plan_{kind}'
G, GI, BL = 'minecraft:gold_nugget', 'minecraft:gold_ingot', 'minecraft:glowstone_dust'
for x in WOODS:
    P = PLANK[x]
    shaped(f'hotel_door_{x}', ['PPG', 'PPD', 'PP '], {'P': P, 'G': G, 'D': _plan('doors')}, f'hotel_door_{x}', 3)
    shaped(f'hotel_panel_{x}', ['PPP', 'PDP', 'PPP'], {'P': P, 'D': _plan('walls')}, f'hotel_panel_{x}', 8)
    shaped(f'hotel_skirting_{x}', ['D', 'P'], {'P': P, 'D': _plan('walls')}, f'hotel_skirting_{x}', 6)
    shaped(f'hotel_cornice_{x}', ['P', 'D'], {'P': P, 'D': _plan('walls')}, f'hotel_cornice_{x}', 6)
    shaped(f'hotel_counter_{x}', ['PPP', 'PDP', 'PGP'], {'P': P, 'G': G, 'D': _plan('service')}, f'hotel_counter_{x}', 4)
MARK = {'damask': 'minecraft:gold_nugget', 'stripe': 'minecraft:string', 'sprig': '#minecraft:small_flowers', 'lozenge': 'minecraft:flint', 'fan': 'minecraft:feather', 'moth': f'{M}:dream_pollen'}
for p in PATTERNS:
    for c in DYES:
        shaped(f'hotel_wallpaper_{p}_{c}', ['PCP', 'PDP', 'PMP'], {'P': '#minecraft:planks', 'C': f'minecraft:{c}_dye', 'D': _plan('walls'), 'M': MARK[p]}, f'hotel_wallpaper_{p}_{c}', 12)
for c in DYES:
    shaped(f'hotel_runner_{c}', ['CCC', 'GDG'], {'C': f'minecraft:{c}_carpet', 'G': G, 'D': _plan('walls')}, f'hotel_runner_{c}', 6)
shaped('hotel_parquet_light', ['ABA', 'BDB', 'ABA'], {'A': 'minecraft:birch_planks', 'B': 'minecraft:spruce_planks', 'D': _plan('walls')}, 'hotel_parquet_light', 8)
shaped('hotel_parquet_dark', ['ABA', 'BDB', 'ABA'], {'A': 'minecraft:spruce_planks', 'B': 'minecraft:dark_oak_planks', 'D': _plan('walls')}, 'hotel_parquet_dark', 8)
shaped('hotel_parquet_star', ['ABA', 'BDB', 'ABA'], {'A': 'minecraft:dark_oak_planks', 'B': 'minecraft:birch_planks', 'D': _plan('walls')}, 'hotel_parquet_star', 8)
shaped('hotel_tiles', ['ABA', 'BDB', 'ABA'], {'A': 'minecraft:calcite', 'B': 'minecraft:polished_blackstone', 'D': _plan('walls')}, 'hotel_tiles', 8)
shaped('hotel_tiles_green', ['ABA', 'BDB', 'ABA'], {'A': 'minecraft:calcite', 'B': 'minecraft:prismarine', 'D': _plan('walls')}, 'hotel_tiles_green', 8)
shaped('hotel_plaster', ['CCC', 'CDC', 'CCC'], {'C': 'minecraft:calcite', 'D': _plan('walls')}, 'hotel_plaster', 8)
shaped('hotel_ceiling', ['CGC', 'GDG', 'CGC'], {'C': 'minecraft:calcite', 'G': G, 'D': _plan('walls')}, 'hotel_ceiling', 8)
shaped('hotel_column', ['C', 'D', 'C'], {'C': 'minecraft:calcite', 'D': _plan('walls')}, 'hotel_column', 4)
shaped('hotel_velvet', ['WWW', 'WDW', 'WWW'], {'W': 'minecraft:red_wool', 'D': _plan('walls')}, 'hotel_velvet', 8)
shaped('hotel_rain_pane', ['GGG', 'LDL', 'GGG'], {'G': 'minecraft:glass', 'L': 'minecraft:lapis_lazuli', 'D': _plan('walls')}, 'hotel_rain_pane', 16)
shaped('hotel_mantel', ['CCC', ' D '], {'C': 'minecraft:calcite', 'D': _plan('walls')}, 'hotel_mantel', 3)
shaped('hotel_plate', ['GDG', ' G '], {'G': G, 'D': _plan('doors')}, 'hotel_plate', 4)
shapeless('hotel_digit', [GI, 'minecraft:copper_ingot', _plan('doors')], 'hotel_digit', 16)
shapeless('hotel_sign', ['minecraft:paper', 'minecraft:paper', 'minecraft:string', _plan('doors')], 'hotel_sign', 2)
shaped('hotel_door_lamp', ['GDG', ' B '], {'G': G, 'B': 'minecraft:redstone_lamp', 'D': _plan('lights')}, 'hotel_door_lamp', 2)
shaped('hotel_sconce', ['WDW', 'GBG'], {'W': 'minecraft:white_wool', 'G': G, 'B': BL, 'D': _plan('lights')}, 'hotel_sconce', 2)
shaped('hotel_table_lamp', ['W', 'B', 'D'], {'W': 'minecraft:white_wool', 'B': BL, 'D': _plan('lights')}, 'hotel_table_lamp', 2)
shaped('hotel_chandelier', ['CDC', 'GIG'], {'C': '#minecraft:candles', 'G': BL, 'I': GI, 'D': _plan('lights')}, 'hotel_chandelier', 2)
shaped('hotel_hearth', [' D ', 'BCB'], {'B': 'minecraft:iron_bars', 'C': 'minecraft:campfire', 'D': _plan('lights')}, 'hotel_hearth')
shaped('hotel_armchair', ['WD ', 'WWW', 'P P'], {'W': '#minecraft:wool', 'P': '#minecraft:planks', 'D': _plan('furniture')}, 'hotel_armchair', 2)
shaped('hotel_banquette', ['WWW', 'PDP'], {'W': '#minecraft:wool', 'P': '#minecraft:planks', 'D': _plan('furniture')}, 'hotel_banquette', 3)
shaped('hotel_bed', ['WWW', 'PDP'], {'W': '#minecraft:wool', 'P': 'minecraft:mangrove_slab', 'D': _plan('furniture')}, 'hotel_bed')
shaped('hotel_nightstand', ['PDP', 'PGP'], {'P': '#minecraft:planks', 'G': G, 'D': _plan('furniture')}, 'hotel_nightstand')
shaped('hotel_dresser', ['PDP', 'PGP', 'PGP'], {'P': '#minecraft:planks', 'G': G, 'D': _plan('furniture')}, 'hotel_dresser')
shaped('hotel_wardrobe', ['PPP', 'PDP', 'PCP'], {'P': '#minecraft:planks', 'C': 'minecraft:chest', 'D': _plan('furniture')}, 'hotel_wardrobe')
shaped('hotel_table', ['PPP', ' D ', ' P '], {'P': '#minecraft:planks', 'D': _plan('furniture')}, 'hotel_table', 2)
shaped('hotel_tea_set', ['BDB', ' C '], {'B': 'minecraft:bowl', 'C': 'minecraft:cauldron', 'D': _plan('furniture')}, 'hotel_tea_set')
for size, n in (('small', 2), ('medium', 4), ('large', 6)):
    pat = {2: ['LDL'], 4: ['LDL', 'LGL'], 6: ['LLL', 'LDL', 'LGL']}[n]
    key = {'L': 'minecraft:leather', 'D': _plan('furniture')}
    if n > 2:
        key['G'] = G
    shaped(f'hotel_suitcase_{size}', pat, key, f'hotel_suitcase_{size}')
shaped('hotel_curtain', ['GDG', 'WWW', 'WWW'], {'W': '#minecraft:wool', 'G': G, 'D': _plan('furniture')}, 'hotel_curtain', 8)
shaped('hotel_portiere', ['GDG', 'WWW', 'WWW'], {'W': '#minecraft:wool', 'G': GI, 'D': _plan('furniture')}, 'hotel_portiere', 2)
shaped('hotel_radiator', ['III', 'IDI'], {'I': 'minecraft:iron_ingot', 'D': _plan('furniture')}, 'hotel_radiator', 2)
shaped('hotel_mirror', ['GPG', 'GDG'], {'G': G, 'P': 'minecraft:glass_pane', 'D': _plan('furniture')}, 'hotel_mirror')
shapeless('hotel_picture', ['minecraft:painting', G, _plan('furniture')], 'hotel_picture', 2)
shaped('hotel_plant', ['F', 'D', 'T'], {'F': '#minecraft:leaves', 'T': 'minecraft:flower_pot', 'D': _plan('furniture')}, 'hotel_plant')
shaped('hotel_coat_rack', ['SDS', ' S ', ' P '], {'S': 'minecraft:stick', 'P': '#minecraft:wooden_slabs', 'D': _plan('furniture')}, 'hotel_coat_rack')
shaped('hotel_umbrella_stand', ['GDG', 'GGG'], {'G': 'minecraft:copper_ingot', 'D': _plan('furniture')}, 'hotel_umbrella_stand')
shaped('hotel_bath', ['CDC', 'CCC'], {'C': 'minecraft:quartz_block', 'D': _plan('furniture')}, 'hotel_bath')
shaped('hotel_basin', ['CDC', ' C '], {'C': 'minecraft:quartz_block', 'D': _plan('furniture')}, 'hotel_basin')
shaped('hotel_piano', ['PPP', 'PNP', 'QDQ'], {'P': '#minecraft:planks', 'N': 'minecraft:note_block', 'Q': 'minecraft:quartz', 'D': _plan('furniture')}, 'hotel_piano')
shaped('hotel_bell', [' G ', 'GDG', 'III'], {'G': G, 'I': GI, 'D': _plan('service')}, 'hotel_bell')
shaped('hotel_key_rack', ['PPP', 'HDH', 'PPP'], {'P': '#minecraft:planks', 'H': 'minecraft:tripwire_hook', 'D': _plan('service')}, 'hotel_key_rack')
shapeless('hotel_guest_book', ['minecraft:writable_book', '#minecraft:wooden_slabs', _plan('service')], 'hotel_guest_book')
shapeless('hotel_booklets', ['minecraft:paper', 'minecraft:paper', 'minecraft:paper', 'minecraft:red_dye', _plan('service')], 'hotel_booklets')
shaped('hotel_vending', ['III', 'GDR', 'IHI'], {'I': 'minecraft:iron_ingot', 'G': 'minecraft:glass', 'R': 'minecraft:redstone', 'H': 'minecraft:hopper', 'D': _plan('service')}, 'hotel_vending')
shaped('hotel_radio', ['PDP', 'PJP'], {'P': '#minecraft:planks', 'J': 'minecraft:amethyst_shard', 'D': _plan('service')}, 'hotel_radio')
shapeless('hotel_clock', ['minecraft:clock', G, G, _plan('service')], 'hotel_clock')

# ---- and what is of the floors above the twentieth
shaped('hotel_sheet', ['SDS', 'WWW', 'WWW'], {'S': 'minecraft:string', 'W': '#minecraft:wool', 'D': _plan('furniture')}, 'hotel_sheet', 8)
shaped('hotel_linen', ['WWW', 'WDW', 'WWW'], {'W': '#minecraft:wool', 'D': _plan('furniture')}, 'hotel_linen', 8)
shaped('hotel_garden_glass', ['GBG', 'BDB', 'GBG'], {'G': 'minecraft:glass', 'B': 'minecraft:iron_bars', 'D': _plan('walls')}, 'hotel_garden_glass', 8)
shaped('hotel_ivy', ['V', 'D', 'V'], {'V': 'minecraft:vine', 'D': _plan('walls')}, 'hotel_ivy', 4)
shaped('hotel_gilt', ['GGG', 'PDP', 'GGG'], {'G': G, 'P': '#minecraft:planks', 'D': _plan('walls')}, 'hotel_gilt', 4)
shaped('hotel_through_door', ['PEG', 'ADA', 'PEG'], {'P': 'minecraft:warped_planks', 'E': 'minecraft:ender_pearl', 'A': 'minecraft:amethyst_shard', 'G': G, 'D': _plan('doors')}, 'hotel_through_door', 2)
shaped('hotel_phone', ['CDC', 'RNR'], {'C': 'minecraft:copper_ingot', 'R': 'minecraft:redstone', 'N': 'minecraft:note_block', 'D': _plan('service')}, 'hotel_phone', 2)
shaped('hotel_watering_can', ['C  ', 'CDC', ' C '], {'C': 'minecraft:copper_ingot', 'D': _plan('service')}, 'hotel_watering_can')
shaped('hotel_lift_door', ['CIC', 'CDC', 'CIC'], {'C': 'minecraft:copper_ingot', 'I': 'minecraft:iron_ingot', 'D': _plan('lift')}, 'hotel_lift_door', 2)
shaped('hotel_lift_panel', ['GBG', 'EDE', 'GRG'], {'G': G, 'B': 'minecraft:stone_button', 'E': 'minecraft:ender_pearl', 'R': 'minecraft:redstone', 'D': _plan('lift')}, 'hotel_lift_panel', 2)
shaped('hotel_lift_dial', ['GCG', ' D '], {'G': G, 'C': 'minecraft:compass', 'D': _plan('lift')}, 'hotel_lift_dial', 2)

# ---- and above the sixtieth
for _c, _dye in (('tan', 'brown'), ('oxblood', 'red'), ('green', 'green'), ('navy', 'blue'), ('black', 'black')):
    shaped(f'hotel_leather_{_c}', ['PLP', 'LDL', 'PCP'], {'P': '#minecraft:planks', 'L': 'minecraft:leather', 'C': f'minecraft:{_dye}_dye', 'D': _plan('walls')}, f'hotel_leather_{_c}', 8)
shaped('hotel_lining', ['WWW', 'WDW', 'WWW'], {'W': 'minecraft:purple_wool', 'D': _plan('walls')}, 'hotel_lining', 8)
shaped('hotel_luggage', ['S', 'M', 'L'], {'S': f'{M}:hotel_suitcase_small', 'M': f'{M}:hotel_suitcase_medium', 'L': f'{M}:hotel_suitcase_large'}, 'hotel_luggage')
shaped('hotel_coats', ['SSS', 'WLW', 'WDW'], {'S': 'minecraft:stick', 'W': '#minecraft:wool', 'L': 'minecraft:leather', 'D': _plan('furniture')}, 'hotel_coats', 2)
shaped('hotel_latch', ['GIG', ' D '], {'G': G, 'I': 'minecraft:iron_ingot', 'D': _plan('furniture')}, 'hotel_latch', 2)
shaped('hotel_shelf', ['PPP', 'SDS'], {'P': '#minecraft:wooden_slabs', 'S': 'minecraft:stick', 'D': _plan('furniture')}, 'hotel_shelf', 3)
shaped('hotel_cord', ['S', 'W', 'D'], {'S': 'minecraft:string', 'W': 'minecraft:red_wool', 'D': _plan('service')}, 'hotel_cord', 2)
shaped('hotel_wire', ['CCC', ' D '], {'C': 'minecraft:copper_ingot', 'D': _plan('service')}, 'hotel_wire', 12)
shaped('hotel_quilted', ['WSW', 'SDS', 'WSW'], {'W': '#minecraft:wool', 'S': 'minecraft:string', 'D': _plan('furniture')}, 'hotel_quilted', 4)
shaped('hotel_brass', ['CGC', 'GDG', 'CGC'], {'C': 'minecraft:copper_ingot', 'G': G, 'D': _plan('walls')}, 'hotel_brass', 4)
shaped('hotel_grand_clock', ['PCP', 'PDP', 'PGP'], {'P': 'minecraft:mangrove_planks', 'C': 'minecraft:clock', 'G': GI, 'D': _plan('service')}, 'hotel_grand_clock')
shaped('hotel_boards', ['PNP', ' D ', 'PNP'], {'P': '#minecraft:planks', 'N': 'minecraft:iron_nugget', 'D': _plan('walls')}, 'hotel_boards', 4)
shapeless('hotel_rubble', [f'{M}:hotel_plaster', 'minecraft:gravel', _plan('walls')], 'hotel_rubble', 4)
shaped('hotel_marble', ['QCQ', 'CDC', 'QCQ'], {'Q': 'minecraft:quartz', 'C': 'minecraft:calcite', 'D': _plan('walls')}, 'hotel_marble', 8)
shaped('hotel_marble_dark', ['ACA', 'CDC', 'ACA'], {'A': 'minecraft:amethyst_shard', 'C': 'minecraft:calcite', 'D': _plan('walls')}, 'hotel_marble_dark', 8)
shaped('hotel_marble_column', ['M', 'D', 'M'], {'M': f'{M}:hotel_marble', 'D': _plan('walls')}, 'hotel_marble_column', 2)
shaped('hotel_balustrade', ['MMM', 'MDM'], {'M': f'{M}:hotel_marble', 'D': _plan('walls')}, 'hotel_balustrade', 6)
shaped('hotel_crystal', ['PAP', ' D '], {'P': 'minecraft:glass_pane', 'A': 'minecraft:amethyst_shard', 'D': _plan('lights')}, 'hotel_crystal', 4)

# ---------------------------------------------------------------- what flies and shines
for _n, _k in (('step', 1), ('past_step', 1), ('brass', 3), ('guest', 2)):
    w(f'{A}/particles/hotel_{_n}.json', {'textures': [f'{M}:hotel_{_n}_{i}' for i in range(_k)]})

# ---------------------------------------------------------------- sounds: event -> its family in tools/sound/hotel.py (all of its takes are used), and whether it is streamed
for _e, _f in {
        'block.hotel_door.open': 'door_open', 'block.hotel_door.close': 'door_close', 'block.hotel_door.locked': 'door_locked', 'block.hotel_door.key': 'door_key', 'block.hotel_door.knock': 'knock', 'block.hotel_door.knocks': 'knocks',
        'block.hotel_curtain.rustle': 'curtain', 'block.hotel_wallpaper.tear': 'paper_tear', 'block.hotel_lamp.click': 'lamp_click', 'block.hotel_lamp.blink': 'lamp_blink', 'block.hotel_drawer.open': 'drawer_open', 'block.hotel_drawer.close': 'drawer_close',
        'block.hotel_suitcase.open': 'suitcase_open', 'block.hotel_suitcase.close': 'suitcase_close', 'block.hotel_wardrobe.creak': 'wardrobe', 'block.hotel_radiator.knock': 'radiator', 'block.hotel_bell.ring': 'bell', 'block.hotel_piano.note': 'piano_note',
        'block.hotel_radio.whisper': 'radio', 'block.hotel_phone.ring': 'phone_ring', 'block.hotel_phone.voice': 'phone_voice', 'block.hotel_vending.serve': 'vending', 'block.hotel_key_rack.jingle': 'keys', 'block.hotel_clock.strike': 'clock_strike',
        'block.hotel_clock.tick': 'clock_tick', 'block.hotel_lift.ding': 'lift_ding', 'block.hotel_lift.move': 'lift_move', 'block.hotel_lift.doors': 'lift_doors', 'item.hotel_tip.clink': 'tips', 'item.hotel_found': 'found', 'item.hotel_sign.hang': 'sign',
        'item.hotel_lighter.flick': 'lighter', 'item.hotel_hairpin.pick': 'hairpin', 'item.hotel_umbrella.open': 'umbrella',
        'ambient.hotel.rain': 'rain', 'ambient.hotel.steps_above': 'steps_above', 'ambient.hotel.whisper': 'whisper', 'ambient.hotel.creak': 'creak', 'ambient.hotel.shiver': 'shiver', 'ambient.hotel.heart': 'heart', 'ambient.hotel.unfolds': 'unfolds',
        'ambient.hotel.right': 'right', 'ambient.hotel.wrong': 'wrong', 'ambient.hotel.whale': 'whale', 'ambient.hotel.far': 'far', 'ambient.hotel.far_dread': 'far_dread',
        'music.hotel.waltz_long': 'waltz_long', 'music.hotel.waltz_short': 'waltz_short', 'music.hotel.waltz_false': 'waltz_false',
        **{f'hotel.behind.{_b}': f'behind_{_b}' for _b in ('water', 'snore', 'music', 'fire', 'wind', 'steps', 'phone', 'clock', 'lift')},
        'entity.hotel_porter.speak': 'porter_speak', 'entity.hotel_porter.angry': 'porter_angry', 'entity.hotel_porter.hurt': 'porter_hurt', 'entity.hotel_bellhop.step': 'bellhop_step', 'entity.hotel_bellhop.locks': 'bellhop_locks',
        'entity.hotel_bellhop.grab': 'bellhop_grab', 'entity.hotel_bellhop.pleased': 'bellhop_pleased', 'entity.hotel_bellhop.hurt': 'bellhop_hurt', 'entity.hotel_cart.squeak': 'cart_squeak', 'entity.hotel_cart.roll': 'cart_roll',
        'entity.hotel_cart.take': 'cart_take', 'entity.hotel_paperer.ripple': 'paperer_ripple', 'entity.hotel_paperer.grab': 'paperer_grab', 'entity.hotel_paperer.let_go': 'paperer_let_go', 'entity.hotel_liftman.speak': 'liftman_speak',
        'entity.hotel_cat.purr': 'cat_purr', 'entity.hotel_cat.mew': 'cat_mew', 'entity.hotel_cat.hiss': 'cat_hiss', 'entity.hotel_dancer.swish': 'dancers_swish', 'entity.hotel_dancer.turn': 'dancers_turn',
        'entity.hotel_sleeper.snore': 'sleeper_snore', 'entity.hotel_sleeper.stir': 'sleeper_stir'}.items():
    SOUNDS[_e] = (['hotel_' + _f], False)
# (of the floors above the twentieth: made by tools/sound/hotel2.py)
for _e, _f in {
        'block.hotel_sheet.part': 'sheet_part', 'block.hotel_through_door.pass': 'through_pass', 'block.hotel_clock.wind': 'clock_wind', 'item.hotel_watering_can.pour': 'watering', 'block.hotel_bud.grow': 'bud_grow', 'block.hotel_bud.fall': 'bud_fall',
        **{f'block.hotel_phone.{_b}': f'phone_{_b}' for _b in ('pick', 'dial', 'tone', 'engaged', 'dead')},
        **{f'ambient.hotel.{_b}': _b for _b in ('rain_runs', 'rain_stops', 'paint', 'into_picture', 'walls_in', 'walls_out', 'turns_over', 'mirror', 'sits_down', 'blinks')},
        **{f'ambient.hotel.giant.{_b}': f'giant_{_b}' for _b in ('snore', 'stir', 'wake')}, **{f'hotel.behind.{_b}': f'behind_{_b}' for _b in ('linen', 'drips', 'breath', 'garden', 'giant')},
        **{f'entity.hotel_matron.{_b}': f'matron_{_b}' for _b in ('keys_far', 'keys', 'step', 'hum', 'find', 'tuck')}, **{f'entity.hotel_neighbour.{_b}': f'neighbour_{_b}' for _b in ('knock', 'press', 'break', 'reach', 'pleased')},
        **{f'entity.hotel_oversleeper.{_b}': f'oversleeper_{_b}' for _b in ('snore', 'wake', 'step', 'mutter', 'touch', 'yawn', 'hurt', 'death')}}.items():
    SOUNDS[_e] = (['hotel_' + _f], False)
# (and of those above the sixtieth: tools/sound/hotel3.py)
for _e, _f in {
        **{f'entity.hotel_echo.{_b}': f'echo_{_b}' for _b in ('step', 'come', 'return', 'strike')}, 'block.hotel_coats.rustle': 'coats', 'block.hotel_cord.pull': 'cord', 'ambient.hotel.calls': 'calls',
        **{f'entity.hotel_manager.{_b}': f'manager_{_b}' for _b in ('wake', 'step', 'sweep', 'raise', 'stamp', 'ring', 'wind', 'turn_back', 'knock', 'open', 'shut', 'hurt', 'strike', 'count', 'stop', 'bill', 'bill_cut')},
        **{f'ambient.hotel.hall.{_b}': f'hall_{_b}' for _b in ('sway', 'turn', 'flicker', 'pipes', 'fill', 'glass', 'crack', 'fall', 'return', 'applause')}}.items():
    SOUNDS[_e] = (['hotel_' + _f], False)
SOUNDS['music.hotel.lobby'] = (['mus_hotel_lobby'], True)
# (the airs of its rooms and what is played in them: nothing is written under these)
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sound import events as _events
for _a in ('lobby', 'corridor', 'room', 'dread', 'cosy', 'void', 'tiles', 'linen', 'flood', 'upside', 'garden', 'night', 'luggage', 'yesterday', 'home', 'hall'):
    _events.NEW['ambient.hotel.air.' + _a] = ('air_hotel_' + _a, None, None)
for _a in ('runner', 'thirteen', 'wall', 'tea', 'cat', 'yesterday', 'home', 'waltz_hall'):
    _events.NEW['music.hotel.' + _a] = ('mus_hotel_' + _a, None, None)
for _a in ('reception', 'reckoning', 'checkout'):
    _events.NEW['music.hotel.manager.' + _a] = ('mus_hotel_manager_' + _a, None, None)

# ---------------------------------------------------------------- how it all looks: blocks, and things in the hand
exec(open(os.path.join(_HOTEL_TOOLS, 'hotel_models.py'), encoding='utf-8').read())
exec(open(os.path.join(_HOTEL_TOOLS, 'hotel_models2.py'), encoding='utf-8').read())                 # (the floors from the twenty-first number on)
exec(open(os.path.join(_HOTEL_TOOLS, 'hotel_models3.py'), encoding='utf-8').read())                 # (the floors from the sixty-first number on)
exec(open(os.path.join(_HOTEL_TOOLS, 'hotel_shown.py'), encoding='utf-8').read())
