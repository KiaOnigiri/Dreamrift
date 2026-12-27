# The words of the fifth stage, second part: those who live on the plane. Run from gen_data.py after lang5b.py.
for name, en, ru in [('dream_firefly', 'Dream Firefly', 'Светляк грёз'), ('passerby', 'Passer-by', 'Прохожий'), ('wandering_nightmare', 'Wandering Nightmare', 'Блуждающий кошмар'),
                     ('sky_whale', 'Sky Whale', 'Небесный кит'), ('lost_dream', 'Lost Dream', 'Заблудший сон')]:
    t(f'entity.{M}.{name}', en, ru)
t('entity.dreamrift.lost_dream.of', 'Lost Dream: %s', 'Заблудший сон: %s')
t(f'block.{M}.order_board', "Sandman's Board", 'Доска Песочника')
for name, en, ru in [('dream_firefly_spawn_egg', 'Dream Firefly Spawn Egg', 'Яйцо призыва светляка грёз'), ('passerby_spawn_egg', 'Passer-by Spawn Egg', 'Яйцо призыва прохожего'),
                     ('wandering_nightmare_spawn_egg', 'Wandering Nightmare Spawn Egg', 'Яйцо призыва блуждающего кошмара')]:
    t(f'item.{M}.{name}', en, ru)

t('message.dreamrift.whale.carried', 'The whale carries you. It will set you down at the far bank', 'Кит несёт тебя. У того берега он остановится')
t('message.dreamrift.whale.leaving', 'The whale is about to leave the bank', 'Кит вот-вот отойдёт от берега')
t('message.dreamrift.whale.far', 'Step onto its back from the bank', 'На спину кита ступают с берега')
t('message.dreamrift.lost_dream.follows', '%s follows you. Lead it to the rift of the one who dreams it', '%s идёт за тобой. Отведи его к разлому того, кому он снится')
t('message.dreamrift.lost_dream.gone', 'The sleeper has woken: the lost dream is gone', 'Спящий проснулся: заблудший сон растаял')
t('message.dreamrift.lost_dream.home', '%s is home. It left you a scrap of itself', '%s дома. Он оставил тебе обрывок себя')
t('message.dreamrift.order.title', "The Sandman's orders for tonight", 'Заказы Песочника на эту ночь')
t('message.dreamrift.order.fragment', 'Bring a scrap of the dream of: %s', 'Принеси обрывок сна: %s')
t('message.dreamrift.order.guide', 'Lead a lost dream home to its rift', 'Отведи заблудший сон к его разлому')
t('message.dreamrift.order.hunt', 'Kill a wandering nightmare', 'Убей блуждающий кошмар')
t('message.dreamrift.order.paid', '(paid)', '(оплачено)')
t('message.dreamrift.order.all', 'All three in one night. The Sandman adds something from himself', 'Все три за одну ночь. Песочник добавляет от себя')
t('message.dreamrift.order.step', 'The Sandman thinks better of you: step %s. He has more to show you', 'Песочник стал к тебе расположен: ступень %s. Он покажет больше товара')
t('message.dreamrift.order.standing', 'Standing with the Sandman: step %s. Orders to the next: %s', 'Расположение Песочника: ступень %s. Заказов до следующей: %s')
t('message.dreamrift.order.standing_top', 'Standing with the Sandman: the highest step', 'Расположение Песочника: высшая ступень')

for key, en, ru in [('entity.dream_firefly.ambient', 'Firefly chimes', 'Светляк звенит'), ('entity.passerby.melt', 'Passer-by melts', 'Прохожий тает'),
                    ('entity.wandering_nightmare.ambient', 'Nightmare growls', 'Кошмар рычит'), ('entity.wandering_nightmare.hurt', 'Nightmare snarls', 'Кошмар огрызается'),
                    ('entity.wandering_nightmare.death', 'Nightmare falls apart', 'Кошмар распадается'), ('entity.wandering_nightmare.bite', 'Nightmare bites', 'Кошмар кусает'),
                    ('entity.sky_whale.song', 'Sky whale sings', 'Небесный кит поёт'), ('entity.lost_dream.ambient', 'Lost dream calls', 'Заблудший сон зовёт'),
                    ('entity.lost_dream.follow', 'Lost dream follows', 'Заблудший сон идёт следом'), ('entity.lost_dream.home', 'Lost dream comes home', 'Заблудший сон вернулся домой'),
                    ('dream.order_done', 'An order is paid', 'Заказ оплачен')]:
    t(f'subtitles.{M}.{key}', en, ru)
