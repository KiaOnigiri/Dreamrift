# The data of the fifth stage, fourth part, second half: the oniric forge. Run from gen_data.py after data5e.py.
tag('items', M, 'forge_forbidden', [])
tag('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:stone_bed', f'{M}:dreamstone', f'{M}:alarm_clock', f'{M}:moth_lantern', f'{M}:dream_lode',
    f'{M}:moon_basin', f'{M}:dream_still', f'{M}:bed_leash', f'{M}:night_light', f'{M}:sleep_trap', f'{M}:terror_trophy', f'{M}:shifting_brick', f'{M}:onirite_ore', f'{M}:rain_well',
    f'{M}:plane_cache', f'{M}:oniric_forge'])
block_self('oniric_forge')
shaped('oniric_forge', ['OCO', ' T '], {'O': f'{M}:mature_onirite', 'C': f'{M}:sleep_core', 'T': 'minecraft:smithing_table'}, 'oniric_forge')
shapeless('small_notch', ['minecraft:gold_ingot', f'{M}:dream_thread', f'{M}:moon_water'], 'small_notch')
shapeless('weaver_notch', [f'{M}:reinforced_onirite', f'{M}:nightmare_trophy'], 'weaver_notch')
w(f'{D}/{M}/recipes/moon_notch.json', {'type': f'{M}:moon_notch', 'category': 'misc'})

# ---------------------------------------------------------------- the pairings: a crystal with what, set in what, gives what
def pairing(prop, target, catalysts=(), size='small', essence=None, vial=0, name=None):
    j = {'property': prop, 'size': size, 'target': target, 'catalysts': [({'tag': c[1:]} if c.startswith('#') else {'item': c}) for c in catalysts]}
    if essence:
        j['essence'] = essence
    if vial:
        j['vial'] = vial
    w(f'{D}/{M}/dreamrift_forge/{name or prop}.json', j)
mc = lambda x: 'minecraft:' + x
my = lambda x: f'{M}:' + x
# small ones: ripe onirite and something that is easily come by
pairing('moon_gaze', 'helmet', [my('moon_water')])
pairing('light_sleep', 'helmet', [mc('amethyst_shard')])
pairing('calm', 'chestplate', [my('sleep_grass')])
pairing('sand_hide', 'chestplate', [my('sleepy_sand')])
pairing('body_anchor', 'leggings', [my('tangled_thread')])
pairing('cloud_sole', 'boots', [my('cloud_wool')])
pairing('soft_step', 'boots', [mc('feather'), my('dream_pollen')])
pairing('lulling', 'melee', [my('sleepy_sand')])
pairing('dream_harvest', 'melee', [my('dream_pollen')])
pairing('sleepy_string', 'ranged', [my('sleepy_dart')])
pairing('ward', 'shield', [my('dream_catcher')])
pairing('quiet_hand', 'digger', [my('sleep_grass')])
pairing('moon_catch', 'rod', [my('moon_water')])
pairing('sleep_mending', 'weapon_or_tool', [mc('amethyst_shard')])
# small ones from the essence of a dream: whose dream it was decides
pairing('bat_sense', 'helmet', essence=[mc('bat')])
pairing('cat_ward', 'helmet', essence=[mc('cat'), mc('ocelot')])
pairing('fish_breath', 'chestplate', essence=[mc('cod'), mc('salmon'), mc('tropical_fish'), mc('pufferfish')])
pairing('golem_weight', 'chestplate', essence=[mc('iron_golem')])
pairing('fox_run', 'leggings', essence=[mc('fox')])
pairing('spider_tread', 'boots', essence=[mc('spider'), mc('cave_spider')])
pairing('hunter', 'weapon', essence='#hostile')
# big ones: onirite tempered in a nightmare, and something rare
pairing('sleep_not_death', 'chestplate', [my('nightmare_sting')], size='big')
pairing('third_eye', 'helmet', [my('moon_glass')], size='big', essence='*')
pairing('waking_dash', 'leggings', [my('dream_thread'), mc('ender_pearl')], size='big')
pairing('air_step', 'boots', [my('cloud_wool'), mc('phantom_membrane')], size='big')
pairing('fear', 'weapon', [my('nightmare_seed')], size='big')
pairing('moon_lode', 'pickaxe', [my('moon_glass')], size='big')
pairing('loyalty', 'any', [my('mature_onirite')], size='big', vial=16)

SOUNDS.update({
    'block.oniric_forge.notch': (['forge_notch'], False), 'block.oniric_forge.done': (['forge_done'], False), 'block.oniric_forge.remove': (['forge_remove'], False),
    'forge.fear': (['forge_fear'], False), 'forge.moon_lode': (['forge_lode'], False), 'forge.sleep_not_death': (['forge_saved'], False), 'forge.waking_dash': (['forge_dash'], False),
    'forge.air_step': (['forge_air_step'], False)})

# ---------------------------------------------------------------- models
for n in ['small_notch', 'moon_notch', 'weaver_notch']:
    imodel(n)
for name, top in [('oniric_forge', 'oniric_forge_top'), ('oniric_forge_primed', 'oniric_forge_top_primed')]:
    w(f'{A}/models/block/{name}.json', {'parent': 'minecraft:block/orientable_with_bottom', 'textures': {
        'top': f'{M}:block/{top}', 'bottom': f'{M}:block/oniric_forge_bottom', 'side': f'{M}:block/oniric_forge_side', 'front': f'{M}:block/oniric_forge_front'}})
w(f'{A}/blockstates/oniric_forge.json', {'variants': {f'facing={d},primed={p}': {'model': f'{M}:block/oniric_forge' + ('_primed' if p == 'true' else ''), 'y': ROT[d]}
                                                       for d in ROT for p in ('true', 'false')}})
w(f'{A}/models/item/oniric_forge.json', {'parent': f'{M}:block/oniric_forge'})
