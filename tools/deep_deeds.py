# The deeds of the deep: a tab of their own, which is not there till one has gone down for the first time. The game grants them from deep/DeepDeeds.java; none is
# earned by a trigger of its own. Run from gen_data.py after data9.py.
def deep_deeds():
    never = {'done': {'trigger': 'minecraft:impossible'}}
    A_ = f'advancement.{M}.deep.'
    for did, parent, icon, frame, en, ru, den, dru in [
            ('root', None, 'deep_buoy', 'task', 'Deep Sleep', 'Глубокий сон', 'Walk the stream that runs down to its end', 'Пройди до конца рукав, который течёт вниз'),
            ('photo', 'root', 'deep_camera', 'task', 'So as not to forget', 'Чтобы не забыть', 'Take a photograph', 'Сделай снимок'),
            ('stranger', 'photo', 'deep_photo', 'task', 'One too many', 'Лишний', 'Find somebody in a photograph who was not there', 'Найди на снимке того, кого там не было'),
            ('bell', 'root', 'deep_porthole', 'task', 'Four seats', 'Четыре места', 'Sit down in the diving bell', 'Сядь в водолазный колокол'),
            ('part', 'bell', 'deep_brass', 'task', 'Rivet by rivet', 'Заклёпка за заклёпкой', 'Have the ferrywoman rivet something to the bell', 'Пусть Паромщица приклепает что-нибудь к колоколу'),
            ('forgot', 'bell', 'deep_pearl', 'task', 'And who am I?', 'А я кто?', 'Let the water take the last of your memory', 'Отдай воде последнее, что помнишь'),
            ('bundle', 'forgot', 'deep_silt', 'task', 'Somebody was here', 'Здесь кто-то был', 'Pick up a bundle left on the bottom', 'Подбери узел, оставленный на дне'),
            ('layer_0', 'bell', 'deep_grass', 'task', 'Under the blanket', 'Под одеялом', 'Swim out of the bell into the Twilight', 'Выплыви из колокола в Сумерки'),
            ('quiet', 'layer_0', 'deep_lamp', 'task', 'Hush', 'Тише', 'Make no stir, and let a lamplighter light your way', 'Не шуми, и пусть светильница посветит тебе в пути'),
            ('name_back', 'layer_0', 'deep_net', 'task', 'On the tip of the tongue', 'Вертится на языке', 'Catch the name that letter fish have eaten', 'Поймай имя, которое откусили рыбы-буквы'),
            ('dome', 'layer_0', 'deep_dome', 'task', 'Home is where the air is', 'Дом там, где воздух', 'Set down a dome on the bottom', 'Поставь на дне купол'),
            ('gift_0', 'layer_0', 'deep_her_umbrella', 'goal', 'It never rains here', 'Дождя здесь не бывает', 'Bring the ferrywoman her umbrella', 'Верни Паромщице её зонт'),
            ('layer_1', 'gift_0', 'deep_window', 'task', 'The tea is still warm', 'Чай ещё тёплый', 'Go out onto the Street that is on no map', 'Выйди на Улицу, которой нет на карте'),
            ('gift_1', 'layer_1', 'deep_tag', 'goal', 'What shall I call you?', 'Как тебя зовут?', 'Give a name to a diver who has lost his', 'Дай имя водолазу, который потерял своё'),
            ('named', 'gift_1', 'deep_suit_boots', 'goal', 'Roll call', 'Перекличка', 'Give all four divers of the Street a name', 'Дай имена всем четверым водолазам Улицы'),
            ('suit', 'named', 'deep_suit_helmet', 'goal', 'Dressed for the depth', 'Одет по глубине', 'Put on the whole diving suit', 'Надень костюм водолаза целиком'),
            ('arm', 'gift_1', 'deep_ship_bell', 'task', 'A long arm', 'Длинная рука', 'Lift with the arm of the bell what hands cannot', 'Подними рукой колокола то, чего не поднять руками'),
            ('last_note', 'layer_1', 'deep_piano', 'goal', 'The last note', 'Последняя нота', 'Finish the tune that breaks off when somebody looks', 'Доиграй мелодию, которая обрывается, стоит посмотреть'),
            ('layer_2', 'gift_1', mc('bone_block'), 'task', 'Where whales lie down', 'Где ложатся киты', 'Go out among the bones of the Graveyard', 'Выйди к костям Кладбища китов'),
            ('gift_2', 'layer_2', 'deep_whale_shell', 'challenge', 'It remembered', 'Он вспомнил', 'Wake the song of the fallen whale', 'Разбуди песню Падшего кита'),
            ('song', 'gift_2', 'deep_whale_shell', 'task', 'A song to take along', 'Песня с собой', 'Blow into the whale shell', 'Подуй в китовую раковину'),
            ('chain_end', 'layer_2', 'deep_chain', 'goal', 'The chain goes on', 'Цепь идёт дальше', 'Take the bell as deep as it will go', 'Опусти колокол так глубоко, как он пойдёт')]:
        t(A_ + did + '.title', en, ru)
        t(A_ + did + '.desc', den, dru)
        d = {'display': {'icon': {'item': icon if ':' in icon else f'{M}:{icon}'}, 'title': {'translate': A_ + did + '.title'}, 'description': {'translate': A_ + did + '.desc'}, 'frame': frame,
                         'show_toast': did != 'root', 'announce_to_chat': frame == 'challenge', 'hidden': did == 'stranger'}, 'criteria': never}
        if parent:
            d['parent'] = f'{M}:deep/{parent}'
        else:
            d['display']['background'] = f'{M}:textures/block/deep_copper_plating.png'
        w(f'{D}/{M}/advancements/deep/{did}.json', d)


deep_deeds()
