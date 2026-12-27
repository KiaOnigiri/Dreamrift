# The deeds of the room under the bed: a tab of their own, which is not there till one has crawled in for the first time. The game grants them from
# bed/night/BedLearn.java; none is earned by a trigger of its own. Run from gen_data.py after data9.py.
def bed_deeds():
    never = {'done': {'trigger': 'minecraft:impossible'}}
    A_ = f'advancement.{M}.bed.'
    for did, parent, icon, frame, en, ru, den, dru in [
            ('root', None, 'bed_flashlight', 'task', 'Under the bed', 'Под кроватью', 'Crawl under the bed in your dream', 'Пролезьте под кровать в своём сне'),
            ('finds', 'root', 'bed_button', 'task', 'Lost things', 'Потерянные вещи', 'Pick up any small item in the room under the bed', 'Подберите любой мелкий предмет в комнате под кроватью'),
            ('mending', 'finds', 'bed_thread', 'task', 'It only wants a button', 'Ей просто нужна пуговица', 'Obtain a broken toy or mend one', 'Получите сломанную игрушку или почините её'),
            ('toymaker', 'mending', 'bed_spring', 'goal', 'Toymaker', 'Игрушечный мастер', 'Mend all seven kinds of toys', 'Почините все семь видов игрушек'),
            ('flashlight', 'root', 'bed_flashlight', 'task', 'Stronger than a sword', 'Сильнее меча', 'Obtain a flashlight', 'Получите фонарик'),
            ('night_1', 'flashlight', 'bed_badge_1', 'goal', 'The first night', 'Первая ночь', 'Keep the child asleep until morning', 'Сохраните сон ребёнка до утра'),
            ('night_2', 'night_1', 'bed_badge_2', 'goal', 'The second night', 'Вторая ночь', 'Complete two nights in the room', 'Пройдите в комнате две ночи'),
            ('night_3', 'night_2', 'bed_badge_3', 'challenge', 'Not afraid of the dark', 'Не боюсь темноты', 'Complete three nights in the room', 'Пройдите в комнате три ночи'),
            ('night_4', 'night_3', 'bed_badge_4', 'goal', 'The fourth night', 'Четвёртая ночь', "Complete four nights in the room", 'Пройдите в комнате четыре ночи'),
            ('seamstress', 'night_3', 'bed_black_button', 'goal', 'An eye for a doll', 'Глаз для куклы', 'Give the doll without an eye a black button', 'Отдайте кукле без глаза чёрную пуговицу'),
            ('seamstress_mended', 'seamstress', 'bed_needle', 'task', 'As good as new', 'Как новенькая', 'Have the seamstress mend a worn toy', 'Почините изношенную игрушку у Портнихи'),
            ('seamstress_trade', 'seamstress', 'bed_scrap', 'task', 'Cash or buttons', 'Плачу пуговицами', 'Trade with the seamstress', 'Совершите обмен с Портнихой'),
            ('night_5', 'night_4', 'bed_badge_5', 'goal', 'The fifth night', 'Пятая ночь', 'Complete five nights in the room', 'Пройдите в комнате пять ночей'),
            ('moth_flame', 'night_4', 'bed_candle', 'task', 'Like a moth', 'Как мотылёк', 'Let a moth fly into the flame of a candle', 'Дождитесь, чтобы моль влетела в пламя свечи'),
            ('hamster', 'night_4', 'bed_seed', 'goal', 'So that is who scratched', 'Так вот кто скрёбся', 'Win over the hamster with sunflower seeds', 'Приручите хомяка семечками'),
            ('night_6', 'night_5', 'bed_badge_6', 'goal', 'The sixth night', 'Шестая ночь', 'Complete six nights in the room', 'Пройдите в комнате шесть ночей'),
            ('undressed', 'night_5', 'bed_wear_hat', 'challenge', 'It really was clothes', 'И правда одежда', 'Take all seven pieces of clothing off the one on the chair', 'Снимите с того, кто на стуле, все семь вещей'),
            ('bogey_laughed', 'night_6', 'bed_crayon_white', 'challenge', 'Not scary at all', 'Совсем не страшный', 'Make the bogeyman laugh', 'Рассмешите Буку'),
            ('night_7', 'bogey_laughed', 'bed_badge_7', 'challenge', 'The seventh night', 'Седьмая ночь', 'Complete seven nights in the room', 'Пройдите в комнате семь ночей'),
            ('went_out', 'night_3', 'bed_door_wax', 'task', 'A door out of here', 'Дверь отсюда', 'Leave a dream through a drawn door', 'Выйдите из сна через нарисованную дверь'),
            ('cried', 'flashlight', mc('ghast_tear'), 'task', 'It was not my fault', 'Это не я', 'Let the child wake up at night', 'Допустите, чтобы ребёнок проснулся ночью'),
            ('fort_built', 'root', 'bed_blanket', 'task', 'Whoever is inside does not count', 'Я в домике', 'Cover clothes-pegs with a patchwork blanket', 'Накройте прищепки лоскутным одеялом'),
            ('pair', 'flashlight', 'bed_sock', 'task', 'The other sock', 'Второй носок', 'Give a sock snake a sock of the same pattern', 'Отдайте носочнику носок с таким же узором'),
            ('unsprung', 'flashlight', 'bed_broken_soldier', 'task', 'At ease', 'Вольно', 'Pull the spring out of a broken soldier', 'Выньте пружину из сломанного солдатика'),
            ('captain', 'root', 'bed_key', 'task', 'One leg is enough', 'Хватит и одной ноги', 'Talk to the tin captain', 'Поговорите с оловянным капитаном'),
            ('order', 'captain', 'bed_soldier', 'task', 'Orders are orders', 'Приказ есть приказ', 'Complete an order of the tin captain', 'Выполните приказ оловянного капитана'),
            ('drew', 'root', 'bed_crayon_yellow', 'task', 'If I draw it, it is there', 'Нарисовал, значит есть', 'Draw something with a crayon', 'Нарисуйте что-нибудь мелком'),
            ('all_waxes', 'drew', 'bed_crayon_pink', 'goal', 'The whole box', 'Вся коробка', 'Draw with each of the eight crayons', 'Порисуйте каждым из восьми мелков'),
            ('friend', 'drew', 'bed_drawing', 'goal', 'A friend of paper', 'Бумажный друг', 'Place a drawing on the floor to bring it to life', 'Положите рисунок на пол, чтобы он ожил'),
            ('visited', 'night_7', 'bed_lost_space', 'task', "Somebody else's wardrobe", 'Чужой шкаф', "Enter another child's room through the back of the wardrobe", 'Попадите в чужую детскую через заднюю стенку шкафа'),
            ('errand', 'visited', 'bed_lost_dacha', 'task', 'One good turn', 'Услуга за услугу', "Bring a toy in another child's room what it has lost", 'Верните игрушке в чужой детской то, что она потеряла'),
            ('calmed', 'visited', 'bed_pillow', 'goal', 'Sleep tight', 'Спи спокойно', "Keep a child asleep until morning in another child's room", 'Сохраните сон ребёнка до утра в чужой детской'),
            ('all_rooms', 'calmed', 'bed_ship_bottle', 'challenge', 'Five times good night', 'Пять раз спокойной ночи', 'Keep a child asleep until morning in each of the five kinds of rooms', 'Сохраните сон ребёнка до утра в каждой из пяти чужих комнат'),
            ('all_stickers', 'calmed', 'bed_album', 'challenge', 'Not one missing', 'Все до одной', 'Collect all 24 stickers', 'Соберите все 24 наклейки'),
            ('read_1', 'night_3', mc('paper'), 'task', 'Edgeways', 'Бочком', 'Read the book that folds to the end', 'Дочитайте книгу-раскладушку до конца'),
            ('read_2', 'read_1', mc('oak_trapdoor'), 'task', 'Knock, knock', 'Тук-тук', 'Read the book with flaps to the end', 'Дочитайте книгу с окошками до конца'),
            ('read_3', 'read_2', 'bed_book_wax', 'task', 'In colour', 'Теперь в цвете', 'Read the book to colour in to the end', 'Дочитайте книгу-раскраску до конца'),
            ('read_all', 'read_3', 'bed_mark', 'goal', 'Well read', 'Начитанность', 'Read all three books to the end', 'Дочитайте до конца все три книги'),
            ('read_aloud', 'read_1', 'bed_page', 'task', 'Just one more page', 'Ещё одну страничку', 'Read a book page aloud by a sleeping child', 'Прочитайте книжную страницу вслух у кровати спящего ребёнка')]:
        t(A_ + did + '.title', en, ru)
        t(A_ + did + '.desc', den, dru)
        d = {'display': {'icon': {'item': icon if ':' in icon else f'{M}:{icon}'}, 'title': {'translate': A_ + did + '.title'}, 'description': {'translate': A_ + did + '.desc'}, 'frame': frame,
                         # (nothing of it goes into the chat; and only what was hard to do is shown in the corner)
                         'show_toast': frame != 'task', 'announce_to_chat': False, 'hidden': False}, 'criteria': never}
        if parent:
            d['parent'] = f'{M}:bed/{parent}'
        else:
            d['display']['background'] = f'{M}:textures/block/bed_wallpaper_plain.png'
        w(f'{D}/{M}/advancements/bed/{did}.json', d)


bed_deeds()
