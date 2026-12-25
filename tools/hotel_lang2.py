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
t(f'tooltip.{M}.hotel_mint', 'Steadies your hands', 'Унимает дрожь в руках')
t(f'tooltip.{M}.hotel_watering_can', 'Water: %s of %s', 'Воды: %s из %s')
t(f'tooltip.{M}.hotel_through_door', 'Works in pairs, up to %s blocks apart', 'Работает в паре, до %s блоков')
t(f'screen.{M}.hotel_dial', 'Dial a number', 'Номер абонента')
t(f'screen.{M}.hotel_dial.done', 'Call', 'Позвонить')
t(f'screen.{M}.hotel_dial.none', 'Hang up', 'Повесить трубку')
t(f'screen.{M}.hotel_floors', 'Choose a floor', 'Выберите этаж')
t(f'screen.{M}.hotel_floors.floor', 'Floor %s', 'Этаж %s')
t(f'screen.{M}.hotel_lift.staff', 'No tip is required in a livery cap', 'В фуражке ливреи чаевые не нужны')

for _l in '''
block.hotel_phone.pick | Handset lifted | Трубку сняли
block.hotel_phone.dial | Telephone dials | Телефон набирает номер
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
matron_lesson | The Matron makes sure guests are asleep. Lie down and do not move until she leaves | Кастелянша проверяет, спят ли гости. Лягте и не двигайтесь, пока она не уйдёт
tucked_in | The Matron has put you to bed | Кастелянша уложила вас спать
squeezed | The walls have closed. You are back at the entrance to the room | Стены сомкнулись. Вы снова у входа в комнату
reflection_left | Your reflection has left through its own door. It will be back soon | Отражение ушло в свою дверь. Оно скоро вернётся
lights_out | Lights out. Lie down in a free bed and do not move: the door will open when the Matron leaves | Отбой. Лягте на свободную кровать и не двигайтесь: дверь откроется, когда кастелянша уйдёт
wet_paint | You are sticking to the wet paint. Keep moving | Вы прилипаете к свежей краске. Не останавливайтесь
no_door | There is no door here. A ripe door from the tree is required | Здесь нет двери. Нужна созревшая дверь с дерева
thirsty | The bud needs water from a watering can | Бутон нужно полить из лейки
giant_stirs | The giant is stirring. Move quietly | Великан ворочается. Двигайтесь тише
giant_woke | The giant has woken up. You have been put out of the room | Великан проснулся. Вас выставили из комнаты
as_at_home | Correct. Everything is as it is at home now, and a door has appeared | Верно. Теперь всё как дома, и появилась дверь
not_this | This is the same as at home. Find what is different | Это такое же, как дома. Найдите, что отличается
back.overslept | An Oversleeper has put you to sleep. You are back at room %s | Заспавшийся усыпил вас. Вы вернулись к номеру %s
through_linked | The doors are linked | Двери связаны
through_one | Place the second door to link them | Поставьте вторую дверь, чтобы связать их
through_far | The other door is more than %s blocks away or in another dimension | Вторая дверь дальше %s блоков или в другом измерении
no_cabin | The lift needs a cabin: a closed room of up to %s blocks with a lift door | Лифту нужна кабина: закрытое помещение до %s блоков с дверью лифта
no_floors | The lift has only one floor. Build the same cabin above or below | У лифта один этаж. Постройте такую же кабину выше или ниже
lift_busy | The lift is moving | Лифт в пути
phone_answered | Answered. What you write in the chat is heard only on the phone | Вам ответили. Сообщения в чате слышны только по телефону
phone_down | The call has ended | Разговор окончен
phone_busy | The line is busy | Линия занята
phone_no_number | This phone has no number. Use Brass Digits on it | У телефона нет номера. Примените к нему латунные цифры
phone_nobody | No phone has the number %s | Телефона с номером %s нет
phone_engaged | Number %s is busy | Номер %s занят
phone_silent | Someone picked up and put the handset down | Трубку сняли и повесили
phone_rings | Calling %s | Вызов: %s
phone_line | No. %s, %s: %s | № %s, %s: %s
phone_cut | The call was cut off | Связь прервалась
phone_unanswered | Number %s does not answer | Номер %s не отвечает
phone_taken | Another phone already has the number %s | Номер %s уже занят другим телефоном
somebody_near | Near your bed: %s. Distance: %s | Рядом с вашей кроватью: %s. Расстояние: %s
'''.strip().split('\n'):
    _k, _e, _r = _l.split(' | ')
    t(f'message.{M}.hotel.{_k}', _e, _r)
for n, en, ru in [('wall', 'Painted Wall', 'Нарисованная стена'), ('panel', 'Painted Panelling', 'Нарисованная панель'), ('floor', 'Painted Floor', 'Нарисованный пол'), ('carpet', 'Painted Carpet', 'Нарисованный ковёр'), ('ceiling', 'Painted Ceiling', 'Нарисованный потолок')]:
    tb('hotel_paint_' + n, en, ru)
