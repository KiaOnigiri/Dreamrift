# The deeds of the owl and of the hollow guard, on the tab of the way itself. The game grants them (guard/watch). Run from gen_data.py after data9.py.
for _d, _parent, _icon, _en, _ru, _den, _dru in [
        ('stone_owl', 'rank_1', 'stone_owl', 'Whooo Goes There?', 'Сова, открывай!', 'Have a stone owl warn you of an enemy', 'Узнайте о враге от каменной совы'),
        ('hollow_guard', 'stone_owl', 'watch_candle', 'Nobody Home', 'Никого нет дома', "Light a watchman's candle in an empty helmet", 'Зажгите караульную свечу в пустом шлеме')]:
    t(f'advancement.{M}.{_d}.title', _en, _ru)
    t(f'advancement.{M}.{_d}.desc', _den, _dru)
    _deed(_d, _parent, f'{M}:{_icon}', f'advancement.{M}.{_d}.title', f'advancement.{M}.{_d}.desc', 'task', {'done': {'trigger': 'minecraft:impossible'}})
