# The deeds of the quiet hour: a tab of their own, which is not there till one has nodded off on a watchman's chair for the first time. The game grants them from quiet/QuietLearn.java; none is earned by a trigger of its own.
# Run from gen_data.py after data9.py.
exec(open(os.path.join(os.path.dirname(os.path.abspath(__file__)), 'quiet2_deeds.py'), encoding='utf-8').read())      # those of its second part
def quiet_deeds():
    never = {'done': {'trigger': 'minecraft:impossible'}}
    A_ = f'advancement.{M}.quiet.'
    for did, parent, icon, frame, en, ru, den, dru in [
            ('root', None, 'quiet_chair', 'task', 'The Quiet Hour', 'Тихий час', "Nod off on a watchman's chair", 'Задремлите на стуле дежурного'),
            ('cradle', 'root', 'quiet_rattle', 'goal', 'Hush-a-Bye', 'Баю-бай', 'Watch over a sleeping child until its night is over', 'Досидите до конца ночь младенца'),
            ('tucked', 'root', mc('white_wool'), 'task', 'Tucked In', 'Подоткнуть одеяло', 'Draw up the blanket of a sleeper', 'Поправьте спящему одеяло'),
            ('shut', 'tucked', mc('oak_door'), 'task', 'Shut the Door, Will You', 'Закройте дверь, дует', 'Have a draught go away with nothing', 'Оставьте сквозняк за закрытой дверью ни с чем'),
            ('unravel', 'tucked', mc('string'), 'task', 'Train of Thought', 'Потерял нить', 'Unravel a thought to its end', 'Размотайте мысль до конца'),
            ('cat', 'unravel', mc('cod'), 'task', 'Zoomies', 'Тыгыдык', 'Pet the cat at four in the morning', 'Погладьте кота в четыре утра'),
            ('smother', 'cat', 'alarm_clock', 'task', 'Five More Minutes', 'Ещё пять минут', 'Smother an alarm clock with a pillow', 'Накройте будильник подушкой'),
            ('four', 'root', mc('lantern'), 'goal', 'The Night Crew', 'Ночная бригада', 'Keep a watch with three friends', 'Заступите на дежурство вчетвером'),
            ('hour', 'root', 'quiet_silver_hour', 'task', 'Paid by the Hour', 'Почасовая оплата', 'Earn a silver hour', 'Получите серебряный час'),
            ('watchman', 'hour', 'quiet_night_light', 'task', "All Is Well", 'Всё спокойно', 'Trade with the Night Watchman', 'Совершите обмен с Ночным смотрителем'),
            ('thrower', 'watchman', 'quiet_pillow_thrower', 'task', 'Down Artillery', 'Пуховая артиллерия', 'Obtain a pillow thrower', 'Получите подушкомёт'),
            ('roof', 'thrower', mc('feather'), 'goal', 'Through the Roof', 'Выше крыши', 'Have a pillow thrower fling you into the air', 'Взлетите с помощью подушкомёта'),
            ('box', 'watchman', 'quiet_lullaby_box', 'task', 'Sleep, Monsters, Sleep', 'Спят усталые чудища', 'Put a foe to sleep with a lullaby box', 'Усыпите врага шкатулкой-колыбельницей'),
            ('rested', 'cradle', mc('blue_bed'), 'goal', 'Slept Like a Log', 'Как убитый', 'Watch over somebody who sleeps badly until morning', 'Досидите до утра у того, кто плохо спит'),
            ('smith', 'rested', 'quiet_felt_soles', 'task', 'Between Two Snores', 'В паузах между храпом', 'Watch over a sleeping smith until morning', 'Досидите до утра у спящего кузнеца'),
            ('catnap', 'rested', 'quiet_cat_cushion', 'task', 'Catnap', 'Кошачий сон', 'Watch over a sleeping cat until morning', 'Досидите до утра у спящего кота'),
            ('watch_cat', 'catnap', mc('string'), 'task', 'At Its Post', 'На посту', 'Send your cat on duty', 'Отправьте своего кота на дежурство'),
            ('candle', 'cradle', 'quiet_unfading_candle', 'goal', 'Burn, Burn Bright', 'Гори, гори ясно', 'Bring a candle through until morning', 'Доведите свечу до утра'),
            ('garden', 'cradle', mc('carrot'), 'goal', 'As You Sow', 'Что посеешь', 'Save a bed of plants until morning', 'Сохраните грядку до утра'),
            ('garden_all', 'garden', mc('golden_carrot'), 'challenge', 'Leaf for Leaf', 'Всё до листика', 'Bring at least twelve plants through until morning untouched', 'Сохраните до утра не меньше двенадцати растений, ни одного не надкусанного'),
            ('snail', 'garden', mc('brick'), 'task', 'House and All', 'С вещами на выход', 'Throw a snail off the island', 'Сбросьте улитку с острова'),
            ('watch', 'cradle', mc('clock'), 'goal', 'Till Six in the Morning', 'До шести утра', 'Stand a whole night', 'Выдержите полную ночь'),
            ('calm', 'watch', 'quiet_pillow', 'challenge', 'Never Once Stirred', 'И ухом не повёл', 'Stand a whole night without the sleeper ever being near to waking', 'Выдержите полную ночь, ни разу не подпустив спящего к пробуждению'),
            ('cockerel', 'watch', 'cockerel_trophy', 'challenge', 'The Early Bird', 'Кто рано встаёт', 'Defeat the First Cockerel', 'Одолейте Первого петуха'),
            ('cock_pillow', 'cockerel', 'quiet_pillow', 'task', 'Put a Sock in It', 'Прикрой клюв', 'Stop a crow with a pillow', 'Заткните Первому петуху клюв подушкой'),
            ('cock_thread', 'cockerel', 'dream_thread', 'task', 'On a Short Lead', 'На коротком поводке', 'Pull the First Cockerel off the roof by a thread', 'Стащите Первого петуха с крыши за нить'),
            ('cock_cloth', 'cockerel', mc('red_carpet'), 'task', 'Lights Out', 'Уже ночь', "Throw a carpet over the First Cockerel's head", 'Накиньте Первому петуху ковёр на голову'),
            ('silent', 'cockerel', mc('sculk'), 'challenge', 'Not a Single Crow', 'Ни одного кукареку', 'Defeat the First Cockerel before he has crowed once', 'Одолейте Первого петуха, не дав ему прокричать ни разу'),
            ('egg', 'cockerel', 'quiet_egg', 'task', 'There Is No Such Thing', 'Небывалое бывает', 'Obtain an egg out of a dream', 'Получите яйцо из сна'),
            ('chick', 'egg', mc('wheat_seeds'), 'goal', 'At First Light', 'С первыми лучами', 'Hatch a dawn chick', 'Высидите рассветного цыплёнка'),
            ('chill', 'egg', mc('light_blue_carpet'), 'task', 'Are You Warm Enough', 'Тепло ли тебе', "Put a carpet about the Chill's shoulders", 'Накиньте ковёр на плечи Холоду'),
            ('ten', 'watch', mc('candle'), 'goal', 'Old Acquaintance', 'Старые знакомые', 'Stand ten watches', 'Выдержите десять дежурств'),
            ('thirty', 'ten', mc('soul_lantern'), 'goal', 'The Graveyard Shift', 'Ночная смена', 'Stand thirty watches', 'Выдержите тридцать дежурств'),
            ('hundred', 'thirty', 'quiet_folding_chair', 'challenge', 'A Hundred Nights', 'Сто ночей', 'Stand a hundred watches', 'Выдержите сто дежурств')] + QUIET2_DEEDS:
        t(A_ + did + '.title', en, ru)
        t(A_ + did + '.desc', den, dru)
        d = {'display': {'icon': {'item': icon if ':' in icon else f'{M}:{icon}'}, 'title': {'translate': A_ + did + '.title'}, 'description': {'translate': A_ + did + '.desc'}, 'frame': frame,
                         # (nothing of it goes into the chat; and only what was hard to do is shown in the corner)
                         'show_toast': frame != 'task', 'announce_to_chat': False, 'hidden': False}, 'criteria': never}
        if parent:
            d['parent'] = f'{M}:quiet/{parent}'
        else:
            d['display']['background'] = f'{M}:textures/misc/quiet_tab.png'
        w(f'{D}/{M}/advancements/quiet/{did}.json', d)


quiet_deeds()
