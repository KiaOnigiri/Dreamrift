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

if WONDER == 'deeds':
    _never = {'done': {'trigger': 'minecraft:impossible'}}
    t(f'advancement.{M}.wonders_10.title', 'Eyes open', 'С открытыми глазами')
    t(f'advancement.{M}.wonders_10.desc', 'Meet 10 different wonders in your dreams', 'Встретьте в своих снах 10 разных чудес')
    t(f'advancement.{M}.wonders_all.title', 'Nothing left to dream of', 'Всё уже снилось')
    t(f'advancement.{M}.wonders_all.desc', f'Meet all {len(_WONDERS)} wonders', f'Встретьте все {len(_WONDERS)} чудес')
    _deed('wonders', 'rank_1', mc('ender_eye'), f'sonnik.{M}.wonders.title', f'book.{M}.wonders.hint', 'task', _never)
    _deed('wonders_10', 'wonders', mc('spyglass'), f'advancement.{M}.wonders_10.title', f'advancement.{M}.wonders_10.desc', 'goal', _never)
    _deed('wonders_all', 'wonders_10', mc('end_crystal'), f'advancement.{M}.wonders_all.title', f'advancement.{M}.wonders_all.desc', 'challenge', _never)

if WONDER == 'lang':
    # what the fireflies write, besides one's own name
    for n, (en, ru) in enumerate([('SLEEP', 'СПИ'), ('HOME', 'ДОМ'), ('LOOK UP', 'НАВЕРХ'), ('TOMORROW', 'ЗАВТРА'), ('NOT HERE', 'НЕ ЗДЕСЬ'), ('REMEMBER', 'ВСПОМНИ'), ('WHO', 'КТО ТЫ'), ('YESTERDAY', 'ВЧЕРА')], 1):
        t(f'wonder.{M}.word.{n}', en, ru)
