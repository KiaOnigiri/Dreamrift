# «Under the bed»: every word of the chapter but those of the book (bed_book.py), in both languages. Run from gen_data.py after the last lang*.py.
import re as _bed_re
def bed_words():
    I, B, E, S = f'item.{M}.bed_', f'block.{M}.bed_', f'entity.{M}.bed_', f'message.{M}.bed.'
    t(f'screen.{M}.book.apart', 'Additional chapters', 'Дополнительные главы')
    t(f'itemGroup.{M}.bed', 'Dreamrift: Under the Bed', 'Разлом снов: под кроватью')
    t(f'tag.item.{M}.bed_bricks', 'Toy bricks', 'Кубики конструктора')
    t(f'viewer.{M}.bed_pincushion', 'Place the toy on the pincushion and add the parts. An empty hand adds them all at once',
      'Положите игрушку на игольницу и добавьте детали. Пустой рукой добавляются все сразу')

    # ---------------------------------------------------------------- what is held
    for k, en, ru in [
            ('button', 'Button', 'Пуговица'), ('thread', 'Length of Thread', 'Нитка'), ('spring', 'Spring', 'Пружина'), ('cog', 'Cogwheel', 'Шестерёнка'), ('rubber_band', 'Rubber Band', 'Резинка'),
            ('cotton', 'Cotton Wool', 'Вата'), ('bead', 'Bead', 'Бусина'), ('marble', 'Marble', 'Стеклянный шарик'), ('coin', 'Coin', 'Монета'), ('clip', 'Paper Clip', 'Скрепка'),
            ('paper', 'Slip of Paper', 'Листок бумаги'), ('matchbox', 'Matchbox', 'Спичечный коробок'), ('spool', 'Spool', 'Катушка'), ('key', 'Clockwork Key', 'Заводной ключ'), ('sock', 'Lost Sock', 'Потерянный носок'),
            ('broken_yoyo', 'Broken Yo-yo', 'Сломанное йо-йо'), ('broken_slingshot', 'Torn Slingshot', 'Порванная рогатка'), ('broken_water_pistol', 'Leaking Water Pistol', 'Дырявый водяной пистолет'),
            ('broken_top', 'Broken Top', 'Сломанный волчок'), ('broken_car', 'Broken Clockwork Car', 'Сломанная машинка'), ('broken_bear', 'Torn Bear', 'Порванный мишка'), ('broken_soldier', 'Broken Tin Soldier', 'Сломанный солдатик'),
            ('flashlight', 'Flashlight', 'Фонарик'), ('yoyo', 'Yo-yo', 'Йо-йо'), ('slingshot', 'Slingshot', 'Рогатка'), ('water_pistol', 'Water Pistol', 'Водяной пистолет'), ('top', 'Spinning Top', 'Волчок'),
            ('paper_plane', 'Paper Plane', 'Бумажный самолётик'), ('car', 'Clockwork Car', 'Заводная машинка'), ('bear', 'Plush Bear', 'Плюшевый медведь'), ('soldier', 'Tin Soldier', 'Оловянный солдатик'),
            ('blanket', 'Patchwork Blanket', 'Лоскутное одеяло'), ('travel_fort', 'Travelling Fort', 'Походная крепость'),
            ('crayon_yellow', 'Yellow Crayon', 'Жёлтый мелок'), ('crayon_brown', 'Brown Crayon', 'Коричневый мелок'), ('crayon_blue', 'Blue Crayon', 'Синий мелок'), ('crayon_green', 'Green Crayon', 'Зелёный мелок'),
            ('crayon_red', 'Red Crayon', 'Красный мелок'), ('crayon_black', 'Black Crayon', 'Чёрный мелок'), ('crayon_pink', 'Pink Crayon', 'Розовый мелок'), ('crayon_white', 'White Crayon', 'Белый мелок'),
            ('album', 'Album', 'Альбом'), ('drawing', 'Drawing', 'Рисунок'), ('door_wax', 'Stub of Black Wax', 'Огрызок чёрного мелка'),
            ('badge_1', 'Badge of Courage: the First Night', 'Значок храбрости: первая ночь'), ('badge_2', 'Badge of Courage: the Second Night', 'Значок храбрости: вторая ночь'),
            ('badge_3', 'Badge of Courage: the Third Night', 'Значок храбрости: третья ночь')]:
        t(I + k, en, ru)
    t(I + 'drawing.by', 'Drawn by %s', 'Рисунок игрока %s')
    for k, en, ru in [('stripes', 'With stripes', 'В полоску'), ('dots', 'With dots', 'В горошек'), ('stars', 'With stars', 'Со звёздами'), ('checks', 'Checked', 'В клетку'), ('waves', 'With waves', 'С волнами'), ('hearts', 'With hearts', 'С сердечками')]:
        t(I + 'sock.' + k, en, ru)

    # ---------------------------------------------------------------- blocks: what one sets down, what is there to be used, what is drawn
    for k, en, ru in [
            ('peg', 'Clothes-peg', 'Прищепка'), ('fort', 'Blanket Fort', 'Крепость из одеяла'), ('fort_cloth', 'Blanket', 'Одеяло'), ('travel_fort', 'Travelling Fort', 'Походная крепость'),
            ('matchbox_bed', 'Matchbox Bed', 'Кровать из коробка'), ('spool_table', 'Spool Table', 'Стол из катушки'), ('pencil_case', 'Pencil Case', 'Пенал'), ('garland', 'String of Lamps', 'Гирлянда'),
            ('book_pile', 'Barricade of Books', 'Баррикада из книг'), ('caltrops', 'Scattered Bricks', 'Рассыпанные кубики'), ('domino', 'Domino', 'Домино'),
            ('shoebox', 'Shoe Box', 'Коробка из-под обуви'), ('music_box', "Child's Music Box", 'Шкатулка с колыбельной'), ('pincushion', 'Pincushion', 'Игольница'), ('clock', 'Clock', 'Часы'),
            ('bucket', 'Bucket of Bricks', 'Ведро с конструктором'),
            ('scribble', 'Crayon Drawing', 'Рисунок мелком'), ('drawn_board', 'Drawn Bridge', 'Нарисованный мост'), ('drawn_rung', 'Drawn Ladder', 'Нарисованная лестница'), ('hole', 'Drawn Hole', 'Нарисованная дыра'),
            ('drawn_door', 'Drawn Door', 'Нарисованная дверь'),
            # the room itself
            ('boards', 'Floorboards', 'Половицы'), ('wallpaper', 'Wallpaper', 'Обои'), ('plaster', 'Ceiling', 'Потолок'), ('paint', 'Painted Wood', 'Крашеное дерево'), ('wood', 'Polished Wood', 'Полированное дерево'),
            ('cloth', 'Cloth', 'Ткань'), ('knit', 'Knitting', 'Вязание'), ('plush', 'Plush', 'Плюш'), ('rubber', 'Rubber', 'Резина'), ('tin', 'Painted Tin', 'Крашеная жесть'), ('cover', 'Book Cover', 'Книжная обложка'),
            ('metal', 'Metal', 'Металл'), ('glow', 'Lamp', 'Лампа'), ('shade', 'Lampshade', 'Абажур'), ('pages', 'Pages', 'Страницы'), ('card', 'Cardboard', 'Картон'), ('crumple', 'Tissue Paper', 'Мятая бумага'),
            ('wicker', 'Wicker', 'Плетение'), ('dark', 'Darkness', 'Темнота'), ('pane', 'Window Pane', 'Оконное стекло'), ('carpet', 'Weave of the Carpet', 'Основа ковра'), ('pile', 'Pile of the Carpet', 'Ворс ковра'),
            ('fringe', 'Fringe', 'Бахрома'), ('dust', 'Dust', 'Пыль'), ('sheet', 'Sheet of Paper', 'Лист бумаги'), ('yarn', 'Yarn', 'Пряжа'), ('yarn_up', 'Hanging Yarn', 'Свисающая нитка'), ('pencil', 'Pencil', 'Карандаш'),
            ('wax', 'Stick of Wax', 'Восковой мелок'), ('cube', 'Toy Block', 'Кубик с картинками'), ('loops', 'Stitches', 'Стежки'), ('ribbon', 'Ribbon', 'Лента'), ('tape', "Tailor's Tape", 'Портновский метр'),
            ('tape_roll', "Roll of Tailor's Tape", 'Моток портновского метра'), ('street_lamp', 'Toy Street Lamp', 'Игрушечный фонарь'), ('pin', 'Pin', 'Булавка'), ('crack', 'Crack in the Skirting Board', 'Щель в плинтусе')]:
        t(B + k, en, ru)

    # ---------------------------------------------------------------- the bricks: sixteen colours of six forms. The colour goes with the noun
    COL = [('white', 'White', 'Бел', 0), ('orange', 'Orange', 'Оранжев', 0), ('magenta', 'Magenta', 'Сиренев', 0), ('light_blue', 'Light Blue', 'Голуб', 1), ('yellow', 'Yellow', 'Жёлт', 0), ('lime', 'Lime', 'Лаймов', 0),
           ('pink', 'Pink', 'Розов', 0), ('gray', 'Gray', 'Сер', 0), ('light_gray', 'Light Gray', 'Светло-сер', 0), ('cyan', 'Cyan', 'Бирюзов', 0), ('purple', 'Purple', 'Фиолетов', 0), ('blue', 'Blue', 'Син', 2),
           ('brown', 'Brown', 'Коричнев', 0), ('green', 'Green', 'Зелён', 0), ('red', 'Red', 'Красн', 0), ('black', 'Black', 'Чёрн', 0)]
    END = {0: ('ый', 'ая'), 1: ('ой', 'ая'), 2: ('ий', 'яя')}
    for form, en, ru, she in [('cube', 'Brick', 'кубик конструктора', 0), ('plate', 'Brick Plate', 'плитка конструктора', 1), ('slope', 'Brick Slope', 'скос конструктора', 0), ('half', 'Half Brick', 'половинка конструктора', 1),
                              ('pillar', 'Brick Pillar', 'столбик конструктора', 0), ('clear', 'Clear Brick', 'прозрачный кубик конструктора', 0)]:
        for c, ce, cr, k in COL:
            t(f'{B}brick_{form}_{c}', f'{ce} {en}', f'{cr}{END[k][she]} {ru}')

    # ---------------------------------------------------------------- whoever is there
    for k, en, ru in [
            ('underlight', 'Light under the Bed', 'Свет из-под кровати'), ('child', 'Sleeping Child', 'Спящий ребёнок'), ('figure', 'Figurine', 'Фигурка'), ('found', 'Lost Thing', 'Потерянная вещь'), ('bundle', 'Bundle', 'Узелок'),
            ('picture', 'Drawing', 'Рисунок'), ('yoyo', 'Yo-yo', 'Йо-йо'), ('shot', 'Shot', 'Выстрел'), ('top', 'Spinning Top', 'Волчок'), ('car', 'Clockwork Car', 'Заводная машинка'), ('paper_plane', 'Paper Plane', 'Бумажный самолётик'),
            ('train', 'Toy Train', 'Игрушечный поезд'), ('dust_bunny', 'Dust Bunny', 'Пыльник'), ('sock_snake', 'Sock Snake', 'Носочник'), ('broken_soldier', 'Broken Soldier', 'Сломанный солдатик'),
            ('branch_shadow', 'Shadow of the Branches', 'Тень веток'), ('tin_soldier', 'Tin Soldier', 'Оловянный солдатик'), ('tin_captain', 'Tin Captain', 'Оловянный капитан'), ('bear', 'Plush Bear', 'Плюшевый медведь'),
            ('drawn_friend', 'Drawn Friend', 'Нарисованный друг')]:
        t(E + k, en, ru)

    # ---------------------------------------------------------------- what one is told: said as the game says such things, what has happened, what is needed, how much of it
    for k, en, ru in [
            ('full', 'Players in one room: %s at most', 'Игроков в одной комнате: не больше %s'),
            ('box_full', 'Items in the shoe box per night: %s at most', 'Предметов в коробке из-под обуви за ночь: не больше %s'),
            ('bucket_empty', 'The bucket is empty. It will be refilled by the next night', 'Ведро пусто. Оно наполнится к следующей ночи'),
            ('fort_space', 'There is not enough space above the clothes-peg', 'Над прищепкой недостаточно места'),
            ('fort_covered', 'These clothes-pegs are already covered with a blanket', 'Эти прищепки уже накрыты одеялом'),
            ('tent_space', 'A level area of 5x5 blocks with 3 blocks of free space above it is required', 'Нужна ровная площадка 5×5 блоков и 3 блока свободного места над ней'),
            ('bundle_of', 'This bundle belongs to %s. Only its owner can take it', 'Владелец узелка: %s. Забрать его может только владелец'),
            ('parcel_of', 'This parcel belongs to %s. Only its owner can take it', 'Владелец посылки: %s. Забрать её может только владелец'),
            ('no_rest', 'You can lie down only in the evening, before the room gets dark', 'Лечь можно только вечером, до наступления темноты'),
            ('rest_waits', 'Players in beds: %s/%s', 'Игроков в кроватях: %s/%s'),
            ('squad_full', 'Tin soldiers in your squad: %s at most', 'Оловянных солдатиков в отряде: не больше %s'),
            ('soldier_holds', 'The tin soldier stays here', 'Оловянный солдатик остаётся здесь'),
            ('soldier_follows', 'The tin soldier follows you', 'Оловянный солдатик следует за вами'),
            ('soldier_took_it', 'The tin soldier has blocked the hit. He will return in your next sleep', 'Оловянный солдатик принял удар на себя. Он вернётся в следующем сне'),
            ('train_key', 'A Clockwork Key is required', 'Нужен заводной ключ'),
            ('friend_wet', 'The drawing is wet. It will dry by the next night', 'Рисунок промок. Он высохнет к следующей ночи'),
            ('friend_wet_awake', 'The drawing is wet. It will dry by the morning', 'Рисунок промок. Он высохнет к утру'),
            ('one_friend', 'You already have a drawn friend', 'У вас уже есть нарисованный друг')]:
        t(S + k, en, ru)
        for said in (en, ru):
            if said.endswith('.') or _bed_re.search(r'\b(ты|тебя|тебе|тобой|твой|твоя|твоё|твои|твоего|твоей|твоих)\b', said.lower()): sys.exit('bed: not as the game would say it: ' + said)
    # what the captain says: he is somebody, and speaks to one as somebody would, but plainly
    for k, en, ru in [
            ('key', 'We found this key under the wardrobe. It winds up the toy train.', 'Этот ключ мы нашли под шкафом. Им заводят игрушечный поезд.'),
            ('buttons', 'The uniforms are missing buttons. Bring me %s.', 'На мундирах не хватает пуговиц. Принеси %s.'),
            ('cogs', 'The cannon needs cogwheels. Bring me %s.', 'Для пушки нужны шестерёнки. Принеси %s.'),
            ('springs', 'The soldiers need springs. Bring me %s.', 'Солдатикам нужны пружины. Принеси %s.'),
            ('coins', 'The squad needs its pay. Bring me %s coins.', 'Отряду нужно жалованье. Принеси %s монеты.'),
            ('cotton', 'The infirmary is out of cotton wool. Bring me %s.', 'В лазарете кончилась вата. Принеси %s.'),
            ('unsprung', 'Broken soldiers attack in the dark. Pull the springs out of %s of them tonight.', 'Сломанные солдатики нападают в темноте. Вынь этой ночью пружины у %s из них.'),
            ('dust', 'There is too much dust here. Destroy %s dust bunnies tonight.', 'Здесь слишком много пыли. Уничтожь этой ночью %s пыльников.'),
            ('calm', 'The child must stay calm until morning. Keep a light by the bed, make no noise and let nothing near it.', 'Ребёнок должен быть спокоен до утра. Держи у кровати свет, не шуми и никого к ней не подпускай.'),
            ('not_yet', '%s Done: %s/%s.', '%s Готово: %s/%s.'),
            ('done', 'Well done. Here are reinforcements for your squad, marbles and bricks.', 'Молодец. Вот пополнение в отряд, стеклянные шарики и кубики.'),
            ('rest_1', 'There are no more orders tonight. Come back on the next night.', 'На эту ночь приказов больше нет. Приходи следующей ночью.'),
            ('rest_2', 'In the light the monsters turn into things. Keep your flashlight ready.', 'На свету чудовища превращаются в вещи. Держи фонарик наготове.'),
            ('rest_3', 'Place your tin soldiers by the bed. They shoot at monsters.', 'Поставь своих солдатиков у кровати. Они стреляют по чудовищам.')]:
        t(S + 'captain.' + k, en, ru)
    for k, en, ru in [('thin', 'Thin line', 'Тонкая линия'), ('middle', 'Medium line', 'Средняя линия'), ('thick', 'Thick line', 'Толстая линия'), ('fill', 'Fill', 'Заливка'), ('undo', 'Undo', 'Отменить'),
                      ('clear', 'Clear the page', 'Очистить лист'), ('tear', 'Tear out the page', 'Вырвать лист')]:
        t(f'screen.{M}.bed_album.{k}', en, ru)

    # ---------------------------------------------------------------- what is heard
    for k, en, ru in [
            ('crawl', 'Someone creeps under the bed', 'Кто-то лезет под кровать'), ('stir', 'The child stirs', 'Ребёнок ворочается'), ('dawn', 'Morning comes', 'Наступает утро'), ('lamp_on', 'The ceiling lamp goes on', 'Загорается люстра'),
            ('child_cries', 'The child cries', 'Ребёнок плачет'), ('door_opens', 'The door opens a little', 'Приоткрывается дверь'), ('door_creaks', 'The door creaks', 'Скрипит дверь'), ('door_shuts', 'The door shuts', 'Закрывается дверь'),
            ('breath_in', 'The child breathes in', 'Вдох спящего'), ('breath_out', 'The child breathes out', 'Выдох спящего'), ('sigh', 'The child sighs', 'Вздох спящего'), ('floorboard', 'A floorboard creaks behind the door', 'За дверью скрипит половица'),
            ('car', 'A car goes by outside', 'За окном проезжает машина'), ('clock', 'The clock ticks', 'Тикают часы'), ('air_evening', 'Voices behind the door', 'Голоса за дверью'), ('air_night', 'The dark hums', 'Гудит темнота'),
            ('lullaby', 'The music box plays', 'Играет шкатулка'), ('lullaby_sour', 'The music box plays out of tune', 'Шкатулка фальшивит'), ('wind_up', 'A key turns', 'Поворачивается ключ'),
            ('pick', 'Something is picked up', 'Поднята вещь'), ('put', 'Something is laid down', 'Положена вещь'), ('mend', 'A stitch is made', 'Стежок'), ('mended', 'A toy is mended', 'Игрушка починена'),
            ('brick_on', 'A brick clicks on', 'Щёлкает кубик'), ('brick_off', 'A brick clicks off', 'Кубик отщёлкнут'), ('domino', 'A domino falls', 'Падает домино'), ('paper', 'Paper rustles', 'Шуршит бумага'),
            ('cloth', 'A blanket rustles', 'Шуршит одеяло'), ('bundle', 'A bundle is untied', 'Развязан узелок'), ('gift', 'A parcel is opened', 'Открыта посылка'), ('badge', 'A badge is earned', 'Получен значок'),
            ('torch_on', 'A flashlight clicks on', 'Щёлкает фонарик'), ('torch_off', 'A flashlight clicks off', 'Фонарик гаснет'), ('torch_dying', 'A flashlight fails', 'Фонарик садится'), ('yoyo', 'A yo-yo whirrs', 'Жужжит йо-йо'),
            ('sling_pull', 'A slingshot is drawn', 'Натягивается рогатка'), ('sling_shot', 'A slingshot snaps', 'Щёлкает рогатка'), ('marble', 'A marble knocks', 'Стукает шарик'), ('squirt', 'Water squirts', 'Брызжет вода'),
            ('splash', 'Water splashes', 'Плещет вода'), ('top_spin', 'A top hums', 'Гудит волчок'), ('top_fall', 'A top falls over', 'Падает волчок'), ('plane', 'A paper plane takes off', 'Взлетает самолётик'),
            ('car_wind', 'Clockwork is wound', 'Заводится пружина'), ('car_go', 'Clockwork whirrs', 'Стрекочет машинка'), ('bear', 'A bear growls', 'Ворчит медведь'), ('soldier_step', 'Tin steps', 'Шагает солдатик'),
            ('soldier_shot', 'A toy rifle pops', 'Хлопает ружьецо'), ('soldier_down', 'A tin soldier falls', 'Падает солдатик'), ('captain', 'A tin horn sounds', 'Трубит оловянный рожок'), ('train_go', 'The toy train rattles', 'Стучит игрушечный поезд'),
            ('train_whistle', 'The toy train whistles', 'Свистит игрушечный поезд'), ('crayon', 'A crayon scratches', 'Скребёт мелок'), ('rub', 'Something is rubbed out', 'Стирается рисунок'), ('giggle', 'Someone giggles', 'Кто-то хихикает'),
            ('hole_opens', 'A drawn hole opens', 'Открывается нарисованная дыра'), ('hole_shuts', 'A drawn hole shuts', 'Закрывается нарисованная дыра'), ('friend_rises', 'A drawing stands up', 'Рисунок встаёт с листа'),
            ('friend_wet', 'A drawing is washed away', 'Рисунок размывает вода'), ('dust_hop', 'Dust hops', 'Скачет пыльник'), ('dust_hurt', 'Dust sneezes', 'Чихает пыльник'), ('dust_gone', 'Dust falls apart', 'Пыльник рассыпается'),
            ('dust_merge', 'Dust rolls together', 'Пыльники слипаются'), ('sock_slide', 'Socks slither', 'Ползёт носочник'), ('sock_bite', 'Socks bite', 'Кусает носочник'), ('sock_sleep', 'A pair of socks falls asleep', 'Пара носков засыпает'),
            ('sock_hurt', 'Socks whimper', 'Скулит носочник'), ('broken_step', 'Broken clockwork steps', 'Шагает сломанный солдатик'), ('broken_stab', 'A bayonet thrusts', 'Колет штык'), ('broken_falls', 'A soldier falls apart', 'Солдатик разваливается'),
            ('branch_scratch', 'Branches scratch at the glass', 'Ветки скребут по стеклу'), ('branch_grab', 'A shadow is seized', 'Схвачена тень'), ('branch_burns', 'A shadow shrinks from light', 'Тень съёживается от света')]:
        t(f'subtitles.{M}.bed.{k}', en, ru)


bed_words()
