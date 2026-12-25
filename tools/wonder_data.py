# The wonders of a dream: their sounds, the one block of theirs, their names, their chapter of the book and their deeds. gen_data.py runs this in three goes (WONDER says which).
_WONDERS = [
    # (id, English, Russian)
    ('whale', 'the great whale', 'большой кит'), ('moon', 'the near moon', 'близкая луна'), ('sleeper', 'the sleeper on the horizon', 'спящий на горизонте'), ('hand', 'the hand', 'рука'),
    ('door', 'the door on the horizon', 'дверь на горизонте'), ('walk', 'the procession', 'шествие'), ('ship', 'the ship', 'корабль'), ('tree', 'the star tree', 'звёздное дерево'),
    ('over', 'the dream overhead', 'сон наверху'), ('tide', 'the tide', 'прилив'), ('door_pair', 'the two doors', 'две двери'), ('stair_home', 'the stair', 'лестница'),
    ('small_house', 'the small dream', 'маленький сон'), ('great_table', 'the great table', 'большой стол'), ('air_walk', 'the way through the air', 'дорога по воздуху'),
    ('water_ball', 'the ball of water', 'водяной шар'), ('light_column', 'the column of light', 'столб света'), ('bed_field', 'the field of beds', 'поле кроватей'),
    ('parlour', 'the room without walls', 'комната без стен'), ('swing', 'the swing', 'качели'), ('music_far', 'the far music', 'далёкая музыка'), ('red_thread', 'the red thread', 'красная нить'),
    ('back_turned', 'the one at the edge', 'сидящий у края'), ('pet_speaks', 'the talking pet', 'говорящий питомец'), ('crowd', 'the crowd', 'толпа'), ('star_fell', 'the fallen star', 'упавшая звезда'),
    ('snow_tree', 'the snow under the tree', 'снег под деревом'), ('fish_air', 'the fish in the air', 'рыбы в воздухе'), ('rain_up', 'the rising rain', 'дождь вверх'),
    ('words', 'the words of fireflies', 'слова из светляков'), ('petals', 'the flowers in your steps', 'цветы в следах'), ('ripple', 'the ground like water', 'земля как вода'),
    ('feathers', 'the feathers', 'перья'), ('lanterns', 'the lanterns', 'фонарики'), ('paper_birds', 'the paper birds', 'бумажные птицы'), ('wave_self', 'the other shore', 'другой берег'),
    ('late_shadow', 'the late shadow', 'отставшая тень'), ('dawn_twice', 'the false dawn', 'ложный рассвет'), ('moth_shape', 'the shapes of moths', 'фигуры из мотылей'),
    ('breath', 'the breath that is seen', 'видимое дыхание')]
_WONDER_SOUNDS = [
    # (event, family, whether it is long, English, Russian)
    ('met', 'wonder_met1', False, 'Something is noticed', 'Что-то замечено'), ('door', 'wonder_door1', False, 'Door swings', 'Дверь распахивается'), ('thread', 'wonder_thread', False, 'Find chimes', 'Звенит находка'),
    ('star_lands', 'wonder_star_lands', False, 'Star falls', 'Падает звезда'), ('swing', 'wonder_swing1', False, 'Swing creaks', 'Скрипят качели'), ('whale', 'wonder_whale1', False, 'Great whale sings', 'Поёт большой кит'),
    ('sleeper', 'wonder_sleeper1', False, 'Distant breathing', 'Далёкое дыхание'), ('hand', 'wonder_hand1', False, 'Something moves in the sky', 'Движение в небе'),
    ('hand_sets', 'wonder_hand_sets1', False, 'House is set down', 'Дом ставят на землю'), ('giant_door', 'wonder_giant_door1', False, 'Huge door creaks', 'Скрипит огромная дверь'),
    ('walk', 'wonder_walk', False, 'Many footsteps', 'Множество шагов'), ('walk_answers', 'wonder_walk_answers', False, 'Procession answers', 'Шествие отвечает'),
    ('ship', 'wonder_ship1', False, "Ship's bell rings", 'Бьёт корабельный колокол'), ('tree', 'wonder_tree1', False, 'Star falls from the tree', 'Звезда падает с дерева'),
    ('tide', 'wonder_tide', False, 'Tide murmurs', 'Шумит прилив'), ('moon', 'wonder_moon', False, 'Moon hums', 'Гудит луна'), ('rain_up', 'wonder_rain_up', False, 'Rain rises', 'Дождь идёт вверх'),
    ('rain_about', 'wonder_rain_about', False, 'Rain falls', 'Идёт дождь'), ('wings', 'wonder_wings1', False, 'Paper wings rustle', 'Шелестят бумажные крылья'),
    ('lantern', 'wonder_lantern1', False, 'Paper lantern rises', 'Поднимается фонарик'), ('ripple', 'wonder_ripple1', False, 'Ground ripples', 'По земле идут круги'),
    ('bloom', 'wonder_bloom1', False, 'Flower opens', 'Распускается цветок'), ('column', 'wonder_column', False, 'Light hums', 'Гудит свет'), ('crowd', 'wonder_crowd', False, 'Crowd murmurs', 'Гул толпы'),
    ('music', 'wonder_music', False, 'Distant music box plays', 'Играет далёкая шкатулка'), ('pet', 'wonder_pet1', False, 'Pet speaks', 'Говорит питомец'), ('breath', 'wonder_breath1', False, 'Exhale', 'Выдох'),
    ('dawn', 'wonder_dawn', False, 'Birds sing', 'Поют птицы'), ('letters', 'wonder_letters1', False, 'Fireflies gather', 'Собираются светляки'), ('snow', 'wonder_snow', False, 'Snow falls', 'Падает снег')]

if WONDER == 'data':
    SOUNDS.update({f'wonder.{e}': ([f], long_) for e, f, long_, _, _ in _WONDER_SOUNDS})
    # water that hangs where it is put: the game draws it as it draws water, so the block has nothing of its own but the splinters it never leaves
    w(f'{A}/blockstates/wonder_water.json', {'variants': {'': {'model': f'{M}:block/wonder_water'}}})
    w(f'{A}/models/block/wonder_water.json', {'textures': {'particle': 'minecraft:block/water_still'}})

if WONDER == 'lang':
    for e, _, _, en, ru in _WONDER_SOUNDS:
        t(f'subtitles.{M}.wonder.{e}', en, ru)
    for i, en, ru in _WONDERS:
        t(f'wonder.{M}.{i}', en, ru)
    t(f'block.{M}.wonder_water', 'Water', 'Вода')
    t(f'entity.{M}.wonder_swing', 'Swing', 'Качели')
    t(f'sonnik.{M}.wonders.note', 'Met: %s/%s. %s', 'Встречено: %s/%s. %s')
    for n, (en, ru) in enumerate([('I am asleep too. Tell no one', 'Я тоже сплю. Никому не говори'), ('The fish at home is better', 'Дома рыба вкуснее'), ('You talk in your sleep', 'Ты разговариваешь во сне'),
                                  ('I know where the door is. I will not say', 'Я знаю, где дверь, но не скажу'), ('It is warm at your feet', 'У тебя в ногах тепло'),
                                  ('Somebody walks about the house at night. It is me', 'Ночью по дому кто-то ходит. Это я'), ('In the morning I will be silent again', 'Утром я опять буду молчать'),
                                  ('Do not wake up yet', 'Не просыпайся пока')], 1):
        t(f'wonder.{M}.pet.{n}', en, ru)

if WONDER == 'book':
    bch('wonders', 'sleep', mc('ender_eye'), 'Notice something in your dream that no waking place has', 'Заметьте в своём сне то, чего не бывает наяву', ('Wonders of a dream', 'Чудеса сна'))
    tx('''## What they are
In **a dream of your own**, if there is no nightmare in it, there may be things that no waking place has. One of them may be huge and far off, up to three are small and near. Those you have not met yet come first. **They do no harm, and nothing has to be done with them.**

For the first meeting with each kind you are given **three dreams**. To notice a far one, look at it for a second or two. Come up to a near one, or try it. Which you have met is written on the first page of this chapter.

In the dreams of creatures and in nightmares there are none.''',
       '''## Что это такое
В **своём сне**, если в нём нет кошмара, бывает то, чего нет ни в одном месте наяву. Одно чудо может быть огромным и далёким, ещё до трёх — маленькими и близкими. Сначала попадаются те, которых ты ещё не видел. **Вреда от них нет, и делать с ними ничего не обязательно.**

За первую встречу с каждым дают **три грёзы**. Чтобы заметить далёкое, посмотри на него секунду-другую. К близкому подойди или попробуй его. Какие ты уже встретил, написано в начале этой главы.

В снах существ и в кошмарах чудес не бывает.''')
    tx('''## Far off
**A whale** as large as a hill rises out of the mist and passes under the islands. **A ship** sails by. **A tree** grows stars, and the ripe ones fall.

**You** are asleep on the horizon, in your own bed. Your own **hand** puts a house on an islet, and later takes it away.

**The moon** comes nearer while you are not looking at it.

**A door** on the horizon opens with the night: the wider it is open, the nearer the morning.

**People with lanterns** go by along the edge of the sky. Wave to them (strike the air), and they will answer.

**The same dream** hangs overhead, upside down, and you walk about in it.

**The mist** rises up to the islands and falls back. While it is high it lifts you up again, and you cannot fall out of the dream.''',
       '''## Далёкие
**Кит** величиной с гору поднимается из тумана и проходит под островами. Мимо идёт **корабль**. На **дереве** растут звёзды, спелые падают.

**Ты сам** спишь на горизонте, в своей кровати. Твоя же **рука** ставит на островок дом, а потом забирает его.

**Луна** подходит ближе, пока ты на неё не смотришь.

**Дверь** на горизонте открывается вместе с ночью: чем шире она открыта, тем ближе утро.

По краю неба идут **люди с фонарями**. Помаши им (ударь по воздуху), и они ответят.

Наверху вверх ногами висит **тот же сон**, и ты в нём ходишь.

**Туман** поднимается до самых островов и отступает. Пока он высоко, он выносит тебя наверх, и выпасть из сна нельзя.''')
    tx('''## Near ones, to be used
**Two doors** without walls lead to one another: open one and go through.

**A stair** goes up to a small cloud with a hole in it. Jump into the hole, and you land on your bed.

**An islet no path leads to.** From the edge that faces it the air will bear you across, as long as you do not look down.

**A column of light** lifts whoever steps into it. Crouch to come down. **A ball of water** hangs in the air: one can swim in it. **The swing** carries you out over the edge.

**A red thread** runs from the bed. At its end lie two dream threads and six dreams.

**Somebody sits at the edge** with their back to you. Come up at a walk and stand beside them for a few seconds: they leave five dreams. From one who runs they are gone at once.

**A crowd** stands about one spot. Under it is a dream lode. Where **a star** has fallen there is a lode too, and four dreams over it.''',
       '''## Близкие, которыми можно пользоваться
**Две двери** без стен ведут одна в другую: открой любую и пройди.

**Лестница** ведёт на маленькое облако с дырой. Прыгни в дыру — и окажешься на своей кровати.

**Островок, к которому нет дороги.** С края, который к нему обращён, тебя удержит воздух, пока ты не смотришь вниз.

**Столб света** поднимает того, кто в него вошёл. Чтобы опуститься, пригнись. **Водяной шар** висит в воздухе, в нём можно плавать. **Качели** выносят далеко за край.

**Красная нить** тянется от кровати. На её конце лежат две нити сна и шесть грёз.

**Кто-то сидит у края** спиной к тебе. Подойди шагом и постой рядом несколько секунд: он оставит пять грёз. От бегущего он исчезает сразу.

**Толпа** стоит вокруг одного места. Под ним жила грёз. Там, где упала **звезда**, тоже жила, а над ней четыре грёзы.''')
    tx('''## Near ones, to be looked at
**A small dream** stands on a table: everything in it is as it is here, and you are there too. Look round when you bend over it.

**The far music** falls silent when you face it. Turn your back to it, and it plays.

**The lanterns** rise while you look up. **The feathers** stop in the air while you look at them. **The paper birds** settle beside whoever stands still. Somebody **on the other shore** does what you do. **A pet** that has come along may say something when it is touched.

There is also a table for a giant, a field of beds, a room without walls, snow under one tree only, rain that goes upwards, fish in the air, words made of fireflies, shapes made of moths, flowers in your steps, ground that runs in rings, a shadow that comes late, breath one can see, and a dawn that is taken back.

The keeper of a server can switch all of them off: **"wonders": false** in **config/dreamrift.json**.''',
       '''## Близкие, на которые можно посмотреть
**Маленький сон** стоит на столе: в нём всё как здесь, и ты там тоже есть. Когда наклонишься к нему, оглянись.

**Далёкая музыка** стихает, если повернуться к ней лицом. Встань к ней спиной, и она заиграет.

**Фонарики** поднимаются, пока ты смотришь вверх. **Перья** замирают в воздухе, пока ты на них смотришь. **Бумажные птицы** садятся рядом с тем, кто стоит неподвижно. Кто-то **на другом берегу** делает то же, что и ты. **Питомец**, который пришёл в сон с тобой, может что-то сказать, если его коснуться.

А ещё бывают стол для великана, поле кроватей, комната без стен, снег под одним-единственным деревом, дождь вверх, рыбы в воздухе, слова из светляков, фигуры из мотылей, цветы в следах, земля, по которой идут круги, отставшая тень, видимое дыхание и рассвет, который передумал.

Хозяин сервера может выключить всё это: **"wonders": false** в файле **config/dreamrift.json**.''')

if WONDER == 'deeds':
    _never = {'done': {'trigger': 'minecraft:impossible'}}
    t(f'advancement.{M}.wonders_10.title', 'Eyes open', 'С открытыми глазами')
    t(f'advancement.{M}.wonders_10.desc', 'Meet 10 different wonders in your dreams', 'Встретьте в своих снах 10 разных чудес')
    t(f'advancement.{M}.wonders_all.title', 'Nothing left to dream of', 'Всё уже снилось')
    t(f'advancement.{M}.wonders_all.desc', f'Meet all {len(_WONDERS)} wonders', f'Встретьте все {len(_WONDERS)} чудес')
    _deed('wonders', 'rank_1', mc('ender_eye'), f'book.{M}.wonders.title', f'book.{M}.wonders.hint', 'task', _never)
    _deed('wonders_10', 'wonders', mc('spyglass'), f'advancement.{M}.wonders_10.title', f'advancement.{M}.wonders_10.desc', 'goal', _never)
    _deed('wonders_all', 'wonders_10', mc('end_crystal'), f'advancement.{M}.wonders_all.title', f'advancement.{M}.wonders_all.desc', 'challenge', _never)

if WONDER == 'lang':
    # what the fireflies write, besides one's own name
    for n, (en, ru) in enumerate([('SLEEP', 'СПИ'), ('HOME', 'ДОМ'), ('LOOK UP', 'НАВЕРХ'), ('TOMORROW', 'ЗАВТРА'), ('NOT HERE', 'НЕ ЗДЕСЬ'), ('REMEMBER', 'ВСПОМНИ'), ('WHO', 'КТО ТЫ'), ('YESTERDAY', 'ВЧЕРА')], 1):
        t(f'wonder.{M}.word.{n}', en, ru)
