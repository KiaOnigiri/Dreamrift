# The data of the fifth stage, fifth part, second half: the ruins of forgotten dreams, the riddles of the oddities, the garden of one's own dream, the order for two.
tag('items', M, 'stays_in_dreams', [f'{M}:dream', f'{M}:dreamer_workbench', f'{M}:dreamstone_pickaxe', f'{M}:dreamer_chalk', f'{M}:interpreter_monocle', f'{M}:moon_lantern', f'{M}:moon_spool',
                                    f'{M}:cloud_boots', f'{M}:waypost', f'{M}:raft', f'{M}:dreamer_rod', f'{M}:garden_bed', f'{M}:lighthouse_fire'])
tag('blocks', 'minecraft', 'mineable/shovel', [f'{M}:garden_bed'])
w(f'{D}/{M}/tags/entity_types/rare_dreams.json', {'replace': False, 'values': [f'minecraft:{n}' for n in (
    'axolotl', 'panda', 'fox', 'ocelot', 'parrot', 'turtle', 'dolphin', 'allay', 'mooshroom', 'polar_bear', 'goat', 'frog', 'camel', 'sniffer', 'strider')]})
block_self('garden_bed')
station('garden_bed', 'workbench', [(f'{M}:dreamstone', 1), (f'{M}:cloud_wool', 1), (f'{M}:sleep_grass', 1)], 'garden_bed', 1, 80)

# the weak nightmare of a ruin: dreams, and nothing else
entity_loot('weak_nightmare', [pool([item(f'{M}:dream', [count(2, 4)])])])
# what a riddle of the oddities hides
gift('riddle_cache', [pool([item(f'{M}:dream', [count(6, 10)])]), pool([item(f'{M}:moon_glass', None, 3), item(f'{M}:cloud_wool', [count(2, 3)], 3), item(f'{M}:sonnik_page', None, 2)])])

SOUNDS.update({
    'plane.ruin_enter': (['ruin_enter'], False), 'plane.riddle_step': (['riddle_step'], False), 'plane.riddle_wrong': (['riddle_wrong'], False),
    'plane.riddle_solved': (['riddle_solved'], False), 'dream.garden_grow': (['garden_grow'], False)})

# ---------------------------------------------------------------- models
# a door without walls: two posts, a lintel, and the moon over it
def _post(u, v0):
    return {'north': face('#frame', [u, v0, u + 2, 16]), 'south': face('#frame', [u, v0, u + 2, 16]), 'east': face('#post', [0, v0, 4, 16]), 'west': face('#post', [0, v0, 4, 16])}
POSTS = [box([0, 0, 6], [2, 16, 10], _post(0, 0) | {'up': face('#frame', [0, 6, 2, 10]), 'down': face('#frame', [0, 6, 2, 10])}),
         box([14, 0, 6], [16, 16, 10], _post(14, 0) | {'up': face('#frame', [14, 6, 16, 10]), 'down': face('#frame', [14, 6, 16, 10])})]
model('riddle_door_lower', {'frame': B + 'riddle_frame', 'post': B + 'riddle_post', 'particle': B + 'riddle_frame'}, POSTS)
for phase in range(4):
    model(f'riddle_door_upper_{phase}', {'frame': B + 'riddle_frame', 'post': B + 'riddle_post', 'moon': B + f'riddle_moon_{phase}', 'particle': B + 'riddle_frame'}, [
        box([0, 0, 6], [2, 12, 10], _post(0, 4)), box([14, 0, 6], [16, 12, 10], _post(14, 4)),
        box([0, 12, 6], [16, 16, 10], {'north': face('#moon', [0, 6, 16, 10]), 'south': face('#moon', [0, 6, 16, 10]), 'east': face('#post', [8, 0, 12, 4]), 'west': face('#post', [8, 0, 12, 4]),
                                       'up': face('#frame', [0, 6, 16, 10]), 'down': face('#frame', [0, 6, 16, 10])}),
        # the moon itself, standing on the lintel
        box([4, 16, 7.5], [12, 24, 8.5], {'north': face('#moon', [4, 0, 12, 6]), 'south': face('#moon', [4, 0, 12, 6])})])
states = {}
for phase in range(4):
    for axis, y in (('x', 0), ('z', 90)):
        states[f'phase={phase},axis={axis},half=lower'] = {'model': B + 'riddle_door_lower', **({'y': y} if y else {})}
        states[f'phase={phase},axis={axis},half=upper'] = {'model': B + f'riddle_door_upper_{phase}', **({'y': y} if y else {})}
w(f'{A}/blockstates/riddle_door.json', {'variants': states})
# the moon dial: a short pillar with a wide table, the four moons round its face
model('moon_dial', {'side': B + 'riddle_frame', 'top': B + 'moon_dial_top', 'particle': B + 'riddle_frame'}, [
    box([3, 0, 3], [13, 10, 13], sides('#side', [3, 6, 13, 16]) | {'down': face('#side', [3, 3, 13, 13])}),
    box([1, 10, 1], [15, 13, 15], sides('#side', [1, 0, 15, 3]) | {'up': face('#top', [0, 0, 16, 16]), 'down': face('#side', [1, 1, 15, 15])})])
w(f'{A}/blockstates/moon_dial.json', {'variants': {'': {'model': B + 'moon_dial'}}})
# a garden bed
w(f'{A}/models/block/garden_bed.json', {'parent': 'minecraft:block/cube_bottom_top', 'textures': {'top': B + 'garden_bed_top', 'side': B + 'garden_bed_side', 'bottom': B + 'dreamstone'}})
w(f'{A}/blockstates/garden_bed.json', {'variants': {'': {'model': B + 'garden_bed'}}})
w(f'{A}/models/item/garden_bed.json', {'parent': B + 'garden_bed'})
imodel('lighthouse_fire')
