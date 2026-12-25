# The deeds of a guest of the hotel: a tab of its own, which nobody sees before their first evening there. Run from gen_data.py after data9.py; the game grants them from hotel/Hotel.java.
_HD = [
    # (id, parent, icon, frame, en title, ru title, en, ru)
    ('root', None, 'hotel_card', 'task', 'The Thirteenth Hour', 'Тринадцатый час', 'Enter the hotel in your dream', 'Войдите в отель во сне'),
    ('carded', 'root', 'hotel_booklet', 'task', 'On the list', 'В списке гостей', 'Get a visiting card from the Porter', 'Получите визитку у портье'),
    ('number_1', 'root', 'hotel_door_mahogany', 'task', 'Number One', 'Номер первый', 'Enter room 1', 'Войдите в номер 1'),
    ('landing_10', 'number_1', 'hotel_vending', 'goal', 'First landing', 'Первая площадка', 'Reach the landing after room 10', 'Дойдите до площадки после номера 10'),
    ('checked_out', 'landing_10', 'hotel_bell', 'task', 'With thanks from the management', 'Дирекция благодарит', 'Check out of the hotel', 'Выпишитесь из отеля'),
    ('number_12', 'landing_10', 'hotel_plate', 'task', 'And after twelve?', 'А после двенадцатого?', 'Reach room 12', 'Дойдите до номера 12'),
    ('thirteenth', 'number_12', 'hotel_clock', 'challenge', 'There is no such room', 'Такого номера нет', 'Find room 13', 'Найдите номер 13'),
    ('number_14', 'number_12', 'hotel_plate', 'task', 'After twelve comes fourteen', 'После двенадцатого — четырнадцатый', 'Reach room 14', 'Дойдите до номера 14'),
    ('landing_20', 'number_14', 'hotel_vending', 'goal', 'Second landing', 'Вторая площадка', 'Reach the landing after room 20', 'Дойдите до площадки после номера 20'),
    ('card_1', 'landing_20', 'hotel_guest_card', 'goal', 'A guest of standing', 'Гость с положением', 'Obtain a Bronze Guest Card', 'Получите бронзовую карту гостя'),
    ('served', 'card_1', 'hotel_suitcase_small', 'task', 'Room service', 'Обслуживание сна', 'Use a guest card in a dream to have an item brought from the cloakroom', 'Вызовите картой гостя во сне предмет из камеры хранения'),
    ('tipped', 'root', 'hotel_tip', 'task', 'Keep the change', 'Сдачи не надо', 'Give a tip to the Bellhop', 'Дайте чаевые коридорному'),
    ('supper', 'tipped', 'hotel_supper', 'task', 'Two knocks', 'Два стука', 'Receive supper from the Bellhop at the door', 'Получите у двери ужин от коридорного'),
    ('caught_bellhop', 'tipped', 'hotel_suitcase_medium', 'task', 'Lost luggage', 'Багаж нашёлся', 'Catch a Bellhop who has stolen your item', 'Догоните коридорного, который украл ваш предмет'),
    ('by_cart', 'number_1', 'hotel_suitcase_large', 'task', 'Mislabelled', 'Не тот ярлык', 'Be taken back by the Luggage Cart', 'Уедьте назад на багажной тележке'),
    ('not_disturbed', 'by_cart', 'hotel_sign', 'task', 'Do not disturb', 'Не беспокоить', 'Turn the Luggage Cart back with a door sign', 'Разверните багажную тележку табличкой на двери'),
    ('tore_loose', 'number_12', 'hotel_wallpaper_damask_red', 'task', 'Come unstuck', 'Отклеился', 'Break free from the Paperer', 'Вырвитесь из рук обойника'),
    ('cat_showed', 'root', 'hotel_cat_spawn_egg', 'task', 'The only honest one', 'Единственный честный', 'Have the Cat without a Number show you the right door', 'Узнайте у кота без номера, какая дверь верная'),
    ('rang_thrice', 'root', 'hotel_bell', 'task', 'Impatience', 'Нетерпение', 'Ring the desk bell three times in a row', 'Позвоните в звонок на стойке три раза подряд'),
    ('room_long', 'number_1', 'hotel_runner_red', 'task', 'No running', 'Не бегать', 'Reach the end of the long corridor', 'Дойдите до конца длинного коридора'),
    ('room_stairs', 'number_1', 'hotel_panel_mahogany', 'task', 'Backwards', 'Задом наперёд', 'Get down the stairs that lead back to the same landing', 'Спуститесь по лестнице, которая ведёт на ту же площадку'),
    ('room_two_doors', 'number_1', 'hotel_door_walnut', 'task', 'One of them lies', 'Одна из них лжёт', 'Choose the right one of two doors with the same number', 'Выберите верную из двух дверей с одним номером'),
    ('room_behind', 'number_1', 'hotel_mirror', 'task', 'Behind your back', 'За спиной', 'Get out of the room that has no doors', 'Выйдите из комнаты без дверей'),
    ('room_dollhouse', 'number_1', 'hotel_table', 'task', 'Small mercies', 'Маленькая хозяйка', 'Get out of the room with a model of itself on the table', 'Выйдите из комнаты, макет которой стоит на столе'),
    ('poked', 'room_dollhouse', 'minecraft:feather', 'task', 'Who did that?', 'Это кто сейчас?', 'Touch your own figure in the model of the room', 'Коснитесь своей фигурки в макете комнаты'),
    ('room_falling', 'number_1', 'hotel_chandelier', 'task', 'Hold on to the light', 'Держись за свет', 'Get out of the room with a hole in the floor', 'Выйдите из комнаты с дырой в полу'),
    ('room_wrong_lift', 'number_1', 'hotel_plate', 'task', 'Between the floors', 'Между этажами', 'Get out of the lift that has no right button', 'Выйдите из лифта, в котором нет нужной кнопки'),
    ('room_void', 'number_1', 'hotel_parquet_star', 'task', 'Do not look down', 'Не смотри вниз', 'Cross the corridor that has no walls and no floor', 'Пройдите коридор без стен и пола'),
    ('room_asleep', 'number_1', 'hotel_key', 'goal', 'Sweet dreams, me', 'Сладких снов, я', 'Take the key from the hand of the sleeper', 'Возьмите ключ из руки спящего'),
    ('room_party', 'number_1', 'music_box', 'goal', 'The last waltz', 'Последний вальс', 'Cross the hall of dancing shadows', 'Пройдите через зал с танцующими тенями'),
    ('behind_side', 'room_behind', 'hotel_portiere', 'task', 'By the side door', 'Через боковую дверь', 'Get out of the room that has no doors through one of its side walls', 'Выйдите из комнаты без дверей через боковую стену'),
    ('all_rooms', 'landing_20', 'hotel_plan_walls', 'challenge', 'Nothing is as it should be', 'Всё не как у людей', 'Complete all ten special rooms of the first two floors', 'Пройдите все десять особых комнат двух первых этажей'),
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

# What the game says by itself (messages, answers to commands, deeds, what opens a chapter) is said as it says such things: no stop at the end, and nobody is addressed as a friend.
import re as _re
for _lang, _words in (('en', EN), ('ru', RU)):
    for _k, _v in _words.items():
        if _k.startswith((f'message.{M}.hotel.', f'command.{M}.hotel.', f'screen.{M}.hotel_')) or _k.startswith(f'advancement.{M}.hotel.') and _k.endswith('.desc') or _k.startswith(f'book.{M}.hotel_') and _k.endswith('.hint'):
            if _v.endswith(('.', '…', '!')) or '…' in _v or '...' in _v or _lang == 'ru' and _re.search(r'\b(ты|тебя|тебе|тобой|тво[йяёеи]\w*)\b', _v.lower()):
                sys.exit(f'said not as the game says it: {_k}: {_v}')
