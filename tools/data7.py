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
aneedle = _round('#n', 0, 0, 4, 10); aneedle.update({'up': face('#n', [0, 0, 4, 4])})
atip = _round('#n', 4, 0, 6, 6); atip.update({'up': face('#n', [4, 0, 6, 2])})
model('dream_anchor', AN, [box([2, 0, 2], [14, 3, 14], afoot), box([4, 3, 4], [12, 11, 12], acore), box([6.5, 11, 6.5], [9.5, 14, 9.5], aneedle), box([7.25, 14, 7.25], [8.75, 16, 8.75], atip)])
w(f'{A}/blockstates/dream_anchor.json', {'variants': {'': {'model': f'{M}:block/dream_anchor'}}})
w(f'{A}/models/item/dream_anchor.json', {'parent': f'{M}:block/dream_anchor'})

SOUNDS.update({'block.dream_anchor.set': (['anchor_set'], False), 'block.dream_anchor.pull': (['anchor_pull'], False), 'dream.weaver': (['weaver_rank'], False),
               'dream.source.veil': (['source_veil'], False), 'dream.source.deeper': (['source_deeper'], False), 'item.nightmare_seed.rule': (['seed_rule'], False)})
