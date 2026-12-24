# The data of the seventh stage: the Weaver, the anchor of a dream, the Source. Run from gen_data.py after data6.py.
B7 = f'{M}:block/'
tag('items', M, 'crosses_layers', [f'{M}:dream_vial', f'{M}:nightmare_seed', f'{M}:dream_spindle', f'{M}:dreamer_needle', f'{M}:raw_onirite', f'{M}:mature_onirite', f'{M}:reinforced_onirite',
                                   f'{M}:dream_key', f'{M}:dreamer_amulet', f'{M}:sleep_thread', f'{M}:viewing_mirror', f'{M}:moon_compass', f'{M}:memory_fastener', f'{M}:dream_globe',
                                   f'{M}:companion_collar', f'{M}:eater_fang', f'{M}:dream_anchor'])
tag('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:stone_bed', f'{M}:dreamstone', f'{M}:alarm_clock', f'{M}:moth_lantern', f'{M}:dream_lode',
    f'{M}:moon_basin', f'{M}:dream_still', f'{M}:bed_leash', f'{M}:night_light', f'{M}:sleep_trap', f'{M}:terror_trophy', f'{M}:shifting_brick', f'{M}:onirite_ore', f'{M}:rain_well',
    f'{M}:plane_cache', f'{M}:oniric_forge', f'{M}:gnawed_dreamstone', f'{M}:eater_trophy', f'{M}:belly_seam', f'{M}:dream_anchor'])
tag('blocks', M, 'plane_placeable', [f'{M}:dreamer_workbench', f'{M}:waypost', f'{M}:dream_anchor'])
block_self('dream_anchor')
shaped('dream_anchor', [' D ', 'OLO', ' D '], {'O': f'{M}:mature_onirite', 'L': 'minecraft:lodestone', 'D': f'#{M}:dreams'}, 'dream_anchor')

# the anchor: a foot of dream stone, the lodestone bound in its band, and a needle of onirite standing on it
AN = {'s': B7 + 'dream_anchor_side', 't': B7 + 'dream_anchor_top', 'b': B7 + 'dream_anchor_base', 'n': B7 + 'dream_anchor_spike', 'particle': B7 + 'dream_anchor_side'}
def _round(tex, u0, v0, u1, v1):
    return {d: face(tex, [u0, v0, u1, v1]) for d in ('north', 'south', 'east', 'west')}
afoot = _round('#b', 2, 13, 14, 16); afoot.update({'up': face('#b', [2, 2, 14, 14]), 'down': face('#b', [2, 2, 14, 14])})
acore = _round('#s', 4, 4, 12, 12); acore.update({'up': face('#t', [4, 4, 12, 12])})
def _prong(w_, u, v, h_):
    return {**_round('#n', u, v, u + w_, v + h_), 'up': face('#n', [8, 0, 8 + w_, w_])}
# a collar of gold, and the crystal in three lengths, each thinner than the one under it
model('dream_anchor', AN, [box([2, 0, 2], [14, 3, 14], afoot), box([4, 3, 4], [12, 11, 12], acore), box([5.5, 11, 5.5], [10.5, 12, 10.5], {**_round('#n', 0, 8, 5, 9), 'up': face('#n', [0, 10, 5, 15])}),
                           box([6.5, 12, 6.5], [9.5, 14, 9.5], _prong(3, 0, 2, 2)), box([7, 14, 7], [9, 16, 9], _prong(2, 0, 0, 2))])
w(f'{A}/blockstates/dream_anchor.json', {'variants': {'': {'model': f'{M}:block/dream_anchor'}}})
w(f'{A}/models/item/dream_anchor.json', {'parent': f'{M}:block/dream_anchor'})

SOUNDS.update({'block.dream_anchor.set': (['anchor_set'], False), 'block.dream_anchor.pull': (['anchor_pull'], False), 'dream.weaver': (['weaver_rank'], False),
               'dream.source.veil': (['source_veil'], False), 'dream.source.deeper': (['source_deeper'], False), 'item.nightmare_seed.rule': (['seed_rule'], False)})
