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

# the trophy: a great fang standing on a foot, with a smaller one beside it
ET = {'m': B6 + 'eater_trophy', 'cu': 'minecraft:block/copper_block', 'particle': B6 + 'eater_trophy'}
efoot = _sides('#m', 0, 13, 10, 16); efoot.update({'up': face('#m', [0, 0, 10, 10]), 'down': face('#m', [0, 0, 10, 10])})
def fang(a, b, u, v):
    """A length of a fang: its sides from u, v of the picture; the ledge where the next, thinner length stands on it."""
    w_, h_ = b[0] - a[0], b[1] - a[1]
    f = _sides('#m', u, v, u + w_, v + h_)
    f.update({'up': face('#m', [10, 12, 10 + w_, 12 + w_])})
    return box(a, b, f)
# it leans forward as it rises: the root, the middle, the tip; two smaller ones beside it; a band of copper round the root
model('eater_trophy', ET, [box([3, 0, 3], [13, 3, 13], efoot), fang([6, 3, 6.5], [10, 8, 10.5], 10, 7), fang([6.5, 8, 6], [9.5, 12, 9], 10, 3), fang([7, 12, 5], [9, 15, 7], 10, 0),
                           fang([10.5, 3, 4.5], [12.5, 7, 6.5], 14, 0), fang([4, 3, 9], [6, 6, 11], 14, 1),
                           solid([5, 3, 5.5], [11, 4, 11.5], '#cu', 'north south west east up')])
w(f'{A}/blockstates/eater_trophy.json', {'variants': {'': {'model': f'{M}:block/eater_trophy'}}})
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
