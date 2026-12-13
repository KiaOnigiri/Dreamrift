# The words of the constellations. Run from gen_data.py after lang5i.py.
t(f'screen.{M}.constellations', 'Constellations', 'Созвездия')
t(f'screen.{M}.constellations.hint', 'Stars to spend: %s. Light them in order: the n-th star of a constellation costs n. Touch the next star.',
  'Звёзд в запасе: %s. Зажигай по порядку: звезда номер n стоит n звёзд. Нажми на следующую.')
t(f'screen.{M}.star.lit', 'Lit', 'Горит')
t(f'screen.{M}.star.later', 'Earlier stars first', 'Сначала предыдущие')
t(f'screen.{M}.star.cost', 'Costs stars: %s', 'Стоит звёзд: %s')
for key, en, ru in [('wanderer', 'The Wanderer', 'Странник'), ('interpreter', 'The Interpreter', 'Толкователь'), ('guardian', 'The Guardian', 'Страж')]:
    t(f'constellation.{M}.{key}', en, ru)
for key, en, ru, text_en, text_ru in [
        ('wanderer.1', 'Long flight', 'Долгий полёт', 'In your own dream you fly twice as long.', 'В своём сне летаешь вдвое дольше.'),
        ('wanderer.2', 'Against the stream', 'Против течения', 'Walking against a stream, you are not carried back.', 'Когда идёшь против потока, он тебя не сносит.'),
        ('wanderer.3', 'Long thread', 'Длинная нить', 'The spool weaves a bridge twice as long: 32 blocks.', 'Катушка ткёт мост вдвое длиннее: до 32 блоков.'),
        ('wanderer.4', 'Light step', 'Лёгкий шаг', 'On the plane you leap higher and further.', 'На плане прыгаешь выше и дальше.'),
        ('wanderer.5', 'Whale call', 'Зов кита', 'Once a sleep: crouch, touch a stream with an empty hand, and a whale carries you over.',
         'Раз за сон: присев, тронь поток пустой рукой, и кит перевезёт.'),
        ('interpreter.1', 'Rich lodes', 'Щедрые залежи', 'Lodes of dreams give a fifth more.', 'Залежи грёз дают на пятую часть больше.'),
        ('interpreter.2', 'Deep vial', 'Глубокий фиал', 'A vial in your hands holds 96 dreams, not 64.', 'Фиал в твоих руках вмещает 96 грёз вместо 64.'),
        ('interpreter.3', 'Two scraps', 'Два обрывка', 'The interpreter’s table needs two scraps, not three.', 'Столу толкователя хватает двух обрывков вместо трёх.'),
        ('interpreter.4', 'A fisher’s patience', 'Терпение рыбака', 'On a stream the bite comes twice as soon.', 'На потоке клюёт вдвое быстрее.'),
        ('interpreter.5', 'Sight through stone', 'Взгляд сквозь камень', 'Onirite near you shows through dreamstone.', 'Онирит рядом виден сквозь дрёмокамень.'),
        ('guardian.1', 'Master of the dream', 'Хозяин сна', 'In your own dream you strike harder.', 'В своём сне ты бьёшь сильнее.'),
        ('guardian.2', 'Light sleep', 'Чуткий сон', 'A stranger in your dream shows through walls the moment they come in.', 'Чужак в твоём сне виден сквозь стены сразу, как вошёл.'),
        ('guardian.3', 'Half the loss', 'Половина потери', 'Falling or dying on the plane takes half the dreams of that sleep, not all.',
         'Упав с плана или погибнув там, теряешь половину грёз сна, а не все.'),
        ('guardian.4', 'Quiet tread', 'Тихая поступь', 'A wandering nightmare notices you from half as far.', 'Блуждающий кошмар замечает тебя с вдвое меньшего расстояния.'),
        ('guardian.5', 'Quick morning', 'Быстрое утро', 'Weariness passes twice as fast.', 'Разбитость проходит вдвое быстрее.')]:
    t(f'star.{M}.{key}', en, ru)
    t(f'star.{M}.{key}.text', text_en, text_ru)
for key, en, ru in [
        ('star.atlas', 'A star for the constellations: five more kinds of places dreamt through', 'Звезда для созвездий: пройдено ещё пять видов снов мест'),
        ('star.fragments', 'A star for the constellations: ten more kinds of scraps in the dream book', 'Звезда для созвездий: в «Соннике» ещё десять видов обрывков'),
        ('star.orders', 'A star for the constellations: three orders of the Sandman in one night', 'Звезда для созвездий: три заказа Песочника за одну ночь'),
        ('star.nightmare', 'A star for the constellations: the first nightmare beaten tonight', 'Звезда для созвездий: первый кошмар, побеждённый за эту ночь'),
        ('star.lighthouse', 'A star for the constellations: the first lighthouse lit in this stretch of the plane', 'Звезда для созвездий: первый маяк, зажжённый в этой части плана'),
        ('star.zone', 'A star for the constellations: you have come further up the streams than ever before', 'Звезда для созвездий: ты зашёл вверх по потокам дальше, чем когда-либо'),
        ('star.boss', 'A star for the constellations: the Night Terror is beaten', 'Звезда для созвездий: Ночной кошмар побеждён'),
        ('star.lit', 'A star is lit: %s, in the constellation %s', 'Зажжена звезда «%s» в созвездии «%s»'),
        ('whale.called', 'A whale answers. It lies at the bank: step onto its back', 'Кит откликнулся. Он стоит у берега: ступи ему на спину'),
        ('whale.nowhere', 'No whale comes: that way there is no other bank near enough to swim to', 'Кит не идёт: в ту сторону нет другого берега, до которого он доплыл бы'),
        ('whale.called_already', 'You have called a whale already in this sleep', 'За этот сон ты уже звал кита')]:
    t(f'message.{M}.{key}', en, ru)
entry('constellations', 'Constellations', 'Созвездия',
      'Deeds earn stars: every five new kinds of places dreamt through, every ten new kinds of scraps, three orders of the Sandman in one night, the first nightmare beaten in a night, the first lighthouse lit in each stretch of the plane, each stretch of the plane reached for the first time, each great foe beaten. A marker sticks out over the top of this book with the count of your stars: touch it, and the right-hand page shows three constellations of five stars each. They are lit in order, and the n-th costs n stars.',
      'За дела дают звёзды: за каждые пять новых видов снов мест, за каждые десять новых видов обрывков, за три заказа Песочника за одну ночь, за первый побеждённый за ночь кошмар, за первый маяк, зажжённый в каждой части плана, за каждую часть плана, куда ты дошёл впервые, за каждого большого врага. Над верхним краем этой книги торчит закладка со счётом твоих звёзд: нажми на неё, и правая страница покажет три созвездия по пять звёзд. Их зажигают по порядку, и звезда номер n стоит n звёзд.')
t('sonnik.dreamrift.constellations.note', 'Stars earned: %s. Stars lit: %s', 'Заработано звёзд: %s. Зажжено: %s')
for key, en, ru in [('dream.star_earned', 'A star falls into your hands', 'В руки падает звезда'), ('dream.star_lit', 'A star is lit', 'Зажигается звезда')]:
    t(f'subtitles.{M}.{key}', en, ru)
