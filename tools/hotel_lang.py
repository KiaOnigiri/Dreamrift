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
                  ('dancer', 'Dancing Shadows', 'Танцующие тени'), ('sleeper', 'You', 'Ты'), ('seat', 'Seat', 'Сиденье'), ('sign', 'Door Sign', 'Табличка на двери')]:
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
        ('block.hotel_lift.move', 'Lift hums', 'Гудит лифт'), ('block.hotel_lift.doors', 'Lift doors slide', 'Двери лифта разъезжаются'), ('item.hotel_tip.clink', 'Tips clink', 'Звякают чаевые'), ('item.hotel_found', 'Something found', 'Что-то нашлось'), ('item.hotel_sign.hang', 'Sign swings on a handle', 'Табличка качается на ручке'),
        ('item.hotel_lighter.flick', 'Lighter flicks', 'Щёлкает зажигалка'), ('item.hotel_hairpin.pick', 'Lock gives way loudly', 'Замок громко поддаётся'), ('item.hotel_umbrella.open', 'Umbrella opens', 'Раскрывается зонт'),
        ('music.hotel.lobby', 'Musical box plays out of tune', 'Играет расстроенная шкатулка'), ('music.hotel.corridor', 'A piano far off', 'Где-то далеко пианино'), ('ambient.hotel.hum', 'Corridor hums', 'Гудит коридор'), ('ambient.hotel.rain', 'Rain on the window', 'Дождь за окном'), ('ambient.hotel.steps_above', 'Steps on the floor above', 'Шаги этажом выше'),
        ('ambient.hotel.whisper', 'Somebody whispers', 'Кто-то шепчет'), ('ambient.hotel.creak', 'Something creaks', 'Что-то скрипнуло'), ('ambient.hotel.shiver', 'Your hands shake', 'Дрожат руки'), ('ambient.hotel.heart', 'Your heart beats', 'Стучит сердце'), ('ambient.hotel.unfolds', 'Floor appears', 'Проступает пол'),
        ('ambient.hotel.right', 'That was right', 'Так и надо'), ('ambient.hotel.wrong', 'That was wrong', 'Так не надо'), ('ambient.hotel.whale', 'Something vast calls beyond the rain', 'За дождём зовёт что-то огромное'),
        ('music.hotel.waltz_long', 'Waltz plays', 'Играет вальс'), ('music.hotel.waltz_short', 'Waltz plays', 'Играет вальс'), ('music.hotel.waltz_false', 'Waltz stumbles', 'Вальс сбивается'),
        ('hotel.behind.water', 'Water behind the door', 'За дверью льётся вода'), ('hotel.behind.snore', 'Snoring behind the door', 'За дверью храпят'), ('hotel.behind.music', 'Music behind the door', 'За дверью музыка'), ('hotel.behind.fire', 'Fire crackles behind the door', 'За дверью трещит камин'),
        ('hotel.behind.wind', 'Wind behind the door', 'За дверью ветер'), ('hotel.behind.steps', 'Steps behind the door', 'За дверью шаги'), ('hotel.behind.phone', 'Telephone rings behind the door', 'За дверью звонит телефон'), ('hotel.behind.clock', 'Clock ticks behind the door', 'За дверью тикают часы'),
        ('hotel.behind.lift', 'Lift hums behind the door', 'За дверью гудит лифт'),
        ('entity.hotel_porter.speak', 'Porter dings', 'Портье звякает'), ('entity.hotel_porter.angry', 'Porter clangs', 'Портье возмущённо звенит'), ('entity.hotel_porter.hurt', 'Porter jangles', 'Портье дребезжит'),
        ('entity.hotel_bellhop.step', 'Suitcases patter', 'Топочут чемоданы'), ('entity.hotel_bellhop.locks', 'Bellhop snaps his locks', 'Коридорный щёлкает замками'), ('entity.hotel_bellhop.grab', 'Bellhop snatches something', 'Коридорный что-то схватил'), ('entity.hotel_bellhop.pleased', 'Bellhop is pleased', 'Коридорный доволен'),
        ('entity.hotel_bellhop.hurt', 'Bellhop creaks', 'Коридорный скрипит'), ('entity.hotel_cart.squeak', 'Wheels squeak nearer', 'Скрип колёс приближается'), ('entity.hotel_cart.roll', 'Luggage cart rolls', 'Катится багажная тележка'), ('entity.hotel_cart.take', 'Luggage cart takes somebody along', 'Тележка кого-то увозит'),
        ('entity.hotel_paperer.ripple', 'Pattern ripples on the wall', 'Рисунок на стене идёт рябью'), ('entity.hotel_paperer.grab', 'Paperer grabs', 'Обойник хватает'), ('entity.hotel_paperer.let_go', 'Paperer lets go', 'Обойник отпускает'), ('entity.hotel_liftman.speak', 'Liftman clears his throat', 'Лифтёр откашливается'),
        ('entity.hotel_cat.purr', 'Cat purrs', 'Кот мурчит'), ('entity.hotel_cat.mew', 'Cat mews', 'Кот мяучит'), ('entity.hotel_cat.hiss', 'Cat hisses', 'Кот шипит'), ('entity.hotel_dancer.swish', 'Skirts swish', 'Шуршат юбки'), ('entity.hotel_dancer.turn', 'Everybody stops', 'Все замирают'),
        ('entity.hotel_sleeper.snore', 'You snore', 'Ты храпишь'), ('entity.hotel_sleeper.stir', 'You stir in your sleep', 'Ты ворочаешься во сне')]:
    t(f'subtitles.{M}.{k}', en, ru)

# ---------------------------------------------------------------- what is said
for k, en, ru in [
        ('pillow', 'The card is under the pillow. Deposit: %s dreams', 'Визитка под подушкой. Задаток: %s грёз'), ('pillow_taken', 'Your card already lies under some pillow', 'Твоя визитка уже лежит под какой-то подушкой'),
        ('no_headboard', 'The card says: "Beds with a dreamer\'s headboard only"', 'На визитке мелко: «Только кровати с изголовьем»'), ('no_deposit', 'The card says: "Deposit, %s dreams, in a vial"', 'На визитке мелко: «Задаток %s грёз, фиалом»'),
        ('five_to', 'Somewhere a clock strikes: five to thirteen', 'Где-то бьют часы: без пяти тринадцать'), ('made_up', 'Behind the door somebody is changing the sheets', 'За дверью уже меняют простыни'), ('locked', 'Locked. The key never leaves its room', 'Заперто. Ключ из номера не выносят'),
        ('wake_here', 'To wake here is to be put out without your finds. Once more, if you mean it', 'Проснуться здесь значит выселиться без находок. Ещё раз, если всерьёз'), ('checked_out', 'You have checked out. Last number: %s', 'Ты выписался. Последний номер: %s'),
        ('dawn', 'Dawn. The hotel has checked you out itself. Last number: %s', 'Рассвет. Отель выписал тебя сам. Последний номер: %s'), ('evicted', 'You have been put out. What was found tonight stayed there. Last number: %s', 'Тебя выселили. Всё найденное этой ночью осталось там. Последний номер: %s'),
        ('called_back', 'The telephone in your head rings: your party has paid for you. Fall asleep by a headboard before dawn', 'В голове звонит телефон: твоя компания заплатила за тебя. Усни у изголовья до рассвета'), ('no_floor', 'The sheets on the next floor are still drying', 'На следующем этаже ещё сохнут простыни'),
        ('card_earned', 'The Porter hands you something: %s', 'Портье вручает тебе: %s'), ('card_awake', 'The card is good in dreams only', 'Карта действует только во сне'), ('card_not_yours', 'This is somebody else\'s card', 'Это чужая карта'),
        ('card_served', 'The bellhop has been to you tonight', 'Коридорный сегодня уже приходил'), ('card_empty', 'Your cloakroom is empty', 'Твоя камера хранения пуста'), ('poor', 'Too few tips', 'Не хватает чаевых'), ('snatched', 'Snatched from you: %s', 'У тебя выхватили: %s'),
        ('in_lost', 'It will turn up in the lost and found', 'Найдётся в бюро находок'), ('no_supper', 'Somebody has had your supper', 'Твой ужин кто-то съел'), ('few_digits', 'That takes %s digits', 'На это нужно цифр: %s'),
        ('radio.clear', '...clear for about %s min...', '...ясно ещё минут %s...'), ('radio.rain', '...rain for about %s min more...', '...дождь ещё минут %s...'), ('radio.storm', '...a storm for about %s min more, stay indoors...', '...гроза ещё минут %s, не выходите...')]:
    t(f'message.{M}.hotel.{k}', en, ru)
for k, en, ru in [
        ('expected', '— Good evening. You have been expected', '— Добрый вечер. Вас ждали'), ('welcome', '— Your card. Under the pillow, if you please. And do read the rules', '— Ваша визитка. Кладите под подушку. И прочтите, будьте добры, правила'),
        ('twice', '— Once is quite enough', '— Одного раза достаточно'), ('shut', '— The desk is closed for a minute', '— Стойка закрыта на минуту'), ('lift', '— The lift for the impatient gentleman', '— Лифт для нетерпеливых'),
        ('polite', '— For your courtesy', '— За вежливость'), ('supper', '— Supper will be brought to your room. He knocks twice. Twice only', '— Ужин принесут в номер. Он стучит дважды. Только дважды'),
        ('supper.coming', '— Your supper is on its way', '— Ваш ужин уже несут')]:
    t(f'hotel.{M}.porter.{k}', en, ru)
for k, en, ru in [
        ('own', '— "%s", says your own voice', '— «%s», говорит твой собственный голос'), ('breath', '— Somebody breathes in the receiver, in time with you', '— В трубке кто-то дышит, в такт с тобой'),
        ('key.left', '— "...to the left. In the... %s..."', '— «...слева. Там, где... %s...»'), ('key.right', '— "...to the right. In the... %s..."', '— «...справа. Там, где... %s...»'), ('key.behind', '— "...straight on. In the... %s..."', '— «...прямо. Там, где... %s...»')]:
    t(f'hotel.{M}.phone.{k}', en, ru)
for k, en, ru in [
        ('hotel_desk', 'Reception', 'Стойка'), ('hotel_lift', 'Which floor?', 'Какой этаж?'), ('hotel_call', 'What shall he bring?', 'Что принести?'), ('hotel_bag', "Bellhop's top suitcase", 'Верхний чемодан коридорного'),
        ('hotel_desk.out', 'Check out', 'Выписаться'), ('hotel_desk.bed', 'To the bed', 'К кровати'), ('hotel_desk.bed.tip', 'Whatever happens, it will be by your bed when you wake', 'Что бы ни случилось, это будет у кровати, когда проснёшься'),
        ('hotel_desk.store', 'Cloakroom', 'Камера хранения'), ('hotel_desk.lost', 'Lost and found', 'Бюро находок'), ('hotel_desk.back', 'Call back: %s', 'Вернуть: %s'), ('hotel_desk.tips', 'Tips: %s', 'Чаевые: %s'), ('hotel_desk.dawn', 'Till dawn: %s', 'До рассвета: %s'),
        ('hotel_desk.sold', 'For tips', 'За чаевые'), ('hotel_desk.supper', 'It is brought to one of the next rooms', 'Принесут в один из следующих номеров'), ('hotel_desk.supper.comes', 'It is on its way', 'Уже несут'), ('hotel_desk.out.tip', 'Wake with everything you have found', 'Проснуться со всем, что нашёл'), ('hotel_desk.priced', '%s (tips: %s)', '%s (чаевые: %s)'), ('hotel_lift.lobby', 'Lobby', 'Холл'), ('hotel_lift.landing', 'After No. %s', 'После № %s'), ('hotel_lift.tip', 'Without a tip he goes where he likes', 'Без чаевых везёт куда захочет сам'),
        ('hotel_buttons', 'You need No. %s', 'Тебе нужен № %s'), ('hotel_number', 'What number?', 'Какой номер?'), ('hotel_number.done', 'Screw on', 'Привинтить'), ('hotel_number.none', 'Without a number', 'Без номера'),
        ('hotel_rules', 'House Rules', 'Правила проживания'), ('hotel_rules.none', 'The pages are blank. They are said to fill in when a rule has been met', 'Страницы пусты. Говорят, строка проступает, когда с правилом столкнёшься'),
        ('hotel_book', 'Guest Book', 'Гостевая книга'), ('hotel_book.best', 'Farthest: No. %s', 'Дальше всего: № %s'), ('hotel_book.night', 'In one night: %s', 'За одну ночь: %s'), ('hotel_book.nights', 'Nights: %s', 'Ночей: %s'), ('hotel_book.words', 'A word from you', 'Пара слов от тебя'),
        ('hotel_book.sign', 'Sign', 'Записать'), ('hotel_book.empty', 'Nobody has gone farther than the lobby yet', 'Дальше холла пока никто не заходил'), ('hotel_struggle', 'Duck and strike to tear loose', 'Приседай и бей, чтобы вырваться')]:
    t(f'screen.{M}.{k}', en, ru)
for k, en, ru in [('on', 'The hotel is open', 'Отель открыт'), ('gentle', 'The hotel is open and gentle with its guests', 'Отель открыт и бережёт гостей'), ('off', 'The hotel is closed', 'Отель закрыт'),
                  ('busy', 'Guests: %s, houses: %s, %s ms a tick', 'Гостей: %s, домов: %s, %s мс на тик')]:
    t(f'command.{M}.hotel.{k}', en, ru)

# ---------------------------------------------------------------- "House rules": a line for each rule that has been met, in the Porter's manner
for k, en, ru in [
        ('lobby', 'A card under the pillow is a room for the night. The deposit comes back to those who check out.', 'Визитка под подушкой означает номер на ночь. Задаток возвращается тем, кто выписался.'),
        ('bell', 'The bell is rung once, and courtesy is rewarded. Twice is impatience. Three times is the lift down.', 'В звонок звонят один раз, и вежливость вознаграждается. Два раза — нетерпение. Три раза — лифт вниз.'),
        ('key', 'A locked room keeps its key inside. Kindly look in the drawers.', 'Ключ от запертого номера лежит в самом номере. Загляните в ящики.'),
        ('landing', 'What you have carried to a landing is yours by morning. What you have not is at the hotel\'s disposal.', 'Донесённое до площадки утром будет вашим. Остальным распоряжается отель.'),
        ('tremble', 'Shaking hands are cured by the fire, a blanket and tea. The management recommends all three.', 'Дрожь в руках лечат камин, плед и чай. Дирекция рекомендует всё сразу.'),
        ('bellhop', 'The bellhop holds out his hand once. A tip, and he carries. No tip, and he carries off.', 'Коридорный протягивает руку один раз. С чаевыми он несёт. Без чаевых уносит.'),
        ('supper', 'Supper is brought by the bellhop. He knocks twice. If there are three knocks, it is not he.', 'Ужин приносит коридорный. Он стучит два раза. Если стук тройной, это не он.'),
        ('cart', 'If the lamps blink one after another, stand against the wall: the cart keeps to the middle.', 'Если лампы мигают по очереди, прижмитесь к стене: тележка держится середины.'),
        ('paperer', 'If the pattern ripples, keep to the carpet. He does not leave the wallpaper, and does not cross a tear.', 'Если рисунок на стене пошёл рябью, держитесь ковра. С обоев он не сходит, через рваное место не проходит.'),
        ('liftman', 'Name the floor and tip the Liftman. He has preferences of his own.', 'Назовите этаж и не забудьте лифтёра. У него есть собственные предпочтения.'),
        ('cat', 'The cat has no number and is not on the staff. Where it sleeps, sleep too.', 'Кот без номера в штате не состоит. Где он спит, спите и вы.'),
        ('long', 'Guests do not run in the corridors.', 'В коридорах не бегают.'),
        ('behind', 'The door is behind you. Look away from the wall long enough, and then do not take your eyes off it.', 'Дверь у вас за спиной. Дайте стене побыть одной, а потом не сводите с неё глаз.'),
        ('dollhouse', 'If the handle is painted on, look for a smaller one.', 'Если ручка нарисована, поищите ручку поменьше.'),
        ('falling', 'Falling guests are asked to hold on to the chandelier.', 'Падающих гостей просят держаться за люстру.'),
        ('stairs', 'These stairs are taken backwards.', 'По этой лестнице спускаются спиной вперёд.'),
        ('two_doors', 'Of two doors with one number, the true one has light under it.', 'Из двух дверей с одним номером свет горит под настоящей.'),
        ('asleep', 'Do not wake yourself.', 'Не будите себя.'),
        ('party', 'One dances while the music plays, and stands when it does not.', 'Танцуют, пока играет музыка. Когда не играет, стоят.'),
        ('wrong_lift', 'There is no thirteenth button. There is a place for it.', 'Тринадцатой кнопки нет. Место для неё есть.'),
        ('void', 'Kindly do not look down. There is a floor as long as nobody checks.', 'Просьба не смотреть вниз. Пол есть, пока его не проверяют.'),
        ('phone', 'Telephones are answered. One should listen to oneself now and then.', 'На звонки отвечают. Иногда полезно послушать самого себя.'),
        ('thirteen', 'There is no thirteenth room. The staff knows nothing about it.', 'Тринадцатого номера нет. Персонал о нём ничего не знает.')]:
    t(f'hotel.{M}.rule.{k}', en, ru)
