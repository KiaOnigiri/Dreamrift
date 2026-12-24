# The data of the fourth stage: the Black Crypt, its guard, the Night Terror and the things of midnight. Run from gen_data.py after data3.py.

# ---------------------------------------------------------------- tags
tag('items', M, 'passes_to_waking', [f'{M}:dream_fragment', f'{M}:villager_token', f'{M}:nightmare_scrap', f'{M}:dream_essence', f'{M}:story_page', f'{M}:night_candle', f'{M}:crypt_key'])
tag('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:stone_bed', f'{M}:dreamstone', f'{M}:alarm_clock', f'{M}:moth_lantern', f'{M}:dream_lode',
    f'{M}:moon_basin', f'{M}:dream_still', f'{M}:bed_leash', f'{M}:night_light', f'{M}:sleep_trap', f'{M}:terror_trophy'])
tag('blocks', 'minecraft', 'wither_immune', [f'{M}:crypt_seal', f'{M}:black_altar', f'{M}:vigil_brazier'])
tag('blocks', 'minecraft', 'dragon_immune', [f'{M}:crypt_seal', f'{M}:black_altar', f'{M}:vigil_brazier'])

# ---------------------------------------------------------------- the crypt in the world
CRYPT_BIOMES = ['plains', 'forest', 'taiga', 'dark_forest', 'swamp', 'snowy_plains', 'snowy_taiga', 'old_growth_pine_taiga', 'old_growth_spruce_taiga', 'birch_forest', 'savanna', 'meadow',
                'windswept_hills', 'windswept_forest', 'badlands', 'desert', 'jungle', 'sparse_jungle', 'cherry_grove', 'mangrove_swamp', 'sunflower_plains', 'flower_forest', 'old_growth_birch_forest']
w(f'{D}/{M}/worldgen/structure/black_crypt.json', {'type': f'{M}:built', 'kind': 'black_crypt', 'biomes': f'#{M}:has_structure/black_crypt', 'spawn_overrides': {}, 'step': 'surface_structures',
                                                   'terrain_adaptation': 'none'})
w(f'{D}/{M}/worldgen/structure_set/black_crypt.json', {'structures': [{'structure': f'{M}:black_crypt', 'weight': 1}],
                                                       'placement': {'type': 'minecraft:random_spread', 'spacing': 44, 'separation': 18, 'salt': 418802663}})
tag('worldgen/biome', M, 'has_structure/black_crypt', [MC + b for b in CRYPT_BIOMES])
tag('worldgen/structure', M, 'omen/crypt', [f'{M}:black_crypt'])

# ---------------------------------------------------------------- loot
# what everyone who fought the Night Terror takes: the sting for certain, each thing of midnight by its own throw, and the rest by theirs
w(f'{D}/{M}/loot_tables/bosses/night_terror.json', {'type': 'minecraft:gift', 'pools': [
    pool([item(f'{M}:nightmare_sting')]),
    pool([item(f'{M}:midnight_cloak')], conditions=[chance(0.35)]),
    pool([item(f'{M}:vigil_lantern')], conditions=[chance(0.30)]),
    pool([item(f'{M}:nightmare_dagger')], conditions=[chance(0.20)]),
    pool([item(f'{M}:night_candle')], conditions=[chance(0.50)]),
    pool([item(f'{M}:sonnik_page')], conditions=[chance(0.25)]),
    pool([item(f'{M}:terror_trophy')], conditions=[chance(0.10)])]})
for e in ['night_terror', 'terror_shadow', 'crypt_guard', 'sandman']:
    entity_loot(e, [])
block_self('terror_trophy')

dream('crypt_hall', entities=[f'{M}:crypt_guard'], radius=11, ground=mc('polished_blackstone_bricks'), soil=mc('blackstone'), pillar=mc('polished_blackstone_wall'), pillars=8, pillar_height=5,
      scatter=[{'block': mc('soul_lantern'), 'chance': 0.025}, {'block': mc('candle'), 'chance': 0.03}, {'block': mc('cobweb'), 'chance': 0.02}, {'block': mc('skeleton_skull'), 'chance': 0.012}],
      motes=10, shades=3, shade=mc('wither_skeleton'), dark=True)

# ---------------------------------------------------------------- sounds
SOUNDS.update({
    'block.crypt_seal.open': (['seal_open'], False), 'block.light.dies': (['light_dies1', 'light_dies2'], False),
    'entity.night_terror.summon': (['terror_summon'], False), 'entity.night_terror.ambient': (['terror_ambient1', 'terror_ambient2'], False),
    'entity.night_terror.hurt': (['terror_hurt'], False), 'entity.night_terror.death': (['terror_death'], False), 'entity.night_terror.lull': (['terror_lull'], False),
    'entity.night_terror.veil': (['terror_veil'], False), 'entity.crypt_guard.alert': (['guard_alert'], False),
    'entity.sandman.ambient': (['sandman_ambient1', 'sandman_ambient2'], False), 'entity.sandman.leave': (['sandman_leave'], False),
})

# ---------------------------------------------------------------- item models
for n in ['nightmare_sting', 'nightmare_trophy', 'crypt_key', 'midnight_cloak']:
    imodel(n)
# the lantern of vigil shows whether it burns
imodel('vigil_lantern_lit', 'vigil_lantern')
w(f'{A}/models/item/vigil_lantern.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:item/vigil_lantern_out'}, 'overrides': [{'predicate': {f'{M}:lit': 1}, 'model': f'{M}:item/vigil_lantern_lit'}]})
imodel('nightmare_dagger', parent='minecraft:item/handheld')
for e in ['sandman', 'crypt_guard', 'night_terror']:
    w(f'{A}/models/item/{e}_spawn_egg.json', {'parent': 'minecraft:item/template_spawn_egg'})
for b, m in [('crypt_seal', 'crypt_seal'), ('vigil_brazier', 'vigil_brazier'), ('black_altar', 'black_altar_0'), ('terror_trophy', 'terror_trophy')]:
    w(f'{A}/models/item/{b}.json', {'parent': f'{M}:block/{m}'})

# ---------------------------------------------------------------- block models
w(f'{A}/models/block/crypt_seal.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{M}:block/crypt_seal'}})
w(f'{A}/blockstates/crypt_seal.json', {'variants': {'': {'model': f'{M}:block/crypt_seal'}}})

def brazier(name, tex):
    t = {'m': f'{M}:block/{tex}', 't': f'{M}:block/{tex}_top', 'under': 'minecraft:block/blackstone', 'particle': f'{M}:block/{tex}'}
    side = lambda u0, v0, u1, v1: {d: face('#m', [u0, v0, u1, v1]) for d in ('north', 'south', 'east', 'west')}
    foot = side(0, 14, 6, 16); foot.update({'up': face('#m', [0, 8, 6, 14]), 'down': face('#m', [0, 8, 6, 14])})
    stem = side(6, 10, 8, 16)
    # a hollow bowl: four walls, their rims, and the coals two pixels under the rim
    walls = [box([3, 8, 3], [13, 13, 4], {'north': face('#m', [0, 0, 10, 5]), 'south': face('#t', [3, 0, 13, 2]), 'west': face('#m', [0, 0, 1, 5]), 'east': face('#m', [9, 0, 10, 5]), 'up': face('#t', [3, 3, 13, 4])}),
             box([3, 8, 12], [13, 13, 13], {'south': face('#m', [0, 0, 10, 5]), 'north': face('#t', [3, 0, 13, 2]), 'west': face('#m', [9, 0, 10, 5]), 'east': face('#m', [0, 0, 1, 5]), 'up': face('#t', [3, 12, 13, 13])}),
             box([3, 8, 4], [4, 13, 12], {'west': face('#m', [1, 0, 9, 5]), 'east': face('#t', [4, 0, 12, 2]), 'up': face('#t', [3, 4, 4, 12])}),
             box([12, 8, 4], [13, 13, 12], {'east': face('#m', [1, 0, 9, 5]), 'west': face('#t', [4, 0, 12, 2]), 'up': face('#t', [12, 4, 13, 12])})]
    for i in (0, 1):                                                       # (the inner faces stand five high: what is over the coals is two)
        walls[i]['faces'][('south', 'north')[i]]['uv'] = [3, 0, 13, 5]
    for i, d in ((2, 'east'), (3, 'west')):
        walls[i]['faces'][d]['uv'] = [4, 0, 12, 5]
    model(name, t, [box([5, 0, 5], [11, 2, 11], foot), box([7, 2, 7], [9, 8, 9], stem), *walls, box([4, 8, 4], [12, 11, 12], {'up': face('#t', [4, 4, 12, 12]), 'down': face('#under', [4, 4, 12, 12])}),
                    box([3, 8, 3], [13, 8, 13], {'down': face('#under', [3, 3, 13, 13])})])
brazier('vigil_brazier', 'vigil_brazier'); brazier('vigil_brazier_lit', 'vigil_brazier_lit')
w(f'{A}/blockstates/vigil_brazier.json', {'variants': {'lit=false': {'model': f'{M}:block/vigil_brazier'}, 'lit=true': {'model': f'{M}:block/vigil_brazier_lit'}}})

def altar(n, lit):
    t = {'s': f'{M}:block/black_altar', 'top': f'{M}:block/black_altar_top', 'wax': f'{M}:block/' + ('night_candle_lit' if lit else 'night_candle'), 'particle': f'{M}:block/black_altar'}
    side = lambda v0, v1: {d: face('#s', [0, v0, 16, v1]) for d in ('north', 'south', 'east', 'west')}
    base = side(13, 16); base.update({'up': face('#top'), 'down': face('#top')})
    mid = {d: face('#s', [3, 7, 13, 13]) for d in ('north', 'south', 'east', 'west')}
    slab = side(4, 7); slab.update({'up': face('#top'), 'down': face('#top')})
    els = [box([1, 0, 1], [15, 3, 15], base), box([3, 3, 3], [13, 9, 13], mid), box([0, 9, 0], [16, 12, 16], slab)]
    for i, (x, z) in enumerate([(4, 4), (10, 5), (7, 10)][:n]):
        tall = (4, 5, 3)[i]
        els.append(box([x, 12, z], [x + 2, 12 + tall, z + 2],
                       {'north': face('#wax', [0, 0, 2, tall]), 'south': face('#wax', [2, 0, 4, tall]), 'east': face('#wax', [4, 0, 6, tall]), 'west': face('#wax', [6, 0, 8, tall]), 'up': face('#wax', [8, 0, 10, 2])}))
    model(f'black_altar_{n}' + ('_lit' if lit else ''), t, els)
ALTAR = {}
for n in range(4):
    altar(n, False)
    ALTAR[f'candles={n},lit=false'] = {'model': f'{M}:block/black_altar_{n}'}
    if n == 3:
        altar(n, True)
    ALTAR[f'candles={n},lit=true'] = {'model': f'{M}:block/black_altar_{n}' + ('_lit' if n == 3 else '')}
w(f'{A}/blockstates/black_altar.json', {'variants': ALTAR})

# the trophy: a small crowned skull on a foot
T = {'m': f'{M}:block/terror_trophy', 'particle': f'{M}:block/terror_trophy'}
sides = lambda u0, v0, u1, v1: {d: face('#m', [u0, v0, u1, v1]) for d in ('north', 'south', 'east', 'west')}
foot = sides(0, 14, 8, 16); foot.update({'up': face('#m', [8, 8, 16, 16]), 'down': face('#m', [8, 8, 16, 16])})
neck = sides(0, 10, 4, 14)
skull = {'north': face('#m', [0, 0, 8, 7]), 'south': face('#m', [8, 0, 16, 7]), 'east': face('#m', [8, 0, 16, 7]), 'west': face('#m', [8, 0, 16, 7]), 'up': face('#m', [8, 8, 16, 16]), 'down': face('#m', [8, 8, 16, 16])}
horn = sides(4, 10, 5, 14); horn.update({'up': face('#m', [4, 10, 5, 11])})
model('terror_trophy', T, [box([4, 0, 4], [12, 2, 12], foot), box([6, 2, 6], [10, 5, 10], neck), box([4, 5, 4], [12, 12, 12], skull),
                           box([5, 12, 7.5], [6, 15, 8.5], horn), box([7.5, 12, 7.5], [8.5, 16, 8.5], horn), box([10, 12, 7.5], [11, 15, 8.5], horn)])
w(f'{A}/blockstates/terror_trophy.json', {'variants': {'': {'model': f'{M}:block/terror_trophy'}}})
