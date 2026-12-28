#!/usr/bin/env python3
"""Writes every JSON file of the mod that is not hand-made: tags, loot, recipes, models, blockstates, particles, sounds, lang."""
import json, os, sys
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources')
A = os.path.join(ROOT, 'assets', 'dreamrift')
D = os.path.join(ROOT, 'data')
M = 'dreamrift'

def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
        f.write('\n')

# ---------------------------------------------------------------- tags
def tag(kind, ns, name, values):
    w(f'{D}/{ns}/tags/{kind}/{name}.json', {'replace': False, 'values': values})

tag('items', M, 'crosses_layers', [f'{M}:dream_vial'])
tag('items', M, 'passes_to_waking', [f'{M}:dream_fragment', f'{M}:villager_token'])
tag('items', M, 'dreams', [f'{M}:dream', f'{M}:dream_pollen'])
tag('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:stone_bed', f'{M}:dreamstone', f'{M}:alarm_clock', f'{M}:moth_lantern', f'{M}:dream_lode'])
tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:dreamer_headboard'])
tag('fluids', 'minecraft', 'water', [f'{M}:wonder_water'])
tag('blocks', 'minecraft', 'dampens_vibrations', [f'{M}:dreamstone', f'{M}:cloud_wool'])
tag('blocks', 'minecraft', 'occludes_vibration_signals', [f'{M}:dreamstone'])
tag('worldgen/biome', M, 'has_structure/sleep_shrine', ['minecraft:forest', 'minecraft:birch_forest', 'minecraft:old_growth_birch_forest', 'minecraft:flower_forest',
    'minecraft:plains', 'minecraft:sunflower_plains', 'minecraft:meadow', 'minecraft:taiga', 'minecraft:cherry_grove', 'minecraft:savanna', 'minecraft:dark_forest', 'minecraft:swamp'])

# ---------------------------------------------------------------- loot
def count(lo, hi):
    return {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': lo, 'max': hi}, 'add': False}
LOOTING = {'function': 'minecraft:looting_enchant', 'count': {'min': 0.0, 'max': 1.0}}
def chance(p):
    return {'condition': 'minecraft:random_chance', 'chance': p}
def pool(entries, rolls=1, conditions=None):
    p = {'rolls': rolls, 'bonus_rolls': 0, 'entries': entries}
    if conditions:
        p['conditions'] = conditions
    return p
def item(name, functions=None, weight=None):
    e = {'type': 'minecraft:item', 'name': name}
    if functions:
        e['functions'] = functions
    if weight:
        e['weight'] = weight
    return e
def entity_loot(name, pools):
    w(f'{D}/{M}/loot_tables/entities/{name}.json', {'type': 'minecraft:entity', 'pools': pools})
def block_self(name):
    w(f'{D}/{M}/loot_tables/blocks/{name}.json', {'type': 'minecraft:block', 'pools': [pool([item(f'{M}:{name}')], conditions=[{'condition': 'minecraft:survives_explosion'}])]})

entity_loot('dream_moth', [pool([item(f'{M}:dream_pollen', [count(1, 2), LOOTING])])])
entity_loot('drowser', [pool([item(f'{M}:sleepy_sand', [count(1, 3), LOOTING])]), pool([item(f'{M}:sleep_core')], conditions=[chance(0.2)])])
entity_loot('sleepless', [pool([item(f'{M}:tangled_thread', [count(1, 2), LOOTING])]), pool([item(f'{M}:sonnik_page')], conditions=[chance(0.05)])])
entity_loot('shade', [pool([item(f'{M}:dream', [count(1, 3)])])])
for b in ['dreamer_headboard', 'moth_lantern', 'sleep_hourglass', 'alarm_clock', 'stone_bed', 'dreamstone', 'cloud_wool', 'dream_glaze']:
    block_self(b)
w(f'{D}/{M}/loot_tables/blocks/dream_lode.json', {'type': 'minecraft:block', 'pools': [pool([item(f'{M}:dream', [count(2, 3)])])]})
w(f'{D}/{M}/loot_tables/chests/sleep_shrine.json', {'type': 'minecraft:chest', 'pools': [
    pool([item(f'{M}:sleep_core')]), pool([item(f'{M}:sonnik')]),
    pool([item(f'{M}:dream_pollen', [count(1, 3)])], conditions=[chance(0.5)]),
    pool([item('minecraft:paper', [count(1, 3)], 3), item('minecraft:string', [count(1, 2)], 3), item('minecraft:candle', None, 2), item('minecraft:amethyst_shard', [count(1, 2)], 2)], rolls={'type': 'minecraft:uniform', 'min': 2, 'max': 4})]})
w(f'{D}/{M}/loot_tables/inject/old_chest.json', {'type': 'minecraft:chest', 'pools': [
    pool([item(f'{M}:sonnik_page')], conditions=[chance(0.25)]), pool([item(f'{M}:dream_vial')], conditions=[chance(0.2)])]})

# ---------------------------------------------------------------- recipes
def shaped(name, pattern, key, result, n=1):
    k = {}
    for c, v in key.items():
        k[c] = {'tag': v[1:]} if v.startswith('#') else {'item': v}
    w(f'{D}/{M}/recipes/{name}.json', {'type': 'minecraft:crafting_shaped', 'category': 'misc', 'pattern': pattern, 'key': k, 'result': {'item': f'{M}:{result}', 'count': n}})
def shapeless(name, ings, result, n=1):
    w(f'{D}/{M}/recipes/{name}.json', {'type': 'minecraft:crafting_shapeless', 'category': 'misc',
        'ingredients': [{'tag': v[1:]} if v.startswith('#') else {'item': v} for v in ings], 'result': {'item': f'{M}:{result}', 'count': n}})

shaped('dreamer_headboard', ['PWP', 'PCP', 'P P'], {'P': '#minecraft:planks', 'W': '#minecraft:wool', 'C': f'{M}:sleep_core'}, 'dreamer_headboard')
shaped('travel_pillow', [' F ', 'WCW', ' F '], {'F': 'minecraft:feather', 'W': '#minecraft:wool', 'C': f'{M}:sleep_core'}, 'travel_pillow')
shapeless('dream_vial', ['minecraft:glass_bottle', 'minecraft:amethyst_shard'], 'dream_vial')
shapeless('sleepy_sand', ['minecraft:sand', 'minecraft:phantom_membrane'], 'sleepy_sand', 4)
shapeless('invigorating_brew', ['minecraft:glass_bottle', 'minecraft:sugar', 'minecraft:cocoa_beans'], 'invigorating_brew')
shapeless('alarm_clock', ['minecraft:clock', 'minecraft:bell', 'minecraft:redstone'], 'alarm_clock')
shaped('hand_bell', [' S ', 'NNN', 'N N'], {'S': 'minecraft:string', 'N': 'minecraft:gold_nugget'}, 'hand_bell')
shaped('moth_net', ['WT', ' S', ' S'], {'W': 'minecraft:cobweb', 'T': 'minecraft:string', 'S': 'minecraft:stick'}, 'moth_net')
shaped('moth_lantern', [' I ', 'GMG', ' I '], {'I': 'minecraft:iron_nugget', 'G': 'minecraft:glass_pane', 'M': f'{M}:caught_moth'}, 'moth_lantern')
shaped('sleep_hourglass', ['NPN', ' S ', 'NPN'], {'N': 'minecraft:gold_nugget', 'P': 'minecraft:glass_pane', 'S': f'{M}:sleepy_sand'}, 'sleep_hourglass')
shaped('dream_spindle', [' T ', 'DSD', ' S '], {'T': f'{M}:tangled_thread', 'D': f'#{M}:dreams', 'S': 'minecraft:stick'}, 'dream_spindle')
shapeless('sonnik', ['minecraft:book', f'#{M}:dreams', f'#{M}:dreams'], 'sonnik')
shaped('stone_bed', ['SSS', 'BBB'], {'S': 'minecraft:stone_slab', 'B': 'minecraft:stone_bricks'}, 'stone_bed', 2)

# ---------------------------------------------------------------- models
def imodel(name, tex=None, parent='minecraft:item/generated', overrides=None):
    m = {'parent': parent, 'textures': {'layer0': f'{M}:item/{tex or name}'}}
    if overrides:
        m['overrides'] = overrides
    w(f'{A}/models/item/{name}.json', m)

for n in ['dream', 'dream_pollen', 'sleep_core', 'tangled_thread', 'sleepy_sand', 'travel_pillow', 'sonnik', 'sonnik_page', 'caught_moth', 'invigorating_brew',
          'dreamer_headboard', 'moth_lantern', 'sleep_hourglass', 'alarm_clock']:
    imodel(n)
# a ribbon hangs out of the dream book while there is something in it that was not read
imodel('sonnik', overrides=[{'predicate': {f'{M}:ribbon': 1}, 'model': f'{M}:item/sonnik_ribbon'}]); imodel('sonnik_ribbon')
imodel('moth_net', parent='minecraft:item/handheld')
imodel('dream_spindle', parent='minecraft:item/handheld')
imodel('dream_fragment'); imodel('villager_token')
imodel('hand_bell', parent='minecraft:item/handheld')
imodel('dream_vial', overrides=[{'predicate': {f'{M}:fill': 0.01}, 'model': f'{M}:item/dream_vial_1'}, {'predicate': {f'{M}:fill': 0.34}, 'model': f'{M}:item/dream_vial_2'},
                                {'predicate': {f'{M}:fill': 0.67}, 'model': f'{M}:item/dream_vial_3'}])
for i in (1, 2, 3):
    imodel(f'dream_vial_{i}')
for egg in ['dream_moth_spawn_egg', 'drowser_spawn_egg', 'sleepless_spawn_egg']:
    w(f'{A}/models/item/{egg}.json', {'parent': 'minecraft:item/template_spawn_egg'})
for b in ['stone_bed', 'dreamstone', 'cloud_wool', 'dream_glaze', 'dream_lode']:
    w(f'{A}/models/item/{b}.json', {'parent': f'{M}:block/{b}'})

def cube_all(name, render_type=None):
    m = {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{M}:block/{name}'}}
    if render_type:
        m['render_type'] = render_type
    w(f'{A}/models/block/{name}.json', m)
    w(f'{A}/blockstates/{name}.json', {'variants': {'': {'model': f'{M}:block/{name}'}}})
cube_all('dreamstone'); cube_all('cloud_wool'); cube_all('dream_glaze'); cube_all('dream_lode')

def face(tex, uv=None, cull=None):
    f = {'texture': tex}
    if uv: f['uv'] = uv
    if cull: f['cullface'] = cull
    return f
def box(a, b, faces):
    return {'from': a, 'to': b, 'faces': faces}
ROT = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
def seen(side, a, b, back=False):
    """The piece of a side's picture that lies over a box, one pixel to one: the picture of the block from that side, as the game itself would take it. The east
    side takes the picture of the west turned round (the front to the left in it); back: the same piece from behind."""
    (x1, y1, z1), (x2, y2, z2) = a, b
    west = [z1, 16 - y2, z2, 16 - y1]
    uv = {'up': [x1, z1, x2, z2], 'down': [x1, z1, x2, z2], 'north': [16 - x2, 16 - y2, 16 - x1, 16 - y1], 'south': [x1, 16 - y2, x2, 16 - y1], 'west': west, 'east': [west[2], west[1], west[0], west[3]]}[side]
    return [uv[2], uv[1], uv[0], uv[3]] if back else uv
def solid(a, b, tex, sides='north south west east up down', **own):
    """A box whose faces show those pieces. tex: a texture for all, or {side: texture}; own: a side with its texture and piece given."""
    f = {d: face(tex[d] if isinstance(tex, dict) else tex, seen(d, a, b)) for d in sides.split()}
    f.update({k: face(*v) for k, v in own.items()})
    return box(a, b, f)

# headboard: a carved panel standing at the back of the block, with a raised frame
def headboard(name, front):
    side = '#side'
    els = [box([0, 0, 12], [16, 16, 16], {'north': face('#front'), 'south': face('#back'), 'east': face(side, [0, 0, 4, 16]), 'west': face(side, [12, 0, 16, 16]),
                                         'up': face(side, [0, 0, 16, 4]), 'down': face(side, [0, 12, 16, 16])}),
           box([0, 14, 11], [16, 16, 12], {'north': face(side, [0, 0, 16, 2]), 'up': face(side, [0, 0, 16, 1]), 'down': face(side, [0, 0, 16, 1]), 'east': face(side, [0, 0, 1, 2]), 'west': face(side, [0, 0, 1, 2])}),
           box([0, 0, 11], [16, 2, 12], {'north': face(side, [0, 14, 16, 16]), 'up': face(side, [0, 0, 16, 1]), 'down': face(side, [0, 0, 16, 1]), 'east': face(side, [0, 14, 1, 16]), 'west': face(side, [0, 14, 1, 16])}),
           box([0, 2, 11], [2, 14, 12], {'north': face(side, [14, 2, 16, 14]), 'east': face(side, [0, 2, 1, 14]), 'west': face(side, [0, 2, 1, 14])}),
           box([14, 2, 11], [16, 14, 12], {'north': face(side, [0, 2, 2, 14]), 'east': face(side, [0, 2, 1, 14]), 'west': face(side, [0, 2, 1, 14])})]
    w(f'{A}/models/block/{name}.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout',
        'textures': {'front': f'{M}:block/{front}', 'back': f'{M}:block/headboard_back', 'side': f'{M}:block/headboard_side', 'particle': f'{M}:block/headboard_side'},
        'elements': els})
headboard('dreamer_headboard', 'headboard_front'); headboard('dreamer_headboard_lit', 'headboard_front_lit')
w(f'{A}/blockstates/dreamer_headboard.json', {'variants': {f'facing={d},lit={l}': {'model': f'{M}:block/dreamer_headboard' + ('_lit' if l == 'true' else ''), 'y': ROT[d]}
    for d in ROT for l in ('true', 'false')}})

w(f'{A}/models/block/moth_lantern.json', {'parent': 'minecraft:block/template_lantern', 'render_type': 'minecraft:cutout', 'textures': {'lantern': f'{M}:block/moth_lantern'}})
w(f'{A}/models/block/moth_lantern_hanging.json', {'parent': 'minecraft:block/template_hanging_lantern', 'render_type': 'minecraft:cutout', 'textures': {'lantern': f'{M}:block/moth_lantern'}})
w(f'{A}/blockstates/moth_lantern.json', {'variants': {'hanging=false': {'model': f'{M}:block/moth_lantern'}, 'hanging=true': {'model': f'{M}:block/moth_lantern_hanging'}}})

def hourglass(i):
    f, g, s = '#frame', '#glass', '#sand'
    els = [box([4, 0, 4], [12, 2, 12], {'north': face(f, [0, 0, 8, 2]), 'south': face(f, [0, 0, 8, 2]), 'east': face(f, [0, 0, 8, 2]), 'west': face(f, [0, 0, 8, 2]), 'up': face(f, [0, 8, 8, 16]), 'down': face(f, [0, 8, 8, 16])}),
           box([4, 12, 4], [12, 14, 12], {'north': face(f, [0, 0, 8, 2]), 'south': face(f, [0, 0, 8, 2]), 'east': face(f, [0, 0, 8, 2]), 'west': face(f, [0, 0, 8, 2]), 'up': face(f, [0, 8, 8, 16]), 'down': face(f, [0, 8, 8, 16])})]
    for x, z in ((4, 4), (11, 4), (4, 11), (11, 11)):
        els.append(box([x, 2, z], [x + 1, 12, z + 1], {d: face(f, [9, 0, 10, 10]) for d in ('north', 'south', 'east', 'west')}))
    above, below = (0, 1, 2, 3)[i], (3, 2, 1, 1)[i]                               # how high the sand stands over the neck and under it
    for y0, y1, h in ((9, 12, above), (2, 5, below)):                         # a bulb, five by three, and the sand in it
        els.append(box([5.5, y0, 5.5], [10.5, y1, 10.5], {d: face(g, [0, 0, 5, 3]) for d in ('north', 'south', 'east', 'west')}))
        if h:
            els.append(box([6, y0, 6], [10, y0 + h, 10], {**{d: face(s, [0, 3 - h, 4, 3]) for d in ('north', 'south', 'east', 'west')}, 'up': face(s, [4, 0, 8, 4])}))
    for y0 in (8, 5):                                                         # where the bulb draws in
        els.append(box([6.5, y0, 6.5], [9.5, y0 + 1, 9.5], {**{d: face(g, [0, 4, 3, 5]) for d in ('north', 'south', 'east', 'west')}, 'up' if y0 == 5 else 'down': face(g, [0, 6, 3, 9])}))
    els.append(box([7.5, 2, 7.5], [8.5, 9, 8.5], {d: face(s, [0, 4, 1, 11]) for d in ('north', 'south', 'east', 'west')}))       # the thread of sand
    w(f'{A}/models/block/sleep_hourglass_{i}.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout',
        'textures': {'frame': f'{M}:block/hourglass_frame', 'glass': f'{M}:block/hourglass_glass', 'sand': f'{M}:block/hourglass_sand', 'particle': f'{M}:block/hourglass_frame'}, 'elements': els})
for i in range(4):
    hourglass(i)
w(f'{A}/blockstates/sleep_hourglass.json', {'variants': {f'setting={i}': {'model': f'{M}:block/sleep_hourglass_{i}'} for i in range(4)}})

def alarm(name, tex):
    t = '#clock'
    els = [box([4, 0, 5], [12, 8, 11], {'north': face(t, [0, 0, 8, 8]), 'south': face(t, [8, 0, 16, 8]), 'east': face(t, [0, 8, 6, 16]), 'west': face(t, [0, 8, 6, 16]), 'up': face(t, [6, 8, 14, 14]), 'down': face(t, [6, 8, 14, 14])}),
           *[box([x, 8, 6], [x + 3, 10, 10], {'north': face('#bell', [0, 0, 3, 2]), 'south': face('#bell', [0, 0, 3, 2]), 'east': face('#bell', [4, 0, 8, 2]), 'west': face('#bell', [4, 0, 8, 2]), 'up': face('#bell', [0, 4, 3, 8])})
             for x in (4, 9)],
           *[box([x, 10, 7], [x + 1, 11, 9], {'north': face('#bell', [8, 0, 9, 1]), 'south': face('#bell', [8, 0, 9, 1]), 'east': face('#bell', [8, 2, 10, 3]), 'west': face('#bell', [8, 2, 10, 3]), 'up': face('#bell', [8, 4, 9, 6])})
             for x in (5, 10)],
           box([7.5, 8, 7.5], [8.5, 11, 8.5], {d: face(t, [14, 10, 15, 13]) for d in ('north', 'south', 'east', 'west', 'up')})]
    w(f'{A}/models/block/{name}.json', {'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout', 'textures': {'clock': f'{M}:block/{tex}', 'bell': f'{M}:block/alarm_clock_bell', 'particle': f'{M}:block/{tex}'}, 'elements': els})
alarm('alarm_clock', 'alarm_clock'); alarm('alarm_clock_on', 'alarm_clock_on')
w(f'{A}/blockstates/alarm_clock.json', {'variants': {'powered=false': {'model': f'{M}:block/alarm_clock'}, 'powered=true': {'model': f'{M}:block/alarm_clock_on'}}})

els = [box([0, 0, 0], [16, 9, 16], {'north': face('#side', [0, 7, 16, 16], 'north'), 'south': face('#side', [0, 7, 16, 16], 'south'), 'east': face('#side', [0, 7, 16, 16], 'east'),
                                    'west': face('#side', [0, 7, 16, 16], 'west'), 'up': face('#top'), 'down': face('#bottom', None, 'down')})]
w(f'{A}/models/block/stone_bed.json', {'parent': 'minecraft:block/block', 'textures': {'top': f'{M}:block/stone_bed_top', 'side': f'{M}:block/stone_bed_side',
    'bottom': 'minecraft:block/stone_bricks', 'particle': f'{M}:block/stone_bed_side'}, 'elements': els})
w(f'{A}/blockstates/stone_bed.json', {'variants': {f'facing={d}': {'model': f'{M}:block/stone_bed', 'y': ROT[d]} for d in ROT}})

# ---------------------------------------------------------------- the dreams of creatures
def dream(name, **kw):
    w(f'{D}/{M}/dreamrift_dreams/{name}.json', kw)
mc = lambda x: 'minecraft:' + x
dream('meadow', group='creature', radius=9, ground=mc('grass_block'), soil=mc('dirt'), scatter=[{'block': mc('grass'), 'chance': 0.28}, {'block': mc('poppy'), 'chance': 0.04}, {'block': mc('dandelion'), 'chance': 0.04}],
      log=mc('oak_log'), leaves=mc('oak_leaves'), trees=2, motes=6)
dream('farm', entities=[mc(x) for x in ('cow', 'sheep', 'pig', 'chicken', 'horse', 'donkey', 'mule', 'mooshroom', 'llama', 'trader_llama', 'goat', 'camel')], radius=10, ground=mc('grass_block'), soil=mc('dirt'),
      scatter=[{'block': mc('grass'), 'chance': 0.3}, {'block': mc('hay_block'), 'chance': 0.03}, {'block': mc('oxeye_daisy'), 'chance': 0.05}], log=mc('oak_log'), leaves=mc('oak_leaves'), trees=1, motes=6)
dream('forest', entities=[mc(x) for x in ('wolf', 'fox', 'rabbit', 'bee')], radius=10, ground=mc('podzol'), soil=mc('dirt'),
      scatter=[{'block': mc('fern'), 'chance': 0.2}, {'block': mc('brown_mushroom'), 'chance': 0.04}], log=mc('spruce_log'), leaves=mc('spruce_leaves'), trees=5, motes=7)
dream('jungle', entities=[mc(x) for x in ('cat', 'ocelot', 'parrot', 'panda', 'frog')], radius=9, ground=mc('moss_block'), soil=mc('dirt'),
      scatter=[{'block': mc('fern'), 'chance': 0.18}, {'block': mc('melon'), 'chance': 0.03}, {'block': mc('azalea'), 'chance': 0.04}], log=mc('jungle_log'), leaves=mc('jungle_leaves'), trees=4, motes=7)
dream('snow', entities=[mc(x) for x in ('polar_bear', 'snow_golem')], radius=9, ground=mc('snow_block'), soil=mc('packed_ice'), pillar=mc('blue_ice'), pillars=5, pillar_height=3,
      log=mc('spruce_log'), leaves=mc('spruce_leaves'), trees=2, motes=6)
dream('cave', group='ambient', entities=[mc('bat')], radius=8, ground=mc('stone'), soil=mc('deepslate'), pillar=mc('dripstone_block'), pillars=9, pillar_height=4,
      scatter=[{'block': mc('pointed_dripstone'), 'chance': 0.07}, {'block': mc('moss_carpet'), 'chance': 0.05}], motes=8, dark=True)
dream('water', group='water', radius=8, ground=mc('sand'), soil=mc('sandstone'), pool=mc('water'), pillar=mc('prismarine'), pillars=5, pillar_height=2,
      scatter=[{'block': mc('sea_lantern'), 'chance': 0.03}, {'block': mc('tube_coral_block'), 'chance': 0.03}, {'block': mc('brain_coral_block'), 'chance': 0.03}], motes=7)
dream('market', group='villager', radius=9, ground=mc('cobblestone'), soil=mc('dirt'), scatter=[{'block': mc('lantern'), 'chance': 0.02}, {'block': mc('composter'), 'chance': 0.015}, {'block': mc('barrel'), 'chance': 0.02}],
      motes=6, stall=True)
dream('ruin', group='monster', radius=10, ground=mc('coarse_dirt'), soil=mc('stone'), pillar=mc('cobblestone'), pillars=8, pillar_height=3,
      scatter=[{'block': mc('cobweb'), 'chance': 0.03}, {'block': mc('dead_bush'), 'chance': 0.05}], motes=12, shades=2, shade=mc('iron_golem'), dark=True)
dream('graves', entities=[mc(x) for x in ('zombie', 'husk', 'drowned', 'zombie_villager')], radius=10, ground=mc('rooted_dirt'), soil=mc('stone'), pillar=mc('mossy_cobblestone'), pillars=9, pillar_height=2,
      scatter=[{'block': mc('dead_bush'), 'chance': 0.06}, {'block': mc('cobweb'), 'chance': 0.02}], motes=12, shades=2, shade=mc('iron_golem'), dark=True)
dream('bones', entities=[mc(x) for x in ('skeleton', 'stray', 'wither_skeleton', 'phantom')], radius=10, ground=mc('gravel'), soil=mc('stone'), pillar=mc('bone_block'), pillars=8, pillar_height=3,
      scatter=[{'block': mc('cobweb'), 'chance': 0.03}], motes=12, shades=2, shade=mc('wolf'), dark=True)
dream('creeper', entities=[mc('creeper')], radius=9, ground=mc('grass_block'), soil=mc('dirt'), scatter=[{'block': mc('grass'), 'chance': 0.2}, {'block': mc('green_wool'), 'chance': 0.03}],
      log=mc('birch_log'), leaves=mc('birch_leaves'), trees=2, motes=12, shades=2, shade=mc('cat'), dark=True)
dream('webs', entities=[mc('spider'), mc('cave_spider'), mc('silverfish')], radius=9, ground=mc('stone'), soil=mc('deepslate'), pillar=mc('oak_log'), pillars=4, pillar_height=4,
      scatter=[{'block': mc('cobweb'), 'chance': 0.12}], motes=12, shades=1, shade=mc('wolf'), dark=True)
dream('end', entities=[mc('enderman'), mc('endermite'), mc('shulker')], radius=10, ground=mc('end_stone'), soil=mc('end_stone'), pool=mc('water'), pillar=mc('obsidian'), pillars=6, pillar_height=5,
      scatter=[{'block': mc('chorus_flower'), 'chance': 0.03}], motes=14, shades=2, shade=mc('endermite'), dark=True)
dream('nether', entities=[mc(x) for x in ('piglin', 'piglin_brute', 'zombified_piglin', 'hoglin', 'blaze', 'magma_cube', 'ghast', 'strider')], radius=10, ground=mc('crimson_nylium'), soil=mc('netherrack'),
      log=mc('crimson_stem'), leaves=mc('nether_wart_block'), trees=3, scatter=[{'block': mc('crimson_fungus'), 'chance': 0.08}, {'block': mc('shroomlight'), 'chance': 0.02}], motes=14, shades=2, shade=mc('zoglin'), dark=True)
dream('raiders', entities=[mc(x) for x in ('pillager', 'vindicator', 'evoker', 'witch', 'ravager', 'vex')], radius=10, ground=mc('dark_oak_planks'), soil=mc('cobblestone'), pillar=mc('dark_oak_log'), pillars=6, pillar_height=4,
      scatter=[{'block': mc('white_carpet'), 'chance': 0.05}], motes=16, shades=3, shade=mc('iron_golem'), dark=True)

# ---------------------------------------------------------------- particles
PARTICLES = {'dream_dust': 4, 'nightmare_dust': 4, 'night_dust': 4, 'sand_cloud': 4, 'zzz': 3, 'rising_rain': 1, 'edge_shard': 3}
for name, n in PARTICLES.items():
    w(f'{A}/particles/{name}.json', {'textures': [f'{M}:{name}_{i}' for i in range(n)]})

# ---------------------------------------------------------------- sounds
SOUNDS = {
    'entity.dream_moth.flutter': (['moth_flutter1', 'moth_flutter2'], False), 'entity.dream_moth.hurt': (['moth_hurt'], False),
    'entity.drowser.ambient': (['drowser_ambient1', 'drowser_ambient2'], False), 'entity.drowser.hurt': (['drowser_hurt'], False), 'entity.drowser.sand': (['sand_throw'], False),
    'entity.sleepless.ambient': (['sleepless_ambient1', 'sleepless_ambient2'], False), 'entity.sleepless.hurt': (['sleepless_hurt'], False),
    'entity.sleepless.death': (['sleepless_death'], False), 'entity.sleepless.wake': (['sleepless_wake'], False),
    'dream.fall_asleep': (['fall_asleep'], False), 'dream.wake_up': (['wake_up'], False), 'dream.wake_shock': (['wake_shock'], False),
    'dream.collect': (['collect1', 'collect2', 'collect3'], False),
    'item.dream_vial.fill': (['vial_fill'], False), 'item.dream_vial.pour': (['vial_pour'], False),
    'item.sleepy_sand.throw': (['sand_throw'], False), 'item.sleepy_sand.burst': (['sand_burst'], False),
    'item.hand_bell.ring': (['bell_ring'], False), 'item.moth_net.swing': (['net_swing'], False), 'item.moth_net.catch': (['net_catch'], False),
    'item.sonnik.page': (['page1', 'page2'], False),
    'block.headboard.hum': (['headboard_hum'], False),
    'block.alarm_clock.ring': (['alarm_ring'], False), 'block.sleep_hourglass.turn': (['hourglass_turn'], False),
    'music.lullaby': (['lullaby'], True), 'music.lullaby_broken': (['lullaby_broken'], True),
    'ambient.dream': (['dream_ambient'], True),
    'ambient.edge': (['edge_hum'], False),
    'entity.shade.ambient': (['shade_ambient1', 'shade_ambient2'], False), 'entity.shade.hurt': (['shade_hurt'], False), 'entity.shade.death': (['shade_death'], False),
}
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data3.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data4.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data5.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data5b.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data5c.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data5d.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data5e.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data5f.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data5g.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data5h.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data5i.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data5j.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data5k.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data5l.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data5m.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data5n.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data6.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data7.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data7b.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data8.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data10.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data11.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data12.py'), encoding='utf-8').read())
WONDER = 'data'; exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'wonder_data.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'hotel_data.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'waking_data.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'own_data.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'deep_data.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'bed_data.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data16.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'night_data.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_watch_data.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_night_data.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_strange_data.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_shade_data.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_kept_data.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'quiet_data.py'), encoding='utf-8').read())
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_sounds                                                                       # (brings in every chapter of tools/sound, so that the families are known)
from sound import events
_table, _files, _RU, _EN = events.table(SOUNDS, M)
w(f'{A}/sounds.json', _table)
with open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'sound_files.txt'), 'w') as f:
    f.write('\n'.join(_files) + '\n')

# ---------------------------------------------------------------- lang
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang3.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang4.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang5.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang5b.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang5c.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang5d.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang5e.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang5f.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang5g.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang5h.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang5i.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang5j.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang5k.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang5l.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang5m.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang5n.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang6.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang7.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang7b.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang10.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang11.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang12.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang13.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'night_lang.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_watch_lang.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_night_lang.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_strange_lang.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_shade_lang.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_kept_lang.py'), encoding='utf-8').read())
WONDER = 'lang'; exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'wonder_data.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'hotel_lang.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'waking_lang.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'own_lang.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'deep_lang.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'bed_lang.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'quiet_lang.py'), encoding='utf-8').read())
for _book in ['book.py', 'book_chapters.py', 'book_pages.py']:
    exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), _book), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'hotel_book.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'waking_book.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'quiet_book.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'own_book.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'deep_book.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'bed_book.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_watch_book.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_night_book.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_strange_book.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_shade_book.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_kept_book.py'), encoding='utf-8').read())
book_finish()
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data15.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'data9.py'), encoding='utf-8').read())
WONDER = 'deeds'; exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'wonder_data.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'hotel_deeds.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'waking_deeds.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'own_deeds.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'deep_deeds.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'bed_deeds.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_watch_deeds.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_night_deeds.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_strange_deeds.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_shade_deeds.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'guard_kept_deeds.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'quiet_deeds.py'), encoding='utf-8').read())
RU.update(_RU)
EN.update(_EN)
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'lang14.py'), encoding='utf-8').read())
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'breaks_data.py'), encoding='utf-8').read())
for _b, (_en, _ru) in _NEST_NAMES.items():
    EN[f'block.{M}.{_b}'], RU[f'block.{M}.{_b}'] = _en, _ru
missing = [k for k in EN if k not in RU] + [k for k in RU if k not in EN]
if missing:
    sys.exit('lang keys differ: ' + ', '.join(missing))
for k in SOUNDS:
    if k in events.SILENT:
        EN.pop(f'subtitles.{M}.{k}', None), RU.pop(f'subtitles.{M}.{k}', None)
    elif f'subtitles.{M}.{k}' not in EN:
        sys.exit('no subtitle for ' + k)
w(f'{A}/lang/en_us.json', EN)
w(f'{A}/lang/ru_ru.json', RU)
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import pockets
pockets.fit(A)
# whatever the data says in words has to be in the language files: a title that is not is shown as the key it has
import glob as _glob
def _keys(o):
    if isinstance(o, dict):
        for k, v in o.items():
            if k == 'translate' and isinstance(v, str): yield v
            yield from _keys(v)
    elif isinstance(o, list):
        for v in o: yield from _keys(v)
for _f in _glob.glob(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'resources', 'data', '**', '*.json'), recursive=True):
    for _k in _keys(json.load(open(_f, encoding='utf-8'))):
        if f'.{M}.' in _k and _k not in EN: sys.exit(f'{os.path.basename(_f)}: no words for {_k}')
print('data written:', len(EN), 'lang keys')
# what the readme counts: the chapters of the book and the numbers a server may set
import re as _re
_root = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
_readme = open(os.path.join(_root, 'README.md'), encoding='utf-8').read()
_nums = open(os.path.join(_root, 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift', 'core', 'NumbersTable.java'), encoding='utf-8').read().count('Numbers.expose("')
_many = lambda n, one, few, many: many if n % 100 // 10 == 1 else one if n % 10 == 1 else few if n % 10 in (2, 3, 4) else many
_ch, _se = len(BOOK_CH), len(BOOK_CATS)
_was = _readme
for _of, _to in ((r'Sonnik: \d+ chapters in \d+ sections', f'Sonnik: {_ch} chapters in {_se} sections'), (r'numbers\.json`: \d+ numbers of the mod', f'numbers.json`: {_nums} numbers of the mod'),
                 (r'«Соннике»: \d+ глав\w* в \d+ раздел\w+', f'«Соннике»: {_ch} {_many(_ch, "глава", "главы", "глав")} в {_se} {_many(_se, "разделе", "разделах", "разделах")}'),
                 (r'numbers\.json`: \d+ чис\w+ мода', f'numbers.json`: {_nums} {_many(_nums, "число", "числа", "чисел")} мода')):
    _readme, _n = _re.subn(_of, _to, _readme)
    if _n != 1:
        sys.exit('the readme does not say how many: ' + _of)
if _readme != _was:
    open(os.path.join(_root, 'README.md'), 'w', encoding='utf-8').write(_readme)
