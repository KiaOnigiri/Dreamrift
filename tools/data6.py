# The data of the sixth stage: the nest of the Eater of Dreams, the Eater, and the things it leaves. Run from gen_data.py after data5n.py.
B6 = f'{M}:block/'
tag('items', M, 'crosses_layers', [f'{M}:dream_vial', f'{M}:nightmare_seed', f'{M}:dream_spindle', f'{M}:dreamer_needle', f'{M}:raw_onirite', f'{M}:mature_onirite', f'{M}:reinforced_onirite',
                                   f'{M}:dream_key', f'{M}:dreamer_amulet', f'{M}:sleep_thread', f'{M}:viewing_mirror', f'{M}:moon_compass', f'{M}:memory_fastener', f'{M}:dream_globe',
                                   f'{M}:companion_collar', f'{M}:eater_fang'])
tag('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:stone_bed', f'{M}:dreamstone', f'{M}:alarm_clock', f'{M}:moth_lantern', f'{M}:dream_lode',
    f'{M}:moon_basin', f'{M}:dream_still', f'{M}:bed_leash', f'{M}:night_light', f'{M}:sleep_trap', f'{M}:terror_trophy', f'{M}:shifting_brick', f'{M}:onirite_ore', f'{M}:rain_well',
    f'{M}:plane_cache', f'{M}:oniric_forge', f'{M}:gnawed_dreamstone', f'{M}:eater_trophy', f'{M}:belly_seam'])
tag('blocks', 'minecraft', 'wither_immune', [f'{M}:crypt_seal', f'{M}:black_altar', f'{M}:vigil_brazier', f'{M}:offering_bowl', f'{M}:belly_wall'])
tag('blocks', 'minecraft', 'dragon_immune', [f'{M}:crypt_seal', f'{M}:black_altar', f'{M}:vigil_brazier', f'{M}:offering_bowl', f'{M}:belly_wall'])
for b in ['gnawed_dreamstone', 'eater_trophy']:
    block_self(b)
for b in ['gnawed_dreamstone', 'belly_wall', 'belly_seam']:
    cube_all(b)
w(f'{A}/models/item/gnawed_dreamstone.json', {'parent': f'{M}:block/gnawed_dreamstone'})
w(f'{A}/textures/block/belly_wall.png.mcmeta', {'animation': {'frametime': 9, 'interpolate': True}})
w(f'{A}/textures/block/belly_seam.png.mcmeta', {'animation': {'frametime': 5, 'interpolate': True}})

# the bowl: a foot, a floor, and four walls with the dark standing in it
BW = {'s': B6 + 'offering_bowl_side', 't': B6 + 'offering_bowl_top', 'i': B6 + 'offering_bowl_inside', 'particle': B6 + 'offering_bowl_side'}
def _sides(tex, u0, v0, u1, v1):
    return {d: face(tex, [u0, v0, u1, v1]) for d in ('north', 'south', 'east', 'west')}
foot = _sides('#s', 3, 13, 13, 16); foot.update({'down': face('#t', [3, 3, 13, 13])})
dish = _sides('#s', 1, 11, 15, 13); dish.update({'down': face('#t', [1, 1, 15, 15]), 'up': face('#i', [1, 1, 15, 15])})
def wall(a, b, sides):
    return solid(a, b, {**{d: '#s' for d in ('north', 'south', 'west', 'east')}, 'up': '#t'}, sides + ' up')
model('offering_bowl', BW, [box([3, 0, 3], [13, 3, 13], foot), box([1, 3, 1], [15, 5, 15], dish), wall([1, 5, 1], [15, 9, 3], 'north south west east'), wall([1, 5, 13], [15, 9, 15], 'north south west east'),
                            wall([1, 5, 3], [3, 9, 13], 'west east'), wall([13, 5, 3], [15, 9, 13], 'west east')])
w(f'{A}/blockstates/offering_bowl.json', {'variants': {'': {'model': f'{M}:block/offering_bowl'}}})
w(f'{A}/models/item/offering_bowl.json', {'parent': f'{M}:block/offering_bowl'})

# the trophy of the Eater: its head, no bigger than a loaf, on a foot of its own hide bound in copper; its eyes still shine, and the ends of dreams still grow out of it
def _eater_trophy():
    m, h, g = '#m', '#head', '#maw'
    els = [piece([2, 0, 3], [14, 2, 14], tex=m, ns=[0, 11, 12, 13], we=[0, 11, 11, 13], up=[0, 0, 12, 11], down=[0, 0, 12, 11]),
           piece([3, 2, 2.6], [13, 4, 12.6], tex=g, ns=[0, 0, 10, 2], we=[0, 2, 10, 4], up=[0, 8, 10, 16]),                   # the lower jaw, longer than the upper
           piece([3.6, 4, 3.4], [12.4, 5, 12], tex=g, ns=[10, 0, 16, 1], we=[10, 1, 16, 2]),                                   # the dark between them
           piece([3.5, 3.1, 2.9], [12.5, 5.1, 2.9], tex=g, north=[0, 4, 9, 6], south=[9, 4, 0, 6]),                            # teeth that hang over the lip
           piece([3.4, 3.1, 3], [3.4, 5.1, 9], tex=g, west=[0, 6, 6, 8], east=[6, 6, 0, 8]), piece([12.6, 3.1, 3], [12.6, 5.1, 9], tex=g, west=[6, 6, 0, 8], east=[0, 6, 6, 8]),
           piece([3.5, 5, 3], [12.5, 8, 8], tex=h, ns=[0, 0, 9, 3], west=[9, 0, 14, 3], east=[14, 0, 9, 3], up=[0, 3, 9, 8], down=[0, 3, 9, 8]),
           piece([5, 8, 2.6], [11, 9.5, 5.6], tex=m, north=[0, 13, 6, 14.5], south=[6, 13, 12, 14.5], we=[6, 13, 9, 14.5], up=[6, 13, 12, 16]),
           piece([3, 5, 7], [13, 10, 13], tex=h, ns=[0, 8, 10, 13], west=[9, 3, 15, 8], east=[15, 3, 9, 8], up=[0, 10, 10, 16]),
           piece([3, 2.5, 1.7], [4, 7.5, 2.7], tex=m, ns=[12, 8, 13, 13], we=[12, 8, 13, 13], up=[12, 8, 13, 9]), piece([12, 2.5, 1.7], [13, 7.5, 2.7], tex=m, ns=[12, 8, 13, 13], we=[12, 8, 13, 13], up=[12, 8, 13, 9]),
           piece([2.4, 9, 6], [6.4, 11, 10], tex=m, north=[16, 0, 12, 2], south=[12, 2, 16, 4], we=[12, 2, 16, 4], up=[12, 4, 16, 8], down=[12, 4, 16, 8]),
           piece([9.6, 9, 6], [13.6, 11, 10], tex=m, north=[12, 0, 16, 2], south=[12, 2, 16, 4], we=[12, 2, 16, 4], up=[12, 4, 16, 8], down=[12, 4, 16, 8]),
           piece([7, 9.4, 10], [9, 14.4, 12], tex=m, ns=[13, 8, 15, 13], we=[13, 8, 15, 13], up=[13, 13, 15, 15], turn=('z', 22.5, [8, 9.5, 11])),
           piece([9.5, 9, 9.5], [10.5, 13, 10.5], tex=m, ns=[13, 8, 14, 12], we=[14, 8, 15, 12], up=[13, 13, 14, 14], turn=('z', -22.5, [10, 9.5, 10])),
           piece([4.6, 9.4, 10.6], [5.6, 12.4, 11.6], tex=m, ns=[13, 8, 14, 11], we=[14, 8, 15, 11], up=[13, 13, 14, 14], turn=('x', 22.5, [5, 9.5, 11]))]
    p = B6 + 'eater_trophy'
    model('eater_trophy', {'m': p, 'head': p + '_head', 'maw': p + '_maw', 'particle': p}, els, extra={'render_type': 'minecraft:cutout'})
_eater_trophy()
facing_states('eater_trophy', {'': 'eater_trophy'})
w(f'{A}/models/item/eater_trophy.json', {'parent': f'{M}:block/eater_trophy'})

for n in ['eater_heart', 'sleepwalker_mask', 'weaver_mantle']:
    imodel(n)
imodel('eater_fang', parent='minecraft:item/handheld')

w(f'{D}/{M}/loot_tables/bosses/dream_eater.json', {'type': 'minecraft:gift', 'pools': [
    pool([item(f'{M}:mature_onirite', [count(1, 3)])]),
    pool([item(f'{M}:sleepwalker_mask')], conditions=[chance(0.30)]),
    pool([item(f'{M}:weaver_mantle')], conditions=[chance(0.25)]),
    pool([item(f'{M}:eater_fang')], conditions=[chance(0.20)]),
    pool([item(f'{M}:eater_trophy')], conditions=[chance(0.10)])]})
w(f'{D}/{M}/loot_tables/entities/dream_eater.json', {'type': 'minecraft:entity', 'pools': []})

SOUNDS.update({'block.offering_bowl.taken': (['offering_taken'], False), 'block.offering_bowl.maw_opens': (['maw_opens'], False), 'block.nest.crumbles': (['nest_crumbles_1', 'nest_crumbles_2'], False),
               'block.belly_seam.tears': (['seam_tears'], False), 'entity.dream_eater.sleeps': (['eater_sleeps'], False), 'entity.dream_eater.ambient': (['eater_ambient_1', 'eater_ambient_2'], False),
               'entity.dream_eater.roars': (['eater_roars'], False), 'entity.dream_eater.bites': (['eater_bites'], False), 'entity.dream_eater.sips': (['eater_sips'], False),
               'entity.dream_eater.inhales': (['eater_inhales'], False), 'entity.dream_eater.swallows': (['eater_swallows'], False), 'entity.dream_eater.bursts': (['eater_bursts'], False),
               'entity.dream_eater.stunned': (['eater_stunned'], False), 'entity.dream_eater.hurt': (['eater_hurt'], False), 'entity.dream_eater.dies': (['eater_dies'], False),
               'item.weaver_mantle.catches': (['mantle_catches'], False)})
