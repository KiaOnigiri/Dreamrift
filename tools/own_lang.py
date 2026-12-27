# The words of a number of one's own and of the wing beyond the hundredth: names, what is heard, what is said. English and Russian side by side. Run from gen_data.py after hotel_lang.py, in its names.
for n, en, ru in [
        ('own_key', 'Key without a Number', 'Ключ без номера'), ('own_key.of', 'Key to Own Number %s', 'Ключ от своего номера %s'),
        ('own_key_second', 'Second Key', 'Второй ключ'), ('own_key_second.of', 'Second Key to Number %s', 'Второй ключ от номера %s'),
        ('own_plate', 'Plate of Own Number', 'Табличка своего номера'), ('own_plate.of', 'Plate of Own Number %s', 'Табличка своего номера %s')]:
    ti(n, en, ru)
t(f'tooltip.{M}.own_key_second', 'Owner: %s', 'Хозяин: %s')
for n, en, ru in [('own_shell', 'Bare Wall', 'Голая стена'), ('own_door', 'Door of Own Number', 'Дверь своего номера'), ('own_window', 'Brass-Framed Window', 'Окно в латунной раме')]:
    tb(n, en, ru)
t(f'entity.{M}.own_plate', 'Plate of Own Number', 'Табличка своего номера')

# ---------------------------------------------------------------- what is heard
for _l in '''
block.own_door.gives | Key turns in own door | Ключ поворачивается в своей двери
block.own_door.stuck | Key does not turn | Ключ не поворачивается
block.own_door.open | Own door opens | Своя дверь открывается
block.own_door.shut | Own door closes | Своя дверь закрывается
block.own_plate.settle | Plate settles into the door | Табличка приживается к двери
block.own_plate.hang | Plate knocks against the door | Табличка стучит о дверь
ambient.own.furniture | Furniture is moved | Двигают мебель
ambient.own.thrown | Guest is thrown out | Гостя выбрасывает за дверь
'''.strip().split('\n'):
    _k, _e, _r = _l.split(' | ')
    t(f'subtitles.{M}.{_k}', _e, _r)

# ---------------------------------------------------------------- what is said: a refusal right after a touch that would seem broken without it, and the Porter behind his desk
for _l in '''
not_yours | This is somebody else's plate | Это чужая табличка
not_here | The plate cannot hang here | Здесь табличку не повесить
taken | This door has a plate already | На этой двери уже есть табличка
enough | No more own doors are allowed | Больше своих дверей нельзя
wrong_key | The key does not fit | Ключ не подходит
stuck | The key does not turn | Ключ не поворачивается
fresh | The plate has not settled yet | Табличка ещё не прижилась
day | This door only opens at night | Эта дверь открывается только ночью
served | The staff door opens once a night | Служебный ход открывается раз за ночь
blow | The key does not turn right after a blow | Сразу после удара ключ не поворачивается
'''.strip().split('\n'):
    _k, _e, _r = _l.split(' | ')
    t(f'message.{M}.own.{_k}', _e, _r)
for k, en, ru in [
        ('porter.own.offer', 'This key has no number. Which one shall I write down?', 'У этого ключа нет номера. Какой записать?'),
        ('porter.own.given', 'Number %s is yours. The plate goes on any door.', 'Номер %s ваш. Табличку можно повесить на любую дверь.'),
        ('porter.own.renumbered', 'Your number is %s now.', 'Теперь ваш номер %s.'),
        ('porter.own.door', 'These doors never got a number. Put one up at home, and the other one farther off.', 'Для этих дверей номера не нашлось. Одну поставьте у себя, а другую подальше.'),
        ('porter.own.larger', 'It will be ready before you come.', 'К вашему приходу всё будет готово.')]:
    t(f'hotel.{M}.{k}', en, ru)
for k, en, ru in [
        ('own', 'Own number', 'Свой номер'), ('own.title', 'No. %s: %s', '№ %s: %s'), ('own.size.room', 'room', 'комната'), ('own.size.suite', 'suite', 'люкс'), ('own.size.penthouse', 'penthouse', 'пентхаус'),
        ('own.ask', 'Your number', 'Ваш номер'), ('own.ask.take', 'Take it', 'Взять'), ('own.ask.later', 'Later', 'Позже'), ('own.ask.any', 'Any from 1 to 9999', 'Любой от 1 до 9999'),
        ('own.ask.free', 'No. %s is free', '№ %s свободен'), ('own.ask.taken', 'No. %s is taken', '№ %s занят'), ('own.ask.yours', 'No. %s is yours', '№ %s ваш'), ('own.ask.none', 'There is no No. %s in the house', '№ %s в отеле нет'),
        ('own.larger', 'Make larger', 'Расширить'), ('own.larger.to', '%s, %s. Tips: %s, dreams: %s', '%s, %s. Чаевые: %s, грёзы: %s'),
        ('own.plate', 'One more', 'Ещё одна'), ('own.plate.about', 'Plate for one more door', 'Табличка ещё на одну дверь'),
        ('own.second', 'Second', 'Второй'), ('own.second.about', 'Second key, for a friend. It can be taken back here', 'Второй ключ, для друга. Отозвать его можно здесь'),
        ('own.key', 'New', 'Новый'), ('own.key.about', 'A new key for you. The old one stops working', 'Новый ключ для вас. Старый перестанет подходить'),
        ('own.renumber', 'Another', 'Другой'), ('own.renumber.about', 'Another number. Everything inside stays as it is', 'Другой номер. Всё внутри останется как есть'),
        ('own.doors', 'Own doors', 'Свои двери'), ('own.keys', 'Second keys', 'Вторые ключи'), ('own.of', '%s/%s', '%s/%s'), ('own.where', '%s: %s, %s, %s', '%s: %s, %s, %s'),
        ('own.world.overworld', 'Overworld', 'Верхний мир'), ('own.world.the_nether', 'Nether', 'Незер'), ('own.world.the_end', 'The End', 'Край'),
        ('own.unhang', 'Take the plate off?', 'Снять табличку?'), ('own.revoke', 'Take the key back?', 'Отозвать ключ?'), ('own.unused', 'not used yet', 'ещё не использован'),
        ('own.staff', 'Staff door', 'Служебный ход'), ('own.staff.here', 'The door you came by', 'Дверь, в которую вы вошли'),
        ('own.fresh', 'The plate settles overnight', 'Табличка приживается за ночь')]:
    t(f'screen.{M}.{k}', en, ru)
for k, en, ru in [('on', 'Own numbers are enabled. On this server: %s', 'Свои номера включены. На сервере: %s'), ('off', 'Own numbers are disabled. On this server: %s', 'Свои номера отключены. На сервере: %s'),
                  ('line', 'No. %s, %s, %s: %s %s %s', '№ %s, %s, %s: %s %s %s')]:
    t(f'command.{M}.ownrooms.{k}', en, ru)

# ---- and the wing
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'own_lang2.py'), encoding='utf-8').read())
