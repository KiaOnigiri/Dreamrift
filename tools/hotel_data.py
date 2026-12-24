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
    'effects': {'sky_color': 0x0A0B18, 'fog_color': 0x0B0A14, 'water_color': 0x4B6B8F, 'water_fog_color': 0x141C2E, 'ambient_sound': f'{M}:ambient.hotel.hum',
                'music': {'sound': f'{M}:music.hotel.corridor', 'min_delay': 3000, 'max_delay': 9000, 'replace_current_music': True}}, 'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': []})

# ---------------------------------------------------------------- names used over and over
WOODS = ['mahogany', 'walnut', 'cream', 'navy']
PATTERNS = ['damask', 'stripe', 'sprig', 'lozenge', 'fan', 'moth']
DYES = ['white', 'orange', 'magenta', 'light_blue', 'yellow', 'lime', 'pink', 'gray', 'light_gray', 'cyan', 'purple', 'blue', 'brown', 'green', 'red', 'black']
DOORS = [f'hotel_door_{x}' for x in WOODS]
PAPERS = [f'hotel_wallpaper_{p}_{c}' for p in PATTERNS for c in DYES]
RUNNERS = [f'hotel_runner_{c}' for c in DYES]
COLOURED = ['hotel_armchair', 'hotel_banquette', 'hotel_bed', 'hotel_curtain', 'hotel_portiere', 'hotel_table_lamp']
TALL = ['hotel_wardrobe', 'hotel_plant', 'hotel_coat_rack', 'hotel_vending']
WIDE = ['hotel_bath', 'hotel_piano']
WOODEN = [f'hotel_{k}_{x}' for k in ('panel', 'skirting', 'cornice', 'counter') for x in WOODS] + ['hotel_parquet_light', 'hotel_parquet_dark', 'hotel_parquet_star', 'hotel_nightstand', 'hotel_dresser',
    'hotel_wardrobe', 'hotel_table', 'hotel_coat_rack', 'hotel_piano', 'hotel_key_rack', 'hotel_radio', 'hotel_bed']
STONE = ['hotel_tiles', 'hotel_tiles_green', 'hotel_plaster', 'hotel_ceiling', 'hotel_column', 'hotel_mantel', 'hotel_basin', 'hotel_bath', 'hotel_radiator', 'hotel_hearth', 'hotel_vending']
SMALL = ['hotel_plate', 'hotel_door_lamp', 'hotel_sconce', 'hotel_chandelier', 'hotel_bell', 'hotel_mirror', 'hotel_picture', 'hotel_clock', 'hotel_umbrella_stand', 'hotel_tea_set', 'hotel_guest_book', 'hotel_booklets',
         'hotel_suitcase_small', 'hotel_suitcase_medium', 'hotel_suitcase_large', 'hotel_velvet', 'hotel_rain_pane']
HELD = DOORS + PAPERS + RUNNERS + COLOURED + TALL + WIDE + WOODEN + STONE + SMALL
HELD = list(dict.fromkeys(HELD))

def tag_add(kind, ns, name, values):
    p = f'{D}/{ns}/tags/{kind}/{name}.json'
    have = json.load(open(p, encoding='utf-8'))['values'] if os.path.exists(p) else []
    tag(kind, ns, name, have + [v for v in values if v not in have])
def _m(*names):
    return [n if ':' in n or n.startswith('#') else f'{M}:{n}' for n in names]

# ---------------------------------------------------------------- tags
tag_add('items', M, 'crosses_layers', _m('hotel_bell', 'hotel_sign', 'hotel_robe', 'hotel_slippers', 'hotel_booklet', 'hotel_guest_card', 'hotel_umbrella', 'hotel_lighter', 'hotel_hairpin'))
tag('items', M, 'hotel_stays', _m('hotel_tip', 'hotel_key'))
tag('items', M, 'hotel_denied', ['#minecraft:boats', 'minecraft:bucket', 'minecraft:water_bucket', 'minecraft:lava_bucket', 'minecraft:powder_snow_bucket', 'minecraft:elytra', 'minecraft:firework_rocket', 'minecraft:end_crystal'])
for _k in ('blocks', 'items'):
    tag_add(_k, 'minecraft', 'wooden_doors', _m(*DOORS))
    tag_add(_k, 'minecraft', 'beds', _m('hotel_bed'))
tag_add('blocks', 'minecraft', 'mineable/axe', _m(*DOORS, *PAPERS, *WOODEN, 'hotel_suitcase_small', 'hotel_suitcase_medium', 'hotel_suitcase_large', 'hotel_armchair', 'hotel_banquette'))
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
        fn = [_state_copy(b, 'color') | {'conditions': [{'condition': 'minecraft:inverted', 'term': _when(b, color='white' if b == 'hotel_table_lamp' else 'red')}]}]
    if b in DOORS:
        fn = [{'function': 'minecraft:copy_nbt', 'source': 'block_entity', 'ops': [{'source': 'Number', 'target': 'BlockEntityTag.Number', 'op': 'replace'}]}]
    if b in DOORS + TALL + ['hotel_portiere']:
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

# ---------------------------------------------------------------- sounds: event -> files, whether it is streamed
def _s(event, *files, stream=False):
    SOUNDS[event] = ([f'hotel/{f}' for f in files], stream)
for e, f in (('block.hotel_door.open', ('door_open1', 'door_open2')), ('block.hotel_door.close', ('door_close1', 'door_close2')), ('block.hotel_door.locked', ('door_locked1', 'door_locked2')), ('block.hotel_door.key', ('key_turns',)),
             ('block.hotel_door.knock', ('knock1', 'knock2')), ('block.hotel_curtain.rustle', ('curtain1', 'curtain2')), ('block.hotel_wallpaper.tear', ('tear1', 'tear2')), ('block.hotel_lamp.click', ('lamp_click',)),
             ('block.hotel_lamp.blink', ('lamp_blink1', 'lamp_blink2')), ('block.hotel_drawer.open', ('drawer_open',)), ('block.hotel_drawer.close', ('drawer_close',)), ('block.hotel_suitcase.open', ('suitcase_open',)),
             ('block.hotel_suitcase.close', ('suitcase_close',)), ('block.hotel_wardrobe.creak', ('wardrobe1', 'wardrobe2')), ('block.hotel_bell.ring', ('desk_bell',)), ('block.hotel_piano.note', ('piano_note',)),
             ('block.hotel_radio.whisper', ('radio1', 'radio2')), ('block.hotel_phone.ring', ('phone_ring',)), ('block.hotel_phone.voice', ('phone_voice',)), ('block.hotel_vending.serve', ('vending',)),
             ('block.hotel_key_rack.jingle', ('keys1', 'keys2')), ('block.hotel_clock.strike', ('clock_strike',)), ('block.hotel_clock.tick', ('clock_tick',)), ('block.hotel_lift.ding', ('lift_ding',)), ('block.hotel_lift.move', ('lift_move',)),
             ('block.hotel_lift.doors', ('lift_doors',)), ('item.hotel_tip.clink', ('tips1', 'tips2')), ('item.hotel_found', ('found',)), ('item.hotel_sign.hang', ('sign',)), ('item.hotel_lighter.flick', ('lighter',)),
             ('item.hotel_hairpin.pick', ('hairpin',)), ('item.hotel_umbrella.open', ('umbrella',)),
             ('ambient.hotel.hum', ('hum',)), ('ambient.hotel.rain', ('rain',)), ('ambient.hotel.steps_above', ('steps_above1', 'steps_above2', 'steps_above3')), ('ambient.hotel.whisper', ('whisper1', 'whisper2', 'whisper3')),
             ('ambient.hotel.creak', ('creak1', 'creak2', 'creak3')), ('ambient.hotel.shiver', ('shiver',)), ('ambient.hotel.heart', ('heart',)), ('ambient.hotel.unfolds', ('unfolds1', 'unfolds2')), ('ambient.hotel.right', ('right',)),
             ('ambient.hotel.wrong', ('wrong',)), ('ambient.hotel.whale', ('whale',)),
             ('music.hotel.waltz_long', ('waltz_long',)), ('music.hotel.waltz_short', ('waltz_short',)), ('music.hotel.waltz_false', ('waltz_false',)),
             ('hotel.behind.water', ('behind_water',)), ('hotel.behind.snore', ('behind_snore',)), ('hotel.behind.music', ('behind_music',)), ('hotel.behind.fire', ('behind_fire',)), ('hotel.behind.wind', ('behind_wind',)),
             ('hotel.behind.steps', ('behind_steps',)), ('hotel.behind.phone', ('behind_phone',)), ('hotel.behind.clock', ('behind_clock',)), ('hotel.behind.lift', ('behind_lift',)),
             ('entity.hotel_porter.speak', ('porter1', 'porter2', 'porter3')), ('entity.hotel_porter.angry', ('porter_angry',)), ('entity.hotel_porter.hurt', ('porter_hurt',)),
             ('entity.hotel_bellhop.step', ('bellhop_step1', 'bellhop_step2', 'bellhop_step3')), ('entity.hotel_bellhop.locks', ('bellhop_locks',)), ('entity.hotel_bellhop.grab', ('bellhop_grab',)), ('entity.hotel_bellhop.pleased', ('bellhop_pleased',)),
             ('entity.hotel_bellhop.hurt', ('bellhop_hurt',)), ('entity.hotel_cart.squeak', ('cart_squeak1', 'cart_squeak2')), ('entity.hotel_cart.roll', ('cart_roll1', 'cart_roll2')), ('entity.hotel_cart.take', ('cart_take',)),
             ('entity.hotel_paperer.ripple', ('paper_ripple1', 'paper_ripple2')), ('entity.hotel_paperer.grab', ('paper_grab',)), ('entity.hotel_paperer.let_go', ('paper_let_go',)), ('entity.hotel_liftman.speak', ('liftman1', 'liftman2')),
             ('entity.hotel_cat.purr', ('cat_purr',)), ('entity.hotel_cat.mew', ('cat_mew1', 'cat_mew2')), ('entity.hotel_cat.hiss', ('cat_hiss',)), ('entity.hotel_dancer.swish', ('dancers_swish',)), ('entity.hotel_dancer.turn', ('dancers_turn',)),
             ('entity.hotel_sleeper.snore', ('sleeper_snore1', 'sleeper_snore2')), ('entity.hotel_sleeper.stir', ('sleeper_stir',))):
    _s(e, *f)
_s('music.hotel.lobby', 'lobby_music', stream=True)
_s('music.hotel.corridor', 'corridor_music', stream=True)

# ---------------------------------------------------------------- how it all looks: blocks, and things in the hand
exec(open(os.path.join(_HOTEL_TOOLS, 'hotel_models.py'), encoding='utf-8').read())
exec(open(os.path.join(_HOTEL_TOOLS, 'hotel_shown.py'), encoding='utf-8').read())
