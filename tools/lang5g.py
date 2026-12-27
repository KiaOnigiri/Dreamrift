# The words of the places of the plane and of its nights. Run from gen_data.py after lang5f.py.
t(f'block.{M}.lighthouse_hearth', 'Lighthouse Hearth', 'Очаг маяка')
t(f'block.{M}.lighthouse_lamp', 'Lighthouse Lamp', 'Лампа маяка')
t(f'block.{M}.whispering_shelf', 'Whispering Shelf', 'Шепчущая полка')
t(f'block.{M}.mirror_water', 'Mirror Water', 'Зеркальная вода')
t(f'block.{M}.lost_heap', 'Heap of the Lost', 'Груда потерянного')
t(f'entity.{M}.lost_trader', 'Trader of the Lost', 'Торговец потерянным')
for key, en, ru in [
        ('lighthouse.cost', 'The hearth wants %s dreams', 'Очагу нужно %s грёз'),
        ('lighthouse.burning', 'This lighthouse is burning already', 'Этот маяк уже горит'),
        ('lighthouse.lit', 'The lighthouse is lit. Places written onto your moon compass: %s', 'Маяк зажжён. На лунный компас записано мест: %s'),
        ('reading.read', 'You have read all this room had for you', 'Ты уже прочёл всё, что было в этой читальне для тебя'),
        ('reading.full', 'Your book knows it all. The shelf gives you a loose page', 'Твоя книга знает всё. Полка отдаёт тебе вырванную страницу'),
        ('shoal.empty', 'This heap has been gone through. Something will wash up again', 'Эту груду уже перебрали. Что-нибудь ещё прибьёт течением'),
        ('lost_trader.nothing', 'He has nothing of yours', 'У него нет ничего твоего'),
        ('order.lighthouse', 'Light a lighthouse', 'Зажги маяк'),
        ('compass.post', 'The compass leads to: %s', 'Компас ведёт к: %s'),
        ('storm.sewn', 'The storm has sewn dreams together: islands of %s stand in yours tonight', 'Буря сшила сны: этой ночью в твоём сне стоят острова игрока %s'),
        ('storm.sewn_creatures', 'The storm has sewn dreams together: islands out of the dreams of beasts stand in yours tonight', 'Буря сшила сны: этой ночью в твоём сне стоят острова из снов зверей'),
        ('night.starfall', 'A night of falling stars: dreams fall from the sky all over the plane, and the lodes give twice',
         'Звездопад: по всему плану с неба падают грёзы, а залежи грёз дают вдвое'),
        ('night.full_moon', 'The moon is full: the streams run twice as fast, and moon glass shows what is hidden',
         'Полнолуние: потоки текут вдвое быстрее, а лунное стекло выдаёт спрятанное'),
        ('night.new_moon', 'There is no moon: more nightmares walk, and stronger, and each leaves a trophy. Ripe onirite can be seen from afar',
         'Новолуние: кошмаров больше, они сильнее, и каждый оставляет трофей. Зрелый онирит виден издалека'),
        ('night.migration', 'The whales are migrating: they come through every part of the plane, with gardens on their backs',
         'Миграция китов: они идут через весь план, и на спинах у них сады'),
        ('night.dream_storm', 'A storm in the waking world: tonight dreams are sewn together by two', 'В яви гроза: этой ночью сны сшиваются по два'),
        ('night.gathering', 'Many sleep tonight: a fair has risen on the plane, near where all the streams begin',
         'Этой ночью спят многие: на плане поднялась ярмарка, там, откуда расходятся потоки')]:
    t(f'message.{M}.{key}', en, ru)
for key, en, ru in [('lighthouse', 'Lighthouse', 'Маяк'), ('reading', 'Reading room', 'Читальня'), ('lake', 'Mirror lake', 'Зеркальное озеро'), ('shoal', 'Shoal of the lost', 'Отмель потерянного'),
                    ('shop', "Sandman's stall", 'Лавка Песочника'), ('backwater', 'Quiet backwater', 'Тихая заводь'), ('rapids', 'Rapids', 'Пороги')]:
    t(f'place.{M}.{key}', en, ru)

t('sonnik.dreamrift.lighthouse.note', 'Lighthouses you have lit: %s', 'Маяков зажжено тобой: %s')
t('sonnik.dreamrift.lost_trader.note', 'Things of yours he holds now: %s', 'Твоих вещей у него сейчас: %s')
t('sonnik.dreamrift.reading_room.note', 'Reading rooms you have heard: %s', 'Читален выслушано: %s')
t('sonnik.dreamrift.migration.note', 'Pickings from the gardens: %s', 'Собрано в садах: %s')

for key, en, ru in [
        ('block.lighthouse.light', 'A lighthouse is lit', 'Зажигается маяк'), ('block.whispering_shelf.whisper', 'A shelf whispers', 'Шепчет полка'),
        ('block.lost_heap.rummage', 'Someone goes through a heap', 'Кто-то перебирает груду'), ('block.mirror_water.look', 'Mirror water rings', 'Звенит зеркальная вода'),
        ('plane.star_fall', 'A star falls', 'Падает звезда'), ('plane.fair_rise', 'A fair rises', 'Поднимается ярмарка'),
        ('entity.sky_whale.garden', 'A garden is picked', 'Собирают сад'), ('plane.night_turn', 'The night turns', 'Ночь меняется')]:
    t(f'subtitles.{M}.{key}', en, ru)
