# The words of the floors 61 to 100. Read at the end of hotel_lang.py, in its names.
for n, en, ru in [
        ('leather_tan', 'Tan Suitcase Leather', 'Рыжая чемоданная кожа'), ('leather_oxblood', 'Oxblood Suitcase Leather', 'Бордовая чемоданная кожа'), ('leather_green', 'Green Suitcase Leather', 'Зелёная чемоданная кожа'),
        ('leather_navy', 'Navy Suitcase Leather', 'Синяя чемоданная кожа'), ('leather_black', 'Black Suitcase Leather', 'Чёрная чемоданная кожа'), ('lining', 'Suitcase Lining', 'Чемоданная подкладка'),
        ('luggage', 'Stack of Suitcases', 'Стопка чемоданов'), ('coats', 'Hanging Coats', 'Пальто на вешалках'), ('latch', 'Suitcase Lock', 'Чемоданный замок'), ('shelf', 'Luggage Shelf', 'Багажная полка'),
        ('cord', 'Bell Cord', 'Шнур звонка'), ('wire', 'Bell Wire', 'Проволока звонка'), ('quilted', 'Quilted Cloth', 'Стёганая ткань'), ('brass', 'Brass', 'Латунь'), ('boards', 'Nailed Boards', 'Прибитые доски'), ('rubble', 'Fallen Plaster', 'Обвалившаяся штукатурка'), ('grand_clock', 'Grandfather Clock', 'Напольные часы'),
        ('marble', 'Marble', 'Мрамор'), ('marble_dark', 'Dark Marble', 'Тёмный мрамор'), ('marble_column', 'Marble Column', 'Мраморная колонна'), ('balustrade', 'Balustrade', 'Балюстрада'), ('crystal', 'Crystal Drops', 'Хрустальные подвески'),
        ('small_door', 'Small Door', 'Маленькая дверь'), ('note', 'Note from the Porter', 'Записка от портье'), ('hour', 'Hour of the Floor', 'Деление пола-циферблата'), ('great_clock', 'Great Clock', 'Большие часы')]:
    tb('hotel_' + n, en, ru)
for n, en, ru in [
        ('livery_trousers', 'Livery Trousers', 'Брюки ливреи'), ('livery_shoes', 'Livery Shoes', 'Ботинки ливреи'), ('luggage_cart', 'Luggage Cart', 'Багажная тележка'), ('strange_key', "Key to Another's Room", 'Ключ от чужого номера'),
        ('watch', "Manager's Watch", 'Часы управляющего'), ('cane', 'Forgotten Cane', 'Забытая трость'), ('manager_spawn_egg', 'Manager Spawn Egg', 'Яйцо призыва управляющего')]:
    ti('hotel_' + n, en, ru)
for n, en, ru in [('manager', 'Mr Thirteen', 'Господин Тринадцать'), ('echo', 'Echo', 'Эхо'), ('bill', 'Bill', 'Счёт'), ('clock_hand', 'Clock Hand', 'Стрелка часов'), ('service_door', 'Service Door', 'Служебная дверь'),
                  ('luggage_cart', 'Luggage Cart', 'Багажная тележка')]:
    t(f'entity.{M}.hotel_{n}', en, ru)

# ---- the cards of the Porter, three to a table: Late.Note picks one of the three
for k, (en, ru) in enumerate([
        ('The lamps are out because it is late, and for no other reason. The bed is made up for you.', 'Лампы погашены, потому что поздно, и больше ни почему. Постель для вас расстелена.'),
        ('I have turned down the blanket on the side farther from the door. Most guests prefer it.', 'Одеяло отогнуто с той стороны, что дальше от двери. Большинству гостей так спокойнее.'),
        ('There is tea on the table. It will not get cold: of time we have enough here.', 'Чай на столе. Он не остынет: чего-чего, а времени у нас хватает.'),
        ('Somebody always forgets to put out the lamp in the kitchen. It is I.', 'На кухне всегда кто-нибудь забывает погасить лампу. Это я.'),
        ('The Bellhop has eaten all the jam. Everything else in the cupboard is for you.', 'Варенье съел коридорный. Всё остальное в шкафу для вас.'),
        ('If you cannot sleep, sit here for a while. Nobody will ring.', 'Если не спится, посидите здесь. Звонить никто не будет.'),
        ('You are between two numbers now. No clock in the house knows about this room.', 'Вы сейчас между двумя номерами. Про эту комнату не знают ни одни часы в доме.'),
        ('Whoever owns this suitcase left in a hurry and asked us to keep it warm. You would do them a favour by staying.', 'Хозяин чемодана уехал в спешке и просил, чтобы здесь было тепло. Вы его очень обяжете, если побудете.'),
        ('The cat comes here to sleep. How it gets in I do not know: the locks are shut.', 'Сюда приходит спать кот. Как он входит, не знаю: замки закрыты.'),
        ('Last night you came by too, and did not finish your cup. I have poured a fresh one.', 'Вчера вы тоже заходили и не допили чашку. Я налил новую.'),
        ('Nobody has to go as far as the hundredth number. But the whole staff is curious.', 'Доходить до сотого номера никто не обязан. Но весь персонал сгорает от любопытства.'),
        ('We have done our best to make it look like home. If something is not right, forgive us.', 'Мы старались, чтобы было как дома. Если что-то не так, простите.')]):
    t(f'hotel.{M}.note.{k}', en, ru)
t(f'hotel.{M}.note.from', 'The Porter', 'Портье')

for _l in '''
entity.hotel_echo.step | Footsteps repeat | Шаги повторяются
entity.hotel_echo.come | Echo appears | Появляется эхо
entity.hotel_echo.return | Echo returns | Эхо возвращается
entity.hotel_echo.strike | Echo strikes | Эхо бьёт
block.hotel_coats.rustle | Coats rustle | Пальто шуршат
block.hotel_cord.pull | Bell cord is pulled | Дёргают шнур звонка
ambient.hotel.calls | Somebody calls from behind a door | Из-за двери зовут
entity.hotel_manager.wake | Manager wakes | Управляющий просыпается
entity.hotel_manager.step | Manager steps | Управляющий шагает
entity.hotel_manager.raise | Manager raises his cane | Управляющий заносит трость
entity.hotel_manager.sweep | Cane sweeps past | Трость рассекает воздух
entity.hotel_manager.stamp | Manager stamps | Управляющий топает
entity.hotel_manager.ring | Manager rings for the staff | Управляющий зовёт персонал
entity.hotel_manager.wind | Manager winds his watch | Управляющий заводит карманные часы
entity.hotel_manager.turn_back | Time runs backwards | Время идёт назад
entity.hotel_manager.knock | Knock on the clock case | Стук по часам
entity.hotel_manager.open | Clock case flies open | Дверца часов распахивается
entity.hotel_manager.shut | Clock case shuts | Дверца часов захлопывается
entity.hotel_manager.hurt | Manager hurts | Управляющий ранен
entity.hotel_manager.strike | Great clock strikes | Бьют большие часы
entity.hotel_manager.count | Manager counts down | Управляющий ведёт отсчёт
entity.hotel_manager.stop | Clockwork stops | Часовой механизм останавливается
entity.hotel_manager.bill | Bills are thrown | Летят счета
entity.hotel_manager.bill_cut | Bill cuts | Счёт режет
ambient.hotel.hall.sway | Chandeliers sway | Люстры раскачиваются
ambient.hotel.hall.turn | Hall turns over | Зал переворачивается
ambient.hotel.hall.flicker | Lamps flicker | Лампы мигают
ambient.hotel.hall.pipes | Pipes groan | Трубы стонут
ambient.hotel.hall.fill | Water rises | Вода прибывает
ambient.hotel.hall.glass | Glass rings | Звенит стекло
ambient.hotel.hall.crack | Floor cracks | Пол трещит
ambient.hotel.hall.fall | Floor falls away | Пол обваливается
ambient.hotel.hall.return | Floor comes back | Пол возвращается
ambient.hotel.hall.applause | Applause | Аплодисменты
'''.strip().split('\n'):
    _k, _e, _r = _l.split(' | ')
    t(f'subtitles.{M}.{_k}', _e, _r)

# ---- the booklet: a line for each rule of these floors
for k, en, ru in [
        ('one_lamp', 'There is a floor only where there is light. When you light the next lamp, step over to it at once: the last one goes out.', 'Пол есть только там, где светло. Зажгли следующую лампу, сразу переходите к ней: прежняя погаснет.'),
        ('lights_out', 'The Matron goes to every lamp that comes on. Be gone from it by then, or lie down.', 'Кастелянша идёт к каждой зажёгшейся лампе. К этому времени отойдите от неё или лягте.'),
        ('cases', 'One can walk through a large suitcase. On the label of the right one is the next number.', 'Большой чемодан можно пройти насквозь. На ярлыке нужного стоит следующий номер.'),
        ('watchers', 'Do not turn your back on a suitcase with a tie hanging out of it.', 'Не поворачивайтесь спиной к чемоданам, из которых свисает галстук.'),
        ('nested', 'If the door is too small, get into the suitcase.', 'Если дверь слишком маленькая, полезайте в чемодан.'),
        ('echo', 'Do not walk back over your own footprints. If your echo has caught up with you, stand still and let it come.', 'Не возвращайтесь по своим следам. Если эхо вас догнало, стойте на месте и дайте ему подойти.'),
        ('two_times', 'What is in your way today was not there yesterday. Touch a clock to go over into the other day.', 'То, что мешает пройти сегодня, вчера здесь не стояло. Дотроньтесь до часов, чтобы перейти из одного дня в другой.'),
        ('cords', 'Both cords have to be pulled at once. Your echo repeats everything after you ten seconds later.', 'За оба шнура нужно дёрнуть одновременно. Эхо повторяет всё за вами через десять секунд.'),
        ('echo_hall', 'Footprints shine where somebody is about to step. Cross where there are none.', 'Следы светятся там, где сейчас кто-то пройдёт. Проходите там, где их нет.'),
        ('misplaced', 'One thing in the room is from your home. Touch it.', 'Одна вещь в комнате из вашего дома. Дотроньтесь до неё.'),
        ('selves', 'One of them has no shadow. Touch that one.', 'У одного из них нет тени. Дотроньтесь до него.'),
        ('manager', 'Three knocks within a second open the Manager. One hand is too slow for it: knock together with your echo.', 'Управляющий открывается от трёх ударов за секунду. Одна рука не успеет: стучите вместе со своим эхом.')]:
    t(f'hotel.{M}.rule.{k}', en, ru)
