# The deeds of the guards that are found, on the tab of the way itself. The game grants them (guard/strange). Run from gen_data.py after guard_watch_deeds.py.
for _d, _parent, _icon, _en, _ru, _den, _dru in [
        ('wrong_address', 'stone_owl', 'nowhere_door', 'Wrong Address', 'Вам не сюда', 'Send a monster through a door to nowhere', 'Отправьте чудовище через дверь в никуда')]:
    t(f'advancement.{M}.{_d}.title', _en, _ru)
    t(f'advancement.{M}.{_d}.desc', _den, _dru)
    _deed(_d, _parent, f'{M}:{_icon}', f'advancement.{M}.{_d}.title', f'advancement.{M}.{_d}.desc', 'task', {'done': {'trigger': 'minecraft:impossible'}})
