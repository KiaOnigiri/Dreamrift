# Deep sleep, the first stage: its dimension, what may be carried where, what lies in its chests, what can be made of what is found there, how its blocks and
# things look. Run from gen_data.py after data12.py; the words are in deep_lang.py, the pictures come from deep_tex.py and the sounds from deep_sounds.py.
P_ = f'{M}:deep_'

# ---------------------------------------------------------------- the place
w(f'{D}/{M}/dimension_type/deep.json', {
    'ultrawarm': False, 'natural': False, 'coordinate_scale': 1.0, 'has_skylight': False, 'has_ceiling': False, 'ambient_light': 0.1, 'fixed_time': 18000, 'monster_spawn_light_level': 0,
    'monster_spawn_block_light_limit': 0, 'piglin_safe': True, 'bed_works': False, 'respawn_anchor_works': False, 'has_raids': False, 'logical_height': 512, 'min_y': 0, 'height': 512,
    'infiniburn': '#minecraft:infiniburn_overworld', 'effects': f'{M}:deep'})
w(f'{D}/{M}/dimension/deep.json', {'type': f'{M}:deep', 'generator': {'type': f'{M}:deep', 'biome_source': {'type': 'minecraft:fixed', 'biome': f'{M}:deep'}}})
w(f'{D}/{M}/worldgen/biome/deep.json', {'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.0,
    'effects': {'sky_color': 0x0A1A2C, 'fog_color': 0x10303E, 'water_color': 0x3FA6AE, 'water_fog_color': 0x10303E, 'grass_color': 0x5FB7A6, 'foliage_color': 0x5FB7A6},
    'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': []})

# ---------------------------------------------------------------- tags
def also(kind, ns, name, values):
    """Adds to a tag what others have put in it already."""
    path = f'{D}/{ns}/tags/{kind}/{name}.json'
    have = json.load(open(path, encoding='utf-8'))['values'] if os.path.exists(path) else []
    tag(kind, ns, name, have + [v for v in values if v not in have])

_ids = lambda names: [P_ + n for n in names.split()]
tag('blocks', M, 'deep_gather', _ids('grass ribbon clam lost buoy'))
tag('blocks', M, 'deep_sets', _ids('buoy grass'))
tag('blocks', M, 'deep_grass_bed', _ids('silt pale_silt sod') + ['minecraft:mud', 'minecraft:clay', 'minecraft:sand', '#minecraft:dirt', f'{M}:garden_bed'])
tag('items', M, 'deep_found', _ids('pearl grass scrap brass letter toy umbrella her_umbrella tag chain ribbon silt pale_silt sod shellstone clam figurehead ship_bell tall_clock ship_wheel suit_helmet suit_jacket suit_trousers suit_boots'))
# what a sleeper has about them on both sides of sleep; what comes along only into the waking world
also('items', M, 'crosses_layers', _ids('camera photo album suit_helmet suit_jacket suit_trousers suit_boots whale_shell'))
also('items', M, 'passes_to_waking', _ids('frame photo_table brass umbrella letter toy silt pale_silt sod shellstone grass ribbon shellstone_bricks shellstone_brick_stairs shellstone_brick_slab '
    'shellstone_brick_wall pearl_tile brass_plating copper_plating porthole window glass pipe chain hatch lamp table_setting clam figurehead ship_bell tall_clock ship_wheel'))
also('blocks', 'minecraft', 'mineable/pickaxe', _ids('shellstone shellstone_bricks shellstone_brick_stairs shellstone_brick_slab shellstone_brick_wall pearl_tile brass_plating copper_plating porthole pipe chain hatch lamp '
    'buoy clam ship_bell'))
also('blocks', 'minecraft', 'mineable/axe', _ids('photo_table figurehead tall_clock ship_wheel'))
also('blocks', 'minecraft', 'mineable/shovel', _ids('silt pale_silt sod'))
also('blocks', 'minecraft', 'stairs', _ids('shellstone_brick_stairs')); also('items', 'minecraft', 'stairs', _ids('shellstone_brick_stairs'))
also('blocks', 'minecraft', 'slabs', _ids('shellstone_brick_slab')); also('items', 'minecraft', 'slabs', _ids('shellstone_brick_slab'))
also('blocks', 'minecraft', 'walls', _ids('shellstone_brick_wall')); also('items', 'minecraft', 'walls', _ids('shellstone_brick_wall'))
also('blocks', 'minecraft', 'doors', _ids('hatch')); also('items', 'minecraft', 'doors', _ids('hatch'))
also('blocks', 'minecraft', 'impermeable', _ids('glass porthole window'))
