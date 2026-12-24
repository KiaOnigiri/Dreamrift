# The data of the fifth stage, fifth part, third piece: another's memory, the pages of the story about the plane, the last pier and the first dream.
tag('items', M, 'stays_in_dreams', [f'{M}:dream', f'{M}:dreamer_workbench', f'{M}:dreamstone_pickaxe', f'{M}:dreamer_chalk', f'{M}:interpreter_monocle', f'{M}:moon_lantern', f'{M}:moon_spool',
                                    f'{M}:cloud_boots', f'{M}:waypost', f'{M}:raft', f'{M}:dreamer_rod', f'{M}:garden_bed', f'{M}:lighthouse_fire', f'{M}:first_dream'])
block_self('first_dream')
# what the knot of another's memory still holds: dreams, onirite, and something of the plane's own
gift('maze_heart', [pool([item(f'{M}:dream', [count(8, 12)])]), pool([item(f'{M}:raw_onirite')]),
                    pool([item(f'{M}:moon_glass', [count(1, 2)], 3), item(f'{M}:sonnik_page', None, 2), item(f'{M}:dream_thread', [count(1, 2)], 2)])])

SOUNDS.update({
    'plane.maze_enter': (['maze_enter'], False), 'plane.maze_whisper': (['maze_whisper1', 'maze_whisper2', 'maze_whisper3'], False), 'plane.maze_stir': (['maze_stir'], False),
    'plane.maze_shift': (['maze_shift'], False), 'plane.maze_heart': (['maze_heart'], False), 'dream.page_found': (['page_found'], False), 'dream.story_whole': (['story_whole'], False),
    'plane.veil_turn': (['veil_turn'], False), 'plane.first_bridge': (['first_bridge'], False), 'entity.first_dreamer.speak': (['dreamer_speak1', 'dreamer_speak2'], False),
    'entity.first_dreamer.gift': (['first_gift'], False)})

# ---------------------------------------------------------------- models
# a seam drawn tight is a block of woven thread; undone, loose threads hang where it was
w(f'{A}/models/block/memory_seam.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': B + 'memory_seam'}})
STRANDS = [(2, 7), (5, 10), (8, 5), (11, 9), (13, 3), (4, 13), (10, 14), (14, 12), (7, 1)]
model('memory_seam_open', {'thread': B + 'memory_thread', 'particle': B + 'memory_thread'},
      [box([x, 0, z], [x + 1, 16, z + 1], sides('#thread', [(x * 5 + z) % 16, 0, (x * 5 + z) % 16 + 1, 16])) for x, z in STRANDS], extra={'ambientocclusion': False})
w(f'{A}/blockstates/memory_seam.json', {'variants': {'open=false': {'model': B + 'memory_seam'}, 'open=true': {'model': B + 'memory_seam_open'}}})
# the knot: a ball of thread twenty-two wide on a slab. Each of its four blocks is a quarter of it, and this quarter has the middle of the ball at its south-east corner.
# The ball is laid in slices, each of two boxes crossed so that its corners are cut; its picture is thirty-two wide: what is seen from before (columns 0 to 15, from the
# ground up), from above and from below (columns 16 to 31)
def _knot():
    k, els = '#knot', [box([0, 0, 0], [16, 4, 16], {'north': face('#base', [0, 12, 16, 16]), 'west': face('#base', [0, 12, 16, 16]), 'up': face('#base', [0, 0, 16, 16]), 'down': face('#base', [0, 0, 16, 16], 'down')})]
    slices = [(4, 6, 6), (6, 8, 8), (8, 11, 10), (11, 18, 11), (18, 21, 10), (21, 23, 8), (23, 25, 6), (25, 26, 3)]
    for y0, y1, wide in slices:
        cut = 16 - int(round(wide * 0.72))
        for x0, z0 in ((16 - wide, cut), (cut, 16 - wide)):
            rows = [(32 - y1) / 2, (32 - y0) / 2]
            f = {'north': face(k, [x0 / 2, rows[0], 8, rows[1]]), 'west': face(k, [z0 / 2, rows[0], 8, rows[1]])}
            # (turned about for the north side: there the middle of the ball is on the left)
            f['north']['uv'] = [8, rows[0], x0 / 2, rows[1]]
            if y0 >= 11:
                f['up'] = face(k, [(16 + x0) / 2, z0 / 2, 16, 8])
            else:
                f['down'] = face(k, [(16 + x0) / 2, 16, 16, (16 + z0) / 2])
            els.append(box([x0, y0, z0], [16, y1, 16], f))
    model('memory_heart', {'base': B + 'memory_heart_base', 'knot': B + 'memory_heart_knot', 'particle': B + 'memory_thread'}, els, extra={'ambientocclusion': False})
_knot()
w(f'{A}/blockstates/memory_heart.json', {'variants': {f'facing={d}': {'model': B + 'memory_heart', **({'y': ROT[d]} if ROT[d] else {})} for d in ROT}})
# the reading stand: a foot, a post, a sloping board, and the pages on it
SLOPE = {'origin': [8, 12, 8], 'axis': 'x', 'angle': -22.5}
model('first_lectern', {'wood': B + 'first_lectern', 'book': B + 'first_lectern_book', 'particle': B + 'first_lectern'}, [
    box([2, 0, 2], [14, 2, 14], {**sides('#wood', [2, 14, 14, 16]), 'up': face('#wood', [2, 2, 14, 14]), 'down': face('#wood', [2, 2, 14, 14], 'down')}),
    box([6, 2, 6], [10, 11, 10], sides('#wood', [6, 5, 10, 14])),
    {**box([1, 11, 2], [15, 13, 14], {**sides('#wood', [1, 0, 15, 2]), 'up': face('#wood', [1, 2, 15, 14]), 'down': face('#wood', [1, 2, 15, 14])}), 'rotation': SLOPE},
    {**box([2, 13, 3], [14, 14, 13], {'north': face('#book', [2, 13, 14, 14]), 'south': face('#book', [2, 13, 14, 14]), 'east': face('#book', [3, 14, 13, 15]), 'west': face('#book', [3, 14, 13, 15]), 'up': face('#book', [2, 3, 14, 13])}), 'rotation': SLOPE}])
w(f'{A}/blockstates/first_lectern.json', {'variants': {f'facing={d}': {'model': B + 'first_lectern', **({'y': ROT[d]} if ROT[d] else {})} for d in ROT}})
# the first dream: a cup of old gold on four short feet, and a light standing over it
els = [box([4, 2, 4], [12, 4, 12], {**sides('#base', [4, 12, 12, 14]), 'up': face('#base', [4, 4, 12, 12]), 'down': face('#base', [4, 4, 12, 12])})]
for x in (4, 10):
    for z in (4, 10):
        els.append(box([x, 0, z], [x + 2, 2, z + 2], {**sides('#base', [x, 14, x + 2, 16]), 'down': face('#base', [x, z, x + 2, z + 2], 'down')}))
els.append(box([5, 5.5, 5], [11, 11.5, 11], {**sides('#orb', [0, 0, 6, 6]), 'up': face('#orb', [0, 0, 6, 6]), 'down': face('#orb', [0, 0, 6, 6])}))
els.append(box([6, 6.5, 6], [10, 10.5, 10], {**sides('#core', [0, 0, 4, 4]), 'up': face('#core', [0, 0, 4, 4]), 'down': face('#core', [0, 0, 4, 4])}))
model('first_dream', {'base': B + 'first_dream_base', 'orb': B + 'first_dream_orb', 'core': B + 'first_dream_core', 'particle': B + 'first_dream_base'}, els, cutout=False,
      extra={'render_type': 'minecraft:translucent', 'ambientocclusion': False})
w(f'{A}/blockstates/first_dream.json', {'variants': {'': {'model': B + 'first_dream'}}})
imodel('first_dream')
