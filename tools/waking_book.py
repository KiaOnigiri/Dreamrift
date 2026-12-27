# «A false awakening»: the section of the dream book about it. Half of it is written by the one it is about: his lines begin with '~ ', and the
# book sets them in another ink and leaning the other way. The words stand in book/<language>/waking.txt; here is which chapters there are, what belongs to
# them and how their pages lie. Run from gen_data.py after the other book_*.py, before book_finish().
bcat('waking', 'waking_coin')
BOOK_CATS[-1]['apart'] = True


def _wch(cid, icon, pages, items=()):
    """A chapter with so many pages of words."""
    bch('waking_' + cid, 'waking', icon, items=list(items))
    for _ in range(pages):
        tx()


_wch('coin', 'waking_coin', 5, ['waking_coin'])
_wch('mornings', mc('clock'), 4)
_wch('plain', mc('oak_door'), 3)
_wch('day_off', mc('egg'), 3)
_wch('yesterday', mc('leather_boots'), 3)
_wch('inside_out', mc('painting'), 2)
_wch('nobody', mc('white_wool'), 2)
_wch('eyes', 'waking_key', 3)
_wch('table', mc('bowl'), 3)
_wch('oddities', mc('spyglass'), 1)
_wch('checks', mc('lever'), 2)
_wch('lucid', mc('ender_eye'), 2)
_wch('double', mc('player_head'), 0)
mob('waking_double', scale=36); tx(); tx(); tx()
_wch('guard', mc('shield'), 2)
_wch('errands', mc('iron_hoe'), 3)
_wch('together', 'dream_spindle', 2)
_wch('face', 'waking_face', 0, ['waking_face'])
spot(['waking_face'])

# ================================================================ what the book notes of its reader
t(f'sonnik.{M}.waking_mornings.note', 'Completed: %s/7. Seen through: %s', 'Пройдено: %s/7. Распознано: %s')
t(f'sonnik.{M}.waking_oddities.note', '## Found: %s/%s', '## Найдено: %s/%s')
t(f'sonnik.{M}.waking_checks.note', '## Learned: %s/5', '## Выучено: %s/5')
t(f'sonnik.{M}.waking_table.note', 'Best talk: %s right out of 9', 'Лучший разговор: верно %s из 9')
t(f'sonnik.{M}.waking_guard.note', 'Driven off by the bed: %s', 'Отбито у кровати: %s')
t(f'sonnik.{M}.waking_double.note', '~ Dreams of yours that I have: %s. Things of yours: %s. I write everything down.', '~ Твоих грёз у меня: %s. Твоих вещей: %s. Я всё записываю.')
for _c, _en, _ru in [('read', 'Read twice', 'Прочитать дважды'), ('clock', 'Clock twice', 'Часы дважды'), ('lever', 'Lever', 'Рычаг'), ('jump', 'Jump', 'Прыжок'), ('hands', 'Hands', 'Руки')]:
    t(f'check.{M}.{_c}', _en, _ru)
for _o, _en, _ru in [
        ('door_extra', 'Extra door', 'Лишняя дверь'),
        ('door_wood', 'Door made of different wood', 'Дверь из другого дерева'),
        ('door_hinge', 'Door hinged on the other side', 'Дверь открывается в другую сторону'),
        ('door_late', 'Delayed door sound', 'Звук двери запаздывает'),
        ('window_blind', 'Wall in place of a window', 'Стена на месте окна'),
        ('window_colour', 'Stained glass in a window', 'Окрашенное стекло в окне'),
        ('window_night', 'Night behind one window', 'Ночь за одним из окон'),
        ('window_deep', 'Deep water behind a window', 'Глубокая вода за окном'),
        ('face_window', 'Someone behind a window', 'Кто-то стоит за окном'),
        ('fish_air', 'Fish swimming outside a window', 'Рыба плавает за окном'),
        ('chest_mirror', 'Mirrored chest contents', 'Вещи в сундуке лежат зеркально'),
        ('bed_other', 'Bed of a different colour', 'Кровать другого цвета'),
        ('bed_second', 'Second bed next to yours', 'Вторая кровать рядом с вашей'),
        ('bed_outside', 'Bed outdoors', 'Кровать на улице'),
        ('torch_over', 'Torch on the opposite wall', 'Факел на противоположной стене'),
        ('flame_blue', 'Blue fire', 'Синий огонь'),
        ('furnace_lit', 'Furnace burning by itself', 'Печь горит сама'),
        ('smoke_down', 'Smoke going down', 'Дым идёт вниз'),
        ('flames_lean', 'Slanted flames', 'Пламя наклонено'),
        ('pot_other', 'Different flower in a pot', 'Другой цветок в горшке'),
        ('carpet_shift', 'Carpet moved to the side', 'Ковёр сдвинут в сторону'),
        ('stair_turned', 'Stairs facing the wrong way', 'Ступеньки повёрнуты не туда'),
        ('ladder_gap', 'Gap in a ladder', 'В лестнице не хватает блока'),
        ('shelf_bare', 'Empty bookshelf', 'Книжная полка без книг'),
        ('grass_indoors', 'Grass growing indoors', 'Трава растёт в доме'),
        ('tree_indoors', 'Tree growing indoors', 'Дерево растёт в доме'),
        ('table_over', 'Furniture on the ceiling', 'Мебель на потолке'),
        ('cake_bitten', 'Partly eaten cake', 'Начатый торт'),
        ('webs_years', 'Cobwebs in the corners', 'Паутина в углах'),
        ('walls_mossy', 'Mossy walls', 'Мох на стенах'),
        ('sign_name', 'Your name misspelled on a sign', 'Ошибка в вашем имени на табличке'),
        ('sign_shift', 'Sign text that changes', 'Текст на табличке меняется'),
        ('painting_other', 'Different painting', 'Другая картина'),
        ('painting_down', 'Painting upside down', 'Картина висит вверх ногами'),
        ('frame_turned', 'Item upside down in its frame', 'Предмет в рамке вверх ногами'),
        ('frames_clocks', 'Clocks in all item frames', 'Часы во всех рамках'),
        ('clock_back', 'Clock running backwards', 'Часы идут назад'),
        ('stand_watches', 'Armour stand turning towards you', 'Стойка для брони поворачивается к вам'),
        ('item_hangs', 'Item hanging in the air', 'Предмет висит в воздухе'),
        ('drop_hangs', 'Drop of water hanging in the air', 'Капля воды висит в воздухе'),
        ('footprints', 'Wet footprints ending at a wall', 'Мокрые следы обрываются у стены'),
        ('well_up', 'Column of water', 'Вода стоит столбом'),
        ('crops_swapped', 'Ripe and unripe crops swapped', 'Спелые и неспелые посевы поменялись местами'),
        ('gate_gone', 'Missing fence gate', 'В заборе нет ворот'),
        ('path_shift', 'Path moved to the side', 'Тропинка сдвинута в сторону'),
        ('tree_near', 'Tree closer to the house', 'Дерево стоит ближе к дому'),
        ('leaves_other', 'Flowering leaves on another tree', 'Цветущая листва на другом дереве'),
        ('leaves_up', 'Leaves falling upwards', 'Листья падают вверх'),
        ('roof_snow', 'Snow in a warm biome', 'Снег в тёплом биоме'),
        ('house_far', 'Copy of your house in the distance', 'Копия вашего дома вдалеке'),
        ('rain_alone', 'Rain in one spot', 'Дождь в одном месте'),
        ('shadow_sun', 'Shadows pointing towards the sun', 'Тени направлены к солнцу'),
        ('sun_west', 'Sunrise in the west', 'Солнце встаёт на западе'),
        ('moon_day', 'Extra moon', 'Лишняя луна'),
        ('sky_seam', 'Seam in the sky', 'Шов на небе'),
        ('pet_backwards', 'Mob walking backwards', 'Моб ходит задом наперёд'),
        ('cat_shadow', 'Mob with a human shadow', 'У моба тень человека'),
        ('voice_other', 'Mob making the wrong sounds', 'Моб издаёт чужие звуки'),
        ('coat_other', 'Mob of a different colour', 'Моб другого окраса'),
        ('all_stare', 'All mobs looking at you', 'Все мобы смотрят на вас'),
        ('pet_name', 'Misspelled mob name', 'Ошибка в имени моба'),
        ('rooster_low', 'Chicken crowing like a rooster', 'Курица кричит петухом'),
        ('beast_roof', 'Mob on the roof', 'Моб на крыше'),
        ('beast_big', 'Oversized mob', 'Слишком большой моб'),
        ('beast_small', 'Undersized mob', 'Слишком маленький моб'),
        ('twin', 'Two identical mobs', 'Два одинаковых моба'),
        ('steps_extra', 'Extra footstep', 'Лишний звук шага'),
        ('steps_early', 'Footsteps heard too early', 'Звук шагов раньше шагов'),
        ('steps_other', 'Footsteps of another block', 'Звук шагов по другому блоку'),
        ('hand_left', 'Hand on the other side', 'Рука с другой стороны')]:
    t(f'oddity.{M}.{_o}', _en, _ru)
# every wrong thing there is has a name, and there is a name for nothing else
_there = set(_re.findall(r'(?:made\(|shown\(|new Oddity\()"([a-z_]+)"', open(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'src', 'main', 'java', 'com', 'windykindy49', 'dreamrift',
                                                                                  'waking', 'Oddities.java'), encoding='utf-8').read()))
_named = {k.split('.')[2] for k in EN if k.startswith(f'oddity.{M}.')}
if _there != _named:
    sys.exit('waking: oddities without a name, or names without an oddity: ' + ', '.join(sorted(_there ^ _named)))
