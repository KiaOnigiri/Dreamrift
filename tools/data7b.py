# The data of the seventh stage, second part: the loom of dreams and what comes off it. Run from gen_data.py after data7.py.
B8 = f'{M}:block/'
tag('items', M, 'crosses_layers', [f'{M}:dream_vial', f'{M}:nightmare_seed', f'{M}:dream_spindle', f'{M}:dreamer_needle', f'{M}:raw_onirite', f'{M}:mature_onirite', f'{M}:reinforced_onirite',
                                   f'{M}:dream_key', f'{M}:dreamer_amulet', f'{M}:sleep_thread', f'{M}:viewing_mirror', f'{M}:moon_compass', f'{M}:memory_fastener', f'{M}:dream_globe',
                                   f'{M}:companion_collar', f'{M}:eater_fang', f'{M}:dream_anchor', f'{M}:dream_loom'])
tag('items', M, 'stays_in_dreams', [f'{M}:dream', f'{M}:dreamer_workbench', f'{M}:dreamstone_pickaxe', f'{M}:dreamer_chalk', f'{M}:interpreter_monocle', f'{M}:moon_lantern', f'{M}:moon_spool',
                                    f'{M}:cloud_boots', f'{M}:waypost', f'{M}:raft', f'{M}:dreamer_rod', f'{M}:garden_bed', f'{M}:lighthouse_fire', f'{M}:first_dream', f'{M}:letter_bottle',
                                    f'{M}:woven_island', f'{M}:dream_snare', f'{M}:false_floor', f'{M}:dream_loop', f'{M}:guardian_post'])
tag('blocks', M, 'woven_things', [f'{M}:dream_snare', f'{M}:false_floor', f'{M}:dream_loop', f'{M}:guardian_post'])
tag('blocks', 'minecraft', 'mineable/axe', [f'{M}:dreamer_headboard', f'{M}:spinning_wheel', f'{M}:interpreter_table', f'{M}:music_box', f'{M}:sleep_log', f'{M}:sleep_planks', f'{M}:sleep_bed',
                                           f'{M}:order_board', f'{M}:dream_mail', f'{M}:dreamer_workbench', f'{M}:waypost', f'{M}:twin_chest', f'{M}:dream_loom', f'{M}:guardian_post'])
tag('blocks', 'minecraft', 'mineable/pickaxe', [f'{M}:stone_bed', f'{M}:dreamstone', f'{M}:alarm_clock', f'{M}:moth_lantern', f'{M}:dream_lode',
    f'{M}:moon_basin', f'{M}:dream_still', f'{M}:bed_leash', f'{M}:night_light', f'{M}:sleep_trap', f'{M}:terror_trophy', f'{M}:shifting_brick', f'{M}:onirite_ore', f'{M}:rain_well',
    f'{M}:plane_cache', f'{M}:oniric_forge', f'{M}:gnawed_dreamstone', f'{M}:eater_trophy', f'{M}:belly_seam', f'{M}:dream_anchor', f'{M}:false_floor'])
for b in ['dream_loom', 'dream_snare', 'false_floor', 'dream_loop', 'guardian_post']:
    block_self(b)

# the loom is made awake, round the heart of the Eater; everything else is woven on it, in the dream, out of what the plane gives
shaped('dream_loom', [' H ', 'OLO', ' D '], {'H': f'{M}:eater_heart', 'O': f'{M}:mature_onirite', 'L': 'minecraft:loom', 'D': f'#{M}:dreams'}, 'dream_loom')
station('woven_island', 'loom', [(f'{M}:dreamstone', 16), (f'{M}:cloud_wool', 8), (f'{M}:dream', 16)], 'woven_island', 1, 200)
station('dream_snare', 'loom', [(f'{M}:cloud_wool', 2), (f'{M}:dream', 6)], 'dream_snare', 2, 80)
station('false_floor', 'loom', [(f'{M}:dreamstone', 4), (f'{M}:dream', 6)], 'false_floor', 4, 80)
station('dream_loop', 'loom', [(f'{M}:moon_glass', 1), (f'{M}:raw_onirite', 1), (f'{M}:dream', 8)], 'dream_loop', 1, 120)
station('guardian_post', 'loom', [(f'{M}:sleep_log', 2), (f'{M}:nightmare_trophy', 1), (f'{M}:dream', 16)], 'guardian_post', 1, 200)

# the loom: a foot, two cheeks that rise at the back, the roll of finished cloth in front with its end hanging down, the warp climbing from it to
# the beam behind, the batten and the shuttle lying on it, two treadles, and in the middle of the beam the heart. Every picture is the loom seen
# from that side, one to one: front, back, side (the front to the left) and top; what is left over is on dream_loom_parts.
_LOOMPIC = {'north': '#front', 'south': '#back', 'west': '#side', 'east': '#side', 'up': '#top', 'down': '#wood'}
def _solid(a, b, sides='north south west east up down', **own):
    f = {d: face(_LOOMPIC[d], seen(d, a, b)) for d in sides.split()}
    f.update({k: face('#parts', v) for k, v in own.items()})
    return box(a, b, f)
def _slope(el):
    el['rotation'] = {'origin': [8, 10.5, 3], 'axis': 'x', 'angle': -22.5}
    return el
def _batten():
    return _slope(box([2, 10.5, 7], [14, 12.5, 8], {'north': face('#parts', [0, 8, 12, 10]), 'south': face('#parts', [0, 8, 12, 10]), 'up': face('#parts', [0, 8, 12, 9])}))
def _shuttle():
    return _slope(box([8, 10.5, 4.5], [12, 11.5, 6.5], {'up': face('#parts', [0, 10, 4, 12]), **{d: face('#parts', [0, 12, 4, 13]) for d in ('north', 'south')}, **{d: face('#parts', [4, 12, 6, 13]) for d in ('west', 'east')}}))
def _treadle(x, y):
    return box([x, y, 2], [x + 3, y + 1, 9], {'north': face('#parts', [12, 8, 15, 9]), 'up': face('#parts', [12, 8, 15, 15]), 'down': face('#parts', [12, 8, 15, 15]),
                                              'west': face('#parts', [5, 14, 12, 15]), 'east': face('#parts', [5, 14, 12, 15])})
def _loom(name, on):
    """on: while it works, what moves (the batten, the shuttle, the treadles) is left out of it: client/render/StationRenderers draws that"""
    els = [_solid([0, 0, 0], [16, 2, 16], 'north south west east down')]
    els[0]['faces']['up'] = face('#wood', [0, 0, 16, 16])
    for x in (0, 14):
        els += [_solid([x, 2, 1], [x + 2, 10, 15], 'north south west east up'), _solid([x, 10, 11], [x + 2, 16, 14], 'north south west east up')]
    els += [_solid([2, 13, 11.5], [14, 15, 13.5], 'north south'),                                                             # the beam
            _solid([2, 8, 1], [14, 11, 4], 'north up', down=[0, 5, 12, 8], south=[0, 5, 12, 8], west=[12, 5, 15, 8], east=[12, 5, 15, 8]),
            box([3, 4, 1.5], [13, 8, 1.5], {'north': face('#front', seen('north', [3, 4, 1.5], [13, 8, 1.5])), 'south': face('#front', seen('north', [3, 4, 1.5], [13, 8, 1.5], True))}),
            _slope(box([2, 10.5, 3], [14, 10.5, 14], {'up': face('#top', [2, 3, 14, 14]), 'down': face('#top', [2, 3, 14, 14])})),
            box([2, 2, 12.5], [14, 13, 12.5], {'south': face('#back', seen('south', [2, 2, 12.5], [14, 13, 12.5])), 'north': face('#back', seen('south', [2, 2, 12.5], [14, 13, 12.5], True))}),
            box([5.5, 11, 10.5], [10.5, 16, 14.5], {'north': face('#parts', [0, 0, 5, 5]), 'south': face('#parts', [5, 0, 0, 5]), 'west': face('#parts', [5, 0, 9, 5]), 'east': face('#parts', [9, 0, 5, 5]),
                                                    'up': face('#parts', [9, 0, 14, 4]), 'down': face('#parts', [9, 4, 14, 0])})]
    els[5]['faces'].update({d: face('#top', [2, 12, 14, 14]) for d in ('up', 'down')})
    if not on:
        els += [_batten(), _shuttle(), _treadle(4, 2), _treadle(9, 2)]
    p = B8 + 'dream_loom'
    model(name, {'side': p + '_side', 'top': p + ('_top_on' if on else '_top'), 'front': p + '_front', 'back': p + '_back', 'parts': p + ('_parts_on' if on else '_parts'), 'wood': B8 + 'sleep_planks', 'particle': B8 + 'sleep_planks'}, els)
_loom('dream_loom', False); _loom('dream_loom_on', True)
for _n, _e in (('batten', _batten()), ('shuttle', _shuttle()), ('treadle', _treadle(4, 2))):
    model('dream_loom_' + _n, {'parts': B8 + 'dream_loom_parts_on', 'particle': B8 + 'sleep_planks'}, [_e])
w(f'{A}/textures/block/dream_loom_top_on.png.mcmeta', {'animation': {'frametime': 4}})
facing_states('dream_loom', {'working=false': 'dream_loom', 'working=true': 'dream_loom_on'})
w(f'{A}/models/item/dream_loom.json', {'parent': f'{M}:block/dream_loom'})

# what lies on the ground: threads a hair above it
def _flat(name, tex, a, b):
    model(name, {'t': B8 + tex, 'particle': B8 + tex}, [box([a, 0.25, a], [b, 0.25, b], {'up': face('#t', [a, a, b, b]), 'down': face('#t', [a, a, b, b])})])
_flat('dream_snare', 'dream_snare', 0, 16); _flat('dream_snare_sprung', 'dream_snare_sprung', 0, 16); _flat('dream_loop', 'dream_loop', 1, 15)
w(f'{A}/blockstates/dream_snare.json', {'variants': {'sprung=false': {'model': B8 + 'dream_snare'}, 'sprung=true': {'model': B8 + 'dream_snare_sprung'}}})
w(f'{A}/blockstates/dream_loop.json', {'variants': {'': {'model': B8 + 'dream_loop'}}})
w(f'{A}/models/item/dream_snare.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': B8 + 'dream_snare_sprung'}})
w(f'{A}/models/item/dream_loop.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': B8 + 'dream_loop'}})
# the false floor: stone of dreams, and when it has given way, nothing
w(f'{A}/models/block/false_floor.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': B8 + 'false_floor'}})
w(f'{A}/models/block/false_floor_open.json', {'textures': {'particle': B8 + 'false_floor'}})
w(f'{A}/blockstates/false_floor.json', {'variants': {'open=false': {'model': B8 + 'false_floor'}, 'open=true': {'model': B8 + 'false_floor_open'}}})
w(f'{A}/models/item/false_floor.json', {'parent': f'{M}:block/false_floor'})
# the post: a foot, a stake, and the knot on top
PT = {'p': B8 + 'guardian_post', 'particle': B8 + 'guardian_post'}
def _ring(u0, v0, u1, v1):
    return {d: face('#p', [u0, v0, u1, v1]) for d in ('north', 'south', 'east', 'west')}
pfoot = _ring(0, 14, 6, 16); pfoot.update({'up': face('#p', [8, 8, 14, 14]), 'down': face('#p', [8, 8, 14, 14])})
pstake = _ring(0, 0, 3, 10)
pknot = _ring(4, 0, 8, 2); pknot.update({'up': face('#p', [4, 3, 8, 7]), 'down': face('#p', [4, 3, 8, 7])})
pknob = _ring(9, 0, 11, 1); pknob.update({'up': face('#p', [9, 1, 11, 3])})
def _ribbon(a, b, u):
    side = 'north' if a[2] == b[2] else 'west'
    other = {'north': 'south', 'west': 'east'}[side]
    return box(a, b, {side: face('#p', [u, 0, u + 2, 7]), other: face('#p', [u + 2, 0, u, 7])})
# two ends of ribbon hang from the knot, one longer
model('guardian_post', PT, [box([5, 0, 5], [11, 2, 11], pfoot), box([6.5, 2, 6.5], [9.5, 12, 9.5], pstake), box([6, 12, 6], [10, 14, 10], pknot), box([7, 14, 7], [9, 15, 9], pknob),
                            _ribbon([9.7, 5, 6.5], [9.7, 12, 8.5], 12), _ribbon([7.5, 6, 6.3], [9.5, 13, 6.3], 14)])
w(f'{A}/blockstates/guardian_post.json', {'variants': {'': {'model': B8 + 'guardian_post'}}})
w(f'{A}/models/item/guardian_post.json', {'parent': f'{M}:block/guardian_post'})
imodel('woven_island')
w(f'{D}/{M}/loot_tables/entities/woven_guardian.json', {'type': 'minecraft:entity', 'pools': []})

SOUNDS.update({'block.dream_loom.work': (['loom_work_1', 'loom_work_2'], False), 'block.dream_loom.set': (['loom_set'], False), 'item.woven_island.woven': (['isle_woven'], False),
               'block.dream_snare.snaps': (['snare_snaps'], False), 'block.dream_loop.turns': (['loop_turns'], False), 'block.false_floor.gives': (['floor_gives'], False),
               'entity.woven_guardian.wakes': (['guardian_wakes'], False), 'entity.woven_guardian.strikes': (['guardian_strikes'], False), 'entity.woven_guardian.hurt': (['guardian_hurt'], False),
               'entity.woven_guardian.falls': (['guardian_falls'], False)})

# the blow of a woven guardian: the same on every difficulty
w(f'{D}/{M}/damage_type/woven_guardian.json', {'message_id': f'{M}.woven_guardian', 'exhaustion': 0.1, 'scaling': 'never'})
