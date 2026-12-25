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

t(f'sonnik.{M}.deep_memory.note', 'Your bundle lies on the bottom, at %s. Descents it will still wait: %s', 'Твой узел лежит на дне, на глубине %s. Спусков он ещё подождёт: %s')
# ---- what the game says: over the hotbar, when somebody has just tried what cannot be done, and one phrase of it; what to do about it is found out, or read in the book. Into the chat it says nothing at all
for _k, _en, _ru in [
        ('way.used', 'The way has been shown already', 'Дорога уже показана'), ('way.none', "The way can't be shown here", 'Здесь нельзя показать дорогу'), ('no_waking', "You can't wake up in water", 'В воде проснуться нельзя'),
        ('find', 'Too heavy to carry', 'Слишком тяжело'), ('hull', 'Hull limit: %s', 'Предел корпуса: %s'), ('dome.where', "A dome can't stand here", 'Купол здесь не встанет'),
        ('dome.near', 'Too close to another dome', 'Слишком близко к другому куполу'), ('dome.many', 'Too many domes', 'Слишком много куполов'), ('dome.room', 'Not enough space', 'Недостаточно места'),
        ('dome.not_yours', 'This dome belongs to another player', 'Это купол другого игрока'), ('dome.empty', 'The dome is not empty', 'Купол не пуст'),
        ('passage.where', "A passage can't start here", 'Отсюда переход не построить'), ('passage.none', 'No other dome ahead', 'Впереди нет другого купола'),
        ('passage.blocked', 'The way is blocked', 'Путь перекрыт'), ('passage.whole', 'This passage is already built', 'Этот переход уже построен'),
        ('diver.blank', 'The tag is blank', 'Бирка пустая'), ('shell.silent', 'The shell is silent', 'Раковина молчит')]:
    t(f'message.{M}.deep.{_k}', _en, _ru)
for _k, _en, _ru in [
        ('on', 'Deep Sleep is now enabled', 'Глубокий сон включён'), ('off', 'Deep Sleep is now disabled', 'Глубокий сон отключён'),
        ('where', 'The branch leaves the stream at %s, %s, %s', 'Рукав отходит от потока на координатах %s, %s, %s'), ('where.none', 'No branch found', 'Рукав не найден'), ('open', 'Deep Sleep is now open to %s', 'Глубокий сон открыт игроку %s'),
        ('pier', 'Moved %s to the pier', 'Игрок %s перемещён на причал'), ('layer', 'Moved %s to layer %s', 'Игрок %s перемещён в слой %s'), ('memory', 'Memory of %s: %s/%s', 'Память игрока %s: %s/%s')]:
    t(f'command.{M}.deep.{_k}', _en, _ru)

# ---- screens
for _k, _en, _ru in [
        ('deep_bell', 'Bell panel', 'Панель колокола'), ('deep_bell.keeps', 'Protected: %s', 'Защищено: %s'),
        ('deep_bell.none', '-', '-'), ('deep_bell.from.tip', 'Start at the buoy in layer %s, depth %s', 'Начать спуск у буя в слое %s, глубина %s'), ('deep_bell.none.tip', 'No buoy in layer %s', 'В слое %s нет буя'),
        ('deep_ferry', 'Ferrywoman', 'Паромщица'), ('deep_ferry.parts', 'Bell parts', 'Части колокола'), ('deep_ferry.deals', 'Trades', 'Обмен'), ('deep_ferry.there', 'Installed', 'Установлено'),
        ('deep_ferry.later', 'Locked', 'Недоступно'), ('deep_ferry.cost', '%s: %s/%s', '%s: %s/%s'), ('deep_album.take', 'Take', 'Забрать'),
        ('deep_album.empty', 'Empty', 'Пусто'), ('deep_tag', 'Name on the tag', 'Имя на бирке')]:
    t(f'screen.{M}.{_k}', _en, _ru)
for _k, _en, _ru, _ten, _tru in [
        ('hull', 'Hull for 300 m', 'Корпус на 300 м', 'Maximum depth: 300 blocks', 'Предельная глубина: 300 блоков'),
        ('hull_2', 'Hull for 600 m', 'Корпус на 600 м', 'Maximum depth: 600 blocks', 'Предельная глубина: 600 блоков'),
        ('lantern', 'Lantern', 'Фонарь', 'Range: 24 blocks', 'Дальность: 24 блока'),
        ('screw', 'Screw', 'Винт', 'Up to 96 blocks from the chain', 'До 96 блоков от цепи'),
        ('arm', 'Arm', 'Рука', 'Reach: 10 blocks', 'Достаёт на 10 блоков'),
        ('shelf', 'Shelf', 'Полка', 'Photographs: 6', 'Снимков: 6')]:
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

# ---- the ferrywoman: few words, and of what is on her mind. How a bell is steered and what a gift does she does not explain: that is in the book
_FERRY = {
    'meet': [('Hello. Sit down.', 'Здравствуй. Садись.'), ('Everything people forget ends up in this water.', 'В эту воду попадает всё, что люди забыли.'),
             ("Here, take this. Photograph what you'd be sorry to forget.", 'Вот, возьми. Снимай то, что жалко забыть.')],
    'ask': [("I've lost my umbrella. Blue, with a brass handle.", 'Я потеряла зонт. Синий, с латунной ручкой.'), ("It's down there somewhere, in the grass.", 'Он где-то внизу, в траве.')],
    'umbrella': [("That's the one. Thank you.", 'Он самый. Спасибо.'), ("It's not for rain. The river up there drips.", 'Он не от дождя. С реки наверху капает.')],
    'street': [("Further down there's a street. It isn't on any map.", 'Ниже есть улица. На картах её нет.'), ('Divers walk there. They have forgotten their names.', 'Там ходят водолазы. Они забыли свои имена.')],
    'named': [('So one of them has a name again. Good.', 'Значит, у одного снова есть имя. Хорошо.')],
    'whales': [('Under the street there are whales. Most of them are bones by now.', 'Под улицей лежат киты. От большинства остались кости.'), ('One is still alive.', 'Один ещё жив.')],
    'sung': [("It hadn't sung for forty years.", 'Он не пел сорок лет.')],
    'anchors': [("Under the whales there's a forest. Chains instead of trees.", 'Под китами лес. Вместо деревьев цепи.'), ("Each one holds somebody's dream, so that it won't float away.", 'Каждая держит чей-то сон, чтобы не уплыл.'),
                ('Mine broke loose. A crab carried its anchor off.', 'Мой сорвался. Якорь утащил краб.')],
    'slept': [('I slept last night. Not for long, but I slept.', 'Я сегодня спала. Недолго, но спала.'), ('I dreamt of the boat. There were two in it, under an umbrella.', 'Снилась лодка. В ней двое под зонтом.')],
    'silence': [("Below the forest it's quiet. You will hear nothing but your heart.", 'Ниже леса тихо. Услышишь только своё сердце.'), ('Answer the telephone there. I never get round to it.', 'Подойди там к телефону. Мне всё некогда.')],
    'called': [('Well, who was it?', 'Ну, кто звонил?'), ("He breathed? Then he's still asleep.", 'Дышал? Значит, ещё спит.')],
    'hull': [("I won't let you go deeper. There is no water there.", 'Глубже не пущу. Там нет воды.'), ("The chain goes on down. I didn't hang it.", 'Цепь идёт дальше вниз. Вешала её не я.')],
    'doze': [('Hm? No, I am not asleep.', 'М? Нет, я не сплю.')],
    'idle0': [('Fourteen, fifteen... a knot.', 'Четырнадцать, пятнадцать... узел.'), ("Somebody's name got caught again.", 'Опять чьё-то имя застряло.')],
    'idle1': [('There used to be a boat here.', 'Раньше тут была лодка.'), ("Now it's down there.", 'Теперь она внизу.')],
    'idle2': [('The river is bright tonight. A lot of people are asleep.', 'Река сегодня яркая. Много народу спит.')],
    'idle3': [('Two hundred and six. Two hundred and seven.', 'Двести шесть. Двести семь.'), ('What was I counting?', 'Что я считала?')],
    'idle4': [("I remember the tune. I've forgotten the words.", 'Мотив помню. Слова забыла.')],
    'cross': [("Don't interrupt.", 'Не перебивай.'), ('Now I have lost the thread.', 'Ну вот, сбилась.')]}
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

# ---- the captions, worded as the game words its own: who or what, and what it does
for _k, _en, _ru in [
        ('deep.rise', 'Chain tightens', 'Цепь натягивается'), ('deep.gift', 'Gift received', 'Получен дар'), ('deep.pick', 'Lost item picked up', 'Потерянная вещь подобрана'), ('deep.grass', 'Deep grass rustles', 'Глубинная трава шуршит'),
        ('deep.clam_open', 'Memory clam opens', 'Моллюск памяти открывается'), ('deep.clam_shut', 'Memory clam shuts', 'Моллюск памяти захлопывается'), ('deep.pearl', 'Pearl rings', 'Жемчужина звенит'),
        ('deep.film', 'Water film closes', 'Водяная плёнка смыкается'), ('deep.buoy', 'Buoy rings', 'Буй звенит'), ('deep.tray', 'Photograph laid down', 'Снимок положен'), ('deep.develop', 'Photograph develops', 'Снимок проявляется'),
        ('deep.shutter', 'Camera clicks', 'Фотоаппарат щёлкает'), ('deep.shell', 'Whale shell plays', 'Китовая раковина трубит'), ('deep.umbrella', 'Umbrella opens', 'Зонт раскрывается'), ('deep.toy', 'Tin fish plays', 'Жестяная рыбка играет'),
        ('deep.dome_up', 'Dome fills with air', 'Купол наполняется воздухом'), ('deep.dome_down', 'Dome folds', 'Купол складывается'), ('deep.passage', 'Passage unfolds', 'Переход раскладывается'),
        ('deep.chain_run', 'Chain rattles', 'Цепь гремит'), ('deep.chain_far', 'Chain rattles far away', 'Цепь гремит вдалеке'), ('deep.needles', 'Knitting needles click', 'Спицы стучат'),
        ('deep.memory_fade', 'Memory fades', 'Память слабеет'), ('deep.memory_back', 'Memory returns', 'Память возвращается'), ('deep.memory_gone', 'Memory runs out', 'Память заканчивается'), ('deep.stream_fall', 'Stream falls', 'Поток падает'),
        ('deep.way', 'Way out shown', 'Дорога к выходу показана'), ('deep.hull_groan', 'Hull creaks', 'Корпус скрипит'), ('deep.net_swing', 'Net sweeps', 'Взмах сачка'), ('deep.net_catch', 'Net catches', 'Сачок ловит'),
        ('deep.breath', 'Breathing under water', 'Дыхание под водой'), ('deep.veil', 'Fog thickens', 'Туман сгущается'), ('deep.flaps', 'Departure board flips', 'Табло перелистывается'), ('deep.bundle', 'Bundle whistles', 'Узел свистит'),
        ('deep.tick', 'Clock ticks', 'Часы тикают'),
        ('entity.deep_bell.clang', 'Diving bell clangs', 'Водолазный колокол гудит'), ('entity.deep_bell.creak', 'Diving bell creaks', 'Водолазный колокол скрипит'), ('entity.deep_bell.move', 'Diving bell moves', 'Водолазный колокол движется'),
        ('entity.deep_bell.lever', 'Lever clicks', 'Рычаг щёлкает'), ('entity.deep_bell.lamp', 'Lantern clicks', 'Фонарь щёлкает'), ('entity.deep_bell.arm', 'Arm of the bell moves', 'Рука колокола движется'),
        ('entity.deep_ferrywoman.hum', 'Ferrywoman hums', 'Паромщица напевает'), ('entity.deep_ferrywoman.talk', 'Ferrywoman speaks', 'Паромщица говорит'), ('entity.deep_ferrywoman.cross', 'Ferrywoman tuts', 'Паромщица цокает языком'),
        ('entity.deep_ferrywoman.work', 'Ferrywoman hammers', 'Паромщица стучит молотком'), ('entity.deep_lamp_jelly.ambient', 'Lamplighter chimes', 'Светильница звенит'), ('entity.deep_lamp_jelly.sting', 'Lamplighter stings', 'Светильница жалит'),
        ('entity.deep_letters.rustle', 'Letter fish rustle', 'Рыбы-буквы шелестят'), ('entity.deep_letters.bite', 'Letter fish bite', 'Рыбы-буквы кусают'), ('entity.deep_letters.word', 'Letter fish form a word', 'Рыбы-буквы складываются в слово'),
        ('entity.deep_letters.caught', 'Letter fish caught', 'Рыбы-буквы пойманы'), ('entity.deep_diver.breath', 'Diver breathes', 'Водолаз дышит'), ('entity.deep_diver.step', 'Diver walks', 'Водолаз шагает'),
        ('entity.deep_diver.named', 'Diver receives a name', 'Водолаз получает имя'), ('entity.deep_diver.hurt', "Diver's helmet clangs", 'Шлем водолаза гудит'), ('entity.deep_tailor_fish.snip', 'Scissorfish snips', 'Рыба-закройщик щёлкает'),
        ('entity.deep_tailor_fish.swim', 'Scissorfish swims', 'Рыба-закройщик плывёт'), ('entity.deep_tailor_fish.hurt', 'Scissorfish hurts', 'Рыба-закройщик ранена'), ('entity.deep_whale.sigh', 'Fallen Whale sighs', 'Падший кит вздыхает'),
        ('entity.deep_whale.song', 'Fallen Whale sings', 'Падший кит поёт'), ('entity.deep_whale.plant', 'Grass planted', 'Трава посажена'), ('block.deep_ship_bell.ring', "Ship's Bell rings", 'Корабельный колокол звонит'),
        ('block.deep_tall_clock.chime', 'Tall Clock strikes', 'Напольные часы бьют'), ('block.deep_piano.note', 'Grand Piano plays', 'Рояль играет'), ('block.deep_piano.strings', 'Piano strings ring', 'Струны рояля звенят')]:
    t(f'subtitles.{M}.{_k}', _en, _ru)

# ---- what the dream book itself says of the log
t(f'screen.{M}.book.deep_holes', 'Some words are missing: this entry was made when memory was low. Repeat the discovery with at least 80%% of memory to restore the page.', 'Часть слов отсутствует: запись сделана при низкой памяти. Чтобы восстановить страницу, повторите открытие, когда памяти не меньше 80%%.')

# ---- in the mods that show recipes
for _k, _en, _ru in [
        ('deep_ferry', 'Ferrywoman', 'Паромщица'), ('deep_ferry.note', 'On the pier in the Deep Sleep', 'На причале в Глубоком сне'),
        ('deep_bell', 'Diving bell parts', 'Части колокола'),
        ('deep_photo_table.fresh', 'Put a faded photograph into the tray and add a pearl to restore it', 'Положите выцветший снимок в кювету и добавьте жемчужину, чтобы восстановить его'),
        ('deep_photo_table.second', 'Put a photograph into the tray and add paper to make a copy', 'Положите снимок в кювету и добавьте бумагу, чтобы сделать копию')]:
    t(f'viewer.{M}.{_k}', _en, _ru)

exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'deep2_lang.py'), encoding='utf-8').read())                       # the second stage
