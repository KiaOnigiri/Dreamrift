# The words of the fifth stage, first part. Run from gen_data.py after lang4.py.
item('unfinished_needle', 'Unfinished Needle', 'Незаконченная игла', 'Draw scraps of dreams through its eye at a workbench: ten kinds of creature, no two alike.', 'Продень в ушко обрывки снов на верстаке: десять видов мобов, без повторов.')
t('item.dreamrift.unfinished_needle.count', 'Dreams threaded: %s of %s', 'Вдето снов: %s из %s')
item('dreamer_needle', "Dreamer's Needle", 'Игла сновидца', 'At the edge of your own dream, hold to tear it open onto the common plane: %s seconds and %s dreams. It is not used up.',
     'У края своего сна удерживай, чтобы прорвать его на общий план: %s секунд и %s грёз. Не расходуется.')
item('raw_onirite', 'Raw Onirite', 'Сырой онирит', 'It passes between the layers by itself. Sleep a whole sleep with it in your pocket, and one crystal ripens.', 'Сам проходит между слоями. Проспи с ним в кармане целый сон, и один кристалл дозреет.')
item('mature_onirite', 'Ripe Onirite', 'Зрелый онирит', 'Binds the layers. Carried through a beaten nightmare, it hardens.', 'Связывает слои. Пронесённый через побеждённый кошмар, становится усиленным.')
item('reinforced_onirite', 'Reinforced Onirite', 'Усиленный онирит', 'Ripe onirite that has been through a beaten nightmare.', 'Зрелый онирит, прошедший через побеждённый кошмар.')
for name, en, ru in [('sleep_log', 'Sleep Wood Log', 'Бревно сонного дерева'), ('sleep_planks', 'Sleep Wood Planks', 'Доски сонного дерева'), ('sleep_leaves', 'Sleep Wood Leaves', 'Листва сонного дерева'),
                     ('sleep_sapling', 'Sleep Wood Sapling', 'Саженец сонного дерева'), ('moon_glass', 'Moon Glass', 'Лунное стекло'), ('shifting_brick', 'Shifting Brick', 'Зыбкий кирпич'),
                     ('onirite_ore', 'Onirite', 'Онирит'), ('rain_well', 'Well of Rising Rain', 'Колодец обратного дождя')]:
    t(f'block.{M}.{name}', en, ru)
t(f'entity.{M}.rift', 'Rift', 'Разлом')

t('message.dreamrift.needle.not_own', 'The needle tears only the edge of your own dream', 'Игла рвёт только край собственного сна')
t('message.dreamrift.needle.nightmare', 'Not while the nightmare holds this dream', 'Не раньше, чем кошмар отпустит этот сон')
t('message.dreamrift.needle.not_edge', 'Go to the edge of the dream', 'Подойди к краю сна')
t('message.dreamrift.needle.no_dreams', 'The breach costs %s dreams', 'Прорыв стоит %s грёз')
t('message.dreamrift.needle.working', 'The edge is giving: %s%%', 'Край поддаётся: %s%%')
t('message.dreamrift.needle.failed', 'The edge closed again', 'Край снова сомкнулся')
t('message.dreamrift.plane.first', 'Beyond the edge of your dream lies the common plane. You are a Walker now.', 'За краем твоего сна лежит общий план. Теперь ты Ходок.')
t('message.dreamrift.rift.own', 'Your own dream, %2$s. Step in to return to it', 'Твой собственный сон, %2$s. Шагни, чтобы вернуться в него')
t('message.dreamrift.rift.of', 'The dream of %s, %s', 'Сон: %s, %s')
t('message.dreamrift.rift.back', 'The way back to the plane', 'Обратный путь на план')
t('message.dreamrift.rift.spindle', 'Into the dream of another one steps with the spindle in hand', 'В чужой сон шагают с веретеном в руке')
t('message.dreamrift.rift.thrown', 'The dreamer has woken. You are back on the plane', 'Хозяин сна проснулся. Ты снова на плане')
t('message.dreamrift.rift.quiet', 'quiet', 'тихий')
t('message.dreamrift.rift.ragged', 'ragged: a nightmare', 'рваный: там кошмар')
t('message.dreamrift.rift.sealed', 'sealed with threads', 'затянут нитями')
t('message.dreamrift.rift.fading', 'fading: its dreamer is waking', 'угасает: хозяин просыпается')
t('message.dreamrift.onirite.ripe', 'A crystal of onirite ripened in your pocket while you slept', 'Пока ты спал, кристалл онирита в кармане дозрел')
t('message.dreamrift.onirite.reinforced', 'The onirite you carried has hardened in the beaten nightmare', 'Онирит, что был при тебе, окреп в побеждённом кошмаре')

entry('needle', "The dreamer's needle", 'Игла сновидца',
      'A gold ingot, tangled thread and the sting of the Night Terror make an unfinished needle. Scraps of the dreams of ten kinds of creature are threaded into it at a workbench, a few at a time. The finished needle tears the edge of your own dream: stand at the edge and hold it for thirty seconds; the breach costs eight dreams, and the noise of it draws whatever walks that dream. The needle is not used up.',
      'Золотой слиток, спутанная нить и жало Ночного кошмара дают незаконченную иглу. На верстаке в неё вдевают обрывки снов десяти видов мобов, по нескольку за раз. Готовая игла рвёт край собственного сна: встань у края и удерживай её тридцать секунд; прорыв стоит восьми грёз, а шум собирает всё, что ходит в этом сне. Игла не расходуется.')
entry('plane', 'The common plane', 'Общий план',
      'There is no ground here. Streams of dense light run through the void; one walks on them, and they carry one along. A leap goes higher here and a fall is slow, but whoever falls off wakes, and the dreams gathered in that sleep are lost. In a world newly made the plane is not flat: it climbs towards the Source in terraces, and small islets hang off the ways.',
      'Земли здесь нет. Через пустоту текут потоки плотного света; по ним ходят, и они сами несут идущего. Прыжок здесь выше, а падение медленнее, но упавший с потока просыпается, и собранные за этот сон грёзы потеряны. В новом мире план не плоский: он террасами поднимается к Истоку, а в стороне от троп висят островки.')
entry('walker', 'The Walker', 'Ходок',
      'The third step: one who has broken out of their own dream. The plane lies over the waking world place for place: you come out over where your body lies.',
      'Третья ступень: тот, кто вырвался из собственного сна. План лежит над явью место в место: ты выходишь над тем местом, где лежит твоё тело.')
entry('streams', 'Streams', 'Потоки',
      'Three to nine blocks wide. A stream carries whatever stands on it towards the middle of the plane, where the sleepers are; crouch, and you keep your place. Upstream it is empty and far, and richer. The surface of a stream cannot be taken.',
      'Шириной от трёх до девяти блоков. Поток несёт всё, что на нём стоит, к середине плана, где спящие; пригнись, и останешься на месте. Вверх по течению пусто и далеко, и добыча богаче. Поверхность потока не добывается.')
entry('islands', 'Islands', 'Острова',
      'Now and then a piece of land lies against a stream: a grove of sleep trees, the ruin of a forgotten dream with moon glass and shifting brick, bare dreamstone with lodes of dreams, a mountain, or an oddity that does nothing but mark the way. Under the rim hangs cloud wool, to fall into.',
      'Изредка к потоку прилегает кусок суши: роща сонных деревьев, руина забытого сна с лунным стеклом и зыбким кирпичом, голый дрёмокамень с жилами грёз гора или странность, по которой только запоминают дорогу. Под краем висит облачная вата, чтобы было куда упасть.')
entry('rifts', 'Rifts', 'Разломы',
      'A crack in the air of the plane over a sleeper: over you, and over every creature asleep in the waking world near where you walk. It hangs where the sleeper lies, and a thread of light one block wide runs from it to the nearest stream. A quiet rift burns evenly; a ragged one, red and jerking, has a nightmare behind it. Step into your own to return to your dream; into another with the spindle in hand. The rift you came in by stands in the dream and leads back. When a sleeper wakes, the rift flickers for five seconds and closes, the thread dries up, and whoever was inside is put back on the plane.',
      'Трещина в воздухе плана над спящим: над тобой и над каждым существом, которое спит в яви рядом с тем местом, где ты идёшь. Она висит там, где лежит спящий, и от неё к ближайшему потоку тянется нить света шириной в блок. Тихий разлом горит ровно; рваный, красный и дёрганый, скрывает кошмар. В свой шагни, чтобы вернуться в свой сон; в чужой шагают с веретеном в руке. Разлом, через который ты вошёл, стоит во сне и ведёт обратно. Когда спящий просыпается, разлом мигает пять секунд и закрывается, нить высыхает, а тех, кто был внутри, выбрасывает на план.')
entry('onirite', 'Onirite', 'Онирит',
      'The one substance that is in the waking world and on the plane at once. It grows under far islands, in the upper reaches of the streams, two or three crystals and not under every island. Mined in a dream, it is in your pocket when you wake. It does not smelt, it ripens: sleep a whole sleep with raw onirite on you, and one crystal is ripe. Ripe onirite carried through a beaten nightmare is reinforced.',
      'Единственное вещество, которое есть в яви и на плане сразу. Растёт под дальними островами, в верховьях потоков, по два-три кристалла и не под каждым островом. Добытый во сне, он в кармане, когда проснёшься. Он не плавится, а дозревает: проспи целый сон с сырым онирит при себе, и один кристалл дозреет. Зрелый онирит, пронесённый через побеждённый кошмар, становится усиленным.')
for key, en, ru in [('dream.edge_tear', 'Edge of a dream tears', 'Рвётся край сна'), ('dream.rift_pass', 'Someone passes a rift', 'Кто-то проходит разлом'), ('ambient.rift', 'Rift hums', 'Гудит разлом')]:
    t(f'subtitles.{M}.{key}', en, ru)
