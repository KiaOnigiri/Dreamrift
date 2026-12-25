# The deeds beyond the hundredth number, on the same tab as the hotel's. Run from gen_data.py after hotel_deeds.py; granted from hotel/own and hotel/wing.
_LAST = max((d[0] for d in _HD if d[0].startswith('landing_')), key=lambda d: int(d[8:]))      # where the house itself ends, as far as it is written
for did, parent, icon, frame, te, tr, de, dr in [
    # (id, parent, icon, frame, en title, ru title, en, ru)
    ('wing_book', 'root', 'hotel_guest_book', 'task', 'A word of thanks', 'Благодарность в книге', 'Leave a comment in the guest book', 'Оставьте отзыв в гостевой книге'),
    ('wing_door', 'root', 'hotel_door_lamp', 'task', 'No card required', 'Без визитки', 'Enter the hotel through the revolving door on the plane', 'Войдите в отель через вращающуюся дверь на плане'),
    ('wing_postcard', 'root', 'wing_postcard', 'task', 'Wish you were here', 'Привет из отеля', 'Read a postcard found in the hotel', 'Прочитайте открытку, найденную в отеле'),
    ('wing_postcards', 'wing_postcard', 'wing_postcard', 'challenge', 'The whole correspondence', 'Вся переписка', 'Read all eleven postcards', 'Прочитайте все одиннадцать открыток'),
    ('own_key', _LAST, 'own_key', 'challenge', 'Name a number', 'Назовите число', 'Get the key to a number of your own', 'Получите ключ от собственного номера'),
    ('own_room', 'own_key', 'own_plate', 'goal', 'Home is behind any door', 'Дом за любой дверью', 'Enter your own number', 'Войдите в собственный номер'),
    ('own_suite', 'own_room', 'own_window', 'goal', 'Elbow room', 'Есть где развернуться', 'Enter your number after it has become a suite', 'Войдите в свой номер, когда он стал люксом'),
    ('own_penthouse', 'own_suite', 'hotel_chandelier', 'challenge', 'Nothing above but sky', 'Выше только небо', 'Enter your number after it has become a penthouse', 'Войдите в свой номер, когда он стал пентхаусом'),
    ('own_guest', 'own_room', 'own_key_second', 'task', 'Make yourself at home', 'Будьте как дома', "Enter another guest's number", 'Войдите в собственный номер другого гостя'),
    ('own_knock', 'own_key', 'hotel_door_navy', 'task', 'Anybody in?', 'Есть кто дома?', 'Knock at the door of a number while somebody is inside', 'Постучите в дверь номера, пока внутри кто-то есть'),
    ('own_service', 'own_room', 'wing_exit', 'goal', 'Staff only', 'Служебный ход', 'Leave your number by another of your doors', 'Выйдите из своего номера через другую свою дверь'),
    ('wing_101', _LAST, 'hotel_plate', 'goal', 'And after a hundred?', 'А после сотого?', 'Enter room 101', 'Войдите в номер 101'),
    ('wing_200', 'wing_101', 'hotel_vending', 'goal', 'Second hundred', 'Вторая сотня', 'Reach the landing after room 200', 'Дойдите до площадки после номера 200'),
    ('wing_300', 'wing_200', 'hotel_vending', 'goal', 'Third hundred', 'Третья сотня', 'Reach the landing after room 300', 'Дойдите до площадки после номера 300'),
    ('wing_500', 'wing_300', 'hotel_vending', 'goal', 'Halfway to a thousand', 'Полпути до тысячи', 'Reach the landing after room 500', 'Дойдите до площадки после номера 500'),
    ('wing_1000', 'wing_500', 'hotel_vending', 'challenge', 'Four digits', 'Четыре цифры', 'Reach the landing after room 1000', 'Дойдите до площадки после номера 1000'),
    ('wing_1313', 'wing_1000', 'hotel_clock', 'challenge', 'There is no such room either', 'И такого номера нет', 'Find room 1313', 'Найдите номер 1313'),
    ('wing_cat', 'wing_1313', 'wing_tag', 'challenge', 'Lucky thirteen', 'Счастливый тринадцатый', 'Give the brass tag to the Cat without a Number', 'Отдайте латунную бирку коту без номера'),
    ('wing_twist', 'wing_101', 'hotel_sconce', 'task', "Somebody else's oddity", 'Чужая странность', 'Complete a room beyond No. 100 with an oddity that is not its own', 'Пройдите после сотого номер с чужой странностью'),
    ('wing_twists', 'wing_twist', 'hotel_mirror', 'challenge', 'Seen it all', 'Видали и не такое', 'Complete rooms with all six oddities of the wing', 'Пройдите номера со всеми шестью странностями крыла'),
    ('wing_case', 'wing_200', 'wing_case', 'task', 'Home delivery', 'С доставкой на дом', 'Open your cloakroom while awake', 'Откройте свою камеру хранения наяву'),
    ('wing_view', 'wing_300', 'wing_view', 'task', 'A room with a view', 'Номер с видом', 'Hang both windows of a pair', 'Повесьте оба окна одной пары'),
    ('wing_chain', 'wing_500', 'wing_chain', 'task', "Who's there?", 'Кто там?', 'Hang a door chain on a door', 'Повесьте на дверь цепочку'),
    ('wing_gifts', 'wing_1000', 'wing_exit', 'goal', 'With compliments of the house', 'С наилучшими пожеланиями', 'Open the parcels after rooms 200, 300, 500 and 1000', 'Откройте посылки после номеров 200, 300, 500 и 1000'),
]:
    t(f'advancement.{M}.hotel.{did}.title', te, tr)
    t(f'advancement.{M}.hotel.{did}.desc', de, dr)
    w(f'{D}/{M}/advancements/deeds/hotel/{did}.json', {
        'display': {'icon': {'item': f'{M}:{icon}'}, 'title': {'translate': f'advancement.{M}.hotel.{did}.title'}, 'description': {'translate': f'advancement.{M}.hotel.{did}.desc'},
                    'frame': frame, 'show_toast': True, 'announce_to_chat': False, 'hidden': False}, 'criteria': {'done': {'trigger': 'minecraft:impossible'}}, 'parent': f'{M}:deeds/hotel/{parent}'})
