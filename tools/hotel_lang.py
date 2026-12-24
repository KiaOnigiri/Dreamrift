# The words of the hotel "The Thirteenth Hour": names, voices, what is said. English and Russian side by side. Run from gen_data.py after the last lang*.py.
_C = {'white': ('White', 'Белые', 'Белая'), 'orange': ('Orange', 'Оранжевые', 'Оранжевая'), 'magenta': ('Magenta', 'Пурпурные', 'Пурпурная'), 'light_blue': ('Light Blue', 'Голубые', 'Голубая'),
      'yellow': ('Yellow', 'Жёлтые', 'Жёлтая'), 'lime': ('Lime', 'Лаймовые', 'Лаймовая'), 'pink': ('Pink', 'Розовые', 'Розовая'), 'gray': ('Gray', 'Серые', 'Серая'), 'light_gray': ('Light Gray', 'Светло-серые', 'Светло-серая'),
      'cyan': ('Cyan', 'Бирюзовые', 'Бирюзовая'), 'purple': ('Purple', 'Фиолетовые', 'Фиолетовая'), 'blue': ('Blue', 'Синие', 'Синяя'), 'brown': ('Brown', 'Коричневые', 'Коричневая'), 'green': ('Green', 'Зелёные', 'Зелёная'),
      'red': ('Red', 'Красные', 'Красная'), 'black': ('Black', 'Чёрные', 'Чёрная')}
_P = {'damask': ('Damask', 'с дамасским узором'), 'stripe': ('Striped', 'в полоску'), 'sprig': ('Sprigged', 'с веточками'), 'lozenge': ('Diamond', 'с ромбами'), 'fan': ('Fan', 'с веерами'), 'moth': ('Moth', 'с мотыльками')}
_W = {'mahogany': ('Mahogany', 'из красного дерева'), 'walnut': ('Walnut', 'из ореха'), 'cream': ('Cream', 'кремового цвета'), 'navy': ('Midnight', 'цвета полуночи')}
def tb(name, en, ru):
    t(f'block.{M}.{name}', en, ru)
def ti(name, en, ru):
    t(f'item.{M}.{name}', en, ru)
t(f'itemGroup.{M}.hotel', 'Dreamrift: The Thirteenth Hour', 'Разлом снов: Тринадцатый час')
t(f'screen.{M}.book.apart', 'Beside the way', 'В стороне от пути')
for p, (pe, pr) in _P.items():
    for c, (ce, cr, _) in _C.items():
        tb(f'hotel_wallpaper_{p}_{c}', f'{ce} {pe} Wallpaper', f'{cr} обои {pr}')
for c, (ce, _, cr) in _C.items():
    tb(f'hotel_runner_{c}', f'{ce} Carpet Runner', f'{cr} ковровая дорожка')
for x, (we, wr) in _W.items():
    tb(f'hotel_door_{x}', f'{we} Numbered Door', f'Дверь с номером {wr}')
    tb(f'hotel_panel_{x}', f'{we} Panelling', f'Панель {wr}')
    tb(f'hotel_skirting_{x}', f'{we} Skirting', f'Плинтус {wr}')
    tb(f'hotel_cornice_{x}', f'{we} Cornice', f'Карниз {wr}')
    tb(f'hotel_counter_{x}', f'{we} Reception Desk', f'Стойка {wr}')
for n, en, ru in [
        ('parquet_light', 'Light Parquet', 'Светлый паркет'), ('parquet_dark', 'Dark Parquet', 'Тёмный паркет'), ('parquet_star', 'Star Parquet', 'Паркет со звёздами'), ('tiles', 'Black and White Tiles', 'Чёрно-белая плитка'),
        ('tiles_green', 'Bathroom Tiles', 'Плитка для ванной'), ('plaster', 'Plaster', 'Штукатурка'), ('ceiling', 'Moulded Ceiling', 'Лепной потолок'), ('column', 'Column', 'Колонна'), ('velvet', 'Buttoned Velvet', 'Стёганый бархат'),
        ('rain_pane', 'Rainy Window Pane', 'Дождливое стекло'), ('mantel', 'Mantelpiece', 'Каминная полка'), ('plate', 'Number Plate', 'Табличка с номером'), ('door_lamp', 'Lamp over the Door', 'Лампа над дверью'), ('sconce', 'Sconce', 'Бра'),
        ('table_lamp', 'Table Lamp', 'Настольная лампа'), ('chandelier', 'Chandelier', 'Люстра'), ('hearth', 'Fire Grate', 'Каминная решётка'), ('armchair', 'Armchair', 'Кресло'), ('banquette', 'Banquette', 'Банкетка'), ('bed', 'Hotel Bed', 'Гостиничная кровать'),
        ('nightstand', 'Nightstand', 'Тумба с ящиком'), ('dresser', 'Chest of Drawers', 'Комод'), ('wardrobe', 'Wardrobe', 'Шкаф'), ('table', 'Round Table', 'Круглый столик'), ('tea_set', 'Tea Service', 'Чайный сервиз'), ('suitcase_small', 'Small Suitcase', 'Маленький чемодан'),
        ('suitcase_medium', 'Suitcase', 'Чемодан'), ('suitcase_large', 'Large Suitcase', 'Большой чемодан'), ('curtain', 'Window Curtain', 'Штора'), ('portiere', 'Portière', 'Портьера'), ('radiator', 'Radiator', 'Радиатор'), ('mirror', 'Mirror', 'Зеркало'),
        ('picture', 'Hotel Picture', 'Картина из отеля'), ('plant', 'Potted Palm', 'Пальма в кадке'), ('coat_rack', 'Coat Stand', 'Вешалка'), ('umbrella_stand', 'Umbrella Stand', 'Подставка для зонтов'), ('bath', 'Bathtub', 'Ванна'), ('basin', 'Washbasin', 'Умывальник'),
        ('piano', 'Piano', 'Пианино'), ('bell', 'Desk Bell', 'Звонок со стойки'), ('key_rack', 'Key Rack', 'Ключница'), ('guest_book', 'Guest Book', 'Гостевая книга'), ('booklets', 'House Rules', 'Правила проживания'), ('vending', 'Drinks Machine', 'Автомат с напитками'),
        ('radio', 'Wireless Set', 'Радиоприёмник'), ('clock', 'Clock with Thirteen Hours', 'Часы с тринадцатью делениями'), ('phone', 'Telephone', 'Телефон'), ('dollhouse', 'Model of a Room', 'Макет комнаты'), ('void_floor', 'Unseen Floor', 'Невидимый пол'),
        ('lift_door', 'Lift Door', 'Дверь лифта'), ('lift_panel', 'Lift Buttons', 'Кнопки лифта'), ('lift_dial', 'Lift Dial', 'Указатель этажей')]:
    tb('hotel_' + n, en, ru)
for n, en, ru in [
        ('card', 'Visiting Card', 'Визитка'), ('booklet', 'House Rules', 'Правила проживания'), ('tip', 'Tip', 'Чаевые'), ('key', 'Room Key', 'Ключ от номера'), ('sign.quiet', '"Do Not Disturb"', '«Не беспокоить»'),
        ('sign.tidy', '"Please Make Up the Room"', '«Уберите номер»'), ('sign', 'Door Sign', 'Табличка на дверь'), ('robe', 'Hotel Robe', 'Халат'), ('slippers', 'Hotel Slippers', 'Тапочки'), ('tea', 'Cup of Tea', 'Чашка чая'), ('cocoa', 'Cup of Cocoa', 'Чашка какао'), ('supper', 'Supper in the Room', 'Ужин в номер'),
        ('umbrella', 'Forgotten Umbrella', 'Забытый зонт'), ('lighter', "Some Guest's Lighter", 'Чья-то зажигалка'), ('hairpin', 'Hairpin', 'Шпилька'), ('plan_doors', 'Drawing: Doors and Numbers', 'Чертёж: двери и номера'),
        ('plan_walls', 'Drawing: Walls and Floors', 'Чертёж: стены и полы'), ('plan_lights', 'Drawing: Light', 'Чертёж: свет'), ('plan_furniture', 'Drawing: Furniture', 'Чертёж: мебель'), ('plan_service', 'Drawing: Reception', 'Чертёж: стойка и служба'),
        ('digit', 'Brass Digits', 'Латунные цифры'), ('guest_card.1', 'Bronze Guest Card', 'Бронзовая карта гостя'), ('guest_card.2', 'Silver Guest Card', 'Серебряная карта гостя'), ('guest_card.3', 'Gold Guest Card', 'Золотая карта гостя'),
        ('guest_card.4', 'Black Guest Card', 'Чёрная карта гостя'), ('guest_card.5', 'Card of a Permanent Guest', 'Карта постоянного гостя'), ('guest_card', 'Guest Card', 'Карта гостя'),
        ('porter_spawn_egg', 'Porter Spawn Egg', 'Яйцо призыва портье'), ('bellhop_spawn_egg', 'Bellhop Spawn Egg', 'Яйцо призыва коридорного'), ('paperer_spawn_egg', 'Paperer Spawn Egg', 'Яйцо призыва обойника'), ('cat_spawn_egg', 'Numberless Cat Spawn Egg', 'Яйцо призыва кота без номера')]:
    ti('hotel_' + n, en, ru)
for n, en, ru in [('porter', 'Mr Five-To', 'Господин Без Пяти'), ('bellhop', 'Bellhop', 'Коридорный'), ('cart', 'Luggage Cart', 'Багажная тележка'), ('paperer', 'Paperer', 'Обойник'), ('liftman', 'Liftman', 'Лифтёр'), ('cat', 'Cat without a Number', 'Кот без номера'),
                  ('dancer', 'Dancing Shadows', 'Танцующие тени'), ('sleeper', 'Sleeper', 'Спящий'), ('seat', 'Seat', 'Сиденье'), ('sign', 'Door Sign', 'Табличка на двери')]:
    t(f'entity.{M}.hotel_{n}', en, ru)
t(f'effect.{M}.hotel_tremble', 'Tremble', 'Дрожь')
t(f'tooltip.{M}.hotel_key', 'No. %s', '№ %s')

# ---------------------------------------------------------------- what is heard
for k, en, ru in [
        ('block.hotel_door.open', 'Hotel door opens', 'Дверь номера открывается'), ('block.hotel_door.close', 'Hotel door closes', 'Дверь номера закрывается'), ('block.hotel_door.locked', 'Door handle rattles', 'Дверная ручка не поддаётся'), ('block.hotel_door.key', 'Key turns', 'Ключ поворачивается'),
        ('block.hotel_door.knock', 'Knocking', 'Стук в дверь'), ('block.hotel_curtain.rustle', 'Curtain rustles', 'Шуршит портьера'), ('block.hotel_wallpaper.tear', 'Wallpaper tears', 'Рвутся обои'), ('block.hotel_lamp.click', 'Lamp clicks', 'Щёлкает лампа'),
        ('block.hotel_lamp.blink', 'Lamp blinks', 'Мигает лампа'), ('block.hotel_drawer.open', 'Drawer opens', 'Ящик выдвигается'), ('block.hotel_drawer.close', 'Drawer shuts', 'Ящик задвигается'), ('block.hotel_suitcase.open', 'Suitcase snaps open', 'Щёлкают замки чемодана'),
        ('block.hotel_suitcase.close', 'Suitcase shuts', 'Чемодан захлопывается'), ('block.hotel_wardrobe.creak', 'Wardrobe creaks', 'Скрипит шкаф'), ('block.hotel_bell.ring', 'Desk bell rings', 'Звонок на стойке'), ('block.hotel_piano.note', 'Piano sounds', 'Звучит пианино'),
        ('block.hotel_radio.whisper', 'Wireless whispers', 'Шепчет радио'), ('block.hotel_phone.ring', 'Telephone rings', 'Звонит телефон'), ('block.hotel_phone.voice', 'Voice in the receiver', 'Голос в трубке'), ('block.hotel_vending.serve', 'Machine pours a drink', 'Автомат наливает напиток'),
        ('block.hotel_key_rack.jingle', 'Keys jingle', 'Звенят ключи'), ('block.hotel_clock.strike', 'Clock strikes', 'Бьют часы'), ('block.hotel_clock.tick', 'Clock ticks in the wall', 'В стене тикают часы'), ('block.hotel_lift.ding', 'Lift arrives', 'Лифт приехал'),
        ('block.hotel_lift.move', 'Lift hums', 'Гудит лифт'), ('block.hotel_lift.doors', 'Lift doors slide', 'Двери лифта разъезжаются'), ('item.hotel_tip.clink', 'Tips clink', 'Звякают чаевые'), ('item.hotel_found', 'Item found', 'Найден предмет'), ('item.hotel_sign.hang', 'Sign swings on a handle', 'Табличка качается на ручке'),
        ('item.hotel_lighter.flick', 'Lighter flicks', 'Щёлкает зажигалка'), ('item.hotel_hairpin.pick', 'Lock gives way loudly', 'Замок громко поддаётся'), ('item.hotel_umbrella.open', 'Umbrella opens', 'Раскрывается зонт'),
        ('music.hotel.lobby', 'Musical box plays out of tune', 'Играет расстроенная шкатулка'), ('music.hotel.corridor', 'Distant piano', 'Пианино вдалеке'), ('ambient.hotel.hum', 'Corridor hums', 'Гудит коридор'), ('ambient.hotel.rain', 'Rain on the window', 'Дождь за окном'), ('ambient.hotel.steps_above', 'Steps on the floor above', 'Шаги этажом выше'),
        ('ambient.hotel.whisper', 'Somebody whispers', 'Кто-то шепчет'), ('ambient.hotel.creak', 'Something creaks', 'Что-то скрипнуло'), ('ambient.hotel.shiver', 'Your hands shake', 'Дрожат руки'), ('ambient.hotel.heart', 'Your heart beats', 'Стучит сердце'), ('ambient.hotel.unfolds', 'Floor appears', 'Проступает пол'),
        ('ambient.hotel.right', 'Correct', 'Верно'), ('ambient.hotel.wrong', 'Incorrect', 'Неверно'), ('ambient.hotel.whale', 'Distant whale call', 'Далёкий зов кита'),
        ('music.hotel.waltz_long', 'Waltz plays', 'Играет вальс'), ('music.hotel.waltz_short', 'Waltz plays', 'Играет вальс'), ('music.hotel.waltz_false', 'Waltz stumbles', 'Вальс сбивается'),
        ('hotel.behind.water', 'Water behind the door', 'За дверью льётся вода'), ('hotel.behind.snore', 'Snoring behind the door', 'За дверью храпят'), ('hotel.behind.music', 'Music behind the door', 'За дверью музыка'), ('hotel.behind.fire', 'Fire crackles behind the door', 'За дверью трещит камин'),
        ('hotel.behind.wind', 'Wind behind the door', 'За дверью ветер'), ('hotel.behind.steps', 'Steps behind the door', 'За дверью шаги'), ('hotel.behind.phone', 'Telephone rings behind the door', 'За дверью звонит телефон'), ('hotel.behind.clock', 'Clock ticks behind the door', 'За дверью тикают часы'),
        ('hotel.behind.lift', 'Lift hums behind the door', 'За дверью гудит лифт'),
        ('entity.hotel_porter.speak', 'Porter dings', 'Портье звякает'), ('entity.hotel_porter.angry', 'Porter clangs', 'Портье возмущённо звенит'), ('entity.hotel_porter.hurt', 'Porter jangles', 'Портье дребезжит'),
        ('entity.hotel_bellhop.step', 'Suitcases patter', 'Топочут чемоданы'), ('entity.hotel_bellhop.locks', 'Bellhop snaps his locks', 'Коридорный щёлкает замками'), ('entity.hotel_bellhop.grab', 'Bellhop snatches something', 'Коридорный что-то схватил'), ('entity.hotel_bellhop.pleased', 'Bellhop is pleased', 'Коридорный доволен'),
        ('entity.hotel_bellhop.hurt', 'Bellhop creaks', 'Коридорный скрипит'), ('entity.hotel_cart.squeak', 'Wheels squeak nearer', 'Скрип колёс приближается'), ('entity.hotel_cart.roll', 'Luggage cart rolls', 'Катится багажная тележка'), ('entity.hotel_cart.take', 'Luggage cart takes somebody along', 'Тележка кого-то увозит'),
        ('entity.hotel_paperer.ripple', 'Pattern ripples on the wall', 'Рисунок на стене идёт рябью'), ('entity.hotel_paperer.grab', 'Paperer grabs', 'Обойник хватает'), ('entity.hotel_paperer.let_go', 'Paperer lets go', 'Обойник отпускает'), ('entity.hotel_liftman.speak', 'Liftman clears his throat', 'Лифтёр откашливается'),
        ('entity.hotel_cat.purr', 'Cat purrs', 'Кот мурчит'), ('entity.hotel_cat.mew', 'Cat mews', 'Кот мяучит'), ('entity.hotel_cat.hiss', 'Cat hisses', 'Кот шипит'), ('entity.hotel_dancer.swish', 'Skirts swish', 'Шуршат юбки'), ('entity.hotel_dancer.turn', 'Everybody stops', 'Все замирают'),
        ('entity.hotel_sleeper.snore', 'Sleeper snores', 'Спящий храпит'), ('entity.hotel_sleeper.stir', 'Sleeper stirs', 'Спящий ворочается')]:
    t(f'subtitles.{M}.{k}', en, ru)

# ---------------------------------------------------------------- what is said
# By the game itself: what has happened, what is needed, how much of it, and no more (see lang14.py for the rule and for all the rest of the mod).
_HSAID = '''
pillow | Card placed under the pillow. Dreams paid: %s | Визитка положена под подушку. Списано грёз: %s
pillow_back | Card taken back. Dreams returned: %s | Визитка возвращена. Возвращено грёз: %s
pillow_taken | A card is already under a pillow. Bed: %s, %s, %s | Визитка уже лежит под подушкой. Кровать: %s, %s, %s
no_headboard | A bed with a dreamer's headboard is required | Нужна кровать с изголовьем сновидца
no_deposit | Dreams required in a vial: %s | Нужно грёз в фиале: %s
card_new | Received: a new visiting card | Получена новая визитка
five_to | Your sleep ends in %s s. Items found after the last landing will be lost | Сон закончится через %s с. Предметы, найденные после последней площадки, будут потеряны
made_up | You can't go back: the previous room no longer exists | Вернуться нельзя: предыдущего номера больше нет
locked | Locked. The key is in this room | Заперто. Ключ находится в этой комнате
wake_here | Items found this night will be lost. Repeat to wake up | Находки этой ночи пропадут. Повторите, чтобы проснуться
checked_out | You have checked out of the hotel | Вы выписались из отеля
dawn | Your sleep has ended. The hotel has checked you out | Сон закончился. Отель выписал вас
evicted | You have been evicted from the hotel | Вас выселили из отеля
evicted_deposit | You have been evicted from the hotel. The deposit is not returned | Вас выселили из отеля. Задаток не возвращается
result | Last room: %s. Items kept: %s, lost: %s | Последний номер: %s. Предметов сохранено: %s, потеряно: %s
back.cart | The Luggage Cart has taken you back to room %s | Багажная тележка увезла вас к номеру %s
back.liar | Wrong door. You have been returned to room %s | Неверная дверь. Вы возвращены к номеру %s
back.lift | The lift has taken you back to room %s | Лифт увёз вас к номеру %s
called_back | Your party has paid for your return. Fall asleep by a dreamer's headboard before dawn | Ваша компания оплатила ваше возвращение в отель. Усните у изголовья сновидца до рассвета
no_floor | The next floor is not available yet | Следующий этаж пока недоступен
card_earned | Received: %s | Получено: %s
card_awake | Can only be used in a dream | Можно использовать только во сне
card_not_yours | This card belongs to another player | Эта карта принадлежит другому игроку
card_served | Already used this night | Этой ночью уже использовано
card_empty | Your cloakroom is empty | Ваша камера хранения пуста
poor | Tips required: %s | Нужно чаевых: %s
snatched | The Bellhop has stolen: %s. Hit him to get it back | Коридорный украл: %s. Ударьте его, чтобы вернуть
in_lost | The stolen item is now in the lost and found at the desk | Украденный предмет находится в бюро находок у стойки
no_supper | That was not the Bellhop. The supper order is cancelled | Это был не коридорный. Заказ ужина отменён
supper_back | Supper was not delivered. Tips returned: %s | Ужин не доставлен. Возвращено чаевых: %s
few_digits | Brass digits required: %s | Нужно латунных цифр: %s
phone_breath | You hear breathing on the phone | В трубке слышно дыхание
radio.clear | Forecast: clear for about %s min | Прогноз: ясно, ещё около %s мин
radio.rain | Forecast: rain for about %s min | Прогноз: дождь, ещё около %s мин
radio.storm | Forecast: thunderstorm for about %s min | Прогноз: гроза, ещё около %s мин
'''
for _l in _HSAID.strip().split('\n'):
    _k, _e, _r = _l.split(' | ')
    t(f'message.{M}.hotel.{_k}', _e, _r)
# By those who speak: a line in the chat under their own name. The Porter, and a voice on the telephone.
for k, en, ru in [
        ('porter.expected', 'Good evening. Please come to the desk.', 'Добрый вечер. Подойдите, пожалуйста, к стойке.'),
        ('porter.welcome', 'Here are your visiting card and the house rules. To come back here, put the card under your pillow.', 'Вот ваша визитка и правила проживания. Чтобы вернуться сюда, положите визитку под подушку.'),
        ('porter.twice', 'Please ring only once.', 'Звоните, пожалуйста, один раз.'),
        ('porter.shut', 'The desk is closed for one minute.', 'Стойка закрыта на одну минуту.'),
        ('porter.lift', 'You have rung three times. The lift will take you back.', 'Вы позвонили три раза. Лифт отвезёт вас назад.'),
        ('porter.polite', 'Thank you for your courtesy. This is for you.', 'Спасибо за вежливость. Это вам.'),
        ('porter.supper', 'The bellhop will bring supper to one of the next rooms. He always knocks twice.', 'Коридорный принесёт ужин в один из следующих номеров. Он всегда стучит два раза.'),
        ('porter.supper.coming', 'Your supper has already been ordered.', 'Ваш ужин уже заказан.'),
        ('phone.voice', '%s (on the phone)', '%s (по телефону)'),
        ('phone.key.left', 'The key is on the left: %s.', 'Ключ слева: %s.'), ('phone.key.right', 'The key is on the right: %s.', 'Ключ справа: %s.'),
        ('phone.key.ahead', 'The key is in front of you: %s.', 'Ключ впереди: %s.'), ('phone.key.behind', 'The key is behind you: %s.', 'Ключ сзади: %s.')]:
    t(f'hotel.{M}.{k}', en, ru)
for k, en, ru in [
        ('hotel_desk', 'Reception', 'Стойка'), ('hotel_lift', 'Select a floor', 'Выберите этаж'), ('hotel_call', 'Select an item', 'Выберите предмет'), ('hotel_bag', "Bellhop's Suitcase", 'Чемодан коридорного'),
        ('hotel_desk.out', 'Check out', 'Выписаться'), ('hotel_desk.out.tip', 'Wake up and keep everything you have found', 'Проснуться и сохранить всё найденное'),
        ('hotel_desk.bed', 'To the bed', 'К кровати'), ('hotel_desk.bed.tip', 'This item will be at your bed when you wake up, even if you are evicted', 'Этот предмет окажется у вашей кровати, даже если вас выселят'),
        ('hotel_desk.lost', 'Lost and found', 'Бюро находок'), ('hotel_desk.back', 'Bring back: %s', 'Вернуть: %s'), ('hotel_desk.dawn', 'Time left: %s', 'Осталось: %s'),
        ('hotel_desk.supper', 'Delivered to one of the next rooms', 'Доставка в один из следующих номеров'), ('hotel_desk.supper.comes', 'Already ordered', 'Уже заказан'), ('hotel_desk.priced', '%s (tips: %s)', '%s (чаевые: %s)'),
        ('hotel_lift.lobby', 'Lobby', 'Холл'), ('hotel_lift.landing', 'After No. %s', 'После № %s'), ('hotel_lift.tip', 'Without a tip the floor is random', 'Без чаевых этаж случайный'),
        ('hotel_buttons', 'Room required: %s', 'Нужен номер: %s'), ('hotel_number', 'Enter a number', 'Введите число'), ('hotel_number.done', 'Done', 'Готово'), ('hotel_number.none', 'No number', 'Без номера'),
        ('hotel_rules', 'House Rules', 'Правила проживания'), ('hotel_rules.none', 'No rules discovered yet', 'Открытых правил пока нет'),
        ('hotel_book', 'Guest Book', 'Гостевая книга'), ('hotel_book.night', 'In one night: %s', 'За одну ночь: %s'), ('hotel_book.nights', 'Nights: %s', 'Ночей: %s'), ('hotel_book.words', 'Comment', 'Отзыв'),
        ('hotel_book.sign', 'Save', 'Сохранить'), ('hotel_book.empty', 'No entries yet', 'Записей пока нет'), ('hotel_struggle', '[%s] or [%s]: break free', '[%s] или [%s]: вырваться')]:
    t(f'screen.{M}.{k}', en, ru)
for k, en, ru in [('on', 'The hotel is enabled', 'Отель включён'), ('gentle', 'The hotel is enabled in gentle mode: half the fright, no voices', 'Отель включён в мягком режиме: вдвое меньше страха, без голосов'),
                  ('off', 'The hotel is disabled', 'Отель отключён'), ('busy', 'Players in the hotel: %s, parties: %s, load: %s ms per tick', 'Игроков в отеле: %s, компаний: %s, нагрузка: %s мс за тик')]:
    t(f'command.{M}.hotel.{k}', en, ru)

# ---------------------------------------------------------------- the booklet "House rules": a line for each rule that has been met
for k, en, ru in [
        ('lobby', 'To check in for a night, put the visiting card under your pillow. The deposit is returned when you check out.', 'Чтобы заселиться на ночь, положите визитку под подушку. При выписке задаток возвращают.'),
        ('bell', 'Ring the bell once. If it is rung three times in a row, the desk closes or the lift takes you back.', 'Звоните в звонок один раз. После трёх звонков подряд стойка закрывается или лифт увозит вас назад.'),
        ('key', 'The key to a locked room is in the room before its door: in a drawer, a wardrobe, a suitcase or on a hook.', 'Ключ от запертой двери лежит в комнате перед ней: в ящике, шкафу, чемодане или на крючке.'),
        ('landing', 'If dawn comes, you keep the items carried to a landing and lose those found after it. If you are evicted, you lose all of them.', 'На рассвете предметы, донесённые до площадки, сохраняются, а найденные после неё пропадают. При выселении пропадают все.'),
        ('tremble', 'A fire, a blanket and tea stop your hands from shaking.', 'Дрожь в руках снимают камин, плед и чай.'),
        ('bellhop', 'The bellhop asks for a tip once. With a tip he carries your items. Without one he steals an item and runs away.', 'Коридорный просит чаевые один раз. За чаевые он носит ваши вещи. Без чаевых крадёт одну и убегает.'),
        ('supper', 'Supper is brought by the bellhop. He always knocks twice. After three knocks do not open the door.', 'Ужин приносит коридорный. Он всегда стучит два раза. После трёх ударов дверь не открывайте.'),
        ('cart', 'If the lamps blink one after another, stand close to a wall: the luggage cart goes down the middle.', 'Если лампы мигают по очереди, встаньте вплотную к стене: багажная тележка едет посередине.'),
        ('paperer', 'If the pattern on a wall ripples, stay away from the walls. The Paperer can\'t leave the wallpaper or cross torn wallpaper.', 'Если рисунок на стене идёт рябью, держитесь дальше от стен. Обойник не может сойти с обоев и пройти через рваные.'),
        ('liftman', 'Select a floor and leave a tip. Without a tip the Liftman selects the floor himself.', 'Выберите этаж и оставьте чаевые. Без чаевых этаж выбирает лифтёр.'),
        ('cat', 'It is safe where the cat sleeps. Stroke it, and it will sit down by the right door.', 'Там, где спит кот, безопасно. Погладьте его, и он сядет у нужной двери.'),
        ('long', 'Do not run in the long corridor. Its door comes nearer only when you walk.', 'Не бегите по длинному коридору. Его дверь приближается, только если идти шагом.'),
        ('behind', 'The door appears in a wall that nobody looks at. When it has appeared, keep looking at it.', 'Дверь появляется в стене, на которую никто не смотрит. Когда она появится, не отводите от неё взгляд.'),
        ('dollhouse', 'If the handle of the door is painted on, open the door of the model on the table.', 'Если ручка двери нарисована, откройте дверь в макете на столе.'),
        ('falling', 'To stop falling, take hold of the chandelier.', 'Чтобы перестать падать, схватитесь за люстру.'),
        ('stairs', 'Go down these stairs backwards.', 'По этой лестнице спускайтесь спиной вперёд.'),
        ('two_doors', 'Of two doors with the same number the right one has light under it.', 'Из двух дверей с одним номером верна та, из-под которой идёт свет.'),
        ('asleep', 'Approach the sleeper sneaking. If the sleeper wakes up, you start again from the door.', 'Подходите к спящему крадучись. Если он проснётся, вы начнёте снова от двери.'),
        ('party', 'Move only while the music is playing.', 'Двигайтесь, только пока играет музыка.'),
        ('wrong_lift', 'Press between the buttons 12 and 14.', 'Нажмите между кнопками 12 и 14.'),
        ('void', 'Do not look down. The floor disappears when you look at it.', 'Не смотрите вниз. Пол исчезает, если на него посмотреть.'),
        ('phone', 'Answer the telephone. The voice says where the key is.', 'Ответьте на звонок. Голос скажет, где ключ.'),
        ('thirteen', 'To find room 13, stand still for thirteen seconds in the corridor after room 12.', 'Чтобы найти номер 13, простойте тринадцать секунд без движения в коридоре после номера 12.')]:
    t(f'hotel.{M}.rule.{k}', en, ru)
