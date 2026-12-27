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
