# One deed for each of the two stranger guards. The game grants them from guard/strange. Run from gen_data.py after guard_night_deeds.py.
for _d, _icon in (('shadow_struck', 'shadow_pin'), ('story_heard', 'storyteller')):
    _deed(_d, 'root', f'{M}:{_icon}', f'advancement.{M}.{_d}.title', f'advancement.{M}.{_d}.desc', 'task', {'done': {'trigger': 'minecraft:impossible'}})
