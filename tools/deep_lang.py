# The words of the deep in both languages. Run by gen_data.py after the other language files; t(key, en, ru) as there.
for _k, _en, _ru in [
        ('silt', 'Deep Silt', 'Глубинный ил'), ('pale_silt', 'Pale Silt', 'Светлый ил'), ('sod', 'Deep Sod', 'Глубинный дёрн'), ('shellstone', 'Shellstone', 'Ракушечник'), ('grass', 'Deep Grass', 'Глубинная трава'),
        ('ribbon', 'Ribbonweed', 'Лентовик'), ('clam', 'Memory Clam', 'Моллюск памяти'), ('lost', 'Something Lost', 'Потерянная вещь'), ('surface', 'Skin of the Water', 'Кожа воды'), ('film', 'Film', 'Плёнка'),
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
        ('photo.by', 'Taken by %s, day %s', 'Снято: %s, день %s'), ('photo.by.short', '%s, day %s', '%s, день %s'), ('photo.on', 'In the picture: %s', 'На снимке: %s'), ('photo.keeps', 'Keeps: %s', 'Хранит: %s'), ('photo.faded', '%s%% faded', 'Выцвел на %s%%'),
        ('photo.white', 'Faded to white', 'Выцвел добела'), ('photo.where.waking', 'In the waking world', 'Наяву'), ('photo.where.dream', 'In a dream', 'Во сне'), ('photo.where.plane', 'On the plane of dreams', 'На плане снов'),
        ('photo.where.pier', "On the ferrywoman's pier", 'На причале Паромщицы'), ('photo.where.layer0', 'In the Twilight', 'В Сумерках'), ('photo.where.layer1', 'On the Street that is on no map', 'На улице, которой нет на карте'),
        ('photo.where.layer2', "In the Whales' Graveyard", 'На Кладбище китов'), ('album.count', '%s of %s photographs', 'Снимков: %s из %s')]:
    t(f'item.{M}.deep_{_k}', _en, _ru)
for _k, _en, _ru in [('bell', 'Diving Bell', 'Водолазный колокол'), ('bundle', 'Bundle', 'Узел'), ('bundle.of', '%s was here', 'Здесь был %s'), ('ferrywoman', 'The Ferrywoman', 'Паромщица'), ('lamp_jelly', 'Lamplighter', 'Светильница'),
                     ('letters', 'Letter Fish', 'Рыбы-буквы'), ('diver', 'Nameless Diver', 'Водолаз без имени'), ('tailor_fish', 'Scissorfish', 'Рыба-закройщик'), ('fallen_whale', 'Fallen Whale', 'Падший кит')]:
    t(f'entity.{M}.deep_{_k}', _en, _ru)
t(f'itemGroup.{M}.deep', 'Dreamrift: Deep Sleep', 'Dreamrift: Глубокий сон')
t(f'key.{M}.deep_way', 'Recall the way out (Deep Sleep)', 'Вспомнить дорогу (Глубокий сон)')

# what memory is made of
for _i, (_en, _ru) in enumerate([('names', 'имена'), ('numbers', 'числа'), ('colours', 'цвета'), ('faces', 'лица'), ('yourself', 'ты сам'), ('the way home', 'дорогу домой')]):
    t(f'memory.{M}.deep.{_i}', _en, _ru)

# ---- what is said
for _k, _en, _ru in [
        ('gone', 'The water took the last of it. Up became down, and the dream was over. What you had gathered lies in a bundle on the bottom where you let go of it. It will lie there for three nights.',
         'Вода взяла последнее. Верх стал низом, и сон кончился. Собранное лежит узлом на дне, там, где его унесло. Пролежит три ночи.'),
        ('gone.way', 'The water took the last of it. But your own bed was in a photograph, and you remembered the way. Everything is with you.',
         'Вода взяла последнее. Но на снимке была твоя кровать, и дорога вспомнилась. Всё собранное при тебе.'),
        ('way.used', 'The way comes to mind once in a dream, and it already has', 'Дорога вспоминается раз за сон, и в этом сне уже вспомнилась'), ('way.none', 'There is no way out to recall here', 'Отсюда дорогу не вспомнить'),
        ('no_waking', 'Out in the water you do not remember how one wakes. Reach air: the bell, a dome, a house', 'В воде не вспомнить, как просыпаются. Доберись до воздуха: колокол, купол, дом'),
        ('gift.0', 'The gift of the Twilight: in water and in the dark you see twice as far. And ten hundredths more memory.', 'Дар Сумерек: в воде и в темноте ты видишь вдвое дальше. И памяти стало на десятую больше.'),
        ('gift.1', 'The gift of the Street: once in a dream you can recall the way out. And ten hundredths more memory.', 'Дар Улицы: раз за сон ты можешь вспомнить дорогу к выходу. И памяти стало на десятую больше.'),
        ('gift.2', "The gift of the whales: in dreams you fall slower. And ten hundredths more memory.", 'Дар китов: во снах ты падаешь медленнее. И памяти стало на десятую больше.'),
        ('buoy', 'The buoy stands at %s blocks. The next descent can begin here', 'Буй стоит на глубине %s. Следующий спуск можно начать отсюда'),
        ('find', 'Too heavy for hands. The arm of the bell would lift it', 'Рукам не поднять. Поднимет рука колокола'),
        ('hull', 'The hull groans: %s blocks is all it bears', 'Корпус стонет: больше %s ему не вынести'),
        ('hull.dark', 'Below is the dark. The chain goes on into it, and the hull will not', 'Ниже темнота. Цепь уходит туда, а корпус не пускает'),
        ('dome.where', 'A dome opens only on the bottom of the deep', 'Купол раскрывается только на дне глубины'), ('dome.near', 'Another dome stands too near', 'Слишком близко другой купол'),
        ('dome.many', 'Three domes are all you can keep in mind', 'Больше трёх куполов в памяти не удержать'), ('dome.room', 'There is no room for it to open', 'Здесь ему не раскрыться'),
        ('dome.floor', 'It needs firm, level bottom, and not at the very edge of the shaft', 'Ему нужно твёрдое ровное дно, и не у самого края провала'), ('dome.not_yours', 'This dome is not yours', 'Это не твой купол'),
        ('dome.crouch', 'Crouch and touch it to fold the dome up', 'Присядь и коснись, чтобы сложить купол'), ('dome.empty', 'First take out what stands in it', 'Сначала вынеси то, что в нём стоит'),
        ('passage.where', 'Set it against the glass of a dome', 'Приставь его к стеклу купола'), ('passage.none', 'There is no other dome in front of it near enough', 'Впереди нет другого купола достаточно близко'),
        ('passage.blocked', 'Something stands in its way', 'Ему что-то мешает'), ('passage.whole', 'The passage there is whole', 'Переход там цел'), ('diver.blank', 'There is nothing on this tag. Scratch a name into it first', 'На бирке пусто. Сначала нацарапай имя'),
        ('diver.asks', 'He shows you his empty tag', 'Он показывает тебе пустую бирку'), ('diver.named', '%s nods, slowly, as one nods under water. And gives you what he does not need any more.', '%s кивает, медленно, как кивают под водой. И отдаёт то, что ему больше не нужно.'),
        ('whale.sings', 'It sings. Everything comes back', 'Он поёт. Всё возвращается'), ('whale.bare', 'It sighs. Ribs still bare: %s. Deep grass would take on them', 'Он вздыхает. Голых рёбер: %s. На них прижилась бы глубинная трава'),
        ('name_back', 'The name is back: %s', 'Имя вернулось: %s'), ('shell.silent', 'It has sung today already', 'Сегодня она уже пела')]:
    t(f'message.{M}.deep.{_k}', _en, _ru)
t(f'command.{M}.deep.where', 'The arm of the stream that goes down leaves it at %s %s %s', 'Рукав, что уходит вниз, отходит от потока у %s %s %s')
t(f'hud.{M}.deep_bell', '%s and %s: where you look and back. Hold %s: up. %s: the board', '%s и %s: куда смотришь и обратно. Держи %s: наверх. %s: доска')

# ---- screens
for _k, _en, _ru in [
        ('deep_bell', 'The board of the bell', 'Доска колокола'), ('deep_bell.keeps', 'Will not be forgotten: %s', 'Не забудется: %s'), ('deep_bell.nothing', 'Set photographs here: what is on them the water will not take', 'Поставь сюда снимки: что на них, того вода не возьмёт'),
        ('deep_bell.from', '%s m', '%s м'), ('deep_bell.none', 'none', 'нет'), ('deep_bell.from.tip', 'Begin from the buoy of layer %s', 'Начать от буя %s-го слоя'), ('deep_bell.none.tip', 'There is no buoy in layer %s yet', 'В %s-м слое ещё нет буя'),
        ('deep_ferry', "The ferrywoman's bench", 'Скамья Паромщицы'), ('deep_ferry.parts', 'To rivet on', 'Приклепать'), ('deep_ferry.deals', 'To trade', 'Обменять'), ('deep_ferry.there', 'on the bell', 'на колоколе'),
        ('deep_ferry.later', 'not yet', 'ещё рано'), ('deep_ferry.cost', '%s: %s of %s', '%s: %s из %s'), ('deep_ferry.after.0', 'First bring her the umbrella she lost in the Twilight', 'Сначала верни ей зонт, потерянный в Сумерках'),
        ('deep_ferry.after.1', 'First give a name back to a diver on the Street', 'Сначала верни имя водолазу на Улице'), ('deep_ferry.after_hull', 'First the hull', 'Сначала корпус'), ('deep_album.take', 'Take out', 'Вынуть'),
        ('deep_album.empty', 'Nothing here yet. Lay photographs in with the right button, as into a bundle', 'Здесь пока пусто. Вкладывай снимки правой кнопкой, как в мешок'), ('deep_tag', 'Whose name?', 'Чьё имя?')]:
    t(f'screen.{M}.{_k}', _en, _ru)
for _k, _en, _ru, _ten, _tru in [
        ('hull', 'Thicker hull', 'Корпус потолще', 'The bell goes down to 300 blocks.', 'Колокол пойдёт до 300 блоков глубины.'),
        ('hull_2', 'Ribbed hull', 'Корпус с рёбрами', 'The bell goes down to 450 blocks.', 'Колокол пойдёт до 450 блоков глубины.'),
        ('lantern', 'Lantern', 'Фонарь', 'Lights 24 blocks ahead of whoever sits on the right. Scissorfish fear it. It can be put out.', 'Светит на 24 блока туда, куда смотрит сидящий справа. Рыбы-закройщики его боятся. Можно погасить.'),
        ('screw', 'Screw', 'Винт', 'The bell goes aside from the chain, up to 96 blocks.', 'Колокол уходит в сторону от цепи, до 96 блоков.'),
        ('arm', 'Arm', 'Рука', 'Reaches 10 blocks and takes what hands cannot lift.', 'Достаёт на 10 блоков и берёт то, что рукам не поднять.'),
        ('shelf', 'Shelf', 'Полка', 'Six photographs instead of three.', 'Шесть снимков вместо трёх.')]:
    t(f'part.{M}.deep.{_k}', _en, _ru); t(f'part.{M}.deep.{_k}.tip', _ten, _tru)

# ---- what letter fish say: a word or two, no longer than fourteen letters
for _i, (_en, _ru) in enumerate([('UMBRELLA', 'ЗОНТ'), ('A NAME', 'ИМЯ'), ('SONG', 'ПЕСНЯ'), ('DEEPER', 'ГЛУБЖЕ')]):
    t(f'word.{M}.deep.hint.{_i}', _en, _ru)
for _i, (_en, _ru) in enumerate([('GIVE IT', 'ОТДАЙ'), ('WHOSE', 'ЧЬЁ ЭТО'), ('FORGET', 'ЗАБУДЬ'), ('WHO ARE YOU', 'КТО ТЫ'), ('NO NAME', 'НЕТ ИМЕНИ'), ('MINE', 'МОЁ')]):
    t(f'word.{M}.deep.threat.{_i}', _en, _ru)

# ---- what stands on signs under the water
for _k, _en, _ru in [('street', 'No Map St.', 'Ул. Нигде'), ('tram', 'TRAM 13', 'ТРАМВАЙ 13'), ('tram2', 'to the end', 'до конца'), ('station', 'STATION', 'ВОКЗАЛ'), ('station2', 'all are seen off', 'всех проводили'), ('tickets', 'Tickets', 'Билеты'),
                     ('tickets2', 'one way only', 'только туда')]:
    t(f'sign.{M}.deep.{_k}', _en, _ru)
t(f'sign.{M}.deep.number', '\u2116 %s', '\u2116 %s'); t(f'sign.{M}.deep.papers', 'Papers', 'Газеты'); t(f'sign.{M}.deep.papers2', "yesterday's", 'вчерашние')
# the board of the station, and the notices on the pillars: what is read there is something else each time one looks again (client/Shifting.java)
for _i, (_en, _ru, _ten, _tru) in enumerate([('Childhood', 'Детство', 'left', 'ушёл'), ('The sea', 'К морю', 'not today', 'не сегодня'), ("Grandma's", 'К бабушке', 'waits', 'ждёт'), ('Home', 'Домой', 'yesterday', 'вчера'),
                                             ('Nowhere', 'Никуда', 'boarding', 'посадка'), ('The old yard', 'Старый двор', 'cancelled', 'отменён'), ('Winter', 'Зима', 'late', 'опоздал'), ('Sunday', 'Воскресенье', 'in a minute', 'через минуту'),
                                             ('Further', 'Дальше', 'track 0', 'путь 0')]):
    t(f'sign.{M}.deep.board.{_i}', _en, _ru); t(f'sign.{M}.deep.leaves.{_i}', _ten, _tru)
for _i, (_en, _ru) in enumerate([('Lost: a name', 'Пропало имя'), ('Grey cat found', 'Найден кот'), ('Room to let', 'Сдам комнату'), ('Concert: ended', 'Концерт: вчера'), ('Come home', 'Вернись домой'), ('Do not wake', 'Не будить'), ('Silence for sale', 'Продам тишину')]):
    t(f'sign.{M}.deep.notice.{_i}', _en, _ru)

# ---- the ferrywoman
_FERRY = {
    'meet': [("So. Here you are. Sit down, only don't knock your boots about: they sleep down there.", 'А, вот и ты. Садись, только сапогами не стучи: внизу спят.'),
             ("Everything forgotten is here. Names, umbrellas, other people's streets. It ran down from above, and there's a sea of it.", 'Тут всё, что забыли. Имена, зонты, чужие улицы. Текло сверху, текло, вот и натекло.'),
             ("You can breathe in it. Remembering is harder. Names go first, then numbers, colours, faces, and last of all you.", 'Дышать там можно. Помнить трудно. Сперва уйдут имена, потом числа, цвета, лица, а под конец ты сам.'),
             ("Here, take the camera. What's in a photograph the water won't take, until it fades. Three go on the shelf of the bell.", 'На вот фотоаппарат. Что на снимке, того вода не возьмёт, пока он не выцвел. Три снимка на полку в колоколе.'),
             ("The bell goes by its chain. Forward is where you look. Hold the jump, and I'll wind you up in a minute from anywhere.", 'Колокол ходит по цепи. Вперёд значит туда, куда смотришь. Прижмёшь прыжок, подниму за минуту, откуда угодно.'),
             ("And nobody's driving you down there. You can just sit here and look how the water burns.", 'И никто тебя туда не гонит. Можно просто сидеть и смотреть, как горит вода.')],
    'ask': [('The water took my umbrella. A blue one, with white spots.', 'Зонт у меня унесло. Синий, в белую крапину.'), ("It's lying somewhere in the grass, in the first layer. It glows a little, I never knew why.", 'Лежит где-нибудь в траве, в первом слое. Он немножко светится, отчего, не знаю.'),
            ("Bring it, and I'll pay you back. Not with things: I've enough of things.", 'Принесёшь, отплачу. Не вещью: вещей у меня и так хватает.')],
    'umbrella': [("That's the one. And all its ribs whole.", 'Он самый. И спицы целы.'), ("You ask what for, there's no rain here? There's a river overhead. It drips.", 'Спросишь, зачем он тут, где нет дождя? Так сверху река. Капает.'),
                 ("You've dry-land eyes. Wipe them with this. There: now you'll see twice as far, in water and in the dark.", 'Глаза у тебя сухопутные. Протри вот этим. Ну вот: теперь и в воде, и в темноте увидишь вдвое дальше.'),
                 ("And bring brass. I'll make the hull thicker, and you'll go below a hundred and fifty.", 'И неси латунь. Сделаю корпус потолще, пойдёшь ниже ста пятидесяти.')],
    'street': [("Below there's a street. It's on no map, I've looked.", 'Ниже улица. На картах её нет, я смотрела.'), ('Windows lit, tables laid, and nobody remembers who for. There is air in the houses. Go in, wipe your feet.', 'Окна горят, столы накрыты, а для кого, никто не помнит. Воздух в домах есть. Заходи, ноги вытирай.'),
               ("Divers walk there. They'd come to look for something, and lost their names. You stop, and they stop.", 'Там ходят водолазы. Искали что-то своё, да имена и потеряли. Ты встанешь, и они встанут.'),
               ('Give one of them a tag with a name on it. Any name, only scratch it in first.', 'Дай такому бирку с именем. С любым, только сперва нацарапай.')],
    'named': [('I hear somebody down there has a name again. The chain rings different.', 'Слышу, там кого-то опять зовут по имени. Цепь звенит иначе.'), ('So here is this for you: once in a dream you will remember the way out. A trail will show, follow it.', 'За это вот тебе: раз за сон вспомнишь дорогу. Проступит след, по нему и иди.'),
              ('One more hull, and the bell will bear four hundred and fifty.', 'Ещё один корпус, и колокол вынесет четыреста пятьдесят.')],
    'whales': [("Down there is where whales go when they forget that they can fly.", 'Там, внизу, лежат киты, которые забыли, что умеют летать.'), ("One of them isn't quite gone. It lies and sighs, one can hear it from here.", 'Один ещё не совсем ушёл. Лежит и вздыхает, отсюда слышно.'),
               ('Plant deep grass on its ribs. Five tufts, one to a rib. Then listen.', 'Посади ему на рёбра глубинной травы. Пять кустов, по одному на ребро. И слушай.'), ("And don't mind the fish with scissors. They're afraid of light, so show them the lantern.", 'А рыб с ножницами не бойся. Они боятся света, вот фонарь им и покажи.')],
    'sung': [("Do you hear? It hadn't sung for forty years. Or forty dreams, I've stopped counting.", 'Слышишь? Сорок лет не пел. Или сорок снов, я уж не считаю.'), ("It knows you now. If you fall from high up, it'll hold you a little.", 'Теперь он тебя знает. Упадёшь с высоты, придержит.'),
             ('And look after the shell. Once a day it remembers everything.', 'И раковину береги. Раз в день она вспоминает всё.')],
    'hull': [("I'll not let you lower. The hull that bears six hundred isn't riveted yet.", 'Ниже не пущу. Корпус на шестьсот я ещё не доклепала.'), ("The chain goes there, that's true. It wasn't I who hung it.", 'Цепь туда идёт, это верно. Вешала её не я.'), ("When it's ready we'll go together. And till then don't shine down there for long.", 'Доклепаю, сходим вместе. А пока не свети туда подолгу.')],
    'idle0': [('Loop, loop, over... and here is a knot. Somebody left a name.', 'Петля, петля, накид... а тут узелок. Кто-то имя оставил.'), ('Out you come, there. Off you go.', 'Ну-ка, вот так. Ступай себе.')],
    'idle1': [('There was a boat here once.', 'Была тут когда-то лодка.'), ('Then they forgot it.', 'Потом её забыли.'), ("So now it's down there as well.", 'Теперь и она там.')],
    'idle2': [("It's burning well tonight.", 'Хорошо сегодня горит.'), ('Means somebody up there is dreaming of summer.', 'Значит, наверху кому-то снится лето.')],
    'idle3': [('Two hundred and six. Two hundred and seven.', 'Двести шесть. Двести семь.'), ('What was I counting?', 'Что я считала-то?')],
    'idle4': [('Mm-hm-hm, hm...', 'М-м-м, м-м...'), ("That's a song. I've the tune, but where the words are...", 'Это песня. Мотив при мне, а слова...'), ('Down there, I expect.', 'Там, внизу, где ж ещё.')],
    'cross': [("Don't interrupt. What was I... there now, from the beginning.", 'Не перебивай. На чём я... ну вот, теперь сначала.'), ('Tch, dropped a stitch. From the beginning, then.', 'Тьфу, петля сбежала. Сначала, значит.'), ('Let a body finish.', 'Дай договорить.')]}
for _k, _lines in _FERRY.items():
    for _i, (_en, _ru) in enumerate(_lines):
        t(f'ferry.{M}.deep.{_k}.{_i}', _en, _ru)

# ---- sixteen letters that were never sent
for _i, (_en, _ru) in enumerate([
        ("Mum,\nI have arrived. The sea is here, as you said. I'll write more tomorrow.", 'Мама,\nя доехал. Море здесь есть, как ты и говорила. Завтра напишу подробнее.'),
        ("I left the light on, on purpose. If you come late, you'll see it from the bridge.", 'Я нарочно оставила свет. Если будешь поздно, увидишь его ещё с моста.'),
        ("Dear neighbour,\nyour cat has been sleeping at our place for a week now. We don't mind. We only wanted you to know that he is warm.", 'Дорогой сосед,\nваш кот уже неделю спит у нас. Мы не против. Просто хотим, чтобы вы знали: ему тепло.'),
        ("To whoever lives here after us:\nthe third stair creaks, but if you step on its edge, it doesn't. The apples are good in a wet year.", 'Тем, кто будет жить здесь после нас:\nтретья ступенька скрипит, но если ступать на край, то нет. Яблоки хороши в дождливый год.'),
        ('I wanted to say it on the platform. Then the train was there, and I said: button up your coat.', 'Я хотел сказать это на перроне. А подошёл поезд, и я сказал: застегни пальто.'),
        ('Grandfather,\nthe clock runs again. I wound it, as you showed me, seven turns and no more. It is three minutes slow. I leave it so.', 'Дедушка,\nчасы пошли. Я завёл, как ты показывал, семь оборотов и не больше. Они отстают на три минуты. Я так и оставлю.'),
        ("I remember your voice. I've lost what it said, but the voice I have.", 'Я помню твой голос. Что он говорил, уже не помню, а голос вот он.'),
        ("Lost: a mitten, red, left. If found, please keep it. It is lonely without the other one, but that is no reason to be cold.", 'Потеряна варежка, красная, левая. Нашедшего прошу оставить себе. Одной ей грустно, но это не повод мёрзнуть.'),
        ("We'll see each other on Sunday. I've bought cherries.", 'Увидимся в воскресенье. Я купила вишен.'),
        ("Don't wake me. I dream that everybody is at the table, and nobody is in a hurry.", 'Не будите меня. Мне снится, что все за столом и никто не торопится.'),
        ('You asked me what I should take with me if the house was on fire. I said: the photographs. You laughed. I still say so.', 'Ты спрашивал, что я вынесу, если дом загорится. Я сказала: снимки. Ты смеялся. А я и сейчас так скажу.'),
        ("It's my first letter. I can write my name, and boat, and yes.\n\nYes.", 'Это моё первое письмо. Я умею писать своё имя, лодка и да.\n\nДа.'),
        ("I went by our street today. There's a different street there now. I greeted it anyway.", 'Проходил сегодня по нашей улице. Там теперь другая улица. Я с ней всё равно поздоровался.'),
        ('The bird came back to the window. I told it you would be here soon.', 'Птица опять прилетала к окну. Я сказала ей, что ты скоро будешь.'),
        ("I have forgotten what we quarrelled about. If you remember, don't tell me.", 'Я забыл, из-за чего мы поссорились. Если ты помнишь, не говори.'),
        ("When you read this I shall already be asleep. Turn off the lamp, and don't be sad: it's only night.", 'Когда ты это прочтёшь, я уже буду спать. Погаси лампу и не грусти: это всего лишь ночь.')]):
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
        ('deep.bundle', 'Bundle calls its owner', 'Узел зовёт хозяина'), ('ambient.deep.air', 'Water on the roof', 'Вода над крышей'), ('deep.tick', 'Clock ticks', 'Идут часы'), ('deep.net_catch', 'Net catches a word', 'В сачке слово'),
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
        ('ambient.deep.pier', 'Water under the boards', 'Вода под досками'), ('ambient.deep.twilight', 'Twilight water hums', 'Гудит сумеречная вода'), ('ambient.deep.street', 'Music box behind a window', 'Шкатулка за окном'),
        ('ambient.deep.whales', 'Far song', 'Далёкая песня'), ('block.deep_ship_bell.ring', "Ship's bell rings", 'Звонит корабельный колокол'), ('block.deep_tall_clock.chime', 'Tall clock strikes', 'Бьют напольные часы'),
        ('block.deep_piano.note', 'Piano plays', 'Играет рояль'), ('block.deep_piano.strings', 'Strings answer a hand', 'Струны отзываются на руку')]:
    t(f'subtitles.{M}.{_k}', _en, _ru)

# ---- what the dream book itself says of the log
t(f'screen.{M}.book.apart', 'Beside the way', 'В стороне от пути')
t(f'screen.{M}.book.deep_holes', 'Some words here have been washed away: this was written down when memory was failing. Come upon the same again with a clear head, and the page will be whole.',
  'Часть слов здесь смыло: это записано, когда память уже уходила. Повстречай то же самое с ясной головой, и страница станет целой.')

# ---- in the mods that show recipes
for _k, _en, _ru in [
        ('deep_ferry', "The Ferrywoman's bench", 'Скамья Паромщицы'), ('deep_ferry.note', 'She sits on her pier, over the deep.', 'Она сидит на своём причале, над глубиной.'),
        ('deep_bell', 'Riveted to the diving bell', 'Приклепать к колоколу'),
        ('deep_photo_table.fresh', 'Lay the photograph in the tray: a pearl brings a faded one out again.', 'Положи снимок в кювету: жемчужина проявит выцветший заново.'),
        ('deep_photo_table.second', 'Lay the photograph in the tray: paper gives a second one like it.', 'Положи снимок в кювету: бумага даст второй такой же.')]:
    t(f'viewer.{M}.{_k}', _en, _ru)
