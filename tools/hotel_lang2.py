# The words of the floors 21 to 60. Read at the end of hotel_lang.py, in its names.
for c, (ce, _, cr) in _C.items():
    tb(f'hotel_climb_{c}', f'{ce} Carpet Runner up the Wall', f'{cr} ковровая дорожка на стене')
    tb(f'hotel_laid_{c}', f'{ce} Carpet Runner in Water', f'{cr} ковровая дорожка в воде')
    tb(f'hotel_turned_runner_{c}', f'{ce} Carpet Runner on the Ceiling', f'{cr} ковровая дорожка на потолке')
    tb(f'hotel_turned_laid_{c}', f'{ce} Carpet Runner on the Ceiling', f'{cr} ковровая дорожка на потолке')
for n, en, ru in [
        ('sheet', 'Hanging Sheet', 'Простыня на верёвке'), ('garden_glass', 'Winter Garden Glass', 'Стекло зимнего сада'), ('ivy', 'Ivy', 'Плющ'), ('gilt', 'Gilt Moulding', 'Золочёная лепнина'), ('through_door', 'Linked Door', 'Сквозная дверь'),
        ('high_water', 'Standing Water', 'Стоячая вода'), ('drop', 'Still Raindrop', 'Застывшая капля'), ('drizzle', 'Still Drizzle', 'Застывшая морось'), ('canvas', 'Painted Canvas', 'Холст картины'), ('flat', 'Painted Figure', 'Нарисованная фигура'),
        ('bud', 'Door Bud', 'Бутон двери')]:
    tb('hotel_' + n, en, ru)
# (what hangs head down, or floats, is called as it is called the right way up; what is flat is a colour out of a picture)
for _k, _v in list(EN.items()):
    if _k.startswith(f'block.{M}.hotel_') and not any(_k.startswith(f'block.{M}.hotel_{x}') for x in ('turned_', 'float_', 'climb_', 'laid_')):
        _n = _k[len(f'block.{M}.hotel_'):]
        tb('hotel_turned_' + _n, _v + ' Upside Down', RU[_k] + ' (вверх ногами)')
        tb('hotel_float_' + _n, _v + ' Afloat', RU[_k] + ' (в воде)')

for n, en, ru in [
        ('mint', 'Mint from the Pillow', 'Конфета с подушки'), ('livery_cap', 'Livery Cap', 'Фуражка ливреи'), ('livery_coat', 'Livery Coat', 'Китель ливреи'), ('watering_can', 'Watering Can', 'Лейка'), ('plan_lift', 'Drawing: Lift', 'Чертёж: лифт'),
        ('matron_spawn_egg', 'Matron Spawn Egg', 'Яйцо призыва кастелянши'), ('oversleeper_spawn_egg', 'Oversleeper Spawn Egg', 'Яйцо призыва заспавшегося')]:
    ti('hotel_' + n, en, ru)
for n, en, ru in [('matron', 'Matron', 'Кастелянша'), ('oversleeper', 'Oversleeper', 'Заспавшийся'), ('neighbour', 'Neighbour', 'Сосед'), ('shade', 'Shadow behind a Sheet', 'Тень за простынёй'), ('reflection', 'Reflection', 'Отражение'),
                  ('giant', 'Giant', 'Великан'), ('breath', 'Breathing Walls', 'Дышащие стены')]:
    t(f'entity.{M}.hotel_{n}', en, ru)
t(f'screen.{M}.hotel_dial.done', 'Call', 'Позвонить')
t(f'screen.{M}.hotel_dial.none', 'Hang up', 'Повесить трубку')
t(f'screen.{M}.hotel_floors.floor', 'Floor %s', 'Этаж %s')

for _l in '''
block.hotel_phone.pick | Handset lifted | Трубку сняли
block.hotel_phone.dial | Telephone dials | Телефон набирает номер
block.hotel_phone.tone | Long tones in the handset | Долгие гудки в трубке
block.hotel_phone.engaged | Short tones in the handset | Короткие гудки в трубке
block.hotel_phone.dead | Line goes dead | Связь пропадает
block.hotel_sheet.part | Sheet rustles | Простыня шуршит
block.hotel_bud.grow | Bud grows | Бутон растёт
block.hotel_bud.fall | Door falls | Дверь падает
block.hotel_clock.wind | Clock is wound | Часы заводят
block.hotel_through_door.pass | Linked door hums | Сквозная дверь гудит
item.hotel_watering_can.pour | Water pours | Вода льётся
ambient.hotel.blinks | Something blinks | Кто-то моргает
ambient.hotel.giant.snore | Giant snores | Великан храпит
ambient.hotel.giant.stir | Giant stirs | Великан ворочается
ambient.hotel.giant.wake | Giant wakes | Великан просыпается
ambient.hotel.into_picture | Canvas rustles | Холст шуршит
ambient.hotel.mirror | Mirror rings | Зеркало звенит
ambient.hotel.paint | Wet paint squelches | Свежая краска чавкает
ambient.hotel.rain_runs | Rain falls again | Дождь снова идёт
ambient.hotel.rain_stops | Rain stops | Дождь замирает
ambient.hotel.sits_down | Bed creaks | Кровать прогибается
ambient.hotel.turns_over | Room turns over | Комната переворачивается
ambient.hotel.walls_in | Walls close in | Стены сходятся
ambient.hotel.walls_out | Walls draw back | Стены расходятся
hotel.behind.breath | Breathing behind the door | Дыхание за дверью
hotel.behind.drips | Dripping behind the door | Капли за дверью
hotel.behind.garden | Leaves behind the door | Шелест листвы за дверью
hotel.behind.giant | Loud snoring behind the door | Громкий храп за дверью
hotel.behind.linen | Sheets behind the door | Шорох простыней за дверью
entity.hotel_matron.keys_far | Keys jingle far away | Звон ключей вдалеке
entity.hotel_matron.keys | Keys jingle nearby | Звон ключей рядом
entity.hotel_matron.step | Matron glides | Кастелянша идёт
entity.hotel_matron.hum | Matron hums | Кастелянша напевает
entity.hotel_matron.find | Matron finds a guest | Кастелянша заметила гостя
entity.hotel_matron.tuck | Matron tucks in | Кастелянша укладывает
entity.hotel_neighbour.press | Wall creaks | Стена скрипит
entity.hotel_neighbour.knock | Neighbour knocks | Сосед стучит
entity.hotel_neighbour.pleased | Neighbour is pleased | Сосед доволен
entity.hotel_neighbour.reach | Neighbour reaches out | Сосед просовывает руку
entity.hotel_neighbour.break | Wall breaks | Стена проломлена
entity.hotel_oversleeper.snore | Oversleeper snores | Заспавшийся храпит
entity.hotel_oversleeper.mutter | Oversleeper mutters | Заспавшийся бормочет
entity.hotel_oversleeper.wake | Oversleeper wakes | Заспавшийся просыпается
entity.hotel_oversleeper.step | Oversleeper shuffles | Заспавшийся шаркает
entity.hotel_oversleeper.touch | Oversleeper touches a guest | Заспавшийся касается гостя
entity.hotel_oversleeper.yawn | Oversleeper yawns | Заспавшийся зевает
entity.hotel_oversleeper.hurt | Oversleeper hurts | Заспавшийся ранен
entity.hotel_oversleeper.death | Oversleeper falls asleep for good | Заспавшийся уснул навсегда
'''.strip().split('\n'):
    _k, _e, _r = _l.split(' | ')
    t(f'subtitles.{M}.{_k}', _e, _r)

for _l in '''
lift_still | The lift does not work | Лифт не работает
phone_no_number | This telephone has no number | У телефона нет номера
phone_taken | This number is taken | Этот номер уже занят
phone_line | No. %s, %s: %s | № %s, %s: %s
'''.strip().split('\n'):
    _k, _e, _r = _l.split(' | ')
    t(f'message.{M}.hotel.{_k}', _e, _r)
# ---- the booklet: a line for each rule of these floors
for k, en, ru in [
        ('matron', 'If you hear keys, lie down in a bed and do not move until the Matron has gone.', 'Если звенят ключи, лягте в кровать и не шевелитесь, пока кастелянша не уйдёт.'),
        ('oversleeper', 'Do not wake those who have overslept: go sneaking and without a light in your hands. Once awake, they go to the light.', 'Не будите заспавшихся: проходите крадучись и без света в руках. Проснувшись, они идут на свет.'),
        ('neighbour', 'If somebody knocks on the wall, hit the wall as many times.', 'Если стучат в стену, ударьте по ней столько же раз.'),
        ('breathing', 'While the room is breathing in, stand in a niche.', 'Пока комната вдыхает, стойте в нише.'),
        ('mirror', 'Your reflection copies you as long as you look at it. Lead it to the key.', 'Отражение повторяет за вами, пока вы на него смотрите. Подведите его к ключу.'),
        ('downpour', 'The large drops hold your weight. When there is nowhere left to step, wind the clock.', 'Крупные капли держат ваш вес. Когда идти дальше некуда, заведите часы.'),
        ('flip', 'Go where the carpet goes, even if it goes up the wall.', 'Идите туда, куда ведёт ковёр, даже если он поднимается по стене.'),
        ('painting', 'Do not stand still on wet paint.', 'Не стойте на свежей краске.'),
        ('door_tree', 'Water the door whose number will come to the one over the doorway. When it falls, hang it up.', 'Поливайте дверь, число которой придёт к номеру над проёмом. Когда она упадёт, повесьте её.'),
        ('giant', 'Go under the bed sneaking and do not step on the light boards.', 'Идите под кроватью крадучись и не наступайте на светлые доски.'),
        ('own', 'Find the thing that is not as it is at home, and touch it.', 'Найдите вещь, которая не такая, как дома, и дотроньтесь до неё.')]:
    t(f'hotel.{M}.rule.{k}', en, ru)
for n, en, ru in [('wall', 'Painted Wall', 'Нарисованная стена'), ('panel', 'Painted Panelling', 'Нарисованная панель'), ('floor', 'Painted Floor', 'Нарисованный пол'), ('carpet', 'Painted Carpet', 'Нарисованный ковёр'), ('ceiling', 'Painted Ceiling', 'Нарисованный потолок')]:
    tb('hotel_paint_' + n, en, ru)
