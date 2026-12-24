# The deeds of the room under the bed: a tab of their own, which is not there till one has crawled in for the first time. The game grants them from
# bed/night/BedLearn.java; none is earned by a trigger of its own. Run from gen_data.py after data9.py.
def bed_deeds():
    never = {'done': {'trigger': 'minecraft:impossible'}}
    A_ = f'advancement.{M}.bed.'
    for did, parent, icon, frame, en, ru, den, dru in [
            ('root', None, 'bed_flashlight', 'task', 'Under the bed', 'Под кроватью', 'Crawl under the bed of your dream and come out on the other side', 'Пролезь под кровать в своём сне и вылези с другой стороны'),
            ('finds', 'root', 'bed_button', 'task', 'Lost things', 'Потерянные вещи', 'Pick up something small in the room', 'Подбери в комнате какую-нибудь мелочь'),
            ('mending', 'finds', 'bed_thread', 'task', 'It only wants a button', 'Ей просто нужна пуговица', 'Mend a toy on the pincushion, or find a broken one', 'Найди сломанную игрушку или почини её на игольнице'),
            ('toymaker', 'mending', 'bed_spring', 'goal', 'Toymaker', 'Игрушечный мастер', 'Mend every kind of toy at least once', 'Почини хотя бы раз каждую из игрушек'),
            ('flashlight', 'root', 'bed_flashlight', 'task', 'Stronger than a sword', 'Сильнее меча', 'Pick up the flashlight', 'Подбери фонарик'),
            ('night_1', 'flashlight', 'bed_badge_1', 'goal', 'The first night', 'Первая ночь', 'Watch over the child till morning', 'Сбереги сон ребёнка до утра'),
            ('night_2', 'night_1', 'bed_badge_2', 'goal', 'The second night', 'Вторая ночь', 'And once more', 'И ещё раз'),
            ('night_3', 'night_2', 'bed_badge_3', 'challenge', 'Not afraid of the dark', 'Не боюсь темноты', 'Watch three nights through', 'Переживи три ночи'),
            ('went_out', 'night_3', 'bed_door_wax', 'task', 'A door out of here', 'Дверь отсюда', 'Leave a dream by a door you have drawn', 'Уйди из сна через нарисованную дверь'),
            ('cried', 'flashlight', mc('ghast_tear'), 'task', 'It was not my fault', 'Это не я', 'Let the child wake and cry', 'Не уследи, и ребёнок проснётся'),
            ('fort_built', 'root', 'bed_blanket', 'task', 'Whoever is inside does not count', 'Я в домике', 'Throw a blanket over clothes-pegs', 'Набрось одеяло на прищепки'),
            ('pair', 'flashlight', 'bed_sock', 'task', 'The other sock', 'Второй носок', 'Give the snake of socks the one it is looking for', 'Верни носочнику его пару'),
            ('unsprung', 'flashlight', 'bed_broken_soldier', 'task', 'At ease', 'Вольно', 'Pull the spring out of the back of a broken soldier', 'Вынь пружину из спины сломанного солдатика'),
            ('captain', 'root', 'bed_key', 'task', 'One leg is enough', 'Хватит и одной ноги', 'Speak to the tin captain', 'Поговори с оловянным капитаном'),
            ('order', 'captain', 'bed_soldier', 'task', 'Orders are orders', 'Приказ есть приказ', 'Carry out an order of the captain', 'Выполни приказ капитана'),
            ('drew', 'root', 'bed_crayon_yellow', 'task', 'If I draw it, it is there', 'Нарисовал, значит есть', 'Draw something with a crayon', 'Нарисуй что-нибудь мелком'),
            ('all_waxes', 'drew', 'bed_crayon_pink', 'goal', 'The whole box', 'Вся коробка', 'Draw with each of the eight crayons', 'Порисуй каждым из восьми мелков'),
            ('friend', 'drew', 'bed_drawing', 'goal', 'A friend of paper', 'Бумажный друг', 'Draw somebody and let them stand up', 'Нарисуй кого-нибудь и дай ему встать')]:
        t(A_ + did + '.title', en, ru)
        t(A_ + did + '.desc', den, dru)
        d = {'display': {'icon': {'item': icon if ':' in icon else f'{M}:{icon}'}, 'title': {'translate': A_ + did + '.title'}, 'description': {'translate': A_ + did + '.desc'}, 'frame': frame,
                         'show_toast': did != 'root', 'announce_to_chat': frame == 'challenge', 'hidden': False}, 'criteria': never}
        if parent:
            d['parent'] = f'{M}:bed/{parent}'
        else:
            d['display']['background'] = f'{M}:textures/block/bed_wallpaper_plain.png'
        w(f'{D}/{M}/advancements/bed/{did}.json', d)


bed_deeds()
