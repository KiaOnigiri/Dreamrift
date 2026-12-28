# The words of the stone owl and the hollow guard. Run from gen_data.py after night_lang.py.
t(f'block.{M}.stone_owl', 'Stone Owl', 'Каменная сова')
t(f'item.{M}.watch_candle', "Watchman's Candle", 'Караульная свеча')
t(f'entity.{M}.hollow_guard', 'Hollow Guard', 'Пустой латник')
t(f'entity.{M}.guard_arrow', 'Arrow', 'Стрела')
for _k in ('stone_owl.elsewhere', 'stone_owl.monsters', 'stone_owl.strangers', 'watch_candle.elsewhere', 'watch_candle.helmet', 'hollow_guard.monsters', 'hollow_guard.strangers', 'hollow_guard.no_pvp',
           'hollow_guard.follows', 'hollow_guard.stays'):
    t(f'message.{M}.{_k}', '', '')                                                          # (what they say stands in lang14.py)
for _k in ('stone_owl.not_yours', 'hollow_guard.not_yours'):
    t(f'message.{M}.{_k}', '%s', '%s')
for _k, _en, _ru in [
        ('block.stone_owl.hoot', 'Stone Owl hoots', 'Ухает каменная сова'), ('block.stone_owl.hoot_dream', 'An owl hoots in the waking world', 'Наяву ухает сова'),
        ('block.stone_owl.turn', 'Stone turns on stone', 'Поворачивается камень'), ('block.stone_owl.ruffle', 'Stone Owl ruffles its feathers', 'Каменная сова встряхивается'),
        ('entity.hollow_guard.rise', 'Hollow Guard gets up', 'Пустой латник встаёт'), ('entity.hollow_guard.sink', 'Hollow Guard comes to rest', 'Пустой латник замирает'),
        ('entity.hollow_guard.step', 'Footsteps', 'Шаги'), ('entity.hollow_guard.stir', 'Hollow Guard rattles', 'Лязгает пустой латник'),
        ('entity.hollow_guard.hurt', 'Hollow Guard is struck', 'Пустой латник получает удар'), ('entity.hollow_guard.fall', 'Hollow Guard falls apart', 'Пустой латник рассыпается'),
        ('entity.hollow_guard.push', 'Hollow Guard shoves', 'Пустой латник толкает'), ('entity.hollow_guard.far', 'Iron clangs in the waking world', 'Наяву лязгает железо'),
        ('item.watch_candle.light', 'Candle is lit', 'Зажигается свеча'), ('item.watch_candle.snuff', 'Candle goes out', 'Гаснет свеча')]:
    t(f'subtitles.{M}.{_k}', _en, _ru)
