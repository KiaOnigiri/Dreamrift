# The deeds of the chapter of false awakenings: a tab of their own, which is not there till a coin has been laid under a pillow for the first time.
# The game fills it in from waking/WakingBook.java, once one has woken in earnest. Run from gen_data.py after data9.py.
def waking_deeds():
    never = {'done': {'trigger': 'minecraft:impossible'}}
    A_ = f'advancement.{M}.waking.'
    for did, parent, icon, frame, en, ru, den, dru in [
            ('root', None, 'waking_coin', 'task', 'A False Awakening', 'Ложное пробуждение', 'Lay the coin that stood on its edge under your pillow', 'Положи под подушку монету, которая стояла на ребре'),
            ('seen_through', 'root', mc('spyglass'), 'task', 'Something is not right', 'Что-то не так', 'See through a false morning', 'Распознай ложное утро'),
            ('day_off', 'seen_through', mc('egg'), 'task', 'The same minute', 'Одна и та же минута', 'Follow the one who slips, and look him in the face', 'Пойди за тем, кто сбился, и посмотри ему в лицо'),
            ('yesterday', 'day_off', mc('leather_boots'), 'task', 'After you', 'Только после вас', 'Go out of yesterday after yourself', 'Выйди из вчерашнего дня следом за собой'),
            ('inside_out', 'yesterday', mc('painting'), 'goal', 'Come home', 'Наконец дома', 'Go into your house from outside', 'Войди в свой дом снаружи внутрь'),
            ('twice', 'seen_through', mc('clock'), 'goal', 'And once more', 'И ещё раз', 'See through two false mornings in one night', 'Распознай два ложных утра за одну ночь'),
            ('keen', 'seen_through', mc('ender_eye'), 'goal', 'The attentive tenant', 'Внимательный жилец', 'Find twenty different small wrong things', 'Найди двадцать разных странностей'),
            ('keenest', 'keen', mc('ender_pearl'), 'challenge', 'Nothing is right', 'Здесь всё не так', 'Find forty different small wrong things', 'Найди сорок разных странностей'),
            ('check', 'seen_through', mc('lever'), 'task', 'Am I asleep?', 'Я сплю?', 'Learn a check in a false morning', 'Выучи проверку в ложном утре'),
            ('all_checks', 'check', mc('redstone_lamp'), 'goal', 'Quite sure', 'Точно сплю', 'Learn all five checks', 'Выучи все пять проверок'),
            ('lucid', 'check', mc('arrow'), 'task', 'Five seconds', 'Пять секунд', 'Make a dream stand still', 'Останови сон'),
            ('face', 'day_off', 'waking_face', 'task', 'Not me', 'Это не я', 'Throw the second face', 'Брось второе лицо'),
            ('met', 'root', mc('player_head'), 'task', 'Or is it me', 'Или всё-таки я', "Meet the one who lives instead of you on the Dream Eater's floor", 'Встреть у Пожирателя снов того, кто живёт вместо тебя')]:
        t(A_ + did + '.title', en, ru)
        t(A_ + did + '.desc', den, dru)
        d = {'display': {'icon': {'item': icon if ':' in icon else f'{M}:{icon}'}, 'title': {'translate': A_ + did + '.title'}, 'description': {'translate': A_ + did + '.desc'}, 'frame': frame,
                         'show_toast': did != 'root', 'announce_to_chat': frame == 'challenge', 'hidden': False}, 'criteria': never}
        if parent:
            d['parent'] = f'{M}:waking/{parent}'
        else:
            d['display']['background'] = f'{M}:textures/misc/waking_tab.png'
        w(f'{D}/{M}/advancements/waking/{did}.json', d)


waking_deeds()
