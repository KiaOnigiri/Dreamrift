# The deeds of the chapter of false awakenings: a tab of their own, which is not there till a coin has been laid under a pillow for the first time.
# The game fills it in from waking/WakingBook.java, once one has woken in earnest. Run from gen_data.py after data9.py.
def waking_deeds():
    never = {'done': {'trigger': 'minecraft:impossible'}}
    A_ = f'advancement.{M}.waking.'
    for did, parent, icon, frame, en, ru, den, dru in [
            ('root', None, 'waking_coin', 'task', 'A False Awakening', 'Ложное пробуждение', 'Put the Coin on Its Edge under the pillow of a bed with a headboard', 'Положите монету на ребре под подушку кровати с изголовьем'),
            ('seen_through', 'root', mc('spyglass'), 'task', 'Something is not right', 'Что-то не так', 'See through a false morning', 'Распознайте ложное утро'),
            ('day_off', 'seen_through', mc('egg'), 'task', 'The same minute', 'Одна и та же минута', 'Find the Double among the villagers and animals and follow him behind the house', 'Найдите Двойника среди крестьян и животных и дойдите за ним до задней стены дома'),
            ('yesterday', 'day_off', mc('leather_boots'), 'task', 'After you', 'Только после вас', 'Leave the house after the Double without being seen', 'Выйдите из дома вслед за Двойником, не попавшись ему на глаза'),
            ('inside_out', 'yesterday', mc('painting'), 'goal', 'Come home', 'Наконец дома', 'Find your house in the halls and go inside', 'Найдите в залах свой дом и войдите в него'),
            ('nobody', 'inside_out', mc('white_wool'), 'task', 'Do not look round', 'Не оборачивайся', 'Look your house into being, all the way to the bed', 'Осмотрите пустой дом до самой кровати'),
            ('eyes', 'nobody', 'waking_key', 'goal', 'A clever paw', 'Ловкость лап', 'Steal the key from the Double and get out', 'Стащите ключ у Двойника и выйдите с ним наружу'),
            ('table', 'eyes', mc('bowl'), 'goal', 'Agreed', 'Договорились', 'Come to terms with the Double', 'Договоритесь с Двойником'),
            ('all_nine', 'table', mc('writable_book'), 'challenge', 'Who knows you best', 'Кто знает тебя лучше', 'Answer all nine questions of the Double correctly', 'Ответьте верно на все девять вопросов Двойника'),
            ('guard', 'table', mc('shield'), 'task', 'Somebody is awake', 'Кто-то не спит', 'Sleep through a fight of the Guard by your bed', 'Проспите бой Сторожа у своей кровати'),
            ('errands', 'guard', mc('iron_hoe'), 'goal', 'In good hands', 'В хороших руках', 'Have each of the five errands carried out', 'Дождитесь выполнения каждого из пяти поручений'),
            ('not_the_one', 'seen_through', 'dream_spindle', 'goal', 'Not the one', 'Не тот', 'Tell a false friend from the real one in a false morning', 'Отличите в ложном утре подменного друга от настоящего'),
            ('twice', 'seen_through', mc('clock'), 'goal', 'And once more', 'И ещё раз', 'See through two false mornings in one night', 'Распознайте два ложных утра за одну ночь'),
            ('keen', 'seen_through', mc('ender_eye'), 'goal', 'The attentive tenant', 'Внимательный жилец', 'Find 20 different oddities', 'Найдите 20 разных странностей'),
            ('keenest', 'keen', mc('ender_pearl'), 'challenge', 'Nothing is right', 'Здесь всё не так', 'Find 40 different oddities', 'Найдите 40 разных странностей'),
            ('check', 'seen_through', mc('lever'), 'task', 'Am I asleep?', 'Я сплю?', 'Learn one of the five checks in a false morning', 'Выучите одну из пяти проверок в ложном утре'),
            ('all_checks', 'check', mc('redstone_lamp'), 'goal', 'Quite sure', 'Точно сплю', 'Learn all five checks', 'Выучите все пять проверок'),
            ('lucid', 'check', mc('arrow'), 'task', 'Five seconds', 'Пять секунд', 'Use a lucid moment', 'Используйте осознанный миг'),
            ('face', 'day_off', 'waking_face', 'task', 'Not me', 'Это не я', 'Throw the Second Face', 'Бросьте Второе лицо'),
            ('met', 'root', mc('player_head'), 'task', 'Or is it me', 'Или всё-таки я', "Meet the Double in the arena of the Eater of Dreams", 'Встретьте Двойника на арене Пожирателя снов')]:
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
