# The words of the oniric forge. Run from gen_data.py after lang5e.py.
t(f'block.{M}.oniric_forge', 'Oniric Forge', 'Онирическая кузня')
t(f'block.{M}.oniric_forge.hint', 'A thing, a crystal of onirite and a catalyst. Sleep a full sleep within eight blocks: in the morning the property is in the thing.',
  'Вещь, кристалл онирита и катализатор. Проспи полный сон в восьми блоках от кузни: утром свойство будет в вещи.')
item('small_notch', 'Small Notch', 'Малая насечка', 'Cut at the forge into a thing with no sockets: opens the first.', 'Наносится на кузне на вещь без гнёзд: открывает первое.')
item('moon_notch', 'Moon Notch', 'Лунная насечка', 'Cut at the forge into a thing with one socket: opens the second.', 'Наносится на кузне на вещь с одним гнездом: открывает второе.')
item('weaver_notch', "Weaver's Notch", 'Насечка Ткача', 'Cut at the forge into a thing with two sockets: opens the third.', 'Наносится на кузне на вещь с двумя гнёздами: открывает третье.')
t('forge.dreamrift.sockets', 'Sockets: %s', 'Гнёзда: %s')
t('forge.dreamrift.spent', 'Spent. A full sleep brings it back', 'Истрачено. Вернётся после полного сна')
t('forge.dreamrift.deed', 'To socket %s: %s', 'До гнезда %s: %s')
t('forge.dreamrift.deed.sleeps', 'full sleeps with it %s/%s', 'полных снов с вещью %s/%s')
t('forge.dreamrift.deed.long', 'sleep a long night in it and wake of yourself', 'проспать в ней долгую ночь и проснуться самому')
t('forge.dreamrift.deed.kills', 'the Sleepless killed with it %s/%s', 'убито Бессонных %s/%s')
t('forge.dreamrift.deed.mined', 'blocks dug on the plane %s/%s', 'добыто блоков на плане %s/%s')
t('forge.dreamrift.deed.blocked', 'blows turned at night %s/%s', 'отбито ударов ночью %s/%s')
t('forge.dreamrift.deed.caught', 'catches landed %s/%s', 'поймано уловов %s/%s')
t('forge.dreamrift.deed.boss', 'beat a great nightmare with it about you', 'победить великий кошмар с ней при себе')
t('forge.dreamrift.button.notch', 'Cut', 'Нанести')
t('forge.dreamrift.button.remove', 'Take out', 'Снять')
for n, en, ru in [
        (0, 'Lay a thing, a crystal and a catalyst', 'Положи вещь, кристалл и катализатор'),
        (1, 'The forge does not take this thing', 'Эту вещь кузня не берёт'),
        (2, 'The notch can be cut now', 'Насечку можно нанести сейчас'),
        (3, 'Sockets open in order: this notch is not the next', 'Гнёзда открывают по порядку: эта насечка не следующая'),
        (4, 'All is laid. Sleep a full sleep close by', 'Всё готово. Проспи рядом полный сон'),
        (5, 'No free socket for this', 'Для этого нет свободного гнезда'),
        (6, 'These do not go together', 'Это не сочетается'),
        (7, 'The thing has this property already', 'У вещи уже есть это свойство'),
        (8, 'The last property can be taken out. The crystal comes back raw', 'Последнее свойство можно снять. Кристалл вернётся сырым'),
        (9, 'All is laid. It waits for the sleep of %s', 'Всё готово. Ждёт сна игрока %s')]:
    t(f'forge.dreamrift.status.{n}', en, ru)
for key, en, ru, does_en, does_ru in [
        ('moon_gaze', 'Moon Gaze', 'Лунный взор', 'By night under the open sky you see as by day', 'Ночью под открытым небом видишь как днём'),
        ('light_sleep', 'Light Sleep', 'Чуткий сон', 'A stranger within six blocks of your sleeping body wakes you', 'Чужой игрок в шести блоках от спящего тела будит тебя'),
        ('calm', 'Calm', 'Покой', 'Drowsiness and a bad dream pass twice as fast', 'Сонливость и Дурной сон проходят вдвое быстрее'),
        ('sand_hide', 'Hide of Sand', 'Песочная шкура', 'Who strikes you close by grows drowsy, once in 20 seconds', 'Ударивший вблизи получает Сонливость, раз в 20 секунд'),
        ('body_anchor', 'Anchor of the Body', 'Якорь тела', 'Sleepwalking does not lead your body away', 'Лунатизм не уводит твоё тело'),
        ('cloud_sole', 'Cloud Sole', 'Облачная подошва', 'A fall hurts a third less', 'Урон от падения на треть меньше'),
        ('soft_step', 'Soft Step', 'Мягкий шаг', 'By night your steps wake no sleeper and set off no alarm clock', 'Ночью шаги не будят спящих и не включают будильник'),
        ('lulling', 'Lulling', 'Убаюкивание', 'Every fifth blow makes drowsy', 'Каждый пятый удар накладывает Сонливость'),
        ('dream_harvest', 'Harvest of Dreams', 'Жатва грёз', 'A creature killed by night sometimes drops dream pollen', 'Убитый ночью моб иногда роняет пыльцу грёз'),
        ('sleepy_string', 'Sleepy String', 'Сонная тетива', 'Every fifth arrow puts to sleep like a sleepy dart', 'Каждая пятая стрела усыпляет как сонный дротик'),
        ('ward', 'Ward', 'Оберег', 'While the shield is raised nothing can put you to sleep', 'Пока щит поднят, тебя нельзя усыпить'),
        ('quiet_hand', 'Quiet Hand', 'Тихая рука', 'Digging wakes no sleeper and sculk does not hear it', 'Добыча не будит спящих и не слышна скалку'),
        ('moon_catch', 'Moon Catch', 'Лунный улов', "By night now and then it lands a scrap of a fish's dream", 'Ночью изредка вылавливает обрывок сна рыбы'),
        ('sleep_mending', 'Mending in Sleep', 'Сонная починка', 'Each sleep of yours mends a tenth of it', 'За каждый твой сон чинится на десятую часть'),
        ('bat_sense', "Bat's Sense", 'Чутьё летучей мыши', 'In full darkness you see the shapes of creatures within 8 blocks', 'В полной темноте видны контуры мобов в 8 блоках'),
        ('cat_ward', "Cat's Ward", 'Кошачий оберег', 'Phantoms do not come at you', 'Фантомы на тебя не нападают'),
        ('fish_breath', "Fish's Breath", 'Рыбье дыхание', 'You hold your breath under water twice as long', 'Под водой дышишь вдвое дольше'),
        ('golem_weight', "Golem's Weight", 'Вес голема', 'You are thrown back half as far', 'Отбрасывает тебя вдвое слабее'),
        ('fox_run', "Fox's Run", 'Лисий бег', 'By night you run a tenth faster', 'Ночью бежишь на десятую часть быстрее'),
        ('spider_tread', "Spider's Tread", 'Паучья поступь', 'A web does not slow you', 'Паутина не замедляет'),
        ('hunter', "Hunter's Memory", 'Память охотника', 'A quarter more hurt to the creature it remembers', 'Урон по мобу, которого она помнит, больше на четверть'),
        ('sleep_not_death', 'Sleep Instead of Death', 'Сон вместо смерти', 'A killing blow puts you to sleep with one heart. A full sleep brings it back', 'Смертельный удар усыпляет с одним сердцем. Возвращается полным сном'),
        ('third_eye', 'Third Eye', 'Третий глаз', 'By night you see sleepers within 16 blocks through walls', 'Ночью видишь спящих в 16 блоках сквозь стены'),
        ('waking_dash', 'Dash out of Sleep', 'Рывок из сна', 'Woken by a blow, for 3 seconds nothing hurts you and nothing holds you', 'Разбуженный ударом, 3 секунды не получаешь урона и не скован'),
        ('air_step', 'Step on Air', 'Шаг по воздуху', 'A second jump in the air, once in 20 seconds', 'Второй прыжок в воздухе, раз в 20 секунд'),
        ('fear', 'Fear', 'Страх', 'Once in 30 seconds a blow sends a creature fleeing for 4 seconds. Not the great ones', 'Раз в 30 секунд удар обращает моба в бегство на 4 секунды. Не боссов'),
        ('moon_lode', 'Moon Lode', 'Лунная жила', 'By night every tenth ore gives twice', 'Ночью каждая десятая руда даёт двойную добычу'),
        ('loyalty', 'Loyalty', 'Верность', 'After your death it waits in your own dream. Find it there and wake with it', 'После смерти ждёт в твоём личном сне. Найди её там и проснись с ней')]:
    t(f'forge.dreamrift.property.{key}', en, ru)
    t(f'forge.dreamrift.property.{key}.does', does_en, does_ru)
t('forge.dreamrift.property.hunter.of', "Hunter's Memory: %s", 'Память охотника: %s')
for key, en, ru in [
        ('forge.saved', 'It was not death but sleep', 'Это была не смерть, а сон'),
        ('forge.light_sleep', 'Someone is by your body', 'Кто-то рядом с твоим телом'),
        ('forge.done', 'The forge has done its work: %s has %s', 'Кузня закончила работу: %s получает свойство «%s»'),
        ('forge.opened.1', 'The first socket of %s has opened', 'Открылось первое гнездо: %s'),
        ('forge.opened.2', 'The second socket of %s has opened', 'Открылось второе гнездо: %s'),
        ('forge.opened.3', 'The third socket of %s has opened', 'Открылось третье гнездо: %s')]:
    t('message.dreamrift.' + key, en, ru)

entry('forge', 'The oniric forge', 'Онирическая кузня',
      'A smithing table, two ripe onirite, a core of sleep. Lay a thing on it, a crystal and a catalyst, and sleep a full sleep within eight blocks. Woken sooner, nothing is spent and nothing is done. The forge takes out the last property too: the crystal comes back raw.',
      'Кузнечный стол, два зрелых онирита, сердцевина сна. Положи вещь, кристалл и катализатор и проспи полный сон в восьми блоках. Разбудили раньше: ничего не тратится и ничего не готово. Кузня и снимает последнее свойство: кристалл вернётся сырым.')
entry('sockets', 'Sockets', 'Гнёзда',
      'A new thing has none. They open in order, up to three, each by a notch cut at the forge or by a deed: three full sleeps with the thing; then a deed after its kind; then a great nightmare beaten with it about you. The tooltip of the thing counts.',
      'У новой вещи их нет. Открываются по порядку, до трёх, насечкой на кузне или делом: три полных сна с вещью; потом дело по её виду; потом победа над великим кошмаром с ней при себе. Счёт ведёт подсказка вещи.')
entry('small_properties', 'Small properties', 'Малые свойства',
      'Ripe onirite and something easily come by: moon water, sleepy sand, sleep grass, cloud wool, an amethyst shard. What it gives depends on the thing. A small property takes one socket, works under a condition, and is the same on any thing.',
      'Зрелый онирит и что-то простое: лунная вода, сонный песок, сон-трава, облачная вата, осколок аметиста. Что выйдет, зависит от вещи. Малое свойство занимает одно гнездо, работает при условии и одинаково на любой вещи.')
entry('essence_properties', 'Properties of essences', 'Свойства эссенций',
      'The essence of a dream as catalyst gives what was particular to the dreamer: a bat to a helmet, a fish to a breastplate, a fox to leggings, a spider to boots. The essence of anything hostile, set in a weapon, makes it remember that kind.',
      'Эссенция сна как катализатор даёт то, чем был особен спящий: летучая мышь шлему, рыба нагруднику, лиса поножам, паук ботинкам. Эссенция любого враждебного моба в оружии заставляет его помнить этот вид.')
entry('big_properties', 'Big properties', 'Большие свойства',
      'Onirite tempered in a nightmare, and something rare: a sting of nightmare, moon glass with an essence, a seed of nightmare. A big property takes two sockets and rests after it has worked. The same property on two things works as one.',
      'Онирит, закалённый в кошмаре, и что-то редкое: жало кошмара, лунное стекло с эссенцией, семя кошмара. Большое свойство занимает два гнезда и после работы отдыхает. Одно и то же свойство на двух вещах работает как одно.')
for key, en, ru in [
        ('block.oniric_forge.notch', 'Notch is cut', 'Нанесена насечка'), ('block.oniric_forge.done', 'Forge has done its work', 'Кузня закончила работу'),
        ('block.oniric_forge.remove', 'Property is taken out', 'Свойство снято'), ('forge.fear', 'Creature takes fright', 'Моб обращён в бегство'),
        ('forge.moon_lode', 'Moon lode gives twice', 'Лунная жила даёт вдвое'), ('forge.sleep_not_death', 'Death turns to sleep', 'Смерть обернулась сном'),
        ('forge.waking_dash', 'Dash out of sleep', 'Рывок из сна'), ('forge.air_step', 'Step on air', 'Шаг по воздуху')]:
    t(f'subtitles.{M}.{key}', en, ru)
