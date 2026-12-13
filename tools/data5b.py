# The data of the fifth stage, second part: the bed of sleep wood, what is heard on the plane. Run from gen_data.py after data5.py.
tag('blocks', 'minecraft', 'beds', [f'{M}:sleep_bed'])
tag('items', 'minecraft', 'beds', [f'{M}:sleep_bed'])
w(f'{D}/{M}/loot_tables/blocks/sleep_bed.json', {'type': 'minecraft:block', 'pools': [pool([item(f'{M}:sleep_bed')], conditions=[
    {'condition': 'minecraft:block_state_property', 'block': f'{M}:sleep_bed', 'properties': {'part': 'head'}}])]})
shaped('sleep_bed', ['WWW', 'PPP'], {'W': f'{M}:cloud_wool', 'P': f'{M}:sleep_planks'}, 'sleep_bed')

SOUNDS.update({'ambient.rift_ragged': (['rift_ragged'], False), 'ambient.plane': (['plane_ambient'], True), 'music.plane_bells': (['plane_bells1', 'plane_bells2', 'plane_bells3'], False)})

# the bed: a frame of sleep wood on four short legs, a mattress of cloud wool, a blanket the colour of the plane's sky
PL, WOOL, TOPH, TOPF, SIDE, ENDF = '#planks', '#wool', '#top_head', '#top_foot', '#side', '#end'
def bed_tex():
    return {'planks': f'{M}:block/sleep_planks', 'wool': f'{M}:block/cloud_wool', 'top_head': f'{M}:block/sleep_bed_head', 'top_foot': f'{M}:block/sleep_bed_foot',
            'side': f'{M}:block/sleep_bed_side', 'end': f'{M}:block/sleep_bed_end', 'particle': f'{M}:block/sleep_planks'}
def wood(a, b):
    return box(a, b, {d: face(PL) for d in ('north', 'south', 'east', 'west', 'up', 'down')})
def bed_part(head, dz=0):
    """One half of the bed as it stands facing north: the head lies towards north (low z), the foot towards south."""
    els = []
    z0, z1 = dz, dz + 16
    legs_z = (z0, z0 + 3) if head else (z1 - 3, z1)
    for x0 in (0, 13):
        els.append(wood([x0, 0, legs_z[0]], [x0 + 3, 3, legs_z[1]]))
    els.append(wood([0, 3, z0], [16, 6, z1]))
    if head:
        # the mattress with the pillow end, and the carved headboard
        els.append(box([1, 6, z0 + 1], [15, 9, z1], {'up': face(TOPH, [1, 1, 15, 16]), 'east': face(WOOL, [0, 7, 15, 10]), 'west': face(WOOL, [1, 7, 16, 10]), 'north': face(WOOL, [1, 7, 15, 10])}))
        els.append(box([2, 9, z0 + 2], [14, 10.5, z0 + 7], {'up': face(WOOL, [2, 2, 14, 7]), 'north': face(WOOL, [2, 0, 14, 1.5]), 'south': face(WOOL, [2, 0, 14, 1.5]),
                                                            'east': face(WOOL, [0, 0, 5, 1.5]), 'west': face(WOOL, [0, 0, 5, 1.5])}))
        els.append(box([0, 6, z0], [16, 15, z0 + 1], {'north': face(ENDF, [0, 1, 16, 10]), 'south': face(ENDF, [0, 1, 16, 10]), 'up': face(PL, [0, 0, 16, 1]),
                                                      'east': face(PL, [0, 1, 1, 10]), 'west': face(PL, [15, 1, 16, 10])}))
    else:
        # the blanket, folded back at the top, and a low footboard
        els.append(box([1, 6, z0], [15, 9, z1 - 1], {'up': face(TOPF, [1, 0, 15, 15]), 'east': face(SIDE, [1, 7, 16, 10]), 'west': face(SIDE, [0, 7, 15, 10])}))
        els.append(box([0.5, 6, z0 + 4], [15.5, 9.5, z1 - 1], {'up': face(TOPF, [0.5, 4, 15.5, 15]), 'east': face(SIDE, [1, 6.5, 12, 10]), 'west': face(SIDE, [4, 6.5, 15, 10]),
                                                               'north': face(SIDE, [0.5, 6.5, 15.5, 10])}))
        els.append(box([0, 6, z1 - 1], [16, 11, z1], {'north': face(ENDF, [0, 5, 16, 10]), 'south': face(ENDF, [0, 5, 16, 10]), 'up': face(PL, [0, 0, 16, 1]),
                                                      'east': face(PL, [0, 5, 1, 10]), 'west': face(PL, [15, 5, 16, 10])}))
    return els
w(f'{A}/models/block/sleep_bed_head.json', {'parent': 'minecraft:block/block', 'textures': bed_tex(), 'elements': bed_part(True)})
w(f'{A}/models/block/sleep_bed_foot.json', {'parent': 'minecraft:block/block', 'textures': bed_tex(), 'elements': bed_part(False)})
w(f'{A}/blockstates/sleep_bed.json', {'variants': {f'facing={d},part={part}': {'model': f'{M}:block/sleep_bed_{part}', 'y': ROT[d]} for d in ROT for part in ('head', 'foot')}})
# in the hand it is the whole bed, both halves
w(f'{A}/models/item/sleep_bed.json', {'parent': 'minecraft:block/block', 'textures': bed_tex(), 'elements': bed_part(True, -8) + bed_part(False, 8),
    'display': {'gui': {'rotation': [30, 160, 0], 'translation': [0, 2, 0], 'scale': [0.5, 0.5, 0.5]},
                'ground': {'rotation': [0, 0, 0], 'translation': [0, 3, 0], 'scale': [0.25, 0.25, 0.25]},
                'fixed': {'rotation': [270, 0, 0], 'translation': [0, 0, -2], 'scale': [0.42, 0.42, 0.42]},
                'thirdperson_righthand': {'rotation': [30, 160, 0], 'translation': [0, 3, -2], 'scale': [0.23, 0.23, 0.23]},
                'firstperson_righthand': {'rotation': [30, 160, 0], 'translation': [0, 3, 0], 'scale': [0.23, 0.23, 0.23]}}})
