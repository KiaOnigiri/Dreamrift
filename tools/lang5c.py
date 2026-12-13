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

entry('fireflies', 'Dream fireflies', 'Светляки грёз',
      'Small warm lights of the plane. They do no harm and nothing falls from them. They gather where there are rifts, and one will fly ahead of you to the nearest sleeper and wait when you fall behind. Where they lie dark on the stream, a nightmare has gone by.',
      'Маленькие тёплые огни плана. Они безобидны, и с них ничего не падает. Собираются там, где есть разломы: светляк летит впереди тебя к ближайшему спящему и ждёт, если ты отстал. Где они лежат на потоке погасшие, там прошёл кошмар.')
entry('passersby', 'Passers-by', 'Прохожие',
      'Faceless shapes that walk the streams. They are always on their way to the nearest rift, or down the stream to where the sleepers are, so a passer-by is a signpost. Come right up to one and it melts. Nothing is left of it.',
      'Безликие силуэты, идущие по потокам. Они всегда идут к ближайшему разлому или вниз по течению, туда, где спящие, так что прохожий сам служит указателем. Подойди вплотную, и он растает. От него ничего не остаётся.')
entry('whale', 'The sky whale', 'Небесный кит',
      'Huge and at peace. It swims to and fro across a gap where no stream joins two banks, with an island on its back, and waits a while at each bank. Its back lies level with the stream: step onto it and stay there, and when it leaves it will carry you over. Sneak twice to get down on the way, if you must. Near a nightmare it shows its other face.',
      'Огромный и мирный. Он плавает туда и обратно через разрыв, где два берега не соединены потоком, с островом на спине, и у каждого берега ждёт. Его спина лежит вровень с потоком: ступи на неё и стой, и когда он отойдёт, он перенесёт тебя. Присядь дважды, чтобы сойти в пути, если очень нужно. Рядом с кошмаром он показывает другое лицо.')
entry('wanderers', 'Wandering nightmares', 'Блуждающие кошмары',
      'Beasts of the plane. They have no rule and nothing to solve: they are fought. They go from rift to rift and fall on any dreamer they see. In the lower reaches there are next to none, in the middle reaches one at a time, further up they run in packs. Dying to one does not kill: you wake broken, and the dreams of that sleep are lost. Dreams always fall from them, a trophy of nightmare sometimes; under a new moon there are more of them, they are stronger, and every one carries a trophy.',
      'Звери плана. У них нет правила и нечего разгадывать: их бьют. Они ходят от разлома к разлому и нападают на любого сновидца, которого видят. В низовьях их почти нет, в среднем течении по одному, выше они ходят стаями. Смерть от такого не убивает: ты просыпаешься разбитым, а грёзы этого сна потеряны. С них всегда падают грёзы, иногда трофей кошмара; в новолуние их больше, они сильнее, и трофей несёт каждый.')
entry('hunt', 'The hunt', 'Охота на кошмары',
      'A wandering nightmare leaves a trail: fireflies go out where it passes, and one lies dark on the stream at every few steps of its way. A trail is five minutes old at most. Follow the dark fireflies and you will come to the beast.',
      'Блуждающий кошмар оставляет след: там, где он прошёл, светляки гаснут, и через каждые несколько шагов на потоке лежит погасший. Следу не больше пяти минут. Иди по погасшим светлякам и выйдешь на зверя.')
entry('guide', 'Lost dreams', 'Заблудшие сны',
      'Sometimes the dream of a sleeper strays from its rift: the shining shape of that creature stands somewhere off on the streams and cannot find its way. Touch it and it follows you. Lead it to the rift of the one who dreams it, and it goes in, leaving you a scrap of that dream without any fight. If the sleeper wakes first, the lost dream is gone.',
      'Иногда сон спящего отбивается от своего разлома: светящийся силуэт этого существа стоит где-то на потоках и не находит дороги. Коснись его, и он пойдёт за тобой. Отведи его к разлому того, кому он снится, и он войдёт туда, оставив тебе обрывок этого сна без всякого боя. Если спящий проснётся раньше, заблудший сон растает.')
entry('shop', "The Sandman's stall", 'Лавка Песочника',
      'On some islands of the lower and middle reaches the Sandman keeps a stall under a striped tent. He sells the things of the plane for dreams. What he will show you depends on how you stand with him: there are four steps, at three, nine and twenty orders done. The first is blocks of the plane; the second moon glass, shifting brick, pages, a candle and a flask with a dream in it; the third raw onirite and the essence of a great dream, a different one each night; the fourth trophies of nightmare and ripe onirite. The scarce goods are few a night.',
      'На некоторых островах низовий и среднего течения Песочник держит лавку под полосатым шатром. Он продаёт вещи плана за грёзы. Что он покажет, зависит от его расположения: ступеней четыре, на трёх, девяти и двадцати выполненных заказах. Первая даёт блоки плана; вторая — лунное стекло, зыбкий кирпич, страницы, свечу и флакон со сном; третья — сырой онирит и эссенцию великого сна, каждую ночь другую; четвёртая — трофеи кошмара и зрелый онирит. Редкого товара на ночь немного.')
entry('orders', "The Sandman's orders", 'Заказы Песочника',
      'By the stall stands a board with three orders for the night: to bring a scrap of the dream of a creature he names, to lead a lost dream home, to kill a wandering nightmare. Read the board again when something is done: it is handed in there and paid for in dreams and a thing of the plane. Each order done raises your standing with him. All three in one night, and he adds something from himself. The orders change every night.',
      'У лавки стоит доска с тремя заказами на ночь: принести обрывок сна существа, которое он назовёт, отвести домой заблудший сон, убить блуждающий кошмар. Прочти доску снова, когда что-то сделано: там заказ сдаётся и оплачивается грёзами и вещью плана. Каждый выполненный заказ поднимает его расположение. За все три в одну ночь он добавляет от себя. Заказы меняются каждую ночь.')
for key, en, ru in [('entity.dream_firefly.ambient', 'Firefly chimes', 'Светляк звенит'), ('entity.passerby.melt', 'Passer-by melts', 'Прохожий тает'),
                    ('entity.wandering_nightmare.ambient', 'Nightmare growls', 'Кошмар рычит'), ('entity.wandering_nightmare.hurt', 'Nightmare snarls', 'Кошмар огрызается'),
                    ('entity.wandering_nightmare.death', 'Nightmare falls apart', 'Кошмар распадается'), ('entity.wandering_nightmare.bite', 'Nightmare bites', 'Кошмар кусает'),
                    ('entity.sky_whale.song', 'Sky whale sings', 'Небесный кит поёт'), ('entity.lost_dream.ambient', 'Lost dream calls', 'Заблудший сон зовёт'),
                    ('entity.lost_dream.follow', 'Lost dream follows', 'Заблудший сон идёт следом'), ('entity.lost_dream.home', 'Lost dream comes home', 'Заблудший сон вернулся домой'),
                    ('dream.order_done', 'An order is paid', 'Заказ оплачен')]:
    t(f'subtitles.{M}.{key}', en, ru)
