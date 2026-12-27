# One deed for each of the two things that have to be kept for a night. The game grants them from guard/kept. Run from gen_data.py after guard_strange_deeds.py.
for _d, _icon in (('star_kept', 'fallen_star'), ('nectar_kept', 'one_night_nectar')):
    _deed(_d, 'root', f'{M}:{_icon}', f'advancement.{M}.{_d}.title', f'advancement.{M}.{_d}.desc', 'task', {'done': {'trigger': 'minecraft:impossible'}})
