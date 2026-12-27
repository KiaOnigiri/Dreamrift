# The words of the last stage of deep sleep: the sea under the sea, the one who sleeps, the one who does not, true names, a word in his ear. Run at the end of deep2_lang.py; the same voice.
for _k, _en, _ru in [
        ('drift', 'Packed Letters', 'Слежавшиеся письма'), ('drift_layer', 'Fallen Letters', 'Опавшие письма'), ('paper_ice', 'Paper Ice', 'Бумажный лёд'), ('paper_leaves', 'Envelope Leaves', 'Листва из конвертов'),
        ('envelope', 'Letter without a Name', 'Письмо без имени'), ('mailbox', 'Mailbox', 'Почтовый ящик'), ('skin', "Sleeper's Skin", 'Кожа Спящего'), ('linen', 'Bed Linen', 'Постельное полотно'), ('flannel', 'Flannel', 'Фланель'),
        ('hair', "Sleeper's Hair", 'Волосы Спящего'), ('stitch', 'Knitted Patch', 'Вязаный лоскут'), ('piping', 'Golden Cord', 'Золотой шнур'), ('bears', 'Invisible Support', 'Невидимая опора'), ('lullaby_bell', 'Lullaby Bell', 'Колокол колыбельной'),
        ('folded', 'Folded Insomnia', 'Сложенная Бессонница')]:
    t(f'block.{M}.deep_{_k}', _en, _ru)
for _k, _en, _ru in [
        ('addressed', 'Letter without a Name', 'Письмо без имени'), ('tin', 'Tin on a Thread', 'Жестянка на нитке'),
        ('addressed.to.0', 'To the one who holds the string', 'Той, что держит нитку'), ('addressed.to.1', 'To the one who waits for a bite', 'Тому, кто ждёт, когда клюнет'),
        ('addressed.to.2', 'To the one afraid of being late', 'Той, что боится опоздать'), ('addressed.to.3', 'To the one without whom it is dark', 'Тому, без кого темно'),
        ('addressed.to.4', 'To the one who brings them', 'Тому, кто их приносит'), ('addressed.to.5', 'To you', 'Тебе'),
        ('photo.where.layer5', 'Sea under the Sea', 'Море под морем'), ('photo.where.layer6', 'The Sleeper', 'Спящий')]:
    t(f'item.{M}.deep_{_k}', _en, _ru)
for _k, _en, _ru in [('insomnia', 'Insomnia', 'Бессонница'), ('thought', 'Bedtime Thought', 'Мысль на ночь'), ('statue', 'Forgotten One', 'Забытый'), ('train', 'Train', 'Поезд'), ('lid', 'Eyelid', 'Веко'), ('tear', 'Tear', 'Слеза'),
                     ('within', 'Eye from Within', 'Глаз изнутри')]:
    t(f'entity.{M}.deep_{_k}', _en, _ru)

# ---- what the game says over the hotbar
for _k, _en, _ru in [
        ('tin.breath', 'Nothing but breathing', 'Слышно только дыхание'), ('name.not_yours', 'Someone else woke this item', 'Эту вещь разбудили не вы'), ('name.few', 'This item remembers too little', 'Вещь помнит слишком мало'),
        ('name.lightly', 'He sleeps too lightly', 'Он спит слишком чутко')]:
    t(f'message.{M}.deep.{_k}', _en, _ru)

# ---- screens
for _k, _en, _ru in [
        ('deep_tin', 'What will the world dream of?', 'Что приснится миру?'), ('deep_tin.weather', 'Weather', 'Погода'), ('deep_tin.moon', 'Moon', 'Луна'), ('deep_tin.night', 'Night', 'Ночь'),
        ('deep_tin.0', 'Clear', 'Ясно'), ('deep_tin.1', 'Rain', 'Дождь'), ('deep_tin.2', 'Thunder', 'Гроза'), ('deep_tin.3', 'Full', 'Полная'), ('deep_tin.4', 'New', 'Новая'), ('deep_tin.5', 'Starfall', 'Звёзды'), ('deep_tin.6', 'Whales', 'Киты'),
        ('deep_kept', 'What do you keep?', 'Что оставить себе?'), ('deep_kept.rest', 'The rest will lie at the bottom', 'Остальное ляжет на дно'), ('deep_kept.gone', 'The rest will be lost', 'Остальное пропадёт')]:
    t(f'screen.{M}.{_k}', _en, _ru)

# ---- the letters that lay in the snow
for _i, (_en, _ru) in enumerate([
        ('You asked me to write when there was wind. There is today. It blows from the field, the way you like it. I have wound up the string and sewn on a new tail.\nCome out.',
         'Ты просила написать, когда будет ветер. Сегодня есть. Дует с поля, как ты любишь. Нитку я смотал, хвост пришил новый.\nВыходи.'),
        ("The boat is tarred. The ice is thin by now, and your bucket, if I remember right, is still empty. They're biting at the old hole, on bread.\nCome over, we'll sit a while.",
         'Лодку просмолил. Лёд уже тонкий, а ведро у тебя, как я помню, всё пустое. Клюёт у старой проруби, на хлеб.\nПриходи, посидим.'),
        ("The train is at seven. I'll stand by the clock, in a grey hat. If you are late, I'll wait for the next one.\nIs the suitcase heavy? I'll carry it.",
         'Поезд в семь. Я буду стоять у часов, на мне серая шляпа. Опоздаешь, я подожду следующего.\nЧемодан не тяжёлый? Я понесу.'),
        ("Our street is dark again. The children say the evening won't begin till you come by with your ladder.\nI put the matches in your left pocket.",
         'На нашей улице опять темно. Дети говорят, что вечер не начинается, пока ты не пройдёшь с лестницей.\nСпички я положила в левый карман.'),
        ("You brought me forty letters this winter and never once came in to get warm. And I thought: does anybody write to you?\nSo here, I'm writing. The tea is on the stove.",
         'За зиму ты принёс мне сорок писем и ни разу не зашёл погреться. Я и подумала: а тебе-то кто-нибудь пишет?\nВот, пишу. Чай на плите.')]):
    t(f'letter.{M}.deep_addressed.{_i}', _en, _ru)
for _k, _en, _ru in [
        ('to', 'To whoever reads this.', 'Тому, кто это читает.'), ('days', 'Days here: %s. Nights behind you: %s, and after each of them you get up.', 'Дней здесь: %s. Ночей за спиной: %s, и после каждой ты встаёшь.'),
        ('days_only', 'Days here: %s.', 'Дней здесь: %s.'),
        ('walked', '%s km on foot, nearly all of it alone.', 'Пешком пройдено %s км, почти всё в одиночку.'), ('died', "Deaths: %s. You don't tell anybody about them.", 'Смертей: %s. Ты о них никому не говоришь.'), ('alive', 'No deaths so far.', 'Смертей пока ни одной.'),
        ('ate', 'Bread eaten: %s. Fish caught: %s.', 'Хлеба съедено: %s. Рыб поймано: %s.'), ('jumped', 'Jumps: %s, mostly for no reason.', 'Прыжков: %s, чаще всего просто так.'),
        ('end', 'If you forget me, never mind. I remember you.', 'Если ты меня забудешь, ничего. Я тебя помню.'), ('you', 'You', 'Ты')]:
    t(f'letter.{M}.deep_addressed.own.{_k}', _en, _ru)

# ---- what goes round in one's head: not longer than two lines of a hundred and ten
for _i, (_en, _ru) in enumerate([
        ('Did I lock the door?', 'Дверь-то закрыта?'), ('And the iron?', 'А утюг?'), ('Up early tomorrow', 'Завтра рано вставать'), ('Why did I have to say that', 'И зачем было это говорить'), ('What time is it?', 'Который час?'),
        ('Four hours left', 'Ещё часа четыре осталось'), ('I should have answered differently', 'Надо было ответить иначе'), ("What's that dripping?", 'Что там капает?'), ("Mustn't forget", 'Не забыть бы'), ('Forget what?', 'Что не забыть-то?'),
        ('What if I oversleep?', 'А если проспать?'), ('Who is walking there?', 'Кто это ходит?'), ('What was his name...', 'Как же его звали...'), ('Sleep. Just sleep', 'Спать. Просто спать')]):
    t(f'thought.{M}.deep.{_i}', _en, _ru)

# ---- the Ferrywoman, of what lies under the Silence
_FERRY3 = {
    'hull': [("So that's where the chain ends. Who holds it?", 'Значит, там цепь и кончается. Кто её держит?'), ("Asleep? Then don't make noise.", 'Спит? Тогда не шуми.')],
    'below': [('Under the quiet the water ends.', 'Под тишиной вода кончается.'), ('It snows there, they say. Then there is water again.', 'Говорят, там снег. А потом снова вода.')],
    'train': [('So the train has gone.', 'Значит, поезд ушёл.'), ('Nobody had ever seen them off.', 'Их ещё никто не провожал.')],
    'calm': [('A warm wind blew last night.', 'Ночью дул тёплый ветер.'), ('I slept till noon. I never do.', 'Я проспала до полудня. Со мной такого не бывает.')],
    'wide': [('It dawned three times today. I lost count.', 'Сегодня светало три раза. Я сбилась со счёта.'), ('Who woke him?', 'Кто его разбудил?')]}
for _k, _lines in _FERRY3.items():
    for _i, (_en, _ru) in enumerate(_lines):
        t(f'ferry.{M}.deep.{_k}.{_i}', _en, _ru)

# ================================================================ true names: what somebody says who talks in his sleep. One for each of the things that can be remembered
for _k, _en, _ru in [
        ('undead', 'Lie Down', 'Ложись'), ('crawlers', 'Broom', 'Метла'), ('raiders', 'Not Today', 'Не сегодня'), ('fuse', 'Hush Now', 'Тише, тише'), ('brink', 'Not Yet', 'Ещё нет'), ('first', 'Good Morning', 'С добрым утром'),
        ('crowd', 'One at a Time', 'По одному'), ('night', 'Till It Gets Light', 'До света'), ('nightmares', 'Wake Up', 'Проснись'), ('herd', 'Supper', 'Ужин'), ('grove', 'Clearing', 'Просека'), ('stump', 'Once More', 'Ещё раз'),
        ('depth', 'Lower', 'Ниже'), ('vein', 'By the Thread', 'По ниточке'), ('obsidian', 'Patience', 'Терпение'), ('dark', 'By Touch', 'На ощупь'), ('lava', 'By the Stove', 'У печки'), ('shore', 'Low Tide', 'Отлив'), ('path', 'This Way', 'Сюда'),
        ('hoard', "Somebody's", 'Чьё-то'), ('harvest', 'August', 'Август'), ('downpour', 'It Is Raining', 'Дождик пошёл'), ('field', 'Barefoot', 'Босиком'), ('misses', 'Almost', 'Почти'), ('far', 'Over There', 'Вон там'), ('wings', 'Lark', 'Жаворонок'),
        ('haste', 'Hurry Up', 'Скорее'), ('storm', 'Count to Three', 'Считай до трёх'), ('tide', 'Shorter by Water', 'Водой ближе'), ('blast', 'Cover Your Ears', 'Закрой уши'), ('ricochet', 'Return to Sender', 'Вернуть отправителю'),
        ('answer', 'Likewise', 'Взаимно'), ('hold', 'Hold the Door', 'Держи дверь'), ('grudge', 'I Remember', 'Помню'), ('gaze', 'Eyes Down', 'Глаза вниз'), ('whistle', 'Just Past', 'Мимо'), ('breath', 'Breathe In', 'Вдохни'),
        ('fear', 'Still Here', 'Ещё здесь'), ('fire', 'Fever', 'Жар'), ('poison', 'Bitter', 'Горько'), ('road', 'Milestone', 'Верстовой столб'), ('ladder', 'One More Step', 'Ещё ступенька'), ('saddle', 'Easy Now', 'Тпру'),
        ('current', 'The Far Bank', 'Тот берег'), ('falls', 'Haystack', 'Стог сена'), ('sands', 'Dune', 'Бархан'), ('ice', 'Mind the Ice', 'Осторожно, скользко'), ('embers', 'On Tiptoe', 'На цыпочках'), ('wind', 'Kite', 'Воздушный змей'),
        ('wall', 'Open Window', 'Открытое окно'), ('wingbeat', 'Higher', 'Выше'), ('moon', 'Quiet Water', 'Тихая вода'), ('rain', 'Drizzle', 'Морось'), ('junk', 'Old Boot', 'Старый сапог'), ('hand', 'By Heart', 'Наизусть'),
        ('rest', 'Sunday', 'Воскресенье'), ('home', 'Under the Mat', 'Под ковриком'), ('anvil', 'Good as New', 'Как новое')]:
    t(f'name.{M}.deep.{_k}', _en, _ru)
t(f'tooltip.{M}.deep_wake.name', 'Name: %s', 'Имя: %s'); t(f'tooltip.{M}.deep_wake.can', '%s', '%s')
# what a thing of each sort does that has one
for _k, _en, _ru in [
        ('sword', 'Its kind within %2$s blocks feel %1$s%% of the blow', 'Сородичи в %2$s блоках чувствуют %1$s%% удара'), ('axe', 'Fells the whole tree', 'Валит дерево целиком'),
        ('pickaxe', 'Takes out the whole vein, up to %s blocks', 'Вынимает всю жилу, до %s блоков'), ('shovel', 'Digs %s blocks deep', 'Копает на %s блока вглубь'),
        ('hoe', 'A harvest hurries the crops around it, once in %s seconds', 'Урожай подгоняет посевы вокруг, раз в %s с'), ('bow', 'Arrows bend toward foes', 'Стрелы тянутся к врагу'),
        ('crossbow', 'The target stands still for %s seconds', 'Цель замирает на %s с'), ('trident', 'Comes back and pulls along whoever it hit', 'Возвращается и тянет за собой того, в кого попал'),
        ('shield', 'Sneak behind it to give back caught damage, up to %s', 'Присядьте за ним, и он вернёт пойманный урон, до %s'),
        ('helmet', 'While sneaking you see the living behind walls, up to %s blocks', 'Присев, вы видите живых за стенами, до %s блоков'), ('chest', 'Once a day leaves one heart instead of death', 'Раз в день вместо смерти оставляет одно сердце'),
        ('legs', 'A second jump in the air', 'Второй прыжок в воздухе'), ('boots', 'Water bears you while you sprint', 'Пока вы бежите, вода вас держит'),
        ('elytra', 'Sneak and jump to take off from the ground, once in %s seconds', 'Присядьте и прыгните, чтобы взлететь с земли, раз в %s с'), ('rod', 'Catch number %s is always a treasure', 'Каждый %s-й улов сокровище'),
        ('device', 'Does not break and is whole again by morning', 'Не ломается, к утру снова целое')]:
    t(f'named.{M}.deep.{_k}', _en, _ru)
