# The words of the fifth stage, first part. Run from gen_data.py after lang4.py.
item('unfinished_needle', 'Unfinished Needle', 'Незаконченная игла')
t('item.dreamrift.unfinished_needle.count', 'Dreams threaded: %s of %s', 'Вдето снов: %s из %s')
item('dreamer_needle', "Dreamer's Needle", 'Игла сновидца')
item('raw_onirite', 'Raw Onirite', 'Сырой онирит')
item('mature_onirite', 'Ripe Onirite', 'Зрелый онирит')
item('reinforced_onirite', 'Reinforced Onirite', 'Усиленный онирит')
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

for key, en, ru in [('dream.edge_tear', 'Edge of a dream tears', 'Рвётся край сна'), ('dream.rift_pass', 'Someone passes a rift', 'Кто-то проходит разлом'), ('ambient.rift', 'Rift hums', 'Гудит разлом')]:
    t(f'subtitles.{M}.{key}', en, ru)
