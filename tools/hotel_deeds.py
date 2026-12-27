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
    ('landing_30', 'landing_20', 'hotel_sheet', 'goal', 'Third landing', 'Третья площадка', 'Reach the landing after room 30', 'Дойдите до площадки после номера 30'),
    ('landing_40', 'landing_30', 'hotel_vending', 'goal', 'Fourth landing', 'Четвёртая площадка', 'Reach the landing after room 40', 'Дойдите до площадки после номера 40'),
    ('landing_50', 'landing_40', 'hotel_chandelier', 'goal', 'Fifth landing', 'Пятая площадка', 'Reach the landing after room 50', 'Дойдите до площадки после номера 50'),
    ('landing_60', 'landing_50', 'hotel_ivy', 'challenge', 'Sixth landing', 'Шестая площадка', 'Reach the landing after room 60', 'Дойдите до площадки после номера 60'),
    ('slept_well', 'landing_20', 'hotel_mint', 'task', 'Good night, Matron', 'Спокойной ночи', 'Lie still until the Matron leaves', 'Пролежите неподвижно, пока кастелянша не уйдёт'),
    ('let_them_sleep', 'landing_30', 'hotel_armchair', 'task', 'Let them sleep', 'Не будите', 'Get past sleeping Oversleepers without waking anyone', 'Пройдите мимо спящих заспавшихся, никого не разбудив'),
    ('put_to_rest', 'landing_30', 'minecraft:clock', 'task', 'High time', 'Пора и честь знать', 'Defeat an Oversleeper', 'Победите заспавшегося'),
    ('neighbour', 'landing_40', 'hotel_wallpaper_stripe_blue', 'task', 'Through the wall', 'Через стенку', 'Answer the Neighbour with the right number of knocks', 'Ответьте соседу верным числом стуков'),
    ('good_neighbour', 'neighbour', 'hotel_cocoa', 'goal', 'On knocking terms', 'Добрые соседи', 'Get through the room where the Neighbour holds the door', 'Пройдите комнату, в которой дверь держит сосед'),
    ('ward', 'slept_well', 'hotel_bed', 'task', 'Lights out', 'Отбой', 'Get out of the ward after the Matron has made her round', 'Выйдите из палаты после обхода кастелянши'),
    ('room_breathing', 'landing_20', 'hotel_wallpaper_fan_red', 'task', 'In and out', 'Вдох и выдох', 'Cross the room whose walls breathe', 'Пройдите комнату, стены которой дышат'),
    ('room_mirror', 'landing_20', 'hotel_mirror', 'task', 'After you', 'Только после вас', 'Get the key that only your reflection can reach', 'Получите ключ, до которого достаёт только отражение'),
    ('room_downpour', 'landing_30', 'hotel_umbrella', 'task', 'It rained in 1913', 'Дождь прошлого века', 'Cross the yard over raindrops that hang still', 'Перейдите двор по застывшим каплям дождя'),
    ('room_flip', 'landing_40', 'hotel_runner_blue', 'task', 'This way up', 'Верх дном', 'Leave the room by its ceiling', 'Выйдите из комнаты по потолку'),
    ('room_painting', 'landing_40', 'hotel_picture', 'task', 'Oil on canvas', 'Холст, масло', 'Walk into a picture and out of it again', 'Войдите в картину и выйдите из неё'),
    ('room_door_tree', 'landing_50', 'hotel_watering_can', 'task', 'Home-grown', 'Своя, с дерева', 'Grow a door and hang it in the doorway', 'Вырастите дверь и повесьте её в проём'),
    ('room_giant', 'landing_50', 'hotel_slippers', 'goal', 'On tiptoe', 'На цыпочках', 'Cross the room of the sleeping giant', 'Пройдите через комнату спящего великана'),
    ('room_own', 'landing_50', 'minecraft:red_bed', 'goal', 'Just like home', 'Совсем как дома', 'Find what is wrong in your own bedroom', 'Найдите, что не так в вашей спальне'),
    ('card_2', 'landing_40', 'hotel_guest_card', 'goal', 'A guest of note', 'Почётный гость', 'Obtain a Silver Guest Card', 'Получите серебряную карту гостя'),
    ('card_3', 'landing_60', 'hotel_guest_card', 'challenge', 'A guest of honour', 'Дорогой гость', 'Obtain a Gold Guest Card', 'Получите золотую карту гостя'),
    ('through_door', 'root', 'hotel_through_door', 'goal', 'Next door', 'По соседству', 'Walk through a pair of Linked Doors', 'Пройдите через пару сквозных дверей'),
    ('own_lift', 'root', 'hotel_lift_panel', 'goal', 'Going up', 'Едем наверх', 'Ride in a lift you have built', 'Прокатитесь на лифте, который построили сами'),
    ('phone', 'root', 'hotel_phone', 'task', 'Hello, who is it?', 'Алло, кто это?', 'Get an answer to a phone call', 'Дозвонитесь кому-нибудь по телефону'),
    ('all_rooms_60', 'landing_60', 'hotel_plan_lift', 'challenge', 'One might get used to it', 'Можно и привыкнуть', 'Complete all eight special rooms of floors 21 to 60', 'Пройдите все восемь особых комнат с 21-го по 60-й номер'),
    ('landing_70', 'landing_60', 'hotel_sconce', 'goal', 'Seventh landing', 'Седьмая площадка', 'Reach the landing after room 70', 'Дойдите до площадки после номера 70'),
    ('landing_80', 'landing_70', 'hotel_luggage', 'goal', 'Eighth landing', 'Восьмая площадка', 'Reach the landing after room 80', 'Дойдите до площадки после номера 80'),
    ('landing_90', 'landing_80', 'hotel_clock', 'goal', 'Ninth landing', 'Девятая площадка', 'Reach the landing after room 90', 'Дойдите до площадки после номера 90'),
    ('landing_100', 'landing_90', 'hotel_grand_clock', 'challenge', 'Number One Hundred', 'Номер сотый', 'Reach room 100', 'Дойдите до номера 100'),
    ('card_4', 'landing_80', 'hotel_guest_card', 'challenge', 'A guest of our own', 'Свой человек', 'Obtain a Black Guest Card', 'Получите чёрную карту гостя'),
    ('service_door', 'card_4', 'hotel_door_navy', 'goal', 'Staff only', 'Только для персонала', 'Leave a dream for the hotel through a service door', 'Уйдите из сна в отель через служебную дверь'),
    ('room_one_lamp', 'landing_60', 'hotel_table_lamp', 'task', 'Leave the light on', 'Не гаси свет', 'Cross the hall that has light for one lamp only', 'Пройдите зал, где света хватает на одну лампу'),
    ('room_lights_out', 'landing_60', 'hotel_bed', 'goal', 'After lights out', 'После отбоя', 'Get past the Matron on watch in the dormitory', 'Пройдите спальню, в которой дежурит кастелянша'),
    ('room_cases', 'landing_70', 'hotel_leather_oxblood', 'task', 'Travelling light', 'Поездка налегке', 'Leave a room through a suitcase', 'Выйдите из комнаты через чемодан'),
    ('room_nested', 'landing_70', 'hotel_suitcase_large', 'task', 'Smaller on the outside', 'Внутри просторнее', 'Get to the door of the room that lies in a suitcase that lies in a suitcase', 'Дойдите до двери комнаты, которая лежит в чемодане, который лежит в чемодане'),
    ('room_watchers', 'landing_70', 'hotel_suitcase_medium', 'goal', 'Left unattended', 'Багаж без присмотра', 'Cross the room where some of the luggage is watching', 'Пройдите комнату, где часть багажа за вами наблюдает'),
    ('echo_returned', 'landing_80', 'minecraft:amethyst_shard', 'task', 'All together now', 'Снова в сборе', 'Stand still and take in your own echo', 'Замрите и примите в себя собственное эхо'),
    ('room_two_times', 'landing_80', 'hotel_clock', 'task', 'Better yesterday', 'Вчера было лучше', 'Get out of the room that stands in two days at once', 'Выйдите из комнаты, которая стоит сразу в двух днях'),
    ('room_cords', 'landing_80', 'hotel_cord', 'goal', 'Four hands', 'В четыре руки', 'Open the door with two bell cords', 'Откройте дверь с двумя шнурами'),
    ('room_echo_hall', 'landing_80', 'hotel_marble_dark', 'goal', 'Rush hour', 'Час пик', 'Cross the hall where your own echoes walk to and fro', 'Пройдите зал, по которому ходят ваши отражения'),
    ('own_fear', 'landing_60', 'minecraft:writable_book', 'goal', 'We have read your book', 'Мы читали вашу книгу', 'Overcome a fear from your own Book of fears in the hotel', 'Преодолейте в отеле страх из своей книги страхов'),
    ('room_misplaced', 'landing_90', 'minecraft:flower_pot', 'task', 'That is mine', 'Это моё', 'Find a thing from your home in a room of the hotel', 'Найдите в номере отеля вещь из своего дома'),
    ('room_selves', 'landing_90', 'minecraft:player_head', 'goal', 'A family likeness', 'Одно лицо', 'Cross the room where you are already sitting', 'Пройдите комнату, в которой вы уже сидите'),
    ('not_me', 'room_selves', 'hotel_mirror', 'task', 'That one is not me', 'А это не я', 'Find the one who has no shadow', 'Найдите того, у кого нет тени'),
    ('put_back', 'landing_100', 'minecraft:clock', 'task', 'Once more, from there', 'Ещё раз с того же места', 'Be put back five seconds by the Manager', 'Вернитесь на пять секунд назад по воле управляющего'),
    ('case_open', 'put_back', 'hotel_plate', 'task', 'Knock, knock, knock', 'Тук-тук-тук', "Open the Manager's clock case", 'Откройте дверцу управляющего'),
    ('own_staff', 'put_back', 'hotel_suitcase_small', 'goal', 'Staff trouble', 'Проблемы с персоналом', 'Have the Manager knocked down by one of his own staff', 'Сделайте так, чтобы управляющего сбил с ног его же персонал'),
    ('stopped', 'case_open', 'hotel_watch', 'challenge', 'Check-out time', 'Расчётный час', 'Stop the Manager', 'Остановите управляющего'),
    ('stopped_alone', 'stopped', 'hotel_cane', 'challenge', 'Single room', 'Одноместный номер', 'Stop the Manager alone', 'Остановите управляющего в одиночку'),
    ('card_5', 'stopped', 'hotel_guest_card', 'challenge', 'One stays', 'Насовсем', 'Obtain the Card of a Permanent Guest', 'Получите карту постоянного гостя'),
    ('watch_used', 'stopped', 'hotel_watch', 'task', 'Five seconds ago', 'Пять секунд назад', "Turn time back with the Manager's Watch", 'Поверните время назад часами управляющего'),
    ('checked_in', 'root', 'hotel_strange_key', 'goal', 'Have a pleasant stay', 'Приятного проживания', "Check a creature in with the Key to Another's Room", 'Заселите кого-нибудь ключом от чужого номера'),
    ('found_the_door', 'checked_in', 'hotel_plate', 'goal', 'Wrong room, sorry', 'Простите, ошибся дверью', 'Find the right one of the thirteen doors', 'Найдите верную из тринадцати дверей'),
    ('one_of_us', 'tipped', 'hotel_livery_cap', 'goal', 'One of us', 'Свой среди своих', 'Be taken for a colleague by the Bellhop', 'Дождитесь, чтобы коридорный принял вас за коллегу'),
    ('all_rooms_100', 'landing_90', 'hotel_plan_service', 'challenge', 'Nothing surprises any more', 'Уже ничего не удивляет', 'Complete all ten special rooms of floors 61 to 99', 'Пройдите все десять особых комнат с 61-го по 99-й номер'),
]
for did, parent, icon, frame, te, tr, de, dr in _HD:
    t(f'advancement.{M}.hotel.{did}.title', te, tr)
    t(f'advancement.{M}.hotel.{did}.desc', de, dr)
    d = {'display': {'icon': {'item': icon if ':' in icon else f'{M}:{icon}'}, 'title': {'translate': f'advancement.{M}.hotel.{did}.title'}, 'description': {'translate': f'advancement.{M}.hotel.{did}.desc'},
                     'frame': frame, 'show_toast': did != 'root', 'announce_to_chat': False, 'hidden': False}, 'criteria': {'done': {'trigger': 'minecraft:impossible'}}}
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
