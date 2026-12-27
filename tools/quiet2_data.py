# The second part of the quiet hour: what one can make and hold of it, and its sounds. Pictures: quiet_tex.py, quiet_mobs.py. Run from quiet_data.py, by the same words.
# ---------------------------------------------------------------- five minutes more, and the book of watches
imodel('quiet_logbook')
shapeless('quiet_logbook', ['minecraft:book', 'minecraft:feather', f'{M}:quiet_silver_hour'], 'quiet_logbook')
_Q2 = {'quiet.ticks_back': 'quiet_ticks_back'}
SOUNDS.update({k: ([v], False) for k, v in _Q2.items()})

# ---------------------------------------------------------------- the plush giant
imodel('quiet_plush_giant')
_add_tag('items', M, 'guards', [f'{M}:quiet_plush_giant'])
_add_tag('entity_types', M, 'guards', [f'{M}:quiet_plush_giant'])
_Q2 = {'quiet.golem.nod': 'quiet_iron_nods', 'quiet.golem.groan': 'quiet_iron_groans1', 'quiet.golem.turn': 'quiet_iron_turns1', 'quiet.golem.rust': 'quiet_rusts1', 'quiet.golem.polish': 'quiet_polishes1',
    'entity.quiet_plush_giant.sigh': 'quiet_plush_sighs1', 'entity.quiet_plush_giant.seam': 'quiet_plush_seams1', 'entity.quiet_plush_giant.hug': 'quiet_plush_hugs1', 'entity.quiet_plush_giant.step': 'quiet_plush_steps1'}
SOUNDS.update({k: ([v], False) for k, v in _Q2.items()})


# ---------------------------------------------------------------- he under the sculk, and his heart
imodel('quiet_sleeping_heart')
_faces = lambda tex, sides, uv=None, **k: {d: {'texture': tex, **({'uv': uv} if uv else {}), **k} for d in sides}
def _rib(x, z):
    """A rib at one of the corners: it stands, bends over what lies between them, and ends."""
    a, b = (2, 4) if x < 0 else (12, 14), (2, 4) if z < 0 else (12, 14)
    c, d = (3, 6) if x < 0 else (10, 13), (3, 6) if z < 0 else (10, 13)
    post = {f: {'texture': '#ribs', 'uv': [u, 3, u + 2, 13]} for f, u in (('north', 0), ('east', 2), ('south', 4), ('west', 6))}
    bend = {**{f: {'texture': '#ribs', 'uv': [u, 0, u + 3, 2]} for f, u in (('north', 8), ('east', 11), ('south', 10), ('west', 12))}, 'up': {'texture': '#ribs', 'uv': [9, 4, 12, 7]}, 'down': {'texture': '#ribs', 'uv': [8, 9, 11, 12]}}
    return [{'from': [a[0], 2, b[0]], 'to': [a[1], 12, b[1]], 'faces': {**post, 'up': {'texture': '#ribs', 'uv': [9, 4, 11, 6]}}}, {'from': [c[0], 12, d[0]], 'to': [c[1], 14, d[1]], 'faces': bend}]
w(f'{A}/models/block/quiet_sleeping_heart.json', {'parent': 'minecraft:block/block', 'ambientocclusion': False, 'textures': {'particle': 'minecraft:block/sculk', 'sculk': 'minecraft:block/sculk', 'ribs': f'{M}:block/quiet_heart_ribs'}, 'elements': [
    {'from': [1, 0, 1], 'to': [15, 3, 15], 'faces': {**_faces('#sculk', ('north', 'south', 'west', 'east'), [1, 13, 15, 16]), 'up': {'texture': '#sculk', 'uv': [1, 1, 15, 15]}, 'down': {'texture': '#sculk', 'uv': [1, 1, 15, 15], 'cullface': 'down'}}},
    *[e for x in (-1, 1) for z in (-1, 1) for e in _rib(x, z)]]})
w(f'{A}/blockstates/quiet_sleeping_heart.json', {'variants': {'': {'model': f'{M}:block/quiet_sleeping_heart'}}})
block_self('quiet_sleeping_heart')
_add_tag('blocks', 'minecraft', 'mineable/hoe', [f'{M}:quiet_sleeping_heart'])
_Q2 = {'quiet.warden.breath': 'quiet_warden_breath1', 'quiet.warden.turn': 'quiet_warden_turns1', 'quiet.warden.purr': 'quiet_warden_purrs1', 'quiet.warden.sink': 'quiet_warden_sinks',
    'block.quiet_sleeping_heart.beat': 'quiet_heart_beats1', 'block.quiet_sleeping_heart.sleep': 'quiet_heart_sleeps', 'block.quiet_sleeping_heart.wake': 'quiet_heart_wakes'}
SOUNDS.update({k: ([v], False) for k, v in _Q2.items()})
