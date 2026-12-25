# «Under the bed»: every word of the chapter but those of the book (bed_book.py), in both languages. Run from gen_data.py after the last lang*.py.
import re as _bed_re
def bed_words():
    I, B, E, S = f'item.{M}.bed_', f'block.{M}.bed_', f'entity.{M}.bed_', f'message.{M}.bed.'
    t(f'itemGroup.{M}.bed', 'Dreamrift: Under the Bed', 'Разлом снов: под кроватью')
    t(f'command.{M}.bed.on', 'Under the Bed is now enabled', '«Под кроватью» включено')
    t(f'command.{M}.bed.off', 'Under the Bed is now disabled', '«Под кроватью» отключено')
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
            ('tent_space', 'Requires a level 5x5 area with 3 blocks of free space above it', 'Нужна ровная площадка 5×5 и 3 блока свободного места над ней'),
            ('bundle_of', 'This bundle belongs to %s. Only its owner can take it', 'Владелец узелка: %s. Забрать его может только владелец'),
            ('parcel_of', 'This parcel belongs to %s. Only its owner can take it', 'Владелец посылки: %s. Забрать её может только владелец'),
            ('no_rest', 'You can lie down only in the evening, before the room gets dark', 'Лечь можно только вечером, до наступления темноты'),
            ('rest_waits', 'Players in beds: %s/%s', 'Игроков в кроватях: %s/%s'),
            ('squad_full', 'Tin soldiers in your squad: %s at most', 'Оловянных солдатиков в отряде: не больше %s'),
            ('soldier_holds', 'The tin soldier stays here', 'Оловянный солдатик остаётся здесь'),
            ('soldier_follows', 'The tin soldier follows you', 'Оловянный солдатик следует за вами'),
            ('soldier_took_it', 'The tin soldier blocked the hit. He returns in your next sleep', 'Оловянный солдатик принял удар. Он вернётся в следующем сне'),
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
            ('cups', "The infirmary has nothing to drink from. Bring me %s china cups from the doll's house.", 'В лазарете не из чего пить. Принеси из кукольного дома %s чашки.'),
            ('fur', 'The sentries are cold at night. Bring me %s tufts of fur from the wardrobe.', 'Часовые мёрзнут по ночам. Принеси из шкафа %s клока меха.'),
            ('moths', 'Moths are eating our flags. Destroy %s of them tonight.', 'Моль ест наши знамёна. Уничтожь этой ночью %s штуки.'),
            ('basket', 'The one on the chair gets up at night. Put %s pieces of his clothing into the laundry basket tonight.', 'Тот, кто на стуле, встаёт по ночам. Убери этой ночью в корзину для белья %s его вещи.'),
            ('not_yet', '%s Done: %s/%s.', '%s Готово: %s/%s.'),
            ('done', 'Well done. Here are reinforcements for your squad, marbles and bricks.', 'Молодец. Вот пополнение в отряд, стеклянные шарики и кубики.'),
            ('rest_1', 'There are no more orders tonight. Come back on the next night.', 'На эту ночь приказов больше нет. Приходи следующей ночью.'),
            ('rest_2', 'In the light the monsters turn into things. Keep your flashlight ready.', 'На свету чудовища превращаются в вещи. Держи фонарик наготове.'),
            ('rest_3', 'Place your tin soldiers by the bed. They shoot at monsters.', 'Поставь своих солдатиков у кровати. Они стреляют по чудовищам.')]:
        t(S + 'captain.' + k, en, ru)
    for k, en, ru in [('thin', 'Thin line', 'Тонкая линия'), ('middle', 'Medium line', 'Средняя линия'), ('thick', 'Thick line', 'Толстая линия'), ('fill', 'Fill', 'Заливка'), ('undo', 'Undo', 'Отменить'),
                      ('clear', 'Clear the page', 'Очистить лист'), ('tear', 'Tear out the page', 'Вырвать лист')]:
        t(f'screen.{M}.bed_album.{k}', en, ru)

    # ---------------------------------------------------------------- what is heard: said as the game says it, who and what they do
    for line in '''
crawl | Player crawls | Игрок ползёт
stir | Child stirs | Ребёнок ворочается
dawn | Morning comes | Утро наступает
lamp_on | Ceiling lamp turns on | Люстра загорается
child_cries | Child cries | Ребёнок плачет
door_opens | Door opens | Дверь открывается
door_creaks | Door creaks | Дверь скрипит
door_shuts | Door closes | Дверь закрывается
breath_in | Child breathes in | Ребёнок вдыхает
breath_out | Child breathes out | Ребёнок выдыхает
sigh | Child sighs | Ребёнок вздыхает
floorboard | Floorboard creaks | Половица скрипит
car | Car passes by | Машина проезжает
clock | Clock ticks | Часы тикают
evening_far | Noise behind the door | Шум за дверью
night_far | Noise in the night | Ночной шум
lullaby | Music box plays | Шкатулка играет
lullaby_sour | Music box plays out of tune | Шкатулка фальшивит
wind_up | Key turns | Ключ поворачивается
pick | Item picked up | Предмет подобран
put | Item placed | Предмет положен
mend | Stitching | Шитьё
mended | Toy mended | Игрушка починена
brick_on | Toy brick clicks | Кубик защёлкнут
brick_off | Toy brick detached | Кубик отсоединён
domino | Domino falls | Домино падает
paper | Paper rustles | Бумага шуршит
cloth | Blanket rustles | Одеяло шуршит
bundle | Bundle untied | Узелок развязан
gift | Parcel opened | Посылка открыта
badge | Badge received | Значок получен
torch_on | Flashlight turns on | Фонарик включается
torch_off | Flashlight turns off | Фонарик выключается
torch_dying | Flashlight runs out | Фонарик разряжается
yoyo | Yo-yo whirrs | Йо-йо жужжит
sling_pull | Slingshot stretches | Рогатка натягивается
sling_shot | Slingshot fires | Выстрел из рогатки
marble | Marble hits | Удар шарика
squirt | Water Pistol squirts | Водяной пистолет брызгает
splash | Splashing | Всплеск
top_spin | Spinning Top hums | Волчок гудит
top_fall | Spinning Top falls | Волчок падает
plane | Paper Plane takes off | Бумажный самолётик взлетает
car_wind | Spring winds up | Пружина заводится
car_go | Clockwork Car whirrs | Заводная машинка стрекочет
bear | Plush Bear growls | Плюшевый медведь рычит
bear_hurt | Plush Bear hurts | Плюшевый медведь ранен
bear_gone | Plush Bear dies | Плюшевый медведь погибает
soldier_step | Tin Soldier steps | Шаги оловянного солдатика
soldier_shot | Tin Soldier shoots | Оловянный солдатик выстрелил
soldier_hurt | Tin Soldier hurts | Оловянный солдатик ранен
soldier_down | Tin Soldier dies | Оловянный солдатик погибает
captain | Tin horn plays | Оловянный рожок трубит
train_go | Toy Train rolls | Игрушечный поезд едет
train_whistle | Toy Train whistles | Игрушечный поезд свистит
crayon | Crayon scratches | Мелок скребёт
rub | Drawing erased | Рисунок стёрт
giggle | Giggling | Хихиканье
hole_opens | Drawn hole opens | Нарисованная дыра открывается
hole_shuts | Drawn hole closes | Нарисованная дыра закрывается
friend_rises | Drawing comes to life | Рисунок оживает
friend_wet | Drawing washed away | Рисунок размыт
friend_hurt | Drawn Friend hurts | Нарисованный друг ранен
friend_gone | Drawn Friend dies | Нарисованный друг погибает
dust_idle | Dust Bunny sniffles | Пыльник сопит
dust_hop | Dust Bunny hops | Пыльник прыгает
dust_hurt | Dust Bunny hurts | Пыльник ранен
dust_gone | Dust Bunny dies | Пыльник погибает
dust_merge | Dust Bunnies merge | Пыльники слипаются
sock_idle | Sock Snake hisses | Носочник шипит
sock_slide | Sock Snake slithers | Носочник ползёт
sock_bite | Sock Snake bites | Носочник кусает
sock_sleep | Sock Snake falls asleep | Носочник засыпает
sock_no | Sock Snake whimpers | Носочник скулит
sock_hurt | Sock Snake hurts | Носочник ранен
sock_gone | Sock Snake dies | Носочник погибает
broken_idle | Broken Soldier creaks | Сломанный солдатик скрипит
broken_step | Broken Soldier steps | Шаги сломанного солдатика
broken_stab | Broken Soldier attacks | Сломанный солдатик атакует
broken_hurt | Broken Soldier hurts | Сломанный солдатик ранен
broken_falls | Broken Soldier dies | Сломанный солдатик погибает
branch_scratch | Branches scratch | Ветки скребут
branch_grab | Shadow of the Branches grabs | Тень веток хватает
branch_burns | Shadow of the Branches fades | Тень веток тает
'''.strip().split('\n'):
        k, en, ru = line.split(' | ')
        t(f'subtitles.{M}.bed.{k}', en, ru)


bed_words()
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'bed_lang2.py'), encoding='utf-8').read())
