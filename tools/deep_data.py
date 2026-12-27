# Deep sleep, the first stage: its dimension, what may be carried where, what lies in its chests, what can be made of what is found there, how its blocks and
# things look. Run from gen_data.py after data12.py; the words are in deep_lang.py, the pictures come from deep_tex.py and the sounds from sound/deep.py.
P_ = f'{M}:deep_'

# ---------------------------------------------------------------- the place
w(f'{D}/{M}/dimension_type/deep.json', {
    'ultrawarm': False, 'natural': False, 'coordinate_scale': 1.0, 'has_skylight': False, 'has_ceiling': False, 'ambient_light': 0.1, 'fixed_time': 18000, 'monster_spawn_light_level': 0,
    'monster_spawn_block_light_limit': 0, 'piglin_safe': True, 'bed_works': False, 'respawn_anchor_works': False, 'has_raids': False, 'logical_height': 992, 'min_y': -480, 'height': 992,
    'infiniburn': '#minecraft:infiniburn_overworld', 'effects': f'{M}:deep'})
w(f'{D}/{M}/dimension/deep.json', {'type': f'{M}:deep', 'generator': {'type': f'{M}:deep', 'biome_source': {'type': 'minecraft:fixed', 'biome': f'{M}:deep'}}})
w(f'{D}/{M}/worldgen/biome/deep.json', {'has_precipitation': False, 'temperature': 0.5, 'downfall': 0.0,
    'effects': {'sky_color': 0x0A1A2C, 'fog_color': 0x10303E, 'water_color': 0x3FA6AE, 'water_fog_color': 0x10303E, 'grass_color': 0x5FB7A6, 'foliage_color': 0x5FB7A6},
    'spawners': {}, 'spawn_costs': {}, 'carvers': {}, 'features': []})

# ---------------------------------------------------------------- tags
def also(kind, ns, name, values):
    """Adds to a tag what others have put in it already."""
    path = f'{D}/{ns}/tags/{kind}/{name}.json'
    have = [v for v in (json.load(open(path, encoding='utf-8'))['values'] if os.path.exists(path) else []) if not v.startswith(P_)]
    tag(kind, ns, name, have + values)

_ids = lambda names: [P_ + n for n in names.split()]
tag('blocks', M, 'deep_gather', _ids('grass ribbon clam lost buoy'))
tag('blocks', M, 'deep_digs', _ids('silt pale_silt sod shellstone'))
tag('blocks', M, 'deep_sets', _ids('buoy grass'))
tag('blocks', M, 'deep_grass_bed', _ids('silt pale_silt sod') + ['minecraft:mud', 'minecraft:clay', 'minecraft:sand', '#minecraft:dirt', f'{M}:garden_bed'])
tag('items', M, 'deep_found', _ids('pearl grass scrap brass letter toy umbrella her_umbrella tag chain ribbon silt pale_silt sod shellstone clam figurehead ship_bell tall_clock ship_wheel piano'))
# what a sleeper has about them on both sides of sleep; what comes along only into the waking world
also('items', M, 'crosses_layers', _ids('camera photo album suit_helmet suit_jacket suit_trousers suit_boots whale_shell'))
also('items', M, 'passes_to_waking', _ids('frame photo_table brass umbrella letter toy silt pale_silt sod shellstone grass ribbon shellstone_bricks shellstone_brick_stairs shellstone_brick_slab '
    'shellstone_brick_wall pearl_tile brass_plating copper_plating porthole window glass pipe chain hatch lamp table_setting clam figurehead ship_bell tall_clock ship_wheel piano'))
also('blocks', 'minecraft', 'mineable/pickaxe', _ids('shellstone shellstone_bricks shellstone_brick_stairs shellstone_brick_slab shellstone_brick_wall pearl_tile brass_plating copper_plating porthole pipe chain hatch lamp '
    'buoy clam ship_bell'))
also('blocks', 'minecraft', 'mineable/axe', _ids('photo_table figurehead tall_clock ship_wheel piano'))
also('blocks', 'minecraft', 'mineable/shovel', _ids('silt pale_silt sod'))
also('blocks', 'minecraft', 'stairs', _ids('shellstone_brick_stairs')); also('items', 'minecraft', 'stairs', _ids('shellstone_brick_stairs'))
also('blocks', 'minecraft', 'slabs', _ids('shellstone_brick_slab')); also('items', 'minecraft', 'slabs', _ids('shellstone_brick_slab'))
also('blocks', 'minecraft', 'walls', _ids('shellstone_brick_wall')); also('items', 'minecraft', 'walls', _ids('shellstone_brick_wall'))
also('blocks', 'minecraft', 'doors', _ids('hatch')); also('items', 'minecraft', 'doors', _ids('hatch'))
also('blocks', 'minecraft', 'impermeable', _ids('glass porthole window'))

# ---------------------------------------------------------------- what is left where a block has been, and what lies in chests
_mc = lambda n: 'minecraft:' + n
def _state(block, **props):
    return {'condition': 'minecraft:block_state_property', 'block': P_ + block, 'properties': {k: str(v) for k, v in props.items()}}
def _drops(name, *pools):
    w(f'{D}/{M}/loot_tables/blocks/deep_{name}.json', {'type': 'minecraft:block', 'pools': list(pools)})
_LIVES = [{'condition': 'minecraft:survives_explosion'}]
for _b in ('silt pale_silt sod shellstone ribbon clam shellstone_bricks shellstone_brick_stairs shellstone_brick_wall pearl_tile brass_plating copper_plating porthole window glass pipe chain lamp table_setting buoy photo_table '
           'frame figurehead ship_bell tall_clock ship_wheel piano').split():
    _drops(_b, pool([item(P_ + _b)], conditions=_LIVES))
_drops('hatch', pool([dict(item(P_ + 'hatch'), conditions=[_state('hatch', half='lower')])], conditions=_LIVES))
_drops('shellstone_brick_slab', pool([dict(item(P_ + 'shellstone_brick_slab'), functions=[{'function': 'minecraft:set_count', 'count': 2, 'add': False, 'conditions': [_state('shellstone_brick_slab', type='double')]}])], conditions=_LIVES))
_drops('grass', pool([item(P_ + 'grass')]), pool([item(P_ + 'grass')], conditions=[_state('grass', age=3)]))
_drops('lost', *[pool([item(P_ + n, [count(3, 3)] if n == 'scrap' else None)], conditions=[_state('lost', kind=k)]) for k, n in enumerate(('umbrella', 'letter', 'toy', 'scrap', 'her_umbrella'))])
entity_loot('deep_tailor_fish', [pool([item(P_ + 'scrap', [count(0, 2), LOOTING])])])

def _chest(name, *pools, kind='chest', at='chests'):
    w(f'{D}/{M}/loot_tables/{at}/{name}.json', {'type': 'minecraft:' + kind, 'pools': list(pools)})
_some = lambda lo, hi: {'type': 'minecraft:uniform', 'min': lo, 'max': hi}
# the strong-box of the wreck: what a small ship had aboard
_chest('deep_wreck', pool([item(P_ + 'brass', [count(3, 5)])]), pool([item(P_ + 'pearl', [count(1, 2)])]), pool([item(P_ + 'chain', [count(2, 4)])]),
       pool([item(_mc('compass'), None, 2), item(_mc('spyglass'), None, 1), item(_mc('lead'), [count(1, 2)], 3), item(_mc('map'), None, 3), item(_mc('clock'), None, 1), item(_mc('nautilus_shell'), None, 2),
             item(_mc('gold_ingot'), [count(2, 5)], 3), item(_mc('emerald'), [count(1, 3)], 2)], rolls=_some(2, 4)),
       pool([item(P_ + 'letter', [count(1, 2)])], conditions=[chance(0.7)]))
# a chest at the foot of somebody's bed
_chest('deep_house', pool([item(P_ + 'brass', [count(1, 3)])], conditions=[chance(0.75)]), pool([item(P_ + 'pearl')], conditions=[chance(0.35)]),
       pool([item(_mc('white_wool'), [count(1, 3)], 3), item(_mc('string'), [count(2, 5)], 4), item(_mc('book'), [count(1, 2)], 3), item(_mc('paper'), [count(2, 6)], 4), item(_mc('candle'), [count(1, 3)], 4),
             item(_mc('leather_boots'), None, 1), item(_mc('clock'), None, 1), item(_mc('name_tag'), None, 1), item(_mc('gold_nugget'), [count(3, 9)], 3), item(_mc('bread'), [count(1, 3)], 2),
             item(_mc('music_disc_wait'), None, 1), item(P_ + 'letter', None, 3), item(P_ + 'toy', None, 2), item(P_ + 'tag', None, 2), item(P_ + 'umbrella', None, 1)], rolls=_some(2, 5)))
# what was left at the left luggage and never called for
_chest('deep_station', pool([item(P_ + 'brass', [count(2, 4)])]), pool([item(P_ + 'umbrella')]), pool([item(P_ + 'tag', [count(1, 2)])]), pool([item(P_ + 'pearl', [count(1, 2)])]),
       pool([item(_mc('leather_chestplate'), None, 1), item(_mc('leather_helmet'), None, 1), item(_mc('bundle'), None, 0) if False else item(_mc('chest_minecart'), None, 1), item(_mc('rail'), [count(4, 12)], 3),
             item(_mc('emerald'), [count(1, 4)], 2), item(_mc('music_disc_far'), None, 1), item(_mc('painting'), None, 2), item(P_ + 'letter', [count(1, 3)], 4), item(P_ + 'toy', None, 3)], rolls=_some(3, 5)))
# among the ribs
_chest('deep_bones', pool([item(P_ + 'pearl', [count(1, 3)])]), pool([item(P_ + 'brass', [count(1, 3)])]),
       pool([item(_mc('bone'), [count(3, 8)], 4), item(_mc('bone_block'), [count(1, 4)], 3), item(_mc('diamond'), None, 1), item(_mc('heart_of_the_sea'), None, 1), item(_mc('nautilus_shell'), [count(1, 2)], 2),
             item(f'{M}:dream_pollen', [count(1, 3)], 2), item(P_ + 'grass', [count(2, 5)], 4)], rolls=_some(2, 4)))
# what lay under a thing that only the arm of the bell could lift
_chest('deep_find', pool([item(P_ + 'brass', [count(3, 6)])]), pool([item(P_ + 'pearl', [count(1, 3)])]),
       pool([item(_mc('gold_ingot'), [count(2, 6)], 3), item(_mc('emerald'), [count(2, 5)], 3), item(_mc('diamond'), [count(1, 2)], 2), item(_mc('enchanted_book'), [{'function': 'minecraft:enchant_randomly'}], 2),
             item(_mc('nautilus_shell'), [count(1, 2)], 2), item(P_ + 'chain', [count(2, 5)], 3)], rolls=2), kind='gift', at='gameplay')

# ---------------------------------------------------------------- what can be made
def _made(name, pattern, key, n=1, res=None):
    shaped('deep_' + name, pattern, {k: P_ + v[1:] if v.startswith('@') else v for k, v in key.items()}, 'deep_' + (res or name), n)
_made('brass', ['SS', 'SS'], {'S': '@scrap'})
_made('brass_plating', ['BB', 'BB'], {'B': '@brass'}, 8)
_made('copper_plating', [' C ', 'CBC', ' C '], {'B': '@brass', 'C': _mc('copper_ingot')}, 8)
_made('porthole', [' B ', 'BGB', ' B '], {'B': '@brass', 'G': _mc('glass')}, 4)
_made('window', ['SGS', 'GLG', 'SGS'], {'S': _mc('stick'), 'G': _mc('glass_pane'), 'L': _mc('lantern')}, 8)
_made('glass', ['GGG', 'GBG', 'GGG'], {'G': _mc('glass'), 'B': '@brass'}, 8)
_made('pipe', ['B', 'B', 'B'], {'B': '@brass'}, 6)
_made('chain', ['C', 'B', 'C'], {'C': _mc('chain'), 'B': '@brass'}, 2)
_made('hatch', ['BB', 'BB', 'BB'], {'B': '@brass'}, 3)
_made('lamp', ['B', 'L', 'B'], {'B': '@brass', 'L': _mc('lantern')}, 2)
_made('table_setting', ['QBQ'], {'Q': _mc('quartz'), 'B': _mc('bowl')}, 2)
_made('photo_table', ['TWG', 'PPP', 'S S'], {'T': _mc('redstone_torch'), 'W': _mc('bowl'), 'G': _mc('glass_bottle'), 'P': '#minecraft:planks', 'S': _mc('stick')})
_made('frame', ['SSS', 'SPS', 'SBS'], {'S': _mc('stick'), 'P': _mc('paper'), 'B': _mc('gold_nugget')}, 2)
_made('album', ['LB', 'P '], {'L': _mc('leather'), 'B': _mc('book'), 'P': '@brass'})
_made('tag', ['B', 'S'], {'B': '@brass', 'S': _mc('string')}, 4)
_made('net', [' ST', ' WS', 'W  '], {'S': _mc('string'), 'T': '@brass', 'W': _mc('stick')})
_made('shellstone_bricks', ['SS', 'SS'], {'S': '@shellstone'}, 4)
_made('shellstone_brick_stairs', ['S  ', 'SS ', 'SSS'], {'S': '@shellstone_bricks'}, 4)
_made('shellstone_brick_slab', ['SSS'], {'S': '@shellstone_bricks'}, 6)
_made('shellstone_brick_wall', ['SSS', 'SSS'], {'S': '@shellstone_bricks'}, 6)
_made('pearl_tile', ['SSS', 'SPS', 'SSS'], {'S': '@shellstone_bricks', 'P': '@pearl'}, 8)
for _from, _to, _n in (('shellstone', 'shellstone_bricks', 1), ('shellstone', 'shellstone_brick_stairs', 1), ('shellstone', 'shellstone_brick_slab', 2), ('shellstone', 'shellstone_brick_wall', 1), ('shellstone_bricks', 'shellstone_brick_stairs', 1),
                       ('shellstone_bricks', 'shellstone_brick_slab', 2), ('shellstone_bricks', 'shellstone_brick_wall', 1)):
    w(f'{D}/{M}/recipes/deep_{_to}_from_{_from}_cut.json', {'type': 'minecraft:stonecutting', 'ingredient': {'item': P_ + _from}, 'result': P_ + _to, 'count': _n})

# ---------------------------------------------------------------- how it all looks
import deep_props
_T = f'{M}:block/deep_'
def _model(name, obj, kind='block'):
    w(f'{A}/models/{kind}/deep_{name}.json', obj)
def _states(name, variants):
    w(f'{A}/blockstates/deep_{name}.json', {'variants': variants})
def _it(name, obj):
    w(f'{A}/models/item/deep_{name}.json', obj)
def _flat_item(name, tex=None, parent='minecraft:item/generated'):
    _it(name, {'parent': parent, 'textures': {'layer0': tex or f'{M}:item/deep_{name}'}})
# How what is no cube is held before one's own eyes, so that one sees the face of it, and all of it: how far it is turned, where it is, how large. (The game itself makes the other hand a mirror of this one.)
_HELD = {
    'anchor': (150, [0.4, 2.6, 0], 0.42), 'buoy': (45, [0, 1.4, 0], 0.4), 'clam': (155, [0.2, 4.6, 0], 0.46), 'figurehead': (155, [0.4, 0.4, 0], 0.36), 'folded': (168, [0.4, 2.6, 0], 0.46), 'lamp': (45, [0, 1.6, 0], 0.4),
    'ledger': (160, [0, 2.4, 0], 0.42), 'lullaby_bell': (338, [-0.2, 2.4, 0], 0.36), 'mailbox': (152, [0.4, 1.4, 0], 0.38), 'pearl_table': (155, [0.4, 0.8, 0], 0.36), 'phone': (160, [0.2, 2.2, 0], 0.42),
    'photo_table': (165, [0.2, 2.0, 0], 0.38), 'ship_bell': (155, [0.2, 2.4, 0], 0.38), 'ship_wheel': (160, [0.3, 1.4, 0], 0.38), 'table_setting': (160, [0, 5.2, 0], 0.46), 'tall_clock': (158, [0.4, -1.2, 0], 0.34)}


def _as_block(name, model=None, gui=None, **display):
    """An item that looks as its block does; what is taller or flatter than a block is shown so that it fits its slot."""
    m = {'parent': _T + (model or name)}
    if name in _HELD:
        y, t, s = _HELD[name]
        held = {'rotation': [0, y, 0], 'translation': t, 'scale': [s] * 3}
        display = dict({'firstperson_righthand': held, 'firstperson_lefthand': held}, **display)
    if gui:
        rot, tr, sc = gui
        m['display'] = {'gui': {'rotation': rot, 'translation': tr, 'scale': [sc] * 3}}
    if display:
        m.setdefault('display', {}).update(display)
    _it(name, m)

for _p in deep_props.PROPS.values():
    _q = _p()
    if _q.kind == 'block':
        _model(_q.name, _q.model(render_type='minecraft:cutout'))
    else:
        _model(_q.name, _q.model(), 'item')
_turned = lambda name: [{'model': _T + name, 'y': a} for a in (0, 90, 180, 270)]
for _b in ('silt', 'pale_silt', 'shellstone', 'shellstone_bricks', 'pearl_tile', 'brass_plating', 'copper_plating'):
    _model(_b, {'parent': 'minecraft:block/cube_all', 'textures': {'all': _T + _b}})
    _states(_b, {'': [{'model': _T + _b}, {'model': _T + _b, 'y': 180}] if 'silt' in _b else {'model': _T + _b}})
    _as_block(_b)
for _b in ('porthole', 'window', 'glass', 'film'):
    _model(_b, {'parent': 'minecraft:block/cube_all', 'textures': {'all': _T + _b}, 'render_type': 'minecraft:translucent'})
    _states(_b, {'': {'model': _T + _b}})
    if _b != 'film':
        _as_block(_b)
_model('sod', {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': _T + 'sod_top', 'side': _T + 'sod_side', 'bottom': _T + 'silt'}})
_states('sod', {'': _turned('sod')}); _as_block('sod')
# the skin of the ocean and the light of a lantern have no body; what breaks off them has a colour
for _b, _t in (('surface', 'surface'), ('glow', 'glass')):
    _model(_b, {'textures': {'particle': _T + _t}}); _states(_b, {'': {'model': _T + _b}})
for _k, _f in ((4, 'film'), (3, 'ribbon')):
    w(f'{A}/textures/block/deep_{_f}.png.mcmeta', {'animation': {'frametime': _k, 'interpolate': True}})
for _i in range(4):
    _model(f'grass_{_i}', {'parent': 'minecraft:block/cross', 'textures': {'cross': _T + f'grass_{_i}'}, 'render_type': 'minecraft:cutout'})
_states('grass', {f'age={i}': {'model': _T + f'grass_{i}'} for i in range(4)}); _flat_item('grass', _T + 'grass_3')
_model('ribbon', {'parent': 'minecraft:block/cross', 'textures': {'cross': _T + 'ribbon'}, 'render_type': 'minecraft:cutout'})
_states('ribbon', {'': _turned('ribbon')}); _flat_item('ribbon', _T + 'ribbon')
for _s, _par in (('stairs', 'stairs'), ('stairs_inner', 'inner_stairs'), ('stairs_outer', 'outer_stairs')):
    _model('shellstone_brick_' + _s, {'parent': 'minecraft:block/' + _par, 'textures': {k: _T + 'shellstone_bricks' for k in ('bottom', 'top', 'side')}})
_out = {}
for _d, _y in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
    for _h in ('bottom', 'top'):
        for _sh, _mdl in (('straight', ''), ('inner_left', '_inner'), ('inner_right', '_inner'), ('outer_left', '_outer'), ('outer_right', '_outer')):
            _yy = _y + (-90 if _sh.endswith('left') and _h == 'bottom' else 90 if _sh.endswith('right') and _h == 'top' else 0)
            _v = {'model': _T + 'shellstone_brick_stairs' + _mdl}
            if _h == 'top': _v['x'] = 180
            if _yy % 360: _v['y'] = _yy % 360
            if len(_v) > 1: _v['uvlock'] = True
            _out[f'facing={_d},half={_h},shape={_sh}'] = _v
_states('shellstone_brick_stairs', _out); _as_block('shellstone_brick_stairs')
for _s, _par in (('slab', 'slab'), ('slab_top', 'slab_top')):
    _model('shellstone_brick_' + _s, {'parent': 'minecraft:block/' + _par, 'textures': {k: _T + 'shellstone_bricks' for k in ('bottom', 'top', 'side')}})
_states('shellstone_brick_slab', {'type=bottom': {'model': _T + 'shellstone_brick_slab'}, 'type=top': {'model': _T + 'shellstone_brick_slab_top'}, 'type=double': {'model': _T + 'shellstone_bricks'}}); _as_block('shellstone_brick_slab')
for _s, _par in (('wall_post', 'template_wall_post'), ('wall_side', 'template_wall_side'), ('wall_side_tall', 'template_wall_side_tall'), ('wall_inventory', 'wall_inventory')):
    _model('shellstone_brick_' + _s, {'parent': 'minecraft:block/' + _par, 'textures': {'wall': _T + 'shellstone_bricks'}})
_mp = [{'when': {'up': 'true'}, 'apply': {'model': _T + 'shellstone_brick_wall_post'}}]
for _d, _y in (('north', 0), ('east', 90), ('south', 180), ('west', 270)):
    for _h, _mdl in (('low', 'wall_side'), ('tall', 'wall_side_tall')):
        _ap = {'model': _T + 'shellstone_brick_' + _mdl, 'uvlock': True}
        if _y: _ap['y'] = _y
        _mp.append({'when': {_d: _h}, 'apply': _ap})
w(f'{A}/blockstates/deep_shellstone_brick_wall.json', {'multipart': _mp}); _as_block('shellstone_brick_wall', 'shellstone_brick_wall_inventory')
for _b in ('pipe', 'chain'):
    _states(_b, {'axis=y': {'model': _T + _b}, 'axis=z': {'model': _T + _b, 'x': 90}, 'axis=x': {'model': _T + _b, 'x': 90, 'y': 90}})
_as_block('pipe'); _flat_item('chain')
_out = {}
for _half in ('top', 'bottom'):
    for _hinge in ('left', 'right'):
        for _op in ('', '_open'):
            _model(f'hatch_{_half}_{_hinge}{_op}', {'parent': f'minecraft:block/door_{_half}_{_hinge}{_op}', 'textures': {'top': _T + 'hatch_top', 'bottom': _T + 'hatch_bottom'}, 'render_type': 'minecraft:cutout'})
for _d, _y in (('east', 0), ('south', 90), ('west', 180), ('north', 270)):
    for _half, _hh in (('bottom', 'lower'), ('top', 'upper')):
        for _hinge in ('left', 'right'):
            for _op in (False, True):
                _yy = (_y + (0 if not _op else 90 if _hinge == 'left' else -90)) % 360
                _v = {'model': _T + f'hatch_{_half}_{_hinge}' + ('_open' if _op else '')}
                if _yy: _v['y'] = _yy
                for _pw in ('false', 'true'):
                    _out[f'facing={_d},half={_hh},hinge={_hinge},open={str(_op).lower()},powered={_pw}'] = _v
_states('hatch', _out); _flat_item('hatch')
_states('lamp', {'small=false': {'model': _T + 'lamp'}, 'small=true': {'model': _T + 'lamp_small'}}); _as_block('lamp')
_states('table_setting', {f'kind={i}': {'model': _T + 'table_setting' + s} for i, s in enumerate(('', '_letter', '_middle'))}); _as_block('table_setting', gui=([30, 225, 0], [0, 3.5, 0], 0.85))
for _b in ('buoy', 'dome_heart'):
    _states(_b, {'': {'model': _T + _b}})
_as_block('buoy')
_states('clam', {f'open={o},pearl={p},facing={d}': dict({'model': _T + ('clam' if o == 'false' else 'clam_pearl' if p == 'true' else 'clam_open')}, **({'y': ROT[d]} if ROT[d] else {})) for o in ('false', 'true') for p in ('false', 'true') for d in ROT})
_as_block('clam', gui=([30, 45, 0], [0, 2.5, 0], 0.7))
_states('lost', {f'kind={i},facing={d}': dict({'model': _T + 'lost_' + n}, **({'y': ROT[d]} if ROT[d] else {})) for i, n in enumerate(('umbrella', 'letter', 'toy', 'scrap', 'her_umbrella')) for d in ROT})
for _b in ('photo_table', 'frame'):
    _states(_b, {f'facing={d}': dict({'model': _T + _b}, **({'y': ROT[d]} if ROT[d] else {})) for d in ROT})
_as_block('photo_table', gui=([30, 45, 0], [0, -0.5, 0], 0.6)); _flat_item('frame')
for _b, _g in (('figurehead', ([20, 215, 0], [0, -2.5, 0], 0.58)), ('ship_bell', ([20, 215, 0], [0, 0, 0], 0.68)), ('tall_clock', ([20, 215, 0], [0, -3, 0], 0.55)), ('ship_wheel', ([15, 205, 0], [0, -1.8, 0], 0.66)), ('piano', None)):
    _states(_b, {f'facing={d},turned={t}': dict({'model': _T + _b + ('_turned' if t == 'true' and _b == 'ship_wheel' else '')}, **({'y': ROT[d]} if ROT[d] else {})) for d in ROT for t in ('false', 'true')})
    if _g:
        _as_block(_b, gui=_g)
# a piano is three times as wide as its slot, and as a hand
_at = lambda r, t, k: {'rotation': r, 'translation': t, 'scale': [k] * 3}
_as_block('piano', gui=([25, 215, 0], [0.4, -2.2, 0], 0.37), ground=_at([0, 0, 0], [0, 2, 0], 0.16), fixed=_at([0, 180, 0], [0, -3, 0], 0.34), thirdperson_righthand=_at([75, 45, 0], [0, 2.5, 0], 0.2), thirdperson_lefthand=_at([75, 45, 0], [0, 2.5, 0], 0.2),
          firstperson_righthand=_at([0, 60, 0], [0, 1.5, -1], 0.24), firstperson_lefthand=_at([0, 240, 0], [0, 1.5, -1], 0.24))
for _i in 'pearl brass scrap umbrella her_umbrella letter toy album dome passage suit_helmet suit_jacket suit_trousers suit_boots tag'.split():
    _flat_item(_i)
_at = lambda r, t, k: {'rotation': r, 'translation': t, 'scale': [k] * 3}
# a photograph is drawn by the game itself, with its own picture on it
_it('photo', {'parent': 'builtin/entity', 'gui_light': 'front', 'textures': {'particle': f'{M}:item/deep_photo'}, 'display': {
    'gui': _at([0, 0, 0], [0, 0, 0], 1.08), 'ground': _at([0, 0, 0], [0, 2, 0], 0.5), 'fixed': _at([0, 180, 0], [0, 0, 0], 1.0), 'head': _at([0, 180, 0], [0, 13, 7], 1.0),
    'thirdperson_righthand': _at([0, 0, 0], [0, 3, 1], 0.55), 'thirdperson_lefthand': _at([0, 0, 0], [0, 3, 1], 0.55), 'firstperson_righthand': _at([0, 8, 0], [0.0, 3.4, 0.0], 0.50), 'firstperson_lefthand': _at([0, 8, 0], [0.0, 3.4, 0.0], 0.50)}})
_flat_item('camera', f'{M}:item/deep_camera_icon')
def _hands(rot, tr, sc):
    """How a flat picture is held before one's own eyes: turned to them, and in the left hand as in a mirror."""
    return {'firstperson_righthand': _at(rot, tr, sc), 'firstperson_lefthand': _at([rot[0], 180 + rot[1], -rot[2]], tr, sc)}
_it('net', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': f'{M}:item/deep_net'}, 'display': _hands([0, -50, 20], [-0.6, 3.2, -1.5], 0.62)})
_it('whale_shell', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:item/deep_whale_shell'}, 'overrides': [{'predicate': {'tooting': 1}, 'model': f'{M}:item/deep_whale_shell_blown'}]})
# at the lips: the game leaves a horn that is blown at the eye itself, and its model has to know where it belongs
_it('whale_shell_blown', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:item/deep_whale_shell'}, 'display': dict(_hands([0, -55, -5], [2.2, -4.2, -10], 0.55),
    thirdperson_righthand=_at([0, -125, 0], [-1, 2, 2], 0.5), thirdperson_lefthand=_at([0, 55, 0], [-1, 2, 2], 0.5))})
for _e in ('lamp_jelly', 'letters', 'diver', 'tailor_fish'):
    _it(_e + '_spawn_egg', {'parent': 'minecraft:item/template_spawn_egg'})

# ---------------------------------------------------------------- sounds: every event is a family of makers in sound/deep.py; what is written under the older ones stands in deep_lang.py, under the newer ones here
def _voices(prefix, family, names):
    for key in names.split():
        SOUNDS[prefix + key] = ([family + key], False)


_voices('deep.', 'deep_', 'rise gift pick grass clam_open clam_shut pearl film buoy tray develop shutter shell umbrella toy dome_up dome_down passage chain_run chain_far needles memory_fade memory_back '
    'memory_gone stream_fall way hull_groan net_swing net_catch breath veil flaps bundle tick')
_voices('entity.deep_bell.', 'deep_bell_', 'clang creak move lever lamp arm')
_voices('entity.deep_ferrywoman.', 'deep_ferry_', 'hum talk cross work')
_voices('entity.deep_lamp_jelly.', 'deep_jelly_', 'ambient sting')
_voices('entity.deep_letters.', 'deep_letters_', 'rustle bite word caught')
_voices('entity.deep_diver.', 'deep_diver_', 'breath step named hurt')
_voices('entity.deep_tailor_fish.', 'deep_tailor_', 'snip swim hurt')
_voices('entity.deep_whale.', 'deep_whale_', 'sigh song plant')
SOUNDS['block.deep_ship_bell.ring'] = (['deep_ship_bell'], False)
SOUNDS['block.deep_tall_clock.chime'] = (['deep_tall_clock'], False)
SOUNDS['block.deep_piano.note'] = (['deep_piano_note'], False)
SOUNDS['block.deep_piano.strings'] = (['deep_piano_strings'], False)

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from sound import events as _events
_events.NEW.update({
    'deep.stroke': ('deep_stroke', 'Плаванье', 'Swimming'),
    'deep.under': ('deep_under', 'Погружение', 'Submerging'),
    'deep.out': ('deep_out', 'Всплытие', 'Surfacing'),
    'deep.scratch': ('deep_scratch', 'Имя нанесено на бирку', 'Name written on the tag'),
    'deep.letter': ('deep_letter', 'Письмо шуршит', 'Letter rustles'),
    'deep.rap': ('deep_rap', 'Стук по моллюску', 'Knocking on a clam'),
    'deep.cups': ('deep_cups', 'Посуда звенит', 'Crockery clinks'),
    'item.deep_suit.on': ('deep_suit_on', 'Водолазный костюм надет', 'Diving suit equips'),
    'block.deep_hatch.open': ('deep_hatch_open', 'Люк открывается', 'Hatch opens'),
    'block.deep_hatch.shut': ('deep_hatch_shut', 'Люк закрывается', 'Hatch closes'),
    'block.deep_ship_wheel.turn': ('deep_wheel', 'Штурвал скрипит', "Ship's Wheel creaks"),
    'entity.deep_lamp_jelly.hurt': ('deep_jelly_hurt', 'Светильница ранена', 'Lamplighter hurts'),
    'entity.deep_lamp_jelly.death': ('deep_jelly_death', 'Светильница погибает', 'Lamplighter dies'),
    'entity.deep_letters.hurt': ('deep_letters_hurt', 'Рыбы-буквы разлетаются', 'Letter fish scatter'),
    'entity.deep_diver.death': ('deep_diver_death', 'Водолаз погибает', 'Diver dies'),
    'entity.deep_tailor_fish.death': ('deep_tailor_death', 'Рыба-закройщик погибает', 'Scissorfish dies'),
    'ambient.deep.pier.far': ('deep_pier_far', 'Звуки над водой', 'Sounds over the water'),
    'ambient.deep.twilight.far': ('deep_twilight_far', 'Звуки вдалеке', 'Distant sounds'),
    'ambient.deep.street.far': ('deep_street_far', 'Звуки из домов', 'Sounds from the houses'),
    'ambient.deep.graves.far': ('deep_graves_far', 'Звуки снизу', 'Sounds from below'),
})
for _k in ('pier', 'twilight', 'street', 'graves', 'bell', 'room'):
    _events.NEW['ambient.deep.' + _k] = ('air_deep_' + _k, None, None)
for _k in ('pier', 'twilight', 'street', 'graves'):
    _events.NEW['music.deep.' + _k] = ('mus_deep_' + _k, None, None)
for _k in ('silt', 'sod', 'shell', 'links', 'china'):
    for _e, _f, _w in (('break', 'dig', 'break'), ('place', 'dig', 'place'), ('step', 'step', 'footsteps'), ('hit', 'step', 'hit'), ('fall', 'step', None)):
        _events.NEW[f'block.deep_{_k}.{_e}'] = (f'deep_{_k}_{_f}', _events.G if _w else None, _w)
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'deep2_data.py'), encoding='utf-8').read())                       # the second stage
