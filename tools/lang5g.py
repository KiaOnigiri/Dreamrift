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

entry('backwater', 'Quiet backwaters', 'Тихие заводи',
      'Where a stream widens and stands still, moon-glass posts ring the water. Nightmares do not come there: one that hunts you lets go at the edge. On some nights the Sandman stands on the still water with his sack.',
      'Там, где поток разливается и замирает, воду обступают столбы лунного стекла. Кошмары туда не заходят: тот, что гонится за тобой, отстаёт у края. В иные ночи на тихой воде стоит Песочник со своим мешком.')
entry('lighthouse', 'Lighthouses', 'Маяки',
      'A round pale tower under a roof of green copper, on an island of the middle reaches. Lay eight dreams in the hearth just inside its door and the lamp burns for three days, seen from afar by all. It writes the nearest places onto the moon compass of whoever lit it, the next lighthouse among them: so they lead up the streams like a chain. The one who lights it wakes inspired.',
      'Круглая светлая башня под крышей из зелёной меди, на острове в среднем течении. Положи восемь грёз в очаг сразу за её дверью, и лампа горит три дня, видная издалека всем. Она записывает ближайшие места на лунный компас зажёгшего, и следующий маяк тоже: так они ведут вверх по потокам цепью. Зажёгший просыпается с вдохновением.')
t('sonnik.dreamrift.lighthouse.note', 'Lighthouses you have lit: %s', 'Маяков зажжено тобой: %s')
entry('shoal', 'Shoals of the lost', 'Отмели потерянного',
      'A pale beach in the lower reaches, heaped with what others let fall. Go through a heap for what it holds; in time the stream fills it again. Half of the dreams lost by those who fell from the plane wash up here, for whoever comes first.',
      'Бледный берег в низовьях, заваленный тем, что обронили другие. Перебери груду и возьми, что в ней есть; со временем течение наполнит её снова. Половину грёз, потерянных теми, кто упал с плана, прибивает сюда, и достаются они первому пришедшему.')
entry('lost_trader', 'The trader of the lost', 'Торговец потерянным',
      'One of the Sandman\'s kind who stands on every shoal. What you throw or drop into the void of the plane comes to him. He shows it to no one but you, and sells it back for dreams: the rarer the thing, the more.',
      'Один из рода Песочника, стоит на каждой отмели. То, что ты бросил или уронил в пустоту плана, попадает к нему. Он не показывает это никому, кроме тебя, и продаёт обратно за грёзы: чем реже вещь, тем дороже.')
t('sonnik.dreamrift.lost_trader.note', 'Things of yours he holds now: %s', 'Твоих вещей у него сейчас: %s')
entry('reading_room', 'Reading rooms', 'Читальни',
      'Shelves standing in the open on an island of the middle reaches. One of them whispers. Listen, and a page you did not have writes itself into your book. Each room speaks to each dreamer once.',
      'Полки под открытым небом на острове в среднем течении. Одна из них шепчет. Прислушайся, и в твоей книге сама появится страница, которой не было. Каждая читальня говорит с каждым один раз.')
t('sonnik.dreamrift.reading_room.note', 'Reading rooms you have heard: %s', 'Читален выслушано: %s')
entry('mirror_lake', 'Mirror lakes', 'Зеркальные озёра',
      'Still water set into an island, and it will bear you. It has no bottom: under it lies the waking world. Look into it and you see what is below the island, as from a height. Move, and you are back on the bank.',
      'Неподвижная вода в острове, и она тебя держит. Дна у неё нет: под ней лежит явь. Загляни в неё и увидишь то, что под островом, как с высоты. Шевельнись, и ты снова на берегу.')
entry('starfall', 'Starfall', 'Звездопад',
      'One night in five the stars come down. All night dreams fall from the sky onto the plane: go to where one fell. The dream lodes of the plane give twice. In the waking world there are twice as many moths that night.',
      'Раз в пять ночей звёзды падают. Всю ночь на план с неба падают грёзы: иди туда, где упала. Залежи грёз на плане дают вдвое. В яви в такую ночь мотылей вдвое больше.')
entry('full_moon', 'Full moon', 'Полнолуние',
      'Under a full moon the streams run twice as fast, and the upper reaches are nearer. Moon glass anywhere on the plane glows and shows the hidden ways and caches near it, as a moon lantern would.',
      'В полнолуние потоки текут вдвое быстрее, и до верховий ближе. Лунное стекло по всему плану светится и выдаёт тайные тропы и тайники рядом с собой, как лунный фонарь.')
entry('new_moon', 'New moon', 'Новолуние',
      'With no moon the plane is darker and the nightmares are more and stronger, but each one leaves its trophy. Ripe onirite under the islands glitters and can be seen from afar.',
      'Без луны план темнее, кошмаров больше и они сильнее, зато каждый оставляет трофей. Зрелый онирит под островами искрит и виден издалека.')
entry('migration', 'The migration of whales', 'Миграция китов',
      'One night in seven the whales go through every part of the plane, not only their own ways. Each carries a garden on its back. Stand on a whale and pick with a bare hand: sleep grass, sleep fish, now and then a sapling. A garden gives six pickings a night.',
      'Раз в семь ночей киты идут через весь план, а не только своими путями. У каждого на спине сад. Встань на кита и собирай пустой рукой: сон-трава, сонная рыба, изредка саженец. Сад даёт шесть сборов за ночь.')
t('sonnik.dreamrift.migration.note', 'Pickings from the gardens: %s', 'Собрано в садах: %s')
entry('dream_storm', 'Dream storms', 'Буря снов',
      'When it thunders in the waking world, dreams are sewn together by two. Beyond your own places stand two islands out of the dream of another sleeper, joined to yours by bridges. If no one else sleeps, they come out of the dreams of beasts.',
      'Когда в яви гроза, сны сшиваются по два. За твоими местами встают два острова из сна другого спящего, и к ним ведут мосты. Если больше никто не спит, они приходят из снов зверей.')
entry('gathering', 'The gathering', 'Сбор',
      'When three sleep in one night, a sleeping village counting for three, a fair rises on the plane by the stream nearest to where all streams begin. The more sleepers, the more stalls. At the fair the Sandman opens his sack a step further than your standing with him, and asks a quarter less. It folds when the sleepers wake.',
      'Когда в одну ночь спят трое, а спящая деревня идёт за троих, на плане у потока, ближайшего к началу всех потоков, поднимается ярмарка. Чем больше спящих, тем больше лавок. На ярмарке Песочник открывает мешок на ступень дальше, чем ты у него заслужил, и просит на четверть меньше. Когда спящие просыпаются, она сворачивается.')

for key, en, ru in [
        ('block.lighthouse.light', 'A lighthouse is lit', 'Зажигается маяк'), ('block.whispering_shelf.whisper', 'A shelf whispers', 'Шепчет полка'),
        ('block.lost_heap.rummage', 'Someone goes through a heap', 'Кто-то перебирает груду'), ('block.mirror_water.look', 'Mirror water rings', 'Звенит зеркальная вода'),
        ('plane.star_fall', 'A star falls', 'Падает звезда'), ('plane.fair_rise', 'A fair rises', 'Поднимается ярмарка'),
        ('entity.sky_whale.garden', 'A garden is picked', 'Собирают сад'), ('plane.night_turn', 'The night turns', 'Ночь меняется')]:
    t(f'subtitles.{M}.{key}', en, ru)
