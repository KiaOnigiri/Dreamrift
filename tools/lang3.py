# The words of the third stage. Run from gen_data.py after lang.py, which gives it t, item and entry.
item('dream_thread', 'Dream Thread', 'Нить грёз')
item('moon_water', 'Moon Water', 'Лунная вода')
item('dream_essence', 'Essence of a Dream', 'Эссенция сна')
t('item.dreamrift.dream_essence.of', 'Essence of a Dream: %s', 'Эссенция сна: %s')
item('nightmare_scrap', 'Scrap of a Nightmare', 'Обрывок кошмара')
item('nightmare_seed', 'Seed of Nightmare', 'Семя кошмара')
item('potion_page', 'Page with a Potion Recipe', 'Страница с рецептом зелья')
item('lullaby_flute', 'Lullaby Flute', 'Колыбельная флейта')
item('sleepy_tea', 'Sleepy Tea', 'Сонный чай')
item('sleepy_dart', 'Sleepy Dart', 'Сонный дротик')
item('nightmare_blade', 'Blade of the Nightmare', 'Клинок кошмара')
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
    ('chase', 'The Chase', 'Погоня', 'The floor is scored with the footprints of those who ran. Running did not save them.', 'Пол исчерчен следами бегущих. Бег их не спас.'),
    ('darkness', 'The Dark', 'Тьма', 'A flame lives while it is looked at.', 'Огонь живёт, пока на него смотрят.'),
    ('doors', 'The Doors', 'Двери', 'Every sign says the same. The way out is the way you came in.', 'Все таблички одинаковые. Выход там, где ты вошёл.'),
    ('falling', 'The Fall', 'Падение', 'There is nothing to hold on to, and holding on is what hurts.', 'Держаться не за что, и больно именно держаться.'),
    ('silence', 'The Silence', 'Тишина', 'It hears every careless step. A sound made on purpose is another matter.', 'Оно слышит каждый неосторожный шаг. Шум, сделанный нарочно, совсем другое дело.'),
    ('lateness', 'Being Late', 'Опоздание', 'The faster you go, the faster it leaves. Count the strokes.', 'Чем быстрее идёшь, тем быстрее оно уходит. Считай удары.'),
    ('double', 'The Double', 'Двойник', 'It does only what you do.', 'Оно делает только то, что делаешь ты.'),
    ('mire', 'The Mire', 'Трясина', 'It holds those who pull.', 'Оно держит тех, кто рвётся.'),
    ('familiar', 'A Familiar Face', 'Знакомое лицо', 'Everything real casts a shadow.', 'Всё настоящее отбрасывает тень.'),
]
for fid, en, ru, hen, hru in FEARS:
    t(f'fear.dreamrift.{fid}', en, ru)
    t(f'fear.dreamrift.{fid}.hint', hen, hru)



for key, en, ru in [
    ('block.spinning_wheel.spin', 'Wheel spins', 'Крутится прялка'), ('block.dream_still.bubble', 'Still bubbles', 'Булькает куб'), ('block.station.done', 'Work is done', 'Работа закончена'),
    ('block.moon_basin.fill', 'Moon basin fills', 'Купель наполняется'), ('block.music_box.play', 'Music box plays', 'Играет шкатулка'), ('block.wind_chimes.ring', 'Wind chimes ring', 'Звенят колокольчики'),
    ('item.lullaby_flute.play', 'Flute plays a lullaby', 'Флейта играет колыбельную'), ('item.nightmare_seed.plant', 'Seed takes', 'Семя приживается'),
    ('entity.nightmare.ambient', 'Nightmare breathes', 'Кошмар дышит'), ('entity.nightmare.hurt', 'Nightmare recoils', 'Кошмар отшатывается'), ('entity.nightmare.death', 'Nightmare is driven off', 'Кошмар отогнан'),
    ('entity.nightmare.strike', 'Nightmare strikes', 'Кошмар бьёт'), ('entity.nightmare.lunge', 'Nightmare lunges', 'Кошмар бросается'), ('entity.nightmare.fade', 'Nightmare wavers', 'Кошмар колеблется'),
    ('dream.nightmare_solved', 'Rule is beaten', 'Правило побеждено'), ('dream.clock_strike', 'Clock strikes', 'Бьют часы'), ('ambient.nightmare', 'Nightmare hums', 'Гул кошмара')]:
    t(f'subtitles.{M}.{key}', en, ru)

# ================================================================ the rest of the third stage
item('night_candle', 'Night Candle', 'Ночная свеча')
t('block.dreamrift.night_candle', 'Night Candle', 'Ночная свеча')
t('block.dreamrift.dream_gap', 'Gap in a Dream', 'Пробел во сне')
item('story_page', 'Page of the First Dreamer', 'Страница о Первом сновидце')
t('item.dreamrift.story_page.of', 'Page of the First Dreamer, %s', 'Страница о Первом сновидце, %s')
item('villager_keepsake', 'Keepsake', 'Памятная вещица')
t('item.dreamrift.sleepwalker_spawn_egg', 'Sleepwalker Spawn Egg', 'Яйцо призыва спящего стража')
t('item.dreamrift.treasure_memory', 'Memory of a Buried Chest', 'Память о зарытом сундуке')
t('entity.dreamrift.sleepwalker', 'Sleepwalking Keeper', 'Спящий страж')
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

