# One deed for each of the two that stand guard by night. The game grants them from guard/night. Run from gen_data.py after data9.py.
for _d, _icon in (('moonflower_shot', 'moonflower'), ('spindle_held', 'sentinel_spindle')):
    _deed(_d, 'root', f'{M}:{_icon}', f'advancement.{M}.{_d}.title', f'advancement.{M}.{_d}.desc', 'task', {'done': {'trigger': 'minecraft:impossible'}})
