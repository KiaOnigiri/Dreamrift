# The words of the deep in both languages. Run by gen_data.py after the other language files; t(key, en, ru) as there. What the game says by itself (messages, screens, tooltips, commands) is said the way the
# game says such things: what has happened, what is needed, how much of it. Over the hotbar there is room for some fifty letters.
for _k, _en, _ru in [
        ('silt', 'Deep Silt', 'Глубинный ил'), ('pale_silt', 'Pale Silt', 'Светлый ил'), ('sod', 'Deep Sod', 'Глубинный дёрн'), ('shellstone', 'Shellstone', 'Ракушечник'), ('grass', 'Deep Grass', 'Глубинная трава'),
        ('ribbon', 'Ribbonweed', 'Лентовик'), ('clam', 'Memory Clam', 'Моллюск памяти'), ('lost', 'Something Lost', 'Потерянная вещь'), ('surface', 'Water Surface', 'Поверхность воды'), ('film', 'Water Film', 'Водяная плёнка'),
        ('glow', 'Glimmer', 'Отсвет'), ('shellstone_bricks', 'Shellstone Bricks', 'Ракушечные кирпичи'), ('shellstone_brick_stairs', 'Shellstone Brick Stairs', 'Ступени из ракушечных кирпичей'),
        ('shellstone_brick_slab', 'Shellstone Brick Slab', 'Плита из ракушечных кирпичей'), ('shellstone_brick_wall', 'Shellstone Brick Wall', 'Ограда из ракушечных кирпичей'), ('pearl_tile', 'Pearl Tiles', 'Жемчужная плитка'),
        ('brass_plating', 'Brass Plating', 'Латунная обшивка'), ('copper_plating', 'Riveted Copper Plating', 'Медная обшивка на заклёпках'), ('porthole', 'Porthole', 'Иллюминатор'), ('window', 'Lit Window', 'Горящее окно'),
        ('glass', 'Deep Glass', 'Глубинное стекло'), ('pipe', 'Brass Pipe', 'Латунная труба'), ('chain', 'Anchor Chain', 'Якорная цепь'), ('hatch', 'Brass Hatch', 'Латунный люк'), ('lamp', 'Deep Lamp', 'Глубинная лампа'),
        ('table_setting', 'Place Setting', 'Накрытое место'), ('buoy', 'Buoy', 'Буй'), ('dome_heart', 'Heart of the Dome', 'Сердце купола'), ('photo_table', "Photographer's Table", 'Стол фотографа'),
        ('frame', 'Photograph Frame', 'Рамка для снимка'), ('figurehead', 'Figurehead', 'Носовая фигура'), ('ship_bell', "Ship's Bell", 'Корабельный колокол'), ('tall_clock', 'Tall Clock', 'Напольные часы'),
        ('ship_wheel', "Ship's Wheel", 'Штурвал'), ('piano', 'Grand Piano', 'Рояль')]:
    t(f'block.{M}.deep_{_k}', _en, _ru)
for _k, _en, _ru in [
        ('camera', 'Camera', 'Фотоаппарат'), ('photo', 'Photograph', 'Снимок'), ('album', 'Album', 'Альбом'), ('pearl', 'Pearl of Memory', 'Жемчужина памяти'), ('grass', 'Deep Grass', 'Глубинная трава'), ('dome', 'Folded Dome', 'Сложенный купол'),
        ('passage', 'Folded Passage', 'Сложенный переход'), ('net', 'Letter Net', 'Сачок для букв'), ('tag', 'Brass Tag', 'Латунная бирка'), ('tag.of', 'Tag: %s', 'Бирка: %s'), ('suit_helmet', 'Diving Helmet', 'Водолазный шлем'),
        ('suit_jacket', 'Diving Jacket', 'Водолазная куртка'), ('suit_trousers', 'Diving Trousers', 'Водолазные штаны'), ('suit_boots', 'Lead Boots', 'Свинцовые ботинки'), ('whale_shell', 'Whale Shell', 'Китовая раковина'),
        ('umbrella', 'Lost Umbrella', 'Потерянный зонт'), ('her_umbrella', "The Ferrywoman's Umbrella", 'Зонт Паромщицы'), ('letter', 'Unsent Letter', 'Неотправленное письмо'), ('toy', 'Tin Fish', 'Жестяная рыбка'),
        ('scrap', 'Brass Scrap', 'Латунный лом'), ('brass', 'Brass Ingot', 'Латунный слиток'), ('lamp_jelly_spawn_egg', 'Lamplighter Spawn Egg', 'Яйцо призыва светильницы'), ('letters_spawn_egg', 'Letter Fish Spawn Egg', 'Яйцо призыва рыб-букв'),
        ('diver_spawn_egg', 'Nameless Diver Spawn Egg', 'Яйцо призыва водолаза без имени'), ('tailor_fish_spawn_egg', 'Scissorfish Spawn Egg', 'Яйцо призыва рыбы-закройщика'),
        ('photo.by', 'By %s, day %s', 'Автор: %s, день %s'), ('photo.by.short', '%s, day %s', '%s, день %s'), ('photo.on', 'In the picture: %s', 'На снимке: %s'), ('photo.keeps', 'Protects from forgetting: %s', 'Защищает от забывания: %s'),
        ('photo.faded', 'Faded: %s%%', 'Выцветание: %s%%'), ('photo.white', 'Completely faded', 'Полностью выцвел'), ('photo.where.waking', 'Waking world', 'Явь'), ('photo.where.dream', 'Dream', 'Сон'),
        ('photo.where.plane', 'Plane of dreams', 'План снов'), ('photo.where.pier', "Ferrywoman's pier", 'Причал Паромщицы'), ('photo.where.layer0', 'Twilight', 'Сумерки'), ('photo.where.layer1', 'Street', 'Улица'),
        ('photo.where.layer2', "Whales' Graveyard", 'Кладбище китов'), ('album.count', 'Photographs: %s/%s', 'Снимков: %s/%s')]:
    t(f'item.{M}.deep_{_k}', _en, _ru)
for _k, _en, _ru in [('bell', 'Diving Bell', 'Водолазный колокол'), ('bundle', 'Bundle', 'Узел'), ('bundle.of', 'Bundle of %s', 'Узел игрока %s'), ('ferrywoman', 'The Ferrywoman', 'Паромщица'), ('lamp_jelly', 'Lamplighter', 'Светильница'),
                     ('letters', 'Letter Fish', 'Рыбы-буквы'), ('diver', 'Nameless Diver', 'Водолаз без имени'), ('tailor_fish', 'Scissorfish', 'Рыба-закройщик'), ('fallen_whale', 'Fallen Whale', 'Падший кит')]:
    t(f'entity.{M}.deep_{_k}', _en, _ru)
t(f'itemGroup.{M}.deep', 'Dreamrift: Deep Sleep', 'Dreamrift: Глубокий сон')
t(f'key.{M}.deep_way', 'Show the way out (Deep Sleep)', 'Показать дорогу к выходу (Глубокий сон)')

# what memory is made of
for _i, (_en, _ru) in enumerate([('names', 'имена'), ('numbers', 'числа'), ('colours', 'цвета'), ('faces', 'лица'), ('own appearance', 'свой облик'), ('way home', 'дорога домой')]):
    t(f'memory.{M}.deep.{_i}', _en, _ru)

# ---- what the game says: in the chat, and (short) over the hotbar
for _k, _en, _ru in [
        # in the chat
        ('gone', 'Memory ran out. You woke up', 'Память закончилась. Вы проснулись'),
        ('gone.way', 'Memory ran out. You woke up. Your items are kept: the photograph of your bed on the shelf of the bell has worked', 'Память закончилась. Вы проснулись. Вещи сохранены: сработал снимок вашей кровати на полке колокола'),
        ('bundle', 'The items you collected are on the bottom at a depth of %s. Descents left to pick them up: %s', 'Собранные вещи остались на дне, глубина %s. Спусков, чтобы их забрать: %s'),
        ('gift.0', 'Twilight completed. You now see twice as far in water and in the dark. Maximum memory: %s', 'Сумерки пройдены. В воде и в темноте теперь видно вдвое дальше. Максимум памяти: %s'),
        ('gift.1', 'Street completed. Once per sleep you can show the way out (key: %2$s). Maximum memory: %1$s', 'Улица пройдена. Раз за сон можно показать дорогу к выходу (клавиша: %2$s). Максимум памяти: %1$s'),
        ('gift.2', "Whales' Graveyard completed. You now fall slower in dreams. Maximum memory: %s", 'Кладбище китов пройдено. Во снах вы теперь падаете медленнее. Максимум памяти: %s'),
        ('diver.named', 'Name given to the diver: %s. Received: %s', 'Водолаз получил имя: %s. Получено: %s'),
        # over the hotbar
        ('way.used', 'The way out can only be shown once per sleep', 'Дорогу к выходу можно показать раз за сон'), ('way.none', "The way out can't be shown here", 'Здесь нельзя показать дорогу к выходу'),
        ('no_waking', "You can't wake up in water. Get to a bell, dome or house", 'В воде проснуться нельзя. Нужен колокол, купол или дом'),
        ('buoy', 'Buoy placed, depth %s. A descent can start here', 'Буй установлен, глубина %s. Спуск можно начать отсюда'),
        ('find', 'Too heavy to carry. The arm of the bell is required', 'Слишком тяжело. Нужна рука колокола'),
        ('hull', 'Hull limit: %s blocks. The Ferrywoman sells a better one', 'Предел корпуса: %s блоков. Новый корпус есть у Паромщицы'),
        ('hull.dark', "Hull limit: %s blocks. You can't go deeper yet", 'Предел корпуса: %s блоков. Глубже пока нельзя'),
        ('dome.where', 'A dome can only be placed on the bottom of the deep', 'Купол можно поставить только на дне'), ('dome.near', 'Too close to another dome', 'Слишком близко к другому куполу'),
        ('dome.many', 'Domes per player: %s at most', 'Куполов у одного игрока: не больше %s'), ('dome.room', 'Not enough space', 'Недостаточно места'),
        ('dome.floor', 'Solid level ground is required, away from the shaft', 'Нужна твёрдая ровная поверхность вдали от шахты'), ('dome.not_yours', 'This dome belongs to another player', 'Это купол другого игрока'),
        ('dome.crouch', 'Sneak and touch it to fold the dome', 'Присядьте и коснитесь, чтобы сложить купол'), ('dome.empty', 'Remove everything from the dome first', 'Сначала уберите всё из купола'),
        ('passage.where', 'Use it on the wall of a dome', 'Используйте на стене купола'), ('passage.none', 'No other dome ahead within %s blocks', 'Впереди нет другого купола в пределах %s блоков'),
        ('passage.blocked', 'The way is blocked', 'Путь перекрыт'), ('passage.whole', 'This passage is already built', 'Этот переход уже построен'),
        ('diver.blank', 'The tag is blank. Write a name on it first', 'Бирка пустая. Сначала напишите на ней имя'), ('diver.asks', 'A tag with a name is required', 'Нужна бирка с именем'),
        ('whale.sings', 'Memory is restored near the singing whale', 'Рядом с поющим китом память восстанавливается'), ('whale.bare', 'Ribs without grass: %s. Plant deep grass on them', 'Рёбер без травы: %s. Посадите глубинную траву'),
        ('name_gone', 'The name of an item was stolen. Catch letter fish with a net', 'Название предмета украдено. Поймайте рыб-букв сачком'), ('name_back', 'Name returned: %s', 'Название возвращено: %s'),
        ('shell.silent', 'The shell can only be used once a day', 'Раковину можно использовать раз в день')]:
    t(f'message.{M}.deep.{_k}', _en, _ru)
for _k, _en, _ru in [
        ('where', 'The branch leaves the stream at %s, %s, %s', 'Рукав отходит от потока на координатах %s, %s, %s'), ('where.none', 'No branch found', 'Рукав не найден'), ('open', 'Deep Sleep is now open to %s', 'Глубокий сон открыт игроку %s'),
        ('pier', 'Moved %s to the pier', 'Игрок %s перемещён на причал'), ('layer', 'Moved %s to layer %s', 'Игрок %s перемещён в слой %s'), ('memory', 'Memory of %s: %s/%s', 'Память игрока %s: %s/%s')]:
    t(f'command.{M}.deep.{_k}', _en, _ru)
t(f'hud.{M}.deep_bell', '%s / %s: move where you look and back. Hold %s: surface. %s: panel', '%s / %s: движение по взгляду и обратно. Удерживайте %s: подъём. %s: панель')
t(f'hud.{M}.deep_forgot', 'Forgotten: %s', 'Забыто: %s')

# ---- screens
for _k, _en, _ru in [
        ('deep_bell', 'Bell panel', 'Панель колокола'), ('deep_bell.keeps', 'Protected: %s', 'Защищено: %s'), ('deep_bell.nothing', 'Photographs placed here protect memory', 'Снимки на этой полке защищают память'),
        ('deep_bell.from', '%s m', '%s м'), ('deep_bell.none', 'none', 'нет'), ('deep_bell.from.tip', 'Start at the buoy in layer %s', 'Начать спуск у буя в слое %s'), ('deep_bell.none.tip', 'No buoy in layer %s', 'В слое %s нет буя'),
        ('deep_ferry', 'Ferrywoman', 'Паромщица'), ('deep_ferry.parts', 'Bell parts', 'Части колокола'), ('deep_ferry.deals', 'Trades', 'Обмен'), ('deep_ferry.there', 'Installed', 'Установлено'),
        ('deep_ferry.later', 'Locked', 'Недоступно'), ('deep_ferry.cost', '%s: %s/%s', '%s: %s/%s'), ('deep_ferry.after.0', 'Return her umbrella first', 'Сначала верните ей зонт'),
        ('deep_ferry.after.1', 'Give a name to a diver on the Street first', 'Сначала дайте имя водолазу на Улице'), ('deep_ferry.after_hull', 'Hull for 300 m is required', 'Нужен корпус на 300 м'), ('deep_album.take', 'Take', 'Забрать'),
        ('deep_album.empty', 'Empty. Right-click the album with a photograph in the inventory', 'Пусто. Кладите снимки правой кнопкой мыши в инвентаре'), ('deep_tag', 'Name on the tag', 'Имя на бирке')]:
    t(f'screen.{M}.{_k}', _en, _ru)
for _k, _en, _ru, _ten, _tru in [
        ('hull', 'Hull for 300 m', 'Корпус на 300 м', 'Maximum depth: 300 blocks', 'Предельная глубина: 300 блоков'),
        ('hull_2', 'Hull for 450 m', 'Корпус на 450 м', 'Maximum depth: 450 blocks', 'Предельная глубина: 450 блоков'),
        ('lantern', 'Lantern', 'Фонарь', 'Lights 24 blocks in the direction of the right seat. Keeps scissorfish away. The use key turns it on and off', 'Светит на 24 блока, направляется с правого места. Отпугивает рыб-закройщиков. Включается клавишей использования'),
        ('screw', 'Screw', 'Винт', 'The bell can move up to 96 blocks away from the chain', 'Колокол может отходить от цепи на 96 блоков'),
        ('arm', 'Arm', 'Рука', 'Picks up heavy items and the contents of chests within 10 blocks', 'Поднимает тяжёлые вещи и содержимое сундуков на расстоянии до 10 блоков'),
        ('shelf', 'Shelf', 'Полка', 'Holds six photographs instead of three', 'Вмещает шесть снимков вместо трёх')]:
    t(f'part.{M}.deep.{_k}', _en, _ru); t(f'part.{M}.deep.{_k}.tip', _ten, _tru)

# ---- what letter fish say: a word or two, no longer than fourteen letters
for _i, (_en, _ru) in enumerate([('UMBRELLA', 'ЗОНТ'), ('A NAME', 'ИМЯ'), ('SONG', 'ПЕСНЯ'), ('DEEPER', 'ГЛУБЖЕ')]):
    t(f'word.{M}.deep.hint.{_i}', _en, _ru)
for _i, (_en, _ru) in enumerate([('GIVE IT', 'ОТДАЙ'), ('WHOSE', 'ЧЬЁ ЭТО'), ('FORGET', 'ЗАБУДЬ'), ('WHO ARE YOU', 'КТО ТЫ'), ('NO NAME', 'НЕТ ИМЕНИ'), ('MINE', 'МОЁ')]):
    t(f'word.{M}.deep.threat.{_i}', _en, _ru)

# ---- what stands on signs under the water
for _k, _en, _ru in [('street', 'Nameless St.', 'Ул. Безымянная'), ('tram', 'TRAM 13', 'ТРАМВАЙ 13'), ('tram2', 'ring line', 'кольцевой'), ('station', 'STATION', 'ВОКЗАЛ'), ('station2', 'departures', 'отправление'), ('tickets', 'Tickets', 'Билеты'),
                     ('tickets2', 'closed', 'закрыто')]:
    t(f'sign.{M}.deep.{_k}', _en, _ru)
t(f'sign.{M}.deep.number', '\u2116 %s', '\u2116 %s'); t(f'sign.{M}.deep.papers', 'Papers', 'Газеты'); t(f'sign.{M}.deep.papers2', "yesterday's", 'вчерашние')
# the board of the station, and the notices on the pillars: what is read there is something else each time one looks again (client/Shifting.java)
for _i, (_en, _ru, _ten, _tru) in enumerate([('The sea', 'Море', 'left', 'ушёл'), ('Summer house', 'Дача', 'cancelled', 'отменён'), ('Home', 'Дом', 'delayed', 'задержан'), ('School', 'Школа', 'arriving', 'прибывает'),
                                             ('Old yard', 'Старый двор', 'boarding', 'посадка'), ("Grandma's", 'Бабушка', 'in 5 min', 'через 5 мин'), ('The lake', 'Озеро', 'track 2', 'путь 2'), ('The wood', 'Лес', 'not today', 'не сегодня'),
                                             ('Hospital', 'Больница', 'no data', 'нет данных')]):
    t(f'sign.{M}.deep.board.{_i}', _en, _ru); t(f'sign.{M}.deep.leaves.{_i}', _ten, _tru)
for _i, (_en, _ru) in enumerate([('Umbrella lost', 'Пропал зонт'), ('Grey cat found', 'Найден кот'), ('Room to let', 'Сдам комнату'), ('Concert is off', 'Концерта нет'), ('Piano for sale', 'Продам рояль'), ('Quiet, please', 'Не шуметь'), ('Lamp repair', 'Ремонт ламп')]):
    t(f'sign.{M}.deep.notice.{_i}', _en, _ru)

# ---- the ferrywoman: she speaks shortly and to the point
_FERRY = {
    'meet': [("Hello. Sit down, I'll explain.", 'Здравствуй. Садись, объясню.'), ('Everything people forget ends up in this water.', 'В эту воду попадает всё, что люди забыли.'),
             ('You can breathe in it, but it takes your memory: names, then numbers, colours, faces.', 'Дышать в ней можно, но она отнимает память: имена, потом числа, цвета, лица.'),
             ("Here's a camera. What is in the photographs on the shelf of the bell won't be forgotten until they fade.", 'Вот фотоаппарат. То, что на снимках в колоколе, не забудется, пока они не выцветут.'),
             ('The bell goes where you look. Hold jump, and it comes back up by itself.', 'Колокол идёт туда, куда смотришь. Удерживай прыжок, и он сам поднимется.'), ("You don't have to go down. It's up to you.", 'Спускаться не обязательно. Дело твоё.')],
    'ask': [("I've lost my umbrella. Blue, with white spots.", 'Я потеряла зонт. Синий, в белую крапину.'), ('It is in the first layer, somewhere in the grass. It glows a little.', 'Он в первом слое, где-то в траве. Немного светится.'),
            ('Bring it, and I can work on your bell.', 'Принесёшь его, займусь твоим колоколом.')],
    'umbrella': [("That's the one. Thank you.", 'Он самый. Спасибо.'), ("It's not for rain. The river up there drips.", 'Он не от дождя. С реки наверху капает.'), ("You'll see twice as far now, in water and in the dark.", 'Теперь ты видишь вдвое дальше, в воде и в темноте.'),
                 ('Bring brass and pearls. I will reinforce the hull, and you can go below 150.', 'Неси латунь и жемчуг. Усилю корпус, сможешь спуститься ниже ста пятидесяти.')],
    'street': [("There's a street in the second layer. It isn't on any map.", 'Во втором слое есть улица. На картах её нет.'), ('There is air in the houses. You can rest there.', 'В домах есть воздух. Там можно отдохнуть.'),
               ('Divers walk there. They have forgotten their names.', 'Там ходят водолазы. Они забыли свои имена.'), ('Write a name on a tag and give it to one of them.', 'Напиши имя на бирке и отдай одному из них.')],
    'named': [('So one of the divers has a name again. Good.', 'Значит, у одного водолаза снова есть имя. Хорошо.'), ('Once per sleep you can now see the way out.', 'Раз за сон ты теперь сможешь увидеть дорогу к выходу.'),
              ('One more hull, and the bell will go to 450.', 'Ещё один корпус, и колокол пойдёт до четырёхсот пятидесяти.')],
    'whales': [('Whales lie in the third layer. Most of them are bones by now.', 'В третьем слое лежат киты. От большинства остались кости.'), ('One is still alive.', 'Один ещё жив.'),
               ('Plant deep grass on its ribs. There are five of them.', 'Посади ему на рёбра глубинную траву. Рёбер пять.'), ('The fish with scissors are afraid of light. Take a lantern.', 'Рыбы с ножницами боятся света. Возьми фонарь.')],
    'sung': [("It hadn't sung for forty years.", 'Он не пел сорок лет.'), ('You will fall slower in dreams now.', 'Во снах ты теперь падаешь медленнее.'), ('Keep the shell. It works once a day.', 'Береги раковину. Она действует раз в день.')],
    'hull': [("I won't let you go deeper. The hull for 600 isn't ready.", 'Глубже не пущу. Корпус на шестьсот ещё не готов.'), ("The chain goes on down. I didn't hang it.", 'Цепь идёт дальше вниз. Вешала её не я.'),
             ("I'll tell you when the hull is ready.", 'Будет готов корпус, скажу.')],
    'idle0': [('Fourteen, fifteen... a knot.', 'Четырнадцать, пятнадцать... узел.'), ("Somebody's name got caught again.", 'Опять чьё-то имя застряло.')],
    'idle1': [('There used to be a boat here.', 'Раньше тут была лодка.'), ('Everybody forgot about it.', 'Про неё все забыли.'), ("Now it's down there.", 'Теперь она внизу.')],
    'idle2': [('The river is bright tonight.', 'Река сегодня яркая.'), ('A lot of people are asleep.', 'Много народу спит.')],
    'idle3': [('Two hundred and six. Two hundred and seven.', 'Двести шесть. Двести семь.'), ('What was I counting?', 'Что я считала?')],
    'idle4': [('Mm-hm-hm, hm...', 'М-м-м, м-м...'), ("I remember the tune. I've forgotten the words.", 'Мотив помню. Слова забыла.'), ('They must be down there.', 'Наверное, они внизу.')],
    'cross': [("Don't interrupt. From the beginning.", 'Не перебивай. Сначала.'), ('Now I have lost count. Again.', 'Ну вот, сбилась. Ещё раз.'), ('Let me finish.', 'Дай договорить.')]}
for _k, _lines in _FERRY.items():
    for _i, (_en, _ru) in enumerate(_lines):
        t(f'ferry.{M}.deep.{_k}.{_i}', _en, _ru)

# ---- sixteen letters that were never sent
for _i, (_en, _ru) in enumerate([
        ("Mum,\nI have arrived. The room is fine, the sea is close. I'll write more tomorrow.", 'Мама,\nя доехал. Комната хорошая, море рядом. Завтра напишу подробнее.'),
        ("I left the light on. If you're late, you will see it from the bridge.", 'Я оставила свет. Если будешь поздно, увидишь его с моста.'),
        ("Dear neighbour,\nyour cat has been living with us for a week. We don't mind. Just so you know.", 'Дорогой сосед,\nваш кот уже неделю живёт у нас. Мы не против. Просто чтобы вы знали.'),
        ("To the new tenants:\nthe third stair creaks. The key to the shed is under the brick. The apples are sour but good for jam.", 'Новым жильцам:\nтретья ступенька скрипит. Ключ от сарая под кирпичом. Яблоки кислые, но на варенье годятся.'),
        ('I wanted to tell you on the platform. Then the train came, and I only said: button up your coat.', 'Я хотел сказать тебе на перроне. Но подошёл поезд, и я сказал только: застегни пальто.'),
        ('Grandfather,\nthe clock runs again. I wound it the way you showed me, seven turns. It is three minutes slow.', 'Дедушка,\nчасы пошли. Я завёл их, как ты показывал, на семь оборотов. Отстают на три минуты.'),
        ("I don't remember what we talked about that evening. I remember that we laughed.", 'Не помню, о чём мы говорили в тот вечер. Помню, что смеялись.'),
        ('Lost: a mitten, red, left. If you find it, keep it. I have lost the right one as well.', 'Потеряна варежка, красная, левая. Если нашли, оставьте себе. Правую я тоже потерял.'),
        ("See you on Sunday. I've bought cherries.", 'Увидимся в воскресенье. Я купила вишни.'),
        ("Don't wake me before nine. I was on the night shift.", 'Не будите меня до девяти. Я с ночной смены.'),
        ('You asked what I would take with me if the house was on fire. The photographs.', 'Ты спрашивал, что я вынесу, если дом загорится. Снимки.'),
        ("It's my first letter. I can write my name, boat, and yes.\n\nYes.", 'Это моё первое письмо. Я умею писать своё имя, лодка и да.\n\nДа.'),
        ('I went by our street today. The house has been pulled down. The yard is still there.', 'Проходил сегодня по нашей улице. Дом снесли. Двор остался.'),
        ('The pigeon came to the window again. I put out some crumbs for it.', 'Голубь опять прилетал к окну. Насыпала ему крошек.'),
        ("I've forgotten what we quarrelled about. If you remember, don't tell me.", 'Я забыл, из-за чего мы поссорились. Если помнишь, не говори.'),
        ('By the time you read this I will be asleep. Dinner is on the stove. Turn off the lamp.', 'Когда прочтёшь, я уже буду спать. Ужин на плите. Лампу выключи.')]):
    t(f'letter.{M}.deep.{_i}', _en, _ru)

# ---- what the captions say one hears
for _k, _en, _ru in [
        ('deep.rise', 'Chain winds up', 'Цепь выбирает слабину'), ('deep.gift', 'Something is remembered for good', 'Что-то вспомнилось насовсем'), ('deep.pick', 'Lost thing picked up', 'Подобрана потерянная вещь'),
        ('deep.grass', 'Deep grass rustles', 'Глубинная трава шуршит'), ('deep.clam_open', 'Clam opens', 'Раковина открывается'), ('deep.clam_shut', 'Clam snaps shut', 'Раковина захлопывается'),
        ('deep.pearl', 'Pearl remembers', 'Жемчужина вспоминает'), ('deep.film', 'Film of water closes', 'Смыкается плёнка воды'), ('deep.buoy', 'Buoy rings', 'Звенит буй'),
        ('deep.tray', 'Photograph slides into the tray', 'Снимок ложится в кювету'), ('deep.develop', 'Photograph develops', 'Снимок проявляется'), ('deep.shutter', 'Shutter clicks', 'Щёлкает затвор'),
        ('deep.shell', 'Whale shell sings', 'Поёт раковина кита'), ('deep.umbrella', 'Umbrella opens', 'Раскрывается зонт'), ('deep.toy', 'Tin toy plays', 'Играет жестяная игрушка'),
        ('deep.dome_up', 'Dome fills with air', 'Купол наполняется воздухом'), ('deep.dome_down', 'Dome folds up', 'Купол складывается'), ('deep.passage', 'Passage rings into place', 'Кольца перехода встают на место'),
        ('deep.chain_run', 'Chain runs', 'Бежит цепь'), ('deep.chain_far', 'Chain moves far away', 'Где-то далеко шевелится цепь'), ('deep.needles', 'Knitting needles click', 'Постукивают спицы'),
        ('deep.memory_fade', 'Something slips the mind', 'Что-то забывается'), ('deep.memory_back', 'Something comes back to mind', 'Что-то вспоминается'), ('deep.memory_gone', 'Everything is forgotten', 'Забылось всё'),
        ('deep.stream_fall', 'Stream carries down', 'Поток уносит вниз'), ('deep.way', 'The way is remembered', 'Вспоминается дорога'), ('deep.hull_groan', 'Hull groans', 'Стонет корпус'),
        ('deep.net_swing', 'Net swishes', 'Взмах сачка'), ('deep.breath', 'You breathe water', 'Ты дышишь водой'), ('deep.veil', 'Haze closes', 'Смыкается дымка'), ('deep.flaps', 'Board turns its leaves over', 'Табло перебирает строчки'),
        ('deep.bundle', 'Bundle calls its owner', 'Узел зовёт хозяина'), ('deep.tick', 'Clock ticks', 'Идут часы'), ('deep.net_catch', 'Net catches a word', 'В сачке слово'),
        ('entity.deep_bell.clang', 'Diving bell clangs', 'Гудит водолазный колокол'), ('entity.deep_bell.creak', 'Diving bell creaks', 'Скрипит водолазный колокол'), ('entity.deep_bell.move', 'Diving bell moves', 'Идёт водолазный колокол'),
        ('entity.deep_bell.lever', 'Lever clicks over', 'Щёлкает рычаг'), ('entity.deep_bell.lamp', 'Lantern of the bell switches', 'Щёлкает фонарь колокола'), ('entity.deep_bell.arm', 'Arm of the bell reaches', 'Тянется рука колокола'),
        ('entity.deep_ferrywoman.hum', 'Ferrywoman hums', 'Паромщица напевает'), ('entity.deep_ferrywoman.talk', 'Ferrywoman talks', 'Паромщица рассказывает'),
        ('entity.deep_ferrywoman.cross', 'Ferrywoman tuts', 'Паромщица цокает языком'), ('entity.deep_ferrywoman.work', 'Ferrywoman hammers at the bell', 'Паромщица чинит колокол'),
        ('entity.deep_lamp_jelly.ambient', 'Lamplighter glows', 'Мерцает светильница'), ('entity.deep_lamp_jelly.sting', 'Lamplighter stings', 'Жалит светильница'),
        ('entity.deep_letters.rustle', 'Letter fish rustle', 'Шелестят рыбы-буквы'), ('entity.deep_letters.bite', 'Letter fish take a line', 'Рыбы-буквы откусывают строчку'),
        ('entity.deep_letters.word', 'Letter fish form a word', 'Рыбы-буквы складываются в слово'), ('entity.deep_letters.caught', 'Letter fish are caught', 'Рыбы-буквы пойманы'),
        ('entity.deep_diver.breath', 'Diver breathes', 'Дышит водолаз'), ('entity.deep_diver.step', 'Diver treads', 'Ступает водолаз'), ('entity.deep_diver.named', 'Diver remembers a name', 'Водолаз вспоминает имя'),
        ('entity.deep_diver.hurt', "Diver's helmet rings", 'Гудит шлем водолаза'),
        ('entity.deep_tailor_fish.snip', 'Scissorfish snips', 'Щёлкает ножницами рыба-закройщик'), ('entity.deep_tailor_fish.swim', 'Scissorfish darts', 'Мечется рыба-закройщик'),
        ('entity.deep_tailor_fish.hurt', 'Scissorfish hurts', 'Рыба-закройщик ранена'),
        ('entity.deep_whale.sigh', 'Fallen whale sighs', 'Вздыхает Падший кит'), ('entity.deep_whale.song', 'Fallen whale sings', 'Поёт Падший кит'), ('entity.deep_whale.plant', 'Grass takes root on a rib', 'Трава приживается на ребре'),
        ('block.deep_ship_bell.ring', "Ship's bell rings", 'Звонит корабельный колокол'), ('block.deep_tall_clock.chime', 'Tall clock strikes', 'Бьют напольные часы'),
        ('block.deep_piano.note', 'Piano plays', 'Играет рояль'), ('block.deep_piano.strings', 'Strings answer a hand', 'Струны отзываются на руку')]:
    t(f'subtitles.{M}.{_k}', _en, _ru)

# ---- what the dream book itself says of the log
t(f'screen.{M}.book.apart', 'Optional', 'Дополнительно')
t(f'screen.{M}.book.deep_holes', 'Some words are missing: this entry was made when memory was low. Repeat the discovery with at least 80%% of memory to restore the page.', 'Часть слов отсутствует: запись сделана при низкой памяти. Чтобы восстановить страницу, повторите открытие, когда памяти не меньше 80%%.')

# ---- in the mods that show recipes
for _k, _en, _ru in [
        ('deep_ferry', 'Ferrywoman', 'Паромщица'), ('deep_ferry.note', 'Location: her pier in the Deep Sleep', 'Где найти: её причал в Глубоком сне'),
        ('deep_bell', 'Diving bell parts', 'Части водолазного колокола'),
        ('deep_photo_table.fresh', 'Put a faded photograph into the tray and add a pearl to restore it', 'Положите выцветший снимок в кювету и добавьте жемчужину, чтобы восстановить его'),
        ('deep_photo_table.second', 'Put a photograph into the tray and add paper to make a copy', 'Положите снимок в кювету и добавьте бумагу, чтобы сделать копию')]:
    t(f'viewer.{M}.{_k}', _en, _ru)
