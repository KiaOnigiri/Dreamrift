# The words of the third stage. Run from gen_data.py after lang.py, which gives it t, item and entry.
item('dream_thread', 'Dream Thread', 'Нить грёз', 'Spun on the spinning wheel of dreams. Woven things are made of it.', 'Спрядена на прялке грёз. Из неё делают тканые вещи.')
item('moon_water', 'Moon Water', 'Лунная вода', 'Drunk, it takes a bad dream away. Poured on a headboard, it washes off dark stains.', 'Выпитая снимает дурной сон. Пролитая на изголовье, смывает тёмные пятна.')
item('dream_essence', 'Essence of a Dream', 'Эссенция сна', 'Keeps what was particular to the dream of the creature whose scrap was used.', 'Хранит свойство сна того моба, чей обрывок взят.')
t('item.dreamrift.dream_essence.of', 'Essence of a Dream: %s', 'Эссенция сна: %s')
item('nightmare_scrap', 'Scrap of a Nightmare', 'Обрывок кошмара', "On the interpreter's table it gives away the rule of a nightmare.", 'На столе толкователя выдаёт правило кошмара.')
item('nightmare_seed', 'Seed of Nightmare', 'Семя кошмара', 'Left in a dream, it turns the next dream of the one who dreams it into a nightmare.', 'Оставленное во сне, превращает следующий сон хозяина в кошмар.')
item('potion_page', 'Page with a Potion Recipe', 'Страница с рецептом зелья', 'Read it to learn one potion of dreams.', 'Прочти, чтобы узнать одно зелье снов.')
item('lullaby_flute', 'Lullaby Flute', 'Колыбельная флейта', 'Play for three seconds standing still: creatures within 8 blocks grow drowsy.', 'Играй три секунды стоя на месте: мобы в 8 блоках становятся сонными.')
item('sleepy_tea', 'Sleepy Tea', 'Сонный чай', 'Makes the drinker drowsy. Can be offered to someone else.', 'Даёт выпившему сонливость. Можно угостить другого.')
item('sleepy_dart', 'Sleepy Dart', 'Сонный дротик', 'An arrow that brings sleep from afar.', 'Стрела, которая усыпляет на расстоянии.')
item('nightmare_blade', 'Blade of the Nightmare', 'Клинок кошмара', 'It was put into your hand. It will be gone with the nightmare.', 'Его вложили тебе в руку. Он исчезнет вместе с кошмаром.')
t('item.dreamrift.dream_map', 'Map to a Place of Dreams', 'Карта к месту снов')

for name, en, ru in [('spinning_wheel', 'Spinning Wheel of Dreams', 'Прялка грёз'), ('moon_basin', 'Moon Basin', 'Лунная купель'), ('interpreter_table', "Interpreter's Table", 'Стол толкователя'),
                     ('dream_still', 'Still of Dreams', 'Перегонный куб грёз'), ('dream_mobile', 'Mobile of Dreams', 'Подвеска снов'), ('sleep_incense', 'Sleepy Incense', 'Сонные благовония'),
                     ('sleep_trap', 'Sleepy Trap', 'Сонная ловушка'), ('music_box', 'Music Box', 'Музыкальная шкатулка'), ('night_light', 'Night Light', 'Ночник'),
                     ('wind_chimes', 'Wind Chimes', 'Ветряные колокольчики'), ('bed_leash', 'Bedside Tether', 'Прикроватная привязь'), ('sleep_grass', 'Sleep-grass', 'Сон-трава'),
                     ('nightmare_trace', 'Trace of a Nightmare', 'След кошмара'), ('dream_flame', 'Flame of a Dream', 'Огонь сна')]:
    t(f'block.{M}.{name}', en, ru)
for name, en, ru in [('nightmare', 'Nightmare', 'Кошмар'), ('nightmare_prop', 'Light of a Dream', 'Свет сна'), ('sleepy_dart', 'Sleepy Dart', 'Сонный дротик')]:
    t(f'entity.{M}.{name}', en, ru)
for name, en, ru in [('deep_sleep', 'Deep Sleep', 'Глубокий сон'), ('lucidity', 'Lucidity', 'Осознанность'), ('bad_dream', 'Bad Dream', 'Дурной сон'), ('sleepwalking', 'Sleepwalking', 'Лунатизм'),
                     ('dream_sight', 'Dream Sight', 'Сонное зрение'), ('quiet_step', 'Quiet Step', 'Тихий шаг'), ('dose_of_sleep', 'Sleep', 'Сон'), ('dose_of_deep_sleep', 'Deep Sleep', 'Глубокий сон'),
                     ('rested', 'Morning Gift: Rested', 'Утренний дар: Выспался'), ('fearless', 'Morning Gift: Fearless', 'Утренний дар: Бесстрашие'),
                     ('inspiration', 'Morning Gift: Inspiration', 'Утренний дар: Вдохновение')]:
    t(f'effect.{M}.{name}', en, ru)

for name, en, ru, recipe_en, recipe_ru in [
        ('sleep', 'Sleep', 'сна', 'an awkward potion and sleepy sand', 'неловкое зелье и сонный песок'),
        ('deep_sleep', 'Deep Sleep', 'глубокого сна', 'a potion of sleep and redstone', 'зелье сна и редстоун'),
        ('sleepwalking', 'Sleepwalking', 'лунатизма', 'a potion of sleep and a fermented spider eye', 'зелье сна и приготовленный паучий глаз'),
        ('lucidity', 'Lucidity', 'осознанности', 'an awkward potion and dreams', 'неловкое зелье и грёзы'),
        ('dream_sight', 'Dream Sight', 'сонного зрения', 'an awkward potion and an amethyst shard', 'неловкое зелье и осколок аметиста'),
        ('quiet_step', 'Silence', 'тишины', 'an awkward potion and cloud wool', 'неловкое зелье и облачная вата')]:
    t(f'item.minecraft.potion.effect.{name}', f'Potion of {en}', f'Зелье {ru}')
    t(f'item.minecraft.splash_potion.effect.{name}', f'Splash Potion of {en}', f'Взрывное зелье {ru}')
    t(f'item.minecraft.lingering_potion.effect.{name}', f'Lingering Potion of {en}', f'Оседающее зелье {ru}')
    t(f'item.minecraft.tipped_arrow.effect.{name}', f'Arrow of {en}', f'Стрела {ru}')
    t(f'potion.dreamrift.{name}.recipe', recipe_en, recipe_ru)

t('message.dreamrift.potion_learnt', 'You now know the potion «%s»: %s', 'Теперь ты знаешь зелье «%s»: %s')
t('message.dreamrift.moon_water.cured', 'The bad dream is gone', 'Дурной сон ушёл')
t('message.dreamrift.headboard.washed', 'The stains are washed off the headboard', 'Пятна смыты с изголовья')
t('message.dreamrift.table.no_book', 'The table needs a Sonnik lying on it', 'Столу нужен «Сонник»: положи его сверху')
t('message.dreamrift.table.need', 'It takes %s scraps of one kind', 'Нужно %s обрывка одного вида')
t('message.dreamrift.hint', 'The scrap whispers. %s: %s', 'Обрывок шепчет. %s: %s')
t('message.dreamrift.hint.none', 'The scrap has nothing more to tell you', 'Обрывку больше нечего тебе сказать')
t('message.dreamrift.seed.awake', 'A seed is left in a dream, not in the waking world', 'Семя оставляют во сне, а не наяву')
t('message.dreamrift.seed.creature', 'A creature dreams as it dreams: the seed does not take here. It takes in the dream of the captain of a patrol', 'Мобу снится своё: здесь семя не приживётся. Приживётся оно во сне вожака разбойников')
t('message.dreamrift.seed.night_light', 'A night light burns by your bed: the seed does not take', 'У кровати горит ночник: семя не приживается')
t('message.dreamrift.seed.already', 'A bad dream is waiting for you already', 'Дурной сон и так тебя ждёт')
t('message.dreamrift.seed.planted', 'The seed has taken. The next dream will be a nightmare.', 'Семя прижилось. Следующий сон будет кошмаром.')
t('message.dreamrift.nightmare.one_down', 'One rule gives way. Another still holds.', 'Одно правило поддалось. Другое ещё держит.')
t('message.dreamrift.nightmare.solved', 'The nightmare is beaten for good: %s', 'Кошмар побеждён насовсем: %s')
t('message.dreamrift.nightmare.driven', 'The nightmare is driven off. It will be back the next night.', 'Кошмар отогнан. Следующей ночью он вернётся.')
t('message.dreamrift.and', '%s and %s', '%s и %s')
t('message.dreamrift.rank.lucid', 'You are Lucid now: your dream obeys you. Build in it, fly in it, see who walks in it.', 'Теперь ты Осознанный: сон слушается тебя. Строй в нём, летай, смотри, кто в нём ходит.')
t('message.dreamrift.paralysis', 'Sleep paralysis', 'Сонный паралич')
t('message.dreamrift.gift.choose', 'A morning gift, take one:', 'Утренний дар, выбери один:')
t('message.dreamrift.gift.none', 'There is no such gift waiting for you', 'Такой дар тебя не ждёт')
t('message.dreamrift.gift.taken', 'Morning gift: %s. %s', 'Утренний дар: %s. %s')
t('sign.dreamrift.way_out', 'WAY OUT', 'ВЫХОД')
for g, en, ru, hen, hru in [
        ('rested', 'Rested', 'Выспался', 'You dig and strike faster till noon.', 'До полудня быстрее копаешь и бьёшь.'),
        ('fearless', 'Fearless', 'Бесстрашие', 'You take less harm till noon.', 'До полудня получаешь меньше урона.'),
        ('inspiration', 'Inspiration', 'Вдохновение', 'A quarter more experience till noon.', 'До полудня опыта на четверть больше.'),
        ('gratitude', 'Gratitude', 'Благодарность', 'The one you healed thinks well of you and leaves a present by the bed.', 'Тот, кого ты вылечил, даёт скидку и оставляет подарок у кровати.'),
        ('calm', 'Calm Sleep', 'Спокойный сон', 'You woke up fed.', 'Ты проснулся сытым.')]:
    t(f'gift.dreamrift.{g}', en, ru)
    t(f'gift.dreamrift.{g}.hint', hen, hru)
t('station.dreamrift.full', 'Take the finished thing out', 'Забери готовое')
t('station.dreamrift.spinning_wheel.blocked', 'It spins only while someone sleeps nearby', 'Прядёт, только пока рядом кто-то спит')
t('station.dreamrift.spinning_wheel.spent', 'It spins only while someone sleeps nearby', 'Прядёт, только пока рядом кто-то спит')
t('station.dreamrift.dream_still.blocked', 'It works only at night', 'Работает только ночью')
t('station.dreamrift.dream_still.spent', 'One essence a night', 'Одна эссенция за ночь')

FEARS = [
    ('chase', 'The Chase', 'Погоня', 'The floor is scored with the footprints of those who ran. Running did not save them.', 'Пол исчерчен следами бегущих. Бег их не спас.',
     'The shade follows and quickens when you run. Stop and turn to face it: while it is looked at, it stands.', 'Тень идёт за тобой и ускоряется, когда ты бежишь. Остановись и повернись к ней лицом: пока на неё смотрят, она стоит.'),
    ('darkness', 'The Dark', 'Тьма', 'A flame lives while it is looked at.', 'Огонь живёт, пока на него смотрят.',
     'Every flame you turn from goes out. Walk the last flame to the heart of the nightmare without taking your eyes off it.', 'Гаснет каждый огонь, от которого ты отвернулся. Доведи последний огонь до сердца кошмара, не сводя с него глаз.'),
    ('doors', 'The Doors', 'Двери', 'Every sign says the same. The way out is the way you came in.', 'Все таблички одинаковые. Выход там, где ты вошёл.',
     'Every door leads back into the room you left. Go back through the door by which you came into the dream.', 'Любая дверь ведёт в комнату, из которой ты вышел. Вернись в ту дверь, через которую вошёл в сон.'),
    ('falling', 'The Fall', 'Падение', 'There is nothing to hold on to, and holding on is what hurts.', 'Держаться не за что, и больно именно держаться.',
     'The floor crumbles underfoot. Stop holding on: the bottom is the way out.', 'Пол осыпается под ногами. Перестань держаться: дно и есть выход.'),
    ('silence', 'The Silence', 'Тишина', 'It hears every careless step. A sound made on purpose is another matter.', 'Оно слышит каждый неосторожный шаг. Шум, сделанный нарочно, совсем другое дело.',
     'Any sound calls the nightmare to you. Creep to the bell and strike it: noise made on purpose drives it away.', 'Любой звук зовёт кошмар к тебе. Дойди крадучись до колокола и ударь в него: шум, сделанный нарочно, его прогоняет.'),
    ('lateness', 'Being Late', 'Опоздание', 'The faster you go, the faster it leaves. Count the strokes.', 'Чем быстрее идёшь, тем быстрее оно уходит. Считай удары.',
     'The clock strikes and the goal draws away the faster, the faster you go. Stand still until the last stroke.', 'Часы бьют, а цель отъезжает тем быстрее, чем быстрее ты идёшь. Стой на месте до последнего удара.'),
    ('double', 'The Double', 'Двойник', 'It does only what you do.', 'Оно делает только то, что делаешь ты.',
     'The shade repeats every blow of yours, and it lands on you. Put the weapon away: the shade lowers its own.', 'Тень повторяет каждый твой удар, и бьёт он по тебе. Убери оружие: тень опустит своё.'),
    ('mire', 'The Mire', 'Трясина', 'It holds those who pull.', 'Оно держит тех, кто рвётся.',
     'The harder you pull, the slower you move. Be still: the dream lets go of one who does not pull.', 'Чем сильнее рвёшься, тем медленнее движешься. Замри: сон отпускает того, кто не рвётся.'),
    ('familiar', 'A Familiar Face', 'Знакомое лицо', 'Everything real casts a shadow.', 'Всё настоящее отбрасывает тень.',
     'The nightmare looks like your pet or a villager you know. Find the one that has no shadow.', 'Кошмар выглядит как твой питомец или знакомый житель. Найди того, у кого нет тени.')]
for fid, en, ru, hen, hru, ten, tru in FEARS:
    t(f'fear.dreamrift.{fid}', en, ru)
    t(f'fear.dreamrift.{fid}.hint', hen, hru)
    entry(f'fear_{fid}', f'Book of fears: {en}', f'Книга страхов: {ru}', ten, tru)

entry('thread', 'The spinning wheel', 'Прялка грёз',
      'A tangled thread and four dreams spin into dream thread; woven things are put together on the same wheel. It turns only while someone sleeps within eight blocks: a player, a villager, an animal.',
      'Спутанная нить и четыре грёзы спрядаются в нить грёз, на той же прялке собирают тканые вещи. Она крутится, только пока в восьми блоках кто-то спит: игрок, житель или животное.')
entry('moon_water', 'Moon water', 'Лунная вода',
      'A moon basin under the open sky gathers moonlight through the night: up to three bottles, twice as many under a full moon. Moon water takes a bad dream away and washes the stains off a headboard.',
      'Лунная купель под открытым небом за ночь набирает лунный свет: до трёх пузырьков, в полнолуние вдвое больше. Лунная вода снимает дурной сон и смывает пятна с изголовья.')
entry('interpreter', "The interpreter's table", 'Стол толкователя',
      'It works while a Sonnik lies on it. Three scraps of the dream of one kind of creature fold into a page with a recipe or into a map to a place of dreams. A scrap of a nightmare, laid on it, gives away a rule.',
      'Работает, пока на нём лежит «Сонник». Три обрывка сна одного вида складываются в страницу с рецептом или в карту к месту снов. Обрывок кошмара на столе выдаёт правило.')
entry('essence', 'The still and the essence', 'Перегонный куб и эссенция',
      'At night the still thickens eight dreams from a vial around a scrap of a dream into the essence of that dream: one a night. The essence keeps what was particular to that creature.',
      'Ночью куб сгущает восемь грёз из фиала вокруг обрывка сна в эссенцию этого сна: одну за ночь. Эссенция хранит свойство того моба.')
entry('mobile', 'The mobile of dreams', 'Подвеска снов',
      'Hung over the bed with an essence set in it, it adds to every dream of the one who sleeps below one more island: out of the dream of that creature.',
      'Повешенная над кроватью с вложенной эссенцией, она добавляет к каждому сну спящего под ней ещё один остров: из сна того моба.')
entry('potions', 'Potions of dreams', 'Зелья снов',
      'Six potions are brewed from the awkward potion, but their recipes are found on pages, and a stand brews such a potion only with someone near who has read the page. Sleep, deep sleep, sleepwalking, lucidity, dream sight, silence.',
      'Шесть зелий варятся из неловкого зелья, но рецепты находят страницами, и стойка варит такое зелье, только если рядом тот, кто страницу прочёл. Сон, глубокий сон, лунатизм, осознанность, сонное зрение, тишина.')
entry('lulling', 'Ways to lull', 'Чем усыпляют',
      'Sand lays a creature down at once. A flute, a music box, incense and tea work slowly: the first push makes drowsy, the next one puts to sleep. A dart carries sand far, a trap keeps it underfoot. Any hurt wakes.',
      'Песок укладывает моба сразу. Флейта, шкатулка, благовония и чай действуют медленно: первый раз делает сонным, следующий усыпляет. Дротик несёт песок далеко, ловушка держит его под ногами. Любой урон будит.')
entry('nightmare', 'Nightmares', 'Кошмары',
      'A bad day tilts a dream towards a nightmare; a seed of nightmare makes one for certain. Every nightmare lives by one rule. Struck down, it is only driven off and comes back the next night. It is beaten for good by doing what its rule asks, and the rule is told nowhere: the dream shows it.',
      'Плохой день клонит сон к кошмару, семя кошмара делает его наверняка. У каждого кошмара одно правило. Силой его только отгоняют, и следующей ночью он возвращается. Насовсем его побеждают, сделав то, чего просит правило, а правило нигде не названо: его показывает сам сон.')
entry('fears', 'The Book of fears', 'Книга страхов',
      'Every rule you have beaten is written here. A nightmare you know goes quicker; but the more you know, the more often two rules come at once.',
      'Здесь записано каждое разгаданное правило. Знакомый кошмар проходится быстрее, но чем больше ты знаешь, тем чаще правила приходят по два.')
entry('seed', 'The seed of nightmare', 'Семя кошмара',
      'Left in your own dream, it makes your next dream a nightmare with a rule of its choosing. A night light by the bed does not let it take.',
      'Оставленное в собственном сне, делает следующий сон кошмаром с правилом на свой выбор. Ночник у кровати не даёт ему прижиться.')
entry('lucid', 'The Lucid', 'Осознанный',
      'Who has beaten a nightmare of their own is master of their dream: builds in it and breaks, flies for a while, sees through walls the shades and the guests, and sees the edge of the dream.',
      'Кто победил собственный кошмар, тот хозяин своего сна: строит в нём и ломает, недолго летает, видит сквозь стены тени и гостей и видит край сна.')
entry('gifts', 'Morning gifts', 'Утренние дары',
      'A full sleep you woke from by yourself brings a gift that lasts till noon. Thirty dreams gathered: Rested. A nightmare beaten: Fearless. A nightmare healed for a villager: Gratitude. A quiet night: Calm Sleep. If more than one is earned, you take one.',
      'Полный сон, из которого ты проснулся сам, приносит дар до полудня. Собрал тридцать грёз: Выспался. Победил кошмар: Бесстрашие. Вылечил кошмар жителя: Благодарность. Тихая ночь: Спокойный сон. Если заработано несколько, берёшь один.')
entry('seepage', 'Seepage', 'Просачивание',
      'Dreams seep out by the headboard they are slept at. After three full dreams moths gather there at night; after six sleep-grass sprouts within four blocks and small things hang above the floor; after ten the dreams are richer and a window flickers in the room.',
      'Сны просачиваются у изголовья, с которым спят. После трёх полных снов ночью слетаются мотыли, после шести в четырёх блоках прорастает сон-трава и мелкие вещи парят над полом, после десяти грёз во сне больше, а в комнате мерцает окно.')
entry('stains', 'Dark stains', 'Тёмные пятна',
      'Every nightmare driven off but not beaten leaves a stain on the headboard. One dims the lights about it, two trouble the sleep of villagers nearby, three raise a Shade by the bed at night. Beating a nightmare by its rule or moon water washes them off; a night light keeps them from growing.',
      'Каждый отогнанный, но не разгаданный кошмар оставляет на изголовье пятно. Одно тушит огни вокруг, два тревожат сон жителей рядом, три ночью поднимают у кровати Тень. Пятна смывает разгадка кошмара или лунная вода, ночник не даёт им расти.')
entry('healing', "Other people's nightmares", 'Чужие кошмары',
      'Dark sparks over a sleeping villager or pet mean a bad dream. Enter it with the spindle and beat the nightmare by its rule: the hint is in the trade of the villager or the ways of the pet. A villager is grateful, a pet is stronger for a day.',
      'Тёмные искры над спящим жителем или питомцем значат дурной сон. Войди в него с веретеном и победи кошмар по правилу: подсказка в профессии жителя или в повадках питомца. Житель благодарен, питомец на день сильнее.')

entry('bedside', 'Things by the bed', 'Вещи у кровати',
      'A night light: fewer nightmares in your dream, and a seed of nightmare does not take. Wind chimes: they ring and give a redstone pulse when someone within sixteen blocks falls asleep or wakes. A bedside tether: a tied body does not get up and walk in its sleep, whatever was thrown at it.',
      'Ночник: в твоём сне меньше кошмаров, и семя кошмара не приживается. Ветряные колокольчики: звенят и дают сигнал редстоуна, когда в шестнадцати блоках кто-то засыпает или просыпается. Прикроватная привязь: привязанное тело не встаёт и не бродит во сне, чем бы в него ни бросили.')

for key, en, ru in [
    ('block.spinning_wheel.spin', 'Wheel spins', 'Крутится прялка'), ('block.dream_still.bubble', 'Still bubbles', 'Булькает куб'), ('block.station.done', 'Work is done', 'Работа закончена'),
    ('block.moon_basin.fill', 'Moon basin fills', 'Купель наполняется'), ('block.music_box.play', 'Music box plays', 'Играет шкатулка'), ('block.wind_chimes.ring', 'Wind chimes ring', 'Звенят колокольчики'),
    ('item.lullaby_flute.play', 'Flute plays a lullaby', 'Флейта играет колыбельную'), ('item.nightmare_seed.plant', 'Seed takes', 'Семя приживается'),
    ('entity.nightmare.ambient', 'Nightmare breathes', 'Кошмар дышит'), ('entity.nightmare.hurt', 'Nightmare recoils', 'Кошмар отшатывается'), ('entity.nightmare.death', 'Nightmare is driven off', 'Кошмар отогнан'),
    ('entity.nightmare.strike', 'Nightmare strikes', 'Кошмар бьёт'), ('entity.nightmare.lunge', 'Nightmare lunges', 'Кошмар бросается'), ('entity.nightmare.fade', 'Nightmare wavers', 'Кошмар колеблется'),
    ('dream.nightmare_solved', 'Rule is beaten', 'Правило побеждено'), ('dream.clock_strike', 'Clock strikes', 'Бьют часы'), ('ambient.nightmare', 'Nightmare hums', 'Гул кошмара')]:
    t(f'subtitles.{M}.{key}', en, ru)

# ================================================================ the rest of the third stage
item('night_candle', 'Night Candle', 'Ночная свеча', 'Its flame leans downwards. Three of them are lit at midnight on the altar of the Black Crypt.', 'Её пламя тянется вниз. Три такие зажигают в полночь на алтаре Чёрной усыпальницы.')
t('block.dreamrift.night_candle', 'Night Candle', 'Ночная свеча')
t('block.dreamrift.dream_gap', 'Gap in a Dream', 'Пробел во сне')
item('story_page', 'Page of the First Dreamer', 'Страница о Первом сновидце', 'One of twelve. Read it.', 'Одна из двенадцати. Прочти её.')
t('item.dreamrift.story_page.of', 'Page of the First Dreamer, %s', 'Страница о Первом сновидце, %s')
item('villager_keepsake', 'Keepsake', 'Памятная вещица', 'Someone in this dream is looking for it.', 'Кто-то в этом сне её ищет.')
t('item.dreamrift.sleepwalker_spawn_egg', 'Sleepwalker Spawn Egg', 'Яйцо призыва спящего стража')
t('item.dreamrift.treasure_memory', 'Memory of a Buried Chest', 'Память о зарытом сундуке')
t('entity.dreamrift.sleepwalker', 'Sleepwalking Keeper', 'Спящий страж')
t('hud.dreamrift.window', 'The room where you lie', 'Комната, где ты лежишь')
t('message.dreamrift.spindle.loud', 'It hears you. Come on a quiet step.', 'Оно слышит тебя. Подойди тихим шагом.')
t('message.dreamrift.whereabouts', 'to the %s, some %s blocks away', 'на %s, блоков %s отсюда')
for k, en, ru in [('north', 'north', 'север'), ('north_east', 'north-east', 'северо-восток'), ('east', 'east', 'восток'), ('south_east', 'south-east', 'юго-восток'),
                  ('south', 'south', 'юг'), ('south_west', 'south-west', 'юго-запад'), ('west', 'west', 'запад'), ('north_west', 'north-west', 'северо-запад')]:
    t(f'compass.dreamrift.{k}', en, ru)
t('message.dreamrift.well.whisper', 'The well whispers: a place of dreams lies %s', 'Колодец шепчет: место снов лежит %s')
t('message.dreamrift.well.silent', 'The well is silent: nothing near', 'Колодец молчит: рядом ничего нет')
t('message.dreamrift.built.done', 'What you were building is finished, in the dream at least. You will wake inspired.', 'То, что ты строил, достроено, хотя бы во сне. Проснёшься с вдохновением.')
t('message.dreamrift.parrot', '%s repeats: %s', '%s повторяет: %s')
t('message.dreamrift.omen', 'An omen. %s', 'Знамение. %s')
t('omen.dreamrift.raid', 'A raid is near: the dark sign is on you.', 'Близок набег: на тебе дурное знамение.')
t('omen.dreamrift.trader', 'A wandering trader has come: %s.', 'Пришёл странствующий торговец: %s.')
t('omen.dreamrift.village', 'People live %s.', 'Люди живут %s.')
t('omen.dreamrift.temple', 'Old builders left a temple %s.', 'Древние строители оставили храм %s.')
t('omen.dreamrift.mine', 'An abandoned mine lies %s.', 'Заброшенная шахта лежит %s.')
t('omen.dreamrift.ship', 'A ship went down %s.', 'Корабль затонул %s.')
t('omen.dreamrift.abode', 'Those who walk asleep keep their abode %s.', 'Те, кто ходит во сне, держат обитель %s.')
t('omen.dreamrift.place', 'A place that dreams by itself lies %s.', 'Место, которое само видит сны, лежит %s.')
t('omen.dreamrift.nothing', 'It shows nothing you could walk to.', 'Оно не показывает ничего, до чего можно дойти.')
t('message.dreamrift.together.offered', 'You offer %s to share a dream', 'Ты предлагаешь %s общий сон')
t('message.dreamrift.together.asked', '%s offers to share a dream. Crouch and touch them with an empty hand to agree.', '%s предлагает общий сон. Присядь и коснись пустой рукой, чтобы согласиться.')
t('message.dreamrift.together.agreed', 'Agreed with %s: whoever falls asleep second beside the first comes into their dream. Two minutes.', 'Договорились с %s: кто уснёт вторым рядом с первым, попадёт в его сон. Две минуты.')
t('message.dreamrift.together.joined', '%s has come into your dream', '%s пришёл в твой сон')
t('message.dreamrift.star', 'A star for the constellations', 'Звезда для созвездий')
t('message.dreamrift.place.memory', 'The memory of this place has gathered. Touch it.', 'Память этого места собралась. Коснись её.')
t('message.dreamrift.place.vein', 'The miners never dug it out: %s, %s, at height %s. It glimmers till noon.', 'Шахтёры её не докопали: %s, %s, на высоте %s. До полудня она мерцает.')
t('message.dreamrift.place.treasure', 'You remember where the chest was buried: %s', 'Ты помнишь, где зарыт сундук: %s')
t('message.dreamrift.place.traps', 'You saw how the traps were set. They and the hiding place glimmer till noon.', 'Ты видел, как ставили ловушки. Они и тайник мерцают до полудня.')
t('message.dreamrift.place.portal', 'The builders were putting the portal together %s, at height %s.', 'Строители собирали портал %s, на высоте %s.')
t('message.dreamrift.story.seeks', 'It is looking for something it has lost. It lies somewhere in this dream.', 'Он ищет что-то потерянное. Оно лежит где-то в этом сне.')
t('message.dreamrift.story.found', 'It has what it was looking for. Something frightens it now: come into its dream another night.', 'Он получил то, что искал. Теперь его что-то пугает: приходи в его сон другой ночью.')
t('message.dreamrift.story.fears', 'It is afraid. This dream is its nightmare.', 'Ему страшно. Этот сон его кошмар.')
t('message.dreamrift.story.calmed', 'It is not afraid any more. Come once more: it has something to find.', 'Он больше не боится. Приди ещё раз: ему осталось кое-что найти.')
t('message.dreamrift.story.finds', 'It has found what it wanted. Speak to it.', 'Он нашёл то, что хотел. Заговори с ним.')
t('message.dreamrift.story.told', 'The story is told. From now on it will trade you this: %s', 'История рассказана. Отныне он продаёт тебе вот что: %s')
t('message.dreamrift.story.whole', 'All twelve pages are read. The story names an island beyond the Source.', 'Все двенадцать страниц прочитаны. История называет остров за Истоком.')
t('message.dreamrift.great.guardian', 'A drowned temple. The water lets you breathe and pulls you down.', 'Затопленный храм. Вода даёт дышать и тянет вниз.')
t('message.dreamrift.great.warden', 'No light here, and no sound.', 'Здесь нет ни света, ни звука.')
t('message.dreamrift.great.egg', 'It dreams of flying over the End.', 'Ему снится полёт над Краем.')
PLACE_TEXT = {
    'village': ('Morning. The square is being swept.', 'Утро. Площадь подметают.', 'Noon. Everyone has come out to the square.', 'Полдень. Все вышли на площадь.',
                'Evening. The feast: the best day this village has had.', 'Вечер. Праздник: лучший день этой деревни.',
                'The village remembers you now: three tokens, and its people will be kind for a day.', 'Деревня теперь тебя помнит: три жетона, и её жители день будут к тебе добры.'),
    'mineshaft': ('The mine is working. Shades of miners come down the gallery.', 'Шахта работает. По штреку идут тени шахтёров.', 'They follow a vein.', 'Они идут по жиле.',
                  'A cart leaves full. One vein they never reached.', 'Вагонетка уходит полной. До одной жилы они так и не дошли.',
                  'You saw the vein they did not reach. In the morning it will be marked.', 'Ты видел жилу, до которой они не дошли. Утром она будет помечена.'),
    'shipwreck': ('The last voyage. The storm is the mire: the harder you pull, the deeper.', 'Последний рейс. Шторм и есть трясина: чем сильнее рвёшься, тем глубже.', '', '', '', '',
                  'You saw where they buried the chest before the storm.', 'Ты видел, где они зарыли сундук до шторма.'),
    'temple': ('The builders lay the floor.', 'Строители кладут пол.', 'They set the traps and laugh.', 'Они ставят ловушки и смеются.',
               'They hide what the traps are for, and leave.', 'Они прячут то, ради чего ловушки, и уходят.',
               'You saw where every trap is. In the morning they will glimmer.', 'Ты видел, где стоит каждая ловушка. Утром они будут мерцать.'),
    'stronghold': ('The library is whole. Someone reads.', 'Библиотека цела. Кто-то читает.', 'The builders carry frames down a corridor.', 'Строители несут рамки по коридору.',
                   'The portal is put together, eye by eye.', 'Портал собран, глаз за глазом.',
                   'You know the way to the portal, and you carry a page out.', 'Ты знаешь дорогу к порталу и выносишь страницу.'),
    'ancient_city': ('The city before the fall. Silence is its rule: creep to the bell.', 'Город до падения. Его правило тишина: дойди крадучись до колокола.', '', '', '', '',
                     'The moment everything went out stays with you: an essence found nowhere else, and a page.', 'Миг, когда всё погасло, остаётся с тобой: эссенция, которой больше нигде нет, и страница.'),
    'end_city': ('The city before its builders left.', 'Город до ухода строителей.', 'They load the ship.', 'Они грузят корабль.', 'The ship still flies. So do you.', 'Корабль ещё летит. Ты тоже.',
                 'You fly in this dream, and a rare scrap goes with you.', 'В этом сне ты летаешь, и с тобой уходит редкий обрывок.'),
    'nether': ('A heavy dream. Here it is always a nightmare, and its rule is the dark.', 'Тяжёлый сон. Здесь он всегда кошмар, и его правило тьма.', '', '', '', '',
               'You have beaten the dark of this world.', 'Ты победил тьму этого мира.'),
}
for pid, (a1, b1, a2, b2, a3, b3, ra, rb) in PLACE_TEXT.items():
    t(f'place.dreamrift.{pid}.scene1', a1, b1)
    if a2:
        t(f'place.dreamrift.{pid}.scene2', a2, b2)
        t(f'place.dreamrift.{pid}.scene3', a3, b3)
    t(f'place.dreamrift.{pid}.reward', ra, rb)

t('story.dreamrift.title', 'Of the First Dreamer, page %s', 'О Первом сновидце, страница %s')
STORY = [
    ('There was one who would not lose his dreams on waking. Every morning he wept for what had melted, until he learned to carry a little of it out in a vial.',
     'Был человек, который не хотел терять сны при пробуждении. Каждое утро он плакал о том, что растаяло, пока не научился выносить немного в фиале.'),
    ('He set a carved board at the head of his bed, with a core of sleep in it, and from that night he was awake inside his sleep. He called the board a headboard and himself a dreamer.',
     'Он поставил у кровати резную доску с сердцевиной сна, и с той ночи бодрствовал внутри сна. Доску он назвал изголовьем, а себя сновидцем.'),
    ('His own dream became small to him. He walked to its edge and it threw him back, again and again, like a skin.',
     'Собственный сон стал ему мал. Он шёл к его краю, и край отбрасывал его снова и снова, как кожа.'),
    ('A nightmare lived in his dream. He struck it down a hundred nights and it came back a hundred times. On the hundred and first he stopped and looked at it, and it was gone.',
     'В его сне жил кошмар. Сто ночей он его бил, и сто раз кошмар возвращался. На сто первую он остановился и посмотрел на него, и кошмара не стало.'),
    ('From the sting it left he made a needle. With the needle he tore the edge, and beyond the edge there was no ground, only rivers of light running towards everyone who slept.',
     'Из жала, что от него осталось, он сделал иглу. Иглой он прорвал край, а за краем не было земли, только реки света, текущие ко всем, кто спит.'),
    ('He taught others. They built an abode in the hills and slept there in rows, and walked the rivers together, and the rivers were crowded and bright.',
     'Он научил других. Они построили обитель в холмах, спали там рядами и ходили по рекам вместе, и реки были людны и светлы.'),
    ('The rivers ran richer upstream. He went further each night, and each morning it took him longer to come back. His pupils lit candles by his body so that he would find the way.',
     'Вверх по течению реки были богаче. Каждую ночь он уходил дальше, и каждое утро возвращался дольше. Ученики жгли свечи у его тела, чтобы он нашёл дорогу.'),
    ('One morning he did not come back. The body breathed. They carried it down into a crypt, set three candles at its head and waited.',
     'Однажды утром он не вернулся. Тело дышало. Его снесли в крипту, поставили в головах три свечи и стали ждать.'),
    ('A body dreams even when no one is in it. The dream of his body had no dreamer, and it was hungry. It ate what lay nearest: the dreams of those who kept watch.',
     'Тело видит сны, даже когда в нём никого нет. У сна его тела не было сновидца, и сон был голоден. Он съел то, что было ближе: сны тех, кто сторожил.'),
    ('The keepers never woke again, and never quite slept. They walk the abode to this day. What stood up in the crypt when the candles burned was his nightmare, come back the hundred and second time.',
     'Стражи больше не проснулись и не уснули до конца. Они ходят по обители по сей день. А в крипте, когда горели свечи, встал его кошмар, вернувшийся в сто второй раз.'),
    ('The hunger went upstream after him, biting the rifts it passed. Where the rivers begin it made a nest of half-eaten dreams. That is the Eater. It is not a beast. It is a dream that lost the one who dreamt it.',
     'Голод ушёл вверх по течению за ним, надкусывая разломы по пути. Там, где начинаются реки, он свил гнездо из недоеденных снов. Это Пожиратель. Он не зверь. Он сон, потерявший своего сновидца.'),
    ('He is still there, past the nest, on an island beyond the Source, where no river carries. He is waiting for someone to bring him the way back. Whoever reads all twelve pages will know the island when they see it.',
     'Он всё ещё там, за гнездом, на острове за Истоком, куда не несёт ни одна река. Он ждёт, что кто-то принесёт ему дорогу назад. Кто прочтёт все двенадцать страниц, узнает этот остров, когда увидит.'),
]
for i, (en, ru) in enumerate(STORY):
    t(f'story.dreamrift.{i + 1}', en, ru)

entry('places', 'Places that dream', 'Особые места',
      'A moon glade: a ring of white flowers where moths stay all night, a basin fills faster, and one who lies down with a pillow gets an omen. A sleepy well, under a pointed roof of old boards: its water is moon water at night, and pollen thrown in makes it whisper where a place of dreams lies. A circle of dreamers, four gates of standing stones about a stone couch: all who sleep inside share one dream. A thin place, a ring of pale stone with crystal that hangs over its middle on nothing: at night the air trembles over it.',
      'Лунная поляна: кольцо белых цветов, где мотыли держатся всю ночь, купель наполняется быстрее, а лёгшему с подушкой приходит знамение. Сонный колодец под островерхой крышей из старых досок: ночью вода в нём лунная, а брошенная пыльца заставляет его шептать, где лежит место снов. Круг сновидцев, четверо ворот из стоячих камней вокруг каменного ложа: все, кто спит внутри, видят один сон. Тонкое место, кольцо бледного камня, над серединой которого кристалл висит ни на чём: ночью воздух над ним дрожит.')
entry('omen', 'Omens', 'Вещий сон',
      'Now and then an omen lies in your dream. Touched, it tells of something near: a building, a raid, a trader. On a moon glade it comes every time.',
      'Изредка в твоём сне лежит знамение. Коснись его, и оно скажет о чём-то близком: о постройке, о набеге, о торговце. На лунной поляне оно приходит всякий раз.')
entry('window', 'The window', 'Окно из сна',
      'In your dream there is a window into the room where your body lies. Stand by it and look: you see the room from above and everyone in it. Red is what would harm you, blue is a player.',
      'В твоём сне есть окно в комнату, где лежит тело. Встань рядом и смотри: видна комната сверху и все, кто в ней. Красным то, что может навредить, синим игрок.')
entry('pets', 'Pets in a dream', 'Питомец во сне',
      'A pet that sits or sleeps beside you comes into your dream. A wolf fights the shades, a cat shows lodes and guests, a parrot repeats the hint of a nightmare. What happens to it there does not happen to it here.',
      'Питомец, который сидит или спит рядом, идёт в твой сон. Волк дерётся с тенями, кошка показывает залежи и гостей, попугай повторяет подсказку кошмара. Что случится с ним там, не случится с ним здесь.')
entry('together', 'A dream for two', 'Сон вдвоём',
      'Crouch and touch another dreamer with an empty hand; when they do the same, it is agreed. Whoever falls asleep second, within four blocks of the first, comes into their dream as an ally. The dream is the first one\'s, and goes out when they wake.',
      'Присядь и коснись другого сновидца пустой рукой; когда он ответит тем же, вы договорились. Кто уснёт вторым в четырёх блоках от первого, попадёт в его сон союзником. Сон принадлежит первому и гаснет, когда тот проснётся.')
entry('diary_more', 'More of the day', 'Ещё о дневнике дня',
      'Traded with a villager: it stands in your dream behind a stall. Built much: a copy of the building, with gaps; fill them and wake inspired. Tamed or bred an animal: it leads you to dreams. Beat a boss or a raid: a feast, and a trophy that stays for good.',
      'Торговал с жителем: он стоит во сне за прилавком. Много строил: копия постройки с пробелами; заполни их и проснёшься с вдохновением. Приручил или вывел животное: оно ведёт к грёзам. Победил босса или набег: праздник и трофей, который остаётся навсегда.')
entry('villagers', 'The dreamers of a village', 'Сновидцы деревни',
      'A villager has a story three dreams long, one dream a night. In the first it looks for something: find it and bring it. In the second it is afraid: beat its nightmare. In the third it finds what it wanted, and opens you a trade no one else has.',
      'У жителя есть история из трёх снов, по сну за ночь. В первом он что-то ищет: найди и принеси. Во втором боится: победи его кошмар. В третьем находит то, что хотел, и открывает сделку, которой нет больше ни у кого.')
entry('place_dreams', 'Dreams of places', 'Сны мест',
      'Lie down with a travel pillow inside a building, and you see its dream instead of yours: three scenes of its history, then its memory to take. Each building once. Villages, mines, wrecks, temples, strongholds, ancient cities, End cities; and the Nether, which always dreams a nightmare.',
      'Ляг с походной подушкой внутри постройки, и вместо своего сна увидишь её сон: три сцены её истории, потом её память. Каждая постройка один раз. Деревни, шахты, корабли, храмы, крепости, древние города, города Края; и Незер, которому всегда снится кошмар.')
entry('great', 'Dreams of the great', 'Сны великих',
      'The Elder Guardian, put to sleep, dreams of a drowned temple. The Warden dreams where it stands: come to it on a quiet step with the spindle. The dragon\'s egg dreams of flight: touch it with the spindle. Each dream holds an essence found nowhere else.',
      'Усыплённый Древний страж видит затопленный храм. Варден видит сон стоя: подойди к нему тихим шагом с веретеном. Яйцо дракона видит полёт: коснись его веретеном. В каждом сне лежит эссенция, которой больше нигде нет.')
entry('abode', 'The abode of sleepwalkers', 'Обитель лунатиков',
      'A deserted cloister: cells under steep roofs, a walk of arches round a yard, a bell over the chapel. Its keepers walk it asleep and harm no one who creeps; run, or walk right up to one, and it wakes. In the chapel chest: a night candle, tangled thread, a page with a potion.',
      'Заброшенный монастырь: кельи под крутыми крышами, галерея с арками вокруг двора, колокол над часовней. Его стражи ходят во сне и не трогают того, кто крадётся; пробеги рядом или подойди вплотную, и страж проснётся. В сундуке часовни: ночная свеча, спутанная нить, страница с зельем.')
entry('story', 'The First Dreamer', 'Первый сновидец',
      'Twelve pages tell where the Eater of dreams came from. Pages read stay read.',
      'Двенадцать страниц рассказывают, откуда взялся Пожиратель снов. Прочитанное остаётся прочитанным.')
