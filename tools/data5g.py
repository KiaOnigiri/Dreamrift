# The data of the fifth stage, fifth part, first half: the places of the plane and its nights. Run from gen_data.py after data5f.py.
# what a heap of the lost holds: mostly the small things anyone lets fall, now and then something worth the walk
gift('lost_heap', [pool([
    item(f'{M}:dream', [count(1, 3)], 26), item('minecraft:string', [count(1, 3)], 10), item('minecraft:stick', [count(1, 4)], 8), item('minecraft:bone', [count(1, 2)], 6),
    item('minecraft:bowl', None, 5), item('minecraft:glass_bottle', None, 6), item('minecraft:candle', [count(1, 2)], 6), item('minecraft:book', None, 5), item('minecraft:paper', [count(1, 3)], 5),
    item('minecraft:leather_boots', [{'function': 'minecraft:set_damage', 'damage': {'type': 'minecraft:uniform', 'min': 0.15, 'max': 0.7}}], 4),
    item('minecraft:flower_pot', None, 3), item('minecraft:feather', [count(1, 3)], 5), item(f'{M}:tangled_thread', None, 4), item(f'{M}:cloud_wool', [count(1, 3)], 5),
    item(f'{M}:sleepy_sand', [count(1, 2)], 5), item(f'{M}:sonnik_page', None, 3), item('minecraft:clock', None, 1), item('minecraft:compass', None, 1), item('minecraft:name_tag', None, 1),
    item('minecraft:spyglass', None, 1), item(f'{M}:moon_glass', None, 2)])])

SOUNDS.update({
    'block.lighthouse.light': (['lighthouse_light'], False), 'block.whispering_shelf.whisper': (['shelf_whisper'], False), 'block.lost_heap.rummage': (['heap_rummage'], False),
    'block.mirror_water.look': (['mirror_look'], False), 'plane.star_fall': (['star_fall'], False), 'plane.fair_rise': (['fair_rise'], False),
    'entity.sky_whale.garden': (['garden_pick'], False), 'plane.night_turn': (['night_turn'], False)})

# ---------------------------------------------------------------- models
# the hearth at the foot of a lighthouse: stone with a grated mouth on every side, dark or burning
for name, side in [('lighthouse_hearth', 'lighthouse_hearth'), ('lighthouse_hearth_lit', 'lighthouse_hearth_lit')]:
    w(f'{A}/models/block/{name}.json', {'parent': 'minecraft:block/cube_column', 'render_type': 'minecraft:cutout', 'textures': {'end': B + 'dreamstone', 'side': B + side}})
w(f'{A}/blockstates/lighthouse_hearth.json', {'variants': {'lit=false': {'model': B + 'lighthouse_hearth'}, 'lit=true': {'model': B + 'lighthouse_hearth_lit'}}})
# its lamp: a cage of sleep wood about a great lens
for name, glass in [('lighthouse_lamp', 'lighthouse_lamp'), ('lighthouse_lamp_lit', 'lighthouse_lamp_lit')]:
    model(name, {'glass': B + glass, 'frame': B + 'sleep_log', 'particle': B + glass}, [
        box([3, 1, 3], [13, 15, 13], {**sides('#glass', [3, 1, 13, 15]), 'up': face('#glass', [3, 3, 13, 13]), 'down': face('#glass', [3, 3, 13, 13])}),
        box([1, 0, 1], [15, 1, 15], {**sides('#frame', [1, 15, 15, 16]), 'up': face('#frame', [1, 1, 15, 15]), 'down': face('#frame', [1, 1, 15, 15])}),
        box([1, 15, 1], [15, 16, 15], {**sides('#frame', [1, 0, 15, 1]), 'up': face('#frame', [1, 1, 15, 15]), 'down': face('#frame', [1, 1, 15, 15])})],
        cutout=False, extra={'render_type': 'minecraft:translucent'})
w(f'{A}/blockstates/lighthouse_lamp.json', {'variants': {'lit=false': {'model': B + 'lighthouse_lamp'}, 'lit=true': {'model': B + 'lighthouse_lamp_lit'}}})
# the whispering shelf of a reading room
w(f'{A}/models/block/whispering_shelf.json', {'parent': 'minecraft:block/cube_column', 'textures': {'end': B + 'sleep_planks', 'side': B + 'whispering_shelf'}})
w(f'{A}/blockstates/whispering_shelf.json', {'variants': {'': {'model': B + 'whispering_shelf'}}})
# the water of a mirror lake: it lies a little below the bank
model('mirror_water', {'top': B + 'mirror_water', 'particle': B + 'mirror_water'}, [
    box([0, 0, 0], [16, 14, 16], {**{d: face('#top', [0, 2, 16, 16], d) for d in ('north', 'south', 'east', 'west')}, 'up': face('#top'), 'down': face('#top', None, 'down')})],
    cutout=False, extra={'render_type': 'minecraft:translucent'})
w(f'{A}/blockstates/mirror_water.json', {'variants': {'': {'model': B + 'mirror_water'}}})
# the heaps of a shoal of the lost: rags, a crate, pots, a trunk; gone through, the same thing lies open and darker
def heap(name, tex, boxes):
    model(name, {'t': B + tex, 'particle': B + tex}, [
        box(a, b, {'north': face('#t', [a[0], 16 - b[1], b[0], 16 - a[1]]), 'south': face('#t', [16 - b[0], 16 - b[1], 16 - a[0], 16 - a[1]]),
                   'east': face('#t', [a[2], 16 - b[1], b[2], 16 - a[1]]), 'west': face('#t', [16 - b[2], 16 - b[1], 16 - a[2], 16 - a[1]]),
                   'up': face('#t', [a[0], a[2], b[0], b[2]]), 'down': face('#t', [a[0], a[2], b[0], b[2]])}) for a, b in boxes])
HEAPS = {
    0: ('lost_rags', [([2, 0, 2], [14, 3, 14]), ([4, 3, 3], [13, 6, 12]), ([5, 6, 5], [11, 8, 10])]),
    1: ('lost_crate', [([2, 0, 3], [13, 9, 13]), ([11, 0, 1], [15, 2, 5]), ([1, 0, 13], [8, 1, 15])]),
    2: ('lost_pots', [([2, 0, 2], [7, 6, 7]), ([9, 0, 3], [14, 8, 8]), ([5, 0, 9], [11, 5, 15]), ([3, 6, 3], [6, 7, 6]), ([10, 8, 4], [13, 9, 7])]),
    3: ('lost_trunk', [([1, 0, 3], [15, 7, 13]), ([1, 7, 3], [15, 9, 13]), ([7, 4, 2.4], [9, 8, 3])])}
states = {}
for kind, (tex, boxes) in HEAPS.items():
    heap(f'lost_heap_{kind}', tex, boxes)
    heap(f'lost_heap_{kind}_empty', tex + '_empty', boxes)
    states[f'kind={kind},full=true'] = {'model': B + f'lost_heap_{kind}'}
    states[f'kind={kind},full=false'] = {'model': B + f'lost_heap_{kind}_empty'}
w(f'{A}/blockstates/lost_heap.json', {'variants': states})
