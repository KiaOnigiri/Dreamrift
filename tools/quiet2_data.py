# The second part of the quiet hour: what one can make and hold of it, and its sounds. Pictures: quiet_tex.py, quiet_mobs.py. Run from quiet_data.py, by the same words.
# ---------------------------------------------------------------- five minutes more, and the book of watches
imodel('quiet_logbook')
shapeless('quiet_logbook', ['minecraft:book', 'minecraft:feather', f'{M}:quiet_silver_hour'], 'quiet_logbook')
_Q2 = {'quiet.ticks_back': 'quiet_ticks_back'}
SOUNDS.update({k: ([v], False) for k, v in _Q2.items()})
