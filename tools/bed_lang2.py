# «Under the bed»: the words of the later nights, in both languages. Run from bed_lang.py.
def bed_words_later():
    I, B, E, S = f'item.{M}.bed_', f'block.{M}.bed_', f'entity.{M}.bed_', f'message.{M}.bed.'
    for k, en, ru in [
            ('black_button', 'Black Button', 'Чёрная пуговица'), ('cup', 'China Cup', 'Фарфоровая чашка'), ('cocoa', 'Cup of Cocoa', 'Чашка какао'), ('needle', 'Needle', 'Игла'), ('scrap', 'Scrap of Cloth', 'Лоскут ткани'),
            ('rapier', 'Needle Rapier', 'Шпага из иглы'), ('fur', 'Tuft of Fur', 'Клок меха'), ('silk', 'Silk', 'Шёлк'), ('hook', 'Bent Pin', 'Гнутая булавка'), ('seed', 'Sunflower Seed', 'Семечка'),
            ('lavender', 'Lavender Sachet', 'Саше лаванды'), ('slippers', 'Slippers', 'Тапочки'), ('parachute', 'Handkerchief Parachute', 'Парашют из платка'), ('grapple', 'Spool with a Pin', 'Катушка с булавкой'),
            ('wear_hat', 'Hat', 'Шляпа'), ('wear_scarf', 'Scarf', 'Шарф'), ('wear_robe', 'Dressing Gown', 'Халат'), ('wear_jumper', 'Jumper', 'Свитер'), ('wear_shirt', 'Shirt', 'Рубашка'), ('wear_belt', 'Belt', 'Ремень'), ('wear_trousers', 'Trousers', 'Брюки'),
            ('vial', 'Vial “Small”', 'Пузырёк «Маленький»'),
            ('badge_4', 'Badge of Courage: the Fourth Night', 'Значок храбрости: четвёртая ночь'), ('badge_5', 'Badge of Courage: the Fifth Night', 'Значок храбрости: пятая ночь'),
            ('badge_6', 'Badge of Courage: the Sixth Night', 'Значок храбрости: шестая ночь'), ('badge_7', 'Badge of Courage: the Seventh Night', 'Значок храбрости: седьмая ночь')]:
        t(I + k, en, ru)
    for k, en, ru in [
            ('sewn_button', 'Black Button', 'Чёрная пуговица'), ('candle', 'Candle Stub', 'Огарок свечи'), ('camphor', 'Mothball', 'Нафталин'), ('camphor_snow', 'Mothball Dust', 'Нафталиновая крошка'), ('looking_glass', 'Looking Glass', 'Зеркало'),
            ('doll_paper', "Doll's House Wallpaper", 'Обои кукольного дома'), ('doll_floor', "Doll's House Floor", 'Пол кукольного дома'), ('doll_rail', 'Banister', 'Перила'), ('doll_step', 'Stair', 'Ступенька'), ('doll_knob', 'Door Knob', 'Дверная ручка'),
            ('doll_flowers', 'Window Box', 'Цветочный ящик'), ('doll_ladder', 'Attic Ladder', 'Лестница на чердак'), ('doll_chair', "Doll's Chair", 'Кукольный стул'), ('doll_stool', "Doll's Stool", 'Кукольный табурет'),
            ('doll_armchair', "Doll's Armchair", 'Кукольное кресло'), ('doll_sofa', "Doll's Sofa", 'Кукольный диван'), ('doll_bed', "Doll's Bed", 'Кукольная кровать'), ('doll_table', "Doll's Table", 'Кукольный стол'),
            ('doll_stand', "Doll's Side Table", 'Кукольный столик'), ('doll_post', 'Bedpost', 'Столбик кровати'), ('doll_cradle', "Doll's Cradle", 'Кукольная колыбель'), ('doll_counter', "Doll's Cupboard", 'Кукольная тумба'),
            ('doll_sink', "Doll's Sink", 'Кукольная раковина'), ('doll_stove', "Doll's Stove", 'Кукольная плита'), ('doll_dresser', "Doll's Dresser", 'Кукольный буфет'), ('doll_tub', "Doll's Bathtub", 'Кукольная ванна'),
            ('doll_vanity', "Doll's Dressing Table", 'Кукольный туалетный столик'), ('doll_press', "Doll's Wardrobe", 'Кукольный шкаф'), ('doll_bookcase', 'Painted Books', 'Нарисованные книги'), ('doll_trunk', "Doll's Trunk", 'Кукольный сундук'),
            ('doll_hatbox', 'Hat Box', 'Шляпная коробка'), ('doll_rolls', 'Rolls of Cloth', 'Рулоны ткани'), ('doll_shelf', "Doll's Shelf", 'Кукольная полка'), ('doll_picture', 'Framed Picture', 'Картина в раме'),
            ('doll_buttons', 'Card of Buttons', 'Картонка с пуговицами'), ('doll_plates', 'Laid Plates', 'Накрытые тарелки'), ('doll_teaset', "Doll's Tea Set", 'Кукольный сервиз'), ('doll_cake', 'Plaster Cake', 'Гипсовый торт'),
            ('doll_roast', 'Plaster Roast', 'Гипсовое жаркое'), ('doll_plant', 'Paper Flowers', 'Бумажные цветы'), ('doll_candles', "Doll's Candlestick", 'Кукольный подсвечник'), ('doll_sconce', "Doll's Wall Candle", 'Кукольная настенная свеча'),
            ('doll_lamp', "Doll's Lamp", 'Кукольная лампа'), ('doll_hearth', 'Paper Fire', 'Бумажный огонь'), ('doll_clock', "Doll's Clock", 'Кукольные часы'), ('doll_rack', "Doll's Coat Stand", 'Кукольная вешалка'),
            ('doll_piano', "Doll's Piano", 'Кукольное пианино'), ('doll_sewing', "Doll's Sewing Machine", 'Кукольная швейная машинка'), ('doll_cutting', 'Cut Cloth', 'Раскроенная ткань'), ('doll_pins', "Doll's Pincushion", 'Кукольная игольница'),
            ('doll_form', "Tailor's Dummy", 'Портновский манекен'), ('doll_mirror', "Doll's Mirror", 'Кукольное зеркало'), ('doll_tiny', "Doll's Doll's House", 'Кукольный дом кукольного дома'), ('doll_blocks', "Doll's Blocks", 'Кукольные кубики'),
            ('doll_glass', 'Magnifying Glass', 'Увеличительное стекло'), ('switch', 'Switch', 'Выключатель'), ('fairy', 'Fairy Lights', 'Гирлянда'), ('wire', 'Cord', 'Шнур'), ('star_lamp', 'Star Night Light', 'Ночник со звёздами')]:
        t(B + k, en, ru)
    for k, en, ru in [('doll', 'Doll without an Eye', 'Кукла без глаза'), ('seamstress', 'Seamstress', 'Портниха'), ('moth', 'Moth', 'Моль'), ('hamster', 'Hamster', 'Хомяк'), ('hook', 'Bent Pin', 'Гнутая булавка'), ('sitter', 'The One on the Chair', 'Тот, кто на стуле'), ('hand', 'Hand', 'Рука'), ('bogey', 'Bogeyman', 'Бука')]:
        t(E + k, en, ru)
    t(f'effect.{M}.bed_small', 'Small', 'Маленький')
    t(f'container.{M}.bed.cheeks', "Hamster's Cheeks", 'Щёки хомяка')
    t(S + 'seamstress.sees', 'I can see now.', 'Теперь вижу.')
    t(f'companion.{M}.bogey', 'The bogeyman', 'Бука')
    for k, en, ru in [('with', 'Take it along', 'Забрать с собой'), ('guards', 'Leave it under the bed', 'Оставить под кроватью'), ('again', 'Let it be large again', 'Пусть побудет большим')]:
        t(f'screen.{M}.bed.bogey.{k}', en, ru)
    # what is heard, as the game puts it
    for k, en, ru in [
            ('doll_idle', 'Doll hums', 'Кукла напевает'), ('doll_up', 'Doll gets up', 'Кукла встаёт'), ('doll_feels', 'Doll feels about', 'Кукла шарит'), ('doll_grab', 'Doll grabs', 'Кукла хватает'),
            ('doll_no', 'Doll refuses', 'Кукла отказывается'), ('doll_hurt', 'Doll cracks', 'Кукла трескается'), ('doll_falls', 'Doll falls apart', 'Кукла разбивается'), ('seamstress', 'Seamstress mumbles', 'Портниха бормочет'),
            ('sews', 'Sewing machine works', 'Стучит швейная машинка'), ('thread_snaps', 'Thread snaps', 'Нитка рвётся'), ('pour', 'Cocoa pours', 'Льётся какао'), ('toy_piano', 'Toy piano plays', 'Играет пианино'), ('knock', 'Knocking', 'Стук в дверь'),
            ('rapier', 'Rapier lunges', 'Выпад шпагой'), ('moth_flies', 'Moth flutters', 'Моль шелестит крыльями'), ('moth_eats', 'Moth chews', 'Моль грызёт ткань'), ('moth_hurt', 'Moth hurts', 'Моль ранена'), ('moth_falls', 'Moth dies', 'Моль погибает'),
            ('moth_burns', 'Moth burns', 'Моль сгорает'), ('scratches', 'Something scratches', 'Кто-то скребётся'), ('hamster_squeaks', 'Hamster squeaks', 'Хомяк пищит'), ('hamster_sniffs', 'Hamster sniffs', 'Хомяк принюхивается'),
            ('hamster_eats', 'Hamster eats', 'Хомяк ест'), ('hamster_cheeks', 'Hamster opens its cheeks', 'Хомяк открывает щёки'), ('hook_flies', 'Pin flies', 'Булавка летит'), ('hook_holds', 'Pin catches', 'Булавка цепляется'), ('reel', 'Spool turns', 'Катушка крутится'),
            ('wood_far', 'Hangers clink', 'Звякают вешалки'), ('sitter_idle', 'Clothes whisper', 'Одежда шепчет'), ('sitter_up', 'Clothes get up', 'Одежда встаёт'), ('sitter_step', 'Heavy footsteps', 'Тяжёлые шаги'), ('sitter_drags', 'Cloth drags', 'Ткань волочится'),
            ('sitter_grabs', 'Hangers grab', 'Вешалки хватают'), ('sitter_throws', 'Something is thrown', 'Бросок'), ('sitter_torn', 'Seams tear', 'Рвутся швы'), ('sitter_hurt', 'Hangers rattle', 'Гремят вешалки'), ('sitter_falls', 'Clothes fall', 'Одежда падает'),
            ('hand_step', 'Fingers tap', 'Пальцы стучат'), ('hand_grabs', 'Hand grabs', 'Рука хватает'), ('hand_shrinks', 'Hand draws back', 'Рука прячется'), ('shrinks', 'Someone shrinks', 'Кто-то уменьшается'),
            ('bogey_comes', 'Something rises from under the bed', 'Кто-то встаёт из-под кровати'), ('bogey_breath', 'Bogeyman breathes', 'Бука дышит'), ('bogey_step', 'Floor shakes', 'Пол трясётся'), ('bogey_growls', 'Bogeyman growls', 'Бука рычит'),
            ('bogey_idle', 'Bogeyman mutters', 'Бука бормочет'), ('bogey_claps', 'Bogeyman claps', 'Бука хлопает в ладоши'), ('bogey_shakes', 'Bogeyman shakes itself', 'Бука отряхивается'), ('bogey_laughs', 'Bogeyman laughs', 'Бука смеётся'),
            ('bogey_grows', 'Bogeyman grows', 'Бука растёт'), ('bogey_shrinks', 'Bogeyman shrinks', 'Бука уменьшается'), ('bogey_sulks', 'Bogeyman sulks', 'Бука дуется'), ('bogey_small', 'Bogeyman mumbles', 'Бука ворчит'), ('star_lamp', 'Star light clicks', 'Щёлкает ночник')]:
        t(f'subtitles.{M}.bed.{k}', en, ru)


bed_words_later()


def bed_words_others():
    """Beyond the back of the wardrobe, in the books, and what one brings home from there."""
    I, B, E, S = f'item.{M}.bed_', f'block.{M}.bed_', f'entity.{M}.bed_', f'subtitles.{M}.bed.'
    for k, en, ru in [
            ('lost_pirates', 'Gold Earring', 'Золотая серьга'), ('lost_space', 'Red Bulb', 'Красная лампочка'), ('lost_castle', 'Red Plume', 'Красный плюмаж'), ('lost_dinos', 'Horn', 'Рог'), ('lost_dacha', 'Felt Mouse', 'Войлочная мышка'),
            ('pillow', 'Pillow', 'Подушка'), ('book_wax', 'Rainbow Crayon', 'Разноцветный мелок'), ('page', 'Book Page', 'Книжная страница'), ('mark', 'Bookmark', 'Закладка'), ('sticker', 'Sticker', 'Наклейка'),
            ('ship_bottle', 'Ship in a Bottle', 'Корабль в бутылке'), ('shield', 'Cardboard Shield', 'Картонный щит'), ('plough', 'Clockwork Triceratops', 'Заводной трицератопс'), ('jam', 'Raspberry Jam', 'Малиновое варенье')]:
        t(I + k, en, ru)
    t(I + 'sticker.of', 'Sticker: %s', 'Наклейка: %s')
    t(I + 'sticker.on', 'Sticker: %s', 'Наклейка: %s')
    for k, en, ru in [('room', "From another child's room", 'Из чужой детской'), ('book', 'From a book', 'Из книги'), ('friend', "From a friend's room", 'Из комнаты друга')]:
        t(I + 'sticker.for.' + k, en, ru)
    for k, en, ru in [
            ('pirates_height', 'Parrot', 'Попугай'), ('pirates_water', 'Ship', 'Корабль'), ('pirates_storm', 'Pirate Flag', 'Пиратский флаг'), ('pirates_silence', 'Seashell', 'Ракушка'),
            ('space_height', 'Rocket', 'Ракета'), ('space_water', 'Planet', 'Планета'), ('space_storm', 'Comet', 'Комета'), ('space_silence', 'Space Helmet', 'Скафандр'),
            ('castle_height', 'Tower', 'Башня'), ('castle_water', 'Swan', 'Лебедь'), ('castle_storm', 'Dragon', 'Дракон'), ('castle_silence', 'Crown', 'Корона'),
            ('dinos_height', 'Pterodactyl', 'Птеродактиль'), ('dinos_water', 'Plesiosaur', 'Плезиозавр'), ('dinos_storm', 'Volcano', 'Вулкан'), ('dinos_silence', 'Egg', 'Яйцо'),
            ('dacha_height', 'Sunflower', 'Подсолнух'), ('dacha_water', 'Duck', 'Утка'), ('dacha_storm', 'Samovar', 'Самовар'), ('dacha_silence', 'Cat', 'Кошка'),
            ('book1', 'Paper Wolf', 'Бумажный волк'), ('book2', 'Little House', 'Домик'), ('book3', 'Sun', 'Солнце'), ('friend', 'Two Stars', 'Две звезды')]:
        t('bed.sticker.' + k, en, ru)
    for k, en, ru in [
            ('ceiling', 'Painted Ceiling', 'Крашеный потолок'), ('awning', 'Canopy', 'Балдахин'), ('back', 'Darkness behind the Coats', 'Темнота за пальто'), ('tide', 'Water', 'Вода'), ('print', 'Printed Paper', 'Бумага с рисунком'), ('outline', 'Outline', 'Контур'), ('cloud', 'Cotton Cloud', 'Облако из ваты'),
            ('open_page', 'Open Book', 'Открытая книга'), ('bookmark', 'Ribbon Bookmark', 'Ленточка-закладка'), ('glow_star', 'Glowing Star', 'Светящаяся звезда'), ('mark', 'Bookmark', 'Закладка')]:
        t(B + k, en, ru)
    for k, en, ru in [
            ('way', 'Drawn Door', 'Нарисованная дверца'), ('gadget', 'Toy', 'Игрушка'), ('host', 'Toy', 'Игрушка'), ('dread', 'Fear', 'Страх'), ('float', 'Floating Toy', 'Плавучая игрушка'), ('paper_folk', 'Paper Figure', 'Бумажная фигурка'),
            ('sticker', 'Sticker', 'Наклейка'), ('ship', 'Toy Ship', 'Игрушечный корабль'), ('plough', 'Clockwork Triceratops', 'Заводной трицератопс'),
            ('host.pirates', 'Parrot', 'Попугай'), ('host.space', 'Robot', 'Робот'), ('host.castle', 'Knight', 'Рыцарь'), ('host.dinos', 'Triceratops', 'Трицератопс'), ('host.dacha', 'Cat', 'Кошка'),
            ('dread.height', 'Heron', 'Цапля'), ('dread.water', 'Pike', 'Щука'), ('dread.storm', 'Thunderer', 'Громила'), ('dread.silence', 'Hush', 'Тишь')]:
        t(E + k, en, ru)
    # what those say who live there: what they have lost; thanks; and what there is to be done about it. Nothing else
    for k, en, ru in [
            ('pirates.ask', 'I have lost my earring. It is here somewhere.', 'Серьгу потерял. Она где-то здесь.'), ('pirates.thanks', 'There it is!', 'Вот она!'), ('pirates.morning', 'Land!', 'Земля!'),
            ('space.ask', 'My bulb has come off. Find it.', 'Отвалилась лампочка. Найди её.'), ('space.thanks', 'It works.', 'Горит.'), ('space.morning', 'Flight over.', 'Полёт окончен.'),
            ('castle.ask', 'My plume is gone. I cannot be a knight without it.', 'Пропал мой плюмаж. Без него я не рыцарь.'), ('castle.thanks', 'I thank you.', 'Благодарю.'), ('castle.morning', 'The watch is over.', 'Дозор окончен.'),
            ('dinos.ask', 'I used to have three horns. Find the third.', 'У меня было три рога. Найди третий.'), ('dinos.thanks', 'Three again!', 'Снова три!'), ('dinos.morning', 'Morning.', 'Утро.'),
            ('dacha.ask', 'My mouse is gone. Bring it to me.', 'Мышка моя пропала. Принеси.'), ('dacha.thanks', 'That is the one.', 'Она самая.'), ('dacha.morning', 'It is light. Go home.', 'Светло уже. Иди домой.'),
            ('hint.height', 'Throw the pillows down. And do not look down yourself.', 'Кидай вниз подушки. А сам туда не смотри.'), ('hint.water', 'Pull out the plugs. The pike does not touch what floats.', 'Вытащи пробки. Щука не трогает то, что плавает.'),
            ('hint.storm', 'After the flash, be louder than the thunder. And sooner.', 'После вспышки греми сам, пока гром не успел.'), ('hint.silence', 'Wind up the box. When she climbs in, shut the lid.', 'Заведи шкатулку. Заберётся в неё, закрой крышку.')]:
        t('bed.host.' + k, en, ru)
    # what is heard, as the game puts it
    for line in """
little_door | Little door creaks | Скрипит дверца
tile_falls | Floor falls away | Проваливается пол
falling | Player falls | Игрок падает
heron_rises | Heron rises | Цапля поднимает голову
heron_steps | Heron steps | Шаги цапли
heron_snaps | Heron snaps | Цапля щёлкает клювом
tap_drips | Tap drips | Капает кран
tap_runs | Tap runs | Льётся вода
pike_comes | Pike stirs the water | Щука взбаламучивает воду
pike_bites | Pike bites | Щука кусает
pike_bumps | Pike rubs against the bed | Щука трётся о кровать
plug_tug | Chain rattles | Гремит цепочка
plug_out | Water drains | Вода уходит
thunder | Thunder roars | Гром гремит
lug_pushes | Thunderer shoves | Громила толкает
box_sings | Music box plays | Шкатулка играет
box_shuts | Lid closes | Крышка закрывается
rings_pirates | Ship's bell rings | Бьёт рында
rings_space | Xylophone plays | Звучит ксилофон
rings_castle | Gong rings | Гудит гонг
rings_dinos | Drum beats | Бьёт барабан
rings_dacha | Pot lids clash | Гремят крышки
sings_pirates | Squeezebox plays | Играет гармошка
sings_space | Toy robot beeps | Пищит робот
sings_castle | Music box plays | Шкатулка играет
sings_dinos | Toy dinosaur roars | Рычит игрушечный динозавр
sings_dacha | Cuckoo clock ticks | Тикают ходики
host_pirates | Parrot chatters | Попугай болтает
host_space | Robot buzzes | Робот жужжит
host_castle | Knight speaks | Рыцарь говорит
host_dinos | Triceratops snorts | Трицератопс фыркает
host_dacha | Cat meows | Кошка мяукает
page_turns | Page turns | Страница переворачивается
pops_up | Paper unfolds | Бумага раскладывается
wolf_rides | Paper wolf slides past | Бумажный волк проезжает
wolf_snaps | Paper wolf snaps | Бумажный волк щёлкает зубами
tab_pulled | Paper tab pulled | Бумажный язычок вытянут
flap | Flap opens | Створка открывается
flap_scratches | Something scratches | Кто-то скребётся
found_one | Someone giggles | Кто-то хихикает
paw | Paw strikes | Удар лапой
tale_ends | Book closes | Книга закрывается
sticker_on | Sticker sticks | Наклейка приклеена
sticker_off | Sticker peels off | Наклейка снята
cork | Cork pops | Хлопает пробка
plough | Triceratops ploughs | Трицератопс пашет
reads | Player reads aloud | Игрок читает вслух
""".strip().split('\n'):
        k, en, ru = line.split(' | ')
        t(S + k, en, ru)


bed_words_others()
