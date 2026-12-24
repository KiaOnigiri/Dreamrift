# The deeds of a guest of the hotel: a tab of its own, which nobody sees before their first evening there. Run from gen_data.py after data9.py; the game grants them from hotel/Hotel.java.
_HD = [
    # (id, parent, icon, frame, en title, ru title, en, ru)
    ('root', None, 'hotel_card', 'task', 'The Thirteenth Hour', 'Тринадцатый час', 'A hotel that stands in a dream. Come in, you have been expected', 'Отель, который стоит во сне. Входите, вас ждали'),
    ('carded', 'root', 'hotel_booklet', 'task', 'On the list', 'В списке гостей', 'Take a visiting card from the Porter', 'Получи визитку из рук портье'),
    ('number_1', 'root', 'hotel_door_mahogany', 'task', 'Number One', 'Номер первый', 'Go through the first door', 'Войди в первую дверь'),
    ('landing_10', 'number_1', 'hotel_vending', 'goal', 'First landing', 'Первая площадка', 'Reach the landing after the tenth number', 'Дойди до площадки после десятого номера'),
    ('checked_out', 'landing_10', 'hotel_bell', 'task', 'With thanks from the management', 'Дирекция благодарит', 'Check out of the hotel with everything you have found', 'Выпишись из отеля со всем, что нашёл'),
    ('number_12', 'landing_10', 'hotel_plate', 'task', 'And after twelve?', 'А после двенадцатого?', 'Reach the twelfth number', 'Дойди до двенадцатого номера'),
    ('thirteenth', 'number_12', 'hotel_clock', 'challenge', 'There is no such room', 'Такого номера нет', 'Find the thirteenth', 'Найди тринадцатый'),
    ('number_14', 'number_12', 'hotel_plate', 'task', 'After twelve comes fourteen', 'После двенадцатого — четырнадцатый', 'Go on as if nothing were missing', 'Иди дальше, будто ничего не пропущено'),
    ('landing_20', 'number_14', 'hotel_vending', 'goal', 'Second landing', 'Вторая площадка', 'Reach the landing after the twentieth number', 'Дойди до площадки после двадцатого номера'),
    ('card_1', 'landing_20', 'hotel_guest_card', 'goal', 'A guest of standing', 'Гость с положением', 'Be given the bronze card', 'Получи бронзовую карту гостя'),
    ('served', 'card_1', 'hotel_suitcase_small', 'task', 'Room service', 'Обслуживание сна', 'Have the bellhop bring you something out of the cloakroom in another dream', 'Пусть коридорный принесёт тебе вещь из камеры хранения в другой сон'),
    ('tipped', 'root', 'hotel_tip', 'task', 'Keep the change', 'Сдачи не надо', 'Tip a bellhop', 'Дай чаевые коридорному'),
    ('supper', 'tipped', 'hotel_supper', 'task', 'Two knocks', 'Два стука', 'Open the door to the bellhop with your supper', 'Открой дверь коридорному с ужином'),
    ('caught_bellhop', 'tipped', 'hotel_suitcase_medium', 'task', 'Lost luggage', 'Багаж нашёлся', 'Catch a bellhop who has run off with something of yours', 'Догони коридорного, который удрал с твоей вещью'),
    ('by_cart', 'number_1', 'hotel_suitcase_large', 'task', 'Mislabelled', 'Не тот ярлык', 'Be taken five numbers back by the luggage cart', 'Уедь на багажной тележке на пять номеров назад'),
    ('not_disturbed', 'by_cart', 'hotel_sign', 'task', 'Do not disturb', 'Не беспокоить', 'Turn the luggage cart back with a sign on a door', 'Разверни багажную тележку табличкой на двери'),
    ('tore_loose', 'number_12', 'hotel_wallpaper_damask_red', 'task', 'Come unstuck', 'Отклеился', 'Tear yourself out of the wallpaper', 'Вырвись из обоев'),
    ('cat_showed', 'root', 'hotel_cat_spawn_egg', 'task', 'The only honest one', 'Единственный честный', 'Have the cat without a number show you the true door', 'Пусть кот без номера покажет тебе настоящую дверь'),
    ('rang_thrice', 'root', 'hotel_bell', 'task', 'Impatience', 'Нетерпение', 'Ring for the Porter three times running', 'Позвони портье три раза подряд'),
    ('room_long', 'number_1', 'hotel_runner_red', 'task', 'No running', 'Не бегать', 'Get to the end of the long corridor', 'Дойди до конца длинного коридора'),
    ('room_stairs', 'number_1', 'hotel_panel_mahogany', 'task', 'Backwards', 'Задом наперёд', 'Come down the stairs that come back to themselves', 'Спустись по лестнице, которая возвращается сама в себя'),
    ('room_two_doors', 'number_1', 'hotel_door_walnut', 'task', 'One of them lies', 'Одна из них лжёт', 'Choose between two doors with one number', 'Выбери из двух дверей с одним номером'),
    ('room_behind', 'number_1', 'hotel_mirror', 'task', 'Behind your back', 'За спиной', 'Find the door that comes when nobody looks', 'Найди дверь, которая приходит, когда никто не смотрит'),
    ('room_dollhouse', 'number_1', 'hotel_table', 'task', 'Small mercies', 'Маленькая хозяйка', 'Open the small door to open the large one', 'Открой маленькую дверь, чтобы открылась большая'),
    ('poked', 'room_dollhouse', 'minecraft:feather', 'task', 'Who did that?', 'Это кто сейчас?', 'Poke yourself', 'Ткни самого себя'),
    ('room_falling', 'number_1', 'hotel_chandelier', 'task', 'Hold on to the light', 'Держись за свет', 'Stop falling', 'Перестань падать'),
    ('room_wrong_lift', 'number_1', 'hotel_plate', 'task', 'Between the floors', 'Между этажами', 'Press what is not there', 'Нажми то, чего нет'),
    ('room_void', 'number_1', 'hotel_parquet_star', 'task', 'Do not look down', 'Не смотри вниз', 'Cross the corridor that has no floor', 'Перейди коридор, в котором нет пола'),
    ('room_asleep', 'number_1', 'hotel_key', 'goal', 'Sweet dreams, me', 'Сладких снов, я', 'Take the key and do not wake yourself', 'Возьми ключ и не разбуди себя'),
    ('room_party', 'number_1', 'music_box', 'goal', 'The last waltz', 'Последний вальс', 'Cross the ballroom', 'Перейди бальный зал'),
    ('behind_side', 'room_behind', 'hotel_portiere', 'task', 'By the side door', 'Через боковую дверь', 'Leave the room by a wall that leads nowhere', 'Выйди из комнаты через стену, за которой ничего нет'),
    ('all_rooms', 'landing_20', 'hotel_plan_walls', 'challenge', 'Nothing is as it should be', 'Всё не как у людей', 'See through every untrue room of the first two floors', 'Разгадай все неправильные комнаты двух первых этажей'),
]
for did, parent, icon, frame, te, tr, de, dr in _HD:
    t(f'advancement.{M}.hotel.{did}.title', te, tr)
    t(f'advancement.{M}.hotel.{did}.desc', de, dr)
    d = {'display': {'icon': {'item': icon if ':' in icon else f'{M}:{icon}'}, 'title': {'translate': f'advancement.{M}.hotel.{did}.title'}, 'description': {'translate': f'advancement.{M}.hotel.{did}.desc'},
                     'frame': frame, 'show_toast': did != 'root', 'announce_to_chat': frame == 'challenge', 'hidden': False}, 'criteria': {'done': {'trigger': 'minecraft:impossible'}}}
    if parent:
        d['parent'] = f'{M}:deeds/hotel/{parent}'
    else:
        d['display']['background'] = f'{M}:textures/block/hotel_wallpaper_damask_red.png'
    w(f'{D}/{M}/advancements/deeds/hotel/{did}.json', d)
